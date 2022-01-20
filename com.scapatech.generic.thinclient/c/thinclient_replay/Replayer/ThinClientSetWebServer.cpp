#include "replayer.hpp"

int Replayer::ThinClientSetWebServer(char *methodDesc, SE_HANDLE *handle, char *server)
{
	int status = REPLAYER_ERROR;
	char *desc = (char*)malloc(sizeof(char) * (strlen(server) + 64));

	sprintf(desc, "Memory allocation failure\0");

	if (logger->RealloChar(methodDesc, handle, logData, &webserver, (int)strlen(server) + 1))
	{
		strcpy(webserver, server);

		if (isValid(server))
		{
			logData->broker = (char *)realloc(logData->broker, strlen(server) + 1);
			sprintf(logData->broker, "%s\0", server);
		}

		sprintf(desc, "Web Server:[%s]\0", present(webserver));

		status = REPLAYER_SUCCESS;
	}
	
	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}