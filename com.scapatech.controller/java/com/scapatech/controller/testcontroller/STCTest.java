package com.scapatech.controller.testcontroller;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.sql.SQLException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCConnection;
import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.SCResultsDatabases;
import com.scapatech.controller.SCWorkspace;
import com.scapatech.controller.dataservice.stppdb.SnapshotSTPPDB;
import com.scapatech.controller.dataservice.stppdb.TestControllerSTPPDB;
import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.iface.ITestHarness;
import com.scapatech.controller.testruntimemodel.messages.TestProgressMessage;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class STCTest extends ScapaTest
{
	public static final String MAIN_COMPONENT_NAME = "Main";

	String id;
	String stppdbFile;
	
	// These properties allow the test to know about it's identity within the STPP Project
    String projectName = "";
    String projectSnapshotId = "";
    String projectSnapshotName = "";
    
    long preconfiguredRunGuid;
    long parentRunGuid;
    
    ScapaJapiController compileTimeController = null;
    protected boolean compileTimeControllerAutoUnlocked = false;
    
    int localRDBConnectionId = 0;
    SCConnection dummyConnection= null;
	
    public STCTest(ITestHarness harness, String id) 
	{ 
    	super(harness);
    	
    	this.id = id;
	} 
	
    public STCTest(ITestHarness harness, String file, String id) throws ProjectConfigurationException 
    { 
		this(harness, id);
		
        setFile(file); 
    } 

    public Document getDoc() throws IOException, DocumentHelperException
    {
        Document doc = super.getDoc();
    
        Element docElement = doc.getDocumentElement();

        try
		{
        	if (eventCoordinator != null && eventCoordinator instanceof STCEventCoordinator)
        	{
        		//docElement.setAttribute("engineOffset", String.valueOf(getOffset()));

        		docElement.setAttribute("initialised", String.valueOf(initialised));
        		docElement.setAttribute("stopped", String.valueOf(stopRequested));
        		
        		docElement.setAttribute("paused", String.valueOf(paused));
        		
        		docElement.setAttribute("totalInitialisationFailure", String.valueOf(totalInitialisationFailure));
        		docElement.setAttribute("partialInitialisationFailure", String.valueOf(partialInitialisationFailure));
        		
        		docElement.setAttribute("rootSpawnID", String.valueOf(eventCoordinator.getRootSpawnID()));
        		docElement.setAttribute("testAgentID", String.valueOf(eventCoordinator.getTestAgentID()));
        		docElement.setAttribute("sampleVariableID", String.valueOf(eventCoordinator.getSampleVariableID()));
        		
        		Element mappingsElement = doc.createElement("mappings");
        		eventCoordinator.saveMappings(doc, mappingsElement);
        		docElement.appendChild(mappingsElement);
        	}
		}
        catch (Throwable t){}
        
        return doc;
    }

    /**
     * Sets the current macro mode
     * @param mode the new macro mode; <code>NONE</code>, <code>RECORD_MACRO</code>,
     * or <code>PLAY_MACRO</code>
     */
    /*
    public void setMode(int mode)
    {
        String macroName = "";
        
        if (mode == PLAY_MACRO) // new mode = PLAY_MACRO
        {
            if (macros.size() == 0)
            {
                foundation.displayMessage("Cannot Play Macro", "No macros currently exist within this test");
                return;
            }
            else
            	runningMacro = (Macro)macros.elements().nextElement();
        }
        else if (mode == RECORD_MACRO)  // new mode = RECORD_MACRO
        {
            if (modalities.size() == 0)
            {
                foundation.displayMessage("Cannot Record Macro", "This test contains no tasks, therefore macro\nrecording cannot be performed");
                return;
            }
            else
            	runningMacro = new Macro(this, this.getTitle() + "_Macro");
        }    
        
        macroName = runningMacro.getName();
        
        super.setMode(mode, macroName);
    }
    */
    
    /**
     * Add a modality (task) to this Project
     * @param file the full path name of the .task file
     */
    public void addModality(String methodDesc, String file) throws ProjectConfigurationException, ProjectFileParseException
    {
        addModality(new STCModality(methodDesc, file, this));
    }
	
	/**
	 * Add a modality (task) to this Project
	 * @param element a 'modality' DOM element
	 */
	public void addModality(String methodDesc, Element element) throws ProjectFileParseException
	{
        try
        {
            addModality(new STCModality(methodDesc, element, this));
        }
        catch (ProjectConfigurationException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
	}    

	public void addModalityFromState(String methodDesc, Element element) throws ProjectFileParseException
	{
        try
        {
        	STCModality m = new STCModality(this);
        	m.setModalityElementFromState(methodDesc, element);
            addModality(m);
        }
        catch (ProjectConfigurationException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
	}
	
	public void addModality(String methodDesc, String name, int count, int additional, int taskSeqPickerStartIndex, int initConcurrency, int finiConcurrency, String taskXML) throws ProjectFileParseException
	{
        try
        {
        	STCModality m = new STCModality(this);
        	m.setModalityElementFromProps(methodDesc, name, count, additional, taskSeqPickerStartIndex, initConcurrency, finiConcurrency, taskXML);
            addModality(m);
        }
        catch (ProjectConfigurationException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
	}
	
	/**
     * @param i the index of a Modality in the modalities vector
     * @return the Modality at the specified index
     */
    public STCModality getModality(int i)
    {
        return (STCModality)super.getModality(i);
    }
    
    
    public boolean compile(String methodDesc, StringWriter stringWriter, boolean run) throws CompileException
    {
    	super.compile(methodDesc, stringWriter, run);
    	
        if (stringWriter == null)
        {
	        uiHarness.lockStatusMessage("Assembling Program..."); 
	
	        doWithTheProgram(methodDesc);
	        
            seaFile.delete();
        }
        
        return true;
	}
	

    /**
     * This is the entry point from which a Project run may be initiated by an
     * external object.
     * This method also doubles up as the restart (un-pause) entry point, basically
     * because both run and restart are called from the play button on the
     * executePanel
     */
    public void run(String methodDesc)
    { 
    	methodDesc += "::" + getClass().getSimpleName() + ".run";
    	
        if (!hasSufficientHosts(methodDesc))
        	return;

        uiHarness.run();
        
        if (paused)
        {
            try
            {
            	restart();
            }
            catch (SCException e)
            {
            	e.printStackTrace();
            }
        }
        else
        {
            uiHarness.enableAbort(true);
            
            /*
            if (mode == RECORD_MACRO)
            {
                //  When in RECORD_MACRO mode the state of the project (the collective
                //  state of its modalities), at the moment the user presses the play
                //  button, is stored as the initial state of the new macro
                    
                for (int i=0; i<modalities.size(); i++)
                    getModality(i).dumpState(runningMacro);
            } 
            */   

            
            // WARNING - THIS HAS TO HAPPEN HERE - SCAPAFRAME GETS THE STAT MODEL NAME AFTER THIS METHOD
            // IF THIS CHANGES LATER THE STAT MODEL NAMES WILL NOT MATCH IN THE GRAPHER
            markCreationTime(methodDesc);
            
            perfmonHarness.initialise();

            /*  Initiate the run in a new thread. The thread is a class variable 
                so that it can be aborted if the user decides to abort the run
                during the lifetime of the starter thread */
            starterThread = new Thread(threadGroup, new Starter());
            starterThread.setName(getClass().getSimpleName() + "::Starter");
            starterThread.start();
        }
    } 
    
    /**
     * This inner class implements the Runnable interface necessary
     * for a thread other than the main AWT thread to perform initiation
     * of a Project run.
     */
    class Starter implements Runnable
    {
        public void run()
        {
            eventCoordinator.setRunning(true);
            
            uiHarness.setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));

            prepareForCompilation();
            
            try 
            { 
                if (!compile(getClass().getSimpleName(), null, true))
                {
                    eventCoordinator.setRunning(false);
                    prepareForConfiguration();
                }    
            } 
            catch(CompileException e) 
            { 
                uiHarness.displayMessage("Program Compilation Error", e.getMessage()); 
                
                eventCoordinator.setRunning(false);
                prepareForConfiguration();
            }
            
            debug(null, "Completed");
        }
    }    
    
    public void start(String methodDesc) 
    { 
        if (!hasSufficientHosts(methodDesc))
        	return;

        uiHarness.run();
        
        uiHarness.enableAbort(true);
            
        /*if (mode == RECORD_MACRO)
        {
            //  When in RECORD_MACRO mode the state of the project (the collective
            //  state of its modalities), at the moment the user presses the play
            //  button, is stored as the initial state of the new macro 
                
            for (int i=0; i<modalities.size(); i++)
                getModality(i).dumpState(runningMacro);
        } */   

        // WARNING - THIS HAS TO HAPPEN HERE, AT THE LATEST - SCAPAFRAME GETS THE STAT MODEL NAME AFTER THIS METHOD
        // IF THIS CHANGES LATER THE STAT MODEL NAMES WILL NOT MATCH IN THE GRAPHER
        markCreationTime(methodDesc);
        
        perfmonHarness.initialise();
        
        //prepareForInitialisation();
        
        eventCoordinator.setRunning(true);
    } 
    
    public String getId()
    {
    	return id;
    }

    public STCEventCoordinator getEventCoordinator()
    {
    	return (STCEventCoordinator)eventCoordinator;
    }
    
    public void createResultsModels(String methodDesc)
    {
    	createResultsModels(methodDesc, false);
    }
    
    private void createResultsModels(String methodDesc, boolean readOnly)
    {
    	methodDesc += ".createResultsModels";
    	
    	executionHistoryHarness.initialise(getTestRunCreationTime());
    	
    	if (createStppdb())
    	{
    		String rdbConnDesc = "Results-Database-Connection";
    		
    		try
			{
				SCController scController = getEventCoordinator().scController;
				
				String inProcDesc = scController == null ? "" : " (Test-Controller is running 'in-process' with Scapa-Controller)";
				
    			if (localStppdb)
    			{
	    			if (stppdbHarness.getDBPath().length() == 0)
	    			{
	    				stppdbHarness.setDB(new TestControllerSTPPDB(methodDesc, this, readOnly));
	    				log(methodDesc, rdbConnDesc + " - Dedicated, direct to database file" + inProcDesc + ".");
	    			}
	    			else
	    				warning(methodDesc, "Results Database is already set (to '" + stppdbHarness.getDBPath() + "')");
    			}
    			else
    			{
    				if (stppdbHarness.getDB() == null)
    				{
    					boolean inProcDirect = true;
    					
    					if (scController == null || !inProcDirect)
    					{
    						SnapshotSTPPDB snpStppdb = new SnapshotSTPPDB(methodDesc, this, readOnly);
    						stppdbHarness.setDB(snpStppdb);
    						log(methodDesc, rdbConnDesc + " - Via socket to Scapa Controller's shared instance" + inProcDesc + ".");
    					}
    					else
						{
    						localRDBConnectionId = scController.resultsDatabases.connect(methodDesc, dummyConnection = new SCConnection(scController, null), new File(getResultFile()), readOnly);
    						stppdbHarness.setDB(scController.resultsDatabases.getResultsDatabase(localRDBConnectionId));
    						log(methodDesc, rdbConnDesc + " - Direct to Scapa Controller's shared instance" + inProcDesc + ".");
						}
    				}
    				else
    					warning(methodDesc, "Results Database is already set (to '" + stppdbHarness.getDBPath() + "')");
    			}
			}
			catch (Throwable t)
			{
				error(methodDesc, "Failed to create " + rdbConnDesc, t);
			}
    	}
    }
    
    public void openSTPPDB(String methodDesc, File stppdbFile, boolean readOnly) throws SCException, IOException, SQLException, DocumentHelperException, TEMInvalidTestException, ProjectFileParseException
    {
    	title = stppdbFile.getName();
    	if (title.indexOf('.') > 0)
    		title = title.substring(0, title.indexOf('.'));
    	
    	setResultFile(stppdbFile.getPath());
    	
    	harness();
    	
    	createResultsModels(methodDesc, readOnly);
    	
    	if (!readOnly)
    	{
			String testName = getTitle();
			String testDefinition = stppdbHarness.getTestDefinition(methodDesc);
					
			if (testDefinition != null && !testDefinition.equals(""))
			{
				String applicationName = SCWorkspace.getTaskApplicationFromString(methodDesc, getLogger(), testDefinition);
				
				if (applicationName != null)
				{
					if (applicationName.equals("com.scapatech.scapapapi"))
					{
						Scapa5Test s5 = new Scapa5Test(TEMTestComponent.constructFromTask(testDefinition, testName));
						
						if (s5.getResultsFilePath() == null)
						{
							s5.setResultsFilePath(stppdbFile.getPath());
							
							testDefinition = (new DocumentHelper()).convertDocumentToStringNoDTD(s5.getScapaPapiTestComponent().getDomElement().getOwnerDocument());
						}
					}
					
					addModality(methodDesc, MAIN_COMPONENT_NAME, 1, 0, 0, 1, 1, testDefinition);
					
					harness();
					stppdbHarness.harness(getModality(0));
				}
			}
    	}
    }
    
    public void markRuntimeStarted(int port) throws IOException
    {
    	File f = new File(getRuntimeFile());
    	
    	f.deleteOnExit();
    	
    	FileWriter fw = new FileWriter(f);
    	
    	fw.write("" + port);
    	
    	fw.close();
    }
    
    public void markRuntimeFinished(String methodDesc)
    {
    	if (createStppdb())
	    	try
	    	{
	    		stppdbHarness.performUpdate(methodDesc, "UPDATE Runs SET TestControllerPort=0 WHERE RunId=" + stppdbHarness.getRunId());
	    	}
	    	catch (Throwable ignore){}
    	
    	File f = new File(getRuntimeFile());
    	
    	if (f.exists())
    		f.delete();
    }
    
    private String getRuntimeFile()
    {
    	return ((STCEventCoordinator)eventCoordinator).getControllerWorkspace() + "\\" + SCController.RUNNING_TESTS_DIRECTORY + "\\" + getTitle() + "_" + getTestRunCreationTime() + "." + SCController.RUNTIME_FILE_EXTENSION;
    }
    
    public String getResultFile()
    {
    	/*
    	if (useProjectSnapshot())
    		return ((STCEventCoordinator)eventCoordinator).getControllerWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + getProjectName() + "\\" + getProjectSnapshotId() + "." + SCController.SNAPSHOT_FILE_EXTENSION;
    	else if (useProjectTest())
    		return ((STCEventCoordinator)eventCoordinator).getControllerWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + getProjectName() + "\\" + getProjectTestId() + "." + SCController.TEST_STPPDB_FILE_EXTENSION;
    	else*/
    	{
    		if (stppdbFile == null && getTestRunCreationTime() > 0)
    			stppdbFile = ((STCEventCoordinator)eventCoordinator).getControllerWorkspace() + "\\" + SCController.RESULTS_DIRECTORY + "\\" + getTitle() + "_" + getTestRunCreationTime() + "." + SCController.RESULTS_FILE_EXTENSION;

    		return stppdbFile;
    	}
    }
    
    public String getResultsDbId()
    {
    	String rdbid = getResultFile();
    	
    	if (rdbid != null)
    	{
    		rdbid = new File(rdbid).getName();
    		
    		if (rdbid.toLowerCase().endsWith("." + SCController.RESULTSDB_FILE_EXTENSION) && rdbid.length() > 4)
    			rdbid = rdbid.substring(0, rdbid.length() - 4);
    	}
    	
    	return rdbid == null ? "" : rdbid;
    }
    
    public void setResultFile(String file)
    {
    	stppdbFile = file;
    }

	public String getProjectName()
 	{
 		return projectName;
 	}
 	
    public void setProjectSnapshot(String projectName, String snapshotId)
 	{
 		this.projectName = projectName;
 		this.projectSnapshotId = snapshotId;
 	}
    
    public void setProjectInfo(String projectName, String snapshotId, String snapshotName)
 	{
 		this.projectName = projectName;
 		this.projectSnapshotId = snapshotId;
 		this.projectSnapshotName = snapshotName;
 	}

 	public String getProjectSnapshotId()
 	{
 		return projectSnapshotId;
 	}

 	public String getProjectSnapshotName()
 	{
 		return projectSnapshotName;
 	}

 	/*
 	public void setProjectTest(String projectName, String testId)
 	{
 		this.projectName = projectName;
 		this.projectTestId = testId;
 	}

 	public String getProjectTestId()
 	{
 		return projectTestId;
 	}
 	*/

 	public void preconfigureRunGuid(long runGuid) throws SCException
	{
		preconfiguredRunGuid = runGuid;
	}

 	public long getPreConfiguredRunGuid()
 	{
 		return preconfiguredRunGuid;
 	}
 	
 	public long getParentRunGuid()
 	{
 		return parentRunGuid;
 	}

 	public void setParentRunGuid(long runGuid)
 	{
 		parentRunGuid = runGuid;
 	}

 	public int getTestControllerPort()
 	{
 		return getEventCoordinator().getTestControllerPort();
 	}
     
    public boolean createStppdb()
    {
    	return createControllerSTPPDB;
    }
    
    public boolean storeCbeInStppdb()
    {
    	return storeCBELogMessagesInControllerSTPPDB;
    }
    
    public boolean storeTimersInStppdb()
    {
    	return storeTimersInControllerSTPPDB;
    }
    
    public void prepareForInitialisation(String methodDesc) throws SCException
    {
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).prepareForInitialisation();
    }
    
    /**
     * Places the Project in initialisationCompleted mode (aka execution mode).
     * InitialisationCompleted mode covers the period of time between the runtime
     * engine starting and finishing its execution phase.
     * @param timeStamp a timeStamp generated by the runtime engine. The number of milliseconds
     * elapsed since the program began running
     */
    public void initialisationCompleted(String methodDesc, int timeStamp) throws SCException
    {
    	initialised = true;
    	
    	uiHarness.initialisationCompleted(timeStamp);

        // Apply to modalities
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).initialisationCompleted(methodDesc, timeStamp);
        
        //  Determine if a total initialisation failure has occurred, i.e. if all virtual users across all modalities have failed to initialise
        totalInitialisationFailure = true;
        partialInitialisationFailure = false;
        
        for (int i=0; i<getModalities().size(); i++)
        {
        	Modality m = getModality(i);
        	
            if (m.getFinitialiseSuccessCount() > 0)
            	totalInitialisationFailure = false;
            
            if (m.getUseArtificialLimit() && m.getFinitialiseSuccessCount() < m.getArtificialUserLimit())
            	partialInitialisationFailure = true;
        }   
        
        stppdbHarness.initialisationFinished(methodDesc, timeStamp);
        
        uiHarness.unlockStatusMessage();
        
        if (totalInitialisationFailure)
        {
        	String msg = "All virtual users failed to initialise. The test will have to be stopped.";
        	
        	addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(), msg));

        	uiHarness.displayMessage("Total Initialisation Failure", msg);
        	
        	warning(methodDesc, msg);
            
        	unconfirmedStop(methodDesc, timeStamp);
        	
        	//try{Thread.sleep(1234);}catch(Throwable t){}	// If we don't do a little sleep here, sometimes we don't get a response from the stop request ???
        }
        else
        {
            //  Start the threads for each modality which pad out their metric history buffers with 'null' values
            for (int i=0; i<getModalities().size(); i++)
            	getModality(i).startPadder(timeStamp);

            //try{Thread.sleep(1234);}catch(Throwable t){}
            
            //  Start the play macro thread
            //if (mode == PLAY_MACRO)
            //    runningMacro.start();
        
            uiHarness.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
            
            if (false && modalities.size() == 1 && modalities.get(0).getInitialiseSuccessCount() >= 500)
            	getEventCoordinator().startEdgeFinder();
        } 
        
       	uiHarness.showControls(true);
    }    
    
    /**
     * Places the Project in prepareForFinalisation mode.
     * PrepareForFinalisation mode covers the period of time between the runtime engine starting
     * its finalisation sequence and the runtime engine being destructed.
     */
    public void prepareForFinalisation(String methodDesc, int timestamp) throws SCException
    {
    	//super.prepareForFinalisation(methodDesc, timestamp);
    	
        // Apply to the modalities
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).prepareForFinalisation();
        
        stppdbHarness.prepareForFinalisation(methodDesc, timestamp);
        
        //  Stop the thread which periodically triggers updates of the metric value displays
        uiHarness.stopGraphing();
        
        shutdown();
    }
    
    /**
     * Basically a program abort triggered when the runtime engine encounters a fatal error.
     * Stops all TestBench threads and returns to configuration mode.
     */
    public void runFailed(String methodDesc) throws SCException
    {
   		uiHarness.stopGraphing();
        
      	for (int i=0; i<modalities.size(); i++)
      	    getModality(i).stopPadder();
      	    
      	stopStarter();
          	
      	stopConditionLogger();
      	
      	if (stppdbHarness != null)
      		stppdbHarness.runFailed(methodDesc, estimatedEngineTime());
      	//stppdbHarness.close();
      	
      	if (localRDBConnectionId > 0 && getEventCoordinator().scController != null && dummyConnection != null)
      		getEventCoordinator().scController.resultsDatabases.disconnect(methodDesc, dummyConnection, localRDBConnectionId);
      	else if (stppdbHarness != null)
      		stppdbHarness.close();
      		
      	if (telegrafHarness != null)
      		telegrafHarness.close();
      	
        prepareForConfiguration();
    }
    
    /**
     * Performs final Project-level cleanup when a run has completed cleanly
     */
    public void runCompleted(String methodDesc)
    {
    	executionHistoryHarness.runCompleted(System.currentTimeMillis());
    	
    	uiHarness.stopGraphing();
    	
      	if (localRDBConnectionId > 0 && getEventCoordinator().scController != null && dummyConnection != null)
      		try
      		{	
      			getEventCoordinator().scController.resultsDatabases.disconnect(methodDesc, dummyConnection, localRDBConnectionId);
      		}
      		catch (Exception e)
	      	{
      			e.printStackTrace();
	      	}
      	else
      		stppdbHarness.close();

    	telegrafHarness.close();
    	
        prepareForConfiguration();            
    }
    
	public boolean setSubstitutables(boolean run) throws CompileException
	{
		boolean result = false;
		CompileException ce = null;
		
		if (run)
		{
			STCTestController tc = ((STCEventCoordinator)getEventCoordinator()).getTestController();
			
			try
			{
				compileTimeController = tc.getScapi().controllerConnect("localhost", tc.getControllerPort());
				compileTimeController.registerAsTestController(tc.getScapi().shOutIntrnl(SCProtocol.SHINT_TCID, getId()));
			}
			catch (ScapaJapiException e)
			{
				StringBuffer msg = new StringBuffer("TestController registration failed");
				
				if (compileTimeController == null)
					msg.append(" - Failed to connect-back to parent Controller (localhost:" + tc.getControllerPort() + ")");
				else
					msg.append(" - Failed to register as TestController using Token:[" + getId() + "]");
				
				if (!Utilities.isBlank(e.getMessage()))
					msg.append(" - " + e.getMessage());
				
				throw new CompileException(msg.toString());
			}
		}

		try
		{
			result = super.setSubstitutables(run);
		}
		catch (CompileException e)
		{
			ce = e;
		}
		
		if (run && compileTimeController != null)
		{
			if (compileTimeControllerAutoUnlocked)
				try{compileTimeController.autoLock(); compileTimeControllerAutoUnlocked = false;}catch(Exception ignore){}

			try{compileTimeController.disconnect();}catch(Exception ignore){}
			
			compileTimeController = null;
		}
		
		if (ce != null)
			throw ce;
		
		return result;
	}
}
