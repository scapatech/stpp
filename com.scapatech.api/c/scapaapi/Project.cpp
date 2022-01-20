#include "scapaapi.hpp"

// ProjectVacuum
extern "C" __declspec(dllexport) int __cdecl ProjectVacuum(int id, char* projectName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__VACUUM, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectVacuum(int id, char* projectName, int* errId, int* errMsgLen)
{
	return ProjectVacuum(id, projectName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectVacuum(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__VACUUM, "Z", PROJECT_NAME_DESC, jProjectName);
}

// ProjectCreateComponentsFolder
extern "C" __declspec(dllexport) int __cdecl ProjectCreateComponentsFolder(int id, char* projectName, char* parentFolderId, char* folderName, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_COMPONENTS_FOLDER, FOLDER_ID_DESC, folderId, folderIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, PARENT_FOLDER_ID_DESC, parentFolderId, FOLDER_NAME_DESC, folderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateComponentsFolder(int id, char* projectName, char* parentFolderId, char* folderName, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectCreateComponentsFolder(id, projectName, parentFolderId, folderName, folderId, folderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateComponentsFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jParentFolderId, jstring jFolderName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_COMPONENTS_FOLDER, FOLDER_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, PARENT_FOLDER_ID_DESC, jParentFolderId, FOLDER_NAME_DESC, jFolderName);
}

// ProjectDeleteComponentsFolder
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteComponentsFolder(int id, char* projectName, char* folderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__COMPONENTS_FOLDER_DELETE, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteComponentsFolder(int id, char* projectName, char* folderId, int* errId, int* errMsgLen)
{
	return ProjectDeleteComponentsFolder(id, projectName, folderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteComponentsFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__COMPONENTS_FOLDER_DELETE, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetComponentsFolders
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentsFolders(int id, char* projectName, char* folderId, char* folderIdsList, unsigned int* folderIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENTS_FOLDERS, FOLDERS_DESC, folderIdsList, folderIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentsFolders(int id, char* projectName, char* folderId, char* folderIdsList, unsigned int* folderIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentsFolders(id, projectName, folderId, folderIdsList, folderIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentsFolders(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENTS_FOLDERS, FOLDERS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetComponentsFoldersCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentsFoldersCount(int id, char* projectName, char* folderId, unsigned int* foldersCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENTS_FOLDERS_COUNT, FOLDERS_COUNT_DESC, foldersCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentsFoldersCount(int id, char* projectName, char* folderId, unsigned int* foldersCount, int* errId, int* errMsgLen)
{
	return ProjectGetComponentsFoldersCount(id, projectName, folderId, foldersCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentsFoldersCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENTS_FOLDERS_COUNT, FOLDERS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetComponentsFolderName
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentsFolderName(int id, char* projectName, char* folderId, char* folderName, unsigned int* folderNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENTS_FOLDER_NAME, FOLDER_NAME_DESC, folderName, folderNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentsFolderName(int id, char* projectName, char* folderId, char* folderName, unsigned int* folderNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentsFolderName(id, projectName, folderId, folderName, folderNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentsFolderName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENTS_FOLDER_NAME, FOLDER_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectSetComponentsFolderName
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentsFolderName(int id, char* projectName, char* folderId, char* folderName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENTS_FOLDER_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, FOLDER_NAME_DESC, folderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentsFolderName(int id, char* projectName, char* folderId, char* folderName, int* errId, int* errMsgLen)
{
	return ProjectSetComponentsFolderName(id, projectName, folderId, folderName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentsFolderName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jFolderName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENTS_FOLDER_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, FOLDER_NAME_DESC, jFolderName);
}

// ProjectGetComponentsFolderDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, unsigned int* folderDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION, FOLDER_DESC_DESC, folderDescription, folderDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, unsigned int* folderDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentsFolderDescription(id, projectName, folderId, folderDescription, folderDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentsFolderDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION, FOLDER_DESC_DESC, 1024, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectSetComponentsFolderDescription
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, FOLDER_DESC_DESC, folderDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, int* errId, int* errMsgLen)
{
	return ProjectSetComponentsFolderDescription(id, projectName, folderId, folderDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentsFolderDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jFolderDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, FOLDER_DESC_DESC, jFolderDescription);
}

// ProjectGetComponentsFolderFolder
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, unsigned int* parentFolderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENTS_FOLDER_FOLDER, FOLDER_ID_DESC, parentFolderId, parentFolderIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, unsigned int* parentFolderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentsFolderFolder(id, projectName, folderId, parentFolderId, parentFolderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentsFolderFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENTS_FOLDER_FOLDER, FOLDER_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectSetComponentsFolderFolder
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENTS_FOLDER_FOLDER, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, PARENT_FOLDER_ID_DESC, parentFolderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, int* errId, int* errMsgLen)
{
	return ProjectSetComponentsFolderFolder(id, projectName, folderId, parentFolderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentsFolderFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jParentFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENTS_FOLDER_FOLDER, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, PARENT_FOLDER_ID_DESC, jParentFolderId);
}

// ProjectGetComponentFolder
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentFolder(int id, char* projectName, char* componentId, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_FOLDER, FOLDER_ID_DESC, folderId, folderIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentFolder(int id, char* projectName, char* componentId, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentFolder(id, projectName, componentId, folderId, folderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_FOLDER, FOLDER_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// ProjectSetComponentFolder
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentFolder(int id, char* projectName, char* componentId, char* folderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENT_FOLDER, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, FOLDER_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentFolder(int id, char* projectName, char* componentId, char* folderId, int* errId, int* errMsgLen)
{
	return ProjectSetComponentFolder(id, projectName, componentId, folderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jstring jFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENT_FOLDER, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, FOLDER_ID_DESC, jFolderId);
}



// ProjectCreateResultsFolder
extern "C" __declspec(dllexport) int __cdecl ProjectCreateResultsFolder(int id, char* projectName, char* parentResultsFolderId, char* folderName, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_RESULTS_FOLDER, FOLDER_ID_DESC, folderId, folderIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, PARENT_FOLDER_ID_DESC, parentResultsFolderId, FOLDER_NAME_DESC, folderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateResultsFolder(int id, char* projectName, char* parentResultsFolderId, char* folderName, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectCreateResultsFolder(id, projectName, parentResultsFolderId, folderName, folderId, folderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateResultsFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jParentResultsFolderId, jstring jResultsFolderName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_RESULTS_FOLDER, FOLDER_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, PARENT_FOLDER_ID_DESC, jParentResultsFolderId, FOLDER_NAME_DESC, jResultsFolderName);
}

// ProjectDeleteResultsFolder
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteResultsFolder(int id, char* projectName, char* folderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__RESULTS_FOLDER_DELETE, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteResultsFolder(int id, char* projectName, char* folderId, int* errId, int* errMsgLen)
{
	return ProjectDeleteResultsFolder(id, projectName, folderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteResultsFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__RESULTS_FOLDER_DELETE, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId);
}

// ProjectGetResultsFolders
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsFolders(int id, char* projectName, char* folderId, char* folderIdsList, unsigned int* folderIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_RESULTS_FOLDERS, FOLDERS_DESC, folderIdsList, folderIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsFolders(int id, char* projectName, char* folderId, char* folderIdsList, unsigned int* folderIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsFolders(id, projectName, folderId, folderIdsList, folderIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsFolders(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_RESULTS_FOLDERS, FOLDERS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId);
}

// ProjectGetResultsFoldersCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsFoldersCount(int id, char* projectName, char* folderId, unsigned int* foldersCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_RESULTS_FOLDERS_COUNT, FOLDERS_COUNT_DESC, foldersCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsFoldersCount(int id, char* projectName, char* folderId, unsigned int* foldersCount, int* errId, int* errMsgLen)
{
	return ProjectGetResultsFoldersCount(id, projectName, folderId, foldersCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsFoldersCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_RESULTS_FOLDERS_COUNT, FOLDERS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId);
}

// ProjectGetResultsFolderName
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsFolderName(int id, char* projectName, char* folderId, char* folderName, unsigned int* folderNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_RESULTS_FOLDER_NAME, FOLDER_NAME_DESC, folderName, folderNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsFolderName(int id, char* projectName, char* folderId, char* folderName, unsigned int* folderNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsFolderName(id, projectName, folderId, folderName, folderNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsFolderName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_RESULTS_FOLDER_NAME, FOLDER_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId);
}

// ProjectSetResultsFolderName
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsFolderName(int id, char* projectName, char* folderId, char* folderName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_RESULTS_FOLDER_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, FOLDER_NAME_DESC, folderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsFolderName(int id, char* projectName, char* folderId, char* folderName, int* errId, int* errMsgLen)
{
	return ProjectSetResultsFolderName(id, projectName, folderId, folderName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsFolderName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId, jstring jResultsFolderName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_RESULTS_FOLDER_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId, FOLDER_NAME_DESC, jResultsFolderName);
}

// ProjectGetResultsFolderDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, unsigned int* folderDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_RESULTS_FOLDER_DESCRIPTION, FOLDER_DESC_DESC, folderDescription, folderDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, unsigned int* folderDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsFolderDescription(id, projectName, folderId, folderDescription, folderDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsFolderDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_RESULTS_FOLDER_DESCRIPTION, FOLDER_DESC_DESC, 1024, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId);
}

// ProjectSetResultsFolderDescription
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_RESULTS_FOLDER_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, FOLDER_DESC_DESC, folderDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, int* errId, int* errMsgLen)
{
	return ProjectSetResultsFolderDescription(id, projectName, folderId, folderDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsFolderDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId, jstring jResultsFolderDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_RESULTS_FOLDER_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId, FOLDER_DESC_DESC, jResultsFolderDescription);
}

// ProjectGetResultsFolderFolder
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsFolderFolder(int id, char* projectName, char* folderId, char* parentResultsFolderId, unsigned int* parentResultsFolderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_RESULTS_FOLDER_FOLDER, FOLDER_ID_DESC, parentResultsFolderId, parentResultsFolderIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsFolderFolder(int id, char* projectName, char* folderId, char* parentResultsFolderId, unsigned int* parentResultsFolderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsFolderFolder(id, projectName, folderId, parentResultsFolderId, parentResultsFolderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsFolderFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_RESULTS_FOLDER_FOLDER, FOLDER_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId);
}

// ProjectSetResultsFolderFolder
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsFolderFolder(int id, char* projectName, char* folderId, char* parentResultsFolderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_RESULTS_FOLDER_FOLDER, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, PARENT_FOLDER_ID_DESC, parentResultsFolderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsFolderFolder(int id, char* projectName, char* folderId, char* parentResultsFolderId, int* errId, int* errMsgLen)
{
	return ProjectSetResultsFolderFolder(id, projectName, folderId, parentResultsFolderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsFolderFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsFolderId, jstring jParentResultsFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_RESULTS_FOLDER_FOLDER, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jResultsFolderId, PARENT_FOLDER_ID_DESC, jParentResultsFolderId);
}

// ProjectGetResultsDbFolder
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbFolder(int id, char* projectName, char* resultsDbId, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_RESULTSDB_FOLDER, FOLDER_ID_DESC, folderId, folderIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbFolder(int id, char* projectName, char* resultsDbId, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbFolder(id, projectName, resultsDbId, folderId, folderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_RESULTSDB_FOLDER, FOLDER_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectSetResultsDbFolder
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbFolder(int id, char* projectName, char* resultsDbId, char* folderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_RESULTSDB_FOLDER, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbFolder(int id, char* projectName, char* resultsDbId, char* folderId, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbFolder(id, projectName, resultsDbId, folderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_RESULTSDB_FOLDER, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, FOLDER_ID_DESC, jFolderId);
}


// ProjectCreateTestsFolder
extern "C" __declspec(dllexport) int __cdecl ProjectCreateTestsFolder(int id, char* projectName, char* parentFolderId, char* folderName, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_TESTS_FOLDER, FOLDER_ID_DESC, folderId, folderIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, PARENT_FOLDER_ID_DESC, parentFolderId, FOLDER_NAME_DESC, folderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateTestsFolder(int id, char* projectName, char* parentFolderId, char* folderName, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectCreateTestsFolder(id, projectName, parentFolderId, folderName, folderId, folderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateTestsFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jParentFolderId, jstring jTestsFolderName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_TESTS_FOLDER, FOLDER_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, PARENT_FOLDER_ID_DESC, jParentFolderId, FOLDER_NAME_DESC, jTestsFolderName);
}

// ProjectDeleteTestsFolder
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteTestsFolder(int id, char* projectName, char* folderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__TESTS_FOLDER_DELETE, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteTestsFolder(int id, char* projectName, char* folderId, int* errId, int* errMsgLen)
{
	return ProjectDeleteTestsFolder(id, projectName, folderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteTestsFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__TESTS_FOLDER_DELETE, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetTestsFolders
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestsFolders(int id, char* projectName, char* folderId, char* folderIdsList, unsigned int* folderIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS_FOLDERS, FOLDERS_DESC, folderIdsList, folderIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestsFolders(int id, char* projectName, char* folderId, char* folderIdsList, unsigned int* folderIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestsFolders(id, projectName, folderId, folderIdsList, folderIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestsFolders(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS_FOLDERS, FOLDERS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetTestsFoldersCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestsFoldersCount(int id, char* projectName, char* folderId, unsigned int* foldersCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS_FOLDERS_COUNT, FOLDERS_COUNT_DESC, foldersCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestsFoldersCount(int id, char* projectName, char* folderId, unsigned int* foldersCount, int* errId, int* errMsgLen)
{
	return ProjectGetTestsFoldersCount(id, projectName, folderId, foldersCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestsFoldersCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS_FOLDERS_COUNT, FOLDERS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetTestsFolderName
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestsFolderName(int id, char* projectName, char* folderId, char* folderName, unsigned int* folderNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS_FOLDER_NAME, FOLDER_NAME_DESC, folderName, folderNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestsFolderName(int id, char* projectName, char* folderId, char* folderName, unsigned int* folderNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestsFolderName(id, projectName, folderId, folderName, folderNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestsFolderName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS_FOLDER_NAME, FOLDER_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectSetTestsFolderName
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestsFolderName(int id, char* projectName, char* folderId, char* folderName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TESTS_FOLDER_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, FOLDER_NAME_DESC, folderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestsFolderName(int id, char* projectName, char* folderId, char* folderName, int* errId, int* errMsgLen)
{
	return ProjectSetTestsFolderName(id, projectName, folderId, folderName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestsFolderName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jTestsFolderName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TESTS_FOLDER_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, FOLDER_NAME_DESC, jTestsFolderName);
}

// ProjectGetTestsFolderDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, unsigned int* folderDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS_FOLDER_DESCRIPTION, FOLDER_DESC_DESC, folderDescription, folderDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, unsigned int* folderDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestsFolderDescription(id, projectName, folderId, folderDescription, folderDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestsFolderDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS_FOLDER_DESCRIPTION, FOLDER_DESC_DESC, 1024, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectSetTestsFolderDescription
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TESTS_FOLDER_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, FOLDER_DESC_DESC, folderDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestsFolderDescription(int id, char* projectName, char* folderId, char* folderDescription, int* errId, int* errMsgLen)
{
	return ProjectSetTestsFolderDescription(id, projectName, folderId, folderDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestsFolderDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jTestsFolderDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TESTS_FOLDER_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, FOLDER_DESC_DESC, jTestsFolderDescription);
}

// ProjectGetTestsFolderFolder
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, unsigned int* parentFolderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS_FOLDER_FOLDER, FOLDER_ID_DESC, parentFolderId, parentFolderIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, unsigned int* parentFolderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestsFolderFolder(id, projectName, folderId, parentFolderId, parentFolderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestsFolderFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS_FOLDER_FOLDER, FOLDER_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectSetTestsFolderFolder
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TESTS_FOLDER_FOLDER, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, PARENT_FOLDER_ID_DESC, parentFolderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestsFolderFolder(int id, char* projectName, char* folderId, char* parentFolderId, int* errId, int* errMsgLen)
{
	return ProjectSetTestsFolderFolder(id, projectName, folderId, parentFolderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestsFolderFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jParentFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TESTS_FOLDER_FOLDER, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, PARENT_FOLDER_ID_DESC, jParentFolderId);
}

// ProjectGetTestFolder
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestFolder(int id, char* projectName, char* testId, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_FOLDER, FOLDER_ID_DESC, folderId, folderIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestFolder(int id, char* projectName, char* testId, char* folderId, unsigned int* folderIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestFolder(id, projectName, testId, folderId, folderIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_FOLDER, FOLDER_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// ProjectSetTestFolder
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestFolder(int id, char* projectName, char* testId, char* folderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_FOLDER, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestFolder(int id, char* projectName, char* testId, char* folderId, int* errId, int* errMsgLen)
{
	return ProjectSetTestFolder(id, projectName, testId, folderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestFolder(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_FOLDER, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, FOLDER_ID_DESC, jFolderId);
}

// ProjectFolderGetTestsCount
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetTestsCount(int id, char* projectName, char* folderId, unsigned int* testsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_TESTS_COUNT, TESTS_COUNT_DESC, testsCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetTestsCount(int id, char* projectName, char* folderId, unsigned int* testsCount, int* errId, int* errMsgLen)
{
	return ProjectFolderGetTestsCount(id, projectName, folderId, testsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetTestsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_TESTS_COUNT, TESTS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectFolderGetTests
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetTests(int id, char* projectName, char* folderId, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_TESTS, TESTS_DESC, testIdsList, testIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetTests(int id, char* projectName, char* folderId, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectFolderGetTests(id, projectName, folderId, testIdsList, testIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetTests(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_TESTS, TESTS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

/*
// ProjectFolderGetTestsCount
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetTestsCount(int id, char* projectName, char* folderId, unsigned int* testsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_TESTS_COUNT, TESTS_COUNT_DESC, testsCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetTestsCount(int id, char* projectName, char* folderId, unsigned int* testsCount, int* errId, int* errMsgLen)
{
	return ProjectFolderGetTestsCount(id, projectName, folderId, testsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetTestsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_TESTS_COUNT, TESTS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectFolderGetTests
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetTests(int id, char* projectName, char* folderId, char* resultIdsList, unsigned int* resultIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_RESULTSDBS, RESULTS_DESC, resultIdsList, resultIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetTests(int id, char* projectName, char* folderId, char* resultIdsList, unsigned int* resultIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectFolderGetTests(id, projectName, folderId, resultIdsList, resultIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetTests(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_RESULTSDBS, RESULTS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}
*/




// Create Workflow
extern "C" __declspec(dllexport) int __cdecl ProjectCreateWorkflow(int id, char* projectName, char* workflowName, char* workflowId, unsigned int* workflowIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_WORKFLOW, WORKFLOW_ID_DESC, workflowId, workflowIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, WORKFLOW_NAME_DESC, workflowName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateWorkflow(int id, char* projectName, char* workflowName, char* workflowId, unsigned int* workflowIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectCreateWorkflow(id, projectName, workflowName, workflowId, workflowIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateWorkflow(JNIEnv* env, jobject caller, jstring jProjectName, jstring jWorkflowName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_WORKFLOW, WORKFLOW_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, WORKFLOW_NAME_DESC, jWorkflowName);
}

// Create Scenario
extern "C" __declspec(dllexport) int __cdecl ProjectCreateScenario(int id, char* projectName, char* scenarioName, char* scenarioBehaviour, char* scenarioId, unsigned int* scenarioIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_SCENARIO, SCENARIO_ID_DESC, scenarioId, scenarioIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, SCENARIO_NAME_DESC, scenarioName, SCENARIO_BEHAVIOUR_DESC, scenarioBehaviour);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateScenario(int id, char* projectName, char* scenarioName, char* scenarioBehaviour, char* scenarioId, unsigned int* scenarioIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectCreateScenario(id, projectName, scenarioName, scenarioBehaviour, scenarioId, scenarioIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateScenario(JNIEnv* env, jobject caller, jstring jProjectName, jstring jScenarioName, jstring jScenarioBehaviour)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_SCENARIO, SCENARIO_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, SCENARIO_NAME_DESC, jScenarioName, SCENARIO_BEHAVIOUR_DESC, jScenarioBehaviour);
}

// Create Test
extern "C" __declspec(dllexport) int __cdecl ProjectCreateTest(int id, char* projectName, char* testName, char* testId, unsigned int* testIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_TEST, TEST_ID_DESC, testId, testIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_NAME_DESC, testName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateTest(int id, char* projectName, char* testName, char* testId, unsigned int* testIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectCreateTest(id, projectName, testName, testId, testIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateTest(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_TEST, TEST_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_NAME_DESC, jTestName);
}

// Delete Test
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteTest(int id, char* projectName, char* testId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__DELETE_TEST, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteTest(int id, char* projectName, char* testId, int* errId, int* errMsgLen)
{
	return ProjectDeleteTest(id, projectName, testId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteTest(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__DELETE_TEST, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Run Test
extern "C" __declspec(dllexport) int __cdecl ProjectRunTest(int id, char* projectName, char* testId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__RUN_TEST, RUN_GUID_DESC, runGuid, runGuidCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectRunTest(int id, char* projectName, char* testId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return ProjectRunTest(id, projectName, testId, runGuid, runGuidCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectRunTest(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__RUN_TEST, RUN_GUID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}


// Get Test Runs
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestRuns(int id, char* projectName, char* testId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestRuns(int id, char* projectName, char* testId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestRuns(id, projectName, testId, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_RUNS, RUNS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Get Test Runs Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestRunsCount(int id, char* projectName, char* testId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_RUNS_COUNT, RUNS_COUNT_DESC, runsCount, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestRunsCount(int id, char* projectName, char* testId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetTestRunsCount(id, projectName, testId, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_RUNS_COUNT, RUNS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Delete Run
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteTestRun(int id, char* projectName, char* testId, char* runGuid, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__DELETE_TEST_RUN, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteTestRun(int id, char* projectName, char* testId, char* runGuid, int* errId, int* errMsgLen)
{
	return ProjectDeleteTestRun(id, projectName, testId, runGuid, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteTestRun(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__DELETE_TEST_RUN, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid);
}

// Get Run Name
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_RUN_NAME, RUN_NAME_DESC, runName, runNameCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestRunName(id, projectName, testId, runGuid, runName, runNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestRunName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_RUN_NAME, RUN_NAME_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid);
}

// Set Run Name
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_RUN_NAME, "ZZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid, RUN_NAME_DESC, runName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestRunName(int id, char* projectName, char* testId, char* runGuid, char* runName, int* errId, int* errMsgLen)
{
	return ProjectSetTestRunName(id, projectName, testId, runGuid, runName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestRunName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid, jstring jRunName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_RUN_NAME, "ZZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid, RUN_NAME_DESC, jRunName);
}

// Get Run Description
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_RUN_DESCRIPTION, RUN_DESC_DESC, runDescription, runDescriptionCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestRunDescription(id, projectName, testId, runGuid, runDescription, runDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestRunDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_RUN_DESCRIPTION, RUN_DESC_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid);
}

// Set Run Description
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_RUN_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid, RUN_DESC_DESC, runDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestRunDescription(int id, char* projectName, char* testId, char* runGuid, char* runDescription, int* errId, int* errMsgLen)
{
	return ProjectSetTestRunDescription(id, projectName, testId, runGuid, runDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestRunDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid, jstring jRunDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_RUN_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid, RUN_DESC_DESC, jRunDescription);
}

// Get Child-Runs
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestChildRuns(int id, char* projectName, char* testId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_CHILD_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestChildRuns(int id, char* projectName, char* testId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestChildRuns(id, projectName, testId, runGuid, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestChildRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_CHILD_RUNS, RUNS_DESC, 512, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid);
}

// Get Child-Runs Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestChildRunsCount(int id, char* projectName, char* testId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_CHILD_RUNS_COUNT, RUNS_COUNT_DESC, (unsigned int*)runsCount, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestChildRunsCount(int id, char* projectName, char* testId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetTestChildRunsCount(id, projectName, testId, runGuid, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestChildRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jRunGuid)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_CHILD_RUNS_COUNT, RUNS_COUNT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RUN_GUID_DESC, jRunGuid);
}










// Get Test Snapshots
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestSnapshots(int id, char* projectName, char* testId, char* snapshotIdsList, unsigned int* snapshotIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_SNAPSHOTS, SNAPSHOTS_DESC, snapshotIdsList, snapshotIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestSnapshots(int id, char* projectName, char* testId, char* snapshotIdsList, unsigned int* snapshotIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestSnapshots(id, projectName, testId, snapshotIdsList, snapshotIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestSnapshots(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_SNAPSHOTS, SNAPSHOTS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Get Test Snaphots Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestSnapshotsCount(int id, char* projectName, char* testId, unsigned int* testSnapshotsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_SNAPSHOTS_COUNT, SNAPSHOTS_COUNT_DESC, testSnapshotsCount, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestSnapshotsCount(int id, char* projectName, char* testId, unsigned int* testSnapshotsCount, int* errId, int* errMsgLen)
{
	return ProjectGetTestSnapshotsCount(id, projectName, testId, testSnapshotsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestSnapshotsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_SNAPSHOTS_COUNT, SNAPSHOTS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Get Snapshot Name
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, unsigned int* snapshotNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_NAME, SNAPSHOT_NAME_DESC, snapshotName, snapshotNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, unsigned int* snapshotNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotName(id, projectName, snapshotId, snapshotName, snapshotNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_NAME, SNAPSHOT_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Set Snapshot Name
extern "C" __declspec(dllexport) int __cdecl ProjectSetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_SNAPSHOT_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, SNAPSHOT_NAME_DESC, snapshotName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetSnapshotName(int id, char* projectName, char* snapshotId, char* snapshotName, int* errId, int* errMsgLen)
{
	return ProjectSetSnapshotName(id, projectName, snapshotId, snapshotName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetSnapshotName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jSnapshotName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_SNAPSHOT_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, SNAPSHOT_NAME_DESC, jSnapshotName);
}

// Get Snapshot Description
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, unsigned int* snapshotDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_DESCRIPTION, SNAPSHOT_DESC_DESC, snapshotDescription, snapshotDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, unsigned int* snapshotDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotDescription(id, projectName, snapshotId, snapshotDescription, snapshotDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_DESCRIPTION, SNAPSHOT_DESC_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Set Snapshot Description
extern "C" __declspec(dllexport) int __cdecl ProjectSetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_SNAPSHOT_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, SNAPSHOT_DESC_DESC, snapshotDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetSnapshotDescription(int id, char* projectName, char* snapshotId, char* snapshotDescription, int* errId, int* errMsgLen)
{
	return ProjectSetSnapshotDescription(id, projectName, snapshotId, snapshotDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetSnapshotDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jSnapshotDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_SNAPSHOT_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, SNAPSHOT_DESC_DESC, jSnapshotDescription);
}

// Get Snapshot Wait-Time
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotWaitTime(id, projectName, snapshotId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_WAIT_TIME, WAIT_TIME_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Snapshot Component Wait-Time (the total wait time in the Snapshot's root Task's main-loop section)
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotComponentWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotComponentWaitTime(int id, char* projectName, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotComponentWaitTime(id, projectName, snapshotId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotComponentWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME, WAIT_TIME_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Snapshot Engine Host
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotEngineHost(int id, char* projectName, char* snapshotId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_ENGINE_HOST, ENGINE_HOST_DESC, engineHost, engineHostCapacity, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotEngineHost(int id, char* projectName, char* snapshotId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotEngineHost(id, projectName, snapshotId, engineHost, engineHostCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotEngineHost(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_ENGINE_HOST, ENGINE_HOST_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Snapshot Engine Port
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotEnginePort(int id, char* projectName, char* snapshotId, unsigned int* enginePort, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_ENGINE_PORT, ENGINE_PORT_DESC, enginePort, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotEnginePort(int id, char* projectName, char* snapshotId, unsigned int* enginePort, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotEnginePort(id, projectName, snapshotId, enginePort, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotEnginePort(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_ENGINE_PORT, ENGINE_PORT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Snapshot Log Level
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotLogLevel(int id, char* projectName, char* snapshotId, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_LOG_LEVEL, LOG_LEVEL_DESC, logLevel, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotLogLevel(int id, char* projectName, char* snapshotId, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotLogLevel(id, projectName, snapshotId, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotLogLevel(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_LOG_LEVEL, LOG_LEVEL_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}






// Delete Snapshot
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteSnapshot(int id, char* projectName, char* snapshotId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__DELETE_SNAPSHOT, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteSnapshot(int id, char* projectName, char* snapshotId, int* errId, int* errMsgLen)
{
	return ProjectDeleteSnapshot(id, projectName, snapshotId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteSnapshot(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__DELETE_SNAPSHOT, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Take Test Snapshot
extern "C" __declspec(dllexport) int __cdecl ProjectTakeTestSnapshot(int id, char* projectName, char* testId, char* snapshotId, unsigned int* snapshotIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__TAKE_TEST_SNAPSHOT, SNAPSHOT_ID_DESC, snapshotId, snapshotIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectTakeTestSnapshot(int id, char* projectName, char* testId, char* snapshotId, unsigned int* snapshotIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectTakeTestSnapshot(id, projectName, testId, snapshotId, snapshotIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectTakeTestSnapshot(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__TAKE_TEST_SNAPSHOT, SNAPSHOT_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Get Workflows
extern "C" __declspec(dllexport) int __cdecl ProjectGetWorkflows(int id, char* projectName, char* workflowIdsList, unsigned int* workflowIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_WORKFLOWS, WORKFLOWS_DESC, workflowIdsList, workflowIdsListCapacity, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetWorkflows(int id, char* projectName, char* workflowIdsList, unsigned int* workflowIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetWorkflows(id, projectName, workflowIdsList, workflowIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetWorkflows(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_WORKFLOWS, WORKFLOWS_DESC, 512, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Get Workflows Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetWorkflowsCount(int id, char* projectName, unsigned int* workflowsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_WORKFLOWS_COUNT, WORKFLOWS_COUNT_DESC, workflowsCount, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetWorkflowsCount(int id, char* projectName, unsigned int* workflowsCount, int* errId, int* errMsgLen)
{
	return ProjectGetWorkflowsCount(id, projectName, workflowsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetWorkflowsCount(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_WORKFLOWS_COUNT, WORKFLOWS_COUNT_DESC, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Get Scenarios
extern "C" __declspec(dllexport) int __cdecl ProjectGetScenarios(int id, char* projectName, char* scenarioIdsList, unsigned int* scenarioIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SCENARIOS, SCENARIOS_DESC,  scenarioIdsList, scenarioIdsListCapacity, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetScenarios(int id, char* projectName, char* scenarioIdsList, unsigned int* scenarioIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetScenarios(id, projectName, scenarioIdsList, scenarioIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetScenarios(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SCENARIOS, SCENARIOS_DESC, 512, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Get Scenarios Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetScenariosCount(int id, char* projectName, unsigned int* scenariosCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SCENARIOS_COUNT, SCENARIOS_COUNT_DESC, scenariosCount, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetScenariosCount(int id, char* projectName, unsigned int* scenariosCount, int* errId, int* errMsgLen)
{
	return ProjectGetScenariosCount(id, projectName, scenariosCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetScenariosCount(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SCENARIOS_COUNT, SCENARIOS_COUNT_DESC, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Get Tests
extern "C" __declspec(dllexport) int __cdecl ProjectGetTests(int id, char* projectName, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS, TESTS_DESC, testIdsList, testIdsListCapacity, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTests(int id, char* projectName, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTests(id, projectName, testIdsList, testIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTests(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS, TESTS_DESC, 512, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Get Tests Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestsCount(int id, char* projectName, int* testsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TESTS_COUNT, TESTS_COUNT_DESC, (unsigned int*)testsCount, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestsCount(int id, char* projectName, int* testsCount, int* errId, int* errMsgLen)
{
	return ProjectGetTestsCount(id, projectName, testsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestsCount(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TESTS_COUNT, TESTS_COUNT_DESC, "Z", PROJECT_NAME_DESC, jProjectName);
}




// Get Test Name
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestName(int id, char* projectName, char* testId, char* testName, unsigned int* testNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_NAME, TEST_NAME_DESC, testName, testNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestName(int id, char* projectName, char* testId, char* testName, unsigned int* testNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestName(id, projectName, testId, testName, testNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_NAME, TEST_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Name
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestName(int id, char* projectName, char* testId, char* testName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, TEST_NAME_DESC, testName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestName(int id, char* projectName, char* testId, char* testName, int* errId, int* errMsgLen)
{
	return ProjectSetTestName(id, projectName, testId, testName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jTestName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, TEST_NAME_DESC, jTestName);
}

// Get Test Description
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestDescription(int id, char* projectName, char* testId, char* testDescription, unsigned int* testDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_DESCRIPTION, TEST_DESC_DESC, testDescription, testDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestDescription(int id, char* projectName, char* testId, char* testDescription, unsigned int* testDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestDescription(id, projectName, testId, testDescription, testDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_DESCRIPTION, TEST_DESC_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Description
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestDescription(int id, char* projectName, char* testId, char* testDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, TEST_DESC_DESC, testDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestDescription(int id, char* projectName, char* testId, char* testDescription, int* errId, int* errMsgLen)
{
	return ProjectSetTestDescription(id, projectName, testId, testDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jTestDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, TEST_DESC_DESC, jTestDescription);
}

// Get Test Engine Host
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_ENGINE_HOST, ENGINE_HOST_DESC, engineHost, engineHostCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestEngineHost(id, projectName, testId, engineHost, engineHostCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestEngineHost(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_ENGINE_HOST, ENGINE_HOST_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Engine Host
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_ENGINE_HOST, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, ENGINE_HOST_DESC, engineHost);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestEngineHost(int id, char* projectName, char* testId, char* engineHost, int* errId, int* errMsgLen)
{
	return ProjectSetTestEngineHost(id, projectName, testId, engineHost, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestEngineHost(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jEngineHost)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_ENGINE_HOST, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, ENGINE_HOST_DESC, jEngineHost);
}

// Get Test Engine Port
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestEnginePort(int id, char* projectName, char* testId, unsigned int* enginePort, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_ENGINE_PORT, ENGINE_PORT_DESC, enginePort, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestEnginePort(int id, char* projectName, char* testId, unsigned int* enginePort, int* errId, int* errMsgLen)
{
	return ProjectGetTestEnginePort(id, projectName, testId, enginePort, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestEnginePort(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_ENGINE_PORT, ENGINE_PORT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Engine Port
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestEnginePort(int id, char* projectName, char* testId, int enginePort, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_ENGINE_PORT, "ZZI", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, ENGINE_PORT_DESC, enginePort);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestEnginePort(int id, char* projectName, char* testId, int enginePort, int* errId, int* errMsgLen)
{
	return ProjectSetTestEnginePort(id, projectName, testId, enginePort, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestEnginePort(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jint jEnginePort)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_ENGINE_PORT, "ZZI", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, ENGINE_PORT_DESC, jEnginePort);
}

// Get Test Log Level
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestLogLevel(int id, char* projectName, char* testId, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_LOG_LEVEL, LOG_LEVEL_DESC, logLevel, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestLogLevel(int id, char* projectName, char* testId, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return ProjectGetTestLogLevel(id, projectName, testId, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestLogLevel(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_LOG_LEVEL, LOG_LEVEL_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Log Level
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestLogLevel(int id, char* projectName, char* testId, int logLevel, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_LOG_LEVEL, "ZZI", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, LOG_LEVEL_DESC, logLevel);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestLogLevel(int id, char* projectName, char* testId, int logLevel, int* errId, int* errMsgLen)
{
	return ProjectSetTestLogLevel(id, projectName, testId, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestLogLevel(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jint jLogLevel)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_LOG_LEVEL, "ZZI", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, LOG_LEVEL_DESC, jLogLevel);
}

// Get Test Component Wait-Time (i.e. the wait-time embedded within the task (component) that is the root behaviour of the Test)
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestComponentWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_COMPONENT_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestComponentWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetTestComponentWaitTime(id, projectName, testId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestComponentWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_COMPONENT_WAIT_TIME, WAIT_TIME_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Get Test Wait-Time
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestWaitTime(int id, char* projectName, char* testId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetTestWaitTime(id, projectName, testId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_WAIT_TIME, WAIT_TIME_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Wait-Time
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestWaitTime(int id, char* projectName, char* testId, int waitTime, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_WAIT_TIME, "ZZI", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, WAIT_TIME_DESC, waitTime);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestWaitTime(int id, char* projectName, char* testId, int waitTime, int* errId, int* errMsgLen)
{
	return ProjectSetTestWaitTime(id, projectName, testId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jint jWaitTime)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_WAIT_TIME, "ZZI", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, WAIT_TIME_DESC, jWaitTime);
}

// Get Test Results Mode
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, unsigned int* resultsModeCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_RESULTS_MODE, TEST_RESULTS_MODE_DESC, resultsMode, resultsModeCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, unsigned int* resultsModeCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestResultsMode(id, projectName, testId, resultsMode, resultsModeCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestResultsMode(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_RESULTS_MODE, TEST_RESULTS_MODE_DESC, 16, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Set Test Results Mode
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_RESULTS_MODE, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, TEST_RESULTS_MODE_DESC, resultsMode);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestResultsMode(int id, char* projectName, char* testId, char* resultsMode, int* errId, int* errMsgLen)
{
	return ProjectSetTestResultsMode(id, projectName, testId, resultsMode, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestResultsMode(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jResultsMode)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_RESULTS_MODE, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, TEST_RESULTS_MODE_DESC, jResultsMode);
}

// ProjectGetTestResultsDb
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, unsigned int* resultsDbIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_RESULTSDB, RESULTS_DESC, resultsDbId, resultsDbIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, unsigned int* resultsDbIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestResultsDb(id, projectName, testId, resultsDbId, resultsDbIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestResultsDb(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_RESULTSDB, RESULTS_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// ProjectSetTestResultsDb
extern "C" __declspec(dllexport) int __cdecl ProjectSetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_TEST_RESULTSDB, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, RESULTS_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetTestResultsDb(int id, char* projectName, char* testId, char* resultsDbId, int* errId, int* errMsgLen)
{
	return ProjectSetTestResultsDb(id, projectName, testId, resultsDbId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetTestResultsDb(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jResultsDbId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_TEST_RESULTSDB, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, RESULTS_DESC, jResultsDbId);
}

// ProjectFolderCreateResultsDb
extern "C" __declspec(dllexport) int __cdecl ProjectFolderCreateResultsDb(int id, char* projectName, char* folderId, char* resultsDbName, char* resultsDbId, unsigned int* resultsDbIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__CREATE_RESULTSDB, RESULTS_ID_DESC, resultsDbId, resultsDbIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, RESULTS_NAME_DESC, resultsDbName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderCreateResultsDb(int id, char* projectName, char* folderId, char* resultsDbName, char* resultsDbId, unsigned int* resultsDbIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectFolderCreateResultsDb(id, projectName, folderId, resultsDbName, resultsDbId, resultsDbIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderCreateResultsDb(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jResultsDbName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__CREATE_RESULTSDB, RESULTS_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, RESULTS_NAME_DESC, jResultsDbName);
}

// ProjectFolderGetResultsDbsCount
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetResultsDbsCount(int id, char* projectName, char* folderId, unsigned int* resultsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_RESULTSDBS_COUNT, RESULTS_COUNT_DESC, resultsCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetResultsDbsCount(int id, char* projectName, char* folderId, unsigned int* resultsCount, int* errId, int* errMsgLen)
{
	return ProjectFolderGetResultsDbsCount(id, projectName, folderId, resultsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetResultsDbsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_RESULTSDBS_COUNT, RESULTS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectFolderGetResultsDbs
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetResultsDbs(int id, char* projectName, char* folderId, char* resultIdsList, unsigned int* resultIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_RESULTSDBS, RESULTS_DESC, resultIdsList, resultIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetResultsDbs(int id, char* projectName, char* folderId, char* resultIdsList, unsigned int* resultIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectFolderGetResultsDbs(id, projectName, folderId, resultIdsList, resultIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetResultsDbs(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_RESULTSDBS, RESULTS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectGetResultsDbName
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbName(int id, char* projectName, char* resultsDbId, char* resultsDbName, unsigned int* resultsDbNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_NAME, RESULTS_NAME_DESC, resultsDbName, resultsDbNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbName(int id, char* projectName, char* resultsDbId, char* resultsDbName, unsigned int* resultsDbNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbName(id, projectName, resultsDbId, resultsDbName, resultsDbNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_NAME, RESULTS_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectSetResultsDbName
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbName(int id, char* projectName, char* resultsDbId, char* resultsDbName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__SET_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RESULTS_NAME_DESC, resultsDbName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbName(int id, char* projectName, char* resultsDbId, char* resultsDbName, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbName(id, projectName, resultsDbId, resultsDbName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jResultsDbName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__SET_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RESULTS_NAME_DESC, jResultsDbName);
}

// ProjectGetResultsDbDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbDescription(int id, char* projectName, char* resultsDbId, char* resultsDbDescription, unsigned int* resultsDbDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_DESCRIPTION, RESULTS_DESC_DESC, resultsDbDescription, resultsDbDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbDescription(int id, char* projectName, char* resultsDbId, char* resultsDbDescription, unsigned int* resultsDbDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbDescription(id, projectName, resultsDbId, resultsDbDescription, resultsDbDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_DESCRIPTION, RESULTS_DESC_DESC, 4096, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectSetResultsDbDescription
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbDescription(int id, char* projectName, char* resultsDbId, char* resultsDbDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__SET_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RESULTS_DESC_DESC, resultsDbDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbDescription(int id, char* projectName, char* resultsDbId, char* resultsDbDescription, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbDescription(id, projectName, resultsDbId, resultsDbDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jResultsDbDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__SET_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RESULTS_DESC_DESC, jResultsDbDescription);
}


// ProjectResultsDbGetSnapshotsCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotsCount(int id, char* projectName, char* resultsDbId, unsigned int* snapshotsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_SNAPSHOTS_COUNT, SNAPSHOTS_COUNT_DESC, snapshotsCount, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotsCount(int id, char* projectName, char* resultsDbId, unsigned int* snapshotsCount, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotsCount(id, projectName, resultsDbId, snapshotsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_SNAPSHOTS_COUNT, SNAPSHOTS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectResultsDbGetSnapshots
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshots(int id, char* projectName, char* resultsDbId, char* snapshotIdsList, unsigned int* snapshotIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_SNAPSHOTS, SNAPSHOTS_DESC, snapshotIdsList, snapshotIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectResultsDbGetSnapshots(int id, char* projectName, char* resultsDbId, char* snapshotIdsList, unsigned int* snapshotIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshots(id, projectName, resultsDbId, snapshotIdsList, snapshotIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshots(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_SNAPSHOTS, SNAPSHOTS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectGetResultsDbSnapshotMapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotMapping(int id, char* projectName, char* resultsDbId, char* snapshotId, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_SNAPSHOT_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId, behaviourMappingIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotMapping(int id, char* projectName, char* resultsDbId, char* snapshotId, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotMapping(id, projectName, resultsDbId, snapshotId, behaviourMappingId, behaviourMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_SNAPSHOT_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectGetResultsDbMappedBehaviour
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbMappedBehaviour(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* behaviourId, unsigned int* behaviourIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_MAPPED_BEHAVIOUR, BEHAVIOUR_ID_DESC, behaviourId, behaviourIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbMappedBehaviour(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* behaviourId, unsigned int* behaviourIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbMappedBehaviour(id, projectName, resultsDbId, behaviourMappingId, behaviourId, behaviourIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbMappedBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_MAPPED_BEHAVIOUR, BEHAVIOUR_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}

// ProjectGetResultsDbBehaviour
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviour(int id, char* projectName, char* resultsDbId, char* behaviourId, char* behaviour, unsigned int* behaviourCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR, BEHAVIOUR_DESC, behaviour, behaviourCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviour(int id, char* projectName, char* resultsDbId, char* behaviourId, char* behaviour, unsigned int* behaviourCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviour(id, projectName, resultsDbId, behaviourId, behaviour, behaviourCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	jint size = JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_SIZE, BEHAVIOUR_SIZE_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR, BEHAVIOUR_DESC, (unsigned int)(size+1), "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourName
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourName(int id, char* projectName, char* resultsDbId, char* behaviourId, char* name, unsigned int* nameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_NAME, NAME_DESC, name, nameCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourName(int id, char* projectName, char* resultsDbId, char* behaviourId, char* name, unsigned int* nameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourName(id, projectName, resultsDbId, behaviourId, name, nameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_NAME, NAME_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourDescription(int id, char* projectName, char* resultsDbId, char* behaviourId, char* description, unsigned int* descriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_DESCRIPTION, DESC_DESC, description, descriptionCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourDescription(int id, char* projectName, char* resultsDbId, char* behaviourId, char* description, unsigned int* descriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourDescription(id, projectName, resultsDbId, behaviourId, description, descriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_DESCRIPTION, DESC_DESC, 1024, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourSize
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourSize(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* behaviourSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_SIZE, BEHAVIOUR_SIZE_DESC, behaviourSize, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourSize(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* behaviourSize, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourSize(id, projectName, resultsDbId, behaviourId, behaviourSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourSize(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_SIZE, BEHAVIOUR_SIZE_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourHint
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourHint(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* behaviourHint, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_HINT, BEHAVIOUR_HINT_DESC, behaviourHint, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourHint(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* behaviourHint, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourHint(id, projectName, resultsDbId, behaviourId, behaviourHint, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourHint(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_HINT, BEHAVIOUR_HINT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourDeprecated
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourDeprecated(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* behaviourDeprecated, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_DEPRECATED, BEHAVIOUR_DEPRECATED_DESC, behaviourDeprecated, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourDeprecated(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* behaviourDeprecated, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourDeprecated(id, projectName, resultsDbId, behaviourId, behaviourDeprecated, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourDeprecated(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_DEPRECATED, BEHAVIOUR_DEPRECATED_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourWaitTime
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourWaitTime(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourWaitTime(int id, char* projectName, char* resultsDbId, char* behaviourId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourWaitTime(id, projectName, resultsDbId, behaviourId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_WAIT_TIME, WAIT_TIME_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbBehaviourPlaceholders
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourPlaceholders(int id, char* projectName, char* resultsDbId, char* behaviourId, char* placeholders, unsigned int* placeholdersCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_BEHAVIOUR_PLACEHOLDERS, PLACEHOLDER_NAMES_DESC, placeholders, placeholdersCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourPlaceholders(int id, char* projectName, char* resultsDbId, char* behaviourId, char* placeholders, unsigned int* placeholdersCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourPlaceholders(id, projectName, resultsDbId, behaviourId, placeholders, placeholdersCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourPlaceholders(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_BEHAVIOUR_PLACEHOLDERS, PLACEHOLDER_NAMES_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// ProjectGetResultsDbMappingPlaceholders
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbMappingPlaceholders(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* placeholderNames, unsigned int* placeholderNamesCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_MAPPING_PLACEHOLDERS, PLACEHOLDER_NAMES_DESC, placeholderNames, placeholderNamesCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbMappingPlaceholders(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* placeholderNames, unsigned int* placeholderNamesCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbMappingPlaceholders(id, projectName, resultsDbId, behaviourMappingId, placeholderNames, placeholderNamesCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbMappingPlaceholders(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_MAPPING_PLACEHOLDERS, PLACEHOLDER_NAMES_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}

// ProjectGetResultsDbPlaceholderMapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbPlaceholderMapping(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* placeholderName, char* placeholderBehaviourMappingId, unsigned int* placeholderBehaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_PLACEHOLDER_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, placeholderBehaviourMappingId, placeholderBehaviourMappingIdCapacity, "ZZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId, PLACEHOLDER_NAME_DESC, placeholderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbPlaceholderMapping(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* placeholderName, char* placeholderBehaviourMappingId, unsigned int* placeholderBehaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbPlaceholderMapping(id, projectName, resultsDbId, behaviourMappingId, placeholderName, placeholderBehaviourMappingId, placeholderBehaviourMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbPlaceholderMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourMappingId, jstring jPlaceholderName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_PLACEHOLDER_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, 33, "ZZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId, PLACEHOLDER_NAME_DESC, jPlaceholderName);
}



// RunProjectRunResultsDb
extern "C" __declspec(dllexport) int __cdecl ProjectRunResultsDb(int id, char* projectName, char* resultsDbId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__RUN, RUN_GUID_DESC, runGuid, runGuidCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectRunResultsDb(int id, char* projectName, char* resultsDbId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return ProjectRunResultsDb(id, projectName, resultsDbId, runGuid, runGuidCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectRunResultsDb(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__RUN, RUN_GUID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}


// ProjectGetResultsDbRuns
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbRuns(int id, char* projectName, char* resultsDbId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbRuns(int id, char* projectName, char* resultsDbId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbRuns(id, projectName, resultsDbId, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_RUNS, RUNS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectGetResultsDbRunsCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbRunsCount(int id, char* projectName, char* resultsDbId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_RUNS_COUNT, RUNS_COUNT_DESC, runsCount, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbRunsCount(int id, char* projectName, char* resultsDbId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbRunsCount(id, projectName, resultsDbId, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_RUNS_COUNT, RUNS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectDeleteResultsDbRun
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteResultsDbRun(int id, char* projectName, char* resultsDbId, char* runGuid, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__DELETE_RUN, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteResultsDbRun(int id, char* projectName, char* resultsDbId, char* runGuid, int* errId, int* errMsgLen)
{
	return ProjectDeleteResultsDbRun(id, projectName, resultsDbId, runGuid, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteResultsDbRun(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__DELETE_RUN, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

// ProjectGetResultsDbRunName
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbRunName(int id, char* projectName, char* resultsDbId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_RUN_NAME, RUN_NAME_DESC, runName, runNameCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbRunName(int id, char* projectName, char* resultsDbId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbRunName(id, projectName, resultsDbId, runGuid, runName, runNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbRunName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_RUN_NAME, RUN_NAME_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

// ProjectSetResultsDbRunName
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbRunName(int id, char* projectName, char* resultsDbId, char* runGuid, char* runName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__SET_RUN_NAME, "ZZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid, RUN_NAME_DESC, runName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbRunName(int id, char* projectName, char* resultsDbId, char* runGuid, char* runName, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbRunName(id, projectName, resultsDbId, runGuid, runName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbRunName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid, jstring jRunName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__SET_RUN_NAME, "ZZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid, RUN_NAME_DESC, jRunName);
}

// ProjectGetResultsDbRunDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbRunDescription(int id, char* projectName, char* resultsDbId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_RUN_DESCRIPTION, RUN_DESC_DESC, runDescription, runDescriptionCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbRunDescription(int id, char* projectName, char* resultsDbId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbRunDescription(id, projectName, resultsDbId, runGuid, runDescription, runDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbRunDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_RUN_DESCRIPTION, RUN_DESC_DESC, 1024, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

// ProjectSetResultsDbRunDescription
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbRunDescription(int id, char* projectName, char* resultsDbId, char* runGuid, char* runDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__SET_RUN_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid, RUN_DESC_DESC, runDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbRunDescription(int id, char* projectName, char* resultsDbId, char* runGuid, char* runDescription, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbRunDescription(id, projectName, resultsDbId, runGuid, runDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbRunDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid, jstring jRunDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__SET_RUN_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid, RUN_DESC_DESC, jRunDescription);
}

// ProjectGetResultsDbChildRuns
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbChildRuns(int id, char* projectName, char* resultsDbId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_CHILD_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbChildRuns(int id, char* projectName, char* resultsDbId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbChildRuns(id, projectName, resultsDbId, runGuid, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbChildRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_CHILD_RUNS, RUNS_DESC, 512, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

// ProjectGetResultsDbChildRunsCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbChildRunsCount(int id, char* projectName, char* resultsDbId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_CHILD_RUNS_COUNT, RUNS_COUNT_DESC, (unsigned int*)runsCount, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbChildRunsCount(int id, char* projectName, char* resultsDbId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbChildRunsCount(id, projectName, resultsDbId, runGuid, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbChildRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_CHILD_RUNS_COUNT, RUNS_COUNT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

// ProjectDeleteResultsDbSnapshot
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteResultsDbSnapshot(int id, char* projectName, char* resultsDbId, char* snapshotId, int alsoDeleteRuns, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__DELETE, "ZZZI", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, "AlsoDeleteRuns", alsoDeleteRuns);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteResultsDbSnapshot(int id, char* projectName, char* resultsDbId, char* snapshotId, int alsoDeleteRuns, int* errId, int* errMsgLen)
{
	return ProjectDeleteResultsDbSnapshot(id, projectName, resultsDbId, snapshotId, alsoDeleteRuns, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteResultsDbSnapshot(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jboolean jAlsoDeleteRuns)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__DELETE, "ZZZI", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, "AlsoDeleteRuns", jAlsoDeleteRuns != 0);
}

// ProjectDeleteResultsDb
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteResultsDb(int id, char* projectName, char* resultsDbId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__DELETE, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteResultsDb(int id, char* projectName, char* resultsDbId, int* errId, int* errMsgLen)
{
	return ProjectDeleteResultsDb(id, projectName, resultsDbId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteResultsDb(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__DELETE, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectVacuumResultsDb
extern "C" __declspec(dllexport) int __cdecl ProjectVacuumResultsDb(int id, char* projectName, char* resultsDbId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__VACUUM, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectVacuumResultsDb(int id, char* projectName, char* resultsDbId, int* errId, int* errMsgLen)
{
	return ProjectVacuumResultsDb(id, projectName, resultsDbId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectVacuumResultsDb(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__VACUUM, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// ProjectGetResultsDbRunParentRun
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbRunParentRun(int id, char* projectName, char* resultsDbId, char* runGuid, char* parentRunGuid, unsigned int* parentRunGuidCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_RUN_PARENT_RUN, RUN_ID_DESC, parentRunGuid, parentRunGuidCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbRunParentRun(int id, char* projectName, char* resultsDbId, char* runGuid, char* parentRunGuid, unsigned int* parentRunGuidCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbRunParentRun(id, projectName, resultsDbId, runGuid, parentRunGuid, parentRunGuidCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbRunParentRun(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_RUN_PARENT_RUN, RUN_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

// ProjectGetResultsDbRunSnapshot
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbRunSnapshot(int id, char* projectName, char* resultsDbId, char* runGuid, char* snapshotId, unsigned int* snapshotIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_RUN_SNAPSHOT, SNAPSHOT_ID_DESC, snapshotId, snapshotIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbRunSnapshot(int id, char* projectName, char* resultsDbId, char* runGuid, char* snapshotId, unsigned int* snapshotIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbRunSnapshot(id, projectName, resultsDbId, runGuid, snapshotId, snapshotIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbRunSnapshot(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_RUN_SNAPSHOT, SNAPSHOT_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, RUN_GUID_DESC, jRunGuid);
}

/*
// ProjectGetResultsDbMappedBehaviourDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbMappedBehaviourDescription(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* description, unsigned int* descriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_MAPPED_BEHAVIOUR_DESCRIPTION, DESC_DESC, description, descriptionCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbMappedBehaviourDescription(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, char* description, unsigned int* descriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbMappedBehaviourDescription(id, projectName, resultsDbId, behaviourMappingId, description, descriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbMappedBehaviourDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_MAPPED_BEHAVIOUR_DESCRIPTION, DESC_DESC, 1024, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}

// ProjectGetResultsDbMappedBehaviourHint
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbMappedBehaviourHint(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, unsigned int* hint, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RESULTSDB__GET_MAPPED_BEHAVIOUR_HINT, COMPONENT_HINT_DESC, hint, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbMappedBehaviourHint(int id, char* projectName, char* resultsDbId, char* behaviourMappingId, unsigned int* hint, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbMappedBehaviourHint(id, projectName, resultsDbId, behaviourMappingId, hint, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbMappedBehaviourHint(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jBehaviourMappingId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RESULTSDB__GET_MAPPED_BEHAVIOUR_HINT, COMPONENT_HINT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}
*/

/*
// Get ResultsDb Behaviour
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviour(int id, char* projectName, char* resultsDbId, char* resultsDbBehaviour, unsigned int* resultsDbBehaviourCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_RESULTS__GET_BEHAVIOUR, RESULTS_NAME_DESC, resultsDbBehaviour, resultsDbBehaviourCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviour(int id, char* projectName, char* resultsDbId, char* resultsDbBehaviour, unsigned int* resultsDbBehaviourCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviour(id, projectName, resultsDbId, resultsDbBehaviour, resultsDbBehaviourCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_RESULTS__GET_BEHAVIOUR, BEHAVIOUR_DESC, 4096, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}

// Set ResultsDb Behaviour
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbBehaviour(int id, char* projectName, char* resultsDbId, char* resultsDbBehaviour, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_RESULTS__SET_BEHAVIOUR, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, BEHAVIOUR_DESC, resultsDbBehaviour);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbBehaviour(int id, char* projectName, char* resultsDbId, char* resultsDbBehaviour, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbBehaviour(id, projectName, resultsDbId, resultsDbBehaviour, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jResultsDbBehaviour)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ_RESULTS__SET_BEHAVIOUR, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, BEHAVIOUR_DESC, jResultsDbBehaviour);
}

// Get ResultsDb Behaviour Digest
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbBehaviourDigest(int id, char* projectName, char* resultsDbId, char* resultsDbBehaviourDigest, unsigned int* resultsDbBehaviourDigestCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_RESULTS__GET_BEHAVIOUR_DIGEST, RESULTS_NAME_DESC, resultsDbBehaviourDigest, resultsDbBehaviourDigestCapacity, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbBehaviourDigest(int id, char* projectName, char* resultsDbId, char* resultsDbBehaviourDigest, unsigned int* resultsDbBehaviourDigestCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbBehaviourDigest(id, projectName, resultsDbId, resultsDbBehaviourDigest, resultsDbBehaviourDigestCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbBehaviourDigest(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_RESULTS__GET_BEHAVIOUR_DIGEST, BEHAVIOUR_DIGEST_DESC, 48, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}
*/

// ProjectGetResultsDbSnapshotName
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotName(int id, char* projectName, char* resultsDbId, char* snapshotId, char* name, unsigned int* nameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_NAME, NAME_DESC, name, nameCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotName(int id, char* projectName, char* resultsDbId, char* snapshotId, char* name, unsigned int* nameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotName(id, projectName, resultsDbId, snapshotId, name, nameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_NAME, NAME_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectSetResultsDbSnapshotName
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbSnapshotName(int id, char* projectName, char* resultsDbId, char* snapshotId, char* name, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__SET_NAME, "ZZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, NAME_DESC, name);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbSnapshotName(int id, char* projectName, char* resultsDbId, char* snapshotId, char* name, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbSnapshotName(id, projectName, resultsDbId, snapshotId, name, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbSnapshotName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jstring jName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__SET_NAME, "ZZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, NAME_DESC, jName);
}

// ProjectGetResultsDbSnapshotDescription
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotDescription(int id, char* projectName, char* resultsDbId, char* snapshotId, char* description, unsigned int* descriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_DESCRIPTION, DESC_DESC, description, descriptionCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotDescription(int id, char* projectName, char* resultsDbId, char* snapshotId, char* description, unsigned int* descriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotDescription(id, projectName, resultsDbId, snapshotId, description, descriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_DESCRIPTION, DESC_DESC, 4096, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectSetResultsDbSnapshotDescription
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbSnapshotDescription(int id, char* projectName, char* resultsDbId, char* snapshotId, char* description, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__SET_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, DESC_DESC, description);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbSnapshotDescription(int id, char* projectName, char* resultsDbId, char* snapshotId, char* description, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbSnapshotDescription(id, projectName, resultsDbId, snapshotId, description, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbSnapshotDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jstring jDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__SET_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, DESC_DESC, jDescription);
}

// ProjectGetResultsDbSnapshotEngineHost
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotEngineHost(int id, char* projectName, char* resultsDbId, char* snapshotId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_ENGINE_HOST, ENGINE_HOST_DESC, engineHost, engineHostCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotEngineHost(int id, char* projectName, char* resultsDbId, char* snapshotId, char* engineHost, unsigned int* engineHostCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotEngineHost(id, projectName, resultsDbId, snapshotId, engineHost, engineHostCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotEngineHost(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_ENGINE_HOST, ENGINE_HOST_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectSetResultsDbSnapshotEngineHost
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbSnapshotEngineHost(int id, char* projectName, char* resultsDbId, char* snapshotId, char* engineHost, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__SET_ENGINE_HOST, "ZZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, ENGINE_HOST_DESC, engineHost);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbSnapshotEngineHost(int id, char* projectName, char* resultsDbId, char* snapshotId, char* engineHost, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbSnapshotEngineHost(id, projectName, resultsDbId, snapshotId, engineHost, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbSnapshotEngineHost(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jstring jEngineHost)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__SET_ENGINE_HOST, "ZZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, ENGINE_HOST_DESC, jEngineHost);
}

// ProjectGetResultsDbSnapshotEnginePort
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotEnginePort(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* enginePort, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_ENGINE_PORT, ENGINE_PORT_DESC, enginePort, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotEnginePort(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* enginePort, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotEnginePort(id, projectName, resultsDbId, snapshotId, enginePort, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotEnginePort(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_ENGINE_PORT, ENGINE_PORT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectSetResultsDbSnapshotEnginePort
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbSnapshotEnginePort(int id, char* projectName, char* resultsDbId, char* snapshotId, int enginePort, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__SET_ENGINE_PORT, "ZZZI", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, ENGINE_PORT_DESC, enginePort);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbSnapshotEnginePort(int id, char* projectName, char* resultsDbId, char* snapshotId, int enginePort, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbSnapshotEnginePort(id, projectName, resultsDbId, snapshotId, enginePort, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbSnapshotEnginePort(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jint jSnapshotEnginePort)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__SET_ENGINE_PORT, "ZZZI", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, ENGINE_PORT_DESC, jSnapshotEnginePort);
}

// ProjectGetResultsDbSnapshotLogLevel
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotLogLevel(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_LOG_LEVEL, LOG_LEVEL_DESC, logLevel, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotLogLevel(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* logLevel, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotLogLevel(id, projectName, resultsDbId, snapshotId, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotLogLevel(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_LOG_LEVEL, LOG_LEVEL_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectSetResultsDbSnapshotLogLevel
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbSnapshotLogLevel(int id, char* projectName, char* resultsDbId, char* snapshotId, int logLevel, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__SET_LOG_LEVEL, "ZZZI", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, LOG_LEVEL_DESC, logLevel);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbSnapshotLogLevel(int id, char* projectName, char* resultsDbId, char* snapshotId, int logLevel, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbSnapshotLogLevel(id, projectName, resultsDbId, snapshotId, logLevel, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbSnapshotLogLevel(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jint jLogLevel)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__SET_LOG_LEVEL, "ZZZI", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, LOG_LEVEL_DESC, jLogLevel);
}

// ProjectGetResultsDbSnapshotWaitTime
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotWaitTime(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotWaitTime(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotWaitTime(id, projectName, resultsDbId, snapshotId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_WAIT_TIME, WAIT_TIME_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectSetResultsDbSnapshotWaitTime
extern "C" __declspec(dllexport) int __cdecl ProjectSetResultsDbSnapshotWaitTime(int id, char* projectName, char* resultsDbId, char* snapshotId, int waitTime, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__SET_WAIT_TIME, "ZZZI", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId, WAIT_TIME_DESC, waitTime);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetResultsDbSnapshotWaitTime(int id, char* projectName, char* resultsDbId, char* snapshotId, int waitTime, int* errId, int* errMsgLen)
{
	return ProjectSetResultsDbSnapshotWaitTime(id, projectName, resultsDbId, snapshotId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetResultsDbSnapshotWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId, jint jWaitTime)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__SET_WAIT_TIME, "ZZZI", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId, WAIT_TIME_DESC, jWaitTime);
}

// ProjectRunResultsDbSnapshot
extern "C" __declspec(dllexport) int __cdecl ProjectRunResultsDbSnapshot(int id, char* projectName, char* resultsDbId, char* snapshotId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__RUN, RUN_GUID_DESC, runGuid, runGuidCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectRunResultsDbSnapshot(int id, char* projectName, char* resultsDbId, char* snapshotId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return ProjectRunResultsDbSnapshot(id, projectName, resultsDbId, snapshotId, runGuid, runGuidCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectRunResultsDbSnapshot(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__RUN, RUN_GUID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectGetResultsDbSnapshotRuns
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotRuns(int id, char* projectName, char* resultsDbId, char* snapshotId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotRuns(int id, char* projectName, char* resultsDbId, char* snapshotId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotRuns(id, projectName, resultsDbId, snapshotId, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_RUNS, RUNS_DESC, 512, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

// ProjectGetResultsDbSnapshotRunsCount
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbSnapshotRunsCount(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, RDB_SNP__GET_RUNS_COUNT, RUNS_COUNT_DESC, runsCount, "ZZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbSnapshotRunsCount(int id, char* projectName, char* resultsDbId, char* snapshotId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbSnapshotRunsCount(id, projectName, resultsDbId, snapshotId, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbSnapshotRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, RDB_SNP__GET_RUNS_COUNT, RUNS_COUNT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId, SNAPSHOT_ID_DESC, jSnapshotId);
}

/*
// Get ResultsDb Component Wait-Time (i.e. the wait-time embedded within the task (component) that is the root behaviour of the ResultsDb)
extern "C" __declspec(dllexport) int __cdecl ProjectGetResultsDbComponentWaitTime(int id, char* projectName, char* resultsDbId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_RESULTS__GET_COMPONENT_WAIT_TIME, WAIT_TIME_DESC, waitTime, "ZZ", PROJECT_NAME_DESC, projectName, RESULTS_ID_DESC, resultsDbId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetResultsDbComponentWaitTime(int id, char* projectName, char* resultsDbId, unsigned int* waitTime, int* errId, int* errMsgLen)
{
	return ProjectGetResultsDbComponentWaitTime(id, projectName, resultsDbId, waitTime, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetResultsDbComponentWaitTime(JNIEnv* env, jobject caller, jstring jProjectName, jstring jResultsDbId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ_RESULTS__GET_COMPONENT_WAIT_TIME, WAIT_TIME_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, RESULTS_ID_DESC, jResultsDbId);
}
*/

// Get All Components
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponents(int id, char* projectName, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENTS, COMPONENTS_DESC, componentIdsList, componentIdsListCapacity, "Z", PROJECT_NAME_DESC, projectName);
}	
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponents(int id, char* projectName, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponents(id, projectName, componentIdsList, componentIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponents(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENTS, COMPONENTS_DESC, 512, "Z", PROJECT_NAME_DESC, jProjectName);
}

// Delete Component
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteComponent(int id, char* projectName, char* componentId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__DELETE_COMPONENT, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteComponent(int id, char* projectName, char* componentId, int* errId, int* errMsgLen)
{
	return ProjectDeleteComponent(id, projectName, componentId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteComponent(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__DELETE_COMPONENT, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Get Component Type
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentType(int id, char* projectName, char* componentId, char* componentType, unsigned int* componentTypeCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_TYPE, COMPONENT_TYPE_DESC, componentType, componentTypeCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentType(int id, char* projectName, char* componentId, char* componentType, unsigned int* componentTypeCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentType(id, projectName, componentId, componentType, componentTypeCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentType(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_TYPE, COMPONENT_TYPE_DESC, 4, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Set Component Type
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentType(int id, char* projectName, char* componentId, char* componentType, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENT_TYPE, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, COMPONENT_TYPE_DESC, componentType);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentType(int id, char* projectName, char* componentId, char* componentType, int* errId, int* errMsgLen)
{
	return ProjectSetComponentType(id, projectName, componentId, componentType, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentType(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jstring jComponentType)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENT_TYPE, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, COMPONENT_TYPE_DESC, jComponentType);
}



// Get Component Name
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentName(int id, char* projectName, char* componentId, char* componentName, unsigned int* componentNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_NAME, COMPONENT_NAME_DESC, componentName, componentNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentName(int id, char* projectName, char* componentId, char* componentName, unsigned int* componentNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentName(id, projectName, componentId, componentName, componentNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_NAME, COMPONENT_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Set Component Name
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentName(int id, char* projectName, char* componentId, char* componentName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENT_NAME, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, COMPONENT_NAME_DESC, componentName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentName(int id, char* projectName, char* componentId, char* componentName, int* errId, int* errMsgLen)
{
	return ProjectSetComponentName(id, projectName, componentId, componentName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jstring jComponentName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENT_NAME, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, COMPONENT_NAME_DESC, jComponentName);
}

// Get Component Description
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, unsigned int* componentDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_DESCRIPTION, COMPONENT_DESC_DESC, componentDescription, componentDescriptionCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, unsigned int* componentDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentDescription(id, projectName, componentId, componentDescription, componentDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_DESCRIPTION, COMPONENT_DESC_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Set Component Description
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENT_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, COMPONENT_DESC_DESC, componentDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentDescription(int id, char* projectName, char* componentId, char* componentDescription, int* errId, int* errMsgLen)
{
	return ProjectSetComponentDescription(id, projectName, componentId, componentDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jstring jComponentDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENT_DESCRIPTION, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, COMPONENT_DESC_DESC, jComponentDescription);
}

// ProjectGetComponentBehaviour
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, unsigned int* componentBehaviourCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_BEHAVIOUR, COMPONENT_BEHAVIOUR_DESC, componentBehaviour, componentBehaviourCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, unsigned int* componentBehaviourCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentBehaviour(id, projectName, componentId, componentBehaviour, componentBehaviourCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	jint size = JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_BEHAVIOUR_SIZE, BEHAVIOUR_SIZE_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_BEHAVIOUR, COMPONENT_BEHAVIOUR_DESC, (unsigned int)(size + 1), "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// ProjectSetComponentBehaviour
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENT_BEHAVIOUR, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, COMPONENT_BEHAVIOUR_DESC, componentBehaviour);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentBehaviour(int id, char* projectName, char* componentId, char* componentBehaviour, int* errId, int* errMsgLen)
{
	return ProjectSetComponentBehaviour(id, projectName, componentId, componentBehaviour, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jstring jComponentBehaviour)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENT_BEHAVIOUR, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, COMPONENT_BEHAVIOUR_DESC, jComponentBehaviour);
}

// ProjectGetComponentBehaviourSize
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentBehaviourSize(int id, char* projectName, char* componentId, unsigned int* behaviourSize, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_BEHAVIOUR_SIZE, BEHAVIOUR_SIZE_DESC, behaviourSize, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentBehaviourSize(int id, char* projectName, char* componentId, unsigned int* behaviourSize, int* errId, int* errMsgLen)
{
	return ProjectGetComponentBehaviourSize(id, projectName, componentId, behaviourSize, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentBehaviourSize(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_BEHAVIOUR_SIZE, BEHAVIOUR_SIZE_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// ProjectGetComponentBehaviourDigest
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentBehaviourDigest(int id, char* projectName, char* componentId, char* componentBehaviourDigest, unsigned int* componentBehaviourDigestCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST, BEHAVIOUR_DIGEST_DESC, componentBehaviourDigest, componentBehaviourDigestCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentBehaviourDigest(int id, char* projectName, char* componentId, char* componentBehaviourDigest, unsigned int* componentBehaviourDigestCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentBehaviourDigest(id, projectName, componentId, componentBehaviourDigest, componentBehaviourDigestCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentBehaviourDigest(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST, BEHAVIOUR_DIGEST_DESC, 48, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// ProjectGetComponentHint
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentHint(int id, char* projectName, char* componentId, unsigned int* componentHint, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_HINT, COMPONENT_HINT_DESC, componentHint, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentHint(int id, char* projectName, char* componentId, unsigned int* componentHint, int* errId, int* errMsgLen)
{
	return ProjectGetComponentHint(id, projectName, componentId, componentHint, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentHint(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_HINT, COMPONENT_HINT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// ProjectSetComponentHint
extern "C" __declspec(dllexport) int __cdecl ProjectSetComponentHint(int id, char* projectName, char* componentId, int componentHint, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_COMPONENT_HINT, "ZZI", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, COMPONENT_HINT_DESC, componentHint);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetComponentHint(int id, char* projectName, char* componentId, int componentHint, int* errId, int* errMsgLen)
{
	return ProjectSetComponentHint(id, projectName, componentId, componentHint, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetComponentHint(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jint jComponentHint)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_COMPONENT_HINT, "ZZI", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, COMPONENT_HINT_DESC, jComponentHint);
}

// Get Component Deprecated
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentDeprecated(int id, char* projectName, char* componentId, unsigned int* componentDeprecated, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_DEPRECATED, COMPONENT_DEPRECATED_DESC, componentDeprecated, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentDeprecated(int id, char* projectName, char* componentId, unsigned int* componentDeprecated, int* errId, int* errMsgLen)
{
	return ProjectGetComponentDeprecated(id, projectName, componentId, componentDeprecated, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentDeprecated(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_DEPRECATED, COMPONENT_DEPRECATED_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Create Custom Template
extern "C" __declspec(dllexport) int __cdecl ProjectCreateCustomTemplate(int id, char* projectName, char* componentId, char* templatesFolderId, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__CREATE_CUSTOM_TEMPLATE, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId, TEMPLATES_FOLDER_ID_DESC, templatesFolderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectCreateCustomTemplate(int id, char* projectName, char* componentId, char* templatesFolderId, int* errId, int* errMsgLen)
{
	return ProjectCreateCustomTemplate(id, projectName, componentId, templatesFolderId, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectCreateCustomTemplate(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId, jstring jTemplatesFolderId)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__CREATE_CUSTOM_TEMPLATE, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId, TEMPLATES_FOLDER_ID_DESC, jTemplatesFolderId);
}


// Get Component Types
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentTypes(int id, char* projectName, char* componentTypesList, unsigned int* componentTypesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_TYPES, COMPONENT_TYPES_DESC, componentTypesList, componentTypesListCapacity, "Z", PROJECT_NAME_DESC, projectName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentTypes(int id, char* projectName, char* componentTypesList, unsigned int* componentTypesListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentTypes(id, projectName, componentTypesList, componentTypesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentTypes(JNIEnv* env, jobject caller, jstring jProjectName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_TYPES, COMPONENT_TYPES_DESC, 512, "Z", PROJECT_NAME_DESC, jProjectName);
}

// ProjectFolderCreateComponent
extern "C" __declspec(dllexport) int __cdecl ProjectFolderCreateComponent(int id, char* projectName, char* folderId, char* componentName, char* componentBehaviour, int componentHint, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__CREATE_COMPONENT, COMPONENT_ID_DESC, componentId, componentIdCapacity, "ZZZZI", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId, COMPONENT_NAME_DESC, componentName, COMPONENT_BEHAVIOUR_DESC, componentBehaviour, COMPONENT_HINT_DESC, componentHint);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderCreateComponent(int id, char* projectName, char* folderId, char* componentName, char* componentBehaviour, int componentHint, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectFolderCreateComponent(id, projectName, folderId, componentName, componentBehaviour, componentHint, componentId, componentIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderCreateComponent(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId, jstring jComponentName, jstring jComponentBehaviour, jint jComponentHint)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__CREATE_COMPONENT, COMPONENT_ID_DESC, 33, "ZZZZI", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId, COMPONENT_NAME_DESC, jComponentName, COMPONENT_BEHAVIOUR_DESC, jComponentBehaviour, COMPONENT_HINT_DESC, jComponentHint);
}

// ProjectFolderGetComponentsCount
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetComponentsCount(int id, char* projectName, char* folderId, unsigned int* componentsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_COMPONENTS_COUNT, COMPONENTS_COUNT_DESC, componentsCount, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetComponentsCount(int id, char* projectName, char* folderId, unsigned int* componentsCount, int* errId, int* errMsgLen)
{
	return ProjectFolderGetComponentsCount(id, projectName, folderId, componentsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetComponentsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_COMPONENTS_COUNT, COMPONENTS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// ProjectFolderGetComponents
extern "C" __declspec(dllexport) int __cdecl ProjectFolderGetComponents(int id, char* projectName, char* folderId, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ_FLD__GET_COMPONENTS, COMPONENTS_DESC, componentIdsList, componentIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, FOLDER_ID_DESC, folderId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectFolderGetComponents(int id, char* projectName, char* folderId, char* componentIdsList, unsigned int* componentIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectFolderGetComponents(id, projectName, folderId, componentIdsList, componentIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectFolderGetComponents(JNIEnv* env, jobject caller, jstring jProjectName, jstring jFolderId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ_FLD__GET_COMPONENTS, COMPONENTS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, FOLDER_ID_DESC, jFolderId);
}

// Get Workflow Placeholders Names
extern "C" __declspec(dllexport) int __cdecl ProjectGetWorkflowPlaceholderNames(int id, char* projectName, char* workflowId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES, PLACEHOLDER_NAMES_DESC, placeholderNamesList, placeholderNamesListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, WORKFLOW_ID_DESC, workflowId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetWorkflowPlaceholderNames(int id, char* projectName, char* workflowId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetWorkflowPlaceholderNames(id, projectName, workflowId, placeholderNamesList, placeholderNamesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetWorkflowPlaceholderNames(JNIEnv* env, jobject caller, jstring jProjectName, jstring jWorkflowId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES, PLACEHOLDER_NAMES_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, WORKFLOW_ID_DESC, jWorkflowId);
}

// Get Test Component-Mapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetTestComponentMapping(int id, char* projectName, char* testId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_TEST_COMPONENT_MAPPING, COMPONENT_MAPPING_ID_DESC, componentMappingId, componentMappingIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetTestComponentMapping(int id, char* projectName, char* testId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetTestComponentMapping(id, projectName, testId, componentMappingId, componentMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetTestComponentMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_TEST_COMPONENT_MAPPING, COMPONENT_MAPPING_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId);
}

// Map Test Component
extern "C" __declspec(dllexport) int __cdecl ProjectMapTestComponent(int id, char* projectName, char* testId, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__MAP_TEST_COMPONENT, COMPONENT_MAPPING_ID_DESC, componentMappingId, componentMappingIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, TEST_ID_DESC, testId, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectMapTestComponent(int id, char* projectName, char* testId, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectMapTestComponent(id, projectName, testId, componentId, componentMappingId, componentMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectMapTestComponent(JNIEnv* env, jobject caller, jstring jProjectName, jstring jTestId, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__MAP_TEST_COMPONENT, COMPONENT_MAPPING_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, TEST_ID_DESC, jTestId, COMPONENT_ID_DESC, jComponentId);
}

// Get Placeholder Component-Mapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetPlaceholderComponentMapping(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING, COMPONENT_MAPPING_ID_DESC, componentMappingId, componentMappingIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_MAPPING_ID_DESC, workflowComponentMappingId, PLACEHOLDER_NAME_DESC, placeholderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetPlaceholderComponentMapping(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetPlaceholderComponentMapping(id, projectName, workflowComponentMappingId, placeholderName, componentMappingId, componentMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetPlaceholderComponentMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jWorkflowComponentMappingId, jstring jPlaceholderName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING, COMPONENT_MAPPING_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_MAPPING_ID_DESC, jWorkflowComponentMappingId, PLACEHOLDER_NAME_DESC, jPlaceholderName);
}

// Map Placeholder Component
extern "C" __declspec(dllexport) int __cdecl ProjectMapPlaceholderComponent(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__MAP_PLACEHOLDER_COMPONENT, COMPONENT_MAPPING_ID_DESC, componentMappingId, componentMappingIdCapacity,"ZZZZ", PROJECT_NAME_DESC, projectName, COMPONENT_MAPPING_ID_DESC, workflowComponentMappingId, PLACEHOLDER_NAME_DESC, placeholderName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectMapPlaceholderComponent(int id, char* projectName, char* workflowComponentMappingId, char* placeholderName, char* componentId, char* componentMappingId, unsigned int* componentMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectMapPlaceholderComponent(id, projectName, workflowComponentMappingId, placeholderName, componentId, componentMappingId, componentMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectMapPlaceholderComponent(JNIEnv* env, jobject caller, jstring jProjectName, jstring jWorkflowComponentMappingId, jstring jPlaceholderName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__MAP_PLACEHOLDER_COMPONENT, COMPONENT_MAPPING_ID_DESC, 33, "ZZZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_MAPPING_ID_DESC, jWorkflowComponentMappingId, PLACEHOLDER_NAME_DESC, jPlaceholderName, COMPONENT_ID_DESC, jComponentId);
}

// Get Component For Component-Mapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentForMapping(int id, char* projectName, char* componentMappingId, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_FOR_MAPPING, COMPONENT_ID_DESC, componentId, componentIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_MAPPING_ID_DESC, componentMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentForMapping(int id, char* projectName, char* componentMappingId, char* componentId, unsigned int* componentIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentForMapping(id, projectName, componentMappingId, componentId, componentIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentForMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_FOR_MAPPING, COMPONENT_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_MAPPING_ID_DESC, jComponentMappingId);
}

// Get Component-Mapping Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentMappingCount(int id, char* projectName, char* componentId, unsigned int* componentMappingCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_MAPPING_COUNT, COMPONENT_MAPPING_COUNT_DESC, (unsigned int*)componentMappingCount, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentMappingCount(int id, char* projectName, char* componentId, unsigned int* componentMappingCount, int* errId, int* errMsgLen)
{
	return ProjectGetComponentMappingCount(id, projectName, componentId, componentMappingCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentMappingCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_MAPPING_COUNT, COMPONENT_MAPPING_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Get Component Mapping Tests, i.e. tests with 1 or more placeholders mapped to the specified component.
extern "C" __declspec(dllexport) int __cdecl ProjectGetComponentMappingTests(int id, char* projectName, char* componentId, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_COMPONENT_MAPPING_TESTS, PLACEHOLDER_NAMES_DESC, testIdsList, testIdsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, COMPONENT_ID_DESC, componentId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetComponentMappingTests(int id, char* projectName, char* componentId, char* testIdsList, unsigned int* testIdsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetComponentMappingTests(id, projectName, componentId, testIdsList, testIdsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetComponentMappingTests(JNIEnv* env, jobject caller, jstring jProjectName, jstring jComponentId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_COMPONENT_MAPPING_TESTS, TEST_IDS_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, COMPONENT_ID_DESC, jComponentId);
}

// Get BehaviourMapping-Workflow Placeholders Names
extern "C" __declspec(dllexport) int __cdecl ProjectGetBehaviourMappingWorkflowPlaceholderNames(int id, char* projectName, char* behaviourMappingId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES, PLACEHOLDER_NAMES_DESC, placeholderNamesList, placeholderNamesListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetBehaviourMappingWorkflowPlaceholderNames(int id, char* projectName, char* behaviourMappingId, char* placeholderNamesList, unsigned int* placeholderNamesListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetBehaviourMappingWorkflowPlaceholderNames(id, projectName, behaviourMappingId, placeholderNamesList, placeholderNamesListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetBehaviourMappingWorkflowPlaceholderNames(JNIEnv* env, jobject caller, jstring jProjectName, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES, PLACEHOLDER_NAMES_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}

// Get Snapshot Behaviour-Mapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotBehaviourMapping(int id, char* projectName, char* snapshotId, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId, behaviourMappingIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotBehaviourMapping(int id, char* projectName, char* snapshotId, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotBehaviourMapping(id, projectName, snapshotId, behaviourMappingId, behaviourMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotBehaviourMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Placeholder Behaviour-Mapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetPlaceholderBehaviourMapping(int id, char* projectName, char* workflowBehaviourMappingId, char* placeholderName, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId, behaviourMappingIdCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, BEHAVIOUR_MAPPING_ID_DESC, workflowBehaviourMappingId, PLACEHOLDER_NAME_DESC, placeholderName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetPlaceholderBehaviourMapping(int id, char* projectName, char* workflowBehaviourMappingId, char* placeholderName, char* behaviourMappingId, unsigned int* behaviourMappingIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetPlaceholderBehaviourMapping(id, projectName, workflowBehaviourMappingId, placeholderName, behaviourMappingId, behaviourMappingIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetPlaceholderBehaviourMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jWorkflowBehaviourMappingId, jstring jPlaceholderName)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING, BEHAVIOUR_MAPPING_ID_DESC, 33, "ZZZ", PROJECT_NAME_DESC, jProjectName, BEHAVIOUR_MAPPING_ID_DESC, jWorkflowBehaviourMappingId, PLACEHOLDER_NAME_DESC, jPlaceholderName);
}

// Get BehaviourMapping Type
extern "C" __declspec(dllexport) int __cdecl ProjectGetBehaviourMappingType(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingType, unsigned int* behaviourMappingTypeCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_BEHAVIOUR_MAPPING_TYPE, BEHAVIOUR_MAPPING_TYPE_DESC, behaviourMappingType, behaviourMappingTypeCapacity, "ZZ", PROJECT_NAME_DESC, projectName, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetBehaviourMappingType(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingType, unsigned int* behaviourMappingTypeCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetBehaviourMappingType(id, projectName, behaviourMappingId, behaviourMappingType, behaviourMappingTypeCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetBehaviourMappingType(JNIEnv* env, jobject caller, jstring jProjectName, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_BEHAVIOUR_MAPPING_TYPE, BEHAVIOUR_MAPPING_TYPE_DESC, 4, "ZZ", PROJECT_NAME_DESC, jProjectName, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}

// Get BehaviourMapping Name
extern "C" __declspec(dllexport) int __cdecl ProjectGetBehaviourMappingName(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingName, unsigned int* behaviourMappingNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_BEHAVIOUR_MAPPING_NAME, BEHAVIOUR_MAPPING_NAME_DESC, behaviourMappingName, behaviourMappingNameCapacity, "ZZ", PROJECT_NAME_DESC, projectName, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetBehaviourMappingName(int id, char* projectName, char* behaviourMappingId, char* behaviourMappingName, unsigned int* behaviourMappingNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetBehaviourMappingName(id, projectName, behaviourMappingId, behaviourMappingName, behaviourMappingNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetBehaviourMappingName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_BEHAVIOUR_MAPPING_NAME, BEHAVIOUR_MAPPING_NAME_DESC, 256, "ZZ", PROJECT_NAME_DESC, jProjectName, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}


// Get Behaviour For Behaviour-Mapping
extern "C" __declspec(dllexport) int __cdecl ProjectGetBehaviourForMapping(int id, char* projectName, char* behaviourMappingId, char* behaviourId, unsigned int* behaviourIdCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_BEHAVIOUR_FOR_MAPPING, BEHAVIOUR_ID_DESC, behaviourId, behaviourIdCapacity, "ZZ", PROJECT_NAME_DESC, projectName, BEHAVIOUR_MAPPING_ID_DESC, behaviourMappingId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetBehaviourForMapping(int id, char* projectName, char* behaviourMappingId, char* behaviourId, unsigned int* behaviourIdCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetBehaviourForMapping(id, projectName, behaviourMappingId, behaviourId, behaviourIdCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetBehaviourForMapping(JNIEnv* env, jobject caller, jstring jProjectName, jstring jBehaviourMappingId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_BEHAVIOUR_FOR_MAPPING, BEHAVIOUR_ID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, BEHAVIOUR_MAPPING_ID_DESC, jBehaviourMappingId);
}

// Get Behaviour Behaviour
extern "C" __declspec(dllexport) int __cdecl ProjectGetBehaviourBehaviour(int id, char* projectName, char* behaviourId, char* behaviour, unsigned int* behaviourCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_BEHAVIOUR_BEHAVIOUR, BEHAVIOUR_BEHAVIOUR_DESC, behaviour, behaviourCapacity, "ZZ", PROJECT_NAME_DESC, projectName, BEHAVIOUR_ID_DESC, behaviourId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetBehaviourBehaviour(int id, char* projectName, char* behaviourId, char* behaviour, unsigned int* behaviourCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetBehaviourBehaviour(id, projectName, behaviourId, behaviour, behaviourCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetBehaviourBehaviour(JNIEnv* env, jobject caller, jstring jProjectName, jstring jBehaviourId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_BEHAVIOUR_BEHAVIOUR, BEHAVIOUR_BEHAVIOUR_DESC, 4096, "ZZ", PROJECT_NAME_DESC, jProjectName, BEHAVIOUR_ID_DESC, jBehaviourId);
}

// Run Snapshot
extern "C" __declspec(dllexport) int __cdecl ProjectRunSnapshot(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__RUN_SNAPSHOT, RUN_GUID_DESC, runGuid, runGuidCapacity, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectRunSnapshot(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runGuidCapacity, int* errId, int* errMsgLen)
{
	return ProjectRunSnapshot(id, projectName, snapshotId, runGuid, runGuidCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectRunSnapshot(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__RUN_SNAPSHOT, RUN_GUID_DESC, 33, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Snapshot Runs
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotRuns(int id, char* projectName, char* snapshotId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotRuns(int id, char* projectName, char* snapshotId, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotRuns(id, projectName, snapshotId, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_RUNS, RUNS_DESC, 512, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Get Snapshot Runs Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotRunsCount(int id, char* projectName, char* snapshotId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_RUNS_COUNT, RUNS_COUNT_DESC, runsCount, "ZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotRunsCount(int id, char* projectName, char* snapshotId, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotRunsCount(id, projectName, snapshotId, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_RUNS_COUNT, RUNS_COUNT_DESC, "ZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId);
}

// Delete Run
extern "C" __declspec(dllexport) int __cdecl ProjectDeleteSnapshotRun(int id, char* projectName, char* snapshotId, char* runGuid, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__DELETE_SNAPSHOT_RUN, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectDeleteSnapshotRun(int id, char* projectName, char* snapshotId, char* runGuid, int* errId, int* errMsgLen)
{
	return ProjectDeleteSnapshotRun(id, projectName, snapshotId, runGuid, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectDeleteSnapshotRun(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__DELETE_SNAPSHOT_RUN, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid);
}

// Get Run Name
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_RUN_NAME, RUN_NAME_DESC, runName, runNameCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, unsigned int* runNameCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotRunName(id, projectName, snapshotId, runGuid, runName, runNameCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotRunName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_RUN_NAME, RUN_NAME_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid);
}

// Set Run Name
extern "C" __declspec(dllexport) int __cdecl ProjectSetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_SNAPSHOT_RUN_NAME, "ZZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid, RUN_NAME_DESC, runName);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetSnapshotRunName(int id, char* projectName, char* snapshotId, char* runGuid, char* runName, int* errId, int* errMsgLen)
{
	return ProjectSetSnapshotRunName(id, projectName, snapshotId, runGuid, runName, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetSnapshotRunName(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid, jstring jRunName)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_SNAPSHOT_RUN_NAME, "ZZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid, RUN_NAME_DESC, jRunName);
}

// Get Run Description
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_RUN_DESCRIPTION, RUN_DESC_DESC, runDescription, runDescriptionCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, unsigned int* runDescriptionCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotRunDescription(id, projectName, snapshotId, runGuid, runDescription, runDescriptionCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotRunDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_RUN_DESCRIPTION, RUN_DESC_DESC, 256, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid);
}

// Set Run Description
extern "C" __declspec(dllexport) int __cdecl ProjectSetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, int* errId, int* errMsgLen)
{
	return VoidTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__SET_SNAPSHOT_RUN_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid, RUN_DESC_DESC, runDescription);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectSetSnapshotRunDescription(int id, char* projectName, char* snapshotId, char* runGuid, char* runDescription, int* errId, int* errMsgLen)
{
	return ProjectSetSnapshotRunDescription(id, projectName, snapshotId, runGuid, runDescription, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectSetSnapshotRunDescription(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid, jstring jRunDescription)
{
	return JVoidTransaction(env, caller, NULL, CONTROLLER, PRJ__SET_SNAPSHOT_RUN_DESCRIPTION, "ZZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid, RUN_DESC_DESC, jRunDescription);
}

// Get Child-Runs
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotChildRuns(int id, char* projectName, char* snapshotId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return StringTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_CHILD_RUNS, RUNS_DESC, runGuidsList, runGuidsListCapacity, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotChildRuns(int id, char* projectName, char* snapshotId, char* runGuid, char* runGuidsList, unsigned int* runGuidsListCapacity, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotChildRuns(id, projectName, snapshotId, runGuid, runGuidsList, runGuidsListCapacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotChildRuns(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid)
{
	return JStringTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_CHILD_RUNS, RUNS_DESC, 512, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid);
}

// Get Child-Runs Count
extern "C" __declspec(dllexport) int __cdecl ProjectGetSnapshotChildRunsCount(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return IntTransaction(NULL, errId, errMsgLen, NULL, CONTROLLER, id, PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT, RUNS_COUNT_DESC, (unsigned int*)runsCount, "ZZZ", PROJECT_NAME_DESC, projectName, SNAPSHOT_ID_DESC, snapshotId, RUN_GUID_DESC, runGuid);
}
extern "C" __declspec(dllexport) int __stdcall StdProjectGetSnapshotChildRunsCount(int id, char* projectName, char* snapshotId, char* runGuid, unsigned int* runsCount, int* errId, int* errMsgLen)
{
	return ProjectGetSnapshotChildRunsCount(id, projectName,snapshotId, runGuid, runsCount, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiController_jniProjectGetSnapshotChildRunsCount(JNIEnv* env, jobject caller, jstring jProjectName, jstring jSnapshotId, jstring jRunGuid)
{
	return JIntTransaction(env, caller, NULL, CONTROLLER, PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT, RUNS_COUNT_DESC, "ZZZ", PROJECT_NAME_DESC, jProjectName, SNAPSHOT_ID_DESC, jSnapshotId, RUN_GUID_DESC, jRunGuid);
}


