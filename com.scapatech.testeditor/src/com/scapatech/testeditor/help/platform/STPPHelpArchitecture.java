package com.scapatech.testeditor.help.platform;

import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.connectors.ConnectorsHelp;
import com.scapatech.testeditor.help.console.ConsoleHelp;
import com.scapatech.testeditor.help.controller.ControllerHelp;
import com.scapatech.testeditor.help.engine.EngineHelp;
import com.scapatech.testeditor.help.scapaapi.ScapaApiHelp;
import com.scapatech.testeditor.help.stppdb.STPPDBHelp;
import com.scapatech.testeditor.help.sut.SUTHelp;
import com.scapatech.testeditor.help.task.TaskLangHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class STPPHelpArchitecture extends TestEditorHelp
{
	SUTHelp sutHelp;
	EngineHelp engineHelp;
	ControllerHelp controllerHelp;
	ScapaApiHelp scapaApiHelp;
	ConsoleHelp consoleHelp;
	TaskLangHelp taskHelp;
	ConnectorsHelp connectorsHelp;
	STPPDBHelp stppdbHelp;

	public STPPHelpArchitecture(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "architecture", TestEditorImageManager.IMG_SCAPA_RED);
		
		sutHelp = new SUTHelp(this);
		engineHelp = new EngineHelp(this);
		controllerHelp = new ControllerHelp(this);
		scapaApiHelp = new ScapaApiHelp(this);
		consoleHelp = new ConsoleHelp(this);
		taskHelp = new TaskLangHelp(this);
		connectorsHelp = new ConnectorsHelp(this);
		stppdbHelp = new STPPDBHelp(this);
		
		subTopicProviders.add(sutHelp);
		subTopicProviders.add(engineHelp);
		subTopicProviders.add(controllerHelp);
		subTopicProviders.add(scapaApiHelp);
		subTopicProviders.add(consoleHelp);
		subTopicProviders.add(taskHelp);
		subTopicProviders.add(connectorsHelp);
		subTopicProviders.add(stppdbHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "The4Layers.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public SUTHelp getSUTHelp()
	{
		return sutHelp;
	}
	
	public EngineHelp getEngineHelp()
	{
		return engineHelp;
	}
	
	public ControllerHelp getControllerHelp()
	{
		return controllerHelp;
	}
	
	public ScapaApiHelp getScapaApiHelp()
	{
		return scapaApiHelp;
	}
	
	public ConsoleHelp getConsoleHelp()
	{
		return consoleHelp;
	}
	
	public TaskLangHelp getTaskHelp()
	{
		return taskHelp;
	}
	
	public ConnectorsHelp getConnectorsHelp()
	{
		return connectorsHelp;
	}
	
	public STPPDBHelp getSTPPDBHelp()
	{
		return stppdbHelp;
	}
}
