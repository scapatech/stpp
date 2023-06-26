#ifndef __SCAPAAPI_H__
#define __SCAPAAPI_H__

static const unsigned short SHINT_TRAN = 5;

#ifdef __cplusplus  
extern "C" {  // only need to export C interface if used by C++ source code  
#endif  

	// API
	__declspec(dllimport) int SetLogLevel(int level);
	__declspec(dllimport) int StdSetLogLevel(int level);

	__declspec(dllimport) int GetLogLevel(unsigned int* level);
	__declspec(dllimport) int StdGetLogLevel(unsigned int* level);

	__declspec(dllimport) int SetLogArgMaxLen(int maxLen);
	__declspec(dllimport) int StdSetLogArgMaxLen(int maxLen);

	__declspec(dllimport) int GetLogArgMaxLen(unsigned int* maxLen);
	__declspec(dllimport) int StdGetLogArgMaxLen(unsigned int* maxLen);

	__declspec(dllimport) int Log(char* msg, int type);
	__declspec(dllimport) int StdLog(char* msg, int type);

	__declspec(dllimport) int SetConnectBackPort(int port);
	__declspec(dllimport) int StdSetConnectBackPort(int port);

	__declspec(dllimport) int GetErrorMessage(int errorID, char* msg, unsigned int* capacity);
	__declspec(dllimport) int StdGetErrorMessage(int errorID, char* msg, unsigned int* capacity);

	__declspec(dllimport) int GetErrTypeName(int errType, char* name, unsigned int* capacity);
	__declspec(dllimport) int StdGetErrTypeName(int errType, char* name, unsigned int* capacity);

	__declspec(dllimport) int DumpToFile(char* filePath, char* fileContent, int overwrite, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDumpToFile(char* filePath, char* fileContent, int overwrite, int* errId, int* errMsgLen);

	__declspec(dllimport) int ShNewKey(char* sec, char* key, unsigned int* keyCap, int* errId, int* errMsgLen);
	__declspec(dllimport) int ShCacheKey(char* id, char* key, int* iKey, int* errId, int* errMsgLen);
	__declspec(dllimport) int ShCap(unsigned int len, unsigned int* cap, int* errId, int* errMsgLen);
	__declspec(dllimport) int ShIn(int iKey, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen);
	__declspec(dllimport) int ShOut(int iKey, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen);
	__declspec(dllimport) int ShInIntrnl(short type, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen);
	__declspec(dllimport) int ShOutIntrnl(short type, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen);

	// Controller
	__declspec(dllimport) int ControllerConnect(int* id, char* host, int port, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerConnect(int* id, char* host, int port, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerDisconnect(int id, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerDisconnect(int id, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerPing(int id, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerPing(int id, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerValidateEngineDistribution(int id, char* engineDistribution, char* engineDistributionReport, unsigned int* engineDistributionReportCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerValidateEngineDistribution(int id, char* engineDistribution, char* engineDistributionReport, unsigned int* engineDistributionReportCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerLog(int id, char* msg, int type, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerLog(int id, char* msg, int type, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerRunSnapshot(int id, char* snapshotPath, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerRunSnapshot(int id, char* snapshotPath, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerRunResultsDbSnapshot(int id, char* resultsDbPath, char* snapshotId, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerRunResultsDbSnapshot(int id, char* resultsDbPath, char* snapshotId, char* runId, unsigned int* runIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerUpgrade(int id, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerUpgrade(int id, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerNeedsUpgrade(int id, int* needsUpgrade, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerNeedsUpgrade(int id, int* needsUpgrade, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerIsLocal(int id, unsigned int* isLocal, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerNeedsUpgrade(int id, int* needsUpgrade, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSynchExecCommand(int id, char* cmd, char* workingDir, int exitCodeValidator, int* exitCode, char* output, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSynchExecCommand(int id, char* cmd, char* workingDir, int exitCodeValidator, int* exitCode, char* output, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetSecurityStatus(int id, int local, int* securityStatus, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetSecurityStatus(int id, int local, int* securityStatus, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerChangePwd(int id, char* pwd, char* newPwd, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerChangePwd(int id, char* pwd, char* newPwd, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetPwdFileStatus(int id, int* pwdFileStatus, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetPwdFileStatus(int id, int* pwdFileStatus, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSetPwdFileStatus(int id, char* pwd, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSetPwdFileStatus(int id, char* pwd, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerLock(int id, int local, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerLock(int id, int local, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerUnlock(int id, int local, char* pwd, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerUnlock(int id, int local, char* pwd, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerAutoLock(int id, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerAutoLock(int id, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerAutoUnlock(int id, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerAutoUnlock(int id, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerCreateKey(int id, char* desc, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerCreateKey(int id, char* desc, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetKeys(int id, char* keysList, unsigned int* keysListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetKeys(int id, char* keysList, unsigned int* keysListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetKeyValue(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetKeyValue(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSetKeyDescription(int id, char* key, char* desc, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSetKeyDescription(int id, char* key, char* desc, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetKeyDescription(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetKeyDescription(int id, char* key, char* desc, unsigned int* descCapacity, int* errId, int* errMsgLen);
		
	__declspec(dllimport) int ControllerDeleteKey(int id, char* key, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerDeleteKey(int id, char* key, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerExportKey(int id, char* key, char* pwd, char* keyData, unsigned int* keyDataCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerExportKey(int id, char* key, char* pwd, char* keyData, unsigned int* keyDataCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerImportKey(int id, char* keyData, char* desc, char* pwd, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerImportKey(int id, char* keyData, char* desc, char* pwd, char* key, unsigned int* keyCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerEncrypt(int id, char* key, char* plainText, char* encrypted, unsigned int* encryptedCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerEncrypt(int id, char* key, char* plainText, char* encrypted, unsigned int* encryptedCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerDecrypt(int id, char* key, char* encrypted, char* decrypted, unsigned int* decryptedCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerDecrypt(int id, char* key, char* encrypted, char* decrypted, unsigned int* decryptedCapacity, int* errId, int* errMsgLen);

	// Mediators
	__declspec(dllimport) int ControllerGetConnectors(int id, char* connectorIdsList, unsigned int* connectorIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetConnectors(int id, char* connectorIdsList, unsigned int* connectorIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetCollators(int id, char* connectorId, char* collatorIdsList, unsigned int* collatorIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetCollators(int id, char* connectorId, char* collatorIdsList, unsigned int* collatorIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetMediators(int id, char* connectorId, char* mediatorIdsList, unsigned int* mediatorIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetMediators(int id, char* connectorId, char* mediatorIdsList, unsigned int* mediatorIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetMediatorName(int id, char* connectorId, char* mediatorId, char* mediatorName, unsigned int* mediatorNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetMediatorName(int id, char* connectorId, char* mediatorId, char* mediatorName, unsigned int* mediatorNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetMediatorDescription(int id, char* connectorId, char* mediatorId, char* mediatorDescription, unsigned int* mediatorDescriptionCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetMediatorDescription(int id, char* connectorId, char* mediatorId, char* mediatorDescription, unsigned int* mediatorDescriptionCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetMediatorIsCollator(int id, char* connectorId, char* mediatorId, int* isCollator, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetMediatorIsCollator(int id, char* connectorId, char* mediatorId, int* isCollator, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetMediatorIsStoppable(int id, char* connectorId, char* mediatorId, int* isStoppable, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetMediatorIsStoppable(int id, char* connectorId, char* mediatorId, int* isStoppable, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetMediatorIsTimeable(int id, char* connectorId, char* mediatorId, int* isTimeable, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetMediatorIsTimeable(int id, char* connectorId, char* mediatorId, int* isTimeable, int* errId, int* errMsgLen);

	
	// Workspace
	__declspec(dllimport) int ControllerGetWorkspace(int id, char* workspace, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetWorkspace(int id, char* workspace, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerCreateFolder(int id, char* path, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerCreateFolder(int id, char* path, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerDeleteFolder(int id, char* path, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerDeleteFolder(int id, char* path, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetProjectFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetProjectFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetProjectFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetProjectFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerCreateProject(int id, char* projectName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerCreateProject(int id, char* projectName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerDeleteProject(int id, char* projectName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerDeleteProject(int id, char* projectName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerRenameProject(int id, char* projectName, char* projectNewName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerRenameProject(int id, char* projectName, char* projectNewName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetTaskFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetTaskFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetTaskFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetTaskFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetTask(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetTask(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetTaskTemplatised(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetTaskTemplatised(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetTaskApplication(int id, char* path, char* application, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetTaskApplication(int id, char* path, char* application, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetResultsFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetResultsFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetResultsFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetResultsFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerDeleteResultsFile(int id, char* path, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerDeleteResultsFile(int id, char* path, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetFileLastModifiedTime(int id, char* path, long long* fileLastModifiedTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetFileLastModifiedTime(int id, char* path, long long* fileLastModifiedTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetRunningTestFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetRunningTestFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerGetRunningTestFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerGetRunningTestFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen);


	// Project
	__declspec(dllimport) int ProjectCreateWorkflow(int id, char* projectName, char* workflowName, char* workflowId, unsigned int* workflowIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectCreateWorkflow(int id, char* projectName, char* workflowName, char* workflowId, unsigned int* workflowIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectCreateScenario(int id, char* projectName, char* scenarioName, char* scenarioBehaviour, char* scenarioId, unsigned int* scenarioIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectCreateScenario(int id, char* projectName, char* scenarioName, char* scenarioBehaviour, char* scenarioId, unsigned int* scenarioIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectCreateTest(int id, char* projectName, char* testName, char* testId, unsigned int* testIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectCreateTest(int id, char* projectName, char* testName, char* testId, unsigned int* testIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectDeleteTest(int id, char* projectName, char* testId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectDeleteTest(int id, char* projectName, char* testId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectRunTest(int id, char* projectName, char* testId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectRunTest(int id, char* projectName, char* testId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestRuns(int id, char* projectName, char* testId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestRuns(int id, char* projectName, char* testId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestRunsCount(int id, char* projectName, char* testId, unsigned int* runsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestRunsCount(int id, char* projectName, char* testId, unsigned int* runsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectDeleteTestRun(int id, char* projectName, char* testId, char* runGuid, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectDeleteTestRun(int id, char* projectName, char* testId, char* runGuid, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestChildRuns(int id, char* projectName, char* testId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestChildRuns(int id, char* projectName, char* testId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestChildRunsCount(int id, char* projectName, char* testId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestChildRunsCount(int id, char* projectName, char* testId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestSnapshots(int id, char* projectName, char* testId, char* snapshotIdsList, unsigned int* snapshotIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestSnapshots(int id, char* projectName, char* testId, char* snapshotIdsList, unsigned int* snapshotIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestSnapshotsCount(int id, char* projectName, char* testId, unsigned int* testSnaphotsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestSnapshotsCount(int id, char* projectName, char* testId, unsigned int* testSnaphotsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, unsigned int* snapshotNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, unsigned int* snapshotNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, unsigned int* snapshotDescriptionCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, unsigned int* snapshotDescriptionCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotComponentWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotComponentWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotEngineHost(int id, char* projectName, char* snapshotId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotEngineHost(int id, char* projectName, char* snapshotId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotEnginePort(int id, char* projectName, char* snapshotId, unsigned int* enginePort, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotEnginePort(int id, char* projectName, char* snapshotId, unsigned int* enginePort, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int ProjectGetSnapshotLogLevel(int id, char* projectName, char* snapshotId, unsigned int* logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotLogLevel(int id, char* projectName, char* snapshotId, unsigned int* logLevel, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int ProjectDeleteSnapshot(int id, char* projectName, char* snapshotId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectDeleteSnapshot(int id, char* projectName, char* snapshotId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectTakeTestSnapshot(int id, char* projectName, char* testId, char* snapshotId, unsigned int* snapshotIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectTakeTestSnapshot(int id, char* projectName, char* testId, char* snapshotId, unsigned int* snapshotIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetWorkflows(int id, char* projectName, char* workflowIdsList, unsigned int* workflowIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetWorkflows(int id, char* projectName, char* workflowIdsList, unsigned int* workflowIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetWorkflowsCount(int id, char* projectName, unsigned int* workflowsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetWorkflowsCount(int id, char* projectName, unsigned int* workflowsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetScenarios(int id, char* projectName, char* scenarioIdsList, unsigned int* scenarioIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetScenarios(int id, char* projectName, char* scenarioIdsList, unsigned int* scenarioIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetScenariosCount(int id, char* projectName, unsigned int* scenariosCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetScenariosCount(int id, char* projectName, unsigned int* scenariosCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectFolderCreateComponent(int id, char* projectName, char* folderId, char* componentName, char* componentBehaviour, int componentHint, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectFolderCreateComponent(int id, char* projectName, char* folderId, char* componentName, char* componentBehaviour, int componentHint, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectFolderGetComponents(int id, char* projectName, char* folderId, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectFolderGetComponents(int id, char* projectName, char* folderId, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectFolderGetComponentsCount(int id, char* projectName, char* folderId, unsigned int* componentsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectFolderGetComponentsCount(int id, char* projectName, char* folderId, unsigned int* componentsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTests(int id, char* projectName, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTests(int id, char* projectName, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestsCount(int id, char* projectName, int* testsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestsCount(int id, char* projectName, int* testsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestName(int id, char* projectName, char* testId, char* testName, unsigned int* testNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestName(int id, char* projectName, char* testId, char* testName, unsigned int* testNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestName(int id, char* projectName, char* testId, char* testName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestName(int id, char* projectName, char* testId, char* testName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestDescription(int id, char* projectName, char* testId, char* testDescription, unsigned int* testDescriptionCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestDescription(int id, char* projectName, char* testId, char* testDescription, unsigned int* testDescriptionCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestDescription(int id, char* projectName, char* testId, char* testDescription, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestDescription(int id, char* projectName, char* testId, char* testDescription, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestEnginePort(int id, char* projectName, char* testId, unsigned int* enginePort, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestEnginePort(int id, char* projectName, char* testId, unsigned int* enginePort, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestEnginePort(int id, char* projectName, char* testId, int enginePort, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestEnginePort(int id, char* projectName, char* testId, int enginePort, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestLogLevel(int id, char* projectName, char* testId, unsigned int* logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestLogLevel(int id, char* projectName, char* testId, unsigned int* logLevel, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestLogLevel(int id, char* projectName, char* testId, int logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestLogLevel(int id, char* projectName, char* testId, int logLevel, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestWaitTime(int id, char* projectName, char* testId, int waitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestWaitTime(int id, char* projectName, char* testId, int waitTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, unsigned int* resultsModeCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, unsigned int* resultsModeCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int ProjectGetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, unsigned int* resultsDbIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, unsigned int* resultsDbIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestComponentWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestComponentWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponents(int id, char* projectName, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponents(int id, char* projectName, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectDeleteComponent(int id, char* projectName, char* componentId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectDeleteComponent(int id, char* projectName, char* componentId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentType(int id, char* projectName, char* componentId, char* componentType, unsigned int* componentTypeCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentType(int id, char* projectName, char* componentId, char* componentType, unsigned int* componentTypeCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetComponentType(int id, char* projectName, char* componentId, char* componentType, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetComponentType(int id, char* projectName, char* componentId, char* componentType, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentName(int id, char* projectName, char* componentId, char* componentName, unsigned int* componentNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentName(int id, char* projectName, char* componentId, char* componentName, unsigned int* componentNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetComponentName(int id, char* projectName, char* componentId, char* componentName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetComponentName(int id, char* projectName, char* componentId, char* componentName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, unsigned int* componentDescriptionCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, unsigned int* componentDescriptionCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, unsigned int* componentBehaviourCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, unsigned int* componentBehaviourCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentBehaviourSize(int id, char* projectName, char* componentId, unsigned int* behaviourSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentBehaviourSize(int id, char* projectName, char* componentId, unsigned int* behaviourSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentBehaviourDigest(int id, char* projectName, char* componentId, char* componentBehaviourDigest, unsigned int* componentBehaviourDigestCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentBehaviourDigest(int id, char* projectName, char* componentId, char* componentBehaviourDigest, unsigned int* componentBehaviourDigestCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentTypes(int id, char* projectName, char* componentTypesList, unsigned int* componentTypesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentTypes(int id, char* projectName, char* componentTypesList, unsigned int* componentTypesListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentHint(int id, char* projectName, char* componentId, unsigned int* componentHint, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentHint(int id, char* projectName, char* componentId, unsigned int* componentHint, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetComponentHint(int id, char* projectName, char* componentId, int componentHint, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetComponentHint(int id, char* projectName, char* componentId, int componentHint, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentFolder(int id, char* projectName, char* componentId, char* componentFolder, unsigned int* componentFolderCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentFolder(int id, char* projectName, char* componentId, char* componentFolder, unsigned int* componentFolderCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetComponentFolder(int id, char* projectName, char* componentId, char* componentFolder, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetComponentFolder(int id, char* projectName, char* componentId, char* componentFolder, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectCreateCustomTemplate(int id, char* projectName, char* componentId, char* templatesFolderId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectCreateCustomTemplate(int id, char* projectName, char* componentId, char* templatesFolderId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetWorkflowPlaceholderNames(int id, char* projectName, char* workflowId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetWorkflowPlaceholderNames(int id, char* projectName, char* workflowId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetTestComponentMapping(int id, char* projectName, char* testId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetTestComponentMapping(int id, char* projectName, char* testId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectMapTestComponent(int id, char* projectName, char* testId, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectMapTestComponent(int id, char* projectName, char* testId, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetPlaceholderComponentMapping(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetPlaceholderComponentMapping(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectMapPlaceholderComponent(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectMapPlaceholderComponent(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentForMapping(int id, char* projectName, char* componentMappingId, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentForMapping(int id, char* projectName, char* componentMappingId, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentMappingCount(int id, char* projectName, char* componentId, unsigned int* componentMappingCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentMappingCount(int id, char* projectName, char* componentId, unsigned int* componentMappingCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetComponentMappingTests(int id, char* projectName, char* componentId, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetComponentMappingTests(int id, char* projectName, char* componentId, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetBehaviourMappingWorkflowPlaceholderNames(int id, char* projectName, char* behaviourMappingId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetBehaviourMappingWorkflowPlaceholderNames(int id, char* projectName, char* behaviourMappingId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotBehaviourMapping(int id, char* projectName, char* snapshotId, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotBehaviourMapping(int id, char* projectName, char* snapshotId, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetPlaceholderBehaviourMapping(int id, char* projectName, char* workflowBehaviourMappingId, char* placeholderName, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetPlaceholderBehaviourMapping(int id, char* projectName, char* workflowBehaviourMappingId, char* placeholderName, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetBehaviourMappingType(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingType, unsigned int* behaviourMappingTypeCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetBehaviourMappingType(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingType, unsigned int* behaviourMappingTypeCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetBehaviourMappingName(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingName, unsigned int* behaviourMappingNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetBehaviourMappingName(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingName, unsigned int* behaviourMappingNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetBehaviourForMapping(int id, char* projectName, char* behaviourMappingId, char* behaviourId, unsigned int* behaviourIdCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetBehaviourForMapping(int id, char* projectName, char* behaviourMappingId, char* behaviourId, unsigned int* behaviourIdCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetBehaviourBehaviour(int id, char* projectName, char* behaviourId, char* behaviour, unsigned int* behaviourCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetBehaviourBehaviour(int id, char* projectName, char* behaviourId, char* behaviour, unsigned int* behaviourCapacity, int* errId, int* errMsgLen);

	
	
	__declspec(dllimport) int ProjectRunSnapshot(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectRunSnapshot(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotRuns(int id, char* projectName, char* snapshotId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotRuns(int id, char* projectName, char* snapshotId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotRunsCount(int id, char* projectName, char* snapshotId, unsigned int* runsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotRunsCount(int id, char* projectName, char* snapshotId, unsigned int* runsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectDeleteSnapshotRun(int id, char* projectName, char* snapshotId, char* runGuid, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectDeleteSnapshotRun(int id, char* projectName, char* snapshotId, char* runGuid, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectSetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectSetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotChildRuns(int id, char* projectName, char* snapshotId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotChildRuns(int id, char* projectName, char* snapshotId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ProjectGetSnapshotChildRunsCount(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdProjectGetSnapshotChildRunsCount(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen);



	// Controller Snapshot Queries
	__declspec(dllimport) int ControllerSnapshotQueryCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* query, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* query, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotNamedSegmentsTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotNamedSegmentsTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotPeriodicTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotPeriodicTimingsReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotNamedSegmentsSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotNamedSegmentsSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotPeriodicSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotPeriodicSamplesReportCreate(int controllerID, int* queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryDestroy(int queryID, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryDestroy(int queryID, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotUpdate(int controllerId, char* projectName, char* snapshotId, char* sql, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotUpdate(int controllerId, char* projectName, char* snapshotId, char* sql, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetSQLSize(int queryID, unsigned int* sqlSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetSQLSize(int queryID, unsigned int* sqlSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerSnapshotQueryGetSQL(int queryId, char* sql, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerSnapshotQueryGetSQL(int queryId, char* sql, unsigned int* capacity, int* errId, int* errMsgLen);

	// ControllerTasks
	__declspec(dllimport) int ControllerTaskCreate(int controllerID, int* taskId, char* behaviour, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskCreate(int controllerID, int* taskId, char* behaviour, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskCreateEmpty(int controllerID, int* taskId, char* connector, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskCreateEmpty(int controllerID, int* taskId, char* connector, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int ControllerTaskDestroy(int taskId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskDestroy(int taskId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskGetConnector(int taskId, char* connector, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskGetConnector(int taskId, char* connector, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskGetBehaviour(int taskId, char* behaviour, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskGetBehaviour(int taskId, char* behaviour, unsigned int* capacity, int* errId, int* errMsgLen);

	// ControllerTask Mediation
	__declspec(dllimport) int ControllerTaskMediate(int taskId, char* mediator, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediate(int taskId, char* mediator, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskAddMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskAddMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskReplaceMediatorParameter(int taskId, char* mediator, char* parameter, char* replacement, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskReplaceMediatorParameter(int taskId, char* mediator, char* parameter, char* replacement, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskRemoveMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskRemoveMediatorParameter(int taskId, char* mediator, char* parameter, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskRemoveAllMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskRemoveAllMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskResetMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskResetMediatorParameters(int taskId, char* mediator, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskUsingDefaultMediatorParameters(int taskId, char* mediator, int* usingDefaultParameters, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskUsingDefaultMediatorParameters(int taskId, char* mediator, int* usingDefaultParameters, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskGetMediatorParametersCount(int taskId, char* mediator, int* parametersCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskGetMediatorParametersCount(int taskId, char* mediator, int* parametersCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskGetMediatorParameter(int taskId, char* mediator, int index, char* parameterValue, unsigned int* parameterValueCapacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskGetMediatorParameter(int taskId, char* mediator, int index, char* parameterValue, unsigned int* parameterValueCapacity, int* errId, int* errMsgLen);

	// ControllerTask Mediation
	__declspec(dllimport) int ControllerTaskMediationCreateAndStart(int taskID, char* mediatorId, int* mediationId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationCreateAndStart(int taskID, char* mediatorId, int* mediationId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationDestroy(int mediationId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationDestroy(int mediationId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationStop(int mediationId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationStop(int mediationId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationAbort(int mediationId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationAbort(int mediationId, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationIsRunning(int mediationId, unsigned int* isRunning, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationIsRunning(int mediationId, unsigned int* isRunning, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationIsCompleted(int mediationId, unsigned int* isCompleted, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationIsCompleted(int mediationId, unsigned int* isCompleted, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationIsSuccess(int mediationId, unsigned int* isSuccess, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationIsSuccess(int mediationId, unsigned int* isSuccess, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationIsEffective(int mediationId, unsigned int* isEffective, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationIsEffective(int mediationId, unsigned int* isEffective, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationGetStatusMessageCount(int mediationId, unsigned int* statusMessageCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationGetStatusMessageCount(int mediationId, unsigned int* statusMessageCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationGetStatusMessages(int mediationId, int startIndex, int count, char* statusMessages, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationGetStatusMessages(int mediationId, int startIndex, int count, char* statusMessages, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationTimerStart(int mediationId, char* timerName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationTimerStart(int mediationId, char* timerName, int* errId, int* errMsgLen);

	__declspec(dllimport) int ControllerTaskMediationTimerStop(int mediationId, char* timerName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdControllerTaskMediationTimerStop(int mediationId, char* timerName, int* errId, int* errMsgLen);


	// TestController
	__declspec(dllimport) int TestControllerCreate(int controllerID, int* testID, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerCreate(int controllerID, int* testID, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerCreateInProc(int controllerID, int* testID, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerCreateInProc(int controllerID, int* testID, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConnect(int controllerID, int testControllerPort, int* testID, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConnect(int controllerID, int testControllerPort, int* testID, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetTestDefinition(int testControllerId, char* testDefinition, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetTestDefinition(int testControllerId, char* testDefinition, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerSetTestDefinition(int testControllerId, char* testDefinition, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerSetTestDefinition(int testControllerId, char* testDefinition, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetResultsDatabasePath(int testControllerId, char* path, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetResultsDatabasePath(int testControllerId, char* path, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetProjectSnapshotId(int testControllerID, char* projectName, char* snapshotId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetProjectSnapshotId(int testControllerID, char* projectName, char* snapshotId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetProjectTestId(int testControllerID, char* projectName, char* testId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetProjectTestId(int testControllerID, char* projectName, char* testId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetProjectName(int testControllerId, char* project, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetProjectName(int testControllerId, char* project, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetProjectTestId(int testControllerId, char* test, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetProjectTestId(int testControllerId, char* test, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetProjectResultsDatabaseId(int testControllerId, char* resultsDatabaseId, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetProjectResultsDatabaseId(int testControllerId, char* resultsDatabaseId, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureAddTestComponent(int testControllerID, int* testComponentID, char* name, char* task, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureAddTestComponent(int testControllerID, int* testComponentID, char* name, char* task, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureFromSTPPDB(int testControllerId, char* stppdbPath, int readOnly, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureFromSTPPDB(int testControllerId, char* stppdbPath, int readOnly, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureFromPTD(int testControllerID, char* ptd, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureFromPTD(int testControllerID, char* ptd, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureFromTask(int testControllerID, char* task, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureFromTask(int testControllerID, char* task, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetTestComponent(int testControllerId, int* componentId, char* name, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetTestComponent(int testControllerId, int* componentId, char* name, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetTestName(int testControllerId, char* testName, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetTestName(int testControllerId, char* testName, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetTestName(int testControllerId, char* testName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetTestName(int testControllerId, char* testName, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetInitialisationConcurrency(int testControllerId, int initialisationConcurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetInitialisationConcurrency(int testControllerId, int initialisationConcurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetFinalisationConcurrency(int testControllerId, int finalisationConcurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetFinalisationConcurrency(int testControllerId, int finalisationConcurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetEngineDistribution(int testControllerID, char* distribution, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetEngineDistribution(int testControllerID, char* distribution, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureEngineSetInstanceHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureEngineSetInstanceHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureEngineAddAgentHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureEngineAddAgentHost(int testControllerId, char* hostname, char* protocol, int port, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureEngineClearAgentHosts(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureEngineClearAgentHosts(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureEngineSetMultiProcess(int testControllerId, int multiProcess, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureEngineSetMultiProcess(int testControllerId, int multiProcess, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetTestComponentNames(int testControllerId, char* testComponentNames, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetTestComponentNames(int testControllerId, char* testComponentNames, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetRunGuid(int testControllerId, char* runGuid, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetRunGuid(int testControllerId, char* runGuid, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetRunGuid(int testControllerId, char* runGuid, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetRunGuid(int testControllerId, char* runGuid, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetParentRunGuid(int testControllerId, char* parentRunGuid, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetParentRunGuid(int testControllerId, char* parentRunGuid, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerConfigureSetParentRunGuid(int testControllerID, char* parentRunGuid, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerConfigureSetParentRunGuid(int testControllerID, char* parentRunGuid, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerStartTest(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerStartTest(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerStopTest(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerStopTest(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerWaitForInitialisation(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerWaitForInitialisation(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerWaitForStopRequested(int testControllerId, int timeout, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerWaitForStopRequested(int testControllerId, int timeout, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerWaitForStopCompleted(int testControllerId, int timeout, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerWaitForStopCompleted(int testControllerId, int timeout, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int TestControllerWaitForFinalisation(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerWaitForFinalisation(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerRunControlSequence(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerRunControlSequence(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerSegmentStart(int testControllerId, char* segmentName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerSegmentStart(int testControllerId, char* segmentName, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerSegmentFinish(int testControllerId, char* segmentName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerSegmentFinish(int testControllerId, char* segmentName, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetResultsDatabasePath(int testControllerId, char* path, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetResultsDatabasePath(int testControllerId, char* path, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerUpdateResultsDatabase(int testControllerId, char* sql, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerUpdateResultsDatabase(int testControllerId, char* sql, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerSetLogLevel(int id, int logLevel, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetLogLevel(int id, unsigned int* logLevel, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerLog(int testControllerId, char* msg, int type, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerLog(int testControllerId, char* msg, int type, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerAbortTest(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerAbortTest(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerDestroy(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerDestroy(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerDisconnect(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerDisconnect(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerStopAndDestroy(int testControllerId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerStopAndDestroy(int testControllerId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerGetRunning(int id, unsigned int interactive, unsigned int* running, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerGetRunning(int id, unsigned int interactive, unsigned int* running, int* errId, int* errMsgLen);

	// TestComponent
	__declspec(dllimport) int TestComponentConfigureDriveByConcurrency(int testComponentId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureDriveByConcurrency(int testComponentId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigureDriveByThroughput(int testComponentId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureDriveByThroughput(int testComponentId, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetPopulationSize(int testComponentId, unsigned int* populationSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetPopulationSize(int testComponentId, unsigned int* populationSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetPopulationExtra(int testComponentId, unsigned int* populationExtra, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetPopulationExtra(int testComponentId, unsigned int* populationExtra, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetSimulatedWaitTime(int testComponentId, unsigned int* simulatedWaitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetSimulatedWaitTime(int testComponentId, unsigned int* simulatedWaitTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetIsAutoRamp(int testComponentId, unsigned int* IsAutoRamp, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetIsAutoRamp(int testComponentId, unsigned int* IsAutoRamp, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetUserRampWait(int testComponentId, unsigned int* userRampWait, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetUserRampWait(int testComponentId, unsigned int* userRampWait, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetAutoRampMultiplier(int testComponentId, unsigned int* autoRampMultiplier, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetAutoRampMultiplier(int testComponentId, unsigned int* autoRampMultiplier, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurationGetTaskSequentialPickerStartIndex(int testComponentId, unsigned int* taskSequentialPickerStartIndex, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurationGetTaskSequentialPickerStartIndex(int testComponentId, unsigned int* taskSequentialPickerStartIndex, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurePopulationSize(int testComponentId, int populationSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurePopulationSize(int testComponentId, int populationSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigurePopulationExtra(int testComponentId, int populationExtra, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigurePopulationExtra(int testComponentId, int populationExtra, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigureSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigureUserRamp(int testComponentId, int userRampPeriod, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureUserRamp(int testComponentId, int userRampPeriod, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigureAutoRamp(int testComponentId, float autoRampMultiplier, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureAutoRamp(int testComponentId, float autoRampMultiplier, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigureTaskSequentialPickerStartIndex(int testComponentId, int taskSequentialPickerStartIndex, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureTaskSequentialPickerStartIndex(int testComponentId, int taskSequentialPickerStartIndex, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentConfigureTaskEditSetVariants(int testComponentId, char* parameterName, char* variantsList, char* listSeparator, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentConfigureTaskEditSetVariants(int testComponentId, char* parameterName, char* variantsList, char* listSeparator, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetDrivingConcurrency(int testComponentId, int concurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetDrivingConcurrency(int testComponentId, int concurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetDrivingPeriod(int testComponentId, int period, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetDrivingPeriod(int testComponentId, int period, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetSimulatedWaitTime(int testComponentId, int wait, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetConcurrencyAutoRampMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetConcurrencyAutoRampMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetConcurrencyUserRampPeriod(int testComponentId, int period, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetConcurrencyUserRampPeriod(int testComponentId, int period, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetScriptWaitMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetScriptWaitMultiplier(int testComponentId, float multiplier, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetDriveByConcurrency(int testComponentId, int driveByConcurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetDriveByConcurrency(int testComponentId, int driveByConcurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSetAutoRamp(int testComponentId, int autoRamp, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSetAutoRamp(int testComponentId, int autoRamp, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSegmentStart(int testComponentId, char* segmentName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSegmentStart(int testComponentId, char* segmentName, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentSegmentFinish(int testComponentId, char* segmentName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentSegmentFinish(int testComponentId, char* segmentName, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetDrivingConcurrency(int testComponentId, unsigned int* concurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetDrivingConcurrency(int testComponentId, unsigned int* concurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetDrivingPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetDrivingPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetSimulatedWaitTime(int testComponentId, unsigned int* wait, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetSimulatedWaitTime(int testComponentId, unsigned int* wait, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetConcurrencyAutoRampMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetConcurrencyAutoRampMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetConcurrencyUserRampPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetConcurrencyUserRampPeriod(int testComponentId, unsigned int* period, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetScriptWaitMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetScriptWaitMultiplier(int testComponentId, float* multiplier, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetDriveByConcurrency(int testComponentId, unsigned int* driveByConcurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetDriveByConcurrency(int testComponentId, unsigned int* driveByConcurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetAutoRamp(int testComponentId, unsigned int* autoRamp, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetAutoRamp(int testComponentId, unsigned int* autoRamp, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetInitialiseSuccessCount(int testComponentId, unsigned int* initialiseSuccessCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetInitialiseSuccessCount(int testComponentId, unsigned int* initialiseSuccessCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetFinaliseSuccessCount(int testComponentId, unsigned int* finaliseSuccessCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetFinaliseSuccessCount(int testComponentId, unsigned int* finaliseSuccessCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetConnector(int id, char* connector, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetConnector(int id, char* connector, unsigned int* capacity, int* errId, int* errMsgLen);

	// TestComponent Latest Real-Time Metrics
	__declspec(dllimport) int TestComponentGetLatestConcurrency(int id, char* timerName, unsigned int* concurrency, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetLatestConcurrency(int id, char* timerName, unsigned int* concurrency, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetLatestIterations(int id, char* timerName, unsigned int* iterationsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetLatestIterations(int id, char* timerName, unsigned int* iterationsCount, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetLatestResponseTimeStamp(int id, char* timerName, long long* timeStamp, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetLatestResponseTimeStamp(int id, char* timerName, long long* timeStamp, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetLatestResponseTime(int id, char* timerName, unsigned int* responseTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetLatestResponseTime(int id, char* timerName, unsigned int* responseTime, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentGetLatestResponseWait(int id, char* timerName, unsigned int* waitTime, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetLatestResponseWait(int id, char* timerName, unsigned int* waitTime, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int TestComponentGetLatestResponseFails(int id, char* timerName, unsigned int* apiFailsCount, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentGetLatestResponseFails(int id, char* timerName, unsigned int* apiFailsCount, int* errId, int* errMsgLen);


	// TestComponent Measurement/Analysis
	__declspec(dllimport) int TestComponentTakeMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float* measurement, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentTakeMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float* measurement, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestComponentAwaitMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float threshold, int isUpperLimit, int timeout, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestComponentAwaitMeasurement(int id, char* timerName, char* metric, char* aggregation, char* windowType, int windowSize, int enforceFullWindow, float threshold, int isUpperLimit, int timeout, int* errId, int* errMsgLen);

	// TestController Query
	__declspec(dllimport) int TestControllerQueryCreate(int testControllerID, int* queryID, char* query, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryCreate(int testControllerID, int* queryID, char* query, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryDestroy(int queryID, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryDestroy(int queryID, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetRowCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetColumnCount(int queryID, unsigned int* count, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetCellAsInt(int queryId, int row, int col, int* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetCellAsIntWithDefault(int queryId, int row, int col, int defaultValue, int* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetCellAsString(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetCellAsStringWithDefault(int queryId, int row, int col, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetCellAsFloat(int queryId, int row, int col, float* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetCellAsFloatWithDefault(int queryId, int row, int col, float defaultValue, float* cellValue, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetSerialisedResultSetSize(int queryID, unsigned int* serialisedResultSetSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetSerialisedResultSet(int queryId, char* serialisedResultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetJSONResultSetSize(int queryID, unsigned int* jsonResultSetSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetJSONResultSet(int queryId, char* jsonResultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int TestControllerQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonGridResultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetJSONGridResultSetSize(int queryID, int includeTitles, int includeTypes, int includeData, unsigned int* jsonGridResultSetSize, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int TestControllerQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonGridResultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdTestControllerQueryGetJSONGridResultSet(int queryId, int includeTitles, int includeTypes, int includeData, char* jsonGridResultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	
	// Database Connection
	__declspec(dllimport) int DatabaseConnectTestController(int testControllerId, int* connectionId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseConnectTestController(int testControllerId, int* connectionId, int* errId, int* errMsgLen);
	
	__declspec(dllimport) int DatabaseConnectStppdbFile(int controllerId, int* connectionId, char* stppdbFilePath, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseConnectStppdbFile(int controllerId, int* connectionId, char* stppdbFilePath, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseConnectProjectSnapshot(int controllerId, int* connectionId, char* projectName, char* snapshotId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseConnectProjectSnapshot(int controllerId, int* connectionId, char* projectName, char* snapshotId, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseConnectProjectTest(int controllerId, int* connectionId, char* projectName, char* testId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseConnectProjectTest(int controllerId, int* connectionId, char* projectName, char* testId, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseConnectProjectResultsDb(int controllerId, int* connectionId, char* projectName, char* resultsDbId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseConnectProjectResultsDb(int controllerId, int* connectionId, char* projectName, char* resultsDbId, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseConnectProject(int controllerId, int* connectionId, char* projectName, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseConnectProject(int controllerId, int* connectionId, char* projectName, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseDisconnect(int connectionId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseDisconnect(int connectionId, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseUpdate(int connectionId, char* sql, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseUpdate(int connectionId, char* sql, int* errId, int* errMsgLen);

	// Database Query
	__declspec(dllimport) int DatabaseQuery(int connectionId, int* queryId, char* sql, int update, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQuery(int connectionId, int* queryId, char* sql, int update, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultRefresh(int queryId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultRefresh(int queryId, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultDestroy(int queryId, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultDestroy(int queryId, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetRowCount(int queryId, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetRowCount(int queryId, unsigned int* count, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetColumnCount(int queryId, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetColumnCount(int queryId, unsigned int* count, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetColumnName(int queryId, int col, char* columnName, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetCellValue(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetCellValue(int queryId, int row, int col, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetCellValueWithDefault(int queryId, int row, int col, int indexOutOfBoundsTolerance, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetCellValueWithDefault(int queryId, int row, int col, int indexOutOfBoundsTolerance, char* defaultValue, char* cellValue, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetFormatted(int queryId, char* format, char* resultSet, unsigned int* capacity, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetFormatted(int queryId, char* format, char* resultSet, unsigned int* capacity, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetFormattedSize(int queryId, char* format, unsigned int* resultSetSize, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetFormattedSize(int queryId, char* format, unsigned int* resultSetSize, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryResultGetUpdateCount(int queryId, unsigned int* count, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryResultGetUpdateCount(int queryId, unsigned int* count, int* errId, int* errMsgLen);
	
	// Standard STPPDB Queries (Reports)
	__declspec(dllimport) int DatabaseQueryStppdbSegmentedTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryStppdbSegmentedTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryStppdbPeriodicTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryStppdbPeriodicTimings(int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryStppdbSegmentedSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryStppdbSegmentedSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);

	__declspec(dllimport) int DatabaseQueryStppdbPeriodicSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);
	__declspec(dllimport) int StdDatabaseQueryStppdbPeriodicSamples(int connectionId, int* queryId, char* runGuid, char* metricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames, int* errId, int* errMsgLen);

#ifdef __cplusplus  
}
#endif  

#endif