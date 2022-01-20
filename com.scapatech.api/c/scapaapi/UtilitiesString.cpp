#include "scapaapi.hpp"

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

