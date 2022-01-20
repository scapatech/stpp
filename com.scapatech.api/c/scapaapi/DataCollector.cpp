#include "scapaapi.hpp"

int startDataCollector(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerID, int *newTestControllerId, char* name, char* clientHost, char* dcHosts, char* counters, int samplePeriod, int logLevel, int logToFile, int componentPerHost, char* resultsDb, char* parentRunGuid)
{
	int rtn = FAILURE;

	if ((rtn = CreateTestController(NULL, errId, errMsgLen, NULL, controllerID, SC__CREATE_TESTCONTROLLER, 0, newTestControllerId)) == SUCCESS)
		rtn = VoidTransaction(client, errId, errMsgLen, methodDesc, TEST_CONTROLLER, *newTestControllerId, STC__START_PERFMON_TESTCONTROLLER, "ZZZZIIIIZZ", NAME_DESC, name, ENGINE_HOST_DESC, clientHost, DATA_COLLECTION_HOSTS_DESC, dcHosts, DATA_COLLECTION_COUNTERS_DESC, counters, SAMPLE_PERIOD_DESC, samplePeriod, LOG_LEVEL_DESC, logLevel, LOG_TO_FILE_DESC, logToFile, COMPONENT_PER_HOST_DESC, componentPerHost, STPPDB_DESC, resultsDb, PARENT_RUN_GUID_DESC, parentRunGuid);

	return rtn;
}