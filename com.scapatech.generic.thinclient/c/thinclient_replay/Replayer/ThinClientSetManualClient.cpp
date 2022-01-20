#include "replayer.hpp"

int Replayer::ThinClientSetManualClient(char *methodDesc, SE_HANDLE *handle, char *manualClientExe)
{
	int status = REPLAYER_ERROR;
	char *desc = (char*)malloc(sizeof(char) * (strlen(manualClientExe) + 48));

	sprintf(desc, "Memory allocation failure\0");

	if (logger->RealloChar(methodDesc, handle, logData, &sessionClientLaunchCommand, (int)strlen(manualClientExe) + 1))
	{
		sprintf(sessionClientLaunchCommand, "%s\0", manualClientExe);
		setStppdbTimer(handle, "ManualClient", sessionClientLaunchCommand, TRUE);

		sprintf(desc, "%s:[%s]\0", SESSION_CLIENT_LAUNCH_CMD_DESC, present(sessionClientLaunchCommand));

		status = REPLAYER_SUCCESS;
	}
	
	LogStatus(methodDesc, handle, status, desc);

	free(desc);

	return status;
}
