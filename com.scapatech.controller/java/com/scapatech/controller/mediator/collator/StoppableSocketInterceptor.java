package com.scapatech.controller.mediator.collator;

public abstract class StoppableSocketInterceptor extends SocketInterceptor 
{
	public boolean isStoppable()
	{
		return true;
	}
}
