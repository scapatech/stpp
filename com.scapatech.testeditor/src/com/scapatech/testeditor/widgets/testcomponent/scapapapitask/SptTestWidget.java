package com.scapatech.testeditor.widgets.testcomponent.scapapapitask;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTest;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties.SptTestComponentPropertiesDialog;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard.NewTestComponentWizard;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentToggleWidget;
import com.scapatech.ui.widgets.PersistedSashForm;

public class SptTestWidget extends Composite implements IEdit, IEditorFrame
{
	static final String MAIN_SASH_PERSISTENCE_ID		= "mainsash";
	static final String TABLE_PERSISTENCE_ID			= "table";
	static final String SUB_COMPONENTS_PERSISTENCE_ID	= "sub_components";
	
	static final String ADD_TESTCOMPONENT_TOOLTIP		= "Add a new TestComponent to the Test";
	static final String EDIT_TESTCOMPONENT_TOOLTIP		= "Configure the selected TestComponent";
	static final String REMOVE_TESTCOMPONENT_TOOLTIP	= "Remove the selected TestComponent from the Test";

	SptTest sptTest;
	
	ToolItem addItem, removeItem;
	PersistedSashForm sash;
	SptTestComponentsTable testComponentsTable;
	TestComponentToggleWidget testComponentWidget;

	MySelectionListener selectionListener = new MySelectionListener();
	
	String uniqueSettingsId;
	IEditorFrame parentEditor;
	
	public SptTestWidget(Composite parent, IEditorFrame parentEditor)
	{
		super(parent, SWT.NONE);
		
		this.parentEditor = parentEditor;
		
		setLayout(new FillLayout());
		
		sash = new PersistedSashForm(this, SWT.VERTICAL, null, new int[]{20,80}, false);
		
		Composite controlComposite = new Composite(sash.getSashForm(), SWT.NONE);
		controlComposite.setLayout(new GridLayout(2,false));
		((GridLayout)controlComposite.getLayout()).marginWidth = 0;
		((GridLayout)controlComposite.getLayout()).marginHeight = 0;
		((GridLayout)controlComposite.getLayout()).horizontalSpacing = 0;
		
		testComponentsTable = new SptTestComponentsTable(controlComposite, parentEditor);
		testComponentsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		getTable().addSelectionListener(selectionListener);
		
	    ToolBar toolbar = new ToolBar(controlComposite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        addItem = new ToolItem(toolbar, SWT.PUSH);
        addItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        addItem.addSelectionListener(selectionListener);
        addItem.setToolTipText(ADD_TESTCOMPONENT_TOOLTIP);
        
        /*
        editItem = new ToolItem(toolbar, SWT.PUSH);
        editItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
        editItem.addSelectionListener(selectionListener);
        editItem.setToolTipText(EDIT_TESTCOMPONENT_TOOLTIP);
        */

        removeItem = new ToolItem(toolbar, SWT.PUSH);
        removeItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        removeItem.addSelectionListener(selectionListener);
        removeItem.setToolTipText(REMOVE_TESTCOMPONENT_TOOLTIP);
        
        testComponentWidget = new TestComponentToggleWidget(sash.getSashForm(), this);

		sash.setDisabledAutoResizeControl(controlComposite);
		sash.sashesAdded();		
	}
	
	public void setScapaPAPITask(SptTest task, String settingsId)
	{
		sptTest = task;
		uniqueSettingsId = settingsId;
		
		sash.setUniqueSettingsId(uniqueSettingsId == null ? null : (uniqueSettingsId + "\\" + getClass().getSimpleName()));
		testComponentsTable.setScapaPAPITask(task, uniqueSettingsId == null ? null : (uniqueSettingsId + "\\" + getClass().getSimpleName()));

		testComponentSelected();
	}
	
	class MySelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object o = e.getSource();
			
			if (o == addItem)
				addTestComponentSimple();
			/*else if (o == editItem)
				editTestComponent();*/
			else if (o == removeItem)
				removeTestComponent();
			else if (o == testComponentsTable.getTableViewer().getTable())
				testComponentSelected();
		}
	}
	
	void addTestComponentSimple()
	{
		try
		{
			SimpleNewModalityDialog dialog = new SimpleNewModalityDialog(getShell(), sptTest.getModalityNames());
			dialog.open();
			
			if (dialog.getReturnCode() == WizardDialog.OK)
			{
				String name = dialog.getTestComponentName();
				String desc = "";
				String testComponent = dialog.getTestComponent();
				String templatePath = null;
				boolean embedded = true;
				
				if (testComponent != null && sptTest != null)
				{
					sptTest.componentCreate(name, desc, testComponent, embedded, templatePath);
					
					testComponentsTable.refresh();
					testComponentsTable.getTableViewer().getTable().select(testComponentsTable.getTableViewer().getTable().getItemCount() - 1);
					testComponentSelected();
					
					sptTest.taskMarkedDirty();
					sptTest.modalityMarkedDirty((SptTestComponent)sptTest.getComponent(name));

					if (parentEditor != null)
						parentEditor.markDirty();
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	void addTestComponent()
	{
		NewTestComponentWizard wizard;
		boolean disconnect = false;
		ScapaJapiController tmpController = sptTest.getScapaAPIController();
		
		//if (sptTask.isStppdbTest())
		//	wizard = new NewTestComponentWizard(sptTask.getCtmTask());
		//else
		{
			if (tmpController == null)
				try
				{
					tmpController = sptTest.connectScapaAPIController();
					disconnect = true;
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			
			wizard = new NewTestComponentWizard(tmpController);
		}
		
		WizardDialog dialog = new WizardDialog(getShell(), wizard);
		dialog.open();

		if (dialog.getReturnCode() == WizardDialog.OK)
		{
			String name = wizard.getTestComponentName();
			String desc = wizard.getTestComponentDesc();
			String testComponent = wizard.getTestComponent();
			String templatePath = wizard.getTemplatePath();
			boolean embedded = wizard.getEmbedded();
			
			if (testComponent != null && sptTest != null)
			{
				try
				{
					sptTest.componentCreate(name, desc, testComponent, embedded, templatePath);
					
					testComponentsTable.refresh();
					testComponentsTable.getTableViewer().getTable().select(testComponentsTable.getTableViewer().getTable().getItemCount() - 1);
					testComponentSelected();
					
					sptTest.taskMarkedDirty();
					sptTest.modalityMarkedDirty((SptTestComponent)sptTest.getComponent(name));

					if (parentEditor != null)
						parentEditor.markDirty();
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
		}
		
		if (tmpController != null && disconnect)
		{
			try
			{
				tmpController.disconnect();
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
	}
	
	void editTestComponent()
	{
		Dialog dialog = new SptTestComponentPropertiesDialog(getShell(), sptTest, (SptTestComponent)testComponentsTable.getSelectedObject());
		dialog.open();
		
		if (dialog.getReturnCode() == Dialog.OK)
		{
			testComponentsTable.refresh();

			testComponentSelected();
			
			sptTest.taskMarkedDirty();
			
			if (parentEditor != null)
				parentEditor.markDirty();
		}
	}
	
	void removeTestComponent()
	{
		try
		{
			if (MessageDialog.openQuestion(getShell(), "Confirm Remove", "Remove TestComponent: '" + ((SptTestComponent)testComponentsTable.getSelectedObject()).getName() + "' from the Test.\n\nAre you sure?"))
			{
				int selectionIndex = testComponentsTable.getTableViewer().getTable().getSelectionIndex();
				
				sptTest.removeComponent((SptTestComponent)testComponentsTable.getSelectedObject());
				
				testComponentsTable.refresh();
				
				while (selectionIndex > testComponentsTable.getTableViewer().getTable().getItemCount())
					selectionIndex--;
					
				if (selectionIndex > 0)
					testComponentsTable.getTableViewer().getTable().select(selectionIndex);
				
				testComponentSelected();
				
				sptTest.taskMarkedDirty();
				
				if (parentEditor != null)
					parentEditor.markDirty();
			}
		}
		catch (Exception e)
		{
			String msg = e.getMessage().trim();
			
			if (msg.length()>0)
				msg = "\n\n" + msg;
			
			MessageDialog.openError(getShell(), "Remove Failed", "Unexpected " + e.getClass().getName() + " while trying to remove TestComponent." + msg);
		}
	}
	
	void testComponentSelected()
	{
		Object selected = testComponentsTable.getSelectedObject();
		
		if (selected == null)
		{
			int count = testComponentsTable.getTableViewer().getTable().getItemCount();
			
			if (count > 0)
			{
				testComponentsTable.getTableViewer().getTable().select(0);
				
				selected = testComponentsTable.getSelectedObject();
			}
		}

		if (selected != null)
		{
			if (selected instanceof SptTestComponent)
			{
				SptTestComponent modality = (SptTestComponent)selected;
				
				try
				{
					String selectedSubComponentSettingsId = uniqueSettingsId;
					
					if (selectedSubComponentSettingsId != null)
						try
						{
							selectedSubComponentSettingsId = sptTest.getComponentUniqueSettings(uniqueSettingsId, modality.getTestComponent().getName());
						}
						catch (Exception e)
						{
							selectedSubComponentSettingsId = sptTest.getComponentUniqueSettings(uniqueSettingsId, modality.getName());
						}
					
					testComponentWidget.setTestComponent(modality.getTestComponent(), selectedSubComponentSettingsId);
				}
				catch (Throwable t)
				{
					t.printStackTrace();
				}
			}
			else
				testComponentWidget.setTestComponent(null, null);
		}
		else
			testComponentWidget.setTestComponent(null, null);

		boolean readOnly = sptTest.getScapaPapiTestComponent().isReadOnly();
		
		addItem.setEnabled(!readOnly);
		//editItem.setEnabled(!readOnly && selected != null);
		removeItem.setEnabled(!readOnly && selected != null);
	}
	
	public Table getTable()
	{
		return testComponentsTable.getTableViewer().getTable();
	}
	
	public void refreshTable()
	{
		testComponentsTable.refresh();
	}
	
	public void markDirty() 
	{
		try
		{
			SptTestComponent subComponent = (SptTestComponent)testComponentsTable.getSelectedObject();
			
			subComponent.refreshModelFromWidget();
			
			subComponent.markDirty();
			
			sptTest.modalityMarkedDirty(subComponent);
			
			testComponentsTable.refresh(subComponent, false);
			
			if (parentEditor != null)
				parentEditor.markDirty();
		}
		catch (Throwable ignores){}
	}

	public boolean isDirty() 
	{
		try
		{
			return ((SptTestComponent)testComponentsTable.getSelectedObject()).isDirty();
		}
		catch (Throwable ignore){}

		return false;
	}
	
	public void clearDirty()
	{
		try
		{
			SptTestComponent subComponent = (SptTestComponent)testComponentsTable.getSelectedObject();
			
			subComponent.clearDirty();
			
			testComponentsTable.refresh(subComponent, false);
			
			if (sptTest != null && !sptTest.isDirty())
				parentEditor.clearDirty();
		}
		catch (Throwable ignore){}
	}
	
	public void updateFrame(String selectedTypeLabel, String selectedDescription)
	{
		String subComponentName = "<untitled>";
		
		subComponentName = ((SptTestComponent)testComponentsTable.getSelectedObject()).getName();
		
		try{parentEditor.updateFrame(selectedTypeLabel, subComponentName + (selectedDescription == null || selectedDescription.equals("") ? "" : ("\\\\" + selectedDescription)));}catch (Throwable ignore){}
	}
	
	public void updateCommand(String commandId)
	{
		try{parentEditor.updateCommand(commandId);}catch (Throwable ignore){}
	}
	
	public void save()
	{
		if (sptTest != null)
		{
			try
			{
				sptTest.save();
			}
			catch (Exception e)
			{
				//MessageDialog.openError(getShell(), "Save '" + sptTask.getName() + "' Failed", e.getClass().getName() + "\n" + e.getMessage());				
				MessageDialog.openError(getShell(), "Save Failed", e.getClass().getName() + "\n" + e.getMessage());
			}
		}
	}
	
	public boolean enableDelete()
	{
		return false;
	}

	public void doDelete() 
	{
	}
	
	public boolean enableCut()
	{
		return false;
	}

	public void doCut() 
	{
	}

	public boolean enableCopy()
	{
		return false;
	}

	public void doCopy() 
	{
	}
	
	public boolean enablePaste()
	{
		return false;
	}

	public void doPaste() 
	{
	}

	public boolean enableFind()
	{
		return false;
	}

	public void doFind() 
	{
	}

	public boolean enableImport()
	{
		return false;
	}

	public void doImport()
	{
	}

	public boolean enableExport()
	{
		return false;
	}

	public void doExport()
	{
	}
}
