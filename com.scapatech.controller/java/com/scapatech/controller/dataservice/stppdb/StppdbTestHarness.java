package com.scapatech.controller.dataservice.stppdb;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;

public class StppdbTestHarness
{
	ScapaTest test;
	STPPDB stppdb;

	protected int stppdbInitialisationSectionTypeId;
	protected int stppdbExecuteSectionTypeId;
	protected int stppdbFinalisationSectionTypeId;
	protected int stppdbScriptSectionTypeId;

	protected int stppdbRunId;
	protected Hashtable<String, Integer> stppdbConnectorIds;
	protected Hashtable<String, Hashtable<String, Integer>> stppdbStdTimerPropertiesLookup;
	public int stppdbInfoLogTypeId, stppdbWarningLogTypeId, stppdbErrorLogTypeId; 
	public int stppdbDrivingModeControlId;
	public int stppdbConcurrencyControlId;
	public int stppdbThroughputControlId;
	public int stppdbWaitTimeControlId;
	public int stppdbRampModeControlId;
	public int stppdbRampValueControlId;
	public int stppdbAutoResonateControlId;
	public int stppdbSimulatedLatencyControlId;
	public int stppdbSimulatedBandwidthControlId;
	public int stppdbScriptWaitMultiplierControlId;
	
	public int testRunSegmentId;
	public int testInitialisationSegmentId;
	public int testMainLoopSegmentId;
	public int testStopSegmentId;
	public int testFinalisationSegmentId;
	
	boolean testInitialised, testStopped;
	
	int mainLoopFailsCountAtStop;
	int mainLoopRunCountAtStop;
	
	public StppdbTestHarness(ScapaTest test)
	{
		setTest(test);
	}
	
	public void setTest(ScapaTest test)
	{
		this.test = test;
		
		for (int i=0; i<test.getModalities().size(); i++)
			harness(test.getModality(i));
	}
	
	public void harness(Modality m)
	{
		m.createStppdbHarness(this);
	}
	
	public String getDBPath()
	{
		return stppdb==null ? "" : stppdb.getDBPath();
	}
	
	public STPPDB getDB()
	{
		return stppdb;
	}
	
	private STPPDB getDB(String methodDesc) throws SCException
	{
		if (stppdb == null)
			throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + "::" + methodDesc + " - Internal " + STPPDB.class.getSimpleName() + " object is unexpectedly null");
		
		return stppdb;
	}
	
	public void setDB(STPPDB db)
	{
		if (db != null)
			stppdb = db;
	}
	
	public int getRunId()
	{
		return stppdbRunId;
	}
	
	public int getInitialisationSectionTypeId()
    {
    	return stppdbInitialisationSectionTypeId;
    }

	public int getExecuteSectionTypeId()
    {
    	return stppdbExecuteSectionTypeId;
    }

	public int getFinalisationSectionTypeId()
    {
    	return stppdbFinalisationSectionTypeId;
    }
	
	public int getScriptSectionTypeId()
    {
    	return stppdbScriptSectionTypeId;
    }

	public long getRunGuid(String methodDesc) throws SCException
	{
		return getDB("getRunGuid").getRunGuid(methodDesc, stppdbRunId);
	}
	
	public long getParentRunGuid(String methodDesc) throws SCException
	{
		return getDB("getParentRunGuid").getParentRunGuid(methodDesc, stppdbRunId);
	}

	public void setTestDefinition(String callerDesc, String testDefinition) throws SCException
	{
		getDB("setTestDefinition").setTestDefinition(callerDesc, testDefinition);
	}
	
	public String getTestDefinition(String callerDesc) throws SCException
	{
		return getDB("getTestDefinition").getTestDefinition(callerDesc);
	}
	
	SCException fail(String methodDesc, String msg, Throwable t)
	{
		//test.error(methodDesc, msg, t);
		
		if (t != null && t instanceof SCException)
		{
			String tMsg = t.getMessage();
			
			if (tMsg != null && !tMsg.equals(""))
				return new SCException(((SCException)t).getType(), msg + " - " + tMsg);
			else
				return new SCException(((SCException)t).getType(), msg); 
		}
		else
			return new SCException(SCProtocol.INTERNAL_ERR, msg, t);
	}
	
	public void createRun(String methodDesc) throws SCException
	{
    	if (stppdb != null)
        {
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".createRun()";
    		
        	try
			{
        		stppdbRunId = stppdb.createRunId(methodDesc, test);

        		stppdbConnectorIds = new Hashtable<String, Integer>();
		    	stppdbStdTimerPropertiesLookup = new Hashtable<String, Hashtable<String, Integer>>();
		    	
		    	stppdbInfoLogTypeId = stppdb.getLogLevelId(methodDesc, "Info");
		    	stppdbWarningLogTypeId = stppdb.getLogLevelId(methodDesc, "Warning");
		    	stppdbErrorLogTypeId = stppdb.getLogLevelId(methodDesc, "Error");
		    	
		        stppdbDrivingModeControlId = stppdb.getControlId(methodDesc, "Driving Mode");
		        stppdbConcurrencyControlId = stppdb.getControlId(methodDesc, "Driving Concurrency");
		        stppdbThroughputControlId = stppdb.getControlId(methodDesc, "Driving Throughtput");
		        stppdbWaitTimeControlId = stppdb.getControlId(methodDesc, "Wait Time");
		        stppdbRampModeControlId = stppdb.getControlId(methodDesc, "Concurrency Ramping Mode");
		        stppdbRampValueControlId = stppdb.getControlId(methodDesc, "Concurrency Ramping Value");
		        
		        test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] created.");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to create new Run in STPPDB", t);
			}
        }
	}
	
	public void testStarted(String methodDesc, long timeStamp) throws SCException
	{
    	if (stppdb != null)
        {
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".testStarted()";
    		
        	try
			{
        		int testControllerPort = test instanceof STCTest ? ((STCTest)test).getTestControllerPort() : 0;
        		int utcOffset = 0;
        		
        		try
        		{
	        		SimpleDateFormat sdf = new SimpleDateFormat("Z");
	        		
	        		String utcOffsetStr = sdf.format(new Date(timeStamp));
	        		
	        		if (utcOffsetStr.length() == 5)
	        		{
	        			if (utcOffsetStr.charAt(0)=='+' || utcOffsetStr.charAt(0)=='-')
	        			{
	        				int negate = utcOffsetStr.charAt(0)=='-' ? -1 : 1;
	        				
	        				String hrsStr = utcOffsetStr.substring(1,3);
	        				String minsStr = utcOffsetStr.substring(3);
	        				
	        				int hrs = Integer.parseInt(hrsStr);
	        				int mins = Integer.parseInt(minsStr);
	        				
	        				utcOffset = (((hrs * 3600) + (mins * 60)) * 1000) * negate;
	        			}
	        		}
        		}
        		catch (Throwable t)
        		{
        			test.warning(methodDesc, "Failed to determine UTC offset - Timezone unknown", t);
        		}
        		
	        	stppdbInitialisationSectionTypeId = stppdb.getSectionTypeId(methodDesc, "Initialisation");
	        	stppdbExecuteSectionTypeId = stppdb.getSectionTypeId(methodDesc, "Main Loop");
	        	stppdbFinalisationSectionTypeId = stppdb.getSectionTypeId(methodDesc, "Finalisation");
	        	stppdbScriptSectionTypeId = stppdb.getSectionTypeId(methodDesc, "Script");
        		
	        	stppdb.testStarted(methodDesc, stppdbRunId, timeStamp, utcOffset, testControllerPort);
        		
				for (int i=0; i<test.getModalities().size(); i++)
					test.getModality(i).getStppdbHarness().testStarted(methodDesc);
				
				test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] started - Timestamp:[" + timeStamp + "], TestControllerPort:[" + testControllerPort + "]");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-start to STPPDB", t);
			}
        }
	}
	
	public void addConnector(String methodDesc, String connector) throws SCException
	{
		if (stppdb != null)
		{
			methodDesc += "::" + stppdb.getClass().getSimpleName() + ".addConnector()";
			
			try
			{
				if (stppdbConnectorIds.get(connector) == null)
				{
					stppdbConnectorIds.put(connector, new Integer(stppdb.getConnectorId(methodDesc, connector)));
					
					if (connector.equals("com.scapatech.generic.ThinClient"))
					{
		                stppdbAutoResonateControlId = stppdb.getControlId(methodDesc, "Auto-Resonation");
		                stppdbSimulatedLatencyControlId = stppdb.getControlId(methodDesc, "Simulated Network Latency");
		                stppdbSimulatedBandwidthControlId = stppdb.getControlId(methodDesc, "Simulated Network Bandwidth");
		                stppdbScriptWaitMultiplierControlId = stppdb.getControlId(methodDesc, "Script Wait Multiplier");
					}
				}
				
				if (stppdbStdTimerPropertiesLookup.get(connector) == null)
					stppdbStdTimerPropertiesLookup.put(connector, new Hashtable<String, Integer>());
				
				test.debug(methodDesc, "Connector:[" + connector + "] added");
			}
			catch (Throwable t)
			{
				throw fail(methodDesc, "Failed to add Connector to STPPDB", t);
			}
		}
	}
	
	public void initialisationStarted(String methodDesc, int timeStamp) throws SCException
	{
    	if (stppdb != null)
        {
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".initialisationStarted()";
    		
        	try
			{
        		stppdb.initialisationStarted(stppdbRunId, timeStamp);
        		
        		testRunSegmentId = startSegment(methodDesc, -1, STPPDB.SEGMENT_TYPE_TEST_RUN, STPPDB.SEGMENT_TYPE_TEST_RUN, STPPDB.SEGMENT_PRIORITY_ALL, 0, 0, stppdbRunId, 0, 0, timeStamp);
        		testInitialisationSegmentId = startSegment(methodDesc, stppdbInitialisationSectionTypeId, STPPDB.SEGMENT_TYPE_TEST_INITIALISATION, STPPDB.SEGMENT_TYPE_TEST_INITIALISATION, STPPDB.SEGMENT_PRIORITY_TEST, 0, 0, stppdbRunId, 0, 0, timeStamp);
        		
        		test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] initialisation started - Timestamp:[" + timeStamp + "]");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-initialisation-start to STPPDB", t);
			}
        }
	}
	
	public void initialisationFinished(String methodDesc, int timeStamp) throws SCException
	{
        if (stppdb != null)
        {
        	methodDesc += "::" + stppdb.getClass().getSimpleName() + ".initialisationFinished()";
        	
        	try
			{
        		stppdb.initialisationFinished(stppdbRunId, timeStamp);
        		
        		finishSegment(methodDesc, testInitialisationSegmentId, timeStamp, test.getFinitialiseSuccessCount() + test.getFinitialiseFailsCount(), test.getFinitialiseFailsCount());
        		
        		if (!test.totalInitialisationFailure)
        			testMainLoopSegmentId = stppdb.startSegment(methodDesc, STPPDB.SEGMENT_TYPE_TEST_MAINLOOP, STPPDB.SEGMENT_TYPE_TEST_MAINLOOP, stppdbRunId, stppdbExecuteSectionTypeId, 0, -1, timeStamp, 0, 0, STPPDB.SEGMENT_PRIORITY_TEST);
        		
        		testInitialised = true;
        		
        		test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] initialisation finished - Timestamp:[" + timeStamp + "]");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-initialisation-finish to STPPDB", t);
			}
        }
	}
	
	/*
	 * Test stop requested by Scapa application/tool/UI/whatever
	 */
	public void stop(String methodDesc, long timeStamp) throws SCException
	{
    	if (stppdb != null)
    	{
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".stop()";
    		
    		try
			{
    			stppdb.stop(stppdbRunId, (int)timeStamp);
    			
    			if (!test.totalInitialisationFailure)
    			{
    				mainLoopRunCountAtStop = test.getMainLoopRunCount();
    				mainLoopFailsCountAtStop = test.getMainLoopFailsCount();
    				
    				//testStopSegmentId = stppdb.startSegment(methodDesc, STPPDB.SEGMENT_TYPE_TEST_STOP, STPPDB.SEGMENT_TYPE_TEST_STOP, stppdbExecuteSectionTypeId, STPPDB.SEGMENT_PRIORITY_TEST, 0, 0, stppdbRunId, 0, timeStamp);
    				testStopSegmentId = stppdb.startSegment(methodDesc, STPPDB.SEGMENT_TYPE_TEST_STOP, STPPDB.SEGMENT_TYPE_TEST_STOP, stppdbRunId, stppdbExecuteSectionTypeId, 0, -1, timeStamp, 0, 0, STPPDB.SEGMENT_PRIORITY_TEST);
    			}
    			
    			test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] stopped - Timestamp:[" + timeStamp + "]");
    		}
    		catch (Throwable t)
			{
    			throw fail(methodDesc, "Failed to record test-stop to STPPDB", t);
			}
    	}
	}
	
    /*
     * First modality confirms finalisation has actually started
     */
	public void finalisationStarted(String methodDesc, long timeStamp) throws SCException
    {
    	if (stppdb != null)
        {
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".finalisationStarted()";
    		
        	try
			{
        		stppdb.finalisationStarted(stppdbRunId, (int)timeStamp);
        		
        		testFinalisationSegmentId = startSegment(methodDesc, stppdbFinalisationSectionTypeId, STPPDB.SEGMENT_TYPE_TEST_FINALISATION, STPPDB.SEGMENT_TYPE_TEST_FINALISATION, STPPDB.SEGMENT_PRIORITY_TEST, 0, 0, stppdbRunId, 0, 0, timeStamp);
        		
        		testStopped = true;
        		
        		test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] finalisation started - Timestamp:[" + timeStamp + "]");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-finalisation-start to STPPDB", t);
			}
        }
    }
    
	/*
	 * All modalities have now confirmed finalisation has started.
	 */
    public void prepareForFinalisation(String methodDesc, long timeStamp) throws SCException
    {
    	if (stppdb != null)
        {
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".prepareForFinalisation()";
    		
        	try
			{
        		if (!test.totalInitialisationFailure)
        		{
        			finishSegment(methodDesc, testStopSegmentId, timeStamp, test.getMainLoopRunCount() - mainLoopRunCountAtStop, test.getMainLoopFailsCount() - mainLoopFailsCountAtStop);
        			finishSegment(methodDesc, testMainLoopSegmentId, timeStamp, test.getMainLoopRunCount(), test.getMainLoopFailsCount());
        			
        			test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] finalisation prepared - Timestamp:[" + timeStamp + "]");
        		}
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-segment-finishes for '" + STPPDB.SEGMENT_TYPE_TEST_STOP + "' + and '" + STPPDB.SEGMENT_TYPE_TEST_MAINLOOP + "' to STPPDB", t);
			}
        }
    }

    public void finalisationFinished(String methodDesc, long timeStamp) throws SCException
    {
    	if (stppdb != null)
        {
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".finalisationFinished()";
    		
        	try
			{
        		stppdb.finalisationFinished(stppdbRunId, (int)timeStamp);
        		
        		finishSegment(methodDesc, testFinalisationSegmentId, timeStamp, test.getFinitialiseSuccessCount() + test.getFinitialiseFailsCount(), test.getFinitialiseFailsCount());
        		finishSegment(methodDesc, testRunSegmentId, timeStamp, test.getTotalRunCount(), test.getTotalRunFailsCount());
        		
        		test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] finalisation finished - Timestamp:[" + timeStamp + "]");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-finalisation-finish to STPPDB", t);
			}
        }
    }
    
    public void runFailed(String methodDesc, long timeStamp)
    {
    	if (stppdb != null)
    	{
    		methodDesc += "::" + stppdb.getClass().getSimpleName() + ".runFailed()";
    		
    		try
    		{
    			stppdb.abort(stppdbRunId, (int)timeStamp);
    			stppdb.stop(stppdbRunId, (int)timeStamp);
    			
    			test.error(methodDesc, "Run Id:[" + stppdbRunId + "] run failed (engine program failed, engine crashed, or TestController failed) - Timestamp:[" + timeStamp + "]");
    		}
        	catch (Throwable t)
			{
        		test.error(methodDesc, "Failed to record test-run-failed to STPPDB");
			}
    	}
    }
	
    public int createQuery(String methodDesc, String sql) throws SCException
    {
    	return getDB("createQuery").createQuery(methodDesc, sql);
    }
    
    public void destroyQuery(String methodDesc, int queryId) throws SCException
    {
    	getDB("destroyQuery").destroyQuery(methodDesc, queryId);
    }
    
    public void refreshQuery(String methodDesc, int queryId) throws SCException
    {
    	getDB("refreshQuery").refreshQuery(methodDesc, queryId);
    }
    
    public int getQueryUpdateCount(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQueryUpdateCount").getQueryUpdateCount(methodDesc, queryId);
    }

    public int getQueryRowCount(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQueryRowCount").getQueryRowCount(methodDesc, queryId);
    }
    
    public int getQueryColumnCount(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQueryColumnCount").getQueryColumnCount(methodDesc, queryId);
    }
    
    public String getQueryColumnName(String methodDesc, int queryId, int columnIndex) throws SCException
    {
    	return getDB("getQueryColumnName").getQueryColumnName(methodDesc, queryId, columnIndex);
    }
    
    public int getQueryCellAsInt(String methodDesc, int queryId, int rowIndex, int colIndex) throws SCException
    {
    	return getDB("getQueryCellAsInt").getQueryCellAsInt(methodDesc, queryId, rowIndex, colIndex);
    }

    public String getQueryCellAsString(String methodDesc, int queryId, int rowIndex, int colIndex) throws SCException
    {
    	return getDB("getQueryCellAsString").getQueryCellAsString(methodDesc, queryId, rowIndex, colIndex);
    }

    public float getQueryCellAsFloat(String methodDesc, int queryId, int rowIndex, int colIndex) throws SCException
    {
    	return getDB("getQueryCellAsFloat").getQueryCellAsFloat(methodDesc, queryId, rowIndex, colIndex);
    }

    public int getQueryCellAsIntWithDefault(String methodDesc, int queryId, int rowIndex, int colIndex, int defaultValue) throws SCException
    {
    	return getDB("getQueryCellAsIntWithDefault").getQueryCellAsIntWithDefault(methodDesc, queryId, rowIndex, colIndex, defaultValue);
    }

    public String getQueryCellAsStringWithDefault(String methodDesc, int queryId, int rowIndex, int colIndex, int tolerateIndexOutOfBounds, String defaultValue) throws SCException
    {
    	return getDB("getQueryCellAsStringWithDefault").getQueryCellAsStringWithDefault(methodDesc, queryId, rowIndex, colIndex, tolerateIndexOutOfBounds, defaultValue);
    }

    public float getQueryCellAsFloatWithDefault(String methodDesc, int queryId, int rowIndex, int colIndex, float defaultValue) throws SCException
    {
    	return getDB("getQueryCellAsFloatWithDefault").getQueryCellAsFloatWithDefault(methodDesc, queryId, rowIndex, colIndex, defaultValue);
    }
    
    public int getQuerySerialisedResultSetSize(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQuerySerialisedResultSetSize").getQuerySerialisedResultSetSize(methodDesc, queryId);
    }

    public String getQuerySerialisedResultSet(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQuerySerialisedResultSet").getQuerySerialisedResultSet(methodDesc, queryId);
    }
    
    public int getQueryJSONResultSetSize(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQueryJSONResultSetSize").getQueryJSONResultSetSize(methodDesc, queryId);
    }

    public String getQueryJSONResultSet(String methodDesc, int queryId) throws SCException
    {
    	return getDB("getQueryJSONResultSet").getQueryJSONResultSet(methodDesc, queryId);
    }

    public int getQueryJSONGridResultSetSize(String methodDesc, int queryId, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
    {
    	return getDB("getQueryJSONGridResultSetSize").getQueryJSONGridResultSetSize(methodDesc, queryId, includeTitles, includeTypes, includeData);
    }

    public String getQueryJSONGridResultSet(String methodDesc, int queryId, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
    {
    	return getDB("getQueryJSONGridResultSet").getQueryJSONGridResultSet(methodDesc, queryId, includeTitles, includeTypes, includeData);
    }
    
    public int getQueryFormattedResultSetSize(String methodDesc, int queryId, String format) throws SCException
    {
    	return getDB("getQueryFormattedResultSetSize").getQueryFormattedResultSetSize(methodDesc, queryId, format);
    }

    public String getQueryFormattedResultSet(String methodDesc, int queryId, String format) throws SCException
    {
    	return getDB("getQueryFormattedResultSet").getQueryFormattedResultSet(methodDesc, queryId, format);
    }

    public void performUpdate(String methodDesc, String sql) throws SCException
    {
    	getDB("performUpdate").stppdbUpdate(methodDesc, sql);
    }
    
    public int createSegmentedTimingsQuery(String methodDesc, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
    {
    	return getDB("createSegmentedTimingsQuery").createSegmentedTimingsQuery(methodDesc, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
    }

    public int createPeriodicTimingsQuery(String methodDesc, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
    {
    	return getDB("createPeriodicTimingsQuery").createPeriodicTimingsQuery(methodDesc, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
    }
    
    public int createSegmentedSamplesQuery(String methodDesc, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
    {
    	return getDB("createSegmentedSamplesQuery").createSegmentedSamplesQuery(methodDesc, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
    }

    public int createPeriodicSamplesQuery(String methodDesc, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
    {
    	return getDB("createPeriodicSamplesQuery").createPeriodicSamplesQuery(methodDesc, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
    }

    public int startSegment(String methodDesc, int sectionTypeId, String description, String typeDescription, int priority, int manual, int stable, int runId, int componentId, int controlChangeId, long timeStamp) throws SCException
	{
		if (stppdb != null)
		{
			methodDesc += "::" + stppdb.getClass().getSimpleName() + ".startSegment()";
			
			try
			{
				//int newSegmentId = stppdb.getSegmentId(methodDesc, description, stppdb.getSegmentTypeId(methodDesc, typeDescription, priority), runId, componentId, timeStamp);

				int newSegmentId = stppdb.getSegmentId(methodDesc, description, stppdb.getSegmentTypeId(methodDesc, typeDescription, priority), runId, sectionTypeId, componentId, controlChangeId, timeStamp, manual, stable);
				
	
				test.debug(methodDesc, "Run Id:[" + runId + "] - Segment Id:[" + newSegmentId + "] started - Timestamp:[" + timeStamp + "], ComponentId:[" + componentId + "], Type:[" + typeDescription + "], Priority:[" + priority + "], Description:[" + description + "]");
				
				return newSegmentId;
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-segment-start to STPPDB", t);
			}
		}
		
		return 0;
	}
	
	public void finishSegment(String methodDesc, int id, long timeStamp, int runCount, int failCount) throws SCException
	{
		if (stppdb != null)
		{
			methodDesc += "::" + stppdb.getClass().getSimpleName() + ".finishSegment()";
			
			try
			{
				if (id > 0)
				{
					stppdb.finishSegment(methodDesc, id, (int)timeStamp, runCount, failCount);
					
					test.debug(methodDesc, "Segment Id:[" + id + "] finished - Timestamp:[" + timeStamp + "], RunCount:[" + runCount + "], FailCount:[" + failCount + "]");
				}
				else
					test.warning(methodDesc, "Segment Id:[" + id + "] is not a valid SegmentId.");
			}
        	catch (Throwable t)
			{
        		throw fail(methodDesc, "Failed to record test-segment-finish to STPPDB", t);
			}
		}
	}

    
    public void abort(String methodDesc, long timeStamp)
	{
		if (stppdb != null)
		{
			methodDesc += "::" + stppdb.getClass().getSimpleName() + ".abort()";

			try
			{
				stppdb.abort(stppdbRunId, (int)timeStamp);

				/* 
				 * Should we 'finish' the segments, or not, here. For now, the answer is yes, we should.
				 * This should have no effect on any segments which have already been 'finished' properly.
				 */
				
				if (testInitialised)
				{
					finishSegment(methodDesc, testMainLoopSegmentId, timeStamp, test.getMainLoopRunCount(), test.getMainLoopFailsCount());
					
					if (testStopped) // Finalisation commenced
					{
						finishSegment(methodDesc, testFinalisationSegmentId, timeStamp, test.getFinitialiseSuccessCount() + test.getFinitialiseFailsCount(), test.getFinitialiseFailsCount());
						finishSegment(methodDesc, testRunSegmentId, timeStamp, test.getTotalRunCount(), test.getTotalRunFailsCount());
					}
					else
						finishSegment(methodDesc, testRunSegmentId, timeStamp, test.getMainLoopRunCount() + test.getInitialiseFailsCount() + test.getInitialiseSuccessCount(), test.getInitialiseFailsCount() + test.getMainLoopFailsCount());
					
					finishSegment(methodDesc, testStopSegmentId, timeStamp, -1, -1);	// We're not actually keeping track here of whether test stop has been requested, but trying to finish the segment anyway shouldn't make any real difference.
				}
				else
				{
					finishSegment(methodDesc, testInitialisationSegmentId, timeStamp, test.getFinitialiseSuccessCount() + test.getFinitialiseFailsCount(), test.getFinitialiseFailsCount());
					finishSegment(methodDesc, testRunSegmentId, timeStamp, test.getFinitialiseSuccessCount() + test.getFinitialiseFailsCount(), test.getFinitialiseFailsCount());
				}
				
				test.debug(methodDesc, "Run Id:[" + stppdbRunId + "] aborted - Timestamp:[" + timeStamp + "]");
			}
			catch (Throwable t)
			{
				test.error(methodDesc, "Failed to record test-aborted to STPPDB", t);
			}
		}
	}
	
	public void close()
	{
    	if (stppdb != null)
    	{
			try
			{
	    		stppdb.finalise(getClass().getSimpleName());
			}
	    	catch (Throwable t)
			{
	    		test.warning(getClass().getSimpleName()+".close", "Failed to finalise STPPDB", t);
			}
    	}
	}
	
    public int getStdTimerPropertyId(String methodDesc, String connectorName, String propertyName) throws SCException
    {
    	Hashtable<String, Integer> properties = stppdbStdTimerPropertiesLookup.get(connectorName);
    	
    	try
		{
    		return properties.get(propertyName).intValue();
		}
    	catch (Exception e)
		{
			properties.put(propertyName, new Integer(stppdb.getStdTimerPropertyId(methodDesc, stppdbConnectorIds.get(connectorName).intValue(), propertyName)));
			
			return properties.get(propertyName).intValue();
		}
    }
}
