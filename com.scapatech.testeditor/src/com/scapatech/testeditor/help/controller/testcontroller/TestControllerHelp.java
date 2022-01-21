package com.scapatech.testeditor.help.controller.testcontroller;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.controller.ControllerHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class TestControllerHelp extends TestEditorHelp
{
	TestControllerHelpTestComponent testComponentHelp;
	//TestControllerHelpQuery queryHelp;
	
	public TestControllerHelp(ControllerHelp parent)
	{
		super(parent, Help.CONCEPT_TYPE, "controller_testcontroller");
		
		testComponentHelp = new TestControllerHelpTestComponent(this);
		//queryHelp = new TestControllerHelpQuery(this);

		subTopicProviders.add(testComponentHelp);
		//subTopicProviders.add(queryHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "TestController.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getEngineHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getControllerHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getSTPPDBHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelp)getRoot()).getArchitectureHelp().getScapaApiHelp()));
		}
		
		return relatedTopicProviders;
	}
	
	public TestControllerHelpTestComponent getTestComponentHelp()
	{
		return testComponentHelp;
	}
	
	/*public TestControllerHelpQuery getQueryHelp()
	{
		return queryHelp;
	}*/
	
	public ControllerHelp getControllerHelp()
	{
		return (ControllerHelp)getHelpParent();
	}
}
