package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.IDialogSettings;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

/**
 * Stores settings (user-preferences) values that are specific to the TestComponent
 * 
 * In fact, at the moment, we're only storing one property here; the TestComponent's invokers
 * configuration file path.
 * 
 * Because the TestComponent's invokers configuration file path is used in two different places
 * (the invoker runner and the invokers configuration dialog) then we've created this class
 * that's dedicated to storing the TestComponent's invokers configuration file path and which can
 * then be used from those two different places. 
 */

public class ComponentSettingsProvider implements IDialogSettingsProvider
{
	static final String CONFIG_PATH = "config_path";

	String configPath;
	
	TEMTestComponent testComponent;
	
	ScapaDialogSettings dialogSettings;
	
	public ComponentSettingsProvider(TEMTestComponent testComponent)
	{
		this.testComponent = testComponent;
	}

	public ScapaDialogSettings getSettings()
	{
		return dialogSettings == null ? (dialogSettings = new ScapaDialogSettings(this, testComponent.getUniqueID())) : dialogSettings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		configPath = settings.get(CONFIG_PATH);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(CONFIG_PATH, configPath);
		
		// We could put the configuration itself in the settings (and have a unique configuration per TestComponent),
		// but instead we just store the path to the configuration file (so different testcomponents can share a single configuration).
		//settings.put(INVOKERS_CONFIG, HexData.stringToHexString(docHelper.convertDocumentToStringNoDTD(invokerConfigs.getConfigurationDocument())));
	}
	
	public String getInvokersConfigPath()
	{
		return configPath;
	}

	public void setInvokersConfigPath(String configPath)
	{
		this.configPath = configPath;
	}
}
