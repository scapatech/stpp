package com.scapatech.testeditor.help.sut;

import java.util.ArrayList;

import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class SUTHelp extends TestEditorHelp
{
	public SUTHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "sut");
		
		subTopicProviders.add(new SUTHelpWWW(this));
		subTopicProviders.add(new SUTHelpVDI(this));
		subTopicProviders.add(new SUTHelpAPI(this));
		subTopicProviders.add(new SUTHelpScript(this));
		//subTopicProviders.add(new SUTHelpJava(this));
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
	
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp()));
		}

		return relatedTopicProviders;
	}
}
