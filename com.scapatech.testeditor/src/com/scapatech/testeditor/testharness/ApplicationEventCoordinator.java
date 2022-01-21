package com.scapatech.testeditor.testharness;

import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testruntimemodel.EventCoordinator;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.events.EventQueue;
import com.scapatech.controller.testruntimemodel.messages.TestProgressMessage;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.EngineInterface;
import com.scapatech.engine.connector.FailureEvent;
import com.scapatech.engine.connector.ListenerException;
import com.scapatech.engine.profile.ProfileException;
import com.scapatech.testeditor.scapa3.model.ControllerException;
import com.scapatech.utils.document.DocumentHelper;

public class ApplicationEventCoordinator extends EventCoordinator
{
    public ApplicationEventCoordinator(ApplicationTest project)
    {
        this.test = project;
	}
    
	public ApplicationTest getApplicationTest()
	{
	    return (ApplicationTest)test;
	}
	
    public void run() throws ProfileException, ListenerException, EngineException, ControllerException, SCException
    {
    	String methodDesc = getClass().getSimpleName() + ".run";
    	
        test.resetTimeStamps();
        
        initCount = 0;
        quietCount = 0;
        
   		requestQueue = new EventQueue();
   		notificationQueue = new EventQueue();

   		mappings = new Hashtable<Integer, Modality>();
        
        createRequestProcessor("TestControllerRequestProcessor");
        createNotificationProcessor("TestControllerNotificationProcessor");
        
        processingRequests = true;
        processingNotifications = true;

   	    // Create the engine
        getFoundation().lockStatusMessage("Creating Scapa Engine...");
   	    test.addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(),"Creating Scapa Engine..."));
        
        if (getApplicationTest().getControllerHost() == null)
        	ec = new EngineConnector();
        else
        {
        	ec = new ControllerClient(getApplicationTest().getControllerHost(), getApplicationTest().getControllerPort());
        	
        	int connectBackPort = SCProtocol.SC_DEFAULT_RECONNECTION_PORT;
    		try
			{
				connectBackPort = getApplicationTest().getConnectBackPort();
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
        	
        	((ControllerClient)ec).connect(null, connectBackPort, 10000);
        }
        
        // Configure the engine        
       	getFoundation().lockStatusMessage("Configuring Scapa Engine...");
        test.addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(),"Configuring Scapa Engine..."));
        
        //ec.setTheProgram(getProject().getTheProgram());
        if (ec instanceof ControllerClient)
        {
	        try
			{
	        	ec.setProject(new DocumentHelper().convertDocumentToStringNoDTD(getTest().getDoc()));
			}
	        catch (Exception e)
			{
	        	throw new EngineException(e.getMessage());
			}
        }
        
        //ec.validateDistribution(project.getMachinesAsString());
        
        ec.setLassie(getTest().getTheSeaFile());

        ec.setHostName(test.getInstance().getName());
	    
	    if (!(test.getInstance().getPort().equals("null")))
	        ec.setListenerPortNumber(Integer.valueOf(test.getInstance().getPort()).intValue());
	    
	    ec.createEngineInstance();

	    ec.requestConfigure();

    	test.prepareForInitialisation(methodDesc);
        
       	getFoundation().lockStatusMessage("Initialising Users...");
        test.addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(),"Initialising Users..."));

        startEngineThreads(methodDesc);
        //requestThread.start();
        //notificationThread.start();

        ec.addNotificationListener(createNotificationListener());
        
        ec.programStart();
    }

    /**
     * Process requests made either explictly by the user, or implicitly
     * by the automated aspects of the interface.
     */
    public void processRequest()
    {
    	try
    	{
    		handleRequest();
    	}
    	catch(EngineException e)
    	{
        	getApplicationTest().fail_listener.runFailed("Engine Failure - " + e.getMessage());
    	}
    }
    
    /**
     * Process notifications received from the EngineConnector
     */
    public void processNotification()
    {
    	ne = handleNotification();
    }
    
    public void setRampTarget(int id, int target) throws EngineException
    {
    	String methodDesc = getClass().getSimpleName() + "::setRampTarget(ID:" + id + ", Target:" + target + ")";
    	if (ec instanceof ControllerClient)
    	{
    		verbose(methodDesc, "Set Ramper Concurrency target to " + target);
      		((ControllerClient)ec).setRampTarget(id, target);
    	}
    	else
    		error(methodDesc, "Unexpected problem - EngineConnector is not a ControllerClient!");
    }
    
    /*
    public void setRampAuto(int id, boolean auto) throws EngineException
    {
    	if (ec instanceof ControllerClient)
      		((ControllerClient)ec).setRampAuto(id, auto);
    }
    */
    
    public void autoTerminate(boolean abort, long delay)
    {
    	try
		{
    		ec.autoTerminate(abort, delay);
		}
    	catch(Exception e){e.printStackTrace();}
    }
    
    /**
     * Abort the test (stop it cleanly)
     */
    public void cleanAbort() 
    {
    	super.cleanAbort();
    	
        try
        {
        	getFoundation().showAbortDialog();
        }
        catch (NullPointerException e){}
    }
    
    @SuppressWarnings("deprecation")
	public void disconnect()
    {
    	try{requestThread.stop();}catch(Throwable t){}
    	
    	try{notificationThread.stop();}catch(Throwable t){}

    	try{ec.disconnect();}catch(Throwable t){}

    	running = false;
    }
    
    public void reconnect(EngineInterface ei) throws EngineException
    {
    	test.resetTimeStamps();
    	
   		requestQueue = new EventQueue();
   		notificationQueue = new EventQueue();

        createRequestProcessor("TestControllerRequestProcessor");
        createNotificationProcessor("TestControllerNotificationProcessor");
        
        running = true;
        processingRequests = true;
        processingNotifications = true;
        
   	    ec = ei;
   	    
		startEngineThreads(getClass().getSimpleName() + ".reconnect()");
   	    //requestThread.start();
        //notificationThread.start();
        
        ec.reconnect(createNotificationListener());
    }

   	protected void handleFailure(String contextDesc, FailureEvent fe)
   	{
    	String [] message = getFailureMessage(fe);
    	
       	getApplicationTest().fail_listener.runFailed("Engine Failure - "+message[0]+" - "+message[1]);
       	
       	super.handleFailure(contextDesc);
   	}
   	
    protected void handleRootSpawnDeleted(String methodDesc)
    {
    	verbose(methodDesc, "RootSpawn deleted");
    }
   	
    protected void handleProgramExit(String methodDesc, boolean success)
    {
        verbose(methodDesc, "ProgramExit confirmed" + (success ? "":" (with failure)"));
    }
    
    protected void handleProgramAbort(String methodDesc, boolean success)
    {
        verbose(methodDesc, "ProgramAbort confirmed" + (success ? "":" (with failure)"));
    }
}
