#include "repagent.hpp"

DWORD WINAPI SessionInitialisationCmdRunnerThreadProc(LPVOID lpParameter)
{
	return ((MetaFrameAgent*)lpParameter)->SessionInitialisationCmdRunner();
}

int MetaFrameAgent::RunSessionInitialisationCommand(char* callingMethod, Message* message)
{
	int sts = MESSAGE_SUCCESS;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));

	sprintf(methodDesc, "%s::RunSessionInitialisationCommand\0", callingMethod);

	if (!IsSessionInitialisationCmdRunnerThreadRunning(0))
	{
		DWORD tid;

		doSessionInitialisationCmdRunner = TRUE;

		if ((sessionInitialisationCmdRunnerThread = CreateThread(NULL, 0, &SessionInitialisationCmdRunnerThreadProc, this, 0, &tid)))	// Create a thread to launch and await the initial program
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionInitialisationCmdRunner thread started");
		else
		{
			char errMsg[128];
			sprintf(errMsg, "Unexpected failure creating SessionInitialisationCmdRunner thread - CreateThread() failed\0");
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_INITIALIZE, "SZ", CMD_FAIL, errMsg);
		}
	}
	else
	{
		char errMsg[128];
		sprintf(errMsg, "Unexpected failure creating SessionInitialisationCmdRunner thread - Thread is already running\0");
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_INITIALIZE, "SZ", CMD_FAIL, errMsg);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SessionInitialisationCmdRunner()
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = "SessionInitialisationCmdRunner";
	char* errorMsg = NULL;
	DWORD exitCode = 0;

	CmdUtil::RunWaitKillCommand(NULL, logger, logData, methodDesc, initializeCommand, initializeCommand, "Session Initialisation Command", TRUE, initScriptTimeout, SESSION_INITIALISATION_CMD_TIMEOUT_DESC, &errorMsg, &exitCode);

	if (doSessionInitialisationCmdRunner)
	{
		if (!errorMsg)
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_INITIALIZE, "SZ", CMD_SUCCESS, "");
		else
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_INITIALIZE, "SZ", CMD_FAIL, strlen(errorMsg) ? errorMsg : "Unexpected error running Session Initialisation Command");

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, errorMsg ? LOG_WARNING : LOG_INFO, 0, methodDesc, logData, "%s - Session Initialisation Command:[%s]", errorMsg ? "Failed to run session initialisation command" : "Succeeded", present(initializeCommand));
	}

	free(errorMsg);

	return sts;
}

BOOL MetaFrameAgent::IsSessionInitialisationCmdRunnerThreadRunning(DWORD timeout)
{
	return sessionInitialisationCmdRunnerThread && WaitForSingleObject(sessionInitialisationCmdRunnerThread, timeout) == WAIT_TIMEOUT;
}

void MetaFrameAgent::StopSessionInitialisationCmdRunnerThread(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	sprintf(methodDesc, "%s::StopSessionInitialisationCmdRunner\0", callingMethod);

	doSessionInitialisationCmdRunner = FALSE;

	if (sessionInitialisationCmdRunnerThread != NULL)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting (up to 2 seconds) for SessionInitialisationCmdRunner thread to end...");

		if (WaitForSingleObject(sessionInitialisationCmdRunnerThread, 2000) != WAIT_OBJECT_0)
		{
			TerminateThread(sessionInitialisationCmdRunnerThread, 0);

			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "SessionInitialisationCmdRunner thread has been terminated forcibly.");
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionInitialisationCmdRunner thread self-terminated cleanly.");

		CloseHandle(sessionInitialisationCmdRunnerThread);
		sessionInitialisationCmdRunnerThread = NULL;
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionInitialisationCmdRunner thread is already stopped.");

	free(methodDesc);
}

