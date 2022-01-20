#include <windows.h>
#include <stdio.h>
#include <bbexternal.h>

/*
	In this demo, on each script iteration, we'll...

		1.	Create, configure and start a new Scapa 'TransportAgent', listening on a particular port.
	
		2.	Then launch the data-source (e.g. Telegraf) process which should connect to the TransportAgent and start
			sending data to it. The TranportAgent will, in the background, send whatever data it receives to the TestController. 
	
		3.	Meanwhile, as a stand-in for real test-user behaviour in the script, we'll simply open a Message box and wait for someone to dismiss it.
	
		4.	After which we'll stop our TransportAgent.
	
		5.	And finally kill the data-source (Telegraf) process. 

	
	The launch command for the data-source process MUST be specified as an argument to this script, using the '-cmd' switch.

	The Transport Agent's port number can optionally be specified using the '-port' switch.

	E.g.

		ScapaTransportAgentDemo.exe -cmd "\"C:\Telegraph Installation\telegraf.exe\" --config \"C:\Telegraph Configurations\config1.conf\"" -port 8094

	
	Hint: you might want to set the Script-Execution-Timeout quite high in your Task for this one, or even turn it off altogether (set it to zero).
*/


void parseArgs();							// Declare our function that parses the command-line args.

int transportAgentId;						// An identifier generated when we create the new TransportAgent, which we can use to reference it later on. 
int transportAgentPort = 0;					// The port number on which the Scapa Transport Agent will listen for a connection from the data-source process.

char* dataSourceLaunchCommand = NULL;		// The command-line that launches the data-source process e.g. Telegraf
PROCESS_INFORMATION dataSourcePI;			// We need a PROCESS_INFORMATION and STARTUPINFO object to launch our data-source process (using windows api call - CreateProcess).
STARTUPINFO dataSourceSI;

char* msg = NULL;							// A general message buffer

int iterationResult = BBEXTERNAL_FAILURE;	// An iteration is considered a failure if we fail to launch the data-source process.


int APIENTRY WinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, LPSTR lpCmdLine, int nCmdShow)
{
	ScapaStart();	// Here we go...

	parseArgs();	// Parse command-line args for required data-source launch command and optional TransportAgent port.

	while (ScapaAutoBeginLoop())
	{
		if (dataSourceLaunchCommand && strcmp(dataSourceLaunchCommand, ""))	// Make sure we got a data-source command-line to launch
		{
			// Create a new TransportAgent
			transportAgentId = ScapaCreateTransportAgent();

			// Configure the TransportAgent (prior to starting it)
			// These properties must match/describe the configuration of the Telegraf Agent's Output, from which we'll be receiving.
			ScapaTransportAgentSetProperty(transportAgentId, (char*)"data_format", (char*)"influx");
			ScapaTransportAgentSetProperty(transportAgentId, (char*)"content_encoding", (char*)"gzip");

			// Start the TransportAgent, i.e. start it's server-socket waiting for a connection on a given port.
			// If you specify a non-zero port number the server-socket will try to start listening on that port, but 
			// if it fails (e.g. if port number is already in use) then it will start listening on the first available free port.
			// You can specify zero as the port number to immediately make the server-socket listen on the first available free port.
			// In either case ScapaStartTransportAgent will return whichever port number it's server-socket ends-up listening on.
			// Note: once the TransportAgent receives one connection, it becomes synonymous with that connection, i.e. the server-socket
			// will close (not accept any further connections) and the entire transport agent itself will end (self-destruct) when and 
			// if that one connection is ever broken.
			transportAgentPort = ScapaStartTransportAgent(transportAgentId, transportAgentPort);

			// Now we've started the TransportAgent, we can launch Telegraf.

			// Initialise Telegraf STARTUP_INFO.
			memset(&dataSourceSI, 0, sizeof(dataSourceSI));
			dataSourceSI.cb = sizeof(dataSourceSI);

			// Launch Telegraf
			if (CreateProcess(NULL, dataSourceLaunchCommand, NULL, NULL, TRUE, CREATE_DEFAULT_ERROR_MODE, NULL, NULL, &dataSourceSI, &dataSourcePI))
			{
				// Note: Ideally we'd be able to query the TransportAgent at this point, or be able to wait for it accept a connection, but we can't (yet). We just have to assume it's connected ok, for now.

				msg = (char*)realloc(msg, strlen(dataSourceLaunchCommand) + 256);
				sprintf(msg, "User#%d - TransportAgent#%d should now be transporting data to the TestController.\n\nData-Source:[%s]\n\nPress OK to stop it.", ScapaGetClientAgentID(), transportAgentId, dataSourceLaunchCommand);
				MessageBox(NULL, msg, "ScapaTransportAgentDemo", MB_OK);	// Data collection continues until someone dismisses this message box.

				iterationResult = BBEXTERNAL_SUCCESS;
			}
			else
			{
				// Failed to launch the data-source process for some reason (probably invalid cmd).

				msg = (char*)realloc(msg, strlen(dataSourceLaunchCommand) + 128);
				sprintf(msg, (char*)"Transport Agent Demo - Command execution failed - Command:[%s] - Windows-Error-Code:[%ld]", dataSourceLaunchCommand, GetLastError());
				ScapaMsgStatus(msg, 1);

				iterationResult = BBEXTERNAL_FAILURE;
			}

			// Stop (and destroy) the TransportAgent.
			// Note: it would stop automatically when Telegraf stops, but we'll be good and stop it explicitly.
			ScapaStopTransportAgent(transportAgentId);

			// Kill Telegraf
			if (iterationResult == BBEXTERNAL_SUCCESS)
			{
				TerminateProcess(dataSourcePI.hProcess, PROCESS_TERMINATE);
				CloseHandle(dataSourcePI.hProcess);
				CloseHandle(dataSourcePI.hThread);
			}
		}
		else
		{
			// No data-source launch command specified.

			msg = (char*)realloc(msg, 128);
			sprintf(msg, (char*)"Transport Agent Demo - No data-source-launch-command specified (no valid '-cmd' argument found)");
			ScapaMsgStatus(msg, 1);

			iterationResult = BBEXTERNAL_FAILURE;
		}

		ScapaAutoEndLoop(iterationResult);
	}

	ScapaFinish(BBEXTERNAL_SUCCESS);

	free(dataSourceLaunchCommand);
	free(msg);

	return BBEXTERNAL_SUCCESS;
}


void parseArgs()
{
	for (int i = 1; (i + 1) < __argc; i++)
	{
		if (_stricmp(__argv[i], "-cmd") == 0)
		{
			i++;
			dataSourceLaunchCommand = (char*)realloc(dataSourceLaunchCommand, strlen(__argv[i]) + 1);
			sprintf(dataSourceLaunchCommand, "%s\0", __argv[i]);

		}
		else if (_stricmp(__argv[i], "-port") == 0)
		{
			i++;
			transportAgentPort = atoi(__argv[i]);
		}
	}
}