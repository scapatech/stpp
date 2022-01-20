package com.scapatech.controller.mediator.collator;

import com.scapatech.controller.mediator.MediatorDomException;

public interface ICaptureTimers
{
	public void startTimer(String name) throws MediatorDomException;
	
	public void stopTimer(String name) throws MediatorDomException;
}
