package com.scapatech.web.mediator;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;

public final class WebHostRemoverMediatorInvoker extends WebMediatorInvoker
{
	public WebHostRemoverMediatorInvoker(){}
	
	public final void execute() throws MediatorDomException, MediatorAbandonException
	{
		WebHostMediatorInvokerAssistant.mediateHosts(false, this, domCentral, displayer, parameters);		
	}	
}