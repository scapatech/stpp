#ifndef __ENGINEUTILS_H__
#define __ENGINEUTILS_H__

/*----------------------------------------------------------------------
 * engine utils
 *----------------------------------------------------------------------*/

#include <stdlib.h>
#include <stdio.h>
#include <string.h>

#include "component.h"

typedef SE_INT (* SE_TRACE_IS_BROKEN)(SE_HANDLE *handle);
typedef SE_INT (* SE_TRACE_VERDICT)(SE_HANDLE *handle, char* verdict, char* text, char* blob, SE_INT blobsize);
typedef SE_INT (* SE_TRACE_IS_BROKEN)(SE_HANDLE *handle);
typedef SE_INT (* SE_TRACE_SST)(SE_HANDLE *handle, char* name, SE_INT time_taken, SE_INT think_time, SE_INT failures, SE_INT eventBased, SE_INT scriptListIndex);
typedef SE_INT (* SE_TRACE_SST_DS)(SE_HANDLE *handle, char* name, SE_INT time_taken, SE_INT think_time, SE_INT failures, SE_INT eventBased, SE_INT scriptListIndex, char *ds);
typedef SE_INT (* SE_TRACE_SLEEP_TIME)(SE_HANDLE *handle, SE_INT sleep_time_ms);
typedef SE_INT (* SE_GET_PICKER_INDEX)(SE_HANDLE *handle, SE_INT *value);
typedef SE_INT (* SE_GET_PICKER_UNIFORM)(SE_HANDLE *handle, SE_INT *value, SE_INT max);
typedef SE_INT (* SE_GET_PICKER_SEQUENTIAL)(SE_HANDLE *handle, SE_INT *value, SE_INT picker_no);
typedef SE_INT (* SE_TRACE_STATS)(SE_HANDLE *handle, char* report, SE_INT sample_time, char* dataCollectorType, SE_INT sampleIndex, SE_INT scriptListIndex);
typedef SE_INT (* SE_TRANSPORT)(SE_HANDLE *handle, int agentId, int size, unsigned char* data, int lastChunk, int binary);
typedef SE_INT (*SE_MANAGE_AGENT)(SE_HANDLE *handle, int agentId, int mode, char* config);
typedef SE_INT (*SE_TRACE_HOST)(SE_HANDLE *handle);

//const char* HYADES_VERDICT_FAIL = "FAIL";
//const char* HYADES_VERDICT_ERROR = "ERROR";
//const char* HYADES_VERDICT_PASS = "PASS";
//const char* HYADES_VERDICT_INCONCLUSIVE = "INCONCLUSIVE";


// Test level picker defined,
// any other pickers need to be passed by SEA
static const int PICKER_TEST_SEQUENTIAL = 2;

#endif



