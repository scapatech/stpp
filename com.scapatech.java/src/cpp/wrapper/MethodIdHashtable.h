#ifndef __METHODIDHASHTABLE__

#define __METHODIDHASHTABLE__

#include <jni.h>
#include "MethodIdHolder.h"
#include <vector>

using namespace std;

class MethodIdHashtable
{
	private:
		vector< MethodIdHolder * > methodIds;	

	public:
		MethodIdHashtable::MethodIdHashtable();
		MethodIdHashtable::~MethodIdHashtable();

		void		MethodIdHashtable::add( char * clazz, 
											char * function,
											char * signature,
											jmethodID methodId );
		jmethodID	MethodIdHashtable::get( char * clazz,
											char * function,
											char * signature );
		MethodIdHolder *	MethodIdHashtable::getMethodIdHolder( char * key );

};

#endif