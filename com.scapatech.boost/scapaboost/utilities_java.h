#include "jni.h"

char* GetThrowableToString(JNIEnv* env, jthrowable throwable);

void throwBoostException(JNIEnv* env, jthrowable throwable, char* errMsg);