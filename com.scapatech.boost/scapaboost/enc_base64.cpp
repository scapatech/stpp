#include "stdafx.h"
#include "jni.h"
#include "utilities_java.h"

const char b64_alphabet[] = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=";

/* DECODE_B64: decodes a valid base64 character. */
#define DECODE_B64(ch) ((ch) >= 'a' ? ((ch) + 26 - 'a') : \
                       ((ch) >= 'A' ? ((ch) - 'A') : \
                       ((ch) >= '0' ? ((ch) + 52 - '0') : \
                       ((ch) == '+' ? 62 : 63))))

static inline bool is_base64(BYTE c)
{
	return (isalnum(c) || (c == '+') || (c == '/'));
}

extern "C" __declspec(dllexport) char* BoostBase64Encode(const unsigned char *input, size_t inlen)
{
	// The tricky thing about this is doing the padding at the end,
	// doing the bit manipulation requires a bit of concentration only

	char *output, *point;
	size_t outlen;

	// Use 'buffer' to store the output. Work out how big it should be...
	// This must be a multiple of 4 bytes */

	outlen = (inlen * 4) / 3;
	if ((inlen % 3) > 0) /* got to pad */
		outlen += 4 - (inlen % 3);

	output = (char*)malloc(outlen + 1); /* +1 for the \0 */

	// now do the main stage of conversion, 3 bytes at a time,
	// leave the trailing bytes (if there are any) for later

	for (point = output; inlen >= 3; inlen -= 3, input += 3)
	{
		*(point++) = b64_alphabet[(*input) >> 2];
		*(point++) = b64_alphabet[((*input) << 4 & 0x30) | (*(input + 1)) >> 4];
		*(point++) = b64_alphabet[((*(input + 1)) << 2 & 0x3c) | (*(input + 2)) >> 6];
		*(point++) = b64_alphabet[(*(input + 2)) & 0x3f];
	}

	// Now deal with the trailing bytes
	if (inlen > 0)
	{
		// We always have one trailing byte
		*(point++) = b64_alphabet[(*input) >> 2];
		*(point++) = b64_alphabet[(((*input) << 4 & 0x30) | (inlen == 2 ? (*(input + 1)) >> 4 : 0))];
		*(point++) = (inlen == 1 ? '=' : b64_alphabet[(*(input + 1)) << 2 & 0x3c]);
		*(point++) = '=';
	}

	// Null-terminate
	*point = '\0';

	return output;
}

extern "C" __declspec(dllexport) size_t BoostBase64Decode(const char *input, unsigned char **output)
{
	char methodDesc[] = "BoostBase64Decode";
	bool valid = true;
	size_t outSize = 0;

	if (input != NULL && strcmp(input, ""))
	{
		int inLen = strlen(input);

		if (valid = inLen > 1)
		{
			unsigned char* outp = *output = (unsigned char*)realloc(*output, (inLen * 3 / 4) + 4);
			int i = 0;
			int in_ = 0;
			BYTE quadruplet[4];

			// First loop through the input string, decoding each consecutive block of 4 Base64 (6 bit) characters into 3 real (8 bit) characters
			
			while (inLen-- && (input[in_] != '=') && (valid = is_base64(input[in_])))
			{
				quadruplet[i++] = input[in_++];

				if (i == 4)
				{
					for (i = 0; i < 4; i++)
						quadruplet[i] = DECODE_B64(quadruplet[i]);

					*outp++ = (quadruplet[0] << 2) + ((quadruplet[1] & 0x30) >> 4);
					*outp++ = ((quadruplet[1] & 0xf) << 4) + ((quadruplet[2] & 0x3c) >> 2);
					*outp++ = ((quadruplet[2] & 0x3) << 6) + quadruplet[3];

					outSize += 3;

					i = 0;
				}
			}

			if (valid)
			{
				// Finally, deal with any dangling Base64 characters at the end (there may be 0, 2, or 3, but never 1)
				
				if (i > 0)
				{
					if (valid = i > 1)
					{
						int j = 0;

						for (j = i; j < 4; j++)
							quadruplet[j] = 0;

						for (j = 0; j < 4; j++)
							quadruplet[j] = DECODE_B64(quadruplet[j]);

						*outp++ = (quadruplet[0] << 2) + ((quadruplet[1] & 0x30) >> 4);
						*outp++ = ((quadruplet[1] & 0xf) << 4) + ((quadruplet[2] & 0x3c) >> 2);
						*outp++ = ((quadruplet[2] & 0x3) << 6) + quadruplet[3];

						outSize += i == 2 ? 1 : 2;
					}
					else
						printf("%s - Invalid input - Only 1 character left-over after splitting input into quadruplets\n", methodDesc);
				}
			}
			else
				printf("%s - Invalid input - Character '%c' at index %d is not a valid Base64 character\n", methodDesc, input[in_], in_);
		}
		else
			printf("%s - Invalid input '%s' (too short)\n", methodDesc, input);
	}

	if (!valid && *output)
	{
		free(*output);
		*output = NULL;
	}
	
	return valid ? outSize : 0;
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_utils_ScapaBoost_jniBoostBase64Encode(JNIEnv* env, jobject caller, jbyteArray jSource)
{
	jstring jResultString = NULL;
	jthrowable jniException = NULL;
	char* errMsg = NULL;

	jsize size = env->GetArrayLength(jSource);
	
	if (!(jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
	{
		jboolean isCopy;
		jbyte* source = env->GetByteArrayElements(jSource, &isCopy);

		if (!(jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
		{
			char* buf = BoostBase64Encode((const unsigned char*)source, size);

			jResultString = env->NewStringUTF(buf);

			jniException = env->ExceptionOccurred();	// Always check for exceptions after each JNI function.

			env->ReleaseByteArrayElements(jSource, source, JNI_ABORT);

			free(buf);
		}
	}

	throwBoostException(env, jniException, errMsg);	// Note: this function free's the errorMsg.

	return jResultString;
}

extern "C" JNIEXPORT jbyteArray JNICALL Java_com_scapatech_utils_ScapaBoost_jniBoostBase64Decode(JNIEnv* env, jobject caller, jstring jSource)
{
	jbyteArray jResultByteArray = NULL;
	jthrowable jniException = NULL;
	char* errMsg = NULL;
	jsize size = env->GetStringLength(jSource);

	if (!(jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
	{
		const char* source = (const char*)env->GetStringUTFChars(jSource, 0);	// Use JNI to convert the java json string to a native string.

		if (!(jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
		{
			jbyte* buf = (jbyte*)malloc(size + 1);

			size = BoostBase64Decode((const char*)source, (unsigned char**)&buf);

			jResultByteArray = env->NewByteArray(size);
			env->SetByteArrayRegion(jResultByteArray, 0, size, buf);

			jniException = env->ExceptionOccurred();	// Always check for exceptions after each JNI function.

			env->ReleaseStringUTFChars(jSource, source);

			free(buf);
		}
	}

	throwBoostException(env, jniException, errMsg); // Note: this function free's the errorMsg.

	return jResultByteArray;
}

