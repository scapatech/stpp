#include "web.h"

int PCT_ENC_LEN = 3;

char* scapaUrlEncode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source)
{
	//server=[SCAPA_URLENC]onbmc-s[/SCAPA_URLENC]&rtl=[SCAPA_URLENC][/SCAPA_URLENC]&windowID=[SCAPA_URLENC]5[/SCAPA_URLENC]&fieldid=[SCAPA_URLENC]304059700[/SCAPA_URLENC]&eventtype=get-key&eventdata=[SCAPA_URLENC]onbmc-s:service_desk:13125694134711238[/SCAPA_URLENC]

	char* startDelimiter = "[SCAPA_URLENC]";
	char* finishDelimiter = "[/SCAPA_URLENC]";

	char* result = (char*)malloc(sizeof(char));
	char* next = source;

	char* startIndex = strstr(next, startDelimiter);
	char* finishIndex = strstr(next, finishDelimiter);

	sprintf(result, "\0");

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Input:  \"%s\"", next);

	while (startIndex && finishIndex && finishIndex > startIndex)
	{
		int prefixLen = startIndex - next;											// Length of the bit before the start delimiter.
		int delimitedLen = finishIndex - (startIndex + strlen(startDelimiter));		// Length of the bit between the delimiters.

		char* delimited = (char*)malloc(sizeof(char) * (delimitedLen + 1));			// The bit between the delimiters (delimited).
		char* decoded = NULL;														// The bit between the delimiters, after decoding (decoded).
		int decodedLen = 0;
		int resultLen = strlen(result);

		//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Next: \"%s\"", next);

		memset(delimited, 0, delimitedLen + 1);
		memcpy(delimited, startIndex + strlen(startDelimiter), delimitedLen);		// Copy the bit from between the delimiters into its own memory space.
		decoded = urlEncode(delimited, FALSE);										// URL Encode it.

		//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "\"%s\" = \"%s\"", delimited, decoded);

		decodedLen = strlen(decoded);

		result = (char*)realloc(result, sizeof(char) * (resultLen + prefixLen + decodedLen + 1));	// Expand memory for result.

		memcpy(result + (sizeof(char) * resultLen), next, prefixLen * sizeof(char));				// Copy the prefix onto the end of the result
		resultLen += prefixLen;

		memcpy(result + (sizeof(char) * resultLen), decoded, decodedLen * sizeof(char));			// Copy the decoded bit onto the end of the result.
		resultLen += decodedLen;

		memset(result + (sizeof(char) * resultLen), '\0', sizeof(char));							// Null-terminate the result so far

		//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Result: \"%s\"", result);

		free(delimited);
		free(decoded);

		next = finishIndex + (sizeof(char) * strlen(finishDelimiter));				// Move the starting point for next iteration to after the delimiters

		startIndex = strstr(next, startDelimiter);									// Find the index of the next start delimiter
		finishIndex = strstr(next, finishDelimiter);								// Find the index of the next finish delimiter
	}

	if (next < (source + strlen(source)))
	{
		int resultLen = strlen(result);
		int nextLen = strlen(next);

		result = (char*)realloc(result, sizeof(char) * (resultLen + nextLen + 1));	// Expand memory for result.

		memcpy(result + (sizeof(char) * resultLen), next, nextLen * sizeof(char));
		resultLen += nextLen;
		memset(result + (sizeof(char) * resultLen), '\0', sizeof(char));
		//sprintf(result + resultLen, "%s\0", next);
	}

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Output: \"%s\"", result);

	return result;
}

BOOL shouldUrlEncodeChar(unsigned int c, BOOL url)
{
	return
		(c <= 31 || c >= 127)							// control characters and non-ascii characters
		||
		(wcschr(L" \"<>#%{}|\\^~[]`", (wchar_t)c))		// unsafe characters
		||
		(!url && wcschr(L"$&+,/:;=?@", (wchar_t)c));	// url reserved characters
}

char* urlEncode(char* nocoded, BOOL url)
{
	//
	// Our input (char* nocoded) is a null-terminated string of 8-bit chars (just bytes really).
	// This input string value must be UTF-8 encoded, meaning that each valid, readable (real) Unicode character may be represented by (encoded as) anything from 1 to 4 of our underlying 8-bit chars/bytes
	//

	wchar_t* data = getWideChars(nocoded, CP_UTF8);	// Convert our UTF-8 encoded char* string to a wchar_t* string - so we can step through the string wide-character-by-wide-character.

	int len = lstrlenW(data);
	int encodedLen = 0;
	char* encoded = NULL;
	unsigned int c = 0;
	int i = 0;

	//
	// Note - although we now have a null-terminated string of 16-bit wide_chars, we do not yet have a 1-to-1 mapping with those tantalising, valid, readable (real) Unicode characters.
	// This is because Unicode characters/scalar-code-points in the range 0x10000 to 0x10FFFF are actually represented by (encoded as) 2 underlying 16-bit wide_chars (known as a surrogate pair).
	//

	//
	// First we calculate the required length for the encoded string
	// by looping through the raw string char by char, and accumulating a total length
	// based on the encoding length required for each character.
	//
	// Each wide character may require anything from 1 to 12 characters to encode it, depending on how high up the Unicode code points table it is.
	//
	for (i = 0; i < len; i++)
	{
		c = data[i];

		//printf("urlEncode - wchar[%d]:%u\n", i, c);

		if (shouldUrlEncodeChar(c, url))
		{
			if (c < 0x80)							// Unicode code points less than 128 are encoded as a single percent-endcoding, e.g. '~' = 126 = 0x7E becomes %7E
				encodedLen += PCT_ENC_LEN;
			else if (c < 0x800)						// Unicode code points greater than 127 but less 2048 are encoded as a pair of percent-endcodings, e.g. 'ü' = 252 = 0xFC becomes %C3%BC
				encodedLen += (PCT_ENC_LEN * 2);
			else if (c < 0xD800 || c >= 0xE000)		// Unicode code points greater than 2047 but less than 55296 are encoded as a triplet of percent-encodings, e.g. '€' = 8364 = 0x20AC becomes %E2%82%EA
				encodedLen += (PCT_ENC_LEN * 3);
			else									// Otherwise Unicode code points are stored as a quadruplet of percent-encodings, e.g. 'han character' = 131210 = 0x2008A becomes %F0%A0%82%8A
			{
				encodedLen += (PCT_ENC_LEN * 4);

				// The single Unicode character, outside the Basic Multilingual Plane, is represented in UTF-16 by 2 wide chars,
				// so we don't consider the next wide character in the raw string wrt the overall length of the encoded string,
				// so skip past it.
				i++;
			}
		}
		else
			encodedLen++;
	}

	//printf("urlEncode - required_len:%d\n", encodedLen);

	// Next, allocate and initialise the encoded string buffer according to the length calculation we made (plus one for terminating null)
	encoded = (char *)malloc(sizeof(char) * (encodedLen + 1));
	memset(encoded, 0, sizeof(char) * (encodedLen + 1));

	encodedLen = 0;	// Now we'll re-use encodedLen as an index to help us keep writing to the end of the encoded string buffer, so reset it to 0

	// Finally loop through the raw string again, char by char, this time encoding as we go...
	for (i = 0; i < len; i++)
	{
		c = data[i];

		if (shouldUrlEncodeChar(c, url))
		{
			if (c < 0x80)
			{
				sprintf(encoded + (sizeof(char) * encodedLen), "%%%02X", c);
				encodedLen += PCT_ENC_LEN;
			}
			else if (c < 0x800)
			{
				sprintf(encoded + (sizeof(char) * encodedLen), "%%%02X%%%02X", 0xC0 | (c >> 6), 0x80 | (c & 0x3F));
				encodedLen += (PCT_ENC_LEN * 2);
			}
			else if (c < 0xD800 || c >= 0xE000)
			{
				sprintf(encoded + (sizeof(char) * encodedLen), "%%%02X%%%02X%%%02X", 0xE0 | (c >> 12), 0x80 | ((c >> 6) & 0x3F), 0x80 | (c & 0x3F));
				encodedLen += (PCT_ENC_LEN * 3);
			}
			else
			{
				// UTF-16 encodes 0x10000-0x10FFFF by subtracting 0x10000 and splitting the 20 bits of 0x0-0xFFFFF into two halves

				c = 0x10000 + (((c & 0x3ff) << 10) | (data[++i] & 0x3ff));
				sprintf(encoded + (sizeof(char) * encodedLen), "%%%02X%%%02X%%%02X%%%02X", 0xF0 | (c >> 18), 0x80 | ((c >> 12) & 0x3F), 0x80 | ((c >> 6) & 0x3F), 0x80 | (c & 0x3F));
				encodedLen += (PCT_ENC_LEN * 4);
			}
		}
		else
			sprintf(encoded + (sizeof(char) * encodedLen++), "%lc", c);
	}

	free(data);

	return encoded;
}

char* urlDecode(char *encoded)
{
	unsigned int c;
	int encodedLen = strlen(encoded);
	int decodedIndex = 0;
	int unencodedSubSeqLen = 0;
	char *nextPercentChar = NULL;
	unsigned int next1, next2, next3;
	int i;
	wchar_t *decoded = (wchar_t*)malloc(sizeof(wchar_t) * (encodedLen + 1));	// Allocate the decoded string (cannot possibly be longer than the encoded string)
	char* decodedMBCS = NULL;

	memset(decoded, 0, sizeof(wchar_t) * (encodedLen + 1));	// Initialise the decoded string to empty

	// Essentially we loop through the encoded string by leaping from one '%' char to the next, decoding each as we go and incrementing the encoded buffer pointer correspondingly
	while (nextPercentChar = strstr(encoded, "%"))
	{
		// Transfer any characters preceding the first '%' character directly into the decoded buffer (they are unencoded)
		unencodedSubSeqLen = nextPercentChar - encoded;
		for (i = 0; i < unencodedSubSeqLen; i++)
		{
			decoded[decodedIndex++] = (wchar_t)encoded[0];
			encoded += sizeof(char);
		}

		// We should now be at a '%' character in encoded
		if (readEncodings(&encoded, 1, &c) == 1)
		{
			// We have found a single valid percent-encoding, and decoded it as character code c

			if (c < 0x80)	// Must be single percent-encoding that represents a single character with a Unicode code point below 128
			{
				decoded[decodedIndex++] = (wchar_t)c;	// Just append the decoded char directly onto the end of the decoded buffer
			}
			else			// Otherwise, it must be combined with further percent-encodings, yet to be read, before it can be decoded as c
			{
				int encodingsCount = 0;
				BOOL ok = TRUE;

				// We may have to back-out here (if we don't get the expected number of percent-encodings)

				if (c > 0xBF && c < 0xE0)	// Expect a 2nd percent-encoding giving a pair that together form a single character with a Unicode code point above 127
				{
					if ((ok = (encodingsCount = readEncodings(&encoded, 1, &next1)) == 1))	// Read 2nd encoding
						decoded[decodedIndex++] = (wchar_t)((c & 0x1F) << 6 | next1 & 0x3F);
				}
				else if (c > 0xDF && c < 0xF0)	// Expect a 2nd and 3rd percent-encoding giving a triplet that together form a single character with a Unicode code point above 2047
				{
					if ((ok = (encodingsCount = readEncodings(&encoded, 2, &next1, &next2)) == 2))	// Read 2nd and 3rd encodings
						decoded[decodedIndex++] = (wchar_t)((c & 0x0F) << 12 | (next1 & 0x3F) << 6 | next2 & 0x3F);
				}
				else	// Expect a 2nd, 3rd and 4th percent-encoding giving a quadruplet that together form a surrogate wide char pair that UTF-16 uses to represent a single character with a Unicode code point beyond the Basic Multilingual Plane
				{
					if ((ok = (encodingsCount = readEncodings(&encoded, 3, &next1, &next2, &next3)) == 3)) // Read 2nd, 3rd, and 4th encodings
					{
						c = ((c & 0x07) << 18 | (next1 & 0x3F) << 12 | (next2 & 0x3F) << 6 | next3 & 0x3F) - 0x010000;

						decoded[decodedIndex++] = (wchar_t)(c >> 10 | 0xd800);
						decoded[decodedIndex++] = (wchar_t)((c & 0x03FF) | 0xDC00);
					}
				}

				if (!ok)
				{
					//
					// We did not get a valid 2, 3, or 4 percent-encoding sequence, so back-up to where things started going wrong, and then transfer the characters directly
					//
					// Number of characters to go back = number of percent encodings successfully read (adding 1 for the initial encoding that got us in here),
					// multiplied by length of each percent encoding (PCT_ENC_LEN)
					//
					int goBack = PCT_ENC_LEN * ++encodingsCount;

					encoded -= sizeof(char) * goBack;	// Go back

					// Transfer characters directly
					for (i = 0; i < goBack; i++)
					{
						decoded[decodedIndex++] = (wchar_t)encoded[0];
						encoded += sizeof(char);
					}
				}
			}
		}
		else	// The '%' character was found not to be the start of a valid percent-encoding, so just transfer it directly and move on to the next character
		{
			decoded[decodedIndex++] = (wchar_t)encoded[0];
			encoded += sizeof(char);
		}
	}

	unencodedSubSeqLen = strlen(encoded);

	for (i = 0; i < unencodedSubSeqLen; i++)
	{
		decoded[decodedIndex++] = (wchar_t)encoded[0];
		encoded += sizeof(char);
	}

	decodedMBCS = getMultiByteChars(decoded, CP_UTF8);	// Finally convert the decoded wchar_t* string we've been building into our usual UTF-8 encoded char* string, ready for return.

	free(decoded);	// Don't forget to clean up

	return decodedMBCS;
}

/**
 * Read n contiguous percent-encoded values off the supplied string and store the values in the supplied unsigned int* arguments
 *
 * return the number of percent encoded values successfully read
 */
int readEncodings(char** encoded, int n, ...)
{
	int successCount = 0;
	BOOL success = TRUE;
	va_list vl;

	va_start(vl, n);
	for (int i = 0; i < n && success; ++i)
		if ((success = sscanf(*encoded, "%%%02x%*s", va_arg(vl, unsigned int *))))
		{
			*encoded += (sizeof(char) * PCT_ENC_LEN);
			successCount++;
		}
	va_end(vl);

	return successCount;
}
