#pragma once

#include <minwindef.h>

extern char* serviceFile;
extern char* serviceName;
extern char* serviceTitle;
extern char* serviceDesc;
extern char* serviceCmd;
extern char* serviceWrkDir;
extern BOOL serviceInteractive;
extern BOOL serviceAutoRestart;

BOOL getServiceConfigFromFile(char* callingMethod);
