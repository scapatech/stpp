#include "message.hpp"
#include "stdio.h"

static WORD cipherC1 = 52845;
static WORD cipherC2 = 22719;

Message::Message(void)
{
	szMsg.data = NULL;
	szMsg.szMsgInfo.type = 0;
	szMsg.szMsgInfo.length = 0;
	szMsg.szMsgInfo.available = 0;
	szMsg.szMsgInfo.checksum = 0;
}

Message::~Message(void)
{
	if(szMsg.data)
	{
		free(szMsg.data);
		szMsg.data = NULL;
	}
}

void Message::FreeData(void)
{
	if (szMsg.data)
	{
		free(szMsg.data);
		szMsg.data = NULL;
	}
}

int Message::GetInfo(SZMsgInfo *pSzMsgInfo)
{
	memcpy(pSzMsgInfo, &szMsg.szMsgInfo, sizeof(SZMsgInfo));

	return MESSAGE_SUCCESS;		
}

BYTE *Message::GetData(void)
{
	return szMsg.data;
}

int Message::AddPacket(BYTE *packet, int s)
{
	if(szMsg.szMsgInfo.available == 0)
	{
		BYTE* tmp = NULL;

		if((tmp = (BYTE*)realloc(szMsg.data, DEFAULT_MESSAGE_SIZE)) != NULL)
		{
			szMsg.data = tmp;
			szMsg.szMsgInfo.available = DEFAULT_MESSAGE_SIZE;
		}
		else
		{
			szMsg.data = NULL;
			szMsg.szMsgInfo.available = 0;

			return MESSAGE_ERROR;
		}
	}

	while((s + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available)
		if(Reallocate() != MESSAGE_SUCCESS)
			return MESSAGE_ERROR;

	memcpy(&szMsg.data[szMsg.szMsgInfo.length], packet, s);
	
	szMsg.szMsgInfo.length += s;

	return MESSAGE_SUCCESS;
}

int Message::CalculateCheckSum()
{
	int i = 0;
	BYTE cipher;
	WORD root = 55665;
	int sum = 0;

	for (i=0; i<szMsg.szMsgInfo.length; i++)
	{
		cipher = (szMsg.data[i] ^ (root >> 8));

		root = (cipher + root) * cipherC1 + cipherC2;

		sum += cipher;
	}
	
	return sum;
}

int Message::SetCheckSum(int checksum)
{
	szMsg.szMsgInfo.checksum = checksum;

	return MESSAGE_SUCCESS;
}

int Message::GetCheckSum()
{
	return szMsg.szMsgInfo.checksum;
}

int Message::CheckCheckSum()
{
	return szMsg.szMsgInfo.checksum == CalculateCheckSum() ? MESSAGE_SUCCESS : MESSAGE_ERROR;
}

int Message::Pack(char *format, ...)
{	
	int ret = MESSAGE_ERROR;

	va_list ap;
	va_start(ap, format);
	ret = PackList(format, ap);
	va_end(ap);

	return ret;
}

int Message::PackList(char *format, va_list marker)
{		
	int i;

	BYTE* tmp = NULL;

	if((tmp = (BYTE*)realloc(szMsg.data, DEFAULT_MESSAGE_SIZE)) == NULL)
	{
		szMsg.data = NULL;
		szMsg.szMsgInfo.available = 0;

		return MESSAGE_ERROR;
	}

	szMsg.data = tmp;
	szMsg.szMsgInfo.available = DEFAULT_MESSAGE_SIZE;

	for (i = 0; format[i]; i++)
	{
		switch (format[i])
		{
			case 'S':
			{
				signed short val = va_arg(marker, signed short);

				while(((short)sizeof(val) + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available)
				{
					if(Reallocate() != MESSAGE_SUCCESS)
					{
						return MESSAGE_ERROR;
					}
				}

				if(PackShort(szMsg.data, val, &szMsg.szMsgInfo.length) != MESSAGE_SUCCESS)
				{
					return MESSAGE_ERROR;
				}

				break;
			}

			case 'I':
			{
				signed int val = va_arg(marker, signed int);

				while(((int)sizeof(val) + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available)
				{
					if(Reallocate() != MESSAGE_SUCCESS)
					{
						return MESSAGE_ERROR;
					}
				}

				if(PackInt(szMsg.data, val, &szMsg.szMsgInfo.length) != MESSAGE_SUCCESS)
				{
					return MESSAGE_ERROR;
				}

				break;
			}
			
			case 'Z':
			case 'X':
			{
				char *val = va_arg(marker, char *);

				while(((int)strlen(val) + szMsg.szMsgInfo.length + 1) > szMsg.szMsgInfo.available)
				{
					if(Reallocate() != MESSAGE_SUCCESS)
					{
						return MESSAGE_ERROR;
					}
				}

				if(PackString(szMsg.data, val, &szMsg.szMsgInfo.length) != MESSAGE_SUCCESS)
				{
					return MESSAGE_ERROR;
				}

				break;
			}

			case 'B':
			{
				int size = va_arg(marker, int);
				unsigned char *val = va_arg(marker, unsigned char *);

				while (((int)sizeof(size) + size + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available)
				{
					if (Reallocate() != MESSAGE_SUCCESS)
					{
						return MESSAGE_ERROR;
					}
				}

				if (PackBytes(szMsg.data, size, val, &szMsg.szMsgInfo.length) != MESSAGE_SUCCESS)
				{
					return MESSAGE_ERROR;
				}

				break;
			}

			default:
			{
				return MESSAGE_ERROR;
			}
		}
	}

	return MESSAGE_SUCCESS;
}


int Message::Unpack(char *format, ...)
{		
	int ret = MESSAGE_ERROR;

	va_list ap;
	va_start(ap, format);
	ret = UnpackList(format, ap);
	va_end(ap);

	return ret;
}

int Message::UnpackList(char *format, va_list marker)
{		
	int offset;
	int i;

	offset = 0;

	for (i = 0; format[i]; i++)
	{
		switch (format[i])
		{
			case 'Z':
			case 'X':
			{
				char *val = va_arg(marker, char *);
				UnpackString(szMsg.data, val, &offset);
				break;
			}
			case 'B':
			{
				int *size = va_arg(marker, int*);
				unsigned char *val = va_arg(marker, unsigned char *);
				UnpackInt(szMsg.data, size, &offset);
				UnpackBytes(szMsg.data, *size, val, &offset);
				break;
			}
			case 'S':
			{
				signed short * val = va_arg(marker, signed short *);
				UnpackShort(szMsg.data, val, &offset);
				break;
			}
			case 'I':
			{
				signed int * val = va_arg(marker, signed int *);
				UnpackInt(szMsg.data, val, &offset);
				break;
			}

			default:
			{
				return MESSAGE_ERROR;
			}
		}
	}

	return MESSAGE_SUCCESS;
}

int Message::SetType(short type)
{
	if (!(type < METAFRAME_AGENT_RS_BEGIN || type > BBEXTERN_NULL))	// Check its a valid message type
	{
		szMsg.szMsgInfo.type = type;

		return MESSAGE_SUCCESS;
	}
	else
		return MESSAGE_ERROR;
}

short Message::GetType(void)
{
	return szMsg.szMsgInfo.type;
}

int Message::GetLength(void)
{
	return szMsg.szMsgInfo.length;
}

/* private fns */

int Message::PackString(BYTE data[], char *s, int *offset)
{
	int size = strlen(s) + 1;
	memcpy(&data[*offset], (BYTE*)s, size);
	*offset += size;

	return MESSAGE_SUCCESS;
}

int Message::PackBytes(BYTE data[], int size, unsigned char *s, int *offset)
{
	memcpy(&data[*offset], (BYTE*)&size, sizeof(size));
	*offset += sizeof(size);

	memcpy(&data[*offset], (BYTE*)s, size);
	*offset += size;

	return MESSAGE_SUCCESS;
}

int Message::PackShort(BYTE data[], short s, int *offset)
{	
	memcpy(&data[*offset], (BYTE*)&s, sizeof(s));
	*offset += sizeof(s);

	return MESSAGE_SUCCESS;
}

int Message::PackInt(BYTE data[], int i, int *offset)
{	
	memcpy(&data[*offset], (BYTE*)&i, sizeof(i));
	*offset += sizeof(i);

	return MESSAGE_SUCCESS;
}

int Message::UnpackString(BYTE data[], char *s, int *offset)
{
	int size = strlen((const char *)&data[*offset]) + 1;
	memcpy((BYTE*)s, &data[*offset], size);
	*offset += size;
	
	return MESSAGE_SUCCESS;
}

int Message::UnpackBytes(BYTE data[], int size, unsigned char *s, int *offset)
{
	//memcpy(size, &data[*offset], sizeof(size));
	//*offset += sizeof(int);

	memcpy((BYTE*)s, &data[*offset], size);
	*offset += size;

	return MESSAGE_SUCCESS;
}

int Message::UnpackShort(BYTE data[], short *s, int *offset)
{
	memcpy(s, &data[*offset], sizeof(short));
	*offset += sizeof(short);

	return MESSAGE_SUCCESS;
}

int Message::UnpackInt(BYTE data[], int *i, int *offset)
{
	memcpy(i, &data[*offset], sizeof(i));
	*offset += sizeof(int);

	return MESSAGE_SUCCESS;
}

int Message::Reallocate(void)
{
	int result = MESSAGE_ERROR;
	BYTE* tmp = NULL;
	
	if((tmp = (BYTE*)realloc(szMsg.data, szMsg.szMsgInfo.available*2)) != NULL)
	{
		szMsg.data = tmp;
		szMsg.szMsgInfo.available *= 2;
		
		result = MESSAGE_SUCCESS;
	}
	else
	{
		szMsg.data = NULL;
		szMsg.szMsgInfo.available = 0;
	}
	
	return result;
}

int Message::UnpackMessage(void* se, Logger *logger, LoggerUser *logData, char *callingMethod, int type, char* fmt,...)
{
	int sts = MESSAGE_ERROR;

	if (GetType() == type)
	{
		sts = MESSAGE_SUCCESS;

		if (fmt && strlen(fmt))
		{
			int i = 0;
			int offset = 0;
			va_list list;
			
			va_start(list, fmt);
			sts = UnpackList2(se, logger, logData, callingMethod, fmt, list);
			va_end(list);
		}
	}
	else
		Message::LogUnexpectedMessageType(logger, logData, callingMethod, GetType(), type);

	return sts;
}

int getMsgTypeStarredIndex(short msgType)
{
	return msgType == METAFRAME_CLIENT_RS_DECRYPT || msgType == METAFRAME_CLIENT_RS_DECRYPT_LOCALSTRING || msgType == BBEXTERN_RS_DECRYPT || msgType == BBEXTERN_RS_GETLOCALSTRING_DECRYPTED ? 0 : -1;
}

int Message::UnpackList2(void* se, Logger *logger, LoggerUser *logData, char *callingMethod, char *format, va_list list)
{		
	int sts = MESSAGE_SUCCESS;
	int offset = 0;
	int i = 0;
	int starredIndex = -1;
	char *methodDesc = NULL;
	short msgType;
	char typeName[64];
	char* payloadDesc = (char*)malloc(sizeof(char));
	int payloadDescLen = 0;
	BOOL logPayload = logData->logLevel >= LOG_VERBOSE;

	msgType = GetType();

	Message::GetMessageTypeName(msgType, typeName);
	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(typeName) + strlen(format) + 32));
	sprintf(methodDesc, "%s::UnpackMsg(%s, Format:'%s')\0", callingMethod, typeName, format);

	sprintf(payloadDesc, "\0");

	starredIndex = getMsgTypeStarredIndex(msgType);

	for (i=0; format[i] && sts == MESSAGE_SUCCESS; i++)
	{
		if (logPayload && payloadDescLen) // Cannot be first element, so append a comma and space
		{
			payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 3));
			sprintf(payloadDesc + (sizeof(char) * payloadDescLen), ", \0");
			payloadDescLen += 2;
		}
		
		switch (format[i])
		{
			case 'Z':
			case 'X':
			{
				char **arg = va_arg(list, char**);
				
				if ((*arg = (char *)realloc(*arg, sizeof(char) * (GetLength() + 1))) != NULL)
				{
					memset(*arg, '\0', GetLength() + 1);
					UnpackString(GetData(), *arg, &offset);

					if (logPayload)
					{
						const int maxLen = 255;
						int len = strlen(*arg);

						if (len > maxLen)
						{
							char postfix [] = "...(truncated)\0";
							char *truncatedVal = (char*)malloc(sizeof(char) * (maxLen + 1));

							if (i == starredIndex || format[i] == 'X')
								memset(truncatedVal, '*', maxLen - strlen(postfix));
							else
								memcpy(truncatedVal, *arg, maxLen - strlen(postfix));

							sprintf(truncatedVal + (sizeof(char) * (maxLen - strlen(postfix))), postfix);

							payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + maxLen + 3));
							sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "\"%s\"\0", truncatedVal);
							payloadDescLen += (maxLen + 2);

							free(truncatedVal);
						}
						else
						{
							payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + len + 3));
							if (i == starredIndex || format[i] == 'X')
							{
								char* stars = (char*)malloc(len + 1);
								memset(stars, '*', len);
								memset(stars + len, 0, 1);
								sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "\"%s\"\0", stars);
								free(stars);
							}
							else
								sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "\"%s\"\0", *arg);

							payloadDescLen += (len + 2);
						}
					}
				}
				else
				{
					logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. System.realloc() failed.");
					sts = MESSAGE_ERROR;
				}
				break;
			}
			case 'B':
			{
				int* size = va_arg(list, int*);
				unsigned char** arg = va_arg(list, unsigned char**);

				UnpackInt(GetData(), size, &offset);

				if ((*arg = (unsigned char *)realloc(*arg, sizeof(unsigned char) * (*size))) != NULL)
				{
					memset(*arg, 0, *size);

					//logger->Log(se, LOG_WARNING, 0, methodDesc, logData, "Unpacking %d bytes...", *size);
					UnpackBytes(GetData(), *size, *arg, &offset);
					//logger->Log(se, LOG_WARNING, 0, methodDesc, logData, "Unpacked %d bytes!", *size);

					if (logPayload)
					{
						payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 30));
						sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "%d bytes\0", *size);
						payloadDescLen = strlen(payloadDesc);
					}
				}
				else
				{
					logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. System.realloc() failed.");
					sts = MESSAGE_ERROR;
				}
				break;
			}
			case 'S':
			{
				signed short *arg = va_arg(list, signed short *);
				
				UnpackShort(GetData(), arg, &offset);

				if (logPayload)
				{
					payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 10));
					sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "%d\0", *arg);
					payloadDescLen = strlen(payloadDesc);
				}

				break;
			}
			case 'I':
			{
				signed int *arg = va_arg(list, signed int *);
				
				UnpackInt(GetData(), arg, &offset);

				if (logPayload)
				{
					payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 20));
					sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "%d\0", *arg);
					payloadDescLen = strlen(payloadDesc);
				}

				break;
			}

			default:
			{
				logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed. Failed to unpack Message. Unrecognised data type identifier:[%c] in message data format string:[%s]\0", format[i], format);
				sts = MESSAGE_ERROR;
			}
		}
	}

	if (logPayload && sts == MESSAGE_SUCCESS)
		logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Content:[%s]", (strlen(payloadDesc)?payloadDesc:"none"));
	
	free(payloadDesc);
	free(methodDesc);

	return sts;
}

int Message::PackMessage(void* se, Logger *logger, LoggerUser *logData, char *callingMethod, int msgType, char *format, va_list list)
{		
	int sts = MESSAGE_SUCCESS;
	char *methodDesc = NULL;
	char typeName[64];
	int starredIndex = -1;

	Message::GetMessageTypeName(msgType, typeName);
	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(typeName) + strlen(format) + 32));
	sprintf(methodDesc, "%s::PackMsg(%s, Format:'%s')\0", callingMethod, typeName, format);

	starredIndex = getMsgTypeStarredIndex(msgType);

	if ((sts = SetType(msgType)) == MESSAGE_SUCCESS)
	{
		if (strcmp(format, ""))
		{
			if ((szMsg.data = (BYTE*)realloc(szMsg.data, DEFAULT_MESSAGE_SIZE)))
			{
				int i;
				char* payloadDesc = (char*)malloc(sizeof(char));
				int payloadDescLen = 0;
				BOOL logPayload = logData->logLevel >= LOG_VERBOSE;

				//szMsg.data = tmp;
				szMsg.szMsgInfo.available = DEFAULT_MESSAGE_SIZE;

				sprintf(payloadDesc, "\0");

				for (i = 0; format[i] && sts == MESSAGE_SUCCESS; i++)
				{
					if (logPayload && payloadDescLen) // Cannot be first element, so append a comma and space
					{
						payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 3));
						sprintf(payloadDesc + (sizeof(char) * payloadDescLen), ", \0");
						payloadDescLen += 2;
					}

					switch (format[i])
					{
					case 'S':
					{
						signed short val = va_arg(list, signed short);

						if (logPayload)
						{
							payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 10));
							sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "%d\0", val);
							payloadDescLen = strlen(payloadDesc);
						}

						while (((short)sizeof(val) + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available  && sts == MESSAGE_SUCCESS)
							sts = Reallocate();

						if (sts == MESSAGE_SUCCESS)
							sts = PackShort(szMsg.data, val, &szMsg.szMsgInfo.length);

						break;
					}

					case 'I':
					{
						signed int val = va_arg(list, signed int);

						if (logPayload)
						{
							payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 20));
							sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "%d\0", val);
							payloadDescLen = strlen(payloadDesc);
						}

						while (((int)sizeof(val) + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available && sts == MESSAGE_SUCCESS)
							sts = Reallocate();

						if (sts == MESSAGE_SUCCESS)
							sts = PackInt(szMsg.data, val, &szMsg.szMsgInfo.length);

						break;
					}

					case 'Z':
					case 'X':
					{
						char *val = va_arg(list, char *);
						int len = strlen(val);

						if (logPayload)
						{
							const int maxLen = 255;

							if (len > maxLen)
							{
								char postfix[] = "...(truncated)\0";
								char *truncatedVal = (char*)malloc(sizeof(char) * (maxLen + 1));

								if (i == starredIndex || format[i] == 'X')
									memset(truncatedVal, '*', maxLen - strlen(postfix));
								else
									memcpy(truncatedVal, val, maxLen - strlen(postfix));

								sprintf(truncatedVal + (sizeof(char) * (maxLen - strlen(postfix))), postfix);

								payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + maxLen + 3));
								sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "\"%s\"\0", truncatedVal);
								payloadDescLen += (maxLen + 2);

								free(truncatedVal);
							}
							else
							{
								payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + len + 3));

								if (i == starredIndex || format[i] == 'X')
								{
									char* stars = (char*)malloc(len + 1);
									memset(stars, '*', len);
									memset(stars + len, 0, 1);
									sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "\"%s\"\0", stars);
									free(stars);
								}
								else
									sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "\"%s\"\0", val);
								
								payloadDescLen += (len + 2);
							}
						}

						while ((len + szMsg.szMsgInfo.length + 1) > szMsg.szMsgInfo.available && sts == MESSAGE_SUCCESS)
							sts = Reallocate();

						if (sts == MESSAGE_SUCCESS)
							sts = PackString(szMsg.data, val, &szMsg.szMsgInfo.length);

						break;
					}
					case 'B':
					{
						int size = va_arg(list, int);
						unsigned char* val = va_arg(list, unsigned char*);

						if (logPayload)
						{
							payloadDesc = (char*)realloc(payloadDesc, sizeof(char) * (payloadDescLen + 30));
							sprintf(payloadDesc + (sizeof(char) * payloadDescLen), "%d bytes\0", size);
							payloadDescLen = strlen(payloadDesc);
						}

						while (((int)sizeof(size) + size + szMsg.szMsgInfo.length) > szMsg.szMsgInfo.available && sts == MESSAGE_SUCCESS)
							sts = Reallocate();

						if (sts == MESSAGE_SUCCESS)
						{
							//logger->Log(se, LOG_WARNING, 0, methodDesc, logData, "Packing %d bytes...", size);
							sts = PackBytes(szMsg.data, size, val, &szMsg.szMsgInfo.length);
							//logger->Log(se, LOG_WARNING, 0, methodDesc, logData, "Packed %d bytes", size);
						}

						break;
					}
					default:
					{
						logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed. Failed to pack Message. Unrecognised data type identifier:[%c] in message data format string:[%s]\0", format[i], format);
						sts = MESSAGE_ERROR;
					}
					}
				}

				if (sts == MESSAGE_SUCCESS)
				{
					if (logPayload)
						logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Content:[%s]", (strlen(payloadDesc) ? payloadDesc : "none"));

					sts = SetCheckSum(CalculateCheckSum());
				}

				free(payloadDesc);
			}
			else
			{
				szMsg.data = NULL;
				szMsg.szMsgInfo.available = 0;

				sts = MESSAGE_ERROR;
			}
		}
		else
		{
			szMsg.data = NULL;
			szMsg.szMsgInfo.available = 0;
		}
	}
	else
		logger->Log(NULL, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed. Message.SetType(\"%d\") failed.", msgType);

	free(methodDesc);

	return sts;
}

int Message::Read(MessageChannel *channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, int type, char* fmt, ...)
{
	char *methodDesc = NULL;
	int sts = MESSAGE_ERROR;
	Message msg;
	char typeName[64];

	SetLastError(0);

	Message::GetMessageTypeName(type, typeName);
	methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(channel->remoteName) + strlen(typeName) + 48));
	sprintf(methodDesc, "%s::RecvMsgFrom%s(%s)\0", callingMethod, channel->remoteName, typeName);

	msg.SetType(type);

	if ((sts = ReadMessage(channel, se, logger, logData, callingMethod, timeout, timeoutDesc, onFail, &msg)) == MESSAGE_SUCCESS)
	{
		if (msg.GetType() == type)
		{
			if (fmt && strlen(fmt))
			{
				va_list list;
				
				va_start(list, fmt);
				sts = msg.UnpackList2(se, logger, logData, methodDesc, fmt, list);
				va_end(list);
			}
		}
		else
			LogUnexpectedMessageType(logger, logData, methodDesc, msg.GetType(), type);
	}

	free(methodDesc);

	return sts;
}

int Message::ReadMessage(MessageChannel *channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, Message *msg)
{
	char *methodDesc = NULL;
	char *subMethodDesc = NULL;
	int sts = MESSAGE_ERROR;
	SZMsgInfo szMsgInfo;
	DWORD read;
	LONGLONG startTime;
	char msgTypeName[64];
		
	SetLastError(0);
	memset(msgTypeName, 0, 64);

	if (msg->GetType())
	{
		Message::GetMessageTypeName(msg->GetType(), msgTypeName);

		if (logData->logLevel > LOG_VERBOSE)
		{
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(channel->remoteName) + strlen(msgTypeName) + 64));
			sprintf(methodDesc, "%s::RecvMsgFrom%s(%s)\0", callingMethod, channel->remoteName, msgTypeName);

			subMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(channel->remoteName) + strlen(msgTypeName) + 64));
			sprintf(subMethodDesc, "%s::RecvMsgHEADFrom%s(%s)\0", callingMethod, channel->remoteName, msgTypeName);
		}
		else
		{
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
			sprintf(methodDesc, "%s\0", callingMethod);

			subMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
			sprintf(subMethodDesc, "%s\0", callingMethod);
		}

		if (timeout > 0 && timeout < INFINITE)
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive %s from %s - Timeout:[%d ms (%s)]", msgTypeName, channel->remoteName, timeout, timeoutDesc);
		else
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive %s from %s - Timeout:[INFINITE (%s)]", msgTypeName, channel->remoteName, timeoutDesc);
	}
	else
	{
		if (logData->logLevel > LOG_VERBOSE)
		{
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(channel->remoteName) + 64));
			sprintf(methodDesc, "%s::RecvMsgFrom%s\0", callingMethod, channel->remoteName);

			subMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(channel->remoteName) + 64));
			sprintf(subMethodDesc, "%s::RecvMsgHEADFrom%s\0", callingMethod, channel->remoteName);
		}
		else
		{
			methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
			sprintf(methodDesc, "%s\0", callingMethod);

			subMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
			sprintf(subMethodDesc, "%s\0", callingMethod);
		}

		if (timeout > 0 && timeout < INFINITE)
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive next message from %s - Timeout:[%d ms (%s)]", channel->remoteName, timeout, timeoutDesc);
		else
			logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Waiting to receive next message from %s - Timeout:[INFINITE (%s)]", channel->remoteName, timeoutDesc);
	}


	startTime = Message::ClockMillis();

	if (channel->readCS)
		EnterCriticalSection(channel->readCS);

	if((sts = IO(TRUE, channel->handle, se, logger, logData, subMethodDesc, &szMsgInfo, sizeof(SZMsgInfo), &read, timeout, timeoutDesc, onFail)) == MESSAGE_SUCCESS)
	{
		if((sts = msg->SetType(szMsgInfo.type)) == MESSAGE_SUCCESS)
		{
			if ((sts = msg->SetCheckSum(szMsgInfo.checksum)) == MESSAGE_SUCCESS)
			{
				int pending = szMsgInfo.length;
				
				Message::GetMessageTypeName(msg->GetType(), msgTypeName);

				logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Received %s header from %s after %d ms - BodyLen:[%d], CheckSum:[%d]%s", msgTypeName, channel->remoteName, (int)(Message::ClockMillis() - startTime), szMsgInfo.length, szMsgInfo.checksum, szMsgInfo.length?"":" - Message body is empty");

				if(pending > 0)
				{
					DWORD len = pending > MAX_PACKET_SIZE ? MAX_PACKET_SIZE : pending;
					BYTE *packet = (BYTE *)malloc(len);
					BOOL tooBig = pending > MAX_PACKET_SIZE;
					//int packetCount = (pending/MAX_PACKET_SIZE) + ((pending%MAX_PACKET_SIZE) ? 1 : 0);
					int i = 0;

					if (logData->logLevel > LOG_VERBOSE)
					{
						subMethodDesc = (char*)realloc(subMethodDesc, sizeof(char) * (strlen(callingMethod) + strlen(channel->remoteName) + strlen(msgTypeName) + 24));
						sprintf(subMethodDesc, "%s::RecvMsgBODYFrom%s(%s)\0", callingMethod, channel->remoteName, msgTypeName);
					}

					if (tooBig)
						logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Message body is %d bytes. Receiving it in packets.", pending);

					while (pending > 0 && sts == MESSAGE_SUCCESS)
					{
						read = 0;
						len = pending > MAX_PACKET_SIZE ? MAX_PACKET_SIZE : pending;

						if (logData->logLevel > LOG_VERBOSE)
							if (tooBig)
								sprintf(subMethodDesc, "%s::RecvMsgBODYFrom%s(%s__#%d)\0", callingMethod, channel->remoteName, msgTypeName, ++i);

						if((sts = IO(TRUE, channel->handle, se, logger, logData, subMethodDesc, packet, len, &read, STD_MSG_BODY_TIMEOUT, STD_MSG_BODY_TIMEOUT_DESC, onFail)) == MESSAGE_SUCCESS)
						{
							if(read > 0)
							{
								pending -= read;

								if((sts = msg->AddPacket(packet, read)) != MESSAGE_SUCCESS)
									logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Message.AddPacket() failed.");
							}
							else
							{
								logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Tried to read %d bytes, but didn't read any.", len);
								sts = MESSAGE_ERROR;
							}
						}
					}

					free(packet);

					if (sts == MESSAGE_SUCCESS)
						if ((sts = msg->CheckCheckSum()) != MESSAGE_SUCCESS)
							logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Message.GetCheckSum() failed (message was corrupted) - CheckSum:[%d]", szMsgInfo.checksum);
				}
			}
			else
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Message.SetCheckSum(%d) failed.", szMsgInfo.checksum);
		}
		else
			logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "Message.SetType(%d) failed.", szMsgInfo.type);
	}

	if (channel->readCS)
		LeaveCriticalSection(channel->readCS);

	if (sts == MESSAGE_SUCCESS)
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Received %s from %s after %d ms", msgTypeName, channel->remoteName, (int)(Message::ClockMillis() - startTime));

	free(methodDesc);
	free(subMethodDesc);

	return sts;
}

int Message::Write(MessageChannel *channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, int type, char* fmt, ...)
{
	int sts = MESSAGE_ERROR;
	Message msg;

	SetLastError(0);

	va_list list;
	va_start(list, fmt);

	if((sts = msg.PackMessage(se, logger, logData, callingMethod, type, fmt, list)) == MESSAGE_SUCCESS)
		sts = WriteMessage(channel, se, logger, logData, callingMethod, timeout, timeoutDesc, onFail, &msg);

	va_end(list);

	msg.FreeData();

	return sts;
}

int Message::WriteMessage(MessageChannel *channel, void *se, Logger *logger, LoggerUser *logData, char *callingMethod, int timeout, char* timeoutDesc, int onFail, Message *msg)
{
	char *methodDesc = NULL;
	char *subMethodDesc = NULL;
	int sts = MESSAGE_ERROR;
	SZMsgInfo szMsgInfo;
	DWORD wrote = 0;
	char msgTypeName[64];
	int msglen = 0;
	LONGLONG startTime;

	SetLastError(0);

	Message::GetMessageTypeName(msg->GetType(), msgTypeName);

	if (logData->logLevel > LOG_VERBOSE)
	{
		msglen = strlen(callingMethod) + strlen(channel->remoteName) + strlen(msgTypeName) + 96;

		methodDesc = (char*)malloc(sizeof(char) * msglen);
		sprintf(methodDesc, "%s::SendMsgTo%s(%s)\0", callingMethod, channel->remoteName, msgTypeName);

		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Sending %s to %s...", msgTypeName, channel->remoteName);

		subMethodDesc = (char*)malloc(sizeof(char) * msglen);
		sprintf(subMethodDesc, "%s::SendMsgHEADTo%s(%s)\0", callingMethod, channel->remoteName, msgTypeName);

	}
	else
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(methodDesc, "%s\0", callingMethod);

		subMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(subMethodDesc, "%s\0", callingMethod);
	}


	msg->GetInfo(&szMsgInfo);

	startTime = Message::ClockMillis();

	if (channel->writeCS)
		EnterCriticalSection(channel->writeCS);

	if((sts = IO(FALSE, channel->handle, se, logger, logData, subMethodDesc, &szMsgInfo, sizeof(SZMsgInfo), &wrote, timeout, timeoutDesc, onFail)) == MESSAGE_SUCCESS)
	{
		int pending = msg->GetLength();

		if(pending > 0)
		{
			DWORD len = 0;
			LPVOID data = NULL;
			BOOL tooBig = pending > MAX_PACKET_SIZE;
			int i = 0;

			if (tooBig)
				logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Message body is %d bytes - splitting it into packets for transmission.", pending);

			while (pending > 0 && sts == MESSAGE_SUCCESS)
			{
				wrote = 0;
				len = pending > MAX_PACKET_SIZE ? MAX_PACKET_SIZE : pending;
				data = msg->GetData() + (sizeof(BYTE) * (msg->GetLength() - pending));

				if (logData->logLevel > LOG_VERBOSE)
				{
					if (tooBig)
						sprintf(subMethodDesc, "%s::SendMsgBODYTo%s(%s__#%d)\0", callingMethod, channel->remoteName, msgTypeName, ++i);
					else
						sprintf(subMethodDesc, "%s::SendMsgBODYTo%s(%s)\0", callingMethod, channel->remoteName, msgTypeName);
				}

				if((sts = IO(FALSE, channel->handle, se, logger, logData, subMethodDesc, data, len, &wrote, STD_MSG_BODY_TIMEOUT, STD_MSG_BODY_TIMEOUT_DESC, onFail)) == MESSAGE_SUCCESS)
				{
					if(wrote > 0)
						pending -= wrote;
					else
					{
						logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed. Tried to send %d bytes, but didn't send any.", len);
						sts = MESSAGE_ERROR;
					}
				}
			}
		}
		else
			logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "Message body is empty");
	}

	if (channel->writeCS)
		LeaveCriticalSection(channel->writeCS);

	if (sts == MESSAGE_SUCCESS)
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Sent %s to %s after %d ms", msgTypeName, channel->remoteName, (int)(Message::ClockMillis() - startTime));

	free(methodDesc);
	free(subMethodDesc);

	return sts;
}

LONGLONG Message::ClockMillis()
{
	LONGLONG d = 0;

	GetSystemTimeAsFileTime((LPFILETIME)&d);
	d = ((d + 5000)/10000);

	return d;
}

time_t Message::Millis()
{
	return (clock() * 1000)/CLOCKS_PER_SEC;
}

void Message::LogUnexpectedMessageType(Logger *logger, LoggerUser *logData, char *methodDesc, int unexpectedMsgType, int expectedMsgType)
{
	char unexpectedTypeName[64];
	char expectedTypeName[64];

	void *se = NULL;

	Message::GetMessageTypeName(unexpectedMsgType, unexpectedTypeName);
	Message::GetMessageTypeName(expectedMsgType, expectedTypeName);

	logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Expected Message-Type:%s, but received Message-Type:%s.", expectedTypeName, unexpectedTypeName);
}

void Message::LogUnexpectedMessageType(Logger *logger, LoggerUser *logData, char *methodDesc, int unexpectedMsgType)
{
	char unexpectedTypeName[64];

	Message::GetMessageTypeName(unexpectedMsgType, unexpectedTypeName);

	logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Received unexpected Message-Type:%s.", unexpectedTypeName);
}

void Message::GetMessageTypeName(int type, char *name)
{
	switch (type)
	{
		case METAFRAME_AGENT_RS_BEGIN:
			sprintf(name, "SERVER_RS_BEGIN\0");
			break;

		case METAFRAME_AGENT_RQ_BEGIN:
			sprintf(name, "SERVER_RQ_BEGIN\0");
			break;

		case METAFRAME_CLIENT_RS_BEGIN:
			sprintf(name, "CLIENT_RS_BEGIN\0");
			break;

		case METAFRAME_CLIENT_RQ_EXTERN:
			sprintf(name, "CLIENT_RQ_EXTERN\0");
			break;
		
		case METAFRAME_AGENT_RS_EXTERN:
			sprintf(name, "SERVER_RS_EXTERN\0");
			break;

		case METAFRAME_CLIENT_RQ_VALIDATE_SESSION:
			sprintf(name, "CLIENT_RQ_VALIDATE_SESSION\0");
			break;

		case METAFRAME_AGENT_RS_VALIDATE_SESSION:
			sprintf(name, "SERVER_RS_VALIDATE_SESSION\0");
			break;

		case METAFRAME_CLIENT_RQ_SESSION_INITIALIZED:
			sprintf(name, "METAFRAME_CLIENT_RQ_SESSION_INITIALIZED\0");
			break;

		case METAFRAME_AGENT_RS_SESSION_INITIALIZED:
			sprintf(name, "METAFRAME_AGENT_RS_SESSION_INITIALIZED\0");
			break;

		case METAFRAME_CLIENT_RQ_PULLFILE:
			sprintf(name, "CLIENT_RQ_PULLFILE\0");
			break;

		case METAFRAME_AGENT_RS_PULLFILE:
			sprintf(name, "SERVER_RS_PULLFILE\0");
			break;

		case METAFRAME_CLIENT_RQ_PUSHFILE:
			sprintf(name, "CLIENT_RQ_PUSHFILE\0");
			break;

		case METAFRAME_AGENT_RS_PUSHFILE:
			sprintf(name, "SERVER_RS_PUSHFILE\0");
			break;

		case METAFRAME_CLIENT_RQ_SETSCRIPT:
			sprintf(name, "CLIENT_RQ_SETSCRIPT\0");
			break;

		case METAFRAME_AGENT_RS_SETSCRIPT:
			sprintf(name, "SERVER_RS_SETSCRIPT\0");
			break;

		case METAFRAME_CLIENT_RQ_INITIALIZE:
			sprintf(name, "CLIENT_RQ_INITIALIZE\0");
			break;

		case METAFRAME_AGENT_RS_INITIALIZE:
			sprintf(name, "SERVER_RS_INITIALIZE\0");
			break;

		case METAFRAME_CLIENT_RQ_FINALIZE:
			sprintf(name, "CLIENT_RQ_FINALIZE\0");
			break;

		case METAFRAME_AGENT_RS_FINALIZE:
			sprintf(name, "SERVER_RS_FINALIZE\0");
			break;

		case METAFRAME_CLIENT_RQ_STARTSCRIPT:
			sprintf(name, "CLIENT_RQ_STARTSCRIPT\0");
			break;

		case METAFRAME_AGENT_RS_STARTSCRIPT:
			sprintf(name, "SERVER_RS_STARTSCRIPT\0");
			break;

		case BBEXTERN_RQ_START:
			sprintf(name, "SCRIPT_RQ_START\0");
			break;

		case METAFRAME_CLIENT_RQ_BEGINLOOP:
			sprintf(name, "CLIENT_RQ_BEGINLOOP\0");
			break;

		/*
		case METAFRAME_AGENT_RS_BEGINLOOP:
			sprintf(name, "SERVER_RS_BEGINLOOP\0");
			break;
		*/

		case BBEXTERN_RQ_BEGINLOOP:
			sprintf(name, "SCRIPT_RQ_BEGINLOOP\0");
			break;

		case BBEXTERN_RS_BEGINLOOP:
			sprintf(name, "SCRIPT_RS_BEGINLOOP\0");
			break;

		case METAFRAME_CLIENT_RQ_AUTOENDLOOP:
			sprintf(name, "CLIENT_RQ_AUTOENDLOOP\0");
			break;

		case METAFRAME_AGENT_RS_AUTOENDLOOP:
			sprintf(name, "SERVER_RS_AUTOENDLOOP\0");
			break;

		case BBEXTERN_RQ_AUTOENDLOOP:
			sprintf(name, "SCRIPT_RQ_AUTOENDLOOP\0");
			break;

		case METAFRAME_AGENT_RS_GETPICKER:
			sprintf(name, "SERVER_RS_GETPICKER\0");
			break;

		case METAFRAME_CLIENT_RQ_SETPICKER:
			sprintf(name, "CLIENT_RQ_SETPICKER\0");
			break;

		case BBEXTERN_RQ_GETSTRING:
			sprintf(name, "SCRIPT_RQ_GETSTRING\0");
			break;

		case BBEXTERN_RS_GETSTRING:
			sprintf(name, "SCRIPT_RS_GETSTRING\0");
			break;

		case BBEXTERN_RS_GETSTRING_ERR:
			sprintf(name, "SCRIPT_RS_GETSTRING_ERR\0");
			break;

		case METAFRAME_CLIENT_RQ_SETWAIT:
			sprintf(name, "CLIENT_RQ_SETWAITMULTIPLIER\0");
			break;

		case METAFRAME_AGENT_RS_SETWAIT:
			sprintf(name, "SERVER_RS_SETWAITMULTIPLIER\0");
			break;

		case BBEXTERN_RQ_WAIT:
			sprintf(name, "SCRIPT_RQ_WAIT\0");
			break;

		case BBEXTERN_RS_WAIT:
			sprintf(name, "SCRIPT_RS_WAIT\0");
			break;

		case METAFRAME_AGENT_RQ_SCRIPTMSG:
			sprintf(name, "SERVER_RQ_SCRIPTMSG\0");
			break;

		case BBEXTERN_RQ_SCRIPTMSG:
			sprintf(name, "SCRIPT_RQ_SCRIPTMSG\0");
			break;

		case BBEXTERN_RQ_TIMER_START:
			sprintf(name, "SCRIPT_RQ_TIMERSTART\0");
			break;

		case BBEXTERN_RQ_TIMER_FINISH:
			sprintf(name, "SCRIPT_RQ_TIMERFINISH\0");
			break;

		case BBEXTERN_RQ_TIMER_FAIL:
			sprintf(name, "SCRIPT_RQ_TIMERFAIL\0");
			break;

		case BBEXTERN_RQ_TIMER_PAUSE:
			sprintf(name, "SCRIPT_RQ_TIMERPAUSE\0");
			break;

		case BBEXTERN_RQ_TIMER_RESUME:
			sprintf(name, "SCRIPT_RQ_TIMERRESUME\0");
			break;

		case METAFRAME_AGENT_RQ_SCAPASETTIMER:
			sprintf(name, "SERVER_RQ_SETTIMER\0");
			break;

		case METAFRAME_AGENT_RQ_FINISH:
			sprintf(name, "SERVER_RQ_FINISH\0");
			break;

		case METAFRAME_AGENT_RS_STOPSCRIPT:
			sprintf(name, "SERVER_RS_STOPSCRIPT\0");
			break;

		case METAFRAME_CLIENT_RQ_SETRESONATE:
			sprintf(name, "CLIENT_RQ_SETAUTORESONATE\0");
			break;

		case METAFRAME_AGENT_RS_SETRESONATE:
			sprintf(name, "SERVER_RS_SETAUTORESONATE\0");
			break;

		case METAFRAME_CLIENT_RQ_SET_THROTTLE:
			sprintf(name, "CLIENT_RQ_SETBANDWIDTHTHROTTLE\0");
			break;

		case METAFRAME_AGENT_RS_SET_THROTTLE:
			sprintf(name, "SERVER_RS_SETBANDWIDTHTHROTTLE\0");
			break;

		case METAFRAME_CLIENT_RQ_STOPSCRIPT:
			sprintf(name, "CLIENT_RQ_STOPSCRIPT\0");
			break;

		case BBEXTERN_RQ_FINISH:
			sprintf(name, "SCRIPT_RQ_FINISH\0");
			break;

		case METAFRAME_CLIENT_RQ_CLEANUP:
			sprintf(name, "CLIENT_RQ_CLEANUP\0");
			break;

		case METAFRAME_CLIENT_RQ_ABORT:
			sprintf(name, "CLIENT_RQ_ABORT\0");
			break;

		case METAFRAME_CLIENT_RS_RV:
			sprintf(name, "CLIENT_RS_RENDEZVOUS\0");
			break;

		case METAFRAME_AGENT_RQ_RV:
			sprintf(name, "SERVER_RQ_RENDEZVOUS\0");
			break;

		case METAFRAME_AGENT_RS_SENDSTRING:
			sprintf(name, "SERVER_RS_SENDSTRING\0");
			break;

		case BBEXTERN_RQ_RENDEZVOUS:
			sprintf(name, "SCRIPT_RQ_RENDEZVOUS\0");
			break;

		case BBEXTERN_RS_RENDEZVOUS:
			sprintf(name, "SCRIPT_RS_RENDEZVOUS\0");
			break;

		case BBEXTERN_RQ_GETLOCALSTRING:
			sprintf(name, "SCRIPT_RQ_GETLOCALSTRING\0");
			break;

		case BBEXTERN_RS_GETLOCALSTRING:
			sprintf(name, "SCRIPT_RS_GETLOCALSTRING\0");
			break;

		case BBEXTERN_RS_GETLOCALSTRING_ERR:
			sprintf(name, "SCRIPT_RS_GETLOCALSTRINGERR\0");
			break;

		case BBEXTERN_RS_GETLOCALSTRING_DECRYPTED:
			sprintf(name, "SCRIPT_RS_GETLOCALSTRING_DECRYPTED\0");
			break;

		case BBEXTERN_RQ_ENDLOOP:
			sprintf(name, "SCRIPT_RQ_ENDLOOP\0");
			break;

		case BBEXTERN_RS_ENDLOOP:
			sprintf(name, "SCRIPT_RS_ENDLOOP\0");
			break;

		case METAFRAME_CLIENT_RQ_GETSCRIPT:
			sprintf(name, "CLIENT_RQ_GETSCRIPT\0");
			break;

		case METAFRAME_AGENT_RS_GETSCRIPT:
			sprintf(name, "SERVER_RS_GETSCRIPT\0");
			break;

		case METAFRAME_AGENT_RS_AUTOBEGINLOOP:
			sprintf(name, "SERVER_RS_AUTOBEGINLOOP\0");
			break;

		case BBEXTERN_RQ_AUTOBEGINLOOP:
			sprintf(name, "SCRIPT_RQ_AUTOBEGINLOOP\0");
			break;

		case BBEXTERN_RQ_WAITMULTI:
			sprintf(name, "SCRIPT_RQ_WAITMULTI\0");
			break;

		case BBEXTERN_RS_WAITMULTI:
			sprintf(name, "SCRIPT_RS_WAITMULTI\0");
			break;

		case BBEXTERN_RQ_TIMER_SET:
			sprintf(name, "SCRIPT_RQ_TIMERSET\0");
			break;

		case BBEXTERN_RQ_SCREENDUMP:
			sprintf(name, "SCRIPT_RQ_SCREENDUMP\0");
			break;

		case BBEXTERN_RS_SCREENDUMP:
			sprintf(name, "SCRIPT_RS_SCREENDUMP\0");
			break;

		case BBEXTERN_RQ_SETSTATE:
			sprintf(name, "SCRIPT_RQ_SETSTATE\0");
			break;

		case BBEXTERN_RS_SETSTATE:
			sprintf(name, "SCRIPT_RS_SETSTATE\0");
			break;

		case BBEXTERN_RQ_GETSTATE:
			sprintf(name, "SCRIPT_RQ_GETSTATE\0");
			break;

		case BBEXTERN_RS_GETSTATE:
			sprintf(name, "SCRIPT_RS_GETSTATE\0");
			break;

		case BBEXTERN_RQ_SET_NAMED_STATE_INT:
			sprintf(name, "SCRIPT_RQ_SETNAMEDSTATEINT\0");
			break;

		case BBEXTERN_RS_SET_NAMED_STATE_INT:
			sprintf(name, "SCRIPT_RS_SETNAMEDSTATEINT\0");
			break;

		case BBEXTERN_RQ_GET_NAMED_STATE_INT:
			sprintf(name, "SCRIPT_RQ_GETNAMEDSTATEINT\0");
			break;

		case BBEXTERN_RS_GET_NAMED_STATE_INT:
			sprintf(name, "SCRIPT_RS_GETNAMEDSTATEINT\0");
			break;

		case BBEXTERN_RQ_SET_NAMED_STATE_STR:
			sprintf(name, "SCRIPT_RQ_SETNAMEDSTATESTR\0");
			break;

		case BBEXTERN_RS_SET_NAMED_STATE_STR:
			sprintf(name, "SCRIPT_RS_SETNAMEDSTATESTR\0");
			break;

		case BBEXTERN_RQ_GET_NAMED_STATE_STR:
			sprintf(name, "SCRIPT_RQ_GETNAMEDSTATESTR\0");
			break;

		case BBEXTERN_RS_GET_NAMED_STATE_STR:
			sprintf(name, "SCRIPT_RS_GETNAMEDSTATESTR\0");
			break;
		
		case BBEXTERN_RQ_GETCLIENTPID:
			sprintf(name, "SCRIPT_RQ_GETCLIENTPID\0");
			break;

		case BBEXTERN_RS_GETCLIENTPID:
			sprintf(name, "SCRIPT_RS_GETCLIENTPID\0");
			break;

		case METAFRAME_AGENT_RQ_GETCLIENTPID:
			sprintf(name, "SERVER_RQ_GETCLIENTPID\0");
			break;

		case METAFRAME_CLIENT_RS_GETCLIENTPID:
			sprintf(name, "CLIENT_RS_GETCLIENTPID\0");
			break;

		case BBEXTERN_RQ_RUNCLIENTCOMMAND:
			sprintf(name, "SCRIPT_RQ_RUNCLIENTCOMMAND\0");
			break;

		case BBEXTERN_RS_RUNCLIENTCOMMAND:
			sprintf(name, "SCRIPT_RS_RUNCLIENTCOMMAND\0");
			break;

		case METAFRAME_AGENT_RQ_RUNCLIENTCOMMAND:
			sprintf(name, "SERVER_RQ_RUNCLIENTCOMMAND\0");
			break;

		case METAFRAME_CLIENT_RS_RUNCLIENTCOMMAND:
			sprintf(name, "CLIENT_RS_RUNCLIENTCOMMAND\0");
			break;

		case KEEP_ALIVE:
			sprintf(name, "KEEP_ALIVE\0");
			break;

		case BBEXTERN_RQ_TIMER_ABORT:
			sprintf(name, "SCRIPT_RQ_TIMERABORT\0");
			break;

		case BBEXTERN_RQ_STOP_SCRIPT:
			sprintf(name, "SCRIPT_RQ_STOPSCRIPT\0");
			break;

		case METAFRAME_AGENT_RQ_STOP_SCRIPT:
			sprintf(name, "SERVER_RQ_STOPSCRIPT\0");
			break;

		case BBEXTERN_RQ_STOP_TEST:
			sprintf(name, "SCRIPT_RQ_STOPTEST\0");
			break;

		case METAFRAME_AGENT_RQ_STOP_TEST:
			sprintf(name, "SERVER_RQ_STOPTEST\0");
			break;

		case BBEXTERN_RQ_TIMER_CLIENT:
			sprintf(name, "SCRIPT_RQ_TIMERCLIENT\0");
			break;

		case METAFRAME_AGENT_RQ_TIMER_CLIENT:
			sprintf(name, "SERVER_RQ_TIMERCLIENT\0");
			break;

		case BBEXTERN_RQ_VERDICT:
			sprintf(name, "SCRIPT_RQ_VERDICT\0");
			break;

		case BBEXTERN_RS_VERDICT:
			sprintf(name, "SCRIPT_RS_VERDICT\0");
			break;

		case METAFRAME_AGENT_RQ_VERDICT:
			sprintf(name, "SERVER_RQ_VERDICT\0");
			break;

		case METAFRAME_CLIENT_RS_VERDICT:
			sprintf(name, "CLIENT_RS_VERDICT\0");
			break;

		case METAFRAME_CLIENT_RQ_REMOTECONTROLLER:
			sprintf(name, "CLIENT_RQ_REMOTECONTROLLER\0");
			break;

		case METAFRAME_CLIENT_RS_REMOTECONTROLLER:
			sprintf(name, "CLIENT_RS_REMOTECONTROLLER\0");
			break;

		case METAFRAME_CLIENT_RQ_REMOTECLIENT:
			sprintf(name, "CLIENT_RQ_REMOTECLIENT\0");
			break;

		case METAFRAME_CLIENT_RS_REMOTECLIENT:
			sprintf(name, "CLIENT_RS_REMOTECLIENT\0");
			break;

		/*
		case METAFRAME_CLIENT_RQ_RUNCMD:
			sprintf(name, "CLIENT_RQ_RUNCMD\0");
			break;
		*/

		case METAFRAME_AGENT_RS_RUNCMD:
			sprintf(name, "SERVER_RS_RUNCMD\0");
			break;

		case BBEXTERN_RQ_RUNCMD:
			sprintf(name, "SCRIPT_RQ_RUNCMD\0");
			break;

		case BBEXTERN_RS_RUNCMD:
			sprintf(name, "SCRIPT_RS_RUNCMD\0");
			break;

		case METAFRAME_AGENT_RS_FINCMD:
			sprintf(name, "SERVER_RS_FINCMD\0");
			break;

		case BBEXTERN_RQ_FINCMD:
			sprintf(name, "SCRIPT_RQ_FINCMD\0");
			break;

		case METAFRAME_AGENT_RS_SYSINFO:
			sprintf(name, "SERVER_RS_SYSINFO\0");
			break;

		case METAFRAME_CLIENT_RQ_SYSINFO:
			sprintf(name, "CLIENT_RQ_SYSINFO\0");
			break;

		case METAFRAME_CLIENT_RQ_CONFIGURELOGGING:
			sprintf(name, "CLIENT_RQ_CONFIGURELOGGING\0");
			break;

		case METAFRAME_AGENT_RS_CONFIGURELOGGING:
			sprintf(name, "AGENT_RS_CONFIGURELOGGING\0");
			break;

		case METAFRAME_AGENT_RQ_SCAPATIMER:
			sprintf(name, "SERVER_RQ_SCAPATIMER\0");
			break;

		case METAFRAME_AGENT_RQ_SCAPASETTIMERDS:
			sprintf(name, "SERVER_RQ_SCAPASETTIMERDS\0");
			break;

		case BBEXTERN_RQ_TIMER_START_DS:
			sprintf(name, "SCRIPT_RQ_TIMERSTARTDS\0");
			break;

		case BBEXTERN_RQ_TIMER_SET_DS:
			sprintf(name, "SCRIPT_RQ_TIMERSETDS\0");
			break;
			
		case METAFRAME_AGENT_RQ_SCRIPT_FAILED:
			sprintf(name, "SERVER_RQ_SCRIPTFAILED\0");
			break;

		case METAFRAME_AGENT_RS_SCRIPT_TIMEOUT:
			sprintf(name, "SERVER_RS_SCRIPTTIMEOUT\0");
			break;

		case BBEXTERN_RQ_STILL_RUNNING:
			sprintf(name, "SCRIPT_RQ_STILLRUNNING\0");
			break;

		case BBEXTERN_RS_STILL_RUNNING:
			sprintf(name, "SCRIPT_RS_STILLRUNNING\0");
			break;
		
		case METAFRAME_AGENT_SCRIPT_RQ_STILL_RUNNING:
			sprintf(name, "SERVER_SCRIPT_RQ_STILLRUNNING\0");
			break;
		
		case METAFRAME_CLIENT_SCRIPT_RS_STILL_RUNNING:
			sprintf(name, "CLIENT_SCRIPT_RS_STILLRUNNING\0");
			break;

		case METAFRAME_AGENT_RQ_STILL_RUNNING:
			sprintf(name, "SERVER_RQ_STILLRUNNING\0");
			break;
		
		case METAFRAME_CLIENT_RS_STILL_RUNNING:
			sprintf(name, "CLIENT_RS_STILLRUNNING\0");
			break;

		case BBEXTERN_RQ_GETCLIENTHOSTNAME:
			sprintf(name, "SCRIPT_RQ_GETCLIENTHOSTNAME\0");
			break;
		
		case BBEXTERN_RS_GETCLIENTHOSTNAME:
			sprintf(name, "SCRIPT_RS_GETCLIENTHOSTNAME\0");
			break;

		case METAFRAME_AGENT_RQ_GETCLIENTHOSTNAME:
			sprintf(name, "SERVER_RQ_GETCLIENTHOSTNAME\0");
			break;

		case METAFRAME_CLIENT_RS_GETCLIENTHOSTNAME:
			sprintf(name, "CLIENT_RS_GETCLIENTHOSTNAME\0");
			break;

		case METAFRAME_AGENT_RQ_KEEP_ALIVE:
			sprintf(name, "SERVER_RQ_KEEPALIVE\0");
			break;

		case METAFRAME_CLIENT_RS_KEEP_ALIVE:
			sprintf(name, "CLIENT_RS_KEEPALIVE\0");
			break;

		case METAFRAME_CLIENT_RQ_SCRIPTCLEANUP:
			sprintf(name, "CLIENT_RQ_SCRIPTCLEANUP\0");
			break;

		case METAFRAME_AGENT_RS_SCRIPTCLEANUP:
			sprintf(name, "SERVER_RS_SCRIPTCLEANUP\0");
			break;

		case METAFRAME_AGENT_RQ_TRACE_STATS:
			sprintf(name, "SERVER_RQ_TRACE_STATS");
			break;
		
		case BBEXTERN_RQ_CREATE_TRANSPORT_AGENT:
			sprintf(name, "BBEXTERN_RQ_CREATE_TRANSPORT_AGENT");
			break;

		case BBEXTERN_RS_CREATE_TRANSPORT_AGENT:
			sprintf(name, "BBEXTERN_RS_CREATE_TRANSPORT_AGENT");
			break;

		case BBEXTERN_RQ_TRANSPORT_AGENT_SET_PROPERTY:
			sprintf(name, "BBEXTERN_RQ_TRANSPORT_AGENT_SET_PROPERTY");
			break;

		case BBEXTERN_RS_TRANSPORT_AGENT_SET_PROPERTY:
			sprintf(name, "BBEXTERN_RS_TRANSPORT_AGENT_SET_PROPERTY");
			break;

		case BBEXTERN_RQ_START_TRANSPORT_LISTENER:
			sprintf(name, "BBEXTERN_RQ_START_TRANSPORT_LISTENER");
			break;

		case BBEXTERN_RS_START_TRANSPORT_LISTENER:
			sprintf(name, "BBEXTERN_RS_START_TRANSPORT_LISTENER");
			break;

		case BBEXTERN_RQ_STOP_TRANSPORT_LISTENER:
			sprintf(name, "BBEXTERN_RQ_STOP_TRANSPORT_LISTENER");
			break;

		case BBEXTERN_RS_STOP_TRANSPORT_LISTENER:
			sprintf(name, "BBEXTERN_RS_STOP_TRANSPORT_LISTENER");
			break;

		case METAFRAME_AGENT_RQ_MANAGE_AGENT:
			sprintf(name, "METAFRAME_AGENT_RQ_MANAGE_AGENT");
			break;

		case METAFRAME_AGENT_RQ_TRANSPORT:
			sprintf(name, "METAFRAME_AGENT_RQ_TRANSPORT");
			break;

		case BBEXTERN_RQ_GETCLIENTAGENTID:
			sprintf(name, "BBEXTERN_RQ_GETCLIENTAGENTID");
			break;

		case BBEXTERN_RS_GETCLIENTAGENTID:
			sprintf(name, "BBEXTERN_RS_GETCLIENTAGENTID");
			break;

		case METAFRAME_AGENT_RQ_GETCLIENTAGENTID:
			sprintf(name, "METAFRAME_AGENT_RQ_GETCLIENTAGENTID");
			break;

		case METAFRAME_CLIENT_RS_GETCLIENTAGENTID:
			sprintf(name, "METAFRAME_CLIENT_RS_GETCLIENTAGENTID");
			break;

		case BBEXTERN_RQ_DECRYPT:
			sprintf(name, "BBEXTERN_RQ_DECRYPT");
			break;

		case BBEXTERN_RS_DECRYPT:
			sprintf(name, "BBEXTERN_RS_DECRYPT");
			break;

		case METAFRAME_AGENT_RQ_DECRYPT:
			sprintf(name, "METAFRAME_AGENT_RQ_DECRYPT");
			break;

		case METAFRAME_CLIENT_RS_DECRYPT:
			sprintf(name, "METAFRAME_CLIENT_RS_DECRYPT");
			break;

		case METAFRAME_AGENT_RQ_DECRYPT_LOCALSTRING:
			sprintf(name, "METAFRAME_AGENT_RQ_DECRYPT_LOCALSTRING");
			break;

		case METAFRAME_CLIENT_RS_DECRYPT_LOCALSTRING:
			sprintf(name, "METAFRAME_CLIENT_RS_DECRYPT_LOCALSTRING");
			break;

		case BBEXTERN_NULL:
			sprintf(name, "BBXTERN_NULL\0");
			break;

		default:
			sprintf(name, "UNRECOGNISED_MESSAGE_TYPE_%d\0", type);
			break;
	}
}

