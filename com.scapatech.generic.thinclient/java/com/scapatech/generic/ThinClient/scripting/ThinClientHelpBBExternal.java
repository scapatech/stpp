package com.scapatech.generic.ThinClient.scripting;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.scripting.examples.ThinClientHelpExamples;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.connectors.ConnectorsHelpApplication;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.utils.application.Application;

public class ThinClientHelpBBExternal extends ConnectorsHelpApplication
{
	ThinClientHelpExamples	examplesHelp;
	
	public ThinClientHelpBBExternal(Help parent, Application application)
	{
		super(parent, application, true, null);
		
		examplesHelp = new ThinClientHelpExamples(this);
		
		subTopicProviders.add(examplesHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(3, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ScriptingAPI.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
}
