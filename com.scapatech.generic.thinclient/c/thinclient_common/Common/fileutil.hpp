#ifndef __FILEUTIL__
#define __FILEUTIL__

#include "logger.hpp"
#include <AccCtrl.h>
#include <Aclapi.h>

typedef struct
{
	PSID pEveryoneSID;
	PSECURITY_DESCRIPTOR pSD;
	SECURITY_ATTRIBUTES sa;
} SECURITY, *PSECURITY;

class FileUtil
{
	private:

		static PBITMAPINFO CreateBitmapInfoStruct(HBITMAP hBmp);
		static BOOL CreateBMPFile(void* handle, Logger* logger, char* methodDesc, LoggerUser *logData, LPTSTR pszFile, PBITMAPINFO pbi, HBITMAP hBMP, HDC hDC);

	public:

		FileUtil(void);
		~FileUtil(void);

		static int fgetlen(FILE* file);
		static int hexToFile(char* hexfile, char* filepath);
		static int fileToHex(char** file, char* filepath);
		static void FileUtil::getDefaultScreenGrabPath(char** path, const char *fileName);
		static char* readFile(char* filepath, int* len);
		static char* getShortPath(char* path);
		static int checkFilePath(char *filename);
		static BOOL writeToFile(char *fileName, char *content);

		static void replaceEnvironmentVars(const char *src, char **res);
		static int getEnvironmentVariable(const char *varName, char **value);

		static BOOL CreateSecurityDescriptor(PSECURITY security, void *handle, Logger *logger, LoggerUser *logData, char *methodDesc);
		static BOOL captureBitmap(void* handle, Logger* logger, char* methodDesc, LoggerUser *logData, char* fileLocation, char* fileName, BOOL defaultLocation);
		
		static void FreeSecurityDescriptor(PSECURITY security);
};
#endif