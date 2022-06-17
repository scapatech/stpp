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

static const BYTE iv[] = {0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F};

static const short sqrl[] = {0x04, 0x18, 0x3A, 0x50, 0x78, 0x93, 0xB2, 0xEF};

using namespace std::chrono;

BCRYPT_ALG_HANDLE hAesAlg = NULL;
DWORD AesObjectSize = 0;
DWORD AesBlockLen = 0;

ShKey* cachedKeys = NULL;
int cachedKeysCount = 0;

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
							rtn = SUCCESS;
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
			}
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Sec.Initialize Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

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

	LeaveCriticalSection(&shSerialiser);

	return rtn;
}

int shImportKey(char* methodDesc, int* errId, int* errMsgLen, char* key, BCRYPT_KEY_HANDLE* hKey, PBYTE* keyObj)
{
	int rtn = FAILURE;

	if (hAesAlg != NULL)
	{
		if ((*keyObj = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesObjectSize)) != NULL)
		{
			NTSTATUS status;
			char* ntStatusMsg = NULL;
			PBYTE pbBlob = NULL;
			DWORD cbBlob = base64Decode(key, &pbBlob);
			BYTE b;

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

			free(pbBlob);
			free(ntStatusMsg);
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_USEAGE, errId, errMsgLen, methodDesc, "Security Platform is not initialised");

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
			unsigned int plSz = strlen(pl) + 1;

			if (plSz > 1)
			{
				unsigned int sz = shCap(plSz - 1);
				char* en = en = (char*)malloc(sz);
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

					cipherTextSize = base64Decode(en, &cipherText);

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
