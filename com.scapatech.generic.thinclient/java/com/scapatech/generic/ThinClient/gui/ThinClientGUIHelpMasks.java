package com.scapatech.generic.ThinClient.gui;

import java.util.Hashtable;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.actions.ThinClient.model.VDIS;
import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;

public class ThinClientGUIHelpMasks extends ThinClientHelp
{
	Hashtable<String, ThinClientGUIHelpMask> availableVDIs = new Hashtable<String, ThinClientGUIHelpMask>();
	
	public ThinClientGUIHelpMasks(ThinClientHelpGUI parent)
	{
		super(parent, Help.CONCEPT_TYPE, "gui_vdis");
		
		for (int i=0; i<VDIS.allVDIs.length; i++)
		{
			ThinClientGUIHelpMask vdiHelp = new ThinClientGUIHelpMask(this, VDIS.allVDIs[i]);
			
			availableVDIs.put(VDIS.allVDIs[i].getAttributeValue(), vdiHelp);
			
			subTopicProviders.add(vdiHelp);
		}
	}
	
	public ThinClientGUIHelpMask getVDIHelp(String vdiId)
	{
		return availableVDIs.get(vdiId);
	}
	
	public ThinClientTask getTask()
	{
		return getThinClientGuiHelp().getTask();
	}
	
	public ThinClientHelpGUI getThinClientGuiHelp()
	{
		return (ThinClientHelpGUI)getHelpParent();
	}
}
