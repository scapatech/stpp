package com.scapatech.controller;

import java.io.IOException;
import java.util.Hashtable;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.logger.Logger;

public class SCTasks
{
	Hashtable<Integer, SCTaskEditor> taskEditors = new Hashtable<Integer, SCTaskEditor>();
	
	Hashtable<Integer, SCTaskMediation> taskMediations = new Hashtable<Integer, SCTaskMediation>();
	
	public boolean processRequest(String methodDesc, SCConnection conn, short request) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(request < SCProtocol.TSK__CREATE || request > SCProtocol.MED__TIMER_STOP)))
		{
			methodDesc += "::" + SCTasks.class.getSimpleName();
			
			switch (request)
			{
				case SCProtocol.TSK__CREATE:
					SCController.returnInt(conn.out, createTask(methodDesc, conn.controller, SCController.receiveString(conn.in), false));
					break;
		
				case SCProtocol.TSK__CREATE_EMPTY:
					SCController.returnInt(conn.out, createTask(methodDesc, conn.controller, SCController.receiveString(conn.in), true));
					break;

				case SCProtocol.TSK__DESTROY:
					destroyTask(methodDesc, conn.controller, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.TSK__GET_CONNECTOR:
					SCController.returnString(conn.out, getTaskConnector(methodDesc, conn.controller, conn.in.readInt()));
					break;
					
				case SCProtocol.TSK__GET_BEHAVIOUR:
					SCController.returnString(conn.out, getTaskBehaviour(methodDesc, conn.controller, conn.in.readInt()));
					break;
					
				case SCProtocol.TSK__MEDIATE:
					mediate(methodDesc, conn, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.TSK__MEDIATOR_PARAM_ADD:
					addMediatorParameter(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.TSK__MEDIATOR_PARAM_REPLACE:
					replaceMediatorParameter(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.TSK__MEDIATOR_PARAM_REMOVE:
					removeMediatorParameter(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.TSK__MEDIATOR_PARAM_REMOVE_ALL:
					removeAllMediatorParameters(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.TSK__MEDIATOR_PARAMS_RESET:
					resetMediatorParameters(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.TSK__MEDIATOR_PARAMS_GET_COUNT:
					SCController.returnInt(conn.out, getMediatorParametersCount(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.TSK__MEDIATOR_PARAMS_GET_INDEX:
					SCController.returnString(conn.out, getMediatorParameter(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in), conn.in.readInt()));
					break;
					
				case SCProtocol.TSK__MEDIATOR_PARAMS_IS_DEFAULT:
					SCController.returnInt(conn.out, getMediatorParametersIsDefault(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in)) ? 1 : 0);
					break;
					

				case SCProtocol.MED__CREATE_START:
					SCController.returnInt(conn.out, startMediation(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.MED__DESTROY:
					destroyMediation(methodDesc, conn.controller, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.MED__STOP:
					stopMediation(methodDesc, conn.controller, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.MED__ABORT:
					abortMediation(methodDesc, conn.controller, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.MED__IS_RUNNING:
					SCController.returnInt(conn.out, isMediationRunning(methodDesc, conn.controller, conn.in.readInt()) ? 1 : 0);
					break;

				case SCProtocol.MED__IS_COMPLETED:
					SCController.returnInt(conn.out, isMediationCompleted(methodDesc, conn.controller, conn.in.readInt()) ? 1 : 0);
					break;
					
				case SCProtocol.MED__IS_SUCCESS:
					SCController.returnInt(conn.out, isMediationSuccess(methodDesc, conn.controller, conn.in.readInt()) ? 1 : 0);
					break;

				case SCProtocol.MED__IS_EFFECTIVE:
					SCController.returnInt(conn.out, isMediationEffective(methodDesc, conn.controller, conn.in.readInt()) ? 1 : 0);
					break;

				case SCProtocol.MED__GET_STATUS_MESSAGE_COUNT:
					SCController.returnInt(conn.out, getMediationStatusMessageCount(methodDesc, conn.controller, conn.in.readInt()));
					break;
					
				case SCProtocol.MED__GET_STATUS_MESSAGES:
					SCController.returnString(conn.out, getMediationStatusMessages(methodDesc, conn.controller, conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.MED__TIMER_START:
					startMediationTimer(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.MED__TIMER_STOP:
					stopMediationTimer(methodDesc, conn.controller, conn.in.readInt(), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				default:
					handled = false;
			}
		}
		
		return handled;
	}
	
	public synchronized int createTask(String methodDesc, SCController controller, String seed, boolean empty) throws SCException
	{
		methodDesc += empty ? ".createEmptyTask" : "createTask";
		
		try
		{
			String taskName = "Untitled";
			
			TEMTestComponent c = empty ? TEMTestComponent.emptyTask(seed, taskName) : TEMTestComponent.constructFromTask(seed, taskName);
		
			int taskId = c.hashCode();
			
			taskEditors.put(new Integer(taskId), new SCTaskEditor(c));
			
			controller.getLogger().log(methodDesc, "Task created - New TaskId:[" + taskId + "]");
			
			return taskId;
		}
		catch (Exception e)
		{
			if (empty)
				throw new SCException(SCProtocol.USEAGE_ERR, "Failed to construct empty Task from connector '" + seed + "'", e);
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Failed to construct Task from behaviour '" + seed + "'", e);
		}
	}
	
	public synchronized void destroyTask(String methodDesc, SCController controller, int taskId) throws SCException
	{
		methodDesc += ".destroyTask(" + taskId + ")";
		
		Integer key = new Integer(taskId);
		
		if (taskEditors.containsKey(key))
		{
			taskEditors.remove(key);
			
			controller.getLogger().log(methodDesc, "Destroyed Task");
		}
		else
			controller.getLogger().log(methodDesc, "No such TaskId:[" + taskId + "]");
	}
	
	private SCTaskEditor getTaskEditSession(int key) throws SCException
	{
		if (key > 0 && key <= Integer.MAX_VALUE)
		{
			SCTaskEditor session = taskEditors.get(new Integer(key));
			
			if (session != null)
				return session;
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "No such TaskId:[" + key + "]");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Invalid TaskId:[" + key + "]");
	}
	
	public String getTaskConnector(String methodDesc, SCController controller, int taskId) throws SCException
	{
		methodDesc += ".getTaskConnector(" + taskId + ")";
		
		try
		{
			String connector = getTaskEditSession(taskId).getTask().getApplicationName();
			controller.getLogger().log(methodDesc, "Task Connector:[" + connector + "]");
			return connector;
		}
		catch (TEMInvalidTestException e)
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Failed to retrieve connector name", e);
		}
	}
	
	public String getTaskBehaviour(String methodDesc, SCController controller, int taskId) throws SCException
	{
		methodDesc += ".getBehaviour(" + taskId + ")";
		
		try
		{
			String behaviour = new DocumentHelper().convertDocumentToStringNoDTD(getTaskEditSession(taskId).getTask().getDomElement().getOwnerDocument());
			controller.getLogger().log(methodDesc, "Successfully retrieved behaviour (task xml)");
			return behaviour;
		}
		catch (DocumentHelperException e)
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Failed to retrieve behaviour (task xml)", e);
		}
	}
	
	public void mediate(String methodDesc, SCConnection conn, int taskId, String mediatorId) throws SCException
	{
		methodDesc += ".mediate(" + taskId + ", " + mediatorId + ")";
		
		SCTaskEditor editor = getTaskEditSession(taskId);
		
		try
		{
			if (!conn.getMediatorIsStoppable(methodDesc, editor.getTask().getApplicationName(), mediatorId ))
				editor.mediate(mediatorId);
			else 
				throw new SCException(SCProtocol.USEAGE_ERR, "Mediator '" + mediatorId + "' is 'stoppable', i.e. not guaranteed to self-terminate. Only self-terminating Mediators can be executed this way.");
		}
		catch (TEMInvalidTestException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Mediator '" + mediatorId + "' failed - Failed to get Application (Connector) name from Task editing session.", e);
		}
		
		conn.controller.getLogger().log(methodDesc, "Mediator completed.");
	}

	public void addMediatorParameter(String methodDesc, SCController controller, int taskId, String mediatorId, String parameter) throws SCException
	{
		methodDesc += ".addMediatorParameter(" + taskId + ", " + mediatorId + ")";
		
		getTaskEditSession(taskId).addMediatorParameter(mediatorId, parameter);
		
		controller.getLogger().log(methodDesc, "Added Mediator-Parameter '" + parameter + "'");
	}

	public void replaceMediatorParameter(String methodDesc, SCController controller, int taskId, String mediatorId, String parameter, String replacement) throws SCException
	{
		methodDesc += ".replaceMediatorParameter(" + taskId + ", " + mediatorId + ")";
		
		getTaskEditSession(taskId).replaceMediatorParameter(mediatorId, parameter, replacement);
		
		controller.getLogger().log(methodDesc, "Replaced Mediator-Parameter '" + parameter + "' with '" + replacement + "'");
	}

	public void removeMediatorParameter(String methodDesc, SCController controller, int taskId, String mediatorId, String parameter) throws SCException
	{
		methodDesc += ".removeMediatorParameter(" + taskId + ", " + mediatorId + ")";
		
		getTaskEditSession(taskId).removeMediatorParameter(mediatorId, parameter);
		
		controller.getLogger().log(methodDesc, "Removed Mediator-Parameter '" + parameter + "'");
	}
	
	public void removeAllMediatorParameters(String methodDesc, SCController controller, int taskId, String mediatorId) throws SCException
	{
		methodDesc += ".removeAllMediatorParameters(" + taskId + ", " + mediatorId + ")";
		
		getTaskEditSession(taskId).removeAllMediatorParameters(mediatorId);
		
		controller.getLogger().log(methodDesc, "Removed all Mediator-Parameters");
	}

	public void resetMediatorParameters(String methodDesc, SCController controller, int taskId, String mediatorId) throws SCException
	{
		methodDesc += ".resetMediatorParameters(" + taskId + ", " + mediatorId + ")";
		
		getTaskEditSession(taskId).resetMediatorParameters(mediatorId);
		
		controller.getLogger().log(methodDesc, "Reset Mediator-Parameters to default");
	}
	
	public int getMediatorParametersCount(String methodDesc, SCController controller, int taskId, String mediatorId) throws SCException
	{
		methodDesc += ".getMediatorParametersCount(" + taskId + ", " + mediatorId + ")";
		
		int count = getTaskEditSession(taskId).getMediatorParametersCount(mediatorId);
		
		controller.getLogger().log(methodDesc, "Mediator-Parameters-Count:[" + count + "]");
		
		return count;
	}

	public String getMediatorParameter(String methodDesc, SCController controller, int taskId, String mediatorId, int index) throws SCException
	{
		methodDesc += ".getMediatorParameter(" + taskId + ", " + mediatorId + ", Index:" + index + ")";
		
		String parameter = getTaskEditSession(taskId).getMediatorParameter(mediatorId, index);
		
		controller.getLogger().log(methodDesc, "Mediator-Parameter:[" + parameter + "]");
		
		return parameter;
	}

	public boolean getMediatorParametersIsDefault(String methodDesc, SCController controller, int taskId, String mediatorId) throws SCException
	{
		methodDesc += ".getMediatorParameterIsDefault(" + taskId + ", " + mediatorId + ")";
		
		boolean usingDefault = getTaskEditSession(taskId).isMediatorUsingDefaultParameters(mediatorId);
		
		controller.getLogger().log(methodDesc, "Mediator-Using-Default-Parameter:[" + usingDefault + "]");
		
		return usingDefault;
	}

	public synchronized int startMediation(String methodDesc, SCController controller, int taskId, String mediatorId) throws SCException
	{
		methodDesc += ".startMediation(" + taskId + ")";
		
		SCTaskEditor taskEditSession = getTaskEditSession(taskId);
		
		SCTaskMediation mediation = taskEditSession.startMediator(mediatorId);
		
		int key = mediation.hashCode();
		
		taskMediations.put(new Integer(key), mediation);
		
		controller.getLogger().log(methodDesc, "Task-Mediation(" + mediatorId + "') started - New Task-Mediation Id:[" + key + "]");
		
		return key;
	}
	
	public synchronized void destroyMediation(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".destroyMediation(" + mediationId + ")";
		
		Integer key = new Integer(mediationId);
		
		SCTaskMediation mediation = taskMediations.get(key);
		
		if (mediation != null)
		{
			if (mediation.isComplete())
			{
				taskMediations.remove(key);
			
				controller.getLogger().log(methodDesc, "Task-Mediation destroyed");
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Cannot destroy Task-Mediation because it is still running. Abort or stop it before attempting to destroy it.");
		}
		else
			controller.getLogger().warning(methodDesc, "No such Task-Mediation - Already destroyed?");
	}	
	
	public void stopMediation(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".stopMediation(" + mediationId + ")";
		
		getMediation(mediationId).stop();
		
		controller.getLogger().log(methodDesc, "Task-Mediation stopped");
	}
	
	public void abortMediation(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".abortMediation(" + mediationId + ")";
		
		getMediation(mediationId).abort();
		
		controller.getLogger().log(methodDesc, "Task-Mediation aborted");
	}

	public boolean isMediationRunning(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".isMediationRunning(" + mediationId + ")";
		
		boolean mediationRunning = getMediation(mediationId).isRunning();
		
		controller.getLogger().log(methodDesc, "Task-Mediation is " + (mediationRunning ? "still " : "no longer ") + "running");
		
		return mediationRunning;
	}

	public boolean isMediationCompleted(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".isMediationCompleted(" + mediationId + ")";
		
		boolean mediationCompleted = getMediation(mediationId).isComplete();
		
		controller.getLogger().log(methodDesc, "Task-Mediation has " + (mediationCompleted ? "" : "not yet ") + "completed");
		
		return mediationCompleted;
	}
	
	public boolean isMediationSuccess(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".isMediationSuccess(" + mediationId + ")";
		
		boolean mediationSucceeded = getMediation(mediationId).succeeded();
		
		controller.getLogger().log(methodDesc, "Task-Mediation was " + (mediationSucceeded ? "" : "not ") + "successfull");
		
		return mediationSucceeded;
	}

	public boolean isMediationEffective(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".isMediationEffective(" + mediationId + ")";
		
		boolean mediationEffective = getMediation(mediationId).effective();
		
		controller.getLogger().log(methodDesc, "Task-Mediation was " + (mediationEffective ? "effective (task has been modified)" : "not effective (task has not been modified)"));
		
		return mediationEffective;
	}

	public int getMediationStatusMessageCount(String methodDesc, SCController controller, int mediationId) throws SCException
	{
		methodDesc += ".getMediationStatusMessageCount(" + mediationId + ")";
		
		int msgCount = getMediation(mediationId).getStatusMessageCount();
		
		controller.getLogger().log(methodDesc, "Task-Mediation-Status-Message-Count is " + msgCount);
		
		return msgCount;
	}
	
	public String getMediationStatusMessages(String methodDesc, SCController controller, int mediationId, int startIndex, int count) throws SCException
	{
		methodDesc += ".getMediationStatusMessages(" + mediationId + ", Start:" + startIndex + ", Count:" + count + ")";
		
		String statusMessages = getMediation(mediationId).getStatusMessages(startIndex, count);
		
		if (controller.getLogger().getLogLevel() >= Logger.INFO)
			controller.getLogger().log(methodDesc, "Task-Mediation-Status-Messages is '" + statusMessages + "'");
		
		return statusMessages;
	}

	public void startMediationTimer(String methodDesc, SCController controller, int mediationId, String timerName) throws SCException
	{
		methodDesc += ".startMediationTimer(" + mediationId + ", '" + timerName + "')";
		
		getMediation(mediationId).startTimer(timerName);
		
		controller.getLogger().log(methodDesc, "Task-Mediation-Timer '" + timerName + "' started");
	}
	
	public void stopMediationTimer(String methodDesc, SCController controller, int mediationId, String timerName) throws SCException
	{
		methodDesc += ".stopMediationTimer(" + mediationId + ", '" + timerName + "')";
		
		getMediation(mediationId).stopTimer(timerName);
		
		controller.getLogger().log(methodDesc, "Task-Mediation-Timer '" + timerName + "' stopped");
	}
	
	private SCTaskMediation getMediation(int key) throws SCException
	{
		if (key > 0 && key <= Integer.MAX_VALUE)
		{
			SCTaskMediation mediation = taskMediations.get(new Integer(key));
			
			if (mediation != null)
				return mediation;
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "No such Task-Mediation Id:[" + key + "]");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Invalid Task-Mediation Id:[" + key + "]");
	}
}
