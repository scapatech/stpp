#include "JavaConnector.h"
#include <jni.h>
#include "PairValue.h"
#include "PropertyReader.h"
#include "SignatureAnalyser.h"
#include <vector>
#include <direct.h>

#define SE_STRING_CHARS(p)	((*(SE_STRING *)(p)).data)
#define __ARRAY_BYPASS__	

SE_XLibrary engineutils;
BOOL engineUtilsLoaded = FALSE;
SE_TRACE_HOST SE_TraceHost;

/**
 * The initialised variable is a global because there is only one per jvm
 */
BOOL initialised = FALSE;

static JavaVM * jvm = NULL;
static int JVM_CREATED = 0;
static int USER_COUNT = 0;
static int jvmCreationState = JVM_NOT_CREATED_YET;

HMODULE					m_jvm_lib;
CRITICAL_SECTION		m_critical_1;
typedef jint (WINAPI *JNI_CreateJavaVM_t)(JavaVM** pp_vm, void** pp_env, void* p_args);
JNI_CreateJavaVM_t		m_pf_create_jvm;

#ifdef LINUX

#define __declspec( dllexport )
#define __declspec(dllexport)
#define HANDLE void*

#endif

#ifdef WIN32
	
	BOOL APIENTRY DllMain(HANDLE	hModule,
						  DWORD		dwReason,
						  LPVOID	lpReserved)
	{
		switch(dwReason)
		{
			case (DLL_PROCESS_ATTACH):			
			{
				InitializeCriticalSection(&m_critical_1);
				break;
			}
		}

		return (TRUE);
	}
	
#endif

extern "C" SE_INT __declspec( dllexport ) SE_ComponentInitialiseProcedure( SE_HANDLE * handle, SE_INT method, SE_BYTE * special, SE_INT n_argument, SE_REFER * arguments )
{
	SE_XEnvironment runtimeDirectory;

	if (SE_XEnvironmentDir(&runtimeDirectory) != SE_XLIBRARY_ERROR)
	{
		if (runtimeDirectory.exists)
		{
			char *path = (char *)malloc(strlen(runtimeDirectory.string) + 48);

			sprintf(path, "%s\\runtime\\engineutils.dll", runtimeDirectory.string);

			if (SE_XLibraryCreate(&engineutils, path) != SE_XLIBRARY_ERROR)
				if (SE_XLibrarySymbol(&engineutils, "SE_TraceHost", (void**)&SE_TraceHost) != SE_XLIBRARY_ERROR)
					engineUtilsLoaded = TRUE;

			free(path);
		}
	}

	return SUCCESS;
}

extern "C" SE_INT __declspec( dllexport ) SE_ComponentFinaliseProcedure( SE_HANDLE * handle, SE_INT method, SE_BYTE * special, SE_INT n_argument, SE_REFER * arguments )
{
	return SUCCESS;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentExecuteProcedure( SE_HANDLE *handle,  
																	 SE_INT method,  
																	 SE_BYTE *special,  
																	 SE_INT n_argument,  
																	 SE_REFER *arguments )
{
	int sts;

	if ( jvmCreationState == JVM_CATASTROPHIC_FAILURE )
	{
		return PREVIOUS_FAILURE;
	}
	
	if (  ( method != PRINTBOOLEAN )
	   && ( method != PRINTBYTE )
	   && ( method != PRINTCHAR16 )
	   && ( method != PRINTDOUBLE )
	   && ( method != PRINTFLOAT )
	   && ( method != PRINTINT )
	   && ( method != PRINTLONG )
	   && ( method != PRINTSHORT )
	   && ( method != PRINTSTRING )
	   && ( method != STARTLOOP )
	   && ( method != STARTUP )
	   && ( method != __CREATECOMPLEX )	   
	   && (method != CLEANUP)	   
	   && (method != GARBAGECOLLECTION)
	   && (method != MEMORYSAVINGON)
	   && (method != MEMORYSAVINGOFF)
	   && (method != ENDMAINLOOPONFIRSTFAIL)	   
	   )
	{
		//
		// Argument 0 is SE_OPAQUE (Java client)
		//
		if ( arguments[ 0 ].type != SE_OPAQUE_T )
		{
			SE_Printf( handle, "execute - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
			return PREVIOUS_FAILURE;
		}
		
		JavaClient * pJC = *(JavaClient **) arguments[ 0 ].pvalue;
		if ( pJC->getFailState() )
		{			
			printf("JavaClient[0x%X]: Java connector fail state active. Scapa API [%d] will not be executed.\n",
				   pJC,
				   method);

			SE_Printf(handle,
					  "JavaClient[0x%X]: Java connector fail state active. Scapa API [%d] will not be executed.",
					  pJC,
					  method);

			return PREVIOUS_FAILURE;
		}
	}
	
	switch ( method )
	{
		case (CONVERT_JAVA_STRING_TO_STRING):
		{
			if(n_argument != 3)
			{
				SE_Printf(handle, "getXMLSignature(): Wrong number of arguments (expected 3 but got %d)\n", n_argument);
				return (ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING);
			}

			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "getXMLSignature(): Argument 0 should be SE_OPAQUE\n");
				return (ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING);
			}

			if(arguments[1].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "getXMLSignature(): Argument 1 should be SE_OPAQUE_T\n");
				return (ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING);
			}

			if(arguments[2].type != SE_STRING_T)
			{
				SE_Printf(handle, "getXMLSignature(): Argument 2 should be SE_STRING_T\n");
				return (ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING);
			}

			JavaClient* p_java_client = *(JavaClient**)arguments[0].pvalue;
			jstring* p_xml_string = (jstring*)arguments[1].pvalue;
			SE_STRING* p_signed_xml_string = (SE_STRING*)(arguments[2].pvalue);

			JNIEnv* p_jni_env = p_java_client->getEnv();

			jsize string_length = p_jni_env->GetStringUTFLength(*p_xml_string);
			
//printf("string_length[%d]\n", string_length);

			if((string_length+1) > (p_signed_xml_string->size-2))
			{
				SE_Printf(handle, "getXMLSignature(): Result XML string too small (size %d, required %d)\n", (p_signed_xml_string->size-2), string_length);
				return (ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING);
			}

			const char* p_utf_chars = p_jni_env->GetStringUTFChars(*p_xml_string, NULL);
			
//printf("p_utf_chars[%s]\n", p_utf_chars);

			if(p_utf_chars == NULL)
			{
				SE_Printf(handle, "getXMLSignature(): OutOfMemoryError. Can't get string UTF chars\n");
				return (ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING);
			}

			memcpy(p_signed_xml_string->data, p_utf_chars, string_length);
			p_signed_xml_string->data[string_length] = '\0';

//printf("p_signed_xml_string->data[%s]\n", p_signed_xml_string->data);

			p_jni_env->ReleaseStringUTFChars(*p_xml_string, p_utf_chars);

			sts = SUCCESS;
			break;
		}

		case GETBOOLEANARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getBooleanArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getBooleanArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getBooleanArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getBooleanArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_BYTE (boolean)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "getBooleanArrayElement - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANARRAYELEMENT;
			}
			
			jboolean * value = (jboolean *) arguments[ 3 ].pvalue;
			
			sts = getBooleanArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETBYTEARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getByteArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETBYTEARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getByteArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBYTEARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getByteArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBYTEARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getByteArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETBYTEARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_BYTE (byte)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "getByteArrayElement - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_GETBYTEARRAYELEMENT;
			}
			
			jbyte * value = (jbyte *) arguments[ 3 ].pvalue;
			
			sts = getByteArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETCHARARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getCharArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETCHARARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getCharArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETCHARARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getCharArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETCHARARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getCharArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETCHARARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_SHORT (char)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "getCharArrayElement - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_GETCHARARRAYELEMENT;
			}
			
			jchar * value = (jchar *) arguments[ 3 ].pvalue;
			
			sts = getCharArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETDOUBLEARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getDoubleArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getDoubleArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getDoubleArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getDoubleArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_DOUBLE (double)
			//
			if ( arguments[ 3 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "getDoubleArrayElement - argument 3 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEARRAYELEMENT;
			}
			
			jdouble * value = (jdouble *) arguments[ 3 ].pvalue;
			
			sts = getDoubleArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETFLOATARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getFloatArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETFLOATARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getFloatArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETFLOATARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getFloatArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETFLOATARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getFloatArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETFLOATARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_FLOAT (float)
			//
			if ( arguments[ 3 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "getFloatArrayElement - argument 3 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_GETFLOATARRAYELEMENT;
			}
			
			jfloat * value = (jfloat *) arguments[ 3 ].pvalue;
			
			sts = getFloatArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETINTARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getIntArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETINTARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getIntArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETINTARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getIntArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETINTARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getIntArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETINTARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_INT (int)
			//
			if ( arguments[ 3 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getIntArrayElement - argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETINTARRAYELEMENT;
			}
			
			jint * value = (jint *) arguments[ 3 ].pvalue;
			
			sts = getIntArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETLONGARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getLongArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETLONGARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getLongArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETLONGARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getLongArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETLONGARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getLongArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETLONGARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_LONG (long)
			//
			if ( arguments[ 3 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "getLongArrayElement - argument 3 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_GETLONGARRAYELEMENT;
			}
			
			jlong *value = (jlong *) arguments[ 3 ].pvalue;
			
			sts = getLongArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETOBJECTARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getObjectArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getObjectArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getObjectArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getObjectArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_OPAQUE (int)
			//
			if ( arguments[ 3 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getObjectArrayElement - argument 3 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTARRAYELEMENT;
			}
			
			jobject * value = (jobject*) arguments[ 3 ].pvalue;
			
			sts = getObjectArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case GETSHORTARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getShortArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSHORTARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getShortArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSHORTARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getShortArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSHORTARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getShortArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETSHORTARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_SHORT (short)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "getShortArrayElement - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_GETSHORTARRAYELEMENT;
			}
			
			jshort *value = (jshort *) arguments[ 3 ].pvalue;
			
			sts = getShortArrayElement( handle, pJavaClient, array, index, value );
			
			break;
		}
		
		case CREATEBOOLEANARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createBooleanArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEBOOLEANARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createBooleanArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEBOOLEANARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createBooleanArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATEBOOLEANARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (boolean array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createBooleanArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEBOOLEANARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createBooleanArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATEBYTEARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createByteArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEBYTEARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createByteArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEBYTEARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createByteArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATEBYTEARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (byte array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createByteArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEBYTEARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createByteArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATECHARARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createCharArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATECHARARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createCharArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATECHARARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createCharArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATECHARARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (char array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createCharArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATECHARARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createCharArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATEDOUBLEARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createDoubleArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEDOUBLEARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createDoubleArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEDOUBLEARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createDoubleArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATEDOUBLEARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (double array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createDoubleArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEDOUBLEARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createDoubleArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATEFLOATARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createFloatArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEFLOATARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createFloatArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEFLOATARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createFloatArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATEFLOATARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (float array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createFloatArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEFLOATARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createFloatArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATEINTARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createIntArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEINTARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createIntArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEINTARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createIntArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATEINTARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (int array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createIntArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEINTARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createIntArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATELONGARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createLongArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATELONGARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createLongArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATELONGARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createLongArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATELONGARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (long array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createLongArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATELONGARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createLongArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case CREATEOBJECTARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "createObjectArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECTARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createObjectArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECTARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createObjectArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECTARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Class name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "createObjectArray - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECTARRAY;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );

			
			//
			// Argument 3 is SE_OPAQUE (object array)
			//
			if ( arguments[ 3 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createObjectArray - argument 3 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECTARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 3 ].pvalue;
			
			sts = createObjectArray( handle, pJavaClient, length, className, created );
			
			break;
		}
		
		case CREATESHORTARRAY:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createShortArray - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATESHORTARRAY;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createShortArray - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATESHORTARRAY;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Array length)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "createShortArray - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CREATESHORTARRAY;
			}
			
			jint * length = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (short array)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createShortArray - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATESHORTARRAY;
			}
			
			jobject * created = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createShortArray( handle, pJavaClient, length, created );
			
			break;
		}
		
		case SETBOOLEANARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setBooleanArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setBooleanArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (boolean array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setBooleanArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setBooleanArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_BYTE (boolean)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "setBooleanArrayElement - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANARRAYELEMENT;
			}
			
			jboolean * newValue = (jboolean *) arguments[ 3 ].pvalue;
			
			sts = setBooleanArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETBYTEARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setByteArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETBYTEARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setByteArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBYTEARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (byte array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setByteArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBYTEARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setByteArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETBYTEARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_BYTE (byte)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "setByteArrayElement - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_SETBYTEARRAYELEMENT;
			}
			
			jbyte * newValue = (jbyte *) arguments[ 3 ].pvalue;
			
			sts = setByteArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETCHARARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setCharArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETCHARARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setCharArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETCHARARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (char array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setCharArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETCHARARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setCharArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETCHARARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_SHORT (char16)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "setCharArrayElement - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_SETCHARARRAYELEMENT;
			}
			
			jchar * newValue = (jchar *) arguments[ 3 ].pvalue;
			
			sts = setCharArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETDOUBLEARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setDoubleArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setDoubleArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (double array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setDoubleArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setDoubleArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_DOUBLE (double)
			//
			if ( arguments[ 3 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "setDoubleArrayElement - argument 3 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEARRAYELEMENT;
			}
			
			jdouble * newValue = (jdouble *) arguments[ 3 ].pvalue;
			
			sts = setDoubleArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETFLOATARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setFloatArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETFLOATARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setFloatArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETFLOATARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (float array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setFloatArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETFLOATARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setFloatArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETFLOATARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_FLOAT (float)
			//
			if ( arguments[ 3 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "setFloatArrayElement - argument 3 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_SETFLOATARRAYELEMENT;
			}
			
			jfloat * newValue = (jfloat *) arguments[ 3 ].pvalue;
			
			sts = setFloatArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETINTARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setIntArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETINTARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setIntArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETINTARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (int array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setIntArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETINTARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setIntArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETINTARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_INT (int)
			//
			if ( arguments[ 3 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setIntArrayElement - argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETINTARRAYELEMENT;
			}
			
			jint * newValue = (jint *) arguments[ 3 ].pvalue;
			
			sts = setIntArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETLONGARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setLongArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETLONGARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setLongArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETLONGARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (long array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setLongArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETLONGARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setLongArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETLONGARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_LONG (long)
			//
			if ( arguments[ 3 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "setLongArrayElement - argument 3 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_SETLONGARRAYELEMENT;
			}
			
			jlong *newValue = (jlong *) arguments[ 3 ].pvalue;
			
			sts = setLongArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETOBJECTARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setObjectArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setObjectArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (object array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setObjectArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setObjectArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_OPAQUE (jobject)
			//
			if ( arguments[ 3 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setObjectArrayElement - argument 3 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTARRAYELEMENT;
			}
			
			jobject * newValue = (jobject*) arguments[ 3 ].pvalue;
			
			sts = setObjectArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case SETSHORTARRAYELEMENT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setShortArrayElement - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSHORTARRAYELEMENT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setShortArrayElement - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSHORTARRAYELEMENT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (short array)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setShortArrayElement - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSHORTARRAYELEMENT;
			}
			
			jobject * array = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Array index)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setShortArrayElement - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETSHORTARRAYELEMENT;
			}
			
			jint * index = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Argument 3 is SE_SHORT (short)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "setShortArrayElement - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_SETSHORTARRAYELEMENT;
			}
			
			jshort *newValue = (jshort *) arguments[ 3 ].pvalue;
			
			sts = setShortArrayElement( handle, pJavaClient, array, index, newValue );
			
			break;
		}
		
		case CALLBOOLEANFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callBooleanFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLBOOLEANFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callBooleanFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLBOOLEANFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callBooleanFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLBOOLEANFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_BYTE (Return value)
			//
			if ( arguments[ 2 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "callBooleanFunction - argument 2 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_CALLBOOLEANFUNCTION;
			}
			
			jboolean * returnValue = (jboolean *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callBooleanFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callBooleanFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callBooleanFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callBooleanFunction( handle, 
									   pJavaClient, 
									   pCaller, 
									   returnValue, 
									   clazz, 
									   function, 
									   signature, 
									   n_argument, 
									   arguments );
			
			break;
		}
		
		case CALLBYTEFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callByteFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLBYTEFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callByteFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLBYTEFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callByteFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLBYTEFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_BYTE (Return value)
			//
			if ( arguments[ 2 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "callByteFunction - argument 2 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_CALLBYTEFUNCTION;
			}
			
			jbyte * returnValue = (jbyte *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callByteFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callByteFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callByteFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callByteFunction( handle, pJavaClient, pCaller, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLCHARFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callCharFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLCHARFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callCharFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLCHARFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callCharFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLCHARFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_SHORT (Return value)
			//
			if ( arguments[ 2 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "callCharFunction - argument 2 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_CALLCHARFUNCTION;
			}
			
			jchar * returnValue = (jchar *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callCharFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callCharFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callCharFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callCharFunction( handle, pJavaClient, pCaller, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLDOUBLEFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callDoubleFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLDOUBLEFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callDoubleFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLDOUBLEFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callDoubleFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLDOUBLEFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_DOUBLE (Return value)
			//
			if ( arguments[ 2 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "callDoubleFunction - argument 2 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_CALLDOUBLEFUNCTION;
			}
			
			jdouble * returnValue = (jdouble *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callDoubleFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callDoubleFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callDoubleFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callDoubleFunction( handle, 
									  pJavaClient, 
									  pCaller, 
									  returnValue, 
									  clazz, 
									  function, 
									  signature, 
									  n_argument, 
									  arguments );
			
			break;
		}
		
		case CALLFLOATFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callFloatFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLFLOATFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callFloatFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLFLOATFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callFloatFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLFLOATFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_FLOAT (Return value)
			//
			if ( arguments[ 2 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "callFloatFunction - argument 2 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_CALLFLOATFUNCTION;
			}
			
			jfloat * returnValue = (jfloat *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callFloatFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callFloatFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callFloatFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callFloatFunction( handle, 
									 pJavaClient, 
									 pCaller, 
									 returnValue, 
									 clazz, 
									 function, 
									 signature, 
									 n_argument, 
									 arguments );
			
			break;
		}
		
		case CALLINTFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callIntFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLINTFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callIntFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLINTFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callIntFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLINTFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_INT (Return value)
			//
			if ( arguments[ 2 ].type != SE_INT_T )
			{
				SE_Printf( handle, "callIntFunction - argument 2 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CALLINTFUNCTION;
			}
			
			jint * returnValue = (jint *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callIntFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callIntFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callIntFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callIntFunction( handle, 
								   pJavaClient, 
								   pCaller, 
								   returnValue, 
								   clazz, 
								   function, 
								   signature, 
								   n_argument, 
								   arguments );
			
			break;
		}
		
		case CALLLONGFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callLongFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLLONGFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callLongFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLLONGFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callLongFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLLONGFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_LONG (Return value)
			//
			if ( arguments[ 2 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "callLongFunction - argument 2 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_CALLLONGFUNCTION;
			}
			
			jlong *returnValue = (jlong *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callLongFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callLongFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callLongFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callLongFunction( handle, 
									pJavaClient, 
									pCaller, 
									returnValue, 
									clazz, 
									function, 
									signature, 
									n_argument, 
									arguments );
			
			break;
		}
		
		case CALLOBJECTFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callObjectFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLOBJECTFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callObjectFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLOBJECTFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callObjectFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLOBJECTFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_OPAQUE (Return value)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callObjectFunction - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLOBJECTFUNCTION;
			}
			
			jobject * returnValue = (jobject*) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callObjectFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callObjectFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callObjectFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callObjectFunction( handle, 
									  pJavaClient, 
									  pCaller, 
									  returnValue, 
									  clazz, 
									  function, 
									  signature, 
									  n_argument, 
									  arguments );
			
			break;
		}
		
		case CALLSHORTFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 6 )
			{
				SE_Printf( handle, "callShortFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSHORTFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callShortFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSHORTFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callShortFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSHORTFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_SHORT (Return value)
			//
			if ( arguments[ 2 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "callShortFunction - argument 2 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_CALLSHORTFUNCTION;
			}
			
			jshort *returnValue = (jshort *) arguments[ 2 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callShortFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callShortFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 5 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callShortFunction - argument 5 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 5 ].pvalue );
			
			sts = callShortFunction( handle, pJavaClient, pCaller, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICBOOLEANFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticBooleanFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICBOOLEANFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticBooleanFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICBOOLEANFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_BYTE (Return value)
			//
			if ( arguments[ 1 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "callStaticBooleanFunction - argument 1 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICBOOLEANFUNCTION;
			}
			
			jboolean * returnValue = (jboolean *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticBooleanFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticBooleanFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticBooleanFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticBooleanFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICBYTEFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticByteFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICBYTEFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticByteFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICBYTEFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_BYTE (Return value)
			//
			if ( arguments[ 1 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "callStaticByteFunction - argument 1 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICBYTEFUNCTION;
			}
			
			jbyte * returnValue = (jbyte *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticByteFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticByteFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticByteFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticByteFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICCHARFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticCharFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICCHARFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticCharFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICCHARFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_SHORT (Return value)
			//
			if ( arguments[ 1 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "callStaticCharFunction - argument 1 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICCHARFUNCTION;
			}
			
			jchar * returnValue = (jchar *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticCharFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticCharFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticCharFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticCharFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICDOUBLEFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticDoubleFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICDOUBLEFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticDoubleFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICDOUBLEFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_DOUBLE (Return value)
			//
			if ( arguments[ 1 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "callStaticDoubleFunction - argument 1 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICDOUBLEFUNCTION;
			}
			
			jdouble * returnValue = (jdouble *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticDoubleFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticDoubleFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticDoubleFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticDoubleFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICFLOATFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticFloatFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICFLOATFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticFloatFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICFLOATFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_FLOAT (Return value)
			//
			if ( arguments[ 1 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "callStaticFloatFunction - argument 1 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICFLOATFUNCTION;
			}
			
			jfloat * returnValue = (jfloat *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticFloatFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticFloatFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticFloatFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticFloatFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICINTFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticIntFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICINTFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticIntFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICINTFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_INT (Return value)
			//
			if ( arguments[ 1 ].type != SE_INT_T )
			{
				SE_Printf( handle, "callStaticIntFunction - argument 1 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICINTFUNCTION;
			}
			
			jint * returnValue = (jint *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticIntFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticIntFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticIntFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticIntFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICLONGFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticLongFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICLONGFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticLongFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICLONGFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_LONG (Return value)
			//
			if ( arguments[ 1 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "callStaticLongFunction - argument 1 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICLONGFUNCTION;
			}
			
			jlong *returnValue = (jlong *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticLongFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticLongFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticLongFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticLongFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICOBJECTFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticObjectFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICOBJECTFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticObjectFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICOBJECTFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Return value)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticObjectFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICOBJECTFUNCTION;
			}
			
			jobject * returnValue = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticObjectFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticObjectFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticObjectFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticObjectFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICSHORTFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callStaticShortFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICSHORTFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticShortFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICSHORTFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_SHORT (Return value)
			//
			if ( arguments[ 1 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "callStaticShortFunction - argument 1 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICSHORTFUNCTION;
			}
			
			jshort *returnValue = (jshort *) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticShortFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticShortFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticShortFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callStaticShortFunction( handle, pJavaClient, returnValue, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CALLSTATICVOIDFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 4 )
			{
				SE_Printf( handle, "callStaticVoidFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICVOIDFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callStaticVoidFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLSTATICVOIDFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticVoidFunction - argument 1 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );

			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticVoidFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callStaticVoidFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			sts = callStaticVoidFunction( handle, 
										  pJavaClient, 
										  clazz, 
										  function, 
										  signature, 
										  n_argument, 
										  arguments );
			
			break;
		}
		
		case CALLVOIDFUNCTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 5 )
			{
				SE_Printf( handle, "callVoidFunction - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CALLVOIDFUNCTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callVoidFunction - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLVOIDFUNCTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Calling object)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "callVoidFunction - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CALLVOIDFUNCTION;
			}
			
			jobject * pCaller = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Next argument is passed implicitly, and is the class name
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callVoidFunction - argument 2 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * clazz = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the function name
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callVoidFunction - argument 3 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * function = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Next argument is passed implicitly, and is the signature
			//
			if ( arguments[ 4 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "callVoidFunction - argument 4 should be SE_STRING_T  ([line %d])\n", __LINE__);
			}
			char * signature = (char*) SE_STRING_CHARS( arguments[ 4 ].pvalue );
			
			sts = callVoidFunction( handle, pJavaClient, pCaller, clazz, function, signature, n_argument, arguments );
			
			break;
		}
		
		case CLEANUP:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "cleanup - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CLEANUP;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "cleanup - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CLEANUP;
			}
			
			JavaClient * pJavaClient = (JavaClient *) arguments[ 0 ].pvalue;
			
			sts = cleanup( handle, pJavaClient );
			
			break;
		}
		
		case CREATEOBJECT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 3 )
			{
				SE_Printf( handle, "createObject - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createObject - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "createObject - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECT;
			}
			
			char * name = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_OPAQUE (Created object)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createObject - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATEOBJECT;
			}
			
			jobject * pCreated = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createObject( handle, pJavaClient, name, pCreated, n_argument, arguments );
			
			break;
		}
		
		case RESETOBJECT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 3 )
			{
				SE_Printf( handle, "resetObject - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_RESETOBJECT;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "resetObject - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_RESETOBJECT;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "resetObject - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_RESETOBJECT;
			}
			
			char * name = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_OPAQUE (Created object)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "resetObject - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_RESETOBJECT;
			}
			
			jobject * pReassigned = (jobject*) arguments[ 2 ].pvalue;
			
			sts = resetObject( handle, pJavaClient, name, pReassigned, n_argument, arguments );
			
			break;
		}
		
		case GETBOOLEANFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getBooleanField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getBooleanField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getBooleanField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getBooleanField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Return value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "getBooleanField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_GETBOOLEANFIELD;
			}
			
			jboolean * returnValue = (jboolean *) arguments[ 3 ].pvalue;
			
			sts = getBooleanField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICBOOLEANFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticBooleanField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBOOLEANFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticBooleanField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBOOLEANFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticBooleanField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBOOLEANFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticBooleanField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBOOLEANFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Return value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "getStaticBooleanField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBOOLEANFIELD;
			}
			
			jboolean * returnValue = (jboolean *) arguments[ 3 ].pvalue;
			
			sts = getStaticBooleanField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETBYTEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getByteField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETBYTEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getByteField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBYTEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getByteField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETBYTEFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getByteField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETBYTEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Return value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "getByteField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_GETBYTEFIELD;
			}
			
			jbyte * returnValue = (jbyte *) arguments[ 3 ].pvalue;
			
			sts = getByteField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICBYTEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticByteField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBYTEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticByteField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBYTEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticByteField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBYTEFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticByteField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBYTEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Return value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "getStaticByteField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICBYTEFIELD;
			}
			
			jbyte * returnValue = (jbyte *) arguments[ 3 ].pvalue;
			
			sts = getStaticByteField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETCHARFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getCharField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETCHARFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getCharField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETCHARFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getCharField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETCHARFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getCharField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETCHARFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Return value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "getCharField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_GETCHARFIELD;
			}
			
			jchar * returnValue = (jchar *) arguments[ 3 ].pvalue;
			
			sts = getCharField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICCHARFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticCharField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICCHARFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticCharField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICCHARFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticCharField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICCHARFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticCharField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICCHARFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Return value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "getStaticCharField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_GETSTATICCHARFIELD;
			}
			
			jchar * returnValue = (jchar *) arguments[ 3 ].pvalue;
			
			sts = getStaticCharField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETDOUBLEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getDoubleField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getDoubleField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getDoubleField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getDoubleField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_DOUBLE (Return value)
			//
			if ( arguments[ 3 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "getDoubleField - argument 3 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_GETDOUBLEFIELD;
			}
			
			jdouble * returnValue = (jdouble *) arguments[ 3 ].pvalue;
			
			sts = getDoubleField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICDOUBLEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticDoubleField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICDOUBLEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticDoubleField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICDOUBLEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticDoubleField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICDOUBLEFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticDoubleField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICDOUBLEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_DOUBLE (Return value)
			//
			if ( arguments[ 3 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "getStaticDoubleField - argument 3 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICDOUBLEFIELD;
			}
			
			jdouble * returnValue = (jdouble *) arguments[ 3 ].pvalue;
			
			sts = getStaticDoubleField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETFLOATFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getFloatField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETFLOATFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getFloatField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETFLOATFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getFloatField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETFLOATFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getFloatField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETFLOATFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_FLOAT (Return value)
			//
			if ( arguments[ 3 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "getFloatField - argument 3 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_GETFLOATFIELD;
			}
			
			jfloat * returnValue = (jfloat *) arguments[ 3 ].pvalue;
			
			sts = getFloatField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICFLOATFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticFloatField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICFLOATFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticFloatField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICFLOATFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticFloatField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICFLOATFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticFloatField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICFLOATFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_FLOAT (Return value)
			//
			if ( arguments[ 3 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "getStaticFloatField - argument 3 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_GETSTATICFLOATFIELD;
			}
			
			jfloat * returnValue = (jfloat *) arguments[ 3 ].pvalue;
			
			sts = getStaticFloatField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETINTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getIntField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETINTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getIntField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETINTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getIntField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETINTFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getIntField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETINTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_INT (Return value)
			//
			if ( arguments[ 3 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getIntField - argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETINTFIELD;
			}
			
			jint * returnValue = (jint *) arguments[ 3 ].pvalue;
			
			sts = getIntField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICINTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticIntField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICINTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticIntField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICINTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticIntField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICINTFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticIntField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICINTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_INT (Return value)
			//
			if ( arguments[ 3 ].type != SE_INT_T )
			{
				SE_Printf( handle, "getStaticIntField - argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_GETSTATICINTFIELD;
			}
			
			jint * returnValue = (jint *) arguments[ 3 ].pvalue;
			
			sts = getStaticIntField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETLONGFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getLongField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETLONGFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getLongField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETLONGFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getLongField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETLONGFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getLongField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETLONGFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_LONG (Return value)
			//
			if ( arguments[ 3 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "getLongField - argument 3 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_GETLONGFIELD;
			}
			
			jlong *returnValue = (jlong *) arguments[ 3 ].pvalue;
			
			sts = getLongField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICLONGFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticLongField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICLONGFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticLongField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICLONGFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticLongField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICLONGFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticLongField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICLONGFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_LONG (Return value)
			//
			if ( arguments[ 3 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "getStaticLongField - argument 3 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_GETSTATICLONGFIELD;
			}
			
			jlong *returnValue = (jlong *) arguments[ 3 ].pvalue;
			
			sts = getStaticLongField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case GETOBJECTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 5 )
			{
				SE_Printf( handle, "getObjectField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getObjectField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getObjectField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getObjectField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_STRING (Signature)
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getObjectField - argument 3 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTFIELD;
			}
			
			char * signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Argument 4 is SE_OPAQUE (Return value)
			//
			if ( arguments[ 4 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getObjectField - argument 4 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETOBJECTFIELD;
			}
			
			jobject * returnValue = (jobject*) arguments[ 4 ].pvalue;
			
			sts = getObjectField( handle, pJavaClient, pOwner, fieldName, signature, returnValue );
			
			break;
		}
		
		case GETSTATICOBJECTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 5 )
			{
				SE_Printf( handle, "getStaticObjectField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICOBJECTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticObjectField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICOBJECTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticObjectField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICOBJECTFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticObjectField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICOBJECTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_STRING (Signature)
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticObjectField - argument 3 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICOBJECTFIELD;
			}
			
			char * signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Argument 4 is SE_OPAQUE (Return value)
			//
			if ( arguments[ 4 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticObjectField - argument 4 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICOBJECTFIELD;
			}
			
			jobject * returnValue = (jobject*) arguments[ 4 ].pvalue;
			
			sts = getStaticObjectField( handle, pJavaClient, className, fieldName, signature, returnValue );
			
			break;
		}
		
		case GETSHORTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getShortField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSHORTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getShortField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSHORTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getShortField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSHORTFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getShortField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSHORTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Return value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "getShortField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_GETSHORTFIELD;
			}
			
			jshort *returnValue = (jshort *) arguments[ 3 ].pvalue;
			
			sts = getShortField( handle, pJavaClient, pOwner, fieldName, returnValue );
			
			break;
		}
		
		case GETSTATICSHORTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "getStaticShortField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GETSTATICSHORTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "getStaticShortField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GETSTATICSHORTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticShortField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICSHORTFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "getStaticShortField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_GETSTATICSHORTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Return value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "getStaticShortField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_GETSTATICSHORTFIELD;
			}
			
			jshort *returnValue = (jshort *) arguments[ 3 ].pvalue;
			
			sts = getStaticShortField( handle, pJavaClient, className, fieldName, returnValue );
			
			break;
		}
		
		case SETBOOLEANFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setBooleanField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setBooleanField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setBooleanField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setBooleanField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Set value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "setBooleanField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_SETBOOLEANFIELD;
			}
			
			jboolean * setValue = (jboolean *) arguments[ 3 ].pvalue;
			
			sts = setBooleanField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICBOOLEANFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticBooleanField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBOOLEANFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticBooleanField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBOOLEANFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticBooleanField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBOOLEANFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticBooleanField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBOOLEANFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Set value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "setStaticBooleanField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBOOLEANFIELD;
			}
			
			jboolean * setValue = (jboolean *) arguments[ 3 ].pvalue;
			
			sts = setStaticBooleanField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETBYTEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setByteField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETBYTEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setByteField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBYTEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setByteField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETBYTEFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setByteField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETBYTEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Set value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "setByteField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_SETBYTEFIELD;
			}
			
			jbyte * setValue = (jbyte *) arguments[ 3 ].pvalue;
			
			sts = setByteField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICBYTEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticByteField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBYTEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticByteField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBYTEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticByteField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBYTEFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticByteField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBYTEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_BYTE (Set value)
			//
			if ( arguments[ 3 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "setStaticByteField - argument 3 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICBYTEFIELD;
			}
			
			jbyte * setValue = (jbyte *) arguments[ 3 ].pvalue;
			
			sts = setStaticByteField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETCHARFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setCharField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETCHARFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setCharField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETCHARFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setCharField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETCHARFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setCharField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETCHARFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Set value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "setCharField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_SETCHARFIELD;
			}
			
			jchar * setValue = (jchar *) arguments[ 3 ].pvalue;
			
			sts = setCharField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICCHARFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticCharField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICCHARFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticCharField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICCHARFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticCharField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICCHARFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticCharField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICCHARFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Set value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "setStaticCharField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_SETSTATICCHARFIELD;
			}
			
			jchar * setValue = (jchar *) arguments[ 3 ].pvalue;
			
			sts = setStaticCharField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETDOUBLEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setDoubleField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setDoubleField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setDoubleField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setDoubleField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_DOUBLE (Set value)
			//
			if ( arguments[ 3 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "setDoubleField - argument 3 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_SETDOUBLEFIELD;
			}
			
			jdouble * setValue = (jdouble *) arguments[ 3 ].pvalue;
			
			sts = setDoubleField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICDOUBLEFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticDoubleField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICDOUBLEFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticDoubleField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICDOUBLEFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticDoubleField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICDOUBLEFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticDoubleField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICDOUBLEFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_DOUBLE (Set value)
			//
			if ( arguments[ 3 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "setStaticDoubleField - argument 3 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICDOUBLEFIELD;
			}
			
			jdouble * setValue = (jdouble *) arguments[ 3 ].pvalue;
			
			sts = setStaticDoubleField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETFLOATFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setFloatField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETFLOATFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setFloatField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETFLOATFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setFloatField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETFLOATFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setFloatField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETFLOATFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_FLOAT (Set value)
			//
			if ( arguments[ 3 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "setFloatField - argument 3 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_SETFLOATFIELD;
			}
			
			jfloat * setValue = (jfloat *) arguments[ 3 ].pvalue;
			
			sts = setFloatField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICFLOATFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticFloatField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICFLOATFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticFloatField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICFLOATFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticFloatField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICFLOATFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticFloatField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICFLOATFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_FLOAT (Set value)
			//
			if ( arguments[ 3 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "setStaticFloatField - argument 3 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_SETSTATICFLOATFIELD;
			}
			
			jfloat * setValue = (jfloat *) arguments[ 3 ].pvalue;
			
			sts = setStaticFloatField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETINTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setIntField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETINTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setIntField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETINTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setIntField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETINTFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setIntField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETINTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_INT (Set value)
			//
			if ( arguments[ 3 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setIntField - argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETINTFIELD;
			}
			
			jint * setValue = (jint *) arguments[ 3 ].pvalue;
			
			sts = setIntField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICINTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticIntField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICINTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticIntField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICINTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticIntField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICINTFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticIntField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICINTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_INT (Set value)
			//
			if ( arguments[ 3 ].type != SE_INT_T )
			{
				SE_Printf( handle, "setStaticIntField - argument 3 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_SETSTATICINTFIELD;
			}
			
			jint * setValue = (jint *) arguments[ 3 ].pvalue;
			
			sts = setStaticIntField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETLONGFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setLongField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETLONGFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setLongField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETLONGFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setLongField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETLONGFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setLongField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETLONGFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_LONG (Set value)
			//
			if ( arguments[ 3 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "setLongField - argument 3 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_SETLONGFIELD;
			}
			
			jlong *setValue = (jlong *) arguments[ 3 ].pvalue;
			
			sts = setLongField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICLONGFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticLongField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICLONGFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticLongField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICLONGFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticLongField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICLONGFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticLongField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICLONGFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_LONG (Set value)
			//
			if ( arguments[ 3 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "setStaticLongField - argument 3 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_SETSTATICLONGFIELD;
			}
			
			jlong *setValue = (jlong *) arguments[ 3 ].pvalue;
			
			sts = setStaticLongField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case SETOBJECTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 5 )
			{
				SE_Printf( handle, "setObjectField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setObjectField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setObjectField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setObjectField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_STRING (Signature)
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setObjectField - argument 3 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTFIELD;
			}
			
			char * signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Argument 4 is SE_OPAQUE (Set value)
			//
			if ( arguments[ 4 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setObjectField - argument 4 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETOBJECTFIELD;
			}
			
			jobject * setValue = (jobject*) arguments[ 4 ].pvalue;
			
			sts = setObjectField( handle, pJavaClient, pOwner, fieldName, signature, setValue );
			
			break;
		}
		
		case SETSTATICOBJECTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 5 )
			{
				SE_Printf( handle, "setStaticObjectField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICOBJECTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticObjectField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICOBJECTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticObjectField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICOBJECTFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticObjectField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICOBJECTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_STRING (Signature)
			//
			if ( arguments[ 3 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticObjectField - argument 3 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICOBJECTFIELD;
			}
			
			char * signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
			
			//
			// Argument 4 is SE_OPAQUE (Set value)
			//
			if ( arguments[ 4 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticObjectField - argument 4 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICOBJECTFIELD;
			}
			
			jobject * setValue = (jobject*) arguments[ 4 ].pvalue;
			
			sts = setStaticObjectField( handle, pJavaClient, className, fieldName, signature, setValue );
			
			break;
		}
		
		case SETSHORTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setShortField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSHORTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setShortField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSHORTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_OPAQUE (Owning class)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setShortField - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSHORTFIELD;
			}
			
			jobject * pOwner = (jobject*) arguments[ 1 ].pvalue;
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setShortField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSHORTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Set value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "setShortField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_SETSHORTFIELD;
			}
			
			jshort *setValue = (jshort *) arguments[ 3 ].pvalue;
			
			sts = setShortField( handle, pJavaClient, pOwner, fieldName, setValue );
			
			break;
		}
		
		case SETSTATICSHORTFIELD:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 4 )
			{
				SE_Printf( handle, "setStaticShortField - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_SETSTATICSHORTFIELD;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "setStaticShortField - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_SETSTATICSHORTFIELD;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (Class name)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticShortField - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICSHORTFIELD;
			}
			
			char * className = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_STRING (Field name)
			//
			if ( arguments[ 2 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "setStaticShortField - argument 2 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_SETSTATICSHORTFIELD;
			}
			
			char * fieldName = (char*) SE_STRING_CHARS( arguments[ 2 ].pvalue );
			
			//
			// Argument 3 is SE_SHORT (Set value)
			//
			if ( arguments[ 3 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "setStaticShortField - argument 3 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_SETSTATICSHORTFIELD;
			}
			
			jshort *setValue = (jshort *) arguments[ 3 ].pvalue;
			
			sts = setStaticShortField( handle, pJavaClient, className, fieldName, setValue );
			
			break;
		}
		
		case CREATESTRING:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 3 )
			{
				SE_Printf( handle, "createString - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_CREATESTRING;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createString - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATESTRING;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			//
			// Argument 1 is SE_STRING (String value)
			//
			if ( arguments[ 1 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "createString - argument 1 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_CREATESTRING;
			}
			
			char * name = (char*) SE_STRING_CHARS( arguments[ 1 ].pvalue );
			
			//
			// Argument 2 is SE_OPAQUE (Created java.lang.String)
			//
			if ( arguments[ 2 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "createString - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_CREATESTRING;
			}
			
			jobject * pCreated = (jobject*) arguments[ 2 ].pvalue;
			
			sts = createString( handle, pJavaClient, name, pCreated );
			
			break;
		}
		
		case GARBAGECOLLECTION:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "garbageCollection - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_GARBAGECOLLECTION;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "garbageCollection - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_GARBAGECOLLECTION;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			sts = garbageCollection( handle, pJavaClient );
			
			break;
		}
		
		case MEMORYSAVINGON:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "memorySavingOn - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_MEMORYSAVINGON;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "memorySavingOn - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_MEMORYSAVINGON;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			sts = memorySavingOn( handle, pJavaClient );
			
			break;
		}
		
		case MEMORYSAVINGOFF:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "memorySavingOff - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_MEMORYSAVINGOFF;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "memorySavingOff - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_MEMORYSAVINGOFF;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			sts = memorySavingOff( handle, pJavaClient );
			
			break;
		}
		
		case PRINTBOOLEAN:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printBoolean - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTBOOLEAN;
			}
			
			//
			// Argument 0 is SE_BYTE (boolean to be printed)
			//
			if ( arguments[ 0 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "printBoolean - argument 0 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_PRINTBOOLEAN;
			}
			
			jboolean * printee = (jboolean *) arguments[ 0 ].pvalue;
			
			sts = printBoolean( handle, printee );
			
			break;
		}
		
		case PRINTBYTE:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printByte - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTBYTE;
			}
			
			//
			// Argument 0 is SE_BYTE (byte to be printed)
			//
			if ( arguments[ 0 ].type != SE_BYTE_T )
			{
				SE_Printf( handle, "printByte - argument 0 should be SE_BYTE ([line %d])\n", __LINE__);
				return ERROR_PRINTBYTE;
			}
			
			jbyte * printee = (jbyte *) arguments[ 0 ].pvalue;
			
			sts = printByte( handle, printee );
			
			break;
		}
		
		case PRINTCHAR16:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printChar16 - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTCHAR16;
			}
			
			//
			// Argument 0 is SE_SHORT (char16 to be printed)
			//
			if ( arguments[ 0 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "printChar16 - argument 0 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_PRINTCHAR16;
			}
			
			jchar * printee = (jchar *) arguments[ 0 ].pvalue;
			
			sts = printChar16( handle, printee );
			
			break;
		}
		
		case PRINTDOUBLE:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printDouble - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTDOUBLE;
			}
			
			//
			// Argument 0 is SE_DOUBLE (double to be printed)
			//
			if ( arguments[ 0 ].type != SE_DOUBLE_T )
			{
				SE_Printf( handle, "printDouble - argument 0 should be SE_DOUBLE ([line %d])\n", __LINE__);
				return ERROR_PRINTDOUBLE;
			}
			
			jdouble * printee = (jdouble *) arguments[ 0 ].pvalue;
			
			sts = printDouble( handle, printee );
			
			break;
		}
		
		case PRINTFLOAT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printFloat - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTFLOAT;
			}
			
			//
			// Argument 0 is SE_FLOAT (float to be printed)
			//
			if ( arguments[ 0 ].type != SE_FLOAT_T )
			{
				SE_Printf( handle, "printFloat - argument 0 should be SE_FLOAT ([line %d])\n", __LINE__);
				return ERROR_PRINTFLOAT;
			}
			
			jfloat * printee = (jfloat *) arguments[ 0 ].pvalue;
			
			sts = printFloat( handle, printee );
			
			break;
		}
		
		case PRINTINT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printInt - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTINT;
			}
			
			//
			// Argument 0 is SE_INT (int to be printed)
			//
			if ( arguments[ 0 ].type != SE_INT_T )
			{
				SE_Printf( handle, "printInt - argument 0 should be SE_INT ([line %d])\n", __LINE__);
				return ERROR_PRINTINT;
			}
			
			jint * printee = (jint *) arguments[ 0 ].pvalue;
			
			sts = printInt( handle, printee );
			
			break;
		}
		
		case PRINTLONG:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printLong - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTLONG;
			}
			
			//
			// Argument 0 is SE_LONG (long to be printed)
			//
			if ( arguments[ 0 ].type != SE_LONG_T )
			{
				SE_Printf( handle, "printLong - argument 0 should be SE_LONG ([line %d])\n", __LINE__);
				return ERROR_PRINTLONG;
			}
			
			jlong *printee = (jlong *) arguments[ 0 ].pvalue;
			
			sts = printLong( handle, printee );
			
			break;
		}
		
		case PRINTSHORT:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printShort - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTSHORT;
			}
			
			//
			// Argument 0 is SE_SHORT (short to be printed)
			//
			if ( arguments[ 0 ].type != SE_SHORT_T )
			{
				SE_Printf( handle, "printShort - argument 0 should be SE_SHORT ([line %d])\n", __LINE__);
				return ERROR_PRINTSHORT;
			}
			
			jshort *printee = (jshort *) arguments[ 0 ].pvalue;
			
			sts = printShort( handle, printee );
			
			break;
		}
		
		case PRINTSTRING:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "printString - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_PRINTSTRING;
			}
			
			//
			// Argument 0 is SE_STRING (Text)
			//
			if ( arguments[ 0 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "printString - argument 0 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR_PRINTSTRING;
			}
			
			char * text = (char*) SE_STRING_CHARS( arguments[ 0 ].pvalue );
			
			sts = printString( handle, text );
			
			break;
		}
		
		case STARTLOOP:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "startLoop - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_STARTLOOP;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "startLoop - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_STARTLOOP;
			}
			
			JavaClient * pJavaClient = *(JavaClient **) arguments[ 0 ].pvalue;
			
			sts = startLoop( handle, pJavaClient );
			
			break;
		}
		

		case STARTUP:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument != 1 )
			{
				SE_Printf( handle, "startup - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR_STARTUP;
			}
			
			//
			// Argument 0 is SE_OPAQUE (Java client)
			//
			if ( arguments[ 0 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "startup - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR_STARTUP;
			}
			
			JavaClient ** ppJavaClient = (JavaClient **) arguments[ 0 ].pvalue;

			if (engineUtilsLoaded)
				SE_TraceHost(handle);
			
			sts = startup( handle, ppJavaClient );
			
			break;
		}
		
		case __CREATECOMPLEX:
		{
			//
			// Check the number of arguments is correct
			//
			if ( n_argument < 2 )
			{
				SE_Printf( handle, "__createComplex - wrong number of arguments ([line %d])\n", __LINE__);
				return ERROR___CREATECOMPLEX;
			}
			
			//
			// Argument 0 is SE_STRING (Function name)
			//
			if ( arguments[ 0 ].type != SE_STRING_T )
			{
				SE_Printf( handle, "__createComplex - argument 0 should be SE_STRING ([line %d])\n", __LINE__);
				return ERROR___CREATECOMPLEX;
			}
			
			char * objectName = (char*) SE_STRING_CHARS( arguments[ 0 ].pvalue );
			
			//
			// Argument 1 is SE_OPAQUE (Created jobject)
			//
			if ( arguments[ 1 ].type != SE_OPAQUE_T )
			{
				SE_Printf( handle, "__createComplex - argument 1 should be SE_OPAQUE ([line %d])\n", __LINE__);
				return ERROR___CREATECOMPLEX;
			}
			
			jobject * pCreated = (jobject*) arguments[ 1 ].pvalue;
			
			sts = __createComplex( handle, objectName, pCreated, n_argument, arguments );
			
			break;
		}

		case ENDMAINLOOPONFIRSTFAIL:
		{
			JavaClient*		p_java_client = NULL;
			jboolean*		p_booly = NULL;

			if(n_argument < 2)
			{
				SE_Printf(handle,
						  "endMainLoopOnFirstFail - wrong number of arguments ([line %d])\n",
						  __LINE__);
				return (ERROR_ENDMAINLOOPONFIRSTFAIL);
			}
			
			if(arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle,
						  "endMainLoopOnFirstFail - argument 0 should be SE_OPAQUE ([line %d])\n",
						  __LINE__);
				return (ERROR_ENDMAINLOOPONFIRSTFAIL);
			}

			if(arguments[1].type != SE_BYTE_T)
			{
				SE_Printf(handle,
						  "endMainLoopOnFirstFail - argument 1 should be SE_BYTE ([line %d])\n",
						  __LINE__);
				return (ERROR_ENDMAINLOOPONFIRSTFAIL);
			}

			p_java_client = *(JavaClient**)arguments[0].pvalue;
			p_booly = (jboolean*)arguments[1].pvalue;
			sts = endMainLoopOnFirstFail(handle,
										 p_java_client,
										 p_booly);
			break;
		}
		
		default:
		{
			SE_Printf( handle, "execute() error - no function found with id of %d ", method);
			return ERROR_NO_FUNCTION_FOUND;
		}
	}
	if ( ( sts != SUCCESS ) && ( method != STARTUP ) )
	{
		//
		// Argument 0 is SE_OPAQUE (Java client)
		//
		if ( arguments[ 0 ].type != SE_OPAQUE_T )
		{
			SE_Printf( handle, "execute - argument 0 should be SE_OPAQUE ([line %d])\n", __LINE__);
			return PREVIOUS_FAILURE;
		}
		
		JavaClient * pJC = *(JavaClient **) arguments[ 0 ].pvalue;

		if((*pJC).getEndState() == 1)
		{
			pJC->setFailState( 1 );
		}
	}
	
	return sts;
}

//
// Beginning of standard java functions
//

/** 
 * Gets an element from a boolean array. This function calls the java function
 * ArrayManipulator.getBooleanArrayElement
 *
 * No checking is performed to see if this is of the correct array type
 *
 * @param handle		A Scapa engine handle
 * @param pJavaClient	Pointer to a JavaClient object
 * @param array			A boolean array (expected to be jbooleanArray)
 * @param index			Index in the array
 * @param value			The returned boolean
 * @return				SUCCESS if successful, ERROR_GETBOOLEANARRAYELEMENT otherwise
 */
int getBooleanArrayElement( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jobject * array,
							jint * index,
							jboolean * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getBooleanArrayElement";
	char * signature = "([ZI)Z";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETBOOLEANARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETBOOLEANARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETBOOLEANARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETBOOLEANARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//		
	*value = env->CallStaticBooleanMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETBOOLEANARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

/** 
 * Gets an element from a byte array. This function calls the java function
 * ArrayManipulator.getByteArrayElement
 *
 * No checking is performed to see if this is of the correct array type
 *
 * @param handle		A Scapa engine handle
 * @param pJavaClient	Pointer to a JavaClient object
 * @param array			A byte array (expected to be jbyteArray)
 * @param index			Index in the array
 * @param value			The returned byte
 * @return				SUCCESS if successful, ERROR_GETBYTEARRAYELEMENT otherwise
 */
int getByteArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jbyte * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getByteArrayElement";
	char * signature = "([BI)B";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETBYTEARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETBYTEARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETBYTEARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETBYTEARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//		
	*value = env->CallStaticByteMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETBYTEARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

/** 
 * Gets an element from a char array. This function calls the java function
 * ArrayManipulator.getCharArrayElement
 *
 * No checking is performed to see if this is of the correct array type
 *
 * @param handle		A Scapa engine handle
 * @param pJavaClient	Pointer to a JavaClient object
 * @param array			A char array (expected to be jcharArray)
 * @param index			Index in the array
 * @param value			The returned char
 * @return				SUCCESS if successful, ERROR_GETCHARARRAYELEMENT otherwise
 */
int getCharArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jchar * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getCharArrayElement";
	char * signature = "([CI)C";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETCHARARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETCHARARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETCHARARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETCHARARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//		
	*value = env->CallStaticCharMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETCHARARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

/** 
 * Gets an element from a double array. This function calls the java function
 * ArrayManipulator.getDoubleArrayElement
 *
 * No checking is performed to see if this is of the correct array type
 *
 * @param handle		A Scapa engine handle
 * @param pJavaClient	Pointer to a JavaClient object
 * @param array			A double array (expected to be jdoubleArray)
 * @param index			Index in the array
 * @param value			The returned double
 * @return				SUCCESS if successful, ERROR_GETDOUBLEARRAYELEMENT otherwise
 */
int getDoubleArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jdouble * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getDoubleArrayElement";
	char * signature = "([DI)D";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETDOUBLEARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETDOUBLEARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETDOUBLEARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETDOUBLEARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//		
	*value = env->CallStaticDoubleMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETDOUBLEARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int getFloatArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jfloat * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getFloatArrayElement";
	char * signature = "([FI)F";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETFLOATARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETFLOATARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETFLOATARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETFLOATARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//		
	*value = env->CallStaticFloatMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETFLOATARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int getIntArrayElement( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * array,
						jint * index,
						jint * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getIntArrayElement";
	char * signature = "([II)I";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETINTARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETINTARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETINTARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETINTARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	*value = env->CallStaticIntMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETINTARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int getLongArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jlong * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getLongArrayElement";
	char * signature = "([JI)J";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETLONGARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETLONGARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETLONGARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETLONGARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	*value = env->CallStaticLongMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETLONGARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int getObjectArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jobject * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	*value = env->GetObjectArrayElement( *(jobjectArray*) array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getObjectArrayElement - exception occurred setting object array element" );
		exceptionOccurred( env );
		return ERROR_GETOBJECTARRAYELEMENT;
	}
	return SUCCESS;
}

int getShortArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jshort * value )
{
	JNIEnv * env = pJavaClient->getEnv();
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "getShortArrayElement";
	char * signature = "([SI)S";

	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETSHORTARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_GETSHORTARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_GETSHORTARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_GETSHORTARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	*value = env->CallStaticShortMethod( localClass, mid, *array, *index );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_GETSHORTARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int createBooleanArray( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jint *  length,
						jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jbooleanArray localArray = env->NewBooleanArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createBooleanArray" );
		exceptionOccurred( env );
		return ERROR_CREATEBOOLEANARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createBooleanArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATEBOOLEANARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createBooleanArray - failed to get global object" );
		return ERROR_CREATEBOOLEANARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createByteArray( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jint *  length,
					 jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jbyteArray localArray = env->NewByteArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createByteArray" );
		exceptionOccurred( env );
		return ERROR_CREATEBYTEARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createByteArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATEBYTEARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createByteArray - failed to get global object" );
		return ERROR_CREATEBYTEARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createCharArray( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jint *  length,
					 jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jcharArray localArray = env->NewCharArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createCharArray" );
		exceptionOccurred( env );
		return ERROR_CREATECHARARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createCharArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATECHARARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createCharArray - failed to get global object" );
		return ERROR_CREATECHARARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createDoubleArray( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jint *  length,
					   jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jdoubleArray localArray = env->NewDoubleArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createDoubleArray" );
		exceptionOccurred( env );
		return ERROR_CREATEDOUBLEARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createDoubleArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATEDOUBLEARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createDoubleArray - failed to get global object" );
		return ERROR_CREATEDOUBLEARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createFloatArray( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jint *  length,
					  jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jfloatArray localArray = env->NewFloatArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createFloatArray" );
		exceptionOccurred( env );
		return ERROR_CREATEFLOATARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createFloatArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATEFLOATARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createFloatArray - failed to get global object" );
		return ERROR_CREATEFLOATARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createIntArray( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jint *  length,
					jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jintArray localArray = env->NewIntArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createIntArray" );
		exceptionOccurred( env );
		return ERROR_CREATEINTARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createIntArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATEINTARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createIntArray - failed to get global object" );
		return ERROR_CREATEINTARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createLongArray( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jint *  length,
					 jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jlongArray localArray = env->NewLongArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createLongArray" );
		exceptionOccurred( env );
		return ERROR_CREATELONGARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createLongArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATELONGARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createLongArray - failed to get global object" );
		return ERROR_CREATELONGARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createObjectArray( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jint *  length,
					   char * className,
					   jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the class from class name
	//
	jclass clazz = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createObjectArray" );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECTARRAY;
	}
	
	//
	// Create the array
	//
	jobjectArray localArray = env->NewObjectArray( *length, clazz, NULL );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createObjectArray" );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECTARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObjectArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECTARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createObjectArray - failed to get global object" );
		return ERROR_CREATEOBJECTARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int createShortArray( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jint *  length,
					  jobject * created )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Create the array
	//
	jshortArray localArray = env->NewShortArray( *length );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling createShortArray" );
		exceptionOccurred( env );
		return ERROR_CREATESHORTARRAY;
	}
	
	//
	// Our created array has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localArray ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createShortArray - unable to create new global reference" );
		exceptionOccurred( env );
		return ERROR_CREATESHORTARRAY;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createShortArray - failed to get global object" );
		return ERROR_CREATESHORTARRAY;
	}
	
	env->DeleteLocalRef( localArray );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*created = globalObject;
	return SUCCESS;
}

int setBooleanArrayElement( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jobject * array,
							jint * index,
							jboolean * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();

	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setBooleanArrayElement";
	char * signature = "([ZIZ)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETBOOLEANARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int setByteArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jbyte * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();

	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setBooleanArrayElement";
	char * signature = "([ZIZ)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETBOOLEANARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETBOOLEANARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}

	return SUCCESS;
}

int setCharArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jchar * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setCharArrayElement";
	char * signature = "([CIC)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETCHARARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETCHARARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETCHARARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETCHARARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETCHARARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	
	
	return SUCCESS;
}

int setDoubleArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jdouble * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();

	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setDoubleArrayElement";
	char * signature = "([DID)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETDOUBLEARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETDOUBLEARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETDOUBLEARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETDOUBLEARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETDOUBLEARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	

	return SUCCESS;
}

int setFloatArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jfloat * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setFloatArrayElement";
	char * signature = "([FIF)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETFLOATARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETFLOATARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETFLOATARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETFLOATARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETFLOATARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int setIntArrayElement( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * array,
						jint * index,
						jint * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();

	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setIntArrayElement";
	char * signature = "([III)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETINTARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETINTARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETINTARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETINTARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETINTARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int setLongArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jlong * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setLongArrayElement";
	char * signature = "([JIJ)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETLONGARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETLONGARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETLONGARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETLONGARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETLONGARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int setObjectArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jobject * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	env->SetObjectArrayElement( *(jobjectArray*) array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setObjectArrayElement - exception occurred setting object array element" );
		exceptionOccurred( env );
		return ERROR_SETOBJECTARRAYELEMENT;
	}
	
	return SUCCESS;
}

int setShortArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jshort * newValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	char * clazz = "com/scapatech/java/ArrayManipulator";
	char * function = "setShortArrayElement";
	char * signature = "([SIS)V";

	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETSHORTARRAYELEMENT;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_SETSHORTARRAYELEMENT;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_SETSHORTARRAYELEMENT;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_SETSHORTARRAYELEMENT;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	env->CallStaticVoidMethod( localClass, mid, *array, *index, *newValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_SETSHORTARRAYELEMENT;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	return SUCCESS;
}

int callBooleanFunction( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * pCaller,
						 jboolean * returnValue, 
						 char * clazz,
						 char * function,
						 char * signature,
						 SE_INT n_argument,
						 SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLBOOLEANFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLBOOLEANFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLBOOLEANFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLBOOLEANFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLBOOLEANFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallBooleanMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallBooleanMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLBOOLEANFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callByteFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller,
					  jbyte * returnValue, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLBYTEFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLBYTEFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLBYTEFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLBYTEFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLBYTEFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallByteMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallByteMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLBYTEFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callCharFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller,
					  jchar * returnValue, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLCHARFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLCHARFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLCHARFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLCHARFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLCHARFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallCharMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallCharMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLCHARFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callDoubleFunction( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * pCaller,
						jdouble * returnValue, 
						char * clazz,
						char * function,
						char * signature,
						SE_INT n_argument,
						SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLDOUBLEFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLDOUBLEFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLDOUBLEFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLDOUBLEFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLDOUBLEFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallDoubleMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallDoubleMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLDOUBLEFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callFloatFunction( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jobject * pCaller,
					   jfloat * returnValue, 
					   char * clazz,
					   char * function,
					   char * signature,
					   SE_INT n_argument,
					   SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLFLOATFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLFLOATFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLFLOATFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLFLOATFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLFLOATFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallFloatMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallFloatMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLFLOATFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callIntFunction( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jobject * pCaller,
					 jint * returnValue, 
					 char * clazz,
					 char * function,
					 char * signature,
					 SE_INT n_argument,
					 SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLINTFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLINTFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLINTFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLINTFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLINTFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallIntMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallIntMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLINTFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callLongFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller,
					  jlong * returnValue, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLLONGFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLLONGFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLLONGFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLLONGFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLLONGFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallLongMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallLongMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLLONGFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callObjectFunction( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * pCaller,
						jobject * returnValue, 
						char * clazz,
						char * function,
						char * signature,
						SE_INT n_argument,
						SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLOBJECTFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLOBJECTFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLOBJECTFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLOBJECTFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLOBJECTFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	jobject localObject;
	if ( n_argument == 6 )
	{
		localObject = env->CallObjectMethod( *pCaller, mid );
	}
	else
	{
		localObject = env->CallObjectMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLOBJECTFUNCTION;
	}
	
	//
	// Our remote object has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localObject ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - unable to create new global reference", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLOBJECTFUNCTION;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "%s.%s - failed to get global object", clazz, function );
		env->DeleteLocalRef( localClass );
		return ERROR_CALLOBJECTFUNCTION;
	}
	
	//
	// Now delete the local object reference
	//
	env->DeleteLocalRef( localObject );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*returnValue = globalObject;
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callShortFunction( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jobject * pCaller,
					   jshort * returnValue, 
					   char * clazz,
					   char * function,
					   char * signature,
					   SE_INT n_argument,
					   SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 6 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 6,
		           items.size() );
		return ERROR_CALLSHORTFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 6 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 6 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 6 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 6 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 6 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 6 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 6 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 6 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 6 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSHORTFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSHORTFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSHORTFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSHORTFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 6 )
	{
		*returnValue = env->CallShortMethod( *pCaller, mid );
	}
	else
	{
		*returnValue = env->CallShortMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSHORTFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticBooleanFunction( SE_HANDLE * handle,
							   JavaClient * pJavaClient,
							   jboolean * returnValue, 
							   char * clazz,
							   char * function,
							   char * signature,
							   SE_INT n_argument,
							   SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICBOOLEANFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICBOOLEANFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICBOOLEANFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICBOOLEANFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICBOOLEANFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticBooleanMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticBooleanMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICBOOLEANFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticByteFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jbyte * returnValue, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICBYTEFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICBYTEFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICBYTEFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICBYTEFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICBYTEFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticByteMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticByteMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICBYTEFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticCharFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jchar * returnValue, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICCHARFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICCHARFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICCHARFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICCHARFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICCHARFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticCharMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticCharMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICCHARFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticDoubleFunction( SE_HANDLE * handle,
							  JavaClient * pJavaClient,
							  jdouble * returnValue, 
							  char * clazz,
							  char * function,
							  char * signature,
							  SE_INT n_argument,
							  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICDOUBLEFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICDOUBLEFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICDOUBLEFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICDOUBLEFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICDOUBLEFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticDoubleMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticDoubleMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICDOUBLEFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticFloatFunction( SE_HANDLE * handle,
							 JavaClient * pJavaClient,
							 jfloat * returnValue, 
							 char * clazz,
							 char * function,
							 char * signature,
							 SE_INT n_argument,
							 SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICFLOATFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICFLOATFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICFLOATFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICFLOATFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICFLOATFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticFloatMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticFloatMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICFLOATFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticIntFunction( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jint * returnValue, 
						   char * clazz,
						   char * function,
						   char * signature,
						   SE_INT n_argument,
						   SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICINTFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICINTFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICINTFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICINTFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICINTFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticIntMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticIntMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICINTFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticLongFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jlong * returnValue, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICLONGFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICLONGFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICLONGFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICLONGFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICLONGFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticLongMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticLongMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICLONGFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticObjectFunction( SE_HANDLE * handle,
							  JavaClient * pJavaClient,
							  jobject * returnValue, 
							  char * clazz,
							  char * function,
							  char * signature,
							  SE_INT n_argument,
							  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICOBJECTFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICOBJECTFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICOBJECTFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICOBJECTFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICOBJECTFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	jobject localObject;
	if ( n_argument == 5 )
	{
		localObject = env->CallStaticObjectMethod( localClass, mid );
	}
	else
	{
		localObject = env->CallStaticObjectMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICOBJECTFUNCTION;
	}
	
	//
	// Our remote object has to be globally available
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localObject ); 
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - unable to create new global reference", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICOBJECTFUNCTION;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "%s.%s - failed to get global object", clazz, function );
		env->DeleteLocalRef( localClass );
		return ERROR_CALLSTATICOBJECTFUNCTION;
	}
	
	//
	// Now delete the local object reference
	//
	env->DeleteLocalRef( localObject );
	
	//
	// Add the globalObject to the JavaClient, for later memory reclaiming
	//
	pJavaClient->addObject( globalObject );
	
	//
	// Finally, set the return value
	//
	*returnValue = globalObject;
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticShortFunction( SE_HANDLE * handle,
							 JavaClient * pJavaClient,
							 jshort * returnValue, 
							 char * clazz,
							 char * function,
							 char * signature,
							 SE_INT n_argument,
							 SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLSTATICSHORTFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICSHORTFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICSHORTFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICSHORTFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICSHORTFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		*returnValue = env->CallStaticShortMethod( localClass, mid );
	}
	else
	{
		*returnValue = env->CallStaticShortMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICSHORTFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callStaticVoidFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 4 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %ld, got %ld)", 
		           clazz,
		           function,
		           n_argument - 4,
		           items.size() );
		return ERROR_CALLSTATICVOIDFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 4 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 4 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 4 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 4 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 4 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 4 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 4 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 4 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 4 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// We need to find the local class
		//
		localClass = env->FindClass( clazz );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICVOIDFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLSTATICVOIDFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetStaticMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLSTATICVOIDFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLSTATICVOIDFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 4 )
	{
		env->CallStaticVoidMethod( localClass, mid );
	}
	else
	{
		env->CallStaticVoidMethodA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLSTATICVOIDFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int callVoidFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	pJavaClient->analyseSignature( signature );
	
	vector< int > items = pJavaClient->getSignatureItems();
	
	if (  items.size() != n_argument - 5 )
	{
		SE_Printf( handle, 
		           "%s.%s - Mismatch between the number of parameters (expected %d, got %d)", 
		           clazz,
		           function,
		           n_argument - 5,
		           items.size() );
		return ERROR_CALLVOIDFUNCTION;
	}
	
	ArgList * argList = new ArgList();
	jboolean myBoolean;
	jbyte myByte;
	jchar myChar;
	jdouble myDouble;
	jfloat myFloat;
	jint myInt;
	jlong myLong;
	jobject * myObject;
	jshort myShort;
	
	for ( int i=0; i<items.size(); i++ )
	{
		int type = items[ i ];
		switch ( type )
		{
			case JAVA_BOOLEAN:
			    myBoolean = *(jboolean *) arguments[ 5 + i ].pvalue;
			    argList->addBoolean( myBoolean );
			    break;
			
			case JAVA_BYTE:
			    myByte = *(jbyte *) arguments[ 5 + i ].pvalue;
			    argList->addByte( myByte );
			    break;
			
			case JAVA_CHAR:
			    myChar = *(jchar *) arguments[ 5 + i ].pvalue;
			    argList->addChar( myChar );
			    break;
			
			case JAVA_DOUBLE:
			    myDouble = *(jdouble *) arguments[ 5 + i ].pvalue;
			    argList->addDouble( myDouble );
			    break;
			
			case JAVA_FLOAT:
			    myFloat = *(jfloat *) arguments[ 5 + i ].pvalue;
			    argList->addFloat( myFloat );
			    break;
			
			case JAVA_INT:
			    myInt = *(jint *) arguments[ 5 + i ].pvalue;
			    argList->addInt( myInt );
			    break;
			
			case JAVA_LONG:
			    myLong = *(jlong *) arguments[ 5 + i ].pvalue;
			    argList->addLong( myLong );
			    break;
			
			case JAVA_OBJECT:
			    myObject = (jobject*) arguments[ 5 + i ].pvalue;
			    argList->addObject( myObject );
			    break;
			
			case JAVA_SHORT:
			    myShort = *(jshort *) arguments[ 5 + i ].pvalue;
			    argList->addShort( myShort );
			    break;
			
			default:
			    break;
			
		}
	}
	
	jmethodID mid = NULL;
	jclass localClass = NULL;
	//
	// See if the jmethodID has already been cached
	//
	mid = pJavaClient->getMethodId( clazz, function, signature );
	
	if ( mid == NULL )
	{
		//
		// Get the object class so we can find the method we need
		//
		jclass localClass = NULL;
		localClass = env->GetObjectClass( *pCaller );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "Exception occurred getting object class %s in %s, ", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLVOIDFUNCTION;
		}
		if ( localClass == NULL )
		{
			SE_Printf( handle, "%s.%s - Local class was null", clazz, function );
			return ERROR_CALLVOIDFUNCTION;
		}
		
		//
		// Get the method id of the call
		//
		mid = env->GetMethodID( localClass, function, signature );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - exception occurred getting method ID", clazz, function );
			exceptionOccurred( env );
			return ERROR_CALLVOIDFUNCTION;
		}
		if ( mid == NULL )
		{
			SE_Printf( handle, "%s.%s - jmethodID was null", clazz, function );
			return ERROR_CALLVOIDFUNCTION;
		}
		
		pJavaClient->addMethodId( clazz, function, signature, mid );
		
	}
	
	//
	// Now call the function
	//
	if ( n_argument == 5 )
	{
		env->CallVoidMethod( *pCaller, mid );
	}
	else
	{
		env->CallVoidMethodA( *pCaller, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "%s.%s - Exception occurred during call", clazz, function );
		exceptionOccurred( env );
		return ERROR_CALLVOIDFUNCTION;
	}
	
	//
	// Delete the local class reference
	//
	if ( localClass != NULL )
	{
		env->DeleteLocalRef( localClass );
		if ( env->ExceptionCheck() )
		{
			SE_Printf( handle, "%s.%s - Exception occurred deleting local class reference %s", clazz, function );
			exceptionOccurred( env );
		}
	}
	
	delete( argList );
	
	return SUCCESS;
}

int cleanup(SE_HANDLE*		handle,
			JavaClient*		pJavaClient)
{
	if(jvm != NULL)
	{
		//jvm->DetachCurrentThread sometimes hangs if the thread is in a funny state.  So
		//we will run this in its own thread, give it ten seconds (should be plenty), and
		//then kill it if it hasn't finished.

		//DWORD retVal;
		//HANDLE hThread;
		
		if(USER_COUNT > 0)
		{
			//hThread = (HANDLE)_beginthread(detachCurrentThread, 0, NULL);
			//retVal = WaitForSingleObject(hThread, 10000);			

			detachCurrentThread(NULL);
		}
		
		USER_COUNT--;

		SE_Printf(handle,
				  "JavaClient[0x%X]: Detached user,  %d users left.",
				  pJavaClient,
				  USER_COUNT);

		printf("JavaClient[0x%X]: Detached user,  %d users left.\n",
			   pJavaClient,
			   USER_COUNT);
	}
	else
	{		
		//If we have got here, then the JVM has been freed, so just finish.
		return SUCCESS;
	}
	
	//if(USER_COUNT == 0)
	//{
		/*SE_Printf(handle,
				  "JavaClient[0x%X]: Destroying JVM...",
				  pJavaClient);

		printf("JavaClient[0x%X]: Destroying JVM...\n",
			   pJavaClient);*/

/*		DWORD retVal;
		HANDLE hThread;
		

		hThread = (HANDLE) _beginthread( destroyJVM, 0 , handle );
		
printf( "chim 2\n" );
		retVal = WaitForSingleObject( hThread, 10000 );
printf( "chim 3\n" );
		if ( retVal == WAIT_OBJECT_0 )
		{
			printf( "patchow WAIT_OBJECT_0\n" );
		}
		else if ( retVal == WAIT_TIMEOUT )
		{
printf( "chim 3.5\n" );
		//	pJavaClient->getEnv()->FatalError( "Unable to gracefully terminate JVM, so calling Fatal Error\n" );
			printf( "patchow WAIT_TIMEOUT\n" );
		}
		else if ( retVal == WAIT_ABANDONED )
		{
			printf( "patchow WAIT_ABANDONED\n" );
		}
		else if ( retVal == WAIT_FAILED )
		{
			printf( "patchow WAIT_FAILED\n" );
		}
*/

		/*SE_Printf(handle,
				  "JavaClient[0x%X]: Destroyed JVM...",
				  pJavaClient);

		printf("JavaClient[0x%X]: Destroying JVM...\n",
			   pJavaClient);*/

	//}
	
	return SUCCESS;
}

int createObject( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  char * name,
				  jobject * pCreated,
				  SE_INT n_argument,
				  SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	if ( env == 0 )
	{
		return ERROR_CREATEOBJECT;
	}
	
	char * signature = NULL;
	vector< int > items;
	ArgList * argList = new ArgList();
	
	
	if ( n_argument >= 5 )
	{
		signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
		pJavaClient->analyseSignature( signature );
		
		items = pJavaClient->getSignatureItems();
		
		if (  items.size() != n_argument - 4 )
		{
			SE_Printf( handle, 
			           "createObject - Mismatch between the number of parameters (expected %d, got %d)", 
			n_argument - 5,
			items.size() );
			return ERROR_CREATEOBJECT;
		}
		
		jboolean myBoolean;
		jbyte myByte;
		jchar myChar;
		jdouble myDouble;
		jfloat myFloat;
		jint myInt;
		jlong myLong;
		jobject * myObject;
		jshort myShort;
		
		for ( int i=0; i<items.size(); i++ )
		{
			int type = items[ i ];
			switch ( type )
			{
				case JAVA_BOOLEAN:
				myBoolean = *(jboolean *) arguments[ 4 + i ].pvalue;
				argList->addBoolean( myBoolean );
				break;
				
				case JAVA_BYTE:
				myByte = *(jbyte *) arguments[ 4 + i ].pvalue;
				argList->addByte( myByte );
				break;
				
				case JAVA_CHAR:
				myChar = *(jchar *) arguments[ 4 + i ].pvalue;
				argList->addChar( myChar );
				break;
				
				case JAVA_DOUBLE:
				myDouble = *(jdouble *) arguments[ 4 + i ].pvalue;
				argList->addDouble( myDouble );
				break;
				
				case JAVA_FLOAT:
				myFloat = *(jfloat *) arguments[ 4 + i ].pvalue;
				argList->addFloat( myFloat );
				break;
				
				case JAVA_INT:
				myInt = *(jint *) arguments[ 4 + i ].pvalue;
				argList->addInt( myInt );
				break;
				
				case JAVA_LONG:
				myLong = *(jlong *) arguments[ 4 + i ].pvalue;
				argList->addLong( myLong );
				break;
				
				case JAVA_OBJECT:
				myObject = (jobject*) arguments[ 4 + i ].pvalue;
				argList->addObject( myObject );
				break;
				
				case JAVA_SHORT:
				myShort = *(jshort *) arguments[ 4 + i ].pvalue;
				argList->addShort( myShort );
				break;
				
				default:
				break;
			}
		}
	}
	
	//
	// Get the class object for the input name
	//
	jclass localClass = NULL;
	localClass = env->FindClass( name );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObject() - Exception occurred finding class %s", name );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECT;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "createObject() - Local class for %s was null ", name );
		return ERROR_CREATEOBJECT;
	}
	
	//
	// Now get the method id for the constructor of the object, and constuct it
	//
	jmethodID mid = NULL;
	if ( n_argument == 3 )
	{
		mid = env->GetMethodID( localClass , "<init>", "()V");
	}
	else
	{
		mid = env->GetMethodID( localClass , "<init>", signature );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObject - exception occurred getting method ID %s", name );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECT;
	}
	if ( mid == NULL )
	{
		SE_Printf( handle, "createObject() - jmethodID was null" );
		return ERROR_CREATEOBJECT;
	}
	
	//
	// Instantiate the object
	//
	jobject localObject;
	if ( n_argument == 3 )
	{
		localObject = env->NewObject( localClass, mid );
	}
	else
	{
		localObject = env->NewObjectA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObject() - exception occurred creating new local object %s", name );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECT;
	}
	if ( localObject == NULL )
	{
		SE_Printf( handle, "createObject() - local object %s was null", name);
		return ERROR_CREATEOBJECT;
	}
	
	free( argList );
	
	//
	// But we need a global object, rather than a local one
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObject() - Exception occurred creating new global reference %s", name );
		exceptionOccurred( env );
		return ERROR_CREATEOBJECT;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "createObject() - Global object was null %s", name );
		return ERROR_CREATEOBJECT;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObject() - Exception occurred deleting local class reference %s", name );
		exceptionOccurred( env );
	}
	
	env->DeleteLocalRef( localObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createObject() - Exception occurred deleting local reference %s", name );
		exceptionOccurred( env );
	}
	
	//
	// allocate the pointer
	//
	*pCreated = globalObject;
	
	//
	// Add the global object to the JavaClient, for memory purposes
	//
	pJavaClient->addObject( globalObject );
	
	return SUCCESS;
}

int resetObject( SE_HANDLE * handle,
				 JavaClient * pJavaClient,
				 char * name,
				 jobject * pReassigned,
				 SE_INT n_argument,
				 SE_REFER *arguments )
{
	JNIEnv * env = pJavaClient->getEnv();
	if ( env == 0 )
	{
		return ERROR_RESETOBJECT;
	}
	
	char * signature = NULL;
	vector< int > items;
	ArgList * argList = new ArgList();
	
	
	if ( n_argument >= 5 )
	{
		signature = (char*) SE_STRING_CHARS( arguments[ 3 ].pvalue );
		pJavaClient->analyseSignature( signature );
		
		items = pJavaClient->getSignatureItems();
		
		if (  items.size() != n_argument - 4 )
		{
			SE_Printf( handle, 
			           "createObject - Mismatch between the number of parameters (expected %d, got %d)", 
			n_argument - 5,
			items.size() );
			return ERROR_RESETOBJECT;
		}
		
		jboolean myBoolean;
		jbyte myByte;
		jchar myChar;
		jdouble myDouble;
		jfloat myFloat;
		jint myInt;
		jlong myLong;
		jobject * myObject;
		jshort myShort;
		
		for ( int i=0; i<items.size(); i++ )
		{
			int type = items[ i ];
			switch ( type )
			{
				case JAVA_BOOLEAN:
				myBoolean = *(jboolean *) arguments[ 4 + i ].pvalue;
				argList->addBoolean( myBoolean );
				break;
				
				case JAVA_BYTE:
				myByte = *(jbyte *) arguments[ 4 + i ].pvalue;
				argList->addByte( myByte );
				break;
				
				case JAVA_CHAR:
				myChar = *(jchar *) arguments[ 4 + i ].pvalue;
				argList->addChar( myChar );
				break;
				
				case JAVA_DOUBLE:
				myDouble = *(jdouble *) arguments[ 4 + i ].pvalue;
				argList->addDouble( myDouble );
				break;
				
				case JAVA_FLOAT:
				myFloat = *(jfloat *) arguments[ 4 + i ].pvalue;
				argList->addFloat( myFloat );
				break;
				
				case JAVA_INT:
				myInt = *(jint *) arguments[ 4 + i ].pvalue;
				argList->addInt( myInt );
				break;
				
				case JAVA_LONG:
				myLong = *(jlong *) arguments[ 4 + i ].pvalue;
				argList->addLong( myLong );
				break;
				
				case JAVA_OBJECT:
				myObject = (jobject*) arguments[ 4 + i ].pvalue;
				argList->addObject( myObject );
				break;
				
				case JAVA_SHORT:
				myShort = *(jshort *) arguments[ 4 + i ].pvalue;
				argList->addShort( myShort );
				break;
				
				default:
				break;
			}
		}
	}
	
	//
	// Get the class object for the input name
	//
	jclass localClass = NULL;
	localClass = env->FindClass( name );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "resetObject() - Exception occurred finding class %s", name );
		exceptionOccurred( env );
		return ERROR_RESETOBJECT;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "resetObject() - Local class for %s was null ", name );
		return ERROR_RESETOBJECT;
	}
	
	//
	// Now get the method id for the constructor of the object, and constuct it
	//
	jmethodID mid = NULL;
	if ( n_argument == 3 )
	{
		mid = env->GetMethodID( localClass , "<init>", "()V");
	}
	else
	{
		mid = env->GetMethodID( localClass , "<init>", signature );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "resetObject - exception occurred getting method ID %s", name );
		exceptionOccurred( env );
		return ERROR_RESETOBJECT;
	}
	if ( mid == NULL )
	{
		SE_Printf( handle, "resetObject() - jmethodID was null" );
		return ERROR_RESETOBJECT;
	}
	
	//
	// Instantiate the object
	//
	jobject localObject;
	if ( n_argument == 3 )
	{
		localObject = env->NewObject( localClass, mid );
	}
	else
	{
		localObject = env->NewObjectA( localClass, mid, argList->getValues() );
	}
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "resetObject() - exception occurred creating new local object %s", name );
		exceptionOccurred( env );
		return ERROR_RESETOBJECT;
	}
	if ( localObject == NULL )
	{
		SE_Printf( handle, "resetObject() - local object %s was null", name);
		return ERROR_RESETOBJECT;
	}
	
	free( argList );
	
	//
	// But we need a global object, rather than a local one
	//
	jobject globalObject = NULL;
	globalObject = env->NewGlobalRef( localObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "resetObject() - Exception occurred creating new global reference %s", name );
		exceptionOccurred( env );
		return ERROR_RESETOBJECT;
	}
	if ( globalObject == NULL )
	{
		SE_Printf( handle, "resetObject() - Global object was null %s", name );
		return ERROR_RESETOBJECT;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "resetObject() - Exception occurred deleting local class reference %s", name );
		exceptionOccurred( env );
	}
	
	env->DeleteLocalRef( localObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "resetObject() - Exception occurred deleting local reference %s", name );
		exceptionOccurred( env );
	}
	
	//
	// allocate the pointer
	//
	*pReassigned = globalObject;
	
	//
	// Add the global object to the JavaClient, for memory purposes
	//
	pJavaClient->addObject( globalObject );
	
	return SUCCESS;
}

int getBooleanField( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jobject * pOwner,
					 char * fieldName,
					 jboolean * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getBooleanField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBOOLEANFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getBooleanField() %s - Local class was null", fieldName );
		return ERROR_GETBOOLEANFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "Z" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getBooleanField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBOOLEANFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getBooleanField() %s - jfieldID was null", fieldName );
		return ERROR_GETBOOLEANFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getBooleanField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBOOLEANFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetBooleanField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getBooleanField() %s - Exception occurred calling GetBooleanField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBOOLEANFIELD;
	}
	
	return SUCCESS;
}

int getStaticBooleanField( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   char * className,
						   char * fieldName,
						   jboolean * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticBooleanField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBOOLEANFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticBooleanField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICBOOLEANFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "Z" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticBooleanField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBOOLEANFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticBooleanField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICBOOLEANFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticBooleanField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBOOLEANFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticBooleanField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticBooleanField() %s - Exception occurred calling GetStaticBooleanField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBOOLEANFIELD;
	}
	
	return SUCCESS;
}

int getByteField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jbyte * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getByteField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBYTEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getByteField() %s - Local class was null", fieldName );
		return ERROR_GETBYTEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "B" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getByteField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBYTEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getByteField() %s - jfieldID was null", fieldName );
		return ERROR_GETBYTEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getByteField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBYTEFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetByteField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getByteField() %s - Exception occurred calling GetByteField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETBYTEFIELD;
	}
	
	return SUCCESS;
}

int getStaticByteField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jbyte * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticByteField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBYTEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticByteField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICBYTEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "B" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticByteField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBYTEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticByteField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICBYTEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticByteField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBYTEFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticByteField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticByteField() %s - Exception occurred calling GetStaticByteField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICBYTEFIELD;
	}
	
	return SUCCESS;
}

int getCharField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jchar * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getCharField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETCHARFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getCharField() %s - Local class was null", fieldName );
		return ERROR_GETCHARFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "C" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getCharField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETCHARFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getCharField() %s - jfieldID was null", fieldName );
		return ERROR_GETCHARFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getCharField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETCHARFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetCharField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getCharField() %s - Exception occurred calling GetCharField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETCHARFIELD;
	}
	
	return SUCCESS;
}

int getStaticCharField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jchar * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticCharField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICCHARFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticCharField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICCHARFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "C" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticCharField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICCHARFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticCharField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICCHARFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticCharField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICCHARFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticCharField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticCharField() %s - Exception occurred calling GetStaticCharField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICCHARFIELD;
	}
	
	return SUCCESS;
}

int getDoubleField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					jdouble * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getDoubleField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETDOUBLEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getDoubleField() %s - Local class was null", fieldName );
		return ERROR_GETDOUBLEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "D" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getDoubleField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETDOUBLEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getDoubleField() %s - jfieldID was null", fieldName );
		return ERROR_GETDOUBLEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getDoubleField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETDOUBLEFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetDoubleField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getDoubleField() %s - Exception occurred calling GetDoubleField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETDOUBLEFIELD;
	}
	
	return SUCCESS;
}

int getStaticDoubleField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  jdouble * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticDoubleField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICDOUBLEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticDoubleField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICDOUBLEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "D" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticDoubleField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICDOUBLEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticDoubleField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICDOUBLEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticDoubleField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICDOUBLEFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticDoubleField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticDoubleField() %s - Exception occurred calling GetStaticDoubleField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICDOUBLEFIELD;
	}
	
	return SUCCESS;
}

int getFloatField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jfloat * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getFloatField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETFLOATFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getFloatField() %s - Local class was null", fieldName );
		return ERROR_GETFLOATFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "F" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getFloatField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETFLOATFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getFloatField() %s - jfieldID was null", fieldName );
		return ERROR_GETFLOATFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getFloatField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETFLOATFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetFloatField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getFloatField() %s - Exception occurred calling GetFloatField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETFLOATFIELD;
	}
	
	return SUCCESS;
}

int getStaticFloatField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jfloat * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticFloatField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICFLOATFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticFloatField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICFLOATFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "F" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticFloatField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICFLOATFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticFloatField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICFLOATFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticFloatField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICFLOATFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticFloatField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticFloatField() %s - Exception occurred calling GetStaticFloatField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICFLOATFIELD;
	}
	
	return SUCCESS;
}

int getIntField( SE_HANDLE * handle,
				 JavaClient * pJavaClient,
				 jobject * pOwner,
				 char * fieldName,
				 jint * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getIntField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETINTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getIntField() %s - Local class was null", fieldName );
		return ERROR_GETINTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "I" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getIntField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETINTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getIntField() %s - jfieldID was null", fieldName );
		return ERROR_GETINTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getIntField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETINTFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetIntField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getIntField() %s - Exception occurred calling GetIntField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETINTFIELD;
	}
	
	return SUCCESS;
}

int getStaticIntField( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   char * className,
					   char * fieldName,
					   jint * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticIntField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICINTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticIntField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICINTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "I" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticIntField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICINTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticIntField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICINTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticIntField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICINTFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticIntField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticIntField() %s - Exception occurred calling GetStaticIntField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICINTFIELD;
	}
	
	return SUCCESS;
}

int getLongField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jlong * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getLongField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETLONGFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getLongField() %s - Local class was null", fieldName );
		return ERROR_GETLONGFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "J" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getLongField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETLONGFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getLongField() %s - jfieldID was null", fieldName );
		return ERROR_GETLONGFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getLongField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETLONGFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetLongField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getLongField() %s - Exception occurred calling GetLongField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETLONGFIELD;
	}
	
	return SUCCESS;
}

int getStaticLongField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jlong * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticLongField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICLONGFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticLongField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICLONGFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "J" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticLongField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICLONGFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticLongField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICLONGFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticLongField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICLONGFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticLongField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticLongField() %s - Exception occurred calling GetStaticLongField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICLONGFIELD;
	}
	
	return SUCCESS;
}

int getObjectField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					char * signature,
					jobject * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getObjectField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETOBJECTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getObjectField() %s - Local class was null", fieldName );
		return ERROR_GETOBJECTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, signature );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getObjectField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETOBJECTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getObjectField() %s - jfieldID was null", fieldName );
		return ERROR_GETOBJECTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getObjectField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETOBJECTFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetObjectField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getObjectField() %s - Exception occurred calling GetObjectField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETOBJECTFIELD;
	}
	
	return SUCCESS;
}

int getStaticObjectField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  char * signature,
						  jobject * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticObjectField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICOBJECTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticObjectField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICOBJECTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, signature );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticObjectField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICOBJECTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticObjectField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICOBJECTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticObjectField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICOBJECTFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticObjectField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticObjectField() %s - Exception occurred calling GetStaticObjectField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICOBJECTFIELD;
	}
	
	return SUCCESS;
}

int getShortField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jshort * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getShortField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSHORTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getShortField() %s - Local class was null", fieldName );
		return ERROR_GETSHORTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "S" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getShortField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSHORTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getShortField() %s - jfieldID was null", fieldName );
		return ERROR_GETSHORTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getShortField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSHORTFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetShortField( *pOwner, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getShortField() %s - Exception occurred calling GetShortField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSHORTFIELD;
	}
	
	return SUCCESS;
}

int getStaticShortField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jshort * returnValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticShortField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICSHORTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "getStaticShortField() %s - Local class was null", fieldName );
		return ERROR_GETSTATICSHORTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "S" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticShortField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICSHORTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "getStaticShortField() %s - jfieldID was null", fieldName );
		return ERROR_GETSTATICSHORTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticShortField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICSHORTFIELD;
	}
	
	//
	// Now call the function
	//
	*returnValue = env->GetStaticShortField( localClass, fieldID );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "getStaticShortField() %s - Exception occurred calling GetStaticShortField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_GETSTATICSHORTFIELD;
	}
	
	return SUCCESS;
}

int setBooleanField( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jobject * pOwner,
					 char * fieldName,
					 jboolean * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setBooleanField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBOOLEANFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setBooleanField() %s - Local class was null", fieldName );
		return ERROR_SETBOOLEANFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "Z" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setBooleanField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBOOLEANFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setBooleanField() %s - jfieldID was null", fieldName );
		return ERROR_SETBOOLEANFIELD;
	}
	
	env->SetBooleanField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setBooleanField() %s - Exception occurred calling SetBooleanField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBOOLEANFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setBooleanField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBOOLEANFIELD;
	}
	
	return SUCCESS;
}

int setStaticBooleanField( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   char * className,
						   char * fieldName,
						   jboolean * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticBooleanField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBOOLEANFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticBooleanField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICBOOLEANFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "Z" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticBooleanField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBOOLEANFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticBooleanField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICBOOLEANFIELD;
	}
	
	env->SetStaticBooleanField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticBooleanField() %s - Exception occurred calling SetStaticBooleanField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBOOLEANFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticBooleanField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBOOLEANFIELD;
	}
	
	return SUCCESS;
}

int setByteField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jbyte * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setByteField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBYTEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setByteField() %s - Local class was null", fieldName );
		return ERROR_SETBYTEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "B" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setByteField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBYTEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setByteField() %s - jfieldID was null", fieldName );
		return ERROR_SETBYTEFIELD;
	}
	
	env->SetByteField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setByteField() %s - Exception occurred calling SetByteField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBYTEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setByteField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETBYTEFIELD;
	}
	
	return SUCCESS;
}

int setStaticByteField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jbyte * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticByteField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBYTEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticByteField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICBYTEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "B" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticByteField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBYTEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticByteField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICBYTEFIELD;
	}
	
	env->SetStaticByteField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticByteField() %s - Exception occurred calling SetStaticByteField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBYTEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticByteField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICBYTEFIELD;
	}
	
	return SUCCESS;
}

int setCharField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jchar * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setCharField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETCHARFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setCharField() %s - Local class was null", fieldName );
		return ERROR_SETCHARFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "C" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setCharField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETCHARFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setCharField() %s - jfieldID was null", fieldName );
		return ERROR_SETCHARFIELD;
	}
	
	env->SetCharField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setCharField() %s - Exception occurred calling SetCharField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETCHARFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setCharField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETCHARFIELD;
	}
	
	return SUCCESS;
}

int setStaticCharField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jchar * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticCharField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICCHARFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticCharField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICCHARFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "C" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticCharField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICCHARFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticCharField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICCHARFIELD;
	}
	
	env->SetStaticCharField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticCharField() %s - Exception occurred calling SetStaticCharField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICCHARFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticCharField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICCHARFIELD;
	}
	
	return SUCCESS;
}

int setDoubleField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					jdouble * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setDoubleField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETDOUBLEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setDoubleField() %s - Local class was null", fieldName );
		return ERROR_SETDOUBLEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "D" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setDoubleField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETDOUBLEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setDoubleField() %s - jfieldID was null", fieldName );
		return ERROR_SETDOUBLEFIELD;
	}
	
	env->SetDoubleField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setDoubleField() %s - Exception occurred calling SetDoubleField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETDOUBLEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setDoubleField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETDOUBLEFIELD;
	}
	
	return SUCCESS;
}

int setStaticDoubleField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  jdouble * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticDoubleField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICDOUBLEFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticDoubleField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICDOUBLEFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "D" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticDoubleField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICDOUBLEFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticDoubleField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICDOUBLEFIELD;
	}
	
	env->SetStaticDoubleField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticDoubleField() %s - Exception occurred calling SetStaticDoubleField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICDOUBLEFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticDoubleField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICDOUBLEFIELD;
	}
	
	return SUCCESS;
}

int setFloatField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jfloat * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setFloatField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETFLOATFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setFloatField() %s - Local class was null", fieldName );
		return ERROR_SETFLOATFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "F" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setFloatField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETFLOATFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setFloatField() %s - jfieldID was null", fieldName );
		return ERROR_SETFLOATFIELD;
	}
	
	env->SetFloatField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setFloatField() %s - Exception occurred calling SetFloatField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETFLOATFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setFloatField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETFLOATFIELD;
	}
	
	return SUCCESS;
}

int setStaticFloatField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jfloat * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticFloatField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICFLOATFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticFloatField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICFLOATFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "F" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticFloatField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICFLOATFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticFloatField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICFLOATFIELD;
	}
	
	env->SetStaticFloatField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticFloatField() %s - Exception occurred calling SetStaticFloatField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICFLOATFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticFloatField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICFLOATFIELD;
	}
	
	return SUCCESS;
}

int setIntField( SE_HANDLE * handle,
				 JavaClient * pJavaClient,
				 jobject * pOwner,
				 char * fieldName,
				 jint * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setIntField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETINTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setIntField() %s - Local class was null", fieldName );
		return ERROR_SETINTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "I" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setIntField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETINTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setIntField() %s - jfieldID was null", fieldName );
		return ERROR_SETINTFIELD;
	}
	
	env->SetIntField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setIntField() %s - Exception occurred calling SetIntField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETINTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setIntField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETINTFIELD;
	}
	
	return SUCCESS;
}

int setStaticIntField( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   char * className,
					   char * fieldName,
					   jint * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticIntField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICINTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticIntField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICINTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "I" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticIntField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICINTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticIntField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICINTFIELD;
	}
	
	env->SetStaticIntField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticIntField() %s - Exception occurred calling SetStaticIntField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICINTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticIntField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICINTFIELD;
	}
	
	return SUCCESS;
}

int setLongField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jlong * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setLongField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETLONGFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setLongField() %s - Local class was null", fieldName );
		return ERROR_SETLONGFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "J" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setLongField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETLONGFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setLongField() %s - jfieldID was null", fieldName );
		return ERROR_SETLONGFIELD;
	}
	
	env->SetLongField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setLongField() %s - Exception occurred calling SetLongField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETLONGFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setLongField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETLONGFIELD;
	}
	
	return SUCCESS;
}

int setStaticLongField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jlong * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticLongField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICLONGFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticLongField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICLONGFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "J" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticLongField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICLONGFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticLongField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICLONGFIELD;
	}
	
	env->SetStaticLongField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticLongField() %s - Exception occurred calling SetStaticLongField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICLONGFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticLongField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICLONGFIELD;
	}
	
	return SUCCESS;
}

int setObjectField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					char * signature,
					jobject * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setObjectField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETOBJECTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setObjectField() %s - Local class was null", fieldName );
		return ERROR_SETOBJECTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, signature );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setObjectField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETOBJECTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setObjectField() %s - jfieldID was null", fieldName );
		return ERROR_SETOBJECTFIELD;
	}
	
	env->SetObjectField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setObjectField() %s - Exception occurred calling SetObjectField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETOBJECTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setObjectField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETOBJECTFIELD;
	}
	
	return SUCCESS;
}

int setStaticObjectField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  char * signature,
						  jobject * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticObjectField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICOBJECTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticObjectField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICOBJECTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, signature );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticObjectField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICOBJECTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticObjectField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICOBJECTFIELD;
	}
	
	env->SetStaticObjectField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticObjectField() %s - Exception occurred calling SetStaticObjectField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICOBJECTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticObjectField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICOBJECTFIELD;
	}
	
	return SUCCESS;
}

int setShortField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jshort * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->GetObjectClass( *pOwner );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setShortField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSHORTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setShortField() %s - Local class was null", fieldName );
		return ERROR_SETSHORTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetFieldID( localClass, fieldName, "S" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setShortField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSHORTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setShortField() %s - jfieldID was null", fieldName );
		return ERROR_SETSHORTFIELD;
	}
	
	env->SetShortField( *pOwner, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setShortField() %s - Exception occurred calling SetShortField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSHORTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setShortField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSHORTFIELD;
	}
	
	return SUCCESS;
}

int setStaticShortField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jshort * setValue )
{
	JNIEnv * env = pJavaClient->getEnv();
	
	//
	// Get the object class so we can find the method we need
	//
	jclass localClass = NULL;
	localClass = env->FindClass( className );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticShortField() %s - Exception occurred getting object class", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICSHORTFIELD;
	}
	if ( localClass == NULL )
	{
		SE_Printf( handle, "setStaticShortField() %s - Local class was null", fieldName );
		return ERROR_SETSTATICSHORTFIELD;
	}
	
	//
	// Get the field id
	//
	jfieldID fieldID = NULL;
	fieldID = env->GetStaticFieldID( localClass, fieldName, "S" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticShortField() %s - exception occurred getting field ID", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICSHORTFIELD;
	}
	if ( fieldID == NULL )
	{
		SE_Printf( handle, "setStaticShortField() %s - jfieldID was null", fieldName );
		return ERROR_SETSTATICSHORTFIELD;
	}
	
	env->SetStaticShortField( localClass, fieldID, *setValue );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticShortField() %s - Exception occurred calling SetStaticShortField %s", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICSHORTFIELD;
	}
	
	//
	// Delete the local class reference
	//
	env->DeleteLocalRef( localClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "setStaticShortField() %s - Exception occurred deleting local class reference", fieldName );
		exceptionOccurred( env );
		return ERROR_SETSTATICSHORTFIELD;
	}
	
	return SUCCESS;
}

int createString( SE_HANDLE * handle, JavaClient * pJavaClient, char * stringvalue, jobject * pJObject )
{
	JNIEnv * env = pJavaClient->getEnv();;	

	jstring str = NULL;
	str = env->NewStringUTF( stringvalue );
	if  ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "createString() exception - unable to create jstring" );
		exceptionOccurred( env );
		return ERROR_CREATESTRING;
	}
	if ( str == NULL )
	{
		SE_Printf( handle, "createString() - unable to create jstring for the bean name" );
		return ERROR_CREATESTRING;
	}
	
	//
	// Add the string to the JavaClient, for memory purposes
	//
	pJavaClient->addString( str );
	
	//
	// allocate the pointer
	//
	*pJObject = str;
	return SUCCESS;
}

int garbageCollection(SE_HANDLE*	handle,
					  JavaClient*	pJavaClient)
{
	if(pJavaClient->freeObjects() != 0)
	{
		return (ERROR_GARBAGECOLLECTION);
	}
	
	if(callStaticVoidFunction(handle, pJavaClient, "java/lang/System", "gc", "()V", 4, NULL) != SUCCESS)
	{
		return (ERROR_GARBAGECOLLECTION);
	}

	return (SUCCESS);	
}

int memorySavingOn( SE_HANDLE * handle,
					JavaClient * pJavaClient )
{
	pJavaClient->memorySavingOn();
	return SUCCESS;
}

int memorySavingOff( SE_HANDLE * handle,
					 JavaClient * pJavaClient )
{
	pJavaClient->memorySavingOff();
	return SUCCESS;
}

int printBoolean( SE_HANDLE * handle,
				  jboolean * printee )
{
	if ( *printee == 0 )
	{
		SE_Printf( handle, "printBoolean - false" );
		printf( "printBoolean - false\n" );
	}
	else
	{
		SE_Printf( handle, "printBoolean - true" );
		printf( "printBoolean - true\n" );
	}
	return SUCCESS;
}

int printByte( SE_HANDLE * handle,
			   jbyte * printee )
{
	SE_Printf( handle, "printByte - %d", *printee );
	printf( "printByte - %d\n", *printee );
	return SUCCESS;
}

int printChar16( SE_HANDLE * handle,
				 jchar * printee )
{
	SE_Printf( handle, "printChar16 - %c", *printee );
	printf( "printChar16 - %c\n", *printee );
	return SUCCESS;
}

int printDouble( SE_HANDLE * handle,
				 jdouble * printee )
{
	SE_Printf( handle, "printDouble - %g", *printee );
	printf( "printDouble - %g\n", *printee );
	return SUCCESS;
}

int printFloat( SE_HANDLE * handle,
				jfloat * printee )
{
	SE_Printf( handle, "printFloat - %f", *printee );
	printf( "printFloat - %f\n", *printee );
	return SUCCESS;
}

int printInt( SE_HANDLE * handle,
			  jint * printee )
{
	SE_Printf( handle, "printInt - %d", *printee );
	printf( "printInt - %d\n", *printee );
	return SUCCESS;
}

int printLong( SE_HANDLE * handle,
			   jlong * printee )
{
	SE_Printf( handle, "printLong - %ld", *printee );
	printf( "printLong - %ld\n", *printee );
	return SUCCESS;
}

int printShort( SE_HANDLE * handle,
				jshort * printee )
{
	SE_Printf( handle, "printShort - %d", *printee );
	printf( "printShort - %d\n", *printee );
	return SUCCESS;
}

int printString( SE_HANDLE * handle,
				 char * text )
{
	SE_Printf( handle, text );
	printf( "%s\n", text );
	return SUCCESS;
}

int startLoop( SE_HANDLE * handle,
			   JavaClient * pJavaClient )
{
	pJavaClient->setFailState( 0 );
	return SUCCESS;
}

int startup( SE_HANDLE * handle, JavaClient ** ppJavaClient )
{
	int setJvmCreator = 0;
	//
	// Need to create the JVM if it hasn't already been created
	//
	if ( JVM_CREATED == 0 )
	{
		int jvmCreate = createJVM( handle );
		if ( jvmCreate != SUCCESS )
		{
			JVM_CREATED = -1;
			jvmCreationState = JVM_CATASTROPHIC_FAILURE;
			return (ERROR_STARTUP);
		}
		setJvmCreator = 1;
	}
	else if ( JVM_CREATED == 1 )
	{

	}
	else if ( JVM_CREATED == -1 )
	{
		//
		// already tried to create the JVM and failed.  Just quit
		//
		return PREVIOUS_FAILURE;
	}
	//
	// Check that the jvm has been set before we do anything
	//
	if ( jvm == NULL )
	{
		return ERROR_STARTUP;
	}
	
	JavaClient *pJavaClient = 0;
	
	pJavaClient = new JavaClient();
	if ( pJavaClient == 0 )
	{		
		SE_Printf(handle,
				  "JavaConnector: Error in startup(). Out of memory.");

		printf("JavaConnector: Error in startup(). Out of memory.\n");

		return ERROR_STARTUP;
	}
	
	if ( setJvmCreator )
	{
		pJavaClient->setJvmCreator( 1 );
	}
	
	*ppJavaClient = pJavaClient;
	
	JNIEnv * env;
	jint result = jvm->AttachCurrentThread( (void**) &env, NULL );
	if ( result != 0 )
	{
		return ERROR_STARTUP;
	}

	SE_Printf(handle,
			  "JavaClient[0x%X]: Attached user to JVM.",
			  pJavaClient);

	printf("JavaClient[0x%X]: Attached user to JVM.\n",
		   pJavaClient);
	
	pJavaClient->setEnv( env );
	
	jmethodID mid = NULL;
	
	//
	// Thread myThread = java.lang.Thread.currentThread();
	//
	// We need to find the local class
	//
/*	jclass threadLocalClass = NULL;
	threadLocalClass = env->FindClass( "java/lang/Thread" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred getting thread local class in startup" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	if ( threadLocalClass == NULL )
	{
		SE_Printf( handle, "Thread local class was null in startup" );
		return ERROR_STARTUP;
	}
	
	//
	// Get the method id of the call
	//
	mid = env->GetStaticMethodID( threadLocalClass, "currentThread", "()Ljava/lang/Thread;" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "startup - exception occurred getting method ID for Thread" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	if ( mid == NULL )
	{
		SE_Printf( handle, "startup - jmethodID was null for Thread" );
		return ERROR_STARTUP;
	}
	
	//
	// Now call the function
	//
	jobject threadLocalObject;
	threadLocalObject = env->CallStaticObjectMethod( threadLocalClass, mid );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling static object method in startup" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	
	//
	// Object obj = ClassLoader.getSystemClassLoader() );
	//
	jclass classLoaderClass = NULL;
	classLoaderClass = env->FindClass( "java/lang/ClassLoader" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred getting object class in startup for ClassLoader" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	if ( classLoaderClass == NULL )
	{
		SE_Printf( handle, "Local class was null - startup ClassLoader" );
		return ERROR_STARTUP;
	}
	
	//
	// Get the method id of the call
	//
	mid = env->GetStaticMethodID( classLoaderClass, "getSystemClassLoader", "()Ljava/lang/ClassLoader;" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "startup - exception occurred getting method ID for ClassLoader" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	if ( mid == NULL )
	{
		SE_Printf( handle, "startup - jmethodID was null for ClassLoader" );
		return ERROR_STARTUP;
	}
	
	//
	// Now call the function
	//
	jobject classLoaderObject;
	classLoaderObject = env->CallStaticObjectMethod( classLoaderClass, mid );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling startup for ClassLoader" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	
	//
	// myThread.setContextClassLoader( ClassLoader )
	//
	//
	// Get the method id of the call
	//
	mid = env->GetMethodID( threadLocalClass, "setContextClassLoader", "(Ljava/lang/ClassLoader;)V" );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "startup - exception occurred getting method ID setContextClassLoader" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	if ( mid == NULL )
	{
		SE_Printf( handle, "startup - jmethodID was null for setContextClassLoader" );
		return ERROR_STARTUP;
	}
	
	//
	// Now call the function
	//
	env->CallVoidMethod( threadLocalObject, mid, threadLocalObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "Exception occurred calling callObjectFunction for setContextClassLoader" );
		exceptionOccurred( env );
		return ERROR_STARTUP;
	}
	
	//
	// Delete the thread local class
	//
	env->DeleteLocalRef( threadLocalClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "callStaticObjectFunction() - Exception occurred deleting local class reference threadLocalClass" );
		exceptionOccurred( env );
	}
	
	//
	// Delete the thread local object
	//
	env->DeleteLocalRef( threadLocalObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "callStaticObjectFunction() - Exception occurred deleting local class reference threadLocalClass" );
		exceptionOccurred( env );
	}
	
	//
	// Delete the ClassLoader class
	//
	env->DeleteLocalRef( classLoaderClass );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "callStaticObjectFunction() - Exception occurred deleting local class reference classLoaderClass" );
		exceptionOccurred( env );
	}
	
	//
	// Delete the ClassLoader object
	//
	env->DeleteLocalRef( classLoaderObject );
	if ( env->ExceptionCheck() )
	{
		SE_Printf( handle, "callStaticObjectFunction() - Exception occurred deleting local class reference classLoaderClass" );
		exceptionOccurred( env );
	}
*/	
	//
	// Add to the count of virtual users connected to the JVM
	//
	USER_COUNT++;
	
	return SUCCESS;
	
}

//
// Function header
//
int checkObjectAgainstSignature( SE_HANDLE * handle,
								 int signature,
								 int object,
								 int error,
								 int returnValue )
{
	switch ( signature )
	{
		case JAVA_BOOLEAN:
			
			if ( object == SE_INT_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_BYTE:
			
			if ( object == SE_BYTE_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_CHAR:
			
			if ( object == SE_BYTE_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_DOUBLE:
			
			if ( object == SE_DOUBLE_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_FLOAT:
			
			if ( object == SE_FLOAT_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_INT:
			
			if ( object == SE_INT_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_LONG:
			
			if ( object == SE_LONG_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_OBJECT:
			
			if ( object == SE_OPAQUE_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		case JAVA_SHORT:
			
			if ( object == SE_SHORT_T )
			{
				return SUCCESS;
			}
			else
			{
				return error;
			}
			break;
			
		default:
		
			SE_Printf( handle, "checkObjectAgainstSignature was passed nonsensical signature" );
			return error;
			
	}
}

int __createComplex( SE_HANDLE * handle,
					 char * objectName,
					 jobject * pCreated,
					 SE_INT n_argument,
					 SE_REFER *arguments )
{
	if ( n_argument < 3 )
	{
		SE_Printf( handle, "__createComplex only had %d arguments, needs 3", n_argument );
		return ERROR___CREATECOMPLEX;
	}
	
	if ( arguments[ 2 ].type != SE_OPAQUE_T )
	{
		SE_Printf( handle, "__createComplex - argument 2 should be SE_OPAQUE ([line %d])\n", __LINE__);
		return ERROR___CREATECOMPLEX;
	}
	
	JavaClient * pJavaClient = *(JavaClient **) arguments[ 2 ].pvalue;
	
	int retval = createObject( handle, pJavaClient, "java/lang/StringBuffer", pCreated, n_argument, arguments );
	
	if ( retval != SUCCESS )
	{
		return ERROR___CREATECOMPLEX;
	}
	return SUCCESS;
	
}

/**
 * This function should never be called unless env->ExceptionOccurred has been called previously
 */
void exceptionOccurred( JNIEnv * env )
{
	env->ExceptionDescribe();
	env->ExceptionClear();
	
}

int createJVM(SE_HANDLE* handle)
{
	if(jvm != NULL)
	{		
		return (SUCCESS);
	}

	const int			full_jvm_path_size = 256;
	char				p_full_jvm_path[full_jvm_path_size];
	const int			short_cp_size = 256;
	char				p_short_cp[short_cp_size];
	char*				p_jvm_str = "\\applications\\com.scapatech.java\\jre\\bin\\client\\jvm.dll";
	
	EnterCriticalSection(&m_critical_1);

	if(jvm != NULL)
	{
		LeaveCriticalSection(&m_critical_1);
		return (SUCCESS);
	}

	memset(p_full_jvm_path,
		   '\0',
		   full_jvm_path_size);
	memset(p_short_cp,
		   '\0',
		   short_cp_size);

	if(_getcwd(p_short_cp, short_cp_size) == NULL)
	{
		char* err_msg = "Java Connector: createJVM(). Error doing _getcwd().";
		printf("%s\n",
			   err_msg);
		SE_Printf(handle,
				  "%s",
				  err_msg);		
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}

	strcat(p_full_jvm_path,
		   p_short_cp);
	strcat(p_full_jvm_path,
		   p_jvm_str);	

	if((m_jvm_lib = LoadLibrary(p_full_jvm_path)) == NULL)
	{
		char* err_msg = "Java Connector: createJVM(). Error doing LoadLibrary().";
		printf("%s\n",
			   err_msg);
		SE_Printf(handle,
				  "%s",
				  err_msg);		
		LeaveCriticalSection(&m_critical_1);		
		return (FAILURE);
	}

	if((*((void **)&m_pf_create_jvm) = GetProcAddress(m_jvm_lib, "JNI_CreateJavaVM")) == NULL)
	{
		char* err_msg = "Java Connector: createJVM(). Error doing GetProcAddress().";
		printf("%s\n",
			   err_msg);
		SE_Printf(handle,
				  "%s",
				  err_msg);		
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}	

	JNIEnv * env;	
	char * file = "applications/com.scapatech.java/java.properties";
	
	
	PropertyReader* propertyReader = new PropertyReader();
	int result = 0;

	if(result = propertyReader->parseFile(file))
	{
		SE_Printf( handle, "java.properties file was in an incorrect format" );
		LeaveCriticalSection(&m_critical_1);
		return result;
	}
	
	JavaVMInitArgs vm_args;			
	const int OPTIONS_SIZE_128 = 128;
	JavaVMOption options[OPTIONS_SIZE_128];		
	int optionsNo = 0;				
	options[0].optionString = propertyReader->getClasspath();
	optionsNo++;

	if(propertyReader->getJVMArgsSize() > 0)
	{		
		PairValue** pp_jvm_args = propertyReader->getJVMArgs();

		for(int a=0; a<propertyReader->getJVMArgsSize(); ++a)
		{						
			options[optionsNo].optionString = pp_jvm_args[a]->getValue();
			optionsNo++;
		}
	}	

	int res = 0;
	vm_args.ignoreUnrecognized = JNI_TRUE;

	if(propertyReader->getJniVersion() == JNI_1_2)
	{		
		vm_args.version = 0x00010002;
	}
	else if ( propertyReader->getJniVersion() == JNI_1_4 )
	{		
		vm_args.version = 0x00010004;
	}
	else
	{		
		vm_args.version = 0x00010004;
	}

	vm_args.options = options;
	vm_args.nOptions = optionsNo;		
	
	if(((*m_pf_create_jvm)(&jvm, (void**)&env, &vm_args )) < 0)
	{
		char* err_msg = "Java Connector: createJVM(). Error doing JNI_CreateJavaVM().";
		printf("%s\n",
			   err_msg);
		SE_Printf(handle,
				  "%s",
				  err_msg);		
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}

	if(res < 0)
	{
		SE_Printf(handle, "Error creating JVM");
		printf("Error creating JVM\n");
		LeaveCriticalSection(&m_critical_1);
		return (ERROR_CREATEJVM);
	}			

	delete (propertyReader);
	LeaveCriticalSection(&m_critical_1);
	return (SUCCESS);
}

/*int createJVM( SE_HANDLE * handle )
{
	if ( jvm != NULL )
	{
		//
		// if these have already been set then we don't need to do anything
		//
		return SUCCESS;
	}
	
	JNIEnv * env;
	
	char * file = "applications/com.scapatech.java/java.properties";
	
	//
	// Create a PropertyReader and then read our java.properties file.  This will tell us 
	// our classpath and any other parameters needed by the JVM
	//
	PropertyReader * propertyReader = new PropertyReader();
	int result = 0;
	if ( result = propertyReader->parseFile( file ) )
	{
		SE_Printf( handle, "java.properties file was in an incorrect format" );
		return result;
	}
	
	JavaVMInitArgs vm_args;
			
	const int OPTIONS_SIZE_128 = 128;

	JavaVMOption options[OPTIONS_SIZE_128];	

	//
	// optionsNo is a count of the number of options the JVM will need.  
	//
	int optionsNo = 0;	

	//
	// Get the classpath
	//		
	options[0].optionString = propertyReader->getClasspath();
	optionsNo++;

	if(propertyReader->getJVMArgsSize() > 0)
	{		
		PairValue** pp_jvm_args = propertyReader->getJVMArgs();

		for(int a=0; a<propertyReader->getJVMArgsSize(); ++a)
		{						
			options[optionsNo].optionString = pp_jvm_args[a]->getValue();
			optionsNo++;
		}
	}	

	int res = 0;
	vm_args.ignoreUnrecognized = JNI_TRUE;
	if ( propertyReader->getJniVersion() == JNI_1_2 )
	{
		//printf( "\nJNI 1.2 is chosen.\n" );
		vm_args.version = 0x00010002;
	}
	else if ( propertyReader->getJniVersion() == JNI_1_4 )
	{
		//printf( "\nJNI 1.4 is chosen.\n" );
		vm_args.version = 0x00010004;
	}
	else
	{
		//
		// as a default, we will use jni 1.4
		//
		//printf( "\nJNI 1.4 is chosen by default.\n" );
		vm_args.version = 0x00010004;
	}

	vm_args.options = options;
	vm_args.nOptions = optionsNo;
	
	res = JNI_CreateJavaVM( &jvm, (void**)&env, &vm_args );
	
	if(res < 0)
	{
		SE_Printf(handle, "Error creating JVM");
		printf("Error creating JVM\n");
		return (ERROR_CREATEJVM);
	}
	
	//res = jvm->AttachCurrentThread( (void**) &env, NULL );
	//if ( res < 0 )
	//{
	//	printf( "Could not attach the current thread" );
	//	exceptionOccurred( env );
	//	return ERROR_CREATEJVM;
	//}

	
	delete (propertyReader);	

	return (SUCCESS);
}*/

/**
 * Destroys the JVM
 */
/*void destroyJVM( void * dummy )
{
	if ( jvm == NULL )
	{
		return;
	}
	else
	{
		jvm->DestroyJavaVM();
		jvm = NULL;
	}
	return;
}*/

/**
 * Detaches the current thread from the JVM
 */
void	detachCurrentThread( void * dummy )
{
	int ret = jvm->DetachCurrentThread();
}

int endMainLoopOnFirstFail(SE_HANDLE*	handle,
						   JavaClient*	p_java_client,
						   jboolean*	p_booly)
{
	if(*p_booly == 0)
	{
		(*p_java_client).setEndState(0);
	}
	else
	{
		(*p_java_client).setEndState(1);
	}

	return (SUCCESS);
}

//
// Beginning of connector-specific functions
//
