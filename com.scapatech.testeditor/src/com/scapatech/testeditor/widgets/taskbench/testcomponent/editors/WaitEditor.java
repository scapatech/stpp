package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;


import java.util.Hashtable;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;

public class WaitEditor extends ElementEditor implements DeclareDisplayer
{
	Combo typeCombo;
	Text durationText;
	Combo parameterCombo;
	
	DeclareNavigator declareNavigator;

	Hashtable parameterNamesHashtable = new Hashtable();
	String [] parameterNames;
	
	WaitEditorModifyListener modifyListener;
	WaitEditorSelectionListener selectionListener;
	WaitEditorFocusListener focusListener;	
	
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	boolean readOnly;
	
    public WaitEditor(Composite parent, TEMWait wait, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, wait, section);
        
		TestEditorPlugin.DBG.info("Wait Element Editor constructor");

		test = wait.getTest();
		usecase = wait.getUsecase();
		readOnly = usecase.isReadOnly();
		
		modifyListener = new WaitEditorModifyListener();
		selectionListener = new WaitEditorSelectionListener();
		focusListener = new WaitEditorFocusListener();		
		
		typeCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("WAIT_EDITOR_TYPE_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		typeCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		typeCombo.setItems(TEMWait.typeDescriptions);
		typeCombo.select(((TEMWait)element).getType());
		if (readOnly)
			typeCombo.setEnabled(false);
		else
			typeCombo.addSelectionListener(selectionListener);
		
		int style = SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER;
		if (readOnly)
			style = style | SWT.READ_ONLY;
		durationText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("WAIT_EDITOR_DURATION_TEXT")), style);
		durationText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		displayValue();
		if (!readOnly)
		{
			durationText.addModifyListener(modifyListener);
			durationText.addVerifyListener(numericVerifyListener);
			durationText.addFocusListener(focusListener);
		}
		
		parameterCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("WAIT_EDITOR_PARAMETER_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		parameterCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		// Set up a little hashtable mapping parameter names to their presentation names (name + type)
		parameterNames = ((TEMTestComponentElement)element).getDeclare().getSortedParameterNamesPlusNone("int");
		for (int i=0; i<parameterNames.length; i++)
		{
			if (i==0)
				parameterNamesHashtable.put(parameterNames[i], parameterNames[i]);
			else
				parameterNamesHashtable.put(parameterNames[i], parameterNames[i] + " (" + ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[i]).getType() + ")");
			
			parameterCombo.add((String)parameterNamesHashtable.get(parameterNames[i]));
		}

		TEMParameter parameter = ((TEMWait)element).getParameter();
		if (parameter == null)
		{
			parameterCombo.select(0);
		}
		else
		{
			parameterCombo.select(parameterCombo.indexOf((String)parameterNamesHashtable.get(parameter.getName())));
		}
		if (readOnly)
			parameterCombo.setEnabled(false);
		else
			parameterCombo.addSelectionListener(selectionListener);
		
		TitlePanel declarePanel = new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":");
		//declarePanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		declareNavigator = new DeclareNavigator(((TEMTestComponentElement)element).getUsecase(), declarePanel, this);
		declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareNavigator.setZoomable(false);
		declareNavigator.setVariantCount(((TEMWait)element).getDeclare().getMaxVariantCount() - 1);

		setMinHeight(180);
		
		setContent(content);
    }
    
	public void displayParameter()
	{
		displayValue();
	}
	
	public void displayValue()
	{
		String value = ((TEMWait)element).getVariantValue(test.getDeclareNavigationIndex(usecase));
    	
		if (value != null)
		{
			durationText.setEnabled(true);
			durationText.setText(value);
		}
		else
		{
			durationText.setEnabled(false);
			durationText.removeVerifyListener(numericVerifyListener);
			durationText.setText(TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS"));
			durationText.addVerifyListener(numericVerifyListener);
		}
	}
    
	class WaitEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Wait Editor - key release detected");			
			try
			{
				Object source = event.getSource();
				
				if (source == durationText)
				{
					String newValue = durationText.getText();
					if (newValue.equals(""))
						return; 
					
					if (!((TEMWait)element).getVariantValue(test.getDeclareNavigationIndex(usecase)).equals(newValue))
					{
						((TEMWait)element).setVariantValue(test.getDeclareNavigationIndex(usecase), newValue);
						updateTree(element);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException ex)
			{
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
	
	class WaitEditorFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent e)
		{
			Object source = e.getSource();
			if (source == durationText)
			{
				if (durationText.getText().equals(""))
				{
					durationText.setText(""+((TEMWait)element).getDuration());
				}	
			} 	
		}	
	}
	
	class WaitEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Wait Editor - widget selection detected");			
			try
			{
				Object source = e.getSource();
				
				if (source == typeCombo)
				{
					int newType = typeCombo.getSelectionIndex();
					
					if (((TEMWait)element).getType() != newType)
					{
						((TEMWait)element).setType(newType);
						updateTree(element);
						markDirty();
					}
				}
				else if (source == parameterCombo)
				{
					TEMParameter parameter = null;
					int selectedIndex = parameterCombo.getSelectionIndex();
					if (selectedIndex != 0)
					{
						parameter = ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[selectedIndex]);
					}
					
					((TEMWait)element).setParameter(parameter);
					
					markDirty();
					refreshTree(element);
					
					imageLabel.setImage(TestSuiteImages.getImage(element));
					displayParameter();
				}
			}
			catch (TEMInvalidTestException ex)
			{
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot Updated TestComponent",false);
				TestEditorPlugin.DBG.error("Cannot Updated TestComponent");				
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
	
	
    public void dispose()
    {
    	if (declareNavigator != null && !declareNavigator.isDisposed())
    		declareNavigator.dispose();
    	
    	super.dispose();
    }
}