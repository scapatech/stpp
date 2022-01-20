package com.scapatech.controller.mediator;

import org.w3c.dom.Element;


/**
 * <code>DomChangedEvent</code> is a custom event object that carries information
 * related to changes in the DomTree of which <code>DomListener</code> should be
 * notified.
 * <code>DomListener</code>s were originally used to listen to events that
 * have to be reflected in the DOM tree (the JTree that displays the usecase).
 * Class like <code>ValueTableModel</code> kept a list of DomListeners that 
 * should be notified if the table changes. 
 * <br>
 * Currently not in use !
 * 
 * @see com.scapatech.controller.mediator.IDomListener.core.testui.mediator.scapa.mediator.DomListener
 * @see com.scapatech.controller.mediator.IDomModifier.core.testui.mediator.scapa.mediator.DomModifier
 */
public class DomChangedEvent extends java.util.EventObject
{
    public static final int ELEMENT_ADDED   =   0x00000000;
    public static final int ELEMENT_CHANGED =   0x00000001;    
    
    Element element;
    int type;
    
    
    /**
     * Creates an instance of <code>DomChangedEvent</code>. Such an event is
     * always connected to a particular element in the usecase which might 
     * have changed.
     *
     * @param element the <code>Element</code> affected by this event
     * @param type the event type valid values are <code>DomChangedEvent.ELEMENT_ADDED 
     *        </code> and <code>DomChangedEvent.ELEMENT_CHANGED</code>
     * @param source the source of this event
     */
    public DomChangedEvent(Element element, int type, Object source)
    {
        super(source);
        this.element = element;
        this.type = type;
    }
    
    
    /**
     * Returns the element affected by this event.
     *
     * @return the element that has been changed or added
     */
    public Element getElement()
    {
        return element;
    }
    
    
    /**
     * Returns an integer specifying the type of this event. 
     *
     * @return the event type should be <code>DomChangedEvent.ELEMENT_ADDED 
     *         </code> or <code>DomChangedEvent.ELEMENT_CHANGED</code>
     */
    public int getType()
    {
        return type;
    }
}    