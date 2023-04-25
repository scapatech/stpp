#include "replayer.hpp"

LONGLONG testStartTime = 0;
BOOL gTransientSession = FALSE;
CRITICAL_SECTION sendKeyCS;
t_SetStppdbTimer setStppdbTimer;
t_Gunzip Gunzip;
CRITICAL_SECTION keystrokesCS;

Replayer::Replayer(int extrargs)
{
	char tmp[64];
	DWORD pid = GetCurrentProcessId();

	extraArgs = extrargs;
	replayerEngineUtilsLoaded = FALSE;

	keystrokeDelay = 0;
	hres = 640;
	vres = 480;
	connectionType = 0;	//session/published app
	postAppProgDelay = 0;
	websecure = FALSE;
	preConnectionDelay = 0;
	autoQuoteScriptExecutable = TRUE;
	autoQuoteScriptArguments = TRUE;
	autoQuoteInitializationCmd = TRUE;
	autoQuoteFinalizationCmd = TRUE;
	autoQuoteRecoveryCmd = TRUE;
	startupKey = VK_RETURN;

	testTimeout							= TEST_TIMEOUT_DEFAULT;

	sessionClientStartupTimeout			= SESSION_CLIENT_STARTUP_TIMEOUT_DEFAULT;
	sessionClientShutdownTimeout		= SESSION_CLIENT_SHUTDOWN_TIMEOUT_DEFAULT;

	preConnectionTimeout				= SESSION_CLIENT_PRELAUNCH_CMD_TIMEOUT_DEFAULT;

	sessionConnectTimeout				= SESSION_CONNECT_TIMEOUT_DEFAULT;		
	serverConnectMaxRetries				= SESSION_CONNECT_RETRIES_DEFAULT;

	sessionValidationTimeout			= SESSION_VALIDATION_TIMEOUT_DEFAULT;

	sessionInitialisationCommandTimeout	= SESSION_INI_CMD_TIMEOUT_DEFAULT;
	sessionFinalisationCommandTimeout	= SESSION_FIN_CMD_TIMEOUT_DEFAULT;

	channelTimeout						= CHANNEL_TIMEOUT_DEFAULT;

	sessionIdleTimeout					= SESSION_IDLE_TIMEOUT_DEFAULT;
	maxSessionRecoveries				= MAX_SESSION_RECOVERIES_DEFAULT;	
	sessionReconnectable				= FALSE;
	reconnectDelay						= 0;
	
	scriptIdleTimeout					= SCRIPT_IDLE_TIMEOUT_DEFAULT;
	scriptStartupTimeout				= SCRIPT_STARTUP_TIMEOUT_DEFAULT;
	scriptInitialisationTimeout			= SCRIPT_INITIALISATION_TIMEOUT_DEFAULT;
	scriptExecutionTimeout				= SCRIPT_EXECUTION_TIMEOUT_DEFAULT;
	scriptFinalisationTimeout			= SCRIPT_FINALISATION_TIMEOUT_DEFAULT;
	scriptShutdownTimeout				= SCRIPT_SHUTDOWN_TIMEOUT_DEFAULT;

	scriptCleanupCommandTimeout			= SCRIPT_CLEANUP_CMD_TIMEOUT_DEFAULT;
	
	checkTestStoppedPeriod				= AUTO_TESTSTOP_DETECTION_PERIOD_DEFAULT;

	maxScriptRecoveries					= MAX_SCRIPT_RECOVERIES_DEFAULT;

	testStopped = FALSE;
	persistentSession = FALSE;
	sessionOnDemand = FALSE;
	sessionDemanded = FALSE;
	scriptDemanded = FALSE;
	loopyScript = FALSE;
	deleteResolvedConnectionFile = FALSE;
		
	doScreenDumpOnTimeout = FALSE;
	killClientOnConnectFail = TRUE;
	killClientOnDisconnectFail = TRUE;

	scriptAttempt = 0;
	sessionRecoveryCount = 0;
	reconnectCount = 0;
	
	timerFailCount = 0;
	scriptReturnCode = 0;

	sessionType = SESSIONTYPE_MAN;
	protocol = PROTOCOL_NONE;
	thickClient = FALSE;
	localScript = FALSE;
	inMainLoop = gTransientSession ? TRUE : FALSE; //transient session, exe block started pre Replayer class init
	pcoipPort = 0;
	preLaunchToolRetriesInternal = 0;
	preLaunchToolRetryDelayInternal = 0;

	scriptCommand = NULL;
	password = NULL;
	extraKeystrokes = NULL;
	retryKeystrokes = NULL;
	serverWorkingDirectory = NULL;
	connectionFile = NULL;
	resolvedConnectionFile = NULL;
	serverStartupProgram = NULL;
	sessionClientLaunchCommand = NULL;
	sessionInitialisationCommand = NULL;
	sessionFinalisationCommand = NULL;
	scriptCleanupCommand = NULL;
	generalisationFiles = NULL;	
	connectionFileValidator = NULL;
	preConnectionCommand = NULL;
	sessionClientWindowClass = NULL;
	sessionClientWindowTitle = NULL;
	sessionClientWindowTitleDetok = NULL;
	sessionValidationWindowClass = NULL;
	sessionValidationWindowTitle = NULL;
	sessionValidationWindowProcess = NULL;
	tmpConnectionFileName = NULL;
	scriptUsr = NULL;
	scriptDom = NULL;
	scriptPwd = NULL;

	webserver = NULL;
	webhome = (char*)malloc(sizeof(char) * 16);
	sprintf(webhome, "/Citrix/XenApp\0");
	webprovider = (char*)malloc(sizeof(char) * 4);
	sprintf(webprovider, "IIS\0");

	vcInitErr = 0;

	clientLaunchSynchMode = CLIENT_LAUNCH_SYNCH_CONNECT;

	scriptState = SCRIPT_NOT_RUNNING;

	illicitScapaLoopHandled = FALSE;

	InitializeCriticalSection(&scriptStateChangeCS);
	InitializeCriticalSection(&testStopCS);

	blAutores = FALSE;
	blBand = FALSE;
	blWait = FALSE;
	autoResValue = 0;
	bandValue = 0;
	waitValue = 1000;
	pickerValue = 0;

	sessionClient = NULL;
	serverConnected = FALSE;
	sessionAbandoned = FALSE;
	tcpChannel_Thread = NULL;
	tcpChannelConnected = FALSE;
	timeSessionStartUp = FALSE;
	headless = TRUE;

	scriptListIndex = 0;
	scriptListCount = 0;

	metagentPort = DEFAULT_TCPVC_PORT;
	tcpPort = metagentPort;
	tcpHost = NULL;

	timers = new Timers();

	dataCollectorTypes = NULL;
	dataCollectorTypesCount = 0;
	dataCollectorTypeRegistereds = NULL;

	transportAgents = NULL;
	transportAgentsCount = 0;
	transportAgentRegistereds = NULL;

	logData = new LoggerUser;

	logData->user = -1;
	logData->protocol = NULL;
	logData->username = NULL;
	logData->address = NULL;
	logData->domain = NULL;
	logData->broker = NULL;
	logData->metagentHost = NULL;

	InitializeCriticalSection(&metagentWriteSerialiserCS);

	writeChannel = new MessageChannel;
	readChannel = new MessageChannel;

	writeChannel->handle = NULL;
	writeChannel->readCS = NULL;
	writeChannel->writeCS = &metagentWriteSerialiserCS;
	writeChannel->remoteName = METAGENT_DESC;

	readChannel->handle = NULL;
	readChannel->readCS = NULL;
	readChannel->writeCS = NULL;
	readChannel->remoteName = METAGENT_DESC;

	hResonatorPipe = NULL; // unused, but still needed for VC drivers to work.
	
	sprintf(tmp, "KeepAliveEvent_%4d\0", GetCurrentThreadId());
	hKeepAliveEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\SessionLaunchStartedEvent%d\0", pid);
	sessionLaunchStartedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	sprintf(tmp, "Local\\SessionClientLaunchedEvent%d\0", pid);
	sessionClientLaunchedEvent = CreateEvent(NULL, FALSE, FALSE, tmp);

	hKeepAliveThread = NULL;
}

Replayer::~Replayer(void)
{
	CloseHandle(sessionLaunchStartedEvent);
	CloseHandle(sessionClientLaunchedEvent);

	DeleteCriticalSection(&metagentWriteSerialiserCS);
	
	DeleteCriticalSection(&scriptStateChangeCS);
	DeleteCriticalSection(&testStopCS);

	delete writeChannel;
	delete readChannel;

	free(password);
	free(extraKeystrokes);
	free(retryKeystrokes);
	free(serverWorkingDirectory);
	free(connectionFile);
	free(resolvedConnectionFile);
	free(serverStartupProgram);
	free(sessionClientLaunchCommand);
	free(sessionInitialisationCommand);
	free(sessionFinalisationCommand);
	free(scriptCleanupCommand);
	free(generalisationFiles);
	free(scriptCommand);
	free(connectionFileValidator);
	free(webserver);
	free(webhome);
	free(webprovider);
	free(preConnectionCommand);
	free(sessionClientWindowClass);
	free(sessionClientWindowTitle);
	free(sessionClientWindowTitleDetok);
	free(sessionValidationWindowClass);
	free(sessionValidationWindowTitle);
	free(sessionValidationWindowProcess);
	free(tcpHost);
	free(tmpConnectionFileName);
	free(scriptUsr);
	free(scriptDom);
	free(scriptPwd);

	CloseHandle(hKeepAliveEvent);

	delete(timers);

	free(logData->protocol);
	free(logData->username);
	free(logData->address);
	free(logData->domain);
	free(logData->broker);
	free(logData->metagentHost);

	for (int i=0; i<dataCollectorTypesCount; i++)
		free(dataCollectorTypes[i]);
	free(dataCollectorTypes);
	free(dataCollectorTypeRegistereds);

	free(transportAgents);
	free(transportAgentRegistereds);

	delete logData;
}

int Replayer::GetExtrargs()
{
	return extraArgs;
}

BOOL Replayer::IsConnected(char* methodDesc, SE_HANDLE *handle, int onNotConnected)
{
	if (!serverConnected)
		logger->Log(handle, onNotConnected, 0, methodDesc, logData, "CheckConnection - Not connected to Scapa Server");

	return serverConnected;
}

BOOL Replayer::StartIteration(char *methodDesc, SE_HANDLE *handle)
{
	BOOL startIteration = TRUE;
	char desc[128];

	inMainLoop = TRUE;

	sprintf(desc, "\0");

	if (doTimeout(testTimeout))
	{
		int elapsed = (int)(Message::ClockMillis() - testStartTime);

		if (elapsed >= testTimeout)
		{
			char* timeoutDesc = NULL;

			Logger::logTimeout(testTimeout, TEST_TIMEOUT_DESC, &timeoutDesc);

			logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s triggered after %d ms - Stop Test", timeoutDesc, elapsed);
		
			StopTest(methodDesc, handle);

			startIteration = FALSE;

			free(timeoutDesc);
		}
	}
	else if (maxSessionRecoveries >= 0 && sessionRecoveryCount > maxSessionRecoveries)
	{
		sprintf(desc, "User blocked after Max Session Recoveries:[%d] reached - No further results data will be generated for this user.", maxSessionRecoveries);

		Sleep(STD_SMALL_TIMEOUT);	// When a blocked user is invoked just have a little sleep, to avoid engine burning cpu.

		startIteration = FALSE;
	}

	LogStatus(methodDesc, handle, REPLAYER_SUCCESS, desc);

	return startIteration;
}

void Replayer::StopTest(char *callingMethod, SE_HANDLE *handle)
{
	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 16);

	sprintf(methodDesc, "%s::StopTest\0", callingMethod);

	if(replayerEngineUtilsLoaded)
	{
		EnterCriticalSection(&testStopCS);

		if (!testStopped)
		{
			testStopped = TRUE;

			SE_TraceIsBroken(handle);

			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Success - Test stop initiated");
		}
		else
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Test stop has already been initiated");

		LeaveCriticalSection(&testStopCS);
	}
	else
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Failure - engineutils.dll is not loaded");

	free(methodDesc);
}

int Replayer::GetScriptState(char* methodDesc, SE_HANDLE *handle)
{
	char stateDesc[32];

	GetScriptStateDesc(scriptState, stateDesc);

	logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "GetScriptState - Current script state:[%s]", stateDesc);
	
	return scriptState;
}

void Replayer::SetScriptState(char* methodDesc, SE_HANDLE *handle, int state)
{
	char stateDescOld[32];
	char stateDescNew[32];

	EnterCriticalSection(&scriptStateChangeCS);

	GetScriptStateDesc(scriptState, stateDescOld);
	GetScriptStateDesc(state, stateDescNew);

	scriptState = state;

	logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "SetScriptState - Changed script state from [%s] to [%s]", stateDescOld, stateDescNew);

	LeaveCriticalSection(&scriptStateChangeCS);
}

BOOL Replayer::ValidateScriptState(char* methodDesc, SE_HANDLE* handle, int requiredState, int onError)
{
	BOOL valid = TRUE;

	if (GetScriptState(methodDesc, handle) != requiredState)
	{
		char stateDescRequred[32];
		char stateDescActual[32];

		GetScriptStateDesc(requiredState, stateDescRequred);
		GetScriptStateDesc(scriptState, stateDescActual);

		logger->Log(handle, onError, 0, methodDesc, logData, "ValidateScriptState - Failed - Script required state [%s], actual state [%s]", stateDescRequred, stateDescActual);

		valid = FALSE;
	}

	return valid;
}

void Replayer::GetScriptStateDesc(int state, char* desc)
{
	switch (state)
	{
		case SCRIPT_NOT_RUNNING:
			sprintf(desc, "%d_SCRIPT_NOT_RUNNING\0", state);
			break;
		case SCRIPT_INITIALISING:
			sprintf(desc, "%d_SCRIPT_INITIALISING\0", state);
			break;
		case SCRIPT_INITIALISED:
			sprintf(desc, "%d_SCRIPT_INITIALISED\0", state);
			break;
		case SCRIPT_RUNNING:
			sprintf(desc, "%d_SCRIPT_RUNNING\0", state);
			break;
		case SCRIPT_FINALISING:
			sprintf(desc, "%d_SCRIPT_FINALISING\0", state);
			break;
		case SCRIPT_FINALISED:
			sprintf(desc, "%d_SCRIPT_FINALISED\0", state);
			break;
		default:
			sprintf(desc, "%d_UNKNOWN_SCRIPT_STATE\0", state);
			break;
	}
}

BOOL Replayer::QuoteStoreValue(char* methodDesc, SE_HANDLE *handle, char* value, BOOL autoQuote, char** stored)
{
	BOOL success = TRUE;
	
	if (value && strlen(value))
	{
		if ((success = logger->RealloChar(methodDesc, handle, logData, stored, (int)strlen(value) + (autoQuote?3:1))))
			sprintf(*stored, "%s%s%s\0", autoQuote?"\"":"", value, autoQuote?"\"":"");
	}
	else
	{
		if ((success = logger->RealloChar(methodDesc, handle, logData, stored, 1)))
			sprintf(*stored, "\0");
	}

	return success;
}

BOOL Replayer::GetContentFromPathOrContent(char* methodDesc, SE_HANDLE *handle, char* pathOrContent, char* desc, char** content)
{
	BOOL success = TRUE;
	BOOL definitelyFile = FALSE;

	if (isFileReference(methodDesc, handle, pathOrContent))
	{
		char* envresPathOrContent = NULL;

		FileUtil::replaceEnvironmentVars(pathOrContent, &envresPathOrContent);

		if (_access(envresPathOrContent, 0) != -1)	// Check file exists
		{
			int len;

			definitelyFile = TRUE;
			success = FALSE;

			if ((*content = FileUtil::readFile(envresPathOrContent, &len)) != NULL)
			{
				if (len > 0)
					success = TRUE;
				else
					logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "%s:[%s] is empty", desc, envresPathOrContent);
			}
			else
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Cannot read %s:[%s]", desc, envresPathOrContent);
		}
		else
			logger->Log(handle, LOG_VERBOSE, errno, methodDesc, logData, "Specified %s does not exist (or is not a valid file path)");

		free(envresPathOrContent);
	}

	if (!definitelyFile && success)
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Proceeding on assumption that %s value represents file content, not a file path", desc);

		*content = (char*)realloc(*content, sizeof(char) * (strlen(pathOrContent) + 1));
		sprintf(*content, "%s\0", pathOrContent);
	}

	return success;
}

BOOL Replayer::CreateTempUserFile(char* methodDesc, SE_HANDLE* handle, char* desc, char* ext, char* content, char** filePath)
{
	BOOL success = FALSE;
	char* prefix = (char*)malloc(sizeof(char) * (strlen(logData->username) + 48));
	char *tempnam = NULL;

	sprintf(prefix, "ScapaUser%d-%s__%04d-%04d-\0", logData->user, logData->username, GetCurrentProcessId(), GetCurrentThreadId());

	if ((tempnam = _tempnam("c:\\", prefix)) != NULL)
	{
		char* tmp = strstr(tempnam, prefix);

		if (tmp != NULL)
		{
			tmpConnectionFileName = (char*)realloc(tmpConnectionFileName, sizeof(char) * (strlen(tmp) + 1));
			sprintf(tmpConnectionFileName, "%s\0", tmp);

			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Temp Connection File Name:[%s]", tmpConnectionFileName);
		}

		*filePath = (char*)realloc(*filePath, sizeof(char) * (strlen(tempnam) + 10));

		sprintf(*filePath, "%s.%s\0", tempnam, ext);

		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Creating temp user %s:[%s]", desc, *filePath);

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Temp user %s - Content:[%s]", desc, content);

		if (!(success = FileUtil::writeToFile(*filePath, content)))
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to write %s data to temp file:[%s]", *filePath);

		deleteResolvedConnectionFile = TRUE;
	}
	else
		logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to generate temp file name. System._tempnam() failed.");

	free(prefix);
	free(tempnam);

	return success;
}

int Replayer::TranslateMessageCode(int messageCode)
{
	return messageCode == MESSAGE_SUCCESS ? REPLAYER_SUCCESS : REPLAYER_ERROR;
}

int Replayer::HandleMessageCode(char* methodDesc, SE_HANDLE* handle, BOOL allowTimeouts, int messageCode)
{
	int sts = TranslateMessageCode(messageCode);
	
	if (messageCode == MESSAGE_SUCCESS)
		serverConnected = TRUE;
	else
		if (messageCode == MESSAGE_ERROR || !allowTimeouts)
			AbandonSession(methodDesc, handle, "Connection Broken Unexpectedly", LOG_ERROR);

	return sts;
}

int Replayer::LogStatus(char* methodDesc, SE_HANDLE * handle, int status, char* additionalInfo)
{
	int logLevel = status==REPLAYER_SUCCESS?LOG_INFO:(status==REPLAYER_WARNING?LOG_WARNING:LOG_ERROR);
	char* desc = status==REPLAYER_SUCCESS?"Success":(status==REPLAYER_WARNING?"Warning":"Failure");

	if (isValid(additionalInfo))
		logger->Log(handle, logLevel, 0, methodDesc, logData, "%s - %s", desc, additionalInfo); 
	else
		logger->Log(handle, logLevel, 0, methodDesc, logData, desc); 

	return status;
}

char *stristr(char *text, char *pattern)
{
	char *p = NULL;
	char *q = NULL;
	char *tmpText = NULL;
	char *tmpPattern = NULL;

	tmpText = _strdup(text);
	tmpPattern = _strdup(pattern);

	_strupr(tmpText);
	_strupr(tmpPattern);

	p = strstr(tmpText, _strupr(tmpPattern));

	if(p)
		q = text + (p - tmpText);
	else
		q = NULL;

	free(tmpText);
	free(tmpPattern);
	
	return q;
}

int isValid(char *param)
{
	return !(param == NULL || strcmp(param, "") == 0);
}

int Replayer::isFileReference(char* methodDesc, SE_HANDLE* handle, char* file)
{	//
	// The more we can do here to check that the supplied string argument represents a valid file path the better, without actually checking if the file exists.
	//
	// At the moment we don't do a particularly good job. We don't really parse the string structure. Almost any single line of unbroken text, without any expressely
	// forbidden characters, is considered a file reference.
	//
	BOOL isFileRef = FALSE;

	if(isValid(file))
	{
		int len = strlen(file);

		//if(len <= _MAX_PATH)
		{
			char* c = file;

			isFileRef = TRUE;

			while (c < file + (len * sizeof(char)) && isFileRef)
				if (*c == '\t' || *c == '\r' || *c == '\n' || *c == '\f' || *c == '\v' || *c == '*' || *c == '?' || *c == '<' || *c == '>' || *c == '|')
				{
					logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Supplied value is not a valid file path - It contains the illegal character: '%c' (ascii code:%d)", *c, *c);

					isFileRef = FALSE;
				}
				else
					c += sizeof(char);
		}

	}

	if (isFileRef)
		logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Supplied value '%s' is considered a valid file path, i.e. it contains no illegal file path characters)", file);

	return isFileRef;

	/*
	if(stristr(file, ".ini") != NULL)
		return TRUE;

	if(stristr(file, ".ica") != NULL)
		return TRUE;
	
	if(stristr(file, ".rdp") != NULL)
		return TRUE;
	
	if(stristr(file, ".ptrv") != NULL)
		return TRUE;
	
	if(stristr(file, ".txt") != NULL)
		return TRUE;
	*/
}
