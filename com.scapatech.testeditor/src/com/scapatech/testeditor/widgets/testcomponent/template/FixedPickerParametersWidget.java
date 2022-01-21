package com.scapatech.testeditor.widgets.testcomponent.template;

import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;

public class FixedPickerParametersWidget extends Composite implements ISelectionChangedListener
{
	static final String SELECT_NEXT_TOOLTIP			= "Select next row of variants";
	static final String SELECT_PREV_TOOLTIP			= "Select previous row of variants";

	TEMTestComponent testComponent;
	IEditorFrame parentEditor;
	VariableParametersArrayList vp;
	
	FixedPickerParametersTable variantsTable;
	ToolItem selectNextItem, selectPreviousItem;
	
	VariantsUISelectionListener selectionListener = new VariantsUISelectionListener();
	
	public FixedPickerParametersWidget(Composite parent, TEMTestComponent testComponent, VariableParametersArrayList vp, IEditorFrame parentEditor)
	{
		super(parent, SWT.NONE);
		
		this.testComponent = testComponent;
		this.vp = vp;
		this.parentEditor = parentEditor;
		
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		
		variantsTable = new FixedPickerParametersTable(this, vp);
		variantsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		variantsTable.getTableViewer().getTable().addSelectionListener(selectionListener);
		
		variantsTable.getTableViewer().getTable().setBackground(testComponent.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_DISABLED_BACKGROUND);
		
		ToolBar toolbar = new ToolBar(this, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
    	selectPreviousItem = new ToolItem(toolbar, SWT.PUSH);
    	selectPreviousItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_UP));
    	selectPreviousItem.addSelectionListener(selectionListener);
    	selectPreviousItem.setToolTipText(SELECT_NEXT_TOOLTIP);
    	
    	selectNextItem = new ToolItem(toolbar, SWT.PUSH);
    	selectNextItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_DOWN));
    	selectNextItem.addSelectionListener(selectionListener);
    	selectNextItem.setToolTipText(SELECT_PREV_TOOLTIP);
    	
    	variantsTable.getTableViewer().setSelection(new StructuredSelection(new Integer(vp.get(0).getGroup().getPickerValue() + 1)));
    	configureButtons();
    	
    	if (!testComponent.isReadOnly())
    		variantsTable.getTableViewer().addSelectionChangedListener(this);
	}
	
	class VariantsUISelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == selectPreviousItem)
				selectPreviousItem();
			else if (source == selectNextItem)
				selectNextItem();
		}
	}

	void selectPreviousItem()
	{
		variantsTable.getTableViewer().setSelection(new StructuredSelection(new Integer(variantsTable.getTableViewer().getTable().getSelectionIndex())));
	}
	
	void selectNextItem()
	{
		variantsTable.getTableViewer().setSelection(new StructuredSelection(new Integer(variantsTable.getTableViewer().getTable().getSelectionIndex() + 2)));
	}

	public void selectionChanged(SelectionChangedEvent event) 
	{
		Object source = event.getSource();
		
		if (source == variantsTable.getTableViewer())
			configureButtons();
		
		if (parentEditor != null)
		{
			try
			{
				Integer selected = (Integer)((StructuredSelection)variantsTable.getTableViewer().getSelection()).getFirstElement();
				vp.get(0).getGroup().setPickerValue(selected.intValue() - 1);
				testComponent.applyGroupTemplate(vp.get(0).getGroup());
				parentEditor.markDirty();
			}
			catch (Exception e){e.printStackTrace();}
		}
	}
	
	void configureButtons()
	{
		int selectionIndex = variantsTable.getTableViewer().getTable().getSelectionIndex();
		
		selectPreviousItem.setEnabled(!testComponent.isReadOnly() && selectionIndex > 0);
		
		selectNextItem.setEnabled(!testComponent.isReadOnly() && selectionIndex < vp.getMaxVariantCount() - 2);
	}
}
