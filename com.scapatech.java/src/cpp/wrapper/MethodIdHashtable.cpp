#include "MethodIdHashtable.h"
#include <jni.h>
#include <stdlib.h>
#include <string.h>

MethodIdHashtable::MethodIdHashtable()
{
}

MethodIdHashtable::~MethodIdHashtable()
{
	while ( methodIds.size() > 0 )
	{
		MethodIdHolder * mid = methodIds[ methodIds.size() - 1 ];
		delete mid;
		methodIds.pop_back();
	}
}


void		MethodIdHashtable::add( char * clazz, 
									char * function,
									char * signature,
									jmethodID methodId )
{

	char * key = (char *) malloc( strlen( clazz) + 
								  1 +
								  strlen( function ) +
								  1 +
								  strlen( signature ) +
								  1 );
	//
	// The key is comprised of the class name, function and signature, 
	// delineated by commas (which cannot appear otherwise)
	// 
	strcpy( key, clazz );
	strcat( key, "," );
	strcat( key, function );
	strcat( key, "," );
	strcat( key, signature );

	//
	// Check that this method id has not already been put in the vector
	//
	for ( int i=0; i<methodIds.size(); i++ )
	{
		if ( !strcmp( methodIds[ i ]->key, key ) )
		{
			printf( "A method ID with this key already exists" );
			free( key );
			return;
		}
	}

	//
	// Now create the methodIDHolder
	//
	MethodIdHolder * mih = new MethodIdHolder( key, methodId );
	methodIds.push_back( mih );
}

MethodIdHolder *	MethodIdHashtable::getMethodIdHolder( char * key )
{
	for ( int i=0; i<methodIds.size(); i++ )
	{
		if ( !strcmp( methodIds[ i ]->key, key ) )
		{
			return methodIds[ i ];
		}
	}

	return (MethodIdHolder *) NULL;
}

jmethodID	MethodIdHashtable::get( char * clazz,
									char * function,
									char * signature )
{
 	char * key = (char *) malloc( strlen( clazz) + 
								  1 +
								  strlen( function ) +
								  1 +
								  strlen( signature ) +
								  1 );
	//
	// The key is comprised of the class name, function and signature, 
	// delineated by commas (which cannot appear otherwise)
	// 
	strcpy( key, clazz );
	strcat( key, "," );
	strcat( key, function );
	strcat( key, "," );
	strcat( key, signature );

	//
	// getMethodIdHolder will either give us the correct MethodIdHolder pointer or
	// else a NULL
	//
	MethodIdHolder * holder = this->getMethodIdHolder( key );
	free( key );
	
	if ( holder == NULL )
	{
		return NULL;
	}
	return holder->methodId;
}
