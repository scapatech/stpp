package com.scapatech.testeditor.help.products;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.connectors.ConnectorsHelpApplication;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ProductHelpCitrix extends TestEditorHelp
{
	public ProductHelpCitrix(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "citrix", TestEditorImageManager.IMG_CITRIX_32);
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
	
			ConnectorsHelpApplication thinClientHelp = ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp().getConnectorHelp(TestEditorPlugin.THINCLIENT_CONNECTOR);
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, thinClientHelp.getHelp(new String[]{"vdi", "citrix"})));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, thinClientHelp.getHelp(new String[]{"gui", "xap"})));
			//relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, thinClientHelp.getHelp(new String[]{"gui", "xdt"})));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, thinClientHelp));
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getEngineHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getTaskHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getConnectorsHelp()));
		}

		return relatedTopicProviders;
	}
}
