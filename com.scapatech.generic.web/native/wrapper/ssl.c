#include "web.h"
#include "cert.h"

/**
 * Attempts to set the SSL directory by reading from the web.properties file.  It looks for a
 * #REPLAY#SSL# property, and sets sslDirectory to the associated value if it finds it.  Otherwise
 * sslDirectory remains NULL, which means that SSL cannot be used in any connector functions
 */
void setSslDirectory()
{
	FILE*	file;
	char	line[1024];

	char*	fileName = "applications\\com.scapatech.generic.web\\web.properties";
	char*	propertyName = "REPLAY#WEB_SSL#";
	char*	methodDesc = "Problem setting Secure Certificates Directory.";
	char*	harshReality = "It will not be possible to use SSL functions in this run.";

	if ((file = fopen(fileName, "r")))
	{
		char* temp;

		while (fgets(line, sizeof(line), file) && !sslDirectory)
		{
			if ((temp = strstr(line, propertyName)) == line)
			{
				char* trimmed = trim(temp);

				temp = trimmed + strlen(propertyName);

				if (strlen(temp))
				{
					if (strstr(temp, "sql:") == temp) // check if 'sql:' has already been prepended
					{
						sslDirectory = realloc(sslDirectory, strlen(temp) + 1);
						sprintf(sslDirectory, "%s\0", temp);
					}
					else
					{
						sslDirectory = realloc(sslDirectory, strlen(temp) + 8);
						sprintf(sslDirectory, "sql:%s\0", temp);
					}

					if (checkDir(sslDirectory + 4) != SUCCESS)
					{
						free(sslDirectory);
						sslDirectory = NULL;

						printf("%s Cannot create directory \"%s\"\n%s\n", methodDesc, sslDirectory+4, harshReality);
					}
				}

				free(trimmed);
			}
		}

		if (!sslDirectory)
			printf("%s Unable to find a valid line starting; \"%s\", in web.properties file.\n%s\n", methodDesc, propertyName, harshReality);
	}
	else
		printf("%s Unable to open file \"%s\"\n%s\n", methodDesc, fileName, harshReality);
}

/**
 * Creates and configures an SSL socket
 * @return	A configured socket if successful, NULL otherwise
 */
PRFileDesc* setupSSLSocket(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, PRNetAddr* pNetAddr, HttpRequest* pHttpRequest, int failureLevel)
{
	PRFileDesc* rtnSocket = NULL;
	PRFileDesc* tcpSocket = PR_NewTCPSocket();	// Create a new TCP socket
	BOOL ok = FALSE;

	if ((ok = tcpSocket != NULL))
	{
		rtnSocket = tcpSocket;

		if (pHttpClient->clientIPAddress != NULL && strcmp(pHttpClient->clientIPAddress, ""))
		{
			PRNetAddr localIPAddress;

			ok = FALSE;

			if (PR_StringToNetAddr(pHttpClient->clientIPAddress, &localIPAddress) == PR_SUCCESS)
			{
				if (PR_InitializeNetAddr(PR_IpAddrNull, 0, &localIPAddress) == PR_SUCCESS)
				{
					if ((PR_Bind(rtnSocket, &localIPAddress)) == PR_SUCCESS)
						ok = TRUE;
					else
						Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::PR_Bind() failed");
				}
				else
					Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::PR_InitializeNetAddr() failed");
			}
			else
				Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::PR_StringToNetAddr() failed");
		}

		if (ok)
		{
			if (pConnectionHolder->useSsl != 00000000)
				if ((rtnSocket = SSL_ImportFD(NULL, tcpSocket)) == NULL)	// Create a secure socket around the plain socket
				{
					Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_ImportFD() failed");
					rtnSocket = tcpSocket;
					ok = FALSE;
				}

			if (ok)
			{
				if (!pHttpClient->enableNagleAlgorithm)	// We configure nagle for both secure and non-secure sockets.
				{
					PRSocketOptionData sock_option_data;

					sock_option_data.option = PR_SockOpt_NoDelay;
					sock_option_data.value.no_delay = PR_TRUE;

					if (PR_SetSocketOption(rtnSocket, &sock_option_data) != PR_SUCCESS)
						Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::PR_SetSocketOption(PR_SockOpt_NoDelay) failed");
				}

				if (pConnectionHolder->useSsl != 00000000)	// The rest of the configuration is only for secure sockets
				{
					if ((ok = (createTunnelThroughProxy(handle, methodDesc, logData, pHttpClient, pConnectionHolder, pNetAddr, rtnSocket, pHttpRequest, failureLevel) == SUCCESS)))
					{
						//
						// Set ssl configuration options
						//

						SECStatus secStatus;
						ok = FALSE;

						if ((secStatus = SSL_OptionSet(rtnSocket, SSL_SECURITY, PR_TRUE)) == SECSuccess)
						{
							if ((secStatus = SSL_OptionSet(rtnSocket, SSL_HANDSHAKE_AS_CLIENT, PR_TRUE)) == SECSuccess)
							{
								if ((secStatus = SSL_OptionSet(rtnSocket, SSL_ENABLE_SSL2, PR_FALSE)) == SECSuccess)
								{
									if ((secStatus = SSL_OptionSet(rtnSocket, SSL_V2_COMPATIBLE_HELLO, PR_FALSE)) == SECSuccess)
									{
										if ((secStatus = SSL_OptionSet(rtnSocket, SSL_ENABLE_SSL3, PR_TRUE)) == SECSuccess)
										{
											if ((secStatus = SSL_OptionSet(rtnSocket, SSL_ENABLE_TLS, PR_TRUE)) == SECSuccess)
											{
												if ((secStatus = SSL_OptionSet(rtnSocket, SSL_ENABLE_DEFLATE, PR_FALSE)) == SECSuccess)
												{
													if ((secStatus = SSL_AuthCertificateHook(rtnSocket, (SSLAuthCertificate)_sslAuthCertificate, (void *)CERT_GetDefaultCertDB())) == SECSuccess)
													{
														if ((secStatus = SSL_BadCertHook(rtnSocket, (SSLBadCertHandler)_sslBadCertHandler, NULL)) == SECSuccess)
														{
															if ((secStatus = SSL_GetClientAuthDataHook(rtnSocket, (SSLGetClientAuthData)_sslGetClientAuthData, pHttpClient->sslNickname)) == SECSuccess)
															{
																if ((secStatus = SSL_HandshakeCallback(rtnSocket, (SSLHandshakeCallback)_sslHandshakeCallback, NULL)) == SECSuccess)
																{
																	SSL_CipherPrefSet(rtnSocket, SSL_RSA_WITH_NULL_MD5, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, SSL_RSA_WITH_RC4_128_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, SSL_RSA_WITH_RC4_128_MD5, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, SSL_DHE_DSS_WITH_3DES_EDE_CBC_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, SSL_DHE_RSA_WITH_3DES_EDE_CBC_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_RSA_WITH_AES_256_CBC_SHA256, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_DSS_WITH_AES_256_CBC_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_RSA_WITH_AES_256_CBC_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_RSA_WITH_AES_128_CBC_SHA256, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_DSS_WITH_AES_128_CBC_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_RSA_WITH_AES_128_CBC_SHA, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_RSA_WITH_AES_128_GCM_SHA256, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_DHE_RSA_WITH_CHACHA20_POLY1305_SHA256, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_ECDHE_RSA_WITH_CHACHA20_POLY1305_SHA256, PR_FALSE);
																	SSL_CipherPrefSet(rtnSocket, TLS_ECDHE_ECDSA_WITH_CHACHA20_POLY1305_SHA256, PR_FALSE);

																	ok = TRUE;

																	Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Secure connection established");
																}
																else
																	Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_HandshakeCallback() failed");
															}
															else
																Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_GetClientAuthDataHook() failed");
														}
														else
															Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_BadCertHook() failed");
													}
													else
														Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_AuthCertificateHook() failed");
												}
												else
													Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_OptionSet(SSL_ENABLE_DEFLATE=PR_FALSE) failed");
											}
											else
												Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR SSL_OptionSet(SSL_ENABLE_TLS=PR_TRUE) failed");
										}
										else
											Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_OptionSet(SSL_ENABLE_SSL3=PR_TRUE) failed");
									}
									else
										Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_OptionSet(SSL_V2_COMPATIBLE_HELLO=PR_FALSE) failed");
								}
								else
									Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_OptionSet(SSL_ENABLE_SSL2=PR_FALSE) failed");
							}
							else
								Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_OptionSet(SSL_HANDSHAKE_AS_CLIENT=PR_TRUE) failed");
						}
						else
							Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::SSL_OptionSet(SSL_SECURITY=PR_TRUE) failed");
					}
				}
			}
		}
	}
	else
		Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), methodDesc, logData, "NSPR::PR_NewTCPSocket() failed");

	if (!ok && rtnSocket != NULL)
	{
		PR_Close(rtnSocket);
		rtnSocket = NULL;
	}

	return rtnSocket;
}

char* _sslPassword(PK11SlotInfo* info, PRBool retry, void* arg)
{
	char* passwd = NULL;

	if (!retry && arg)
		passwd = PORT_Strdup((char *)arg);

	return passwd;
}

SECStatus _sslAuthCertificate(void* arg, PRFileDesc* socket, PRBool checksig, PRBool isServer)
{
	return SECSuccess;	// As currently stands, we couldn't care less about client certificate authorisation.  We're happy to assume that the server is who it says it is.
}

SECStatus _sslBadCertHandler(void* arg, PRFileDesc* socket)
{
	return SECSuccess;
}

SECStatus _sslHandshakeCallback(PRFileDesc* socket, void* arg)
{
	return SECSuccess;
}

SECStatus _sslGetClientAuthData(void* arg, PRFileDesc* socket, struct CERTDistNamesStr* caNames, struct CERTCertificateStr** pRetCert, struct SECKEYPrivateKeyStr** pRetKey)
{
	CERTCertificate *  cert;
	SECKEYPrivateKey * privKey;
	char *             chosenNickName = (char *)arg;
	void *             proto_win = NULL;
	SECStatus          secStatus = SECFailure;

	//printf("\n_sslGetClientAuthData(%s) - Server accepts %d names", chosenNickName, caNames->nnames);
	//for (int i = 0; i < caNames->nnames; i++)
	//	printf("\nNames#%d:[%s]", i + 1, caNames->names[i].data);

	proto_win = SSL_RevealPinArg(socket);

	if (chosenNickName)
	{
		cert = PK11_FindCertFromNickname(chosenNickName, proto_win);
		if (cert)
		{
			privKey = PK11_FindKeyByAnyCert(cert, proto_win);

			if (privKey)
				secStatus = SECSuccess;
			else
				CERT_DestroyCertificate(cert);
		}
	}
	else
	{
		// No nickname given, automatically find the right cert

		CERTCertNicknames* names = CERT_GetCertNicknames(CERT_GetDefaultCertDB(), SEC_CERT_NICKNAMES_USER, proto_win);

		//LogData nullData;

		//nullData.client = NULL;
		//nullData.user = -1;

		if (names != NULL)
		{
			for (int i = 0; i < names->numnicknames; i++)
			{
				//Log(NULL, LOG_DEBUG, 0, 0, "_sslGetClientAuthData", nullData, "Nickname#%d[%s]", i + 1, names->nicknames[i]);
				//printf("\nNickname#%d[%s]", i + 1, names->nicknames[i]);

				cert = PK11_FindCertFromNickname(names->nicknames[i], proto_win);

				if (!cert)
					continue;

				if (CERT_CheckCertValidTimes(cert, PR_Now(), PR_FALSE) != secCertTimeValid)
				{
					CERT_DestroyCertificate(cert);
					continue;
				}

				secStatus = NSS_CmpCertChainWCANames(cert, caNames);

				if (secStatus == SECSuccess)
				{
					privKey = PK11_FindKeyByAnyCert(cert, proto_win);

					if (privKey)
						break;

					secStatus = SECFailure;
					break;
				}
			}

			CERT_FreeNicknames(names);
		}
	}

	if (secStatus == SECSuccess)
	{
		*pRetCert = cert;
		*pRetKey = privKey;
	}

	return secStatus;
}

SE_INT createTunnelThroughProxy(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, PRNetAddr* pNetAddr, PRFileDesc* pSocket, HttpRequest* pHttpRequest, int failureLevel)
{
	SE_INT rtn = SUCCESS;

	if (pHttpClient->proxyName != NULL && strcmp(pHttpClient->proxyName, "") != 0)
	{
		// An http proxy host is specified - meaning we have to 'tunnel' through it.

		char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 16));
		sprintf(myMethodDesc, "%s.createTunnel\0", methodDesc);

		rtn = FAILURE;

		if (pHttpClient->proxyPort != NULL && strcmp(pHttpClient->proxyPort, "") != 0)
		{
			if (SSL_OptionSet(pSocket, SSL_SECURITY, PR_FALSE) == SECSuccess)	// Disable security to send the plaintext tunnel request.
			{
				if (PR_Connect(pSocket, pNetAddr, PR_SecondsToInterval(pHttpClient->timeout)) == PR_SUCCESS)
				{
					char* connectRequest = (char*)malloc(sizeof(char) * (strlen(pHttpRequest->host) + strlen(pHttpRequest->port) + strlen(pHttpRequest->version) + 96));
					int len = 0;
					int transferred = 0;

					sprintf(connectRequest, "CONNECT %s:%s %s\r\nProxy-Connection: Keep-Alive\r\nConnection: Keep-Alive\r\n\r\n\0", pHttpRequest->host, pHttpRequest->port, pHttpRequest->version);
					len = (int)strlen(connectRequest);

					if ((transferred = PR_Send(pSocket, connectRequest, len, 0, PR_SecondsToInterval(pHttpClient->timeout))) == len)	// Send a tunnel request to the HTTP Proxy.
					{
						char connectResponse[8192];

						connectResponse[0] = '\0';

						transferred = PR_Recv(pSocket, connectResponse, 8191, 0, PR_SecondsToInterval(pHttpClient->timeout));	// Read the response.

						if (transferred > 0)
						{
							connectResponse[transferred] = '\0';

							if ((strstr(connectResponse, " 200 ")) != NULL)	// Check for "HTTP/X.X 200 Connnection established" in the response.
							{
								char* id = (char*)malloc(sizeof(char) * (strlen(pHttpRequest->host) + strlen(pHttpRequest->port) + 2));

								sprintf(id, "%s:%s\0", pHttpRequest->host, pHttpRequest->port);

								if (SSL_SetSockPeerID(pSocket, id) == SECSuccess)
								{
									if (SSL_OptionSet(pSocket, SSL_SECURITY, PR_TRUE) == SECSuccess)	// Enable security to send the ciphertext.
									{
										Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Successfully created tunnel connection through %s:%s", pHttpClient->proxyName, pHttpClient->proxyPort);
										rtn = SUCCESS; // Tunnel established
									}
									else
										Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), myMethodDesc, logData, "NSPR::SSL_OptionSet(SSL_SECURITY=PR_TRUE) failed");
								}
								else
									Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), myMethodDesc, logData, "NSPR::SSL_SetSockPeerID(%s) failed", id);

								free(id);
							}
							else
								Log(handle, failureLevel, 0, 0, myMethodDesc, logData, "Tunnel request failed (' 200 ' not found in response)");
						}
						else
							Log(handle, failureLevel, 0, transferred == 0 ? 0 : (pConnectionHolder->nsprerr = PR_GetError()), myMethodDesc, logData, "NSPR::PR_Recv() %s", transferred == 0 ? " - Received 0 bytes (connection closed by server)" : " failed");
					}
					else
						Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), myMethodDesc, logData, "NSPR::PR_Send() failed - Sent %d of %d bytes", transferred, len);

					free(connectRequest);

					if (rtn != SUCCESS)
						PR_Shutdown(pSocket, PR_SHUTDOWN_BOTH);
				}
				else
					Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), myMethodDesc, logData, "NSPR::PR_Connect() failed");
			}
			else
				Log(handle, failureLevel, 0, pConnectionHolder->nsprerr = PR_GetError(), myMethodDesc, logData, "NSPR::SSL_OptionSet(SSL_SECURITY=PR_FALSE) failed");
		}
		else
			Log(handle, failureLevel, 0, 0, myMethodDesc, logData, "Proxy port is %s", pHttpClient->proxyPort == NULL ? "Null" : "Empty");

		free(myMethodDesc);
	}

	return rtn;
}


