#ifndef __SHARED_HPP__
#define __SHARED_HPP__

#include "logger.hpp"
#include "io.hpp"

// PROTOCOLS
#define PROTOCOL_NONE	0
#define PROTOCOL_RDP	1
#define PROTOCOL_ICA	2
#define PROTOCOL_TCP	3

#define PIPE_NAME_SIZE	128
#define CHANNEL_NAME	"STPP_VC"

#define SCAPA_REGKEY		"SOFTWARE\\Scapa\\com.scapatech.generic.thinclient"
#define SHMEM_REGKEY		"SharedMemory"
#define SRVPID_REGKEY		"ServerPID"
#define PIPENAME_REGKEY		"NamedPipe"

int SetPipeName(char* methodDesc, void* se, Logger *logger, LoggerUser *logData, char shmem[], char pipeName[], BOOL envOnly);

int RegisterGlobalClient(char* methodDesc, void* se, Logger *logger, LoggerUser *logData, char shmem[], char pipeName[]);
int GetNextGlobalClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[], char serverPID[]);
int RemoveGlobalClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char shmem[], char pipeName[]);

HANDLE CreateHostLevelMutex(char* methodDesc, void* se, Logger* logger, LoggerUser *logData, char* mutexName);
BOOL AwaitMutex(char* methodDesc, void* se, Logger* logger, LoggerUser *logData, HANDLE mutex, DWORD timeout, char* name);
BOOL ReleaseMutex(char* methodDesc, void* se, Logger* logger, LoggerUser *logData, HANDLE mutex, char* name);

HANDLE CreateAccessibleNamedPipe(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char* pipeName);

int GetScriptPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char pipeName[]);
int SetScriptPipeName(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char pipeName[]);

BOOL ConnectClient(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE *pipe, int** shmem, int protocol);

void UnmapSharedMemory(int *shmem);

void CheckThrottle(DWORD size, BYTE *data, BOOL *throttle, int *sleepTime);

int RunCommand(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, char *cmd, char **out);

BOOL AwaitPipeClientConnection(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* clientDesc, int* timeout, char* timeoutDesc, HANDLE interruptEvent, int onFails);

LONGLONG Now();

#endif
