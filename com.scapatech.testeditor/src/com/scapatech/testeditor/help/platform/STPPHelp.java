package com.scapatech.testeditor.help.platform;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.help.TestEditorHelp;
import com.scapatech.testeditor.help.console.ConsoleHelpUserGuide;
import com.scapatech.testeditor.help.products.ProductHelpCitrix;
import com.scapatech.testeditor.help.products.ProductHelpMSRDP;
import com.scapatech.testeditor.help.products.ProductHelpPeoplesoft;
import com.scapatech.testeditor.help.products.ProductHelpRemedyWeb;
import com.scapatech.testeditor.help.products.ProductHelpVMWareView;
import com.scapatech.testeditor.help.scapaapi.ScapaApiHelpUserGuide;
import com.scapatech.testeditor.help.task.TaskLangHelpTaskEditorUserGuide;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.IHelp;

public class STPPHelp extends TestEditorHelp
{
	STPPHelpIntroduction			introductionHelp;
	STPPHelpAcknowledgements		acknowledgementsHelp;
	STPPHelpOverview				overviewHelp;
	STPPHelpArchitecture			architectureHelp;
	ScapaApiHelpUserGuide 			scapaApiUserGuideHelp;
	ConsoleHelpUserGuide 			consoleUserGuideHelp;
	TaskLangHelpTaskEditorUserGuide	tasksEditorUserGuideHelp;
	
	ProductHelpMSRDP		remoteDesktopHelp;
	ProductHelpCitrix		xenHelp;
	ProductHelpVMWareView	vmwareViewHelp;
	ProductHelpRemedyWeb	remedyWebHelp;
	ProductHelpPeoplesoft	peoplesoftHelp;

	public STPPHelp()
	{
		super(null, Help.CONCEPT_TYPE, "stpp", TestEditorImageManager.IMG_SCAPA_RED);
		
		introductionHelp 			= new STPPHelpIntroduction(this);
		acknowledgementsHelp 		= new STPPHelpAcknowledgements(this);
		overviewHelp 				= new STPPHelpOverview(this);
		architectureHelp 			= new STPPHelpArchitecture(this);
		consoleUserGuideHelp 		= new ConsoleHelpUserGuide(this);
		tasksEditorUserGuideHelp 	= new TaskLangHelpTaskEditorUserGuide(this);
		scapaApiUserGuideHelp 		= new ScapaApiHelpUserGuide(this);
		
		remoteDesktopHelp	= new ProductHelpMSRDP(this);
		xenHelp				= new ProductHelpCitrix(this);
		vmwareViewHelp		= new ProductHelpVMWareView(this);
		remedyWebHelp		= new ProductHelpRemedyWeb(this);
		peoplesoftHelp		= new ProductHelpPeoplesoft(this);
		
		subTopicProviders.add(introductionHelp);
		subTopicProviders.add(acknowledgementsHelp);
		subTopicProviders.add(overviewHelp);
		
		subTopicProviders.add(architectureHelp);
		subTopicProviders.add(consoleUserGuideHelp);
		subTopicProviders.add(tasksEditorUserGuideHelp);
		subTopicProviders.add(scapaApiUserGuideHelp);
		
		subTopicProviders.add(remoteDesktopHelp);
		subTopicProviders.add(xenHelp);
		subTopicProviders.add(vmwareViewHelp);
		subTopicProviders.add(remedyWebHelp);
		subTopicProviders.add(peoplesoftHelp);
	}
	
	public STPPHelpIntroduction getIntroductionHelp()
	{
		return introductionHelp;
	}
	
	public STPPHelpOverview getOverviewHelp()
	{
		return overviewHelp;
	}
	
	public STPPHelpArchitecture getArchitectureHelp()
	{
		return architectureHelp;
	}
	
	public ScapaApiHelpUserGuide getScapaApiUserGuideHelp()
	{
		return scapaApiUserGuideHelp;
	}

	public ConsoleHelpUserGuide getConsoleUserGuideHelp()
	{
		return consoleUserGuideHelp;
	}
	
	public TaskLangHelpTaskEditorUserGuide getTaskEditorUserGuideHelp()
	{
		return tasksEditorUserGuideHelp;
	}

	public ProductHelpMSRDP getRemoteDesktopHelp()
	{
		return remoteDesktopHelp;
	}
	
	public ProductHelpCitrix getXenHelp()
	{
		return xenHelp;
	}
	
	public ProductHelpVMWareView getVMWareViewHelp()
	{
		return vmwareViewHelp;
	}
	
	public ProductHelpRemedyWeb getRemedyWebHelp()
	{
		return remedyWebHelp;
	}
	
	public ProductHelpPeoplesoft getPeoplesoftHelp()
	{
		return peoplesoftHelp;
	}
}
