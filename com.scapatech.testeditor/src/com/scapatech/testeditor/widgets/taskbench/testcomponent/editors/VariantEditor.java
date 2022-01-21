package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;



import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import org.eclipse.swt.layout.GridData;

import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;

import org.eclipse.jface.dialogs.MessageDialog;

public class VariantEditor extends ElementEditor
{
	Text valueText;
	
	VariantEditorModifyListener modifyListener;
	
    public VariantEditor(Composite parent, TEMVariant variant, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, variant, section);
        
		TestEditorPlugin.DBG.info("Variant Editor constructor");        

		boolean readOnly = variant.getUsecase().isReadOnly();
		
		modifyListener = new VariantEditorModifyListener();
		
		int lenValue = (variant.getValue()).length();
		int maxWrap = 5120;
		int style = (lenValue > maxWrap ? SWT.H_SCROLL : SWT.WRAP)| SWT.V_SCROLL | SWT.BORDER | SWT.MULTI;

		if (readOnly)
			style = style | SWT.READ_ONLY;

		//valueText = new Text(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("GENERIC_VALUE_TEXT")), style);
		valueText = new Text(centerPanel, style);
		valueText.setText(variant.getValue());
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
    
	class VariantEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Variant Editor - key release detected");			
			try
			{
				Object source = event.getSource();
				
				if (source == valueText)
				{
					((TEMVariant)element).setValue(valueText.getText());
					
					markDirty();
					refreshTree(element);
				}
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.error("Cannot Update TestComponent");
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot Update TestComponent",false);
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
}
