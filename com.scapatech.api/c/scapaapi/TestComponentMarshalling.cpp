#include "scapaapi.hpp"

int GetTestComponentIndexById(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < MAX_TEST_COMPONENTS && testComponents[*index].id != id)
			(*index)++;

		if (*index < MAX_TEST_COMPONENTS)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d ('%s') at %ss[%d]", TEST_COMPONENT_PREFIX, id, testComponents[*index].name, TESTCOMPONENT_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, TEST_COMPONENT_PREFIX, id, TESTCOMPONENT_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s connection id", id, FAILURE_DESC, TESTCOMPONENT_DESC) : FAILURE;

	return rtn;
}

int GetTestComponentIndexByName(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* componentName, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (testControllerId > 0)
	{
		if (componentName && strlen(componentName))
		{
			BOOL found = FALSE;

			// NB we're using both the component name and its (parent) testControllerId to match our Component
			while (!found && *index < MAX_TEST_COMPONENTS)
				if (!(found = testComponents[*index].testControllerID == testControllerId && testComponents[*index].name && strcmp(componentName, testComponents[*index].name) == 0))
					(*index)++;

			if (found)
			{
				rtn = SUCCESS;

				if (log)
					logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d ('%s'), by name, at %ss[%d]", TEST_COMPONENT_PREFIX, testComponents[*index].id, testComponents[*index].name, TESTCOMPONENT_DESC, *index);
			}
			else
			{
				rtn = FAILURE;

				if (log)
					logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "%s ('%s') not found in Components[]", TESTCOMPONENT_DESC, componentName);
			}
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s name cannot be %s", FAILURE_DESC, TESTCOMPONENT_DESC, componentName ? "empty" : "null") : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s connection id.", FAILURE_DESC, testControllerId, TESTCONTROLLER_DESC) : FAILURE;

	return rtn;
}

void clearTestComponentSlot(int index)
{
	testComponents[index].id = 0;
	testComponents[index].testControllerID = 0;
	testComponents[index].name = (char*)realloc(testComponents[index].name, sizeof(char));
	memset(testComponents[index].name, 0, 1);
}

int NewTestComponent(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* componentName, int* index)
{
	int rtn = FAILURE;

	// Find first empty slot
	*index = 0;
	while (*index < MAX_TEST_COMPONENTS && testComponents[*index].id > 0)
		(*index)++;

	if (*index < MAX_TEST_COMPONENTS)
	{
		int id, tmpIndex;

		id = logger->NewID();

		while (GetTestComponentIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmpIndex) == SUCCESS)
			id = logger->NewID();

		testComponents[*index].id = id;
		testComponents[*index].testControllerID = testControllerId;
		testComponents[*index].name = (char*)realloc(testComponents[*index].name, sizeof(char) * (strlen(componentName) + 1));
		sprintf(testComponents[*index].name, "%s\0", componentName);

		rtn = SUCCESS;

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' ('%s') at %ss[%d]", TESTCOMPONENT_DESC, TEST_COMPONENT_PREFIX, id, componentName, TESTCOMPONENT_DESC, *index);
	}
	else
	{
		*index = -1;
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - Exceeded max concurrent %s connections (%d)", FAILURE_DESC, TESTCOMPONENT_DESC, MAX_TEST_COMPONENTS);
	}

	return rtn;
}

