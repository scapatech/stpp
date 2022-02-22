#include "stdafx.h"
#include "stdlib.h"
#include "string.h"
#include "windows.h"

static char* BACKCHANNEL_LIST = "SCAPA_ITSM_BACKCHANNEL_LIST_";
static char* BACKCHANNEL_QUERY = "SCAPA_ITSM_BACKCHANNEL_QUERY_";
static char* SCAPA_LIST = "[SCAPALIST]";
static char* SCAPA_LIST_ITEM = "[SCAPALISTITEM]";

char* buildBackChannelContent(void* handle, char* methodDesc, char* backChannelApiName, int n_argument, char** arguments, int offset, char* extraParams);
char* buildBackChannelList(void* handle, char* methodDesc, char* scapaList);
char* buildBackChannelScapaList(void* handle, char* methodDesc, char* scapaList);
char* buildBackChannelList(void* handle, char* methodDesc, int n_argument, int sz, char** arguments, int* offset);
char* buildBackChannelQuery(void* handle, char* methodDesc, int n_argument, int sz, char** arguments, int* offset);
char* getBackChannelContent(void* handle, char* methodDesc, int n_argument, int listSize, char** arguments, int* index);
void processBackChannelContent(void* handle, char* methodDesc, int n_argument, char** arguments, int* index, char** content);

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

		int i = 0, tmp = 0;
		int cookieLen = strlen(cookie);
		int resourceLen = strlen(resource);

		char* query = strstr(resource, "?");
		if (query)
			resourceLen = query - resource;

		/*
		// Remove the tail (from rightmost '/' onwards), UNLESS the rightmost '/' is the 1st character (e.g. '/docs')
		
		tmp = resourceLen;

		while (resource[resourceLen - 1] != '/')
			resourceLen--;

		if (resourceLen > 1)
		{
			while (resource[resourceLen - 1] == '/')
				resourceLen--;
		}
		else
			resourceLen = tmp;
		*/

		printf("CookiePath:[%s] - Len: %d\n", cookie, cookieLen);
		printf("Resource:[%s] - Len: %d (Path-Len: %d)\n", resource, strlen(resource), resourceLen);

		// Generally, if the cookiePathLen > resourceLen, then it can't be a match, unless the difference is only 1 and the last character of the cookie-path is '/'
		//if ((tmp = resourceLen - cookieLen) < 0)
		//	match = tmp == -1 && cookie[cookieLen - 1] == '/';

		for (i = 0; i < cookieLen && i < resourceLen && match; i++)
			match = resource[i] == cookie[i];

		if (match && resourceLen > cookieLen)
			match = cookie[cookieLen - 1] == '/' || resource[i] == '/';
	}

	printf("%sMatch\n", match ? "" : "No ");

	return match;
}

int _tmain(int argc, _TCHAR* argv[])
{
	char* cookiePath = "/a/b";
	char* resource = "/a";

	pathMatch(resource, cookiePath);

	return 0;
}

/*
int _tmain(int argc, _TCHAR* argv[])
{
	char* domain = ".scapatech.com";
	char* host = "mail.scapatech.com";

	BOOL match = TRUE;

	int cookieDomainIndex = strlen(domain) - 1;
	int requestHostIndex = strlen(host) - 1;

	while (requestHostIndex >= 0 && cookieDomainIndex >= 0 && match == 1)
	{
		printf("Compare '%c' with '%c'\n", tolower(host[requestHostIndex]), tolower(domain[cookieDomainIndex]));
		
		match = tolower(host[requestHostIndex--]) == tolower(domain[cookieDomainIndex--]);
	}

	printf("%sMatch\n", match ? "" : "No ");

	return 0;
}
*/

/*
int _tmain(int argc, _TCHAR* argv[])
{
	char* result = NULL;
	int nargs = 6;
	char* strarray[] = {"SCAPA_ITSM_BACKCHANNEL_LIST_1", "SCAPA_ITSM_BACKCHANNEL_QUERY_4", "GetTableEntryList", "23", "[SCAPALIST]", "wibble"};

	result = buildBackChannelContent(NULL, "WebTester", "GetBulkTableEntryList", nargs, strarray, 0, NULL);

	free(result);

	return 0;
}
*/

char* buildBackChannelContent(void* handle, char* methodDesc, char* backChannelApiName, int n_argument, char** arguments, int offset, char* extraParams)
{
	int index = offset;
	char* contentElements = (char*)malloc(sizeof(char));
	char* content = NULL;

	sprintf(contentElements, "\0");

	while (index < n_argument)
		processBackChannelContent(handle, methodDesc, n_argument, arguments, &index, &contentElements);

	content = (char*)malloc(sizeof(char) * (strlen(backChannelApiName) + strlen(contentElements) + (extraParams ? strlen(extraParams) : 0) + 16));

	sprintf(content, "%d/%s/%s%s\0", strlen(contentElements) + strlen(backChannelApiName) + 1, backChannelApiName, contentElements, (extraParams ? extraParams : ""));

	printf("%s\n", content);

	free(contentElements);

	return content;
}

void processBackChannelContent(void* handle, char* methodDesc, int n_argument, char** arguments, int* index, char** content)
{
	if (*index < n_argument)
	{
		char* segment = arguments[(*index)++];	// (char*)SE_STRING_CHARS(arguments[i].pvalue);
		char* value = NULL;
		char* scanFmt = (char*)malloc(sizeof(char) * (strlen(BACKCHANNEL_QUERY) + 8));
		int sz = 0;

		sprintf(scanFmt, "%s%%d\0", BACKCHANNEL_LIST);
		if (strstr(segment, BACKCHANNEL_LIST) == segment && sscanf(segment, scanFmt, &sz) == 1)
			value = buildBackChannelList(handle, methodDesc, n_argument, sz, arguments, index);
		else
		{
			sprintf(scanFmt, "%s%%d\0", BACKCHANNEL_QUERY);
			if (strstr(segment, BACKCHANNEL_QUERY) == segment && sscanf(segment, scanFmt, &sz) == 1)
				value = buildBackChannelQuery(handle, methodDesc, n_argument, sz, arguments, index);
			else
			{
				if (strcmp(segment, SCAPA_LIST) == 0)
					value = buildBackChannelScapaList(handle, methodDesc, arguments[(*index)++]);
				else
				{
					value = (char*)malloc(sizeof(char) * (strlen(segment) + 1));
					sprintf(value, "%s\0", segment);
				}
			}
		}

		if (value)
		{
			*content = (char*)realloc(*content, (sizeof(char) * strlen(*content) + strlen(value) + 16));
			sprintf(*content + (sizeof(char) * strlen(*content)), "%d/%s\0", strlen(value), value);
		}

		free(value);
	}
}

char* buildBackChannelScapaList(void* handle, char* methodDesc, char* scapaList)
{
	char* list = NULL;
	int count = 0;
	char* listItems = (char*)malloc(sizeof(char));

	sprintf(listItems, "\0");

	if (strlen(scapaList))	// Check list not empty
	{
		if (strstr(scapaList, SCAPA_LIST_ITEM) == scapaList)	// Check list is valid (starts with SCAPA_LIST_ITEM marker)
		{
			char* pos = scapaList + (sizeof(char) * strlen(SCAPA_LIST_ITEM));

			while (strlen(pos))
			{
				char* itemPos = strstr(pos, SCAPA_LIST_ITEM);
				int itemLen = itemPos ? itemPos - pos : strlen(pos);
				char* itemValue = (char*)malloc(sizeof(char) * (itemLen + 1));

				memset(itemValue, 0, itemLen + 1);
				memcpy(itemValue, pos, itemLen);

				listItems = (char*)realloc(listItems, sizeof(char) * (strlen(listItems) + itemLen + 16));
				sprintf(listItems + (sizeof(char) * strlen(listItems)), "%d/%s\0", itemLen, itemValue);

				free(itemValue);

				count++;
				pos += sizeof(char) * (itemLen + (itemPos ? strlen(SCAPA_LIST_ITEM) : 0));
			}

			if (count == 0)		// List contained nothing but a single SCAPA_LIST_ITEM marker, i.e. it is a list whose single item is the empty string
			{
				listItems = (char*)realloc(listItems, sizeof(char) * 4);
				sprintf(listItems, "0/\0");

				count = 1;
			}
		}
		else    // List content is 'invalid' (did not start with SCAPA_LIST_ITEM marker), therefore interpret the entire content as a single list item
		{
			listItems = (char*)realloc(listItems, sizeof(char) * (strlen(scapaList) + 16));
			sprintf(listItems, "%d/%s\0", strlen(scapaList), scapaList);

			count = 1;
		}
	}

	list = (char*)malloc(sizeof(char) * (strlen(listItems) + 16));

	sprintf(list, "%d/%s\0", count, listItems);

	free(listItems);

	return list;
}

char* buildBackChannelList(void* handle, char* methodDesc, char* scapaList)
{
	char* list = NULL;
	int count = 0;
	char* listItems = (char*)malloc(sizeof(char));
	char* pos = scapaList + (sizeof(char) * strlen(SCAPA_LIST));

	sprintf(listItems, "\0");

	while (strlen(pos))
	{
		char* itemPos = strstr(pos, SCAPA_LIST_ITEM);
		int itemLen = itemPos ? itemPos - pos : strlen(pos);
		char* itemValue = (char*)malloc(sizeof(char) * (itemLen + 1));

		memset(itemValue, 0, itemLen + 1);
		memcpy(itemValue, pos, itemLen);

		listItems = (char*)realloc(listItems, (sizeof(char) * strlen(listItems) + itemLen + 16));
		sprintf(listItems + (sizeof(char) * strlen(listItems)), "%d/%s\0", itemLen, itemValue);

		free(itemValue);

		count++;
		pos += sizeof(char) * (itemLen + (itemPos ? strlen(SCAPA_LIST_ITEM) : 0));
	}
	
	list = (char*)malloc(sizeof(char) * (strlen(listItems) + 16));

	sprintf(list, "%d/%s\0", count, listItems);

	free(listItems);

	return list;
}

char* buildBackChannelList(void* handle, char* methodDesc, int n_argument, int listSize, char** arguments, int* index)
{
	char* list = (char*)malloc(sizeof(char));

	sprintf(list, "\0");

	if (*index < n_argument)
	{
		char* listElements = getBackChannelContent(handle, methodDesc, n_argument, listSize, arguments, index);
		list = (char*)realloc(list, sizeof(char) * (strlen(listElements) + 16));

		sprintf(list, "%d/%s\0", listSize, listElements);

		free(listElements);
	}

	return list;
}

char* buildBackChannelQuery(void* handle, char* methodDesc, int n_argument, int querySize, char** arguments, int* index)
{
	char* query = (char*)malloc(sizeof(char));

	sprintf(query, "\0");

	if (*index < n_argument)
	{
		char* queryName = arguments[(*index)++];
		char* queryElements = getBackChannelContent(handle, methodDesc, n_argument, querySize - 1, arguments, index);
		query = (char*)realloc(query, sizeof(char) * (strlen(queryName) + strlen(queryElements) + 16));

		sprintf(query, "%d/%s/%s\0", strlen(queryName) + strlen(queryElements) + 1, queryName, queryElements);

		free(queryElements);
	}

	return query;
}

char* getBackChannelContent(void* handle, char* methodDesc, int n_argument, int nelements, char** arguments, int* index)
{
	char* content = (char*)malloc(sizeof(char));
	int i = 0;

	sprintf(content, "\0");

	printf("getBackChannelContent - nelements:%d, index:%d\n", nelements, *index);

	for (i = 0; i < nelements && *index < n_argument; i++)
	{
		printf("getBackChannelContent - iteration:%d\\%d, index:%d\n", i, nelements, *index);
		processBackChannelContent(handle, methodDesc, n_argument, arguments, index, &content);
	}

	return content;
}


