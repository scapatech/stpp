package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import com.scapatech.testeditor.scapa3.model.Controller;

public interface ControllerPollee
{
	public boolean isDisposed(Controller controller);
	
	public void refresh(Controller controller);
}
