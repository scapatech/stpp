package com.scapatech.controller.mediator;

import java.util.*;



/**
 * <code>DomListener</code>s were originally used to listen to events that
 * have to be reflected in the DOM tree (the JTree that displays the usecase).
 * Class like <code>ValueTableModel</code> kept a list of DomListeners that 
 * should be notified if the table changes. 
 * <br>
 * Currently not in use !
 *
 * @see com.scapatech.controller.mediator.IDomModifier.core.testui.mediator.scapa.mediator.DomModifier
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.DomChangedEvent
 */
public interface IDomListener extends EventListener
{
    /**
     * Implementation of this method takes care of the actions to be taken
     * in response to the given <code>DomChangedEvent</code>.
     *
     * @param event the event that triggers a call to this method
     */
    public void domChanged(DomChangedEvent event);
}