/***********************************************************************
 * Copyright (C) Scapa Technologies Limited 1998-2003
 *
 * Component: ThinClient wrapper
 * Authors:   Aileen Rankin, Feb 2003
 * Revisions: 
 *
 ***********************************************************************/

#include "generalise.hpp"

#define isquote(ch) (ch == '\"')
#define isnewline(ch) (ch == '\n') || (ch == '\r') 
#define isdelim(ch) (ch == '\t') || (ch == ' ') || (ch == ';') || (ch == '|') || (ch == ',')

//#define LOGGING		//use this for debugging info

#ifdef LOGGING
#include <stdio.h>
#endif


void log(char *msg)
{
	FILE *logStream;

	logStream = fopen("..\\..\\..\\..\\generalise.txt", "a");

	if (logStream == NULL)
	{
		return;
	}

	fputs(msg, logStream);
	fputs("\n", logStream);

	fclose(logStream);
}


Generalise::Generalise(void)
{
	maxVariants = -1;
	pickerValue = -1;

	//set default values
	strcpy(picker, "index");
	strcpy(wraps, "yes");
	strcpy(group, "default");
	delim = '0';
	bKeyValuePairs = FALSE;

	#ifdef LOGGING
	FILE *logStream;
	logStream = fopen("..\\..\\..\\..\\generalise.txt", "w");
	fputs("start", logStream);
	fclose(logStream);
	#endif
}


Generalise::~Generalise(void)
{
	delete[] paramArray;
}


int Generalise::isGroup(char *groupName)
{
	if( _stricmp(groupName, group) == 0 )
	{
		return GEN_SUCCESS;
	}

	return GEN_ERR;
}


void Generalise::setPickerValue(int p)
{
	if(bKeyValuePairs == TRUE)
	{
		pickerValue = 0;
		return;
	}

	pickerValue = p;
}


int Generalise::getPickerValue()
{
	return pickerValue;
}


char* Generalise::getPickerType()
{
	return picker;
}


int Generalise::getMaxVariants()
{
	return maxVariants;
}


int Generalise::getParam(char *param, char **paramVal)
{
	int i;

	if (maxVariants < 1)
	{
		#ifdef LOGGING
		log("getParam - no data");
		#endif

		return GEN_NODATA;
	}

	if(bKeyValuePairs == TRUE)
	{
		//search column 0 for param
		for(i=0; i<maxRow; i++)
		{
			if( _stricmp(paramArray[i][0], param) == 0)
			{
				break;
			}			
		}

		if (i >= maxRow)
		{
			#ifdef LOGGING
			log("getParam - param not found");
			log(param);
			#endif

			return GEN_NOTFOUND;
		}

		strcpy(*paramVal, paramArray[i][1]);
	}
	else
	{
		//search row 0 for param
		for (i=0; i<maxCol; i++)
		{
			if( _stricmp(paramArray[0][i], param) == 0)
			{
				break;
			}
		}

		if (i >= maxCol)
		{
			#ifdef LOGGING
			log("getParam - param not found");
			log(param);
			#endif

			return GEN_NOTFOUND;
		}

		if (pickerValue > maxVariants-1)// pickerValue starts at 0
		{
			if (_stricmp(wraps, "no") == 0)
			{
				// if passed max variants and wrapping is set to no 
				#ifdef LOGGING
				log("getParam - pickerValue > maxVariants && no wrapping");
				#endif

				return GEN_EXCEEDED_MAXVAR;
			}
			else
			{
				div_t div_result;

				#ifdef LOGGING
				log("wrapping");
				#endif

				div_result = div( pickerValue, maxVariants );
				pickerValue = div_result.rem;
			}
		}
		strcpy(*paramVal, paramArray[pickerValue+1][i]);
	}

	return GEN_SUCCESS;
}


int Generalise::importFile(char *fileName)
{
	FILE *stream;
	fpos_t pos;
	char initParam[1024];


	#ifdef LOGGING
	log("start");
	log(fileName);
	#endif

	if ((stream = fopen(fileName, "r")) == NULL)
	{
		#ifdef LOGGING
		log("failed to open file");
		#endif

		maxVariants = -1;

		return GEN_ERR;
	}

	#ifdef LOGGING
	log("file opened");
	#endif

	// read information contained within the gen file
	ReadHeaderInfo(stream, initParam);

	#ifdef LOGGING
	log("header finished");
	log("***************");
	#endif

	// pre read the rest of file to determine number of rows & cols (save position in file)
    if( fgetpos( stream, &pos ) != 0 )
	{
		#ifdef LOGGING
		log("fgetpos error");
		#endif
		maxVariants = -1;
		return GEN_ERR;
	}
	
	//initialse array for max col size
	for(int i=0; i<512; i++)
	{
		maxColSize[i] = 0;
	}
	//size of initial param already read in
	maxColSize[0] = strlen(initParam);
	
	PreRead(stream);

	#ifdef LOGGING
	{
		char buf[1024];
		sprintf (buf, "maxRow = %d, maxCol = %d", maxRow, maxCol);
		log(buf);
		log("***************");
	}
	#endif

	// reposition pointer to start of parameters
	if( fsetpos( stream, &pos ) != 0 )
	{
		#ifdef LOGGING
		log("fsetpos error");
		#endif
		maxVariants = -1;
		return GEN_ERR;
	}

	// read in the paramaters from gen file
	if (ReadInParams(stream, initParam) == -1)
	{
		return GEN_ERR;
	}

	#ifdef LOGGING
	log("finish");
	#endif

	fclose(stream);

	#ifdef LOGGING
	{
		int i, j;

		log ( "*************");
		log ( "STORED PARAMS");
		log ( "*************");

		for (i=0; i<maxRow; i++)
		{
			for (j=0; j<maxCol; j++)
			{
				log(paramArray[i][j]);
			}
		}

		log ( "*************");
	}
	#endif

	return(0);
}


int Generalise::ReadHeaderInfo(FILE *stream, char *param)
{
	int retVal;

	#ifdef LOGGING
	log("***********");
	log("read header");
	#endif

	// read in the header info if exist else use default
	for (;;)
	{
		retVal = ReadFromFile(stream, param);

		if (retVal == GEN_EOF)	// get next string 
		{
			#ifdef LOGGING
			log("reading header - ERROR - EOF reached");
			#endif

			return -1;
		}

		if (_stricmp(param, "delim") == 0)
		{
			#ifdef LOGGING
			log("delim =");
			#endif

			if (ReadFromFile(stream, param) == GEN_SUCCESS)
			{
				#ifdef LOGGING
				log(param);
				#endif
				delim = param[0];
			}
		}
		else if (_stricmp(param, "picker") == 0) 
		{
			#ifdef LOGGING
			log("picker =");
			#endif

			if (ReadFromFile(stream, picker) == GEN_SUCCESS)
			{
				#ifdef LOGGING
				log(picker);
				#endif
			}
		}
		else if (_stricmp(param, "wraps") == 0) 
		{
			#ifdef LOGGING
			log("wraps =");
			#endif

			if (ReadFromFile(stream, wraps) == GEN_SUCCESS)
			{
				#ifdef LOGGING
				log(wraps);
				#endif
			}
		}
		else if (_stricmp(param, "group") == 0) 
		{
			#ifdef LOGGING
			log("group =");
			#endif

			if (ReadFromFile(stream, group) == GEN_SUCCESS)
			{
				#ifdef LOGGING
				log(group);
				#endif
			}
		}
		else if (_stricmp(param, "keyValuePairs") == 0) 
		{
			#ifdef LOGGING
			log("keyValuePairs");
			#endif

			bKeyValuePairs = TRUE;

			if (ReadFromFile(stream, group) == GEN_SUCCESS)
			{
				#ifdef LOGGING
				log(group);
				#endif
			}

		}
		else 
		{
			if (retVal == GEN_SUCCESS )
			{
				#ifdef LOGGING
				log("other =");
				log(param);
				#endif
				break;	
			}
		}
	}
	return 0;
}


int Generalise::PreRead(FILE *copyStream)
{
	int retVal, col = 1;
	BOOL newLine = FALSE;

	maxRow = 1;
	maxCol = 0;

	for (;;)
	{
		char param[1024];

		retVal = ReadFromFile(copyStream, param);	// get next string 

		if ( retVal == GEN_EOF )			//EOF
		{
			if (maxCol == 0)
				maxCol = col; 

			break;
		}
		else if ( retVal == GEN_NEWLINE )	//EO line
		{
			if (maxCol == 0)
			{
				maxCol = col;
			}
			col = 0;
			newLine = TRUE;

		}
		else if ( retVal == GEN_SUCCESS )
		{
			if (col < 512)// don't want to overfow array
			{
				if ((unsigned)maxColSize[col] < strlen(param))
				{
					maxColSize[col] = strlen(param) + 1;
				}
			}

			col++;				//another parameter

			if (newLine)		//a newline WITH data
			{
				maxRow++;
				newLine = FALSE;
			}
		}
	}

	maxVariants = maxRow -1; 

	return 0;
}


int	 Generalise::ReadInParams(FILE *stream, char *initParam)
{
	int retVal, row = 0, col = 0;
	BOOL newLine = FALSE;
	char param[1024];
	int i, j;

	#ifdef LOGGING
	log("STORE PARAMS");
	#endif	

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
				paramArray[i][j] = new char[maxColSize[j]];
			}
			else
			{
				// set default size for array
				paramArray[i][j] = new char[1024];
			}
		}
	}

	#ifdef LOGGING
	log("Array allocated");
	#endif	

	// set the initial parameter (read in with header)
	strcpy(paramArray[row][col], initParam);

	#ifdef LOGGING
	log(paramArray[row][col]);
	#endif	

	col++;

	for (;;)
	{
		retVal = ReadFromFile(stream, param);	// get next string 

		if ( retVal == GEN_EOF)						//EOF
		{
			break;
		}
		else if (retVal == GEN_SUCCESS)				//another parameter
		{
			#ifdef LOGGING
			char buf[1024];
			sprintf (buf, "row = %d, col = %d, param = %s ", row, col, param);
			log( buf);
			#endif

			if (row >= maxRow || col >= maxCol)
			{
				#ifdef LOGGING
				log( "** ERROR ** : overflow ");
				#endif

				return -1;
			}

			strcpy(paramArray[row][col], param);
			col++;	
			newLine = FALSE;
		}
		else if (retVal == GEN_NEWLINE)			
		{
			if (!newLine)
			{
				#ifdef LOGGING
				log("NEWLINE");
				#endif
				row++;
				col = 0;
				newLine = TRUE;
			}
		}
	}

	return 0;
}


int Generalise::ReadFromFile(FILE *f, char *s)
{
	int copying, quoted;
	int retval = GEN_EOF;

	copying = 0;
	quoted  = 0;

	for (;;)
	{
		int ch = getc(f);

		if (ch == EOF)
		{
			#ifdef LOGGING_EXTRA
			log("EOF");
			#endif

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
					#ifdef LOGGING_EXTRA
					log("copying - quoted - isquote: retVal == GEN_SUCCESS");
					#endif

					retval = GEN_SUCCESS;
					break;
				}
				else
				{
					#ifdef LOGGING_EXTRA
					log("copying - quoted - not quote");
					#endif

					*s++ = (char) ch;
				}
			}
			else
			{
				if (ch == delim && delim != '0')
				{
					#ifdef LOGGING_EXTRA
					log("copying - manual delim");
					#endif

					retval = GEN_SUCCESS;
					break;
				}
				else
				if ((delim == '0') && (isdelim(ch)))
				{
					#ifdef LOGGING_EXTRA
					log("copying - isdelim: retVal == GEN_SUCCESS");
					#endif

					retval = GEN_SUCCESS;
					break;
				}
				else
				if (isnewline(ch))
				{
					#ifdef LOGGING_EXTRA
					log("copying - isnewline: retVal == GEN_SUCCESS");
					#endif

					retval = GEN_SUCCESS;
					ungetc(ch, f);
					break;
				}
				else 
				{
					#ifdef LOGGING_EXTRA
						log("copying");
					#endif

					copying = 1;
					*s++ = (char) ch;
				}
			}
		}
		else
		{
			if (ch == delim && delim != '0')
			{
				#ifdef LOGGING_EXTRA
				log("not copying - manual delim");
				#endif
				/* do nowt */

			}
			else
			if (delim == '0' && isdelim(ch))
			{
				#ifdef LOGGING_EXTRA
				log("not copying - isdelim");
				#endif

				/* do nowt */
			}
			else
			if (isnewline(ch))
			{
				#ifdef LOGGING_EXTRA
				log("not copying - isnewline: retVal == GEN_NEWLINE");
				#endif

				retval = GEN_NEWLINE;
				break;
			}
			else
			if (isquote(ch) || ch == '\"')
			{
				#ifdef LOGGING_EXTRA
				log("start copying - isquote");
				#endif

				copying = 1;
				quoted  = 1;
			}
			else
			{
				#ifdef LOGGING_EXTRA
				log("start copying");
				#endif

				copying = 1;
				quoted  = 0;
				*s++ = ch;
			}
		}
	}

	*s++ = (char) '\0';
	return retval;
}


