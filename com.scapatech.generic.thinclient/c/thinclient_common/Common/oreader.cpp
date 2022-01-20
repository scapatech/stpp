#include "oreader.h"

ObjectReader::ObjectReader()
{
	propbuf = NULL;
	valbuf = NULL;
	allover = FALSE;
	bufsize = DEFAULT_BUFSIZE;
	f = NULL;
}

ObjectReader::~ObjectReader(void)
{
	if(f)
	{
		fclose(f);
	}

	if(propbuf)
	{
		free(propbuf);
		propbuf = NULL;
	}

	if(valbuf)
	{
		free(valbuf);
		valbuf = NULL;
	}

}

int ObjectReader::Open(char *file)
{
	if (strstr(file, ".ica") != NULL || strstr(file, ".ini") != NULL || strstr(file, ".rdp") != NULL)
	{
		// recovery config file
		if((f = fopen(file, "r")) == NULL)
			return READER_ERROR;
	}
	else
	{
		// recovery config contents
		if ((f = tmpfile()) == NULL)
			return READER_ERROR+1;

		// write contents of configFile to file
		fputs(file, f);
		rewind( f );
	}

	if((propbuf = (char *)malloc(DEFAULT_BUFSIZE)) == NULL)
	{
		return READER_ERROR;
	}

	if((valbuf = (char *)malloc(DEFAULT_BUFSIZE)) == NULL)
	{
		return READER_ERROR;
	}

	return READER_SUCCESS;
}

int ObjectReader::Close(void)
{
	fclose(f);
	return READER_SUCCESS;
}

int ObjectReader::ParseNextLine(int *pPlen, int *pVlen, BOOL bRDP)
{
	BOOL eol = FALSE;
	BOOL equaled = FALSE;
	BOOL commented = FALSE;
	int p, v, n;
	char c;

	p = 0;
	v = 0;
	n = 0;

	if(allover)
	{
		return READER_ERROR;
	}

	while(!eol)
	{		
		c = fgetc(f);

		n++;

		if(n > bufsize)
		{
			bufsize *= 2;
			
			if((propbuf = (char *)realloc(propbuf, bufsize + 1)) == NULL)
			{
				return READER_ERROR;
			}

			if((valbuf = (char *)realloc(valbuf, bufsize + 1)) == NULL)
			{
				return READER_ERROR;
			}		
		}

		switch(c)
		{
			case '=':
			{
				if(!commented)
				{
					equaled = TRUE;
				}
			}
			break;

			case EOF: 
			{
				eol = TRUE;
				allover = TRUE;
			}
			break;

			case '\n':
			{
				eol = TRUE;
			}
			break;

			case ';':
			{
				//if RDP then ';' is a comment
				if (bRDP)
				{
					commented = TRUE;
					break;
				}
			}

			default:
			{
				if(!commented)
				{
					if(!equaled)
					{
						propbuf[p++] = c;
					}
					else
					{
						valbuf[v++] = c;
					}
				}
			}
			break;	
		}
	}

	propbuf[p] = '\0';
	valbuf[v] = '\0';

	*pPlen = strlen(propbuf) + 1;
	*pVlen = strlen(valbuf) + 1;

	return READER_SUCCESS;
}

int ObjectReader::GetNextProperty(char *property, char *value)
{
	strcpy(property, propbuf);
	strcpy(value, valbuf);
	
	return READER_SUCCESS;
}

BOOL ObjectReader::AllOver(void)
{
	return allover;
}

