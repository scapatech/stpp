package com.scapatech.testeditor.help;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TestEditorHelp extends Help
{
	static String defaultIcon = null;
	
	public TestEditorHelp(Help parent, String type, String id)
	{
		this(parent, type, id, defaultIcon);
	}

	public TestEditorHelp(Help parent, String type, String id, String iconId)
	{
		super(parent, type, id, iconId);
	}
	
	public TestEditorHelp(Help parent, String type, String id, String iconId, String smallIconId)
	{
		super(parent, type, id, iconId, smallIconId);
	}

	public String getHelpNameOfImplementingPlugin()
	{
		return TestEditorPlugin.getPluginId();
	}
	
	public String getHelpIcon()
	{
		return getIcon(iconId);
	}
	
	public String getHelpSmallIcon()
	{
		return getIcon(smallIconId);
	}
	
	private String getIcon(String icon)
	{
		if (icon != null && !icon.equals(""))
			return  TestEditorImageManager.INSTANCE.getHelpProviderIconPath(icon);
		else
			return null;
	}
	
	public String getHelpTitle()
	{
		return TestEditorPlugin.getString(type + "_" + id + "_NAME");
	}
	
	public String getHelpIntro()
	{
		String key = type + "_" + id + "_INTRODUCTION";
		String intro = TestEditorPlugin.getString(key);
		return intro.equals(key) ? null : intro;
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			String providerDescriptionId = type + "_" + id + "_DESCRIPTION";
			
			String helpObjectId = providerDescriptionId;
			String helpObject = TestEditorPlugin.getString(helpObjectId);
			
			int i=1;
			while(!helpObject.equals(helpObjectId))
			{
				helpObjects.add(new HelpObject(HelpObject.STRING_TYPE, helpObject));
				
				helpObjectId = providerDescriptionId + "_" + i++;
				
				helpObject = TestEditorPlugin.getString(helpObjectId);
			}
		}
		
		return helpObjects;
	}
}
