package com.scapatech.generic.ThinClient.gui;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.model.VDI;
import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.utils.iui.properties.IUIProperty;

public class ThinClientGUIHelpMask extends ThinClientHelp
{
	VDI vdi;
	
	Hashtable<String, IUIProperty> maskedProperties = new Hashtable<String, IUIProperty>();
	
	boolean [] sectionMasks = new boolean[ThinClientTask.SECTIONS];	// We only show the sections that contain masked properties
	
	public ThinClientGUIHelpMask(ThinClientGUIHelpMasks parent, VDI vdi)
	{
		super(parent, Help.CONCEPT_TYPE, vdi.getAttributeValue());
		
		this.vdi = vdi;
		
		ArrayList<IUIProperty> masks = vdi.getMasks().getUIProperties();
		
		IUIProperty mask = null;
		String attributeName = null;
		int section = 0;
		
		for (int i=0; i<masks.size(); i++)
		{
			mask = masks.get(i);
			attributeName = mask.getAttributeName();
			section = getTask().getSection(mask.getAttributeName());

			sectionMasks[section] = true;
			
			maskedProperties.put(attributeName, mask);
		}

		if (sectionMasks[ThinClientTask.LOGIN_SECTION])
			subTopicProviders.add(new ThinClientGUIHelpPropertiesSection(this, ThinClientTask.SECTION_NAMES[ThinClientTask.LOGIN_SECTION], getTask().getProperties(ThinClientTask.LOGIN_SECTION), vdi, maskedProperties));
		
		if (sectionMasks[ThinClientTask.CLIENT_SECTION])
			subTopicProviders.add(new ThinClientGUIHelpPropertiesSection(this, ThinClientTask.SECTION_NAMES[ThinClientTask.CLIENT_SECTION], getTask().getProperties(ThinClientTask.CLIENT_SECTION), vdi, maskedProperties));
		
		if (sectionMasks[ThinClientTask.SESSION_STARTUP_SECTION] || sectionMasks[ThinClientTask.SESSION_RECOVERY_SECTION])
		{
			if (sectionMasks[ThinClientTask.SESSION_STARTUP_SECTION] && sectionMasks[ThinClientTask.SESSION_RECOVERY_SECTION])
				subTopicProviders.add(new ThinClientGUIHelpSection(this, "session", "startup", getTask().getProperties(ThinClientTask.SESSION_STARTUP_SECTION), "recovery", getTask().getProperties(ThinClientTask.SESSION_RECOVERY_SECTION), vdi, maskedProperties));
			else if (sectionMasks[ThinClientTask.SESSION_STARTUP_SECTION])
				subTopicProviders.add(new ThinClientGUIHelpSection(this, "session", "startup", getTask().getProperties(ThinClientTask.SESSION_STARTUP_SECTION), vdi, maskedProperties));
			else
				subTopicProviders.add(new ThinClientGUIHelpSection(this, "session", "recovery", getTask().getProperties(ThinClientTask.SESSION_RECOVERY_SECTION), vdi, maskedProperties));
		}
		
		if (sectionMasks[ThinClientTask.SCRIPT_LAUNCH_SECTION] || sectionMasks[ThinClientTask.SCRIPT_RECOVERY_SECTION])
		{
			if (sectionMasks[ThinClientTask.SCRIPT_LAUNCH_SECTION] && sectionMasks[ThinClientTask.SCRIPT_RECOVERY_SECTION])
				subTopicProviders.add(new ThinClientGUIHelpSection(this, "script", "launch", getTask().getProperties(ThinClientTask.SCRIPT_LAUNCH_SECTION), "recovery", getTask().getProperties(ThinClientTask.SCRIPT_RECOVERY_SECTION), vdi, maskedProperties));
			else if (sectionMasks[ThinClientTask.SCRIPT_LAUNCH_SECTION])
				subTopicProviders.add(new ThinClientGUIHelpSection(this, "script", "launch", getTask().getProperties(ThinClientTask.SCRIPT_LAUNCH_SECTION), vdi, maskedProperties));
			else
				subTopicProviders.add(new ThinClientGUIHelpSection(this, "script", "recovery", getTask().getProperties(ThinClientTask.SCRIPT_RECOVERY_SECTION), vdi, maskedProperties));
		}
	}

	public ThinClientTask getTask()
	{
		return ((ThinClientGUIHelpMasks)getHelpParent()).getTask();
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			StringBuffer sectionMasksHelp = new StringBuffer();
			
			ArrayList<Integer> maskedSections = new ArrayList<Integer>();
			
			for (int i=0; i<sectionMasks.length; i++)
				if (sectionMasks[i])
					maskedSections.add(new Integer(i));
			
			if (maskedSections.size() > 0)
			{
				sectionMasksHelp.append("The " + vdi.getAttributeValue() + " Configuration Template overrides ThinClient Task Properties in the ");
				
				for (int i=0; i<maskedSections.size(); i++)
					sectionMasksHelp.append((i==0 ? "" : (i==(maskedSections.size() - 1) ? " and " : ", ")) + ThinClientTask.SECTION_NAMES[maskedSections.get(i).intValue()]);
				
				sectionMasksHelp.append(" section" + (maskedSections.size() > 1 ? "s":"") + " of the ThinClient Task Editor. Properties in other sections are un-affected.");
				
				helpObjects.add(new HelpObject(HelpObject.STRING_TYPE, sectionMasksHelp.toString()));
			}
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((ThinClientGUIHelpMasks)getHelpParent()).getThinClientGuiHelp().getPropertiesHelp()));
		}
		
		return relatedTopicProviders;
	}
}
