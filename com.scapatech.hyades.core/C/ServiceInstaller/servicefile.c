#pragma once

#include <windows.h>
#include <stdio.h>
#include "logging.h"

char* serviceFile = NULL;
char* serviceName = NULL;
char* serviceTitle = NULL;
char* serviceDesc = NULL;
char* serviceCmd = NULL;
char* serviceWrkDir = NULL;
BOOL serviceInteractive = FALSE;
BOOL serviceAutoRestart = FALSE;

BOOL getServiceConfigFromFile(char* callingMethod)
{
	char* methodDesc = (char*)malloc(strlen(callingMethod) + strlen(serviceFile) + 32);
	BOOL result = FALSE;
	FILE* f = NULL;

	sprintf(methodDesc, "%s.getServiceConfigFromFile(%s)", callingMethod, serviceFile);

	if (serviceFile != NULL && (f = fopen(serviceFile, "rb")) != NULL)
	{
		while (!feof(f))
		{
			long index = 0;
			char ch = 0;
			char line[10000];
			long len = 0;
			char* key = NULL;
			char* value = NULL;

			memset(line, '\0', 10000);

			while (!feof(f) && ch != '\n')
			{
				ch = fgetc(f);

				if (ch != EOF && ch != '\r' && ch != '\n' && index != 9999)
					line[index++] = ch;	//not part of a new line indicator so add to line string

				if (ch == ':' && key == NULL)
				{
					//split it into two strings
					line[index - 1] = '\0';

					key = line;				//string one (key)
					value = &line[index];	//string two (value)
				}
			}

			if (index != 0 && key != NULL)
			{
				char** prop = NULL;
				BOOL valid = TRUE;

				if (_stricmp(key, "NAME") == 0)
					prop = &serviceName;
				else if (_stricmp(key, "DISPLAYNAME") == 0)
					prop = &serviceTitle;
				else if (_stricmp(key, "DESCRIPTION") == 0)
					prop = &serviceDesc;
				else if (_stricmp(key, "CMDLINE") == 0)
					prop = &serviceCmd;
				else if (_stricmp(key, "WORKINGDIR") == 0)
					prop = &serviceWrkDir;
				else if (_stricmp(key, "AUTORESTART") == 0)
					serviceAutoRestart = value != NULL && (_stricmp(value, "yes") == 0 || _stricmp(value, "on") == 0 || _stricmp(value, "true") == 0);
				else if (_stricmp(key, "INTERACTIVE") == 0)
					serviceInteractive = value != NULL && (_stricmp(value, "yes") == 0 || _stricmp(value, "on") == 0 || _stricmp(value, "true") == 0);
				else
					valid = FALSE;

				if (valid)
				{
					if (prop != NULL)
					{
						int len = strlen(value);
						*prop = (char*)realloc(*prop, len + 1);
						memcpy(*prop, value, len);
						memset(*prop + len, 0, 1);
					}

					Log(LOG_VERBOSE, 0, methodDesc, "Property - Name:[%s] - Value:[%s]", key, value);
				}
				else
					Log(LOG_WARNING, 0, methodDesc, "Unrecognised property - Name:[%s] - Value:[%s]", key, value);
			}
		}

		if (serviceName == NULL)
			Log(LOG_ERROR, 0, methodDesc, "Required 'NAME' property not found in service-file '%s'", serviceFile);
		else if (serviceCmd == NULL)
			Log(LOG_ERROR, 0, methodDesc, "Required 'CMDLINE' property not found in service-file '%s'", serviceFile);
		else
			result = TRUE;

		fclose(f);
	}
	else if (serviceFile != NULL)
		Log(LOG_ERROR, GetLastError(), methodDesc, "Failed to open service-file '%s'", serviceFile);
	else
		Log(LOG_ERROR, GetLastError(), methodDesc, "No service-file specified");

	free(methodDesc);

	return result;
}

