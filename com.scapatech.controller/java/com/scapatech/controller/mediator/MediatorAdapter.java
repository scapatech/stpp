package com.scapatech.controller.mediator;



/**
 * Adapter class which implements all MediatorInvoker methods. The MediatorInvoker interface
 * is an extension of DomManipulator, so functions from both interfaces are covered in this
 * adapter.  All the functions here are  empty with the exception of setLock, which works 
 * correctly, and setDomCentral and setDisplayer, which do the obvious
 *
 * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker
*/
public class MediatorAdapter implements IMediator
{
	private boolean		lock = false;
	protected DomCentral	domCentral;
	protected Displayer     displayer;
	protected String[]      parameters;
	
    /**
     * Empty abandon method
     *
     * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker#abandon
     */
    public void 	abandon()
    {
        
    }
    
    /**
     * Empty display method
     *
     * @param usecase A usecase document
     * @see com.scapatech.controller.mediator.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator#display( org.w3c.dom.Document )
     */
    public void display( org.w3c.dom.Document usecase )
    {
        
    }
    
    /**
     * Empty execute method
     *
     * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker#execute
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException Commonly gets thrown in execute
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorAbandonException Commonly thrown when user wishes to abandon
     */
    public void		execute()
    	throws MediatorDomException, MediatorAbandonException
    {

    }
    
    /**
     * Empty freeze method.  Intended so that the subclass would not be enabled when another
     * invoker has a lock on DomCentral
     *
     * @see com.scapatech.controller.mediator.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator#freeze
     */
    public void freeze()
    {
        
    }
    
    /**
     * Working hasLock method.  Note that, if this class is instantiated without being subclassed,
     * then there is actually no way that the lock can be set to true, as setLock is a shell
     *
     * @see com.scapatech.controller.mediator.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator#hasLock
     */
    public boolean hasLock()
    {
    	return lock;    
    }
    
    /**
     * Sets the protected Displayer object
     *
     * @param input A displayer
     * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker#setDisplayer( Displayer )
     */
    public void     setDisplayer( Displayer input )
    {
        displayer = input;
    }
    
    /**
     * Sets the protected DomCentral object
     * @param input A DomCentral object
     * @exception If DomCentral.addDomManipulator throws an exception
     * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker#setDomCentral( DomCentral )
     * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.DomCentral
     */
    public void setDomCentral( DomCentral input ) throws MediatorDomException
    {
        domCentral = input;
        
        domCentral.addDomManipulator( this );   
    }
    
    /**
     * Empty setLock method
     *
     * @param input A boolean which the lock would normally be set to
     * @see com.scapatech.controller.mediator.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator#setLock( boolean )
     */
    public void setLock( boolean input )
    {
        
    }
    
    /**
     * Working setParameters method
     *
     * @param input A string array of parameter values.  What these might be for is entirely dependent
     * upon the particular subclass wants them for
     * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker#setParameters( String[] )
     */
    public void     setParameters( String[] input )
    {
        parameters = input;
    }
    
    /**
     * Empty unfreeze method
     *
     */ 
    public void unfreeze()
    {
        
    }
    
}