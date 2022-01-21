package com.scapatech.testeditor.help.controller;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.controller.testcontroller.TestControllerHelp;
import com.scapatech.testeditor.help.controller.workspace.WorkspaceHelp;
import com.scapatech.testeditor.help.platform.STPPHelp;
import com.scapatech.testeditor.help.platform.STPPHelpArchitecture;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ControllerHelp extends TestEditorHelp
{
	TestControllerHelp 	testControllerHelp;
	//ControllerHelpSnapshotQuery 	snapshotQueryHelp;
	WorkspaceHelp			workspaceHelp;
	
	public ControllerHelp(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "controller");
		
		testControllerHelp =  new TestControllerHelp(this);
		//snapshotQueryHelp = new ControllerHelpSnapshotQuery(this);
		workspaceHelp = new WorkspaceHelp(this);
		
		subTopicProviders.add(testControllerHelp);
		//subTopicProviders.add(snapshotQueryHelp);
		subTopicProviders.add(workspaceHelp);

	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
			
			helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "Controller.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getEngineHelp()));
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, ((STPPHelpArchitecture)getHelpParent()).getScapaApiHelp()));
		}
		
		return relatedTopicProviders;
	}
	
	public TestControllerHelp getTestControllerHelp()
	{
		return testControllerHelp;
	}
	
	/*
	public ControllerHelpSnapshotQuery getSnapshotQueryHelp()
	{
		return snapshotQueryHelp;
	}
	*/
	
	public WorkspaceHelp getWorkspaceHelp()
	{
		return workspaceHelp;
	}
}