#include "repagent.hpp"

BOOL MetaFrameAgent::InitialiseScriptStatesVector(char* callingMethod, char* cmdList, char** errMsg)
{
	BOOL result = TRUE;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	int i = 0;
	int scriptListCount = 0;
	char* start = cmdList;
	char* delimiter = NULL;

	sprintf(methodDesc, "%s::InitialiseScriptStatesVector\0", callingMethod);

	while (start && strlen(start))
	{
		scriptListCount++;

		delimiter = strstr(start, SCAPA_CMDLIST_DELIM);

		start = delimiter ? delimiter + sizeof(char) : NULL;
	}

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "ScriptListCount:[%d]", scriptListCount);

	if (scriptListCount <= MAX_SCRIPTS)
	{
		for (i=0; i<scriptListCount; i++)
		{
			scriptStates[i] = 0;
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Script[%d] state value initialised to %d", i, scriptStates[i]);
		}
	}
	else
	{
		*errMsg = (char*)realloc(*errMsg, sizeof(char) * 128);
		sprintf(*errMsg, "Script list contains %d script commands which exceeds the currently supported maximum of %d.\0", scriptListCount, MAX_SCRIPTS);

		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "ScriptCmd:[%s] - %s", cmdList, *errMsg);

		result = FALSE;
	}


	/*
	scriptStatesVector = (int*)realloc(scriptStatesVector, sizeof(int) * scriptListCount);

	for (i=0; i<scriptListCount; i++)
	{
		*(scriptStatesVector + (sizeof(int) * i)) = 0;
		
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Script[%d] state value initialised to %d", i,  *(scriptStatesVector + (sizeof(int) * i)));
	}
	*/

	free(methodDesc);

	return result;
}

int MetaFrameAgent::GetScriptState(int scriptCmdIdx)
{
	return scriptStates[scriptCmdIdx];
}

void MetaFrameAgent::SetScriptState(char* callingMethod, int scriptCmdIdx, int state)
{
	char *methodDesc = NULL;
	int oldState = scriptStates[scriptCmdIdx];

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 48));
	sprintf(methodDesc, "%s::SetScriptState(Script:%d, State:%d)\0", callingMethod, scriptCmdIdx, state);

	if (state != oldState)
	{
		scriptStates[scriptCmdIdx] = state;
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "State variable changed from %d to %d", oldState, state);
	}
	else
		logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "State variable is already set to %d", oldState);

	free(methodDesc);
}

int MetaFrameAgent::GetScriptNamedStateInt(char* callingMethod, int scriptCmdIndex, char* stateName)
{
	char *methodDesc = NULL;
	NamedStatesInt* stateVector = &(scriptNamedStateInts[scriptCmdIndex]);
	int i=0;
	BOOL found = FALSE;
	int result = 0;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(stateName) + 64));
	sprintf(methodDesc, "%s::GetScriptNamedStateInt(Script:[%d], Named-State:[%s])\0", callingMethod, scriptCmdIndex, stateName);

	for (i=0; i<stateVector->count && !found; i++)
	{
		if ((found = strcmp((stateVector->names)[i], stateName) == 0))
		{
			result = (stateVector->values)[i];

			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "State variable found (at index %d). Returning value:[%d]", i, result);
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Searching for integer state variable...no match at index %d (%s)", i, (stateVector->names)[i]);
	}

	if (!found)
		logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "State variable not found. Returning default value:[%d]", result);

	free(methodDesc);

	return result;
}

void MetaFrameAgent::SetScriptNamedStateInt(char* callingMethod, int scriptCmdIdx, char* stateName, int stateValue)
{
	char *methodDesc = NULL;
	NamedStatesInt* stateVector = &(scriptNamedStateInts[scriptCmdIndex]);
	int i=0;
	BOOL found = FALSE;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(stateName) + 64));
	sprintf(methodDesc, "%s::SetScriptNamedStateInt(Script:[%d], Named-State:[%s], Value:[%d])\0", callingMethod, scriptCmdIndex, stateName, stateValue);

	for (i=0; i<stateVector->count && !found; i++)
	{
		if ((found = strcmp((stateVector->names)[i], stateName) == 0))
		{
			if ((stateVector->values)[i] != stateValue)
			{
				int oldValue = (stateVector->values)[i];
				
				(stateVector->values)[i] = stateValue;
				
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "State variable found (at index %d). Value changed from:[%d] to:[%d]", i, oldValue, (stateVector->values)[i]);
			}
			else
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "State variable found (at index %d). Value is already set to:[%d]", i, (stateVector->values)[i]);
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Searching for integer state variable...no match at index %d (%s)", i, (stateVector->names)[i]);
	}

	if (!found)
	{
		stateVector->count = i+1;

		// increase buffers
		stateVector->names = (char**)realloc(stateVector->names, sizeof(char*) * stateVector->count);
		stateVector->values = (int*)realloc(stateVector->values, sizeof(int) * stateVector->count);

		// store new named state name
		(stateVector->names)[i] = (char*)malloc(sizeof(char) * (strlen(stateName) + 1));
		sprintf((stateVector->names)[i], "%s\0", stateName);
		
		// store new named state value
		(stateVector->values)[i] = stateValue;

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Created new integer state variable (at index %d). Name[%s], Value[%d]", i, (stateVector->names)[i], (stateVector->values)[i]);
	}

	free(methodDesc);
}

int MetaFrameAgent::GetScriptNamedStateStr(char* callingMethod, int scriptCmdIndex, char* stateName, char** resultBuffer)
{
	char *methodDesc = NULL;
	NamedStatesStr* stateVector = &(scriptNamedStateStrs[scriptCmdIndex]);
	int i=0;
	BOOL found = FALSE;
	int result = 0;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(stateName) + 64));
	sprintf(methodDesc, "%s::GetScriptNamedStateStr(Script:[%d], Named-State:[%s])\0", callingMethod, scriptCmdIndex, stateName);

	for (i=0; i<stateVector->count && !found; i++)
	{
		if ((found = strcmp((stateVector->names)[i], stateName) == 0))
		{
			*resultBuffer = (char*)realloc(*resultBuffer, sizeof(char) * (strlen((stateVector->values)[i]) + 1));
			sprintf(*resultBuffer, "%s\0", (stateVector->values)[i]);

			logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "State variable found (at index %d). Returning value:[%s]", i, *resultBuffer);
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Searching for string state variable...no match at index %d (%s)", i, (stateVector->names)[i]);
	}

	if (!found)
		logger->Log(NULL, LOG_WARNING, 0, methodDesc, logData, "State variable not found - Returning default value:[<empty_string>]");

	free(methodDesc);

	return result;
}

void MetaFrameAgent::SetScriptNamedStateStr(char* callingMethod, int scriptCmdIdx, char* stateName, char* stateValue)
{
	char *methodDesc = NULL;
	NamedStatesStr* stateVector = &(scriptNamedStateStrs[scriptCmdIndex]);
	int i=0;
	BOOL found = FALSE;

	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(stateName) + strlen(stateValue) + 64));
	sprintf(methodDesc, "%s::SetScriptNamedStateStr(Script:[%d], Named-State:[%s], Value:[%s])\0", callingMethod, scriptCmdIndex, stateName, stateValue);

	for (i=0; i<stateVector->count && !found; i++)
	{
		if ((found = strcmp((stateVector->names)[i], stateName) == 0))
		{
			if (strcmp((stateVector->values)[i], stateValue))
			{
				char* oldVal = (char*)malloc(sizeof(char) * strlen((stateVector->values)[i]));
				sprintf(oldVal, "%s\0", (stateVector->values)[i]);

				(stateVector->values)[i] = (char*)realloc((stateVector->values)[i], sizeof(char) * (strlen(stateValue) + 1));
				sprintf((stateVector->values)[i], "%s\0", stateValue);

				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "State variable found (at index %d). Value changed from:[%s] to:[%s]", i, oldVal, (stateVector->values)[i]);

				free(oldVal);
			}
			else
				logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "State variable found (at index %d). Value is already set to:[%s]", i, (stateVector->values)[i]);
		}
		else
			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Searching for string state variable...no match at index %d (%s)", i, (stateVector->names)[i]);
	}

	if (!found)
	{
		stateVector->count = i+1;

		// increase buffers
		stateVector->names = (char**)realloc(stateVector->names, sizeof(char*) * stateVector->count);
		stateVector->values = (char**)realloc(stateVector->values, sizeof(char*) * stateVector->count);

		// store new named state name
		(stateVector->names)[i] = (char*)malloc(sizeof(char) * (strlen(stateName) + 1));
		sprintf((stateVector->names)[i], "%s\0", stateName);
		
		// store new named state value
		(stateVector->values)[i] = (char*)malloc(sizeof(char) * (strlen(stateValue) + 1));
		sprintf((stateVector->values)[i], "%s\0", stateValue);

		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, logData, "Created new string state variable (at index %d). Name[%s], Value[%s]", i, (stateVector->names)[i], (stateVector->values)[i]);
	}

	free(methodDesc);
}
