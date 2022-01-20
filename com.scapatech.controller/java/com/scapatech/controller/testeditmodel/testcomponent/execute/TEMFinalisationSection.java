package com.scapatech.controller.testeditmodel.testcomponent.execute;

import com.scapatech.controller.testeditmodel.TEMElement;

public class TEMFinalisationSection extends TEMExecuteSection
{
	public TEMFinalisationSection(TEMElement parent)
	{
		super(parent);
	}
	
	public String getDomNodeName()
	{
		return DOM_FINALISATION_SECTION_NAME;
	}
}