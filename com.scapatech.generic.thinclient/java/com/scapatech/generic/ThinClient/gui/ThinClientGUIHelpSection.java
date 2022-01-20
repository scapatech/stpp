package com.scapatech.generic.ThinClient.gui;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.actions.ThinClient.model.VDI;
import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.ui.help.Help;
import com.scapatech.utils.iui.properties.IUIProperty;

public class ThinClientGUIHelpSection extends ThinClientHelp
{
	ThinClientGUIHelpPropertiesSection section1;
	ThinClientGUIHelpPropertiesSection section2;
	
	VDI vdi;
	
	public ThinClientGUIHelpSection(Help parent, String section, String subSection1, ArrayList<IUIProperty> properties1, String subSection2, ArrayList<IUIProperty> properties2, VDI vdi, Hashtable<String, IUIProperty> mask)
	{
		super(parent, Help.CONCEPT_TYPE, "gui_props_" + section);
		
		this.vdi = vdi;

		section1 = new ThinClientGUIHelpPropertiesSection(this, section + "_" + subSection1, properties1, vdi, mask);
		section2 = new ThinClientGUIHelpPropertiesSection(this, section + "_" + subSection2, properties2, vdi, mask);
		
		subTopicProviders.add(section1);
		subTopicProviders.add(section2);
	}
	
	public ThinClientGUIHelpSection(Help parent, String section, String subSection1, ArrayList<IUIProperty> properties1, VDI vdi, Hashtable<String, IUIProperty> mask)
	{
		super(parent, Help.CONCEPT_TYPE, "gui_props_" + section);
		
		this.vdi = vdi;

		section1 = new ThinClientGUIHelpPropertiesSection(this, section + "_" + subSection1, properties1, vdi, mask);
		
		subTopicProviders.add(section1);
	}
	
	public String getHelpTitle()
	{
		if (vdi != null)
			return vdi.getAttributeValue() + " " + super.getHelpTitle();
		
		return super.getHelpTitle();
	}
	
	public ThinClientGUIHelpPropertiesSection getSection1()
	{
		return section1;
	}
	
	public ThinClientGUIHelpPropertiesSection getSection2()
	{
		return section2;
	}
}
