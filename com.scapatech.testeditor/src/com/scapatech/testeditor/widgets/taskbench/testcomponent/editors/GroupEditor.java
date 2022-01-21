package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;


import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.VariantsTable;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Button;

import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.GridData;

import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;


import org.eclipse.jface.dialogs.MessageDialog;

public class GroupEditor extends ElementEditor
{
	Text nameText;
	Combo pickerCombo;
	Button wrapsButton;
	Text valueText;
	
	TitlePanel wrapsTitlePanel, valueTitlePanel;
	
	GroupEditorModifyListener modifyListener;
	GroupEditorSelectionListener selectionListener;
	
	boolean readOnly;
	
	public GroupEditor(Composite parent, TEMGroup group, ScapaTreeSection section) throws TEMInvalidTestException
	{
		this(parent, group, section, true);
	}
	
    public GroupEditor(Composite parent, TEMGroup group, ScapaTreeSection section, boolean showParameters) throws TEMInvalidTestException
    {
        super(parent, group, section);
        
        readOnly = group.getUsecase().isReadOnly();
        
        TestEditorPlugin.DBG.info("Group Editor constructor - assigning widgets");

		modifyListener = new GroupEditorModifyListener();
		selectionListener = new GroupEditorSelectionListener();
		
		int style = SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER;
		if (readOnly)
			style = style | SWT.READ_ONLY;
		nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), style);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameText.setText(((TEMGroup)element).getName());
		if (!readOnly)
			nameText.addModifyListener(modifyListener);

		Composite pickerPanel = new Composite(new TitlePanel(northPanel, TestEditorPlugin.getString("GROUP_EDITOR_PICKER_PANEL")), SWT.NONE);
		pickerPanel.setBackground(getBackground());
		pickerPanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		pickerPanel.setLayout(new GridLayout(3, false));
		((GridLayout)pickerPanel.getLayout()).marginHeight = 0;
		((GridLayout)pickerPanel.getLayout()).marginWidth = 0;
		
		pickerCombo = new Combo(pickerPanel, SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		pickerCombo.setLayoutData(new GridData(GridData.FILL_BOTH));
		pickerCombo.setItems(TEMGroup.pickerNames);
		pickerCombo.select(((TEMGroup)element).getPicker());
		if (readOnly)
			pickerCombo.setEnabled(false);
		else
			pickerCombo.addSelectionListener(selectionListener);
		
		wrapsTitlePanel = new TitlePanel(pickerPanel, TestEditorPlugin.getString("GROUP_EDITOR_WRAPS_TITLE_PANEL"));
		((GridLayout)wrapsTitlePanel.getLayout()).marginHeight = 0;
		((GridLayout)wrapsTitlePanel.getLayout()).marginWidth = 0;

		wrapsButton = new Button(wrapsTitlePanel, SWT.CHECK);
		wrapsButton.setBackground(getBackground());
		wrapsButton.setSelection(((TEMGroup)element).getPickerWraps());
		wrapsButton.addSelectionListener(selectionListener);
		
		valueTitlePanel = new TitlePanel(pickerPanel, TestEditorPlugin.getString("GROUP_EDITOR_VALUE_TITLE_PANEL"));
		((GridLayout)valueTitlePanel.getLayout()).marginHeight = 0;
		((GridLayout)valueTitlePanel.getLayout()).marginWidth = 0;

		valueText = new Text(valueTitlePanel, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
		valueText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)valueText.getLayoutData()).widthHint = 50;
		valueText.setText(new Integer(((TEMGroup)element).getPickerValue()).toString());
		valueText.addModifyListener(modifyListener);
		valueText.addVerifyListener(numericVerifyListener);
		
		enablePickerControls();

		if (showParameters)
		{
			VariantsTable table = new VariantsTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("GROUP_EDITOR_VARIANTS_TABLE")), (TEMGroup)element, ((TEMGroup)element).getParameters(), section);
			table.setLayoutData(new GridData(GridData.FILL_BOTH));
	
			setMinHeight(230);
		}
		
		setContent(content);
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

	class GroupEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Group Editor - key release detected");			
			try
			{
				Object source = event.getSource();
				
				if (source == nameText)
				{
					String newName = nameText.getText();
					
					if (!((TEMGroup)element).getName().equals(newName))
					{
						((TEMGroup)element).setName(newName);
						titleLabel.setText(TestSuiteLabels.getLabel((TEMGroup)element, false));
						titleLabel.pack(true);
						titleLabel.redraw();						
						updateTree(element);
						markDirty();
					}
				}
				else if (source == valueText)
				{
					int newPickerValue = new Integer(valueText.getText()).intValue();
					
					if (((TEMGroup)element).getPickerValue() != newPickerValue)
					{
						((TEMGroup)element).setPickerValue(newPickerValue);
						updateTree(element);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException e)
			{
				//TestEditorPlugin.DBG.logVisibleError(e,"Cannot Update TestComponent",false);
				TestEditorPlugin.DBG.error("Cannot Update TestComponent");
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), e.getMessage());
			}
		}
	}
	
	class GroupEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Group Editor - widget selection detected");			
			try
			{
				Object source = e.getSource();
				
				if (source == pickerCombo)
				{
					int newPicker = pickerCombo.getSelectionIndex();
					
					if (((TEMGroup)element).getPicker() != newPicker)
					{
						((TEMGroup)element).setPicker(newPicker);
						enablePickerControls();
						markDirty();
					}
				}
				else if (source == wrapsButton)
				{
					boolean newPickerWraps = wrapsButton.getSelection();
					
					if (((TEMGroup)element).getPickerWraps() != newPickerWraps)
					{
						((TEMGroup)element).setPickerWraps(newPickerWraps);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException ex)
			{
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot Update TestComponent",false);
				TestEditorPlugin.DBG.error("Cannot Update TestComponent");
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
	
	void enablePickerControls()
	{
		wrapsButton.setEnabled(false);
		wrapsTitlePanel.getLabel().setEnabled(false);
		valueText.setEnabled(false);
		valueTitlePanel.getLabel().setEnabled(false);
		
		if (!readOnly)
			switch (pickerCombo.getSelectionIndex())
			{
				case TEMGroup.FIXED:
					valueText.setEnabled(true);
					valueTitlePanel.getLabel().setEnabled(true);
					break;
				case TEMGroup.INDEX:	
				case TEMGroup.TASK_SEQ:
				case TEMGroup.TEST_SEQ:
					wrapsButton.setEnabled(true);
					wrapsTitlePanel.getLabel().setEnabled(true);
			}
	}
}