package com.scapatech.controller.mediator;


/**
 * Declared in connection with <code>DomListener</code>. This interface was 
 * intended to provide the functionality for managing <code>DomListener</code>s.
 * <code>DomListener</code>s were originally used to listen to events that
 * have to be reflected in the DOM tree (the JTree that displays the usecase).
 * Class like <code>ValueTableModel</code> keep a list of DomListeners that 
 * should be notified if the table changes. This list is manipulated through
 * this interface.
 * <br>
 * Currently not in use !
 *
 * @see com.scapatech.controller.mediator.IDomListener.core.testui.mediator.scapa.mediator.DomListener
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.DomChangedEvent
 */
public interface IDomModifier
{
    /**
     * Should add the specified listener to a list of DomListeners kept by the class
     * implementing this interface.
     *
     * @param l a listener to be added to the list of listeners
     */
	public void addDomListener(IDomListener l);
	
	
    /**
     * Should remove the specified listener from a list of DomListeners kept by the class
     * implementing this interface.
     *
     * @param l a listener to be removed from the list of listeners
     */
    public void removeDomListener(IDomListener l);
}