#include "shared.hpp"
#include <Lmcons.h>
#include "message.h"
#include "fileutil.hpp"

static char* GLOBAL_THINCLIENT_WORKAREA = "%ALLUSERSPROFILE%\\Scapa\\ThinClient\\";

static char* LOGIN_STORM_MUTEX_NAME = "Global\\STPPThinClientLoginStormMutex";
static char* LOGIN_STORM_FILE_NAME = "LoginStorm.txt";
static unsigned long LOGIN_STORM_TIMEOUT = 10000;
static HANDLE loginStormMutex = NULL;

static char* SCRIPT_PIPE_FILE_NAME = "ScriptPipe.txt";

int GetRegistryValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HKEY key, char*keyDesc, char* path, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;
	HKEY hkScapa = NULL;
	LONG result;

	sprintf(methodDesc, "%s::GetRegistryValue\0", callingMethod);

	if ((result = RegOpenKeyEx(key, path, 0, KEY_READ, &hkScapa)) == ERROR_SUCCESS)
	{
		DWORD sz = PIPE_NAME_SIZE;

		if ((result = RegQueryValueEx(hkScapa, name, NULL, NULL, (LPBYTE)val, &sz)) == ERROR_SUCCESS)
		{
			retval = val && strlen(val);
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Get registry value succeeded - Key:[%s\\%s\\%s] - Value:[%s]", keyDesc, path, name, retval?val:"<empty>");
		}
		else
			logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Get registry value failed - System.RegQueryValueEx(%s\\%s\\%s) failed", keyDesc, path, name);

		RegCloseKey(hkScapa);
	}
	else
		logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Get registry value failed - System.RegOpenKeyEx(%s\\%s) failed", keyDesc, path);

	free(methodDesc);
	
	return retval;
}

int SetRegistryValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HKEY key, char*keyDesc, char* path, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	HKEY hkScapa = NULL;
	LONG result;

	sprintf(methodDesc, "%s::SetRegistryValue\0", callingMethod);

	if ((result = RegCreateKeyEx(key, path, 0, NULL, REG_OPTION_VOLATILE, KEY_WRITE, NULL, &hkScapa, NULL)) == ERROR_SUCCESS)
	{
		if ((result = RegSetValueEx(hkScapa, name, 0, REG_SZ, (const unsigned char *)val, val ? (strlen((const char *)val) + 1) : 0)) == ERROR_SUCCESS)
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Set registry value succeeded - Key:[%s\\%s\\%s] - Value:[%s]", keyDesc, path, name, val&&strlen(val)?val:"<empty>");
		else
			logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Set registry value failed - System.RegSetValueEx(%s\\%s\\%s, %s) failed", keyDesc, path, name, val&&strlen(val)?val:"<empty>");

		RegCloseKey(hkScapa);
	}
	else
		logger->Log(se, LOG_VERBOSE, result, methodDesc, logData, "Set registry value failed - System.RegCreateKeyEx(%s\\%s) failed", keyDesc, path);

	free(methodDesc);
	
	return result==ERROR_SUCCESS;
}

int GetEnvarSharedValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *name, char val[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;
	DWORD sz = PIPE_NAME_SIZE;

	sprintf(methodDesc, "%s::GetEnvarSharedValue\0", callingMethod);
	
	if((retval = GetEnvironmentVariable(name, val, sz)))
	{
		retval = val && strlen(val);
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "EnvironmentVariable - Name:[%s] - Value:[%s]", name, retval?val:"<empty>");
	}
	else
		logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Cannot read environment variable - Name:[%s]", name);

	free(methodDesc);
	
	return retval;
}

int SetSharedValue(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *name, char val[], BOOL envOnly)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int success = FALSE;

	sprintf(methodDesc, "%s::%sSharedValue\0", callingMethod, val&&strlen(val)?"Set":"Clear");

	if ((success = SetEnvironmentVariable(name, val)))
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Set environment variable succeeded - Name:[%s] - Value:[%s]", name, val&&strlen(val) ? val : "<empty>");
	else
		logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Set environment variable failed - System.SetEnvironmentVariable(%s, %s) failed", name, val&&strlen(val)?val:"<empty>");

	if (!envOnly)
	{
		success = SetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, name, val) || success;

		success = SetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, name, val) || success;
	}

	free(methodDesc);
	
	return success;
}

int SetPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[], BOOL envOnly)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;

	sprintf(methodDesc, "%s::SetPipeName\0", callingMethod);

	if ((retval = SetSharedValue(methodDesc, se, logger, logData, SHMEM_REGKEY, shmem, envOnly)))
	{
		char srvPID[PIPE_NAME_SIZE];

		if (pipeName && strlen(pipeName))
			sprintf(srvPID, "%lu\0", GetCurrentProcessId());
		else
			sprintf(srvPID, "\0");

		if ((retval = SetSharedValue(methodDesc, se, logger, logData, SRVPID_REGKEY, srvPID, envOnly)))
			retval = SetSharedValue(methodDesc, se, logger, logData, PIPENAME_REGKEY, pipeName, envOnly);
	}

	free(methodDesc);

	return retval;
}

char* ansiiFileContents(const char* filePath)
{
	FILE* file;
	char* contents = NULL;

	if ((file = fopen(filePath, "rb")) != NULL)
	{
		long fileSize;

		fseek(file, 0L, SEEK_END);
		fileSize = ftell(file);
		rewind(file);

		contents = (char*)malloc(fileSize + 1);
		memset(contents, 0, fileSize + 1);

		if (fileSize > 0)
			for (int i = 0; i < fileSize; i++)
				contents[i] = fgetc(file);
		else
			contents[0] = 0;

		fclose(file);
	}

	return contents;
}

int parseLine(char* methodDesc, void* se, Logger* logger, LoggerUser *logData, char* line, char shmem[], char pipeName[], char serverPID[])
{
	int retval = FALSE;
	char* cursor = line;
	char* separator = strstr(cursor, ">>");

	if (separator)
	{
		long len = separator - cursor;

		memcpy(shmem, cursor, len);
		memset(shmem + len, 0, 1);

		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Name:[SharedMemory] - Value:[%s]", shmem);

		cursor += len + 2;

		separator = strstr(cursor, ">>");

		if (separator)
		{
			len = separator - cursor;

			memcpy(pipeName, cursor, len);
			memset(pipeName + len, 0, 1);

			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Name:[NamedPipe] - Value:[%s]", pipeName);

			sprintf(serverPID, separator + 2);

			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Name:[ServerPID] - Value:[%s]", serverPID);

			retval = TRUE;
		}
	}

	if (!retval)
		logger->Log(se, LOG_WARNING, 0, methodDesc, logData, "Could not parse shmem-name, pipe-name and pid from data '%s'", line);

	return retval;
}

HANDLE CreateHostLevelMutex(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* mutexName)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(mutexName) + 32));
	HANDLE mutex = NULL;
	SECURITY_DESCRIPTOR sd;

	sprintf(methodDesc, "%s::CreateHostLevelMutex(%s)\0", callingMethod, mutexName);

	if (InitializeSecurityDescriptor(&sd, SECURITY_DESCRIPTOR_REVISION))
	{
		if (SetSecurityDescriptorDacl(&sd, TRUE, NULL, FALSE))
		{
			SECURITY_ATTRIBUTES sa;

			sa.nLength = sizeof(SECURITY_ATTRIBUTES);
			sa.bInheritHandle = FALSE;
			sa.lpSecurityDescriptor = &sd;

			if (!(mutex = CreateMutexEx(&sa, mutexName, 0, SYNCHRONIZE)))
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateMutexEx Failed");
		}
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "SetSecurityDescriptionDacl Failed");
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "InitializeSecurityDescriptor Failed");

	free(methodDesc);

	return mutex;
}

HANDLE CreateAccessibleNamedPipe(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* pipeName)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(pipeName) + 32));
	HANDLE namedPipe = NULL;
	SECURITY_DESCRIPTOR sd;

	sprintf(methodDesc, "%s::CreateAccessibleNamedPipe(%s)\0", callingMethod, pipeName);

	if (InitializeSecurityDescriptor(&sd, SECURITY_DESCRIPTOR_REVISION))
	{
		if (SetSecurityDescriptorDacl(&sd, TRUE, NULL, FALSE))
		{
			SECURITY_ATTRIBUTES sa;

			sa.nLength = sizeof(SECURITY_ATTRIBUTES);
			sa.bInheritHandle = FALSE;
			sa.lpSecurityDescriptor = &sd;

			if ((namedPipe = CreateNamedPipe(pipeName, PIPE_ACCESS_DUPLEX | FILE_FLAG_OVERLAPPED, PIPE_WAIT, PIPE_UNLIMITED_INSTANCES, 0, 4096, NMPWAIT_USE_DEFAULT_WAIT, &sa)) == INVALID_HANDLE_VALUE)
			{
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateNamedPipe Failed");
				namedPipe = NULL;
			}
		}
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "SetSecurityDescriptionDacl Failed");
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "InitializeSecurityDescriptor Failed");

	free(methodDesc);

	return namedPipe;
}

BOOL AwaitMutex(char* methodDesc, void* se, Logger* logger, LoggerUser *logData, HANDLE mutex, DWORD timeout, char* name)
{
	DWORD result = WaitForSingleObject(mutex, timeout);

	if (result == WAIT_OBJECT_0)
		logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Entered serialisation-zone of mutex '%s'", name);
	else
	{
		if (result == WAIT_ABANDONED)
			logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed to get clean ownership of mutex '%s' - Previous owner abandoned it", name);
		else if (result == WAIT_TIMEOUT)
			logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed to get ownership of mutex '%s' - Timed-out after %lu ms", name, timeout);
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to get ownership of mutex '%s'", name);
	}

	return result == WAIT_OBJECT_0;
}

BOOL ReleaseMutex(char* methodDesc, void* se, Logger* logger, LoggerUser *logData, HANDLE mutex, char* name)
{
	BOOL released = ReleaseMutex(mutex);

	if (released)
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Exited serialisation-zone of mutex '%s'", name);
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to exit serialisation-zone of mutex '%s' - ReleaseMutex() failed!", name);

	return released;
}

/*
BOOL CreateLoginStormMutex_ORIGINAL(char* callingMethod, void* se, Logger* logger, LoggerUser *logData)
{
	SID_IDENTIFIER_AUTHORITY SIDAuthWorld = SECURITY_WORLD_SID_AUTHORITY;
	PSID pEveryoneSID = NULL;
	BOOL result = FALSE;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));

	sprintf(methodDesc, "%s::CreateLoginStormMutex\0", callingMethod);

	// Create a well-known SID for the Everyone group.
	if (AllocateAndInitializeSid(&SIDAuthWorld, 1, SECURITY_WORLD_RID, 0, 0, 0, 0, 0, 0, 0, &pEveryoneSID))
	{
		EXPLICIT_ACCESS ea[1];
		DWORD err;
		PACL pACL = NULL;

		// Initialize an EXPLICIT_ACCESS structure for an ACE.
		// The ACE will allow Everyone read access to the key.
		ZeroMemory(&ea, 1 * sizeof(EXPLICIT_ACCESS));
		ea[0].grfAccessPermissions = SYNCHRONIZE;
		ea[0].grfAccessMode = SET_ACCESS;
		ea[0].grfInheritance = NO_INHERITANCE;
		ea[0].Trustee.TrusteeForm = TRUSTEE_IS_SID;
		ea[0].Trustee.TrusteeType = TRUSTEE_IS_WELL_KNOWN_GROUP;
		ea[0].Trustee.ptstrName = (LPTSTR)pEveryoneSID;

		// Create a new ACL that contains the new ACEs.
		if ((err = SetEntriesInAcl(1, ea, NULL, &pACL)) == ERROR_SUCCESS)
		{
			PSECURITY_DESCRIPTOR pSD = NULL;

			if ((pSD = (PSECURITY_DESCRIPTOR)LocalAlloc(LPTR, SECURITY_DESCRIPTOR_MIN_LENGTH)) != NULL)
			{
				// Initialize a security descriptor.
				if (InitializeSecurityDescriptor(pSD, SECURITY_DESCRIPTOR_REVISION))
				{
					// Add a null DACL to the security descriptor (i.e. allow everyone access)
					if (SetSecurityDescriptorDacl(pSD, TRUE, pACL, FALSE))
					{
						SECURITY_ATTRIBUTES sa;

						// Initialize a security attributes structure.
						sa.nLength = sizeof(SECURITY_ATTRIBUTES);
						sa.lpSecurityDescriptor = pSD;
						sa.bInheritHandle = FALSE;

						if ((loginStormMutex = CreateMutexEx(&sa, LOGIN_STORM_MUTEX_NAME, 0, SYNCHRONIZE)))
							result = TRUE;
						else
							logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateMutexEx Failed");
					}
					else
						logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "SetSecurityDescriptionDacl Failed");
				}
				else
					logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "InitializeSecurityDescriptor Failed");

				LocalFree(pSD);
			}
			else
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "LocalAlloc Failed");

			LocalFree(pACL);
		}
		else
			logger->Log(se, LOG_ERROR, err, methodDesc, logData, "SetEntriesInAcl Failed");
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "AllocateAndInitializeSid Failed");

	free(methodDesc);

	return result;
}
*/

/*
	Append a new line of client details to the global clients file, within a global critical-section
*/
int RegisterGlobalClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int retval = FALSE;
	
	sprintf(methodDesc, "%s::RegisterGlobalClient\0", callingMethod);

	if (loginStormMutex || (loginStormMutex = CreateHostLevelMutex(methodDesc, se, logger, logData, LOGIN_STORM_MUTEX_NAME)))
	{
		if (AwaitMutex(methodDesc, se, logger, logData, loginStormMutex, LOGIN_STORM_TIMEOUT, LOGIN_STORM_MUTEX_NAME))
		{
			// We should now be in a host-level exclusion zone

			char* dirPath = NULL;

			FileUtil::replaceEnvironmentVars(GLOBAL_THINCLIENT_WORKAREA, &dirPath);

			if (FileUtil::checkFilePath(dirPath) == 0)
			{
				FILE* f;
				char* filePath = (char*)malloc(strlen(dirPath) + strlen(LOGIN_STORM_FILE_NAME) + 1);

				sprintf(filePath, "%s%s", dirPath, LOGIN_STORM_FILE_NAME);

				if ((f = fopen(filePath, "ab")))
				{
					fprintf(f, "%s>>%s>>%lu\n\0", shmem, pipeName, GetCurrentProcessId());
					fclose(f);

					retval = TRUE;

					if (logData->logLevel >= LOG_VERBOSE)
						logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Registered '%s>>%s>>%lu' in file '%s'", shmem, pipeName, GetCurrentProcessId(), filePath);
				}
				else
					logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to open or create file '%s'", filePath);

				free(filePath);
			}
			else
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to find or create directory '%s'", dirPath);

			ReleaseMutex(methodDesc, se, logger, logData, loginStormMutex, LOGIN_STORM_MUTEX_NAME);

			free(dirPath);
		}
	}
	else
		logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed to open or create mutex '%s'", LOGIN_STORM_MUTEX_NAME);

	free(methodDesc);

	return retval;
}

/*
	Fetch and remove the first line of client details from the global clients file, all within a global critical-section
*/
int GetNextGlobalClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[], char serverPID[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int retval = FALSE;
	char* firstLine = NULL;
	char* dirPath = NULL;
	char* filePath = NULL;
	
	sprintf(methodDesc, "%s::GetNextGlobalClient\0", callingMethod);

	FileUtil::replaceEnvironmentVars(GLOBAL_THINCLIENT_WORKAREA, &dirPath);
	filePath = (char*)malloc(strlen(dirPath) + strlen(LOGIN_STORM_FILE_NAME) + 1);
	sprintf(filePath, "%s%s", dirPath, LOGIN_STORM_FILE_NAME);

	if (loginStormMutex || (loginStormMutex = OpenMutex(SYNCHRONIZE, FALSE, LOGIN_STORM_MUTEX_NAME)))
	{
		if (AwaitMutex(methodDesc, se, logger, logData, loginStormMutex, LOGIN_STORM_TIMEOUT, LOGIN_STORM_MUTEX_NAME))
		{
			// We should now be in a host-level exclusion zone

			char* fileContents = NULL;

			if ((fileContents = ansiiFileContents(filePath)) != NULL)
			{
				char* newLine = strstr(fileContents, "\n");

				if (newLine)
				{
					FILE* f;
					long lineLen = newLine - fileContents;

					firstLine = (char*)malloc(lineLen + 1);

					memcpy(firstLine, fileContents, lineLen);
					memset(firstLine + lineLen, 0, 1);

					if ((f = fopen(filePath, "wb")) != NULL)
					{
						if (fileContents[lineLen + 1] != 0)
							fprintf(f, fileContents + lineLen + 1);

						fclose(f);

						logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Extracted '%s' from file '%s'.", firstLine, filePath);
					}
					else
						logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "Failed to open file for overwriting - '%s'.", filePath);
				}
				else
					logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "No newline found in file '%s'.", filePath);

				free(fileContents);
			}
			else
				logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "File not found - '%s'.", filePath);

			ReleaseMutex(methodDesc, se, logger, logData, loginStormMutex, LOGIN_STORM_MUTEX_NAME);
		}
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to find or open mutex '%s'", LOGIN_STORM_MUTEX_NAME);

	if (firstLine!= NULL && strcmp(firstLine, ""))
		retval = parseLine(methodDesc, se, logger, logData, firstLine, shmem, pipeName, serverPID);

	free(firstLine);
	free(filePath);
	free(dirPath);
	free(methodDesc);

	return retval;
}

/*
	Remove the specified line of client details from the global clients file, within a global critical-section
*/
int RemoveGlobalClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int retval = FALSE;
	char* dirPath = NULL;
	char* filePath = NULL;

	sprintf(methodDesc, "%s::RemoveGlobalClient\0", callingMethod);

	FileUtil::replaceEnvironmentVars(GLOBAL_THINCLIENT_WORKAREA, &dirPath);
	filePath = (char*)malloc(strlen(dirPath) + strlen(LOGIN_STORM_FILE_NAME) + 1);
	sprintf(filePath, "%s%s", dirPath, LOGIN_STORM_FILE_NAME);

	if (loginStormMutex || (loginStormMutex = OpenMutex(SYNCHRONIZE, FALSE, LOGIN_STORM_MUTEX_NAME)))
	{
		if (AwaitMutex(methodDesc, se, logger, logData, loginStormMutex, LOGIN_STORM_TIMEOUT, LOGIN_STORM_MUTEX_NAME))
		{
			// We should now be in a host-level exclusion zone

			char* fileContents = NULL;

			if ((fileContents = ansiiFileContents(filePath)) != NULL)
			{
				char data[PIPE_NAME_SIZE];
				char* entry = NULL;
				long lineLen = 0;

				sprintf(data, "%s>>%s>>%lu\n\0", shmem, pipeName, GetCurrentProcessId());

				if ((entry = strstr(fileContents, data)))
				{
					// We've found the matching line in the file-contents, so now we have to remove it...

					FILE* f;

					if ((f = fopen(filePath, "wb")) != NULL)	// Open the file ready to overwrite its contents
					{
						long prefixLen = entry - fileContents;
						long lineLen = strlen(data);

						// Write to file everything from before the matching line (if there is anything)
						for (int i = 0; i < prefixLen; i++)
							fputc(fileContents[i], f);

						// Write to file everything after the matching line (if there is anything)
						if (fileContents[prefixLen + lineLen] != 0)
							fprintf(f, fileContents + prefixLen + lineLen);

						fclose(f);

						if (logData->logLevel >= LOG_VERBOSE)
							logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Removed '%s>>%s>>%lu' from file '%s'.", shmem, pipeName, GetCurrentProcessId(), filePath);
					}
				}

				free(fileContents);
			}

			ReleaseMutex(methodDesc, se, logger, logData, loginStormMutex, LOGIN_STORM_MUTEX_NAME);
		}
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to find or open mutex '%s'", LOGIN_STORM_MUTEX_NAME);

	free(filePath);
	free(dirPath);
	free(methodDesc);

	return retval;
}

int SetScriptPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char pipeName[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int retval = FALSE;
	char* dirPath = NULL;

	sprintf(methodDesc, "%s::SetScriptPipeName\0", callingMethod);

	FileUtil::replaceEnvironmentVars(GLOBAL_THINCLIENT_WORKAREA, &dirPath);

	if (FileUtil::checkFilePath(dirPath) == 0)
	{
		FILE* f;
		char* filePath = (char*)malloc(strlen(dirPath) + strlen(SCRIPT_PIPE_FILE_NAME) + 1);
		
		sprintf(filePath, "%s%s", dirPath, SCRIPT_PIPE_FILE_NAME);

		if ((f = fopen(filePath, "wb")))
		{
			fprintf(f, "%s\0", pipeName);
			fclose(f);

			retval = TRUE;

			logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Set Script pipe-name '%s' in file '%s'", pipeName, filePath);
		}
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to open or create file '%s'", filePath);

		free(filePath);
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to find or create directory '%s'", dirPath);

	free(dirPath);
	free(methodDesc);

	return retval;
}

int GetScriptPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char pipeName[])
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	char* dirPath = NULL;
	char* filePath = NULL;
	char* fileContents = NULL;
	int retval = FALSE;

	sprintf(methodDesc, "%s::GetScriptPipeName\0", callingMethod);

	FileUtil::replaceEnvironmentVars(GLOBAL_THINCLIENT_WORKAREA, &dirPath);
	filePath = (char*)malloc(strlen(dirPath) + strlen(SCRIPT_PIPE_FILE_NAME) + 1);
	sprintf(filePath, "%s%s", dirPath, SCRIPT_PIPE_FILE_NAME);

	if ((fileContents = ansiiFileContents(filePath)) != NULL)
	{
		size_t len = strlen(fileContents);

		if (len == 0)
			logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "File '%s' is empty.", filePath);
		else if (len >= PIPE_NAME_SIZE)
			logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Contents of file '%s' is > %d characters, so not a valid pipe name.", filePath, PIPE_NAME_SIZE);
		else
		{
			memcpy(pipeName, fileContents, len);
			memset(pipeName + len, 0, 1);

			retval = TRUE;

			logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Got Script pipe-name '%s' from file '%s'", pipeName, filePath);
		}
	}
	else
		logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "File '%s' not found.", filePath);

	free(fileContents);
	free(filePath);
	free(dirPath);
	free(methodDesc);

	return retval;
}

int* MapSharedMemory(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* shmemName)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int* shmem = NULL;
	HANDLE shmemHandle;

	sprintf(methodDesc, "%s::MapSharedMemory\0", callingMethod);

	if((shmemHandle = OpenFileMapping(FILE_MAP_READ, FALSE, shmemName)))
	{
		if (!(shmem = (int*)MapViewOfFile(shmemHandle, FILE_MAP_READ, 0, 0, sizeof(int))))
			logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to read shared memory - System.MapViewOfFile(FILE_MAP_READ, '%s') failed.", shmemName);
	}
	else
		logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to read shared memory - System.OpenFileMapping(FILE_MAP_READ, '%s') failed.", shmemName);

	CloseHandle(shmemHandle);

	free(methodDesc);

	return shmem;
}

int TryPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* pipeName, int serverPID, HANDLE *pipe)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(pipeName) + 24));
	int retval = FALSE;

	sprintf(methodDesc, "%s::TryPipeName(%s)\0", callingMethod, pipeName);

	if (serverPID)
	{
		if (WaitNamedPipe(pipeName, 0))
		{
			if((*pipe = CreateFile(pipeName, GENERIC_READ | GENERIC_WRITE, 0, NULL, CREATE_ALWAYS, FILE_FLAG_OVERLAPPED, NULL)))
			{	
				if ((retval = SendInt(methodDesc, NULL, logger, logData, *pipe, "client", GetCurrentProcessId(), "PID")))
				{
					int pid = 0;

					if ((retval = RecvInt(methodDesc, NULL, logger, logData, *pipe, "client", &pid, "ClientPID")))
					{	//
						// For now, we don't validate or check the received named-pipe server pid
						// The new handshake is not quite fully working yet or even really finished
						// Currently, in particuar, use of Launcher messes it up
						//
						logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Success - Connected to client");

						if (pid != serverPID)
							logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Received engine PID:[%d] does not match named-pipe server PID:[%d] retrieved from environment - Not (yet) critical", pid, serverPID);
					}
				}

				if (!retval && *pipe)
				{
					CloseHandle(*pipe);
					*pipe = NULL;
				}
			}
			else
				logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to connect named-pipe - System.CreateFile(%s) failed", pipeName);
		}
		else
			logger->Log(se, LOG_VERBOSE, GetLastError(), methodDesc, logData, "Failed to connect named-pipe - System.WaitNamedPipe(%s) returned FALSE - Named pipe invalid or doesn't exist", pipeName);
	}
	else
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Failed to connect named-pipe - Invalid named-pipe server PID:[%d]", serverPID);

	free(methodDesc);

	return retval;
}

int ConnectClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE *pipe, int** shmem, int protocol)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	int retval = FALSE;
	char pipeName[PIPE_NAME_SIZE];
	char shmemName[PIPE_NAME_SIZE];
	char pipeServerPID[PIPE_NAME_SIZE];

	sprintf(methodDesc, "%s::ConnectClient\0", callingMethod);

	memset(pipeName, 0, PIPE_NAME_SIZE);
	memset(shmemName, 0, PIPE_NAME_SIZE);
	memset(pipeServerPID, 0, PIPE_NAME_SIZE);

	if (!retval && (retval = GetEnvarSharedValue(methodDesc, se, logger, logData, PIPENAME_REGKEY, pipeName)))
		if ((retval = GetEnvarSharedValue(methodDesc, se, logger, logData, SHMEM_REGKEY, shmemName)))
			if ((retval = GetEnvarSharedValue(methodDesc, se, logger, logData, SRVPID_REGKEY, pipeServerPID)))
				retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (!retval && (retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, PIPENAME_REGKEY, pipeName)))
		if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, SHMEM_REGKEY, shmemName)))
			if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_CURRENT_USER, "HKCU", SCAPA_REGKEY, SRVPID_REGKEY, pipeServerPID)))
				retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (!retval && (retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, PIPENAME_REGKEY, pipeName)))
		if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, SHMEM_REGKEY, shmemName)))
			if ((retval = GetRegistryValue(methodDesc, se, logger, logData, HKEY_LOCAL_MACHINE, "HKLM", SCAPA_REGKEY, SRVPID_REGKEY, pipeServerPID)))
				retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (!retval && (retval = GetNextGlobalClient(methodDesc, se, logger, logData, shmemName, pipeName, pipeServerPID)))
		retval = TryPipeName(methodDesc, se, logger, logData, pipeName, atoi(pipeServerPID), pipe);

	if (retval && (retval = SendInt(methodDesc, NULL, logger, logData, *pipe, "client", protocol, "Protocol")))
		retval = (*shmem = MapSharedMemory(methodDesc, NULL, logger, logData, shmemName)) != NULL;

	free(methodDesc);

	return retval;
}

void UnmapSharedMemory(int *shmem)
{
	if (shmem)
		UnmapViewOfFile(shmem);
}

void CheckThrottle(DWORD size, BYTE *data, BOOL *throttle, int *sleepTime)
{
	if (*throttle)
	{
		int i = 0;

		memcpy(&i, data, sizeof(i));

		*sleepTime = i;

		*throttle = FALSE;
	}
	else 
	{
		if (size >= sizeof(SZMsgInfo))
		{
			SZMsgInfo szMsgInfo;

			szMsgInfo.type = 0;
			szMsgInfo.length = 0;
			szMsgInfo.available = 0;

			memcpy(&szMsgInfo, data, sizeof(SZMsgInfo));

			if (szMsgInfo.type == METAFRAME_CLIENT_RQ_SET_THROTTLE)
				*throttle = TRUE;
		}
	}
}

int RunCommand(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *cmd, char **out)
{
	int success = FALSE;
	char *methodDesc = NULL;
	SECURITY_ATTRIBUTES saAttr;
	HANDLE g_hChildStd_OUT_Rd = NULL;
	HANDLE g_hChildStd_OUT_Wr = NULL;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(cmd) + 16));
	sprintf(methodDesc, "%s::RunCommand(%s)\0", callingMethod, cmd);

	SetLastError(0);

	// Set the bInheritHandle flag so pipe handles are inherited. 
	saAttr.nLength = sizeof(SECURITY_ATTRIBUTES); 
	saAttr.bInheritHandle = TRUE; 
	saAttr.lpSecurityDescriptor = NULL;

	*out = (char*)realloc(*out, sizeof(char));
	sprintf(*out, "\0");

	if (CreatePipe(&g_hChildStd_OUT_Rd, &g_hChildStd_OUT_Wr, &saAttr, 0))
	{
		if (SetHandleInformation(g_hChildStd_OUT_Rd, HANDLE_FLAG_INHERIT, 0))
		{
			STARTUPINFO siStartInfo;
			PROCESS_INFORMATION piProcInfo;

			ZeroMemory(&piProcInfo, sizeof(PROCESS_INFORMATION));
			ZeroMemory(&siStartInfo, sizeof(STARTUPINFO));
			siStartInfo.cb = sizeof(STARTUPINFO); 
			siStartInfo.hStdOutput = g_hChildStd_OUT_Wr;
			siStartInfo.dwFlags |= STARTF_USESTDHANDLES;

			if (CreateProcess(NULL, cmd, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE | CREATE_NO_WINDOW, NULL, NULL, &siStartInfo, &piProcInfo))
			{
				const int BUFSIZE = 4096;
				DWORD dwRead; 
				CHAR chBuf[BUFSIZE]; 
				BOOL bReading = TRUE;
				int len = 0;

				CloseHandle(g_hChildStd_OUT_Wr);

				while (bReading) 
				{ 
					bReading = ReadFile(g_hChildStd_OUT_Rd, chBuf, BUFSIZE, &dwRead, NULL);

					if (bReading)
					{
						//logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "ReadFile() read %d characters", dwRead);

						if (dwRead)
						{
							int i = 0;

							*out = (char*)realloc(*out, sizeof(char) * (len + (int)dwRead + 1));

							for (i=0; i<(int)dwRead; i++)
								sprintf(*out + (sizeof(char) * len++), "%c\0", chBuf[i]);
						}
						else
							logger->Log(se, LOG_WARNING, GetLastError(), methodDesc, logData, "ReadFile() succeeded but read 0 chars!");

						success = TRUE;

					}
					else if (strlen(*out) == 0)
						logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "ReadFile() failed!");
				}

				CloseHandle(g_hChildStd_OUT_Rd);

				CloseHandle(piProcInfo.hProcess);
				CloseHandle(piProcInfo.hThread);

				logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Process:[%s] stdout capture complete!", cmd);
			}
			else
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreateProcess(\"%s\") failed.", cmd);
		}
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "SetHandleInformation() failed.");
	}
	else
		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "CreatePipe() failed.");

	free(methodDesc);

	return success;
}

BOOL AwaitPipeClientConnection(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* clientDesc, int* timeout, char* timeoutDesc, HANDLE interruptEvent, int onFail)
{
	BOOL connected = FALSE;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	OVERLAPPED ol = {0,0,0,0,NULL};
	DWORD startTime = 0;
	int elapsedTime = 0;
	char* myTimeoutDesc = NULL;
	char* myDesc = (char*)malloc(sizeof(char) * (strlen(clientDesc) + 48));

	sprintf(methodDesc, "%s::AwaitPipeClientConnection\0", callingMethod);
	Logger::logTimeout(*timeout, timeoutDesc, &myTimeoutDesc);

	sprintf(myDesc, "Await named-pipe connection request from %s\0", clientDesc);

	logger->Log(se, LOG_INFO, 0, methodDesc, logData, "%s - %s", clientDesc, myTimeoutDesc);

	ol.hEvent = CreateEvent(NULL, TRUE, FALSE, "Local\\ConnectNamedPipe_OverlappedIoEvent");

	startTime = GetTickCount();

	if (!(connected = ConnectNamedPipe(pipe, &ol)))
	{
		DWORD lastError = GetLastError();

		elapsedTime = (int)(GetTickCount() - startTime);

		switch (lastError)
		{
			case ERROR_IO_PENDING:
			{
				int loopCount = 0;
				int sleep = 0;
				int timeoutRemains = *timeout;
				BOOL timedOut = FALSE;
				BOOL interrupted = FALSE;

				while (!connected && !timedOut && !interrupted)
				{
					if ((connected = HasOverlappedIoCompleted(&ol)))
					{
						// SUCCESS
						logger->Log(se, LOG_INFO, 0, methodDesc, logData, "Received named-pipe connection request from %s after %d ms - Connection established!", clientDesc, elapsedTime);
						*timeout = timeoutRemains;	// We inform the calling function how much of the supplied timeout remains.
					}
					else
					{
						if (loopCount > 50)
							sleep = 1000;
						else if (loopCount > 20)
							sleep = 750;
						else if (loopCount > 10)
							sleep = 500;
						else if (loopCount > 5)
							sleep = 250;
						else if (loopCount > 3)
							sleep = 100;
						else if (loopCount > 2)
							sleep = 50;
						else if (loopCount > 1)
							sleep = 30;
						else if (loopCount > 0)
							sleep = 20;
						else 
							sleep = 10;

						loopCount++;
						
						if (*timeout > 0)
						{
							if (elapsedTime >= *timeout)
							{
								logger->Log(se, onFail, 0, methodDesc, logData, "%s timed-out after %d ms - %s", myDesc, elapsedTime, myTimeoutDesc);
								
								timedOut = TRUE;

								*timeout = 0;	// By setting the timeout remains to zero (and 'returning' it in the timeout pointer arg) we effectively inform the calling function that this function timed-out, as opposed to some other type of failure
							}
							else
							{
								timeoutRemains = *timeout - elapsedTime;

								if (timeoutRemains > 0 && sleep > timeoutRemains)
									sleep = timeoutRemains;
							}
						}

						if (!timedOut)
						{
							// We used to just do a wee sleep here, but now we check if the supplied interrupt event has been set, which allows us to abandon this function cleanly from another thread

							logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "%s - No connection request received after %d ms - Checking again in %d ms...", myDesc, elapsedTime, sleep);

							if (interruptEvent)
								interrupted = WaitForSingleObject(interruptEvent, sleep) != WAIT_TIMEOUT;
							else
								Sleep(sleep);

							elapsedTime = (int)(GetTickCount() - startTime);

							if (interrupted)
								logger->Log(se, LOG_INFO, 0, methodDesc, logData, "%s - Interrupted after %d ms", myDesc, elapsedTime);
						}
					}
				}
			}
			break;

			case ERROR_PIPE_CONNECTED:
				logger->Log(se, LOG_INFO, 0, methodDesc, logData, "Received named-pipe connection request from %s after %d ms (already connected) - Connection established!", clientDesc, elapsedTime);
				connected = TRUE;
				break;

			default:
				logger->Log(se, LOG_ERROR, lastError, methodDesc, logData, "%s failed after %d ms - System.ConnectNamedPipe() failed!", myDesc, elapsedTime);
				break;
		}

		if (!connected)
			DisconnectNamedPipe(pipe);	// We may not have successfully connected, but we did call ConnectNamedPipe, so we'd better call DisconnectNamedPipe
	}

	CloseHandle(ol.hEvent);

	free(myTimeoutDesc);
	free(myDesc);
	free(methodDesc);

	//if (connected)
	//	ImpersonateNamedPipeClient(pipe);

	return connected;
}

LONGLONG Now()
{
	LONGLONG d = 0;

	GetSystemTimeAsFileTime((LPFILETIME)&d);
	d = ((d + 5000)/10000);

	return d;
}


