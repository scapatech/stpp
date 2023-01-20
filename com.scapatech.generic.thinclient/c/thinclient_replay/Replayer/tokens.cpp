#include "replayer.hpp"
#include <dpapi.h>

#define TOKEN_COUNT				19
#define TOKEN_MAX_ALIASES		3

#define TOKEN_PROTOCOL			0
#define	TOKEN_SESSION_TIMEOUT	1
#define TOKEN_CONNECTION_FILE	2
#define TOKEN_SERVER			3
#define TOKEN_DOMAIN			4
#define TOKEN_APPLICATION		5
#define	TOKEN_USERNAME			6
#define	TOKEN_PASSWORD			7
#define TOKEN_HRES				8
#define TOKEN_VRES				9
#define TOKEN_WEB_SERVER		10
#define TOKEN_WEB_HOME			11
#define TOKEN_WEB_PROVIDER		12
#define TOKEN_WEB_SECURE		13
#define TOKEN_PLT_RETRIES		14
#define TOKEN_PLT_RETRYDELAY	15
#define TOKEN_TOKENIZED_CF		16
#define TOKEN_PASSWORD_51		17
#define TOKEN_CF_NAME			18

static char *cmdTokens[TOKEN_COUNT][TOKEN_MAX_ALIASES] =
{
	{"Protocol",		"PR",		""},
	{"Session Timeout",	"ST",		"SessionTimeout"},
	{"Connection File",	"CF",		"ConnectionFile"},
	{"Server",			"SRV",		""},
	{"Domain",			"DOM",		""},
	{"Application",		"APP",		""},
	{"Username",		"USR",		""},
	{"Password",		"PWD",		""},
	{"HRes",			"HRES",		""},
	{"VRes",			"VRES",		""},
	{"Web Server",		"WSRV",		"WebServer"},
	{"Web Dir",			"WDIR",		"WebDir"},
	{"Web Provider",	"WPRV",		"WebProvider"},
	{"Web Secure",		"WSSL",		"WebSecure"},
	{"PreLaunchToolRetriesInternal", "PLTR", ""},
	{"PreLaunchToolRetryDelayInternal",	"PLTRD", ""},
	{"Tokenized Connection File", "TCF", "TokenizedConnectionFile"},
	{"Password 51", "PWD51", "Password51"},
	{"Connection File Name", "CFN", "ConnectionFileName"}
};

int isToken(char *string, int *token, int *size, int *specific);
int isToken(char *string, char *token);

BOOL Replayer::ResolveTokens(char* callingMethod, SE_HANDLE *handle, char* cmdIn, char** cmdOut, BOOL initialise, BOOL ignoreCF, BOOL hide)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	BOOL validSettings = TRUE;

	sprintf(methodDesc, "%s::ResolveTokens\0", callingMethod);

	if (isValid(cmdIn))
	{
		int len = strlen(cmdIn);
		int outLen = len;

		char* password51 = NULL;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Input string:[%s]", cmdIn);

		for (int sweep = 0; sweep < 2; sweep++)	// 1st sweep (sizingSweep) to (over)estimate the size of the required output buffer, and 2nd sweep to actually write to it.
		{
			BOOLEAN sizingSweep = sweep == 0;

			int i = 0;	// current index in input string
			int j = 0;	// current index in output string

			if (!sizingSweep)
			{
				outLen += 1;

				logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sizing sweep completed - Input length:[%d] requires max output buffer capacity:[%d]", len, outLen);

				if (logger->MalloChar(methodDesc, handle, logData, cmdOut, outLen))
					memset(*cmdOut, '\0', outLen);
				else
					validSettings = FALSE;
			}

			for (i = 0; i < len + 1 && validSettings; i++)
			{
				if (cmdIn[i] == '<')
				{
					int token = 0, tokenSize = 0, tokenSpecific = 0;

					if (isToken(cmdIn + i, &token, &tokenSize, &tokenSpecific))
					{
						switch (token)
						{
							case TOKEN_CONNECTION_FILE:
							case TOKEN_TOKENIZED_CF:
							case TOKEN_CF_NAME:
							{
								if (!ignoreCF)
								{
									if (sizingSweep)
									{
										if (token == TOKEN_CF_NAME)
										{
											logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Connection File Name token \"<%s>\" found in sizing sweep - allowing up to 256 characters for file base name length", cmdTokens[token][tokenSpecific]);
											outLen += 256;
										}
										else
										{
											logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Connection File token \"<%s>\" found in sizing sweep - allowing up to 1024 characters for file path length", cmdTokens[token][tokenSpecific]);
											outLen += 1024;
										}
									}
									else
									{
										logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Connection File token \"<%s>\" found.", cmdTokens[token][tokenSpecific]);

										if (!isValid(resolvedConnectionFile))
										{
											if (isValid(connectionFile) || initialise)
											{
												char desc[24];
												char ext[4];

												sprintf(desc, "%sConnection File\0", protocol==PROTOCOL_RDP?"RDP ":(protocol==PROTOCOL_ICA?"ICA ":""));
												sprintf(ext, "%s\0", protocol == PROTOCOL_RDP ? "rdp" : (protocol == PROTOCOL_ICA ? "ica" : "ini"));

												if (token == TOKEN_TOKENIZED_CF)
												{
													char* content = NULL;
													char* resolvedContent = NULL;

													if (GetContentFromPathOrContent(methodDesc, handle, connectionFile, desc, &content))
														if (ResolveTokens(methodDesc, handle, content, &resolvedContent, FALSE, TRUE, FALSE))
															CreateTempUserFile(methodDesc, handle, desc, ext, resolvedContent, &resolvedConnectionFile);

													free(content);
													free(resolvedContent);
												}
												else
												{ 
													if (isFileReference(methodDesc, handle, connectionFile))
													{
														resolvedConnectionFile = (char*)realloc(resolvedConnectionFile, sizeof(char) * (strlen(connectionFile) + 1));
														sprintf(resolvedConnectionFile, "%s\0", connectionFile);
													}
													else
														CreateTempUserFile(methodDesc, handle, desc, ext, connectionFile, &resolvedConnectionFile);
												}
											}
											else
												logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "'Connection File' property not set");
										}
										else
											logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%sConnection File token \"<%s>\" already resolved, to temp connection file:[%s]", token == TOKEN_TOKENIZED_CF ? "Tokenized " : "", cmdTokens[token][tokenSpecific], resolvedConnectionFile);

										if (token == TOKEN_CF_NAME)
										{
											if ((validSettings = isValid(tmpConnectionFileName)))
											{
												strcat(*cmdOut, tmpConnectionFileName);
												j = j + strlen(tmpConnectionFileName);
											}
										}
										else if ((validSettings = isValid(resolvedConnectionFile)))
										{
											(*cmdOut)[j++] = '"';
											strcat(*cmdOut, resolvedConnectionFile);
											j = j + strlen(resolvedConnectionFile);
											(*cmdOut)[j++] = '"';
										}
									}

									i += tokenSize;
								}
								break;
							}

							case TOKEN_PROTOCOL:
							{
								char* prot = "NONE";
								switch (protocol)
								{
									case PROTOCOL_RDP:
										prot = "RDP";
									case PROTOCOL_ICA:
										prot = "ICA";
									case PROTOCOL_TCP:
										prot = "TCP";
								}
								//validSettings = ReplaceToken(methodDesc, handle, stristr(logData->protocol, "RDP") ? "RDP" : logData->protocol, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep);
								validSettings = ReplaceToken(methodDesc, handle, prot, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_SESSION_TIMEOUT:
							{
								char tmp[16];
								sprintf(tmp, "%d\0", sessionIdleTimeout);

								validSettings = ReplaceToken(methodDesc, handle, tmp, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);

								break;
							}

							case TOKEN_SERVER:
							{
								validSettings = ReplaceToken(methodDesc, handle, logData->address, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_DOMAIN:
							{
								validSettings = ReplaceToken(methodDesc, handle, logData->domain, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_APPLICATION:
							{
								validSettings = ReplaceToken(methodDesc, handle, serverStartupProgram, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_USERNAME:
							{
								validSettings = ReplaceToken(methodDesc, handle, logData->username, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_PASSWORD:
							{
								char* hiddenPassword = NULL;
								int pwdLen = isValid(password) ? strlen(password) : 0;

								if (pwdLen && hide)
								{ 
									hiddenPassword = (char*)malloc(pwdLen + 1);
									memset(hiddenPassword, '*', pwdLen);
									memset(hiddenPassword + pwdLen, 0, 1);

									validSettings = ReplaceToken(methodDesc, handle, hiddenPassword, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, TRUE);

									free(hiddenPassword);
								}
								else
									validSettings = ReplaceToken(methodDesc, handle, password, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, TRUE);

								break;
							}

							case TOKEN_PASSWORD_51:
							{
								if (password51 == NULL)
									validSettings = EncryptRDPPassword(methodDesc, handle, password, &password51);

								if (validSettings)
									validSettings = ReplaceToken(methodDesc, handle, password51, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);

								break;
							}

							case TOKEN_HRES:
							{
								char tmp[16];
								sprintf(tmp, "%d\0", hres);

								validSettings = ReplaceToken(methodDesc, handle, tmp, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_VRES:
							{
								char tmp[16];
								sprintf(tmp, "%d\0", vres);

								validSettings = ReplaceToken(methodDesc, handle, tmp, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_WEB_SERVER:
							{
								validSettings = ReplaceToken(methodDesc, handle, webserver, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_WEB_HOME:
							{
								validSettings = ReplaceToken(methodDesc, handle, webhome, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_WEB_PROVIDER:
							{
								validSettings = ReplaceToken(methodDesc, handle, webprovider, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_WEB_SECURE:
							{
								validSettings = ReplaceToken(methodDesc, handle, websecure ? "true" : "false", token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_PLT_RETRIES:
							{
								char tmp[16];
								sprintf(tmp, "%d\0", preLaunchToolRetriesInternal);

								validSettings = ReplaceToken(methodDesc, handle, tmp, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							case TOKEN_PLT_RETRYDELAY:
							{
								char tmp[16];
								sprintf(tmp, "%d\0", preLaunchToolRetryDelayInternal);

								ReplaceToken(methodDesc, handle, tmp, token, tokenSpecific, cmdOut, &i, &j, &outLen, FALSE, sizingSweep, FALSE);
								break;
							}

							default:
							{
								break;
							}
						}
					}
				}

				if (!sizingSweep)
					(*cmdOut)[j++] = cmdIn[i];
			}
		}

		free(password51);
	}
	else
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Input string is %s", cmdIn?"empty":"null");

		if (logger->MalloChar(methodDesc, handle, logData, cmdOut, 1))
			memset(*cmdOut, '\0', 1);
	}

	free(methodDesc);

	return validSettings;
}

int Replayer::ReplaceToken(char* methodDesc, SE_HANDLE *handle, char* replacement, int token, int tokenSpecific, char** cmdOut, int *indexIn, int *indexOut, int *outLen, BOOL numeric, BOOL sizingSweep, BOOL hide)
{
	int result = TRUE;

	if (isValid(replacement))
	{
		size_t replen = strlen(replacement);

		char* replog = (char*)malloc(replen + 1);

		memset(replog, 0, replen + 1);

		if (hide)
		{
			memset(replog, '*', replen);
		}
		else
			memcpy(replog, replacement, replen);

		if (sizingSweep)
		{
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "%s token \"<%s>\" found in sizing sweep - Replacement:[%s] - Len:[%d]", cmdTokens[token][0], cmdTokens[token][tokenSpecific], replog, replen);

			*outLen += replen;
		}
		else
		{
			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "%s token \"<%s>\" found - Replacement:[%s]", cmdTokens[token][0], cmdTokens[token][tokenSpecific], replog);

			strcat(*cmdOut, replacement);

			*indexOut += replen;
		}

		free(replog);
	}
	else if (!sizingSweep)
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "%s token \"<%s>\" found, but no corresponding %s value is specified. Replacing token with empty string.", cmdTokens[token][0], cmdTokens[token][tokenSpecific], cmdTokens[token][0]);

	*indexIn += strlen(cmdTokens[token][tokenSpecific]) + 2;

	return result;
}

/**
 *  isToken
 *  Check the commandline for specific tokens and set the token type/size 
 *
 *  <CF> Connection File 
 *	<ST> Session Timeout
 *	<PR> Protocol
 *	etc
 */
int isToken(char *string, int *token, int *size, int *specific)
{
	int i=0;
	int j=0;

	for (i=0; i<TOKEN_COUNT; i++)
	{
		for (j=0; j<TOKEN_MAX_ALIASES; j++)
		{
			if(isToken(string, cmdTokens[i][j]))
			{
				*token = i;
				*specific = j;
				*size = strlen(cmdTokens[i][j]) + 2;

				return TRUE;
			}
		}
	}

	return FALSE;
}

int isToken( char *string, char *token )
{
	char *pDest = NULL;
	char bracketed[64];

	if (isValid(token))
	{
		sprintf(bracketed, "<%s>\0", token);
		
		if ((pDest = stristr(string, bracketed)) != NULL)
			if (pDest - string == 0)
				return TRUE;
	}

	return FALSE;
}

int Replayer::EncryptRDPPassword(char* callingMethod, SE_HANDLE *handle, char *in, char** out)
{
	int result = FALSE;
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));

	sprintf(methodDesc, "%s::EncryptPassword51\0", callingMethod);

	if (isValid(in))
	{
		DATA_BLOB DataIn;
		DATA_BLOB DataOut;
		const size_t sz = strlen(in) + 1;
		wchar_t* unicodePassword = new wchar_t[sz];

		mbstowcs(unicodePassword, in, sz);	// We have to convert the password to unicode (wchar_t) before we encrypt it, otherwise RDS will not accept it

		// Initialise the blobs
		DataIn.pbData = (BYTE *)unicodePassword;
		DataIn.cbData = strlen(in) * sizeof(WCHAR);	// Note - we do not encrypt the terminating null
		DataOut.pbData = nullptr;
		DataOut.cbData = 0;

		if (CryptProtectData(&DataIn, L"psw", NULL, NULL, NULL, 0, &DataOut))
		{
			unsigned int i = 0;

			*out = (char*)realloc(*out, sizeof(char) * ((DataOut.cbData * 2) + 1));	// Each encrypted byte must be converted to a 2 character hexadecimal representation, plus we need space for a null terminator on the end

			// Convert to hex string
			for (i = 0; i < DataOut.cbData; i++)
				sprintf(*out + (sizeof(char) * (i * 2)), "%x%x\0", DataOut.pbData[i] >> 4, DataOut.pbData[i] & 0xf);
			
			/*	Converts to upper case (not really needed)
			i = 0;
			while ((*out)[i] != '\0')
				(*out)[i] = toupper((*out)[i++]);
			*/

			// And we're done

			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Encrypted supplied password as '%s'", *out);

			result = TRUE;
		}
		else
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Failed to encrypt supplied password - System.CryptProtectData() failed.");

		// Cleanup
		LocalFree(DataOut.pbData);
		delete[] unicodePassword;
	}
	else
	{
		logger->Log(handle, LOG_WARNING, 0, methodDesc, logData, "String to encrypt is %s", in?"empty":"null");

		*out = (char*)realloc(*out, sizeof(char));
		memset(*out, 0, 1);

		result = TRUE;
	}

	free(methodDesc);

	return result;
}