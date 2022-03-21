#include "replayer.hpp"

char* lineEnd(const char *str);

int Replayer::ThinClientSetRecoveryConfig(char *methodDesc, SE_HANDLE *handle, char *configFile)
{
	int sts = REPLAYER_SUCCESS;
	
	if (isValid(configFile))
	{
		char* content = NULL;
		BOOL valid = TRUE;

		if (isFileReference(methodDesc, handle, configFile) && _access(configFile, 0) != -1) // Check file exists
		{
			int len = 0;
			valid = FALSE;

			if ((content = FileUtil::readFile(configFile, &len)) != NULL)
			{
				if (len > 0)
					valid = TRUE;
				else
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Recovery Configuration File:[%s] is empty file. All recovery config settings will take default values.", present(configFile));
			}
			else
			{
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Unexpected problem reading Recovery Configuration File:[%s]", present(configFile));
				sts = REPLAYER_ERROR;
			}
		}
		else
		{
			content = (char*)malloc(sizeof(char) * (strlen(configFile) + 1));
			sprintf(content, "%s\0", configFile);
		}

		if (valid && content)
		{
			char *c = content;
			char *line = NULL;
			char *eol = NULL;
			int len = 0;
			int maxLen = 0;

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Reading properties from Recovery Configuration File...");

			while (*c != '\0')
			{
				while (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' ')	// Skip past any whitespace
					c += sizeof(char);

				eol = lineEnd((const char*)c);	// Get pointer to next line break (or NULL if there is none)

				if ((len = eol ? eol - c : strlen(c)))	// Set the line length, and, if not 0, process line
				{
					if (len > maxLen)
					{
						maxLen = len;
						line = (char*)realloc(line, maxLen + 1);	// Expand memory for line if necessary
					}

					memcpy(line, c, len);			// Copy the line into buffer
					memset(line + len, '\0', 1);	// Null-terminate the buffer

					ReadConfigLine(methodDesc, handle, line);	// Process line

					c += len;
				}
				else
					c += sizeof(char);
			}

			free(line);

			if (autoQuoteRecoveryCmd)
			{
				char* tmp = NULL;

				sts = REPLAYER_ERROR;
				
				if (QuoteStoreValue(methodDesc, handle, scriptCleanupCommand, TRUE, &tmp))
					if (QuoteStoreValue(methodDesc, handle, tmp, FALSE, &scriptCleanupCommand))
						sts = REPLAYER_SUCCESS;
				
				free(tmp);
			}
		}

		free(content);
	}

	return LogStatus(methodDesc, handle, sts, isValid(configFile)?NULL:"Recovery Configuration File is empty - All settings will take default values");
}

char* lineEnd(const char *str)
{
	const char *nextNewline = strstr(str, "\n");
	const char *nextReturn = strstr(str, "\r");

	if (!nextNewline && !nextReturn)
		return NULL;
	else if (nextNewline && nextReturn)
		return (char*)(nextNewline > nextReturn ? nextReturn : nextNewline);
	else
		return (char*)(nextNewline ? nextNewline : nextReturn);
}

void Replayer::ReadConfigLine(char *methodDesc, SE_HANDLE *handle, char *line)
{
	if (line[0] == '\'')
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Processing Recovery Configuration Line - Comment:[%s]", line);
	}
	else
	{
		char token[128];

		if (sscanf(line, "%s", token))
		{
			char *value = NULL;

			char *start = line + (sizeof(char) * strlen(token));

			char *end = strstr(start, "\'");

			if (end == NULL)
				end = line + (sizeof(char) * strlen(line) - 1);
			else
				end -= sizeof(char);

			if (start <= end)
			{
				while (*start == '\t' || *start == '\v' || *start == ' ')
					start += sizeof(char);

				while (end > line && (*end == '\t' || *end == '\v' || *end == ' '))
					end -= sizeof(char);

				if (start <= end)
				{
					if (start[0] == '\"' && end[0] == '\"')
					{
						start += sizeof(char);
						end -= sizeof(char);
					}

					end += sizeof(char);

					if (start < end)
					{
						int len = end - start;

						value = (char*)malloc(len + 1);

						memcpy(value, start, len);
						memset(value + len, '\0', 1);
					}
				}
			}

			ReadConfigProperty(methodDesc, handle, token, value);

			free(value);
		}
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Processing Recovery Configuration Line - Invalid line:[%s]", line);
	}
}

void Replayer::ReadConfigProperty(char *methodDesc, SE_HANDLE *handle, char *name, char *value)
{
	if (_stricmp(name, "sessiontimeout") == 0)	// sessionTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionIdleTimeout);
	}
	else if (_stricmp(name, "maxReconnect") == 0) // maxReconnect
	{
		ReadConfigPropertyRetries(methodDesc, handle, name, value, &maxSessionRecoveries);
	}
	else if (_stricmp(name, "sessionReconnectable") == 0) // sessionReconnectable
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &sessionReconnectable);
	}
	else if (_stricmp(name, "scriptTimeout") == 0) // scriptTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptIdleTimeout);
	}
	else if (_stricmp(name, "scriptScapaStartTimeout") == 0) // scriptScapaStartTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptStartupTimeout);
	}
	else if (_stricmp(name, "scriptScapaAutoBeginLoopTimeout") == 0) // scriptScapaAutoBeginLoopTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptInitialisationTimeout);
	}
	else if (_stricmp(name, "scriptScapaFinishTimeout") == 0) // scriptScapaFinishTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptFinalisationTimeout);
	}
	else if (_stricmp(name, "scriptScapaMainLoopTimeout") == 0) // scriptScapaMainLoopTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptExecutionTimeout);
	}
	else if (_stricmp(name, "scriptShutdownTimeout") == 0) // scriptShutdownTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptShutdownTimeout);
	}
	else if (_stricmp(name, "checkTestStoppedPeriod") == 0) // checkTestStoppedPeriod
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &checkTestStoppedPeriod);
	}
	else if (_stricmp(name, "scriptRecoveryCommandTimeout") == 0) // ScriptRecoveryCommandTimeout
	{ 
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &scriptCleanupCommandTimeout);
	}
	else if (_stricmp(name, "maxScriptAttempt") == 0) //maxScriptAttempt
	{
		ReadConfigPropertyRetries(methodDesc, handle, name, value, &maxScriptRecoveries);
	}	
	else if (_stricmp(name, "recoveryScript") == 0)  // recoveryScript
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &scriptCleanupCommand);
	}
	else if (_stricmp(name, "screenDumpOnTimeout") == 0) // screenDumpOnTimeout
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &doScreenDumpOnTimeout);
	}
	else if (_stricmp(name, "killClientOnConnectFail") == 0) // killClientOnConnectFail
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &killClientOnConnectFail);
	}
	else if (_stricmp(name, "killClientOnDisconnectFail") == 0) // killClientOnDisconnectFail
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &killClientOnDisconnectFail);
	}
	else if (_stricmp(name, "sessionOnDemand") == 0) // sessionOnDemand
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &sessionOnDemand);
	}
	else if (_stricmp(name, "initTimeout") == 0) // initTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionInitialisationCommandTimeout);
	}
	else if (_stricmp(name, "finiTimeout") == 0) // finiTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionFinalisationCommandTimeout);
	}
	else if (_stricmp(name, "frameworkTimeout") == 0) // frameworkTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &channelTimeout);
	}
	else if (_stricmp(name, "startuptimeout") == 0) // startuptimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionConnectTimeout);
	}
	else if (_stricmp(name, "preConnectionCmdTimeout") == 0) // preConnectionCmdTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &preConnectionTimeout);
	}
	else if (_stricmp(name, "maxDialogAttempt") == 0) // maxDialogAttempt
	{
		ReadConfigPropertyRetries(methodDesc, handle, name, value, &serverConnectMaxRetries);
	}		
	else if (_stricmp(name, "TestTimeout") == 0) // TestTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &testTimeout);
	}
	else if (_stricmp(name, "finalizeTimeout") == 0) // finalizeTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionClientShutdownTimeout);
	}
	else if (_stricmp(name, "launchTimeout") == 0) // launchTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionClientStartupTimeout);
	}
	else if (_stricmp(name, "reconnectDelay") == 0) // launchTimeout
	{
		ReadConfigPropertyDelay(methodDesc, handle, name, value, &reconnectDelay);
	}
	else if (_stricmp(name, "connectionFileValidationString") == 0)  // connectionFileValidator
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &connectionFileValidator);
	}
	else if (_stricmp(name, "sessionClientWindowClass") == 0) // sessionClientWindowClass
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &sessionClientWindowClass);
	}
	else if (_stricmp(name, "sessionClientWindowTitle") == 0) // sessionClientWindowTitle
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &sessionClientWindowTitle);
	}
	else if (_stricmp(name, "serverHostFinderPort") == 0) // ServerHostFinderPort
	{
		ReadConfigPropertyPort(methodDesc, handle, name, value, &pcoipPort);
	}
	else if (_stricmp(name, "sessionValidationWindowClass") == 0) // sessionValidationWindowClass
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &sessionValidationWindowClass);
	}
	else if (_stricmp(name, "sessionValidationWindowTitle") == 0) // sessionValidationWindowTitle
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &sessionValidationWindowTitle);
	}
	else if (_stricmp(name, "sessionValidationWindowProcess") == 0) // sessionValidationWindowProcess
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &sessionValidationWindowProcess);
	}
	else if (_stricmp(name, "sessionValidationWindowTimeout") == 0) // sessionValidationWindowTimeout
	{
		ReadConfigPropertyTimeout(methodDesc, handle, name, value, &sessionValidationTimeout);
	}
	else if (_stricmp(name, "AutoQuoteScriptExecutable") == 0) // AutoQuoteScriptExecutable
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &autoQuoteScriptExecutable);
	}
	else if (_stricmp(name, "AutoQuoteScriptArguments") == 0) // AutoQuoteScriptArguments
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &autoQuoteScriptArguments);
	}
	else if (_stricmp(name, "AutoQuoteInitializationCmd") == 0) // AutoQuoteInitializationCmd
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &autoQuoteInitializationCmd);
	}
	else if (_stricmp(name, "AutoQuoteFinalizationCmd") == 0) // AutoQuoteFinalizationCmd
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &autoQuoteFinalizationCmd);
	}
	else if (_stricmp(name, "AutoQuoteRecoveryCmd") == 0) // AutoQuoteRecoveryCmd
	{
		ReadConfigPropertyBoolean(methodDesc, handle, name, value, &autoQuoteRecoveryCmd);
	}
	else if (_stricmp(name, "WebProvider") == 0) // WebProvider
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &webprovider);
	}
	else if (_stricmp(name, "PreLaunchToolInternalRetries") == 0) // PreLaunchToolInternalRetries
	{
		ReadConfigPropertyInteger(methodDesc, handle, name, value, &preLaunchToolRetriesInternal);
	}
	else if (_stricmp(name, "PreLaunchToolInternalRetryDelay") == 0) // PreLaunchToolInternalRetryDelay
	{
		ReadConfigPropertyInteger(methodDesc, handle, name, value, &preLaunchToolRetryDelayInternal);
	}
	else if (_stricmp(name, "keystroke") == 0)  // keystroke
	{
		ReadConfigPropertyString(methodDesc, handle, name, value, &retryKeystrokes);
		/*
		char strVal[8];

		if (value)
		{
			if(_stricmp(value, "RETURN") == 0)
				startupKey = VK_RETURN;
			else if(_stricmp(value, "ESCAPE") == 0)
				startupKey = VK_ESCAPE;
			else if(_stricmp(value, "SPACE") == 0)
				startupKey = VK_SPACE;
			else if (_stricmp(value, "NONE") == 0)
				startupKey = NULL;
			else
				startupKey = value[0];
		}

		if (startupKey == VK_RETURN)
			sprintf(strVal, "RETURN\0");
		else if (startupKey == VK_ESCAPE)
			sprintf(strVal, "ESCAPE\0");
		else if (startupKey == VK_SPACE)
			sprintf(strVal, "SPACE\0");
		else if (startupKey == NULL)
			sprintf(strVal, "NONE\0");
		else
			sprintf(strVal, "%c\0", startupKey);

		if (value)
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = <%s>", name, strVal);
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: <%s>", name, strVal);
		*/
	}
	else if (_stricmp(name, "TimeSessionStartUp") == 0) // TimeSessionStartUp
	{
		char strVal[8];
		BOOL valid = TRUE;

		if (value)
			if(_stricmp(value, "FALSE") == 0)
				timeSessionStartUp = FALSE;
			else if(_stricmp(value, "VERBOSE") == 0)
				timeSessionStartUp = 2;
			else if(_stricmp(value, "TRUE") == 0)
				timeSessionStartUp = TRUE;
			else
				valid = FALSE;

		if (timeSessionStartUp == FALSE)
			sprintf(strVal, "FALSE\0");
		else if (timeSessionStartUp == 2)
			sprintf(strVal, "VERBOSE\0");
		else
			sprintf(strVal, "TRUE\0");

		if (value && valid)
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %s", name, strVal);
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %s", name, strVal);
	}
	else if (_stricmp(name, "autoresonate") == 0) // autoresonate (no longer supported)
	{
		if (value)
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Read '%s' = '%s', but Auto-Resonate is no longer supported. Value remains: DISABLED.", name, value);
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: DISABLED.", name);
	}
	else if (_stricmp(name, "metagentPort") == 0) // metagent port 
	{
		ReadConfigPropertyInteger(methodDesc, handle, name, value, &metagentPort);
	}
	else if (_stricmp(name, "sessionClientLaunchSynchMode") == 0) // sessionClientLaunchSynchMode
	{
		if (value)
			if (_stricmp(value, "LOGIN_STORM") == 0)
				clientLaunchSynchMode = CLIENT_LAUNCH_SYNCH_MIN;
			else if (_stricmp(value, "ENVIRONMENT_ONLY") == 0)
				clientLaunchSynchMode = CLIENT_LAUNCH_SYNCH_LAUNCH;
	}
	else		
	{
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Unrecognised recovery config setting - '%s'. This will be ignored.", name);
	}
}

void Replayer::ReadConfigPropertyString(char *methodDesc, SE_HANDLE *handle, char *name, char *value, char **property)
{
	char empty[] = "";
	char *valid = NULL;

	if (value)
		valid = value;
	else
		valid = empty;

	if ((*property = (char *)realloc(*property, (int)strlen(valid) + 1)) != NULL)
	{
		strcpy(*property, valid);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = \"%s\"", name, *property);
	}
	else
		logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to allocate memory for '%s'", name);
}

void Replayer::ReadConfigPropertyBoolean(char *methodDesc, SE_HANDLE *handle, char *name, char *value, BOOL *property)
{
	if (value)
	{
		*property = (_stricmp(value, "TRUE") == 0);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %s", name, *property ? "TRUE":"FALSE");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %s", name, *property ? "TRUE":"FALSE");
}

void Replayer::ReadConfigPropertyInteger(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property)
{
	if (value)
	{
		*property = atoi(value);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %d", name, *property);
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %d", name, *property);
}

void Replayer::ReadConfigPropertyTimeout(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property)
{
	if (value)
	{
		*property = atoi(value);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %d %s", name, *property, *property > 0 ? "ms":"(OFF)");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %d %s", name, *property, *property > 0 ? "ms":"(OFF)");
}

void Replayer::ReadConfigPropertyRetries(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property)
{
	if (value)
	{
		*property = atoi(value);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %d%s retry attempts", name, *property, *property > 0 ? "":" (Unlimited)");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %d%s retry attempts", name, *property, *property > 0 ? "":" (Unlimited)");
}

void Replayer::ReadConfigPropertyPort(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property)
{
	if (value)
	{
		*property = atoi(value);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %d%s", name, *property, *property > 0 ? "":" (Default/Auto)");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %d%s", name, *property, *property > 0 ? "":" (Default/Auto)");
}

void Replayer::ReadConfigPropertyDelay(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property)
{
	if (value)
	{
		*property = atoi(value);
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Set '%s' = %d %s", name, *property, *property < 0 ? "(OFF)":"ms");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to read valid value for '%s'. Value remains: %d %s", name, *property, *property < 0 ? "(OFF)":"ms");
}
