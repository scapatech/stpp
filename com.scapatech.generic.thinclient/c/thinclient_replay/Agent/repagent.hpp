#ifndef __METAFRAME_AGENT__
#define __METAFRAME_AGENT__

#define VC_EXTRALEAN		// Exclude rarely-used stuff from Windows headers

//#define no_init_all deprecated

#include "windows.h"
#include <vector>
#include "commonagent.hpp"
#include "repagentif.hpp"
#include "message.hpp"
#include "logger.hpp"
#include "fileutil.hpp"
#include "cmdutil.hpp"
#include <io.h>
#include <direct.h>
#include <errno.h>
#include <tlhelp32.h>
#include "Timers.hpp"
#include "shared.hpp"
#include "generalise.hpp"

//using namespace std;

#if(_WIN32_WINNT < 0x0501)
#define SM_SERVERR2             89
#endif /* _WIN32_WINNT < 0x0501 */

#define ME					"Metagent"
#define ORIGINAL_USEAGE		"metagent.exe ICA|RDP|TCP [SessionTimeout] [TCPPort]"
#define MAX_SCRIPTS			500
#define NEVER_KILL_WINDOWS	FALSE
#define GENERALISATION_DLL	"generalize.dll"

typedef int (*LoadGenFiles)(char* fileName);
typedef int (*GetPickerType)(int groupId, char **pickerType);
typedef int (*GetMaxVariants)(int groupId);
typedef int (*GetParamValue)(int groupId, char *param, int pickerValue, char **paramVal);
typedef int (*GetGroupIndex)(char *group);

typedef void (WINAPI *PGNSI)(LPSYSTEM_INFO);
extern BOOL bGetSysInfo;

typedef struct
{
	int count;
	char** names;
	int* values;
} NamedStatesInt;

typedef struct
{
	int count;
	char** names;
	char** values;
} NamedStatesStr;

typedef struct
{
	int counter;
	int instance;
	double value;
	BOOL updated;
} WinPerfValue;

typedef struct
{
	void* metagent;
	int id;
	BOOL inUse;
	BOOL registered;
	BOOL running;
	int port;
	SOCKET socket;
	HANDLE thread;
	BOOL binaryData;
} TransportAgent;

class MetaFrameAgent
{
	private:

		Logger *logger;
		LoggerUser *logData;

		Generalize* generalise;

		BOOL pureHelp;

		BOOL metagentPersist;
		BOOL multiTest;
		BOOL sessionLogoff;
		BOOL sessionForceLogoff;
		
		char* enforcedProtocol;

		BOOL unModScript;
		BOOL loopyScript;
		BOOL doScreenDumpOnTimeout;

		char *initialProgram;
		int initialProgramType;
		int postConnectionDelay;

		char *executeCommand;
		char *initializeCommand;
		char *finalizeCommand;
		char *recoveryCommand;
		char *currentScriptCmd;

		char *executeUserName;
		char *executeUserDomain;
		char *executeUserPassword;

		BOOL sessionValidated;
		char *windowTitleValidator;
		char *windowClassValidator;
		char *windowProcessNameValidator;
		int sessionValidationPIDCandidate;
		int sessionValidationTimeout;

		char scriptPipeName[PIPE_NAME_SIZE];

		int initScriptTimeout;
		int finiScriptTimeout;

		DWORD scriptIdleTimeout;
		DWORD scriptScapaStartTimeout;
		DWORD scriptScapaAutoBeginLoopTimeout;
		DWORD scriptScapaMainLoopTimeout;
		DWORD scriptScapaFinishTimeout;
		DWORD scriptShutdownTimeout;
		DWORD sessionIdleTimeout;
		DWORD recoveryCommandTimeout;
		DWORD testStopMonitorPollingPeriod;

		int scriptRecoveryCount;
		int scriptMaxRecoveries;

		Timers *timers;
		int scapaWaitMulti;	
		int totalTaskWait;
		int totalRVTaskWait;

		int scriptCmdIndex;
		int scriptStates[MAX_SCRIPTS];

		NamedStatesInt scriptNamedStateInts[MAX_SCRIPTS];
		NamedStatesStr scriptNamedStateStrs[MAX_SCRIPTS];

		BOOL detectTestStop;
		BOOL testStopDetected;
		BOOL doKeepAlive;
		BOOL doSessionValidation;
		BOOL doInitialProgramRunner;
		BOOL doSessionInitialisationCmdRunner;
		BOOL doSessionFinalisationCmdRunner;
		BOOL testStopped;
		BOOL finalising;
		BOOL scriptStoppedItself;

		int maxGenGroup;
		int *groupPickerIndices;
		int testSeqPickerIndexIterationCache;
		int taskSeqPickerIndexIterationCache;

		CommonAgent vChannel;
		int tcpPort;
		HANDLE serviceClientThread;
		HANDLE hServiceClientStartedEvent;

		HANDLE serviceScriptThread;
		PROCESS_INFORMATION scriptCmdProcess;		// The process created directly by executing the script command
		HANDLE scriptProcess;						// The process that actually calls ScapaStart(), which may, or may not be the same as the scriptCmdProcess
		MessageChannel *scriptChannel;
		BOOL scriptPipeConnected;
		HANDLE hScriptControlEvent;

		/*
		HANDLE lineProtocolTransportListenerThread;
		BOOL lineProtocolTransportListenerRunning;
		SOCKET lineProtocolTransportListenerSocket;
		int lineProtocolTransportListenerPort;
		*/

		TransportAgent* transportListenerAgents;
		int transportListenerAgentsCount;

		HANDLE clientBeginLoopRespondedEvent;
		HANDLE clientRendezvousRespondedEvent;
		HANDLE clientGetPickerRespondedEvent;
		HANDLE clientSetVerdictRespondedEvent;
		HANDLE clientDecryptRespondedEvent;
		HANDLE clientGetClientHostNameRespondedEvent;
		HANDLE clientGetClientPIDRespondedEvent;
		HANDLE clientGetClientAgentIDRespondedEvent;
		HANDLE clientRunClientCommandRespondedEvent;
		HANDLE clientScriptStillRunningRespondedEvent;
		
		HANDLE scapaSleepInterruptedEvent;

		HANDLE scriptFailedEvent;

		HANDLE keepAliveThread;
		HANDLE testStopDetectorThread;
		HANDLE sessionValidatorThread;
		HANDLE initialProgramRunnerThread;
		HANDLE sessionInitialisationCmdRunnerThread;
		HANDLE sessionFinalisationCmdRunnerThread;
		
		/*
		HINSTANCE__ * hGenLib;
		LoadGenFiles pfLoadGenFiles;
		GetPickerType pfGetPickerType;
		GetMaxVariants pfGetMaxVariants;
		GetParamValue pfGetParamValue;
		GetGroupIndex pfGetGroupIndex;
		*/

		CRITICAL_SECTION scriptTerminationCS;

		CRITICAL_SECTION scriptFailureCS;

		BOOL winperfAgentRegistered;

		int FetchArgs(char* methodDesc, LPSTR lpCmdLine);		// For backwards compatiblity
		int NewFetchArgs(char* methodDesc, LPSTR lpCmdLine);	// The new improved approach
		int ParseBoolean(char* methodDesc, char* argName, char* boolStr, BOOL* result);
		int ParseInteger(char* methodDesc, char* argName, char* intStr, int* result);
		int ParseDWORD(char* methodDesc, char* argName, char* longStr, DWORD* result);
		void CreateUseage(char ** useage);

		int AwaitClientMessage(char* callingMethod, int connType, int messageType, int timeout, char* timeoutDesc, int onFail);
		int ProcessClientMessage(char*methodDesc, int connType, Message *request);

		int ThinClientLogging(char* callingMethod, Message* message);
		
		int StartInitialProgram(char* callingMethod, Message* message);
		BOOL IsInitialProgramRunnerThreadRunning(DWORD timeout);
		void StopInitialProgramRunnerThread(char* callingMethod);
		
		int ValidateSession(char* callingMethod, Message* message);
		void ScanProcesses();
		BOOL IsSessionValidatorThreadRunning(DWORD timeout);
		void StopSessionValidatorThread(char* callingMethod);

		void DoTaskList(char* callingMethod);
		
		int ThinClientSetScript(char* callingMethod, Message* message);
		
		int RunSessionInitialisationCommand(char* callingMethod, Message* message);
		BOOL IsSessionInitialisationCmdRunnerThreadRunning(DWORD timeout);
		void StopSessionInitialisationCmdRunnerThread(char* callingMethod);

		int SessionInitialised(char* callingMethod, Message* message);

		int RunSessionFinalisationCommand(char* callingMethod, Message* message);
		BOOL IsSessionFinalisationCmdRunnerThreadRunning(DWORD timeout);
		void StopSessionFinalisationCmdRunnerThread(char* callingMethod);

		int SetWaitMultiplier(char* callingMethod, Message* message);
		int SetBandwidthThrottle(char* callingMethod, Message* message);
		int SetResonate(char* callingMethod, Message* message);
		int AutoDetectTestStop(char* callingMethod, Message* message);
		int ThinClientGetScript(char* callingMethod, Message* message);
		int ThinClientGetSysInfo(char* callingMethod, Message* message);
		int ThinClientPullFile(char* callingMethod, Message* message);
		int ThinClientPushFile(char* callingMethod, Message* message);
		int ThinClientCleanup(char* callingMethod);
		int Abort(char* callingMethod);

		int ThinClientStart(char* callingMethod, Message* message);
		int BeginLoop(char* callingMethod, Message* message);
		int Rendezvous(char* callingMethod, Message* message);
		int StillRunning(char* callingMethod, Message* message);
		int GetLocalString(char* callingMethod, Message* message);
		int SetVerdict(char* callingMethod, Message* message);
		int GetClientHostName(char* callingMethod, Message* message);
		int GetClientPID(char* callingMethod, Message* message);
		int GetClientAgentID(char* callingMethod, Message* message);
		int RunClientCommand(char* callingMethod, Message* message);
		int ClientStopScript(char* callingMethod, Message* message);
		//int ClientFailScript(char* callingMethod, Message* message);
		int CleanupScript(char* methodDesc);
		int Decrypt(char* callingMethod, Message* message);
		int DecryptLocalString(char* callingMethod, Message* message);

		BOOL StartTestStopDetector(char* callingMethod);
		void StopTestStopDetector(char* callingMethod);

		BOOL StartKeepAlive(char* callingMethod);
		void StopKeepAlive(char* callingMethod);

		int BuildScript(char* methodDesc, char **pExecute, char **pScript,  char **pInit);
		int StartInitialProgram(char* methodDesc, char *initprog, int delay);
		int ParseScript(char* methodDesc, char *execute, char *script, char *initialize, char *finalize, char *recover, char** errMsg);
		int ProcessScriptSettings(char* methodDesc, char *script, char *initialize, char *finalize, char *recover, char** errMsg);
		void ProcessScriptComponent(char* component, char** componentOut);
		int ParseVerdictOptions(char *options);
		int LoadGeneralisationFiles(char* methodDesc, char* genFiles);
		int GeneraliseLocalString(char* methodDesc, char* groupName, char* param, int pickedIndex, char** errMsg);
		
		int GetScriptProperty(char *script, char *property, char *value);
		int GetStringValueFromReg(char* methodDesc, char *path, char *name, char **pvalue);
		int GetSysInfo(char **pSysInfo, char *params);
		BOOL GetInfoFromCmdLine(char **pSysInfo, int *strSize, char *cmdLine, char *tag, BOOL isUnicode);
		char *ConvertUnicodeFile(const char *filePath);
		char *ConvertAnsiFile(const char *file);
		void SetInfo(char **pSysInfo, char *buf, int *strSize);
		void SetOSVersion(char **pSysInfo, int *strSize);

		int CreateScriptPipe(char* methodDesc);
		void DisconnectScriptPipe(char* callingMethod);
		void DestroyScriptPipe(char* methodDesc);

		void ResetScriptIterationData(void);
		void InitialiseTimers(void);
		void InitialisePickers(void);

		int StartScript(char* callingMethod);
		void GetScriptForIndex(char* cmdList, char** cmd);
		int AwaitScriptMessage(char* callingMethod, int messageType, int timeout, char* timeoutDesc, int onFail, char** errMsg, BOOL useScriptIdleTimeout);
		int ProcessScriptMessage(char *methodDesc, Message *scriptRequest);
		BOOL IsScriptRunning(int timeout);

		int ScapaStart(char* methodDesc, Message* req);
		int ScapaFinish(char* methodDesc, Message* req);
		int ScapaAutoBeginLoop(char* callingMethod);
		int ScapaAutoEndLoop(char* callingMethod, Message* req);
		int ScapaRendezvous(char* methodDesc, Message* req);
		int ScapaWait(char* methodDesc, Message* req);
		int ScapaGetLocalString(char* methodDesc, Message* req);
		int ScapaGetWaitMulti(char* methodDesc);
		int ScapaMessage(char* methodDesc, Message* req);
		int ScapaSetVerdict(char* callingMethod, Message* req);
		int ScapaTimer_Start(char* methodDesc, Message* req);
		int ScapaTimer_StartDS(char* methodDesc, Message* req);
		int ScapaTimer_Abort(char* methodDesc, Message* req);
		int ScapaTimer_Finish(char* methodDesc, Message* req);
		int ScapaTimer_Fail(char* methodDesc, Message* req);
		int ScapaTimer_Pause(char* methodDesc, Message* req);
		int ScapaTimer_Resume(char* methodDesc, Message* req);
		int ScapaSetTimer(char* methodDesc, Message* req);
		int ScapaSetTimerDS(char* methodDesc, Message* req);
		int ScapaTimerClient(char* methodDesc, Message* req);
		int ScapaGetClientHostName(char* callingMethod);
		int ScapaGetClientPID(char* callingMethod);
		int ScapaGetClientAgentID(char* callingMethod);
		int ScapaRunClientCommand(char* callingMethod, Message* req);
		int ScapaGetState(char *callingMethod);
		int ScapaSetState(char *callingMethod, Message* req);
		int ScapaGetNamedStateInt(char* callingMethod, Message* req);
		int ScapaSetNamedStateInt(char* callingMethod, Message* req);
		int ScapaGetNamedStateStr(char* callingMethod, Message* req);
		int ScapaSetNamedStateStr(char* callingMethod, Message* req);
		int ScapaStillRunning(char* callingMethod);
		int ScapaScreenDump(char* callingMethod, Message* req);
		int ScapaStopScript(char* callingMethod, Message* req);
		int ScapaStopTest(char* callingMethod, Message* req);
		int ScapaTraceStats(char* callingMethod, Message* req);
		
		/*
		int ScapaWinPerfCreateCounter(char* callingMethod, Message* req);
		int ScapaWinPerfCreateInstance(char* callingMethod, Message* req);
		int ScapaWinPerfUpdate(char* callingMethod, Message* req);
		int ScapaWinPerfSetCounterValue(char* callingMethod, Message* req);
		int ScapaWinPerfSetInstanceValue(char* callingMethod, Message* req);
		int ScapaWinPerfSample(char* callingMethod, Message* req);
		*/

		int ScapaCreateTransportAgent(char* methodDesc, Message* req);
		int ScapaTransportAgentSetProperty(char* methodDesc, Message* req);
		int ScapaStartTransportAgent(char* methodDesc, Message* req);
		int ScapaStopTransportAgent(char* methodDesc, Message* req);

		int ScapaDecrypt(char* callingMethod, Message* req);

		void stopAllActiveTimers(char* methodDesc, BOOL success);
		
		int ClientTransact(char* methodDesc, int responseType, HANDLE synchEvent, int timeout, char* timeoutDesc, char* payloadDesc, int requestType, char* fmt, ...);
		int AwaitClientResponse(char* methodDesc, int responseType, HANDLE synchEvent, int timeout, char* timeoutDesc);
	
		int ScriptFailedByServer(char* methodDesc, char* errorMsg);
		//int ScriptFailedByClient(char* methodDesc, char* errorMsg, BOOL doit);

		BOOL ClaimScriptFailure(char* methodDesc);

		BOOL StopScriptProcess(char* methodDesc, BOOL waitForScript, char** errMsg);
		BOOL StopScriptAndServiceThread(char* methodDesc, BOOL waitForScript);
		void StopServiceScriptThread(char* methodDesc);

		BOOL InitialiseScriptStatesVector(char* methodDesc, char* cmdList, char** errMsg);
		int GetScriptState(int scriptCmdIdx);
		void SetScriptState(char* callingMethod, int scriptCmdIdx, int state);
		int GetScriptNamedStateInt(char* callingMethod, int scriptCmdIdx, char* stateName);
		void SetScriptNamedStateInt(char* callingMethod, int scriptCmdIdx, char* stateName, int stateValue);
		int GetScriptNamedStateStr(char* callingMethod, int scriptCmdIdx, char* stateName, char** resultBuffer);
		void SetScriptNamedStateStr(char* callingMethod, int scriptCmdIdx, char* stateName, char* stateValue);

		void KillProcessTree(char* methodDesc, DWORD rootPid);


		int WindowsLogoff(char* methodDesc);

	public:

		MetaFrameAgent(char* methodDesc);
		~MetaFrameAgent(void);

		int Serve(char* methodDesc, LPSTR lpCmdLine);
		void RunScript(void);
		int DetectTestStop(void);
		int KeepAlive(void);
		int SessionValidator(void);
		int InitialProgramRunner(void);
		int SessionInitialisationCmdRunner(void);
		int SessionFinalisationCmdRunner(void);

		void TransportListener(TransportAgent* agent);
		
		void MetaFrameAgent::ConnectionLoop(char* methodDesc, Logger* logger, LoggerUser* logData, TransportAgent* agent, BOOL* broken, HANDLE dataSourceSocket, BOOL* clientConnected);

		BOOL MetaFrameAgent::SendDataToClient(char* methodDesc, TransportAgent* agent, int size, byte* data, int packetSize, int binary);

		BOOL CheckWindow(HWND hwnd);
		
		//int LoadGeneralisationFiles(char* methodDesc, Logger *logger, LoggerUser *logData, char *genFiles);
		int GetGeneralisationPickerType(int groupId, char **pickerType);
		int GetGeneralisationMaxVariants(int groupId);
		int GetGeneralisationParamValue(char* methodDesc, int groupId, char *param, int pickerValue, char **paramVal, char** enckey);
		int GetGeneralisationGroupIndex(char *group);
};

#endif /* __METAFRAME_AGENT__ */
