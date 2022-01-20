package com.scapatech.controller.testeditmodel.testcomponent.execute;

import com.scapatech.controller.testeditmodel.TEMElement;

public class TEMInitialisationSection extends TEMExecuteSection
{
	public TEMInitialisationSection(TEMElement parent)
	{
		super(parent);
	}
	
	public String getDomNodeName()
	{
		return DOM_INITIALISATION_SECTION_NAME;
	}
}