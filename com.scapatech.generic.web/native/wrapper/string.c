#include "web.h"

SE_INT parse(SE_HANDLE* handle, char* start, char* finish, int* occurrence, SE_STRING* resultString, char* searchString, int* size)
{
	int		i;
	int		tempOccurrence = *occurrence;
	char*	tempStart = searchString;
	char*	tempEnd;

	for (i = 0; i < tempOccurrence; i++)
	{
		tempStart = strstr(tempStart, start);

		if (tempStart == NULL)
			return PARSE_STRING_NOT_FOUND;

		tempStart += 1;
		(*occurrence) -= 1;
	}

	if ((tempStart = strstr(tempStart, start)) != NULL)
	{
		tempStart += strlen(start);

		if ((tempEnd = strstr(tempStart, finish)) != NULL)
		{
			if (resultString->data != NULL)
			{
				if ((tempEnd - tempStart) > (resultString->size - 2))
				{
					(*size) = (tempEnd - tempStart);

					return PARSE_STRING_RESULT_STRING_TOO_SMALL;
				}
				else
				{
					memcpy(resultString->data, tempStart, tempEnd - tempStart);
					resultString->data[tempEnd - tempStart] = '\0';

					return PARSE_STRING_FOUND;
				}
			}
			else
				return FAILURE;
		}
		else
			return PARSE_STRING_NOT_FOUND;
	}
	else
		return PARSE_STRING_NOT_FOUND;

	return FAILURE;
}

/**
 * Case-insensitive string matcher
 */
char* stristr(char* data, char* term)
{
	BOOL found = FALSE;
	int iData = 0;
	int iTerm = 0;
	int dataLen = strlen(data);
	int termLen = strlen(term);

	while (!found && iData + termLen <= dataLen)
	{
		iTerm = 0;
		found = TRUE;

		while (found && iTerm < termLen)
			if ((found = tolower(data[iData + iTerm]) == tolower(term[iTerm])))
				iTerm++;

		if (!found)
			iData++;
	}

	return found ? data + iData : NULL;
}

/*
 * memmem() is similar to standard strstr() except that it searches its source string up to a given length,
 * regardless of whether it encounters any terminating NULL chars in the source string (memory block).
 */
char* memmem(const char* str, const char* sub, int len)
{
	const char* cursor = str;
	BOOL matched = FALSE;
	char *firstCharMatch = NULL;
	int subLen = strlen(sub);

	while (!matched && (firstCharMatch = memchr(cursor, sub[0], len)) != NULL)
	{
		matched = TRUE;

		for (int i = 1; i < subLen && matched; i++)
			if ((firstCharMatch - str) + i < len)
				matched = firstCharMatch[i] == sub[i];
			else
				matched = FALSE;

		if (!matched)
		{
			cursor = firstCharMatch + 1;
			firstCharMatch = NULL;
		}
	}

	return firstCharMatch;
}

BOOL isWhitespace(char c, BOOL includeNull)
{
	return memchr(" \f\n\r\t\v\0", c, includeNull ? 7 : 6) != NULL;
}

BOOL string2Int(char* str, int radix, long long *result, char** customErr)
{
	BOOL valid = FALSE;
	char* end = NULL;
	long long tmp = 0L;

	SetLastError(0);

	tmp = strtoll(str, &end, radix);

	if (*end == 0)	// Means the conversion finished at the end of the string, so all is well, so far.
	{
		if (tmp == 0L)
			valid = end != str && !GetLastError();	// A zero result might mean conversion failure - if the string was empty, or if a system error has been generated.
		else
			valid = TRUE;	// Otherwise, a non-zero result must mean success.
	}

	if (valid)
		*result = tmp;
	else if (strcmp(str, ""))
	{
		*customErr = realloc(*customErr, 180);
		sprintf(*customErr, "Value is not parseable as a base%d integer - it contains one or more non-numeric, possibly non-printing, characters\0", radix);
	}
	else
	{
		*customErr = realloc(*customErr, 100);
		sprintf(*customErr, "Value is not parseable as a base%d integer - it is the empty string\0", radix);
	}

	return valid;
}

void convertToLower(char* string)
{
	if (string)
	{
		int i = 0;
		while (string[i])
		{
			string[i] = tolower(string[i]);
			i++;
		}
	}
}

wchar_t* getWideChars(char* multiByte, unsigned int codePage)
{
	int len = MultiByteToWideChar(codePage, 0, multiByte, -1, NULL, 0);
	wchar_t* wide = (wchar_t *)malloc(sizeof(wchar_t) * len);
	MultiByteToWideChar(codePage, 0, multiByte, -1, wide, len);

	return wide;
}

int getWideCharCount(char* multiByte, unsigned int codePage)
{
	wchar_t* wide = getWideChars(multiByte, codePage);
	int len = lstrlenW(wide);
	free(wide);
	return len;
}

char* getMultiByteChars(wchar_t* wide, unsigned int codePage)
{
	int len = WideCharToMultiByte(codePage, 0, wide, -1, NULL, 0, NULL, NULL);
	char* multiByte = (char*)malloc(sizeof(char) * len);
	WideCharToMultiByte(codePage, 0, wide, -1, multiByte, len, NULL, NULL);

	return multiByte;
}

void stepThruMBCS(char* thing)
{
	byte* b = (byte*)thing;
	int count = strlen(thing);
	int i = 0;

	//while (*b != 0 && i < 6)
	while (i < count)
	{
		printf("Byte[%d] %03u %02X %c\n", i, *b, *b, *b);
		b++;
		i++;
	}
}

void stepThruWS(wchar_t* thing)
{
	byte* b = (byte*)thing;
	int count = lstrlenW(thing) * 2;
	int i = 0;

	//while (*b != 0 && i < 6)
	while (i < count)
	{
		printf("Byte[%d] %03u %02X %c\n", i, *b, *b, *b);
		b++;
		i++;
	}
}

char* trim(char *str)
{
	char* trimmed = NULL;
	int len = str ? strlen(str) : 0;

	while (len && isWhitespace(str[0], FALSE))
	{
		str++;
		len--;
	}

	while (len && isWhitespace(str[len - 1], FALSE))
		len--;

	trimmed = malloc(len + 1);
	memcpy(trimmed, str, len);
	memset(trimmed + len, 0, 1);

	return trimmed;
}