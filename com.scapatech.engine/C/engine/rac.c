
#include "engine.h"

int available = 0;
int monitoring = 0;

unsigned char* msg_block;
int msg_block_len;

SE_XLibrary rac_hcbnd;
SE_XLibrary rac_hccldt;
SE_XLibrary rac_hccls;
SE_XLibrary rac_hcclsm;
SE_XLibrary rac_hcjbnd;

//ra_commandHandler_t command_handler;
ra_data_target_hdl_t targetHdl;

RA_AGENT_HANDLE agent_handle;
TID* agent_tid;

ra_initializeBindings_t ra_initializeBindings_f;
ra_finalizeBindings_t ra_finalizeBindings_f;
ra_startListener_t ra_startListener_f;
ra_stopListener_t ra_stopListener_f;
ra_sendMessage_t ra_sendMessage_f;

ra_allocateMessageBlock_t ra_allocateMessageBlock_f;
ra_reallocateMessageBlock_t ra_reallocateMessageBlock_f;
ra_freeMessageBlock_t ra_freeMessageBlock_f;
ra_writeMessageBlock_t ra_writeMessageBlock_f;

ra_attachToShm_t ra_attachToShm_f;
ra_stopFlushingShm_t ra_stopFlushingShm_f;


int SE_RACArgsToTrace(char* buf, int bufsiz, int argc, SE_REFER* args, SE_XLONG timestamp) {
	SE_XLONG alignfix;
	SE_XINT type;
	int n = 0;
	int tot = 0;

	//
	// Get the type of the event
	//
	if (args[n].type != SE_INT_T) {
		printf("invalid event type\n");
		return -1;
	}
	type = SE_XDTIntToAligned((SE_INT*)&alignfix,args[n++].pvalue);

	//
	// Generic part
	//
	tot += SE_XSNPrintf(&buf[tot],bufsiz,"<?xml version=\"1.0\"?>\n<ExecutionEvent>\n<event>\n");

	//ID
	if (args[n].type == SE_INT_T) {
		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<id>%d</id>\n",SE_XDTIntToAligned((SE_INT*)&alignfix,args[n++].pvalue));
	} else if (args[n].type == SE_STRING_T) {
		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<id>%s</id>\n",((SE_STRING*)args[n++].pvalue)->data);
	} else {
		printf("invalid ID type\n");
		return -1;
	}

	//OWNER ID
	if (args[n].type == SE_INT_T) {
		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<ownerId>%d</ownerId>\n",SE_XDTIntToAligned((SE_INT*)&alignfix,args[n++].pvalue));
	} else if (args[n].type == SE_STRING_T) {
		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<ownerId>%s</ownerId>\n",((SE_STRING*)args[n++].pvalue)->data);
	} else {
		printf("invalid ID type\n");
		return -1;
	}

	//TIMESTAMP
	tot += SE_XSNPrintf(&buf[tot],bufsiz,"<timestamp>%ld</timestamp>\n",timestamp);

	//TEXT
	if (args[n].type != SE_STRING_T) {
		printf("invalid text type\n");
		return -1;
	}
	tot += SE_XSNPrintf(&buf[tot],bufsiz,"<text>%s</text>\n",((SE_STRING*)args[n++].pvalue)->data);

	//End generic part
	tot += SE_XSNPrintf(&buf[tot],bufsiz,"</event>\n");

	//
	// Specific part
	//
	if (type == RAC_HYADES_TYPED_EVENT) {
		char* etype;

		if (args[n].type != SE_STRING_T) {
			printf("invalid typed event type type\n");
			return -1;
		}
		etype = ((SE_STRING*)args[n++].pvalue)->data;

		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<typed>\n<type>\n<%s></%s>\n</type>\n</typed>\n",etype,etype);

	} else if (type == RAC_HYADES_MESSAGE_EVENT) {
		char* severity;

		if (args[n].type != SE_STRING_T) {
			printf("invalid message event severity type\n");
			return -1;
		}
		severity = ((SE_STRING*)args[n++].pvalue)->data;

		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<message>\n<severity>\n<%s></%s>\n</severity>\n</message>\n",severity,severity);

	} else if (type == RAC_HYADES_VERDICT_EVENT) {
		char* verdict;
		char* reason;

		if (args[n].type != SE_STRING_T) {
			printf("invalid verdict event verdict type\n");
			return -1;
		}
		verdict = ((SE_STRING*)args[n++].pvalue)->data;

		if (args[n].type != SE_STRING_T) {
			printf("invalid reason event verdict type\n");
			return -1;
		}
		reason = ((SE_STRING*)args[n++].pvalue)->data;

		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<verdict>\n<verdict>\n<%s></%s>\n</verdict>\n<reason>\n<%s></%s>\n</reason>\n</verdict>\n",verdict,verdict,reason,reason);

	} else if (RAC_HYADES_INVOCATION_EVENT) {
		char* status;
		char* reason;

		if (args[n].type != SE_STRING_T) {
			printf("invalid invocation event status type\n");
			return -1;
		}
		status = ((SE_STRING*)args[n++].pvalue)->data;

		if (args[n].type != SE_STRING_T) {
			printf("invalid invocation event reason type\n");
			return -1;
		}
		reason = ((SE_STRING*)args[n++].pvalue)->data;

		tot += SE_XSNPrintf(&buf[tot],bufsiz,"<invocation>\n<status>\n<%s></%s>\n</status>\n<reason>\n<%s></%s>\n</reason>\n</invocation>\n",status,status,reason,reason);

	}

	//
	// End event
	//
	tot += SE_XSNPrintf(&buf[tot],bufsiz,"</ExecutionEvent>");

	return 0;
}

void SE_RACCommandHandler(ra_command_t *command) {
	int ret = 0;

	switch (command->tag) {
	case RA_START_MONITORING_AGENT_LOCAL:
	case RA_START_MONITORING_AGENT_REMOTE:
		{
			monitoring = 1;

			targetHdl.dtarget = RA_SHAREDMEMORY;

			ret = (*ra_attachToShm_f)(command->info.start_monitor_local.file.data, &targetHdl.dtargetHdl.shmHdl);

			printf("RAC Agent Started Monitoring %d\n",ret);

			SE_RACSendMessage("HELLO WORLD!!!\n",0,14);
			break;
		}
	case RA_STOP_MONITORING_AGENT:
		{
			monitoring = 0;
			printf("RAC Agent Stopped Monitoring\n");
			break;
		}
	case RA_ATTACH_TO_AGENT:
		{
			printf("RAC attach agent\n");
			break;
		}
	case RA_DETACH_FROM_AGENT:
		{
            if(targetHdl.dtarget == RA_SHAREDMEMORY) {
               (*ra_stopFlushingShm_f)(&targetHdl.dtargetHdl.shmHdl);
            }

			printf("RAC detach agent\n");
			break;
		}
	case RA_AGENT_CONTROLER_AVAILABLE:
		{
			available = 1;
			printf("RAC Agent Controller available\n");
			break;
		}
	case RA_AGENT_CONTROLER_UNAVAILABLE:
		{
			available = 0;
			printf("RAC Agent Controller unavailable\n");
			break;
		}
	default:
			printf("Unhandled RAC Command %08X\n",command->tag);
	}
}

int SE_RACLoadRacLibs() {
	int ret = 0;
	if ((ret = SE_XLibraryCreate(&rac_hcbnd,"hcbnd")) != 0) {
		printf("Error loading RAC Bindings library\n");
		return ret;
	}
	if ((ret = SE_XLibraryCreate(&rac_hccldt,"hccldt")) != 0) {
		printf("Error loading RAC Data Transfer library\n");
		return ret;
	}
	if ((ret = SE_XLibraryCreate(&rac_hccls,"hccls")) != 0) {
		printf("Error loading RAC Socket library\n");
		return ret;
	}
	if ((ret = SE_XLibraryCreate(&rac_hcjbnd,"hcjbnd")) != 0) {
		printf("Error loading RAC HCJ bindings library\n");
		return ret;
	}
	if ((ret = SE_XLibraryCreate(&rac_hcclsm,"hcclsm")) != 0) {
		printf("Error loading RAC shared memory library\n");
		return ret;
	}
	return 0;
}

int SE_RACGetRacFuncs() {
	int ret = 0;

	if ((ret = SE_XLibrarySymbol(&rac_hcbnd,"ra_initializeBindings",(void**)&ra_initializeBindings_f)) != 0) {
		printf("Error getting ra_initializeBindings symbol\n");
		return ret;
	}
	if ((ret = SE_XLibrarySymbol(&rac_hcbnd,"ra_startListener",(void**)&ra_startListener_f)) != 0) {
		printf("Error getting ra_startListener symbol\n");
		return ret;
	}
	if ((ret = SE_XLibrarySymbol(&rac_hcbnd,"ra_stopListener",(void**)&ra_stopListener_f)) != 0) {
		printf("Error getting ra_stopListener symbol\n");
		return ret;
	}
	if ((ret = SE_XLibrarySymbol(&rac_hcbnd,"ra_finalizeBindings",(void**)&ra_finalizeBindings_f)) != 0) {
		printf("Error getting ra_finalizeBindings symbol\n");
		return ret;
	}
	if ((ret = SE_XLibrarySymbol(&rac_hcbnd,"ra_sendMessage",(void**)&ra_sendMessage_f)) != 0) {
		printf("Error getting ra_sendMessage symbol\n");
		return ret;
	}

	if ((ret = SE_XLibrarySymbol(&rac_hccldt,"ra_allocateMessageBlock",(void**)&ra_allocateMessageBlock_f)) != 0) {
		printf("Error getting ra_allocateMessageBlock symbol\n");
		return ret;
	}
//	if ((ret = SE_XLibrarySymbol(&rac_hccldt,"ra_reallocateMessageBlock",(void**)&ra_reallocateMessageBlock_f)) != 0) {
//		printf("Error getting ra_reallocateMessageBlock symbol\n");
//		return ret;
//	}
	if ((ret = SE_XLibrarySymbol(&rac_hccldt,"ra_freeMessageBlock",(void**)&ra_freeMessageBlock_f)) != 0) {
		printf("Error getting ra_freeMessageBlock symbol\n");
		return ret;
	}
	if ((ret = SE_XLibrarySymbol(&rac_hccldt,"ra_writeMessageBlock",(void**)&ra_writeMessageBlock_f)) != 0) {
		printf("Error getting ra_writeMessageBlock symbol\n");
		return ret;
	}

	if ((ret = SE_XLibrarySymbol(&rac_hcclsm,"ra_attachToShm",(void**)&ra_attachToShm_f)) != 0) {
		printf("Error getting ra_attachToShm symbol\n");
		return ret;
	}
	if ((ret = SE_XLibrarySymbol(&rac_hcclsm,"ra_stopFlushingShm",(void**)&ra_stopFlushingShm_f)) != 0) {
		printf("Error getting ra_stopFlushingShm symbol\n");
		return ret;
	}
	return 0;
}


char digits[] = {
'0' , '1' , '2' , '3' , '4' , '5' ,
'6' , '7' , '8' , '9' , 'a' , 'b' ,
'c' , 'd' , 'e' , 'f' , 'g' , 'h' ,
'i' , 'j' , 'k' , 'l' , 'm' , 'n' ,
'o' , 'p' , 'q' , 'r' , 's' , 't' ,
'u' , 'v' , 'w' , 'x' , 'y' , 'z'
};

void longToString(SE_XINT64 i, char* str) {
	int radix = 10;
	char buf[65];

	int charPos = 64;
	int negative = (i < 0);

	if (!negative) {
	    i = -i;
	}

	while (i <= -radix) {
	    buf[charPos--] = digits[(int)(-(i % radix))];
	    i = i / radix;
	}
	buf[charPos] = digits[(int)(-i)];

	if (negative) {
	    buf[--charPos] = '-';
	}

	memcpy(str,&(buf[charPos]),(65 - charPos));
}


int SE_RACInitBindings() {
	char* agent_prefix = "ScapaEngine - ";
	char* agent_type = "ScapaExecutor";
	SE_XINT64 clock;

	char agent_name[128];
	char agent_time[128];
	
	SE_XClockMillis(&clock);

	memset(agent_name,'\0',128);
	memset(agent_time,'\0',128);

	longToString(clock,agent_time);
//	SE_XSNPrintf(agent_name,127,"ScapaEngine - #%08X%08X #",0xFFFFFFFF&(clock>>32),clock);
	SE_XSNPrintf(agent_name,127,"ScapaEngine - #%s",agent_time);

	agent_handle =  (*ra_initializeBindings_f)(agent_name,agent_type,SE_RACCommandHandler,FALSE);
	if (agent_handle == NULL) {

		printf("Error initializing RAC bindings\n");
		return -1;
	}

	return 0;
}

int SE_RACFiniBindings() {
	(*ra_finalizeBindings_f)(agent_handle);
	return 0;
}


int SE_RACStartListener() {
	agent_tid = (*ra_startListener_f)(agent_handle,0);
	return 0;
}

int SE_RACStopListener() {
	(*ra_stopListener_f)(agent_handle);
	return 0;
}

int SE_RACAllocateMessageBlock() {
	msg_block = (*ra_allocateMessageBlock_f)(1024);
	msg_block_len = 1024;
	if (msg_block == NULL) {
		msg_block_len = 0;
		return -1;
	}
	return 0;
}

int SE_RACReallocateMessageBlock(int siz) {
	int ret = 0;
	(*ra_freeMessageBlock_f)(msg_block);
	if ((ret = SE_RACAllocateMessageBlock(siz)) != 0) {
		msg_block_len = 0;
		return -1;
	}
	msg_block_len = siz;
	return 0;
}

int SE_RACFreeMessageBlock() {
	(*ra_freeMessageBlock_f)(msg_block);
	return 0;
}
	
int SE_RACStartup() {
	int ret = 0;
	printf("Loading RAC libraries\n");
	if ((ret = SE_RACLoadRacLibs()) != 0) {
		return ret;
	}
	printf("Getting RAC functions\n");
	if ((ret = SE_RACGetRacFuncs()) != 0) {
		return ret;
	}
	printf("Initializing RAC bindings\n");
	if ((ret = SE_RACInitBindings()) != 0) {
		return ret;
	}
	printf("Starting RAC listener\n");
	if ((ret = SE_RACStartListener()) != 0) {
		return ret;
	}
	printf("Allocating message block\n");
	if ((ret = SE_RACAllocateMessageBlock()) != 0) {
		return ret;
	}

	printf("RAC Startup succesful\n");
	return 0;
}

int SE_RACSendMessage(char* msg, int off, int len) {

	//check the length and reallocate the message block if necessary
	if (len > msg_block_len-1) {
		SE_RACReallocateMessageBlock(len+1);
		//ReallocateMessageBlock may enfoce an upper limit
		len = msg_block_len-1;
	}

	//copy the message data over to the message block
	memset(msg_block,'\0',msg_block_len);
	memcpy(msg_block,&(msg[off]),len);
	msg_block[len] = '\0';

	//check if the agent is listening etc
	if (available != 1) {
		return -1;
	}

	if (monitoring != 1) {
		return -1;
	}

	//then just use ra_sendMessage
	
	(*ra_writeMessageBlock_f)(&targetHdl,RA_UTF8_STRING_DATA,msg_block,len+1);

	return 0;
}

int SE_RACShutdown() {
	int ret = 0;
	printf("Stopping RAC Listener\n");
	if ((ret = SE_RACStopListener()) != 0) {
		return ret;
	}
	printf("Finalising RAC bindings\n");
	if ((ret = SE_RACFiniBindings()) != 0) {
		return ret;
	}
	return 0;
}