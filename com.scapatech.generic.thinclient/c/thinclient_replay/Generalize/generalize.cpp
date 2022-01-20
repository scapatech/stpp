/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998-2004
 *
 * Component: ThickClient generalize
 * Authors:   Aileen Rankin, June 2004
 * Revisions: 
 *
 ***********************************************************************/

#include "generalize.hpp"
#include <wchar.h>

#define isquote(ch) (ch == '\"')
#define isnewline(ch) (ch == '\n') || (ch == '\r') 
#define isdelim(ch) (ch == '\t') || (ch == ' ') || (ch == ';') || (ch == '|') || (ch == ',')

BOOL WINAPI DllMain(HINSTANCE hinstDLL, DWORD fdwReason, LPVOID lpvReserved)
{
	switch (fdwReason)
	{
		case DLL_PROCESS_ATTACH:
		{
			generalize = NULL;
		}
		break;

		case DLL_PROCESS_DETACH:
		{
			if (generalize)
			{
				delete [] generalize;
				generalize = NULL;
			}
		}
		break;

		default:
		{
		}
		break;
	}

	return TRUE;
}

/**
 * Function: LoadGenFiles
 * Instantiates generalization data
 */
int LoadGenFiles(char *genFiles)
{
	char methodDesc[] = "LoadGenFiles\0";
	int p = 0;
	int i = 0;
	char* path = (char*)malloc(sizeof(char) * (strlen(genFiles) + 1));
	LoggerUser logData;
	Logger *logger = new Logger();

	logger->initialise(&logData, "Scapa_Generalize", Logger::GetEnvironmentLogLevel("SCAPA_GENERALIZE_LOGLEVEL", LOG_ERROR));

	if (generalize)
		delete [] generalize;

	generalize = NULL;

	maxGenGroup = 0;

	while (ReadPath(methodDesc, logger, &logData, genFiles, path, &p))
	{
		logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, &logData, "Generalisation File %d: [%s]", ++i, path);
		maxGenGroup++;
	}

	p = 0;
	i = 0;

	if (maxGenGroup > 0)
	{
		generalize = new Generalize[maxGenGroup];

		while (ReadPath(methodDesc, logger, &logData, genFiles, path, &p))
		{
			generalize[i].ImportFile(methodDesc, logger, &logData, path);
			i++;
		}
	}

	logger->Log(NULL, LOG_VERBOSE, 0, methodDesc, &logData, "%d generalisation files loaded", maxGenGroup);

	if (maxGenGroup == 0)
		maxGenGroup = -1;

	free(path);

	logger->finalise(&logData);

	return maxGenGroup;
}

int GetPickerType(int groupId, char **pickerType)
{
	strcpy(*pickerType, generalize[groupId].pickerType);

	return GEN_SUCCESS;
}

int GetMaxVariants(int groupId)
{
	return generalize[groupId].maxVariants;
}

int GetParamValue(int groupId, char *param, int pickerValue, char **paramVal)
{
	return generalize[groupId].GetParam(param, pickerValue, paramVal);
}

int GetGroupIndex(char *group)
{
	for(int i=0; i<maxGenGroup; i++)
		if (generalize[i].IsGroup(group) == GEN_SUCCESS)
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
	delim = '0';
	bKeyValuePairs = FALSE;
}


Generalize::~Generalize(void)
{
	if (paramArray)
	{
		for (int i=0; i<maxRow; i++)
		{
			for (int j=0; j<maxCol; j++)
				delete[] paramArray[i][j];

			delete[] paramArray[i];
		}

		delete[] paramArray;
		paramArray = NULL;
	}
}


int Generalize::IsGroup(char *groupName)
{
	return _stricmp(groupName, group)==0?GEN_SUCCESS:GEN_ERR;
}

int Generalize::GetParam(char *param, int pickerValue, char **paramVal)
{
	int i;

	if (maxVariants < 1)
		return GEN_NODATA;

	if(bKeyValuePairs == TRUE)
	{
		//search column 0 for param
		for(i=0; i<maxRow; i++)
			if( _stricmp(paramArray[i][0], param) == 0)
				break;

		if (i >= maxRow)
			return GEN_PARAM_NOTFOUND;

		strcpy(*paramVal, paramArray[i][1]);
	}
	else
	{
		//search row 0 for param
		for (i=0; i<maxCol; i++)
			if( _stricmp(paramArray[0][i], param) == 0)
				break;

		if (i >= maxCol)
			return GEN_PARAM_NOTFOUND;

		if (pickerValue > maxVariants-1)// pickerValue starts at 0
		{
			if (_stricmp(wraps, "no") == 0)
			{
				return GEN_EXCEEDED_MAXVAR;
			}
			else
			{
				div_t div_result;

				div_result = div( pickerValue, maxVariants );
				pickerValue = div_result.rem;
			}
		}

		strcpy(*paramVal, paramArray[pickerValue+1][i]);
	}

	return GEN_SUCCESS;
}


int Generalize::ImportFile(char* methodDesc, Logger *logger, LoggerUser *logData, char *fileName)
{
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(fileName) + 24));

	int rtn = GEN_ERR;
	FILE *stream;
	fpos_t pos;
	char initParam[1024];
	wchar_t *wideCharFileName = NULL;

	sprintf(myMethodDesc, "%s::ImportFile('%s')\0", methodDesc, fileName);

	logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Started");

	// Note: we are using the wide char version _wfopen and the long files names technique/hack (prepending filename with "\\?\") to handle individual file paths greater than MAX_PATH 
	
	wideCharFileName = (wchar_t*)malloc(sizeof(wchar_t) * (strlen(fileName) + 16));

	swprintf(wideCharFileName, L"%hs%hs\0", strlen(fileName) > MAX_PATH ? "\\\\?\\":"", fileName);

	//if ((stream = fopen(fileName, "r")) != NULL)
	if ((stream = _wfopen(wideCharFileName, L"r")) != NULL)
	{
		// read information contained within the gen file
		if (ReadHeaderInfo(myMethodDesc, logger, logData, stream, initParam) != -1)
		{
			// pre-read the rest of file to determine number of rows & cols (save position in file)
			if(fgetpos(stream, &pos) == 0)
			{
				//initialse array for max col size
				for(int i=0; i<512; i++)
					maxColSize[i] = 0;

				//size of initial param already read in
				maxColSize[0] = strlen(initParam);
				
				PreRead(myMethodDesc, logger, logData, stream);

				logger->Log(NULL, LOG_DEBUG, 0, myMethodDesc, logData, "Max-Rows:[%d], Max-Cols:[%d]", maxRow, maxCol);

				// reposition pointer to start of parameters
				if(fsetpos(stream, &pos) == 0)
				{
					// read in the paramaters from gen file
					if (ReadInParams(myMethodDesc, logger, logData, stream, initParam) != -1)
					{
						if (logData->logLevel >= LOG_VERBOSE)
						{
							int col=0;
							int row=0;
							char* parameterName = NULL;

							for (col=0; col<maxCol; col++)
								for (row=0; row<maxRow; row++)
								{
									if (row==0)
										parameterName = paramArray[row][col];
									else
										logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Group:[%s], Parameter:[%s] - Variant#%d:[%s]", group, parameterName, row-1, paramArray[row][col]);
								}
						}

						logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Generalisation data loaded successfully - Parameters:[%d], %sVariants:[%d]", maxCol, maxCol>1?"Max-":"", maxRow-1);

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
		retVal = ReadFromFile(myMethodDesc, logger, logData, stream, param);

		if (retVal == GEN_EOF)
		{
			logger->Log(NULL, LOG_ERROR, 0, myMethodDesc, logData, "EOF reached unexpectedly");

			retVal = -1;
			break;
		}

		if (_stricmp(param, "delim") == 0)
		{
			if (ReadFromFile(myMethodDesc, logger, logData, stream, param) == GEN_SUCCESS)
			{
				delim = param[0];
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Delim:[%s]", delim);
			}
		}
		else if (_stricmp(param, "picker") == 0) 
		{
			if (ReadFromFile(myMethodDesc, logger, logData, stream, pickerType) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Picker:[%s]", pickerType);
		}
		else if (_stricmp(param, "wraps") == 0) 
		{
			if (ReadFromFile(myMethodDesc, logger, logData, stream, wraps) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Wraps:[%s]", wraps);
		}
		else if (_stricmp(param, "group") == 0) 
		{
			if (ReadFromFile(myMethodDesc, logger, logData, stream, group) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "Group:[%s]", group);
		}
		else if (_stricmp(param, "keyValuePairs") == 0) 
		{
			bKeyValuePairs = TRUE;

			if (ReadFromFile(myMethodDesc, logger, logData, stream, group) == GEN_SUCCESS)
				logger->Log(NULL, LOG_VERBOSE, 0, myMethodDesc, logData, "KeyValuePairs:[%s]", group);
		}
		else 
		{
			if (retVal == GEN_SUCCESS )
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

		retVal = ReadFromFile(myMethodDesc, logger, logData, copyStream, param);	// get next string 

		if ( retVal == GEN_EOF )			//EOF
		{
			if (maxCol == 0)
				maxCol = col; 

			break;
		}
		else if ( retVal == GEN_NEWLINE )	//EO line
		{
			if (maxCol == 0)
				maxCol = col;

			col = 0;
			newLine = TRUE;

		}
		else if ( retVal == GEN_SUCCESS )
		{
			if (col < 512)// don't want to overfow array
				if ((unsigned)maxColSize[col] < strlen(param))
					maxColSize[col] = strlen(param) + 1;

			col++;				//another parameter

			if (newLine)		//a newline WITH data
			{
				maxRow++;
				newLine = FALSE;

				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "MaxRow:[%d]", maxRow);
			}
		}
	}

	maxVariants = maxRow-1; 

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

	sprintf(myMethodDesc, "%s::ReadInParams(%s)\0", methodDesc, initParam);

	// set up dynamic array
	paramArray = new char**[maxRow];
	for (i=0; i<maxRow; i++)
	{
		paramArray[i] = new char*[maxCol];

		for (j=0; j<maxCol; j++)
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

	col++;

	for (;;)
	{
		retVal = ReadFromFile(myMethodDesc, logger, logData, stream, param);	// get next string 

		if ( retVal == GEN_EOF)						//EOF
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

	free(myMethodDesc);

	return 0;
}

/**
 * Function: ReadString
 * used by LoadGenFiles function to get individual generalization file nanes
 */
int ReadPath(char* methodDesc, Logger *logger, LoggerUser *logData, char *f, char *s, int *p)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	int copying = 0;

	sprintf(myMethodDesc, "%s::ReadPath\0", methodDesc);

	for (;;)
	{
		char ch = f[*p];
		*p = *p + 1;
	
		if (ch == '\0')
		{
			if (copying)
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Copying EOF");
				
				*p = *p - 1;
			}
			else
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Not copying EOF");

				free(myMethodDesc);
				
				return FALSE;
			}
			break;
		}

		if (copying)
		{
			if (ch == '\t' || ch == ';' || ch == ',')
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Copying  - found separator:[%c]", ch);

				break;
			}
			else
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Copying char:[%c]", ch);

				*s++ = (char) ch;
			}
		}
		else
		{
			if (ch == '\t' || ch == ';' || ch == ',')
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Not copying - found separator:[%c]", ch);

				/* do nowt */
			}
			else
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "Copying char:[%c] (Start)", ch);

				copying = 1;
				*s++ = (char) ch;
			}
		}
	}

	*s++ = (char) '\0';

	free(myMethodDesc);

	return TRUE;
}


int Generalize::ReadFromFile(char* methodDesc, Logger *logger, LoggerUser *logData, FILE *f, char *s)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	int copying, quoted;
	int retval = GEN_EOF;

	sprintf(myMethodDesc, "%s::ReadFromFile\0", methodDesc);

	copying = 0;
	quoted  = 0;

	for (;;)
	{
		int ch = getc(f);

		if (ch == EOF)
		{
			logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "EOF");

			if (copying)
			{
				ungetc(ch, f);
				retval = GEN_SUCCESS;
			}
			else
			{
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
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - copying - quoted - isquote: retVal == GEN_SUCCESS", ch);
					
					retval = GEN_SUCCESS;
					break;
				}
				else
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - copying - quoted - non-quote", ch);

					*s++ = (char) ch;
				}
			}
			else
			{
				if (ch == delim && delim != '0')
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - copying - manual delim", ch);

					retval = GEN_SUCCESS;
					break;
				}
				else
				if ((delim == '0') && (isdelim(ch)))
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - copying - isdelim: retVal == GEN_SUCCESS", ch);

					retval = GEN_SUCCESS;
					break;
				}
				else
				if (isnewline(ch))
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[newline] - copying - isnewline: retVal == GEN_SUCCESS");

					retval = GEN_SUCCESS;
					ungetc(ch, f);
					break;
				}
				else 
				{
					logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - copying", ch);

					copying = 1;
					*s++ = (char) ch;
				}
			}
		}
		else
		{
			if (ch == delim && delim != '0')
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - not copying - manual delim", ch);

				/* do nowt */

			}
			else
			if (delim == '0' && isdelim(ch))
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - not copying - isdelim", ch);

				/* do nowt */
			}
			else
			if (isnewline(ch))
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[newline] - not copying - isnewline: retVal == GEN_NEWLINE");

				retval = GEN_NEWLINE;
				break;
			}
			else
			if (isquote(ch) || ch == '\"')
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - start copying - isquote", ch);

				copying = 1;
				quoted  = 1;
			}
			else
			{
				logger->Log(NULL, LOG_DEBUG_PLUS, 0, myMethodDesc, logData, "[%c] - start copying", ch);

				copying = 1;
				quoted  = 0;
				*s++ = ch;
			}
		}
	}

	*s++ = (char) '\0';

	free(myMethodDesc);

	return retval;
}