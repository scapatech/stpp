#ifndef __BBEXTERNAL_H__
#define __BBEXTERNAL_H__

#define BBEXTERNAL_SUCCESS 0
#define BBEXTERNAL_FAILURE -1

#ifdef __cplusplus  // We only need to encase (with extern "C") if used by C++ source code  
extern "C" {
#endif  

	__declspec(dllimport) int ScapaStart(void);
	__declspec(dllimport) int StdScapaStart(void);

	__declspec(dllimport) int ScapaAutoBeginLoop(void);
	__declspec(dllimport) int StdScapaAutoBeginLoop(void);

	__declspec(dllimport) int ScapaAutoEndLoop(int retVal);
	__declspec(dllimport) int StdScapaAutoEndLoop(int retVal);

	__declspec(dllimport) int ScapaFinish(int retVal);
	__declspec(dllimport) int StdScapaFinish(int retVal);

	__declspec(dllimport) int ScapaGetString(char *sample, char *string, int sz);
	__declspec(dllimport) int StdScapaGetString(char *sample, char *string, int sz);
	
	__declspec(dllimport) int ScapaGetLocalString(char *sample, char *group, char *param, char *string, int sz);
	__declspec(dllimport) int StdScapaGetLocalString(char *sample, char *group, char *param, char *string, int sz);

	__declspec(dllimport) int ScapaGetClientHostName(char* string);
	__declspec(dllimport) int StdScapaGetClientHostName(char* string);

	__declspec(dllimport) int ScapaGetClientPID();
	__declspec(dllimport) int StdScapaGetClientPID();

	__declspec(dllimport) int ScapaGetClientAgentID();
	__declspec(dllimport) int StdScapaGetClientAgentID();

	__declspec(dllimport) int ScapaMsg(char* msg);
	__declspec(dllimport) int StdScapaMsg(char* msg);

	__declspec(dllimport) int ScapaMsgStatus(char* msg, int statVal);
	__declspec(dllimport) int StdScapaMsgStatus(char* msg, int statVal);

	__declspec(dllimport) int ScapaMsg2(char* msg);
	__declspec(dllimport) int StdScapaMsg2(char* msg);

	__declspec(dllimport) int ScapaMsg2Status(char* msg, int statVal);
	__declspec(dllimport) int StdScapaMsg2Status(char* msg, int statVal);

	__declspec(dllimport) int ScapaSetVerdict(char *verdict, char *desc, char *options);
	__declspec(dllimport) int StdScapaSetVerdict(char *verdict, char *desc, char *options);

	__declspec(dllimport) int ScapaTimer(char* name, char* type);
	__declspec(dllimport) int StdScapaTimer(char* name, char* type);
	
	__declspec(dllimport) int ScapaTimerClient(char* name, char* type);
	__declspec(dllimport) int StdScapaTimerClient(char* name, char* type);
	
	__declspec(dllimport) int ScapaSetTimer(char* name, int time, int wait);
	__declspec(dllimport) int StdScapaSetTimer(char* name, int time, int wait);
	
	__declspec(dllimport) int ScapaSetTimerDS(char* name, int time, int wait, char* ds);
	__declspec(dllimport) int StdScapaSetTimerDS(char* name, int time, int wait, char* ds);

	__declspec(dllimport) int ScapaRendezvous(short id, int sleep);
	__declspec(dllimport) int StdScapaRendezvous(short id, int sleep);
	
	__declspec(dllimport) int ScapaSleep(int delay);
	__declspec(dllimport) int StdScapaSleep(int delay);
	
	__declspec(dllimport) int ScapaGetWaitMulti(void);
	__declspec(dllimport) int StdScapaGetWaitMulti(void);

	__declspec(dllimport) int ScapaScreenDump(char* fileLocation, char* fileName, char* message);
	__declspec(dllimport) int StdScapaScreenDump(char* fileLocation, char* fileName, char* message);

	__declspec(dllimport) int ScapaGetState();
	__declspec(dllimport) int StdScapaGetState();

	__declspec(dllimport) int ScapaSetState(int state);
	__declspec(dllimport) int StdScapaSetState(int state);

	__declspec(dllimport) int ScapaGetNamedStateInt(char* stateName);
	__declspec(dllimport) int StdScapaGetNamedStateInt(char* stateName);

	__declspec(dllimport) int ScapaSetNamedStateInt(char* stateName, int stateValue);
	__declspec(dllimport) int StdScapaSetNamedStateInt(char* stateName, int stateValue);

	__declspec(dllimport) int ScapaGetNamedStateStr(char* stateName, char* stateValue, int size);
	__declspec(dllimport) int StdScapaGetNamedStateStr(char* stateName, char* stateValue, int size);

	__declspec(dllimport) int ScapaSetNamedStateStr(char* stateName, char* stateValue);
	__declspec(dllimport) int StdScapaSetNamedStateStr(char* stateName, char* stateValue);

	__declspec(dllimport) int ScapaRunClientCommand(char* cmd, BOOL wait, int timeout);
	__declspec(dllimport) int StdScapaRunClientCommand(char* cmd, BOOL wait, int timeout);

	__declspec(dllimport) int ScapaStopScript(char* msg, int retVal);
	__declspec(dllimport) int StdScapaStopScript(char* msg, int retVal);
	
	__declspec(dllimport) int ScapaStopTest(char* msg, int retVal);
	__declspec(dllimport) int StdScapaStopTest(char* msg, int retVal);

	__declspec(dllimport) char* AcceptCmd(void);
	__declspec(dllimport) char* StdAcceptCmd(void);
	
	__declspec(dllimport) int FinishCmd(char* finCmd);
	__declspec(dllimport) int StdFinishCmd(char* finCmd);

	__declspec(dllimport) int ScapaLogging(int level);
	__declspec(dllimport) int StdScapaLogging(int level);

	__declspec(dllimport) int ScapaStillRunning();
	__declspec(dllimport) int StdScapaStillRunning();

	__declspec(dllimport) int ScapaSetAutoTerminate(BOOL autoTerminate);
	__declspec(dllimport) int StdScapaSetAutoTerminate(BOOL autoTerminate);
	
	__declspec(dllimport) int ScapaSetTimeout(int timeout);
	__declspec(dllimport) int StdScapaSetTimeout(int timeout);

	__declspec(dllimport) int ScapaWinPerfCreateCounter(char* perfobj, char* counter, int type);
	__declspec(dllimport) int StdScapaWinPerfCreateCounter(char* perfobj, char* counter, int type);

	__declspec(dllimport) int ScapaWinPerfCreateInstance(char* instance);
	__declspec(dllimport) int StdScapaWinPerfCreateInstance(char* instance);

	__declspec(dllimport) int ScapaWinPerfUpdateCounters();
	__declspec(dllimport) int StdScapaWinPerfUpdateCounters();

	__declspec(dllimport) int ScapaWinPerfSetCounterValue(int counter, double value);
	__declspec(dllimport) int StdScapaWinPerfSetCounterValue(int counter, double value);

	__declspec(dllimport) int ScapaWinPerfSetInstanceValue(int counter, int instance, double value);
	__declspec(dllimport) int StdScapaWinPerfSetInstanceValue(int counter, int instance, double value);

	__declspec(dllimport) int ScapaWinPerfSampleValues();
	__declspec(dllimport) int StdScapaWinPerfSampleValues();

	__declspec(dllimport) int ScapaCreateTransportAgent();
	__declspec(dllimport) int StdScapaCreateTransportAgent();

	__declspec(dllimport) int ScapaTransportAgentSetProperty(int id, char* propertyName, char* propertyValue);
	__declspec(dllimport) int StdScapaTransportAgentSetProperty(int id, char* propertyName, char* propertyValue);

	__declspec(dllimport) int ScapaStartTransportAgent(int id, int port);
	__declspec(dllimport) int StdScapaStartTransportAgent(int id, int port);

	__declspec(dllimport) int ScapaStopTransportAgent(int id);
	__declspec(dllimport) int StdScapaStopTransportAgent(int id);

	__declspec(dllimport) int ScapaDecrypt(char* key, char* encrypted, char* decrypted, int sz);
	__declspec(dllimport) int StdScapaDecrypt(char* key, char* encrypted, char* decrypted, int sz);

#ifdef __cplusplus  
}
#endif  

#endif