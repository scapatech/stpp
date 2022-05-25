#include "engineutils.h"

#define SE_STRING_CHARS(p)	((*(SE_STRING *)(p)).data)
#define TRANSPORT_CHUNKSIZE 4001	// Do not go bigger than 4071 (limited by MESSAGE_SIZE_LIMIT in message.h). 

extern SE_INT SE_TraceIsBroken(SE_HANDLE *handle);
extern SE_INT SE_TraceVerdict(SE_HANDLE *handle, char* verdict, char* text, char* blob, SE_INT blobsize);
extern SE_INT SE_TraceSSTimer(SE_HANDLE *handle, char* name, SE_INT time_taken, SE_INT think_time, SE_INT failures, SE_INT eventBased, SE_INT scriptListIndex);
extern SE_INT SE_TraceSSTimerDS(SE_HANDLE *handle, char* name, SE_INT time_taken, SE_INT think_time, SE_INT failures, SE_INT eventBased, SE_INT scriptListIndex, char* ds);
extern SE_INT SE_TraceSleepTime(SE_HANDLE *handle, SE_INT sleep_time_ms);
extern SE_INT SE_GetPickerIndex(SE_HANDLE *handle, int *value);
extern SE_INT SE_GetPickerUniform(SE_HANDLE *handle, int *value, int max);
extern SE_INT SE_GetPickerSequential(SE_HANDLE *handle, int *value, int picker_no);
extern SE_INT SE_TraceStats(SE_HANDLE *handle, char* report, SE_INT sampleTime, char* dataCollectorType, SE_INT sampleIndex, SE_INT scriptListIndex);
extern SE_INT SE_TraceHost(SE_HANDLE *handle);

/*
	NB : The Base64 encoding and decoding functions here are copied from ScapaBoost.dll (which is a bad thing because that means code-duplication).
	This is a stop-gap measure until we get all those pesky utility functions sorted out.
*/
const char b64_alphabet[] = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";

/* DECODE_B64: decodes a valid base64 character. */
#define DECODE_B64(ch) ((ch) >= 'a' ? ((ch) + 26 - 'a') : \
                       ((ch) >= 'A' ? ((ch) - 'A') : \
                       ((ch) >= '0' ? ((ch) + 52 - '0') : \
                       ((ch) == '+' ? 62 : 63))))

static inline BOOLEAN is_base64(BYTE c)
{
	return (isalnum(c) || (c == '+') || (c == '/'));
}

char* base64Encode(unsigned char *input, size_t inlen, size_t* outlen)
{
	// The tricky thing about this is doing the padding at the end,
	// doing the bit manipulation requires a bit of concentration only

	char *output, *point;

	// Use 'buffer' to store the output. Work out how big it should be...
	// This must be a multiple of 4 bytes */

	*outlen = (inlen * 4) / 3;
	if ((inlen % 3) > 0) /* got to pad */
		*outlen += 4 - (inlen % 3);

	output = (char*)malloc((*outlen) + 1); /* +1 for the \0 */

	// now do the main stage of conversion, 3 bytes at a time,
	// leave the trailing bytes (if there are any) for later

	for (point = output; inlen >= 3; inlen -= 3, input += 3)
	{
		*(point++) = b64_alphabet[(*input) >> 2];
		*(point++) = b64_alphabet[((*input) << 4 & 0x30) | (*(input + 1)) >> 4];
		*(point++) = b64_alphabet[((*(input + 1)) << 2 & 0x3c) | (*(input + 2)) >> 6];
		*(point++) = b64_alphabet[(*(input + 2)) & 0x3f];
	}

	// Now deal with the trailing bytes
	if (inlen > 0)
	{
		// We always have one trailing byte
		*(point++) = b64_alphabet[(*input) >> 2];
		*(point++) = b64_alphabet[(((*input) << 4 & 0x30) | (inlen == 2 ? (*(input + 1)) >> 4 : 0))];
		*(point++) = (inlen == 1 ? '=' : b64_alphabet[(*(input + 1)) << 2 & 0x3c]);
		*(point++) = '=';
	}

	// Null-terminate
	*point = '\0';

	return output;
}

/* 
 * Complements base64Encode function above, but is never actually needed in engineutils.
 *
size_t base64Decode(const char *input, unsigned char **output)
{
	char methodDesc[] = "base64Decode";
	BOOLEAN valid = TRUE;
	size_t outSize = 0;

	if (input != NULL && strcmp(input, ""))
	{
		int inLen = strlen(input);

		if (valid = inLen > 1)
		{
			unsigned char* outp = *output = (unsigned char*)realloc(*output, (inLen * 3 / 4) + 4);
			int i = 0;
			int in_ = 0;
			BYTE quadruplet[4];

			// First loop through the input string, decoding each consecutive block of 4 Base64 (6 bit) characters into 3 real (8 bit) characters

			while (inLen-- && (input[in_] != '=') && (valid = is_base64(input[in_])))
			{
				quadruplet[i++] = input[in_++];

				if (i == 4)
				{
					for (i = 0; i < 4; i++)
						quadruplet[i] = DECODE_B64(quadruplet[i]);

					*outp++ = (quadruplet[0] << 2) + ((quadruplet[1] & 0x30) >> 4);
					*outp++ = ((quadruplet[1] & 0xf) << 4) + ((quadruplet[2] & 0x3c) >> 2);
					*outp++ = ((quadruplet[2] & 0x3) << 6) + quadruplet[3];

					outSize += 3;

					i = 0;
				}
			}

			if (valid)
			{
				// Finally, deal with any dangling Base64 characters at the end (there may be 0, 2, or 3, but never 1)

				if (i > 0)
				{
					if (valid = i > 1)
					{
						int j = 0;

						for (j = i; j < 4; j++)
							quadruplet[j] = 0;

						for (j = 0; j < 4; j++)
							quadruplet[j] = DECODE_B64(quadruplet[j]);

						*outp++ = (quadruplet[0] << 2) + ((quadruplet[1] & 0x30) >> 4);
						*outp++ = ((quadruplet[1] & 0xf) << 4) + ((quadruplet[2] & 0x3c) >> 2);
						*outp++ = ((quadruplet[2] & 0x3) << 6) + quadruplet[3];

						outSize += i == 2 ? 1 : 2;
					}
					else
						printf("%s - Invalid input - Only 1 character left-over after splitting input into quadruplets\n", methodDesc);
				}
			}
			else
				printf("%s - Invalid input - Character '%c' at index %d is not a valid Base64 character\n", methodDesc, input[in_], in_);
		}
		else
			printf("%s - Invalid input '%s' (too short)\n", methodDesc, input);
	}

	if (!valid && *output)
	{
		free(*output);
		*output = NULL;
	}

	return valid ? outSize : 0;
}
*/

char* hexToBytes(char* hexdata, int hexsize)
{
	char *bytes;
	char a, b;
	char v;
	int bsize;
	int hpointer, bpointer;

	bsize = hexsize / 2;

	bytes = (char*)malloc(bsize + 1);
	memset(bytes, '\0', (bsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (hpointer < hexsize)
	{
		a = hexdata[hpointer++];
		b = hexdata[hpointer++];

		if (a >= 65)
			a = a - 55;	//A-F
		else
			a = a - 48;	//0-9

		if (b >= 65)
			b = b - 55;	//A-F
		else
			b = b - 48;	//0-9

		v = ((0x0F & a) << 4) | (0x0F & b);

		bytes[bpointer++] = v;
	}

	return bytes;
}

char* bytesToHex(char* bytesdata, int fsize)
{
	char a, b;
	char v;
	int hexsize;
	int hpointer, bpointer;
	char *hexfile;

	hexsize = fsize * 2;

	hexfile = (char*)malloc(hexsize + 1);
	memset(hexfile, '\0', (hexsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (bpointer < fsize)
	{
		v = bytesdata[bpointer++];

		b = v & 0x0F;
		a = (v >> 4) & 0x0F;

		if (a < 10)
			a = 48 + a;
		else if (a >= 10)
			a = 65 + (a - 10);

		hexfile[hpointer++] = a;

		if (b < 10)
			b = 48 + b;
		else if (b >= 10)
			b = 65 + (b - 10);

		hexfile[hpointer++] = b;
	}

	return hexfile;
}

SE_INT SE_TraceBlobStart(SE_HANDLE *handle, char* blobname)
{
	// 4 arguments for this kind of trace
	SE_REFER argv[4];
	int argc = 4;

	SE_INT verdict_trace_chars[17];
	SE_INT textdata_chars[257];

	SE_STRING *verdict_trace;
	SE_STRING *textdata;

	// copy the char*s into the SE_STRINGs
	verdict_trace = (SE_STRING*)verdict_trace_chars;
	verdict_trace->size = 64;
	sprintf((char*)verdict_trace->data,"BLOB_START\0");
	//strcpy((char*)verdict_trace->data,"BLOB_START");

	// copy the char*s into the SE_STRINGs
	textdata = (SE_STRING*)textdata_chars;
	textdata->size = 1024;
	sprintf((char*)textdata->data, "%s\0", blobname);
	//strcpy((char*)textdata->data,blobname);

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = verdict_trace;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = textdata;
	argv[2].type = SE_STRING_T;
	argv[2].pvalue = verdict_trace;
	argv[3].type = SE_STRING_T;
	argv[3].pvalue = verdict_trace;

	//trace the blob
	return SE_Trace(handle,argc,argv);
}

SE_INT SE_TraceBlobEnd(SE_HANDLE *handle, char* blobname)
{
	// 4 arguments for this kind of trace
	SE_REFER argv[4];
	int argc = 4;

	SE_INT verdict_trace_chars[17];
	SE_INT textdata_chars[257];

	SE_STRING *verdict_trace;
	SE_STRING *textdata;

	// copy the char*s into the SE_STRINGs
	verdict_trace = (SE_STRING*)verdict_trace_chars;
	verdict_trace->size = 64;
	sprintf((char*)verdict_trace->data,"BLOB_END\0");
	//strcpy((char*)verdict_trace->data,"BLOB_END");

	// copy the char*s into the SE_STRINGs
	textdata = (SE_STRING*)textdata_chars;
	textdata->size = 1024;
	sprintf((char*)textdata->data, "%s\0", blobname);
	//strcpy((char*)textdata->data,blobname);

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = verdict_trace;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = textdata;
	argv[2].type = SE_STRING_T;
	argv[2].pvalue = verdict_trace;
	argv[3].type = SE_STRING_T;
	argv[3].pvalue = verdict_trace;

	//trace the blob
	return SE_Trace(handle,argc,argv);
}

SE_INT SE_TraceBlobPart(SE_HANDLE *handle, char* blobname, char* dat, SE_INT size)
{
	// 4 arguments for this kind of trace
	SE_REFER argv[4];
	int argc = 4;
	int ret = 0;

	SE_INT verdict_trace_chars[17];
	SE_INT textdata_chars[257];
	SE_INT blob_chars[769];	//3k/4+1

	char buf[1024];	//1024 byte chunks (2048 string chunks)
	char* sbuf;
	int bufptr = 0;

	SE_STRING *verdict_trace;
	SE_STRING *textdata;
	SE_STRING *blobdata;

	// copy the char*s into the SE_STRINGs
	verdict_trace = (SE_STRING*)verdict_trace_chars;
	verdict_trace->size = 64;
	sprintf((char*)verdict_trace->data,"BLOB_PART\0");
	//strcpy((char*)verdict_trace->data,"BLOB_PART");

	// copy the char*s into the SE_STRINGs
	blobdata = (SE_STRING*)blob_chars;
	blobdata->size = 3000;

	// copy the char*s into the SE_STRINGs
	textdata = (SE_STRING*)textdata_chars;
	textdata->size = 1024;
	sprintf((char*)textdata->data, "%s\0", blobname);
	//strcpy((char*)textdata->data,blobname);

	while (bufptr < size) {

		//copy the data into buf
		if (size-bufptr < 1024) {
			//remainder
			memcpy(buf,&(dat[bufptr]),size-bufptr);
			sbuf = bytesToHex(buf,size-bufptr);
			bufptr = size;
		} else {
			memcpy(buf,&(dat[bufptr]),1024);
			sbuf = bytesToHex(buf,1024);
			bufptr += 1024;
		}


		strcpy((char*)blobdata->data,sbuf);

		argv[0].type = SE_STRING_T;
		argv[0].pvalue = verdict_trace;
		argv[1].type = SE_STRING_T;
		argv[1].pvalue = textdata;
		argv[2].type = SE_STRING_T;
		argv[2].pvalue = blobdata;
		argv[3].type = SE_STRING_T;
		argv[3].pvalue = verdict_trace;

		//trace the blob
		ret |= SE_Trace(handle,argc,argv);

		free(sbuf);
	}

	return ret;
}

SE_INT SE_TraceIsBroken(SE_HANDLE *handle)
{
	// 10 arguments for this kind of trace
	SE_REFER argv[10];
	int argc = 10;
	int i = 0;

	SE_INT abort_chars[17];

	SE_STRING *abort;

	// copy the char*s into the SE_STRINGs
	abort = (SE_STRING*)abort_chars;
	abort->size = 64;
	sprintf((char*)abort->data, "ABORT\0");
	//strcpy((char*)abort->data,"ABORT");

	for (i = 0; i < 10; i++)
	{
		argv[i].type = SE_STRING_T;
		argv[i].pvalue = abort;
	}

	return SE_Trace(handle,argc,argv);
}

SE_INT SE_TraceVerdict(SE_HANDLE *handle, char* verdict, char* text, char* blob, SE_INT blobsize)
{
	// 4 arguments for this kind of trace
	SE_REFER argv[4];
	int argc = 4;
	int ret = 0;
	SE_INT myid;

	SE_INT verdict_trace_chars[17];
	SE_INT* verdictdata_chars[17];
	SE_INT* textdata_chars;
	SE_INT* blobdata_chars;

	SE_STRING *verdict_trace;
	SE_STRING *verdictdata;
	SE_STRING *textdata;
	SE_STRING *blobdata;

	// copy the char*s into the SE_STRINGs
	verdict_trace = (SE_STRING*)verdict_trace_chars;
	verdict_trace->size = 64;
	sprintf((char*)verdict_trace->data,"VERDICT\0");
	//strcpy((char*)verdict_trace->data,"VERDICT");

	// copy the char*s into the SE_STRINGs
	verdictdata = (SE_STRING*)verdictdata_chars;
	verdictdata->size = 64;
	sprintf((char*)verdictdata->data, "%s\0", verdict);
	//strcpy((char*)verdictdata->data,verdict);
	
	// allocate some space for the text
	textdata_chars = (SE_INT*)malloc(sizeof(SE_INT) + strlen(text) + 8);
	// copy the char*s into the SE_STRINGs
	textdata = (SE_STRING*)textdata_chars;
	textdata->size = strlen(text);
	sprintf((char*)textdata->data, "%s\0", text);
	//strcpy((char*)textdata->data,text);
	
	// allocate some space for the text
	blobdata_chars = (SE_INT*)malloc(sizeof(SE_INT) + 100 + 8);
	// copy the char*s into the SE_STRINGs
	blobdata = (SE_STRING*)blobdata_chars;
	blobdata->size = 100;
	memset((char*)blobdata->data,'\0',100);

	SE_Identifier(handle,&myid);
	_itoa(myid,blobdata->data,10);

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = verdict_trace;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = verdictdata;
	argv[2].type = SE_STRING_T;
	argv[2].pvalue = textdata;
	argv[3].type = SE_STRING_T;
	argv[3].pvalue = blobdata;

	//trace the blob
	SE_TraceBlobStart(handle,(char*)blobdata->data);
	SE_TraceBlobPart(handle,(char*)blobdata->data,blob,blobsize);
	SE_TraceBlobEnd(handle,(char*)blobdata->data);

	//trace the verdict
	ret = SE_Trace(handle,argc,argv);

	free((char*)blobdata_chars);
	free((char*)textdata_chars);

	return ret;
}

SE_INT SE_TraceSSTimer(SE_HANDLE *handle, char* name, SE_INT time_taken, SE_INT think_time, SE_INT failures, SE_INT eventBased, SE_INT scriptListIndex)
{
	// 7 arguments for this kind of trace
	SE_REFER argv[7];
	int argc = 7;

	// allocate some space for the timer name and identifier
	SE_INT wrapper_timer_chars[17];
	SE_INT timer_name_chars[257];

	SE_STRING *wrapper_timer;
	SE_STRING *timer_name;

	// copy the char*s into the SE_STRINGs
	wrapper_timer = (SE_STRING*)wrapper_timer_chars;
	wrapper_timer->size = 64;
	sprintf((char*)wrapper_timer->data, "WRAPPER_TIMER\0");

	timer_name = (SE_STRING*)timer_name_chars;
	timer_name->size = 1024;
	sprintf((char*)timer_name->data, "%s\0", name);

	// Build up the arguments which will make up the trace
	// "WRAPPER_TIMER"
	// <timer name (string)>
	// <time taken (ms)>
	// <think time (ms)>
	// <failures (0|1)>
	argv[0].type = SE_STRING_T;
	argv[0].pvalue = wrapper_timer;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = timer_name;
	argv[2].type = SE_INT_T;
	argv[2].pvalue = &time_taken;
	argv[3].type = SE_INT_T;
	argv[3].pvalue = &think_time;
	argv[4].type = SE_INT_T;
	argv[4].pvalue = &failures;
	argv[5].type = SE_INT_T;
	argv[5].pvalue = &eventBased;
	argv[6].type = SE_INT_T;
	argv[6].pvalue = &scriptListIndex;

	//printf("SE_TraceSSTimer '%s', Time:[%dms], Wait:[%dms], Fails:[%d]\n", name, time_taken, think_time, failures);

	return SE_Trace(handle,argc,argv);
}

SE_INT SE_TraceSSTimerDS(SE_HANDLE *handle, char* name, SE_INT time_taken, SE_INT think_time, SE_INT failures, SE_INT eventBased, SE_INT scriptListIndex, char* ds)
{
	// 7 arguments for this kind of trace
	SE_REFER argv[7];
	int argc = 7;

	// allocate some space for the timer name and identifier
	SE_INT wrapper_timer_chars[17];
	SE_INT timer_name_chars[257];

	SE_STRING *wrapper_timer;
	SE_STRING *timer_name;

	// copy the char*s into the SE_STRINGs
	wrapper_timer = (SE_STRING*)wrapper_timer_chars;
	wrapper_timer->size = strlen("WRAPPER_TIMER") + strlen(ds) + 4;
	sprintf((char*)wrapper_timer->data, "WRAPPER_TIMER%s\0", ds);

	timer_name = (SE_STRING*)timer_name_chars;
	timer_name->size = strlen(name) + 1;
	sprintf((char*)timer_name->data, "%s\0", name);
	//strcpy((char*)timer_name->data, name);

	// Build up the arguments which will make up the trace
	// "WRAPPER_TIMER"
	// <timer name (string)>
	// <time taken (ms)>
	// <think time (ms)>
	// <failures (0|1)>
	argv[0].type = SE_STRING_T;
	argv[0].pvalue = wrapper_timer;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = timer_name;
	argv[2].type = SE_INT_T;
	argv[2].pvalue = &time_taken;
	argv[3].type = SE_INT_T;
	argv[3].pvalue = &think_time;
	argv[4].type = SE_INT_T;
	argv[4].pvalue = &failures;
	argv[5].type = SE_INT_T;
	argv[5].pvalue = &eventBased;
	argv[6].type = SE_INT_T;
	argv[6].pvalue = &scriptListIndex;

//	printf("SE_TRACETIMER - time taken=%d, think time=%d, failures=%d\n",time_taken,think_time,failures);

	return SE_Trace(handle,argc,argv);
}


SE_INT SE_TraceSleepTime(SE_HANDLE *handle, SE_INT sleep_time_ms)
{
	// 4 arguments for this kind of trace
	SE_REFER argv[4];
	int argc = 4;

	// allocate some space for the timer name and identifier
	SE_INT sleep_time_chars[17];

	SE_STRING *sleep_time;

	// copy the char*s into the SE_STRINGs
	sleep_time = (SE_STRING*)sleep_time_chars;
	sleep_time->size = 64;
	sprintf((char*)sleep_time->data, "SLEEP_TIME\0");
	//strcpy((char*)sleep_time->data,"SLEEP_TIME");

	// Build up the arguments which will make up the trace
	// "SLEEP_TIME"
	// "SLEEP_TIME"
	// <sleep time (ms)>
	// "SLEEP_TIME"
	argv[0].type = SE_STRING_T;
	argv[0].pvalue = sleep_time;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = sleep_time;
	argv[2].type = SE_INT_T;
	argv[2].pvalue = &sleep_time_ms;
	argv[3].type = SE_STRING_T;
	argv[3].pvalue = sleep_time;

	return SE_Trace(handle,argc,argv);
}

SE_INT SE_GetPickerIndex(SE_HANDLE *handle, int* value)
{
  SE_Identifier(handle, value);

  return SUCCESS;
}

SE_INT SE_GetPickerUniform(SE_HANDLE *handle, int* value, int max)
{
  SE_INT err;
  SE_DOUBLE dvalue;
  SE_DOUBLE tmpval;

  if ((err = SE_Random(handle, SE_RANDOM_UNIFORM, &dvalue)) != 0) {
    return err;
  }

  tmpval = dvalue * (SE_DOUBLE)(max - 1) + 0.5;

  *value = (SE_INT)tmpval;

  return SUCCESS;
}

SE_INT SE_GetPickerSequential(SE_HANDLE *handle, int* value, int picker_no)
{
  int err;
  SE_REFER tmpval;
  SE_REFER toadd;
  int variable;
  int tmpvalmem;
  int toaddmem;

  variable = picker_no;
//  variable = 2;
  toaddmem = 1;

  tmpval.type = SE_INT_T;
  tmpval.pvalue = &tmpvalmem;

  toadd.type = SE_INT_T;
  toadd.pvalue = &toaddmem;

  //memcpy(toadd.pvalue,&valtoadd,sizeof(int));

  // This bit is a hack
  // the test sequential picker variable has been defined in the SEA so that its value it always 2
  // since there are no threads and everything is linear up until that point.

  // Get variable 2, store it in tmpval, add "toadd" 
  if ((err = SE_VariableFetchAdd(handle, *(SE_VARIABLE *)&variable, &tmpval, &toadd)) != 0)
  {
    return err;
  }

  memcpy(value,tmpval.pvalue,sizeof(int));

  return SUCCESS;  
}

SE_INT SE_TraceStats(SE_HANDLE *handle, char* report, SE_INT sampleTime, char* dataCollectorType, SE_INT sampleIndex, SE_INT scriptListIndex)
{
	SE_INT rtn = FAILURE;
	SE_REFER argv[6];
	int argc = 6;
	SE_INT nameChars[17];
	SE_INT dataChars[1024];
	SE_INT typeChars[65];
	SE_STRING *name;
	SE_STRING *data;
	SE_STRING *type;
	DWORD len = strlen(report);
	DWORD cursor = 0;
	DWORD chunkSize = 1000;
	char tmp;

	name = (SE_STRING*)nameChars;
	name->size = 17;
	sprintf((char*)name->data, "WRAPPER_STATS\0");

	data = (SE_STRING*)dataChars;
	data->size = 1024;

	type = (SE_STRING*)typeChars;
	type->size = 65;
	len = strlen(dataCollectorType);
	if (len > 64)
		len = 64;
	memcpy((char*)type->data, dataCollectorType, len * sizeof(char));
	memset((char*)type->data + (sizeof(char) * len), 0, sizeof(char));

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = name;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = data;
	argv[2].type = SE_INT_T;
	argv[2].pvalue = &sampleTime;
	argv[3].type = SE_STRING_T;
	argv[3].pvalue = type;
	argv[4].type = SE_INT_T;
	argv[4].pvalue = &sampleIndex;
	argv[5].type = SE_INT_T;
	argv[5].pvalue = &scriptListIndex;


	// We have to break the report up into chunks for some reason (can't get dynamic SE_STRING allocation to work without crashing the engine).
	// The report is a comma-separated list of individual metric reports. We break it up by looking for the next comma boundary that will give us a sub-report whose length is less than the chunk size.
	// Each call to SE_Trace is 'standalone', i.e. on the client side it is interpreted as a complete report.

	len = strlen(report);

	while (len >= chunkSize)
	{
		len = chunkSize;
		while ((tmp = report[cursor + len]) != ';' && tmp != '\0')
			len--;

		memcpy((char*)data->data, report + (sizeof(char) * cursor), sizeof(char) * len);
		memset((char*)data->data + (sizeof(char) * len), 0, sizeof(char));

		rtn = SE_Trace(handle, argc, argv);

		if (tmp != '\0')
		{
			cursor += len + 1;
			len = strlen(report + (sizeof(char) * cursor));
		}
		else
			len = 0;
	}

	if (len > 0)
	{
		memcpy((char*)data->data, report + (sizeof(char) * cursor), sizeof(char) * len);
		memset((char*)data->data + (sizeof(char) * len), 0, sizeof(char));

		rtn = SE_Trace(handle, argc, argv);
	}

	return rtn;
}

SE_INT SE_Transport(SE_HANDLE *handle, int agentId, int size, unsigned char* report, int lastChunk, int binary)
{
	// Note even though we can't pass binary data through SE_Trace yet, we're handling the report data as if it was
	// binary data, i.e. passing it through in chunks based on the specified size arg (as opposed to using strlen).
	// The chunks themselves must actually be strings (to go through SE_Trace), so we have to add a 'fake' null-terminater to each.

	SE_INT rtn = FAILURE;
	SE_REFER argv[5];
	int argc = 5;
	SE_INT nameChars[17];
	SE_INT dataChars[TRANSPORT_CHUNKSIZE];	// Size of chunk (in memory).
	SE_STRING *name;
	SE_STRING *data;
	DWORD len = size;
	DWORD cursor = 0;
	DWORD traceSize = TRANSPORT_CHUNKSIZE - 1;	// Size of actual data inside chunk (will always be at least 1 less than size of chunk, to accomodate our 'fake' null terminator).
	SE_INT isLastChunk = FALSE;
	unsigned char* plainText = NULL;

	// Haven't found a way yet to pass binary data back through the engine directly.
	// Instead we have to convert the binary data into plain-text and pass that through.
	// We're using base64-encoding to convert binary to plain-text.
	if (binary)
	{
		//plainText = bytesToHex(report, size);
		//len = size * 2;
		plainText = base64Encode(report, size, &len);
	}

	name = (SE_STRING*)nameChars;
	name->size = 17;
	sprintf((char*)name->data, "WRAPPER_TRANSPORT\0");

	data = (SE_STRING*)dataChars;
	data->size = TRANSPORT_CHUNKSIZE;

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = name;
	argv[1].type = SE_INT_T;
	argv[1].pvalue = &agentId;
	argv[2].type = SE_STRING_T;
	argv[2].pvalue = data;
	argv[3].type = SE_INT_T;
	argv[3].pvalue = &traceSize;
	argv[4].type = SE_INT_T;
	argv[4].pvalue = &isLastChunk;

	while (len >= traceSize)
	{
		if (binary)
			memcpy(data->data, plainText + cursor, traceSize);
		else
			memcpy(data->data, report + cursor, traceSize);

		memset(data->data + traceSize, 0, 1);
		if (len == traceSize)
		{
			isLastChunk = lastChunk;
			argv[4].pvalue = &isLastChunk;
		}

		rtn = SE_Trace(handle, argc, argv);

		cursor += traceSize;
		len -= traceSize;
	}

	if (len > 0)
	{
		if (binary)
			memcpy(data->data, plainText + cursor, len);
		else
			memcpy(data->data, report + cursor, len);

		memset(data->data + len, 0, 1);
		argv[3].pvalue = &len;
		
		isLastChunk = lastChunk;
		argv[4].pvalue = &isLastChunk;
		
		rtn = SE_Trace(handle, argc, argv);
	}

	free(plainText);

	return rtn;
}

SE_INT SE_ManageAgent(SE_HANDLE *handle, int agentId, int mode, char* config)
{
	SE_INT rtn = FAILURE;
	SE_REFER argv[4];
	int argc = 4;
	SE_INT nameChars[17];
	SE_INT dataChars[1024];
	SE_STRING *name;
	SE_STRING *data;

	name = (SE_STRING*)nameChars;
	name->size = 17;
	sprintf((char*)name->data, "WRAPPER_MANAGENT\0");

	data = (SE_STRING*)dataChars;
	data->size = strlen(config) + 1;
	sprintf((char*)data->data, "%s\0", config);

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = name;
	argv[1].type = SE_INT_T;
	argv[1].pvalue = &agentId;
	argv[2].type = SE_INT_T;
	argv[2].pvalue = &mode;
	argv[3].type = SE_STRING_T;
	argv[3].pvalue = data;

	return SE_Trace(handle, argc, argv);
}

SE_INT SE_TraceHost(SE_HANDLE *handle)
{
	SE_INT rtn = FAILURE;
	SE_REFER argv[2];
	int argc = 2;
	int hostLen = 0;
	SE_INT nameChars[13];
	SE_INT dataChars[256];
	SE_STRING *name;
	SE_STRING *data;
	TCHAR compName[256];
	DWORD sz = 256;

	GetComputerName(compName, &sz);

	hostLen = strlen(compName);
	if (hostLen > 255)
		hostLen = 255;

	name = (SE_STRING*)nameChars;
	name->size = 13;
	sprintf((char*)name->data, "WRAPPER_HOST\0");

	data = (SE_STRING*)dataChars;
	data->size = hostLen + 1;
	memset((char*)data->data, 0, hostLen + 1);
	memcpy((char*)data->data, compName, hostLen);

	argv[0].type = SE_STRING_T;
	argv[0].pvalue = name;
	argv[1].type = SE_STRING_T;
	argv[1].pvalue = data;

	return SE_Trace(handle, argc, argv);
}