package com.scapatech.controller.mediator.collator;



/** The InterceptorSocketConnectorConfiguration is an accompaniment to the InterceptorSocketConnector.
 *  It is a container for the connection information specific to a socket connector; i.e. the host 
 *  name and the TCP/IP port number.
 */

public class SocketInterceptorConnectorConfiguration extends InterceptorConnectorConfiguration 
{
    private String host;
    private String port;

    /** Constructs an InterceptorSocketConnectorConfiguration which holds the host name
     *  and the TCP/IP port number.
     *  @param host the hot name
     *  @param port the port number
     */
    
    public SocketInterceptorConnectorConfiguration(String host, String port)
    {
        super();
        this.host = host;
        this.port = port;
    }

    /** Returns the host name.
     */

    public String getHost()
    {
        return host;
    }
    
    /** Returns the TCP/IP port number.
     */

    public String getPort()
    {
        return port;
    }
}
