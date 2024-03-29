package com.scapatech.controller.dataservice.stppdb;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.sqlite.SQLiteConfig;

import com.scapatech.controller.SCBehaviour;
import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbNamedSegmentsSamplesReport;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbNamedSegmentsTimingsReport;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbPeriodicSamplesReport;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbPeriodicTimingsReport;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbSamplesReport;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbTimingsReport;
import com.scapatech.controller.dataservice.system.StdoutAgent;
import com.scapatech.controller.dataservice.system.SystemAgent;
import com.scapatech.controller.projects.SCProject;
import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.scapa5model.Scapa5TestComponent;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testcontroller.STCTestController;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Pair;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.BaseFormattedLogger;
import com.scapatech.utils.logger.Logger;

public class STPPDB
{
	public static final String SEGMENT_TYPE_TEST_RUN							= "Test Run";
	public static final String SEGMENT_TYPE_TEST_INITIALISATION					= "Test Initialisation";
	public static final String SEGMENT_TYPE_TEST_MAINLOOP						= "Test MainLoop";
	public static final String SEGMENT_TYPE_TEST_STOP 							= "Test Stop";
	public static final String SEGMENT_TYPE_TEST_FINALISATION					= "Test Finalisation";
	public static final String SEGMENT_TYPE_TESTCOMPONENT_INITIALISATION		= "TestComponent Initialisation";
	public static final String SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED	= "TestComponent Steady-State Requested";
	public static final String SEGMENT_TYPE_TESTCOMPONENT_FINALISATION			= "TestComponent Finalisation";
	public static final String SEGMENT_TYPE_TESTCOMPONENT_RAMP					= "TestComponent Driving-Concurrency Ramp";
	public static final String SEGMENT_TYPE_MANUAL								= "Manual";	
	
	public static ArrayList<String> mainSegmentTypeNames = new ArrayList<String>();
	static
	{
		mainSegmentTypeNames.add(SEGMENT_TYPE_TEST_RUN);
		mainSegmentTypeNames.add(SEGMENT_TYPE_TEST_INITIALISATION);
		mainSegmentTypeNames.add(SEGMENT_TYPE_TESTCOMPONENT_INITIALISATION);
		mainSegmentTypeNames.add(SEGMENT_TYPE_TEST_MAINLOOP);
		mainSegmentTypeNames.add(SEGMENT_TYPE_TEST_FINALISATION);
		mainSegmentTypeNames.add(SEGMENT_TYPE_TESTCOMPONENT_FINALISATION);
	}
	
	public static final int SEGMENT_PRIORITY_ALL			= 100;
	public static final int SEGMENT_PRIORITY_TEST			= 200;
	public static final int SEGMENT_PRIORITY_RAMP			= 250;
	public static final int SEGMENT_PRIORITY_INITIAL_QUIET	= 250;
	public static final int SEGMENT_PRIORITY_TESTCOMPONENT	= 300;
	public static final int SEGMENT_PRIORITY_MANUAL			= 400;

	public static final String READONLY_MSG = "Database connection is read-only";
	
	static final int MAX_SQL_FAILS = 5;
	static final int DEFAULT_MAX_LOG_MESSAGE_SIZE = 256;
	protected int maxLogMessageSize = DEFAULT_MAX_LOG_MESSAGE_SIZE;
	
	public static final int TIMINGS = 0;
	public static final int LOGS = 1;
	public static final int SAMPLED_VALUES = 2;
	public static final int STD_TIMER_PROPS = 3;
	public static final int TIMER_PROPS = 4;
	public static final int CONTROLS = 5;
	
	public static final String [] batchDescs = new String[]{"Timings", "Logs", "SampledValues", "StdTimerProps", "TimerProps", "ControlChanges"};
	
	protected Connection connection;
	
	BatchUpdater insertor;
	BatchUpdate [] pending;
	
	String db = "";
	boolean readOnly;
	
	boolean finished;
	
	String tmpDb;
	
	protected OutputStream sqliteProcessInputStream;
	
	Logger logger = new BaseFormattedLogger();
	
	Thread updater;
	
	protected String dbPath = "";
	
	Hashtable<Integer, StppdbQuery> queries;
	
	int queriesCount = 0;
	
    Hashtable<String, SystemAgent> perfmonAgentCaches = new Hashtable<String, SystemAgent>();
    
    boolean simpleSamplesMode = false;
    
    boolean sectionsTableUpgraded = false;
    
    ArrayList <DanglingSegment> danglingSegments = new ArrayList<DanglingSegment>();
    
	Hashtable<Integer, Integer> timers2Runs = new Hashtable<Integer, Integer>();
	Hashtable<Integer, Integer> sections2Runs = new Hashtable<Integer, Integer>();
	Hashtable<Integer, Integer> components2Runs = new Hashtable<Integer, Integer>();
	
	public STPPDB(Logger logger)
	{
		if (logger != null)
			this.logger = logger;
		
		queries = new Hashtable<Integer, StppdbQuery>();
	}
	
	////	Initialise and Finalise		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public void initialise(String methodDesc, String driverClass, String db, boolean readOnly) throws SCException
	{
		this.db = db;
		this.readOnly = readOnly;

		Statement statement = null;
		
		methodDesc = methodDesc(methodDesc, ".initialise(" + db + (readOnly?", ReadOnly":"") + ")");
		
		try
		{
			Class.forName(driverClass);	// Initialise JDBC
			
			// Create the connection
			SQLiteConfig config = new SQLiteConfig();
			config.useLegacyFileFormat(false); // Must be set before creating new db
			//config.setPageSize(1024); 
			config.setCacheSize(10000);
			config.enableLoadExtension(true);
			
			// To try to keep sqlite's -wal and -shm files under control we have all connections set the journal-mode
			// to DELETE on closing, but this won't work if we setReadOnly(true).
			config.setReadOnly(readOnly);		// Hmmm - not sure about the above - Surely -wal and -shm files will only exist for read/write connections???
			
			connection = DriverManager.getConnection(db, config.toProperties());
			
			statement = connection.createStatement();
			
			//statement.execute("SELECT load_extension('" + Utilities.stdPath("runtime\\extensions.dll") + "', 'sqlite3_extensions_init')");
			statement.execute("SELECT load_extension('" + Utilities.stdPath("runtime\\percentile.dll") + "', 'sqlite3_percentile_init')");
			
			if (readOnly)
				statement.close();
			else
			{
				statement.execute("PRAGMA temp_store = MEMORY");
				
				statement.execute("PRAGMA foreign_keys = ON");
				
				//AA
				statement.execute("PRAGMA journal_mode = WAL");
				statement.execute("PRAGMA wal_autocheckpoint = 1000");
				statement.execute("PRAGMA synchronous = NORMAL");
				//AA
				
				//statement.execute("vacuum");
				//statement.execute("PRAGMA auto_vacuum = 1");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS ResultsDatabase(Name VARCHAR(255), Description TEXT)");
				
				String [] sqls = getSnapshotTablesCreationSqls();
				for (int i=0; i<sqls.length; i++)
					statement.executeUpdate(sqls[i]);
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Runs(RunId INTEGER PRIMARY KEY ASC AUTOINCREMENT, ParentRunId INTEGER REFERENCES Runs(RunId) ON UPDATE CASCADE ON DELETE CASCADE, RunGuid INTEGER NOT NULL UNIQUE, SnapshotId VARCHAR(32) REFERENCES Snapshots(SnapshotId), Name VARCHAR(255) NOT NULL, RunLabel VARCHAR(255), TestSeqPickerStartIndex INTEGER NOT NULL, StartTime INTEGER, UTCOffset INTEGER, LastUpdateTime INTEGER, InitialisationStartTime INTEGER, InitialisationFinishTime INTEGER, StopTime INTEGER, AbortTime INTEGER, FinalisationStartTime INTEGER, FinalisationFinishTime INTEGER, TestControllerPort INTEGER)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS RunsParentRunIdIndex ON Runs(ParentRunId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS RunsSnapshotIdIndex ON Runs(SnapshotId)");
				statement.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS RunsRunGuidIndex ON Runs(RunGuid)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS RunProperties(RunPropertyId INTEGER PRIMARY KEY ASC AUTOINCREMENT, RunId INTEGER REFERENCES Runs(RunId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Value VARCHAR(255) NOT NULL)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS RunPropertiesRunIdIndex ON RunProperties(RunId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS ConnectorsLookup(ConnectorId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Components(ComponentId INTEGER PRIMARY KEY ASC AUTOINCREMENT, RunId INTEGER REFERENCES Runs(RunId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, ConnectorId INTEGER REFERENCES ConnectorsLookup(ConnectorId), Population INTEGER NOT NULL, Additional INTEGER NOT NULL, TaskSeqPickerStartIndex INTEGER NOT NULL, InitialisationConcurrency INTEGER NOT NULL, FinalisationConcurrency INTEGER NOT NULL, InitialisationStartTime INTEGER, InitialisationFinishTime INTEGER, InitialisationSuccessCount INTEGER, FinalisationStartTime INTEGER, FinalisationFinishTime INTEGER)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS ComponentsRunIdIndex ON Components(RunId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS ComponentsConnectorIdIndex ON Components(ConnectorId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS ComponentProperties(ComponentPropertyId INTEGER PRIMARY KEY ASC AUTOINCREMENT, ComponentId INTEGER REFERENCES Components(ComponentId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Value VARCHAR(255) NOT NULL)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS ComponentPropertiesComponentIdIndex ON ComponentProperties(ComponentId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS ControlsLookup(ControlId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS ControlChanges(ControlChangeId INTEGER PRIMARY KEY ASC AUTOINCREMENT, ComponentId INTEGER REFERENCES Components(ComponentId) ON UPDATE CASCADE ON DELETE CASCADE, ControlId INTEGER REFERENCES ControlsLookup(ControlId), Timestamp INTEGER NOT NULL, Value INTEGER NOT NULL)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS ControlChangesComponentIdIndex ON ControlChanges(ComponentId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS ControlChangesControlIdIndex ON ControlChanges(ControlId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS SectionTypesLookup(SectionTypeId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL)");		
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Sections(SectionId INTEGER PRIMARY KEY ASC AUTOINCREMENT, ParentSectionId INTEGER REFERENCES Sections(SectionId) ON UPDATE CASCADE ON DELETE CASCADE, ComponentId INTEGER REFERENCES Components(ComponentId) ON UPDATE CASCADE ON DELETE CASCADE, SectionTypeId INTEGER REFERENCES SectionTypesLookup(SectionTypeId), Name VARCHAR(255) NOT NULL DEFAULT '')");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SectionsComponentIdIndex ON Sections(ComponentId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SectionsSectionTypeIdIndex ON Sections(SectionTypeId)");
				
				try
				{
					statement.execute("SELECT ParentSectionId, Name FROM Sections LIMIT 1");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SectionsParentSectionIdIndex ON Sections(ParentSectionId)");
					sectionsTableUpgraded = true;
				}
				catch (SQLException e){}

				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Timers(TimerId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SectionId INTEGER REFERENCES Sections(SectionId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255), IsSubSequence INTEGER, IsScriptBased INTEGER, IsEventBased INTEGER DEFAULT 1)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS TimersSectionsIdIndex ON Timers(SectionId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS TimersIsSubSequenceIndex ON Timers(IsSubSequence)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS TimerProperties(TimerPropertyId INTEGER PRIMARY KEY ASC AUTOINCREMENT, TimerId INTEGER REFERENCES Timers(TimerId) ON UPDATE CASCADE ON DELETE CASCADE, AgentId INTEGER NOT NULL, Iteration INTEGER NOT NULL, Name VARCHAR(255) NOT NULL, Value VARCHAR(255) NOT NULL, UNIQUE (TimerId, AgentId, Iteration, Name))");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS TimerPropertiesTimerIdIndex ON TimerProperties(TimerId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS StdTimerProperties(StdTimerPropertyId INTEGER PRIMARY KEY ASC AUTOINCREMENT, TimerId INTEGER REFERENCES Timers(TimerId) ON UPDATE CASCADE ON DELETE CASCADE, AgentId INTEGER NOT NULL, Iteration INTEGER NOT NULL, StdTimerPropertyLookupId INTEGER NOT NULL, Value VARCHAR(255) NOT NULL, UNIQUE (TimerId, AgentId, Iteration, StdTimerPropertyLookupId))");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS StdTimerPropertiesTimerIdIndex ON StdTimerProperties(TimerId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS StdTimerPropertiesLookup(StdTimerPropertyLookupId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL, ConnectorId REFERENCES ConnectorsLookup(ConnectorId))");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS StdTimerPropertiesLookupConnectorIdIndex ON StdTimerPropertiesLookup(ConnectorId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Timings(TimingId INTEGER PRIMARY KEY ASC AUTOINCREMENT, TimerId INTEGER REFERENCES Timers(TimerId) ON UPDATE CASCADE ON DELETE CASCADE, AgentId INTEGER NOT NULL, Iteration INTEGER NOT NULL, StartTime INTEGER NOT NULL, FinishTime INTEGER, WaitTime INTEGER, FailCount INTEGER, StartConcurrency INTEGER, FinishConcurrency INTEGER)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS TimingsTimerIdIndex ON Timings(TimerId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS TimingsFinishTimeIndex ON Timings(FinishTime)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS LogLevelsLookup(LogLevelId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Logs(LogId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SectionId INTEGER REFERENCES Sections(SectionId) ON UPDATE CASCADE ON DELETE CASCADE, AgentId INTEGER NOT NULL, Iteration INTEGER NOT NULL, Timestamp INTEGER NOT NULL, LogLevelId INTEGER REFERENCES LogLevelsLookup(LogLevelId), Message " + (maxLogMessageSize > 0 ? "VARCHAR(" + maxLogMessageSize + ")" : "TEXT") + ")");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS LogsSectionIdIndex ON Logs(SectionId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS LogsTimestampIndex ON Logs(Timestamp DESC)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS LogsLogLevelIdIndex ON Logs(LogLevelId)");

				statement.executeUpdate("CREATE TABLE IF NOT EXISTS SegmentTypesLookup(SegmentTypeId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Priority INTEGER NOT NULL, Description VARCHAR(255) NOT NULL)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Segments(SegmentId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SegmentTypeId INTEGER REFERENCES SegmentTypesLookup(SegmentTypeId), RunId INTEGER REFERENCES Runs(RunId) ON UPDATE CASCADE ON DELETE CASCADE, SectionTypeId INTEGER REFERENCES SectionTypesLookup(SectionTypeId) ON UPDATE CASCADE ON DELETE CASCADE, ComponentId INTEGER REFERENCES Components(ComponentId) ON UPDATE CASCADE ON DELETE CASCADE, ControlChangeId INTEGER REFERENCES ControlChanges(ControlChangeId) ON UPDATE CASCADE ON DELETE CASCADE, Description VARCHAR(255) NOT NULL, StartTime INTEGER NOT NULL, FinishTime INTEGER, IsManual INTEGER DEFAULT 0, IsStable INTEGER DEFAULT 0, RunCount INTEGER, FailCount INTEGER)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SegmentsSegmentTypeIdIndex ON Segments(SegmentTypeId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SegmentsRunIdIndex ON Segments(RunId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SegmentsSectionTypeIdIndex ON Segments(SectionTypeId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SegmentsComponentIdIndex ON Segments(ComponentId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SegmentsControlChangeIdIndex ON Segments(ControlChangeId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS HostsLookup(HostId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL UNIQUE)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS DataCollectorTypesLookup(DataCollectorTypeId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Code VARCHAR(16) UNIQUE NOT NULL, Name VARCHAR(255) NOT NULL)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS MetricsLookup(MetricId INTEGER PRIMARY KEY ASC AUTOINCREMENT, Name VARCHAR(255) NOT NULL, Type INTEGER NOT NULL, DataCollectorTypeId INTEGER REFERENCES DataCollectorTypesLookup(DataCollectorTypeId), UNIQUE (MetricId, Type, DataCollectorTypeId))");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS MetricsLookupDataCollectorTypeIdIndex ON MetricsLookup(DataCollectorTypeId)");
				
				statement.executeUpdate("CREATE TABLE IF NOT EXISTS Samples(SampleId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SectionId INTEGER REFERENCES Sections(SectionId) ON DELETE CASCADE, AgentId INTEGER NOT NULL, Iteration INTEGER NOT NULL, StartTime INTEGER NOT NULL, FinishTime INTEGER NOT NULL)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SamplesSectionIdIndex ON Samples(SectionId)");
				statement.executeUpdate("CREATE INDEX IF NOT EXISTS SamplesFinishTimeIndex ON Samples(FinishTime)");
				
				if (simpleSamplesMode)
				{
					statement.executeUpdate("CREATE TABLE IF NOT EXISTS SampledValues(SampledValueId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SampleId INTEGER REFERENCES Samples(SampleId) ON DELETE CASCADE, HostId INTEGER REFERENCES HostsLookup(HostId), MetricId INTEGER REFERENCES MetricsLookup(MetricId), Value DOUBLE NOT NULL)");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampledValuesSampleId ON SampledValues(SampleId)");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampledValuesHostIdIndex ON SampledValues(HostId)");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampledValuesMetricIdIndex ON SampledValues(MetricId)");
				}
				else
				{
					// NB: Although the SampledMetricId in the SampledValues table refers to the SampledMetrics table, it doesn't actually have a formal foreign-key constraint.
					// This is not ideal, but with that foreign-key constraint in place it takes an unacceptably long time to delete Samples records (possibly because of a cyclical dependency of some kind ???).
					
					statement.executeUpdate("CREATE TABLE IF NOT EXISTS SampledMetrics(SampledMetricId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SectionId INTEGER REFERENCES Sections(SectionId) ON DELETE CASCADE, HostId INTEGER REFERENCES HostsLookup(HostId), MetricId INTEGER REFERENCES MetricsLookup(MetricId))");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampledMetricsSectionIdIndex ON SampledMetrics(SectionId)");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampledMetricsHostIdIndex ON SampledMetrics(HostId)");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampledMetricsMetricIdIndex ON SampledMetrics(MetricId)");
					
					statement.executeUpdate("CREATE TABLE IF NOT EXISTS SampledValues(SampledValueId INTEGER PRIMARY KEY ASC AUTOINCREMENT, SampleId INTEGER REFERENCES Samples(SampleId) ON DELETE CASCADE, SampledMetricId INTEGER, Value DOUBLE NOT NULL)");
					statement.executeUpdate("CREATE INDEX IF NOT EXISTS SampleValuesSampleId ON SampledValues(SampleId)");	// An index on the column that references the Samples table seems to help deletion performance enormously.
				}
				
				sqls = getAgentHostsTableCreationSqls();
				for (int i=0; i<sqls.length; i++)
					statement.executeUpdate(sqls[i]);

				statement.close();
				statement = null;
				
				pending = new BatchUpdate[6];
				pending[TIMINGS] 			= new BatchUpdate("INSERT INTO Timings VALUES (?,?,?,?,?,?,?,?,?,?)", "Timings");
				pending[LOGS] 				= new BatchUpdate("INSERT INTO Logs VALUES (?,?,?,?,?,?,?)", "Logs");
				if (simpleSamplesMode)
					pending[SAMPLED_VALUES] 			= new BatchUpdate("INSERT INTO SampledValues VALUES (?,?,?,?,?)", "Samples");
				else
					pending[SAMPLED_VALUES] 			= new BatchUpdate("INSERT INTO SampledValues VALUES (?,?,?,?)", "Samples");
				pending[STD_TIMER_PROPS] 	= new BatchUpdate("INSERT OR REPLACE INTO StdTimerProperties VALUES (?,?,?,?,?,?)", "StdTimerProperties");
				pending[TIMER_PROPS]	 	= new BatchUpdate("INSERT OR REPLACE INTO TimerProperties VALUES (?,?,?,?,?,?)", "TimerProperties");
				pending[CONTROLS] 			= new BatchUpdate("INSERT INTO ControlChanges VALUES (?,?,?,?,?)", "ControlChanges");
				
				connection.setAutoCommit(false);
				
				insertor = new BatchUpdater();
				updater = new Thread(new ThreadGroup(getClass().getSimpleName()), insertor);
				updater.setName(getClass().getSimpleName() + "::" + insertor.getClass().getSimpleName());
				updater.start();
			}
			
			logger.debug(methodDesc, "Database connection established - SQLite " + connection.getMetaData().getDatabaseProductVersion());
		}
		catch (Throwable t)
		{
			if (statement != null)
				try{statement.close();}catch(Throwable ignore){}
			
			throw new SCException(SCProtocol.INTERNAL_ERR, "Database connection failed", t);
		}
	}
	
	private String [] getSnapshotTablesCreationSqls()
	{
		return new String[]
		{
			"CREATE TABLE IF NOT EXISTS Behaviours(BehaviourId VARCHAR(32) PRIMARY KEY, Name VARCHAR(255) NOT NULL, Description TEXT, Connector VARCHAR(255) NOT NULL, Placeholders TEXT, WaitTime INTEGER NOT NULL, Hint INTEGER, Deprecated INTEGER NOT NULL, Behaviour BLOB NOT NULL, Size INTEGER NOT NULL, Digest TEXT NOT NULL, CONSTRAINT UniqueBehaviour UNIQUE (Digest))",
			"CREATE TABLE IF NOT EXISTS BehaviourMappings(MappingId VARCHAR(32) PRIMARY KEY NOT NULL, BehaviourId VARCHAR(32) NOT NULL REFERENCES Behaviours(BehaviourId) ON UPDATE CASCADE ON DELETE CASCADE)",
			"CREATE TABLE IF NOT EXISTS Snapshots(SnapshotId VARCHAR(32) PRIMARY KEY NOT NULL, MappingId VARCHAR(32) REFERENCES BehaviourMappings(MappingId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Description TEXT, EngineHost VARCHAR(255), EnginePort INTEGER, LogLevel INTEGER, WaitTime INTEGER, CONSTRAINT UniqueSnapshotName UNIQUE (Name))",
			"CREATE TABLE IF NOT EXISTS SnapshotMappings(WorkflowMappingId VARCHAR(32) NOT NULL REFERENCES BehaviourMappings(MappingId) ON UPDATE CASCADE ON DELETE CASCADE, Placeholder VARCHAR(255) NOT NULL, MappingId VARCHAR(32) REFERENCES BehaviourMappings(MappingId) ON UPDATE CASCADE ON DELETE CASCADE, PRIMARY KEY(WorkflowMappingId, Placeholder))",
			"CREATE INDEX IF NOT EXISTS BehaviourMappingsBehaviourIdIndex ON BehaviourMappings(BehaviourId)",
			"CREATE INDEX IF NOT EXISTS SnapshotsMappingIdIndex ON Snapshots(MappingId)",
			"CREATE INDEX IF NOT EXISTS SnapshotsMappingsWorkflowMappingIdIndex ON SnapshotMappings(WorkflowMappingId)",
			"CREATE INDEX IF NOT EXISTS SnapshotsMappingsMappingIdIndex ON SnapshotMappings(MappingId)"
		};
	}
	
	private String [] getAgentHostsTableCreationSqls()
	{
		return new String[]
		{
				"CREATE TABLE If NOT EXISTS AgentHosts(AgentId INTEGER NOT NULL, ComponentId INTEGER REFERENCES Components(ComponentId) ON UPDATE CASCADE ON DELETE CASCADE, HostId INTEGER REFERENCES HostsLookup(HostId) ON UPDATE CASCADE ON DELETE CASCADE, PRIMARY KEY(AgentId, ComponentId, HostId))",
				"CREATE INDEX IF NOT EXISTS AgentHostsComponentIdIndex ON AgentHosts(ComponentId)",
				"CREATE INDEX IF NOT EXISTS AgentHostsHostIdIndex ON AgentHosts(HostId)"
		};
	}
	
	public void finalise(String methodDesc) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".finalise(" + db + (readOnly?", ReadOnly":"") + ")");
		
		finished = true;	// Signal updater thread to finish
		
		if (updater != null)
		{
			try{updater.join();}catch (InterruptedException e){}	// Wait for updater thread to finish
			updater = null;
		}

		if (pending != null)
			for (int i=0; i<pending.length; i++)
				pending[i].close();

		SCException exc = null;
		
		if (connection != null)
		{
			if (!readOnly)
			{
				try
				{
					connection.commit();
					connection.setAutoCommit(true);
				}
				catch (Throwable t)
				{
					logger.warning(methodDesc, "Failed to activate auto-commit before attempting to close writeable connection.", t);
				}
				
				Statement statement = null;
				ResultSet rs = null;

				try
				{
					statement = connection.createStatement();					
					rs = statement.executeQuery("PRAGMA journal_mode");
					
					if (rs.getString(1).equalsIgnoreCase("WAL"))
						statement.execute("PRAGMA journal_mode = DELETE");
				}
				catch (Throwable t)
				{
					logger.warning(methodDesc, "Failed to change database journal-mode from 'WAL' to 'DELETE' before attempting to close writeable connection.", t);
				}
				
				if (rs != null)
					try{rs.close(); statement = null;}catch(Throwable ignore){}
				if (statement != null)
					try{statement.close(); statement = null;}catch(Throwable ignore){}
			}
				
			try
			{
				connection.close();
				connection = null;
			}
			catch (Throwable t)
			{
				logger.error(methodDesc, "Failed to close database connection.", t);
				
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to cleanup and close database connection.", t);				
			}
		}
		else
			logger.log(methodDesc, "Database connection already closed.");
		
		if (exc != null)
			throw exc;
		
		logger.debug(methodDesc, "Database connection closed.");
	}
	
	////	Upgrade from legacy schema		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public void upgrade(SCBehaviour scb, String legacyId, String legacyTestName, String legacySnapshotName, String description, String engineHost, int enginePort, int waitTime, int logLevel) throws SCException
	{
		if (connection != null)
		{
			String methodDesc = getClass().getSimpleName() + ".upgradeStppdb";
			
			Statement statement = null;
			String sql = "";
			try
			{
				statement = connection.createStatement();
				
				// Create new Snapshots and Behaviours tables
				String [] sqls = getSnapshotTablesCreationSqls();
				for (int i=0; i<sqls.length; i++)
					statement.executeUpdate(sql = sqls[i]);
				
				//statement.executeUpdate("UPDATE Runs SET RunId = RunGuid");
				
				// Add SnapshotId columns to Runs table
				statement.executeUpdate(sql="ALTER TABLE Runs ADD SnapshotId VARCHAR(32) REFERENCES Snapshots(SnapshotId)");
				statement.executeUpdate(sql="ALTER TABLE Runs ADD UTCOffset INTEGER");
				
				// Add new columns to Timers table
				statement.executeUpdate(sql="ALTER TABLE Timers ADD IsSubSequence");
				statement.executeUpdate(sql="ALTER TABLE Timers ADD IsScriptBased");
				statement.executeUpdate(sql="ALTER TABLE Timers ADD IsEventBased DEFAULT 1");
				statement.executeUpdate(sql="UPDATE Timers SET IsSubSequence=0, IsScriptBased=0, IsEventBased=1 WHERE Name='Total'");
				statement.executeUpdate(sql="UPDATE Timers SET IsSubSequence=1 WHERE Name!='Total'");
				
				StringBuffer buf = new StringBuffer();
				buf.append("WITH Sums(TimerId, StartConcurrencies, FinishConcurrencies) AS\n");
				buf.append("(\n");
				buf.append("\tSELECT\n");
				buf.append("\t\tTimerId,\n");
				buf.append("\t\tSUM (StartConcurrency) AS StartConcurrencies,\n");
				buf.append("\t\tSUM (FinishConcurrency) AS FinishConcurrencies\n");
				buf.append("\tFROM\n");
				buf.append("\t\tTimings\n");
				buf.append("\tGROUP BY\n");
				buf.append("\t\tTimerId\n");
				buf.append(")\n");
				buf.append("UPDATE Timers SET IsScriptBased=1, IsEventBased=0 WHERE TimerId IN (SELECT TimerId FROM Sums WHERE StartConcurrencies IS NULL AND FinishConcurrencies IS NULL)\n");
				statement.executeUpdate(sql=buf.toString());
				
				// Add new columns to SegmentTypesLookup table
				statement.executeUpdate(sql="ALTER TABLE Segments ADD SectionTypeId INTEGER REFERENCES SectionTypesLookup(SectionTypeId) ON UPDATE CASCADE ON DELETE CASCADE");
				statement.executeUpdate(sql="ALTER TABLE Segments ADD ControlChangeId INTEGER REFERENCES ControlChanges(ControlChangeId) ON UPDATE CASCADE ON DELETE CASCADE");
				statement.executeUpdate(sql="ALTER TABLE Segments ADD IsManual INTEGER DEFAULT 0");
				statement.executeUpdate(sql="ALTER TABLE Segments ADD IsStable INTEGER DEFAULT 0");
				
				// Populate the new columns in the SegmentTypesLookup table 
				int initialisationSectionTypeId = getSectionTypeId(methodDesc, "Initialisation");
				int executeSectionTypeId = getSectionTypeId(methodDesc, "Main Loop");
				int finalisationSectionTypeId = getSectionTypeId(methodDesc, "Finalisation");

				statement.executeUpdate(sql="UPDATE Segments SET SectionTypeId=" + executeSectionTypeId + ", IsStable=1 WHERE SegmentId IN (SELECT SegmentId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentTypesLookup.Description='" + SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED + "' AND Priority >= " + SEGMENT_PRIORITY_INITIAL_QUIET + ")");
				statement.executeUpdate(sql="UPDATE Segments SET SectionTypeId=" + executeSectionTypeId + ", IsStable=1  WHERE SegmentId IN (SELECT SegmentId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentTypesLookup.Description='" + SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED + "' AND Priority >= " + SEGMENT_PRIORITY_INITIAL_QUIET + ")");
				statement.executeUpdate(sql="UPDATE Segments SET SectionTypeId=" + executeSectionTypeId + ", IsManual=1, IsStable=1 WHERE SegmentId IN (SELECT SegmentId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentTypesLookup.Description='" + SEGMENT_TYPE_MANUAL + "' AND Priority >= " + SEGMENT_PRIORITY_MANUAL + ")");
				statement.executeUpdate(sql="UPDATE Segments SET SectionTypeId=" + initialisationSectionTypeId + " WHERE SegmentId IN (SELECT SegmentId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentTypesLookup.Description IN ('" + SEGMENT_TYPE_TEST_INITIALISATION + "', '" + SEGMENT_TYPE_TESTCOMPONENT_INITIALISATION + "'))");
				statement.executeUpdate(sql="UPDATE Segments SET SectionTypeId=" + executeSectionTypeId + " WHERE SegmentId IN (SELECT SegmentId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentTypesLookup.Description IN ('" + SEGMENT_TYPE_TEST_MAINLOOP + "', '" + SEGMENT_TYPE_TEST_STOP + "', '" + SEGMENT_TYPE_TESTCOMPONENT_STEADYSTATE_REQUESTED + "', '" + SEGMENT_TYPE_TESTCOMPONENT_RAMP + "'))");
				statement.executeUpdate(sql="UPDATE Segments SET SectionTypeId=" + finalisationSectionTypeId + " WHERE SegmentId IN (SELECT SegmentId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentTypesLookup.Description IN ('" + SEGMENT_TYPE_TEST_FINALISATION + "', '" + SEGMENT_TYPE_TESTCOMPONENT_FINALISATION + "'))");

				// Assign Control-Changes to Segments (based on matching Segments.StartTime with ControlChanges.Timestamp).
				buf = new StringBuffer();
				buf.append("WITH CCs(SegmentId, ControlChangeId) AS\n");
				buf.append("(\n");
				buf.append("\tSELECT\n");
				buf.append("\t\tSegmentId,\n");
				buf.append("\t\tControlChanges.ControlChangeId\n");
				buf.append("\tFROM\n");
				buf.append("\t\tSegments\n");
				buf.append("\t\tJOIN\n");
				buf.append("\t\tSegmentTypesLookup USING (SegmentTypeId)\n");
				buf.append("\t\tJOIN\n");
				buf.append("\t\tControlChanges ON (Segments.ComponentId = ControlChanges.ComponentId AND Segments.StartTime = ControlChanges.Timestamp)\n"); 
				buf.append("\tWHERE\n");
				buf.append("\t(\n");
				buf.append("\t\tSegmentTypesLookup.Description IN ('TestComponent Steady-State Requested')\n");
				buf.append("\t\tAND\n");
				buf.append("\t\tPriority=300\n");
				buf.append("\t)\n");
				buf.append("\tOR\n");
				buf.append("\t(\n");
				buf.append("\t\tSegmentTypesLookup.Description IN ('TestComponent Driving-Concurrency Ramp')\n");
				buf.append("\t\tAND\n");
				buf.append("\t\tPriority>=250\n");
				buf.append("\t)\n");
				buf.append(")\n");
				buf.append("UPDATE Segments SET ControlChangeId = (SELECT ControlChangeId FROM CCs WHERE Segments.SegmentId = CCs.SegmentId)\n");
				statement.executeUpdate(sql=buf.toString());
				
				// Changes to Driving-Concurrency are associated with 2 segments (1st the transition, then the steady-state).
				// Here we set the ControlChangeId for the 2nd of these (which would not've been updated by the previous update
				// due to its StartTime not matching any  ControlChanges.Timestamp).
				// We do this by matching the FinishTime of the transition segment with the StartTime of its steady-state segment.
				buf = new StringBuffer();
				buf.append("WITH CCs(SegmentId, ComponentId, FinishTime, ControlChangeId) AS\n");
				buf.append("(\n");
				buf.append("\tSELECT\n");
				buf.append("\t\tSegmentId,\n");
				buf.append("\t\tComponentId,\n");
				buf.append("\t\tFinishTime,\n");
				buf.append("\t\tControlChangeId\n");
				buf.append("\tFROM\n");
				buf.append("\t\tSegments\n");
				buf.append("\t\tJOIN\n");
				buf.append("\t\tSegmentTypesLookup USING (SegmentTypeId)\n");
				buf.append("\tWHERE\n");
				buf.append("\t\tSegmentTypesLookup.Description = 'TestComponent Driving-Concurrency Ramp'\n");
				buf.append("\t\tAND\n");
				buf.append("\t\tPriority>=250\n");
				buf.append(")\n");
				buf.append("UPDATE\n");
				buf.append("\tSegments\n");
				buf.append("SET ControlChangeId = (SELECT ControlChangeId FROM CCs WHERE CCs.ComponentId = Segments.ComponentId AND CCs.FinishTime = Segments.StartTime)\n"); 
				buf.append("WHERE\n");
				buf.append("\tDescription LIKE '%active users - User-Ramp complete'\n");
				buf.append("\tAND\n");
				buf.append("\tSegmentTypeId = (SELECT SegmentTypeId FROM SegmentTypesLookup WHERE Description = 'TestComponent Steady-State Requested' AND Priority=300)\n");
				statement.executeUpdate(sql=buf.toString());
				
				
				// Create AgentHosts table
				sqls = getAgentHostsTableCreationSqls();
				for (int i=0; i<sqls.length; i++)
					statement.executeUpdate(sql = sqls[i]);

				statement.close();
				statement = null;
				
				connection.commit();
			}
			catch (Throwable t)
			{
				try{if (statement != null) statement.close();}catch(Throwable ignore){}
				
				if (statement == null)
					throw new SCException(SCProtocol.INTERNAL_ERR, "Database upgrade failed - Failed to access database.", t);
				else
					 throw new SCException(SCProtocol.USEAGE_ERR, "Database upgrade failed - SQL:[" + sql + "]", t); 
			}

			//
			// We've now created the new tables and modified existing ones as necessary.
			//
			// Next we need to capture the old TestDefinition (or the one provided) into our new Snapshots/Behaviours tables.
			//
			
			String behaviour = scb != null ? null : singleCellQuery(methodDesc, "SELECT Behaviour FROM Behaviour");
			
			if (scb != null || !Utilities.isBlank(behaviour))
			{
				String newDatabaseName = "Untitled";
				String newDatabaseDesc = "";
				String newSnapshotName = "Untitled";

				if (!(legacyTestName == null && legacySnapshotName == null))
				{
					if (legacySnapshotName == null)
					{
						newDatabaseName = legacyTestName;
						newDatabaseDesc = "Imported from legacy Test-Results-Database - " + legacyTestName;
						newSnapshotName = legacyTestName;
					}
					else
					{
						newDatabaseName = legacySnapshotName;
						newDatabaseDesc = "Imported from legacy Snapshot-Database - " + legacySnapshotName;
						newSnapshotName = legacySnapshotName;
					}
				}
				
				setName(methodDesc, newDatabaseName);
				setDescription(methodDesc, newDatabaseDesc);
				
				ArrayList<String> preexistingSnapshotIds = new ArrayList<String>();
				StppdbQuery q = stppdbQuery(methodDesc, "SELECT DISTINCT SnapshotId FROM Snapshots");
				for (int i=0; i<q.getRowCount(); i++)
					preexistingSnapshotIds.add(q.getCell(i, 0));
				q.close();
				
				String snapshotId = null;
				
				if (scb != null)
					snapshotId = getSnapshotId(methodDesc, newSnapshotName, scb, engineHost, enginePort, logLevel, waitTime, true);
				else
					snapshotId = getSnapshotId(methodDesc, newSnapshotName, HexData.hexStringToString(behaviour), engineHost, enginePort, logLevel, waitTime, true);
				
				if (!Utilities.isBlank(snapshotId))
				{
					setSnapshotName(methodDesc, snapshotId, newSnapshotName);
					setSnapshotDescription(methodDesc, snapshotId, description);
					
					if (!Utilities.isBlank(legacyId) && !preexistingSnapshotIds.contains(snapshotId))	// Preserve legacyId if asked (and if its a new snapshot, which it should be).
					{
						stppdbUpdate(methodDesc, "UPDATE Snapshots SET SnapshotId='" + legacyId + "' WHERE SnapshotId='" + snapshotId + "'");
						snapshotId = legacyId;
					}
					
					if (legacySnapshotName != null)
						stppdbUpdate(methodDesc, "UPDATE Runs SET SnapshotId='" + snapshotId + "' WHERE ParentRunId IS NULL");
					else if (legacyTestName != null)
						stppdbUpdate(methodDesc, "UPDATE Runs SET SnapshotId='" + snapshotId + "' WHERE ParentRunId IS NULL AND StartTime = (SELECT MAX(StartTime) FROM Runs WHERE ParentRunId IS NULL)");
					
					stppdbUpdate(methodDesc, "DROP TABLE IF EXISTS Behaviour");
				}
				else
					throw new SCException(SCProtocol.INTERNAL_ERR, "Database upgrade failed - Failed to create Snapshot.");
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, READONLY_MSG);
	}
	
	/**
	 * For backwards compatibility with deprecated Scapa API calls, we need the concept of a default Snapshot.
	 * @deprecated
	 */
	private String getDefaultSnapshotId(String methodDesc) throws SCException
	{
		// First, try most recently run Snapshot
		String snapshotId = singleCellQuery(methodDesc, "SELECT SnapshotId FROM Runs WHERE StartTime=(SELECT MAX(StartTime) FROM Runs WHERE SnapshotId IS NOT NULL)");
		
		if (Utilities.isBlank(snapshotId))
			snapshotId = singleCellQuery(methodDesc, "SELECT MAX(SnapshotId) FROM Snapshots");
		
		if (Utilities.isBlank(snapshotId))
			throw new SCException(SCProtocol.USEAGE_ERR, "No Test-Definition found - Results-Database contains no Snapshots");

		return snapshotId;
	}
	
	/**
	 * @deprecated
	 */
	public String getTestDefinition(String methodDesc) throws SCException
	{
		return getSnapshotTestDefinition(methodDesc, getDefaultSnapshotId(methodDesc));
	}
	
	/**
	 * @deprecated
	 */
	public void setTestDefinition(String methodDesc, String testDefinition) throws SCException
	{
		// We should maybe do nothing here, but for now we are storing the test-definition.
		getSnapshotId(methodDesc, null, testDefinition, "localhost", EngineConnector.DEFAULT_LISTENER_PORT, Logger.WARNING, -1, true);
	}
	
	/**
	 * @deprecated
	 */
	public String getTestDefinitionDigest(String methodDesc) throws SCException
	{
		return SCProject.getDigest(getTestDefinition(methodDesc));
	}
	
	/**
	 * @deprecated
	 */
	public int getComponentWaitTime(String methodDesc) throws SCException
	{
		String snapshotId = getDefaultSnapshotId(methodDesc);
		
		try
		{
			return getBehaviourWaitTime(methodDesc, getBehaviourIdForMappingId(methodDesc, getSnapshotBehaviourMappingId(methodDesc, snapshotId)));
		}
		catch (Exception e)
		{
			throw e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get total wait-time from root Task of Snapshot: " + snapshotId, e);
		}
	}
	
	
	////	Database Identity (File-Path, Name and Description) 		/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String getDBPath()
	{
		return dbPath;
	}
	
	public String getName(String methodDesc) throws SCException
	{
		String name = singleCellQuery(methodDesc, "SELECT Name FROM ResultsDatabase");
		return name == null ? "Untitled" : name;
	}
	
	public void setName(String methodDesc, String name) throws SCException
	{
		boolean rowExists = Integer.parseInt(singleCellQuery(methodDesc, "SELECT COUNT(*) FROM ResultsDatabase")) > 0;

		name = SCController.escapeSingleQuotes(name);
		
		if (rowExists)
			commitSqlUpdate("UPDATE ResultsDatabase SET Name='" + name + "'");
		else
			commitSqlUpdate("INSERT INTO ResultsDatabase (Name) VALUES ('" + name + "')");
	}

	public String getDescription(String methodDesc) throws SCException
	{
		String description = singleCellQuery(methodDesc, "SELECT Description FROM ResultsDatabase");
		return description == null ? "" : description;
	}
	
	public void setDescription(String methodDesc, String description) throws SCException
	{
		boolean rowExists = Integer.parseInt(singleCellQuery(methodDesc, "SELECT COUNT(*) FROM ResultsDatabase")) > 0;

		description = SCController.escapeSingleQuotes(description);
		
		if (rowExists)
			commitSqlUpdate("UPDATE ResultsDatabase SET Description='" + description + "'");
		else
			commitSqlUpdate("INSERT INTO ResultsDatabase (Name, Description) VALUES ('Untitled', '" + description + "')");
	}


	////	Snapshots, Behaviours and Behaviour-Mappings	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String getSnapshotId(String methodDesc, String snapshotName, String behaviour, String engineHost, int enginePort, int logLevel, int waitTime, boolean create) throws SCException
	{
		return getSnapshotId(methodDesc, snapshotName, new SCBehaviour(behaviour), engineHost, enginePort, logLevel, waitTime, create);	
	}
	
	public String getSnapshotId(String methodDesc, String snapshotName, SCBehaviour behaviourModel, String engineHost, int enginePort, int logLevel, int waitTime, boolean create) throws SCException
	{
		String snapshotId = null;
		SCException exc = null;
		String name, id, mapping, host, port, log, wait;
		
		if (engineHost == null)
			engineHost = "localhost";

		// Get a result-set containing details of all snapshots whose 'Main' behaviour matches the root of our SCBehaviour tree 
		StppdbQuery q = stppdbQuery(methodDesc, "SELECT SnapshotId, Snapshots.Name, MappingId, EngineHost, EnginePort, LogLevel, Snapshots.WaitTime FROM Snapshots JOIN BehaviourMappings USING (MappingId) JOIN Behaviours USING (BehaviourId) WHERE Digest = '" + behaviourModel.getDigest() + "'");
		
		// Cycle through the resulting Snapshots, checking if any match fully (i.e. all the way down the Tasks tree).
		for (int i=0; i<q.getRowCount() && snapshotId == null && exc == null; i++)
		{
			id		= q.getCell(i, 0);
			name	= q.getCell(i, 1);	// Database schema means name column cannot be NULL
			mapping = q.getCell(i, 2);
			host	= q.getCell(i, 3);
			port	= q.getCell(i, 4);
			log		= q.getCell(i, 5);
			wait	= q.getCell(i, 6);
			
			if (host == null)
				host = "localhost";
			
			try
			{
				if (snapshotName == null || snapshotName.equals(name))
					if (engineHost.equals(host))
						if (port != null && enginePort == Integer.parseInt(port))
							if (log != null && logLevel == Integer.parseInt(log))
								if ((wait == null && waitTime == -1) || (wait != null && waitTime == Integer.parseInt(wait)))
									if (mapping != null && matchBehaviour(methodDesc, mapping, behaviourModel))
										snapshotId = id;	// Found a matching Snapshot
			}
			catch (NumberFormatException e)
			{
				logger.warning(methodDesc, "Unexpected " + e.getClass().getSimpleName() + " matching Snapshot: " + id, e);
			}
			catch (SCException e){exc = e;}
		}

		q.close();
		
		if (exc != null)
			throw exc;
		
		if (snapshotId == null && create)
			snapshotId = createSnapshot(methodDesc, snapshotName, behaviourModel, engineHost, enginePort, logLevel, waitTime);
			
		return snapshotId;
	}
	
	private boolean matchBehaviour(String methodDesc, String behaviourMappingId, SCBehaviour behaviour) throws SCException
	{
		boolean matched = true;
		SCException exc = null;
		
		StppdbQuery q = stppdbQuery(methodDesc, "SELECT SnapshotMappings.MappingId, Placeholder, Digest FROM SnapshotMappings JOIN BehaviourMappings ON SnapshotMappings.MappingId = BehaviourMappings.MappingId JOIN Behaviours ON BehaviourMappings.BehaviourId = Behaviours.BehaviourID WHERE WorkflowMappingId='" + behaviourMappingId + "'");
		
		try
		{
			if (q.getRowCount() > 0)
			{	
				SCBehaviour child;
				String digest;
				
				for (int i=0; i<q.getRowCount() && matched; i++)
				{
					child = behaviour.getPlacholderBehaviour(q.getCell(i, 1));
					digest = q.getCell(i, 2);
					
					if (child.getDigest().equals(digest))
						matched = matchBehaviour(methodDesc, q.getCell(i, 0), child);
					else
						matched = false;
				}
			}
			else if (behaviour.getPlaceholders().length > 0)
				matched = false;
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " matching Behaviour-Mapping: " + behaviourMappingId, t); 
		}
			
		q.close();
		
		if (exc != null)
			throw exc;
		
		return matched;
	}
	
	public synchronized String createSnapshot(String methodDesc, String name, SCBehaviour behaviour, String engineHost, int enginePort, int logLevel, int waitTime) throws SCException
	{
		String snapshotId = null;
		
		String rootBehaviourId = getBehaviourId(methodDesc, behaviour, true);
		
		name = getUniqueObjectName(methodDesc, name, "Snapshot", "SELECT DISTINCT Name FROM Snapshots");
		snapshotId = getUniqueId(methodDesc, SCProjectsHelper.SNAPSHOT_TLA, "Snapshots", "SnapshotId");
		
		String escName = SCController.escapeSingleQuotes(name);
		
		stppdbUpdate(methodDesc, "INSERT INTO Snapshots (SnapshotId, Name, MappingId, EngineHost, EnginePort, LogLevel, WaitTime) VALUES ('" + snapshotId + "', '" + escName + "', NULL, '" + engineHost + "', " + enginePort + ", " + logLevel + ", " + (waitTime >= 0 ? waitTime : "NULL") + ")");
		
		if (!Utilities.isBlank(snapshotId))
		{
			String behaviourMappingId = mapSnapshotBehaviour(methodDesc, snapshotId, rootBehaviourId);
			
			String [] placeholders = behaviour.getPlaceholders();
			
			for (int i=0; i<placeholders.length; i++)
				mapPlaceholder(methodDesc, behaviourMappingId, placeholders[i], behaviour.getPlacholderBehaviour(placeholders[i]));
		}

		return snapshotId;
	}
	
	private void mapPlaceholder(String methodDesc, String workflowBehaviourMappingId, String placeholder, SCBehaviour behaviour) throws SCException
	{
		String behaviourId = getBehaviourId(methodDesc, behaviour, true);
			
		if (!Utilities.isBlank(behaviourId))
		{
			String placeholderBehaviourMappingId = mapPlaceholderBehaviour(methodDesc, workflowBehaviourMappingId, placeholder, behaviourId);
			
			if (!Utilities.isBlank(placeholderBehaviourMappingId))
			{
				String [] placeholders = behaviour.getPlaceholders();
				
				for (int i=0; i<placeholders.length; i++)
					mapPlaceholder(methodDesc, placeholderBehaviourMappingId, placeholders[i], behaviour.getPlacholderBehaviour(placeholders[i]));
			}
		}
	}

	private String getBehaviourId(String methodDesc, SCBehaviour behaviour, boolean create) throws SCException
	{
		methodDesc += ".getBehaviourId(Create=" + create + ")";
		
		String behaviourId = singleCellQuery(methodDesc, "SELECT BehaviourId FROM Behaviours WHERE Digest='" + behaviour.getDigest() + "'");
		
		if (Utilities.isBlank(behaviourId))
		{
			SCException exc = null;
			
			PreparedStatement statement = null;
			
			try
			{
				behaviourId = getUniqueId(methodDesc, SCProjectsHelper.COMPONENT_TLA, "Behaviours", "BehaviourId");

				String placeholdersCSL = behaviour.getPlaceholdersCSL();
				
				String createSql = "INSERT INTO Behaviours (BehaviourId, Name, Description, Connector, Behaviour, Digest, Size, Hint, Placeholders, WaitTime, Deprecated) VALUES ('" + behaviourId + "', '" + SCController.escapeSingleQuotes(behaviour.getName()) + "', '" + SCController.escapeSingleQuotes(behaviour.getDescription()) + "', '" + behaviour.getConnector() + "', ?, '" + behaviour.getDigest() + "', " + behaviour.getTaskSize() + ", " + behaviour.getEditorHint() + ", " + (placeholdersCSL == null ? "NULL" : ("'" + SCController.escapeSingleQuotes(placeholdersCSL) + "'")) + ", " + behaviour.getWaitTime() + ", " + behaviour.getDeprecated() + ")";
				
				statement = connection.prepareStatement(createSql);
				statement.setBytes(1, Utilities.gzipString(behaviour.getTaskXml()));
				statement.executeUpdate();
			}
			catch (Exception e)
			{
				exc = e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to create new Behaviour", e);
			}
			
			if (statement != null)
				try{statement.close();}catch (SQLException ignore){}

			if (exc != null)
				throw exc;
		}
		
		return behaviourId;
	}
	
	public String getBehaviour(String methodDesc, String behaviourId) throws SCException
	{
		SCException exc = null;
		String sql = "SELECT Behaviour FROM Behaviours WHERE BehaviourId='" + behaviourId + "'";
		String taskXml = null;
		
		try
		{
			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet resultSet = statement.executeQuery();
			
			if (resultSet.next())
			{
				InputStream zippedTask = resultSet.getBinaryStream("Behaviour");
				taskXml = Utilities.gunzipString(zippedTask);
				zippedTask.close();
			}
			else
				exc = new SCException(SCProtocol.INTERNAL_ERR, "No Behaviour found for BehaviourId " + behaviourId);
			
			if (resultSet != null)
				try{resultSet.close();}catch(Throwable ignore){}
			if (statement != null)
				try{statement.close();}catch (Throwable ignore){}
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour for BehaviourId: " + behaviourId, t);
		}
		
		if (exc != null)
			throw exc;
		
		return taskXml;
	}
	
	public String getBehaviourName(String methodDesc, String behaviourId) throws SCException
	{
		return singleCellQuery(methodDesc, "SELECT Name FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
	}

	public String getBehaviourDescription(String methodDesc, String behaviourId) throws SCException
	{
		return singleCellQuery(methodDesc, "SELECT Description FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
	}

	public int getBehaviourSize(String methodDesc, String behaviourId) throws SCException
	{
		int size = -1;
		String strSize = singleCellQuery(methodDesc, "SELECT Hint FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
		
		if (!Utilities.isBlank(strSize))
			try
			{
				size = Integer.parseInt(strSize);
			}
			catch (NumberFormatException e){}

		return size;
	}

	public int getBehaviourHint(String methodDesc, String behaviourId) throws SCException
	{
		int hint = -1;
		String strHint = singleCellQuery(methodDesc, "SELECT Hint FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
		
		if (!Utilities.isBlank(strHint))
			try
			{
				hint = Integer.parseInt(strHint);
			}
			catch (NumberFormatException e){}

		return hint;
	}

	public int getBehaviourDeprecated(String methodDesc, String behaviourId) throws SCException
	{
		int deprecated = -1;
		String strDeprecated = singleCellQuery(methodDesc, "SELECT Deprecated FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
		
		if (!Utilities.isBlank(strDeprecated))
			try
			{
				deprecated = Integer.parseInt(strDeprecated);
			}
			catch (NumberFormatException e){}

		return deprecated;
	}

	public int getBehaviourWaitTime(String methodDesc, String behaviourId) throws SCException
	{
		int waitTime = -1;
		String strWaitTime = singleCellQuery(methodDesc, "SELECT WaitTime FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
		
		if (!Utilities.isBlank(strWaitTime))
			try
			{
				waitTime = Integer.parseInt(strWaitTime);
			}
			catch (NumberFormatException e){}

		return waitTime;
	}

	public String getBehaviourPlaceholders(String methodDesc, String behaviourId) throws SCException
	{
		String placeholders = singleCellQuery(methodDesc, "SELECT Placeholders FROM Behaviours WHERE BehaviourId='" + behaviourId + "'");
		return placeholders == null ? "" : placeholders;
	}

	public String getSnapshotBehaviourMappingId(String methodDesc, String snapshotId) throws SCException
	{
		return singleCellQuery(methodDesc, "SELECT MappingId FROM Snapshots WHERE SnapshotId='" + snapshotId + "'");
	}
	
	public String getBehaviourIdForMappingId(String methodDesc, String behaviourMappingId) throws SCException
	{
		return singleCellQuery(methodDesc, "SELECT BehaviourId FROM BehaviourMappings WHERE MappingId='" + behaviourMappingId + "'");
	}
	
	public String getPlaceholderBehaviourMappingId(String methodDesc, String workflowBehaviourMappingId, String placeholderName) throws SCException
	{
		return singleCellQuery(methodDesc, "SELECT MappingId FROM SnapshotMappings WHERE WorkflowMappingId='" + workflowBehaviourMappingId + "' AND Placeholder='" + SCController.escapeSingleQuotes(placeholderName) + "'");
	}
	
	private void deleteBehaviourMappings(String methodDesc, String behaviourMappingId) throws SCException
	{
		methodDesc += ".deleteBehaviourMappings(" + behaviourMappingId + ")";
		
		if (!Utilities.isBlank(behaviourMappingId))
		{
			SCException exc = null;	
			StppdbQuery q = stppdbQuery(methodDesc, "SELECT MappingId FROM SnapshotMappings WHERE WorkflowMappingId='" + behaviourMappingId + "'");
			try
			{
				for (int i=0; i<q.getRowCount(); i++)
					deleteBehaviourMappings(methodDesc, q.getCell(i, 0));
			}
			catch (Throwable t)
			{
				exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " deleting Behaviour-Mapping: " + behaviourMappingId, t);
			}
			q.close();
			
			if (exc != null)
				throw exc;
			
			stppdbUpdate(methodDesc, "DELETE FROM SnapshotMappings WHERE WorkflowMappingId='" + behaviourMappingId + "'");
			
			stppdbUpdate(methodDesc, "DELETE FROM BehaviourMappings WHERE MappingId='" + behaviourMappingId + "'");
		}
	}

	private String setBehaviourMapping(String methodDesc, String behaviourMappingId, String behaviourId) throws SCException
	{
		methodDesc += ".setBehaviourMapping(OldMappingId:" + behaviourMappingId + ", NewBehaviourId:" + behaviourId + ")";
		
		String postMappingId = behaviourMappingId;
		
		if (!behaviourId.equals(getBehaviourIdForMappingId(methodDesc, behaviourMappingId)))
		{
			SCException exc = null;
			StppdbQuery q = stppdbQuery(methodDesc, "SELECT MappingId FROM SnapshotMappings WHERE WorkflowMappingId='" + behaviourMappingId + "'");
			try
			{
				for (int i=0; i<q.getRowCount(); i++)
					deleteBehaviourMappings(methodDesc, q.getCell(i, 0));
			}
			catch (Throwable t)
			{
				exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " deleting Behaviour-Mapping: " + behaviourMappingId, t);
			}

			q.close();

			if (exc != null)
				throw exc;

			if (!Utilities.isBlank(behaviourId))
 				stppdbUpdate(methodDesc, "UPDATE BehaviourMappings SET BehaviourId='" + behaviourId + "' WHERE MappingId='" + behaviourMappingId + "'");
			else
			{
				stppdbUpdate(methodDesc, "DELETE FROM BehaviourMappings WHERE MappingId='" + behaviourMappingId + "'");
				postMappingId = null;
			}
		}
		
		return postMappingId;
	}

	public synchronized String mapSnapshotBehaviour(String methodDesc, String snapshotId, String behaviourId) throws SCException
	{
		methodDesc += ".mapSnapshotBehaviour(SnapshotId:" + snapshotId + ", BehaviourId:" + behaviourId + ")";
		
		String behaviourMappingId = getSnapshotBehaviourMappingId(methodDesc, snapshotId);
		
		if (!Utilities.isBlank(behaviourMappingId))
		{
			behaviourMappingId = setBehaviourMapping(methodDesc, behaviourMappingId, behaviourId);
		}
		else if (!Utilities.isBlank(behaviourId))
		{
			if (!Utilities.isBlank((behaviourMappingId = newBehaviourMappingId(methodDesc, behaviourId))))
				stppdbUpdate(methodDesc, "UPDATE Snapshots SET MappingId='" + behaviourMappingId + "' WHERE SnapshotId='" + snapshotId + "'");
			else
				throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to create new BehaviourMapping ???");
		}
		
		logger.verbose(methodDesc, "BehaviourMapping:[" + behaviourMappingId + "]");
		
		return behaviourMappingId;
	}
	
	public String mapPlaceholderBehaviour(String methodDesc, String workflowBehaviourMappingId, String placeholderName, String behaviourId) throws SCException
	{
		methodDesc += ".mapPlaceholderBehaviour(WorkflowMappingId: " + workflowBehaviourMappingId + ", Placeholder: '" + placeholderName + "', BehaviourId: " + behaviourId + ")";
		
		String placeholderBehaviourMappingId = getPlaceholderBehaviourMappingId(methodDesc, workflowBehaviourMappingId, placeholderName);
		
		if (!Utilities.isBlank(placeholderBehaviourMappingId))
		{
			placeholderBehaviourMappingId = setBehaviourMapping(methodDesc, placeholderBehaviourMappingId, behaviourId);
		}
		else if (!Utilities.isBlank(behaviourId))
		{
			if (!Utilities.isBlank((placeholderBehaviourMappingId = newBehaviourMappingId(methodDesc, behaviourId))))
			{
				placeholderName = SCController.escapeSingleQuotes(placeholderName);
				
				stppdbUpdate(methodDesc, "DELETE FROM SnapshotMappings WHERE WorkflowMappingId='" + workflowBehaviourMappingId + "' AND Placeholder='" + placeholderName + "'");
				stppdbUpdate(methodDesc, "INSERT INTO SnapshotMappings (WorkflowMappingId, Placeholder, MappingId) VALUES ('" + workflowBehaviourMappingId + "', '" + placeholderName + "', '" + placeholderBehaviourMappingId + "')");
			}
		}
		
		logger.debug(methodDesc, "MappingId:[" + placeholderBehaviourMappingId + "]");
		
		return placeholderBehaviourMappingId;
	}
	
	private String newBehaviourMappingId(String methodDesc, String behaviourId) throws SCException
	{
		String behaviourMappingId = null;
		
		String allMappingsForBehaviourSql = "SELECT MappingId FROM BehaviourMappings WHERE BehaviourId='" + behaviourId + "'";
		
		ArrayList<String> mappingsBefore = new ArrayList<String>();
		
		StppdbQuery q = stppdbQuery(methodDesc, allMappingsForBehaviourSql);
		for (int i=0; i<q.getRowCount(); i++)
			mappingsBefore.add(q.getCell(i, 0));
		q.close();
			
		behaviourMappingId = getUniqueId(methodDesc, SCProjectsHelper.COMPONENT_MAPPING_TLA, "BehaviourMappings", "MappingId");
		
		stppdbUpdate(methodDesc, "INSERT INTO BehaviourMappings (MappingId, BehaviourId) VALUES ('" + behaviourMappingId + "', '" + behaviourId + "')");
		
		q = stppdbQuery(methodDesc, allMappingsForBehaviourSql);
		for (int i=q.getRowCount() - 1; i>=0 && Utilities.isBlank(behaviourMappingId); i--)
			if (!mappingsBefore.contains(q.getCell(i, 0)))
				behaviourMappingId = q.getCell(i, 0);
		q.close();
		
		return behaviourMappingId;
	}
	
	private String getSnapshotProperty(String methodDesc, String snapshotId, String columnName) throws SCException
	{
		return singleCellQuery(methodDesc, "SELECT " + columnName + " FROM Snapshots WHERE SnapshotId='" + snapshotId + "'");
	}
	
	public String getSnapshotName(String callerDesc, String snapshotId) throws SCException
	{
		String name = getSnapshotProperty(callerDesc, snapshotId, "Name");
		return name == null ? "Untitled" : name;
	}
	
	public void setSnapshotName(String callerDesc, String snapshotId, String name) throws SCException
	{
		commitSqlUpdate("UPDATE Snapshots SET Name='" + SCController.escapeSingleQuotes(name) + "' WHERE SnapshotId='" + snapshotId + "'");
	}

	public String getSnapshotDescription(String callerDesc, String snapshotId) throws SCException
	{
		String description = getSnapshotProperty(callerDesc, snapshotId, "Description");
		return description == null ? "" : description;
	}
	
	public void setSnapshotDescription(String callerDesc, String snapshotId, String description) throws SCException
	{
		commitSqlUpdate("UPDATE Snapshots SET Description='" + SCController.escapeSingleQuotes(description) + "' WHERE SnapshotId='" + snapshotId + "'");
	}

	public String getSnapshotEngineHost(String callerDesc, String snapshotId) throws SCException
	{
		String engineHost = getSnapshotProperty(callerDesc, snapshotId, "EngineHost");
		return Utilities.isBlank(engineHost) ? "localhost" : engineHost;
	}
	
	public void setSnapshotEngineHost(String callerDesc, String snapshotId, String engineHost) throws SCException
	{
		commitSqlUpdate("UPDATE Snapshots SET EngineHost='" + SCController.escapeSingleQuotes(engineHost) + "' WHERE SnapshotId='" + snapshotId + "'");
	}

	public int getSnapshotEnginePort(String callerDesc, String snapshotId) throws SCException
	{
		String enginePort = getSnapshotProperty(callerDesc, snapshotId, "EnginePort");
		if (Utilities.isBlank(enginePort))
			enginePort = "" + EngineConnector.DEFAULT_LISTENER_PORT;
		
		try
		{
			return Integer.parseInt(enginePort);
		}
		catch (NumberFormatException e)
		{
			return EngineConnector.DEFAULT_LISTENER_PORT;
		}
	}
	
	public void setSnapshotEnginePort(String callerDesc, String snapshotId, int enginePort) throws SCException
	{
		commitSqlUpdate("UPDATE Snapshots SET EnginePort=" + enginePort + " WHERE SnapshotId='" + snapshotId + "'");
	}

	public int getSnapshotWaitTime(String callerDesc, String snapshotId) throws SCException
	{
		String waitTime = getSnapshotProperty(callerDesc, snapshotId, "WaitTime");
		if (Utilities.isBlank(waitTime))
			waitTime = "-1";
		
		try
		{
			return Integer.parseInt(waitTime);
		}
		catch (NumberFormatException e)
		{
			return -1;
		}
	}
	
	public void setSnapshotWaitTime(String callerDesc, String snapshotId, int waitTime) throws SCException
	{
		commitSqlUpdate("UPDATE Snapshots SET WaitTime=" + waitTime + " WHERE SnapshotId='" + snapshotId + "'");
	}

	public int getSnapshotLogLevel(String callerDesc, String snapshotId) throws SCException
	{
		String logLevel = getSnapshotProperty(callerDesc, snapshotId, "LogLevel");
		if (Utilities.isBlank(logLevel))
			logLevel = "" + Logger.WARNING;
		
		try
		{
			return Integer.parseInt(logLevel);
		}
		catch (NumberFormatException e)
		{
			return Logger.WARNING;
		}
	}
	
	public void setSnapshotLogLevel(String callerDesc, String snapshotId, int logLevel) throws SCException
	{
		commitSqlUpdate("UPDATE Snapshots SET LogLevel=" + logLevel + " WHERE SnapshotId='" + snapshotId + "'");
	}
	
	public String getSnapshotTestDefinition(String callerDesc, String snapshotId) throws SCException
	{
		return resolveSnapshot(callerDesc, snapshotId, getSnapshotBehaviourMappingId(callerDesc, snapshotId));
	}
	
	private String resolveSnapshot(String methodDesc, String snapshotId, String behaviourMappingId) throws SCException
	{
		methodDesc += ".resolveSnapshot('" + snapshotId + "', '" + behaviourMappingId + "')";
		
		SCException exc = null;
		
		String behaviour = getBehaviour(methodDesc, "" + getBehaviourIdForMappingId(methodDesc, behaviourMappingId));
		
		StppdbQuery query = stppdbQuery(methodDesc, "SELECT Placeholder, MappingId FROM SnapshotMappings WHERE WorkflowMappingId='" + behaviourMappingId + "'");
		
		try
		{
			int placeholdersCount = query.getRowCount();
			
			if (placeholdersCount > 0)
			{
				Scapa5Test test = new Scapa5Test(TEMTestComponent.constructFromTask(behaviour, "" + behaviourMappingId));
				
				for (int i=0; i<placeholdersCount; i++)
				{
					String placeholderName = query.getCell(i, 0);
					String placeholderBehaviourMappingId = query.getCell(i, 1);
					
					Scapa5TestComponent placeholderComponent = test.getComponent(placeholderName);
					
					if (placeholderComponent != null)
						placeholderComponent.setTaskString(HexData.stringToHexString(resolveSnapshot(methodDesc, snapshotId, placeholderBehaviourMappingId)));
					else
						throw new SCException(SCProtocol.INTERNAL_ERR, "Cannot construct test-definition for Snapshot '" + getSnapshotName(methodDesc, snapshotId) + "' - Placeholder '" + placeholderName + "' not found in Task");
				}
				
				behaviour = new DocumentHelper().convertDocumentToStringNoDTD(test.getScapaPapiTestComponent().getDomElement().getOwnerDocument());
			}
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " resolving behaviour for Snapshot: " + snapshotId + ", Behaviour-Mapping: " + behaviourMappingId, t);
		}
		
		query.close();
		
		if (exc != null)
			throw exc;
		
		return behaviour;
	}
	
	public long getFirstLiveRun(String methodDesc) throws SCException
	{
		return getFirstLiveRun(methodDesc, "ParentRunId IS NULL");
	}
	
	private long getFirstLiveRun(String methodDesc, String startingRunClause) throws SCException
	{
		long liveRunGuid = -1;

		StringBuffer sql = new StringBuffer();
		sql.append("WITH RECURSIVE RunsTree(RunId, ParentRunId) AS\n");
		sql.append("(\n");
		sql.append("\tSELECT r.RunId, r.ParentRunId FROM Runs r WHERE r." + startingRunClause + "\n");
		sql.append("\tUNION ALL\n");
		sql.append("\tSELECT r.RunId, r.ParentRunId FROM Runs r JOIN RunsTree t ON t.RunId = r.ParentRunId\n");
		sql.append(")\n");
		sql.append("SELECT RunGuid, TestControllerPort FROM Runs JOIN RunsTree USING (RunId) WHERE TestControllerPort > 0\n");
		
		StppdbQuery tcPorts = stppdbQuery(methodDesc, sql.toString());
		for (int i=0; liveRunGuid < 0 && i<tcPorts.getRowCount(); i++)
			try
			{
				Socket socket = new Socket((String)null, Integer.parseInt(tcPorts.getCell(i, 1)));
				
				DataOutputStream outStream = new DataOutputStream(socket.getOutputStream());
				
				/*
				 * Let's not risk trying to read off the socket and therefore possibly blocking here.
				 * 
				 * This means we risk the possibility that the process on the other end of the socket is not actually a TestController.
				 * But that's unlikely, and is also a bad situation more generally (we shouldn't try to deal with it here).
				 * 

				DataInputStream inStream = new DataInputStream(socket.getInputStream());

				outStream.writeShort(STCTestController.ALLOW_MULTIPLE_CLIENTS);
				boolean allow = inStream.readBoolean();
				System.out.println(methodDesc + " - Detected TestController - AllowMultipleClients: " + allow);
				*/
				
				outStream.writeShort(STCTestController.TERMINATE);	// Terminate the connection (not the TestController).
				
				//try{inStream.close();}catch(Exception ignore){}
				try{outStream.close();}catch(Exception ignore){}
				try{socket.close();}catch(Exception ignore){}
				
				liveRunGuid = Long.parseLong(tcPorts.getCell(i, 0));
			}
			catch (Exception ignore){}
		tcPorts.close();
		
		return liveRunGuid;
	}
	
	public void deleteSnapshot(String methodDesc, String snapshotId, boolean alsoDeleteRuns) throws SCException
	{
		if (alsoDeleteRuns)
		{
			long liveRunGuid = getFirstLiveRun(methodDesc, "SnapshotId='" + snapshotId + "'");
			
			if (liveRunGuid < 0)
				stppdbUpdate(methodDesc, "DELETE FROM Runs WHERE SnapshotId='" + snapshotId + "'");
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Cannot delete Snapshot: " + snapshotId + " - Associated Run: " + liveRunGuid + " is running (TestController detected)");
		}
		else
			stppdbUpdate(methodDesc, "UPDATE Runs SET SnapshotId = NULL WHERE SnapshotId='" + snapshotId + "'");
		
		// Delete the behaviour mappings tree for the snapshot
		deleteBehaviourMappings(methodDesc, getSnapshotBehaviourMappingId(methodDesc, snapshotId));
		
		// Delete the snapshot itself (should've already happened, by deleting its behaviour mapping)
		stppdbUpdate(methodDesc, "DELETE FROM Snapshots WHERE SnapshotId='" + snapshotId + "'");

		// Delete any dangling (un-referenced) Behaviours
		stppdbUpdate(methodDesc, "DELETE FROM Behaviours WHERE Behaviours.BehaviourId IN (SELECT Behaviours.BehaviourId FROM Behaviours LEFT JOIN BehaviourMappings ON Behaviours.BehaviourId=BehaviourMappings.BehaviourId WHERE BehaviourMappings.BehaviourId IS NULL)");
	}
	
	////	Runs, Sections, Components, Timers, etc	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public int createRunId(String methodDesc, ScapaTest test) throws SCException
	{
		long runGuid = 0;
		long parentRunGuid = 0;
		int testControllerPort = 0;
		
		if (test instanceof STCTest)
		{
			runGuid = ((STCTest)test).getPreConfiguredRunGuid();
			parentRunGuid = ((STCTest)test).getParentRunGuid();
			testControllerPort = ((STCTest)test).getTestControllerPort();
		}

		return createRunId(methodDesc, test.getTitle(), test.testSequentialPickerStartIndex, "", runGuid, parentRunGuid, testControllerPort);
	}
	
	public int createRunId(String methodDesc, String title, int testSeqPicker, String description, long runGuid, long parentRunGuid, int testControllerPort) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".createRunId('" + title + "')");
		
		logger.verbose(methodDesc, "PreConfiguredRunGuid:[" + runGuid + "], PreconfiguredParentRunGuid:[" + parentRunGuid + "], Port:[" + testControllerPort + "], Description:['" + description + "']");
		
		synchronized (this)
		{
			int runId = 0;
			int parentRunId = 0;
			
			if (parentRunGuid > 0 && (parentRunId = getId(methodDesc + "--CheckParentExists", null, "SELECT RunId FROM Runs WHERE RunGuid=" + parentRunGuid, "RunId")) < 0)
				throw new SCException(SCProtocol.USEAGE_ERR, "Parent RunGuid '" + parentRunGuid + "' not found.");
			
			if (runGuid > 0)
			{
				if (getId(methodDesc + "--CheckPreconfiguredRunGuidIsUnique", null, "SELECT RunId FROM Runs WHERE RunGuid=" + runGuid, "RunId") > 0)	// Check its unique
					throw new SCException(SCProtocol.TYPE_ERR, "RunGuid '" + runGuid + "' is not valid - The RunGuid already exists.");
			}
			else
			{
				runGuid = Long.parseLong(SCProjectsHelper.uniqueLongId());
				while (getId(methodDesc + "--CheckGeneratedRunGuidIsUnique", null, "SELECT RunId FROM Runs WHERE RunGuid=" + runGuid, "RunId") > 0)	// Ensure its unique
					runGuid = Long.parseLong(SCProjectsHelper.uniqueLongId());
			}
			
			runId = getId(methodDesc + "--CreateNewRun", 
							"INSERT INTO Runs (RunId, ParentRunId, RunGuid, Name, RunLabel, TestSeqPickerStartIndex, TestControllerPort) VALUES (NULL, " + (parentRunId > 0 ? parentRunId : "NULL") + ", " + runGuid + ", '" + title + "', '" + SCController.escapeSingleQuotes(description) + "', " + testSeqPicker + "," + testControllerPort + ")",
							"SELECT RunId FROM Runs WHERE RunGuid=" + runGuid,
							"RunId");
			
			logger.log(methodDesc, "New Run Created - RunId:[" + runId + "], RunGuid:[" + runGuid + "], ParentRunGuid:[" + parentRunGuid + "]");
			
			return runId;
		}
	}

	public long getRunGuid(String methodDesc, int runId) throws SCException
	{
		return getGuid(methodDesc, "SELECT RunGuid FROM Runs WHERE RunId=" + runId);
	}

	public long getParentRunGuid(String methodDesc, int runId) throws SCException
	{
		return getGuid(methodDesc, "SELECT Parents.RunGuid FROM RUNS AS Parents JOIN RUNS AS Children ON Parents.RunId=Children.ParentRunId WHERE Children.RunId=" + runId);
	}
	
	private long getGuid(String methodDesc, String sql) throws SCException
	{
		long guid = 0;
		String guidStr = singleCellQuery(methodDesc, sql);
		
		if (!Utilities.isBlank(guidStr))
			try
			{
				guid = Long.parseLong(guidStr);
			}
			catch (NumberFormatException e)
			{
				logger.warning(methodDesc, "SQL Query:[" + sql + "] yielded a RunGuid value not parseable as a long - Value:[" + guidStr + "]");
			}
		
		return guid;		
	}
	
	public void deleteRun(String methodDesc, long runGuid) throws SCException
	{
		long liveRunGuid = getFirstLiveRun(methodDesc, "RunGuid=" + runGuid);
		
		if (liveRunGuid < 0)
			stppdbUpdate(methodDesc, "DELETE FROM Runs WHERE RunGuid=" + runGuid);
		else if (liveRunGuid == runGuid)
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot delete Run: " + runGuid + " - It is running (TestController detected)");
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot delete Run: " + runGuid + " - Associated Run: " + liveRunGuid + " is running (TestController detected)");
	}

	public int getComponentId(String methodDesc, int runId, Modality task, int connectorId) throws SCException
	{
		return getComponentId(methodDesc, runId, task.getNiceName(), connectorId, (task.getUseArtificialLimit() ? task.getArtificialUserLimit() : task.getCount()), (task.getUseArtificialLimit() ? task.getCount() - task.getArtificialUserLimit() : 0), task.getTaskSeqPicker(), task.getTest().initialisationConcurrency, task.getTest().finalisationConcurrency);
	}

	public int getComponentId(String methodDesc, int runId, String name, int connectorId, int population, int additional, int taskSeqPicker, int initialisationConcurrency, int finalisationConcurrency) throws SCException
	{
		name = SCController.escapeSingleQuotes(name);
		
		return getId(	methodDesc,
						"INSERT INTO Components (ComponentId, RunId, Name, ConnectorId, Population, Additional, TaskSeqPickerStartIndex, InitialisationConcurrency, FinalisationConcurrency, InitialisationSuccessCount) VALUES (NULL, " + runId + ", '" + name + "', " + connectorId + ", " + population + ", " + additional + ", " + taskSeqPicker + ", " + initialisationConcurrency + ", " + finalisationConcurrency + ", 0)",
						"SELECT ComponentId FROM Components WHERE RunId=" + runId + " AND Name='" + name + "'",
						"ComponentId");
	}

	public int getLogLevelId(String methodDesc, String logLevelName) throws SCException
	{
		logLevelName = SCController.escapeSingleQuotes(logLevelName);
		
		return getId(	methodDesc,
						"INSERT INTO LogLevelsLookup (LogLevelId, Name) VALUES (NULL, '" + logLevelName + "')",
						"SELECT LogLevelId FROM LogLevelsLookup WHERE Name='" + logLevelName + "'",
						"LogLevelId");
	}
	
	public int getSectionTypeId(String methodDesc, String sectionName) throws SCException
	{
		sectionName = SCController.escapeSingleQuotes(sectionName);
		
		return getId(	methodDesc,
						"INSERT INTO SectionTypesLookup (SectionTypeId, Name) VALUES (NULL, '" + sectionName + "')",
						"SELECT SectionTypeId FROM SectionTypesLookup WHERE Name='" + sectionName + "'",
						"SectionTypeId");
	}

	/*
	public int getSectionId(String methodDesc, int componentId, int sectionTypeId) throws SCException
	{
		return getId(	methodDesc,
						"INSERT INTO Sections (SectionId, ComponentId, SectionTypeId) VALUES (NULL, " + componentId + ", " + sectionTypeId + ")",
						"SELECT SectionId FROM Sections WHERE ComponentId=" + componentId + " AND SectionTypeId=" + sectionTypeId + "",
						"SectionId");
	}
	*/

	public int getSectionId(String methodDesc, int componentId, int parentSectionId, int sectionTypeId, String sectionName) throws SCException
	{
		if (!sectionsTableUpgraded)
		{
			try
			{
				singleCellQuery(methodDesc, "SELECT ParentSectionId, Name FROM Sections LIMIT 1");
			}
			catch (SCException e)
			{
				stppdbUpdate(methodDesc, "ALTER TABLE Sections ADD ParentSectionId INTEGER REFERENCES Sections(SectionId) ON UPDATE CASCADE ON DELETE CASCADE");
				stppdbUpdate(methodDesc, "ALTER TABLE Sections ADD Name VARCHAR(255) NOT NULL DEFAULT ''");
				stppdbUpdate(methodDesc, "CREATE INDEX IF NOT EXISTS SectionsParentSectionIdIndex ON Sections(ParentSectionId)");
				stppdbUpdate(methodDesc, "UPDATE Sections Set Name=(SELECT Name FROM SectionTypesLookup WHERE SectionTypeId=Sections.SectionTypeId)");
			}
			
			sectionsTableUpgraded = true;
		}
		
		if (Utilities.isBlank(sectionName))
			sectionName = parentSectionId > 0 ? "Untitled" : singleCellQuery(methodDesc, "SELECT Name FROM SectionTypesLookup WHERE SectionTypeId=" + sectionTypeId);

		return getId(	methodDesc,
						"INSERT INTO Sections (SectionId, ParentSectionId, ComponentId, SectionTypeId, Name) VALUES (NULL, " + (parentSectionId > 0 ? parentSectionId : "NULL") + ", " + componentId + ", " + sectionTypeId + ", '" + sectionName + "')",
						"SELECT SectionId FROM Sections WHERE ComponentId=" + componentId + " AND SectionTypeId=" + sectionTypeId + " AND ParentSectionId" + (parentSectionId > 0 ? ("='" + parentSectionId + "'") : " IS NULL") + " AND Name='" + sectionName + "'",
						"SectionId");
	}
	
	public int getTimerId(String methodDesc, int sectionId, String timerName, boolean scriptBased, boolean eventBased) throws SCException
	{
		boolean subSequence = !Utilities.isBlank(timerName);
		String myTimerName = subSequence ? SCController.escapeSingleQuotes(timerName) : "Total";
		
		return getId(	methodDesc,
						"INSERT INTO Timers (TimerId, SectionId, Name, IsSubSequence, IsScriptBased, IsEventBased) VALUES (NULL, " + sectionId + ", '" + myTimerName + "', " + (subSequence?1:0) + ", " + (scriptBased?1:0) + ", " + (eventBased?1:0) + ")",
						"SELECT TimerId FROM Timers WHERE SectionId=" + sectionId + " AND Name='" + myTimerName + "' AND IsSubSequence " + (subSequence?"!":"") + "= 0 AND IsScriptBased " + (scriptBased?"!":"") + "= 0 AND IsEventBased " + (eventBased?"!":"") + "= 0",
						"TimerId");
	}
	
	public int getDataCollectorTypeId(String methodDesc, String code, String name) throws SCException
	{
		String upperCaseCode = code.toUpperCase();
		name = SCController.escapeSingleQuotes(name);
		
		return getId(	methodDesc,
						"INSERT INTO DataCollectorTypesLookup (DataCollectorTypeId, Code, Name) VALUES (NULL, '" + upperCaseCode + "', '" + name + "')",
						"SELECT DataCollectorTypeId FROM DataCollectorTypesLookup WHERE Code='" + upperCaseCode + "'",
						"DataCollectorTypeId");
	}

	public int getMetricId(String methodDesc, String metricName, long type, int dataCollectorTypeId) throws SCException
	{
		metricName = SCController.escapeSingleQuotes(metricName);
		
		return getId(	methodDesc,
						"INSERT INTO MetricsLookup (MetricId, Name, Type, DataCollectorTypeId) VALUES (NULL, '" + metricName + "', " + type + ", " + dataCollectorTypeId + ")",
						"SELECT MetricId FROM MetricsLookup WHERE Name='" + metricName + "' AND DataCollectorTypeId=" + dataCollectorTypeId + " AND Type=" + type,
						"MetricId");
	}

	public int getSampledMetricId(String methodDesc, int hostId, String metricName, long type, int dataCollectorTypeId, int sectionId) throws SCException
	{
		int metricId = getMetricId(methodDesc, metricName, type, dataCollectorTypeId);
		
		return getId(	methodDesc,
						"INSERT INTO SampledMetrics(SampledMetricId, SectionId, HostId, MetricId) VALUES (NULL, " + sectionId + ", " + hostId + ", " + metricId + ")",
						"SELECT SampledMetricId FROM SampledMetrics WHERE SectionId=" + sectionId + " AND HostId=" + hostId + " AND MetricId=" + metricId,
						"SampledMetricId");
	}

	public int getHostId(String methodDesc, String hostName) throws SCException
	{
		hostName = SCController.escapeSingleQuotes(hostName).toUpperCase();
		
		return getId(	methodDesc,
						"INSERT INTO HostsLookup (HostId, Name) VALUES (NULL, '" + hostName + "')",
						"SELECT HostId FROM HostsLookup WHERE Name='" + hostName + "'",
						"HostId");
	}

	public int getSampleId(String methodDesc, int sectionId, int agentId, int iteration, int startTime, int finishTime) throws SCException
	{
		return getId(	methodDesc,
						"INSERT INTO Samples(SampleId, SectionId, AgentId, Iteration, StartTime, FinishTime) VALUES (NULL, " + sectionId + ", " + agentId + ", " + iteration + ", " + startTime + ", " + finishTime + ")",
						"SELECT SampleId FROM Samples WHERE SectionId=" + sectionId + " AND AgentId=" + agentId + " AND Iteration=" + iteration + " AND FinishTime=" + finishTime,
						"SampleId");
	}

	public int getConnectorId(String methodDesc, String connectorName) throws SCException
	{
		connectorName = SCController.escapeSingleQuotes(connectorName);
		
		return getId(	methodDesc,
						"INSERT INTO ConnectorsLookup (ConnectorId, Name) VALUES (NULL, '" + connectorName + "')",
						"SELECT ConnectorId FROM ConnectorsLookup WHERE Name='" + connectorName + "'",
						"connectorId");
	}
	
	public int getStdTimerPropertyId(String methodDesc, int connectorId, String stdPropertyName) throws SCException
	{
		stdPropertyName = SCController.escapeSingleQuotes(stdPropertyName);
		
		return getId(	methodDesc,
						"INSERT INTO StdTimerPropertiesLookup (StdTimerPropertyLookupId, Name, connectorId) VALUES (NULL, '" + stdPropertyName + "', " + connectorId + ")",
						"SELECT StdTimerPropertyLookupId FROM StdTimerPropertiesLookup WHERE Name='" + stdPropertyName + "' AND connectorId=" + connectorId,
						"StdTimerPropertyLookupId");
	}
	
	public int getControlId(String methodDesc, String controlName) throws SCException
	{
		controlName = SCController.escapeSingleQuotes(controlName);
		
		return getId(	methodDesc,
						"INSERT INTO ControlsLookup (ControlId, Name) VALUES (NULL, '" + controlName + "')",
						"SELECT ControlId FROM ControlsLookup WHERE Name='" + controlName + "'",
						"ControlId");
	}
	
	public int getRunCount(String methodDesc) throws SCException
	{
		return Integer.parseInt(singleCellQuery(methodDesc, "SELECT Count(RunId) FROM Runs"));
	}
	
	
	////	Runtime states 	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public void testStarted(String methodDesc, int runId, long timeStamp, int utcOffset, int testControllerPort) throws SCException
	{
		commitSqlUpdate("UPDATE Runs SET StartTime=" + timeStamp + ", LastUpdateTime=" + timeStamp + ", TestControllerPort=" + testControllerPort + ", UTCOffset=" + utcOffset + " WHERE RunId=" + runId);
	}

	public void initialisationStarted(int runId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Runs SET InitialisationStartTime=" + timeStamp + ", LastUpdateTime=StartTime+" + timeStamp + " WHERE RunId=" + runId);
	}
	
	public void initialisationFinished(int runId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Runs SET InitialisationFinishTime=" + timeStamp + ", LastUpdateTime=StartTime+" +  timeStamp + " WHERE RunId=" + runId);
	}
	
	public void stop(int runId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Runs SET StopTime=" + timeStamp + ", LastUpdateTime=StartTime+" + timeStamp + " WHERE RunId=" + runId);
	}

	public void abort(int runId, int timeStamp) throws SCException
	{
		finishOpenSegments(runId, timeStamp-1);
		commitSqlUpdate("UPDATE Runs SET AbortTime=" + timeStamp + ", LastUpdateTime=StartTime+" + timeStamp + ", TestControllerPort=0 WHERE RunId=" + runId);
	}

	public void finalisationStarted(int runId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Runs SET FinalisationStartTime=" + timeStamp + ", LastUpdateTime=StartTime+" + timeStamp + " WHERE RunId=" + runId);
	}
	
	public void finalisationFinished(int runId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Runs SET FinalisationFinishTime=" + timeStamp + ", LastUpdateTime=StartTime+" + timeStamp + ", TestControllerPort=0 WHERE RunId=" + runId);
	}

	public void componentInitialisationStarted(int componentId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Components SET InitialisationStartTime=" + timeStamp + " WHERE ComponentId=" + componentId);
	}
	
	public void componentInitialisationFinished(int componentId, int timeStamp, int successCount) throws SCException
	{
		commitSqlUpdate("UPDATE Components SET InitialisationFinishTime=" + timeStamp + ", InitialisationSuccessCount=" + successCount + " WHERE ComponentId=" + componentId);
	}
	
	public void componentFinalisationStarted(int componentId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Components SET FinalisationStartTime=" + timeStamp + " WHERE ComponentId=" + componentId);
	}
	
	public void componentFinalisationFinished(int componentId, int timeStamp) throws SCException
	{
		commitSqlUpdate("UPDATE Components SET FinalisationFinishTime=" + timeStamp + " WHERE ComponentId=" + componentId);
	}
	
	
	////	Segments	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public int getSegmentTypeId(String methodDesc, String description, int priority) throws SCException
	{
		description = SCController.escapeSingleQuotes(description);
		
		return getId(	methodDesc,
						"INSERT INTO SegmentTypesLookup (SegmentTypeId, Description, Priority) VALUES (NULL, '" + description + "', " + priority + ")",
						"SELECT SegmentTypeId FROM SegmentTypesLookup WHERE Description='" + description + "'" + " AND Priority=" + priority,
						"SegmentTypeId");
	}
	
	public boolean isSegmentStarted(String methodDesc, int segmentId) throws SCException
	{
		return 	getId(methodDesc, null, "SELECT SegmentId FROM Segments WHERE SegmentId=" + segmentId + " AND FinishTime IS NULL", "SegmentId") > 0;
	}

	public boolean isSegmentStarted(String methodDesc, String segmentName, int type) throws SCException
	{
		segmentName = SCController.escapeSingleQuotes(segmentName);
		
		return 	getId(methodDesc, null, "SELECT SegmentId FROM Segments WHERE Name='" + segmentName + "' AND SegmentTypeId=" + type + " AND FinishTime IS NULL", "SegmentId") > 0;
	}
	
	public int getSegmentId(String methodDesc, String description, int type, int runId, int sectionTypeId, int componentId, int controlChangeId, long timestamp, int manual, int stable) throws SCException
	{
		description = SCController.escapeSingleQuotes(description);
		
		return getId(	methodDesc,
						"INSERT INTO Segments (SegmentId, SegmentTypeId, RunId, SectionTypeId, ComponentId, ControlChangeId, Description, StartTime, FinishTime, IsManual, IsStable, RunCount, FailCount) VALUES (NULL, " + type + ", " + (runId>0?runId:"NULL") + ", " + (sectionTypeId>0?sectionTypeId:"NULL") + ", " + (componentId>0?componentId:"NULL") + ", " + (controlChangeId>0?controlChangeId:"NULL") + ", '" + description + "', " + timestamp + ", NULL, " + (manual>=0?manual:"NULL") + ", " + (stable>=0?stable:"NULL") + ", NULL, NULL)",
						"SELECT SegmentId FROM Segments WHERE Description='" + description + "' AND SegmentTypeId=" + type + " AND StartTime=" + timestamp + " AND RunId" + (runId>0?("="+runId):" IS NULL") + " AND SectionTypeId" + (sectionTypeId>0?("="+sectionTypeId):" IS NULL") + " AND ComponentId" + (componentId>0?("="+componentId):" IS NULL") + " AND IsManual" + (manual>=0?("="+manual):" IS NULL") + " AND IsStable" + (stable>=0?("="+stable):" IS NULL"),
						"SegmentId");
	}

	public int startSegment(String methodDesc, String description, String typeDescription, int runId, int sectionTypeId, int componentId, int controlChangeId, long timeStamp, int manual, int stable, int priority) throws SCException
	{
		return getSegmentId(methodDesc, description, getSegmentTypeId(methodDesc, typeDescription, priority), runId, sectionTypeId, componentId, controlChangeId, timeStamp, manual, stable);
	}

	public void finishSegment(String methodDesc, int segmentId, int timeStamp, int runCount, int failCount) throws SCException
	{
		if (isSegmentStarted(methodDesc, segmentId))
		{
			commitSqlUpdate("UPDATE Segments SET FinishTime=" + timeStamp + (runCount>=0?(", RunCount=" + runCount):"") + (failCount>=0?(", FailCount=" + failCount):"") + " WHERE SegmentId=" + segmentId);
			
			try
			{
				// Create a new DanglingSegment, which should be destroyed again by the BatchUpdater once it has stored enough data (or enough time has passed) for it to validate the DanglingSegment's run-count.
				danglingSegments.add(new DanglingSegment(segmentId, timeStamp));
			}
			catch (Throwable t){logger.warning(methodDesc, "Unexpected, non-critical " + t.getClass().getSimpleName() + " when creating delayed Segment run-count validation object, for Segment: " + segmentId, t);}
		}
	}
	
	void finishOpenSegments(int runId, int timeStamp) throws SCException
	{
		String methodDesc = methodDesc(getClass().getSimpleName(), ".finishOpenSegments(" + runId + ", " + timeStamp + ")");

		StppdbQuery q = stppdbQuery(methodDesc, "SELECT SegmentId FROM Segments WHERE RunId=" + runId + " AND (FinishTime IS NULL OR FinishTime=0)");
		String cellValue;

		for (int i=0; i<q.getRowCount(); i++)
			if ((cellValue = q.getCell(i, 0)) != null)
				try
				{
					finishSegment(methodDesc, Integer.parseInt(cellValue), timeStamp, 0, 0);
				}
				catch (Throwable t){logger.warning(methodDesc, "Unexpected " + t.getClass().getSimpleName() + " finishing open Segment: " + cellValue, t);}
		
		q.close();
	}
	
	public static String getSegmentsCalculatedRunCountSQL(boolean unfinishedSegmentsOnly, String runGuid, String requestedSegmentIds, String mainSegmentIds) 
	{
		StringBuffer sql = new StringBuffer();

		sql.append("SELECT\n");
		sql.append("\tComponent,\n");
		sql.append("\tSegment,\n");
		sql.append("\tType,\n");
		sql.append("\tStart,\n");
		sql.append("\tFinish,\n");
		sql.append("\tIFNULL (Runs, 0) AS Runs,\n");
		sql.append("\tIFNULL (Fails, 0) AS Fails,\n");
		sql.append("\tPriority\n");
		sql.append("FROM\n");
		sql.append("(\n");
		sql.append("\t-- This first sub-query fetches basic descriptive data for all requested Segments, even those that contain no Timings.\n\n");
		sql.append("\tSELECT\n");
		sql.append("\t\tSegments.ComponentId AS Component,\n");
		sql.append("\t\tSegments.SegmentId AS Segment,\n");
		sql.append("\t\tSegments.SegmentTypeId AS Type,\n");
		sql.append("\t\tSegments.StartTime AS Start,\n");
		sql.append("\t\tSegments.FinishTime AS Finish,\n");
		sql.append("\t\tSegmentTypesLookup.Priority AS Priority\n");
		sql.append("\tFROM\n");
		sql.append("\t\tSegments\n");
		sql.append("\t\tJOIN SegmentTypesLookup USING (SegmentTypeId)\n");
		sql.append("\t\tJOIN Runs USING (RunId)\n");
		sql.append("\tWHERE\n");
		sql.append("\t\tRunGuid=" + runGuid + "\n");
		sql.append("\t\tAND\n");
		sql.append("\t\tPriority>=200    -- Ignore low-priority Segments, such as the overall 'Test Run' Segment\n");
		if (unfinishedSegmentsOnly)
		{
			sql.append("\t\tAND\n");
			
			if (Utilities.isBlank(requestedSegmentIds))
			{
				sql.append("\t\tFinish IS NULL\n");
			}
			else
			{
				sql.append("\t\t(\n");
				sql.append("\t\t\tFinish IS NULL\n");
				sql.append("\t\t\tOR\n");
				sql.append("\t\t\tSegment IN (" + requestedSegmentIds + ")\n");
				sql.append("\t\t)\n");
			}
		}
		else if (!Utilities.isBlank(requestedSegmentIds))
		{
			sql.append("\t\tAND\n");
			sql.append("\t\tSegment IN (" + requestedSegmentIds + ")\n");
		}
		sql.append(")\n");
		sql.append("LEFT JOIN\n");
		sql.append("(\n");
		sql.append("\t-- This second sub-query fetches calculated Timings counts for all requested Segments that contain Timings.\n\n");
		sql.append("\tSELECT\n");
		sql.append("\t\tSegments.SegmentId AS Segment,\n");
		sql.append("\t\tCOUNT(Timings.TimingId) AS Runs,\n");
		sql.append("\t\tSUM(CASE WHEN Timings.FailCount > 0 THEN 1 ELSE 0 END) AS Fails\n");
		sql.append("\tFROM\n");
		sql.append("\t\tTimings\n");
		sql.append("\t\tJOIN Timers USING (TimerId)\n");
		sql.append("\t\tJOIN Sections USING (SectionId)\n");
		sql.append("\t\tJOIN Components USING (ComponentId)\n");
		sql.append("\t\tJOIN Runs USING (RunId)\n");
		sql.append("\t\tJOIN Segments ON\n");
		sql.append("\t\t(\n");
		sql.append("\t\t\t-- Here lies the logic that maps (and groups) Timings in terms of the Segments in which they occur.\n\n");
		sql.append("\t\t\t-- Most fundamentally, Timings must be mapped to Segments by matching their Runs, SectionTypes, and Components.\n\n");
		sql.append("\t\t\tSegments.RunId = Runs.RunId\n");
		sql.append("\t\t\tAND\n");
		sql.append("\t\t\t(\n");
		sql.append("\t\t\t\tSegments.SectionTypeId IS NULL\n");
		sql.append("\t\t\t\tOR\n");
		sql.append("\t\t\t\tSegments.SectionTypeId = Sections.SectionTypeId\n");
		sql.append("\t\t\t)\n");
		sql.append("\t\t\tAND\n");
		sql.append("\t\t\t(\n");
		sql.append("\t\t\t\tSegments.ComponentId IS NULL\n");
		sql.append("\t\t\t\tOR\n");
		sql.append("\t\t\t\tSegments.ComponentId = Components.ComponentId\n");
		sql.append("\t\t\t)\n");
		sql.append("\t\t\tAND\n");
		sql.append("\t\t\t(\n");
		sql.append("\t\t\t\t-- For the test's main structural Segments (Test Run, Test Initialisation, Component Initialisation, Test MainLoop, Test\n");
		sql.append("\t\t\t\t-- Finalisation, and Component Finalisation), matching Timings by RunId, SectionType and ComponentId is sufficient.\n\n");
		sql.append("\t\t\t\tSegments.SegmentTypeID IN (" + mainSegmentIds.toString() + ")\n");
		sql.append("\t\t\t\tOR\n");
		sql.append("\t\t\t\t(\n");
		sql.append("\t\t\t\t\t-- For all other Segments (broadly, Control-Change and Custom Segments contained by the Test Main-Loop Segment), Timings\n");
		sql.append("\t\t\t\t\t-- must also be matched by timestamp, i.e. only map those that occurred (finished) between the Segment's bounding timestamps.\n\n");
		sql.append("\t\t\t\t\tTimings.FinishTime > Segments.StartTime\n");
		if (!unfinishedSegmentsOnly)
		{
			sql.append("\t\t\t\t\tAND\n");
			sql.append("\t\t\t\t\t(\n");
			sql.append("\t\t\t\t\t\tSegments.FinishTime IS NULL\n");
			sql.append("\t\t\t\t\t\tOR\n");
			sql.append("\t\t\t\t\t\tTimings.FinishTime <= Segments.FinishTime\n");
			sql.append("\t\t\t\t\t)\n");
		}
		sql.append("\t\t\t\t)\n");
		sql.append("\t\t\t)\n");
		sql.append("\t\t)\n");
		sql.append("\t\tJOIN SegmentTypesLookup USING (SegmentTypeId)\n");
		sql.append("\tWHERE\n");
		sql.append("\t\tRunGuid=" + runGuid + "\n");
		sql.append("\t\tAND\n");
		sql.append("\t\tSegmentTypesLookup.Priority>=200    -- Ignore low-priority Segments, such as the overall 'Test Run' Segment\n");
		sql.append("\t\tAND\n");
		sql.append("\t\tTimers.IsSubSequence=0    -- Main Section Timers only (no Sub-Sequence Timers)\n");
		if (unfinishedSegmentsOnly)
		{
			sql.append("\t\tAND\n");
			
			if (Utilities.isBlank(requestedSegmentIds))
			{
				sql.append("\t\tSegments.FinishTime IS NULL\n");
			}
			else
			{
				sql.append("\t\t(\n");
				sql.append("\t\t\tSegments.FinishTime IS NULL\n");
				sql.append("\t\t\tOR\n");
				sql.append("\t\t\tSegment IN (" + requestedSegmentIds + ")\n");
				sql.append("\t\t)\n");
			}
		}
		else if (!Utilities.isBlank(requestedSegmentIds))
		{
			sql.append("\t\tAND\n");
			sql.append("\t\tSegment IN (" + requestedSegmentIds + ")\n");
		}
		sql.append("\tGROUP BY\n");
		sql.append("\t\tSegment\n");
		sql.append(") USING (Segment)\n");
		sql.append("ORDER BY\n");
		sql.append("\tComponent,\n");
		sql.append("\tSegment\n");
		
		return sql.toString();
	}

	
	////	Standard Queries (Reports)	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public int createSegmentedTimingsQuery(String methodDesc, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		return registerQuery(methodDesc, stppdbSegmentedTimingsReport(methodDesc, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
	}

	public int createPeriodicTimingsQuery(String methodDesc, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		return registerQuery(methodDesc, stppdbPeriodicTimingsReport(methodDesc, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
	}

	public int createSegmentedSamplesQuery(String methodDesc, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		return registerQuery(methodDesc, stppdbSegmentedSamplesReport(methodDesc, runGuid, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
	}

	public int createPeriodicSamplesQuery(String methodDesc, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		return registerQuery(methodDesc, stppdbPeriodicSamplesReport(methodDesc, runGuid, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames));
	}

	public StppdbTimingsReport stppdbSegmentedTimingsReport(String methodDesc, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".createSegmentedTimingsQuery");
		
		StppdbTimingsReport report = new StppdbNamedSegmentsTimingsReport(connection, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		logger.verbose(methodDesc, "Performed Segmented-Timings-Query:[Run=" + runGuid + ", Sections(" + sectionsFilter + "), Components(" + componentsFilter + "), Timers(" + timersFilter + "), Segments(" + segmentsFilter + ")]");
		
		return report;
	}

	public StppdbTimingsReport stppdbPeriodicTimingsReport(String methodDesc, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".createPeriodicTimingsQuery");
				
		StppdbTimingsReport report = new StppdbPeriodicTimingsReport(connection, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		logger.verbose(methodDesc, "Performed Periodic-Timings-Query:[Run=" + runGuid + ", Sections(" + sectionsFilter + "), Components(" + componentsFilter + "), Timers(" + timersFilter + "), Period(Size:" + periodSize + ",Count:" + periodCount + ",Max:" + periodMaxTime + ")]");
		
		return report;
	}

	public StppdbSamplesReport stppdbSegmentedSamplesReport(String methodDesc, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".createSegmentedSamplesQuery");
		
		StppdbSamplesReport report = new StppdbNamedSegmentsSamplesReport(connection, runGuid, "", sectionsFilter, componentsFilter, sampledMetricsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		logger.verbose(methodDesc, "Performed Segmented-Samples-Query:[Run=" + runGuid + ", Sections(" + sectionsFilter + "), Components(" + componentsFilter + "), Sampled-Metrics(" + sampledMetricsFilter + "), Segments(" + segmentsFilter + ")]");
		
		return report;
	}

	public StppdbSamplesReport stppdbPeriodicSamplesReport(String methodDesc, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".createPeriodicSamplesQuery");
		
		StppdbSamplesReport report = new StppdbPeriodicSamplesReport(connection, runGuid, "", sectionsFilter, componentsFilter, sampledMetricsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		logger.verbose(methodDesc, "Performed Periodic-Samples-Query:[Run=" + runGuid + ", Sections(" + sectionsFilter + "), Components(" + componentsFilter + "), Sampled-Metrics(" + sampledMetricsFilter + "), Period(Size:" + periodSize + ",Count:" + periodCount + ",Max:" + periodMaxTime + ")]");
		
		return report;
	}

	
	////	General database querying	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	public String singleCellQuery(String methodDesc, String sql) throws SCException
	{
		String cellValue = null;
		StppdbQuery q = stppdbQuery(methodDesc, sql);
		if (q.getRowCount()>0)
			cellValue = q.getCell(0, 0);
		q.close();
		return cellValue;
	}
	
	public StppdbQuery stppdbQuery(String methodDesc, String sql) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".stppdbQuery");
		
		StppdbQuery query = new StppdbQuery(connection, sql);
		
		logger.verbose(methodDesc, "Performed Database Query:[" + sql + "]");
		
		return query;
	}
	
	public int createQuery(String methodDesc, String sql) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".createQuery");
		return registerQuery(methodDesc, stppdbQuery(methodDesc, sql));
	}
	
	private int registerQuery(String methodDesc, StppdbQuery query)
	{
		int queryId;
		
		synchronized(queries)
		{
			queryId = ++queriesCount;
			
			queries.put(new Integer(queryId), query);
			
			logger.log(methodDesc,  "Query[" + queryId + "] created");
		}
		
		return queryId;
	}
	
	public StppdbQuery getQuery(int id) throws SCException
    {
    	StppdbQuery q = queries.get(new Integer(id));
    	
    	if (q == null)
    		throw new SCException(SCProtocol.USEAGE_ERR, "Query ID:[" + id + "] not found");
    	
    	return q;
    }
	
    public void destroyQuery(String methodDesc, int id) throws SCException
    {
    	synchronized(queries)
    	{
	    	getQuery(id).close();
	   		queries.remove(new Integer(id));
	   		logger.log(methodDesc(methodDesc, ".destroyQuery(" + id  + ")"), "Query[" + id + "] destroyed");
    	}
    }

    public void refreshQuery(String methodDesc, int id) throws SCException
    {
    	getQuery(id).refresh();
   		logger.log(methodDesc(methodDesc, ".refreshQuery(" + id  + ")"), "Query[" + id + "] refreshed");
    }
    
    public int getQueryUpdateCount(String methodDesc, int id) throws SCException
    {
    	int updateCount = getQuery(id).getUpdateCount();
    	logger.log(methodDesc(methodDesc, ".getQueryUpdateCount(" + id + ")"), "UpdateCount:[" + updateCount + "]");
    	return updateCount;
    }

    public int getQueryRowCount(String methodDesc, int id) throws SCException
    {
    	int rowCount = getQuery(id).getRowCount();
    	logger.log(methodDesc(methodDesc, ".getQueryRowCount(" + id + ")"), "RowCount:[" + rowCount + "]");
    	return rowCount;
    }
	
    public int getQueryColumnCount(String methodDesc, int id) throws SCException
    {
    	int colCount = getQuery(id).getColumnCount();
    	logger.log(methodDesc(methodDesc, ".getQueryColumnCount(" + id + ")"), "ColumnCount:[" + colCount + "]");
    	return colCount;
    }

    public String getQueryColumnName(String methodDesc, int id, int col) throws SCException
    {
    	try
    	{
    		String colName = getQuery(id).getColumnName(col);
    		
    		logger.log(methodDesc(methodDesc, ".getQueryColumnName(" + id + ", Col:" + col + ")" ), "ColumnName:[" + colName + "]");
    		
    		return colName;
    	}
    	catch (IndexOutOfBoundsException e)
    	{
   			throw new SCException(SCProtocol.BOUNDS_ERR, "Requested column index (" + col + ") is out-of-bounds. Max column index is " + (getQuery(id).getColumnCount() - 1));
    	}
    }
    
    private String getQueryCell(int id, int row, int col, boolean allowNull) throws SCException
    {
    	try
    	{
    		String value = getQuery(id).getCell(row, col);
    		
    		if (value == null && !allowNull)
    			throw new SCException(SCProtocol.NULL_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has a NULL value");
    		
    		return value;
    	}
    	catch (IndexOutOfBoundsException e)
    	{  
   			throw new SCException(SCProtocol.BOUNDS_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] is out-of-bounds. Query result size is " + getQuery(id).getRowCount() + " rows, " + getQuery(id).getColumnCount() + " columns (cell indexing is zero-based)");
    	}
    }
    
    protected int parseInt(int row, int col, String value) throws SCException
    {
    	try
    	{
    		return Integer.parseInt(value);
    	}
    	catch (NumberFormatException e)
    	{
    		throw new SCException(SCProtocol.TYPE_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has non-integer Value:[" + value + "]");
    	}
    }

    protected float parseFloat(int row, int col, String value) throws SCException
    {
    	try
    	{
    		return Float.parseFloat(value);
    	}
    	catch (NumberFormatException e)
    	{
    		throw new SCException(SCProtocol.TYPE_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has non-float Value:[" + value + "]");
    	}
    }

    public String getQueryCellAsString(String methodDesc, int id, int row, int col) throws SCException
    {
    	String value = getQueryCell(id, row, col, false);
    	logger.log(methodDesc(methodDesc, ".getQueryCellAsString(" + id + ", Row:" + row + ", Col:" + col + ")"), "CellContents:[" + value + "]");
    	return value;
    }

    public int getQueryCellAsInt(String methodDesc, int id, int row, int col) throws SCException
    {
    	int value = parseInt(row, col, getQueryCell(id, row, col, false));
    	logger.log(methodDesc(methodDesc, ".getQueryCellAsInt(" + id + ", Row:" + row + ", Col:" + col + ")"), "CellContents:[" + value + "]");
    	return value;
    }
    
    public float getQueryCellAsFloat(String methodDesc, int id, int row, int col) throws SCException
    {
    	float value = parseFloat(row, col, getQueryCell(id, row, col, false));
    	logger.log(methodDesc(methodDesc, ".getQueryCellAsFloat(" + id + ", Row:" + row + ", Col:" + col + ")"), "CellContents:[" + value + "]");
    	return value;
    }

    public String getQueryCellAsStringWithDefault(String methodDesc, int id, int row, int col, int tolerateIndexOutOfBounds, String defaultValue) throws SCException
    {
    	String value = null;
    
    	try
    	{
    		value = getQueryCell(id, row, col, true);
    		
    		if (value == null)
    			value = defaultValue;
    	}
    	catch (SCException e)
    	{
    		if (e.getType() == SCProtocol.BOUNDS_ERR && tolerateIndexOutOfBounds != 0)
    			value = defaultValue;
    		else
    			throw e;
    	}
    	
    	logger.log(methodDesc(methodDesc, ".getQueryCellAsStringWithDefault(" + id + ", Row:" + row + ", Col:" + col + ")"), "CellContents:[" + value + "]");

    	return value;
    }

    public int getQueryCellAsIntWithDefault(String methodDesc, int id, int row, int col, int defaultValue) throws SCException
    {
    	String value = getQueryCell(id, row, col, true);
    	int intValue = value == null ? defaultValue : parseInt(row, col, value);
   		logger.log(methodDesc(methodDesc, ".getQueryCellAsIntWithDefault(" + id + ", Row:" + row + ", Col:" + col + ")"), "CellContents:[" + intValue + "]");
   		return intValue;
    }
    
    public float getQueryCellAsFloatWithDefault(String methodDesc, int id, int row, int col, float defaultValue) throws SCException
    {
    	String value = getQueryCell(id, row, col, true);
   		float floatValue = value == null ? defaultValue : parseFloat(row, col, value);
   		logger.log(methodDesc(methodDesc, ".getQueryCellAsFloatWithDefault(" + id + ", Row:" + row + ", Col:" + col + ")"), "CellContents:[" + value + "]");
   		return floatValue;
    }
    
    public int getQuerySerialisedResultSetSize(String methodDesc, int id) throws SCException
    {
    	int size = getQuery(id).getSerialisedResultSetSize();
    	logger.log(methodDesc(methodDesc, ".getQuerySerialisedResultSetSize(" + id + ")"), "ResultSetSize:[" + size + "]");
    	return size;
    }

    public String getQuerySerialisedResultSet(String methodDesc, int id) throws SCException
    {
    	String serialisedResultSet = getQuery(id).getSerialisedResultSet();
    	logger.log(methodDesc(methodDesc, ".getQuerySerialisedResultSet(" + id + ")"), "Succeeded");
    	return serialisedResultSet;
    }

    public int getQueryJSONResultSetSize(String methodDesc, int id) throws SCException
    {
    	int size = getQuery(id).getJSONResultSetSize();
    	logger.log(methodDesc(methodDesc, ".getQueryJSONResultSetSize(" + id + ")"), "ResultSetSize:[" + size + "]");
    	return size;
    }

    public String getQueryJSONResultSet(String methodDesc, int id) throws SCException
    {
    	String jsonResultSet = getQuery(id).getJSONResultSet();
    	logger.log(methodDesc(methodDesc, ".getQueryJSONResultSet(" + id + ")"), "Succeeded");
    	return jsonResultSet;
    }
    
    public int getQueryJSONGridResultSetSize(String methodDesc, int id, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
    {
    	int size = getQuery(id).getJSONGridResultSetSize(includeTitles, includeTypes, includeData);
    	logger.log(methodDesc(methodDesc, ".getQueryJSONGridResultSetSize(" + id + ")"), "ResultSetSize:[" + size + "]");
    	return size;
    }

    public String getQueryJSONGridResultSet(String methodDesc, int id, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
    {
    	String jsonResultSet = getQuery(id).getJSONGridResultSet(includeTitles, includeTypes, includeData);
    	logger.log(methodDesc(methodDesc, ".getQueryJSONGridResultSet(" + id + ")"), "Succeeded");
    	return jsonResultSet;
    }
    
    public int getQueryFormattedResultSetSize(String methodDesc, int id, String format) throws SCException
    {
    	int size = getQuery(id).getFormattedResultSetSize(format);
    	logger.log(methodDesc(methodDesc, ".getQueryFormattedResultSetSize(" + id + ", '" + format + "')"), "ResultSetSize:[" + size + "]");
    	return size;
    }

    public String getQueryFormattedResultSet(String methodDesc, int id, String format) throws SCException
    {
    	String formattedResultSet = getQuery(id).getFormattedResultSet(format);
    	logger.log(methodDesc(methodDesc, ".getQueryFormattedResultSet(" + id + ", '" + format + "')"), "Succeeded");
    	return formattedResultSet;
    }
    
	
    ////	General database updating	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    
    public void stppdbUpdate(String methodDesc, String sql) throws SCException
	{
		methodDesc = methodDesc(methodDesc, ".stppdbUpdate");
		
		commitSqlUpdate(sql);
		
		logger.verbose(methodDesc, "Performed Database Update:[" + sql + "]");
	}
    
	private synchronized void commitSqlUpdate(String sql) throws SCException
	{
		if (connection != null)
		{
			Statement statement = null;
			try
			{
				statement = connection.createStatement();
				statement.executeUpdate(sql);
				statement.close();
				
				connection.commit();
			}
			catch (Throwable t)
			{
				try{if (statement != null) statement.close();}catch(Throwable ignore){}
				
				if (statement == null)
					throw new SCException(SCProtocol.INTERNAL_ERR, "Database update failed - Failed to access database.", t);
				else
					 throw new SCException(SCProtocol.USEAGE_ERR, "Database update failed - SQL:[" + sql + "]", t); 
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, READONLY_MSG);
	}

	////	Perfmon		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    
    /*
     * When the ScapaAPI call PerfmonQueryCreate is executed by a user in the Scapa engine,
     * it 'registers' itself with it's TestController's STPPD (this) by sending a couple of 
     * registration reports through the engine's custom message channel.
     * 
     * For each test-user that does this, we create an associated PerfmonAgent here in the STPPDB.
     * The PerfmonAgent mediates between its individual test-user (perfmon agent) and the more general 
     * database schema.
     * 
     * The test-user cannot know about the database schema (the ids in the Metrics table etc) because  
     * there is no channel by which we can feed this dynamic data to it at runtime. So, instead the
     * test-user defines its own, isolated encoding (compression) of the data, i.e. it assigns its own unique ids
     * to the perfmon hosts, counters and instances it encounters at runtime. And it reports them (along with
     * their ids) whenever it encounters new ones.
     * 
     * The function of each PerfmonAgent object is to cache all these reported ids (of hosts, counters,
     * and instances) from the test-user and to efficiently convert them to corresponding host and metric ids in the
     * database. This includes the creation of new Hosts and Metrics in the database. This allows the actual sampling
     * of perfmon data to use cached database ids when constructing the Samples batch updates, as much as possible.
     * 
     */
    class PerfmonAgent extends SystemAgent
    {
    	int dataCollectorTypeId;
    	
    	Hashtable<Integer, Integer> hosts = new Hashtable<Integer, Integer>();				// Maps an agent's host-id to the corresponding host-id in the database
    	Hashtable<Integer, Counter> uniqueCounters = new Hashtable<Integer, Counter>();		// Maps an agent's counter-id to a Counter object, caching the counter's unique, non-instance-specific, name and type.
    	Hashtable<Integer, String> instances = new Hashtable<Integer, String>();			// Maps an agents's instance-id to its name. The name includes the parent-instance, if any, but not the instance-index.
    	Hashtable<String, Integer> databaseMetrics = new Hashtable<String, Integer>();		// Maps an non-host-specific, instance-specific counter path to the corresponding metric-id in the database.
    	Hashtable<Integer, Integer> databaseSamples = new Hashtable<Integer, Integer>();	// Maps an agents sample indices to their corresponding sample-ids in the database. 
    	Hashtable<String, Pair> hostsAndMetrics = new Hashtable<String, Pair>();			// Maps an agents complete counter-id string to a Pair of Integers containing the corresponding host-id and metric-id in the database.
    	
    	Hashtable<String, Pair> samplesAndMetrics = new Hashtable<String, Pair>();			// Maps an agents complete counter-id string to a Pair of Integers containing the corresponding sample-id and metric-id in the database.
    	
    	public PerfmonAgent(String code, String name) throws SCException
    	{
    		super(code, name);
    		
    		dataCollectorTypeId = getDataCollectorTypeId(getClass().getSimpleName(), code, name);
    	}
    	
    	public void registerHost(String host, int id) throws SCException
    	{
    		
    		if (host != null)
    		{
    			if (!host.equals(""))
    			{
    	    		String methodDesc = getClass().getSimpleName() + ".registerHost(" + host + ", " + id + ")";
    	    		
    	    		Integer hostIdAgent = new Integer(id);
    	    		Integer hostIdDatabase = hosts.get(hostIdAgent);
    	    		
    	    		if (hostIdDatabase == null)
    	    		{
    	    			hostIdDatabase = new Integer(getHostId(methodDesc, host));
    	    			hosts.put(hostIdAgent, hostIdDatabase);
    	    		}
    	    		else
    	    		{
    	    			// Just check it
    	    			String registeredHost = "";
    	    			
    	    			StppdbQuery q = stppdbQuery(methodDesc, "SELECT Name FROM HostsLookup WHERE HostId=" + hostIdDatabase.intValue());
    	    			if (q.getRowCount() > 0)
    	    				registeredHost = q.getCell(0, 0);
    	    			q.close();
    	    			
    	    			if (!registeredHost.equals(host))
    	    				throw new SCException(SCProtocol.USERDEF_ERR, "Host id " + id + " is already used by registered host '" + registeredHost + "'");
    	    		}
    			}
    			else
    				throw new SCException(SCProtocol.USERDEF_ERR, "Host name is empty string");
    		}
			else
				throw new SCException(SCProtocol.USERDEF_ERR, "Host name is null");
    	}
    	
    	public void registerCounter(String counter, long type, int id) throws SCException
    	{
    		if (counter != null)
    		{
    			if (!counter.equals(""))
    			{
    				//if (type != 0)
    				{
        	    		Integer counterIdAgent = new Integer(id);
        	    		Counter counterIdDatabase = uniqueCounters.get(counterIdAgent);

        	    		if (counterIdDatabase == null)
        	    			uniqueCounters.put(counterIdAgent, (counterIdDatabase = new Counter(counter, type)));
        	    		else if (!counterIdDatabase.name.equals(counter))
        	    			throw new SCException(SCProtocol.USERDEF_ERR, "Counter id " + id + " is already used by registered counter '" + counterIdDatabase.name + "'");
        	    		else if (counterIdDatabase.type != type)
        	    			throw new SCException(SCProtocol.USERDEF_ERR, "Type conflict - Counter '" + counter + "' (id " + id + ") is already registered as type " + counterIdDatabase.type);
    				}
    				//else
    				//	throw new SCException(SCProtocol.USERDEF_ERR, "Invalid counter type - " + type);
    			}
    			else
    				throw new SCException(SCProtocol.USERDEF_ERR, "Counter name is empty string");
    		}
			else
				throw new SCException(SCProtocol.USERDEF_ERR, "Counter name is null");
    	}
    	
    	public void registerInstance(String instance, int id) throws SCException
    	{
    		if (instance != null)
    		{
    			if (!instance.equals(""))
    			{
    	    		Integer instanceIdAgent = new Integer(id);
    	    		String  instanceDatabase = instances.get(instanceIdAgent);

    	    		if (instanceDatabase == null)
    	    			instances.put(instanceIdAgent, instance);
    	    		else if (!instanceDatabase.equals(instance))
    	    			throw new SCException(SCProtocol.USERDEF_ERR, "Instance id " + id + " is already used by registered instance '" + instanceDatabase + "'");
    			}
    			else
    				throw new SCException(SCProtocol.USERDEF_ERR, "Instance name is empty string");
    		}
			else
				throw new SCException(SCProtocol.USERDEF_ERR, "Instance name is null");
    	}
    	
    	class Counter
        {
        	public String name;
        	public long type;
        	
        	public Counter(String name, long type)
        	{
        		this.name = name;
        		this.type = type;
        	}
        }
        
        /*
         * The input is an encoded counter-id string for a particular, sampled perfmon counter, received from the test-user in the engine.
         * It takes the general form '<HOST_ID>\<COUNTER_ID>(<INSTANCE_ID>#<INSTANCE_INDEX>)', e.g. '0\5(2#3)'
         * The HOST_ID may be omitted, in which case 0 is inferred, i.e. '5(2#3)' is equivalent to '0\5(2#3)'
         * The INSTANCE_INDEX may be omitted , in which case 0 is inferred, i.e. '5(2)' is equivalent to '5(2#0)' (as with the underlying perfmon instance-indices).
         * The entire instance may be omitted, meaning the counter does not support multiple instances, i.e. '5' is a valid counter id, one whose underlying perfmon object does not support multiple instances, e.g. Memory.   
         *  
         * The returned Pair is a pair of Integers.
         * The first is the HostId (in the database).
         * The second is the MetricId (in the database).
         */
        public int getMetricDatabaseId(String id, int sectionId) throws SCException
        {
        	String methodDesc = getClass().getSimpleName() + ".getMetricDatabaseId(" + id + ", Section:" + sectionId + ")";
        	String fullId = id;
        	
        	Integer metricIdDatabase = null;
        	
        	//Pair hostAndMetric = hostsAndMetrics.get(fullId);
        	//Pair sampleAndMetric = samplesAndMetrics.get(fullId);
        	
        	//if (hostAndMetric == null)
        	//if (sampleAndMetric == null)
        	{
	        	int hostIdAgent = 0;
	        	int counterIdAgent = 0;
	        	String instance = "";
	        	String resolvedInstance = "";
	        	
	        	int index = -1;
	        	
	        	if (id.endsWith(")"))
	        	{
	        		if ((index = id.indexOf("(")) >= 0)
	        		{
	        			instance = id.substring(index + 1, id.length() - 1);
	        			
	        			try
	        			{
		        			if (instance.indexOf("#") > 0)
		        			{
		        				String [] instanceParts = instance.split("#");
		        				
		        				if (instanceParts.length == 2)
		        				{
		        					resolvedInstance = instances.get(new Integer(instanceParts[0]));
	        						
	        						if (resolvedInstance != null)
	        						{
		        						int instanceIndex = Integer.parseInt(instanceParts[1]);
		        						
		        						if (instanceIndex > 0)
		        							resolvedInstance += "#" + instanceIndex;
	        						}
		        				}
		        			}
		        			else
		        				resolvedInstance = instances.get(new Integer(instance));
	        			}
						catch (NumberFormatException e)
						{
							throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's InstanceId:[" + instance + "] cound not be parsed as a valid instance identifier", e);
						}
	        			
						if (resolvedInstance == null)
							throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's InstanceId:[" + instance + "] does not match any registered InstanceId");
						
						resolvedInstance = "(" + resolvedInstance + ")";
	
	        			id = id.substring(0, index);
	        		}
	        	}
	        		
	        	index = id.indexOf("\\");
	        	
	        	try
	        	{
		        	if (index > 0)
		        	{
		        		hostIdAgent = Integer.parseInt(id.substring(0, index));
		        		counterIdAgent = Integer.parseInt(id.substring(index + 1));
		        	}
		        	else
		        	{
		        		hostIdAgent = new Integer(0);
		        		counterIdAgent = Integer.parseInt(id);
		        	}
		        	
		        	Integer hostIdDatabase = hosts.get(new Integer(hostIdAgent));
		        	
		        	if (hostIdDatabase != null)
		        	{
		        		Integer counterIdAgentKey = new Integer(counterIdAgent);
		        		
		        		Counter uniqueCounter = uniqueCounters.get(counterIdAgentKey);
		        		
		        		if (uniqueCounter != null)
		        		{
		        			String counter = uniqueCounter.name;
		        			
		        	    	if (resolvedInstance != null && !resolvedInstance.equals("") && (index = uniqueCounter.name.lastIndexOf("\\")) > 0)
	        		    		counter = uniqueCounter.name.substring(0, index) + resolvedInstance + uniqueCounter.name.substring(index);
		        	    	
		        	    	String key = "Section" + sectionId + ":" + counter;
		        	    	
		        	    	metricIdDatabase = databaseMetrics.get(key);
			        		
			        		if (metricIdDatabase == null)
			        		{
			        			metricIdDatabase = new Integer(getSampledMetricId(methodDesc, hostIdDatabase.intValue(), counter, uniqueCounter.type, dataCollectorTypeId, sectionId));
			        	    	databaseMetrics.put(key, metricIdDatabase);
			        	    	
			        	    	//System.out.println("Added new Metric:[" + counter + "] - ID:[" + metricIdDatabase.intValue() + "] to Metrics table.");
			        		}
		        		}
			        	else
			        		throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's CounterId:[" + counterIdAgent + "] does not match any registered database CounterId");
		        	}
		        	else
		        		throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's HostId:[" + hostIdAgent + "] does not match any registered database HostId");
	        	}
	        	catch (NumberFormatException e)
	        	{
	        		throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - invalid format - must be either a single integer or two integers separated by a backslash", e);
	        	}
        	}
        	
        	return metricIdDatabase.intValue();
        	
        }
        
        /*
         * The input is an encoded counter-id string for a particular, sampled perfmon counter, received from the test-user in the engine.
         * It takes the general form '<HOST_ID>\<COUNTER_ID>(<INSTANCE_ID>#<INSTANCE_INDEX>)', e.g. '0\5(2#3)'
         * The HOST_ID may be omitted, in which case 0 is inferred, i.e. '5(2#3)' is equivalent to '0\5(2#3)'
         * The INSTANCE_INDEX may be omitted , in which case 0 is inferred, i.e. '5(2)' is equivalent to '5(2#0)' (as with the underlying perfmon instance-indices).
         * The entire instance may be omitted, meaning the counter does not support multiple instances, i.e. '5' is a valid counter id, one whose underlying perfmon object does not support multiple instances, e.g. Memory.   
         *  
         * The returned Pair is a pair of Integers.
         * The first is the HostId (in the database).
         * The second is the MetricId (in the database).
         */
        public Pair getHostAndMetricDatabaseIds(String id) throws SCException
        {
        	String methodDesc = getClass().getSimpleName() + ".getHostAndMetricDatabaseIds(" + id + ")";
        	String fullId = id;
        	
        	Pair hostAndMetric = hostsAndMetrics.get(fullId);
        	
        	if (hostAndMetric == null)
        	{
	        	int hostIdAgent = 0;
	        	int counterIdAgent = 0;
	        	String instance = "";
	        	String resolvedInstance = "";
	        	
	        	int index = -1;
	        	
	        	if (id.endsWith(")"))
	        	{
	        		if ((index = id.indexOf("(")) >= 0)
	        		{
	        			instance = id.substring(index + 1, id.length() - 1);
	        			
	        			try
	        			{
		        			if (instance.indexOf("#") > 0)
		        			{
		        				String [] instanceParts = instance.split("#");
		        				
		        				if (instanceParts.length == 2)
		        				{
		        					resolvedInstance = instances.get(new Integer(instanceParts[0]));
	        						
	        						if (resolvedInstance != null)
	        						{
		        						int instanceIndex = Integer.parseInt(instanceParts[1]);
		        						
		        						if (instanceIndex > 0)
		        							resolvedInstance += "#" + instanceIndex;
	        						}
		        				}
		        			}
		        			else
		        				resolvedInstance = instances.get(new Integer(instance));
	        			}
						catch (NumberFormatException e)
						{
							throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's InstanceId:[" + instance + "] cound not be parsed as a valid instance identifier", e);
						}
	        			
						if (resolvedInstance == null)
							throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's InstanceId:[" + instance + "] does not match any registered InstanceId");
						
						resolvedInstance = "(" + resolvedInstance + ")";
	
	        			id = id.substring(0, index);
	        		}
	        	}
	        		
	        	index = id.indexOf("\\");
	        	
	        	try
	        	{
		        	if (index > 0)
		        	{
		        		hostIdAgent = Integer.parseInt(id.substring(0, index));
		        		counterIdAgent = Integer.parseInt(id.substring(index + 1));
		        	}
		        	else
		        	{
		        		hostIdAgent = new Integer(0);
		        		counterIdAgent = Integer.parseInt(id);
		        	}
		        	
		        	Integer hostIdDatabase = hosts.get(new Integer(hostIdAgent));
		        	
		        	if (hostIdDatabase != null)
		        	{
		        		Integer counterIdAgentKey = new Integer(counterIdAgent);
		        		
		        		Counter uniqueCounter = uniqueCounters.get(counterIdAgentKey);
		        		
		        		if (uniqueCounter != null)
		        		{
		        			String counter = uniqueCounter.name;
		        			
		        	    	if (resolvedInstance != null && !resolvedInstance.equals("") && (index = uniqueCounter.name.lastIndexOf("\\")) > 0)
	        		    		counter = uniqueCounter.name.substring(0, index) + resolvedInstance + uniqueCounter.name.substring(index);
		        	    	
		        	    	Integer metricIdDatabase = databaseMetrics.get(counter);
			        		
			        		if (metricIdDatabase == null)
			        		{
			        			metricIdDatabase = new Integer(getMetricId(methodDesc, counter, uniqueCounter.type, dataCollectorTypeId));
			        			
			        	    	//System.out.println("Added new Metric:[" + counter + "] - ID:[" + metricIdDatabase.intValue() + "] to Metrics table.");
			        			
			        	    	databaseMetrics.put(counter, metricIdDatabase);
			        		}
			        		
			        		hostAndMetric = new Pair(hostIdDatabase, metricIdDatabase);
			        		
			        		hostsAndMetrics.put(fullId, hostAndMetric);
		        		}
			        	else
			        		throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's CounterId:[" + counterIdAgent + "] does not match any registered database CounterId");
		        	}
		        	else
		        		throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - Agent's HostId:[" + hostIdAgent + "] does not match any registered database HostId");
	        	}
	        	catch (NumberFormatException e)
	        	{
	        		throw new SCException(SCProtocol.USERDEF_ERR, methodDesc + " - invalid format - must be either a single integer or two integers separated by a backslash", e);
	        	}
        	}
        	
        	return hostAndMetric;
        }

        public int getSampleDatabaseId(int sectionId, int agentId, int iteration, int startTime, int finishTime, int sampleIndex) throws SCException
        {
        	String methodDesc = getClass().getSimpleName() + ".getSampleDatabaseId()";
        	
			Integer sampleIndexKey = new Integer(sampleIndex);
			Integer sampleIdDatabase = databaseSamples.get(sampleIndexKey);
			
			if (sampleIdDatabase == null)
			{
				sampleIdDatabase = new Integer(getSampleId(methodDesc, sectionId, agentId, iteration, startTime, finishTime));
				
				databaseSamples.put(sampleIndexKey, sampleIdDatabase);
			}
			
			return sampleIdDatabase.intValue();
        }
        
        public void structureReport(String methodDesc, String report, int duration) throws SCException
        {
    		String [] counters = ScapaJapi.string2StringArray(report, ";");
    		String tmp = null;
			int id = 0;
			long type = 0;
			int split = 0;
			
			for (int i=0; i<counters.length; i++)
			{
				tmp = counters[i];
				
				split = tmp.lastIndexOf(" ");
				
				if (split > 0)
				{
					try
					{
						id = Integer.parseInt(tmp.substring(split + 1));
						
						tmp = tmp.substring(0, split);
						
						if (duration == -1)
						{
							// Instance;
							registerInstance(HexData.hexStringToString(tmp), id);
						}
						else
						{
							split = tmp.lastIndexOf(" ");
							
							if (split > 0)
							{
								// Counter
								try
								{
									type = Long.parseLong(tmp.substring(split + 1));
									tmp = tmp.substring(0, split);
									
									registerCounter(HexData.hexStringToString(tmp), type, id);
								}
								catch (NumberFormatException e)
								{
									logger.error(methodDesc, "Invalid counter registration '" + counters[i] + "' - failed to parse counter type");
								}
								catch (SCException e)
								{
									if (e.getType() == SCProtocol.USERDEF_ERR)
										logger.error(methodDesc, "Invalid counter registration '" + counters[i] + "' - " + e.getMessage());
									else
										throw e;
								}
							}
							else if (duration == 0)
							{
								// Host;
								registerHost(HexData.hexStringToString(tmp), id);
							}
							else
								logger.error(methodDesc, "Report data fragment could not be parsed as a host or counter - Data:[" + counters[i] + "]");
						}
					}
					catch (NumberFormatException e)
					{
						logger.error(methodDesc, "Invalid " + (duration == -1 ? "instance":"counter (or host)") + " registration '" + counters[i] + "' - failed to parse counter (or host) id");
					}
					catch (SCException e)
					{
						if (e.getType() == SCProtocol.USERDEF_ERR)
							logger.error(methodDesc, "Invalid " + (duration == -1 ? "instance":"counter (or host)") + " registration '" + counters[i] + "' - " + e.getMessage());
						else
							throw e;
					}
				}
			}
        }
        
        public void valuesReport(String methodDesc, String report, int sectionId, int agentId, int iteration, int timeStamp, int duration, int sampleIndex, String scriptName) throws SCException
        {
    		synchronized(pending[SAMPLED_VALUES])
    		{
				String counter = null;
				int split = 0;
				String path = null;

				int sampleId = getSampleDatabaseId(sectionId, agentId, iteration, timeStamp - duration, timeStamp, sampleIndex);
				int hostId = 0;
				int metricId = 0;
				
				String [] counters = ScapaJapi.string2StringArray(report, ";");

				double value = 0;

				for (int i=0; i<counters.length; i++)
				{
					counter = counters[i];
					
					split = counter.lastIndexOf(" ");
					
					if (split > 0)
					{
						path = counter.substring(0, split);
						
						try
						{
							value = Double.parseDouble(counter.substring(split + 1));
							
							if (simpleSamplesMode)
							{
								Pair p = getHostAndMetricDatabaseIds(path);

								hostId = ((Integer)p.first).intValue();
								metricId = ((Integer)p.last).intValue();
							}
							else
								metricId = getMetricDatabaseId(path, sectionId);
							
							pending[SAMPLED_VALUES].count++;
							pending[SAMPLED_VALUES].statement.setNull(1, Types.INTEGER);
							pending[SAMPLED_VALUES].statement.setInt(2, sampleId);
							if (simpleSamplesMode)
							{
								pending[SAMPLED_VALUES].statement.setInt(3, hostId);
								pending[SAMPLED_VALUES].statement.setInt(4, metricId);
								pending[SAMPLED_VALUES].statement.setDouble(5, value);
							}
							else
							{
								pending[SAMPLED_VALUES].statement.setInt(3, metricId);
								pending[SAMPLED_VALUES].statement.setDouble(4, value);
							}
			
							pending[SAMPLED_VALUES].statement.addBatch();
							
							pending[SAMPLED_VALUES].timestamp(metricId, timeStamp);
						}
						catch (NumberFormatException e)
						{
							logger.error(methodDesc, "Invalid sample '" + counter + "' - failed to parse counter value");
						}
						catch (SCException e)
						{
							if (e.getType() == SCProtocol.USERDEF_ERR)
								logger.error(methodDesc, "Invalid sample '" + counter + "' - " + e.getMessage());
							else
								throw e;
						}
						catch (SQLException e)
						{
							throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + "Failed to create database batch-update statement for sample values.", e);
						}
					}
				}
    		}
        }

    }// End of PerfmonAgent class
    

    public void samples(String dcType, String report, int sectionId, int componentId, int agentId, int iteration, int sampleIndex, int duration, int timeStamp) throws SCException
	{
    	String methodDesc = methodDesc(getClass().getSimpleName(), ".samples()");
    	
    	String key = "" + componentId + "_" + agentId; // The combination of componentId and agentId will be unique for each winperf agent that registers. 
    	
    	SystemAgent pa = perfmonAgentCaches.get(key);
    	
    	if (pa == null)
    	{
    		if (dcType.equalsIgnoreCase("WINPERF"))
    			pa = new PerfmonAgent(dcType, "Microsoft Perfmon");
    		else
    			pa = new StdoutAgent(dcType, "Custom");
    		
    		perfmonAgentCaches.put(key, pa);
    	}
    	
    	try
    	{
	    	if (duration <= 0)
	    	{
	    		if (duration == -99)
	    			perfmonAgentCaches.remove(key);
	    		else
	    			pa.structureReport(methodDesc, report, duration);
	    	}
	    	else
	    		pa.valuesReport(methodDesc, report, sectionId, agentId, iteration, timeStamp, duration, sampleIndex, null);
    	}
		catch (SCException e)
		{
			throw e;
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".samples() failed.", e);
		}
	}
    
    public void agentHost(String host, int componentId, int agentId) throws SCException
	{
    	String methodDesc = methodDesc(getClass().getSimpleName(), ".agentHost()");
    	stppdbUpdate(methodDesc, "INSERT INTO AgentHosts (AgentId, ComponentId, HostId) VALUES (" + agentId + ", " + componentId + ", " + getHostId(methodDesc, host) + ")");
    }
	
	////	Batch updates	///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
    public void timing(int timerId, int agentId, int iteration, int startTime, int finishTime, int waitTime, int failCount, int startConcurrency, int finishConcurrency) throws SCException
	{
		synchronized(pending[TIMINGS])
		{
			try
			{
				pending[TIMINGS].count++;
				
				pending[TIMINGS].statement.clearParameters();
				
				pending[TIMINGS].statement.setNull(1, Types.INTEGER);
				pending[TIMINGS].statement.setInt(2, timerId);
				pending[TIMINGS].statement.setInt(3, agentId);
				pending[TIMINGS].statement.setInt(4, iteration);
				pending[TIMINGS].statement.setInt(5, startTime);
				pending[TIMINGS].statement.setInt(6, finishTime);
				pending[TIMINGS].statement.setInt(7, waitTime);
				pending[TIMINGS].statement.setInt(8, failCount);
				if (startConcurrency >= 0)
					pending[TIMINGS].statement.setInt(9, startConcurrency);
				else
					pending[TIMINGS].statement.setNull(9, java.sql.Types.INTEGER);
				if (finishConcurrency >= 0)
					pending[TIMINGS].statement.setInt(10, finishConcurrency);
				else
					pending[TIMINGS].statement.setNull(10, java.sql.Types.INTEGER);
				
				pending[TIMINGS].statement.addBatch();
				
				pending[TIMINGS].timestamp(timerId, finishTime);
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".timing() failed.", e);
			}
		}
	}

    public void log(int sectionId, int agentId, int iteration, int timestamp, int logLevelId, String message) throws SCException
	{
		synchronized(pending[LOGS])
		{
			try
			{
				pending[LOGS].count++;
				
				pending[LOGS].statement.clearParameters();
				
				pending[LOGS].statement.setNull(1, Types.INTEGER);
				pending[LOGS].statement.setInt(2, sectionId);
				pending[LOGS].statement.setInt(3, agentId);
				pending[LOGS].statement.setInt(4, iteration);
				pending[LOGS].statement.setInt(5, timestamp);
				pending[LOGS].statement.setInt(6, logLevelId);
				pending[LOGS].statement.setString(7, message);

				pending[LOGS].statement.addBatch();
				
				pending[LOGS].timestamp(sectionId, timestamp);
				
				
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".log() failed.", e);
			}
		}
	}
	
	public void timerProperty(int timerId, int agentId, int iteration, String name, String value) throws SCException
	{
		synchronized(pending[TIMER_PROPS])
		{
			try
			{
				pending[TIMER_PROPS].count++;
				
				pending[TIMER_PROPS].statement.clearParameters();
				
				pending[TIMER_PROPS].statement.setNull(1, Types.INTEGER);
				pending[TIMER_PROPS].statement.setInt(2, timerId);
				pending[TIMER_PROPS].statement.setInt(3, agentId);
				pending[TIMER_PROPS].statement.setInt(4, iteration);
				pending[TIMER_PROPS].statement.setString(5, name);
				pending[TIMER_PROPS].statement.setString(6, value);
				pending[TIMER_PROPS].statement.addBatch();
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".timerProperty() failed.", e);
			}
		}
	}

	public void stdTimerProperty(int timerId, int agentId, int iteration, int stdTimerPropertyId, String value) throws SCException
	{
		synchronized(pending[STD_TIMER_PROPS])
		{
			try
			{
				pending[STD_TIMER_PROPS].count++;
				
				pending[STD_TIMER_PROPS].statement.clearParameters();
				
				pending[STD_TIMER_PROPS].statement.setNull(1, Types.INTEGER);
				pending[STD_TIMER_PROPS].statement.setInt(2, timerId);
				pending[STD_TIMER_PROPS].statement.setInt(3, agentId);
				pending[STD_TIMER_PROPS].statement.setInt(4, iteration);
				pending[STD_TIMER_PROPS].statement.setInt(5, stdTimerPropertyId);
				pending[STD_TIMER_PROPS].statement.setString(6, value);
				pending[STD_TIMER_PROPS].statement.addBatch();
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".stdTimerProperty() failed.", e);
			}
		}
	}
	
	public void controlChange(int componentId, int controlId, int timestamp, int value) throws SCException
	{
		synchronized(pending[CONTROLS])
		{
			try
			{
				pending[CONTROLS].count++;
				
				pending[CONTROLS].statement.clearParameters();
				
				pending[CONTROLS].statement.setNull(1, Types.INTEGER);
				pending[CONTROLS].statement.setInt(2, componentId);
				pending[CONTROLS].statement.setInt(3, controlId);
				pending[CONTROLS].statement.setInt(4, timestamp);
				pending[CONTROLS].statement.setInt(5, value);
				pending[CONTROLS].statement.addBatch();
				
				pending[CONTROLS].timestamp(componentId, timestamp);
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".controlChange() failed.", e);
			}
		}
	}
	
	public int getControlChangeId(String methodDesc, int componentId, int controlId, int timestamp, int value) throws SCException
	{
		return getId(	methodDesc,
						"INSERT INTO ControlChanges (ControlChangeId, ComponentId, ControlId, Timestamp, Value) VALUES (NULL, " + componentId + ", " + controlId + ", " + timestamp + ", " + value + ")",
						"SELECT ControlChangeId FROM ControlChanges WHERE ComponentId=" + componentId + " AND ControlId=" + controlId + " AND Timestamp=" + timestamp + " AND Value=" + value,
						"ControlChangeId");
	}
	
	class BatchUpdater implements Runnable
	{
		boolean commitRequested;
		boolean running;
	
		public void run()
		{
			int updatePeriod = 5000;
			long time;
			int fails = 0;
			boolean receivedData;
			boolean receivedTimingsData;
			Hashtable<Integer, Integer> runTimestamps = new Hashtable<Integer, Integer>();
			
			running = true;
			
			try
			{
				while (fails < MAX_SQL_FAILS && (!finished || pending()))
				{
					//logger.debug(methodDesc, "CommitLoopIteration#" + ++i + " - fails:" + fails + ", finished:" + finished + ", pending:" + pending() + ", commitRequested:" + commitRequested);
					
					time = System.currentTimeMillis();

					runTimestamps.clear();
					receivedData = false;
					receivedTimingsData = false;
					
					for (int j=0; j<pending.length; j++)
					{
						try
						{
							if (pending[j].update())
							{
								receivedData = true;
								
								if (j == TIMINGS)
									receivedTimingsData = true;
							}
							
							fails = 0; //reset fail counter
							
							pending[j].getRunTimestamps(runTimestamps);
						}
						catch (SQLException e)
						{
							fails++;
							logger.warning(null, batchDescs[j] + " Batch-Update Failed (" + pending[j].sql + ")", e);
						}
					}
					
					if (receivedData)
					{
						synchronized(STPPDB.this)
						{
							connection.commit();
						}
						
						Enumeration<Integer> runIds = runTimestamps.keys();
						while (runIds.hasMoreElements())
						{
							Integer runId = runIds.nextElement();
							Integer timestamp = runTimestamps.get(runId);
							commitSqlUpdate("UPDATE Runs SET LastUpdateTime=StartTime+" + timestamp.intValue() + " WHERE RunId=" + runId.intValue() + " AND LastUpdateTime-StartTime<" + timestamp.intValue());
							
							if (receivedTimingsData)
								checkDanglingSegments(runId, timestamp);	// Trigger any DanglingSegments satisfied by latest Timings data time-stamp for their Run
						}
					}
					else
						checkDanglingSegments(0, 1);	// If there is no fresh-data, trigger any DanglingSegments that are ready to timeout
					
					pendingCommitted();
					
					time = System.currentTimeMillis() - time;
					
					while(time < updatePeriod && !finished && !commitRequested)
					{
						Thread.sleep(200);
						time += 200;
					}
				}
				
				if (!(fails < MAX_SQL_FAILS))
					logger.error(null, "Too many sql failures.");
			}
			catch (Exception e)
			{
				logger.error(null, "Unexpected exception", e);
			}
			
			pendingCommitted();	// belt'n'braces
			
			checkDanglingSegments(0, 0);	// Force trigger all DanglingSegments
			
			running = false;
		}
		
		synchronized void awaitPending(String methodDesc)
		{
			methodDesc += ".awaitPending";
			
			if (running && pending())
			{
				logger.debug(methodDesc, "Waiting for any outstanding updates to be written to the database...");
				
				commitRequested = true;
				try{wait();}catch (InterruptedException e){};
				
				logger.debug(methodDesc, "Wait completed - Database is up-to-date");
			}
		}
		
		synchronized void pendingCommitted()
		{
			String methodDesc = getClass().getSimpleName() + "::pendingCommitted()";
			
			if (commitRequested)
			{
				commitRequested = false;
				
				notifyAll();
				
				logger.debug(methodDesc, "Notified any waiting threads that database is up-to-date.");
			}
		}
	}
	
	class BatchUpdate
	{
		String sql;
		String table;
		PreparedStatement statement;
		int count;
		Hashtable<Integer, Integer> latestTimestamps = new Hashtable<Integer, Integer>();
		
		public BatchUpdate(String sql, String table) throws SQLException
		{
			this.sql = sql;
			this.table = table;
			statement = connection.prepareStatement(sql);
		}
		
		public void timestamp(int elementId, int timstamp)
		{
			Integer ts = latestTimestamps.get(new Integer(elementId));
			if (ts == null || timstamp > ts.intValue())
				latestTimestamps.put(new Integer(elementId), new Integer(timstamp));
		}
		
		public synchronized boolean update() throws SQLException
		{
			if (count > 0)
			{
				if (logger.getLogLevel() >= Logger.DEBUG)
					logger.debug(getClass().getSimpleName() + "::update", "Inserting " + count + " rows into table " + table + "...");
				
				statement.executeBatch();
				statement.clearBatch();
				
				count = 0;
				
				return true;
			}
			
			return false;
		}
		
		public void getRunTimestamps(Hashtable<Integer, Integer> runTimestamps)
		{
			// The BatchUpdate caches the latestTimestamps for each unique 'element'.
			// The 'element' may be a Timer (in the case of Timings), a Section (in the case of Logs) or a Component (in the case of ControlChanges).
			// At this point we need to step through this cache, matching the elements to their respective Runs, and cacheing only a single (the latest)
			// timestamp for each unique Run.
			
			if (latestTimestamps.size() > 0)
			{
				Hashtable<Integer, Integer> runIdsCache = null;
				
				if (table.equals("Timings"))
					runIdsCache = timers2Runs;
				else if (table.equals("Logs"))
					runIdsCache = sections2Runs;
				else if (table.equals("ControlChanges"))
					runIdsCache = components2Runs;
				
				if (runIdsCache != null)
				{
					StringBuffer elementIdsString = new StringBuffer();
					Enumeration<Integer> elementIds = latestTimestamps.keys();
					int i=0;
					Integer elementId, runId, latestElementTimestamp, latestRunTimestamp;
					
					// First, create a string listing all the elementIds whose RunId is not yet in our cache
					while (elementIds.hasMoreElements())
					{
						elementId = elementIds.nextElement();
						runId = runIdsCache.get(elementId);
						
						if (runId == null)
							elementIdsString.append((i++>0?",":"") + elementId.intValue());
					}
					
					// Second, for all the un-cached elementIds we found, get their RunIds from the database and add them to our cache
					if (elementIdsString.length() > 0)
					{
						String sql = null;
						
						// We need to do a little query to match the elements to their respective Runs (depending on the type of the elements)
						if (table.equals("Timings"))
							sql = "SELECT TimerId, RunId FROM Timers JOIN Sections USING (SectionId) JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE TimerId IN (" + elementIdsString.toString() + ")";
						else if (table.equals("Logs"))
							sql = "SELECT SectionId, RunId FROM Sections JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE SectionId IN (" + elementIdsString.toString() + ")";
						else if (table.equals("ControlChanges"))
							sql = "SELECT ComponentId, RunId FROM Components JOIN Runs USING (RunId) WHERE ComponentId IN (" + elementIdsString.toString() + ")";
						
						if (sql != null)
						{	
							Statement myStatement = null;
							ResultSet resultSet = null;
							
							try
							{
								myStatement = connection.createStatement();
								resultSet = myStatement.executeQuery(sql);
							
								while (resultSet.next())
								{
									elementId = new Integer(resultSet.getInt(1));
									runId = new Integer(resultSet.getInt(2));
									
									runIdsCache.put(elementId, runId);
								}
							}
							catch (SQLException e){}
							
							if (resultSet != null)
								try{resultSet.close();}catch(SQLException ignore){}
							if (myStatement != null)
								try{myStatement.close();}catch(SQLException ignore){}
						}
					}
					
					// Third, cycle through our elementIds again (all now with their RunIds cached), finding the latest time-stamp for each Run 
					elementIds = latestTimestamps.keys();
					while (elementIds.hasMoreElements())
					{
						elementId = elementIds.nextElement();
						runId = runIdsCache.get(elementId);

						if (runId != null)
						{
							latestElementTimestamp = latestTimestamps.get(elementId);
							
							if (latestElementTimestamp != null)
							{
								latestRunTimestamp = runTimestamps.get(runId);
								
								if (latestRunTimestamp == null || latestRunTimestamp.intValue() < latestElementTimestamp.intValue())
								{
									latestRunTimestamp = new Integer(latestElementTimestamp.intValue());
									
									runTimestamps.put(runId, latestRunTimestamp);
								}
							}
						}
					}
				}
				
				latestTimestamps.clear();
			}
		}
		
		public void close()
		{
			if (statement != null)
				try{statement.close();}catch(SQLException ignore){}
		}
	}
	
	private boolean pending() 
	{
		for (int i=0; i<pending.length; i++)
			if (pending[i].count > 0)
				return true;
		
		return false;
	}
	
	// Block until all cached test data (Timings, Logs, System, etc) is written to the database 
	public void contemporise(String methodDesc)
	{
		if (insertor != null)
			insertor.awaitPending(methodDesc);
	}
	
	
	/**
	 * A DanglingSegment is one which has been finished (it's FinishTime field has been set in the Segments table), but, because
	 * of our use of batch-updating, all the actual data that technically belongs in that Segment may not yet have been stored in the db.
	 * 
	 * The RunCount and FailCount will also have been set in the Segment (based on the TestController's monitored values).
	 * 
	 * Basically we need double check the monitored RunCount and FailCount against values calculated from the data in the database. This means
	 * we have to wait a little bit to allow all the pertinent data to have been stored. Generally we wait until we receive (and store) any data
	 * from the same run whose time-stamp is later than the Segment's FinishTime. Later data may not necessarily be immediately forthcoming of
	 * course (e.g. at the end of Initialisation or Finalisation) so there is also a timeout mechanism (prodCount) which makes sure the Segment's
	 * run-count validation gets performed after a couple of auto-refresh periods where no new data has been received.
	 * 
	 * A new DanglingSegment object is created (and stored in an ArrayList) whenever we receive any Segment-Finished timestamp.
	 * The BatchUpdater thread, after committing all batched data, checks/triggers all existing DanglingSegments and removes/destroys any
	 * that have performed their run-count validation. 
	 *  
	 * @author NeilS
	 *
	 */
	class DanglingSegment
	{
		int runId = 0;
		int runGuid = 0;
		int segmentId = 0;
		int timestamp = 0;
		int runCount = 0;
		int failCount = 0;
		String desc = getClass().getSimpleName() + "#" + hashCode();
		boolean isTestRunSegment = false;
		boolean isMainSegment = false;
		int segmentTypeId = 0;
		int sectionTypeId = 0;
		
		long birth = System.currentTimeMillis();
		int prodCount = 0;
		
		public DanglingSegment(int segmentId, int timestamp) throws SCException
		{
			this.segmentId = segmentId;
			this.timestamp = timestamp;
			
			String methodDesc = getClass().getSimpleName() + "(Segment:" + segmentId + ", Timestamp:" + timestamp + ")";
			
			StringBuffer sql = new StringBuffer();
			sql.append("\n");
			
			sql.append("SELECT\n");
			sql.append("\tRunId,\n");
			sql.append("\tRunGuid,\n");
			sql.append("\tRunCount,\n");
			sql.append("\tFailCount,\n");
			sql.append("\tSegments.Description,\n");
			sql.append("\tSegmentTypeId,\n");
			sql.append("\tSegmentTypesLookup.Description,\n");
			sql.append("\tSectionTypeId\n");
			sql.append("FROM\n");
			sql.append("\tSegments\n");
			sql.append("\tJOIN SegmentTypesLookup USING (SegmentTypeId)\n");
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("WHERE\n");
			sql.append("\tSegmentId=" + segmentId + "\n");
			
			//StppdbQuery q = stppdbQuery(methodDesc, "SELECT RunId, RunGuid, RunCount, FailCount, Segments.Description, SegmentTypeId, SegmentTypesLookup.Description, SectionTypeId FROM Segments JOIN SegmentTypesLookup USING (SegmentTypeId) WHERE SegmentId=" + segmentId);
			StppdbQuery q = stppdbQuery(methodDesc, sql.toString());
			
			if (q.getRowCount() > 0)
			{
				try
				{
					runId = Integer.parseInt(q.getCell(0, 0));
					runGuid = Integer.parseInt(q.getCell(0, 1));
					runCount = Integer.parseInt(q.getCell(0, 2));
					failCount = Integer.parseInt(q.getCell(0, 3));
					desc = q.getCell(0, 4);
					segmentTypeId = Integer.parseInt(q.getCell(0, 5));
					isMainSegment = mainSegmentTypeNames.contains(q.getCell(0,6));

					String tmp = q.getCell(0, 7);
					if (!(isTestRunSegment = tmp == null))
						sectionTypeId = Integer.parseInt(tmp);
				}
				catch (NumberFormatException ignore){}
			}
			q.close();
			
			if (runId == 0)
				throw new SCException(SCProtocol.INTERNAL_ERR, "Invalid SegmentId: " + segmentId);
		}

		public boolean validateRunCount(int run, int ts)
		{
			if (prodCount++ > 2 || (run == runId && (ts == 0 || ts > timestamp)))
			{
				String methodDesc = getClass().getSimpleName() + ".validateRunCount(RunId:" + runId + ", Segment:" + segmentId + " - '" + desc + "', FinishTime:" + timestamp + ")";
				
				int calcRunCount = runCount;
				int calcFailCount = failCount;
				
				StppdbQuery q = null;
				
				boolean doUpdate = false;
				boolean logWarning = false;
				
				try
				{
					//StppdbMetrics metrics = new StppdbMetrics();
					//metrics.clear();
					//metrics.include(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID, true);
					//metrics.include(StppdbMetrics.MET_ITRNS_FAIL_ID, StppdbMetrics.AGG_CNT_ID, true);
					
					//stppdbSegmentedTimingsReport(methodDesc, runGuid, metrics, sectionTypeId>0?"" + sectionTypeId:"", "", timersFilter, "" + segmentId, "", "", true, false);
					
					q = stppdbQuery(methodDesc, getSegmentsCalculatedRunCountSQL(false, "" + runGuid, "" + segmentId, isMainSegment ? "" + segmentTypeId : ""));
					
					if (q.getRowCount() > 0)
					{
						calcRunCount = Integer.parseInt(q.getCell(0, 5)); 
						calcFailCount = Integer.parseInt(q.getCell(0, 6));

						doUpdate = calcRunCount != runCount || calcFailCount != failCount;
						logWarning = Math.abs(calcRunCount - runCount) > 1 || Math.abs(calcFailCount - failCount) > 1; // Only bother logging a warning if the difference is greater than 1
					}
				}
				catch (Exception e)
				{
					logger.error(methodDesc, "Unexpected " + e.getClass().getSimpleName() + " calculating Segment's RunCount and FailCount", e);
				}
				
				if (q != null)
					q.close();
				
				if (doUpdate)
				{
					try
					{
						commitSqlUpdate("UPDATE Segments SET RunCount=" + calcRunCount + ", FailCount=" + calcFailCount + " WHERE SegmentId=" + segmentId);
						
						if (logWarning)
							logger.warning(methodDesc, "Calculated RunCount/FailCount values (" + calcRunCount + "/" + calcFailCount + ") differ from monitored values (" + runCount + "/" + failCount + ") - Updated Segment with calculated values. Check triggered by " + (ts==0 ? "force" : ((run==runId && ts > timestamp) ? "data" : "timeout")) + " after " + (System.currentTimeMillis() - birth) + " ms.");
					}
					catch (Exception e)
					{
						logger.error(methodDesc, "Unexpected " + e.getClass().getSimpleName() + " storing Segment's Calculated RunCount and FailCount", e);
					}
				}
				
				if (isTestRunSegment) // This DanglingSegment corresponds to the main TestRun segment, so we should no longer need any references to this RunId in our caches.
					clearRunCache(runId);
					
				return true;
			}
			else
				return false;
		}
	}
	
	void checkDanglingSegments(int runId, int timestamp)
	{
		int i=0;
		DanglingSegment seg;
		
		while (i < danglingSegments.size())
		{
			seg = danglingSegments.get(i);
			
			if (seg.validateRunCount(runId==0 ? seg.runId : runId, timestamp))
				danglingSegments.remove(i);
			else
				i++;
		}
	}
	
	/**
	 * Clears our cache that maps TimerIds, SectionIds and ComponentIds to RunIds
	 * @param runId
	 */
	void clearRunCache(int runId)
	{
		Hashtable<Integer, Integer> cache = null;

		for (int i=0; i<3; i++)	// The cache consists of 3 similar Hashtables. Each maps elementIds to RunIds as Integer keys to Integer values.
		{
			cache = i==0 ? timers2Runs : (i==1 ? sections2Runs : components2Runs);
			
			Enumeration<Integer> elementIds = cache.keys();
			Integer elementId, elementRunId;
			
			while (elementIds.hasMoreElements())
			{
				elementId = elementIds.nextElement();
				elementRunId = cache.get(elementId);
				
				if (elementRunId == null || elementRunId.intValue() == runId)
					cache.remove(elementId);
			}
		}
	}

	
	////	General Utility		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	protected String methodDesc(String callerDesc, String methodDesc)
	{
		return (callerDesc == null ? "" : callerDesc + "::") + getClass().getSimpleName() + ":[" + getDBPath() + "]" + (methodDesc == null ? "" : methodDesc);
	}
	
	protected int getId(String methodDesc, String createSQL, String getSQL, String getField) throws SCException
	{
		if (connection != null)
		{
			int result = -1;
			
			synchronized(this)
			{
				SCException exc = null;
				Statement statement = null;
				ResultSet resultSet = null;
				
				try
				{
					statement = connection.createStatement();
					resultSet = statement.executeQuery(getSQL);
				
					if (resultSet.next())
					{
						if (resultSet.getString(getField) != null)
							result = resultSet.getInt(getField);
					}
					else
					{
						if (createSQL != null && createSQL.length() > 0)
						{
							statement.executeUpdate(createSQL);
							connection.commit();
							resultSet = statement.executeQuery(getSQL);
							
							if (resultSet.next())
								result = resultSet.getInt(getField);
						}
					}
				}
				catch (SQLException e)
				{
					exc = new SCException(SCProtocol.INTERNAL_ERR, getClass().getSimpleName() + ".getId() failed.", e);
				}
				
				if (resultSet != null)
					try{resultSet.close();}catch(SQLException ignore){}
				if (statement != null)
					try{statement.close();}catch(SQLException ignore){}
				
				if (exc != null)
					throw exc;
			}
			
			return result;
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, READONLY_MSG);
	}
	
	
	private String getUniqueId(String methodDesc, String prefix, String table, String field) throws SCException
	{
		try{Thread.sleep(1);}catch(InterruptedException ignore){}
		String id = prefix + System.currentTimeMillis();
		
		while (Integer.parseInt(singleCellQuery(methodDesc, "SELECT COUNT(" + field + ") FROM " + table + " WHERE " + field + "='" + id + "'")) > 0)
		{
			try{Thread.sleep(1);}catch(InterruptedException ignore){}
			id = prefix + System.currentTimeMillis();
		}
		 
		return id;
	}
	
	
	private synchronized String getUniqueObjectName(String methodDesc, String base, String objectTypeName, String sql) throws SCException
	{
		String uniqueName = null;
		
		// Get all the existing names into an ArrayList
		StppdbQuery usedNamesQuery = stppdbQuery(methodDesc, sql);
		ArrayList<String> usedNames = new ArrayList<String>();
		int usedNamesCount = usedNamesQuery.getRowCount();
		for (int i=0; i<usedNamesCount; i++)
			usedNames.add(usedNamesQuery.getCell(i, 0));
		usedNamesQuery.close();

		// Then generate names until we find one not in the ArrayList.
		int nameIndex = 1;
		if (base == null)
		{
			nameIndex += usedNamesCount;
			base = objectTypeName;
			uniqueName = base + "#" + nameIndex;
		}
		else
			uniqueName = base;

		while (usedNames.contains(uniqueName))
			uniqueName = base + "#" + ++nameIndex;

		return uniqueName;
	}
	
	@SuppressWarnings("unused")
	private void backup() throws SQLException
	{
		Statement stmt = connection.createStatement();
		String backupDb = tmpDb.substring(0, tmpDb.length() -3)  + "_1.db";
		stmt.executeUpdate("backup to '" + backupDb + "'");
		stmt.close();
		Connection connection1;
		Statement statement1;
		connection1 = DriverManager.getConnection("jdbc:sqlite:" + backupDb);
		connection1.setAutoCommit(true);
		statement1 = connection1.createStatement();
		statement1.execute("PRAGMA wal_checkpoint(RESTART)");
		statement1.execute("PRAGMA journal_mode = DELETE");
		statement1.execute("vacuum");
		statement1.close();
		connection1.setReadOnly(true);
		connection1.close();
	}
}