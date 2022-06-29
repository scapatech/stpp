package com.scapatech.controller.testruntimemodel;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.StreamTokenizer;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.Hashtable;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.executionhistory.ExecutionHistoryTestHarness;
import com.scapatech.controller.dataservice.perfmon.PerfmonTestHarness;
import com.scapatech.controller.dataservice.scapa4.V4DataService;
import com.scapatech.controller.dataservice.stppdb.StppdbTestHarness;
import com.scapatech.controller.dataservice.telegraf.TelegrafTestHarness;
import com.scapatech.controller.dataservice.telegraf.TelegrafWriter;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testruntimemodel.conditions.ConditionEvent;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.iface.ITestHarness;
import com.scapatech.controller.testruntimemodel.messages.APIFailureMessage;
import com.scapatech.controller.testruntimemodel.messages.AgentMessage;
import com.scapatech.controller.testruntimemodel.messages.LoadMonitorMessage;
import com.scapatech.controller.testruntimemodel.messages.Message;
import com.scapatech.controller.testruntimemodel.messages.TestProgressMessage;
import com.scapatech.engine.program.Program;
import com.scapatech.engine.sea.SeaParser;
import com.scapatech.utils.Pair;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.license.License;
import com.scapatech.utils.license.LicenseHelperException;
import com.scapatech.utils.license.LicenseManager;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;

public abstract class ScapaTest implements Logger
{
	protected static ThreadGroup threadGroup = new ThreadGroup(ScapaTest.class.getSimpleName());
	protected static SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyyMMdd-HHmmss");
	public static EmailConfiguration defaultEmailConfig = new EmailConfiguration();
	
	public String testFilePath = null;	// The path to the underlying file which persists this test (null value is valid)
	
    public boolean createExecutionHistory = true;

    public boolean storeCBELogMessages = true;
    public boolean createStatisticalExecution = true;
    public boolean storeStatisticalTimers = true;

    protected boolean createSTPPDB = false;
    public boolean storeCBELogMessagesInSTPPDB = true;
    public boolean storeTimersInSTPPDB = true;
    public int maxLogMessageSizeInSTPPDB = 256;

    protected boolean createControllerSTPPDB = true;
    public boolean storeCBELogMessagesInControllerSTPPDB = true;
    public boolean storeTimersInControllerSTPPDB = true;
    public int maxLogMessageSizeInControllerSTPPDB = 256;
    
	protected String title = "Untitled";

	private boolean titleSetExplicitly = false;
    
    protected ArrayList<Modality> modalities = new ArrayList<Modality>();	// The collection of modalities (tasks/components) contained by this test
    
    protected Host instance = new Host("localhost", "sock", "null");	// The machine which will host the instance controller process of the runtime engine created when this test is run
    
    protected ArrayList<Host> machines = new ArrayList<Host>();;	// The collection of machines which will host the machine controller processes of the the runtime engine created when this test is run
    
    public boolean multiThreaded = true;	// If true the runtime engine created when this test is run will implement each virtual user as a thread, otherwise each virtual user will be implemented as a process
    
	protected ArrayList<Cluster> clusters = new ArrayList<Cluster>();
	protected ArrayList<Cluster> valid_clusters = null;

	public int initialisationConcurrency = 1;
	public int finalisationConcurrency = 1;
	
	public int minimumLicensedWaitTime = Integer.MAX_VALUE;
	
	public boolean logPickerIndices = false;
	public boolean logParameterValues = false;
	public boolean logApiCalls = false;
	
	public int testSequentialPickerStartIndex = 0;
	
	protected boolean engineThreadingEditEnabled = true;

    public boolean profilingEnabled = false;	// If true the runtime engine created when this test is run will retain an in-memory record (called the profile) of every event generated during the run
    
	public boolean csvSelected = true;	// If true, then any results generated at runtime will be persisted in .csv format at the end of the run
    public boolean csvOverwriteWarning = true;	// If true, then the user will be asked to confirm before any existing results files in .csv format are overwritten
    public boolean csvTimeStamp = true;	// If true, then the any .csv results file generated will include a timestamp as part of its file base name
    public String csvLocation;	// The full path name of the .csv file created if any results are to be generated at the end of a test run
    
    public boolean htmSelected = true;	// If true, then any results generated at runtime will be persisted in .htm format at the end of the run 
    public boolean htmOverwriteWarning = true;	// If true, then the user will be asked to confirm before any existing results files in .htm format are overwritten
    public boolean htmTimeStamp = true;	// If true, then the any .htm results file generated will include a timestamp as part of its file base name
    public String htmLocation;	// The full path name of the .htm file created if any results are to be generated at the end of a test run 
    
	protected long testRunCreatedTimestamp = -1;
	
	protected DualTimestamp firstEngineTimestamp = new DualTimestamp();
	protected DualTimestamp latestEngineTimestamp = new DualTimestamp();
	
    public boolean taskLevelErrorReporting = true;
    
    protected int tracesCount = 0;	// The number of (finished) traces this run. This is used to determine whether or not to run the Test Analysis.

    protected Thread starterThread;	// The thread within which this test will be run

    protected File seaFile;
    
    /**
     * When this test is run it is compiled and assembled into a 
     * <code>Program</code>; an object which can then be directly encoded
     * as a byte vector with which the runtime engine can then be
     * configured (programmed)
     */
    protected Program program;
    
	/**
	 * The set of tokens within the stresser.sea template file which will be substituted by
	 * test specific literals at compile time
	 */
	protected static final String [] substitutables = {   "__P",
	 										    "__P_THREADS", 
	 										    "__P_OBJECTS",
											    "__P_SPAWNS",
											    "__P_AGENTS",
											    "__P_SEMAPHORES",
											    "__P_VARIABLES",
											    "__P_GROUPS",
											    "__P_MILLIS",
											    "__P_TRACES",
											    "__P_FOREGROUND",
											    "__P_TEST_SEQ_PICKER",
												"__P_INIT_ADDITIONAL",
												"__P_FINI_ADDITIONAL"
												};
	
	
    /**
     * The test specific literal values which will replace the 
     * <code>substitutables</code> at compile time
     */
    protected String [] values = new String[substitutables.length];
    
    /**
     * At compile time (when creating the temporary .sea file) all tokens will
     * be separated by a space character unless <code>startLine</code> is true
     * i.e. the token is the first on a new line
     */
    protected transient boolean startLine = true;
    
    protected EventCoordinator eventCoordinator;	// Controls the exchange of runtime events between the ScapaTest and the runtime engine
    
    /**
     * If true the runtime engine/program is currently in a 'paused' state
     */
    public transient boolean paused = false;

    /**
     * If true the runtime engine/program is currently 'tracing'
     */
    public transient boolean tracing;
    
    public transient boolean initialised = false;
    
    public transient boolean totalInitialisationFailure = false;
    public transient boolean partialInitialisationFailure = false;
    
    public transient boolean stopRequested = false;
    public transient boolean stopCompleted = false;
    
    protected GregorianCalendar runFinishedTimeStamp;
    
    public Color backgroundColour, foregroundColour;
    
	public ITestHarness uiHarness;
	
    public ExecutionHistoryTestHarness executionHistoryHarness;
    
    public PerfmonTestHarness perfmonHarness;
    
    public StppdbTestHarness stppdbHarness;
    
    public TelegrafTestHarness telegrafHarness;
    
    protected boolean reconnectionBufferFlushed = true;
    
    protected ArrayList<Segment> segments = new ArrayList<Segment>();
    
    public boolean localStppdb = false;
    
    public boolean autoTerminate = false;
    
    public Hashtable<Integer, TelegrafWriter> telegrafWriters = new Hashtable<Integer, TelegrafWriter>();
    
    V4DataService dataService = null;		// Not currently being used. Left here just to retain compilation integrity.
    
	public ScapaTest(ITestHarness testbench)
	{
		if ((uiHarness = testbench) != null)
			uiHarness.setTest(this);

		//dataService = new V4DataService(SoapDataServiceServer.EPR);
	}
	
    public void harness()
    {
    	uiHarness.harness();
    	
    	executionHistoryHarness = executionHistoryHarness == null ? createExecutionHistoryHarness() : executionHistoryHarness;
    	
    	perfmonHarness = perfmonHarness == null ? createPerfmonHarness() : perfmonHarness;
    	
   		stppdbHarness = stppdbHarness == null ? createStppdbHarness() : stppdbHarness;
   		
   		telegrafHarness = telegrafHarness == null ? createTelegrafHarness() : telegrafHarness;
    }
    
    protected ExecutionHistoryTestHarness createExecutionHistoryHarness()
    {
    	return new ExecutionHistoryTestHarness(this);
    }
    
    protected PerfmonTestHarness createPerfmonHarness()
    {
    	return new PerfmonTestHarness(this);
    }
    
    protected StppdbTestHarness createStppdbHarness()
    {
    	return new StppdbTestHarness(this);
    }
    
    protected TelegrafTestHarness createTelegrafHarness()
    {
    	return new TelegrafTestHarness(this);
    }
    
    public void harness(Modality modality)
    {
    	uiHarness.harness(modality);
    	
    	executionHistoryHarness.harness(modality);
    	
    	perfmonHarness.harness(modality);
    	
    	stppdbHarness.harness(modality);
    }
	
    public Host getInstance() 
    { 
        return instance; 
    }
    
    public void setInstance(Host host) 
    { 
        instance = host; 
    }
    
    /**
     * @return all the machines being used to host the runtime engine's machine controller
     * processes as an array of <code>Host</code>s 
     */
    public Host [] getMachines() 
    {
    	return machines.toArray(new Host[machines.size()]);
    }
    
    public String getMachinesAsString()
    {
    	StringBuffer buffy = new StringBuffer();
    	
    	for (int i=0; i<machines.size(); i++) 
        { 
    		Host h = getMachineAt(i);
    		
            buffy.append((i==0?"":":::") + h.getName() + ":" + h.getPort() + ":" + h.getProtocol());
        }
    	
    	return buffy.toString();
    }

    /**
     * @return a count of the number of machines being used to host the runtime engine's 
     * machine controller processes
     */
    public int getMachinesCount()
    {
        return machines.size();
    }    
     
    /**
     * @param i the index of a <code>Host</code> within the <code>machines</code> vector
     * @return the <code>Host</code> at the specified index
     */
    public Host getMachineAt(int i) 
    { 
        return machines.get(i); 
    }     
    
    public Host getMachine(String name)
    {
    	Host h = null;
    	
    	if (name != null && name.length() > 0)
	    	for (int i=0; i<machines.size() && h==null; i++)
	    		if (machines.get(i).getName().equalsIgnoreCase(name))
	    			h = machines.get(i);

    	return h;
    }
    
    /**
     * Add a machine to host one of the runtime engine's machine controller processes
     * @param h the host machine
     */
    public void addMachine(Host h) throws ProjectConfigurationException 
    { 
        // Check for duplicates 
        for (int i=0; i<machines.size(); i++) 
            if (h.getName().compareTo(getMachineAt(i).getName()) == 0 && h.getPort().compareTo(getMachineAt(i).getPort()) == 0) 
                throw new ProjectConfigurationException("The name - \"" + h.getName() + "\" is already being used by another machine host"); 

        machines.add(h); 
    } 
    
    /**
     * Replace one of the machines to host one of the runtime engine's machine controller processes
     * @param index the index within the <code>machines</code> vector of the host to be replaced
     * @param h the replacement host machine
     */
    public void replaceMachineAt(int index, Host h) throws ProjectConfigurationException 
    { 
	    // Check for duplicates 
	    for (int i=0; i<machines.size(); i++) 
	        if (h.getName().compareTo(getMachineAt(i).getName()) == 0 && i != index) 
                throw new ProjectConfigurationException("Machine host - \"" + h.getName() + "\" is already specified"); 
         
	    machines.set(index, h); 
	} 
	 
    /**
     * Remove one of the machines to host one of the runtime engine's machine controller processes
     * @param index the index within the <code>machines</code> vector of the host to be removed
     */
	public void removeMachineAt(int index) 
	{ 
	    machines.remove(index); 
	}     
	  
    /**
     * Remove all the machines to host the runtime engine's machine controller processes
     */
    public void removeAllMachines() 
	{ 
	    machines.clear(); 
	} 

    public ArrayList<Cluster> getClusters()
 	{
 		return clusters;
 	}

	public void setClusters(ArrayList<Cluster> c)
	{
		clusters = c;
	}

	public void addCluster(Cluster c)
	{
		clusters.add(c);
	}
    
 	public void checkClusterValidity() throws ProjectFileParseException 
 	{
 		for (int c = 0; c < clusters.size(); c++) 
 		{
			Cluster cluster = clusters.get(c);

			if (cluster.getName().equalsIgnoreCase(Cluster.ALL_HOSTS_NAME)) 
			{
				clusters.remove(c);
				c--;
			}
			else
			{
				//
				// Check that the cluster is not a duplicate
				//
				for (int n = 0; n < clusters.size(); n++) {
					
					if (c != n) 
					{
						Cluster tmp = clusters.get(n);
						
						if (tmp.getName().equalsIgnoreCase(cluster.getName()))
							throw new ProjectFileParseException("A cluster with the name "+tmp.getName()+" already exists");
					}
					
				}
	
				ArrayList<Host> hosts = cluster.getHosts();
	
				//
				// For every host in this cluster
				//
				for (int h = 0; h < hosts.size(); h++) {
					
					Host h1 = (Host)hosts.get(h);
					
					//
					// Check it's not in this cluster more than once
					//
					for (int k = 0; k < hosts.size(); k++)
					{
						if (h != k) 
						{
							Host h2 = (Host)hosts.get(k);
							
							if (h1.getName().equalsIgnoreCase(h2.getName()))
								throw new ProjectFileParseException("Cluster "+cluster+" contains two hosts called "+h1.getName());
						}
					}				
	
					boolean host_exists = false;
	
					if (getMachinesCount() > 0)
					{
						for (int k = 0; k < machines.size(); k++) 
						{
							Host h2 = machines.get(k);
							
							if (h1.getName().equalsIgnoreCase(h2.getName())) 
							{
								host_exists = true;
								break;
								
							}
						}
					}
					else
						host_exists = getInstance().getName().equalsIgnoreCase(h1.getName());
	
					if (!host_exists)
						throw new ProjectFileParseException("Cluster " + cluster + " contains host " + h1.getName() + " which is undefined");
				}
			}
 		}
 		
 		//
 		// Build and add the "all hosts" cluster
 		//
 		Cluster c = new Cluster(Cluster.ALL_HOSTS_NAME);
 		
 		for (int i = 0; i < machines.size(); i++)
 			c.addHost(machines.get(i));
 			
 		clusters.add(0,c);
 	}
 	
    /**
     * Set the .test file on which this Project is based
     * This method throws an exception if the file doesn't have a .test extension
     * @param filePath the .test file
     */
    public void setFile(String filePath) throws ProjectConfigurationException 
    { 
        String tmp = "";
        try 
		{
            File tempf = new File(filePath);
            tmp = tempf.getName();
            tmp = tmp.substring(0,tmp.lastIndexOf('.'));
        }
        catch (Exception e) {}

        if (!Utilities.isValidSeaToken(tmp))
            throw new ProjectConfigurationException("The test file name \"" + tmp + "\" is not valid (only alphanumeric characters, hyphen, or underscore characters are allowed)");

    	if (filePath.indexOf('.') == -1)    // The specified file has no extension
			filePath = filePath + ".test";
		
        if (!filePath.toLowerCase().endsWith(".test") && !filePath.toLowerCase().endsWith(".ptd") && !filePath.toLowerCase().endsWith(".task")) 
            throw new ProjectConfigurationException("Scapa test files must have a \".test\", \".ptd\", or \".task\" extension"); 
        
        if (filePath.indexOf('(') != -1)
            throw new ProjectConfigurationException("Scapa test filenames cannot contain a \'(\' character"); 
        
        if (filePath.indexOf(')') != -1)
            throw new ProjectConfigurationException("Scapa test filenames cannot contain a \')\' character"); 
        
        testFilePath = filePath;
        
        if (testFilePath != null)
        {
        	csvLocation = getFileWithExtension(".csv");
            htmLocation = getFileWithExtension(".htm");
        }
    }
    
    /**
     * @param ext an new file extension including the '.' character e.g. ".csv"
     * @return the full path name of the underlying .test file with the ".test"
     * extension replaced with <code>ext</code>
     */
    public String getFileWithExtension(String ext) 
    {
    	return testFilePath == null ? (uiHarness.getTestCaseName()+".") : (testFilePath.substring(0, testFilePath.lastIndexOf("."))) + ext; 
    }     
    
	public String getTitle()
	{
		return title == null ? "Untitled" : title;
	}
	
	public void setTitle(String title)
	{
		this.title = title;
	}
	
	public void setTitleExplicit(String title)
	{
		setTitle(title);
		titleSetExplicitly = true;
	}
	
	protected void markCreationTime(String methodDesc)
	{
		if (testRunCreatedTimestamp > 0)
			debug(methodDesc, "Test-Creation-Timestamp:[" + testRunCreatedTimestamp + "] already set");
		else
			verbose(methodDesc, "Test-Creation-Timestamp:[" + (testRunCreatedTimestamp = System.currentTimeMillis()) + "]");
	}
	
    public long getTestRunCreationTime() 
    {
        return testRunCreatedTimestamp;
    }
    
    /**
     * @return the <code>Program</code> generated from this Project after compilation
     */
    public Program getTheProgram()
    {
        return program;
    }
    
    /**
     * Construct the <code>Program</code> generated by 'assembling' the compiled .sea file
     */
    protected void doWithTheProgram(String methodDesc) throws CompileException
    {
        try
        {
            //Reader reader = new BufferedReader(new FileReader(seaFile));
        	Reader reader = new BufferedReader(new InputStreamReader(new FileInputStream(seaFile), "UTF-8"));	// Use UTF-8 Everywhere
            
            program = new SeaParser().parse(reader);
            
            reader.close();
            
            verbose(methodDesc, "Engine program constructed");
        }
        catch (Exception e)
        {
            throw new CompileException(e.getClass().getSimpleName() + " (" + e.getMessage() + ")");
        }
    }
    
    /*
     * Converts the current local system time (ControllerTime) into an estimated equivalent engine timestamp.
     * 
     * The 2 clocks (engine and controller) may drift apart over time, but we minimise this effect by constantly
     * re-synching them with each realtime engine timestamp we receive.
     * 
     * The estimated engine timestamp is simply the value of the latest real engine timestamp received, plus
     * the number of local milliseconds elapsed since we received it.
     */
    public long estimatedEngineTime() 
    {
    	if (latestEngineTimestamp.engineTime >= 0)
    		return latestEngineTimestamp.engineTime + (System.currentTimeMillis() - latestEngineTimestamp.controllerTime);
    	else
    		return 1;
    }

    /*
     * Converts the supplied engine timestamp into an equivalent local system time (ControllerTime)
     * 
     * Note: this is probably unnecessary. Its only used by a few bits of legacy code (I think), and
     * even then those bits should probably/maybe just use the current local system time anyway.
     */
    public long engine2ControllerTime(long engineTime) 
    {
    	return engineTime + (firstEngineTimestamp.controllerTime - firstEngineTimestamp.engineTime);
    }

    protected class DualTimestamp
    {
    	public long engineTime = Long.MIN_VALUE;
    	public long controllerTime = Long.MIN_VALUE;
    }

    public void setLatestEngineTimestamp(String methodDesc, long t) throws SCException
    {
    	if (t > latestEngineTimestamp.engineTime)
    	{
	    	latestEngineTimestamp.controllerTime = System.currentTimeMillis();
	    	latestEngineTimestamp.engineTime = t;
    	}
    	
	    if (firstEngineTimestamp.engineTime <= 0 || !isReconnectionBufferFlushed())
	    {
	    	debug(methodDesc, "Received first engine timestamp (" + t + ")");
	    	
	    	firstEngineTimestamp.controllerTime = latestEngineTimestamp.controllerTime;
	    	firstEngineTimestamp.engineTime = latestEngineTimestamp.engineTime;
	    	
	    	stppdbHarness.testStarted(methodDesc + "::" + getClass().getSimpleName() + ".setLatestEngineTimestamp(" + t + ")", firstEngineTimestamp.controllerTime - firstEngineTimestamp.engineTime);
	    	
	    	telegrafHarness.refreshExcludedModalities();
	    }
	}
    
    public long getLatestEngineTimestamp() 
	{
	    return latestEngineTimestamp.engineTime;
	}
	
	public long getFirstEngineTimestamp() 
	{
	    return firstEngineTimestamp.engineTime;
	}
	
	public void resetTimeStamps()
	{
		latestEngineTimestamp.engineTime = Long.MIN_VALUE;
		latestEngineTimestamp.controllerTime = Long.MIN_VALUE;
	}
	
    public void setReconnectionBufferFlushed(boolean flushed)
    {
    	debug(getClass().getSimpleName() + "::setReconnectionBufferFlushed(" + flushed + ")", "Connection to running test " + (flushed?"Completed":"Initiated"));
    	reconnectionBufferFlushed = flushed;
    }
    
    protected boolean isReconnectionBufferFlushed()
    {
    	return reconnectionBufferFlushed;
    }

    public ArrayList<Modality> getModalities()
    {
        return modalities;
    }
    
    public String[] getModalityNames()
    {
    	String [] names = new String[modalities.size()];
    	
    	for (int i=0; i<names.length; i++)
    		names[i] = getModality(i).getNiceName();
    	
    	return names;
    }
    
    public Modality getModality(int i)
    {
        return modalities.get(i);
    }
    
    /**
     * @param name the name of a modality (i.e. the base name of the .task file
     * on which the modality is based)
     * @return the corresponding <code>Modality</code> or null if no corresponding
     * Modality is found
     */
    public Modality getModality(String name)
    {
        for (int i=0; i<modalities.size(); i++)
        {
            if (getModality(i).getName().equals(name))
                return getModality(i);

            if (getModality(i).getNiceName().equals(name))
                return getModality(i);
        }
        return null;
    }
    
    /**
     * Add a modality (task) to this Project
     * @param modality the modality to be added
     */
    public void addModality(Modality modality) throws ProjectConfigurationException
    {
        modalities.add(modality);
    }
    
    public Modality getModalityBySymbolOnly(String name) 
    {
        for (int i=0; i<modalities.size(); i++)
            if (getModality(i).getName().equals(name))
                return getModality(i);

        return null;
    }
    
    public Modality getModalityWithGroupAgentID(int id)
    {
        for (int i=0; i<modalities.size(); i++)
            if (getModality(i).getGroupAgentID() == id)
                return getModality(i);

        return null;
    }        
    
    /**
     * Remove the modality at the specified index in the modalities vector
     * @param i the index of a modality in the modalities vector
     */
    public void removeModality(int i)
    {
        Modality modality = getModality(i);
        
        removeModality(modality);
    }
    
    /**
     * Remove the modality identified by <code>name</code>
     * @param name the name (base name of the underlying .task file) of the 
     * Modality to be removed
     */
    public void removeModality(String name)
    {
        Modality modality = (Modality)getModality(name);
        
        removeModality(modality);    
    }    
    
    public void removeModality(Modality modality)
    {
    	modalities.remove(modality);
    }
    
    public void removeAllModalities()
    {
    	modalities.clear();
    }
    
	public void checkBrokenModalities(String methodDesc) throws SCException
	{
		if (isRunning()) 
		{
			boolean allBroken = true;

			for (int i = 0; i < modalities.size(); i++) 
			{
				Modality mod = (Modality)modalities.get(i);
				
				if (mod.isBroken() == false)
					allBroken = false;
			}
			
			if (allBroken)
			{
				addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(), "All virtual users in all tasks broken - stopping test"));
				unconfirmedStop(methodDesc, 0);
			}
		}
	}
	
	public int getInitialiseFailsCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++) 
			total += getModality(i).getInitialiseFailsCount();
		
		return total;
	}

	public int getInitialiseSuccessCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++) 
			total += getModality(i).getInitialiseSuccessCount();
		
		return total;
	}

	public int getFinitialiseFailsCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++) 
			total += getModality(i).getFinitialiseFailsCount();
		
		return total;
	}
	
	public int getFinitialiseSuccessCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++) 
			total += getModality(i).getFinitialiseSuccessCount();
		
		return total;
	}

	public int getMainLoopRunCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++) 
			total += getModality(i).getRunCount();
		
		return total;
	}

	public int getMainLoopFailsCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++) 
			total += getModality(i).getMainLoopFailsCount();
		
		return total;
	}
	
	public int getTotalRunFailsCount()
	{
		return getInitialiseFailsCount() + getMainLoopFailsCount() + getFinitialiseFailsCount(); 
	}
	
	public int getTotalRunCount()
	{
		int total = 0;

		for (int i = 0; i < modalities.size(); i++)
		{
			total += getModality(i).getInitialiseFailsCount();
			total += getModality(i).getInitialiseSuccessCount();
			total += getModality(i).getRunCount();
			total += getModality(i).getFinitialiseFailsCount();
			total += getModality(i).getFinitialiseSuccessCount();
		}
		
		return total;
	}

	/**
     * Places the Project in configuration mode (i.e. not running)
     */
    public void prepareForConfiguration()
    {
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).prepareForConfiguration();

        uiHarness.prepareForConfiguration();
        
        engineThreadingEditEnabled = true;
        
        initialised = false;
        
        testRunCreatedTimestamp = -1;
        
        totalInitialisationFailure = false;
        partialInitialisationFailure = false;
        
        tracing = false;
        
        paused = false;
        
        uiHarness.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        
        uiHarness.recreateGrids();
    } 
    
    /**
     * Places the Project in compilation mode.
     * Compilation mode covers the period of time between the user pressing the play
     * button and the resulting runtime engine staring its initialisation sequence.
     */
   	public void prepareForCompilation()
	{
        runFinishedTimeStamp = null;

        stopRequested = false;
        stopCompleted = false;

        // Clear any profile markers hanging over from the last run
        uiHarness.clearProfileMarkers();
        
        // Apply to the modalities
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).prepareForCompilation();

        uiHarness.enableMenus(false);
        
        engineThreadingEditEnabled = false;
	}
    
	protected void checkLicenses() throws CompileException 
	{
		ArrayList<License> licenses = new ArrayList<License>();
		      
		try 
		{
			licenses = new LicenseManager().getAllValidLicenses();
		}
		catch (LicenseHelperException e)
		{
			throw new CompileException(e.getClass().getSimpleName() + " (" + e.getMessage() + ")");
		}

		if (licenses != null && licenses.size() > 0)
		{
			int machines_count = machines.size();
			if (machines_count == 0)
				machines_count = 1;
		
			Hashtable<String, Short> population = new Hashtable<String, Short>();
			for (int i=0; i<modalities.size(); i++)
				population = getModality(i).buildPopulationHash(population);
	
			for (Enumeration<String> e = population.keys(); e.hasMoreElements();)
			{
				String application = e.nextElement();
	      
				short count = population.get(application).shortValue();
	
				int valid = 0;
				for (int i = 0; i < licenses.size(); i++) 
					if (((License)licenses.get(i)).isValidUnder(true,true, machines_count, count, application)) 
						valid++;
	
				if (valid == 0)
					throw new CompileException("You are not licensed to run this test");
			}
	      
			for (int i=0; i<licenses.size(); i++)
				if (((License)licenses.get(i)).getMinWaitTime() < minimumLicensedWaitTime)
					minimumLicensedWaitTime = ((License)licenses.get(i)).getMinWaitTime();
	
			if (minimumLicensedWaitTime > 0)
				for (int i=0; i<modalities.size(); i++)
					if (!getModality(i).getEnvironment().equalsIgnoreCase("com.scapatech.generic.thinclient"))
				 		if (getModality(i).getThinkTime() < minimumLicensedWaitTime)
				 			throw new CompileException("You are not licensed to run this test. Initial Wait Time for TestComponent '" + getModality(i).getNiceName() + "' is " + getModality(i).getThinkTime() + " ms, which is less than the minimum licensed wait time of " + minimumLicensedWaitTime + " ms");
		}
		else
			throw new CompileException("You are not licensed to run this test. No valid licenses found.");
	}
	
    /**
     * Check that the total population size specified does not exceed the licensed number
     * of virtual users on a per application-connector basis. The first application-connector
     * found to have a population size exceeding its licensed number of virtual users causes
     * a CompileException to be thrown
     */
/*    void checkUserLimits() throws CompileException
    {
        /*  Cycle through the modalities building up a hashtable containing
            the population size per application-connector */
/*        Hashtable population = new Hashtable();
        for (int i=0; i<modalities.size(); i++)
        {
            population = getModality(i).buildPopulationHash(population);
        }    
        
        /*  For each element of the hashtable, compare the population size
            with the licensed number of virtual users and throw a
            Compile Exception if the license is violated */
/*        for (Enumeration e = population.keys(); e.hasMoreElements();)
        {
            String application = (String)e.nextElement();
            
            short count = ((Short)population.get(application)).shortValue();
            
//ScapaPlugin.DBG.info("CHECK NOT PERFORMED 3 - Project.checkUserLimits()");
ScapaPlugin.DBG.info("CHECK PERFORMED - Project.checkUserLimits()");
//@@@@LICENSE
            LicenseManager manager = new LicenseManager();
            
            ArrayList licenses = new ArrayList();
            
            try {
                licenses = manager.getAllValidLicenses();
            } catch (LicenseHelperException x) {
                throw new CompileException("Unable to check licenses: "+x.getMessage());
            }//end try catch

            int valid = 0;
            for (int i = 0; i < licenses.size(); i++) {
                License l = (License) licenses.get(i);
                if (l.isValidUnder(true,true,)) {
                    valid++;
                }//end if
            }//end for

            if (valid == 0) {
                throw new CompileException("You are not licensed to run "+count+" users");
            }//end if

//            short limit = Short.MAX_VALUE;
//            short limit = foundation.getLicense().getEnvironmentUserLimit(application);
//            
//            if (count > limit)
//            {
//                throw new CompileException("You have specified a total population of " + count + " " + application + " users.\nHowever your Scapa-" + application + " license specifies a limit of " + limit + " users.");
//            }    
        }           

    }    
*/    
	
	/**
     * Write a <code>token</code> to the <code>sea</code> file
     * @param sea the BufferedWriter
     * @param token the token String
     */
	protected void writeToSea(java.io.BufferedWriter sea, String token) throws CompileException
	{
		try
		{
		    if (!startLine)
		    {
		        sea.write(" ");
		    }
		    sea.write(token);
		    startLine = false;
		}
		catch (java.io.IOException e)
		{
		    throw new CompileException(e.getMessage());
		}    
	}    
	
	/**
     * Write a newline to the <code>sea</code> file
     * @param sea the BufferedWriter
     */
	protected void compileNewLine(java.io.BufferedWriter sea) throws CompileException
	{
		try
		{
			sea.newLine();
		}
		catch (java.io.IOException e)
		{
			throw new CompileException(e.getMessage());
		}    
		startLine = true;
	}
	

    /**
     * Makes sure all compilation buffers in all hosts and modalities are cleared
     */
	protected void clearAllCompilationBuffers()
	{
        instance.clearCompilationBuffer();
            
        for (int i=0; i<machines.size(); i++) 
            getMachineAt(i).clearCompilationBuffer(); 
        
   	    for (int i=0; i<modalities.size(); i++)
	        getModality(i).clearCompilationBuffer();
	    
   	    for (int i=0; i<clusters.size(); i++)
   	    	clusters.get(i).clearCompilationBuffer();
    }
	
	/**
	 * Writes the contents of all hosts compilation buffers to the <code>sea</code> file
	 * @param sea the BufferedWriter
	 */
	protected void flushMachinesCompilationBuffers(BufferedWriter sea) throws CompileException
	{
        // If there are no machine hosts, use the instance host 
        if (machines.size() == 0) 
            instance.flushCompilationBuffer(sea); 
        else
        {
	        // Machine Hosts 
            for (int i=0; i<machines.size(); i++) 
                getMachineAt(i).flushCompilationBuffer(sea); 
        }    
	}    

	protected void flushClustersCompilationBuffers(BufferedWriter sea) throws CompileException
	{
		for (int i = 0; i < clusters.size(); i++) 
		{
			Cluster c = clusters.get(i);
			if (c.isValid())
				c.flushCompilationBuffer(sea);
		}
	}

	protected void bufferClustersCompilationToken(String token) throws CompileException
	{
	    if (token.indexOf("__") != -1)
	    {
	        // The token is a replacable
	        
            if (token.indexOf("__C_HOST_COUNT") != -1)   // number of hosts in cluster
            {
				for (int i = 0; i < clusters.size(); i++) 
				{
					Cluster c = clusters.get(i);
					if (c.isValid())
						c.bufferHostCount();
				}
            }
            else if (token.indexOf("__C_HOST_NAME") != -1) 
            {
				for (int i = 0; i < clusters.size(); i++)
				{
					Cluster c = clusters.get(i);
					if (c.isValid())
						c.bufferHosts();
				}
            }
            else
            {
                throw new CompileException("Unrecognised substitutable");
            }    
	    }
        else
        {
			for (int i = 0; i < clusters.size(); i++) 
			{
				Cluster c = clusters.get(i);
				if (c.isValid())
					c.buffer(token);
			}
        }
	}

	protected void bufferClustersCompilationNewLine()
	{
		for (int i = 0; i < clusters.size(); i++) 
		{
			Cluster c = clusters.get(i);
			if (c.isValid())
				c.bufferNewLine();
		}
	}
                        
	
	/**
	 * This method handles machine level tokens. The string comparison
	 * necessary to identify the token as a particular replacable machine
	 * level token is performed here to avoid the inefficiency of 
	 * performing these string comparisons for each machine.
	 */
	protected void bufferMachinesCompilationToken(String token) throws CompileException
	{
	    if (token.indexOf("__") != -1)
	    {
	        // The token is a replacable
	        
            if (token.indexOf("__M_TRANSPORT") != -1)   // transport protocol (named pipes, or tcp-ip)
            {
                if (machines.size() == 0)
                {
                    /*  An automatic optimisation is performed here.
                        If there are no machine controller hosts specified
                        then the instance controller host also becomes the
                        machine controller host in which case it is optimal
                        to assign a named pipes transport protocol to it for
                        its role as a machine controller host */
                        
                    String temp = instance.getProtocol();
                    
                    instance.setProtocol("pipe");
                            
                    instance.bufferTransport();
                            
                    instance.setProtocol(temp);
                }
                else
                {
                    instance.bufferTransport();
                }    
                
                /*  Cycle through the machine controller hosts and append their
                    transport protocols to their compilation buffers */
                for (int i=0; i<machines.size(); i++) 
                { 
                    getMachineAt(i).bufferTransport(); 
                } 
            }
            else if (token.indexOf("__M_PORTNUM") != -1)    // port number
            {
                instance.bufferPortNum();
                
                /*  Cycle through the machine controller hosts and append their
                    port numbers to their compilation buffers */
                for (int i=0; i<machines.size(); i++) 
                { 
                    getMachineAt(i).bufferPortNum(); 
                } 
            }
            else if (token.indexOf("__M_SIMULATER_ALLOCATE") != -1)    // max simulaters this host will run
            {
                instance.bufferMaxSimulaters();
            	
                /*  Cycle through the machine controller hosts and append their
                    port numbers to their compilation buffers */
                for (int i=0; i<machines.size(); i++) 
                { 
                    getMachineAt(i).bufferMaxSimulaters(); 
                } 
            }
            else if (token.indexOf("__M") != -1)    // machine name
            {
//                if (machines.size() == 0)
//                {
                    /*  If there are no machine controller hosts specified
                        then the instance controller host also becomes the
                        machine controller host in which case it is assigned 
                        the name 'localhost' for its role as a machine controller
                        host which is interpreted by the runtime engine as being
                        relative to the instance controller host */

//
//This breaks clustering since the instance host name may be referenced in a cluster
//but has been changed to "localhost"
//
                        
//                    String temp = instance.getName();
                    
//                    instance.setName("localhost");
                            
//                    instance.bufferName();
                            
//                    instance.setName(temp);
//                }
//                else
//                {
                    instance.bufferName();
//                }    

                /*  Cycle through the machine controller hosts and append their
                    names to their compilation buffers */
                for (int i=0; i<machines.size(); i++) 
                { 
                    getMachineAt(i).bufferName(); 
                } 
            }
            else
            {
                throw new CompileException("Unrecognised substitutable");
            }    
        }
        else
        {
            // The token is a literal
	        instance.buffer(token);
	        
            /*  Cycle through the machine controller hosts and append the
                literal to their compilation buffers */
	        for (int i=0; i<machines.size(); i++) 
	        { 
    	        getMachineAt(i).buffer(token); 
	        } 
        }
	}
	
	
	   /**
     * Append a new line to the compilation buffers of all hosts
     */
	protected void bufferMachinesCompilationNewLine()
	{
	    instance.bufferNewline();

        /*  Cycle through the machine controller hosts and append 
            a new line to their compilation buffers */
	    for (int i=0; i<machines.size(); i++) 
	        getMachineAt(i).bufferNewline(); 
	}

	/**
	 * Writes the contents of all modality's compilation buffers to the <code>sea</code> file
	 * @param sea the BufferedWriter
	 */
    public void flushGroupCompilationBuffers(java.io.BufferedWriter sea) throws CompileException
	{
		for (int i=0; i<modalities.size(); i++)
			getModality(i).flushCompilationBuffer(sea);
	}
	
 	/**
	 * Performs a Project level compilation token substitution.
	 * This substitution works even if the substitable component is only a substring
	 * of a longer literal string passed in through the <code>token</code> parameter
	 * @param token a String containing a member of the <code>substitutables</code> array
	 * @param i the index of the substitutable member in the <code>substitutables</code> array
	 * @return what is passed in through <code>token</code> string with the substitutable component
	 * replaced by its corresponding value from the <code>values</code> array
	 */
	protected String substitute(String token, int i)
	{
		int tokenStart = token.indexOf(substitutables[i]);
		    
		int tokenEnd = tokenStart + substitutables[i].length();
		    
		if (tokenEnd == token.length())
		    return token.substring(0, tokenStart) + values[i];
		else
		    return token.substring(0, tokenStart) + values[i] + token.substring(tokenEnd);
	} 
	
	/**
	 * This method handles task level compilation tokens. The string comparison
	 * necessary to identify the token as a particular replacable task level token 
	 * is performed here to avoid the inefficiency of performing these string
	 * comparisons for each task.
	 * @param token the task level compilation token
	 */
    public void bufferGroupCompilationToken(String token) throws CompileException
	{
        if (token.indexOf("__G") != -1)
		{
		    // The token is a Task level replacable

			// Find out which one it is
			for (int i=Modality.substitutables.length-1; i>=0; i--)
			{
			    /*  The substitutables are compared with the token value
			        in reverse order, because the first substitutable
			        '__G' would satisfy the comparison criteria for all
			        Task level substitutables (they all start with '__G') */
			    
				if (token.indexOf(Modality.substitutables[i]) != -1)
				{
				    /*  Having identified the substitutable, cycle through
				        the modalities and for each perform the substitution
				        and append the substituted value to its compilation buffer */
				        
			        for (int j=0; j<modalities.size(); j++)
			            getModality(j).buffer(getModality(j).substitute(token, i));
   
				    break;
				}
			}    
		}
		else
		{
		    // The token is a Task level literal
		    
		    /*  Cycle through the modalities and for each append the
		        literal value to its compilation buffer */
		    
			for (int i=0; i<modalities.size(); i++)
			    getModality(i).buffer(token);
		}    
	}
    
    /**
     * Append a new line to the compilation buffers of all modalities
     */
    public void bufferGroupCompilationNewLine()
	{
		for (int i=0; i<modalities.size(); i++)
			getModality(i).bufferNewline();
	}

    /**
     * Append the specified component to the compilation buffers of all modalities
     * @param component a String describing a component; ENVIRONMENT, CONSTANTS,
     * VARIABLES, INITIALISE, EXECUTE, or FINALISE
     */
	public void bufferGroupTaskComponent(String component) throws CompileException
	{
		for (int i=0; i<modalities.size(); i++)
			getModality(i).bufferComponent(component);
	}
	
    /**
     * Populate the <code>values</code> array with the appropriate
     * values from the current configuration of this Project.
     * @return false if the underlying .task file of a modality 
     * has a group with uses an unwrapped index picker in combination 
     * with that modality having a population size exceeding the 
     * number of variants in that group, and the user has elected not
     * to continue under these circumstances, else returns true.
     */
	public boolean setSubstitutables(boolean run) throws CompileException
	{
        // Get the file base name of the underlying .test file
		/*
		String fileName = (new File(file)).getName();
		fileName = fileName.substring(0, fileName.lastIndexOf("."));
		*/
		
		values[0] = "wibble";
		
        // Multithreaded
		if (multiThreaded)
		{
//Limit the threads per process based on N threads per virtual user 
//			values[1] = ""+(10000+6);

//Limit the threads per process to 10
//			values[1] = "10";

//Make the threads per process the default
			values[1] = "0";
		}
		else
		{
			values[1] = "1";
		}

        // Calculate resources
        int totalPool = 0;
        for (int i=0; i<modalities.size(); i++)
        {
            totalPool += getModality(i).getCount() + 1;
        }
        int totalSpawns = 2 * modalities.size() + 2;
        //
        // We always allocate space for bandwidth, autoresonate and wait time 
        // multiplier variables, even if we dont use them
        //
        int totalVariables = 16 * modalities.size() + 5;
        int totalAgents = totalPool + 2;
        int totalSemaphores = 7 * modalities.size() + 6;
        int totalObjects = totalSpawns + totalVariables + totalAgents + totalSemaphores;

        // Assign resources to values array
        values[2] = String.valueOf(totalObjects);

        values[3] = String.valueOf(totalSpawns);

        values[4] = String.valueOf(totalAgents);

        values[5] = String.valueOf(totalSemaphores);

        values[6] = String.valueOf(totalVariables);

        values[7] = String.valueOf(modalities.size());

        values[8] = "1000";

        // Profiling enabled
        if (profilingEnabled)
        {
            values[9] = "1";
        }
        else
        {
            values[9] = "0";
        }    
        
        // Foreground agent detection hard coded to "YES" (1) for now
        values[10] = "1";  //turn on foreground agents feature
        //values[10] = "0";  //turn off foreground agents feature

		//Test Sequential Picker set to start at 0 for now
		values[11] = String.valueOf(testSequentialPickerStartIndex-1);
        
        // Set substitutables for all modalities
        for (int i=0; i<modalities.size(); i++)
	        if (!getModality(i).setSubstitutables(run))
	            return false;
        
        //
        // How many users to initialise and finalise at once
        //
        if (initialisationConcurrency < 1)
        	initialisationConcurrency = 1;
		
        if (finalisationConcurrency < 1)
        	finalisationConcurrency = 1;
        
        values[12] = ""+(initialisationConcurrency-1);
        values[13] = ""+(finalisationConcurrency-1);
//        values[12] = ""+(init_additional);
//        values[13] = ""+(fini_additional);
//        values[12] = ""+0;
//        values[13] = ""+0;
        
        return true;
    }
	
    /**
     * 'Compile' the current Project configuration into a .sea file,
     * 'assemble' that file into a <code>Program</code> object and 
     * then delete the .sea file. 
     *
     * This method has two separate mechanisms whereby it may fail to complete.
     * One is to throw an exception, the other is to return false. The second of these
     * two was added later in order to accomodate the possiblity that a given task may
     * specify an unwrapped indexed picker in one of its groups in combination with a
     * population size which exceeds the number of variants contained by that group. In
     * this situation the user is informed and asked whether they wish to continue, in which
     * case the runtime engine's default behaviour of a wrapped indexed picker is allowed to 
     * prevail.
     *
     * Compilation is based on a program template file (Scapa-Installation-Directory/etc/stresser.sea).
     * The process of compilation is basically the creation of a Project specific .sea file generated
     * from this template by a process of token replacement. The template contains three different 
     * types of substitutable tokens; Those which start '__P' are Project level tokens, those which 
     * start '__G' are Group (Modality or Task) level tokens, and those which start '__M' are machine
     * controller (Host) level tokens.
     * The '__G' and '__M' tokens in the template are contained within blocks which are marked as
     * repeatable. This simply means that these blocks should be repeated on a per-Group and per-Machine
     * basis respectively. These repeatable blocks are neither interleaved nor nested.
     *
     * Note that the instance controller host does not need to be referenced in the compiled program
     * since the program itself is transmitted to a listener process running on the instance controller host
     */
    public boolean compile(String methodDesc, StringWriter stringWriter, boolean run) throws CompileException
    {
    	methodDesc += "::" + getClass().getSimpleName() + ".compile" + (run?"AndRun":"");
    	
    	if (run)
    		checkLicenses();
    	
    	uiHarness.lockStatusMessage("Compiling Program..."); 

		recreateAllHostsCluster();
		calculateAndSetHostLimits();
		buildValidClustersIndex();
	    
	    final int BEHAVIOUR = 0;
	    final int MACHINES = 1;
	    final int GROUPS = 2;
	    final int CLUSTERS = 3;

        /*  The mode keeps track of whether we are currently replacing tokens at the
            Project level (BEHAVIOUR), Machine level (MACHINES), or Task level (GROUPS) */
        int mode = BEHAVIOUR;

        clearAllCompilationBuffers();
        
        BufferedWriter sea = null; 
        
	 	try
		{
	        seaFile = File.createTempFile(getTitle(), ".sea");
		    
	    	if (run)
	    	{
	    		testRunCreatedTimestamp = -1;
	    		
	    		if (this instanceof STCTest)
	    		{
	    			// We need to know the RunId for this test/run before we call setSubstitutables (so it can be passed as the ParentRunId into any Sub Components)
	    			// For now, this means we need to create a Run in the results database, which means we need to create the Results database.
	    			
	    			markCreationTime(methodDesc);
		    		harness();
		    		createResultsModels(methodDesc);
		    		if (createStppdb())
		    		{
		    			stppdbHarness.createRun(methodDesc);
		    			
		    			Enumeration<TelegrafWriter> writers = telegrafWriters.elements();
		    			while (writers.hasMoreElements())
		    				writers.nextElement().cacheStandardRunTags();
		    		}
	    		}
	    	}
	        
	        // Set the values which will replace the template's tokens
		    if (!setSubstitutables(run))
		        return false;
		    
		    // The temporary .sea file to be created
		    if (stringWriter != null)
		    	sea = new BufferedWriter(stringWriter);
		    else
		    {
		    	//sea = new BufferedWriter(new FileWriter(seaFile));
		    	sea = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(seaFile, false), "UTF-8"));	// Use UTF-8 Everywhere
		    }
            
            // The template gets read as a sequence of space-delimited tokens
            //FileReader seafilereader = new FileReader(Utilities.stdPath("etc\\stresser.sea"));
            Reader seafilereader = new BufferedReader(new InputStreamReader(new FileInputStream(Utilities.stdPath("etc\\stresser.sea")), "UTF-8"));		// Use UTF-8 Everywhere
            
            StreamTokenizer tokenizer = new StreamTokenizer(seafilereader);
            tokenizer.resetSyntax();
			tokenizer.eolIsSignificant(true);
			tokenizer.whitespaceChars(32, 32);
			tokenizer.wordChars(33, 126);
			
			// Get the first token from the template file
			int token = tokenizer.nextToken();
			
			// Note : token holds the type of token rather than its value

			// Cycle through the tokens in the template file (main loop)
			while (token != StreamTokenizer.TT_EOF)
			{
				switch (mode)
				{
				    case BEHAVIOUR:
				    
				        // We are currently replacing tokens at the Project level
				    
				        // Switch on the token type
				        switch (token)
				        {
				            case StreamTokenizer.TT_WORD:
				            
				                // The token is a 'word'
				                
				                if (tokenizer.sval.equals("!@REPEAT"))
				                {
				                    /*  The token marks the start of a repeatable block, therefore we
				                        are about to switch mode to either Task level or Machine level */
				                        
				                    // Get the next token
				                    token = tokenizer.nextToken();
				                    
				                    if (token != StreamTokenizer.TT_WORD)
				                    {
				                        throw new CompileException("Unexpected token type following !@REPEAT at line " + tokenizer.lineno());
				                    }    
				                    
				                    if (tokenizer.sval.equals("MACHINES"))
				                    {
				                        /*  Next time round main loop we will be replacing tokens
				                            at the machine level */
				                        mode = MACHINES;
				                    }
				                    else if (tokenizer.sval.equals("GROUPS"))
				                    {
				                        /*  Next time round main loop we will be replacing tokens
				                            at the task level */
				                        mode = GROUPS;
				                    }
				                    else if (tokenizer.sval.equals("CLUSTERS"))
				                    {
				                        /*  Next time round main loop we will be replacing tokens
				                            at the cluster level */
				                        mode = CLUSTERS;
				                    }
				                    else
				                    {
				                        throw new CompileException("Unexpected repeat type at line " + tokenizer.lineno());
				                    }
				                }
				                else
				                {
				                    if (tokenizer.sval.indexOf("__P") != -1)
		                            {
		                                // The current token is a Project level replacable

			                            // Find out which one it is
			                            for (int i=substitutables.length-1; i>=0; i--)
			                            {
			                                /*  The substitutables are compared with the token value
			                                    in reverse order, because the first substitutable
			                                    '__P' would satisfy the comparison criteria for all
			                                    Project level tokens (they all start with '__P') */
			                                    
				                            if (tokenizer.sval.indexOf(substitutables[i]) != -1)
				                            {
				                                /*  Having found it, replace it with the Project 
				                                    specific value and write that to the .sea file */
				                                writeToSea(sea, (substitute(tokenizer.sval, i)));
				                                break;
				                            }
			                            }    
		                            }
		                            else
		                            {
		                                /*  The current token is a Project level literal, so
		                                    just write it straight to the .sea file */
			                            writeToSea(sea, tokenizer.sval);
		                            }
    				            }    
				                
				                break;
				                
				            case StreamTokenizer.TT_EOL:
				                
				                /*  The token is an end-of-line so create a new line
				                    in the .sea file */
				                
				                compileNewLine(sea);
				                
				                break;
                        }
                        
                        break;
					
					case MACHINES:
					
				        //  We are currently replacing tokens at the Machine level.
				        
				        /*  While dealing with machine level tokens we build up machine level
				            .sea fragment buffers in each of the machine hosts until we reach
				            the end of the machine level repeatable block at which point we
				            flush all the buffered fragments to the target .sea file */
				    
				        // Switch on the token type
					    switch (token)
					    {
					        case StreamTokenizer.TT_WORD:
					        
					            // The token is a word
					            
					            if (tokenizer.sval.equals("!@END"))
					            {
					                /*  We have reached the end of a repeatable machines block
					                    so we write all the buffered .sea fragments to the target
					                    .sea file */

					                flushMachinesCompilationBuffers(sea);
					                
				                    /*  Next time round main loop we will be replacing tokens
				                        at the Project level */
					                mode = BEHAVIOUR;
					            }    
					            else
					            {
					                // We are in the middle of handling machine level tokens
					                bufferMachinesCompilationToken(tokenizer.sval);
					            }
					            
					            break;
					            
					        case StreamTokenizer.TT_EOL:
					        
					            // The token is an end-of-line
					            bufferMachinesCompilationNewLine();
					            
					            break;
					    }
					    
					    break;
					    
					case GROUPS:    
					
					    //  We are currently replacing tokens at the Task level.
					    
				        /*  While dealing with Task level tokens we build up task level
				            .sea fragment buffers in each of the modalities until we reach
				            the end of the task level repeatable block at which point we
				            flush all the buffered fragments to the target .sea file */

					    /*  In addition to having simple scalar properties such as population-size
					        which can be compiled by the same simple token replacement mechanism
					        used at the Project and Machine levels, Tasks also have more complex
					        structured properties (or components) derived from their underlying .task
					        file. These are their environment (application-connector), task constants,
					        task variables, initialise section, execute section, and finalise section.
					        To compile these components the template uses the 'INSERT' token which is 
					        further qualified with either ENVIRONMENT, CONSTANTS, VARIABLES, INITIALISE,
					        EXECUTE, or FINALISE, each of which is replaced its corresponding component
					        from the .task file */
					            
					    switch (token)
					    {
					        case StreamTokenizer.TT_WORD:
					        
					            // The token is a word
					        
					            if (tokenizer.sval.equals("!@END"))
					            {
					                /*  We have reached the end of a repeatable task block
					                    so we write all the buffered .sea fragments to the target
					                    .sea file */
					                flushGroupCompilationBuffers(sea);
					                
				                    /*  Next time round main loop we will be replacing tokens
				                        at the Project level */
					                mode = BEHAVIOUR;
					            }
					            else if (tokenizer.sval.equals("!@INSERT"))
					            {
					                // We are about to compile a complex task component
					                
					                // Get the next token which should describe the component
					                token = tokenizer.nextToken();
					                
					                if (token != StreamTokenizer.TT_WORD)
				                    {
				                        throw new CompileException("Unexpected token type following !@INSERT at line " + tokenizer.lineno());
				                    }    

				                    bufferGroupTaskComponent(tokenizer.sval);
					            }    
					            else
					            {
					                // We are in the middle of handling task level tokens
					                bufferGroupCompilationToken(tokenizer.sval);
					            }
					            
					            break;
					            
					        case StreamTokenizer.TT_EOL:
					        
					            // The token is an end-of-line
					            bufferGroupCompilationNewLine();
					            
					            break;
					    }
					    
					    break;

					case CLUSTERS:    
					
					    //  We are currently replacing tokens at the Clusters level.
					    
					    switch (token)
					    {
					        case StreamTokenizer.TT_WORD:
					        
					            // The token is a word
					        
					            if (tokenizer.sval.equals("!@END"))
					            {
					                /*  We have reached the end of a repeatable clusters block
					                    so we write all the buffered .sea fragments to the target
					                    .sea file */
					                flushClustersCompilationBuffers(sea);
					                
				                    /*  Next time round main loop we will be replacing tokens
				                        at the Project level */
					                mode = BEHAVIOUR;
					            }
					            else
					            {
					                // We are in the middle of handling cluster level tokens
					                bufferClustersCompilationToken(tokenizer.sval);
					            }
					            
					            break;
					            
					        case StreamTokenizer.TT_EOL:
					        
					            // The token is an end-of-line
					            bufferClustersCompilationNewLine();
					            
					            break;
					    }
					    
					    break;
					    
				}

                // Get the next token
				token = tokenizer.nextToken();
			}

			seafilereader.close();
			
            // Close the newly created .sea file
			sea.close();
			
			log(methodDesc, "ScapaEngineAssembler constructed successfully");
		}
		catch (java.io.FileNotFoundException e)
		{
			throw new CompileException("Compilation template file : " + Utilities.stdPath("etc\\stresser.sea") + " not found");
		}
        catch (Exception e)
        { 
            try 
            {
                sea.close(); 
                
                deleteTheSeaFile(); 
            } 
            catch (Exception e1){} 
            
            throw e instanceof CompileException ? (CompileException)e : new CompileException(e.getMessage()); 
        }
        
        return true;
	}
    
    /**
     * Places the Project in initialisation mode.
     * Initialisation mode covers the period of time between the runtime engine starting
     * and finishing its initialisation phase.
     */
    public abstract void prepareForInitialisation(String methodDesc) throws SCException;
    
    public abstract void initialisationCompleted(String methodDesc, int timestamp) throws SCException;
    
    public abstract void prepareForFinalisation(String methodDesc, int timestamp) throws SCException;
    /*{
    	stopCompleted = true;
    }*/
    
    public abstract void runCompleted(String methodDesc);
    
    public abstract void runFailed(String methodDesc) throws SCException;

    public String getTheSeaFile()
    {
    	return seaFile.toString();
    }
    
    public void deleteTheSeaFile()
    {
    	seaFile.delete();
    }
    
    public abstract void createResultsModels(String methodDesc);    
    
   	/**
   	 * Logs a Load Monitor (Condition) event.
   	 * @param event the ConditionEvent to be logged
   	 */
   	public void log(ConditionEvent event)
	{
	    //conditionLogger.log(event);
	}
	
	/**
	 * Start the thread responsible for logging Load Monitor events
	 */
	public void startConditionLogger()
	{
	    //conditionLogger.start();
	}
	
	/**
	 * Cleanly stop the thread responsible for logging Load Monitor events
	 */
	public void stopConditionLogger()
	{
	    //conditionLogger.stop();
	}    

    /**
     * Toggles profiling enablement
     * @param enable true to enable profiling, false to disable
     */
    public void enableProfiling(boolean enable)
    {
        profilingEnabled = enable;
        
        uiHarness.setProfilingStatus();
    }
    
    public void badTest(String methodDesc, String reason)
    {
		error(methodDesc, "Test run failed and will self-abort - " + reason);
		Reaper reaper = new Reaper();
		Thread thread = new Thread(reaper);
		thread.setName(reaper.getClass().getSimpleName());
		thread.start();
    }
    
    class Reaper implements Runnable
    {
    	public void run()
    	{
    		String methodDesc = ScapaTest.this.getClass().getSimpleName() + "::Self-Abort";
    		
    		try
    		{
    			runFailed(methodDesc);
    		}
			catch (Throwable t)
			{
				error(methodDesc, "Failed to record run failure", t);
			}

    		try
    		{
    	    	eventCoordinator.abort();
    	    	
    	    	prepareForConfiguration();
    		}
    		catch (Throwable t)
    		{
    			error(methodDesc, "Test abort failed", t);
    		}
    	}
    }
    
    /**
     * Performs a dirty abort
     * only accessible by the user from the AbortDialog
     * this method assumes that the cleanAbort method has already been called
     */
    public void abort(String methodDesc)
    {
        try
        {
        	addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(),"Unclean abort!"));
        }
        catch (Throwable t)
        {
        	warning(methodDesc, "Failed to add abort message to test messages/log", t);
        }
        
        stppdbHarness.abort(methodDesc, estimatedEngineTime());
    	
    	eventCoordinator.abort();
    	
    	prepareForConfiguration();
    }	
    
	/**
	 * Stop test request received from modality
	 */
	public void modalityRequestStop(String methodDesc) throws SCException
	{
		if (isRunning()) 
		{
			addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(), "Stopping test"));
			unconfirmedStop(methodDesc, 0);
		}
	}	
    
    public void setColors(Element colors)
    {
        // Read the elements
        NodeList nodeList = colors.getChildNodes();
        int nodesCount = nodeList.getLength();

        for (int i=0; i<nodesCount; i++)
        {
            Element color = (Element)(nodeList.item(i));
            String tagName = color.getTagName();

            // Switch on the element type
            if (tagName.equals("backgroundcolor"))
            {
                backgroundColour = openColor(color);
            }
            else if (tagName.equals("foregroundcolor"))
            {
                foregroundColour = openColor(color);
            }
            else if (tagName.equals("activetaskscolor"))
            {
                setMetricColor(Modality.USERCOUNT, openColor(color));
            }
            else if (tagName.equals("taskratecolor"))
            {
                setMetricColor(Modality.THROUGHPUT, openColor(color));
            }
            else if (tagName.equals("failratecolor"))
            {
                setMetricColor(Modality.FAILS, openColor(color));
            }
            else if (tagName.equals("tasktimecolor"))
            {
                setMetricColor(Modality.RESPONSE_TIME, openColor(color));
            }
        }    
    }
    
    private void setMetricColor(int metric, Color color)
    {
    	Modality.setMetricColor(metric, color);
    }    
        
    private Color openColor(Element element)
    {
        NodeList colors = element.getElementsByTagName("color");
        Element color = (Element)(colors.item(0));
        
        int red = Integer.valueOf(color.getAttribute("red")).intValue();
        int green = Integer.valueOf(color.getAttribute("green")).intValue();
        int blue = Integer.valueOf(color.getAttribute("blue")).intValue();
        
        return new Color(red, green, blue);
    } 
    
	public void recreateAllHostsCluster() {

		for (int i = 0; i < clusters.size(); i++)
		{
			Cluster c = clusters.get(i);
			if (c.getName().equalsIgnoreCase(Cluster.ALL_HOSTS_NAME)) 
			{
				clusters.remove(i);
				i--;
			}
		}
		
		Cluster all = new Cluster(Cluster.ALL_HOSTS_NAME);
		
		for (int i = 0; i < machines.size(); i++)
			all.addHost((Host)machines.get(i));
		
		if (machines.size() == 0)
			all.addHost(instance);

		clusters.add(0,all);
	}
	
	public void calculateAndSetHostLimits() throws CompileException {
		//
		// Set instance user limit to be allocated all users
		// plus modality count * 2 (2 extra thread per modality allowed
		// for modality management)
		//
		int instance_users = 0;
		for (int i = 0; i < modalities.size(); i++) 
		{
			Modality m = (Modality)modalities.get(i);
			instance_users += m.getCount();
		}
		instance.setMaxUserLimit(instance_users + (modalities.size() * 2));

		//
		// Set machines user limits to be 0, then add them all up
		//		
		for (int i = 0; i < machines.size(); i++) 
		{
			//
			// Allow each modality 2 users for group management
			//
			machines.get(i).setMaxUserLimit(modalities.size() * 2);
		}

		for (int i = 0; i < modalities.size(); i++) 
		{
			Modality m = (Modality)modalities.get(i);
			ArrayList<Pair> upc = m.calculateUsersPerCluster(clusters);

			//
			// Distribute this modality's requested users
			//

			int total_users = 0;
						
			for (int c = 0; c < upc.size(); c++) 
			{
				Pair p = upc.get(c);
				//
				// This task has "users" users in this cluster
				//
				Cluster cluster = (Cluster)p.first;
				Integer users = (Integer)p.last;

				ArrayList<Host> chosts = cluster.getHosts();				
				
				int u = users.intValue();
				int per_u = u / chosts.size();
				if (u % chosts.size() > 0)
					per_u++;

				for (int ch = 0; ch < chosts.size(); ch++)
				{
					Host host = (Host)chosts.get(ch);

					for (int mh = 0; mh < machines.size(); mh++)
					{
						
						Host machine = (Host) machines.get(mh);
						if (machine.getName().equalsIgnoreCase(host.getName()))
						{
							//ScapaPlugin.DBG.info("cluster "+cluster+" host "+host+" adding "+per_u+" users, currently = "+host.getMaxUserLimit());				
							machine.setMaxUserLimit(machine.getMaxUserLimit()+per_u);
						}
						
					}

				} 

				total_users += u;
				
			}

			int tmp = m.getCount() - total_users;
			if (tmp > 0)
				throw new CompileException("Task \""+m.getName()+"\" is underallocated by "+tmp+" users");
			else if (tmp < 0)
				throw new CompileException("Task \""+m.getName()+"\" is overallocated by "+(-tmp)+" users");
		}
	}

	public ArrayList<Cluster> getValidClustersIndex()
	{
		return valid_clusters;
	}

	public void buildValidClustersIndex() 
	{
		valid_clusters = new ArrayList<Cluster>();
		for (int i = 0; i < clusters.size(); i++) 
		{
			Cluster c = clusters.get(i);
			if (c.isValid()) 
				valid_clusters.add(c);
		}
	}

	public boolean createStppdb()
    {
    	return createSTPPDB;
    }
	
	public void setCreateStppdb(boolean b)
	{
		createSTPPDB = b;
	}
    
    public boolean storeCbeInStppdb()
    {
    	return storeCBELogMessagesInSTPPDB;
    }
    
    public boolean storeTimersInStppdb()
    {
    	return storeTimersInSTPPDB;
    }

    public void initialisationStarted(String methodDesc, int timeStamp) throws SCException
    {
    	stppdbHarness.initialisationStarted(methodDesc, timeStamp);
    }
    
    public void finalisationStarted(String methodDesc, int timeStamp) throws SCException
    {
    	stopCompleted = true;
    	
    	stppdbHarness.finalisationStarted(methodDesc, timeStamp);
    }

    public void finalisationFinished(String methodDesc, int timeStamp) throws SCException
    {
    	stppdbHarness.finalisationFinished(methodDesc, timeStamp);
    }
    
    /**
     * @return true if the Project is not currently running, in the broadest possible sense.
     */
    public boolean isRunning()
    {
       	return eventCoordinator != null ? eventCoordinator.isRunning() : false;
    }    
    
    /**
     * Add a message to the Message History
     */
    public synchronized void addMessage(String methodDesc, Message m) throws SCException
    {
        stppdbLogMessage(methodDesc, m);
    }
    
    /*
     * Returns false if the message is exclusively for the STPPDB, and has therefore been fully handled by this method.
     */
    public boolean stppdbLogMessage(String methodDesc, Message msg) throws SCException
    {
		boolean stppdbStdTimerProperty = false;
		
		if (msg instanceof AgentMessage)
		{
			AgentMessage agentMsg = (AgentMessage)msg;
			
			String temp = agentMsg.getErrorMessage();
			
			if (temp.startsWith("[info]"))
				temp = temp.substring(6).trim();
			else if (temp.startsWith("[debug]"))
				temp = temp.substring(9).trim();
			else if (temp.startsWith("[error]"))
				temp = temp.substring(7).trim();
				
	        if (temp.startsWith("STPPDB_STD_TIMER_PROPERTY") || temp.startsWith("STPPDB_TIMER_PROPERTY"))
	    	{
	        	boolean std = temp.startsWith("STPPDB_STD_TIMER_PROPERTY");
	        	
	    		try
				{
	    			temp = temp.substring(temp.indexOf(":") + 1);
	    			
	    			String propertyName = temp.substring(0, temp.indexOf(":"));
	    			String propertyValue = temp.substring(temp.indexOf(":") + 1);
	    			
	    			if (propertyName.length() > 0)
	    			{
	    				if (std)
	    					agentMsg.getModality().setEmitterStdTimerProperty(methodDesc, agentMsg.getID().intValue(), (int)agentMsg.getTime(), propertyName, propertyValue);
	    				else
	    					agentMsg.getModality().setEmitterTimerProperty(methodDesc, agentMsg.getID().intValue(), (int)agentMsg.getTime(), propertyName, propertyValue);
	    					
	    				stppdbStdTimerProperty = true;
	    			}
				}
	    		catch (Throwable t)
				{
	    			warning(getClass().getSimpleName() + "::stppdbLogMessage", "Unexpected exception setting emitter timer property in STPPDB", t);
				}
	    	}
	        
	        if (!stppdbStdTimerProperty)
	        	agentMsg.getModality().setEmitterMessage(methodDesc, agentMsg.getID().intValue(), (int)agentMsg.getTime(), agentMsg.getErrorMessage());
		}
		else if (msg instanceof APIFailureMessage) 
		{
		}
		else if (msg instanceof TestProgressMessage)
		{
			log(methodDesc, "printTestProgressMessage('" + msg.getErrorMessage() + "')");
		}
		else if (msg instanceof LoadMonitorMessage) 
		{
		}
		
		return !stppdbStdTimerProperty;
    }

    public void updateColors()
    {
   		uiHarness.updateColors();
    }
    
    public EventCoordinator getEventCoordinator()
    {
    	return eventCoordinator;
    }
    
	public void setEventCoordinator(EventCoordinator ec)
	{
		eventCoordinator = ec;
	}
	
    /**
     * Used to both initiate and terminate tracing.
     * Sends a request to the runtime engine to mark its profile
     */
    public void trace()
    {
    	String methodDesc = getClass().getSimpleName() + ".trace()";
    	
    	uiHarness.trace();
    	
	    //  The Project keeps its own boolean (tracing) marking whether or not
	    //	we are currently tracing. This value is only toggled when we receive
	    //	confirmation from the runtime engine

    	if (tracing)
		{
		    //Make a note to launch the Test Analysis Frame after this
		    //since we have one or more valid (finished) profiling sections
		    tracesCount++;
		    
		    // Turn tracing off
		    eventCoordinator.trace(methodDesc, -1);
		}
		else
		{
		    // Turn tracing on
		    eventCoordinator.trace(methodDesc, 1);
		}
    }
    
    /**
     * Entry point in the Project dealing with confirmation from the runtime
     * engine that tracing has been activated/deactivated.
     * @param b true if tracing has been activated, false if deactivated
     * @param point the tracing point count (managed by the runtime engine)
     * @param timeStamp the timestamp of the event received from the runtime engine
     */
    public void tracingUpdated(boolean b, int point, int timeStamp)
    {
        tracing = b;
        
        if (!tracing)
        	uiHarness.enableControls(true);	// Tracing has finished. Re-enable those GUI controls which were disabled during tracing
        

        /*  The ExecutionPanel's trace button itself is always enabled when tracing 
            is confirmed as either activated or deactivated because the trace button
            acts as a toggle button */
      	uiHarness.tracingUpdated(tracing, point, timeStamp);
    }    
    
    /**
     * Dirty stop the starter thread.
     * Used when user aborts the running test, or when the runtime
     * engine encounters a fatal error. In both these cases it is likely
     * that the starter thread has reached the end of its lifetime anyway
     * but this method just makes sure
     */
    @SuppressWarnings("deprecation")
	public void stopStarter()
    {
        if (starterThread != null)
        {
            starterThread.stop();
             
            starterThread = null;
        }    
    }  
    
    private void stopAllRuntimeThreads()
    {
    	uiHarness.stopGraphing();		// Stop the thread which controls periodic updates of the graphs and indicators
   	    
   	    for (int i=0; i<modalities.size(); i++)
   	    {
    		getModality(i).stopPadder();	// Stop the thread that pads out the metric history buffers with 'null' values
   	    	getModality(i).stage = Modality.EDIT;
   	    }    
      	    
   	    stopStarter();						// Stop the starter thread
          	
   	    stopConditionLogger();   	    			// Stop the thread which handles writing Load Monitor events to file
      	    
   	    uiHarness.trace(false, 0);	// Stop the thread which causes the current sample point count to flash on the toolbar
    }
    
    /**
     * Clean abort sends an abort request to the engine which should trigger an immediate but otherwise fairly
     * normal engine shutdown sequence.
     */
    public void cleanAbort(String methodDesc)
    {
        try
        {
        	addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(),"Clean abort!"));
        }
        catch (Throwable t)
        {
        	warning(methodDesc, "Failed to add abort message to test messages/log", t);
        }

        stppdbHarness.abort(methodDesc, estimatedEngineTime());

    	stopAllRuntimeThreads();
 
	    eventCoordinator.cleanAbort();
    }
    
    public void aborted(String methodDesc, long timestamp)
    {
    	stppdbHarness.abort(methodDesc, timestamp);
    	
    	for (int i=0; i<getModalities().size(); i++)
    		getModality(i).getStppdbHarness().abort(methodDesc, (int)timestamp);
    }
    
    public boolean isFinalising()
    {
    	return (stopRequested() && getEventCoordinator().processingNotifications);
    }
    
    public boolean isFinalised()
    {
    	return (stopRequested() && !getEventCoordinator().processingNotifications);
    }
    
    public boolean stopRequested()
    {
    	return runFinishedTimeStamp != null;
    }

    /**
     * This method reads the underlying .test file and configures the Project with the 
     * information contained therein
     */
    public void open(String methodDesc) throws ProjectFileParseException
    {
    	try
		{
    		open(methodDesc, new DocumentHelper().fetchDocumentFromXMLContainer(testFilePath, false));
		}
    	catch (DocumentHelperException e)
		{
    		throw new ProjectFileParseException(e.getMessage());
		}
    }
    
    public void open(String methodDesc, Document doc) throws ProjectFileParseException
    {
    	methodDesc += "::" + getClass().getSimpleName() + ".open";
        
    	try
        {
            Element docElement = doc.getDocumentElement();
            
            if (title == null || !titleSetExplicitly)
            	setTitle(docElement.getAttribute("name"));
            
            markCreationTime(methodDesc);

            String behaviourName = docElement.getAttribute("behaviour");

            if (!behaviourName.equals("Stresser"))
                throw new ProjectFileParseException("Unrecognised behaviour \"" + behaviourName + "\" in project file.");
            
            testSequentialPickerStartIndex = DocumentHelper.getDomNumericAttribute(docElement, "test_seq_picker", testSequentialPickerStartIndex);
            profilingEnabled = DocumentHelper.getDomBooleanAttribute(docElement, "profile", profilingEnabled);
            taskLevelErrorReporting = DocumentHelper.getDomBooleanAttribute(docElement, "taskLevelErrorReporting", taskLevelErrorReporting);
            
            createExecutionHistory = DocumentHelper.getDomBooleanAttribute(docElement, "createExecutionHistories", createExecutionHistory);
            createStatisticalExecution = DocumentHelper.getDomBooleanAttribute(docElement, "createStatisticalExecution", createStatisticalExecution);
            storeStatisticalTimers = DocumentHelper.getDomBooleanAttribute(docElement, "storeStatisticalTimers", storeStatisticalTimers);
            storeCBELogMessages = DocumentHelper.getDomBooleanAttribute(docElement, "storeCBELogMessages", storeCBELogMessages);
            createSTPPDB = DocumentHelper.getDomBooleanAttribute(docElement, "createStppdb", createSTPPDB);
            storeCBELogMessagesInSTPPDB = DocumentHelper.getDomBooleanAttribute(docElement, "storeCBELogMessagesStppdb", storeCBELogMessagesInSTPPDB);
            storeTimersInSTPPDB = DocumentHelper.getDomBooleanAttribute(docElement, "storeStatisticalTimersStppdb", storeTimersInSTPPDB);
            maxLogMessageSizeInSTPPDB = DocumentHelper.getDomNumericAttribute(docElement, "maxLogMessageSizeStppdb", maxLogMessageSizeInSTPPDB);
            
            createControllerSTPPDB = DocumentHelper.getDomBooleanAttribute(docElement, "controllerCreateStppdb", createControllerSTPPDB);
            storeCBELogMessagesInControllerSTPPDB = DocumentHelper.getDomBooleanAttribute(docElement, "controllerStoreCBELogMessagesStppdb", storeCBELogMessagesInControllerSTPPDB);
            storeTimersInControllerSTPPDB = DocumentHelper.getDomBooleanAttribute(docElement, "controllerStoreStatisticalTimersStppdb", storeTimersInControllerSTPPDB);
            maxLogMessageSizeInControllerSTPPDB = DocumentHelper.getDomNumericAttribute(docElement, "controllerMaxLogMessageSizeStppdb", maxLogMessageSizeInControllerSTPPDB);

            // Read the other elements
            NodeList nodeList = docElement.getChildNodes();
            int nodesCount = nodeList.getLength();

            for (int i=0; i<nodesCount; i++)
            {
                Element element = (Element)(nodeList.item(i));

                String tagName = element.getTagName();
                
                if (tagName.equals("instance"))
                    setInstance(new Host((Element)(element.getFirstChild()))); 
                else if (tagName.equals("machine"))
                    addMachine(new Host((Element)(element.getFirstChild()))); 
                else if (tagName.equals("multithreaded"))
                    multiThreaded = (new Boolean(element.getAttribute("on"))).booleanValue();
                else if (tagName.equals("email"))
                	defaultEmailConfig = new EmailConfiguration((Element)element);
                else if (tagName.equals("csv_results"))
                    setCsvProperties(element);
                else if (tagName.equals("htm_results"))
                    setHtmProperties(element);
                else if (tagName.equals("modality"))
                    addModality(methodDesc, element);
                /*else if (tagName.equals("macro"))
                    addMacro(element);*/
                else if (tagName.equals("colors"))
                    setColors(element);
                else if (tagName.equals("cluster"))
                    addCluster(new Cluster(element)); 
                else if (tagName.equals("mappings"))
                {
                	// Do nothing
                }
                else
                    throw new ProjectFileParseException("Unknown element type; \"" + tagName + "\" encountered in project file");
            }    
            
            checkClusterValidity();
		}
		catch (ProjectConfigurationException e) 
		{ 
			throw new ProjectFileParseException(e.getMessage()); 
		}
    }
    
    public void openPTD(String methodDesc) throws ProjectFileParseException
    {
    	try
		{
    		openPTD(methodDesc, new DocumentHelper().fetchDocumentFromXMLContainer(testFilePath, false));
		}
    	catch (DocumentHelperException e)
		{
    		throw new ProjectFileParseException(e.getMessage());
		}
    }

    public void openPTD(String methodDesc, Document doc) throws ProjectFileParseException
    {
    	methodDesc += "::" + getClass().getSimpleName() + ".openPTD";
    	
        try
        {
            Element docElement = doc.getDocumentElement();
            
            if (title == null || !titleSetExplicitly)
            	setTitle(docElement.getAttribute("name"));
            
            NodeList nodeList = docElement.getChildNodes();
            int nodesCount = nodeList.getLength();

            for (int i=0; i<nodesCount; i++)
            {
                Element element = (Element)(nodeList.item(i));

                String tagName = element.getTagName();
                
                if (tagName.equals("distribution"))
                {
                    NodeList distributionNodeList = element.getChildNodes();
                    int distNodesCount = distributionNodeList.getLength();
                    
                    for (int j=0; j<distNodesCount; j++)
                    {
                        Element distributionSubElement = (Element)(distributionNodeList.item(j));

                        String distributionTagName = distributionSubElement.getTagName();
                        
                        if (distributionTagName.equals("hosts"))
                        {
                        	multiThreaded = distributionSubElement.getAttribute("multiThreaded").equalsIgnoreCase("yes");
                        	
                        	NodeList hostsNodeList = distributionSubElement.getElementsByTagName("host");
                        	int hostsNodesCount = hostsNodeList.getLength();
                        	
                        	for (int k=0; k<hostsNodesCount; k++)
                        	{
                        		if (k==0)
                                    setInstance(new Host((Element)(hostsNodeList.item(k)))); 
                        		else
                        			addMachine(new Host((Element)(hostsNodeList.item(k))));
                        	}
                        }
                        else if (distributionTagName.equals("clusters"))
                        {
                        	NodeList clustersNodeList = distributionSubElement.getElementsByTagName("cluster");
                        	int clustersNodesCount = clustersNodeList.getLength();
                        	for (int k=0; k<clustersNodesCount; k++)
                        	{
                        		Element clusterElement = (Element)clustersNodeList.item(k);
                        		
                        		Cluster cluster = new Cluster(clusterElement.getAttribute("name"));
                        		
                        		NodeList hostnamesNodeList = clusterElement.getElementsByTagName("hostname");
                        		int hostnamesNodesCount = hostnamesNodeList.getLength();
                        		
                        		for (int l=0; l<hostnamesNodesCount; l++)
                        		{
                        			String hostname = DocumentHelper.getDomNodeValue((Element)hostnamesNodeList.item(l), "");
                        			
                        			if (hostname.length() > 0)
                        			{
                        				Host h = getMachine(hostname);
                        				
                        				if (h != null)
                        					cluster.addHost(h);
                        			}
                        		}
                        		
                        		addCluster(cluster);
                        	}
                        }
                    }
                }
                else if (tagName.equals("sequence") || tagName.equals("interactive"))
                {
                    NodeList sequenceNodeList = element.getChildNodes();
                    int sequencNodesCount = sequenceNodeList.getLength();
                    
                    for (int j=0; j<sequencNodesCount; j++)
                    {
                        Element sequenceElement = (Element)(sequenceNodeList.item(j));

                        String sequenceTagName = sequenceElement.getTagName();
                        
                        if (sequenceTagName.equals("configuration") || sequenceTagName.equals("sequence_configuration"))
                        {
                        	testSequentialPickerStartIndex = DocumentHelper.getDomNumericAttribute(sequenceElement, "test_seq_pick", testSequentialPickerStartIndex);

                        	initialisationConcurrency = DocumentHelper.getDomNumericAttribute(sequenceElement, "initialisationConcurrency", initialisationConcurrency);
                        	finalisationConcurrency = DocumentHelper.getDomNumericAttribute(sequenceElement, "finalisationConcurrency", finalisationConcurrency);

               	           	createStatisticalExecution = DocumentHelper.getDomBooleanAttribute(sequenceElement, "createStatisticalExecution", createStatisticalExecution);
                            storeStatisticalTimers = DocumentHelper.getDomBooleanAttribute(sequenceElement, "storeStatisticalTimers", storeStatisticalTimers);
                            storeCBELogMessages = DocumentHelper.getDomBooleanAttribute(sequenceElement, "storeCBELogMessages", storeCBELogMessages);
                            createSTPPDB = DocumentHelper.getDomBooleanAttribute(sequenceElement, "createSqliteDb", createSTPPDB);
                            storeCBELogMessagesInSTPPDB = DocumentHelper.getDomBooleanAttribute(sequenceElement, "storeCBELogMessagesStppdb", storeCBELogMessagesInSTPPDB);
                            storeTimersInSTPPDB = DocumentHelper.getDomBooleanAttribute(sequenceElement, "storeStatisticalTimersStppdb", storeTimersInSTPPDB);
                            maxLogMessageSizeInSTPPDB = DocumentHelper.getDomNumericAttribute(sequenceElement, "maxLogMessageSizeStppdb", maxLogMessageSizeInSTPPDB);
                            
                            createControllerSTPPDB = DocumentHelper.getDomBooleanAttribute(sequenceElement, "controllerCreateSqliteDb", createControllerSTPPDB);
                            storeCBELogMessagesInControllerSTPPDB = DocumentHelper.getDomBooleanAttribute(sequenceElement, "controllerStoreCBELogMessagesStppdb", storeCBELogMessagesInControllerSTPPDB);
                            storeTimersInControllerSTPPDB = DocumentHelper.getDomBooleanAttribute(sequenceElement, "controllerStoreStatisticalTimersStppdb", storeTimersInControllerSTPPDB);
                            maxLogMessageSizeInControllerSTPPDB = DocumentHelper.getDomNumericAttribute(sequenceElement, "controllerMaxLogMessageSizeStppdb", maxLogMessageSizeInControllerSTPPDB);
                            
                            // Read the other elements
                            NodeList configurationNodeList = sequenceElement.getChildNodes();
                            int configNodesCount = configurationNodeList.getLength(); 
                            for (int k=0; k<configNodesCount; k++)
                            {
                                Element configurationElement = (Element)(configurationNodeList.item(k));

                                String configurationTagName = configurationElement.getTagName();
                                
                                // Switch on the element type
                                if (configurationTagName.equals("state"))
                                {
                                	addModalityFromState(methodDesc, configurationElement);
                                }
                                else
                                {
                                    throw new ProjectFileParseException("Unknown element type; \"" + tagName + "\" encountered in project file");
                                }
                            }    
                        }
                        /*else if (sequenceTagName.equals("actions"))
                        {
                        	addMacro(new Macro(this, element, sequenceElement));
                        }*/
                    }
                }
            }

            checkClusterValidity();
		}
		catch (ProjectConfigurationException e) 
		{ 
			throw new ProjectFileParseException(e.getMessage()); 
		}
    }
    
    public abstract void addModality(String methodDesc, Element element) throws ProjectFileParseException;
    
    public abstract void addModalityFromState(String methodDesc, Element element) throws ProjectFileParseException;    
    
    public abstract void addModality(String methodDesc, String name, int count, int additional, int taskSeqPickerStartIndex, int initConcurrency, int finiConcurrency, String taskXML) throws ProjectFileParseException;
    
    public Document getDoc() throws IOException, DocumentHelperException
    {
        try
		{
	    	// Create a Document
	        DocumentHelper helper = new DocumentHelper();
	        Document doc = helper.blankDocument("project");
	    
	        // Save the document element
	        Element docElement = doc.getDocumentElement();

	        try
			{
	        	docElement.setAttribute("name", getTitle());
	        	docElement.setAttribute("startTime", "" + getTestRunCreationTime());
			}
	        catch (Throwable t){}
	        
	        docElement.setAttribute("behaviour", "Stresser");

	        docElement.setAttribute("test_seq_picker", String.valueOf(testSequentialPickerStartIndex));

	        docElement.setAttribute("profile", String.valueOf(profilingEnabled));
	        
	        docElement.setAttribute("taskLevelErrorReporting",String.valueOf(taskLevelErrorReporting));
	       
	        docElement.setAttribute("createExecutionHistories", String.valueOf(createExecutionHistory));
	        docElement.setAttribute("createStatisticalExecution", String.valueOf(createStatisticalExecution));
	        docElement.setAttribute("storeStatisticalTimers", String.valueOf(storeStatisticalTimers));
	        docElement.setAttribute("storeCBELogMessages", String.valueOf(storeCBELogMessages));
	        docElement.setAttribute("createStppdb", String.valueOf(createSTPPDB));
	        docElement.setAttribute("storeCBELogMessagesStppdb", String.valueOf(storeCBELogMessagesInSTPPDB));
	        docElement.setAttribute("storeStatisticalTimersStppdb", String.valueOf(storeTimersInSTPPDB));
	        docElement.setAttribute("maxLogMessageSizeStppdb", String.valueOf(maxLogMessageSizeInSTPPDB));
	        
	        docElement.setAttribute("controllerCreateStppdb", String.valueOf(createControllerSTPPDB));
	        docElement.setAttribute("controllerStoreCBELogMessagesStppdb", String.valueOf(storeCBELogMessagesInControllerSTPPDB));
	        docElement.setAttribute("controllerStoreStatisticalTimersStppdb", String.valueOf(storeTimersInControllerSTPPDB));
	        docElement.setAttribute("controllerMaxLogMessageSizeStppdb", String.valueOf(maxLogMessageSizeInControllerSTPPDB));
	
	
	        // Save the instance host
	        Element instanceElement = doc.createElement("instance");
	        docElement.appendChild(instanceElement);
	        instance.save(doc, instanceElement);
	        
	        // Save the machine hosts
	        for (int i=0; i<machines.size(); i++)
	        {
	            Element machineElement = doc.createElement("machine");
	            docElement.appendChild(machineElement);
	            getMachineAt(i).save(doc, machineElement);
	        }
	
			for (int i=0; i<clusters.size(); i++)
			{
				Cluster c = clusters.get(i);
			
				Element clusterElement = doc.createElement("cluster");
				clusterElement.setAttribute("name",c.getName());
				
				ArrayList<Host> hosts = c.getHosts();
				
				for (int h = 0; h < hosts.size(); h++)
				{
	                Host x = hosts.get(h);
	                x.save(doc, clusterElement);
				}
				
				docElement.appendChild(clusterElement);
				
			}
	        
	        // Save the multithreading status
	        Element multithreadElement = doc.createElement("multithreaded");
	        docElement.appendChild(multithreadElement);
	        multithreadElement.setAttribute("on", (new Boolean(multiThreaded)).toString());
	        
	        // Save the default email configuration
	        docElement.appendChild(defaultEmailConfig.save(doc));
	        
	        // Save the modalities
	        for (int i=0; i<modalities.size(); i++)
	            getModality(i).save(doc);
	        
	        // Save the macros
	        //for (Enumeration<Macro> e = macros.elements(); e.hasMoreElements();)
	        //    e.nextElement().save(doc);
	        
	        return doc;
		}
        catch (DocumentHelperException e)
		{
        	throw new IOException(e.getMessage());
		}
    }

    public void save() throws java.io.IOException
    {
    	if (testFilePath != null && testFilePath.length() > 0)
    	{
	        File tmp = new File(testFilePath);
	        
	        if (tmp.exists()) 
	        {
	            //if (DEBUG) ScapaPlugin.DBG.info("File already exists - not going to delete :)");
	            tmp.mkdirs();
	        }
	        else
	        {
	            tmp.mkdirs();
	            tmp.delete();
	        }
	        
	        try
			{
	        	new DocumentHelper().storeDocument(getDoc(), testFilePath);
			}
	        catch (DocumentHelperException e)
			{
	        	throw new IOException(e.getMessage());
			}
    	}
    }
    
    public boolean hasSufficientHosts(String methodDesc)
    {
        //
        // Check foreground simulaters and check that we have enough machines for them
        //
        int foreground_count = 0;
        int machines_count = machines.size();
        if (machines_count == 0) 
            machines_count = 1;
                    
        for (int i=0; i<modalities.size(); i++) 
        {
            Modality temp = getModality(i);
            if (temp.getForeground())
                foreground_count = foreground_count + temp.getCount();
        }

        if (machines_count < foreground_count) 
        {
        	String warning = "Not Enough Machines:\nyou need "+foreground_count+" separate machines to run this test, you only have "+machines_count;

            if (machines.size() > 0)
                warning = "Not Enough Machines:\nyou need "+foreground_count+" separate machines to run this test, you only have "+machines_count+"\n(instance host does not count when other machines are specified)";
            
            uiHarness.logAutoFailure(warning);            

            return false;
        }
        
        return true;
    }
    

    public abstract void run(String methodDesc);
    
    public boolean isInExecuteStage()
    {
    	if (!this.isFinalising())
	    	for (int i=0; i<getModalities().size(); i++)
	        {
	        	switch (getModality(i).getStage())
				{
	        		case Modality.EXECUTE:
	        			return true;
	        		default:
	        			break;
				}
	        }
        
        return false;
    }
    
    /**
     * Sets up the .csv results file properties of this Project based on the information
     * found in <code>element</code>
     * @param element a 'csv_results' DOM element
     */
    public void setCsvProperties(Element element)
    {
        csvSelected = (new Boolean(element.getAttribute("produce"))).booleanValue();
        
        csvOverwriteWarning = (new Boolean(element.getAttribute("debug"))).booleanValue();
        
        csvTimeStamp = (new Boolean(element.getAttribute("timeStamp"))).booleanValue();
        
        try
        {
            csvLocation = Utilities.fixPath(element.getElementsByTagName("file").item(0).getFirstChild().getNodeValue());
        }
        catch (NullPointerException e)
        {
            csvLocation = getFileWithExtension(".csv");
        }    
    }
    
    /**
     * Save the .csv results file properties of this Project. A 'csv_results' DOM element is
     * created and added to <code>doc</code>
     * @param doc the <code>Document</code> to which the newly created element should be added
     */
    Element saveCsvProperties(Document doc)
    {
        Element csvElement = doc.createElement("csv_results");
        
        csvElement.setAttribute("produce", String.valueOf(new Boolean(csvSelected)));
        
        csvElement.setAttribute("debug", String.valueOf(new Boolean(csvOverwriteWarning)));
        
        csvElement.setAttribute("timeStamp", String.valueOf(new Boolean(csvTimeStamp)));
        
        Element fileElement = doc.createElement("file");
        
        csvElement.appendChild(fileElement);
        
        fileElement.appendChild(doc.createTextNode(Utilities.fixPath(csvLocation)));
        
        return csvElement;
    }    
    
    /**
     * Get the full path name of the .csv format results file
     * @param raw if true the path name will be returned without a timestamp appended
     * to its base name
     * @return the full path name of the .csv format results file
     */
    public String getCsvLocation(boolean raw)
    {
        if (raw)
        {
            return csvLocation;
        }
        else
        {
            /* A timestamp is appended to the file base name if either the Project is
               explicitly configured so, or if the TestBench is running in unattended mode */
            if (csvTimeStamp)
            {
                String csvLocationPrefix = getCsvLocation(true);
                
                return csvLocationPrefix.substring(0, csvLocationPrefix.lastIndexOf(".")) + "_" + createLocationTimeStamp(runFinishedTimeStamp) + ".csv";
            }
            else
            {
                return csvLocation;
            }    
        }    
    }
    
    /**
     * Sets up the .htm results file properties of this Project based on the information
     * found in <code>element</code>
     * @param element a 'htm_results' DOM element
     */
    public void setHtmProperties(Element element)
    {
        htmSelected = (new Boolean(element.getAttribute("produce"))).booleanValue();
        
        htmOverwriteWarning = (new Boolean(element.getAttribute("debug"))).booleanValue();
        
        htmTimeStamp = (new Boolean(element.getAttribute("timeStamp"))).booleanValue();
        
        try
        {
            htmLocation = Utilities.fixPath(element.getElementsByTagName("file").item(0).getFirstChild().getNodeValue());
        }
        catch (NullPointerException e)
        {
            htmLocation = getFileWithExtension(".htm");
        }    
    }

    /**
     * Save the .htm results file properties of this Project. A 'htm_results' DOM element is
     * created and added to <code>doc</code>
     * @param doc the <code>Document</code> to which the newly created element should be added
     */
    Element saveHtmProperties(Document doc)
    {
        Element htmElement = doc.createElement("htm_results");
        
        htmElement.setAttribute("produce", String.valueOf(new Boolean(htmSelected)));
        
        htmElement.setAttribute("debug", String.valueOf(new Boolean(htmOverwriteWarning)));
        
        htmElement.setAttribute("timeStamp", String.valueOf(new Boolean(htmTimeStamp)));
        
        Element fileElement = doc.createElement("file");
        
        htmElement.appendChild(fileElement);
        
        fileElement.appendChild(doc.createTextNode(Utilities.fixPath(htmLocation)));
        
        return htmElement;
    }    
    

    /**
     * Get the full path name of the .htm format results file
     * @param raw if true the path name will be returned without a timestamp appended
     * to its base name
     * @return the full path name of the .htm format results file
     */
    public String getHtmLocation(boolean raw)
    {
        if (raw)
        {
            return htmLocation;
        }
        else
        {
            if (htmTimeStamp)
            {
                String htmLocation = getHtmLocation(true);
                
                return htmLocation.substring(0, htmLocation.lastIndexOf(".")) + "_" + createLocationTimeStamp(runFinishedTimeStamp) + ".htm";
            }
            else
            {
                return htmLocation;
            }    
        }    
    }
    
    /**
     * Convert a <code>GregorianCalendar</code> to a String
     * @param greg the GregorianCalendar to be converted
     * @return a String version of <code>greg</code>
     */
    String createLocationTimeStamp(GregorianCalendar greg)
    {
        if (greg == null)
            greg = new GregorianCalendar();
        
        String year = String.valueOf(greg.get(Calendar.YEAR));
        
        String month = String.valueOf(greg.get(Calendar.MONTH) + 1);
        if (month.length() == 1) month = "0" + month;
        
        String day = String.valueOf(greg.get(Calendar.DAY_OF_MONTH));
        if (day.length() == 1) day = "0" + day;
        
        String hour = String.valueOf(greg.get(Calendar.HOUR_OF_DAY));
        if (hour.length() == 1) hour = "0" + hour;
        
        String min = String.valueOf(greg.get(Calendar.MINUTE));
        if (min.length() == 1) min = "0" + min;
        
        String sec = String.valueOf(greg.get(Calendar.SECOND));
        if (sec.length() == 1) sec = "0" + sec;
        
        return year + "-" + month + "-" + day + "_" + hour + "-" + min + "-" + sec;
    }  
    
	String getScriptRefName(String oname) 
	{
		String name = getTitle();
		int dot = name.lastIndexOf(".");
		name = name.substring(0,dot);
		return name+ "__" + oname;
	}

    /**
     * Pause the running test
     */
    public void pause() throws SCException
    {
    	uiHarness.pause();
    	
        paused = true;
        
        for (int i=0; i<modalities.size(); i++)
            getModality(i).pause();
    }
    
    /**
     * Un-pause the running test
     */
    public void restart() throws SCException
    {
    	uiHarness.restart();
    	
        paused = false;
        
        for (int i=0; i<modalities.size(); i++)
            getModality(i).restart();
    }
    
    /**
     * Cleanly stop the Project run without user confirmation.
     * Used when a playing macro has completed, or when all virtual
     * users fail to initialise
     */
    public void unconfirmedStop(String methodDesc, long timeStamp) throws SCException
    {
    	methodDesc += "::" + getClass().getSimpleName() + ".unconfirmedStop()";
    	
    	runFinishedTimeStamp = new GregorianCalendar();
    	
    	//eventCoordinator.stop(methodDesc);
    	
    	eventCoordinator.synchronisedControl(methodDesc, eventCoordinator.getSampleVariableID(), 0, null);
    	
    	uiHarness.stop();
    	
    	stppdbHarness.stop(methodDesc, timeStamp == 0 ? estimatedEngineTime() : timeStamp);
    }
    
    /**
     * Cleanly stop the running test
     */
    public void stop(String methodDesc, boolean legacyMode) throws SCException
    { 
    	methodDesc += "::" + getClass().getSimpleName() + ".stop(" + (legacyMode?"legacyMode":"") + ")";
    	
    	verbose(methodDesc, "Test-Stop requested");
    	
    	uiHarness.stop();	// Configure the executePanel to reflect state
    	
    	stopRequested = true;
    	
    	for (int i=0; i<modalities.size(); i++)
    		getModality(i).getRamper().stop(methodDesc);
    	
        eventCoordinator.synchronisedControl(methodDesc, eventCoordinator.getSampleVariableID(), 0, null);
        
        log(methodDesc, "Test-Stop initiated");
        
        requestStop(methodDesc, estimatedEngineTime(), legacyMode);
    }  
    
    public void requestStop(String methodDesc, long timeStamp, boolean legacyMode) throws SCException
    {
    	uiHarness.showControls(false);
    	
        runFinishedTimeStamp = new GregorianCalendar();
        
        uiHarness.setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));
        
        stppdbHarness.stop(methodDesc, timeStamp);
        
        if (!legacyMode)	// In legacy mode we rely on the Scapa3 UI to requestStop the Modalities, otherwise we have to do it here ourselves
        {
	        for (int i=0; i<getModalities().size(); i++)
	        {
	        	Modality m = getModality(i);
	            m.requestStop(methodDesc + "::" + m.getClass().getSimpleName() + "(" + m.getNiceName() + ")", (int)timeStamp);
	        }
        }
    }
    
	public void shutdown()
	{
        for (int i=0; i<modalities.size(); i++)
            getModality(i).shutdown();
	}
	
	public synchronized boolean isSegmentStarted(String name, String type, int componentId)
	{
		for (int i=0; i<segments.size(); i++)
			if (segments.get(i).matches(name, type, componentId))
				return !segments.get(i).isFinished();
		return false;
	}
	
	public synchronized void startSegment(String methodDesc, String name, String type, int priority, int manual, int stable, int runId, int componentId, long timestamp, int runCount, int failCount) throws SCException
	{
		int sectionTypeId = isInExecuteStage() ? stppdbHarness.getExecuteSectionTypeId() : (isFinalising() ? stppdbHarness.getFinalisationSectionTypeId() : stppdbHarness.getInitialisationSectionTypeId());
		
		if (!isSegmentStarted(name, type, componentId))
		{
			int segmentId = stppdbHarness.startSegment(methodDesc, sectionTypeId, name, type, priority, manual, stable, runId, componentId, 0, timestamp);
			
			if (segmentId > 0)
				segments.add(new Segment(segmentId, type, componentId, name, (int)timestamp, runCount, failCount));
		}
	}
	
	public synchronized void finishSegment(String methodDesc, String name, String type, int priority, int runId, int componentId, long timestamp, int runCount, int failCount) throws SCException
	{
		if (isSegmentStarted(name, type, componentId))
		{
			Segment seg = null;
			
			for (int i=0; i<segments.size() && seg == null; i++)
				if (segments.get(i).matches(name, type, componentId))
				{
					seg = segments.get(i);
					seg.finish((int)timestamp, runCount, failCount);
					
					stppdbHarness.finishSegment(methodDesc, seg.id, timestamp, seg.getRunCount(), seg.getFailCount());
				}
			
			if (seg != null)
				segments.remove(seg);
		}
	}
	
	public synchronized int addTelegrafWriter(String config, int period) throws SCException
	{
		TelegrafWriter writer = new TelegrafWriter(this, config, period);
		int id = telegrafWriters.size()+1;
		telegrafWriters.put(new Integer(id), writer);
		
		if (isRunning())
		{
			writer.cacheStandardRunTags();

			if (telegrafHarness != null)
				telegrafHarness.refreshExcludedModalities();
		}
		
		return id;
	}
	
	public TelegrafWriter getTelegrafWriter(int id) throws SCException
	{
		TelegrafWriter writer = telegrafWriters.get(new Integer(id));
		
		if (writer != null)
			return writer;
		else
    		throw new SCException(SCProtocol.USEAGE_ERR, "TelegrafWriter ID:[" + id + "] not found");
	}
	
	public void excludeComponentFromTelegrafWriter(int id, String componentName, boolean exclude) throws SCException
	{
		Modality modality = getModality(componentName);
		
		if (modality != null)
		{
			getTelegrafWriter(id).excludeComponent(modality.getIdent(), exclude);
			
			if (isRunning() && telegrafHarness != null)
				telegrafHarness.refreshExcludedModalities();
		}
	}

	public void toggleTelegrafWriter(int id, boolean on) throws SCException
	{
		getTelegrafWriter(id).setOn(on);
	}
	
	public void setTagOnTelegrafWriter(int id, String tagName, String tagValue) throws SCException
	{
		getTelegrafWriter(id).setTag(tagName, tagValue);
	}
	
	public void toggleTagOntelegrafWriter(int id, String tagName, boolean exclude) throws SCException
	{
		getTelegrafWriter(id).excludeTag(tagName, exclude);
	}

	public void removeTelegrafWriter(int id) throws SCException
	{
		getTelegrafWriter(id).stop();
		telegrafWriters.remove(new Integer(id));
	}

	public ArrayList<TelegrafWriter> getModalityTelegrafWriters(Modality modality)
	{
		ArrayList<TelegrafWriter> modalityWriters = new ArrayList<TelegrafWriter>();
		Enumeration<TelegrafWriter> allWriters = telegrafWriters.elements();
		TelegrafWriter writer;
		while (allWriters.hasMoreElements())
			if (!(writer = allWriters.nextElement()).isComponentExcluded(modality.getIdent()))
				modalityWriters.add(writer);
		
		return modalityWriters;
	}
	
	/**
     * Convert milliseconds to seconds
     * @param millis the value in milliseconds to be converted
     * @return the corresponding value in seconds
     */
    public static float millis2Secs(int millis)
    {
        return (float)millis/1000;
    }

    /**
     * Convert milliseconds to minutes
     * @param millis the value in milliseconds to be converted
     * @return the corresponding value in minutes
     */
    public static float millis2Mins(int millis)
    {
        return (float)millis/60000;
    }
    
    /**
     * Convert a period in milliseconds to throughput expressed in tasks/sec
     * @param millis the value in milliseconds to be converted
     * @return the corresponding throughput value in tasks/sec
     */
    public static float millis2ThroughputPerSecond(int millis)
    {
        if (millis == 0 || millis == Integer.MAX_VALUE)
        {
            return 0.0f;
        }    
        return 1000/(float)millis;
    }
    
    /**
     * Convert a period in milliseconds to throughput expressed in tasks/min
     * @param millis the value in milliseconds to be converted
     * @return the corresponding throughput value in tasks/min
     */
    public static float millis2ThroughputPerMinute(int millis)
    {
        if (millis == 0 || millis == Integer.MAX_VALUE)
        {
            return 0.0f;
        }    
        return 60000/(float)millis;
    }    

    /**
     * Convert a period in milliseconds to throughput expressed in tasks/hour
     * @param millis the value in milliseconds to be converted
     * @return the corresponding throughput value in tasks/hour
     */
    public static float millis2ThroughputPerHour(int millis)
    {
        if (millis == 0 || millis == Integer.MAX_VALUE)
        {
            return 0.0f;
        }    
        return 3600000/(float)millis;
    }    
    
    /**
     * Convert seconds to milliseconds
     * @param secs the value in seconds to be converted
     * @return the corresponding value in milliseconds
     */
    public static int secs2Millis(float secs)
    {
        return Math.round(secs * 1000f);
    }
    
    /**
     * Convert minutes to milliseconds
     * @param mins the value in minutes to be converted
     * @return the corresponding value in milliseconds
     */
    public static int mins2Millis(float mins)
    {
        return Math.round(mins * 60000f);
    }

    /**
     * Convert throughput in tasks/sec to a period in milliseconds
     * @param throughput in tasks/sec to be converted
     * @return the corresponding period value in milliseconds
     */
    public static int throughputPerSecond2Millis(float throughput)
    {
        return throughput < 1000f ? Math.round(1000f/throughput) : 1;
    }
    
    /**
     * Convert throughput in tasks/min to a period in milliseconds
     * @param throughput in tasks/min to be converted
     * @return the corresponding period value in milliseconds
     */
    public static int throughputPerMinute2Millis(float throughput)
    {
        return throughput < 60000f ? Math.round(60000f/throughput) : 1;
    }    

    /**
     * Convert throughput in tasks/hour to a period in milliseconds
     * @param throughput in tasks/hour to be converted
     * @return the corresponding period value in milliseconds
     */
    public static int throughputPerHour2Millis(float throughput)
    {
        return throughput < 3600000f ? Math.round(3600000f/throughput) : 1;
    }
    
    public Logger getLogger()
    {
    	return uiHarness.getLogger();
    }
    
	public void log(String methodDescription, String msg) 
	{
		if (uiHarness != null)
			uiHarness.log(methodDescription, msg);
		else
			new BaseFormattedLogger().log(methodDescription, msg);
	}

	public void error(String methodDescription, String msg)
	{
		if (uiHarness != null)
			uiHarness.error(methodDescription, msg);
		else
			new BaseFormattedLogger().log(methodDescription, msg);
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
		if (uiHarness != null)
			uiHarness.error(methodDescription, msg, t);
		else
			new BaseFormattedLogger().log(methodDescription, msg);
	}

	public void warning(String methodDescription, String msg) 
	{
		if (uiHarness != null)
			uiHarness.warning(methodDescription, msg);
		else
			new BaseFormattedLogger().warning(methodDescription, msg);
	}

	public void warning(String methodDescription, String msg, Throwable t) 
	{
		if (uiHarness != null)
			uiHarness.warning(methodDescription, msg, t);
		else
			new BaseFormattedLogger().warning(methodDescription, msg, t);
	}

	public void verbose(String methodDescription, String msg) 
	{
		if (uiHarness != null)
			uiHarness.verbose(methodDescription, msg);
		else
			new BaseFormattedLogger().verbose(methodDescription, msg);
	}

	public void verbose(String methodDescription, String msg, Throwable t) 
	{
		if (uiHarness != null)
			uiHarness.verbose(methodDescription, msg, t);
		else
			new BaseFormattedLogger().verbose(methodDescription, msg, t);
	}
	
	public void debug(String methodDescription, String msg) 
	{
		if (uiHarness != null)
			uiHarness.debug(methodDescription, msg);
		else
			new BaseFormattedLogger().debug(methodDescription, msg);
	}

	public void debug(String methodDescription, String msg, Throwable t) 
	{
		if (uiHarness != null)
			uiHarness.debug(methodDescription, msg, t);
		else
			new BaseFormattedLogger().debug(methodDescription, msg, t);
	}

	public void setLogLevel(int logLevel) 
	{
		if (uiHarness != null)
			uiHarness.setLogLevel(logLevel);
	}

	public int getLogLevel() 
	{ 
		if (uiHarness != null)
			return uiHarness.getLogLevel();
		else
			return new BaseFormattedLogger().getLogLevel();
	}
	
	public void tlog(String methodDescription, String msg, int type) 
	{
		if (uiHarness != null)
			uiHarness.tlog(methodDescription, msg, type);
		else
			new BaseFormattedLogger().tlog(methodDescription, msg, type);
	}
	
	public void flog(String methodDescription, String msg) 
	{
		if (uiHarness != null)
			uiHarness.flog(methodDescription, msg);
		else
			new BaseFormattedLogger().flog(methodDescription, msg);
	}

	/**
     * @return true if this Project is equivalent (has the same state) as <code>p</code>
     * @param p the Project submitted for comparison
     */
    public boolean equals(Object o) 
    { 
        if (o == null) 
            return false;
        
        if (!(o instanceof ScapaTest))
        	return false;
        
        ScapaTest candidate = (ScapaTest)o;
         
        if (!instance.equals(candidate.getInstance())) 
            return false; 
 
        Host [] m = getMachines(); 
        Host [] mp = candidate.getMachines(); 
 
        if (m.length != mp.length) 
            return false; 
         
        for (int i=0; i<m.length; i++) 
            if (!m[i].equals(mp[i])) 
                return false; 
 
        if (candidate.multiThreaded != multiThreaded) 
            return false; 

        if (candidate.profilingEnabled != profilingEnabled) 
            return false; 
        
        if (candidate.csvSelected != csvSelected)
            return false;
        
        if (!(candidate.getCsvLocation(true).equals(csvLocation)))
            return false;
        
        if (candidate.csvOverwriteWarning != csvOverwriteWarning)
            return false;

        if (candidate.csvTimeStamp != csvTimeStamp)
            return false;
         
        if (candidate.htmSelected != htmSelected)
            return false;
        
        if (!(candidate.getHtmLocation(true).equals(htmLocation)))
            return false;
        
        if (candidate.taskLevelErrorReporting != taskLevelErrorReporting)
            return false;   

        if (candidate.htmOverwriteWarning != htmOverwriteWarning)
            return false;

        if (candidate.htmTimeStamp != htmTimeStamp)
            return false;

        if (candidate.testSequentialPickerStartIndex != testSequentialPickerStartIndex)
            return false;

        if (modalities.size() != candidate.getModalities().size())
            return false;

        for (int i=0; i<modalities.size(); i++)
            if (!(getModality(i).equals(candidate.getModality(i))))
                return false;
        
        //if (macros.size() != p.getMacros().size())
        //    return false;
        
        //for (Enumeration<Macro> e = macros.elements(); e.hasMoreElements();)
        //    if (p.getMacros().get(e.nextElement().getName()) == null)
        //        return false;

		ArrayList<Cluster> other_clusters = candidate.getClusters();
		if (other_clusters.size() != clusters.size())
			return false;
		try 
		{
			for (int i = 0; i < clusters.size(); i++)
				if (!clusters.get(i).equals(other_clusters.get(i)))
					return false;
		}
		catch (Exception e)
		{
			return false;
		}
        
        return true; 
    }
}
