#pragma once
#include <windows.h>

#define LOG_ERROR	0
#define LOG_WARNING 1
#define LOG_INFO	2
#define LOG_VERBOSE 3
#define LOG_DEBUG	4
#define LOG_LOG		5

extern int logLevel;
extern char* logFile;

void setLogFile(const char *fileName);
void Log(int type, int lastError, const char * component, char *msg, ...);
void logArgs(char* methodDesc, int argc, char* argv[]);