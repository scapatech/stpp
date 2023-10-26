package com.scapatech.controller.testruntimemodel;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.SystemColor;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.executionhistory.ExecutionHistoryModalityHarness;
import com.scapatech.controller.dataservice.perfmon.PerfmonModalityHarness;
import com.scapatech.controller.dataservice.perfmon.PerfmonTestHarness;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbModalityHarness;
import com.scapatech.controller.dataservice.stppdb.StppdbTestHarness;
import com.scapatech.controller.dataservice.telegraf.TelegrafModalityHarness;
import com.scapatech.controller.dataservice.telegraf.TelegrafTestHarness;
import com.scapatech.controller.testruntimemodel.conditions.Condition;
import com.scapatech.controller.testruntimemodel.conditions.ConditionEvent;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.iface.IModalityHarness;
import com.scapatech.controller.testruntimemodel.macros.Macro;
import com.scapatech.controller.testruntimemodel.messages.TestProgressMessage;
import com.scapatech.controller.testruntimemodel.timers.SSTimerManager;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Pair;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;
import com.scapatech.utils.slider.Slider;

public abstract class Modality implements Logger
{
    public static final boolean DEBUG_FAKETASK = false;
    public static final boolean DEBUG_PERFMON = false;
    
    static ThreadGroup paddergroup = new ThreadGroup("Modality Padder Thread Group");

    /**
     * Compilation (and runtime) constants 
     */
    public static final int ENVIRONMENT = 0;
    public static final int CONSTANTS = 1;
    public static final int VARIABLES = 2;
	public static final int INITIALISE = 3;
    public static final int EXECUTE = 4;
    public static final int FINALISE = 5;
    public static final int EDIT = 6;


    /**
     * Each driving metric mode (PERIOD_MODE or NUMBER_MODE) has a separate value which
     * represents zero load, or 'quiet'. They are max int (2nd array member) in PERIOD_MODE
     * and zero (3rd array member) in NUMBER_MODE. These constants are stored in this array
     * simply as a programming convenience. Note the first member of the array is just a
     * placeholder which allows the numerical values of PERIOD_MODE and NUMBER_MODE to match
     * their corresponding indices in this array.
     */
    public static final int STOP_MODE = 0;
    public static final int PERIOD_MODE = 1;
    public static final int NUMBER_MODE = 2;
    public static final int [] quiet = {0, java.lang.Integer.MAX_VALUE, 0};
    
    public static final int UNDEFINED = Integer.MIN_VALUE;
    
	/**
     * Throughput modes. Literal values are significant as they are used as array indices into other data structures.
     */
    public static final int TASKS_PER_SECOND = 0;
    public static final int TASKS_PER_MINUTE = 1;
    public static final int TASKS_PER_HOUR = 2;

    public static final String [] throughputUnitDescriptions = {"tasks/sec", "tasks/min", "tasks/hr"};
    protected int throughputUnits = TASKS_PER_SECOND;

	
    /**
	 * Metric identifiers. Literal values are significant as they are used as array indices into other data structures.
	 */
    public static final int USERCOUNT = 0;
    public static final int THROUGHPUT = 1;
    public static final int FAILS = 2;
    public static final int RESPONSE_TIME = 3;
    public static final int THINK = 4;
    
    public static String [] metricNames = {"Active Tasks", "Task Rate", "Fail Rate", "Task Time", "Task Wait Time"};
    protected String [] metricUnits = {"", throughputUnitDescriptions[throughputUnits], "tasks/sec", "secs", "secs"};
    public static final String [] metricXMLNames = {"USERCOUNT", "THROUGHPUT", "FAILS", "TIME", "THINK"};
    protected static int [] metricScales = {0, 2, 2, 2, 2};				// The maximum number of decimal points which should be displayed for each of the metrics
    protected static Color [] metricColors = {Color.blue, Color.green.darker(), Color.red, Color.black, Color.black};
    protected boolean [] traceVisible = {true, true, true, true, true};	// The visibility of each of the metrics (currently not used)
    protected int [] averagePeriods = {0, 0, 0, 0, 0};					// The averaging periods applied to each to the metrics. Default is zero which means automatic averaging, i.e. the averaging period is the tick width on the elapsed time scale
    
    /**
     * Metric scales
     */
    protected double [] scaleMins = {0, 0, 0, 0};
    protected double [] scaleMaxs = {10, 10, 10, 10000};
    protected double [] scaleLimits = {1000000, 10000, 10000, 36000000};
    protected boolean [] scaleMaxLocks = {false, false, false, false};
    protected boolean [] scaleMinLocks = {true, true, true, true};

    ScapaTest test;
    
    /** the start value of the task sequential picker */
	protected int taskSequentialPickerValue = 0;
	
    //Whether this modality contains calls to foreground agents
    public boolean foreground = false;

    /**
     * The name of this modality (the file base name of the underlying .task file
     */
    protected String name;

    /**
     * The nice (human recognisable) name of this modality (the file base name of the underlying .task file
     */
    protected String nicename;

	/**
	 * The name of this testcase (the testcase name assigned in hyades)
	 */
    protected String testcaseName;

    /**
     * The full path name of the underlying .task file
     */
    protected String file;

	/**
	 * The xml document contained in the 'resource' property of the Hyades Behaviour
	 */
    String behaviour;
    
    /**
     * The value of the 'name' attribute of the application element of the application.xml file which
     * describes the environment (application connector) on which the underlying .task file is based.
     */
    protected String environment = "Unknown";

    /**
     * The value of the 'image' attribute of the application element of the application.xml file which
     * describes the environment (application connector) on which the underlying .task file is based.
     */
    protected String applicationImage;

    /**
     * The content of the 'describe' element of the application.xml file which describes the
     * environment (application connector) on which the underlying .task file is based.
     */
    protected String applicationDescription;

    /**
     * The total amount of think time (wait time) in the execute block of the underlying
     * .task file
     */
    protected int capturedThinkTime;

    /**
     * The current, user-specified population size (default is 1)
     */
    protected int count = 1;

    /**
     * The current, user-specified artificial population size (default is 1)
     */
    protected int artificial_count = 0;

	/**
	 * Whether to use an artificial limit (default is NO, false)
	 */
    protected boolean use_artificial_limit = false;

    /**
     * The current think time (wait time)
     */
    protected int thinkTime;
    
    protected String encryptor;
    
    protected boolean needsDecrypted = false;

    /**
     * Whether or not the main GUI component (ModalityPanel) associated with this modality is
     * currently maximized
     */
    protected boolean maximized = true;
    
	/**
	 * The autoresonate value, default = 0 (resonates with no additional simulated wait)
	 */
    protected int autoresonate = 0;

	/**
	 * The bandwidth throttle value, default = 0 (no additional simulated wait)
	 */
    protected int bandwidth = 0;

	/**
	 * The percentage of timers to trace 
	 */
    protected int timer_cutoff = 100;

	/**
	 * The wait time multiplier value, default = 1 
	 */
    protected double scriptWaitMultiplier = 1;

	/**
	 * Any connector level sleep time to be added to the wait time graph 
	 */
    protected Hashtable<Integer, Integer> sleepTimeAdditions = new Hashtable<Integer, Integer>();

    /**
     * The identifier of the highest level runtime engine object (a 'spawn' object) associated
     * with this modality at runtime
     */
    protected int ident;

    /**
     * The identifier of the 2nd highest level runtime engine object (a 'group agent' object)
     * associated with this modality at runtime
     */
    protected int groupAgentID;

    /**
     * The identifier of the runtime engine variable object which controls the mode (driving
     * metric) of this modality at runtime
     */
    protected int modeVariableID;

    /**
     * The identifier of the runtime engine variable object which controls the value of the
     * driving metric of this modality at runtime
     */
    protected int cntlVariableID;

	/**
	 * Integer data to be passed right through to the connector with every call
	 */
    protected int autoresonateVariableID;

	/**
	 * Integer data to be passed right through to the connector with every call
	 */
    protected int bandwidthVariableID;

	/**
	 * Integer data to be passed right through to the connector with every call
	 */
    protected int wait_multVariableID;

    /**
     * The identifier of the runtime engine variable object which controls the value of the
     * think time (wait time) of this modality at runtime
     */
    protected int thinkVariableID;
    
    protected int maintainVariableID;
    protected int lastResponseTimeVariableID;
    protected int usersRunningVariableID;

    /**
     * The identifier of the runtime engine variable object which controls the time in between
     * ramping
     */
    protected int rampWaitVariableID;
    protected int rampMultVariableID;
    
    Hashtable<Integer, String> variableSymbolsMap = new Hashtable<Integer, String>();

    // if we are NOT polling, we store a value of -1 in the ramp_wait variable
    //boolean polling = false;

    /**
     * At runtime each virtual user (aka emitter agent) associated with this modality has a
     * corresponding Emitter object created and managed by this modality using the emitters
     * hashtable. It is keyed using the runtime engine object identifier of that agent
     */
    protected Hashtable<Integer, Emitter> emitters;

    /**
     * The number of currently active tasks at runtime
     */
    protected int activeTasks;
    
    protected long latestResponseTimeStamp;
    protected int latestResponseTime = -1;
    protected int latestWaitTime;
    protected int latestFailsCount;

    /**
     * The collection of Load Monitors (Conditions) associated with this modality are stored
     * in vectors. One vector for each metric. Hence we have an array (size 4) of vectors to
     * store Load Monitors
     */
    @SuppressWarnings("unchecked")
	protected Vector<Condition> [] conditions = (Vector<Condition>[])new Vector[4];

    /**
     * The current mode (which driving metric is being used)
     */
    protected int mode = NUMBER_MODE;

    protected int cntl = 0;
    
    int lastRequestedCntlPeriod = -1;
    
    protected int pausedCntl;
    protected int pausedMode;
    
    /**
     * At any given moment the modality may be in one of 4 stages; EDIT, or one of the 3 runtime
     * stages (INITIALISE, EXECUTE, or FINALISE)
     */
    public int stage = EDIT;

    /**
     * The number of virtual users who have successfully initialised so far during runtime
     * initialisation
     */
    protected int initialiseSuccessCount;

    /**
     * The number of virtual users who have failed to initialise so far during runtime
     * initialisation
     */
    protected int initialiseFailsCount;

    /**
     * The number of virtual users who have successfully finitialised so far during runtime
     * finitialisation
     */
    protected int finitialiseSuccessCount;

    /**
     * The number of virtual users who have failed to finitialise so far during runtime
     * finitialisation
     */
    protected int finitialiseFailsCount;
    
    /**
     * The number of virtual user failures across all Main-Loop iterations
     */
    protected int mainLoopFailsCount;
    
    
    /**
     * Whether of not this modality has experienced a total initialisation failure at runtime
     */
    protected boolean initialisationFailed;

    /**
     * Whether of not this modality is in the process of toggling its driving metric at runtime
     */
    protected  boolean toggling;

    
    protected long initRun = 0;
    protected long finRun = 0;
    protected long runCount = 0;

    /**
     * The set of tokens within the stresser.sea template file which will be substituted by
     * Modality specific values at compile time
     */
    public static final String [] substitutables = {"__G",
                                                    "__G_COUNT",
                                                    "__G_MODE",
                                                    "__G_THINK",
                                                    "__G_PLACEMENT",
                                                    "__G_PLACEMENT_VISIBLE",
                                                    "__G_FOREGROUND",
                                                    "__G_RAMP",
                                                    "__G_RAMPMULT",
                                                    "__G_CLUSTER_COUNT",
                                                    "__G_CLUSTERS_CONFIG",
                                                    "__G_AUTORESONATE",
                                                    "__G_BANDWIDTH",
                                                    "__G_WAIT_MULTIPLIER",
                                                    "__G_ARTIFICIAL_USER_LIMIT",
                                                    "__G_TIMER_REPORT_CUTOFF",
                                                    "__G_TASK_SEQ_PICKER",
                                                    "__G_NICENAME" };

    /**
     * The Modality specific values which will replace the
     * <code>substitutables</code> at compile time
     */
    protected String [] values = new String [18];

    /**
     * At compile time the underlying .task file is converted into a set of 6 .sea fragments
     * (ENVIRONMENT, CONSTANTS, VARIABLES, INITIALISE, EXECUTE, and FINALISE) by the XMLHolder.
     * See the <code>compile()</code> method in the <code>Project</code> class for more details.
     */
    protected String [] components = new String [6];

        /**
         * At compile time the .sea code generated for each modality is grown in a buffer until such time
         * as modality level complilation is complete at which point the buffer is flushed into the .sea
         * file for the Project as a whole
         */
    protected StringBuffer compilationBuffer = new StringBuffer();

    /**
     * At compile time (when growing the compilation buffer) all tokens will
     * be separated by a space character unless <code>startLine</code> is true
     * i.e. unless the token is the first on a new line
     */
    protected boolean startLine = true;

    /**
     * A thread which executes the <code>Padder</code> code. At runtime the Padder, in the absence of events
     * from the runtime engine, periodically propogates dummy events into the metric history buffers.
     */
    protected Thread padderThread;

    /**
     * A boolean which controls continued execution of the <code>padderThread</code>.
     * Setting this value to false causes clean termination of the <code>padderThread</code>.
     */
    protected boolean padding;

    /**
     * The timeStamp for the dummy events generated by the <code>Padder</code>
     */
    protected long padderTimeStamp;

    /**
     * Each cycle of the padder may be usurped by real events from the runtime engine, in which case
     * there is no need to generate a dummy event for that cycle. This boolean controls this
     * situation
     */
    protected boolean usurped;
    
    //protected boolean autoresonates;
    
    protected boolean isBroken = false;
    
    public int agent_number = 1;

	public HashMap<String, Number> user_placement = new HashMap<String, Number>();

	public ArrayList<Pair> users_per_cluster = new ArrayList<Pair>();
	
    /**
     * This object retains a memory of the modality's general state (population size, driving metric, etc)
     * because each macro has its own version of this state which replaces the general state when that
     * macro is invoked. In this way the general state can be re-instated when the macro is finished
     */
    protected StateBackup stateBackup = new StateBackup();
    
    protected Ramper ramper;	// The Ramper object which controls active tasks ramping at runtime
    
    protected EventCoordinator eCoor;
    
    protected Condition activeCondition;	// The Load Monitor (Condition) currently being edited by the user
    
    protected SSTimerManager timerManager;
    
    protected ArrayList<String> scriptNamesList = new ArrayList<String>();	// The set of all unique script names (across all Emitters).
    
    protected IModalityHarness harness;
    
    protected ExecutionHistoryModalityHarness executionHistoryHarness;
    
    protected PerfmonModalityHarness perfmonHarness;
    
    protected StppdbModalityHarness stppdbHarness;
    
    protected TelegrafModalityHarness telegrafHarness;
    
    /**
     * The greek alphabet used as the basis for automatic naming of Load Monitors
     */
    public static final String [] greek = {"Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta", "Eta", "Theta", "Iota", "Kappa", "Lamda", "Mu", "Nu", "Xi", "Omikron", "Pi", "Rho", "Sigma", "Tau", "Upsilon", "Phi", "Chi", "Psi", "Omega"};

    /**
     * 2D array of booleans which keeps track of which automatic Load Monitor names have been used.
     * Each of the 24 names may be used once per metric, of which there are 4 (not counting the
     * think time metric to which load monitors are not applicable)
     */
    protected boolean [][] greekUsed = new boolean[4][24];
    
    protected boolean modalityFinalisationInititated = false;
    
	static final String DRIVE_MODE_DESC				= "Drive-Mode";
	static final String DRIVE_CNTL_DESC				= "Drive-Control";
	static final String THINK_TIME_DESC				= "Simulated-Wait-Time";
	static final String WAIT_MULT_DESC				= "Script-Wait-Multiplier";
	static final String AUTORESONATE_DESC			= "Autoresonate";
	static final String LATENCY_DESC				= "Simulated-Network-Latency";
	static final String BANDWIDTH_DESC				= "Simulated-Bandwidth-Latency";
	static final String RAMP_MODE_DESC				= "Ramp-Mode";
	static final String AUTO_RAMP_DESC				= "Auto-Ramp";
	static final String USER_RAMP_DESC				= "User-Ramp";
	static final String AUTO_RAMP_MULTIPLIER_DESC	= "Auto-Ramp-Multiplier";
	static final String USER_RAMP_PERIOD_DESC		= "User-Ramp-Period";
    
    public static String describeStage(int stage)
    {
    	switch (stage)
    	{
    	case EDIT:
    		return "Configuration";
    	case INITIALISE:
    		return "Initialisation";
    	case FINALISE:
    		return "Finalisation";
    	case EXECUTE:
    		return "Main Loop";
    	default:
    		return "<Unknown-Stage-ID:" + stage + ">";
    	}
    }
    
    public static String describeMode(int mode)
    {
    	return mode == 0 ? "Stop" : (mode == PERIOD_MODE ? "Driving-Period" : (mode == NUMBER_MODE ? "Driving-Concurrency" : "Undefined"));
    }
    
    public static String describeCntl(int cntl)
    {
    	return cntl < 0 ? "Undefined" : ("" + cntl);
    }
    
    public static String describeRampMode(boolean auto)
    {
    	return auto ? AUTO_RAMP_DESC : USER_RAMP_DESC;
    }
    
    public ScapaTest getTest()
    {
    	return test;
    }
    
    public void setTest(ScapaTest test)
    {
    	this.test = test;
    }
    
    public IModalityHarness getHarness()
    {
    	if (harness == null)
    		harness = new ModalityHarness(getTest() != null ? getTest().uiHarness : null, this);	// This is a do-nothing harness
    	return harness;
    }
    
    public void setHarness(IModalityHarness harness)
    {
    	this.harness = harness;
    }
    
    public void setExecutionHistoryHarness(ExecutionHistoryModalityHarness harness)
    {
    	this.executionHistoryHarness = harness;
    }
    
    public ExecutionHistoryModalityHarness getExecutionHistoryHarness()
    {
    	if (executionHistoryHarness == null)
    		executionHistoryHarness = new ExecutionHistoryModalityHarness(getTest() != null ? getTest().executionHistoryHarness : null, this);		// This is a do-nothing harness
    	return executionHistoryHarness;
    }
    
    public void setPerfmonHarness(PerfmonModalityHarness harness)
    {
    	this.perfmonHarness = harness;
    }
    
    public PerfmonModalityHarness getPerfmonHarness()
    {
    	if (perfmonHarness == null)
    		perfmonHarness = new PerfmonModalityHarness(getTest() != null ? getTest().perfmonHarness : null, this); 
    	return perfmonHarness;
    }
    
    public void setStppdbHarness(StppdbModalityHarness harness)
    {
    	this.stppdbHarness = harness;
    }
    
    public StppdbModalityHarness getStppdbHarness()
    {
    	return stppdbHarness;
    }

    public void setTelegrafHarness(TelegrafModalityHarness harness)
    {
    	this.telegrafHarness = harness;
    }
    
    public TelegrafModalityHarness getTelegrafHarness()
    {
    	if (telegrafHarness == null)
    		telegrafHarness = new TelegrafModalityHarness(getTest() != null ? getTest().telegrafHarness: null, this);
    	return telegrafHarness;
    }

    public void createPerfmonHarness(PerfmonTestHarness testHarness)
    {
    	setPerfmonHarness(new PerfmonModalityHarness(testHarness, this));
    }

    public void createStppdbHarness(StppdbTestHarness testHarness)
    {
    	setStppdbHarness(new StppdbModalityHarness(testHarness, this));
    }
    
    public void createTelegrafHarness(TelegrafTestHarness testHarness)
    {
    	setTelegrafHarness(new TelegrafModalityHarness(testHarness, this));
    }

    public String getName()
    {
    	return name;
    }
    
    public String getTestcaseName()
    {
    	return testcaseName;
    }

    public String getNiceName()
    {
    	return nicename;
    }
    
	public String getBehaviour()
	{
		return behaviour;
	}
	
	public void setBehaviour(String behaviour)
	{
		this.behaviour = behaviour;
	}
	
    public int getActiveTasks()
    {
    	return activeTasks;
    }
    
	public int incrementActiveTasks(int increment)
    {
    	return (activeTasks = activeTasks + increment);
    }

	public int emitterFinished(long ts, int time, int wait, int fails)
	{
		int finishConcurrency = getActiveTasks();
		
		runCount++;
		latestResponseTimeStamp = ts;
		latestResponseTime = time;
		latestWaitTime = wait;
		if ((latestFailsCount = fails) > 0)
        	incrementMainLoopFailCount();
		incrementActiveTasks(-1);
		
		return finishConcurrency;
	}
	
    public long getLatestResponseTimeStamp()
    {
    	return latestResponseTimeStamp;
    }
    
    public int getLatestResponseTime()
    {
    	return latestResponseTime;
    }
    
    public int getLatestWaitTime()
    {
    	return latestWaitTime;
    }
    
    public int getLatestFailsCount()
    {
    	return latestFailsCount;
    }
    
    public boolean isBroken()
	{
	    return isBroken;
	}
	
    /**
     * @return the index identifier of the units currently being used to express throughput (task rate)
     */
    public int getThroughputUnits()
    {
        return throughputUnits;
    }

    /**
     * Set the units to be used to express throughput (task rate)
     * @param units the index identifier of the units to be used (<code>TASKS_PER_SECOND</code>,
     * <code>TASKS_PER_MINUTE</code>, or <code>TASKS_PER_HOUR</code>)
     */
    public void setThroughputUnits(int units)
    {
    	int oldUnits = getThroughputUnits();
    	
        if (units != oldUnits)
        {
            throughputUnits = units;

            metricUnits[THROUGHPUT] = throughputUnitDescriptions[throughputUnits];
            
            getHarness().setThroughputUnits(oldUnits, throughputUnits);
        }
    }
    
    /**
     * @return the current mode (which metric is driving) for this Modality
     */
    public int getMode()
    {
        return mode;
    }
    
    public int getDrivingCntl()
    {
    	return cntl;
    }
    
    public boolean isToggling()
    {
    	return toggling;
    }
    
    /**
     * @return the current value for think time (aka sleep time, or wait time) in milliseconds
     */
    public int getThinkTime()
    {
        return thinkTime;
    }
    
	public double getScriptWaitMultiplier() 
	{
		return scriptWaitMultiplier;	
	}

    /**
     * @return the Ramper for this Modality
     */
    public Ramper getRamper()
    {
        return ramper;
    }
    
    public int getAutoresonate()
    {
        return autoresonate;
    }

	public int getBandwidth()
	{
		return bandwidth;	
	}
	
    public void setDriveMode(String methodDesc, int newDriveMode) throws SCException
    {
    	methodDesc += ".setDriveMode(" + describeMode(newDriveMode) + ")";
    	
    	debug(methodDesc, "Current " + DRIVE_MODE_DESC + ":[" + describeMode(mode) + "]" + (newDriveMode==mode ? " - No change!":""));

    	if (newDriveMode != mode)
    	{
	        if (stage == INITIALISE || stage == FINALISE)
	        	driveControlChangeDuringFinitialisation(DRIVE_MODE_DESC);
	        else
	        {
		    	if (stage == EXECUTE && eCoor != null)
		    	{
		    		if (newDriveMode == STOP_MODE)	// Test stop (not really the ideal, ScapaAPI way to stop a test, but still used by Scapa 3).
		    		{
		    			log(methodDesc, "Component-Stop requested");
		    		}
		    		else
		    		{
		    			log(methodDesc, "Initiating runtime " + DRIVE_MODE_DESC + " toggle - Changing from " + describeMode(mode) + " to " + describeMode(newDriveMode));
		    			
		    			String activeTasksDescription = activeTasks > 0 ? ("" + activeTasks + " currently active users must complete their current iteration before toggle will complete.") : "No active users.";
		    			
		    			printMessageNow(methodDesc, DRIVE_MODE_DESC + " toggle initiated! - Current " + DRIVE_MODE_DESC + ": " + describeMode(mode) + " - " + activeTasksDescription);

		    			getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbDrivingModeControlId, newDriveMode, (int)getTest().estimatedEngineTime(), DRIVE_MODE_DESC + " set to " + describeMode(newDriveMode), STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);

		    			getHarness().prepareToToggle();
		    			
		    			toggling = true;
		    		}

		    		getHarness().enableControls(false);
	           		
                	ramper.stop(methodDesc);

	                eCoor.synchronisedControl(methodDesc, modeVariableID, newDriveMode, this);
	                
			    	if (newDriveMode == STOP_MODE)
			    	{
		    			String activeTasksDescription = activeTasks > 0 ? ("" + activeTasks + " currently active users must complete their current iteration before test finalisation can begin.") : "No active users.";
		    			
		    			printMessageNow(methodDesc, "Component-Stop initiated - " + activeTasksDescription);
			    	}
			    	else
			    	{
			    		toggling = false;
			    		
			    		int old = cntl;
			    		
			    		cntl = mode == PERIOD_MODE ? Integer.MAX_VALUE : 0;
			    		
			    		log(methodDesc, DRIVE_MODE_DESC + " changed to " + describeMode(mode));
			    		
			    		if (cntl != old)
			    		{
			    			log(methodDesc, DRIVE_CNTL_DESC + " reset to " + describeCntl(cntl) + " following " + DRIVE_MODE_DESC + " toggle");
			    			
			    			getHarness().drivingCntlSet();
			    		}
		            	
			    		printMessageNow(methodDesc, DRIVE_MODE_DESC + " toggle complete! - Current " + DRIVE_MODE_DESC + ": " + describeMode(mode) + " - No active users.");
		            	
		            	getHarness().toggleCompleted();
			    	}
		    	}
		    	else
		    	{
		    		mode = newDriveMode;
		    		log(methodDesc, DRIVE_MODE_DESC + " changed to " + describeMode(mode));
		    	}		    	
	        }
    	}
    	else if (stage == EXECUTE)
    		warning(methodDesc, DRIVE_MODE_DESC + " is already set to " + describeMode(newDriveMode));
    }
    
    public void setDriveControl(String methodDesc, int newCntl) throws SCException
    {
    	methodDesc += ".setDriveControl(" + describeCntl(newCntl) + ")";
    	
    	verbose(methodDesc, "Current " + DRIVE_CNTL_DESC + ":[" + describeCntl(cntl) + "]" + (newCntl == cntl?" - No change!":""));

    	if (newCntl != cntl)
    	{
	        if (stage == INITIALISE || stage == FINALISE)
	        	driveControlChangeDuringFinitialisation(DRIVE_CNTL_DESC);
	        else
	        {
    	        if (cntl >= 0)
    	        {
    	        	if (stage == EXECUTE && eCoor != null)
    	        	{
			    		if (mode == NUMBER_MODE)	// Drive-By-Concurrency
		    	        {
			    			getRamper().setTarget(methodDesc, newCntl);
		    	        }
			    		else if (mode == PERIOD_MODE)	// Drive-By-Throughput
		    	        {
			    			if (newCntl <= 0)
			    				newCntl = Integer.MAX_VALUE;
			    			
		    	        	//  Double check we're not about to update an engine variable to its current value, which can cause terrible problems because no confirmation will be issued by the engine
		    	   	        if (newCntl == lastRequestedCntlPeriod)
		    	   	        	warning(methodDesc, "Request to set " + describeMode(mode) + " to " + displayThroughput(newCntl) + " is ignored as it matches the last requested value.");
		    	   	        else
		    		        {
			    	        	String description = describeMode(mode) + " set to " + displayThroughput(newCntl);
			    	        	printMessageNow(methodDesc, description);
			    	        	getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbThroughputControlId, newCntl == Integer.MAX_VALUE ? 0 : newCntl, (int)getTest().estimatedEngineTime(), description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
	
		    	                eCoor.synchronisedControl(methodDesc, cntlVariableID, lastRequestedCntlPeriod = newCntl, this);
		    	                
		    	                log(methodDesc, describeMode(mode) + " changed to " + displayThroughput(cntl));
		    	                
		    	                getHarness().drivingCntlSet();
		    		        }
		    	        }
			    		else
			    			warning(methodDesc, "Request to set " + DRIVE_CNTL_DESC + " value to " + newCntl + " is ignored - Test " + DRIVE_MODE_DESC + " is " + describeMode(mode));
	    	        }
    	        	else
    	        		warning(methodDesc, "Request to set " + DRIVE_CNTL_DESC + " value to " + newCntl + " is ignored - Test is not currently running.");
	   	        }
    	        else
    	        	warning(methodDesc, "Request to set " + DRIVE_CNTL_DESC + " value to " + newCntl + " is ignored - Value cannot be negative.");
	        }
    	}
    	else if (stage == EXECUTE)
    		warning(methodDesc, DRIVE_CNTL_DESC + " is already set to " + describeCntl(newCntl));
    }
    
    /**
     * This method handles the situation when a request to update the mode variable (controls which
     * metric is driving) or the control variable (controls the actual driving metric value) has been
     * confirmed by the runtime engine.
     */
    public void modeCntlUpdated(String methodDesc, int newMode, int newCntl, int timeStamp) throws SCException
    {
    	methodDesc += ".modeCntlUpdated(Mode:" + describeMode(newMode) + ", Cntl:" + describeCntl(newCntl) + (toggling?", Toggling":"") + (ramper.isRamping()?", Ramping":"") + ", Conc:" + activeTasks + ")"; 
    	
    	boolean expectedValues = true;
    	
    	if (newMode == 0)
    	{
    		verbose(methodDesc, "Component-Stop confirmed.");
    	}
    	else if (newMode == PERIOD_MODE || newMode == NUMBER_MODE)
    	{
        	if (newCntl >= 0)
        	{
    			if (!getTest().initialised)
    			{
    				verbose(methodDesc, "Initial " + DRIVE_MODE_DESC + "(" + describeMode(newMode) + ") confirmed - Component '" + getNiceName() + "' is initialised and ready for execution.");
    				
    				getEventCoordinator().modalityInitialised(methodDesc, this, timeStamp);
    			}
    			else
    			{
    				if (newMode == mode && newCntl == cntl)
    				{
    					verbose(methodDesc, DRIVE_MODE_DESC + "/" + DRIVE_CNTL_DESC + " values are already in effect.");
    				}
    				else
    				{
	    				if (newMode != mode)
	    				{
	    					mode = newMode;
	    					verbose(methodDesc, DRIVE_MODE_DESC + " changed to " + describeMode(newMode));
	    				}
	    				
	    				if (newCntl != cntl)
	    				{
	    					if (ramper.isRamping() && newCntl == ramper.getTarget())
	    						ramper.rampComplete(methodDesc);

	    					cntl = newCntl;
	    					
	    					verbose(methodDesc, DRIVE_CNTL_DESC + " changed to " + describeCntl(newCntl));
	    				}
    				}
    			}
        	}
        	else if (newCntl == UNDEFINED)
        		verbose(methodDesc, DRIVE_MODE_DESC + " toggle initiated - Changing to " + describeMode(newMode));
        	else
        		expectedValues = false;
    	}
    	else if (newMode == UNDEFINED)
    	{
    		if (newCntl == UNDEFINED)
    		{
    			verbose(methodDesc, DRIVE_MODE_DESC + "/" + DRIVE_CNTL_DESC + " undefined");
    			cntl = newCntl;
    		}
    		else
    			expectedValues = false;
    	}
    	else
    		expectedValues = false;
    		
    	if (!expectedValues)
    		warning(methodDesc, "Unexpected (ignored) " + DRIVE_MODE_DESC + "/" + DRIVE_CNTL_DESC + " change values.");
    }
    
    /**
     * Set the think time (aka sleep time, or wait time)
     * @param millis the new think time value in milliseconds
     */
    public void setThinkTime(String methodDesc, int newThinkTime) throws SCException
    {
    	methodDesc += ".setThinkTime(" + newThinkTime + ")";
    	
    	debug(methodDesc, "Current " + THINK_TIME_DESC + ":[" + thinkTime + "]" + (newThinkTime==thinkTime ? " - No change!":""));
    	
        if (newThinkTime != thinkTime)
        {
	        if (stage == INITIALISE || stage == FINALISE)
	        	driveControlChangeDuringFinitialisation(THINK_TIME_DESC);
	        else
	        {
		    	if (stage == EXECUTE && eCoor != null)
		    	{
		    		String description = THINK_TIME_DESC + " set to " + newThinkTime + " ms";
		    		printMessageNow(methodDesc, description);
		   			getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbWaitTimeControlId, newThinkTime, (int)getTest().estimatedEngineTime(), description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
		
			        eCoor.synchronisedControl(methodDesc, thinkVariableID, newThinkTime, null);
		    	}
		    	
		    	thinkTime = newThinkTime;
		    	
		    	log(methodDesc, THINK_TIME_DESC + " changed to " + thinkTime + "ms");
		    	
		    	getHarness().thinkTimeSet();
	        }
        }
        else if (stage == EXECUTE)
        	warning(methodDesc, THINK_TIME_DESC + " is already set to " + newThinkTime);
    }

    public void setScriptWaitMultiplier(String methodDesc, double newScriptWaitMultiplier) throws SCException
	{
    	methodDesc += ".setScriptWaitMultiplier(" + newScriptWaitMultiplier + ")";
    	
		debug(methodDesc, "Current " + WAIT_MULT_DESC + ":[" + scriptWaitMultiplier + "]" + (newScriptWaitMultiplier==scriptWaitMultiplier ? " - No change!":""));
		
		if (newScriptWaitMultiplier != scriptWaitMultiplier)
		{
	        if (stage == INITIALISE || stage == FINALISE)
	        	driveControlChangeDuringFinitialisation(WAIT_MULT_DESC);
	        else
	        {
				if (stage == EXECUTE && eCoor != null)
				{
					int intMultiplier = (int)(1000.0d * newScriptWaitMultiplier);
					
					String description = WAIT_MULT_DESC + " set to " + newScriptWaitMultiplier;
		    		printMessageNow(methodDesc, description);
		    		getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbScriptWaitMultiplierControlId, intMultiplier, (int)getTest().estimatedEngineTime(), description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);

			        eCoor.synchronisedControl(methodDesc, wait_multVariableID, intMultiplier, null);
				}
				
				scriptWaitMultiplier = newScriptWaitMultiplier;
				
				log(methodDesc, WAIT_MULT_DESC + " changed to " + scriptWaitMultiplier);
				
				getHarness().waitMultiplierSet();
	        }
		}
		else if (stage == EXECUTE)
    		warning(methodDesc, WAIT_MULT_DESC + " is already set to " + newScriptWaitMultiplier);
	}
    
    public void setAutoresonate(String methodDesc, int newAutoresonate) throws SCException
    {
    	methodDesc += ".setAutoresonate(" + newAutoresonate + ")";
    	
    	debug(methodDesc, "Current " + AUTORESONATE_DESC + ":[" + autoresonate + "]" + (newAutoresonate==autoresonate?" - No change!":""));
    	
    	if (newAutoresonate != autoresonate)
    	{
	        if (stage == INITIALISE || stage == FINALISE)
	        	driveControlChangeDuringFinitialisation(AUTORESONATE_DESC);
	        else
	        {
	        	if (stage == EXECUTE && eCoor != null)
	        	{
	        		int oldAutores = autoresonate < 0 ? 1 : 2;
	        		int oldLatency = Math.abs(autoresonate == -2147483648 ? 0 : autoresonate);

	        		int newAutores = newAutoresonate < 0 ? 1 : 2;
	        		int newLatency = Math.abs(newAutoresonate == -2147483648 ? 0 : newAutoresonate);
	            	
	            	int timestamp = (int)getTest().estimatedEngineTime();
	            	
	    			if (newAutores != oldAutores)
	    			{
	    				String description = AUTORESONATE_DESC + " set to " + newAutores; 
	    				printMessageNow(methodDesc, description);
	    				getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbAutoResonateControlId, newAutores, timestamp, description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
	    			}
	    			
	    			if (newLatency != oldLatency)
	    			{
	    				String description = LATENCY_DESC + " set to " + newLatency + "ms";
	    				printMessageNow(methodDesc, description);
	    				getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbSimulatedLatencyControlId, newLatency, timestamp, description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
	    			}
	    			
	    			eCoor.synchronisedControl(methodDesc, autoresonateVariableID, newAutoresonate, null);
	        	}
	        	
				autoresonate = newAutoresonate;
				
				log(methodDesc, AUTORESONATE_DESC + " changed to " + autoresonate);
				
				getHarness().autoresonateSet();
	        }
    	}
    	else if (stage == EXECUTE)
    		warning(methodDesc, AUTORESONATE_DESC + " is already set to " + newAutoresonate);
    }
    
	public void setSimulatedBandwidthLatency(String methodDesc, int newBandwidth) throws SCException
	{
		methodDesc += ".setSimulatedBandwidthLatency(" + newBandwidth + ")";
		
		debug(methodDesc, "Current " + BANDWIDTH_DESC + ":[" + bandwidth + "]" + (newBandwidth==getBandwidth()?" - No change!":""));
		
		if (newBandwidth != bandwidth)
		{
	        if (stage == INITIALISE || stage == FINALISE)
	        	driveControlChangeDuringFinitialisation(BANDWIDTH_DESC);
	        else
	        {
	        	if (stage == EXECUTE && eCoor != null)
	        	{
	        		String description = BANDWIDTH_DESC + " set to " + newBandwidth + " ms";
	        		printMessageNow(methodDesc, description);
	       			getStppdbHarness().controlChange(methodDesc, getStppdbHarness().getTestHarness().stppdbSimulatedBandwidthControlId, newBandwidth, (int)getTest().estimatedEngineTime(), description, STPPDB.SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED, STPPDB.SEGMENT_PRIORITY_TESTCOMPONENT);
	       			
	       			eCoor.synchronisedControl(methodDesc, bandwidthVariableID, newBandwidth, null);
	        	}
	        	
	        	bandwidth = newBandwidth;
	        	
	        	log(methodDesc, BANDWIDTH_DESC + " changed to " + bandwidth);
	        	
	        	getHarness().bandwidthSet();
	        }
		}
		else if (stage == EXECUTE)
    		warning(methodDesc, BANDWIDTH_DESC + " is already set to " + newBandwidth);
	}
	
    /*
     *	This is just a convenient way to throw a common exception 
     */
    protected void driveControlChangeDuringFinitialisation(String variableDesc) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, "Cannot set " + variableDesc + " while Component is in " + describeStage(stage) + " stage");
    }
    
	public boolean legacyControl(String callingMethod, int variable, int value) throws SCException
	{
		String methodDesc = callingMethod + "::" + getClass().getSimpleName() + "(" + getNiceName() + ").legacyControl(" + describeVariable(variable) + ", Val:" + value + ")";
		boolean validAction = true;
		
		if (variable == getModeVariableID())
		{
			if (value == 0)
				requestStop(methodDesc, (int)test.estimatedEngineTime());
			else
				setDriveMode(methodDesc, value);
		}
		else if (variable == getCntlVariableID())
			setDriveControl(methodDesc, value);
		else if (variable == getThinkVariableID())
			setThinkTime(methodDesc, value);
		else if (variable == getRampWaitVariableID())
			ramper.setUserRampPeriod(methodDesc, value);
		else if (variable == getRampMultVariableID())
			ramper.setAutoRampMultiplier(methodDesc, value);
		else if (variable == getAutoresonateVariableID())
			setAutoresonate(methodDesc, value);
		else if (variable == getBandwidthVariableID())
			setSimulatedBandwidthLatency(methodDesc, value);
		else if (variable == getWaitMultiplierID())
			setScriptWaitMultiplier(methodDesc, (double)value/1000.0);					
		else
			validAction = false;
		
		return validAction;
	}
	
	public boolean awaitEngineVariableUpdate(String methodDesc, int variable, int value)
	{
		methodDesc += ".awaitEngineVariableUpdate(" + describeVariable(variable) + ", Val=" + value + ")";
		
		boolean updated = false;
		int currentValue = 0;
		boolean validAction = true;
		
		verbose(methodDesc, "Awaiting confirmation...");
		
		while(!updated && getTest().isRunning())
		{
			if (variable == getModeVariableID())
				currentValue = getMode();
			else if (variable == getCntlVariableID())
				currentValue = getDrivingCntl();
			else if (variable == getThinkVariableID())
				currentValue = getThinkTime();
			else if (variable == getRampWaitVariableID())
				currentValue = ramper.getUserRampPeriod();
			else if (variable == getRampMultVariableID())
				currentValue = ramper.getAutoRampMultiplier();
			else if (variable == getAutoresonateVariableID())
				currentValue = getAutoresonate();
			else if (variable == getBandwidthVariableID())
				currentValue = getBandwidth();
			else if (variable == getWaitMultiplierID())
				currentValue = (int)(getScriptWaitMultiplier() * 1000.0);					
			else
				validAction = false;
			
			if (validAction)
				if (!(updated = currentValue == value))
					try{Thread.sleep(50);}catch(InterruptedException ignore){}
		}
		
		if (validAction)
			verbose(methodDesc, "Confirmed!");
		
		return validAction;
	}
	
	public void macroControl(String methodDesc, int macroControlId, int newValue) throws SCException
	{
		methodDesc += (methodDesc==null?"":"::") + getClass().getSimpleName() + "(" + getNiceName() + ").macroControl(" + Macro.describeControl(macroControlId) + ", Val:" + newValue + ")";
		
		switch (macroControlId)
        {
	        case Macro.CONTROL_CONCURRENCY:
	            
	            if (getMode() != NUMBER_MODE)
	            	setDriveMode(methodDesc, NUMBER_MODE);
	            setDriveControl(methodDesc, newValue);
	            break;

	        case Macro.CONTROL_PERIOD:
	            
	        	if (getMode() != PERIOD_MODE)
	        		setDriveMode(methodDesc, PERIOD_MODE);
	            setDriveControl(methodDesc, newValue);
	            break;

	        case Macro.CONTROL:
            
	        	setDriveControl(methodDesc, newValue);
                break;
                
            case Macro.MODE:
            
                if (newValue == 0)
                	requestStop(methodDesc, (int)test.estimatedEngineTime());
                else
                	setDriveMode(methodDesc, newValue);
                break;
                
            case Macro.THINK:
            
            	setThinkTime(methodDesc, newValue);
        		break;
                
            case Macro.RAMP:
            	
            	ramper.setAutoRamp(methodDesc, newValue != 0);
            	break;
                
            case Macro.AUTO_RAMP:
            	
            	if (!ramper.getAutoRamp())
            		ramper.setAutoRamp(methodDesc, true);
            	ramper.setAutoRampMultiplier(methodDesc, newValue);
            	break;
            	
            case Macro.USER_RAMP:
            	
            	if (ramper.getAutoRamp())
            		ramper.setAutoRamp(methodDesc, false);
            	ramper.setUserRampPeriod(methodDesc, newValue);
            	break;
            	
            case Macro.AUTORESONATE:
            
            	setAutoresonate(methodDesc, newValue);
                break;
                
            case Macro.BANDWIDTH:
            
            	setSimulatedBandwidthLatency(methodDesc, newValue);
                break;
                
            case Macro.WAIT_MULT:
            
            	setScriptWaitMultiplier(methodDesc, (double)newValue/1000);
                break;
               
            default:
            	throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised metric identifier: " + macroControlId);
        }
	}
	
	public int getDrivingMetricValue(int action)
	{
		int value = -1;
		
        switch (action)
        {
	        case Macro.CONTROL_CONCURRENCY:
	            
	        	value = getMode() == NUMBER_MODE ? getRamper().rampTarget : 0;
	            break;

	        case Macro.CONTROL_PERIOD:
	            
	        	value = getMode() == PERIOD_MODE && lastRequestedCntlPeriod > -1 ? lastRequestedCntlPeriod : 0;
	            break;

	        case Macro.CONTROL:
            
	        	value = getDrivingCntl();
                break;
                
            case Macro.MODE:
            
                value = getMode();
                break;
                
            case Macro.THINK:
            
            	value = getThinkTime();
                break;
                
            case Macro.RAMP:
            	
            	value = ramper.getAutoRamp() ? 1 : 0;
            	break;
            	
            case Macro.AUTO_RAMP:
            	
            	value = ramper.getAutoRampMultiplier();
            	break;
            	
            case Macro.USER_RAMP:
            	
            	value = ramper.getUserRampPeriod();
            	break;
            	
            case Macro.AUTORESONATE:
            
            	value = getAutoresonate();
                break;
                
            case Macro.BANDWIDTH:
            
            	value = getBandwidth();
                break;
                
            case Macro.WAIT_MULT:
            
            	value = (int)(getScriptWaitMultiplier()*1000);
                break;
        }
		
		return value;
	}

	/**
	 * @return the current value for the timer cutoff variable
	 */
	public int getTimerCutoff() 
	{
		if (timer_cutoff < 0) timer_cutoff = 0;
		if (timer_cutoff > 100) timer_cutoff = 100;
		return timer_cutoff;
	}
	
	public void setTimerCutoff(int val) 
	{
		timer_cutoff = val;	
		if (timer_cutoff < 0) timer_cutoff = 0;
		if (timer_cutoff > 100) timer_cutoff = 100;
	}

    /**
     * @return the <code>finitialiseSuccessCount</code>
     */
    public int getFinitialiseSuccessCount()
    {
        return finitialiseSuccessCount;
    }

    public int getFinitialiseFailsCount()
    {
    	return finitialiseFailsCount;
    }
    
    /**
     * @return the <code>initialiseSuccessCount</code>
     * cached from actual initialisation.
     */
    public int getInitialiseSuccessCount()
    {
        return initialiseSuccessCount;
    }
    
    public int getInitialiseFailsCount()
    {
    	return initialiseFailsCount;
    }

    public synchronized int getMainLoopFailsCount()
    {
    	return mainLoopFailsCount;
    }
    
    String getDescriptor(String metric)
    {
    	return getTest().getTitle() + "\\" + getTestcaseName() + "\\" + metric;
    }
    
    public float getLatestValue(int metric)
    {
    	return 0;
    }
	
    /**
     * @return the <code>ident</code>
     */
    public int getIdent()
    {
        return ident;
    }
    
    public void setIdent(int ident)
    {
    	this.ident = ident;
    }
    
    public EventCoordinator getEventCoordinator()
    {
    	return eCoor;
    }
    
	public HashMap<String, Number> getUserPlacement() 
	{
		return user_placement;
	}
	
	public void setUserPlacement(HashMap<String, Number> h) 
	{
		user_placement = h;
	}

    /**
     * Set the <code>groupAgentID</code>
     * @param id the new value for the <code>groupAgentID</code>
     */
    public void setGroupAgentID(int id)
    {
        groupAgentID = id;
    }

    /**
     * @return the <code>groupAgentID</code>
     */
    public int getGroupAgentID()
    {
        return groupAgentID;
    }

    /**
     * Set the <code>modeVariableID</code>
     * @param id the new value for the <code>modeVariableID</code>
     */
    public void setModeVariableID(int id)
    {
        modeVariableID = id;
    }

    /**
     * @return the <code>modeVariableID</code>
     */
    public int getModeVariableID()
    {
        return modeVariableID;
    }

    public void setAutoresonateVariableID(int id)
    {
        autoresonateVariableID = id;
    }

    public int getAutoresonateVariableID()
    {
        return autoresonateVariableID;
    }

    public void setBandwidthVariableID(int id)
    {
        bandwidthVariableID = id;
    }

	public int getBandwidthVariableID() 
	{
		return bandwidthVariableID;		
	}

	public int getWaitMultiplierID()
	{
		return wait_multVariableID;	
	}
	
	public void setWaitMultiplierID(int id)
	{
		wait_multVariableID = id;	
	}

    /**
     * Set the <code>cntlVariableID</code>
     * @param id the new value for the <code>cntlVariableID</code>
     */
    public void setCntlVariableID(int id)
    {
        cntlVariableID = id;
    }

    /**
     * @return the <code>cntlVariableID</code>
     */
    public int getCntlVariableID()
    {
        return cntlVariableID;
    }

    /**
     * Set the <code>thinkVariableID</code>
     * @param id the new value for the <code>thinkVariableId</code>
     */
    public void setThinkVariableID(int id)
    {
        thinkVariableID = id;
    }

    /**
     * @return the <code>thinkVariableID</code>
     */
    public int getThinkVariableID()
    {
        return thinkVariableID;
    }

    public void setMaintainVariableID(int id)
    {
        maintainVariableID = id;
    }

    public int getMaintainVariableID()
    {
        return maintainVariableID;
    }

    public void setLastResponseTimeVariableID(int id)
    {
    	lastResponseTimeVariableID = id;
    }

    public int getLastResponseTimeVariableID()
    {
        return lastResponseTimeVariableID;
    }
    
    public void setUsersRunningVariableID(int id)
    {
        usersRunningVariableID = id;
    }

    public int getUsersRunningVariableID()
    {
        return usersRunningVariableID;
    }
    

    /**
     * Set the <code>rampWaitVariableID</code>
     * @param id the new value for the <code>rampWaitVariableId</code>
     */
    public void setRampWaitVariableID(int id) 
    {
        rampWaitVariableID = id;   
    }

    /**
     * @return the <code>rampWaitVariableID</code>
     */
    public int getRampWaitVariableID()
    {
        return rampWaitVariableID;   
    }

    public void setRampMultVariableID(int id) 
    {
        rampMultVariableID = id;   
    }
    public int getRampMultVariableID()
    {
        return rampMultVariableID;   
    }
    
    public void addVariableDescription(int ident, String symbol)
    {
    	variableSymbolsMap.put(new Integer(ident), symbol);
    }
    
    public String describeVariable(int ident)
    {
    	String varDesc = variableSymbolsMap.get(new Integer(ident));
    	return varDesc == null ? ("unknown_id:" + ident) : varDesc;
    }
    
    /**
     * @return the SubSequenceTimerManager for this Modality
     */
    public SSTimerManager getTimerManager()
    {
        return timerManager;
    }    
    
    /**
     * The runtime entry point into this Modality for notification events from the runtime engine
     * @param ident the identifier of the engine object which generated the event
     * @param timeStamp the event time stamp generated by the runtime engine
     * @param values the data carried by the event
     */
    public void traceReceived(String methodDesc, int ident, int timeStamp, Object [] values) throws SCException
    {
    	methodDesc += "::" + getClass().getSimpleName() + "(" + getNiceName() + ").traceReceived(" + describeTraceData(ident, timeStamp, values) + ")";
    	
        if (ident == groupAgentID)	// The event pertains to the group agent
        {
            if (values[0] instanceof String)    // Should always be true
            {
                String mark = (String)values[0];

                switch (stage)
                {
                    case EDIT:

                        if (mark.equals("<"))	// The start of the initialise block
                        {
                        	debug(methodDesc, getClass().getSimpleName() + " initialisation started.");

                        	printMessageNow(methodDesc, "Starting Initialisation...");

                        	getExecutionHistoryHarness().initialisationStarted(timeStamp);

                        	getStppdbHarness().initialisationStarted(methodDesc, timeStamp);

                        	stage = INITIALISE;

                        	prepareForInitialisation();
                        }
                        else
                        	warning(methodDesc, "Trace ignored.");

                        break;

                    case INITIALISE:

                        if (mark.equals(">"))	// The end of the initialise block
                        {
                        	initialiseSuccessCount = finitialiseSuccessCount;
                        	initialiseFailsCount = finitialiseFailsCount;
                        	
                        	debug(methodDesc, getClass().getSimpleName() + " initialisation completed - " + initialiseSuccessCount + " agents succeeded, " + initialiseFailsCount + " agents failed.");

                            if (initialiseSuccessCount == 0)
                                printMessageNow(methodDesc, "Initialisation Failed - all (" + count + ") agents failed initialisation - this Test Component will be unavailable for test execution.");
                            else
                                printMessageNow(methodDesc, "Initialisation " + (initialiseSuccessCount == count ? "Successful" : "Completed") + " - " + initialiseSuccessCount + " agent" + (initialiseSuccessCount==1?"":"s") + " initialised successfully" + (initialiseFailsCount > 0 ? (" (" + initialiseFailsCount + " agent" + (initialiseFailsCount==1?"":"s") + " failed initialisation and will be unavailable for test execution)") : ""));

                        	showProgressInitialisationCompleted();
                        	
                            getExecutionHistoryHarness().initialisationCompleted(timeStamp, initialiseSuccessCount, count);
                            
                            getStppdbHarness().initialisationCompleted(methodDesc, timeStamp);
                            
                            if (initialiseSuccessCount != 0)
                                stage = EXECUTE;
                        }
                        else if (mark.equals("<")) 
                        {
                        	//warning(methodDesc, "Initialisation failed!");
                        	
                            //stage = EXECUTE;
                            
                            //eCoor.modalityQuiet(methodDesc, this, timeStamp);
                            //traceReceived(methodDesc, ident, timeStamp, values);
                            
                        	debug(methodDesc, getClass().getSimpleName() + " initialisation failed.");
                        	
                        	printMessageNow(methodDesc, "Initialisation Failed - Entering Finalisation Stage");
                        	
                        	getExecutionHistoryHarness().finalisationStarted(timeStamp);
                        	
                        	getStppdbHarness().finalisationStarted(methodDesc, timeStamp);
    
                            stage = FINALISE;

                            eCoor.modalityQuiet(methodDesc, this, timeStamp);
                            
                        	eCoor.modalityInitialised(methodDesc, this, timeStamp);
                        }
                        else
                        	warning(methodDesc, "Trace ignored.");
                        
                        break;

                    case EXECUTE:

                        if (mark.equals("!"))	// Variable update confirmation
                        {
                        	if (values.length > 2 && values[1] instanceof Integer && values[2] instanceof Integer)
                                modeCntlUpdated(methodDesc, ((Integer)values[1]).intValue(), ((Integer)values[2]).intValue(), timeStamp);
                        	else
                        		warning(methodDesc, "Trace ignored - Variable update confirmation values in unrecognised format.");
                        }
                        else if (mark.equals("<"))	// The start of the finalise block
                        {
                        	debug(methodDesc, getClass().getSimpleName() + " finalisation started.");
                        	
                        	printMessageNow(methodDesc, "Starting Finalisation...");
                        	
                        	getExecutionHistoryHarness().finalisationStarted(timeStamp);
                        	
                        	getStppdbHarness().finalisationStarted(methodDesc, timeStamp);
    
                            stage = FINALISE;

                            eCoor.modalityQuiet(methodDesc, this, timeStamp);
                        }
                        else
                        	warning(methodDesc, "Trace ignored.");

                        break;

                    case FINALISE:

                        if (mark.equals(">"))	// The end of the finalise block
                        {
                        	debug(methodDesc, getClass().getSimpleName() + " finalisation completed - " + finitialiseSuccessCount + " agents succeeded, " + finitialiseFailsCount + " agents failed.");
                        	
                        	printMessageNow(methodDesc, "Finalisation Complete!");
                        	
                        	showProgressFinalisationCompleted();
                        	
                        	getExecutionHistoryHarness().finalisationCompleted(timeStamp);
                        	
                        	getStppdbHarness().finalisationCompleted(methodDesc, timeStamp);
                            
                            stage = EDIT;

                            getHarness().prepareForConfiguration();
                        }
                        else
                        	warning(methodDesc, "Trace ignored.");
                        
                        break;
                }
            }
        }
        else
        {
    		Emitter emitter = emitters.get(new Integer(ident));
    		
    		if (emitter != null)
    			emitter.update(methodDesc, ident, timeStamp, values);
    		else
    			error(methodDesc, "Emitter Agent[" + ident + "] not found");
        }
    }
    
    /**
     * Prints the event information to the black screen on a single line
     * @param ident the identifier of the engine object which generated the event
     * @param timeStamp the event time stamp generated by the runtime engine
     * @param values the data carried by the event
     */
    String describeTraceData(int ident, long timeStamp, Object [] values)
    {
    	StringBuffer valsbuf = new StringBuffer("id=" + ident + ", ts=" + timeStamp + ", values=");

        if (values == null)
        {
            valsbuf.append("null");
        }
        else
        {
        	valsbuf.append("[");

            for (int i=0; i<values.length; i++)
            {
                if (i > 0)
                    valsbuf.append(",");

                if (values[i] == null)
                    valsbuf.append("null");

                else if (values[i] instanceof String)
                {
                	String s = (String)values[i];
                	int len = s.length();
                	if (len > 100)
                	{
                		valsbuf.append(s.substring(0, 50));
                		valsbuf.append("......");
                		valsbuf.append(s.substring(len-50));
                	}
                	else
                		valsbuf.append(values[i]);
                }
                
                else if (values[i] instanceof Integer)
                    valsbuf.append(((Integer)values[i]).intValue());
                
                else
                    valsbuf.append("?");
            }

            valsbuf.append("]");
        }

        return valsbuf.toString();
    }
    
    /**
     * Creates a new <code>Emitter</code> and places it in the <code>emitters</code> hashtable.
     * At runtime an <code>Emitter</code> is created for each virtual user generated by the runtime engine
     * which will run the task associated with this modality
     */
    public void createEmitter(int ident, int agentIndex)
    {
        if (emitters != null)
        	emitters.put(new Integer(ident), new Emitter(this, ident, agentIndex));
    }

    public Object getEmitterExecuteEvent(int ident)
    {
		return emitters.get(new Integer(ident)).getCurrentEvent();
    }
    
    public void setEmitterMessage(String methodDesc, int ident, long t, String msg) throws SCException
    {
    	emitters.get(new Integer(ident)).addMessage(methodDesc, ident,t,msg);
    }
    
    public void setEmitterStdTimerProperty(String methodDesc, int ident, int timestamp, String propertyName, String propertyValue) throws SCException
    {
    	emitters.get(new Integer(ident)).setEmitterStdTimerProperty(methodDesc, ident, timestamp, propertyName, propertyValue);
    }

    public void setEmitterTimerProperty(String methodDesc, int ident, int timestamp, String propertyName, String propertyValue) throws SCException
    {
		emitters.get(new Integer(ident)).setEmitterTimerProperty(methodDesc, ident, timestamp, propertyName, propertyValue);
    }
    
    public int getAgentId(Integer ident)
    {
    	return emitters.get(ident).agentId;
    }

    /**
     * Set the visible property of a given metric
     * @param metric the index identifier of the metric
     * @param visible true to set the metric visible, false to set it invisible
     */
    public void setTraceVisible(int metric, boolean visible)
    {
        traceVisible[metric] = visible;
    }

    /**
     * Get the visible property of a given metric
     * @param metric the index identifier of the metric
     * @return true if the metric is currently visible
     */
    public boolean isTraceVisible(int metric)
    {
        return traceVisible[metric];
    }
    
    /**
     * @return the application description (derived from the 'describe' element of the
     * underlying .task file)
     */
    public String getApplicationDescription()
    {
        return applicationDescription;
    }

    /**
     * @return the application image (derived from the 'image' attribute of the
     * 'application' element of the underlying .task file)
     */
    public String getApplicationImage()
    {
        return applicationImage;
    }

	/**
	 * Get whether this Modality is contains calls to foreground agents
	 */
	public boolean getForeground() {
	    return foreground;
	}//end method
	
	/**
	 * Set whether this Modality is contains calls to foreground agents
	 */
	public void setForeground(boolean b) {
	    foreground = b;
	}//end method
	
	/**
	 * Get the minimum visible value of the scale associated with a given metric
	 * @param metric the index identifier of the metric
	 * @return the minimun visible value of the scale
	 */
	public double getScaleMin(int metric)
	{
	    return scaleMins[metric];
	}
	
	/**
	 * Get the maximum visible value of the scale associated with a given metric
	 * @param metric the index identifier of the metric
	 * @return the maximun visible value of the scale
	 */
	public double getScaleMax(int metric)
	{
	    return scaleMaxs[metric];
	}
	
	/**
	 * Set the minimum visible value of the scale associated with a given metric
	 * @param metric the index identifier of the metric
	 * @param value the new minimum visible value
	 */
	public void setScaleMin(int metric, double value)
	{
	    scaleMins[metric] = value;
	}
	
	/**
	 * Set the maximum visible value of the scale associated with a given metric
	 * @param metric the index identifier of the metric
	 * @param value the new maximum visible value
	 */
	public void setScaleMax(int metric, double value)
	{
	    scaleMaxs[metric] = value;
	}
	
	/**
	 * Get the scale limit (maximum possible value) of the scale associated with a given metric
	 * @param metric the index identifier of the metric
	 * @return the scale limit
	 */
	public double getScaleLimit(int metric)
	{
	    return scaleLimits[metric];
	}
	
    /**
     * Get the current scale max/min locking on the scale associated with a given metric
     * @param metric the index identifier of the metric
     * @param max true to get the scale max locking, false to get the scale min locking
     * @return true if the scale max/min is locked, false if unlocked
     */
    public boolean getScaleLock(int metric, boolean max)
    {
        if (max)
        {
            return scaleMaxLocks[metric];
        }
        else
        {
            return scaleMinLocks[metric];
        }
    }
    
    /**
     * Set the max/min locking on the scale associated with a given metric
     * @param metric the index identifier of the metric
     * @param lock true to lock, false to unlock
     * @param max true to apply to scale maximum, false to apply to scale minimum
     */
    public void setScaleLock(int metric, boolean lock, boolean max)
    {
        if (max)
            scaleMaxLocks[metric] = lock;
        else
            scaleMinLocks[metric] = lock;
        
        getHarness().lockScale(metric, max, lock);
    }
    
    /**
     * @return the <code>activeCondition</code>
     */
    public Condition getActiveCondition()
    {
        return activeCondition;
    }

    /**
     * @return the <code>conditions</code> array.
     */
    public Vector<Condition> getConditions(int metric)
    {
        return conditions[metric];
    }

    /**
     * Gets one of the Load Monitors contained by this modality, identified by name
     * @param name the name of the required Load Monitor
     * @return the <code>Condition</code> identified by <code>name</code>
     */
    public Condition getCondition(String name)
    {
        for (int i=0; i<4; i++)
        {
            for (int j=0; j<conditions[i].size(); j++)
            {
                Condition condition = conditions[i].elementAt(j);

                if (condition.getName().equals(name))
                    return condition;
            }
        }
        return null;
    }

    /**
     * Gets one of the Load Monitors contained by this modality, identified by the cartesian
     * coordinates of its graphical display on the graph.
     * Naturally more than one Load Monitor may contain the specified coordinates. This method will
     * return the oldest such Load Monitor.
     * @param x the x component of the coordinates
     * @param y the y component of the coordinates
     * @return the <code>Condition</code> identified by <code>x, y</code>
     */
    public Condition findConditionContaining(int x, int y)
    {
        for (int i=0; i<conditions.length; i++)
        {
            for (int j=0; j<conditions[i].size(); j++)
            {
                if (((Condition)(conditions[i].elementAt(j))).contains(x, y))
                {
                    return (Condition)(conditions[i].elementAt(j));
                }
            }
        }

        return null;
    }

    /**
     * Add a <code>Condition</code> (Load Monitor) to this Modality's collection and
     * create a bar for it on the specified slider.
     * @param condition the <code>Condition</code> to be added.
     * @param slider the slider to which to add the bar.
     */
    public void add(Condition condition, Slider slider)
    {
        add (condition);

        condition.createBar(slider);
    }

    /**
     * Add a <code>Condition</code> (Load Monitor) to this Modality's collection
     * @param condition the <code>Condition</code> to be added.
     */
    public void add(Condition condition)
    {
        condition.setModality(this);

        conditions[condition.getType()].addElement(condition);
    }

    /**
     * Remove a <code>Condition</code> from this Modality's collection
     * @param condition the <code>Condition</code> to be removed.
     */
    public void remove(Condition condition)
    {
        conditions[condition.getType()].removeElement(condition);
    }

    /**
     * Find the first unused greek letter for a particular metric, lock that letter (render it unusable
     * by other Load Monitors), and return its index within <code>greek</code>.
	 * @param metric the index identifier of the metric (<code>USERCOUNT</code>, <code>THROUGHPUT</code>,
	 * <code>FAILS</code>, or <code>RESPONSE_TIME</code>).
	 * @return the index of the newly locked greek letter
	 */
	public int lockConditionName(int metric)
	{
	    int letter = 0;
	
	    while (letter < 24 && greekUsed[metric][letter]) letter++;
	
	    if (letter < 24)
	    {
	        greekUsed[metric][letter] = true;
	    }
	
	    return letter;
	}
	
	/**
	 * Lock a particular greek letter for a particular metric
	 * @param metric the index identifier of the metric (<code>USERCOUNT</code>, <code>THROUGHPUT</code>,
	 * <code>FAILS</code>, or <code>RESPONSE_TIME</code>).
	 * @param letter the index identifier of the greek letter to be locked
	 */
	public void lockConditionName(int metric, int letter)
	{
	    greekUsed[metric][letter] = true;
	}
	
	/**
	 * Unlock a particular greek letter for a particular metric
	 * @param metric the index identifier of the metric (<code>USERCOUNT</code>, <code>THROUGHPUT</code>,
	 * <code>FAILS</code>, or <code>RESPONSE_TIME</code>).
	 * @param letter the index identifier of the greek letter to be unlocked
	 */
	public void releaseConditionName(int metric, int letter)
	{
	    if (letter < greek.length)
	    {
	        greekUsed[metric][letter] = false;
	    }
	}

    /**
     * Get the index in <code>greek</code> of a particular letter
     * @param letter the greek letter whose index is required
     * @return the index of the specified letter
     */
    public static int indexOfGreekLetter(String letter)
    {
        for (int i=0; i<greek.length; i++)
        {
            if (greek[i].equals(letter))
            {
                return i;
            }
        }
        return -1;
    }

    /**
     * @return an array of 4 strings which are the first available greek
     * letter for each of the four metrics. Any metric which has no available
     * greek letters will have the empty String as its array member
     */
    public String [] getAvailableLetters()
    {
        String [] available = new String[4];

        int letter = 0;

        for (int i=0; i<4; i++)
        {
            letter = 0;

            while (letter < 24 && greekUsed[i][letter]) letter++;

            if (letter < 24)
            {
                available[i] = greek[letter];
            }
            else
            {
                available[i] = "";
            }
        }

        return available;
    }
    
    /**
     * Paint this Modality's collection of Load Monitors graphical representations
     * @param g the <code>Graphics</code> context with which to draw the Load Monitors
     * @param activate true if this method is being called as part of the process of setting one of the
     * Load Monitors active (i.e. moveable on the graph).
     * @param graphWidth the current width of the <code>Graph</code> on which the Load Monitors are drawn.
     */
    public void drawConditions(Graphics g, boolean activate, int graphWidth)
    {
        for (int i=0; i<4; i++)
            for (int j=0; j<conditions[i].size(); j++)
                ((Condition)(conditions[i].elementAt(j))).paint(g, activate, graphWidth);
    }

    /**
     * Paint the currently active Load Monitor (i.e. the one the user is currently dragging up
     * and down the graph).
     * @param g the <code>Graphics</code> context with which to draw the Load Monitor
     * @param graphWidth the current width of the <code>Graph</code> on which the Load Monitors are drawn.
     */
    public void paintActiveCondition(Graphics g, int graphWidth)
    {
        if (activeCondition != null)
            activeCondition.paint(g, false, graphWidth);
    }

    /**
     * Repaint the currently active Load Monitor. This method gets repeatedly called as the user
     * drags the Load Monitor up and down the graph.
     * @param image the background image against which to draw the moving Load Monitor
     * @param g the <code>Graphics</code> context with which to draw the Load Monitor
     */
    public void repaintActiveCondition(Image image, Graphics g)
    {
        if (activeCondition != null)
            activeCondition.moveLine(image, g);
    }

    /**
     * The graphical representation for each Load Monitor has two 'bars' (basically thin horizontal lines)
     * which appear on their corrsponding slider; one for the trigger value and one for the recover value.
     * This method creates these bars for all the Load Monitors on a particular metric.
     * @param slider the slider which will contain the bars.
     * @param type the index identifier of the metric (<code>USERCOUNT</code>, <code>THROUGHPUT</code>,
     * <code>FAILS</code>, or <code>RESPONSE_TIME</code>).
     */
    public void createConditionBars(Slider slider, int type)
    {
        for (int i=0; i<conditions[type].size(); i++)
            ((Condition)(conditions[type].elementAt(i))).createBar(slider);
    }

    /**
     * Used to immediately print a message to the Message Panel contained within the
     * Project StresserPanel
     */
    public void printMessageNow (String methodDesc, String s) throws SCException
    {
        getTest().addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(),getNiceName()+" : "+s));
    }
    
    /**
     * Responds to the user pressing a mouse button somewhere on the <code>Graph</code>.
     * This basically checks to see if the user clicks on a Load Monitor.
     * @param event the MouseEvent
     */
    public void graphMousePressed(java.awt.event.MouseEvent event)
    {
        Condition target = findConditionContaining(event.getX(), event.getY());

        if (target != null)
        {
            if (event.isMetaDown())
            {
                // Right mouse button
                target.popup(event);
            }
            else
            {
                // Left mouse button
                activeCondition = target;
                activeCondition.activate(true);
            }
        }
    }

    /**
     * Responds to the user releasing a mouse button somewhere on the <code>Graph</code>.
     * This basically de-activates the active Load Monitor if there was one.
     * @param event the MouseEvent
     */
    public void graphMouseReleased(java.awt.event.MouseEvent event)
    {
        if (activeCondition != null)
        {
            activeCondition.activate(false);
            activeCondition = null;
        }
    }

    /**
     * Responds to the user clicking a mouse button somewhere on the <code>Graph</code>.
     * A double click event on a Load Monitor should bring up the Load Monitor edit dialog.
     * @param event the MouseEvent
     */
    public void graphMouseClicked(java.awt.event.MouseEvent event)
    {
        if (event.getClickCount() > 1)
        {
            Condition target = findConditionContaining(event.getX(), event.getY());

            if (target != null)
                target.edit();
        }
    }

    /**
     * Responds to the user dragging the mouse across the <code>Graph</code>.
     * Basically moves the active Load Monitor if there is one.
     * @param event the MouseEvent
     */
    public void graphMouseDragged(java.awt.event.MouseEvent event)
    {
        if (activeCondition != null)
            activeCondition.move(event.getY());
    }

    /**
     * Checks to see if any of this Modality's Load Monitors have been triggered
     * or recovered.
     */
    public void checkConditions()
    {
        for (int i=0; i<4; i++)
            for (int j=0; j<conditions[i].size(); j++)
                ((Condition)(conditions[i].elementAt(j))).checkStatus();
    }
    

    
    
    /**
     * Write a Load Monitor breach/recovery to file
     * @param event the ConditionEvent describing the breach/recovery
     */
    public void log(ConditionEvent event)
    {
        getTest().log(event);
    }
    
    /**
     * Set the name of this Modality
     * @param name the name to be used for this Modality
     */
    public void setName(String name)
    {
        this.name = name;
       	getHarness().setName(name);
    }

    /**
     * Set the underlying .task file for this Modality
     * @param file the full path name of the .task file
     */
    public void setTaskFile(String file) throws ProjectConfigurationException
    {
		try
		{
			this.file = file;
			
			if (file.trim().length() > 0)
			{
				DocumentHelper helper = new DocumentHelper();
				setBehaviour(helper.convertDocumentToString(helper.fetchScapaDocFromXMLContainer(file, true)));
			}
			else
				throw new ProjectConfigurationException("Task file path is empty");
		}
		catch (Exception e)
		{
			throw new ProjectConfigurationException("Failed to read task file contents as valid task XML - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
    }

    /**
     * @return the full path name of this Modality's underlying .task file
     */
    public String getFile(){return file;}

    /**
     * @return the base name of this Modality's underlying .task file
     */
    public String getBaseName()
    {
    	if (file == null || file.trim().length() == 0)
    		return name;
        
    	String base = (new File(file)).getName();
    	
    	int lastDotIndex = base.lastIndexOf(".");
    	
    	if (lastDotIndex > 0)
    	    return base.substring(0, lastDotIndex);
    	else
    		return name;
    }

    /**
     * @return the name of the environment (application connector) of this Modality
     */
    public String getEnvironment()
    {
        return environment;
    }
    
    /**
     * Set the population size for this Modality
     * @param count the new population size
     */
    public void setCount(int count)
    {
        this.count = count;

        values[1] = String.valueOf(count);
        
       	getHarness().setPopulationSize();
    }

    public int getCount()
    {
        return count;
    }
    
	public void setCountExtra(int extra)
	{
    	artificial_count = getCount() + extra;
    	use_artificial_limit = artificial_count > count;
	}
	
	public int getCountExtra()
	{
		if (use_artificial_limit && artificial_count > getCount())
			return artificial_count - getCount();
		else
			return 0;
	}
    
    /**
     * Places the Modality in configuration mode (i.e. not running)
     */
    public void prepareForConfiguration()
    {
   		getHarness().prepareForConfiguration();
        
        timerManager.prepareForConfiguration();
        timerManager.deregisterAllEmitters();
        
        getPerfmonHarness().initialise();
        
        padding = false;
    }

    
    /**
     * Places the Modality in compilation mode.
     * Compilation mode covers the period of time between the user pressing the play
     * button and the resulting runtime engine staring its initialisation sequence.
     */
    public void prepareForCompilation()
    {
        isBroken = false;
        initialisationFailed = false;

        finitialiseSuccessCount = 0;
        finitialiseFailsCount = 0;

        stage = EDIT;

        toggling = false;

        activeTasks = 0;
        
        latestResponseTimeStamp = 0;
        latestResponseTime = -1;
        latestWaitTime = 0;
        latestFailsCount = 0;

        padding = false;
        
        lastRequestedCntlPeriod = -1;

        ramper.initialise(0);

        emitters = new Hashtable<Integer, Emitter>();
        
        variableSymbolsMap.clear();

   		getHarness().prepareForCompilation();
    }
    
    /**
     * Places the Modality in initialisation mode.
     * Initialisation mode covers the period of time between the runtime engine starting
     * and finishing its initialisation phase.
     */
    public void prepareForInitialisation()
    {
        isBroken = false;
        agent_number = 1;

		sleepTimeAdditions.clear();
        
   		getHarness().prepareForInitialisation();
    }

    /**
     * Places the Modality in initialisationCompleted mode (aka execution mode).
     * InitialisationCompleted mode covers the period of time between the runtime engine starting
     * and finishing its execution phase.
     */
    public void initialisationCompleted(String methodDesc, int timestamp) throws SCException
    {
    	activeTasks = 0;
    	
        if (initialisationFailed = finitialiseSuccessCount == 0)
        {
    		getHarness().initialisationFailure();
        }
        else
        {
    		getHarness().initialisationCompleted();
    		getStppdbHarness().testInitialisationCompleted(methodDesc, timestamp);
        }
    }
    
    public void showProgressFinitialisation(int failures)
    {
    }
   
    public void showProgressInitialisationCompleted()
    {
    }
    
    public void showProgressFinalisationCompleted()
    {
    }
    
    /**
     * Initiates a request to the runtime engine to update the ramp_wait variable for this Modality.
     * @param value the new ramping wait time in milliseconds
     */
    public void storeRamp(String methodDesc, int value) throws SCException
    {
    	if (eCoor != null)
    	{
	        if (value < 0)
	        	printMessageNow(methodDesc, "Ramping-Mode set to Auto-Ramping (" + (float)ramper.getAutoRampMultiplier()/1000.0 + " x 1st Response-Time)");
	        else
	        	printMessageNow(methodDesc, "Ramping-Mode set to User-Ramping (" + value + " ms)");
	        
	        eCoor.store(methodDesc, rampWaitVariableID, value);
    	}
    }

	public void setUseArtificialUserLimit(boolean b) 
	{
		use_artificial_limit = b;	
	}
	
	public boolean getUseArtificialLimit()
	{
		return use_artificial_limit;	
	}

	public void setArtificialUserLimit(int artificial_count) 
	{
		if (artificial_count < 0)
			artificial_count = 0;	

		if (artificial_count >= getCount())
			artificial_count = getCount()-1;
		
		this.artificial_count = artificial_count;
		
		getHarness().setArtificialUserLimit();
	}
	
	public int getArtificialUserLimit() 
	{
		if (artificial_count < 0)
			artificial_count = 0;	

		if (artificial_count >= getCount())
			artificial_count = getCount()-1;
		
		return getUseArtificialLimit() ? artificial_count : getCount();
	}

    /**
    * @return the captured think time (the total wait time in the execute block of the
    * underlying .task file) of this Modality
    */
    public int getCapturedThinkTime()
    {
        return capturedThinkTime;
    }
    
	/**
	 * Set the task sequential picker initial value 
	 */
	public void setTaskSeqPicker(int n) 
	{
		taskSequentialPickerValue = n;	
	}
	
	/**
	 * Get the task sequential picker initial value 
	 */
	public int getTaskSeqPicker() 
	{
		return taskSequentialPickerValue;
	}
	
    /**
     * Set the maximized property of this Modality
     * @param b set true to maximise, false to minimise
     */
    public void maximize(boolean b)
    {
        maximized = b;
    }

    /**
     * @return true if this Modality is maximised, false if minimised
     */
    public boolean isMaximized()
    {
        return maximized;
    }

    /**
     * @return the current <code>stage</code>. May be <code>EDIT</code>, <code>INITIALISE</code>,
     * <code>EXECUTE</code>, or <code>FINALISE</code>.
     */
    public int getStage()
    {
        return stage;
    }
    
    /**
     * Get the graph averaging period currently applied to a given metric
     * @param metric the index identifier of the metric
     * @return the graph averaging period (in seconds) for the specified metric. Zero indicates
     * auto averaging
     */
    public int getAveragePeriod(int metric)
    {
        return averagePeriods[metric];
    }

    /**
     * Get the colour used to display a given metric
     * @param metric the index identifier of the metric
     * @return the colour used to display the specified metric
     */
    public static Color getMetricColor(int metric)
    {
        return metricColors[metric];
    }
    
    public static void setMetricColor(int metric, Color color)
    {
        metricColors[metric] = new Color(color.getRGB());
    }    

    /**
     * Get the name used to describe a given metric
     * @param metric the index identifier of the metric
     * @return the metric name
     */
    public static String getMetricName(int metric)
    {
        return metricNames[metric];
    }

    /**
     * Get a description of the units currently being used to express a given metric
     * @param metric the index identifier of the metric
     * @return a description of the units
     */
    public String getMetricUnits(int metric)
    {
        if (metric == THROUGHPUT)
        {
            return throughputUnitDescriptions[throughputUnits];
        }
        else
        {
            return metricUnits[metric];
        }
    }

    /**
     * Get the index identifier of the scale (slider) used to display a given metric
     * @param metric the index identifier of the metric
     * @return the index identifier of the scale
     */
    public static int getMetricScale(int metric)
    {
        return metricScales[metric];
    }

    /**
     * @return the Color used to display GUI controls (useful for custom controls where
     * the usual color inheritance mechanism doesn't work).
     */
    public static Color getControlColor()
    {
        return SystemColor.control;
    }
    
    public void shutdown()
    {
    	
    }
    
    /**
    * A part of the compilation process wherein a check is performed that the user is
    * not trying to run a number of virtual users against a particular application connector
    * (environment) which exceeds the number of virtual users licensed for that application
    * connector. To do this a hashtable is created, keyed on application connector name and
    * containing the total population size across all modalities which use that application
    * connector. The hashtable is constructed by the Project and is then passed around all
    * the Modalities, each of which checks to see if its application connector is already
    * referenced in the hashtable in which case it basically adds its own population size to
    * the value already in there, otherwise it creates a new value based on its population
    * size.
    * @param hash the hashtable of total population sizes per application connector
    * @return the same hashtable as was passed in with this Modality's population size added
    */
    public Hashtable<String, Short> buildPopulationHash(Hashtable<String, Short> hash)
    {
        Short oldValue = (Short)hash.get(environment);

        if (oldValue == null)
        {
            hash.put(environment, new Short((short)count));
        }
        else
        {
            Short newValue = new Short((short)(oldValue.shortValue() + count));

            hash.remove(environment);

            hash.put(environment, newValue);
        }

        return hash;
    }
    
	public ArrayList<Pair> calculateUsersPerCluster(ArrayList<Cluster> clusters) throws CompileException
	{
		users_per_cluster = new ArrayList<Pair>();

		int population = getCount();
		int tot_users = 0;
		int tot_pc = 0;

		for (int i = 0; i < clusters.size(); i++)
		{
			Cluster cluster = (Cluster)clusters.get(i);
			Number o = user_placement.get(cluster.getName());

			if (o instanceof Integer) {
				int u = ((Integer)o).intValue();
				tot_users += u;
				
				if (u > 0) {
					if (!cluster.isValid()) {
						throw new CompileException("Users placed on invalid cluster \""+cluster.getName()+"\" (cluster has no hosts)");
					}//end if
					users_per_cluster.add(new Pair(cluster,((Integer)o)));
				}//end if
				
			}//end if
			
		}//end for

		int rem_population = population - tot_users;

		int[] usercounts = new int[clusters.size()];
		double[] remainders = new double[clusters.size()];

		//
		// Calculate all users as a percent of the remainder 
		//
		for (int i = 0; i < clusters.size(); i++) 
		{
			usercounts[i] = -1;
			remainders[i] = -1;

			Cluster cluster = (Cluster)clusters.get(i);
			Number o = user_placement.get(cluster.getName());

			if (o instanceof Byte) 
			{
				int pc = ((Byte)o).intValue();
				
				tot_pc += pc;

				int users = (int) (((double)rem_population) * (((double)pc) / ((double)100)));

				double rem = (((double)rem_population) * (((double)pc) / ((double)100)));
				rem = rem - ((double)users);

				if (users < 0) users = 0;

				usercounts[i] = users;
				remainders[i] = rem;

				tot_users += users;
				
			}
		}

		//
		// Distribute any remainder among the percent-allocated clusters
		//
		int rem_users = population - tot_users;
		int rem_pc = 100 - tot_pc;

		int proper_users = (int) (((double)rem_population) * (((double)rem_pc) / ((double)100)));

		for (int i = 0; i < (rem_users-proper_users); i++)
		{
			int x = 0;
			double rem = -1;

			//
			// Find the cluster with the highest remainder
			//	
			for (int n = 0; n < remainders.length; n++)
			{
				if (rem < remainders[n]) 
				{
					rem = remainders[n];
					x = n;
				}
			}

			if (rem == -1) 
			{
				//ScapaPlugin.DBG.warning("***Warning, remainder maximum is -1");
				proper_users = rem_users - i;
				break;
			}

			//
			// Allocate an extra user to cluster x
			//
			remainders[x] = -1;

			usercounts[x]++;
			tot_users++;
		}

		//
		// Add the percent-allocated clusters
		//		
		for (int i = 0; i < usercounts.length; i++)
		{
			if (usercounts[i] > 0)
			{
				Cluster cluster = (Cluster)clusters.get(i);

				if (!cluster.isValid())
					throw new CompileException("Users placed on invalid cluster \""+cluster.getName()+"\" (cluster has no hosts)");
				
				Pair p = new Pair(cluster,new Integer(usercounts[i]));
				users_per_cluster.add(p);
			} 
		}
		
		rem_users = proper_users;

		if (rem_users > 0) 
		{
			for (int i = 0; i < clusters.size(); i++) 
			{
				Cluster c = (Cluster)clusters.get(i);
			
				if (c.getName().equalsIgnoreCase(Cluster.ALL_HOSTS_NAME)) 
				{
					if (!c.isValid()) 
						throw new CompileException("Users placed on invalid cluster \""+c.getName()+"\" (cluster has no hosts)");

					
					Pair p = new Pair(c,new Integer(rem_users));
					users_per_cluster.add(p);
					break;
				}
			}
		}
		
		return users_per_cluster;
	}
    
	
    /**
     * Clear the compilation buffer ready for a new compilation
     */
    public void clearCompilationBuffer()
    {
        compilationBuffer = new StringBuffer();
    }

    /**
    * Append a string to the compilation buffer
    * @param string the string to append
    */
    public void buffer(String string)
    {
        if (!startLine)
        {
            compilationBuffer.append(" ");
        }

        compilationBuffer.append(string);

        startLine = false;
    }

    /**
    * Append a newline to the compilation buffer
    */
    public void bufferNewline()
    {
            compilationBuffer.append("\r\n");

            startLine = true;
    }

    /**
    * Append the specified task component (<code>ENVIRONMENT</code, <code>CONSTANTS</code>,
    * <code>VARIABLES</code>, <code>INITIALISE</code>, <code>EXECUTE<code>, or
    * <code>FINALISE</code>) to the compilation buffer.
    * @param component a string describing the component to append.
    */
    public void bufferComponent(String component) throws CompileException
    {
        if (component.equals("ENVIRONMENT"))
        {
            compilationBuffer.append(components[ENVIRONMENT]);
        }
        else if (component.equals("CONSTANTS"))
        {
            compilationBuffer.append(components[CONSTANTS]);
        }
        else if (component.equals("VARIABLES"))
        {
            compilationBuffer.append(components[VARIABLES]);
        }
        else if (component.equals("INITIALISE"))
        {
            compilationBuffer.append(components[INITIALISE]);
        }
        else if (component.equals("EXECUTE"))
        {
            compilationBuffer.append(components[EXECUTE]);
        }
        else if (component.equals("FINALISE"))
        {
            compilationBuffer.append(components[FINALISE]);
        }
        else
        {
            throw new CompileException("Unrecognized component " + component + " following INSERT");
        }
    }

    /**
     * Writes the contents of the compilation buffer into the .sea file.
     * @param sea a BufferedWriter wrapped around the .sea file.
     */
    public void flushCompilationBuffer(java.io.BufferedWriter sea) throws CompileException
    {
        try
        {
            sea.write(compilationBuffer.toString());

            compilationBuffer = new StringBuffer();
        }
        catch (java.io.IOException e)
        {
            throw new CompileException(e.getMessage());
        }
    }
    
    /**
     * Sets those properties of this Modality derived from the underlying .task file
     * (<code>applicationDescription</code>, <code>applicationImage</code>, and
     * <code>capturedThinkTime</code>). It is a little unfortunate that the current
     * state of the code means that the .task file has to be fully compiled in order
     * to extract these properties (It is primarily the <code>capturedThinkTime</code>
     * property which makes this necessary).
     */
    protected void setUsecaseProperties() throws CompileException
    {
    	//script task
    	/*
    	if (file== null) {
    		applicationDescription = "Thin Client";	
    		capturedThinkTime = 0;	
	        applicationImage = "applications/com.scapatech.generic.ThinClient/ThinClient.gif";
	        return;
    	}
    	*/
    	
        Holder h = new XMLHolder(this, getTest().logPickerIndices, getTest().logParameterValues, getTest().logApiCalls);

        h.compile(name, getBehaviour());
        
        applicationDescription = ((XMLHolder)h).getApplicationDescription();

        capturedThinkTime = ((XMLHolder)h).getThinkTime();

        if (capturedThinkTime > scaleLimits[RESPONSE_TIME]/2)
        {
            throw new CompileException("Captured Wait Time (" + ScapaTest.millis2Secs((int)capturedThinkTime) + " secs) exceeds max value (" + ScapaTest.millis2Secs((int)(scaleLimits[RESPONSE_TIME]/2)) + " secs)");
        }

        applicationImage = ((XMLHolder)h).getApplicationImage();
        
        encryptor = ((XMLHolder)h).getEncryptor();
        
        needsDecrypted = ((XMLHolder)h).needsDecrypted();
    }

    /**
     * Sets the <code>environment</code> property derived from the underlying .task file.
     */
    protected void setEnvironment() throws ProjectFileParseException
    {
    	// We're just trying to read the value of the 'application' attribute of the <usecase> element.
    	// We'll try a simple regex search applied to the top of the task xml first. This removes
    	// the overhead of having to actually open/parse the task.
    	
    	int TRUNC = 2056;
    	String xmlTop = getBehaviour();
    	int len = xmlTop.length();
    	
    	if (len > TRUNC)
    		xmlTop = xmlTop.substring(0, TRUNC);
    	
    	String regex = "\\sapplication=\"(.*?)\"\\s";
    	
		Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.MULTILINE).matcher(xmlTop);
		
		if (matcher.find() && matcher.group(1) != null)
			environment = matcher.group(1);
		else
		{
			// Quick regex search didn't work, we'll try the old way; parsing the task
	        try
	        {
	        	XMLHolder h = new XMLHolder(this, getTest().logPickerIndices, getTest().logParameterValues, getTest().logApiCalls);
		        environment = h.getEnvironmentName(getBehaviour());
		
		        if (environment.equals(""))
		            throw new ProjectFileParseException("No application specified in task file - " + file);
	        }
	        catch (CompileException e)
	        {
	        	throw new ProjectFileParseException(e.getMessage());
	        }
		}
    }

    /**
    * Performs a Modality level compilation token substitution.
    * This substitution works even if the substitable component is only a substring
    * of a longer literal string passed in through the <code>token</code> parameter
    * @param token a String containing a member of the <code>substitutables</code> array
    * @param i the index of the substitutable member in the <code>substitutables</code> array
    * @return what is passed in through <code>token</code> string with the substitutable component
    * replaced by its corresponding value from the <code>values</code> array
    */
    public String substitute(String token, int i)
    {
        int tokenStart = token.indexOf(substitutables[i]);

        int tokenEnd = tokenStart + substitutables[i].length();

        if (tokenEnd == token.length())
        {
            return token.substring(0, tokenStart) + values[i];
        }
        else
        {
            return token.substring(0, tokenStart) + values[i] + token.substring(tokenEnd);
        }
    }
    
    /**
     * Places the Modality in initiateFinalisation mode.
     * InitiateFinalisation mode covers the period of time between the user pressing the Stop
     * button and all currently active users completing their task.
     */
    public void requestStop(String methodDesc, int timestamp) throws SCException
    {
    	methodDesc += ".requestStop()";
    	
        finitialiseSuccessCount = 0;
        finitialiseFailsCount = 0;

   		getHarness().initiateFinalisation();
   		
   		getStppdbHarness().initiateFinalisation(methodDesc, timestamp);
   		
    	getHarness().enableControls(false);
    	
    	if (eCoor != null)
    	{
    		if (!modalityFinalisationInititated)
    		{
    			verbose(methodDesc, "Modality-Stop requested");
    			
    			modalityFinalisationInititated = true;
    			
    			if (!initialisationFailed)
    				eCoor.synchronisedControl(methodDesc, modeVariableID, 0, this);
    			else
    	            eCoor.modalityQuiet(methodDesc, this, timestamp);
    	        
    	        log(methodDesc, "Modality-Stop initiated");
    		}
    		else
    			warning(methodDesc, "Modality finalisation already initiated");
    	}
    }

    /**
     * The entry point into this Modality whereby a pause is initiated
     */
    public void pause() throws SCException
    {
    	String methodDesc = getClass().getSimpleName() + ".pause()";
    	
        if (finitialiseSuccessCount != 0)
        {
        	pausedMode = mode;
        	pausedCntl = ramper.isRamping() ? ramper.getTarget() : cntl;
        	
        	setDriveControl(methodDesc, quiet[mode]);
        }
    }

    /**
     * The entry point into this Modality whereby a restart (un-pause) is initiated
     */
    public void restart() throws SCException
    {
    	String methodDesc = getClass().getSimpleName() + ".restart()";
    	
        if (finitialiseSuccessCount != 0)
        	if (pausedMode == mode)
        		if (pausedCntl != quiet[mode])
        			setDriveControl(methodDesc, pausedCntl);
    }
    
    /**
     * Places the Modality in prepareForFinalisation mode.
     * PrepareForFinalisation mode covers the period of time between the runtime engine starting
     * its finalisation sequence and the runtime engine being destructed.
     */
    public void prepareForFinalisation()
    {
    	stopPadder();
        
   		getHarness().prepareForFinalisation();
    }


    /**
     * Start the <code>padderThread</code>
     * @param timeStamp initial value for timeStamp of dummy events
     */
    public void startPadder(long timeStamp)
    {
        if (padderThread == null)
        {
            padderThread = new Thread(paddergroup, new Padder());
        }

        padderTimeStamp = timeStamp;

		padderThread.setName("Modality:padderThread");
        padderThread.start();
    }

    /**
     * Cleanly stop the <code>padderThread</code>
     */
    public void stopPadder()
    {
        usurped = true;
        padding = false;
    }
    
    /**
     * Ensure that the next time the padderThread wakes up from its wee sleep it does not
     * then generate a dummy event. This method is invoked by reception of a real event
     * and the timeStamp of that real event can be used to ensure that the padder stays
     * in sync with the runtime engine
     */
    public void usurpPadder(long timeStamp)
    {
        padderTimeStamp = timeStamp;
        usurped = true;
    }
    
    /**
     * This inner class is simply a container for the code to be executed by the <code>padderThread</code>.
     * Its run method repeatedly sleeps for a second then calls pad().
     */
    class Padder implements Runnable
    {
        int store_size = -10;

        public void run()
        {
            padding = true;

			long realPadderTimeStamp = System.currentTimeMillis();

            while (padding)
            {
                usurped = false;

                try
                {
                    Thread.sleep(500);	// This ensures that no dynamic stores are missed out from hyades padding
                }
                catch (InterruptedException e){}
                
                if (padding && (System.currentTimeMillis() - realPadderTimeStamp) > 2000) 
                { 
                	pad();
                	realPadderTimeStamp += 1000;
                }
            }

            padderThread = null;
        }
    }
    
    protected void pad()
    {
        // Increment the dummy event timeStamp
        padderTimeStamp += 1000;
    }
    
    /**
     * Creates a new <code>Emitter</code> and places it in the <code>emitters</code> hashtable.
     * At runtime an <code>Emitter</code> is created for each virtual user generated by the runtime engine
     * which will run the task associated with this modality
     */
    public void prepareToRun(EventCoordinator eCoor, int ident)
    {
        this.eCoor = eCoor;
        this.ident = ident;
        
        timerManager.prepareToRun();
    }
    
    /**
     * Converts a value for a particular metric from the form in which it is stored
     * to the form in which it is displayed.
     * @param metric <code>USERCOUNT</code>, <code>THROUGHPUT</code>, <code>RESPONSE_TIME<code>,
     * or <code>FAILS</code>.
     * @param value the value to be converted.
     */
    public double storage2Display(int metric, float value)
    {
        switch (metric)
        {
            case THROUGHPUT:

                switch (throughputUnits)
                {
                    case TASKS_PER_SECOND:

                        return (double)value;

                    case TASKS_PER_MINUTE:

                        return (double)value * 60;

                    case TASKS_PER_HOUR:

                        return (double)value * (3600);
                }

            case RESPONSE_TIME:

                return (double)(ScapaTest.millis2Secs((int)value));

            default:

                return (double)value;
        }
    }

    /**
     * Converts a value for a particular metric from the form in which it is diplayed
     * to the form in which it is stored.
     * @param metric <code>USERCOUNT</code>, <code>THROUGHPUT</code>, <code>RESPONSE_TIME<code>,
     * or <code>FAILS</code>.
     * @param value the value to be converted.
     */
    public float display2Storage(int metric, double value)
    {
        switch (metric)
        {
            case THROUGHPUT:

                switch (throughputUnits)
                {
                    case TASKS_PER_SECOND:

                        return (float)value;

                    case TASKS_PER_MINUTE:

                        return (float) value / 60;

                    case TASKS_PER_HOUR:

                        return (float) value / 3600;
                }

            case RESPONSE_TIME:

                return (float)(ScapaTest.secs2Millis((float)value));

            default:

                return (float)value;
        }
    }

    /**
     * Converts a throughput in tasks/sec to whatever throughput units
     * are currently selected by the user.
     */
    public float calculateThroughput(float throughput)
    {
        switch (throughputUnits)
        {
            case TASKS_PER_SECOND:
                return throughput;

            case TASKS_PER_MINUTE:
                return throughput * 60;

            case TASKS_PER_HOUR:
                return throughput * 60 * 60;
        }

        return 0.0f;
    }

    /**
     * Converts a throughput in tasks/sec to whatever throughput units
     * are currently selected by the user.
     */
    public int calculatePeriod(double throughput)
    {
        switch (throughputUnits)
        {
            case TASKS_PER_SECOND:
                return ScapaTest.throughputPerSecond2Millis((float)throughput);
            case TASKS_PER_MINUTE:
                return ScapaTest.throughputPerMinute2Millis((float)throughput);
            case TASKS_PER_HOUR:
                return ScapaTest.throughputPerHour2Millis((float)throughput);
        }

        return 0;
    }
    
    public String displayThroughput(int millis)
    {
        switch (throughputUnits)
        {
            case TASKS_PER_SECOND:
                return "" + Utilities.round(ScapaTest.millis2ThroughputPerSecond(millis), 3) + " " + throughputUnitDescriptions[TASKS_PER_SECOND];
            case TASKS_PER_MINUTE:
            	return "" + Utilities.round(ScapaTest.millis2ThroughputPerMinute(millis), 3) + " " + throughputUnitDescriptions[TASKS_PER_MINUTE];
            case TASKS_PER_HOUR:
            	return "" + Utilities.round(ScapaTest.millis2ThroughputPerHour(millis), 3) + " " + throughputUnitDescriptions[TASKS_PER_HOUR];
        }
        return "";
    }
    
	public void log(String methodDescription, String msg) 
	{
		if (getTest() != null)
			getTest().log(methodDescription, msg);
		else
			new BaseFormattedLogger().log(methodDescription, msg);
	}

	public void error(String methodDescription, String msg)
	{
		if (getTest() != null)
			getTest().error(methodDescription, msg);
		else
			new BaseFormattedLogger().log(methodDescription, msg);
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
		if (getTest() != null)
			getTest().error(methodDescription, msg, t);
		else
			new BaseFormattedLogger().log(methodDescription, msg);
	}

	public void warning(String methodDescription, String msg) 
	{
		if (getTest() != null)
			getTest().warning(methodDescription, msg);
		else
			new BaseFormattedLogger().warning(methodDescription, msg);
	}

	public void warning(String methodDescription, String msg, Throwable t) 
	{
		if (getTest() != null)
			getTest().warning(methodDescription, msg, t);
		else
			new BaseFormattedLogger().warning(methodDescription, msg, t);
	}

	public void verbose(String methodDescription, String msg) 
	{
		if (getTest() != null)
			getTest().verbose(methodDescription, msg);
		else
			new BaseFormattedLogger().verbose(methodDescription, msg);
	}

	public void verbose(String methodDescription, String msg, Throwable t) 
	{
		if (getTest() != null)
			getTest().verbose(methodDescription, msg, t);
		else
			new BaseFormattedLogger().verbose(methodDescription, msg, t);
	}
	
	public void debug(String methodDescription, String msg) 
	{
		if (getTest() != null)
			getTest().debug(methodDescription, msg);
		else
			new BaseFormattedLogger().debug(methodDescription, msg);
	}

	public void debug(String methodDescription, String msg, Throwable t) 
	{
		if (getTest() != null)
			getTest().debug(methodDescription, msg, t);
		else
			new BaseFormattedLogger().debug(methodDescription, msg, t);
	}

	public void setLogLevel(int logLevel) 
	{
		if (getTest() != null)
			getTest().setLogLevel(logLevel);
	}

	public int getLogLevel() 
	{ 
		if (getTest() != null)
			return getTest().getLogLevel();
		else
			return new BaseFormattedLogger().getLogLevel();
	}
	
	public void tlog(String methodDescription, String msg, int type)
	{
		if (getTest() != null)
			getTest().tlog(methodDescription, msg, type);
		else
			new BaseFormattedLogger().tlog(methodDescription, msg, type);
	}

	public void flog(String methodDescription, String msg)
	{
		if (getTest() != null)
			getTest().flog(methodDescription, msg);
		else
			new BaseFormattedLogger().flog(methodDescription, msg);
	}

	
	public abstract void save(Document document) throws java.io.IOException;
	
	public void initialiseFromFile(String methodDesc, String file) throws ProjectConfigurationException
	{
		methodDesc += "::" + getClass().getSimpleName() + ".initialiseFromFile(" + file + ")";
		
        setTaskFile(file);

        initialise(getBaseName());
        
        log(methodDesc, "TestComponent '" + nicename + "' created");
	}
	
	public void initialiseFromTask(String methodDesc, String xml, String name) throws ProjectConfigurationException
	{
		methodDesc += "::" + getClass().getSimpleName() + ".initialiseFromTask()";
		
        setBehaviour(xml);

        initialise(name);
        
        log(methodDesc, "TestComponent '" + nicename + "' created");
	}

	private void initialise(String modalityName) throws ProjectConfigurationException
	{
        // Modality presentation name
        nicename = modalityName;
        name = HexData.stringToHexString(nicename);
        
		// Modality name is used as token within runtime program and must be valid .sea token
        if (!Utilities.isValidSeaToken(name))
            throw new ProjectConfigurationException("The task file base name \"" + name + "\" is not valid (only alphanumeric characters or the hyphen, or underscore characters are allowed)");

        try
        {
            setEnvironment();
            setUsecaseProperties();
            
            // Default think time is captured think time
    	    thinkTime = capturedThinkTime;

            // Set the maximum visible value in the task time scale to be twice the think time
            if (thinkTime * 2 > scaleMaxs[RESPONSE_TIME])
                scaleMaxs[RESPONSE_TIME] = thinkTime * 2;
        }
        catch (Exception e)
        {
            throw new ProjectConfigurationException("Task '" + nicename + "': " + e.getMessage());
        }
	}
	
	public void setModalityElement(String methodDesc, Element element) throws ProjectFileParseException, ProjectConfigurationException
	{
		methodDesc += "::" + getClass().getSimpleName() + ".setModalityElement";
		
        // Extract underlying .task file name from .test file and make it platform independent
		String file = Utilities.fixPath(element.getElementsByTagName("file").item(0).getFirstChild().getNodeValue());
		if (file != null && file.length() > 0 && new File(file).exists())
			setTaskFile(file);
		else
			debug(methodDesc, "Modality <file> element is " + (file==null?"Missing":"Empty"));
		
        // Extract underlying .task file name from .test file and make it platform independent
		try
		{
			file = Utilities.fixPath(element.getElementsByTagName("file").item(0).getFirstChild().getNodeValue());
			
			if (file.trim().length() > 0)
				setBehaviour((new DocumentHelper()).convertDocumentToString((new DocumentHelper()).fetchScapaDocFromXMLContainer(file, true)));
		}
		catch (DocumentHelperException e)
		{
			verbose(methodDesc, "Failed to get <behaviour> string from DOM element");
		}

        // Modality presentation name
		String tmpName = element.getAttribute("name");
		
		if (tmpName != null && !tmpName.equals(""))
		{
			name = tmpName;
			nicename = HexData.hexStringToString(name);
		}
		else
		{
			name = getBaseName();
	        nicename = name;
		}
		
        if (!Utilities.isValidSeaToken(name))
            throw new ProjectFileParseException("The file base name \"" + name + "\" is not valid (only alphanumeric characters or the hyphen, or underscore characters allowed)");

        try
		{
        	setEnvironment();
		}
        catch (Throwable t)
		{
        	try
			{
        		environment = element.getAttribute("connector");
        		
        		debug(methodDesc, "Environment (Connector) = " + environment);
			}
        	catch(Throwable tt)
			{
        		warning(methodDesc, "Environment (Connector) not set!");
			}
		}

        try
        {
            // Population size
            String countStr = element.getAttribute("population");
            if (!countStr.equals(""))
                count = Integer.valueOf(countStr).intValue();

            // Mode (driving metric)
            String modeStr = element.getAttribute("mode");
            if (modeStr.equals("PERIOD"))
            {
                mode = PERIOD_MODE;
                cntl = Integer.MAX_VALUE;
            }
            else if (modeStr.equals("NUMBER"))
            {
                mode = NUMBER_MODE;
                cntl = 0;
            }
            
            String cntlStr = element.getAttribute("cntl");
            if (!cntlStr.equals(""))
            {
            	cntl = Integer.valueOf(cntlStr);
            
            	if (getMode() == NUMBER_MODE)
            		getRamper().initialise(cntl);
            }
            	

            // Think time (wait time)
            String thinkStr = element.getAttribute("think");
            if (!thinkStr.equals(""))
                thinkTime = Integer.valueOf(thinkStr).intValue();

            // Throughput units
            String unitsStr = element.getAttribute("units");
            if (unitsStr.equals("TPS"))
                throughputUnits = TASKS_PER_SECOND;

            else if (unitsStr.equals("TPM"))
                throughputUnits = TASKS_PER_MINUTE;

            else if (unitsStr.equals("TPH"))
                throughputUnits = TASKS_PER_HOUR;

            else
                throughputUnits = TASKS_PER_SECOND;

            // Ramping
            ramper.autoRamp = new Boolean(element.getAttribute("ramp")).booleanValue();
            ramper.userRampPeriod = Integer.valueOf(element.getAttribute("ramp_wait")).intValue();
            ramper.autoRampMultiplier = (int)(1000 * Float.valueOf(element.getAttribute("ramp_mult")).floatValue());
            
            // Maximized or minimized
            maximized = (new Boolean(element.getAttribute("maximized"))).booleanValue();
            
			try 
			{
                autoresonate = Integer.valueOf(element.getAttribute("autoresonate")).intValue();
			}
			catch (Exception e)
			{
				// Don't need to do anything. Default value 1 will be used.
			}

			try 
			{
                bandwidth = Integer.valueOf(element.getAttribute("bandwidth")).intValue();
			}
			catch (Exception e)
			{
				// Don't need to do anything. Default value 0 will be used.
			}

			try 
			{
                scriptWaitMultiplier = Double.valueOf(element.getAttribute("wait_mult")).doubleValue();
			}
			catch (Exception e)
			{
				// Don't need to do anything. Default value 1 will be used.
			}

			try 
			{
				use_artificial_limit = (new Boolean(element.getAttribute("use_artificial"))).booleanValue();
			}
			catch (Exception e) {}

			try
			{
                artificial_count = Integer.valueOf(element.getAttribute("artificial_userlimit")).intValue();
			} 
			catch (Exception e) {}

			try
			{
                setTimerCutoff(Integer.valueOf(element.getAttribute("timer_cutoff")).intValue());
			} 
			catch (Exception e) {}

			try
			{
                setTaskSeqPicker(Integer.valueOf(element.getAttribute("task_seq_picker")).intValue());
			} 
			catch (Exception e) {}

            try
			{
            	setUsecaseProperties();
			}
            catch (Throwable t)
			{
            	verbose(methodDesc, "Modality Usecase Properties not set!");
			}

            // Metric preferences (should be one for each metric)
            NodeList preferences = element.getElementsByTagName("preferences");
            int prefsCount = preferences.getLength();
            for (int i=0; i<prefsCount; i++)
            {
                Element preference = (Element)(preferences.item(i));

                // Get the metric name
                String metricStr = preference.getAttribute("metric");

                // Determine the corresponding metric index
                int metric = -1;
                for (int j=0; j<metricXMLNames.length; j++)
                {
                    if (metricStr.equals(metricXMLNames[j]))
                    {
                        metric = j;
                        break;
                    }
                }
                if (metric == -1)
                {
                    throw new ProjectFileParseException("Unrecognized metric name \"" + metricStr + "\" in <preferences>");
                }

                // Visibility
                String visibleStr = preference.getAttribute("visible");
                if (!visibleStr.equals(""))
                    traceVisible[metric] = Boolean.valueOf(visibleStr).booleanValue();

                // Averaging period
                String periodStr = preference.getAttribute("period");
                if (!periodStr.equals(""))
                    averagePeriods[metric] = Integer.valueOf(periodStr).intValue();

                // Scale minimum
                String scaleMinStr = preference.getAttribute("scalemin");
                if (!scaleMinStr.equals(""))
                    scaleMins[metric] = Double.valueOf(scaleMinStr).doubleValue();

                // Scale maximum
                String scaleMaxStr = preference.getAttribute("scalemax");
                if (!scaleMaxStr.equals(""))
                    scaleMaxs[metric] = Double.valueOf(scaleMaxStr).doubleValue();

                if (metric != THINK)
                {
                    // Scale min locked
                    String minLockedStr = preference.getAttribute("minLocked");
                    if (!minLockedStr.equals(""))
                        scaleMinLocks[metric] = Boolean.valueOf(minLockedStr).booleanValue();

                    // Scale max locked
                    String maxLockedStr = preference.getAttribute("maxLocked");
                    if (!maxLockedStr.equals(""))
                        scaleMaxLocks[metric] = Boolean.valueOf(maxLockedStr).booleanValue();
                }
            }
            
            setScriptElements(element.getElementsByTagName("script"));
            
            setTimerElements(element.getElementsByTagName("timer"));
            
            // Load Monitors (aka Conditions)
            NodeList conditionNodes = element.getElementsByTagName("condition");
            int conditionsCount = conditionNodes.getLength();
            for (int i=0; i<conditionsCount; i++)
            {
                Element conditionElement = (Element)(conditionNodes.item(i));

                add(new Condition(conditionElement, this));
            }
            
            // User placement
            NodeList placement = element.getElementsByTagName("modality_placement");
            int placementsCount = placement.getLength();
            for (int i=0; i<placementsCount; i++)
            {
                //Element placementElement = (Element)(placement.item(i));

        	    NodeList cplacement = element.getElementsByTagName("cluster_placement");
        	    int cPlacementsCount = cplacement.getLength();
    	        for (int n=0; n<cPlacementsCount; n++)
	            {
	                Element cplacementElement = (Element)(cplacement.item(n));
					
	
					String cluster_name = cplacementElement.getAttribute("name");
					if (cluster_name.length() > 0)
					{
						String type = cplacementElement.getAttribute("type");
						String value = cplacementElement.getAttribute("value");
					
						if (type.equalsIgnoreCase("PERCENT")) 
						{
							try
							{
								user_placement.put(cluster_name, new Byte(value));
							}
							catch (Exception e)
							{
								warning(methodDesc, "Invalid cluster percent value " + value);
							}
						}
						else 
						{
							try 
							{
								user_placement.put(cluster_name, new Integer(value));
							}
							catch (Exception e)
							{
								warning(methodDesc, "Invalid cluster users value " + value);
							}
						}				
					}
					else
						warning(methodDesc, "Invalid cluster name '" + cluster_name + "'");
	            }
            }
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }
	}
	
	public void setModalityElementFromProps(String methodDesc, String name, int population, int additional, int taskSeqPickerStartIndex, int initConcurrency, int finiConcurrency, String taskXML) throws ProjectFileParseException
	{
		methodDesc += "::" + getClass().getSimpleName() + ".setModalityElementFromProps";
		
		setBehaviour(taskXML);
		
		nicename = name;
		this.name = HexData.stringToHexString(nicename);
		
        if (!Utilities.isValidSeaToken(name))
            throw new ProjectFileParseException("The file base name \"" + name + "\" is not valid (only alphanumeric characters or the hyphen, or underscore characters allowed)");

        try
		{
        	setEnvironment();
		}
        catch (Throwable t)
		{
        	warning(methodDesc, "Environment (Connector) not set!");
		}
        
        try
        {
        	count = population;
        	//mode = DocumentHelper.getDomAttribute(element, "drivingMetric", (getMode() == NUMBER_MODE ? "concurrency" : "throughput")).equalsIgnoreCase("concurrency") ? NUMBER_MODE : PERIOD_MODE;	// Mode (driving metric - concurrency or throughput)
        	//cntl = mode == PERIOD_MODE ? Integer.MAX_VALUE : 0;
        	//thinkTime = DocumentHelper.getDomNumericAttribute(element, "waitTime", getThinkTime());	// Think time
        	
        	//ramper.setAutomatic(DocumentHelper.getDomAttribute(element, "rampMode", ramper.isAutomatic() ? "auto":"user").equalsIgnoreCase("auto"));	// Ramp Mode
        	//if (ramper.isAutomatic())
        	//	rampMultiplier = DocumentHelper.getDomNumericAttribute(element, "rampValue", getRampMultiplier());
        	//else
        	//	rampWaitMillis = DocumentHelper.getDomNumericAttribute(element, "rampValue", (int)getRampWait());
        	
        	//autoresonate = DocumentHelper.getDomNumericAttribute(element, "autoresonate", getAutoresonate());
        	//bandwidth = DocumentHelper.getDomNumericAttribute(element, "bandwidth", getBandwidth());
        	//wait_mult = DocumentHelper.getDomDoubleAttribute(element, "waitMultiplier", getWaitMultiplier());
        	
        	setCountExtra(additional);
        	
        	setTaskSeqPicker(taskSeqPickerStartIndex);
        	
            try
			{
            	setUsecaseProperties();
			}
            catch (Throwable t)
			{
            	verbose(methodDesc, "Modality Usecase Properties not set!");
			}
            
            // Clusters allocation
            /*
            try
            {
            	Element cam = (Element)element.getElementsByTagName("cluster_allocation_manager").item(0);
            	
            	NodeList placements = cam.getElementsByTagName("cluster_allocation");
            	
            	for (int i=0; i<placements.getLength(); i++)
            	{
            		Element placementElement = (Element)placements.item(i);
            		
					String cluster_name = placementElement.getAttribute("name");

					if (cluster_name.length() > 0)
					{
						String type = placementElement.getAttribute("type");
						String value = placementElement.getAttribute("value");
						
						if (type.equalsIgnoreCase("PERCENT"))
							user_placement.put(cluster_name, new Byte(value));
						else
							user_placement.put(cluster_name, new Integer(value));
					}
            	}
            }
            catch (Throwable t)
            {
            	verbose(methodDesc, "Failed to get clusters allocation from DOM element", t);
            }
            */
        }
        catch (Exception e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }
        
	}
	
	public void setModalityElementFromState(String methodDesc, Element element) throws ProjectFileParseException
	{
		methodDesc += "::" + getClass().getSimpleName() + ".setModalityElementFromState";
		
		try
		{
			// Here we're trying to open a usecase element which is not the document element
			// This is a problem because the necessary methods in DocumentHelper (to handle Scapa's special text node encoding) only work on Documents, so...
			
			Element usecaseElement = (Element)element.getElementsByTagName("usecase").item(0);	// Find the usecase element
			
			Document doc = usecaseElement.getOwnerDocument();									// Store its parent document
			
			Element docElement = doc.getDocumentElement();										// And store its document element
			
			doc.replaceChild(usecaseElement, docElement);										// Set the usecase element as the document element
			
	        setBehaviour((new DocumentHelper()).convertDocumentToString(doc));					// This allows us to invoke the required method in DocumentHelper
	        
	        doc.replaceChild(docElement, doc.getDocumentElement());								// Finally set the document element back as it was (leave the document as we found it)
		}
		catch (Exception e)
		{
			verbose(methodDesc, "Failed to get <behaviour> string from DOM element");
		}

        // Modality presentation name
		nicename = element.getAttribute("name");
		name = HexData.stringToHexString(nicename);
		
        if (!Utilities.isValidSeaToken(name))
            throw new ProjectFileParseException("The file base name \"" + name + "\" is not valid (only alphanumeric characters or the hyphen, or underscore characters allowed)");

        try
		{
        	setEnvironment();
		}
        catch (Throwable t)
		{
        	try
			{
        		environment = element.getAttribute("connector");
        		
        		debug(methodDesc, "Environment (Connector) = " + environment);
			}
        	catch(Throwable tt)
			{
        		warning(methodDesc, "Environment (Connector) not set!");
			}
		}

        try
        {
        	count = DocumentHelper.getDomNumericAttribute(element, "populationSize", getCount());	// Population size
        	mode = DocumentHelper.getDomAttribute(element, "drivingMetric", (getMode() == NUMBER_MODE ? "concurrency" : "throughput")).equalsIgnoreCase("concurrency") ? NUMBER_MODE : PERIOD_MODE;	// Mode (driving metric - concurrency or throughput)
        	cntl = mode == PERIOD_MODE ? Integer.MAX_VALUE : 0;
        	thinkTime = DocumentHelper.getDomNumericAttribute(element, "waitTime", getThinkTime());	// Think time
        	
        	if ((ramper.autoRamp = DocumentHelper.getDomAttribute(element, "rampMode", ramper.autoRamp ? "auto":"user").equalsIgnoreCase("auto")))
        		ramper.autoRampMultiplier = DocumentHelper.getDomNumericAttribute(element, "rampValue", ramper.autoRampMultiplier);
        	else
        		ramper.userRampPeriod = DocumentHelper.getDomNumericAttribute(element, "rampValue", ramper.userRampPeriod);
        	
        	autoresonate = DocumentHelper.getDomNumericAttribute(element, "autoresonate", getAutoresonate());
        	bandwidth = DocumentHelper.getDomNumericAttribute(element, "bandwidth", getBandwidth());
        	scriptWaitMultiplier = DocumentHelper.getDomDoubleAttribute(element, "waitMultiplier", getScriptWaitMultiplier());
        	
        	setCountExtra(DocumentHelper.getDomNumericAttribute(element, "extra", getCountExtra()));
        	//artificial_count = count + DocumentHelper.getDomNumericAttribute(element, "extra", getArtificialUserLimit());
        	//use_artificial_limit = artificial_count > count;
        	
        	setTaskSeqPicker(DocumentHelper.getDomNumericAttribute(element, "task_seq_pick", getTaskSeqPicker()));
        	
            try
			{
            	setUsecaseProperties();
			}
            catch (Throwable t)
			{
            	verbose(methodDesc, "Modality Usecase Properties not set!");
			}
            
            // Clusters allocation
            try
            {
            	Element cam = (Element)element.getElementsByTagName("cluster_allocation_manager").item(0);
            	
            	NodeList placements = cam.getElementsByTagName("cluster_allocation");
            	int placementsCount = placements.getLength();
            	
            	for (int i=0; i<placementsCount; i++)
            	{
            		Element placementElement = (Element)placements.item(i);
            		
					String cluster_name = placementElement.getAttribute("name");

					if (cluster_name.length() > 0)
					{
						String type = placementElement.getAttribute("type");
						String value = placementElement.getAttribute("value");
						
						if (type.equalsIgnoreCase("PERCENT"))
							user_placement.put(cluster_name, new Byte(value));
						else
							user_placement.put(cluster_name, new Integer(value));
					}
            	}
            }
            catch (Throwable t)
            {
            	verbose(methodDesc, "Failed to get clusters allocation from DOM element", t);
            }
        }
        catch (Exception e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }
	}
	
	/*
	public void setModalityElementFromQuery(StppdbQuery element) throws ProjectFileParseException
	{
		String methodDesc = getClass().getSimpleName() + "::setModalityElementFromState";
		
		try
		{
			// Here we're trying to open a usecase element which is not the document element
			// This is a problem because the necessary methods in DocumentHelper (to handle Scapa's special text node encoding) only work on Documents, so...
			
			Element usecaseElement = (Element)element.getElementsByTagName("usecase").item(0);	// Find the usecase element
			
			Document doc = usecaseElement.getOwnerDocument();									// Store its parent document
			
			Element docElement = doc.getDocumentElement();										// And store its document element
			
			doc.replaceChild(usecaseElement, docElement);										// Set the usecase element as the document element
			
	        behaviour = (new DocumentHelper()).convertDocumentToString(doc);					// This allows us to invoke the required method in DocumentHelper
	        
	        doc.replaceChild(docElement, doc.getDocumentElement());								// Finally set the document element back as it was (leave the document as we found it)
		}
		catch (Exception e)
		{
			verbose(methodDesc, "Failed to get <behaviour> string from DOM element");
		}

        // Modality presentation name
		nicename = element.getAttribute("name");
		name = HexData.stringToHexString(nicename);
		
        if (!Utilities.isValidSeaToken(name))
            throw new ProjectFileParseException("The file base name \"" + name + "\" is not valid (only alphanumeric characters or the hyphen, or underscore characters allowed)");

        try
		{
        	setEnvironment();
		}
        catch (Throwable t)
		{
        	try
			{
        		environment = element.getAttribute("connector");
        		
        		debug(methodDesc, "Environment (Connector) = " + environment);
			}
        	catch(Throwable tt)
			{
        		warning(methodDesc, "Environment (Connector) not set!");
			}
		}

        try
        {
        	count = DocumentHelper.getDomNumericAttribute(element, "populationSize", getCount());	// Population size
        	mode = DocumentHelper.getDomAttribute(element, "drivingMetric", (getMode() == NUMBER_MODE ? "concurrency" : "throughput")).equalsIgnoreCase("concurrency") ? NUMBER_MODE : PERIOD_MODE;	// Mode (driving metric - concurrency or throughput)
        	cntl = mode == PERIOD_MODE ? Integer.MAX_VALUE : 0;
        	thinkTime = DocumentHelper.getDomNumericAttribute(element, "waitTime", getThinkTime());	// Think time
        	
        	ramper.setAutomatic(DocumentHelper.getDomAttribute(element, "rampMode", ramper.isAutomatic() ? "auto":"user").equalsIgnoreCase("auto"));	// Ramp Mode
        	if (ramper.isAutomatic())
        		rampMultiplier = DocumentHelper.getDomNumericAttribute(element, "rampValue", getRampMultiplier());
        	else
        		rampWaitMillis = DocumentHelper.getDomNumericAttribute(element, "rampValue", (int)getRampWait());
        	
        	autoresonate = DocumentHelper.getDomNumericAttribute(element, "autoresonate", getAutoresonate());
        	bandwidth = DocumentHelper.getDomNumericAttribute(element, "bandwidth", getBandwidth());
        	wait_mult = DocumentHelper.getDomDoubleAttribute(element, "waitMultiplier", getWaitMultiplier());
        	
        	setCountExtra(DocumentHelper.getDomNumericAttribute(element, "extra", getCountExtra()));
        	//artificial_count = count + DocumentHelper.getDomNumericAttribute(element, "extra", getArtificialUserLimit());
        	//use_artificial_limit = artificial_count > count;
        	
        	setTaskSeqPicker(DocumentHelper.getDomNumericAttribute(element, "task_seq_pick", getTaskSeqPicker()));
        	
            try
			{
            	setUsecaseProperties();
			}
            catch (Throwable t)
			{
            	verbose(methodDesc, "Modality Usecase Properties not set!");
			}
            
            // Clusters allocation
            try
            {
            	Element cam = (Element)element.getElementsByTagName("cluster_allocation_manager").item(0);
            	
            	NodeList placements = cam.getElementsByTagName("cluster_allocation");
            	
            	for (int i=0; i<placements.getLength(); i++)
            	{
            		Element placementElement = (Element)placements.item(i);
            		
					String cluster_name = placementElement.getAttribute("name");

					if (cluster_name.length() > 0)
					{
						String type = placementElement.getAttribute("type");
						String value = placementElement.getAttribute("value");
						
						if (type.equalsIgnoreCase("PERCENT"))
							user_placement.put(cluster_name, new Byte(value));
						else
							user_placement.put(cluster_name, new Integer(value));
					}
            	}
            }
            catch (Throwable t)
            {
            	verbose(methodDesc, "Failed to get clusters allocation from DOM element", t);
            }
        }
        catch (Exception e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }
	}
	*/
	
	protected void setScriptElements(NodeList scriptNodes)
	{
		int count = scriptNodes.getLength();
		Element scriptElement;
		
		scriptNamesList.clear();
		
        for (int i=0; i<count; i++)
        {
        	scriptElement = (Element)(scriptNodes.item(i));
        	//scriptsList.add(new Script(scriptElement.getAttribute("cmd"), scriptElement.getAttribute("name")));
        	scriptNamesList.add(scriptElement.getAttribute("name"));
        }
	}

	protected void setTimerElements(NodeList timerNodes)
	{
		int count = timerNodes.getLength();
		
        for (int i=0; i<count; i++)
            timerManager.setPreference((Element)(timerNodes.item(i)));
	}
	
	/**
     * Save this modality by creating an element in the document passed in
     * @param document the document in which this modality should be saved
     */
    public Element getModalityElement(Document document) throws java.io.IOException
    {
    	String methodDesc = getClass().getSimpleName() + "::getModalityElement";
    	
        // Create the 'modality' element and add it to the document
        Element docElement = document.getDocumentElement();
        Element element = document.createElement("modality");
        docElement.appendChild(element);
        
        element.setAttribute("connector", getEnvironment());
        element.setAttribute("population", String.valueOf(count));
        element.setAttribute("mode", mode == PERIOD_MODE ? "PERIOD" : "NUMBER");
        element.setAttribute("think", String.valueOf(thinkTime));
        element.setAttribute("autoresonate", String.valueOf(autoresonate));
        element.setAttribute("bandwidth", String.valueOf(bandwidth));
        element.setAttribute("wait_mult", String.valueOf(scriptWaitMultiplier));
        element.setAttribute("artificial_userlimit", String.valueOf(artificial_count));
        element.setAttribute("use_artificial", String.valueOf(use_artificial_limit));
        element.setAttribute("timer_cutoff", String.valueOf(getTimerCutoff()));
        element.setAttribute("task_seq_picker", String.valueOf(getTaskSeqPicker()));
        
        // Throughput (Task Rate) units
        switch (throughputUnits)
        {
            case TASKS_PER_SECOND:
                element.setAttribute("units", "TPS");
                break;

            case TASKS_PER_MINUTE:
                element.setAttribute("units", "TPM");
                break;

            case TASKS_PER_HOUR:
                element.setAttribute("units", "TPH");
                break;
        }

        element.setAttribute("ramp", String.valueOf(ramper.getAutoRamp()));
        element.setAttribute("ramp_wait", String.valueOf(ramper.getUserRampPeriod()));
        element.setAttribute("ramp_mult", String.valueOf(((double)ramper.getAutoRampMultiplier())/1000));
        
        element.setAttribute("maximized", String.valueOf(maximized));

        Element fileElement = document.createElement("file");
        element.appendChild(fileElement);
        if (file == null) 
		{
	        fileElement.appendChild(document.createTextNode(""));
	        element.setAttribute("name", String.valueOf(getName()));
		}
		else 
	        fileElement.appendChild(document.createTextNode(Utilities.fixPath(file)));

        // Metric preferences
        for (int i=0; i<metricXMLNames.length; i++)
        {
            Element preferenceElement = document.createElement("preferences");

            preferenceElement.setAttribute("metric", metricXMLNames[i]);
            preferenceElement.setAttribute("visible", String.valueOf(traceVisible[i]));
            preferenceElement.setAttribute("period", String.valueOf(averagePeriods[i]));

            if (i<4)    // Avoid setting scale preferences for think time
            {
                preferenceElement.setAttribute("scalemin", String.valueOf(scaleMins[i]));
                preferenceElement.setAttribute("scalemax", String.valueOf(scaleMaxs[i]));
                preferenceElement.setAttribute("minLocked", String.valueOf(scaleMinLocks[i]));
                preferenceElement.setAttribute("maxLocked", String.valueOf(scaleMaxLocks[i]));
            }

            element.appendChild(preferenceElement);
        }
        
        timerManager.save(element, document);

        for (int i=0; i<4; i++)
            for (int j=0; j<conditions[i].size(); j++)
                element.appendChild(((Condition)(conditions[i].elementAt(j))).save(document));

        Element modalityPlacementElement = document.createElement("modality_placement");
        element.appendChild(modalityPlacementElement);

        ArrayList<String> keys = new ArrayList<String>(user_placement.keySet());
		for (int i = 0; i < keys.size(); i++ ) 
		{
	        Element clusterPlacementElement = document.createElement("cluster_placement");
	        clusterPlacementElement.setAttribute("name",keys.get(i).toString());
	        Number o = user_placement.get(keys.get(i));
	        
	        if (o instanceof Byte) 
	        {
	        	Byte x = (Byte)o;
	 	        clusterPlacementElement.setAttribute("type","PERCENT");
	        	clusterPlacementElement.setAttribute("value",String.valueOf(x));
	        	modalityPlacementElement.appendChild(clusterPlacementElement);
	        }
	        else 
	        {
	        	Integer x = (Integer)o;
	 	        clusterPlacementElement.setAttribute("type","USERS");
	        	clusterPlacementElement.setAttribute("value",String.valueOf(x));
	        	modalityPlacementElement.appendChild(clusterPlacementElement);
	        }
		}
        
        NodeList placement = element.getElementsByTagName("modality_placement");
        int placementsCount = placement.getLength();
        
        for (int i=0; i<placementsCount; i++)
        {
            //Element placementElement = (Element)(placement.item(i));

    	    NodeList cplacement = element.getElementsByTagName("cluster_placement");
    	    int cPlacementsCount = cplacement.getLength();
    	    
	        for (int n=0; n<cPlacementsCount; n++)
            {
                Element cplacementElement = (Element)(cplacement.item(n));
				
				String cluster_name = cplacementElement.getAttribute("name");
				if (cluster_name.length() > 0) 
				{
					String type = cplacementElement.getAttribute("type");
					String value = cplacementElement.getAttribute("value");
					if (type.equalsIgnoreCase("PERCENT")) 
					{
						try 
						{
							user_placement.put(cluster_name, new Byte(value));
						}
						catch (Exception e) 
						{
							warning(methodDesc, "Invalid cluster-allocation percent value " + value, e);
						}
					}
					else
					{
						try 
						{
							user_placement.put(cluster_name, new Integer(value));
						}
						catch (Exception e) 
						{
							warning(methodDesc, "Invalid cluster-allocation users value " + value, e);
						}
					}				
				}
				else 
				{
					warning(methodDesc, "Invalid cluster name:[" + cluster_name + "]");
				}
            }
        }
        
        return element;
    }
    
    protected String getRunnableBehaviour() throws CompileException
    {
    	return getBehaviour();
    }
    
    /**
     * Populate the <code>values</code> array with the appropriate
     * values from the current configuration of this Modality.
     * @return false if the underlying .task file of this Modality
     * has a group with uses an unwrapped index picker in combination
     * with this Modality having a population size exceeding the
     * number of variants in that group, and the user has elected not
     * to continue under these circumstances, else returns true.
     */
    public boolean setSubstitutables(boolean run) throws CompileException
    {
    	// The XMLHolder compiles the underlying .task file into .sea format fragments
    	Holder h = new XMLHolder(this, getTest().logPickerIndices, getTest().logParameterValues, getTest().logApiCalls);
        h.compile(name, run ? getRunnableBehaviour() : getBehaviour());
        
        if (!checkPopulation((XMLHolder)h))
        	return false;
        	
        // Populate the components array with the comiled .sea fragments
        components[ENVIRONMENT] = h.getEnvironment();
        components[CONSTANTS] = h.getConstants();
        components[VARIABLES] = h.getVariables();
        components[INITIALISE] = h.getInitialise();
        components[EXECUTE] = h.getExecute();
        components[FINALISE] = h.getFinalise();

        // Populate the values array with Modality specific values
        values[0] = name;
        values[1] = String.valueOf(count);
        values[2] = String.valueOf(mode);
        values[3] = String.valueOf(thinkTime);

        /*  Values for the substitutables __G_PLACEMENT and __G_PLACEMENT_VISIBLE facilitate
            optimisations of the runtime engine regarding whether certain task variables are
            declared local or global when there is only a single machine controller. */
        if (getTest().getMachinesCount() <= 1)
        {
            values[4] = "2";
            values[5] = "3";
        }
        else
        {
            values[4] = "4";
            values[5] = "5";
        }

        //Whether this modality is a foreground agent or not
        if (foreground) {
            values[6] = "8"; //is a foreground agent
        } else {
            values[6] = "0"; //not a foreground agent
        }//end if

        
        //ramping wait time
        /*
        boolean useTestControllerNotEngineForAllRamping = true;
        if (useTestControllerNotEngineForAllRamping || ramper.getAutoRamp())
            values[7] = "-1"; //autoramping mode
        else
            values[7] = "" + ramper.getUserRampPeriod(); //the ramping wait time in milliseconds

        values[8] = "" + ramper.getAutoRampMultiplier();
       	*/
        
        // Always set engine's ramping to user-ramping with a ramp period of 0 (i.e. effectively switch engine ramping off altogether - the TestController will do all the ramping).
        values[7] = "0";
        values[8] = "0";

		// the number of clusters
		values[9] = " int "+users_per_cluster.size()+" ";
		values[10] = "";
		for (int i = 0; i < users_per_cluster.size(); i++) {
			Pair p = (Pair)users_per_cluster.get(i);
			Cluster c = (Cluster)p.first;
			Integer n = (Integer)p.last;

			getTest().buildValidClustersIndex();
			ArrayList<Cluster> clusters = getTest().getValidClustersIndex();
			int index = clusters.indexOf(c);
			
			if (index == -1) {
				throw new CompileException("Task \""+getName()+"\" has users placed on invalid cluster \""+c.getName()+"\"");
			}//end if

			values[10] = values[10]+" int "+n+", int "+index+",  ! users, cluster index\n";
	    }//end for
	    values[11] = String.valueOf(autoresonate);

	    values[12] = String.valueOf(bandwidth);
	    values[13] = String.valueOf( (int) (1000.0d * scriptWaitMultiplier) );

	    values[14] = String.valueOf(getArtificialUserLimit());

	    values[15] = String.valueOf(getTimerCutoff());

		// Task Sequential Picker
	    values[16] = String.valueOf(taskSequentialPickerValue-1);

	    values[17] = nicename;

        return true;
    }    
    
    protected boolean checkPopulation(XMLHolder holder) throws CompileException
    {
        // Check to see if population size exceeds variant count of any groups with unwrapped index picker
    	
	    try
	    {
	        holder.checkPopulation(count);
	        return true;
	    }
	    catch (CompileException e)
	    {
            return false;
	    }
    }
        
    public SSTimerManager getSubSequenceTimerManager()
    {
        return (SSTimerManager)getTimerManager();
    } 
    
    public int registerScript(String name)
    {
    	int index = scriptNamesList.indexOf(name);
    	
    	if (index<=0)
    	{
    		scriptNamesList.add(name);
    		index = scriptNamesList.size() - 1;
    	}
    	
    	return index;
    }
    
    public String getScript(int index)
    {
    	return scriptNamesList.get(index);
    }
    
    public int getScriptsCount()
    {
    	return scriptNamesList.size();
    }

    /**
     * Set the graph averaging period to be applied to a given metric
     * @param metric the index identifier of the metric
     * @param period the new averaging period (in seconds) for the metric(zero to set auto averaging)
     */
    public void setAveragePeriod(int metric, int period)
    {
        averagePeriods[metric] = period;

        try
        {
            if (metric == RESPONSE_TIME)
                timerManager.updateTiedAveragePeriods();
        }
        catch (NullPointerException e){}
    }

	/**
     * @return true if this Modality is equivalent (has the same state) as <code>m</code>
     * @param m the Modality submitted for comparison
     */
    public boolean equals(Modality m)
    {
        for (int i=0; i<conditions.length; i++)
        {
            if (conditions[i].size() != m.getConditions(i).size())
                return false;

            for (int j=0; j<conditions[i].size(); j++)
                if (!((Condition)(conditions[i].elementAt(j))).equals(((Condition)(m.getConditions(i).elementAt(j)))))
                    return false;
        }

        for (int i=0; i<metricNames.length; i++)
        {
            if (traceVisible[i] != m.isTraceVisible(i))
                return false;

            if (averagePeriods[i] != m.getAveragePeriod(i))
                return false;

            if (i<4)
            {
                if (getScaleMin(i) != m.getScaleMin(i))
                    return false;

                if (getScaleMax(i) != m.getScaleMax(i))
                    return false;
                
                if (getScaleLock(i,true) != m.getScaleLock(i,true)) 
                    return false;   

                if (getScaleLock(i,false) != m.getScaleLock(i,false)) 
                    return false;   
            }
        }

        if (getMode() != m.getMode())
            return false;   

		//
		// Check user placement
		//
		HashMap<String, Number> other_placement = m.getUserPlacement();

		ArrayList<String> keys = new ArrayList<String>(user_placement.keySet());
		for (int i = 0; i < keys.size(); i++)
		{
			String key = keys.get(i);
			Number o1 = user_placement.get(key);
			Number o2 = other_placement.get(key);
			
			if (o1 == null || o2 == null)
				return false;

			if (!o1.equals(o2))
				return false;
		}

		keys = new ArrayList<String>(other_placement.keySet());
		for (int i = 0; i < keys.size(); i++) 
		{
			String key = keys.get(i);
			Number o1 = user_placement.get(key);
			Number o2 = other_placement.get(key);
		
			if (o1 == null || o2 == null)
				return false;
			
			if (!o1.equals(o2))
				return false;
		}

        if (!(getBaseName().compareTo(m.getBaseName()) == 0))
            return false;
        
        if (file == null) 
        {
        	if (m.getFile() != null)
        		return false;
        }
        else 
        {
	        if (!(file.compareTo(m.getFile()) == 0))
            	return false;
        }
        
        if (count != m.getCount())
            return false;

        else if (maximized != m.isMaximized())
            return false;

        else if (thinkTime != m.getThinkTime())
            return false;

        else if (autoresonate != m.getAutoresonate())
        	return false;

        else if (bandwidth != m.getBandwidth())
        	return false;

        else if (scriptWaitMultiplier != m.getScriptWaitMultiplier())
        	return false;

        else if (artificial_count != m.artificial_count)
        	return false;

        else if (use_artificial_limit != m.use_artificial_limit)
        	return false;

        else if (getTimerCutoff() != m.getTimerCutoff())
        	return false;

        else if (throughputUnits != m.getThroughputUnits())
            return false;

        else if (ramper.getAutoRamp() != m.getRamper().getAutoRamp())
            return false;
        
        else if (ramper.getUserRampPeriod() != m.getRamper().getUserRampPeriod())
        	return  false;
        
        else if (ramper.getAutoRampMultiplier() != m.getRamper().getAutoRampMultiplier())
        	return false;

        else if (getTaskSeqPicker() != m.getTaskSeqPicker())
            return false;

        else if (!timerManager.equals(m.getTimerManager()))
            return false;
    
        else
            return true;
    }

	public Integer getSleepTimeAddition(Integer iident) 
	{
		return sleepTimeAdditions.get(iident);
	}
	
	public void setSleepTimeAddition(Integer iident, Integer value) 
	{
		sleepTimeAdditions.put(iident, value);
	}

	public void incrementInitRun()
	{
		initRun++;
	}
    
	public void incrementFinRun()
	{
		finRun++;
	}

	public void incrementRunCount()
	{
		runCount++;
	}
	
	public long getRunCount()
	{
		return runCount;
	}
	
	public synchronized void incrementMainLoopFailCount()
	{
		mainLoopFailsCount++;
	}
	
	public void incrementFinitialiseSuccessCount()
	{
		finitialiseSuccessCount++;
	}

	public void incrementFinitialiseFailsCount()
	{
		finitialiseFailsCount++;
	}

	public void incrementMaxUsercount(int i) 
	{
	}

	public void applicationEmitterFinitialised(long absoluteTime, long time, int failures)
	{
	}

	public void applicationEmitterExecuted(long absoluteTime, long time, int sleep, int failures) 
	{
	}
}
