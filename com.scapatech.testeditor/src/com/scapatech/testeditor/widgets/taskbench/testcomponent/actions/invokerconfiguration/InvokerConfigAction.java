package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration;

import java.io.File;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.wizard.WizardDialog;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.Utilities;

public class InvokerConfigAction extends TestSuiteElementAction implements IDialogSettingsProvider
{
	static final String FILTER_PATH = "filter_path";
	
	String filterPath;	// Filter path is stored in the Action's DialogSettings - it provides a default and then keeps track of, and saves, changes to the user's most recently selected directory, independently of the current TestComponent.
	
	ScapaDialogSettings dialogSettings;
	
	public InvokerConfigAction(TEMTestComponent usecase, ScapaTreeSection section)
	{
		super(usecase, TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_POST_PROCESSORS"), TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_POST_PROCESSORS_SETTINGS"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_INVOKER_CONFIG), section);
	}
		
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Invoker Configuration Action");

		getSettings().open();
		
		try 
		{
			InvokerConfigWizard configurationWizard = new InvokerConfigWizard((TEMTestComponent)testSuiteElement, filterPath);
			
			if ((new WizardDialog(getShell(), configurationWizard)).open() == WizardDialog.OK)
			{
				// We need to mark Scapa 3 TestComponents as dirty because their configuration file path is stored in their testsuite.
				// Scapa Console TestComponents should have already stored their configuration file path in their DialogSettings.
				if (configurationWizard.settingsProvider == null)
					section.markDirty();
			}

			filterPath = configurationWizard.filterPath;
			getSettings().save();
		} 
		catch(Exception ex) 
		{
			MessageDialog.openError(getShell(), getText(), "Unexpected problem creating dialog - " + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
		}
	}
	
	protected ScapaDialogSettings getSettings()
	{
		return dialogSettings == null ? (dialogSettings = new ScapaDialogSettings(this, getClass().getSimpleName())) : dialogSettings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		filterPath = settings.get(FILTER_PATH);
		
		if (filterPath == null || filterPath.length() == 0)	// If the filter path has never been set, then we provide a default value
		{
			filterPath = Utilities.getEnvironmentVariable("programdata", null);
			
			if (filterPath == null)
				filterPath = Utilities.getEnvironmentVariable("allusersprofile", null);
			
			if (filterPath != null)
				if (new File(filterPath + "\\Scapa").exists())
					filterPath += "\\Scapa";
		}
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(FILTER_PATH, filterPath);
	}
}