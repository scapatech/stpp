package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;



import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.Combo;

import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;

import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;

import org.eclipse.jface.dialogs.MessageDialog;

public class SampledEditor extends ElementEditor
{
	//Combo intentCombo;
	Text valueText;
	
	SampledEditorModifyListener modifyListener;
	//SampledEditorSelectionListener selectionListener;
	
    public SampledEditor(Composite parent, TEMSampled sampled, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, sampled, section);
        
		TestEditorPlugin.DBG.info("Sampled Editor constructor");
		
		boolean readOnly = sampled.getUsecase().isReadOnly();
        
		modifyListener = new SampledEditorModifyListener();
		//selectionListener = new SampledEditorSelectionListener();
		
		/*
		intentCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_INTENT_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		intentCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		intentCombo.setItems(TEMSampled.intentDescriptions);
		intentCombo.select(((TEMSampled)element).getIntent());
		if (readOnly)
			intentCombo.setEnabled(false);
		else
			intentCombo.addSelectionListener(selectionListener);
		*/
		
		int maxWrap = 5120;
		int style =  ( (sampled.getValue()).length() > maxWrap ? SWT.H_SCROLL : SWT.WRAP) | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI;

		if (readOnly)
			style = style | SWT.READ_ONLY;
		
		//valueText = new Text(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("GENERIC_VALUE_TEXT")), style);
		valueText = new Text(centerPanel, style);
		valueText.setText(sampled.getValue());
		//valueText.setLayoutData(new GridData(GridData.FILL_BOTH));
		if (!readOnly)
			valueText.addModifyListener(modifyListener);
		
		setMinHeight(150);
		
		setContent(content);
    }
    
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		Text text = null;
		
		if (searchProperty.propertyName.equals("value"))
		{
			text = valueText;
		}

		if (text != null)
		{
			showSearchResult(searchProperty, text);
		}
	}
    
    
	class SampledEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Sampled Editor - key release detected");			
			try
			{
				Object source = event.getSource();
				
				if (source == valueText)
				{
					((TEMSampled)element).setValue(valueText.getText());
					
					markDirty();
					refreshTree(element);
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
	
	/*
	class SampledEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Sampled Editor - widget selected detected");			
			try
			{
				Object source = e.getSource();
				
				if (source == intentCombo)
				{
					int newIntent = intentCombo.getSelectionIndex();
					
					if (((TEMSampled)element).getIntent() != newIntent)
					{
						((TEMSampled)element).setIntent(newIntent);
						updateTree(element);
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
	*/
	
}
