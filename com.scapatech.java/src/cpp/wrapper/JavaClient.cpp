#include <vector>
#include "JavaClient.h"
#include "ArgList.h"
#include "MethodIdHashtable.h"

#pragma warning( disable:4786 )

using namespace std;
 

JavaClient::JavaClient()
{
	env = 0;
	memorySaving = 0;
	failState = 0;
	executeState = 0;
	isJvmCreator = 0;
	signatureAnalyser = new SignatureAnalyser();
	methodIdHashtable = new MethodIdHashtable();
	m_end_main_loop_on_first_fail = 0;
}

JavaClient::~JavaClient()
{

	freeObjects();
	delete( signatureAnalyser );
	delete( methodIdHashtable );
}

void		JavaClient::analyseSignature( char * signature )
{
	signatureAnalyser->analyseSignature( signature );
}

vector<int> JavaClient::getSignatureItems()
{
	return signatureAnalyser->getItems();
}

void		JavaClient::addArgList( ArgList * argList )
{
	if ( memorySaving )
	{
		argLists.push_back( argList );
	}
}

void		JavaClient::addMethodId( char * clazz,
									 char * function,
									 char * signature,
									 jmethodID methodId )
{
	methodIdHashtable->add( clazz, function, signature, methodId );
}

void		JavaClient::addObject( jobject job )
{
	if ( memorySaving )
	{
 		objects.push_back( job );
	}
}

void		JavaClient::addString( jstring jstr )
{
	if ( memorySaving )
	{
		strings.push_back( jstr );
	}
}

int			JavaClient::freeObjects()
{
	if ( env == 0 )
	{
		return 1;
	}

	while ( objects.size() > 0 )
	{
		jobject  job = objects[ objects.size() - 1 ];
		env->DeleteGlobalRef( job );
		objects.pop_back();
	}

	while ( strings.size() > 0 )
	{
		jstring  jstr = strings[strings.size() - 1 ];
		env->ReleaseStringUTFChars( jstr, env->GetStringUTFChars( jstr, NULL ) );
		env->DeleteLocalRef( jstr );
		strings.pop_back();
	}

	while ( argLists.size() > 0 )
	{
		ArgList * argList = argLists[ argLists.size() - 1 ];
		argLists.pop_back();
		delete argList;
	}

	return 0;

}

/**
 * Get the thread's environment object
 */
JNIEnv *	JavaClient::getEnv()
{
	return env;
}

/**
 * Gets the current execute state (ie whether the task is currently in the
 * execute block
 */
int			JavaClient::getExecuteState()
{
	return executeState;
}

/**
 * Gets the current fail state of this run.  0 = no failure, 1 = failure
 */
int			JavaClient::getFailState()
{
	return failState;
}

int			JavaClient::getJvmCreator()
{
	return isJvmCreator;
}

jmethodID	JavaClient::getMethodId( char * clazz,	
									 char * function,
									 char * signature )
{
	return methodIdHashtable->get( clazz, function, signature );
}

void		JavaClient::memorySavingOff()
{
	memorySaving = 0;
}

void		JavaClient::memorySavingOn()
{
	memorySaving = 1;
}

void		JavaClient::ping()
{
	printf( "pingle pangle" );
}

/**
 * Set the environment object for the thread
 */
void		JavaClient::setEnv( JNIEnv * je )
{
	env = je;
}

/**
 * Sets the execute state (ie whether this is currently in the execute block.
 * Obviously, we're relying on the task getting this right, but this should
 * become automatic when Java-based Lassie generation takes place
 */
void		JavaClient::setExecuteState( int es )
{
	executeState = es;
}

/**
 * Sets the fail state of this run.  0 = no failure, 1 = failure
 *
 * @param num The new fail state
 */
void		JavaClient::setFailState( int num )
{
	failState = num;
}

void		JavaClient::setJvmCreator( int num )
{
	isJvmCreator = num;
}

int			JavaClient::getEndState()
{
	return (m_end_main_loop_on_first_fail);
}

void		JavaClient::setEndState(int state)
{
	m_end_main_loop_on_first_fail = state;
}