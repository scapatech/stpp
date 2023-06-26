package com.scapatech.japi;

import java.io.File;
import java.util.Hashtable;


public class ScapaJapiTestController
{
	ScapaJapiController parent;
	
	int id;
	
	Hashtable<String,String> componentDefinitions = new Hashtable<String, String>();
	
	public ScapaJapiTestController(ScapaJapiController parent)
	{
		this.parent = parent;
	}
	
	public int getControllerID()
	{
		try
		{
			return parent.getID();
		}
		catch (Exception e){}
		
		return 0;
	}
	
	private final void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}
	
	//
	// TestController constructor/destructor
	//
	protected int create(boolean inproc) throws ScapaJapiException
	{
		return jniTestControllerCreate(inproc);
	}
	private native int jniTestControllerCreate(boolean inproc) throws ScapaJapiException;
	
	protected int connect(int testControllerPort) throws ScapaJapiException
	{
		return jniTestControllerConnect(testControllerPort);
	}
	private native int jniTestControllerConnect(int testControllerPort) throws ScapaJapiException;
	
	public int disconnect() throws ScapaJapiException
	{
		return jniTestControllerDisconnect();
	}
	private native int jniTestControllerDisconnect() throws ScapaJapiException;

	public int destroy() throws ScapaJapiException
	{
		return jniTestControllerDestroy();
	}
	private native int jniTestControllerDestroy() throws ScapaJapiException;
	
	public int stopAndDestroy() throws ScapaJapiException
	{
		return jniTestControllerStopAndDestroy();
	}
	private native int jniTestControllerStopAndDestroy() throws ScapaJapiException;

	public int setLogLevel(int logLevel) throws ScapaJapiException
	{
		return jniTestControllerSetLogLevel(logLevel);
	}
	private native int jniTestControllerSetLogLevel(int logLevel) throws ScapaJapiException;
	
	public int getLogLevel() throws ScapaJapiException
	{
		return jniTestControllerGetLogLevel();
	}
	private native int jniTestControllerGetLogLevel() throws ScapaJapiException;
	
	public int log(String msg, int type)
	{
		return jniTestControllerLog(msg, type);
	}
	private native int jniTestControllerLog(String msg, int type);


	public String getTestName() throws ScapaJapiException
	{
		return jniTestControllerGetTestName();
	}
	private native String jniTestControllerGetTestName() throws ScapaJapiException;

	public int configureSetTestName(String testName) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetTestName(testName);
	}
	private native int jniTestControllerConfigureSetTestName(String testName) throws ScapaJapiException;

	
	//
	// TestController can be configured with a test definition from various sources
	//
	public int configureFromPTD(File ptdFile) throws ScapaJapiException
	{
		return jniTestControllerConfigureFromPTD(ptdFile.getPath());
	}
	private native int jniTestControllerConfigureFromPTD(String ptdFilePath) throws ScapaJapiException;
	
	public int configureFromTask(File taskFile) throws ScapaJapiException
	{
		return jniTestControllerConfigureFromTask(taskFile.getPath());
	}
	private native int jniTestControllerConfigureFromTask(String taskFilePath) throws ScapaJapiException;
	
	public ScapaJapiTestControllerComponent configureAddTestComponent(String name, String task) throws ScapaJapiException
	{
		jniTestControllerConfigureAddTestComponent(name, task);
		return getTestComponent(name);
	}
	private native int jniTestControllerConfigureAddTestComponent(String name, String task) throws ScapaJapiException;

	public int configureFromSTPPDB(String stppdbPath, boolean readOnly) throws ScapaJapiException
	{
		return jniTestControllerConfigureFromSTPPDB(stppdbPath, readOnly);
	}
	private native int jniTestControllerConfigureFromSTPPDB(String stppdbPath, boolean readOnly) throws ScapaJapiException;
	
	public String [] getTestComponentNames() throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniTestControllerGetTestComponentNames());
	}
	private native String jniTestControllerGetTestComponentNames() throws ScapaJapiException;

	//
	//	Scapa 5 Test Definition 
	//
	public String getTestDefinition() throws ScapaJapiException 
	{
		return jniTestControllerGetTestDefinition();
	}
	private native String jniTestControllerGetTestDefinition() throws ScapaJapiException;

	public int setTestDefinition(String testDefinition) throws ScapaJapiException
	{
		return jniTestControllerSetTestDefinition(testDefinition);
	}
	private native int jniTestControllerSetTestDefinition(String testDefinition) throws ScapaJapiException;
	
	public int configureSetProjectSnapshotId(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetProjectSnapshotId(projectName, snapshotId);
	}
	private native int jniTestControllerConfigureSetProjectSnapshotId(String projectName, String snapshotId) throws ScapaJapiException;
	
	public int configureSetProjectTestId(String projectName, String testId) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetProjectTestId(projectName, testId);
	}
	private native int jniTestControllerConfigureSetProjectTestId(String projectName, String testId) throws ScapaJapiException;

	public String getProjectName() throws ScapaJapiException
	{
		return jniTestControllerGetProjectName();
	}
	private native String jniTestControllerGetProjectName() throws ScapaJapiException;

	public String getProjectResultsDatabaseId() throws ScapaJapiException
	{
		return jniTestControllerGetProjectResultsDatabaseId();
	}
	private native String jniTestControllerGetProjectResultsDatabaseId() throws ScapaJapiException;
	
	public String getProjectTestId() throws ScapaJapiException
	{
		return jniTestControllerGetProjectTestId();
	}
	private native String jniTestControllerGetProjectTestId() throws ScapaJapiException;
	
	public int configureSetProjectInfo(String projectName, String snapshotId, String snapshotName) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetProjectInfo(projectName, snapshotId, snapshotName);
	}
	private native int jniTestControllerConfigureSetProjectInfo(String projectName, String snapshotId, String snapshotName) throws ScapaJapiException;

	public String getRunGuid() throws ScapaJapiException
	{
		return jniTestControllerGetRunGuid();
	}
	private native String jniTestControllerGetRunGuid() throws ScapaJapiException;

	public int configureSetRunGuid(String runGuid) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetRunGuid(runGuid);
	}
	private native int jniTestControllerConfigureSetRunGuid(String runGuid) throws ScapaJapiException;

	public String getParentRunGuid() throws ScapaJapiException
	{
		return jniTestControllerGetParentRunGuid();
	}
	private native String jniTestControllerGetParentRunGuid() throws ScapaJapiException;

	public int configureSetParentRunGuid(String parentRunGuid) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetParentRunGuid(parentRunGuid);
	}
	private native int jniTestControllerConfigureSetParentRunGuid(String parentRunGuid) throws ScapaJapiException;
	
	//
	// Engine configuration
	//
	public int configureSetEngineDistribution(String engineDistribution) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetEngineDistribution(engineDistribution);
	}
	private native int jniTestControllerConfigureSetEngineDistribution(String engineDistribution) throws ScapaJapiException;

	public int configureEngineSetInstanceHost(String hostName, String protocol, int listenerPort) throws ScapaJapiException
	{
		return jniTestControllerConfigureEngineSetInstanceHost(hostName, protocol, listenerPort);
	}
	private native int jniTestControllerConfigureEngineSetInstanceHost(String hostName, String protocol, int listenerPort) throws ScapaJapiException;
	
	public int configureEngineAddAgentHost(String hostName, String protocol, int listenerPort) throws ScapaJapiException
	{
		return jniTestControllerConfigureEngineAddAgentHost(hostName, protocol, listenerPort);
	}
	private native int jniTestControllerConfigureEngineAddAgentHost(String hostName, String protocol, int listenerPort) throws ScapaJapiException;

	public int configureEngineClearAgentHosts() throws ScapaJapiException
	{
		return jniTestControllerConfigureEngineClearAgentHosts();
	}
	private native int jniTestControllerConfigureEngineClearAgentHosts() throws ScapaJapiException;

	public int configureEngineSetMultiProcess(boolean multiProcess) throws ScapaJapiException
	{
		return jniTestControllerConfigureEngineSetMultiProcess(multiProcess);
	}
	private native int jniTestControllerConfigureEngineSetMultiProcess(boolean multiProcess) throws ScapaJapiException;

	//
	// Initialisation/Finalisation concurrency
	//
	public int configureSetInitialisationConcurrency(int initialisationConcurrency) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetInitialisationConcurrency(initialisationConcurrency);
	}
	private native int jniTestControllerConfigureSetInitialisationConcurrency(int initialisationConcurrency) throws ScapaJapiException;

	public int configureSetFinalisationConcurrency(int finalisationConcurrency) throws ScapaJapiException
	{
		return jniTestControllerConfigureSetFinalisationConcurrency(finalisationConcurrency);
	}
	private native int jniTestControllerConfigureSetFinalisationConcurrency(int finalisationConcurrency) throws ScapaJapiException;
	
	
	//
	// STPPDB and querying
	//
	public String getResultsDatabasePath() throws ScapaJapiException 
	{
		return jniTestControllerGetResultsDatabasePath();
	}
	private native String jniTestControllerGetResultsDatabasePath() throws ScapaJapiException;
	
	public int configureSetResultsDatabasePath(String path) throws ScapaJapiException 
	{
		return jniTestControllerConfigureSetResultsDatabasePath(path);
	}
	private native int jniTestControllerConfigureSetResultsDatabasePath(String path) throws ScapaJapiException;

	public String execResultsDatabaseQuery(String sql) throws ScapaJapiException 
	{
		return jniTestControllerExecResultsDatabaseQuery(sql);
	}
	private native String jniTestControllerExecResultsDatabaseQuery(String sql) throws ScapaJapiException;
	
	public int performSTPPDBUpdate(String sql) throws ScapaJapiException
	{
		return jniTestControllerUpdateResultsDatabase(sql);
	}
	private native int jniTestControllerUpdateResultsDatabase(String sql) throws ScapaJapiException;
	
	public ScapaJapiTestControllerQuery createResultsQuery(String sql) throws ScapaJapiException
	{
		ScapaJapiTestControllerQuery query = new ScapaJapiTestControllerQuery(this, sql);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}
	
	public ScapaJapiDatabaseConnection databaseConnect() throws ScapaJapiException
	{
		ScapaJapiDatabaseConnection conn = new ScapaJapiDatabaseConnectionTestController(this);
		return (conn.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? conn : null;
	}
	
	//
	// Basic test runtime control
	//
	public int startTest() throws ScapaJapiException
	{
		return jniTestControllerStartTest();
	}
	private native int jniTestControllerStartTest() throws ScapaJapiException;

	public int startStppdbTest() throws ScapaJapiException
	{
		return jniTestControllerStartStppdbTest();
	}
	private native int jniTestControllerStartStppdbTest() throws ScapaJapiException;
	
	public int stopTest() throws ScapaJapiException
	{
		return jniTestControllerStopTest();
	}
	private native int jniTestControllerStopTest() throws ScapaJapiException;
	
	public int abortTest() throws ScapaJapiException
	{
		return jniTestControllerAbortTest();
	}
	private native int jniTestControllerAbortTest() throws ScapaJapiException;

	public int waitForTestInitialisation() throws ScapaJapiException
	{
		return jniTestControllerWaitForInitialisation();
	}
	private native int jniTestControllerWaitForInitialisation() throws ScapaJapiException;
	
	public int waitForStopRequested(int timeout) throws ScapaJapiException
	{
		return jniTestControllerWaitForStopRequested(timeout);
	}
	private native int jniTestControllerWaitForStopRequested(int timeout) throws ScapaJapiException;

	public int waitForStopCompleted(int timeout) throws ScapaJapiException
	{
		return jniTestControllerWaitForStopCompleted(timeout);
	}
	private native int jniTestControllerWaitForStopCompleted(int timeout) throws ScapaJapiException;

	public int waitForTestFinalisation() throws ScapaJapiException
	{
		return jniTestControllerWaitForFinalisation();
	}
	private native int jniTestControllerWaitForFinalisation() throws ScapaJapiException;

	public int runControlSequence() throws ScapaJapiException
	{
		return jniTestControllerRunControlSequence();
	}
	private native int jniTestControllerRunControlSequence() throws ScapaJapiException;
	
	public boolean getRunning(boolean interactive) throws ScapaJapiException
	{
		return jniTestControllerGetRunning(interactive ? 1 : 0) == 0 ? false : true;
	}
	private native int jniTestControllerGetRunning(int interactive) throws ScapaJapiException;

	
	//
	// Segments
	//
	public int startSegment(String segmentName) throws ScapaJapiException
	{
		return jniSegmentStart(segmentName);
	}
	private native int jniSegmentStart(String segmentName) throws ScapaJapiException;
	
	public int finishSegment(String segmentName) throws ScapaJapiException
	{
		return jniSegmentFinish(segmentName);
	}
	private native int jniSegmentFinish(String segmentName) throws ScapaJapiException;

	
	public ScapaJapiTestControllerComponent getTestComponent(String name) throws ScapaJapiException
	{
		ScapaJapiTestControllerComponent testComponent = new ScapaJapiTestControllerComponent(this, name);
		
		if (testComponent.connect() == ScapaJapi.SCAPAAPI_SUCCESS)
			return testComponent;
		
		return null;
	}
}
