package com.scapatech.generic.ThinClient.gui;

import java.util.ArrayList;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpGUI extends ThinClientHelp
{
	ThinClientGUIHelpPropertiesSection loginSectionHelp;
	ThinClientGUIHelpPropertiesSection clientSectionHelp;
	
	ThinClientGUIHelpSection sessionSectionHelp;
	ThinClientGUIHelpSection scriptSectionHelp;
	
	ThinClientTask task;
	
	public ThinClientHelpGUI(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "gui");
		
		try
		{
			task = new ThinClientTask("MAN", "HelpGenerator", null);
			task.setUseExtraKeystrokes(true);
		
			loginSectionHelp = new ThinClientGUIHelpPropertiesSection(this, ThinClientTask.SECTION_NAMES[ThinClientTask.LOGIN_SECTION], getTask().getProperties(ThinClientTask.LOGIN_SECTION), null, null);
			clientSectionHelp = new ThinClientGUIHelpPropertiesSection(this, ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_SECTION], getTask().getProperties(ThinClientTask.CLIENT_SECTION), null, null);
			
			sessionSectionHelp = new ThinClientGUIHelpSection(this, "session", "startup", getTask().getProperties(ThinClientTask.SESSION_STARTUP_SECTION), "recovery", getTask().getProperties(ThinClientTask.SESSION_RECOVERY_SECTION), null, null);
			scriptSectionHelp = new ThinClientGUIHelpSection(this, "script", "launch", getTask().getProperties(ThinClientTask.SCRIPT_LAUNCH_SECTION), "recovery", getTask().getProperties(ThinClientTask.SCRIPT_RECOVERY_SECTION), null, null);
			
			subTopicProviders.add(loginSectionHelp);
			subTopicProviders.add(clientSectionHelp);
			subTopicProviders.add(sessionSectionHelp);
			subTopicProviders.add(scriptSectionHelp);
		}
		catch (Exception e)
		{
			
		}
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(3, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ScreenShotThinClientTaskEditor.png"), getHelpNameOfImplementingPlugin()));
			
			helpObjects.add(new HelpObject(HelpObject.HTML_TYPE, ThinClientGUIHelpPropertiesSection.getPropertiesTableHtml(getTask().getUIProperties(), null, null)));
		}
		
		return helpObjects;
	}
	
	public ThinClientTask getTask()
	{
		return task;
	}
	
	public ThinClientHelp getSectionHelp(String id)
	{
		if (id.equalsIgnoreCase("login"))
			return loginSectionHelp;
		else if (id.equalsIgnoreCase("client"))
			return clientSectionHelp;
		else if (id.equalsIgnoreCase("session_startup"))
			return sessionSectionHelp.getSection1();
		else if (id.equalsIgnoreCase("session_recovery"))
			return sessionSectionHelp.getSection2();
		else if (id.equalsIgnoreCase("script_launch"))
			return scriptSectionHelp.getSection1();
		else if (id.equalsIgnoreCase("script_recovery"))
			return scriptSectionHelp.getSection2();
		
		return this;
	}
}
