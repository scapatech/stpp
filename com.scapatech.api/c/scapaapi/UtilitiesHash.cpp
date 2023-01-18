#include "scapaapi.hpp"
#include <string>

void stdHash(char* methodDesc, int* errId, int* errMsgLen, char* str, char* result)
{
	std::string ss_source(str);
	sprintf(result, "%llu\0", std::hash<std::string>{}(ss_source));

	//logger->Log(NULL, LOG_WARNING, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "stdHash(%s) - %s", str, result);
}