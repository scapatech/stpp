package com.scapatech.ui.help.deprecated;

import java.util.ArrayList;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.help.HelpObject;

public class HelpProviderUtils 
{
	private static final String NAME 			= "NAME";
	private static final String INTRODUCTION 	= "INTRODUCTION";
	private static final String DESCRIPTION 	= "DESCRIPTION";

	public static final String CONCEPT_TYPE		= "CONCEPT";
	public static final String CONTROL_TYPE 	= "CONTROL";
	public static final String ACTION_TYPE 		= "ACTION";
	public static final String VIEW_TYPE 		= "VIEW";

	public static final String getHelpProviderPluginId()
	{
		return ScapaUIPlugin.getPluginId();
	}
	
	public static final String getHelpProviderTitle(String type, String id)
	{
		return ScapaUIPlugin.getString(constructProviderNameId(type, id));
	}
	
	public static final String getHelpProviderIcon(String iconId)
	{
		return ScapaUIPlugin.imageManager.getHelpProviderIconPath(iconId);
	}
	
	public static final String getHelpProviderIcon(String folderId, String iconId)
	{
		return ScapaUIPlugin.imageManager.getHelpProviderIconPath(folderId, iconId);
	}

	public static final String getHelpProviderSmallIcon(String smallIconId)
	{
		return ScapaUIPlugin.imageManager.getHelpProviderIconPath(smallIconId);
	}
	
	public static final String getHelpProviderIntro(String type, String id)
	{
		return ScapaUIPlugin.getString(constructProviderIntroductionId(type, id));
	}

	public static final ArrayList<HelpObject> getHelpDescriptions(String type, String id)
	{
		String providerDescriptionId = constructProviderDescriptionId(type, id);
		
		ArrayList<HelpObject> helpObjects = new ArrayList<HelpObject>();
		
		String helpObjectId = providerDescriptionId;
		String helpObject = ScapaUIPlugin.getString(helpObjectId);
		
		int i=1;
		while(!helpObject.equals(helpObjectId))
		{
			helpObjects.add(new HelpObject(HelpObject.STRING_TYPE, helpObject));
			
			helpObjectId = providerDescriptionId + "_" + i++;
			
			helpObject = ScapaUIPlugin.getString(helpObjectId);
		}
		
		return helpObjects;
	}
	
	public static final String getHelpProviderRelatedTopicsTitle()
	{
		return ScapaUIPlugin.getString("RELATED_TOPICS");
	}

	public static final String getHelpProviderSubTopicsTitle()
	{
		return ScapaUIPlugin.getString("SUB_TOPICS");
	}
	
	private static final String constructProviderNameId(String type, String id)
	{
		return type + "_" + id + "_" + NAME;
	}

	private static final String constructProviderIntroductionId(String type, String id)
	{
		return type + "_" + id + "_" + INTRODUCTION;
	}

	private static final String constructProviderDescriptionId(String type, String id)
	{
		return type + "_" + id + "_" + DESCRIPTION;
	}
}
