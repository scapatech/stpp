#include "stdafx.h"
#include "jni.h"

char* GetThrowableToString(JNIEnv* env, jthrowable throwable)
{
	char* result = NULL;

	jclass clazz = env->FindClass("java/lang/Throwable");
	jthrowable exc = env->ExceptionOccurred();

	if (!exc && clazz)
	{
		jmethodID toString = env->GetMethodID(clazz, "toString", "()Ljava/lang/String;");
		exc = env->ExceptionOccurred();

		if (!exc && toString)
		{
			jstring js = (jstring)env->CallObjectMethod(throwable, toString);
			exc = env->ExceptionOccurred();

			if (!exc && js)
			{
				char* str = (char*)env->GetStringUTFChars(js, 0);
				int len = strlen(str);

				result = (char*)malloc(sizeof(char) * (len + 1));

				memcpy(result, str, sizeof(char) * len);
				memset(result + (sizeof(char) * len), 0, sizeof(char));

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

void throwBoostException(JNIEnv* env, jthrowable throwable, char* errMsg)
{
	if (throwable != NULL)
	{
		// We must clear the exception before calling any more JNI functions
		env->ExceptionDescribe();
		env->ExceptionClear();

		if (errMsg != NULL)
			free(errMsg);

		errMsg = GetThrowableToString(env, throwable);
	}

	if (errMsg != NULL)
	{
		jclass scapaBoostExceptionClass = env->FindClass("com/scapatech/utils/ScapaBoostException");
		jmethodID constructor = env->GetMethodID(scapaBoostExceptionClass, "<init>", "(Ljava/lang/String;)V");
		jstring jMsg = env->NewStringUTF(errMsg);
		jobject scapaBoostException = env->NewObject(scapaBoostExceptionClass, constructor, jMsg);

		free(errMsg);

		if (scapaBoostException)
			env->Throw((jthrowable)scapaBoostException);
	}

}