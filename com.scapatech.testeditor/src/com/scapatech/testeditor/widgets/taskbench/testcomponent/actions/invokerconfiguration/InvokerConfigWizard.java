package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.wizard.IWizard;
import org.eclipse.jface.wizard.Wizard;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ComponentSettingsProvider;
import com.scapatech.utils.application.Invoker;
import com.scapatech.utils.application.SubInvoker;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class InvokerConfigWizard extends Wizard implements IWizard
{
	public static final byte DEFAULT_CONFIG = 0;
	public static final byte CURRENT_CONFIG	= 1;
	public static final byte SELECT_CONFIG	= 2;
	public static final byte CREATE_CONFIG	= 3;

	static final String CONFIG_PATH = "config_path";
	
	DocumentHelper docHelper = new DocumentHelper();
	
	TEMTestComponent testComponent;			// The TestComponent whose configuration is being edited.
	
	String configurationFilePath;			// Each TestComponent may have an associated configuration file path. If not then the default configuration will be used
	
	InvokerConfig[] configuration;			// This is the configuration actually being edited by the wizard.
	
	InvokerConfig[] defaultConfiguration;	// The default configuration is created with the wizard and then never changes. It is used to setup the settings page, and to reset the edited configuration on request.

	InvokerConfigWizardFilePage chooseFilePage;
	InvokerConfigWizardSettingsPage mainSettingsPage;

	String filterPath;	// Controls the default directory when browsing

	ComponentSettingsProvider settingsProvider;	// Used to store the TestComponent's configuration file path, but only for non Scapa 3 TestComponents (Scapa 3 TestComponents store their configuration file path in their testsuite).
	
	public InvokerConfigWizard(TEMTestComponent testComponent, String filterPath) throws TEMInvalidTestException, DocumentHelperException
	{
		super();
		
		setWindowTitle(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_POST_PROCESSORS"));
		
		this.testComponent = testComponent;
		
		this.filterPath = filterPath;
		
		defaultConfiguration = createDefaultConfig();
		
		if ((configurationFilePath = testComponent.getInvokersConfigFilePath()) == null)		// Only Scapa 3 TestComponents return a non-null value from the getInvokersConfigFilePath() function.
		{
			// Its not a Scapa 3 TestComponent, so we open and read the TestComponent's settings file
			
			settingsProvider = new ComponentSettingsProvider(testComponent);
			settingsProvider.getSettings().open();
			
			configurationFilePath = settingsProvider.getInvokersConfigPath();
		}
	}
	
	public void addPages()
	{
		addPage(chooseFilePage = new InvokerConfigWizardFilePage(this));
		addPage(mainSettingsPage = new InvokerConfigWizardSettingsPage(this));
	}
	
	public boolean canFinish()
	{
		return chooseFilePage.getCurrentMode() == DEFAULT_CONFIG || getContainer().getCurrentPage() == mainSettingsPage;
	}
	
	public boolean performFinish()
	{
		boolean success = true;
		
		try
		{
			switch(chooseFilePage.getCurrentMode())
			{
				case CREATE_CONFIG:
					
					configurationFilePath = chooseFilePage.getCurrentPath();
					
					if (success = (!(new File(configurationFilePath).exists()) || MessageDialog.openConfirm(getShell(), getWindowTitle(), "Configuration File '" + configurationFilePath + "' already exists.\n\nPress OK to overwrite it?")))
					{
						if (configuration == null)
							setDefaultConfig();
	
						docHelper.storeDocumentNoDTD(getConfigDocument(), configurationFilePath);
						
						testComponent.setInvokersConfigFile(configurationFilePath);	// No-op for non Scapa 3 TestComponents
					}
					
					break;
					
				case SELECT_CONFIG:
	
					configurationFilePath = chooseFilePage.getCurrentPath();
					
					if (configuration == null)
						setConfigFromFile(configurationFilePath);	// This just makes sure the selected configuration file is valid

					docHelper.storeDocumentNoDTD(getConfigDocument(), configurationFilePath);
	
					testComponent.setInvokersConfigFile(configurationFilePath);	// No-op for non Scapa 3 TestComponents
					
					break;
					
				case CURRENT_CONFIG:
					
					if (configuration == null)
						setConfigFromFile(configurationFilePath);	// This just makes sure the current configuration file is still valid (perhaps its been edited externally since the wizard opened)

					docHelper.storeDocumentNoDTD(getConfigDocument(), configurationFilePath);	// Overwrite the existing configuration file with any changes that have been made
					
					break;
	
				default:
	
					testComponent.setInvokersConfigFile(configurationFilePath = "");	// No-op for non Scapa 3 TestComponents
			}

				
			// Non Scapa 3 TestComponents save their invokers config path in DialogSettings
			if (settingsProvider != null)
			{
				settingsProvider.setInvokersConfigPath(configurationFilePath);
				settingsProvider.getSettings().save();
			}
		}
		catch(Exception ex) 
		{
			MessageDialog.openError(getShell(), getWindowTitle(), "Configuration Failed\n\n" + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
			success = false;
		}
		
		return success;
	}
	
	public void setDefaultConfig() throws TEMInvalidTestException
	{
		configuration = createDefaultConfig();
	}
	
	public void setConfigFromFile(String filePath) throws TEMInvalidTestException, DocumentHelperException
	{
		setDefaultConfig();
		overwriteConfig(createConfig(filePath), configuration);
	}
	
	public void resetConfig(int index)
	{
		overwrite(defaultConfiguration[index], configuration[index]);
	}
	
	/**
	 * Constructs an array of InvokerConfig objects from the default mediator configurations
	 * defined in the TestComponent's connector (application.xml)
	 */
	private InvokerConfig[] createDefaultConfig() throws TEMInvalidTestException
	{
		ArrayList<Invoker> mediators = getMediators(testComponent.getConnector().getInvokers());
		InvokerConfig[] config = new InvokerConfig[mediators.size()];
		
		SubInvoker next;
		Invoker inv;
		
		for (int i=0; i<mediators.size(); i++)
		{
			inv = mediators.get(i);
			next = (SubInvoker) (inv).getSubInvokers().get(0);
			
			config[i] = new InvokerConfig(next.getInvokeClass(), true, next.getParameters());
			config[i].setDescription(inv.getDescription());
			config[i].setImageName(inv.getImage());
		}
		
		return config;
	}
	
	/**
	 * Constructs an array of InvokerConfig objects from the XML in a .cfg file
	 * 
	 * @param filePath the full path to an invokers configuration (.cfg) file
	 * @return a new array of new InvokerConfig objects created from the elements in the file
	 * @throws DocumentHelperException
	 */
	private InvokerConfig[] createConfig(String filePath) throws DocumentHelperException
	{
		InvokerConfig[] config = new InvokerConfig[0];
		
		Document configDoc = docHelper.fetchDocumentFromXMLContainer(filePath, false);

		if (configDoc != null && configDoc.getDocumentElement().getTagName().equals("cfg"))
		{
			NodeList invokers = configDoc.getElementsByTagName("invokers");
			
			if (invokers.getLength() > 0)
			{
				NodeList settings = ((Element)invokers.item(0)).getElementsByTagName("setting");
				
				config = new InvokerConfig[settings.getLength()];
				
				for (int i=0; i<settings.getLength(); i++)
					config[i] = new InvokerConfig((Element)settings.item(i));
			}
		}
		
		return config;
	}

	private void overwriteConfig(InvokerConfig [] newConfigs, InvokerConfig [] oldConfigs)
	{
		if (newConfigs.length > 0)
		{
			String nextID;
			for (int i=0; i<newConfigs.length; i++)
			{
				nextID = newConfigs[i].getID();
				
				for (int j=0; j<oldConfigs.length; j++)
					if (oldConfigs[j].getID().equals(nextID)) 
					{
						overwrite(newConfigs[i], oldConfigs[j]);
						break;
					}
			}
		}
	}
	
	private void overwrite(InvokerConfig newConfig, InvokerConfig oldConfig)
	{
		oldConfig.setEnabled(newConfig.isEnabled());
		
		oldConfig.getParameterList().clear();
		
		InvokerConfigParam [] newParams = newConfig.getParameterArray();
		for (int i=0; i<newParams.length; i++)
			oldConfig.addParameter(newParams[i].getEnabled(), newParams[i].getValue());
	}
	
	private ArrayList<Invoker> getMediators(ArrayList<Invoker> invokers)
	{
		ArrayList<Invoker> mediators = new ArrayList<Invoker>();
		
		for (int i=0; i<invokers.size(); i++) 
		{
			Invoker invoker = invokers.get(i);

			if (invoker.getSubInvokers().size() == 1 && ((SubInvoker)invoker.getSubInvokers().get(0)).isMediator()) 
				mediators.add(invoker);
		}
		
		return mediators;
	}
	
	private Document getConfigDocument() throws DocumentHelperException
	{
		Document doc = docHelper.blankDocumentNoDTD("cfg");
		Element invokersElement = doc.createElement("invokers");

		for (int i=0; i < configuration.length; i++)
			invokersElement.appendChild(configuration[i].getSettingElement(doc));
		
		doc.getDocumentElement().appendChild(invokersElement);
		
		return doc;
	}
	
	public void updateFilterPathFromFile(String filePath)
	{
		if (filePath != null && !filePath.equals(""))
			try
			{
				filterPath = new File(filePath).getParent();
			}
			catch (Exception ignore){}
	}
}

