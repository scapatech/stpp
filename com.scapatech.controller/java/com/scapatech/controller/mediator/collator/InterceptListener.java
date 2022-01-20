package com.scapatech.controller.mediator.collator;


/** The InterceptListener interface is implemented by classes which want to listen
 *  for intercept events coming from interceptors through the intercept connectors.
 *  There is one class which listens for intercept events from connectors; this is the
 *  collator.
 */

public interface InterceptListener extends java.util.EventListener
{
    /** Handles an event from a connector.
     * @param event the event to be handled
     */

    public void processEvent(InterceptEvent event);
}
