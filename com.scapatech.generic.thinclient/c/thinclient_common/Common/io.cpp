#include "logger.hpp"
#include "io.hpp"

int IO(BOOL read, HANDLE hFile, void *se, Logger *logger, LoggerUser *logData, char* callingMethod, LPVOID buffer, DWORD required, LPDWORD bytes, int timeout, char* timeoutDesc, int onFail)
{
	char *methodDesc = NULL;
	int sts = IO_ERROR;
	BOOL ioSuccess = FALSE;
	char ioOpName [] = "Receive";
	char ioOpActionName [] = "received";
	char ioOpActionNameCap [] = "Received";
	OVERLAPPED ol = {0,0,0,0,NULL};
	DWORD startTime, elapsedTime;
	char timeoutValueDesc[16];
	DWORD lastError = NULL;
	int remains = timeout;
	int methodDescLogLevel = LOG_VERBOSE;

	if (!read)
	{
		sprintf(ioOpName, "Send\0");
		sprintf(ioOpActionName, "sent\0");
		sprintf(ioOpActionNameCap, "Sent\0");
	}

	if (doTimeout(timeout))
		sprintf(timeoutValueDesc, "%d ms\0", timeout);
	else
		sprintf(timeoutValueDesc, "INFINITE\0");

	if (logData->logLevel > methodDescLogLevel)
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(ioOpName) + strlen(timeoutValueDesc) + 64));
		sprintf(methodDesc, "%s::%s(%lu bytes, Timeout:%s)\0", callingMethod, ioOpName, required, timeoutValueDesc);
	}
	else
	{
		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 1));
		sprintf(methodDesc, "%s\0", callingMethod);
	}
	
	if (timeoutDesc != NULL)
		logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "%s started. %s:[%lu bytes], Timeout:[%s (%s)]", ioOpName, ioOpName, required, timeoutValueDesc, timeoutDesc);
	else
		logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "%s started. %s:[%lu bytes], Timeout:[%s]", ioOpName, ioOpName, required, timeoutValueDesc);

	ol.hEvent = CreateEvent(NULL, TRUE, FALSE, read?"Local\\MessageReadFileOverlappedIoEvent":"Local\\MessageWriteFileOverlappedIoEvent");

	Sleep(20);  // 20 ms wait (pretty meaningless really, but it just reduces logging a little bit by at least allowing the possibility that the io operation will complete immediately
	
	startTime = GetTickCount();

	SetLastError(0);

	if (read)
		ioSuccess = ReadFile(hFile, buffer, required, bytes, &ol);
	else
		ioSuccess = WriteFile(hFile, buffer, required, bytes, &ol);

	lastError = GetLastError();

	elapsedTime = GetTickCount() - startTime;

	if (ioSuccess)
	{
		sts = IO_SUCCESS;
	}
	else
	{
		if (lastError == ERROR_IO_PENDING)
		{
			BOOL pending = TRUE;
			int noDataCount = 0;
			int sleep = 0;
			DWORD timeoutRemains = timeout;
			int loopCount = 0;
			char countdownDesc[32];
			BOOL timeoutExpanded = FALSE;
			//DWORD tmpBytes = 0;

			sprintf(countdownDesc, "%s\0", timeoutValueDesc);

			//Sleep(10);  // 10 ms wait (pretty meaningless really, but it just reduces logging a little bit by at least allowing the possibility that the io operation will complete immediatly

			while (pending)
			{
				if (!timeoutExpanded && timeout > 0 && timeout < STD_DATA_CHUNK_TIMEOUT && *bytes > 0)
				{
					timeout = STD_DATA_CHUNK_TIMEOUT;
					
					logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "%s %lu bytes - Expanding %s timeout to %d ms (%s)", ioOpActionNameCap, *bytes, ioOpName, STD_DATA_CHUNK_TIMEOUT, STD_DATA_CHUNK_TIMEOUT_DESC);

					sprintf(timeoutValueDesc, "%d ms\0", timeout);

					timeoutExpanded = TRUE;
				}
				
				if (logData->logLevel > methodDescLogLevel)
				{
					if (timeout > 0 && timeout < INFINITE)
						sprintf(countdownDesc, "%d/%s\0", (int)timeoutRemains, timeoutValueDesc);

					sprintf(methodDesc, "%s::%s(%lu bytes, Timeout:%s)\0", callingMethod, ioOpName, required, countdownDesc);
				}

				loopCount++;

				SetLastError(0);

				//tmpBytes = 0;
				ioSuccess = GetOverlappedResult(hFile, &ol, bytes, FALSE);
				//if (tmpBytes > 0)
				//	noDataCount = 0;
				//else
				//	*bytes += tmpBytes;

				lastError = GetLastError();

				elapsedTime = GetTickCount() - startTime;

				if (ioSuccess)
				{
					pending = FALSE;
					sts = IO_SUCCESS;
				}
				else
				{
					if (lastError == ERROR_IO_INCOMPLETE)
					{
						if (noDataCount > 100)
							sleep = 3000;
						else if (noDataCount > 50)
							sleep = 1000;
						else if (noDataCount > 20)
							sleep = 750;
						else if (noDataCount > 10)
							sleep = 500;
						else if (noDataCount > 5)
							sleep = 250;
						else if (noDataCount > 3)
							sleep = 100;
						else if (noDataCount > 2)
							sleep = 50;
						else if (noDataCount > 1)
							sleep = 30;
						else if (noDataCount > 0)
							sleep = 20;
						else 
							sleep = 10;

						noDataCount++;

						//if (timeoutRemains > 0 && sleep > timeoutRemains)
						//	sleep = (int)timeoutRemains;

						if (timeout > 0)
						{
							if (elapsedTime >= (DWORD)timeout)
							{
								char* tmpTimeoutDesc = NULL;
								
								Logger::logTimeout(timeout, timeoutDesc, &tmpTimeoutDesc);
								
								logger->Log(se, onFail, 0, methodDesc, logData, "%s triggered - %s timed-out after %lu ms", tmpTimeoutDesc, ioOpName, elapsedTime);

								pending = FALSE;
								
								sts = IO_TIMEOUT;

								free(tmpTimeoutDesc);
							}
							else
								timeoutRemains = (DWORD)timeout - elapsedTime;
						}

						if (timeoutRemains > 0 && (DWORD)sleep > timeoutRemains)
							sleep = (int)timeoutRemains;

						if (pending)
						{
							if (logData->logLevel >= LOG_DEBUG)
								logger->Log(se, LOG_DEBUG_PLUS, 0, methodDesc, logData, "%s %lu of %lu bytes after %lu ms - checking again in %d ms...", ioOpActionNameCap, *bytes, required, elapsedTime, sleep);
							
							Sleep(sleep);
						}
					}
					else
					{
						logger->Log(se, onFail, lastError, methodDesc, logData, "%s failed after %lu ms. System.GetOverlappedResult() (attempt:%d) failed. Last error:[%lu]", ioOpName, elapsedTime, loopCount, lastError);
						pending = FALSE;
					}
				}
			}
		}
		else
			logger->Log(se, onFail, lastError, methodDesc, logData, "%s failed after %lu ms. System.%sFile() failed. Last error:[%lu].", ioOpName, elapsedTime, read?"Read":"Write", lastError);
	}

	CloseHandle(ol.hEvent);

	if (sts == IO_SUCCESS)
		logger->Log(se, LOG_DEBUG, 0, methodDesc, logData, "%s %lu of %lu bytes after %lu ms", ioOpActionNameCap, *bytes, required, elapsedTime);
	else
		CancelIo(hFile);

	free(methodDesc);

	return sts;
}

BOOL ReadFromPipe(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, LPDWORD sz, BYTE **data, unsigned int maxDataSize)
{
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	BOOL success = FALSE;
	DWORD available = 0;

	sprintf(methodDesc, "%s::ReadFromPipe\0", callingMethod);

	SetLastError(0);

	*sz = 0;

	if(PeekNamedPipe(pipe, NULL, 0, NULL, &available, NULL))
	{
		if(available)
		{
			if(maxDataSize && available > maxDataSize)
				available = maxDataSize;

			if((*data = (unsigned char *)malloc(available)))
			{
				if(!(success = ReadFile(pipe, *data, available, sz, NULL)))
				{
					logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "System.ReadFile() failed");
					*sz = 0;
				}
			}
			else
				logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "System.malloc() failed" );
		}
		else
			success = TRUE;
	}
	else
 		logger->Log(se, LOG_ERROR, GetLastError(), methodDesc, logData, "System.PeekNamedPipe() failed");

	free(methodDesc);

	return success;
}

BOOL SendInt(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* destinationDesc, int val, char* valDesc)
{
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;
	BOOL rtn = FALSE;
	DWORD myVal = val;
	DWORD written = 0;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(valDesc) + 32));
		sprintf(stMethodDesc, "%s::SendInt(%s:[%d])\0", callingMethod, valDesc, val);
		methodDesc = stMethodDesc;
	}

	rtn = IO(FALSE, pipe, se, logger, logData, methodDesc, &myVal, sizeof(myVal), &written, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR) == IO_SUCCESS;

	logger->Log(se, rtn?LOG_VERBOSE:LOG_ERROR, 0, methodDesc, logData, "%s %s:[%d] to %s", rtn?"Successfully sent":"Failed to send", valDesc, val, destinationDesc);

	free(stMethodDesc);

	return rtn;
}

BOOL RecvInt(char* callingMethod, void* se, Logger* logger, LoggerUser *logData, HANDLE pipe, char* sourceDesc, int* val, char* valDesc)
{
	char* methodDesc = callingMethod;
	char* stMethodDesc = NULL;
	BOOL rtn = FALSE;
	DWORD read = 0;

	if (logData->logLevel > LOG_VERBOSE)
	{
		stMethodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(valDesc) + 32));
		sprintf(stMethodDesc, "%s::RecvInt(%s)\0", callingMethod, valDesc);
		methodDesc = stMethodDesc;
	}

	if ((rtn = IO(TRUE, pipe, se, logger, logData, methodDesc, val, sizeof(int), &read, STD_SMALL_TIMEOUT, SMALL_TIMEOUT_DESC, LOG_ERROR) == IO_SUCCESS))
		logger->Log(se, LOG_VERBOSE, 0, methodDesc, logData, "Successfully received %s:[%d] from %s", valDesc, *val, sourceDesc);
	else
		logger->Log(se, LOG_ERROR, 0, methodDesc, logData, "Failed to receive %s from %s", valDesc, sourceDesc);

	free(stMethodDesc);

	return rtn;
}