#include "scapaapi.hpp"
#include "bcrypt.h"
#include <chrono>
#include <aclapi.h>

typedef struct
{
	char* id;
	BCRYPT_KEY_HANDLE hKey;
	PBYTE keyObj;
} ShKey;

static const BYTE	iv[]	= {	0x8B, 0x06, 0x2A, 0x33, 0xDD, 0xE5, 0x81, 0x64, 0x3E, 0xA6, 0x1A, 0x1B, 0x7D, 0x77, 0x28, 0xEB };
static const short	sqrl[]	= {	0x04, 0x18, 0x3A, 0x50, 0x78, 0x93, 0xB2, 0xEF	};
static const BYTE	mb[]	= {	0x4A, 0x32, 0x30, 0x36, 0x63, 0x41, 0x59, 0x37, 0x69, 0x4C, 0x53, 0x50, 0x31, 0x4E, 0x57, 0x7A, 0x32, 0x64, 0x56, 0x45, 0x65, 0x67, 0x3D, 0x3D, 0x77, 0x4A, 0x37, 0x4C, 0x41, 0x74, 0x62, 0x30, 0x38, 0x2F, 0x42, 0x79, 0x63, 0x41, 0x76, 0x45, 0x33, 0x75, 0x76, 0x78, 0x76, 0x77, 0x3D, 0x3D, 0x59, 0x77, 0x55, 0x2B, 0x70, 0x51, 0x31, 0x53, 0x31, 0x37, 0x57, 0x50, 0x41, 0x62, 0x66, 0x57, 0x59, 0x75, 0x63, 0x6E, 0x61, 0x41, 0x3D, 0x3D, 0x58, 0x72, 0x44, 0x41, 0x62, 0x59, 0x2B, 0x52, 0x71, 0x59, 0x77, 0x78, 0x57, 0x50, 0x72, 0x41, 0x73, 0x6B, 0x38, 0x51, 0x33, 0x41, 0x3D, 0x3D, 0x2B, 0x31, 0x59, 0x41, 0x65, 0x71, 0x63, 0x4A, 0x54, 0x6C, 0x66, 0x2F, 0x7A, 0x73, 0x71, 0x58, 0x31, 0x55, 0x77, 0x63, 0x6D, 0x77, 0x3D, 0x3D, 0x68, 0x66, 0x2F, 0x71, 0x6E, 0x44, 0x4C, 0x6A, 0x47, 0x4F, 0x53, 0x4E, 0x51, 0x79, 0x33, 0x6C, 0x6B, 0x63, 0x4C, 0x6D, 0x5A, 0x67, 0x3D, 0x3D, 0x44, 0x72, 0x56, 0x4E, 0x2F, 0x46, 0x62, 0x69, 0x62, 0x5A, 0x6C, 0x57, 0x2F, 0x73, 0x54, 0x57, 0x47, 0x65, 0x50, 0x6D, 0x38, 0x41, 0x3D, 0x3D };
static const short	ma[]	= {	4,9,7,1,12,8,5,1,13,4,11,14,8,6,3,9,5,12,2,7,9,12,5,1,12,3,8,9,4,10,7,8,1,5,2,9,4,1,11,3,8,2	};

using namespace std::chrono;

BCRYPT_ALG_HANDLE hAesAlg = NULL;
BCRYPT_ALG_HANDLE hHashAlg = NULL;
DWORD AesObjectSize = 0;
DWORD AesBlockLen = 0;
DWORD AesHashLen = 0;

ShKey* cachedKeys = NULL;
int cachedKeysCount = 0;
int iks[] = { -1,-1,-1,-1,-1,-1,-1};

int shIni(char* methodDesc, int* errId, int* errMsgLen)
{
	int rtn = SUCCESS;

	EnterCriticalSection(&shSerialiser);

	if (hAesAlg == NULL)
	{
		NTSTATUS status;
		char* ntStatusMsg = NULL;

		if ((status = BCryptOpenAlgorithmProvider(&hAesAlg, BCRYPT_AES_ALGORITHM, NULL, 0)) == 0)
		{
			DWORD cbData = 0;

			// Calculate the size of the buffer to hold a KeyObject.
			if ((status = BCryptGetProperty(hAesAlg, BCRYPT_OBJECT_LENGTH, (PBYTE)&AesObjectSize, sizeof(DWORD), &cbData, 0)) == 0)
			{
				// Calculate the block length for the IV.
				if ((status = BCryptGetProperty(hAesAlg, BCRYPT_BLOCK_LENGTH, (PBYTE)&AesBlockLen, sizeof(DWORD), &cbData, 0)) == 0)
				{
					// Determine whether the cbBlockLen is not longer than the IV length.
					if (!(AesBlockLen > sizeof(iv)))
					{
						if ((status = BCryptSetProperty(hAesAlg, BCRYPT_CHAINING_MODE, (PBYTE)BCRYPT_CHAIN_MODE_CBC, sizeof(BCRYPT_CHAIN_MODE_CBC), 0)) == 0)
						{
							if ((status = BCryptOpenAlgorithmProvider(&hHashAlg, BCRYPT_SHA256_ALGORITHM, NULL, 0)) == 0)
							{ 
								// Calculate the hash size
								if ((status = BCryptGetProperty(hHashAlg, BCRYPT_HASH_LENGTH, (PBYTE)&AesHashLen, sizeof(DWORD), &cbData, 0)) == 0)
								{
									rtn = SUCCESS;
								}
								else
									rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.GetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

								if (!rtn == SUCCESS)
								{
									BCryptCloseAlgorithmProvider(hHashAlg, 0);
									hHashAlg = NULL;
									AesHashLen = 0;
								}
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.InitializeSha256 Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.SetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Block length is longer than the provided IV length");
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.GetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.GetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

			if (!rtn == SUCCESS)
			{
				BCryptCloseAlgorithmProvider(hAesAlg, 0);
				hAesAlg = NULL;
				AesObjectSize = 0;
				AesBlockLen = 0;
			}
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.InitializeAes Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

		free(ntStatusMsg);
	}

	LeaveCriticalSection(&shSerialiser);

	return rtn;
}

int shFin(char* methodDesc, int* errId, int* errMsgLen)
{
	int rtn = SUCCESS;

	EnterCriticalSection(&shSerialiser);
	
	if (cachedKeys)
	{
		ShKey k;

		for (int i = 0; i < cachedKeysCount; i++)
		{
			k = cachedKeys[i];

			if (k.id)
				free(k.id);

			if (k.hKey)
				BCryptDestroyKey(k.hKey);

			if (k.keyObj)
				free(k.keyObj);
		}

		free(cachedKeys);
		cachedKeys = NULL;
		cachedKeysCount = 0;
	}

	if (hAesAlg == NULL || BCryptCloseAlgorithmProvider(hAesAlg, 0) == 0)
	{
		AesObjectSize = 0;
		AesBlockLen = 0;
		hAesAlg = NULL;
	}
	else
		rtn = FAILURE;

	if (hHashAlg != NULL || BCryptCloseAlgorithmProvider(hHashAlg, 0) == 0)
	{
		AesHashLen = 0;
		hHashAlg = NULL;
	}
	else
		rtn = FAILURE;


	LeaveCriticalSection(&shSerialiser);

	return rtn;
}

int shImportKey(char* methodDesc, int* errId, int* errMsgLen, char* key, BCRYPT_KEY_HANDLE* hKey, PBYTE* keyObj)
{
	int rtn = FAILURE;

	if (strcmp(key, ""))
	{
		if (hAesAlg != NULL)
		{
			if ((*keyObj = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesObjectSize)) != NULL)
			{
				NTSTATUS status;
				char* ntStatusMsg = NULL;
				PBYTE pbBlob = NULL;
				DWORD cbBlob = base64Decode(NULL, errId, errMsgLen, methodDesc, key, &pbBlob);
				BYTE b;

				if (cbBlob)
				{
					for (int i = 0; i < 8; i++)
					{
						b = pbBlob[cbBlob - sqrl[i]];
						pbBlob[cbBlob - sqrl[i]] = sqrl[i];
						pbBlob[sqrl[i]] = b;
					}

					if ((status = BCryptImportKey(hAesAlg, NULL, BCRYPT_OPAQUE_KEY_BLOB, hKey, *keyObj, AesObjectSize, pbBlob, cbBlob, 0)) == 0)
						rtn = SUCCESS;
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.ImportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Key is not base64 encoded");

				free(pbBlob);
				free(ntStatusMsg);
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Security Platform is not initialised");
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Key is empty-string");

	return rtn;
}

int shCacheKey(char* methodDesc, int* errId, int* errMsgLen, char* id, char* key, int* iKey)
{
	int rtn = FAILURE;

	*iKey = -1;

	EnterCriticalSection(&shSerialiser);

	for (int i=0; i < cachedKeysCount && rtn != SUCCESS; i++)
		if (strcmp(id, cachedKeys[i].id) == 0)
		{
			*iKey = i;
			rtn = SUCCESS;
		}

	if (rtn != SUCCESS)
	{
		if (key != NULL && strcmp(key, "") != 0)
		{
			BCRYPT_KEY_HANDLE hKey = NULL;
			PBYTE keyObj = (PBYTE)malloc(AesObjectSize);

			if ((rtn = shImportKey(methodDesc, errId, errMsgLen, key, &hKey, &keyObj)) == SUCCESS)
			{
				cachedKeys = (ShKey*)realloc(cachedKeys, sizeof(ShKey) * (++cachedKeysCount));

				*iKey = cachedKeysCount - 1;

				cachedKeys[*iKey].id = (char*)malloc(strlen(id) + 1);
				sprintf(cachedKeys[*iKey].id, "%s", id);
				cachedKeys[*iKey].hKey = hKey;
				cachedKeys[*iKey].keyObj = keyObj;
			}
			else
				free(keyObj);
		}
		else
			rtn = SUCCESS;	// We didn't find it, or create it, but we successfully determined its index, i.e. -1
	}

	LeaveCriticalSection(&shSerialiser);

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShCacheKey(char* id, char* key, int* iKey, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHCACHEKEY, "");

	rtn = shCacheKey(myMethodDesc, errId, errMsgLen, id, key, iKey);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" JNIEXPORT int JNICALL Java_com_scapatech_japi_ScapaJapi_jniShCacheKey(JNIEnv* env, jobject caller, jstring jId, jstring jKey)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* id = NULL;
	int iKey = -1;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHCACHEKEY, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jId, &id)) == SUCCESS)
	{
		char* key = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jKey, &key)) == SUCCESS)
		{
			rtn = shCacheKey(myMethodDesc, &errId, &errMsgLen, id, key, &iKey);
			free(key);
		}

		free(id);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return iKey;
}

int shNewKey(char* methodDesc, char* secret, char* key, unsigned int* keyCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;

	memset(key, 0, *keyCap);

	if (hAesAlg)
	{
		PBYTE pbKeyObject = NULL;

		// Allocate the key object on the heap.
		if ((pbKeyObject = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesObjectSize)) != NULL)
		{
			PBYTE pbIV = NULL;

			// Allocate a buffer for the IV. The buffer is consumed during the encrypt/decrypt process.
			if ((pbIV = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesBlockLen)) != NULL)
			{
				NTSTATUS status = 0;
				char* ntStatusMsg = NULL;

				memcpy(pbIV, iv, AesBlockLen);

				BCRYPT_KEY_HANDLE hKey = NULL;

				BYTE seedKey[] = { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F };
				size_t sz = 0;

				EnterCriticalSection(&shSerialiser);

				if (secret && strcmp(secret, "") != 0)
				{
					sz = strlen(secret);
					for (size_t i = 0; i < sz && i< AesBlockLen; i++)
						seedKey[i] = secret[(sz - 1) - i];
				}
				else
				{
					// Randomise the seed key using the current unix timestamp in millis
					char tsStr[16];
					sprintf(tsStr, "%llu", duration_cast<milliseconds>(system_clock::now().time_since_epoch()).count());
					sz = strlen(tsStr);
					for (size_t i = 0; i < sz; i++)
						seedKey[i] = tsStr[(sz - 1) - i];
				}

				// Generate the key from supplied seed key bytes.
				if ((status = BCryptGenerateSymmetricKey(hAesAlg, &hKey, pbKeyObject, AesObjectSize, (PBYTE)seedKey, sizeof(seedKey), 0)) == 0)
				{
					DWORD keyBlobSize = 0;

					// Save another copy of the key for later.
					if ((status = BCryptExportKey(hKey, NULL, BCRYPT_OPAQUE_KEY_BLOB, NULL, 0, &keyBlobSize, 0)) == 0)
					{
						PBYTE keyBlob = NULL;

						// Allocate the buffer to hold the BLOB.
						if ((keyBlob = (PBYTE)HeapAlloc(GetProcessHeap(), 0, keyBlobSize)) != NULL)
						{
							if ((status = BCryptExportKey(hKey, NULL, BCRYPT_OPAQUE_KEY_BLOB, keyBlob, keyBlobSize, &keyBlobSize, 0)) == 0)
							{
								char* b64Encoded = NULL;
								char c;

								for (int i = 0; i < 8; i++)
								{
									c = keyBlob[keyBlobSize - sqrl[i]];
									keyBlob[keyBlobSize - sqrl[i]] = keyBlob[sqrl[i]];
									keyBlob[sqrl[i]] = c;
								}

								b64Encoded = base64Encode(keyBlob, keyBlobSize);
								
								sz = strlen(b64Encoded) + 1;

								if (sz <= *keyCap)
								{
									*keyCap = sz;

									sprintf(key, "%s\0", b64Encoded);

									rtn = SUCCESS;
								}

								free(b64Encoded);
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.ExportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

							HeapFree(GetProcessHeap(), 0, keyBlob);
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.ExportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

					BCryptDestroyKey(hKey);
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.GenerateSymKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

				LeaveCriticalSection(&shSerialiser);

				HeapFree(GetProcessHeap(), 0, pbIV);

				if (ntStatusMsg)
					free(ntStatusMsg);
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");

			HeapFree(GetProcessHeap(), 0, pbKeyObject);
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Security Platform is not initialised");

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShNewKey(char* sec, char* key, unsigned int* keyCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHNEWKEY, "");

	rtn = shNewKey(myMethodDesc, sec, key, keyCap, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShNewKey(JNIEnv* env, jobject caller, jstring jSec)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* sec = NULL;
	unsigned int keyCap = 1024;
	char* key = (char*)malloc(keyCap);
	jstring jK = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHNEWKEY, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jSec, &sec)) == SUCCESS)
		if ((rtn = shNewKey(myMethodDesc, sec, key, &keyCap, &errId, &errMsgLen)) == SUCCESS)
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, key, &jK);

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	free(sec);
	free(key);
	if (freeMethod)
		free(myMethodDesc);

	return jK;
}

// Returns the buffer size required to encrypt a string of the specified len.
// The calculation takes into account ciphertext-size and then base64-encoding-size, as well as the terminating null.
unsigned int shCap(unsigned int len)
{
	unsigned int sz = 1;

	if (len > 0)
	{
		unsigned int plSz = len + 1;

		unsigned int ctSz = plSz + (AesBlockLen - (plSz % AesBlockLen));

		sz = ((ctSz * 4) / 3) + 1;

		if ((ctSz % 3) > 0) /* got to pad for base64 */
			sz += 4 - (ctSz % 3);
	}

	return sz;
}

extern "C" __declspec(dllexport) int __cdecl ShCap(unsigned int len, unsigned int* cap, int* errId, int* errMsgLen)
{
	*cap = shCap(len);
	return SUCCESS;
}

extern "C" JNIEXPORT jint JNICALL Java_com_scapatech_japi_ScapaJapi_jniShCap(JNIEnv* env, jobject caller, jint jLen)
{
	return (jint)shCap((int)jLen);
}

int shIn(char* methodDesc, int iKey, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;

	if (strcmp(pl, "") == 0)
	{
		memset(en, 0, *enCap);
		*enCap = 1;
		rtn = SUCCESS;
	}
	else
	{
		if (hAesAlg)
		{
			//if (shImportKey(myMethodDesc, errId, errMsgLen, key, &hKey, &keyObj) == SUCCESS)
			if (iKey < cachedKeysCount)
			{
				BCRYPT_KEY_HANDLE hKey = cachedKeys[iKey].hKey;
				PBYTE keyObj = cachedKeys[iKey].keyObj;
				PBYTE pbIV = NULL;

				// Allocate a buffer for the IV. The buffer is consumed during the encrypt/decrypt process.
				if ((pbIV = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesBlockLen)) != NULL)
				{
					NTSTATUS status = 0;
					char* ntStatusMsg = NULL;
					PBYTE cipherText = NULL;
					DWORD cipherTextSize = 0;
					DWORD plainTextSize = strlen(pl) + 1;

					memcpy(pbIV, iv, AesBlockLen);

					// Get the output buffer size.
					if ((status = BCryptEncrypt(hKey, (PBYTE)pl, plainTextSize, NULL, pbIV, AesBlockLen, NULL, 0, &cipherTextSize, BCRYPT_BLOCK_PADDING)) == 0)
					{
						if ((cipherText = (PBYTE)HeapAlloc(GetProcessHeap(), 0, cipherTextSize)) != NULL)
						{
							DWORD cbData = 0;

							if ((status = BCryptEncrypt(hKey, (PBYTE)pl, plainTextSize, NULL, pbIV, AesBlockLen, cipherText, cipherTextSize, &cbData, BCRYPT_BLOCK_PADDING)) == 0)
							{
								char* base64Encoded = base64Encode(cipherText, cipherTextSize);
								size_t base64EncodedSz = strlen(base64Encoded) + 1;

								if (base64EncodedSz <= *enCap)
								{
									memset(en, 0, *enCap);
									memcpy(en, base64Encoded, base64EncodedSz);

									rtn = SUCCESS;
								}
								else
									rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_CAPACITY, errId, errMsgLen, methodDesc, "Supplied buffer (size %d) is too small. Required buffer size is %d chars", *enCap, base64EncodedSz);

								*enCap = base64EncodedSz;

								free(base64Encoded);
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.Encrypt Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

							HeapFree(GetProcessHeap(), 0, cipherText);
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.EncryptSizer Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

					HeapFree(GetProcessHeap(), 0, pbIV);
					free(ntStatusMsg);
				}
			}
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Security Platform is not initialised");
	}

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShIn(int iKey, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN, "");

	rtn = shIn(myMethodDesc, iKey, pl, en, enCap, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShIn(JNIEnv* env, jobject caller, jint jKey, jstring jPl)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* pl = NULL;
	jstring jEn = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN, "");

	if (hAesAlg != NULL && AesBlockLen > 0)
	{
		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jPl, &pl)) == SUCCESS)
		{
			unsigned int len = strlen(pl);

			if (len > 0)
			{
				unsigned int sz = shCap(len);
				char* en = (char*)malloc(sz);
				int i = 0;

				while ((rtn = shIn(myMethodDesc, (int)jKey, pl, en, &sz, &errId, &errMsgLen)) == ERRTYPE_CAPACITY && i++ < 2)	// Just in case the calculated buffer size is too small, we allow 1 extra iteration to expand the buffer
					en = (char*)realloc(en, sz);

				if (rtn == SUCCESS)
					rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, en, &jEn);

				free(en);
			}
			else
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, "", &jEn);
			
			free(pl);
		}
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, myMethodDesc, "Security Platform is not initialised");

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jEn;
}

int shOut(char* methodDesc, int iKey, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;

	if (strcmp(en, "") == 0)
	{
		memset(pl, 0, *plCap);
		*plCap = 1;
		rtn = SUCCESS;
	}
	else
	{
		if (hAesAlg)
		{
			if (iKey < cachedKeysCount)
			{
				BCRYPT_KEY_HANDLE hKey = cachedKeys[iKey].hKey;
				PBYTE keyObj = cachedKeys[iKey].keyObj;
				PBYTE pbIV = NULL;

				// Allocate a buffer for the IV. The buffer is consumed during the encrypt/decrypt process.
				if ((pbIV = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesBlockLen)) != NULL)
				{
					NTSTATUS status = 0;
					char* ntStatusMsg = NULL;

					DWORD decryptedTextSize = 0;
					PBYTE cipherText = NULL;
					DWORD cipherTextSize = 0;

					memcpy(pbIV, iv, AesBlockLen);

					if ((cipherTextSize = base64Decode(NULL, errId, errMsgLen, methodDesc, en, &cipherText)))
					{ 
						// Get the output buffer size.
						if ((status = BCryptDecrypt(hKey, cipherText, cipherTextSize, NULL, pbIV, AesBlockLen, NULL, 0, &decryptedTextSize, BCRYPT_BLOCK_PADDING)) == 0)
						{
							PBYTE decryptedText = NULL;

							if ((decryptedText = (PBYTE)HeapAlloc(GetProcessHeap(), 0, decryptedTextSize)) != NULL)
							{
								DWORD cbData = 0;

								if ((status = BCryptDecrypt(hKey, cipherText, cipherTextSize, NULL, pbIV, AesBlockLen, decryptedText, decryptedTextSize, &cbData, BCRYPT_BLOCK_PADDING)) == 0)
								{
									// decryptedTextSize will be a multiple of the crypt alg's blocksize at this point
									// But we're expecting the decrypted text to be plaintext (not binary) 
									// so we consider only the decrypted text's string-length from this point on...
									// I.e. we assume the decryptedText is a null-terminated ansii string.

									decryptedTextSize = strlen((char*)decryptedText) + 1;

									if (decryptedTextSize <= *plCap)
									{
										memset(pl, 0, *plCap);
										memcpy(pl, decryptedText, decryptedTextSize);

										rtn = SUCCESS;
									}
									else
										rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_CAPACITY, errId, errMsgLen, methodDesc, "Supplied buffer (size %d) is too small. Required buffer size is %d chars", *plCap, decryptedTextSize);

									*plCap = decryptedTextSize;
								}
								else
									rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.Decrypt Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

								HeapFree(GetProcessHeap(), 0, decryptedText);
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.DecryptSizer Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Cipher text is not base64 encoded");

					free(cipherText);

					HeapFree(GetProcessHeap(), 0, pbIV);
					free(ntStatusMsg);
				}
			}
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Security Platform is not initialised");
	}

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShOut(int iKey, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT, "");

	rtn = shOut(myMethodDesc, iKey, en, pl, plCap, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShOut(JNIEnv* env, jobject caller, jint jKey, jstring jEn)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* en = NULL;
	jstring jPl = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jEn, &en)) == SUCCESS)
	{
		unsigned int sz = strlen(en) + 1;	// Buffer-size for output-string should always be less than length of input-string

		if (sz > 1)
		{
			int i = 0;
			char* pl = (char*)malloc(sz);

			while ((rtn = shOut(myMethodDesc, (int)jKey, en, pl, &sz, &errId, &errMsgLen)) == ERRTYPE_CAPACITY && i++ < 2)	// Just in case the calculated buffer size is too small, we allow 1 extra iteration to expand the buffer
				pl = (char*)realloc(pl, sz);

			if (rtn == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, pl, &jPl);

			free(pl);
		}
		else
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, "", &jPl);

		free(en);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jPl;
}

int shSave(char* methodDesc, char* data, char* filePath, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	DWORD sz = 0;

	GetTokenInformation(GetCurrentProcessToken(), TokenUser, NULL, sz, &sz);

	if (sz > 0)
	{
		PTOKEN_USER pUserInfo = (PTOKEN_USER)GlobalAlloc(GPTR, sz);

		if (GetTokenInformation(GetCurrentProcessToken(), TokenUser, pUserInfo, sz, &sz) != 0)
		{
			PACL pACL = NULL;
			EXPLICIT_ACCESS ea[1];

			// Initialize an EXPLICIT_ACCESS structure for an ACE.
			// The ACE will allow the current user full access to the file.
			ZeroMemory(&ea, 1 * sizeof(EXPLICIT_ACCESS));
			ea[0].grfAccessPermissions = GENERIC_ALL;
			ea[0].grfAccessMode = SET_ACCESS;
			ea[0].grfInheritance = NO_INHERITANCE;
			ea[0].Trustee.TrusteeForm = TRUSTEE_IS_SID;
			ea[0].Trustee.TrusteeType = TRUSTEE_IS_USER;
			ea[0].Trustee.ptstrName = (LPTSTR)pUserInfo->User.Sid;

			// Create a new ACL that contains the new ACEs
			if (SetEntriesInAcl(1, ea, NULL, &pACL) == ERROR_SUCCESS)
			{
				PSECURITY_DESCRIPTOR pSD = NULL;

				if ((pSD = (PSECURITY_DESCRIPTOR)LocalAlloc(LPTR, SECURITY_DESCRIPTOR_MIN_LENGTH)) != NULL)
				{
					// Initialize a security descriptor.  
					if (InitializeSecurityDescriptor(pSD, SECURITY_DESCRIPTOR_REVISION))
					{
						// Add the ACL to the security descriptor. 
						if (SetSecurityDescriptorDacl(pSD, TRUE, pACL, FALSE))
						{
							SECURITY_ATTRIBUTES sa;
							HANDLE f;

							// Initialize a security attributes structure.
							sa.nLength = sizeof(SECURITY_ATTRIBUTES);
							sa.lpSecurityDescriptor = pSD;
							sa.bInheritHandle = FALSE;

							if ((f = CreateFile(filePath, GENERIC_READ | GENERIC_WRITE, 0, &sa, OPEN_ALWAYS, FILE_ATTRIBUTE_HIDDEN, NULL)) != INVALID_HANDLE_VALUE)
							{
								DWORD written = 0;

								if (WriteFile(f, data, strlen(data), &written, NULL) != 0)
									rtn = SUCCESS;
								else
									rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.WriteFile Failed");

								CloseHandle(f);
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.CreateFile Failed");
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.SetSecurityDescriptorDacl Failed");
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.InitializeSecurityDescriptor Failed");

					LocalFree(pSD);
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.LocalAlloc Failed");

				LocalFree(pACL);
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.SetEntriesInAcl Failed");
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Cannot get current user info - Sec.GetTokenInformation Failed");

		GlobalFree(pUserInfo);
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Cannot get current user info - Sec.GetTokenInformation(sizer) Failed");

	return rtn;
}

extern "C" JNIEXPORT int JNICALL Java_com_scapatech_japi_ScapaJapi_jniShSave(JNIEnv* env, jobject caller, jstring jFilepath, jstring jSec)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* filepath = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHSAVE, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jFilepath, &filepath)) == SUCCESS)
	{
		char* sec = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jSec, &sec)) == SUCCESS)
			rtn = shSave(myMethodDesc, sec, filepath, &errId, &errMsgLen);

		free(sec);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	free(filepath);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

int shIntrnlIk(char* methodDesc, JNIEnv* env, short type, int* ik, int* errId, int* errMsgLen)
{
	int rtn = SUCCESS;
	int* gik = NULL;
	
	if (type < 0)
		type = 0;
	else if (type > SHINT_TCID)
		type = SHINT_TCID;

	*ik = iks[type];
	gik = &(iks[type]);

	if (rtn == SUCCESS && *ik < 0)
	{
		unsigned int keySize = 1024;
		char* key = (char*)malloc(keySize);
		char sec[25];

		memset(sec, 0, 25);
		for (int i = 0; i < 24; i++)
			sec[i] = mb[i + (type * 24)];

		if (type)
		{
			int tk = -1;
			unsigned int sz = 25;
			char tmp[25];

			for (int i = 0; i < 25; i++)
			{
				tmp[i] = sec[i];
				sec[i] = 0;
			}

			if ((rtn = shIntrnlIk(methodDesc, env, 0, &tk, errId, errMsgLen)) == SUCCESS)
				rtn = shOut(methodDesc, tk, tmp, sec, &sz, errId, errMsgLen);
		}

		if (rtn == SUCCESS && (rtn = shNewKey(methodDesc, sec, key, &keySize, errId, errMsgLen)) == SUCCESS)
		{
			char* id = (char*)malloc(32);

			stdHash(methodDesc, errId, errMsgLen, key, id);

			if ((rtn = shCacheKey(methodDesc, errId, errMsgLen, id, key, ik)) == SUCCESS)
				*gik = *ik;

			free(id);

			/*
			 * We were using BCryptHash to hash our key, but it's not supported on Windows Server 2012 R2.
			 *
			NTSTATUS status;
			char* ntStatusMsg = NULL;
			unsigned char* id = (unsigned char*)malloc(AesHashLen + 1);
			
			memset(id, 0, AesHashLen + 1);

			if ((status = BCryptHash(hHashAlg, NULL, 0, (unsigned char*)key, keySize, id, AesHashLen)) == 0)
			{
				//rtn = logger->Log(NULL, LOG_WARNING, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "BCryptHash - %s", id);

				if ((rtn = shCacheKey(methodDesc, errId, errMsgLen, (char*)id, key, ik)) == SUCCESS)
					*gik = *ik;
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.Hash Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

			free(id);
			free(ntStatusMsg);
			*/
		}

		free(key);
	}

	if (env != NULL)
		ThrowException(methodDesc, env, rtn, *errId, *errMsgLen);

	return rtn;
}

void shMIntrnl(short id, char *s)
{
	if (s != NULL && strlen(s) >= 15)
	{
		char c;
		short i1, i2;

		for (int i = 0; i < 6; i++)
		{
			c = s[i1 = ma[i + (id * 6)]];
			s[i1] = s[i2 = ma[++i + (id * 6)]];
			s[i2] = c;
		}
	}
}

int shInIntrnl(char* methodDesc, short id, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	int ik = -1;
	
	if ((rtn = shIntrnlIk(methodDesc, NULL, id, &ik, errId, errMsgLen)) == SUCCESS)
		if ((rtn = shIn(methodDesc, ik, pl, en, enCap, errId, errMsgLen)) == SUCCESS)
			shMIntrnl(id, en);
	
	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShInIntrnl(short id, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN_INTRNL, "");

	rtn = shInIntrnl(myMethodDesc, id, pl, en, enCap, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShInIntrnl(JNIEnv* env, jobject caller, jint jId, jstring jPl)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* pl = NULL;
	jstring jEn = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN_INTRNL, "");

	if (hAesAlg != NULL && AesBlockLen > 0)
	{
		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jPl, &pl)) == SUCCESS)
		{
			unsigned int len = strlen(pl);

			if (len > 0)
			{
				unsigned int sz = shCap(len);
				char* en = (char*)malloc(sz);
				int i = 0;

				while ((rtn = shInIntrnl(myMethodDesc, (int)jId, pl, en, &sz, &errId, &errMsgLen)) == ERRTYPE_CAPACITY && i++ < 2)	// Just in case the calculated buffer size is too small, we allow 1 extra iteration to expand the buffer
					en = (char*)realloc(en, sz);

				if (rtn == SUCCESS)
					rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, en, &jEn);

				free(en);
			}
			else
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, "", &jEn);

			free(pl);
		}
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, myMethodDesc, "Security Platform is not initialised");

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jEn;
}

int shOutIntrnl(char* methodDesc, short id, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	int ik = -1;

	if ((rtn = shIntrnlIk(methodDesc, NULL, id, &ik, errId, errMsgLen)) == SUCCESS)
	{
		shMIntrnl(id, en);
		rtn = shOut(methodDesc, ik, en, pl, plCap, errId, errMsgLen);
	}

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShOutIntrnl(short id, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT_INTRNL, "");

	rtn = shOutIntrnl(myMethodDesc, id, en, pl, plCap, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShOutIntrnl(JNIEnv* env, jobject caller, jint jId, jstring jEn)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* en = NULL;
	jstring jPl = NULL;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT_INTRNL, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jEn, &en)) == SUCCESS)
	{
		unsigned int sz = strlen(en) + 1;	// Buffer-size for output-string should always be less than length of input-string

		if (sz > 1)
		{
			int i = 0;
			char* pl = (char*)malloc(sz);

			while ((rtn = shOutIntrnl(myMethodDesc, (int)jId, en, pl, &sz, &errId, &errMsgLen)) == ERRTYPE_CAPACITY && i++ < 2)	// Just in case the calculated buffer size is too small, we allow 1 extra iteration to expand the buffer
				pl = (char*)realloc(pl, sz);

			if (rtn == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, pl, &jPl);

			free(pl);
		}
		else
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, "", &jPl);

		free(en);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jPl;
}

// Encrypts a string and prints/logs the resulting cipher-text as a comma-separated list of Hex bytes
void shIntrnl(char* methodDesc, int ik, char* plain, int* errId, int* errMsgLen)
{
	unsigned int sz = 128;
	char cipher[128];
	char bytes[256];

	memset(cipher, 0, 128);
	memset(bytes, 0, 256);

	shIn(methodDesc, ik, plain, cipher, &sz, errId, errMsgLen);

	sz = strlen(cipher);
	for (unsigned int i = 0; i < sz; i++)
		sprintf(bytes + strlen(bytes), "%s0x%02X", i == 0 ? "" : ", ", cipher[i]);

	logger->Log(NULL, LOG_WARNING, 0, 0, errId, errMsgLen, methodDesc, "Pwd:[%s] Enc:[%s] Bytes:[%s]", plain, cipher, bytes);
}
