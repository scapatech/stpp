package com.scapatech.testeditor.help.platform;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class STPPHelpOverviewDefinition extends TestEditorHelp
{
	public STPPHelpOverviewDefinition(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "overview_test_definition", TestEditorImageManager.IMG_SCAPA_BLUE);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getTaskHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp().getAvailableConnectorsHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp().getConnectorHelp(TestEditorPlugin.SCAPAAPI_CONNECTOR)));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSUTHelp()));
		}
		
		return relatedTopicProviders;
	}
}
