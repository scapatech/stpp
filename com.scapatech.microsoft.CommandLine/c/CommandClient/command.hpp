extern "C"
{
	#include "engineutils.h"
}

#define COMMANDCLIENT_SUCCESS				0x00000000
#define	COMMANDCLIENT_ERROR_METHOD			0x00000001
#define COMMANDCLIENT_ERROR_ARGUMENT		0x00000002
#define COMMANDCLIENT_ERROR_STARTUP			0x00000003
#define COMMANDCLIENT_ERROR_CALLCOMMAND		0X00000004
#define COMMANDCLIENT_ERROR_CLEANUP			0X00000005

#define COMMANDCLIENT_METHOD_STARTUP				0x00000001
#define COMMANDCLIENT_METHOD_CALLCOMMAND			0x00000002
#define COMMANDCLIENT_METHOD_CLEANUP				0x00000003
#define COMMANDCLIENT_METHOD_SLEEP					0x00000004
#define COMMANDCLIENT_METHOD_STPPDB_TIMER_PROPERTY	0x00000005

typedef struct CommandClient
{
} CommandClient;

int Startup(SE_HANDLE *handle, CommandClient **ppClient);
int CallCommand(SE_HANDLE *handle, CommandClient *pClient, char *command);
int Cleanup(SE_HANDLE *handle, CommandClient **ppClient);
int MySleep(SE_HANDLE *handle, int sleepTime);

typedef BOOL (*t_SetStppdbTimer)(SE_HANDLE *handle, const char *name, const char *value, BOOL standard);
t_SetStppdbTimer setStppdbTimer;


