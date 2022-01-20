#include "web.h"

SE_INT scapaBase64Decode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, char** result, int* resultLen)
{
	SE_INT sts = SUCCESS;
	char* startDelimiter = "[SCAPA_BASE64]";
	char* finishDelimiter = "[/SCAPA_BASE64]";

	//char* result = (char*)malloc(sizeof(char));
	char* next = source;

	char* startIndex = strstr(next, startDelimiter);
	char* finishIndex = strstr(next, finishDelimiter);
	int tmpLen = 0;

	*resultLen = 0;
	*result = (char*)realloc(*result, sizeof(char));
	memset(*result, 0, sizeof(char));

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "scapaBase64Decode - Input:[%s] - Len:[%d]", next, strlen(next));

	while (startIndex && finishIndex && finishIndex > startIndex)
	{
		int prefixLen = startIndex - next;														// Length of the bit before the start delimiter.
		int delimitedLen = finishIndex - (startIndex + (tmpLen = strlen(startDelimiter)));		// Length of the bit between the delimiters.

		char* delimited = (char*)malloc(sizeof(char) * (delimitedLen + 1));			// The bit between the delimiters (delimited).
		char* decoded = NULL;														// The bit between the delimiters, after decoding (decoded).

		//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "scapaBase64Decode - Next: \"%s\"", next);

		memset(delimited, 0, delimitedLen + 1);
		memcpy(delimited, startIndex + tmpLen, delimitedLen);		// Copy the bit from between the delimiters into its own memory space.

		tmpLen = base64Decode(delimited, &decoded);					// Do the Base64 decoding

		if (delimitedLen > 0 && tmpLen == 0)
			sts = FAILURE;

		*result = (char*)realloc(*result, sizeof(char) * ((*resultLen) + prefixLen + tmpLen + 1));	// Expand memory for result.

		memcpy(*result + ((*resultLen) * sizeof(char)), next, prefixLen * sizeof(char));	// Copy the prefix onto the end of the result
		*resultLen += prefixLen;

		memcpy(*result + ((*resultLen) * sizeof(char)), decoded, tmpLen * sizeof(char));	// Copy the prefix onto the end of the result
		*resultLen += tmpLen;
		memset(*result + ((*resultLen) * sizeof(char)), 0, sizeof(char));	// Null-terminate the result so far

		free(delimited);
		free(decoded);

		next = finishIndex + (sizeof(char) * strlen(finishDelimiter));				// Move the starting point for next iteration to after the delimiters

		startIndex = strstr(next, startDelimiter);									// Find the index of the next start delimiter
		finishIndex = strstr(next, finishDelimiter);								// Find the index of the next finish delimiter
	}

	if (next < (source + strlen(source)))
	{
		tmpLen = strlen(next);

		*result = (char*)realloc(*result, sizeof(char) * ((*resultLen) + tmpLen + 1));	// Expand memory for result.
		memcpy(*result + (sizeof(char) * (*resultLen)), next, tmpLen);
		*resultLen += tmpLen;
		memset(*result + (sizeof(char) * (*resultLen)), 0, sizeof(char));
	}

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "scapaBase64Decode - Output:[%s] - Len:[%d]", *result, *resultLen);

	return sts;
}



