#include "replayer.hpp"

int Replayer::ThinClientStartSession(char *methodDesc, SE_HANDLE *handle, char *initializeCommand, char *finalizeCommand)
{
	int status = REPLAYER_ERROR;
	char* summary = NULL;

	persistentSession = !inMainLoop;

	if (!initializeCommand || QuoteStoreValue(methodDesc, handle, initializeCommand, autoQuoteInitializationCmd, &sessionInitialisationCommand))
	{
		if (initializeCommand)
		{
			setStppdbTimer(handle, "Initialization Script", sessionInitialisationCommand, TRUE);
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Session Initialisation Command:[%s]", present(sessionInitialisationCommand));
		}

		if (!finalizeCommand || QuoteStoreValue(methodDesc, handle, finalizeCommand, autoQuoteFinalizationCmd, &sessionFinalisationCommand))
		{
			if (finalizeCommand)
			{
				setStppdbTimer(handle, "Finalization Script", sessionFinalisationCommand, TRUE);
				logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Session Finalisation Command:[%s]", present(sessionFinalisationCommand));
			}

			if (inMainLoop || !sessionOnDemand)
			{
				if (!IsConnected(methodDesc, handle, LOG_DEBUG))
				{
					if (StopKeepAlive(methodDesc, handle))
						status = StartSession(methodDesc, handle);
				}
				else 
				{
					status = REPLAYER_SUCCESS;
					logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "Already connected to Scapa Server!?");
				}

				if (status != REPLAYER_ERROR)
					StartKeepAlive(methodDesc, handle);

				if (status != REPLAYER_SUCCESS && !inMainLoop && maxSessionRecoveries != 0)
				{
					// Now, we've failed, but there are still potential session recoveries left,
					// so if ThinClientStartSession is in the initialisation section then we don't want to 
					// return failure here because that would cause the user to fail initialisation
					// (and to be excluded from the test), which we don't really want.

					summary = (char*)realloc(summary, sizeof(char) * 128);

					sprintf(summary, "ThinClientStartSession always succeeds during test initialisation if there are session recoveries available\0");
					
					status = REPLAYER_SUCCESS;
				}
			}
			else
			{
				summary = (char*)realloc(summary, sizeof(char) * 256);

				sprintf(summary, "SessionOnDemand mode is active - No session created during test initialisation - Persistent Session will be created on-demand\0");
				
				status = REPLAYER_SUCCESS;
			}
		}
	}

	status = LogStatus(methodDesc, handle, status, summary);

	free(summary);

	return status;
}