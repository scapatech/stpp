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

		while (ReadPath(genFilesEnv, path, &p))
		{
			generalise[i].ImportFile(methodDesc, logger, logData, path);
			i++;
		}

		groupPickerIndices = new int[maxGenGroup];
		for (i = 0; i < maxGenGroup; i++)
			groupPickerIndices[i] = -1;

		logger->Log(NULL, LOG_DEBUG, 0, methodDesc, logData, "Succeeded - %d files/groups loaded", maxGenGroup);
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
	strcpy(*pickerType, generalise[groupId].pickerType);

	return GEN_SUCCESS;
}

int MetaFrameAgent::GetGeneralisationMaxVariants(int groupId)
{
	return generalise[groupId].maxVariants;
}

int MetaFrameAgent::GetGeneralisationParamValue(char* methodDesc, int groupId, char *param, int pickerValue, char **paramVal, char** enckey)
{
	return generalise[groupId].GetParam(methodDesc, logger, logData, param, pickerValue, paramVal, enckey);
}

int MetaFrameAgent::GetGeneralisationGroupIndex(char *group)
{
	for (int i = 0; i < maxGenGroup; i++)
		if (generalise[i].IsGroup(group) == GEN_SUCCESS)
			return i;

	return -1;
}

//-------------------------------- GENERALIZE PUBLIC ------------------------------------------

Generalize::Generalize(void)
{
	paramArray = NULL;
	maxRow = 0;
	maxCol = 0;
	maxVariants = -1;
	strcpy(pickerType, "index");
	strcpy(wraps, "yes");
	strcpy(group, "default");
	strcpy(key, "");
	delim = '0';
	bKeyValuePairs = FALSE;
}


Generalize::~Generalize(void)
{
	if (paramArray)
	{
		for (int i = 0; i < maxRow; i++)
		{
			for (int j = 0; j < maxCol; j++)
				delete[] paramArray[i][j];

			delete[] paramArray[i];
		}

		delete[] paramArray;
		paramArray = NULL;
	}
}


int Generalize::IsGroup(char *groupName)
{
	return _stricmp(groupName, group) == 0 ? GEN_SUCCESS : GEN_ERR;
}

int Generalize::GetParam(char* methodDesc, Logger *logger, LoggerUser *logData, char *param, int pickerIndex, char **paramVal, char **enckey)
{
	char * myMethodDesc = (char*)malloc(strlen(methodDesc) + strlen(param) + 48);
	int rtn = GEN_SUCCESS;

	sprintf(myMethodDesc, "%s::Generalize.getParam('%s' Idx:%d)", methodDesc, param, pickerIndex);

	if (maxVariants > 0)
	{
		if (bKeyValuePairs == TRUE)
		{
			int row = 0;

			for (row = 0; row < maxRow; row++)
				if (_stricmp(paramArray[row][0], param) == 0)
					break;

			if (row < maxRow)
				strcpy(*paramVal, paramArray[row][1]);
			else
				rtn = GEN_PARAM_NOTFOUND;
		}
		else
		{
			int col = 0;

			BOOL encrypted = FALSE;
			size_t len = 0;
			char* tmp = NULL;

			for (col = 0; col < maxCol; col++)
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

					memset(tmp, 0, len+1);

					if (sscanf(paramArray[0][col], "SCAPA_ENCRYPTED[%[^]]]", tmp) == 1 && _stricmp(tmp, param) == 0)
					{
						encrypted = TRUE;
						break;
					}
				}
			}

			free(tmp);

			if (col < maxCol)
			{
				if (pickerIndex > maxVariants - 1) // pickerIndex starts at 0
				{
					if (_stricmp(wraps, "no") == 0)
						rtn = GEN_EXCEEDED_MAXVAR;
					else
					{
						div_t div_result;

						div_result = div(pickerIndex, maxVariants);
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
	}
	else
		rtn = GEN_NODATA;

	free(myMethodDesc);

	return rtn;
}

int Generalize::ImportFile(char* methodDesc, Logger *logger, LoggerUser *logData, char *fileName)
{
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(fileName) + 48));

	int rtn = GEN_ERR;
	FILE *stream;
	fpos_t pos;
	char initParam[1024];
	wchar_t *wideCharFileName = NULL;

	sprintf(myMethodDesc, "%s.ImportFile('%s')\0", methodDesc, fileName);

	logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Started");

	// Note: we are using the wide char version _wfopen and the long files names technique/hack (prepending filename with "\\?\") to handle individual file paths greater than MAX_PATH 

	wideCharFileName = (wchar_t*)malloc(sizeof(wchar_t) * (strlen(fileName) + 16));

	swprintf(wideCharFileName, L"%hs%hs\0", strlen(fileName) > MAX_PATH ? "\\\\?\\" : "", fileName);

	//if ((stream = fopen(fileName, "r")) != NULL)
	if ((stream = _wfopen(wideCharFileName, L"r")) != NULL)
	{
		// read information contained within the gen file
		if (ReadHeaderInfo(myMethodDesc, logger, logData, stream, initParam) != -1)
		{
			// pre-read the rest of file to determine number of rows & cols (save position in file)
			if (fgetpos(stream, &pos) == 0)
			{
				//initialse array for max col size
				for (int i = 0; i < 512; i++)
					maxColSize[i] = 0;

				//size of initial param already read in
				maxColSize[0] = strlen(initParam);

				PreRead(myMethodDesc, logger, logData, stream);

				logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Max-Rows:[%d], Max-Cols:[%d]", maxRow, maxCol);

				// reposition pointer to start of parameters
				if (fsetpos(stream, &pos) == 0)
				{
					// read in the paramaters from gen file
					if (ReadInParams(myMethodDesc, logger, logData, stream, initParam) != -1)
					{
						if (logData->logLevel >= LOG_VERBOSE)
						{
							int col = 0;
							int row = 0;
							char* parameterName = NULL;

							for (col = 0; col < maxCol; col++)
								for (row = 0; row < maxRow; row++)
								{
									if (row == 0)
										parameterName = paramArray[row][col];
									else
										logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Group:[%s], Parameter:[%s] - Variant#%d:[%s]", group, parameterName, row - 1, paramArray[row][col]);
								}
						}

						logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Generalisation data loaded successfully - Parameters:[%d], %sVariants:[%d]", maxCol, maxCol > 1 ? "Max-" : "", maxRow - 1);

						rtn = GEN_SUCCESS;
					}
				}
				else
					logger->Log(NULL, LOG_ERROR, errno, myMethodDesc, logData, "System.fsetpos() failed");
			}
			else
				logger->Log(NULL, LOG_ERROR, errno, myMethodDesc, logData, "System.fgetpos() failed");
		}

		fclose(stream);
	}
	else
		logger->Log(NULL, LOG_ERROR, errno, myMethodDesc, logData, "System._wfopen() failed");

	if (rtn == GEN_ERR)
		maxVariants = -1;

	free(wideCharFileName);
	free(myMethodDesc);

	return rtn;
}


//-------------------------------- GENERALIZE PRIVATE ------------------------------------------

int Generalize::ReadHeaderInfo(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *stream, char *param)
{
	int retVal = GEN_SUCCESS;
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));

	sprintf(myMethodDesc, "%s::ReadHeaderInfo\0", methodDesc);

	// read in the header info if exist else use default
	for (;;)
	{
		retVal = ReadToken(myMethodDesc, logger, logData, stream, param);

		if (retVal == GEN_EOF)
		{
			logger->Log(NULL, LOG_ERROR, 0, myMethodDesc, logData, "EOF reached unexpectedly");

			retVal = -1;
			break;
		}

		if (_stricmp(param, "delim") == 0)
		{
			if (ReadToken(myMethodDesc, logger, logData, stream, param) == GEN_SUCCESS)
			{
				delim = param[0];
				//logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Delim:[%c] (1st char of '%s')", delim, tmp);
			}
		}
		else if (_stricmp(param, "picker") == 0)
		{
			if (ReadToken(myMethodDesc, logger, logData, stream, pickerType) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Picker:[%s]", pickerType);
		}
		else if (_stricmp(param, "wraps") == 0)
		{
			if (ReadToken(myMethodDesc, logger, logData, stream, wraps) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Wraps:[%s]", wraps);
		}
		else if (_stricmp(param, "group") == 0)
		{
			if (ReadToken(myMethodDesc, logger, logData, stream, group) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Group:[%s]", group);
		}
		else if (_stricmp(param, "keyValuePairs") == 0)
		{
			bKeyValuePairs = TRUE;

			if (ReadToken(myMethodDesc, logger, logData, stream, group) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "KeyValuePairs:[%s]", group);
		}
		else if (_stricmp(param, "encryptionKey") == 0)
		{
			if (ReadToken(myMethodDesc, logger, logData, stream, key) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Key:[%s]", key);
		}
		else
		{
			if (retVal == GEN_SUCCESS)
			{
				logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Non-header keyword:[%s] interpreted as end of header section", param);
				break;
			}
		}
	}

	free(myMethodDesc);

	return retVal;
}


int Generalize::PreRead(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *copyStream)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * strlen(methodDesc) + 16);
	int retVal, col = 1;
	BOOL newLine = FALSE;

	sprintf(myMethodDesc, "%s::PreRead\0", methodDesc);

	maxRow = 1;
	maxCol = 0;

	for (;;)
	{
		char param[1024];

		retVal = ReadToken(myMethodDesc, logger, logData, copyStream, param);	// get next string 

		if (retVal == GEN_EOF)			//EOF
		{
			if (maxCol == 0)
				maxCol = col;

			break;
		}
		else if (retVal == GEN_NEWLINE)	//EO line
		{
			if (maxCol == 0)
				maxCol = col;

			col = 0;
			newLine = TRUE;

		}
		else if (retVal == GEN_SUCCESS)
		{
			if (col < 512)// don't want to overfow array
				if ((unsigned)maxColSize[col] < strlen(param))
					maxColSize[col] = strlen(param) + 1;

			col++;				//another parameter

			if (newLine)		//a newline WITH data
			{
				maxRow++;
				newLine = FALSE;

				logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "MaxRow:[%d] MaxCol:[%d]", maxRow, maxCol);
			}
		}
	}

	maxVariants = maxRow - 1;

	free(myMethodDesc);

	return 0;
}


int	 Generalize::ReadInParams(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *stream, char *initParam)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(initParam) + 24));
	int retVal = -1, row = 0, col = 0;
	BOOL newLine = FALSE;
	char param[1024];
	int i, j;
	char* paramName = (char*)malloc(strlen(initParam) + 1);

	sprintf(myMethodDesc, "%s::ReadInParams(%s)\0", methodDesc, initParam);

	// set up dynamic array
	paramArray = new char**[maxRow];
	for (i = 0; i < maxRow; i++)
	{
		paramArray[i] = new char*[maxCol];

		for (j = 0; j < maxCol; j++)
		{
			if (j < 512)
			{
				// set array to max col size + 1 
				paramArray[i][j] = new char[maxColSize[j] + 1];
				memset(paramArray[i][j], 0, maxColSize[j] + 1);
			}
			else
			{
				// set default size for array
				paramArray[i][j] = new char[1024];
				memset(paramArray[i][j], 0, 1024);
			}
		}
	}

	// set the initial parameter (read in with header)

	strcpy(paramArray[row][col], initParam);

	/*
	if ((sscanf(initParam, "SCAPA_ENCRYPTED[%s]", paramName)) == 1)
	{
		strcpy(paramArray[row][col], paramName);
	}
	else
		strcpy(paramArray[row][col], initParam);
	*/

	col++;

	for (;;)
	{
		retVal = ReadToken(myMethodDesc, logger, logData, stream, param);	// get next string 

		if (retVal == GEN_EOF)						//EOF
		{
			break;
		}
		else if (retVal == GEN_SUCCESS)				//another parameter
		{
			logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Row:[%d], Col:[%d], Value:[%s]", row, col, param);

			if (row >= maxRow || col >= maxCol)
			{
				logger->Log(NULL, LOG_ERROR, 0, myMethodDesc, logData, "Unexpected array overflow for Row:[%d], Col:[%d]", row, col);

				free(myMethodDesc);

				return -1;
			}

			sprintf(paramArray[row][col], "%s\0", param);
			col++;
			newLine = FALSE;
		}
		else if (retVal == GEN_NEWLINE)
		{
			if (!newLine)
			{
				row++;
				col = 0;
				newLine = TRUE;
			}
		}
	}

	free(paramName);
	free(myMethodDesc);

	return 0;
}

/**
 * Function: ReadString
 * used by LoadGenFiles function to get individual generalization file nanes
 */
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


int Generalize::ReadToken(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *s)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	int copying, quoted;
	int retval = GEN_EOF;
	char* tmp = s;

	sprintf(myMethodDesc, "%s::ReadToken\0", methodDesc);

	logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Started");

	copying = 0;
	quoted = 0;

	for (;;)
	{
		int ch = getc(f);

		if (ch == EOF)
		{
			if (copying)
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[EOF] - stop copying");

				ungetc(ch, f);
				retval = GEN_SUCCESS;
			}
			else
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[EOF] - not yet copying");

				retval = GEN_EOF;
			}
			break;
		}

		if (copying)
		{
			if (quoted)
			{
				if (isquote(ch))
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - stop copying (quoted)", ch);

					retval = GEN_SUCCESS;
					break;
				}
				else
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - copy (quoted)", ch);

					*s++ = (char)ch;
				}
			}
			else
			{
				if (ch == delim && delim != '0')
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - stop copying (cust-delim)", ch);

					retval = GEN_SUCCESS;
					break;
				}
				else if ((delim == '0') && (isdelim(ch)))
				{
					if (ch == '\t')
						logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[TAB] - stop copying (std-delim)");
					else if (ch == ' ')
						logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[SPACE] - stop copying (std-delim)");
					else
						logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - stop copying (std-delim)", ch);

					retval = GEN_SUCCESS;
					break;
				}
				else if (isnewline(ch))
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%s] - stop copying (newline)", ch == '\r' ? "CR" : "LF");

					retval = GEN_SUCCESS;
					ungetc(ch, f);
					break;
				}
				else
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - copy", ch);

					copying = 1;
					*s++ = (char)ch;
				}
			}
		}
		else
		{
			if (ch == delim && delim != '0')
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - not yet copying (cust-delim)...", ch);
				// do nowt

			}
			else if (delim == '0' && isdelim(ch))
			{
				if (ch == '\t')
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[TAB] - not yet copying (std-delim)...");
				else if (ch == ' ')
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[SPACE] - not yet copying (std-delim)...");
				else
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - not yet copying (std-delim)...", ch);

				retval = GEN_SUCCESS;
				break;

				// do nowt
			}
			else if (isnewline(ch))
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%s] - not yet copying (newline)", ch == '\r' ? "CR" : "LF");

				retval = GEN_NEWLINE;
				break;
			}
			else if (isquote(ch) || ch == '\"')
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - start copying (quoted)", ch);

				copying = 1;
				quoted = 1;
			}
			else
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "char:[%c] - start copying", ch);

				copying = 1;
				quoted = 0;
				*s++ = ch;
			}
		}
	}

	*s++ = (char) '\0';

	if (retval == GEN_SUCCESS)
		logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Success - Token:[%s]", tmp);
	else if (retval == GEN_NEWLINE)
		logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Failed - ERR: GEN_NEWLINE");
	else if (retval == GEN_EOF)
		logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Failed - ERR: GEN_EOF");
	else
		logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Failed - ERR: %d", retval);

	free(myMethodDesc);

	return retval;
}