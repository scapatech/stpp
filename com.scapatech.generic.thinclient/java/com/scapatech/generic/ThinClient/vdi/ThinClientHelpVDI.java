package com.scapatech.generic.ThinClient.vdi;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;
import com.scapatech.ui.help.IHelp;

public class ThinClientHelpVDI extends ThinClientHelp
{
	ThinClientHelpMetagent		metagentHelp;
	ThinClientHelpSTPPVC		stppVCHelp;
	ThinClientHelpVCClient		vcClientHelp;
	ThinClientHelpWrapper		wrapperHelp;
	
	ThinClientHelpMSRemoteDesktop	msRemoteDesktopHelp;
	ThinClientHelpCitrix			citrixHelp;
	ThinClientHelpVMWare			vmwareHelp;
	ThinClientHelpScapaSocket		scapaSocketHelp;
	
	public ThinClientHelpVDI(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "vdi");
		
		msRemoteDesktopHelp = new ThinClientHelpMSRemoteDesktop(this);
		citrixHelp = new ThinClientHelpCitrix(this);
		vmwareHelp = new ThinClientHelpVMWare(this);
		scapaSocketHelp = new ThinClientHelpScapaSocket(this);

		metagentHelp = new ThinClientHelpMetagent(this);
		stppVCHelp = new ThinClientHelpSTPPVC(this);
		vcClientHelp = new ThinClientHelpVCClient(this);
		wrapperHelp = new ThinClientHelpWrapper(this);
		
		subTopicProviders.add(msRemoteDesktopHelp);
		subTopicProviders.add(citrixHelp);
		subTopicProviders.add(vmwareHelp);
		subTopicProviders.add(scapaSocketHelp);
		
		subTopicProviders.add(metagentHelp);
		subTopicProviders.add(stppVCHelp);
		subTopicProviders.add(vcClientHelp);
		subTopicProviders.add(wrapperHelp);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(2, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ThinClientVDI.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}
	
	public ArrayList<HelpObject> getHelpRelatedTopics()
	{
		if (relatedTopicProviders == null)
		{
			relatedTopicProviders = super.getHelpRelatedTopics();
			
			relatedTopicProviders.add(new HelpObject(HelpObject.HELP_PROVIDER_TYPE, getConnectorRootHelp().getScriptingHelp().getBBExternalHelp()));
		}
		
		return relatedTopicProviders;
	}
	
	public ThinClientHelpMSRemoteDesktop getMSRemoteDesktopHelp()
	{
		return msRemoteDesktopHelp;
	}
	
	public ThinClientHelpCitrix getCitrixHelp()
	{
		return citrixHelp;
	}
	
	public ThinClientHelpVMWare getVMWareHelp()
	{
		return vmwareHelp;
	}
	
	public IHelp getHelp(String id)
	{
		if (id.equalsIgnoreCase("msrdp"))
			return msRemoteDesktopHelp;
		else if (id.equalsIgnoreCase("citrix"))
			return citrixHelp;
		else if (id.equalsIgnoreCase("vmware"))
			return vmwareHelp;
		else
			return null;
	}
}
