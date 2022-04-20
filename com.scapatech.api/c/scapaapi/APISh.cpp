#include "scapaapi.hpp"
#include "bcrypt.h"
#include <chrono>

static const BYTE rgbIV[] =
{
	0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,	0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F
};

/*
static const BYTE rgbAES128Key[] =
{
	0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F,	0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07
};
*/

using namespace std::chrono;

BCRYPT_ALG_HANDLE hAesAlg = NULL;
DWORD AesObjectSize = 0;
DWORD AesBlockLen = 0;

extern "C" __declspec(dllexport) int __cdecl ShNewKey(char* key, unsigned int* keyCap, int* errId, int* errMsgLen)
{
	int rtn	= FAILURE;
	NTSTATUS status = 0;
	BCRYPT_ALG_HANDLE hAesAlg = NULL;
	LPCWSTR algId = BCRYPT_AES_ALGORITHM;	// L"WIBBLE"
	char* ntStatusMsg = NULL;

	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHNEWKEY, "");

	memset(key, 0, *keyCap);

	// Open an algorithm handle.
	if ((status = BCryptOpenAlgorithmProvider(&hAesAlg, algId, NULL, 0)) == 0)
	{
		DWORD	cbData = 0;
		DWORD	cbKeyObject = 0;

		// Calculate the size of the buffer to hold the KeyObject.
		if ((status = BCryptGetProperty(hAesAlg, BCRYPT_OBJECT_LENGTH, (PBYTE)&cbKeyObject, sizeof(DWORD), &cbData, 0)) == 0)
		{
			PBYTE pbKeyObject = NULL;

			// Allocate the key object on the heap.
			if ((pbKeyObject = (PBYTE)HeapAlloc(GetProcessHeap(), 0, cbKeyObject)) != NULL)
			{
				DWORD cbBlockLen = 0;

				// Calculate the block length for the IV.
				if ((status = BCryptGetProperty(hAesAlg, BCRYPT_BLOCK_LENGTH, (PBYTE)&cbBlockLen, sizeof(DWORD), &cbData, 0)) == 0)
				{
					// Determine whether the cbBlockLen is not longer than the IV length.
					if (!(cbBlockLen > sizeof(rgbIV)))
					{
						PBYTE pbIV = NULL;

						// Allocate a buffer for the IV. The buffer is consumed during the encrypt/decrypt process.
						if ((pbIV = (PBYTE)HeapAlloc(GetProcessHeap(), 0, cbBlockLen)) != NULL)
						{
							memcpy(pbIV, rgbIV, cbBlockLen);

							if ((status = BCryptSetProperty(hAesAlg, BCRYPT_CHAINING_MODE, (PBYTE)BCRYPT_CHAIN_MODE_CBC, sizeof(BCRYPT_CHAIN_MODE_CBC), 0)) == 0)
							{
								BCRYPT_KEY_HANDLE hKey = NULL;

								BYTE seedKey[] = { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F };
								char tsStr[16];
								size_t tsLen = 0;

								// Modify the seed key using the current unix timestamp in millis
								sprintf(tsStr, "%llu", duration_cast<milliseconds>(system_clock::now().time_since_epoch()).count());
								tsLen = strlen(tsStr);
								for (size_t i = 0; i < tsLen; i++)
									seedKey[i] = tsStr[(tsLen - 1) - i];

								// Generate the key from supplied seed key bytes.
								if ((status = BCryptGenerateSymmetricKey(hAesAlg, &hKey, pbKeyObject, cbKeyObject, (PBYTE)seedKey, sizeof(seedKey), 0)) == 0)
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
												char* b64Encoded = base64Encode(keyBlob, keyBlobSize);
												size_t sz = strlen(b64Encoded) + 1;

												if (sz <= *keyCap)
												{
													*keyCap = sz;

													sprintf(key, "%s\0", b64Encoded);

													logger->Log(NULL, LOG_WARNING, 0, 0, errId, errMsgLen, myMethodDesc, "New Key : %s", key);

													rtn = SUCCESS;
												}

												free(b64Encoded);
											}
											else
												rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptExportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

											HeapFree(GetProcessHeap(), 0, keyBlob);
										}
										else
											rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "HeapAlloc Failed");
									}
									else
										rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptExportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

									BCryptDestroyKey(hKey);
								}
								else
									rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptGenerateSymmetricKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptSetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

							HeapFree(GetProcessHeap(), 0, pbIV);
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "HeapAlloc Failed");
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "Block length is longer than the provided IV length");
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptGetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

				HeapFree(GetProcessHeap(), 0, pbKeyObject);
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "HeapAlloc Failed");
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptGetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

		BCryptCloseAlgorithmProvider(hAesAlg, 0);
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptOpenAlgorithmProvider Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

	if (ntStatusMsg)
		free(ntStatusMsg);

	if (freeMethod)
		free(myMethodDesc);

	return rtn;
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShNewKey(JNIEnv* env, jobject caller)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	unsigned int keyCap = 1024;
	char* key = (char*)malloc(keyCap);
	jstring jK;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHNEWKEY, "");

	if ((rtn = ShNewKey(key, &keyCap, &errId, &errMsgLen)) == SUCCESS)
		rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, key, &jK);

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	free(key);
	if (freeMethod)
		free(myMethodDesc);

	return jK;
}

int reverse(char* in, char* out, unsigned int* sz)
{
	unsigned int len = strlen(in);

	memset(out, 0, *sz);

	for (unsigned int i = 0; i < *sz && len > 0; i++)
		out[i] = in[len-- - 1];

	*sz = strlen(out) + 1;

	return len > 0 ? 2 : 0;
}

int shinit(char* methodDesc, int* errId, int* errMsgLen)
{
	int rtn = SUCCESS;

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
					if (!(AesBlockLen > sizeof(rgbIV)))
					{
						rtn = SUCCESS;
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "Block length is longer than the provided IV length");
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "BCryptGetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "BCryptGetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

			if (!rtn == SUCCESS)
			{
				BCryptCloseAlgorithmProvider(hAesAlg, 0);
				hAesAlg = NULL;
			}

		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "BCryptOpenAlgorithmProvider Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

		free(ntStatusMsg);
	}

	return rtn;
}

int shImportKey(char* methodDesc, int* errId, int* errMsgLen, char* key, BCRYPT_KEY_HANDLE* hKey, PBYTE* keyObj)
{
	int rtn = FAILURE;

	if (shinit(methodDesc, errId, errMsgLen) == SUCCESS)
	{
		if ((*keyObj = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesObjectSize)) != NULL)
		{
			NTSTATUS status;
			char* ntStatusMsg = NULL;
			PBYTE pbBlob = NULL;
			DWORD cbBlob = base64Decode(key, &pbBlob);

			if ((status = BCryptImportKey(hAesAlg, NULL, BCRYPT_OPAQUE_KEY_BLOB, hKey, *keyObj, AesObjectSize, pbBlob, cbBlob, 0)) == 0)
				rtn = SUCCESS;
			else
				rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "BCryptImportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

			free(ntStatusMsg);
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, methodDesc, "HeapAlloc Failed");
	}

	return rtn;
}

int shfinit()
{
	return hAesAlg == NULL ? SUCCESS : (BCryptCloseAlgorithmProvider(&hAesAlg, 0) == 0 ? SUCCESS : FAILURE);
}


extern "C" __declspec(dllexport) int __cdecl ShOut(char* key, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	BCRYPT_KEY_HANDLE hKey = NULL;
	PBYTE keyObj = NULL;

	if (strcmp(en, "") == 0)
	{
		memset(pl, 0, *plCap);
		*plCap = 1;
		rtn = SUCCESS;
	}
	else
	{
		char* myMethodDesc = NULL;
		BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT, "");

		if (shImportKey(myMethodDesc, errId, errMsgLen, key, &hKey, &keyObj) == SUCCESS)
		{
			PBYTE pbIV = NULL;

			// Allocate a buffer for the IV. The buffer is consumed during the encrypt/decrypt process.
			if ((pbIV = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesBlockLen)) != NULL)
			{
				NTSTATUS status = 0;
				char* ntStatusMsg = NULL;
				PBYTE decryptedText = NULL;
				DWORD decryptedTextSize = 0;
				PBYTE cipherText = NULL;
				DWORD cipherTextSize = 0;

				memcpy(pbIV, rgbIV, AesBlockLen);

				cipherTextSize = base64Decode(en, &cipherText);

				// Get the output buffer size.
				if ((status = BCryptDecrypt(hKey, cipherText, cipherTextSize, NULL, pbIV, AesBlockLen, NULL, 0, &decryptedTextSize, BCRYPT_BLOCK_PADDING)) == 0)
				{
					if ((decryptedText = (PBYTE)HeapAlloc(GetProcessHeap(), 0, decryptedTextSize)) != NULL)
					{
						DWORD cbData = 0;

						if ((status = BCryptDecrypt(hKey, cipherText, cipherTextSize, NULL, pbIV, AesBlockLen, decryptedText, decryptedTextSize, &cbData, BCRYPT_BLOCK_PADDING)) == 0)
						{
							if (decryptedTextSize <= *plCap)
							{
								memset(pl, 0, *plCap);
								memcpy(pl, decryptedText, decryptedTextSize);

								*plCap = decryptedTextSize + 1;

								rtn = SUCCESS;
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "Supplied buffer is too small");

							rtn = SUCCESS;
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptDecrypt#2 Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

						HeapFree(GetProcessHeap(), 0, decryptedText);
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "HeapAlloc Failed");
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptDecrypt#1 Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

				free(cipherText);

				HeapFree(GetProcessHeap(), 0, pbIV);
				free(ntStatusMsg);
			}

			BCryptDestroyKey(hKey);
			HeapFree(GetProcessHeap(), 0, keyObj);
		}

		if (freeMethod)
			free(myMethodDesc);

		//reverse(en, pl, plCap);
	}

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShOut_OLD(char* key, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	BCRYPT_ALG_HANDLE   hAesAlg = NULL;
	NTSTATUS status = 0;
	char* ntStatusMsg = NULL;

	char* myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT, "");

	// Open an algorithm handle.
	if ((status = BCryptOpenAlgorithmProvider(&hAesAlg, BCRYPT_AES_ALGORITHM, NULL, 0)) == 0)
	{
		BCRYPT_KEY_HANDLE	hKey = NULL;
		DWORD				cbData = 0;
		DWORD				cbKeyObject = 0;
		PBYTE				pbKeyObject = NULL;

		// Calculate the size of the buffer to hold the KeyObject.
		if ((status = BCryptGetProperty(hAesAlg, BCRYPT_OBJECT_LENGTH, (PBYTE)&cbKeyObject, sizeof(DWORD), &cbData, 0)) == 0)
		{
			// Allocate the key object on the heap.
			if ((pbKeyObject = (PBYTE)HeapAlloc(GetProcessHeap(), 0, cbKeyObject)) != NULL)
			{
				PBYTE pbBlob = NULL;
				DWORD cbBlob = 0;

				cbBlob = base64Decode(key, &pbBlob);

				if ((status = BCryptImportKey(hAesAlg, NULL, BCRYPT_OPAQUE_KEY_BLOB, &hKey, pbKeyObject, cbKeyObject, pbBlob, cbBlob, 0)) == 0)
				{
					BCryptDestroyKey(hKey);

					HeapFree(GetProcessHeap(), 0, pbBlob);
					
					logger->Log(NULL, LOG_WARNING, 0, 0, errId, errMsgLen, myMethodDesc, "Success!");

					rtn = SUCCESS;
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptImportKey Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

				HeapFree(GetProcessHeap(), 0, pbKeyObject);
			}
			else
				rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "HeapAlloc Failed");
		}
		else
			rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptGetProperty Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

		BCryptCloseAlgorithmProvider(hAesAlg, 0);
	}
	else
		rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptOpenAlgorithmProvider Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

	if (ntStatusMsg)
		free(ntStatusMsg);

	if (freeMethod)
		free(myMethodDesc);

	reverse(en, pl, plCap);

	return rtn;
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShOut(JNIEnv* env, jobject caller, jstring jKey, jstring jEn)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* key = NULL;
	jstring jPl;

	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jKey, &key)) == SUCCESS)
	{
		char* en = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jEn, &en)) == SUCCESS)
		{
			unsigned int sz = strlen(en) + 1;
			char* pl = (char*)malloc(sz);

			/*
			while ((rtn = reverse(en, pl, &sz) == 2))
			{
				sz *= 2;
				pl = (char*)realloc(pl, sz);
			}
			*/

			if ((rtn = ShOut(key, en, pl, &sz, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, pl, &jPl);

			free(pl);
			free(en);
		}

		free(key);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jPl;
}

extern "C" __declspec(dllexport) int __cdecl ShIn(char* key, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	int rtn = FAILURE;
	BCRYPT_KEY_HANDLE hKey = NULL;
	PBYTE keyObj = NULL;

	if (strcmp(pl, "") == 0)
	{
		memset(en, 0, *enCap);
		*enCap = 1;
		rtn = SUCCESS;
	}
	else
	{
		char* myMethodDesc = NULL;
		BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN, "");

		if (shImportKey(myMethodDesc, errId, errMsgLen, key, &hKey, &keyObj) == SUCCESS)
		{
			PBYTE pbIV = NULL;

			// Allocate a buffer for the IV. The buffer is consumed during the encrypt/decrypt process.
			if ((pbIV = (PBYTE)HeapAlloc(GetProcessHeap(), 0, AesBlockLen)) != NULL)
			{
				NTSTATUS status = 0;
				char* ntStatusMsg = NULL;
				PBYTE cipherText = NULL;
				DWORD cipherTextSize = 0;
				DWORD plainTextSize = strlen(pl) + 1;

				memcpy(pbIV, rgbIV, AesBlockLen);

				// Get the output buffer size.
				if ((status = BCryptEncrypt(hKey, (PBYTE)pl, plainTextSize, NULL, pbIV, AesBlockLen, NULL, 0, &cipherTextSize, BCRYPT_BLOCK_PADDING)) == 0)
				{
					if ((cipherText = (PBYTE)HeapAlloc(GetProcessHeap(), 0, cipherTextSize)) != NULL)
					{
						DWORD cbData = 0;

						if ((status = BCryptEncrypt(hKey, (PBYTE)pl, plainTextSize, NULL, pbIV, AesBlockLen, cipherText, cipherTextSize, &cbData, BCRYPT_BLOCK_PADDING)) == 0)
						{
							char* base64Encoded = base64Encode(cipherText, cipherTextSize);
							size_t base64EncodedLen = strlen(base64Encoded);

							if (base64EncodedLen < *enCap)
							{
								memset(en, 0, *enCap);
								memcpy(en, base64Encoded, base64EncodedLen);

								*enCap = base64EncodedLen + 1;

								rtn = SUCCESS;
							}
							else
								rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "Supplied buffer is too small");

							free(base64Encoded);
						}
						else
							rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptDecrypt#2 Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));
					}
					else
						rtn = logger->Log(NULL, LOG_ERROR, GetLastError(), ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "HeapAlloc Failed");
				}
				else
					rtn = logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, errId, errMsgLen, myMethodDesc, "BCryptDecrypt#1 Failed - %s", ntStatusMsg = logger->GetNTStatusMsg(status));

				HeapFree(GetProcessHeap(), 0, pbIV);
				free(ntStatusMsg);
			}

			BCryptDestroyKey(hKey);
			HeapFree(GetProcessHeap(), 0, keyObj);
		}

		if (freeMethod)
			free(myMethodDesc);

		//reverse(pl, en, enCap);
	}

	return rtn;
}

extern "C" __declspec(dllexport) int __cdecl ShInOLD(char* pw, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	return reverse(pl, en, enCap);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShIn(JNIEnv* env, jobject caller, jstring jKey, jstring jPl)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* key = NULL;
	jstring jEn;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jKey, &key)) == SUCCESS)
	{
		char* pl = NULL;

		if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jPl, &pl)) == SUCCESS)
		{
			unsigned int sz = 256;
			char* en = (char*)malloc(sz);

			if ((rtn = ShIn(key, pl, en, &sz, &errId, &errMsgLen)) == SUCCESS)
				rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, en, &jEn);

			free(en);
			free(pl);
		}

		free(key);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jEn;
}