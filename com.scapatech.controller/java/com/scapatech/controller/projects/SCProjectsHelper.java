package com.scapatech.controller.projects;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.UUID;

import com.scapatech.controller.SCConnection;
import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.SCWorkspace;
import com.scapatech.controller.dataservice.stppdb.FileSTPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbQuery;
import com.scapatech.controller.projects.SCProject.ProjectDBConnectionManager;
import com.scapatech.controller.testcontroller.OneUserOnceRunner;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.Logger;

public abstract class SCProjectsHelper
{
	static final String JDBC 				= "org.sqlite.JDBC";
	static final long 	INVALID_ID 			= -1;
	
	public static final int GET_MODE	= 0;
	public static final int CREATE_MODE = 1;
	public static final int FORCE_MODE	= 2;

	public static final String PROJECT_TYPE				= "Project";
	public static final String COMPONENTS_FOLDER_TYPE	= "ComponentsFolder";
	public static final String RESULTSDBS_FOLDER_TYPE	= "ResultsDatabasesFolder";
	public static final String TESTS_FOLDER_TYPE		= "TestsFolder";
	public static final String COMPONENT_TYPE			= "Component";
	public static final String WORKFLOW_TYPE 			= "WorkflowComponent";
	public static final String SCENARIO_TYPE 			= "ScenarioComponent";
	public static final String TEST_TYPE	 			= "Test";
	public static final String COMPONENT_MAPPING_TYPE 	= "ComponentMapping";
	public static final String SNAPSHOT_TYPE 			= "Snapshot";
	public static final String RUN_TYPE	 				= "Run";
	public static final String RESULTSDB_TYPE			= "ResultsDatabase";
	
	public static final String FOLDER_TLA 				= "FLD";
	public static final String WORKFLOW_TLA 			= "WFL";
	public static final String SCENARIO_TLA 			= "SCN";
	public static final String TEST_TLA 				= "TST";
	public static final String COMPONENT_TLA		 	= "COM";
	public static final String COMPONENT_MAPPING_TLA 	= "MPG";
	public static final String RESULTSDB_TLA			= "RDB";
	public static final String SNAPSHOT_TLA				= "SNP";
	public static final String RUN_TLA					= "RUN";
	
	public static final String COMPONENTS_TABLE					= "Components";
	public static final String COMPONENT_MAPPINGS_TABLE			= "ComponentMappings";
	public static final String COMPONENT_FOLDERS_TABLE			= "ComponentFolders";
	public static final String TESTS_TABLE						= "Tests";
	public static final String TEST_MAPPINGS_TABLE				= "TestMappings";
	public static final String TEST_FOLDERS_TABLE				= "TestFolders";
	public static final String RESULTS_DATABASES_TABLE			= "ResultsDatabases";
	public static final String RESULTS_DATABASE_FOLDERS_TABLE	= "ResultsDatabaseFolders";
	
	public static final String FOLDER_ID 	= "FolderId";
	public static final String COMPONENT_ID	= "ComponentId";
	public static final String TEST_ID		= "TestId";
	public static final String MAPPING_ID 	= "MappingId";
	public static final String RESULTSDB_ID = "ResultsDatabaseId";

	static Hashtable<String, String> tableNames = new Hashtable<String, String>();
	static Hashtable<String, String> idFieldNames = new Hashtable<String, String>();
	static Hashtable<String, String> prefixes = new Hashtable<String, String>();
	static Hashtable<String, String> taskTypeNames = new Hashtable<String, String>();
	static
	{
		tableNames.put(TESTS_FOLDER_TYPE, TEST_FOLDERS_TABLE);
		tableNames.put(COMPONENTS_FOLDER_TYPE, COMPONENT_FOLDERS_TABLE);
		tableNames.put(RESULTSDBS_FOLDER_TYPE, RESULTS_DATABASE_FOLDERS_TABLE);
		tableNames.put(COMPONENT_TYPE, COMPONENTS_TABLE);
		tableNames.put(WORKFLOW_TYPE, COMPONENTS_TABLE);
		tableNames.put(SCENARIO_TYPE, COMPONENTS_TABLE);
		tableNames.put(TEST_TYPE, TESTS_TABLE);
		tableNames.put(COMPONENT_MAPPING_TYPE, COMPONENT_MAPPINGS_TABLE);
		tableNames.put(RESULTSDB_TYPE, RESULTS_DATABASES_TABLE);

		idFieldNames.put(COMPONENTS_FOLDER_TYPE, FOLDER_ID);
		idFieldNames.put(RESULTSDBS_FOLDER_TYPE, FOLDER_ID);
		idFieldNames.put(TESTS_FOLDER_TYPE, FOLDER_ID);
		idFieldNames.put(COMPONENT_TYPE, COMPONENT_ID);
		idFieldNames.put(WORKFLOW_TYPE, COMPONENT_ID);
		idFieldNames.put(SCENARIO_TYPE, COMPONENT_ID);
		idFieldNames.put(TEST_TYPE, TEST_ID);
		idFieldNames.put(COMPONENT_MAPPING_TYPE, MAPPING_ID);
		idFieldNames.put(RESULTSDB_TYPE, RESULTSDB_ID);

		prefixes.put(COMPONENTS_FOLDER_TYPE, FOLDER_TLA);
		prefixes.put(RESULTSDBS_FOLDER_TYPE, FOLDER_TLA);
		prefixes.put(TESTS_FOLDER_TYPE, FOLDER_TLA);
		prefixes.put(COMPONENT_TYPE, COMPONENT_TLA);
		prefixes.put(WORKFLOW_TYPE, WORKFLOW_TLA);
		prefixes.put(SCENARIO_TYPE, SCENARIO_TLA);
		prefixes.put(TEST_TYPE, TEST_TLA);
		prefixes.put(COMPONENT_MAPPING_TYPE, COMPONENT_MAPPING_TLA);
		prefixes.put(RESULTSDB_TYPE, RESULTSDB_TLA);
		prefixes.put(SNAPSHOT_TYPE, SNAPSHOT_TLA);
		prefixes.put(RUN_TYPE, RUN_TLA);
		
		taskTypeNames.put(WORKFLOW_TLA, WORKFLOW_TYPE);
		taskTypeNames.put(SCENARIO_TLA, SCENARIO_TYPE);
	}
	
	static Hashtable<String, ProjectDBConnectionManager> id2ConnectionCount = new Hashtable<String, ProjectDBConnectionManager>();
	static Hashtable<Connection, String> connection2Id = new Hashtable<Connection, String>();
	
	static ThreadGroup threadGroup = new ThreadGroup(SCProject.class.getSimpleName());
	
	public static boolean processRequest(String methodDesc, SCConnection conn, short request) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(request < SCProtocol.SC_WS__CREATE_PROJECT || request > SCProtocol.PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT)))
		{
			methodDesc += "::" + SCProject.class.getSimpleName();
			
			String projectName = null;

			switch (request)
			{
				case SCProtocol.SC_WS__CREATE_PROJECT:
					createProject(methodDesc, conn.controller, SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.SC_WS__DELETE_PROJECT:
					deleteProject(methodDesc, conn, SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
			
				case SCProtocol.SC_WS__PROJECT_RENAME:
					projectRename(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SC_WS__IMPORT_LEGACY_PROJECT:
					SCController.returnString(conn.out, importLegacyProject(methodDesc, conn, SCController.receiveString(conn.in), conn.in.readInt()!=0, conn.in.readInt()!=0));
					break;

				case SCProtocol.PRJ__VACUUM:
					projectFromName(conn.controller, SCController.receiveString(conn.in)).vacuum(methodDesc);
					SCController.writeSuccess(conn.out);
					break;
					
				// Components Folders

				case SCProtocol.PRJ__CREATE_COMPONENTS_FOLDER:
					SCController.returnString(conn.out, createFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE));
					break;
					
				case SCProtocol.PRJ__COMPONENTS_FOLDER_DELETE:
					
					deleteFolder(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), false, false, COMPONENTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.PRJ__GET_COMPONENTS_FOLDERS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolders(methodDesc + "('" + projectName + "')", COMPONENTS_FOLDER_TYPE, SCController.receiveString(conn.in))));
					break;
				
				case SCProtocol.PRJ__GET_COMPONENTS_FOLDERS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFoldersCount(methodDesc + "('" + projectName + "')", COMPONENTS_FOLDER_TYPE, SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_COMPONENTS_FOLDER_NAME:
					SCController.returnString(conn.out, getFolderName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_COMPONENTS_FOLDER_NAME:
					setFolderName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION:
					SCController.returnString(conn.out, getFolderDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION:
					setFolderDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_COMPONENTS_FOLDER_FOLDER:
					SCController.returnString(conn.out, getFolderFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_COMPONENTS_FOLDER_FOLDER:
					setFolderFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
					
				// Results Folders
					
				case SCProtocol.PRJ__CREATE_RESULTS_FOLDER:
					SCController.returnString(conn.out, createFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE));
					break;
					
				case SCProtocol.PRJ__RESULTS_FOLDER_DELETE:
					deleteFolder(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), true, true, RESULTSDBS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.PRJ__GET_RESULTS_FOLDERS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolders(methodDesc + "('" + projectName + "')", RESULTSDBS_FOLDER_TYPE, SCController.receiveString(conn.in))));
					break;
				
				case SCProtocol.PRJ__GET_RESULTS_FOLDERS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFoldersCount(methodDesc + "('" + projectName + "')", RESULTSDBS_FOLDER_TYPE, SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_RESULTS_FOLDER_NAME:
					SCController.returnString(conn.out, getFolderName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_RESULTS_FOLDER_NAME:
					setFolderName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_RESULTS_FOLDER_DESCRIPTION:
					SCController.returnString(conn.out, getFolderDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_RESULTS_FOLDER_DESCRIPTION:
					setFolderDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_RESULTS_FOLDER_FOLDER:
					SCController.returnString(conn.out, getFolderFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_RESULTS_FOLDER_FOLDER:
					setFolderFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDBS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_RESULTSDB_FOLDER:
					SCController.returnString(conn.out, getObjectFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;
		
				case SCProtocol.PRJ__SET_RESULTSDB_FOLDER:
					setObjectFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				// Tests Folders
					
				case SCProtocol.PRJ__CREATE_TESTS_FOLDER:
					SCController.returnString(conn.out, createFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE));
					break;
					
				case SCProtocol.PRJ__TESTS_FOLDER_DELETE:
					deleteFolder(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), true, true, TESTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.PRJ__GET_TESTS_FOLDERS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolders(methodDesc + "('" + projectName + "')", TESTS_FOLDER_TYPE, SCController.receiveString(conn.in))));
					break;
				
				case SCProtocol.PRJ__GET_TESTS_FOLDERS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFoldersCount(methodDesc + "('" + projectName + "')", TESTS_FOLDER_TYPE, SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_TESTS_FOLDER_NAME:
					SCController.returnString(conn.out, getFolderName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_TESTS_FOLDER_NAME:
					setFolderName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_TESTS_FOLDER_DESCRIPTION:
					SCController.returnString(conn.out, getFolderDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_TESTS_FOLDER_DESCRIPTION:
					setFolderDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_TESTS_FOLDER_FOLDER:
					SCController.returnString(conn.out, getFolderFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_TESTS_FOLDER_FOLDER:
					setFolderFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TESTS_FOLDER_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_FOLDER:
					SCController.returnString(conn.out, getObjectFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE));
					break;
		
				case SCProtocol.PRJ__SET_TEST_FOLDER:
					setObjectFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ_FLD__GET_TESTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolderObjects(methodDesc + "('" + projectName + "')", TEST_TYPE, SCController.receiveString(conn.in))));
					break;
					
				case SCProtocol.PRJ_FLD__GET_TESTS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolderObjectsCount(methodDesc + "('" + projectName + "')", TEST_TYPE, SCController.receiveString(conn.in)));
					break;

				
				case SCProtocol.PRJ__CREATE_WORKFLOW:
					SCController.returnString(conn.out, createWorkflow(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__CREATE_SCENARIO:
					SCController.returnString(conn.out, createScenario(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ_FLD__CREATE_COMPONENT:
					SCController.returnString(conn.out, createComponent(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), false));
					break;
		
				case SCProtocol.PRJ_FLD__GET_COMPONENTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolderObjects(methodDesc + "('" + projectName + "')", COMPONENT_TYPE, SCController.receiveString(conn.in))));
					break;
					
				case SCProtocol.PRJ_FLD__GET_COMPONENTS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolderObjectsCount(methodDesc + "('" + projectName + "')", COMPONENT_TYPE, SCController.receiveString(conn.in)));
					break;
						
				case SCProtocol.PRJ__CREATE_TEST:
					SCController.returnString(conn.out, createTest(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__DELETE_TEST:
					deleteTest(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.PRJ__RUN_TEST:
					SCController.returnString(conn.out, runTest(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_TEST_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE)));
					break;
				
				case SCProtocol.PRJ__GET_TEST_RUNS_COUNT:
					SCController.returnInt(conn.out, getRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE));
					break;

				case SCProtocol.PRJ__DELETE_TEST_RUN:
					deleteRun(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_RUN_NAME:
					SCController.returnString(conn.out, getRunName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_TEST_RUN_NAME:
					setRunName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_RUN_DESCRIPTION:
					SCController.returnString(conn.out, getRunDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_TEST_RUN_DESCRIPTION:
					setRunDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_TEST_CHILD_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getChildRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE)));
					break;
				
				case SCProtocol.PRJ__GET_TEST_CHILD_RUNS_COUNT:
					SCController.returnInt(conn.out, getChildRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), TEST_TYPE));
					break;

				case SCProtocol.PRJ__TAKE_TEST_SNAPSHOT:
					SCController.returnString(conn.out, takeTestSnapshot(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__DELETE_COMPONENT:
					deleteComponent(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.PRJ__GET_WORKFLOWS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getWorkflows(methodDesc + "('" + projectName + "')")));
					break;
				
				case SCProtocol.PRJ__GET_WORKFLOWS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getWorkflowsCount(methodDesc + "('" + projectName + "')"));
					break;

				case SCProtocol.PRJ__GET_SCENARIOS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getScenarios(methodDesc + "('" + projectName + "')")));
					break;
					
				case SCProtocol.PRJ__GET_SCENARIOS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getScenariosCount(methodDesc + "('" + projectName + "')"));
					break;
		
				case SCProtocol.PRJ__GET_TESTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getTests(methodDesc + "('" + projectName + "')")));
					break;
					
				case SCProtocol.PRJ__GET_TESTS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getTestsCount(methodDesc + "('" + projectName + "')"));
					break;
		
				case SCProtocol.PRJ__GET_TEST_NAME:
					SCController.returnString(conn.out, getTestName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_TEST_NAME:
					setTestName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_TEST_DESCRIPTION:
					SCController.returnString(conn.out, getTestDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_TEST_DESCRIPTION:
					setTestDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_ENGINE_HOST:
					SCController.returnString(conn.out, getTestEngineHost(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_TEST_ENGINE_HOST:
					setTestEngineHost(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_TEST_ENGINE_PORT:
					SCController.returnInt(conn.out, getTestEnginePort(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__SET_TEST_ENGINE_PORT:
					setTestEnginePort(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_TEST_LOG_LEVEL:
					SCController.returnInt(conn.out, getTestLogLevel(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__SET_TEST_LOG_LEVEL:
					setTestLogLevel(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_WAIT_TIME:
					SCController.returnInt(conn.out, getTestWaitTime(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__SET_TEST_WAIT_TIME:
					setTestWaitTime(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_COMPONENT_WAIT_TIME:
					SCController.returnInt(conn.out, getTestComponentWaitTime(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_TEST_RESULTS_MODE:
					SCController.returnString(conn.out, getTestResultsMode(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_TEST_RESULTS_MODE:
					setTestResultsMode(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_TEST_RESULTSDB:
					SCController.returnString(conn.out, getTestResultsDb(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_TEST_RESULTSDB:
					setTestResultsDb(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ_FLD__CREATE_RESULTSDB:
					SCController.returnString(conn.out, createResultsDb(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ_FLD__GET_RESULTSDBS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolderObjects(methodDesc + "('" + projectName + "')", RESULTSDB_TYPE, SCController.receiveString(conn.in))));
					break;
					
				case SCProtocol.PRJ_FLD__GET_RESULTSDBS_COUNT:
					SCController.returnInt(conn.out, projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getFolderObjectsCount(methodDesc + "('" + projectName + "')", RESULTSDB_TYPE, SCController.receiveString(conn.in)));
					break;
			
				case SCProtocol.RESULTSDB__GET_NAME:
					SCController.returnString(conn.out, getResultsDbName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.RESULTSDB__SET_NAME:
					setResultsDbName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.RESULTSDB__GET_DESCRIPTION:
					SCController.returnString(conn.out, getResultsDbDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.RESULTSDB__SET_DESCRIPTION:
					setResultsDbDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.RESULTSDB__GET_SNAPSHOTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getResultsDbSnapshots(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;
					
				case SCProtocol.RESULTSDB__GET_SNAPSHOTS_COUNT:
					SCController.returnInt(conn.out, getResultsDbSnapshotsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.RESULTSDB__GET_SNAPSHOT_MAPPING:
					SCController.returnString(conn.out, getResultsDbSnapshotMapping(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RESULTSDB__GET_MAPPED_BEHAVIOUR:
					SCController.returnString(conn.out, getResultsDbMappedBehaviour(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_BEHAVIOUR:
					SCController.returnString(conn.out, getResultsDbBehaviour(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_NAME:
					SCController.returnString(conn.out, getResultsDbBehaviourName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_DESCRIPTION:
					SCController.returnString(conn.out, getResultsDbBehaviourDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_SIZE:
					SCController.returnInt(conn.out, getResultsDbBehaviourSize(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_HINT:
					SCController.returnInt(conn.out, getResultsDbBehaviourHint(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_DEPRECATED:
					SCController.returnInt(conn.out, getResultsDbBehaviourDeprecated(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_WAIT_TIME:
					SCController.returnInt(conn.out, getResultsDbBehaviourWaitTime(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_BEHAVIOUR_PLACEHOLDERS:
					SCController.returnString(conn.out, getResultsDbBehaviourPlaceholders(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RESULTSDB__GET_MAPPING_PLACEHOLDERS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getResultsDbMappingPlaceholders(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;
					
				case SCProtocol.RESULTSDB__GET_PLACEHOLDER_MAPPING:
					SCController.returnString(conn.out, getResultsDbPlaceholderMapping(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RESULTSDB__RUN:
					SCController.returnString(conn.out, runResultsDatabase(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RESULTSDB__GET_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE)));
					break;
				
				case SCProtocol.RESULTSDB__GET_RUNS_COUNT:
					SCController.returnInt(conn.out, getRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;

				case SCProtocol.RESULTSDB__DELETE_RUN:
					deleteRun(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.RESULTSDB__GET_RUN_NAME:
					SCController.returnString(conn.out, getRunName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;
				
				case SCProtocol.RESULTSDB__SET_RUN_NAME:
					setRunName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.RESULTSDB__GET_RUN_DESCRIPTION:
					SCController.returnString(conn.out, getRunDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;
				
				case SCProtocol.RESULTSDB__SET_RUN_DESCRIPTION:
					setRunDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.RESULTSDB__GET_CHILD_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getChildRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE)));
					break;
				
				case SCProtocol.RESULTSDB__GET_CHILD_RUNS_COUNT:
					SCController.returnInt(conn.out, getChildRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;
					
				case SCProtocol.RESULTSDB__DELETE:
					deleteResultsDb(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.RESULTSDB__VACUUM:
					vacuumResultsDb(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.RESULTSDB__GET_RUN_PARENT_RUN:
					SCController.returnString(conn.out, getRunParent(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;
					
				case SCProtocol.RESULTSDB__GET_RUN_SNAPSHOT:
					SCController.returnString(conn.out, getRunSnapshot(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), RESULTSDB_TYPE));
					break;

				case SCProtocol.RDB_SNP__GET_NAME:
					SCController.returnString(conn.out, getResultsDbSnapshotName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.RDB_SNP__SET_NAME:
					setResultsDbSnapshotName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.RDB_SNP__GET_DESCRIPTION:
					SCController.returnString(conn.out, getResultsDbSnapshotDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.RDB_SNP__SET_DESCRIPTION:
					setResultsDbSnapshotDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.RDB_SNP__GET_ENGINE_HOST:
					SCController.returnString(conn.out, getResultsDbSnapshotEngineHost(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.RDB_SNP__SET_ENGINE_HOST:
					setResultsDbSnapshotEngineHost(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.RDB_SNP__GET_ENGINE_PORT:
					SCController.returnInt(conn.out, getResultsDbSnapshotEnginePort(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RDB_SNP__SET_ENGINE_PORT:
					setResultsDbSnapshotEnginePort(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.RDB_SNP__GET_LOG_LEVEL:
					SCController.returnInt(conn.out, getResultsDbSnapshotLogLevel(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RDB_SNP__SET_LOG_LEVEL:
					setResultsDbSnapshotLogLevel(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.RDB_SNP__GET_WAIT_TIME:
					SCController.returnInt(conn.out, getResultsDbSnapshotWaitTime(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.RDB_SNP__SET_WAIT_TIME:
					setResultsDbSnapshotWaitTime(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.RDB_SNP__RUN:
					SCController.returnString(conn.out, runResultsDbSnapshot(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RDB_SNP__GET_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getResultsDbSnapshotRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;
				
				case SCProtocol.RDB_SNP__GET_RUNS_COUNT:
					SCController.returnInt(conn.out, getResultsDbSnapshotRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.RDB_SNP__DELETE:
					deleteResultsDbSnapshot(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt() != 0);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_TEST_SNAPSHOTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getTestSnapshots(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;
		
				case SCProtocol.PRJ__GET_TEST_SNAPSHOTS_COUNT:
					SCController.returnInt(conn.out, getTestSnapshotsCount(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_SNAPSHOT_NAME:
					SCController.returnString(conn.out, getSnapshotName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_SNAPSHOT_NAME:
					setSnapshotName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_SNAPSHOT_DESCRIPTION:
					SCController.returnString(conn.out, getSnapshotDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_SNAPSHOT_DESCRIPTION:
					setSnapshotDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_SNAPSHOT_ENGINE_HOST:
					SCController.returnString(conn.out, getSnapshotEngineHost(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__GET_SNAPSHOT_ENGINE_PORT:
					SCController.returnInt(conn.out, getSnapshotEnginePort(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_SNAPSHOT_LOG_LEVEL:
					SCController.returnInt(conn.out, getSnapshotLogLevel(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_SNAPSHOT_WAIT_TIME:
					SCController.returnInt(conn.out, getSnapshotWaitTime(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME:
					SCController.returnInt(conn.out, getSnapshotComponentWaitTime(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__DELETE_SNAPSHOT:
					deleteSnapshot(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_COMPONENTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getComponents(methodDesc + "('" + projectName + "')")));
					break;
						
				case SCProtocol.PRJ__GET_COMPONENT_TYPE:
					SCController.returnString(conn.out, getComponentType(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__GET_COMPONENT_NAME:
					SCController.returnString(conn.out, getComponentName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_COMPONENT_NAME:
					setComponentName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_COMPONENT_DESCRIPTION:
					SCController.returnString(conn.out, getComponentDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__SET_COMPONENT_DESCRIPTION:
					setComponentDescription(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_COMPONENT_BEHAVIOUR:
					SCController.returnString(conn.out, getComponentBehaviour(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__SET_COMPONENT_BEHAVIOUR:
					setComponentBehaviour(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
		
				case SCProtocol.PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST:
					SCController.returnString(conn.out, getComponentBehaviourDigest(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_COMPONENT_TYPES:				// Deprecated
					projectName = SCController.receiveString(conn.in); 	// Receive projectName
					SCController.returnString(conn.out, new String()); 	// Return empty string
					//SCController.returnString(conn.out, ScapaJapi.stringArray2String(projectFromName(conn.controller, projectName = SCController.receiveString(conn.in)).getComponentTypes(methodDesc + "('" + projectName + "')")));
					break;
					
				case SCProtocol.PRJ__GET_COMPONENT_HINT:
					SCController.returnInt(conn.out, getComponentHint(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__SET_COMPONENT_HINT:
					setComponentHint(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_COMPONENT_FOLDER:
					SCController.returnString(conn.out, getObjectFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENT_TYPE));
					break;
		
				case SCProtocol.PRJ__SET_COMPONENT_FOLDER:
					setObjectFolder(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), COMPONENT_TYPE);
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__CREATE_CUSTOM_TEMPLATE:
					createCustomTemplate(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.PRJ__GET_COMPONENT_DEPRECATED:
					SCController.returnInt(conn.out, getComponentDeprecated(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_COMPONENT_BEHAVIOUR_SIZE:
					SCController.returnInt(conn.out, getComponentBehaviourSize(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__SET_COMPONENT_TYPE:
					setComponentType(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getWorkflowPlaceholderNames(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;
				
				case SCProtocol.PRJ__GET_TEST_COMPONENT_MAPPING:
					SCController.returnString(conn.out, getTestComponentMapping(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__MAP_TEST_COMPONENT:
					SCController.returnString(conn.out, mapTestComponent(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING:
					SCController.returnString(conn.out, getPlaceholderComponentMapping(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__MAP_PLACEHOLDER_COMPONENT:
					SCController.returnString(conn.out, mapPlaceholderComponent(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__GET_COMPONENT_FOR_MAPPING:
					SCController.returnString(conn.out, getComponentForMapping(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__GET_COMPONENT_MAPPING_COUNT:
					SCController.returnInt(conn.out, getComponentMappingCount(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_COMPONENT_MAPPING_TESTS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getComponentMappingTests(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;
					
				case SCProtocol.PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getBehaviourMappingWorkflowPlaceholderNames(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in))));
					break;

				case SCProtocol.PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING:
					SCController.returnString(conn.out, getSnapshotBehaviourMapping(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING:
					SCController.returnString(conn.out, getPlaceholderBehaviourMapping(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_BEHAVIOUR_MAPPING_TYPE:
					SCController.returnString(conn.out, getBehaviourMappingType(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
		
				case SCProtocol.PRJ__GET_BEHAVIOUR_MAPPING_NAME:
					SCController.returnString(conn.out, getBehaviourMappingName(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_BEHAVIOUR_FOR_MAPPING:
					SCController.returnString(conn.out, getBehaviourForMapping(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__GET_BEHAVIOUR_BEHAVIOUR:
					SCController.returnString(conn.out, getBehaviourBehaviour(methodDesc, conn.controller, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.PRJ__RUN_SNAPSHOT:
					SCController.returnString(conn.out, runTestSnapshot(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.PRJ__GET_SNAPSHOT_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE)));
					break;
				
				case SCProtocol.PRJ__GET_SNAPSHOT_RUNS_COUNT:
					SCController.returnInt(conn.out, getRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE));
					break;

				case SCProtocol.PRJ__DELETE_SNAPSHOT_RUN:
					deleteRun(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_SNAPSHOT_RUN_NAME:
					SCController.returnString(conn.out, getRunName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_SNAPSHOT_RUN_NAME:
					setRunName(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE);
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.PRJ__GET_SNAPSHOT_RUN_DESCRIPTION:
					SCController.returnString(conn.out, getRunDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE));
					break;
				
				case SCProtocol.PRJ__SET_SNAPSHOT_RUN_DESCRIPTION:
					setRunDescription(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE);
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.PRJ__GET_SNAPSHOT_CHILD_RUNS:
					SCController.returnString(conn.out, ScapaJapi.stringArray2String(getChildRuns(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE)));
					break;
				
				case SCProtocol.PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT:
					SCController.returnInt(conn.out, getChildRunsCount(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SNAPSHOT_TYPE));
					break;
					
				default:
					handled = false;
			}
		}
		
		return handled;
	}
	
    public static SCProject projectFromName(SCController controller, String name) throws SCException
    {
    	return new SCProject(controller, name);
    }
    
    public static void createProject(String methodDesc, SCController controller, String name) throws SCException
    {
    	methodDesc += ".createProject('" + name + "')";
		
    	if (!(new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + name).exists()))
    		projectFromName(controller, name).createTables(methodDesc);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, "Project '" + name + "' already exists");

    	controller.getLogger().log(methodDesc, "New Project '" + name + "' created");
    }
    
    public static String importLegacyProject(String methodDesc, SCConnection conn, String name, boolean testsTasksOnly, boolean faultTolerant) throws SCException
    {
    	methodDesc += ".importLegacyProject('" + name + "')";
		
    	SCLegacyProject legacyProject = new SCLegacyProject(conn.controller, name);
    	
    	String newProjectName = name;
    	
    	File f = new File(conn.controller.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + newProjectName);
    	int index = 1;
    	while (f.exists())
    	{
    		newProjectName = name + "_" + index++;
    		f = new File(conn.controller.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + newProjectName);
    	}
    	
    	SCProject newProject = projectFromName(conn.controller, newProjectName);
    	newProject.createTables(methodDesc);

    	legacyProject.dumpToProject(methodDesc, conn, newProject, testsTasksOnly, faultTolerant);
    	
    	conn.controller.getLogger().log(methodDesc, "New Project '" + newProjectName + "' created/imported from legacy project '" + name + "'");
    	
    	return newProjectName;
    }
    
    public static void deleteProject(String methodDesc, SCConnection conn, String name) throws SCException
    {
    	methodDesc += ".deleteProject('" + name + "')";
    	
    	String projectFolder = SCController.PROJECTS_DIRECTORY + "\\" + name;
    	
    	File f = new File(conn.controller.getWorkspace() + "\\" + projectFolder);
    	
    	if (f.exists())
    	{
    		SCProject project = projectFromName(conn.controller, name);
    		
    		File[] files = f.listFiles();
    		//File rdb;
    		String fileName;
    		
    		for (int i=0; i<files.length; i++)
    		{
    			//rdb = files[i];
    			fileName = files[i].getName();
    		
    			if (fileName.endsWith("." + SCController.RESULTSDB_FILE_EXTENSION) || fileName.endsWith("." + SCController.SNAPSHOT_FILE_EXTENSION) || fileName.endsWith("." + SCController.TEST_STPPDB_FILE_EXTENSION))
    			{
    				project.deleteResultsDb(methodDesc,  conn, fileName);
    				
    				/*
   					conn.controller.resultsDatabases.disconnectAllIdleConnections(methodDesc, rdb, conn);
    				
    				if (new File(rdb.getPath() + "-shm").exists() || new File(rdb.getPath() + "-wal").exists())	// Check if the Sqlite write-ahead-log files exist 
    				{
    					if (!conn.controller.resultsDatabases.isConnected(methodDesc, rdb))	// Check there are no existing connections
    					{
	    					//if (conn.controller.snapshots.isExpired(methodDesc, rdb))	// Check the connection is expired (un-used for it's max-dormancy period)
	    					{
	    						try
								{
									FileSTPPDB stppdb = new FileSTPPDB(methodDesc, rdb, conn.controller.getLogger(), false, false); 	// Open the snapshot database (writeable)
									stppdb.finalise(methodDesc);																		// Then close it again
								}
								catch (SCException e)
								{
									throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to finalise Results-Database: " + rdb.getName(), e);
								}
	    					}
    					}
    					else
    						throw new SCException(SCProtocol.INTERNAL_ERR, "There are existing connections to Results-Database: " + rdb.getName());
    				}
    				
    				if (!rdb.delete())
    					throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to delete Results-Database-File: '" + rdb.getPath() + "'");
    				*/
    			}
    		}		
    				
    		
    		SCProject.disconnectAll(methodDesc, project.getProjectOSFilePath(), false);
	    	
			if (SCWorkspace.deleteFolder(methodDesc, conn.controller, projectFolder))
				conn.controller.getLogger().log(methodDesc, "Project '" + name + "' deleted");
			else
				throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Project Delete Failed - Unable to delete Project folder in local file-system - Possibly another application has a lock on the Project folder or its contents");
    	}
    	else
    		conn.controller.getLogger().log(methodDesc, "Project '" + name + "' not found!");
    }
    
    private static String createFolder(String methodDesc, SCController controller, String projectName, String parentFolderId, String folderName, String type) throws SCException
    {
       	return projectFromName(controller, projectName).createFolder(methodDesc + "('" + projectName + "')", type, parentFolderId, folderName);
    }
    
    private static void deleteFolder(String methodDesc, SCConnection conn, String projectName, String folderId, boolean recurse, boolean applyToObjects, String type) throws SCException
    {
    	projectFromName(conn.controller, projectName).deleteFolder(methodDesc + "('" + projectName + "')", conn, type, folderId, recurse, applyToObjects);
    }
    
    private static String getFolderName(String methodDesc, SCController controller, String projectName, String folderId, String type) throws SCException
    {
    	return projectFromName(controller, projectName).getFolderName(methodDesc + "('" + projectName + "')", type, folderId);
    }

    private static void setFolderName(String methodDesc, SCController controller, String projectName, String folderId, String folderName, String type) throws SCException
    {
    	projectFromName(controller, projectName).setFolderName(methodDesc + "('" + projectName + "')", type, folderId, folderName);
    }

    private static String getFolderDescription(String methodDesc, SCController controller, String projectName, String folderId, String type) throws SCException
    {
    	return projectFromName(controller, projectName).getFolderDescription(methodDesc + "('" + projectName + "')", type, folderId);
    }

    private static void setFolderDescription(String methodDesc, SCController controller, String projectName, String folderId, String folderDescription, String type) throws SCException
    {
    	projectFromName(controller, projectName).setFolderDescription(methodDesc + "('" + projectName + "')", type, folderId, folderDescription);
    }

    private static String getFolderFolder(String methodDesc, SCController controller, String projectName, String folderId, String type) throws SCException
    {
    	return projectFromName(controller, projectName).getFolderParent(methodDesc + "('" + projectName + "')", type, folderId);
    }

    private static void setFolderFolder(String methodDesc, SCController controller, String projectName, String folderId, String parentFolderId, String type) throws SCException
    {
    	projectFromName(controller, projectName).setFolderParent(methodDesc + "('" + projectName + "')", type, folderId, parentFolderId);
    }
    
    private static String getObjectFolder(String methodDesc, SCController controller, String projectName, String componentId, String type) throws SCException
    {
    	return projectFromName(controller, projectName).getObjectFolder(methodDesc + "('" + projectName + "')", type, componentId);
    }

    private static void setObjectFolder(String methodDesc, SCController controller, String projectName, String componentId, String folderId, String type) throws SCException
    {
    	projectFromName(controller, projectName).setObjectFolder(methodDesc + "('" + projectName + "')", type, componentId, folderId);
    }

    /**
     * @deprecated
     */
    private static String createWorkflow(String methodDesc, SCController controller, String projectName, String workflowName) throws SCException
    {
    	try
    	{
    		String behaviour = new DocumentHelper().convertDocumentToString(TEMTestComponent.emptyTask("com.scapatech.scapapapi", workflowName).getDomElement().getOwnerDocument());
    		return createComponent(methodDesc, controller, projectName, null, workflowName, behaviour, 0, false);
    	}
    	catch (Exception e)
    	{
    		throw e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to create empty Workflow Component", e);
    	}
    }
    
    /**
     * @deprecated
     */
    private static String createScenario(String methodDesc, SCController controller, String projectName, String scenarioName, String behaviour) throws SCException
    {
    	return createComponent(methodDesc, controller, projectName, null, scenarioName, behaviour, 0, false);
    }

    private static String createComponent(String methodDesc, SCController controller, String projectName, String folderId, String componentName, String behaviour, int editorHint, boolean force) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentId(methodDesc + "('" + projectName + "')", folderId, componentName, null, behaviour, false, editorHint, CREATE_MODE);
    }

    private static String createTest(String methodDesc, SCController controller, String projectName, String testName) throws SCException
    {
    	return projectFromName(controller, projectName).createTest(methodDesc + "('" + projectName + "')", testName);
    }

    private static void deleteTest(String methodDesc, SCConnection conn, String projectName, String testId) throws SCException
    {
    	projectFromName(conn.controller, projectName).deleteTest(methodDesc + "('" + projectName + "')", conn, testId);
    }
    
    private static String runTest(String methodDesc, SCConnection conn, String projectName, String testId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).runTest(methodDesc + "('" + projectName + "')", conn, testId);
    }

    /**
     * @deprecated
     */
    private static String takeTestSnapshot(String methodDesc, SCConnection conn, String projectName, String testId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    private static void deleteComponent(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	projectFromName(controller, projectName).deleteComponent(methodDesc + "('" + projectName + "')", componentId);
    }

    private static String getTestName(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestName(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestName(String methodDesc, SCController controller, String projectName, String testId, String testName) throws SCException
    {
    	projectFromName(controller, projectName).setTestName(methodDesc + "('" + projectName + "')", testId, testName);
    }

    private static String getTestDescription(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestDescription(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestDescription(String methodDesc, SCController controller, String projectName, String testId, String testDescription) throws SCException
    {
    	projectFromName(controller, projectName).setTestDescription(methodDesc + "('" + projectName + "')", testId, testDescription);
    }

    /**
     * @deprecated
     */
    private static String[] getTestSnapshots(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static String getTestEngineHost(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestEngineHost(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestEngineHost(String methodDesc, SCController controller, String projectName, String testId, String engineHost) throws SCException
    {
    	projectFromName(controller, projectName).setTestEngineHost(methodDesc + "('" + projectName + "')", testId, engineHost);
    }

    private static int getTestEnginePort(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestEnginePort(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestEnginePort(String methodDesc, SCController controller, String projectName, String testId, int enginePort) throws SCException
    {
    	projectFromName(controller, projectName).setTestEnginePort(methodDesc + "('" + projectName + "')", testId, enginePort);
    }

    private static int getTestLogLevel(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestLogLevel(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestLogLevel(String methodDesc, SCController controller, String projectName, String testId, int logLevel) throws SCException
    {
    	projectFromName(controller, projectName).setTestLogLevel(methodDesc + "('" + projectName + "')", testId, logLevel);
    }

    private static int getTestWaitTime(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestWaitTime(methodDesc + "('" + projectName + "')", testId);
    }

    private static int getTestComponentWaitTime(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestComponentWaitTime(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestWaitTime(String methodDesc, SCController controller, String projectName, String testId, int waitTime) throws SCException
    {
    	projectFromName(controller, projectName).setTestWaitTime(methodDesc + "('" + projectName + "')", testId, waitTime);
    }
    
    /**
     * @deprecated
     */
    private static String getTestResultsMode(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return SCProjectsHelper.SNAPSHOT_TLA;
    }

    /**
     * @deprecated
     */
    private static void setTestResultsMode(String methodDesc, SCController controller, String projectName, String testId, String mode) throws SCException
    {
    }

    private static String getTestResultsDb(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestResultsDb(methodDesc + "('" + projectName + "')", testId);
    }

    private static void setTestResultsDb(String methodDesc, SCController controller, String projectName, String testId, String resultsDbId) throws SCException
    {
    	projectFromName(controller, projectName).setTestResultsDb(methodDesc + "('" + projectName + "')", testId, resultsDbId);
    }
    
    private static String createResultsDb(String methodDesc, SCConnection conn, String projectName, String folderId, String resultsDbName) throws SCException
    {
    	return projectFromName(conn.controller, projectName).createResultsDb(methodDesc + "('" + projectName + "')", conn, folderId, resultsDbName);
    }
    
    private static void deleteResultsDb(String methodDesc, SCConnection conn, String projectName, String resultsDbId) throws SCException
    {
    	projectFromName(conn.controller, projectName).deleteResultsDb(methodDesc + "('" + projectName + "')", conn, resultsDbId);
    }

    private static void vacuumResultsDb(String methodDesc, SCConnection conn, String projectName, String resultsDbId) throws SCException
    {
    	projectFromName(conn.controller, projectName).vacuumResultsDb(methodDesc + "('" + projectName + "')", conn, resultsDbId);
    }

    private static String[] getResultsDbSnapshots(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshots(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId);
    }

    private static int getResultsDbSnapshotsCount(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotsCount(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId);
    }

    private static String getResultsDbSnapshotMapping(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotMapping(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, snapshotId);
    }

    private static String getResultsDbMappedBehaviour(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourMappingId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbMappedBehaviour(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourMappingId);
    }

    private static String getResultsDbBehaviour(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviour(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }

    private static String getResultsDbBehaviourName(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourName(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }

    private static String getResultsDbBehaviourDescription(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourDescription(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }

    private static int getResultsDbBehaviourSize(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourSize(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }
    
    private static int getResultsDbBehaviourHint(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourHint(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }

    private static int getResultsDbBehaviourDeprecated(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourDeprecated(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }

    private static int getResultsDbBehaviourWaitTime(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourWaitTime(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }
    
    private static String getResultsDbBehaviourPlaceholders(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbBehaviourPlaceholders(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourId);
    }
    
    private static String [] getResultsDbMappingPlaceholders(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourMappingId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbMappingPlaceholders(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourMappingId);
    }
    
    private static String getResultsDbPlaceholderMapping(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String behaviourMappingId, String placeholderName) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbPlaceholderMapping(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, behaviourMappingId, placeholderName);
    }
    
    private static String getResultsDbName(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbName(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId);
    }

    private static void setResultsDbName(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String resultsDatabaseName) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbName(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, resultsDatabaseName);
    }

    private static String getResultsDbDescription(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbDescription(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId);
    }

    private static void setResultsDbDescription(String methodDesc, SCConnection conn, String projectName, String resultsDatabaseId, String resultsDatabaseDescription) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbDescription(methodDesc + "('" + projectName + "')", conn, resultsDatabaseId, resultsDatabaseDescription);
    }

    private static String getResultsDbSnapshotName(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotName(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static void setResultsDbSnapshotName(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, String engineHost) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbSnapshotName(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, engineHost);
    }

    private static String getResultsDbSnapshotDescription(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotDescription(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static void setResultsDbSnapshotDescription(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, String engineHost) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbSnapshotDescription(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, engineHost);
    }

    private static String getResultsDbSnapshotEngineHost(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotEngineHost(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static void setResultsDbSnapshotEngineHost(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, String engineHost) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbSnapshotEngineHost(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, engineHost);
    }

    private static int getResultsDbSnapshotEnginePort(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotEnginePort(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static void setResultsDbSnapshotEnginePort(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, int enginePort) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbSnapshotEnginePort(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, enginePort);
    }

    private static int getResultsDbSnapshotLogLevel(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotLogLevel(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static void setResultsDbSnapshotLogLevel(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, int logLevel) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbSnapshotLogLevel(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, logLevel);
    }

    private static int getResultsDbSnapshotWaitTime(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotWaitTime(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static void setResultsDbSnapshotWaitTime(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, int waitTime) throws SCException
    {
    	projectFromName(conn.controller, projectName).setResultsDbSnapshotWaitTime(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, waitTime);
    }
    
    public static String runResultsDbSnapshot(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).runResultsDbSnapshot(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }
   
    private static String[] getResultsDbSnapshotRuns(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotRuns(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }

    private static int getResultsDbSnapshotRunsCount(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId) throws SCException
    {
    	return projectFromName(conn.controller, projectName).getResultsDbSnapshotRunsCount(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId);
    }
    
    private static void deleteResultsDbSnapshot(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String snapshotId, boolean alsoDeleteRuns) throws SCException
    {
    	projectFromName(conn.controller, projectName).deleteResultsDbSnapshot(methodDesc + "('" + projectName + "')", conn, resultsDbId, snapshotId, alsoDeleteRuns);
    }

    /**
     * @deprecated
     */
    public static String runResultsDatabase(String methodDesc, SCConnection conn, String projectName, String databaseId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    /**
     * @deprecated
     */
    private static int getTestSnapshotsCount(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    public static String runTestSnapshot(String methodDesc, SCConnection conn, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static String[] getRuns(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
    		return projectFromName(conn.controller, projectName).getRuns(methodDesc + "('" + projectName + "')", conn, resultsDbId, true);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static int getRunsCount(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
        	return projectFromName(conn.controller, projectName).getRunsCount(methodDesc + "('" + projectName + "')", conn, resultsDbId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static String[] getChildRuns(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
    		return projectFromName(conn.controller, projectName).getChildRuns(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    private static int getChildRunsCount(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
        	return projectFromName(conn.controller, projectName).getChildRunsCount(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    private static String getRunName(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
        	return projectFromName(conn.controller, projectName).getRunName(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static void setRunName(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String runName, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
    		projectFromName(conn.controller, projectName).setRunName(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId, runName);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static String getRunDescription(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
    		return projectFromName(conn.controller, projectName).getRunDescription(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static void setRunDescription(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String runDescription, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
    		projectFromName(conn.controller, projectName).setRunDescription(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId, runDescription);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static String getRunParent(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
        	return projectFromName(conn.controller, projectName).getRunParent(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static String getRunSnapshot(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
        	return projectFromName(conn.controller, projectName).getRunSnapshot(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    private static void deleteRun(String methodDesc, SCConnection conn, String projectName, String resultsDbId, String runId, String type) throws SCException
    {
    	if (type.equals(SCProjectsHelper.RESULTSDB_TYPE))
    		projectFromName(conn.controller, projectName).deleteRun(methodDesc + "('" + projectName + "')", conn, resultsDbId, runId);
    	else
    		throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static String getSnapshotName(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static void setSnapshotName(String methodDesc, SCController controller, String projectName, String snapshotId, String snapshotName) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static String getSnapshotDescription(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static void setSnapshotDescription(String methodDesc, SCController controller, String projectName, String snapshotId, String snapshotDescription) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static String getSnapshotEngineHost(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static int getSnapshotEnginePort(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static int getSnapshotLogLevel(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static int getSnapshotWaitTime(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static int getSnapshotComponentWaitTime(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static void deleteSnapshot(String methodDesc, SCConnection conn, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static String getComponentType(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return SCProjectsHelper.COMPONENT_TLA;
    }
    
    /**
     * @deprecated
     */
    private static void setComponentType(String methodDesc, SCController controller, String projectName, String componentId, String componentType) throws SCException
    {
    	// do nothing
    }

		
    private static String getComponentName(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentName(methodDesc + "('" + projectName + "')", componentId);
    }

    private static void setComponentName(String methodDesc, SCController controller, String projectName, String componentId, String componentName) throws SCException
    {
    	projectFromName(controller, projectName).setComponentName(methodDesc + "('" + projectName + "')", componentId, componentName);
    }

    private static String getComponentDescription(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentDescription(methodDesc + "('" + projectName + "')", componentId);
    }

    private static void setComponentDescription(String methodDesc, SCController controller, String projectName, String componentId, String componentDescription) throws SCException
    {
    	projectFromName(controller, projectName).setComponentDescription(methodDesc + "('" + projectName + "')", componentId, componentDescription);
    }

    private static String getComponentBehaviour(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentBehaviour(methodDesc + "('" + projectName + "')", componentId);
    }

    private static void setComponentBehaviour(String methodDesc, SCController controller, String projectName, String componentId, String behaviour) throws SCException
    {
    	projectFromName(controller, projectName).setComponentBehaviour(methodDesc + "('" + projectName + "')", componentId, behaviour);
    }

    private static String getComponentBehaviourDigest(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentBehaviourDigest(methodDesc + "('" + projectName + "')", componentId);
    }

    private static int getComponentHint(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentHint(methodDesc + "('" + projectName + "')", componentId);
    }
    
    private static void setComponentHint(String methodDesc, SCController controller, String projectName, String componentId, int hint) throws SCException
    {
    	projectFromName(controller, projectName).setComponentHint(methodDesc + "('" + projectName + "')", componentId, hint);
    }

    private static int getComponentDeprecated(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentDeprecated(methodDesc + "('" + projectName + "')", componentId);
    }

    private static int getComponentBehaviourSize(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentBehaviourSize(methodDesc + "('" + projectName + "')", componentId);
    }

    private static void createCustomTemplate(String methodDesc, SCController controller, String projectName, String componentId, String workspaceTemplatesFolderId) throws SCException
    {
    	projectFromName(controller, projectName).createCustomTemplate(methodDesc + "('" + projectName + "')", componentId, projectFromName(controller, SCController.CUSTOM_TEMPLATES_PROJECT_ID), workspaceTemplatesFolderId);
    }

    private static String[] getWorkflowPlaceholderNames(String methodDesc, SCController controller, String projectName, String workflowId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentPlaceholderNames(methodDesc + "('" + projectName + ")", workflowId);
    }

    private static String getTestComponentMapping(String methodDesc, SCController controller, String projectName, String testId) throws SCException
    {
    	return projectFromName(controller, projectName).getTestComponentMapping(methodDesc + "('" + projectName + ")", testId);
    }

    private static String mapTestComponent(String methodDesc, SCController controller, String projectName, String testId, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).mapTestComponent(methodDesc + "('" + projectName + "')", testId, componentId);
    }

    private static String getPlaceholderComponentMapping(String methodDesc, SCController controller, String projectName, String workflowComponentMappingId, String placeholderName) throws SCException
    {
    	return projectFromName(controller, projectName).getPlaceholderComponentMapping(methodDesc + "('" + projectName + "')", workflowComponentMappingId, placeholderName);
    }

    private static String mapPlaceholderComponent(String methodDesc, SCController controller, String projectName, String workflowComponentMappingId, String placeholderName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).mapPlaceholderComponent(methodDesc + "('" + projectName + "')", workflowComponentMappingId, placeholderName, componentId);
    }

    private static String getComponentForMapping(String methodDesc, SCController controller, String projectName, String componentMappingId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentForMapping(methodDesc + "('" + projectName + "')", componentMappingId);
    }

    private static int getComponentMappingCount(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentMappingCount(methodDesc + "('" + projectName + "')", componentId);
    }
    
    private static String[] getComponentMappingTests(String methodDesc, SCController controller, String projectName, String componentId) throws SCException
    {
    	return projectFromName(controller, projectName).getComponentMappingTests(methodDesc + "('" + projectName + "')", componentId);
    }

    /**
     * @deprecated
     */
    private static String[] getBehaviourMappingWorkflowPlaceholderNames(String methodDesc, SCController controller, String projectName, String behaviourMappingId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static String getSnapshotBehaviourMapping(String methodDesc, SCController controller, String projectName, String snapshotId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }

    /**
     * @deprecated
     */
    private static String getPlaceholderBehaviourMapping(String methodDesc, SCController controller, String projectName, String workflowBehaviourMappingId, String placeholderName) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    /**
     * @deprecated
     */
    private static String getBehaviourMappingType(String methodDesc, SCController controller, String projectName, String behaviourMappingId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
		
    /**
     * @deprecated
     */
    private static String getBehaviourMappingName(String methodDesc, SCController controller, String projectName, String behaviourMappingId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    /**
     * @deprecated
     */
    private static String getBehaviourForMapping(String methodDesc, SCController controller, String projectName, String behaviourMappingId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    /**
     * @deprecated
     */
    private static String getBehaviourBehaviour(String methodDesc, SCController controller, String projectName, String behaviourId) throws SCException
    {
    	throw new SCException(SCProtocol.USEAGE_ERR, SCProtocol.API_NO_LONGER_SUPPORTED);
    }
    
    protected static String getObjectType(String folderType)
	{
		return folderType == TESTS_FOLDER_TYPE ? TEST_TYPE : (folderType == SCProjectsHelper.RESULTSDBS_FOLDER_TYPE ? SCProjectsHelper.RESULTSDB_TYPE : COMPONENT_TYPE);
	}

    public static void projectRename(String methodDesc, SCController controller, String name, String newName) throws SCException
    {
    	methodDesc += "('" + name + "')" +  ".projectRename";
    	
    	SCProject project = projectFromName(controller, name);
    	
    	File origPath = new File(project.getProjectOSFilePath()).getParentFile();
    	File newPath = new File((origPath.getParent() != null ? origPath.getParent() + "\\" : "") + newName);
    	if (!newPath.equals(origPath))
    		if (!newPath.exists())
    		{
    			SCProject.disconnectAll(methodDesc, project.getProjectOSFilePath(), false);
    			
    			if (origPath.renameTo(newPath))
    				controller.getLogger().log(methodDesc, "Project renamed '" + newName + "'");
    			else
    				throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Project Rename Failed - Folder rename failed - Possibly another application has a lock on the Project folder");
    		}
    		else
    			throw new SCException(SCProtocol.USEAGE_ERR, "Project Rename Failed - Project Folder '" + newPath.getPath() + "' already exists");
    }
    
    public static String uniqueLongId()
    {
    	String uid = "" + System.currentTimeMillis();
    	String cid = "" + new Object().hashCode();
    	return cid + uid.substring(cid.length());
    }
    
	public static String runSnapshot(String methodDesc, SCConnection conn, File resultsDatabase, String projectName, String snapshotId) throws SCException
	{
		SCException exc = null;
		
		ScapaJapiController controllerSelfConnection = null;
		ScapaJapiTestController oneUserOnceTestController = null;

		String description = SCProjectsHelper.RESULTSDB_TYPE + " '" + resultsDatabase.getName() + "'";
		
		String dbPath = new String();
		String behaviour = new String();
		String snapshotName = new String();
		String engineHost = "localhost";
		int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
		int waitTime = -1;
		int logLevel = Logger.WARNING;

		String runName = SCProjectsHelper.RUN_TYPE + "#1";
		String runGuid = uniqueLongId();//"" + UUID.randomUUID();//System.currentTimeMillis();
		
		int stppdbConnection = conn.controller.resultsDatabases.connect(methodDesc, conn, resultsDatabase, true);
	
		try
		{
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(stppdbConnection);
	
			dbPath = db.getDBPath();
			
			if (Utilities.isBlank(snapshotId))
			{
				int snapshotsCount = Integer.parseInt(db.singleCellQuery(methodDesc, "SELECT Count(SnapshotId) FROM Snapshots"));
				
				if (snapshotsCount <= 0)
					exc = new SCException(SCProtocol.USEAGE_ERR, "Run " + description + " Failed - Results-Database contains no Snapshots.");
				else if (snapshotsCount > 1)
					exc = new SCException(SCProtocol.USEAGE_ERR, "Run " + description + " Failed - No SnapshotId specified and Results-Database contains multiple Snapshots.");
				else
					snapshotId = db.singleCellQuery(methodDesc, "SELECT SnapshotId FROM Snapshots");
			}

			if (!Utilities.isBlank(snapshotId))
			{
				snapshotName = db.getSnapshotName(methodDesc, snapshotId);
				behaviour = db.getSnapshotTestDefinition(methodDesc, snapshotId);
				engineHost = db.getSnapshotEngineHost(methodDesc, snapshotId);
				enginePort = db.getSnapshotEnginePort(methodDesc, snapshotId);
				waitTime = db.getSnapshotWaitTime(methodDesc, snapshotId);
				logLevel = db.getSnapshotLogLevel(methodDesc, snapshotId);
				
				// Generate a runGuid unique within the database.
				
				while (Integer.parseInt(db.singleCellQuery(methodDesc, "SELECT Count(RunId) FROM Runs WHERE RunGuid='" + runGuid + "'")) > 0)
				{
					try{Thread.sleep(5);}catch(Exception ignore){};
					runGuid = uniqueLongId();
				}
				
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
					runName = SCProjectsHelper.RUN_TYPE + "#" + ++nameIndex;
			}
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Run " + description + " Failed - Unable to generate unique Run name, or id.", t);
		}
		
		conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnection);
		
		if (exc == null)
		{
			try
			{
				controllerSelfConnection = conn.controller.scapi.controllerConnect("localhost", conn.controller.getPort());
				
				oneUserOnceTestController = SCController.ALWAYS_RUN_TESTCONTROLLERS_IN_PROCESS ? controllerSelfConnection.testControllerCreateInProc() : controllerSelfConnection.testControllerCreate();
				
				controllerSelfConnection.disconnect();
				controllerSelfConnection = null;
				
				oneUserOnceTestController.setLogLevel(logLevel);
				oneUserOnceTestController.configureSetEngineDistribution(engineHost + ":" + enginePort);
				oneUserOnceTestController.configureSetTestName(runName);
				if (!Utilities.isBlank(projectName))
					oneUserOnceTestController.configureSetProjectInfo(projectName, snapshotId, snapshotName);
				oneUserOnceTestController.configureSetResultsDatabasePath(dbPath);
				oneUserOnceTestController.configureSetRunGuid(runGuid);
								
				oneUserOnceTestController.configureAddTestComponent(STCTest.MAIN_COMPONENT_NAME, behaviour);
				if (waitTime >= 0)
					oneUserOnceTestController.getTestComponent(STCTest.MAIN_COMPONENT_NAME).configureSimulatedWaitTime(waitTime);
				
				oneUserOnceTestController.startTest();
				
				runGuid = oneUserOnceTestController.getRunGuid();
				
				(new Thread(null, new OneUserOnceRunner(conn.controller.logger, "ProjectRun" + SCProjectsHelper.RESULTSDB_TYPE, oneUserOnceTestController, STCTest.MAIN_COMPONENT_NAME), "RunOneUserOnce")).start();
				
				stppdbConnection = conn.controller.resultsDatabases.connect(methodDesc, conn, resultsDatabase, false);
				conn.controller.resultsDatabases.getResultsDatabase(stppdbConnection).stppdbUpdate(methodDesc, "UPDATE Runs SET SnapshotId='" + snapshotId + "' WHERE RunGuid=" + runGuid);
				conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnection);
	
				conn.controller.getLogger().log(methodDesc, description + " run launched - RunGuid:['" + runGuid + "']");
			}
			catch (Throwable t)
			{
				try{if(oneUserOnceTestController!=null)oneUserOnceTestController.destroy();}catch(Throwable ignore){}
				try{if(controllerSelfConnection!=null)controllerSelfConnection.disconnect();}catch(Throwable ignore){}
	
				try{conn.controller.resultsDatabases.disconnect(methodDesc, conn, stppdbConnection);}catch(Throwable ignore){}
				
				exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Run " + description + " Failed - Unable to create Main TestController.", t);
			}
		}
		
		if (exc != null)
			throw exc;

		return runGuid;
	}
}
