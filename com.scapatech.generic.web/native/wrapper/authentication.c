#include "web.h"

char* getServicePrincipalName(HttpRequest* request, char useSsl)
{
	char*	spn = (char*)malloc(sizeof(char) * (strlen(request->host) + 16));
	BOOL	defaultPort = !strcmp(request->port, useSsl ? "443" : "80");

	sprintf(spn, "HTTP/%s%s%s\0", request->host, defaultPort ? "" : ":", defaultPort ? "" : request->port);	// Construct Service-Principal-Name

	return spn;
}

char* getAuthUserDesc(HttpClient* client)
{
	char* desc;
	char username[UNLEN + 1];
	char domain[DNLEN + 1];

	BOOL impersonate = client->userName != NULL && strcmp(client->userName, "") != 0 && client->userDomain != NULL;

	memset(username, 0, sizeof(char) * (UNLEN + 1));
	memset(domain, 0, sizeof(char) * (DNLEN + 1));

	if (impersonate)
	{
		memcpy(username, client->userName, strlen(client->userName) * sizeof(char));
		memcpy(domain, client->userDomain, strlen(client->userDomain) * sizeof(char));
	}
	else
	{
		DWORD size = UNLEN + 1;
		BYTE sidBuffer[256];
		PSID pSid = (PSID)sidBuffer;
		DWORD sidSize = 256;
		SID_NAME_USE sidType;

		GetUserName(username, &size);

		size = DNLEN + 1;
		LookupAccountName(NULL, username, (PSID)pSid, &sidSize, domain, &size, &sidType);
	}

	desc = (char*)malloc(sizeof(char) * (strlen(username) + strlen(domain) + 4));

	sprintf(desc, "%s%s%s\0", domain, strcmp(domain, "") ? "\\" : "", username);

	return desc;
}

BOOL getAuthCredentials(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* client, char* authProviderName, PCredHandle credHandle, PTimeStamp lifetime)
{
	BOOL success = FALSE;
	SECURITY_STATUS status;
	SEC_WINNT_AUTH_IDENTITY ClientAuthID;

	BOOL impersonate = client->userName != NULL && strcmp(client->userName, "") != 0;

	if (impersonate)
	{
		ZeroMemory(&ClientAuthID, sizeof(ClientAuthID));

		ClientAuthID.User = (unsigned char *)client->userName;
		ClientAuthID.UserLength = strlen(client->userName);

		ClientAuthID.Domain = (unsigned char *)client->userDomain;
		ClientAuthID.DomainLength = strlen(client->userDomain);

		ClientAuthID.Password = (unsigned char *)client->userPassword;
		ClientAuthID.PasswordLength = strlen(client->userPassword);

		ClientAuthID.Flags = SEC_WINNT_AUTH_IDENTITY_ANSI;
	}

	if ((status = pSFT->AcquireCredentialsHandleA(NULL, authProviderName, SECPKG_CRED_OUTBOUND, NULL, impersonate ? &ClientAuthID : NULL, NULL, NULL, credHandle, lifetime)) == SEC_E_OK)
		success = TRUE;
	else
		Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Failed - SSPI::AquireCredentialsHandle() Failed - Err:%lx", status);

	return success;
}

void parseAuthenticationHeader(char* headerValue, char** provider, char** token)
{
	if (provider != NULL || token != NULL)
	{
		int		len = strlen(headerValue);
		char*	space = strstr(headerValue, " ");
		int		providerLen = space ? (space - headerValue) / sizeof(char) : len;

		if (provider != NULL)
		{
			*provider = (char*)realloc(*provider, sizeof(char) * (providerLen + 1));
			memcpy(*provider, headerValue, providerLen * sizeof(char));
			memset(*provider + (providerLen * sizeof(char)), 0, sizeof(char));
		}

		if (token != NULL)
		{
			if (space)
			{
				int tokenLen = len - (providerLen + 1);

				*token = (char*)realloc(*token, sizeof(char) * (tokenLen + 1));
				memcpy(*token, space + sizeof(char), tokenLen * sizeof(char));
				memset(*token + (tokenLen * sizeof(char)), 0, sizeof(char));
			}
			else
			{
				*token = (char*)realloc(*token, sizeof(char));
				memset(*token, 0, sizeof(char));
			}
		}
	}
}

BOOL isUnauthorized(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, char** provider, char** token, int occurrence)
{
	BOOL unauthorized = FALSE;

	if (pHttpRequest->responseCode == 401 || pHttpRequest->responseCode == 407)	// Unauthorized - Authentication required.
	{
		if (pHttpRequest->responseHeader && pHttpRequest->responseHeader->data && pHttpRequest->responseHeader->used)	// Make sure there are headers in the response
		{
			char* authenticationResponse = NULL;

			if (getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "WWW-Authenticate", &authenticationResponse, occurrence) || getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Proxy-Authenticate", &authenticationResponse, occurrence))
			{
				parseAuthenticationHeader(authenticationResponse, provider, token);

				unauthorized = TRUE;
			}
			else if (occurrence == 0)
				Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed - HTTP Response Code is %d (Unauthorized), but 'WWW-Authenticate' or 'Proxy-Authenticate' header not found", pHttpRequest->responseCode);

			free(authenticationResponse);
		}
		else
			Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Failed - HTTP Response Code is %d (Unauthorized), but no headers found in response", pHttpRequest->responseCode);
	}

	return unauthorized;
}

BOOL authenticate(SE_HANDLE* handle, char* methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest, char* provider, char* token, PRErrorCode* nsprerr, char** customErr)
{
	char*	myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(provider) + 48));
	BOOL	authenticated = FALSE;
	char* userDesc = getAuthUserDesc(pHttpRequest->pHttpClient);
	char*	spn = getServicePrincipalName(pHttpRequest, useSsl);

	sprintf(myMethodDesc, "%s%s::%s\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc, provider);

	Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "User:[%s] - Service:[%s]", userDesc, spn);

	setRequestHeader(handle, myMethodDesc, logData, pHttpRequest, "Authorization", NULL, TRUE, LOG_DEBUG); // Remove any existing 'Authorization' headers

	if (stristr(provider, "Basic\0") == provider)
	{
		if (pHttpRequest->pHttpClient->userName != NULL && strcmp(pHttpRequest->pHttpClient->userName, ""))
		{
			char* base64EncodedToken;
			char* newHeaderValue;
			char* usernamePwd = (char*)malloc(sizeof(char) * (strlen(pHttpRequest->pHttpClient->userDomain) + strlen(pHttpRequest->pHttpClient->userName) + strlen(pHttpRequest->pHttpClient->userPassword) + 4));
			char* userDesc = getAuthUserDesc(pHttpRequest->pHttpClient);

			if (token != NULL && token[0] != 0)
				Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Server-Data:[%s]", token);

			sprintf(usernamePwd, "%s%s%s:%s\0", pHttpRequest->pHttpClient->userDomain, strcmp(pHttpRequest->pHttpClient->userDomain, "") ? "\\" : "", pHttpRequest->pHttpClient->userName, pHttpRequest->pHttpClient->userPassword);
			base64EncodedToken = base64Encode((const unsigned char*)usernamePwd, strlen(usernamePwd));
			newHeaderValue = (char*)malloc(sizeof(char) * strlen(provider) + strlen(base64EncodedToken) + 2);

			Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Client-Data:[%s]", base64EncodedToken);

			sprintf(newHeaderValue, "%s %s\0", provider, base64EncodedToken);
			setRequestHeader(handle, myMethodDesc, logData, pHttpRequest, "Authorization", newHeaderValue, TRUE, LOG_WARNING);

			free(base64EncodedToken);
			free(newHeaderValue);
			free(usernamePwd);
			free(userDesc);

			authenticated = runRequest(handle, methodDesc, logData, useSsl, pHttpRequest, nsprerr, customErr) == SUCCESS;
		}
		else
			Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "'Basic' authentication is not supported with default user (password is unknown) - Specify authentication credentials in the Task");
	}
	else if (stristr(provider, "Digest\0") == provider)
	{
		if (token != NULL && token[0] != 0)
			Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Server-Data:[%s]", token);

		Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "'Digest' authentication is not currently supported");
	}
	else
	{
		SecPkgInfo*		spi = NULL;
		SECURITY_STATUS status = pSFT->QuerySecurityPackageInfo(provider, &spi);

		if (status == SEC_E_OK)
		{
			CredHandle	hCred;
			TimeStamp	lifetime;

			if (getAuthCredentials(handle, myMethodDesc, logData, pHttpRequest->pHttpClient, provider, &hCred, &lifetime))
			{
				CtxtHandle	contextHandle;
				BOOL		contextHandleCreated = FALSE;
				BOOL		authenticationFailed = FALSE;
				BOOL		authenticateServer = FALSE;
				char*		myProvider = NULL;
				char*		myToken = NULL;
				int			cycle = 0;

				while (((!authenticated && !authenticationFailed) || authenticateServer) && cycle < 5)
				{
					SecBufferDesc	inSecBufferDesc;
					SecBuffer		inSecBuffer;
					SecBufferDesc	outSecBufferDesc;
					SecBuffer		outSecBuffer;
					ULONG			ContextAttributes;
					DWORD			outputBufferSize = spi->cbMaxToken;
					PBYTE			outputBuffer = (PBYTE)malloc(outputBufferSize);
					BOOL			inputTokenExists = token != NULL && token[0] != 0;

					sprintf(myMethodDesc, "%s%s::%s#%d%s\0", isTransactionBased(methodDesc) ? "_" : "", methodDesc, provider, cycle + 1, authenticateServer ? "(authenticate server)" : "");

					authenticationFailed = TRUE;

					if (inputTokenExists)	// We received an authorization token from the server.
					{
						// Input Buffer
						inSecBuffer.BufferType = SECBUFFER_TOKEN;
						inSecBuffer.pvBuffer = NULL;
						inSecBuffer.cbBuffer = base64Decode(token, (unsigned char **)&inSecBuffer.pvBuffer);

						if (inputTokenExists = inSecBuffer.cbBuffer > 0)
						{
							inSecBufferDesc.ulVersion = SECBUFFER_VERSION;
							inSecBufferDesc.cBuffers = 1;
							inSecBufferDesc.pBuffers = &inSecBuffer;

							Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Server-Token:[%s]", token);
						}
						else
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "Base64 decoding failed on Server-Token:[%s]", token);
					}

					// Output Buffer
					outSecBuffer.BufferType = SECBUFFER_TOKEN;
					outSecBuffer.cbBuffer = outputBufferSize;
					outSecBuffer.pvBuffer = outputBuffer;

					outSecBufferDesc.ulVersion = SECBUFFER_VERSION;
					outSecBufferDesc.cBuffers = 1;
					outSecBufferDesc.pBuffers = &outSecBuffer;

					// This function; InitializeSecurityContext, is the essence of authentication with SSPI.
					status = pSFT->InitializeSecurityContextA(&hCred, cycle == 0 ? NULL : &contextHandle, (SEC_CHAR*)spn, ISC_REQ_INTEGRITY, 0, SECURITY_NETWORK_DREP, inputTokenExists ? &inSecBufferDesc : NULL, 0, &contextHandle, &outSecBufferDesc, &ContextAttributes, &lifetime);

					contextHandleCreated = TRUE;

					if (status == SEC_E_OK)
					{
						Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "InitializeSecurityContext succeeded - Status: SEC_E_OK - The security context was successfully initialized. There is no need for another InitializeSecurityContext (%s) call. If the function returns an output token, that is, if the SECBUFFER_TOKEN in pOutput is of nonzero length, that token must be sent to the server", provider);
						authenticationFailed = FALSE;
					}
					else if (status == SEC_I_CONTINUE_NEEDED)
					{
						Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "InitializeSecurityContext ongoing - Status: SEC_I_CONTINUE_NEEDED - The client must send the output token to the server and wait for a return token. The returned token is then passed in another call to InitializeSecurityContext (%s). The output token can be empty", provider);
						authenticationFailed = FALSE;
					}
					else if (status == SEC_I_COMPLETE_AND_CONTINUE)
					{
						Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "InitializeSecurityContext ongoing - Status: SEC_I_COMPLETE_AND_CONTINUE - The client must call CompleteAuthToken and then pass the output to the server. The client then waits for a returned token and passes it, in another call, to InitializeSecurityContext (%s)", provider);

						if ((status = pSFT->CompleteAuthToken(&contextHandle, &outSecBufferDesc)) == SEC_E_OK)
							authenticationFailed = FALSE;
						else
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - CompleteAuthToken() - Failed - Err:%lx\n", status);
					}
					else if (status == SEC_I_COMPLETE_NEEDED)
					{
						Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Unexpected/Unhandled Status: SEC_I_COMPLETE_NEEDED - The client must finish building the message and then call the CompleteAuthToken function");
					}
					else if (status == SEC_I_INCOMPLETE_CREDENTIALS)
					{
						Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Status: SEC_I_INCOMPLETE_CREDENTIALS - Use with Schannel. The server has requested client authentication, and the supplied credentials either do not include a certificate or the certificate was not issued by a certification authority that is trusted by the server");
					}
					else if (status == SEC_E_INCOMPLETE_MESSAGE)
					{
						Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Unexpected/Unhandled Status: SEC_E_INCOMPLETE_MESSAGE - Use with Schannel. Data for the whole message was not read from the wire. When this value is returned, the pInput buffer contains a SecBuffer structure with a BufferType member of SECBUFFER_MISSING. The cbBuffer member of SecBuffer contains a value that indicates the number of additional bytes that the function must read from the client before this function succeeds. While this number is not always accurate, using it can help improve performance by avoiding multiple calls to this function");
					}
					else
					{
						if (status == SEC_E_INSUFFICIENT_MEMORY)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_INSUFFICIENT_MEMORY - There is not enough memory available to complete the requested action");
						else if (status == SEC_E_INTERNAL_ERROR)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_INTERNAL_ERROR - An error occurred that did not map to an SSPI error code");
						else if (status == SEC_E_INVALID_HANDLE)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_INVALID_HANDLE - The handle passed to the function is not valid");
						else if (status == SEC_E_INVALID_TOKEN)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_INVALID_TOKEN - The error is due to a malformed input token, such as a token corrupted in transit, a token of incorrect size, or a token passed into the wrong constrained delegation.Passing a token to the wrong package can happen if the client and server did not negotiate the proper constrained delegation");
						else if (status == SEC_E_LOGON_DENIED)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_LOGON_DENIED - The logon failed");
						else if (status == SEC_E_NO_AUTHENTICATING_AUTHORITY)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_NO_AUTHENTICATING_AUTHORITY - No authority could be contacted for authentication.The domain name of the authenticating party could be wrong, the domain could be unreachable, or there might have been a trust relationship failure");
						else if (status == SEC_E_NO_CREDENTIALS)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_NO_CREDENTIALS - No credentials are available in the constrained delegation");
						else if (status == SEC_E_TARGET_UNKNOWN)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_TARGET_UNKNOWN - The target was not recognized");
						else if (status == SEC_E_UNSUPPORTED_FUNCTION)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_UNSUPPORTED_FUNCTION - A context attribute flag that is not valid(ISC_REQ_DELEGATE or ISC_REQ_PROMPT_FOR_CREDS) was specified in the fContextReq parameter");
						else if (status == SEC_E_WRONG_PRINCIPAL)
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: SEC_E_WRONG_PRINCIPAL - The principal that received the authentication request is not the same as the one passed into the pszTargetName parameter.This indicates a failure in mutual authentication");
						else
							Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext failed - Error: %lx", status);

						if (cycle == 0)
							contextHandleCreated = FALSE;
					}

					if (inputTokenExists)
						free(inSecBuffer.pvBuffer);

					if (!authenticationFailed)
					{
						if (authenticateServer)
						{
							authenticateServer = FALSE;
							authenticated = TRUE;
						}
						else
						{
							if (outSecBuffer.cbBuffer > 0)
							{
								char* base64EncodedToken = base64Encode((const unsigned char*)outSecBuffer.pvBuffer, outSecBuffer.cbBuffer);
								char* newHeaderValue = (char*)malloc(sizeof(char) * strlen(provider) + strlen(base64EncodedToken) + 2);

								Log(handle, LOG_VERBOSE, 0, 0, myMethodDesc, logData, "Client-Token:[%s]", base64EncodedToken);

								sprintf(newHeaderValue, "%s %s\0", provider, base64EncodedToken);
								setRequestHeader(handle, myMethodDesc, logData, pHttpRequest, "Authorization", newHeaderValue, TRUE, LOG_DEBUG);

								free(base64EncodedToken);
								free(newHeaderValue);
							}
							else
								setRequestHeader(handle, myMethodDesc, logData, pHttpRequest, "Authorization", NULL, TRUE, LOG_DEBUG); // Remove any existing 'Authorization' headers

							if (!(authenticated = (runRequest(handle, myMethodDesc, logData, useSsl, pHttpRequest, nsprerr, customErr) == SUCCESS)))
							{
								if (!(authenticationFailed = status == SEC_E_OK))
								{
									if (!(authenticationFailed = !isUnauthorized(handle, myMethodDesc, logData, pHttpRequest, &myProvider, &myToken, 0)))
										token = myToken;
								}
								else
									Log(handle, LOG_WARNING, 0, 0, myMethodDesc, logData, "InitializeSecurityContext succeeded but authentication failed - User may not be authorized");
							}
							else
							{
								if (pHttpRequest->responseHeader)
								{
									char* authenticationResponse = NULL;

									if (getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "WWW-Authenticate", &authenticationResponse, 0) || getHeaderValue(handle, methodDesc, logData, pHttpRequest, FALSE, "Proxy-Authenticate", &authenticationResponse, 0))
									{
										parseAuthenticationHeader(authenticationResponse, &myProvider, &myToken);

										if (myToken != NULL && myToken[0] != 0)
										{
											// We have received a further token after client authentication was successfull - this is the server authenticating itself to us (the client)
											// We'll pass this token once more through InitializeSecurityContext, to confirm the server's identity, but we don't need to run the Request again.
											token = myToken;
											authenticateServer = TRUE;
										}
									}

									free(authenticationResponse);
								}
							}
						}
					}
					else if (authenticateServer)
						authenticateServer = FALSE;

					free(outputBuffer);

					cycle++;
				}

				if (!authenticated && !authenticationFailed)
					Log(handle, LOG_ERROR, 0, 0, myMethodDesc, logData, "Authentication attempt reached max token-exchange cycles (%d) - Auto-Authentiation failed for unknown reason", cycle);

				if (contextHandleCreated)
					pSFT->DeleteSecurityContext(&contextHandle);

				free(myToken);
				free(myProvider);
			}

			pSFT->FreeCredentialsHandle(&hCred);
		}

		pSFT->FreeContextBuffer(spi);
	}

	free(userDesc);
	free(spn);
	free(myMethodDesc);

	return authenticated;
}
