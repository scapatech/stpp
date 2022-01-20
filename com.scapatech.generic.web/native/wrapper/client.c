#include "web.h"

void base64EncodingDecodingTest();

SE_INT webCreateClient(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient** ppHttpClient)
{
	SE_INT sts = FAILURE;
	HttpClient*	pHttpClient = NULL;

	if ((pHttpClient = (HttpClient*)malloc(sizeof(HttpClient))) != NULL)
	{
		pHttpClient->logLevel = LOG_WARNING;
		pHttpClient->logFile = NULL;

		pHttpClient->loggingUser = -1;
		pHttpClient->logToCBE = TRUE;
		pHttpClient->logToFile = FALSE;
		pHttpClient->logFilePerUser = FALSE;
		pHttpClient->logUser = FALSE;
		pHttpClient->logClient = FALSE;
		pHttpClient->logRequest = TRUE;
		pHttpClient->logRequestHeaders = FALSE;
		pHttpClient->logResponse = TRUE;
		pHttpClient->logResponseHeaders = FALSE;
		pHttpClient->logTruncationCBE = 256;
		pHttpClient->logTruncationFile = 0;

		pHttpClient->logStream = NULL;

		pHttpClient->banking = BANKING_ON;

		pHttpClient->proxyName = NULL;
		pHttpClient->proxyPort = NULL;

		pHttpClient->itsmValidationMode = TRUE;
		pHttpClient->validHttpResponseCodes = NULL;

		pHttpClient->retries = 1;
		pHttpClient->timeout = 60;
		pHttpClient->enableNagleAlgorithm = TRUE;
		pHttpClient->clientIPAddress = NULL;

		pHttpClient->keepAliveMaxTransactions = 100;
		pHttpClient->keepAliveTimeout = 45L;

		pHttpClient->redirects = NULL;
		pHttpClient->redirectsHost = NULL;
		pHttpClient->redirectsPort = NULL;
		pHttpClient->redirectsCapacity = 0;
		pHttpClient->redirectsCount = 0;

		pHttpClient->autoAuthenticate = TRUE;
		pHttpClient->userName = NULL;
		pHttpClient->userDomain = NULL;
		pHttpClient->userPassword = NULL;

		pHttpClient->sslNickname = NULL;

		if ((pHttpClient->cookieJar.cookies = malloc(sizeof(Cookie*) * SIZE_OF_COOKIE_JAR)) != NULL)
		{
			pHttpClient->cookieJar.size = SIZE_OF_COOKIE_JAR;
			for (int i = 0; i < pHttpClient->cookieJar.size; i++)
				pHttpClient->cookieJar.cookies[i] = NULL;

			if ((pHttpClient->connectionHolders = malloc(sizeof(ConnectionHolder*) * DEFAULT_CONNECTION_HOLDER_SIZE)) != NULL)
			{
				pHttpClient->connectionHolderSize = DEFAULT_CONNECTION_HOLDER_SIZE;
				for (int i = 0; i < pHttpClient->connectionHolderSize; i++)
					pHttpClient->connectionHolders[i] = NULL;

				pHttpClient->rqust = createHttpRequest(handle, methodDesc, logData, pHttpClient);	// The HttpClient has a single, re-usable HttpRequest

				initialiseLogFile(handle, methodDesc, logData, pHttpClient);

				if (engineUtilsLoaded)
					SE_TraceHost(handle);

				*ppHttpClient = pHttpClient;

				//base64EncodingDecodingTest();

				sts = SUCCESS;	// All good
			}
			else
				Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Unable to allocate memory for new HttpClient's ConnectionHolders, abandoning...");

			if (sts != SUCCESS)
			{
				free(pHttpClient->cookieJar.cookies);
				pHttpClient->cookieJar.cookies = NULL;
			}
		}
		else
			Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Unable to allocate memory for new HttpClient's Cookie-Jar, abandoning...");

		if (sts != SUCCESS)
		{
			free(pHttpClient);
			pHttpClient = NULL;
		}
	}
	else
		Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "Unable to allocate memory for new HttpClient, abandoning...");

	return sts;
}

SE_INT webDestroyClient(SE_HANDLE* handle, HttpClient* pHttpClient)
{
	destroyRequest(pHttpClient->rqust);

	// ConnectionHolders
	if (pHttpClient->connectionHolders != NULL)
	{
		free(pHttpClient->connectionHolders);
		pHttpClient->connectionHolders = NULL;
	}

	// Cookie-Jar
	for (int i = 0; i < pHttpClient->cookieJar.size; i++)
		if (pHttpClient->cookieJar.cookies[i] != NULL)
			destroyCookie(pHttpClient->cookieJar.cookies[i]);
	free(pHttpClient->cookieJar.cookies);

	free(pHttpClient->logFile);
	pHttpClient->logFile = NULL;

	pHttpClient->clientIPAddress = NULL;

	// NS - I don't think there redirects are ever actually used!
	if (pHttpClient->redirects != NULL)
	{
		for (int i = 0; i < pHttpClient->redirectsCount; i++)
		{
			if (pHttpClient->redirects[i] != NULL)
			{
				free(pHttpClient->redirects[i]);
				pHttpClient->redirects[i] = NULL;
			}

			if (pHttpClient->redirectsHost[i] != NULL)
			{
				free(pHttpClient->redirectsHost[i]);
				pHttpClient->redirectsHost[i] = NULL;
			}

			if (pHttpClient->redirectsPort[i] != NULL)
			{
				free(pHttpClient->redirectsPort[i]);
				pHttpClient->redirectsPort[i] = NULL;
			}
		}

		free(pHttpClient->redirects);
		free(pHttpClient->redirectsHost);
		free(pHttpClient->redirectsPort);
		pHttpClient->redirects = NULL;
		pHttpClient->redirectsHost = NULL;
		pHttpClient->redirectsPort = NULL;
		pHttpClient->redirectsCapacity = 0;
		pHttpClient->redirectsCount = 0;

		free(pHttpClient->userName);
		pHttpClient->userName = NULL;
		free(pHttpClient->userDomain);
		pHttpClient->userDomain = NULL;
		free(pHttpClient->userPassword);
		pHttpClient->userPassword = NULL;

		free(pHttpClient->sslNickname);
		pHttpClient->sslNickname = NULL;
	}

	if (pHttpClient->validHttpResponseCodes != NULL)
	{
		free(pHttpClient->validHttpResponseCodes);
		pHttpClient->validHttpResponseCodes = NULL;
	}

	if (pHttpClient->logStream != NULL)
	{
		fclose(pHttpClient->logStream);
		pHttpClient->logStream = NULL;
	}

	free(pHttpClient);
	pHttpClient = NULL;

	return (SUCCESS);
}

/*
	Unused function (just created to test our base64-encoding-decoding functions.)
	Kept it in case I ever want to test it again, or test something similar. 
*/
void base64EncodingDecodingTest()
{
	char dir[] = "C:\\ProgramData\\Scapa";
	char file[] = "Telia";
	char ext[] = "xlsx";
	char path[256];
	FILE* originalFile = NULL;
	char* originalData = NULL;
	long originalLen = 0;
	size_t sz = 0;

	printf("\n%s\n", file);

	sprintf(path, "%s\\%s.%s\0", dir, file, ext);

	originalFile = fopen(path, "rb");

	fseek(originalFile, 0, SEEK_END);
	originalLen = ftell(originalFile);
	rewind(originalFile);

	printf("Original File Len = %ld\n", originalLen);

	if (originalLen > 0)
	{
		if ((originalData = (char*)malloc(originalLen + 1)) != NULL)
		{
			sz = fread(originalData, 1, originalLen, originalFile);

			printf("Read %u bytes\n", sz);

			if (sz == originalLen)	// We have successfully read the binary file
			{
				FILE* encodedFile = NULL;
				FILE* decodedFile = NULL;
				char* encodedData = base64Encode(originalData, sz);
				unsigned char* decodedData = NULL;

				sz = strlen(encodedData);

				printf("Encoded Size: %u\n", sz);

				sprintf(path, "%s\\%s_encoded.txt\0", dir, file);

				encodedFile = fopen(path, "w");
				for (unsigned int i = 0; i < sz; i++)
					fputc(encodedData[i], encodedFile);
				fclose(encodedFile);

				decodedData = (unsigned char*)malloc(sz + 1);

				sz = base64Decode(encodedData, &decodedData);

				printf("Decoded Size: %u\n", sz);

				sprintf(path, "%s\\%s_decoded.%s\0", dir, file, ext);

				decodedFile = fopen(path, "wb");
				for (unsigned int i = 0; i < sz; i++)
					fputc(decodedData[i], decodedFile);
				fclose(decodedFile);

				free(encodedData);
				free(decodedData);
			}

			free(originalData);
		}
	}

	fclose(originalFile);
}

