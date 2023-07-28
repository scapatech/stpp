package com.scapatech.controller.projects;

import java.io.File;
import java.io.InputStream;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Enumeration;

import org.sqlite.SQLiteConfig;

import com.scapatech.controller.FileExtensionFilter;
import com.scapatech.controller.SCBehaviour;
import com.scapatech.controller.SCConnection;
import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.FileSTPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbQuery;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.Logger;

public class SCProject
{
	SCController	controller;
	String			projectName;
	
    public SCProject(SCController controller, String name) throws SCException
	{
		this.controller = controller;
		
		if (name != null && !name.trim().equals(""))
			this.projectName = name;
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Project name cannot be " + name == null ? "null" : "empty string");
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
			
			// Components
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS ComponentFolders(FolderId VARCHAR(32) PRIMARY KEY, ParentFolderId VARCHAR(32) REFERENCES ComponentFolders(FolderId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Description TEXT, CONSTRAINT UniqueFolderName UNIQUE (ParentFolderId, Name))");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS ComponentFoldersParentFolderIdIndex ON ComponentFolders(ParentFolderId)");
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Components(ComponentId VARCHAR(32) PRIMARY KEY, FolderId VARCHAR(32) REFERENCES ComponentFolders(FolderId) ON DELETE CASCADE ON UPDATE CASCADE, Name VARCHAR(255) NOT NULL, Description TEXT, Connector VARCHAR(255) NOT NULL, Placeholders TEXT, WaitTime INTEGER NOT NULL, Hint INTEGER, Deprecated INTEGER NOT NULL, Behaviour BLOB NOT NULL, Size INTEGER NOT NULL, Digest TEXT NOT NULL, CONSTRAINT UniqueComponentNamePerFolderConstraint UNIQUE (Name, FolderId))");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS ComponentsFolderIdIndex ON Components(FolderId)");
			statement.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS UniqueComponentNamePerFolderIndex ON Components(Name, IFNULL(FolderId, ''))");
			
			
			// Tests
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS ComponentMappings(MappingId VARCHAR(32) PRIMARY KEY, ComponentId VARCHAR(32) REFERENCES Components(ComponentId) ON UPDATE CASCADE ON DELETE CASCADE)");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS ComponentMappingsComponentIdIndex ON ComponentMappings(ComponentId)");
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS TestFolders(FolderId VARCHAR(32) PRIMARY KEY, ParentFolderId VARCHAR(32) REFERENCES TestFolders(FolderId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Description TEXT, CONSTRAINT UniqueFolderName UNIQUE (ParentFolderId, Name))");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS TestFoldersParentFolderIdIndex ON TestFolders(ParentFolderId)");
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS Tests(TestId VARCHAR(32) PRIMARY KEY, FolderId VARCHAR(32) REFERENCES TestFolders(FolderId) ON DELETE CASCADE ON UPDATE CASCADE, MappingId VARCHAR(32) REFERENCES ComponentMappings(MappingId) ON UPDATE CASCADE ON DELETE SET NULL, ResultsDatabaseId VARCHAR(32), Name VARCHAR(255) NOT NULL, Description TEXT, EngineHost VARCHAR(255), EnginePort INTEGER, LogLevel INTEGER, WaitTime INTEGER, CONSTRAINT UniqueName UNIQUE (Name))");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS TestsFolderIdIndex ON Tests(FolderId)");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS TestsMappingIdIndex ON Tests(MappingId)");
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS TestMappings(WorkflowMappingId VARCHAR(32) REFERENCES ComponentMappings(MappingId) ON UPDATE CASCADE ON DELETE CASCADE, Placeholder VARCHAR(255) NOT NULL, MappingId VARCHAR(32) REFERENCES ComponentMappings(MappingId) ON UPDATE CASCADE ON DELETE CASCADE, PRIMARY KEY(WorkflowMappingId, Placeholder))");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS TestMappingsWorkflowMappingIdIndex ON TestMappings(WorkflowMappingId)");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS TestMappingsMappingIdIndex ON TestMappings(MappingId)");

			
			// Results Databases
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS ResultsDatabaseFolders(FolderId VARCHAR(32) PRIMARY KEY, ParentFolderId VARCHAR(32) REFERENCES ResultsDatabaseFolders(FolderId) ON UPDATE CASCADE ON DELETE CASCADE, Name VARCHAR(255) NOT NULL, Description TEXT, CONSTRAINT UniqueFolderName UNIQUE (ParentFolderId, Name))");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS ResultsDatabaseFoldersParentFolderIdIndex ON ResultsDatabaseFolders(ParentFolderId)");
			
			statement.executeUpdate("CREATE TABLE IF NOT EXISTS ResultsDatabases(ResultsDatabaseId VARCHAR(32) PRIMARY KEY, FolderId VARCHAR(32) REFERENCES ResultsDatabaseFolders(FolderId) ON DELETE CASCADE ON UPDATE CASCADE)");
			statement.executeUpdate("CREATE INDEX IF NOT EXISTS ResultsDatabasesFoldersIdIndex ON ResultsDatabases(FolderId)");
			statement.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS UniqueResultPerFolderIndex ON ResultsDatabases(ResultsDatabaseId, IFNULL(FolderId, ''))");
		}
		catch (Throwable t)
		{
			exc = new SCException(t instanceof SQLException ? SCProtocol.ENVIRONMENT_ERR : SCProtocol.INTERNAL_ERR, "Failed to create tables in database", t);
		}
		
		if (statement != null)
			try{statement.close();}catch (Throwable ignore){}
		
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
			return controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + path;
		}
	}
	
	
	////	Tests		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String createTest(String methodDesc, String name) throws SCException
	{
		methodDesc += "createTest('" + name + "')";
		
		if (getTest(methodDesc, name, false) != null)
			objectAlreadyExists(SCProjectsHelper.TEST_TYPE, name);

		return getTest(methodDesc, name, true);
	}

	private String getTest(String methodDesc, String name, boolean create) throws SCException
	{
		methodDesc += ".getTest('" + name + "', Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		String createSql = null;
		if (create)
			createSql = "INSERT INTO Tests (TestId, Name) VALUES ('" + getUniqueId(methodDesc, SCProjectsHelper.TEST_TYPE) + "', '" + name + "')";

		String testId = getId(	methodDesc, 
								createSql,
								"SELECT TestId FROM Tests WHERE Name='" + name + "'",
								"TestId");

		controller.logString(methodDesc, Logger.INFO, "TestId", testId);
		
		return testId;
	}
	
	public void deleteTest(String methodDesc, SCConnection conn, String testId) throws SCException
	{
		methodDesc += ".deleteTest('" + testId + "')";
		
		deleteComponentMappings(methodDesc, getTestComponentMapping(methodDesc, testId));

		deleteObject(methodDesc, SCProjectsHelper.TEST_TYPE, testId);
	}
	
	public String [] getTests(String methodDesc) throws SCException
	{
		return getStringList(methodDesc + ".getTests", "Tests", "SELECT TestId FROM Tests"); 
	}
	
	public int getTestsCount(String methodDesc) throws SCException
	{
		return getObjectCount(methodDesc, SCProjectsHelper.TEST_TYPE);
	}

	public String getTestName(String methodDesc, String testId) throws SCException
	{
		return getObjectName(methodDesc, SCProjectsHelper.TEST_TYPE, testId);
	}
	
	public void setTestName(String methodDesc, String testId, String name) throws SCException
	{
		setObjectName(methodDesc, SCProjectsHelper.TEST_TYPE, testId, name);
	}
	
	public String getTestDescription(String methodDesc, String testId) throws SCException
	{
		return getObjectDescription(methodDesc, SCProjectsHelper.TEST_TYPE, testId);
	}
	
	public void setTestDescription(String methodDesc, String testId, String description) throws SCException
	{
		setObjectDescription(methodDesc, SCProjectsHelper.TEST_TYPE, testId, description);
	}

	public String getTestEngineHost(String methodDesc, String testId) throws SCException
	{
		String engineHost = singleCellQuery(methodDesc + ".getTestEngineHost('" + testId + "')", "SELECT EngineHost FROM Tests WHERE TestId='" + testId + "'", "EngineHost", SCProjectsHelper.TEST_TYPE, testId);
		return Utilities.isBlank(engineHost) ? "localhost" : engineHost;
	}
	
	public void setTestEngineHost(String methodDesc, String testId, String engineHost) throws SCException
	{
		doUpdate(methodDesc += ".setTestEngineHost('" + testId + "')", "UPDATE Tests SET EngineHost='" + engineHost + "' WHERE TestId='" + testId + "'");
	}

	public int getTestEnginePort(String methodDesc, String testId) throws SCException
	{
		int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
		String sport = singleCellQuery(methodDesc + ".getTestEnginePort('" + testId + "')", "SELECT EnginePort FROM Tests WHERE TestId='" + testId + "'", "EnginePort", SCProjectsHelper.TEST_TYPE, testId);
		if (!Utilities.isBlank(sport))
		try
		{
			enginePort = Integer.parseInt(sport);
		}
		catch (Exception ignore){}
		
		return enginePort;
	}
	
	public void setTestEnginePort(String methodDesc, String testId, int enginePort) throws SCException
	{
		doUpdate(methodDesc += ".setTestEnginePort('" + testId + "')", "UPDATE Tests SET EnginePort=" + enginePort + " WHERE TestId='" + testId + "'");
	}

	public int getTestLogLevel(String methodDesc, String testId) throws SCException
	{
		int logLevel = Logger.WARNING;
		String slog = singleCellQuery(methodDesc + ".getTestLogLevel('" + testId + "')", "SELECT LogLevel FROM Tests WHERE TestId='" + testId + "'", "LogLevel", SCProjectsHelper.TEST_TYPE, testId);
		if (!Utilities.isBlank(slog))
		try
		{
			logLevel = Integer.parseInt(slog);
		}
		catch (Exception ignore){}
		
		return logLevel;
	}
	
	public void setTestLogLevel(String methodDesc, String testId, int logLevel) throws SCException
	{
		doUpdate(methodDesc += ".setTestLogLevel('" + testId + "')", "UPDATE Tests SET LogLevel=" + logLevel + " WHERE TestId='" + testId + "'");
	}

	public int getTestWaitTime(String methodDesc, String testId) throws SCException
	{
		int waitTime = -1;
		String swait = singleCellQuery(methodDesc + ".getTestWaitTime('" + testId + "')", "SELECT WaitTime FROM Tests WHERE TestId='" + testId + "'", "WaitTime", SCProjectsHelper.TEST_TYPE, testId);
		if (!Utilities.isBlank(swait))
			try
			{
				waitTime = Integer.parseInt(swait);
			}
			catch (Exception ignore){}
		
		return waitTime;
	}

	// Get the total wait-time from the Task (not cheap for a big Task)
	public int getTestComponentWaitTime(String methodDesc, String testId) throws SCException
	{
		int componentWaitTime = -1;
		try
		{
			String mapping = getTestComponentMapping(methodDesc, testId);
			
			if (mapping != null && !mapping.equals(""))
			{
				String componentId = getComponentForMapping(methodDesc, mapping);
				String behaviour = getComponentBehaviour(methodDesc, componentId);
				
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
	
	public void setTestWaitTime(String methodDesc, String testId, int waitTime) throws SCException
	{
		doUpdate(methodDesc += ".setTestWaitTime('" + testId + "')", "UPDATE Tests SET WaitTime=" + (waitTime < 0 ? "NULL" : waitTime) + " WHERE TestId='" + testId + "'");
	}
	
	public String getTestResultsDb(String methodDesc, String testId) throws SCException
	{
		String resultsDbid = singleCellQuery(methodDesc + ".getTestResultsDb('" + testId + "')", "SELECT ResultsDatabaseId FROM Tests WHERE TestId='" + testId + "'", "ResultsDb", SCProjectsHelper.TEST_TYPE, testId);
		return Utilities.isBlank(resultsDbid) ? new String() : resultsDbid;
	}
	
	public void setTestResultsDb(String methodDesc, String testId, String resultsDbId) throws SCException
	{
		doUpdate(methodDesc += ".setTestResultsDb('" + testId + "')", "UPDATE Tests SET ResultsDatabaseId='" + resultsDbId + "' WHERE TestId='" + testId + "'");
	}

	public String runTest(String methodDesc, SCConnection conn, String testId) throws SCException
	{
		methodDesc += ".runTest('" + testId + "')";

		Exception exc = null;
		String runGuid = null;

		String componentMappingId = checkTestMappings(methodDesc, testId);
		SCBehaviour behaviourModel = resolveComponentMappingToSCBehaviour(methodDesc, componentMappingId);	// An SCBehaviour is a navigable model of a tree of Tasks (aka a test-definition behaviour).
		String engineHost = getTestEngineHost(methodDesc, testId);
		int enginePort = getTestEnginePort(methodDesc, testId);
		int logLevel = getTestLogLevel(methodDesc, testId);
		int waitTime = getTestWaitTime(methodDesc, testId);
		String resultsDbId = getTestResultsDb(methodDesc, testId);
		
		if (!Utilities.isBlank(resultsDbId))
		{
			String snapshotId = null;
			
			int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
			
			try
			{
				snapshotId = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotId(methodDesc, null, behaviourModel, engineHost, enginePort, logLevel, waitTime, true);
			}
			catch (Exception e){exc = e;}
			
			disconnectResultsDb(methodDesc, conn, resultsDbConn);
			
			if (exc != null)
				throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to resolve SnapshotId from Results Database", exc);
			else if (Utilities.isBlank(snapshotId))
				throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to resolve SnapshotId from Results Database");
			else
				runGuid = runResultsDbSnapshot(methodDesc, conn, resultsDbId, snapshotId);
			
			if (Utilities.isBlank(runGuid))
				throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to get RunGuid from Results Database");
			
			return runGuid;
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "No Results Database specified");
	}
	

	////	Components		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String [] getComponents(String methodDesc) throws SCException
	{
		return getComponents(methodDesc, SCProjectsHelper.COMPONENT_TYPE);
	}
	
	public void deleteComponent(String methodDesc, String componentId) throws SCException
	{
		deleteObject(methodDesc + ".deleteComponent('" + componentId + "')", SCProjectsHelper.COMPONENT_TYPE, componentId);
	}

	public String getComponentName(String methodDesc, String componentId) throws SCException
	{
		return getObjectName(methodDesc, SCProjectsHelper.COMPONENT_TYPE, componentId);
	}
	
	public void setComponentName(String methodDesc, String componentId, String name) throws SCException
	{
		try
		{
			TEMTestComponent component = TEMTestComponent.constructFromTask(getComponentBehaviour(methodDesc, componentId));
			component.setName(name);
			setComponentBehaviour(methodDesc, componentId, new DocumentHelper().convertDocumentToStringNoDTD(component.getDomElement().getOwnerDocument()));
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to modify Component's task-xml", e);
		}
	}
	
	public String getComponentDescription(String methodDesc, String componentId) throws SCException
	{
		return getObjectDescription(methodDesc, SCProjectsHelper.COMPONENT_TYPE, componentId);
	}
	
	public void setComponentDescription(String methodDesc, String componentId, String description) throws SCException
	{
		try
		{
			TEMTestComponent component = TEMTestComponent.constructFromTask(getComponentBehaviour(methodDesc, componentId));
			component.setDescription(description);
			setComponentBehaviour(methodDesc, componentId, new DocumentHelper().convertDocumentToStringNoDTD(component.getDomElement().getOwnerDocument()));
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to modify Component's task-xml", e);
		}
	}

	public String getComponentBehaviour(String methodDesc, String componentId) throws SCException
	{
		SCException exc = null;
		String sql = "SELECT Behaviour FROM Components WHERE ComponentId='" + componentId + "'";
		String taskXml = null;
		
		PreparedStatement statement = null;
		ResultSet resultSet = null;
		
		Connection conn = connect(methodDesc, true);
		
		try
		{
			statement = conn.prepareStatement(sql);

			resultSet = statement.executeQuery();
			
			if (resultSet.next())
			{
				InputStream zippedTask = resultSet.getBinaryStream("Behaviour");
				taskXml = Utilities.gunzipString(zippedTask);
				zippedTask.close();
			}
			else
				exc = new SCException(SCProtocol.INTERNAL_ERR, "No Behaviour found for Component '" + componentId + "'");
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour for Component '" + componentId + "'", t);
		}
		
		if (resultSet != null)
			try{resultSet.close();}catch (Throwable ignore){}

		if (statement != null)
			try{statement.close();}catch (Throwable ignore){}

		if (conn != null)
			disconnect(methodDesc, conn);

		if (exc != null)
			throw exc;
		
		return taskXml;
	}
	
	public void setComponentBehaviour(String methodDesc, String componentId, String behaviour) throws SCException
	{
		SCException exc = null;
		Connection conn = null;
		PreparedStatement statement = null;
		
		methodDesc += ".setComponentBehaviour('" + componentId + "')";
		
		getObjectName(methodDesc, SCProjectsHelper.COMPONENT_TYPE, componentId); 	// Check the Component exists

		SCBehaviour scBehaviour = new SCBehaviour(behaviour);	// Check the behaviour is valid (as well as fetching and caching its digest, place-holders and wait-time) 

		// Remember the original placeholder names
		String [] tmp = getComponentPlaceholderNames(methodDesc, componentId);
		ArrayList<String> originalPlaceholderNames = new ArrayList<String>();
		for (int i=0; i<tmp.length; i++)
			originalPlaceholderNames.add(tmp[i]);

		try
		{
			conn = connect(methodDesc, false);
			
			String placeholdersTerm = scBehaviour.getPlaceholders().length == 0 ? new String() : (scBehaviour.getPlaceholdersCSL());
			
			String updateSql = "UPDATE Components SET Connector='" + scBehaviour.getConnector() + "', Name='" + SCController.escapeSingleQuotes(scBehaviour.getName()) + "', Description='" + SCController.escapeSingleQuotes(scBehaviour.getDescription()) + "', Hint=" + scBehaviour.getEditorHint() + ", Behaviour=?, Digest='" + scBehaviour.getDigest() + "', Size=" + scBehaviour.getTaskSize() + ", Placeholders='" + placeholdersTerm + "', WaitTime=" + scBehaviour.getWaitTime() + ", Deprecated=" + scBehaviour.getDeprecated() + " WHERE ComponentId='" + componentId + "'";
			
			statement = conn.prepareStatement(updateSql);
			
			statement.setBytes(1, Utilities.gzipString(scBehaviour.getTaskXml()));
			
			statement.executeUpdate();
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Failed to create new Component", t);
		}
		
		if (statement != null)
			try{statement.close();}catch (Throwable ignore){}

		if (conn != null)
			disconnect(methodDesc, conn);
		
		if (exc != null)
			throw exc;

		// Compare the original placeholder names with the new ones and remove any component mappings for placeholders that no longer exist in the workflow's behaviour.
		String [] newPlaceholderNames = scBehaviour.getPlaceholders();
		
		for (int i=0; i<newPlaceholderNames.length; i++)
			originalPlaceholderNames.remove(newPlaceholderNames[i]);
		
		for (int i=0; i<originalPlaceholderNames.size(); i++)
			doUpdate(methodDesc, "DELETE FROM ComponentMappings WHERE MappingId IN (SELECT tms.MappingId FROM TestMappings AS tms JOIN ComponentMappings AS cms ON tms.WorkflowMappingId=cms.MappingId WHERE tms.Placeholder='" + originalPlaceholderNames.get(i) + "' AND cms.ComponentId='" + componentId + "')");
		
		controller.getLogger().log(methodDesc, "Component Behaviour Updated - New Digest:['" + scBehaviour.getDigest() + "'], New Placeholders:['" + scBehaviour.getPlaceholdersCSL() + "']");
	}
	
	public int getComponentBehaviourSize(String methodDesc, String componentId) throws SCException
	{
		try
		{
			return Integer.parseInt(singleCellQuery(methodDesc + ".getComponentBehaviourSize('" + componentId + "')", "SELECT Size FROM Components WHERE ComponentId='" + componentId + "'", "ComponentBehaviourSize", SCProjectsHelper.COMPONENT_TYPE, componentId));
		}
		catch (Throwable ignore){}
		
		return getComponentBehaviour(methodDesc, componentId).length();
	}

	public String getComponentBehaviourDigest(String methodDesc, String componentId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentBehaviourDigest('" + componentId + "')", "SELECT Digest FROM Components WHERE ComponentId='" + componentId + "'", "BehaviourDigest", SCProjectsHelper.COMPONENT_TYPE, componentId);
	}
	
	public String getComponentConnector(String methodDesc, String componentId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentConnector('" + componentId + "')", "SELECT Connector FROM Components WHERE ComponentId='" + componentId + "'", "Connector", SCProjectsHelper.COMPONENT_TYPE, componentId); 
	}

	public int getComponentHint(String methodDesc, String componentId) throws SCException
	{
		try
		{
			String hint = singleCellQuery(methodDesc + ".getComponentHint('" + componentId + "')", "SELECT Hint FROM Components WHERE ComponentId='" + componentId + "'", "ComponentHint", SCProjectsHelper.COMPONENT_TYPE, componentId);

			if (hint.equals(""))
				return 0;
			else
				return Integer.parseInt(hint);
		}
		catch (Throwable ignore){}
		return 0;
	}
	
	public void setComponentHint(String methodDesc, String componentId, int hint) throws SCException
	{
		try
		{
			TEMTestComponent component = TEMTestComponent.constructFromTask(getComponentBehaviour(methodDesc, componentId));
			component.setEditorHint(hint);
			setComponentBehaviour(methodDesc, componentId, new DocumentHelper().convertDocumentToStringNoDTD(component.getDomElement().getOwnerDocument()));
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to modify Component's task-xml", e);
		}
	}
	
	public int getComponentWaitTime(String methodDesc, String componentId) throws SCException
	{
		return Integer.parseInt(singleCellQuery(methodDesc + ".getComponentWaitTime('" + componentId + "')", "SELECT WaitTime FROM Components WHERE ComponentId='" + componentId + "'", "WaitTime", SCProjectsHelper.COMPONENT_TYPE, componentId));
	}
	
	public int getComponentDeprecated(String methodDesc, String componentId) throws SCException
	{
		return Integer.parseInt(singleCellQuery(methodDesc + ".getComponentDeprecated('" + componentId + "')", "SELECT Deprecated FROM Components WHERE ComponentId='" + componentId + "'", "Deprecated", SCProjectsHelper.COMPONENT_TYPE, componentId));
	}

	private String [] getComponents(String methodDesc, String type) throws SCException
	{
		String typeClause = "";
		
		if (type.equals(SCProjectsHelper.WORKFLOW_TYPE))
			typeClause = " WHERE Placeholders IS NOT NULL AND Placeholders!=''";
		else if (type.equals(SCProjectsHelper.SCENARIO_TYPE))
			typeClause = " WHERE Placeholders IS NULL OR Placeholders=''";
		
		return getStringList(methodDesc + ".get" + type + "s", type + "s", "SELECT ComponentId FROM Components" + typeClause);
	}
	

	public String getComponentId(String methodDesc, String folderId, SCBehaviour scBehaviour, int mode) throws SCException
	{
		SCException exc = null;
		String componentId = null;
		
		methodDesc += ".getComponentId(" + (mode == SCProjectsHelper.GET_MODE ? "" : (", " + (mode==SCProjectsHelper.FORCE_MODE?"FORCE_":"") + "CREATE")) + ")";
		
		if (mode != SCProjectsHelper.FORCE_MODE)
		{
			String selectSql = "SELECT ComponentId FROM Components WHERE Digest='" + scBehaviour.getDigest() + "' AND FolderId" + (folderId == null || folderId.equals("") ? " IS NULL" : ("='" + folderId + "'"));	
			componentId = getId(methodDesc, null, selectSql, "ComponentId");
		}
		
		if (mode == SCProjectsHelper.GET_MODE && componentId == null)
		{
			exc = new SCException(SCProtocol.USEAGE_ERR, "Component '" + scBehaviour.getName() + " ' not found.");
		}
		else if (mode == SCProjectsHelper.FORCE_MODE || (componentId == null && mode == SCProjectsHelper.CREATE_MODE))
		{
			Connection conn = null;
			PreparedStatement statement = null;
			
			try
			{
				conn = connect(methodDesc, false);
				
				componentId = getUniqueId(methodDesc, SCProjectsHelper.COMPONENT_TYPE);
				
				String placeholdersTerm = scBehaviour.getPlaceholders().length == 0 ? new String() : (scBehaviour.getPlaceholdersCSL());
				
				String uniqueName = getUniqueObjectName(methodDesc, scBehaviour.getName(), SCProjectsHelper.COMPONENT_TYPE, "SELECT Name FROM Components WHERE FolderId" + (Utilities.isBlank(folderId) ? " IS NULL" : ("='" + folderId + "'")), true);
				
				String createSql = "INSERT INTO Components (ComponentId, Connector, Name, Description, Behaviour, Digest, Size, FolderId, Hint, Placeholders, WaitTime, Deprecated) VALUES ('" + componentId + "', '" + scBehaviour.getConnector() + "', '" + uniqueName + "', '" + SCController.escapeSingleQuotes(scBehaviour.getDescription()) + "', ?, '" + scBehaviour.getDigest() + "', " +  scBehaviour.getTaskSize() + ", " + (folderId == null || folderId.equals("") ? "NULL" : ("'" + folderId + "'")) + ", " + scBehaviour.getEditorHint() + ", '" + placeholdersTerm + "', " + scBehaviour.getWaitTime() + ", " + scBehaviour.getDeprecated() + ")";
				
				statement = conn.prepareStatement(createSql);
				
				statement.setBytes(1, Utilities.gzipString(scBehaviour.getTaskXml()));
				
				statement.executeUpdate();
			}
			catch (Throwable t)
			{
				componentId = null;		
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to create new Component '" + scBehaviour.getName() + "'", t);
			}
			
			if (statement != null)
				try{statement.close();}catch (Throwable ignore){}

			if (conn != null)
				disconnect(methodDesc, conn);

		}
		
		if (exc != null)
			throw exc;
		
		controller.logString(methodDesc, Logger.INFO, "ComponentId", componentId);
		
		return componentId;
	}
	
	public String getComponentId(String methodDesc, String folderId, String name, String description, String behaviour, boolean hexEncoded, int editorHint, int mode) throws SCException
	{
		SCException exc = null;
		String componentId = null;
		
		methodDesc += ".getComponentId('" + name + "'" + (mode == SCProjectsHelper.GET_MODE ? "" : (", " + (mode==SCProjectsHelper.FORCE_MODE?"FORCE_":"") + "CREATE")) + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		if (mode != SCProjectsHelper.FORCE_MODE)
		{
			String selectSql = "SELECT ComponentId FROM Components WHERE Name='" + name + "' AND FolderId" + (folderId == null || folderId.equals("") ? " IS NULL" : ("='" + folderId + "'"));	
			componentId = getId(methodDesc, null, selectSql, "ComponentId");
		}
		
		if (mode == SCProjectsHelper.GET_MODE && componentId == null)
		{
			exc = new SCException(SCProtocol.USEAGE_ERR, "Component '" + name + " ' not found.");
		}
		else if (mode == SCProjectsHelper.FORCE_MODE || (componentId == null && mode == SCProjectsHelper.CREATE_MODE))
		{
			Connection conn = null;
			PreparedStatement statement = null;
			
			try
			{
				SCBehaviour scBehaviour = new SCBehaviour(name, description, behaviour, editorHint);
				
				conn = connect(methodDesc, false);
				
				componentId = getUniqueId(methodDesc, SCProjectsHelper.COMPONENT_TYPE);
				
				String placeholdersTerm = scBehaviour.getPlaceholders().length == 0 ? new String() : (scBehaviour.getPlaceholdersCSL());
				
				String uniqueName = getUniqueObjectName(methodDesc, name, SCProjectsHelper.COMPONENT_TYPE, "SELECT Name FROM Components WHERE FolderId" + (Utilities.isBlank(folderId) ? " IS NULL" : ("='" + folderId + "'")), true);
				
				String createSql = "INSERT INTO Components (ComponentId, Connector, Name, Description, Behaviour, Digest, Size, FolderId, Hint, Placeholders, WaitTime, Deprecated) VALUES ('" + componentId + "', '" + scBehaviour.getConnector() + "', '" + uniqueName + "', '" + SCController.escapeSingleQuotes(description == null ? scBehaviour.getDescription() : description) + "', ?, '" + scBehaviour.getDigest() + "', " + scBehaviour.getTaskSize() + ", " + (folderId == null || folderId.equals("") ? "NULL" : ("'" + folderId + "'")) + ", " + editorHint + ", '" + placeholdersTerm + "', " + scBehaviour.getWaitTime() + ", " + scBehaviour.getDeprecated() + ")";
				
				statement = conn.prepareStatement(createSql);
				
				statement.setBytes(1, Utilities.gzipString(scBehaviour.getTaskXml()));
				
				statement.executeUpdate();
			}
			catch (Throwable t)
			{
				componentId = null;		
				exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to create new Component '" + name + "'", t);
			}
			
			if (statement != null)
				try{statement.close();}catch (Throwable ignore){}

			if (conn != null)
				disconnect(methodDesc, conn);
		}
		else
			exc = new SCException(SCProtocol.USEAGE_ERR, "A Component with the name '" + name + "' already exists");
		
		if (exc != null)
			throw exc;

		controller.logString(methodDesc, Logger.INFO, "ComponentId", componentId);
		
		return componentId;
	}
	
	public String createCustomTemplate(String methodDesc, String componentId, SCProject customTemplates, String customTemplatesFolderId) throws SCException
	{
		String templateId = null;
		SCException exc = null;

		StppdbQuery query = doQuery(methodDesc, "SELECT Name, Description, Hint FROM Components WHERE ComponentId='" + componentId + "'");
		
		if (query.getRowCount() > 0)
		{
			try
			{
				String name = query.getCell(0,0);
				String description = query.getCell(0,1);
				int hint = 0;
				try
				{
					hint = Integer.parseInt(query.getCell(0,  2));
				}
				catch (Exception ignore){}
				
				String behaviour = getComponentBehaviour(methodDesc, componentId);
				
				templateId = customTemplates.getComponentId(methodDesc, customTemplatesFolderId, name, description, behaviour, false, hint, SCProjectsHelper.CREATE_MODE);
			}
			catch (Exception e)
			{
				exc = e instanceof SCException ? (SCException)e : new SCException(SCProtocol.INTERNAL_ERR, "Failed to create Template Component", e);
			}
		}
		
		query.close();
		
		if (exc != null)
			throw exc;
		
		return templateId;
	}
	
	/**
	 * @deprecated
	 */
	public String [] getWorkflows(String methodDesc) throws SCException
	{
		return getComponents(methodDesc, SCProjectsHelper.WORKFLOW_TYPE);
	}
	
	/**
	 * @deprecated
	 */
	public int getWorkflowsCount(String methodDesc) throws SCException
	{
		return getObjectCount(methodDesc, SCProjectsHelper.WORKFLOW_TYPE);
	}

	/**
	 * @deprecated
	 */
	public String [] getScenarios(String methodDesc) throws SCException
	{
		return getComponents(methodDesc, SCProjectsHelper.SCENARIO_TYPE);
	}
	
	/**
	 * @deprecated
	 */
	public int getScenariosCount(String methodDesc) throws SCException
	{
		return getObjectCount(methodDesc, SCProjectsHelper.SCENARIO_TYPE);
	}



	////	Component-Mappings		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	private String checkTestMappings(String methodDesc, String testId) throws SCException
	{
		methodDesc += ".checkTestMappings('" + testId + "'";
		
		String name = getObjectName(methodDesc, SCProjectsHelper.TEST_TYPE, testId);

		String componentMappingId = getTestComponentMapping(methodDesc, testId);
		
		if (!Utilities.isBlank(componentMappingId))
			checkTestComponentMappings(methodDesc, testId, componentMappingId, 1);
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Cannot identify or create " + SCProjectsHelper.SNAPSHOT_TYPE + ". " + SCProjectsHelper.TEST_TYPE + " '" + name + "' is not mapped to any " + SCProjectsHelper.COMPONENT_TYPE);
		
		return componentMappingId;
	}
	
	private void checkTestComponentMappings(String methodDesc, String testId, String componentMappingId, int level) throws SCException
	{
		methodDesc += ".checkTestComponentMappings('" + testId + "', '" + componentMappingId + "', Level:" + level + ")";
		
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
		
		String [] scenarioPlaceholders = getComponentPlaceholderNames(methodDesc, componentId);
		
		for (int i=0; i<scenarioPlaceholders.length; i++)
		{
			String placeholderComponentMappingId = getPlaceholderComponentMapping(methodDesc, componentMappingId, scenarioPlaceholders[i]);
			
			if (!Utilities.isBlank(placeholderComponentMappingId))
				checkTestComponentMappings(methodDesc, testId, placeholderComponentMappingId, level+1);
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Cannot identify or create " + SCProjectsHelper.SNAPSHOT_TYPE + ". " + SCProjectsHelper.TEST_TYPE + " '" + getObjectName(methodDesc, SCProjectsHelper.TEST_TYPE, testId) + "' " + (level>1?"contains a mapping (level " + level + ")":"is mapped") + " to " + SCProjectsHelper.WORKFLOW_TYPE + " '" + getObjectName(methodDesc, SCProjectsHelper.WORKFLOW_TYPE, componentId) + "' with its Placeholder '" + scenarioPlaceholders[i] + "' not mapped to any " + SCProjectsHelper.COMPONENT_TYPE);
		}
	}
	
	public String [] getComponentPlaceholderNames(String methodDesc, String componentId) throws SCException
	{
		methodDesc += ".getComponentPlaceholderNames('" + componentId + "')";
		
		String placeholdersCSL = singleCellQuery(methodDesc, "SELECT Placeholders FROM Components WHERE ComponentId='" + componentId + "'", "Placeholders");
		
		if (placeholdersCSL == null)
		{
			// If there was nothing in the cache, then we need to get the Placeholders from the Task itself.
		
			SCBehaviour scBehaviour = new SCBehaviour(getComponentBehaviour(methodDesc, componentId));
			
			// And also update the cache
			doUpdate(methodDesc, "UPDATE Components SET Placeholders='" + (placeholdersCSL = scBehaviour.getPlaceholdersCSL()) + "' WaitTime=" + scBehaviour.getWaitTime() + " WHERE ComponentId='" + componentId + "'");
		}

		controller.logString(methodDesc, Logger.INFO, "PlaceholderNames", placeholdersCSL);
		
		return Utilities.split(placeholdersCSL, ",");
	}

	public String getTestComponentMapping(String methodDesc, String testId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentMapping('" + testId + "')", "SELECT MappingId FROM Tests WHERE TestId='" + testId + "'", SCProjectsHelper.COMPONENT_MAPPING_TYPE, "Test", testId);
	}
	
	public String getPlaceholderComponentMapping(String methodDesc, String workflowComponentMappingId, String placeholderName) throws SCException
	{
		return singleCellQuery(methodDesc + ".getPlaceholderComponentMapping('" + workflowComponentMappingId + "', '" + placeholderName + "')", "SELECT MappingId FROM TestMappings WHERE WorkflowMappingId='" + workflowComponentMappingId + "' AND Placeholder='" + placeholderName + "'", "MappingId");
	}

	private String setComponentMapping(String methodDesc, String componentMappingId, String componentId) throws SCException
	{
		methodDesc += ".setComponentMapping('" + componentMappingId + ", '" + componentId + "')";
		
		String postMappingId = componentMappingId;
		
		if (!componentId.equals(getComponentForMapping(methodDesc, componentMappingId)))
		{
			String [] placeholderMappings = getStringList(methodDesc, "PlaceholderComponentMappings", "SELECT MappingId FROM TestMappings WHERE WorkflowMappingId='" + componentMappingId + "'");
			
			for (int i=0; i<placeholderMappings.length; i++)
				deleteComponentMappings(methodDesc, placeholderMappings[i]);
			
			if (componentId != null && !componentId.equals(""))
			{
				getObjectName(methodDesc, SCProjectsHelper.COMPONENT_TYPE, componentId); 	// check the Component exists
				doUpdate(methodDesc, "UPDATE ComponentMappings SET ComponentId='" + componentId + "' WHERE MappingId='" + componentMappingId + "'");
			}
			else
			{
				doUpdate(methodDesc, "DELETE FROM ComponentMappings WHERE MappingId='" + componentMappingId + "'");
				postMappingId = "";
			}
		}
		
		controller.logString(methodDesc, Logger.INFO, "New ComponentMappingId", postMappingId);
		
		return postMappingId;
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
			doUpdate(methodDesc, "INSERT INTO ComponentMappings (MappingId, ComponentId) VALUES ('" + (componentMapping = getUniqueId(methodDesc, SCProjectsHelper.COMPONENT_MAPPING_TYPE)) + "', '" + componentId + "')");
			doUpdate(methodDesc, "UPDATE Tests SET MappingId='" + componentMapping + "' WHERE TestId='" + testId + "'");
		}
		
		controller.logString(methodDesc, Logger.INFO, "MappingId", componentMapping);
		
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
			
			doUpdate(methodDesc, "INSERT INTO ComponentMappings (MappingId, ComponentId) VALUES ('" + (componentMapping = getUniqueId(methodDesc, SCProjectsHelper.COMPONENT_MAPPING_TYPE)) + "', '" + componentId + "')");
			doUpdate(methodDesc, "DELETE FROM TestMappings WHERE WorkflowMappingId='" + workflowComponentMappingId + "' AND Placeholder='" + placeholderName + "'");
			doUpdate(methodDesc, "INSERT INTO TestMappings (WorkflowMappingId, Placeholder, MappingId) VALUES ('" + workflowComponentMappingId + "', '" + placeholderName + "', '" + componentMapping + "')");
		}
		
		controller.logString(methodDesc, Logger.INFO, "MappingId", componentMapping);
		
		return componentMapping;
	}
	
	public String getComponentForMapping(String methodDesc, String componentMappingId) throws SCException
	{
		return singleCellQuery(methodDesc + ".getComponentForMapping('" + componentMappingId + "')", "SELECT ComponentId FROM ComponentMappings WHERE MappingId='" + componentMappingId + "'", SCProjectsHelper.COMPONENT_TYPE, "MappedComponentId", componentMappingId);
	}
	
	public int getComponentMappingCount(String methodDesc, String componentId) throws SCException
	{
		return Integer.valueOf(singleCellQuery(methodDesc + ".getComponentMappingCount('" + componentId + "')", "SELECT COUNT(MappingId) FROM ComponentMappings WHERE ComponentId='" + componentId + "'", "ComponentMappingCount"));
	}
	
	public String [] getComponentMappingTests(String methodDesc, String componentId) throws SCException
	{
		methodDesc += ".getComponentMappingTests('" + componentId + "')";
		
		String name = getObjectName(methodDesc, SCProjectsHelper.COMPONENT_TYPE, componentId);
		
		StringBuffer sql = new StringBuffer();
		
		sql.append("WITH RECURSIVE\n");
		sql.append("\tMappings(MappingId)\n");
		sql.append("\tAS\n");
	    sql.append("\t(\n");
	    sql.append("\t\tSELECT MappingId FROM ComponentMappings WHERE ComponentId='" + componentId + "'\n");
	    sql.append("\t\tUNION\n");
	    sql.append("\t\tSELECT WorkflowMappingId FROM Mappings JOIN TestMappings USING (MappingId)\n");
	    sql.append("\t)\n");
	    sql.append("SELECT TestId FROM Tests JOIN Mappings USING (MappingId)");
	    
	    String [] testIds = getStringList(methodDesc, "TestIds", sql.toString());
		
		controller.logStringArray(methodDesc, Logger.INFO, "TestIds", testIds);
		
		return testIds;
	}

	private void deleteComponentMappings(String methodDesc, String componentMappingId) throws SCException
	{
		methodDesc += ".deleteComponentMappings('" + componentMappingId + "')";
		
		if (!Utilities.isBlank(componentMappingId))
		{
			String [] subMappings = getStringList(methodDesc, "SubMappings", "SELECT MappingId FROM TestMappings WHERE WorkflowMappingId='" + componentMappingId + "'");
			
			for (int i=0; i<subMappings.length; i++)
				deleteComponentMappings(methodDesc, subMappings[i]);
			
			deleteObject(methodDesc, SCProjectsHelper.COMPONENT_MAPPING_TYPE, componentMappingId);
		}
	}
	
	SCBehaviour resolveComponentMappingToSCBehaviour(String methodDesc, String componentMappingId) throws SCException
	{
		methodDesc += ".resolveComponentMappingToSCBehaviour(" + componentMappingId + ")";
		
		String componentId = getComponentForMapping(methodDesc, componentMappingId);
		
		SCBehaviour scBehaviour = new SCBehaviour(	getComponentConnector(methodDesc, componentId),
													getComponentName(methodDesc, componentId),
													getComponentDescription(methodDesc, componentId),
													getComponentBehaviour(methodDesc, componentId),
													getComponentBehaviourDigest(methodDesc, componentId),
													getComponentWaitTime(methodDesc, componentId),
													getComponentHint(methodDesc, componentId),
													getComponentDeprecated(methodDesc, componentId));
		
		StppdbQuery query = doQuery(methodDesc, "SELECT Placeholder, MappingId FROM TestMappings WHERE WorkflowMappingId='" + componentMappingId + "'");
		
		int placeholdersCount = query.getRowCount();
		
		for (int i=0; i<placeholdersCount; i++)
			scBehaviour.addPlaceholder(query.getCell(i, 0), resolveComponentMappingToSCBehaviour(methodDesc, query.getCell(i, 1)));
		
		query.close();
		
		return scBehaviour;
	}

	
	/////	Results Databases		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	private File resultsDbId2File(String resultsDbId)
	{
		return new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projectName + "\\" + resultsDbId + (resultsDbId.indexOf(".") < 0 ? ("." + SCController.RESULTSDB_FILE_EXTENSION) : ""));
	}
	
	private int connectResultsDb(String methodDesc, SCConnection conn, String resultsDbId, boolean readOnly) throws SCException
	{
		return conn.controller.resultsDatabases.connect(methodDesc, conn, resultsDbId2File(resultsDbId), readOnly);
	}
	
	private void disconnectResultsDb(String methodDesc, SCConnection conn, int connectionId)
	{
		try
		{
			conn.controller.resultsDatabases.disconnect(methodDesc, conn, connectionId);
		}
		catch (Exception e)
		{
			conn.controller.getLogger().warning(methodDesc, "Failed to disconnect ResultsDatabase", e);
		}
	}
	
	public String createResultsDb(String methodDesc, SCConnection conn, String folderId, String name) throws SCException
	{
		Exception exc = null;
		String resultsDbId = SCProjectsHelper.RESULTSDB_TLA + SCProjectsHelper.uniqueLongId() + "." + SCController.RESULTSDB_FILE_EXTENSION;
		while (resultsDbId2File(resultsDbId).exists())
			resultsDbId = SCProjectsHelper.RESULTSDB_TLA + SCProjectsHelper.uniqueLongId() + "." + SCController.RESULTSDB_FILE_EXTENSION;
		
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setName(methodDesc, name);
			
			setObjectFolder(methodDesc, SCProjectsHelper.RESULTSDB_TYPE, resultsDbId, folderId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set name when creating new ResultsDb", exc);
		
		return resultsDbId;
	}
	
	public String getResultsDbName(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		String name = "Untitled";
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			name = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getName(methodDesc);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);

		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Name from ResultsDb", exc);

		return name;
	}
	
	public void setResultsDbName(String methodDesc, SCConnection conn, String resultsDbId, String name) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setName(methodDesc, name);
		}
		catch (Exception e){exc = e;}

		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Name for ResultsDb", exc);
	}
	
	public String getResultsDbDescription(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		String description = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			description = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getDescription(methodDesc);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);	
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Description from ResultsDb", exc);

		return description;
	}
	
	public void setResultsDbDescription(String methodDesc, SCConnection conn, String resultsDbId, String description) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);

		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setDescription(methodDesc, description);
		}
		catch (Exception e){exc = e;}

		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Description for ResultsDb", exc);
	}
	
	public void deleteResultsDbSnapshot(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, boolean alsoDeleteRuns) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).deleteSnapshot(methodDesc, snapshotId, alsoDeleteRuns);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-WaitTime in ResultsDb", exc);
	}

	
	public void deleteResultsDb(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		Exception exc = null;
		String dbPath = null;
		File dbFile = null;
		
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn);
			
			long liveRunGuid = db.getFirstLiveRun(methodDesc);
			
			if (liveRunGuid <= 0)
				dbFile = new File(dbPath = db.getDBPath());
			else
				exc = new SCException(SCProtocol.USEAGE_ERR, "Cannot delete Results Database: " + resultsDbId + " - Associated Run: " + liveRunGuid + " is running (TestController detected)");
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (dbFile != null)
		{
			// Double check there are no existing active other connections to the Results Database before we allow the delete
			conn.controller.resultsDatabases.disconnectAllIdleConnections(methodDesc, dbFile, conn);
			
			if (dbFile.exists())
			{
				if (dbFile.delete())
				{
					// Delete the Snapshot database write-ahead-log files, if any
					dbFile = new File(dbPath + "-shm");
					if (dbFile.exists())
						dbFile.delete();
					dbFile = new File(dbPath + "-wal");
					if (dbFile.exists())
						dbFile.delete();
				}
				else
					exc = new SCException(SCProtocol.ENVIRONMENT_ERR, "Failed to delete Results Database file: " + dbPath);
			}
		}
		
		if (exc == null)
		{
			// Delete all references to the results database from the Tests and ResultsDatabases tables.
			
			doUpdate(methodDesc, "UPDATE Tests SET ResultsDatabaseId = NULL WHERE ResultsDatabaseId='" + resultsDbId + "'");
			doUpdate(methodDesc, "DELETE FROM ResultsDatabases WHERE ResultsDatabaseId='" + resultsDbId + "'");
		}
		else
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to delete Results Database: " + resultsDbId, exc);
	}

	public void vacuumResultsDb(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		//File dbFile = resultsDbId2File(resultsDbId);
		Exception exc = null;
		File dbFile = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn);
			
			long liveRunGuid = db.getFirstLiveRun(methodDesc);
			
			if (liveRunGuid <= 0)
				dbFile = new File(db.getDBPath());
			else
				exc = new SCException(SCProtocol.USEAGE_ERR, "Cannot vacuum Results Database: " + resultsDbId + " - Associated Run: " + liveRunGuid + " is running (TestController detected)");
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);

		if (dbFile != null && dbFile.exists())
		{
			Connection connection = null;
			Statement statement = null;

			// Double check there are no existing active other connections to the Results Database before we allow the vacuum
			conn.controller.resultsDatabases.disconnectAllIdleConnections(methodDesc, dbFile, conn);
			
			try
			{
				Class.forName(SCProjectsHelper.JDBC);	// Initialise JDBC
				
				SQLiteConfig config = new SQLiteConfig();
				config.setPageSize(1024); 
				config.setCacheSize(2000);
				config.setReadOnly(false);
				
				connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getPath(), config.toProperties());
	
				statement = connection.createStatement();
				statement.executeUpdate("VACUUM");
				
				controller.getLogger().verbose(methodDesc, "Database VACUUM succeeded");
			}
			catch (Exception e){exc = e;}
			
			if (statement != null)
				try{statement.close();}catch(Throwable ignore){}

			if (connection != null)
				try{connection.close();}catch(Throwable ignore){}
		}
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to vacuum Results Database: " + resultsDbId, exc);

	}
	
	/////	Results Database - Snapshots		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	public String[] getResultsDbSnapshots(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		String [] snapshotIds = new String[0];
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			StppdbQuery query = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).stppdbQuery(methodDesc, "SELECT SnapshotId FROM Snapshots");
			int rowCount = query.getRowCount();
			
			ArrayList<String> tmp = new ArrayList<String>();
			
			for (int i=0; i<rowCount; i++)
				tmp.add(query.getCell(i, 0));
			
			query.close();

			snapshotIds = tmp.toArray(new String[tmp.size()]);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get SnapshotIds from ResultsDb", exc);

		return snapshotIds;
	}
	
	public int getResultsDbSnapshotsCount(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		int count = 0;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			count = new Integer(1);
			
			StppdbQuery query = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).stppdbQuery(methodDesc, "SELECT COUNT(SnapshotId) FROM Snapshots");
			count = new Integer(query.getCell(0, 0));
			query.close();
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);

		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshots-Count from ResultsDb", exc);

		return count;
	}
	
	public String getResultsDbSnapshotName(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		String name = "Untitled";
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			name = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotName(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-Name from ResultsDb", exc);
		
		return name;
	}
	
	public void setResultsDbSnapshotName(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, String name) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setSnapshotName(methodDesc, snapshotId, name);
		}
		catch (Exception e){exc = e;}
			
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-Name in ResultsDb", exc);
	}

	public String getResultsDbSnapshotDescription(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		String description = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			description = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotDescription(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}

		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-Description from ResultsDb", exc);
		
		return description;
	}
	
	public void setResultsDbSnapshotDescription(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, String description) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setSnapshotDescription(methodDesc, snapshotId, description);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);

		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-Description in ResultsDb", exc);
	}
	
	public String getResultsDbSnapshotEngineHost(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		String engineHost = "localhost";
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			engineHost = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotEngineHost(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);

		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-EngineHost from ResultsDb", exc);

		return engineHost;
	}
	
	public void setResultsDbSnapshotEngineHost(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, String engineHost) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setSnapshotEngineHost(methodDesc, snapshotId, engineHost);
		}
		catch (Exception e){exc = e;}

		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-EngineHost in ResultsDb", exc);
	}

	public int getResultsDbSnapshotEnginePort(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		int enginePort = EngineConnector.DEFAULT_LISTENER_PORT;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		try
		{
			enginePort = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotEnginePort(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);

		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-EnginePort from ResultsDb", exc);

		return enginePort;
	}
	
	public void setResultsDbSnapshotEnginePort(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, int enginePort) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setSnapshotEnginePort(methodDesc, snapshotId, enginePort);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-EnginePort in ResultsDb", exc);
	}

	public int getResultsDbSnapshotLogLevel(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		int logLevel = Logger.WARNING;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			logLevel = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotLogLevel(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-LogLevel from ResultsDb", exc);
		
		return logLevel;
	}
	
	public void setResultsDbSnapshotLogLevel(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, int logLevel) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setSnapshotLogLevel(methodDesc, snapshotId, logLevel);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-LogLevel in ResultsDb", exc);
	}

	public int getResultsDbSnapshotWaitTime(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		int waitTime = 0;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);

		try
		{
			waitTime = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotWaitTime(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-WaitTime from ResultsDb", exc);
		
		return waitTime;
	}

	public void setResultsDbSnapshotWaitTime(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId, int waitTime) throws SCException
	{
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		
		try
		{
			conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).setSnapshotWaitTime(methodDesc, snapshotId, waitTime);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to set Snapshot-WaitTime in ResultsDb", exc);
	}
	
	public String runResultsDbSnapshot(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		methodDesc += ".runResultsDbSnapshot('" + resultsDbId + "')";
		
		File file = resultsDbId2File(resultsDbId);

		if (file.exists())
			return SCProjectsHelper.runSnapshot(methodDesc, conn, file, getProjectName(), snapshotId);
		else
			throw new SCException(SCProtocol.USEAGE_ERR, SCProjectsHelper.RESULTSDB_TYPE + " '" + resultsDbId + "' not found");
	}


	/////	Results Database - Behaviours		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String getResultsDbBehaviour(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		String behaviour = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			behaviour = "" + conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviour(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour from ResultsDb", exc);
		
		return behaviour;
	}
	
	public String getResultsDbBehaviourName(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		String name = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			name = "" + conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourName(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-Name from ResultsDb", exc);
		
		return name;
	}

	public String getResultsDbBehaviourDescription(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		String description = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			description = "" + conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourDescription(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-Description from ResultsDb", exc);
		
		return description;
	}

	public int getResultsDbBehaviourSize(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		int size = -1;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			size = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourSize(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-Size from ResultsDb", exc);
		
		return size;
	}

	public int getResultsDbBehaviourHint(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		int hint = -1;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			hint = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourHint(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-Hint from ResultsDb", exc);
		
		return hint;
	}

	public int getResultsDbBehaviourDeprecated(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		int deprecated = -1;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			deprecated = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourDeprecated(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-Deprecated from ResultsDb", exc);
		
		return deprecated;
	}
	
	public int getResultsDbBehaviourWaitTime(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		int waitTime = -1;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			waitTime = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourWaitTime(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-WaitTime from ResultsDb", exc);
		
		return waitTime;
	}

	public String getResultsDbBehaviourPlaceholders(String methodDesc, SCConnection conn, String resultsDbId, String behaviourId) throws SCException
	{
		String placeholders = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			placeholders = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourPlaceholders(methodDesc, behaviourId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Behaviour-Placeholders from ResultsDb", exc);
		
		return placeholders;
	}
	
	/////	Results Database - Mappings		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String getResultsDbSnapshotMapping(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		String behaviourMappingId = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			behaviourMappingId = "" + conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getSnapshotBehaviourMappingId(methodDesc, snapshotId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot's BehaviourMappingId from ResultsDb", exc);
		
		return behaviourMappingId;
	}

	public String getResultsDbMappedBehaviour(String methodDesc, SCConnection conn, String resultsDbId, String behaviourMappingId) throws SCException
	{
		String behaviourId = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			behaviourId = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getBehaviourIdForMappingId(methodDesc, behaviourMappingId);
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Mapped BehaviourId from ResultsDb", exc);

		return behaviourId;
	}

	public String[] getResultsDbMappingPlaceholders(String methodDesc, SCConnection conn, String resultsDbId, String behaviourMappingId) throws SCException
	{
		String[] placeholderNames = new String[0];
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			StppdbQuery query = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).stppdbQuery(methodDesc, "SELECT Placeholder FROM SnapshotMappings WHERE WorkflowMappingId='" + behaviourMappingId + "'");
			placeholderNames = new String[query.getRowCount()];
			for (int i=0; i<placeholderNames.length; i++)
				placeholderNames[i] = query.getCell(i, 0);
			query.close();
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Mapping-Placeholders from ResultsDb", exc);

		return placeholderNames;
	}
	
	public String getResultsDbPlaceholderMapping(String methodDesc, SCConnection conn, String resultsDbId, String behaviourMappingId, String placeholderName) throws SCException
	{
		String placeholderBehaviourMappingId = new String();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			placeholderBehaviourMappingId = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).getPlaceholderBehaviourMappingId(methodDesc, behaviourMappingId, placeholderName);
		}
		catch (Exception e){exc = e;}		
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Placeholder-Mapping from ResultsDb", exc);
		
		return placeholderBehaviourMappingId;
	}
	

	////	Results Database - Runs		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	public String [] getResultsDbSnapshotRuns(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		ArrayList<String> runGuids = new ArrayList<String>();
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		
		try
		{
			StppdbQuery query = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).stppdbQuery(methodDesc, "SELECT RunGuid FROM Runs WHERE ParentRunId IS NULL AND SnapshotId" + (Utilities.isBlank(snapshotId) ? " IS NULL" : ("='" + snapshotId + "'")) + " ORDER BY RunGuid");
			int rowCount = query.getRowCount();
			
			for (int i=0; i<rowCount; i++)
				runGuids.add(query.getCell(i, 0));
			
			query.close();
		}
		catch (Exception e){exc = e;}
		
		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-Runs from ResultsDb", exc);

		return runGuids.toArray(new String[runGuids.size()]);
	}
	
	public int getResultsDbSnapshotRunsCount(String methodDesc, SCConnection conn, String resultsDbId, String snapshotId) throws SCException
	{
		int runsCount = 0;
		Exception exc = null;
		int resultsDbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);

		try
		{
			StppdbQuery query = conn.controller.resultsDatabases.getResultsDatabase(resultsDbConn).stppdbQuery(methodDesc, "SELECT COUNT(RunId) FROM Runs WHERE ParentRunId IS NULL AND SnapshotId" + (Utilities.isBlank(snapshotId) ? " IS NULL" : ("='" + snapshotId + "'")));
			runsCount = Integer.parseInt(query.getCell(0, 0));
			query.close();
		}
		catch (Exception e){exc = e;}

		disconnectResultsDb(methodDesc, conn, resultsDbConn);
		
		if (exc != null)
			throw exc instanceof SCException ? (SCException)exc : new SCException(SCProtocol.INTERNAL_ERR, "Failed to get Snapshot-RunsCount from ResultsDb", exc);

		return runsCount;
	}
	
	public String [] getRuns(String methodDesc, SCConnection conn, String resultsDbId, boolean sort) throws SCException
	{
		methodDesc += ".getRuns('" + resultsDbId + "', Sort=" + sort + ")";
		SCException exc = null;
		ArrayList<String> runGuids = new ArrayList<String>();

		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);
		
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
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to get RunGuids from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		String [] runs = (sort ? Utilities.sortAlphabetically(runGuids) : runGuids).toArray(new String[0]);
		
		controller.logStringArray(methodDesc, Logger.INFO, "RunGuids", runs);
		
		return runs;
	}
 	
	public int getRunsCount(String methodDesc, SCConnection conn, String resultsDbId) throws SCException
	{
		methodDesc += ".getRunsCount('" + resultsDbId + "')";
		SCException exc = null;
		int runCount = 0;
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		try
		{
			
			StppdbQuery query = db.stppdbQuery(methodDesc, "SELECT COUNT(RunId) FROM Runs WHERE ParentRunId IS NULL");
			runCount = Integer.parseInt(query.getCell(0, 0));
			query.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to count root Runs in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;

		return runCount;
	}
	
	public String [] getChildRuns(String methodDesc, SCConnection conn, String resultsDbId, String parentRunGuid) throws SCException
	{
		methodDesc += ".getChildRuns('" + resultsDbId + ", '" + parentRunGuid + "')";
		SCException exc = null;
		String [] runGuids = new String[0];
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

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
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to get child RunGuids from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		controller.logStringArray(methodDesc, Logger.INFO, "ChildRuns", runGuids);
		
		return runGuids;
	}

	public int getChildRunsCount(String methodDesc, SCConnection conn, String resultsDbId, String parentRunGuid) throws SCException
	{
		methodDesc += ".getChildRunsCount('" + resultsDbId + "', '" + parentRunGuid + "')";
		SCException exc = null;
		int runsCount = 0;
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		try
		{
			StppdbQuery query = db.stppdbQuery(methodDesc, "SELECT COUNT(childRuns.RunGuid) FROM Runs AS childRuns JOIN Runs AS parentRun ON childRuns.ParentRunId=parentRun.RunId WHERE parentRun.RunGuid=" + parentRunGuid);
			runsCount = Integer.parseInt(query.getCell(0, 0));
			query.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Failed to get child runs count from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);

		if (exc != null)
			throw exc;
		
		controller.getLogger().log(methodDesc, "RunCount:[" + runsCount + "]");
		
		return runsCount;
	}
	
	public String getRunName(String methodDesc, SCConnection conn, String resultsDbId, String runGuid) throws SCException
	{
		methodDesc += ".getRunName('" + resultsDbId + "', '" + runGuid + "')";
		SCException exc = null;
		String name = null;
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		try
		{
			StppdbQuery runName = db.stppdbQuery(methodDesc, "SELECT Name FROM Runs WHERE RunGuid=" + runGuid);
			
			if (runName.getRowCount() > 0)
				name = runName.getCell(0, 0);
			else
				exc = new SCException(SCProtocol.USEAGE_ERR, SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] not found in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'");
			
			runName.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Get name for " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to get Run Name from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		controller.logString(methodDesc, Logger.INFO, "RunName", name);
		
		return name;
	}
	
	public void setRunName(String methodDesc, SCConnection conn, String resultsDbId, String runGuid, String name) throws SCException
	{
		methodDesc += ".setRunName('" + resultsDbId + "', '" + runGuid + "')";		
		SCException exc = null;
		String escName = SCController.escapeSingleQuotes(name);
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);
	
		try
		{
			db.stppdbUpdate(methodDesc, "UPDATE Runs SET Name='" + escName + "' WHERE RunGuid=" + runGuid);
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Rename " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to rename Run in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}

		disconnectResultsDb(methodDesc, conn, dbConn);
			
		if (exc != null)
			throw exc;
		
		controller.getLogger().log(methodDesc, "Run name changed to '" + name + "'");
	}

	public String getRunDescription(String methodDesc, SCConnection conn, String resultsDbId, String runGuid) throws SCException
	{
		methodDesc += ".getRunDescription('" + resultsDbId + "', '" + runGuid + "')";
		SCException exc = null;
		String description = null;

		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		try
		{
			StppdbQuery runName = db.stppdbQuery(methodDesc, "SELECT RunLabel FROM Runs WHERE RunGuid=" + runGuid);
			
			if (runName.getRowCount() > 0)
				description = runName.getCell(0, 0);
			else
				exc = new SCException(SCProtocol.USEAGE_ERR, SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] not found in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'");
			
			runName.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Get description for " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to get RunLabel from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		controller.logString(methodDesc, Logger.INFO, "RunDescription", description);
		
		return description;
	}
	
	public void setRunDescription(String methodDesc, SCConnection conn, String resultsDbId, String runGuid, String description) throws SCException
	{
		methodDesc += ".setRunDescription('" + resultsDbId + "', '" + runGuid + "')";
		SCException exc = null;
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		String escDesc = SCController.escapeSingleQuotes(description);
		
		try
		{
			db.stppdbUpdate(methodDesc, "UPDATE Runs SET RunLabel='" + escDesc + "' WHERE RunGuid=" + runGuid);
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Set description for " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to set RunLabel in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}
	
		disconnectResultsDb(methodDesc, conn, dbConn);

		if (exc != null)
			throw exc;
		
		controller.getLogger().log(methodDesc, "Run description changed to '" + description + "'");
	}
	
	public String getRunParent(String methodDesc, SCConnection conn, String resultsDbId, String runGuid) throws SCException
	{
		methodDesc += ".getRunParent('" + resultsDbId + "', '" + runGuid + "')";
		SCException exc = null;
		String parentRunGuid = "";
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		try
		{
			StppdbQuery exists = db.stppdbQuery(methodDesc, "SELECT RunGuid FROM Runs WHERE RunGuid=" + runGuid);
			
			if (exists.getRowCount() == 0)
				exc = new SCException(SCProtocol.USEAGE_ERR, SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] not found in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'");
			else
			{
				StppdbQuery parent = db.stppdbQuery(methodDesc, "SELECT RunGuid FROM Runs WHERE RunId = (SELECT ParentRunId FROM Runs WHERE RunGuid=" + runGuid + ")");
				
				if (parent.getRowCount() > 0)
					parentRunGuid = parent.getCell(0, 0);
				
				parent.close();
			}
			
			exists.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Get parent " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to get parent RunGuid from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}

		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		controller.logString(methodDesc, Logger.INFO, "ParentRunGuid", parentRunGuid);
		
		return parentRunGuid;
	}
	
	public String getRunSnapshot(String methodDesc, SCConnection conn, String resultsDbId, String runGuid) throws SCException
	{
		methodDesc += ".getRunSnapshot('" + resultsDbId + "', '" + runGuid + "')";
		SCException exc = null;
		String snapshotId = "";
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, true);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);

		try
		{
			StppdbQuery snapshot = db.stppdbQuery(methodDesc, "SELECT SnapshotId FROM Runs WHERE RunGuid=" + runGuid);
			
			if (snapshot.getRowCount() > 0)
			{
				snapshotId = snapshot.getCell(0, 0);
				if (snapshotId == null)
					snapshotId = "";
			}
			else
				exc = new SCException(SCProtocol.USEAGE_ERR, SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] not found in " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'");
			
			snapshot.close();
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Get Snapshot for " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to get SnapshotId from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);
		}

		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		controller.logString(methodDesc, Logger.INFO, "SnapshotId", snapshotId);
		
		return snapshotId;
	}
		
	
	public void deleteRun(String methodDesc, SCConnection conn, String resultsDbId, String runGuid) throws SCException
	{
		methodDesc += ".deleteRun('" + resultsDbId + "', '" + runGuid + "')";
		SCException exc = null;
		
		int dbConn = connectResultsDb(methodDesc, conn, resultsDbId, false);
		FileSTPPDB db = conn.controller.resultsDatabases.getResultsDatabase(dbConn);
		
		try
		{
			db.deleteRun(methodDesc, Long.parseLong(runGuid));
		}
		catch (Exception e)
		{
			exc = new SCException(SCProtocol.INTERNAL_ERR, "Delete " + SCProjectsHelper.RUN_TYPE + ":[" + runGuid + "] Failed - Failed to delete Run from " + SCProjectsHelper.RESULTSDB_TYPE + " '" + db.getDBPath() + "'", e);  
		}
		
		disconnectResultsDb(methodDesc, conn, dbConn);
		
		if (exc != null)
			throw exc;
		
		controller.getLogger().log(methodDesc, "Run deleted");
	}
	
	
	
	////	Folders		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	public String createFolder(String methodDesc, String folderType, String parentFolderId, String name) throws SCException
	{
		methodDesc += ".create" + folderType + "('" + name + "')";
		
		if (getFolder(methodDesc, folderType, parentFolderId, name, false) != null)
		{
			String inParentFolderDesc = parentFolderId == null || parentFolderId.equals("") ? "" : (" in " + folderType + " " + parentFolderId + ",");
			throw new SCException(SCProtocol.USEAGE_ERR, "There is already a " + folderType + " with the name '" + name + "'" + inParentFolderDesc + " in " + SCProjectsHelper.PROJECT_TYPE + " '" + getJdbcId() + "'");
		}
		
		return getFolder(methodDesc, folderType, parentFolderId, name, true); 
	}
	
	public void deleteFolder(String methodDesc, SCConnection conn, String folderType, String folderId, boolean recurse, boolean applyToObjects) throws SCException
	{
		if (recurse)
		{
			String [] kids = getFolders(methodDesc, folderType, folderId);
			
			for (int i=0; i<kids.length; i++)
				deleteFolder(methodDesc, conn, folderType, kids[i], recurse, applyToObjects);
		}
		
		if (applyToObjects)
		{
			String [] contents = getFolderObjects(methodDesc, SCProjectsHelper.getObjectType(folderType), folderId);
			
			for (int i=0; i<contents.length; i++)
			{
				if (folderType.equalsIgnoreCase(SCProjectsHelper.TESTS_FOLDER_TYPE))
					deleteTest(methodDesc, conn, contents[i]);
				else if (folderType.equalsIgnoreCase(SCProjectsHelper.RESULTSDBS_FOLDER_TYPE))
					deleteResultsDb(methodDesc, conn, contents[i]);
				else if (folderType.equalsIgnoreCase(SCProjectsHelper.COMPONENTS_FOLDER_TYPE))
					deleteComponent(methodDesc, contents[i]);
			}
		}
		
		deleteObject(methodDesc + ".delete" + folderType + "('" + folderId + "')", folderType, folderId);
	}

	public String [] getFolders(String methodDesc, String folderType, String folderId) throws SCException
	{
		boolean root = folderId == null || folderId.equals("");
		String foldersTable = SCProjectsHelper.tableNames.get(folderType); 
		
		return getStringList(methodDesc + ".get" + folderType + "Folders", foldersTable, "SELECT FolderId FROM " + foldersTable + " WHERE ParentFolderId" + (root ? " IS NULL" : ("='" + folderId + "'")));
	}
	
	public int getFoldersCount(String methodDesc, String folderType, String folderId) throws SCException
	{
		methodDesc += ".get" + folderType + "sCount";
		int foldersCount = 0;
		boolean root = folderId == null || folderId.equals("");
		String foldersTable = SCProjectsHelper.tableNames.get(folderType);

		String sql = "SELECT COUNT(FolderId) FROM " + foldersTable + " WHERE ParentFolderId" + (root ? " IS NULL" : ("='" + folderId + "'"));
		foldersCount = Integer.valueOf(singleCellQuery(methodDesc, sql, folderType + "sCount")).intValue();

		return foldersCount;
	}
	
	public String getFolderName(String methodDesc, String folderType, String folderId) throws SCException
	{
		return getObjectName(methodDesc, folderType, folderId);
	}
	
	public void setFolderName(String methodDesc, String folderType, String folderId, String name) throws SCException
	{
		setObjectName(methodDesc, folderType, folderId, name);
	}
	
	public String getFolderDescription(String methodDesc, String folderType, String folderId) throws SCException
	{
		return getObjectDescription(methodDesc, folderType, folderId);
	}
	
	public void setFolderDescription(String methodDesc, String folderType, String folderId, String description) throws SCException
	{
		setObjectDescription(methodDesc, folderType, folderId, description);
	}

	public String getFolderParent(String methodDesc, String folderType, String folderId)
	{
		try
		{
			return singleCellQuery(methodDesc, "SELECT ParentFolderId FROM " + SCProjectsHelper.tableNames.get(folderType) + " WHERE FolderId='" + folderId + "'", "ParentFolderId");
		}
		catch (Exception e)
		{
			return "";
		}
	}
	
	public void setFolderParent(String methodDesc, String folderType, String folderId, String parentFolderId) throws SCException
	{
		doUpdate(methodDesc, "UPDATE " + SCProjectsHelper.tableNames.get(folderType) + " SET ParentFolderId = " + (parentFolderId == null || parentFolderId.equals("") ? "NULL" : ("'" + parentFolderId + "'")) + " WHERE FolderId='" + folderId + "'");
	}

	private String getFolder(String methodDesc, String folderType, String parentFolderId, String name, boolean create) throws SCException
	{
		methodDesc += ".getFolder('" + name + "', ParentId=" + parentFolderId + " Create=" + create + ")";
		
		name = SCController.escapeSingleQuotes(name);
		
		String createSql = null;
		String foldersTable = SCProjectsHelper.tableNames.get(folderType);
		
		boolean root = parentFolderId == null || parentFolderId.equals("");
		
		if (create)
			createSql = "INSERT INTO " + foldersTable + "(FolderId, ParentFolderId, Name) VALUES ('" + getUniqueId(methodDesc, folderType) + "', " + (root ? "NULL" : ("'" + parentFolderId + "'")) + ", '" + name + "')";

		String folderId = getId(	methodDesc,
									createSql,
									"SELECT FolderId FROM " + foldersTable + " WHERE Name='" + name + "' AND ParentFolderId" + (root ? " IS NULL" : ("='" + parentFolderId + "'")),
									"FolderId");
		
		controller.logString(methodDesc, Logger.INFO, "FolderId", folderId);
		
		return folderId;
	}
	
	private String folderClause(String methodDesc, String folderId)
	{
		return " WHERE FolderId" + (Utilities.isBlank(folderId) ? " IS NULL" : ("='" + folderId + "'"));
	}
	
	public String [] getFolderObjects(String methodDesc, String objectType, String folderId) throws SCException
	{
		String objectsTable = SCProjectsHelper.tableNames.get(objectType);
		String objectIdField = SCProjectsHelper.idFieldNames.get(objectType);
		
		if (objectType.equals(SCProjectsHelper.RESULTSDB_TYPE))
		{
			// Things are a bit different for Results-Folders as opposed to Tests-Folders or Components-Folders.
			//
			// Test and Components exist purely as records in their respective tables, whereas Results Databases exist primarily as files.
			
			ArrayList<String> results = new ArrayList<String>();

			String projectFolder = controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + "\\" + projectName;
			File prjFldr = new File(projectFolder);
			
	    	if (prjFldr.exists())
	    	{
				if (Utilities.isBlank(folderId))
				{
					// Root folder - return all results database files in the real Project directory, minus any referenced by any of the Project's (virtual) Folders.
					
					ArrayList<String> enfoldered = new ArrayList<String>();
					String []  resultsInDatabase = getStringList(methodDesc, "ResultsDatabases", "SELECT DISTINCT " + objectIdField + " FROM " + objectsTable + " WHERE FolderId IS NOT NULL AND FolderId != ''");
					
					for (int i=0; i<resultsInDatabase.length; i++)
						if (resultsDbId2File(resultsInDatabase[i]).exists())
							enfoldered.add(resultsInDatabase[i]);
					
					String [] extensions = new String[]{SCController.TEST_STPPDB_FILE_EXTENSION, SCController.SNAPSHOT_FILE_EXTENSION, SCController.RESULTSDB_FILE_EXTENSION};
					String [] resultsInFolder;
					for (int i=0; i<extensions.length; i++)
					{
			    		resultsInFolder = prjFldr.list(new FileExtensionFilter(extensions[i]));
			    		
			    		for (int j=0; j<resultsInFolder.length; j++)
			    			if (!enfoldered.contains(resultsInFolder[j]))
				    			if (!results.contains(resultsInFolder[j]))
				    				results.add(resultsInFolder[j]);
					}
				}
				else
				{
					// Non-root folder - return all from the Project's (virtual) folder, minus any which don't have a matching file in the real Project directory.
					
					String []  resultsInDatabase = getStringList(methodDesc, "ResultsDatabases", "SELECT " + objectIdField + " FROM " + objectsTable + " WHERE FolderId='" + folderId + "'");
					
					for (int i=0; i<resultsInDatabase.length; i++)
						if (new File(projectFolder + "\\" + resultsInDatabase[i]).exists())
							results.add(resultsInDatabase[i]);
				}
	    	}
			
			return results.toArray(new String[results.size()]);
		}
		else
			return getStringList(methodDesc, objectsTable, "SELECT " + objectIdField + " FROM " + objectsTable + folderClause(methodDesc, folderId));
	}

	public int getFolderObjectsCount(String methodDesc, String objectType, String folderId) throws SCException
	{
		if (objectType.equals(SCProjectsHelper.RESULTSDB_TYPE))
		{
			return getFolderObjects(methodDesc, objectType, folderId).length;
		}
		else
		{
			String objectsTable = SCProjectsHelper.tableNames.get(objectType);
			String objectIdField = SCProjectsHelper.idFieldNames.get(objectType);
			
			return Integer.valueOf(singleCellQuery(methodDesc, "SELECT COUNT(" + objectIdField + ") FROM " + objectsTable + folderClause(methodDesc, folderId), objectType + "sCount")).intValue();
		}
	}
	
	public String getObjectFolder(String methodDesc, String objectType, String objectId)
	{
		try
		{
			String objectsTable = SCProjectsHelper.tableNames.get(objectType);
			String objectIdField = SCProjectsHelper.idFieldNames.get(objectType);

			return singleCellQuery(methodDesc, "SELECT FolderId FROM " + objectsTable + " WHERE " + objectIdField + "='" + objectId + "'", "FolderId");
		}
		catch (Exception e)
		{
			return "";
		}
	}
	
	public void setObjectFolder(String methodDesc, String objectType, String objectId, String folderId) throws SCException
	{
		String objectsTable = SCProjectsHelper.tableNames.get(objectType);
		String objectIdField = SCProjectsHelper.idFieldNames.get(objectType);

		String oldFolderId = singleCellQuery(methodDesc, "SELECT FolderId FROM " + objectsTable + " WHERE " + objectIdField + "='" + objectId + "'", "FolderId");
		
		boolean doit = false;

		if (Utilities.isBlank(folderId))
			doit = !Utilities.isBlank(oldFolderId);
		else
			doit = oldFolderId == null || !oldFolderId.equals(folderId);
			
		if (doit)
		{
			if (objectType.equals(SCProjectsHelper.RESULTSDB_TYPE))
			{
				// The ONLY purpose of the ResultsDatabases table is to keep track of the virtual folders for the ResultsDatabases.
				// If there is no record in the ResultsDatabases table for a particular ResultsDatabase, that just means that Results Database
				// lives at the root of the Results-Folders tree.
				
				doUpdate(methodDesc, "DELETE FROM " + objectsTable + " WHERE " + objectIdField + "='" + objectId + "'");
				
				if (!Utilities.isBlank(folderId))
					doUpdate(methodDesc, "INSERT INTO " + objectsTable + " (" + objectIdField + ", FolderId) VALUES ('" + objectId + "', " + (folderId == null || folderId.equals("") ? "NULL" : ("'" + folderId + "'")) + ")");
			}
			else
				doUpdate(methodDesc, "UPDATE " + objectsTable + " SET FolderId = " + (folderId == null || folderId.equals("") ? "NULL" : ("'" + folderId + "'")) + " WHERE " + objectIdField + "='" + objectId + "'");
		}
	}

	
	////	Project-Connection Management		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	private synchronized Connection connect(String callingMethodDesc, boolean readOnly) throws SCException
	{
		String methodDesc = callingMethodDesc + ".connect";
		
		Connection connection;
		
		String connectionId = getJdbcId() + (readOnly ? "_READONLY" : "");
		
		ProjectDBConnectionManager connectionCount = SCProjectsHelper.id2ConnectionCount.get(connectionId);
		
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
					Class.forName(SCProjectsHelper.JDBC);	// Initialise JDBC
					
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
					
					SCProjectsHelper.id2ConnectionCount.put(connectionId, new ProjectDBConnectionManager(methodDesc, connection, connectionId));
					SCProjectsHelper.connection2Id.put(connection, connectionId);
				}
				else
					throw new SCException(SCProtocol.ENVIRONMENT_ERR, (readOnly ? "No such " : "Cannot create ") + SCProjectsHelper.PROJECT_TYPE + " folder '" + file.getPath() + "'");
			}
			catch (ClassNotFoundException e)
			{
				throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Cannot initialise " + SCProjectsHelper.JDBC, e);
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

		String connectionId = SCProjectsHelper.connection2Id.get(connection);
		if (connectionId != null)
		{
			ProjectDBConnectionManager connectionCount = SCProjectsHelper.id2ConnectionCount.get(connectionId);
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
		String connectionId = SCProjectsHelper.connection2Id.get(connectionCount.connection);

		if (connectionId != null)
			SCProjectsHelper.id2ConnectionCount.remove(connectionId);
		SCProjectsHelper.connection2Id.remove(connectionCount.connection);
		
		closeDBConnection(methodDesc, connectionCount.connection, connectionCount.vacuumOnClose);
	}
	
	public static synchronized void disconnectAll(String methodDesc, String projectOSFilePath, boolean force) throws SCException
	{
		methodDesc += ".disconnectAll" + (force?"":"Idle") + "ProjectDBConnections";
		
		Enumeration<String> ids = SCProjectsHelper.id2ConnectionCount.keys();
		while (ids.hasMoreElements())
		{
			String id = ids.nextElement();
			
			if (id.indexOf(projectOSFilePath) >= 0)
			{
				ProjectDBConnectionManager cc = SCProjectsHelper.id2ConnectionCount.get(id);
				
				if (force || cc.count == 0)
				{
					try
					{
						cc.connection.close();
					}
					catch (Throwable t)
					{
						throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " closing " + (cc.count == 0 ? "idle" : "active") + " Project Database Connection to Project-Database:[" + projectOSFilePath + "]", t);
					}
				}
				else
					throw new SCException(SCProtocol.USEAGE_ERR, "Active Project database connection(s) detected - " + cc.count + " other Controller connection" + (cc.count>1?"s":"") + " currently " + (cc.count>1?"have":"has") + " an active connection to Project-Database:[" + projectOSFilePath + "]");
			}
		}
	}
	
	public static synchronized void disconnectAll(String methodDesc, boolean force) throws SCException
	{
		methodDesc += ".disconnectAll" + (force?"":"Idle") + "ProjectDBConnections";
		
		Enumeration<String> ids = SCProjectsHelper.id2ConnectionCount.keys();
		while (ids.hasMoreElements())
			disconnectAll(methodDesc, ids.nextElement(), force);
	}

	private void closeDBConnection(String methodDesc, Connection connection, boolean vacuum)
	{
		if (isDBConnected(connection))
		{
			try
			{
				if (vacuum && !connection.isReadOnly())
				{
					// Actually, let's not. Vacuuming is too expensive to hide.
					//Statement statement = connection.createStatement();
					//statement.executeUpdate("VACUUM");
					//connection.commit();
				}
			}
			catch (Throwable ignore){}
			
			try
			{
				connection.close();
				
				controller.logger.verbose(methodDesc, "Project Database Connection Closed");
			}
			catch (Throwable t)
			{
				controller.logger.warning(methodDesc, "Unexpected " + t.getClass().getSimpleName() + " closing Project Database Connection", t);
			}
		}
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
			String postfix = "??";
			try
			{
				postfix = connection.isReadOnly() ? "RO" : "RW";
			}
			catch (SQLException ignore){}
			
			Thread projectConnection = new Thread(SCProjectsHelper.threadGroup, this);
			projectConnection.setName("SCProjectConnection:" + connection.hashCode() + "_" + postfix);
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
	
	private String getJdbcId()
	{
		return "jdbc:sqlite:" + getProjectOSFilePath();
	}

	
	
	////	General-Purpose and Utility		///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

	public static String getDigest(String input) throws SCException
	{
		try
		{
			return Utilities.getDigest(input);
			//MessageDigest md = MessageDigest.getInstance("SHA");
			//md.update(input.getBytes());
			//return HexData.byteArrayToHexString(md.digest());
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to create digest.", e);
		}
	}
	
	public static String getDigest(byte [] input) throws SCException
	{
		try
		{
			return Utilities.getDigest(input);
			//MessageDigest md = MessageDigest.getInstance("SHA");
			//md.update(input);
			//return HexData.byteArrayToHexString(md.digest());
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to create digest.", e);
		}
	}

	private synchronized String getId(String methodDesc, String createSQL, String getSQL, String getField) throws SCException
	{
		methodDesc += ".getId";
		
		String result = null;
		
		SCException exc = null;
		Statement statement = null;
		ResultSet resultSet = null;
		
		boolean readOnly = createSQL == null || createSQL.trim().equals("");
		
		Connection connection = connect(methodDesc, readOnly);
		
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
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " getting " + getField, t);
			result = null;
		}
		
		if (resultSet != null)
			try{resultSet.close();}catch (Throwable ignore){}
		
		if (statement != null)
			try{statement.close();}catch (Throwable ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
		else
			controller.logString(methodDesc, Logger.DEBUG, "ObjectId", result);
		
		return result;
	}
	
	private String getUniqueId(String methodDesc, String objectType) throws SCException
	{
		methodDesc += ".getUnique" + objectType + "Id";
		
		String table = SCProjectsHelper.tableNames.get(objectType);
		String field = SCProjectsHelper.idFieldNames.get(objectType);
		
		String id = SCProjectsHelper.prefixes.get(objectType) + SCProjectsHelper.uniqueLongId();
		
		while (getId(methodDesc, null, "SELECT " + field + " FROM " + table + " WHERE " + field + "='" + id + "'", field) != null)
			id = SCProjectsHelper.prefixes.get(objectType) + SCProjectsHelper.uniqueLongId();
		
		controller.logString(methodDesc, Logger.DEBUG, "Unique" + field, id);
		 
		return id;
	}
	
	private synchronized String getUniqueObjectName(String methodDesc, String base, String objectTypeName, String sql, boolean useBrackets) throws SCException
	{
		String uniqueName = null;
		
		// Get all the existing names into an ArrayList
		StppdbQuery usedNamesQuery = doQuery(methodDesc, sql);
		ArrayList<String> usedNames = new ArrayList<String>();
		int usedNamesCount = usedNamesQuery.getRowCount();
		for (int i=0; i<usedNamesCount; i++)
			usedNames.add(usedNamesQuery.getCell(i, 0));
		usedNamesQuery.close();

		// Then generate names until we find one not in the ArrayList.
		int nameIndex = 0;
		if (base == null)
		{
			nameIndex = 1;
			base = objectTypeName;
			if (useBrackets)
				uniqueName = base + " (" + nameIndex + ")";
			else
				uniqueName = base + "#" + nameIndex;
		}
		else
			uniqueName = base;

		while (usedNames.contains(uniqueName))
			if (useBrackets)
				uniqueName = base + " (" + ++nameIndex + ")";
			else
				uniqueName = base + "#" + ++nameIndex;

		return uniqueName;
	}
	
	private String getObjectName(String methodDesc, String objectType, String objectId) throws SCException
	{
		String name = null;
		
		methodDesc += ".get" + objectType + "Name('" + objectId + "')";
		
		String table = SCProjectsHelper.tableNames.get(objectType);
		String field = SCProjectsHelper.idFieldNames.get(objectType);
		
		name = singleCellQuery(methodDesc, "SELECT Name FROM " + table + " WHERE " + field + "='" + objectId + "'", field, objectType, objectId);
		
		controller.logString(methodDesc, Logger.INFO, objectType + "Name", name);

		return name;
	}

	private void setObjectName(String methodDesc, String objectType, String objectId, String name) throws SCException
	{
		methodDesc += ".set" + objectType + "Name('" + objectId + "', '" + name + "')";
		
		if (!name.equals(getObjectName(methodDesc, objectType, objectId)))
		{
			String table = SCProjectsHelper.tableNames.get(objectType);
			String field = SCProjectsHelper.idFieldNames.get(objectType);

			doUpdate(methodDesc, "UPDATE " + table + " SET Name='" + SCController.escapeSingleQuotes(name) + "' WHERE " + field + "='" + objectId + "'");
		}
		
		controller.getLogger().log(methodDesc, objectType + " name changed to '" + name + "'");
	}
	
	private String getObjectDescription(String methodDesc, String objectType, String objectId) throws SCException
	{
		String description = null;
		
		methodDesc += ".get" + objectType + "Description('" + objectId + "')";
				
		String table = SCProjectsHelper.tableNames.get(objectType);
		String field = SCProjectsHelper.idFieldNames.get(objectType);
		
		description = singleCellQuery(methodDesc, "SELECT Description FROM " + table + " WHERE " + field + "='" + objectId + "'", field, objectType, objectId);
		
		controller.logString(methodDesc, Logger.INFO, objectType + "Description", description);
		
		return description;
	}
	
	private void setObjectDescription(String methodDesc, String objectType, String objectId, String description) throws SCException
	{
		methodDesc += ".set" + objectType + "Description('" + objectId + "')";
				
		if (!description.equals(getObjectDescription(methodDesc, objectType, objectId)))
		{
			String table = SCProjectsHelper.tableNames.get(objectType);
			String field = SCProjectsHelper.idFieldNames.get(objectType);

			doUpdate(methodDesc, "UPDATE " + table + " SET Description='" + SCController.escapeSingleQuotes(description) + "' WHERE " + field + "='" + objectId + "'");
		}
		
		controller.getLogger().log(methodDesc, objectType + " description changed to '" + description + "'");
	}
	
	private int getObjectCount(String methodDesc, String objectType) throws SCException
	{
		methodDesc += ".get" + objectType + "Count";

		String typeClause = "";
		
		String table = SCProjectsHelper.tableNames.get(objectType);
		String field = SCProjectsHelper.idFieldNames.get(objectType);
		
		if (objectType.equals(SCProjectsHelper.WORKFLOW_TYPE))
			typeClause = " WHERE Placeholders IS NOT NULL AND Placeholders!=''";
		else if (objectType.equals(SCProjectsHelper.SCENARIO_TYPE))
			typeClause = " WHERE Placeholders IS NULL OR Placeholders=''";

		return Integer.valueOf(singleCellQuery(methodDesc, "SELECT COUNT(" + field + ") FROM " + table + typeClause, objectType + "Count")).intValue();
	}
	
	private void deleteObject(String methodDesc, String objectType, String objectId) throws SCException
	{
		String table = SCProjectsHelper.tableNames.get(objectType);
		String field = SCProjectsHelper.idFieldNames.get(objectType);
		
		doUpdate(methodDesc, "DELETE FROM " + table + " WHERE " + field + "='" + objectId + "'", true);
		
		controller.getLogger().log(methodDesc, objectType + ":['" + objectId + "'] deleted");
	}

	private void objectAlreadyExists(String type, String name) throws SCException
	{
		throw new SCException(SCProtocol.USEAGE_ERR, "There is already a " + type + " with the name '" + name + "' in " + SCProjectsHelper.PROJECT_TYPE + " '" + getJdbcId() + "'");
	}

	private void objectNotFound(String type, String id) throws SCException
	{
		throw new SCException(SCProtocol.USEAGE_ERR, type + " '" + id + "' not found in " + SCProjectsHelper.PROJECT_TYPE + " '" + getJdbcId() + "'");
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
		
		query.close();
		
		controller.logStringArray(methodDesc, Logger.INFO, listName, items);

		return items;
	}

	private ArrayList<String> getStringArrayList(String methodDesc, String listName, String sql) throws SCException
	{
		ArrayList<String> items = new ArrayList<String>();
		String [] arrayItems = getStringList(methodDesc, listName, sql);
		
		for (int i=0; i<arrayItems.length; i++)
			items.add(arrayItems[i]);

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
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " performing Project database query", t);
		}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
		else if (controller.getLogger().getLogLevel() >= Logger.VERBOSE)
			controller.getLogger().verbose(methodDesc, "Performed Database Query:[" + sql + "]");

		return query;
	}
	
	private synchronized void doUpdate(String methodDesc, String sql) throws SCException
	{
		doUpdate(methodDesc, sql, false);
	}
	
	public synchronized void doUpdate(String methodDesc, String sql, boolean deletion) throws SCException
	{
		Statement statement = null;
		SCException exc = null;

		Connection connection = connect(methodDesc, false);			

		try
		{
			statement = connection.createStatement();
			
			statement.executeUpdate(sql);
			
			if (deletion)	// Delete operations are noted, so when we close the database we know whether or not to vacuum it.
			{
				String connectionId = SCProjectsHelper.connection2Id.get(connection); // getJdbcId();
				if (connectionId != null)
				{
					ProjectDBConnectionManager connectionCount = SCProjectsHelper.id2ConnectionCount.get(connectionId);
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
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " performing Project database update", t);
		}
		
		if (statement != null)
			try{statement.close();}catch(Throwable ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc != null)
			throw exc;
	}
	
	public synchronized void vacuum(String methodDesc) throws SCException
	{
		Statement statement = null;
		SCException exc = null;

		Connection connection = connect(methodDesc, false);			

		try
		{
			statement = connection.createStatement();
			statement.executeUpdate("VACUUM");
		}
		catch (SQLException e)
		{
			exc = new SCException(SCProtocol.USEAGE_ERR, "Database VACUUM failed", e);
		}
		catch (Throwable t)
		{
			exc = t instanceof SCException ? (SCException)t : new SCException(SCProtocol.INTERNAL_ERR, "Unexpected " + t.getClass().getSimpleName() + " vacuuming Project database", t);
		}
		
		if (statement != null)
			try{statement.close();}catch(Throwable ignore){}
		
		disconnect(methodDesc, connection);
		
		if (exc == null)
			controller.getLogger().verbose(methodDesc, "Database VACUUM succeeded");
		else
			throw exc;
	}
	
    public boolean isLegacy(String methodDesc)
    {
    	boolean legacy = false;
    	
    	try
    	{
    		doQuery(methodDesc, "SELECT COUNT(Id) FROM Snapshots");
    		legacy = true;
    	}
    	catch (SCException e)
    	{
    		e.printStackTrace();
    	}
    	
    	return legacy;
    }
}
