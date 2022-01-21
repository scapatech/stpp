
#include "MethodIdHolder.h"

#include <jni.h>

MethodIdHolder::MethodIdHolder( char * ky, jmethodID jm )
{
	key = ky;
	methodId = jm;
}
