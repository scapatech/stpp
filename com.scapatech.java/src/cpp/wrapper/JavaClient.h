#ifndef __JAVACLIENT__
#define __JAVACLIENT__

#include <vector>
#include <jni.h>
#include "ArgList.h"
#include "SignatureAnalyser.h"
#include "MethodIdHashtable.h"

#pragma warning( disable:4786 )

using namespace std;

/**
 * The JavaClient class holds information used by a particular thread during a run
 * of a Java connector.  The main functions are
 *
 * Storing a pointer to the environment object
 * Containing a collection of jobjects created during the run.  These should be
 * group deleted at the end of the execute block, otherwise you'll get memory build
 * up as the run progress
 */
class JavaClient
{ 
	private:
		JNIEnv * env;
		std::vector<jobject>	objects; 
		std::vector<ArgList*>	argLists;
		std::vector<int>		ints;
		std::vector<jstring>	strings;
		int						memorySaving;
		int						failState;
		int						executeState;
		int						isJvmCreator;
		SignatureAnalyser *		signatureAnalyser;
		MethodIdHashtable *		methodIdHashtable;
		int						m_end_main_loop_on_first_fail;

	public:
		JavaClient::JavaClient();
		JavaClient::~JavaClient();

		void		JavaClient::addArgList( ArgList * argList );
		void		JavaClient::addObject( jobject job );
		void		JavaClient::addMethodId( char * clazz,
											 char * function,
											 char * signature,
											 jmethodID methodId );
		void		JavaClient::addString( jstring jstr );

		void		JavaClient::analyseSignature( char * signature );

		JNIEnv*		JavaClient::getEnv();
		int			JavaClient::getExecuteState();
		int			JavaClient::getFailState();
		jmethodID	JavaClient::getMethodId( char * clazz,	
									 char * function,
									 char * signature );
		vector<int> JavaClient::getSignatureItems();

		int			JavaClient::freeObjects();

		int			JavaClient::getJvmCreator();

		void		JavaClient::memorySavingOff();
		void		JavaClient::memorySavingOn();

		void		JavaClient::ping();

		void		JavaClient::setEnv( JNIEnv * je );
		void		JavaClient::setExecuteState( int es );
		void		JavaClient::setFailState( int num );
		void		JavaClient::setJvmCreator( int num );
		int			JavaClient::getEndState();
		void		JavaClient::setEndState(int state);
};

#endif // __JAVACLIENT__