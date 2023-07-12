package com.scapatech.controller;

import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.dataservice.stppdb.FileSTPPDB;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.stppdb.SnapshotSTPPDB;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.ScapaBoostException;
import com.scapatech.utils.Utilities;

public class SCResultsDatabases
{
	SCController controller;
	
	static Hashtable<String, ResultsDatabaseConnection> physicalConnections = new Hashtable<String, ResultsDatabaseConnection>();	// There is only ever one of these for each database file. Hashtable is keyed by file path.
	static Hashtable<Integer, ResultsDatabaseConnection> logicalConnections = new Hashtable<Integer, ResultsDatabaseConnection>();	// Each physical connection maps to many logical connections (one for each connection requested). Hashtable is keyed by generated id.

	public SCResultsDatabases(SCController controller)
	{
		this.controller = controller;
	}
	
	public boolean processRequest(String callingMethodDesc, SCConnection conn, short request) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(request < SCProtocol.SNP__CONNECT || request > SCProtocol.SNP__PERIODIC_SAMPLES_QUERY__CREATE)))
		{
			String methodDesc = callingMethodDesc + "::" + getClass().getSimpleName();
			
			switch (request)
			{
				case SCProtocol.SNP__CONNECT:
					SCController.returnInt(conn.out, connect(methodDesc, conn, SCController.receiveString(conn.in), conn.in.readInt() != 0));
					break;
					
				case SCProtocol.SNP__DISCONNECT:
					disconnect(methodDesc, conn, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__CREATE_RUN_ID:
					SCController.returnInt(conn.out, createRunId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveLong(conn.in), SCController.receiveLong(conn.in), conn.in.readInt()));
					break;

				case SCProtocol.SNP__GET_COMPONENT_ID:
					SCController.returnInt(conn.out, getComponentId(methodDesc, conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__GET_CONNECTOR_ID:
					SCController.returnInt(conn.out, getConnectorId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.SNP__GET_LOG_LEVEL_ID:
					SCController.returnInt(conn.out, getLogLevelId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.SNP__GET_SECTION_TYPE_ID:
					SCController.returnInt(conn.out, getSectionTypeId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.SNP__GET_SECTION_ID:
					SCController.returnInt(conn.out, getSectionId(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.SNP__GET_TIMER_ID:
					SCController.returnInt(conn.out, getTimerId(methodDesc, conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;
					
				case SCProtocol.SNP__GET_STD_TIMER_PROPERTY_ID:
					SCController.returnInt(conn.out, getStdTimerPropertyId(methodDesc, conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.SNP__GET_CONTROL_ID:
					SCController.returnInt(conn.out, getControlId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.SNP__GET_SEGMENT_TYPE_ID:					
					SCController.returnInt(conn.out, getSegmentTypeId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__IS_SEGMENT_STARTED:
					SCController.returnBool(conn.out, isSegmentStarted(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP__IS_SEGMENT_TYPE_STARTED:
					SCController.returnBool(conn.out, isSegmentTypeStarted(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__GET_SEGMENT_ID:	
					SCController.returnInt(conn.out, getSegmentId(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readLong(), conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP__TEST_STARTED:
					testStarted(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readLong(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__INITIALISATION_STARTED:
					initialisationStarted(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__INITIALISATION_FINISHED:
					initialisationFinished(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__TEST_STOPPED:
					testStopped(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__TEST_ABORTED:
					testAborted(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__FINALISATION_STARTED:
					finalisationStarted(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__FINALISATION_FINISHED:
					finalisationFinished(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__COMPONENT_INITIALISATION_STARTED:
					componentInitialisationStarted(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__COMPONENT_INITIALISATION_FINISHED:
					componentInitialisationFinished(conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__COMPONENT_FINALISATION_STARTED:
					componentFinalisationStarted(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__COMPONENT_FINALISATION_FINISHED:
					componentFinalisationFinished(conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__FINISH_SEGMENT:
					finishSegment(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__TIMING:
					timing(conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__LOG:
					log(conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__TIMER_PROPERTY:
					timerProperty(conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__STD_TIMER_PROPERTY:
					stdTimerProperty(conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__CONTROL_CHANGE:
					controlChange(conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__GET_RUNGUID:
					SCController.returnLong(conn.out, getRunGuid(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__GET_PARENT_RUNGUID:
					SCController.returnLong(conn.out, getParentRunGuid(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SAMPLES:
					samples(conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__HOST:
					agentHost(conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__GET_CONTROL_CHANGE_ID:
					SCController.returnInt(conn.out, getControlChangeId(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP__BATCH:
				{
					int snapshotConnectionId = conn.in.readInt();
					int dataType = conn.in.readInt();
					int dataLen = (int)conn.in.readLong();
					byte [] data = new byte[dataLen];
					conn.in.readFully(data);
					
					processBatchedData(methodDesc, snapshotConnectionId, dataType, data);
					
					SCController.writeSuccess(conn.out);
				}
				break;

				case SCProtocol.SNP__QUERY_CREATE:
					SCController.returnInt(conn.out, createQuery(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in))); 
					break;

				case SCProtocol.SNP__QUERY_DESTROY:
					destroyQuery(methodDesc, conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__QUERY_REFRESH:
					refreshQuery(methodDesc, conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__QUERY_GET_ROW_COUNT:
					SCController.returnInt(conn.out, getQueryRowCount(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_COLUMN_COUNT:
					SCController.returnInt(conn.out, getQueryColumnCount(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_COLUMN_NAME:
					SCController.returnString(conn.out, getQueryColumnName(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_CELL_AS_INT:
					SCController.returnInt(conn.out, getQueryCellAsInt(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_CELL_AS_STRING:
					SCController.returnString(conn.out, getQueryCellAsString(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_CELL_AS_FLOAT:
					SCController.returnFloat(conn.out, getQueryCellAsFloat(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_CELL_AS_INT_WITH_DEFAULT:
					SCController.returnInt(conn.out, getQueryCellAsIntWithDefault(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_CELL_AS_STRING_WITH_DEFAULT:
					SCController.returnString(conn.out, getQueryCellAsStringWithDefault(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.SNP__QUERY_GET_CELL_AS_FLOAT_WITH_DEFAULT:
					SCController.returnFloat(conn.out, getQueryCellAsFloatWithDefault(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveFloat(conn.in)));
					break;
					
				case SCProtocol.SNP__QUERY_GET_SERIALISED_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getQuerySerialisedResultSetSize(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_SERIALISED_RESULTSET:
					SCController.returnString(conn.out, getQuerySerialisedResultSet(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP__UPDATE:
					performUpdate(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__GET_TESTDEFINITION:
					SCController.returnString(conn.out, getTestDefinition(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_TESTDEFINITION:
					setTestDefinition(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP__GET_TESTDEFINITION_DIGEST:
					SCController.returnString(conn.out, getTestDefinitionDigest(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__GET_RUNCOUNT:
					SCController.returnInt(conn.out, getRunCount(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_JSON_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getQueryJSONResultSetSize(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__QUERY_GET_JSON_RESULTSET:
					SCController.returnString(conn.out, getQueryJSONResultSet(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP__QUERY_GET_JSON_GRID_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getQueryJSONGridResultSetSize(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt() != 0, conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;
					
				case SCProtocol.SNP__QUERY_GET_JSON_GRID_RESULTSET:
					SCController.returnString(conn.out, getQueryJSONGridResultSet(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt() != 0, conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;

				case SCProtocol.SNP__QUERY_GET_FORMATTED_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getQueryFormattedResultSetSize(methodDesc, conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.SNP__QUERY_GET_FORMATTED_RESULTSET:
					SCController.returnString(conn.out, getQueryFormattedResultSet(methodDesc, conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.SNP__QUERY_GET_UPDATE_COUNT:
					SCController.returnInt(conn.out, getQueryUpdateCount(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__GET_NAME:
					SCController.returnString(conn.out, getName(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_NAME:
					setName(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.SNP__GET_DESCRIPTION:
					SCController.returnString(conn.out, getDescription(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_DESCRIPTION:
					setDescription(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__GET_ENGINEHOST:
					SCController.returnString(conn.out, getEngineHost(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_ENGINEHOST:
					setEngineHost(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__GET_ENGINEPORT:
					SCController.returnInt(conn.out, getEnginePort(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_ENGINEPORT:
					setEnginePort(methodDesc, conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__GET_WAITTIME:
					SCController.returnInt(conn.out, getWaitTime(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_WAITTIME:
					setWaitTime(methodDesc, conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__GET_LOGLEVEL:
					SCController.returnInt(conn.out, getLogLevel(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SET_LOGLEVEL:
					setLogLevel(methodDesc, conn.in.readInt(), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP__GET_COMPONENTWAITTIME:
					SCController.returnInt(conn.out, getComponentWaitTime(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP__SEGMENTED_TIMINGS_QUERY__CREATE:
					SCController.returnInt(conn.out, segmentedTimingsQuery(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP__PERIODIC_TIMINGS_QUERY__CREATE:
					SCController.returnInt(conn.out, periodicTimingsQuery(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), SCController.receiveLong(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt()));
					break;
				
				case SCProtocol.SNP__SEGMENTED_SAMPLES_QUERY__CREATE:
					SCController.returnInt(conn.out, segmentedSamplesQuery(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt()));
					break;
				
				case SCProtocol.SNP__PERIODIC_SAMPLES_QUERY__CREATE:
					SCController.returnInt(conn.out, periodicSamplesQuery(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), SCController.receiveLong(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt()));
					break;

				default:
					handled = false;
			}
		}
		
		return handled;
	}
	
	public synchronized int connect(String callingMethodDesc, SCConnection controllerConnection, File resultsDatabaseFile, boolean readOnly) throws SCException
	{
		String methodDesc = callingMethodDesc + ".connect(" + resultsDatabaseFile.getPath() + ", " + (readOnly?"READ_ONLY":"WRITEABLE") + ")";
		
		int connectionId = 0;
		
		String uniqueName = resultsDatabaseFile.getPath();
		
		ResultsDatabaseConnection resultsDatabaseConnection = physicalConnections.get(uniqueName);
		if (resultsDatabaseConnection == null)
			physicalConnections.put(uniqueName, (resultsDatabaseConnection = new ResultsDatabaseConnection(methodDesc, controllerConnection, resultsDatabaseFile, readOnly)));
		
		connectionId = resultsDatabaseConnection.registerControllerConnection(methodDesc, controllerConnection, readOnly);
		
		logicalConnections.put(new Integer(connectionId), resultsDatabaseConnection);
		
		return connectionId;
	}
	
	public synchronized void disconnect(String callingMethodDesc, SCConnection connection, int resultsDatabaseConnectionId) throws SCException
	{
		String methodDesc = callingMethodDesc + ".disconnect(ID:" + resultsDatabaseConnectionId + ")";
		
		Integer connId = new Integer(resultsDatabaseConnectionId);
		
		ResultsDatabaseConnection resultsDatabaseConnection = logicalConnections.get(connId);
		
		if (resultsDatabaseConnection != null)
			resultsDatabaseConnection.deregisterControllerConnection(methodDesc, connId);
	}

	public synchronized boolean isConnected(String methodDesc, File resultsDatabaseFile)
	{
		boolean connected = false;
		
		ResultsDatabaseConnection resultsDatabaseConnection = physicalConnections.get(resultsDatabaseFile.getPath());
		
		connected = resultsDatabaseConnection != null && resultsDatabaseConnection.registeredControllerConnectionsByKey.size() > 0;
		
		return connected;
	}
	
	public boolean isExpired(String methodDesc, File resultsDatabaseFile)
	{
		boolean expired = false;

		ResultsDatabaseConnection resultsDatabaseConnection = physicalConnections.get(resultsDatabaseFile.getPath());
		
		expired = resultsDatabaseConnection != null ? resultsDatabaseConnection.expired : true;
		
		return expired;
	}

	public synchronized void disconnectAllIdleConnections(String methodDesc, File resultsDatabaseFile, SCConnection controllerConnection) throws SCException
	{
		ResultsDatabaseConnection resultsDatabaseConnection = physicalConnections.get(resultsDatabaseFile.getPath());
		
		if (resultsDatabaseConnection != null)
		{
			int connectionCount = resultsDatabaseConnection.registeredControllerConnectionsByKey.size();
			
			if (connectionCount == 0 || (controllerConnection != null && connectionCount == 1 && resultsDatabaseConnection.registeredControllerConnectionsByKey.elements().nextElement().controllerConnection == controllerConnection))
			{
				finaliseAndDestroyConnection(methodDesc, resultsDatabaseConnection);
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Active Results-Database Connection(s) Detected - " + connectionCount + " other Controller connection" + (connectionCount>1?"s":"") + " currently " + (connectionCount>1?"have":"has") + " an active connection to Results-Database:[" + resultsDatabaseConnection.fileStppdb.getDBPath() + "]");
		}
	}
	
	public synchronized void disconnectAllIdleConnections(String methodDesc, SCConnection controllerConnection) throws SCException
	{
		Enumeration<String> keys = physicalConnections.keys();
		while (keys.hasMoreElements())
			disconnectAllIdleConnections(methodDesc, new File(keys.nextElement()), controllerConnection);
	}

	private synchronized void finaliseAndDestroyConnection(String methodDesc, ResultsDatabaseConnection resultsDatabaseConnection)
	{
		try
		{
			resultsDatabaseConnection.finaliseDb(methodDesc);
		}
		catch (Exception ignore)
		{
			ignore.printStackTrace();
		}
		
		resultsDatabaseConnection.stopped = true;	// Stop the self-destructor thread
		
		physicalConnections.remove(resultsDatabaseConnection.databaseKey);
		
		Enumeration<Integer> ids = logicalConnections.keys();
		while (ids.hasMoreElements())
		{
			Integer id = ids.nextElement();
			
			if (logicalConnections.get(id) == resultsDatabaseConnection)
				logicalConnections.remove(id);
		}
	}
	
	public void deregisterControllerConnection(String callingMethodDesc, SCConnection connection)
	{
		Enumeration<ResultsDatabaseConnection> allIds = logicalConnections.elements();
		
		while (allIds.hasMoreElements())
			allIds.nextElement().deregisterControllerConnections(callingMethodDesc, connection);
	}
	
	public FileSTPPDB getResultsDatabase(int resultsDatabaseConnectionId) throws SCException
	{
		ResultsDatabaseConnection resultsDatabaseConnection = logicalConnections.get(new Integer(resultsDatabaseConnectionId));
		
		if (resultsDatabaseConnection == null)
			throw new SCException(SCProtocol.USEAGE_ERR, "No Results-Database connection found for id " + resultsDatabaseConnectionId);
		
		synchronized(resultsDatabaseConnection)
		{
			return resultsDatabaseConnection.fileStppdb;
		}
	}
	
	private static String getUniqueNameFromFile(File f, boolean readOnly)
	{
		return f.getPath() + (readOnly ? "_READONLY" : "");
	}
	
	class RegisteredControllerConnection
	{
		SCConnection controllerConnection;
		boolean readOnly;
		int id;
		String key;
		
		public RegisteredControllerConnection(SCConnection controllerConnection, boolean readOnly)
		{
			this.controllerConnection = controllerConnection;
			this.readOnly = readOnly;
			id = hashCode();
			key = makeKey(this.controllerConnection, readOnly);
		}
	}

	public static String makeKey(SCConnection connection, boolean readOnly)
	{
		return (readOnly?"R":"W") + connection.hashCode();
	}

	class ResultsDatabaseConnection implements Runnable
	{
		FileSTPPDB fileStppdb;
		boolean readOnly;
		String databaseKey;
		
		// Each ResultsDatabase-Connection may have multiple Controller-Connections registered with it.
		Hashtable<String, RegisteredControllerConnection> registeredControllerConnectionsByKey = new Hashtable<String, RegisteredControllerConnection>();
		Hashtable<Integer, RegisteredControllerConnection> registeredControllerConnectionsById = new Hashtable<Integer, RegisteredControllerConnection>();
		
		long lastUse = System.currentTimeMillis();
		long lastWrite = 0;
		
		Thread selfDestructor;
		boolean stopped;
		boolean expired;
		
		public ResultsDatabaseConnection(String methodDesc, SCConnection connection, File resultsDatabaseFile, boolean readOnly) throws SCException
		{
			methodDesc = methodDesc(methodDesc) + ".constructor";
			
			databaseKey = resultsDatabaseFile.getPath();
			
			this.readOnly = readOnly;
			
			try
			{
				fileStppdb = new FileSTPPDB(methodDesc, resultsDatabaseFile, controller.getLogger(), readOnly, !readOnly);
				
				(selfDestructor = new Thread(null, this, getClass().getSimpleName() + "#" + fileStppdb.hashCode() + ":[" + resultsDatabaseFile.getName() + "]")).start();
				
				controller.logger.verbose(methodDesc, "Registered-Controller-Connections:[" + registeredControllerConnectionsByKey.size() + "]");
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to open Results-Database file '" + resultsDatabaseFile.getPath() + "'", e);
			}
		}
		
		public void run()
		{
			long MAX_DORMANCY = 8000;				// If a connection with no registered clients is unused for 8 seconds, we close it.
			long LITTLE_SLEEP = 333;				// Check quite frequently.
			long MAX_WRITEABLE_KEEP_ALIVE = 16000;	// If a read/write connection is not written-to for 16 seconds, we downgrade it to read-only
			
			while (!stopped && (registeredControllerConnectionsByKey.size() > 0 || System.currentTimeMillis() - lastUse < MAX_DORMANCY))
			{
				if (!readOnly && lastWrite > 0)
				{
					if (System.currentTimeMillis() - lastWrite > MAX_WRITEABLE_KEEP_ALIVE)
					{
						try
						{
							checkForDowngrade(methodDesc(null) + ".selfDowngrade");
						}
						catch (SCException ignore){}
					}
				}
				
				if (!stopped)
					try{Thread.sleep(LITTLE_SLEEP);}catch(InterruptedException ignore){}
			}

			if (!stopped)
				finaliseAndDestroyConnection(methodDesc(null) + ".finalise", this);
			
			expired = true;
		}
		
		private synchronized int registerControllerConnection(String methodDesc, SCConnection controllerConnection, boolean readOnly) throws SCException
		{
			String key = makeKey(controllerConnection, readOnly);
			
			methodDesc = methodDesc(methodDesc) + ".registerControllerConnection(" + key + ")";
			
			if (!readOnly && this.readOnly)
				setDatabaseReadWriteStatus(methodDesc, readOnly);	// Here's where we 'upgrade' the database-connection to writeable
			
			RegisteredControllerConnection registeredControllerConnection = registeredControllerConnectionsByKey.get(key);
			
			if (registeredControllerConnection == null)
			{
				registeredControllerConnection = new RegisteredControllerConnection(controllerConnection, readOnly);
				
				registeredControllerConnectionsByKey.put(key, registeredControllerConnection);
				registeredControllerConnectionsById.put(registeredControllerConnection.id, registeredControllerConnection);
				
				controller.logger.debug(methodDesc, "Registered new Controller-Connection:[id:" + registeredControllerConnection.id + ", key:" + key + "] - Registered-Controller-Connections-Count:[" + registeredControllerConnectionsByKey.size() + "]");
			}
			else
				controller.logger.debug(methodDesc, "Controller-Connection already registered (id:" + registeredControllerConnection.id + ", key:" + key + ") - Registered-Controller-Connections-Count:[" + registeredControllerConnectionsByKey.size() + "]");
			
			lastUse = System.currentTimeMillis();
			if (!readOnly)
				lastWrite = lastUse;
			
			return registeredControllerConnection.id;
		}
		
		private synchronized void deregisterControllerConnection(String methodDesc, Integer registeredControllerConnectionId) throws SCException
		{
			methodDesc = methodDesc(methodDesc) + ".deregisterControllerConnection(" + registeredControllerConnectionId + ")";
			
			RegisteredControllerConnection rc = registeredControllerConnectionsById.get(registeredControllerConnectionId);
			
			if (rc != null)
			{
				methodDesc = methodDesc(methodDesc) + ".deregisterControllerConnection(id:" + registeredControllerConnectionId + ", key:" + rc.key + ")";
				
				registeredControllerConnectionsByKey.remove(rc.key);
				registeredControllerConnectionsById.remove(registeredControllerConnectionId);
				
				controller.logger.debug(methodDesc, "Deregistered Controller-Connection - Registered-Controller-Connections-Count:[" + registeredControllerConnectionsByKey.size() + "]");
			}
			else
			{
				methodDesc = methodDesc(methodDesc) + ".deregisterControllerConnection(" + registeredControllerConnectionId + ")";
				
				controller.logger.debug(methodDesc, "Controller-Connection not registered - Registered-Controller-Connections-Count:[" + registeredControllerConnectionsByKey.size() + "]");
			}
		}	
		
		private synchronized void deregisterControllerConnections(String methodDesc, SCConnection connection)
		{
			methodDesc = methodDesc(methodDesc) + ".deregisterControllerConnections";
			
			Enumeration<RegisteredControllerConnection> allConnections = registeredControllerConnectionsByKey.elements();
			
			RegisteredControllerConnection rc;
			
			while (allConnections.hasMoreElements())
				if ((rc = allConnections.nextElement()).controllerConnection == connection)
				{
					registeredControllerConnectionsByKey.remove(rc.key);
					registeredControllerConnectionsById.remove(rc.id);
					
					controller.logger.debug(methodDesc, "Registered-Controller-Connections-Count:[" + registeredControllerConnectionsByKey.size() + "]");
				}
		}
		
		private synchronized void checkForDowngrade(String methodDesc) throws SCException
		{
			if (!readOnly)
			{
				// If there are no more registered, writeable, connections then we can 'downgrade' to read-only
				
				boolean canDowngrade = true;
				
				Enumeration<RegisteredControllerConnection> registeredConnections = registeredControllerConnectionsByKey.elements();
				
				while(registeredConnections.hasMoreElements() && canDowngrade)
					canDowngrade = registeredConnections.nextElement().readOnly;
				
				if (canDowngrade)
					setDatabaseReadWriteStatus(methodDesc, true);
			}
		}

		private synchronized void setDatabaseReadWriteStatus(String methodDesc, boolean readOnly) throws SCException
		{
			if (fileStppdb != null && this.readOnly != readOnly)
			{
				String dbPath = fileStppdb.getDBPath();
				
				finaliseDb(methodDesc);
				
				fileStppdb = new FileSTPPDB(methodDesc, new File(dbPath), controller.getLogger(), readOnly, true);
				
				//selfDestructor.setName(getClass().getSimpleName() + "#" + fileStppdb.hashCode() + ":[" + databaseKey + "]:" + (readOnly?"READ_ONLY":"WRITEABLE"));
				
				this.readOnly = readOnly;
				
				controller.logger.debug(methodDesc, (readOnly?"Down":"Up") + "graded Resuls-Database connection to " + (readOnly?"read-only":"writeable"));
			}
		}
		
		private void finaliseDb(String methodDesc) throws SCException
		{
			if (fileStppdb != null)
			{
				fileStppdb.finalise(methodDesc);
				fileStppdb = null;
			}
		}

		private String methodDesc(String methodDesc)
		{
			return (methodDesc == null ? "" : (methodDesc + "::")) + getClass().getSimpleName() + "[" + databaseKey + "]";
		}
	}

	private int createRunId(String methodDesc, int id, String title, int testSeqPicker, String description, long runGuid, long parentRunGuid, int testControllerPort) throws SCException
	{
		return getResultsDatabase(id).createRunId(methodDesc, title, testSeqPicker, description, runGuid, parentRunGuid, testControllerPort);
	}

	private int getComponentId(String methodDesc, int id, int runId, String name, int connectorId, int population, int additional, int taskSeqPicker, int initialisationConcurrency, int finalisationConcurrency) throws SCException
	{
		return getResultsDatabase(id).getComponentId(methodDesc, runId, name, connectorId, population, additional, taskSeqPicker, initialisationConcurrency, finalisationConcurrency);
	}
	
	private int getConnectorId(String methodDesc, int id, String connector) throws SCException
	{
		return getResultsDatabase(id).getConnectorId(methodDesc, connector);
	}

	private int getLogLevelId(String methodDesc, int id, String logLevelName) throws SCException
	{
		return getResultsDatabase(id).getLogLevelId(methodDesc, logLevelName);
	}

	private int getSectionTypeId(String methodDesc, int id, String sectionName) throws SCException
	{
		return getResultsDatabase(id).getSectionTypeId(methodDesc, sectionName);
	}

	private int getSectionId(String methodDesc, int id, int componentId, int parentSectionId, int sectionTypeId, String sectionName) throws SCException
	{
		return getResultsDatabase(id).getSectionId(methodDesc, componentId, parentSectionId, sectionTypeId, sectionName);
	}
	
	private int getTimerId(String methodDesc, int id, int sectionId, String timerName, boolean scriptBased, boolean eventBased) throws SCException
	{
		return getResultsDatabase(id).getTimerId(methodDesc, sectionId, timerName, scriptBased, eventBased);
	}

	private int getStdTimerPropertyId(String methodDesc, int id, int connectorId, String stdPropertyName) throws SCException
	{
		return getResultsDatabase(id).getStdTimerPropertyId(methodDesc, connectorId, stdPropertyName);
	}
	
	private int getControlId(String methodDesc, int id, String controlName) throws SCException
	{
		return getResultsDatabase(id).getControlId(methodDesc, controlName);
	}
	
	private int getSegmentTypeId(String methodDesc, int id, String description, int priority) throws SCException
	{
		return getResultsDatabase(id).getSegmentTypeId(methodDesc, description, priority);
	}
	
	private boolean isSegmentStarted(String methodDesc, int id, int segmentId) throws SCException
	{
		return getResultsDatabase(id).isSegmentStarted(methodDesc, segmentId);
	}

	private boolean isSegmentTypeStarted(String methodDesc, int id, String segmentName, int segmentType) throws SCException
	{
		return getResultsDatabase(id).isSegmentStarted(methodDesc, segmentName, segmentType);
	}

	private int getSegmentId(String methodDesc, int id, String description, int type, int runId, int sectionTypeId, int componentId, int controlChangeId, long timestamp, int manual, int stable) throws SCException
	{
		return getResultsDatabase(id).getSegmentId(methodDesc, description, type, runId, sectionTypeId, componentId, controlChangeId, timestamp, manual, stable);
	}
	
	private void testStarted(String methodDesc, int id, int runId, long timestamp, int utcOffset, int testControllerPort) throws SCException
	{
		getResultsDatabase(id).testStarted(methodDesc, runId, timestamp, utcOffset, testControllerPort);
	}

	private void initialisationStarted(int id, int runId, int timestamp) throws SCException
	{
		getResultsDatabase(id).initialisationStarted(runId, timestamp);
	}

	private void initialisationFinished(int id, int runId, int timestamp) throws SCException
	{
		getResultsDatabase(id).initialisationFinished(runId, timestamp);
	}

	private void testStopped(int id, int runId, int timestamp) throws SCException
	{
		getResultsDatabase(id).stop(runId, timestamp);
	}

	private void testAborted(int id, int runId, int timestamp) throws SCException
	{
		getResultsDatabase(id).abort(runId, timestamp);
	}

	private void finalisationStarted(int id, int runId, int timestamp) throws SCException
	{
		getResultsDatabase(id).finalisationStarted(runId, timestamp);
	}

	private void finalisationFinished(int id, int runId, int timestamp) throws SCException
	{
		getResultsDatabase(id).finalisationFinished(runId, timestamp);
	}

	private void componentInitialisationStarted(int id, int componentId, int timestamp) throws SCException
	{
		getResultsDatabase(id).componentInitialisationStarted(componentId, timestamp);
	}

	private void componentInitialisationFinished(int id, int componentId, int timestamp, int successCount) throws SCException
	{
		getResultsDatabase(id).componentInitialisationFinished(componentId, timestamp, successCount);
	}
	
	private void componentFinalisationStarted(int id, int componentId, int timestamp) throws SCException
	{
		getResultsDatabase(id).componentFinalisationStarted(componentId, timestamp);
	}
	
	private void componentFinalisationFinished(int id, int componentId, int timestamp) throws SCException
	{
		getResultsDatabase(id).componentFinalisationFinished(componentId, timestamp);
	}

	private void finishSegment(String methodDesc, int id, int segmentId, int timeStamp, int runCount, int failCount) throws SCException
	{
		getResultsDatabase(id).finishSegment(methodDesc, segmentId, timeStamp, runCount, failCount);
	}

	private void timing(int id, int timerId, int agentId, int iteration, int startTime, int finishTime, int waitTime, int failCount, int startConcurrency, int finishConcurrency) throws SCException
	{
		getResultsDatabase(id).timing(timerId, agentId, iteration, startTime, finishTime, waitTime, failCount, startConcurrency, finishConcurrency);
	}

	private void samples(int id, String dcType, String report, int sectionId, int componentId, int agentId, int iteration, int sampleIndex, int duration, int timeStamp) throws SCException
	{
		getResultsDatabase(id).samples(dcType, report, sectionId, componentId, agentId, iteration, sampleIndex, duration, timeStamp);
	}
	
	private void agentHost(int id, String host, int componentId, int agentId) throws SCException
	{
		getResultsDatabase(id).agentHost(host, componentId, agentId);
	}

	private void log(int id, int sectionId, int agentId, int iteration, int timestamp, int logLevelId, String message) throws SCException
	{
		getResultsDatabase(id).log(sectionId, agentId, iteration, timestamp, logLevelId, message);
	}

	private void timerProperty(int id, int timerId, int agentId, int iteration, String name, String value) throws SCException
	{
		getResultsDatabase(id).timerProperty(timerId, agentId, iteration, name, value);
	}

	private void stdTimerProperty(int id, int timerId, int agentId, int iteration, int stdTimerPropertyId, String value) throws SCException
	{
		getResultsDatabase(id).stdTimerProperty(timerId, agentId, iteration, stdTimerPropertyId, value);
	}

	private void controlChange(int id, int componentId, int controlId, int timestamp, int value) throws SCException
	{
		getResultsDatabase(id).controlChange(componentId, controlId, timestamp, value);
	}
	
	private int getControlChangeId(String methodDesc, int id, int componentId, int controlId, int timestamp, int value) throws SCException
	{
		return getResultsDatabase(id).getControlChangeId(methodDesc, componentId, controlId, timestamp, value);
	}

	private long getRunGuid(String methodDesc, int id, int runId) throws SCException
	{
		return getResultsDatabase(id).getRunGuid(methodDesc, runId);
	}
	
	private long getParentRunGuid(String methodDesc, int id, int runId) throws SCException
	{
		return getResultsDatabase(id).getParentRunGuid(methodDesc, runId);
	}

	private synchronized int createQuery(String methodDesc, int id, String sqlQuery) throws SCException
	{
		return getResultsDatabase(id).createQuery(methodDesc, sqlQuery);
	}
	
	private synchronized void destroyQuery(String methodDesc, int id, int queryId) throws SCException
	{
		getResultsDatabase(id).destroyQuery(methodDesc, queryId);
	}
	
	private synchronized void refreshQuery(String methodDesc, int id, int queryId) throws SCException
	{
		getResultsDatabase(id).refreshQuery(methodDesc, queryId);
	}
	
	private int getQueryUpdateCount(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQueryUpdateCount(methodDesc, queryId);
	}
	
	private int getQueryRowCount(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQueryRowCount(methodDesc, queryId);
	}
	
	private int getQueryColumnCount(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQueryColumnCount(methodDesc, queryId);
	}

	private String getQueryColumnName(String methodDesc, int id, int queryId, int col) throws SCException
	{
		return getResultsDatabase(id).getQueryColumnName(methodDesc, queryId, col);
	}
	
	private String getQueryCellAsString(String methodDesc, int id, int queryId, int row, int col) throws SCException
	{
		return getResultsDatabase(id).getQueryCellAsString(methodDesc, queryId, row, col);
	}
	
	private int getQueryCellAsInt(String methodDesc, int id, int queryId, int row, int col) throws SCException
	{
		return getResultsDatabase(id).getQueryCellAsInt(methodDesc, queryId, row, col);
	}

	private float getQueryCellAsFloat(String methodDesc, int id, int queryId, int row, int col) throws SCException
	{
		return getResultsDatabase(id).getQueryCellAsFloat(methodDesc, queryId, row, col);
	}

	private String getQueryCellAsStringWithDefault(String methodDesc, int id, int queryId, int row, int col, int tolerateIndexOutOfBounds, String defaultValue) throws SCException
	{
		return getResultsDatabase(id).getQueryCellAsStringWithDefault(methodDesc, queryId, row, col, tolerateIndexOutOfBounds, defaultValue);
	}
	
	private int getQueryCellAsIntWithDefault(String methodDesc, int id, int queryId, int row, int col, int defaultValue) throws SCException
	{
		return getResultsDatabase(id).getQueryCellAsIntWithDefault(methodDesc, queryId, row, col, defaultValue);
	}

	private float getQueryCellAsFloatWithDefault(String methodDesc, int id, int queryId, int row, int col, float defaultValue) throws SCException
	{
		return getResultsDatabase(id).getQueryCellAsFloatWithDefault(methodDesc, queryId, row, col, defaultValue);
	}
	
	private int getQuerySerialisedResultSetSize(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQuerySerialisedResultSetSize(methodDesc, queryId);
	}
	
	private String getQuerySerialisedResultSet(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQuerySerialisedResultSet(methodDesc, queryId);
	}

	private int getQueryJSONResultSetSize(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQueryJSONResultSetSize(methodDesc, queryId);
	}
	
	private String getQueryJSONGridResultSet(String methodDesc, int id, int queryId, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		return getResultsDatabase(id).getQueryJSONGridResultSet(methodDesc, queryId, includeTitles, includeTypes, includeData);
	}

	private int getQueryJSONGridResultSetSize(String methodDesc, int id, int queryId, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		return getResultsDatabase(id).getQueryJSONGridResultSetSize(methodDesc, queryId, includeTitles, includeTypes, includeData);
	}
	
	private String getQueryJSONResultSet(String methodDesc, int id, int queryId) throws SCException
	{
		return getResultsDatabase(id).getQueryJSONResultSet(methodDesc, queryId);
	}

	private String getQueryFormattedResultSet(String methodDesc, int id, int queryId, String format) throws SCException
	{
		return getResultsDatabase(id).getQueryFormattedResultSet(methodDesc, queryId, format);
	}

	private int getQueryFormattedResultSetSize(String methodDesc, int id, int queryId, String format) throws SCException
	{
		return getResultsDatabase(id).getQueryFormattedResultSetSize(methodDesc, queryId, format);
	}

	private void performUpdate(String methodDesc, int id, String sql) throws SCException
	{
		getResultsDatabase(id).stppdbUpdate(methodDesc, sql);
	}
	
	private String getName(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getName(callerDesc);	
	}
	
	private void setName(String callerDesc, int id, String name) throws SCException
	{
		getResultsDatabase(id).setName(callerDesc, name);	
	}
	
	private String getDescription(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getDescription(callerDesc);	
	}
	
	private void setDescription(String callerDesc, int id, String name) throws SCException
	{
		getResultsDatabase(id).setDescription(callerDesc, name);	
	}
	
	private String getEngineHost(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getSnapshotEngineHost(callerDesc, "");	
	}
	
	private void setEngineHost(String callerDesc, int id, String name) throws SCException
	{
		getResultsDatabase(id).setSnapshotEngineHost(callerDesc, name, "");	
	}
	
	private int getEnginePort(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getSnapshotEnginePort(callerDesc, "");	
	}
	
	private void setEnginePort(String callerDesc, int id, int port) throws SCException
	{
		getResultsDatabase(id).setSnapshotEnginePort(callerDesc, "", port);	
	}

	private int getWaitTime(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getSnapshotWaitTime(callerDesc, "");	
	}
	
	private void setWaitTime(String callerDesc, int id, int waitTime) throws SCException
	{
		getResultsDatabase(id).setSnapshotWaitTime(callerDesc, "", waitTime);	
	}

	private int getLogLevel(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getSnapshotLogLevel(callerDesc, "");	
	}
	
	private void setLogLevel(String callerDesc, int id, int logLevel) throws SCException
	{
		getResultsDatabase(id).setSnapshotLogLevel(callerDesc, "", logLevel);	
	}
	
	private int getComponentWaitTime(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getComponentWaitTime(callerDesc);	
	}

	private int getRunCount(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getRunCount(callerDesc);
	}
	
	private int segmentedTimingsQuery(String callerDesc, int id, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, int showEmptyTimers, int showNames) throws SCException
	{
		return getResultsDatabase(id).createSegmentedTimingsQuery(callerDesc, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers != 0, showNames != 0);
	}
	
	private int periodicTimingsQuery(String callerDesc, int id, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, int showEmptyTimers, int showNames) throws SCException
	{
		return getResultsDatabase(id).createPeriodicTimingsQuery(callerDesc, runGuid, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers != 0, showNames != 0);
	}

	private int segmentedSamplesQuery(String callerDesc, int id, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, int showEmptyTimers, int showNames) throws SCException
	{
		return getResultsDatabase(id).createSegmentedSamplesQuery(callerDesc, runGuid, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers != 0, showNames != 0);
	}
	
	private int periodicSamplesQuery(String callerDesc, int id, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, int showEmptyTimers, int showNames) throws SCException
	{
		return getResultsDatabase(id).createPeriodicSamplesQuery(callerDesc, runGuid, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers != 0, showNames != 0);
	}

	public static String[] getResultsDBWorkspacePathComponents(String resultsDbWorkspacePath) throws SCException
	{
		String [] components = resultsDbWorkspacePath.split("/");
		
		if (components.length != 2)
			components = resultsDbWorkspacePath.split("\\\\");

		if (components.length != 2)
			throw new SCException(SCProtocol.USEAGE_ERR, "Specified Path:[" + resultsDbWorkspacePath + "] does not represent a valid Results-Database identifier");
		
		return components;
	}
	
	private void processBatchedData(String callerDesc, int snapshotConnectionId, int type, byte [] data) throws IOException, SCException
	{
		//controller.logger.warning(callerDesc, "SNP__BATCH(" + STPPDB.batchDescs[type] + ") - Received " + data.length + " bytes");

		String stringData = new String(SnapshotSTPPDB.ZIP_BATCH ? Utilities.gunzip(data) : data);

		if (!stringData.isEmpty())
		{
			String [] lines = stringData.split("\n");
			String [] values;
			
			try
			{
				for (int i=0; i<lines.length; i++)
				{
					values = lines[i].split(",");
					
					// NB: If there is nothing after the last comma in a line (which is quite valid - it just means the last entry is the empty string), then the split function
					// will return an array of Strings which will not include that last empty string, i.e. the values array-size may be one less than you might expect.
					// We need to be aware of this for LOGS, STD_TIMER_PROPS and TIMER_PROPS, which all have a potentially empty string as the last entry on each line. 
					
					switch (type)
					{
						case STPPDB.TIMINGS:
							timing(snapshotConnectionId, Integer.parseInt(values[0]), Integer.parseInt(values[1]), Integer.parseInt(values[2]), Integer.parseInt(values[3]), Integer.parseInt(values[4]), Integer.parseInt(values[5]), Integer.parseInt(values[6]), Integer.parseInt(values[7]), Integer.parseInt(values[8]));
							break;
						case STPPDB.LOGS:
							log(snapshotConnectionId, Integer.parseInt(values[0]), Integer.parseInt(values[1]), Integer.parseInt(values[2]), Integer.parseInt(values[3]), Integer.parseInt(values[4]), values.length > 5 ? new String(ScapaBoost.base64Decode(values[5])) : "");
							break;
						case STPPDB.SAMPLED_VALUES:
							samples(snapshotConnectionId, values[0], new String(ScapaBoost.base64Decode(values[1])), Integer.parseInt(values[2]), Integer.parseInt(values[3]), Integer.parseInt(values[4]), Integer.parseInt(values[5]), Integer.parseInt(values[6]), Integer.parseInt(values[7]), Integer.parseInt(values[8]));
							break;
						case STPPDB.STD_TIMER_PROPS:
							stdTimerProperty(snapshotConnectionId, Integer.parseInt(values[0]), Integer.parseInt(values[1]), Integer.parseInt(values[2]), Integer.parseInt(values[3]), values.length > 4 ? new String(ScapaBoost.base64Decode(values[4])) : "");
							break;
						case STPPDB.TIMER_PROPS:
							timerProperty(snapshotConnectionId, Integer.parseInt(values[0]), Integer.parseInt(values[1]), Integer.parseInt(values[2]), new String(ScapaBoost.base64Decode(values[3])), values.length > 4 ? new String(ScapaBoost.base64Decode(values[4])) : "");
							break;
						case STPPDB.CONTROLS:
							controlChange(snapshotConnectionId, Integer.parseInt(values[0]), Integer.parseInt(values[1]), Integer.parseInt(values[2]), Integer.parseInt(values[3]));
							break;
						default:
							throw new SCException(SCProtocol.INTERNAL_ERR, "Unrecognised batch data type: " + type);
					}
				}
			}
			catch (SCException e)
			{
				throw e;
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + e.getClass().getSimpleName() + " processing " + STPPDB.batchDescs[type] + " batched data.", e);
			}
		}
	}
	
	/**
	 * @deprecated
	 */
	public String getSnapshotPath(String projectName, String snapshotId)
	{
		return new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projectName + "\\" + snapshotId + (snapshotId.endsWith("." + SCController.SNAPSHOT_FILE_EXTENSION) ? "" : ("." + SCController.SNAPSHOT_FILE_EXTENSION))).getPath();		
	}
	
	/**
	 * @deprecated
	 */
	private File getSnapshotFileFromPath(String path) throws SCException
	{
		try
		{
			String [] components = SCResultsDatabases.getResultsDBWorkspacePathComponents(path);
			return new File(getSnapshotPath(components[0], components[1]));
		}
		catch (SCException e)
		{
			return new File(path);
		}
	}

	/**
	 * @deprecated
	 */
	private String getTestDefinition(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getTestDefinition(callerDesc);	
	}
	
	/**
	 * @deprecated
	 */
	private void setTestDefinition(String callerDesc, int id, String testDefinition) throws SCException
	{
		getResultsDatabase(id).setTestDefinition(callerDesc, testDefinition);	
	}
	
	/**
	 * @deprecated
	 */
	private String getTestDefinitionDigest(String callerDesc, int id) throws SCException
	{
		return getResultsDatabase(id).getTestDefinitionDigest(callerDesc);
	}
	

	/**
	 * @deprecated
	 */
	public int connect(String methodDesc, SCConnection connection, String projectName, String snapshotId, boolean readOnly) throws SCException
	{
		return connect(methodDesc, connection, projectName + "/" + snapshotId, readOnly);
	}
	
	/**
	 * @deprecated
	 */
	public int connect(String methodDesc, SCConnection controllerConnection, String snapshotPath, boolean readOnly) throws SCException
	{
		return connect(methodDesc, controllerConnection, getSnapshotFileFromPath(snapshotPath), readOnly);
	}
	
	/**
	 * @deprecated
	 * 
	 * Caution - This function will return 0 (not a valid connection id), but will throw no exception if the test database does not exist.
	 */
	public int connectTestStppdb(String callingMethodDesc, SCConnection connection, String projectName, String testId, boolean readOnly) throws SCException
	{
		String methodDesc = callingMethodDesc + ".connectTestStppdb(" + projectName + "/" + testId + ", " + (readOnly?"READ_ONLY":"WRITEABLE") + ")";
		
		int connectionId = 0;
		
		File stppdbFile = new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projectName + "\\" + testId + (testId.endsWith("." + SCController.TEST_STPPDB_FILE_EXTENSION) ? "" : ("." + SCController.TEST_STPPDB_FILE_EXTENSION)));
		
		if (stppdbFile.exists() || !readOnly)
			connectionId = connect(methodDesc, connection, stppdbFile, readOnly);
		
		return connectionId;
	}
	
	/**
	 * @deprecated
	 */
	public synchronized void disconnectAllIdleSnapshotConnections(String methodDesc, String projectName, String snapshotId, SCConnection me) throws SCException
	{
		disconnectAllIdleConnections(methodDesc, getSnapshotFileFromPath(projectName + "/" + snapshotId), me);
	}
}