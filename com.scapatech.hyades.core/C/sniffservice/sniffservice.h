#ifndef _NTSERVICE_H_
#define _NTSERVICE_H_

#include "messages.h"

#define NAME "Scapa Capture Service"
#define PORT "13531"

#define TOGGLE 0

typedef struct
{
	PSID pEveryoneSID;
	PSECURITY_DESCRIPTOR pSD;
	SECURITY_ATTRIBUTES sa;
} SECURITY, *PSECURITY;

typedef struct
{
	BOOL  enabled;
	char  host[100];
	char  port[100];
    char  test[100];
} SHDATA, *LPSHDATA;

typedef struct
{
	DWORD counter;
	SHDATA data;
}
SHMEM, *LPSHMEM;

#define MUTEX_NAME "ScapaSnifferMutexObject"
#define SHMEM_NAME "ScapaSnifferShMemObject"

#define SERVICE_CONTROL_USER 128
#define MAX_DATA 1024

class SniffService
{
	public:
		SniffService();
		virtual ~SniffService();

		BOOL IsInstalled();
		BOOL Install();
		BOOL Uninstall();
		void LogEvent(WORD wType, DWORD dwID,
					  const char* pszS1 = NULL,
					  const char* pszS2 = NULL,
					  const char* pszS3 = NULL);
		BOOL StartService();
		void SetStatus(DWORD dwState);
		BOOL Initialize();
		virtual void Run();
		virtual BOOL OnInit();
		virtual void OnStop();
		virtual void OnInterrogate();
		virtual void OnPause();
		virtual void OnContinue();
		virtual void OnShutdown();
		virtual BOOL OnUserControl(DWORD dwOpcode);
    
		// static member functions
		static void WINAPI ServiceMain(DWORD dwArgc, LPTSTR* lpszArgv);
		static void WINAPI Handler(DWORD dwOpcode);

		// data members
		char name[64];
		SERVICE_STATUS_HANDLE serviceStatus;
		SERVICE_STATUS status;
		BOOL running;

		// Control parameters
		int startParam;
		int incParam;

		// Current state
		int state;

		// static data
		static SniffService* pThis; // nasty hack to get object ptr

	private:
		BOOL CreateSecurityThing(PSECURITY);
		void FreeSecurityThing(PSECURITY);

		BOOL SendData(SOCKET, void *, int);
		BOOL RecvData(SOCKET, void *, int);
		BOOL launchConnectorService(char *);
		BOOL receiveSharedData(SOCKET, SHDATA *);

		HANDLE eventSource;
};

#endif
