#include "replayer.hpp"

int Replayer::ThinClientSetPreConnectionCommand(char *methodDesc, SE_HANDLE *handle, char *command, int delay)
{
	int status = REPLAYER_ERROR;
	char *desc = (char*)malloc(sizeof(char) * (strlen(command) + 96));

	sprintf(desc, "Memory allocation failure\0");

	if (logger->RealloChar(methodDesc, handle, logData, &preConnectionCommand, (int)strlen(command) + 1))
	{
		strcpy(preConnectionCommand, command);
		preConnectionDelay = delay;

		sprintf(desc, "%s:[%s], %s:[%d ms]\0", SESSION_CLIENT_PRELAUNCH_CMD_DESC, present(preConnectionCommand), SESSION_CLIENT_PRELAUNCH_DELAY_DESC, preConnectionDelay);

		status = REPLAYER_SUCCESS;
	}
	
	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}

