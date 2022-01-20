package com.scapatech.controller.mediator.collator;

import java.io.IOException;

import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.MediatorStrings;
import com.scapatech.utils.Utilities;

/** The SocketInterceptorInvoker class is a convenience class for interceptors which use the
 *  socket connector. It performs the part of the interceptor invoker process which is related
 *  just to hooking the interceptor up with the socket connector. The concrete interceptor invoker
 *  which subclasses the SocketInterceptorInvoker just has to deal with the other parts of the
 *  socket invoker process.
 */

public abstract class SocketInterceptor implements IInterceptor 
{
    protected SocketInterceptorConnectorConfiguration configuration;    
    
    protected Displayer displayer;
    
    protected String[] parameters;

    /** Constructs a SocketInterceptorInvoker
     */

    public SocketInterceptor()
    {
    }
        
    /** Returns the name of the connector class. Note that this method is final, so subclasses cannot override.
     */

    public String getConnector()
    {
        return SocketInterceptorConnector.class.getName();
    }

    /** Accepts the configuration information from the sockect connector.
     *  @param configuration the socket connector configuration
     */

    final public void setConfiguration(InterceptorConnectorConfiguration configuration) throws SocketInterceptorException
    {
        if(configuration instanceof SocketInterceptorConnectorConfiguration)
        {
            this.configuration = (SocketInterceptorConnectorConfiguration)configuration;
        }
        else
        {
            throw new SocketInterceptorException(MediatorStrings.getString("SOCKET_INTER_INVK_EXCP_INVL_COLLATOR"));
        }
    }

    /** ???
     */
    
	public void setDisplayer(Displayer displayer)
	{
		this.displayer = displayer;
	}
	
	public void setParameters(String [] parameters)
	{
		this.parameters = parameters;
	}

    /** The concrete subclasses of SocketInterceptInvoker must provide an implementation
     *  of startIntercept which starts the interception process, i.e. sends the spies out.
     *  This implementation must call startSocketIntercept at the appropriate point in order
     *  to do the socket connector related part.
     */
    
    public abstract void startIntercept() throws SocketInterceptorException;

    /** The concrete subclasses of SocketInterceptInvoker must provide an implementation
     *  of stopIntercept which stops the interception process, i.e. brings the spies home.
     *  This implementation must call stopSocketIntercept at the appropriate point in order
     *  to do the socket connector related part.
     */
    
    public abstract void stopIntercept()throws SocketInterceptorException;     

    /** This is a convenience method for running an external native process. It is final so
     *  subclasses cannot override; but subclasses can use this method when they need to run
     *  external processes.
     */
    
    final protected void runExternalProcess(String[] args) throws SocketInterceptorException
    {
        try
        {
            Runtime runtime = Runtime.getRuntime();
            Process process = runtime.exec(args);
            process.waitFor();
            int retCode = process.exitValue();

            if (retCode != 0)
            {
                throw new SocketInterceptorException(MediatorStrings.getString("SOCKET_INTER_INVK_EXCP_PROCESS")+" " + args[0] +" "+ MediatorStrings.getString("SOCKET_INTER_INVL_EXCP_PROCESS1")+" " + retCode);
            }
        }
        
        catch(IOException e)
        {
            throw new SocketInterceptorException(e.getClass().getName() + " " + e.getMessage());
        }
        
        catch(InterruptedException e)
        {
            throw new SocketInterceptorException(e.getClass().getName() + " " + e.getMessage());
        }               
    }   


    /** Starts the socket connector stuff. In fact this method runs an external program called
     *  sniffreg.exe to plant the host name and port number from the socket connector
     *  configuration into the windows registry. This part of the cooperation between the
     *  socket connector and the sniffshare.dll library which is used by native interceptors.
     *  Here we are getting close to the down and dirty of spies in the wild.
     */
  
    final protected void startSocketIntercept() throws SocketInterceptorException
    {        
        String[] args = new String[3];        
        args[0] = "\"" + Utilities.stdPath("bin\\sniffreg") + "\"";
        args[1] = configuration.getHost();
        args[2] = configuration.getPort();      
        runExternalProcess(args);
    }        

    /** Stops the socket connector stuff. In fact this might be a no-op at the moment but
     *  of course that could change withouth warning so you subclasses had better call this
     *  method in your stopIntercept implementation.
     */
  
    final protected void stopSocketIntercept()throws SocketInterceptorException
    {
    }
}
