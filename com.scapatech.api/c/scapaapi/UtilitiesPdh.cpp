#include "scapaapi.hpp"
#include <pdhmsg.h>

#pragma comment(lib, "pdh.lib")

#define AGENT_NAME "WINPERF"

char* getPdhErrMsg(PDH_STATUS lastError)
{
	char* msg = NULL;

	if (lastError != ERROR_SUCCESS)
	{
		LPTSTR lpMsgBuf;
		size_t sysErrMsgLen = 0;
		DWORD_PTR pArgs[] = { (DWORD_PTR)"<collectionname>" };
		DWORD dwErrorCode = PDH_PLA_ERROR_ALREADY_EXISTS;

		if (pdhLibrary != NULL && (sysErrMsgLen = FormatMessage(FORMAT_MESSAGE_FROM_HMODULE | FORMAT_MESSAGE_ALLOCATE_BUFFER | /*FORMAT_MESSAGE_IGNORE_INSERTS |*/ FORMAT_MESSAGE_ARGUMENT_ARRAY, pdhLibrary, lastError, 0, (LPTSTR)&lpMsgBuf, 0, (va_list*)pArgs)) > 0)
		{
			size_t len = 0;

			msg = (char*)realloc(msg, sizeof(char) * (sysErrMsgLen + 1));

			memcpy(msg, lpMsgBuf, sizeof(char) * sysErrMsgLen);
			memset(msg + (sizeof(char) * sysErrMsgLen), 0, sizeof(char));
		}
		else
		{
			msg = (char*)realloc(msg, sizeof(char) * 64);
			sprintf(msg, "Pdh_Error: 0x%x - No error message available\0", lastError);
		}

		LocalFree(lpMsgBuf);
	}
	else
	{
		msg = (char*)realloc(msg, sizeof(char) * 48);
		sprintf(msg, "Pdh_Error: 0x%x - Success???\0", lastError);
	}

	return msg;
}

/**
 * As we add counters to the query we build a list of unique, non-instance-specific, counter names and assign a unique integer id to each.
 *
 * This function accepts a candidate counter name and either finds it in the list, or adds it to the list.
 * In either case it returns the integer id of the counter, which is simply its index in the list.
 *
 * Pointers to the list, and to it's size are passed in so we can modify (expand) the list as necessary.
 */
int getUniqueCounterId(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* path, char*** paths, int* pathsCount, DWORD** types)
{
	int id = -1;
	PDH_STATUS status;
	char* pdhErrMsg = NULL;
	DWORD bufsize = 0;
	PDH_COUNTER_PATH_ELEMENTS *pathElements = NULL;
	void *pBuf = NULL;

	// We parse the counter path so we can isolate just the Object and Counter elements, and ignore the Host and Instance elements
	if ((status = PdhParseCounterPath(path, NULL, &bufsize, NULL)) == PDH_MORE_DATA)
	{
		pathElements = (PDH_COUNTER_PATH_ELEMENTS*)(pBuf = realloc(pBuf, bufsize));
		if ((status = PdhParseCounterPath(path, pathElements, &bufsize, NULL)) == ERROR_SUCCESS)
		{
			BOOL found = FALSE;
			int objectLen = strlen(pathElements->szObjectName);
			int counterLen = strlen(pathElements->szCounterName);
			int len = 0;
			char* counterIdPath = (char*)malloc(sizeof(char) * (objectLen + counterLen + 4));
			
			// Construct our candidate unique counter name from just the Object and Counter elements of the specified path
			memset(counterIdPath, '\\', sizeof(char));
			len++;
			memcpy(counterIdPath + (sizeof(char) * len), pathElements->szObjectName, objectLen * sizeof(char));
			len += objectLen;
			memset(counterIdPath + (sizeof(char) * len), '\\', sizeof(char));
			len++;
			memcpy(counterIdPath + (sizeof(char) * len), pathElements->szCounterName, counterLen * sizeof(char));
			len += counterLen;
			memset(counterIdPath + (sizeof(char) * len), NULL, sizeof(char));

			id = 0;

			// See if the counter is already in our list
			while (!found && id < *pathsCount)
				if (!(found = (strcmp(counterIdPath, (*paths)[id]) == 0)))
					id++;

			if (found)
				free(counterIdPath);
			else
			{
				// If the counter name is not found, we add it to our list

				*pathsCount = id + 1;
				*paths = (char**)realloc(*paths, sizeof(char*) * (*pathsCount));	// Extend our list size by one (add a new char* slot)
				(*paths)[id] = counterIdPath;										// Set the slot to point to the unique counter name we created earlier

				*types = (DWORD*)realloc(*types, (sizeof(DWORD) * (*pathsCount)));	// Extend our types list size by one (add a new DWORD slot) 
				(*types)[id] = 0;													// Initialise the type to 0

				logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Registered unique Counter:[%s] - ID:[%d]", (*paths)[id], id);
			}
		}
		else
			logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhParseCounterPath#2(%s) failed - %s", path, pdhErrMsg = getPdhErrMsg(status));
	}
	else
		logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhParseCounterPath#1(%s) %s - %s", path, status == ERROR_SUCCESS ? "returned unexpected 'success'" : "failed", pdhErrMsg = getPdhErrMsg(status));

	free(pBuf);
	free(pdhErrMsg);

	return id;
}

/**
 * As we add counters to the query we build a list of unique host names and assign a unique integer id to each.
 *
 * This function accepts a candidate host name and either finds it in the list, or adds it to the list.
 * In either case it returns the integer id of the host, which is simply its index in the list.
 *
 * Pointers to the list, and to it's size are passed in so we can modify (expand) the list as necessary. 
 */
int getHostId(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* host, char*** hosts, int* hostsCount)
{
	int id = 0;
	BOOL found = FALSE;

	// Strip any backslashes
	while (host[0] == '\\')
		host += sizeof(char);

	// See if the host is already in our list
	while (!found && id < *hostsCount)
		if (!(found = (_stricmp(host, (*hosts)[id]) == 0)))	// Case-insensitive comparison
			id++;

	if (!found)	// If the host name is not found, we add it to our list
	{	
		int hostLen = strlen(host);

		// Allocate memory for our new host
		*hostsCount = id + 1;
		*hosts = (char**)realloc(*hosts, sizeof(char*) * (*hostsCount));	// Extend our list size by one (add a new slot)
		(*hosts)[id] = (char*)malloc(sizeof(char) * (hostLen + 1));			// Allocate memory for the slot itself

		// Copy the host name into its slot
		for (int i = 0; i < hostLen; i++)
			(*hosts)[id][i] = toupper(host[i]); // Host names are not case-sensitive - We'll choose to register ours in uppercase (to avoid having both 'BADGER' and 'badger' in the list)
		(*hosts)[id][hostLen] = NULL;

		logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Registered unique Host:[%s] - ID:[%d]", (*hosts)[id], id);
	}

	return id;
}

/*
 * As we sample counters we build a list of unique instance names. Each is either the instance-name, or parent-instance/instance-name.
 *
 * This function accepts a candidate instance name and either finds it in the list, or adds it to the list.
 * In either case it returns the integer id of the instance, which is simply its index in the list.
 * 
 * For each unique instance, an associated count is also maintained. These counts become the instance-indices in the sample-report.
 * The counts for all instances are reset (to -1) before sampling each counter that we added to the query. This is because the said
 * counter may include an instance-name wildcard and the resultant array of value items may include values for multiple, indexed, instances,
 * e.g. values for 'explorer', and 'explorer#1' and 'explorer#2'. We have to keep track of those instance indexes ourselves, and these
 * counts are our way of doing that.
 *
 * The instance-list itself is contained by the PdhQuery object (since it is used and re-used over multiple sample calls).
 */
int getInstanceId(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* instance, PdhQuery* query, BOOL* found)
{
	int id = 0;
	*found = FALSE;

	// See if the instance is already in our list
	while (!(*found) && id < query->instancesCount)
		if (!(*found = (strcmp(instance, (query->instances)[id]) == 0)))
			id++;

	if (*found)
	{// If the instance is found we just increment its associated count

		(query->instanceCounts[id])++;

		logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Found unique Instance:[%s] - ID:[%d] - Count:[%d]", query->instances[id], id, query->instanceCounts[id]);
	}
	else
	{// If the instance is not found, we add it to our list

		int instanceLen = strlen(instance);

		// Allocate memory for our new instance, and its associated count
		query->instancesCount = id + 1;
		query->instances = (char**)realloc(query->instances, sizeof(char*) * query->instancesCount);	// Extend our list size by one (add a new slot)
		query->instanceCounts = (int*)realloc(query->instanceCounts, (sizeof(int) * query->instancesCount));
		query->instances[id] = (char*)malloc(sizeof(char) * (instanceLen + 1));			// Allocate memory for the slot itself

		// Copy the instance into its slot
		memcpy(query->instances[id], instance, instanceLen * sizeof(char));
		memset(query->instances[id] + (sizeof(char) * instanceLen), NULL, sizeof(char));

		// Initialise its associated count
		query->instanceCounts[id] = 0;

		logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Registered unique Instance:[%s] - ID:[%d] - Count:[%d]", query->instances[id], id, query->instanceCounts[id]);
	}

	return id;
}

/**
 * Adds a new counter-path to the query, thus creating a new Counter object which is added to our cache.
 */
int addCounter(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, PdhQuery* query, int hostId, char** uniqueHosts, char* counterPath, char*** uniqueCounters, int* uniqueCountersCount, DWORD** uniqueCounterTypes)
{
	int rtn = FAILURE;
	PDH_STATUS status;
	char* pdhErrMsg = NULL;
	int oldCount = *uniqueCountersCount;
	int counterId = getUniqueCounterId(client, errId, errMsgLen, methodDesc, counterPath, uniqueCounters, uniqueCountersCount, uniqueCounterTypes); // Returns a unique id for a (unique) path based on just the counter's Object and Counter elements (i.e. ignoring its Host and Instance elements).
	
	if (counterId >= 0)
	{
		BOOL newUniqueCounter = oldCount < *uniqueCountersCount;
		HCOUNTER counter;
		char* counterIdString = (char*)malloc(sizeof(char) * 24);	// A very short unique id string for the counter composed of it's unique host-id, unique counter-id, and instance-index, e.g. '0\0\0' or '3\12\4'.

		if (hostId == 0)
			sprintf(counterIdString, "%d\0", counterId);	// We can shorten the counter's unique id string even further because we don't really need to encode the host id if its zero. It will be inferred.
		else
			sprintf(counterIdString, "%d\\%d\0", hostId, counterId);

		if ((status = PdhAddCounter(query->query, counterPath, (DWORD_PTR)counterIdString, &counter)) == ERROR_SUCCESS)
		{
			// We have successfully added the counter-path to the pdh query, and thus created a new pdh HCOUNTER object

			// Cache the new created Counter object in our list
			(query->countersCount)++;
			query->queryCounters = (HCOUNTER*)realloc(query->queryCounters, sizeof(HCOUNTER) * query->countersCount);	// Expand the list by 1 (add a new empty slot).
			query->queryCounters[query->countersCount - 1] = counter;													// Cache our new HCOUNTER in the new slot

			// We now need to find out the Type, and Explanation-Text (description) of the newly added counter.

			rtn = SUCCESS;	// We won't treat it as fatal if we can't get the counter's type and description for some reason.
			
			if (newUniqueCounter)	// If its a new, unique, counter then we need to find its type.
			{
				PDH_COUNTER_INFO* counterInfo = NULL;
				void *infoBuf = NULL;
				DWORD infoBufsize = 0;

				// Get the Counter-Info
				if ((status = PdhGetCounterInfo(counter, FALSE, &infoBufsize, NULL)) == PDH_MORE_DATA)
				{
					counterInfo = (PDH_COUNTER_INFO*)(infoBuf = realloc(infoBuf, infoBufsize));
					if ((status = PdhGetCounterInfo(counter, FALSE, &infoBufsize, counterInfo)) == ERROR_SUCCESS)
					{
						// Store the counter-type in our list of types.
						(*uniqueCounterTypes)[counterId] = counterInfo->dwType;

						if ((PERF_TYPE_TEXT & counterInfo->dwType) == PERF_TYPE_TEXT)
							logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Counter:[%s] is of type text, which is not yet supported.", counterPath);
					}
					else
						logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Cannot get counter type - PdhGetCounterInfo#2(%s) failed - %s", counterPath, pdhErrMsg = getPdhErrMsg(status));
				}
				else
					logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Cannot get counter type - PdhGetCounterInfo#1(%s) %s - %s", counterPath, status == ERROR_SUCCESS ? "returned unexpected 'success'" : "failed", pdhErrMsg = getPdhErrMsg(status));

				free(infoBuf);
			}

			if (strlen(counterPath) > 1 && counterPath[0] == '\\' && counterPath[1] == '\\') // Host already specified in counter-path
				logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "Successfully added Counter#%d:[%s] - ID:[%s] - Type:[%lu]", query->countersCount, counterPath, counterIdString, (*uniqueCounterTypes)[counterId]);
			else
				logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "Successfully added Counter#%d:[\\\\%s%s] - ID:[%s] - Type:[%lu]", query->countersCount, uniqueHosts[hostId], counterPath, counterIdString, (*uniqueCounterTypes)[counterId]);
		}
		else
		{
			logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhAddCounter(%s) failed - %s", counterPath, pdhErrMsg = getPdhErrMsg(status));
			free(counterIdString);
		}
	}
	else
		logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Counter:[%s] - Failed to generate unique counter id", counterPath);

	free(pdhErrMsg);

	return rtn;
}

/*
 * Creates a new PDH_HQUERY (by calling PdhOpenQuery), validates and adds all the user-specified counters to it,
 * and sends a query registeration report to the TestController that provides short ids for all the counters.
 *
 * Wildcards in the counter-name are resolved before being added, but wildcards in the instance-name are not.
 * Instances are treated separately and more dynamically when actually sampling the data. 
 * 
 * A report of unique host names and unique, non-instance-specfic, counter paths is generated as
 * we add counters to the query. The report assigns a unique integer id to each unique host and unique counter
 * and combines these into a short string that is associated with each non-instance-specific counter-path
 * added to the query. The report is sent to the TestController which effectively registers this Pdh Query with the
 * TestController, allowing it to associate the integer ids with the counters. We can these use these short id
 * strings when reporting sampled data values.
 */
int createPdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* host, char* counters, PdhQuery* query)
{
	int rtn = FAILURE;

	if (counters && strcmp(counters, ""))
	{
		PDH_STATUS status;
		char* pdhErrMsg = NULL;

		if ((status = PdhOpenQuery(NULL, NULL, &query->query)) == ERROR_SUCCESS)
		{
			int count = 0;
			char** countersArray = splitString(counters, ",", TRUE, &count);
			DWORD counterPathLen = 0;
			DWORD hostLen = host ? strlen(host) : 0;
			void *pBuf = NULL;
			DWORD bufsize = 0;
			PDH_COUNTER_PATH_ELEMENTS *pathElements = NULL;
			PZZSTR expandedPathsList = NULL;
			char* counterPath = NULL;	// Buffer used to store the modified counter path, i.e. after we've prepended the specified host (if any) - Free this at the end. 
			char* repairedPath = NULL;	// Buffer used to store the repaired counter path, i.e. after it's had a backslash prepended to it (it it didnt' already have one) - Free this at the end.
			char* pCounterPath = NULL;	// Pointer to either the modified counter path, or the repaired counter path, or the original counter path (if no modification or repair takes place) - Do NOT free this.		

			// For dealing with expansion of wildcards in counter paths.
			BOOL finishedExpansionList = FALSE;
			int listPos = 0;
			int listIndex = 0;
			PZZSTR cursor = NULL;

			// A hash of unique, instance-independent, counter paths 
			char** uniqueCounters = NULL;
			int uniqueCountersCount = 0;

			// A hash of types for the hash of unique counter paths
			DWORD* uniqueCounterTypes = NULL;

			// A hash of descriptions for the hash of unique counter paths
			//char** uniqueCounterDescs = NULL;

			// A hash of unique host names
			char** uniqueHosts = NULL;
			int uniqueHostsCount = 0;

			int hostId;

			query->countersCount = 0;
			query->samplesCount = 0;

			if (hostLen)
			{
				if (!isLocalHost(client, methodDesc, host))
				{
					logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "A non-local, general perfmon data-source host (%s) is specified. This host will be used with any counter paths that don't specify their own host", host);

					hostId = getHostId(client, errId, errMsgLen, methodDesc, host, &uniqueHosts, &uniqueHostsCount);	// Register the user-specified host, if there is one
				}
				else
					logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "The general perfmon data-source host specified (%s) is localhost. Localhost (%s) will be inferred for any counter paths that don't specify their own host", host, logger->GetHostName());
			}
			else
				logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "No general perfmon data-source host is specified. Localhost (%s) will be inferred for any counter paths that don't specify their own host", logger->GetHostName());

			// Cycle through the user-specified counters 
			for (int i = 0; i < count; i++)
			{
				pCounterPath = countersArray[i];	// pCounterPath starts off pointing to the original, user-specified counter path

				if ((counterPathLen = strlen(pCounterPath)))	// Check it's not empty
				{
					logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Processing user-specified Counter:[%s]", pCounterPath);

					// We may have to do 1 or 2 little tweaks to the user-specified counter-path string, to get it to work...

					if (pCounterPath[0] != '\\')	// If the counter path doesn't start with a backslash, we'll repair it by prepending one.
					{
						repairedPath = (char*)realloc(repairedPath, (sizeof(char) * (counterPathLen + 2)));
						sprintf(repairedPath, "\\\0");
						memcpy(repairedPath + (sizeof(char)), pCounterPath, counterPathLen);
						counterPathLen += sizeof(char);
						memset(repairedPath + (sizeof(char) * counterPathLen), 0, sizeof(char));

						pCounterPath = repairedPath;	// pCounterPath is changed to point to the repaired path
					}

					if (counterPathLen > 1 && pCounterPath[0] == '\\' && pCounterPath[1] == '\\')
					{
						char* end = strstr(pCounterPath + 2, "\\");
						
						if (end)
						{
							int len = end - pCounterPath - 2;
							char* machineName = (char*)malloc(len + 1);
							memcpy(machineName, pCounterPath + 2, len);
							memset(machineName + len, 0, 1);

							if (_stricmp(machineName, logger->GetHostName()) && isLocalHost(client, methodDesc, machineName))	// If a machine is specified in the counter path, and it resolves to localhost, we'll remove the machine name from the path.
							{
								logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Machine specified in counter-path is localhost (%s) - It will be cut from the path - Counter:[%s]", logger->GetHostName(), pCounterPath);

								len = counterPathLen - (len + 2);
								memcpy(pCounterPath, end, len);
								memset(pCounterPath + len, 0, 1);
							}

							free(machineName);
						}
					}
					else if (hostLen && !isLocalHost(client, methodDesc, host))	// If a general, non-local host is specified we prepend it to any paths that don't already have their own host specified
					{
						counterPath = (char*)realloc(counterPath, (sizeof(char) * (hostLen + counterPathLen + 4)));

						sprintf(counterPath, "\\\\\0");
						memcpy(counterPath + (sizeof(char) * 2), host, hostLen);
						memcpy(counterPath + (sizeof(char) * (2 + hostLen)), pCounterPath, counterPathLen + sizeof(char));
						counterPathLen += (hostLen + 2);
						memset(counterPath + (sizeof(char) * counterPathLen), NULL, sizeof(char));

						pCounterPath = counterPath;	// pCounterPath is changed to point to the modified path, i.e. with a hostname prepended.

						logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Prepended user-specified host - Counter:[%s]", pCounterPath);
					}


					// Use PdhParseCounterPath to validate the counter path (Note: called twice to handle dynamic memory allocation - as with many Pdh functions) 
					bufsize = 0;
					if ((status = PdhParseCounterPath(pCounterPath, NULL, &bufsize, NULL)) == PDH_MORE_DATA)
					{
						pathElements = (PDH_COUNTER_PATH_ELEMENTS*)(pBuf = realloc(pBuf, bufsize));
						if ((status = PdhParseCounterPath(pCounterPath, pathElements, &bufsize, NULL)) == ERROR_SUCCESS)
						{
							BOOL valid = TRUE;
							int instanceLen = 0;
							char* instance = (char*)malloc(sizeof(char));
							memset(instance, NULL, sizeof(char));

							if (pathElements->szInstanceName && strcmp(pathElements->szInstanceName, ""))
							{
								int instanceNameLen = strlen(pathElements->szInstanceName);
								BOOL wildcard = strstr(pathElements->szInstanceName, "*") != NULL;

								if (pathElements->szParentInstance && strcmp(pathElements->szParentInstance, ""))
								{
									if (wildcard || strstr(pathElements->szParentInstance, "*"))
									{
										valid = FALSE;
									}
									else
									{
										int parentInstanceLen = strlen(pathElements->szParentInstance);

										instance = (char*)realloc(instance, sizeof(char) * (instanceNameLen + parentInstanceLen + 2));
										memcpy(instance, pathElements->szParentInstance, parentInstanceLen * sizeof(char));
										instanceLen += parentInstanceLen;
										memset(instance + (instanceLen * sizeof(char)), '/', sizeof(char));
										instanceLen += 1;
										memcpy(instance + (instanceLen * sizeof(char)), pathElements->szInstanceName, instanceNameLen);
										instanceLen += instanceNameLen;
										memset(instance + (instanceLen * sizeof(char)), NULL, sizeof(char));
									}
								}
								else
								{
									instance = (char*)realloc(instance, sizeof(char) * (instanceNameLen + 1));
									memcpy(instance, pathElements->szInstanceName, instanceNameLen);
									instanceLen += instanceNameLen;
									memset(instance + (instanceLen * sizeof(char)), NULL, sizeof(char));
								}

								if (valid && pathElements->dwInstanceIndex > 0)
								{
									if (!wildcard)
									{
										instance = (char*)realloc(instance, sizeof(char) * (instanceLen + 16));
										sprintf(instance + (sizeof(char) * instanceLen), "#%d\0", pathElements->dwInstanceIndex);
										instanceLen += strlen(instance + (sizeof(char)));
									}
									else
										valid = FALSE;
								}
							}

							if (!valid)
								logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Counter:[%s] cannot be added - Within the instance element, only the instance-name can contain a wildcard character, and only then when no parent-instance or instance-index is specified.", pCounterPath);
							else
							{
								logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "PdhParseCounterPath(%s) - Machine:[%s], Object:[%s], Instance:[%s], Counter:[%s]", pCounterPath, pathElements->szMachineName, pathElements->szObjectName, instance, pathElements->szCounterName);

								if (strcmp(pathElements->szCounterName, "*"))
								{
									if (strlen(pathElements->szCounterName) > 1 && strstr(pathElements->szCounterName, "*"))
									{
										// Partial wildcard matching in counter-name is not supported by Pdh - we could implement it ourselves, but haven't done so yet.
										logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Counter:[%s] cannot be added - Partial wildcard matching in counter-name is not currently supported - Counter-name must be either fully specific, or consist of a single wildcard character (*).", pCounterPath);
									}
									else
									{
										// No wildcards in the counter-name, so just add the counter, as is.

										hostId = getHostId(client, errId, errMsgLen, methodDesc, pathElements->szMachineName, &uniqueHosts, &uniqueHostsCount);	// Register the host associated with the current path

										addCounter(client, errId, errMsgLen, methodDesc, query, hostId, uniqueHosts, pCounterPath, &uniqueCounters, &uniqueCountersCount, &uniqueCounterTypes);
									}
								}
								else
								{
									// The counter-name consists of a single wildcard character (*), so use PdhExpandWildCardPath to resolve it into a list of counter names (Note: we don't resolve any instance wildcards here - instances generally are handled more dynamically, when sampling the data).
									bufsize = 0;
									if ((status = PdhExpandWildCardPath(NULL, pCounterPath, expandedPathsList, &bufsize, PDH_NOEXPANDINSTANCES)) == PDH_MORE_DATA)
									{
										if ((expandedPathsList = (PZZSTR)malloc(bufsize)))
										{
											if ((status = PdhExpandWildCardPath(NULL, pCounterPath, expandedPathsList, &bufsize, PDH_NOEXPANDINSTANCES)) == ERROR_SUCCESS)
											{
												finishedExpansionList = FALSE;
												listPos = 0;
												listIndex = 0;

												hostId = getHostId(client, errId, errMsgLen, methodDesc, pathElements->szMachineName, &uniqueHosts, &uniqueHostsCount);	// Register the host associated with the current path

												// Cycle through the list of counter paths obtained by expanding wildcards in the counter element. 
												while (!finishedExpansionList)
												{
													cursor = expandedPathsList + (sizeof(char) * listPos);
													bufsize = strlen(cursor);

													if (!(finishedExpansionList = bufsize == 0))
													{
														logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Counter:[%s] - Wildcard-Expansion[%d]:[%s]", pCounterPath, listIndex, cursor);

														addCounter(client, errId, errMsgLen, methodDesc, query, hostId, uniqueHosts, cursor, &uniqueCounters, &uniqueCountersCount, &uniqueCounterTypes);

														listPos += (bufsize + 1) * sizeof(char);
														listIndex++;
													}
												}
											}
											else
												logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhExpandWildCardPath#2(%s) failed - %s", pCounterPath, pdhErrMsg = getPdhErrMsg(status));

											free(expandedPathsList);
											expandedPathsList = NULL;
										}
									}
									else
										logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhExpandWildCardPath#1(%s) %s - %s", pCounterPath, status == ERROR_SUCCESS ? "returned unexpected 'success'" : "failed", pdhErrMsg = getPdhErrMsg(status));
								}
							}

							free(instance);
						}
						else
							logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhParseCounterPath#2(%s) failed - %s", pCounterPath, pdhErrMsg = getPdhErrMsg(status));
					}
					else
						logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhParseCounterPath#1(%s) %s - %s", pCounterPath, status == ERROR_SUCCESS ? "returned unexpected 'success'" : "failed", pdhErrMsg = getPdhErrMsg(status));
				}
				else
					logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Empty counter path found in list");
			}

			if (query->countersCount)
			{
				// We have successfully added at least some of the user's specified counters to the query and kept track of all unique hosts and unique, non-instance-specific, counters
				// along with their types and descriptions, as we went. We now need to assemble that information into a report string that we then send back through the engine to the TestController.
				// The report string effectively 'registers' this query's host and counters with a corresponding object in the TestController's STPPDB, allowing us to use the host and counter ids
				// generated here, instead of their actual strings, when sampling data and sending it back to the TestController. The corresponding object in the TestController's STPPDB is tasked with
				// converting the (agent) ids generated here into corresponding (database) ids in the STPPDB.

				char* report = NULL;
				int reportLen = 0;
				int len = 0;

				// We can register unique hosts and unique counters in the same report, even though they are composed of different numbers of elements - host is '<name> <id>', and counter is '<name> <type> <id>'

				// Add the unique hosts - Each host is registered as '<name> <id>'
				for (int i = 0; i < uniqueHostsCount; i++)
				{
					char* hexHost = bytesToHex(uniqueHosts[i], strlen(uniqueHosts[i]));
					
					len = strlen(hexHost);

					report = (char*)realloc(report, (sizeof(char) * (reportLen + len + 8)));

					if (reportLen > 0)
					{
						memset(report + (sizeof(char) * reportLen), ';', sizeof(char));
						reportLen++;
					}
					memcpy(report + (sizeof(char) * reportLen), hexHost, len);
					reportLen += len;

					sprintf(report + (sizeof(char) * reportLen), " %d\0", i);

					reportLen += strlen(report + (reportLen * sizeof(char)));

					free(hexHost);
				}

				// Add the unique counters - Each counter is registered as '<name> <type> <id>'
				for (int i = 0; i < uniqueCountersCount; i++)
				{
					char* hexCounter = bytesToHex(uniqueCounters[i], strlen(uniqueCounters[i]));

					len = strlen(hexCounter);

					report = (char*)realloc(report, (sizeof(char) * (reportLen + len + 24)));

					if (reportLen > 0)
					{
						memset(report + (sizeof(char) * reportLen), ';', sizeof(char));
						reportLen++;
					}

					memcpy(report + (sizeof(char) * reportLen), hexCounter, len);
					reportLen += len;

					sprintf(report + (sizeof(char) * reportLen), " %lu %d\0", uniqueCounterTypes[i], i);

					reportLen += strlen(report + (reportLen * sizeof(char)));

					free(hexCounter);
				}

				if (engineUtilsLoaded && client != NULL && client->scapaEngineHandle != NULL)
				{
					SE_TraceStats(client->scapaEngineHandle, report, 0, AGENT_NAME, -1, -1);

					logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, methodDesc, "Created Perfmon-Query and added %d counter%s", query->countersCount, (query->countersCount > 1 ? "s" : ""));
					logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Registered Perfmon-Query counters with TestController - Agent:[%s] - Counters:[%s]", AGENT_NAME, report);

					rtn = SUCCESS;
				}
				else
					rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, methodDesc, "Cannot register Perfmon-Query - Scapa engineutils library is not loaded.");

				free(report);
			}
			else
				rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, methodDesc, "None of the specified counters could be added to the Pdh query - Counters:[%s]", counters);

			free(pBuf);
			free(counterPath);
			free(repairedPath);

			for (int i = 0; i < count; i++)
				free(countersArray[i]);
			free(countersArray);

			for (int i = 0; i < uniqueHostsCount; i++)
				free(uniqueHosts[i]);
			free(uniqueHosts);

			for (int i = 0; i < uniqueCountersCount; i++)
			{
				free(uniqueCounters[i]);
				//free(uniqueCounterDescs[i]);
			}
			free(uniqueCounters);
			//free(uniqueCounterDescs);
			free(uniqueCounterTypes);

			if (rtn != SUCCESS)
				PdhCloseQuery(query->query);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, methodDesc, "PdhOpenQuery failed - %s", pdhErrMsg = getPdhErrMsg(status));

		free(pdhErrMsg);
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "No counters specified - Counters:[%s]", counters);

	return rtn;
}

void sampleCounter(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, PdhQuery* query, char** sampleReport, int* sampleReportLen, char** instanceReport, int* instanceReportLen, char* machineName, char* objectName, char* instance, char* counterName, DWORD counterType, char* counterId, int instanceIndex, double value, int samplesCount)
{
	char valStr[64];
	DWORD bufsize = strlen(counterId) + 32;
	int instanceCount = 0;

	*sampleReport = (char*)realloc(*sampleReport, (sizeof(char) * ((*sampleReportLen) + bufsize)));

	if (*sampleReportLen > 0)
	{
		sprintf((*sampleReport) + (sizeof(char) * (*sampleReportLen)), ";\0");
		(*sampleReportLen)++;
	}

	memcpy((*sampleReport) + (sizeof(char) * (*sampleReportLen)), counterId, bufsize = strlen(counterId));	// A unique, non-instance-specific, counter-id string is stored in the counter-info's user-data property when the counter is added to the query.
	(*sampleReportLen) += bufsize;

	if (instance && strcmp(instance, ""))
	{
		int instanceLen = strlen(instance);
		BOOL instanceFound = FALSE;
		int instanceId = getInstanceId(client, errId, errMsgLen, methodDesc, instance, query, &instanceFound);
		instanceCount = instanceIndex < 0 ? query->instanceCounts[instanceId] : instanceIndex;

		if (!instanceFound)
		{
			char* hexInstance = bytesToHex(instance, instanceLen);

			instanceLen = strlen(hexInstance);

			// We've encountered a new instance, so add it to our instance-report
			*instanceReport = (char*)realloc(*instanceReport, (sizeof(char) * ((*instanceReportLen) + instanceLen + 16)));
			if ((*instanceReportLen) > 0)
			{
				sprintf((*instanceReport) + (sizeof(char) * (*instanceReportLen)), ";\0");
				(*instanceReportLen)++;
			}

			memcpy((*instanceReport) + (sizeof(char) * (*instanceReportLen)), hexInstance, instanceLen);
			(*instanceReportLen) += instanceLen;

			sprintf((*instanceReport) + (sizeof(char) * (*instanceReportLen)), " %d\0", instanceId);
			(*instanceReportLen) += strlen((*instanceReport) + (sizeof(char) * (*instanceReportLen)));

			free(hexInstance);
		}

		memset((*sampleReport) + (sizeof(char) * (*sampleReportLen)), '(', 1);
		(*sampleReportLen)++;

		sprintf((*sampleReport) + (sizeof(char) * (*sampleReportLen)), "%d\0", instanceId);	// Instance
		(*sampleReportLen) += strlen((*sampleReport) + (sizeof(char) * (*sampleReportLen)));

		if (instanceCount > 0)
		{
			sprintf((*sampleReport) + (sizeof(char) * (*sampleReportLen)), "#%d\0", instanceCount);
			(*sampleReportLen) += strlen((*sampleReport) + (sizeof(char) * (*sampleReportLen)));
		}

		memset((*sampleReport) + (sizeof(char) * (*sampleReportLen)), ')', 1);
		(*sampleReportLen)++;
	}

	/*
	if ((PERF_TYPE_NUMBER & counterType) == PERF_TYPE_NUMBER && (PERF_NUMBER_DECIMAL & counterType) == PERF_NUMBER_DECIMAL)
	{
		displayInteger = TRUE;
		logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Sampled Counter:[%s] - Number-Type:[PERF_NUMBER_DECIMAL] - display as integer", counter);
	}
	else if ((PERF_TYPE_COUNTER & counterType) == PERF_TYPE_COUNTER && (PERF_COUNTER_VALUE & counterType) == PERF_COUNTER_VALUE)
	{
		displayInteger = TRUE;
		logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "Sampled Counter:[%s] - Counter-Type:[PERF_COUNTER_VALUE] - display as integer", counter);
	}
	*/

	//if (displayInteger)
	if (value == (double)(long long)value)	// Not sure how reliable the counterType is in terms of choosing between integer and floating point. Instead we'll only treat values as integer if everything to right of the decimal point is 0 (e.g. 23.000000).
		sprintf(valStr, "%lld\0", (long long)value);	// Report value as integer
	else
		sprintf(valStr, "%f\0", value);			// Report value as floating-point

	sprintf((*sampleReport) + (sizeof(char) * (*sampleReportLen)), " %s\0", valStr);
	*sampleReportLen += strlen((*sampleReport) + (sizeof(char) * (*sampleReportLen)));

	if (logger->doLog(client, LOG_VERBOSE, 0))
	{
		DWORD hostLen = strlen(machineName);
		DWORD objectLen = strlen(objectName);
		DWORD instanceLen = instance ? strlen(instance) : 0;
		DWORD counterLen = strlen(counterName);
		DWORD len = hostLen + objectLen + instanceLen + counterLen + 4;
		char suffix[8];

		char* counterInstanceFullPath = (char*)malloc(len + 16);

		memset(suffix, NULL, sizeof(char));
		if ((PERF_DISPLAY_PERCENT & counterType) == PERF_DISPLAY_PERCENT)
			sprintf(suffix, "%%\0");
		else if ((PERF_DISPLAY_PER_SEC & counterType) == PERF_DISPLAY_PER_SEC)
			sprintf(suffix, "/sec\0");
		else if ((PERF_DISPLAY_SECONDS & counterType) == PERF_DISPLAY_SECONDS)
			sprintf(suffix, " secs\0");

		// Create the instance-specific counter path, just for logging purposes
		len = 0;
		memcpy(counterInstanceFullPath + len, machineName, hostLen);
		len += hostLen;
		memset(counterInstanceFullPath + len, '\\', 1);
		len++;
		memcpy(counterInstanceFullPath + len, objectName, objectLen);
		len += objectLen;

		if (instance && instanceLen)
		{
			memset(counterInstanceFullPath + len, '(', 1);
			len++;
			memcpy(counterInstanceFullPath + len, instance, instanceLen);
			len += instanceLen;
			if (instanceCount > 0)
			{
				sprintf(counterInstanceFullPath + len, "#%d\0", instanceCount);
				len += strlen(counterInstanceFullPath + len);
			}
			memset(counterInstanceFullPath + len, ')', 1);
			len++;
		}
		memset(counterInstanceFullPath + len, '\\', 1);
		len++;
		memcpy(counterInstanceFullPath + len, counterName, counterLen);
		len += counterLen;
		memset(counterInstanceFullPath + len, 0, 1);

		logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "Sampled Counter#%d:[%s] - ID:[%s] - Type:[%lu] - Value:[%s%s]", samplesCount, counterInstanceFullPath, counterId, counterType, valStr, suffix);

		free(counterInstanceFullPath);
	}
}

int samplePdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, PdhQuery* query)
{
	int rtn = FAILURE;
	PDH_STATUS status;
	char* pdhErrMsg = NULL;

	if (query->query != NULL && query->queryCounters != NULL && query->countersCount > 0)
	{
		char* iMethodDesc = (char*)malloc(sizeof(char) * (strlen(methodDesc) + 24));

		DWORD period = query->samplesCount > 0 ? GetTickCount() - query->lastSample : 0;

		sprintf(iMethodDesc, "%s#%d\0", methodDesc, query->samplesCount+1);

		if ((status = PdhCollectQueryData(query->query)) == ERROR_SUCCESS)
		{
			logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, iMethodDesc, "Time since last sample: %lu ms%s", period, query->samplesCount ? "" : " (this is the first sample).");

			if (query->samplesCount)
			{
				if (period > 0)
				{
					HCOUNTER counter;							// Re-usable handle for each counter object we process, i.e. those we managed to successfully add to the query.
					PDH_COUNTER_INFO* counterInfo = NULL;
					DWORD counterType;

					PDH_FMT_COUNTERVALUE_ITEM *values = NULL;	// Array of PDH_FMT_COUNTERVALUE_ITEM structures (for when there is a wildcard in the instance-name)
					DWORD valuesCount = 0;						// Number of items in the PDH_FMT_COUNTERVALUE_ITEM array

					PDH_FMT_COUNTERVALUE value;					// A single PDH_FMT_COUNTERVALUE structure (for when there is no wildcard in the instance-name)

					int countersSampled = 0;

					char* sampleReport = NULL;					// The sample-report is a list of counter identifiers with their associated sampled data values. This is the sampled perfmon data essentially.
					int sampleReportLen = 0;

					char* instanceReport = NULL;				// The instance-report is a list of unique instances with their associated integer ids. Allows any newly encountered instances to be given an id and registered with the TestController (before the sample-report is sent).
					int instanceReportLen = 0;

					void *buf = NULL;	// General re-usable buffer
					DWORD bufsize = 0;

					for (int i = 0; i < query->countersCount; i++)
					{
						// Reset the instance counts
						for (int j = 0; j < query->instancesCount; j++)
							query->instanceCounts[j] = -1;

						if ((counter = query->queryCounters[i]) != NULL)
						{
							bufsize = 0;

							// Validate the counter and extract its elements.
							if ((status = PdhGetCounterInfo(counter, FALSE, &bufsize, NULL)) == PDH_MORE_DATA)
							{
								counterInfo = (PDH_COUNTER_INFO*)(buf = realloc(buf, bufsize));
								if ((status = PdhGetCounterInfo(counter, FALSE, &bufsize, counterInfo)) == ERROR_SUCCESS)
								{
									logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, iMethodDesc, "Processing Counter:[%s] - ID:[%s]", counterInfo->szFullPath, (char*)counterInfo->dwUserData);

									if (counterInfo->CStatus == PDH_CSTATUS_VALID_DATA || counterInfo->CStatus == PDH_CSTATUS_NEW_DATA)
									{
										counterType = counterInfo->dwType;

										if ((PERF_TYPE_TEXT & counterType) == PERF_TYPE_TEXT)
											logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, iMethodDesc, "Counter:[%s] is of type text, which is not yet supported.", counterInfo->szFullPath);
										else
										{
											// We go one of two ways here depending on whether or not the instance-name contains a wildcard character (*).

											if (counterInfo->szInstanceName && strstr(counterInfo->szInstanceName, "*"))
											{
												// If the instance-name contains a wildcard character then we use PdhGetFormattedCounterArray to get an array of value items (corresponding to the expanded wildcard instances) and sample each of those.

												bufsize = 0;
												if ((status = PdhGetFormattedCounterArray(counter, PDH_FMT_DOUBLE | PDH_FMT_NOCAP100, &bufsize, &valuesCount, values)) == PDH_MORE_DATA)
												{
													if ((values = (PDH_FMT_COUNTERVALUE_ITEM *)malloc(bufsize)))
													{
														if ((status = PdhGetFormattedCounterArray(counter, PDH_FMT_DOUBLE | PDH_FMT_NOCAP100, &bufsize, &valuesCount, values)) == ERROR_SUCCESS)
														{
															if (valuesCount > 0)
															{
																for (DWORD j = 0; j < valuesCount; j++)
																{
																	// Note: the instance-index must be kept track of manually, it seems, (by keeping count of the number of instances with the same name) - we pass in -1 as the instance index to indicate this.
																	sampleCounter(client, errId, errMsgLen, iMethodDesc, query, &sampleReport, &sampleReportLen, &instanceReport, &instanceReportLen, counterInfo->szMachineName, counterInfo->szObjectName, (char*)values[j].szName, counterInfo->szCounterName, counterType, (char*)counterInfo->dwUserData, -1, values[j].FmtValue.doubleValue, ++countersSampled);
																}
															}
															else
																logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, iMethodDesc, "PdhGetFormattedCounterArray(%s) returned zero items", counterInfo->szFullPath);
														}
														else
															logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, iMethodDesc, "PdhGetFormattedCounterArray#2(%s) failed - %s", counterInfo->szFullPath, pdhErrMsg = getPdhErrMsg(status));
													}
												}
												else
													logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, iMethodDesc, "PdhGetFormattedCounterArray#1(%s) failed - %s", counterInfo->szFullPath, pdhErrMsg = getPdhErrMsg(status));

												if (values)
												{
													free(values);
													values = NULL;
												}
											}
											else
											{
												// If there's no wildcard in the instance-name then we use PdhGetFormattedCounterValue to get a single value and just sample that.

												if ((status = PdhGetFormattedCounterValue(counter, PDH_FMT_DOUBLE | PDH_FMT_NOCAP100, &counterType, &value)) == ERROR_SUCCESS)
												{
													char* instance = NULL;

													if (counterInfo->szInstanceName && strcmp(counterInfo->szInstanceName, ""))
													{
														// Construct the instance string from the instance-name and parent-instance.

														int len = 0;
														int instanceLen = strlen(counterInfo->szInstanceName);

														if (counterInfo->szParentInstance && strcmp(counterInfo->szParentInstance, ""))
														{
															instance = (char*)malloc(sizeof(char) * ((bufsize = strlen(counterInfo->szParentInstance)) + instanceLen + 2));
															memcpy(instance, counterInfo->szParentInstance, bufsize * sizeof(char));
															len += bufsize;
															memset(instance + (sizeof(char) * len), '/', sizeof(char));
															len++;
														}
														else
															instance = (char*)malloc(sizeof(char) * (instanceLen + 1));

														memcpy(instance + (sizeof(char) * len), counterInfo->szInstanceName, instanceLen * sizeof(char));
														len += instanceLen;
														memset(instance + (sizeof(char) * len), NULL, sizeof(char));
													}

													// Sample the counter, i.e. append it to the sampleReport.
													sampleCounter(client, errId, errMsgLen, iMethodDesc, query, &sampleReport, &sampleReportLen, &instanceReport, &instanceReportLen, counterInfo->szMachineName, counterInfo->szObjectName, instance, counterInfo->szCounterName, counterType, (char*)counterInfo->dwUserData, counterInfo->dwInstanceIndex, value.doubleValue, ++countersSampled);

													free(instance);
												}
												else
													logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, iMethodDesc, "PdhGetFormattedCounterValue(%s) failed - %s", counterInfo->szFullPath, pdhErrMsg = getPdhErrMsg(status));
											}
										}
									}
									else
										logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, iMethodDesc, "Counter(%s) - Invalid Counter Status - %s", counterInfo->szFullPath, pdhErrMsg = getPdhErrMsg(counterInfo->CStatus));
								}
							}
						}
					}

					if (countersSampled)
					{
						if (engineUtilsLoaded && client != NULL && client->scapaEngineHandle != NULL)
						{
							if (instanceReportLen > 0)
							{
								SE_TraceStats(client->scapaEngineHandle, instanceReport, -1, AGENT_NAME, -1, -1);
								logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, iMethodDesc, "Registered Perfmon-Query instances with TestController - Agent:[%s] - Instances:[%s]", AGENT_NAME, instanceReport);
							}

							SE_TraceStats(client->scapaEngineHandle, sampleReport, (int)period, AGENT_NAME, query->samplesCount, -1);
							logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, iMethodDesc, "Sampled %d counter%s over %d ms", countersSampled, countersSampled > 1 ? "s":"", (int)period);
							logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, iMethodDesc, "Sent sampled Perfmon data to TestController - Agent:[%s] - Period:[%d] - Sampled-Data:[%s]", AGENT_NAME, (int)period, sampleReport);

							rtn = SUCCESS;
						}
						else
							rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, iMethodDesc, "Cannot store Pdh query results - Scapa engineutils library is not loaded.");
					}
					else
						rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, iMethodDesc, "None of the query counters could be sampled");

					free(sampleReport);
					free(instanceReport);
					free(buf);
				}
				else
					rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, iMethodDesc, "Less than 1 millisecond has elapsed since last sample - sample time too short.");
			}
			else
			{
				logger->Log(client, LOG_INFO, 0, 0, errId, errMsgLen, iMethodDesc, "First invocation just initialises counters wrt first sampling period. Counter values will only actually be sampled on subsequent invocations");
				rtn = SUCCESS;
			}
		}
		else
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, iMethodDesc, "PdhCollectQueryData failed - %s", pdhErrMsg = getPdhErrMsg(status));

		query->lastSample = GetTickCount();
		(query->samplesCount)++;
		
		free(iMethodDesc);
	}
	else
		rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "%s query", (query->query == NULL||query->queryCounters==NULL?"Invalid":"Empty"));

	free(pdhErrMsg);

	return rtn;
}

int destroyPdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, PdhQuery* query)
{
	int rtn = SUCCESS;

	if (query->query != NULL)
	{
		if (query->queryCounters != NULL)
		{
			if (query->countersCount > 0)
			{
				PDH_STATUS status;
				HCOUNTER counter;
				void *buf = NULL;
				DWORD bufsize = 0;
				char* pdhErrMsg = NULL;
				PDH_COUNTER_INFO* counterInfo = NULL;

				for (int i = 0; i < query->countersCount; i++)
				{
					if ((counter = query->queryCounters[i]) != NULL)
					{
						bufsize = 0;

						if ((status = PdhGetCounterInfo(counter, FALSE, &bufsize, NULL)) == PDH_MORE_DATA)
						{
							counterInfo = (PDH_COUNTER_INFO*)(buf = realloc(buf, bufsize));

							if ((status = PdhGetCounterInfo(counter, FALSE, &bufsize, counterInfo)) == ERROR_SUCCESS)
							{
								free((void*)counterInfo->dwUserData);

								logger->Log(client, LOG_DEBUG, 0, 0, errId, errMsgLen, methodDesc, "Counter#%d:[%s] - Free'd associated ID:[%s]", i+1, counterInfo->szFullPath, (char*)counterInfo->dwUserData);
							}
							else
								logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhGetCounterInfo#2(Counter#%d) failed - %s", i+1, pdhErrMsg = getPdhErrMsg(status));
						}
						else
							logger->Log(client, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "PdhGetCounterInfo#1(Counter#%d) %s - %s", i+1, status == ERROR_SUCCESS ? "returned unexpected 'success'" : "failed", pdhErrMsg = getPdhErrMsg(status));

						if (status != ERROR_SUCCESS)
							rtn = FAILURE;
					}
				}

				free(pdhErrMsg);
				free(buf);
			}

			free(query->queryCounters);
			query->queryCounters = NULL;
		}

		if (query->instances != NULL)
		{
			for (int i = 0; i < query->instancesCount; i++)
				free(query->instances[i]);
			
			free(query->instances);
			query->instances = NULL;
		}

		if (query->instanceCounts != NULL)
		{
			free(query->instanceCounts);
			query->instanceCounts = NULL;
		}

		PdhCloseQuery(query->query);
		query->query = NULL;

		if (engineUtilsLoaded && client != NULL && client->scapaEngineHandle != NULL)
		{
			SE_TraceStats(client->scapaEngineHandle, "deregister", -99, AGENT_NAME, -1, -1);	// Deregister with the TestController - only the -99 value for duration is important, but we can't send an empty string for the report (hence the 'deregister' string).

			logger->Log(client, LOG_VERBOSE, 0, 0, errId, errMsgLen, methodDesc, "Deregistered Perfmon-Query with TestController - Agent:[%s]", AGENT_NAME);
		}
		else
			rtn = logger->Log(client, LOG_ERROR, 0, ERRTYPE_ENVIRONMENT, errId, errMsgLen, methodDesc, "Cannot deregister Pdh query - Scapa engineutils library is not loaded.");
	}

	return rtn;
}

int browsePdhCounters(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* counters)
{
	// This function is really just a sandbox at the moment.

	int rtn = FAILURE;
	CONST ULONG SAMPLE_INTERVAL_MS = 1000;
	CONST PZZSTR BROWSE_DIALOG_CAPTION = "Select a counter to monitor.";

	PDH_STATUS Status;
	HQUERY Query = NULL;
	HCOUNTER Counter;
	PDH_FMT_COUNTERVALUE DisplayValue;
	DWORD CounterType;
	SYSTEMTIME SampleTime;
	PDH_BROWSE_DLG_CONFIG BrowseDlgData;
	CHAR CounterPathBuffer[PDH_MAX_COUNTER_PATH];

	//
	// Create a query.
	//

	Status = PdhOpenQuery(NULL, NULL, &Query);
	if (Status != ERROR_SUCCESS)
	{
		wprintf(L"\nPdhOpenQuery failed with status 0x%x.", Status);
		goto Cleanup;
	}

	//
	// Initialize the browser dialog window settings.
	//

	ZeroMemory(&CounterPathBuffer, sizeof(CounterPathBuffer));
	ZeroMemory(&BrowseDlgData, sizeof(PDH_BROWSE_DLG_CONFIG));

	BrowseDlgData.bIncludeInstanceIndex = FALSE;
	BrowseDlgData.bSingleCounterPerAdd = TRUE;
	BrowseDlgData.bSingleCounterPerDialog = TRUE;
	BrowseDlgData.bLocalCountersOnly = FALSE;
	BrowseDlgData.bWildCardInstances = TRUE;
	BrowseDlgData.bHideDetailBox = TRUE;
	BrowseDlgData.bInitializePath = FALSE;
	BrowseDlgData.bDisableMachineSelection = FALSE;
	BrowseDlgData.bIncludeCostlyObjects = FALSE;
	BrowseDlgData.bShowObjectBrowser = FALSE;
	BrowseDlgData.hWndOwner = NULL;
	BrowseDlgData.szReturnPathBuffer = CounterPathBuffer;
	BrowseDlgData.cchReturnPathLength = PDH_MAX_COUNTER_PATH;
	BrowseDlgData.pCallBack = NULL;
	BrowseDlgData.dwCallBackArg = 0;
	BrowseDlgData.CallBackStatus = ERROR_SUCCESS;
	BrowseDlgData.dwDefaultDetailLevel = PERF_DETAIL_WIZARD;
	BrowseDlgData.szDialogBoxCaption = BROWSE_DIALOG_CAPTION;

	//
	// Display the counter browser window. The dialog is configured
	// to return a single selection from the counter list.
	//

	Status = PdhBrowseCounters(&BrowseDlgData);

	if (Status != ERROR_SUCCESS)
	{
		if (Status == PDH_DIALOG_CANCELLED)
		{
			printf("\nDialog canceled by user.");
		}
		else
		{
			printf("\nPdhBrowseCounters failed with status %ld.", Status);
		}
		goto Cleanup;
	}
	else if (strlen(CounterPathBuffer) == 0)
	{
		printf("\nUser did not select any counter.");
		goto Cleanup;
	}
	else
	{
		printf("\nCounter selected: %s\n", CounterPathBuffer);
	}

	//
	// Add the selected counter to the query.
	//

	Status = PdhAddCounter(Query, CounterPathBuffer, 0, &Counter);
	if (Status != ERROR_SUCCESS)
	{
		printf("\nPdhAddCounter failed with status %ld.", Status);
		goto Cleanup;
	}

	//
	// Most counters require two sample values to display a formatted value.
	// PDH stores the current sample value and the previously collected
	// sample value. This call retrieves the first value that will be used
	// by PdhGetFormattedCounterValue in the first iteration of the loop
	// Note that this value is lost if the counter does not require two
	// values to compute a displayable value.
	//

	Status = PdhCollectQueryData(Query);
	if (Status != ERROR_SUCCESS)
	{
		printf("\nPdhCollectQueryData failed with %ld.\n", Status);
		goto Cleanup;
	}
	else
		rtn = SUCCESS;

	//
	// Print counter values until a key is pressed.
	//

	for (int i = 0; i < 10; i++)
	{
		Sleep(SAMPLE_INTERVAL_MS);

		GetLocalTime(&SampleTime);

		Status = PdhCollectQueryData(Query);
		if (Status != ERROR_SUCCESS)
		{
			printf("\nPdhCollectQueryData failed with status %ld.", Status);
		}

		printf("\n\"%2.2d/%2.2d/%4.4d %2.2d:%2.2d:%2.2d.%3.3d\"",
			SampleTime.wMonth,
			SampleTime.wDay,
			SampleTime.wYear,
			SampleTime.wHour,
			SampleTime.wMinute,
			SampleTime.wSecond,
			SampleTime.wMilliseconds);

		//
		// Compute a displayable value for the counter.
		//

		Status = PdhGetFormattedCounterValue(Counter,
			PDH_FMT_DOUBLE,
			&CounterType,
			&DisplayValue);
		if (Status != ERROR_SUCCESS)
		{
			rtn = FAILURE;
			printf("\nPdhGetFormattedCounterValue failed with status %ld.", Status);
			goto Cleanup;
		}

		printf(",\"%.20g\"", DisplayValue.doubleValue);
	}

Cleanup:

	//
	// Close the query.
	//

	if (Query)
	{
		PdhCloseQuery(Query);
	}

	//counters = (char*)realloc(counters, (sizeof(char) * 23));
	//sprintf(counters, "Wibble Wobble");

	return rtn;
}


