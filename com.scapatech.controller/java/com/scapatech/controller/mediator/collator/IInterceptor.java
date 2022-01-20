package com.scapatech.controller.mediator.collator;

import com.scapatech.controller.mediator.Displayer;

/** This interface is implemented by all interceptors
 */

public interface IInterceptor
{
    /** Returns a string containing the complete name of the interceptor connector class required by
     *  the interceptor invoker. The complete name includes the full package qualification.
     */
    public String getConnector();

    /** Passes the connector configuration information from the connector object to the
     *  interceptor object. The framework constructs the connector objects and transfers
     *  the configuration between the connector and the invoker. This is needed by different
     *  invokers so they can let the interceptors know where the connectors are listening.
     *  @param configuration the connector configuration
     */
    public void setConfiguration(InterceptorConnectorConfiguration configuration) throws InterceptException;
    
    public void setParameters(String [] parameters);

    public void setDisplayer(Displayer displayer);

    /** Starts the process of interception; sends the spies out.
     */
    public void startIntercept() throws InterceptException;

    /** Ends the process of interception; brings the spies home.
     */
    public void stopIntercept() throws InterceptException;
}
