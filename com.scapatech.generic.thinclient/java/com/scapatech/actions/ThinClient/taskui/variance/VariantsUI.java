package com.scapatech.actions.ThinClient.taskui.variance;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.mediator.ThinClient.ImportLoginsWizard;
import com.scapatech.mediator.ThinClient.ImportLoginsWizardDialog;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance.EditGroupDialog;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance.EditParameterDialog;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance.GroupDialog;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance.ParameterDialog;
import com.scapatech.ui.widgets.PersistedSashForm;

public class VariantsUI extends Composite
{
	static final String ADD_PROPERTY_TOOLTIP 		= "Select a ThinClient property whose value will be varied at runtime.";
	static final String REMOVE_PROPERTY_TOOLTIP 	= "Remove the currently selected ThinClient property from the set of those whose value will be varied at runtime";
	static final String SET_GROUP_TOOLTIP 			= "Move the Parameter associated with the selected ThinClient property into a different Group";
	static final String SET_PARAM_TOOLTIP 			= "Associate the selected ThinClient property with a different Parameter";
	static final String EDIT_GROUP_TOOLTIP			= "Edit the characteristics of the selected Group";
	static final String EDIT_PARAM_TOOLTIP			= "Edit the characteristics of the Parameter associated with the selected ThinClient property";
	
	static final String ADD_VARIANT_TOOLTIP			= "Add a new variant to the end of the table";
	static final String ADD_VARIANTS_TOOLTIP		= "Add a new variants row to the end of the table";
	static final String INSERT_VARIANT_TOOLTIP		= "Insert a new variant before the currently selected variant in the table";
	static final String INSERT_VARIANTS_TOOLTIP		= "Insert a new variants row before the currently selected row in the table";
	static final String SQUARE_VARIANTS_TOOLTIP		= "Square the table - add variants for each displayed property (column) such that all have the same number of variants (rows)";
	static final String IMPORT_VARIANTS_TOOLTIP		= "Import variants from a file, using an import wizard";
	static final String REMOVE_VARIANTS_TOOLTIP		= "Delete all selected variants";
	
	static final String id = "VarianceUI";
	
	ThinClientTask task;
	String uniqueSettingsId;
	
	PersistedSashForm sash;

	org.eclipse.swt.widgets.Group leftGroup;
	int leftGroupWidth;
	
	ParameterisedPropertiesTree propertiesTree;
	VariantsTable variantsTable;

	Composite variantsDescriptionComposite;
	Label variantsImageLabel, variantsTextLabel;
	
	ToolItem addPropertyItem, removePropertyItem, setGroupItem, setParamItem, editGroupParamItem;
	ToolItem addVariantItem, insertVariantItem, importVariantsItem, squareVariantsItem, removeVariantItem;
	
	VariantsUISelectionListener selectionListener = new VariantsUISelectionListener();
	
	String defaultLoginsFile = "";
	
	public VariantsUI(Composite parent, ThinClientTask task, String uniqueSettingsId)
	{
		super(parent, SWT.NONE);
		
		this.task = task;
		this.uniqueSettingsId = uniqueSettingsId;
		
		setLayout(new GridLayout());
		
		sash = new PersistedSashForm(this, SWT.HORIZONTAL, uniqueSettingsId == null ? null : (uniqueSettingsId + "__MainSash"), new int[]{30,70});
		sash.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		leftGroup = new org.eclipse.swt.widgets.Group(sash.getSashForm(), SWT.NONE);
		leftGroup.setText("Varied Properties");
		leftGroup.setLayout(new GridLayout(2, false));
		
		propertiesTree = new ParameterisedPropertiesTree(leftGroup, task, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + ParameterisedPropertiesTree.class.getSimpleName()));
		propertiesTree.setLayoutData(new GridData(GridData.FILL_BOTH));
		propertiesTree.getTreeViewer().getTree().addSelectionListener(selectionListener);
		
	    ToolBar toolbar = new ToolBar(leftGroup, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        addPropertyItem = new ToolItem(toolbar, SWT.PUSH);
        addPropertyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        addPropertyItem.addSelectionListener(selectionListener);
        addPropertyItem.setToolTipText(ADD_PROPERTY_TOOLTIP);
        
        removePropertyItem = new ToolItem(toolbar, SWT.PUSH);
        removePropertyItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        removePropertyItem.addSelectionListener(selectionListener);
        removePropertyItem.setToolTipText(REMOVE_PROPERTY_TOOLTIP);
        
        new ToolItem(toolbar, SWT.SEPARATOR);
		
        setGroupItem = new ToolItem(toolbar, SWT.PUSH);
        setGroupItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_GROUP));
        setGroupItem.addSelectionListener(selectionListener);
        setGroupItem.setToolTipText(SET_GROUP_TOOLTIP);

        setParamItem = new ToolItem(toolbar, SWT.PUSH);
        setParamItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER));
        setParamItem.addSelectionListener(selectionListener);
        setParamItem.setToolTipText(SET_PARAM_TOOLTIP);

        editGroupParamItem = new ToolItem(toolbar, SWT.PUSH);
        editGroupParamItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
        editGroupParamItem.addSelectionListener(selectionListener);
        editGroupParamItem.setToolTipText(EDIT_GROUP_TOOLTIP);

        org.eclipse.swt.widgets.Group rightGroup = new org.eclipse.swt.widgets.Group(sash.getSashForm(), SWT.NONE);
        rightGroup.setText("Variant Values");
        rightGroup.setLayout(new GridLayout());
		
		variantsDescriptionComposite = new Composite(rightGroup, SWT.NONE);
		variantsDescriptionComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		variantsDescriptionComposite.setLayout(new GridLayout(2, false));
		((GridLayout)variantsDescriptionComposite.getLayout()).marginWidth = 0;
		((GridLayout)variantsDescriptionComposite.getLayout()).marginHeight = 0;
		
		variantsImageLabel = new Label(variantsDescriptionComposite, SWT.NONE);
		
		variantsTextLabel = new Label(variantsDescriptionComposite, SWT.NONE);
		variantsTextLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Composite variantsTableComposite = new Composite(rightGroup, SWT.NONE);
		variantsTableComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		variantsTableComposite.setLayout(new GridLayout(2, false));
		((GridLayout)variantsTableComposite.getLayout()).marginWidth = 0;
		((GridLayout)variantsTableComposite.getLayout()).marginHeight = 0;
 
		variantsTable = new VariantsTable(variantsTableComposite, task, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + VariantsTable.class.getSimpleName()));
		variantsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		variantsTable.getTableViewer().getTable().addSelectionListener(selectionListener);
		
	    toolbar = new ToolBar(variantsTableComposite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        addVariantItem = new ToolItem(toolbar, SWT.PUSH);
        addVariantItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        addVariantItem.addSelectionListener(selectionListener);
        addVariantItem.setToolTipText(ADD_VARIANT_TOOLTIP);
        
        insertVariantItem = new ToolItem(toolbar, SWT.PUSH);
        insertVariantItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INSERT));
        insertVariantItem.addSelectionListener(selectionListener);
        insertVariantItem.setToolTipText(INSERT_VARIANT_TOOLTIP);

        squareVariantsItem = new ToolItem(toolbar, SWT.PUSH);
        squareVariantsItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SQUARE));
        squareVariantsItem.addSelectionListener(selectionListener);
        squareVariantsItem.setToolTipText(SQUARE_VARIANTS_TOOLTIP);

        importVariantsItem = new ToolItem(toolbar, SWT.PUSH);
        importVariantsItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_IMPORT));
        importVariantsItem.addSelectionListener(selectionListener);
        importVariantsItem.setToolTipText(IMPORT_VARIANTS_TOOLTIP);

        removeVariantItem = new ToolItem(toolbar, SWT.PUSH);
        removeVariantItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        removeVariantItem.addSelectionListener(selectionListener);
        removeVariantItem.setToolTipText(REMOVE_VARIANTS_TOOLTIP);
        
        sash.sashesAdded();
        
        selectProperty();
        
        sash.setDisabledAutoResizeControl(leftGroup);
	}
	
	class VariantsUISelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == addPropertyItem)
			{
				addProperty();
			}
			else if (source == removePropertyItem)
			{
				removeProperty();
			}
			else if (source == setGroupItem)
			{
				setGroup();
			}
			else if (source == setParamItem)
			{
				setParameter();
			}
			else if (source == editGroupParamItem)
			{
				editGroupParam();
			}
			else if (source == propertiesTree.getTreeViewer().getTree())
			{
				selectProperty();
			}
			else if (source == addVariantItem)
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
	
	void addProperty()
	{
		ChooseVariedDialog dialog = new ChooseVariedDialog(getShell(), task, uniqueSettingsId == null ? null : (uniqueSettingsId + "__" + ChooseVariedDialog.class.getSimpleName()));
		dialog.open();
		
		if (dialog.getReturnCode() == ChooseVariedDialog.OK)
		{
			ITaskProperty result = dialog.getResult();
			
			if (result != null)
			{
				result.getTaskProperty().generalise(true);
				propertiesTree.refresh();
				propertiesTree.getTreeViewer().setSelection(new StructuredSelection(result));
				selectProperty();
			}
		}
	}
	
	void removeProperty()
	{
		Object selected = propertiesTree.getSelectedObject();
		
		if (selected != null && selected instanceof ITaskProperty)
		{
			TEMGroup parent = (TEMGroup)propertiesTree.getParent(selected);
			
			Object [] siblings = propertiesTree.getChildren(parent);
			
			Object postSelected = parent;
			
			if (siblings.length > 1)
			{
				for (int i=0; i<siblings.length; i++)
				{
					if (selected == siblings[i])
					{
						if (i == 0)
							postSelected = siblings[i+1];
						else
							postSelected = siblings[i-1];
						
						break;
					}
				}
			}
			else
			{
				Object [] groups = propertiesTree.getElements("");
				
				if (groups.length > 1)
				{
					for (int i=0; i<groups.length; i++)
					{
						if (parent == groups[i])
						{
							if (i == 0)
								postSelected = groups[i+1];
							else
								postSelected = groups[i-1];
							
							break;
						}
					}
				}
				else
					postSelected = null;
			}
			
			((ITaskProperty)selected).getTaskProperty().generalise(false);
			
			if (postSelected != null)
				propertiesTree.getTreeViewer().setSelection(new StructuredSelection(postSelected));
			
			propertiesTree.refresh();
			
			selectProperty();
		}
	}
	
	void setGroup()
	{
		Object selected = propertiesTree.getSelectedObject();
		
		if (selected != null && selected instanceof ITaskProperty)
		{
			try
			{
				GroupDialog dialog = new GroupDialog(getShell(), task.getTC().getDeclare(), (TEMGroup)propertiesTree.getParent(selected));
				dialog.open();
				
				if (dialog.getReturnCode() == GroupDialog.OK)
				{
					String groupName = dialog.getResult();
					
					if (groupName == null)
					{
						((ITaskProperty)selected).getTaskProperty().getParameter().setGroup(null);
					}
					else
					{
						TEMGroup newGroup = task.getTC().getDeclare().getGroup(groupName);
						
						if (newGroup == null)
						{
							newGroup = new TEMGroup(task.getTC().getDeclare(), groupName);
							task.getTC().getDeclare().addGroup(newGroup);
						}
						
						((ITaskProperty)selected).getTaskProperty().getParameter().setGroup(newGroup);
					}
					
					task.markDirty();
					
					propertiesTree.refresh();
					
					selectProperty();
				}
			}
			catch (TEMInvalidTestException e){}
		}
	}
	
	void setParameter()
	{
		Object selected = propertiesTree.getSelectedObject();
		
		if (selected != null && selected instanceof ITaskProperty)
		{
			ParameterDialog dialog = new ParameterDialog(getShell(), ((ITaskProperty)selected).getTaskProperty().getParameter());
			
			dialog.open();
			
			if (dialog.getReturnCode() == GroupDialog.OK)
			{
				String parameterName = dialog.getResult();
				
				try
				{
					if (parameterName == null)
					{
						if (MessageDialog.openConfirm(getShell(), "De-Parameterise Property", "De-parameterising the selected ThinClient property has the same effect as removing it from the set of properties whose value will be varied at runtime.\n\nDo you wish to continue?"))
							removeProperty();
					}
					else
					{
						TEMParameter newParameter = task.getTC().getDeclare().getParameter(parameterName);
						
						if (newParameter == null)
						{
							newParameter = new TEMParameter(task.getTC().getDeclare(), parameterName);
							newParameter.setType(((ITaskProperty)selected).getTaskProperty().getParameter().getType());
							task.getTC().getDeclare().addParameter(newParameter);
						}
						
						((ITaskProperty)selected).getTaskProperty().setParameter(newParameter);
					}
					
					propertiesTree.refresh();
					
					selectProperty();
				}
				catch (TEMInvalidTestException x){x.printStackTrace();}
			}
		}
	}
	
	void editGroupParam()
	{
		Object selected = propertiesTree.getSelectedObject();
		
		if (selected != null)
		{
			if (selected instanceof TEMGroup)
			{
				TEMGroup group = (TEMGroup)selected;
				
				try
				{
					String groupName = group.getName();
					String backupName = group.getDeclare().getUniqueGroupName(groupName);
					
					TEMGroup backup = new TEMGroup(group.getDeclare(), backupName);
					backup.setPicker(group.getPicker());
					backup.setPickerValue(group.getPickerValue());
					backup.setPickerWraps(group.getPickerWraps());
					
					EditGroupDialog dialog = new EditGroupDialog(getShell(), group);
					dialog.open();
					
					if (dialog.getReturnCode() == EditGroupDialog.OK)
					{
						propertiesTree.refresh();
						selectProperty();
						
						task.markDirty();
					}
					else
					{
						group.setDomElement(backup.getDomElement());
						group.setName(groupName);
					}
				}
				catch (Exception x){x.printStackTrace();}
			}
			else if (selected instanceof ITaskProperty)
			{
				TEMParameter parameter = ((ITaskProperty)selected).getTaskProperty().getParameter();
				
				try
				{
					String parameterName = parameter.getName();
					String backupName = parameter.getDeclare().getUniqueParameterName(parameterName);
					
					TEMParameter backup = new TEMParameter(parameter.getParent(), backupName);
					backup.setType(parameter.getType());
					backup.setLength(parameter.getLength());
					backup.setSampledIntent(parameter.getSampledIntent());
					backup.setVariable(parameter.getVariable());
					ArrayList<String> backupVariantValues = new ArrayList<String>();
					ArrayList variants = parameter.getVariants();
					for (int i=0; i<variants.size(); i++)
						backupVariantValues.add(((TEMParameterChild)variants.get(i)).getValue());
					
					EditParameterDialog dialog = new EditParameterDialog(getShell(), parameter, task.getController());
					dialog.open();
					
					if (dialog.getReturnCode() == EditGroupDialog.OK)
					{
						propertiesTree.refresh();
						selectProperty();
						
						task.markDirty();
					}
					else
					{
						parameter.setName(parameterName);
						
						parameter.setType(backup.getType());
						parameter.setLength(backup.getLength());
						parameter.setSampledIntent(backup.getSampledIntent());
						parameter.setVariable(backup.getVariable());
						
						for (int i=0; i<variants.size(); i++)
							((TEMParameterChild)variants.get(i)).setValue(backupVariantValues.get(i));
					}
				}
				catch (Exception x){x.printStackTrace();}
			}
		}
	}

	void selectProperty()
	{
		Object selected = propertiesTree.getSelectedObject();
		
		if (selected == null)
		{
			variantsImageLabel.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_INFO));
			variantsTextLabel.setText("No properties are varied");
		}
		else if (selected instanceof TEMGroup)
		{
			TEMGroup g = (TEMGroup)selected;
			variantsImageLabel.setImage(TestSuiteImages.getImage(g));
			variantsTextLabel.setText("Group: '" + g.getName() + "' (" + g.describePicker() + ")");
		}
		else
		{
			TEMParameter p = ((ITaskProperty)selected).getTaskProperty().getParameter();
			variantsImageLabel.setImage(TestSuiteImages.getImage(p));
			variantsTextLabel.setText("Parameter: '" + p.getName() + "' (Type: " + p.getType() + ")");
		}
		
		variantsDescriptionComposite.layout(true);
		
		variantsTable.setSource(selected);
		variantsTable.refresh();
		
		boolean propertySelected = selected != null && selected instanceof ITaskProperty;
		boolean readOnly = task.isReadOnly();
		addPropertyItem.setEnabled(!readOnly);
		removePropertyItem.setEnabled(!readOnly && propertySelected);
		setGroupItem.setEnabled(!readOnly && propertySelected);
		setParamItem.setEnabled(!readOnly && propertySelected);
		editGroupParamItem.setEnabled(selected != null);
		editGroupParamItem.setToolTipText(propertySelected ? EDIT_PARAM_TOOLTIP : EDIT_GROUP_TOOLTIP);
		
		boolean multi = variantsTable.hasMultipleProperties();
		
		addVariantItem.setEnabled(!readOnly && selected != null);
		insertVariantItem.setEnabled(!readOnly && selected != null);
		addVariantItem.setToolTipText(multi ? ADD_VARIANTS_TOOLTIP : ADD_VARIANT_TOOLTIP);
		insertVariantItem.setToolTipText(multi ? INSERT_VARIANTS_TOOLTIP : INSERT_VARIANT_TOOLTIP);
		
		importVariantsItem.setEnabled(!readOnly && selected != null);
		squareVariantsItem.setEnabled(!readOnly && selected != null && variantsTable.needsSquared());
		removeVariantItem.setEnabled(!readOnly && selected != null);
		variantsTable.setEnabled(selected != null);
		
		selectVariant();
	}
	
	void selectVariant()
	{
		if (task.isReadOnly())
		{
			removeVariantItem.setEnabled(false);	
			insertVariantItem.setEnabled(false);
		}
		else
		{
			List selected = variantsTable.getSelectedObjects();
			
			boolean containsSampled = false;
			
			Object [] variants = variantsTable.getElements("");
			
			if (variants.length > 0)
				containsSampled = selected.contains(variants[0]);
			
			removeVariantItem.setEnabled(selected.size() > 0 && !containsSampled);
			insertVariantItem.setEnabled(selected.size() == 1 && !containsSampled);
		}
	}
	
	void addVariant()
	{
		task.addVariant(variantsTable.getSource());
		variantsTable.refresh();
		propertiesTree.refresh();
	}
	
	void insertVariant()
	{
		task.insertVariant(variantsTable.getSource(), ((Integer)variantsTable.getSelectedObject()).intValue());
		
		variantsTable.refresh();
		propertiesTree.refresh();
	}
	
	void squareVariants()
	{
		task.squareParameters((TEMGroup)variantsTable.getSource(), -1);

		variantsTable.refresh();
		propertiesTree.refresh();
		
		selectProperty();
	}
	
	private void importVariants()
	{
		ImportLoginsWizard wiz = new ImportLoginsWizard(task.getParameters(null), defaultLoginsFile);
		ImportLoginsWizardDialog wizDialog = new ImportLoginsWizardDialog(getShell(), wiz);
		wizDialog.open();
		
		defaultLoginsFile = wiz.getDefaultLoginsFile();
		
		if (wiz.hasChanged())
		{
			variantsTable.refresh();
			propertiesTree.refresh();
			
			selectProperty();
			
			task.markDirty();
		}
	}
	
	void removeVariants()
	{
		List selected = variantsTable.getSelectedObjects();
		
		variantsTable.refresh(); // forces any currently open text cell editor closed
		
		int [] indices = new int[selected.size()];
		
		int maxIndex = 0;
		
		for (int i=0; i<selected.size(); i++)
		{
			indices[i] = ((Integer)selected.get(i)).intValue();
			maxIndex = indices[i] > maxIndex ? indices[i] : maxIndex;
		}
		
		maxIndex -= selected.size() - 1;
			
		task.removeVariant(variantsTable.getSource(), indices);
		
		variantsTable.refresh();
		propertiesTree.refresh();
		
		int itemCount = variantsTable.getTableViewer().getTable().getItemCount();
		
		maxIndex = maxIndex >= itemCount ? itemCount-1 : maxIndex;
		
		variantsTable.getTableViewer().getTable().setSelection(maxIndex);
		
		selectVariant();
	}
}
