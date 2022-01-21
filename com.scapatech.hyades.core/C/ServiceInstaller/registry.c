#pragma once

#include <windows.h>
#include <stdio.h>
#include "logging.h"
#include "servicefile.h"

#define SERVICES "SYSTEM\\CurrentControlSet\\Services"
#define PARAMETERS "Parameters"

BOOL getRegValue(char* callingMethod, HKEY key, char* name, char** value, int onNotFound)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(name) + 24);
	BOOL result = FALSE;
	DWORD sz = 0;
	LSTATUS sts;

	sprintf(methodDesc, "%s.getRegValue('%s')", callingMethod, name);

	if ((sts = RegQueryValueEx(key, name, NULL, NULL, NULL, &sz)) == ERROR_SUCCESS)
		if ((sts = RegQueryValueEx(key, name, NULL, NULL, *value = (char*)realloc(*value, sz), &sz)) == ERROR_SUCCESS)
			result = TRUE;

	if (result)
		Log(LOG_VERBOSE, 0, methodDesc, "Value:[%s]", *value);
	else if (sts == ERROR_FILE_NOT_FOUND)
		Log(onNotFound, 0, methodDesc, "No value found");
	else
		Log(LOG_ERROR, sts, methodDesc, "winreg.RegQueryValueEx() failed.");

	free(methodDesc);

	return result;
}

BOOL setRegValue(char* callingMethod, HKEY key, char* name, char* value)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(name) + 24);
	BOOL result = FALSE;
	DWORD sz = 0;
	LSTATUS sts;

	sprintf(methodDesc, "%s.setRegValue('%s')", callingMethod, name);

	if ((sts = RegSetValueEx(key, name, 0, REG_EXPAND_SZ, value, strlen(value) + 1)) == ERROR_SUCCESS)
	{
		result = TRUE;
		Log(LOG_VERBOSE, 0, methodDesc, "Value:[%s]", value);
	}
	else
		Log(LOG_ERROR, sts, methodDesc, "winreg.RegSetValueEx() failed.");

	free(methodDesc);

	return result;
}

BOOL storeServiceConfigInRegistry(char* callingMethod)
{
	BOOL result = FALSE;
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceName) + 36);
	char* keyPath = (char*)malloc(strlen(SERVICES) + strlen(serviceName) + 2);
	HKEY serviceKey;
	LSTATUS sts;

	sprintf(methodDesc, "%s.storeServiceConfigInRegistry(%s)", callingMethod, serviceName);

	sprintf(keyPath, "%s\\%s", SERVICES, serviceName);

	if ((sts = RegOpenKeyEx(HKEY_LOCAL_MACHINE, keyPath, 0, KEY_ALL_ACCESS, &serviceKey)) == ERROR_SUCCESS)
	{
		DWORD disposition;
		HKEY paramsKey;

		if ((sts = RegCreateKeyEx(serviceKey, PARAMETERS, 0, NULL, REG_OPTION_NON_VOLATILE, KEY_ALL_ACCESS, NULL, &paramsKey, &disposition)) == ERROR_SUCCESS)
		{
			if (result = setRegValue(methodDesc, paramsKey, "cmdline", serviceCmd))
				if (result = setRegValue(methodDesc, paramsKey, "auto_restart", serviceAutoRestart ? "yes" : "no"))
					result = serviceWrkDir == NULL || setRegValue(methodDesc, paramsKey, "workingdir", serviceWrkDir);

			RegCloseKey(paramsKey);
		}
		else
			Log(LOG_ERROR, sts, methodDesc, "winreg.RegCreateKeyEx(HKLM\\%s\\%s) failed", keyPath, PARAMETERS);

		RegCloseKey(serviceKey);
	}
	else
		Log(LOG_ERROR, sts, methodDesc, "winreg.RegOpenKeyEx(HKLM\\%s) failed", keyPath);

	return result;
}

BOOL getServiceConfigFromRegistry(char* callingMethod)
{
	BOOL result = FALSE;
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceName) + 36);
	char* keyPath = (char*)malloc(strlen(SERVICES) + strlen(serviceName) + 16);
	HKEY paramsKey;
	LSTATUS sts;

	sprintf(methodDesc, "%s.getServiceConfigFromRegistry(%s)", callingMethod, serviceName);

	sprintf(keyPath, "%s\\%s\\%s", SERVICES, serviceName, PARAMETERS);

	if ((sts = RegOpenKeyEx(HKEY_LOCAL_MACHINE, keyPath, 0, KEY_ALL_ACCESS, &paramsKey)) == ERROR_SUCCESS)
	{
		if (result = getRegValue(methodDesc, paramsKey, "cmdline", &serviceCmd, LOG_ERROR))
		{
			char* autoRestart = NULL;
			if (getRegValue(methodDesc, paramsKey, "auto_restart", &autoRestart, LOG_VERBOSE))
			{
				serviceAutoRestart = _stricmp(autoRestart, "yes") == 0 || _stricmp(autoRestart, "on") == 0 || _stricmp(autoRestart, "true") == 0;
				free(autoRestart);
			}
			else
				serviceAutoRestart = FALSE;

			if (!getRegValue(methodDesc, paramsKey, "workingdir", &serviceWrkDir, LOG_VERBOSE))
			{
				DWORD sz = 0;
				if ((sz = GetCurrentDirectory(0, NULL)) > 0)
				{
					serviceWrkDir = (char*)realloc(serviceWrkDir, sz);
					GetCurrentDirectory(sz, serviceWrkDir);
				}
			}
		}

		RegCloseKey(paramsKey);
	}
	else
		Log(LOG_ERROR, sts, methodDesc, "winreg.RegOpenKeyEx(HKLM\\%s) failed", keyPath);

	free(keyPath);
	free(methodDesc);

	return result;
}

BOOL removeServiceConfigFromRegistry(char* callingMethod)
{
	BOOL result = FALSE;
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceName) + 48);
	char* keyPath = (char*)malloc(strlen(SERVICES) + strlen(serviceName) + 2);
	HKEY serviceKey;
	LSTATUS sts;

	sprintf(methodDesc, "%s.removeServiceConfigFromRegistry(%s)", callingMethod, serviceName);

	sprintf(keyPath, "%s\\%s", SERVICES, serviceName);

	if ((sts = RegOpenKeyEx(HKEY_LOCAL_MACHINE, keyPath, 0, KEY_ALL_ACCESS, &serviceKey)) == ERROR_SUCCESS)
	{
		if (!((sts = RegDeleteKey(serviceKey, "Parameters")) == ERROR_SUCCESS))
			Log(LOG_ERROR, sts, methodDesc, "winreg.RegDeleteKey(HKLM\\%s\\Parameters) failed", keyPath);

		RegCloseKey(serviceKey);
	}
	else
		Log(LOG_ERROR, sts, methodDesc, "winreg.RegOpenKeyEx(HKLM\\%s) failed", keyPath);

	free(keyPath);
	free(methodDesc);

	return result;
}
