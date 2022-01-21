package com.scapatech.ui.help.deprecated;

import java.util.ArrayList;

import com.scapatech.ui.help.HelpObject;
import com.scapatech.ui.help.IHelp;

public class TypedHelpProvider implements IHelp
{
	String type;
	String id;
	String iconId;
	String smallIconId;
	
	public TypedHelpProvider(String type, String id, String iconId)
	{
		this(type, id, iconId, iconId);
	}

	public TypedHelpProvider(String type, String id, String iconId, String smallIconId)
	{
		this.type = type;
		this.id = id;
		this.iconId = iconId;
		this.smallIconId = smallIconId;
	}
	
	public String getHelpNameOfImplementingPlugin()
	{
		return HelpProviderUtils.getHelpProviderPluginId();
	}
	
	public String getHelpTitle()
	{
		return HelpProviderUtils.getHelpProviderTitle(type, id);
	}
	
	public String getHelpIcon()
	{
		return HelpProviderUtils.getHelpProviderIcon(iconId);
	}
	
	public String getHelpSmallIcon()
	{
		return HelpProviderUtils.getHelpProviderSmallIcon(smallIconId);
	}
	
	public String getHelpIntro()
	{
		return HelpProviderUtils.getHelpProviderIntro(type, id);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		return HelpProviderUtils.getHelpDescriptions(type, id);
	}
	
	public ArrayList <HelpObject> getHelpRelatedTopics()
	{
		return null;
	}
	
	public String getHelpRelatedTopicsTitle()
	{
		return HelpProviderUtils.getHelpProviderRelatedTopicsTitle();
	}

	public String getHelpSubTopicsTitle()
	{
		return HelpProviderUtils.getHelpProviderSubTopicsTitle();
	}

	public ArrayList <String> getHelpSubTopics()
	{
		return null;
	}
	
	public ArrayList <IHelp> getHelpSubTopicHelpProviders()
	{
		return null;
	}
	
	public boolean isWebsiteVisibleContent()
	{
		return true;
	}

	public IHelp getHelpParent()
	{
		return null;
	}
	
	public String getHelpCategory()
	{
		return "";
	}
}
