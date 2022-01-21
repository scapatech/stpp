#ifndef __METHODIDHOLDER__

#define __METHODIDHOLDER__
#include <jni.h>

class MethodIdHolder
{
	public:
		char *	key;
		jmethodID	methodId;


		MethodIdHolder::MethodIdHolder( char * ky, jmethodID jm );
};

#endif