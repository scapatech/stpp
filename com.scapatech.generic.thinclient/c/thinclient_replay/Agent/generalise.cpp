
#include "repagent.hpp"
#include <stdio.h>
#include <windows.h>
#include <stdlib.h>
#include "logger.hpp"
#include <wchar.h>

int ReadPath(char *f, char *s, int *p);

int MetaFrameAgent::LoadGeneralisationFiles(char* callingMethod, char* genFiles)
{
	char *methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 32));
	int sts = MESSAGE_SUCCESS;
	char *genFilesEnv = NULL;
	int p = 0;
	int i = 0;
	char* path = (char*)malloc(sizeof(char) * (strlen(genFiles) + 1));

	sprintf(methodDesc, "%s::LoadGeneralisationFiles\0", callingMethod);

	FileUtil::replaceEnvironmentVars((const char *)genFiles, &genFilesEnv);

	logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Files:[%s]", genFilesEnv);

	if (groupPickerIndices)
	{
		delete[] groupPickerIndices;
		groupPickerIndices = NULL;
	}

	if (generalise)
		delete[] generalise;
	generalise = NULL;

	maxGenGroup = 0;

	while (ReadPath(genFilesEnv, path, &p))
	{
		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "File %d:[%s]", ++i, path);
		maxGenGroup++;
	}

	if (maxGenGroup > 0)
	{
		generalise = new Generalize[maxGenGroup];

		p = 0;
		i = 0;

		while (ReadPath(genFilesEnv, path, &p) && sts == MESSAGE_SUCCESS)
			sts = generalise[i++].ImportFile(methodDesc, logger, logData, path);

		if (sts == MESSAGE_SUCCESS)
		{
			groupPickerIndices = new int[maxGenGroup];
			for (i = 0; i < maxGenGroup; i++)
				groupPickerIndices[i] = -1;

			logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded - %d files/groups loaded", maxGenGroup);
		}
	}
	else
	{
		logger->Log(NULL, LOG_ERROR, 0, methodDesc, logData, "Failed - No generalisation files found.");
		sts = MESSAGE_ERROR;
	}

	free(path);
	free(genFilesEnv);
	free(methodDesc);

	return sts;
}

int MetaFrameAgent::GeneraliseLocalString(char* methodDesc, char* groupName, char* param, int pickedIndex, char** errMsg)
{
	int sts = MESSAGE_SUCCESS;
	int groupIndex = -1;

	logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "GeneraliseLocalString('%s', '%s', %d)", groupName, param, pickedIndex);

	if ((groupIndex = GetGeneralisationGroupIndex(groupName)) >= 0)
	{
		char* paramVal = (char*)malloc(1024);
		char* key = NULL;
		
		int retval = GetGeneralisationParamValue(methodDesc, groupIndex, param, pickedIndex, &paramVal, &key);
		
		switch (retval)
		{
		case GEN_SUCCESS:

			if (key == NULL || strcmp(key, "") == 0)
			{
				if (Message::Write(scriptChannel, NULL, logger, logData, methodDesc, vChannel.channelTimeout, CHANNEL_TIMEOUT_DESC, LOG_WARNING, BBEXTERN_RS_GETLOCALSTRING, "Z", paramVal) == MESSAGE_SUCCESS)
					logger->Log(NULL, LOG_INFO, 0, methodDesc, logData, "Responded - Picked-Value:[%s]", paramVal);
			}
			else
				sts = vChannel.SendToClient(methodDesc, vChannel.GetConnectionType(), LOG_ERROR, METAFRAME_AGENT_RQ_DECRYPT_LOCALSTRING, "ZZ", key, paramVal);

			break;

		case GEN_NODATA:
			*errMsg = (char*)realloc(*errMsg, 64);
			sprintf(*errMsg, "Generalisation error: No generalisation data loaded");
			break;

		case GEN_GROUP_NOTFOUND:
			*errMsg = (char*)realloc(*errMsg, strlen(groupName) + 96);
			sprintf(*errMsg, "Generalisation error: Could not find Group: '%s' (index %d)", groupName, groupIndex);
			break;

		case GEN_PARAM_NOTFOUND:
			*errMsg = (char*)realloc(*errMsg, strlen(groupName) + strlen(param) + 96);
			sprintf(*errMsg, "Generalisation error: Could not find Parameter: '%s' in Group: '%s'", param, groupName);
			break;

		case GEN_EXCEEDED_MAXVAR:
			*errMsg = (char*)realloc(*errMsg, strlen(groupName) + strlen(param) + 128);
			sprintf(*errMsg, "Generalisation error: Group: '%s' - Parameter '%s' - Picked-Index (%d) exceeds maximum available Variant index (%d)", groupName, param, pickedIndex, GetGeneralisationMaxVariants(groupIndex) - 1);
			break;

		default:
			*errMsg = (char*)realloc(*errMsg, 96);
			sprintf(*errMsg, "Generalisation error: Could not get generalisation data - Unexpected errcode : %d", retval);
		}

		free(paramVal);
	}
	else
	{
		*errMsg = (char*)realloc(*errMsg, strlen(groupName) + 48);
		sprintf(*errMsg, "Generalisation error: No such Group: '%s'", groupName);
	}

	return sts;
}

int MetaFrameAgent::GetGeneralisationPickerType(int groupId, char **pickerType)
{
	strcpy(*pickerType, generalise[groupId].picker ? generalise[groupId].picker : "index");

	return GEN_SUCCESS;
}

int MetaFrameAgent::GetGeneralisationMaxVariants(int groupId)
{
	return generalise[groupId].rowCount - 1;
}

int MetaFrameAgent::GetGeneralisationParamValue(char* methodDesc, int groupId, char *param, int pickerValue, char **paramVal, char** enckey)
{
	return generalise[groupId].GetParameterValue(methodDesc, logger, logData, param, pickerValue, paramVal, enckey);
}

int MetaFrameAgent::GetGeneralisationGroupIndex(char *group)
{
	for (int i = 0; i < maxGenGroup; i++)
		if (generalise[i].IsGroup(group) == GEN_SUCCESS)
			return i;

	return -1;
}

Generalize::Generalize(void)
{
	group = NULL;
	picker = NULL;
	wraps = NULL;
	key = NULL;
	delimiter = NULL;
	delim = '0';
	bKeyValuePairs = FALSE;

	paramArray = NULL;
	colCount = 0;
	rowCount = 0;
}

Generalize::~Generalize(void)
{
	if (group)
		free(group);
	if (picker)
		free(picker);
	if (wraps)
		free(wraps);
	if (key)
		free(key);
	if (delimiter)
		free(delimiter);

	if (paramArray)
	{
		for (int row = 0; row < rowCount; row++)
		{
			for (int col = 0; col < colCount; col++)
				free(paramArray[row][col]);

			free(paramArray[row]);
		}

		free(paramArray);
	}
}

int Generalize::IsGroup(char *groupName)
{
	return _stricmp(groupName, group == NULL ? "default" : group) == 0 ? GEN_SUCCESS : GEN_ERR;
}

int Generalize::GetParameterValue(char* methodDesc, Logger *logger, LoggerUser *logData, char *param, int pickerIndex, char **paramVal, char **enckey)
{
	char * myMethodDesc = (char*)malloc(strlen(methodDesc) + strlen(param) + 56);
	int rtn = GEN_SUCCESS;

	sprintf(myMethodDesc, "%s::Generalize.GetParameterValue('%s' Idx:%d)", methodDesc, param, pickerIndex);

	if (rowCount > 1)
	{
		if (bKeyValuePairs == TRUE)
		{
			int row = 0;

			for (row = 0; row < rowCount; row++)
				if (_stricmp(paramArray[row][0], param) == 0)
					break;

			if (row < rowCount)
				strcpy(*paramVal, paramArray[row][1]);
			else
				rtn = GEN_PARAM_NOTFOUND;
		}
		else if (colCount > 0)
		{
			int col = 0;

			BOOL encrypted = FALSE;
			size_t len = 0;
			char* tmp = NULL;

			for (col = 0; col < colCount; col++)
			{
				if (_stricmp(paramArray[0][col], param) == 0)
					break;
				else
				{
					if (strlen(paramArray[0][col]) > len)
					{
						len = strlen(paramArray[0][col]);
						tmp = (char*)realloc(tmp, len + 1);
					}

					memset(tmp, 0, len + 1);

					if (sscanf(paramArray[0][col], "SCAPA_ENCRYPTED[%[^]]]", tmp) == 1 && _stricmp(tmp, param) == 0)
					{
						encrypted = TRUE;
						break;
					}
				}
			}

			free(tmp);

			if (col < colCount)
			{
				if (pickerIndex >= rowCount - 1) // pickerIndex starts at 0
				{
					if (wraps != NULL &&_stricmp(wraps, "no") == 0)
						rtn = GEN_EXCEEDED_MAXVAR;
					else
					{
						div_t div_result;

						div_result = div(pickerIndex, rowCount - 1);
						pickerIndex = div_result.rem;
					}
				}

				if (rtn == GEN_SUCCESS)
				{
					strcpy(*paramVal, paramArray[pickerIndex + 1][col]);
					logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Value:[%s]", *paramVal);

					*enckey = encrypted ? key : NULL;
				}
			}
			else
				rtn = GEN_PARAM_NOTFOUND;
		}
		else
			rtn = GEN_PARAM_NOTFOUND;
	}
	else
		rtn = GEN_NODATA;

	free(myMethodDesc);

	return rtn;
}

int ReadPath(char *f, char *s, int *p)
{
	int copying = 0;

	for (;;)
	{
		char ch = f[*p];
		*p = *p + 1;

		if (ch == '\0')
		{
			if (copying)
				*p = *p - 1;
			else
				return FALSE;
			break;
		}

		if (copying)
		{
			if (ch == '\t' || ch == ';' || ch == ',')
				break;
			else
				*s++ = (char)ch;
		}
		else
		{
			if (!(ch == '\t' || ch == ';' || ch == ','))
			{
				copying = 1;
				*s++ = (char)ch;
			}
		}
	}

	*s++ = (char) '\0';

	return TRUE;
}

BOOL Generalize::IsDelim(char c)
{
	return c == EOF || isnewline(c) || (delim == '0' ? isdelim(c) : c == delim);
}

void expandBuffer(char* methodDesc, Logger* logger, LoggerUser* logData, char** buffer, int* bufferSize)
{
	int oldSize = *bufferSize;

	*buffer = (char*)realloc(*buffer, (*bufferSize) + BUFFER_BLOCK_SZ);
	memset(*buffer + (*bufferSize), 0, BUFFER_BLOCK_SZ);
	*bufferSize += BUFFER_BLOCK_SZ;

	logger->Log(NULL, LOG_DEBUG_PLUS, 0, methodDesc, logData, "Expanded buffer from %d to %d", oldSize, *bufferSize);
}

char Generalize::ReadToken(char* methodDesc, Logger* logger, LoggerUser* logData, FILE *f, char** token, int* tokenSize)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	int ch;
	int len = 0;

	sprintf(myMethodDesc, "%s::ReadToken", methodDesc);

	// Initialise and/or empty the token buffer.
	if (*token && *tokenSize > 0)
		memset(*token, 0, *tokenSize);
	else
	{
		*tokenSize = 0;
		expandBuffer(myMethodDesc, logger, logData, token, tokenSize);
	}

	while (!IsDelim(ch = getc(f)))	// We might not enter this loop - token could be the empty-string
	{
		len++;

		if (len >= *tokenSize)
			expandBuffer(myMethodDesc, logger, logData, token, tokenSize);

		if (len == 1 && isquote(ch))
		{
			// If the first character of a token is a double-quote then we assume the required value is between double-quotes.
			// So, in this inner-loop, we just keep consuming and storing all chars until the next double-quote (not forgetting to expand the buffer if necessary).

			len = 0;

			while ((ch = getc(f)) != EOF && !isquote(ch))
			{
				if (len >= *tokenSize)
					expandBuffer(myMethodDesc, logger, logData, token, tokenSize);

				(*token)[len++] = ch;

				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Copied quoted char '%c'", ch);
			}
		}
		else
		{
			(*token)[len - 1] = ch;

			logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Copied char '%c'", ch);
		}
	}

	if (logData->logLevel >= LOG_DEBUG_PLUS)
	{
		char nextChar[6];

		if (ch == ' ')
			sprintf(nextChar, "SPACE");
		else if (ch == '\t')
			sprintf(nextChar, "TAB");
		else if (ch == '\n')
			sprintf(nextChar, "LF");
		else if (ch == '\r')
			sprintf(nextChar, "CR");
		else if (ch == EOF)
			sprintf(nextChar, "EOF");
		else
			sprintf(nextChar, "%c", ch);

		logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Succeeded - Token:[%s] - FollowedBy:[%s]", *token, nextChar);
	}

	free(myMethodDesc);

	return ch;
}

int Generalize::ImportFile(char* methodDesc, Logger* logger, LoggerUser* logData, char *fileName)
{
	int sts = MESSAGE_SUCCESS;

	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(fileName) + 16));
	wchar_t *wideCharFileName = NULL;
	FILE* f;

	sprintf(myMethodDesc, "%s::ImportFile(%s)", methodDesc, fileName);

	rowCount = 0;
	colCount = 0;

	// Note: we are using the wide char version _wfopen and the long files names technique/hack (prepending filename with "\\?\") to handle individual file paths greater than MAX_PATH 
	wideCharFileName = (wchar_t*)malloc(sizeof(wchar_t) * (strlen(fileName) + 16));
	swprintf(wideCharFileName, L"%hs%hs\0", strlen(fileName) > MAX_PATH ? "\\\\?\\" : "", fileName);

	if ((f = _wfopen(wideCharFileName, L"r")) != NULL)
	{
		char* token = NULL;
		char ch;
		int tokenSize = 0;
		int tokenCount = 0;
		BOOL inHeaders = TRUE;
		int sz = 0;
		char** prop = NULL;

		while ((ch = ReadToken(myMethodDesc, logger, logData, f, &token, &tokenSize)) != EOF)
		{
			if (inHeaders)
			{
				if (_stricmp(token, "group") == 0)
					prop = &group;
				else if (_stricmp(token, "delim") == 0)
					prop = &delimiter;
				else if (_stricmp(token, "picker") == 0)
					prop = &picker;
				else if (_stricmp(token, "wraps") == 0)
					prop = &wraps;
				else if (_stricmp(token, "encryptionKey") == 0)
					prop = &key;
				else if (_stricmp(token, "keyValuePairs") == 0)
					prop = &group;
				else
				{
					inHeaders = FALSE;
					
					logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Non-header Token:[%s] marks end of headers, start of data.", token);

					// Set default values for any properties not set in the file
					if (group == NULL)
					{
						group = (char*)malloc(8);
						sprintf(group, "default");
					}
					if (picker == NULL)
					{
						picker = (char*)malloc(6);
						sprintf(picker, "index");
					}
					if (wraps == NULL)
					{
						wraps = (char*)malloc(4);
						sprintf(wraps, "yes");
					}
				}

				if (inHeaders)
				{
					if (!isnewline(ch))
					{
						sz = 0;

						ch = ReadToken(myMethodDesc, logger, logData, f, prop, &sz);

						logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Header - %s:[%s]", token, *prop);

						if (*prop == delimiter)
						{
							delim = delimiter[0];
							logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Custom delimiter character = '%c'", delim);
						}

						// We're done with the current header (we've got its value), but we keep consuming and ignoring any more tokens on the same line just in case, e.g. the user has accidently typed a space or tab character after the header value but before the newline)
						while (ch != EOF && !isnewline(ch))
							ch = ReadToken(myMethodDesc, logger, logData, f, &token, &tokenSize);
					}
				}
			}

			if (!inHeaders)
			{
				int myColCount = 1;

				paramArray = (char***)realloc(paramArray, sizeof(char**) * (rowCount + 1));	// Expand our main array by 1 row

				paramArray[rowCount] = (char**)malloc(sizeof(char*));						// Malloc our new row
				paramArray[rowCount][0] = (char*)malloc(strlen(token) + 1);					// Malloc the first column in the new row
				sprintf(paramArray[rowCount][0], "%s", token);								// Copy the token into the column

				// Keep adding cells to the row as long as we find value tokens on the same line
				while (!(ch == EOF || isnewline(ch)))
				{
					paramArray[rowCount] = (char**)realloc(paramArray[rowCount], sizeof(char*) * ++myColCount);
					paramArray[rowCount][myColCount - 1] = NULL;
					sz = 0;

					ch = ReadToken(myMethodDesc, logger, logData, f, &paramArray[rowCount][myColCount - 1], &sz);
				}

				if (bKeyValuePairs)
				{
					colCount = 2;	// In kvp mode, there should be 2 columns (name and value)
				}
				else if (rowCount == 0)
				{
					colCount = myColCount;	// In 'normal' mode, the first row is Parameter names, which sets the minimum number of columns/cells each row should have.

					logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Parameters Count:[%d]", colCount);
				}

				if (myColCount != colCount)
				{
					if (myColCount > colCount)	// Too-many tokens found in the row
						logger->Log(NULL, LOG_WARNING, 0, myMethodDesc, logData, "Data-Row[%d] has %d columns (%d more than expected). The unexpected 'extra' columns are 'out-of-bounds'; their data not accessible at runtime.", rowCount, myColCount, myColCount - colCount);
					else						// Too-few tokens found in the row
					{	
						logger->Log(NULL, LOG_WARNING, 0, myMethodDesc, logData, "Data-Row[%d] has %d columns (%d fewer than expected). The row will padded with empty-string columns to make up the shortfall.", rowCount, myColCount, colCount- myColCount);

						// Add empty columns/cells to the row until it matches the minumum number required (ensures a nice square grid wrt the Parameter names)
						while (myColCount < colCount)
						{
							paramArray[rowCount] = (char**)realloc(paramArray[rowCount], sizeof(char*) * ++myColCount);	// Expand the current row by 1 column
							paramArray[rowCount][myColCount - 1] = (char*)malloc(1);									// Malloc the new column
							memset(paramArray[rowCount][myColCount - 1], 0, 1);											// Copy empty-string into the column
						}
					}
				}

				if (logData->logLevel >= LOG_DEBUG)
				{
					for (int i = 0; i < myColCount; i++)
						if (bKeyValuePairs)
						{
							if (i == 0)
								logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Key:[%s]", paramArray[rowCount][i]);
							else if (i == 1)
								logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Value:[%s]", paramArray[rowCount][i]);
							else
								logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Unused-Value#%d:[%s]", i - 1, paramArray[rowCount][i]);
						}
						else
						{
							if (rowCount == 0)
								logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Parameter#%d:[%s]", i+1, paramArray[rowCount][i]);
							else
								logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Parameter#%d-Variant[%d]:[%s]", i+1, rowCount - 1, paramArray[rowCount][i]);
						}
				}

				rowCount++;
			}
		}

		fclose(f);

		free(token);

		if (bKeyValuePairs)
			logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Succeeded - Key-Value-Pairs-Count:[%d]", rowCount);
		else
			logger->Log(NULL, LOG_INFO, 0, myMethodDesc, logData, "Succeeded - Group:[%s] Picker:[%s] Wraps:[%s] - Parameters-Count:[%d] Variants-Count:[%d]", group, picker, wraps, colCount, rowCount - 1);
	}
	else
	{
		sts = MESSAGE_ERROR;
		logger->Log(NULL, LOG_ERROR, errno, myMethodDesc, logData, "Failed to open file.");
	}

	free(wideCharFileName);
	free(myMethodDesc);

	return sts;
}
