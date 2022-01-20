#ifndef __PRERRORS_H__
#define __PRERRORS_H__

//
// These needed for error printing
//
#include <stdio.h>
#include <string.h>
#include "secerr.h"
#include "sslerr.h"

//
// NSS header files
//
#include "pk11func.h"
#include "ssl.h"
#include "sslproto.h"

//
// NSPR header files
//
#include "nspr.h"

#include "component.h"

#define		NUMBER_OF_ERRORS 297


typedef struct errorInformation
{
    PRErrorCode	 errNum;
    char * errString;
} errorInformation;

errorInformation * errorTable;
int		firstNull;


void		displayPRError( SE_HANDLE * handle, char * function);

void		displayErrors();

void		setupErrors();

void		addError( PRErrorCode errNum, 
					  char * errString );

int getError( PRErrorCode errNum );

char *getPRErrorMessage(int prerr);



#endif
