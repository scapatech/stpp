package com.scapatech.controller.mediator;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;

/**
 * By extending this class, Mediator implementations can operate against a rich Scapa TestComponent model, as opposed to a generic DOM model.
 * 
 * @author NeilS_000
 *
 */
public abstract class TestComponentMediatorAdapter extends MediatorAdapter
{
	public void	execute() throws MediatorDomException, MediatorAbandonException
    {
		try
		{
			domCentral.requestLock( this );

			TEMTestComponent component = new TEMTestComponent(new TEMTestComponentsContainerTest());
			
			component.setDomElement(domCentral.getUsecase(this).getDocumentElement());
			
			transformTestComponent(component);

			domCentral.setUsecase(component.getDomElement().getOwnerDocument(), component.getApplicationName());
			
			domCentral.releaseLockWithUpdate(this);
	    }
		catch(Exception e) 
		{
			domCentral.releaseLockWithoutUpdate(this);
			throw new MediatorDomException(e.getClass() + " - " + e.getMessage());
	    }
    }
	
	public abstract void transformTestComponent(TEMTestComponent tc) throws TEMInvalidTestException;
}