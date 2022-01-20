package com.scapatech.controller.mediator.collator;

import java.util.Vector;


/** The non-instantiable InterceptorConnector is the superclass of all interceptor connectors.
 *  The purpose of the interceptor connector is to receive events from the interceptor in the
 *  form which the interceptor is able to provide and translate these events into the intercept
 *  events as understood by the intercept listener; i.e. the collator.
 */

public abstract class InterceptorConnector extends Object implements Runnable
{        
    private Vector<InterceptListener> listeners;
    private Thread thread;
    boolean connectorError;
    String connectorErrorMessage;
    protected IInterceptorMediator framework;
    InterceptorConnectorConfiguration configuration;

    /** Constructs and interceptor connector
     */
    
    InterceptorConnector()
    {
        listeners = new Vector<InterceptListener>();
        thread = new Thread(this);
    }
    
    /** Lets the interceptor connector know what framework it belongs to.
     * @param framework the framework to which which the interceptor connector.
     */
    
    public void registerFramework(IInterceptorMediator framework)
    {
        this.framework = framework;
    }

    /** Starts the process of filtering traffic form the interceptor to the collator
     */
    
    public void execute()
    {
        thread.start();    
    }

    /** Looks ??? like this method is expected to be overriden by subclasses.
     */
                
    public void run()
    {
    }

    /** Sprays an intercept event out to all intercept listeners. There should
     *  be one listener, i.e. the collator.
     * @param interceptEvent the event to be sprayed
     */

    public synchronized void sendEvent(InterceptEvent interceptEvent)
    {
        for(int i = 0; i < listeners.size(); i++)
        {
            ((InterceptListener)listeners.elementAt(i)).processEvent(interceptEvent);
        }                
    }
    
    /** Registers a listener for spray of intercept events. There should be one 
     * listener, i.e. the collator.
     * @param interceptListener the intercept listener to register
     */

    public void addListener(InterceptListener interceptListener)
    {
        listeners.addElement(interceptListener);
    }    

    /** Returns the configuration information of the connector. This information
     *  will be needed by different kinds of interceptor invokers, so they can tell
     *  the interceptor where the connector is listening for them.
     */

    public InterceptorConnectorConfiguration getConfiguration()
    {
        return configuration;        
    }
    
    /** ??? Looks like this method is expected to be overriden by subclasses.
     */
                
    public void abandon() throws SocketInterceptorConnectorException
    {
    }
}

    
