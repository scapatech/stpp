#include "scapa_helper.h"

BOOL APIENTRY DllMain(HANDLE	dll_handle,
					  DWORD		reason,
					  LPVOID	reserved)
{
	switch (reason)
	{
		case (DLL_PROCESS_ATTACH):			

#ifdef DEBUG
			printf("scapa_helper: DllMain(): DLL_PROCESS_ATTACH.\n");
#endif

			m_jvm_lib = NULL;
			m_p_jvm = NULL;			
			m_jvm_loaded = FALSE;						
			m_pf_create_jvm = NULL;
			InitializeCriticalSection(&m_critical_1);
			break;

		case (DLL_THREAD_ATTACH):

#ifdef DEBUG
			printf("scapa_helper: DllMain(): DLL_THREAD_ATTACH.\n");
#endif

			break;

		case (DLL_THREAD_DETACH):

#ifdef DEBUG
			printf("scapa_helper: DllMain(): DLL_THREAD_DETACH.\n");
#endif			

			break;

		case (DLL_PROCESS_DETACH):

#ifdef DEBUG
			printf("scapa_helper: DllMain(): DLL_PROCESS_DETACH.\n");
#endif
						
			break;

		default:

#ifdef DEBUG
			printf("scapa_helper: DllMain(): default.\n");
#endif

			break;
	}

	return (TRUE);
}

BOOL StringReplace(void*				p_engine,
				   signed char*			p_buffy,
				   const signed char	old_char,
				   const signed char	new_char)
{
	JNIEnv*			p_jni_env = NULL;	

#ifdef DEBUG
	printf("scapa_helper: StringReplace(): p_buffy[%s], old_char[%c], new_char[%c].\n",
		   p_buffy, 
		   old_char, 
		   new_char);
#endif	

	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringReplace(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaStringReplace(p_engine, p_jni_env, p_buffy, old_char, new_char) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}			

	return (SUCCESS);
}

BOOL StringCharAt(void*						p_engine,
				  const signed char*		p_buffy,
				  const long				index,
				  signed char*				p_char)
{
	JNIEnv*			p_jni_env = NULL;	

#ifdef DEBUG
	printf("scapa_helper: StringCharAt(): p_buffy[%s], index[%ld].\n",
		   p_buffy, 
		   index);
#endif	

	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringCharAt(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaStringCharAt(p_engine, p_jni_env, p_buffy, index, p_char) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}			

	return (SUCCESS);
}

BOOL StringRemove(void*					p_engine,
				  signed char*			p_buffy,
				  const signed char*	p_remove_string,
				  const long			case_insensitive)
{
	JNIEnv*			p_jni_env = NULL;	

#ifdef DEBUG
	printf("scapa_helper: StringRemove(): p_buffy[%s], p_remove_string[%s], case_insensitive[%ld].\n",
		   p_buffy, 
		   p_remove_string,
		   case_insensitive);
#endif	

	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringRemove(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaStringRemove(p_engine, p_jni_env, p_buffy, p_remove_string, case_insensitive) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}			

	return (SUCCESS);
}

BOOL StringParse(void*					p_engine,
				 const signed char*		p_search,
				 const signed char*		p_start_reg_exp,
				 const signed char*		p_end_reg_exp,
				 const long				occurrence,
				 const long				case_insensitive,
				 const signed int		args_count,
				 const SE_REFER*		p_args)
{
	JNIEnv*			p_jni_env = NULL;

#ifdef DEBUG
	printf("scapa_helper: StringParse(): p_search[%s], p_start_reg_exp[%s], p_end_reg_exp[%s], occurrence[%ld], case_insensitive[%ld], args_count[%d], p_args[0x%X].\n",
		   p_search, 
		   p_start_reg_exp,
		   p_end_reg_exp,
		   occurrence,
		   case_insensitive,
		   args_count,
		   p_args);
#endif
	
	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringParse(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaStringParse(p_engine, p_jni_env, p_search, p_start_reg_exp, p_end_reg_exp, occurrence, case_insensitive, args_count, p_args) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	return (SUCCESS);
}

BOOL StringParse2(void*					p_engine,
				  const signed char*	p_search,
				  const signed char*	p_reg_exp,
				  const long			group,
				  const long			occurrence,
				  const long			case_insensitive,
				  const signed int		args_count,
				  const SE_REFER*		p_args)
{
	JNIEnv*			p_jni_env = NULL;

#ifdef DEBUG
	printf("scapa_helper: StringParse2(): p_search[%s], p_reg_exp[%s], group[%ld], occurrence[%ld], case_insensitive[%ld], args_count[%d], p_args[0x%X].\n",
		   p_search, 
		   p_reg_exp,
		   group,
		   occurrence,
		   case_insensitive,
		   args_count,
		   p_args);
#endif
	
	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringParse2(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaStringParse2(p_engine, p_jni_env, p_search, p_reg_exp, group, occurrence, case_insensitive, args_count, p_args) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	return (SUCCESS);
}

BOOL StringReplace3(void* p_engine, signed char* p_buffy, unsigned int* capacity, const signed char* p_remove_string, const signed char* p_replacement_string, BOOL ignoreCase)
{
	BOOL result = FALSE;
	char* replaced = (char*)malloc(sizeof(char) * *capacity);

	if (BoostRegexReplace((const char*)p_buffy, replaced, capacity, (char*)p_remove_string, (char*)p_replacement_string, ignoreCase ? true : false) == true)
	{
		sprintf((char*)p_buffy, "%s\0", replaced);

		result = TRUE;
	}

	free(replaced);

	return result;
}

BOOL StringParse4(void* p_engine, const char* source, const char* regex, int* occurrence, char** resultBuffers, int* resultBufferSizes, int* matchingGroupCount)
{
	return BoostRegexSearch(source, regex, occurrence, resultBuffers, resultBufferSizes, matchingGroupCount);
}

BOOL Gunzip(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity)
{
	return BoostGunzip(gzipped, gunzipped, size, capacity);
}

BOOL EncodeBase64(const char* source, char* encoded, unsigned int* capacity)
{
	return BoostEncodeBase64(source, encoded, capacity);
}

BOOL DecodeBase64(const char* source, char* decoded, unsigned int* capacity)
{
	return BoostDecodeBase64(source, decoded, capacity);
}

BOOL JSONQuery(const char* source, char* query, char* result, unsigned int* capacity, char** err, BOOL debug)
{
	return BoostJSONQuery(source, query, result, capacity, err, debug);
}

BOOL StringReplace2(void* p_engine, signed char* p_buffy, const signed char* p_remove_string, const signed char* p_replacement_string, const long case_insensitive)
{
	JNIEnv*			p_jni_env = NULL;	

#ifdef DEBUG
	printf("scapa_helper: StringReplace2(): p_buffy[%s], p_remove_string[%s], p_replacement_string[%s], case_insensitive[%ld].\n", p_buffy, p_remove_string, p_replacement_string, case_insensitive);
#endif	

	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringReplace2(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaStringReplace2(p_engine, p_jni_env, p_buffy, p_remove_string, p_replacement_string, case_insensitive) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}			

	return (SUCCESS);
}

BOOL gunzip(void*					p_engine,
			const signed char*		p_u1,
			const int				used,
			char*					p_rtn,
			const int				size){
	JNIEnv*			p_jni_env = NULL;	
	int status = FAILURE;

	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: gunzip(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((status = Javagunzip(p_engine, p_jni_env, p_u1, used, p_rtn, size)) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (status);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}			

	return (SUCCESS);
}

BOOL CurrentTime(char* p_result, const char* format)
{
	// NB - it is the responsibility of the calling function to malloc and free p_result

	time_t tm = time(NULL);
	struct tm *ptr = localtime(&tm);
	char str[256];
	
	if (strftime(str, 256, format, ptr))
	{
		memset(p_result, '\0', strlen(str) + 1);

		sprintf(p_result, "%s", str);

		return SUCCESS;
	}

	return FAILURE;
}

BOOL CurrentUnixTime(char* p_result)
{
	// NB - it is the responsibility of the calling function to malloc and free p_result

	sprintf(p_result, "%lld", time(NULL));
  
	return SUCCESS;
}


BOOL CurrentUnixTimeMillis(char* p_result)
{
	// NB - it is the responsibility of the calling function to malloc and free p_result

	char buf[24];
	struct timeb t;

	ftime(&t);

	sprintf(buf, "%Lf\0", ((long double)t.time * 1000) + t.millitm);

	if (strchr(buf, '.'))
		buf[sizeof(char) * (strchr(buf, '.') - buf)] = 0;

	sprintf(p_result, buf);

	return SUCCESS;
}


BOOL LogToCBE(SE_HANDLE *handle, const char *msg)
{
	SE_INT id = 0;
	char *truncated;
	int maxLen = 1024;

	SE_Identifier(handle, &id);

	if (strlen(msg) > (unsigned int)maxLen)
	{
		char *postfix = "...(truncated)\0";

		truncated = (char *)malloc(maxLen);
		memcpy(truncated, msg, maxLen);
		sprintf(truncated + (maxLen - (strlen(postfix) + 1)), postfix);
	}
	else
	{
		truncated = (char *)malloc(strlen(msg) + 1);
		sprintf(truncated, "%s\0", msg);
	}

	SE_Printf(handle, "[info]User:[%d] - LogToCBE:[%s]", id, truncated);

	free(truncated);

	return SUCCESS;
}

BOOL SetStppdbProperty(SE_HANDLE *handle, const char *name, const char *value, BOOL standard)
{
	if (standard)
		SE_Printf(handle, "STPPDB_STD_TIMER_PROPERTY:%s:%s", name, value);
	else
		SE_Printf(handle, "STPPDB_TIMER_PROPERTY:%s:%s", name, value);

	return SUCCESS;
}

BOOL GenerateRandomAlphanumericString(char* p_result, int length)
{
	int n, i;
	char mychar;

	// NB - it is the responsibility of the calling function to malloc and free p_result

	memset(p_result, '\0', length + 1);

	for (i=0; i<length; i++)
	{
		n = (int) ((unsigned int)(1000.0 * SE_XRandomUniform())) % 61;

		if (n < 10)
			mychar = '0' + n; 
		else if (n < 36)
			mychar = 'a' + (n-10);
		else
			mychar = 'A' + (n-36);

		sprintf(&p_result[strlen(p_result)], "%c", mychar);
	}

	return SUCCESS;
}

//*
//* Accepts a string directory path and ensures that it exists, creating folders as necessary.
//*
//* Returns a boolean indicating success.
//*
BOOL checkDir(char* dir)	
{
	BOOL broken = FALSE;

	char c = dir[strlen(dir) - 1];
	while(c == '\\' || c == '/')	// Chop off any file separators on the end of the path
	{
		sprintf(dir + (sizeof(char) * (strlen(dir) - 1)), "\0");
		c = dir[strlen(dir) - 1];
	}

	if (dir && strlen(dir))
	{
		BOOL finished = FALSE;

		char *tmp = (char*)malloc(sizeof(char) * (strlen(dir) + 1));

		sprintf(tmp, "%s\0", dir);

		//printf("\ncheckDir(%s)", tmp);

		while(_access(tmp, 0) == -1 && !finished)	// First, chop off all non-existing directories from the end of the supplied dir, and store the result in tmp.
		{
			char* bs = strrchr(tmp, '\\');
			char* fs = strrchr(tmp, '/');
			char* pos = NULL;

			if (bs && fs)
				pos = (bs - tmp) > (fs - tmp) ? bs : fs;
			else if (bs)
				pos = bs;
			else if (fs)
				pos = fs;
			
			if (pos)
				sprintf(tmp + (sizeof(char) * (pos - tmp)), "\0");
			else
				finished = TRUE;
		}

		if (strlen(tmp) != strlen(dir))		// If tmp is now the same length as dir, then dir must already exist.
		{
			if (_access(tmp, 0) != -1)		// Make sure tmp really is accessible
			{
				char* dif = (char*)malloc(sizeof(char) * (strlen(dir + strlen(tmp)) + 1));
				
				finished = FALSE;

				while (!finished && !broken)	// Now cycle round again, rebuilding tmp back up to be the same as dir, but creating the required directories as we go.
				{
					sprintf(dif, "%s\0", dir + (sizeof(char) * strlen(tmp)));	// dif is just the difference between dir and tmp, i.e. the list of directories still to be made.

					char* bs = strchr(dif + sizeof(char), '\\');
					char* fs = strchr(dif + sizeof(char), '/');
					char* pos = NULL;

					if (bs && fs)
						pos = (bs - dif) > (fs - dif) ? fs : bs;
					else if (bs)
						pos = bs;
					else if (fs)
						pos = fs;

					if (pos)
						sprintf(dif + (sizeof(char) * (pos - dif)), "\0");	// Chop down dif again so its only a single directory
					else
						finished = TRUE;

					sprintf(tmp + strlen(tmp), "%s\0", dif);

					if(_mkdir(tmp) != 0)
						broken = TRUE;
				}

				free(dif);
			}
			else
				broken = TRUE;
		}
		
		free(tmp);
	}

	return broken ? FAILURE : SUCCESS;
}

BOOL createFile(const char* file, const char* content)
{
	BOOL result = SUCCESS;

	const char* bs = strrchr(file, '\\');
	const char* fs = strrchr(file, '/');
	char* pos = NULL;

	if (bs && fs)
		pos = (char*)((bs - file) > (fs - file) ? bs : fs);
	else if (bs)
		pos = (char*)bs;
	else if (fs)
		pos = (char*)fs;
	
	if (pos)
	{
		char* dir = (char*)malloc(sizeof(char) * (strlen(file) + 1));

		sprintf(dir, "%s\0", file);
		sprintf(dir + (sizeof(char) * (pos - file)), "\0");

		result = checkDir(dir);

		free(dir);
	}

	if (result == SUCCESS)
	{
		FILE* logStream = fopen(file, "w");

		if (logStream)
		{
			fputs(content, logStream);

			fclose(logStream);
		}
		else
			result = FAILURE;
	}

	return result;
}

BOOL deleteFile(const char* file)
{
	if (_access(file, 0) == -1)
		return errno == ENOENT ? SUCCESS:FAILURE;
	else
		return remove(file) == 0 ? SUCCESS:FAILURE;
}

char* trim(char *str)
{
	char* trimmed = NULL;
	char* c = str + (sizeof(char) * (strlen(str) - 1));

	while (c > str && (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' '))
		c -= sizeof(char);

	int trimmedLength = sizeof(char) * ((c - str) + 2);
	
	trimmed = (char*)malloc(trimmedLength);
	memset(trimmed, 0, trimmedLength);

	memmove(trimmed, str, trimmedLength-1);

	return trimmed;
}

void trim2(char *str, char **trm)
{
	char* c = str + (sizeof(char) * (strlen(str) - 1));

	while (c > str && (*c == '\t' || *c == '\n' || *c == '\v' || *c == '\f' || *c == '\r' || *c == ' '))
		c -= sizeof(char);

	int trimmedLength = sizeof(char) * ((c - str) + 2);
	*trm = (char*)realloc(*trm, trimmedLength);
	memset(*trm, 0, trimmedLength);
	memmove(*trm, str, trimmedLength-1);
}


char* truncate(char* str, unsigned int limit)
{
	char* truncated = NULL;

	if (limit > 0 && strlen(str) > limit)
	{
		char *postfix = "...(truncated)\0";

		if (limit < (strlen(postfix) + 2))
			limit = strlen(postfix) + 2;

		truncated = (char *)malloc(sizeof(char) * limit);
		memcpy(truncated, str, limit);
		sprintf(truncated + (limit - (strlen(postfix) + 1)), postfix);
	}
	else
	{
		truncated = (char *)malloc(strlen(str) + 1);
		sprintf(truncated, "%s\0", str);
	}

	return truncated;
}

char *percentEncode(char *nocoded)
{
	int i = 0;
	int nocodedLen = strlen(nocoded);
	int encodedLen = nocodedLen;
	char * encoded = NULL;

	for (i=0; i<nocodedLen; i++)
		if (nocoded[i] == '%')
			encodedLen += 1;

	encoded = (char *)malloc(sizeof(char) * (encodedLen + 1));
	memset(encoded, 0, sizeof(char) * (encodedLen + 1));

	encodedLen = 0;

	for (i=0; i<nocodedLen; i++)
	{
		if (nocoded[i] == '%')
		{
			sprintf(encoded + (sizeof(char) * encodedLen++), "%%%c", nocoded[i]);
			encodedLen += 1;
		}
		else
			sprintf(encoded + (sizeof(char) * encodedLen++), "%c", nocoded[i]);
	}

	return encoded;
}

BOOL shouldUrlEncode(char c, BOOL url)
{
	return	(c <= 31 || c >= 127)				// control characters and non-ascii characters
			||
			(strchr(" \"<>#%{}|\\^~[]`", c))	// unsafe characters
			||
			(!url && strchr("$&+,/:;=?@", c));	// url reserved characters
}

char *urlEncode(char *nocoded, BOOL url)
{
	int i = 0;
	int nocodedLen = strlen(nocoded);
	int encodedLen = nocodedLen;
	char * encoded = NULL;

	for (i=0; i<nocodedLen; i++)
		if (shouldUrlEncode(nocoded[i], url))
			encodedLen += 2;

	encoded = (char *)malloc(sizeof(char) * (encodedLen + 1));
	memset(encoded, 0, sizeof(char) * (encodedLen + 1));

	encodedLen = 0;

	for (i=0; i<nocodedLen; i++)
	{
		if (shouldUrlEncode(nocoded[i], url))
		{
			sprintf(encoded + (sizeof(char) * encodedLen++), "%%%02x", nocoded[i]);
			encodedLen += 2;
		}
		else
			sprintf(encoded + (sizeof(char) * encodedLen++), "%c", nocoded[i]);
	}

	return encoded;
}

char *urlDecode(char *encoded)
{
	int ascii;
	int encodedLen = strlen(encoded);
	int decodedLen = 0;
	int addition = 0;
	char *decoded = (char*)malloc(sizeof(char) * (encodedLen + 1));
	char *temp = NULL;
	
	memset(decoded, 0, sizeof(char) * (encodedLen + 1));

	while (temp = strstr(encoded, "%"))
	{
		addition = temp - encoded;

		if (addition)
			memcpy(decoded + (sizeof(char) * decodedLen), encoded, sizeof(char) * (addition));

		decodedLen += addition;

		encoded = strstr(encoded, "%");

		if (sscanf(encoded, "%%%02x%*s", &ascii))
		{
			sprintf(decoded + (sizeof(char) * decodedLen++), "%c", ascii);
			encoded += sizeof(char) * 3;
		}
		else
			encoded += sizeof(char);
	}

	sprintf(decoded + (sizeof(char) * decodedLen), encoded);

	return decoded;
}

char *base64Encode(const unsigned char *text, size_t inlen)
{
	return BoostBase64Encode(text, inlen);
}

size_t base64Decode(const char *data, unsigned char **out)
{
	return BoostBase64Decode(data, out);
}

/*
*
*
*
*
*
*
*	This takes an array of arguments/sizes starting at index 0.
*	This is different from the other ScapaHelper functions that
*	start at index 5 (or whatever the number of application.xml arguments).
*
*
*
*
*
*
*/
BOOL StringParse3(void*					p_engine,
				  const signed char*	p_search,
				  const signed char*	p_reg_exp,												  
				  const long			group,
				  const long			occurrence,
				  const long			case_insensitive,
				  const signed int		args_count,
				  signed char**			pp_args,
				  const signed int*		p_sizes)
{
	BOOL			rtn = SUCCESS;
	JNIEnv*			p_jni_env = NULL;

#ifdef DEBUG
	printf("scapa_helper: StringParse3(): p_search[%s], p_reg_exp[%s], group[%ld], occurrence[%ld], case_insensitive[%ld], args_count[%d], pp_args[0x%X], p_sizes[0x%X].\n",
		   p_search, 
		   p_reg_exp,
		   group,
		   occurrence,
		   case_insensitive,
		   args_count,
		   pp_args,
		   p_sizes);
#endif
	
	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: StringParse3(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if((rtn=JavaStringParse3(p_engine, p_jni_env, p_search, p_reg_exp, group, occurrence, case_insensitive, args_count, pp_args, p_sizes)) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (rtn);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	return (rtn);
}

BOOL CompareURLs(void*					p_engine,
				 const signed char*		p_u1,
				 const signed char*		p_u2)
{
	BOOL			rtn = SUCCESS;
	JNIEnv*			p_jni_env = NULL;

#ifdef DEBUG
	printf("scapa_helper: CompareURLs(): p_u1[%s], p_u2[%s].\n",
		   p_u1, 
		   p_u2);
#endif
	
	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: CompareURLs(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if((rtn=JavaCompareURLs(p_engine, p_jni_env, p_u1, p_u2)) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (rtn);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	return (rtn);
}

BOOL GetHost(void*					p_engine,				 
			 const signed char*		p_u1,
			 signed char*			p_u2,
			 const signed int		size)
{
	BOOL			rtn = SUCCESS;
	JNIEnv*			p_jni_env = NULL;

#ifdef DEBUG
	printf("scapa_helper: GetHost(): p_u1[%s], size[%d].\n",
		   p_u1,
		   size);
#endif
	
	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: GetHost(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if((rtn=JavaGetHost(p_engine, p_jni_env, p_u1, p_u2, size)) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (rtn);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	return (rtn);
}

BOOL GetPort(void*					p_engine,				 
			 const signed char*		p_u1,
			 signed char*			p_u2,
			 const signed int		size)
{
	BOOL			rtn = SUCCESS;
	JNIEnv*			p_jni_env = NULL;

#ifdef DEBUG
	printf("scapa_helper: GetPort(): p_u1[%s], size[%d].\n",
		   p_u1,
		   size);
#endif
	
	if(LoadJVM(p_engine) == FAILURE)
	{		
		return (FAILURE);
	}
		
	if(m_p_jvm->AttachCurrentThread((void**)&p_jni_env, NULL) < 0)
	{
		char* p_err_msg = "scapa_helper: GetPort(): Error doing AttachCurrentThread().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if((rtn=JavaGetPort(p_engine, p_jni_env, p_u1, p_u2, size)) != SUCCESS)
	{
		m_p_jvm->DetachCurrentThread();
		return (rtn);
	}

	if(GC(p_engine, p_jni_env) == FAILURE)
	{
		m_p_jvm->DetachCurrentThread();
		return (FAILURE);
	}

	return (rtn);
}

BOOL JavaExceptionCheck(JNIEnv* p_jni_env)
{

#ifdef DEBUG
	printf("scapa_helper: JavaExceptionCheck().\n");
#endif

	if(p_jni_env->ExceptionCheck() == JNI_TRUE)
	{
		p_jni_env->ExceptionDescribe();
		p_jni_env->ExceptionClear();
		return (FAILURE);
	}

	return (SUCCESS);
}

BOOL JavaStringReplace(void*				p_engine,
					   JNIEnv*				p_jni_env,
					   signed char*			p_buffy,
					   const signed char	old_char,
					   const signed char	new_char)
{
	unsigned int	original_size = strlen((char*)p_buffy);
	jclass			java_lang_string_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_string = NULL;
	jobject			new_java_string = NULL;
	jbyte*			p_new_chars = NULL;

#ifdef DEBUG
	printf("scapa_helper: JavaStringReplace().\n");
#endif

	if((java_lang_string_class = p_jni_env->FindClass("java/lang/String")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetMethodID(java_lang_string_class, "replace", "(CC)Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}
	
	if((java_string = p_jni_env->NewStringUTF((char*)p_buffy)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}

	new_java_string = p_jni_env->CallObjectMethod(java_string,
												  method_id,
												  ((jchar)old_char),
												  ((jchar)new_char));

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);	
		return (FAILURE);
	}
		
	if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars(((jstring)new_java_string), NULL)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace(). Error doing GetStringUTFChars().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->DeleteLocalRef(new_java_string);
		return (FAILURE);
	}

#ifdef DEBUG
	printf("scapa_helper: JavaStringReplace(). p_new_chars[%s].\n",		   
		   p_new_chars);
#endif	

	memset(p_buffy,
		   '\0',
		   original_size);
	memcpy(p_buffy,
		   p_new_chars, 
		   strlen((char*)p_new_chars));

	p_jni_env->DeleteLocalRef(java_lang_string_class);
	p_jni_env->ReleaseStringUTFChars(java_string,
									 (p_jni_env->GetStringUTFChars(java_string, NULL)));
	p_jni_env->DeleteLocalRef(java_string);	
	p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
									 ((char*)p_new_chars));
	p_jni_env->DeleteLocalRef(new_java_string);
	return (SUCCESS);
}

BOOL JavaStringCharAt(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  const signed char*	p_buffy,
					  const long			index,
					  signed char*			p_char)
{
	unsigned int	original_size = strlen((char*)p_buffy);
	jclass			java_lang_string_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_string = NULL;	
	jbyte*			p_new_chars = NULL;

#ifdef DEBUG
	printf("scapa_helper: JavaStringCharAt().\n");
#endif

	if((java_lang_string_class = p_jni_env->FindClass("java/lang/String")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetMethodID(java_lang_string_class, "charAt", "(I)C")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}
	
	if((java_string = p_jni_env->NewStringUTF((char*)p_buffy)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		return (FAILURE);
	}

	*p_char = (signed char)p_jni_env->CallCharMethod(java_string,
													 method_id, 
													 index);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringCharAt(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_string_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		return (FAILURE);
	}
	
	p_jni_env->DeleteLocalRef(java_lang_string_class);
	p_jni_env->ReleaseStringUTFChars(java_string,
									 (p_jni_env->GetStringUTFChars(java_string, NULL)));
	p_jni_env->DeleteLocalRef(java_string);		

#ifdef DEBUG
	printf("scapa_helper: JavaStringCharAt(). p_char[%c].\n",		   
		   *p_char);
#endif
			
	return (SUCCESS);
}

BOOL JavaStringRemove(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  signed char*			p_buffy,
					  const signed char*	p_remove_string,
					  const long			case_insensitive)
{
	unsigned int	original_size = strlen((char*)p_buffy);
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_string = NULL;
	jstring			java_string_2 = NULL;
	jobject			new_java_string = NULL;
	jbyte*			p_new_chars = NULL;

#ifdef DEBUG
	printf("scapa_helper: JavaStringRemove().\n");
#endif

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "removeString", "(Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if((java_string = p_jni_env->NewStringUTF((char*)p_buffy)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_string_2 = p_jni_env->NewStringUTF((char*)p_remove_string)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		return (FAILURE);
	}

	new_java_string = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
														method_id,
														java_string,
														java_string_2,
														case_insensitive);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		return (FAILURE);
	}
		
	if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars(((jstring)new_java_string), NULL)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringRemove(). Error doing GetStringUTFChars().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		p_jni_env->DeleteLocalRef(new_java_string);
		return (FAILURE);
	}

#ifdef DEBUG
	printf("scapa_helper: JavaStringRemove(). p_new_chars[%s].\n",		   
		   p_new_chars);
#endif

	memset(p_buffy,
		   '\0',
		   original_size);
	memcpy(p_buffy,
		   p_new_chars, 
		   strlen((char*)p_new_chars));

	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_string,
									 (p_jni_env->GetStringUTFChars(java_string, NULL)));
	p_jni_env->DeleteLocalRef(java_string);	
	p_jni_env->ReleaseStringUTFChars(java_string_2,
									 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
	p_jni_env->DeleteLocalRef(java_string_2);
	p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
									 ((char*)p_new_chars));
	p_jni_env->DeleteLocalRef(new_java_string);
	return (SUCCESS);
}

BOOL JavaStringParse(void*					p_engine,
					 JNIEnv*				p_jni_env,
					 const signed char*		p_search,
					 const signed char*		p_start_reg_exp,
					 const signed char*		p_end_reg_exp,
					 const long				occurrence,
					 const long				case_insensitive,
					 const signed int		args_count,
					 const SE_REFER*		p_args)
{
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_search_string = NULL;
	jstring			java_start_reg_exp_string = NULL;
	jstring			java_end_reg_exp_string = NULL;
	jobject			new_java_string_array = NULL;	
	jsize			array_length = 0;
	long			a = 0;
	jbyte*			p_new_chars = NULL;
	signed char*	p_buffy = NULL;
	long			xxx = 0;

#ifdef DEBUG
	printf("scapa_helper: JavaStringParse().\n");
#endif

	if(occurrence < 0)
	{		
		printf("scapa_helper: JavaStringParse(). Error. Occurrence is [%d]. Must be greater than 0.\n",
			   occurrence);
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringParse(). Error. Occurrence is [%d]. Must be greater than 0.",
				  occurrence);		
		return (FAILURE);
	}

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);	
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "parseString", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)[Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

////////////////////
	if((java_search_string = p_jni_env->NewStringUTF((char*)p_search)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_start_reg_exp_string = p_jni_env->NewStringUTF((char*)p_start_reg_exp)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		return (FAILURE);
	}

	if((java_end_reg_exp_string = p_jni_env->NewStringUTF((char*)p_end_reg_exp)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
		return (FAILURE);
	}

	new_java_string_array = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
															  method_id,
															  java_search_string,
															  java_start_reg_exp_string,
															  java_end_reg_exp_string,
															  case_insensitive);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
		p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
		return (FAILURE);
	}
	
	array_length = p_jni_env->GetArrayLength((jarray)new_java_string_array);
	
	if(array_length == 0)
	{				
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
		p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
		p_jni_env->DeleteLocalRef(new_java_string_array);
		return (SUCCESS);
	}

	if(occurrence > array_length)
	{		
		printf("scapa_helper: JavaStringParse(). Error. Cannot get occurrence [%ld] because matched only [%ld].\n",
			   occurrence,
			   array_length);
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringParse(). Error. Cannot get occurrence [%ld] because matched only [%ld].",
				  occurrence,
				  array_length);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
		p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
		p_jni_env->DeleteLocalRef(new_java_string_array);
		return (NEW_STRING_ARRAY_TOO_SMALL);
	}

	if((args_count-5) < array_length)
	{
		printf("scapa_helper: JavaStringParse(). Error. Matched [%ld] but only [%d] string parameters passed into String.parseString().\n",
			   array_length,
			   (args_count-5));
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringParse(). Error. Matched [%ld] but only [%d] string parameters passed into String.parseString().",
				  array_length,
				  (args_count-5));		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
		p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
		p_jni_env->DeleteLocalRef(new_java_string_array);
		return (FAILURE);
	}

	if(occurrence > 0)
	{
		xxx = occurrence;
		a = occurrence-1;
	}
	else
	{
		xxx = array_length;
		a = 0;
	}

	for(; a<xxx; a++)
	{
		jobject array_element = NULL;
		array_element = p_jni_env->GetObjectArrayElement((jobjectArray)new_java_string_array,
														 a);

		if(JavaExceptionCheck(p_jni_env) == FAILURE)
		{
			char* p_err_msg = "scapa_helper: JavaStringParse(). Error.";
			printf("%s\n",
				   p_err_msg);
			SE_Printf(p_engine,
					  "%s",
					  p_err_msg);
			p_jni_env->DeleteLocalRef(scapa_helper_class);
			p_jni_env->ReleaseStringUTFChars(java_search_string,
											 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
			p_jni_env->DeleteLocalRef(java_search_string);
			p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
			p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
			p_jni_env->DeleteLocalRef(new_java_string_array);
			return (FAILURE);
		}

		if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars((jstring)array_element, NULL)) == NULL)
		{
			char* p_err_msg = "scapa_helper: JavaStringParse(). Error doing GetStringUTFChars().";
			printf("%s\n",
				   p_err_msg);
			SE_Printf(p_engine,
					  "%s",
					  p_err_msg);			
			p_jni_env->DeleteLocalRef(scapa_helper_class);
			p_jni_env->ReleaseStringUTFChars(java_search_string,
											 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
			p_jni_env->DeleteLocalRef(java_search_string);
			p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
			p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
			p_jni_env->DeleteLocalRef(new_java_string_array);			
			p_jni_env->DeleteLocalRef(array_element);
			return (FAILURE);
		}

		if((strlen((char*)p_new_chars)+1) > ((unsigned int)((SE_STRING*)(p_args[5+a].pvalue))->size-1))
		{
			printf("scapa_helper: JavaStringParse(). Error. Required string size [%u]. Cannot store in string size [%d].\n",
				   (strlen((char*)p_new_chars)+1),
				   (((SE_STRING*)(p_args[5+a].pvalue))->size-1));
			SE_Printf(p_engine,
					  "scapa_helper: JavaStringParse(). Error. Required string size [%u]. Cannot store in string size [%d].",
					  (strlen((char*)p_new_chars)+1),
					  (((SE_STRING*)(p_args[5+a].pvalue))->size-1));
			p_jni_env->DeleteLocalRef(scapa_helper_class);
			p_jni_env->ReleaseStringUTFChars(java_search_string,
											 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
			p_jni_env->DeleteLocalRef(java_search_string);
			p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
			p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
			p_jni_env->DeleteLocalRef(new_java_string_array);			
			p_jni_env->ReleaseStringUTFChars((jstring)array_element,
											 (char*)p_new_chars);
			p_jni_env->DeleteLocalRef(array_element);
			return (NEW_STRING_TOO_SMALL);
		}
		
		p_buffy = ((SE_STRING*)(p_args[5+a].pvalue))->data;
		memset(p_buffy,
			   '\0',
			   (((SE_STRING*)(p_args[5+a].pvalue))->size-2));
		memcpy(p_buffy,
			   p_new_chars,
			   strlen((char*)p_new_chars));

		p_jni_env->ReleaseStringUTFChars((jstring)array_element,
										 (char*)p_new_chars);
		p_jni_env->DeleteLocalRef(array_element);
	}
////////////////////

////////////////////
////////////////////
	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_search_string,
									 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
	p_jni_env->DeleteLocalRef(java_search_string);
	p_jni_env->ReleaseStringUTFChars(java_start_reg_exp_string,
									 (p_jni_env->GetStringUTFChars(java_start_reg_exp_string, NULL)));
	p_jni_env->DeleteLocalRef(java_start_reg_exp_string);
	p_jni_env->ReleaseStringUTFChars(java_end_reg_exp_string,
									 (p_jni_env->GetStringUTFChars(java_end_reg_exp_string, NULL)));
	p_jni_env->DeleteLocalRef(java_end_reg_exp_string);
	p_jni_env->DeleteLocalRef(new_java_string_array);
////////////////////
////////////////////

	return (SUCCESS);
}

BOOL JavaStringParse2(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  const signed char*	p_search,
					  const signed char*	p_reg_exp,
					  const long			group,
					  const long			occurrence,
					  const long			case_insensitive,
					  const signed int		args_count,
					  const SE_REFER*		p_args)
{
	signed int			a = 0;
	signed char**		pp_args = NULL;
	signed int*			p_sizes = NULL;
	int					rtn = 0;

	if(args_count <= 5)
	{		
		printf("scapa_helper: JavaStringParse2(). Need at least 1 string parameter, got [%d].\n",			   
			   (args_count-5));
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringParse2(). Need at least 1 string parameter, got [%d].",				  
				  (args_count-5));
		return (FAILURE);
	}

	pp_args = (signed char**)malloc((args_count-5) * sizeof(signed char*));

	if(pp_args == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse2(). Error doing malloc() 1.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	p_sizes = (signed int*)malloc((args_count-5) * sizeof(signed int));

	if(p_sizes == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse2(). Error doing malloc() 2.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		free((void*)pp_args);
		return (FAILURE);
	}

	for(a=0; a<(args_count-5); a++)
	{
		pp_args[a] = ((SE_STRING*)(p_args[5+a].pvalue))->data;
		p_sizes[a] = (((SE_STRING*)(p_args[5+a].pvalue))->size)-1;
	}

	rtn = JavaStringParse3(p_engine,
						   p_jni_env,
						   p_search,
						   p_reg_exp,
						   group,
						   occurrence,
						   case_insensitive,
						   args_count,
						   pp_args,
						   p_sizes);

	free((void*)pp_args);
	free((void*)p_sizes);
	return (rtn);
}

BOOL JavaStringReplace2(void*				p_engine,
						JNIEnv*				p_jni_env,
						signed char*		p_buffy,
						const signed char*	p_remove_string,
						const signed char*	p_replacement_string,
						const long			case_insensitive)
{
	unsigned int	original_size = strlen((char*)p_buffy)+1;
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_string = NULL;
	jstring			java_string_2 = NULL;
	jstring			java_string_3 = NULL;
	jobject			new_java_string = NULL;
	jbyte*			p_new_chars = NULL;

#ifdef DEBUG
	printf("scapa_helper: JavaStringReplace2().\n");
#endif

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "replace2", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;I)Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if((java_string = p_jni_env->NewStringUTF((char*)p_buffy)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_string_2 = p_jni_env->NewStringUTF((char*)p_remove_string)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		return (FAILURE);
	}

	if((java_string_3 = p_jni_env->NewStringUTF((char*)p_replacement_string)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		return (FAILURE);
	}

	new_java_string = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
														method_id,
														java_string,
														java_string_2,
														java_string_3,
														case_insensitive);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		p_jni_env->ReleaseStringUTFChars(java_string_3,
										 (p_jni_env->GetStringUTFChars(java_string_3, NULL)));
		p_jni_env->DeleteLocalRef(java_string_3);
		return (FAILURE);
	}
		
	if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars(((jstring)new_java_string), NULL)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringReplace2(). Error doing GetStringUTFChars().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		p_jni_env->DeleteLocalRef(new_java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_3,
										 (p_jni_env->GetStringUTFChars(java_string_3, NULL)));
		p_jni_env->DeleteLocalRef(java_string_3);
		p_jni_env->DeleteLocalRef(new_java_string);
		return (FAILURE);
	}

#ifdef DEBUG
	printf("scapa_helper: JavaStringReplace2(). p_new_chars[%s].\n",		   
		   p_new_chars);
#endif

	if((strlen((char*)p_new_chars)+1) > original_size)
	{
		printf("scapa_helper: JavaStringReplace2(). *****WARNING***** Required string size [%u]. Target string size [%u]. Assuming it is a Scapa string parameter large enough to store required string.\n",
			   (strlen((char*)p_new_chars)+1),
			   original_size);
		SE_Printf(p_engine,
				  "[warning]scapa_helper: JavaStringReplace2(). *****WARNING***** Required string size [%u]. Target string size [%u]. Assuming it is a Scapa string parameter large enough to store required string.",
				  (strlen((char*)p_new_chars)+1),
				  original_size);

		/*printf("scapa_helper: JavaStringReplace2(). Error. Required string size [%u]. Cannot store in string size [%u].\n",
			   (strlen((char*)p_new_chars)+1),
			   original_size);
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringReplace2(). Error. Required string size [%u]. Cannot store in string size [%u].",
				  (strlen((char*)p_new_chars)+1),
				  original_size);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_string,
										 (p_jni_env->GetStringUTFChars(java_string, NULL)));
		p_jni_env->DeleteLocalRef(java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_2,
										 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
		p_jni_env->DeleteLocalRef(java_string_2);
		p_jni_env->DeleteLocalRef(new_java_string);
		p_jni_env->ReleaseStringUTFChars(java_string_3,
										 (p_jni_env->GetStringUTFChars(java_string_3, NULL)));
		p_jni_env->DeleteLocalRef(java_string_3);
		p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
										 ((char*)p_new_chars));
		p_jni_env->DeleteLocalRef(new_java_string);
		return (NEW_STRING_TOO_SMALL);*/
	}

	memset(p_buffy,
		   '\0',
		   original_size);
	memcpy(p_buffy,
		   p_new_chars, 
		   strlen((char*)p_new_chars));

	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_string,
									 (p_jni_env->GetStringUTFChars(java_string, NULL)));
	p_jni_env->DeleteLocalRef(java_string);	
	p_jni_env->ReleaseStringUTFChars(java_string_2,
									 (p_jni_env->GetStringUTFChars(java_string_2, NULL)));
	p_jni_env->DeleteLocalRef(java_string_2);
	p_jni_env->ReleaseStringUTFChars(java_string_3,
									 (p_jni_env->GetStringUTFChars(java_string_3, NULL)));
	p_jni_env->DeleteLocalRef(java_string_3);
	p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
									 ((char*)p_new_chars));
	p_jni_env->DeleteLocalRef(new_java_string);
	return (SUCCESS);
}

BOOL GC(void*	p_engine,
		JNIEnv* p_jni_env)
{
	jclass			java_lang_system_class = NULL;
	jmethodID		method_id = NULL;

#ifdef DEBUG
	printf("scapa_helper: GC().\n");
#endif

	if((java_lang_system_class = p_jni_env->FindClass("java/lang/System")) == NULL)
	{
		char* p_err_msg = "scapa_helper: GC(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: GC(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(java_lang_system_class, "gc", "()V")) == NULL)
	{
		char* p_err_msg = "scapa_helper: GC(). Error doing GetStaticMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(java_lang_system_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: GC(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(java_lang_system_class);
		return (FAILURE);
	}

	p_jni_env->CallStaticVoidMethod(java_lang_system_class, method_id);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: GC(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(java_lang_system_class);
		return (FAILURE);
	}

	p_jni_env->DeleteLocalRef(java_lang_system_class);
	return (SUCCESS);
}

BOOL LoadJVM(void*	p_engine)
{
	JNIEnv*				p_jni_env = NULL;
	JavaVMInitArgs		vm_args;	
	const int			options_num = 2;		
	JavaVMOption		options[options_num];
	const int			full_cp_size = 256;
	char				p_full_cp[full_cp_size];
	const int			full_jvm_path_size = 256;
	char				p_full_jvm_path[full_jvm_path_size];
	const int			short_cp_size = 256;
	char				p_short_cp[short_cp_size];
	const int			short_jre_size = 256;
	char				p_jre[short_jre_size];
	char*				p_jre_envar = "SCAPA_JRE_7_HOME";
	char*				p_start_str = "-Djava.class.path=";
	char*				p_scapa_jar = "\\runtime\\scapa_helper.jar";
	char*				p_jvm_str = "\\bin\\client\\jvm.dll";

#ifdef DEBUG
	printf("scapa_helper: LoadJVM().\n");
#endif			
		
	if(m_jvm_loaded == TRUE)
	{		
		return (SUCCESS);
	}				

	EnterCriticalSection(&m_critical_1);

	memset(p_full_cp,
		   '\0',
		   full_cp_size);	
	memset(p_full_jvm_path,
		   '\0',
		   full_jvm_path_size);
	memset(p_short_cp,
		   '\0',
		   short_cp_size);
	memset(p_jre,
		'\0',
		short_jre_size);

	if(_getcwd(p_short_cp, short_cp_size) == NULL)
	{
		char* p_err_msg = "scapa_helper: LoadJVM(). Error on _getcwd().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}

	if (!GetEnvironmentVariable(p_jre_envar, p_jre, short_jre_size))
	{
		char p_err_msg[128];
		sprintf(p_err_msg, "scapa_helper: LoadJVM(). Error on GetEnvironmentVariable(%s).", p_jre_envar);
		printf("%s\n",
			p_err_msg);
		SE_Printf(p_engine,
			"%s",
			p_err_msg);
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}

	//strcat(p_full_jvm_path, p_short_cp);
	strcat(p_full_jvm_path, p_jre);
	strcat(p_full_jvm_path, p_jvm_str);

#ifdef DEBUG
	printf("scapa_helper: LoadJVM(). p_full_jvm_path[%s].\n",
		   p_full_jvm_path);
#endif	

	if((m_jvm_lib = LoadLibrary(p_full_jvm_path)) == NULL)
	{
		char* p_err_msg = (char*)malloc(strlen(p_full_jvm_path) + 64);
		sprintf(p_err_msg, "scapa_helper: LoadJVM(). Error doing LoadLibrary(%s).", p_full_jvm_path);
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		LeaveCriticalSection(&m_critical_1);	
		free(p_err_msg);
		return (FAILURE);
	}

	if((*((void **)&m_pf_create_jvm) = GetProcAddress(m_jvm_lib, "JNI_CreateJavaVM")) == NULL)
	{
		char* p_err_msg = "scapa_helper: LoadJVM(). Error doing GetProcAddress(JNI_CreateJavaVM).";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}

	strcat(p_full_cp,
		   p_start_str);
	strcat(p_full_cp,
		   p_short_cp);
	strcat(p_full_cp,
		   p_scapa_jar);

#ifdef DEBUG
	printf("scapa_helper: LoadJVM(). p_full_cp[%s].\n",
		   p_full_cp);
#endif

	options[0].optionString = p_full_cp;
	options[1].optionString = "-Xmx256m";

	vm_args.ignoreUnrecognized = JNI_TRUE;
	vm_args.version = JNI_VERSION_1_4;

	vm_args.options = options;
	vm_args.nOptions = options_num;

	if(((*m_pf_create_jvm)(&m_p_jvm, (void**)&p_jni_env, &vm_args )) < 0)
	{
		char* p_err_msg = "scapa_helper: LoadJVM(). Error doing JNI_CreateJavaVM().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		LeaveCriticalSection(&m_critical_1);
		return (FAILURE);
	}	

	m_jvm_loaded = TRUE;
	LeaveCriticalSection(&m_critical_1);

	return (SUCCESS);
}

BOOL JavaStringParse3(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  const signed char*	p_search,
					  const signed char*	p_reg_exp,
					  const long			group,
					  const long			occurrence,
					  const long			case_insensitive,
					  const signed int		args_count,
					  signed char**			pp_args,
					  const signed int*		p_sizes)
{
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_search_string = NULL;
	jstring			java_reg_exp_string = NULL;	
	jobject			new_java_string_array = NULL;	
	jsize			array_length = 0;
	long			a = 0;
	jbyte*			p_new_chars = NULL;	
	long			xxx = 0;

#ifdef DEBUG
	printf("scapa_helper: JavaStringParse3().\n");
#endif

	if(occurrence < 0)
	{
		printf("scapa_helper: JavaStringParse3(). Error. Occurrence is [%d]. Must be greater than 0.\n",
			   occurrence);
		SE_Printf(p_engine,
			   "scapa_helper: JavaStringParse3(). Error. Occurrence is [%d]. Must be greater than 0.",
			   occurrence);
		return (FAILURE);
	}

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "parseString2", "(Ljava/lang/String;Ljava/lang/String;II)[Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

////////////////////
	if((java_search_string = p_jni_env->NewStringUTF((char*)p_search)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_reg_exp_string = p_jni_env->NewStringUTF((char*)p_reg_exp)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		return (FAILURE);
	}	

	new_java_string_array = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
															  method_id,
															  java_search_string,
															  java_reg_exp_string,
															  group,
															  case_insensitive);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaStringParse3(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_reg_exp_string);		
		return (FAILURE);
	}
	
	array_length = p_jni_env->GetArrayLength((jarray)new_java_string_array);
	
	if(array_length == 0)
	{		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_reg_exp_string);		
		p_jni_env->DeleteLocalRef(new_java_string_array);
		return (SUCCESS);
	}

	if(occurrence > array_length)
	{
		printf("scapa_helper: JavaStringParse3(). Error. Cannot get occurrence [%ld] because matched only [%ld].\n",
			   occurrence,
			   array_length);
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringParse3(). Error. Cannot get occurrence [%ld] because matched only [%ld].",
				  occurrence,
				  array_length);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_reg_exp_string);		
		p_jni_env->DeleteLocalRef(new_java_string_array);
		return (FAILURE);
	}

	if((args_count-5) < array_length)
	{
		printf("scapa_helper: JavaStringParse3(). Error. Matched [%ld] but only [%d] string parameters passed into String.parseString().\n",
			   array_length,
			   (args_count-5));
		SE_Printf(p_engine,
				  "scapa_helper: JavaStringParse3(). Error. Matched [%ld] but only [%d] string parameters passed into String.parseString().",
				  array_length,
				  (args_count-5));
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_search_string,
										 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
		p_jni_env->DeleteLocalRef(java_search_string);
		p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
										 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
		p_jni_env->DeleteLocalRef(java_reg_exp_string);		
		p_jni_env->DeleteLocalRef(new_java_string_array);
		return (NEW_STRING_ARRAY_TOO_SMALL);
	}

	if(occurrence > 0)
	{
		xxx = occurrence;
		a = occurrence-1;
	}
	else
	{
		xxx = array_length;
		a = 0;
	}

	for(; a<xxx; a++)
	{
		jobject array_element = NULL;
		array_element = p_jni_env->GetObjectArrayElement((jobjectArray)new_java_string_array,
														 a);

		if(JavaExceptionCheck(p_jni_env) == FAILURE)
		{
			char* p_err_msg = "scapa_helper: JavaStringParse3(). Error.";
			printf("%s\n",
				   p_err_msg);
			SE_Printf(p_engine,
					  "%s",
					  p_err_msg);
			p_jni_env->DeleteLocalRef(scapa_helper_class);
			p_jni_env->ReleaseStringUTFChars(java_search_string,
											 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
			p_jni_env->DeleteLocalRef(java_search_string);
			p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_reg_exp_string);			
			p_jni_env->DeleteLocalRef(new_java_string_array);
			return (FAILURE);
		}

		if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars((jstring)array_element, NULL)) == NULL)
		{
			char* p_err_msg = "scapa_helper: JavaStringParse3(). Error doing GetStringUTFChars().";
			printf("%s\n",
				   p_err_msg);
			SE_Printf(p_engine,
					  "%s",
					  p_err_msg);			
			p_jni_env->DeleteLocalRef(scapa_helper_class);
			p_jni_env->ReleaseStringUTFChars(java_search_string,
											 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
			p_jni_env->DeleteLocalRef(java_search_string);
			p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_reg_exp_string);			
			p_jni_env->DeleteLocalRef(new_java_string_array);			
			p_jni_env->DeleteLocalRef(array_element);
			return (FAILURE);
		}
		
		if((strlen((char*)p_new_chars)+1) > ((unsigned int)p_sizes[a]))
		{
			printf("scapa_helper: JavaStringParse3(). Error. Required string size [%u]. Cannot store in string size [%d].\n",
				   (strlen((char*)p_new_chars)+1),
				   p_sizes[a]);
			SE_Printf(p_engine,
					  "scapa_helper: JavaStringParse3(). Error. Required string size [%u]. Cannot store in string size [%d].",
					  (strlen((char*)p_new_chars)+1),
					  p_sizes[a]);
			p_jni_env->DeleteLocalRef(scapa_helper_class);
			p_jni_env->ReleaseStringUTFChars(java_search_string,
											 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
			p_jni_env->DeleteLocalRef(java_search_string);
			p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
											 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
			p_jni_env->DeleteLocalRef(java_reg_exp_string);			
			p_jni_env->DeleteLocalRef(new_java_string_array);
			p_jni_env->ReleaseStringUTFChars((jstring)array_element,
										 (char*)p_new_chars);
			p_jni_env->DeleteLocalRef(array_element);
			return (NEW_STRING_TOO_SMALL);
		}
				
		memset(pp_args[a],
			   '\0',
			   p_sizes[a]);
		memcpy(pp_args[a],
			   p_new_chars,
			   strlen((char*)p_new_chars));

		p_jni_env->ReleaseStringUTFChars((jstring)array_element,
										 (char*)p_new_chars);
		p_jni_env->DeleteLocalRef(array_element);
	}
////////////////////

////////////////////
////////////////////
	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_search_string,
									 (p_jni_env->GetStringUTFChars(java_search_string, NULL)));
	p_jni_env->DeleteLocalRef(java_search_string);
	p_jni_env->ReleaseStringUTFChars(java_reg_exp_string,
									 (p_jni_env->GetStringUTFChars(java_reg_exp_string, NULL)));
	p_jni_env->DeleteLocalRef(java_reg_exp_string);	
	p_jni_env->DeleteLocalRef(new_java_string_array);
////////////////////
////////////////////

	return (SUCCESS);
}


BOOL Javagunzip(void*					p_engine,
				JNIEnv*					p_jni_env,
				const signed char*		p_u1,
				const int				used,
				char*					p_rtn,
				const int				size)
{
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jbyteArray		java_u1_array = NULL;
	jobject			new_java_string = NULL;
	jbyte*			p_new_chars = NULL;

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "gunzip", "([B)Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_u1_array = p_jni_env->NewByteArray(used)) == NULL)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error doing NewByteArray().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	} 

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

    p_jni_env->SetByteArrayRegion(java_u1_array, 0, used, p_u1);        
    

	new_java_string = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
											   method_id,
											   java_u1_array);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->DeleteLocalRef(java_u1_array);
		return (FAILURE);
	}

	if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars(((jstring)new_java_string), NULL)) == NULL)
	{
		char* p_err_msg = "scapa_helper: Javagunzip(). Error doing GetStringUTFChars().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->DeleteLocalRef(java_u1_array);
		p_jni_env->DeleteLocalRef(new_java_string);
		return (FAILURE);
	}

	if((strlen((char*)p_new_chars)+1) > (unsigned int)size)
	{
		/*
		printf("scapa_helper: Javagunzip(). Error. Required string size [%u]. Cannot store in string size [%u].\n",
			   (strlen((char*)p_new_chars)+1),
			   size);
		SE_Printf(p_engine,
				  "scapa_helper: Javagunzip(). Error. Required string size [%u]. Cannot store in string size [%u].",
				  (strlen((char*)p_new_chars)+1),
				  size);
		*/
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->DeleteLocalRef(java_u1_array);
		p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
										((char*)p_new_chars));
		p_jni_env->DeleteLocalRef(new_java_string);

		return (NEW_STRING_TOO_SMALL);
	}

	memset(p_rtn,
		   '\0',
		   size);
	memcpy(p_rtn,
		   p_new_chars,
		   strlen((char*)p_new_chars));

	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->DeleteLocalRef(java_u1_array);
	p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
									((char*)p_new_chars));
	p_jni_env->DeleteLocalRef(new_java_string);

	return (SUCCESS);
}

BOOL JavaCompareURLs(void*					p_engine,
					 JNIEnv*				p_jni_env,
					 const signed char*		p_u1,
					 const signed char*		p_u2)
{
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_u1_string = NULL;
	jstring			java_u2_string = NULL;
	jboolean		match = 0;

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "compareURLs", "(Ljava/lang/String;Ljava/lang/String;)Z")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_u1_string = p_jni_env->NewStringUTF((char*)p_u1)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_u2_string = p_jni_env->NewStringUTF((char*)p_u2)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		return (FAILURE);
	}

	match = p_jni_env->CallStaticBooleanMethod(scapa_helper_class,
											   method_id,
											   java_u1_string,
											   java_u2_string);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaCompareURLs(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		p_jni_env->ReleaseStringUTFChars(java_u2_string,
										 (p_jni_env->GetStringUTFChars(java_u2_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u2_string);
		return (FAILURE);
	}

	if(match != 0)
	{
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		p_jni_env->ReleaseStringUTFChars(java_u2_string,
										 (p_jni_env->GetStringUTFChars(java_u2_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u2_string);
		return (TRUE);
	}

	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_u1_string,
									 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
	p_jni_env->DeleteLocalRef(java_u1_string);
	p_jni_env->ReleaseStringUTFChars(java_u2_string,
									 (p_jni_env->GetStringUTFChars(java_u2_string, NULL)));
	p_jni_env->DeleteLocalRef(java_u2_string);
	return (SUCCESS);
}

BOOL JavaGetHost(void*					p_engine,
				 JNIEnv*				p_jni_env,
				 const signed char*		p_u1,
				 signed char*			p_u2,
				 const signed int		size)
{
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_u1_string = NULL;
	jobject			new_java_string = NULL;
	jbyte*			p_new_chars = NULL;

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "getHost", "(Ljava/lang/String;)Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_u1_string = p_jni_env->NewStringUTF((char*)p_u1)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	new_java_string = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
														method_id,
														java_u1_string);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		return (FAILURE);
	}

	if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars(((jstring)new_java_string), NULL)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetHost(). Error doing GetStringUTFChars().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		p_jni_env->DeleteLocalRef(new_java_string);
		return (FAILURE);
	}
	
	{
		unsigned int size_new_chars = -1;

		if((size_new_chars=(strlen((char*)p_new_chars)+1)) > 0)
		{
			if(size_new_chars > ((unsigned int)size))
			{
				printf("scapa_helper: JavaGetHost(). Error. Required string size [%u]. Cannot store in string size [%d].\n",
					   size_new_chars,
					   size);
				SE_Printf(p_engine,
						  "scapa_helper: JavaGetHost(). Error. Required string size [%u]. Cannot store in string size [%d].",
						  size_new_chars,
						  size);
				p_jni_env->DeleteLocalRef(scapa_helper_class);
				p_jni_env->ReleaseStringUTFChars(java_u1_string,
												 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
				p_jni_env->DeleteLocalRef(java_u1_string);
				p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
												 ((char*)p_new_chars));
				p_jni_env->DeleteLocalRef(new_java_string);		
				return (NEW_STRING_TOO_SMALL);
			}
			
			memset(p_u2,
				   '\0',
				   size);
			memcpy(p_u2,
				   p_new_chars,
				   strlen((char*)p_new_chars));			
		}
	}

	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_u1_string,
									 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
	p_jni_env->DeleteLocalRef(java_u1_string);
	p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
									 ((char*)p_new_chars));
	p_jni_env->DeleteLocalRef(new_java_string);
	return (SUCCESS);
}

BOOL JavaGetPort(void*					p_engine,
				 JNIEnv*				p_jni_env,
				 const signed char*		p_u1,
				 signed char*			p_u2,
				 const signed int		size)
{
	jclass			scapa_helper_class = NULL;
	jmethodID		method_id = NULL;
	jstring			java_u1_string = NULL;
	jobject			new_java_string = NULL;
	jbyte*			p_new_chars = NULL;

	if((scapa_helper_class = p_jni_env->FindClass("com/scapatech/helper/ScapaHelper")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error doing FindClass().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		return (FAILURE);
	}

	if((method_id = p_jni_env->GetStaticMethodID(scapa_helper_class, "getPort", "(Ljava/lang/String;)Ljava/lang/String;")) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error doing GetMethodID().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	if((java_u1_string = p_jni_env->NewStringUTF((char*)p_u1)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error doing NewStringUTF().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);		
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}
	
	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		return (FAILURE);
	}

	new_java_string = p_jni_env->CallStaticObjectMethod(scapa_helper_class,
														method_id,
														java_u1_string);

	if(JavaExceptionCheck(p_jni_env) == FAILURE)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error.";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		return (FAILURE);
	}

	if((p_new_chars = (jbyte*)p_jni_env->GetStringUTFChars(((jstring)new_java_string), NULL)) == NULL)
	{
		char* p_err_msg = "scapa_helper: JavaGetPort(). Error doing GetStringUTFChars().";
		printf("%s\n",
			   p_err_msg);
		SE_Printf(p_engine,
				  "%s",
				  p_err_msg);
		p_jni_env->DeleteLocalRef(scapa_helper_class);
		p_jni_env->ReleaseStringUTFChars(java_u1_string,
										 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
		p_jni_env->DeleteLocalRef(java_u1_string);
		p_jni_env->DeleteLocalRef(new_java_string);
		return (FAILURE);
	}
	
	{
		unsigned int size_new_chars = -1;

		if((size_new_chars=(strlen((char*)p_new_chars)+1)) > 0)
		{
			if(size_new_chars > ((unsigned int)size))
			{
				printf("scapa_helper: JavaGetPort(). Error. Required string size [%u]. Cannot store in string size [%d].\n",
					   size_new_chars,
					   size);
				SE_Printf(p_engine,
						  "scapa_helper: JavaGetPort(). Error. Required string size [%u]. Cannot store in string size [%d].",
						  size_new_chars,
						  size);
				p_jni_env->DeleteLocalRef(scapa_helper_class);
				p_jni_env->ReleaseStringUTFChars(java_u1_string,
												 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
				p_jni_env->DeleteLocalRef(java_u1_string);
				p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
												 ((char*)p_new_chars));
				p_jni_env->DeleteLocalRef(new_java_string);		
				return (NEW_STRING_TOO_SMALL);
			}
			
			memset(p_u2,
				   '\0',
				   size);
			memcpy(p_u2,
				   p_new_chars,
				   strlen((char*)p_new_chars));			
		}
	}

	p_jni_env->DeleteLocalRef(scapa_helper_class);
	p_jni_env->ReleaseStringUTFChars(java_u1_string,
									 (p_jni_env->GetStringUTFChars(java_u1_string, NULL)));
	p_jni_env->DeleteLocalRef(java_u1_string);
	p_jni_env->ReleaseStringUTFChars(((jstring)new_java_string),
									 ((char*)p_new_chars));
	p_jni_env->DeleteLocalRef(new_java_string);
	return (SUCCESS);
}