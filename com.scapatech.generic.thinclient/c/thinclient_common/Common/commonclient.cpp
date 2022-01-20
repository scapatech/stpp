#include "commonclient.hpp"
#include "stdio.h"
#include "shared.hpp"

CommonClient::CommonClient(void){}

CommonClient::~CommonClient(void){}

int CommonClient::Initialize(HANDLE hControlRq, HANDLE hControlRs, HANDLE hResonator)
{
	hControlRqPipe = hControlRq;
	hControlRsPipe = hControlRs;
	hResonatorPipe = hResonator;
		
	return COMMON_CLIENT_SUCCESS;
}

int CommonClient::WriteToAgent(short channel, BYTE data[], int length, SE_HANDLE *handle, Logger *logger, LoggerUser *userData)
{
	char methodDesc[] = "CommonClient::WriteToAgent";

	DWORD total = 0;	
	DWORD written = 0;
	
	while((int)total < length)
	{
		if(channel == CONTROL_CHANNEL_REQUEST)
		{
			if(WriteFile(hControlRqPipe, (LPCVOID)&data[total], length - written, &written, NULL) == 0)
			{
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, userData, "Failed. WriteFile() on virtual request channel failed.");
				return COMMON_CLIENT_ERROR;
			}
		}
		else if (channel == CONTROL_CHANNEL_RESPONSE)
		{
			if(WriteFile(hControlRsPipe, (LPCVOID)&data[total], length - written, &written, NULL) == 0)
			{
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, userData, "Failed. WriteFile() on virtual response channel failed.");
				return COMMON_CLIENT_ERROR;
			}
		}
		else
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, userData, "Failed. Unrecognised virtual channel identifier: %d", channel);
			return COMMON_CLIENT_ERROR;
		}

		total += written;
	}

	return COMMON_CLIENT_SUCCESS;
}

int CommonClient::ReadFromAgent(short channel, BYTE data[], int length, SE_HANDLE *handle, Logger *logger, LoggerUser *userData)
{
	char methodDesc[] = "CommonClient::ReadFromAgent";

	DWORD total = 0;	
	DWORD read = 0;

	while((int)total < length)
	{		
		if(channel == CONTROL_CHANNEL_REQUEST)
		{
			if(ReadFile(hControlRqPipe, (LPVOID)&data[total], length - read, &read, NULL) == 0)
			{
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, userData, "Failed. ReadFile() on virtual request channel failed.");
				return COMMON_CLIENT_ERROR;
			}
		}
		else if(channel == CONTROL_CHANNEL_RESPONSE)
		{
			if(ReadFile(hControlRsPipe, (LPVOID)&data[total], length - read, &read, NULL) == 0)
			{
				logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, userData, "Failed. ReadFile() on virtual response channel failed.");
				return COMMON_CLIENT_ERROR;
			}
		}
		else
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, userData, "Failed. Unrecognised virtual channel identifier: %d", channel);
			return COMMON_CLIENT_ERROR;
		}
		
		total += read;
	}

	return COMMON_CLIENT_SUCCESS;
}

