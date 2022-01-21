#ifndef __XENAPPTOOL__
#define __XENAPPTOOL__

#include <jni.h>
#include <windows.h>

extern "C" __declspec(dllexport) LPCTSTR Go(LPCTSTR hostname, 
									 LPCTSTR user,
									 LPCTSTR passwd, 
									 LPCTSTR domain, 
									 BOOL useSSL, 
									 LPCTSTR citrixAppName,
									 LPCTSTR citrixAppFriendlyName, 
									 LPCTSTR icaFile,
									 LPCTSTR res,
									 int action,
									 BOOL verbose,
									 int retries,
									 int delay,
									 LPCTSTR replace,
									 LPCTSTR home);
int createJVM();

#endif
