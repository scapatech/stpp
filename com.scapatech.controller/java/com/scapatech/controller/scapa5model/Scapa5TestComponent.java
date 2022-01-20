package com.scapatech.controller.scapa5model;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class Scapa5TestComponent
{
	public static final String TEST_COMPONENT_CREATE_CALL 							= "TestControllerConfigureAddTestComponent";
	public static final String TEST_COMPONENT_CONFIGURE_POPULATION_SIZE_CALL 		= "TestComponentConfigurePopulationSize";
	public static final String TEST_COMPONENT_CONFIGURE_SIMULATED_WAIT_TIME_CALL 	= "TestComponentConfigureSimulatedWaitTime";
	public static final String TEST_COMPONENT_SET_DRIVING_CONCURRENCY_CALL			= "TestComponentSetDrivingConcurrency";

	Scapa5Test test;
	
	protected Hashtable<String, TEMApiCall> calls = new Hashtable<String, TEMApiCall>();
	
	protected TEMGroup group;

	protected TEMParameter testComponentHandle;
	
	protected TEMTestComponent testComponent;
	
	protected boolean embedded = false;
	
	protected String template = null;
	
	protected static ArrayList<String>testbenchModalityProcedureNames = new ArrayList<String>();
	static
	{
		testbenchModalityProcedureNames.add(TEST_COMPONENT_CREATE_CALL);
		testbenchModalityProcedureNames.add(TEST_COMPONENT_CONFIGURE_POPULATION_SIZE_CALL);
		testbenchModalityProcedureNames.add(TEST_COMPONENT_CONFIGURE_SIMULATED_WAIT_TIME_CALL);
		testbenchModalityProcedureNames.add(TEST_COMPONENT_SET_DRIVING_CONCURRENCY_CALL);
	}
	
	public Scapa5TestComponent(Scapa5Test parent, String name, String description, String task, boolean embedded, String template) throws TEMInvalidTestException
	{
		test = parent;
		
		TEMParameter apiClient = test.getScapaAPIClientParameter();

		if (apiClient != null)
		{
			TEMParameter testController = test.getTestControllerParameter();
			
			if (testController != null)
			{
				if (test.calls.get(Scapa5Test.TEST_CONTROLLER_START_TEST_CALL) != null)
				{
					if (test.theWait != null)
					{
						this.embedded = embedded;
						
						this.template = template;
						
						if (template != null && template.length() > 0)
							this.embedded = true;	// Templatised tasks are always embedded.
						
						TEMTestComponent scapa5TestTestComponent = getParentTest().getScapaPapiTestComponent();
						
						TEMDeclareSection declare = scapa5TestTestComponent.getDeclare();
						
						group = new TEMGroup(declare, name);
						declare.addGroup(group);
						group.setPicker(TEMGroup.NONE);
						
						testComponentHandle = new TEMParameter(group, "P_" + name + "_Handle", "TEST_COMPONENT", getParentTest().getFreshHandleValue());
						testComponentHandle.setVariable(true);
						testComponentHandle.setSampledIntent(TEMSampled.OUT);
						group.addParameter(testComponentHandle);
						
						TEMParameter taskName = new TEMParameter(group, "P_" + name + "_Name", "string", name);
						group.addParameter(taskName);
				
						TEMParameter taskFilePath = null;
						
						taskFilePath = new TEMParameter(group, "P_" + name + "_Task_File", "TEST_COMPONENT_REF", getTaskFilePropertyValue(task, embedded));
						group.addParameter(taskFilePath);
						
						TEMParameter populationSize = new TEMParameter(group, "P_" + name + "_Population_Size", "int", "1");
						group.addParameter(populationSize);
				
						TEMParameter simulatedWaitTime = new TEMParameter(group, "P_" + name + "_Simulated_Wait_Time", "int", "1000");
						group.addParameter(simulatedWaitTime);
				
						//TEMParameter initialisationConcurrency = new TEMParameter(group, "P_" + name + "_Initialisation_Concurrency", "int", "1");
						//group.addParameter(initialisationConcurrency);

						ArrayList<?> args = null;
						
						calls.put(TEST_COMPONENT_CREATE_CALL, test.createComponentConfigurationCall(TEST_COMPONENT_CREATE_CALL, apiClient, testController, testComponentHandle));
						args = getCall(TEST_COMPONENT_CREATE_CALL).getDatas();
						((TEMData)args.get(3)).setParameter(taskName);
						((TEMData)args.get(4)).setParameter(taskFilePath);
						
						calls.put(TEST_COMPONENT_CONFIGURE_POPULATION_SIZE_CALL, test.createComponentConfigurationCall(TEST_COMPONENT_CONFIGURE_POPULATION_SIZE_CALL, apiClient, testComponentHandle, null));
						args = getCall(TEST_COMPONENT_CONFIGURE_POPULATION_SIZE_CALL).getDatas();
						((TEMData)args.get(2)).setParameter(populationSize);
						
						//calls.put(TEST_COMPONENT_CONFIGURE_SIMULATED_WAIT_TIME_CALL, getParentTest().createComponentConfigurationCall(TEST_COMPONENT_CONFIGURE_SIMULATED_WAIT_TIME_CALL, getParentTest().getScapaAPIClientParameter(), testComponentHandle, null));
						//args = getCall(TEST_COMPONENT_CONFIGURE_SIMULATED_WAIT_TIME_CALL).getDatas();
						//((TEMData)args.get(2)).setParameter(simulatedWaitTime);
						
						calls.put(TEST_COMPONENT_SET_DRIVING_CONCURRENCY_CALL, test.createComponentRuntimeCall(TEST_COMPONENT_SET_DRIVING_CONCURRENCY_CALL, apiClient, testComponentHandle, null));
						args = getCall(TEST_COMPONENT_SET_DRIVING_CONCURRENCY_CALL).getDatas();
						((TEMData)args.get(2)).setParameter(populationSize);
					}
					else
						throw new TEMInvalidTestException("Cannot add Component '" + name + "'. Ensure the Task contains a Wait after the TestControllerStartTest call.");
				}
				else
					throw new TEMInvalidTestException("Cannot add Component '" + name + "'. Ensure the Task contains a correctly configured TestControllerStartTest call.");
			}
			else
				throw new TEMInvalidTestException("No TestController Handle could be found (or auto-created). Ensure the Task contains a correctly configured TestControllerCreate call.");
		}
		else
			throw new TEMInvalidTestException("No Scapa API Client Handle could be found (or auto-created). Ensure the Task contains a correctly configured ScapaAPIClientCreate call.");
	}
	
	public Scapa5TestComponent(Scapa5Test parent, TEMApiCall call) throws TEMInvalidTestException
	{
		test = parent;
		open(call);
	}
	
	public String getName() throws TEMInvalidTestException
	{
		return Scapa5Test.getDataValue(getData(TEST_COMPONENT_CREATE_CALL, 3));
	}
	
	public void setName(String name) throws TEMInvalidTestException
	{
		Scapa5Test.setDataValue(getData(TEST_COMPONENT_CREATE_CALL, 3), name);
	}
	
	public String getTaskString() throws TEMInvalidTestException
	{
		return Scapa5Test.getDataValue(getData(TEST_COMPONENT_CREATE_CALL, 4));
	}
	
	public void setTaskString(String task) throws TEMInvalidTestException
	{
		Scapa5Test.setDataValue(getData(TEST_COMPONENT_CREATE_CALL, 4), task);
	}
	
	protected void open(TEMApiCall call) throws TEMInvalidTestException
	{
		String name = call.getProcedure();
		
		String genericFailureMessage = "Cannot construct " + getClass().getSimpleName() + " object from ScapaAPI call - '" + name + "'";
		
		if (testbenchModalityProcedureNames.contains(name))
		{
			if (name.equals(TEST_COMPONENT_CREATE_CALL))
			{
				openCall(call, Scapa5Test.TEST_CONTROLLER_CREATE_CALL, getParentTest().getTestControllerParameter(), null, null);
			}
			else
			{
				openCall(call, TEST_COMPONENT_CREATE_CALL, testComponentHandle, null, null);
			}
			
			sequenceCheck(call);
			
			calls.put(name, call);
			
			if (name.equals(TEST_COMPONENT_CREATE_CALL))
			{
				testComponentHandle = ((TEMData)call.getDatas().get(2)).getParameter();
				
				if (testComponentHandle != null)
					group = testComponentHandle.getGroup();
				else
					throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 2) + " argument is not parameterised");
			}
		}
		else
			throw new TEMInvalidTestException(genericFailureMessage + " - Call type is not appropriate");
	}
	
	void openCall(TEMApiCall call, String matchCallP1, TEMParameter p1, String matchCallP2, TEMParameter p2) throws TEMInvalidTestException
	{
		String name = call.getProcedure();
		
		String genericFailureMessage = "Cannot construct " + getClass().getSimpleName() + " object from ScapaAPI call - '" + name + "'";
		
		ArrayList<?> args = call.getDatas();
		
		TEMParameter parameter = ((TEMData)args.get(0)).getParameter();
		
		if (parameter != null)
		{
			if (parameter == getParentTest().getScapaAPIClientParameter())
			{
				if (p1 != null)
				{
					parameter = ((TEMData)args.get(1)).getParameter();
					
					if (parameter != null)
					{
						if (parameter == p1)
						{
							if (p2 != null)
							{
								parameter = ((TEMData)args.get(2)).getParameter();
								
								if (parameter != null)
								{
									if (parameter == p2)
									{
										// success
									}
									else
										throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 2) + " argument parameter does not match " + matchCallP2 + " call");
								}
								else
									throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 2) + " argument is not parameterised");
							}
						}
						else
							throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 1) + " argument parameter does not match " + matchCallP1 + " call");
					}
					else
						throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 1) + " argument is not parameterised");
				}
			}
			else
				throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 0) + " argument parameter does not match " + getParentTest().getCall(getParentTest().startupCall).getProcedure() + " call");
		}
		else
			throw new TEMInvalidTestException(genericFailureMessage + " - " + getParentTest().getScapaPapiTestComponent().getConnector().getArgumentDescription(name, 0) + " argument is not parameterised");
	}
	
	public void removeCalls() throws TEMInvalidTestException
	{
		Enumeration<String> keys = calls.keys();
		while (keys.hasMoreElements())
		{
			TEMApiCall call = calls.get(keys.nextElement());
			call.getParent().removeChild(call);
		}
		
		group.getDeclare().removeChild(group);
	}
	
	void sequenceCheck(TEMApiCall call) throws TEMInvalidTestException
	{
		String name = call.getProcedure();
		
		if (name.equals(TEST_COMPONENT_CREATE_CALL))
		{
			if (calls.size() > 0)
				throw new TEMInvalidTestException("Testbench TestComponent call sequence cannot contain more than one " + name + " " + " call.");
		}
		else
		{
			requires(name, TEST_COMPONENT_CREATE_CALL);
			
			/*
			if (name.equals(CLIENT_DESTROY_CALL))
			{
				initialises(call, startupCall);
			}
			else
			{
				invalidatedBy(name, CLIENT_DESTROY_CALL);
				
				if (name.equals(CONTROLLER_CONNECT_CALL))
				{
					cohabits(call, startupCall);
					
					invalidatedBy(name, CONTROLLER_DISCONNECT_CALL);
				}
				else if (name.equals(CONTROLLER_DISCONNECT_CALL))
				{
					initialises(call, CONTROLLER_CONNECT_CALL);
				}

				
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
				
			}
			*/
		}
	}
	
	void requires(String call, String required) throws TEMInvalidTestException
	{
		if (calls.get(required) == null)
			throw new TEMInvalidTestException("Testbench TestComponent call '" + call + "' must be preceded by a '" + required + "' call.");
	}
	
	void invalidatedBy(String call, String invalidator) throws TEMInvalidTestException
	{
		if (calls.get(invalidator) != null)
			throw new TEMInvalidTestException("Testbench TestComponent call '" + call + "' cannot follow a '" + invalidator + "' call.");
	}
	
	void cohabits(TEMApiCall call, String cohabitor) throws TEMInvalidTestException
	{
		requires(call.getProcedure(), cohabitor);
		
		if (call.getParent() != calls.get(cohabitor).getParent())
			throw new TEMInvalidTestException("Testbench TestComponent call '" + call.getProcedure() + "' must be in the same test section (initialisation, main-loop, or finalisation) as its assocated '" + cohabitor + "' call.");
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
					throw new TEMInvalidTestException("Testbench TestComponent call '" + initialisor + "' must be in the initialisation section of the test if its associated '" + call.getProcedure() + "' call is in the finalisation section.");
				else
					throw new TEMInvalidTestException("Testbench TestComponent call '" + call.getProcedure() + "' must be in the finalisation section of the test if its associated '" + initialisor + "' call is in the initalisation section.");
			}
		}
	}
	
	protected Scapa5Test getParentTest()
	{
		return test;
	}
	
	public TEMTestComponent getTestComponent() throws DocumentHelperException, TEMInvalidTestException
	{
		if (testComponent == null)
		{
			String task = getTaskString();
			
			TEMTestComponentsContainerTest containerTest = new TEMTestComponentsContainerTest();
			
			if (!embedded)
			{
				File f = new File(task);
				
				if (f.exists())
				{
					try
					{
						testComponent = new TEMFileBasedTestComponent(containerTest);
						((TEMFileBasedTestComponent)testComponent).setFile(f);
						((TEMFileBasedTestComponent)testComponent).refreshFromFile();
					}
					catch (DocumentHelperException e){}
				}
			}
			
			if (testComponent == null)
			{
				testComponent = new TEMTestComponent(containerTest);
				testComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(HexData.hexStringToString(task), false).getDocumentElement());
				
				embedded = true;
			}
			
			testComponent.setName(getName());
			testComponent.setReadOnly(getParentTest().getScapaPapiTestComponent().isReadOnly());
			containerTest.addChild(testComponent);
		}
		
		return testComponent;
	}
	
	/**
	 *  Tries to interpret input string as file path and then return file contents, but if that fails, it just returns the input string 
	 */
	public static String getTaskFilePropertyValue(String task, boolean embedded)
	{
		if (embedded)
		{
			try
			{
				FileReader reader = new FileReader(new File(task));
				StringBuffer buffer = new StringBuffer();
				
				int c = reader.read();
				while (c != -1)
				{
					buffer.append(String.valueOf((char)c));
					c = reader.read();
				}
				
				reader.close();
				
				return HexData.stringToHexString(buffer.toString());
			}
			catch (Exception e){}
		}	

		return task;
	}
	
	public TEMApiCall getCall(String callName)
	{
		return calls.get(callName);
	}

	public TEMData getData(String callName, int arg)
	{
		TEMApiCall call = getCall(callName);
		
		if (call != null)
			return getData(call, arg);
		
		return null;
	}
	
	protected TEMData getData(TEMApiCall call, int arg)
	{
		return (TEMData)call.getDatas().get(arg);
	}
}
