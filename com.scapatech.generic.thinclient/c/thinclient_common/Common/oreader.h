#include "afxwin.h"

#ifndef __OBJECT_READER__
#define __OBJECT_READER__ 

#define DEFAULT_BUFSIZE	512

#define READER_SUCCESS	0x00000000
#define READER_ERROR	0x00000001

class ObjectReader
{
	private:
		FILE *f;
		char *propbuf, *valbuf;
		BOOL allover;
		int bufsize;

	public:
		ObjectReader();
		~ObjectReader(void);
		int Open(char *file);
		int ParseNextLine(int *pPLen, int *pVLen, BOOL bRDP);
		int GetNextProperty(char *property, char *value);
		BOOL AllOver(void);
		int Close(void);

};


#endif /* __OBJECT_READER__ */




