package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import java.util.Hashtable;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;

public class StringEditor extends ElementEditor implements DeclareDisplayer
{
	//Text intentText;
	//Text typeText;
	Combo parameterCombo;
	
	Text valueText;
	
	DeclareNavigator declareNavigator;
	
	StringEditorSelectionListener selectionListener;
	StringEditorModifyListener modifyListener;
	
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	
	Hashtable parameterNamesHashtable = new Hashtable();
	String [] parameterNames;
	boolean readOnly;
	
    public StringEditor(Composite parent, TEMStringFragment stringFragment, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, stringFragment, section);
        
		TestEditorPlugin.DBG.info("String Editor constructor - assigning widgets");
        
        test = stringFragment.getTest();
		usecase = stringFragment.getUsecase();
		readOnly = usecase.isReadOnly();
		
        // Set the declare navigator index to zero when the ScapaSearchDialog is visible.
        // Searching a data element means searhing its own value, not those of any referenced variants. 
		//if (section.isSearchDialogVisible()) test.setDeclareNavigationIndex(usecase, 0);

		selectionListener = new StringEditorSelectionListener();
		modifyListener = new StringEditorModifyListener();

		/*
		intentText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("STRING_EDITOR_TEXT_ARGUMENT_INTENT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		intentText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		intentText.setText(((TEMStringFragment)element).getData().getIntentDescription());

		typeText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_DATA_TYPE_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		typeText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		typeText.setText(ConnectorLabels.getType(usecase, ((TEMStringFragment)element).getType()));
		*/
		
		parameterCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_PARAMETER_COMBO"), TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER)), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		parameterCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		// Set up a little hashtable mapping parameter names to their presentation names (name + type)
		parameterNames = ((TEMTestComponentElement)element).getDeclare().getSortedParameterNamesPlusNone("string");
		//parameterNames = ((TestComponentElement)element).getDeclare().getSortedParameterNamesPlusNone(TestEditorPlugin.getString("STRING_EDITOR_PARAMETER_NAME_STRING"));
		for (int i=0; i<parameterNames.length; i++)
		{
			if (i==0)
				parameterNamesHashtable.put(parameterNames[i], parameterNames[i]);
			else
				parameterNamesHashtable.put(parameterNames[i], parameterNames[i] + " (" + ConnectorLabels.getType(usecase, ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[i]).getType()) + ")");
			
			parameterCombo.add((String)parameterNamesHashtable.get(parameterNames[i]));
		}

		TEMParameter parameter = ((TEMStringFragment)element).getParameter();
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
		

		Composite valuesEditor = new Composite(centerPanel, SWT.NONE);
		valuesEditor.setLayout(new GridLayout());
		valuesEditor.setBackground(getBackground());
		((GridLayout)valuesEditor.getLayout()).marginHeight = 0;
		((GridLayout)valuesEditor.getLayout()).horizontalSpacing = 0;
		//((GridLayout)valuesEditor.getLayout()).verticalSpacing = 0;

		
		
		GrabbingTitlePanel valueTitlePanel = new GrabbingTitlePanel(valuesEditor, TestEditorPlugin.getString("GENERIC_VALUE_TEXT"));
		valueTitlePanel.setLayoutData(new GridData(GridData.FILL_BOTH));
		//((GridLayout)valueTitlePanel.getLayout()).marginHeight = 0;
		((GridLayout)valueTitlePanel.getLayout()).marginWidth = 0;
		
		int lenValue =  ((TEMStringFragment)element).getVariantValue(test.getDeclareNavigationIndex(usecase)).length();
		int maxWrap = 5120;
		int style =  ( lenValue > maxWrap ? SWT.H_SCROLL : SWT.WRAP) | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI;

		if (readOnly)
			style = style | SWT.READ_ONLY;
		valueText = new Text(valueTitlePanel, style);
		valueText.setLayoutData(new GridData(GridData.FILL_BOTH));
		displayValue();
		//valueText.addKeyListener(keyListener);
		if (!readOnly)
			valueText.addModifyListener(modifyListener);
		
		TitlePanel declarePanel = new TitlePanel(valuesEditor, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":");
		declarePanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridLayout)declarePanel.getLayout()).marginWidth = 0;
		
		declareNavigator = new DeclareNavigator(((TEMTestComponentElement)element).getUsecase(), declarePanel, this);
		declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareNavigator.setZoomable(false);
		declareNavigator.setVariantCount(((TEMStringFragment)element).getDeclare().getMaxVariantCount() - 1);
		
		setMinHeight(230);
		
		setContent(content);
    }
    
    public void displayParameter()
    {
    	displayValue();
    }
    
    boolean doit = true;
    
    public void displayValue()
    {
		String value =  ((TEMStringFragment)element).getVariantValue(test.getDeclareNavigationIndex(usecase));
    	
		if (value != null)
		{
			valueText.setEnabled(true);
			valueText.setText(value);
		}
		else
		{
			valueText.setEnabled(false);
    		valueText.setText(TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS"));
		}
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
    
	class StringEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("String Editor - modified text detected");			
			try
			{
				Object source = event.getSource();
				
				if (source == valueText)
				{
					String oldValue = ((TEMStringFragment)element).getVariantValue(test.getDeclareNavigationIndex(usecase));
					if (oldValue != null)
					{
						if (!oldValue.equals(valueText.getText()))
						{
							((TEMStringFragment)element).setVariantValue(test.getDeclareNavigationIndex(usecase), valueText.getText());
							markDirty();
						}
					}
				}
				doit = true;
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.error("Cannot update TestComponent");
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot update TestComponent",false);
				
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}

	class StringEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("String Editor - widget selection detected");
			try
			{
				Object source = e.getSource();
				
				if (source == parameterCombo)
				{
					TEMParameter parameter = null;
					int selectedIndex = parameterCombo.getSelectionIndex();
					if (selectedIndex != 0)
					{
						parameter = ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[selectedIndex]);
					}
					
					((TEMStringFragment)element).setParameter(parameter);
					
					markDirty();
					refreshTree(element);
					
					imageLabel.setImage(TestSuiteImages.getImage(element));
					displayParameter();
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
	
    public void dispose()
    {
    	if (declareNavigator != null && !declareNavigator.isDisposed())
    		declareNavigator.dispose();
    	
    	super.dispose();
    }
}
