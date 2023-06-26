package com.scapatech.controller.testcontroller;

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.SnapshotSTPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbTestHarness;
import com.scapatech.controller.testruntimemodel.EventCoordinator;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.TestHarnessFull;
import com.scapatech.controller.testruntimemodel.events.EventQueue;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.FailureEvent;
import com.scapatech.engine.connector.ProgramAbortEvent;
import com.scapatech.engine.connector.ProgramExitsEvent;
import com.scapatech.engine.connector.ProgramFinishEvent;
import com.scapatech.engine.utils.Bytevec;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class STCEventCoordinator extends EventCoordinator
{
	public static Object engineCreationSerialiser = new Object();
	
	STCTestController stcTestController;
	SCController scController;

	int clientConnectionCount;
	ArrayList<STCConnection> clientConnections = new ArrayList<STCConnection>();
	
	public STCEventCoordinator(STCTestController testController, Socket clientSocket, SCController controller) throws ScapaJapiException
	{
		this(testController, clientSocket, controller.createTestControllerToken());
		this.scController = controller;
	}
	
    public STCEventCoordinator(STCTestController controller, Socket clientSocket, String id)
    {
    	this.stcTestController = controller;
    	
		test = new STCTest(new TestHarnessFull(getLogger()), id);
		test.setEventCoordinator(this);
    	
		try
		{
			addClientConnection(clientSocket);
		}
    	catch (Throwable t)
		{
    		error(getClass().getSimpleName() + "::Constructor", "Unexpected Fatal Exception", t);
		}
    }
    
    public synchronized void addClientConnection(Socket socket) throws IOException
    {
    	STCConnection stcConn = new STCConnection(stcTestController, socket);
    	clientConnections.add(stcConn);
    	Thread t = new Thread(threadGroup, stcConn);
    	t.setName(STCConnection.class.getSimpleName() + "#" + clientConnectionCount++);
    	t.start();
    }
    
    public synchronized void removeClientConnection(STCConnection stcConn)
    {
    	clientConnections.remove(stcConn);
    }
    
    public synchronized void killAllClientConnections()
    {
    	long delay = 10000;	// Wait up to 10 secs before killing all remaining client connections
    	long elapsed = 0;
    	long sleep = 333;
    	
    	while (clientConnections.size() > 0 && elapsed < delay)
    	{
    		try
    		{
    			Thread.sleep(sleep);
    			elapsed += sleep;
    		}
    		catch (InterruptedException e)
    		{
    			break;
    		}
    	}
    		
    	synchronized (this)
    	{
			for (int i=0; i<clientConnections.size(); i++)
				clientConnections.get(i).closeSocket();
	
			clientConnections.clear();
    	}
    }
    
    void canCreateTest() throws SCException
    {
   		if (test != null && ec != null && test.isRunning())
   			throw new SCException(SCProtocol.USEAGE_ERR, "Test is already running!");
    }
    
    void isTestCreated() throws SCException
    {
    	if (test == null)
    		throw new SCException(SCProtocol.USEAGE_ERR, "Test is not created!");
    }
    
    void canStartTest() throws SCException
    {
    	isTestCreated();

		if (test.isRunning())
			throw new SCException(SCProtocol.USEAGE_ERR, "Test is already running!");
		else if (test.getModalities().size() == 0)
   			throw new SCException(SCProtocol.USEAGE_ERR, "Test is not fully configured - It has no modalities specified!");
    }

    void isTestRunning() throws SCException
    {
    	isTestCreated();
		if (!test.isRunning())
			throw new SCException(SCProtocol.USEAGE_ERR, "Test is not running!");
    }

    void canUpdateTest() throws SCException
    {
		isTestRunning();
		if (test.isFinalised())
			throw new SCException(SCProtocol.USEAGE_ERR, "Test is finalised.");
		else if (test.isFinalising())
			throw new SCException(SCProtocol.USEAGE_ERR, "Test is currently finalising.");
		else if (!test.isInExecuteStage())
		{
			if (isInitialisationStarted())
				throw new SCException(SCProtocol.USEAGE_ERR, "Test is " + (test.initialised ? "currently finalising" : "still initialising") + ".");
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Test is not running - initialisation has not started.");
		}
    }
    
    void isStppdbAvailable() throws SCException
    {
    	boolean stppdbAvailable = false;
    	
    	isTestCreated();

    	StppdbTestHarness stppdbHarness = test.stppdbHarness;
		
		if (stppdbHarness != null) 
		{
			if (!(stppdbAvailable = stppdbHarness.getDB() instanceof SnapshotSTPPDB))
			{
				String path = stppdbHarness.getDBPath();
				
				if (path != null && path.length() > 0)
					stppdbAvailable = true;
			}
		}
		
    	if (!stppdbAvailable)
    		throw new SCException(SCProtocol.USEAGE_ERR, "Test is configured to not create a results database!");
    }
    
    private File createFile(String methodDesc, byte[] content, String desc, String base, String ext, boolean preserveBase) throws IOException
    {
    	String name;
    	
    	if (preserveBase)	// specialBase means the file base name must be preserved, as is, so we have to put it in a uniquely named directory
    	{
       		name = base + "_" + hashCode() + "_" + FileLogger.LOGFILE_NAME_DATE_FORMAT.format(new Date(stcTestController.startTime));

       		if (stcTestController.getLogger() instanceof FileLogger)
    			name = new File(((FileLogger)stcTestController.getLogger()).getFileWithExtension("test")).getParent() + "\\" + name + "\\" + base + "." + ext; 
    		else
    			name = Utilities.getEnvironmentVariable("TMP", ".") + "\\" + name + "\\" + base + "." + ext;
    	}
    	else
    	{
    		name = base + "_" + FileLogger.LOGFILE_NAME_DATE_FORMAT.format(new Date(stcTestController.startTime)) + "." + ext;

    		if (stcTestController.getLogger() instanceof FileLogger)
    			name = new File(((FileLogger)stcTestController.getLogger()).getFileWithExtension("test")).getParent() + "\\" + name; 
    		else
    			name = Utilities.getEnvironmentVariable("TMP", ".") + "\\" + name;
    	}
   		
		File file = new File(name);
		
		if (!file.getParentFile().exists())
			file.getParentFile().mkdirs();
	
	    BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(file));
	    
	    stream.write(content, 0, content.length);
	    stream.flush();
	    stream.close();
	    
	    debug(methodDesc, "Created " + desc + " file:[" + file.getPath() + " (" + file.length() + " bytes)].");
	    
	    return file;
    }
    
    protected boolean configureTest(String methodDesc, String config, String configTypeDesc, String base, String ext, boolean preserveBase, boolean isContent, boolean readOnly) throws SCException
    {
    	boolean result = false;
		File file = null;
		boolean newTest = false;
		
		canCreateTest();

		if (isContent)
		{
			if (getLogLevel() >= Logger.DEBUG || (!ext.equals("task") && !ext.equals("dc")))
			{
		    	try
		    	{
		    		file = createFile(methodDesc, config.getBytes(), configTypeDesc, base, ext.equals("dc") ? "task" : ext, preserveBase);
		    	}
		    	catch (IOException e)
		    	{
		    		throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Failed to create " + configTypeDesc + " file. ", e);
		    	}
			}
		}
		else
		{
			if (!(file = new File(config)).isFile())
				file = new File(stcTestController.getControllerWorkspace() + "\\" + config);
		}

		if (test == null || (!ext.equalsIgnoreCase("task") && !ext.equalsIgnoreCase("db")))
    	{
			try
			{
				test = new STCTest(new TestHarnessFull(getLogger()), file.getPath(), null);
	    		test.setEventCoordinator(STCEventCoordinator.this);
	    		
	    		newTest = true;
			}
	    	catch (ProjectConfigurationException e)
	    	{
	    		throw new SCException(SCProtocol.TESTCONFIG_ERR, "Failed to create " + STCTest.class.getSimpleName() + " object.", e);
	    	}
    	}
    	
    	try
    	{
	    	if (ext.equalsIgnoreCase("ptd"))
	    	{
	    		test.openPTD(methodDesc);
	    	}
	    	else if (ext.equalsIgnoreCase("task") || ext.equalsIgnoreCase("dc"))
	    	{
	    		if (file != null)
	    	    	test.addModality(new STCModality(methodDesc, file.getPath(), (STCTest)test));
	    		else
	    		{
	    			String xml = DocumentHelper.repairDTD(DocumentHelper.getXmlFromContainer(config));
	    			
	    	    	test.addModality(new STCModality(methodDesc, xml, base, (STCTest)test));
	    		}
	    	}
	    	else if (ext.equalsIgnoreCase("db"))
	    	{
	    		getTest().openSTPPDB(methodDesc, file, readOnly);
	    	}
	    	else
	    		test.open(methodDesc);
	    	
	    	
	    	if (file != null)
	    	{
		    	if (newTest)
		    		log(methodDesc, "Created and configured new " + STCTest.class.getSimpleName() + " object from " + configTypeDesc + " file:[" + file.getPath() + "]");
		    	else
		    		log(methodDesc, "Configured existing " + STCTest.class.getSimpleName() + " object from " + configTypeDesc + " file:[" + file.getPath() + "]");
		    
		    	if (isContent && getLogLevel() < Logger.DEBUG)	// Delete the file again, unless log level is DEBUG
		    	{
		    		file.delete();
		    		if (preserveBase)
		    			file.getParentFile().delete();
		    		debug(methodDesc, "Log-Level is less than 4 (DEBUG), so deleted temp " + configTypeDesc + " file:[" + file.getPath() + "]");
		    	}
	    	}
	    	else
	    	{
		    	if (newTest)
		    		log(methodDesc, "Created and configured new " + STCTest.class.getSimpleName() + " object from " + configTypeDesc + " data");
		    	else
		    		log(methodDesc, "Configured existing " + STCTest.class.getSimpleName() + " object from " + configTypeDesc + " data");
	    	}
	    	
	    	result = true;
    	}
    	catch (Exception e)
    	{
    		StringBuffer msg = new StringBuffer("Failed to configure " + STCTest.class.getSimpleName() + " from " + configTypeDesc);
    		
    		if (file != null)
    			msg.append(" - See logged file - '" + file.getPath() + "'");
    			
    		throw new SCException(SCProtocol.TESTCONFIG_ERR,  msg.toString(), e);
    	}
    	
    	return result;
    }
    
    protected void setLassie(String methodDesc, String lassie) throws SCException
    {
    	isTestCreated();
    	
    	if (getLogger().getLogLevel() >= Logger.DEBUG)
    	{
			try
			{
				createFile(methodDesc, lassie.getBytes(), "Lassie", "ScapaEngineAssembler", "sea", false);
			}
			catch (IOException e)
			{
				warning(methodDesc, "Unexpected exception while trying to log ScapaEngineAssmbler content to file", e);
			}
    	}
		    
    	try
    	{
    		if (ec == null)
    			createEngineConnector(methodDesc);
    		
    		ec.setLassieString(lassie);
    		
    		// This is the one place where we 'decide' that this is an old-style, Scapa 3 (legacy) test.
    		// Which means that a local STPPDB is used (rather than a SnapshotSTPPDB) and that the TestController should automatically self-terminate on test run completion.
    		test.localStppdb = true;	
    		test.autoTerminate = true;
    		
    		log(methodDesc, "Test configured from SEA (Scapa Engine Assembler) - Legacy Mode");
    	}
    	catch (EngineException e)
    	{
    		throw new SCException(SCProtocol.TESTCONFIG_ERR, "Failed to program " + ec.getClass().getSimpleName() + " object with Scapa-Engine-Assembler.", e);
    	}
    }
    
    EngineConnector createEngineConnector(String methodDesc) throws EngineException
    {
		test.harness();
		
	    test.prepareForCompilation();
        test.resetTimeStamps();
        
        initCount = 0;
        quietCount = 0;
        
   		requestQueue = new EventQueue();
   		notificationQueue = new EventQueue();

        mappings = new Hashtable<Integer, Modality>();
        
        createRequestProcessor("EngineRequestProcessor");
        createNotificationProcessor("EngineNotificationProcessor");
		
        processingRequests = true;
        processingNotifications = true;
        
        ec = new EngineConnector(this);
        
		String hostname = test.getInstance().getName();
		int portnum = 10000; 
        try{portnum = Integer.valueOf(test.getInstance().getPort());}catch (Exception e){}
        
        ec.setHostName(hostname);
        ec.setListenerPortNumber(portnum);
        
        verbose(methodDesc, ec.getClass().getSimpleName() + " created");
        
        return (EngineConnector)ec;
    }
    
    public void startEdgeFinder()
    {
    	Thread t = new Thread(threadGroup, new EdgeFinder());
    	t.setName(EdgeFinder.class.getSimpleName());
    	t.start();
    }
    
    class EdgeFinder implements Runnable
    {
    	static final int PERIOD = 5000;
    	static final int BUCKETS = 10;
    	
    	static final int INIT_CONCURRENCY = 50;
    	static final int INIT_THINKTIME = 500;
    	static final int MIN_THINKTIME = 500;

    	static final int MIN_QLEN_HEALTH = 70;
    	static final int MIN_CONC_HEALTH = 90;

    	static final int MAX_QUEUELEN_SCORE = 5;
    	static final int SMALL_SLEEP = 200;
    	
    	int maxConcurrency = 0;
    	int drvConcurrency = -1;
    	int drvThinkTime = -1; 
    	
    	public void run()
    	{
    		String methodDesc = "run()";
    		Modality modality = test.getModality(0);
    		int index = 0;
        	int [] qlens = new int[BUCKETS];
        	int [] concurrencyHealths = new int[BUCKETS];
        	int [] changePercents = new int[BUCKETS];
        	
        	float qlenScore = 0;
        	float maxQLenScore = BUCKETS * MAX_QUEUELEN_SCORE;
        	float concScore = 0;
        	int slept = 0;
        	int drivingCntl = 0;
        	int activeTasks = 0;
        	int changePercent = 0;
        	int concDiff = 0;
        	int qlenDiff = 0;
        	int diff = 0;
        	boolean stable = false;
        	float stabilityScore = 0;
        	
    		maxConcurrency = modality.getInitialiseSuccessCount();
			for (int i=0; i<BUCKETS; i++)
			{
				qlens[i] = 0;
				concurrencyHealths[i] = 100;
				changePercents[i] = 1;
			}

			try
    		{
	    		while (!stable && processingNotifications && notificationQueue != null)
	    		{
	    			if (test.isInExecuteStage())
	    			{
		    			qlens[index] = notificationQueue.size();
		    			
		    			drivingCntl = modality.getDrivingCntl();
		    			activeTasks = modality.getActiveTasks();
		    			concurrencyHealths[index] = drivingCntl == 0 ? 100 : ((int)(((float)modality.getActiveTasks()/modality.getDrivingCntl()) * 100)); 
		    			
		    			qlenScore = 0;
		    			concScore = 0;
		    			stabilityScore = 0;
		    			
		    			int orderIndex = index;
		    			int q = 0;
		    			
		    			for (int i=0; i<BUCKETS; i++)
		    			{
		    				if (orderIndex >= BUCKETS)
		    					orderIndex = 0;
		    				
		    				q = qlens[orderIndex];
		    				
		    				qlenScore += q == 0 ? 0 : (q < 100 ? 1 : (q < 500 ? 2 : (q < 2000 ? 3 : (q < 10000 ? 4 : MAX_QUEUELEN_SCORE))));
		    				concScore += concurrencyHealths[orderIndex];
		    				stabilityScore += Math.abs(changePercents[orderIndex]);
		    				
		    				orderIndex++;
		    			}

		    			stable = stabilityScore <= 1;
		    					
		    			if (!stable)
		    			{
			    			qlenScore = maxQLenScore - qlenScore;
			    			qlenScore = 100 * (qlenScore / maxQLenScore);
			    			concScore = concScore/BUCKETS;
			    			
			    			changePercent = 0;
			    			
			    			concDiff = (int)concScore - MIN_CONC_HEALTH;
			    			qlenDiff = (int)qlenScore - MIN_QLEN_HEALTH;
			    			
			    			boolean driveByConc = true;
			    			
			    			if (qlenDiff <= 0)
			    			{
			    				diff = qlenDiff;
			    				driveByConc = false;
			    			}
			    			else if (concDiff > 0 && qlenDiff > 0)
			    			{
			    				if (qlenDiff < concDiff)
			    				{
			    					diff = qlenDiff;
			    					driveByConc = false;
			    				}
			    				else
			    					diff = concDiff;
			    			}
			    			else
			    				diff = concDiff;
			    			
		    				if (diff > 1)
		    					changePercent = diff >= 3 ? diff/3 : 1;
		    				else if (diff < 1)
		    					changePercent = diff <= 3 ? diff/3 : -1;
	
		    				changePercents[index] = changePercent;
	
		    				warning(methodDesc, "QLen: " + qlens[index] + ", QHealth: " + (int)qlenScore + "%, Conc: " + activeTasks + "/" + drivingCntl + ", ConcHealth: " + (int)concScore +  "%, Sleep: " + modality.getThinkTime() + "ms - " + (changePercent==0?"No-Change": ((changePercent < 0 ? "Decrease":"Increase") + "-Load: " + Math.abs(changePercent) + "% - DriveBy:" + (driveByConc?"CONC":"QLEN"))) + ", Stability: " + stabilityScore);
		    				
			    			if (changePercent != 0)
			    				changeLoad(methodDesc, changePercent);
			    			
			    			index = index == (BUCKETS - 1) ? 0 : (index+1);
			    			
			    			slept = 0;
			    			while(processingNotifications && slept <  PERIOD)
			    			{
			    				Thread.sleep(SMALL_SLEEP);
			    				slept += SMALL_SLEEP;
			    			}
		    			}
		    			else
		    			{
		    				warning(methodDesc, "Stablity Achieved");
		    				
		    				test.stop(methodDesc, false);
		    			}
	    			}
	    		}
    		}
    		catch (Exception e)
    		{
    			error(methodDesc, "", e);
    		}
    	}
    	
        void changeLoad(String methodDesc, int percent)
        {
        	methodDesc = methodDesc + ".changeLoad(" + percent + "%)";
        	
    		try
    		{
    			Modality modality = test.getModality(0);
    			
	        	if (drvConcurrency == -1)
	        	{
	        		// Initial Load
	        		modality.setDriveMode(methodDesc, Modality.NUMBER_MODE);
	        		modality.setThinkTime(methodDesc, drvThinkTime = INIT_THINKTIME);
	        		modality.setDriveControl(methodDesc, drvConcurrency = INIT_CONCURRENCY);
	        		
	        		int total = 0;
	        		while ((modality.getActiveTasks()) < drvConcurrency && total < 30000)
	        		{
	        			try {Thread.sleep(1000);}catch(Exception e) {}
	        			total += 1000;
	        		}
	        	}
	        	else
	        	{
	        		if (drvThinkTime > MIN_THINKTIME)
	        		{	
	        			int diff = (int)(((float)percent * drvThinkTime)/100);
	        			if (diff == 0)
	        				diff = percent > 0 ? 1 : -1;

	        			int newThinkTime = drvThinkTime - diff;
	        			
	        			if (newThinkTime != drvThinkTime)
	        			{
	        				if (newThinkTime < MIN_THINKTIME)
	        					newThinkTime = MIN_THINKTIME;
	        				
	        				modality.setThinkTime(methodDesc, newThinkTime);
			        		
	        				drvThinkTime = newThinkTime;
	        			}
	        		}
	        		else if (drvConcurrency < maxConcurrency)
	        		{
	        			int diff = (int)(((float)percent * drvConcurrency)/100);
	        			if (diff == 0)
	        				diff = percent > 0 ? 1 : -1;
	        			
	        			int newConcurrency = drvConcurrency + diff;
	        			
	        			if (newConcurrency != drvConcurrency)
	        			{
		        			if (newConcurrency > maxConcurrency)
		        				newConcurrency = maxConcurrency;
		        			else if (newConcurrency < 0)
		        				newConcurrency = 0;
		        			
		        			modality.setDriveControl(methodDesc, newConcurrency);
		        		
	        				drvConcurrency = newConcurrency;
	        			}
	        		}
	        	}
        	}
			catch (SCException e)
			{
				error(methodDesc, "", e);
			}
        }
    }
    
    void processLegacyEngineVariableUpdateRequest(String connectionName, DataInputStream inStream) throws SCException, IOException
    {
		int varID = inStream.readInt();
		int newValue = inStream.readInt();
		
		if (varID == sampleVariableID)
		{
			log(connectionName, "Variable ID:[" + varID + "] (TestControlVariable), Value:[" + newValue + "]" + (newValue == 0 ? " - Test-Stop requested" : ""));
			
			if (newValue == 0)
				test.stop(connectionName, true);
			else
				synchronisedControl(connectionName, varID, newValue, null);
		}
		else
		{
			log(connectionName, "Variable ID:[" + varID + "], Value:[" + newValue + "]");
			
			Modality modality = getModalityUsingObjectID(varID);
			
			if (modality != null)
			{
				if (!modality.legacyControl(connectionName, varID, newValue))
				{
					// This should never happen
					warning(connectionName, "Variable ID:[" + varID + "], Value:[" + newValue + "] - Unrecognised Modality-Level VariableID");
					synchronisedControl(connectionName, varID, newValue, null);
				}
			}
			else
			{
				// This should never happen
				warning(connectionName, "Variable ID:[" + varID + "], Value:[" + newValue + "] - Unrecognised Test-Level VariableID");
				synchronisedControl(connectionName, varID, newValue, null);
			}
		}
    }

    public STCTestController getTestController()
    {
    	return stcTestController;
    }

    public Logger getLogger()
    {
    	return stcTestController;
    }
    
    public EngineConnector getEngineConnector()
    {
    	return (EngineConnector)ec;
    }
    
    public String getControllerWorkspace()
    {
    	return stcTestController.getControllerWorkspace();
    }
    
    public int getControllerPort()
    {
    	return stcTestController.getControllerPort();
    }
    
    public int getTestControllerPort()
    {
    	return stcTestController.getPort();
    }
    
    public boolean allowMultipleClients()
    {
    	return true;
    }
    
    /**
     * Process requests, made either explictly by the user, or implicitly by the automated aspects of the interface.
     */
    public void processRequest()
    {
    	try
    	{
    		handleRequest();
    	}
    	catch (EngineException e)
    	{
    		error(getClass().getSimpleName() + ".processRequest()", "Fatal Engine Failure", e);
    	}
    	catch (ThreadDeath e)
    	{
    		processingRequests = false;
    	}
    }
    
    /**
     * Process notifications received from the EngineConnector
     */
    public void processNotification()
    {
    	ne = handleNotification();
    	
    	if (ne instanceof FailureEvent || ne instanceof ProgramExitsEvent || ne instanceof ProgramAbortEvent || ne instanceof ProgramFinishEvent)
    		stopTestControllerConnectionServer(getClass().getSimpleName() + ".processNotification(" + ne.getClass().getSimpleName() + ")");
    }
    
    public void store(String methodDesc, int id, int value)
    {
    	//if (id == getSampleVariableID())
    	//	if (ignoredIndex(id) < 0)
    	//		getEngineConnector().injectVariableUpdateMessage(this, id, getTest().millisSinceTestStarted(), value);

    	super.store(methodDesc, id, value);
    }
    
    ArrayList<Integer>ignoredForRamping = new ArrayList<Integer>();
    
    public void ignoreForRamping(boolean ignore, int variableID)
    {
    	String methodDesc = getClass().getSimpleName() + "::ignoreForRamping(id:" + variableID + ", ignore:" + ignore + ")";
    	
    	int index = ignoredIndex(variableID);
    	
    	if (index >= 0)
    	{
    		if (!ignore)
    		{
    			ignoredForRamping.remove(index);
    			debug(methodDesc, "Stopped ignoring Variable ID:" + variableID);
    		}
    	}
    	else
    	{
    		if (ignore)
    		{
    			ignoredForRamping.add(new Integer(variableID));
    			debug(methodDesc, "Started ignoring Variable ID:" + variableID);
    		}
    	}
    }
    
    private int ignoredIndex(int variableID)
    {
    	int index = -1;

    	for (int i=0; i<ignoredForRamping.size() && index<0; i++)
    		if (ignoredForRamping.get(i).intValue() == variableID)
    			index = i;
    	
    	return index;
    }
    
    void createTestControllerConnectionServerSocket(String methodDesc) throws IOException
    {
    	stcTestController.createTestControllerConnectionServerSocket(methodDesc);
    }
    
    void startTestControllerConnectionServer(String methodDesc) throws IOException
    {
    	if (stcTestController.startTestControllerConnectionServer(methodDesc))
    		((STCTest)getTest()).markRuntimeStarted(stcTestController.port);
    }

    void stopTestControllerConnectionServer(String methodDesc)
    {
    	((STCTest)getTest()).markRuntimeFinished(methodDesc);
    	
    	stcTestController.stopTestControllerConnectionServer(methodDesc);
    }
    
    public void abort()
    {
		stopTestControllerConnectionServer(getClass().getSimpleName() + ".abort");
		
		super.abort();
    }

    public void cleanAbort() 
    {
    	stopTestControllerConnectionServer(getClass().getSimpleName() + ".cleanAbort");

    	// Inject a variable update message into the engine stream to feed abort timestamp back to results models.
    	//((EngineConnector)ec).injectVariableUpdateMessage(this, getSampleVariableID(), (int)getTest().estimatedEngineTime(), -1);
    	
    	super.cleanAbort();
    }

	public STCTest getTest()
	{
	    return (STCTest)test;
	}
	
    public Bytevec getBytevec()
    {
        return getEngineConnector().getBytevec();
    }
    
    protected void doWithTheProfile() throws EngineException
    {
    	Bytevec profile = getBytevec();
    	if (profile != null)
	    	try
	    	{
	    		profile.tidyUp();	// Delete the temp file underpinning the engine profile bytevec
	    	}
	    	catch (Exception ignore){}
    }
    
    protected synchronized void prepareModality(int id, String name)
    {
    	STCModality m = (STCModality)getModality(name);
    	
    	if (m == null)
    	{
    		m = new STCModality(getTest(), name);
    		
    		try
			{
    			test.addModality(m);
    			m.prepareForCompilation();

    			test.harness(m);
			}
    		catch (Throwable t)
			{
    			t.printStackTrace();
			}
    	}

    	m.prepareToRun(this, id);
    }
    
    protected void finished()
    {
    	stcTestController.finished();
    	
    	killAllClientConnections();
    }
    
    protected synchronized void waitForFinalisation(String methodDesc)
    {
		try 
		{
	    	while (isRunning() && processingNotifications && test.isFinalising() && requestThread != null)
       			wait(500);
		}
		catch(InterruptedException ignore){}
    }

    private synchronized void notifyFinalisationCompleted()
    {
    	notifyAll();
    }
    protected void handleProgramFinish(String methodDesc)
    {
    	super.handleProgramFinish(methodDesc);
    	
    	notifyFinalisationCompleted();
    }
    
    protected void handleFailure(String contextDesc)
    {
        if (test.isFinalising())
        	notifyFinalisationCompleted();
        
        super.handleFailure(contextDesc);
    }
    
    protected void handleSelfFailure(String methodDesc, String reason)
    {
    	if (test.isFinalising())
    		notifyFinalisationCompleted();
    	super.handleSelfFailure(methodDesc, reason);
    }
}
