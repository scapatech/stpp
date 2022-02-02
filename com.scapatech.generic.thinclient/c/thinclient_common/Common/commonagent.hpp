#include <wfapi.h>   // Citrix Server SDK
#include "Wtsapi32.h"  // Terminal services SDK
#include "logger.hpp"
#include "message.hpp"

#ifndef __COMMON_AGENT__
#define __COMMON_AGENT__

#ifndef METAGENT_XP
#define MAP_RDPVCBRIDGE
#include "vdp_rdpvcbridge.h"
#endif

#define CONNECTION_TYPE_ICA			0x00000000
#define CONNECTION_TYPE_RDP			0x00000001
#define CONNECTION_TYPE_TCP			0x00000002
#define CONNECTION_TYPE_UNK			0x00000003

#define CONNECTION_TYPE_ICA_STR		"ICA"
#define CONNECTION_TYPE_RDP_STR		"RDP"
#define CONNECTION_TYPE_TCP_STR		"TCP"
#define CONNECTION_TYPE_UNK_STR		"UNKNOWN"

#define VC_NAME	"STPP_VC"
//#define RDP_CLIENT_TO_SERVER_CHANNEL_NAME	"ScCtlRq"
//#define RDP_SERVER_TO_CLIENT_CHANNEL_NAME	"ScCtlRs"
//#define RDP_RESONATOR_CHANNEL_NAME		"ScRes"

#define CONTROL_CHANNEL_REQUEST		0x00000000
#define CONTROL_CHANNEL_RESPONSE	0x00000001

#define CITRIX_MAX_PACKET_SIZE		2044

#define VC_TYPES					3

#define CLIENT_CONNECT_TIMEOUT_DESC		"Client-Connect-Timeout"
static const int clientConnectTimeout = 10000;

typedef struct _ReadBuffer
{
	BYTE data[CITRIX_MAX_PACKET_SIZE];
	BYTE *next;
	BYTE *last;

} ReadBuffer;

class CommonAgent
{
	private:
		
		int establishedConnectionType;

		SOCKET stcpListenerSocket;

		BOOL WTSAPILoaded;
		BOOL WFAPILoaded;
		BOOL STCPLoaded;

		int tcpConnectionPort;

		Logger *logger;
		LoggerUser *logData;

		CRITICAL_SECTION wcs;
		CRITICAL_SECTION rcs;

		HANDLE hControlICAChannel;

		HANDLE hControlRDPChannel;

		MessageChannel *rdpChannel;
		MessageChannel *tcpChannel;

		ReadBuffer rqReadBuffer;
		ReadBuffer rsReadBuffer;

		SOCKET GetSocket();

		void LoadWFAPI(char *methodDesc);
		void LoadWTSAPI(char *methodDesc);
		void LoadSTCP(char *methodDesc);

		int ICAWriteToClient(char* methodDesc, int connType, int onFail, short channel, BYTE data[], int length);
		int ICAReadFromClient(char* methodDesc, int connType, short channel ,BYTE data[], int length, int timeout, char* timeoutDesc, int onFail);
		int ICAChannelRead(char* methodDesc, int connType, short channel, ReadBuffer *buf, int timeout, char* timeoutDesc, int onFail);

		BOOL IsSessionConnected(char* methodDesc, int connType, int failLog);
		BOOL IsChannelConnected(char* callingMethod, int connType, int failLog);

	public:
		CommonAgent(void);
		~CommonAgent(void);

		int sessionIdleTimeout;
		int testTimeout;
		int testTimeoutRemains;
		BOOL reconnectable;
		int channelTimeout;

		int Initialise(char* methodDesc, Logger *log, LoggerUser *data, int timeOut, int tcpPort, char* enforcedProtocol);

		int ConnectClient(char* methodDesc, char **protType, int connectCount);

		BOOL IsSelfTestMode(void);

		BOOL CheckForICA(char *methodDesc);
		BOOL CheckForRDP(char *methodDesc);
		BOOL CheckForTCP(char *methodDesc);

		BOOL SendBeginResponse(char *methodDesc, int connType, int connCount, int onFail);

		void CleanupRDP(char* methodDesc);
		void CleanupICA(char* methodDesc);
		void CleanupTCP(char* methodDesc);

		int PingResonator(void);
		
		int RecvMsgFromClient(char* methodDesc, int connType, int timeout, char *timeoutDesc, int onFail, Message *message);
		int SendMsgToClient(char* methodDesc, int connType, int onFail, Message *message);
		int SendToClient(char *methodDesc, int connType, int onFail, int type, char* fmt,...);
		
		int GetConnectionType();

		static char* ConnectionTypeToString(int connType);
		static int ConnectionTypeFromString(char* connTypeStr);

		static void ClockMillis(LONGLONG *d);

		void CloseVirtualChannels(char* methodDesc, char** protType);
};

typedef struct _VCTest
{
	CommonAgent *agent;
	int type;
	BOOL running;
	char *methodDesc;
	int connectCount;
} VCTest;

//for dynamically loading citrix SDK dll
typedef HANDLE (WINAPI *PWFVIRTUALCHANNELOPEN)(IN HANDLE hServer, IN DWORD SessionId, IN LPSTR pVirtualName /* ANSI name */);

typedef BOOL (WINAPI *PWFVIRTUALCHANNELREAD)(IN HANDLE hChannelHandle, IN ULONG TimeOut, OUT PCHAR Buffer, IN ULONG BufferSize, OUT PULONG pBytesRead);

typedef BOOL (WINAPI *PWFVIRTUALCHANNELWRITE)(IN HANDLE hChannelHandle, IN PCHAR Buffer, IN ULONG Length, OUT PULONG pBytesWritten);

typedef BOOL (WINAPI *PWFVIRTUALCHANNELCLOSE)(IN HANDLE hChannelHandle);

typedef BOOL (WINAPI *PWFQUERYSESSIONINFORMATIONW)(IN HANDLE hServer, IN DWORD SessionId, IN WF_INFO_CLASS WFInfoClass, OUT LPWSTR * ppBuffer, OUT DWORD * pBytesReturned);

typedef BOOL (WINAPI *PWFQUERYSESSIONINFORMATIONA)(IN HANDLE hServer, IN DWORD SessionId, IN WF_INFO_CLASS WFInfoClass, OUT LPSTR * ppBuffer, OUT DWORD * pBytesReturned);

typedef VOID (WINAPI *PWFFREEMEMORY)(IN PVOID);


//for dynamically loading terminal services SDK dll

/*
typedef HANDLE (WINAPI *PWTSVIRTUALCHANNELOPEN)(IN HANDLE hServer, IN DWORD SessionId, IN LPSTR pVirtualName);

typedef BOOL (WINAPI *PWTSVIRTUALCHANNELREAD)(IN HANDLE hChannelHandle, IN ULONG TimeOut, OUT PCHAR Buffer, IN ULONG BufferSize, OUT PULONG pBytesRead);

typedef BOOL (WINAPI *PWTSVIRTUALCHANNELWRITE)(IN HANDLE hChannelHandle, IN PCHAR Buffer, IN ULONG Length, OUT PULONG pBytesWritten);

typedef BOOL (WINAPI *PWTSVIRTUALCHANNELQUERY)(IN HANDLE hChannelHandle, IN WTS_INFO_CLASS WTSInfoClass, OUT PVOID *ppBuffer, OUT DWORD * pBytesReturned);

typedef BOOL (WINAPI *PWTSVIRTUALCHANNELCLOSE)(IN HANDLE hChannelHandle);

typedef BOOL (WINAPI *PWTSQUERYSESSIONINFORMATIONW)(IN HANDLE hServer, IN DWORD SessionId, IN WTS_INFO_CLASS WTSInfoClass, OUT LPWSTR * ppBuffer, OUT DWORD * pBytesReturned);

typedef BOOL (WINAPI *PWTSQUERYSESSIONINFORMATIONA)(IN HANDLE hServer, IN DWORD SessionId, IN WTS_INFO_CLASS WTSInfoClass, OUT LPSTR * ppBuffer, OUT DWORD * pBytesReturned);

typedef VOID (WINAPI *PWTSFREEMEMORY)(IN PVOID);
*/



#endif /* __COMMON_AGENT__ */