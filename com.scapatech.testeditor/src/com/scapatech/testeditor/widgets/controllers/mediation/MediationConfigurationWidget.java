package com.scapatech.testeditor.widgets.controllers.mediation;

import java.util.Enumeration;
import java.util.List;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableItem;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class MediationConfigurationWidget extends Composite implements SelectionListener
{
	public static String CUSTOMISED_PARAMETERS = "ExpandedNodes";
	
	static final String ADD_PARAMETER_TOOLTIP 			= "Add a new Parameter to the set.";
	static final String REMOVE_PARAMETER_TOOLTIP 		= "Remove the currently selected Parameter.";
	static final String EDIT_PARAMETER_TOOLTIP 			= "Edit the currently selected Parameter.";
	static final String RESET_PARAMETERS_TOOLTIP 		= "Reset Parameters to defaults.";
	
	ComponentMediation mediation;

	ParametersTable parametersTable;
	
	ToolItem addParamButton, removeParamButton, editParamButton, resetParamsButton;
	
	boolean enabled = true;
	
	public MediationConfigurationWidget(Composite parent, ComponentMediation mediation)
	{
		super(parent, SWT.NONE);
		
		this.mediation = mediation;
		
		setLayout(new GridLayout(2, false));
		
		parametersTable = new ParametersTable(this);
		parametersTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
	    ToolBar toolbar = new ToolBar(this, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
	    addParamButton = new ToolItem(toolbar, SWT.PUSH);
	    addParamButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
	    addParamButton.addSelectionListener(this);
	    addParamButton.setToolTipText(ADD_PARAMETER_TOOLTIP);
        
	    removeParamButton = new ToolItem(toolbar, SWT.PUSH);
	    removeParamButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
	    removeParamButton.addSelectionListener(this);
	    removeParamButton.setToolTipText(REMOVE_PARAMETER_TOOLTIP);

	    editParamButton = new ToolItem(toolbar, SWT.PUSH);
	    editParamButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_EDIT));
	    editParamButton.addSelectionListener(this);
	    editParamButton.setToolTipText(EDIT_PARAMETER_TOOLTIP);
	    
	    new ToolItem(toolbar, SWT.SEPARATOR);
	    
	    resetParamsButton = new ToolItem(toolbar, SWT.PUSH);
	    resetParamsButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_RELOAD));
	    resetParamsButton.addSelectionListener(this);
	    resetParamsButton.setToolTipText(RESET_PARAMETERS_TOOLTIP);

	    enableButtons();
	}
	
	class ParametersTable extends TableAdapter
	{
		public ParametersTable(Composite parent)
		{
			super(parent, SWT.FULL_SELECTION | SWT.MULTI, true, mediation.getComponent().getUniqueSettingsId() + "_" + mediation.getId());
			
			getTableViewer().getTable().setHeaderVisible(true);
			getTableViewer().getTable().setLinesVisible(false);
		}

		public TreebleColumn[] getColumns()
		{
			return new TreebleColumn []{new TreebleColumn("Parameters", TreebleColumn.EXPAND_AUTO, false)};
		}

		public Object[] getElements(Object inputObject)
		{
			String [] parameters = new String[0];
			
			try
			{
				parameters = new String[mediation.getControllerTask().getMediatorParametersCount(mediation.getId())];
				for (int i=0; i<parameters.length; i++)
					parameters[i] = mediation.getControllerTask().getMediatorParameter(mediation.getId(), i);
			}
			catch (ScapaJapiException e){}
			
			return parameters;
		}
		
		public String getStringValue(Object element, int column)
		{
			return (String)element;
		}
		
		public void putDialogSettings(IDialogSettings dialogSettings)
		{
			try
			{
				IDialogSettings [] sections = dialogSettings.getSections();
				for (int i=0; i<sections.length; i++)
				{
					String [] customParameters = sections[i].getArray(CUSTOMISED_PARAMETERS);
					
					if (customParameters.length > 0)
					{
						try
						{
							mediation.getControllerTask().removeAllMediatorParameters(mediation.getId());
							
							for (int j=0; j<customParameters.length; j++)
								mediation.getControllerTask().addMediatorParameter(mediation.getId(), customParameters[j]);
						}
						catch (ScapaJapiException e){}
					}
				}
			}
			catch (Exception e){}
			
			super.putDialogSettings(dialogSettings);
		}
		
		public void getDialogSettings(IDialogSettings dialogSettings)
		{
			super.getDialogSettings(dialogSettings);
			
			Enumeration keys = getModelSettings().keys();
			
			while(keys.hasMoreElements())
			{
				String key = (String)keys.nextElement();
				
				IDialogSettings section = dialogSettings.addNewSection(key);
				
				TableItem [] customParameters = getTableViewer().getTable().getItems();
				
				String [] customParametersSetting = new String[customParameters.length];
				
				for (int i=0; i<customParameters.length; i++)
					customParametersSetting[i] = customParameters[i].getText();
			
				section.put(CUSTOMISED_PARAMETERS, customParametersSetting);
			}
		}
		
		public void selectionChanged(SelectionChangedEvent e)
		{
			super.selectionChanged(e);
			
			if (enabled)
				enableButtons();
		}
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
		Object src = e.getSource();
		
		if (src == addParamButton)
			addParameter();
		else if (src == removeParamButton)
			removeParameter();
		else if (src == editParamButton)
			editParameter();
		else if (src == resetParamsButton)
			resetParameters();
	}
	
	void enableButtons()
	{
		if (enabled)
		{
			if (!addParamButton.isEnabled())
				addParamButton.setEnabled(true);
			
			List selected = parametersTable.getSelectedObjects();
			
			boolean removeEnabled = true;
			boolean editEnabled = true;
			
			if (selected == null || selected.size() == 0)
			{
				removeEnabled = false;
				editEnabled = false;
			}
			else if (selected.size() > 1)
			{
				editEnabled = false;
			}
			
			removeParamButton.setEnabled(removeEnabled);
			editParamButton.setEnabled(editEnabled);
			
			try
			{
				resetParamsButton.setEnabled(!mediation.getControllerTask().isMediatorUsingDefaultParameters(mediation.getId()));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		else
		{
			if (addParamButton.isEnabled())
				addParamButton.setEnabled(false);
			if (removeParamButton.isEnabled())
				removeParamButton.setEnabled(false);
			if (editParamButton.isEnabled())
				editParamButton.setEnabled(false);
			if (resetParamsButton.isEnabled())
				resetParamsButton.setEnabled(false);
		}
	}
	
	private void addParameter()
	{
		BigTextDialog dialog = new BigTextDialog(getShell(), "Add Parameter", "");
		
		dialog.open();
		
		if (dialog.getReturnCode() == BigTextDialog.OK)
		{
			try
			{
				mediation.getControllerTask().addMediatorParameter(mediation.getId(), dialog.getResult());
				
				parametersTable.refresh();
				
				setParametersTableSelection(parametersTable.getTableViewer().getTable().getItemCount() - 1);
				
				parametersTable.getSettings().save();
			}
			catch (ScapaJapiException e)
			{
				MessageDialog.openError(getShell(), "Add Parameter Failed", e.getMessage());
			}
		}
	}
	
	private void removeParameter()
	{
		List<?> selection = parametersTable.getSelectedObjects();
		
		if (selection.size() > 0)
		{
			int selectedIndex = parametersTable.getTableViewer().getTable().getSelectionIndex();
			
			int [] selectedIndices = parametersTable.getTableViewer().getTable().getSelectionIndices();
			
			try
			{
				for (int i=0; i<selection.size(); i++)
				{
					mediation.getControllerTask().removeMediatorParameter(mediation.getId(), (String)selection.get(i));
					
					if (i < selectedIndices.length && selectedIndices[i] < selectedIndex)
						selectedIndex = selectedIndices[i];
				}
			}
			catch (ScapaJapiException e)
			{
				MessageDialog.openError(getShell(), "Remove Parameter(s) Failed", e.getMessage());
			}
			
			parametersTable.refresh();
			
			setParametersTableSelection(selectedIndex);
			
			parametersTable.getSettings().save();
		}
	}
	
	private void editParameter()
	{
		String originalValue = (String)parametersTable.getSelectedObject();
		if (originalValue != null)
		{
			int selectionIndex = parametersTable.getTableViewer().getTable().getSelectionIndex();
			
			BigTextDialog dialog = new BigTextDialog(getShell(), "Edit Parameter", originalValue);
			
			dialog.open();
			
			if (dialog.getReturnCode() == BigTextDialog.OK)
			{
				String newValue = dialog.getResult();
				
				if (!newValue.equals(originalValue))
				{
					try
					{
						mediation.getControllerTask().replaceMediatorParameter(mediation.getId(), originalValue, newValue);
						
						parametersTable.refresh();
						
						setParametersTableSelection(selectionIndex);

						parametersTable.getSettings().save();
					}
					catch (ScapaJapiException e)
					{
						MessageDialog.openError(getShell(), "Replace Parameter Failed", e.getMessage());
					}
				}
			}
		}
	}
	
	private void resetParameters()
	{
		try
		{
			int selectionIndex = parametersTable.getTableViewer().getTable().getSelectionIndex();
			
			mediation.getControllerTask().resetMediatorParameters(mediation.getId());
			
			parametersTable.refresh();
			
			setParametersTableSelection(selectionIndex);
			
			parametersTable.getSettings().save();
		}
		catch (ScapaJapiException e)
		{
			MessageDialog.openError(getShell(), "Reset Parameters Failed", e.getMessage());
		}
	}
	
	private void setParametersTableSelection(int index)
	{
		if (index >= 0)
		{
			int itemCount = parametersTable.getTableViewer().getTable().getItemCount();
			if (itemCount > 0)
			{	
				if (index >= itemCount)
					index = itemCount - 1;
			
				parametersTable.getTableViewer().getTable().setSelection(index);
			}
		}
		
		enableButtons();
	}
	
	public void enableConfiguration(boolean enabled) 
	{
		this.enabled = enabled;
		enableButtons();
	}
}

