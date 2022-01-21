/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1999
 *
 * File: sniffshare.h
 * Component: Essbase Sniffer DLL Share
 * Overview: 
 * Author: B. Younger (BY), L. J. Clarke (LJC)
 * Revisions: 
 *
 *
 ***********************************************************************/


#ifndef __SNIFFSHARE_H__
#define __SNIFFSHARE_H__

#include <jni.h>

/* B means byte
 * S means short
 * I means integer
 * L means long
 * F means float
 * D means double
 * P means pointer
 * Z means zero terminated string
 * etc
 */

#define SERVICE_REQUESTED_INTERCEPT_EVENT		0x00000000
#define SERVICE_RESPONDED_INTERCEPT_EVENT		0x00000001
#define INTERCEPTOR_TERMINATED_INTERCEPT_EVENT	0x00000002

#define SNIFF_FAIL -1

typedef int SNIFFIDENT;

SNIFFIDENT	SniffServiceRequested(char *method, char *format, ...);
SNIFFIDENT	SniffServiceRequestedExtended(char *method, char *format, ...);
void		SniffServiceRequestedAppend(SNIFFIDENT sniffIdent, char *format, ...);
void		SniffServiceRequestedFinal(SNIFFIDENT sniffIdent);
void		SniffServiceResponded(SNIFFIDENT sniffIdent, int status, char *format, ...);
void		SniffServiceTerminated(char *message);
int			getNestLevel();
void		logError(char *func, char *msg);
int			isCaptureEnabled();
JNIEXPORT int JNICALL Java_com_scapatech_controller_mediator_collator_SniffShare_nativeSetCollatorData
  (JNIEnv * env, jobject thingy, jobject collatorData );

#endif
