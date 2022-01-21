package com.scapatech.testeditor.widgets.testcomponent.template;

import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.mediator.ThinClient.ImportLoginsWizard;
import com.scapatech.mediator.ThinClient.ImportLoginsWizardDialog;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;

public class VariableParametersWidget extends Composite
{
	static final String ADD_VARIANT_TOOLTIP			= "Add a new variant to the end of the table";
	static final String ADD_VARIANTS_TOOLTIP		= "Add a new variants row to the end of the table";
	static final String INSERT_VARIANT_TOOLTIP		= "Insert a new variant before the currently selected variant in the table";
	static final String INSERT_VARIANTS_TOOLTIP		= "Insert a new variants row before the currently selected row in the table";
	static final String SQUARE_VARIANTS_TOOLTIP		= "Square the table - add variants for each displayed property (column) such that all have the same number of variants (rows)";
	static final String IMPORT_VARIANTS_TOOLTIP		= "Import variants from a file, using an import wizard";
	static final String REMOVE_VARIANTS_TOOLTIP		= "Delete all selected variants";

	IEditorFrame parentEditor;
	TEMTestComponent testComponent;
	VariableParametersArrayList vp;
	
	VariableParametersTable variantsTable;
	ToolItem addVariantItem, insertVariantItem, importVariantsItem, squareVariantsItem, removeVariantItem;
	ToolItem selectNextItem, selectPreviousItem;
	
	VariantsUISelectionListener selectionListener = new VariantsUISelectionListener();
	
	String defaultImportFile = "";
	
	public VariableParametersWidget(Composite parent, TEMTestComponent testComponent, VariableParametersArrayList vp, IEditorFrame parentEditor)
	{
		super(parent, SWT.NONE);
		
		this.testComponent = testComponent;
		this.vp = vp;
		this.parentEditor = parentEditor;
		
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		
		variantsTable = new VariableParametersTable(this, testComponent, vp, parentEditor);
		variantsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		ToolBar toolbar = new ToolBar(this, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        addVariantItem = new ToolItem(toolbar, SWT.PUSH);
        addVariantItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        addVariantItem.setToolTipText(ADD_VARIANT_TOOLTIP);
        
        insertVariantItem = new ToolItem(toolbar, SWT.PUSH);
        insertVariantItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INSERT));
        insertVariantItem.setToolTipText(INSERT_VARIANT_TOOLTIP);

        squareVariantsItem = new ToolItem(toolbar, SWT.PUSH);
        squareVariantsItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SQUARE));
        squareVariantsItem.setToolTipText(SQUARE_VARIANTS_TOOLTIP);

        importVariantsItem = new ToolItem(toolbar, SWT.PUSH);
        importVariantsItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_IMPORT));
        importVariantsItem.setToolTipText(IMPORT_VARIANTS_TOOLTIP);

        removeVariantItem = new ToolItem(toolbar, SWT.PUSH);
        removeVariantItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        removeVariantItem.setToolTipText(REMOVE_VARIANTS_TOOLTIP);
        
        if (testComponent.isReadOnly())
        {
        	addVariantItem.setEnabled(false);
            insertVariantItem.setEnabled(false);
            squareVariantsItem.setEnabled(false);
            importVariantsItem.setEnabled(false);
            removeVariantItem.setEnabled(false);
        }
        else
        {
        	variantsTable.getTableViewer().getTable().addSelectionListener(selectionListener);
        	
	        addVariantItem.addSelectionListener(selectionListener);
	        insertVariantItem.addSelectionListener(selectionListener);
	        squareVariantsItem.addSelectionListener(selectionListener);
	        importVariantsItem.addSelectionListener(selectionListener);
	        removeVariantItem.addSelectionListener(selectionListener);
        }
	}
	
	class VariantsUISelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == addVariantItem)
			{
				addVariant();
			}
			else if (source == insertVariantItem)
			{
				insertVariant();
			}
			else if (source == importVariantsItem)
			{
				importVariants();
			}
			else if (source == squareVariantsItem)
			{
				squareVariants();
			}
			else if (source == removeVariantItem)
			{
				removeVariants();
			}
			else if (source == variantsTable.getTableViewer().getTable())
			{
				selectVariant();
			}
		}
	}

	void selectVariant()
	{
		List<?> selected = variantsTable.getSelectedObjects();
		
		boolean containsSampled = false;
		
		Object [] variants = variantsTable.getElements("");
		
		if (variants.length > 0)
			containsSampled = selected.contains(variants[0]);
		
		removeVariantItem.setEnabled(selected.size() > 0 && !containsSampled);
		insertVariantItem.setEnabled(selected.size() == 1 && !containsSampled);
	}
	
	void addVariant()
	{
		vp.addVariant();
		variantsTable.refresh();
		
		updateTestComponent();
	}
	
	void insertVariant()
	{
		vp.insertVariant(((Integer)variantsTable.getSelectedObject()).intValue());
		variantsTable.refresh();
		
		updateTestComponent();
	}
	
	void squareVariants()
	{
		vp.squareParameters(-1);
		variantsTable.refresh();
		
		selectVariant();
		
		updateTestComponent();
	}
	
	private void importVariants()
	{
		ImportLoginsWizard wiz = new ImportLoginsWizard(vp, defaultImportFile);
		ImportLoginsWizardDialog wizDialog = new ImportLoginsWizardDialog(getShell(), wiz);
		wizDialog.open();
		defaultImportFile = wiz.getDefaultLoginsFile();
		variantsTable.refresh();
		
		selectVariant();
		
		updateTestComponent();
	}
	
	void removeVariants()
	{
		List<?> selected = variantsTable.getSelectedObjects();
		
		variantsTable.refresh(); // forces any currently open text cell editor closed
		
		int [] indices = new int[selected.size()];
		
		int maxIndex = 0;
		
		for (int i=0; i<selected.size(); i++)
		{
			indices[i] = ((Integer)selected.get(i)).intValue();
			maxIndex = indices[i] > maxIndex ? indices[i] : maxIndex;
		}
		
		maxIndex -= selected.size() - 1;
			
		vp.removeVariant(variantsTable.getSource(), indices);
		
		variantsTable.refresh();
		
		int itemCount = variantsTable.getTableViewer().getTable().getItemCount();
		
		maxIndex = maxIndex >= itemCount ? itemCount-1 : maxIndex;
		
		variantsTable.getTableViewer().getTable().setSelection(maxIndex);
		
		selectVariant();
		
		updateTestComponent();
	}
	
	void updateTestComponent()
	{
		if (parentEditor != null && testComponent != null)
		{
			try
			{
				testComponent.applyGroupTemplate(vp.get(0).getGroup());
				parentEditor.markDirty();
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
	}
}
