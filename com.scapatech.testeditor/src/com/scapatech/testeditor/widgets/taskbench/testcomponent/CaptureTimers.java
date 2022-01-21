package com.scapatech.testeditor.widgets.taskbench.testcomponent;

import com.scapatech.controller.mediator.collator.CollatorException;

public interface CaptureTimers
{
	public void logTimer(String methodName, String timerName) throws CollatorException;
}
