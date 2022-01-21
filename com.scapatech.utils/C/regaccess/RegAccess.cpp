#include "RegAccess.h"
#include "windows.h"

#define SN_REG_ERROR_NONE		0
#define SN_REG_ERROR_BADKEY		1
#define SN_REG_ERROR_SET		2
#define SN_REG_ERROR_USAGE		3

JNIEXPORT jint JNICALL Java_com_scapatech_utils_Utilities_getValue(	JNIEnv * env, jobject, jobject jregacc) 
{
	int rtrn = 1;
	HKEY hkScapa;
	char valueStr[1024], err[1024];
	DWORD sz = sizeof(valueStr);
	DWORD type;
	DWORD valueInt;
	
	// Get the class for the RegistryAccessor object
	jclass regacc = env->GetObjectClass(jregacc);

	// Get the RegistryAccessor callback methods we need
	jmethodID setErrorMID = env->GetMethodID(regacc, "setError", "(Ljava/lang/String;)V");
	jmethodID getKeyMID = env->GetMethodID(regacc, "getKey", "()Ljava/lang/String;");
	jmethodID getNameMID = env->GetMethodID(regacc, "getName", "()Ljava/lang/String;");
	jmethodID setValueMID = env->GetMethodID(regacc, "setValue", "(Ljava/lang/String;)V");
	
	// Check all the callback methods were found ok
	if (setErrorMID != 0 && getKeyMID != 0 && getNameMID != 0 && setValueMID != 0)
	{
		// Query the RegistryAccessor object for the registry path
		jstring jkey = (jstring) env->CallObjectMethod(jregacc, getKeyMID);
		const char * key = env->GetStringUTFChars(jkey, 0);

		// Open the registry path for reading
		if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, key, 0, KEY_READ, &hkScapa) == ERROR_SUCCESS)
		{
			// Query the RegistryAccessor object for the name of the value we want
			jstring jname = (jstring) env->CallObjectMethod(jregacc, getNameMID);
			const char * name = env->GetStringUTFChars(jname, 0);

			// Read the type of the registry value
			if (RegQueryValueEx(hkScapa, name, NULL, &type, NULL, NULL) == ERROR_SUCCESS)
			{
				if (type == REG_SZ)
				{
					// Read the registry value
					if (RegQueryValueEx(hkScapa, name, NULL, NULL, (LPBYTE) valueStr, &sz) == ERROR_SUCCESS)
					{
						// Write the registry key's value into the RegistryAccessor object 
						env->CallVoidMethod(jregacc, setValueMID, env->NewStringUTF(valueStr));

						// Set the return value to indicate success
						rtrn = 0;
					}
					else
					{
						// Could not read the required registry value
						sprintf(err, "Could not read registry key \"HKLM\\%s\\%s\"", key, name);
						env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
					}
				}
				else if (type == REG_DWORD)
				{
					// Read the registry value
					if (RegQueryValueEx(hkScapa, name, NULL, NULL, (LPBYTE)&valueInt, &sz) == ERROR_SUCCESS)
					{
						// Convert the DWORD to a char*
						sprintf(valueStr, "%d", valueInt);

						// Write the registry key's value into the RegistryAccessor object 
						env->CallVoidMethod(jregacc, setValueMID, env->NewStringUTF(valueStr));

						// Set the return value to indicate success
						rtrn = 0;
					}
					else
					{
						// Could not read the required registry value
						sprintf(err, "Could not read registry key \"HKLM\\%s\\%s\"", key, name);
						env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
					}
				}
				else
				{
					// Could not read the required registry value - unsupported type
					sprintf(err, "Could not read registry key \"HKLM\\%s\\%s\".\nScapa's RegAccess dll can only read values of type REG_SZ and REG_DWORD", key, name);
					env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
				}
			}

			// Clean up the name string
			env->ReleaseStringUTFChars(jname, name);
		}
		else
		{
			// Could not open the required registry key
			sprintf(err, "Could not open registry key \"HKLM\\%s\" for reading.", key);
			env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
		}

		// Clean up the path string
		env->ReleaseStringUTFChars(jkey, key);
	}

	// Close the registry
	(void) RegCloseKey(hkScapa);

	return (jint)rtrn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_utils_Utilities_setValue(	JNIEnv * env, jobject, jobject jregacc) 
{
	int rtrn = 1;
	HKEY hkScapa;
	char err[1024];
	
	// Get the class for the RegistryAccessor object
	jclass regacc = env->GetObjectClass(jregacc);

	// Get the RegistryAccessor callback methods we need
	jmethodID setErrorMID = env->GetMethodID(regacc, "setError", "(Ljava/lang/String;)V");
	jmethodID getKeyMID = env->GetMethodID(regacc, "getKey", "()Ljava/lang/String;");
	jmethodID getNameMID = env->GetMethodID(regacc, "getName", "()Ljava/lang/String;");
	jmethodID getValueMID = env->GetMethodID(regacc, "getValue", "()Ljava/lang/String;");

	// Check all the callback methods were found ok
	if (setErrorMID != 0 && getKeyMID != 0 && getNameMID != 0 && getValueMID != 0)
	{
		// Query the RegistryAccessor object for the registry path
		jstring jkey = (jstring) env->CallObjectMethod(jregacc, getKeyMID);
		const char * key = env->GetStringUTFChars(jkey, 0);

		// Open the registry path for writing (create it if necessary) 
		if (RegCreateKeyEx(HKEY_LOCAL_MACHINE, key, 0, NULL, REG_OPTION_NON_VOLATILE, KEY_WRITE, NULL, &hkScapa, NULL) == ERROR_SUCCESS)
		{
			// Query the RegistryAccessor object for the name of the registry value we want to set
			jstring jname = (jstring) env->CallObjectMethod(jregacc, getNameMID);
			const char * name = env->GetStringUTFChars(jname, 0);

			// Query the RegistryAccessor object for the actual value we want to write into the registry
			jstring jvalue = (jstring) env->CallObjectMethod(jregacc, getValueMID);
			const char * value = env->GetStringUTFChars(jvalue, 0);

			if (RegSetValueEx(hkScapa, name, 0, REG_SZ, (CONST BYTE *)value, strlen(value)) == ERROR_SUCCESS)
			{
				// Set the return value to indicate success
				rtrn = 0;
			}
			else
			{
				// Could not write the required registry value
				sprintf(err, "Could not write value \"%s\" into registry key \"HKLM\\%s\\%s\"", value, key, name);
				env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
			}

			// Clean up the name and value strings
			env->ReleaseStringUTFChars(jname, name);
			env->ReleaseStringUTFChars(jvalue, value);
		}
		else
		{
			// Could not open/create the required registry key
			sprintf(err, "Could not open/create registry key \"HKLM\\%s\" for writing.", key);
			env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
		}

		// Clean up the path string
		env->ReleaseStringUTFChars(jkey, key);
	}

	// Close the registry
	(void) RegCloseKey(hkScapa);

	return (jint)rtrn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_utils_Utilities_deleteValue(JNIEnv * env, jobject, jobject jregacc) 
{
	int rtrn = 1;
	HKEY hkScapa;
	char err[1024];
	
	// Get the class for the RegistryAccessor object
	jclass regacc = env->GetObjectClass(jregacc);

	// Get the RegistryAccessor callback methods we need
	jmethodID setErrorMID = env->GetMethodID(regacc, "setError", "(Ljava/lang/String;)V");
	jmethodID getKeyMID = env->GetMethodID(regacc, "getKey", "()Ljava/lang/String;");
	jmethodID getNameMID = env->GetMethodID(regacc, "getName", "()Ljava/lang/String;");
	
	// Check all the callback methods were found ok
	if (setErrorMID != 0 && getKeyMID != 0 && getNameMID != 0)
	{
		// Query the RegistryAccessor object for the registry path
		jstring jkey = (jstring) env->CallObjectMethod(jregacc, getKeyMID);
		const char * key = env->GetStringUTFChars(jkey, 0);

		// Open the registry path
		if (RegOpenKeyEx(HKEY_LOCAL_MACHINE, key, 0, KEY_ALL_ACCESS, &hkScapa) == ERROR_SUCCESS)
		{
			// Query the RegistryAccessor object for the name of the value we want
			jstring jname = (jstring) env->CallObjectMethod(jregacc, getNameMID);
			const char * name = env->GetStringUTFChars(jname, 0);

			if (RegDeleteValue(hkScapa, name) == ERROR_SUCCESS)
			{
				// Set the return value to indicate success
				rtrn = 0;
			}

			// Clean up the name string
			env->ReleaseStringUTFChars(jname, name);
		}
		else
		{
			// Could not open the required registry key
			sprintf(err, "Could not open registry key \"HKLM\\%s\" for deletion.", key);
			env->CallVoidMethod(jregacc, setErrorMID, env->NewStringUTF(err));
		}

		// Clean up the path string
		env->ReleaseStringUTFChars(jkey, key);
	}

	// Close the registry
	(void) RegCloseKey(hkScapa);

	return (jint)rtrn;
}

JNIEXPORT jint JNICALL Java_com_scapatech_utils_Utilities_getWindowsError(JNIEnv* env, jobject, jobject jweacc) 
{
	int rtrn = 1;
	
	// Get the class for the WindowsErrorAccessor object
	jclass weacc = env->GetObjectClass(jweacc);

	// Get the RegistryAccessor callback methods we need
	jmethodID getCodeMID = env->GetMethodID(weacc, "getCode", "()I");
	jmethodID setValueMID = env->GetMethodID(weacc, "setValue", "(Ljava/lang/String;)V");
	jmethodID setErrorMID = env->GetMethodID(weacc, "setError", "(Ljava/lang/String;)V");

	// Check all the callback methods were found ok
	if (getCodeMID != 0 && setValueMID != 0 && setErrorMID != 0)
	{
		jint code = (jint) env->CallObjectMethod(jweacc, getCodeMID);

		if (code == 0)
		{
			env->CallVoidMethod(jweacc, setValueMID, env->NewStringUTF(""));		
		}
		else
		{
			LPTSTR lpMsgBuf;

			if (FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM | FORMAT_MESSAGE_IGNORE_INSERTS, NULL, code, MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), (LPTSTR) &lpMsgBuf, 0, NULL))
			{
				env->CallVoidMethod(jweacc, setValueMID, env->NewStringUTF(lpMsgBuf));		
				LocalFree(lpMsgBuf);
			}
			else
			{
				char valueStr[64];
				sprintf(valueStr, "Unrecognised windows error code: %d\0", code);

				env->CallVoidMethod(jweacc, setValueMID, env->NewStringUTF(valueStr));		
			}
		}

		rtrn = 0;
	}

	return (jint)rtrn;
}

