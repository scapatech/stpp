#include "scapaapi.hpp"

int checkFilePath(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char *filepath)
{
	// Here we create any intermediate folder structure in the specified filepath

	// Since _mkdir does not create intermediate directories recursively (only the last directory on its specified path), we have to call _mkdir on each directory in turn.
	// We do this by progressively copying our filepath into a temporary buffer (tmp) and calling _mkdir on our buffer just before we copy the next separator character ('/' or '\').

	int rtn = SUCCESS;

	int len = strlen(filepath);

	if (len > 0)
	{
		if (_access(filepath, 0) != 0)
		{
			char* tmp = (char*)malloc(len + 1);
			BOOL tmpStarted = FALSE;
			int i = 0;

			memset(tmp, 0, len + 1);

			if (len > 1 && filepath[0] == '\\' && filepath[1] == '\\')
			{
				// Special case of leading double backslash, meaning a mapped network drive, e.g. '\\host-name\share-name\folder1\file.txt'.
				// We basically have to copy everything up to (and including) the slash character between the host-name and share-name before we can rely on the _access and _mkdir functions wrt the rest of the path

				tmp[i++] = '\\';
				tmp[i++] = '\\';

				while (i < len && filepath[i] != '\\' && filepath[i] != '/')
				{
					tmp[i] = filepath[i];
					i++;
				}

				if (i < len)
				{
					tmp[i] = filepath[i];
					i++;
				}
			}

			for (; i < len && rtn == SUCCESS; i++)
			{
				if ((filepath[i] == '\\' || filepath[i] == '/') && tmpStarted)
				{
					//logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Access:[%s]", tmp);

					if (_access(tmp, 0) != 0)
						if (_mkdir(tmp) != 0 && errno != EEXIST)
							rtn = logger->Log(client, LOG_ERROR, errno, ERRTYPE_ENVIRONMENT, errId, errMsgLen, methodDesc, "Unable to create directory '%s'", tmp);
				}

				if (rtn == SUCCESS)
				{
					tmp[i] = filepath[i];
					tmpStarted = TRUE;
				}
			}
		}
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Supplied file-path is empty");

	return rtn;
}

void replaceEnvironmentVars(const char *src, char **res)
{
	int srcIndex = 0;
	int resIndex = 0;
	int srcLen = strlen(src);
	int resLen = srcLen + 1;

	*res = (char*)realloc(*res, sizeof(char) * (resLen));
	memset(*res, 0, resLen);

	//printf("Source:\"%s\"\n", src);

	for (srcIndex = 0; srcIndex < srcLen; srcIndex++)
	{
		BOOL handled = FALSE;

		if (src[srcIndex] == '%')
		{
			//char *closePercent = NULL;
			int tmpIndex = srcIndex + 1;
			const char* closePercent = strstr(src + (sizeof(char) * tmpIndex), "%");

			if (closePercent)
			{
				int envarSize = closePercent - (src + (sizeof(char) * tmpIndex));

				//printf("Envar Size:%d\n", envarSize);

				if (envarSize)
				{
					int lendiff;
					char *envar = (char*)malloc(sizeof(char) * (envarSize + 1));
					char *enval = NULL;

					memcpy(envar, src + (sizeof(char) * tmpIndex), envarSize);

					envar[envarSize] = 0;

					//printf("Envar:\"%s\"\n", envar);

					if (getEnvironmentVariable(envar, &enval) > 0)
					{
						// Environment variable found
						//printf("Replacement:\"%s\"\n", enval);

						lendiff = strlen(enval) - (strlen(envar) + 2);

						//printf("LenDiff:%d\n", lendiff);

						if (lendiff > 0)
						{
							resLen += lendiff;

							*res = (char*)realloc(*res, sizeof(char) * (resLen));
						}

						//printf("NewResLen:%d\n", resLen);

						sprintf(*res + (sizeof(char) * resIndex), "%s\0", enval);

						resIndex += strlen(enval);
						srcIndex += strlen(envar) + 1;
					}
					else
					{
						// Environment variable not found
						sprintf(*res + (sizeof(char) * resIndex), "%%%s%%\0", envar);

						resIndex += strlen(envar) + 2;
						srcIndex += strlen(envar) + 1;
					}

					free(enval);
					free(envar);
				}
				else
				{
					// Empty pair of percent chars ("%%")
					sprintf(*res + (sizeof(char) * resIndex), "%%%%\0");

					resIndex += 2;
					srcIndex += 1;
				}

				handled = TRUE;
			}
		}

		if (!handled)
			(*res)[resIndex++] = src[srcIndex];
	}

	(*res)[resIndex] = 0;

	//printf("Result:\"%s\"\n", *res);
}

int getEnvironmentVariable(const char *varName, char **value)
{
	DWORD size = MAX_PATH;

	*value = (char*)realloc(*value, sizeof(char) * (MAX_PATH));

	size = GetEnvironmentVariable(varName, *value, size);

	if (size > MAX_PATH)
	{
		*value = (char*)realloc(*value, sizeof(char) * (size));

		size = GetEnvironmentVariable(varName, *value, size);
	}

	return size;
}


int dumpToFile(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* path, char* content, BOOL overwrite)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, NULL, NULL, SCAPAAPI__FILE_DUMP, "");

	char* resolvedPath = NULL;
	
	replaceEnvironmentVars((const char*)path, &resolvedPath);

	if ((rtn = checkFilePath(client, errId, errMsgLen, myMethodDesc, resolvedPath)) == SUCCESS)
	{
		FILE* logStream = fopen(resolvedPath, overwrite ? "wb" : "ab");

		if (logStream != NULL)
		{
			fputs(content, logStream);
			fclose(logStream);

			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "Successfully %s specified text to file '%s'", overwrite?"wrote":"appended", resolvedPath);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_USEAGE, errId, errMsgLen, myMethodDesc, "Could not open File:[%s]", resolvedPath);
	}

	free(resolvedPath);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}
