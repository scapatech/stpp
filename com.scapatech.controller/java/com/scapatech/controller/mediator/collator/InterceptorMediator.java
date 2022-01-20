package com.scapatech.controller.mediator.collator;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.mediator.MediatorStrings;

/** The CaptureMediator is the framework of capture. The framework creates the collator and
 *  all interceptor connectors and interceptor invokers. This version of the framework provides
 *  for a single interceptor, so one and only one interceptor connector and interceptor invoker
 *  pair is created.
 *  <P>
 *  The framework is invoked from the mediator which has overall control of the taskbench, so the
 *  class implements IMediator. The name of the interceptor invoker class is passed from 
 *  the mediator to the collator as the zeroth and only element of the parameters.
 */

public class InterceptorMediator implements IInterceptorMediator
{    
    protected Displayer displayer;
    protected DomCentral domCentral;
    protected String collatorClass;
    protected IInterceptor interceptor;             
    protected InterceptorConnector connector;                    
    protected String[] parameters;
    protected String[] collatorParameters;
    
    private Collator collator;    
    private boolean lock;
    private int activeConnectors;
    private boolean abandoned;
    
    public void setDisplayer(Displayer displayer)
    {
        this.displayer = displayer;
    }
    
    public Displayer getDisplayer()
    {
        return displayer;
    }    

    public void setParameters(String[] parameters)
    {
        this.parameters = parameters;    
    }
    
    public void setCollatorParameters(String [] parameters)
    {
    	this.collatorParameters = parameters;
    }

    public void setDomCentral( DomCentral domCentral )
    {
        this.domCentral = domCentral;
    }
    
    public void setLock( boolean lock )
    {
        this.lock = lock;
    }

    public boolean hasLock()
    {
        return lock;
    }
    
    public void freeze()
    {
        // do nothing
    }
    
    public void unfreeze()
    {
        // do nothing
    }

    public void display(Document usecase)
    {
        // do nothing
    }

    public void displayError(String message)
    {
        if(displayer != null)
            displayer.setError(message);
    }
    
    public void displayStatus(String message)
    {
        if(displayer != null)
            displayer.setStatus(message);
    }
    
    public void execute() throws MediatorDomException, MediatorAbandonException
    {        
        if(parameters.length != 1)
            throw new MediatorDomException(MediatorStrings.getString("SNIFFER_FRMWRK_MEDI_DOM_EXCP_WRONG_NO"));
        
        try
        {
            interceptor = (IInterceptor)createObject(parameters[0]); 
            connector = (InterceptorConnector)createObject(interceptor.getConnector());
            connector.registerFramework(this);
            interceptor.setConfiguration(connector.getConfiguration());
        	interceptor.setDisplayer(displayer);
        	interceptor.setParameters(collatorParameters);
        }
        catch(InterceptorFactoryException e)
        {
			throw new MediatorDomException(e.getClass().getName() + " " + e.getMessage());
        }
        catch(InterceptException e)
        {
            throw new MediatorDomException(e.getClass().getName() + " " + e.getMessage());
        }
        
        domCentral.addDomManipulator(this);
        domCentral.requestLock(this);
       	collator = new Collator(domCentral.getApplication(), domCentral.getUsecase(this), this); 
        connector.addListener(collator);        
        connector.execute();        
        activeConnectors++;

        try
        {
            interceptor.startIntercept();
            
            interceptStarted();
  
        }
        catch(InterceptException e)
        {
            displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_CAPT_ABAND"));
            domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);
            throw new MediatorDomException(e.getClass().getName() + " " + e.getMessage());
        }
                 
        displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_READY"));
        
        waitForTermination();
        
        interceptFinished();

        try
        {
            interceptor.stopIntercept();
        }
        catch(InterceptException e)
        {
            displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_CAPT_ABAND"));
            domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);
            throw new MediatorDomException(e.getClass().getName() + " " + e.getMessage());
        }

        /*  The following clause is commented out in order that abandoning capture does not cause the
            trace to be lost */
        /*    
        if(abandoned)
        {
            displayStatus("The capture was abandoned");
            domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);
            throw new MediatorAbandonException("Capture abandoned");
        }
        */
        
        try
        {
			displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_COLLATING"));
			
            collator.collate();
	        domCentral.releaseLockWithUpdate(this);
            domCentral.removeDomManipulator(this);
            
			displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_COL_COMPLET"));
        }

        catch(CollatorException e)
        {
            domCentral.releaseLockWithoutUpdate(this);
            domCentral.removeDomManipulator(this);
            throw new MediatorDomException(e.getClass().getName() + MediatorStrings.getString("SNIFFER_FRMWRK_MEDI_DOM_EXCP_CAPT_NOT_COMPLT")+"  " + e.getMessage());
        }		        		

        displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_CAPT_COMPLETED"));    
    }
    
    protected void interceptStarted() throws MediatorDomException
    {
    	// Do nothing
    }
    
    protected void interceptFinished() throws MediatorDomException
    {
    	// Do nothing
    }

    /** Waits for all active connectors to become terminated.
     */

    public synchronized void waitForTermination() throws MediatorDomException
    {
        try
        {
            if(!abandoned)
            {
                if(activeConnectors > 0)
                {                                  
                    wait();
                    waitForTermination();
                }
            }
        }

        catch(InterruptedException e)
        {
            throw new MediatorDomException(e.getClass().getName() + " " + e.getMessage());
        }
    }
    
    /** Signals that something has terminated with error and abandons the capture process.
     *  @param message a text message saying something about the error
     */

    public synchronized void terminateWithError(String message)
    {
        displayError(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_ERROR_CAPT_ABORTED")+"\n(" + message + ")");
        abandon();
    }
    
    /** Signals that an interceptor connector has terminated.
     *  @param object the (we hope) interceptor connector which has terminated
     */

    public synchronized void terminationNotification(Object o)
    {   
        if(o instanceof InterceptorConnector)
        {
            displayStatus(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_STATUS_CONEC_TERMIN"));
            activeConnectors--;            
            notify();
        }
        else
        {
            displayError(MediatorStrings.getString("SNIFFER_FRMWRK_DISP_ERROR_UNRECG_NOTIF"));
            abandon();
        }
    }

    /** This method attempts to abandon the capture process.
     */
	public synchronized void abandon()
    {
        try
        {
            connector.abandon();
        }
        catch(SocketInterceptorConnectorException e)
        {            
            displayError(e.getClass().getName() + " " + e.getMessage());        
        }
        
        activeConnectors--;
        abandoned = true;        
        notify();
    }


    /** This method is a generic factory for objects in classes with a
     *  zero argument constructor. This is used to manufacture the interceptor invoker
     *  and the interceptor connector.
     *  @param classname the name of the class to manuafacture an instance of
     */

    public Object createObject(String classname) throws InterceptorFactoryException
    {
        try
        {
            return Class.forName(classname).newInstance();
        }
        catch (Throwable t)
        {
            throw new InterceptorFactoryException("Unable to instantiate '" + classname + "' - " + t.getClass().getSimpleName() + "(" + t.getMessage() + ")");
        }
    }        
	
	public Object createObject(String classname, byte[] bytes) throws InterceptorFactoryException
	{
		try
		{
			Object byteArray = java.lang.reflect.Array.newInstance(Byte.TYPE, bytes.length);

			for(int i=0; i<bytes.length; i++)
				java.lang.reflect.Array.setByte(byteArray, i, bytes[i]);
			
			return Class.forName(classname).getDeclaredConstructor(new Class[]{Class.forName("[B")}).newInstance(new Object[]{byteArray});
		}
		catch (Throwable t)
		{
			throw new InterceptorFactoryException("Unable to instantiate '" + classname + "' - " + t.getClass().getSimpleName() + "(" + t.getMessage() + ")");
		}
	}
	
	public void startTimer(String timerName)
	{
		if (interceptor instanceof ICaptureTimers)
			try
			{
				((ICaptureTimers)interceptor).startTimer(timerName);
			}
			catch (MediatorDomException e)
			{
				displayError(e.getClass().getName() + " " + e.getMessage());
			}
	}
	
	public void stopTimer(String timerName)
	{
		if (interceptor instanceof ICaptureTimers)
			try
			{
				((ICaptureTimers)interceptor).stopTimer(timerName);
			}
			catch (MediatorDomException e)
			{
				displayError(e.getClass().getName() + " " + e.getMessage());
			}
	}
}
