#ifndef __GENERALISE_HPP__
#define __GENERALISE_HPP__

#include <stdio.h>
#include <windows.h>
#include <stdlib.h>
#include "logger.hpp"

#define GEN_SUCCESS							0x00000000
#define GEN_ERR								0x00000001
#define GEN_EOF								0x00000002
#define GEN_NEWLINE							0x00000003
#define GEN_NODATA							0x00000004
#define GEN_GROUP_NOTFOUND					0x00000005
#define	GEN_PARAM_NOTFOUND					0x00000006
#define GEN_EXCEEDED_MAXVAR					0x00000007

#define isquote(ch) (ch == '\"')
#define isnewline(ch) (ch == '\n') || (ch == '\r') 
#define isdelim(ch) (ch == '\t') || (ch == ' ') || (ch == ';') || (ch == '|') || (ch == ',')

class Generalize
{
private:

	char ***paramArray;

	int isdelim;
	char wraps[32];
	char delim;
	char group[64];
	int maxRow;
	int maxCol;
	int maxColSize[512];
	BOOL bKeyValuePairs;
	char key[48];

	int ReadHeaderInfo(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *s);
	int PreRead(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f);
	int	ReadInParams(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *initParam);

	int ReadToken(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *s);

public:
	char pickerType[32];
	int maxVariants;

	Generalize(void);
	~Generalize(void);
	int IsGroup(char* groupName);
	int GetParam(char* methodDesc, Logger *logger, LoggerUser *logData, char *param, int pickerValue, char **paramVal, char** enckey);
	int ImportFile(char* methodDesc, Logger *logger, LoggerUser *logData, char* fileName);
};

#endif /* __GENERALISE_HPP__ */
