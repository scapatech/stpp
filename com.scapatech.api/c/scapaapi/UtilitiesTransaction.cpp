#include "scapaapi.hpp"

// Accepts a methodDesc and a variable args list, and combines them into a single string that fully describes the method and its input arguments.
void DescribeArgs(JNIEnv* env, char* methodDesc, char* fmt, va_list args, char** newMethodDesc, int logArgMaxLen)
{
	char* argsDesc = NULL;
	int errId = 0, errMsgLen = 0;
	int argsCount = fmt == NULL ? 0 : strlen(fmt);	// The format string and variable args MUST match. The number of variable arguments should be double the format string length.
	int argsDescLen = 0;	// Keeps track of the string length of the args desc buffer.

	if (argsCount > 0)
	{
		char* argName = NULL;	// Temp storeage for current arg name
		int argDescLen = 0;		// Temp storeage for length of current arg's desc.

		// Start with the methodId (which must not be NULL)
		argsDesc = (char*)realloc(argsDesc, sizeof(char));
		memset(argsDesc, 0, 1);

		// Loop through the args list
		for (int i = 0; i < argsCount; i++)
		{
			argName = va_arg(args, char*);
			argDescLen = strlen(argName) + (i == 0 ? 3 : 4);	// Takes into account the name, colon, brackets and comma (if there is one), but not yet the value.

			//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Arg[%d]_STRING:[%s] - Len:[%d]", i, argName, argDescLen);

			switch (fmt[i])
			{
				case 'S':
				{
					short argVal = env == NULL ? va_arg(args, short) : (short)va_arg(args, jshort);

					argDescLen += 6;	// Max possible printed length of an unformatted short value is 6 chars (-32768).
					
					//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Arg[%d]_SHORT:[%s] - Value:[%d] - Len:[%d]", i, argName, argVal, argDescLen);

					argsDesc = (char*)realloc(argsDesc, sizeof(char) * (argsDescLen + argDescLen + 1));
					sprintf(argsDesc + (sizeof(char) * argsDescLen), "%s%s:[%d]\0", i == 0 ? "" : ",", argName, argVal);

					break;
				}
				case 'I':
				{
					int argVal = env == NULL ? va_arg(args, int) : (int)va_arg(args, jint);

					argDescLen += 11;	// Max possible printed length of an unformatted integer value is 11 chars (-2147483648).

					//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Arg[%d]_INT:[%s] - Value:[%d] - Len:[%d]", i, argName, argVal, argDescLen);

					argsDesc = (char*)realloc(argsDesc, sizeof(char) * (argsDescLen + argDescLen + 1));
					sprintf(argsDesc + (sizeof(char) * argsDescLen), "%s%s:[%d]\0", i == 0 ? "" : ",", argName, argVal);

					break;
				}
				case 'Z':
				{
					char* argVal = env == NULL ? va_arg(args, char*) : NULL;

					if (env == NULL || (Java2NativeString(&errId, &errMsgLen, methodDesc, env, va_arg(args, jstring), &argVal)) == SUCCESS)
					{
						int truncLim = logArgMaxLen;
						BOOL scrt = strcmp(argName, SECRET_DESC) == 0;

						if (argVal == NULL)
							argDescLen += strlen(NULL_DESC);
						else
						{
							if (scrt)
								argDescLen += strlen(SECRET_MASK);
							else
							{
								if (truncLim > 0)
								{
									int len = strlen(argVal);

									if (truncLim < 128)
										truncLim = 128;

									if (len > truncLim)
										sprintf(argVal + (sizeof(char) * (truncLim - 64)), "...truncated by %u characters for logging.\0", len - (truncLim - 64));
								}

								argDescLen += strlen(argVal);
							}
						}

						//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Arg[%d]_STRING:[%s] - Value:[%s] - Len:[%d]", i, argName, argVal, argDescLen);
						
						argsDesc = (char*)realloc(argsDesc, sizeof(char) * (argsDescLen + argDescLen + 1));
						
						sprintf(argsDesc + (sizeof(char) * argsDescLen), "%s%s:[%s]\0", i == 0 ? "" : ",", argName, argVal==NULL ? NULL_DESC : (scrt ? SECRET_MASK : argVal));
					}

					if (env != NULL && argVal != NULL)
						free(argVal);

					break;
				}
				case 'L':
				{
					long long argVal = env == NULL ? va_arg(args, long long) : (long long)va_arg(args, jlong);

					argDescLen += 20;	// Max possible printed length of an unformatted long long integer value is 20 chars (-9223372036854775808).

					//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Arg[%d]_LONG:[%s] - Value:[%lld] - Len:[%d]", i, argName, argVal, argDescLen);

					argsDesc = (char*)realloc(argsDesc, sizeof(char) * (argsDescLen + argDescLen + 1));
					sprintf(argsDesc + (sizeof(char) * argsDescLen), "%s%s:[%lld]\0", i == 0 ? "" : ",", argName, argVal);

					break;
				}
				case 'F':
				{
					float argVal = (float)va_arg(args, double);	// floats are automatically promoted to doubles in va_arg lists.

					argDescLen += 48;	// Max possible printed length of an unformatted float value is...I don't know - gonna use 48 for now.
					
					//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Arg[%d]_FLOAT:[%s] - Value:[%f] - Len:[%d]", i, argName, argVal, argDescLen);

					argsDesc = (char*)realloc(argsDesc, sizeof(char) * (argsDescLen + argDescLen + 1));
					sprintf(argsDesc + (sizeof(char) * argsDescLen), "%s%s:[%f]\0", i == 0 ? "" : ",", argName, argVal);

					break;
				}
			}

			argDescLen = strlen(argsDesc + (sizeof(char) * argsDescLen));
			argsDescLen += argDescLen;

			//logger->Log(NULL, LOG_LOG, 0, 0, &errId, &errMsgLen, methodDesc, "Args:[%s], Len:[%d]", argsDesc, argsDescLen);
		}
	}

	if (argsDescLen)
	{
		*newMethodDesc = (char*)realloc(*newMethodDesc, sizeof(char) * (strlen(methodDesc) + argsDescLen + 4));
		sprintf(*newMethodDesc, "%s(%s)\0", methodDesc, argsDesc);
	}
	else
	{
		*newMethodDesc = (char*)realloc(*newMethodDesc, sizeof(char) * (strlen(methodDesc) + 1));
		sprintf(*newMethodDesc, "%s\0", methodDesc);
	}
}

// Invokes a transaction (by sending its function code) and all its input arguments (which are in the supplied variable args list).
int TransactionInput(ScapaAPIClient* client, JNIEnv* env, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, SE_XChannel *channel, CRITICAL_SECTION **cs, char* fmt, va_list args)
{
	int rtn = FAILURE;

	if ((rtn = SendInstruction(client, errId, errMsgLen, methodDesc, objectType, objectId, functionId, channel, cs)) == SUCCESS)
	{
		int argsCount = fmt == NULL ? 0 : strlen(fmt);	// The format string and variable args MUST match. The number of variable arguments should be double the format string length.

		if (argsCount > 0)
		{
			char* argName;

			// Loop through the args list
			for (int i = 0; i < argsCount && rtn == SUCCESS; i++)
			{
				argName = va_arg(args, char*);

				switch (fmt[i])
				{
					case 'S':	// short
						rtn = SendShort(client, errId, errMsgLen, methodDesc, channel, env == NULL ? va_arg(args, short) : (short)va_arg(args, jshort));
						break;

					case 'I':	// integer
						rtn = SendInt(client, errId, errMsgLen, methodDesc, channel, env == NULL ? va_arg(args, int) : (int)va_arg(args, jint));
						break;

					case 'L':	// long
						rtn = SendLong(client, errId, errMsgLen, methodDesc, channel, env == NULL ? va_arg(args, long long) : (long long)va_arg(args, jlong));
						break;

					case 'F':	// float
						rtn = SendFloat(client, errId, errMsgLen, methodDesc, channel, (float)va_arg(args, double));	// Note: floats (and jfloats) are automatically promoted to doubles in va_arg lists.
						break;

					case 'Z':	// string
					{
						char* argVal = env == NULL ? va_arg(args, char*) : NULL;

						if (env == NULL || (rtn = Java2NativeString(errId, errMsgLen, methodDesc, env, va_arg(args, jstring), &argVal)) == SUCCESS)
						{
							BOOL enc = FALSE;
							
							if (strcmp(argName, SECRET_DESC) == 0)
							{
								unsigned int enCap = shCap(strlen(argVal));
								char* en = (char*)malloc(enCap);
								memset(en, 0, enCap);

								if (enc = ((rtn = shInIntrnl(methodDesc, SHINT_PROT, argVal, en, &enCap, errId, errMsgLen)) == SUCCESS))
									rtn = SendString(client, errId, errMsgLen, methodDesc, channel, en);

								free(en);
							}

							if (!enc)
								rtn = SendString(client, errId, errMsgLen, methodDesc, channel, argVal);
						}
						
						if (env != NULL)
							free(argVal);
						
						break;
					}
				}
			}

			if (rtn != SUCCESS)
				finishSerialTransaction(client, methodDesc, cs, FALSE);
		}
	}

	return rtn;
}

// Receives the error code from a transaction and logs the error message if necessary.
// Note: the input arguments described in the variable args list have already been sent. They're passed into this function purely for the purposes of logging.
int TransactionResult(ScapaAPIClient* client, JNIEnv* env, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char* fmt, va_list args)
{
	int rtn = FAILURE;
	unsigned int type = 0;

	if ((rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, &type)) == SUCCESS)
	{
		if (type > 0)
		{
			unsigned int len = 0;

			if ((rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, &len)) == SUCCESS)
			{
				char* methodDescWithArgs = NULL;

				DescribeArgs(env, methodDesc, fmt, args, &methodDescWithArgs, client ? client->logArgMaxLen : logger->GetLogArgMaxLen());

				if (len > 0)
				{
					char* errorMsg = (char*)malloc(sizeof(char) * (len + 1));
					memset(errorMsg, 0, len + 1);

					if (SE_XChannelRecv(channel, (void*)errorMsg, len) == SUCCESS)
						rtn = logger->Log(client, LOG_ERROR, 0, type, errId, errMsgLen, methodDescWithArgs, errorMsg);
					else
						rtn = logger->Log(client, LOG_ERROR, GetLastError(), ERRTYPE_CONNECTIVITY, errId, errMsgLen, methodDescWithArgs, "No further details available - SE_XChannelRecv failed while trying to receive error message");

					free(errorMsg);
				}
				else
					rtn = logger->Log(client, LOG_ERROR, 0, type, errId, errMsgLen, methodDescWithArgs, "No error message provided");

				free(methodDescWithArgs);
			}
		}
		else
			rtn = SUCCESS;
	}

	return rtn;
}

void startSerialTransaction(ScapaAPIClient *client, char* methodDesc, CRITICAL_SECTION *cs, CRITICAL_SECTION **pcs)
{
	int errId = 0, errMsgLen = 0;

	*pcs = cs;
	
	EnterCriticalSection(*pcs);

	logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, methodDesc, "Entered CritSec:[%p] (Network Transaction Started)", cs);
}

void finishSerialTransaction(ScapaAPIClient *client, char* methodDesc, CRITICAL_SECTION **cs, BOOL succeeded)
{
	int errId = 0, errMsgLen = 0;
		
	logger->Log(client, LOG_DEBUG, 0, 0, &errId, &errMsgLen, methodDesc, "Leaving CritSec:[%p] (Network Transaction %s)", *cs, succeeded?"Finished":"Failed");
		
	LeaveCriticalSection(*cs);
}

// Process the result of a transaction with no output.
int TransactionResultVoid(ScapaAPIClient *client, JNIEnv* env, int* errId, int* errMsgLen, char *methodDesc, SE_XChannel* channel, CRITICAL_SECTION** cs, char* fmt, va_list args)
{
	int rtn = TransactionResult(client, env, errId, errMsgLen, methodDesc, channel, fmt, args);

	finishSerialTransaction(client, methodDesc, cs, TRUE);

	if (rtn == SUCCESS && logger->GetLogLevel() >= LOG_INFO)
	{
		char* methodDescWithArgs = NULL;
		DescribeArgs(env, methodDesc, fmt, args, &methodDescWithArgs, client ? client->logArgMaxLen : logger->GetLogArgMaxLen());
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDescWithArgs, SUCCESS_DESC);
		free(methodDescWithArgs);
	}

	return rtn;
}

// Process the result of a transaction whose output is of type int.
int TransactionResultInt(ScapaAPIClient *client, JNIEnv* env, int* errId, int* errMsgLen, char *methodDesc, SE_XChannel* channel, CRITICAL_SECTION** cs, char* intDesc, unsigned int* val, char* fmt, va_list args)
{
	int rtn = FAILURE;

	if ((rtn = TransactionResult(client, env, errId, errMsgLen, methodDesc, channel, fmt, args)) == SUCCESS)
		rtn = RecvInt(client, errId, errMsgLen, methodDesc, channel, val);

	finishSerialTransaction(client, methodDesc, cs, TRUE);

	if (rtn == SUCCESS && logger->GetLogLevel() >= LOG_INFO)
	{
		char* methodDescWithArgs = NULL;
		DescribeArgs(env, methodDesc, fmt, args, &methodDescWithArgs, client ? client->logArgMaxLen : logger->GetLogArgMaxLen());
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDescWithArgs, "%s - %s:[%d]", SUCCESS_DESC, (intDesc && strlen(intDesc) ? intDesc : "Result"), *val);
		free(methodDescWithArgs);
	}

	return rtn;
}

// Process the result of a transaction whose output is of type long.
int TransactionResultLong(ScapaAPIClient *client, JNIEnv* env, int* errId, int* errMsgLen, char *methodDesc, SE_XChannel* channel, CRITICAL_SECTION** cs, char* longDesc, long long* val, char* fmt, va_list args)
{
	int rtn = FAILURE;

	if ((rtn = TransactionResult(client, env, errId, errMsgLen, methodDesc, channel, fmt, args)) == SUCCESS)
		rtn = RecvLong(client, errId, errMsgLen, methodDesc, channel, val);

	finishSerialTransaction(client, methodDesc, cs, TRUE);

	if (rtn == SUCCESS && logger->GetLogLevel() >= LOG_INFO)
	{
		char* methodDescWithArgs = NULL;
		DescribeArgs(env, methodDesc, fmt, args, &methodDescWithArgs, client ? client->logArgMaxLen : logger->GetLogArgMaxLen());
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDescWithArgs, "%s - %s:[%lld]", SUCCESS_DESC, (longDesc && strlen(longDesc) ? longDesc : "Result"), *val);
		free(methodDescWithArgs);
	}

	return rtn;
}

// Process the result of a transaction whose output is of type float.
int TransactionResultFloat(ScapaAPIClient *client, JNIEnv* env, int* errId, int* errMsgLen, char *methodDesc, SE_XChannel* channel, CRITICAL_SECTION** cs, char* floatDesc, float* val, char* fmt, va_list args)
{
	int rtn = FAILURE;

	if ((rtn = TransactionResult(client, env, errId, errMsgLen, methodDesc, channel, fmt, args)) == SUCCESS)
		rtn = RecvFloat(client, errId, errMsgLen, methodDesc, channel, val);

	finishSerialTransaction(client, methodDesc, cs, TRUE);

	if (rtn == SUCCESS && logger->GetLogLevel() >= LOG_INFO)
	{
		char* methodDescWithArgs = NULL;
		DescribeArgs(env, methodDesc, fmt, args, &methodDescWithArgs, client ? client->logArgMaxLen : logger->GetLogArgMaxLen());
		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDescWithArgs, "%s - %s:[%f]", SUCCESS_DESC, (floatDesc && strlen(floatDesc) ? floatDesc : "Result"), *val);
		free(methodDescWithArgs);
	}

	return rtn;
}

// Process the result of a transaction whose output is of type string.
int TransactionResultString(ScapaAPIClient *client, JNIEnv* env, int* errId, int* errMsgLen, char *methodDesc, SE_XChannel* channel, CRITICAL_SECTION** cs, char* str, unsigned int* strCapacity, BOOL logCapacityError, char* strDesc, char* fmt, va_list args)
{
	int rtn = FAILURE;

	if ((rtn = TransactionResult(client, env, errId, errMsgLen, methodDesc, channel, fmt, args)) == SUCCESS)
	{
		if (strDesc && strcmp(strDesc, SECRET_DESC) == 0)
		{
			char* enc = (char*)malloc(*strCapacity);
			memset(enc, 0, *strCapacity);

			if ((rtn = RecvString(client, errId, errMsgLen, methodDesc, channel, enc, strCapacity, logCapacityError)) == SUCCESS)
				rtn = shOutIntrnl(methodDesc, SHINT_PROT, enc, str, strCapacity, errId, errMsgLen);

			free(enc);
		}
		else
			rtn	= RecvString(client, errId, errMsgLen, methodDesc, channel, str, strCapacity, logCapacityError);
	}

	finishSerialTransaction(client, methodDesc, cs, TRUE);

	if (rtn == SUCCESS && logger->GetLogLevel() >= LOG_INFO)
	{
		char* methodDescWithArgs = NULL;
		int truncLim = client ? client->logArgMaxLen : logger->GetLogArgMaxLen();
		char* logStr = str;
		char* truncated = NULL;

		DescribeArgs(env, methodDesc, fmt, args, &methodDescWithArgs, truncLim);

		if (strDesc && strcmp(strDesc, SECRET_DESC) == 0)
			logStr = SECRET_MASK;
		else if (truncLim > 0)
		{
			size_t len = strlen(str);

			if (truncLim < 128)
				truncLim = 128;

			if (len > (size_t)truncLim)
			{
				truncated = (char*)malloc(sizeof(char) * truncLim);
				memcpy(truncated, str, sizeof(char) * (truncLim - 64));
				sprintf(truncated + (sizeof(char) * (truncLim - 64)), "...truncated by %u characters for logging.\0", len - (truncLim - 64));

				logStr = truncated;
			}
		}

		logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDescWithArgs, "%s - %s:[%s]", SUCCESS_DESC, (strDesc && strlen(strDesc) ? strDesc : "Result"), logStr);
		
		free(truncated);
		free(methodDescWithArgs);
	}

	return rtn;
}

// Below are the main common generic, variable-argument, transaction functions used by all Scapa API calls.
// There are 10 in total; 5 for native calls (1 for each of the transaction return types; void, int, float, long, and string), and a corresponding 5 for java calls.
// Whether invoked from java or native code these 'public' generic functions below invoke the same 'private' generic functions above.

int VoidTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* fmt, ...)
{
	int rtn = FAILURE;
	SE_XChannel channel;
	CRITICAL_SECTION *cs;
	va_list list;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	va_start(list, fmt);
	rtn = TransactionInput(client, NULL, errId, errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
	va_end(list);

	if (rtn == SUCCESS)
	{
		va_start(list, fmt);
		rtn = TransactionResultVoid(client, NULL, errId, errMsgLen, myMethodDesc, &channel, &cs, fmt, list);
		va_end(list);
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int JVoidTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* fmt, ...)
{
	int rtn = FAILURE;
	int objectId = 0;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &objectId)) == SUCCESS)
	{
		SE_XChannel channel;
		CRITICAL_SECTION *cs;
		va_list list;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);	// Recreate the methodDesc now that we know the objectId. 

		va_start(list, fmt);
		rtn = TransactionInput(NULL, env, &errId, &errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
		va_end(list);

		if (rtn == SUCCESS)
		{
			va_start(list, fmt);
			rtn = TransactionResultVoid(NULL, env, &errId, &errMsgLen, myMethodDesc, &channel, &cs, fmt, list);
			va_end(list);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int IntTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* intDesc, unsigned int* intVal, char* fmt, ...)
{
	int rtn = FAILURE;
	SE_XChannel channel;
	CRITICAL_SECTION *cs;
	va_list list;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	va_start(list, fmt);
	rtn = TransactionInput(client, NULL, errId, errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
	va_end(list);

	if (rtn == SUCCESS)
	{
		va_start(list, fmt);
		rtn = TransactionResultInt(client, NULL, errId, errMsgLen, myMethodDesc, &channel, &cs, intDesc, intVal, fmt, list);
		va_end(list);
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jint JIntTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, char* fmt, ...)
{
	int rtn = FAILURE;
	unsigned int valueOut = 0;
	int objectId = 0;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &objectId)) == SUCCESS)
	{
		SE_XChannel channel;
		CRITICAL_SECTION *cs;
		va_list list;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);	// Recreate the methodDesc now that we know the objectId. 

		va_start(list, fmt);
		rtn = TransactionInput(NULL, env, &errId, &errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
		va_end(list);

		if (rtn == SUCCESS)
		{
			va_start(list, fmt);
			rtn = TransactionResultInt(NULL, env, &errId, &errMsgLen, myMethodDesc, &channel, &cs, resultDesc, &valueOut, fmt, list);
			va_end(list);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jint)valueOut;
}

int StringTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char*strDesc, char* str, unsigned int* strCapacity, char* fmt, ...)
{
	int rtn = FAILURE;
	SE_XChannel channel;
	CRITICAL_SECTION *cs;
	va_list list;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	va_start(list, fmt);
	rtn = TransactionInput(client, NULL, errId, errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
	va_end(list);

	if (rtn == SUCCESS)
	{
		va_start(list, fmt);
		rtn = TransactionResultString(client, NULL, errId, errMsgLen, myMethodDesc, &channel, &cs, str, strCapacity, TRUE, strDesc, fmt, list);
		va_end(list);
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jstring JStringTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, unsigned int initialCapacity, char* fmt, ...)
{
	int rtn = FAILURE;
	jstring jResultString = NULL;
	int objectId = 0;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &objectId)) == SUCCESS)
	{
		SE_XChannel channel;
		CRITICAL_SECTION *cs;
		va_list list;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);	// Recreate the methodDesc now that we know the objectId. 

		va_start(list, fmt);
		rtn = TransactionInput(NULL, env, &errId, &errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
		va_end(list);

		if (rtn == SUCCESS)
		{
			unsigned int capacity = initialCapacity;
			char* outputStr = (char*)malloc(sizeof(char) * capacity);

			memset(outputStr, 0, capacity);

			va_start(list, fmt);
			rtn = TransactionResultString(NULL, env, &errId, &errMsgLen, myMethodDesc, &channel, &cs, outputStr, &capacity, FALSE, resultDesc, fmt, list);
			va_end(list);

			if (rtn == (int)ERRTYPE_CAPACITY)
			{
				// A Capacity error means we didn't supply enough capacity, so expand our buffer accordingly, and try the whole transaction again...

				outputStr = (char*)realloc(outputStr, sizeof(char) * capacity);
				memset(outputStr, 0, capacity);

				va_start(list, fmt);
				rtn = TransactionInput(NULL, env, &errId, &errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
				va_end(list);

				if (rtn == SUCCESS)
				{
					va_start(list, fmt);
					rtn = TransactionResultString(NULL, env, &errId, &errMsgLen, myMethodDesc, &channel, &cs, outputStr, &capacity, TRUE, resultDesc, fmt, list);
					va_end(list);
				}
			}

			if (rtn == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, outputStr, &jResultString);

			free(outputStr);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jResultString;
}

int LongTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* longDesc, long long* longVal, char* fmt, ...)
{
	int rtn = FAILURE;
	SE_XChannel channel;
	CRITICAL_SECTION *cs;
	va_list list;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	va_start(list, fmt);
	rtn = TransactionInput(client, NULL, errId, errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
	va_end(list);

	if (rtn == SUCCESS)
	{
		va_start(list, fmt);
		rtn = TransactionResultLong(client, NULL, errId, errMsgLen, myMethodDesc, &channel, &cs, longDesc, longVal, fmt, list);
		va_end(list);
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jlong JLongTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, char* fmt, ...)
{
	int rtn = FAILURE;
	long long valueOut = 0;
	int objectId = 0;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &objectId)) == SUCCESS)
	{
		SE_XChannel channel;
		CRITICAL_SECTION *cs;
		va_list list;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);	// Recreate the methodDesc now that we know the objectId. 

		va_start(list, fmt);
		rtn = TransactionInput(NULL, env, &errId, &errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
		va_end(list);

		if (rtn == SUCCESS)
		{
			va_start(list, fmt);
			rtn = TransactionResultLong(NULL, env, &errId, &errMsgLen, myMethodDesc, &channel, &cs, resultDesc, &valueOut, fmt, list);
			va_end(list);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jlong)valueOut;
}

int FloatTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* floatDesc, float* floatVal, char* fmt, ...)
{
	int rtn = FAILURE;
	SE_XChannel channel;
	CRITICAL_SECTION *cs;
	va_list list;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	va_start(list, fmt);
	rtn = TransactionInput(client, NULL, errId, errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
	va_end(list);

	if (rtn == SUCCESS)
	{
		va_start(list, fmt);
		rtn = TransactionResultFloat(client, NULL, errId, errMsgLen, myMethodDesc, &channel, &cs, floatDesc, floatVal, fmt, list);
		va_end(list);
	}

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

jfloat JFloatTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, char* fmt, ...)
{
	int rtn = FAILURE;
	float valueOut = 0;
	int objectId = 0;
	int errId = 0;
	int errMsgLen = 0;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);

	if ((rtn = GetID(&errId, &errMsgLen, myMethodDesc, env, caller, &objectId)) == SUCCESS)
	{
		SE_XChannel channel;
		CRITICAL_SECTION *cs;
		va_list list;

		freeMethod = constructMethodDesc(&myMethodDesc, methodDesc, objectType, objectId, functionId, NULL);	// Recreate the methodDesc now that we know the objectId. 

		va_start(list, fmt);
		rtn = TransactionInput(NULL, env, &errId, &errMsgLen, myMethodDesc, objectType, objectId, functionId, &channel, &cs, fmt, list);
		va_end(list);

		if (rtn == SUCCESS)
		{
			va_start(list, fmt);
			rtn = TransactionResultFloat(NULL, env, &errId, &errMsgLen, myMethodDesc, &channel, &cs, resultDesc, &valueOut, fmt, list);
			va_end(list);
		}
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return (jfloat)valueOut;
}
