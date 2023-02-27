#include "scapaapi.hpp"

const char b64_alphabet[] = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";

/* DECODE_B64: decodes a valid base64 character. */
#define DECODE_B64(ch) ((ch) >= 'a' ? ((ch) + 26 - 'a') : \
                       ((ch) >= 'A' ? ((ch) - 'A') : \
                       ((ch) >= '0' ? ((ch) + 52 - '0') : \
                       ((ch) == '+' ? 62 : 63))))

BOOL isWhitespace(char c)
{
	return c == ' ' || c == '\t' || c == '\n' || c == '\v' || c == '\f' || c == '\r';
}
char** splitString(const char* str, const char* sepStr, BOOL trim, int* count)
{
	char** result = NULL;
	*count = 0;

	if (str && sepStr)
	{
		const char* start = str;
		const char* sep = NULL;
		int len = 0;
		int i = 0;

		if (trim)
			while (isWhitespace(*start))
				start += sizeof(char);

		while ((sep = strstr(start, sepStr)))
		{
			//std::cout << "\nLoop: " << i << " Start:[" << start << "]";

			len = (sep - start) / sizeof(char);

			if (trim)
				while (isWhitespace(*(start + (sizeof(char) * (len - 1)))))
					len--;

			result = (char**)realloc(result, sizeof(char*) * (i + 1));
			result[i] = (char*)malloc(sizeof(char) * (len + 1));
			memcpy(result[i], start, len * sizeof(char));
			memset(result[i] + (len * sizeof(char)), 0, sizeof(char));

			//std::cout << "\nResult: " << result[i];

			start = sep + sizeof(char);

			if (trim)
				while (isWhitespace(*start))
					start += sizeof(char);

			i++;
		}

		//std::cout << "\nTail: " << i << " Start:[" << start << "]";

		len = strlen(start);

		if (trim)
			while (isWhitespace(*(start + (sizeof(char) * len))))
				len--;

		result = (char**)realloc(result, sizeof(char*) * (i + 1));
		result[i] = (char*)malloc(sizeof(char) * (len + 1));
		memcpy(result[i], start, len * sizeof(char));
		memset(result[i] + (len * sizeof(char)), 0, sizeof(char));

		//std::cout << "\nResult: " << result[i];

		*count = ++i;
	}

	return result;
}

char* bytesToHex(char* bytesdata, int fsize)
{
	char a, b;
	char v;
	int hexsize;
	int hpointer, bpointer;
	char *hexfile;

	hexsize = fsize * 2;

	hexfile = (char*)malloc(hexsize + 1);
	memset(hexfile, '\0', (hexsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (bpointer < fsize)
	{
		v = bytesdata[bpointer++];

		b = v & 0x0F;
		a = (v >> 4) & 0x0F;

		if (a < 10)
			a = 48 + a;
		else if (a >= 10)
			a = 65 + (a - 10);

		hexfile[hpointer++] = a;

		if (b < 10)
			b = 48 + b;
		else if (b >= 10)
			b = 65 + (b - 10);

		hexfile[hpointer++] = b;
	}

	return hexfile;
}

char* hexToBytes(char* hexdata, int hexsize)
{
	char *bytes;
	char a, b;
	char v;
	int bsize;
	int hpointer, bpointer;

	bsize = hexsize / 2;

	bytes = (char*)malloc(bsize + 1);
	memset(bytes, '\0', (bsize + 1));

	bpointer = 0;
	hpointer = 0;

	while (hpointer < hexsize)
	{
		a = hexdata[hpointer++];
		b = hexdata[hpointer++];

		if (a >= 65)
			a = a - 55;	//A-F
		else
			a = a - 48;	//0-9

		if (b >= 65)
			b = b - 55;	//A-F
		else
			b = b - 48;	//0-9

		v = ((0x0F & a) << 4) | (0x0F & b);

		bytes[bpointer++] = v;
	}

	return bytes;
}

static inline bool is_base64(BYTE c)
{
	return (isalnum(c) || (c == '+') || (c == '/'));
}

char* base64Encode(const unsigned char *input, size_t inlen)
{
	// The tricky thing about this is doing the padding at the end,
	// doing the bit manipulation requires a bit of concentration only

	char *output, *point;
	size_t outlen;

	// Use 'buffer' to store the output. Work out how big it should be...
	// This must be a multiple of 4 bytes */

	outlen = (inlen * 4) / 3;
	if ((inlen % 3) > 0) /* got to pad */
		outlen += 4 - (inlen % 3);

	output = (char*)malloc(outlen + 1); /* +1 for the \0 */

	// now do the main stage of conversion, 3 bytes at a time,
	// leave the trailing bytes (if there are any) for later

	for (point = output; inlen >= 3; inlen -= 3, input += 3)
	{
		*(point++) = b64_alphabet[(*input) >> 2];
		*(point++) = b64_alphabet[((*input) << 4 & 0x30) | (*(input + 1)) >> 4];
		*(point++) = b64_alphabet[((*(input + 1)) << 2 & 0x3c) | (*(input + 2)) >> 6];
		*(point++) = b64_alphabet[(*(input + 2)) & 0x3f];
	}

	// Now deal with the trailing bytes
	if (inlen > 0)
	{
		// We always have one trailing byte
		*(point++) = b64_alphabet[(*input) >> 2];
		*(point++) = b64_alphabet[(((*input) << 4 & 0x30) | (inlen == 2 ? (*(input + 1)) >> 4 : 0))];
		*(point++) = (inlen == 1 ? '=' : b64_alphabet[(*(input + 1)) << 2 & 0x3c]);
		*(point++) = '=';
	}

	// Null-terminate
	*point = '\0';

	return output;
}

size_t base64Decode(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, const char *input, unsigned char **output)
{
	char* myMethodDesc = (char*)malloc(strlen(methodDesc) + 16);
	bool valid = true;
	size_t outSize = 0;

	sprintf(myMethodDesc, "%s.base64Decode\0", methodDesc);

	if (input != NULL && strcmp(input, ""))
	{
		int inLen = strlen(input);

		if (valid = inLen > 1)
		{
			unsigned char* outp = *output = (unsigned char*)realloc(*output, (inLen * 3 / 4) + 4);
			int i = 0;
			int in_ = 0;
			BYTE quadruplet[4];

			// First loop through the input string, decoding each consecutive block of 4 Base64 (6 bit) characters into 3 real (8 bit) characters

			while (inLen-- && (input[in_] != '=') && (valid = is_base64(input[in_])))
			{
				quadruplet[i++] = input[in_++];

				if (i == 4)
				{
					for (i = 0; i < 4; i++)
						quadruplet[i] = DECODE_B64(quadruplet[i]);

					*outp++ = (quadruplet[0] << 2) + ((quadruplet[1] & 0x30) >> 4);
					*outp++ = ((quadruplet[1] & 0xf) << 4) + ((quadruplet[2] & 0x3c) >> 2);
					*outp++ = ((quadruplet[2] & 0x3) << 6) + quadruplet[3];

					outSize += 3;

					i = 0;
				}
			}

			if (valid)
			{
				// Finally, deal with any dangling Base64 characters at the end (there may be 0, 2, or 3, but never 1)

				if (i > 0)
				{
					if (valid = i > 1)
					{
						int j = 0;

						for (j = i; j < 4; j++)
							quadruplet[j] = 0;

						for (j = 0; j < 4; j++)
							quadruplet[j] = DECODE_B64(quadruplet[j]);

						*outp++ = (quadruplet[0] << 2) + ((quadruplet[1] & 0x30) >> 4);
						*outp++ = ((quadruplet[1] & 0xf) << 4) + ((quadruplet[2] & 0x3c) >> 2);
						*outp++ = ((quadruplet[2] & 0x3) << 6) + quadruplet[3];

						outSize += i == 2 ? 1 : 2;
					}
					else
						logger->Log(client, LOG_ERROR, 0, 0, errId, errMsgLen, myMethodDesc, "Invalid input - Only 1 character left-over after splitting input into quadruplets");
				}
			}
			else
				logger->Log(client, LOG_ERROR, 0, 0, errId, errMsgLen, myMethodDesc, "Invalid input - Character '%c' at index %d is not a valid Base64 character", input[in_], in_);
		}
		else
			logger->Log(client, LOG_ERROR, 0, 0, errId, errMsgLen, myMethodDesc, "Invalid input - Length (%d) is too short", inLen);
	}

	if (!valid && *output)
	{
		free(*output);
		*output = NULL;
	}

	free(myMethodDesc);

	return valid ? outSize : 0;
}

