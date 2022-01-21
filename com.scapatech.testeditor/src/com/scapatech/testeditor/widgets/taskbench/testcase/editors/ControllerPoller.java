package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import com.scapatech.testeditor.scapa3.model.Controller;

public class ControllerPoller implements Runnable
{
	Controller controller;
	ControllerPollee pollee;
	
	public ControllerPoller(Controller controller, ControllerPollee pollee)
	{
		this.controller = controller;
		this.pollee = pollee;
	}
	
	
	public void run()
	{
		
	}
}
