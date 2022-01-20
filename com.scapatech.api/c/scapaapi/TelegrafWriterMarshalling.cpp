#include "scapaapi.hpp"

int GetTelegrafWriterIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index)
{
	int rtn = FAILURE;

	*index = 0;

	if (id > 0)
	{
		while (*index < telegrafWritersCount && telegrafWriters[*index].id != id)
			(*index)++;

		if (*index < telegrafWritersCount)
		{
			rtn = SUCCESS;

			if (log)
				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found %s%d at %ss[%d]", TELEGRAF_WRITER_PREFIX, id, TELEGRAF_WRITER_DESC, *index);
		}
		else
			rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %s%d not found in %ss[]", FAILURE_DESC, TELEGRAF_WRITER_PREFIX, id, TELEGRAF_WRITER_DESC) : FAILURE;
	}
	else
		rtn = log ? logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s - %d is not a valid %s id", FAILURE_DESC, id, TELEGRAF_WRITER_DESC) : FAILURE;

	return rtn;
}

void clearTelegrafWriter(TelegrafWriter* telegraf)
{
	telegraf->id = 0;
	telegraf->telgrafWriterId = 0;
	telegraf->testControllerID = 0;
}

int NewTelegrafWriter(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, int* index)
{
	int rtn = FAILURE;
	int id, tmp;
	TelegrafWriter* telegraf = NULL;

	*index = 0;

	while (*index < telegrafWritersCount && telegrafWriters[*index].id > 0)
		(*index)++;

	if (*index == telegrafWritersCount)
		telegrafWriters = (TelegrafWriter*)realloc(telegrafWriters, sizeof(TelegrafWriter) * (++telegrafWritersCount));

	telegraf = &telegrafWriters[*index];

	id = logger->NewID();
	while (GetTelegrafWriterIndexById(client, FALSE, errId, errMsgLen, methodDesc, id, &tmp) == SUCCESS)
		id = logger->NewID();

	clearTelegrafWriter(telegraf);

	telegraf->id = id;
	telegraf->testControllerID = testControllerId;

	logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created new %s '%s%d' at %ss[%d]", TELEGRAF_WRITER_DESC, TELEGRAF_WRITER_PREFIX, id, TELEGRAF_WRITER_DESC, *index);

	return SUCCESS;
}

int CreateTelegrafWriter(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, int testControllerId, int* writerId, char* config, int period)
{
	int rtn = FAILURE;
	int index = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, STC_TELEGRAF_WRITER__CREATE, "Period:[%d]", period);

	EnterCriticalSection(&telegrafWriterMngmntSerialiser);

	if ((rtn = GetTestControllerIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, testControllerId, &index)) == SUCCESS)
	{
		TestController tc = testControllers[index];
		
		if ((rtn = NewTelegrafWriter(client, errId, errMsgLen, myMethodDesc, testControllerId, &index)) == SUCCESS) // Create the ScapaAPI management object
		{
			TelegrafWriter* writer = &telegrafWriters[index];

			rtn = IntTransaction(NULL, errId, errMsgLen, NULL, TEST_CONTROLLER, testControllerId, STC_TELEGRAF_WRITER__CREATE, "RemoteTelegrafWriterId", (unsigned int*)&writer->telgrafWriterId, "ZI", TELEGRAF_CONFIG_DESC, config, PERIOD_DESC, period);
			
			if (rtn == SUCCESS)
				*writerId = writer->id;
			else
				clearTelegrafWriter(writer);
		}
	}

	LeaveCriticalSection(&telegrafWriterMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JCreateTelegrafWriter(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int testControllerId = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, STC_TELEGRAF_WRITER__CREATE, "");

	if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getTestControllerID", &testControllerId)) == SUCCESS)
	{
		char* config = NULL;

		if ((rtn = GetStringFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getConfig", &config)) == SUCCESS)
		{
			int period = 0;

			if ((rtn = GetIntFromJObject(&errId, &errMsgLen, myMethodDesc, env, caller, "getPeriod", &period)) == SUCCESS)
			{
				int writerId = 0;

				freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TEST_CONTROLLER, testControllerId, STC_TELEGRAF_WRITER__CREATE, "Period:[%d]", period);

				if ((rtn = CreateTelegrafWriter(NULL, &errId, &errMsgLen, myMethodDesc, testControllerId, &writerId, config, period)) == SUCCESS)
					rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, writerId);
			}
		}
		free(config);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);		// Throw a ScapaAPIException (if rtn is non-zero)

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int DestroyTelegrafWriter(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int writerId)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TELEGRAF_WRITER, writerId, STC_TELEGRAF_WRITER__DESTROY, "");

	EnterCriticalSection(&telegrafWriterMngmntSerialiser);

	if ((rtn = GetTelegrafWriterIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, writerId, &index)) == SUCCESS)
	{
		TelegrafWriter* writer = &telegrafWriters[index];

		rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, TELEGRAF_WRITER, writer->id, STC_TELEGRAF_WRITER__DESTROY, "");

		clearTelegrafWriter(writer);

		if (rtn == SUCCESS)
			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "Destroyed %s '%s%d' at %ss[%d]", TELEGRAF_WRITER_DESC, TELEGRAF_WRITER_PREFIX, writerId, TELEGRAF_WRITER_DESC, index);
	}

	LeaveCriticalSection(&telegrafWriterMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JDestroyTelegrafWriter(JNIEnv* env, jobject caller, char *methodDesc)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int writerID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TELEGRAF_WRITER, writerID, STC_TELEGRAF_WRITER__DESTROY, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &writerID)) == SUCCESS)
		if ((rtn = DestroyTelegrafWriter(NULL, &errId, &errMsgLen, myMethodDesc, writerID)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int ExcludeComponentFromTelegrafWriter(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int writerId, int componentId, BOOL exclude)
{
	int rtn = FAILURE;
	int index;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TELEGRAF_WRITER, writerId, exclude ? STC_TELEGRAF_WRITER__EXCLUDE_CMP : STC_TELEGRAF_WRITER__INCLUDE_CMP, "");

	EnterCriticalSection(&telegrafWriterMngmntSerialiser);

	if ((rtn = GetTelegrafWriterIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, writerId, &index)) == SUCCESS)
	{
		TelegrafWriter* writer = &telegrafWriters[index];

		int componentIndex;

		if ((rtn = GetTestComponentIndexById(client, TRUE, errId, errMsgLen, myMethodDesc, componentId, &componentIndex)) == SUCCESS)
		{
			TestComponent* component = &testComponents[componentIndex];

			rtn = VoidTransaction(client, errId, errMsgLen, myMethodDesc, TELEGRAF_WRITER, writer->id, exclude ? STC_TELEGRAF_WRITER__EXCLUDE_CMP : STC_TELEGRAF_WRITER__INCLUDE_CMP, "Z", TESTCOMPONENT_DESC, component->name);
		}

		if (rtn == SUCCESS)
			logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, myMethodDesc, "%s %s '%s%d' %s %s '%s%d'", exclude?"Excluded":"Included", TESTCOMPONENT_DESC, TEST_COMPONENT_PREFIX, componentId, exclude?"from":"in", TELEGRAF_WRITER_DESC, TELEGRAF_WRITER_PREFIX, writerId);
	}

	LeaveCriticalSection(&telegrafWriterMngmntSerialiser);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JExcludeComponentFromTelegrafWriter(JNIEnv* env, jobject caller, char *methodDesc, jint componentId, jboolean exclude)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	int writerID = 0;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, TELEGRAF_WRITER, writerID, exclude ? STC_TELEGRAF_WRITER__EXCLUDE_CMP : STC_TELEGRAF_WRITER__INCLUDE_CMP, "");

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &writerID)) == SUCCESS)
		if ((rtn = ExcludeComponentFromTelegrafWriter(NULL, &errId, &errMsgLen, myMethodDesc, writerID, componentId, exclude)) == SUCCESS)
			rtn = SetID(&errId, &errMsgLen, myMethodDesc, env, caller, 0);

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}
