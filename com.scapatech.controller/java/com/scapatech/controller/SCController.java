/*
 * Created on 06-Oct-2011
 */
package com.scapatech.controller;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.ServerSocket;
import java.net.SocketTimeoutException;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.sqlite.SQLiteConfig;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.projects.SCLegacyProject;
import com.scapatech.controller.projects.SCProject;
import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.ScapaBoostException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

/**
 * @author Neil Sanderson
 */
public class SCController implements Runnable
{
	public static final boolean ALWAYS_RUN_TESTCONTROLLERS_IN_PROCESS = false;
	
	public static final String SCAPA_CONTROLLER_NAME 	= "ScapaController";
	
	public static final String RUNNING_TESTS_DIRECTORY 	= "running";
	public static final String RUNTIME_FILE_EXTENSION 	= "test";
	
	public static final String RESULTS_DIRECTORY		= "results";	// legacy results files (from Scapa 3)
	public static final String RESULTS_FILE_EXTENSION 	= "db";			// legacy results files (from Scapa 3)
	
	public static final String TASKS_DIRECTORY			= "tasks";
	public static final String TASK_FILE_EXTENSION		= "task";
	
	public static final String PROJECTS_DIRECTORY				= "projects";
	public static final String PROJECT_FILE_EXTENSION			= "prj";
	public static final String SNAPSHOT_FILE_EXTENSION			= "snp";
	public static final String TEST_STPPDB_FILE_EXTENSION		= "tdb";
	public static final String RESULTSDB_FILE_EXTENSION			= "rdb";
	
	public static final String LEGACY_PROJECTS_DIRECTORY	= "legacy_projects";
	
	public static final String [] workspaceLocationEnv = new String[]{"SCAPA_CONTROLLER_WORKSPACE", "PROGRAMDATA", "ALLUSERSPROFILE", "USERPROFILE", "SCAPA_INST", "HOMEDRIVE"};
	
	public static final String STANDARD_TEMPLATES_PROJECT_ID	= "%%%__STANDARD_TEMPLATES__%%%";
	public static final String STANDARD_TEMPLATES_PROJECT_FILENAME	= "stdtmpl.prj";

	public static final String CUSTOM_TEMPLATES_PROJECT_ID	= "%%%__CUSTOM_TEMPLATES__%%%";
	public static final String CUSTOM_TEMPLATES_PROJECT_FILENAME	= "custmpl.prj";
	
	public static final String	SECURITY_DB_FILENAME = "sec.db";
	public static final String	PWD_FILENAME = "sec.sec";
	public static final int		SECURITY_STATUS_NONE = 0;
	public static final int		SECURITY_STATUS_LOCKED = 1;
	public static final int		SECURITY_STATUS_UNLOCKED = 2;
	public static final String	SEC_ETERNAL = "7396232A-BAA6-4BA5-8F64-6937E6F6DD88";
	
	static ThreadGroup threadGroup = new ThreadGroup(SCAPA_CONTROLLER_NAME);
	
	public ScapaJapi scapi;
	public Logger logger;
	
	public SCResultsDatabases resultsDatabases;
	
	SCSnapshotQueries snapshotQueries;
	SCTasks tasks;
	
	String workspace;
	
	int port = SCProtocol.SC_DEFAULT_PORT;
	
	boolean ok = true;
	
	String stppdbPath = null;
	
	boolean tmpController = false;	// A tmpController terminates itself when it has no more active connections 
	Hashtable<SCConnection, Thread>activeConnections = new Hashtable<SCConnection, Thread>();
	boolean paused = false;
	
	Hashtable<String, Application> applications = new Hashtable<String, Application>();
	
	Connection enccon = null;
	int secId = 0;
	int secMskId = 0;
	
	ArrayList<SCConnection> unlckdConns = new ArrayList<SCConnection>();
	
	boolean autoUnlocked = false;
	boolean unlockedForTestControllers = false;
	
	ArrayList<Long> launchedTestControllers = new ArrayList<Long>();
	
	public static void main(String[] args)
    {
		SCController sc = new SCController(args);
		
		if (sc.ok)
			sc.run();
		
		System.exit(sc.ok ? 0:1);
    }
    
    public SCController(String []args)
    {
    	scapi = new ScapaJapi();
    	
    	if (ok)
    	{
	    	resultsDatabases = new SCResultsDatabases(this);
	    	snapshotQueries = new SCSnapshotQueries(this);
	    	tasks = new SCTasks();
	    	
	    	logger = new FileLogger(SCAPA_CONTROLLER_NAME);
	    	int argsCount = 4;
	    	
	    	try 
			{	
				logger.setLogLevel(args[3].equalsIgnoreCase("NULL") ? logger.getLogLevel() : Integer.parseInt(args[3]));	// try to pick up the log level as early as possible
			}
			catch(Exception e){}
	    	logger.log(SCAPA_CONTROLLER_NAME, "LogLevel: [" + logger.getLogLevel() + "] (0=ERROR, 1=WARNING, 2=INFO, 3=VERBOSE, 4=DEBUG)");
	    	
			if (args.length != argsCount && args.length != 0)
			{
				logger.error(SCAPA_CONTROLLER_NAME, "Invalid command-line arguments. There must be 0 or " + argsCount + " arguments. In the latter case they must specify RootDir, Workspace, Port and LogLevel in that order. Use \"NULL\" for any argument to use application default value");
				ok = false;
			}
			else
			{
				try
				{
					String rnd = scapi.shNewKey("" + (System.currentTimeMillis() + hashCode()));
					secMskId = scapi.shCacheKey(Utilities.getDigest(rnd), rnd);
					
					for (int i=0; i<argsCount; i++)
					{
						String value = null;
						
						if (args.length > i)
							value = args[i].equalsIgnoreCase("NULL") ? null : args[i];
						
						switch (i)
						{
							case 0:
								
								if (value == null)
									Utilities.setStdPath(Utilities.getEnvironmentVariable(Utilities.SCAPA_ROOT_ENVAR, null));
								else
									Utilities.setStdPath(value);
								
								logger.log(SCAPA_CONTROLLER_NAME, "RootDir: [" + Utilities.getStdPath() + "]");
								
								break;
								
							case 1:
						    	if (value == null)
						    	{
						    		int envIndex = 0;
						    		
						    		while (workspace == null && envIndex < workspaceLocationEnv.length)
						    		{
						    			String msgBase = "Determining default workspace location. Checking environment variable " + workspaceLocationEnv[envIndex];
						    			
						    			workspace = Utilities.getEnvironmentVariable(workspaceLocationEnv[envIndex], null);
						    			
						    			if (workspace != null)
						    			{
						    				msgBase += ". Value = \"" + workspace + "\"";
						    				
						    				workspace = workspace + (workspace.endsWith("\\") || workspace.endsWith("/") ? "" : "\\") + "Scapa\\Controller";
						    				
						    				if (!createWorkspace(workspace))
						    				{
						    					workspace = null;
						    					logger.warning(SCAPA_CONTROLLER_NAME, msgBase + ". Not suitable. Cannot create workspace structure.");
						    				}
						    				else
						    					logger.log(SCAPA_CONTROLLER_NAME, msgBase + ". Succeeded. Workspace is valid.");
						    			}
						    			else
						    				logger.log(SCAPA_CONTROLLER_NAME, msgBase + ". Not Found.");
						    			
						    			envIndex++;
						    		}
						    		
						    		if (workspace == null)
						    		{
						    			StringBuffer envDesc = new StringBuffer();
						    			
						    			for (envIndex=0; envIndex<workspaceLocationEnv.length; envIndex++)
						    				envDesc.append((envIndex > 0 ? ", " : "") + workspaceLocationEnv[envIndex]);
						    			
						    			logger.error(SCAPA_CONTROLLER_NAME, "Cannot determine default Scapa Controller workspace location from selection of standard Windows environment variables: (" + envDesc + ")");
						    			ok = false;
						    		}
						    	}
						    	else
						    	{
									workspace = value;
									
									if (!createWorkspace(workspace))
									{
										logger.error(SCAPA_CONTROLLER_NAME, "Specified workspace: \"" + workspace + "\" is not suitable. Cannot create workspace structure.");
										ok = false;
									}
						    	}
						    	
						    	logger.log(SCAPA_CONTROLLER_NAME, "Workspace: [" + workspace + "]");
						    	
								break;
							case 2:
								
								if (value != null)
									try
									{
										port = Integer.parseInt(value);
									}
									catch(Exception e)
									{
										logger.warning(SCAPA_CONTROLLER_NAME, "Unable to parse argument " + i + " (value: \"" + value + "\") as integer for port number. Default port will be used.");
									}
									
								logger.log(SCAPA_CONTROLLER_NAME, "Port: [" + port + "]");
								
								break;
								
							case 3:
	
								if (value != null)
									try
									{
										logger.setLogLevel(Integer.parseInt(value));
									}
									catch(Exception e)
									{
										logger.warning(SCAPA_CONTROLLER_NAME, "Unable to parse argument " + i + " (value: \"" + value + "\") as integer for log level. Default log level will be used.");
									}
								
								logger.log(SCAPA_CONTROLLER_NAME, "LogLevel: [" + logger.getLogLevel() + "] (0=ERROR, 1=WARNING, 2=INFO, 3=VERBOSE, 4=DEBUG)");
								
								break;
						}
					}
				}
				catch(Exception e)
				{
					logger.error(SCAPA_CONTROLLER_NAME, "Unexpected exception while parsing command-line arguments", e);
					ok = false;
				}
			}
    	}
		
		if (ok)
			logger.log(SCAPA_CONTROLLER_NAME, "Successfully Initialised!");
		else
			logger.error(SCAPA_CONTROLLER_NAME, "Initialisation Failed!");
    }
    
    public SCController(String name)
    {
    	tmpController = true;
    	
    	resultsDatabases = new SCResultsDatabases(this);
    	snapshotQueries = new SCSnapshotQueries(this);
    	
    	logger = new FileLogger(SCAPA_CONTROLLER_NAME + "_" + name); 
		workspace = "C:\\ProgramData\\Scapa\\Executor\\" + name;

		port = 0;
		
		if (!createWorkspace(workspace))
		{
			logger.error(SCAPA_CONTROLLER_NAME, "Specified workspace: \"" + workspace + "\" is not suitable. Cannot create workspace structure.");
			ok = false;
		}
		
		if (ok)
			logger.log(SCAPA_CONTROLLER_NAME, "Successfully Initialised!");
		else
			logger.error(SCAPA_CONTROLLER_NAME, "Initialisation Failed!");
	}
    
    public void setTmpController(boolean tmpController)
    {
    	this.tmpController = tmpController;
    }
    
	class Janitor implements Runnable
	{
		public void run()
		{
			int runningTestsSleepCount = 0;
			int snapshotsSleepCount = 0;
			
			while (ok)
			{
				if (runningTestsSleepCount++ >= 16)	// Clean running tests every 8 seconds (16 x 500ms)
				{
					runningTestsSleepCount = 0;
					SCWorkspace.cleanRunningTests(SCController.this);
				}
					
				if (snapshotsSleepCount++ >= 60)	// Clean snapshots every 30 seconds (60 x 500ms)
				{
					snapshotsSleepCount = 0;
					SCWorkspace.cleanSnapshots(SCController.this);
				}
				
				try{Thread.sleep(500);}catch(Exception e){ok=false;}
			}
		}
	}
	
    public void run()
	{
		String methodDesc = SCAPA_CONTROLLER_NAME + " - Main Service Loop";
		
		Thread janitorThread = null;
		
    	try
		{
    		logger.log(methodDesc, "Started");
    		
    		ServerSocket serverSocket = new ServerSocket(port);
			serverSocket.setSoTimeout(1500);
			port = serverSocket.getLocalPort();
			
			try
			{
    			Janitor janny = new Janitor();
    			
    			janitorThread = new Thread(threadGroup, janny);
    			janitorThread.setName(janny.getClass().getSimpleName() + ":" + janny.hashCode());
    			janitorThread.start();
			}
    		catch (Exception e)
			{
    			logger.error(SCAPA_CONTROLLER_NAME, "Unexpected exception starting " + Janitor.class.getSimpleName(), e);
    			ok = false;
			}
    		
    		if (ok)
    		{
	    		logger.log(methodDesc, "Listening for connection requests on port " + port + "...");
				
				while (ok)
				{
					try
					{
						if (paused)
							Thread.sleep(223);
						else
						{
							SCConnection connection = new SCConnection(this, serverSocket.accept());
							
							logger.log(methodDesc, "Received connection request - Created new connection: " + connection.getClass().getSimpleName() + ":" + connection.hashCode());
			
							Thread t = new Thread(threadGroup, connection);
							t.setName(connection.getClass().getSimpleName() + ":" + connection.hashCode());

							activeConnections.put(connection, t);
							
							t.start();
						}
					}
					catch (SocketTimeoutException e){}
					
					Enumeration<SCConnection> connections = activeConnections.keys();
					
					while (connections.hasMoreElements())
					{
						SCConnection connection = connections.nextElement();
						Thread t = activeConnections.get(connection);
						
						if (t == null || !t.isAlive())
							activeConnections.remove(connection);
					}

					if (activeConnections.size() == 0 && tmpController)
					{
						ok = false;
						logger.error(SCAPA_CONTROLLER_NAME, "No more active connections - Controller will terminate");
					}
				}
    		}
    		
    		try{if (serverSocket != null) serverSocket.close();}catch(Throwable ignore){}
		}
    	catch (Exception e)
		{
    		logger.error(SCAPA_CONTROLLER_NAME, "Unexpected fatal exception managing connections: [" + e.getClass().getSimpleName() + " (" + e.getMessage() + ")]");
		}
    	
    	ok = false;
    	
    	if (janitorThread != null)
    		try{janitorThread.join(1000);}catch(Exception ignore){}
    	
    	if (enccon != null)
    		try{enccon.close();}catch (Exception ignore){}
    	
    	logger.log(methodDesc, "Completed");
    	
    	try
    	{
    		((FileLogger)logger).close();
    	}
    	catch (Exception e){}
	}
    
	private boolean createWorkspace(String workspace)
	{
		//String methodDesc = SCAPA_CONTROLLER_NAME + " - createWorkspace";
		
		boolean success = false;
		
		File f = null;
		
		try
		{
			f = new File(workspace);
			
			if ((f.exists() || f.mkdirs()) && f.exists())
			{
				File customTemplates = new File(workspace + "\\" + SCController.CUSTOM_TEMPLATES_PROJECT_FILENAME);
				
				if (!customTemplates.exists())
				{
					File oldTemplates = new File(workspace + "\\wsptmpl.prj");
					
					if (oldTemplates.exists())
					{
						oldTemplates.renameTo(customTemplates);
						customTemplates = oldTemplates;
					}
					else
						SCProjectsHelper.createProject(SCAPA_CONTROLLER_NAME, this, CUSTOM_TEMPLATES_PROJECT_ID);
				}
				
				success = true;
				
				for (int i=0; i<4 && success; i++)
				{
					success = false;
					
					f = new File(workspace + "\\" + (i==0?RUNNING_TESTS_DIRECTORY:(i==1?RESULTS_DIRECTORY:(i==2?TASKS_DIRECTORY:PROJECTS_DIRECTORY))));
					
					if ((f.exists() || f.mkdirs()) && f.exists())
					{
						try
						{
							File t = File.createTempFile(SCAPA_CONTROLLER_NAME + "InitTest", null, f);
							
							if (t != null)
							{
								if (t.exists())
								{
									FileWriter writer = new FileWriter(t);
									writer.write("This is a temporary test file, created by the " + SCAPA_CONTROLLER_NAME + ". It can be ignored or deleted safely");
									writer.flush();
									writer.close();
									
									if (t.delete())
									{
										logger.log(SCAPA_CONTROLLER_NAME, "Successfully created and deleted workspace test file: \"" + t + "\"");
										success = true;
									}
									else
										logger.warning(SCAPA_CONTROLLER_NAME, "Failed to delete workspace test file : \"" + t + "\"");
								}
								else
									logger.warning(SCAPA_CONTROLLER_NAME, "Failed to create workspace test file : \"" + t + "\"");
							}
							else
								logger.warning(SCAPA_CONTROLLER_NAME, "Failed to create workspace test file in: \"" + f + "\"");
						}
						catch (Exception e)
						{
							logger.warning(SCAPA_CONTROLLER_NAME, "Failed to create workspace test file in: \"" + f + "\"", e);
						}
					}
				}
			}
			
			if (!success)
				logger.warning(SCAPA_CONTROLLER_NAME, "Failed to find or create workspace directory: \"" + f + "\"");
		}
		catch (Exception e)
		{
			logger.warning(SCAPA_CONTROLLER_NAME, "Unexpected exception creating workspace directory structure in \"" + workspace + "\"", e);				
		}
		
		return success;
	}
	
	public boolean needsUpgrade(String methodDesc) throws SCException
	{
		boolean legacy = false;
		
		File legacyProjectsDir = new File(workspace + "\\" + SCController.LEGACY_PROJECTS_DIRECTORY);
		
		if (!legacyProjectsDir.exists())
		{
			File projectsDir = new File(workspace + "\\" + SCController.PROJECTS_DIRECTORY);
			
			if (projectsDir.exists())
			{
				File [] projects = projectsDir.listFiles();
				boolean foundAProject = false;
				
				for (int i=0; i<projects.length && !foundAProject; i++)
				{
					if (foundAProject = projects[i].isDirectory() && new File(workspace + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projects[i].getName() + "\\.prj").exists())
					{	
						SCProject project = new SCProject(this, projects[i].getName());
						legacy = project.isLegacy(methodDesc);
						//SCProject.disconnectAll(methodDesc, project.getProjectOSFilePath(), false);
					}
				}
				
				if (!legacy)
				{
					File customTemplates = new File(workspace + "\\" + SCController.CUSTOM_TEMPLATES_PROJECT_FILENAME);
					
					if (customTemplates.exists())
					{
						SCLegacyProject custmplPrj = new SCLegacyProject(this, CUSTOM_TEMPLATES_PROJECT_ID);
						legacy = custmplPrj.confirmAsLegacy(methodDesc);
						//new SCLegacyProject(this, CUSTOM_TEMPLATES_PROJECT_ID).confirmAsLegacy(methodDesc);
					}
				}
			}
			else if (!projectsDir.mkdir())
				throw new SCException(SCProtocol.INTERNAL_ERR, "Unable to find (or create) "  + SCController.PROJECTS_DIRECTORY + " root folder in workspace");
		}
		
		return legacy;
	}
	
	public void upgradeWorkspace(String methodDesc, SCConnection conn) throws SCException
	{
		methodDesc += ".upgradeWorkspace";
		SCException exc = null;
		
		paused = true; // Stop Controller from accepting new connections

		try	// Wrap everything in a big try/catch so we can be pretty sure of reaching the end and setting pause = false again.
		{
			// Wait a few seconds for any other active connections to complete
			/*
			long start = System.currentTimeMillis();
			while(activeConnections.size() > (conn == null ? 0 : 1) && (System.currentTimeMillis() - start) < 4000)
				try{Thread.sleep(200);}catch(InterruptedException ignore){}

			if (activeConnections.size() > 0 && (conn == null || activeConnections.size() > 1 || activeConnections.get(conn) == null))
				exc = new SCException(SCProtocol.USEAGE_ERR, "Too many active connections detected");
			*/
			
			if (exc == null)
			{
				// First, handle the 'projects' root folder - upgrading this means renaming it to 'legacy_projects' and creating a new empty 'projects' folder.
				
				File legacyProjectsDir = new File(workspace + "\\" + SCController.LEGACY_PROJECTS_DIRECTORY);
				
				if (!legacyProjectsDir.exists())
				{
					File projectsDir = new File(workspace + "\\" + SCController.PROJECTS_DIRECTORY);
					
					if (projectsDir.exists())
					{
						File [] projects = projectsDir.listFiles();
						boolean foundAProject = false;
						
						for (int i=0; i<projects.length && !foundAProject; i++)
						{
							if (foundAProject = projects[i].isDirectory() && new File(workspace + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projects[i].getName() + "\\.prj").exists())
							{	
								SCProject project = new SCProject(this, projects[i].getName());
								boolean legacy = project.isLegacy(methodDesc);
								//SCProject.disconnectAll(methodDesc, project.getProjectOSFilePath(), false);
		
								if (legacy)
								{
									// We won't be able to rename the projects directory if there are active connections to any of the databases it contains.
									
									try
									{
										SCProject.disconnectAll(methodDesc, false);	// Disconnect all idle Project connections
										
										try
										{
											resultsDatabases.disconnectAllIdleConnections(methodDesc, conn);	// Disconnect all idle ResultsDb connections
										}
										catch (SCException e)
										{
											exc = new SCException(SCProtocol.USEAGE_ERR, "Active Results-Database connections detected", e);
										}
									}
									catch (Exception e)
									{
										exc = new SCException(SCProtocol.USEAGE_ERR, "Active Project database connections detected", e);
									}

									if (exc == null)
									{
										if (projectsDir.renameTo(legacyProjectsDir))
										{
											if (new File(workspace + "\\" + SCController.PROJECTS_DIRECTORY).mkdir())
											{
												logger.log(methodDesc, "Projects folder upgrade succeeded - Legacy " + SCController.PROJECTS_DIRECTORY + " root folder renamed to '"  + SCController.LEGACY_PROJECTS_DIRECTORY + "' and new empty " + SCController.PROJECTS_DIRECTORY + " root folder created.");
											}
											else
												exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to create new "  + SCController.PROJECTS_DIRECTORY + " root folder in workspace");
										}
										else
											exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to rename '" + SCController.PROJECTS_DIRECTORY + "' to '" + SCController.LEGACY_PROJECTS_DIRECTORY + "'");
									}
								}
								else
									logger.log(methodDesc, "Projects folder has already been upgraded (no action taken)");
							}
						}
					}
					else if (!projectsDir.mkdir())
						exc = new SCException(SCProtocol.INTERNAL_ERR, "Unable to find (or create) "  + SCController.PROJECTS_DIRECTORY + " root folder in workspace");
				}
				else
					logger.log(methodDesc, "Legacy "  + SCController.PROJECTS_DIRECTORY + " root folder '" + SCController.LEGACY_PROJECTS_DIRECTORY + "' already exists in workspace (no action taken)");
				
				if (exc == null)
				{
					// Second, handle/upgrade the Custom-Templates database
					
					File customTemplates = new File(workspace + "\\" + SCController.CUSTOM_TEMPLATES_PROJECT_FILENAME);
					
					if (customTemplates.exists())
					{
						SCLegacyProject legacyCustmplPrj = new SCLegacyProject(this, CUSTOM_TEMPLATES_PROJECT_ID);
						
						if (legacyCustmplPrj.confirmAsLegacy(methodDesc))
						{
				    		// Do the Custom Templates database upgrade (into a new, temporary project).
				    		
				    		SCProject upgradedCustmplPrj = null;
					    	String upgName = "%%%__CUSTOM_TEMPLATES_UPGRADED_TMP__%%%";
					    	
					    	// Find an unused name for the temporary project
					    	File upg = new File(getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + upgName);
					    	int index = 1;
					    	while (upg.exists())
					    	{
					    		upgName = "%%%__CUSTOM_TEMPLATES_UPGRADED_TMP_" + index++ + "__%%%";
					    		upg = new File(getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + upgName);
					    	}
					    	
					    	try
					    	{
					    		// Do the database upgrade
					    		
						    	upgradedCustmplPrj = SCProjectsHelper.projectFromName(this, upgName);
						    	upgradedCustmplPrj.createTables(methodDesc);
						    	
						    	ArrayList<SCException> toleratedExceptions = new ArrayList<SCException>();
						    	
						    	legacyCustmplPrj.dumpComponentsToProject(methodDesc, this, upgradedCustmplPrj, toleratedExceptions);
						    	
						    	legacyCustmplPrj.disconnectAll(methodDesc, legacyCustmplPrj.getProjectOSFilePath(), false);
						    	SCProject.disconnectAll(methodDesc, upgradedCustmplPrj.getProjectOSFilePath(), false);
					    	}
					    	catch (Throwable t)
					    	{
					    		exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to upgrade legacy Custom-Templates database", t);
					    	}
					    	
					    	if (exc == null && upgradedCustmplPrj != null)
					    	{
								// Make a backup of the legacy custom templates database (as a new project in the legacy_projects folder)
						    	
					    		String custmplBak = "%%%__CUSTOM_TEMPLATES_BACKUP__%%%";
						    	
						    	File bak = new File(workspace + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + custmplBak);
						    	index = 1;
						    	while (bak.exists())
						    	{
						    		custmplBak = "%%%__CUSTOM_TEMPLATES_BACKUP_" + index++ + "__%%%";
						    		bak = new File(workspace + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + custmplBak);
						    	}
						    	
						    	if (bak.mkdir())
						    	{
							    	File backupPrj = new File(bak.getPath() + File.separator + "." + SCController.PROJECT_FILE_EXTENSION);
							    	try
							    	{
							    		Utilities.copyFile(customTemplates, backupPrj);
							    	}
							    	catch (Throwable t)
							    	{
							    		exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to copy/backup legacy Custom-Templates project file '" + SCController.CUSTOM_TEMPLATES_PROJECT_FILENAME + "' to '" + custmplBak + "'", t);
							    	}
						    	}
						    	else
						    		exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to create backup legacy Custom-Templates project folder '"  + custmplBak + "' in workspace");
		
					    		if (exc == null)
					    		{
					    			// Copy the upgraded database (from the temporary project) over the original Custom Templates database	
					    			
					    			try
							    	{
							    		Utilities.copyFile(new File(upgradedCustmplPrj.getProjectOSFilePath()), customTemplates);
							    		
							    		logger.log(methodDesc, "Custom-Templates database '" + customTemplates.getPath() + "' upgraded successfully");
							    	}
							    	catch (Throwable t)
							    	{
							    		exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to copy upgraded Custom-Templates project file '" + upgName + "\\." + SCController.PROJECT_FILE_EXTENSION + "' to '" + SCController.CUSTOM_TEMPLATES_PROJECT_FILENAME + "'", t);
							    	}
					    		}
					    	}
					    	
					    	// Delete the temporary project
					    	try
					    	{
						    	if (conn != null && upgradedCustmplPrj != null)
						    		SCProjectsHelper.deleteProject(methodDesc, conn, upgName);
						    	else if (upg.exists()) 
						    		Utilities.deleteFile(upg);
					    	}
					    	catch (Throwable t)
					    	{
					    		logger.warning(methodDesc, "Failed to delete temporary, upgraded, Custom-Templates project '" + upgName + "'", t);
					    	}
						}
						else
							logger.log(methodDesc, "Custom-Templates database '" + customTemplates.getPath() + "' has already been upgraded (no action taken)");
					}
				}
				
				if (exc == null)
				{
					// Finally we'll move the legacy results files (the ones in the Project's results folder) into their own archive legacy project 
					
					File legacyResultsDir = new File(workspace + "\\" + SCController.RESULTS_DIRECTORY);
					
					if (legacyResultsDir.exists())
					{
						File [] legacyStppdbFiles = legacyResultsDir.listFiles();
						
						if (legacyStppdbFiles.length > 0)
						{
				    		String resultsBak = "%%%__LEGACY_RESULTS_BACKUP__%%%";
					    	
					    	File bak = new File(workspace + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + resultsBak);
					    	int index = 1;
					    	while (bak.exists())
					    	{
					    		resultsBak = "%%%__LEGACY_RESULTS_BACKUP__" + index++ + "__%%%";
					    		bak = new File(workspace + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + resultsBak);
					    	}
					    	
					    	SCLegacyProject legacyResultsProject = new SCLegacyProject(this, resultsBak);
					    	legacyResultsProject.createTables(methodDesc);
					    	
					    	File sourceFile, targetFile;
					    	boolean live = false;
					    	SCException resultsException = null;
					    	
							for (int i=0; i<legacyStppdbFiles.length; i++)
							{
								String name = legacyStppdbFiles[i].getName();
								if (name.endsWith(".db"))
								{
									sourceFile = new File(legacyStppdbFiles[i].getPath());
									
									File shmFile = new File(sourceFile.getPath() + "-shm");
									File walFile = new File(sourceFile.getPath() + "-wal");
									
									if (live = shmFile.exists() || walFile.exists())
									{
										try
										{
											resultsDatabases.disconnectAllIdleConnections(methodDesc, sourceFile, conn);
											
			    							int wConn = resultsDatabases.connect(methodDesc, conn, sourceFile, false);
			    							resultsDatabases.disconnect(methodDesc, conn, wConn);

			    							try
			    							{
			    								for (int z=0; z<20 && live; z++)
			    								{
			    									Thread.sleep(100);
			    									live = shmFile.exists() || walFile.exists();
			    								}
			    							}
			    							catch(InterruptedException ignore){}
										}
										catch (SCException e)
										{
											resultsException = e;
										}
									}
									
									if (!live)
									{
		    							int dotIndex = name.lastIndexOf(".");
										name = name.substring(0, dotIndex);
										name += "." + SCController.TEST_STPPDB_FILE_EXTENSION;
									
										targetFile = new File(bak.getPath() + File.separator + name);
									
										Utilities.copyFile(sourceFile, targetFile);
										
										sourceFile.delete();
									}
									else
										logger.warning(methodDesc, "Unable to archive Results Database:[" + sourceFile.getPath() + "] - Active connections detected.", resultsException);
								}
							}
						}
					}
				}
			}
		}
		catch (Throwable t)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Unexpected Problem", t);
		}
		
		paused = false;	// Resume Controller accepting new connections
		
		if (exc != null)
			throw exc;
	}
	
	public String getWorkspace()
	{
		return workspace;
	}
	
	public Logger getLogger()
	{
		return logger;
	}
	
	public ScapaJapi getScapi()
	{
		return scapi;
	}
	
	public int getPort()
	{
		return port;
	}
	
	protected String shProtocol(String s, boolean in) throws ScapaJapiException, NoSuchAlgorithmException
	{
		return in ? getScapi().shInIntrnl(SCProtocol.SHINT_PROT, s) : getScapi().shOutIntrnl(SCProtocol.SHINT_PROT, s);
	}
	
	protected String cntrlrPwd(String s) throws ScapaJapiException, NoSuchAlgorithmException
	{
		return getScapi().shOutIntrnl(SCProtocol.SHINT_CPWD, s);
	}

	public synchronized void registerTestController(SCConnection conn, String id) throws SCException
	{
		if (!Utilities.isBlank(id))
		{
			try
			{
				Long key = new Long(id);
				
				if (conn.isTestController = launchedTestControllers.contains(key))
					launchedTestControllers.remove(key);
				else
					throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to register connection as TestController - Token:[" + id + "] is not associated with a known, launched TestController");
			}
			catch (NumberFormatException e)
			{
				throw new SCException(SCProtocol.USEAGE_ERR, "Failed to register connection as TestController - Token:[" + id + "] is not valid");
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Failed to register connection as TestController - Token is " + (id == null?"null":"empty"));
	}
	
	public synchronized int getSecurityStatus(SCConnection conn) throws SCException
	{
		int secsts = SECURITY_STATUS_NONE;
		
		if (new File(getWorkspace() + "\\" + SECURITY_DB_FILENAME).exists())
		{
			secsts = SECURITY_STATUS_LOCKED;

			if (enccon != null)
			{
				if (conn == null)
				{
					if (unlockedForTestControllers)
						secsts = SECURITY_STATUS_UNLOCKED;
				}
				else if (unlckdConns.contains(conn))
					secsts = SECURITY_STATUS_UNLOCKED;
			}
		}
		
		return secsts;
	}
	
	public synchronized void unlock(SCConnection conn, String k) throws SCException
	{
		String failTitle = "Failed to unlock Controller for Connection";
		
		if (autoUnlocked)
			try{wait();}catch(InterruptedException ignore){}
		
		if (enccon == null || !unlckdConns.contains(conn))
		{
			enccon(k, failTitle);
			
			if (!unlckdConns.contains(conn))
				unlckdConns.add(conn);
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Controller is already unlocked for Connection.");
	}
	
	public synchronized void lock(SCConnection conn) throws SCException
	{
		String failTitle = "Failed to lock Controller for Connection";
		
		if (autoUnlocked)
			try{wait();}catch(InterruptedException ignore){}

		if (unlckdConns.contains(conn))
			unlckdConns.remove(conn);
		
		encconcls(failTitle);
	}
	
	public synchronized void autoUnlock(SCConnection conn) throws SCException
	{
		String failTitle = "Failed to Auto-Unlock Controller";
		
		if (enccon == null || !unlckdConns.contains(conn))	// Check its not already unlocked (should never happen, but...).
		{
			if (conn.isTestController)
			{
				if (unlockedForTestControllers)
				{
					if (enccon != null)
					{
						if (!unlckdConns.contains(conn))
							unlckdConns.add(conn);
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Runtime-Cryptography is enabled, but no connection to security database exists.");
				}
				else
				{
					File pf = new File(getWorkspace() + "\\" + PWD_FILENAME);
					
					if (pf.exists())
					{
						if (autoUnlocked)
							try{wait();}catch(InterruptedException ignore){}

						try
						{
							enccon(getScapi().shOutIntrnl(SCProtocol.SHINT_CPWF, Utilities.fileToString(pf)), failTitle);
							
							if (!unlckdConns.contains(conn))
								unlckdConns.add(conn);

							autoUnlocked = true;
						}
						catch(ScapaJapiException e)
						{
							throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Failed to decrypt Persisted-Password.", e);
						}
						catch(IOException e)
						{
							throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Failed to read Persisted-Password.", e);
						}
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Runtime-Cryptography is not enabled and password is not persisted.");
				}
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Connection is not registered as a TestControlLer.");
		}
	}
	
	public synchronized void autoLock(SCConnection conn) throws SCException
	{
		String failTitle = "Failed to Auto-Lock Controller for Connection";
		
		if (unlckdConns.contains(conn))
			unlckdConns.remove(conn);
			
		encconcls(failTitle);
		
		if (autoUnlocked)
		{
			autoUnlocked = false;
			notify();
		}
	}

	public synchronized void unlockForTestControllers(String k) throws SCException
	{
		String failTitle = "Failed to Unlock Controller for TestControllers";
		
		if (autoUnlocked)
			try{wait();}catch(InterruptedException ignore){}
		
		enccon(k, failTitle);

		unlockedForTestControllers = true;
	}
	
	public void lockForTestControllers() throws SCException
	{
		String failTitle = "Failed to Lock Controller for TestControllers";
		
		unlockedForTestControllers = false;
		
		encconcls(failTitle);
	}

	private void enccon(String k, String failTitle) throws SCException
	{
		if (!(k == null || k.trim().equals("")))
		{
			File f = new File(getWorkspace() + "\\" + SECURITY_DB_FILENAME);
			
			try
			{
				Class.forName("org.sqlite.JDBC");	// Initialise JDBC
				
				if (enccon == null)
				{
					Statement statement = null;
					secId = 0;
					
					try
					{
						SQLiteConfig config = new SQLiteConfig();
						config.setPageSize(1024); 
						config.setCacheSize(2000);
						config.setReadOnly(false);
						
						enccon = DriverManager.getConnection("jdbc:sqlite:" + f.getPath(), config.toProperties());
					}
					catch (Exception e)
					{
						throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Connection to security database failed - Controller remains locked.", e);
					}
						
					try
					{
						statement = enccon.createStatement();
						statement.executeUpdate("CREATE TABLE IF NOT EXISTS Keys(Id VARCHAR(41) PRIMARY KEY, Key VARCHAR(1024), Description VARCHAR(256), Created INTEGER, UTCOffset INTEGER)");
						statement.close();
						statement = null;
						
						secId = getSecId(k);
						
						StppdbResultSet rs = new StppdbResultSet(enccon, "SELECT Key FROM Keys WHERE Id=''");
						
						if (rs.getRowCount() == 0)
							storeKeyInDb("", SEC_ETERNAL, "", failTitle);	// Creating a new security database, i.e. initialising the Controller's encryption framework.
						else
							validateSec(k, failTitle);	// Connecting to existing security database, so just validate the password.
					}
					catch (Exception e)
					{
						try{if (statement != null) statement.close();}catch(Exception ignore){}
						try{if (enccon != null) enccon.close();}catch(Exception ignore){}
						enccon=null;
						secId = 0;
						
						throw e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Initialisation of security database failed - Controller remains locked.", e);
					}
				}
				else
					validateSec(k, failTitle);
			}
			catch (ClassNotFoundException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Initialisation of JDBC failed - Controller remains locked.", e);
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - " + (k == null ? "Null" : (k.length() == 0 ? "Empty" : "Whitespace")) + " password is not valid.");
	}
	
	private int getSecId(String k) throws NoSuchAlgorithmException, ScapaJapiException
	{
		String kid = Utilities.getDigest(scapi.shIn(secMskId, k));

		int id = scapi.shCacheKey(kid, "");
		
		if (id <= 0)
			id = scapi.shCacheKey(kid, scapi.shNewKey(k));
				
		return id;
	}
	
	private synchronized void validateSec(String k, String failTitle) throws SCException
	{
		int secIdBak = secId;
		boolean validPwd = false;
		
		try
		{	
			secId = getSecId(k);

			validPwd = fetchKeyFromDb("", "").equals(SEC_ETERNAL);
			
			secId = secIdBak;
		}
		catch (Exception e)
		{
			secId = secIdBak;
			
			if (!(e instanceof SCException))
				throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Unexpected " + e.getClass() + " validating password");
		}
		
		if (!validPwd)
			throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Incorrect password - Controller remains locked.");
	}
	
	private void encconcls(String failTitle) throws SCException
	{
		if (unlckdConns.size() == 0 && !unlockedForTestControllers && enccon != null)
		{
			try
			{
				enccon.close();
				enccon = null;
				secId = 0;
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Failed to terminate connection to security database.", e);
			}
		}
	}
	
	public synchronized void changePwd(SCConnection conn, String k, String newk) throws SCException
	{
		String failTitle = "Failed to change Controller password";
		SCException exc = null;
		boolean lock = false;
		
		if (autoUnlocked)
			try{wait();}catch(InterruptedException ignore){}
		
		if (!(newk == null || newk.trim().equals("")))
		{
			Statement statement = null;
			
			validateSec(k, failTitle);
	
			if (k.equals(newk))
				throw new SCException(SCProtocol.DATA_ERR, failTitle + " - New password is the same as existing password");
			
			if (lock = (enccon == null))
				unlock(conn, k);
			
			try
			{
				Hashtable<String, String> data = new Hashtable<String, String>();
				
				StppdbResultSet keys = new StppdbResultSet(enccon, "SELECT Id, Key FROM Keys ORDER BY Created");
				
				for (int i=0; i<keys.getRowCount(); i++)
					data.put(keys.getCell(i, 0), scapi.shOut(secId, keys.getCell(i, 1)));

				keys.close();
				
				secId = getSecId(newk);
				
		    	if (!data.isEmpty())
		    	{
		    		statement = enccon.createStatement();
		    		
		    		String keyId;
		    		
			    	Enumeration<String> keys2 = data.keys();
			    	
			    	while(keys2.hasMoreElements())
			    	{
			    		keyId = keys2.nextElement();
			    		statement.executeUpdate("UPDATE Keys SET Key='" + scapi.shIn(secId, data.get(keyId)) + "' WHERE Id='" + keyId + "'");
			    	}
			    	
			    	statement.close();
			    	statement = null;
		    	}		    	
				
				if (getPwdFileStatus() != 0)
					setPwdFileStatus(conn, newk);
			}
			catch (Exception e)
			{
				try{if (statement != null) statement.close();}catch(Exception ignore){}
				
				exc = e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
			}
			
			if (lock)
				lock(conn);
	
			if (exc != null)
				throw exc;
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - " + (k == null ? "Null" : (k.length() == 0 ? "Empty" : "Whitespace")) + " password is not valid.");
	}

	public int getPwdFileStatus() throws SCException
	{
		return (new File(getWorkspace() + "\\" + PWD_FILENAME).exists() ? 1 : 0);
	}
	
	public void setPwdFileStatus(SCConnection conn, String pwd) throws SCException
	{
		File f = new File(getWorkspace() + "\\" + PWD_FILENAME);
		
		if (pwd == null || pwd.trim().equals(""))
		{
			if (f.exists())
				f.delete();
		}
		else
		{
			SCException exc = null;
			String failTitle = "Failed to create Controller password file";
			
			boolean lock = enccon == null;
			
			if (lock)
				unlock(conn, pwd);
			
			validateSec(pwd, failTitle);
			
			try
			{	
				pwd = getScapi().shInIntrnl(SCProtocol.SHINT_CPWF, pwd);
				
				if (f.exists())
					f.delete();

				getScapi().shSave(f.getPath(), pwd);
			}
			catch (Throwable t)
			{
				exc = new SCException(SCProtocol.INTERNAL_ERR, failTitle, t);
			}
			
			if (lock)
				lock(conn);
			
			if (exc != null)
				throw exc;
		}
	}
	
	private String storeKeyInDb(String id, String key, String description, String failTitle) throws SCException
	{
		try
		{
			if (id == null)
				id = Utilities.getDigest(key);
		
			try
			{
				Statement stmnt = null;
				
				String encKey = getScapi().shIn(secId, key);
				
				try
				{
					long timestamp = System.currentTimeMillis();
					
					stmnt = enccon.createStatement();
					stmnt.executeUpdate("INSERT INTO Keys (Id,Key,Description,Created,UTCOffset) VALUES ('" + id + "','" + encKey + "','" + SCController.escapeSingleQuotes(description) + "'," + timestamp + "," + Utilities.getUTCOffset(timestamp) + ")");
					stmnt.close();
					stmnt = null;
					
					return id;
				}
				catch (SQLException e)
				{
					if (stmnt != null)
						try{stmnt.close();}catch(Exception ignore){}
					
					throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Key storeage failed", e);
				}
			}
			catch (ScapaJapiException e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Key encryption failed", e);
			}
		}
		catch (NoSuchAlgorithmException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Key hashing failed", e);
		}
	}
	
	private String fetchKeyFromDb(String key, String failTitle) throws SCException
	{
		String keyVal = null;
		
		StppdbResultSet keys = new StppdbResultSet(enccon, "SELECT Key FROM Keys WHERE Id='" + key + "'");
		if (keys.getRowCount() > 0)
			keyVal = keys.getCell(0, 0);
		keys.close();

		if (keyVal != null)
		{
			try
			{
				return getScapi().shOut(secId, keyVal);
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Key decryption failed", e);
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Key not found");
	}
	
	private void controllerUnlocked(SCConnection conn, String failTitle) throws SCException
	{
		if (enccon == null || !unlckdConns.contains(conn))
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Controller is locked for this Connection");
	}

	public String createKey(SCConnection conn, String description) throws SCException
	{
		String failTitle = "Failed to create new key '" + description + "'";
		String key = null;
		
		controllerUnlocked(conn, failTitle);
		
		try
		{
			key = getScapi().shNewKey(null);
		}
		catch (ScapaJapiException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
		}
		
		if (!Utilities.isBlank(key))
			return storeKeyInDb(null, key, description, failTitle);
		else
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle);
	}
	
	public String getKeys(SCConnection conn) throws SCException
	{
		String failTitle = "Failed to get keys";
		
		controllerUnlocked(conn, failTitle);

		try
		{
			StringBuffer buffer = new StringBuffer();
			
			StppdbResultSet keys = new StppdbResultSet(enccon, "SELECT Id, Description, Created, UTCOffset FROM Keys WHERE Id!='' ORDER BY Created");
			
			for (int i=0; i<keys.getRowCount(); i++)
				buffer.append((i>0?",":"") + keys.getCell(i, 0) + ":" + ScapaBoost.base64Encode(keys.getCell(i, 1).getBytes()) + ":" + keys.getCell(i, 2) + ":" + keys.getCell(i, 3));
			
			keys.close();
			
			return buffer.toString();
		}
		catch (ScapaBoostException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
		}
	}
	
	public String getKeyValue(SCConnection conn, String key) throws SCException
	{
		String failTitle = "Failed to get value for key '" + key + "'";
		
		controllerUnlocked(conn, failTitle);
		
		return fetchKeyFromDb(key, failTitle);
	}

	public void setKeyDescription(SCConnection conn, String key, String description) throws SCException
	{
		String failTitle = "Failed to set description for key '" + key + "'";
		Statement stmnt = null;

		controllerUnlocked(conn, failTitle);

		try
		{
			int affectedRows = 0;
			stmnt = enccon.createStatement();
			affectedRows = stmnt.executeUpdate("UPDATE Keys SET Description='" + SCController.escapeSingleQuotes(description) + "' WHERE Id='" + key + "'");
			stmnt.close();
			stmnt = null;
			
			if (affectedRows == 0)
				throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Key not found");		
		}
		catch (SQLException e)
		{
			if (stmnt != null)
				try{stmnt.close();}catch(Exception ignore){}
			
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
		}
	}
	
	public String getKeyDescription(SCConnection conn, String key) throws SCException
	{
		String failTitle = "Failed to get description for key '" + key + "'";
		String desc = null;
		StppdbResultSet keys = null;
		
		controllerUnlocked(conn, failTitle);

		keys = new StppdbResultSet(enccon, "SELECT Description FROM Keys WHERE Id='" + key + "'");
		
		if (keys.getRowCount() > 0)
			desc = keys.getCell(0, 0);
		
		keys.close();

		if (desc != null)
			return desc;
		else
			throw new SCException(SCProtocol.USEAGE_ERR, failTitle + " - Key not found");
	}

	public void deleteKey(SCConnection conn, String key) throws SCException
	{
		String failTitle = "Failed to delete key '" + key + "'";
		Statement stmnt = null;
		
		controllerUnlocked(conn, failTitle);

		try
		{
			stmnt = enccon.createStatement();
			stmnt.executeUpdate("DELETE FROM Keys WHERE Id='" + key + "'");
			stmnt.close();
			stmnt = null;
		}
		catch (SQLException e)
		{
			try{if (stmnt != null) stmnt.close();}catch(Exception ignore){}
		
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
		}
	}

	public String exportKey(SCConnection conn, String key, String pwd) throws SCException
	{
		String failTitle = "Failed to export key '" + key + "'";
		String keyValue = null;
		
		controllerUnlocked(conn, failTitle);

		keyValue = getKeyValue(conn, key);
			
		try
		{
			return getScapi().shIn(getSecId(pwd), keyValue);
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
		}
	}

	public String importKey(SCConnection conn, String keyValue, String description, String pwd) throws SCException
	{
		String failTitle = "Failed to import key";
		
		controllerUnlocked(conn, failTitle);

		try
		{
			keyValue = getScapi().shOut(getSecId(pwd), keyValue);
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle + " - Key decryption failed", e);
		}
		
		return storeKeyInDb(null, keyValue, description, failTitle);
	}

	// Does both encryption and decryption
	public String crypt(SCConnection conn, String key, String input, boolean encrypt) throws SCException
	{
		String failTitle = "Failed to " + (encrypt ? "encrypt plain-text" : "decrypt cipher-text");
		
		controllerUnlocked(conn, failTitle);
		
		try
		{
			// First, make sure the key exists in the database (its possible the key could still be in the Scapa API's cache, 
			// even though its been deleted from the Controller's database. We should fail if its not in the database.
			
			String kv = fetchKeyFromDb(key, failTitle);	
			
			int iKey = getScapi().shCacheKey(key, "");
		
			if (iKey < 0) // Key not cached yet, so we cache it, using the serialised version in the database
				iKey = getScapi().shCacheKey(key, kv);
			
			return encrypt ? getScapi().shIn(iKey, input) : getScapi().shOut(iKey, input);
		}
		catch (ScapaJapiException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, failTitle, e);
		}
	}
	
	public synchronized String createTestControllerToken() throws ScapaJapiException
	{
		long id = Utilities.generateID();
		
		launchedTestControllers.add(new Long(id));
		
		return getScapi().shInIntrnl(SCProtocol.SHINT_TCID, "" + id);
	}
	
	public Application getApplication(String id) throws SCException
	{
		Application application = applications.get(id);
		
		if (application == null)
		{
			try
			{
				applications.put(id, application = new Application(id));
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.USEAGE_ERR, "Cannot construct " + Application.class.getSimpleName(), e);
			}
		}
		
		return application;
	}
	
	public int getTestControllerPort(String testID) throws FileNotFoundException, IOException
    {
    	return getTestControllerPort(new File(getWorkspace() + "\\" + RUNNING_TESTS_DIRECTORY + "\\" + testID + "." + RUNTIME_FILE_EXTENSION));
    }
    
    public int getTestControllerPort(File runtimeFile) throws FileNotFoundException, IOException
    {
    	int result = 0;
    	
    	if (runtimeFile.exists())
    	{
    		BufferedReader reader = new BufferedReader(new FileReader(runtimeFile));
    		
    		result = Integer.parseInt(reader.readLine());
    		
    		reader.close();
    	}
    		
    	return result;
    }
    
    public String getTestControllerClasspath()
    {
    	String pluginsDir = new File(Utilities.getStdPath()).getParent();
    	
    	StringBuffer classpath = new StringBuffer();
    	
    	String version = Utilities.getVersion();
    	version = version==null ? "" : ("_" + version);
    		
    	classpath.append("\"");
    	classpath.append(pluginsDir + "\\com.scapatech.controller" + version + "\\runtime\\controller.jar");
    	classpath.append(";");
    	classpath.append(pluginsDir + "\\com.scapatech.sdom" + version + "\\runtime\\sdom.jar");
    	classpath.append(";");
    	classpath.append(pluginsDir + "\\com.scapatech.sdom" + version + "\\runtime\\comsunxml.jar");
    	classpath.append(";");
    	classpath.append(pluginsDir + "\\com.scapatech.utils" + version + "\\runtime\\utils.jar");
    	classpath.append(";");
    	classpath.append(pluginsDir + "\\com.scapatech.utils" + version + "\\runtime\\sqlite-jdbc-3.42.0.0.jar");
    	classpath.append(";");
    	classpath.append(pluginsDir + "\\com.scapatech.utils" + version + "\\runtime\\scapajapi.jar");
    	classpath.append(";");
    	classpath.append(pluginsDir + "\\com.scapatech.engine" + version + "\\runtime\\engine.jar");
    	classpath.append("\"");
    	
    	return classpath.toString();
    }
    
    private static String [] parseProjectComponentRef(String ref)
    {
    	if (ref.length() < (260 + 1 + 32))	// MAX_PATH + '\' + max-componentId-length.
    	{
    		if (!(ref.startsWith("<?xml ") && ref.endsWith("</usecase>"))) // ref is small, but it could still be raw Task xml.
    		{
				int lastBackSlashIndex = ref.lastIndexOf("/");
				
				if (lastBackSlashIndex > 0)
				{
					String projectName = ref.substring(0, lastBackSlashIndex);
					String componentId = ref.substring(lastBackSlashIndex + 1);
					
					if (componentId.length() <= 32)
						return new String[]{projectName, componentId};
				}
    		}
    	}
    	
    	return null;
    }

    public static String fetchTaskFromProjectComponentRef(String ref, ScapaJapiController controller)
    {
    	String result = ref;
    	String [] projComp = parseProjectComponentRef(ref);
    	
    	if (projComp != null)
    	{
    		try
    		{
    			result = controller.projectGetComponentBehaviour(projComp[0], projComp[1]);
    		}
    		catch (ScapaJapiException e)
    		{
    			
    		}
    	}
    	
    	return result;
    }
    
    public static String fetchTaskFromProjectComponentRef(String ref, String controllerHost, int controllerPort)
    {
    	String result = ref;
    	String [] projComp = parseProjectComponentRef(ref);
    	
    	if (projComp != null)
    	{
	    	ScapaJapiController controller = null;
	    	
	    	try
	    	{
	    		controller = new ScapaJapi().controllerConnect(controllerHost, controllerPort);
	    		result = controller.projectGetComponentBehaviour(projComp[0], projComp[1]);
	    	}
			catch (ScapaJapiException e)
			{
				//e.printStackTrace();
				//throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to convert possible Project/Component reference into Task", e);
			}
	    	
	    	if (controller != null)
	    		try{controller.disconnect();}catch(Exception ignore){}
    	}
    	
		return result;
    }
    
    public static String receiveString(DataInputStream in) throws IOException
    {
    	int size = in.readInt();
		byte [] bytes = new byte[size];
		in.readFully(bytes, 0, size);
		
		try
		{
			return new String(bytes, Utilities.TEXT_ENCODING);
		}
		catch (UnsupportedEncodingException e)
		{
			throw new IOException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
    }
    
    public static long receiveLong(DataInputStream in) throws IOException
    {
    	return Long.parseLong(receiveString(in));
    }
    
    public static float receiveFloat(DataInputStream in) throws IOException
    {
    	return Float.parseFloat(receiveString(in));
    }

    public static void sendString(DataOutputStream out, String data) throws IOException
    {
    	try
    	{
    		byte [] bytes = data.getBytes(Utilities.TEXT_ENCODING);
    	
    		sendBytes(out, bytes, bytes.length);
    	}
    	catch(UnsupportedEncodingException e)
    	{
    		throw new IOException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
    	}
    }
    
    public static void sendBytes(DataOutputStream out, byte[] bytes, int size) throws IOException
    {
		out.writeInt(size);						
      	if (size > 0)
      		out.write(bytes, 0, size);
      	out.flush();
    }
    
    public static void sendLong(DataOutputStream out, long data) throws IOException
    {
    	sendString(out, "" + data);
    }
    
    public static void sendFloat(DataOutputStream out, float data) throws IOException
    {
    	sendString(out, "" + data);
    }
    
    public static void returnString(DataOutputStream out, String data) throws IOException
    {
		writeSuccess(out);
		sendString(out, data);
    }
    
    public static void returnInt(DataOutputStream out, int data) throws IOException
    {
		writeSuccess(out);
		out.writeInt(data);
		out.flush();
    }
    
    public static void returnLong(DataOutputStream out, long data) throws IOException
    {
    	returnString(out, "" + data);
    }

    public static void returnFloat(DataOutputStream out, float data) throws IOException
    {
    	returnString(out, "" + data);
    }

    public static void returnBool(DataOutputStream out, boolean data) throws IOException
    {
		writeSuccess(out);
		out.writeBoolean(data);
		out.flush();
    }

    public static void writeSuccess(DataOutputStream out) throws IOException
    {
    	out.writeInt(0);
    	out.flush();
    }
    
    public static void writeFailure(DataOutputStream out, int type, String failureMessage) throws IOException
	{
		failureMessage = failureMessage == null || failureMessage.trim().length() == 0 ? "No error message available" : failureMessage.trim();
		
		int len = failureMessage.length();
		
		out.writeInt(type);
		out.writeInt(len);
		out.flush();
		out.write(failureMessage.getBytes(), 0, len);
		out.flush();
	}
	
	public static void receiveSuccess(DataInputStream in, String opDesc) throws IOException, SCException
	{
      	int errorTypeCode = in.readInt();
      	
      	if (errorTypeCode != 0)
      	{
      		String errorMsg = opDesc + " Failed";
      		
	    	int errorMsgLen = in.readInt();
	    	
	    	if (errorMsgLen > 0)
	    	{
				byte [] errorMsgBytes = new byte[errorMsgLen];
				in.readFully(errorMsgBytes, 0, errorMsgLen);
				errorMsg += " - " + new String(errorMsgBytes);
	    	}
	    	
	    	throw new SCException(errorTypeCode, errorMsg);
     	}
	}
	
	public static String receiveSuccessString(DataInputStream in, String opDesc) throws IOException, SCException
	{
		receiveSuccess(in, opDesc);
		return receiveString(in);
	}
	
	public static int receiveSuccessInt(DataInputStream in, String opDesc) throws IOException, SCException
	{
		receiveSuccess(in, opDesc);
		return in.readInt();
	}
	
	public static boolean receiveSuccessBool(DataInputStream in, String opDesc) throws IOException, SCException
	{
		receiveSuccess(in, opDesc);
		return in.readBoolean();
	}
	
	public static long receiveSuccessLong(DataInputStream in, String opDesc) throws IOException, SCException
	{
		String received = "";
		
		try
		{
			return Long.parseLong(received = receiveSuccessString(in, opDesc));
		}
		catch (NumberFormatException e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to parse string '" + received + "' as a long");
		}
	}
	
	public void logString(String methodDesc, int logLevel, String name, String thing)
	{
		if (logger.getLogLevel() >= logLevel)
		{
			switch (logLevel)
			{
			case Logger.ERROR:
				getLogger().error(methodDesc, name + ":['" + thing + "']");
				break;
			case Logger.WARNING:
				getLogger().warning(methodDesc, name + ":['" + thing + "']");
				break;
			case Logger.INFO:
				getLogger().log(methodDesc, name + ":['" + thing + "']");
				break;
			case Logger.VERBOSE:
				getLogger().verbose(methodDesc, name + ":['" + thing + "']");
				break;
			default:
				getLogger().debug(methodDesc, name + ":['" + thing + "']");
				break;
			}
		}
	}
	
	public void logTruncatedString(String methodDesc, int logLevel, String name, String thing)
	{
		if (logger.getLogLevel() >= logLevel)
		{
			int MAXLEN = 512;
			logString(methodDesc, logLevel, name, (logger.getLogLevel() > Logger.VERBOSE || thing.length() < MAXLEN) ? thing : (thing.substring(0, MAXLEN) + "...<truncated>"));
		}
	}

	public void logStringArray(String methodDesc, int logLevel, String name, String [] things)
	{
		if (logger.getLogLevel() >= logLevel)
		{
			StringBuffer buf = new StringBuffer();
			for (int i=0; i<things.length; i++)
				buf.append((i==0?"":",") + things[i]);
		
			logString(methodDesc, logLevel, name, buf.toString());
		}
	}

	public void logStringArrayList(String methodDesc, int logLevel, String name, ArrayList<String> things)
	{
		if (logger.getLogLevel() >= logLevel)
		{
			int size = things.size();
			StringBuffer buf = new StringBuffer();
			for (int i=0; i<size; i++)
				buf.append((i==0?"":",") + things.get(i));
		
			logString(methodDesc, logLevel, name, buf.toString());
		}
	}
	
	public static String padIndex(long paddy)
	{
		//long thousands = 3 + (3 * (paddy/1000)); 
		String padStr = "" + paddy;
		//while (padStr.length() < thousands)
		//	padStr = "0" + padStr;
		
		return padStr;
	}
	
    // We allow single quote characters in item names and descriptions, but that means we have to escape 
    // them (by replacing each single quote with a pair of single quotes) before using them in sql
    public static String escapeSingleQuotes(String str)
    {
    	StringBuffer buffy = new StringBuffer(str);
    	int len = buffy.length();
    	int quindex = buffy.indexOf("'");
    	
    	while (quindex >= 0 && quindex < len)
    	{
    		buffy.insert(quindex, "'");
    		len += 1;
    		quindex += 2;
    		
    		if (quindex < len)
    			quindex = buffy.indexOf("'", quindex);
    	}
    	
    	return buffy.toString();
    }

    public void connectionFinished(String methodDesc, SCConnection conn)
    {
    	resultsDatabases.deregisterControllerConnection(methodDesc, conn);
    	
    	unlckdConns.remove(conn);
    }
}
