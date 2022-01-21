package com.scapatech.testeditor.widgets.testcomponent.taskproperties.fragments;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

public class FragmentsUI extends Composite implements IDialogSettingsProvider, ControlListener
{
	//static final String WEIGHT = "weight";
	//static final int DEFAULT_WEIGHT = 25;
	
	static final String ADD_FRAGMENT_TOOLTIP		= "Add a new fragment to the end of the table";
	static final String INSERT_FRAGMENT_TOOLTIP		= "Insert a new fragment before the currently selected fragment in the table";
	static final String EDIT_FRAGMENT_TOOLTIP		= "Edit the value of the selected fragment in an expandable dialog";
	static final String REMOVE_FRAGMENT_TOOLTIP		= "Remove the selected fragment, but retain its value";
	static final String DELETE_FRAGMENT_TOOLTIP		= "Delete the selected fragment and its value";
	
	DataTextProperty property;
	
	//SashForm sash;
	FragmentsTable fragmentsTable;
	Text unfragmentedLabel;
	Button editVariantsButton;
	Label variantLabel;
	
	ToolItem addItem, insertItem, editItem, removeItem, deleteItem;
	
	ScapaDialogSettings settings;
	//int weight = DEFAULT_WEIGHT;
	
	FragmentsUISelectionListener selectionListener = new FragmentsUISelectionListener();	
	
	public FragmentsUI(Composite parent, DataTextProperty property)
	{
		super(parent, SWT.NONE);
		
		this.property = property;
		
		getSettings().open();
		
		setLayout(new GridLayout());
		
		PersistedSashForm sash = new PersistedSashForm(this, SWT.VERTICAL, "FragmentsUISash", new int[]{40,60});		
        sash.setLayoutData(new GridData(GridData.FILL_BOTH));
        sash.setBackground(parent.getBackground());
        
        Composite fragmentsComposite = new Composite(sash.getSashForm(), SWT.NONE);
        fragmentsComposite.setLayout(new GridLayout(2, false));
        ((GridLayout)fragmentsComposite.getLayout()).marginHeight = 0;
        ((GridLayout)fragmentsComposite.getLayout()).marginWidth = 0;
        
        fragmentsTable = new FragmentsTable(fragmentsComposite, property);
        fragmentsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
        fragmentsTable.getTableViewer().getTable().addSelectionListener(selectionListener);
        
	    ToolBar toolbar = new ToolBar(fragmentsComposite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        addItem = new ToolItem(toolbar, SWT.PUSH);
        addItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        addItem.addSelectionListener(selectionListener);
        addItem.setToolTipText(ADD_FRAGMENT_TOOLTIP);
        
        insertItem = new ToolItem(toolbar, SWT.PUSH);
        insertItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INSERT));
        insertItem.addSelectionListener(selectionListener);
        insertItem.setToolTipText(INSERT_FRAGMENT_TOOLTIP);

        editItem = new ToolItem(toolbar, SWT.PUSH);
        editItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
        editItem.addSelectionListener(selectionListener);
        editItem.setToolTipText(EDIT_FRAGMENT_TOOLTIP);

        removeItem = new ToolItem(toolbar, SWT.PUSH);
        removeItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE_OUTLINE));
        removeItem.addSelectionListener(selectionListener);
        removeItem.setToolTipText(REMOVE_FRAGMENT_TOOLTIP);
        
        deleteItem = new ToolItem(toolbar, SWT.PUSH);
        deleteItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        deleteItem.addSelectionListener(selectionListener);
        deleteItem.setToolTipText(DELETE_FRAGMENT_TOOLTIP);

        unfragmentedLabel = new Text(sash.getSashForm(), SWT.BORDER|SWT.READ_ONLY|SWT.MULTI|SWT.WRAP|SWT.V_SCROLL);
        unfragmentedLabel.setBackground(getBackground());
        
        
		//if (weight > 100)
		//	weight = DEFAULT_WEIGHT;
		
        //sash.setWeights(new int[]{100-weight, weight});
		
		sash.sashesAdded();
		sash.setDisabledAutoResizeControl(fragmentsComposite);
        
        variantLabel = new Label(this, SWT.NONE);
        
        fragmentsTable.setFragmentsUI(this);
        
        //setVariantsLabel();
        
        //fragmentSelected();
        
		unfragmentedLabel.addControlListener(this);
	}
	
	void setVariantsLabel()
	{
		String txt = "Showing Variant: ";
		
		ArrayList fragments = property.getTaskProperty().getData().getIn().getStringFragments();
		boolean parameterised = false;
		
		for (int i=0; i<fragments.size() && !parameterised; i++)
			if (((TEMStringFragment)fragments.get(i)).getParameter() != null)
				parameterised = true;
		
		if (parameterised)
		{
	        try
	        {
	        	txt += "" + property.getTaskProperty().getData().getTest().getDeclareNavigationIndex(property.getTaskProperty().getData().getUsecase());
	        }
	        catch (TEMInvalidTestException e){e.printStackTrace();}
		}
		else
		{
			txt += "n/a (no fragments are parameterised)";
		}
		
		variantLabel.setText(txt);
		variantLabel.getParent().layout(true);
	}
	
	public void refresh()
	{
		unfragmentedLabel.setText(property.getValue());
		setVariantsLabel();
		fragmentSelected();
	}

	protected ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new NullDialogSettings()) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		//weight = ITSADialogSettings.getInt(settings, WEIGHT, weight);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		//settings.put(WEIGHT, weight);
	}

	public void controlMoved(ControlEvent arg0) {}

	public void controlResized(ControlEvent arg0)
	{
		/*
		int [] w = sash.getWeights();
		int total = 0;
		
		for (int i=0; i<w.length; i++)
			total += w[i];
		
		weight = (int)(((float)w[1]/total) * 100);
		
		getSettings().save();
		*/
	}
	
	class FragmentsUISelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object o = e.getSource();
			
			if (o == addItem)
				addFragment();
			else if (o == insertItem)
				insertFragment();
			else if (o == editItem)
				editFragment();
			else if (o == removeItem)
				removeFragment(true);
			else if (o == deleteItem)
				removeFragment(false);
			else if (o == fragmentsTable.getTableViewer().getTable())
				fragmentSelected();
		}
	}
	
	void addFragment()
	{
		property.getTaskProperty().getData().addNewFragment();
		fragmentsTable.refresh();
		fragmentSelected();
	}
	
	void insertFragment()
	{
		TEMStringFragment beforeChild = (TEMStringFragment)fragmentsTable.getSelectedObject();
		
		if (beforeChild == null)
			addFragment();
		else
		{
			property.getTaskProperty().getData().getIn().insertChild(new TEMStringFragment(property.getTaskProperty().getData().getIn(), "", fragmentsTable.getTableViewer().getTable().getSelectionIndex()), beforeChild);
			fragmentsTable.refresh();
			fragmentSelected();
		}
	}
	
	void editFragment()
	{
		TEMStringFragment editee = (TEMStringFragment)fragmentsTable.getSelectedObject();
	
		try
		{
			int declareNavigationIndex = editee.getTest().getDeclareNavigationIndex(editee.getUsecase());
			
			BigTextDialog editor = new BigTextDialog(getShell(), "String Fragment", editee.getVariantValue(declareNavigationIndex));
			
			editor.open();
			
			if (editor.getReturnCode() == BigTextDialog.OK)
			{
				editee.setVariantValue(declareNavigationIndex, editor.getResult());
				
				fragmentsTable.refresh(editee, true);
			}
		}
		catch (Exception e){e.printStackTrace();}
	}

	void removeFragment(boolean retainValue)
	{
		int selectedIndex = fragmentsTable.getTableViewer().getTable().getSelectionIndex();
		
		Object selected = fragmentsTable.getSelectedObject();
		
		if (retainValue)
			property.getTaskProperty().getData().getIn().removeChild((TEMElement)selected);
		else
		{
			property.getTaskProperty().getData().getIn().getStringFragments().remove(selected);
			property.getTaskProperty().getData().getIn().reindex();
		}
		
		fragmentsTable.refresh();
		
		Object [] elements = fragmentsTable.getElements("");
		
		if (elements.length > 0)
		{
			while (selectedIndex > elements.length - 1)
				selectedIndex--;
			
			fragmentsTable.getTableViewer().setSelection(new StructuredSelection(elements[selectedIndex]));
		}
		
		fragmentSelected();
		
		setVariantsLabel();
	}
	
	void fragmentSelected()
	{
		Object selected = fragmentsTable.getSelectedObject();
		
		int fragmentCount = fragmentsTable.getTableViewer().getTable().getItemCount();
		
		Object [] elements = fragmentsTable.getElements("");
		
		int selectionIndex = fragmentsTable.getTableViewer().getTable().getSelectionIndex();
		
		boolean surroundedByParameterisedFragments = true;
		
		if (selectionIndex > 0 && ((TEMStringFragment)elements[selectionIndex - 1]).getParameter() == null)
			surroundedByParameterisedFragments = false;
		
		if (surroundedByParameterisedFragments && selectionIndex < fragmentCount - 1 && ((TEMStringFragment)elements[selectionIndex + 1]).getParameter() == null)
			surroundedByParameterisedFragments = false;
		
		insertItem.setEnabled(selected != null);
		editItem.setEnabled(selected != null);
		removeItem.setEnabled(selected != null && fragmentCount > 2 && !surroundedByParameterisedFragments);
		deleteItem.setEnabled(selected != null && fragmentCount > 2);
	}
}
