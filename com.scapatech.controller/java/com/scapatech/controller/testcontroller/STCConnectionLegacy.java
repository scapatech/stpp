package com.scapatech.controller.testcontroller;

import java.io.IOException;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testruntimemodel.EventCoordinator;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.ListenerException;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class STCConnectionLegacy extends STCConnectionDomainHandler
{
	public STCConnectionLegacy(STCConnection connection)
	{
		super(connection);
	}
	
	public static boolean isLegacyRequest(short requestId)
	{
		return !(requestId < SCProtocol.STC_SE__SET_HOSTNAME || requestId > SCProtocol.STC_SE__SELF_TERMINATE);
	}
	
	public boolean processClientRequest(String methodDesc, short requestId) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(requestId < SCProtocol.STC_SE__SET_PROJECT || requestId > SCProtocol.STC_SE__SELF_TERMINATE)))
		{
			methodDesc += "::" + getClass().getSimpleName();
			
			try
			{
				switch (requestId)
				{
		    		case SCProtocol.STC_SE__SET_PROJECT:
						eventCoordinator().configureTest(methodDesc, SCController.receiveString(in()), "Project", "ScapaTestDefinition", "test", false, true, false);
						SCController.writeSuccess(out());
						break;
					
		    		case SCProtocol.STC_SE__SET_LASSIE:
						eventCoordinator().setLassie(methodDesc, SCController.receiveString(in()));
						SCController.writeSuccess(out());
		    		    break;

					case SCProtocol.STC_SE__GET_PROJECT:
					{
						STCTest test = test();
						
						if (test != null)
						{
							engineConnector().setBufferEngineMessages(true);
							try
							{
								String projectString = new DocumentHelper().convertDocumentToStringNoDTD(test.getDoc());
								SCController.returnString(out(), projectString);
							}
							catch (DocumentHelperException e)
							{
								throw new SCException(SCProtocol.TESTCOMPILE_ERR, "Unexpected XML error retrieving Project document.", e);
							}
						}
						else
							throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected internal error - No Test object found");

						break;
					}
					
					case SCProtocol.STC_SE__CREATE_ENGINE_INSTANCE:
						try
						{
							engineConnector().createEngineInstance();
							logger().log(methodDesc, "Test-Engine Instance-Controller created");
							SCController.writeSuccess(out());
						}
						catch (ListenerException e)
						{
							throw new SCException(SCProtocol.TESTDISTRIB_ERR, "Engine Construction Failed.", e);
						}
						break;

					case SCProtocol.STC_SE__CONFIGURE_ENGINE:
						engineConnector().requestConfigure();
						test().prepareForInitialisation(methodDesc);
						logger().log(methodDesc, "Test-Engine configured");
						SCController.writeSuccess(out());
						break;

					///////////////////////////////////////////////////////////////////////////////////////////////////////
					// Calls above this line are expected to respond (to the client), calls below it are expected not to //
					///////////////////////////////////////////////////////////////////////////////////////////////////////
						
					case SCProtocol.STC_SE__SET_HOSTNAME:
					{
						String hostName = SCController.receiveString(in());
						engineConnector().setHostName(hostName);
						logger().log(methodDesc, "Test-Engine Instance-Host set to '" + hostName + "'");
						break;
					}

					case SCProtocol.STC_SE__SET_PORT:
					{
						int port = in().readInt();
						engineConnector().setListenerPortNumber(port);
						logger().log(methodDesc, "Test-Engine Instance-Host Listener-Port set to '" + port + "'");
						break;
					}

					case SCProtocol.STC_SE__ADD_NOTIFICATION_LISTENER:
						engineConnector().addNotificationListener(eventCoordinator().createNotificationListener());
						logger().log(methodDesc, "Test-Engine Notification-Listener added");
				   		break;
					
					case SCProtocol.STC_SE__CREATE_APPLICATION_CHANNEL:
						engineConnector().createUIChannel(socket());
						logger().log(methodDesc, "Test-Engine Application-Channel created");
						break;
					
					case SCProtocol.STC_SE__PROGRAM_START:
					{
						STCTest test = test();
						test.harness();
			    		test.createResultsModels(methodDesc);
			    		if (test.createStppdb())
			    			test.stppdbHarness.createRun(methodDesc);	// We need to know the RunId for this test/run before we call setSubstitutables (so it can be passed as the ParentRunId into any Sub Components)
	
			    		test.start(methodDesc);
			    		
			    		eventCoordinator().startTestControllerConnectionServer(methodDesc);
			    		eventCoordinator().startEngineThreads(methodDesc);
			    		
			    		engineConnector().programStart();
			    		
			    		logger().log(methodDesc, "Test-Engine Test-Program started");
				        
				        break;
					}
					case SCProtocol.STC_SE__PROGRAM_ABORT:
						eventCoordinator().cleanAbort();
						logger().log(methodDesc, "Test-Engine Test-Program abort requested");
						break;

					case SCProtocol.STC_SE__PROGRAM_EXITS:
						
						if (test().autoTerminate)
							eventCoordinator().stopTestControllerConnectionServer(methodDesc);
						
						if (!engineConnector().programExitsRequested)
						{
							engineConnector().programExits();
							logger().log(methodDesc, "Test-Engine Test-Program exit requested");
						}
						else
							logger().log(methodDesc, "Succeeded - ProgramExit already requested");
						
						break;

					case SCProtocol.STC_SE__PROGRAM_FINISH:
						
						if (test().autoTerminate)
							eventCoordinator().stopTestControllerConnectionServer(methodDesc);
						
						if (!engineConnector().programFinishRequested)
						{
							engineConnector().programFinish();
							logger().log(methodDesc, "Test-Engine Test-Program finish requested");
						}
						else
							logger().log(methodDesc, "Succeeded - ProgramFinish already requested");
						
						break;

					case SCProtocol.STC_SE__DESTROY_ENGINE_INSTANCE:
						
						if (test().autoTerminate)
							eventCoordinator().stopTestControllerConnectionServer(methodDesc);
						
						if (!engineConnector().destroyEngineRequested)
						{
							engineConnector().destroyEngineInstance();
							
							logger().log(methodDesc, "Test-Engine destroy requested");
						}
						else
							logger().log(methodDesc, "Succeeded - EngineDestroy already requested");
						
						if (test().autoTerminate)
							stop();
						
						break;
					
					case SCProtocol.STC_SE__SPAWN_ATTACH:
						engineConnector().spawnAttach(in().readInt());
						break;

					case SCProtocol.STC_SE__SPAWN_DETACH:
						engineConnector().spawnDetach(in().readInt());
						break;

					case SCProtocol.STC_SE__AGENT_ATTACH:
						engineConnector().agentAttach(in().readInt());
						break;

					case SCProtocol.STC_SE__AGENT_DETACH:
						engineConnector().spawnDetach(in().readInt());
						break;

					case SCProtocol.STC_SE__VARIABLE_ATTACH:
						engineConnector().variableAttach(in().readInt());
						break;

					case SCProtocol.STC_SE__VARIABLE_DETACH:
						engineConnector().variableDetach(in().readInt());
						break;

					case SCProtocol.STC_SE__SEMAPHORE_ATTACH:
						engineConnector().semaphoreAttach(in().readInt());
						break;

					case SCProtocol.STC_SE__SEMAPHORE_DETACH:
						engineConnector().semaphoreDetach(in().readInt());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_BYTE:
						engineConnector().variableStore(in().readInt(), in().readByte());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_SHORT:
						engineConnector().variableStore(in().readInt(), in().readShort());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_INT:
						eventCoordinator().processLegacyEngineVariableUpdateRequest(methodDesc, in());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_LONG:
						engineConnector().variableStore(in().readInt(), in().readLong());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_FLOAT:
						engineConnector().variableStore(in().readInt(), in().readFloat());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_DOUBLE:
						engineConnector().variableStore(in().readInt(), in().readDouble());
						break;

					case SCProtocol.STC_SE__VARIABLE_STORE_STRING:
						engineConnector().variableStore(in().readInt(), SCController.receiveString(in()));
						break;

					case SCProtocol.STC_SE__SET_RAMP_TARGET:
					{
						int id = in().readInt();
						int target = in().readInt();
						
						Modality m = eventCoordinator().getModalityUsingAgentID(id);
						if (m != null)
						{
							//engineConnector().injectVariableUpdateMessage(logger(), m.getCntlVariableID(), (int)test().estimatedEngineTime(), target);
							m.getRamper().setTarget(methodDesc, target);
						}
						else
							logger().error(methodDesc, "ID:[" + id + "], Value:[" + target + "] - No TestComponent found for ID");

		                break;
					}
					
					case SCProtocol.STC_SE__RECONNECT:
						engineConnector().createUIChannel(socket());
						engineConnector().setBufferEngineMessages(false);
						break;
						
					case SCProtocol.STC_SE__SELF_TERMINATE:
					{
						SelfTerminator st = new SelfTerminator(in().readBoolean(), in().readLong());
						Thread t = new Thread(EventCoordinator.threadGroup, st);
						t.setName(st.getClass().getSimpleName() + ":" + st.hashCode());
						t.start();
				    	break;
					}
						
					default:
						handled = false;
				}
			}
			catch (EngineException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected engine error", e);
			}
		}
		
		return handled;
	}
	
    class SelfTerminator implements Runnable
	{
    	boolean abort;
    	long delay;
    	
    	String name = getClass().getSimpleName();
    	
    	public SelfTerminator(boolean abort, long delay)
    	{
    		this.abort = abort;
    		this.delay = delay;
    	}
    	
    	public void run()
    	{
    		logger().log(name, "Started");
    		
    		try
			{
    			logger().log(name, "Sleeping for " + delay + " ms");
				Thread.sleep(delay);
			}
			catch (Exception e){}
			
			if (abort)
			{
				logger().log(name, "Aborting test execution");
				eventCoordinator().abort();
			}
			else
			{
				logger().log(name, "Stopping test execution");
				eventCoordinator().stop(name);
			}
			
			logger().log(name, "Completed");
    	}
	}
}
