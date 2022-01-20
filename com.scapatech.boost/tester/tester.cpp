#include "stdafx.h"

#define CAPACITY 64

//extern "C" __declspec(dllimport) bool BoostGunzip(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity);
//extern "C" __declspec(dllimport) bool BoostRegexSearch(const char* source, const char* regex, int* occurrence, char** resultBuffers, int* resultBufferSizes, int* matchingGroupCount);
extern "C" __declspec(dllimport) bool BoostEncodeBase64(const char* source, char* encoded, unsigned int* capacity);

int _tmain(int argc, _TCHAR* argv[])
{
	unsigned int capacity = CAPACITY;
	char * input = "wibble";
	char output[CAPACITY];

	BoostEncodeBase64(input, output, &capacity);

	
	/*
	unsigned int capacity = CAPACITY;
	char * input = "wibble";
	char output[CAPACITY];

	BoostGunzip(input, output, strlen(input), &capacity);
	*/

	/*
	const int NUM_GROUPS = 4;
	int occurrence = 2;
	int matchingGroupCount = NUM_GROUPS;
	int resultBufferSizes[NUM_GROUPS];
	char* resultBuffers[NUM_GROUPS];

	for (int i=0; i<NUM_GROUPS; i++)
	{
		resultBufferSizes[i] = 10;
		resultBuffers[i] = (char*)malloc(sizeof(char) * 10);
		memset(resultBuffers[i], 0 , 10);
	}

	if (BoostRegexSearch("Hello World, Hello all, hello, Hello", "((H)e)l(lo)", &occurrence, resultBuffers, resultBufferSizes, &matchingGroupCount))
	{
		std::cout << "Success" << std::endl;
	}
	else
	{
		std::cout << "Failed" << std::endl;
	}

	for (int i=0; i<NUM_GROUPS; i++)
	{
		std::cout << "Result[" << i << "] = \"" << resultBuffers[i] << "\"" << std::endl;
		free(resultBuffers[i]);
	}
	*/

	std::cin.ignore();

	return 0;
}