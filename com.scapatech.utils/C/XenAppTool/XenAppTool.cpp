#include "XenAppTool.h"

static JavaVM * m_jvm;

static HMODULE					m_jvm_lib;
static CRITICAL_SECTION		m_critical_1;

static jclass m_xenapptool_java_class;
static jmethodID m_get_ica_file_mid;

typedef jint (WINAPI *JNI_CreateJavaVM_t)(JavaVM** pp_vm, void** pp_env, void* p_args);
static JNI_CreateJavaVM_t		m_pf_create_jvm;

typedef jint (WINAPI *JNI_GetDefaultJavaVMInitArgs_t)(void* p_args);
static JNI_GetDefaultJavaVMInitArgs_t		m_pf_get_default_jvm_args;
	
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

		case (DLL_PROCESS_DETACH):			
		{
			DeleteCriticalSection(&m_critical_1);
			break;
		}
	}

	return (TRUE);
}
	
extern "C" __declspec(dllexport) LPCTSTR Go(LPCTSTR hostname, 
									  LPCTSTR user,
									  LPCTSTR passwd, 
									  LPCTSTR domain, 
									  BOOL useSSL, 
									  LPCTSTR citrixAppName,
									  LPCTSTR citrixAppFriendlyName, 
									  LPCTSTR icaFile,
									  LPCTSTR res,
									  int action,
									  BOOL verbose,
									  int retries,
									  int delay,
									  LPCTSTR replace,
									  LPCTSTR home)
{	
	if(createJVM()){
		return NULL;
	}

	JNIEnv * env;

	if(m_jvm->AttachCurrentThread( (void**) &env, NULL ) < 0){
		char* err_msg = "XenAppTool: Go(). Error doing AttachCurrentThread().";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_hostname = env->NewStringUTF( hostname );

	if  ( java_hostname == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for hostname.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_user = env->NewStringUTF( user );

	if  ( java_user == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for user.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_passwd = env->NewStringUTF( passwd );

	if  (java_passwd == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for passwd.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_domain = env->NewStringUTF( domain );

	if  ( java_domain == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for domain.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_citrixAppName = env->NewStringUTF( citrixAppName );

	if  (java_citrixAppName == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for citrixAppName.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_citrixAppFriendlyName = env->NewStringUTF( citrixAppFriendlyName );

	if  ( java_citrixAppFriendlyName==NULL)
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for citrixAppFriendlyName.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_icaFile = env->NewStringUTF( icaFile );

	if  (java_icaFile==NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for icaFile.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_res = env->NewStringUTF( res );

	if  (java_res==NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for res.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jint java_action = (jint)action;

	jint java_retries = (jint)retries;

	jint java_delay = (jint)delay;

	jstring java_replace = env->NewStringUTF( replace );

	if  ( java_replace == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for replace.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	jstring java_home = env->NewStringUTF( home );

	if  ( java_replace == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing NewStringUTF() for home.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	if(m_get_ica_file_mid == NULL)
	{
		EnterCriticalSection(&m_critical_1);

		if(m_get_ica_file_mid == NULL)
		{
			m_xenapptool_java_class = env->FindClass("com/scapatech/utils/XenAppTool");

			if  ( m_xenapptool_java_class==NULL)
			{
				if(env->ExceptionCheck()){
				env->ExceptionDescribe();
				env->ExceptionClear();
			}
				char* err_msg = "XenAppTool: Go(). Error doing FindClass().";
				printf("%s\n",
					   err_msg);
				LeaveCriticalSection(&m_critical_1);
				return NULL;
			}

			m_get_ica_file_mid = env->GetStaticMethodID( m_xenapptool_java_class, "go", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZIILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;" );

			if  ( m_get_ica_file_mid==NULL )
			{
				if(env->ExceptionCheck()){
				env->ExceptionDescribe();
				env->ExceptionClear();
			}
				char* err_msg = "XenAppTool: Go(). Error doing GetStaticMethodID().";
				printf("%s\n",
					   err_msg);
				LeaveCriticalSection(&m_critical_1);
				return NULL;
			}
		}

		LeaveCriticalSection(&m_critical_1);
	}

	jstring rtn = (jstring)env->CallStaticObjectMethod(m_xenapptool_java_class, m_get_ica_file_mid,
		java_hostname,
		java_user,
		java_passwd,
		java_domain,
		useSSL ? JNI_TRUE : JNI_FALSE,
		java_citrixAppName,
		java_citrixAppFriendlyName,
		java_icaFile,
		java_res,
		java_action,
		verbose ? JNI_TRUE : JNI_FALSE,
		java_retries,
		java_delay,
		java_replace,
		java_home);

	if  ( rtn == NULL || env->ExceptionCheck() )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing CallStaticObjectMethod().";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	LPCTSTR icaChars = env->GetStringUTFChars(rtn, JNI_FALSE);

	if  ( icaChars == NULL )
	{
		if(env->ExceptionCheck()){
			env->ExceptionDescribe();
			env->ExceptionClear();
		}
		char* err_msg = "XenAppTool: Go(). Error doing GetStringUTFChars() to get icaChars.";
		printf("%s\n",
			   err_msg);
		return NULL;
	}

	env->DeleteLocalRef(rtn);

	env->ReleaseStringUTFChars(java_hostname, hostname);
	env->ReleaseStringUTFChars(java_user, user);
	env->ReleaseStringUTFChars(java_passwd, passwd);
	env->ReleaseStringUTFChars(java_domain, domain);
	env->ReleaseStringUTFChars(java_citrixAppName, citrixAppName);
	env->ReleaseStringUTFChars(java_citrixAppFriendlyName, citrixAppFriendlyName);
	env->ReleaseStringUTFChars(java_icaFile, icaFile);
	env->ReleaseStringUTFChars(java_res, res);
	env->ReleaseStringUTFChars(java_replace, replace);
	env->ReleaseStringUTFChars(java_home, home);

	if(m_jvm->DetachCurrentThread() < 0){
		char* err_msg = "XenAppTool: Go(). Error doing DetachCurrentThread().";
		printf("%s\n",
			   err_msg);
	}

	return icaChars;
}

int createJVM()
{
	if(m_jvm != NULL)
	{		
		return (FALSE);
	}
	
	EnterCriticalSection(&m_critical_1);

	if(m_jvm != NULL)
	{
		LeaveCriticalSection(&m_critical_1);
		return (FALSE);
	}	

	if((m_jvm_lib = LoadLibrary(".\\jdk1.7.0_01\\jre\\bin\\client\\jvm.dll")) == NULL)
	{
		char* err_msg = "XenAppTool: createJVM(). Error doing LoadLibrary().";
		printf("%s\n",
			   err_msg);
				
		LeaveCriticalSection(&m_critical_1);		
		return (TRUE);
	}

	if((*((void **)&m_pf_create_jvm) = GetProcAddress(m_jvm_lib, "JNI_CreateJavaVM")) == NULL)
	{
		char* err_msg = "XenAppTool: createJVM(). Error doing GetProcAddress() for JNI_CreateJavaVM().";
		printf("%s\n",
			   err_msg);
				
		LeaveCriticalSection(&m_critical_1);
		return (TRUE);
	}

	if((*((void **)&m_pf_get_default_jvm_args) = GetProcAddress(m_jvm_lib, "JNI_GetDefaultJavaVMInitArgs")) == NULL)
	{
		char* err_msg = "XenAppTool: createJVM(). Error doing GetProcAddress() for JNI_GetDefaultJavaVMInitArgs().";
		printf("%s\n",
			   err_msg);
				
		LeaveCriticalSection(&m_critical_1);
		return (TRUE);
	}

	JNIEnv * env;	
	JavaVMInitArgs vm_args;		
	JavaVMOption options[1];		
	int optionsNo = 0;				
		
	vm_args.version = JNI_VERSION_1_4;

	if(((*m_pf_get_default_jvm_args)(&vm_args )) < 0)
	{
		char* err_msg = "Java Connector: createJVM(). Error doing JNI_GetDefaultJavaVMInitArgs().";
		printf("%s\n",
			   err_msg);
				
		LeaveCriticalSection(&m_critical_1);
		return (TRUE);
	}

	options[0].optionString = "-Djava.class.path=..\\com.scapatech.utils\\bin;.\\runtime\\utils.jar;.\\runtime\\commons-codec-1.15.jar;.\\runtime\\commons-logging-1.2.jar;.\\runtime\\httpclient-4.5.13.jar;.\\runtime\\httpclient-cache-4.5.13.jar;.\\runtime\\httpcore-4.4.15.jar;.\\runtime\\httpmime-4.5.13.jar;";
	optionsNo++;

	vm_args.options = options;
	vm_args.nOptions = optionsNo;

	if(((*m_pf_create_jvm)(&m_jvm, (void**)&env, &vm_args )) < 0)
	{
		char* err_msg = "Java Connector: createJVM(). Error doing JNI_CreateJavaVM().";
		printf("%s\n",
			   err_msg);
				
		LeaveCriticalSection(&m_critical_1);
		return (TRUE);
	}

	LeaveCriticalSection(&m_critical_1);
	return (FALSE);
}
