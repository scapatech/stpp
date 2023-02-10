#include "repagent.hpp"

DWORD WINAPI SessionFinalisationCmdRunnerThreadProc(LPVOID lpParameter)
{
	return ((MetaFrameAgent*)lpParameter)->SessionFinalisationCmdRunner();
}

int MetaFrameAgent::RunSessionFinalisationCommand(char* callingMethod, Message* message)
{
	int sts = MESSAGE_SUCCESS;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));

	sprintf(methodDesc, "%s::RunSessionFinalisationCommand\0", callingMethod);

	if (!IsSessionFinalisationCmdRunnerThreadRunning(0))
	{
		DWORD tid;

		doSessionFinalisationCmdRunner = TRUE;

		if ((sessionFinalisationCmdRunnerThread = CreateThread(NULL, 0, &SessionFinalisationCmdRunnerThreadProc, this, 0, &tid)))	// Create a thread to launch and await the session finalisation command
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionFinalisationCmdRunner thread started");
		else
		{
			char errMsg[128];
			sprintf(errMsg, "Unexpected failure creating SessionFinalisationCmdRunner thread - CreateThread() failed\0");
			logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_FINALIZE, "SZ", CMD_FAIL, errMsg);
		}
	}
	else
	{
		char errMsg[128];
		sprintf(errMsg, "Unexpected failure creating SessionFinalisationCmdRunner thread - Thread is already running\0");
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, errMsg);
		sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_FINALIZE, "SZ", CMD_FAIL, errMsg);
	}

	free(methodDesc);

	return sts;
}

int MetaFrameAgent::SessionFinalisationCmdRunner()
{
	int sts = MESSAGE_ERROR;
	char* methodDesc = "SessionFinalisationCmdRunner";
	char* errorMsg = NULL;
	DWORD exitCode = 0;

	CmdUtil::RunWaitKillCommand(NULL, logger, logData, methodDesc, finalizeCommand, finalizeCommand, "Session Finalisation Command", TRUE, finiScriptTimeout, SESSION_FINALISATION_CMD_TIMEOUT_DESC, &errorMsg, &exitCode);

	if (doSessionFinalisationCmdRunner)
	{
		if (!errorMsg)
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_FINALIZE, "SZ", CMD_SUCCESS, "");
		else
			sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RS_FINALIZE, "SZ", CMD_FAIL, strlen(errorMsg) ? errorMsg : "Unexpected error running Session Finalisation Command");

		if (sts == MESSAGE_SUCCESS)
			logger->Log(NULL, errorMsg ? LOG_WARNING : LOG_INFO, 0, methodDesc, logData, "%s - Session Finalisation Command:[%s]", errorMsg ? "Failed to run session finalisation command" : "Succeeded", present(finalizeCommand));
	}

	free(errorMsg);

	return sts;
}

BOOL MetaFrameAgent::IsSessionFinalisationCmdRunnerThreadRunning(DWORD timeout)
{
	return sessionFinalisationCmdRunnerThread && WaitForSingleObject(sessionFinalisationCmdRunnerThread, timeout) == WAIT_TIMEOUT;
}

void MetaFrameAgent::StopSessionFinalisationCmdRunnerThread(char* callingMethod)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	sprintf(methodDesc, "%s::StopSessionFinalisationCmdRunner\0", callingMethod);

	doSessionFinalisationCmdRunner = FALSE;

	if (sessionFinalisationCmdRunnerThread != NULL)
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Waiting (up to 2 seconds) for SessionFinalisationCmdRunner thread to end...");

		if (WaitForSingleObject(sessionFinalisationCmdRunnerThread, 2000) != WAIT_OBJECT_0)
		{
			TerminateThread(sessionFinalisationCmdRunnerThread, 0);

			logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "SessionFinalisationCmdRunner thread has been terminated forcibly.");
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionFinalisationCmdRunner thread self-terminated cleanly.");

		CloseHandle(sessionFinalisationCmdRunnerThread);
		sessionFinalisationCmdRunnerThread = NULL;
	}
	else
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "SessionFinalisationCmdRunner thread is already stopped.");

	free(methodDesc);
}

