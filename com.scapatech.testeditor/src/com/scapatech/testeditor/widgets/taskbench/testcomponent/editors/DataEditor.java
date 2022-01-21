package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import java.util.Hashtable;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FillLayout;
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
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.IntentsTable;

public class DataEditor extends ElementEditor implements DeclareDisplayer
{
	Text descriptionText;
	Text intentText;
	Text typeText;
	Combo parameterCombo;
	Combo typeCombo;
	
	Text inText;
	Text outText;
	
	IntentsTable inIntentsTable;
	IntentsTable outIntentsTable;
	
	DeclareNavigator declareNavigator;
	
	DataEditorModifyListener modifyListener;
	DataEditorSelectionListener selectionListener;
	
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	boolean readOnly;
	
	Hashtable parameterNamesHashtable = new Hashtable();
	String [] parameterNames;
	
	String [] types;
	
    public DataEditor(Composite parent, TEMData data, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, data, section);
        
		TestEditorPlugin.DBG.info("Data Editor constructor - assigning widgets");        
        
        test = data.getTest();
        usecase = data.getUsecase();
        readOnly = usecase.isReadOnly();

        // Set the declare navigator index to zero when the ScapaSearchDialog is visible.
        // Searching a data element means searhing its own value, not those of any referenced variants. 
        //if (section.isSearchDialogVisible()) test.setDeclareNavigationIndex(usecase, 0);
        	
		modifyListener = new DataEditorModifyListener();
		selectionListener = new DataEditorSelectionListener();

		
		int style = SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY;
		if (((TEMData)element).isExtra()) style = SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER;
		
		descriptionText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_DESCRIPTION")), style);
		descriptionText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		descriptionText.setText(((TEMData)element).getDescription());
		
		if (((TEMData)element).isExtra()) descriptionText.addModifyListener(modifyListener);
		
		intentText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_INTENT_COMBO")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		intentText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		intentText.setText(((TEMData)element).getIntentDescription());

		if (data.isExtra())
		{
			typeCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_TYPE_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			typeCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			types = usecase.getConnector().getTypes();
			
			for (int i=0; i<types.length; i++)
				typeCombo.add(ConnectorLabels.getType(usecase, types[i]));

			for (int i=0; i<types.length; i++)
				if (((TEMData)element).getType().equals(types[i]))
				{
					typeCombo.select(i);
					break;
				}

			if (readOnly)
				typeCombo.setEnabled(false);
			else
				typeCombo.addSelectionListener(selectionListener);
		}
		else
		{
			typeText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_DATA_TYPE_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
			typeText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			typeText.setText(ConnectorLabels.getType(usecase, ((TEMData)element).getType()));
		}
		
		boolean parameterisable = true;
		
		Composite composite = new Composite(centerPanel, SWT.NONE);
		composite.setLayout(new GridLayout());
		composite.setBackground(getBackground());
		((GridLayout)composite.getLayout()).marginHeight = 0;
		((GridLayout)composite.getLayout()).horizontalSpacing = 0;
		//((GridLayout)composite.getLayout()).verticalSpacing = 0;
		
		Composite valuesEditor = new Composite(composite, SWT.NONE);
		valuesEditor.setLayoutData(new GridData(GridData.FILL_BOTH));
		valuesEditor.setLayout(new FillLayout(SWT.VERTICAL));
		((FillLayout)valuesEditor.getLayout()).marginWidth = 0;
		valuesEditor.setBackground(getBackground());
		
		if (((TEMData)element).getIn() != null)
		{
			if (((TEMData)element).getIn().hasChildren())
			{
				GrabbingTitlePanel intentsTitlePanel = new GrabbingTitlePanel(valuesEditor, TestEditorPlugin.getString("GENERIC_TEXT_FRAGMENTS"));
				//((GridLayout)intentsTitlePanel.getLayout()).marginHeight = 0;
				((GridLayout)intentsTitlePanel.getLayout()).marginWidth = 0;

				inIntentsTable = new IntentsTable(intentsTitlePanel, ((TEMData)element).getIn(), this);
				inIntentsTable.setLayoutData(new GridData(GridData.FILL_BOTH));

				parameterisable = false;
			}
			else
			{
				GrabbingTitlePanel intentsTitlePanel = new GrabbingTitlePanel(valuesEditor, TestEditorPlugin.getString(((TEMData)element).getOut() != null ? "GENERIC_TEXT_TITLE_PANEL_VALUE_IN": "GENERIC_VALUE_TEXT"));
				//((GridLayout)intentsTitlePanel.getLayout()).marginHeight = 0;
				((GridLayout)intentsTitlePanel.getLayout()).marginWidth = 0;

				//magic number 5120 - max lenght that we will try to display in "wrap" mode
				int maxWrap = 5120;
				int lenValue =  ((TEMData)element).getIn().getVariantValue(test.getDeclareNavigationIndex(usecase)).length();
				style =  ( lenValue > maxWrap ? SWT.H_SCROLL : SWT.WRAP) | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI;

				if (readOnly)
					style = style | SWT.READ_ONLY;
				inText = new Text(intentsTitlePanel, style);
				inText.setLayoutData(new GridData(GridData.FILL_BOTH));
				displayInValue();
				
				if (!readOnly)
					inText.addModifyListener(modifyListener);
			}
		}

		if (((TEMData)element).getOut() != null)
		{
			if (((TEMData)element).getOut().hasChildren())
			{
				GrabbingTitlePanel intentsTitlePanel = new GrabbingTitlePanel(valuesEditor, TestEditorPlugin.getString("DATA_EDITOR_OUTTABLE_TITLE_PANEL_FRAG_IN"));
				//((GridLayout)intentsTitlePanel.getLayout()).marginHeight = 0;
				((GridLayout)intentsTitlePanel.getLayout()).marginWidth = 0;

				outIntentsTable = new IntentsTable(intentsTitlePanel, ((TEMData)element).getOut(), this);
				outIntentsTable.setLayoutData(new GridData(GridData.FILL_BOTH));

				parameterisable = false;
			}
			else
			{
				GrabbingTitlePanel intentsTitlePanel = new GrabbingTitlePanel(valuesEditor, TestEditorPlugin.getString(((TEMData)element).getIn() != null ? "DATA_EDITOR_TEXT_TITLE_PANEL_VALUE_OUT": "GENERIC_VALUE_TEXT"));
				//((GridLayout)intentsTitlePanel.getLayout()).marginHeight = 0;
				((GridLayout)intentsTitlePanel.getLayout()).marginWidth = 0;
				
				int maxWrap = 5120;
				int lenValue =  ((TEMData)element).getOut().getVariantValue(test.getDeclareNavigationIndex(usecase)).length();
				style =  ( lenValue > maxWrap ? SWT.H_SCROLL : SWT.WRAP) | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI;
				
				if (readOnly)
					style = style | SWT.READ_ONLY;

				outText = new Text(intentsTitlePanel, style);
				outText.setLayoutData(new GridData(GridData.FILL_BOTH));
				displayOutValue();
				
				if (!readOnly)
					outText.addModifyListener(modifyListener);
			}
		}
		
		if (parameterisable)
		{
			parameterCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_PARAMETER_COMBO"), TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER)), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			parameterCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

			if (readOnly)
				parameterCombo.setEnabled(false);
			else
				parameterCombo.addSelectionListener(selectionListener);			
			
			setParameterChoices();
		}
		
		TitlePanel declarePanel = new TitlePanel(composite, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":");
		declarePanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridLayout)declarePanel.getLayout()).marginWidth = 0;
		
		declareNavigator = new DeclareNavigator(((TEMTestComponentElement)element).getUsecase(), declarePanel, this);
		declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareNavigator.setZoomable(false);
		declareNavigator.setVariantCount(((TEMData)element).getDeclare().getMaxVariantCount() - 1);
		
		setMinHeight(340);
		
		setContent(content);
    }
    
    private void setParameterChoices() throws TEMInvalidTestException
    {
    	parameterCombo.removeSelectionListener(selectionListener);
    	
    	parameterCombo.setItems(new String[0]);
    	
    	// Set up a little hashtable mapping parameter presentation names (name + type) to parameter names
    	
		String dataType = ((TEMData)element).getType();
		if (dataType != null)
		{
			//if (dataType.equals("") || dataType.equals("<none>")) dataType = null;
			if (dataType.equals("") || dataType.equals(TestEditorPlugin.getString("DATA_EDITOR_DATATYPE_NONE"))) dataType = null;	
		}

		parameterNames = ((TEMTestComponentElement)element).getDeclare().getSortedParameterNamesPlusNone(dataType);
	
		for (int i=0; i<parameterNames.length; i++)
		{
			if (i==0)
				parameterNamesHashtable.put(parameterNames[i], parameterNames[i]);
			else
				parameterNamesHashtable.put(parameterNames[i], parameterNames[i] + " (" + ConnectorLabels.getType(usecase, ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[i]).getType()) + ")");
		
			parameterCombo.add((String)parameterNamesHashtable.get(parameterNames[i]));
		}
		
		TEMParameter parameter = ((TEMData)element).getParameter();
		if (parameter == null)
		{
			parameterCombo.select(0);
		}
		else
		{
			parameterCombo.select(parameterCombo.indexOf((String)parameterNamesHashtable.get(parameter.getName())));
		}
		
		parameterCombo.addSelectionListener(selectionListener);
    }
    
    public void displayParameter()
    {
    	if (inIntentsTable != null)
    		inIntentsTable.displayParameter();
    	if (outIntentsTable != null)
			outIntentsTable.displayParameter();
	
		displayInValue();
		displayOutValue();	
    }
    
    void displayInValue()
    {
		if (((TEMData)element).getIn() != null && inText != null)
		{
			String value =  ((TEMData)element).getIn().getVariantValue(test.getDeclareNavigationIndex(usecase));
    	
			if (value != null)
			{
				// TODO Should we be truncating here. The text field gets very slow when the string is 10s of thousands of characters long???
				/*
				int len = value.length();
				if (len > 20000)
					value = value.substring(0, 20000) + "...(truncated for display)";
				*/
				
				inText.setEnabled(true);
				inText.setText(value);
			}
			else
			{
				inText.setEnabled(false);
				inText.setText(TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS"));
			}
		}
    }
    
	void displayOutValue()
	{
		if (((TEMData)element).getOut() != null && outText != null)
		{
			String value =  ((TEMData)element).getOut().getVariantValue(test.getDeclareNavigationIndex(usecase));
    	
			if (value != null)
			{
				outText.setEnabled(true);
				outText.setText(value);
			}
			else
			{
				outText.setEnabled(false);
				outText.setText(TestEditorPlugin.getString("GENERIC_TABLE_NO_MORE_VARIANTS"));
			}
		}
	}

	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		Text text = null;
		
		if (searchProperty.propertyName.equals("value_in"))
		{
			text = inText;
		}
		else if (searchProperty.propertyName.equals("value_out"))
		{
			text = outText;
		}

		if (text != null)
		{
			showSearchResult(searchProperty, text);
		}
	}

	class DataEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Data Editor - modify event detected");			
			try
			{
				Object source = event.getSource();
				
				if (source == inText)
				{
					String oldValue = ((TEMData)element).getIn().getVariantValue(test.getDeclareNavigationIndex(usecase));
					if (oldValue != null)
					{
						if (!oldValue.equals(inText.getText()))
						{
							((TEMData)element).getIn().setVariantValue(test.getDeclareNavigationIndex(usecase), inText.getText());
							markDirty();
						}
					}
				}
				else if (source == outText)
				{
					String oldValue = ((TEMData)element).getOut().getVariantValue(test.getDeclareNavigationIndex(usecase));
					if (oldValue != null)
					{
						if (!((TEMData)element).getOut().getVariantValue(test.getDeclareNavigationIndex(usecase)).equals(outText.getText()))
						{
							((TEMData)element).getOut().setVariantValue(test.getDeclareNavigationIndex(usecase), outText.getText());
							markDirty();
						}
					}
				}
				else if (source == descriptionText)
				{
					if (!((TEMData)element).getDescription().equals(descriptionText.getText()))
					{
						((TEMData)element).setDescription(descriptionText.getText());
						titleLabel.setText(TestSuiteLabels.getLabel((TEMData)element, false));
						titleLabel.pack(true);
						titleLabel.redraw();						
						updateTree(element);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException ex)
			{
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot update TestComponent",false);
				TestEditorPlugin.DBG.error("Cannot update TestComponent");				
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), ex.getMessage());
			}
		}
	}
	
	class DataEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Data Editor - widget selection detected");
			try
			{
				Object source = e.getSource();
				
				if (source == typeCombo)
				{
					//String newType = typeCombo.getItem(typeCombo.getSelectionIndex());
					String newType = types[typeCombo.getSelectionIndex()];
					if (!((TEMData)element).getType().equals(newType))
					{
						//System.out.println("Setting Type to " + newType);
						System.out.println(TestEditorPlugin.getString("GENERIC_SETTING_TYPE_TO") + newType);
						
						((TEMData)element).setType(newType);
						markDirty();
						refreshTree(element);
						
						imageLabel.setImage(TestSuiteImages.getImage(element));
						setParameterChoices();
						displayParameter();
					}
				}
				else if (source == parameterCombo)
				{
					TEMParameter newParameter = null;
					if (parameterCombo.getSelectionIndex() != 0)
					{
						newParameter = ((TEMTestComponentElement)element).getDeclare().getParameter(parameterNames[parameterCombo.getSelectionIndex()]);
							
					}
					TEMParameter oldParameter = ((TEMData)element).getParameter();
					
					//System.out.println("New Parameter = " + newParameter);
					System.out.println(TestEditorPlugin.getString("DATA_EDITOR_PRINTLN_NEW_PARAMETER")+ " " + newParameter);
					
					if (!(oldParameter == null && newParameter == null))
					{
						if ((oldParameter != null && newParameter == null) || (newParameter != null && oldParameter == null) || !oldParameter.getName().equals(newParameter.getName()))
						{
							//System.out.println("Setting Parameter to " + newParameter);
							System.out.println(TestEditorPlugin.getString("GENERIC_SETTING_PARAMETER_TO") + newParameter);
							
							((TEMData)element).setParameter(newParameter);

							markDirty();
							refreshTree(element);
							//section.getViewer().setSelection(new StructuredSelection((Data)element));
							
							imageLabel.setImage(TestSuiteImages.getImage(element));
							displayParameter();
						}
					}

					/*
					Parameter parameter = null;
					int selectedIndex = parameterCombo.getSelectionIndex();
					if (selectedIndex != 0)
					{
						parameter = ((UsecaseElement)element).getDeclare().getParameter(parameterNames[selectedIndex]);
							
					}
					
					((Data)element).setParameter(parameter);
					
					markDirty();
					refreshTree(element);
					
					imageLabel.setImage(element.getImage());
					displayParameter();
					*/
				}
			}
			catch (TEMInvalidTestException ex)
			{
				//TestEditorPlugin.DBG.logVisibleError(ex,"Cannot update TestComponent",false);
				TestEditorPlugin.DBG.error("Cannot update TestComponent");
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
