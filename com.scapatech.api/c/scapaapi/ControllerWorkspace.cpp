#include "scapaapi.hpp"

// Get workspace
extern "C" __declspec(dllexport) int __cdecl ControllerGetWorkspace(int id, char* workspace, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC__GET_WORKSPACE, WORKSPACE_DESC, workspace, capacity, NULL);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetWorkspace(int id, char* workspace, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerGetWorkspace(id, workspace, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetWorkspace(JNIEnv* env, jobject caller)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC__GET_WORKSPACE, WORKSPACE_DESC, MAX_PATH, NULL);
}

// Get folders
extern "C" __declspec(dllexport) int __cdecl ControllerGetFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_FOLDERS, FOLDERS_DESC, foldersList, foldersListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetFolders(id, folderPath, foldersList, foldersListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetFolders(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_FOLDERS, FOLDERS_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Create Folder
extern "C" __declspec(dllexport) int __cdecl ControllerCreateFolder(int id, char* path, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__CREATE_FOLDER, "Z", FOLDER_PATH_DESC, path);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerCreateFolder(int id, char* path, int* errId, int* errMsgLen)
{
	return ControllerCreateFolder(id, path, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerCreateFolder(JNIEnv* env, jobject caller, jstring jPath)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC_WS__CREATE_FOLDER, "Z", FOLDER_PATH_DESC, jPath);
}

// Delete Folder
extern "C" __declspec(dllexport) int __cdecl ControllerDeleteFolder(int id, char* path, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__DELETE_FOLDER, "Z", FOLDER_PATH_DESC, path);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerDeleteFolder(int id, char* path, int* errId, int* errMsgLen)
{
	return ControllerDeleteFolder(id, path, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerDeleteFolder(JNIEnv* env, jobject caller, jstring jPath)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC_WS__DELETE_FOLDER, "Z", FOLDER_PATH_DESC, jPath);
}

// Get Project folders
extern "C" __declspec(dllexport) int __cdecl ControllerGetProjectFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_PROJECT_FOLDERS, FOLDERS_DESC, foldersList, foldersListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetProjectFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetProjectFolders(id, folderPath, foldersList, foldersListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetProjectFolders(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_PROJECT_FOLDERS, FOLDERS_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Get Project files
extern "C" __declspec(dllexport) int __cdecl ControllerGetProjectFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_PROJECT_FILES, FILES_DESC, filesList, filesListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetProjectFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetProjectFiles(id, folderPath, filesList, filesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetProjectFiles(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_PROJECT_FILES, FILES_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Create Project
extern "C" __declspec(dllexport) int __cdecl ControllerCreateProject(int id, char* projectName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__CREATE_PROJECT, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerCreateProject(int id, char* projectName, int* errId, int* errMsgLen)
{
	return ControllerCreateProject(id, projectName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerCreateProject(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC_WS__CREATE_PROJECT, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Delete Project
extern "C" __declspec(dllexport) int __cdecl ControllerDeleteProject(int id, char* projectName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__DELETE_PROJECT, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerDeleteProject(int id, char* projectName, int* errId, int* errMsgLen)
{
	return ControllerDeleteProject(id, projectName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerDeleteProject(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC_WS__DELETE_PROJECT, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Rename Project
extern "C" __declspec(dllexport) int __cdecl ControllerRenameProject(int id, char* projectName, char* projectNewName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__RENAME_PROJECT, "ZZ", PROJECT_NAME_DESC, projectName, PROJECT_NEWNAME_DESC, projectNewName);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerRenameProject(int id, char* projectName, char* projectNewName, int* errId, int* errMsgLen)
{
	return ControllerRenameProject(id, projectName, projectNewName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerRenameProject(JNIEnv* env, jobject caller, jstring jProjectName, jstring jProjectNewName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC_WS__RENAME_PROJECT, "ZZ", PROJECT_NAME_DESC, jProjectName, PROJECT_NEWNAME_DESC, jProjectNewName);
}

// Import Legacy Projectx
extern "C" __declspec(dllexport) int __cdecl ControllerImportLegacyProject(int id, char* legacyProjectName, int testsTasksOnly, int faultTolerant, char* newProjectName, unsigned int* newProjectNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__IMPORT_LEGACY_PROJECT, PROJECT_NAME_DESC, newProjectName, newProjectNameCapacity, "ZII", "LegacyProjectName", legacyProjectName, "TestsTasksOnly", testsTasksOnly, "FaultTolerant", faultTolerant);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerImportLegacyProject(int id, char* legacyProjectName, int testsTasksOnly, int faultTolerant, char* newProjectName, unsigned int* newProjectNameCapacity, int* errId, int* errMsgLen)
{
	return ControllerImportLegacyProject(id, legacyProjectName, testsTasksOnly, faultTolerant, newProjectName, newProjectNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerImportLegacyProject(JNIEnv* env, jobject caller, jstring jLegacyProjectName, jint jTestsTasksOnly, jint jFaultTolerant)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__IMPORT_LEGACY_PROJECT, PROJECT_NAME_DESC, 256, "ZII", "LegacyProjectName", jLegacyProjectName, "TestsTasksOnly", (int)jTestsTasksOnly, "FaultTolerant", (int)jFaultTolerant);
}

// Get Task folders
extern "C" __declspec(dllexport) int __cdecl ControllerGetTaskFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_TASK_FOLDERS, FOLDERS_DESC, foldersList, foldersListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetTaskFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetTaskFolders(id, folderPath, foldersList, foldersListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetTaskFolders(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_TASK_FOLDERS, FOLDERS_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Get Task files
extern "C" __declspec(dllexport) int __cdecl ControllerGetTaskFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_TASK_FILES, FILES_DESC, filesList, filesListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetTaskFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetTaskFiles(id, folderPath, filesList, filesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetTaskFiles(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_TASK_FILES, FILES_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Get Task content
extern "C" __declspec(dllexport) int __cdecl ControllerGetTask(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_TASK, TASK_DESC, task, taskCapacity, "Z", TASK_PATH_DESC, taskFilePath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetTask(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetTask(id, taskFilePath, task, taskCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetTask(JNIEnv* env, jobject caller, jstring jTaskFilePath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_TASK, TASK_DESC, 4096, "Z", TASK_PATH_DESC, jTaskFilePath);
}

// Get Templatised Task content
extern "C" __declspec(dllexport) int __cdecl ControllerGetTaskTemplatised(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_TASK_TEMPLATISED, TEMPLATISED_TASK_DESC, task, taskCapacity, "Z", TASK_PATH_DESC, taskFilePath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetTaskTemplatised(int id, char* taskFilePath, char* task, unsigned int* taskCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetTaskTemplatised(id, taskFilePath, task, taskCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetTaskTemplatised(JNIEnv* env, jobject caller, jstring jTaskFilePath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_TASK_TEMPLATISED, TEMPLATISED_TASK_DESC, 2048, "Z", TASK_PATH_DESC, jTaskFilePath);
}

// Get Task application (connector)
extern "C" __declspec(dllexport) int __cdecl ControllerGetTaskApplication(int id, char* path, char* application, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_TASK_APPLICATION, CONNECTOR_DESC, application, capacity, "Z", TASK_PATH_DESC, path);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetTaskApplication(int id, char* path, char* application, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerGetTaskApplication(id, path, application, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetTaskApplication(JNIEnv* env, jobject caller, jstring jPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_TASK_APPLICATION, CONNECTOR_DESC, 64, "Z", TASK_PATH_DESC, jPath);
}

// Get Results folders
extern "C" __declspec(dllexport) int __cdecl ControllerGetResultsFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_RESULTS_FOLDERS, FOLDERS_DESC, foldersList, foldersListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetResultsFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetResultsFolders(id, folderPath, foldersList, foldersListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetResultsFolders(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_RESULTS_FOLDERS, FOLDERS_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Get Results files
extern "C" __declspec(dllexport) int __cdecl ControllerGetResultsFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_RESULTS_FILES, FILES_DESC, filesList, filesListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetResultsFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetResultsFiles(id, folderPath, filesList, filesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetResultsFiles(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_RESULTS_FILES, FILES_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Delete Results File
extern "C" __declspec(dllexport) int __cdecl ControllerDeleteResultsFile(int id, char* path, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__DELETE_RESULTS_FILE, "Z", RESULT_PATH_DESC, path);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerDeleteResultsFile(int id, char* path, int* errId, int* errMsgLen)
{
	return ControllerDeleteResultsFile(id, path, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerDeleteResultsFile(JNIEnv* env, jobject caller, jstring jPath)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, SC_WS__DELETE_RESULTS_FILE, "Z", RESULT_PATH_DESC, jPath);
}

// Get File Last-Modified Time
extern "C" __declspec(dllexport) int __cdecl ControllerGetFileLastModifiedTime(int id, char* path, long long* fileLastModifiedTime, int* errId, int* errMsgLen)
{
	return LongTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_FILE_LAST_MODIFIED_TIME, LAST_MODIFIED_DESC, fileLastModifiedTime, "Z", FILE_PATH_DESC, path);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetFileLastModifiedTime(int id, char* path, long long* fileLastModifiedTime, int* errId, int* errMsgLen)
{
	return ControllerGetFileLastModifiedTime(id, path, fileLastModifiedTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jlong JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetFileLastModifiedTime(JNIEnv* env, jobject caller, jstring jPath)
{
	return JLongTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_FILE_LAST_MODIFIED_TIME, LAST_MODIFIED_DESC, "Z", FILE_PATH_DESC, jPath);
}

// Get RunningTest folders
extern "C" __declspec(dllexport) int __cdecl ControllerGetRunningTestFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_RUNNINGTEST_FOLDERS, FOLDERS_DESC, foldersList, foldersListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetRunningTestFolders(int id, char* folderPath, char* foldersList, unsigned int* foldersListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetRunningTestFolders(id, folderPath, foldersList, foldersListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetRunningTestFolders(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_RUNNINGTEST_FOLDERS, FOLDERS_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}

// Get RunningTest files
extern "C" __declspec(dllexport) int __cdecl ControllerGetRunningTestFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, SC_WS__GET_RUNNINGTEST_FILES, FILES_DESC, filesList, filesListCapacity, "Z", FOLDER_PATH_DESC, folderPath);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerGetRunningTestFiles(int id, char* folderPath, char* filesList, unsigned int* filesListCapacity, int* errId, int* errMsgLen)
{
	return ControllerGetRunningTestFiles(id, folderPath, filesList, filesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniControllerGetRunningTestFiles(JNIEnv* env, jobject caller, jstring jFolderPath)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, SC_WS__GET_RUNNINGTEST_FILES, FILES_DESC, 256, "Z", FOLDER_PATH_DESC, jFolderPath);
}