#include "scapaapi.hpp"

char* GetObjectPrefix(int objectType)
{
	switch (objectType)
	{
		case CONTROLLER:
			return SCAPA_CONTROLLER_PREFIX;
		case TEST_CONTROLLER:
			return TEST_CONTROLLER_PREFIX;
		case TEST_COMPONENT:
			return TEST_COMPONENT_PREFIX;
		case QUERY:
			return TEST_CONTROLLER_QUERY_PREFIX;
		case SNAPSHOT_QUERY:
			return SNAPSHOT_QUERY_PREFIX;
		case TASK:
			return TASK_PREFIX;
		case MEDIATION:
			return MEDIATION_PREFIX;
		case PDH_QUERY:
			return PDH_QUERY_PREFIX;
		case DATABASE_CONNECTION:
			return DATABASE_CONNECTION_PREFIX;
		case DATABASE_QUERY:
			return DATABASE_QUERY_RESULT_PREFIX;
		default:
			return "";
	}
}

int IsValidStringArg(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* argumentDescription, char* argumentValue, BOOL allowEmpty)
{
	int result = allowEmpty || (argumentValue && strlen(argumentValue)) ? SUCCESS : FAILURE;

	if (result == FAILURE)
		result = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Supplied '%s' string argument is %s", argumentDescription, argumentValue ? "empty" : "null");

	return result;
}

BOOL constructMethodDesc(char** result, char* methodDesc, int objectType, int objectId, short functionId, char* argsDescFmt, ...)
{
	BOOL constructed = FALSE;

	va_list list;
	va_start(list, argsDescFmt);
	constructed = constructMethodDesc2(result, methodDesc, objectType, objectId, functionId, argsDescFmt, list);
	va_end(list);

	return constructed;
}

BOOL constructMethodDesc2(char** result, char* methodDesc, int objectType, int objectId, short functionId, char* argsDescFmt, va_list list)
{
	BOOL constructed = FALSE;
	
	if ((constructed = !methodDesc))
	{
		char* name = GetMethodName(functionId);
		char* argsDesc = (char*)malloc(sizeof(char));
		
		memset(argsDesc, 0, 1);

		{// CRAZYLAND
			if (argsDescFmt && strlen(argsDescFmt))
			{
				FILE* tmpFile = tmpfile();

				if (tmpFile)
				{
					// Ideally, we'll write the message (with va_args processing) to a new tmp file, so we can easily get the full message string, and its length.

					//va_list list;
					int argsDescSize = 0;

					// Write to file
					//va_start(list, argsDescFmt);
					vfprintf(tmpFile, argsDescFmt, list);
					//va_end(list);

					// Get file length
					fseek(tmpFile, 0, SEEK_END);
					argsDescSize += (int)ftell(tmpFile);
					rewind(tmpFile);

					// Reallocate memory
					argsDesc = (char*)realloc(argsDesc, sizeof(char) * (argsDescSize + 1));
					memset(argsDesc, 0, (argsDescSize + 1));

					// Read file contents into memory
					fread(argsDesc, sizeof(char), argsDescSize, tmpFile);

					fclose(tmpFile);
				}
			}
		}

		if (objectId)
		{
			char* prefix = GetObjectPrefix(objectType);

			*result = (char*)realloc(*result, sizeof(char) * (strlen(name) + strlen(prefix) + strlen(argsDesc) + 32));
			
			if (strlen(argsDesc))
				sprintf(*result, "%s(%s%d) - %s\0", name, prefix, objectId, argsDesc);
			else
				sprintf(*result, "%s(%s%d)\0", name, prefix, objectId);
		}
		else
		{
			*result = (char*)realloc(*result, sizeof(char) * (strlen(name) + strlen(argsDesc) + 16));
			
			if (strlen(argsDesc))
				sprintf(*result, "%s(%s)\0", name, argsDesc);
			else
				sprintf(*result, "%s\0", name);
		}

		free(argsDesc);
	}
	else
		*result = methodDesc;
	
	return constructed;
}

int SendInstruction(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, short objectType, int objectId, short functionId, SE_XChannel* channel, CRITICAL_SECTION** cs)
{
	int rtn = FAILURE;
	int index;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, "");
	boolean inCritSec = false;

	switch (objectType)
	{
		case CONTROLLER:
			if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				startSerialTransaction(client, myMethodDesc, &controllers[index].cs, cs);
				inCritSec = TRUE;

				rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = controllers[index].channel), functionId);
			}
			break;

		case TEST_CONTROLLER:
			if ((rtn = GetTestControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				startSerialTransaction(client, myMethodDesc, &testControllers[index].cs, cs);
				inCritSec = TRUE;

				rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = testControllers[index].channel), functionId);
			}
			break;

		case TEST_COMPONENT:
			if ((rtn = GetTestComponentIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int testControllerIndex;

				if ((rtn = GetTestControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, testComponents[index].testControllerID, &testControllerIndex)) == SUCCESS)
				{
					startSerialTransaction(client, myMethodDesc, &testControllers[testControllerIndex].cs, cs);
					inCritSec = TRUE;

					if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = testControllers[testControllerIndex].channel), functionId)) == SUCCESS)
						rtn = SendString(client, errId, errMsgLen, myMethodDesc, channel, testComponents[index].name);
				}
			}
			break;

		case QUERY:
			if ((rtn = GetQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int testControllerIndex;

				if ((rtn = GetTestControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, queries[index].testControllerID, &testControllerIndex)) == SUCCESS)
				{
					startSerialTransaction(client, myMethodDesc, &testControllers[testControllerIndex].cs, cs);
					inCritSec = TRUE;

					if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = testControllers[testControllerIndex].channel), functionId)) == SUCCESS)
						rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, queries[index].queryID);
				}
			}
			break;

		case SNAPSHOT_QUERY:

			if ((rtn = GetSnapshotQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int controllerIndex;

				if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, snapshotQueries[index].controllerID, &controllerIndex)) == SUCCESS)
				{
					startSerialTransaction(client, myMethodDesc, &controllers[controllerIndex].cs, cs);
					inCritSec = TRUE;

					if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = controllers[controllerIndex].channel), functionId)) == SUCCESS)
						rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, snapshotQueries[index].queryID);
				}
			}

			break;

		case TASK:
			if ((rtn = GetTaskIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int controllerIndex;

				if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, tasks[index].controllerID, &controllerIndex)) == SUCCESS)
				{
					startSerialTransaction(client, myMethodDesc, &controllers[controllerIndex].cs, cs);
					inCritSec = TRUE;

					if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = controllers[controllerIndex].channel), functionId)) == SUCCESS)
						rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, tasks[index].taskID);
				}
			}
			break;

		case MEDIATION:
			if ((rtn = GetMediationIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int taskIndex;

				if ((rtn = GetTaskIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, mediations[index].taskID, &taskIndex)) == SUCCESS)
				{
					int controllerIndex;

					if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, tasks[taskIndex].controllerID, &controllerIndex)) == SUCCESS)
					{
						startSerialTransaction(client, myMethodDesc, &controllers[controllerIndex].cs, cs);
						inCritSec = TRUE;

						if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = controllers[controllerIndex].channel), functionId)) == SUCCESS)
							rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, mediations[index].mediationID);
					}
				}
			}
			break;

		case DATABASE_QUERY:
			if ((rtn = GetDatabaseQueryIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int databaseConnectionIndex;

				if ((rtn = GetDatabaseConnectionIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, databaseQueries[index].databaseConnectionId, &databaseConnectionIndex)) == SUCCESS)
				{
					int controllerIndex;

					if (databaseConnections[databaseConnectionIndex].objectType == TEST_CONTROLLER)
					{
						if ((rtn = GetTestControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, databaseConnections[databaseConnectionIndex].objectId, &controllerIndex)) == SUCCESS)
						{
							startSerialTransaction(client, myMethodDesc, &testControllers[controllerIndex].cs, cs);
							inCritSec = TRUE;

							if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = testControllers[controllerIndex].channel), functionId)) == SUCCESS)
								rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, databaseQueries[index].realQueryId);
						}

					}
					else if (databaseConnections[databaseConnectionIndex].objectType == CONTROLLER)
					{
						if ((rtn = GetControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, databaseConnections[databaseConnectionIndex].objectId, &controllerIndex)) == SUCCESS)
						{
							startSerialTransaction(client, myMethodDesc, &controllers[controllerIndex].cs, cs);
							inCritSec = TRUE;

							if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = controllers[controllerIndex].channel), functionId)) == SUCCESS)
								rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, databaseQueries[index].realQueryId);

						}
					}
				}
			}
			break;

		case TELEGRAF_WRITER:
			if ((rtn = GetTelegrafWriterIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, objectId, &index)) == SUCCESS)
			{
				int testControllerIndex;

				if ((rtn = GetTestControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, telegrafWriters[index].testControllerID, &testControllerIndex)) == SUCCESS)
				{
					startSerialTransaction(client, myMethodDesc, &testControllers[testControllerIndex].cs, cs);
					inCritSec = TRUE;

					if ((rtn = SendShort(client, errId, errMsgLen, myMethodDesc, &(*channel = testControllers[testControllerIndex].channel), functionId)) == SUCCESS)
						rtn = SendInt(client, errId, errMsgLen, myMethodDesc, channel, telegrafWriters[index].telgrafWriterId);
				}
			}
			break;
	}

	if (rtn != SUCCESS && inCritSec)
		finishSerialTransaction(client, myMethodDesc, cs, FALSE);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

