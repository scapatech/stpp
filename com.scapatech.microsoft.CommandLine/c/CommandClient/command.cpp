#include "command.hpp"

#define SE_STRING_CHARS(p)	((*(SE_STRING *)(p)).data)

SE_XLibrary engineutils;
BOOL engineUtilsLoaded = FALSE;
SE_TRACE_HOST SE_TraceHost;

HMODULE scapaHelper = NULL;
BOOL helperLibLoaded = FALSE;

BOOL WINAPI DllMain(HINSTANCE hinstDLL, DWORD fdwReason, LPVOID lpvReserved)
{
	switch (fdwReason)
	{
		case DLL_PROCESS_ATTACH:
		{
			SE_XEnvironment runtimeDirectory;

			if (SE_XEnvironmentDir(&runtimeDirectory) != SE_XLIBRARY_ERROR)
			{
				if(runtimeDirectory.exists)
				{
					char *path = (char *)malloc(strlen(runtimeDirectory.string) + 48);

					sprintf(path, "%s\\runtime\\engineutils.dll", runtimeDirectory.string);

					if (SE_XLibraryCreate(&engineutils, path) != SE_XLIBRARY_ERROR)
						if (SE_XLibrarySymbol(&engineutils, "SE_TraceHost", (void**)&SE_TraceHost) != SE_XLIBRARY_ERROR)
							engineUtilsLoaded = TRUE;

					sprintf(path, "%s\\runtime\\scapa_helper.dll", runtimeDirectory.string);

					if (scapaHelper = LoadLibrary(path))
						if ((setStppdbTimer = (t_SetStppdbTimer)GetProcAddress(scapaHelper, "SetStppdbProperty")) != NULL)
							helperLibLoaded = TRUE;

					free(path);
				}
			}

			break;
		}
		case DLL_PROCESS_DETACH:
		{
			if (helperLibLoaded)
				FreeLibrary(scapaHelper);

			break;
		}
	}

	return TRUE;
}


extern "C" SE_INT __declspec(dllexport) SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	return COMMANDCLIENT_SUCCESS;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{	
	int sts;
	int EXTRA_ARGS = 4; //if accessed through the thinClient connector

	switch (method)
	{
		case COMMANDCLIENT_METHOD_STARTUP:
		{			
			CommandClient **ppClient;

			if (n_argument != 1)
			{
				//check if accessed via thin client connector
				if (n_argument != 1 + EXTRA_ARGS)
				{
					SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
					return COMMANDCLIENT_ERROR_ARGUMENT;
				}
			}

			if (arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
				return COMMANDCLIENT_ERROR_ARGUMENT;
			}

			ppClient = (CommandClient **)arguments[0].pvalue;

			sts = Startup(handle, ppClient);

			break;
		}

		case COMMANDCLIENT_METHOD_CALLCOMMAND:
		{			
			CommandClient *pClient;
			char *command;
				
			if (n_argument != 2)
			{
				//check if accessed via thin client connector
				if (n_argument != 2 + EXTRA_ARGS)
				{
					SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
					return COMMANDCLIENT_ERROR_ARGUMENT;
				}
			}

			if (arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
				return COMMANDCLIENT_ERROR_ARGUMENT;
			}

			pClient = *(CommandClient **)arguments[0].pvalue;

			if (arguments[1].type != SE_STRING_T)
			{
				SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
				return COMMANDCLIENT_ERROR_ARGUMENT;
			}

			command = (char*)SE_STRING_CHARS(arguments[1].pvalue);
						
			sts = CallCommand(handle, pClient, command);

			break;
		}

		case COMMANDCLIENT_METHOD_CLEANUP:
		{			
			CommandClient **ppClient;

			if (n_argument != 1)
			{
				//check if accessed via thin client connector
				if (n_argument != 1 + EXTRA_ARGS)
				{
					SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
					return COMMANDCLIENT_ERROR_ARGUMENT;
				}
			}

			if (arguments[0].type != SE_OPAQUE_T)
			{
				SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
				return COMMANDCLIENT_ERROR_ARGUMENT;
			}

			ppClient = (CommandClient **)arguments[0].pvalue;

			sts = Cleanup(handle, ppClient);

			break;
		}

		case COMMANDCLIENT_METHOD_SLEEP:
		{			
			int sleepTime = 0;

			if (n_argument != 1)
			{
				//check if accessed via thin client connector
				if (n_argument != 1 + EXTRA_ARGS)
				{
					SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
					return COMMANDCLIENT_ERROR_ARGUMENT;
				}
			}

			if (arguments[0].type != SE_INT_T)
			{
				SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
				return COMMANDCLIENT_ERROR_ARGUMENT;
			}

			sleepTime = *(SE_INT *)(arguments[0].pvalue);
						
			sts = MySleep(handle, sleepTime);

			break;
		}

		case COMMANDCLIENT_METHOD_STPPDB_TIMER_PROPERTY:
		{	
			if (n_argument == 2 || n_argument == 2 + EXTRA_ARGS)
			{
				if (arguments[0].type == SE_STRING_T && arguments[1].type == SE_STRING_T)
				{
					setStppdbTimer(handle, (char*)SE_STRING_CHARS(arguments[0].pvalue), (char*)SE_STRING_CHARS(arguments[1].pvalue), FALSE);
					sts = COMMANDCLIENT_SUCCESS;
				}
				else
				{
					SE_Printf(handle, "CommandClient Error: argument error: [line %d]\n", __LINE__);
					sts = COMMANDCLIENT_ERROR_ARGUMENT;
				}
			}

			break;
		}

		default:
			SE_Printf(handle, "CommandClient Error: method (%d) error\n", method);
			return COMMANDCLIENT_ERROR_METHOD;
	}

	return sts;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	return 0;
}


int Startup(SE_HANDLE *handle, CommandClient **ppClient)
{
	CommandClient *pClient;

	if((pClient = (CommandClient *)malloc(sizeof(CommandClient))) == NULL)
	{
		SE_Printf(handle, "Startup:  Out of memory.");
		return COMMANDCLIENT_ERROR_STARTUP;
	}

	if (engineUtilsLoaded)
		SE_TraceHost(handle);

	*ppClient = pClient;

	return COMMANDCLIENT_SUCCESS;
}

int CallCommand(SE_HANDLE *handle, CommandClient *pClient, char *command)
{
	STARTUPINFO initSi;
	PROCESS_INFORMATION initPi;
		
	memset(&initSi, 0, sizeof(STARTUPINFO));
	initSi.cb = sizeof(initSi);
	
	//initSi.dwFlags = STARTF_USESHOWWINDOW;
	//initSi.wShowWindow = SW_HIDE;
	
	if (!CreateProcess (NULL, command, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &initSi, &initPi))
	{
		SE_Printf(handle, "Could not create process [%s]", command);
		return COMMANDCLIENT_ERROR_CALLCOMMAND;
	}

	WaitForSingleObject(initPi.hThread, INFINITE);
	WaitForSingleObject(initPi.hProcess, INFINITE);
	
	return COMMANDCLIENT_SUCCESS;
}

int Cleanup(SE_HANDLE *handle, CommandClient **ppClient)
{
	CommandClient *pClient;

	pClient = *ppClient;

	free(pClient);

	pClient = NULL;

	return COMMANDCLIENT_SUCCESS;
}

int MySleep(SE_HANDLE *handle, int sleepTime)
{
	Sleep(sleepTime);

	return COMMANDCLIENT_SUCCESS;
}