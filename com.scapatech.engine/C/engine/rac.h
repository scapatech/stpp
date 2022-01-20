/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  IBM RAC stuff
 * Authors:   Antony Miguel
 * Revisions: 2003/06 Outline Implementation
 *
 ***********************************************************************/

#ifndef __RAC_H__
#define __RAC_H__

#include "engine.h"

#include "RABindings.h"
#include "RASocket.h"
#include "RADataTransfer.h"
#include "RAShm.h"

#define RAC_HYADES_TYPED_EVENT          1
#define RAC_HYADES_MESSAGE_EVENT        2
#define RAC_HYADES_VERDICT_EVENT        3
#define RAC_HYADES_INVOCATION_EVENT     4

int SE_RACStartup();
int SE_RACLoadRacLibs();
int SE_RACShutdown();
int SE_RACSendMessage(char* msg, int off, int len);

int SE_RACArgsToTrace(char* buf, int bufsiz, int argc, SE_REFER* args, SE_XLONG timestamp);

////////////////////////////
// RAC Bindings functions
////////////////////////////

typedef RA_AGENT_HANDLE (*ra_initializeBindings_t)(const char *name,
                                             const char *type,
                                             ra_commandHandler_t handler,
											 BOOL standalone);

typedef TID* (*ra_startListener_t)(RA_AGENT_HANDLE handle,
                             char block);

typedef void (*ra_stopListener_t)(RA_AGENT_HANDLE handle);

typedef void (*ra_finalizeBindings_t)(RA_AGENT_HANDLE handle);

typedef void (*ra_sendMessage_t)(RA_AGENT_HANDLE handle,
								 ra_message_t *message);


////////////////////////////
// RAC DataTransfer functions
////////////////////////////

typedef unsigned char* (*ra_allocateMessageBlock_t)(ra_uint_t length);

typedef unsigned char* (*ra_reallocateMessageBlock_t)(unsigned char *message, ra_uint_t length);

typedef void (*ra_freeMessageBlock_t)(unsigned char *message);

/** WRITE_MESSAGE_BLOCK *************************************************
  * DNS - replaced socket parm with target handle struct
  * Writes a message to the specified target using the specified format.
  * @param  handle - the handle of the target to write the data to.
  * @param  format - the format to use
  * @param message - the address of the start of the message.
  * @param  length - the number of bytes to write to fd.
  * @returns       - the number of bytes written to the socket.
  */
typedef ra_uint_t (*ra_writeMessageBlock_t)(ra_data_target_hdl_t *handle,
                                      ra_dataFormat_t format,
                                      unsigned char *message,
                                      ra_uint_t length);

/////////////////////////////
// RAC Shared memory
/////////////////////////////

typedef ra_shm_err_t (*ra_attachToShm_t)(char *name, ra_shm_handle_t **handle);

typedef ra_shm_err_t (*ra_stopFlushingShm_t)(ra_shm_handle_t **handle);

/***********************************************************************
 * EOF
 ***********************************************************************/

#endif
