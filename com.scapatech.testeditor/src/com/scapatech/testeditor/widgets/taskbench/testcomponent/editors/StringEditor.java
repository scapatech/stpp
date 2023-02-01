package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import java.util.Hashtable;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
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
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.IShEdit;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.ShEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;

public class StringEditor extends ElementEditor implements DeclareDisplayer, IShEdit
{
	Combo parameterCombo;
	ShEditor sheditor;
	DeclareNavigator declareNavigator;
	
	StringEditorSelectionListener selectionListener;
	
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	
	Hashtable<String, String> parameterNamesHashtable = new Hashtable<String, String>();
	String [] parameterNames;
	boolean readOnly;
	boolean encrypted;
	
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
			
			parameterCombo.add(parameterNamesHashtable.get(parameterNames[i]));
		}

		TEMParameter parameter = ((TEMStringFragment)element).getParameter();
		if (parameter == null)
			parameterCombo.select(0);
		else
			parameterCombo.select(parameterCombo.indexOf(parameterNamesHashtable.get(parameter.getName())));
		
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
		
		String value = ((TEMStringFragment)element).getVariantValue(test.getDeclareNavigationIndex(usecase));
		
		sheditor = new ShEditor(valueTitlePanel, this);
		sheditor.setLayoutData(new GridData(GridData.FILL_BOTH));
		displayParameter();
		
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
    
    private void displayValue()
    {
		if (sheditor != null)
		{
	    	String value =  ((TEMStringFragment)element).getVariantValue(test.getDeclareNavigationIndex(usecase));
	    	
			if (value != null)
			{
		    	TEMParameter parameter = ((TEMStringFragment)element).getParameter();
		    	encrypted = parameter != null && parameter.getType().equals(XMLHolder.SCAPA_ENC_TYPE);
		    	
				sheditor.setText(value, encrypted, readOnly);
			}
			else
				sheditor.setText(TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS"), false, true);
		}
    }

	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		Text text = null;
		
		if (searchProperty.propertyName.equals("value"))
			text = sheditor.getTextControl();

		if (text != null)
			showSearchResult(searchProperty, text);
	}
	
	public void shEdited(String value, ShEditor source)
	{
		try
		{
			if (value != null)
			{
				if (source == sheditor)
				{
					String oldValue = ((TEMStringFragment)element).getVariantValue(test.getDeclareNavigationIndex(usecase));
					if (oldValue != null)	// Null oldValue means no more variants, so don't allow editing
						if (!oldValue.equals(value))
						{
							((TEMStringFragment)element).setVariantValue(test.getDeclareNavigationIndex(usecase), value);
							markDirty();
						}
				}
			}
			else
				throw new TEMInvalidTestException(getClass().getSimpleName() + ".shEdited() - Supplied String arg 'value' is null.");
		}
		catch (TEMInvalidTestException ex)
		{
			TestEditorPlugin.DBG.error("Cannot update Component");
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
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
						parameter = ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[selectedIndex]);
					
					((TEMStringFragment)element).setParameter(parameter);
					
					markDirty();
					refreshTree(element);
					
					imageLabel.setImage(TestSuiteImages.getImage(element));
					displayParameter();
				}
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.error("Cannot update Component");
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
	
    public void dispose()
    {
    	if (declareNavigator != null && !declareNavigator.isDisposed())
    	{
    		declareNavigator.dispose();
    		declareNavigator = null;
    	}
    	
    	super.dispose();
    }
}
