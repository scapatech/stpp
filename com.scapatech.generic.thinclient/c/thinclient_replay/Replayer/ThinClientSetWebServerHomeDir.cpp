#include "replayer.hpp"

int Replayer::ThinClientSetWebServerHomeDir(char *methodDesc, SE_HANDLE *handle, char *home)
{
	int status = REPLAYER_ERROR;
	char *desc = (char*)malloc(sizeof(char) * (strlen(home) + 64));

	sprintf(desc, "Memory allocation failure\0");

	if (logger->RealloChar(methodDesc, handle, logData, &webhome, (int)strlen(home) + 1))
	{
		strcpy(webhome, home);

		sprintf(desc, "Web Server Home Dir:[%s]\0", present(webhome));

		status = REPLAYER_SUCCESS;
	}

	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}

