#ifndef __REPLAYER__
#define __REPLAYER__

#include "logger.hpp"
#include "fileutil.hpp"
#include "ThinClientWrapper.h"
#include "hashtable.h"
#include "message.hpp"
#include "shared.hpp"
#include "cmdutil.hpp"
#include <jni.h>
#include <tchar.h>
#include <stdio.h>
#include "Timers.hpp"
#include "scapaapi.h"

extern "C"
{
	#include "engineutils.h"
}

#define SE_STRING_CHARS(p)	((*(SE_STRING *)(p)).data)
#define SE_STRING_ALLOC(p)	((*(SE_STRING *)(p)).size)

#ifndef VK_BROWSER_BACK /* not defined in old header file */
	#define VK_BROWSER_BACK        0xA6
	#define VK_BROWSER_FORWARD     0xA7
	#define VK_BROWSER_REFRESH     0xA8
	#define VK_BROWSER_STOP        0xA9
	#define VK_BROWSER_SEARCH      0xAA
	#define VK_BROWSER_FAVORITES   0xAB
	#define VK_BROWSER_HOME        0xAC

	#define VK_VOLUME_MUTE         0xAD
	#define VK_VOLUME_DOWN         0xAE
	#define VK_VOLUME_UP           0xAF
	#define VK_MEDIA_NEXT_TRACK    0xB0
	#define VK_MEDIA_PREV_TRACK    0xB1
	#define VK_MEDIA_STOP          0xB2
	#define VK_MEDIA_PLAY_PAUSE    0xB3
	#define VK_LAUNCH_MAIL         0xB4
	#define VK_LAUNCH_MEDIA_SELECT 0xB5
	#define VK_LAUNCH_APP1         0xB6
	#define VK_LAUNCH_APP2         0xB7
#endif

// UI SESSION TYPES
#define SESSIONTYPE_MAN	0
#define SESSIONTYPE_XAP	1
#define SESSIONTYPE_XDT	2
#define SESSIONTYPE_VWV	3
#define SESSIONTYPE_HZN	4
#define SESSIONTYPE_MRD	5
#define SESSIONTYPE_RDP	6
#define SESSIONTYPE_ICA	7
#define SESSIONTYPE_STM	8
#define SESSIONTYPE_FAT	9
#define SESSIONTYPE_TCP	10

// ERRORS
#define REPLAYER_SUCCESS				0x00000000
#define REPLAYER_WARNING				0x00000001
#define REPLAYER_ERROR					0x00000002

// KEYSTROKES
#define KEY_STROKE		0
#define KEY_DOWN		1
#define KEY_UP			2

// LEGACY RETRY KEYSTROKES
#define RETRY_KEY_RETURN	"RETURN"
#define RETRY_KEY_ESCAPE	"ESCAPE"
#define RETRY_KEY_SPACE		"SPACE"
#define RETRY_KEY_NONE		"NONE"
#define RETRY_KEY_EXTRA		"EXTRA-KEYSTROKES"

#define READ_SUCCESS	0
#define READ_ERROR		1
#define READ_EOF		2
#define READ_NEWLINE	3

// SCRIPT STATES
#define SCRIPT_NOT_RUNNING	0
#define SCRIPT_INITIALISING 1
#define SCRIPT_INITIALISED	2
#define SCRIPT_RUNNING		3
#define SCRIPT_FINALISING	4
#define SCRIPT_FINALISED	5

#define isquote(ch) (ch == '\"')
#define isnewline(ch) (ch == '\n') || (ch == '\r') 
#define isdelim(ch) (ch == '\t') || (ch == ' ') || (ch == ';') || (ch == '|') || (ch == ',')
#define iscomment(ch) (ch == '\'')

typedef SE_INT (*wrapperEntryPoint_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
typedef BOOL (*t_SetStppdbTimer)(SE_HANDLE *handle, const char *name, const char *value, BOOL standard);
typedef BOOL(*t_Gunzip)(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity);

extern Logger *logger;
extern LoggerUser nullData;

extern CRITICAL_SECTION connectToClientCS;

extern SE_XLibrary engineutils;
extern BOOL engineUtilsLoaded;

/*
extern SE_TRACE_VERDICT SE_TraceVerdict;
extern SE_TRACE_IS_BROKEN SE_TraceIsBroken;
extern SE_TRACE_SST SE_TraceSSTimer;
extern SE_TRACE_SST_DS SE_TraceSSTimerDS;
extern SE_TRACE_SLEEP_TIME SE_TraceSleepTime;
extern SE_GET_PICKER_INDEX SE_GetPickerIndex;
extern SE_GET_PICKER_UNIFORM SE_GetPickerUniform;
extern SE_GET_PICKER_SEQUENTIAL SE_GetPickerSequential;
*/

extern t_SetStppdbTimer setStppdbTimer;
extern t_Gunzip Gunzip;
extern LONGLONG testStartTime;
extern BOOL gTransientSession;
extern CRITICAL_SECTION sendKeyCS;
extern CRITICAL_SECTION keystrokesCS;

static short CLIENT_LAUNCH_SYNCH_NONE = 0;		// Zero exclusion
static short CLIENT_LAUNCH_SYNCH_MIN = 1;		// Min exclusion - only registering client details is serialised (aka 'login storm').
static short CLIENT_LAUNCH_SYNCH_LAUNCH = 2;	// Launch exclusion - only session-client launch is serialised (virtual channel driver MUST inherit session-client launch environment).
static short CLIENT_LAUNCH_SYNCH_CONNECT = 3;	// Connect exclusion (default) - the full launch-and-connect cycle is serialised.

class Replayer
{
	private:
		
		LoggerUser *logData;

		// There are sometimes (usually?) 4 extra args on all ThinClient calls (not sure why - something to do with jni perhaps?).
		// We can usually ignore them, but we do need to take them into acccount when processing ThinClient pseudo-api calls that have
		// a variable args list.
		int extraArgs;

		// Config - Note: a few important config properties, like username, servername, domain, are stored in the logData struct
		char *password;
		char *preConnectionCommand;
		char *sessionClientLaunchCommand;
		char *serverWorkingDirectory;
		char *connectionFile;
		char *resolvedConnectionFile;
		char *connectionFileValidator;
		char *extraKeystrokes;
		char *retryKeystrokes;
		char *serverStartupProgram;
		char *scriptCommand;
		char *generalisationFiles;
		char *scriptCleanupCommand;
		char *sessionInitialisationCommand;
		char *sessionFinalisationCommand;
		char *webserver;
		char *webhome;
		char *webprovider;
		char *sessionClientWindowClass;
		char *sessionClientWindowTitle;
		char *sessionClientWindowTitleDetok;
		char *sessionValidationWindowClass;
		char *sessionValidationWindowTitle;
		char *sessionValidationWindowProcess;
		char *tmpConnectionFileName;
		char* scriptUsr;
		char* scriptDom;
		char* scriptPwd;

		BOOL replayerEngineUtilsLoaded;
		BOOL thickClient;
		BOOL localScript;
		BOOL headless;
		BOOL foundWindow;
		BOOL unmodifiedScript;
		BOOL timeSessionStartUp;
		BOOL doScreenDumpOnTimeout;
		BOOL killClientOnConnectFail;
		BOOL killClientOnDisconnectFail;
		BOOL autoQuoteScriptExecutable;
		BOOL autoQuoteScriptArguments;
		BOOL autoQuoteInitializationCmd;
		BOOL autoQuoteFinalizationCmd;
		BOOL autoQuoteRecoveryCmd;
		BOOL websecure;
		BOOL sessionReconnectable;

		WORD startupKey;

		int metagentPort;

		int sessionType;
		int protocol;
		int	connectionType;
		int preConnectionDelay;
		int preConnectionTimeout;
		int hres;
		int vres;
		int postAppProgDelay;		
		
		int maxSessionRecoveries;
		int serverConnectMaxRetries;
		int reconnectDelay;
		int keystrokeDelay;
		int checkTestStoppedPeriod;
		int scriptListStartIndex;

		int preLaunchToolRetriesInternal;
		int preLaunchToolRetryDelayInternal;
		int	pcoipPort;

		int testTimeout;
		int channelTimeout;
		int sessionClientStartupTimeout;
		int sessionConnectTimeout;
		int sessionValidationTimeout;
		int sessionInitialisationCommandTimeout;
		int sessionFinalisationCommandTimeout;
		int sessionClientShutdownTimeout;
		int sessionIdleTimeout;	

		int scriptListIndex;
		int scriptListCount;
		int maxScriptRecoveries;
		int scriptAttempt;

		int scriptIdleTimeout;
		int scriptStartupTimeout;
		int scriptInitialisationTimeout;
		int scriptExecutionTimeout;
		int scriptFinalisationTimeout;
		int scriptShutdownTimeout;
		int scriptCleanupCommandTimeout;

		// Runtime State
		int vcInitErr;
		BOOL serverConnected;
		BOOL tcpChannelConnected;
		BOOL sessionAbandoned;

		int scriptState;
		int scriptFailureCount;
		int sessionRecoveryCount;
		int reconnectCount;

		int timerFailCount;
		int scriptReturnCode;
		
		BOOL inMainLoop;
		BOOL persistentSession;
		BOOL sessionOnDemand;
		BOOL sessionDemanded;
		BOOL scriptDemanded;
		BOOL loopyScript;
		BOOL illicitScapaLoopHandled;
		BOOL deleteResolvedConnectionFile;
		
		BOOL testStopped;

		CRITICAL_SECTION scriptStateChangeCS;
		CRITICAL_SECTION testStopCS;

		Timers *timers;

		// Session Client
		HANDLE sessionClient;
		int sessionClientPID;
		int sessionClientTID;
		HWND hSessionClientWindowHandle;
		HANDLE sessionLaunchStartedEvent;
		HANDLE sessionClientLaunchedEvent;
		BOOL rdp6;
		BOOL rdp8;

		HWND hWnd;
		HWND rdp8NagWnd;

		// Channels
		MessageChannel *writeChannel;
		MessageChannel *readChannel;
		
		char controlRqPipeName[128];
		char controlRsPipeName[128];
		char resonatorPipeName[128];

		short clientLaunchSynchMode;

		CRITICAL_SECTION metagentWriteSerialiserCS;
		
		HANDLE hResonatorPipe; // Unused, but virtual channel drivers will fail if we don't create it.

		// KeepAlive
		HANDLE hKeepAliveThread;
		HANDLE hKeepAliveEvent;
		
		// TCP Virtual Channel
		HANDLE tcpChannel_Thread;
		Logger *tcpvcLogger;
		LoggerUser *tcpvcLogData;
		int tcpPort;
		char* tcpHost;

		HANDLE processesSnapshot;
		
		// ThinClient Runtime Extra Variables
		BOOL blAutores;
		BOOL blBand;
		BOOL blWait;
		int autoResValue;
		int bandValue;
		int waitValue;
		int pickerValue;

		// Transient variables used to keep track of and log progress as we search for the session client window
		int findWindowSweepCount;
		int findWindowWindowCount;

		// A list of unique data-collection agent-types (e.g. 'WINPERF'). We keep track of these so we can destroy their corresponding agents in the TestController in the event of the Session/Metagent failing. 
		char** dataCollectorTypes;
		int dataCollectorTypesCount;
		BOOL* dataCollectorTypeRegistereds;

		int* transportAgents;
		int transportAgentsCount;
		BOOL* transportAgentRegistereds;

		int SetEngineUtils(char *methodDesc, SE_HANDLE *handle, SE_XLibrary *engineutils);

		void StartKeepAlive(char *methodDesc, SE_HANDLE *handle);
		BOOL StopKeepAlive(char *methodDesc, SE_HANDLE *handle);
		BOOL IsKeepAliveRunning(DWORD timeout);
		
		int StartSession(char *methodDesc, SE_HANDLE *handle);
		BOOL SessionClientLaunch(char *callingMethod, SE_HANDLE *handle, int *sleep);
		int SessionConnect(char *methodDesc, SE_HANDLE *handle, WORD key);
		void SendKey(char *methodDesc, SE_HANDLE *handle, HWND window, WORD key, int state);
		void ForceWindowFocus(char* methodDesc, SE_HANDLE *handle, HWND window);
		int SetInitialProg(char *methodDesc, char *appprog, int type, int delay, SE_HANDLE *handle);
		int SetServerLogging(char *callingMethod, SE_HANDLE *handle);
		int ValidateSession(char *callingMethod, SE_HANDLE* handle);
		BOOL doSessionValidation();
		int SessionInitialise(char *callingMethod, SE_HANDLE *handle);
		int SessionInitialised(char *callingMethod, SE_HANDLE *handle);
		int SessionFinalise(char *callingMethod, SE_HANDLE *handle);
		BOOL SessionClientPreLaunch(char* methodDesc, SE_HANDLE *handle);
		BOOL ValidateConnectionFile(char* methodDesc, SE_HANDLE *handle);
		BOOL LaunchManualSession(char *methodDesc, SE_HANDLE *handle, int *launchedPid);
		BOOL LaunchLauncherSession(char* methodDesc, SE_HANDLE *handle);

		BOOL ShPwd(char* methodDesc, SE_HANDLE *handle, BOOL hide);

		int StartScript(char *methodDesc, SE_HANDLE *handle);

		void InitialiseStartupData(char *methodDesc, SE_HANDLE *handle);
		BOOL AnalyzeSessionClientLaunchCommand(char* methodDesc, SE_HANDLE *handle);
		BOOL ConnectSessionClient(char* methodDesc, SE_HANDLE *handle);
		BOOL FindSessionClientWindow(char *methodDesc, SE_HANDLE *handle);

		int SendKeystrokes(char *methodDesc, SE_HANDLE *handle, HWND hwnd, char *keystrokes, int* totalSleep);
		int SendExtraKeyStrokes(char *methodDesc, SE_HANDLE *handle, int* totalSleep);
		void SendRetryKeyStrokes(char *methodDesc, SE_HANDLE *handle);
		
		void ReadConfigLine(char *methodDesc, SE_HANDLE *handle, char *line);
		void ReadConfigProperty(char *methodDesc, SE_HANDLE *handle, char *name, char *value);
		void ReadConfigPropertyString(char *methodDesc, SE_HANDLE *handle, char *name, char *value, char **property);
		void ReadConfigPropertyBoolean(char *methodDesc, SE_HANDLE *handle, char *name, char *value, BOOL *property);
		void ReadConfigPropertyInteger(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property);
		void ReadConfigPropertyTimeout(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property);
		void ReadConfigPropertyRetries(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property);
		void ReadConfigPropertyDelay(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property);
		void ReadConfigPropertyPort(char *methodDesc, SE_HANDLE *handle, char *name, char *value, int *property);

		int isFileReference(char* methodDesc, SE_HANDLE* handle, char* file);

		BOOL ResolveTokens(char* methodDesc, SE_HANDLE *handle, char* cmdIn, char** cmdOut, BOOL initialise, BOOL ignoreCF, BOOL hide);
		int ReplaceToken(char* methodDesc, SE_HANDLE *handle, char* replacement, int token, int tokenSpecific, char** cmdOut, int *indexIn, int *indexOut, int* outLen, BOOL numeric, BOOL sizingSweep, BOOL hide);
		int EncryptRDPPassword(char* methodDesc, SE_HANDLE *handle, char* in, char** out);

		BOOL CreateNamedPipes(char* methodDesc, SE_HANDLE *handle);
		void DestroyNamedPipes(char* methodDesc, SE_HANDLE *handle);

		void SetSessionClient(HANDLE sessionClientHandle);
		HANDLE GetSessionClient();
		void TerminateSessionClient(char* methodDesc, SE_HANDLE* handle);

		void Timer(char* methodDesc, SE_HANDLE *handle, char* name, char* desc, int value, int wait);

		
		int sendKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest );
		int sendRegularKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pDest );
		int sendALTKeystrokes(char* methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest );
		int sendALTGRKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest );
		int sendCTRLKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest );
		int sendSHIFTKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest );
		int doPauseKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pDest );
		int isSendKeyToken(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pDest, char *token, WORD key );
		
		
		BOOL LaunchResonatorClient(char *methodDesc, SE_HANDLE *handle);

		int RecoverSession(char *methodDesc, SE_HANDLE *handle);
		int CheckScript(char *callingMethod, SE_HANDLE *handle);
		int RecoverScript(char *callingMethod, SE_HANDLE *handle);

		int FinishSession(char* methodDesc, SE_HANDLE *handle, int onNotConnected);
		void AbandonSession(char* methodDesc, SE_HANDLE *handle, char* reason, int onNotConnected);

		int SetScript(char *methodDesc, SE_HANDLE *handle);

		int ProcessMessage(char* callingMethod, Message* msg, SE_HANDLE *handle, BOOL honour);
		int AwaitMessage(char* callingMethod, int messageType, SE_HANDLE *handle);
		void GetTimeoutForMessage(char* methodDesc, int messageType, int* timeout, char** timeoutDesc, SE_HANDLE *handle);

		int ServerStarted(char *methodDesc, Message *message, SE_HANDLE *handle);
		int ServerKeepAlive(char *methodDesc, SE_HANDLE *handle);
		
		int ScapaAutoBeginLoop(char *methodDesc, Message *message, SE_HANDLE *handle);
		int ScapaAutoEndLoop(char *methodDesc, Message *message, SE_HANDLE *handle);
		int ScapaStart(char *methodDesc, Message *message, SE_HANDLE *handle);
		int ScapaFinish(char *methodDesc, Message *message, SE_HANDLE *handle);
		int ScapaTimer(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaSetTimer(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaSetTimerDS(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaSetTimerClient(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaMsg(char *methodDesc, Message *response, SE_HANDLE *handle);
		int ScapaRendezvous(char *methodDesc, Message *response, SE_HANDLE *handle, BOOL honour);
		int ScapaGetLocalString(char *methodDesc, Message *response, SE_HANDLE *handle);
		int ScapaSetVerdict(char *methodDesc, Message *response, SE_HANDLE *handle);
		int ScapaGetClientHostName(char *methodDesc, SE_HANDLE *handle);
		int ScapaGetClientPID(char *methodDesc, SE_HANDLE *handle);
		int ScapaGetClientAgentID(char *methodDesc, SE_HANDLE *handle);
		int ScapaRunClientCommand(char *methodDesc, Message *response, SE_HANDLE *handle, BOOL honour);
		int ScapaPullFile(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaStopScript(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaStopTest(char *callingMethod, Message *response, SE_HANDLE *handle);
		int ScapaTraceStats(char *callingMethod, Message *response, SE_HANDLE *handle);
		
		int ManageAgent(char *callingMethod, Message *response, SE_HANDLE *handle);
		int TransportData(char *callingMethod, Message *response, SE_HANDLE *handle);

		int ScapaDecrypt(char *callingMethod, Message *response, SE_HANDLE *handle);

		void gunzip(SE_HANDLE *handle, char* methodDesc, Logger* logger, LoggerUser* logData, unsigned char* body, int size);

		void SynchTransportAgentRegistry(char* methodDesc, SE_HANDLE* handle, int transportAgentId, int mode);

		int StartLoop(char* callingMethod, SE_HANDLE *handle, BOOL enterLoop);
		int StartLoop(char* callingMethod, SE_HANDLE *handle, BOOL enterLoop, int autores, int bandwidth, int wait, int picker);
		int StillRunning(char *methodDesc, BOOL fromScript, SE_HANDLE *handle);		
		void TraceTimer(char *callingMethod, char *name, int time, int wait, int failed, int scriptListIndex, int eventBased, char *ds, SE_HANDLE *handle);
		int ScriptStopped(char *methodDesc, Message *message, SE_HANDLE *handle);
		void GetScriptReturnMessage(char *methodDesc, SE_HANDLE *handle, int returnCode, char **msg);
		void ScriptIterationCompleted(char*methodDesc, SE_HANDLE *handle, int returnCode, int totalWaitTime, int totalRVWaitTime);
		int ScriptFailedByServer(char *methodDesc, Message *response, SE_HANDLE *handle);
		//int ScriptFailedByClient(char *callingMethod, Message* response, SE_HANDLE *handle);
		int ScriptFailure(char *methodDesc, SE_HANDLE *handle, char* msg);
		int StandardResponse(char *methodDesc, Message *message, SE_HANDLE *handle, BOOL log);


		int StopScript(char* methodDesc, SE_HANDLE *handle, BOOL wait);

		void stopAllActiveTimers(char* methodDesc, SE_HANDLE *handle, BOOL success);

		int PullFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination);
		int PushFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination);
		
		BOOL ConnectToMetagent(char* callingMethod, SE_HANDLE *handle, Logger* logger, LoggerUser *logData, SOCKET *sock, int port, char* host);
		int NetstatForLocalMetagentPort(char* methodDesc, SE_HANDLE *handle, Logger* logger, LoggerUser *logData);
		BOOL NetstatForMetagentHost(char* callingMethod, SE_HANDLE *handle, Logger* logger, LoggerUser *logData, char** host);
		BOOL Client2Server(Logger* logger, LoggerUser *logData, char* channelDesc, HANDLE clientPipe, SOCKET serverSock, BOOL checkThrottle);
		BOOL Server2Client(Logger* logger, LoggerUser *logData, char* channelDesc, SOCKET serverSock, HANDLE clientPipe);

		int GetScriptState(char* methodDesc, SE_HANDLE *handle);
		void SetScriptState(char* methodDesc, SE_HANDLE *handle, int state);
		BOOL ValidateScriptState(char* methodDesc, SE_HANDLE* handle, int requiredState, int onError);
		void GetScriptStateDesc(int state, char* desc);
		
		BOOL IsConnected(char* methodDesc, SE_HANDLE *handle, int onNotConnected);
		BOOL IsKeepAlive(char* methodDesc, SE_HANDLE *handle, int onKeepAlive, BOOL fromScript);
		BOOL IsEngineUtilsLoaded(char* methodDesc, SE_HANDLE *handle, int onNotLoaded);
		BOOL QuoteStoreValue(char* methodDesc, SE_HANDLE *handle, char* value, BOOL autoQuote, char** stored);
		int TranslateMessageCode(int messageCode);
		int HandleMessageCode(char* methodDesc, SE_HANDLE *handle, BOOL allowTimeouts, int messageCode);
		int LogStatus(char* methodDesc, SE_HANDLE * handle, int status, char* successInfo);

		BOOL GetContentFromPathOrContent(char* methodDesc, SE_HANDLE *handle, char* pathOrContent, char* valueDesc, char** content);
		BOOL CreateTempUserFile(char* methodDesc, SE_HANDLE* handle, char* desc, char* ext, char* content, char** filePath);

		int ProcessPing(void);

		int sendKey(char *methodDesc, SE_HANDLE *handle, WORD key, int state);

		void StopTest(char *methodDesc, SE_HANDLE *handle);

		SE_TRACE_VERDICT SE_TraceVerdict;
		SE_TRACE_IS_BROKEN SE_TraceIsBroken;
		SE_TRACE_SST SE_TraceSSTimer;
		SE_TRACE_SST_DS SE_TraceSSTimerDS;
		SE_TRACE_SLEEP_TIME SE_TraceSleepTime;
		SE_GET_PICKER_INDEX SE_GetPickerIndex;
		SE_GET_PICKER_UNIFORM SE_GetPickerUniform;
		SE_GET_PICKER_SEQUENTIAL SE_GetPickerSequential;
		SE_TRACE_STATS SE_TraceStats;
		SE_TRANSPORT SE_Transport;
		SE_MANAGE_AGENT SE_ManageAgent;
		SE_TRACE_HOST SE_TraceHost;

	public: 

		Replayer(int extraArgs);
		~Replayer(void);

		//
		// These public functions are the real public interface of the Replayer class
		//
		int StartIteration(char *methodDesc, SE_HANDLE *handle);
		int ThinClientStartup(char *methodDesc, SE_HANDLE *handle, char *protocol, char *username, char *password, char *address, int type, char *domain, char *keystrokes, int keystrokeDelay, int hres, int vres, char *workdir, char *objectini, char *appprog, int delay, SE_XLibrary *engineutils);
		int ThinClientLogging(char *methodDesc, SE_HANDLE *handle, int level, char *userIds, int filePerUser, int logUserId, int logUserName, int logProtocol, int logDomain, int logServer, int logBroker, int logClient, int logScapaServer);
		int ThinClientSetWebServer(char *methodDesc, SE_HANDLE *handle, char *server);
		int ThinClientSetWebServerHomeDir(char *methodDesc, SE_HANDLE *handle, char *home);
		int ThinClientSetRecoveryConfig(char *methodDesc, SE_HANDLE *handle, char *configFile);		
		int ThinClientSetPreConnectionCommand(char *methodDesc, SE_HANDLE *handle, char* preConnectionCmd, int preConnectionDelay);
		int ThinClientSetManualClient(char *methodDesc, SE_HANDLE *handle, char *manualClientExe);
		int ThinClientGetSysInfo(char *methodDesc, SE_HANDLE *handle, char *params);
		int ThinClientSetScript(char *methodDesc, SE_HANDLE *handle, char *execute, char *script, char *initialize, char *genFiles, int type, BOOL bList, int listStartIndex);
		int ThinClientSetScriptNames(char *methodDesc, SE_HANDLE *handle, char *scriptNames);
		int ThinClientSetScriptCryptKeys(char *methodDesc, SE_HANDLE *handle, const signed int argsCount, const SE_REFER* args);
		int ThinClientSetScriptUser(char *methodDesc, SE_HANDLE *handle, char *username, char* domain, char* password);
		int ThinClientStartSession(char *methodDesc, SE_HANDLE *handle, char *initialize, char *finalize);
		int ThinClientStartScript(char *methodDesc, SE_HANDLE *handle, int autoresonate, int bandwidth, int waitMultiplier, int picker);
		int ThinClientListener(char *methodDesc, SE_HANDLE *handle, int autoresonate, int bandwidth, int waitMultiplier, int picker);
		int ThinClientFinishScript(char *methodDesc, SE_HANDLE *handle);
		int ThinClientFinishSession(char *methodDesc, SE_HANDLE *handle);
		int ThinClientCleanup(char *methodDesc, SE_HANDLE *handle);
		int ThinClientPullFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination);
		int ThinClientPushFile(char *methodDesc, SE_HANDLE *handle, char *source, char *destination);


		// 
		// These public functions need be public for implementation reasons, mostly to do with multi-threading
		//
		LoggerUser* GetLogData();
		int SetRuntimeVars(char *methodDesc, SE_HANDLE *handle, int res, int band, int wait, int pickerVal);
		void KeepAlive(void);
		DWORD TCPChannel(void);
		void PollMetagent(SOCKET serverSock, HANDLE clientPipe);
		int ServiceResonator();
		BOOL CheckWindow(HWND hwnd);
		BOOL CheckWindowClassName(char* methodDesc, HWND hwnd);
		BOOL CheckWindow_Working(HWND hwnd);
		int GetExtrargs(void);
};

static int validateArgs(char* methodDesc, SE_HANDLE *handle, LoggerUser *logData, int nArgsRequired, int nArgsActual, SE_REFER* args, int* types);

static BOOL loadLibraries(char* methodDesc);
static BOOL loadWrapper(char* methodDesc, char *path, SE_XLibrary *library, void** executeProc, void** initialiseProc, void** finaliseProc);
static BOOL loadEngineUtils(char* methodDesc, char *path);
static BOOL loadScapaHelper(char* methodDesc, char *path);

char *getProtTypeAsString(int type);

BOOL initialiseSessionClientStaticData(char* methodDesc, SE_HANDLE *handle);
void finaliseSessionClientStaticData(void);

int isValid(char *param);
char *stristr(char *text, char *pattern);
BOOL isAncestor(int ancestor, int pid, HANDLE snapshot);
void GetMethodName(int method, char *name);
DWORD getParentProcessId(DWORD pid, HANDLE snapshot);

SE_INT setString(SE_HANDLE*	handle, char* methodDesc, SE_STRING* target, char* value);

//BOOL __declspec(dllimport) Gunzip(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity);

#endif /* __REPLAYER__ */

