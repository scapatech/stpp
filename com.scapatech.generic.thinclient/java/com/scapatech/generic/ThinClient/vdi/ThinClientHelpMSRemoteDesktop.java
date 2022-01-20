package com.scapatech.generic.ThinClient.vdi;

import java.util.ArrayList;

import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.ui.help.Help;
import com.scapatech.ui.help.HelpObject;

public class ThinClientHelpMSRemoteDesktop extends ThinClientHelp
{
	public ThinClientHelpMSRemoteDesktop(Help parent)
	{
		super(parent, Help.CONCEPT_TYPE, "vdi_msrdp", TestEditorImageManager.IMG_MSRDP_32);
	}
	
	public ArrayList<HelpObject> getHelpHelpObjects()
	{
		if (helpObjects == null)
		{
			helpObjects = super.getHelpHelpObjects();
		
			helpObjects.add(2, new HelpObject(HelpObject.IMAGE_TYPE, TestEditorImageManager.INSTANCE.getHelpProviderIconPath(TestEditorImageManager.FOLDER_DIAGRAMS, "ThinClientMSRemoteDesktop.png"), getHelpNameOfImplementingPlugin()));
		}
		
		return helpObjects;
	}

}
