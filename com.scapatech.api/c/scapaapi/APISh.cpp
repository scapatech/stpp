#include "scapaapi.hpp"

static CK_MECHANISM_TYPE	cipherMech = CKM_DES_CBC_PAD;
static PK11SlotInfo*		slot = NULL;
static PK11SymKey*			SymKey = NULL;
static SECItem*				SecParam = NULL;

unsigned char gKey[] = { 0xe8, 0xa7, 0x7c, 0xe2, 0x05, 0x63, 0x6a, 0x31 };
unsigned char gIV[] = { 0xe4, 0xbb, 0x3b, 0xd3, 0xc3, 0x71, 0x2e, 0x58 };

void logPRError(char* methodDesc, char* msg, PRErrorCode err)
{
	if (err)
	{
		char* errtxt = (char*)malloc(32);
		int len = PR_GetErrorTextLength();

		if (len > 0)
		{
			errtxt = (char*)realloc(errtxt, len + 1);
			memset(errtxt, len + 1, 0);

			PR_GetErrorText(errtxt);
		}
		else
			sprintf(errtxt, "No error msg available");

		printf("%s - Error:%d (%s) - %s.\n", msg, PR_GetError(), PR_ErrorToName(err), errtxt);

		free(errtxt);
	}
	else
		printf(msg);
}

void finaliseCipherMech()
{
	if (SecParam != NULL)
	{
		SECITEM_FreeItem(SecParam, PR_TRUE);
		SecParam = NULL;
	}

	if (SymKey != NULL)
	{
		PK11_FreeSymKey(SymKey);
		SymKey = NULL;
	}

	if (slot != NULL)
	{
		PK11_FreeSlot(slot);
		slot = NULL;
	}

	NSS_Shutdown();
}

BOOL initialiseCipherMech()
{
	BOOL success = FALSE;

	if (NSS_NoDB_Init(".") == SECSuccess)
	{
		if ((slot = PK11_GetBestSlot(cipherMech, NULL)) != NULL)
		{
			SECItem		keyItem;

			keyItem.type = siBuffer;
			keyItem.data = gKey;
			keyItem.len = sizeof(gKey);

			if ((SymKey = PK11_ImportSymKey(slot, cipherMech, PK11_OriginUnwrap, CKA_ENCRYPT, &keyItem, NULL)) != NULL)
			{
				SECItem		ivItem;

				ivItem.type = siBuffer;
				ivItem.data = gIV;
				ivItem.len = sizeof(gIV);

				if ((SecParam = PK11_ParamFromIV(cipherMech, &ivItem)) != NULL)
				{
					success = TRUE;
				}
			}
		}

		if (!success)
			finaliseCipherMech();
	}

	return success;
}

void encryption()
{
	BOOL initialised = initialiseCipherMech();

	fprintf(stderr, "CipherMech Initialized - %s\n", initialised ? "TRUE" : "FALSE");

	if (initialised)
	{
		PK11Context*	EncContext = NULL;
		SECStatus		rv1, rv2;
		unsigned char	data[1024], buf1[1024], buf2[1024];
		int				result_len, tmp1_outlen, tmp2_outlen;

		// The data we'll encrypt and decrypt
		strcpy((char*)data, "Wibble Wobble Woo Encrypt me!");
		fprintf(stderr, "Clear Data: %s\n", data);

		// If using the same key and iv over and over, stuff before this section and after this section needs to be done only ONCE

		// ENCRYPT data into buf1. buf1 len must be at least (data len + 8)
		tmp1_outlen = tmp2_outlen = 0;

		/* Create cipher context */
		EncContext = PK11_CreateContextBySymKey(cipherMech, CKA_ENCRYPT, SymKey, SecParam);
		rv1 = PK11_CipherOp(EncContext, buf1, &tmp1_outlen, sizeof(buf1), data, strlen((char*)data) + 1);
		rv2 = PK11_DigestFinal(EncContext, buf1 + tmp1_outlen, (unsigned int*)&tmp2_outlen, sizeof(buf1) - tmp1_outlen);
		PK11_DestroyContext(EncContext, PR_TRUE);
		result_len = tmp1_outlen + tmp2_outlen;

		if (rv1 == SECSuccess && rv2 == SECSuccess)
		{
			fprintf(stderr, "Encrypted Data: ");
			for (int i = 0; i < result_len; i++)
				fprintf(stderr, "%02x ", buf1[i]);
			fprintf(stderr, "\n");

			/* DECRYPT buf1 into buf2. buf2 len must be atleast buf1 len */
			tmp1_outlen = tmp2_outlen = 0;

			/* Create cipher context */
			EncContext = PK11_CreateContextBySymKey(cipherMech, CKA_DECRYPT, SymKey, SecParam);
			rv1 = PK11_CipherOp(EncContext, buf2, &tmp1_outlen, sizeof(buf2), buf1, result_len);
			rv2 = PK11_DigestFinal(EncContext, buf2 + tmp1_outlen, (unsigned int*)&tmp2_outlen, result_len - tmp1_outlen);
			PK11_DestroyContext(EncContext, PR_TRUE);
			result_len = tmp1_outlen + tmp2_outlen;

			if (rv1 == SECSuccess && rv2 == SECSuccess)
			{
				fprintf(stderr, "Decrypted Data: %s\n", buf2);
			}
		}

		finaliseCipherMech();
	}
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

extern "C" __declspec(dllexport) int __cdecl ShOut(char* pw, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen)
{
	return reverse(en, pl, plCap);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShOut(JNIEnv* env, jobject caller, jstring jPw, jstring jEn)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* en = NULL;
	jstring jPl;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHOUT, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jEn, &en)) == SUCCESS)
	{
		unsigned int sz = strlen(en) + 1;
		char* pl = (char*)malloc(sz);

		while ((rtn = reverse(en, pl, &sz) == 2))
		{
			sz *= 2;
			pl = (char*)realloc(pl, sz);
		}

		if (rtn == 0)
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, pl, &jPl);

		free(pl);
		free(en);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jPl;
}

extern "C" __declspec(dllexport) int __cdecl ShIn(char* pw, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen)
{
	return reverse(pl, en, enCap);
}
extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_japi_ScapaJapi_jniShIn(JNIEnv* env, jobject caller, jstring jPw, jstring jPl)
{
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	char* pl = NULL;
	jstring jEn;
	char *myMethodDesc = NULL;
	BOOL freeMethod = constructMethodDesc(&myMethodDesc, NULL, 0, 0, SCAPAAPI__SHIN, "");

	if ((rtn = Java2NativeString(&errId, &errMsgLen, myMethodDesc, env, jPl, &pl)) == SUCCESS)
	{
		unsigned int sz = strlen(pl) + 1;
		char* en = (char*)malloc(sz);

		while ((rtn = reverse(pl, en, &sz) == 2))
		{
			sz *= 2;
			en = (char*)realloc(en, sz);
		}

		if (rtn == 0)
			rtn = Native2JavaString(&errId, &errMsgLen, myMethodDesc, env, en, &jEn);

		free(en);
		free(pl);
	}

	ThrowException(myMethodDesc, env, rtn, errId, errMsgLen);

	if (freeMethod)
		free(myMethodDesc);

	return jEn;
}
