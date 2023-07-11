package com.scapatech.controller.testcontroller;

import java.io.IOException;
import java.util.ArrayList;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.datacollection.DCTask;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.telegraf.TelegrafWriter;
import com.scapatech.controller.testruntimemodel.EventCoordinator;
import com.scapatech.controller.testruntimemodel.Host;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.ListenerException;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.Logger;

public class STCConnectionTest extends STCConnectionDomainHandler
{
	public STCConnectionTest(STCConnection connection)
	{
		super(connection);
	}
	
	public boolean processClientRequest(String methodDesc, short requestId) throws SCException, IOException
	{
		boolean handled = false;
		
		if ((handled = !(requestId < SCProtocol.STC__DESTROY || requestId > SCProtocol.STC_TELEGRAF_WRITER__EXCLUDE_TAG)))
		{
			methodDesc += "::" + getClass().getSimpleName();
			
			switch (requestId)
			{
				case SCProtocol.STC__DESTROY:
				{
					boolean delayed = false;
					
					eventCoordinator().stopTestControllerConnectionServer(methodDesc);
					
					STCTest test = test();
	
					if (test != null)
					{
						if (test.isRunning())
						{
							if (!test.isFinalised())
							{
								test.autoTerminate = true;
								
								if ((delayed = test.isFinalising()))
								{
									logger().warning(methodDesc, "Test is currently finalising. It will be allowed to continue. TestController will auto-self-destruct when Test finalisation is complete.");
								}
								else
								{
									if (eventCoordinator().isInitialisationStarted())
									{
										logger().warning(methodDesc, "Test is currently " + (test.initialised ? "running" : "initialising") + ". It will be aborted!");
										test.cleanAbort(methodDesc);
									}
									else
										logger().verbose(methodDesc, "Test initialisation has not started.");
								}
							}
						}
						else
						{
							try
							{
								if (test.stppdbHarness != null)
									test.stppdbHarness.close();
							}
							catch (Throwable t){}
						}
					}
					
					logger().log(methodDesc, "TestController " + (delayed ? "auto-destruct-on-completion requested" : "destroyed"));
					
					stop();
				}
				break;

				case SCProtocol.STC__ABORT:
				{
					eventCoordinator().stopTestControllerConnectionServer(methodDesc);
					
					if (!engineConnector().programAbortRequested)
						test().cleanAbort(methodDesc);
					else
						logger().warning(methodDesc, "ProgramAbort already requested");
					
					stop();
				}
				break;
				
				case SCProtocol.STC__DISCONNECT:
				{
					SCController.writeSuccess(out());
					engineConnector().destroyUIChannel(socket());
					logger().log(methodDesc, "TestController disconnected");
					stop();
				}
				break;
				
				case SCProtocol.STC__PING:
				{
					logger().log(methodDesc, "Ping");
					out().writeShort(SCProtocol.STC__PING);
				}
				break;
				
	    		case SCProtocol.STC__GET_NAME:
	    		{
	    			eventCoordinator().isTestCreated();

    				String name = test().getTitle();
    				logger().log(methodDesc, "Test-Name:['" + name + "']");		    				
    				SCController.returnString(out(), name);

	    		}
	    		break;
	    			
	    		case SCProtocol.STC__SET_NAME:
	    		{
	    			String title = SCController.receiveString(in());
	    			
	    			eventCoordinator().canCreateTest();

    				test().setTitleExplicit(title);
    				logger().log(methodDesc, "Test name set to '" + title + "'");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__CONFIGURE_FROM_PTD:
	    		{
					eventCoordinator().configureTest(methodDesc, SCController.receiveString(in()), "PTD", "ScapaPortableTestDefinition", "ptd", false, true, false);
					validateTestBehaviour(methodDesc);
	                logger().log(methodDesc, "Test configured from PTD (Portable Test Definition)");
	                SCController.writeSuccess(out());
	    		}
	    		break;

	    		case SCProtocol.STC__CONFIGURE_FROM_TASK:
	    		{
	    			String taskName = SCController.receiveString(in());
	    			String task = SCController.receiveString(in());
	    			
	    			test().removeAllModalities();
	    			
	    			task = SCController.fetchTaskFromProjectComponentRef(task, "localhost", connection.testController().getControllerPort());
	    			
					eventCoordinator().configureTest(methodDesc, task, "TestComponent", taskName, "task", true, true, false);
					validateTestBehaviour(methodDesc);
	                logger().log(methodDesc, "Test configured from TestComponent '" + taskName + "'");
	                SCController.writeSuccess(out());
	    		}
	    		break;
	
	    		case SCProtocol.STC__CONFIGURE_ADD_TASK:
	    		{
	    			String taskName = SCController.receiveString(in());
	    			String task = SCController.receiveString(in());
	    			
	    			task = SCController.fetchTaskFromProjectComponentRef(task, "localhost", connection.testController().getControllerPort());
	    			
					eventCoordinator().configureTest(methodDesc, task, "TestComponent", taskName, "task", true, true, false);
					validateTestBehaviour(methodDesc);
	                logger().log(methodDesc, "Test configured - TestComponent '" + taskName + "' added");
	                SCController.writeSuccess(out());
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__CONFIGURE_FROM_STPPDB:
	    		{
					eventCoordinator().configureTest(methodDesc, SCController.receiveString(in()), "STPPDB", "ScapaResultsDatabase", "db", false, false, false);
					logger().log(methodDesc, "Test configured from STPPDB");
					SCController.writeSuccess(out());
	    		}
	    		break;

	    		case SCProtocol.STC__CONFIGURE_FROM_STPPDB_READONLY:
	    		{
					eventCoordinator().configureTest(methodDesc, SCController.receiveString(in()), "STPPDB", "ScapaResultsDatabase", "db", false, false, true);
					logger().log(methodDesc, "Test configured from STPPDB (read only)");
					SCController.writeSuccess(out());
	    		}
	    		break;
	    		    
	    		case SCProtocol.STC__SET_TEST_DEFINITION:
	    		{
	    			String testDefinition = SCController.receiveString(in());
	    			
	    			eventCoordinator().isStppdbAvailable();
	    			
    				test().stppdbHarness.setTestDefinition(methodDesc, testDefinition);
    				logger().log(methodDesc, "Test definition set");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	
				case SCProtocol.STC__GET_TEST_DEFINITION:
				{
				    eventCoordinator().isStppdbAvailable();
			    	
				    String testDefinition = test().stppdbHarness.getTestDefinition(methodDesc);
				    logger().log(methodDesc, "Retrieved Test definition");
				    SCController.returnString(out(), testDefinition);
				}
				break;
					
				case SCProtocol.STC__GET_TESTCOMPONENT_NAMES:
				{
				    eventCoordinator().isTestCreated();

				    String modalityNames = ScapaJapi.stringArray2String(test().getModalityNames());
				    logger().log(methodDesc, "Retrieved TestComponent Names:[" + modalityNames + "]");
			    	SCController.returnString(out(), modalityNames);
				}
				break;

				case SCProtocol.STC__GET_TESTCOMPONENT:
				{
					String name = SCController.receiveString(in());
					
					if (name.length() > 0)
					{
						eventCoordinator().isTestCreated();	    					

    					if (test().getModality(name) != null)
    					{
    						logger().log(methodDesc, "Found TestComponent '" + name + "'");
    						SCController.writeSuccess(out());
    					}
    					else
    						throw new SCException(SCProtocol.USEAGE_ERR, "TestComponent '" + name + "' not found!");
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Supplied TestComponent name is empty!");
				}
				break;
				
				case SCProtocol.STC__RUN_CONTROL_SEQUENCE:
				{
					throw new SCException(SCProtocol.VERSION_ERR, "TestControllerRunControlSequence is no longer supported");
					/*eventCoordinator().canUpdateTest();

					STCTest test = test();
					Macro macro = test.getMacro();
					
					if (macro != null)
					{
						boolean disconnect = macro.getCompletionMode() == Macro.COMPLETION_MODE_DISCONNECT;
						
						test.autoRunMacro(macro.getName());
						
						logger().log(methodDesc, "ControlSequence '" + macro.getName() + "' started");
						
						SCController.writeSuccess(out());
						
						if (disconnect)
						{
							eventCoordinator().getEngineConnector().destroyUIChannel(socket());
							stop();
						}
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "No Control Sequence is defined in the Test.");
					*/
				}
				//break;

	    		case SCProtocol.STC__SET_ENGINE_DISTRIBUTION:
	    		{
	    			String distribution = SCController.receiveString(in());
	    			
	    			eventCoordinator().canCreateTest();

    				String [] hosts = distribution.split(",");
    				STCTest test = test();
    				
    				test.setInstance(new Host(hosts[0]));
    				test.removeAllMachines();
    				try
    				{
	    				for (int i=0; i<hosts.length; i++)
	    					test.addMachine(new Host(hosts[i]));

	    				logger().log(methodDesc, "Engine distribution configured");
	    				
	    				SCController.writeSuccess(out());
    				}
    				catch (ProjectConfigurationException e)
    				{
    					throw new SCException(SCProtocol.USEAGE_ERR, "Failed to set engine-distribution ", e);
    				}
	    		}
	    		break;

	    		case SCProtocol.STC__SET_ENGINE_INSTANCE_HOST:
	    		{
	    			String hostname = SCController.receiveString(in());
	    			String protocol = SCController.receiveString(in());
	    			int port = in().readInt();
	    			
	    			eventCoordinator().canCreateTest();

    				test().setInstance(new Host(hostname, protocol, ""+port));
    				logger().log(methodDesc, "Engine distribution configured - Set Engine Instance Host:['" + hostname + ":" + port + "(" + protocol + ")]");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__ADD_ENGINE_MACHINE_HOST:
	    		{
	    			String hostname = SCController.receiveString(in());
	    			String protocol = SCController.receiveString(in());
	    			int port = in().readInt();
	    			
	    			eventCoordinator().canCreateTest();

	    			try
	    			{
	    				test().addMachine(new Host(hostname, protocol, ""+port));
	    				logger().log(methodDesc, "Engine distribution configured - Added Engine Agent Host:['" + hostname + ":" + port + "(" + protocol + ")]");
	    				SCController.writeSuccess(out());
    				}
    				catch (ProjectConfigurationException e)
    				{
    					throw new SCException(SCProtocol.USEAGE_ERR, "Failed to add agent-host to engine-distribution.", e);
    				}
	    			
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__CLEAR_ENGINE_MACHINE_HOSTS:
	    		{
	    			eventCoordinator().canCreateTest();

    				test().removeAllMachines();
    				logger().log(methodDesc, "Engine distribution configured - Removed all Agent Hosts");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	    			
	    		case SCProtocol.STC__SET_ENGINE_MULTIPROCESS:
	    		{
	    			boolean multiProcess = in().readInt() != 0;
	    			
	    			eventCoordinator().canCreateTest();

    				test().multiThreaded = !multiProcess;
    				logger().log(methodDesc, "Engine distribution configured - Multi-" + (multiProcess ? "Process" : "Threaded") + " mode");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__SET_INITIALISATION_CONCURRENCY:
	    		{
	    			int initConc = in().readInt();
	    			
	    			eventCoordinator().canCreateTest();

    				test().initialisationConcurrency = initConc;
    				
    				logger().log(methodDesc, "Test configured - Initialisation Concurrency:[" + initConc + "]");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	
	    		case SCProtocol.STC__SET_FINALISATION_CONCURRENCY:
	    		{
	    			int finiConc = in().readInt();
	    			
	    			eventCoordinator().canCreateTest();

    				test().finalisationConcurrency = finiConc;
    				
    				logger().log(methodDesc, "Test configured - Finalisation Concurrency:[" + finiConc + "]");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	    		
				case SCProtocol.STC__SET_RESULTS_DATABASE_PATH:
				{
					String path = SCController.receiveString(in());
					
					eventCoordinator().canCreateTest();
					
					test().setResultFile(path);
					logger().log(methodDesc, "Test configured - Set Results-Database-Path:[" + path + "]");
					SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC__GET_RESULTS_DATABASE_PATH:
				{
					eventCoordinator().isTestCreated();
					
    				String path = test().getResultFile();
    				
					if (path != null && path.length() > 0)
					{
						logger().log(methodDesc, "Retrieved Results-Database-Path:[" + path + "]");
						
						SCController.returnString(out(), path);
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Test is configured to not create a results database!");
				}
				break;
				
				case SCProtocol.STC__SET_RESULTS_DATABASE_SNAPSHOT:
				{
	    			String projectName = SCController.receiveString(in());
	    			String snapshotId = SCController.receiveString(in());
	    			
	    			eventCoordinator().canCreateTest();

    				test().setProjectSnapshot(projectName, snapshotId);

    				logger().warning(methodDesc, "Test configured - Set Results-Database-Snapshot:['" + projectName + "', '" + snapshotId + "'] - Function is deprecated. Use TestControllerConfigureSetProjectInfo instead.");
    				SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC__SET_RESULTS_DATABASE_TEST:
				{
	    			String projectName = SCController.receiveString(in());
	    			String testId = SCController.receiveString(in());
	    			
	    			eventCoordinator().canCreateTest();

    				//test().setProjectTest(projectName, testId);
    				logger().warning(methodDesc, "Test configured - Set Results-Database-Test:[<none>] - Function is obsolete/deprecated. TestControllers and Tests are no longer directly related.");
    				SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC__GET_RESULTS_DATABASE_PROJECT:
				{
					eventCoordinator().isTestCreated();
					
    				String projectName = test().getProjectName();
    				if (projectName == null)
    					projectName = "";
    				
					logger().log(methodDesc, "Retrieved Project-Name:[" + projectName + "]");
					
					SCController.returnString(out(), projectName);
				}
				break;
				
				case SCProtocol.STC__GET_RESULTS_DATABASE_ID:
				{
					eventCoordinator().isTestCreated();
					
    				String resultsDatabaseId = test().getResultsDbId();

    				if (logger().getLogLevel() >= Logger.INFO)
    					logger().log(methodDesc, "Retrieved Project-ResultsDatabaseId:[" + (Utilities.isBlank(resultsDatabaseId)?"<none>":resultsDatabaseId) + "]");
					
					SCController.returnString(out(), resultsDatabaseId);
				}
				break;
				
				case SCProtocol.STC__GET_RESULTS_DATABASE_TEST:
				{
					eventCoordinator().isTestCreated();
					
    				//String testId = test().getProjectTestId();
    				//if (testId == null)
    				//	testId = "";
    				
					logger().warning(methodDesc, "Retrieved Project-TestId:[<none>] - Function is obsolete/deprecated. TestControllers and Tests are no longer directly related.");
					
					SCController.returnString(out(), "");
				}
				break;
				
				case SCProtocol.STC__SET_PROJECT_INFO:
				{
	    			String projectName = SCController.receiveString(in());
	    			String snapshotId = SCController.receiveString(in());
	    			String snapshotName = SCController.receiveString(in());
	    				    			
	    			eventCoordinator().canCreateTest();

    				test().setProjectInfo(projectName, snapshotId, snapshotName);
    				logger().log(methodDesc, "Test configured - Project-Info:['" + projectName + "', '" + snapshotId + "', '" + snapshotName + "']");
    				SCController.writeSuccess(out());
				}
				break;

				case SCProtocol.STC__GET_RUNGUID:
	    		{
	    			eventCoordinator().isTestCreated();
	    			
    				long runGuid;
    				
    				if (eventCoordinator().isRunning())
    				{
    					logger().log(methodDesc, "Retrieved runtime RunGuid:[" + (runGuid = test().stppdbHarness.getRunGuid(methodDesc)) + "]");
    					SCController.returnString(out(), "" + runGuid);
    				}
    				else
    				{
    					logger().log(methodDesc, "Retrieved configuration RunGuid:[" + (runGuid = test().getPreConfiguredRunGuid()) + "]");
    					SCController.returnString(out(), "" + runGuid);
    				}
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__SET_RUNGUID:
	    		{
	    			String runGuidStr = SCController.receiveString(in());
	    			
	    			eventCoordinator().canCreateTest();

    				long runGuid = 0;
    				
    				if (!runGuidStr.equals(""))	// TODO Check why we're allowing an empty string in STC__SET_RUNGUID
    				{
    					try
    					{
    						if ((runGuid = Long.parseLong(runGuidStr)) < 0)
    							throw new SCException(SCProtocol.USEAGE_ERR, "RunGuid '" + runGuidStr + "' is invalid - RunGuid cannot be negative");
    					}
    					catch (NumberFormatException e)
    					{
    						throw new SCException(SCProtocol.TYPE_ERR, "RunGuid '" + runGuidStr + "' is invalid - RunGuid must be parseable as a long type", e);
    					}
    				}

    				test().preconfigureRunGuid(runGuid);
    				logger().log(methodDesc, "Test configured - RunGuid:[" + runGuid + "]");
    				SCController.writeSuccess(out());
	    		}
	    		break;
	    		
	    		case SCProtocol.STC__GET_PARENT_RUNGUID:
	    		{
	    			eventCoordinator().isTestCreated();

    				long parentRunGuid;
    				
    				if (eventCoordinator().isRunning())
    					logger().log(methodDesc, "Retrieved runtime ParentRunGuid:[" + (parentRunGuid = test().stppdbHarness.getParentRunGuid(methodDesc)) + "]");
    				else
    					logger().log(methodDesc, "Returned configuration ParentRunGuid:[" + (parentRunGuid = test().getParentRunGuid()) + "]");

    				SCController.returnString(out(), "" + parentRunGuid);
	    		}
	    		break;

	    		case SCProtocol.STC__SET_PARENT_RUNGUID:
				{
	    			String runGuidStr = SCController.receiveString(in());
	    			
	    			eventCoordinator().canCreateTest();

    				long runGuid = 0;
    				
    				if (!runGuidStr.equals(""))	// TODO Check why we're allowing an empty string in STC__SET_PARENT_RUNGUID
    				{
    					try
    					{
    						if ((runGuid = Long.parseLong(runGuidStr)) < 0)
    							throw new SCException(SCProtocol.USEAGE_ERR, "RunGuid '" + runGuidStr + "' is invalid - RunGuid cannot be negative");
    					}
    					catch (NumberFormatException e)
    					{
    						throw new SCException(SCProtocol.TYPE_ERR, "RunGuid '" + runGuidStr + "' is invalid - RunGuid must be parseable as a long type", e);
    					}
    				}

    				test().setParentRunGuid(runGuid);
    				logger().log(methodDesc, "Test configured - ParentRunGuid:[" + runGuid + "]");
    				SCController.writeSuccess(out());
				}
				break;
				
	    		case SCProtocol.STC__START_TEST:
				{
					startTest(methodDesc);
					SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC__WAIT_INITIALISATION:
				{
					waitInitialisation(methodDesc);
					SCController.writeSuccess(out());
					
					/*
					eventCoordinator().isTestRunning();
					
					if (eventCoordinator().isInitialisationStarted())
					{
						STCTest test = test();
						
						logger().verbose(methodDesc, "Waiting for Test initialisation to complete...");
						
						while (!test.initialised)
						{	
							eventCoordinator().isTestRunning();
							try{Thread.sleep(500);}catch(Throwable t){}
						}
						
						if (!test.totalInitialisationFailure)
						{
							logger().log(methodDesc, "Test initialisation is complete");
							SCController.writeSuccess(out());
						}
						else
							throw new SCException(SCProtocol.TESTINI_ERR, "Total Initialisation Failure. All test users experienced one or more api failures during their initialisation sequence. Test has been stopped!");
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Test initialisation has not started!");
					*/
				}
				break;
	
				case SCProtocol.STC__STOP_TEST:
				{
					eventCoordinator().canUpdateTest();
					try
					{
						test().stop(methodDesc, false);
					}
					catch (SCException e)
					{
						test().badTest(methodDesc, "Test stop failed");
						
						stop();
					
						throw e;
					}
					SCController.writeSuccess(out());
				}
				break;
	
				case SCProtocol.STC__WAIT_FINALISATION:
				{
					eventCoordinator().isTestRunning();

					STCTest test = test();
					
					if (test.isFinalising() || test.stopRequested)
					{
						if (test.isFinalising())
							logger().verbose(methodDesc, "Waiting for test finalisation to complete...");
						else
							logger().verbose(methodDesc, "Waiting for currently active test users to complete, and then for test finalisation to complete...");

						eventCoordinator().waitForFinalisation(methodDesc);
						
						logger().log(methodDesc, "Test finalisation is complete");
						
						SCController.writeSuccess(out());
						
						if (test.autoTerminate)
							stop();
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Test finalisation has not been initiated (Test stop has not been requested)");
				}
				break;
				
				case SCProtocol.STC__WAIT_STOP_REQUESTED:
				{
					int timeout = in().readInt();
					
					eventCoordinator().isTestRunning();
					
					STCTest test = test();
					
					if (test.initialised)
					{
						logger().verbose(methodDesc, "Waiting for Test-Stop to be requested" + (timeout > 0 ? (" (Timeout: " + timeout + " ms)") : "") + "...");
						
						int elapsedTime = 0;
						long startTime = System.currentTimeMillis();
						int sleep = 600;

						while (!test.stopRequested)
						{
							try
							{
								Thread.sleep(sleep);
							}
							catch(InterruptedException e)
							{
								throw new SCException(SCProtocol.INTERNAL_ERR, "Interrupted while waiting for Test-Stop to be requested.", e);
							}

							if (!test.stopRequested)
							{
								if (timeout > 0 && (elapsedTime += sleep) >= timeout)
									throw new SCException(SCProtocol.TIMEOUT_ERR, "Timed-out after " + (System.currentTimeMillis() - startTime) + " ms waiting for Test-Stop to be requested.");
								
								eventCoordinator().isTestRunning();
							}
						}
						
						logger().log(methodDesc, "Test-Stop has been requested");
					
						SCController.writeSuccess(out());
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Test initialisation has not completed");
				}
				break;
				
				case SCProtocol.STC__WAIT_STOP_COMPLETED:
				{
					int timeout = in().readInt();
					
					eventCoordinator().isTestRunning();
					
					STCTest test = test();
					
					if (test.initialised)
					{
						logger().verbose(methodDesc, "Waiting for Test-Stop to complete" + (timeout > 0 ? (" (Timeout: " + timeout + " ms)") : "") + "...");
						
						int elapsedTime = 0;
						long startTime = System.currentTimeMillis();
						int sleep = 600;
						
						while (!test.stopCompleted)
						{
							try
							{
								Thread.sleep(sleep);
							}
							catch(InterruptedException e)
							{
								throw new SCException(SCProtocol.INTERNAL_ERR, "Interrupted while waiting for Test-Stop to complete.", e);
							}

							if (!test.stopCompleted)
							{
								if(timeout > 0 && (elapsedTime += sleep) >= timeout)
									throw new SCException(SCProtocol.TIMEOUT_ERR, "Timed-out after " + (System.currentTimeMillis() - startTime) + " ms waiting for Test-Stop to complete.");
								 
								eventCoordinator().isTestRunning();
							}
						}
						
						logger().log(methodDesc, "Test-Stop has completed");
						
						SCController.writeSuccess(out());
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Test initialisation has not completed");
				}
				break;
				
				case SCProtocol.STC__GET_RUNNING:
				{
					boolean running = false;
					boolean interactive = in().readInt() == 0 ? false : true;

					if (interactive)
					{
						try
						{
							eventCoordinator().canUpdateTest();
							running = true;
						}
						catch (SCException e){}
					}
					else
						running = !eventCoordinator().getTest().isFinalised();
						
					SCController.returnInt(out(), running ? 1 : 0);
				}
				break;

				case SCProtocol.STC__START_SEGMENT:
				{
					String name = SCController.receiveString(in());
					
					if (name.length() > 0)
					{
	    				eventCoordinator().canUpdateTest();

    					STCTest test = test();
    					
    					if (!test.isSegmentStarted(name, STPPDB.SEGMENT_TYPE_MANUAL, 0))
    					{
    						test.startSegment(methodDesc, name, STPPDB.SEGMENT_TYPE_MANUAL, STPPDB.SEGMENT_PRIORITY_MANUAL, 1, 1, test.stppdbHarness.getRunId(), 0, test.estimatedEngineTime(), test.getMainLoopRunCount(), test.getMainLoopFailsCount());
    						
    						engineConnector().injectUserMessage(logger(), EngineConnector.SEGMENT_START_CARRIER_MESSAGE, test.estimatedEngineTime(), EventCoordinator.constructSegmentCarrierString(name, STPPDB.SEGMENT_TYPE_MANUAL, STPPDB.SEGMENT_PRIORITY_MANUAL, 0, test.getMainLoopRunCount(), test.getMainLoopFailsCount()));

    						logger().log(methodDesc, "Segment '" + name + "' started");
    						
    						SCController.writeSuccess(out());
    					}
    					else
    						throw new SCException(SCProtocol.USEAGE_ERR, "A Segment named '" + name + "' is already started");
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Supplied Segment name is empty");
				}
				break;
				
				case SCProtocol.STC__FINISH_SEGMENT:
				{
					String name = SCController.receiveString(in());
					
					if (name.length() > 0)
					{
	    				eventCoordinator().canUpdateTest();

    					STCTest test = test();
    					
    					if (test.isSegmentStarted(name, STPPDB.SEGMENT_TYPE_MANUAL, 0))
    					{
    						test.finishSegment(methodDesc, name, STPPDB.SEGMENT_TYPE_MANUAL, STPPDB.SEGMENT_PRIORITY_MANUAL, test.stppdbHarness.getRunId(), 0, test.estimatedEngineTime(), test.getMainLoopRunCount(), test.getMainLoopFailsCount());
    						
    						engineConnector().injectUserMessage(logger(), EngineConnector.SEGMENT_FINISH_CARRIER_MESSAGE, test.estimatedEngineTime(), EventCoordinator.constructSegmentCarrierString(name, STPPDB.SEGMENT_TYPE_MANUAL, STPPDB.SEGMENT_PRIORITY_MANUAL, 0, test.getMainLoopRunCount(), test.getMainLoopFailsCount()));

    						logger().log(methodDesc, "Segment '" + name + "' finished");
    						
    						SCController.writeSuccess(out());
    					}
    					else
    						throw new SCException(SCProtocol.USEAGE_ERR, "No Segment named '" + name + "' is currently started");
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "Supplied Segment name is empty");
				}
				break;
				
				case SCProtocol.STC__STOP_AND_DESTROY:
				{
					STCTest test = test();
					
					eventCoordinator().stopTestControllerConnectionServer(methodDesc);
					
					while (test.isRunning() && !test.isFinalised())
					{
						if (test.isFinalising() || test.stopRequested)
						{
							if (test.isFinalising())
								logger().verbose(methodDesc, "Waiting for test finalisation to complete...");
							else
								logger().verbose(methodDesc, "Waiting for currently active test-users to complete, and then for test finalisation to complete...");

							eventCoordinator().waitForFinalisation(methodDesc);
						}
						else if (test.isInExecuteStage())
						{
							test.stop(methodDesc, false);
						}
						else if (eventCoordinator().isInitialisationStarted() && !test.initialised)
						{
							waitInitialisation(methodDesc);
						}
						else
							throw new SCException(SCProtocol.INTERNAL_ERR, "Test is in an unexpected state");
					}
					
					logger().log(methodDesc, "Test is finalised");
					
					SCController.writeSuccess(out());
					
					stop();
				}
				break;
				
				case SCProtocol.STC__START_DATACOLLECTION:
				{
					String name = SCController.receiveString(in());
					String client = SCController.receiveString(in());
					String dcHosts = SCController.receiveString(in());
					String counters = SCController.receiveString(in());
					int samplePeriod = in().readInt();
					int logLevel = in().readInt();
					boolean logToFile = in().readInt() != 0;
					boolean componentPerHost = in().readInt() != 0;
					String resultsDb = SCController.receiveString(in());
					String parentRunGuid = SCController.receiveString(in());
					
					componentPerHost = false;	// We still have a problem with componentPerHost mode.  OR DO WE ?!?!
					
					logger().debug(methodDesc, "Name:[" + name + "], Client:[" + client + "], Server:[" + dcHosts + "], Counters:[" + counters + "], Period:[" + samplePeriod + "], LogLevel:[" + logLevel + "], LogToFile:[" + logToFile + "], ComponentPerHost:[" + componentPerHost + "], STPPDB:[" + resultsDb + "], Parent:[" + parentRunGuid + "]");
					
					eventCoordinator().canCreateTest();
					
					String [] dataSourceHosts = new String[]{""};
					if (dcHosts != null && dcHosts.trim().length() > 0)
						dataSourceHosts = ScapaJapi.string2StringArray(dcHosts);
					
					DocumentHelper helper = new DocumentHelper();
					String taskXml = null;
					String componentName = null;
					int populationSize = 1;
					
					try
					{
						STCTest test = test();
						
						if (componentPerHost)
						{
							for (int i = 0; i<dataSourceHosts.length; i++)
							{
								componentName = Utilities.cleanForSea(dataSourceHosts[i]);
								
								if (componentName.equals(""))
									componentName = "localhost";
								
								componentName = "Host-" + i + "_" + componentName;
								
								DCTask hostModality = new DCTask(componentName, new String[]{dataSourceHosts[i]}, counters, logLevel, logToFile);
								
								taskXml = helper.convertDocumentToStringNoDTD(hostModality.getScapaPapiTestComponent().getDomElement().getOwnerDocument());
								
								test.addModality(methodDesc, componentName, 1, 0, 0, 1, 1, taskXml);
							}
						}
						else
						{
							populationSize = dataSourceHosts.length;
							
							componentName = populationSize > 1 ? "MultipleHosts" : Utilities.cleanForSea(dataSourceHosts[0]);
							if (componentName.equals(""))
								componentName = "localhost";
							
							DCTask hostModality = new DCTask(componentName, dataSourceHosts, counters, logLevel, logToFile);
							
							taskXml = helper.convertDocumentToStringNoDTD(hostModality.getScapaPapiTestComponent().getDomElement().getOwnerDocument());
							
							test.addModality(methodDesc, componentName, populationSize, 0, 0, populationSize, populationSize, taskXml);
						}
						
						ArrayList<Modality> modalities = test.getModalities();
						
						for (int i=0; i<modalities.size(); i++)
						{
							modalities.get(i).setDriveMode(methodDesc, Modality.PERIOD_MODE);
							modalities.get(i).setThinkTime(methodDesc, 100);
						}
						
						if (modalities.size() == 1 && populationSize > 1)
							modalities.get(0).setCount(populationSize);
						
						test.setTitleExplicit(name);
						//test.multiThreaded = false;
						
						if (resultsDb != null && !resultsDb.trim().equals(""))
						{
							String [] components = resultsDb.split("/");
							
							if (components.length == 2)
								test.setProjectSnapshot(components[0], components[1]);
							else
								test.setResultFile(resultsDb);
						}
						
						if (parentRunGuid != null && !parentRunGuid.trim().equals(""))
						{
							try
							{
								test.setParentRunGuid(Long.parseLong(parentRunGuid));
							}
							catch (NumberFormatException ignore)
							{
								ignore.printStackTrace();
							}
						}
						
						if (client != null && !client.trim().equals(""))
						{
							String engineHost = "localhost";
							int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
							
							String [] components = client.split(":");
							
							if (components.length == 2)
							{
								if (components[0] != null && components[0].trim().length() > 0)
									engineHost = components[0];
								
								try
								{
									enginePort = Integer.parseInt(components[1]);
								}
								catch (Exception e){}
							}
							else
								engineHost = client;
							
							test.setInstance(new Host(engineHost, "sock", ""+enginePort));
						}
						
						startTest(methodDesc);
						
						waitInitialisation(methodDesc);
						
						for (int i=0; i<modalities.size(); i++)
							modalities.get(i).setDriveControl(methodDesc, samplePeriod/populationSize);
						
						logger().log(methodDesc, "Data-Collector test '" + name + "' started");
						
						SCController.writeSuccess(out());
					}
					catch (Exception e)
					{
						throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to create data-collection test '" + name + "'", e);
					}
				}
				break;
				
				case SCProtocol.STC_TELEGRAF_WRITER__CREATE:
				{
					String config = SCController.receiveString(in());
					int period = in().readInt();
					
	    			eventCoordinator().isTestCreated();
	    			
	    			int id = test().addTelegrafWriter(config, period);
	    			
    				logger().log(methodDesc, "Test configured - Telegraf Writer Created - Config:[" + config + "], Period:[" + period + "]");
    				
    				SCController.returnInt(out(), id);
				}
				break;
	
				case SCProtocol.STC_TELEGRAF_WRITER__DESTROY:
				{
					test().removeTelegrafWriter(in().readInt());
    				SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC_TELEGRAF_WRITER__EXCLUDE_CMP:
				{
					test().excludeComponentFromTelegrafWriter(in().readInt(), SCController.receiveString(in()), true);
    				SCController.writeSuccess(out());
				}
				break;

				case SCProtocol.STC_TELEGRAF_WRITER__INCLUDE_CMP:
				{
					test().excludeComponentFromTelegrafWriter(in().readInt(), SCController.receiveString(in()), false);
    				SCController.writeSuccess(out());
				}
				break;

				case SCProtocol.STC_TELEGRAF_WRITER__ON:
				{
					test().toggleTelegrafWriter(in().readInt(), true);
    				SCController.writeSuccess(out());
				}
				break;
				
				case SCProtocol.STC_TELEGRAF_WRITER__OFF:
				{
					test().toggleTelegrafWriter(in().readInt(), false);
    				SCController.writeSuccess(out());
				}
				break;

				case SCProtocol.STC_TELEGRAF_WRITER__SET_TAG:
				{
					test().setTagOnTelegrafWriter(in().readInt(), SCController.receiveString(in()), SCController.receiveString(in()));
					SCController.writeSuccess(out());
				}
				break;
				case SCProtocol.STC_TELEGRAF_WRITER__INCLUDE_TAG:
				{
					test().toggleTagOntelegrafWriter(in().readInt(), SCController.receiveString(in()), false);
					SCController.writeSuccess(out());
				}
				break;
				case SCProtocol.STC_TELEGRAF_WRITER__EXCLUDE_TAG:
				{
					test().toggleTagOntelegrafWriter(in().readInt(), SCController.receiveString(in()), true);
					SCController.writeSuccess(out());
				}
				break;

				default:
					handled = false;
			}
		}
		return handled;
	}
	
	private void validateTestBehaviour(String methodDesc) throws SCException
	{
		try
		{
			test().compile(methodDesc, null, false);
		}
		catch (CompileException e)
		{
			throw new SCException(SCProtocol.TESTCOMPILE_ERR, "Test behaviour is invalid - Failed to generate Scapa-Engine-Assembly code.", e);
		}
	}
	
	private void startTest(String methodDesc) throws SCException, IOException
	{
		STCTest test = null;
		
		eventCoordinator().canStartTest();

		try
		{
			test = test();
			
			eventCoordinator().createTestControllerConnectionServerSocket(methodDesc);	// Must be created before compilation because of TestControllerAutoConnect
			
			test.compile(methodDesc, null, true);
            
			EngineConnector ec = eventCoordinator().createEngineConnector(methodDesc);
			
            ec.setTheProgram(test.getTheProgram());

            ec.addNotificationListener(eventCoordinator().createNotificationListener());
			
			test.start(methodDesc);
			
			SCException engineInitialisationException = null;
			boolean engineCreated = false;
			
			synchronized(STCEventCoordinator.engineCreationSerialiser)
			{
				try
				{
					ec.createEngineInstance();
					engineCreated = true;
					logger().debug(methodDesc, "Created main Scapa-Test-Engine controller process.");
					
    			    ec.requestConfigure();
    			    logger().verbose(methodDesc, "Created all Scapa-Test-Engine processes.");
    			    
    			    test.prepareForInitialisation(methodDesc);
    			    eventCoordinator().startEngineThreads(methodDesc);
    			    
    			    logger().debug(methodDesc, "Prepared " + test.getClass().getSimpleName() + " object for test engine initialisation.");
    		        
    		        try
    		        {
    		        	eventCoordinator().startTestControllerConnectionServer(methodDesc);
    		        	
    		        	ec.programStart();
    		        	
    		        	long initialisationTimeout = 30000;
    		        	
    		        	logger().debug(methodDesc, "Test initialisation start requested - waiting up to " + initialisationTimeout + "ms for confirmation...");
    		        	
    		        	eventCoordinator().waitForInitialisationStart(initialisationTimeout);
    		        	
    		        	if (eventCoordinator().isInitialisationStarted())
    		        	{
		    		        logger().debug(methodDesc, "Test initialisation start confirmed.");
		    		        
		    		        logger().log(methodDesc, "Test started");
    		        	}
    		        	else
    		        	{
    		        		engineInitialisationException = new SCException(SCProtocol.TESTEXE_ERR, "Unexpected error starting test engine initialisation.");
    		        	}
    		        }
    				catch (EngineException e)
    				{
    					engineInitialisationException = new SCException(SCProtocol.TESTEXE_ERR, "Failed to start test engine initialisation.", e);
    				}
				}
				catch (ListenerException e)
				{
					engineInitialisationException = new SCException(SCProtocol.TESTDISTRIB_ERR, "Test engine listener connection failed!", e);
				}
				catch (EngineException e)
				{
					engineInitialisationException = new SCException(SCProtocol.TESTDISTRIB_ERR, "Test engine distribution failed!", e);
				}
			}

			if (engineInitialisationException != null)
			{
				eventCoordinator().stopTestControllerConnectionServer(methodDesc);
				
				test.runFailed(methodDesc);
				
				if (engineCreated)
				{
					
					try
					{
						ec.destroyEngineInstance();
					}
					catch (EngineException e)
					{
						logger().warning(methodDesc, "Failed to destroy engine instance after test initialisation failure (it may have alredy been destroyed)");
					}
				}
				
			
				throw engineInitialisationException;
			}
		}
		catch (CompileException e)
		{
			eventCoordinator().stopTestControllerConnectionServer(methodDesc);
			
			if (test != null)
				test.runFailed(methodDesc);
			
			throw new SCException(SCProtocol.TESTCOMPILE_ERR, "Failed to generate Scapa-Engine-Assembly code.", e);    	    					
		}
		catch (EngineException e)
		{
			eventCoordinator().stopTestControllerConnectionServer(methodDesc);
			
			if (test != null)
				test.runFailed(methodDesc);
			
			throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Failed to prepare test objects for test engine construction.", e);
		}
	}
	
	private void waitInitialisation(String methodDesc) throws SCException, IOException
	{
		eventCoordinator().isTestRunning();
		
		if (eventCoordinator().isInitialisationStarted())
		{
			STCTest test = test();
			
			logger().verbose(methodDesc, "Waiting for Test initialisation to complete...");
			
			while (!test.initialised)
			{	
				eventCoordinator().isTestRunning();
				try{Thread.sleep(500);}catch(Throwable t){}
			}
			
			if (!test.totalInitialisationFailure)
			{
				logger().log(methodDesc, "Test initialisation is complete");
			}
			else
				throw new SCException(SCProtocol.TESTINI_ERR, "Total Initialisation Failure. All test users experienced one or more api failures during their initialisation sequence. Test has been stopped!");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Test initialisation has not started!");
	}
}
