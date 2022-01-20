package com.scapatech.generic.ThinClient.scripting;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpBBExternal extends ThinClientHelp
{
	public ThinClientHelpBBExternal(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "bbexternal");
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, getConnectorRootHelp().getScriptingHelp()));
		}
		
		return relatedTopicProviders;
	}
}
