/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 2012
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of validator entity
 * Authors:   Neil Sanderson
 *
 ***********************************************************************/

#ifndef __VALIDATOR_H__
#define __VALIDATOR_H__

#define HOST_VALIDATION_FAILED							(-1)
#define HOST_VALIDATION_SENDPING_FAILED					(-2)
#define HOST_VALIDATION_RECVPING_FAILED					(-3)
#define HOST_VALIDATION_PING_FAILED						(-4)
#define HOST_VALIDATION_CONNECTION_FAILED_MYSTERIOUSLY	(-5)
#define HOST_VALIDATION_TIMED_OUT						(-6)

#include "engine.h"

typedef struct _Validator  Validator;

struct _Validator
{
	Engine  *engine;

	unsigned ident;				//	identifier

	SE_XChannel channel;		//	channel with user
  
	SE_XThread  handler;		//	channel handler thread

	char        *kind;			//	'validator' (used for logging)
  
	char        *port;			//	port for channel naming
	char		*listenerPort;	//  main listener port

	SE_INT		queryByteCount;
	SE_BYTE		*queryBytes;

	char		*query;
};

typedef struct 
{
	int index;
	char* host;
	BOOL lastError;
	HANDLE threadHandle;
	Validator* self;
} HostValidator;


extern int ValidatorFunction(Engine *engine, int argc, char *argv[]);
extern int ValidatorInitialise(Validator *self, int argc, char *argv[]);
extern int ValidatorExecute(Validator *self);
extern int ValidatorFinalise(Validator *self);
extern int ValidatorFailure(Validator *self, int code, char* context, char* msg);
extern int QueryAccept(Validator *self);

void GetLocalhostInfo();

#define SE_ERROR_VALIDATOR_ARGUMENTS              ((SE_ERROR_VALIDATOR) + (0X0001))

#endif