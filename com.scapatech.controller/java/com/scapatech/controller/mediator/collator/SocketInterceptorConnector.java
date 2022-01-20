package com.scapatech.controller.mediator.collator;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.Vector;

import com.scapatech.controller.mediator.MediatorStrings;


/** The InterceptorSocketConnector is an interceptor connector for interceptors which are able to
 *  send information through a TCP/IP connection. The intereptor connector uses a socket to listen
 *  for connections and messages, hence the name. This is a concrete subclass of InterceptorConnector.
 */
public class SocketInterceptorConnector extends InterceptorConnector
{        
    protected ServerSocket serverSocket;
    protected Vector<SocketInterceptorConnection> connections;
    
    /** Constructs a new interceptor socket connector. This creates a server socket and lets the
     *  server socket provider choose the port number. The port number and the hostname as "localhost"
     *  are used to construct an interceptor socket connector configuration.
     */
    protected SocketInterceptorConnector() throws SocketInterceptorConnectorException
    {
        super();
        
        try
        {
            serverSocket = new ServerSocket(0);
        }
        catch(IOException e)
        {
            throw new SocketInterceptorConnectorException(e.getClass().getName() + " " + e.getMessage());
        }        

        String hostName = null;
        
        try
        {
            hostName = InetAddress.getLocalHost().getHostName();
        }
        catch (Exception e){}

        configuration = new SocketInterceptorConnectorConfiguration(hostName, serverSocket.getLocalPort() + "");
        
        connections = new Vector<SocketInterceptorConnection>();
	}
	
    /** Returns the port number of the server socket.
     */
	public int getPort()
	{
	    return serverSocket.getLocalPort();
	}

    /** Called when the connection has been terminated. If its the last connection in the pool, closes
     * the server socket and notifies the framework of connector termination.
     */
    public synchronized void connectionTerminated(SocketInterceptorConnection connection) throws SocketInterceptorConnectorException
    {
        connections.remove(connection);
        
        if (connections.size() == 0)
        {
            try
            {
                close();
            }
            catch(SocketInterceptorConnectorException e)
            {
                throw new SocketInterceptorConnectorException(e.getClass().getName() + " " + e.getMessage());
            }
        
            framework.terminationNotification(this);    
        }        
    }
        
    /** Called when the connection has been terminated with error. Closes the server socket and notifies the
     *  framework of connector termination.
     */
    public synchronized void connectionTerminatedWithError(SocketInterceptorConnection connection, String message)            
    {        
        framework.terminateWithError(message);
    }
    
    /** The run method performs the business of receiving the byte stream from the socket and
     *  sending events to the collator. The method waits for clients to connect then delegates
     *  the socket to an InterceptorConnectorConnection, until all clients disconnects or the connection
     *  is otherwise terminated.
     */
    public void run()
    {
        boolean running = true;
        
        while(running)
        {
            try
            {    
                Socket socket = serverSocket.accept();                    

                framework.displayStatus(MediatorStrings.getString("INTERC_SOCKT_CONNECTOR_DISP_STATUS_APP_DETECT"));
                
                connections.add(new SocketInterceptorConnection(this, socket));
            }
            catch(SocketException e)
            {
                // closure of socket while waiting at accept is OK
                running = false;
            }
            catch(SocketInterceptorConnectionException e)
            {
                framework.terminateWithError(e.getClass().getName() + " " + e.getMessage());
                running = false;
            }
            catch(IOException e)
            {
                framework.terminateWithError(e.getClass().getName() + " " + e.getMessage());
                running = false;
            }                           
        }
    }

    /** Looks like this method attempts to abandon the interceptor connector.
     */
    public void abandon() throws SocketInterceptorConnectorException
    {
        for (int i=0; i<connections.size(); i++)
        {
            SocketInterceptorConnection connection = (SocketInterceptorConnection)connections.elementAt(i);
            
            if(connection != null)
            {
                connection.abandon();    
            }
        }    
        
        try
        {                
            close();                    
        }
        catch(SocketInterceptorConnectorException e)
        {                        
            throw new SocketInterceptorConnectorException(e.getClass().getName() + " " + e.getMessage());
        }

    }

    /** Closes the server socket iff there is one.
     */
    public void close() throws SocketInterceptorConnectorException
    {        
        if(serverSocket != null)        
        {
            try
            {
                serverSocket.close();
            }
            catch(IOException e)
            {
                throw new SocketInterceptorConnectorException(e.getClass().getName() + " " + e.getMessage());
            }
        }
    }
}

    
