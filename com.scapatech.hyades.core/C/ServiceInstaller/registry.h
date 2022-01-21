#pragma once
#include <minwindef.h>

BOOL getServiceConfigFromRegistry(char* callingMethod);
BOOL storeServiceConfigInRegistry(char* callingMethod);
BOOL removeServiceConfigFromRegistry(char* callingMethod);