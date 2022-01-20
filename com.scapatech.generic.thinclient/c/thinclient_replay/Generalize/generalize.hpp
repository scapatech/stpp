#ifndef __GENERALIZE__
#define __GENERALIZE__

#include <stdio.h>
#include <windows.h>
#include <stdlib.h>
#include "generalize.h"
#include "logger.hpp"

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


		int ReadHeaderInfo(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *s);
		int PreRead(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f);
		int	ReadInParams(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *initParam);

		int ReadFromFile(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *s);
		void CreateArray(const int paramRow, const int paramCol);

	public:
		char pickerType[32];
		int maxVariants;

		Generalize(void);
		~Generalize(void);
		int IsGroup(char* groupName);
		int GetParam(char *param, int pickerValue, char **paramVal);
  		int ImportFile(char* methodDesc, Logger *logger, LoggerUser *logData, char* fileName);
};

Generalize *generalize;
int GetGroupIndex(char *group);
int ReadPath(char* methodDesc, Logger *logger, LoggerUser *logData, char *f, char *s, int *p);
int maxGenGroup;


#endif /* __GENERALIZE__ */
