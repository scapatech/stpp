#ifndef __COMMON_CLIENT__
#define __COMMON_CLIENT__ 

#include "windows.h"
#include "logger.hpp"

#define COMMON_CLIENT_SUCCESS			0x00000000
#define COMMON_CLIENT_ERROR				0x00000001

#define CONTROL_CHANNEL_REQUEST			0x00000000
#define CONTROL_CHANNEL_RESPONSE		0x00000001

class CommonClient
{
	private:
		HANDLE hControlRqPipe;
		HANDLE hControlRsPipe;
		HANDLE hResonatorPipe;

	public:
		CommonClient(void);
		~CommonClient(void);
		int Initialize(HANDLE hControlRq, HANDLE hControlRs, HANDLE hResonator);
		int ReadFromAgent(short channel ,BYTE data[], int length, SE_HANDLE *engineHandle, Logger *log, LoggerUser *userData);
		int WriteToAgent(short channel, BYTE data[], int length, SE_HANDLE *engineHandle, Logger *log, LoggerUser *userData);
		void CommonClient::GetMessageTypeName(int type, char *name);
};



#endif /* __COMMON_CLIENT__ */