	#include "replayer.hpp"

int Replayer::ThinClientSetScript(char *methodDesc, SE_HANDLE *handle, char *scriptExecutable, char *scriptFile, char *initializeCommand, char *supportFiles, int type, BOOL bList, int listStartIndex)
{
	int status = REPLAYER_ERROR;
	char* quotedExecutable = NULL;
	char* quotedScriptFile = NULL;
	char* desc = NULL;

	unmodifiedScript = type;
	scriptListIndex = listStartIndex;
	scriptListCount = 0;

	if (QuoteStoreValue(methodDesc, handle, scriptExecutable, !bList && autoQuoteScriptExecutable, &quotedExecutable))
	{
		if (QuoteStoreValue(methodDesc, handle, scriptFile, autoQuoteScriptArguments, &quotedScriptFile))
		{
			if (logger->RealloChar(methodDesc, handle, logData, &scriptCommand, (isValid(quotedExecutable) ? strlen(quotedExecutable) : 0) + ((!bList && isValid(quotedScriptFile)) ? strlen(quotedScriptFile) : 0) + 2))
			{
				strcpy(scriptCommand, "");

				if (isValid(scriptExecutable))
					sprintf(scriptCommand, "%s\0", quotedExecutable);

				if (bList)
				{
					char* start = scriptCommand;
					char* delimiter = NULL;

					while (start && strlen(start))
					{
						scriptListCount++;

						delimiter = strstr(start, SCAPA_CMDLIST_DELIM);

						start = delimiter ? delimiter + (sizeof(char) * strlen(SCAPA_CMDLIST_DELIM)) : NULL;
					}
				}
				else 
				{
					if (isValid(scriptFile))
					{
						if (strlen(scriptCommand))
							sprintf(scriptCommand + (sizeof(char) * strlen(scriptCommand)), " %s\0", quotedScriptFile);
						else
							sprintf(scriptCommand, "%s\0", quotedScriptFile);
					}

					if (isValid(scriptCommand))
						scriptListCount = 1;
				}

				setStppdbTimer(handle, "Script", scriptCommand, TRUE);
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Script Command%s:[%s]", bList?"s List":"", present(scriptCommand));
				if (bList)
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Script List Size:[%d], Script List Start Index:[%d]", scriptListCount, listStartIndex);
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Script%s Contain%s Scapa Functions:[%s]", bList?"s":"", bList?"":"s", presentBoolean(!unmodifiedScript));

				if (!bList || scriptListCount == 1)
				{
					desc = (char*)malloc(sizeof(char) * (strlen(scriptCommand) + 64));
					sprintf(desc, "Script:[%s]\0", present(scriptCommand));
				}
				else
				{
					desc = (char*)malloc(sizeof(char) * (strlen(scriptCommand) + 96));
					sprintf(desc, "ScriptListSize:[%d]\0", scriptListCount);
				}
				sprintf(desc + (sizeof(char) * strlen(desc)), ", ScapaFunctions:[%s]\0", presentBoolean(!unmodifiedScript));

				if (QuoteStoreValue(methodDesc, handle, supportFiles, FALSE, &generalisationFiles))
				{
					setStppdbTimer(handle, "Supporting Files", generalisationFiles, TRUE);
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Script Generalisation Files:[%s]", present(generalisationFiles));

					if (bList || QuoteStoreValue(methodDesc, handle, initializeCommand, autoQuoteInitializationCmd, &sessionInitialisationCommand))
					{
						if (!bList)
						{
							setStppdbTimer(handle, "Initialization Script", sessionInitialisationCommand, TRUE);
							logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Session Initialisation Command:[%s]", present(sessionInitialisationCommand));
						}

						if (IsConnected(methodDesc, handle, LOG_DEBUG))
						{
							BOOL restartKeepAlive = IsKeepAliveRunning(0);

							if (StopKeepAlive(methodDesc, handle))
							{
								status = SetScript(methodDesc, handle);

								if (restartKeepAlive)
									StartKeepAlive(methodDesc, handle);
							}
						}
						else
							status = REPLAYER_SUCCESS;
					}
				}
			}
		}
	}

	free(quotedExecutable);
	free(quotedScriptFile);

	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}

int Replayer::SetScript(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 16));
	int sts = REPLAYER_ERROR;

	sprintf(methodDesc, "%s::SetScript\0", callingMethod);

	if ((sts = HandleMessageCode(methodDesc, handle, FALSE, Message::Write(	writeChannel, handle, logger, logData, methodDesc, channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_ERROR, METAFRAME_CLIENT_RQ_SETSCRIPT,
																			"ZZIZZIIIIIIIIIIIZIZZX",
																			denull(scriptCommand),
																			denull(sessionInitialisationCommand),
																			sessionInitialisationCommandTimeout,
																			denull(scriptCleanupCommand),
																			denull(generalisationFiles),
																			unmodifiedScript,
																			scriptIdleTimeout,
																			scriptStartupTimeout,
																			scriptInitialisationTimeout,
																			scriptFinalisationTimeout,
																			scriptExecutionTimeout,
																			scriptShutdownTimeout,
																			maxScriptRecoveries,
																			doScreenDumpOnTimeout,
																			checkTestStoppedPeriod,
																			scriptCleanupCommandTimeout,
																			denull(sessionFinalisationCommand),
																			sessionFinalisationCommandTimeout,
																			denull(scriptUsr),
																			denull(scriptDom),
																			denull(scriptPwd)))) == REPLAYER_SUCCESS)
		sts = AwaitMessage(methodDesc, METAFRAME_AGENT_RS_SETSCRIPT, handle);

	free(methodDesc);

	return sts;
}

int Replayer::ThinClientSetScriptNames(char *methodDesc, SE_HANDLE *handle, char *scriptNames)
{
	setStppdbTimer(handle, "ScriptNames", scriptNames, TRUE);

	return REPLAYER_SUCCESS;

	/*
	int status = REPLAYER_ERROR;
	char* desc = NULL;

	if (QuoteStoreValue(methodDesc, handle, scriptNamesList, FALSE, &scriptNames))
	{
		setStppdbTimer(handle, "ScriptNames", scriptNames, TRUE);

		if (IsConnected(methodDesc, handle, LOG_DEBUG))
		{
			BOOL restartKeepAlive = IsKeepAliveRunning(0);

			if (StopKeepAlive(methodDesc, handle))
			{
				status = SetScript(methodDesc, handle);

				if (restartKeepAlive)
					StartKeepAlive(methodDesc, handle);
			}
		}
		else
			status = REPLAYER_SUCCESS;
	}

	free(quotedExecutable);
	free(quotedScriptFile);

	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
	*/
}

int Replayer::ThinClientSetScriptCryptKeys(char *methodDesc, SE_HANDLE *handle, const signed int argsCount, const SE_REFER* args)
{
	int status = REPLAYER_SUCCESS;
	char* desc = NULL;

	if (argsCount > 1)
	{
		int errId = 0;
		int errMsgLen = 0;
		signed char**	pp_args = (signed char**)malloc((argsCount - 1) * sizeof(signed char*));
		signed int*		p_sizes = (signed int*)malloc((argsCount - 1) * sizeof(signed int));
		char* arg = NULL;
		char* colon = NULL;
		char* keyId = NULL;
		char* keyVal = NULL;
		unsigned int keyValDecLen = 0;
		char* keyValDec = NULL;
		int keyIndex = 0;
		int idLen = 0;

		for (int i = 0; i < (argsCount - 1) && status == REPLAYER_SUCCESS; i++)
		{
			pp_args[i] = ((SE_STRING*)(args[1 + i].pvalue))->data;
			p_sizes[i] = (((SE_STRING*)(args[1 + i].pvalue))->size) - 1;

			arg = (char*)realloc(arg, p_sizes[i] + 1);
			sprintf(arg, "%s\0", pp_args[i]);

			if (strcmp(arg, "") != 0)	// We'll quietly ignore empty args
			{
				// We want to split the arg into a key-id and key-value. They should be separated by a single colon character

				if (colon = strstr(arg, ":"))
				{
					idLen = colon - arg;

					if (idLen > 0)
					{
						keyId = (char*)realloc(keyId, idLen + 1);
						memcpy(keyId, arg, idLen);
						memset(keyId + idLen, 0, 1);

						keyVal = arg + idLen + 1;

						keyValDecLen = p_sizes[i] - idLen;
						keyValDec = (char*)realloc(keyValDec, keyValDecLen);
						memset(keyValDec, 0, keyValDecLen);

						if (ShOutIntrnl(SHINT_TRAN, keyVal, keyValDec, &keyValDecLen, &errId, &errMsgLen) == 0)	// The key value itself will have been encrypted (with the TRANSPORT key)
						{
							if (ShCacheKey(keyId, keyValDec, &keyIndex, &errId, &errMsgLen) == 0)
							{
								// Success
								logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Cached Cryptographic-Key#%d:[%s]", keyIndex + 1, keyId);
							}
							else
							{
								desc = (char*)malloc(errMsgLen + 1);
								GetErrorMessage(errId, desc, (unsigned int*)&errMsgLen);
								status = REPLAYER_ERROR;
							}
						}
						else
						{
							desc = (char*)malloc(errMsgLen + 48);
							memset(desc, 0, errMsgLen + 48);
							sprintf(desc, "Failed to decrypt with Transport-Key - ");
							GetErrorMessage(errId, desc + strlen(desc), (unsigned int*)&errMsgLen);
							status = REPLAYER_ERROR;
						}
					}
					else
					{
						desc = (char*)malloc(128);
						sprintf(desc, "Invalid Key Structure Detected - Colon separator character found at start");
						status = REPLAYER_ERROR;
					}
				}
				else
				{
					desc = (char*)malloc(128);
					sprintf(desc, "Invalid Key Structure Detected - Colon separator character not found");
					status = REPLAYER_ERROR;
				}
			}
		}

		free(arg);
		free((void*)pp_args);
		free((void*)p_sizes);
		free(keyId);
		free(keyValDec);
	}

	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}

int Replayer::ThinClientSetScriptUser(char *methodDesc, SE_HANDLE *handle, char *username, char* domain, char* password)
{
	int status = REPLAYER_ERROR;

	size_t usrLen = strlen(username);
	size_t domLen = strlen(domain);
	size_t pwdLen = strlen(password);

	char *desc = (char*)malloc(usrLen + domLen + pwdLen + 48);

	sprintf(desc, "Memory allocation failure\0");

	if (logger->RealloChar(methodDesc, handle, logData, &scriptUsr, (int)usrLen + 1))
	{
		memcpy(scriptUsr, username, usrLen);
		memset(scriptUsr + usrLen, 0, 1);

		if (logger->RealloChar(methodDesc, handle, logData, &scriptDom, (int)domLen + 1))
		{
			memcpy(scriptDom, domain, domLen);
			memset(scriptDom + domLen, 0, 1);

			if (logger->RealloChar(methodDesc, handle, logData, &scriptPwd, (int)pwdLen + 1))
			{
				char* hiddenPassword = (char*)malloc(pwdLen + 1);

				memcpy(scriptPwd, password, pwdLen);
				memset(scriptPwd + pwdLen, 0, 1);

				memset(hiddenPassword, '*', pwdLen);
				memset(hiddenPassword + pwdLen, 0, 1);

				sprintf(desc, "%s:[%s], %s:[%s], %s:[%s]\0", USERNAME_DESC, scriptUsr, DOMAIN_DESC, scriptDom, PASSWORD_DESC, hiddenPassword);

				free(hiddenPassword);

				status = REPLAYER_SUCCESS;
			}
		}
	}

	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}
