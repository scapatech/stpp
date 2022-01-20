#include "web.h"

BOOL isResponseGZipped(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* pHttpRequest)
{
	BOOL isGZipped = FALSE;
	char* contentEncoding = NULL;

	if (getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Content-Encoding", &contentEncoding, 0))
	{
		// There are 4 or 5 possible values for Transfer-Encoding, and they can be combined in a comma-separated list (e.g. 'deflate, gzip').
		// If there is a list, it's based on the order in which the encodings were applied, so we'll call it gzip'd if its the last in the list.

		char* gzip = stristr(contentEncoding, "gzip");
		if (gzip && strstr(gzip, ",") == NULL)	// If gzip is the last encoding in the list it won't have any commas following it.
			isGZipped = TRUE;
	}

	free(contentEncoding);

	return isGZipped;
}

void gunzipResponse(SE_HANDLE*	handle, char * methodDesc, LogData logData, HttpRequest* request)
{
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 32));

	sprintf(myMethodDesc, "%s%s::gunzipResponse\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc);

	if (!request->gunzipped)
	{
		request->gunzipped = TRUE;

		if (isResponseGZipped(handle, myMethodDesc, logData, request))
		{
			char* body = request->responseBody->data;

			if (body && strlen(body))
			{
				if (strlen(body) > 1)
				{
					int probablyGZipped = (int)(unsigned char)body[0] == 31 && (int)(unsigned char)body[1] == 139; // These are signature bytes within gunzip compressed byte arrays. Its not guaranteed, but we can be fairly certain its not plain text.
					int buffSize = request->responseBody->used * 5;	// Guess the initial size of uncompressed data buffer as 5 x compressed data size. 
					char* unzipped = NULL;
					BOOL done = FALSE;
					int originalBuffSize = buffSize;

					unzipped = (char*)realloc(unzipped, sizeof(char) * buffSize);
					memset(unzipped, 0, buffSize);

					if (Gunzip((unsigned char*)body, unzipped, request->responseBody->used, &buffSize))
					{
						done = TRUE;	// Worked first time.
					}
					else if (buffSize > originalBuffSize)
					{
						// We need to expand the buffer and try again.

						Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Function Gunzip() failed with 'buffer too small' error. Expanding buffer from %d to %d and retrying...", originalBuffSize, buffSize);

						unzipped = (char*)realloc(unzipped, sizeof(char) * buffSize);
						memset(unzipped, 0, buffSize);

						done = Gunzip((unsigned char*)body, unzipped, request->responseBody->used, &buffSize);
					}

					if (done)
					{
						int originalSize = request->responseBody->used;

						// Note: buffSize from Gunzip includes the terminating null character

						while (buffSize > request->responseBody->size)
							expandHolder(handle, request->responseBody);

						memcpy(request->responseBody->data, unzipped, buffSize);
						request->responseBody->used = buffSize - 1;

						Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Successfully gunzipped response body. Original size:[%d], new size:[%d]", originalSize, request->responseBody->used);
					}
					else
					{
						if (probablyGZipped)
							Log(handle, LOG_ERROR, 0, 0, myMethodDesc, logData, "Failed to gunzip response body, length:[%d]. Function: Gunzip() failed unexpectedly. Required capacity: %d", request->responseBody->used, buffSize);
						else
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "Failed to gunzip response body, length:[%d]. Function: Gunzip() failed, although since first two bytes of body content (%X,%X) do not match gzip signature bytes (1f, 8b), it probably never was gzipped, or has been somehow gunzipped already", request->responseBody->used, (unsigned char)body[0], (unsigned char)body[1]);
					}

					//  This is the old java way...
					/*
					int status = FAILURE;
					do
					{
						unzipped = (char*)realloc(unzipped, sizeof(char) * buffSize);
						memset(unzipped,'\0', buffSize);

						Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "About to try to gunzip last response body, length:[%d], into empty buffer, size:[%d]", request->responseBody->used, buffSize);

						switch ((status = gunzip(handle, (signed char*)body, request->responseBody->used, unzipped, buffSize)))
						{
							case SUCCESS:
							{
								int originalSize = request->responseBody->used;

								buffSize = strlen(unzipped) + 1;

								if(request->responseBody != NULL)
								{
									free((void*)request->responseBody->data);
									free((void*)request->responseBody);
									request->responseBody = NULL;
								}

								request->responseBody = createHolder(handle, buffSize);
								sprintf(request->responseBody->data, "%s\0", unzipped);
								request->responseBody->used = buffSize;

								Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Successfully gunzipped last response body. Original size:%d, new size:%d", originalSize, buffSize);

								break;
							}
							case NEW_STRING_TOO_SMALL:
							{
								Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Failed to gunzip last response body, length:[%d], into empty buffer, size:[%d]. Doubling buffer size to %d, and retrying...", request->responseBody->used, buffSize, buffSize*2);

								buffSize *= 2;

								break;
							}
							default:
							{
								if (probablyGZipped)
									Log(handle, LOG_ERROR, GetLastError(), 0, myMethodDesc, logData, "Failed to gunzip last response body, length:[%d]. Function: gunzip() failed. Return code %d", request->responseBody->used, status);
								else
									Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "Failed to gunzip last response body, length:[%d]. Function: gunzip() failed, although since first two bytes of body content (%X,%X) do not match gzip signature bytes (1f, 8b), it probably never was gzipped, or has been somehow gunzipped already", request->responseBody->used, (unsigned char)body[0], (unsigned char)body[1]);

								request->gunzipped = FALSE;
							}
						}
					}
					while(status == NEW_STRING_TOO_SMALL);
					*/

					free(unzipped);
				}
				else
					Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "Response body is only 1 byte long. It cannot be gunzipped");
			}
			else
				Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Response body is %s", body ? "empty" : "null");
		}
		else
			Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Response body is not gzipped ('Content-Encoding: gzip' not found in response headers)");
	}
	else
		Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Gunzipping has already been applied to this response body");

	free(myMethodDesc);
}

