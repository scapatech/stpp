package com.scapatech.controller.scapa5model;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;

public class Scapa5Test
{
	public static final String CLIENT_CREATE_CALL							= "ScapaAPIClientCreate";
	public static final String CLIENT_LOGGING_CALL							= "ScapaAPIClientLogging";
	public static final String CONTROLLER_CONNECT_CALL						= "ControllerConnect";
	public static final String CONTROLLER_AUTO_CONNECT_CALL					= "ControllerAutoConnect";
	public static final String TEST_CONTROLLER_CREATE_CALL					= "TestControllerCreate";
	public static final String PERFMON_TESTCONTROLLER_START_CALL			= "PerfmonTestControllerStart";
	public static final String TEST_CONTROLLER_SET_ENGINE_DISTRIBUTION_CALL	= "TestControllerConfigureSetEngineDistribution";
	public static final String TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH	= "TestControllerConfigureSetResultsDatabasePath";
	public static final String TEST_CONTROLLER_SET_TEST_NAME				= "TestControllerConfigureSetTestName";
	public static final String TEST_CONTROLLER_SET_SNAPSHOT					= "TestControllerConfigureSetSnapshot";
	public static final String TEST_CONTROLLER_SET_TEST						= "TestControllerConfigureSetTest";
	public static final String TEST_CONTROLLER_SET_PARENT_RUNGUID			= "TestControllerConfigureSetParentRunGuid";
	public static final String TEST_CONTROLLER_START_TEST_CALL				= "TestControllerStartTest";
	public static final String TEST_CONTROLLER_WAIT_FOR_INITIALISATION_CALL	= "TestControllerWaitForInitialisation";
	public static final String TEST_CONTROLLER_STOP_TEST_CALL				= "TestControllerStopTest";
	public static final String TEST_CONTROLLER_WAIT_FOR_FINALISATION_CALL	= "TestControllerWaitForFinalisation";	
	public static final String TEST_CONTROLLER_DESTROY_CALL					= "TestControllerDestroy";
	public static final String CONTROLLER_DISCONNECT_CALL					= "ControllerDisconnect";
	public static final String CLIENT_DESTROY_CALL							= "ScapaAPIClientDestroy";
	
	static ArrayList<String>scapaPapiProcedureNames = new ArrayList<String>();
	static ArrayList<String>forbiddenDuplicates = new ArrayList<String>();
	static
	{
		scapaPapiProcedureNames.add(CLIENT_CREATE_CALL);
		scapaPapiProcedureNames.add(CLIENT_LOGGING_CALL);
		scapaPapiProcedureNames.add(CONTROLLER_CONNECT_CALL);
		scapaPapiProcedureNames.add(CONTROLLER_AUTO_CONNECT_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_CREATE_CALL);
		scapaPapiProcedureNames.add(PERFMON_TESTCONTROLLER_START_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_SET_ENGINE_DISTRIBUTION_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_SET_TEST_NAME);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_SET_SNAPSHOT);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_SET_TEST);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_SET_PARENT_RUNGUID);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_START_TEST_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_WAIT_FOR_INITIALISATION_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_STOP_TEST_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_WAIT_FOR_FINALISATION_CALL);
		scapaPapiProcedureNames.add(TEST_CONTROLLER_DESTROY_CALL);
		scapaPapiProcedureNames.add(CONTROLLER_DISCONNECT_CALL);
		scapaPapiProcedureNames.add(CLIENT_DESTROY_CALL);
		
		forbiddenDuplicates.add(CLIENT_CREATE_CALL);
		forbiddenDuplicates.add(CONTROLLER_CONNECT_CALL);
		forbiddenDuplicates.add(CONTROLLER_AUTO_CONNECT_CALL);
		forbiddenDuplicates.add(CONTROLLER_DISCONNECT_CALL);
		forbiddenDuplicates.add(CLIENT_DESTROY_CALL);
	}

	protected TEMTestComponent scapaPapiComponent;
	
	protected Hashtable<String, TEMApiCall> calls;
	
	protected ArrayList<Scapa5TestComponent> components = new ArrayList<Scapa5TestComponent>();
	
	transient protected int activeHandle = 0;
	
	protected String startupCall = CLIENT_CREATE_CALL;
	
	protected String connectCall = CONTROLLER_AUTO_CONNECT_CALL;
	
	// We currently allow only one ClientHandle and only one ControllerHandle, i.e. only one Controller connection.
	TEMParameter scapaAPIClientHandle, scapaControllerHandle;
	
	ArrayList<TEMParameter> testControllerHandles = new ArrayList<TEMParameter>();
	
	protected Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>> unhandledPreceders;
	protected Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>> unhandledFollowers;
	
	TEMWait theWait;
	
	public Scapa5Test(){}
	
	public Scapa5Test(TEMTestComponent testComponent) throws TEMInvalidTestException
	{
		setTestComponent(testComponent);
	}

	public void setTestComponent(TEMTestComponent testComponent) throws TEMInvalidTestException
	{
		this.scapaPapiComponent = testComponent;
		
		initialise();
	}
	
	public void initialise() throws TEMInvalidTestException
	{
		calls = new Hashtable<String, TEMApiCall>();
		
		unhandledPreceders = new Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>>();
		unhandledFollowers = new Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>>();
		
		if (!scapaPapiComponent.isEmpty())
			openTask();
	}
	
	public TEMTestComponent getScapaPapiTestComponent()
	{
		return scapaPapiComponent;
	}
	
	public Scapa5TestComponent getComponent(int index)
	{
		return components.get(index);
	}
	
	public Scapa5TestComponent getComponent(String name)
	{
		for (int i=0; i<components.size(); i++)
		{
			try
			{
				if (getComponent(i).getName().equals(name))
					return getComponent(i);
			}
			catch (Exception e)
			{
				//e.printStackTrace();
			}
		}
		
		return null;
	}
	
	public String getControllerHost() throws TEMInvalidTestException
	{
		if (connectCall.equals(CONTROLLER_CONNECT_CALL))
			return getDataValue(getData(CONTROLLER_CONNECT_CALL, 2));
		else
			return "localhost";
	}
	
	public void setControllerHost(String hostName) throws TEMInvalidTestException
	{
		if (connectCall.equals(CONTROLLER_CONNECT_CALL))
			setDataValue(getData(CONTROLLER_CONNECT_CALL, 2), hostName);
	}
	
	public int getControllerPort() throws TEMInvalidTestException
	{
		if (connectCall.equals(CONTROLLER_CONNECT_CALL))
			return getDataValueInt(getData(CONTROLLER_CONNECT_CALL, 3));
		else
			return SCProtocol.SC_DEFAULT_PORT;
	}
	
	public void setControllerPort(int portNumber) throws TEMInvalidTestException
	{
		if (connectCall.equals(CONTROLLER_CONNECT_CALL))
			setDataValueInt(getData(CONTROLLER_CONNECT_CALL, 3), portNumber);
	}
	
	public String getResultsFilePath() throws TEMInvalidTestException
	{
		return getCall(TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH) != null ? getDataValue(getData(TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH, 2)) : null;
	}
	
	public void setResultsFilePath(String path) throws TEMInvalidTestException
	{
		if (getCall(TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH) == null)
		{
			TEMApiCall startTestCall = getCall(TEST_CONTROLLER_START_TEST_CALL);
			
			if (startTestCall != null)
			{
				calls.put(TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH, insertCall(startTestCall, TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH,  getScapaAPIClientParameter(), getTestControllerParameter(), null));

				((TEMData)getCall(TEST_CONTROLLER_SET_RESULTS_DATABASE_PATH).getDatas().get(2)).getIn().setValue(path);
			}
		}
	}
	
	protected void createTask() throws TEMInvalidTestException
	{
		scapaPapiComponent.clear();
		
		TEMDeclareSection declare = scapaPapiComponent.getDeclare();
		
		//ExecuteSection ini = testComponent.getExecute().getSections()[Execute.INITIALISE];
		TEMExecuteSection exe = scapaPapiComponent.getExecute().getSections()[TEMExecute.EXECUTE];
		//ExecuteSection fin = testComponent.getExecute().getSections()[Execute.FINALISE];
		
		scapaAPIClientHandle = new TEMParameter(declare, "P_ScapaApiClient", "SCAPAAPI_CLIENT", getFreshHandleValue());
		scapaAPIClientHandle.setVariable(true);
		scapaAPIClientHandle.setSampledIntent(TEMSampled.OUT);
		declare.addParameter(scapaAPIClientHandle);
		
		scapaControllerHandle = new TEMParameter(declare, "P_ScapaController", "SCAPA_CONTROLLER", getFreshHandleValue());
		scapaControllerHandle.setVariable(true);
		scapaControllerHandle.setSampledIntent(TEMSampled.OUT);
		declare.addParameter(scapaControllerHandle);

		TEMParameter testControllerHandle = new TEMParameter(declare, "P_TestController", "TEST_CONTROLLER", getFreshHandleValue());
		testControllerHandles.add(testControllerHandle);
		testControllerHandle.setVariable(true);
		testControllerHandle.setSampledIntent(TEMSampled.OUT);
		declare.addParameter(testControllerHandle);

		startupCall = CLIENT_CREATE_CALL;
		
		calls.put(startupCall, createCall(exe, startupCall, scapaAPIClientHandle, null, null));
		
		calls.put(CLIENT_LOGGING_CALL, createCall(exe, CLIENT_LOGGING_CALL, scapaAPIClientHandle, null, null));
		ArrayList<?> args = calls.get(CLIENT_LOGGING_CALL).getDatas();
		((TEMData)args.get(1)).getIn().setValue("1");
		((TEMData)args.get(2)).getIn().setValue("true");
		((TEMData)args.get(3)).getIn().setValue("false");
		((TEMData)args.get(4)).getIn().setValue("false");
		((TEMData)args.get(5)).getIn().setValue("false");
		((TEMData)args.get(6)).getIn().setValue("false");
		
		
		TEMGroup distributionGroup = new TEMGroup(declare, "Distribution");
		declare.addGroup(distributionGroup);
		distributionGroup.setPicker(TEMGroup.NONE);
		//TEMParameter controllerName = new TEMParameter(distributionGroup, "P_ScapaControllerHost", "string", "localhost");
		//TEMParameter controllerPort = new TEMParameter(distributionGroup, "P_ScapaControllerPort", "int", "" + SCProtocol.SC_DEFAULT_PORT);
		TEMParameter engineDistribution = new TEMParameter(distributionGroup, "Engine_Distribution", "SCAPA_CLIENT_HOSTS", "localhost");
		//distributionGroup.addParameter(controllerName);
		//distributionGroup.addParameter(controllerPort);
		distributionGroup.addParameter(engineDistribution);
		
		connectCall = CONTROLLER_AUTO_CONNECT_CALL;
		calls.put(connectCall, createCall(exe, connectCall, scapaAPIClientHandle, scapaControllerHandle, null));
		
		//calls.put(CONTROLLER_CONNECT_CALL, createCall(exe, CONTROLLER_CONNECT_CALL, scapaAPIClientHandle, scapaControllerHandle, null));
		//args = calls.get(CONTROLLER_CONNECT_CALL).getDatas();
		//((TEMData)args.get(2)).setParameter(controllerName);
		//((TEMData)args.get(3)).setParameter(controllerPort);
		
		calls.put(TEST_CONTROLLER_CREATE_CALL, createCall(exe, TEST_CONTROLLER_CREATE_CALL, scapaAPIClientHandle, scapaControllerHandle, testControllerHandle));
		
		calls.put(TEST_CONTROLLER_SET_ENGINE_DISTRIBUTION_CALL, createCall(exe, TEST_CONTROLLER_SET_ENGINE_DISTRIBUTION_CALL, scapaAPIClientHandle, testControllerHandle, null));
		args = calls.get(TEST_CONTROLLER_SET_ENGINE_DISTRIBUTION_CALL).getDatas();
		((TEMData)args.get(2)).setParameter(engineDistribution);
		
		calls.put(TEST_CONTROLLER_START_TEST_CALL, createCall(exe, TEST_CONTROLLER_START_TEST_CALL, scapaAPIClientHandle, testControllerHandle, null));
		calls.put(TEST_CONTROLLER_WAIT_FOR_INITIALISATION_CALL, createCall(exe, TEST_CONTROLLER_WAIT_FOR_INITIALISATION_CALL, scapaAPIClientHandle, testControllerHandle, null));
		
		theWait = new TEMWait(exe);
		theWait.setDuration(10000);
		exe.addChild(theWait);
		
		calls.put(TEST_CONTROLLER_STOP_TEST_CALL, createCall(exe, TEST_CONTROLLER_STOP_TEST_CALL, scapaAPIClientHandle, testControllerHandle, null));
		calls.put(TEST_CONTROLLER_WAIT_FOR_FINALISATION_CALL, createCall(exe, TEST_CONTROLLER_WAIT_FOR_FINALISATION_CALL, scapaAPIClientHandle, testControllerHandle, null));
		calls.put(TEST_CONTROLLER_DESTROY_CALL, createCall(exe, TEST_CONTROLLER_DESTROY_CALL, scapaAPIClientHandle, testControllerHandle, null));
		calls.put(CONTROLLER_DISCONNECT_CALL, createCall(exe, CONTROLLER_DISCONNECT_CALL, scapaAPIClientHandle, scapaControllerHandle, null));
		calls.put(CLIENT_DESTROY_CALL, createCall(exe, CLIENT_DESTROY_CALL, scapaAPIClientHandle, null, null));
	}
	
	boolean componentCreate(TEMApiCall call)
	{
		try
		{
			components.add(createComponent(call));
			return true;
		}
		catch (TEMInvalidTestException e)
		{
			//e.printStackTrace();
			return false;
		}
	}
	
	public void componentCreate(String name, String description, String task, boolean embedded, String template) throws TEMInvalidTestException
	{
		if (scapaPapiComponent.isEmpty())
			createTask();

		components.add(createComponent(name, description, task, embedded, template));
	}
	
	protected Scapa5TestComponent createComponent(TEMApiCall call) throws TEMInvalidTestException
	{
		return new Scapa5TestComponent(this, call); 
	}
	
	protected Scapa5TestComponent createComponent(String name, String description, String task, boolean embedded, String template) throws TEMInvalidTestException
	{
		return new Scapa5TestComponent(this, name, description, task, embedded, template); 
	}
	
	public void removeComponent(Scapa5TestComponent component) throws TEMInvalidTestException
	{
		component.removeCalls();
		components.remove(component);
	}
	
	protected TEMApiCall createComponentRuntimeCall(String name, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		if (theWait != null)
			return insertCall(theWait, name, thinClientHandle, p1, p2);
		else
			throw new TEMInvalidTestException("Cannot create " + name + " call. Ensure the Task contains a Wait after a TestControllerStartTest call.");

	}

	protected TEMApiCall createComponentConfigurationCall(String name, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		TEMApiCall startTestCall = calls.get(TEST_CONTROLLER_START_TEST_CALL);
		
		if (startTestCall != null)
			return insertCall(calls.get(TEST_CONTROLLER_START_TEST_CALL), name, thinClientHandle, p1, p2);
		else
			throw new TEMInvalidTestException("Cannot create " + name + " call. Ensure the Task contains a correctly configured TestControllerStartTest call.");
	}
	
	protected TEMApiCall insertCall(TEMExecuteChild before, String name, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		TEMApiCall call = new TEMApiCall(before.getParent(), name);
		
		((TEMExecuteSection)before.getParent()).insertChild(call, before);
		
		parameteriseCall(call, thinClientHandle, p1, p2);
		
		return call;
	}
	
	protected TEMApiCall createCall(TEMExecuteSection parent, String name, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		TEMApiCall call = new TEMApiCall(parent, name);
		parent.addChild(call);
		
		parameteriseCall(call, thinClientHandle, p1, p2);

		return call;
	}
	
	void parameteriseCall(TEMApiCall call, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		((TEMData)call.getDatas().get(0)).setParameter(thinClientHandle);
		
		if (p1 != null)
			((TEMData)call.getDatas().get(1)).setParameter(p1);
			
		if (p2 != null)
			((TEMData)call.getDatas().get(2)).setParameter(p2);
	}
	
	public Hashtable<String, TEMApiCall> getCalls()
	{
		return calls;
	}
	
	public TEMApiCall getCall(String name)
	{
		return calls.get(name);
	}
	
	protected TEMParameter getScapaAPIClientParameter()
	{
		return scapaAPIClientHandle;
	}
	
	protected TEMParameter getScapaControllerParameter()
	{
		return scapaControllerHandle;
	}
	
	protected TEMParameter getTestControllerParameter()
	{
		return testControllerHandles.size() > 0 ? testControllerHandles.get(0) : null;
	}

	protected boolean openTask() throws TEMInvalidTestException
	{
		ArrayList<?> executeKids = scapaPapiComponent.getExecute().getAllChildren();
		
		TEMParameter scapaApiClientHandleParameter = null;
		
		ArrayList<TEMExecuteChild> unhandled = new ArrayList<TEMExecuteChild>();
		
		TEMExecuteSection currentSection = null;
		
		TEMApiCall lastHandledCall = null;
		
		for (int i=0; i<executeKids.size(); i++)
		{
			boolean handled = false;
			
			TEMExecuteChild kid = (TEMExecuteChild)executeKids.get(i);
			
			boolean newSection = currentSection == null || currentSection != kid.getParent(); 
			currentSection = (TEMExecuteSection)kid.getParent();
			
			if (newSection && unhandled.size() > 0 && lastHandledCall != null)
			{
				ArrayList<TEMExecuteChild> tmp = new ArrayList<TEMExecuteChild>();
				tmp.addAll(unhandled);
				
				unhandledFollowers.put(lastHandledCall, tmp);
				
				unhandled = new ArrayList<TEMExecuteChild>();
			}
			
			if (kid instanceof TEMApiCall)
			{
				TEMApiCall call = (TEMApiCall)kid;
				String name = call.getProcedure();
				
				if (scapaPapiProcedureNames.contains(name))
				{
					if (!forbiddenDuplicates.contains(name) || calls.get(name) == null)
					{
						TEMParameter scapaApiClientHandle = ((TEMData)call.getDatas().get(0)).getParameter();
						
						if (scapaApiClientHandle != null)
						{
							if (calls.size() == 0)
							{
								if (name.equals(CLIENT_CREATE_CALL))
									scapaApiClientHandleParameter = scapaApiClientHandle;
								else
									throw new TEMInvalidTestException("Testbench call sequence starts with '" + call + "', but should start with '" + CLIENT_CREATE_CALL + "' call.");
							}
							else if (scapaApiClientHandle != scapaApiClientHandleParameter)
								throw new TEMInvalidTestException("Testbench call '" + name + "' does not have its '" + scapaPapiComponent.getConnector().getArgumentDescription(name, 0) + "' argument parameterised with the same parameter as the corresponding '" + scapaPapiComponent.getConnector().getArgumentDescription(startupCall, 0) + "' argument in call '" + startupCall + "'.");

							sequenceCheck(call);
							
							calls.put(call.getProcedure(), call);
							
							if (name.equals(CLIENT_CREATE_CALL))
							{
								startupCall = call.getProcedure();
								scapaAPIClientHandle = ((TEMData)call.getDatas().get(0)).getParameter();
							}
							else if (name.equals(CONTROLLER_CONNECT_CALL) || name.equals(CONTROLLER_AUTO_CONNECT_CALL))
							{
								connectCall = call.getProcedure();
								scapaControllerHandle = ((TEMData)call.getDatas().get(1)).getParameter();
							}
							else if (name.equals(TEST_CONTROLLER_CREATE_CALL))
							{
								//testControllerHandle = ((TEMData)call.getDatas().get(2)).getParameter();
								testControllerHandles.add(((TEMData)call.getDatas().get(2)).getParameter());
							}
							else if (name.equals(TEST_CONTROLLER_STOP_TEST_CALL))
							{
								//if (theWait == null)
								//	throw new TEMInvalidTestException("No Wait found between " + TEST_CONTROLLER_START_TEST_CALL + " and " + TEST_CONTROLLER_STOP_TEST_CALL);
							}
							
							handled = true;
							lastHandledCall = call;
							
							if (unhandled.size() > 0)
							{
								ArrayList<TEMExecuteChild> tmp = new ArrayList<TEMExecuteChild>();
								tmp.addAll(unhandled);
								
								unhandledPreceders.put(call, tmp);
								
								unhandled = new ArrayList<TEMExecuteChild>();
							}
						}
						else
							throw new TEMInvalidTestException("Testbench call '" + name + "' does not have its '" + scapaPapiComponent.getConnector().getArgumentDescription(name, 0) + "' argument parameterised.");
					}
					else
						throw new TEMInvalidTestException("Found multiple '" + name + "' calls in Testbench call sequence.");
				}
				else
				{
					for (int j=0; j<components.size() && !handled; j++)
						try
						{
							getComponent(j).open((TEMApiCall)kid);
							handled = true;
						}
						catch (TEMInvalidTestException ignore){}
						
					if (!handled)
						handled = componentCreate((TEMApiCall)kid);
				}
			}
			else if (kid instanceof TEMWait)
			{
				if (theWait == null)
					if (calls.get(TEST_CONTROLLER_START_TEST_CALL) != null)
						theWait = (TEMWait)kid;
			}
			
			if (!handled)
				unhandled.add(kid);
		}
		
		if (unhandled.size() > 0 && lastHandledCall != null)
		{
			ArrayList<TEMExecuteChild> tmp = new ArrayList<TEMExecuteChild>();
			tmp.addAll(unhandled);
			
			unhandledFollowers.put(lastHandledCall, tmp);
		}
		
		finalTaskCheck();
		
		return true;
	}
	
	void finalTaskCheck() throws TEMInvalidTestException
	{
		String [] requiredCalls = new String[]{startupCall, connectCall, CONTROLLER_DISCONNECT_CALL, CLIENT_DESTROY_CALL};
		
		for (int i=0; i<requiredCalls.length; i++)
			if (calls.get(requiredCalls[i]) == null)
				throw new TEMInvalidTestException("Testbench call sequence must contain a '" + requiredCalls[i] + "' call.");
	}
	
	void sequenceCheck(TEMApiCall call) throws TEMInvalidTestException
	{
		String name = call.getProcedure();
		
		if (name.equals(CLIENT_CREATE_CALL))
		{
			if (calls.size() > 0)
				throw new TEMInvalidTestException("Testbench call sequence must start with '" + CLIENT_CREATE_CALL + "'.");
		}
		else
		{
			requires(name, startupCall);
			
			if (name.equals(CLIENT_DESTROY_CALL))
			{
				initialises(call, startupCall);
			}
			else
			{
				invalidatedBy(name, CLIENT_DESTROY_CALL);
				
				if (name.equals(connectCall))
				{
					cohabits(call, startupCall);
					
					invalidatedBy(name, CONTROLLER_DISCONNECT_CALL);
				}
				else if (name.equals(CONTROLLER_DISCONNECT_CALL))
				{
					initialises(call, connectCall);
				}

				/*
				if (name.equals(WEBSERVER_CALL) || name.equals(RECOVERY_CALL) || name.equals(PRECONNECT_CALL) || name.equals(MANUAL_CALL))
				{
					cohabits(call, startupCall);
					
					invalidatedBy(name, INITIALIZE_CALL);

					invalidatedBy(name, SCRIPT_CALL);
				}
				else if (name.equals(SCRIPT_CALL))
				{
					cohabits(call, startupCall);
					
					invalidatedBy(name, INITIALIZE_CALL);
				}
				else if (name.equals(INITIALIZE_CALL))
				{
					cohabits(call, startupCall);
					
					invalidatedBy(name, START_CALL);
				}
				else
				{
					if (name.equals(START_CALL))
					{
						requires(name, INITIALIZE_CALL);
					}
					else
					{
						requires(name, START_CALL);
						
						if (name.equals(FINISH_CALL))
						{
							initialises(call, START_CALL);
						}
						else
						{
							invalidatedBy(name, FINISH_CALL);
						}
					}
				}
				*/
			}
		}
	}
	
	void requires(String call, String required) throws TEMInvalidTestException
	{
		if (calls.get(required) == null)
			throw new TEMInvalidTestException("Testbench call '" + call + "' must be preceded by a '" + required + "' call.");
	}
	
	void invalidatedBy(String call, String invalidator) throws TEMInvalidTestException
	{
		if (calls.get(invalidator) != null)
			throw new TEMInvalidTestException("Testbench call '" + call + "' cannot follow a '" + invalidator + "' call.");
	}
	
	void cohabits(TEMApiCall call, String cohabitor) throws TEMInvalidTestException
	{
		requires(call.getProcedure(), cohabitor);
		
		if (call.getParent() != calls.get(cohabitor).getParent())
			throw new TEMInvalidTestException("Testbench call '" + call.getProcedure() + "' must be in the same test section (initialisation, main-loop, or finalisation) as its assocated '" + cohabitor + "' call.");
	}

	void initialises(TEMApiCall call, String initialisor) throws TEMInvalidTestException
	{
		try
		{
			cohabits(call, initialisor);
		}
		catch(TEMInvalidTestException e)
		{
			if (!(call.getParent() == call.getExecute().getSections()[TEMExecute.FINALISE] && calls.get(initialisor).getParent() == call.getExecute().getSections()[TEMExecute.INITIALISE]))
			{
				if (call.getParent() == call.getExecute().getSections()[TEMExecute.FINALISE])
					throw new TEMInvalidTestException("Testbench call '" + initialisor + "' must be in the initialisation section of the test if its associated '" + call.getProcedure() + "' call is in the finalisation section.");
				else
					throw new TEMInvalidTestException("Testbench call '" + call.getProcedure() + "' must be in the finalisation section of the test if its associated '" + initialisor + "' call is in the initalisation section.");
			}
		}
	}
	
	public ArrayList<Scapa5TestComponent> getModalities()
	{
		return components;
	}
	
	public ArrayList<String> getModalityNames() throws TEMInvalidTestException
	{
		ArrayList<String> names = new ArrayList<String>();
		
		for (int i=0; i<components.size(); i++)
			names.add(getComponent(i).getName());
		
		return names;
	}
	
	public ArrayList<String> getPlaceholderNames() throws TEMInvalidTestException
	{
		ArrayList<String> names = new ArrayList<String>();
		
		for (int i=0; i<components.size(); i++)
			if (getComponent(i).getTaskString().equals(""))
				names.add(getComponent(i).getName());
		
		return names;
	}
	
	protected synchronized String getFreshHandleValue()
	{
		return pad(Integer.toHexString(activeHandle++), 8);
	}
	
	private String pad(String str, int len)
	{
		if (str != null)
			for(int i=str.length(); i<len; i++)
				str = "0" + str;
		
		return str;
	}
	
	TEMData getData(TEMApiCall call, int arg)
	{
		return (TEMData)call.getDatas().get(arg);
	}
	
	public TEMData getData(String callName, int arg)
	{
		TEMApiCall call = getCall(callName);
		
		if (call != null)
			return getData(call, arg);
		
		return null;
	}
	
	String getPName(String stdProperty)
	{
		return "P_" + stdProperty;
	}
	
	protected static String getDataValue(TEMData data) throws TEMInvalidTestException
	{
		if (data != null)
			return data.getIn().getUnfragmentedVariantValue(data.getTest().getDeclareNavigationIndex(data.getUsecase()));
		else
			throw new TEMInvalidTestException(Scapa5Test.class.getSimpleName() + ".getDataValue() - Supplied " + TEMData.class.getSimpleName() + " is null");
	}

	protected static void setDataValue(TEMData data, String value) throws TEMInvalidTestException
	{
		if (data != null)
			data.getIn().setVariantValue(data.getTest().getDeclareNavigationIndex(data.getUsecase()), value);
		else
			throw new TEMInvalidTestException(Scapa5Test.class.getSimpleName() + ".setDataValue() - Supplied " + TEMData.class.getSimpleName() + " is null");

	}

	protected static int getDataValueInt(TEMData data) throws TEMInvalidTestException
	{
		if (data != null)
			try
			{
				return Integer.parseInt(getDataValue(data));
			}
			catch (NumberFormatException e)
			{
				throw new TEMInvalidTestException("Non-integer value '" + getDataValue(data) + "' in Call argument '" +  data.getName() + "'");
			}
		else
			throw new TEMInvalidTestException(Scapa5Test.class.getSimpleName() + ".getDataValue() - Supplied " + TEMData.class.getSimpleName() + " is null");
	}

	protected static void setDataValueInt(TEMData data, int value) throws TEMInvalidTestException
	{
		setDataValue(data, "" + value);
	}
}
