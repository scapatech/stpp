#include "scapaapi.hpp"

int ControllerSynchExecCommand(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int id, char* cmd, char* workingDir, int exitCodeValidator, int* exitCode, char* output, unsigned int* capacity)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, CONTROLLER, id, SC__SYNCH_EXEC_COMMAND, "");

	// We're not using the appropriate generic transaction method here because ControllerSynchExecCommand 
	// behaves (or seems to behave) in a unique way; it returns an integer, and then 2 blocks of characters
	// (which are the remote process' exit-code, stdout and stderr respectively).

	if ((rtn = IsValidStringArg(client, errId, errMsgLen, myMethodDesc, COMMAND_DESC, cmd, FALSE)) == SUCCESS)
	{
		SE_XChannel channel;
		CRITICAL_SECTION *cs;

		if ((rtn = SendInstruction(client, errId, errMsgLen, myMethodDesc, CONTROLLER, id, SC__SYNCH_EXEC_COMMAND, &channel, &cs)) == SUCCESS)
		{
			if ((rtn = SendString(client, errId, errMsgLen, myMethodDesc, &channel, cmd)) == SUCCESS)
				if ((rtn = SendString(client, errId, errMsgLen, myMethodDesc, &channel, workingDir)) == SUCCESS)
					if ((rtn = RecvResult(client, errId, errMsgLen, myMethodDesc, &channel)) == SUCCESS)
						if ((rtn = RecvInt(client, errId, errMsgLen, myMethodDesc, &channel, (unsigned int*)exitCode)) == SUCCESS)
						{
							char* tmpOutput = NULL;

							if (workingDir && strlen(workingDir))
							{
								if (exitCodeValidator)
									logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "cmd:[%s], wrkdir:[%s], exit-code-validator:[%d]", cmd, workingDir, exitCodeValidator);
								else
									logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "cmd:[%s], wrkdir:[%s]", cmd, workingDir);
							}
							else
							{
								if (exitCodeValidator)
									logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "cmd:[%s], exit-code-validator:[%d]", cmd, exitCodeValidator);
								else
									logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "cmd:[%s]", cmd);
							}

							logger->Log(client, *exitCode ? LOG_WARNING : LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "exitcode:[%d]", *exitCode);

							if ((rtn = RecvChars(client, errId, errMsgLen, myMethodDesc, &channel, &tmpOutput)) == SUCCESS)	// Receive stdout
							{
								int required = 0;
								char* error = NULL;

								logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "stdout:[%s]", tmpOutput&&strlen(tmpOutput) ? tmpOutput : "<empty>");

								required = strlen(tmpOutput) + 1;

								if (output && *capacity)
								{
									memset(output, 0, *capacity);

									if ((unsigned int)required <= *capacity)
										memcpy(output, tmpOutput, required);
									else
									{
										logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, myMethodDesc, "Failed to copy all process output data into supplied buffer - Process output is %d characters long, but supplied buffer capacity is only %d.", required - 1, *capacity - 1);
										memcpy(output, tmpOutput, *capacity - 1);
									}
								}

								*capacity = required;

								if ((rtn = RecvChars(client, errId, errMsgLen, myMethodDesc, &channel, &error)) == SUCCESS)	// Receive stderr
								{
									logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, myMethodDesc, "stderr:[%s]", error&&strlen(error) ? error : "<empty>");

									if (exitCodeValidator != -1 && *exitCode != exitCodeValidator)
										rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USERDEF, errId, errMsgLen, myMethodDesc, "cmd:[%s] - %s - Command execution exitcode:[%d] does not match supplied validating code:[%d] - stdout:[%s], stderr:[%s]", cmd, FAILURE_DESC, *exitCode, exitCodeValidator, tmpOutput&&strlen(tmpOutput) ? tmpOutput : "<empty>", error&&strlen(error) ? error : "<empty>");
									else
										logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "cmd:[%s] - %s", cmd, SUCCESS_DESC);
								}

								free(error);
							}

							free(tmpOutput);
						}
			
			finishSerialTransaction(client, myMethodDesc, &cs, TRUE);
		}
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ControllerSynchExecCommand(int id, char* cmd, char* workingDir, int exitCodeValidator, int* exitCode, char* output, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSynchExecCommand(NULL, errId, errMsgLen, NULL, id, cmd, workingDir, exitCodeValidator, exitCode, output, capacity);
}
extern "C" __declspec(dllexport) int __stdcall StdControllerSynchExecCommand(int id, char* cmd, char* workingDir, int exitCodeValidator, int* exitCode, char* output, unsigned int* capacity, int* errId, int* errMsgLen)
{
	return ControllerSynchExecCommand(id, cmd, workingDir, exitCodeValidator, exitCode, output, capacity, errId, errMsgLen);
}
extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapiControllerCommandExecution_jniControllerSynchExecCommand(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int id;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, 0, SC__SYNCH_EXEC_COMMAND, "");

	if ((rtn = GetControllerID(&errId, &errMsgLen, myMethodDesc, env, caller, &id)) == SUCCESS)			// Get the Controller ID from the calling class
	{
		char* cmd = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getCommand", &cmd)) == SUCCESS)
		{
			char* workingDir = NULL;

			if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getCommandWorkingDir", &workingDir)) == SUCCESS)
			{
				int exitCodeValidator = 0;

				if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getCommandExitCodeValidator", &exitCodeValidator)) == SUCCESS)
				{
					int exitCode = 0;

					unsigned int capacity = 4056;
					char* output = (char*)malloc(sizeof(char) * capacity);
					memset(output, 0, capacity);

					freeMethod = constructMethodDesc(&myMethodDesc, NULL, CONTROLLER, id, SC__SYNCH_EXEC_COMMAND, "");

					if ((rtn = ControllerSynchExecCommand(NULL, &errId, &errMsgLen, myMethodDesc, id, cmd, workingDir, exitCodeValidator, &exitCode, output, &capacity)) == SUCCESS)
						if ((rtn = SetIntOnJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "setCommandExitCode", exitCode)) == SUCCESS)
							rtn = SetStringOnJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "setCommandOutput", output);

					free(output);
				}
			}
			
			free(workingDir);
		}

		free(cmd);
	}
		
	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);									// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}
