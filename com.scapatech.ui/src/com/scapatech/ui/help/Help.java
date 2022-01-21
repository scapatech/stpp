package com.scapatech.ui.help;

import java.util.ArrayList;

import com.scapatech.ui.ScapaUIPlugin;

/**
 * This entire help-generation functionality is essentially captured in this class.
 * 
 * Any plugin that wants to generate help should basically be extending this class and implementing the abstract methods.
 * 
 * @author NeilS_000
 *
 */
public abstract class Help implements IHelp
{
	public static final String CONCEPT_TYPE		= "CONCEPT";
	public static final String CONTROL_TYPE 	= "CONTROL";
	public static final String ACTION_TYPE 		= "ACTION";
	public static final String VIEW_TYPE 		= "VIEW";

	protected String type;
	protected String id;
	protected String iconId;
	protected String smallIconId;
	
	Help parent;
	
	protected ArrayList<HelpObject> helpObjects = null;
	
	protected ArrayList<IHelp> subTopicProviders = new ArrayList<IHelp>();
	
	protected ArrayList<HelpObject> relatedTopicProviders = null;
	
	public Help(Help parent, String type, String id, String iconId)
	{
		this(parent, type, id, iconId, iconId);
	}

	public Help(Help parent, String type, String id, String iconId, String smallIconId)
	{
		this.parent = parent;
		this.type = type;
		this.id = id;
		this.iconId = iconId;
		this.smallIconId = smallIconId;
	}
	
	public IHelp getHelpParent()
	{
		return parent;
	}
	
	public abstract String getHelpNameOfImplementingPlugin();
	
	public abstract String getHelpTitle();
	
	public abstract String getHelpIcon();
	
	public abstract String getHelpSmallIcon();
	
	public abstract String getHelpIntro();
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
			helpObjects = new ArrayList<HelpObject>();
		
		return helpObjects;
	}
	
	public ArrayList <HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
			relatedTopicProviders = new ArrayList<HelpObject>();
		
		return relatedTopicProviders;
	}
	
	public String getHelpRelatedTopicsTitle()
	{
		return ScapaUIPlugin.getString("RELATED_TOPICS");
	}

	public String getHelpSubTopicsTitle()
	{
		return ScapaUIPlugin.getString("SUB_TOPICS");
	}

	public ArrayList <String> getHelpSubTopics()
	{
		return null;
	}
	
	public ArrayList <IHelp> getHelpSubTopicHelpProviders()
	{
		return subTopicProviders;
	}
	
	public boolean isWebsiteVisibleContent()
	{
		return true;
	}
	
	public IHelp getRoot()
	{
		return parent == null ? this : parent.getRoot();
	}
	
	public String getHelpCategory()
	{
		StringBuffer category = new StringBuffer();
		
		IHelp tmp = parent;
		
		while(tmp != null)
		{
			category.insert(0, tmp.getHelpTitle() + (category.length() > 0 ? "/" : ""));

			tmp = tmp.getHelpParent();
		}
		
		return category.toString();
	}
}
