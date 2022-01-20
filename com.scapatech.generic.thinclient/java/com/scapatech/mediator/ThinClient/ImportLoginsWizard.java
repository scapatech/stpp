package com.scapatech.mediator.ThinClient;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.ImportVariantsWizard;

public class ImportLoginsWizard extends ImportVariantsWizard
{
	String defaultLoginsFile = "";

	boolean changed = false;
	
	public ImportLoginsWizard(ArrayList parameters, String defaultLoginsFile)
	{
		super(parameters, null);
		this.defaultLoginsFile = defaultLoginsFile;
	}

	public void addPages()
	{
		super.addPages();
		
		fileSelectionPage.setFile(defaultLoginsFile);
	}

	public String getDefaultLoginsFile()
	{
		return defaultLoginsFile;
	}
	
	/**
	 * @see org.eclipse.jface.wizard.IWizard#performFinish()
	 */
	public boolean performFinish()
	{
		defaultLoginsFile = fileSelectionPage.getFile();
		
		TestEditorPlugin.DBG.info("Finalizing Importing Variants");
		
		((ImportLoginsWizardDialog)getContainer()).setWaitCursor(true);
		
		for (int i=0; i<parameters.size(); i++)
		{
			TEMParameter parameter = (TEMParameter)parameters.get(i);
			
			int columnIndex = getColumn(parameter).intValue() - 1;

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
							//parameter.resetVariantIndices(1);
							break;
						case APPEND:
							//int oldVariantsCount = parameter.getVariants().size();
							parameter.getVariants().addAll(newVariants);
							//parameter.resetVariantIndices(oldVariantsCount);
							break;
						case PREPEND:
							parameter.getVariants().addAll(1, newVariants);
							///parameter.resetVariantIndices(1);
							break;
						case INSERT:
							parameter.getVariants().addAll(getIndex(parameter).intValue(), newVariants);
							//parameter.resetVariantIndices(getIndex(parameter).intValue());
							break;
					}
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.logVisibleError(e,"Could not import variants from Column " + (columnIndex+1) + " into Parameter " + parameter.getName(),false);
					TestEditorPlugin.DBG.error("Could not import variants from Column " + (columnIndex+1) + " into Parameter " + parameter.getName() + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					//MessageDialog.openError(getShell(), "Cannot Import Variants", "Could not import variants from Column " + (columnIndex+1) + " into Parameter " + parameter.getName() + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("IMPRT_LOG_WIZ_CANT_IMPORT_VAR"), TestEditorPlugin.getString("IMPRT_LOG_WIZ_CANT_IMPORT_VAR_COL", ""+(columnIndex+1))+" " + parameter.getName() + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
				}					
			}
		}
		
		((ImportLoginsWizardDialog)getContainer()).setWaitCursor(false);
		
		return true;
	}
	
	public boolean hasChanged()
	{
		return changed;
	}
}
