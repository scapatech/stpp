#include <stdio.h>
#include <windows.h>

typedef LPCTSTR ( *Go_t)(LPCTSTR hostname, 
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

int main(int argc, char *argv[])
{
	HMODULE xenapptool_lib;
	Go_t pf_go;
	LPCTSTR rtn = NULL;
	int a=1;
	BOOL verbose = 0;
	char* hostname = "\0";
	char* user = "\0";
	char* passwd = "\0";
	char* domain = "\0";
	BOOL useSSL = 1;
	char* citrixAppName = "\0";
	char* citrixAppFriendlyName = "\0";
	char* icaFile = "launch.ica\0";
	char* res = "1280x800\0";
	int action = 1;
	int retries = 0;
	int delay = 0;
	char* replace = "\0";
	char* home = "/Citrix/XenApp\0";

	if(argc < 8)
	{
		printf("Usage:\n-v or -verbose: Verbose mode.\n-h or -hostname: The host name of Citrix XenApp server.\n-u or -user: The user name.\n-p or -passwd: The password.\n-d or -domain: The domain.\n-s or -ssl: Use SSL ('true' or 'false'). Default is 'true'.\n\nPlus to get an ICA file:\n-a or -appname: The name of the Citrix Application (for example 'Citrix.MPS.App.Farm1.Firefox').\n-f or -appfriendlyname: The Friendly name of the Citrix Application (for example 'Firefox').\n-i or -icafile: Name of ICA file to be created. Default is '.\\launch.ica'.\n-r or -screenresolution: ICA screen resolution. Default is '1280x800'.\n-mr or -maxretries: Maximum number of retries. Default is '0'.\n-rd or -retrydelay: Retry delay (ms). Default is '0'.\n-rep or -replace: Replace in ICA file (for example 'DesiredVRES=600;TWIMode=Off;').\n-ho or -home: XenApp or XenDesktop home. Default is '/Citrix/XenApp'.\n\nOr to list all published applications/desktops:\n-l or -list: List all published applications/desktops.\n");
		return (TRUE);
	}

	if((xenapptool_lib = LoadLibrary(".\\XenAppTool.dll")) == NULL)
	{
		char* err_msg = "Error doing LoadLibrary().";
		printf("%s\n",
			   err_msg);		
		return (TRUE);
	}

	if((*((void **)&pf_go) = GetProcAddress(xenapptool_lib, "Go")) == NULL)
	{
		char* err_msg = "Error doing GetProcAddress().";
		printf("%s\n",
			   err_msg);
		return (TRUE);
	}

	for(a=1; a<argc; a++){
		if(strcmp("-h",argv[a]) == 0 || strcmp("-hostname",argv[a]) == 0){
			hostname = argv[a+1];
		}else if(strcmp("-u",argv[a]) == 0 || strcmp("-user",argv[a]) == 0){
			user = argv[a+1];
		}else if(strcmp("-p",argv[a]) == 0 || strcmp("-passwd",argv[a]) == 0){
			passwd = argv[a+1];
		}else if(strcmp("-d",argv[a]) == 0 || strcmp("-domain",argv[a]) == 0){
			domain = argv[a+1];
		}else if(strcmp("-s",argv[a]) == 0 || strcmp("-ssl",argv[a]) == 0){
			useSSL = strcmp(argv[a+1], "0") || strcmp(argv[a+1], "false") ? FALSE : TRUE;
		}else if(strcmp("-v",argv[a]) == 0 || strcmp("-verbose",argv[a]) == 0){
			verbose = TRUE;
		}else if(strcmp("-mr",argv[a]) == 0 || strcmp("-maxretries",argv[a]) == 0){
			retries = atoi(argv[a+1]);
		}else if(strcmp("-rd",argv[a]) == 0 || strcmp("-retrydelay",argv[a]) == 0){
			delay = atoi(argv[a+1]);
		}else if(strcmp("-rep",argv[a]) == 0 || strcmp("-replace",argv[a]) == 0){
			replace = argv[a+1];
		}else if(strcmp("-ho",argv[a]) == 0 || strcmp("-home",argv[a]) == 0){
			home = argv[a+1];
		}else if(strcmp("-a",argv[a]) == 0 || strcmp("-appname",argv[a]) == 0){
			citrixAppName = argv[a+1];
		}else if(strcmp("-f",argv[a]) == 0 || strcmp("-appfriendlyname",argv[a]) == 0){
			citrixAppFriendlyName = argv[a+1];
		}else if(strcmp("-i",argv[a]) == 0 || strcmp("-icafile",argv[a]) == 0){
			icaFile = argv[a+1];
		}else if(strcmp("-r",argv[a]) == 0 || strcmp("-screenresolution",argv[a]) == 0){
			res = argv[a+1];
		}else if(strcmp("-l",argv[a]) == 0 || strcmp("-list",argv[a]) == 0){
			action = 2;
		}
	}

	rtn = (*pf_go)(hostname,user,passwd,domain,useSSL,citrixAppName,citrixAppFriendlyName,icaFile,res,action,verbose,retries,delay,replace,home);

	if(rtn == NULL)
	{
		char* err_msg = "Error doing go().";
		printf("%s\n",
			   err_msg);
		return (TRUE);
	}

	printf("%s\n",rtn);

	return FALSE;
}