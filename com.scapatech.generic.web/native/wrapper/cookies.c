#include "web.h"

Cookie* createCookie(char* host)
{
	Cookie* cookie = (Cookie*)malloc(sizeof(Cookie));
	int hostLen = strlen(host);

	cookie->domain = malloc(hostLen + 1);
	memcpy(cookie->domain, host, hostLen);
	memset(cookie->domain + hostLen, 0, 1);

	cookie->name = NULL;
	cookie->value = NULL;
	cookie->date = NULL;
	cookie->path = NULL;
	cookie->secure = -1;
	cookie->version = 0;
	cookie->expires = NULL;
	cookie->expiryTime = 0;

	return cookie;
}

void destroyCookie(Cookie * pCookie)
{
	if (pCookie != NULL)
	{
		if (pCookie->domain != NULL)
		{
			free(pCookie->domain);
			pCookie->domain = NULL;
		}

		if (pCookie->name != NULL)
		{
			free(pCookie->name);
			pCookie->name = NULL;
		}

		if (pCookie->value != NULL)
		{
			free(pCookie->value);
			pCookie->value = NULL;
		}

		if (pCookie->date != NULL)
		{
			free(pCookie->date);
			pCookie->date = NULL;
		}

		if (pCookie->expires != NULL)
		{
			free(pCookie->expires);
			pCookie->expires = NULL;
		}

		if (pCookie->path != NULL)
		{
			free(pCookie->path);
			pCookie->path = NULL;
		}

		free(pCookie);
	}
}

char* getRequestCookies_ORIG(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *request, int* cookiesLen, int* cookiesCount)
{
	CookieJar cookieJar = request->pHttpClient->cookieJar;
	Cookie* cookie = NULL;
	char* cookies = NULL;
	int nameLen = 0;
	int valueLen = 0;

	*cookiesLen = 0;

	for (int i = 0; i < cookieJar.size; i++)
	{
		if ((cookie = cookieJar.cookies[i]) != NULL && checkCookie(handle, methodDesc, logData, request, cookie, TRUE))
		{
			nameLen = strlen(cookie->name);
			valueLen = strlen(cookie->value);

			cookies = realloc(cookies, *cookiesLen + nameLen + valueLen + 8);

			if (*cookiesLen > 0)
			{
				memcpy(cookies + *cookiesLen, "; ", 2);
				*cookiesLen += 2;
			}

			memcpy(cookies + *cookiesLen, cookieJar.cookies[i]->name, nameLen);
			*cookiesLen += nameLen;
			memset(cookies + *cookiesLen, '=', 1);
			(*cookiesLen)++;
			memcpy(cookies + *cookiesLen, cookieJar.cookies[i]->value, valueLen);
			*cookiesLen += valueLen;
			memset(cookies + *cookiesLen, 0, 1);

			(*cookiesCount)++;
		}
	}

	return cookies;
}

/*
 * We create a string containing the list of name-value-pairs from those cookies intended for the specified request/url.
 * The main cookie jar may contain multiple cookies with the same which all match the request, however we select
 * only one of those, based on which is the best (most specific) match.
 */
char* getRequestCookies(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *request, int* cookiesLen, int* cookiesCount)
{
	char* cookies = NULL;	// This is the string (nvps list) we'll build and return.
	CookieJar cookieJar = request->pHttpClient->cookieJar;	// The main cookie-jar
	Cookie* cookie = NULL;
	int nameLen = 0;
	int valueLen = 0;
	int indicesSize = 10;
	int* indices = (int*)malloc(sizeof(int) * indicesSize);	// This is the int array we'll build to store indices of matched cookies
	BOOL found = FALSE;
	BOOL replaced = FALSE;

	*cookiesCount = 0;
	*cookiesLen = 0;

	// In this first loop we cycle through all cookies in the main cookie-jar; building a list of the indices of
	// those cookies that match the Request, i.e. those whose domain matches the request's host.
	//
	// It may be, however, that there exist multiple cookies in the main cookie-jar with the same name, and which
	// all match the request, in which case we want to pick only the one which is the best match.
	//
	// The most specific match is the best match. E.g. if the Request's host is 'mail.scapatech.com' then a cookie 
	// whose domain is also 'mail.scapatech.com' is a better match than a cookie whose domain is '.scapatech.com',
	// though they both technically match.
	//
	// Basically for commonly-named, matching cookies, the one with the longest domain is the best match, and that's
	// the one we want to add to the Request.
	for (int i = 0; i < cookieJar.size; i++)
	{
		if ((cookie = cookieJar.cookies[i]) != NULL && checkCookie(handle, methodDesc, logData, request, cookie, TRUE))
		{
			found = FALSE;
			replaced = FALSE;
			
			// Compare each matching Cookie with our growing list of those we have already matched, looking for name clashes.
			for (int j = 0; j < *cookiesCount && !found; j++)
				if (found = strcmp(cookie->name, cookieJar.cookies[indices[j]]->name) == 0)						// Check of Cookie names match
					if (replaced = strlen(cookie->domain) > strlen(cookieJar.cookies[indices[j]]->domain))		// Check if new Cookie has longer domain than existing match
						indices[j] = i;																			// If so, replace existing Cookie with new one.

			if (!found)
			{
				// Matching Cookie's index is not already in our list, so here's where we add it

				(*cookiesCount)++;

				if (*cookiesCount > indicesSize)	// Check if we need to expand our indices list buffer (a growing array of ints basically)
				{
					indicesSize += 10;	// Expand by 10 ints at a time (just to reduce dynamic memory allocation).
					indices = (int*)realloc(indices, sizeof(int) * indicesSize);
				}
				
				indices[(*cookiesCount) - 1] = i;	// Store the matching Cookie's index in our list
			}

			//Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Host:[%s] - %s Cookie#%d %s (%s%s) - Value:[%s]", request->host, found?(replaced?"Upd":"Ign"):"Add", i, cookie->name, cookie->domain, cookie->path, cookie->value);
		}
	}

	// The second loop merely cycles through our list of selected indices and builds a
	// string of Cookie name-value pairs, i.e. the value for the Request's 'Cookies' header.
	for (int i = 0; i < *cookiesCount; i++)
	{
		cookie = cookieJar.cookies[indices[i]];

		nameLen = strlen(cookie->name);
		valueLen = strlen(cookie->value);

		cookies = realloc(cookies, *cookiesLen + nameLen + valueLen + 8);

		if (*cookiesLen > 0)
		{
			memcpy(cookies + *cookiesLen, "; ", 2);
			*cookiesLen += 2;
		}

		memcpy(cookies + *cookiesLen, cookie->name, nameLen);
		*cookiesLen += nameLen;
		memset(cookies + *cookiesLen, '=', 1);
		(*cookiesLen)++;
		memcpy(cookies + *cookiesLen, cookie->value, valueLen);
		*cookiesLen += valueLen;
		memset(cookies + *cookiesLen, 0, 1);
	}

	free(indices);	// Free our dynamically allocated ints array

	return cookies;
}

int countRequestCookies(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *request)
{
	char* value = NULL;
	int i = 0;
	int cookiesCount = 0;
	char* sep = NULL;

	while (getHeaderValue(handle, methodDesc, logData, request, TRUE, "Cookie", &value, i++))
		if (value && strcmp(value, ""))
		{
			cookiesCount++;

			sep = strstr(value, "; ");

			while (sep != NULL)
			{
				cookiesCount++;

				sep = strstr(sep + 1, "; ");
			}
		}

	free(value);

	return cookiesCount;
}

/**
 * Looks for Set-Cookie headers in the response, and adds any cookies it finds to our cookie jar
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		pHttpRequest	Pointer to an HttpRequest
 *
 * @return		SUCCESS alwaysfailures to parse or add cookies
 */
void getResponseCookies(SE_HANDLE *handle, char *callingMethod, LogData logData, HttpClient *client, HttpRequest *request, int *cookiesCount)
{
	char* value = NULL;
	char* methodDesc = malloc(strlen(callingMethod) + 24);
	int i = 0;
	BOOL added = FALSE;

	sprintf(methodDesc, "%s%s::getResponseCookies\0", isTransactionBased(callingMethod) ? "_" : "", callingMethod);

	*cookiesCount = 0;

	while (getHeaderValue(handle, methodDesc, logData, request, FALSE, "Set-Cookie", &value, i++))
		if (value && strcmp(value, ""))
		{
			Cookie *cookie = createCookie(request->host);

			if (added = parseResponseCookie(handle, methodDesc, logData, cookie, value) == SUCCESS)
				added = addCookieToJar(handle, methodDesc, logData, client, cookie) == SUCCESS;

			if (added)
				(*cookiesCount)++;
			else
				destroyCookie(cookie);
		}

	free(value);
	free(methodDesc);
}

SE_INT parseResponseCookie(SE_HANDLE *handle, char *methodDesc, LogData logData, Cookie *cookie, char *cookieValue)
{
	// We're basically looking at a semi-colon separated list of nvps (name-value pairs).
	// Each nvp uses the '=' character so separate it's name and value. The value may be enclosed in double-quotes.
	// The first nvp should be the actual cookie name and value.
	// All subsequent nvps will be attributes of the cookie.
	// The attribute nvps may, or may not, have a value (i.e. the may contain no '=' separator, e.g. 'Secure' or 'HttpOnly').

	SE_INT rtn = SUCCESS;
	char* start = cookieValue;
	char* end = NULL;
	int len = 0;
	int i = 0;
	char* name = NULL;		// We re-use this name and 
	char* value = NULL;		// value for each nvp
	int nameLen = 0;
	int valueLen = 0;
	int cookieValueLen = 0;

	while (isWhitespace(start[0], FALSE))	// Skip any whitespace at the start of the cookie value (there shouldn't really be any).
		start++;

	end = strstr(start, ";");
	len = end ? end - start : strlen(start);

	while (len)	// This is our main loop where we cycle through the list of nvps in the Set-Cookie: value
	{
		char* split = memmem(start, "=", len);

		nameLen = 0;
		valueLen = 0;

		if (split != NULL)	// We're dealing with a nvp with both a name and a value, e.g. 'Domain=mydomain.com'.
		{
			nameLen = split - start;
			valueLen = (len - nameLen) - 1;

			name = realloc(name, nameLen + 1);
			value = realloc(value, valueLen + 1);

			memcpy(name, start, nameLen);
			memset(name + nameLen, 0, 1);

			while (isWhitespace(name[nameLen - 1], FALSE))	// Trim any whitespace from the end of the name
			{
				nameLen--;
				memset(name + nameLen, 0, 1);
			}

			start = split + 1;	// Move to the first character after the '=', i.e. the start of the value

			while (isWhitespace(start[0], FALSE))	// Skip any whitespace from the start of the value
			{
				start++;
				valueLen--;
			}

			memcpy(value, start, valueLen);
			memset(value + valueLen, 0, 1);

			while (isWhitespace(name[nameLen - 1], FALSE))	// Trim any whitespace from the end of the value
			{
				valueLen--;
				memset(value + valueLen, 0, 1);
			}

			if (i == 0)	// First nvp should always be the cookie's actual name and value
			{
				if (nameLen == 0)
				{
					Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Un-named cookie detected in Set-Cookie: %s", cookieValue);
					rtn = FAILURE;
					break;
				}

				cookie->name = realloc(cookie->name, nameLen + 1);
				memcpy(cookie->name, name, nameLen);
				memset(cookie->name + nameLen, 0, 1);

				cookie->value = realloc(cookie->value, valueLen + 1);
				memcpy(cookie->value, value, valueLen);
				memset(cookie->value + valueLen, 0, 1);

				cookieValueLen = valueLen;
			}
			else    // Subsequent nvp's are attributes of the cookie
			{
				char** attribute = NULL;

				convertToLower(name);

				if (strcmp(name, "date") == 0)
					attribute = &(cookie->date);
				if (strcmp(name, "domain") == 0)
					attribute = &(cookie->domain);
				if (strcmp(name, "expires") == 0)
					attribute = &(cookie->expires);
				if (strcmp(name, "path") == 0)
					attribute = &(cookie->path);
				if (strcmp(name, "version") == 0)
					cookie->version = atoi(value);

				if (attribute != NULL)
				{
					*attribute = realloc(*attribute, valueLen + 1);
					memcpy(*attribute, value, valueLen);
					memset(*attribute + valueLen, 0, 1);
				}
			}
		}
		else    // We're dealing with a nvp with only a name, no value, e.g. 'Secure' or 'HttpOnly'.
		{
			if (i == 0)
			{
				Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Failed to parse cookie name and value from Set-Cookie: %s", cookieValue);
				rtn = FAILURE;
				break;
			}

			name = realloc(name, len + 1);
			free(value);
			value = NULL;

			memcpy(name, start, len);
			memset(name + len, 0, 1);

			while (isWhitespace(name[len - 1], FALSE))	// Trim any whitespace from the end of the name
			{
				len--;
				memset(name + len, 0, 1);
			}

			convertToLower(name);

			if (strcmp(name, "secure") == 0)
				cookie->secure = 1;
		}

		// Reset for the next iteration/nvp

		len = 0;

		if (end)
		{
			start = end + 1;

			while (isWhitespace(start[0], FALSE))	// Skip any whitespace at the start of the attribute (there shouldn't really be any).
				start++;

			end = strstr(start, ";");
			len = end ? end - start : strlen(start);
		}

		i++;
	}

	// Strip quotes from cookie value
	if (rtn == SUCCESS && cookie->version == 0 && cookie->value != NULL && cookieValueLen > 1 && cookie->value[0] == '\"' && cookie->value[cookieValueLen - 1] == '\"')
	{
		cookieValueLen -= 2;

		for (int i = 0; i < cookieValueLen; i++)
			cookie->value[i] = cookie->value[i + 1];

		memcpy(cookie->value + cookieValueLen, "\0\0", 2);
	}

	free(name);
	free(value);

	return rtn;
}

/**
 * Adds a cookie to an HttpClient, allocating extra memory as necessary
 *
 * @param		handle			The Scapa engine handle
 * @param		pHttpClient		Pointer to an HttpClient
 * @param		pCookie			Pointer to a Cookie
 *
 * @return		SUCCESS, unless there is a memory allocation failure, in which case FAILURE
 */
SE_INT addCookieToJar(SE_HANDLE *handle, char *callingMethod, LogData logData, HttpClient *pHttpClient, Cookie *pCookie)
{
	int	result = FAILURE;
	if (pCookie != NULL && pCookie->name != NULL && strcmp(pCookie->name, "") != 0)
	{
		char *methodDesc = NULL;
		char *cookieDesc = NULL;

		methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + strlen(pCookie->name) + 48));
		sprintf(methodDesc, "%s%s::addCookieToJar(%s)\0", isTransactionBased(callingMethod) ? "_" : "", callingMethod, pCookie->name);

		getCookieDesc(pCookie, &cookieDesc);

		if (setCookieExpiryTime(handle, methodDesc, logData, pCookie))
		{
			int	i = 0;

			for (i = 0; i < pHttpClient->cookieJar.size && result != SUCCESS; i++)
			{
				if (pHttpClient->cookieJar.cookies[i] == NULL) // Since we never actually remove cookies from the jar, then if we do find an empty slot that must mean we haven't found a matching cookie already in the cookie jar
				{
					pHttpClient->cookieJar.cookies[i] = pCookie;

					Log(handle, LOG_INFO, 0, 0, methodDesc, logData, "Added new Cookie into Cookie-Jar (empty slot %d of %d) - Cookie:[%s]", i + 1, pHttpClient->cookieJar.size, cookieDesc);

					result = SUCCESS;
				}
				else
				{
					if (strcmp(pHttpClient->cookieJar.cookies[i]->name, pCookie->name) == 0 && strcmp(pHttpClient->cookieJar.cookies[i]->domain, pCookie->domain) == 0)	// We use the cookie name and domain to uniquely identify each cookie
					{
						destroyCookie(pHttpClient->cookieJar.cookies[i]);
						pHttpClient->cookieJar.cookies[i] = pCookie;

						Log(handle, LOG_INFO, 0, 0, methodDesc, logData, "Replaced existing Cookie in Cookie-Jar (slot %d of %d) - Cookie:[%s]", i + 1, pHttpClient->cookieJar.size, cookieDesc);

						result = SUCCESS;
					}
				}
			}

			if (result != SUCCESS)
			{
				// If we got to here, then we have to increase the size of the cookie jar

				Cookie	**newCookies;
				int newSize = pHttpClient->cookieJar.size + SIZE_OF_COOKIE_JAR;

				Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "Expanding Cookie-Jar slots from %d to %d", pHttpClient->cookieJar.size, newSize);

				if ((newCookies = malloc(sizeof(int) * newSize)) != NULL)
				{
					for (i = 0; i < newSize; i++)
						newCookies[i] = NULL;

					for (i = 0; i < pHttpClient->cookieJar.size + SIZE_OF_COOKIE_JAR; i++)
						if (i < pHttpClient->cookieJar.size)
							newCookies[i] = pHttpClient->cookieJar.cookies[i];
						else if (i == pHttpClient->cookieJar.size)
						{
							newCookies[i] = pCookie;

							Log(handle, LOG_INFO, 0, 0, methodDesc, logData, "Added new Cookie into Cookie-Jar (empty slot %d of %d) - Cookie:[%s]", i + 1, newSize, cookieDesc);
						}
						else
							newCookies[i] = NULL;

					free((void*)pHttpClient->cookieJar.cookies);
					pHttpClient->cookieJar.cookies = newCookies;
					pHttpClient->cookieJar.size += SIZE_OF_COOKIE_JAR;

					result = SUCCESS;
				}
				else
					Log(handle, LOG_ERROR, GetLastError(), 0, methodDesc, logData, "System.malloc() call failed while trying to increase Cookie-Jar size");
			}
		}

		free(cookieDesc);
		free(methodDesc);
	}
	else
		Log(handle, LOG_ERROR, GetLastError(), 0, callingMethod, logData, "Cannot add a%s Cookie to the cookie jar", pCookie == NULL ? " null" : "n un-named");

	return result;
}

/**
 * Gets the number of cookies currently stored by the HttpClient
 *
 * @param		pHttpClient		Pointer to the HttpClient
 *
 * @return		The number of cookies currently being stored by the HttpClient
 */
int getCookiesSize(HttpClient *	pHttpClient)
{
	int	count = 0;

	for (int i = 0; i < pHttpClient->cookieJar.size; i++)
		if (pHttpClient->cookieJar.cookies[i] != NULL)
			count++;

	return count;
}

/*
	Still not really not sure about the exact rules for cookie-handling wrt paths.
	More reading required - patch matching is turned off for now
*/
BOOL pathMatch(char* resource, char* cookie)
{
	BOOL match = TRUE;

	if (resource != NULL && cookie != NULL && strcmp(cookie, "/") != 0 && strcmp(cookie, "") != 0)
	{
		/*
			First we use resourcePathLen to identify the resource-path, i.e. the relevant prefix of the full resource,
			(what's left after stripping away any query tail section and then the rightmost '/' and everything after it).

			Then just match the cookie-path to the resource-path, character by character, starting at the beginning.
			If there's any unmatched resource-path left over, then its considered a match if the cookie-path ends
			with '/', or if the 1st unmatched character	in the resource-path is a '/'.
		*/

		int i = 0, diffLen = 0;
		int cookiePathLen = strlen(cookie);
		int resourcePathLen = strlen(resource);

		char* query = strstr(resource, "?");
		if (query)
			resourcePathLen = query - resource;

		while (resource[resourcePathLen - 1] != '/')
			resourcePathLen--;

		while (resource[resourcePathLen - 1] == '/')
			resourcePathLen--;

		// Generally, if the cookiePathLen > resourceLen, then it can't be a match, unless the difference is only 1 and the last character of the cookie-path is '/'
		if ((diffLen = resourcePathLen - cookiePathLen) < 0)
			match = diffLen == -1 && cookie[cookiePathLen - 1] == '/';

		for (i = 0; i < cookiePathLen && i < resourcePathLen && match; i++)
			match = resource[i] == cookie[i];

		if (match && resourcePathLen > cookiePathLen)
			match = cookie[cookiePathLen - 1] == '/' || resource[i] == '/';
	}

	return match;
}

/**
 *	This function decides whether the information in the cookie should be used with the given request
 *
 *	@param handle				The Scapa engine handle
 *	@param pHttpRequest			Pointer to an HttpRequest
 *	@param cookie				A Cookie
 *	@return TRUE / FALSE		TRUE if the cookie and request match,
 *								FALSE otherwise, or if an unexpected condition occurs.
 */
BOOL checkCookie(SE_HANDLE* handle, char *callingMethod, LogData logData, HttpRequest* pHttpRequest, Cookie* pCookie, BOOL log)
{
	BOOL sendCookie = FALSE;
	char* methodDesc = (char*)malloc(sizeof(char) * (strlen(callingMethod) + 24));
	sprintf(methodDesc, "%s::checkCookie\0", callingMethod);

	if (pCookie->name != NULL && strcmp(pCookie->name, "") != 0)	// Cookie should always have a name
	{
		methodDesc = (char*)realloc(methodDesc, sizeof(char) * (strlen(callingMethod) + strlen(pCookie->name) + 24));
		sprintf(methodDesc, "%s::checkCookie(%s)\0", callingMethod, pCookie->name);

		if (pCookie->value != NULL && strcmp(pCookie->value, "") != 0)
		{
			if (pCookie->domain != NULL && strcmp(pCookie->domain, "") != 0)
			{
				if (pHttpRequest->host != NULL && strcmp(pHttpRequest->host, "") != 0)
				{
					/* From RFC 6265
					5.1.3.Domain Matching

					A string domain - matches a given domain string if at least one of the
					following conditions hold :

					o  The domain string and the string are identical.  (Note that both
						the domain string and the string will have been canonicalized to
						lower case at this point.)

					o  All of the following conditions hold :

						*	The domain string is a suffix of the string.

						*	The last character of the string that is not included in the
							domain string is a %x2E(".") character.

						*	The string is a host name(i.e., not an IP address).
					*/

					if (strlen(pCookie->domain) <= strlen(pHttpRequest->host))
					{
						// Compare the Request host with the Cookie domain, character by character, starting at the end and working backwards.

						BOOL domainMatch = TRUE;
						int cookieDomainIndex = strlen(pCookie->domain) - 1;
						int requestHostIndex = strlen(pHttpRequest->host) - 1;

						while (requestHostIndex >= 0 && cookieDomainIndex >= 0 && domainMatch)
							domainMatch = tolower(pHttpRequest->host[requestHostIndex--]) == tolower(pCookie->domain[cookieDomainIndex--]);

						if (domainMatch && requestHostIndex >= 0 && pCookie->domain[0] != '.')
							domainMatch = pHttpRequest->host[requestHostIndex] == '.';	// Last unmatched character in request host must be a "."

						if (domainMatch)
						{
							// Cookie domain matches Request host

							// Now match the Request's resource to the Cookie's path (if there is one)

							if (TRUE || pathMatch(pHttpRequest->resource, pCookie->path))	// Actually, don't. Path-matching is turned off for now
							{
								if (pCookie->expiryTime == 0)
								{
									if (log)
										Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Match - Request host '%s' matches Cookie domain '%s' - Cookie never expires", pHttpRequest->host, pCookie->domain);

									sendCookie = TRUE;
								}
								else if (pCookie->expiryTime > 0)
								{
									// Compare the cookie expiry time with current time

									time_t	currentTime;
									time(&currentTime);

									if (difftime(currentTime, pCookie->expiryTime) <= 0)
									{
										if (log)
											Log(handle, LOG_VERBOSE, 0, 0, methodDesc, logData, "Match - Request host '%s' matches Cookie domain '%s' - Cookie is valid until %s", pHttpRequest->host, pCookie->domain, pCookie->expires);

										sendCookie = TRUE;
									}
									else if (log)
										Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "No match - Cookie expired on %s", pCookie->expires);
								}
								else if (log)
									Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "No match - Cookie expiry (%s) could not be parsed as UTC time", pCookie->expires);
							}
							else if (log)	// Normal mismatch (don't log anything)
								Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "No match - Request resource '%s' does not match Cookie path '%s'", pHttpRequest->resource, pCookie->path);
						}
						else if (log && FALSE)	// Normal mismatch (don't log anything)
							Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "No match - Request host '%s' does not match Cookie domain '%s'", pHttpRequest->host, pCookie->domain);
					}
					else if (log && FALSE)	// Normal mismatch (don't log anything)
						Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "No match - Cookie domain '%s' is longer than Request host '%s' - cannot be a match", pCookie->domain, pHttpRequest->host);
				}
				else if (log)
					Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Invalid Request - Request host is %s", pHttpRequest->host ? "null" : "empty");
			}
			else if (log)
				Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Invalid Cookie - Cookie domain is %s", pCookie->domain == NULL ? "null" : "empty");
		}
		else if (log)
			Log(handle, LOG_DEBUG, 0, 0, methodDesc, logData, "No match - Cookie value is %s - Deleted cookie", pCookie->value == NULL ? "null" : "empty");
	}
	else if (log)
		Log(handle, LOG_WARNING, 0, 0, methodDesc, logData, "Invalid Cookie - Cookie name is %s", pCookie->name == NULL ? "null" : "empty");

	free(methodDesc);

	return sendCookie;
}

BOOL setCookieExpiryTime(SE_HANDLE* handle, char *callingMethod, LogData logData, Cookie* pCookie)
{
	BOOL success = pCookie->expires == NULL || strcmp(pCookie->expires, "") == 0;

	if (success)
		pCookie->expiryTime = 0;	// Set expiryTime to 0, meaning cookie never expires
	else
	{
		struct tm timeStruct;	// We'll populate this struct with the values we parse from pCookie->expires

		char month[10];		// The month should be 3 chars, but its perhaps not impossible that it could be the full month name
		char timezone[10];	// The timezone should be 3 chars, but we won't totally count on it

		memset(month, 0, 10);
		memset(timezone, 0, 10);

		pCookie->expiryTime = -1;	// Initialise expiryTime to -1, meaning pCookie->expires parse failure

		//
		// We're parsing the cookie's expiry datetime, which should be in a particular (http-date) format, though there are some variations...
		//
		//		"Sun, 15 Jul 2012 00:00:01 GMT"			(preferred  RFC 7231 format)
		//		"Sunday, 15-Jul-2012 00:00:01 GMT"		(obsolete RFC 850 format)
		//		"Sun Jul 15 00:00:01 2012"				(ANSI C's asctime() format)
		//		Thu, 01-Jan-1970 00:00:10 GMT
		//
		//	Note 1: We ignore the day name (and any comma following it). Its easier, and we don't need the day name to work out the time
		//  Note 2: We don't really mind if the timezone is missing from the end (though that should never really happen).
		//
		if (sscanf(pCookie->expires, "%*s %d %s %d %d:%d:%d %s", &timeStruct.tm_mday, month, &timeStruct.tm_year, &timeStruct.tm_hour, &timeStruct.tm_min, &timeStruct.tm_sec, timezone) > 6
			||
			sscanf(pCookie->expires, "%*s %d-%[^-]-%d %d:%d:%d %s", &timeStruct.tm_mday, month, &timeStruct.tm_year, &timeStruct.tm_hour, &timeStruct.tm_min, &timeStruct.tm_sec, timezone) > 6
			||
			sscanf(pCookie->expires, "%*s %s %d %d:%d:%d %d", month, &timeStruct.tm_mday, &timeStruct.tm_hour, &timeStruct.tm_min, &timeStruct.tm_sec, &timeStruct.tm_year) == 6)
		{
			if (timeStruct.tm_year >= 0)
			{
				// Handle 2-digit years (maybe never happens these days ???)
				// Years below 100 are handled in a special way.
				// If the year falls in the range 0 (inclusive) to 69 (inclusive), 2000 is added.
				// If the year falls in the range 70 (inclusive)to 99 (inclusive)then 1900 is added.
				if (timeStruct.tm_year < 70)
					timeStruct.tm_year += 2000;
				else if (timeStruct.tm_year < 100)
					timeStruct.tm_year += 1900;

				timeStruct.tm_year -= 1900;	// The parsed year value must be converted to the struct's definition, i.e. 'years since 1900'.

				// We have to convert the month name to month number (0-11).
				if (stristr(month, "Jan") == month)
					timeStruct.tm_mon = 0;
				else if (stristr(month, "Feb") == month)
					timeStruct.tm_mon = 1;
				else if (stristr(month, "Mar") == month)
					timeStruct.tm_mon = 2;
				else if (stristr(month, "Apr") == month)
					timeStruct.tm_mon = 3;
				else if (stristr(month, "May") == month)
					timeStruct.tm_mon = 4;
				else if (stristr(month, "Jun") == month)
					timeStruct.tm_mon = 5;
				else if (stristr(month, "Jul") == month)
					timeStruct.tm_mon = 6;
				else if (stristr(month, "Aug") == month)
					timeStruct.tm_mon = 7;
				else if (stristr(month, "Sep") == month)
					timeStruct.tm_mon = 8;
				else if (stristr(month, "Oct") == month)
					timeStruct.tm_mon = 9;
				else if (stristr(month, "Nov") == month)
					timeStruct.tm_mon = 10;
				else if (stristr(month, "Dec") == month)
					timeStruct.tm_mon = 11;

				// These two fields are ignored by mktime function
				timeStruct.tm_wday = 0;
				timeStruct.tm_yday = 0;

				// Not sure we're handling daylight saving right yet ???
				timeStruct.tm_isdst = strstr(timezone, "GMT") == timezone ? 0 : -1; // If its GMT then we're not using DST, otherwise unknown ???	

				//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "Cookie Expires(%s) = %d:%d:%d on %d/%d/%d", pCookie->expires, timeStruct.tm_hour, timeStruct.tm_min, timeStruct.tm_sec, timeStruct.tm_mday, timeStruct.tm_mon + 1, timeStruct.tm_year + 1900);

				// Note: mktime() is not thread safe
				EnterCriticalSection(&m_time_critical_section);

				if ((pCookie->expiryTime = mktime(&timeStruct)) >= 0)
				{
					struct tm* gmTimeStruct = gmtime(&pCookie->expiryTime);

					if (gmTimeStruct != NULL)
					{
						if ((pCookie->expiryTime = mktime(gmTimeStruct)) >= 0)
						{
							Log(handle, LOG_DEBUG, 0, 0, callingMethod, logData, "Cookie Expires(%s) = %lld", pCookie->expires, pCookie->expiryTime);

							success = TRUE;
						}
						else
							Log(handle, LOG_INFO, 0, 0, callingMethod, logData, "Unable to convert cookie expiry (%s) from GMT struct to time_t - System.mktime() function returned %lld - Cookie will not be sent", pCookie->expires, pCookie->expiryTime);
					}
					else
						Log(handle, LOG_INFO, 0, 0, callingMethod, logData, "Unable to convert cookie expiry (%s) from time_t (%lld) to GMT struct - System.gmtime() function returned NULL - Cookie will not be sent", pCookie->expires, pCookie->expiryTime);
				}
				else
					Log(handle, LOG_INFO, 0, 0, callingMethod, logData, "Unable to convert cookie expiry (%s) value to time_t - System.mktime() function returned %lld - Cookie will not be sent", pCookie->expires, pCookie->expiryTime);

				LeaveCriticalSection(&m_time_critical_section);
			}
			else
				Log(handle, LOG_INFO, 0, 0, callingMethod, logData, "Cookie expiry (%s) parsing yielded an invalid year value of %d - Cookie will not be sent", pCookie->expires, timeStruct.tm_year);
		}
		else
			Log(handle, LOG_INFO, 0, 0, callingMethod, logData, "Cookie expiry (%s) could not parsed as UTC time - Cookie will not be sent", pCookie->expires);

		if (!success)
		{
			pCookie->expiryTime = -1;
			success = TRUE;
		}
	}

	return success;
}

void getCookieDesc(Cookie* cookie, char** desc)
{
	size_t len = strlen(cookie->name) + strlen(cookie->value) + 4;

	*desc = (char*)realloc(*desc, sizeof(char) * len);

	sprintf(*desc, "%s=%s\0", cookie->name, cookie->value);

	if (cookie->date && strlen(cookie->date))
	{
		len += strlen(cookie->date) + 16;
		*desc = (char*)realloc(*desc, sizeof(char) * len);
		sprintf(*desc + (sizeof(char) * strlen(*desc)), "; Date=%s\0", cookie->date);
	}

	if (cookie->domain && strlen(cookie->domain))
	{
		len += strlen(cookie->domain) + 16;
		*desc = (char*)realloc(*desc, sizeof(char) * len);
		sprintf(*desc + (sizeof(char) * strlen(*desc)), "; Domain=%s\0", cookie->domain);
	}

	if (cookie->expires && strlen(cookie->expires))
	{
		len += strlen(cookie->expires) + 16;
		*desc = (char*)realloc(*desc, sizeof(char) * len);
		sprintf(*desc + (sizeof(char) * strlen(*desc)), "; Expires=%s\0", cookie->expires);
	}

	if (cookie->path && strlen(cookie->path))
	{
		len += strlen(cookie->path) + 16;
		*desc = (char*)realloc(*desc, sizeof(char) * len);
		sprintf(*desc + (sizeof(char) * strlen(*desc)), "; Path=%s\0", cookie->path);
	}

	if (cookie->version != 0)
	{
		len += 24;
		*desc = (char*)realloc(*desc, sizeof(char) * len);
		sprintf(*desc + (sizeof(char) * strlen(*desc)), "; Version=%d\0", cookie->version);
	}

	if (cookie->secure == 1)
	{
		len += 16;
		*desc = (char*)realloc(*desc, sizeof(char) * len);
		sprintf(*desc + (sizeof(char) * strlen(*desc)), "; Secure\0");
	}
}

/**
 * Debugging function.  Prints cookie information
 *
 * @param		pCookie		Pointer to a Cookie
 */
void printCookie(Cookie * pCookie)
{
	EnterCriticalSection(&m_print_critical_section);

	printf("********* Beginning printCookie ************\n");
	printf("Name -%s-\n", pCookie->name);
	printf("Value -%s-\n", pCookie->value);
	printf("Date -%s-\n", pCookie->date);
	printf("Domain -%s-\n", pCookie->domain);
	printf("Expires -%s-\n", pCookie->expires);
	printf("Path -%s-\n", pCookie->path);
	printf("Secure -%d-\n", pCookie->secure);
	printf("Version -%d-\n", pCookie->version);
	printf("*********** Finish printCookie *************\n");

	LeaveCriticalSection(&m_print_critical_section);
}

/**
 * Displays the contents of the cookie jar
 */
void displayCookieJar(HttpClient *	pHttpClient)
{
	EnterCriticalSection(&m_print_critical_section);

	printf("Start displaying cookieJar\n\n");
	for (int i = 0; i < pHttpClient->cookieJar.size && pHttpClient->cookieJar.cookies[i] != NULL; i++)
		printCookie(pHttpClient->cookieJar.cookies[i]);
	printf("End displaying cookieJar\n\n");

	LeaveCriticalSection(&m_print_critical_section);
}
