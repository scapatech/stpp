package com.scapatech.controller.testeditmodel.testcomponent.execute;

import com.scapatech.controller.testeditmodel.TEMElement;

public class TEMExecuteLoopSection extends TEMExecuteSection
{
	public TEMExecuteLoopSection(TEMElement parent)
	{
		super(parent);
	}
	
	public String getDomNodeName()
	{
		return DOM_MAIN_LOOP_NAME;
	}
	
	public int getTotalWaitTime()
	{
		int totalWaitTime = 0;
		
		for (int i=0; i<children.size(); i++)
			totalWaitTime += ((TEMExecuteChild)children.get(i)).getWaitTime();
		
		return totalWaitTime;
	}
}