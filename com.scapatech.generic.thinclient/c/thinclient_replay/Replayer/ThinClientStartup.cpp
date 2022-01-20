#include "replayer.hpp"

int Replayer::ThinClientStartup(char *methodDesc, SE_HANDLE *handle, char *prot, char *usr, char *pwd, char *add, int type, char *dom, char *keys, int keysDelay, int hR, int vR, char *wrkdir, char *objini, char *appprog, int delay, SE_XLibrary *engineutils)
{	
	int sts = REPLAYER_ERROR;
	TCHAR compName[256];
	DWORD sz = 256;
	char thickClientCaveatDesc [] = " - Ignored under ThickClient protocol";
	BOOL thickClientWarning = FALSE;
	char* summary = NULL;

	logger->initialise(logData);

	SE_Identifier(handle, &logData->user);

	logData->protocol		= (char*)realloc(logData->protocol, (int)strlen(prot) + 1);
	logData->username		= (char*)realloc(logData->username, (int)strlen(usr) + 1);
	logData->address		= (char*)realloc(logData->address, (int)strlen(add) + 1);
	logData->domain			= (char*)realloc(logData->domain, (int)strlen(dom) + 1);
	logData->broker			= (char*)realloc(logData->broker, 1);
	logData->metagentHost	= (char*)realloc(logData->metagentHost, 1);

	password				= (char*)realloc(password, (int)strlen(pwd) + 1);
	extraKeystrokes			= (char*)realloc(extraKeystrokes, (int)strlen(keys) + 1);
	serverWorkingDirectory	= (char*)realloc(serverWorkingDirectory, (int)strlen(wrkdir) + 1);
	connectionFile			= (char*)realloc(connectionFile, (int)strlen(objini) + 1);
	serverStartupProgram	= (char*)realloc(serverStartupProgram, (int)strlen(appprog) + 1);

	connectionType = type;	//session/published app

	protocol = PROTOCOL_NONE;
	thickClient = FALSE;

	if (_stricmp(prot, "MAN") == 0)
	{
		sessionType = SESSIONTYPE_MAN;
	}
	else if (_stricmp(prot, "XAP") == 0 || _stricmp(prot, "XDT") == 0)
	{
		sessionType = _stricmp(prot, "XAP") == 0 ? SESSIONTYPE_XAP : SESSIONTYPE_XDT;
		protocol = PROTOCOL_ICA;

		if (connectionType == 0)
		{
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Connection Type: 0 (Desktop) in incompatible with Session Type: %s. Setting Connection Type to 1 (Published Application). This prevents the Published Application:[%s] from being intepreted and executed as an 'initial program' command when the Scapa custom virtual-channel is established.", prot, appprog);
			connectionType = 1;
		}
	}
	else if (_stricmp(prot, "VWV") == 0)
	{
		sessionType = SESSIONTYPE_VWV;
	}
	else if (_stricmp(prot, "HZN") == 0)
	{
		sessionType = SESSIONTYPE_HZN;
	}
	else if (_stricmp(prot, "MRD") == 0)
	{
		sessionType = SESSIONTYPE_MRD;
		protocol = PROTOCOL_RDP;
	}
	else if (_stricmp(prot, "RDP") == 0)
	{
		sessionType = SESSIONTYPE_RDP;
		protocol = PROTOCOL_RDP;
	}
	else if (_stricmp(prot, "ICA") == 0)
	{
		sessionType = SESSIONTYPE_ICA;
		protocol = PROTOCOL_ICA;
	}
	else if (_stricmp(prot, "STM") == 0)
	{
		sessionType = SESSIONTYPE_STM;
		protocol = PROTOCOL_TCP;
	}
	else if (_stricmp(prot, "FAT") == 0 || _stricmp(prot, "none") == 0)
	{
		sessionType = SESSIONTYPE_FAT;
		protocol = PROTOCOL_TCP;
		thickClient = TRUE;
	}
	else if (_stricmp(prot, "TCP") == 0)
	{
		sessionType = SESSIONTYPE_TCP;
		protocol = PROTOCOL_TCP;
		thickClient = TRUE;
	}

	strcpy(logData->protocol, prot);
	strcpy(logData->username, usr);
	strcpy(logData->address, add);
	strcpy(logData->domain, dom);
	strcpy(logData->broker, "");
	strcpy(logData->metagentHost, "");

	strcpy(password, pwd);
	strcpy(extraKeystrokes, keys);	
	strcpy(serverWorkingDirectory, wrkdir);
	strcpy(connectionFile, objini);
	strcpy(serverStartupProgram, appprog);

	keystrokeDelay = keysDelay;
	hres = hR;
	vres = vR;
	postAppProgDelay = delay;

	GetComputerName(compName, &sz);
	
	setStppdbTimer(handle, "Protocol", logData->protocol, TRUE);
	setStppdbTimer(handle, "Username", logData->username, TRUE);
	setStppdbTimer(handle, "Server", logData->address, TRUE);
	setStppdbTimer(handle, "Domain", logData->domain, TRUE);
	setStppdbTimer(handle, "Broker", logData->broker, TRUE);
	setStppdbTimer(handle, "ScapaClient", compName, TRUE);
	setStppdbTimer(handle, "ScapaServer", logData->metagentHost, TRUE);

	if ((sts = SetEngineUtils(methodDesc, handle, engineutils)) == REPLAYER_SUCCESS)
	{
		replayerEngineUtilsLoaded = TRUE;

		if (logData->logLevel >= LOG_VERBOSE)
		{
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Protocol:[%s]", thickClient ? "ThickClient" : present(logData->protocol));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Client:[%s]", present(compName));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Server:[%s]", present(logData->address));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Domain:[%s]", present(logData->domain));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "User[%s]", present(logData->username));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Connection Type:[%d - %s]", connectionType, connectionType == 0?"Desktop":"Published Application");
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "StartupProgram:[%s]", present(serverStartupProgram));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "HRes:[%d]", hres);
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "VRes:[%d]", vres);
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Extra-Keysrokes:[%s]", present(extraKeystrokes));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Extra-Keysrokes-Delay:[%d ms]", keystrokeDelay);
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Connection File:[%s]", present(connectionFile));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Server Install Dir:[%s]", present(serverWorkingDirectory));
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Post-Connection Delay:[%d ms]", postAppProgDelay);
		}
		else
		{
			summary = (char*)malloc(sizeof(char) * (strlen(logData->protocol) + strlen(compName) + strlen(logData->address) + strlen(logData->username) + 64));

			sprintf(summary, "Protocol:[%s], Client:[%s]\0", thickClient ? "ThickClient" : present(logData->protocol), compName);

			if (!(thickClient && sessionType == SESSIONTYPE_FAT))
			{
				sprintf(summary + (sizeof(char)*strlen(summary)), ", Server:[%s]\0", logData->address);

				if (!(thickClient && sessionType == SESSIONTYPE_TCP))
					sprintf(summary + (sizeof(char)*strlen(summary)), ", User:[%s]\0", logData->username);
			}
		}

		if (engineUtilsLoaded)
			SE_TraceHost(handle);
	}
	else
	{
		char msg[] = "Failed to load engineutils.dll";

		replayerEngineUtilsLoaded = FALSE;

		summary = (char*)malloc(sizeof(char) * (strlen(msg) + 1));
		sprintf(summary, "%s\0", msg);
	}

	LogStatus(methodDesc, handle, sts, summary);

	free(summary);

	return sts;
}

int Replayer::SetEngineUtils(char *methodDesc, SE_HANDLE *handle, SE_XLibrary *engineutils)
{
	int sts = REPLAYER_ERROR;

	if(SE_XLibrarySymbol(engineutils, "SE_TraceIsBroken", (void**)&SE_TraceIsBroken) != SE_XLIBRARY_ERROR)
	{
		if(SE_XLibrarySymbol(engineutils, "SE_TraceSSTimer", (void**)&SE_TraceSSTimer) != SE_XLIBRARY_ERROR)
		{
			if(SE_XLibrarySymbol(engineutils, "SE_TraceSSTimerDS", (void**)&SE_TraceSSTimerDS) != SE_XLIBRARY_ERROR)
			{
				if(SE_XLibrarySymbol(engineutils, "SE_TraceSleepTime", (void**)&SE_TraceSleepTime) != SE_XLIBRARY_ERROR)
				{
					if(SE_XLibrarySymbol(engineutils, "SE_GetPickerIndex", (void**)&SE_GetPickerIndex) != SE_XLIBRARY_ERROR)
					{
						if(SE_XLibrarySymbol(engineutils, "SE_GetPickerUniform", (void**)&SE_GetPickerUniform) != SE_XLIBRARY_ERROR)
						{
							if (SE_XLibrarySymbol(engineutils, "SE_GetPickerSequential", (void**)&SE_GetPickerSequential) != SE_XLIBRARY_ERROR)
							{
								if (SE_XLibrarySymbol(engineutils, "SE_TraceVerdict", (void**)&SE_TraceVerdict) != SE_XLIBRARY_ERROR)
								{
									if (SE_XLibrarySymbol(engineutils, "SE_TraceStats", (void**)&SE_TraceStats) != SE_XLIBRARY_ERROR)
									{
										if (SE_XLibrarySymbol(engineutils, "SE_Transport", (void**)&SE_Transport) != SE_XLIBRARY_ERROR)
										{
											if (SE_XLibrarySymbol(engineutils, "SE_ManageAgent", (void**)&SE_ManageAgent) != SE_XLIBRARY_ERROR)
											{
												if (SE_XLibrarySymbol(engineutils, "SE_TraceHost", (void**)&SE_TraceHost) != SE_XLIBRARY_ERROR)
												{
													sts = REPLAYER_SUCCESS;
												}
												else
													logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceHost entry point in engineutils.dll");
											}
											else
												logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_ManageAgent entry point in engineutils.dll");
										}
										else
											logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_Transport entry point in engineutils.dll");
									}
									else
										logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceStats entry point in engineutils.dll");
								}
								else
									logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceVerdict entry point in engineutils.dll");
							}
							else
								logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_GetPickerSequential entry point in engineutils.dll");
						}
						else
							logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_GetPickerUniform entry point in engineutils.dll");
					}
					else
						logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_GetPickerIndex entry point in engineutils.dll");
				}
				else
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceSleepTime entry point in engineutils.dll");
			}
			else
				logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceSSTimerDS entry point in engineutils.dll");
		}
		else
			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceSSTimer entry point in engineutils.dll");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Failed to load SE_TraceIsBroken entry point in engineutils.dll");

	return sts;
}



