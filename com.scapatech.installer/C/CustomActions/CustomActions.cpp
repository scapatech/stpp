#include "stdafx.h"

//
// These strings uniquely identify the various public 'sub-functions' accessible through the single dll entry point function; ScapaCA
//
static WCHAR AMENDFILE[]				= L"AmendFile";
static WCHAR INSTALLCONNECTOR[]			= L"InstallConnector";
static WCHAR INSTALLSERVICE[]			= L"InstallService";
static WCHAR UNINSTALLSERVICE[]			= L"UninstallService";
static WCHAR INSTALLWEBCLI[]			= L"InstallWebClient";
static WCHAR INSTALLJAVACLI[]			= L"InstallJavaClient";
static WCHAR INSTALLCONSOLE[]			= L"InstallConsole";
static WCHAR INSTALLTHINCLIENTCLI[]		= L"InstallThinClientClient";
static WCHAR INSTALLTHINCLIENTICACLI[]	= L"InstallThinClientICAClient";
//
// Some commonly used strings
//
static char mbsCorePlugin[] = "scapatools\\eclipse\\plugins\\com.scapatech.hyades.core_";
static char mbsUtilsPlugin[] = "scapatools\\eclipse\\plugins\\com.scapatech.utils_";
static char mbsSdomPlugin[] = "scapatools\\eclipse\\plugins\\com.scapatech.sdom_";

UINT BoostRegexReplace(char* callingMethod, char* source, char* replaced, unsigned int* capacity, char* regex, char* replacement, bool case_insensitive)
{
	bool result = 1;
	std::string ss_source(source);
	std::string ss_replacement(replacement);
	boost::regex re(regex);
	boost::regex ire(regex, boost::regex::icase);
	std::string ss_result;

	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 24);

	sprintf(methodDesc, "%s::BoostRegexReplace\0", callingMethod);

	WcaLog(LOGMSG_STANDARD, "%s - Started - Regx-\"%s\" - Repl-\"%s\"", methodDesc, regex, replacement);

	ss_result = boost::regex_replace(ss_source, case_insensitive ? ire : re, ss_replacement);

	if (ss_result.size() <= *capacity)
	{
		sprintf(replaced, "%s\0", ss_result.c_str());

		result = S_OK;
	}

	*capacity = (unsigned int)ss_result.size();

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(methodDesc);

	return result;
}

UINT readFile(char* callingMethod, char* filepath, int* len, char** content)
{
	UINT result = 1;
	FILE* infile = nullptr;
	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 16);

	sprintf(methodDesc, "%s::readFile\0", callingMethod);
	
	WcaLog(LOGMSG_STANDARD, "%s - Started - File-\"%s\"", methodDesc, filepath);

	if ((infile = fopen(filepath, "r")) != nullptr)
	{
		int bufsiz = 1000;
		int bufptr = 0;
		int read = fgetc(infile);

		*content = (char*)realloc(*content, sizeof(char) * bufsiz);

		while (read != EOF)
		{
			(*content)[bufptr++] = read;

			if (bufptr == bufsiz)
			{
				bufsiz += 1000;
				*content = (char*)realloc(*content, sizeof(char) * bufsiz);
			}

			read = fgetc(infile);
		}

		(*content)[bufptr] = '\0';
		*len = bufptr;

		fclose(infile);

		result = S_OK;
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(methodDesc);

	return result;
}

UINT writeFile(char* callingMethod, char* filepath, char* content)
{
	UINT result = 1;
	FILE *f = nullptr;
	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 16);

	sprintf(methodDesc, "%s::writeFile\0", callingMethod);

	WcaLog(LOGMSG_STANDARD, "%s - Started - File-\"%s\"", methodDesc, filepath);

	if ((f = fopen(filepath, "w")) != nullptr)
	{
		fputs(content, f);
		fclose(f);

		result = S_OK;
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(methodDesc);

	return result;
}

UINT runCommand(char* callingMethod, char* cmd)
{
	UINT result = 1;
	STARTUPINFOA si;
	PROCESS_INFORMATION pi;
	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 16);

	sprintf(methodDesc, "%s::runCommand\0", callingMethod);

	WcaLog(LOGMSG_STANDARD, "%s - Started - Command-\"%s\"", methodDesc, cmd);

	memset(&si, 0, sizeof(STARTUPINFOA));
	si.cb = sizeof(si);

	if (CreateProcessA(nullptr, cmd, nullptr, nullptr, TRUE, CREATE_DEFAULT_ERROR_MODE, nullptr, nullptr, &si, &pi))
	{
		result = WaitForSingleObject(pi.hProcess, INFINITE) == WAIT_OBJECT_0 ? S_OK : 2;

		CloseHandle(pi.hProcess);
		CloseHandle(pi.hThread);

		WcaLog(LOGMSG_STANDARD, "%s - Succeeded", methodDesc);
	}
	else
		WcaLog(LOGMSG_STANDARD, "%s - Failed - ErrorCode: %lu", methodDesc, GetLastError());
	
	free(methodDesc);

	return result;
}

UINT amendString(char* callingMethod, char* source, char* regex, char* replacement, char** replaced)
{
	UINT result = 1;
	unsigned int precapacity = strlen(source) * 2;
	unsigned int capacity = precapacity;
	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 16);

	sprintf(methodDesc, "%s::amendString\0", callingMethod);

	WcaLog(LOGMSG_STANDARD, "%s - Started - Regex-\"%s\"", methodDesc, regex);

	*replaced = (char*)realloc(*replaced, sizeof(char) * capacity);

	if ((result = BoostRegexReplace(methodDesc, source, *replaced, &capacity, regex, replacement, true)) != S_OK)
		if (capacity > precapacity)
		{
			WcaLog(LOGMSG_STANDARD, "%s - RequiredCapacity-%d greater than ProvidedCapacity-%d - Trying again...", methodDesc, capacity, precapacity);

			*replaced = (char*)realloc(*replaced, sizeof(char) * (capacity+1));

			result = BoostRegexReplace(methodDesc, source, *replaced, &capacity, regex, replacement, true);
		}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");
	free(methodDesc);

	return result;
}

UINT amendFile(char* callingMethod, char* file, char* regex, char* replacement)
{
	UINT result = 1;
	char* content = nullptr;
	int len = 0;
	char* methodDesc = (char*)malloc(sizeof(char) * strlen(callingMethod) + 16);

	sprintf(methodDesc, "%s::amendFile\0", callingMethod);

	WcaLog(LOGMSG_STANDARD, "%s - Started", methodDesc);

	if (readFile(methodDesc, file, &len, &content) == S_OK)
	{
		char* replaced = nullptr;

		if ((result = amendString(methodDesc, content, regex, replacement, &replaced)) == S_OK)
			result = writeFile(methodDesc, file, replaced) == S_OK ? S_OK : 3;

		free(replaced);
	}

	free(content);

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	return result;
}

UINT getRegistryValue(char* callingMethod, HKEY key, char*keyDesc, char* path, char *name, char** val)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(keyDesc) + strlen(path) + strlen(name) + 36));
	UINT retval = 1;
	HKEY hk = nullptr;
	LONG result;

	sprintf(methodDesc, "%s::getRegistryValue(%s\\%s\\%s)\0", callingMethod, keyDesc, path, name);

	if ((result = RegOpenKeyExA(key, path, 0, KEY_READ, &hk)) == ERROR_SUCCESS)
	{
		DWORD sz = 0;
		DWORD type;

		if ((result = RegQueryValueExA(hk, name, nullptr, &type, nullptr, &sz)) == ERROR_SUCCESS)
		{
			WcaLog(LOGMSG_VERBOSE, "%s - Type:%s - Size:%lu", methodDesc, type == REG_DWORD ? "REG_DWORD" : "REG_SZ", sz);

			if (type == REG_SZ || type == REG_MULTI_SZ)
			{
				*val = (char*)realloc(*val, sizeof(char) * sz);

				if ((result = RegQueryValueExA(hk, name, nullptr, &type, (LPBYTE)*val, &sz)) == ERROR_SUCCESS)
					retval = S_OK;
				else
					WcaLog(LOGMSG_STANDARD, "%s - RegQueryValueEx() Failed - ErrorCode: %lu", methodDesc, result);
			}
			else if (type == REG_DWORD)
			{
				DWORD ival = 0;

				if ((result = RegQueryValueExA(hk, name, nullptr, &type, (LPBYTE)&ival, &sz)) == ERROR_SUCCESS)
				{
					*val = (char*)realloc(*val, sizeof(char) * 16);
					sprintf(*val, "%d\0", ival);
					retval = S_OK;
				}
				else
					WcaLog(LOGMSG_STANDARD, "%s - RegQueryValueEx() Failed - ErrorCode: %lu", methodDesc, result);
			}
			else
				WcaLog(LOGMSG_STANDARD, "%s - Unsupported registry value type:%lu", methodDesc, type);
		}
		else
			WcaLog(LOGMSG_STANDARD, "%s - RegQueryValueEx() Failed - ErrorCode: %lu", methodDesc, result);

		if (retval == S_OK)
			WcaLog(LOGMSG_STANDARD, "%s - Succeeded - Type:%s - Size:%lu - Value:\"%s\"", methodDesc, type == REG_DWORD ? "REG_DWORD" : "REG_SZ", sz, *val);

		RegCloseKey(hk);
	}
	else
		WcaLog(LOGMSG_STANDARD, "%s - RegOpenKeyEx() Failed - ErrorCode: %lu", methodDesc, result);

	free(methodDesc);

	return retval;
}

UINT installWebClient(char* connector, char* installDir, char* version)
{
	/*
	CAPTURE#WEB_TARGET_PROXY_HOST#
	CAPTURE#WEB_TARGET_PROXY_PORT#

	REPLAY#WEB_SSL#C:\ProgramData\Scapa\Web\Certificates\

	CAPTURE#WEB_DEBUG_FILE_URI_CAPTURE#"C:\ProgramData\Scapa\Web\Capture"

	CAPTURE#WEB_KEYSTORE#"C:\ProgramData\Scapa\Web\Certificates\scapa_key_store.jks"

	CAPTURE#WEB_KEYSTORE_CACERTS#"C:\Program Files (x86)\Scapa Platform\eclipse\jre\lib\security\cacerts"
	*/

	UINT result = 1;
	char allusersprofile[MAX_PATH];
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(connector) + 48));
	char* propertiesfile = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + + strlen(version) + (strlen(connector)*2) + 64));
	char allusersFolder[16];

	sprintf(methodDesc, "installWebClient(com.scapatech.generic.%s)\0", connector);

	if (_stricmp(connector, "web") == 0)
		sprintf(allusersFolder, "Web\0");
	else if (_stricmp(connector, "http_1_1") == 0)
		sprintf(allusersFolder, "HTTP_1_1\0");
	else
		sprintf(allusersFolder, "Unknown\0");

	WcaLog(LOGMSG_VERBOSE, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_VERBOSE, "%s - Version-\"%s\"", methodDesc, version);

	sprintf(propertiesfile, "%s%s%s\\applications\\com.scapatech.generic.%s\\%s.properties\0", installDir, mbsCorePlugin, version, connector, connector);
	WcaLog(LOGMSG_VERBOSE, "%s - PropertiesFile-\"%s\"", methodDesc, propertiesfile);

	memset(allusersprofile, 0, MAX_PATH);

	if ((result = GetEnvironmentVariableA("PROGRAMDATA", allusersprofile, MAX_PATH)) == 0)
		result = GetEnvironmentVariableA("ALLUSERSPROFILE", allusersprofile, MAX_PATH);

	if (result > 0)
	{
		if (result < MAX_PATH)
		{
			char keyPrefix[8];
			char regPath[] = "SOFTWARE\\Microsoft\\Windows\\CurrentVersion\\Internet Settings";
			char* regex = (char*)malloc(sizeof(char) * 128);
			char* buf = nullptr;
			char* bad = nullptr;
			BOOL proxyEnabled = FALSE;
			HKEY internetSettingsKey = HKEY_LOCAL_MACHINE;
			char internetSettingsKeyDesc[] = "HKLM";

			memset(keyPrefix, 0, 8);

			if (_stricmp(connector, "web") == 0)
				sprintf(keyPrefix, "WEB_\0");

			if (getRegistryValue(methodDesc, internetSettingsKey, internetSettingsKeyDesc, regPath, "ProxyEnable", &buf) == S_OK)
				proxyEnabled = _stricmp(buf, "1") == 0;
			else
			{
				internetSettingsKey = HKEY_CURRENT_USER;
				sprintf(internetSettingsKeyDesc, "HKCU");

				if (getRegistryValue(methodDesc, internetSettingsKey, internetSettingsKeyDesc, regPath, "ProxyEnable", &buf) == S_OK)
					proxyEnabled = _stricmp(buf, "1") == 0;
			}

			WcaLog(LOGMSG_VERBOSE, "%s - ProxyServer is %senabled in Internet Settings", methodDesc, proxyEnabled?"":"not ");

			if (proxyEnabled)
			{
				if (getRegistryValue(methodDesc, internetSettingsKey, internetSettingsKeyDesc, regPath, "ProxyServer", &buf) == S_OK)
				{
					if (strlen(buf) > 0)
					{
						char* proxyHost = nullptr;
						char* proxyPort = nullptr;
						char* colon = strstr(buf, ":");

						if (colon == nullptr)
						{
							proxyHost = (char*)malloc(sizeof(char) * (strlen(buf) + 1));
							sprintf(proxyHost, "%s\0", buf);

							proxyPort = (char*)malloc(sizeof(char) * 3);
							sprintf(proxyPort, "80\0");
						}
						else
						{
							int hostlen = colon - buf;
							int portlen = strlen(buf) - (hostlen + 1);

							proxyHost = (char*)malloc(sizeof(char) * (hostlen + 1));
							memset(proxyHost, 0, hostlen + 1);
							memcpy(proxyHost, buf, hostlen);

							proxyPort = (char*)malloc(sizeof(char) * (portlen + 1));
							memset(proxyPort, 0, portlen + 1);
							memcpy(proxyPort, colon + sizeof(char), portlen);
						}
						
						//
						//	CAPTURE#WEB_TARGET_PROXY_HOST#
						//
						sprintf(regex, "CAPTURE#%sTARGET_PROXY_HOST#(.*?)$\0", keyPrefix);
						WcaLog(LOGMSG_VERBOSE, "%s - ProxyHost_Regx-\"%s\"", methodDesc, regex);

						buf = (char*)realloc(buf, sizeof(char) * (strlen(keyPrefix) + strlen(proxyHost) + 36));
						sprintf(buf, "CAPTURE#%sTARGET_PROXY_HOST#%s\0", keyPrefix, proxyHost);

						WcaLog(LOGMSG_VERBOSE, "%s - ProxyHost_Repl-\"%s\"", methodDesc, buf);

						if (amendFile(methodDesc, propertiesfile, regex, buf) == S_OK)
						{
							//
							//	CAPTURE#WEB_TARGET_PROXY_PORT#
							//
							sprintf(regex, "CAPTURE#%sTARGET_PROXY_PORT#(.*?)$\0", keyPrefix);
							WcaLog(LOGMSG_VERBOSE, "%s - ProxyPort_Regx-\"%s\"", methodDesc, regex);

							buf = (char*)realloc(buf, sizeof(char) * (strlen(keyPrefix) + strlen(proxyPort) + 36));
							sprintf(buf, "CAPTURE#%sTARGET_PROXY_PORT#%s\0", keyPrefix, proxyPort);

							WcaLog(LOGMSG_VERBOSE, "%s - ProxyPort_Repl-\"%s\"", methodDesc, buf);

							amendFile(methodDesc, propertiesfile, regex, buf);
						}

						free(proxyHost);
						free(proxyPort);
					}
					else
						WcaLog(LOGMSG_VERBOSE, "%s - ProxyServer is enabled in Internet Settings, but it is not defined", methodDesc);
				}
			}

			//
			//	REPLAY#WEB_SSL#
			//
			sprintf(regex, "REPLAY#%sSSL#(.*?)$\0", keyPrefix);
			WcaLog(LOGMSG_VERBOSE, "%s - ReplayCertificates_Regx-\"%s\"", methodDesc, regex);

			bad = (char*)realloc(bad, sizeof(char) * (strlen(keyPrefix) + strlen(allusersprofile) + strlen(allusersFolder) + 128));
			sprintf(bad, "REPLAY#%sSSL#%s\\Scapa\\%s\\Certificates\\\0", keyPrefix, allusersprofile, allusersFolder);

			WcaLog(LOGMSG_VERBOSE, "%s - ReplayCertificates_Rep1-\"%s\"", methodDesc, bad);

			if ((result = amendString(methodDesc, bad, "\\\\", "\\\\\\\\", &buf)) == S_OK)
			{
				WcaLog(LOGMSG_VERBOSE, "%s - ReplayCertificates_Rep2-\"%s\"", methodDesc, buf);

				if ((result = amendFile(methodDesc, propertiesfile, regex, buf)) == S_OK)
				{	//
					//	CAPTURE#WEB_DEBUG_FILE_URI_CAPTURE#
					//
					sprintf(regex, "CAPTURE#%sDEBUG_FILE_URI_CAPTURE#(.*?)$\0", keyPrefix);
					WcaLog(LOGMSG_VERBOSE, "%s - Capture_Regx-\"%s\"", methodDesc, regex);

					sprintf(bad, "CAPTURE#%sDEBUG_FILE_URI_CAPTURE#%s\\Scapa\\%s\\Capture\0", keyPrefix, allusersprofile, allusersFolder);

					WcaLog(LOGMSG_VERBOSE, "%s - Capture_Rep1-\"%s\"", methodDesc, bad);

					if ((result = amendString(methodDesc, bad, "\\\\", "\\\\\\\\", &buf)) == S_OK)
					{
						WcaLog(LOGMSG_VERBOSE, "%s - Capture_Rep2-\"%s\"", methodDesc, buf);

						if ((result = amendFile(methodDesc, propertiesfile, regex, buf)) == S_OK)
						{	//
							//	CAPTURE#WEB_KEYSTORE#
							//
							sprintf(regex, "CAPTURE#%sKEYSTORE#(.*?)$\0", keyPrefix);
							WcaLog(LOGMSG_VERBOSE, "%s - Keystore_Regx-\"%s\"", methodDesc, regex);

							sprintf(bad, "CAPTURE#%sKEYSTORE#%s\\Scapa\\%s\\Certificates\\scapa_key_store.jks\0", keyPrefix, allusersprofile, allusersFolder);

							WcaLog(LOGMSG_VERBOSE, "%s - Keystore_Rep1-\"%s\"", methodDesc, bad);

							if ((result = amendString(methodDesc, bad, "\\\\", "\\\\\\\\", &buf)) == S_OK)
							{
								WcaLog(LOGMSG_VERBOSE, "%s - Keystore_Rep2-\"%s\"", methodDesc, buf);

								if ((result = amendFile(methodDesc, propertiesfile, regex, buf)) == S_OK)
								{	//
									//	CAPTURE#WEB_KEYSTORE_CACERTS#
									//
									sprintf(regex, "CAPTURE#%sKEYSTORE_CACERTS#(.*?)$\0", keyPrefix);
									WcaLog(LOGMSG_VERBOSE, "%s - Cacerts_Regx-\"%s\"", methodDesc, regex);

									bad = (char*)realloc(bad, sizeof(char) * (strlen(keyPrefix) + strlen(installDir) + 128));

									sprintf(bad, "CAPTURE#%sKEYSTORE_CACERTS#%seclipse\\jre\\lib\\security\\cacerts\0", keyPrefix, installDir);

									WcaLog(LOGMSG_VERBOSE, "%s - Cacerts_Rep1-\"%s\"", methodDesc, bad);

									if ((result = amendString(methodDesc, bad, "\\\\", "\\\\\\\\", &buf)) == S_OK)
									{
										WcaLog(LOGMSG_VERBOSE, "%s - Cacerts_Rep2-\"%s\"", methodDesc, buf);

										result = amendFile(methodDesc, propertiesfile, regex, buf);
									}
								}
							}
						}
					}
				}
			}

			free(regex);
			free(bad);
			free(buf);
		}
	}

	WcaLog(LOGMSG_VERBOSE, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(propertiesfile);

	free(methodDesc);

	return result;
}

UINT installJavaClient(char* installDir, char* version)
{
	/*
	REM Properties used when creating the JVM
	#REPLAY#JNI_VERSION#JNI_VERSION_1_4
	#REPLAY#JVM_PARAMETER#classpath C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\jc.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.oracle.forms\oracle_forms_connector.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\commons-logging.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\commons-logging-api.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\serializer.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xalan.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xerces.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xercesImpl.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xercesSamples.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xmlsec-1.3.0.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xmlsecSamples-1.3.0.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\classpath\xmlsecTests-1.3.0.jar;C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.generic.http_1_1\http.jar;
	#REPLAY#JVM_PARAMETER#-Xmx256m
	*/

	UINT result = 1;
	char* methodDesc = (char*)malloc(sizeof(char) * 48);
	char* propertiesfile = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(version) + 128));
	char* corePluginDir = nullptr;
	char* classpathDir = nullptr;
	char* javaDir = nullptr;
	char* regex = nullptr;
	char* classpath_bad = nullptr;
	char* classpath_good = nullptr;

	sprintf(methodDesc, "installJavaClient(com.scapatech.generic.java)\0");

	WcaLog(LOGMSG_STANDARD, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Version-\"%s\"", methodDesc, version);

	sprintf(propertiesfile, "%s%s%s\\applications\\com.scapatech.java\\java.properties\0", installDir, mbsCorePlugin, version);
	WcaLog(LOGMSG_STANDARD, "%s - PropertiesFile-\"%s\"", methodDesc, propertiesfile);

	corePluginDir = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(version) + 1));
	sprintf(corePluginDir, "%s%s%s\0", installDir, mbsCorePlugin, version);
	WcaLog(LOGMSG_STANDARD, "%s - CorePluginDir-\"%s\"", methodDesc, corePluginDir);

	javaDir = (char*)malloc((sizeof(char) * (strlen(corePluginDir) + 48)));
	sprintf(javaDir, "%s\\applications\\com.scapatech.java\0", corePluginDir);
	WcaLog(LOGMSG_STANDARD, "%s - JavaDir-\"%s\"", methodDesc, javaDir);

	classpathDir = (char*)malloc((sizeof(char) * (strlen(javaDir) + 16)));
	sprintf(classpathDir, "%s\\classpath\0", javaDir);
	WcaLog(LOGMSG_STANDARD, "%s - ClasspathDir-\"%s\"", methodDesc, classpathDir);

	regex = (char*)malloc(sizeof(char) * 96);
	sprintf(regex, "#REPLAY#JVM_PARAMETER#classpath (.*?)$\0");
	WcaLog(LOGMSG_STANDARD, "%s - Regex-\"%s\"", methodDesc, regex);

	classpath_bad = (char*)malloc(sizeof(char) * (strlen(javaDir) + strlen(corePluginDir) + (strlen(classpathDir) * 10) + 512));
	sprintf(classpath_bad, "#REPLAY#JVM_PARAMETER#classpath \"%s\\jc.jar;%s\\commons-logging.jar;%s\\commons-logging-api.jar;%s\\serializer.jar;%s\\xalan.jar;%s\\xerces.jar;%s\\xercesImpl.jar;%s\\xercesSamples.jar;%s\\xmlsec-1.3.0.jar;%s\\xmlsecSamples-1.3.0.jar;%s\\xmlsecTests-1.3.0.jar;%s\\applications\\com.scapatech.generic.http_1_1\\http.jar\"\0", javaDir, classpathDir, classpathDir, classpathDir, classpathDir, classpathDir, classpathDir, classpathDir, classpathDir, classpathDir, classpathDir, corePluginDir);
	WcaLog(LOGMSG_STANDARD, "%s - Wix_ClassPath-\"%s\"", methodDesc, classpath_bad);

	if ((result = amendString(methodDesc, classpath_bad, "\\\\", "\\\\\\\\", &classpath_good)) == S_OK)
	{
		WcaLog(LOGMSG_STANDARD, "%s - Scapa_ClassPath-\"%s\"", methodDesc, classpath_good);

		result = amendFile(methodDesc, propertiesfile, regex, classpath_good);
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(propertiesfile);
	free(corePluginDir);
	free(classpathDir);
	free(javaDir);
	free(regex);
	free(classpath_bad);
	free(classpath_good);
	free(methodDesc);

	return result;
}

UINT installConsole(char* installDir, char* version)
{
	/*
	 * Properties used when installing the Scapa Console
	 * Specifically, in the console.ini file - install-specific Console Eclipse-Configuration directory and full Java 8 executable path. 
	 */

	UINT result = 1;
	char* methodDesc = (char*)malloc(sizeof(char) * 16);
	char* consoleIniFile = (char*)malloc(sizeof(char) * (strlen(installDir) + 24));
	char* regex = nullptr;
	char* config = nullptr;				// C:\Program Files (x86)\Scapa Platform\eclipse\console.ini
	char* corePluginDir = nullptr;
	char* path_good = nullptr;

	sprintf(methodDesc, "installConsole\0");

	WcaLog(LOGMSG_STANDARD, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Version-\"%s\"", methodDesc, version);

	// C:\Program Files (x86)\Scapa Platform\eclipse\plugins\com.scapatech.hyades.core_X.X.X
	corePluginDir = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(version) + 1));
	sprintf(corePluginDir, "%s%s%s\0", installDir, mbsCorePlugin, version);
	WcaLog(LOGMSG_STANDARD, "%s - CorePluginDir-\"%s\"", methodDesc, corePluginDir);

	// C:\Program Files (x86)\Scapa Platform\eclipse\console.ini
	sprintf(consoleIniFile, "%seclipse\\console.ini\0", installDir);
	WcaLog(LOGMSG_STANDARD, "%s - ConsoleIniFile-\"%s\"", methodDesc, consoleIniFile);

	regex = (char*)malloc(sizeof(char) * 32);
	//sprintf(regex, "-configuration*\r*\n(.*?)$\0");
	sprintf(regex, "<CONFIG_PATH_PLACEHOLDER>\0");
	WcaLog(LOGMSG_STANDARD, "%s - ConfigRegex-\"%s\"", methodDesc, regex);

	// C:\Program Files (x86)\Scapa Platform\scapatools\console
	config = (char*)malloc((sizeof(char) * (strlen(installDir) + 24)));
	sprintf(config, "%sscapatools\\console\0", installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Configuration-\"%s\"", methodDesc, config);

	if ((result = amendString(methodDesc, config, "\\\\", "\\\\\\\\", &path_good)) == S_OK)	// Ready the config-path for amendFile (a lot of backslash escape levels)
	{
		if ((result = amendFile(methodDesc, consoleIniFile, regex, path_good)) == S_OK)
		{
			char* java7Exe = nullptr;

			//sprintf(regex, "-vm*\r*\n(.*?)$\0");
			sprintf(regex, "<JRE_PATH_PLACEHOLDER>\0");
			WcaLog(LOGMSG_STANDARD, "%s - JRERegex-\"%s\"", methodDesc, regex);

			// C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\jre\bin\javaw.exe
			java7Exe = (char*)malloc((sizeof(char) * (strlen(corePluginDir) + 72)));
			sprintf(java7Exe, "%s\\applications\\com.scapatech.java\\jre\\bin\\javaw.exe\0", corePluginDir);
			WcaLog(LOGMSG_STANDARD, "%s - JavaExe-\"%s\"", methodDesc, java7Exe);

			if ((result = amendString(methodDesc, java7Exe, "\\\\", "\\\\\\\\", &path_good)) == S_OK)	// Ready the jvm-path for amendFile (a lot of backslash escape levels)
			{
				if ((result = amendFile(methodDesc, consoleIniFile, regex, path_good)) == S_OK)
				{
					/*
					char* scapaApiPath = nullptr;

					sprintf(regex, "<SCAPA_API_PLACEHOLDER>\0");
					WcaLog(LOGMSG_STANDARD, "%s - ScapaApiRegex-\"%s\"", methodDesc, regex);

					// C:\Program Files (x86)\Scapa Platform\scapaapi\x64
					scapaApiPath = (char*)malloc((sizeof(char) * (strlen(installDir) + 16)));
					sprintf(scapaApiPath, "%sscapaapi\\x64\0", installDir);

					if ((result = amendString(methodDesc, scapaApiPath, "\\\\", "\\\\\\\\", &path_good)) == S_OK)	// Ready the jvm-path for amendFile (a lot of backslash escape levels)
						result = amendFile(methodDesc, consoleIniFile, regex, path_good);

					free(scapaApiPath);
					*/
				}
			}

			free(java7Exe);
		}
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(consoleIniFile);
	free(corePluginDir);
	free(config);
	free(regex);
	free(path_good);
	free(methodDesc);

	return result;
}

UINT installThinClientClient(char* rdpChannelDllInstallPath, BOOL install)
{
	PVOID OldValue = NULL;
	UINT result = 1;

	char rdpChannelDllSystemPath[] = "C:\\Windows\\System32\\RDPChannel.dll";

	if (Wow64DisableWow64FsRedirection(&OldValue))
	{
		if (install)
			CopyFileA(rdpChannelDllInstallPath, rdpChannelDllSystemPath, FALSE);
		else
			DeleteFileA(rdpChannelDllSystemPath);

		if (Wow64RevertWow64FsRedirection(OldValue))
			result = S_OK;
	}
	
	return result;
}

UINT installThinClientICAClient(char* icaChannelDllInstallPath, BOOL install)
{
	UINT result = 1;

	char* methodDesc = (char*)malloc(sizeof(char) * 36);

	sprintf(methodDesc, "%sinstallThinClientICAClient\0", install ? "" : "un");

	if (install)
		result = S_OK;
	else
	{
		//HKEY hk = nullptr;
		//char regPath[] = "SOFTWARE\\Scapa Technologies Limited\\Scapa Test And Performance Platform\\com.scapatech.generic.thinclient";
		//char regValue[] = "ICAClientPath";
		//LONG regres = 0;
		//DWORD type = REG_SZ;
		//DWORD size = MAX_PATH;
		//char icaChannelDllInstallPath[MAX_PATH];

		//if ((regres = RegOpenKeyExA(HKEY_LOCAL_MACHINE, regPath, 0, KEY_ALL_ACCESS, &hk)) == ERROR_SUCCESS)
		{
			//if ((regres = RegQueryValueExA(hk, regValue, nullptr, &type, (LPBYTE)icaChannelDllInstallPath, &size)) == ERROR_SUCCESS)
			{
				FILE *fModorig;
				char* szModini = (char*)malloc(sizeof(char) * (strlen(icaChannelDllInstallPath) + 24));
				char* szModorig = (char*)malloc(sizeof(char) * (strlen(icaChannelDllInstallPath) + 24));
				char* szIcaChnl = (char*)malloc(sizeof(char) * (strlen(icaChannelDllInstallPath) + 24));

				WcaLog(LOGMSG_STANDARD, "%s - ICAClientPath-\"%s\"", methodDesc, icaChannelDllInstallPath);

				sprintf(szModini, "%smodule.ini\0", icaChannelDllInstallPath);
				sprintf(szModorig, "%smodule.orig\0", icaChannelDllInstallPath);
				sprintf(szIcaChnl, "%sICAChannel.dll\0", icaChannelDllInstallPath);

				WcaLog(LOGMSG_STANDARD, "%s - module.ini path-\"%s\"", methodDesc, szModini);
				WcaLog(LOGMSG_STANDARD, "%s - module.orig path-\"%s\"", methodDesc, szModorig);
				WcaLog(LOGMSG_STANDARD, "%s - ICAChannel.dll path-\"%s\"", methodDesc, szIcaChnl);

				if ((fModorig = fopen(szModorig, "r")))			// check the backup exists
				{
					fclose(fModorig);
					if (CopyFileA(szModorig, szModini, FALSE))	// Overwrite the module.ini with module.orig
					{
						DeleteFileA(szModorig);					// Delete the backup
						DeleteFileA(szIcaChnl);					// Delete the Scapa ICAChannel.dll

						result = S_OK;
					}
					else
						WcaLog(LOGMSG_STANDARD, "%s - Could not copy file \"%s\" over file \"%s\" - uninstall fails", methodDesc, szModorig, szModini);
				}
				else
				{
					WcaLog(LOGMSG_STANDARD, "%s - Could not open file for reading -\"%s\" - assuming file does not exist and uninstall unnecessary", methodDesc, szModorig);
					result = S_OK;
				}

				free(szModorig);
				free(szModini);
				free(szIcaChnl);
			}
			//else
			//	WcaLog(LOGMSG_STANDARD, "RegQueryValueExA failed with error code: %ld", regres);

			//RegDeleteValueA(hk, regValue);
			//RegCloseKey(hk);
		}
		//else
		//	WcaLog(LOGMSG_STANDARD, "RegOpenKeyEx failed with error code: %ld", regres);
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(methodDesc);

	return result;
}

UINT installConnector(char* connector, char* installDir, char* version)
{
	UINT result = 1;
	unsigned int capacity = strlen(installDir) + strlen(mbsCorePlugin) + 256;
	char* appxml = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(connector) + 64));
	char* regex = (char*)malloc(sizeof(char) * 96);
	char* dtdpath_bad = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + 256));
	char* dtdpath_good = nullptr;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(connector) + 24));

	sprintf(methodDesc, "installConnector(%s)\0", connector);
	
	WcaLog(LOGMSG_STANDARD, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Version-\"%s\"", methodDesc, version);

	sprintf(appxml, "%s%s%s\\applications\\%s\\application.xml\0", installDir, mbsCorePlugin, version, connector);
	WcaLog(LOGMSG_STANDARD, "%s - Application-\"%s\"", methodDesc, appxml);

	sprintf(regex, "!DOCTYPE application SYSTEM \"file:\/\/localhost\/(.*?)application.dtd\"\0");
	WcaLog(LOGMSG_STANDARD, "%s - Regex-\"%s\"", methodDesc, regex);

	sprintf(dtdpath_bad, "!DOCTYPE application SYSTEM \"file://localhost/%s%s%s/etc/system/application.dtd\"\0", installDir, mbsCorePlugin, version);
	WcaLog(LOGMSG_STANDARD, "%s - Wix_DTDPath-\"%s\"", methodDesc, dtdpath_bad);

	if ((result = amendString(methodDesc, dtdpath_bad, "\\\\", "/", &dtdpath_good)) == S_OK)
	{
		WcaLog(LOGMSG_STANDARD, "%s - Scapa_DTDPath-\"%s\"", methodDesc, dtdpath_good);

		if ((result = amendFile(methodDesc, appxml, regex, dtdpath_good)) == S_OK)
		{
			char* crcCmd = (char*)malloc(sizeof(char) * (strlen(connector) + (strlen(installDir) * 8) + (strlen(version) * 9) + (strlen(mbsCorePlugin) * 6) + strlen(mbsUtilsPlugin) + strlen(mbsSdomPlugin) + 512));

			//sprintf(crcCmd, "\"%seclipse\\jre\\bin\\javaw.exe\" -Dscapa.root=\"%s%s%s\\\\\" -cp \"%s%s%s\\runtime\\utils.jar;%s%s%s\\runtime\\sdom.jar;%s%s%s\\runtime\\xml.jar;%s%s%s\\runtime\\jaxp.jar;%s%s%s\\runtime\\crimson.jar\" com.scapatech.utils.license.ApplicationCRC \"%s%s%s\\applications\\%s\\application.xml\" 3018913994376209622947058194476429954358237768582086044682963926\0",
			sprintf(crcCmd, "\"%s%s%s\\applications\\com.scapatech.java\\jre\\bin\\javaw.exe\" -Dscapa.root=\"%s%s%s\\\\\" -cp \"%s%s%s\\runtime\\utils.jar;%s%s%s\\runtime\\sdom.jar;%s%s%s\\runtime\\xml.jar;%s%s%s\\runtime\\jaxp.jar;%s%s%s\\runtime\\crimson.jar\" com.scapatech.utils.license.ApplicationCRC \"%s%s%s\\applications\\%s\\application.xml\" 3018913994376209622947058194476429954358237768582086044682963926\0",
				installDir, mbsCorePlugin, version, installDir, mbsCorePlugin, version, installDir, mbsUtilsPlugin, version, installDir, mbsSdomPlugin, version, installDir, mbsCorePlugin, version, installDir, mbsCorePlugin, version, installDir, mbsCorePlugin, version, installDir, mbsCorePlugin, version, connector);

			result = runCommand(methodDesc, crcCmd);

			free(crcCmd);

			// C:\Program Files (x86)\Scapa Platform\scapatools\eclipse\plugins\com.scapatech.hyades.core_X.X.X\applications\com.scapatech.java\jre
		}
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(appxml);
	free(regex);
	free(dtdpath_bad);
	free(dtdpath_good);

	free(methodDesc);

	return result;
}

UINT installService(char* service, char* installDir, char* version)
{
	UINT result = 1;
	unsigned int capacity = strlen(installDir) + strlen(mbsCorePlugin) + 256;
	char* servicefile = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(service) + 64));
	char* scapaRootBad = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(version) + 4));
	char* scapaRootGood = nullptr;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(service) + 24));

	sprintf(methodDesc, "installService(%s)\0", service);

	WcaLog(LOGMSG_STANDARD, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Version-\"%s\"", methodDesc, version);

	sprintf(servicefile, "%s%s%s\\runtime\\%s.service\0", installDir, mbsCorePlugin, version, service);
	WcaLog(LOGMSG_STANDARD, "%s - ServiceFile-\"%s\"", methodDesc, servicefile);

	sprintf(scapaRootBad, "%s%s%s\0", installDir, mbsCorePlugin, version);
	WcaLog(LOGMSG_STANDARD, "%s - Wix SCAPA_ROOT -\"%s\"", methodDesc, scapaRootBad);

	if ((result = amendString(methodDesc, scapaRootBad, "\\\\", "\\\\\\\\", &scapaRootGood)) == S_OK)
	{
		WcaLog(LOGMSG_STANDARD, "%s - SCAPA_ROOT -\"%s\"", methodDesc, scapaRootGood);

		if ((result = amendFile(methodDesc, servicefile, "%%%SCAPA_ROOT%%%", scapaRootGood)) == S_OK)
		{
			char* installDirGood = nullptr;

			if ((result = amendString(methodDesc, installDir, "\\\\", "\\\\\\\\", &installDirGood)) == S_OK)
				result = amendFile(methodDesc, servicefile, "%%%SCAPA_INST%%%", installDirGood);

			free(installDirGood);
		}
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(servicefile);
	free(scapaRootBad);
	free(scapaRootGood);

	free(methodDesc);

	return result;
}

UINT installService_Original(char* service, char* installDir, char* version)
{
	UINT result = 1;
	unsigned int capacity = strlen(installDir) + strlen(mbsCorePlugin) + 256;
	char* servicefile = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(service) + 64));
	char* regex = (char*)malloc(sizeof(char) * 96);
	char* corepath_bad = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + 256));
	char* corepath_good = nullptr;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(service) + 24));

	sprintf(methodDesc, "installService(%s)\0", service);

	WcaLog(LOGMSG_STANDARD, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Version-\"%s\"", methodDesc, version);

	sprintf(servicefile, "%s%s%s\\runtime\\%s.service\0", installDir, mbsCorePlugin, version, service);
	WcaLog(LOGMSG_STANDARD, "%s - ServiceFile-\"%s\"", methodDesc, servicefile);

	sprintf(regex, "WORKINGDIR:(.*?)$\0");
	WcaLog(LOGMSG_STANDARD, "%s - Regex-\"%s\"", methodDesc, regex);

	sprintf(corepath_bad, "WORKINGDIR:%s%s%s\\runtime\0", installDir, mbsCorePlugin, version);
	WcaLog(LOGMSG_STANDARD, "%s - Wix_CorePath-\"%s\"", methodDesc, corepath_bad);

	if ((result = amendString(methodDesc, corepath_bad, "\\\\", "\\\\\\\\", &corepath_good)) == S_OK)
	{
		WcaLog(LOGMSG_STANDARD, "%s - Scapa_CorePath-\"%s\"", methodDesc, corepath_good);

		if ((result = amendFile(methodDesc, servicefile, regex, corepath_good)) == S_OK)
		{
			/*
			char* installServiceCmd = (char*)malloc(sizeof(char) * (strlen(servicefile) + strlen(installDir) + strlen(version) + strlen(mbsCorePlugin) + 64));

			sprintf(installServiceCmd, "\"%s%s%s\\runtime\\ServiceInstaller.exe\" -installservice \"%s\"\0", installDir, mbsCorePlugin, version, servicefile);

			result = runCommand(methodDesc, installServiceCmd);

			free(installServiceCmd);
			*/
		}
	}

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(servicefile);
	free(regex);
	free(corepath_bad);
	free(corepath_good);

	free(methodDesc);

	return result;
}

UINT uninstallService(char* service, char* installDir, char* version)
{
	UINT result = 1;
	unsigned int capacity = strlen(installDir) + strlen(mbsCorePlugin) + 256;
	char* servicefile = (char*)malloc(sizeof(char) * (strlen(installDir) + strlen(mbsCorePlugin) + strlen(service) + 64));
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(service) + 24));
	char* uninstallServiceCmd = nullptr;

	sprintf(methodDesc, "uninstallService(%s)\0", service);

	WcaLog(LOGMSG_STANDARD, "%s - InstallDir-\"%s\"", methodDesc, installDir);
	WcaLog(LOGMSG_STANDARD, "%s - Version-\"%s\"", methodDesc, version);

	sprintf(servicefile, "%s%s%s\\runtime\\%s.service\0", installDir, mbsCorePlugin, version, service);
	WcaLog(LOGMSG_STANDARD, "%s - ServiceFile-\"%s\"", methodDesc, servicefile);

	uninstallServiceCmd = (char*)malloc(sizeof(char) * (strlen(servicefile) + strlen(installDir) + strlen(version) + strlen(mbsCorePlugin) + 64));

	sprintf(uninstallServiceCmd, "\"%s%s%s\\runtime\\ServiceInstaller.exe\" -uninstallservice \"%s\"\0", installDir, mbsCorePlugin, version, servicefile);

	result = runCommand(methodDesc, uninstallServiceCmd);

	WcaLog(LOGMSG_STANDARD, "%s - %s", methodDesc, result == S_OK ? "Succeeded" : "Failed");

	free(uninstallServiceCmd);
	free(servicefile);
	free(methodDesc);

	return result;
}

UINT __stdcall ScapaCA(MSIHANDLE hInstall)
{
	HRESULT hr = S_OK;

	if ((hr = WcaInitialize(hInstall, "ScapaCA")) == S_OK)
	{
		LPWSTR argsString = nullptr;

		if ((hr = WcaGetProperty(L"CustomActionData", &argsString)) == S_OK)
		{
			if ((hr = wcslen(argsString) > 0 ? S_OK : 1) == S_OK)
			{
				int nArgs = 0;
				LPWSTR *argsList = CommandLineToArgvW(argsString, &nArgs);

				if ((hr = argsList && nArgs > 0 ? S_OK : 1) == S_OK)
				{
					if (wcscmp(argsList[0], AMENDFILE) == 0 && nArgs >= 4)
					{
						char* file = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* regex = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));
						char* replace = (char*)malloc(sizeof(char) * (wcslen(argsList[3]) + 1));

						wcstombs(file, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(regex, argsList[2], wcslen(argsList[2]) + 1);
						wcstombs(replace, argsList[3], wcslen(argsList[3]) + 1);

						file[wcslen(argsList[1])] = '\0';
						regex[wcslen(argsList[2])] = '\0';
						replace[wcslen(argsList[3])] = '\0';

						if ((hr = amendFile("AmendFile", file, regex, replace)) != S_OK)
							ExitTrace(hr, "amendFile() function failed.");

						free(file);
						free(regex);
						free(replace);
					}
					else if (wcscmp(argsList[0], INSTALLCONNECTOR) == 0 && nArgs >= 4)
					{
						char* connector = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* instDir = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));
						char* version = (char*)malloc(sizeof(char) * (wcslen(argsList[3]) + 1));

						wcstombs(connector, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(instDir, argsList[2], wcslen(argsList[2]) + 1);
						wcstombs(version, argsList[3], wcslen(argsList[3]) + 1);

						connector[wcslen(argsList[1])] = '\0';
						instDir[wcslen(argsList[2])] = '\0';
						version[wcslen(argsList[3])] = '\0';

						if ((hr = installConnector(connector, instDir, version)) != S_OK)
							ExitTrace(hr, "installConnector() function failed.");

						free(connector);
						free(instDir);
						free(version);
					}
					else if (wcscmp(argsList[0], INSTALLSERVICE) == 0 && nArgs >= 4)
					{
						char* service = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* instDir = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));
						char* version = (char*)malloc(sizeof(char) * (wcslen(argsList[3]) + 1));

						wcstombs(service, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(instDir, argsList[2], wcslen(argsList[2]) + 1);
						wcstombs(version, argsList[3], wcslen(argsList[3]) + 1);

						service[wcslen(argsList[1])] = '\0';
						instDir[wcslen(argsList[2])] = '\0';
						version[wcslen(argsList[3])] = '\0';

						if ((hr = installService(service, instDir, version)) != S_OK)
							ExitTrace(hr, "installService() function failed.");

						free(service);
						free(instDir);
						free(version);
					}
					else if (wcscmp(argsList[0], UNINSTALLSERVICE) == 0 && nArgs >= 4)
					{
						char* service = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* instDir = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));
						char* version = (char*)malloc(sizeof(char) * (wcslen(argsList[3]) + 1));

						wcstombs(service, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(instDir, argsList[2], wcslen(argsList[2]) + 1);
						wcstombs(version, argsList[3], wcslen(argsList[3]) + 1);

						service[wcslen(argsList[1])] = '\0';
						instDir[wcslen(argsList[2])] = '\0';
						version[wcslen(argsList[3])] = '\0';

						if ((hr = uninstallService(service, instDir, version)) != S_OK)
							ExitTrace(hr, "uninstallService() function failed.");

						free(service);
						free(instDir);
						free(version);
					}
					else if (wcscmp(argsList[0], INSTALLWEBCLI) == 0 && nArgs >= 4)
					{
						char* connector = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* instDir = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));
						char* version = (char*)malloc(sizeof(char) * (wcslen(argsList[3]) + 1));

						wcstombs(connector, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(instDir, argsList[2], wcslen(argsList[2]) + 1);
						wcstombs(version, argsList[3], wcslen(argsList[3]) + 1);

						connector[wcslen(argsList[1])] = '\0';
						instDir[wcslen(argsList[2])] = '\0';
						version[wcslen(argsList[3])] = '\0';

						if ((hr = installWebClient(connector, instDir, version)) != S_OK)
							ExitTrace(hr, "installWebClient() function failed.");

						free(connector);
						free(instDir);
						free(version);
					}
					else if (wcscmp(argsList[0], INSTALLJAVACLI) == 0 && nArgs >= 3)
					{
						char* instDir = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* version = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));

						wcstombs(instDir, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(version, argsList[2], wcslen(argsList[2]) + 1);

						instDir[wcslen(argsList[1])] = '\0';
						version[wcslen(argsList[2])] = '\0';

						if ((hr = installJavaClient(instDir, version)) != S_OK)
							ExitTrace(hr, "installJavaClient() function failed.");

						free(instDir);
						free(version);
					}
					else if (wcscmp(argsList[0], INSTALLCONSOLE) == 0 && nArgs >= 3)
					{
						char* instDir = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* version = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));

						wcstombs(instDir, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(version, argsList[2], wcslen(argsList[2]) + 1);

						instDir[wcslen(argsList[1])] = '\0';
						version[wcslen(argsList[2])] = '\0';

						if ((hr = installConsole(instDir, version)) != S_OK)
							ExitTrace(hr, "installConsole() function failed.");

						free(instDir);
						free(version);
					}
					else if (wcscmp(argsList[0], INSTALLTHINCLIENTCLI) == 0 && nArgs >= 3)
					{
						char* install = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* rdpChannelDllPath = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));

						wcstombs(install, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(rdpChannelDllPath, argsList[2], wcslen(argsList[2]) + 1);

						install[wcslen(argsList[1])] = '\0';
						rdpChannelDllPath[wcslen(argsList[2])] = '\0';

						if ((hr = installThinClientClient(rdpChannelDllPath, _stricmp(install, "install") == 0)) != S_OK)
							ExitTrace(hr, "installThinClientClient() function failed.");

						free(install);
						free(rdpChannelDllPath);
					}
					else if (wcscmp(argsList[0], INSTALLTHINCLIENTICACLI) == 0 && nArgs >= 3)
					{
						char* install = (char*)malloc(sizeof(char) * (wcslen(argsList[1]) + 1));
						char* icaChannelDllPath = (char*)malloc(sizeof(char) * (wcslen(argsList[2]) + 1));

						wcstombs(install, argsList[1], wcslen(argsList[1]) + 1);
						wcstombs(icaChannelDllPath, argsList[2], wcslen(argsList[2]) + 1);

						install[wcslen(argsList[1])] = '\0';
						icaChannelDllPath[wcslen(argsList[2])] = '\0';

						if ((hr = installThinClientICAClient(icaChannelDllPath, _stricmp(install, "install") == 0)) != S_OK)
							ExitTrace(hr, "installThinClientICAClient() function failed.");

						free(install);
						free(icaChannelDllPath);
					}
					else
						ExitTrace(hr, "Unrecognised Function:[%S]", argsList[0]);
				}
				else
					ExitTrace(hr, "Failed to parse CustomActionData:[%S] as argument list", argsList);

				LocalFree(argsList);
			}
			else
				ExitTrace(hr, "CustomActionData is empty.");
		}
		else
			ExitTrace(hr, "Failed to get CustomActionData.");

		LocalFree(argsString);
	}
	else
		ExitTrace(hr, "Failed to initialize");

	return WcaFinalize(SUCCEEDED(hr) ? ERROR_SUCCESS : ERROR_INSTALL_FAILURE);
}

// DllMain - Initialize and cleanup WiX custom action utils.
extern "C" BOOL WINAPI DllMain(__in HINSTANCE hInst, __in ULONG ulReason, __in LPVOID)
{
	switch(ulReason)
	{
		case DLL_PROCESS_ATTACH:
			WcaGlobalInitialize(hInst);
			break;

		case DLL_PROCESS_DETACH:
			WcaGlobalFinalize();
			break;
	}

	return TRUE;
}
