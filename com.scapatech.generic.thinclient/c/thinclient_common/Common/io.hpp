#ifndef __IO__
#define __IO__

#define IO_SUCCESS			0x00000000
#define IO_ERROR			0x00000001
#define IO_TIMEOUT			0x00000002

#define STD_SMALL_TIMEOUT	(5000)
#define SMALL_TIMEOUT_DESC	"Standard-Small-Timeout"

#define STD_DATA_CHUNK_TIMEOUT			(60000)
#define STD_DATA_CHUNK_TIMEOUT_DESC		"Standard-Data-Chunk-Timeout"

int IO(BOOL read, HANDLE hFile, void *se, Logger *logger, LoggerUser *logData, char* callingMethod, LPVOID buffer, DWORD required, LPDWORD bytes, int timeout, char* timeoutDesc, int onFail);

BOOL ReadFromPipe(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, LPDWORD sz, BYTE **data, unsigned int maxDataSize);

BOOL SendInt(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* destinationDesc, int val, char* valDesc);
BOOL RecvInt(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* sourceDesc, int* val, char* valDesc);

#endif