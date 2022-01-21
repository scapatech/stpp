package com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard;

import java.util.ArrayList;
import java.util.Hashtable;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.wizard.Wizard;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

public class ImportVariantsWizard extends Wizard
{
	public static final int REPLACE = 0;
	public static final int APPEND = 1;
	public static final int PREPEND = 2;
	public static final int INSERT = 3;
	
	public static final String [] modeDescriptions = new String[]{"replace", "append", "prepend", "insert..."};
	
	protected VariantsFileSelectionPage fileSelectionPage;
	protected VariantsMappingPage mappingPage;
	
	protected ArrayList parameters;
	Hashtable columns = new Hashtable();
	Hashtable modes = new Hashtable();
	Hashtable indices = new Hashtable();
	
	ScapaTreeSection section;
	
	public ImportVariantsWizard(ArrayList parameters, ScapaTreeSection section)
	{
		super();
		TestEditorPlugin.DBG.info("Import Variants Wizard constructor");
		setWindowTitle(TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_IMPORT"));
		setDefaultPageImageDescriptor(TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SCAPA_TECHNOLOGIES_LOGO));
		
		this.parameters = parameters;
		this.section = section;
		
		for (int i=0; i<parameters.size(); i++)
		{
			columns.put(parameters.get(i), new Integer(0));
			modes.put(parameters.get(i), new Integer(0));
			indices.put(parameters.get(i), new Integer(1));
		}
	}
	
	public VariantsMappingPage getMappingPage()
	{
		return mappingPage;
	}
	
	public VariantsFileSelectionPage getFileSelectionPage()
	{
		return fileSelectionPage;
	}
	
	public ArrayList getParameters()
	{
		return parameters;
	}
	
	public Integer getColumn(TEMParameter parameter)
	{
		return (Integer)columns.get(parameter);
	}
	
	public Integer getMode(TEMParameter parameter)
	{
		return (Integer)modes.get(parameter);
	}
	
	public Integer getIndex(TEMParameter parameter)
	{
		return (Integer)indices.get(parameter);
	}
	
	public void setColumn(TEMParameter parameter, Integer column)
	{
		setHashValue(columns, parameter, column);
	}
	
	public void setMode(TEMParameter parameter, Integer mode)
	{
		setHashValue(modes, parameter, mode);
	}
	
	public void setIndex(TEMParameter parameter, Integer index)
	{
		setHashValue(indices, parameter, index);
	}
	
	void setHashValue(Hashtable hashTable, Object key, Object value)
	{
		if (hashTable.get(key) != null)
			hashTable.remove(key);
		hashTable.put(key, value);
	}

	/**
	 * @see org.eclipse.jface.wizard.IWizard#addPages()
	 */
	public void addPages()
	{
		super.addPages();
		
		fileSelectionPage = new VariantsFileSelectionPage(TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_SLCT_FILE"));
		addPage(fileSelectionPage);
		
		mappingPage = new VariantsMappingPage(TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_MAP_VAR"));
		addPage(mappingPage);
	}
	
	public void initializeColumns(String [] columnNames)
	{
		for (int i=0; i<columnNames.length; i++)
		{
			if (i < parameters.size())
			{
				setColumn((TEMParameter)parameters.get(i), new Integer(i+1));
			}
			else
			{
				break;
			}
		}
	}
	
	/**
	 * @see org.eclipse.jface.wizard.IWizard#performFinish()
	 */
	public boolean performFinish()
	{
		TestEditorPlugin.DBG.info(TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_FINALIZING"));
		((ImportVariantsWizardDialog)getContainer()).setWaitCursor(true);
		
		for (int i=0; i<parameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)parameters.get(i);
			
			int columnIndex = getColumn(parameter).intValue() - 1;

			boolean changed = false;
			
			if (columnIndex >= 0)
			{
				changed = true;
				try
				{
					ArrayList newVariants = getMappingPage().getVariantsColumn(parameter, columnIndex);
				
					switch (getMode(parameter).intValue())
					{
						case REPLACE:
							parameter.clearVariants();
							parameter.getVariants().addAll(newVariants);
							parameter.resetVariantIndices(1);
							break;
						case APPEND:
							int oldVariantsCount = parameter.getVariants().size();
							parameter.getVariants().addAll(newVariants);
							parameter.resetVariantIndices(oldVariantsCount);
							break;
						case PREPEND:
							parameter.getVariants().addAll(1, newVariants);
							parameter.resetVariantIndices(1);
							break;
						case INSERT:
							parameter.getVariants().addAll(getIndex(parameter).intValue(), newVariants);
							parameter.resetVariantIndices(getIndex(parameter).intValue());
							break;
					}
					
					section.markDirty();
					section.getViewer().refresh(parameter);
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.logVisibleError(e,"Could not import variants from Column " + (columnIndex+1) + " into Parameter " + parameter.getName(),false);
					TestEditorPlugin.DBG.error("Could not import variants from Column " + (columnIndex+1) + " into Parameter " + parameter.getName() + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					//MessageDialog.openError(getShell(), "Cannot Import Variants", "Could not import variants from Column " + (columnIndex+1) + " into Parameter " + parameter.getName() + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_OPEN_ERROR_CANT_IMPORT"), TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_OPEN_ERROR_CANT_IMPORT") + (columnIndex+1) + TestEditorPlugin.getString("IMPORT_VARIANTS_WIZARD_OPEN_ERROR_CANT_IMPORT2") + parameter.getName() + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}					
			}
			if (changed) section.getViewer().setSelection(section.getViewer().getSelection());
		}
		
		((ImportVariantsWizardDialog)getContainer()).setWaitCursor(false);
		
		return true;
	}
}
