package com.scapatech.controller.mediator;





/**
 * Classes wishing to access the usecase and application Documents through DomCentral
 * must implement this interface
 *
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.DomCentral
 */
public interface IDomManipulator
{
	/**
	 * Should remain empty unless the implementation contains a visual element,
	 * in which case this should update the visual element in line with the document
	 *
	 * @param usecase The document used for updating
	 */
    public void display( org.w3c.dom.Document usecase );
    
    /**
     * The DomManipulator should keep an internal record of whether it currently
     * has a lock.  This returns that value
     *
     * @return Whether or not the DomManipulator has a lock
     * @see #setLock( boolean )
     */
    public boolean hasLock();
    
    /**
     * Should remain empty unless the implementation contains a visual element,
     * in which case this call should have the effect of disabling the entire
     * visual element
     *
     * @see #unfreeze
     */
    public void freeze();
    
    /**
     * Sets DomCentral, and registers the DomManipulator with DomCentral
     *
     * @return input A DomCentral instance
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the registration
     * with DomCentral fails
     */
    public void setDomCentral( DomCentral input ) throws MediatorDomException;
    
    /**
     * Sets an internal representation of whether the DomManipulator has a lock 
     * or not
     *
     * @param input The lock state
     * @see #hasLock
     */
    public void setLock( boolean input );
    
    /**
     * Should remain empty unless the implementation contains a visual element,
     * in which case this call should have the effect of enabling the entire
     * visual element
     *
     * @see #freeze
     */
    public void unfreeze();
}