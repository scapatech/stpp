#ifndef __LOGGER_H_
#define __LOGGER_H_

#define SCAPA_VERSION "Scapa TPP 3.5.0.20"

#define LOG_ERROR		0x00000000
#define LOG_WARNING		0x00000001
#define LOG_INFO		0x00000002
#define LOG_VERBOSE		0x00000003
#define LOG_DEBUG		0x00000004
#define LOG_DEBUG_PLUS	0x00000005
#define LOG_LOG			0x00000099
#define LOG_LOG_ERROR	0x00000100
#define LOG_LOG_WARNING	0x00000101
#define LOG_LOG_INFO	0x00000102
#define LOG_LOG_VERBOSE	0x00000103
#define LOG_LOG_DEBUG	0x00000104
#define LOG_STPPDB		0x00000999
#define LOG_LOG_SE		0x00009999

#define DEFAULT_LOG_LEVEL	LOG_WARNING

#define present(str) ((str && strlen(str))?str:"<empty string>")
#define denull(str) (str?str:"")
#define notEmpty(str) (strlen(denull(str))?TRUE:FALSE)
#define presentBoolean(val) (val?"true":"false")
#define doTimeout(t) (t > 0 && t < INFINITE)

typedef struct{

	int logLevel;

	int user;
	int loggingUserId;
	int sli;
	
	char *protocol;
	char *username;
	char *address;
	char *domain;
	char *broker;
	char *metagentHost;

	BOOL dedicatedLogFile;

	BOOL logUserId;
	BOOL logUserName;
	BOOL logProtocol;
	BOOL logDomain;
	BOOL logServer;
	BOOL logBroker;
	BOOL logClient;
	BOOL logMetagent;

	FILE* logStream;

} LoggerUser;

#endif