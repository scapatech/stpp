package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmComponentMapping;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.Utilities;

public class TestWidget extends Composite implements SelectionListener, ISelectionChangedListener
{
	static String NONE = TestEditorPlugin.getString("GENERIC_TYPE_NONE");
	static String SELECT = TestEditorPlugin.getString("SELECT_WITH_ELIPSES");
	
	CtmTest test;
	IEditorFrame parentEditor;
	TestTree testTree;
	ROUOConfigWidget configWidget;
	
	ToolItem mapTaskItem, editTaskItem;
	
	Combo resultsDbCombo;
	
	public TestWidget(Composite parent, IEditorFrame editor) 
	{
		super(parent, SWT.NONE);
		
		this.parentEditor = editor;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;

		configWidget = new ROUOConfigWidget(this, editor);
		configWidget.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		Composite resultsDbWidget = new Composite(this, SWT.NONE);
		resultsDbWidget.setLayout(new GridLayout(3, false));
		resultsDbWidget.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		String rdbDesc = TestEditorPlugin.getString("RESULTS_DATABASE");
		String dbtt = rdbDesc + " - the database in which the Test's results data (along with a 'Snapshot' of the Test itself) will be stored, when executed.";
		
		Label label = new Label(resultsDbWidget, SWT.NONE);
		label.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_RESULTSDB));
		label.setToolTipText(dbtt);

		label = new Label(resultsDbWidget, SWT.NONE);
		label.setText(rdbDesc + ":");
		label.setToolTipText(dbtt);
		
		resultsDbCombo = new Combo(resultsDbWidget, SWT.BORDER | SWT.READ_ONLY);
		resultsDbCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//resultsDbCombo.setItems(new String[]{CREATE_NEW, SELECT});
		resultsDbCombo.setItems(new String[]{SELECT});
		resultsDbCombo.setToolTipText(dbtt);
		
		Composite componentsWidget = new Composite(this, SWT.NONE);
		componentsWidget.setLayout(new GridLayout(2, false));
		componentsWidget.setLayoutData(new GridData(GridData.FILL_BOTH));

		label = new Label(componentsWidget, SWT.NONE);
		label.setText(TestEditorPlugin.getString("COMPONENTS"));
		label.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)label.getLayoutData()).horizontalSpan = 2;
		
		testTree = new TestTree(componentsWidget, editor);
		testTree.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		ToolBar toolbar = new ToolBar(componentsWidget, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        mapTaskItem = new ToolItem(toolbar, SWT.PUSH);
        mapTaskItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT_PLACEHOLDER));
        mapTaskItem.setToolTipText(TestEditorPlugin.getString("MAP_TASK_TO_PLACEHOLDER"));
        
        editTaskItem = new ToolItem(toolbar, SWT.PUSH);
        editTaskItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
        editTaskItem.setToolTipText(TestEditorPlugin.getString("EDIT_MAPPED_TASK"));
        
		resultsDbCombo.addSelectionListener(this);

        testTree.getTreeViewer().addSelectionChangedListener(this);
        mapTaskItem.addSelectionListener(this);
        editTaskItem.addSelectionListener(this);
	}
	
	public void setTest(CtmTest test)
	{
		this.test = test;
		updateUI();
	}
	
	void updateUI()
	{
		try
		{
			testTree.setUIElement(test.getCtmComponentMapping(), test.getUniqueSettingsId());
			
			test.setComponentWaitTime(-1);		// Ensure a refresh of the component wait time
			
			configWidget.setOneUserOnceRunner(test);
			
			updateResultsDbWidget();
			
			placeHolderSelected();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	void updateResultsDbWidget()
	{
		String resultsDbId = test.getResultsDb();
		
		if (Utilities.isBlank(resultsDbId))
		{
			resultsDbCombo.setItems(new String[]{NONE, SELECT});
			resultsDbCombo.select(0);
		}
		else
		{
			try
			{
				resultsDbId = presentResultsDb(resultsDbId);
			}
			catch (ScapaJapiException ignore){ignore.printStackTrace();}
				
			resultsDbCombo.setItems(new String[]{NONE, resultsDbId, SELECT});
			resultsDbCombo.select(1);
		}
	}
	
	void placeHolderSelected()
	{
		Object sel = testTree.getSelectedObject();
		
		boolean mappable = sel != null && sel instanceof CtmComponentMapping;
		boolean editable = mappable && ((CtmComponentMapping)sel).isMapped();
		
		mapTaskItem.setEnabled(mappable);
		editTaskItem.setEnabled(editable);
	}
	
	String presentResultsDb(String resultsDbId) throws ScapaJapiException
	{
		if (Utilities.isBlank(resultsDbId))
			return TestEditorPlugin.getString("GENERIC_TYPE_NONE");
		else
		{
			ScapaJapiController cntrlr = test.getScapaJapiController();
			String projectName = test.getCtmProject().getName();
			try
			{
				String resultsDbName = cntrlr.projectGetResultsDbName(projectName, resultsDbId);
				StringBuffer namesPath = new StringBuffer(resultsDbName);
				String folderId = cntrlr.projectGetResultsDbFolder(test.getCtmProject().getName(), resultsDbId);
				while (!Utilities.isBlank(folderId))
				{
					namesPath.insert(0, cntrlr.projectGetResultsFolderName(projectName, folderId) + "\\");
					folderId = cntrlr.projectGetResultsFolderFolder(projectName, folderId);
				}
				
				return namesPath.toString();
			}
			catch (Throwable ignore){}
			
			return resultsDbId;
		}
	}

	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
		Object source = e.getSource();
		
		if (source == mapTaskItem)
		{
			testTree.selectTask();
			placeHolderSelected();
		}
		else if (source == editTaskItem)
		{
			testTree.editTask();
		}
		else if (e.getSource() == resultsDbCombo)
		{
			boolean dirty = false;
			int selectionIndex = resultsDbCombo.getSelectionIndex(); 
			if (selectionIndex == 0)
			{
				// <none>
				if (dirty = !Utilities.isBlank(test.getResultsDb()))
					test.setResultsDb("");
			}
			else
			{
				if (resultsDbCombo.getItemCount() == 2 || selectionIndex == 2)
				{
					// Select...
					String selectedId = chooseResultsDb();
					
					if (selectedId == null)	// Selection dialog cancelled.
						resultsDbCombo.select(resultsDbCombo.getItemCount() == 2 ? 0 : 1);	
					else if (dirty = !selectedId.equals(test.getResultsDb()))
						test.setResultsDb(selectedId);
				}
			}
			
			updateResultsDbWidget();
			
			if (dirty && parentEditor != null)
				parentEditor.markDirty();
		}
	}

	public void selectionChanged(SelectionChangedEvent event)
	{
		Object source = event.getSource();
		
		if (source == testTree.getViewer())
			placeHolderSelected();
	}
	
	String chooseResultsDb()
	{
		String selectedResultsDb = null;
		
		SelectionDialog dialog = new SelectionDialog(getShell(), test.getCtmProject(), SelectionTree.TYPE_RESULTS, SelectionTree.MODE_OBJECT_ONLY, true);
		dialog.open();
		if (dialog.getReturnCode() == SelectionDialog.OK)
			selectedResultsDb = dialog.getSelectedObjectId();
		
		return selectedResultsDb;
	}
}
