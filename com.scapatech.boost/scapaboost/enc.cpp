#include "stdafx.h"
#include <boost/archive/iterators/base64_from_binary.hpp>
#include <boost/archive/iterators/binary_from_base64.hpp>
#include <boost/archive/iterators/transform_width.hpp>
#include <boost/archive/iterators/insert_linebreaks.hpp>
#include <boost/archive/iterators/remove_whitespace.hpp>
#include <iostream>
#include <string>

using namespace boost::archive::iterators;
using namespace std;

#define SCAPA_NULL "[SCAPA_NULL]"
#define SCAPA_NULL_LEN (12)

/*
 * Strips out [SCAPA_NULL] tokens, replacing them with real null characters.
 * The resulting resolved string is not null terminated, since it may contain null characters,
 * and so the returned size does not include any null terminator.
 */
void resolveScapaNulls(const char* source, char** resolved, unsigned int* size)
{
	int segmentLen = 0;

	const char* tmp = source;
	const char* scapaNull;

	*size = 0;

	while ((scapaNull = strstr(tmp, SCAPA_NULL)))
	{
		segmentLen = (scapaNull - tmp)/sizeof(char);
		
		*resolved = (char*)realloc(*resolved, sizeof(char) * (*size + segmentLen + 1));
		
		memcpy(*resolved + (sizeof(char) * *size), tmp, segmentLen);
		memset(*resolved + (sizeof(char) * (*size + segmentLen)), 0, 1);

		*size += segmentLen + 1;
		
		tmp = scapaNull + (sizeof(char) * SCAPA_NULL_LEN);
	}

	segmentLen = strlen(tmp);

	*resolved = (char*)realloc(*resolved, sizeof(char) * (*size + segmentLen));

	memcpy(*resolved + (sizeof(char) * *size), tmp, segmentLen);

	*size += segmentLen;
}

/*
 * Strips out real null characters within the char array, whose actual size must be specified with sSize, and replaces them with [SCAPA_NULL] tokens.
 * The size of the resulting deresolved string is returned in dSize.
 * Basically it does the opposite of resolveScapaNulls.
 */
void deresolveScapaNulls(const char* source, unsigned int sSize, char** deresolved, unsigned int* dSize)
{
	unsigned int segmentLen = 0;
	unsigned int sourceIndex = 0;

	const char* tmp = source;

	BOOL lastSegment = FALSE;

	*dSize = 0;

	while (sourceIndex < sSize)
	{
		tmp = source + (sizeof(char) * sourceIndex);

		segmentLen = strlen(tmp);	// Up to first null

		lastSegment = !(sourceIndex + segmentLen < sSize);

		*deresolved = (char*)realloc(*deresolved, sizeof(char) * (*dSize + segmentLen + (lastSegment ? 1 : SCAPA_NULL_LEN)));

		memcpy(*deresolved + (sizeof(char) * *dSize), tmp, segmentLen);

		if (lastSegment)
		{
			memset(*deresolved + (sizeof(char) * (*dSize + segmentLen)), 0, 1);
			*dSize += segmentLen;
		}
		else
		{
			memcpy(*deresolved + (sizeof(char) * (*dSize + segmentLen)), SCAPA_NULL, SCAPA_NULL_LEN);
			*dSize += segmentLen + SCAPA_NULL_LEN;
		}

		sourceIndex += segmentLen + 1;

		if (sourceIndex == sSize)
		{
			//std::cout << "String must be terminated with a null that is to be encoded, which means we won't have stuck a real null terminator on the end" << std::endl;

			*deresolved = (char*)realloc(*deresolved, sizeof(char) * (*dSize + 1));
			memset(*deresolved + (sizeof(char) * *dSize), 0, 1);
		}
	}
}

/*	
 * Version prior to null-handling enhancement (where string can be encoded with null characters within it)
 *
extern "C" __declspec(dllexport) bool BoostEncodeBase64(const char* source, char* encoded, unsigned int* capacity)
{
	typedef transform_width< binary_from_base64<remove_whitespace<std::string::const_iterator> >, 8, 6 > it_binary_t;
	typedef insert_linebreaks<base64_from_binary<transform_width<std::string::const_iterator, 6, 8> >, 72 > it_base64_t;

	bool result = false;
	std::string ss_source(source);

	unsigned int writePaddChars = (3 - ss_source.length() % 3) % 3;
	std::string ss_encoded(it_base64_t(ss_source.begin()), it_base64_t(ss_source.end()));
	ss_encoded.append(writePaddChars, '=');

	//std::cout << "Source:'" << ss_source << "' -> " << "Base64Encoded:'" << ss_encoded << "'" << std::endl;

	if (ss_encoded.size() <= *capacity)
	{
		const char* _replaced = ss_encoded.c_str();

		sprintf(encoded, "%s\0", _replaced);

		result = true;
	}

	*capacity = (unsigned int)ss_encoded.size();

	return result;
}
*/

extern "C" __declspec(dllexport) bool BoostEncodeBase64(const char* source, char* encoded, unsigned int* capacity)
{
	typedef transform_width< binary_from_base64<remove_whitespace<std::string::const_iterator> >, 8, 6 > it_binary_t;
	typedef insert_linebreaks<base64_from_binary<transform_width<std::string::const_iterator, 6, 8> >, 72 > it_base64_t;

	bool result = false;
	char* nullTokensResolved = NULL;
	unsigned int sz = 0;

	resolveScapaNulls(source, &nullTokensResolved, &sz);

	std::string ss_source(nullTokensResolved, sz);

	unsigned int writePaddChars = (3 - ss_source.length() % 3) % 3;
	std::string ss_encoded(it_base64_t(ss_source.begin()), it_base64_t(ss_source.end()));
	ss_encoded.append(writePaddChars, '=');

	//std::cout << "Source:'" << ss_source << "' -> Base64Encoded:'" << ss_encoded << "'" << std::endl;

	if (ss_encoded.size() <= *capacity)
	{
		const char* _replaced = ss_encoded.c_str();

		sprintf(encoded, "%s\0", _replaced);

		result = true;
	}

	*capacity = (unsigned int)ss_encoded.size();

	free(nullTokensResolved);

	return result;
}

extern "C" __declspec(dllexport) bool BoostDecodeBase64(const char* source, char* decoded, unsigned int* capacity)
{
	typedef transform_width< binary_from_base64<remove_whitespace<std::string::const_iterator> >, 8, 6 > it_binary_t;
	typedef insert_linebreaks<base64_from_binary<transform_width<std::string::const_iterator, 6, 8> >, 72 > it_base64_t;

	bool result = false;
	std::string ss_source(source);

	unsigned int paddChars = count(ss_source.begin(), ss_source.end(), '=');
	std::replace(ss_source.begin(), ss_source.end(), '=', 'A'); // replace '=' by base64 encoding of '\0'
	std::string ss_decoded(it_binary_t(ss_source.begin()), it_binary_t(ss_source.end())); // decode
	ss_decoded.erase(ss_decoded.end() - paddChars, ss_decoded.end());  // erase padding '\0' characters
	
	//std::cout << "Base64EncodedSource:'" << ss_source << "' -> " << "Decoded:'" << ss_decoded << "'" << std::endl;
	
	//if (ss_decoded.size() <= *capacity)
	{
		char* tmp = NULL;
		unsigned int size = 0;
		const char* _replaced = ss_decoded.c_str();

		deresolveScapaNulls(_replaced, ss_decoded.size(), &tmp, &size);

		if ((result = size <= *capacity))
			sprintf(decoded, "%s\0", tmp);

		*capacity = size;

		free(tmp);
	}

	//*capacity = (unsigned int)ss_decoded.size();

	return result;
}


