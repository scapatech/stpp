package com.scapatech.controller.mediator.collator;

import com.scapatech.controller.mediator.IMediator;

public interface IInterceptorMediator extends IMediator
{
	public void displayStatus(String statusMsg);
	
	public void displayError(String errorMsg);
	
	public void terminateWithError(String errorMsg);
	
	public void terminationNotification(Object o);
	
	public Object createObject(String className) throws InterceptorFactoryException;
	
	public Object createObject(String className, byte [] bytes) throws InterceptorFactoryException;
}
