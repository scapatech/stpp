package com.scapatech.controller.dataservice.stppdb;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.Utilities;

public class SnapshotSTPPDB extends STPPDB
{
	public static boolean BATCH = true;
	public static boolean ZIP_BATCH = false;
	
	Socket cntrlrSocket;
	DataInputStream cntrlrIn;
	DataOutputStream cntrlrOut;
	
	int snapshotConnectionId;
	
	BatchSender batchSender;
	Batch [] batches = new Batch[6];
	
	public SnapshotSTPPDB(String methodDesc, STCTest test, boolean readOnly) throws SCException
	{
		super(test.getLogger());
		
		maxLogMessageSize = test.maxLogMessageSizeInControllerSTPPDB;
		
		dbPath = test.getResultFile();
		
		if (dbPath != null && !dbPath.equals(""))
		{
			try
			{
				cntrlrSocket = new Socket((String)null, test.getEventCoordinator().getControllerPort());
				cntrlrIn = new DataInputStream(cntrlrSocket.getInputStream());
				cntrlrOut = new DataOutputStream(cntrlrSocket.getOutputStream());
				
				cntrlrOut.writeShort(SCProtocol.SNP__CONNECT);
				
				SCController.sendString(cntrlrOut, dbPath);
		
				cntrlrOut.writeInt(readOnly ? 1 : 0);
		
				snapshotConnectionId = SCController.receiveSuccessInt(cntrlrIn, "Connect Snapshot");
				
				test.uiHarness.log(methodDesc(methodDesc, ".initialise"), "Successfully connected to Controller-managed STPPDB (Snapshot) database '" + dbPath + "'");
				
				if (BATCH)
				{
					batches[TIMINGS] = new Batch(TIMINGS);
					batches[LOGS] = new Batch(LOGS);
					batches[SAMPLED_VALUES] = new Batch(SAMPLED_VALUES);
					batches[STD_TIMER_PROPS] = new Batch(STD_TIMER_PROPS);
					batches[TIMER_PROPS] = new Batch(TIMER_PROPS);
					batches[CONTROLS] = new Batch(CONTROLS);
					
					batchSender = new BatchSender();
					updater = new Thread(new ThreadGroup(getClass().getSimpleName()), batchSender);
					updater.setName(getClass().getSimpleName() + "::" + batchSender.getClass().getSimpleName());
					updater.start();
				}
			}
			catch (Exception e)
			{
				throw getSCException("Failed to construct new " + getClass().getSimpleName() + " object for database path '" + dbPath + "'", e);
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "No results database path is specified");
	}
	
	private static SCException getSCException(String msg, Exception e)
	{
		return new SCException(e instanceof IOException ? SCProtocol.CONNECTIVITY_ERR : SCProtocol.INTERNAL_ERR, msg + (e instanceof IOException ? " - unexpected failure of socket connection to Controller" : ""), e);
	}
	
	public int createRunId(String methodDesc, ScapaTest test) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__CREATE_RUN_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, test.getTitle());
				cntrlrOut.writeInt(test.testSequentialPickerStartIndex);
				SCController.sendString(cntrlrOut, "");
				SCController.sendLong(cntrlrOut, test instanceof STCTest ? ((STCTest)test).getPreConfiguredRunGuid() : 0);
				SCController.sendLong(cntrlrOut, test instanceof STCTest ? ((STCTest)test).getParentRunGuid() : 0);
				cntrlrOut.writeInt(test instanceof STCTest ? ((STCTest)test).getTestControllerPort() : 0);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Create RunId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".createRunId() failed", e);
		}
	}
	
	public long getRunGuid(String methodDesc, int runId) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_RUNGUID);
				cntrlrOut.writeInt(snapshotConnectionId);
				cntrlrOut.writeInt(runId);
		
				return SCController.receiveSuccessLong(cntrlrIn, "Get RunGuid");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getRunGuid() failed", e);
		}
	}

	public long getParentRunGuid(String methodDesc, int runId) throws SCException
	{
		try
		{
			
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_PARENT_RUNGUID);
				cntrlrOut.writeInt(snapshotConnectionId);
				cntrlrOut.writeInt(runId);
		
				return SCController.receiveSuccessLong(cntrlrIn, "Get Parent RunGuid");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getParentRunGuid() failed", e);
		}
	}

	public int getComponentId(String methodDesc, int runId, Modality task, int connectorId) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_COMPONENT_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				SCController.sendString(cntrlrOut, task.getNiceName());
				cntrlrOut.writeInt(connectorId);
				cntrlrOut.writeInt((task.getUseArtificialLimit() ? task.getArtificialUserLimit() : task.getCount()));
				cntrlrOut.writeInt((task.getUseArtificialLimit() ? task.getCount() - task.getArtificialUserLimit() : 0));
				cntrlrOut.writeInt(task.getTaskSeqPicker());
				cntrlrOut.writeInt(task.getTest().initialisationConcurrency);
				cntrlrOut.writeInt(task.getTest().finalisationConcurrency);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get ComponentId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getComponentId() failed", e);
		}
	}
	
	public int getConnectorId(String methodDesc, String connectorName) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_CONNECTOR_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, connectorName);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get ConnectorId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getConnectorId() failed", e);
		}
	}
	
	public int getLogLevelId(String methodDesc, String logLevelName) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_LOG_LEVEL_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
				SCController.sendString(cntrlrOut, logLevelName);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get LogLevelId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getLogLevelId() failed", e);
		}
	}
	
	public int getSectionTypeId(String methodDesc, String sectionName) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_SECTION_TYPE_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, sectionName);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get SectionTypeId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getSectionTypeId() failed", e);
		}
	}

	public int getSectionId(String methodDesc, int componentId, int parentSectionId, int sectionTypeId, String sectionName) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_SECTION_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(parentSectionId);
				cntrlrOut.writeInt(sectionTypeId);
				SCController.sendString(cntrlrOut, sectionName == null ? "" : sectionName);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get SectionId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getSectionId() failed", e);
		}
	}

	public int getTimerId(String methodDesc, int sectionId, String timerName, boolean scriptBased, boolean eventBased) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_TIMER_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(sectionId);
				SCController.sendString(cntrlrOut, timerName);
				cntrlrOut.writeInt(scriptBased?1:0);
				cntrlrOut.writeInt(eventBased?1:0);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Get TimerId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getTimerId() failed", e);
		}
	}
	
	public int getStdTimerPropertyId(String methodDesc, int connectorId, String stdPropertyName) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_STD_TIMER_PROPERTY_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(connectorId);
				SCController.sendString(cntrlrOut, stdPropertyName);
	
				return SCController.receiveSuccessInt(cntrlrIn, "Get StdTimerPropertyId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getStdTimerPropertyId() failed", e);
		}
	}
	
	public int getControlId(String methodDesc, String controlName) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_CONTROL_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, controlName);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get ControlId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getControlId() failed", e);
		}
	}
	
	public int getSegmentTypeId(String methodDesc, String description, int priority) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_SEGMENT_TYPE_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, description);
				cntrlrOut.writeInt(priority);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get SegmentTypeId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getSegmentTypeId() failed", e);
		}
	}
	
	public boolean isSegmentStarted(String methodDesc, int segmentId) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__IS_SEGMENT_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(segmentId);
		
				return SCController.receiveSuccessBool(cntrlrIn, "Query IsSegmentStarted");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".isSegmentStarted() failed", e);
		}
	}

	public boolean isSegmentStarted(String methodDesc, String segmentName, int type) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__IS_SEGMENT_TYPE_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, segmentName);
				cntrlrOut.writeInt(type);
		
				return SCController.receiveSuccessBool(cntrlrIn, "Query IsSegmentTypeStarted");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".isSegmentTypeStarted failed", e);
		}
	}
	
	public int getSegmentId(String methodDesc, String description, int type, int runId, int sectionTypeId, int componentId, int controlChangeId, long timestamp, int manual, int stable) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_SEGMENT_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, description);
				cntrlrOut.writeInt(type);
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(sectionTypeId);
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(controlChangeId);
				cntrlrOut.writeLong(timestamp);
				cntrlrOut.writeInt(manual);
				cntrlrOut.writeInt(stable);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get SegmentId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getSegmentId() failed", e);
		}
	}
	
	public void testStarted(String methodDesc, int runId, long timeStamp, int utcOffset, int testControllerPort) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__TEST_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeLong(timeStamp);
				cntrlrOut.writeInt(utcOffset);
				cntrlrOut.writeInt(testControllerPort);
		
				SCController.receiveSuccess(cntrlrIn, "Record TestStart");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".testStarted() failed", e);
		}
	}

	public void initialisationStarted(int runId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__INITIALISATION_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record InitialisationStart");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".initialisationStarted() failed", e);
		}
	}
	
	public void initialisationFinished(int runId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__INITIALISATION_FINISHED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record InitialisationFinish");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".initialisationFinished() failed", e);
		}
	}
	
	public void stop(int runId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__TEST_STOPPED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record TestStop");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".stop() failed", e);
		}
	}

	public void abort(int runId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__TEST_ABORTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record TestAbort");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".abort() failed", e);
		}
	}

	public void finalisationStarted(int runId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__FINALISATION_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record FinalisationStart");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".finalisationStarted() failed", e);
		}
	}
	
	public void finalisationFinished(int runId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__FINALISATION_FINISHED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(runId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record FinalisationFinish");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".finalisationFinished() failed", e);
		}
	}

	public void componentInitialisationStarted(int componentId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__COMPONENT_INITIALISATION_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record ComponentInitialisationStart");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".componentInitialisationStarted() failed", e);
		}
	}
	
	public void componentInitialisationFinished(int componentId, int timeStamp, int successCount) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__COMPONENT_INITIALISATION_FINISHED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(timeStamp);
				cntrlrOut.writeInt(successCount);
		
				SCController.receiveSuccess(cntrlrIn, "Record ComponentInitialisationFinish");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".componentInitialisationFinished() failed", e);
		}
	}
	
	public void componentFinalisationStarted(int componentId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__COMPONENT_FINALISATION_STARTED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record ComponentFinalisationStart");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".componentFinalisationStarted() failed", e);
		}
	}
	
	public void componentFinalisationFinished(int componentId, int timeStamp) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__COMPONENT_FINALISATION_FINISHED);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(timeStamp);
		
				SCController.receiveSuccess(cntrlrIn, "Record ComponentFinalisationFinish");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".componentFinalisationFinished() failed", e);
		}
	}
	
	public void finishSegment(String methodDesc, int segmentId, int timeStamp, int runCount, int failCount) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__FINISH_SEGMENT);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(segmentId);
				cntrlrOut.writeInt(timeStamp);
				cntrlrOut.writeInt(runCount);
				cntrlrOut.writeInt(failCount);
		
				SCController.receiveSuccess(cntrlrIn, "Record FinishSegment");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".finishSegment() failed", e);
		}
	}
	
	public void timing(int timerId, int agentId, int iteration, int startTime, int finishTime, int waitTime, int failCount, int startConcurrency, int finishConcurrency) throws SCException
	{
		try
		{
			synchronized(this)
			{
				if (BATCH)
				{
					batches[TIMINGS].buffer.append(timerId);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(agentId);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(iteration);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(startTime);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(finishTime);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(waitTime);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(failCount);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(startConcurrency);
					batches[TIMINGS].buffer.append(",");
					batches[TIMINGS].buffer.append(finishConcurrency);
					batches[TIMINGS].buffer.append("\n");
				}
				else
				{
					cntrlrOut.writeShort(SCProtocol.SNP__TIMING);
					cntrlrOut.writeInt(snapshotConnectionId);
			
					cntrlrOut.writeInt(timerId);
					cntrlrOut.writeInt(agentId);
					cntrlrOut.writeInt(iteration);
					cntrlrOut.writeInt(startTime);
					cntrlrOut.writeInt(finishTime);
					cntrlrOut.writeInt(waitTime);
					cntrlrOut.writeInt(failCount);
					cntrlrOut.writeInt(startConcurrency);
					cntrlrOut.writeInt(finishConcurrency);
			
					SCController.receiveSuccess(cntrlrIn, "Record Timing");
				}
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".timing() failed", e);
		}
	}
	
    public void log(int sectionId, int agentId, int iteration, int timestamp, int logLevelId, String message) throws SCException
	{
		try
		{
			synchronized(this)
			{
				if (BATCH)
				{
					batches[LOGS].buffer.append(sectionId);
					batches[LOGS].buffer.append(",");
					batches[LOGS].buffer.append(agentId);
					batches[LOGS].buffer.append(",");
					batches[LOGS].buffer.append(iteration);
					batches[LOGS].buffer.append(",");
					batches[LOGS].buffer.append(timestamp);
					batches[LOGS].buffer.append(",");
					batches[LOGS].buffer.append(logLevelId);
					batches[LOGS].buffer.append(",");
					batches[LOGS].buffer.append(ScapaBoost.base64Encode(message.getBytes()));
					batches[LOGS].buffer.append("\n");
				}
				else
				{
					cntrlrOut.writeShort(SCProtocol.SNP__LOG);
					cntrlrOut.writeInt(snapshotConnectionId);
			
					cntrlrOut.writeInt(sectionId);
					cntrlrOut.writeInt(agentId);
					cntrlrOut.writeInt(iteration);
					cntrlrOut.writeInt(timestamp);
					cntrlrOut.writeInt(logLevelId);
					SCController.sendString(cntrlrOut, message);
			
					SCController.receiveSuccess(cntrlrIn, "Record Log-Message");
				}
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".log() failed", e);
		}
	}
	
    public void samples(String dcType, String report, int sectionId, int componentId, int agentId, int iteration, int sampleIndex, int duration, int timeStamp) throws SCException
    {
		try
		{
			synchronized(this)
			{
				if (BATCH)
				{
					batches[SAMPLED_VALUES].buffer.append(dcType);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(ScapaBoost.base64Encode(report.getBytes()));
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(sectionId);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(componentId);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(agentId);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(iteration);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(sampleIndex);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(duration);
					batches[SAMPLED_VALUES].buffer.append(",");
					batches[SAMPLED_VALUES].buffer.append(timeStamp);
					batches[SAMPLED_VALUES].buffer.append("\n");
				}
				else
				{
					cntrlrOut.writeShort(SCProtocol.SNP__SAMPLES);
					cntrlrOut.writeInt(snapshotConnectionId);
			
					SCController.sendString(cntrlrOut, dcType);
					SCController.sendString(cntrlrOut, report);
					cntrlrOut.writeInt(sectionId);
					cntrlrOut.writeInt(componentId);
					cntrlrOut.writeInt(agentId);
					cntrlrOut.writeInt(iteration);
					cntrlrOut.writeInt(sampleIndex);
					cntrlrOut.writeInt(duration);
					cntrlrOut.writeInt(timeStamp);
	
					SCController.receiveSuccess(cntrlrIn, "Record Samples");
				}
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".samples() failed", e);
		}
    	
    }
	
    public void agentHost(String host, int componentId, int agentId) throws SCException
    {
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__HOST);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				SCController.sendString(cntrlrOut, host);
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(agentId);

				SCController.receiveSuccess(cntrlrIn, "Record Agent-Host");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".agentHost() failed", e);
		}
    	
    }

	public void stdTimerProperty(int timerId, int agentId, int iteration, int stdTimerPropertyId, String value) throws SCException
	{
		try
		{
			synchronized(this)
			{
				if (BATCH)
				{
					batches[STD_TIMER_PROPS].buffer.append(timerId);
					batches[STD_TIMER_PROPS].buffer.append(",");
					batches[STD_TIMER_PROPS].buffer.append(agentId);
					batches[STD_TIMER_PROPS].buffer.append(",");
					batches[STD_TIMER_PROPS].buffer.append(iteration);
					batches[STD_TIMER_PROPS].buffer.append(",");
					batches[STD_TIMER_PROPS].buffer.append(stdTimerPropertyId);
					batches[STD_TIMER_PROPS].buffer.append(",");
					batches[STD_TIMER_PROPS].buffer.append(ScapaBoost.base64Encode(value.getBytes()));
					batches[STD_TIMER_PROPS].buffer.append("\n");
				}
				else
				{
					cntrlrOut.writeShort(SCProtocol.SNP__STD_TIMER_PROPERTY);
					cntrlrOut.writeInt(snapshotConnectionId);
			
					cntrlrOut.writeInt(timerId);
					cntrlrOut.writeInt(agentId);
					cntrlrOut.writeInt(iteration);
					cntrlrOut.writeInt(stdTimerPropertyId);
					SCController.sendString(cntrlrOut, value);
			
					SCController.receiveSuccess(cntrlrIn, "Record Std-Timer-Property");
				}
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".stdTimerProperty() failed", e);
		}
	}
	
	public void timerProperty(int timerId, int agentId, int iteration, String name, String value) throws SCException
	{
		try
		{
			synchronized(this)
			{
				if (BATCH)
				{
					batches[TIMER_PROPS].buffer.append(timerId);
					batches[TIMER_PROPS].buffer.append(",");
					batches[TIMER_PROPS].buffer.append(agentId);
					batches[TIMER_PROPS].buffer.append(",");
					batches[TIMER_PROPS].buffer.append(iteration);
					batches[TIMER_PROPS].buffer.append(",");
					batches[TIMER_PROPS].buffer.append(ScapaBoost.base64Encode(name.getBytes()));
					batches[TIMER_PROPS].buffer.append(",");
					batches[TIMER_PROPS].buffer.append(ScapaBoost.base64Encode(value.getBytes()));
					batches[TIMER_PROPS].buffer.append("\n");
				}
				else
				{
					cntrlrOut.writeShort(SCProtocol.SNP__TIMER_PROPERTY);
					cntrlrOut.writeInt(snapshotConnectionId);
			
					cntrlrOut.writeInt(timerId);
					cntrlrOut.writeInt(agentId);
					cntrlrOut.writeInt(iteration);
					SCController.sendString(cntrlrOut, name);
					SCController.sendString(cntrlrOut, value);
			
					SCController.receiveSuccess(cntrlrIn, "Record Timer-Property");
				}
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".timerProperty() failed", e);
		}
	}

	public void controlChange(int componentId, int controlId, int timestamp, int value) throws SCException
	{
		try
		{
			synchronized(this)
			{
				if (BATCH)
				{
					batches[CONTROLS].buffer.append(componentId);
					batches[CONTROLS].buffer.append(",");
					batches[CONTROLS].buffer.append(controlId);
					batches[CONTROLS].buffer.append(",");
					batches[CONTROLS].buffer.append(timestamp);
					batches[CONTROLS].buffer.append(",");
					batches[CONTROLS].buffer.append(value);
					batches[CONTROLS].buffer.append("\n");
				}
				else
				{
					cntrlrOut.writeShort(SCProtocol.SNP__CONTROL_CHANGE);
					cntrlrOut.writeInt(snapshotConnectionId);
			
					cntrlrOut.writeInt(componentId);
					cntrlrOut.writeInt(controlId);
					cntrlrOut.writeInt(timestamp);
					cntrlrOut.writeInt(value);
			
					SCController.receiveSuccess(cntrlrIn, "Record Control-Change");
				}
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".controlChange() failed", e);
		}
	}
	
	public int getControlChangeId(String methodDesc, int componentId, int controlId, int timestamp, int value) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_CONTROL_CHANGE_ID);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(componentId);
				cntrlrOut.writeInt(controlId);
				cntrlrOut.writeInt(timestamp);
				cntrlrOut.writeInt(value);
		
				return SCController.receiveSuccessInt(cntrlrIn, "Get ControlChangeId");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getControlChangeId() failed", e);
		}
	}

	
	public int createQuery(String methodDesc, String sql) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__QUERY_CREATE);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, sql);
				
				int queryId = SCController.receiveSuccessInt(cntrlrIn, "Create Query");
				
				logger.log(methodDesc(methodDesc, ".createQuery"), "Query[" + queryId + "] created");
				
				return queryId;
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".createQuery() failed", e);
		}
	}
	
	public void destroyQuery(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_DESTROY);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
		
				SCController.receiveSuccess(cntrlrIn, "Destroy Query");
				
				logger.log(methodDesc(methodDesc, ".destroyQuery(" + id + ")"), "Query[" + id + "] destroyed");
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".destroyQuery() failed", e);
		}
    }
    
    public void refreshQuery(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_REFRESH);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
		
				SCController.receiveSuccess(cntrlrIn, "Refresh Query");
				
				logger.log(methodDesc(methodDesc, ".refreshQuery(" + id + ")"), "Query[" + id + "] refreshed");
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".refreshQuery() failed", e);
		}
    }
    
    public int getQueryUpdateCount(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_UPDATE_COUNT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
		    	
				int updateCount = SCController.receiveSuccessInt(cntrlrIn, "Get QueryUpdateCount");
				
				logger.log(methodDesc(methodDesc, ".getQueryUpdateCount(" + id + ")"), "UpdateCount:[" + updateCount + "]");
				
				return updateCount;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryUpdateCount() failed", e);
		}
    }

    public int getQueryRowCount(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_ROW_COUNT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
		    	
				int rowCount = SCController.receiveSuccessInt(cntrlrIn, "Get QueryRowCount");
				
				logger.log(methodDesc(methodDesc, ".getQueryRowCount(" + id + ")"), "RowCount:[" + rowCount + "]");
				
				return rowCount;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryRowCount() failed", e);
		}
    }
	
    public int getQueryColumnCount(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_COLUMN_COUNT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
		    	
				int colCount = SCController.receiveSuccessInt(cntrlrIn, "Get QueryColumnCount");
				
				logger.log(methodDesc(methodDesc, ".getQueryColumnCount(" + id + ")"), "ColumnCount:[" + colCount + "]");
				
				return colCount;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".qetQueryColumnCount() failed", e);
		}
    }

    public String getQueryColumnName(String methodDesc, int id, int col) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_COLUMN_NAME);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(col);
		    	
				String name = SCController.receiveSuccessString(cntrlrIn, "Get QueryColumnName");
				logger.log(methodDesc(methodDesc, ".getQueryColumnName(" + id + ", Col:" + col + ")" ), "ColumnName:[" + name + "]");
				return name;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryColumnName() failed", e);
		}
    }
    
    public String getQueryCellAsString(String methodDesc, int id, int row, int col) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_CELL_AS_STRING);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(row);
				cntrlrOut.writeInt(col);
				
				String value = SCController.receiveSuccessString(cntrlrIn, "Get QueryCellAsString");
				logger.log(methodDesc(methodDesc, ".QueryCellAsString(" + id + ", Row:" + row + ", Col:" + col + ")" ), "CellContents:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryCellAsString() failed", e);
		}
    }

    public int getQueryCellAsInt(String methodDesc, int id, int row, int col) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_CELL_AS_INT);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(row);
				cntrlrOut.writeInt(col);
				
				int value = SCController.receiveSuccessInt(cntrlrIn, "Get QueryCellAsInt");
				logger.log(methodDesc(methodDesc, ".getQueryCellAsInt(" + id + ", Row:" + row + ", Col:" + col + ")" ), "CellContents:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryCellAsInt() failed", e);
		}
    }
    
    public float getQueryCellAsFloat(String methodDesc, int id, int row, int col) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_CELL_AS_FLOAT);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(row);
				cntrlrOut.writeInt(col);
				
				float value = parseFloat(row, col, SCController.receiveSuccessString(cntrlrIn, "Get QueryCellAsFloat"));
				logger.log(methodDesc(methodDesc, ".getQueryCellAsFloat(" + id + ", Row:" + row + ", Col:" + col + ")" ), "CellContents:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryCellAsFloat() failed", e);
		}
    }

    public String getQueryCellAsStringWithDefault(String methodDesc, int id, int row, int col, int tolerateIndexOutOfBounds, String defaultValue) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
    			cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_CELL_AS_STRING_WITH_DEFAULT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(row);
				cntrlrOut.writeInt(col);
				cntrlrOut.writeInt(tolerateIndexOutOfBounds);
				SCController.sendString(cntrlrOut, defaultValue);
				
				String value = SCController.receiveSuccessString(cntrlrIn, "Get QueryCellAsStringWithDefault");
				logger.log(methodDesc(methodDesc, ".getQueryCellAsStringWithDefault(" + id + ", Row:" + row + ", Col:" + col + ")" ), "CellContents:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryCellAsStringWithDefault() failed", e);
		}
    }

    public int getQueryCellAsIntWithDefault(String methodDesc, int id, int row, int col, int defaultValue) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_CELL_AS_INT_WITH_DEFAULT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(row);
				cntrlrOut.writeInt(col);
				cntrlrOut.writeInt(defaultValue);
				
				int value = SCController.receiveSuccessInt(cntrlrIn, "Get QueryCellAsIntWithDefault");
				logger.log(methodDesc(methodDesc, ".getQueryCellAsIntWithDefault(" + id + ", Row:" + row + ", Col:" + col + ")" ), "CellContents:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryCellAsIntWithDefault() failed", e);
		}
    }
    
    public float getQueryCellAsFloatWithDefault(String methodDesc, int id, int row, int col, float defaultValue) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_CELL_AS_FLOAT_WITH_DEFAULT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(row);
				cntrlrOut.writeInt(col);
				SCController.sendString(cntrlrOut, "" + defaultValue);
				
				float value = parseFloat(row, col, SCController.receiveSuccessString(cntrlrIn, "Get QueryCellAsFloatWithDefault"));
				logger.log(methodDesc(methodDesc, ".getQueryCellAsFloatWithDefault(" + id + ", Row:" + row + ", Col:" + col + ")" ), "CellContents:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryCellAsFloatWithDefault() failed", e);
		}
    }
    
    public int getQuerySerialisedResultSetSize(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_SERIALISED_RESULTSET_SIZE);
				cntrlrOut.writeInt(snapshotConnectionId);
		    	
				cntrlrOut.writeInt(id);
				
				int value = SCController.receiveSuccessInt(cntrlrIn, "Get QuerySerialisedResultsSetSize");
				logger.log(methodDesc(methodDesc, ".getQuerySerialisedResultSetSize(" + id + ")"), "ResultSetSize:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQuerySerialisedResultSetSize() failed", e);
		}
    }

    public String getQuerySerialisedResultSet(String methodDesc, int id) throws SCException
    {
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_SERIALISED_RESULTSET);
				cntrlrOut.writeInt(snapshotConnectionId);
		    	
				cntrlrOut.writeInt(id);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get QuerySerialisedResultSet");
			}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQuerySerialisedResultSet() failed", e);
		}
    }

	public void stppdbUpdate(String methodDesc, String sql) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__UPDATE);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, sql);
				
				SCController.receiveSuccess(cntrlrIn, "Update STPPDB");
			}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".stppdbUpdate() failed", e);
		}
	}
    
	public String getTestDefinition(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_TESTDEFINITION);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get TestDefinition");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getTestDefinition() failed", e);
		}
	}
	
	public void setTestDefinition(String methodDesc, String testDefinition) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_TESTDEFINITION);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, testDefinition);
				
				SCController.receiveSuccess(cntrlrIn, "Set TestDefinition");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setTestDefinition() failed", e);
		}
	}
	
	public String getTestDefinitionDigest(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_TESTDEFINITION_DIGEST);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get TestDefinitionDigest");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getTestDefintionDigest() failed", e);
		}
	}
	
	public int getRunCount(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_RUNCOUNT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Get RunCount");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getRunCount() failed", e);
		}
	}
	
	public String getName(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_NAME);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get Name");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getName() failed", e);
		}
	}
	
	public void setName(String methodDesc, String name) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_NAME);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, name);
				
				SCController.receiveSuccess(cntrlrIn, "Set Name");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setName() failed", e);
		}
	}

	public String getDescription(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_DESCRIPTION);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get Description");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getDescription() failed", e);
		}
	}
	
	public void setDescription(String methodDesc, String description) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_DESCRIPTION);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, description);
				
				SCController.receiveSuccess(cntrlrIn, "Set Description");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setDescription() failed", e);
		}
	}

	public String getSnapshotEngineHost(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_ENGINEHOST);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get EngineHost");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getEngineHost() failed", e);
		}
	}
	
	public void setSnapshotEngineHost(String methodDesc, String engineHost) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_ENGINEHOST);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, engineHost);
				
				SCController.receiveSuccess(cntrlrIn, "Set EngineHost");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setEngineHost() failed", e);
		}
	}

	public int getSnapshotEnginePort(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_ENGINEPORT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Get EnginePort");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getEnginePort() failed", e);
		}
	}
	
	public void setEngineHost(String methodDesc, int enginePort) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_ENGINEPORT);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(enginePort);
				
				SCController.receiveSuccess(cntrlrIn, "Set EnginePort");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setEnginePort() failed", e);
		}
	}
	
	public int getSnapshotWaitTime(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_WAITTIME);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Get WaitTime");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getWaitTime() failed", e);
		}
	}
	
	public void setSnapshotWaitTime(String methodDesc, int waitTime) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_WAITTIME);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(waitTime);
				
				SCController.receiveSuccess(cntrlrIn, "Set WaitTime");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setWaitTime() failed", e);
		}
	}

	public int getSnapshotLogLevel(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_LOGLEVEL);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Get LogLevel");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getLogLevel() failed", e);
		}
	}
	
	public void setSnapshotLogLevel(String methodDesc, int logLevel) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SET_LOGLEVEL);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				cntrlrOut.writeInt(logLevel);
				
				SCController.receiveSuccess(cntrlrIn, "Set LogLevel");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".setLogLevel() failed", e);
		}
	}
	
	public int getComponentWaitTime(String methodDesc) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__GET_COMPONENTWAITTIME);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				return SCController.receiveSuccessInt(cntrlrIn, "Get ComponentWaitTime");
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getComponentWaitTime() failed", e);
		}
	}

	public int getQueryJSONResultSetSize(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_JSON_RESULTSET_SIZE);
				cntrlrOut.writeInt(snapshotConnectionId);
		    	
				cntrlrOut.writeInt(id);
				
				int value = SCController.receiveSuccessInt(cntrlrIn, "Get QueryJSONResultsSetSize");
				logger.log(methodDesc(methodDesc, ".getQueryJSONResultSetSize(" + id + ")"), "ResultSetSize:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryJSONResultSetSize() failed", e);
		}
    }

    public String getQueryJSONResultSet(String methodDesc, int id) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_JSON_RESULTSET);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(id);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get QueryJSONResultSet");
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryJSONResultSet() failed", e);
		}		
    }
    
    public int getQueryJSONGridResultSetSize(String methodDesc, int id, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_JSON_GRID_RESULTSET_SIZE);
				cntrlrOut.writeInt(snapshotConnectionId);
		    	
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(includeTitles ? 1 : 0);
				cntrlrOut.writeInt(includeTypes ? 1 : 0);
				cntrlrOut.writeInt(includeData ? 1 : 0);
				
				int value = SCController.receiveSuccessInt(cntrlrIn, "Get QueryJSONGridResultsSetSize");
				logger.log(methodDesc(methodDesc, ".getQueryJSONGridResultSetSize(" + id + ")"), "ResultSetSize:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryJSONResultSetSize() failed", e);
		}
    }

    public String getQueryJSONGridResultSet(String methodDesc, int id, boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_JSON_GRID_RESULTSET);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(id);
				cntrlrOut.writeInt(includeTitles ? 1 : 0);
				cntrlrOut.writeInt(includeTypes ? 1 : 0);
				cntrlrOut.writeInt(includeData ? 1 : 0);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get QueryJSONResultSet");
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryJSONGridResultSet() failed", e);
		}		
    }

    public int getQueryFormattedResultSetSize(String methodDesc, int id, String format) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_FORMATTED_RESULTSET_SIZE);
				cntrlrOut.writeInt(snapshotConnectionId);
		    	
				cntrlrOut.writeInt(id);
				SCController.sendString(cntrlrOut, format);
				
				int value = SCController.receiveSuccessInt(cntrlrIn, "Get QueryFormattedResultsSetSize");
				logger.log(methodDesc(methodDesc, ".getQueryFormattedResultSetSize(" + id + ", '" + format + "')"), "ResultSetSize:[" + value + "]");
				return value;
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryFormattedResultSetSize() failed", e);
		}
    }

    public String getQueryFormattedResultSet(String methodDesc, int id, String format) throws SCException
    {
    	try
    	{
    		synchronized(this)
    		{
	    		cntrlrOut.writeShort(SCProtocol.SNP__QUERY_GET_FORMATTED_RESULTSET);
				cntrlrOut.writeInt(snapshotConnectionId);
		
				cntrlrOut.writeInt(id);
				SCController.sendString(cntrlrOut, format);
				
				return SCController.receiveSuccessString(cntrlrIn, "Get QueryFormattedResultSet");
    		}
    	}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".getQueryFormattedResultSet() failed", e);
		}		
    }
    
	public int createSegmentedTimingsQuery(String methodDesc, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SEGMENTED_TIMINGS_QUERY__CREATE);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, runGuid);
				SCController.sendString(cntrlrOut, metrics);
				SCController.sendString(cntrlrOut, sectionsFilter);
				SCController.sendString(cntrlrOut, componentsFilter);
				SCController.sendString(cntrlrOut, timersFilter);
				SCController.sendString(cntrlrOut, segmentsFilter);
				SCController.sendString(cntrlrOut, agentsFilter);
				SCController.sendString(cntrlrOut, iterationsFilter);
				cntrlrOut.writeInt(showEmptyTimers ? 1 : 0);
				cntrlrOut.writeInt(showNames ? 1 : 0);
				
				
				int queryId = SCController.receiveSuccessInt(cntrlrIn, "Create Query");
				
				logger.log(methodDesc(methodDesc, ".createQuery"), "Query[" + queryId + "] created");
				
				return queryId;
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".createSegmentedTimingsQuery() failed", e);
		}
	}

	public int createPeriodicTimingsQuery(String methodDesc, String runGuid, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__PERIODIC_TIMINGS_QUERY__CREATE);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, runGuid);
				SCController.sendString(cntrlrOut, metrics);
				SCController.sendString(cntrlrOut, sectionsFilter);
				SCController.sendString(cntrlrOut, componentsFilter);
				SCController.sendString(cntrlrOut, timersFilter);
				cntrlrOut.writeInt(periodSize);
				cntrlrOut.writeInt(periodCount);
				SCController.sendLong(cntrlrOut, periodMaxTime);
				SCController.sendString(cntrlrOut, agentsFilter);
				SCController.sendString(cntrlrOut, iterationsFilter);
				cntrlrOut.writeInt(showEmptyTimers ? 1 : 0);
				cntrlrOut.writeInt(showNames ? 1 : 0);
				
				int queryId = SCController.receiveSuccessInt(cntrlrIn, "Create Query");
				
				logger.log(methodDesc(methodDesc, ".createQuery"), "Query[" + queryId + "] created");
				
				return queryId;
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".createPeriodicTimingsQuery() failed", e);
		}
	}
	
	public int createSegmentedSamplesQuery(String methodDesc, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__SEGMENTED_SAMPLES_QUERY__CREATE);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, runGuid);
				SCController.sendString(cntrlrOut, sampledMetricsFilter);
				SCController.sendString(cntrlrOut, sectionsFilter);
				SCController.sendString(cntrlrOut, componentsFilter);
				SCController.sendString(cntrlrOut, segmentsFilter);
				SCController.sendString(cntrlrOut, agentsFilter);
				SCController.sendString(cntrlrOut, iterationsFilter);
				cntrlrOut.writeInt(showEmptyTimers ? 1 : 0);
				cntrlrOut.writeInt(showNames ? 1 : 0);
				
				int queryId = SCController.receiveSuccessInt(cntrlrIn, "Create Query");
				
				logger.log(methodDesc(methodDesc, ".createQuery"), "Query[" + queryId + "] created");
				
				return queryId;
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".createPeriodicSamplesQuery() failed", e);
		}
	}

	public int createPeriodicSamplesQuery(String methodDesc, String runGuid, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		try
		{
			synchronized(this)
			{
				cntrlrOut.writeShort(SCProtocol.SNP__PERIODIC_SAMPLES_QUERY__CREATE);
				cntrlrOut.writeInt(snapshotConnectionId);
				
				SCController.sendString(cntrlrOut, runGuid);
				SCController.sendString(cntrlrOut, sampledMetricsFilter);
				SCController.sendString(cntrlrOut, sectionsFilter);
				SCController.sendString(cntrlrOut, componentsFilter);
				cntrlrOut.writeInt(periodSize);
				cntrlrOut.writeInt(periodCount);
				SCController.sendLong(cntrlrOut, periodMaxTime);
				SCController.sendString(cntrlrOut, agentsFilter);
				SCController.sendString(cntrlrOut, iterationsFilter);
				cntrlrOut.writeInt(showEmptyTimers ? 1 : 0);
				cntrlrOut.writeInt(showNames ? 1 : 0);
				
				int queryId = SCController.receiveSuccessInt(cntrlrIn, "Create Query");
				
				logger.log(methodDesc(methodDesc, ".createQuery"), "Query[" + queryId + "] created");
				
				return queryId;
			}
		}
		catch (Exception e)
		{
			throw getSCException(getClass().getSimpleName() + ".createPeriodicSamplesQuery() failed", e);
		}
	}
	
    public void finalise(String methodDesc) throws SCException
	{
		SCException exc = null;
		
		finished = true;	// Signal updater thread to finish
		
		if (updater != null)
		{
			try{updater.join();}catch (InterruptedException e){}	// Wait for updater thread to finish
			updater = null;
		}

		synchronized(this)
		{
    		if (cntrlrOut != null && cntrlrIn != null && cntrlrSocket != null && !cntrlrSocket.isClosed())
    		{
    			try
    			{
					cntrlrOut.writeShort(SCProtocol.SNP__DISCONNECT);
					cntrlrOut.writeInt(snapshotConnectionId);
					
					SCController.receiveSuccess(cntrlrIn, "Disconnect Snapshot");
					
					cntrlrOut.writeShort(SCProtocol.SC__DISCONNECT);
				}
				catch (Exception e)
				{
					exc = getSCException(getClass().getSimpleName() + ".finalise failed", e);
				}
				
				try{cntrlrIn.close();cntrlrIn=null;}catch(Throwable ignore){}
				try{cntrlrOut.close();cntrlrOut=null;}catch(Throwable ignore){}
				try{cntrlrSocket.close();cntrlrSocket=null;}catch(Throwable ignore){}
    		}
		}
    	
		if (exc != null)
			throw exc;
	}
    
	class BatchSender implements Runnable
	{
		public void run()
		{
			int updatePeriod = 2000;
			int littleSleep = 200;
			long time;
			
			while (!finished)
			{
				try
				{
					for (int j=0; j<batches.length; j++)
						batches[j].flush();
					
					time = 0L;
					while(time < updatePeriod && !finished)
					{
						Thread.sleep(littleSleep);
						time += littleSleep;
					}
				}
				catch (Exception e)
				{
					logger.warning(null, "Unexpected " + e.getClass().getSimpleName(), e);
				}
			}
		}
	}
	
	class Batch
	{
		public int type;
		public StringBuffer buffer;
		
		public Batch(int type)
		{
			this.type = type;
			buffer = new StringBuffer();
		}
		
		public void flush() throws IOException, SCException
		{
			synchronized(SnapshotSTPPDB.this)
			{
				if (buffer.length() > 0)
				{
					byte [] bytes = ZIP_BATCH ? Utilities.gzipString(buffer.toString()) : buffer.toString().getBytes();
				
					//logger.warning(getClass().getSimpleName() + "_" + STPPDB.batchDescs[type], "Flushing " + dataBytes.length + " bytes");
					
					buffer = new StringBuffer();
					
					cntrlrOut.writeShort(SCProtocol.SNP__BATCH);
					cntrlrOut.writeInt(snapshotConnectionId);
					cntrlrOut.writeInt(type);
					cntrlrOut.writeLong(bytes.length);
					cntrlrOut.write(bytes);
					
					SCController.receiveSuccess(cntrlrIn, "Send " + STPPDB.batchDescs[type] + " Batch");
				}
			}
		}
	}
}
