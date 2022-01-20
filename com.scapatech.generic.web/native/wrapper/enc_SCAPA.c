#include "web.h"

void decodeSCAPAEncodedCharacters(HttpRequest* request)
{
	char* data = request->content;

	if (data != NULL && strcmp(data, "") != 0 && strstr(data, "SCAPA[") != 0)
	{
		int length = strlen(data);
		char* decoded = malloc(length + 1);	// Decoded string can only ever be shorter than original string (SCAPA[] encoding is verbose)) != NULL)
		char* cursor = data;
		char* encodingStart = NULL;
		int index = -1;
		int decodedIndex = 0, dataIndex = 0, bufferIndex = 0;
		int decodedSize = 0;
		int bufSize = 51;
		char* buffer = malloc(bufSize);

		memset(decoded, 0, length + 1);

		for (;;)
		{
			memset(buffer, 0, bufSize);

			encodingStart = strstr(cursor, "SCAPA[");

			if (encodingStart == NULL)
			{
				for (; dataIndex < length; ++dataIndex, ++decodedIndex)
				{
					decoded[decodedIndex] = data[dataIndex];
					++decodedSize;
				}

				break;
			}

			cursor = encodingStart + 1;
			index = length - strlen(encodingStart);

			for (; dataIndex < index; ++decodedIndex, ++dataIndex)
			{
				decoded[decodedIndex] = data[dataIndex];
				++decodedSize;
			}

			do
			{
				if (data[dataIndex] == '[')
				{
					int tempDataIndex = dataIndex + 1;
					bufferIndex = 0;

					while (data[tempDataIndex] != ']')
					{
						if (bufferIndex == 5)
							bufferIndex++;

						buffer[bufferIndex] = data[tempDataIndex];

						++tempDataIndex;
						++bufferIndex;
					}
				}

				++dataIndex;

			} while (data[dataIndex - 1] != ']');

			if (strlen(buffer) < 1 || bufferIndex == 6)
				continue;

			decoded[decodedIndex] = atoi(buffer);
			++decodedIndex;
			++decodedSize;
		}

		// Overwrite the original
		memcpy(data, decoded, decodedSize);
		memset(data + decodedSize, 0, 1);

		request->contentLen = decodedSize;

		free(decoded);
		free(buffer);
	}
}

