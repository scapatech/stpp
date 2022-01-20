#ifndef __GENERALISE__
#define __GENERALISE__

#include <stdio.h>
#include <windows.h>
#include <stdlib.h>

#define GEN_SUCCESS			0x00000000
#define GEN_EOF				0x00000001
#define GEN_NEWLINE			0x00000002

#define	GEN_NOTFOUND		0x00000003
#define GEN_NODATA			0x00000004
#define GEN_ERR				0x00000005
#define GEN_EXCEEDED_MAXVAR	0x00000005

class Generalise
{
	private:
		char ***paramArray;
		
		int isdelim;
		char picker[32];
		char wraps[32];
		char delim;
		char group[64];
		int maxVariants;
		int maxRow;
		int maxCol;
		int pickerValue;
		int maxColSize[512];
		BOOL bKeyValuePairs;


		int ReadHeaderInfo(FILE *f, char *s);
		int PreRead(FILE *f);
		int	ReadInParams(FILE *f, char *initParam);

		int ReadFromFile(FILE *f, char *s);
		void createArray(const int paramRow, const int paramCol);

	public:
		Generalise(void);
		~Generalise(void);
		int isGroup(char* groupName);
		void setPickerValue(int pick);
		int getPickerValue();
		int getMaxVariants();
		char* getPickerType();
		int getParam(char *param, char **paramVal);
  		int importFile(char* fileName);

};

#endif /* __GENERALISE__ */
