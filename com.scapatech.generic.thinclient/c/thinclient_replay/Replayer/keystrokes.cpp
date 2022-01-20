#include "replayer.hpp"

int Replayer::SendExtraKeyStrokes(char *methodDesc, SE_HANDLE *handle, int* totalSleep)
{
	int status = REPLAYER_ERROR;

	if (!headless)
	{
		if (isValid(extraKeystrokes))
		{
			char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));
			sprintf(myMethodDesc, "%s::SendExtraKeyStrokes\0", methodDesc);

			if (foundWindow)
			{
				int mySleep = 0;
				LONGLONG ts = Message::ClockMillis();

				if (keystrokeDelay > 0)
				{
					logger->Log(handle, LOG_VERBOSE, 0, myMethodDesc, logData, "Sleeping for %d ms (Extra-Keystrokes Delay)...", keystrokeDelay);
					Sleep(keystrokeDelay);
					mySleep += keystrokeDelay;
				}

				logger->Log(handle, LOG_INFO, 0, myMethodDesc, logData, "Sending Extra-Keystrokes (%s) to clear in-session dialogs...", extraKeystrokes);

				if ((status = SendKeystrokes(myMethodDesc, handle, hWnd, extraKeystrokes, totalSleep)) == REPLAYER_SUCCESS)
				{
					if (timeSessionStartUp > 1)
					{
						if (keystrokeDelay > 0)
						{
							char desc[96];

							sprintf(desc, "Time taken to send Extra-Keystrokes (including %d ms Extra-Keystrokes Delay)\0", keystrokeDelay);

							Timer(myMethodDesc, handle, "LoginDialog", desc, (int)(Message::ClockMillis() - ts), mySleep);
						}
						else
						{
							Timer(myMethodDesc, handle, "LoginDialog", "Time taken to send Extra-Keystrokes", (int)(Message::ClockMillis() - ts), mySleep);
						}
					}
				}

				*totalSleep += mySleep;
			}
			else
				logger->Log(handle, LOG_ERROR, 0, myMethodDesc, logData, "Session Client Window not found.");

			free(myMethodDesc);
		}
	}

	return status;
}

void Replayer::SendRetryKeyStrokes(char *methodDesc, SE_HANDLE *handle)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));
	sprintf(myMethodDesc, "%s::SendRetryKeyStrokes\0", methodDesc);

	int sleep = 0;

	if (isValid(retryKeystrokes) && _stricmp(retryKeystrokes, RETRY_KEY_NONE) != 0)
	{
		if (_stricmp(retryKeystrokes, RETRY_KEY_EXTRA) == 0)
		{
			if (isValid(extraKeystrokes))
			{
				logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Re-sending Extra-Keystrokes (%s) to clear in-session dialogs...", extraKeystrokes);

				SendKeystrokes(methodDesc, handle, hSessionClientWindowHandle, extraKeystrokes, &sleep);
			}
		}
		else
		{
			logger->Log(handle, LOG_INFO, 0, methodDesc, logData, "Sending Retry-Keystrokes (%s) to clear in-session dialogs...", retryKeystrokes);

			SendKeystrokes(methodDesc, handle, hSessionClientWindowHandle, retryKeystrokes, &sleep);
		}
	}

	free(myMethodDesc);
}

/**
 * SendKeystrokes
 * Attaches to session windows and sets foreground window and focus
 * calls sendKeystrokes() to process actual keystrokes
 */
int Replayer::SendKeystrokes(char *methodDesc, SE_HANDLE *handle, HWND hwnd, char *keystrokes, int* totalSleep)
{
	int sts = REPLAYER_ERROR;

	if (hwnd != nullptr)
	{
		int attempt = 0;
		int maxAttempts = 3;
		int mySleep = 0;
		int level = 0;
		int dest = 0;
		LONGLONG ts = Message::ClockMillis();
		DWORD myThreadId = GetCurrentThreadId();
		DWORD foregroundWindowThreadId;


		while (attempt < maxAttempts && sts != REPLAYER_SUCCESS)
		{
			SetLastError(0);

			EnterCriticalSection(&keystrokesCS);

			logger->Log(handle, LOG_VERBOSE, 0, methodDesc, logData, "Session Client Window - Sending Keytrokes:\"%s\"...", keystrokes);

			foregroundWindowThreadId = GetWindowThreadProcessId(GetForegroundWindow(), NULL);

			if (AttachThreadInput(foregroundWindowThreadId, myThreadId, TRUE))
			{
				if (SetWindowPos(hwnd, HWND_TOP, 0, 0, 0, 0, SWP_NOMOVE | SWP_NOSIZE))
				{
					if (SetForegroundWindow(hwnd))
					{
						sendKeystrokes(methodDesc, handle, keystrokes, &(level = 0), &(dest = 0));
						sts = REPLAYER_SUCCESS;
					}
					else
						logger->Log(handle, attempt < (maxAttempts - 1) ? LOG_WARNING : LOG_ERROR, GetLastError(), methodDesc, logData, "SetForegroundWindow() Failed (attempt %d of %d)", attempt + 1, maxAttempts);
				}
				else
					logger->Log(handle, attempt < (maxAttempts - 1) ? LOG_WARNING : LOG_ERROR, GetLastError(), methodDesc, logData, "SetWindowPos() Failed (attempt %d of %d)", attempt + 1, maxAttempts);

				AttachThreadInput(foregroundWindowThreadId, myThreadId, FALSE);
			}
			else
				logger->Log(handle, attempt < (maxAttempts - 1) ? LOG_WARNING : LOG_ERROR, GetLastError(), methodDesc, logData, "AttachThreadInput() Failed (attempt %d of %d)", attempt + 1, maxAttempts);

			LeaveCriticalSection(&keystrokesCS);

			if (sts != REPLAYER_SUCCESS)
			{
				Sleep(500);
				mySleep += 500;
			}

			attempt++;
		}

		if (totalSleep)
			*totalSleep += mySleep;
	}

	return sts;
}


/**
 * sendKeystrokes
 * Parses input string and sends the required keystrokes to window
 * WARNING: uses recursion to handle embedded tokens (SHIFT/CTRL/ALT/ALTGR)
 */
int Replayer::sendKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest )
{
	if (keystrokes != NULL)
	{
		if (*pLevel == 0)
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "SendKeystrokes: \"%s\"", keystrokes + *pDest);
		else
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "SendKeystrokes: \"%s\" (Recursion %d)", keystrokes, *pLevel);
	}

	*pLevel = *pLevel + 1;

	if(keystrokes != NULL)
	{
		if (_stricmp(keystrokes, RETRY_KEY_RETURN) == 0)
			isSendKeyToken(methodDesc, handle, keystrokes, pDest, RETRY_KEY_RETURN, VK_RETURN);
		else if (_stricmp(keystrokes, RETRY_KEY_ESCAPE) == 0)
			isSendKeyToken(methodDesc, handle, keystrokes, pDest, RETRY_KEY_ESCAPE, VK_ESCAPE);
		else if (_stricmp(keystrokes, RETRY_KEY_SPACE) == 0)
			isSendKeyToken(methodDesc, handle, keystrokes, pDest, RETRY_KEY_SPACE, VK_SPACE);
		else
		{
			int len = strlen( keystrokes );

			for (; *pDest < len; *pDest = *pDest + 1)
			{
				Sleep(40);

				if (keystrokes[*pDest] == '{')
				{
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{ENTER}", VK_RETURN))
						continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{RETURN}", VK_RETURN))
						continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{TAB}", VK_TAB))
						continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{SPACE}", VK_SPACE))
						continue;

					if (strncmp(keystrokes + *pDest, "{PAUSE", strlen("{PAUSE")) == 0)
						if (doPauseKeystrokes(methodDesc, handle, keystrokes, pDest) == REPLAYER_SUCCESS)
							continue;

					if (strncmp(keystrokes + *pDest, "{SHIFT", strlen("{SHIFT")) == 0)
						if (sendSHIFTKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest) == REPLAYER_SUCCESS)
							continue;

					if (strncmp(keystrokes + *pDest, "{CTRL", strlen("{CTRL")) == 0)
						if (sendCTRLKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest) == REPLAYER_SUCCESS)
							continue;

					if (strncmp(keystrokes + *pDest, "{ALT", strlen("{ALT")) == 0)
						if (sendALTKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest) == REPLAYER_SUCCESS)
							continue;

					if (strncmp(keystrokes + *pDest, "{ALTGR", strlen("{ALTGR")) == 0)
						if (sendALTGRKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest) == REPLAYER_SUCCESS)
							continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{ESC}", VK_ESCAPE)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{CAPSLOCK}", VK_CAPITAL)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BACKSPACE}", VK_BACK)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{INSERT}", VK_INSERT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{DELETE}", VK_DELETE)) continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{HOME}", VK_HOME)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{END}", VK_END)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PGDN}", VK_NEXT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PGUP}", VK_PRIOR)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{SCRLK}", VK_SCROLL)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PRTSC}", VK_SNAPSHOT)) continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{LEFT}", VK_LEFT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{RIGHT}", VK_RIGHT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{DOWN}", VK_DOWN)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{UP}", VK_UP)) continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{CLEAR}", VK_CLEAR)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{SELECT}", VK_SELECT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PRINT}", VK_PRINT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{EXECUTE}", VK_EXECUTE)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{HELP}", VK_HELP)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{WIN}", VK_LWIN)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{APPS}", VK_APPS)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PROCESSKEY}", VK_PROCESSKEY)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{ATTN}", VK_ATTN)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{CRSEL}", VK_CRSEL)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{EXSEL}", VK_EXSEL)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{EREOF}", VK_EREOF)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PLAY}", VK_PLAY)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{ZOOM}", VK_ZOOM)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{NONAME}", VK_NONAME)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{PA1}", VK_PA1)) continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_BACK}", VK_BROWSER_BACK)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_FORWARD}", VK_BROWSER_FORWARD)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_REFRESH}", VK_BROWSER_REFRESH)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_STOP}", VK_BROWSER_STOP)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_SEARCH}", VK_BROWSER_SEARCH)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_FAVORITES}", VK_BROWSER_FAVORITES)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{BROWSER_HOME}", VK_BROWSER_HOME)) continue;

					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{VOLUME_MUTE}", VK_VOLUME_MUTE)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{VOLUME_DOWN}", VK_VOLUME_DOWN)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{VOLUME_UP}", VK_VOLUME_UP)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{MEDIA_NEXT_TRACK}", VK_MEDIA_NEXT_TRACK)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{MEDIA_PREV_TRACK}", VK_MEDIA_PREV_TRACK)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{MEDIA_STOP}", VK_MEDIA_STOP)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{MEDIA_PLAY_PAUSE}", VK_MEDIA_PLAY_PAUSE)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{LAUNCH_MAIL}", VK_LAUNCH_MAIL)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{LAUNCH_MEDIA_SELECT}", VK_LAUNCH_MEDIA_SELECT)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{LAUNCH_APP1}", VK_LAUNCH_APP1)) continue;
					if (isSendKeyToken(methodDesc, handle, keystrokes, pDest, "{LAUNCH_APP2}", VK_LAUNCH_APP2)) continue;

					// e.g. F4 
					if (keystrokes[*pDest + 1] == 'F')
					{
						int i = 0, j = 0;
						int num;
						char strNum[4];

						i = *pDest + 2;

						while (keystrokes[i] != '}' && j < 2)
						{
							strNum[j] = keystrokes[i];
							i++;
							j++;
						}

						num = atoi(strNum);

						if (num >= 1 && num <= 24)
						{
							WORD key;

							logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending Function-Key {F%d}...", num);

							*pDest = i;

							key = VK_F1 + num - 1;
							sendKey(methodDesc, handle, key, KEY_STROKE);
							continue;
						}
					}
				}
				else if (keystrokes[*pDest] == '}')
				{
					if (*pLevel > 1)
					{
						*pLevel = *pLevel - 1;
						return REPLAYER_SUCCESS;
					}
				}

				sendRegularKeystrokes(methodDesc, handle, keystrokes, pDest);
			}
		}
		return REPLAYER_SUCCESS;
	}
	else
	{
		logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Supplied keystrokes string is null");
		return REPLAYER_ERROR;
	}
}

/**
 * sendRegularKeystrokes
 * send the required keystrokes to window
 */
int Replayer::sendRegularKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pDest )
{
	SHORT scan		= VkKeyScan(keystrokes[*pDest]);
	BYTE key		= LOBYTE(scan);
	BYTE keyState	= HIBYTE(scan);;

	if (keyState == 0x01)	// SHIFT DOWN
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: SHIFT Down");	
		sendKey(methodDesc,  handle, VK_SHIFT, KEY_DOWN);
	}
	
	if (keyState == 0x02)	// CTRL DOWN
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: CTRL Down");	
		sendKey(methodDesc,  handle, VK_CONTROL, KEY_DOWN);
	}
	
	if ( keyState == 0x04 )	// ALT DOWN
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALT Down");
		sendKey(methodDesc,  handle, VK_MENU, KEY_DOWN);
	}

	// do the actual keydown/keyup
	logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke:[%c]", keystrokes[*pDest]);
	sendKey(methodDesc,  handle, key, KEY_STROKE);

	if ( keyState == 0x04 )	// ALT UP
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALT Up");
		sendKey(methodDesc,  handle, VK_MENU, KEY_UP);
	}		

	if ( keyState == 0x02 )	// CTRL UP
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: CTRL Up");
		sendKey(methodDesc,  handle, VK_CONTROL, KEY_UP);
	}

	if ( keyState == 0x01 )	// SHIFT UP
	{
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: SHIFT Up");
		sendKey(methodDesc,  handle, VK_SHIFT, KEY_UP);
	}

	return REPLAYER_SUCCESS;
}

/**
 * sendALTKeystrokes
 * sendKeystrokes recieved ALT token, parse input string and sends the required keystrokes
 * to window
 * WARNING: uses recursion to handle embedded tokens 
 */
int Replayer::sendALTKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest )
{
	int len = strlen("{ALT:");

	if( strncmp( keystrokes+*pDest, "{ALT:", len ) == 0 )
	{
		*pDest = *pDest + len;
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALT Down");
		sendKey(methodDesc,  handle, VK_MENU, KEY_DOWN );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystrokes:\"%s\"...", keystrokes);
		sendKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALT Up");
		sendKey(methodDesc,  handle, VK_MENU, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{ALT DOWN}");
	if( strncmp( keystrokes+*pDest, "{ALT DOWN}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALT Down");
		sendKey(methodDesc,  handle, VK_MENU, KEY_DOWN );

		return REPLAYER_SUCCESS;
	}
	
	len = strlen("{ALT UP}");
	if( strncmp( keystrokes+*pDest, "{ALT UP}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALT Up");
		sendKey(methodDesc,  handle, VK_MENU, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Send ALT Keystrokes('%s') failed. Keystrokes string not matched to ALT key.", keystrokes);

	return REPLAYER_ERROR;
}

/**
 * sendALTKeystrokes
 * sendKeystrokes recieved ALT token, parse input string and sends the required keystrokes
 * to window
 * WARNING: uses recursion to handle embedded tokens 
 */
int Replayer::sendALTGRKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest )
{
	int len = strlen("{ALTGR:");
	if( strncmp( keystrokes+*pDest, "{ALTGR:", len ) == 0 )
	{
		*pDest = *pDest + len;
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALTGR Down");
		sendKey(methodDesc,  handle, VK_RMENU, KEY_DOWN );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystrokes:\"%s\"...", keystrokes);
		sendKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALTGR Up");
		sendKey(methodDesc,  handle, VK_RMENU, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{ALTGR DOWN}");
	if( strncmp( keystrokes+*pDest, "{ALTGR DOWN}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALTGR Down");
		sendKey(methodDesc,  handle, VK_RMENU, KEY_DOWN );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{ALTGR UP}");
	if( strncmp( keystrokes+*pDest, "{ALTGR UP}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: ALTGR Up");
		sendKey(methodDesc,  handle, VK_RMENU, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Send ALTGR Keystrokes('%s') failed. Keystrokes string not matched to ALTGR key.", keystrokes);
	
	return REPLAYER_ERROR;
}

/**
 * sendCTRLKeystrokes
 * sendKeystrokes recieved CTRL token, parse input string and sends the required keystrokes
 * to window
 * WARNING: uses recursion to handle embedded tokens 
 */
int Replayer::sendCTRLKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest )
{
	logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Started");

	int len = strlen("{CTRL:");
	if( strncmp( keystrokes+*pDest, "{CTRL:", len ) == 0 )
	{
		*pDest = *pDest + len;
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: CTRL Down");
		sendKey(methodDesc,  handle, VK_CONTROL, KEY_DOWN );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystrokes:\"%s\"...", keystrokes);
		sendKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: CTRL Up");
		sendKey(methodDesc,  handle, VK_CONTROL, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{CTRL DOWN}");
	if( strncmp( keystrokes+*pDest, "{CTRL DOWN}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: CTRL Down");
		sendKey(methodDesc,  handle, VK_CONTROL, KEY_DOWN );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{CTRL UP}");
	if( strncmp( keystrokes+*pDest, "{CTRL UP}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: CTRL Up");
		sendKey(methodDesc,  handle, VK_CONTROL, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Send CTRL Keystrokes('%s') failed. Keystrokes string not matched to CTRL key.", keystrokes);

	return REPLAYER_ERROR;
}

/**
 * sendSHIFTKeystrokes
 * sendKeystrokes recieved SHIFT token, parse input string and sends the required keystrokes
 * to window
 * WARNING: uses recursion to handle embedded tokens 
 */
int Replayer::sendSHIFTKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pLevel, int *pDest )
{
	int len = strlen("{SHIFT:");
	if( strncmp( keystrokes+*pDest, "{SHIFT:", len ) == 0 )
	{
		*pDest = *pDest + len;
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: SHIFT Down");
		sendKey(methodDesc,  handle, VK_SHIFT, KEY_DOWN );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystrokes:\"%s\"...", keystrokes);
		sendKeystrokes(methodDesc, handle, keystrokes, pLevel, pDest );
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: SHIFT Up");
		sendKey(methodDesc,  handle, VK_SHIFT, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{SHIFT DOWN}");
	if( strncmp( keystrokes+*pDest, "{SHIFT DOWN}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: SHIFT Down");
		sendKey(methodDesc,  handle, VK_SHIFT, KEY_DOWN );

		return REPLAYER_SUCCESS;
	}

	len = strlen("{SHIFT UP}");
	if( strncmp( keystrokes+*pDest, "{SHIFT UP}", len ) == 0 )
	{
		*pDest = *pDest + len;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending keystroke: SHIFT Up");
		sendKey(methodDesc,  handle, VK_SHIFT, KEY_UP );

		return REPLAYER_SUCCESS;
	}

	logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Send SHIFT Keystrokes('%s') failed. Keystrokes string not matched to SHIFT key.", keystrokes);
	
	return REPLAYER_ERROR;
}

/**
 * doPauseKeystrokes
 * parses the pause cmd from the keystrokes string and performs pause
 */
int Replayer::doPauseKeystrokes(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pDest )
{
	char strPause[9];
	int j = 0;
	int nPause = 0;
	int len = strlen("{PAUSE}");

	if( strncmp( keystrokes+*pDest, "{PAUSE}", len ) == 0 )
	{
		*pDest = *pDest + len -1;
		
		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Keystroke {PAUSE} - Pausing for 1 second...");
		Sleep(1000);

		return REPLAYER_SUCCESS;
	}

	len = strlen("{PAUSE:");
	if( strncmp( keystrokes+*pDest, "{PAUSE:", len ) == 0 )
	{
		*pDest = *pDest + len;
		
		while (keystrokes[*pDest] != '}' && j<9)
		{
			strPause[j] = keystrokes[*pDest];
			*pDest = *pDest + 1;
			j++;
		}

		strPause[j] = '\0'; 

		nPause = atoi(strPause);

		if ((nPause = atoi(strPause)) > 0)
		{
			logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Keystroke {PAUSE:%s} - Pausing for %d ms...", strPause, nPause);
			Sleep(nPause);

			return REPLAYER_SUCCESS;
		}
		else
		{
			logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Send PAUSE Keystrokes ('%s') failed - Invalid Pause value:\"{PAUSE:%s}\"", keystrokes, strPause);
			return REPLAYER_ERROR;
		}
	}

	logger->Log(handle, LOG_ERROR, 0, methodDesc, logData, "Send PAUSE Keystrokes('%s') failed. Keystrokes string not matched to PAUSE key.", keystrokes);

	return REPLAYER_ERROR;
}

/**
 * isSendKeyToken
 * Compares token and does a sendKey if appropriate
 */
int Replayer::isSendKeyToken(char *methodDesc, SE_HANDLE *handle, char *keystrokes, int *pDest, char *token, WORD key)
{
	BOOL isToken = strncmp(keystrokes + *pDest, token, strlen(token)) == 0;
	if (isToken)
	{
		*pDest += strlen(token) - 1;

		logger->Log(handle, LOG_DEBUG, 0, methodDesc, logData, "Sending Key: %s", token);
		sendKey(methodDesc,  handle, key, KEY_STROKE);
	}
	return isToken;
}

/**
 * sendKey
 * Send actual keystrokes to window
 *
 * TODO?: alternatives to SendInput
 * PostMessage( startupData[0].hWnd, message, key, lParam );
 * keybd_event( key, scan, 0, 0 );
 */
int Replayer::sendKey(char *methodDesc, SE_HANDLE *handle, WORD key, int state)
{
	INPUT input;

	memset(&input, 0, sizeof(input));
	
	input.type = INPUT_KEYBOARD;
	input.ki.wVk = key;
	input.ki.wScan = MapVirtualKey(key, 0);

	//key down
	if (state == KEY_STROKE || state == KEY_DOWN)
	{
		input.ki.dwFlags = 0;
		if(SendInput(1, &input, sizeof(INPUT)) == 0)
		{
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Send key [%d] Failed. SendInput() Failed.", key);
			return REPLAYER_ERROR;
		}
	}

	//key up
	if (state == KEY_STROKE || state == KEY_UP)
	{
		input.ki.dwFlags = KEYEVENTF_KEYUP;
		if(SendInput(1, &input, sizeof(INPUT)) == 0)
		{
			logger->Log(handle, LOG_ERROR, GetLastError(), methodDesc, logData, "Send key [%d] Failed. SendInput() Failed.", key);
			return REPLAYER_ERROR;
		}		
	}

	return REPLAYER_SUCCESS;
}



////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//
//    The SendKey and ForceWindowFocus functions below are no longer used.

void Replayer::SendKey(char *methodDesc, SE_HANDLE *handle, HWND window, WORD key, int state)
{
	char *myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
	sprintf(myMethodDesc, "%s::SendKey\0", methodDesc);

	if (window)
	{
		if (IsWindow(window))
		{
			char windowTitle[512];

			GetWindowText(window, windowTitle, sizeof(windowTitle));

			myMethodDesc = (char*)realloc(myMethodDesc, sizeof(char) * (strlen(myMethodDesc) + strlen(windowTitle) + 48));
			sprintf(myMethodDesc, "%s - Window:[Handle:%d, Title:\"%s\"]\0", myMethodDesc, (int)window, windowTitle);

			if (key)
			{
				INPUT input;
				char keyStrVal[8];
				
				if (key == VK_RETURN)
					sprintf(keyStrVal, "RETURN\0");
				else if (key == VK_ESCAPE)
					sprintf(keyStrVal, "ESCAPE\0");
				else if (key == VK_SPACE)
					sprintf(keyStrVal, "SPACE\0");
				else
					sprintf(keyStrVal, "'%c'\0", key);

				myMethodDesc = (char*)realloc(myMethodDesc, sizeof(char) * (strlen(myMethodDesc) + strlen(keyStrVal) + 16));
				sprintf(myMethodDesc, "%s - Key:[%s]\0", myMethodDesc, keyStrVal);
				
				memset(&input, 0, sizeof(input));
				input.type = INPUT_KEYBOARD;
				input.ki.time = 0;
				input.ki.dwExtraInfo = 0;
				input.ki.wScan = 0;
				if (key == VK_RETURN || key == VK_SPACE || key == VK_ESCAPE)
					input.ki.wVk = key;
				else
					input.ki.wVk = VkKeyScan((TCHAR)key);


				EnterCriticalSection(&sendKeyCS);

				ForceWindowFocus(myMethodDesc, handle, window);

				if (state == KEY_STROKE || state == KEY_DOWN) // Key down
				{
					input.ki.dwFlags = 0;
					SendInput(1, &input, sizeof(INPUT));
				}

				if (state == KEY_STROKE || state == KEY_UP) // Key up
				{
					input.ki.dwFlags = KEYEVENTF_KEYUP;
					SendInput(1, &input, sizeof(INPUT));		
				}

				LeaveCriticalSection(&sendKeyCS);

				logger->Log(handle, LOG_VERBOSE, 0, myMethodDesc, logData, "Keystroke sent successfully!");
			}
			else
				logger->Log(handle, LOG_WARNING, 0, myMethodDesc, logData, "Key is null");
		}
		else
			logger->Log(handle, LOG_WARNING, 0, myMethodDesc, logData, "Window handle does not represent an existing window");
	}
	else
		logger->Log(handle, LOG_WARNING, 0, myMethodDesc, logData, "Window handle is null");

	free(myMethodDesc);
}

void Replayer::ForceWindowFocus(char* methodDesc, SE_HANDLE *handle, HWND window)
{
	char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));

	sprintf(myMethodDesc, "%s::ForceWindowFocus\0", methodDesc);

	if (GetForegroundWindow() != window)
	{
		if (SetForegroundWindow(window) == 0)
		{
			logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "SetForegroundWindow() attempt 1 - Failed.");

			if (SetForegroundWindow(window) == 0)
			{
				DWORD foreThread, appThread;
				BOOL attachThread;
				BOOL attached = TRUE;

				logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "SetForegroundWindow() attempt 2 - Failed.");

				foreThread = GetWindowThreadProcessId(GetForegroundWindow(), NULL);
				appThread = GetCurrentThreadId();
				
				attachThread = foreThread != appThread;

				if (attachThread)
				{
					if (AttachThreadInput(foreThread, appThread, true))
						logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "Attached foreground Window thread to current thread");
					else
					{
						attached = FALSE;
						logger->Log(handle, LOG_WARNING, GetLastError(), myMethodDesc, logData, "Could not attach foreground Window thread to current thread. System.AttachThreadInput(TRUE) failed");
					}
				}

				if (attached)
				{
					if (BringWindowToTop(window))
					{
						logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "BringWindowToTop() - Succeeded.");

						if (ShowWindow(window, SW_SHOW))
							logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "ShowWindow() - Already visible.");
						else
							logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "ShowWindow() - Succeeded.");
					}
					else
						logger->Log(handle, LOG_WARNING, GetLastError(), myMethodDesc, logData, "BringWindowToTop() - Failed.");

					
					if (attachThread)
					{
						if (AttachThreadInput(foreThread, appThread, false))
							logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "Detached foreground Window thread from current thread");
						else
							logger->Log(handle, LOG_WARNING, GetLastError(), myMethodDesc, logData, "Could not detach foreground Window thread from current thread. System.AttachThreadInput(FALSE) failed");
					}
				}
			}
			else
				logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "SetForegroundWindow() attempt 2 - Succeeded.");
		}
		else
			logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "SetForegroundWindow() attempt 1 - Succeeded.");
	}
	else
		logger->Log(handle, LOG_DEBUG, 0, myMethodDesc, logData, "Window is already foreground");

	free(myMethodDesc);
}

