package com.scapatech.web.mediator;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;

public final class WebHostKeeperMediatorInvoker extends WebMediatorInvoker
{
	public WebHostKeeperMediatorInvoker(){}
	
	public final void execute() throws MediatorDomException, MediatorAbandonException
	{
		WebHostMediatorInvokerAssistant.mediateHosts(true, this, domCentral, displayer, parameters);		
	}	
}