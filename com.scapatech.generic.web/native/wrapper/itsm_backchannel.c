#include "web.h"

char* BACKCHANNEL_BULKENTRY_LIST_PREFIX = "[SCAPA_ITSM_BACKCHANNEL_LIST_";
char* BACKCHANNEL_BULKENTRY_QUERY_PREFIX = "[SCAPA_ITSM_BACKCHANNEL_QUERY_";
char* SCAPA_LIST = "[SCAPALIST]";
char* SCAPA_LIST_ITEM = "[SCAPALISTITEM]";

char* buildBackChannelResource(SE_HANDLE* handle, char* methodDesc, LogData logData, char* resource, char* backChannelApiName, SE_INT n_argument, SE_REFER *arguments, int offset, char* extraParameters)
{
	char* rawContent = buildBackChannelContent(handle, methodDesc, logData, backChannelApiName, n_argument, arguments, offset, NULL);
	char* content = urlEncode(rawContent, FALSE);

	int resourceLen = strlen(resource);
	int contentLen = strlen(content);
	int extraParamsLen = extraParameters ? strlen(extraParameters) : 0;
	int sz = sizeof(char) * (resourceLen + contentLen + extraParamsLen + 16);
	char* backChannelResource = (char*)malloc(sz);

	memset(backChannelResource, 0, sz);

	memcpy(backChannelResource, resource, resourceLen * sizeof(char));
	sz = sizeof(char) * resourceLen;

	memcpy(backChannelResource + sz, "?param=", 7 * sizeof(char));
	sz += sizeof(char) * 7;

	memcpy(backChannelResource + sz, content, contentLen * sizeof(char));
	sz += sizeof(char) * contentLen;

	if (extraParamsLen > 0)
		memcpy(backChannelResource + sz, extraParameters, extraParamsLen * sizeof(char));

	//sprintf(backChannelResource, "%s?param=%s%s\0", resource, content, extraParameters ? extraParameters : "");

	free(content);
	free(rawContent);

	//Log(handle, LOG_LOG, 0, 0, methodDesc, logData, "BackChannelResource:[%s]", backChannelResource);

	return backChannelResource;
}


char* buildBackChannelContent(SE_HANDLE* handle, char* methodDesc, LogData logData, char* backChannelApiName, SE_INT n_argument, SE_REFER* arguments, int offset, char* extraParams)
{
	int index = offset;
	char* contentElements = (char*)malloc(sizeof(char));
	char* content = NULL;
	int apiNameLen = strlen(backChannelApiName);
	int extraParamsLen = extraParams ? strlen(extraParams) : 0;
	int contentLen = 0;
	int sz = 0;

	memset(contentElements, 0, 1);
	while (index < n_argument)
		processBackChannelContent(handle, methodDesc, logData, n_argument, arguments, &index, &contentElements);

	contentLen = strlen(contentElements);

	sz = sizeof(char) * (apiNameLen + contentLen + extraParamsLen + 16);
	content = (char*)malloc(sz);
	memset(content, 0, sz);

	sz = sizeof(char) * (apiNameLen + getWideCharCount(contentElements, CP_UTF8) + 1);
	sprintf(content, "%d/%s/\0", sz, backChannelApiName);
	sz = sizeof(char) * strlen(content);

	memcpy(content + sz, contentElements, contentLen * sizeof(char));
	sz += sizeof(char) * contentLen;

	if (extraParamsLen > 0)
		memcpy(content + sz, extraParams, extraParamsLen * sizeof(char));

	//sprintf(content, "%d/%s/%s%s\0", getWideCharCount(contentElements, CP_UTF8) + getWideCharCount(backChannelApiName, CP_UTF8) + 1, backChannelApiName, contentElements, (extraParams ? extraParams : ""));

	free(contentElements);

	return content;
}

void processBackChannelContent(SE_HANDLE* handle, char* methodDesc, LogData logData, SE_INT n_argument, SE_REFER* arguments, int* index, char** content)
{
	if (*index < n_argument)
	{
		//char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 64));
		char* segment = (char*)SE_STRING_CHARS(arguments[(*index)++].pvalue);
		char* value = NULL;
		char* scanFmt = (char*)malloc(sizeof(char) * (strlen(BACKCHANNEL_BULKENTRY_QUERY_PREFIX) + 8));
		int sz = 0;

		//sprintf(myMethodDesc, "%s::processBackChannelContent(%d/%d)\0", methodDesc, *index, n_argument);

		//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, segment);

		sprintf(scanFmt, "%s%%d]\0", BACKCHANNEL_BULKENTRY_LIST_PREFIX);
		if (strstr(segment, BACKCHANNEL_BULKENTRY_LIST_PREFIX) == segment && sscanf(segment, scanFmt, &sz) == 1)
			value = buildBackChannelBulkEntryList(handle, methodDesc, logData, n_argument, sz, arguments, index);
		else
		{
			sprintf(scanFmt, "%s%%d]\0", BACKCHANNEL_BULKENTRY_QUERY_PREFIX);
			if (strstr(segment, BACKCHANNEL_BULKENTRY_QUERY_PREFIX) == segment && sscanf(segment, scanFmt, &sz) == 1)
				value = buildBackChannelBulkEntryQuery(handle, methodDesc, logData, n_argument, sz, arguments, index);
			else
			{
				if (strcmp(segment, SCAPA_LIST) == 0)
					value = buildBackChannelScapaList(handle, methodDesc, logData, (char*)SE_STRING_CHARS(arguments[(*index)++].pvalue));
				else
				{
					sz = sizeof(char) * strlen(segment);
					value = (char*)malloc(sz + sizeof(char));
					memcpy(value, segment, sz);
					memset(value + sz, 0, 1);

					//sprintf(value, "%s\0", segment);
				}
			}
		}

		if (value)
		{
			int contentLen = strlen(*content);
			int valueLen = strlen(value);

			// Expand the contents buffer and set the new end section to null
			sz = sizeof(char) * (contentLen + valueLen + 16);
			*content = (char*)realloc(*content, sz);
			sz = sizeof(char) * (valueLen + 16);
			memset((*content) + (sizeof(char) * contentLen), 0, sz);

			sz = sizeof(char) * contentLen;
			sprintf((*content) + sz, "%d/", getWideCharCount(value, CP_UTF8));

			sz += sizeof(char) * strlen((*content) + sz);
			memcpy((*content) + sz, value, sizeof(char) * valueLen);

			//sprintf(*content + (sizeof(char) * strlen(*content)), "%d/%s\0", getWideCharCount(value, CP_UTF8), value);
		}

		free(value);
		free(scanFmt);
		//free(myMethodDesc);
	}
}


char* buildBackChannelScapaList(SE_HANDLE* handle, char* methodDesc, LogData logData, char* scapaList)
{
	char* list = NULL;
	int count = 0;
	char* listItems = (char*)malloc(sizeof(char));
	int listItemsLen = 0;
	int sz = 0;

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

				memcpy(itemValue, pos, itemLen * sizeof(char));
				memset(itemValue + (sizeof(char) * itemLen), 0, sizeof(char));

				listItems = (char*)realloc(listItems, sizeof(char) * (listItemsLen + itemLen + 16));
				sprintf(listItems + (sizeof(char) * listItemsLen), "%d/\0", getWideCharCount(itemValue, CP_UTF8));

				listItemsLen += strlen(listItems + (sizeof(char) * listItemsLen));

				memcpy(listItems + (sizeof(char) * listItemsLen), itemValue, itemLen);
				listItemsLen += itemLen;

				memset(listItems + (sizeof(char) * listItemsLen), 0, sizeof(char));

				free(itemValue);

				count++;
				pos += sizeof(char) * (itemLen + (itemPos ? strlen(SCAPA_LIST_ITEM) : 0));
			}

			if (count == 0)		// List contained nothing but a single SCAPA_LIST_ITEM marker, i.e. it is a list whose single item is the empty string
			{
				listItems = (char*)realloc(listItems, sizeof(char) * 4);
				sprintf(listItems, "0/\0");

				listItemsLen = strlen(listItems);

				count = 1;
			}
		}
		else    // List content is 'invalid' (did not start with SCAPA_LIST_ITEM marker), therefore interpret the entire content as a single list item
		{
			int entryLen = strlen(scapaList);

			listItems = (char*)realloc(listItems, sizeof(char) * (entryLen + 16));
			sprintf(listItems, "%d/\0", getWideCharCount(scapaList, CP_UTF8));

			listItemsLen = strlen(listItems);

			memcpy(listItems + (sizeof(char) * listItemsLen), scapaList, entryLen);
			listItemsLen += entryLen;

			memset(listItems + (sizeof(char) * listItemsLen), 0, sizeof(char));

			count = 1;
		}
	}

	list = (char*)malloc(sizeof(char) * (listItemsLen + 16));

	sprintf(list, "%d/\0", count);

	sz = strlen(list);

	memcpy(list + (sizeof(char) * sz), listItems, listItemsLen * sizeof(char));
	listItemsLen += sz;

	memset(list + (sizeof(char) * listItemsLen), 0, sizeof(char));

	free(listItems);

	return list;
}

char* buildBackChannelBulkEntryList(SE_HANDLE* handle, char* methodDesc, LogData logData, SE_INT n_argument, int listSize, SE_REFER* arguments, int* index)
{
	//char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 48));
	char* listElements = (char*)malloc(sizeof(char));
	char* list = NULL;
	int listLen = 0;
	int sz = 0;

	//sprintf(myMethodDesc, "%s::buildBackChannelBulkEntryList\0", methodDesc);

	sprintf(listElements, "\0");

	//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "List Size:[%d]", listSize);

	for (int i = 0; i < listSize && *index < n_argument; i++)
	{
		//sprintf(myMethodDesc, "%s::buildBackChannelBulkEntryList(%d/%d)\0", methodDesc, i, listSize);
		processBackChannelContent(handle, methodDesc, logData, n_argument, arguments, index, &listElements);
	}

	listLen = strlen(listElements);

	list = (char*)malloc(sizeof(char) * (listLen + 16));

	sprintf(list, "%d/\0", listSize);
	sz = sizeof(char) * strlen(list);

	memcpy(list + sz, listElements, sizeof(char) * listLen);
	sz += sizeof(char) * listLen;

	memset(list + sz, 0, 1);

	free(listElements);
	//free(myMethodDesc);

	return list;
}

char* buildBackChannelBulkEntryQuery(SE_HANDLE* handle, char* methodDesc, LogData logData, SE_INT n_argument, int querySize, SE_REFER* arguments, int* index)
{
	char* queryName = (char*)SE_STRING_CHARS(arguments[(*index)++].pvalue);
	//char* myMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + strlen(queryName) + 48));
	char* queryElements = (char*)malloc(sizeof(char));
	char* query = NULL;
	int startIndex = *index;
	int endIndex = startIndex + (querySize - 1);
	wchar_t* data = NULL;
	int nameLen = strlen(queryName);
	int queryLen = 0;
	int sz = 0;

	//sprintf(myMethodDesc, "%s::buildBackChannelQuery(%s)\0", methodDesc, queryName);

	sprintf(queryElements, "\0");

	//Log(handle, LOG_DEBUG, 0, 0, myMethodDesc, logData, "Elements Count:[%d]", querySize);

	while (*index < endIndex)
	{
		//sprintf(myMethodDesc, "%s::buildBackChannelQuery(%d/%d)\0", methodDesc, (*index) - startIndex, querySize);
		processBackChannelContent(handle, methodDesc, logData, n_argument, arguments, index, &queryElements);
	}

	queryLen = strlen(queryElements);

	query = (char*)malloc(sizeof(char) * (nameLen + queryLen + 16));

	sprintf(query, "%d/\0", getWideCharCount(queryName, CP_UTF8) + getWideCharCount(queryElements, CP_UTF8) + 1);
	sz = sizeof(char) * strlen(query);

	memcpy(query + sz, queryName, sizeof(char) * nameLen);
	sz += sizeof(char) * nameLen;

	memset(query + sz, '/', 1);
	sz += sizeof(char);

	memcpy(query + sz, queryElements, sizeof(char) * queryLen);
	sz += sizeof(char) * queryLen;

	memset(query + sz, 0, 1);

	//query = (char*)malloc(sizeof(char) * (strlen(queryName) + strlen(queryElements) + 16));
	//sprintf(query, "%d/%s/%s\0", getWideCharCount(queryName, CP_UTF8) + getWideCharCount(queryElements, CP_UTF8) + 1, queryName, queryElements);

	free(queryElements);
	//free(myMethodDesc);

	return query;
}

SE_INT validateBackChannelResponse(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client)
{
	SE_INT	rtn = FAILURE;
	
	HttpRequest* lastRequest = getLastRequest(client);

	if (decodeResponse(handle, methodDesc, logData, lastRequest))
	{
		//char example[] = ";this.cacheIDRefCount={\"td444lb - ars\":1588778636000};;if(getCurWFC_NS(this.windowID)!=null) getCurWFC_NS(this.windowID).status([{cId:1,t:2,m:\"Session is invalid or has timed out.To establish a new session please reload the form currently in your browser by pressing F5.\",n:9201,a:\"\"}]);";

		BOOL isOverride = FALSE;
		char* statusMsgStart = stristr(lastRequest->responseBody->data, ".status([{");

		rtn = SUCCESS;

		if (statusMsgStart != NULL)
			statusMsgStart += 10;
		else if ((statusMsgStart = stristr(lastRequest->responseBody->data, ".override([{")) != NULL)
		{
			statusMsgStart += 12;
			isOverride = TRUE;
		}

		if (statusMsgStart != NULL)
		{
			char* statusMsgEnd = stristr(statusMsgStart, "}]);");

			if (statusMsgEnd != NULL)
			{
				int len = statusMsgEnd - statusMsgStart;
				if (len > 0)
				{
					char * msg = malloc(len + 1);
					
					rtn = FAILURE;

					memcpy(msg, statusMsgStart, len);
					memset(msg + len, 0, 1);

					Log(handle, LOG_ERROR, 0, 0, methodDesc, logData, "Response includes Remedy '.%s' error message (%s)", isOverride?"override":"status", msg);

					free(msg);
				}
			}
		}
	}

	return rtn;
}


