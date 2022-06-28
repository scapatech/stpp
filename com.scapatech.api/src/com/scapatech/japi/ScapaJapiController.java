package com.scapatech.japi;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class ScapaJapiController
{
	int id;
	ScapaJapi api;
	String host = null;
	int port = 0;
	
	public ScapaJapiController(ScapaJapi api)
	{
		this.api = api;
	}
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}
	
	public String getHost()
	{
		return host;
	}
	
	public int getPort()
	{
		return port;
	}
	
	public int connect(String host, int port) throws ScapaJapiException
	{
		int rtn = jniControllerConnect(host, port);
		if (rtn == 0)
		{
			this.host = host;
			this.port = port;
		}
		return rtn;
	}
	private native int jniControllerConnect(String host, int port) throws ScapaJapiException;
	
	
	public int ping() throws ScapaJapiException
	{
		return jniControllerPing();
	}
	private native int jniControllerPing() throws ScapaJapiException;

	
	public int disconnect() throws ScapaJapiException
	{
		host = null;
		port = 0;
		
		return jniControllerDisconnect();
	}
	private native int jniControllerDisconnect() throws ScapaJapiException;
	
	
	public String validateEngineDistribution(String engineDistribution) throws ScapaJapiException
	{
		return jniControllerValidateEngineDistribution(engineDistribution);
	}
	private native String jniControllerValidateEngineDistribution(String engineDistribution) throws ScapaJapiException;
	
	
	public int setLogLevel(int logLevel) throws ScapaJapiException
	{
		return jniControllerSetLogLevel(logLevel);
	}
	private native int jniControllerSetLogLevel(int logLevel) throws ScapaJapiException;
	
	
	public int getLogLevel() throws ScapaJapiException
	{
		return jniControllerGetLogLevel();
	}
	private native int jniControllerGetLogLevel() throws ScapaJapiException;
	
	
	public int log(String msg, int type)
	{
		return jniControllerLog(msg, type);
	}
	private native int jniControllerLog(String msg, int type);
	
	public boolean isLocal() throws ScapaJapiException
	{
		return jniControllerIsLocal() > 0;
	}
	private native int jniControllerIsLocal() throws ScapaJapiException;
	
	public String getWorkspace() throws ScapaJapiException 
	{
		return jniControllerGetWorkspace();
	}
	private native String jniControllerGetWorkspace() throws ScapaJapiException;
	
	public String [] getTestControllerPorts() throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniControllerGetTestControllerPorts());
	}
	private native String jniControllerGetTestControllerPorts() throws ScapaJapiException;
	
	public ScapaJapiControllerCommandExecution executeCommand(String command) throws ScapaJapiException
	{
		return new ScapaJapiControllerCommandExecution(this, command);
	}

	public ScapaJapiControllerCommandExecution executeCommand(String command, int exitCodeValidator) throws ScapaJapiException
	{
		return new ScapaJapiControllerCommandExecution(this, command, exitCodeValidator);
	}

	public ScapaJapiControllerCommandExecution executeCommand(String command, String workingDir) throws ScapaJapiException
	{
		return new ScapaJapiControllerCommandExecution(this, command, workingDir);
	}

	public ScapaJapiControllerCommandExecution executeCommand(String command, String workingDir, int exitCodeValidator) throws ScapaJapiException
	{
		return new ScapaJapiControllerCommandExecution(this, command, workingDir, exitCodeValidator);
	}
	
	public int upgrade() throws ScapaJapiException
	{
		return jniControllerUpgrade();
	}
	private native int jniControllerUpgrade() throws ScapaJapiException;
	
	public boolean needsUpgrade() throws ScapaJapiException
	{
		return jniControllerNeedsUpgrade() != 0;
	}
	private native int jniControllerNeedsUpgrade() throws ScapaJapiException;

	public int registerAsTestController(String token) throws ScapaJapiException
	{
		return jniControllerRegTestController(token);
	}
	private native int jniControllerRegTestController(String token) throws ScapaJapiException;

	public int getSecurityStatus(boolean local) throws ScapaJapiException
	{
		return jniControllerGetSecurityStatus(local);
	}
	private native int jniControllerGetSecurityStatus(boolean local) throws ScapaJapiException;
	
	public int getPwdFileStatus() throws ScapaJapiException
	{
		return jniControllerGetPwdFileStatus();
	}
	private native int jniControllerGetPwdFileStatus() throws ScapaJapiException;

	public int setPwdFileStatus(String pwd) throws ScapaJapiException
	{
		return jniControllerSetPwdFileStatus(pwd);
	}
	private native int jniControllerSetPwdFileStatus(String pwd) throws ScapaJapiException;

	public int lock(boolean forTestControllers) throws ScapaJapiException
	{
		return jniControllerLock(forTestControllers);
	}
	private native int jniControllerLock(boolean forTestControllers) throws ScapaJapiException;
	
	public String unlock(boolean forTestControllers, String pwd) throws ScapaJapiException
	{
		return jniControllerUnlock(forTestControllers, pwd);
	}
	private native String jniControllerUnlock(boolean forTestControllers, String pwd) throws ScapaJapiException;

	public String autoLock() throws ScapaJapiException
	{
		return jniControllerAutoLock();
	}
	private native String jniControllerAutoLock() throws ScapaJapiException;
	
	public String autoUnlock(String id) throws ScapaJapiException
	{
		return jniControllerAutoUnlock(id);
	}
	private native String jniControllerAutoUnlock(String id) throws ScapaJapiException;

	public String createKey(String desc) throws ScapaJapiException
	{
		return jniControllerCreateKey(desc);
	}
	private native String jniControllerCreateKey(String desc) throws ScapaJapiException;

	public String[] getKeys() throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniControllerGetKeys());
	}
	private native String jniControllerGetKeys() throws ScapaJapiException;
	
	public int setKeyDescription(String key, String description) throws ScapaJapiException
	{
		return jniControllerSetKeyDescription(key, description);
	}
	private native int jniControllerSetKeyDescription(String key, String description) throws ScapaJapiException;

	public String getKeyDescription(String key) throws ScapaJapiException
	{
		return jniControllerGetKeyDescription(key);
	}
	private native String jniControllerGetKeyDescription(String key) throws ScapaJapiException;
	
	public String getKeyValue(String key) throws ScapaJapiException
	{
		return jniControllerGetKeyValue(key);
	}
	private native String jniControllerGetKeyValue(String key) throws ScapaJapiException;

	public int deleteKey(String key) throws ScapaJapiException
	{
		return jniControllerDeleteKey(key);
	}
	private native int jniControllerDeleteKey(String key) throws ScapaJapiException;
	
	public String encrypt(String key, String plain) throws ScapaJapiException
	{
		return jniControllerEncrypt(key, plain);
	}
	private native String jniControllerEncrypt(String key, String plain) throws ScapaJapiException;

	public String decrypt(String key, String encrypted) throws ScapaJapiException
	{
		return jniControllerDecrypt(key, encrypted); 
	}
	private native String jniControllerDecrypt(String key, String encrypted) throws ScapaJapiException;
	
	public String exportKey(String key, String pwd) throws ScapaJapiException
	{
		return jniControllerExportKey(key, pwd);
	}
	private native String jniControllerExportKey(String key, String pwd) throws ScapaJapiException;

	public String importKey(String key, String description, String pwd) throws ScapaJapiException
	{
		return jniControllerImportKey(key, description, pwd);
	}
	private native String jniControllerImportKey(String key, String description, String pwd) throws ScapaJapiException;
	
	public int changePwd(String pwd, String newPwd) throws ScapaJapiException
	{
		return jniControllerChangePwd(pwd, newPwd);
	}
	private native int jniControllerChangePwd(String pwd, String newPwd) throws ScapaJapiException;

	public String [] getConnectors() throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniControllerGetConnectors());
	}
	private native String jniControllerGetConnectors() throws ScapaJapiException;
	
	public String [] getCollators(String connectorId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniControllerGetCollators(connectorId));
	}
	private native String jniControllerGetCollators(String connectorId) throws ScapaJapiException;

	public String [] getMediators(String connectorId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniControllerGetMediators(connectorId));
	}
	private native String jniControllerGetMediators(String connectorId) throws ScapaJapiException;
	
	public String getMediatorName(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return jniControllerGetMediatorName(connectorId, mediatorId);
	}
	private native String jniControllerGetMediatorName(String connectorId, String mediatorId) throws ScapaJapiException;
	
	public String getMediatorDescription(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return jniControllerGetMediatorDescription(connectorId, mediatorId);
	}
	private native String jniControllerGetMediatorDescription(String connectorId, String mediatorId) throws ScapaJapiException;

	public boolean getMediatorIsCollator(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return jniControllerGetMediatorIsCollator(connectorId, mediatorId) != 0;
	}
	private native int jniControllerGetMediatorIsCollator(String connectorId, String mediatorId) throws ScapaJapiException;

	public boolean getMediatorIsStoppable(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return jniControllerGetMediatorIsStoppable(connectorId, mediatorId) != 0;
	}
	private native int jniControllerGetMediatorIsStoppable(String connectorId, String mediatorId) throws ScapaJapiException;
	
	public boolean getMediatorIsTimeable(String connectorId, String mediatorId) throws ScapaJapiException
	{
		return jniControllerGetMediatorIsTimeable(connectorId, mediatorId) != 0;
	}
	private native int jniControllerGetMediatorIsTimeable(String connectorId, String mediatorId) throws ScapaJapiException;
	
	public String getRunningTestFolders(String folder) throws ScapaJapiException 
	{
		return jniControllerGetRunningTestFolders(folder);
	}
	private native String jniControllerGetRunningTestFolders(String folder) throws ScapaJapiException;

	
	public String getRunningTestFiles(String folder) throws ScapaJapiException 
	{
		return jniControllerGetRunningTestFiles(folder);
	}
	private native String jniControllerGetRunningTestFiles(String folder) throws ScapaJapiException;

	
	public String getResultsFolders(String folder) throws ScapaJapiException 
	{
		return jniControllerGetResultsFolders(folder);
	}
	private native String jniControllerGetResultsFolders(String folder) throws ScapaJapiException;

	
	public String getResultsFiles(String folder) throws ScapaJapiException 
	{
		return jniControllerGetResultsFiles(folder);
	}
	private native String jniControllerGetResultsFiles(String folder) throws ScapaJapiException;
	
	
	public String getTaskFolders(String path) throws ScapaJapiException 
	{
		return jniControllerGetTaskFolders(path);
	}
	private native String jniControllerGetTaskFolders(String folder) throws ScapaJapiException;

	
	public String getTaskFiles(String path) throws ScapaJapiException 
	{
		return jniControllerGetTaskFiles(path);
	}
	private native String jniControllerGetTaskFiles(String folder) throws ScapaJapiException;

	
	public String getTask(String path) throws ScapaJapiException 
	{
		return jniControllerGetTask(path);
	}
	private native String jniControllerGetTask(String path) throws ScapaJapiException;

	
	public String getTaskTemplatised(String path) throws ScapaJapiException 
	{
		return jniControllerGetTaskTemplatised(path);
	}
	private native String jniControllerGetTaskTemplatised(String path) throws ScapaJapiException;

	
	public String getTaskApplication(String path) throws ScapaJapiException 
	{
		return jniControllerGetTaskApplication(path);
	}
	private native String jniControllerGetTaskApplication(String path) throws ScapaJapiException;
	
	
	public String getFolders(String path) throws ScapaJapiException 
	{
		return jniControllerGetFolders(path);
	}
	private native String jniControllerGetFolders(String path) throws ScapaJapiException;

	
	public String getProjectFolders(String path) throws ScapaJapiException 
	{
		return jniControllerGetProjectFolders(path);
	}
	private native String jniControllerGetProjectFolders(String path) throws ScapaJapiException;

	
	public String getProjectFiles(String path) throws ScapaJapiException 
	{
		return jniControllerGetProjectFiles(path);
	}
	private native String jniControllerGetProjectFiles(String project) throws ScapaJapiException;

	
	public ScapaJapiTestController testControllerCreate() throws ScapaJapiException
	{
		return createTestController(false);
	}
	
	public ScapaJapiTestController testControllerCreateInProc() throws ScapaJapiException
	{
		return createTestController(true);
	}
	
	private ScapaJapiTestController createTestController(boolean inproc) throws ScapaJapiException
	{
		ScapaJapiTestController testController = new ScapaJapiTestController(this);
		
		return testController.create(inproc) == ScapaJapi.SCAPAAPI_SUCCESS ? testController : null;
	}

	public ScapaJapiTestController testControllerConnect(int testControllerPort) throws ScapaJapiException
	{
		ScapaJapiTestController testController = new ScapaJapiTestController(this);
		
		return testController.connect(testControllerPort) == ScapaJapi.SCAPAAPI_SUCCESS ? testController : null;
	}

	
	public int deleteResult(String path) throws ScapaJapiException
	{
		return jniControllerDeleteResultsFile(path);
	}
	private native int jniControllerDeleteResultsFile(String path) throws ScapaJapiException;
	
	public long getFileLastModifiedTime(String path) throws ScapaJapiException
	{
		return jniControllerGetFileLastModifiedTime(path);
	}
	private native long jniControllerGetFileLastModifiedTime(String path) throws ScapaJapiException;

	
	public int createFolder(String path) throws ScapaJapiException
	{
		return jniControllerCreateFolder(path);
	}
	private native int jniControllerCreateFolder(String path) throws ScapaJapiException;

	
	public int deleteFolder(String path) throws ScapaJapiException
	{
		return jniControllerDeleteFolder(path);
	}
	private native int jniControllerDeleteFolder(String path) throws ScapaJapiException;
	
	public ScapaJapiControllerSnapshotQuery createSnapshotQuery(String projectName, String snapshotId, String sql) throws ScapaJapiException
	{
		ScapaJapiControllerSnapshotQuery query = new ScapaJapiControllerSnapshotQuery(this, projectName, snapshotId, sql);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}
	
	public ScapaJapiControllerSnapshotNamedSegmentsTimingsReport createSnapshotNamedSegmentsTimingsReport(String projectName, String snapshotId, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiControllerSnapshotNamedSegmentsTimingsReport query = new ScapaJapiControllerSnapshotNamedSegmentsTimingsReport(this, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	public ScapaJapiControllerSnapshotPeriodicTimingsReport createSnapshotPeriodicTimingsReport(String projectName, String snapshotId, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long maxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiControllerSnapshotPeriodicTimingsReport query = new ScapaJapiControllerSnapshotPeriodicTimingsReport(this, projectName, snapshotId, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	public ScapaJapiControllerSnapshotNamedSegmentsSamplesReport createSnapshotNamedSegmentsSamplesReport(String projectName, String snapshotId, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiControllerSnapshotNamedSegmentsSamplesReport query = new ScapaJapiControllerSnapshotNamedSegmentsSamplesReport(this, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	public ScapaJapiControllerSnapshotPeriodicSamplesReport createSnapshotPeriodicSamplesReport(String projectName, String snapshotId, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long maxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws ScapaJapiException
	{
		ScapaJapiControllerSnapshotPeriodicSamplesReport query = new ScapaJapiControllerSnapshotPeriodicSamplesReport(this, projectName, snapshotId, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, maxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		return (query.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}

	
	/*
	public ScapaJapiControllerSnapshotQuery createSnapshotQueryJSON(String projectName, String snapshotId, String sql) throws ScapaJapiException
	{
		ScapaJapiControllerSnapshotQuery query = new ScapaJapiControllerSnapshotQuery(this, projectName, snapshotId, sql);
		return (query.createJSON() == ScapaJapi.SCAPAAPI_SUCCESS) ? query : null;
	}
	*/
	
	public int snapshotUpdate(String projectName, String snapshotId, String sql) throws ScapaJapiException
	{
		return jniControllerSnapshotUpdate(projectName, snapshotId, sql);
	}
	private native int jniControllerSnapshotUpdate(String projectName, String snapshotId, String sql) throws ScapaJapiException;
	
	
	// Tasks
	public ScapaJapiControllerTask createTask(String behaviour) throws ScapaJapiException
	{
		ScapaJapiControllerTask task = new ScapaJapiControllerTask(this, behaviour);
		return (task.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? task : null;
	}
	
	public ScapaJapiControllerTask createEmptyTask(String connector) throws ScapaJapiException
	{
		ScapaJapiControllerTask task = new ScapaJapiControllerTask(this, connector);
		return (task.createEmpty() == ScapaJapi.SCAPAAPI_SUCCESS) ? task : null;
	}


	// ####	Scapa 5 Projects ################################

	public int createProject(String projectName) throws ScapaJapiException
	{
		return jniControllerCreateProject(projectName);
	}
	private native int jniControllerCreateProject(String projectName) throws ScapaJapiException;
	
	
	public int deleteProject(String projectName) throws ScapaJapiException
	{
		return jniControllerDeleteProject(projectName);
	}
	private native int jniControllerDeleteProject(String projectName) throws ScapaJapiException;
	
	
	public int renameProject(String projectName, String projectNewName) throws ScapaJapiException
	{
		return jniControllerRenameProject(projectName, projectNewName);
	}
	private native int jniControllerRenameProject(String projectName, String projectNewName) throws ScapaJapiException;
	
	public String importLegacyProject(String legacyProjectName, boolean testsAndTasksOnly, boolean faultTolerant) throws ScapaJapiException
	{
		return jniControllerImportLegacyProject(legacyProjectName, testsAndTasksOnly?1:0, faultTolerant?1:0);
	}
	private native String jniControllerImportLegacyProject(String projectName, int testsAndTasksOnly, int faultTolerant) throws ScapaJapiException;

	public String projectVacuum(String projectName) throws ScapaJapiException
	{
		return jniProjectVacuum(projectName);
	}
	private native String jniProjectVacuum(String projectName) throws ScapaJapiException;
	
	public String projectCreateComponentsFolder(String projectName, String parentFolderId, String folderName) throws ScapaJapiException
	{
		return jniProjectCreateComponentsFolder(projectName, parentFolderId == null ? "" : parentFolderId, folderName);
	}
	private native String jniProjectCreateComponentsFolder(String projectName, String parentFolderId, String folderName) throws ScapaJapiException;

	public void projectDeleteComponentsFolder(String projectName, String folderId) throws ScapaJapiException
	{
		if (folderId != null)
			jniProjectDeleteComponentsFolder(projectName, folderId);
	}
	private native void jniProjectDeleteComponentsFolder(String projectName, String folderId) throws ScapaJapiException;

	public int projectGetComponentsFoldersCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetComponentsFoldersCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectGetComponentsFoldersCount(String projectName, String folderId) throws ScapaJapiException;

	public String [] projectGetComponentsFolders(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetComponentsFolders(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectGetComponentsFolders(String projectName, String folderId) throws ScapaJapiException;

	public String projectGetComponentsFolderName(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetComponentsFolderName(projectName, folderId == null ? "" : folderId);
	}
	private native String jniProjectGetComponentsFolderName(String projectName, String folderId) throws ScapaJapiException;
	
	public String projectSetComponentsFolderName(String projectName, String folderId, String folderName) throws ScapaJapiException
	{
		return jniProjectSetComponentsFolderName(projectName, folderId == null ? "" : folderId, folderName);
	}
	private native String jniProjectSetComponentsFolderName(String projectName, String folderId, String folderName) throws ScapaJapiException;
	
	public String projectGetComponentsFolderDescription(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetComponentsFolderDescription(projectName, folderId == null ? "" : folderId);
	}
	private native String jniProjectGetComponentsFolderDescription(String projectName, String folderId) throws ScapaJapiException;
	
	public String projectSetComponentsFolderDescription(String projectName, String folderId, String folderDescription) throws ScapaJapiException
	{
		return jniProjectSetComponentsFolderDescription(projectName, folderId == null ? "" : folderId, folderDescription);
	}
	private native String jniProjectSetComponentsFolderDescription(String projectName, String folderId, String folderDescription) throws ScapaJapiException;
	

	public String projectCreateResultsFolder(String projectName, String parentFolderId, String folderName) throws ScapaJapiException
	{
		return jniProjectCreateResultsFolder(projectName, parentFolderId == null ? "" : parentFolderId, folderName);
	}
	private native String jniProjectCreateResultsFolder(String projectName, String parentFolderId, String folderName) throws ScapaJapiException;

	public void projectDeleteResultsFolder(String projectName, String folderId) throws ScapaJapiException
	{
		if (folderId != null)
			jniProjectDeleteResultsFolder(projectName, folderId);
	}
	private native void jniProjectDeleteResultsFolder(String projectName, String folderId) throws ScapaJapiException;

	public int projectGetResultsFoldersCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetResultsFoldersCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectGetResultsFoldersCount(String projectName, String folderId) throws ScapaJapiException;

	public String [] projectGetResultsFolders(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsFolders(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectGetResultsFolders(String projectName, String folderId) throws ScapaJapiException;

	public String projectGetResultsFolderName(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetResultsFolderName(projectName, folderId == null ? "" : folderId);
	}
	private native String jniProjectGetResultsFolderName(String projectName, String folderId) throws ScapaJapiException;
	
	public String projectSetResultsFolderName(String projectName, String folderId, String folderName) throws ScapaJapiException
	{
		return jniProjectSetResultsFolderName(projectName, folderId == null ? "" : folderId, folderName);
	}
	private native String jniProjectSetResultsFolderName(String projectName, String folderId, String folderName) throws ScapaJapiException;
	
	public String projectGetResultsFolderDescription(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetResultsFolderDescription(projectName, folderId == null ? "" : folderId);
	}
	private native String jniProjectGetResultsFolderDescription(String projectName, String folderId) throws ScapaJapiException;
	
	public String projectSetResultsFolderDescription(String projectName, String folderId, String folderDescription) throws ScapaJapiException
	{
		return jniProjectSetResultsFolderDescription(projectName, folderId == null ? "" : folderId, folderDescription);
	}
	private native String jniProjectSetResultsFolderDescription(String projectName, String folderId, String folderDescription) throws ScapaJapiException;

	public String projectGetResultsDbFolder(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbFolder(projectName, resultsDbId);
	}
	private native String jniProjectGetResultsDbFolder(String projectName, String resultsDbId) throws ScapaJapiException;

	public String projectSetResultsDbFolder(String projectName, String resultsDbId, String folderId) throws ScapaJapiException
	{
		return jniProjectSetResultsDbFolder(projectName, resultsDbId, folderId == null ? "" : folderId);
	}
	private native String jniProjectSetResultsDbFolder(String projectName, String resultsDbId, String folderId) throws ScapaJapiException;
	
	public String projectGetResultsFolderFolder(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetResultsFolderFolder(projectName, folderId);
	}
	private native String jniProjectGetResultsFolderFolder(String projectName, String folderId) throws ScapaJapiException;

	public String projectSetResultsFolderFolder(String projectName, String folderId, String parentFolderId) throws ScapaJapiException
	{
		return jniProjectSetResultsFolderFolder(projectName, folderId == null ? "" : folderId, parentFolderId == null ? "" : parentFolderId);
	}
	private native String jniProjectSetResultsFolderFolder(String projectName, String folderId, String parentFolderId) throws ScapaJapiException;
	

	public String projectCreateTestsFolder(String projectName, String parentFolderId, String folderName) throws ScapaJapiException
	{
		return jniProjectCreateTestsFolder(projectName, parentFolderId == null ? "" : parentFolderId, folderName);
	}
	private native String jniProjectCreateTestsFolder(String projectName, String parentFolderId, String folderName) throws ScapaJapiException;

	public void projectDeleteTestsFolder(String projectName, String folderId) throws ScapaJapiException
	{
		if (folderId != null)
			jniProjectDeleteTestsFolder(projectName, folderId);
	}
	private native void jniProjectDeleteTestsFolder(String projectName, String folderId) throws ScapaJapiException;

	public int projectGetTestsFoldersCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetTestsFoldersCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectGetTestsFoldersCount(String projectName, String folderId) throws ScapaJapiException;

	public String [] projectGetTestsFolders(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetTestsFolders(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectGetTestsFolders(String projectName, String folderId) throws ScapaJapiException;

	public String projectGetTestsFolderName(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetTestsFolderName(projectName, folderId == null ? "" : folderId);
	}
	private native String jniProjectGetTestsFolderName(String projectName, String folderId) throws ScapaJapiException;
	
	public String projectSetTestsFolderName(String projectName, String folderId, String folderName) throws ScapaJapiException
	{
		return jniProjectSetTestsFolderName(projectName, folderId == null ? "" : folderId, folderName);
	}
	private native String jniProjectSetTestsFolderName(String projectName, String folderId, String folderName) throws ScapaJapiException;
	
	public String projectGetTestsFolderDescription(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetTestsFolderDescription(projectName, folderId == null ? "" : folderId);
	}
	private native String jniProjectGetTestsFolderDescription(String projectName, String folderId) throws ScapaJapiException;
	
	public String projectSetTestsFolderDescription(String projectName, String folderId, String folderDescription) throws ScapaJapiException
	{
		return jniProjectSetTestsFolderDescription(projectName, folderId == null ? "" : folderId, folderDescription);
	}
	private native String jniProjectSetTestsFolderDescription(String projectName, String folderId, String folderDescription) throws ScapaJapiException;

	public String projectGetTestFolder(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestFolder(projectName, testId);
	}
	private native String jniProjectGetTestFolder(String projectName, String testId) throws ScapaJapiException;

	public String projectSetTestFolder(String projectName, String testId, String folderId) throws ScapaJapiException
	{
		return jniProjectSetTestFolder(projectName, testId, folderId == null ? "" : folderId);
	}
	private native String jniProjectSetTestFolder(String projectName, String testId, String folderId) throws ScapaJapiException;
	
	public String projectGetTestsFolderFolder(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetTestsFolderFolder(projectName, folderId);
	}
	private native String jniProjectGetTestsFolderFolder(String projectName, String folderId) throws ScapaJapiException;

	public String projectSetTestsFolderFolder(String projectName, String folderId, String parentFolderId) throws ScapaJapiException
	{
		return jniProjectSetTestsFolderFolder(projectName, folderId == null ? "" : folderId, parentFolderId == null ? "" : parentFolderId);
	}
	private native String jniProjectSetTestsFolderFolder(String projectName, String folderId, String parentFolderId) throws ScapaJapiException;

	/**
	 * @deprecated
	 */
	public String projectCreateWorkflow(String projectName, String workflowName) throws ScapaJapiException
	{
		return jniProjectCreateWorkflow(projectName, workflowName);
	}
	private native String jniProjectCreateWorkflow(String projectName, String workflowName) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectCreateScenario(String projectName, String scenarioName, String scenarioBehaviour) throws ScapaJapiException
	{
		return jniProjectCreateScenario(projectName, scenarioName, scenarioBehaviour);
	}
	private native String jniProjectCreateScenario(String projectName, String scenarioName, String scenarioBehaviour) throws ScapaJapiException;


	public String projectFolderCreateComponent(String projectName, String folderId, String taskName, String taskBehaviour, int editorHint) throws ScapaJapiException
	{
		return jniProjectFolderCreateComponent(projectName, folderId == null ? "" : folderId, taskName, taskBehaviour, editorHint);
	}
	private native String jniProjectFolderCreateComponent(String projectName, String folderId, String taskName, String taskBehaviour, int editorHint) throws ScapaJapiException;
	
	public String [] projectFolderGetComponents(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectFolderGetComponents(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectFolderGetComponents(String projectName, String folderId) throws ScapaJapiException;
	
	public int projectFolderGetComponentsCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectFolderGetComponentsCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectFolderGetComponentsCount(String projectName, String folderId) throws ScapaJapiException;

	
	public String projectCreateTest(String projectName, String testName) throws ScapaJapiException
	{
		return jniProjectCreateTest(projectName, testName);
	}
	private native String jniProjectCreateTest(String projectName, String testName) throws ScapaJapiException;

	

	/*
	public String projectFolderCreateTest(String projectName, String folderId, String taskName, String taskBehaviour, int editorHint) throws ScapaJapiException
	{
		return jniProjectFolderCreateComponent(projectName, folderId == null ? "" : folderId, taskName, taskBehaviour, editorHint);
	}
	private native String jniProjectFolderCreateComponent(String projectName, String folderId, String taskName, String taskBehaviour, int editorHint) throws ScapaJapiException;
	
	
	public String [] projectFolderGetComponents(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectFolderGetComponents(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectFolderGetComponents(String projectName, String folderId) throws ScapaJapiException;
	
	public int projectFolderGetComponentsCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectFolderGetComponentsCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectFolderGetComponentsCount(String projectName, String folderId) throws ScapaJapiException;
	*/

	
	
	public String projectDeleteTest(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectDeleteTest(projectName, testId);
	}
	private native String jniProjectDeleteTest(String projectName, String testId) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public String projectTakeTestSnapshot(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectTakeTestSnapshot(projectName, testId);
	}
	private native String jniProjectTakeTestSnapshot(String projectName, String testId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String [] projectGetTestSnapshots(String projectName, String testId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetTestSnapshots(projectName, testId));
	}
	private native String jniProjectGetTestSnapshots(String projectName, String testId) throws ScapaJapiException;

	/**
	 * @deprecated
	 */
	public int projectGetTestSnapshotsCount(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestSnapshotsCount(projectName, testId);
	}
	private native int jniProjectGetTestSnapshotsCount(String projectName, String testId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectGetSnapshotName(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotName(projectName, snapshotId);
	}
	private native String jniProjectGetSnapshotName(String projectName, String snapshotId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectSetSnapshotName(String projectName, String snapshotId, String snapshotName) throws ScapaJapiException
	{
		return jniProjectSetSnapshotName(projectName, snapshotId, snapshotName);
	}
	private native String jniProjectSetSnapshotName(String projectName, String snapshotId, String snapshotName) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public String projectGetSnapshotDescription(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotDescription(projectName, snapshotId);
	}
	private native String jniProjectGetSnapshotDescription(String projectName, String snapshotId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectSetSnapshotDescription(String projectName, String snapshotId, String snapshotDescription) throws ScapaJapiException
	{
		return jniProjectSetSnapshotDescription(projectName, snapshotId, snapshotDescription);
	}
	private native String jniProjectSetSnapshotDescription(String projectName, String snapshotId, String snapshotDescription) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public int projectGetSnapshotWaitTime(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotWaitTime(projectName, snapshotId);
	}
	private native int jniProjectGetSnapshotWaitTime(String projectName, String snapshotId) throws ScapaJapiException;

	/**
	 * @deprecated
	 */
	public int projectGetSnapshotComponentWaitTime(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotComponentWaitTime(projectName, snapshotId);
	}
	private native int jniProjectGetSnapshotComponentWaitTime(String projectName, String snapshotId) throws ScapaJapiException;

	public String projectGetSnapshotEngineHost(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotEngineHost(projectName, snapshotId);
	}
	private native String jniProjectGetSnapshotEngineHost(String projectName, String snapshotId) throws ScapaJapiException;
	
	/*
	public int projectSetSnapshotEngineHost(String projectName, String snapshotId, String host) throws ScapaJapiException
	{
		return jniProjectSetSnapshotEngineHost(projectName, snapshotId, host);
	}
	private native int jniProjectSetSnapshotEngineHost(String projectName, String snapshotId, String host) throws ScapaJapiException;
	*/

	/**
	 * @deprecated
	 */
	public int projectGetSnapshotEnginePort(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotEnginePort(projectName, snapshotId);
	}
	private native int jniProjectGetSnapshotEnginePort(String projectName, String snapshotId) throws ScapaJapiException;
	
	/*
	public int projectSetSnapshotEnginePort(String projectName, String snapshotId, int port) throws ScapaJapiException
	{
		return jniProjectSetSnapshotEnginePort(projectName, snapshotId, port);
	}
	private native int jniProjectSetSnapshotEnginePort(String projectName, String snapshotId, int port) throws ScapaJapiException;
	*/

	
	/**
	 * @deprecated
	 */
	public int projectGetSnapshotLogLevel(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotLogLevel(projectName, snapshotId);
	}
	private native int jniProjectGetSnapshotLogLevel(String projectName, String snapshotId) throws ScapaJapiException;
	
	/*
	public int projectSetSnapshotLogLevel(String projectName, String snapshotId, int logLevel) throws ScapaJapiException
	{
		return jniProjectSetSnapshotLogLevel(projectName, snapshotId, logLevel);
	}
	private native int jniProjectSetSnapshotLogLevel(String projectName, String snapshotId, int logLevel) throws ScapaJapiException;
	*/

	
	
	/**
	 * @deprecated
	 */
	public String projectDeleteSnapshot(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectDeleteSnapshot(projectName, snapshotId);
	}
	private native String jniProjectDeleteSnapshot(String projectName, String snapshotId) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public String [] projectGetWorkflows(String projectName) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetWorkflows(projectName));
	}
	private native String jniProjectGetWorkflows(String projectName) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public int projectGetWorkflowsCount(String projectName) throws ScapaJapiException
	{
		return jniProjectGetWorkflowsCount(projectName);
	}
	private native int jniProjectGetWorkflowsCount(String projectName) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public String [] projectGetScenarios(String projectName) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetScenarios(projectName));
	}
	private native String jniProjectGetScenarios(String projectName) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public int projectGetScenariosCount(String projectName) throws ScapaJapiException
	{
		return jniProjectGetScenariosCount(projectName);
	}
	private native int jniProjectGetScenariosCount(String projectName) throws ScapaJapiException;
	
	
	public String [] projectGetTests(String projectName) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetTests(projectName));
	}
	private native String jniProjectGetTests(String projectName) throws ScapaJapiException;

	
	public int projectGetTestsCount(String projectName) throws ScapaJapiException
	{
		return jniProjectGetTestsCount(projectName);
	}
	private native int jniProjectGetTestsCount(String projectName) throws ScapaJapiException;
	
	
	public String projectGetTestName(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestName(projectName, testId);
	}
	private native String jniProjectGetTestName(String projectName, String testId) throws ScapaJapiException;
	
	
	public String [] projectFolderGetTests(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectFolderGetTests(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectFolderGetTests(String projectName, String folderId) throws ScapaJapiException;
	
	public int projectFolderGetTestsCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectFolderGetTestsCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectFolderGetTestsCount(String projectName, String folderId) throws ScapaJapiException;


	public String projectSetTestName(String projectName, String testId, String testName) throws ScapaJapiException
	{
		return jniProjectSetTestName(projectName, testId, testName);
	}
	private native String jniProjectSetTestName(String projectName, String testId, String testName) throws ScapaJapiException;

	
	public String projectGetTestDescription(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestDescription(projectName, testId);
	}
	private native String jniProjectGetTestDescription(String projectName, String testId) throws ScapaJapiException;
	
	
	public String projectSetTestDescription(String projectName, String testId, String testDescription) throws ScapaJapiException
	{
		return jniProjectSetTestDescription(projectName, testId, testDescription);
	}
	private native String jniProjectSetTestDescription(String projectName, String testId, String testDescription) throws ScapaJapiException;

	
	public String projectGetTestEngineHost(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestEngineHost(projectName, testId);
	}
	private native String jniProjectGetTestEngineHost(String projectName, String testId) throws ScapaJapiException;
	
	public int projectSetTestEngineHost(String projectName, String testId, String host) throws ScapaJapiException
	{
		return jniProjectSetTestEngineHost(projectName, testId, host);
	}
	private native int jniProjectSetTestEngineHost(String projectName, String testId, String host) throws ScapaJapiException;


	public int projectGetTestEnginePort(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestEnginePort(projectName, testId);
	}
	private native int jniProjectGetTestEnginePort(String projectName, String testId) throws ScapaJapiException;
	
	public int projectSetTestEnginePort(String projectName, String testId, int port) throws ScapaJapiException
	{
		return jniProjectSetTestEnginePort(projectName, testId, port);
	}
	private native int jniProjectSetTestEnginePort(String projectName, String testId, int port) throws ScapaJapiException;

	
	public int projectGetTestLogLevel(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestLogLevel(projectName, testId);
	}
	private native int jniProjectGetTestLogLevel(String projectName, String testId) throws ScapaJapiException;
	
	public int projectSetTestLogLevel(String projectName, String testId, int logLevel) throws ScapaJapiException
	{
		return jniProjectSetTestLogLevel(projectName, testId, logLevel);
	}
	private native int jniProjectSetTestLogLevel(String projectName, String testId, int logLevel) throws ScapaJapiException;

	public int projectGetTestComponentWaitTime(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestComponentWaitTime(projectName, testId);
	}
	private native int jniProjectGetTestComponentWaitTime(String projectName, String testId) throws ScapaJapiException;

	public int projectGetTestWaitTime(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestWaitTime(projectName, testId);
	}
	private native int jniProjectGetTestWaitTime(String projectName, String testId) throws ScapaJapiException;
	
	public int projectSetTestWaitTime(String projectName, String testId, int waitTime) throws ScapaJapiException
	{
		return jniProjectSetTestWaitTime(projectName, testId, waitTime);
	}
	private native int jniProjectSetTestWaitTime(String projectName, String testId, int waitTime) throws ScapaJapiException;

	/**
	 * @deprecated
	 */
	public String projectGetTestResultsMode(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestResultsMode(projectName, testId);
	}
	private native String jniProjectGetTestResultsMode(String projectName, String testId) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public int projectSetTestResultsMode(String projectName, String testId, String mode) throws ScapaJapiException
	{
		return jniProjectSetTestResultsMode(projectName, testId, mode);
	}
	private native int jniProjectSetTestResultsMode(String projectName, String testId, String mode) throws ScapaJapiException;
	

	public String projectGetTestResultsDb(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestResultsDb(projectName, testId);
	}
	private native String jniProjectGetTestResultsDb(String projectName, String testId) throws ScapaJapiException;
	
	public int projectSetTestResultsDb(String projectName, String testId, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectSetTestResultsDb(projectName, testId, resultsDbId);
	}
	private native int jniProjectSetTestResultsDb(String projectName, String testId, String resultsDbId) throws ScapaJapiException;
	
	public String projectFolderCreateResultsDb(String projectName, String folderId, String resultsDbName)
	{
		return this.jniProjectFolderCreateResultsDb(projectName, folderId, resultsDbName);
	}
	private native String jniProjectFolderCreateResultsDb(String projectName, String folderId, String resultsDbName);
	
	public String projectDeleteResultsDb(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectDeleteResultsDb(projectName, resultsDbId);
	}
	private native String jniProjectDeleteResultsDb(String projectName, String resultsDbId) throws ScapaJapiException;

	public String projectVacuumResultsDb(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectVacuumResultsDb(projectName, resultsDbId);
	}
	private native String jniProjectVacuumResultsDb(String projectName, String resultsDbId) throws ScapaJapiException;

	public String [] projectFolderGetResultsDbs(String projectName, String folderId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectFolderGetResultsDbs(projectName, folderId == null ? "" : folderId));
	}
	private native String jniProjectFolderGetResultsDbs(String projectName, String folderId) throws ScapaJapiException;
	
	public int projectFolderGetResultsDbsCount(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectFolderGetResultsDbsCount(projectName, folderId == null ? "" : folderId);
	}
	private native int jniProjectFolderGetResultsDbsCount(String projectName, String folderId) throws ScapaJapiException;

	
	public String projectGetResultsDbName(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbName(projectName, resultsDbId);
	}
	private native String jniProjectGetResultsDbName(String projectName, String resultsDbId) throws ScapaJapiException;
	
	public String projectSetResultsDbName(String projectName, String resultsDbId, String resultsDbName) throws ScapaJapiException
	{
		return jniProjectSetResultsDbName(projectName, resultsDbId, resultsDbName);
	}
	private native String jniProjectSetResultsDbName(String projectName, String resultsDbId, String resultsDbName) throws ScapaJapiException;

	public String projectGetResultsDbDescription(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbDescription(projectName, resultsDbId);
	}
	private native String jniProjectGetResultsDbDescription(String projectName, String resultsDbId) throws ScapaJapiException;
		
	public String projectSetResultsDbDescription(String projectName, String resultsDbId, String resultsDbDescription) throws ScapaJapiException
	{
		return jniProjectSetResultsDbDescription(projectName, resultsDbId, resultsDbDescription);
	}
	private native String jniProjectSetResultsDbDescription(String projectName, String resultsDbId, String resultsDbDescription) throws ScapaJapiException;

	
	public String [] projectGetResultsDbSnapshots(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsDbSnapshots(projectName, resultsDbId));
	}
	private native String jniProjectGetResultsDbSnapshots(String projectName, String resultsDbId) throws ScapaJapiException;
	
	public int projectGetResultsDbSnapshotsCount(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotsCount(projectName, resultsDbId);
	}
	private native int jniProjectGetResultsDbSnapshotsCount(String projectName, String resultsDbId) throws ScapaJapiException;
	
	
	public String projectGetResultsDbSnapshotMapping(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotMapping(projectName, resultsDbId, snapshotId);
	}
	private native String jniProjectGetResultsDbSnapshotMapping(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;

	public String projectGetResultsDbMappedBehaviour(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbMappedBehaviour(projectName, resultsDbId, behaviorMappingId);
	}
	private native String jniProjectGetResultsDbMappedBehaviour(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException;

	/*
	public String projectGetResultsDbMappedBehaviourDescription(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbMappedBehaviourDescription(projectName, resultsDbId, behaviorMappingId);
	}
	private native String jniProjectGetResultsDbMappedBehaviourDescription(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException;

	public int projectGetResultsDbMappedBehaviourHint(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbMappedBehaviourHint(projectName, resultsDbId, behaviorMappingId);
	}
	private native int jniProjectGetResultsDbMappedBehaviourHint(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException;
	*/

	public String projectGetResultsDbBehaviour(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbBehaviour(projectName, resultsDbId, behaviorId);
	}
	private native String jniProjectGetResultsDbBehaviour(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;

	public String projectGetResultsDbBehaviourName(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbBehaviourName(projectName, resultsDbId, behaviorId);
	}
	private native String jniProjectGetResultsDbBehaviourName(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;

	public String projectGetResultsDbBehaviourDescription(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbBehaviourDescription(projectName, resultsDbId, behaviorId);
	}
	private native String jniProjectGetResultsDbBehaviourDescription(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;

	public int projectGetResultsDbBehaviourHint(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbBehaviourHint(projectName, resultsDbId, behaviorId);
	}
	private native int jniProjectGetResultsDbBehaviourHint(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;
	
	public int projectGetResultsDbBehaviourDeprecated(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbBehaviourDeprecated(projectName, resultsDbId, behaviorId);
	}
	private native int jniProjectGetResultsDbBehaviourDeprecated(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;

	public int projectGetResultsDbBehaviourWaitTime(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbBehaviourWaitTime(projectName, resultsDbId, behaviorId);
	}
	private native int jniProjectGetResultsDbBehaviourWaitTime(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;
	

	public String [] projectGetResultsDbBehaviourPlaceholders(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsDbBehaviourPlaceholders(projectName, resultsDbId, behaviorId));
	}
	private native String jniProjectGetResultsDbBehaviourPlaceholders(String projectName, String resultsDbId, String behaviorId) throws ScapaJapiException;

	public String [] projectGetResultsDbMappingPlaceholders(String projectName, String resultsDbId, String behaviourMappingId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsDbMappingPlaceholders(projectName, resultsDbId, behaviourMappingId));
	}
	private native String jniProjectGetResultsDbMappingPlaceholders(String projectName, String resultsDbId, String behaviorMappingId) throws ScapaJapiException;
	
	public String projectGetResultsDbPlaceholderMapping(String projectName, String resultsDbId, String behaviourMappingId, String placeholderName) throws ScapaJapiException
	{
		return jniProjectGetResultsDbPlaceholderMapping(projectName, resultsDbId, behaviourMappingId, placeholderName);
	}
	private native String jniProjectGetResultsDbPlaceholderMapping(String projectName, String resultsDbId, String behaviorMappingId, String placeholderName) throws ScapaJapiException;
	
	
	
	
	public String projectGetResultsDatabaseBehaviour(String projectName, String resultsDatabaseId) throws ScapaJapiException
	{
		return jniProjectGetResultsDatabaseBehaviour(projectName, resultsDatabaseId);
	}
	private native String jniProjectGetResultsDatabaseBehaviour(String projectName, String resultsDatabaseId) throws ScapaJapiException;
	
	public String projectGetResultsDatabaseBehaviourDigest(String projectName, String resultsDatabaseId) throws ScapaJapiException
	{
		return jniProjectGetResultsDatabaseBehaviourDigest(projectName, resultsDatabaseId);
	}
	private native String jniProjectGetResultsDatabaseBehaviourDigest(String projectName, String resultsDatabaseId) throws ScapaJapiException;
	

	public String projectGetResultsDbSnapshotName(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotName(projectName, resultsDbId, snapshotId);
	}
	private native String jniProjectGetResultsDbSnapshotName(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectSetResultsDbSnapshotName(String projectName, String resultsDbId, String snapshotId, String name) throws ScapaJapiException
	{
		return jniProjectSetResultsDbSnapshotName(projectName, resultsDbId, snapshotId, name);
	}
	private native int jniProjectSetResultsDbSnapshotName(String projectName, String resultsDbId, String snapshotId, String name) throws ScapaJapiException;
	
	public String projectGetResultsDbSnapshotDescription(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotDescription(projectName, resultsDbId, snapshotId);
	}
	private native String jniProjectGetResultsDbSnapshotDescription(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectSetResultsDbSnapshotDescription(String projectName, String resultsDbId, String snapshotId, String description) throws ScapaJapiException
	{
		return jniProjectSetResultsDbSnapshotDescription(projectName, resultsDbId, snapshotId, description);
	}
	private native int jniProjectSetResultsDbSnapshotDescription(String projectName, String resultsDbId, String snapshotId, String description) throws ScapaJapiException;
	
	
	public String projectGetResultsDbSnapshotEngineHost(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotEngineHost(projectName, resultsDbId, snapshotId);
	}
	private native String jniProjectGetResultsDbSnapshotEngineHost(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectSetResultsDbSnapshotEngineHost(String projectName, String resultsDbId, String snapshotId, String host) throws ScapaJapiException
	{
		return jniProjectSetResultsDbSnapshotEngineHost(projectName, resultsDbId, snapshotId, host);
	}
	private native int jniProjectSetResultsDbSnapshotEngineHost(String projectName, String resultsDbId, String snapshotId, String host) throws ScapaJapiException;


	public int projectGetResultsDbSnapshotEnginePort(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotEnginePort(projectName, resultsDbId, snapshotId);
	}
	private native int jniProjectGetResultsDbSnapshotEnginePort(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectSetResultsDbSnapshotEnginePort(String projectName, String resultsDbId, String snapshotId, int port) throws ScapaJapiException
	{
		return jniProjectSetResultsDbSnapshotEnginePort(projectName, resultsDbId, snapshotId, port);
	}
	private native int jniProjectSetResultsDbSnapshotEnginePort(String projectName, String resultsDbId, String snapshotId, int port) throws ScapaJapiException;

	
	public int projectGetResultsDbSnapshotLogLevel(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotLogLevel(projectName, resultsDbId, snapshotId);
	}
	private native int jniProjectGetResultsDbSnapshotLogLevel(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectSetResultsDbSnapshotLogLevel(String projectName, String resultsDbId, String snapshotId, int logLevel) throws ScapaJapiException
	{
		return jniProjectSetResultsDbSnapshotLogLevel(projectName, resultsDbId, snapshotId, logLevel);
	}
	private native int jniProjectSetResultsDbSnapshotLogLevel(String projectName, String resultsDbId, String snapshotId, int logLevel) throws ScapaJapiException;

	
	public int projectGetResultsDbSnapshotWaitTime(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotWaitTime(projectName, resultsDbId, snapshotId);
	}
	private native int jniProjectGetResultsDbSnapshotWaitTime(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectSetResultsDbSnapshotWaitTime(String projectName, String resultsDbId, String snapshotId, int waitTime) throws ScapaJapiException
	{
		return jniProjectSetResultsDbSnapshotWaitTime(projectName, resultsDbId, snapshotId, waitTime);
	}
	private native int jniProjectSetResultsDbSnapshotWaitTime(String projectName, String resultsDbId, String snapshotId, int waitTime) throws ScapaJapiException;
	
	
	

	
	public int projectGetResultsDatabaseComponentWaitTime(String projectName, String resultsDatabaseId) throws ScapaJapiException
	{
		return jniProjectGetResultsDatabaseComponentWaitTime(projectName, resultsDatabaseId);
	}
	private native int jniProjectGetResultsDatabaseComponentWaitTime(String projectName, String resultsDatabaseId) throws ScapaJapiException;


	public String projectRunResultsDbSnapshot(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectRunResultsDbSnapshot(projectName, resultsDbId, snapshotId);
	}
	private native String jniProjectRunResultsDbSnapshot(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;

	public String [] projectGetResultsDbSnapshotRuns(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsDbSnapshotRuns(projectName, resultsDbId, snapshotId));
	}
	private native String jniProjectGetResultsDbSnapshotRuns(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;
	
	public int projectGetResultsDbSnapshotRunsCount(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbSnapshotRunsCount(projectName, resultsDbId, snapshotId);
	}
	private native int jniProjectGetResultsDbSnapshotRunsCount(String projectName, String resultsDbId, String snapshotId) throws ScapaJapiException;

	
	public String projectRunResultsDatabase(String projectName, String resultsDatabaseId) throws ScapaJapiException
	{
		return jniProjectRunResultsDatabase(projectName, resultsDatabaseId);
	}
	private native String jniProjectRunResultsDatabase(String projectName, String resultsDatabaseId) throws ScapaJapiException;

	
	public String [] projectGetResultsDbRuns(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsDbRuns(projectName, resultsDbId));
	}
	private native String jniProjectGetResultsDbRuns(String projectName, String resultsDbId) throws ScapaJapiException;
	
	public int projectGetResultsDbRunsCount(String projectName, String resultsDbId) throws ScapaJapiException
	{
		return jniProjectGetResultsDbRunsCount(projectName, resultsDbId);
	}
	private native int jniProjectGetResultsDbRunsCount(String projectName, String resultsDbId) throws ScapaJapiException;
	
	public String projectDeleteResultsDbRun(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return jniProjectDeleteResultsDbRun(projectName, resultsDbId, runGuid);
	}
	private native String jniProjectDeleteResultsDbRun(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;

	public String projectGetResultsDbRunName(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetResultsDbRunName(projectName, resultsDbId, runGuid);
	}
	private native String jniProjectGetResultsDbRunName(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;
	
	public String projectSetResultsDbRunName(String projectName, String resultsDbId, String runGuid, String runName) throws ScapaJapiException
	{
		return jniProjectSetResultsDbRunName(projectName, resultsDbId, runGuid, runName);
	}
	private native String jniProjectSetResultsDbRunName(String projectName, String resultsDbId, String runGuid, String runName) throws ScapaJapiException;
	
	public String projectGetResultsDbRunDescription(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetResultsDbRunDescription(projectName, resultsDbId, runGuid);
	}
	private native String jniProjectGetResultsDbRunDescription(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;
	
	public String projectSetResultsDbRunDescription(String projectName, String resultsDbId, String runGuid, String runDescription) throws ScapaJapiException
	{
		return jniProjectSetResultsDbRunDescription(projectName, resultsDbId, runGuid, runDescription);
	}
	private native String jniProjectSetResultsDbRunDescription(String projectName, String resultsDbId, String runGuid, String runDescription) throws ScapaJapiException;
	
	public String projectGetResultsDbRunParentRun(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetResultsDbRunParentRun(projectName, resultsDbId, runGuid);
	}
	private native String jniProjectGetResultsDbRunParentRun(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;

	public String [] projectGetResultsDbChildRuns(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetResultsDbChildRuns(projectName, resultsDbId, runGuid));
	}
	private native String jniProjectGetResultsDbChildRuns(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;
	
	public int projectGetResultsDbChildRunsCount(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetResultsDbChildRunsCount(projectName, resultsDbId, runGuid);
	}
	private native int jniProjectGetResultsDbChildRunsCount(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;
	
	public String projectGetResultsDbRunSnapshot(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetResultsDbRunSnapshot(projectName, resultsDbId, runGuid);
	}
	private native String jniProjectGetResultsDbRunSnapshot(String projectName, String resultsDbId, String runGuid) throws ScapaJapiException;

	public String projectDeleteResultsDbSnapshot(String projectName, String resultsDbId, String snapshotId, boolean alsoDeleteRuns) throws ScapaJapiException
	{
		return jniProjectDeleteResultsDbSnapshot(projectName, resultsDbId, snapshotId, alsoDeleteRuns);
	}
	private native String jniProjectDeleteResultsDbSnapshot(String projectName, String resultsDbId, String snapshotId, boolean alsoDeleteRuns) throws ScapaJapiException;

	
	
	public String [] projectGetComponents(String projectName) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetComponents(projectName));
	}
	private native String jniProjectGetComponents(String projectName) throws ScapaJapiException;
	
	public String [] projectGetComponentTypes(String projectName) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetComponentTypes(projectName));
	}
	private native String jniProjectGetComponentTypes(String projectName) throws ScapaJapiException;
	
	public String projectDeleteComponent(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectDeleteComponent(projectName, componentId);
	}
	private native String jniProjectDeleteComponent(String projectName, String componentId) throws ScapaJapiException;

	
	public String projectGetComponentType(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentType(projectName, componentId);
	}
	private native String jniProjectGetComponentType(String projectName, String componentId) throws ScapaJapiException;
	
	public void projectSetComponentType(String projectName, String componentId, String type) throws ScapaJapiException
	{
		jniProjectSetComponentType(projectName, componentId, type);
	}
	private native int jniProjectSetComponentType(String projectName, String componentId, String type) throws ScapaJapiException;
	
	
	public String projectGetComponentName(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentName(projectName, componentId);
	}
	private native String jniProjectGetComponentName(String projectName, String componentId) throws ScapaJapiException;

	
	public String projectSetComponentName(String projectName, String componentId, String componentName) throws ScapaJapiException
	{
		return jniProjectSetComponentName(projectName, componentId, componentName);
	}
	private native String jniProjectSetComponentName(String projectName, String componentId, String componentName) throws ScapaJapiException;

	
	public String projectGetComponentDescription(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentDescription(projectName, componentId);
	}
	private native String jniProjectGetComponentDescription(String projectName, String componentId) throws ScapaJapiException;

	
	public String projectSetComponentDescription(String projectName, String componentId, String componentDescription) throws ScapaJapiException
	{
		return jniProjectSetComponentDescription(projectName, componentId, componentDescription);
	}
	private native String jniProjectSetComponentDescription(String projectName, String componentId, String componentDescription) throws ScapaJapiException;

	
	public String projectGetComponentBehaviour(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentBehaviour(projectName, componentId);
	}
	private native String jniProjectGetComponentBehaviour(String projectName, String componentId) throws ScapaJapiException;

	public String projectSetComponentBehaviour(String projectName, String componentId, String behaviour) throws ScapaJapiException
	{
		return jniProjectSetComponentBehaviour(projectName, componentId, behaviour);
	}
	private native String jniProjectSetComponentBehaviour(String projectName, String componentId, String behaviour) throws ScapaJapiException;

	
	public String projectGetComponentBehaviourDigest(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentBehaviourDigest(projectName, componentId);
	}
	private native String jniProjectGetComponentBehaviourDigest(String projectName, String componentId) throws ScapaJapiException;

	public int projectGetComponentHint(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentHint(projectName, componentId);
	}
	private native int jniProjectGetComponentHint(String projectName, String componentId) throws ScapaJapiException;
	
	public void projectSetComponentHint(String projectName, String componentId, int hint) throws ScapaJapiException
	{
		jniProjectSetComponentHint(projectName, componentId, hint);
	}
	private native int jniProjectSetComponentHint(String projectName, String componentId, int hint) throws ScapaJapiException;
	
	public int projectGetComponentDeprecated(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentDeprecated(projectName, componentId);
	}
	private native int jniProjectGetComponentDeprecated(String projectName, String componentId) throws ScapaJapiException;

	public String projectGetComponentFolder(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentFolder(projectName, componentId);
	}
	private native String jniProjectGetComponentFolder(String projectName, String componentId) throws ScapaJapiException;

	public String projectSetComponentFolder(String projectName, String componentId, String folderId) throws ScapaJapiException
	{
		return jniProjectSetComponentFolder(projectName, componentId, folderId == null ? "" : folderId);
	}
	private native String jniProjectSetComponentFolder(String projectName, String componentId, String folderId) throws ScapaJapiException;
	
	public String projectGetComponentsFolderFolder(String projectName, String folderId) throws ScapaJapiException
	{
		return jniProjectGetComponentsFolderFolder(projectName, folderId);
	}
	private native String jniProjectGetComponentsFolderFolder(String projectName, String folderId) throws ScapaJapiException;

	public String projectSetComponentsFolderFolder(String projectName, String folderId, String parentFolderId) throws ScapaJapiException
	{
		return jniProjectSetComponentsFolderFolder(projectName, folderId == null ? "" : folderId, parentFolderId == null ? "" : parentFolderId);
	}
	private native String jniProjectSetComponentsFolderFolder(String projectName, String folderId, String parentFolderId) throws ScapaJapiException;

	
	public int projectCreateCustomTemplate(String projectName, String componentId, String templatesFolderId) throws ScapaJapiException
	{
		return jniProjectCreateCustomTemplate(projectName, componentId, templatesFolderId == null ? "" : templatesFolderId);
	}
	private native int jniProjectCreateCustomTemplate(String projectName, String componentId, String templatesFolderId) throws ScapaJapiException;


	public String [] projectGetWorkflowPlaceholderNames(String projectName, String workflowId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetWorkflowPlaceholderNames(projectName, workflowId).trim());
	}
	private native String jniProjectGetWorkflowPlaceholderNames(String projectName, String workflowId) throws ScapaJapiException;
	
	
	public String projectGetTestComponentMapping(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestComponentMapping(projectName, testId);
	}
	private native String jniProjectGetTestComponentMapping(String projectName, String testId) throws ScapaJapiException;
	
	
	public String projectMapTestComponent(String projectName, String testId, String componentId) throws ScapaJapiException
	{
		return jniProjectMapTestComponent(projectName, testId, componentId);
	}
	private native String jniProjectMapTestComponent(String projectName, String testId, String componentId) throws ScapaJapiException;
	
	
	public String projectGetPlaceholderComponentMapping(String projectName, String workflowComponentMappingId, String placeholderName) throws ScapaJapiException
	{
		return jniProjectGetPlaceholderComponentMapping(projectName, workflowComponentMappingId, placeholderName);
	}
	private native String jniProjectGetPlaceholderComponentMapping(String projectName, String workflowComponentMappingId, String placeholderName) throws ScapaJapiException;

	
	public String projectMapPlaceholderComponent(String projectName, String workflowComponentMappingId, String placeholderName, String componentId) throws ScapaJapiException
	{
		return jniProjectMapPlaceholderComponent(projectName, workflowComponentMappingId, placeholderName, componentId);
	}
	private native String jniProjectMapPlaceholderComponent(String projectName, String workflowComponentMappingId, String placeholderName, String componentId) throws ScapaJapiException;
	
	
	public String projectGetComponentForMapping(String projectName, String componentMappingId) throws ScapaJapiException
	{
		return jniProjectGetComponentForMapping(projectName, componentMappingId);
	}
	private native String jniProjectGetComponentForMapping(String projectName, String componentMappingId) throws ScapaJapiException;

	
	public int projectGetComponentMappingCount(String projectName, String componentId) throws ScapaJapiException
	{
		return jniProjectGetComponentMappingCount(projectName, componentId);
	}
	private native int jniProjectGetComponentMappingCount(String projectName, String componentId) throws ScapaJapiException;
	
	public String [] projectGetComponentMappingTests(String projectName, String componentId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetComponentMappingTests(projectName, componentId).trim());
	}
	private native String jniProjectGetComponentMappingTests(String projectName, String componentId) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public String [] projectGetBehaviourMappingWorkflowPlaceholderNames(String projectName, String behaviourMappingId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetBehaviourMappingWorkflowPlaceholderNames(projectName, behaviourMappingId).trim());
	}
	private native String jniProjectGetBehaviourMappingWorkflowPlaceholderNames(String projectName, String behaviourMappingId) throws ScapaJapiException;


	/**
	 * @deprecated
	 */
	public String projectGetSnapshotBehaviourMapping(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotBehaviourMapping(projectName, snapshotId);
	}
	private native String jniProjectGetSnapshotBehaviourMapping(String projectName, String snapshotId) throws ScapaJapiException;


	/**
	 * @deprecated
	 */
	public String projectGetPlaceholderBehaviourMapping(String projectName, String workflowBehaviourMappingId, String placeholderName) throws ScapaJapiException
	{
		return jniProjectGetPlaceholderBehaviourMapping(projectName, workflowBehaviourMappingId, placeholderName);
	}
	private native String jniProjectGetPlaceholderBehaviourMapping(String projectName, String workflowBehaviourMappingId, String placeholderName) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectGetBehaviourMappingType(String projectName, String behaviourMappingId) throws ScapaJapiException
	{
		return jniProjectGetBehaviourMappingType(projectName, behaviourMappingId);
	}
	private native String jniProjectGetBehaviourMappingType(String projectName, String behaviourMappingId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectGetBehaviourMappingName(String projectName, String behaviourMappingId) throws ScapaJapiException
	{
		return jniProjectGetBehaviourMappingName(projectName, behaviourMappingId);
	}
	private native String jniProjectGetBehaviourMappingName(String projectName, String behaviourMappingId) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public String projectGetBehaviourForMapping(String projectName, String behaviourMappingId) throws ScapaJapiException
	{
		return jniProjectGetBehaviourForMapping(projectName, behaviourMappingId);
	}
	private native String jniProjectGetBehaviourForMapping(String projectName, String behaviourMappingId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectGetBehaviourBehaviour(String projectName, String behaviourId) throws ScapaJapiException
	{
		return jniProjectGetBehaviourBehaviour(projectName, behaviourId);
	}
	private native String jniProjectGetBehaviourBehaviour(String projectName, String behaviourId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectRunSnapshot(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectRunSnapshot(projectName, snapshotId);
	}
	private native String jniProjectRunSnapshot(String projectName, String snapshotId) throws ScapaJapiException;
	
	
	public String projectRunTest(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectRunTest(projectName, testId);
	}
	private native String jniProjectRunTest(String projectName, String testId) throws ScapaJapiException;
	

	/**
	 * @deprecated
	 */
	public String [] projectGetSnapshotRuns(String projectName, String snapshotId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetSnapshotRuns(projectName, snapshotId));
	}
	private native String jniProjectGetSnapshotRuns(String projectName, String snapshotId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public int projectGetSnapshotRunsCount(String projectName, String snapshotId) throws ScapaJapiException
	{
		return jniProjectGetSnapshotRunsCount(projectName, snapshotId);
	}
	private native int jniProjectGetSnapshotRunsCount(String projectName, String snapshotId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectDeleteSnapshotRun(String projectName, String snapshotId, String runGuid) throws ScapaJapiException
	{
		return jniProjectDeleteSnapshotRun(projectName, snapshotId, runGuid);
	}
	private native String jniProjectDeleteSnapshotRun(String projectName, String snapshotId, String runGuid) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public String projectGetSnapshotRunName(String projectName, String snapshotId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetSnapshotRunName(projectName, snapshotId, runGuid);
	}
	private native String jniProjectGetSnapshotRunName(String projectName, String snapshotId, String runGuid) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectSetSnapshotRunName(String projectName, String snapshotId, String runGuid, String runName) throws ScapaJapiException
	{
		return jniProjectSetSnapshotRunName(projectName, snapshotId, runGuid, runName);
	}
	private native String jniProjectSetSnapshotRunName(String projectName, String snapshotId, String runGuid, String runName) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectGetSnapshotRunDescription(String projectName, String snapshotId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetSnapshotRunDescription(projectName, snapshotId, runGuid);
	}
	private native String jniProjectGetSnapshotRunDescription(String projectName, String snapshotId, String runGuid) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String projectSetSnapshotRunDescription(String projectName, String snapshotId, String runGuid, String runDescription) throws ScapaJapiException
	{
		return jniProjectSetSnapshotRunDescription(projectName, snapshotId, runGuid, runDescription);
	}
	private native String jniProjectSetSnapshotRunDescription(String projectName, String snapshotId, String runGuid, String runDescription) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String [] projectGetSnapshotChildRuns(String projectName, String snapshotId, String runGuid) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetSnapshotChildRuns(projectName, snapshotId, runGuid));
	}
	private native String jniProjectGetSnapshotChildRuns(String projectName, String snapshotId, String runGuid) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public int projectGetSnapshotChildRunsCount(String projectName, String snapshotId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetSnapshotChildRunsCount(projectName, snapshotId, runGuid);
	}
	private native int jniProjectGetSnapshotChildRunsCount(String projectName, String snapshotId, String runGuid) throws ScapaJapiException;
	

	/**
	 * @deprecated
	 */
	public String [] projectGetTestRuns(String projectName, String testId) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetTestRuns(projectName, testId));
	}
	private native String jniProjectGetTestRuns(String projectName, String testId) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public int projectGetTestRunsCount(String projectName, String testId) throws ScapaJapiException
	{
		return jniProjectGetTestRunsCount(projectName, testId);
	}
	private native int jniProjectGetTestRunsCount(String projectName, String testId) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public String projectDeleteTestRun(String projectName, String testId, String runGuid) throws ScapaJapiException
	{
		return jniProjectDeleteTestRun(projectName, testId, runGuid);
	}
	private native String jniProjectDeleteTestRun(String projectName, String testId, String runGuid) throws ScapaJapiException;

	
	/**
	 * @deprecated
	 */
	public String projectGetTestRunName(String projectName, String testId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetTestRunName(projectName, testId, runGuid);
	}
	private native String jniProjectGetTestRunName(String projectName, String testId, String runGuid) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public String projectSetTestRunName(String projectName, String testId, String runGuid, String runName) throws ScapaJapiException
	{
		return jniProjectSetTestRunName(projectName, testId, runGuid, runName);
	}
	private native String jniProjectSetTestRunName(String projectName, String testId, String runGuid, String runName) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public String projectGetTestRunDescription(String projectName, String testId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetTestRunDescription(projectName, testId, runGuid);
	}
	private native String jniProjectGetTestRunDescription(String projectName, String testId, String runGuid) throws ScapaJapiException;
	
	/**
	 * @deprecated
	 */
	public String projectSetTestRunDescription(String projectName, String testId, String runGuid, String runDescription) throws ScapaJapiException
	{
		return jniProjectSetTestRunDescription(projectName, testId, runGuid, runDescription);
	}
	private native String jniProjectSetTestRunDescription(String projectName, String testId, String runGuid, String runDescription) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public String [] projectGetTestChildRuns(String projectName, String testId, String runGuid) throws ScapaJapiException
	{
		return ScapaJapi.string2StringArray(jniProjectGetTestChildRuns(projectName, testId, runGuid));
	}
	private native String jniProjectGetTestChildRuns(String projectName, String testId, String runGuid) throws ScapaJapiException;
	
	
	/**
	 * @deprecated
	 */
	public int projectGetTestChildRunsCount(String projectName, String testId, String runGuid) throws ScapaJapiException
	{
		return jniProjectGetTestChildRunsCount(projectName, testId, runGuid);
	}
	private native int jniProjectGetTestChildRunsCount(String projectName, String testId, String runGuid) throws ScapaJapiException;
	
	
	public ScapaJapiDatabaseConnection stppdbFileDatabaseConnect(String stppdbFilePath) throws ScapaJapiException
	{
		ScapaJapiDatabaseConnection conn = new ScapaJapiDatabaseConnectionStppdbFile(this, stppdbFilePath);
		return (conn.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? conn : null;
	}

	public ScapaJapiDatabaseConnection projectDatabaseConnect(String projectName) throws ScapaJapiException
	{
		ScapaJapiDatabaseConnection conn = new ScapaJapiDatabaseConnectionProject(this, projectName);
		return (conn.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? conn : null;
	}

	/**
	 * @deprecated
	 */
	public ScapaJapiDatabaseConnection projectSnapshotDatabaseConnect(String projectName, String snapshotId) throws ScapaJapiException
	{
		ScapaJapiDatabaseConnection conn = new ScapaJapiDatabaseConnectionProjectSnapshot(this, projectName, snapshotId);
		return (conn.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? conn : null;
	}

	/**
	 * @deprecated
	 */
	public ScapaJapiDatabaseConnection projectTestDatabaseConnect(String projectName, String testId) throws ScapaJapiException
	{
		ScapaJapiDatabaseConnection conn = new ScapaJapiDatabaseConnectionProjectTest(this, projectName, testId);
		return (conn.create() == ScapaJapi.SCAPAAPI_SUCCESS) ? conn : null;
	}
}
