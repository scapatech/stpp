package com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.TableColumn;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.InvalidTableValueException;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class VariantsMappingPage extends WizardPage
{
	VariantsTable variantsTable;
	ParametersTable parametersTable;

	Label variantsLabel;
	
	/**
	 * Constructor for NameDescriptionWizardPage
	 * @param pageName
	 */
	public VariantsMappingPage(String pageName)
	{
		super(pageName);
		
		TestEditorPlugin.DBG.info("Variants Mapping Page constructor");
		
		setTitle(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_MAP_VAR"));
		setDescription(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_SET_DESCRIPTION"));
	}
	
	public ArrayList getVariantsColumn(TEMParameter parameter, int columnIndex) throws TEMInvalidTestException
	{
		return variantsTable.getVariantsColumn(parameter, columnIndex);
	}
	
	/**
	 * @see org.eclipse.jface.dialogs.IDialogPage#createControl(org.eclipse.swt.widgets.Composite)
	 */
	public void createControl(Composite parent)
	{
		TestEditorPlugin.DBG.info("Variants Mapping Page create control");		
		
		SashForm sashForm = new SashForm(parent, SWT.VERTICAL);
		
		Composite parametersComposite = new Composite(sashForm, SWT.BORDER);
		parametersComposite.setBackground(parent.getBackground());
		parametersComposite.setLayout(new GridLayout());
		
		Label parametersLabel = new Label(parametersComposite, SWT.NONE);
		parametersLabel.setBackground(parent.getBackground());
		parametersLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parametersLabel.setText(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_PARAMETERS_TEXT"));
		
		parametersTable = new ParametersTable(parametersComposite);
		parametersTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		Composite variantsComposite = new Composite(sashForm, SWT.BORDER);
		variantsComposite.setBackground(parent.getBackground());
		variantsComposite.setLayout(new GridLayout());

		variantsLabel = new Label(variantsComposite, SWT.NONE);
		variantsLabel.setBackground(parent.getBackground());
		variantsLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		variantsLabel.setText(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_VARIANTS_TEXT"));
		
		variantsTable = new VariantsTable(variantsComposite);
		variantsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setControl(sashForm);		
	}
	
	public void displayVariantsFile() throws FileNotFoundException, IOException
	{
		String file = ((ImportVariantsWizard)getWizard()).getFileSelectionPage().getFile();
		char separator = ((ImportVariantsWizard)getWizard()).getFileSelectionPage().getSeparatorCharacter();
		boolean contiguous = ((ImportVariantsWizard)getWizard()).getFileSelectionPage().isContiguousSeparator();
		boolean headers = ((ImportVariantsWizard)getWizard()).getFileSelectionPage().isFirstRowHeaders();
		
		variantsLabel.setText(file);
		((Composite)variantsLabel.getParent()).layout(true);
		
		variantsTable.setFile(file, separator, contiguous, headers);
		variantsTable.expandColumns();
		
		((ImportVariantsWizard)getWizard()).initializeColumns(variantsTable.getColumnNames());
		parametersTable.getViewer().refresh();
	}
	
	class VariantsTable extends LegacyTableAdapter
	{
		ArrayList rows = new ArrayList();
		
		public VariantsTable(Composite parent)
		{
			super(parent);
			
			enablePopupMenu();
		}
		
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}

		public ArrayList getVariantsColumn(TEMParameter parameter, int columnIndex) throws TEMInvalidTestException
		{
			ArrayList variantsColumn = new ArrayList();

			for (int i=0; i<rows.size(); i++)
			{
				try
				{
					variantsColumn.add(new TEMVariant(parameter, (String)((ArrayList)rows.get(i)).get(columnIndex)));
				}
				catch (IndexOutOfBoundsException e)
				{
					variantsColumn.add(new TEMVariant(parameter, ""));
				}
			}

			return variantsColumn;
		}
		
		public void setFile(String file, char separator, boolean contiguous, boolean headers) throws FileNotFoundException, IOException
		{
			rows = new ArrayList();
			int columnCount = 0;

			BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
			
			char charBuffer;
			StringBuffer stringBuffer = new StringBuffer();
			
			String line = reader.readLine();
			
			while (line != null) 
			{
				ArrayList row = new ArrayList();
				
				for (int i=0; i<line.length(); i++) 
				{
					charBuffer = line.charAt(i);
					
					if (charBuffer == separator)
					{
						if (contiguous)
						{
							try
							{
								while(line.charAt(i+1) == separator) i++;
							}
							catch(StringIndexOutOfBoundsException e){};
						}
						row.add(stringBuffer.toString());
						stringBuffer = new StringBuffer();
					}
					else
					{
						stringBuffer.append(charBuffer); 	
					}
				}
				
				row.add(stringBuffer.toString());
				stringBuffer = new StringBuffer();
				
				rows.add(row);
				
				if (row.size() > columnCount) columnCount = row.size();
				
				line = reader.readLine();
			}
			
			if (rows.size() == 0)
			{
				TestEditorPlugin.DBG.warning("Could not find any variants in the file");
				//throw new IOException("Could not find any variants in the file");
				throw new IOException(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_EXCEPTION_CANT_FIND_VAR"));
			}
			
			// pad out data
			for (int i=0; i<rows.size(); i++)
			{
				ArrayList row = (ArrayList)rows.get(i);
				
				for (int j=row.size(); j<columnCount; j++)
				{
					row.add("");
				}
			}
			
			TableColumn [] columns = ((TableViewer)viewer).getTable().getColumns(); 
			for (int i=0; i<columns.length; i++)
			{
				((TableViewer)viewer).getTable().getColumns()[0].dispose();
			}

			ArrayList titles = null;
			if (headers)
			{
				titles = (ArrayList)rows.get(0);
				rows.remove(0);
			}
			
			String [] names = new String[columnCount];
			int [] types = new int[columnCount];

			for (int i=0; i<columnCount; i++)
			{
				if (headers && i < titles.size())
				{
					names[i] = (String)titles.get(i);
				}
				else
				{
					names[i] = TestEditorPlugin.getString(TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN"))+" " + (i+1);
				}
				types[i] = TEXT;
			}
			setColumnNames(names);			
			setColumnTypes(types);
			
			for (int i=0; i<columnCount; i++)
			{
				columnExpands[i] = true;
				autoSizeOnContents[i] = false;
			}

			configure();
		}
		
		public Object [] getElements(Object element)
		{
			return rows.toArray();
		}
		
		public String getColumnText(Object element, int columnIndex)
		{
			if (element instanceof ArrayList)
			{
				try
				{
					return (String)((ArrayList)element).get(columnIndex);
				}
				catch (IndexOutOfBoundsException e)
				{
					TestEditorPlugin.DBG.warning("Column index in Variants Mapping Page is out of bounds");
				}
			}
			return "";
		}
		
		public boolean canModify(Object element, String property) 
		{
			return (getColumn(property) < ((ArrayList)element).size());
		}
		
		public void valueChanged(Object element, int column, String newValue)
		{
			try
			{
				((ArrayList)element).set(column, newValue);
				viewer.refresh(element);
			}
			catch (Exception e)
			{
				TestEditorPlugin.DBG.error("Variants Table valueChanged(" + element + ", " + column + ", " + newValue + ") caught " + e);
			}
		}
	}

	class ParametersTable extends LegacyTableAdapter
	{
		public static final int GROUP_COLUMN = 0;
		public static final int PARAMETER_COLUMN = 1;
		public static final int COLUMN_COLUMN = 2;
		public static final int MODE_COLUMN = 3;
		public static final int INDEX_COLUMN = 4;
		
		public ParametersTable(Composite parent)
		{
			super(parent);
			
			TestEditorPlugin.DBG.info("Parameters Table constructor");
			
			setColumnNames(new String[]{TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN_GROUP"), TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN_PARAMETER"), TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN_IMPORT_FROM"), TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN_MODE"), TestEditorPlugin.getString("VARIANTS_MAPPING_PAGE_COLUMN_IMPORT_INDEX")});
			setColumnTypes(new int[]{LABEL, LABEL, CHOICE, CHOICE, INTEGER});
			
			columnExpands = new boolean[]{true, true, false, false, false};
			
			configure();
			
			enablePopupMenu();
		}
		
		public void fillContributionManager(IContributionManager manager)
		{
			manager.add(new ExportToCSVAction(this));
		}
	
		public Object [] getElements(Object element)
		{
			System.out.println("gettingElements - " + ((ImportVariantsWizard)getWizard()).getParameters().toArray().length);
			return ((ImportVariantsWizard)getWizard()).getParameters().toArray(); 
		}
		
		public String getColumnText(Object element, int columnIndex)
		{
			switch (columnIndex)
			{
				case GROUP_COLUMN:
					if (((TEMParameter)element).getGroup() == null)
						return "<none>";
					else 
						return ((TEMParameter)element).getGroup().getName();
				case PARAMETER_COLUMN:
					return ((TEMParameter)element).getName();
				case COLUMN_COLUMN:
					int value = ((ImportVariantsWizard)getWizard()).getColumn((TEMParameter)element).intValue();
					if (value == 0) return "<none>";
					else
					{
						try
						{
							return variantsTable.getColumnNames()[value - 1];
						}
						catch (ArrayIndexOutOfBoundsException e)
						{
							((ImportVariantsWizard)getWizard()).setColumn((TEMParameter)element, new Integer(0));
							return "<none>";
						}
					}
				case MODE_COLUMN:
					return ImportVariantsWizard.modeDescriptions[((ImportVariantsWizard)getWizard()).getMode((TEMParameter)element).intValue()];
				case INDEX_COLUMN:
					return "" + ((ImportVariantsWizard)getWizard()).getIndex((TEMParameter)element).intValue();
				default:
					TestEditorPlugin.DBG.warning("Unknown column index, unable to retrive column text");
					return "";
			}
		}
		
		public Image getColumnImage(Object element, int columnIndex)
		{
			switch (columnIndex)
			{
				case GROUP_COLUMN:
					return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_GROUP);
				case PARAMETER_COLUMN:
					return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PARAMETER);
				default:
					return null;
			}
		}
		
		public boolean canModify(Object element, String property) 
		{
			switch (getColumn(property))
			{
				case INDEX_COLUMN:
					return ((ImportVariantsWizard)getWizard()).getMode((TEMParameter)element).intValue() == ImportVariantsWizard.INSERT;
				default:
					return super.canModify(element, property);
			}			
		}
		
		public void valueChanged(Object element, int column, Integer newValue) throws InvalidTableValueException
		{
			switch (column)
			{
				case COLUMN_COLUMN:
					((ImportVariantsWizard)getWizard()).setColumn((TEMParameter)element, newValue);
					viewer.refresh();
					break;
				case MODE_COLUMN:
					((ImportVariantsWizard)getWizard()).setMode((TEMParameter)element, newValue);
					
					switch(((ImportVariantsWizard)getWizard()).getMode((TEMParameter)element).intValue())
					{
						case ImportVariantsWizard.REPLACE:
						case ImportVariantsWizard.PREPEND:
							((ImportVariantsWizard)getWizard()).setIndex((TEMParameter)element, new Integer(1));
							break;
						case ImportVariantsWizard.APPEND:
							((ImportVariantsWizard)getWizard()).setIndex((TEMParameter)element, new Integer(((TEMParameter)element).getVariants().size()));
							break;
						case ImportVariantsWizard.INSERT:
							//TODO activate the index cell so the user can start typing immediately
							//viewer.getCellEditors()[column].activate();
							break;
					}
					viewer.refresh();
					break;
				case INDEX_COLUMN:
					if (newValue.intValue() == 0)
					{
						throw new InvalidTableValueException("Cannot import variants to index 0 (Cannot import over Sampled Value)");
					}
					else if (newValue.intValue() > ((TEMParameter)element).getVariants().size())
					{
						throw new InvalidTableValueException("Cannot import variants to index " + newValue.intValue() + "(" + ((TEMParameter)element).getName() + " only has " + ((TEMParameter)element).getVariants().size() + " variants)");
					}
					else
					{					
						((ImportVariantsWizard)getWizard()).setIndex((TEMParameter)element, newValue);
						viewer.refresh();
					}
					break;
			}
		} 
 
 		public String [] getComboChoices(Object element, int columnIndex)
 		{
 			switch (columnIndex)
 			{
 				case 2:
 					if (variantsTable == null)
 					{
 						return super.getComboChoices(element, columnIndex);
 					}
 					else
 					{
	 					String [] columns = variantsTable.getColumnNames();
	 					String [] columnsPlusNone = new String[columns.length + 1];
	 					columnsPlusNone[0] = "<none>";
	 					for (int i=0; i<columns.length; i++)
	 					{
	 						columnsPlusNone[i+1] = columns[i];
	 					}
						return columnsPlusNone;
 					}
 				case 3:
 					return ImportVariantsWizard.modeDescriptions; 
 				default:
 					return super.getComboChoices(element, columnIndex);
 			}
 		}
	}
}

