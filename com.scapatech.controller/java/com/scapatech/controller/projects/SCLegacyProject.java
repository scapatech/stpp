package com.scapatech.controller.projects;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.sqlite.SQLiteConfig;

import com.scapatech.controller.FileExtensionFilter;
import com.scapatech.controller.SCBehaviour;
import com.scapatech.controller.SCConnection;
import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.FileSTPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbQuery;
import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.scapa5model.Scapa5TestComponent;
import com.scapatech.controller.testcontroller.OneUserOnceRunner;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class SCLegacyProject
{
	static final String JDBC 				= "org.sqlite.JDBC";
	static final long 	INVALID_ID 			= -1;

	static final String PROJECT_TYPE				= "Project";
	static final String FOLDER_TYPE					= "Folder";
	static final String COMPONENT_TYPE				= "Component";
	static final String WORKFLOW_TYPE 				= "Workflow";
	static final String SCENARIO_TYPE 				= "Scenario";
	static final String TEST_TYPE	 				= "Test";
	static final String COMPONENT_MAPPING_TYPE 		= "ComponentMapping";
	static final String BEHAVIOUR_TYPE				= "Behaviour";
	static final String BEHAVIOUR_MAPPING_TYPE 		= "BehaviourMapping";
	static final String SNAPSHOT_TYPE 				= "Snapshot";
	static final String RUN_TYPE	 				= "Run";
	
	public static final String FOLDER_TLA 				= "FLD";
	public static final String WORKFLOW_TLA 			= "WFL";
	public static final String SCENARIO_TLA 			= "SCN";
	public static final String TEST_TLA 				= "TST";
	public static final String SNAPSHOT_TLA				= "SNP";
	public static final String RUN_TLA					= "RUN";
	public static final String COMPONENT_MAPPING_TLA 	= "CMP";
	public static final String BEHAVIOUR_TLA			= "BHV";
	public static final String BEHAVIOUR_MAPPING_TLA 	= "BMP";
	public static final String TEST_STPPDB_TLA			= "TDB";
	
	static Hashtable<String, String> prefixes = new Hashtable<String, String>();
	static Hashtable<String, String> taskTypeNames = new Hashtable<String, String>();
	static
	{
		prefixes.put(FOLDER_TYPE, FOLDER_TLA);
		prefixes.put(WORKFLOW_TYPE, WORKFLOW_TLA);
		prefixes.put(SCENARIO_TYPE, SCENARIO_TLA);
		prefixes.put(TEST_TYPE, TEST_TLA);
		prefixes.put(COMPONENT_MAPPING_TYPE, COMPONENT_MAPPING_TLA);
		prefixes.put(BEHAVIOUR_TYPE, BEHAVIOUR_TLA);
		prefixes.put(BEHAVIOUR_MAPPING_TYPE, BEHAVIOUR_MAPPING_TLA);
		prefixes.put(SNAPSHOT_TYPE, SNAPSHOT_TLA);
		prefixes.put(RUN_TYPE, RUN_TLA);
		
		taskTypeNames.put(WORKFLOW_TLA, WORKFLOW_TYPE);
		taskTypeNames.put(SCENARIO_TLA, SCENARIO_TYPE);
	}

	SCController	controller;
	String			projectName;
	
	static Hashtable<String, ProjectDBConnectionManager> id2ConnectionCount = new Hashtable<String, ProjectDBConnectionManager>();
	static Hashtable<Connection, String> connection2Id = new Hashtable<Connection, String>();
	
	static ThreadGroup threadGroup = new ThreadGroup(SCLegacyProject.class.getSimpleName());
	
	boolean foldersTableExists;
	
    public SCLegacyProject(SCController controller, String name) throws SCException
	{
		this.controller = controller;
		
		if (name != null && !name.trim().equals(""))
			this.projectName = name;
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Project name cannot be " + name == null ? "null" : "empty string");
	}
    
    public boolean confirmAsLegacy(String methodDesc)
    {
    	boolean legacy = false;
    	
    	try
    	{
    		doQuery(methodDesc, "SELECT COUNT(Id) FROM Snapshots");
    		legacy = true;
    	}
    	catch (SCException e){}
    	
    	return legacy;
    }
    
    public void dumpToProject(String methodDesc, SCConnection conn, SCProject project, boolean testsTasksOnly, boolean faultTolerant) throws SCException
    {
    	Hashtable<String, String> foldersMap = new Hashtable<String, String>();		// Maps legacy FolderIds to new FolderIds
    	Hashtable<String, String> componentsMap = new Hashtable<String, String>();	// Maps legacy ComponentIds to new ComponentIds
    	
    	ArrayList<SCException> toleratedExceptions = faultTolerant ? new ArrayList<SCException>() : null;
    	
    	dumpComponentsToProject(methodDesc, conn.controller, project, foldersMap, componentsMap, "", toleratedExceptions);	// Recursive function starting at root folder (empty-string)
    	
    	dumpTestsToProject(methodDesc, conn, project, componentsMap, testsTasksOnly, toleratedExceptions);
    	
    	if (!testsTasksOnly)
    		dumpResultsDatabasesToProject(methodDesc, conn, project, toleratedExceptions);
    	
    	if (toleratedExceptions != null)
    	{
    		int count = toleratedExceptions.size();
    		if (count > 0)
    		{
    			String title = "Import Legacy Project:[" + project.getProjectName() + "]";
    			
    			StringBuffer multiMsg = new StringBuffer(title + " - " + count + " failure" + (count > 1 ? "s":"") + " detected...");
    			for (int i=0; i<count && i<10; i++)
    				multiMsg.append("\n" + (i+1) + ". " + toleratedExceptions.get(i).getMessage());
    			
    			int limit = 10;
    			if (count > limit)
    				multiMsg.append("\n...plus " + (count - limit) + " others, omitted for brevity.");
	
    			throw new SCException(SCProtocol.INTERNAL_ERR, multiMsg.toString());
    		}
    	}
    }
    
    public void dumpComponentsToProject(String methodDesc, SCController controller, SCProject project, ArrayList<SCException> toleratedExceptions) throws SCException
    {
    	Hashtable<String, String> foldersMap = new Hashtable<String, String>();		// Maps legacy FolderIds to new FolderIds
    	Hashtable<String, String> componentsMap = new Hashtable<String, String>();	// Maps legacy ComponentIds to new ComponentIds
    	
    	dumpComponentsToProject(methodDesc, controller, project, foldersMap, componentsMap, "", toleratedExceptions);	// Recursive function starting at root folder (empty-string)
    }
    
    SCException getDumpException(String methodDesc, String desc, Throwable t, Logger logger, ArrayList<SCException> toleratedExceptions)
    {
		if (toleratedExceptions == null)
		{
			if (t == null)
				logger.error(methodDesc, desc);
			else
				logger.error(methodDesc, desc, t);
		}
		else
		{
			if (t == null)
				logger.warning(methodDesc, desc);
			else
				logger.warning(methodDesc, desc, t);
		}
		
		SCException tmp = new SCException(SCProtocol.INTERNAL_ERR, desc, t);

		if (toleratedExceptions != null)
			toleratedExceptions.add(tmp);

		return tmp;
    }
    
    void dumpComponentsToProject(String methodDesc, SCController controller, SCProject project, Hashtable<String, String> foldersMap, Hashtable<String, String> componentsMap, String folderId, ArrayList<SCException> toleratedExceptions) throws SCException
    {
    	String newId;
    	String legacyId;
    	String [] legacies;
    	String newParentFolderId = folderId == null || folderId.equals("") ? folderId : foldersMap.get(folderId);

    	// Dump child Components first
    	legacies = getFolderComponents(methodDesc, folderId, null);
    	for (int i=0; i<legacies.length; i++)
    	{
    		legacyId = legacies[i];
    		
    		try
    		{
	    		String type = getComponentType(methodDesc, legacyId);
	    		String name = getComponentName(methodDesc, legacyId);
	    		String task = getComponentBehaviour(methodDesc, legacyId, true);
	    		String desc = getComponentDescription(methodDesc, legacyId);
	    		int hint = getComponentHint(methodDesc, legacyId);
	    		
	    		SCBehaviour scBehaviour = new SCBehaviour(name, desc, task, hint);
	    		
	    		newId = project.getComponentId(methodDesc, newParentFolderId, scBehaviour, SCProjectsHelper.FORCE_MODE);
	    		
	    		project.doUpdate(methodDesc, "UPDATE " + SCProjectsHelper.COMPONENTS_TABLE + " SET " + SCProjectsHelper.COMPONENT_ID + "='" + legacyId + "' WHERE " + SCProjectsHelper.COMPONENT_ID + "='" + newId + "'", false);
	    		
	    		newId = legacyId;
	    		
	    		componentsMap.put(legacyId, newId);
    		}
    		catch (Exception e)
    		{
    			SCException exc = getDumpException(methodDesc, "Import legacy Component[" + legacyId + "] failed", e, controller.logger, toleratedExceptions);
    			if (toleratedExceptions == null)
    				throw exc;
    		}
    	}
    	
    	// Then dump child Folders
    	legacies = getFolders(methodDesc, folderId);
    	for (int i=0; i<legacies.length; i++)
    	{
    		boolean createdFolder = false;
    		legacyId = legacies[i];
    		
    		try
    		{
	    		newId = project.createFolder(methodDesc, SCProjectsHelper.COMPONENTS_FOLDER_TYPE, newParentFolderId, getFolderName(methodDesc, legacyId));
	    		project.setFolderDescription(methodDesc, SCProjectsHelper.COMPONENTS_FOLDER_TYPE, newId, getFolderDescription(methodDesc, legacyId));
	    		
	    		project.doUpdate(methodDesc, "UPDATE " + SCProjectsHelper.COMPONENT_FOLDERS_TABLE + " SET " + SCProjectsHelper.FOLDER_ID + "='" + legacyId + "' WHERE " + SCProjectsHelper.FOLDER_ID + "='" + newId + "'", false);
	    		newId = legacyId;
	    		
	    		foldersMap.put(legacyId, newId);
	    		
	    		createdFolder = true;
    		}
    		catch (SCException e)
    		{
    			SCException exc = getDumpException(methodDesc, "Import legacy ComponentsFolder[" + legacyId + "] failed", e, controller.logger, toleratedExceptions);
    			if (toleratedExceptions == null)
    				throw exc;
    		}

    		if (createdFolder)
	    		dumpComponentsToProject(methodDesc, controller, project, foldersMap, componentsMap, legacyId, toleratedExceptions);	// Recurse to dump entire Component-Folders tree
    	}
    }
    
    void dumpTestsToProject(String methodDesc, SCConnection conn, SCProject project, Hashtable<String, String> componentsMap, boolean testsTasksOnly, ArrayList<SCException> toleratedExceptions) throws SCException
    {
    	SCException exc = null;
    	String newId = null;
    	String legacyId = null;
    	String testName = null;
    	String [] legacies = getTests(methodDesc);
    	String folderId = null;
    	String resultsMode = null;

    	File legacyTestDatabaseFile = null;
    	File newResultsDbFile = null;    	
    	SCBehaviour testBehaviour = null;
    	
    	for (int i=0; i<legacies.length && exc == null; i++)
    	{
    		legacyId = legacies[i];
    		
    		String excPrefix = "Import legacy Test:[" + legacyId + "]";
    		
    		testName = "<name unknown>";
    		String testComponentMapping = null;

    		try
    		{
	    		testName = getTestName(methodDesc, legacyId);
	    		
	    		excPrefix = "Import legacy Test:[" + legacyId + " - '" + testName + "']";
	    		
	    		newId = project.createTest(methodDesc, testName);
	    		
	    		// NB - We're forcing the new TestId to match the legacy TestId
	    		project.doUpdate(methodDesc, "UPDATE " + SCProjectsHelper.TESTS_TABLE + " SET " + SCProjectsHelper.TEST_ID + "='" + legacyId + "' WHERE " + SCProjectsHelper.TEST_ID + "='" + newId + "'", false);
	    		newId = legacyId;
	
	    		project.setTestDescription(methodDesc, newId, getTestDescription(methodDesc, legacyId));
	    		project.setTestEngineHost(methodDesc, newId, getTestEngineHost(methodDesc, legacyId));
	    		project.setTestEnginePort(methodDesc, newId, getTestEnginePort(methodDesc, legacyId));
	    		project.setTestWaitTime(methodDesc, newId, getTestWaitTime(methodDesc, legacyId));
	    		project.setTestLogLevel(methodDesc, newId, getTestLogLevel(methodDesc, legacyId));
	    		
	    		resultsMode = getTestResultsMode(methodDesc, legacyId);
	    		
	    		try
	    		{
		    		testComponentMapping = getTestComponentMapping(methodDesc, legacyId);
		    		
		    		if (!Utilities.isBlank(testComponentMapping))
		    		{
		    			String legacyTestComponentId = getComponentForMapping(methodDesc, testComponentMapping);
		    			
		    			if (!Utilities.isBlank(legacyTestComponentId))
		    			{
			    			String newTestComponentId = componentsMap.get(legacyTestComponentId);
			    			
			    			if (!Utilities.isBlank(newTestComponentId))
			    			{
			    				String workflowComponentMappingId = project.mapTestComponent(methodDesc, newId, newTestComponentId);
			    			
			    				if (!Utilities.isBlank(workflowComponentMappingId))
			    				{
			    					dumpComponentPlaceholderMappingsToProject(methodDesc, controller, project, componentsMap, testComponentMapping, workflowComponentMappingId);
			    				}
			    			}
		    			}
		    		}
	    		}
	    		catch (Throwable t)
	    		{
	    			exc = getDumpException(methodDesc, excPrefix + " - Failed to map Components", t, conn.controller.logger, toleratedExceptions);
	    			//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to map Components", t);
	    		}
    		}
    		catch (Throwable t)
    		{
    			exc = getDumpException(methodDesc, excPrefix + " - Failed to create new, upgraded Test", t, conn.controller.logger, toleratedExceptions);
    			//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to create upgraded Test", t);
    		}
    		
    		if (exc != null && toleratedExceptions != null)
    		{
    			//toleratedExceptions.add(new SCException(exc.getType(), exc.getMessage(), exc.getCause()));
    			exc = null;
    		}
    		
    		if (!testsTasksOnly && exc == null)
    		{
    			testBehaviour = Utilities.isBlank(testComponentMapping) ? null : resolveComponentMappingToSCBehaviour(methodDesc, testComponentMapping);
    			
	    		legacyTestDatabaseFile = new File(conn.controller.getWorkspace() + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + projectName + File.separator + legacyId + "." + SCController.TEST_STPPDB_FILE_EXTENSION);
	    		
	    		if (legacyTestDatabaseFile.exists())
	    		{
	    			newResultsDbFile = new File(conn.controller.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + project.getProjectName() + File.separator + newId + "." + SCController.TEST_STPPDB_FILE_EXTENSION);
	    		
	    			if (!newResultsDbFile.exists())
	    			{
	    				try
	    				{
	    					Utilities.copyFile(legacyTestDatabaseFile, newResultsDbFile);
	    				}
	    				catch (Exception e)
	    				{
	    					exc = getDumpException(methodDesc, excPrefix + " - Failed to copy '" + legacyTestDatabaseFile.getPath() + "' to '" + newResultsDbFile.getPath() + "'", e, conn.controller.logger, toleratedExceptions);
	    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to copy '" + legacyTestDatabaseFile.getPath() + "' to '" + newResultsDbFile.getPath() + "'", e);
	    				}
	    				
	    				if (exc == null)
	    				{
	    					try
	    					{
		    	    			int resultsDbConnectionId = conn.controller.resultsDatabases.connect(methodDesc, conn, newResultsDbFile, false);
		    	    			
			    				try
				    			{
			    					conn.controller.resultsDatabases.getResultsDatabase(resultsDbConnectionId).upgrade(	testBehaviour,
			    																										null, //legacyId,
								    																					getTestName(methodDesc, legacyId),
								    																					null,
								    																					getTestDescription(methodDesc, legacyId),
								    																					getTestEngineHost(methodDesc, legacyId),
								    																					getTestEnginePort(methodDesc, legacyId),
								    																					getTestWaitTime(methodDesc, legacyId),
								    																					getTestLogLevel(methodDesc, legacyId));
				    			}
				    			catch (Exception e)
				    			{
				    				exc = getDumpException(methodDesc, excPrefix + " - Failed to upgrade legacy Test (Results) Database", e, conn.controller.logger, toleratedExceptions);
				    				//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to upgrade legacy Test (Results) Database", e);
				    			}
		    	    			
		    	    			try{conn.controller.resultsDatabases.disconnect(methodDesc, conn, resultsDbConnectionId);}catch(Exception e){e.printStackTrace();}
		    	    			
		    	    			if (exc == null)
		    	    			{
			    	    			folderId = project.createFolder(methodDesc, SCProjectsHelper.RESULTSDBS_FOLDER_TYPE, null, testName);
			    	    			project.setObjectFolder(methodDesc, SCProjectsHelper.RESULTSDB_TYPE, newId + "." + SCController.TEST_STPPDB_FILE_EXTENSION, folderId);
			    	    			
			    	    			if (resultsMode.equalsIgnoreCase(SCController.TEST_STPPDB_FILE_EXTENSION))
			    	    				project.setTestResultsDb(methodDesc, newId, newId + "." + SCController.TEST_STPPDB_FILE_EXTENSION);
		    	    			}
		    				}
		    				catch (Exception e)
		    				{
		    					exc = getDumpException(methodDesc, excPrefix + " - Failed to create/set Results Folder for new Test", e, conn.controller.logger, toleratedExceptions);
		    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to create/set Results Folder for new, upgraded Test", e);
		    				}
	    				}
	    			}
	    			else
	    			{
	    				exc = getDumpException(methodDesc, excPrefix + " - a Results-Database file already exists for new Test", null, conn.controller.logger, toleratedExceptions);
	    				//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - a Results-Database file already exists for new Test");
	    			}
	    		}
	    		
	    		if (exc == null)
	    		{
	    			try
	    			{
	    				String match = dumpTestSnapshotsToProject(methodDesc, conn, project, legacyId, folderId, resultsMode.equalsIgnoreCase(SCController.TEST_STPPDB_FILE_EXTENSION) ? null : testBehaviour, toleratedExceptions);
	    				
	    				if (!Utilities.isBlank(match))
							project.setTestResultsDb(methodDesc, newId, match);
	    			}
    				catch (Exception e)
    				{
    					exc = getDumpException(methodDesc, excPrefix + " - Failed to upgrade legacy Snapshots", e, conn.controller.logger, toleratedExceptions);
    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to upgrade legacy Snapshots", e);
    				}
	    		}

	    		if (exc != null && toleratedExceptions != null)
    			{
	    			//toleratedExceptions.add(new SCException(exc.getType(), exc.getMessage(), exc.getCause()));
	    			exc = null;
    			}
    		}
    	}
    	
    	if (exc != null)
    		throw exc;
    }
    
    SCBehaviour resolveComponentMappingToSCBehaviour(String methodDesc, String componentMappingId) throws SCException
	{
		methodDesc += ".resolveComponentMappingToSCBehaviour(" + componentMappingId + ")";
		
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
		
		SCBehaviour scBehaviour = new SCBehaviour(	getComponentName(methodDesc, componentId),
													getComponentDescription(methodDesc, componentId),
													getComponentBehaviour(methodDesc, componentId, true),
													getComponentHint(methodDesc, componentId));
		
		StppdbQuery query = doQuery(methodDesc, "SELECT Placeholder, PlaceholderComponentMapping FROM TestMappings WHERE WorkflowComponentMapping='" + componentMappingId + "'");
		
		int placeholdersCount = query.getRowCount();
		
		for (int i=0; i<placeholdersCount; i++)
			scBehaviour.addPlaceholder(query.getCell(i, 0), resolveComponentMappingToSCBehaviour(methodDesc, query.getCell(i, 1)));
		
		query.close();
		
		return scBehaviour;
	}

    SCBehaviour resolveBehaviourMappingToSCBehaviour(String methodDesc, String behaviourMappingId) throws SCException
	{
		methodDesc += ".resolveBehaviourMappingToSCBehaviour(" + behaviourMappingId + ")";
		
		String behaviourId = getBehaviourForMapping(methodDesc, behaviourMappingId);
		String name = getBehaviourMappingName(methodDesc, behaviourMappingId);
		String behaviour = getBehaviourBehaviour(methodDesc, behaviourId, false);
		String description = "";
		int editorHint = 0;
		
		String matchingComponentId = singleCellQuery(methodDesc, "SELECT Id FROM Components WHERE Name='" + name + "' AND Digest='" + SCProject.getDigest(behaviour) + "'", "ComponentId");
		if (!Utilities.isBlank(matchingComponentId))
		{
			description = getComponentDescription(methodDesc, matchingComponentId);
			editorHint = getComponentHint(methodDesc, matchingComponentId);
		}
		
		SCBehaviour scBehaviour = new SCBehaviour(name, description, HexData.hexStringToString(behaviour), editorHint);
		
		StppdbQuery query = doQuery(methodDesc, "SELECT Placeholder, PlaceholderBehaviourMapping FROM SnapshotMappings WHERE WorkflowBehaviourMapping='" + behaviourMappingId + "'");
		
		int placeholdersCount = query.getRowCount();
		
		for (int i=0; i<placeholdersCount; i++)
			scBehaviour.addPlaceholder(query.getCell(i, 0), resolveBehaviourMappingToSCBehaviour(methodDesc, query.getCell(i, 1)));
		
		query.close();
		
		return scBehaviour;
	}

    void dumpComponentPlaceholderMappingsToProject(String methodDesc, SCController controller, SCProject project, Hashtable<String, String> componentsMap, String oldMappingId, String newMappingId) throws SCException
    {
		String newTestComponentId = project.getComponentForMapping(methodDesc, newMappingId);
		
		if (newTestComponentId != null && !newTestComponentId.equals(""))
		{
			String [] placeholders = project.getComponentPlaceholderNames(methodDesc, newTestComponentId);
			
			if (placeholders.length > 0)
			{
				String oldPlaceholderComponentMapping;
				String newPlaceholderComponentMappingId;
				String legacyTestComponentId;
				
				for (int j=0; j<placeholders.length; j++)
				{
					oldPlaceholderComponentMapping = getPlaceholderComponentMapping(methodDesc, oldMappingId, placeholders[j]);
				
		    		if (oldPlaceholderComponentMapping != null && !oldPlaceholderComponentMapping.equals(""))
		    		{
						legacyTestComponentId = getComponentForMapping(methodDesc, oldPlaceholderComponentMapping);
						
			    		if (legacyTestComponentId != null && !legacyTestComponentId.equals(""))
			    		{
							newTestComponentId = componentsMap.get(legacyTestComponentId);
	
				    		if (newTestComponentId != null && !newTestComponentId.equals(""))
				    		{
								newPlaceholderComponentMappingId = project.mapPlaceholderComponent(methodDesc, newMappingId, placeholders[j], newTestComponentId);
								
					    		if (newPlaceholderComponentMappingId != null && !newPlaceholderComponentMappingId.equals(""))
					    		{
					    			dumpComponentPlaceholderMappingsToProject(methodDesc, controller, project, componentsMap, oldPlaceholderComponentMapping, newPlaceholderComponentMappingId);
					    		}
				    		}
			    		}
		    		}
				}
			}
		}
    }
    
    String dumpTestSnapshotsToProject(String methodDesc, SCConnection conn, SCProject project, String legacyTestId, String folderId, SCBehaviour testBehaviour, ArrayList<SCException> toleratedExceptions) throws SCException
    {
    	SCException exc = null;
    	String legacyId;
    	String testName = getTestName(methodDesc, legacyTestId);
    	String [] legacies = getTestSnapshots(methodDesc, legacyTestId);
    	
    	String excPrefix = "Import legacy Test:[" + legacyTestId + "]";
    	
    	File legacySnapshotDatabaseFile;
    	File newResultsDbFile;
    	int resultsDbConnectionId = -1;
    	
    	long maxStart = 0;

    	String latestMatch = null;
    	
    	for (int i=0; i<legacies.length && exc == null; i++)
    	{
    		long start = 0;
    	
    		legacyId = legacies[i];
    		
    		excPrefix = "Import legacy Test:[" + legacyTestId + "], Snapshot:[" + legacyId + "]";
    		
    		legacySnapshotDatabaseFile = new File(conn.controller.getWorkspace() + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + projectName + File.separator + legacyId + "." + SCController.SNAPSHOT_FILE_EXTENSION);
    		
    		newResultsDbFile = new File(conn.controller.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + project.getProjectName() + File.separator + legacyId + "." + SCController.SNAPSHOT_FILE_EXTENSION);
    		
    		// We create the new Results database in a .tmp file, so any other APIs will ignore it until we're finished with it (renaming the .tmp file to a .snp file is the last thing we do).
    		File tmpFile = new File(conn.controller.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + project.getProjectName() + File.separator + legacyId + ".tmp");
    		
    		if (!newResultsDbFile.exists())
    		{
    			String behaviourMapping = getSnapshotBehaviourMapping(methodDesc, legacyId);
    			
    			if (!Utilities.isBlank(behaviourMapping))
    			{
    				SCBehaviour snapshotBehaviour = null;
    				
    				String name = "Untitled";
        			String desc = "";
        			String engineHost = "localhost";
        			int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
        			int logLevel = Logger.WARNING;
        			int waitTime = -1;
        			
    				try
					{
						snapshotBehaviour = resolveBehaviourMappingToSCBehaviour(methodDesc, behaviourMapping);
						
    					name		= getSnapshotName(methodDesc, legacyId);
    					desc		= getSnapshotDescription(methodDesc, legacyId);
    					engineHost	= getSnapshotEngineHost(methodDesc, legacyId);
    					enginePort	= getSnapshotEnginePort(methodDesc, legacyId);
    					logLevel	= getSnapshotLogLevel(methodDesc, legacyId);
						waitTime 	= getSnapshotWaitTime(methodDesc, legacyId);
					}
					catch (SCException e)
					{
						exc = getDumpException(methodDesc, excPrefix + " - Failed to resolve test-definition", e, conn.controller.logger, toleratedExceptions);
						//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to resolve test-definition", e);
					}
    				
    				if (exc == null)
    				{
		    			if (legacySnapshotDatabaseFile.exists())
		    			{
		    				// The legacy Snapshot exists as both a record in the Project's Snapshots table, AND a Snapshot database (.snp file).
		    				// So, we basically just upgrade the existing Snapshot database.
		    				
		    				try
		    				{
		    					Utilities.copyFile(legacySnapshotDatabaseFile, tmpFile);
		    					
		    					resultsDbConnectionId = conn.controller.resultsDatabases.connect(methodDesc, conn, tmpFile, false);
		    					
		    					FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConnectionId);
		    					
		       					db.upgrade(	snapshotBehaviour, null, testName, name, desc, engineHost, enginePort, snapshotBehaviour == null || waitTime == snapshotBehaviour.getWaitTime() ? -1 : waitTime, logLevel);
		       					
		       					if (testBehaviour != null && snapshotBehaviour != null && snapshotBehaviour.equals(testBehaviour))
		       						try
		       						{
		       							start = Long.parseLong(db.singleCellQuery(methodDesc, "SELECT MAX(StartTime) FROM Runs"));
		       						}
		       						catch (Exception ignore)
		       						{
		       							//ignore.printStackTrace();
		       						}
		    				}
		    				catch (Exception e)
		    				{
		    					exc = getDumpException(methodDesc, excPrefix + " - Failed to upgrade legacy Snapshot (Results) Database '" + legacyId + "." + SCController.SNAPSHOT_FILE_EXTENSION + "'", e, conn.controller.logger, toleratedExceptions);
		    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to upgrade legacy Snapshot (Results) Database '" + legacyId + "." + SCController.SNAPSHOT_FILE_EXTENSION + "'", e);
		    				}
		    			}			
		    			else
		    			{
		    				// The legacy Snapshot exists only as a record in the Project's Snapshots table (no corresponding Snapshot database exists).
		    				// So, we create a new Results database and create a new Snapshot in it, based on the Snapshot in the Projects table.
		    				
		    				try
		    				{
			    				resultsDbConnectionId = conn.controller.resultsDatabases.connect(methodDesc, conn, tmpFile, false);
			    				
			    				FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConnectionId);
			    				
			    				String legacyName = getSnapshotName(methodDesc, legacyId);
			    				
			    				db.setName(methodDesc, legacyName);
			    				
			    				String snapshotId = db.getSnapshotId(	methodDesc,
			    														legacyName,
			    														snapshotBehaviour,
																		engineHost,
																		enginePort,
																		logLevel,
																		waitTime,
																		true);
			    				
			    				db.setSnapshotDescription(methodDesc, snapshotId, getSnapshotDescription(methodDesc, legacyId));
			    			}
		    				catch (Exception e)
		    				{
		    					exc = getDumpException(methodDesc, excPrefix + " - Failed to create new Results Database", e, conn.controller.logger, toleratedExceptions);
		    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to create new Results Database", e);
		    				}
		    			}
		    			
		    			try{conn.controller.resultsDatabases.disconnect(methodDesc, conn, resultsDbConnectionId);}catch(Exception e){e.printStackTrace();}
		    			
		    			if (exc == null)
		    			{
		    				try
		    				{
				    			if (folderId == null)
				    				folderId = project.createFolder(methodDesc, SCProjectsHelper.RESULTSDBS_FOLDER_TYPE, null, testName);
				    			
				    			project.setObjectFolder(methodDesc, SCProjectsHelper.RESULTSDB_TYPE, legacyId + "." + SCController.SNAPSHOT_FILE_EXTENSION, folderId);
		    				}
		    				catch (Exception e)
		    				{
		    					exc = getDumpException(methodDesc, excPrefix + " - Failed to create/set Results Folder", e, conn.controller.logger, toleratedExceptions);
		    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to create/set Results Folder", e);
		    				}
		    			}
		    			
		    			try
		    			{
		    				conn.controller.resultsDatabases.disconnectAllIdleConnections(methodDesc, tmpFile, conn);
		    				
		        			if (tmpFile.exists())
		        			{
		        				if (exc == null)
		        				{
		        					try
		    	    				{
		    	    					tmpFile.renameTo(newResultsDbFile);	
		    	    					
		       							if (start > 0 && start >= maxStart)
		       							{
		       								maxStart = start;
		       								
		       								latestMatch = legacyId + "." + SCController.SNAPSHOT_FILE_EXTENSION;
		    	    					}
		    	    				}
		    	    				catch (Exception e)
		    	    				{
		    	    					exc = getDumpException(methodDesc, excPrefix + " - Failed to rename temporary, upgraded Results Database file", e, conn.controller.logger, toleratedExceptions);
		    	    					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Failed to rename temporary, upgraded Results Database file", e);
		    	    				}
		        				}
		        				else
		        					try{tmpFile.delete();}catch(Throwable t){conn.controller.logger.warning(methodDesc, excPrefix + " - Failed to delete temporary Results Database '" + tmpFile.getPath() + "'", t);}
		        			}
		    			}
		    			catch(Throwable t)
		    			{
		    				exc = getDumpException(methodDesc, excPrefix + " - Found active connections to temporary Results Database '" + tmpFile.getPath() + "'", t, conn.controller.logger, toleratedExceptions);
		    				//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - Found active connections to temporary Results Database '" + tmpFile.getPath() + "'");
		    			}
		    			
    				}
    			}
				else
				{
					exc = getDumpException(methodDesc, excPrefix + " - No Snapshot BehaviourMapping found", null, conn.controller.logger, toleratedExceptions);
					//exc = new SCException(SCProtocol.INTERNAL_ERR, excPrefix + " - No Snapshot BehaviourMapping found");
				}
    		}

    		if (exc != null && toleratedExceptions != null)
    		{
    			//toleratedExceptions.add(new SCException(exc.getType(), exc.getMessage(), exc.getCause()));
    			exc = null;
    		}
    	}

    	if (exc != null)
    		throw exc;
    	
    	return latestMatch;
    }
    
    void dumpResultsDatabasesToProject(String methodDesc, SCConnection conn, SCProject project, ArrayList<SCException> toleratedExceptions) throws SCException
    {
    	SCException exc = null;
    	
    	File projectDir = new File(conn.controller.getWorkspace() + File.separator + SCController.LEGACY_PROJECTS_DIRECTORY + File.separator + projectName);
    	
    	File newResultsDatabase;
		int dbConnectionId = -1;
		
		String [] exts = new String[]{SCController.TEST_STPPDB_FILE_EXTENSION, SCController.SNAPSHOT_FILE_EXTENSION};
		
		for (int i=0; i<exts.length && exc == null; i++)
		{
	    	File [] legacyStppdbs = projectDir.listFiles(new FileExtensionFilter(exts[i]));

			if (legacyStppdbs != null)
	    	{
		    	for (int j=0; j<legacyStppdbs.length && exc == null; j++)
		    	{
		    		newResultsDatabase = new File(conn.controller.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + project.getProjectName() + File.separator + legacyStppdbs[j].getName());

		    		if (!newResultsDatabase.exists())
		    		{
			    		try
			    		{
			    			Utilities.copyFile(legacyStppdbs[j], newResultsDatabase);
			    			
			    			dbConnectionId = conn.controller.resultsDatabases.connect(methodDesc, conn, newResultsDatabase, false);
		
			    			conn.controller.resultsDatabases.getResultsDatabase(dbConnectionId).upgrade(null, null, i==0?"Untitled":null, i==0?null:"Untitled", "", "localhost", EngineConnector.DEFAULT_LISTENER_PORT, -1, Logger.WARNING);
			    		}
			    		catch (Exception e)
			    		{
			    			SCException tmp = getDumpException(methodDesc, "Import legacy ResultsDatabase[" +  legacyStppdbs[j].getName() + "] failed.", e, conn.controller.logger, toleratedExceptions);
			    			
			    			if (toleratedExceptions == null)
			    				exc = tmp;
			    		}
			    		
			    		if (dbConnectionId > 0)
			    		{
			    			try{conn.controller.resultsDatabases.disconnect(methodDesc, conn, dbConnectionId);}catch(SCException ignore){}
			    			dbConnectionId = -1;
			    		}
		    		}
		    	}
	    	}
		}
		
    	if (exc != null)
    		throw exc;
    }
    
	public synchronized void createTables(String methodDesc) throws SCException
	{
		methodDesc += ".createTables";
		
		Statement statement = null;
		SCException exc = null;
		
		Connection connection = connect(methodDesc, false);

		try
		{
			statement = connection.createStatement();
			
			statement.executeUpdate(getCreateFoldersSQL());
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Components(Id VARCHAR(32) PRIMARY KEY, Type VARCHAR(16) NOT NULL, Name VARCHAR(255) NOT NULL, Description TEXT, Behaviour TEXT NOT NULL, Digest TEXT NOT NULL, FolderId VARCHAR(32) REFERENCES Folders ON DELETE CASCADE ON UPDATE CASCADE, Hint INTEGER, Placeholders TEXT, CONSTRAINT UniqueTypedComponentPerFolderConstraint UNIQUE (Name, Type, FolderId))");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS ComponentMappings(Id VARCHAR(32) PRIMARY KEY, Component VARCHAR(32) REFERENCES Components(Id) ON UPDATE CASCADE ON DELETE CASCADE)");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Tests(Id VARCHAR(32) PRIMARY KEY, Name VARCHAR(255) NOT NULL, Description TEXT, ComponentMapping VARCHAR(32) REFERENCES ComponentMappings(Id) ON UPDATE CASCADE ON DELETE SET NULL, EngineHost VARCHAR(255), EnginePort INTEGER, LogLevel INTEGER, WaitTime INTEGER, ResultsMode VARCHAR(16), CONSTRAINT UniqueName UNIQUE (Name))");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS TestMappings(WorkflowComponentMapping VARCHAR(32) REFERENCES ComponentMappings(Id) ON UPDATE CASCADE ON DELETE CASCADE, Placeholder VARCHAR(255) NOT NULL, PlaceholderComponentMapping VARCHAR(32) REFERENCES ComponentMappings(Id) ON UPDATE CASCADE ON DELETE CASCADE, PRIMARY KEY(WorkflowComponentMapping, Placeholder))");
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Behaviours(Id VARCHAR(32) PRIMARY KEY, Behaviour TEXT NOT NULL, Digest TEXT NOT NULL, CONSTRAINT UniqueBehaviour UNIQUE (Digest))");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS BehaviourMappings(Id VARCHAR(32) PRIMARY KEY, Behaviour VARCHAR(32) REFERENCES Behaviours(Id) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Type VARCHAR(3) NOT NULL)");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Snapshots(Id VARCHAR(32) PRIMARY KEY, Name VARCHAR(255) NOT NULL, Description TEXT, Test VARCHAR(32) REFERENCES Tests(Id), BehaviourMapping VARCHAR(32) REFERENCES BehaviourMappings(Id) ON UPDATE CASCADE ON DELETE CASCADE, EngineHost VARCHAR(255), EnginePort INTEGER, LogLevel INTEGER, WaitTime INTEGER, CONSTRAINT UniqueNamePertest UNIQUE (Name, Test))");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS SnapshotMappings(WorkflowBehaviourMapping VARCHAR(32) REFERENCES BehaviourMappings(Id) ON UPDATE CASCADE ON DELETE CASCADE, Placeholder VARCHAR(255) NOT NULL, PlaceholderBehaviourMapping VARCHAR(32) REFERENCES BehaviourMappings(Id) ON UPDATE CASCADE ON DELETE CASCADE, PRIMARY KEY(WorkflowBehaviourMapping, Placeholder))");
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Runs(Id VARCHAR(32) PRIMARY KEY, Name VARCHAR(255) NOT NULL, Description TEXT, Snapshot VARCHAR(32) REFERENCES Snapshots(Id) ON UPDATE CASCADE ON DELETE CASCADE, RunGuid INTEGER NOT NULL UNIQUE, CONSTRAINT UniqueNamePerSnapshot UNIQUE (Name, Snapshot))");
			
			statement.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS UniqueTypedComponentPerFolderIndex ON Components(Name, Type, ifnull(FolderId, 0))");
		}
		catch (SQLException e)
		{
			exc = new SCException(SCProtocol.ENVIRONMENT_ERR, "Failed to create tables in database", e);
		}
		
		if (statement != null)
			try{statement.close();}catch (SQLException ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
	}
	
	public String getProjectName()
	{
		return projectName;
	}
	
	public String getProjectOSFilePath()
	{
		String path = getProjectName();
		
		if (path.equals(SCController.STANDARD_TEMPLATES_PROJECT_ID))
		{
			return Utilities.stdPath("etc\\" + SCController.STANDARD_TEMPLATES_PROJECT_FILENAME);
		}
		else if (path.equals(SCController.CUSTOM_TEMPLATES_PROJECT_ID))
		{
			return controller.getWorkspace() + "\\" + SCController.CUSTOM_TEMPLATES_PROJECT_FILENAME;
		}
		else
		{
			path = path + (path.endsWith("\\." + SCController.PROJECT_FILE_EXTENSION) ? "" : ("\\." + SCController.PROJECT_FILE_EXTENSION));
			return controller.getWorkspace() + "\\" + SCController.LEGACY_PROJECTS_DIRECTORY + "\\" + path;
		}
	}
	
	public String createFolder(String methodDesc, String parentFolderId, String name) throws SCException
	{
		methodDesc += ".createFolder('" + name + "')";
		
		if (getFolder(methodDesc, parentFolderId, name, false) != null)
		{
			//objectAlreadyExists(FOLDER_TYPE, name);
			String folderDesc = parentFolderId == null || parentFolderId.equals("") ? "" : (" in " + FOLDER_TYPE + " " + parentFolderId + ",");
			throw new SCException(SCProtocol.USEAGE_ERR, "There is already a " + FOLDER_TYPE + " with the name '" + name + "'" + folderDesc + " in " + PROJECT_TYPE + " '" + getJdbcId() + "'");

		}
		
		return getFolder(methodDesc, parentFolderId, name, true); 
	}
	
	public void deleteFolder(String methodDesc, String id) throws SCException
	{
		deleteObject(methodDesc + ".deleteFolder('" + id + "')", FOLDER_TYPE, id);
	}

	public String createWorkflow(String methodDesc, String name) throws SCException
	{
		methodDesc += ".createWorkflow('" + name + "')";
		
		if (getWorkflow(methodDesc, name, false) != null)
			objectAlreadyExists(WORKFLOW_TYPE, name);
		
		return getWorkflow(methodDesc, name, true); 
	}
	
	public String createScenario(String methodDesc, String name, String behaviour) throws SCException
	{
		methodDesc += ".createScenario('" + name + "')";
		
		if (getScenario(methodDesc, name, null, false) != null)
			objectAlreadyExists(SCENARIO_TYPE, name);
		
		return getScenario(methodDesc, name, behaviour, true);
	}
	
	public String createComponent(String methodDesc, String folderId, String type, String name, String behaviour, boolean hexEncoded, int editorHint) throws SCException
	{
		methodDesc += ".createComponent('" + name + "')";
		
		if (getComponent(methodDesc, folderId, type, name, null, false, 0, false) != null)
		{
			//objectAlreadyExists(getTaskTypeName(type) + " " + COMPONENT_TYPE, name);
			
			String folderDesc = folderId == null || folderId.equals("") ? "" : (" in " + FOLDER_TYPE + " " + folderId + ",");
			throw new SCException(SCProtocol.USEAGE_ERR, "There is already a " + getTaskTypeName(type) + " " + COMPONENT_TYPE + " with the name '" + name + "'" + folderDesc + " in " + PROJECT_TYPE + " '" + getJdbcId() + "'");
		}
		
		return getComponent(methodDesc, folderId, type, name, behaviour, hexEncoded, editorHint, true);
	}
	
	private String getTaskTypeName(String tla)
	{
		String taskTypeName = taskTypeNames.get(tla);
		return taskTypeName == null ? tla : taskTypeName;
	}

	boolean foldersTableExists(String methodDesc)
	{
		if (!foldersTableExists)
			try
			{
				foldersTableExists = !singleCellQuery(methodDesc, "SELECT name FROM sqlite_master WHERE type='table' AND name='Folders'", "FoldersTableName").equals("");
			}
			catch (SCException e){}
		
		return foldersTableExists;
	}
	
	public String [] getFolders(String methodDesc, String folderId) throws SCException
	{
		methodDesc += ".getFolders";
		
		if (foldersTableExists(methodDesc))
		{
			boolean root = folderId == null || folderId.equals("");
			return getStringList(methodDesc + ".getFolders", "Folders", "SELECT Id FROM Folders WHERE ParentFolderId" + (root ? " IS NULL" : ("='" + folderId + "'")));
		}
		return new String[0];
	}
	
	public int getFoldersCount(String methodDesc, String folderId) throws SCException
	{
		methodDesc += ".getFoldersCount";
		int foldersCount = 0;
		if (foldersTableExists(methodDesc))
		{
			boolean root = folderId == null || folderId.equals("");
			String sql = "SELECT COUNT(Id) FROM Folders WHERE ParentFolderId" + (root ? " IS NULL" : ("='" + folderId + "'"));
		
			foldersCount = Integer.valueOf(singleCellQuery(methodDesc, sql, "FolderCount")).intValue();
		}
		return foldersCount;
	}

	public String [] getWorkflows(String methodDesc) throws SCException
	{
		return getComponents(methodDesc, WORKFLOW_TYPE);
	}
	
	public int getWorkflowsCount(String methodDesc) throws SCException
	{
		return getObjectCount(methodDesc, WORKFLOW_TYPE);
	}

	public String [] getScenarios(String methodDesc) throws SCException
	{
		return getComponents(methodDesc, SCENARIO_TYPE);
	}
	
	public int getScenariosCount(String methodDesc) throws SCException
	{
		return getObjectCount(methodDesc, SCENARIO_TYPE);
	}

	public String [] getComponents(String methodDesc) throws SCException
	{
		return getComponents(methodDesc, COMPONENT_TYPE);
	}
	
	public void deleteComponent(String methodDesc, String id) throws SCException
	{
		deleteObject(methodDesc + ".deleteComponent('" + id + "')", COMPONENT_TYPE, id);
	}

	public String getComponentType(String methodDesc, String id) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentType('" + id + "')", "SELECT Type FROM Components WHERE Id='" + id + "'", "ComponentType", COMPONENT_TYPE, id);
	}
	
	public void setComponentType(String methodDesc, String id, String type) throws SCException
	{
		doUpdate(methodDesc, "UPDATE Components SET Type='" + type + "' WHERE Id='" + id + "'");
	}
	
	public String [] getComponentTypes(String methodDesc) throws SCException
	{
		return getStringList(methodDesc, "Component Types", "SELECT DISTINCT Type FROM Components WHERE Type!='' ORDER BY Type");
	}

	private String getComponentClause(String methodDesc, String folderId, String type)
	{
		StringBuffer clause = new StringBuffer();
		boolean started = false;
		
		if (type != null && !type.equals(""))
		{
			clause.append(" WHERE Type='" + type + "'");
			started = true;
		}
		
		// Check that the Folder column exists.
		boolean folderColumnExists = false;		
		try
		{
			singleCellQuery(methodDesc, "SELECT FolderId FROM Components LIMIT 1", "FolderId");
			folderColumnExists = true;
		}
		catch (SCException e){}
		
		if (folderColumnExists)
		{
			clause.append(" " + (started?"AND":"WHERE") + " FolderId");
		
			if (folderId == null || folderId.equals(""))
				clause.append(" IS NULL");
			else
				clause.append("='" + folderId + "'");
		}
		else if (folderId != null && !folderId.equals(""))
			return null;

		return clause.toString();
	}
	
	public String [] getFolderComponents(String methodDesc, String folderId, String type) throws SCException
	{
		String clause = getComponentClause(methodDesc, folderId, type);
	
		if (clause != null)
			return getStringList(methodDesc, "Components", "SELECT Id FROM Components" + clause);
		else
			return new String[0];
	}

	public int getFolderComponentsCount(String methodDesc, String folderId, String type) throws SCException
	{
		String clause = getComponentClause(methodDesc, folderId, type);
		
		if (clause != null)
			return Integer.valueOf(singleCellQuery(methodDesc, "SELECT COUNT(Id) FROM Components " + clause, "ComponentCount")).intValue();
		else
			return 0;
	}
	
	public String getComponentName(String methodDesc, String id) throws SCException
	{
		return getObjectName(methodDesc, COMPONENT_TYPE, id);
	}
	
	public void setComponentName(String methodDesc, String id, String name) throws SCException
	{
		setObjectName(methodDesc, COMPONENT_TYPE, id, name);
	}
	
	public String getComponentDescription(String methodDesc, String id) throws SCException
	{
		return getObjectDescription(methodDesc, COMPONENT_TYPE, id);
	}
	
	public void setComponentDescription(String methodDesc, String id, String description) throws SCException
	{
		setObjectDescription(methodDesc, COMPONENT_TYPE, id, description);
	}

	public String getComponentBehaviour(String methodDesc, String id, boolean decode) throws SCException
	{
		String behaviour = singleCellQuery(methodDesc + ".getComponentBehaviour('" + id + "')", "SELECT Behaviour FROM Components WHERE Id='" + id + "'", BEHAVIOUR_TYPE, COMPONENT_TYPE, id);
		return decode ? HexData.hexStringToString(behaviour): behaviour;
	}
	
	public void setComponentBehaviour(String methodDesc, String id, String behaviour) throws SCException
	{
		methodDesc += ".setComponentBehaviour('" + id + "')";
		
		getObjectName(methodDesc, COMPONENT_TYPE, id); 	// check the Component exists
		
		try
		{
			singleCellQuery(methodDesc, "SELECT Placeholders FROM Components WHERE Id='" + id + "'", "Placeholders");
		}
		catch (SCException e)
		{
			doUpdate(methodDesc, "ALTER TABLE Components ADD Placeholders TEXT");
		}
		
		boolean isWorkflow = true;// getComponentType(methodDesc, id).equalsIgnoreCase(WORKFLOW_TLA);

		// Validate behaviour...
		try
		{
			TEMTestComponent testComponent = TEMTestComponent.constructFromTask(behaviour, id);
			
			/*
			if (isWorkflow)
			{
				try
				{
					new Scapa5Test(testComponent);
				}
				catch (TEMInvalidTestException e)
				{
					throw new SCException(SCProtocol.TESTCOMPILE_ERR, "Behaviour is not a valid Workflow", e);
				}
			}
			*/
		}
		catch (DocumentHelperException e)
		{
			throw new SCException(SCProtocol.TESTCOMPILE_ERR, "Behaviour is not valid XML", e);
		}
		catch (TEMInvalidTestException e)
		{
			throw new SCException(SCProtocol.TESTCOMPILE_ERR, "Behaviour is not a valid Scapa Task", e);
		}

		ArrayList<String> danglingPlaceholderNames = new ArrayList<String>();
		
		if (isWorkflow)
		{// remember the original placeholder names
			String [] tmp = getComponentPlaceholderNames(methodDesc, id);
			
			for (int i=0; i<tmp.length; i++)
				danglingPlaceholderNames.add(tmp[i]);
		}
		
		String placeholders = getPlaceholdersCSL(methodDesc, behaviour);
		String hexedBehaviour = HexData.stringToHexString(behaviour);
		String digest = getDigest(hexedBehaviour);
		
		doUpdate(methodDesc, "UPDATE Components SET Behaviour='" + hexedBehaviour + "', Digest='" + digest + "', Placeholders='" + placeholders + "' WHERE Id='" + id + "'");
		
		if (isWorkflow)
		{// compare the original placeholder names with the new ones and remove any component mappings for placeholders that no longer exist in the workflow's behaviour.
			String [] newPlaceholderNames = Utilities.split(placeholders, ",");//getComponentPlaceholderNames(methodDesc, id);
			
			for (int i=0; i<newPlaceholderNames.length; i++)
				danglingPlaceholderNames.remove(newPlaceholderNames[i]);
			
			for (int i=0; i<danglingPlaceholderNames.size(); i++)
				doUpdate(methodDesc, "DELETE FROM ComponentMappings WHERE Id IN (SELECT tms.PlaceholderComponentMapping FROM TestMappings AS tms JOIN ComponentMappings AS cms ON tms.WorkflowComponentMapping=cms.Id WHERE tms.Placeholder='" + danglingPlaceholderNames.get(i) + "' AND cms.Component='" + id + "')");
		}
		
		controller.getLogger().log(methodDesc, "Component Behaviour Updated - New Digest:['" + digest + "'], New Placeholders:['" + placeholders + "']");
	}
	
	public String getComponentBehaviourDigest(String methodDesc, String id, boolean decode) throws SCException
	{
		String digest = singleCellQuery(methodDesc + ".getComponentBehaviourDigest('" + id + "')", "SELECT Digest FROM Components WHERE Id='" + id + "'", "BehaviourDigest", COMPONENT_TYPE, id);
		return decode ? HexData.hexStringToString(digest): digest;
	}

	public int getComponentHint(String methodDesc, String id) throws SCException
	{
		try
		{
			String hint = singleCellQuery(methodDesc + ".getComponentHint('" + id + "')", "SELECT Hint FROM Components WHERE Id='" + id + "'", "ComponentHint", COMPONENT_TYPE, id);

			if (hint.equals(""))
				return 0;
			else
				return Integer.parseInt(hint);
		}
		catch (Throwable ignore){}
		return 0;
	}
	
	public void setComponentHint(String methodDesc, String id, int hint) throws SCException
	{
		doUpdate(methodDesc, "UPDATE Components SET Hint=" + hint + " WHERE Id='" + id + "'");
	}
	
	public String getComponentFolder(String methodDesc, String id)
	{
		try
		{
			return singleCellQuery(methodDesc, "SELECT FolderId FROM Components WHERE Id='" + id + "'", "FolderId");
		}
		catch (Exception e)
		{
			return "";
		}
	}
	
	public void setComponentFolder(String methodDesc, String id, String folderId) throws SCException
	{
		String oldFolderId = null;
		
		String sql = "SELECT FolderId FROM Components WHERE Id='" + id + "'";
		try
		{
			oldFolderId = singleCellQuery(methodDesc, sql, "FolderId");
		}
		catch (Exception e)
		{
			upgradeComponentsTable(methodDesc);
			
			oldFolderId = singleCellQuery(methodDesc, sql, "FolderId");
		}
		
		boolean doit = false;

		if (folderId == null || folderId.equals(""))
			doit = oldFolderId != null && !oldFolderId.equals("");
		else
			doit = oldFolderId == null || !oldFolderId.equals(folderId);
			
		if (doit)
			doUpdate(methodDesc, "UPDATE Components SET FolderId = " + (folderId == null || folderId.equals("") ? "NULL" : ("'" + folderId + "'")) + " WHERE Id='" + id + "'");
	}
	
	public void createCustomTemplate(String methodDesc, String id, SCLegacyProject customTemplates, String customTemplatesFolderId) throws SCException
	{
		StppdbQuery query = doQuery(methodDesc, "SELECT Type, Name, Description, Behaviour FROM Components WHERE Id='" + id + "'");
		
		if (query.getRowCount() > 0)
		{
			String type = query.getCell(0,0);
			String name = query.getCell(0,1);
			String description = query.getCell(0,2);
			String behaviour = query.getCell(0, 3);
			int hint = 0;
			
			try
			{
				hint = Integer.parseInt(singleCellQuery(methodDesc, "SELECT Hint FROM Components WHERE Id='" + id + "'", "Hint"));
			}
			catch (Exception ignore){}
			
			String templateId = customTemplates.createComponent(methodDesc, customTemplatesFolderId, type, name, behaviour, true, hint);
			
			if (description != null && !description.equals(""))
				customTemplates.setComponentDescription(methodDesc, templateId, description);
		}
		
		query.close();
	}
	
	public String createTest(String methodDesc, String name) throws SCException
	{
		methodDesc += "createTest('" + name + "')";
		
		if (getTest(methodDesc, name, false) != null)
			objectAlreadyExists(TEST_TYPE, name);

		return getTest(methodDesc, name, true);
	}
	
	public void deleteTest(String methodDesc, SCConnection conn, String id) throws SCException
	{
		methodDesc += ".deleteTest('" + id + "')";
		
		String [] snapshots = getTestSnapshots(methodDesc, id);
		for (int i=0; i<snapshots.length; i++)
			deleteSnapshot(methodDesc, conn, snapshots[i]);
		
		deleteComponentMappings(methodDesc, getTestComponentMapping(methodDesc, id));

		deleteObject(methodDesc, TEST_TYPE, id);
	}
	
	public String [] getTests(String methodDesc) throws SCException
	{
		return getStringList(methodDesc + ".getTests", "Tests", "SELECT Id FROM Tests"); 
	}
	
	public int getTestsCount(String methodDesc) throws SCException
	{
		return getObjectCount(methodDesc, TEST_TYPE);
	}

	public String getTestName(String methodDesc, String id) throws SCException
	{
		return getObjectName(methodDesc, TEST_TYPE, id);
	}
	
	public void setTestName(String methodDesc, String id, String name) throws SCException
	{
		setObjectName(methodDesc, TEST_TYPE, id, name);
	}
	
	public String getTestDescription(String methodDesc, String id) throws SCException
	{
		return getObjectDescription(methodDesc, TEST_TYPE, id);
	}
	
	public void setTestDescription(String methodDesc, String id, String description) throws SCException
	{
		setObjectDescription(methodDesc, TEST_TYPE, id, description);
	}

	public String getFolderName(String methodDesc, String id) throws SCException
	{
		return getObjectName(methodDesc, FOLDER_TYPE, id);
	}
	
	public void setFolderName(String methodDesc, String id, String name) throws SCException
	{
		setObjectName(methodDesc, FOLDER_TYPE, id, name);
	}
	
	public String getFolderDescription(String methodDesc, String id) throws SCException
	{
		return getObjectDescription(methodDesc, FOLDER_TYPE, id);
	}
	
	public void setFolderDescription(String methodDesc, String id, String description) throws SCException
	{
		setObjectDescription(methodDesc, FOLDER_TYPE, id, description);
	}

	public String getFolderFolder(String methodDesc, String id)
	{
		try
		{
			return singleCellQuery(methodDesc, "SELECT ParentFolderId FROM Folders WHERE Id='" + id + "'", "ParentFolderId");
		}
		catch (Exception e)
		{
			return "";
		}
	}
	
	public void setFolderFolder(String methodDesc, String id, String parentFolderId) throws SCException
	{
		doUpdate(methodDesc, "UPDATE Folders SET ParentFolderId = " + (parentFolderId == null || parentFolderId.equals("") ? "NULL" : ("'" + parentFolderId + "'")) + " WHERE Id='" + id + "'");
	}

	public String getTestEngineHost(String methodDesc, String id) throws SCException
	{
		String engineHost = null;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Tests table may not yet have an EngineHost column.
			// We don't care though - the default (localhost) will be returned. The column will be created by setTestEngineHost, i.e. only as necessary to override the default.
			
			engineHost = singleCellQuery(methodDesc + ".getTestEngineHost('" + id + "')", "SELECT EngineHost FROM Tests WHERE Id='" + id + "'", "EngineHost", TEST_TYPE, id);
		}
		catch (SCException ignore){}
		
		return engineHost == null || engineHost.equals("") ? "localhost" : engineHost;
	}
	
	public void setTestEngineHost(String methodDesc, String id, String engineHost) throws SCException
	{
		methodDesc += ".setTestEngineHost('" + id + "')";
		
		// We may have to create the EngineHost column in the Tests table, if this is an old project database.
		
		String oldValue = null;
		try
		{
			oldValue = singleCellQuery(methodDesc, "SELECT EngineHost FROM Tests WHERE Id='" + id + "'", "EngineHost", TEST_TYPE, id);
		}
		catch (SCException e)
		{
			try{doUpdate(methodDesc, "ALTER TABLE Tests ADD EngineHost VARCHAR[255]");}catch(SCException ignore){}
		}
		
		if (oldValue == null || !oldValue.equals(engineHost))
			doUpdate(methodDesc, "UPDATE Tests SET EngineHost='" + engineHost + "' WHERE Id='" + id + "'");
	}

	public int getTestEnginePort(String methodDesc, String id) throws SCException
	{
		int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Tests table may not yet have an EnginePort column.
			// We don't care though - the default engine listener port will be returned. The column will be created by setTestEngineHost, i.e. only as necessary to override the default.
			String s = singleCellQuery(methodDesc + ".getTestEnginePort('" + id + "')", "SELECT EnginePort FROM Tests WHERE Id='" + id + "'", "EnginePort", TEST_TYPE, id);
			if (s != null && !s.equals(""))
				enginePort = Integer.parseInt(s);
		}
		catch (Exception ignore){}
		
		return enginePort;
	}
	
	public void setTestEnginePort(String methodDesc, String id, int enginePort) throws SCException
	{
		methodDesc += ".setTestEnginePort('" + id + "')";
		
		// We may have to create the EnginePort column in the Tests table if its an old project database.
		
		int oldValue = -1;
		try
		{
			oldValue = Integer.parseInt(singleCellQuery(methodDesc, "SELECT EnginePort FROM Tests WHERE Id='" + id + "'", "EnginePort", TEST_TYPE, id));
		}
		catch (SCException e)
		{
			try{doUpdate(methodDesc, "ALTER TABLE Tests ADD EnginePort INTEGER");}catch(SCException ignore){}
		}
		catch (NumberFormatException e)
		{
			oldValue = -1;
		}
		
		if (oldValue == -1 || oldValue != enginePort)
			doUpdate(methodDesc, "UPDATE Tests SET EnginePort=" + enginePort + " WHERE Id='" + id + "'");
	}

	public int getTestLogLevel(String methodDesc, String id) throws SCException
	{
		int logLevel = Logger.WARNING;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Tests table may not yet have a LogLevel column.
			// We don't care though - the default engine listener port will be returned. The column will be created by setTestEngineHost, i.e. only as necessary to override the default.
			String s = singleCellQuery(methodDesc + ".getTestLogLevel('" + id + "')", "SELECT LogLevel FROM Tests WHERE Id='" + id + "'", "LogLevel", TEST_TYPE, id);
			if (s != null && !s.equals(""))
				logLevel = Integer.parseInt(s);
		}
		catch (Exception ignore){}
		
		return logLevel;
	}
	
	public void setTestLogLevel(String methodDesc, String id, int logLevel) throws SCException
	{
		methodDesc += ".setTestLogLevel('" + id + "')";
		
		// We may have to create the LogLevel column in the Tests table if its an old project database.
		
		int oldValue = -1;
		try
		{
			oldValue = Integer.parseInt(singleCellQuery(methodDesc, "SELECT LogLevel FROM Tests WHERE Id='" + id + "'", "LogLevel", TEST_TYPE, id));
		}
		catch (SCException e)
		{
			try{doUpdate(methodDesc, "ALTER TABLE Tests ADD LogLevel INTEGER");}catch(SCException ignore){}
		}
		catch (NumberFormatException e)
		{
			oldValue = -1;
		}
		
		if (oldValue == -1 || oldValue != logLevel)
			doUpdate(methodDesc, "UPDATE Tests SET LogLevel=" + logLevel + " WHERE Id='" + id + "'");
	}

	// Get the WaitTime specified in the Tests table, or -1 if the column doesn't exist
	public int getTestWaitTime(String methodDesc, String id) throws SCException
	{
		int waitTime = -1;
		
		try
		{
			// This may fail if this is an old Project database - the Tests table may not yet have a WaitTime column.
			// We don't care though - the default wait time, i.e. that from the Task will be used.
			// The column will be created by setTestWaitTime, i.e. only as necessary to override the default.
			
			String s = singleCellQuery(methodDesc + ".getTestWaitTime('" + id + "')", "SELECT WaitTime FROM Tests WHERE Id='" + id + "'", "WaitTime", TEST_TYPE, id);
			if (s != null && !s.equals(""))
				waitTime = Integer.parseInt(s);
		}
		catch (Exception ignore){}
		
		return waitTime;
	}

	// Get the total wait-time from the Task (not cheap for a big Task)
	public int getTestComponentWaitTime(String methodDesc, String id) throws SCException
	{
		int componentWaitTime = -1;
		try
		{
			String mapping = getTestComponentMapping(methodDesc, id);
			
			if (mapping != null && !mapping.equals(""))
			{
				String componentId = getComponentForMapping(methodDesc, mapping);
				String behaviour = getComponentBehaviour(methodDesc, componentId, true);
				
				TEMTestComponent c = TEMTestComponent.constructFromTask(behaviour, "TotalWaitTime");
				
				componentWaitTime = c.getExecute().getTotalWaitTime();
			}
		}
		catch (Throwable t)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to determine total wait-time from Test's root Task", t);
		}
		
		return componentWaitTime;
	}
	
	public void setTestWaitTime(String methodDesc, String id, int waitTime) throws SCException
	{
		methodDesc += ".setTestWaitTime('" + id + "')";
		
		// We may have to create the WaitTime column in the Tests table if its an old project database.
		
		int oldValue = -1;
		try
		{
			oldValue = Integer.parseInt(singleCellQuery(methodDesc, "SELECT WaitTime FROM Tests WHERE Id='" + id + "'", "WaitTime", TEST_TYPE, id));
		}
		catch (SCException e)
		{
			try{doUpdate(methodDesc, "ALTER TABLE Tests ADD WaitTime INTEGER");}catch(SCException ignore){}
		}
		catch (NumberFormatException e)
		{
			oldValue = -1;
		}
		
		if (oldValue == -1 || oldValue != waitTime)
			
			doUpdate(methodDesc, "UPDATE Tests SET WaitTime=" + (waitTime < 0 ? "NULL" : waitTime) + " WHERE Id='" + id + "'");
	}
	
	public String getTestResultsMode(String methodDesc, String id) throws SCException
	{
		String mode = null;
		
		try
		{
			// This may fail if this is an 'old' Project database (pre 3.3.2.124) - the Tests table may not yet have a ResultsMode column.
			// We don't care though - the default ('SNP') will be returned. The column will be created by setTestResulsMode, i.e. only as necessary to override the default.
			
			mode = singleCellQuery(methodDesc + ".getTestResultsMode('" + id + "')", "SELECT ResultsMode FROM Tests WHERE Id='" + id + "'", "ResultsMode", TEST_TYPE, id);
		}
		catch (SCException ignore){}
		
		return mode == null || mode.equals("") ? SNAPSHOT_TLA : mode;
	}
	
	public void setTestResultsMode(String methodDesc, String id, String resultsMode) throws SCException
	{
		methodDesc += ".setTestResultsMode('" + id + "')";
		
		// We may have to create the ResultsMode column in the Tests table, if this is an old project database.
		
		String oldValue = null;
		try
		{
			oldValue = singleCellQuery(methodDesc, "SELECT ResultsMode FROM Tests WHERE Id='" + id + "'", "ResultsMode", TEST_TYPE, id);
		}
		catch (SCException e)
		{
			try{doUpdate(methodDesc, "ALTER TABLE Tests ADD ResultsMode VARCHAR[16]");}catch(SCException ignore){}
		}
		
		if (oldValue == null || !oldValue.equals(resultsMode))
			doUpdate(methodDesc, "UPDATE Tests SET ResultsMode='" + resultsMode + "' WHERE Id='" + id + "'");
	}

	public String [] getTestSnapshots(String methodDesc, String id) throws SCException
	{
		return getStringList(methodDesc + ".getTestSnapshots('" + id + "')", "TestSnapshots", "SELECT Id FROM Snapshots WHERE Test='" + id + "'");
	}
	
	public int getTestSnapshotsCount(String methodDesc, String id) throws SCException
	{
		return Integer.valueOf(singleCellQuery(methodDesc + ".getTestSnapshotsCount('" + id + "')", "SELECT COUNT(Id) FROM Snapshots WHERE Test='" + id + "'", "TestSnapshotsCount")).intValue();
	}

	public String getSnapshotName(String methodDesc, String id) throws SCException
	{
		return getObjectName(methodDesc, SNAPSHOT_TYPE, id);
	}
	
	public void setSnapshotName(String methodDesc, String id, String name) throws SCException
	{
		setObjectName(methodDesc, SNAPSHOT_TYPE, id, name);
	}
	
	public String getSnapshotDescription(String methodDesc, String id) throws SCException
	{
		return getObjectDescription(methodDesc, SNAPSHOT_TYPE, id);
	}
	
	public void setSnapshotDescription(String methodDesc, String id, String description) throws SCException
	{
		setObjectDescription(methodDesc, SNAPSHOT_TYPE, id, description);
	}
	
	public String getSnapshotEngineHost(String methodDesc, String id) throws SCException
	{
		String engineHost = null;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Snapshots table may not have an EngineHost column.
			// We don't care though - the default engine host (localhost) will be returned.
			
			engineHost = singleCellQuery(methodDesc + ".getSnapshotEngineHost('" + id + "')", "SELECT EngineHost FROM Snapshots WHERE Id='" + id + "'", "EngineHost", TEST_TYPE, id);
		}
		catch (SCException ignore){}
		
		return engineHost == null || engineHost.equals("") ? "localhost" : engineHost;
	}
	
	public int getSnapshotEnginePort(String methodDesc, String id) throws SCException
	{
		int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Snapshots table may not have an EnginePort column.
			// We don't care though - the default engine listener port will be returned.
			String s = singleCellQuery(methodDesc + ".getSnapshotEnginePort('" + id + "')", "SELECT EnginePort FROM Snapshots WHERE Id='" + id + "'", "EnginePort", TEST_TYPE, id);
			if (s != null && !s.equals(""))
				enginePort = Integer.parseInt(s);
		}
		catch (Exception ignore){}
		
		return enginePort;
	}
	
	public int getSnapshotLogLevel(String methodDesc, String id) throws SCException
	{
		int logLevel = Logger.WARNING;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Snapshots table may not have a LogLevel column.
			// We don't care though - the default log level (WARNING) will be returned.
			String s = singleCellQuery(methodDesc + ".getSnapshotLogLevel('" + id + "')", "SELECT LogLevel FROM Snapshots WHERE Id='" + id + "'", "LogLevel", TEST_TYPE, id);
			if (s != null && !s.equals(""))
				logLevel = Integer.parseInt(s);
		}
		catch (Exception ignore){}
		
		return logLevel;
	}

	public int getSnapshotWaitTime(String methodDesc, String id) throws SCException
	{
		int waitTime = -1;
		
		try
		{
			// This may fail if this is an 'old' Project database - the Snapshots table may not have a WaitTime column.
			// We don't care though, we'll return the default, which is the wait time in the Task.
			
			String s = singleCellQuery(methodDesc + ".getSnapshotWaitTime('" + id + "')", "SELECT WaitTime FROM Snapshots WHERE Id='" + id + "'", "WaitTime", SNAPSHOT_TYPE, id);
			if (s != null && !s.equals(""))
				waitTime = Integer.parseInt(s);
		}
		catch (Exception ignore){}
		
		if (waitTime == -1)
		{
			try
			{
				String mapping = getSnapshotBehaviourMapping(methodDesc, id);
				String behaviourId = getBehaviourForMapping(methodDesc, mapping);
				String behaviour = getBehaviourBehaviour(methodDesc, behaviourId, true);
				
				TEMTestComponent c = TEMTestComponent.constructFromTask(behaviour, "tmp");
				
				waitTime = c.getExecute().getTotalWaitTime();
			}
			catch (Throwable t)
			{
				throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to determine total wait-time from Task", t);
			}
		}
		
		return waitTime;
	}

	public int getSnapshotComponentWaitTime(String methodDesc, String id) throws SCException
	{
		int componentWaitTime = -1;
		
		try
		{
			String mapping = getSnapshotBehaviourMapping(methodDesc, id);
			
			if (mapping != null && !mapping.equals(""))
			{
				String behaviourId = getBehaviourForMapping(methodDesc, mapping);
				String behaviour = getBehaviourBehaviour(methodDesc, behaviourId, true);
				
				TEMTestComponent c = TEMTestComponent.constructFromTask(behaviour, "TotalWaitTime");
				
				componentWaitTime = c.getExecute().getTotalWaitTime();
			}
		}
		catch (Throwable t)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to determine total wait-time from Snapshot's root Task", t);
		}
		
		return componentWaitTime;
	}

	public void deleteSnapshot(String methodDesc, SCConnection conn, String id) throws SCException
	{
		methodDesc += ".deleteSnapshot('" + id + "')";
		
		// Get the Snapshot database file
		int snapshotConnection = conn.controller.resultsDatabases.connect(methodDesc, conn, projectName, id, true);
		String snapshotDBPath = conn.controller.resultsDatabases.getResultsDatabase(snapshotConnection).getDBPath();
		File dbFile = new File(snapshotDBPath);
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, snapshotConnection);			

		// Make sure there are no existing active other connections to the snapshot database before we allow the delete
		conn.controller.resultsDatabases.disconnectAllIdleSnapshotConnections(methodDesc, projectName, id, conn);

		// Delete the Snapshot database file
		if (!dbFile.exists() || dbFile.delete())
		{
			// Delete the Snapshot database write-ahead-log files, if any
			dbFile = new File(snapshotDBPath + "-shm");
			if (dbFile.exists())
				dbFile.delete();
			dbFile = new File(snapshotDBPath + "-wal");
			if (dbFile.exists())
				dbFile.delete();
			
			// Delete the behaviour mappings tree for the snapshot
			deleteBehaviourMappings(methodDesc, getSnapshotBehaviourMapping(methodDesc, id));
			
			// Delete the snapshot itself (should've already happened, by deleting its behaviour mapping)
			deleteObject(methodDesc, SNAPSHOT_TYPE, id);
	
			// Delete any dangling (un-referenced) Behaviours
			doUpdate(methodDesc, "DELETE FROM Behaviours WHERE Behaviours.Id IN (SELECT Behaviours.Id FROM Behaviours LEFT JOIN BehaviourMappings ON Behaviours.Id=BehaviourMappings.Behaviour WHERE BehaviourMappings.Behaviour IS NULL)", true);
			
			controller.getLogger().debug(methodDesc, "Deleted all dangling (un-referenced) Behaviours");
		}
		else
			throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Snapshot Delete Failed (File Delete Failed) - Possibly another application has a lock on its associated database file (" + dbFile.getPath() + ")");
	}
	
	public String [] getComponentPlaceholderNames(String methodDesc, String componentId) throws SCException
	{
		methodDesc += ".getComponentPlaceholderNames('" + componentId + "')";
		
		//String name = getObjectName(methodDesc, COMPONENT_TYPE, componentId);
		
		String placeholdersCSL = null;
		
		StppdbQuery query = null;
		try
		{
			// Hopefully the Placeholders are cached in the Components table...
			query = doQuery(methodDesc, "SELECT Placeholders FROM Components WHERE Id='" + componentId + "'");
			placeholdersCSL = query.getCell(0, 0);
		}
		catch (SCException e)
		{
			// ...although, it could be this is an out-of-date database, and the Placeholders column doesn't exist yet.
			try{doUpdate(methodDesc, "ALTER TABLE Components ADD Placeholders TEXT");}catch (SCException ignore){}
		}
		if (query != null)
			query.close();
		
		if (placeholdersCSL == null)
		{
			// If there was nothing in the cache, then we need to get the Placeholders from the Task itself.
			placeholdersCSL = getPlaceholdersCSL(methodDesc, getComponentBehaviour(methodDesc, componentId, true));
			
			// And also update the cache
			doUpdate(methodDesc, "UPDATE Components SET Placeholders='" + placeholdersCSL + "' WHERE Id='" + componentId + "'");
		}

		controller.logString(methodDesc, Logger.INFO, "PlaceholderNames", placeholdersCSL);
		
		return Utilities.split(placeholdersCSL, ",");
	}
	
	public String [] getBehaviourMappingPlaceholderNames(String methodDesc, String behaviourMappingId) throws SCException
	{
		methodDesc += ".getBehaviourMappingPlaceholderNames('" + behaviourMappingId + "')";
		
		//String name = getObjectName(methodDesc, BEHAVIOUR_MAPPING_TYPE, behaviourMappingId);
		//String [] placeholderNames = Utilities.split(getPlaceholdersCSL(methodDesc, getBehaviourBehaviour(methodDesc, getBehaviourForMapping(methodDesc, behaviourMappingId), true)), ",");
		
		StppdbQuery query = doQuery(methodDesc, "SELECT Placeholder FROM SnapshotMappings WHERE WorkflowBehaviourMapping='" + behaviourMappingId + "' ORDER BY PlaceholderBehaviourMapping");
		
		String [] placeholderNames = new String[query.getRowCount()];
		for (int i=0; i<placeholderNames.length; i++)
			placeholderNames[i] = query.getCell(i, 0);
		
		controller.logStringArray(methodDesc, Logger.INFO, "PlaceholderNames", placeholderNames);
		
		return placeholderNames;
	}
	
	public String getTestComponentMapping(String methodDesc, String testId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentMapping('" + testId + "')", "SELECT ComponentMapping FROM Tests WHERE Id='" + testId + "'", COMPONENT_MAPPING_TYPE, "Test", testId);
	}
	
	public String getPlaceholderComponentMapping(String methodDesc, String workflowComponentMappingId, String placeholderName) throws SCException
	{
		return singleCellQuery(methodDesc + ".getPlaceholderComponentMapping('" + workflowComponentMappingId + "', '" + placeholderName + "')", "SELECT PlaceholderComponentMapping FROM TestMappings WHERE WorkflowComponentMapping='" + workflowComponentMappingId + "' AND Placeholder='" + placeholderName + "'", "PlaceholderComponentMapping");
	}

	public String mapTestComponent(String methodDesc, String testId, String componentId) throws SCException
	{
		methodDesc += ".mapTestComponent('" + testId + "', '" + componentId + "')";
		
		String componentMapping = getTestComponentMapping(methodDesc, testId);
		
		if (componentMapping != null && !componentMapping.equals(""))
		{
			componentMapping = setComponentMapping(methodDesc, componentMapping, componentId);
		}
		else if (componentId != null && !componentId.equals(""))
		{
			doUpdate(methodDesc, "INSERT INTO ComponentMappings (Id, Component) VALUES ('" + (componentMapping = getUniqueId(methodDesc, COMPONENT_MAPPING_TYPE)) + "', '" + componentId + "')");
			doUpdate(methodDesc, "UPDATE Tests SET ComponentMapping='" + componentMapping + "' WHERE Id='" + testId + "'");
		}
		
		controller.logString(methodDesc, Logger.INFO, "ComponentMapping", componentMapping);
		
		return componentMapping;
	}
	
	public String mapPlaceholderComponent(String methodDesc, String workflowComponentMappingId, String placeholderName, String componentId) throws SCException
	{
		methodDesc += ".mapPlaceholderComponent('" + workflowComponentMappingId + "', '" + placeholderName + "', '" + componentId + "')";
		
		String componentMapping = getPlaceholderComponentMapping(methodDesc, workflowComponentMappingId, placeholderName);
		
		if (componentMapping != null && !componentMapping.equals(""))
		{
			componentMapping = setComponentMapping(methodDesc, componentMapping, componentId);
		}
		else if (componentId != null && !componentId.equals(""))
		{
			placeholderName = SCController.escapeSingleQuotes(placeholderName);
			
			doUpdate(methodDesc, "INSERT INTO ComponentMappings (Id, Component) VALUES ('" + (componentMapping = getUniqueId(methodDesc, COMPONENT_MAPPING_TYPE)) + "', '" + componentId + "')");
			doUpdate(methodDesc, "DELETE FROM TestMappings WHERE WorkflowComponentMapping='" + workflowComponentMappingId + "' AND Placeholder='" + placeholderName + "'");
			doUpdate(methodDesc, "INSERT INTO TestMappings (WorkflowComponentMapping, Placeholder, PlaceholderComponentMapping) VALUES ('" + workflowComponentMappingId + "', '" + placeholderName + "', '" + componentMapping + "')");
		}
		
		controller.logString(methodDesc, Logger.INFO, "ComponentMapping", componentMapping);
		
		return componentMapping;
	}
	
	public String getComponentForMapping(String methodDesc, String componentMappingId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentForMapping('" + componentMappingId + "')", "SELECT Component FROM ComponentMappings WHERE Id='" + componentMappingId + "'", COMPONENT_TYPE, "ComponentMapping", componentMappingId);
	}
	
	public int getComponentMappingCount(String methodDesc, String componentId) throws SCException
	{
		return Integer.valueOf(singleCellQuery(methodDesc + ".getComponentMappingCount('" + componentId + "')", "SELECT COUNT(Id) FROM ComponentMappings WHERE Component='" + componentId + "'", "ComponentMappingCount"));
	}
	
	public String [] getComponentMappingTests(String methodDesc, String componentId) throws SCException
	{
		methodDesc += ".getComponentMappingTests('" + componentId + "')";
		
		String name = getObjectName(methodDesc, COMPONENT_TYPE, componentId);
		
		StringBuffer sql = new StringBuffer();
		
		sql.append("WITH RECURSIVE\n");
		sql.append("\tMappings(ComponentMapping)\n");
		sql.append("\tAS\n");
	    sql.append("\t(\n");
	    sql.append("\t\tSELECT Id FROM ComponentMappings WHERE Component='" + componentId + "'\n");
	    sql.append("\t\tUNION\n");
	    sql.append("\t\tSELECT WorkflowComponentMapping FROM Mappings, TestMappings WHERE PlaceholderComponentMapping = ComponentMapping\n");
	    sql.append("\t)\n");
	    sql.append("SELECT Id FROM Tests JOIN Mappings USING (ComponentMapping)");
	    
	    String [] testIds = getStringList(methodDesc, "TestIds", sql.toString());
		
		controller.logStringArray(methodDesc, Logger.INFO, "TestIds", testIds);
		
		return testIds;
	}
	
	private void deleteComponentMappings(String methodDesc, String componentMappingId) throws SCException
	{
		methodDesc += ".deleteComponentMappings('" + componentMappingId + "')";
		
		if (!Utilities.isBlank(componentMappingId))
		{
			String [] subMappings = getStringList(methodDesc, "SubMappings", "SELECT PlaceholderComponentMapping FROM TestMappings WHERE WorkflowComponentMapping='" + componentMappingId + "'");
			
			for (int i=0; i<subMappings.length; i++)
				deleteComponentMappings(methodDesc, subMappings[i]);
			
			deleteObject(methodDesc, COMPONENT_MAPPING_TYPE, componentMappingId);
		}
	}

	public static String getDigest(String input) throws SCException
	{
		try
		{
			MessageDigest md = MessageDigest.getInstance("SHA");
			md.update(input.getBytes());
			return HexData.byteArrayToHexString(md.digest());
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to create digest.", e);
		}
	}
	
	public String takeTestSnapshot(String methodDesc, String testId) throws SCException
	{
		methodDesc += ".takeTestSnapshot('" + testId + "')";
		
		String snapshotId = null;
		
		String componentMappingId = checkTestMappings(methodDesc, testId);
		
		String engineHost = getTestEngineHost(methodDesc, testId);
		int enginePort = getTestEnginePort(methodDesc, testId);
		int logLevel = getTestLogLevel(methodDesc, testId);
		int waitTime = getTestWaitTime(methodDesc, testId);
		if (waitTime < 0)
			waitTime = getTestComponentWaitTime(methodDesc, testId);
		
		// Get the list of snapshots whose root behaviour matches that of the specified test
		
		String sql 	= "SELECT Snapshots.Id FROM Snapshots "
					+ "JOIN BehaviourMappings ON Snapshots.BehaviourMapping=BehaviourMappings.Id "
					+ "JOIN Behaviours ON BehaviourMappings.Behaviour=Behaviours.Id "
					+ "JOIN COMPONENTS ON Behaviours.Digest=Components.Digest AND BehaviourMappings.Name=Components.Name "
					+ "JOIN ComponentMappings ON Components.Id=ComponentMappings.Component "
					+ "WHERE Snapshots.Test='" + testId + "' "
					+ "AND ComponentMappings.Id='" + componentMappingId + "'";
		
		String [] snapshots = getStringList(methodDesc, "Snapshots", sql);
		String candidate;
		
		for (int i=0; i<snapshots.length && snapshotId == null; i++)
		{
			candidate = snapshots[i];
			
			if (matchMappings(methodDesc, getSnapshotBehaviourMapping(methodDesc, candidate), componentMappingId))
				if (engineHost.equalsIgnoreCase(getSnapshotEngineHost(methodDesc, candidate)))
					if (enginePort == getSnapshotEnginePort(methodDesc, candidate))
						if (logLevel == getSnapshotLogLevel(methodDesc, candidate))
							if (waitTime == getSnapshotWaitTime(methodDesc, candidate))
								snapshotId = candidate;
		}
		
		return snapshotId == null ? createSnapshot(methodDesc, testId, engineHost, enginePort, logLevel, waitTime) : snapshotId;
	}
	
	public String runTest(String methodDesc, SCConnection conn, String testId) throws SCException
	{
		methodDesc += ".runTest('" + testId + "')";
		
		String mode = getTestResultsMode(methodDesc, testId);

		/*
		try
		{
			mode = singleCellQuery(methodDesc, "SELECT ResultsMode FROM Tests WHERE Id='" + testId + "'", "ResultsMode");
		}
		catch (SCException ignore){}	// ResultsMode column may not exist in stppdbs from before version 3.3.2.124.
		*/
		
		if (mode.equalsIgnoreCase(TEST_STPPDB_TLA))
		{
			String runGuid = "RunGuidXXXX";
			String runName = RUN_TYPE + "#1";
			
			SCException exc = null;
			
			String componentMappingId = checkTestMappings(methodDesc, testId);
	
			String testDescription = "Test '" + getTestName(methodDesc, testId) + "'";
			String testBehaviour = resolveTest(methodDesc, testId, componentMappingId);
			String engineHost = getTestEngineHost(methodDesc, testId);
			int enginePort = getTestEnginePort(methodDesc, testId);
			int logLevel = getTestLogLevel(methodDesc, testId);
			int waitTime = getTestWaitTime(methodDesc, testId);
			if (waitTime < 0)
				waitTime = getTestComponentWaitTime(methodDesc, testId);
			
			
			// Check the behaviour against the Test database, creating a new Test database if necessary
			//String stppdbPath = controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projectName + "\\" + testId + "." + SCController.TEST_STPPDB_FILE_EXTENSION;
			//int snapshotConnection = conn.controller.snapshots.connect(methodDesc, conn, new File(stppdbPath), false);
			int snapshotConnection = conn.controller.resultsDatabases.connectTestStppdb(methodDesc, conn, projectName, testId, false);
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(snapshotConnection);
			try
			{
				// If there is no behaviour in the database, or if it has changed, store the (latest) behaviour in the database
				if (db.getTestDefinition(methodDesc).equals("") && db.getRunCount(methodDesc) == 0)
					db.setTestDefinition(methodDesc, testBehaviour);
				else if (!db.getTestDefinitionDigest(methodDesc).equals(SCLegacyProject.getDigest(HexData.stringToHexString(testBehaviour))))
					db.setTestDefinition(methodDesc, testBehaviour);
				
				// Generate a runGuid unique within the database.
				runGuid = "" + System.currentTimeMillis();
				while (Integer.parseInt(db.stppdbQuery(methodDesc, "SELECT Count(RunId) FROM Runs WHERE RunGuid='" + runGuid + "'").getCell(0, 0)) > 0)
					runGuid = "" + System.currentTimeMillis();
				
				// Generate a run name unique within the database.
				// We first grab all the current names from the database into an ArrayList
				StppdbQuery usedNamesQuery = db.stppdbQuery(methodDesc, "SELECT DISTINCT Name FROM Runs WHERE ParentRunId IS NULL");
				ArrayList<String> usedNames = new ArrayList<String>();
				int usedNamesCount = usedNamesQuery.getRowCount();
				for (int i=0; i<usedNamesCount; i++)
					usedNames.add(usedNamesQuery.getCell(i, 0));
				usedNamesQuery.close();
				// We then generate names until we find one not in the ArrayList.
				int nameIndex = 1;
				while (usedNames.contains(runName))
					runName = RUN_TYPE + "#" + ++nameIndex;
			}
			catch (Exception e)
			{
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Run " + testDescription + " Failed - Unable to create/verify Test database.", e);
			}
			conn.controller.resultsDatabases.disconnect(methodDesc, conn, snapshotConnection);			
			
	
			// 2. Use the Scapa API to create a new TestController, configure it with the Test behaviour and other properties, start the test and launch a 'run one user once' thread controlling it.
			if (exc == null)
			{
				ScapaJapiController controllerSelfConnection = null;
				ScapaJapiTestController oneUserOnceTestController = null;
				
				try
				{
					controllerSelfConnection = conn.controller.scapi.controllerConnect("localhost", controller.getPort());
					
					oneUserOnceTestController = SCController.ALWAYS_RUN_TESTCONTROLLERS_IN_PROCESS ? controllerSelfConnection.testControllerCreateInProc() : controllerSelfConnection.testControllerCreate();
					
					controllerSelfConnection.disconnect();
					controllerSelfConnection = null;
					
					//oneUserOnceTestController.setLogLevel(5);
					
					oneUserOnceTestController.setLogLevel(logLevel);
					oneUserOnceTestController.configureSetEngineDistribution(engineHost + ":" + enginePort);
					oneUserOnceTestController.configureSetTestName(runName);
					oneUserOnceTestController.configureSetProjectTestId(projectName, testId);
					//oneUserOnceTestController.configureSetResultsDatabasePath(db.getDBPath());
					oneUserOnceTestController.configureSetRunGuid(runGuid);
					oneUserOnceTestController.configureAddTestComponent(STCTest.MAIN_COMPONENT_NAME, testBehaviour);
					if (waitTime >= 0)
						oneUserOnceTestController.getTestComponent(STCTest.MAIN_COMPONENT_NAME).configureSimulatedWaitTime(waitTime);
					
					//oneUserOnceTestController.getTestComponent(STCTest.MAIN_COMPONENT_NAME).configureDriveByThroughput();
					
					oneUserOnceTestController.startTest();
					
					(new Thread(null, new OneUserOnceRunner(conn.controller.logger, "ProjectRunTest", oneUserOnceTestController, STCTest.MAIN_COMPONENT_NAME), "RunOneUserOnce")).start();
					
					controller.getLogger().log(methodDesc, "Test run launched - RunGuid:['" + runGuid + "']");
				}
				catch (Exception e)
				{
					try{if(oneUserOnceTestController!=null)oneUserOnceTestController.destroy();}catch(Throwable ignore){}
					try{if(controllerSelfConnection!=null)controllerSelfConnection.disconnect();}catch(Throwable ignore){}
					
					exc = new SCException(SCProtocol.INTERNAL_ERR, "Run " + testDescription + " Failed - Unable to create/launch root (RunOneUserOnce) TestController.", e);
				}
			}
			
			if (exc != null)
				throw exc;
			
			return runGuid;
		}
		else
			return runSnapshot(methodDesc, conn, takeTestSnapshot(methodDesc, testId));
	}
	
	private String resolveTest(String methodDesc, String testId, String componentMappingId) throws SCException
	{
		methodDesc += ".resolveTest('" + testId + "', '" + componentMappingId + "')";
		
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
				
		String behaviour = getComponentBehaviour(methodDesc, componentId, true);
		
		//if (getComponentType(methodDesc, componentId).equalsIgnoreCase(WORKFLOW_TLA))
		{
			try
			{
				StppdbQuery query = doQuery(methodDesc, "SELECT Placeholder, PlaceholderComponentMapping FROM TestMappings WHERE WorkflowComponentMapping='" + componentMappingId + "'");
				
				int placeholdersCount = query.getRowCount();
				
				if (placeholdersCount > 0)
				{
					Scapa5Test test = new Scapa5Test(TEMTestComponent.constructFromTask(behaviour, componentMappingId));
					
					for (int i=0; i<placeholdersCount; i++)
					{
						String placeholderName = query.getCell(i, 0);
						String placeholderComponentMappingId = query.getCell(i, 1);
						
						Scapa5TestComponent placeholderComponent = test.getComponent(placeholderName);
						
						if (placeholderComponent != null)
							placeholderComponent.setTaskString(HexData.stringToHexString(resolveTest(methodDesc, testId, placeholderComponentMappingId)));
						else
							throw new SCException(SCProtocol.INTERNAL_ERR, "Cannot construct test model for Test '" + getObjectName(methodDesc, TEST_TYPE, testId) + "' - Placeholder '" + placeholderName + "' not found in Workflow behaviour");
					}
					
					behaviour = new DocumentHelper().convertDocumentToStringNoDTD(test.getScapaPapiTestComponent().getDomElement().getOwnerDocument());
				}
				
				query.close();
			}
			catch (Exception e)
			{
				throw e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to construct test model object from behaviour (Task XML)", e);
			}
		}
		
		return behaviour;
	}


	private String resolveSnapshot(String methodDesc, String snapshotId, String behaviourMappingId) throws SCException
	{
		methodDesc += ".resolveSnapshot('" + snapshotId + "', '" + behaviourMappingId + "')";
				
		String behaviour = getBehaviourBehaviour(methodDesc, getBehaviourForMapping(methodDesc, behaviourMappingId), true);
		
		//if (getBehaviourMappingType(methodDesc, behaviourMappingId).equalsIgnoreCase(WORKFLOW_TLA))
		{
			try
			{
				StppdbQuery query = doQuery(methodDesc, "SELECT Placeholder, PlaceholderBehaviourMapping FROM SnapshotMappings WHERE WorkflowBehaviourMapping='" + behaviourMappingId + "'");
				
				int placeholdersCount = query.getRowCount();
				
				if (placeholdersCount > 0)
				{
					Scapa5Test test = new Scapa5Test(TEMTestComponent.constructFromTask(behaviour, behaviourMappingId));
					
					for (int i=0; i<placeholdersCount; i++)
					{
						String placeholderName = query.getCell(i, 0);
						String placeholderBehaviourMappingId = query.getCell(i, 1);
						
						Scapa5TestComponent placeholderComponent = test.getComponent(placeholderName);
						
						if (placeholderComponent != null)
							placeholderComponent.setTaskString(HexData.stringToHexString(resolveSnapshot(methodDesc, snapshotId, placeholderBehaviourMappingId)));
						else
							throw new SCException(SCProtocol.INTERNAL_ERR, "Cannot construct test model for Snapshot '" + getObjectName(methodDesc, SNAPSHOT_TYPE, snapshotId) + "' in Test '" + getObjectName(methodDesc, TEST_TYPE, singleCellQuery(methodDesc, "SELECT Test FROM Snapshots WHERE Id='" + snapshotId + "'", "Test")) + "' - Placeholder '" + placeholderName + "' not found in Workflow behaviour");
					}
					
					behaviour = new DocumentHelper().convertDocumentToStringNoDTD(test.getScapaPapiTestComponent().getDomElement().getOwnerDocument());
				}
				
				query.close();
			}
			catch (Exception e)
			{
				throw e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to construct test model object from behaviour (Task XML)", e);
			}
		}
		
		return behaviour;
	}
	
	private String checkTestMappings(String methodDesc, String testId) throws SCException
	{
		methodDesc += ".checkTestMappings('" + testId + "'";
		
		String name = getObjectName(methodDesc, TEST_TYPE, testId);

		String componentMappingId = getTestComponentMapping(methodDesc, testId);
		
		if (!Utilities.isBlank(componentMappingId))
			checkTestComponentMappings(methodDesc, testId, componentMappingId, 1);
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot identify or create " + SNAPSHOT_TYPE + ". " + TEST_TYPE + " '" + name + "' is not mapped to any " + WORKFLOW_TYPE + " or " + SCENARIO_TYPE);
		
		return componentMappingId;
	}
	
	private void checkTestComponentMappings(String methodDesc, String testId, String componentMappingId, int level) throws SCException
	{
		methodDesc += ".checkTestComponentMappings('" + testId + "', '" + componentMappingId + "', Level:" + level + ")";
		
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
		
		//if (getComponentType(methodDesc, componentId).equalsIgnoreCase(WORKFLOW_TLA))
		{
			String [] scenarioPlaceholders = getComponentPlaceholderNames(methodDesc, componentId);
			
			for (int i=0; i<scenarioPlaceholders.length; i++)
			{
				String placeholderComponentMappingId = getPlaceholderComponentMapping(methodDesc, componentMappingId, scenarioPlaceholders[i]);
				
				if (!Utilities.isBlank(placeholderComponentMappingId))
					checkTestComponentMappings(methodDesc, testId, placeholderComponentMappingId, level+1);
				else
					throw new SCException(SCProtocol.USEAGE_ERR, "Cannot identify or create " + SNAPSHOT_TYPE + ". " + TEST_TYPE + " '" + getObjectName(methodDesc, TEST_TYPE, testId) + "' " + (level>1?"contains a mapping (level " + level + ")":"is mapped") + " to " + WORKFLOW_TYPE + " '" + getObjectName(methodDesc, WORKFLOW_TYPE, componentId) + "' with its Placeholder '" + scenarioPlaceholders[i] + "' not mapped to any " + WORKFLOW_TYPE + " or " + SCENARIO_TYPE);
			}
		}
	}
	
	private boolean matchMappings(String methodDesc, String behaviourMappingId, String componentMappingId) throws SCException
	{
		methodDesc += ".matchMappings('" + behaviourMappingId + "', '" + componentMappingId + "')";
		
		boolean matched = false;
		
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
		String componentType = getComponentType(methodDesc, componentId);
		
		if (componentType.equalsIgnoreCase(getBehaviourMappingType(methodDesc, behaviourMappingId)))
		{
			if (getComponentName(methodDesc, componentId).equals(getBehaviourMappingName(methodDesc, behaviourMappingId)))
			{
				String behaviourId = getBehaviourForMapping(methodDesc, behaviourMappingId);
				
				String behaviourDigest = singleCellQuery(methodDesc, "SELECT Digest FROM Behaviours WHERE Id='" + behaviourId + "'", "BehaviourDigest");
		
				if (behaviourDigest.equals(getComponentBehaviourDigest(methodDesc, componentId, false)))
				{
					matched = true;
					
					//if (componentType.equalsIgnoreCase(WORKFLOW_TLA))
					{
						String [] scenarioPlaceholders = getComponentPlaceholderNames(methodDesc, componentId);
						
						for (int i=0; i<scenarioPlaceholders.length && matched; i++)
						{
							String placeholderComponentMappingId = getPlaceholderComponentMapping(methodDesc, componentMappingId, scenarioPlaceholders[i]);
							
							if (!Utilities.isBlank(placeholderComponentMappingId))
							{
								String placeholderBehaviourMappingId = getPlaceholderBehaviourMapping(methodDesc, behaviourMappingId, scenarioPlaceholders[i]);
								
								matched = matchMappings(methodDesc, placeholderBehaviourMappingId, placeholderComponentMappingId);
							}
							else
								throw new SCException(SCProtocol.USEAGE_ERR, "Cannot take Test Snapshot. Component Placeholder " + componentMappingId + " (" + scenarioPlaceholders[i] + ") is not mapped to any " + COMPONENT_TYPE);
						}
					}
				}
			}
		}
			
		return matched;
	}
	
	private String createSnapshot(String methodDesc, String testId, String engineHost, int enginePort, int logLevel, int waitTime) throws SCException
	{
		methodDesc += ".createSnapshot('" + testId + "')";
		
		String snapshotId = "";
		
		//String engineHost = getTestEngineHost(methodDesc, testId);
		//int enginePort = getTestEnginePort(methodDesc, testId);
		//int logLevel = getTestLogLevel(methodDesc, testId);
		
		String behaviourMappingId = createTestBehaviourMapping(methodDesc, testId);

		String sql = "INSERT INTO Snapshots (Id, Name, Test, BehaviourMapping, EngineHost, EnginePort, LogLevel, WaitTime) VALUES ('" + (snapshotId = getUniqueId(methodDesc, SNAPSHOT_TYPE)) + "', '" + SCController.escapeSingleQuotes(getUniqueSnapshotName(methodDesc, testId)) + "', '" + testId + "', '" + behaviourMappingId + "', '" + engineHost + "', " + enginePort + ", " + logLevel + ", " + waitTime + ")";
		
		try
		{
			doUpdate(methodDesc, sql);
		}
		catch (SCException e)
		{
			try{doUpdate(methodDesc, "ALTER TABLE Snapshots ADD EngineHost VARCHAR(255)");}catch (SCException ignore){}
			try{doUpdate(methodDesc, "ALTER TABLE Snapshots ADD EnginePort INTEGER");}catch (SCException ignore){}
			try{doUpdate(methodDesc, "ALTER TABLE Snapshots ADD LogLevel INTEGER");}catch (SCException ignore){}
			try{doUpdate(methodDesc, "ALTER TABLE Snapshots ADD WaitTime INTEGER");}catch (SCException ignore){}
			
			doUpdate(methodDesc, sql);
		}
		
		controller.getLogger().log(methodDesc, "New Snapshot Created - SnapshotId:['" + snapshotId + "']");
		
		return snapshotId;
	}

	private String createTestBehaviourMapping(String methodDesc, String testId) throws SCException
	{
		methodDesc += ".createTestBehaviourMapping('" + testId + "')";
		
		String componentMappingId = getTestComponentMapping(methodDesc, testId);
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
		String componentName = getComponentName(methodDesc, componentId);
		String componentType = getComponentType(methodDesc, componentId);
		String behaviourId = getBehaviourId(methodDesc, componentId);
		String behaviourMappingId = "";
		
		doUpdate(methodDesc, "INSERT INTO BehaviourMappings (Id, Behaviour, Name, Type) VALUES ('" + (behaviourMappingId = getUniqueId(methodDesc, BEHAVIOUR_MAPPING_TYPE)) + "', '" + behaviourId + "', '" + SCController.escapeSingleQuotes(componentName) + "', '" + componentType + "')");
		
		createPlaceholderBehaviourMappings(methodDesc, behaviourMappingId, componentMappingId);
		
		controller.logString(methodDesc, Logger.INFO, BEHAVIOUR_MAPPING_TYPE, behaviourMappingId);
		
		return behaviourMappingId;
	}
	
	private void createPlaceholderBehaviourMappings(String methodDesc, String workflowBehaviourMappingId, String workflowComponentMappingId) throws SCException
	{
		methodDesc += ".createPlaceholderBehaviourMappings('" + workflowBehaviourMappingId + "', '" + workflowComponentMappingId + "')";
		
		String workflowId = getComponentForMapping(methodDesc, workflowComponentMappingId);
		
		//if (getComponentType(methodDesc, workflowId).equalsIgnoreCase(WORKFLOW_TLA))
		{
			String [] scenarioPlaceholders = getComponentPlaceholderNames(methodDesc, workflowId);
			
			for (int i=0; i<scenarioPlaceholders.length; i++)
				createPlaceholderBehaviourMapping(methodDesc, workflowBehaviourMappingId, workflowComponentMappingId, scenarioPlaceholders[i]);
		}
	}
	
	private void createPlaceholderBehaviourMapping(String methodDesc, String workflowBehaviourMappingId, String workflowComponentMappingId, String placeholder) throws SCException
	{
		methodDesc += ".createPlaceholderBehaviourMapping('" + workflowBehaviourMappingId + "', '" + workflowComponentMappingId + "', '" + placeholder + "')";
		
		String placeholderComponentMappingId = getPlaceholderComponentMapping(methodDesc, workflowComponentMappingId, placeholder);
		
		if (!Utilities.isBlank(placeholderComponentMappingId))
		{
			String placeholderComponentId = getComponentForMapping(methodDesc, placeholderComponentMappingId);
			
			String componentName = getComponentName(methodDesc, placeholderComponentId);
			String componentType = getComponentType(methodDesc, placeholderComponentId);
			
			String behaviourId = getBehaviourId(methodDesc, placeholderComponentId);
			
			String placeholderBehaviourMappingId = null;
			
			doUpdate(methodDesc, "INSERT INTO BehaviourMappings (Id, Behaviour, Name, Type) VALUES ('" + (placeholderBehaviourMappingId = getUniqueId(methodDesc, BEHAVIOUR_MAPPING_TYPE)) + "', '" + behaviourId + "', '" + SCController.escapeSingleQuotes(componentName) + "', '" + componentType + "')");
			
			doUpdate(methodDesc, "INSERT INTO SnapshotMappings (WorkflowBehaviourMapping, Placeholder, PlaceholderBehaviourMapping) VALUES ('" + workflowBehaviourMappingId + "', '" + SCController.escapeSingleQuotes(placeholder) + "', '" + placeholderBehaviourMappingId + "')");
			
			createPlaceholderBehaviourMappings(methodDesc, placeholderBehaviourMappingId, placeholderComponentMappingId);
			
			controller.logString(methodDesc, Logger.INFO, "Placeholder " + BEHAVIOUR_MAPPING_TYPE, placeholderBehaviourMappingId);
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot take Test Snapshot. Component Placeholder " + workflowComponentMappingId + " (" + placeholder + ") is not mapped to any " + COMPONENT_TYPE);
	}

	private String getBehaviourId(String methodDesc, String componentId) throws SCException
	{
		methodDesc += ".getBehaviourId('" + componentId + "')";
		
		String getSql = "SELECT Behaviours.Id AS BehaviourId FROM Behaviours JOIN Components ON Behaviours.Digest=Components.Digest WHERE Components.Id='" + componentId + "'";
				
		String behaviourId = getId(methodDesc, null, getSql, "BehaviourId");
		
		if (Utilities.isBlank(behaviourId))
		{
			String behaviour = getComponentBehaviour(methodDesc, componentId, false);
			String digest = getComponentBehaviourDigest(methodDesc, componentId, false);
			
			behaviourId = getId(methodDesc,
								"INSERT INTO Behaviours (Id, Behaviour, Digest) VALUES ('" + getUniqueId(methodDesc, BEHAVIOUR_TYPE) + "', '" + behaviour + "', '" + digest + "')",
								getSql,
								"BehaviourId");
		}
		
		controller.logString(methodDesc, Logger.INFO, BEHAVIOUR_TYPE, behaviourId);
		
		return behaviourId;
	}
	
	public String getSnapshotBehaviourMapping(String methodDesc, String snapshotId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getSnapshotBehaviourMapping('" + snapshotId + "')", "SELECT BehaviourMapping FROM Snapshots WHERE Id='" + snapshotId + "'", BEHAVIOUR_MAPPING_TYPE, "Snapshot", snapshotId);
	}
	
	public String getPlaceholderBehaviourMapping(String methodDesc, String workflowBehaviourMappingId, String placeholderName) throws SCException
	{
		return singleCellQuery(methodDesc + ".getPlaceholderBehaviourMapping('" + workflowBehaviourMappingId + "', '" + placeholderName + "')", "SELECT PlaceholderBehaviourMapping FROM SnapshotMappings WHERE WorkflowBehaviourMapping='" + workflowBehaviourMappingId + "' AND Placeholder='" + placeholderName + "'", "PlaceholderBehaviourMapping");
	}
	
	private void deleteBehaviourMappings(String methodDesc, String behaviourMappingId) throws SCException
	{
		methodDesc += ".deleteBehaviourMappings('" + behaviourMappingId + "')";
		
		if (!Utilities.isBlank(behaviourMappingId))
		{
			String [] subMappings = getStringList(methodDesc, "BehaviourMappings", "SELECT PlaceholderBehaviourMapping FROM SnapshotMappings WHERE WorkflowBehaviourMapping='" + behaviourMappingId + "'");
			
			for (int i=0; i<subMappings.length; i++)
				deleteBehaviourMappings(methodDesc, subMappings[i]);
			
			deleteObject(methodDesc, BEHAVIOUR_MAPPING_TYPE, behaviourMappingId);
		}
	}
	
	public String getBehaviourMappingType(String methodDesc, String id) throws SCException
	{
		return singleCellQuery(methodDesc + ".getBehaviourMappingType('" + id + "')", "SELECT Type FROM BehaviourMappings WHERE Id='" + id + "'", "BehaviourType", BEHAVIOUR_MAPPING_TYPE, id);
	}
	
	public String getBehaviourMappingName(String methodDesc, String id) throws SCException
	{
		return getObjectName(methodDesc, BEHAVIOUR_MAPPING_TYPE, id);
	}
	
	public String getBehaviourForMapping(String methodDesc, String behaviourMappingId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getBehaviourForMapping('" + behaviourMappingId + "')", "SELECT Behaviour FROM BehaviourMappings WHERE Id='" + behaviourMappingId + "'", BEHAVIOUR_TYPE, BEHAVIOUR_MAPPING_TYPE, behaviourMappingId);
	}
	
	public String getBehaviourBehaviour(String methodDesc, String behaviourId, boolean decode) throws SCException
	{
		String behaviour = singleCellQuery(methodDesc + ".getBehaviourBehaviour('" + behaviourId + "')", "SELECT Behaviour FROM Behaviours WHERE Id='" + behaviourId + "'", BEHAVIOUR_TYPE, BEHAVIOUR_TYPE, behaviourId);
		return decode ? HexData.hexStringToString(behaviour): behaviour;
	}
	
	public String runSnapshot(String methodDesc, SCConnection conn, String snapshotId) throws SCException
	{
		methodDesc += ".runSnapshot('" + snapshotId + "')";
		
		String runGuid = null;
		SCException exc = null;
		
		StppdbQuery q = doQuery(methodDesc, "SELECT Name, Test, BehaviourMapping FROM Snapshots WHERE Id='" + snapshotId + "'");
		
		String snapshotName = q.getCell(0,0);
		String testId = q.getCell(0, 1);
		String snapshotBehaviourMapping = q.getCell(0, 2);

		String engineHost = "localhost";
		int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
		int logLevel = 1;
		int simulatedWaitTime = -1;
		
		q.close();

		try
		{
			q = doQuery(methodDesc, "SELECT EngineHost, EnginePort, LogLevel FROM Snapshots WHERE Id='" + snapshotId + "'");
			
			String tmp = q.getCell(0, 0);
			if (tmp != null && !tmp.equals(""))
				engineHost = tmp;
			
			tmp = q.getCell(0, 1);
			if (tmp != null && !tmp.equals(""))
				try{enginePort = Integer.parseInt(tmp);}catch(Exception ignore){}
			
			tmp = q.getCell(0, 2);
			if (tmp != null && !tmp.equals(""))	
				try{logLevel = Integer.parseInt(tmp);}catch(Exception ignore){}
			
			q.close();

		}
		catch (SCException ignore){}
		
		try
		{
			q = doQuery(methodDesc, "SELECT WaitTime FROM Snapshots WHERE Id='" + snapshotId + "'");
			
			String tmp = q.getCell(0, 0);
			if (tmp != null && !tmp.equals(""))
				try{simulatedWaitTime = Integer.parseInt(tmp);}catch(Exception ignore){}
			q.close();

		}
		catch (SCException ignore)
		{
			//try{doUpdate(methodDesc, "ALTER TABLE Snapshots ADD WaitTime Integer");}catch(SCException ignoreToo){}
		}
		
		if (simulatedWaitTime < 0)
		{
			simulatedWaitTime = getSnapshotComponentWaitTime(methodDesc, snapshotId);
			
			//try{doUpdate(methodDesc, "UPDATE Snapshots SET WaitTime=" + simulatedWaitTime + " WHERE Id='" + snapshotId + "'");}catch(SCException ignore){}
		}

		String testName = getObjectName(methodDesc, TEST_TYPE, testId);
		

		//getObjectName(methodDesc, SNAPSHOT_TYPE, snapshotId);
		String snapshotDescription = "Snapshot '" + snapshotName + "' in Test '" + testName + "'";
		//String snapshotBehaviourMapping = getSnapshotBehaviourMapping(methodDesc, snapshotId);
		String snapshotBehaviour = resolveSnapshot(methodDesc, snapshotId, snapshotBehaviourMapping);

		/*
		String testId = singleCellQuery(methodDesc, "SELECT Test FROM Snapshots WHERE Id='" + snapshotId + "'", "Test");
		String testName = getObjectName(methodDesc, TEST_TYPE, testId);
		String testEngineHost = getTestEngineHost(methodDesc, testId);
		int testEnginePort = getTestEnginePort(methodDesc, testId);
		int testLogLevel = getTestLogLevel(methodDesc, testId);
		String snapshotName = getObjectName(methodDesc, SNAPSHOT_TYPE, snapshotId);
		String snapshotDescription = "Snapshot '" + snapshotName + "' in Test '" + testName + "'";
		String snapshotBehaviourMapping = getSnapshotBehaviourMapping(methodDesc, snapshotId);
		String snapshotBehaviour = resolveSnapshot(methodDesc, snapshotId, snapshotBehaviourMapping);
		*/
		
		// 1. Check the behaviour against the Snapshot database, creating a new Snapshot database if necessary
		int snapshotConnection = conn.controller.resultsDatabases.connect(methodDesc, conn, projectName, snapshotId, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(snapshotConnection);
		try
		{
			if (db.getTestDefinition(methodDesc).equals("") && db.getRunCount(methodDesc) == 0)
				db.setTestDefinition(methodDesc, snapshotBehaviour);
			else if (!db.getTestDefinitionDigest(methodDesc).equals(SCLegacyProject.getDigest(HexData.stringToHexString(snapshotBehaviour))))
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Run " + snapshotDescription + " Failed - The Snapshot behaviour in the Project database does not match the one in the Snapshot database");
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Run " + snapshotDescription + " Failed - Unable to create/verify Snapshot database.", e);

		}
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, snapshotConnection);			
		
		// 2. Use the Scapa API to create a new TestController, configure it with the Snapshot behaviour, start the test and launch a 'run one user once' thread controlling it.
		if (exc == null)
		{
			ScapaJapiController controllerSelfConnection = null;
			ScapaJapiTestController oneUserOnceTestController = null;
			
			try
			{
				controllerSelfConnection = conn.controller.scapi.controllerConnect("localhost", controller.getPort());
				
				oneUserOnceTestController = SCController.ALWAYS_RUN_TESTCONTROLLERS_IN_PROCESS ? controllerSelfConnection.testControllerCreateInProc() : controllerSelfConnection.testControllerCreate();
				
				controllerSelfConnection.disconnect();
				controllerSelfConnection = null;
				
				//oneUserOnceTestController.setLogLevel(5);
				
				String runName;
				
				runGuid = "" + System.currentTimeMillis();
				
				while (Integer.parseInt(singleCellQuery(methodDesc, "SELECT Count(Id) FROM Runs WHERE RunGuid=" + runGuid + " OR Id='" + RUN_TLA + runGuid + "'", "RunCount")) > 0)
					runGuid = "" + System.currentTimeMillis();
				
				doUpdate(methodDesc, "INSERT INTO Runs (Id, Snapshot, Name, RunGuid) VALUES ('" + RUN_TLA + runGuid + "', '" + snapshotId + "', '" + SCController.escapeSingleQuotes(runName = getUniqueRunName(methodDesc, conn, snapshotId)) + "', " + runGuid + ")");
				
				//String componentName = getBehaviourMappingName(snapshotBehaviourMapping);
				
				oneUserOnceTestController.setLogLevel(logLevel);
				oneUserOnceTestController.configureSetEngineDistribution(engineHost + ":" + enginePort);
				oneUserOnceTestController.configureSetTestName(runName);
				oneUserOnceTestController.configureSetProjectTestId(projectName, testId);
				oneUserOnceTestController.configureSetProjectSnapshotId(projectName, snapshotId);
				oneUserOnceTestController.configureSetRunGuid(runGuid);
				oneUserOnceTestController.configureAddTestComponent(STCTest.MAIN_COMPONENT_NAME, snapshotBehaviour);
				if (simulatedWaitTime >= 0)
					oneUserOnceTestController.getTestComponent(STCTest.MAIN_COMPONENT_NAME).configureSimulatedWaitTime(simulatedWaitTime);
				
				//oneUserOnceTestController.getTestComponent(STCTest.MAIN_COMPONENT_NAME).configureDriveByThroughput();
				
				oneUserOnceTestController.startTest();
				
				(new Thread(null, new OneUserOnceRunner(conn.controller.logger, "ProjectRunSnapshot", oneUserOnceTestController, STCTest.MAIN_COMPONENT_NAME), "RunOneUserOnce")).start();
				
				controller.getLogger().log(methodDesc, "Snapshot run launched - RunGuid:['" + runGuid + "']");
			}
			catch (Exception e)
			{
				try{if(runGuid!=null)deleteRun(methodDesc, conn, snapshotId, runGuid, SNAPSHOT_TYPE);}catch(Throwable ignore){}
				try{if(oneUserOnceTestController!=null)oneUserOnceTestController.destroy();}catch(Throwable ignore){}
				try{if(controllerSelfConnection!=null)controllerSelfConnection.disconnect();}catch(Throwable ignore){}
				
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Run " + snapshotDescription + " Failed - Unable to create/launch root (run-one-user-once) TestController.", e);
			}
		}
		
		if (exc != null)
			throw exc;
		
		return runGuid;
	}
	
	private int connectStppdb(String methodDesc, SCConnection conn, String projectName, String id, String type, boolean readOnly) throws SCException
	{
		// The id may be a Test id or a Snapshot id.
		
		if (type.equals(TEST_TYPE))
			return conn.controller.resultsDatabases.connectTestStppdb(methodDesc, conn, projectName, id, readOnly);
		else
			return conn.controller.resultsDatabases.connect(methodDesc, conn, projectName, id, readOnly);
	}
	
	public String [] getRuns(String methodDesc, SCConnection conn, String id, String type, boolean sort) throws SCException
	{
		methodDesc += ".get" + type + "Runs('" + id + "', Sort=" + sort + ")";
		
		SCException exc = null;

		//ArrayList<String> projectRunGuids = getStringArrayList(methodDesc, "Project-RunGuids", "SELECT RunGuid FROM Runs WHERE Snapshot='" + id + "'");
		
		ArrayList<String> runGuids = new ArrayList<String>();
		
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, true);
		
		if (stppdbConnectionId != 0)
		{
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);
	
			try
			{
				StppdbQuery query = db.stppdbQuery(methodDesc, "SELECT RunGuid FROM Runs WHERE ParentRunId IS NULL");
				int rowCount = query.getRowCount();
				
				for (int i=0; i<rowCount; i++)
					runGuids.add(query.getCell(i, 0));
				
				query.close();
			}
			catch (Exception e)
			{
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to get RunGuids from " + type + " stppdb '" + db.getDBPath() + "'", e);
			}
			
			conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		}
		else if (!type.equalsIgnoreCase(TEST_TYPE)) // For a Test, a non-existent results database (.tdb file) is perfectly fine.
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to find database file for " + type + " " + id); // Otherwise we shouldn't ever get here because connectStppdb will already have thrown an exception if the database file doesn't exist.
		}
		
		if (exc != null)
			throw exc;
		
		//snapshotRunGuids.removeAll(runGuids);
		//for (int i=0; i<snapshotRunGuids.size(); i++)
		//	runGuids.add(snapshotRunGuids.get(i));
		
		String [] runs = (sort ? Utilities.sortAlphabetically(runGuids) : runGuids).toArray(new String[0]);
		
		controller.logStringArray(methodDesc, Logger.INFO, "RunGuids", runs);
		
		return runs;
	}
	
	public int getRunsCount(String methodDesc, SCConnection conn, String id, String type) throws SCException
	{
		methodDesc += ".get" + type + "RunsCount('" + id + "')";
		
		SCException exc = null;

		int runCount = 0;
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, true);
		
		if (stppdbConnectionId != 0)
		{
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);
	
			try
			{
				StppdbQuery query = db.stppdbQuery(methodDesc, "SELECT COUNT(RunId) FROM Runs WHERE ParentRunId IS NULL");
				runCount = Integer.parseInt(query.getCell(0, 0));
				query.close();
			}
			catch (Exception e)
			{
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to count root Runs in " + type + " stppdb '" + db.getDBPath() + "'", e);
			}
			
			conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		}
		else if (!type.equalsIgnoreCase(TEST_TYPE)) // For a Test, a non-existent results database (.tdb file) is perfectly fine.
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to find database file for " + type + " " + id); // Otherwise we shouldn't ever get here because connectStppdb will already have thrown an exception if the database file doesn't exist.
		}
		
		if (exc != null)
			throw exc;

		return runCount;
	}
	
	public String [] getChildRuns(String methodDesc, SCConnection conn, String id, String parentRunGuid, String type) throws SCException
	{
		methodDesc += ".get" + type + "ChildRuns('" + id + ", '" + parentRunGuid + "')";
		
		SCException exc = null;
		String [] runGuids = new String[0];
		
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);

		try
		{
			StppdbQuery query = db.stppdbQuery(methodDesc, "SELECT childRuns.RunGuid FROM Runs AS childRuns JOIN Runs AS parentRun ON childRuns.ParentRunId=parentRun.RunId WHERE parentRun.RunGuid=" + parentRunGuid);
			
			runGuids = new String[query.getRowCount()];
			for (int i=0; i<runGuids.length; i++)
				runGuids[i] = query.getCell(i, 0);
			
			query.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to get child RunGuids from " + type + " stppdb '" + db.getDBPath() + "'", e);
		}
		
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		
		if (exc != null)
			throw exc;
		
		controller.logStringArray(methodDesc, Logger.INFO, "ChildRuns", runGuids);
		
		return runGuids;
	}

	public int getChildRunsCount(String methodDesc, SCConnection conn, String id, String parentRunGuid, String type) throws SCException
	{
		methodDesc += ".get" + type + "ChildRunsCount('" + id + "', '" + parentRunGuid + "')";
		
		SCException exc = null;
		int runsCount = 0;
		
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);

		try
		{
			StppdbQuery query = db.stppdbQuery(methodDesc, "SELECT COUNT(childRuns.RunGuid) FROM Runs AS childRuns JOIN Runs AS parentRun ON childRuns.ParentRunId=parentRun.RunId WHERE parentRun.RunGuid=" + parentRunGuid);
			runsCount = Integer.parseInt(query.getCell(0, 0));
			query.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to get child runs count from " + type + " stppdb '" + db.getDBPath() + "'", e);
		}
		
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		
		if (exc != null)
			throw exc;
		
		controller.getLogger().log(methodDesc, "RunCount:[" + runsCount + "]");
		
		return runsCount;
	}
	
	public String getRunName(String methodDesc, SCConnection conn, String id, String runGuid, String type) throws SCException
	{
		methodDesc += ".get" + type + "RunName('" + id + "', '" + runGuid + "')";
		
		String name = null;
		
		if (type.equals(SNAPSHOT_TYPE))
			name = singleCellQuery(methodDesc, "SELECT Name FROM Runs WHERE RunGuid=" + runGuid + " AND Snapshot='" + id + "'", "RunName");
		
		if (name == null || name.equals(""))
		{
			SCException exc = null;
			
			int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, true);
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);

			try
			{
				StppdbQuery runName = db.stppdbQuery(methodDesc, "SELECT Name FROM Runs WHERE RunGuid=" + runGuid);
				
				if (runName.getRowCount() > 0)
					name = runName.getCell(0, 0);
				else
					exc = new SCException(SCProtocol.USEAGE_ERR, RUN_TYPE + ":[" + runGuid + "] not found in " + type + " stppdb '" + db.getDBPath() + "'");
				
				runName.close();
			}
			catch (Exception e)
			{
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Get name for " + RUN_TYPE + ":[" + runGuid + "] Failed - Failed to get Run Name from " + type + " stppdb '" + db.getDBPath() + "'", e);
			}
			conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
			
			if (exc != null)
				throw exc;
			
			controller.logString(methodDesc, Logger.INFO, "RunName", name);
		}
		
		return name;
	}
	
	public void setRunName(String methodDesc, SCConnection conn, String id, String runGuid, String name, String type) throws SCException
	{
		methodDesc += ".set" + type + "RunName('" + id + "', '" + runGuid + "')";
		
		SCException exc = null;
		
		String escName = SCController.escapeSingleQuotes(name);
		
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);
	
		try
		{
			db.stppdbUpdate(methodDesc, "UPDATE Runs SET Name='" + escName + "' WHERE RunGuid=" + runGuid);
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Rename " + RUN_TYPE + ":[" + runGuid + "] Failed - Failed to rename Run in " + type + " stppdb '" + db.getDBPath() + "'", e);
		}
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		
		if (exc == null)
		{
			if (type.equals(SNAPSHOT_TYPE))
				doUpdate(methodDesc, "UPDATE Runs SET Name='" + escName + "' WHERE RunGuid=" + runGuid + " AND Snapshot='" + id + "'");
		}
		else
			throw exc;
		
		controller.getLogger().log(methodDesc, "Run name changed to '" + name + "'");
	}

	public String getRunDescription(String methodDesc, SCConnection conn, String id, String runGuid, String type) throws SCException
	{
		methodDesc += ".get" + type + "RunDescription('" + id + "', '" + runGuid + "')";
		
		String description = null;
		if (type.equals(SNAPSHOT_TYPE))
			description = singleCellQuery(methodDesc, "SELECT Description FROM Runs WHERE RunGuid=" + runGuid + " AND Snapshot='" + id + "'", "RunDescription");
		
		if (description == null || description.equals(""))
		{
			SCException exc = null;
			
			int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, true);
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);
			try
			{
				StppdbQuery runName = db.stppdbQuery(methodDesc, "SELECT RunLabel FROM Runs WHERE RunGuid=" + runGuid);
				
				if (runName.getRowCount() > 0)
					description = runName.getCell(0, 0);
				else
					exc = new SCException(SCProtocol.USEAGE_ERR, RUN_TYPE + ":[" + runGuid + "] not found in " + type + " stppdb '" + db.getDBPath() + "'");
				
				runName.close();
			}
			catch (Exception e)
			{
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Get description for " + RUN_TYPE + ":[" + runGuid + "] Failed - Failed to get RunLabel from " + type + " stppdb '" + db.getDBPath() + "'", e);
			}
			conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
			
			if (exc != null)
				throw exc;
		}
		
		controller.logString(methodDesc, Logger.INFO, "RunDescription", description);
		
		return description;
	}
	
	public void setRunDescription(String methodDesc, SCConnection conn, String id, String runGuid, String description, String type) throws SCException
	{
		methodDesc += ".set" + type + "RunDescription('" + id + "', '" + runGuid + "')";
		
		SCException exc = null;
		
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);

		String escDesc = SCController.escapeSingleQuotes(description);
		
		try
		{
			db.stppdbUpdate(methodDesc, "UPDATE Runs SET RunLabel='" + escDesc + "' WHERE RunGuid=" + runGuid);
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Set description for " + RUN_TYPE + ":[" + runGuid + "] Failed - Failed to set RunLabel in " + type + " stppdb '" + db.getDBPath() + "'", e);
		}
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		
		if (exc == null)
		{
			if (type.equals(SNAPSHOT_TYPE))
				doUpdate(methodDesc, "UPDATE Runs SET Description='" + escDesc + "' WHERE RunGuid=" + runGuid + " AND Snapshot='" + id + "'");
		}
		else
			throw exc;
		
		controller.getLogger().log(methodDesc, "Run description changed to '" + description + "'");
	}
	
	public void deleteRun(String methodDesc, SCConnection conn, String id, String runGuid, String type) throws SCException
	{
		methodDesc += ".delete" + type + "Run('" + id + "', '" + runGuid + "')";
		
		SCException exc = null;
		
		int stppdbConnectionId = connectStppdb(methodDesc, conn, projectName, id, type, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnectionId);
		
		try
		{
			db.stppdbUpdate(methodDesc, "DELETE FROM Runs WHERE RunGuid=" + runGuid);
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Delete " + RUN_TYPE + ":[" + runGuid + "] Failed - Failed to delete Run from " + type + " stppdb '" + db.getDBPath() + "'", e);  
		}
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnectionId);
		
		if (exc == null)
		{
			if (type.equals(SNAPSHOT_TYPE))
				doUpdate(methodDesc, "DELETE FROM Runs WHERE RunGuid=" + runGuid + " AND Snapshot='" + id + "'", true);
		}
		else
			throw exc;
		
		controller.getLogger().log(methodDesc, "Run deleted");
	}

	private String getJdbcId()
	{
		return "jdbc:sqlite:" + getProjectOSFilePath();
	}
	
	private synchronized Connection connect(String callingMethodDesc, boolean readOnly) throws SCException
	{
		String methodDesc = callingMethodDesc + ".connect";
		
		Connection connection;
		
		String connectionId = getJdbcId() + (readOnly ? "_READONLY" : "");
		
		ProjectDBConnectionManager connectionCount = id2ConnectionCount.get(connectionId);
		
		if (connectionCount != null)
		{
			connectionCount.increment(methodDesc);
			connection = connectionCount.connection;
		}
		else
		{
			try
			{
				File file = new File(getProjectOSFilePath() + "").getParentFile();
				
				if (file.exists() || (!readOnly && file.mkdirs()))
				{
					Class.forName(JDBC);	// Initialise JDBC
					
					SQLiteConfig config = new SQLiteConfig();
					config.useLegacyFileFormat(false); // Must be set before creating new db
					config.setPageSize(1024); 
					config.setCacheSize(2000);
					config.setReadOnly(readOnly);
					
					connection = DriverManager.getConnection(getJdbcId(), config.toProperties());
					
					if (!readOnly)
					{
						Statement statement = connection.createStatement();
						statement.execute("PRAGMA foreign_keys = ON");
						statement.close();
					}
					
					id2ConnectionCount.put(connectionId, new ProjectDBConnectionManager(methodDesc, connection, connectionId));
					connection2Id.put(connection, connectionId);
				}
				else
					throw new SCException(SCProtocol.ENVIRONMENT_ERR, (readOnly ? "No such " : "Cannot create ") + PROJECT_TYPE + " folder '" + file.getPath() + "'");
			}
			catch (ClassNotFoundException e)
			{
				throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Cannot initialise " + JDBC, e);
			}
			catch (SQLException e)
			{
				throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Failed to connect to database '" + getJdbcId() + "'", e);
			}
		}
		
		return connection;
	}
	
	private synchronized void disconnect(String methodDesc, Connection connection)
	{
		methodDesc += ".disconnect";
		
		boolean disconnect = true;
		boolean vacuum = false;

		String connectionId = connection2Id.get(connection);
		if (connectionId != null)
		{
			ProjectDBConnectionManager connectionCount = id2ConnectionCount.get(connectionId);
			if (!(disconnect = connectionCount == null))
			{
				connectionCount.decrement(methodDesc);
				vacuum = connectionCount.vacuumOnClose;
			}
		}
		
		if (disconnect)
			closeDBConnection(methodDesc, connection, vacuum);
	}
	
	private synchronized void disconnect(String methodDesc, ProjectDBConnectionManager connectionCount)
	{
		String connectionId = connection2Id.get(connectionCount.connection);

		if (connectionId != null)
			id2ConnectionCount.remove(connectionId);
		connection2Id.remove(connectionCount.connection);
		
		closeDBConnection(methodDesc, connectionCount.connection, connectionCount.vacuumOnClose);
	}
	
	public synchronized void disconnectAll(String methodDesc, String projectOSFilePath, boolean force)
	{
		methodDesc += ".disconnectAll" + (force?"":"Idle") + "ProjectDBConnections";
		
		Enumeration<String> ids = id2ConnectionCount.keys();
		while (ids.hasMoreElements())
		{
			String id = ids.nextElement();
			
			if (id.indexOf(projectOSFilePath) >= 0)
			{
				ProjectDBConnectionManager cc = id2ConnectionCount.get(id);
				
				if (force || cc.count == 0)
					closeDBConnection(methodDesc + "::" + cc.getClass().getSimpleName() + "(" + id + ")", cc.connection, cc.vacuumOnClose);
			}
		}
	}

	private void closeDBConnection(String methodDesc, Connection connection, boolean vacuum)
	{
		if (isDBConnected(connection))
			try
			{
				if (vacuum && !connection.isReadOnly())
					try
					{
						Statement statement = connection.createStatement();
						statement.executeUpdate("VACUUM");
						connection.commit();
					}
					catch (SQLException ignore){}

				connection.close();
				
				controller.logger.verbose(methodDesc, "Project Database Connection Closed");
			}
			catch (SQLException ignore){}
	}
	
	private boolean isDBConnected(Connection connection)
	{
		try{return connection != null && !connection.isClosed();}
		catch (Throwable t){}
		return false;
	}
	
	class ProjectDBConnectionManager implements Runnable
	{
		int SLEEP = 2300;
		Connection connection;
		String desc;
		int count = 1;
		long lastUse = System.currentTimeMillis();
		boolean vacuumOnClose = false;
		
		public ProjectDBConnectionManager(String methodDesc, Connection connection, String desc)
		{
			this.connection = connection;
			this.desc = desc;
			
			Thread projectConnection = new Thread(threadGroup, this);
			projectConnection.setName("SCProjectConnection:" + connection.hashCode());
			projectConnection.start();
			
			controller.logger.verbose(methodDesc(methodDesc) + ".initialise", "ConnectionCount:[" + count + "]");
		}
		
		public void increment(String callingMethodDesc)
		{
			count++;
			lastUse = System.currentTimeMillis();
			
			controller.logger.debug(methodDesc(callingMethodDesc) + ".increment", "ConnectionCount:[" + count + "]");
		}
		
		public void decrement(String callingMethodDesc)
		{
			count--;
			
			if (--count < 0)
				count = 0;
			
			controller.logger.debug(methodDesc(callingMethodDesc) + ".decrement", "ConnectionCount:[" + count + "]");
		}
		
		public void run()
		{
			long MAX_DORMANCY = 10000;
			long LITTLE_SLEEP = 500;
			
			while (count > 0 || System.currentTimeMillis() - lastUse < MAX_DORMANCY)
				try{Thread.sleep(LITTLE_SLEEP);}catch(InterruptedException ignore){}

			disconnect(methodDesc(null) + ".finalise", this);
		}
		
		private String methodDesc(String methodDesc)
		{
			return (methodDesc == null ? "" : (methodDesc + "::")) + getClass().getSimpleName() + "[" + desc + "]";
		}
	}
	
	private String getFolder(String methodDesc, String parentFolderId, String name, boolean create) throws SCException
	{
		methodDesc += ".getFolder('" + name + "', ParentId=" + parentFolderId + " Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		String createSql = null;
		
		boolean root = parentFolderId == null || parentFolderId.equals("");
		
		createFoldersTable(methodDesc);
		
		if (create)
			createSql = "INSERT INTO Folders (Id, ParentFolderId, Name) VALUES ('" + getUniqueId(methodDesc, FOLDER_TYPE) + "', " + (root ? "NULL" : ("'" + parentFolderId + "'")) + ", '" + name + "')";

		String folderId = getId(	methodDesc,
									createSql,
									"SELECT Id FROM Folders WHERE Name='" + name + "' AND ParentFolderId" + (root ? " IS NULL" : ("='" + parentFolderId + "'")),
									"Id");
		
		controller.logString(methodDesc, Logger.INFO, "FolderId", folderId);
		
		return folderId;
	}
	
	private void createFoldersTable(String methodDesc) throws SCException
	{
		if (!foldersTableExists)
		{
			try
			{
				singleCellQuery(methodDesc, "SELECT Id FROM Folder LIMIT 1", "Id");
			}
			catch (SCException e)
			{
				doUpdate(methodDesc, getCreateFoldersSQL());
			}
			
			foldersTableExists = true;
		}
	}
	
	private String getCreateFoldersSQL()
	{
		return "CREATE TABLE IF NOT EXISTS Folders(Id VARCHAR(32) PRIMARY KEY, ParentFolderId VARCHAR(32) REFERENCES Folders(Id) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Description TEXT, CONSTRAINT UniqueFolderName UNIQUE (ParentFolderId, Name))";
	}

	private String getWorkflow(String methodDesc, String name, boolean create) throws SCException
	{
		methodDesc += ".getWorkflow('" + name + "', Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		String createSql = null;
		if (create)
		{
			try
			{
				String hexedBehaviour = HexData.stringToHexString(new DocumentHelper().convertDocumentToString(TEMTestComponent.emptyTask("com.scapatech.scapapapi", name).getDomElement().getOwnerDocument()));
				String digest = getDigest(hexedBehaviour);
				createSql = "INSERT INTO Components (Id, Type, Name, Behaviour, Digest) VALUES ('" + getUniqueId(methodDesc, WORKFLOW_TYPE) + "', '" + prefixes.get(WORKFLOW_TYPE) + "', '" + name + "', '" + hexedBehaviour + "', '" + digest + "')";
			}
			catch (Exception e)
			{
				if (e instanceof SCException)
					throw (SCException)e;
				else
					throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + e.getClass().getSimpleName() + " attempting to create empty Workflow behaviour. " + e.getMessage());
			}
		}
		
		String workflowId = getId(	methodDesc,
									createSql,
									"SELECT Id FROM Components WHERE Name='" + name + "' AND Type='" + prefixes.get(WORKFLOW_TYPE) + "'",
									"Id");
		
		controller.logString(methodDesc, Logger.INFO, "WorkflowId", workflowId);
		
		return workflowId;
	}

	private String getScenario(String methodDesc, String name, String behaviour, boolean create) throws SCException
	{
		methodDesc += ".getScenario('" + name + "', Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		String createSql = null;
		if (create)
		{
			String hexedBehaviour = HexData.stringToHexString(behaviour);
			String digest = getDigest(hexedBehaviour);
			createSql = "INSERT INTO Components (Id, Type, Name, Behaviour, Digest) VALUES ('" + getUniqueId(methodDesc, SCENARIO_TYPE) + "', '" + prefixes.get(SCENARIO_TYPE) + "', '" + name + "', '" + hexedBehaviour + "', '" + digest + "')";
		}
		
		String scenarioId = getId(	methodDesc,
									createSql,
									"SELECT Id FROM Components WHERE Name='" + name + "' AND Type='" + prefixes.get(SCENARIO_TYPE) + "'",
									"Id");
		
		controller.logString(methodDesc, Logger.INFO, "ScenarioId", scenarioId);
		
		return scenarioId;
	}
	
	private String getPlaceholdersCSL(String methodDesc, String behaviour) throws SCException
	{
		StringBuffer list = new StringBuffer();
		
		try
		{
			ArrayList<String> placeholderNames = new Scapa5Test(TEMTestComponent.constructFromTask(behaviour, "getPlaceholders")).getPlaceholderNames();
		
			for (int i=0; i<placeholderNames.size(); i++)
				list.append((i==0?"":",") + placeholderNames.get(i));
		}
		catch (Exception e)
		{
			//throw e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Placeholder names from Task xml", e);
		}
		
		return list.toString();
	}
	
	private String getComponent(String methodDesc, String folderId, String type, String name, String behaviour, boolean hexEncoded, int editorHint, boolean create) throws SCException
	{
		methodDesc += ".getComponent('" + name + "', Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		boolean folderColumnExists = false;		
		try
		{
			singleCellQuery(methodDesc, "SELECT FolderId, Placeholders FROM Components LIMIT 1", "FolderId");
			folderColumnExists = true;
		}
		catch (SCException e){}
		
		String createSql = null;
		if (create)
		{
			String placeholders = getPlaceholdersCSL(methodDesc, behaviour);
			String hexedBehaviour = hexEncoded ? behaviour : HexData.stringToHexString(behaviour);
			String digest = getDigest(hexedBehaviour);
			String idPrefix = type;
			
			int lastDotIndex = idPrefix.lastIndexOf(".");
			
			if (lastDotIndex >= 0)
				idPrefix = idPrefix.substring(lastDotIndex + 1);
				
			createSql = "INSERT INTO Components (Id, Type, Name, Behaviour, Digest, FolderId, Hint, Placeholders) VALUES ('" + getUniqueComponentId(methodDesc, idPrefix) + "', '" + type + "', '" + name + "', '" + hexedBehaviour + "', '" + digest + "', " + (folderId == null || folderId.equals("") ? "NULL" : ("'" + folderId + "'")) + ", " + editorHint + ", '" + placeholders + "')";
			
			if (!folderColumnExists)
			{
				upgradeComponentsTable(methodDesc);
				folderColumnExists = true;
			}
		}
		
		StringBuffer selectSql = new StringBuffer("SELECT Id FROM Components WHERE Name='" + name + "' AND Type='" + type + "'");
		
		if (folderColumnExists)
		{
			selectSql.append(" AND FolderId");
			selectSql.append(folderId == null || folderId.equals("") ? " IS NULL" : ("='" + folderId + "'"));
		}
		
		String componentId = getId(	methodDesc,
									createSql,
									selectSql.toString(),
									"Id");
		
		controller.logString(methodDesc, Logger.INFO, "ComponentId", componentId);
		
		return componentId;
	}
	
	private synchronized void upgradeComponentsTable(String methodDesc) throws SCException
	{
		Statement statement = null;
		SCException exc = null;

		createFoldersTable(methodDesc);
		
		Connection connection = connect(methodDesc, false);	

		try
		{
			connection.setAutoCommit(false);
			
			statement = connection.createStatement();
			
			String sql = "CREATE TABLE ComponentsNew (Id VARCHAR(32) PRIMARY KEY, Type VARCHAR(16) NOT NULL, Name VARCHAR(255) NOT NULL, Description TEXT, Behaviour TEXT NOT NULL, Digest TEXT NOT NULL, FolderId VARCHAR(32) REFERENCES Folders ON DELETE CASCADE ON UPDATE CASCADE, Hint INTEGER, Placeholders TEXT, CONSTRAINT UniqueComponentPerFolder UNIQUE (Name, Type, FolderId))";
			statement.executeUpdate(sql);
			
			sql = "INSERT INTO ComponentsNew (Id, Type, Name, Description, Behaviour, Digest) SELECT Id, Type, Name, Description, Behaviour, Digest FROM Components";
			statement.executeUpdate(sql);
			
			sql = "PRAGMA foreign_keys = OFF";
			statement.execute(sql);
			
			sql = "DROP TABLE Components";
			statement.execute(sql);
			
			sql = "ALTER TABLE ComponentsNew RENAME TO Components";
			statement.execute(sql);
			
			sql = "PRAGMA foreign_keys = ON";
			statement.execute(sql);
			
			connection.commit();
			
			connection.setAutoCommit(true);

			controller.getLogger().verbose(methodDesc, "Components table has been upgraded");
		}
		catch (SQLException e)
		{
			exc = new SCException(SCProtocol.USEAGE_ERR, "Could not upgrade Components table", e);
		}
		
		if (statement != null)
			try{statement.close();}catch(Throwable ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
	}

	private String getTest(String methodDesc, String name, boolean create) throws SCException
	{
		methodDesc += ".getTest('" + name + "', Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		String createSql = null;
		if (create)
			createSql = "INSERT INTO Tests (Id, Name) VALUES ('" + getUniqueId(methodDesc, TEST_TYPE) + "', '" + name + "')";

		String testId = getId(	methodDesc, 
								createSql,
								"SELECT Id FROM Tests WHERE Name='" + name + "'",
								"Id");

		controller.logString(methodDesc, Logger.INFO, "TestId", testId);
		
		return testId;
	}
	
	private String [] getComponents(String methodDesc, String type) throws SCException
	{
		String typeClause = type.equals(WORKFLOW_TYPE) || type.equals(SCENARIO_TYPE) ? (" WHERE Type='" + prefixes.get(type) + "'") : "";
		
		return getStringList(methodDesc + ".get" + type + "s", type + "s", "SELECT Id FROM Components" + typeClause);
	}
	
	private String setComponentMapping(String methodDesc, String componentMappingId, String componentId) throws SCException
	{
		methodDesc += ".setComponentMapping('" + componentMappingId + ", '" + componentId + "')";
		
		String postMappingId = componentMappingId;
		
		if (!componentId.equals(getComponentForMapping(methodDesc, componentMappingId)))
		{
			String [] placeholderMappings = getStringList(methodDesc, "PlaceholderComponentMappings", "SELECT PlaceholderComponentMapping FROM TestMappings WHERE WorkflowComponentMapping='" + componentMappingId + "'");
			
			for (int i=0; i<placeholderMappings.length; i++)
				deleteComponentMappings(methodDesc, placeholderMappings[i]);
			
			if (componentId != null && !componentId.equals(""))
			{
				getObjectName(methodDesc, COMPONENT_TYPE, componentId); 	// check the Component exists
				doUpdate(methodDesc, "UPDATE ComponentMappings SET Component='" + componentId + "' WHERE Id='" + componentMappingId + "'");
			}
			else
			{
				doUpdate(methodDesc, "DELETE FROM ComponentMappings WHERE Id='" + componentMappingId + "'");
				postMappingId = "";
			}
		}
		
		controller.logString(methodDesc, Logger.INFO, "New ComponentMappingId", postMappingId);
		
		return postMappingId;
	}
	
	private synchronized String getId(String methodDesc, String createSQL, String getSQL, String getField) throws SCException
	{
		methodDesc += ".getId";
		
		String result = null;
		
		SCException exc = null;
		Statement statement = null;
		ResultSet resultSet = null;
		
		Connection connection = connect(methodDesc, false);
		
		try
		{
			statement = connection.createStatement();
			resultSet = statement.executeQuery(getSQL);
			controller.getLogger().verbose(methodDesc, "Performed Database Query:[" + getSQL + "]");

			if (resultSet.next())
				result = resultSet.getString(getField);
			else
			{
				if (createSQL != null && createSQL.length() > 0)
				{
					statement.executeUpdate(createSQL);
					controller.getLogger().verbose(methodDesc, "Performed Database Update:[" + createSQL + "]");
					
					resultSet = statement.executeQuery(getSQL);
					controller.getLogger().verbose(methodDesc, "Performed Database Query:[" + getSQL + "]");
					
					if (resultSet.next())
						result = resultSet.getString(getField);
					else
					{
						exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to select new database record after successfully creating it. CreateSql:[" + createSQL + "], SelectSql:[" + getSQL + "]");
						result = null;
					}
				}
			}
		}
		catch (SQLException e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + e.getClass().getSimpleName() + " getting " + getField, e);
			result = null;
		}
		
		if (resultSet != null)
			try{resultSet.close();}catch (SQLException ignore){}
		if (statement != null)
			try{statement.close();}catch (SQLException ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
		
		controller.logString(methodDesc, Logger.DEBUG, "ObjectId", result);
		
		return result;
	}
	
	private String getUniqueId(String methodDesc, String objectType) throws SCException
	{
		methodDesc += ".getUnique" + objectType + "Id";
		
		String id = prefixes.get(objectType) + System.currentTimeMillis();
		
		String tableName = objectType.equals(WORKFLOW_TYPE) || objectType.equals(SCENARIO_TYPE) ? "Component" : objectType;
		String typeClause = objectType.equals(WORKFLOW_TYPE) || objectType.equals(SCENARIO_TYPE) ? (" AND Type='" + prefixes.get(objectType) + "'") : "";
		
		while (getId(methodDesc, null, "SELECT Id FROM " + tableName + "s WHERE Id='" + id + "'" + typeClause, "Id") != null)
			id = prefixes.get(objectType) + System.currentTimeMillis();
		
		controller.logString(methodDesc, Logger.DEBUG, "Unique" + objectType + "Id", id);
		 
		return id;
	}
	
	private String getUniqueComponentId(String methodDesc, String tla) throws SCException
	{
		methodDesc += ".getUniqueComponentId";
		
		String id = tla + System.currentTimeMillis();
		
		while (getId(methodDesc, null, "SELECT Id FROM Components WHERE Id='" + id + "'", "Id") != null)
			id = tla + System.currentTimeMillis();
		
		controller.logString(methodDesc, Logger.DEBUG, "UniqueComponentId", id);
		 
		return id;
	}

	private String getUniqueSnapshotName(String methodDesc, String testId) throws SCException
	{
		methodDesc += ".getUniqueSnapshotName('" + testId + "')";
		
		String [] usedNames = getStringList(methodDesc, "UsedTestNames", "SELECT Name FROM Snapshots WHERE Test='" + testId + "'");
		
		int i=0;
		int nameIndex = usedNames.length + 1;
		
		String newName = SNAPSHOT_TYPE + "#" + nameIndex;
		
		while (i < usedNames.length)
			if (newName.equals(usedNames[i]))
			{
				i = 0;
				newName = SNAPSHOT_TYPE + "#" + ++nameIndex;
			}
			else
				i++;

		// final, probably unnecessary, double-check
		while (Integer.parseInt(singleCellQuery(methodDesc, "SELECT Count(Id) FROM Snapshots WHERE Name='" + newName + "' AND Test='" + testId + "'", "NewSnapshotNameCandidateCount")) > 0)
			newName = SNAPSHOT_TYPE + "#" + ++nameIndex;
		
		controller.logString(methodDesc, Logger.DEBUG, "UniqueSnapshotName", newName);

		return newName;
	}

	private String getUniqueRunName(String methodDesc, SCConnection conn, String snapshotId) throws SCException, IOException, SQLException
	{
		methodDesc += ".getUniqueRunName('" + snapshotId + "')";
		
		ArrayList<String> allUsedNames = new ArrayList<String>();
		
		String [] usedNames = getStringList(methodDesc, "UsedRunNames", "SELECT Name FROM Runs WHERE Snapshot='" + snapshotId + "'");
		int namesCount = usedNames.length;
		int nameIndex = namesCount + 1;
		String tmp;
		
		for (int i=0; i<namesCount; i++)
		{
			tmp = usedNames[i];
			
			if (!allUsedNames.contains(tmp))
				allUsedNames.add(tmp);
		}
		
		int snapshotConnection = conn.controller.resultsDatabases.connect(methodDesc, conn, projectName, snapshotId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(snapshotConnection);

		StppdbQuery snapshotRunNames = db.stppdbQuery(methodDesc, "SELECT Name FROM Runs WHERE ParentRunId IS NULL");
		namesCount = snapshotRunNames.getRowCount();
		
		if (namesCount >= nameIndex)
			nameIndex = namesCount + 1;
		
		for (int i=0; i<namesCount; i++)
		{
			tmp = snapshotRunNames.getCell(i, 0);
			
			if (!allUsedNames.contains(tmp))
				allUsedNames.add(tmp);
		}
		
		snapshotRunNames.close();

		namesCount = allUsedNames.size();
		int i=0;
		
		String newName = RUN_TYPE + "#" + nameIndex;
		
		while (i < namesCount)
			if (newName.equals(allUsedNames.get(i)))
			{
				i = 0;
				newName = RUN_TYPE + "#" + ++nameIndex;
			}
			else
				i++;
		
		// Final, probably unnecessary, double-check
		boolean unique = false;
		while (!unique)
		{
			// Should be unique in both Project and Snapshot databases.
			if ((unique = Integer.parseInt(singleCellQuery(methodDesc, "SELECT Count(Id) FROM Runs WHERE Name='" + newName + "' AND Snapshot='" + snapshotId + "'", "NewRunNameCandidateCount")) == 0))
				unique = Integer.parseInt(db.stppdbQuery(methodDesc, "SELECT Count(RunId) FROM Runs WHERE Name='" + newName + "' AND ParentRunId IS NULL").getCell(0, 0)) == 0;
			
			if (!unique)
				newName = RUN_TYPE + "#" + ++nameIndex;
		}
		//while (Integer.parseInt(singleCellQuery("SELECT Count(Id) FROM Runs WHERE Name='" + newName + "' AND Snapshot='" + snapshotId + "'")) > 0)
			//newName = RUN_TYPE + "#" + ++nameIndex;
		
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, snapshotConnection);
		
		controller.logString(methodDesc, Logger.DEBUG, "UniqueRunName", newName);

		return newName;
	}

	private String getObjectName(String methodDesc, String objectType, String objectId) throws SCException
	{
		methodDesc += ".get" + objectType + "Name('" + objectId + "')";

		String name = null;
		String sql = null;

		if (objectType.equals(WORKFLOW_TYPE) || objectType.equals(SCENARIO_TYPE))
			sql = "SELECT Name FROM Components WHERE Id='" + objectId + "' AND Type='" + prefixes.get(objectType) + "'";
		else
			sql = "SELECT Name FROM " + objectType + "s WHERE Id='" + objectId + "'";
		
		StppdbQuery query = doQuery(methodDesc, sql);
		
		if (query.getRowCount() == 1)
			name = query.getCell(0, 0);
		
		query.close();

		if (name == null)
			objectNotFound(objectType, objectId);
		
		controller.logString(methodDesc, Logger.INFO, objectType + "Name", name);

		return name;
	}
	
	private void setObjectName(String methodDesc, String objectType, String objectId, String name) throws SCException
	{
		methodDesc += ".set" + objectType + "Name('" + objectId + "', '" + name + "')";
		
		String oldName = getObjectName(methodDesc, objectType, objectId);
		
		if (!name.equals(oldName))
			doUpdate(methodDesc, "UPDATE " + objectType + "s SET Name='" + SCController.escapeSingleQuotes(name) + "' WHERE Id='" + objectId + "'");
		
		controller.getLogger().log(methodDesc, objectType + " name changed to '" + name + "'");
	}
	
	private String getObjectDescription(String methodDesc, String objectType, String objectId) throws SCException
	{
		methodDesc += ".get" + objectType + "Description('" + objectId + "')";
				
		String description = null;
		String sql = null;

		if (objectType.equals(WORKFLOW_TYPE) || objectType.equals(SCENARIO_TYPE))
			sql = "SELECT Description FROM Components WHERE Id='" + objectId + "' AND Type='" + prefixes.get(objectType) + "'";
		else
			sql = "SELECT Description FROM " + objectType + "s WHERE Id='" + objectId + "'";
		
		StppdbQuery query = doQuery(methodDesc, sql);
		
		if (query.getRowCount() == 1)
			description = query.getCell(0, 0);
		else
			objectNotFound(objectType, objectId);
		
		query.close();

		if (description == null)
			description = "";
		
		controller.logString(methodDesc, Logger.INFO, objectType + "Description", description);
		
		return description;
	}
	
	private void setObjectDescription(String methodDesc, String objectType, String objectId, String description) throws SCException
	{
		methodDesc += ".set" + objectType + "Description('" + objectId + "')";
				
		String oldDesc = getObjectDescription(methodDesc, objectType, objectId);
		
		if (!description.equals(oldDesc))
			doUpdate(methodDesc, "UPDATE " + objectType + "s SET Description='" + SCController.escapeSingleQuotes(description) + "' WHERE Id='" + objectId + "'");
		
		controller.getLogger().log(methodDesc, objectType + " description changed to '" + description + "'");
	}

	private int getObjectCount(String methodDesc, String objectType) throws SCException
	{
		methodDesc += ".get" + objectType + "Count";
		
		String sql = null;

		if (objectType.equals(WORKFLOW_TYPE) || objectType.equals(SCENARIO_TYPE))
			sql = "SELECT COUNT(Id) FROM Components WHERE Type='" + prefixes.get(objectType) + "'";
		else
			sql = "SELECT COUNT(Id) FROM " + objectType + "s";

		int count = Integer.valueOf(singleCellQuery(methodDesc, sql, objectType + "Count")).intValue(); 
		
		return count; 
	}
	
	private void deleteObject(String methodDesc, String objectType, String objectId) throws SCException
	{
		doUpdate(methodDesc, "DELETE FROM " + objectType + "s WHERE Id='" + objectId + "'", true);
		
		controller.getLogger().log(methodDesc, objectType + ":['" + objectId + "'] deleted");
	}
	
	private void objectAlreadyExists(String type, String name) throws SCException
	{
		throw new SCException(SCProtocol.USEAGE_ERR, "There is already a " + type + " with the name '" + name + "' in " + PROJECT_TYPE + " '" + getJdbcId() + "'");
	}

	private void objectNotFound(String type, String id) throws SCException
	{
		throw new SCException(SCProtocol.USEAGE_ERR, type + " '" + id + "' not found in " + PROJECT_TYPE + " '" + getJdbcId() + "'");
	}
	
	private String singleCellQuery(String methodDesc, String sql, String name) throws SCException
	{
		return singleCellQuery(methodDesc, sql, name, null, null);
	}
	
	private String singleCellQuery(String methodDesc, String sql, String name, String type, String id) throws SCException
	{
		String result = null;
		boolean notFound = false;
		
		StppdbQuery query = doQuery(methodDesc, sql);
		
		if (!(notFound = query.getRowCount() == 0))
			result = query.getCell(0, 0);
		
		query.close();
		
		if (notFound && type != null && id != null)
			objectNotFound(type, id);
		
		result = result == null ? "" : result;
		
		if (name != null)
			controller.logTruncatedString(methodDesc, Logger.INFO, name, result);
		
		return result;
	}

	private String[] getStringList(String methodDesc, String listName, String sql) throws SCException
	{
		String [] items = new String[0];
		StppdbQuery query = doQuery(methodDesc, sql);
		
		items = new String[query.getRowCount()];
		for (int i=0; i<items.length; i++)
			items[i] = query.getCell(i, 0);
		
		controller.logStringArray(methodDesc, Logger.INFO, listName, items);

		return items;
	}

	private ArrayList<String> getStringArrayList(String methodDesc, String listName, String sql) throws SCException
	{
		ArrayList<String> items = new ArrayList<String>();
		StppdbQuery query = doQuery(methodDesc, sql);
		int rowCount = query.getRowCount();
		for (int i=0; i<rowCount; i++)
			items.add(query.getCell(i, 0));
		query.close();
		
		controller.logStringArrayList(methodDesc, Logger.INFO, listName, items);

		return items;
	}
	
	private synchronized StppdbQuery doQuery(String methodDesc, String sql) throws SCException
	{
		StppdbQuery query = null;
		SCException exc = null;
		
		Connection connection = connect(methodDesc, true);
		
		try
		{
			query = new StppdbQuery(connection, sql);
			
			if (controller.getLogger().getLogLevel() >= Logger.VERBOSE)
				controller.getLogger().verbose(methodDesc, "Performed Database Query:[" + sql + "]");
		}
		catch (SCException e)
		{
			exc = e;
		}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;

		return query;
	}
	
	private synchronized void doUpdate(String methodDesc, String sql) throws SCException
	{
		doUpdate(methodDesc, sql, false);
	}
	
	private synchronized void doUpdate(String methodDesc, String sql, boolean deletion) throws SCException
	{
		Statement statement = null;
		SCException exc = null;

		Connection connection = connect(methodDesc, false);			

		try
		{
			(statement = connection.createStatement()).executeUpdate(sql);
			
			if (deletion)	// Delete operations are noted, so when we close the database we know whether or not to vacuum it.
			{
				String connectionId = connection2Id.get(connection); // getJdbcId();
				if (connectionId != null)
				{
					ProjectDBConnectionManager connectionCount = id2ConnectionCount.get(connectionId);
					if (connectionCount != null && !connectionCount.vacuumOnClose)
						connectionCount.vacuumOnClose = true;
				}
			}
			
			controller.getLogger().verbose(methodDesc, "Performed Database Update:[" + sql + "]");
		}
		catch (SQLException e)
		{
			exc = new SCException(SCProtocol.USEAGE_ERR, "Update (" + sql + ") failed", e);
		}
		
		if (statement != null)
			try{statement.close();}catch(Throwable ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
	}
}
