/*
 * Created on 18-Oct-2011
 */
package com.scapatech.controller;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.StringTokenizer;

import org.w3c.dom.Document;

import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.controller.testcontroller.STCTestController;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.utils.ScapaProcess;
import com.scapatech.utils.ScapaProcessException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.SubInvoker;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.Logger;
/**
 * @author Neil Sanderson
 */
public class SCConnection implements Runnable
{
	public SCController controller;
	Socket socket;
	public DataInputStream in = null;
	public DataOutputStream out = null;
	
	public boolean isTestController = false;
	
	Logger connectionLogger = null;

	public SCConnection(SCController controller, Socket socket)
	{
		this.controller = controller;
		this.socket = socket;
	}
	
	public void run()
	{
		String methodDesc = "awaitNextRequest";
		short requestId = 0;
		String requestName = null;
		
		boolean running = true;
		
		try
		{
    		in = new DataInputStream(socket.getInputStream());
    		out = new DataOutputStream(socket.getOutputStream());
		}
		catch (IOException e)
		{
			getLogger().error(methodDesc, "Unexpected failure creating socket data streams", e);
			running = false;
		}
		
		long requestCount = 0;

		while (running)
    	{
			methodDesc = "awaitNextRequest";
    		requestId = 0;
    		requestName = null;

			boolean broken = false;
			
			try
			{
				requestId = in.readShort();
						
	    		methodDesc = "processRequest#" + SCController.padIndex(++requestCount) + "(" + requestId + ":" +  (requestName = controller.scapi.getMethodName(requestId)) + ")";
	    		
	    		getLogger().debug(methodDesc, "Received request:[" + requestId + ":" + requestName + "]");
	    		
	    		if (	!controller.resultsDatabases.processRequest(methodDesc, this, requestId)
	    			&&	!controller.snapshotQueries.processRequest(methodDesc, this, requestId)
	    			&&	!SCProjectsHelper.processRequest(methodDesc, this, requestId)
	    			&&	!SCWorkspace.processRequest(methodDesc, this, requestId)
	    			&&	!controller.tasks.processRequest(methodDesc, this, requestId))
	    		{
	        		switch (requestId)
	    			{
		    			case SCProtocol.SC__DISCONNECT:
		    				getLogger().log(methodDesc, "Disconnected");
		    				running = false;
	    					break;
	
		    			case SCProtocol.SC__PING:
	    					getLogger().debug(methodDesc, "Ping");
	    					SCController.writeSuccess(out);
	    					break;
	    					
	    				case SCProtocol.SC__CREATE_TESTCONTROLLER:
	    				case SCProtocol.SC__CREATE_TESTCONTROLLER_INPROC:
	    					createTestController(methodDesc, in.readInt(), requestId == SCProtocol.SC__CREATE_TESTCONTROLLER_INPROC || SCController.ALWAYS_RUN_TESTCONTROLLERS_IN_PROCESS);
	    					SCController.writeSuccess(out);
	    					break;
	        			
	        			case SCProtocol.SC__CONNECT_TESTCONTROLLER_USING_ID:
	        				connectTestControllerFromTestID(methodDesc, SCController.receiveString(in), in.readInt());
	        				SCController.writeSuccess(out);
	        				break;
	        			
	        			case SCProtocol.SC__CONNECT_TESTCONTROLLER_USING_PORT:
	        				connectTestControllerFromPort(methodDesc, in.readInt(), in.readInt());
	        				SCController.writeSuccess(out);
	        				break;
	
	        			case SCProtocol.SC__VALIDATE_ENGINE_DISTRIBUTION:
	        				SCController.returnString(out, validateEngineDistribution(methodDesc, SCController.receiveString(in)));
	        				break;
	        			
	        			case SCProtocol.SC__SYNCH_EXEC_CMD:
	        			{
	        				ScapaProcess process = synchExec(methodDesc, SCController.receiveString(in), SCController.receiveString(in));
	        				
	        				SCController.returnInt(out, process.getReturnCode());
	        				SCController.sendString(out, process.getOutput());
	        				SCController.sendString(out, process.getError());

	        				break;
	        			}
	        				
	        			case SCProtocol.SC__SET_LOG_LEVEL:
	        			{
	        				int logLevel = in.readInt();
	        				getLogger().setLogLevel(logLevel);
	        				getLogger().log(methodDesc, "Controller logging level set to LogLevel:[" + logLevel + "]");
	        				SCController.writeSuccess(out);
	        				break;
	        			}
	        				
	        			case SCProtocol.SC__GET_LOG_LEVEL:
	        			{
	        				int logLevel = getLogger().getLogLevel();
	        				getLogger().log(methodDesc, "Retrieved Controller logging level - LogLevel:[" + logLevel + "]");
	        				SCController.returnInt(out, logLevel);
	        				break;
	        			}
	        				
	        			case SCProtocol.SC__RUN_SNAPSHOT:
	        				SCController.returnString(out, runSnapshot(methodDesc, SCController.receiveString(in)));
	        				break;
	        			
	        			case SCProtocol.SC__LOG:
	        				getLogger().tlog(methodDesc, SCController.receiveString(in), in.readInt());
	        				SCController.writeSuccess(out);
	        				break;
	        				
	        			case SCProtocol.SC__RUN_RESULTSDB_SNAPSHOT:
	        				SCController.returnString(out, runResultsDbSnapshot(methodDesc, SCController.receiveString(in), SCController.receiveString(in)));
	        				break;
	        				
	        			case SCProtocol.SC__UPGRADE:
	        				controller.upgradeWorkspace(methodDesc, this);
	        				SCController.writeSuccess(out);
	        				break;

	        			case SCProtocol.SC__NEEDS_UPGRADE:
	        				SCController.returnInt(out, controller.needsUpgrade(methodDesc) ? 1 : 0);
	        				break;
	        				
	        			case SCProtocol.SC__GET_TESTCONTROLLER_PORTS:
	        				SCController.returnString(out, getTestControllerPorts(methodDesc));
	        				break;
	        				
	        			case SCProtocol.SC__REG_TESTCONTROLLER:
	        				controller.registerTestController(this, controller.shProtocol(SCController.receiveString(in), false));
	        				SCController.writeSuccess(out);
	        				break;
	        				
	        			case SCProtocol.SC__GET_SECURITY_STATUS:
	        				SCController.returnInt(out, controller.getSecurityStatus(in.readInt() > 0 ? null : this));
	        				break;
	        				
	        			case SCProtocol.SC__CHANGE_PWD:
	        				controller.changePwd(this, controller.shProtocol(SCController.receiveString(in), false), controller.shProtocol(SCController.receiveString(in), false));
	        				SCController.writeSuccess(out);
	        				break;

	        			case SCProtocol.SC__GET_PWD_FILE_STATUS:
	        				SCController.returnInt(out, controller.getPwdFileStatus());
	        				break;

	        			case SCProtocol.SC__SET_PWD_FILE_STATUS:
	        				controller.setPwdFileStatus(this, controller.shProtocol(SCController.receiveString(in), false));
	        				SCController.writeSuccess(out);
	        				break;

	        			case SCProtocol.SC__UNLOCK:
	        				if (in.readInt() > 0)
	        					controller.unlockForTestControllers(controller.shProtocol(SCController.receiveString(in), false));
	        				else
	        					controller.unlock(this, controller.shProtocol(SCController.receiveString(in), false));
	        				SCController.writeSuccess(out);
	        				break;
	        				
	        			case SCProtocol.SC__LOCK:
	        				if (in.readInt() > 0)
	        					controller.lockForTestControllers();
	        				else
	        					controller.lock(this);
	        				SCController.writeSuccess(out);
	        				break;

	        			case SCProtocol.SC__AUTO_UNLOCK:
	        				controller.autoUnlock(this);
	        				SCController.writeSuccess(out);
	        				break;

	        			case SCProtocol.SC__AUTO_LOCK:
	        				controller.autoLock(this);
	        				SCController.writeSuccess(out);
	        				break;
	        				
	        			case SCProtocol.SC__CREATE_KEY:
	        				SCController.returnString(out, controller.createKey(this, SCController.receiveString(in)));
	        				break;
	        				
	        			case SCProtocol.SC__GET_KEYS:
	        				SCController.returnString(out, controller.getKeys(this));
	        				break;

	        			case SCProtocol.SC__GET_KEY_VALUE:
	        				SCController.returnString(out, controller.shProtocol(controller.getKeyValue(this, SCController.receiveString(in)), true));
	        				break;

	        			case SCProtocol.SC__SET_KEY_DESCRIPTION:
	        				controller.setKeyDescription(this, SCController.receiveString(in), SCController.receiveString(in));
	        				SCController.writeSuccess(out);
	        				break;

	        			case SCProtocol.SC__GET_KEY_DESCRIPTION:
	        				SCController.returnString(out, controller.getKeyDescription(this, SCController.receiveString(in)));
	        				break;

	        			case SCProtocol.SC__DELETE_KEY:
	        				controller.deleteKey(this, SCController.receiveString(in));
	        				SCController.writeSuccess(out);
	        				break;
	        				
	        			case SCProtocol.SC__EXPORT_KEY:
	        				SCController.returnString(out, controller.exportKey(this, SCController.receiveString(in), controller.shProtocol(SCController.receiveString(in), false)));
	        				break;

	        			case SCProtocol.SC__IMPORT_KEY:
	        				SCController.returnString(out, controller.importKey(this, SCController.receiveString(in), SCController.receiveString(in), controller.shProtocol(SCController.receiveString(in), false)));
	        				break;

	        			case SCProtocol.SC__ENCRYPT:
	        				SCController.returnString(out, controller.crypt(this, SCController.receiveString(in), controller.shProtocol(SCController.receiveString(in), false), true));
	        				break;

	        			case SCProtocol.SC__DECRYPT:
	        				SCController.returnString(out, controller.shProtocol(controller.crypt(this, SCController.receiveString(in), SCController.receiveString(in), false), true));
	        				break;
	        				
	        			case SCProtocol.SC__GET_CONNECTORS:
	        				SCController.returnString(out, getConnectors(methodDesc));
	        				break;
	        				
	        			case SCProtocol.SC__GET_COLLATORS:
	        				SCController.returnString(out, getCollators(methodDesc, SCController.receiveString(in)));
	        				break;
	        				
	        			case SCProtocol.SC__GET_MEDIATORS:
	        				SCController.returnString(out, getMediators(methodDesc, SCController.receiveString(in)));
	        				break;
	        				
	        			case SCProtocol.SC__GET_MEDIATOR_NAME:
	        				SCController.returnString(out,  getMediatorName(methodDesc, SCController.receiveString(in), SCController.receiveString(in)));
	        				break;
	        				
	        			case SCProtocol.SC__GET_MEDIATOR_DESCRIPTION:
	        				SCController.returnString(out,  getMediatorDescription(methodDesc, SCController.receiveString(in), SCController.receiveString(in)));
	        				break;
	        				
	        			case SCProtocol.SC__GET_MEDIATOR_IS_COLLATOR:
	        				SCController.returnInt(out, getMediatorIsCollator(methodDesc, SCController.receiveString(in), SCController.receiveString(in)) ? 1 : 0);
	        				break;

	        			case SCProtocol.SC__GET_MEDIATOR_IS_STOPPABLE:
	        				SCController.returnInt(out, getMediatorIsStoppable(methodDesc, SCController.receiveString(in), SCController.receiveString(in)) ? 1 : 0);
	        				break;
	        			
	        			case SCProtocol.SC__GET_MEDIATOR_IS_TIMEABLE:
	        				SCController.returnInt(out, getMediatorIsTimeable(methodDesc, SCController.receiveString(in), SCController.receiveString(in)) ? 1 : 0);
	        				break;

	        			default:
	        				broken = true;
	        				running = false;
	        				getLogger().error(methodDesc, "Connection terminated due to unrecognised or unsupported request code:[" + requestId + "-" + requestName + "]");
	    			}
	    		}
	    		
	   			if (!broken)
	   				getLogger().debug(methodDesc, "Completed request:[" + requestId + ":" + requestName + "]");
	    	}
    		catch (SCException e)	// Everything should throw an SCException to describe legitimate, but non-fatal, errors which should be reported back through the Scapa API
    		{
    	    	getLogger().error(methodDesc, "Failed", e);
    	    	
    	    	try
    	    	{
    	   			SCController.writeFailure(out, e.getType(), methodDesc + " Failed - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
    	    	}
	    		catch (IOException ioe)
	    		{
	    			getLogger().error(methodDesc, "Unexpected connection failure while sending failure response.", ioe);
	    			running = false;
	    		}
    		}
			catch (IOException e)
			{
    			getLogger().error(methodDesc, "Unexpected connection failure.", e);
    			running = false;
			}
    		catch (Throwable t)	// This should never really happen, but we'll log it anyway and abandon the connection.
    		{
    			getLogger().error(methodDesc, "Unexpected fatal exception - Connection terminated.", t);
    			running = false;
    		}
    	}
		
		try{if(in!=null)in.close();}catch(Throwable ignore){}
		try{if(out!=null)out.close();}catch(Throwable ignore){}
		try{if(socket!=null)socket.close();}catch(Throwable ignore){}
		
		controller.connectionFinished(methodDesc, this);
		
		getLogger().log(null, "Completed");
	}
	
	public Logger getLogger()
	{
		return connectionLogger == null ? controller.getLogger() : connectionLogger;
	}
	
    private void createTestController(String callingMethodDesc, int clientPort, boolean inProcess) throws SCException
    {
    	String methodDesc = callingMethodDesc + ".createTestController(ClientPort:[" + clientPort + "], InProcess:[" + String.valueOf(inProcess) + "])"; 
		
		if (clientPort > 0)
		{
			String clientHostName = ((InetSocketAddress)socket.getRemoteSocketAddress()).getHostName();
			
			try
			{
				boolean success = false;
				
				if (inProcess)
				{
	    			new STCTestController(controller, clientHostName, clientPort);
	    			success = true;
				}
				else
				{
					ArrayList<String> args = new ArrayList<String>();
					boolean debug = false;
					
					args.add("\"" + Utilities.getEnvironmentVariable("SCAPA_JRE_7_HOME", Utilities.stdPath("jre")) + "\\bin\\javaw.exe\"");
					args.add("-Xms40m");
					args.add("-Xmx" + Runtime.getRuntime().maxMemory()/1024/1024 + "m");
					if (debug)
						args.add("-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=1044");
					args.add("-classpath");
					args.add(controller.getTestControllerClasspath());
					args.add(STCTestController.class.getName());
					args.add("\"" + Utilities.getStdPath() + "\"");
					args.add("\"" + controller.getWorkspace() + "\"");
					args.add(String.valueOf(controller.getPort()));
					args.add(clientHostName);
					args.add(String.valueOf(clientPort));
					args.add(String.valueOf(getLogger().getLogLevel()));
					args.add(controller.createTestControllerToken());
					
					ScapaProcess sp = new ScapaProcess(args.toArray(new String[args.size()]));
 					
					/*
					ScapaProcess sp = new ScapaProcess(new String[]{	//"cmd",
																		//"/c",
																		//"start",
																		//"ScapaTestController",
																		"\"" + Utilities.getEnvironmentVariable("SCAPA_JRE_7_HOME", Utilities.stdPath("jre")) + "\\bin\\javaw.exe\"",
																		"-Xms40m",
																		"-Xmx" + Runtime.getRuntime().maxMemory()/1024/1024 + "m",
																		//"-Djava.library.path=\"" + System.getProperty("java.library.path") + ";;.\"",
																		//"-Djava.library.path=\"%SystemRoot%\\system32;%SystemRoot%;C:\\Program Files (x86)\\Scapa Platform\\scapaapi\\x64;;.\"",
																		"-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=1044",
																		"-classpath", 
																		controller.getTestControllerClasspath(), 
																		STCTestController.class.getName(), 
																		"\"" + Utilities.getStdPath() + "\"",
																		"\"" + controller.getWorkspace() + "\"",
																		String.valueOf(controller.getPort()),
																		clientHostName,
																		String.valueOf(clientPort),
																		String.valueOf(getLogger().getLogLevel()),
																		controller.createTestControllerToken()});
																		*/
					
					if (getLogger().getLogLevel() >= Logger.DEBUG)
						getLogger().debug(methodDesc, "TestController-Launch-Command:[" + sp.getArgsString() + "]");

					//sp.run(ScapaProcess.SYNC_MODE_EXIT);
					sp.run(ScapaProcess.SYNC_MODE_LAUNCH);
					
					if (!(success = sp.getReturnCode() == 0))
						throw new SCException(SCProtocol.INTERNAL_ERR, "TestController Creation Failed - Launch Command:[" + sp.getArgsString() + "] completed with non-zero exit code: " + sp.getReturnCode());
				}
				
				if (success)
					getLogger().log(methodDesc, "TestController created for 'connect-back' Client:[" + clientHostName + ":" + clientPort + "]");
			}
    		catch(Exception e)
    		{
    			throw new SCException(SCProtocol.INTERNAL_ERR, "TestController Creation Failed", e);
    		}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "TestController Creation Failed - Invalid client 'connect-back' port:[" + clientPort + "] specified");
    }
    
    private void connectTestControllerFromTestID(String callingMethodDesc, String testID, int uiPort) throws SCException
	{
    	try
    	{
			int testControllerPort = controller.getTestControllerPort(testID);	// Read the test-controller-controller port from the test controller's runtime file
	
			connectTestController(callingMethodDesc, describeTest(testID), testControllerPort, uiPort);
    	}
    	catch (Exception e)
    	{
    		throw new SCException(SCProtocol.INTERNAL_ERR, "Test Connection Failed - Test:[" + describeTest(testID) + "], Connect-Back-Port:[" + uiPort + "]", e);
    	}
	}
    
    private void connectTestControllerFromPort(String callingMethodDesc, int uiPort, int testControllerPort) throws SCException
	{
		connectTestController(callingMethodDesc, "TestController(port:" + testControllerPort + ")", testControllerPort, uiPort);
	}

    private void connectTestController(String callingMethodDesc, String testDesc, int testControllerPort, int uiPort) throws SCException
	{
		String methodDesc = callingMethodDesc + ".connectTestController";
		
		if (testControllerPort != 0)
		{
			Socket testControllerControllerSocket = null;
			DataOutputStream testControllerControllerOut = null;
			DataInputStream testControllerControllerIn = null;
			SCException exc = null;
			
			try
			{
				testControllerControllerSocket = new Socket((String)null, testControllerPort);
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.CONNECTIVITY_ERR, "Test Connection Failed - Test:[" + testDesc + "] is not running (no response from its associated port:[" + testControllerPort + "])");
			}
			
			try
			{
				boolean connect = true;
				
				testControllerControllerOut = new DataOutputStream(testControllerControllerSocket.getOutputStream());
				testControllerControllerIn = new DataInputStream(testControllerControllerSocket.getInputStream());
			
				testControllerControllerOut.writeShort(STCTestController.GET_CONTROLLER_CLIENTS);
				int len = testControllerControllerIn.readInt();
				
				if (len > 0)
				{
    				byte [] controllerClientsBytes = new byte[len];
					testControllerControllerIn.readFully(controllerClientsBytes, 0, len);
					
					testControllerControllerOut.writeShort(STCTestController.ALLOW_MULTIPLE_CLIENTS);
					boolean allowMultipleClients = testControllerControllerIn.readBoolean();

					if (!(connect = allowMultipleClients))
						exc = new SCException(SCProtocol.USEAGE_ERR, "Test Connection Failed - Test:[" + testDesc + "] is running, but is currently being controlled exclusively by a client on host:[" + new String(controllerClientsBytes) + "]");
				}
				
				if (connect)
				{
					testControllerControllerOut.writeShort(STCTestController.CONNECT_BACK);
					
					String uiHost = ((InetSocketAddress)socket.getRemoteSocketAddress()).getHostName();
				
					testControllerControllerOut.writeInt(uiHost.length());	// Send ui hostname length to test controller-controller
					testControllerControllerOut.write(uiHost.getBytes());	// Send ui hostname to test-controller-controller
					testControllerControllerOut.writeInt(uiPort);			// Send ui port number to test-controller-controller
					
					getLogger().log(methodDesc, "TestController:[" + testDesc + "] connected to Client:[" + uiHost + ":" + uiPort + "]");
				}
				
				testControllerControllerOut.writeShort(STCTestController.TERMINATE);	// Terminates the test-controller-controller (leaving the test-controller connected back to ui).
				testControllerControllerOut.flush();
			}
			catch (IOException e)
			{
				exc = new SCException(SCProtocol.CONNECTIVITY_ERR, "Test Connection Failed - Test:[" + testDesc + "] - Unexpected exception establishing connection to TestController.", e);
			}
			
			try{if(testControllerControllerIn!=null)testControllerControllerIn.close();}catch(Throwable ignore){}
			try{if(testControllerControllerOut!=null)testControllerControllerOut.close();}catch(Throwable ignore){}
			try{if(testControllerControllerSocket!=null)testControllerControllerSocket.close();}catch(Throwable ignore){}
			
			if (exc != null)
				throw exc;
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Test Connection Failed - Test:[" + testDesc + "] - Supplied TestController port is 0");
	}

    private String validateEngineDistribution(String callingMethodDesc, String engineDistribution) throws SCException
	{
    	String methodDesc = callingMethodDesc + ".validateEngineDistribution";
    	
    	try
    	{
			Document doc = new DocumentHelper().fetchDocumentFromXMLContainer(engineDistribution, false);
			
			new EngineConnector(getLogger()).validateDistribution(doc.getDocumentElement(), getLogger().getLogLevel() > 1);
			
			String validationReport = new DocumentHelper().convertDocumentToStringNoDTD(doc);
			
			getLogger().log(methodDesc, "Retrieved Engine-Distribution-Validation-Report:[" + validationReport + "]");
			
			return validationReport;
    	}
    	catch (Exception e)
    	{
    		throw new SCException(SCProtocol.INTERNAL_ERR, "Validate Engine-Distribution Failed.", e);
    	}
	}

    private ScapaProcess synchExec(String callingMethodDesc, String cmd, String workingDir) throws SCException
	{
    	String methodDesc = callingMethodDesc + ".synchExec";
    	
		ScapaProcess process = new ScapaProcess(new String[]{cmd}, new File(workingDir));
		
		try
		{
			process.run(ScapaProcess.SYNC_MODE_OUTPUT);
			
			getLogger().log(methodDesc, "Command execution completed - ProcessExitCode:[" + process.getReturnCode() + "]");
			
			return process;
		}
		catch (ScapaProcessException e)
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Command Execution Failed.", e);
		}
	}
    
    /**
     * @deprecated
     */
    private String runSnapshot(String methodDesc, String snapshotPath) throws SCException
	{
    	methodDesc += ".runSnapshot";
    	
    	String runGuid = null;
    	
    	try
    	{
			File f = new File(snapshotPath);
			
			if (f.isFile())	// The Snapshot is identified by a full file path which means it will be executed in 'Standalone' mode, i.e. outwith the control of any containing Project.
			{
				runGuid = SCProjectsHelper.runSnapshot(methodDesc, this, f, null, null);
			}
			else	// The Snapshot is identified by a snapshot path (just a Project name and Snapshot id), which means it will be executed in 'Project-Control' mode.
			{
				String [] components = SCResultsDatabases.getResultsDBWorkspacePathComponents(snapshotPath);
				
				if (components[1].indexOf(".") < 0)
					components[1] = components[1] + "." + SCController.SNAPSHOT_FILE_EXTENSION;
				
				runGuid = SCProjectsHelper.runResultsDbSnapshot(methodDesc, this, components[0], components[1], "");
			}
			
			getLogger().log(methodDesc, "Execution of Snapshot:[" + snapshotPath + "] has been started - New RunGuid:[" + runGuid + "]");
			
			return runGuid;
    	}
    	catch (Exception e)
    	{
    		throw new SCException(SCProtocol.INTERNAL_ERR, "Run Snapshot:[" + snapshotPath + "] Failed.", e);
    	}
	}
    
    private String runResultsDbSnapshot(String methodDesc, String resultsDbPath, String snapshotId) throws SCException
	{
    	methodDesc += ".runResultsDbSnapshot";
    	
    	String runGuid = null;
    	
    	try
    	{
			File f = new File(resultsDbPath);
			
			if (f.isFile())
			{
				// The ResultsDb is identified by a full file path which means it will be executed in 'Standalone' mode, i.e. outwith the control of any containing Project.
				runGuid = SCProjectsHelper.runSnapshot(methodDesc, this, f, null, snapshotId);
			}
			else
			{
				// The ResultsDb is identified by a Workspace relative path (just a Project name and ResultsDb id), which means it will be executed in 'Project-Control' mode.
				String [] components = SCResultsDatabases.getResultsDBWorkspacePathComponents(resultsDbPath);
				runGuid = SCProjectsHelper.runResultsDbSnapshot(methodDesc, this, components[0], components[1], snapshotId);
			}
			
			if (Utilities.isBlank(snapshotId))
				getLogger().log(methodDesc, "Execution of the (one) Snapshot in Results-Database:[" + resultsDbPath + "] has been started - New RunGuid:[" + runGuid + "]");
			else
				getLogger().log(methodDesc, "Execution of Snapshot:[" + snapshotId + "] in Results-Database:[" + resultsDbPath + "] has been started - New RunGuid:[" + runGuid + "]");
			
			return runGuid;
    	}
    	catch (Exception e)
    	{
    		throw (e instanceof SCException) ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Run Snapshot:[" + resultsDbPath + "] Failed.", e);
    	}
	}
    
    private String getUniqueRunName(ScapaJapiTestController tc) throws ScapaJapiException
	{
		ArrayList<String> allUsedNames = new ArrayList<String>();
		
		ScapaJapiDatabaseConnection db = tc.databaseConnect();
		//ScapaJapiTestControllerQuery usedNames = tc.createResultsQuery("SELECT Name FROM Runs WHERE ParentRunId IS NULL");
		ScapaJapiDatabaseQueryResult usedNames = db.query("SELECT Name FROM Runs WHERE ParentRunId IS NULL", false);
		
		int namesCount = usedNames.getRowCount();
		int nameIndex = namesCount + 1;
		String tmp;
		
		if (namesCount >= nameIndex)
			nameIndex = namesCount + 1;
		
		for (int i=0; i<namesCount; i++)
		{
			//tmp = usedNames.getCellAsString(i, 0);
			tmp = usedNames.getCellValue(i, 0);
			
			if (!allUsedNames.contains(tmp))
				allUsedNames.add(tmp);
		}
		
		usedNames.destroy();

		namesCount = allUsedNames.size();
		int i=0;
		
		String newName = SCProjectsHelper.RUN_TYPE + "#" + nameIndex;
		
		while (i < namesCount)
			if (newName.equals(allUsedNames.get(i)))
			{
				i = 0;
				newName = SCProjectsHelper.RUN_TYPE + "#" + ++nameIndex;
			}
			else
				i++;
		
		// Final, probably unnecessary, double-check
		boolean unique = false;
		while (!unique)
		{
			//ScapaJapiTestControllerQuery useCount = tc.createResultsQuery("SELECT Count(RunId) FROM Runs WHERE Name='" + newName + "' AND ParentRunId IS NULL");
			ScapaJapiDatabaseQueryResult useCount = db.query("SELECT Count(RunId) FROM Runs WHERE Name='" + newName + "' AND ParentRunId IS NULL", false);
			
			if (!(unique = Integer.parseInt(useCount.getCellValue(0, 0)) == 0))
				newName = SCProjectsHelper.RUN_TYPE + "#" + ++nameIndex;
			
			useCount.destroy();
		}
		
		db.destroy();
		
		return newName;
	}
    
    private String describeTest(String testID)
    {
		try
		{
			String description = testID;
			int index = 0;
			StringTokenizer st = new StringTokenizer(testID, "_");
			
			while (st.hasMoreTokens())
				switch (index++)
				{
					case 0:
						description = st.nextToken();
						break;
					case 1:
						description += " - Started: " + new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss").format(new Date(Long.parseLong(st.nextToken())));
						break;
					default:
						st.nextToken();	// discard
				}
			
			return description;
		}
		catch (Exception e){}
			
		return testID;
	}
    
    private String getTestControllerPorts(String methodDesc)
    {
    	StringBuffer ports = new StringBuffer();
    	int port;
    	boolean started = false;
		File [] runningTests = new File(controller.getWorkspace() + "\\" + SCController.RUNNING_TESTS_DIRECTORY).listFiles(new FileExtensionFilter(SCController.RUNTIME_FILE_EXTENSION));
		
		//Socket testControllerControllerSocket;
		
		for (int i=0; i<runningTests.length; i++)
		{
			try
			{
				port = controller.getTestControllerPort(runningTests[i]);
				if (started)
					ports.append(",");	
				ports.append(port);
				started = true;
			}
			catch (Exception ignore){}

			/*
			boolean running = false;
			
			try
			{
				testControllerControllerSocket = new Socket((String)null, controller.getTestControllerPort(runningTests[i]));
				
				try
				{
					DataOutputStream testControllerControllerOut = new DataOutputStream(testControllerControllerSocket.getOutputStream());
				
					try
					{
						testControllerControllerOut.writeShort(STCTestController.TERMINATE);
						
						running = true;
					}
					catch (Exception e){}
					
					testControllerControllerOut.close();
				}
				catch (Exception e){};
				
				testControllerControllerSocket.close();
			}
			catch (Exception e){}
			
			if (!running)
				runningTests[i].delete();
			*/
		}

    	return ports.toString();
    }
    
    private String getConnectors(String methodDesc)
    {
    	methodDesc += ".getConnectors";
    	
    	StringBuffer connectorsList = new StringBuffer();
    	
   		String[] list = new File(Utilities.stdPath("applications")).list();	// A list of names of folders within the applications (connectors) folder

		if (list != null)
		{
    		boolean firstItem = true;

    		for (int i=0; i<list.length; i++)
    		{
    			if (!list[i].equals("CVS"))	// This should never be an issue with an installed Scapa, only when running from a Scapa development environment.
    			{
    				connectorsList.append((firstItem?"":",") + list[i]);
    				
    				firstItem = false;
    			}
    		}
		}
		
		String connectors = connectorsList.toString();
		getLogger().log(methodDesc, "Connectors:[" + connectors + "]");
		return connectors;
    }

    private String getCollators(String methodDesc, String connectorId) throws SCException
    {
    	methodDesc += ".getCollators(" + connectorId + ")";
    	
    	Application connector = controller.getApplication(connectorId);
    	
    	StringBuffer collatorsList = new StringBuffer();
    	
   		ArrayList subInvokers = connector.getCollators();
    		
		for (int i=0; i<subInvokers.size(); i++)
			collatorsList.append((i==0?"":",") + ((SubInvoker)subInvokers.get(i)).getId());
    	
    	String collators = collatorsList.toString();
    	getLogger().log(methodDesc,  "Collators:[" + collators + "]");
    	return collators;
    }
    
    private String getMediators(String methodDesc, String connectorId) throws SCException
    {
    	methodDesc += ".getMediators(" + connectorId + ")";
    	
    	Application connector = controller.getApplication(connectorId);
    	
    	StringBuffer mediatorsList = new StringBuffer();
    	
   		ArrayList subInvokers = connector.getMediators();
    		
		for (int i=0; i<subInvokers.size(); i++)
			mediatorsList.append((i==0?"":",") + ((SubInvoker)subInvokers.get(i)).getId());
    	
    	String mediators = mediatorsList.toString();
    	getLogger().log(methodDesc,  "Mediators:[" + mediators + "]");
    	return mediators;
    }
    
    private String getMediatorName(String methodDesc, String connectorId, String mediatorId) throws SCException
    {
    	methodDesc += "getMediatorName(" + connectorId + ", " + mediatorId + ")";
    	
    	String name = getSubInvoker(connectorId, mediatorId).getName();
    	
    	getLogger().log(methodDesc,  "Name:[" + name + "]");
    	
    	return name;
    }
    	
    private String getMediatorDescription(String methodDesc, String connectorId, String mediatorId) throws SCException
    {
    	methodDesc += "getMediatorDescription(" + connectorId + ", " + mediatorId + ")";
    	
    	String description = getSubInvoker(connectorId, mediatorId).getDescription();
    	
    	getLogger().log(methodDesc,  "Description:[" + description + "]");
    	
    	return description;
    }
    
    private boolean getMediatorIsCollator(String methodDesc, String connectorId, String mediatorId) throws SCException
    {
    	methodDesc += "getMediatorIsCollator(" + connectorId + ", " + mediatorId + ")";
    	
    	boolean isCollator = !getSubInvoker(connectorId, mediatorId).isMediator();
    	
    	getLogger().log(methodDesc,  "Is-Collator:[" + isCollator + "]");
    	
    	return isCollator;
    }
    
    /* Probably these functions should all be public (they're useful from inside the Controller without having to access them by looping-back through the Scapa API
     *  For now though i only really need this one.
     */
    public boolean getMediatorIsStoppable(String methodDesc, String connectorId, String mediatorId) throws SCException
    {
    	methodDesc += "getMediatorIsStoppable(" + connectorId + ", " + mediatorId + ")";
    	
    	//boolean isStoppable = !getSubInvoker(connectorId, mediatorId).isMediator();
    	boolean isStoppable = "com.scapatech.web.collator.capture".contains(mediatorId);
    	
    	getLogger().log(methodDesc,  "Is-Stoppable:[" + isStoppable + "]");
    	
    	return isStoppable;
    }

    private boolean getMediatorIsTimeable(String methodDesc, String connectorId, String mediatorId) throws SCException
    {
    	methodDesc += "getMediatorIsTimeable(" + connectorId + ", " + mediatorId + ")";
    	
    	//boolean isTimeable = !getSubInvoker(connectorId, mediatorId).isMediator();
    	boolean isTimeable = "com.scapatech.web.collator.capture".contains(mediatorId);
    	
    	getLogger().log(methodDesc,  "Is-Timeable:[" + isTimeable + "]");
    	
    	return isTimeable;
    }

    private SubInvoker getSubInvoker(String connectorId, String mediatorId) throws SCException
    {
		Application app = controller.getApplication(connectorId);
		
		SubInvoker si = app.getSubInvoker(mediatorId, false);
		if (si == null)
			si = app.getSubInvoker(mediatorId, true);
    	
    	if (si == null)
    		throw new SCException(SCProtocol.USEAGE_ERR, "No such Mediator '" + mediatorId + "' in Connector '" + connectorId + "'");
    	
    	return si;
    }
}
