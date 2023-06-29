package com.scapatech.controller.testruntimemodel;

import java.awt.Cursor;
import java.io.FileReader;
import java.io.StreamTokenizer;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testruntimemodel.events.EventQueue;
import com.scapatech.controller.testruntimemodel.events.RequestEvent;
import com.scapatech.controller.testruntimemodel.events.RequestStoreEvent;
import com.scapatech.controller.testruntimemodel.iface.ITestHarness;
import com.scapatech.controller.testruntimemodel.messages.AgentMessage;
import com.scapatech.controller.testruntimemodel.messages.TestProgressMessage;
import com.scapatech.engine.connector.AgentExitsNotificationEvent;
import com.scapatech.engine.connector.AgentStartNotificationEvent;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.EngineInterface;
import com.scapatech.engine.connector.FailureEvent;
import com.scapatech.engine.connector.MessageNotificationEvent;
import com.scapatech.engine.connector.NotificationEvent;
import com.scapatech.engine.connector.NotificationListener;
import com.scapatech.engine.connector.ProgramAbortEvent;
import com.scapatech.engine.connector.ProgramExitsEvent;
import com.scapatech.engine.connector.ProgramFinishEvent;
import com.scapatech.engine.connector.RootSpawnCreateNotificationEvent;
import com.scapatech.engine.connector.SemaphoreCreateNotificationEvent;
import com.scapatech.engine.connector.SemaphoreDeleteNotificationEvent;
import com.scapatech.engine.connector.SemaphoreUpdateNotificationEvent;
import com.scapatech.engine.connector.SpawnCreateNotificationEvent;
import com.scapatech.engine.connector.SpawnDeleteNotificationEvent;
import com.scapatech.engine.connector.UserdefinedNotificationEvent;
import com.scapatech.engine.connector.VariableCreateNotificationEvent;
import com.scapatech.engine.connector.VariableDeleteNotificationEvent;
import com.scapatech.engine.connector.VariableUpdateIntNotificationEvent;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;

/**
 * The <code>EventCoordinator</code> manages the exchange of information between
 * The TestBench and the <code>com.scapatech.engine.connector.EngineConnector</code>
 * at runtime. Information flows in two directions each of which has associated 
 * objects within the EventCoordinator at runtime.
 *
 * For information flowing from the EngineConnector to the TestBench; when the user
 * starts a run a <code>MyEngineListener</code> is constructed and registered with
 * the EngineConnector. Whenever the listener receives a <code>NotificationEvent</code>
 * it simply queues it in the <code>notificationQueue</code>. It is then the job of the
 * <code>notificationThread</code> running the <code>NotificationProcessor</code> code
 * to repeatedly get the next event from the <code>notificationQueue</code> and
 * pass it into the <code>processNotification()</code> method which switches on the
 * event type and acts accordingly.
 *
 * For information flowing from the TestBench to the EngineConnector (i.e. requests
 * to modify the state of the runtime engine in some way); if those requests originate
 * in the <code>processNotification()</code> method (as a response to some information
 * receieved from the EngineConnector then the appropriate request events
 * are constructed and added directly to the <code>requestQueue</code> as required. If 
 * those requests originate from user interactions with the GUI then the method
 * <code>store(int, int)</code> (acting as the entry point for external objects) is
 * responsible for constructing and queueing request events in the
 * <code>requestQueue</code>.   It is then the job of the <code>requestThread</code> 
 * running the <code>RequestProcessor</code> code to repeatedly get the next event
 * from the <code>requestQueue</code> and pass it into the <code>processRequest()</code>
 * method which switches on the event type and exercises the EngineConnector
 * interface accordingly.
 */
 
public abstract class EventCoordinator implements Logger
{
	public static final String EVENT_COORDINATOR_NAME 	= "Event-Coordinator";
	
    // Convenient constants to hold engine object identifier extensions
    public static final String GROUP = "group";
    public static final String USERS = "users";
    public static final String MODE = "mode";
    public static final String CNTL = "cntl";
    public static final String THINK = "think";
    public static final String SLEEP = "sleep";
    public static final String SAMPLE = "sample";
    public static final String RAMP = "ramp_wait";
    public static final String RAMPMULT = "ramp_mult";
    public static final String AUTORESONATE = "autoresonate";
    public static final String BANDWIDTH = "bandwidth";
    public static final String WAIT_MULT = "wait_multiplier";
    public static final String MAINTAIN = "maintain";
    public static final String LAST_RESPONSE_TIME = "last_response_time";
    public static final String USERS_RUNNING = "users_running";
    
	public static ThreadGroup threadGroup = new ThreadGroup(EVENT_COORDINATOR_NAME);
    
    protected ScapaTest test;
    
    protected EngineInterface ec;	// The EngineConnector with which this EventCoordinator will communicate

    protected RequestProcessor requestProcessor;
    protected NotificationProcessor notificationProcessor;
    
    protected Thread requestThread;		// Thread to process requests from the UI to the engine       
	protected Thread notificationThread;	// Thread to process notifications from the engine to the UI
	
	protected EventQueue requestQueue;		// Queue buffer holding request events
    protected EventQueue notificationQueue;	// Queue buffer holding notification events
    
    protected boolean requestProcessorStarted;		// Used to ensure that requestProcessor has fully started
    protected boolean notificationProcessorStarted;	// Used to ensure that notificationProcessor has fully started

    protected boolean processingRequests;			// Control boolean for requestThread (allows clean termination)
    protected boolean processingNotifications;    // Control boolean for notificationThread (allows clean termination)
    
    protected long requestCount;
    protected long notificationCount;
    
    protected int rootSpawnID;		// Engine object identifier of root spawn
    protected int testAgentID;		// Engine object identifier of main/test agent
    protected int sampleVariableID;	// Engine object identifier of sampling (tracing) control variable
    
    protected Hashtable<Integer, Modality> mappings;		// Maps variable and emitter (virtual user) agent idents to their Modalities 
    
	protected boolean running;				// Indicates whether a test is running (in the broadest possible sense). A test will be 'running' from the moment the user presses the Run button, until just after the results files are generated
    protected boolean initialisationStarted;
    protected boolean finalisationStarted;

    protected int initCount;	// The number of Modalities which have completed initialisation at runtime
    protected int quietCount;	// The number of Modalities which are ready for finalisation (no more active users) at runtime    
    protected int finiCount;	// The number of Modalities which have completed finalisation at runtime
    
    protected NotificationEvent ne;				// The EventCoordinator processes notification events from the engine one at a time. This temporary holder for the event being processed is declared here in order to avoid the overhead of a separate decleration for each event
    protected UserdefinedNotificationEvent ue;	// Most notification events received from the runtime engine are user-defined notification events. This temporary holder for such events is declared here in order to avoid the overhead of a separate decleration for each event
    protected MessageNotificationEvent me;		// Message Notification Event used by the Engine Listener to pass messages to the EventCoordinator. This temporary holder for such events is declared here in order to avoid the overhead of a separate decleration for each event
    
    String notificationFailureMsg = null;
    String requestFailureMsg = null;
    
	public ITestHarness getFoundation()
	{
		return test.uiHarness;
	}
	
	public ScapaTest getTest()
	{
		return test;
	}
	
    public void startEngineThreads(String methodDesc)
    {
    	// We really want to guarantee that both these threads are fully up-and-running (actively waiting for requests/notifications) before we return from this method
    	
    	debug(methodDesc, "Starting Engine Request/Notification threads...");
    	
    	notificationFailureMsg = null;
    	
    	requestProcessorStarted = false;
    	notificationProcessorStarted = false;
    	
    	requestCount = 0;
    	notificationCount = 0;
    	
    	requestThread.start();
    	notificationThread.start();
    	
    	while (!requestProcessorStarted || !notificationProcessorStarted)
    		try{Thread.sleep(60);}catch(InterruptedException ignore){}
        
        debug(methodDesc, "Engine Request/Notification threads started!");
    }
	
	/**
	 * The code executed by the <code>notificationThread</code> whose job
	 * is simply to process notification events from the
	 * <code>EngineConnector</code> to the UI.
	 */
	protected class NotificationProcessor implements Runnable
	{
	    public void run()
        {
	    	log(null, "Thread Started");
	    	
	    	verbose(null, "Awaiting test-progress notification events from the running test engine...");
	    	
	    	notificationProcessorStarted = true;
	    	
            while (processingNotifications)
            	processNotification();
            
            debug(null, "Service-loop terminated");
            
            log(null, "Thread Completed");
        }
    }
    
	/**
	 * The code executed by the <code>requestThread</code> whose job
	 * is simply to process request events from the UI to the 
	 * <code>EngineConnector</code>.
	 */
    protected class RequestProcessor implements Runnable
    {
        public void run()
        {
        	log(null, "Thread Started");
        	
        	verbose(null, "Awaiting test-control request events from the TestController...");
        	
            test.startConditionLogger();
            
            requestProcessorStarted = true;
            
            while (processingRequests)
            	processRequest();
            
            debug(null, "Service-loop terminated");
            
            processingNotifications = false;
            
            setRunning(false);
            
            ec.cleanup();
            
    	    test.stopConditionLogger();
    	    
    	    test.runCompleted(getClass().getSimpleName());
    	    
    	    log(null, "Thread Completed");
    	    
    	    finished();
        }
    }   
    
    protected void finished()
    {
    	// Do nothing
    }
    
    public void createRequestProcessor(String threadName)
    {
        requestThread = new Thread(threadGroup, requestProcessor = new RequestProcessor());
        requestThread.setName(threadName);
    }
    
    public void createNotificationProcessor(String threadName)
    {
	    notificationThread = new Thread(threadGroup, notificationProcessor = new NotificationProcessor());
		notificationThread.setName(threadName);
    }
    
    public int getNotificationQueueSize()
    {
    	if (processingNotifications && notificationQueue != null)
    		return notificationQueue.size();
    	return 0;
    }
    
    public abstract void processRequest();
    
    public abstract void processNotification();
    
    protected void handleRequest() throws EngineException, ThreadDeath
    {
    	//debug(null, "Waiting for next engine request...");
    	
        RequestEvent re = (RequestEvent)(requestQueue.next());
        
        String requestTypeDesc = "" + re.getType();
	    try
		{
			requestTypeDesc = "" + re.getType() + ":" + RequestEvent.typeNames[re.getType()];
			//requestTypeDesc = "" + re.getType() + ":" + requestTypeDesc;
		}
		catch (Exception e){}
		
		String name = "processRequest#" + SCController.padIndex(++requestCount) + "(" + requestTypeDesc + ")";
		
	    try
	    {
	        switch (re.getType())
	        {
	            case RequestEvent.SPAWN_ATTACH:
	            	verbose(name, "Request SpawnAttach - ID[" + re.getID() + "]");
	                ec.spawnAttach(re.getID());
	                break;
	                
	            case RequestEvent.SPAWN_DETACH:
	            	verbose(name, "Request SpawnDetach - ID[" + re.getID() + "]");
	                ec.spawnDetach(re.getID());
	                break;
	                
	            case RequestEvent.AGENT_ATTACH:
	            	verbose(name, "Request AgentAttach - ID[" + re.getID() + "]");
	                ec.agentAttach(re.getID());
	                break;
	                
	            case RequestEvent.AGENT_DETACH:
	            	verbose(name, "Request AgentDetach - ID[" + re.getID() + "]");
	                ec.agentDetach(re.getID());
	                break;
	                
	            case RequestEvent.VARIABLE_ATTACH:
	            	verbose(name, "Request VariableAttach - ID[" + re.getID() + "]");
	                ec.variableAttach(re.getID());
	                break;
	                
	            case RequestEvent.VARIABLE_DETACH:
	            	verbose(name, "Request VariableDetach - ID[" + re.getID() + "]");
	                ec.variableDetach(re.getID());
	                break;
	                
	            case RequestEvent.SEMAPHORE_ATTACH:
	            	verbose(name, "Request SemaphoreAttach - ID[" + re.getID() + "]");
	                ec.semaphoreAttach(re.getID());
	                break;
	                
	            case RequestEvent.SEMAPHORE_DETACH:
	            	verbose(name, "Request SemaphoreDetach - ID[" + re.getID() + "]");
	                ec.semaphoreDetach(re.getID());
	                break;
	            
	            case RequestEvent.VARIABLE_STORE:
	                RequestStoreEvent rse = (RequestStoreEvent)re;
	                verbose(name, "Request VariableStore - ID[" + re.getID() + "], Value[" + rse.getValue() + "]");
	                ec.variableStore(rse.getID(), rse.getValue());
	                break;
	            
	            case RequestEvent.PROGRAM_ABORT:
	            	verbose(name, "Request ProgramAbort");
	                ec.programAbort();
	                break;
	                
	            case RequestEvent.PROGRAM_EXITS:
	
	            	verbose(name, "Request ProgramExit");
	            	
	            	displayTestProgressMessage(name, "Deconfiguring Scapa Engine...");
	
	                ec.programExits();
	                break;
	                
	            case RequestEvent.PROGRAM_FINISH:
	
	            	verbose(name, "Request ProgramFinish");
	            	
	            	EngineProfileTracker ept = null;
	            	
            		getFoundation().hideAbortDialog();
                    
            		//ept = new EngineProfileTracker(test);
                    //ept.setName("EventCoordinator:engineProfileTracker");
                    //ept.start();

	            	ec.programFinish(ept);
	            	break;
	                
	            case RequestEvent.ENGINE_DESTROY:
	            	
	            	verbose(name, "Request EngineDestroy");
	            	
	            	displayTestProgressMessage(name, "Destroying Scapa Engine...");
	            	
	                ec.destroyEngineInstance();
	                
	                doWithTheProfile();
	                
	                processingRequests = false;
	                
	                displayTestProgressMessage(name, "Test Run Complete!", false);
	                
	                break;
	                
	            case RequestEvent.PROGRAM_FAILED:
	            	
	            	verbose(name, "Request ProgramFail");
	                
	            	processingRequests = false;
	            	test.runFailed(name);
	                break;
	                
	            default:
	                warning(name, "*** WARNING - unexpected request found in request queue");
	                break;
	        }
	    }
	    catch(Exception e)
	    {
        	if (getLogger().getLogLevel() < Logger.DEBUG)
        	{
        		getLogger().setLogLevel(Logger.DEBUG);
        		debug(name, "Logging level has been automatically raised to maximum (debug) on failure to handle Request event.");
        	}
    	
	    	processingRequests = false;

	    	if (re.getType() != RequestEvent.PROGRAM_EXITS)
	    	{
            	error(name, "Unexpected Fatal Exception", e);
            	
	        	requestFailureMsg = e.getMessage();
	        	
	        	if (requestFailureMsg == null || requestFailureMsg.equals(""))
	        		requestFailureMsg = "Unexpected " + e.getClass().getSimpleName();
	    	}

	    	if (e instanceof EngineException)
	    		throw (EngineException)e;
	    	else
	    		throw new EngineException("Received unexpected " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")", true);
	    }
    }
    
    protected NotificationEvent handleNotification()
    {
    	String methodDesc = null;
    	
        try
        {
	    	ne = (NotificationEvent)(notificationQueue.next());
	    	
	    	methodDesc = "processNotification#" + SCController.padIndex(++notificationCount) + "(" + ne.getClass().getSimpleName() + ")";
    		
	        if (ne instanceof UserdefinedNotificationEvent)	// User-defined (Most common, and therefore 1st in the switch)
	        {
	            test.setLatestEngineTimestamp(methodDesc, ne.getTimeStamp());	// The maximum (end of test) timestamp is set here
	            
	            ue = (UserdefinedNotificationEvent)ne;
	            
	            Modality m = getModalityUsingObjectID(ue.getIdent());
	            
	            if (m != null)
	            	m.traceReceived(methodDesc, ue.getIdent(), (int)ue.getTimeStamp(), ue.getValues());
	            else
	            {
	            	if ((m = getModalityUsingAgentID(ue.getIdent())) != null)
	            		m.traceReceived(methodDesc, ue.getIdent(), (int)ue.getTimeStamp(), ue.getValues());
	                else
	                {
	                	verbose(methodDesc, "testTraceReceived - TS[" + ue.getTimeStamp() + "], Ident[" + ue.getIdent() + "]");
	                    updateSample(ue.getValues(), (int)ue.getTimeStamp());
	                }
	            }    
	        }
	        else if (ne instanceof MessageNotificationEvent)	// MessageNotificationEvents will always be generated by Agents
	        {
	            me = (MessageNotificationEvent)ne;
	            
	            int ident = me.getIdent();
	            
	            if (ident == EngineConnector.SEGMENT_START_CARRIER_MESSAGE)
	            {
	            	String [] segmentData = deconstructSegmentCarrierString(me.getMessage());
	            	
	            	test.startSegment(methodDesc, segmentData[0], segmentData[1], Integer.valueOf(segmentData[2]), 1, 1, test.stppdbHarness.getRunId(), Integer.valueOf(segmentData[3]), me.getTimeStamp(), Integer.valueOf(segmentData[4]), Integer.valueOf(segmentData[5]));
	            }
	            else if (ident == EngineConnector.SEGMENT_FINISH_CARRIER_MESSAGE)
	            {
	            	String [] segmentData = deconstructSegmentCarrierString(me.getMessage());
	            	
	            	test.finishSegment(methodDesc, segmentData[0], segmentData[1], Integer.valueOf(segmentData[2]), test.stppdbHarness.getRunId(), Integer.valueOf(segmentData[3]), me.getTimeStamp(), Integer.valueOf(segmentData[4]), Integer.valueOf(segmentData[5]));
	            }
	            else
	            {
		            Modality modality = getModalityUsingObjectID(ident);
		            Integer id = null;
		            
		            if (modality != null)
		            	id = new Integer(ident);
		            else
		            	modality = getModalityUsingAgentID(ident);
		            
		            if (modality != null)
		            {
			            AgentMessage receivedMessage = new AgentMessage(modality, id, me.getMessage().trim(), me.getTimeStamp());
			            if (getLogLevel() > Logger.DEBUG)
			            	debug(methodDesc, "agentMessage - Modality[" + modality.getNiceName() + "], TS[" + me.getTimeStamp() + "], Message[" + me.getMessage()+ "]");
			            test.addMessage(methodDesc, receivedMessage);
		            }
		            else
		            	warning(methodDesc, "No Modality found for message ident[" + ident + "]. Message[" + me.getMessage() + "]");
	            }
	        }
	        else if (ne instanceof RootSpawnCreateNotificationEvent)
	        {
	            RootSpawnCreateNotificationEvent e = (RootSpawnCreateNotificationEvent)ne;
	            rootSpawnID = e.getIdent();
	            
	            verbose(methodDesc, "RootSpawn created - ID[" + e.getIdent() + "]");
	        }
	        else if (ne instanceof SpawnCreateNotificationEvent)
	        {
	            SpawnCreateNotificationEvent e = (SpawnCreateNotificationEvent)ne;
	            
	            if (e.getParentIdent() == testAgentID)	// Check if the spawn is a direct descendent of the main/test agent
	            {
	                prepareModality(e.getIdent(), e.getSymbol());	// Its a group spawn (highest level, modality-specific engine object)
	                
	                Modality m = getModality(e.getSymbol());
	                
	                verbose(methodDesc, "ModalitySpawn created - Modality[" + m.getNiceName() + "], Ident[" + e.getIdent() + "]");
	            }
	            else
	            {
	                //  It must be an emitter spawn (child of a group agent, responsible for spawning all the emitter agents for that group (modality)). 
	                //  Therefore its parent agent id will already have been received and stored in the corresponding modality
	                Modality modality = getModalityUsingAgentID(e.getParentIdent());
	                if (modality != null)
	                {
	                    addMapping(e.getIdent(), modality); // Map the spawn's ident to its Modality using mappings hashtable
	                    
	                    verbose(methodDesc, "AgentSpawn created - Modality[" + modality.getNiceName() + "], AgentID[" + e.getIdent() + "]");
	                }
	            }
	        }
	        else if (ne instanceof SpawnDeleteNotificationEvent)
	        {
	            SpawnDeleteNotificationEvent e = (SpawnDeleteNotificationEvent)ne;
	            
	            if (e.getIdent() == rootSpawnID)	// If spawn is the root spawn then perform the engine finish routine
	            	handleRootSpawnDeleted(methodDesc);
	        }
	        else if (ne instanceof AgentStartNotificationEvent)
	        {
	            AgentStartNotificationEvent e = (AgentStartNotificationEvent)ne;
	            
	            if (e.getParentIdent() == rootSpawnID)	// Determine if agent is main/test agent (direct descendent of root spawn)
	            {
	                testAgentID = e.getIdent();	// Its the main agent
	                
	                verbose(methodDesc, "TestAgent started - ID[" + e.getIdent() + "]");
	            }
	            else
	            {
	                Modality modality = getModalityUsingID(e.getParentIdent());	// Determine if its a group agent by seeing if its parent spawn object identifier matches any of the group spawn object identifiers received so far
	
	                if (modality != null)
	                {
	                    modality.setGroupAgentID(e.getIdent());	// Its a group agent, so inform appropriate Modality.
	                    verbose(methodDesc, "ModalityAgent started - Modality[" + modality.getNiceName() + "], AgentID[" + e.getIdent() + "]");
	                }
	                else
	                {
	                    //  It must be an emitter agent (virtual user) so its parent must be an emitter spawn whose identifier will already have been received and placed in the mappings hashtable
	                	modality = getModalityUsingObjectID(e.getParentIdent());
	                    
	                	if (modality != null)
	                    {
	                        addMapping(e.getIdent(), modality);
	
	                        modality.createEmitter(e.getIdent(), modality.agent_number++);	//  An Emitter object is created within the Modality to correspond to the emitter agent in the runtime engine
	                        
	                        debug(methodDesc, "EmitterAgent started - Modality[" + modality.getNiceName() + "], AgentID[" + e.getIdent() + "]");
	                    }
	                }    
	            }    
	        }
	        else if (ne instanceof AgentExitsNotificationEvent)
	        {
	            // Agent exited - do nothing
	        }    
	        else if (ne instanceof VariableCreateNotificationEvent)
	        {
	            VariableCreateNotificationEvent e = (VariableCreateNotificationEvent)ne;
	            
	            if (e.getSymbol().equals(SAMPLE))
	            {
	                sampleVariableID = e.getIdent();	 // Its the Sample variable
	                
	                verbose(methodDesc, "TestControlVariable created - Ident[" + sampleVariableID + "]");
	            }
	            else
	            {
	                /*  It must be a modality specific variable, so its parent must
	                be a group agent. We can find which Modality it belongs to 
	                using this agent id */ 
	            	Modality modality = getModalityUsingAgentID(e.getParentIdent());	//  It must be a modality specific variable, so its parent must be a group agent. We can find which Modality it belongs to using this agent id
	            	
	                if (modality != null)
	                {
	                	int variableId = e.getIdent();
	                	String symbol = e.getSymbol();
	                	
	                	addMapping(variableId, modality);	// Map the variable's ident to its Modality using mappings hashtable
	                    
	                    // Inform variable's Modality of its particular variable id
	                    if (symbol.compareTo(MODE) == 0)
	                    {
	                        modality.setModeVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(CNTL) == 0)
	                    {
	                        modality.setCntlVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(THINK) == 0)
	                    {
	                        modality.setThinkVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(RAMP) == 0)
	                    {
	                        modality.setRampWaitVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(RAMPMULT) == 0)
	                    {
	                        modality.setRampMultVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(AUTORESONATE) == 0)
	                    {
	                        modality.setAutoresonateVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(BANDWIDTH) == 0)
	                    {
	                        modality.setBandwidthVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(WAIT_MULT) == 0)
	                    {
	                        modality.setWaitMultiplierID(variableId);
	                    }
	                    else if (symbol.compareTo(WAIT_MULT) == 0)
	                    {
	                        modality.setWaitMultiplierID(variableId);
	                    }
	                    else if (symbol.compareTo(MAINTAIN) == 0)
	                    {
	                        modality.setMaintainVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(LAST_RESPONSE_TIME) == 0)
	                    {
	                        modality.setLastResponseTimeVariableID(variableId);
	                    }
	                    else if (symbol.compareTo(USERS_RUNNING) == 0)
	                    {
	                        modality.setUsersRunningVariableID(variableId);
	                    }
	                    
	                    modality.addVariableDescription(variableId, symbol);

	                    verbose(methodDesc, "Modality(" + modality.getNiceName() + ")- Runtime-Control-Variable created - Symbol[" + symbol + "], Ident[" + variableId + "]");
	                }
	            }    
	        }
	        else if (ne instanceof VariableUpdateIntNotificationEvent)
	        {
	        	// Variable updated
	        	
	        	VariableUpdateIntNotificationEvent e = (VariableUpdateIntNotificationEvent)ne;
	        	
	        	int variableId = e.getIdent();
	        	int variableValue = e.getValue();
	        	long ts = e.getTimeStamp();
	        	
	        	if (variableId == -1)
	        	{
	        		getTest().setReconnectionBufferFlushed(true);
	        	}
	        	else if (variableId == getSampleVariableID())
	        	{
	        		verbose(methodDesc, "TestControlVariable updated - ID:[" + variableId + "], New Value:[" + variableValue + "], TS:[" + ts + "]" + (variableValue==0 ? " - Test Stop confirmed" : (variableValue==-1 ? " - Test Abort confirmed" : "")));
	        		
	        		if (variableValue == 0)	// Test stop has been confirmed.
	        		{
	        			getTest().requestStop(methodDesc, ts, false);
	        		}
	        		else if (variableValue == -1)	// Test abort has been confirmed.
	        		{
	        			getTest().aborted(methodDesc, ts);
	                    setRunning(false);
	        		}
	        	}
	        	else
	        	{
	                Modality modality = getModalityUsingObjectID(variableId);	// Determine if its a group agent by seeing if its parent spawn object identifier matches any of the group spawn object identifiers received so far
	            	
	                if (modality != null)
	                {
	                	/**
	                	 * This should never happen.
	                	 * 
	                	 * Useful variable update notification events are generally not generated by the engine.
	                	 * 
	                	 * Engine variables; ThinkTime, ScriptWaitMutliplier, AutoRamp, RampWait, Autoresonate and Bandwidth do not really
	                	 * require confirmation/synchronisation and none is issued by the engine. (Well that's maybe not strictly true, the 
	                	 * EngineConnector currently chooses to ignore certain VariableUpdate messages from the engine (those of type 0), which could
	                	 * be used to create some kind of synchronisation, but its probably not necessary and the messages don't seen to have engine timestamps
	                	 * so they're not even useful for keeping track of engine-time.
	                	 * 
	                	 * Engine variables, Drive-Mode and Driving-Control do require confirmation/synchronisation, but do so with UserdefinedNotificationEvents.
	                	 * 
	                	 * There was a general move away from VariableUpdateNotificationEvents and towards UserdefinedNotificationEvents in the last days of engine development.
	                	 * 
	                	 */
	                	
	                	//if (!modality.engineVariableUpdated(methodDesc, variableId, variableValue, ts))
	                    //	warning(methodDesc, "Unrecognised " + e.getClass().getSimpleName() + " ID:[" + variableId + "] (New Value:[" + variableValue + "])");
	                }
	                else
	                	verbose(methodDesc, "TestVariable updated - ID:[" + variableId + "], New Value:[" + variableValue + "]");
	        	}
	        }
	        else if (ne instanceof VariableDeleteNotificationEvent)
	        {
	            VariableDeleteNotificationEvent e = (VariableDeleteNotificationEvent)ne;
	            removeMapping(e.getIdent());	// Demap variable from its Modality
	        }
	        else if (ne instanceof SemaphoreCreateNotificationEvent)
	        {
	            // Semaphore created - do nothing
	        }
	        else if (ne instanceof SemaphoreUpdateNotificationEvent)
	        {
	            // Semaphore updated - do nothing
	        }
	        else if (ne instanceof SemaphoreDeleteNotificationEvent)
	        {
	            // Semaphore deleted - do nothing
	        }
	        else if (ne instanceof FailureEvent)	// Fatal Engine Failure
	        {
	    	    handleFailure(methodDesc);
	        }    
	        else if (ne instanceof ProgramExitsEvent)
	        {
	        	handleProgramExit(methodDesc, ((ProgramExitsEvent)ne).getSuccess());
	        }
	        else if (ne instanceof ProgramAbortEvent)
	        {
	        	handleProgramAbort(methodDesc, ((ProgramAbortEvent)ne).getSuccess());
	        }
	        else if (ne instanceof ProgramFinishEvent)
	        {
	        	handleProgramFinish(methodDesc);
	        }
	        else
	        	warning(methodDesc, "Unrecognised notification type found in notification queue. It will be ignored.");
        }
        catch (Throwable t)
        {
        	if (getLogger().getLogLevel() < Logger.DEBUG)
        	{
        		getLogger().setLogLevel(Logger.DEBUG);
        		debug(methodDesc, "Logging level has been automatically raised to maximum (debug) on failure to handle Notification event.");
        	}
	
        	processingNotifications = false;
        	
        	notificationFailureMsg = t.getMessage();
        	
        	if (notificationFailureMsg == null || notificationFailureMsg.equals(""))
        		notificationFailureMsg = "Unexpected " + t.getClass().getSimpleName();
        	
        	handleSelfFailure(methodDesc, notificationFailureMsg);
        }
        
        return ne;
    }
    
    protected void handleRootSpawnDeleted(String methodDesc)
    {
       	requestQueue.queue(new RequestEvent(this, RequestEvent.PROGRAM_EXITS, -1));
       	
       	verbose(methodDesc, "RootSpawn deleted - ProgramExit requested");
    }
    
    protected void handleProgramExit(String methodDesc, boolean success)
    {
        if (success)
        	requestQueue.queue(new RequestEvent(this, RequestEvent.PROGRAM_FINISH, -1));
    	
        verbose(methodDesc, "ProgramExit confirmed" + (success ? " - ProgramFinish requested":" (with failure)"));
    }
    
    protected void handleProgramAbort(String methodDesc, boolean success)
    {
        if (success)
        	requestQueue.queue(new RequestEvent(this, RequestEvent.PROGRAM_FINISH, -1));
    	
        verbose(methodDesc, "ProgramAbort confirmed" + (success ? " - ProgramFinish requested":" (with failure)"));
    }
    
    protected void handleProgramFinish(String methodDesc)
    {
    	getFoundation().hideAbortDialog();	// If the Abort Dialog is open then close it. Done here because it maximises the time the dialog is open for. The timing of events means that this gives a more continuous progress feel
    	
    	processingNotifications = false;
    	
    	requestQueue.queue(new RequestEvent(this, RequestEvent.ENGINE_DESTROY, -1));
        
        verbose(methodDesc, "ProgramFinish confirmed - EngineDestroy requested");
    }
 
    public static String constructSegmentCarrierString(String description, String type, int priority, int componentId, int runCount, int failCount)
    {
    	return "SEGMENT_DESCRIPTION[" + description + "]_TYPE[" + type + "]_PRIORITY[" + priority + "]_COMPONENT[" + componentId + "]_RUNCOUNT[" + runCount + "]_FAILCOUNT[" + failCount + "]";
    }

    public static String [] deconstructSegmentCarrierString(String str)
    {
    	str = str.trim();
    	
    	String [] deconstructed = new String[]{str, null, "0", "0", null, null};
    	
    	String regex = "^SEGMENT_DESCRIPTION\\[(.*)\\]_TYPE\\[(.*)\\]_PRIORITY\\[(.*)\\]_COMPONENT\\[(.*)\\]_RUNCOUNT\\[(.*)\\]_FAILCOUNT\\[(.*)\\]$";
		
		Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL).matcher(str.trim());
		
		if (matcher.find())
		{
			//System.out.println("Group #" + 0 + " [" + matcher.group(0) + "]");
			//for (int i=1; i<=matcher.groupCount(); i++)
			//	System.out.println("Group #" + i + " [" + matcher.group(i) + "]");
			
			if (matcher.groupCount() == 6)
				for (int i=0; i<matcher.groupCount(); i++)
					deconstructed[i] = matcher.group(i+1);
		}
    	
    	return deconstructed;
    }
    
    /**
     * Prepare a modality to run (initialise all its runtime state)
     * @param id the group spawn engine object identifier for the Modality
     * @param name the name of the Modality in question
     */
    protected synchronized void prepareModality(int id, String name)
    {
        getModality(name).prepareToRun(this, id);
    }
    
    protected void handleFailure(String contextDesc)
    {
        processingNotifications = false;
            
        error(contextDesc, "Fatal Engine Failure - Queuing Request: " + RequestEvent.typeNames[RequestEvent.PROGRAM_FAILED]);
        
        requestQueue.queue(new RequestEvent(this, RequestEvent.PROGRAM_FAILED, -1));
        
       	getFoundation().setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
    }
    
    protected void handleSelfFailure(String methodDesc, String reason)
    {
    	getTest().badTest(methodDesc, notificationFailureMsg);
    }
    
    /**
     * Inner class to implement NotificationListener. Listens for notification
     * events from the EngineConnector
     */
   	class MyEngineListener implements NotificationListener
	{
	    public void notificationReceived(NotificationEvent ne)
	    {
	        notificationQueue.queue(ne);
	    }
    }
   	
   	public NotificationListener createNotificationListener()
   	{
   		return new MyEngineListener();
   	}

    public int getRootSpawnID()
    {
    	return rootSpawnID;
    }
    
    public void setRootSpawnID(int id)
    {
    	rootSpawnID = id;
    }
    
    public int getTestAgentID()
    {
    	return testAgentID;
    }
    
    public void setTestAgentID(int id)
    {
    	testAgentID = id;
    }
    
    public int getSampleVariableID()
    {
    	return sampleVariableID;
    }
    
    public void setSampleVariableID(int id)
    {
    	sampleVariableID = id;
    }
    
    /**
     * Activate/deactivate tracing in the runtime engine
     * @param value 1 to activate tracing, -1 to deactivate it
     */
    public void trace(String methodDesc, int value)
    {
        store(methodDesc, sampleVariableID, value);
    }
    
    /**
     * Abort the test (stop it cleanly)
     */
    public void cleanAbort() 
    {
        try
        {
            requestQueue.queue(new RequestEvent(this, RequestEvent.PROGRAM_ABORT, -1)); // Queue the request to the engine to abort
        }
        catch (NullPointerException e){}
    }
    
    /**
     * Abort the test (stop it dirtily)
     */
    @SuppressWarnings("deprecation")
	public void abort()
    {
    	abortThreads();

    	try{ec.abort();}catch(Throwable t){}
    	
    	setRunning(false);
    	
    	for (int i=0; i<10 && requestThread.isAlive() || notificationThread.isAlive(); i++)
    		try{Thread.sleep(200);}catch(Throwable t){};
    	
    	if (notificationThread.isAlive())
    		try{notificationThread.stop();}catch(Throwable t){}
    	
    	if (requestThread.isAlive())
    	{
    		try{requestThread.stop();}catch(Throwable t){}
    	
    		finished();
    	}
    }
    
    public void abortThreads()
    {
    	processingNotifications = false;	
    	processingRequests = false;	
    }
    
    /**
     * Notify the <code>Project</code> that a request to activate/deactivate
     * tracing in the runtime engine has been confirmed
     * @param values the array of values contained in the notification event from
     * the runtime engine
     * @param timeStamp the timestamp of the notification event from the runtime
     * engine
     */
    protected void updateSample(Object [] values, int timeStamp)
    {
        try {
            if (((String)values[0]).equals("<"))
            {
                /*  Tracing activation confirmed. The numeric value of the 2nd
                    member of the values array describes the number of times
                    tracing has been activated during this run */
                test.tracingUpdated(true, ((Integer)values[1]).intValue(), timeStamp);
            }    
            else 
            {
                // Tracing deactivation confirmed
                test.tracingUpdated(false, 0, timeStamp);
            }    
        } catch (NullPointerException e) {}
    }
    
    public void modalityInitialisationStarted(String methodDesc, int timeStamp) throws SCException
    {
    	if (!initialisationStarted)
    	{
    		initialisationStarted = true;
			test.initialisationStarted(methodDesc, timeStamp);
    	}
    }    

    public void modalityFinalisationStarted(String methodDesc, int timeStamp) throws SCException
    {
    	if (!finalisationStarted)
    	{
    		finalisationStarted = true;
			test.finalisationStarted(methodDesc, timeStamp);
    	}
    }    

    /**
     * Inform this EventCoordinator that a given Modality has completed
     * runtime initialisation.
     * @param modality the Modality that has completed initialisation
     * @param timeStamp at which the modality completed initialisation
     */
    public void modalityInitialised(String methodDesc, Modality modality, int timeStamp) throws SCException
    {
        initCount++;
        
        if (initCount == test.getModalities().size())
            test.initialisationCompleted(methodDesc, timeStamp);
    }    
    
    public void modalityFinalisationFinished(String methodDesc, int timeStamp) throws SCException
    {
        finiCount++;
        
        if (finiCount == test.getModalities().size())
            test.finalisationFinished(methodDesc, timeStamp);
    }    

    /**
     * Inform this EventCoordinator that a given Modality is ready for
     * finalisation (has no more active tasks).
     * @param modality the Modality that is ready for finalisation
     */
    public void modalityQuiet(String methodDesc, Modality modality, int timeStamp) throws SCException
    {
        quietCount++;
        
        if (quietCount == test.getModalities().size())
            test.prepareForFinalisation(methodDesc, timeStamp);
    }    
    
    /**
     * @return true if this test is currently running (in the broadest possible sense)
     */
    public boolean isRunning()
    {
        return running;
    }    
    
    /**
     * Mark this EventCoordinator as being in a running/non-running state
     * @param b true to mark it as running, false to mark it as non-running
     */
    public void setRunning(boolean b)
    {
        running = b;
    }    
    
    public boolean isInitialisationStarted()
    {
    	return initialisationStarted;
    }
    
    public void waitForInitialisationStart(long timeout) throws SCException
    {
    	long start = System.currentTimeMillis();
    	
    	while (isRunning() && !isInitialisationStarted() && System.currentTimeMillis() - start < timeout)
    		try{Thread.sleep(321);}catch(InterruptedException e){break;}
        
    	if (!isInitialisationStarted())
    	{
    		if (isRunning() && processingNotifications && processingRequests)
    			throw new SCException(SCProtocol.TIMEOUT_ERR, "Failed to detect test-initialisation start - timed-out after " + (System.currentTimeMillis() - start) + "ms");
    		else if (notificationFailureMsg != null)
    			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to start test-initialisation - " + notificationFailureMsg);
    		else if (requestFailureMsg != null)
    			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to start test-initialisation - " + requestFailureMsg);
    		else
    			throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected failure waiting for test-initialisation start");
    	}
    }
    
    /**
     * Stores a new value to a variable, identified by its ID, within the runtime
     * engine
     * @param id the runtime engine variable identifier
     * @param value the new value for the variable
     */
    public void store(String methodDesc, int id, int value)
    {
    	debug(methodDesc, getClass().getSimpleName() + ".store(ID=" + id + ", Value=" + value + ")");
        
    	requestQueue.queue(new RequestStoreEvent(this, id, value));
    }
    
    /**
     * Stop the test cleanly
     */
    public void stop(String methodDesc)
    {
        store(methodDesc, sampleVariableID, 0);
    }
    
    public synchronized void synchronisedControl(String methodDesc, int id, int value, Modality modality)
    {
    	methodDesc += "::" + getClass().getSimpleName() + "." + (modality==null?"un":"") + "synchronisedControl(ID=" + id + ", Value=" + value + ")";
    	
    	store(methodDesc, id, value);
    	
    	if (modality != null)
    	{
    		if (id == modality.getModeVariableID() && value == 0) // Test stop requested, so we synch on the modality's cntl variable being set to undefined
    			modality.awaitEngineVariableUpdate(methodDesc, modality.getCntlVariableID(), Integer.MIN_VALUE);
    		else
    			modality.awaitEngineVariableUpdate(methodDesc, id, value);
    	}
    }
    
    /**
     * @return a Vector of all the Modalitys contained by the Project
     * to which this EventCoordinator belongs
     */
    public ArrayList<Modality> getModalities()
    {
        return test.getModalities();
    }
    
    /**
     * @param i the index into the Vector of Modalities contained by the
     * Test to which this EventCoordinator belongs
     * @return the Modality specified by the index
     */
    public Modality getModality(int i)
    {
        return test.getModality(i);
    }
    
    /**
     * @param name the name of a Modality contained by the Project to
     * which this EventCoordinator belongs
     * @return the Modality specified by the name
     */
    public Modality getModality(String name)
    {
        return test.getModalityBySymbolOnly(name);
    }
    
    /**
     * Get a Modality from the vector of modalities (held by the Project)
     * using its runtime group spawn engine object identifier, all of
     * which should have already been received from the engine and assigned
     * to the corresponding modalities.
     * @param the runtime group spawn engine object identifier
     */
    protected Modality getModalityUsingID(int id)
    {
        for (int i=0; i<getModalities().size(); i++)
            if (getModality(i).getIdent() == id)
                return getModality(i);

        return null;
    }
    
    /**
     * Get a Modality from the vector of modalities (held by the Project)
     * using its runtime group agent engine object identifier, all of
     * which should have already been received from the engine and assigned
     * to the corresponding modalities.
     * @param the runtime group agent engine object identifier
     */
    public Modality getModalityUsingAgentID(int id)
    {
        for (int i=0; i<getModalities().size(); i++)
            if (getModality(i).getGroupAgentID() == id)
                return getModality(i);
   
        return null;
    }
    
    /**
     * Get a Modality using from the mappings hashtable using an engine object
     * identifier as the key
     * @param id the engine object identifier
     * @return the Modality to which the runtime engine object is mapped
     */
    protected Modality getModalityUsingObjectID(int id)
    {
        return mappings.get(new Integer(id));
    }
    
    
    /**
     * Map an engine object to its Modality in the mappings hashtable using the
     * engine object identifier as key
     * @param id engine object identifier
     * @param modality the modality
     */
    public synchronized void addMapping(int id, Modality modality)
    {
    	if (mappings == null)
    		mappings = new Hashtable<Integer, Modality>();
    	
        mappings.put(new Integer(id), modality);
    }
    
    /**
     * Remove a runtime-engine-object-identifier to Modality mapping from the 
     * mappings hashtable.
     * @param id the runtime engine object identifier which identifies the
     * mapping to be removed
     */
    protected synchronized void removeMapping(int id)
    {
        mappings.remove(new Integer(id));
    }
    
    public void saveMappings(Document doc, Element parent)
    {
    	Enumeration<Integer> e = mappings.keys();
    	
    	while(e.hasMoreElements())
		{
    		Element m = doc.createElement("mapping");
    		
    		Integer i = (Integer)e.nextElement();
    		
    		m.setAttribute("id", String.valueOf(i.intValue()));
    		m.setAttribute("modality", mappings.get(i).getName());
    		
    		parent.appendChild(m);
		}
    }
    
    /**
     * Gets the .csv and .htm format profile summaries from the <code>Program</code>
     * and writes them to file.
     */
    protected void doWithTheProfile() throws EngineException
    {
    }
    
    public void disconnect()
    {
    	// Do nothing
    }
    
    /**
     * Gets an error message from a .err file
     * @param errFile the path to the .err file relative to the Scapa 
     * installation directory
     * @param code the hexadecimal string identifier of the error message within the
     * .err file
     * @return the error message
     */
    protected String getErrorFromFile(String errFile, String code)
    {
        // Form the absolute path to the .err file
        String path = Utilities.stdPath(errFile);

        try
        {
            // Wrap a tokenizer around the .err file
            FileReader fileReader = new FileReader(path);
            StreamTokenizer tokens = new StreamTokenizer(fileReader);
            tokens.resetSyntax();
            tokens.wordChars('!', '~');
            tokens.whitespaceChars(32, 32); 
            tokens.quoteChar('"');
            tokens.eolIsSignificant(false);
            
            // Read the .err file token by token
            int token = tokens.nextToken();
            while (token != StreamTokenizer.TT_EOF)
            {
                /*
                // Print out the tokens to the black screen
                switch (token)
                {
                    case StreamTokenizer.TT_WORD:
                        System.out.println(String.valueOf(tokens.lineno()) + " TT_WORD " + tokens.sval);
                        break;
                    case StreamTokenizer.TT_NUMBER:
                        System.out.println(String.valueOf(tokens.lineno()) + " TT_NUMBER " + tokens.nval);
                        break;
                    case StreamTokenizer.TT_EOL:
                        System.out.println(String.valueOf(tokens.lineno()) + " TT_EOL");
                        break;
                    case StreamTokenizer.TT_EOF:
                        System.out.println(String.valueOf(tokens.lineno()) + " TT_EOF");
                        break;
                    case '"':
                        System.out.println(String.valueOf(tokens.lineno()) + " QUOTED " + tokens.sval);
                        break;
                    case '\'':
                        System.out.println(String.valueOf(tokens.lineno()) + " QUOTED " + tokens.sval);
                        break;
                    default:
                        System.out.println(String.valueOf(tokens.lineno()) + " UNKNOWN");
                        break;
                }
                */
                
                if (token == StreamTokenizer.TT_WORD)
                {
                    String value = String.valueOf(tokens.sval);
                    
                    if (code.compareTo(value.substring(2)) == 0)
                    {
                        /*  The current token matches the hexadecimal identifier of the
                            message we're looking for, therefore the next token should be
                            the quoted message (tokenizer is set up to interpret quote
                            enclosed data as a single token) */
                        
                        token = tokens.nextToken();

                        if (token == '"' || token == '\'')
                        {
                            // The token is quote enclosed
                            
                            return tokens.sval;
                        }
                        return null;
                    }
                }
                token = tokens.nextToken();
            }
        }
        catch (Exception e){}

        return null;
    }
    
    protected void displayTestProgressMessage(String methodDesc, String msg) throws SCException
    {
    	displayTestProgressMessage(methodDesc, msg, true);
    }

    protected void displayTestProgressMessage(String methodDesc, String msg, boolean showOnStatusBar) throws SCException
    {
        if (showOnStatusBar)
        	getFoundation().lockStatusMessage(msg);
   	    test.addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(), msg));
    }
    
    public Logger getLogger()
    {
    	return test.getLogger();
    }
    
	public void log(String methodDescription, String msg) 
	{
		try
		{
			getLogger().log(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().log(methodDescription, msg);
		}
	}

	public void error(String methodDescription, String msg)
	{
		try
		{
			getLogger().error(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().error(methodDescription, msg);
		}
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
		try
		{
			getLogger().error(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().error(methodDescription, msg, t);
		}
			
	}

	public void warning(String methodDescription, String msg) 
	{
		try
		{
			getLogger().warning(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().warning(methodDescription, msg);
		}
	}
	
	public void warning(String methodDescription, String msg, Throwable t) 
	{
		try
		{
			getLogger().warning(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().warning(methodDescription, msg, t);
		}
		
	}

	public void verbose(String methodDescription, String msg)
	{
		try
		{
			getLogger().verbose(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().verbose(methodDescription, msg);
		}
	}

	public void verbose(String methodDescription, String msg, Throwable t)
	{
		try
		{
			getLogger().verbose(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().verbose(methodDescription, msg, t);
		}
	}

	public void debug(String methodDescription, String msg)
	{
		try
		{
			getLogger().debug(methodDescription, msg);
		}
		catch (Throwable t)
		{
			new BaseFormattedLogger().debug(methodDescription, msg);
		}
	}

	public void debug(String methodDescription, String msg, Throwable t)
	{
		try
		{
			getLogger().debug(methodDescription, msg, t);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().debug(methodDescription, msg, t);
		}
	}

	public void setLogLevel(int logLevel) 
	{
		try
		{
			getLogger().setLogLevel(logLevel);
		}
		catch (Throwable tt){}
	}

	public int getLogLevel() 
	{
		try
		{
			return getLogger().getLogLevel();
		}
		catch (Throwable tt)
		{
			return new BaseFormattedLogger().getLogLevel();
		}
	}
	
	public void tlog(String methodDescription, String msg, int type)
	{
		try
		{
			getLogger().tlog(methodDescription, msg, type);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().tlog(methodDescription, msg, type);
		}
	}
	
	public void flog(String methodDescription, String msg)
	{
		try
		{
			getLogger().flog(methodDescription, msg);
		}
		catch (Throwable tt)
		{
			new BaseFormattedLogger().flog(methodDescription, msg);
		}
	}

	/**
     * Interprets an engine FailureEvent received from the EngineConnector
     * and displays it to the user. A FailureEvent contains a textual 
     * 'detail' message and a code which must be broken up to reveal
     * from which component of the runtime engine the failure originated (and
     * therefore the location of the .err file) and the identifier of the
     * actual error message within the .err file
     * @param e the FailureEvent received from the EngineConnector at runtime
     */
    protected String[] getFailureMessage(FailureEvent e)
    {
        // Construct default error message
        String message = "An un-classified engine or program failure has occured !";
        
        // Construct detail error message
        String detail = e.getReasonDescription();
        if (detail == null)
            detail = "";
        
        // Get reason code
        int code = e.getReasonCode();
        
        if (code != -1)	// Further error detail is available
        {
            try
            {
                // Convert the integer code value to a hexadecimal string
                String hex = (Integer.toHexString(code)).toUpperCase();
            
                /* The first two characters identifies the engine component (and 
                   therefore the location of a .err file */
                String componentID_Hex = hex.substring(0,2);
                
                // The remainder identifies the message within the .err file
                String messageHex = hex.substring(2);
                
                boolean supportConnectorMessages = false;
                
                if (supportConnectorMessages && componentID_Hex.compareTo("FF") != 0)
                {
                	/*
                    //  The error originated in an engine component, i.e. an application component (e.g. Essbase) or the standard component
                    
                    // Convert the first two characters of the hexadecimal string to a binary string
                    String componentID_Bin = Integer.toBinaryString(Integer.parseInt(componentID_Hex, 16));
                    
                    // The first binary character is the sign bit
                    String signBit = componentID_Bin.substring(0,1);

                    //  The remainder of the binary characters form a component identifier within the runtime engine
                    componentID_Bin = componentID_Bin.substring(1);
                    
                    if (signBit.compareTo("1") == 0)
                    {
                        // Convert the component identifier back to an int
                        int componentID = Integer.parseInt(componentID_Bin, 2);
                        
                        //  Use the componentID to get the component name from the runtime engine
                        String componentName = getEngineConnector().getComponent(componentID);
                        
                        if (componentName.compareTo("") != 0)
                        {
                            // Overwrite the default message
                            message = "An error has occured in component " + componentName;
                            
                            // Determine the .err file location from the component name
                            String errFileLocation = "etc\\standard.err";
                            if (!(componentName.equals("standard")))
                            {
                                errFileLocation = "applications\\" + componentName + "\\application.err";
                            }
                            
                            // Get the text of the error message from the .err file
                            String errorText = getErrorFromFile(errFileLocation, messageHex);
                        
                            if (errorText != null)
                            {
                                // Append to the 'detail' message
                                detail += errorText;
                            }
                        }    
                    }
                    */
                }
                else
                {
                    // The error originated in the engine itself
                    
                    // Overwrite the default message
                    message = "An error has occured in the engine !";

                    // Get the text of the error message from the .err file
                    String errorText = getErrorFromFile("etc\\engine.err", messageHex);
                    
                    if (errorText != null)
                    {
                        // Append to the 'detail' message
                        detail += errorText;
                    }    
                }    
            }    
            catch (StringIndexOutOfBoundsException s){}
        }
        
        return new String[]{message, detail};
    }
}
