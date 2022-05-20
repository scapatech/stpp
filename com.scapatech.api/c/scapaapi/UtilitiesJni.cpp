#include "scapaapi.hpp"

char* GetInstanceClassName(JNIEnv* env, jobject obj)
{
	char* result = NULL;
	jthrowable exc = NULL;
	jclass clazz = env->GetObjectClass(obj);

	if (!(exc = env->ExceptionOccurred()) && clazz)
	{
		jmethodID mid = env->GetMethodID(clazz, "getClass", "()Ljava/lang/Class;");

		if (!(exc = env->ExceptionOccurred()) && mid)
		{
			jobject clsObj = env->CallObjectMethod(obj, mid);

			if (!(exc = env->ExceptionOccurred()) && clsObj)
			{
				clazz = env->GetObjectClass(clsObj);

				if (!(exc = env->ExceptionOccurred()) && clazz)
				{
					mid = env->GetMethodID(clazz, "getName", "()Ljava/lang/String;");

					if (!(exc = env->ExceptionOccurred()) && mid)
					{
						jstring jName = (jstring)env->CallObjectMethod(clsObj, mid);

						if (!(exc = env->ExceptionOccurred()) && jName)
						{
							char* name = (char*)env->GetStringUTFChars(jName, 0);

							if (!(exc = env->ExceptionOccurred()) && name)
							{
								result = (char*)malloc(sizeof(char) * (strlen(name) + 1));
								sprintf(result, "%s\0", name);

								env->ReleaseStringUTFChars(jName, name);
								exc = env->ExceptionOccurred();
							}
						}
					}
				}
			}
		}
	}

	if (exc)
	{
		char msg[] = "Unknown (unexpected exception occured in GetInstanceClassName())";

		env->ExceptionDescribe();
		env->ExceptionClear();

		result = (char*)malloc(sizeof(char) * (strlen(msg) + 1));
		sprintf(result, "%s\0", msg);
	}

	return result;
}

char* GetStaticClassName(JNIEnv* env, jobject jobj)
{
	char* result = NULL;
	jthrowable exc = NULL;
	jclass clazz = env->GetObjectClass(jobj);

	if (!(exc = env->ExceptionOccurred()) && clazz)
	{
		jmethodID getName = env->GetMethodID (clazz, "getName", "()Ljava/lang/String;");

		if (!(exc = env->ExceptionOccurred()) && getName)
		{
			jstring jName = (jstring)env->CallObjectMethod(jobj, getName);

			if (!(exc = env->ExceptionOccurred()) && jName)
			{
				char* name = (char*)env->GetStringUTFChars(jName, 0);

				result = (char*)malloc(sizeof(char) * (strlen(name) + 1));
				sprintf(result, "%s\0", name);

				env->ReleaseStringUTFChars(jName, name);
				exc = env->ExceptionOccurred();
			}
		}
	}

	if (exc)
	{
		char msg[] = "Unknown (unexpected exception occured in GetStaticClassName())";

		env->ExceptionDescribe();
		env->ExceptionClear();

		result = (char*)malloc(sizeof(char) * (strlen(msg) + 1));
		sprintf(result, "%s\0", msg);
	}

	return result;
}

char* GetThrowableToString(JNIEnv* env, jthrowable throwable)
{
	char* result = NULL;
	jthrowable exc = NULL;
	jclass clazz = env->FindClass("java/lang/Throwable");

	if (!(exc = env->ExceptionOccurred()) && clazz)
	{
		jmethodID toString = env->GetMethodID(clazz, "toString", "()Ljava/lang/String;");

		if (!(exc = env->ExceptionOccurred()) && toString)
		{
			jstring js = (jstring)env->CallObjectMethod(throwable, toString);

			if (!(exc = env->ExceptionOccurred()) && js)
			{
				char* str = (char*)env->GetStringUTFChars(js, 0);

				result = (char*)malloc(sizeof(char) * (strlen(str) + 1));
				sprintf(result, "%s\0", str);

				env->ReleaseStringUTFChars(js, str);
				exc = env->ExceptionOccurred();
			}
		}
	}

	if (exc)
	{
		char msg[] = "Unknown (unexpected exception occured in GetThrowableToString())";

		env->ExceptionDescribe();
		env->ExceptionClear();

		result = (char*)malloc(sizeof(char) * (strlen(msg) + 1));
		sprintf(result, "%s\0", msg);
	}

	return result;
}


void LogInstanceClassName(char* methodDesc, char* classDesc, JNIEnv* env, jobject obj)
{
	int errId = 0;
	int errMsgLen = 0;

	char* name = GetInstanceClassName(env, obj);

	logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, methodDesc, "%s:[%s]", classDesc, name);

	free(name);
}

void LogStaticClassName(char* methodDesc, char* classDesc, JNIEnv* env, jobject jobj)
{
	int errId = 0;
	int errMsgLen = 0;

	char* name = GetStaticClassName(env, jobj);

	logger->Log(NULL, LOG_DEBUG, 0, 0, &errId, &errMsgLen, methodDesc, "%s:[%s] (Static)", classDesc, name);

	free(name);
}

int GetIntFromJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, int* value)
{
	int result = FAILURE;
	char signature [] = "()I";
	jmethodID mid;
	jthrowable exc = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(javaMethodName) + 16));
	
	sprintf(myMethodDesc, "%s - %s()\0", methodDesc, javaMethodName);
	
	*value = 0;

	mid = env->GetMethodID(env->GetObjectClass(object), javaMethodName, signature);

	if (!(exc = env->ExceptionOccurred()) && mid)
	{
		*value = env->CallIntMethod(object, mid);
		
		if (!(exc = env->ExceptionOccurred()))
			result = SUCCESS;
		else
			result = LogExceptionCallMethod(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);
	}
	else
		result = LogFailureGetMethodID(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);

	free(myMethodDesc);

	return result;
}

int SetIntOnJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, int value)
{
	int result = FAILURE;
	char signature[] = "(I)V";
	jmethodID mid;
	jthrowable exc = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(javaMethodName) + 32));

	sprintf(myMethodDesc, "%s - %s(%d)\0", methodDesc, javaMethodName, value);

	mid = env->GetMethodID(env->GetObjectClass(object), javaMethodName, signature);

	if (!(exc = env->ExceptionOccurred()) && mid)
	{
		env->CallVoidMethod(object, mid, value);

		if (!(exc = env->ExceptionOccurred()))
			result = SUCCESS;
		else
			result = LogExceptionCallMethod(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);
	}
	else
		result = LogFailureGetMethodID(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);

	free(myMethodDesc);

	return result;
}

int SetFloatOnJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, float value)
{
	int result = FAILURE;
	char signature[] = "(F)V";
	jmethodID mid;
	jthrowable exc = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(javaMethodName) + 32));

	sprintf(myMethodDesc, "%s - %s(%f)\0", methodDesc, javaMethodName, value);

	mid = env->GetMethodID(env->GetObjectClass(object), javaMethodName, signature);

	if (!(exc = env->ExceptionOccurred()) && mid)
	{
		env->CallVoidMethod(object, mid, value);

		if (!(exc = env->ExceptionOccurred()))
			result = SUCCESS;
		else
			result = LogExceptionCallMethod(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);
	}
	else
		result = LogFailureGetMethodID(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);

	free(myMethodDesc);

	return result;
}

int GetStringFromJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, char** value)
{
	int result = FAILURE;
	char signature [] = "()Ljava/lang/String;";
	jmethodID mid;
	jthrowable exc = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(javaMethodName) + 16));
	
	sprintf(myMethodDesc, "%s - %s()\0", methodDesc, javaMethodName);

	mid = env->GetMethodID(env->GetObjectClass(object), javaMethodName, signature);

	if (!(exc = env->ExceptionOccurred()) && mid)
	{
		jstring jValue = (jstring)env->CallObjectMethod(object, mid);

		if (!(exc = env->ExceptionOccurred()) && jValue)
			result = Java2NativeString(errId, errMsgLen, myMethodDesc, env, jValue, value);
		else
			result = LogExceptionCallMethod(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);
	}
	else
		result = LogFailureGetMethodID(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);

	free(myMethodDesc);

	return result;
}


int SetStringOnJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, char* value)
{
	int result = FAILURE;
	char signature[] = "(Ljava/lang/String;)V";
	jmethodID mid;
	jthrowable exc = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(javaMethodName) + strlen(value) + 16));

	sprintf(myMethodDesc, "%s - %s(\"%s\")\0", methodDesc, javaMethodName, value);

	mid = env->GetMethodID(env->GetObjectClass(object), javaMethodName, signature);

	if (!(exc = env->ExceptionOccurred()) && mid)
	{
		jstring jValue = env->NewStringUTF(value);

		if (!(exc = env->ExceptionOccurred()))
		{
			env->CallVoidMethod(object, mid, jValue);

			if (!(exc = env->ExceptionOccurred()))
				result = SUCCESS;
			else
				result = LogExceptionCallMethod(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);
		}
		else
			result = LogExceptionJNIFunction(errId, errMsgLen, myMethodDesc, env, "NewStringUTF", exc);
	}
	else
		result = LogFailureGetMethodID(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);

	free(myMethodDesc);

	return result;
}

int GetLongFromJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, long long* value)
{
	int result = FAILURE;
	char signature[] = "()J";
	jmethodID mid;
	jthrowable exc = NULL;
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(javaMethodName) + 16));

	sprintf(myMethodDesc, "%s - %s()\0", methodDesc, javaMethodName);

	*value = 0;

	mid = env->GetMethodID(env->GetObjectClass(object), javaMethodName, signature);

	if (!(exc = env->ExceptionOccurred()) && mid)
	{
		*value = env->CallLongMethod(object, mid);

		if (!(exc = env->ExceptionOccurred()))
			result = SUCCESS;
		else
			result = LogExceptionCallMethod(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);
	}
	else
		result = LogFailureGetMethodID(errId, errMsgLen, myMethodDesc, env, object, javaMethodName, signature, exc);

	free(myMethodDesc);

	return result;
}

int GetID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id)
{
	return GetIntFromJObject(errId, errMsgLen, methodDesc, env, object, "getID", id);
}

int SetID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int id)
{
	return SetIntOnJObject(errId, errMsgLen, methodDesc, env, object, "setID", id);
}

int GetControllerID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id)
{
	return GetIntFromJObject(errId, errMsgLen, methodDesc, env, object, "getControllerID", id);
}

int GetTestControllerID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id)
{
	return GetIntFromJObject(errId, errMsgLen, methodDesc, env, object, "getTestControllerID", id);
}

int GetTaskID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id)
{
	return GetIntFromJObject(errId, errMsgLen, methodDesc, env, object, "getTaskID", id);
}

int LogFailureGetMethodID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject caller, char* method, char* signature, jthrowable exc)
{
	int result = FAILURE;

	char* className = NULL;

	if (exc)
	{
		// We must clear the exception before calling any more JNI functions
		env->ExceptionDescribe();
		env->ExceptionClear();
	}

	className = GetInstanceClassName(env, caller);

	if (exc)
	{
		char* throwableString = GetThrowableToString(env, exc);

		result = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Method '%s%s' not found on supplied jobject:[%s] - Exception:[%s]", method, signature, className, throwableString);

		free(throwableString);
	}
	else
		result = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Method '%s%s' not found on supplied jobject:[%s]", method, signature, className);

	
	free(className);

	return result;
}

int LogExceptionCallMethod(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject caller, char* method, char* signature, jthrowable exc)
{
	int result = FAILURE;

	char* className = NULL;

	if (exc)
	{
		// We must clear the exception before calling any more JNI functions
		env->ExceptionDescribe();
		env->ExceptionClear();
	}

	className = GetInstanceClassName(env, caller);

	if (exc)
	{
		char* throwableString = GetThrowableToString(env, exc);

		result = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Unexpected exception calling '%s%s' on supplied jobject:[%s] - Exception:[%s]", method, signature, className, throwableString);

		free(throwableString);
	}
	else
		result = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Unexpected problem calling '%s%s' on supplied jobject:[%s] - No exception thrown, but result is null", method, signature, className);

	free(className);

	return result;
}

int LogExceptionJNIFunction(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, char* function, jthrowable exc)
{
	int result = FAILURE;

	if (exc)
	{
		char* throwableString = NULL;

		// We must clear the exception before calling any more JNI functions
		env->ExceptionDescribe();
		env->ExceptionClear();

		throwableString = GetThrowableToString(env, exc);

		result = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Unexpected exception on calling JNI function:[%s] - Exception:[%s]", function, throwableString);

		free(throwableString);
	}
	else
		result = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Unexpected problem on calling JNI function:[%s] - No exception thrown, but result is null", function);

	return result;
}

void ThrowException(char* methodDesc, JNIEnv* env, int errType, int errId, int errMsgLen)
{
	if (errType)
	{
		int tmpErrId = 0;
		int tmpErrMsgLen = 0;
		unsigned int capacity = errMsgLen + 1;

		jclass scapaJAPIExceptionClass;
		jmethodID constructor;
		jobject scapaJAPIException;
		
		jthrowable exc = NULL;

		char* msg = (char*)malloc(sizeof(char) * (capacity));

		memset(msg, 0, capacity);

		GetErrorMessageImpl(methodDesc, errId, msg, &capacity);

		scapaJAPIExceptionClass = env->FindClass("com/scapatech/japi/ScapaJapiException");
		
		if (!(exc = env->ExceptionOccurred()) && scapaJAPIExceptionClass)
		{
			constructor = env->GetMethodID(scapaJAPIExceptionClass, "<init>", "(ILjava/lang/String;)V");

			if (!(exc = env->ExceptionOccurred()) && constructor)
			{
				jstring jMsg = env->NewStringUTF(msg);

				if (!(exc = env->ExceptionOccurred()) && jMsg)
				{
					scapaJAPIException = env->NewObject(scapaJAPIExceptionClass, constructor, errType, jMsg);

					if (!(exc = env->ExceptionOccurred()) && scapaJAPIException)
					{
						env->Throw((jthrowable)scapaJAPIException);

						logger->Log(NULL, LOG_DEBUG, 0, 0, &tmpErrId, &tmpErrMsgLen, methodDesc, "Threw ScapaJapiException (Type:%d, Message:\"%s\")", errType, msg);
					}

					if (!exc)
						env->DeleteLocalRef(jMsg);
				}
			}
		}

		if (exc)
		{
			env->ExceptionDescribe();
			env->ExceptionClear();
		}

		free(msg);
	}
}

/*
int Java2NativeString(int *errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jstring j, char** pn)
{
	int result = SUCCESS;

	if (j)
	{
		jthrowable exc = NULL;

		*pn = (char*)env->GetStringUTFChars(j, 0);																// Use JNI to convert the java string to a native string.
						
		if ((exc = env->ExceptionOccurred()))																	// Always check for exceptions after each JNI function.
			result = LogExceptionJNIFunction(errId, errMsgLen, methodDesc, env, "GetStringUTFChars", exc);		// Handle any exception raised by GetStringUTFChars
	}

	return result;
}

int Native2JavaString(int *errId, int* errMsgLen, char* methodDesc, JNIEnv* env, char* n, jstring* pj)
{
	int result = SUCCESS;
	
	if (n)
	{
		jthrowable exc = NULL;

		*pj = env->NewStringUTF(n);

		if ((exc = env->ExceptionOccurred()))																	// Always check for exceptions after each JNI function.
			result = LogExceptionJNIFunction(errId, errMsgLen, methodDesc, env, "NewStringUTF", exc);			// Handle any exception raised by NewStringUTF
	}

	return result;
}
*/

// The above Java2NativeString and Native2JavaString functions have been replaced (Build 98) so that strings are passed through the ScapaAPI, UTF-8 encoded,
// as opposed to the Modified UTF-8 encoding we get from GetStringUTFChars and newStringUTF.

int Java2NativeString(int *errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jstring j, char** pn)
{
	int result = SUCCESS;

	if (j)
	{
		jthrowable exc = NULL;
		jclass stringClass = env->GetObjectClass(j);

		if (!(exc = env->ExceptionOccurred()) && stringClass)
		{
			jmethodID getBytesMethod = env->GetMethodID(stringClass, "getBytes", "(Ljava/lang/String;)[B");

			if (!(exc = env->ExceptionOccurred()) && getBytesMethod)
			{
				jstring charsetName = env->NewStringUTF("UTF-8");

				if (!(exc = env->ExceptionOccurred()) && charsetName)
				{
					jbyteArray stringJBytes = (jbyteArray)env->CallObjectMethod(j, getBytesMethod, charsetName);

					if (!(exc = env->ExceptionOccurred()) && stringJBytes)
					{
						jsize length = env->GetArrayLength(stringJBytes);

						if (!(exc = env->ExceptionOccurred()))
						{
							jbyte* pBytes = env->GetByteArrayElements(stringJBytes, NULL);

							if (!(exc = env->ExceptionOccurred()) && pBytes)
							{
								*pn = (char*)realloc(*pn, sizeof(char) * (length + 1));
								memset(*pn, '\0', length + 1);

								for (int i = 0; i < length; i++)
									sprintf(*pn + (sizeof(char) * i), "%c", pBytes[i]);

								env->ReleaseByteArrayElements(stringJBytes, pBytes, JNI_ABORT);
							}
						}
					}

					if (!exc)
						env->DeleteLocalRef(charsetName);
				}
			}
		}

		if (exc)
			result = LogExceptionJNIFunction(errId, errMsgLen, methodDesc, env, "Scapa_Java2NativeString", exc);
	}

	return result;
}

int Native2JavaString(int *errId, int* errMsgLen, char* methodDesc, JNIEnv* env, char* n, jstring* pj)
{
	int result = SUCCESS;

	if (n)
	{
		jthrowable exc = NULL;
		int len = strlen(n);
		jbyteArray bArray = env->NewByteArray(len);

		if (!(exc = env->ExceptionOccurred()) && bArray)
		{
			env->SetByteArrayRegion(bArray, 0, len, (const jbyte *)n);

			if (!(exc = env->ExceptionOccurred()))
			{
				jclass stringClass = env->FindClass("java/lang/String");

				if (!(exc = env->ExceptionOccurred()) && stringClass)
				{
					jmethodID stringConstructor = env->GetMethodID(stringClass, "<init>", "([BLjava/lang/String;)V");

					if (!(exc = env->ExceptionOccurred()) && stringClass)
					{
						jstring charsetName = env->NewStringUTF("UTF-8");

						if (!(exc = env->ExceptionOccurred()) && charsetName)
						{
							*pj = (jstring)env->NewObject(stringClass, stringConstructor, bArray, charsetName);

							if (!(exc = env->ExceptionOccurred()))
								env->DeleteLocalRef(charsetName);
						}
					}
				}
			}

			if (exc)
				result = LogExceptionJNIFunction(errId, errMsgLen, methodDesc, env, "Scapa_Native2JavaString", exc);
			
			env->DeleteLocalRef(bArray);
		}
	}

	return result;
}

