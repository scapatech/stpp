package com.scapatech.ui.widgets.action;

import java.util.ArrayList;

import org.eclipse.gef.ui.actions.SelectionAction;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.resource.ImageDescriptor;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.help.deprecated.HelpProviderUtils;
import com.scapatech.ui.views.control.IActionPlatform;

public abstract class StandardAction extends SelectionAction implements IHelp
{
	IActionPlatform platform;
	String imageId = ScapaUIImageManager.IMG_DEFAULT;
	
	public StandardAction(IActionPlatform platform, String id, String imageId)
	{
		this(platform, id, imageId, IAction.AS_PUSH_BUTTON);
	}

	public StandardAction(IActionPlatform platform, String id, String imageId, int style)
	{
		super(platform.getWorkbenchPart(), style);
		
		this.platform = platform;
		
		setId(id);
		setIconId(imageId);
		
		try
		{
			setSelectionProvider(platform.getSelectionProvider());
		}
		catch (Exception e){}
	}
	
	public String getText()
	{
		return getHelpTitle();
	}
	
	public String getToolTipText()
	{
		return getHelpIntro();
	}
	
	public String getDescription()
	{
		return "Description";
	}
	
	public ImageDescriptor getImageDescriptor()
	{
		try
		{
			return ScapaUIPlugin.imageManager.getImageDescriptor(getSmallIconId());
		}
		catch (Exception e){}
		
		return null;
	}

	public boolean calculateEnabled()
	{
		return true;
	}
	
	public IActionPlatform getActionPlatform()
	{
		return platform;
	}
	
	public void setIconId(String imageId)
	{
		this.imageId = imageId;
	}
	
	public String getIconId()
	{
		return imageId;
	}
	
	public String getSmallIconId()
	{
		return getIconId();
	}
	
	public String getHelpNameOfImplementingPlugin()
	{
		return HelpProviderUtils.getHelpProviderPluginId();
	}

	public String getHelpTitle()
	{
		return HelpProviderUtils.getHelpProviderTitle(HelpProviderUtils.ACTION_TYPE, getId());
	}
	
	public String getHelpIcon()
	{
		return HelpProviderUtils.getHelpProviderIcon(getIconId());
	}
	
	public String getHelpSmallIcon()
	{
		return HelpProviderUtils.getHelpProviderIcon(getSmallIconId());
	}
	
	public String getHelpIntro()
	{
		return HelpProviderUtils.getHelpProviderIntro(HelpProviderUtils.ACTION_TYPE, getId());
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		return HelpProviderUtils.getHelpDescriptions(HelpProviderUtils.ACTION_TYPE, getId());
	}
	
	public String getHelpRelatedTopicsTitle()
	{
		return HelpProviderUtils.getHelpProviderRelatedTopicsTitle();
	}
	
	public ArrayList <HelpObject> getHelpRelatedTopics()
	{
		return null;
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
