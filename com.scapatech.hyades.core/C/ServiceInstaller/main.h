#pragma once
#include <minwindef.h>

#define NAME "ServiceInstaller"

#define MODE_NOOP				-1
#define MODE_INSTALL_SERVICE	0
#define MODE_START_SERVICE		1
#define MODE_SELF_START			2
#define MODE_UNINSTALL_SERVICE	3

BOOL args(char* callingMethod, int argc, char* argv[]);
