package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;


import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.VariantsTable;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Button;

import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;

import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;

import org.eclipse.jface.dialogs.MessageDialog;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

public class ParameterEditor extends ElementEditor
{
	Text nameText, lengthText;
	Combo intentCombo;
	Combo typeCombo;
	Button variableButton, lengthButton;
	Combo groupCombo;
	
	ParameterEditorModifyListener modifyListener;
	ParameterEditorSelectionListener selectionListener;
	
	String [] types;
	
	boolean readOnly;
	
	public ParameterEditor(Composite parent, TEMParameter parameter, ScapaTreeSection section) throws TEMInvalidTestException
	{
		this(parent, parameter, section, true);
	}
    public ParameterEditor(Composite parent, TEMParameter parameter, ScapaTreeSection section, boolean showVariants) throws TEMInvalidTestException
    {
        super(parent, parameter, section);
        
		TestEditorPlugin.DBG.info("Parameter Editor constructor - assigning widgets");
		
		readOnly = parameter.getUsecase().isReadOnly();

		modifyListener = new ParameterEditorModifyListener();
		selectionListener = new ParameterEditorSelectionListener();
		
		int style = SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER;
		if (readOnly)
			style = style | SWT.READ_ONLY;
		
		nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), style);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameText.setText(((TEMParameter)element).getName());
		if (!readOnly)
			nameText.addModifyListener(modifyListener);
		
		intentCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_INTENT_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		intentCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		intentCombo.setItems(TEMSampled.intentDescriptions);
		intentCombo.select(((TEMParameter)element).getSampledIntent());
		if (readOnly)
			intentCombo.setEnabled(false);
		else
			intentCombo.addSelectionListener(selectionListener);
		

		
		typeCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_TYPE_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		typeCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		types = ((TEMTestComponentElement)element).getConnector().getTypes();

		for (int i=0; i<types.length; i++)
			typeCombo.add(ConnectorLabels.getType((TEMTestComponentElement)element, types[i]));

		for (int i=0; i<types.length; i++)
			if (((TEMParameter)element).getType().equals(types[i]))
			{
				typeCombo.select(i);
				break;
			}

		if (readOnly)
			typeCombo.setEnabled(false);
		else
			typeCombo.addSelectionListener(selectionListener);
		
		Composite lengthComposite = new Composite(new TitlePanel(northPanel, TestEditorPlugin.getString("PARAMETER_EDITOR_STRINGLENGTH")), SWT.NONE);
		lengthComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		lengthComposite.setBackground(getBackground());
		lengthComposite.setLayout(new GridLayout(2, false));
		((GridLayout)lengthComposite.getLayout()).marginHeight = 0;
		((GridLayout)lengthComposite.getLayout()).marginWidth = 0;
		lengthButton = new Button(lengthComposite, SWT.CHECK);
		lengthButton.setBackground(getBackground());
		lengthButton.addSelectionListener(selectionListener);
		lengthText = new Text(lengthComposite, SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
		lengthText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		lengthText.addModifyListener(modifyListener);
		lengthText.addVerifyListener(numericVerifyListener);
		configureLengthWidgets(true);
		
		variableButton = new Button(new TitlePanel(northPanel, TestEditorPlugin.getString("PARAMETER_EDITOR_VARIABLE_BUTTON")), SWT.CHECK);
		variableButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		variableButton.setBackground(getBackground());
		variableButton.setSelection(((TEMParameter)element).getVariable());
		if (readOnly)
			variableButton.setEnabled(false);
		else
			variableButton.addSelectionListener(selectionListener);
		
		groupCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("PARAMETER_EDITOR_GROUP_COMBO"), TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_GROUP)), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		groupCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		groupCombo.setItems(((TEMTestComponentElement)element).getDeclare().getGroupNames());
		groupCombo.add("none", 0);
		groupCombo.select(0);
		if (((TEMParameter)element).getGroup() != null)
		{
			for (int i=1; i<groupCombo.getItemCount(); i++)
			{
				if (((TEMParameter)element).getGroup().getName().equals(groupCombo.getItem(i)))
				{
					groupCombo.select(i);
					break;
				}
			}
		} 
		if (readOnly)
			groupCombo.setEnabled(false);
		else
			groupCombo.addSelectionListener(selectionListener);
		
		if (showVariants)
		{
			ArrayList parameters = new ArrayList();
			parameters.add(element);
			
			VariantsTable table = new VariantsTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("PARAMETER_EDITOR_VARIANTS_TABLE")), parameter, parameters, section);
			table.setLayoutData(new GridData(GridData.FILL_BOTH));
			
			setMinHeight(250);
		}
		
		setContent(content);
    }
    
    private void configureLengthWidgets(boolean setText)
    {
    	try
		{
    		boolean checkboxEnabled = ((TEMParameter)element).getConnector().areTypesEquivalent("string", ((TEMParameter)element).getType());
    		boolean checkboxSelected = checkboxEnabled && ((TEMParameter)element).getLength() > 0;
    		
    		lengthButton.setEnabled(checkboxEnabled && !readOnly);
    		lengthButton.setSelection(checkboxSelected);
    		if (setText)
    			lengthText.setText(checkboxSelected ? "" + ((TEMParameter)element).getLength() : "");
    		lengthText.setEnabled(checkboxSelected);
    		lengthText.setEditable(checkboxSelected && !readOnly);
		}
    	catch (TEMInvalidTestException e){}
    }
    
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		Text text = null;
		
		if (searchProperty.propertyName.equals("name"))
		{
			text = nameText;
		}

		if (text != null)
		{
			showSearchResult(searchProperty, text);
		}
	}
    
	class ParameterEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Parameter Editor - key release detected");
			try
			{
				Object source = event.getSource();
				
				if (source == nameText)
				{
					String newName = nameText.getText();
					
					if (!((TEMParameter)element).getName().equals(newName))
					{
						((TEMParameter)element).setName(newName);
						titleLabel.setText(TestSuiteLabels.getLabel((TEMParameter)element, false));						
						titleLabel.pack(true);
						titleLabel.redraw();
						
						updateTree(element);
						markDirty();
					}
				}
				else if (source == lengthText)
				{
					int newLength = 0;
					try
					{
						newLength = Integer.parseInt(lengthText.getText());
					}
					catch (NumberFormatException e){}

					if (((TEMParameter)element).getLength() != newLength)
					{
						((TEMParameter)element).setLength(newLength);
						configureLengthWidgets(false);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.error("Cannot update TestComponent");
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot update TestComponent",false);
				
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
	
	class ParameterEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Parameter Editor - widget selection detected");			
			try
			{
				Object source = e.getSource();
				
				if (source == typeCombo)
				{
					String newType = types[typeCombo.getSelectionIndex()];
					
					if (!((TEMParameter)element).getType().equals(newType))
					{
						try
						{
							((TEMParameter)element).setType(newType);
							configureLengthWidgets(true);
							markDirty();
						}
						catch (TEMInvalidTestException ex)
						{
							typeCombo.addSelectionListener(selectionListener);
							for (int i=0; i<types.length; i++)
							{
								if (((TEMParameter)element).getType().equals(types[i]))
								{
									typeCombo.select(i);
									break;
								}
							} 
							typeCombo.addSelectionListener(selectionListener);
							
							MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
						}
					}
				}
				else if (source == intentCombo)
				{
					int newIntent = intentCombo.getSelectionIndex();
					
					if (((TEMParameter)element).getSampledIntent() != newIntent)
					{
						((TEMParameter)element).setSampledIntent(newIntent);
						updateTree(element);
						markDirty();
					}
				}
				else if (source == variableButton)
				{
					boolean newVariable = variableButton.getSelection();
					
					if (((TEMParameter)element).getVariable() != newVariable)
					{
						((TEMParameter)element).setVariable(newVariable);
						markDirty();
					}
				}
				else if (source == groupCombo)
				{
					TEMGroup newGroup = ((TEMTestComponentElement)element).getDeclare().getGroup(groupCombo.getItem(groupCombo.getSelectionIndex()));
					if (((TEMParameter)element).getGroup() != newGroup)
					{
						((TEMParameter)element).setGroup(newGroup);
						refreshTree(((TEMTestComponentElement)element).getDeclare());
						markDirty();
					}
				}
				else if (source == lengthButton)
				{
					if (!lengthButton.getSelection())
					{
						((TEMParameter)element).setLength(0);
					}
					else
					{
						int len = 0;
						String val = ((TEMParameter)element).getLongestVariantValue();
						try
						{
							len = val.getBytes("UTF-8").length;
						}
						catch (UnsupportedEncodingException exc)
						{
							len = val.length();
						}
						if (len == 0)
							len = 256;
						((TEMParameter)element).setLength(len);
					}	
					markDirty();
					configureLengthWidgets(true);
				}
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.error("Cannot update TestComponent");
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot update TestComponent",false);
				
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
}
