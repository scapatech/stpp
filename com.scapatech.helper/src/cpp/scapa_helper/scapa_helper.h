#ifndef __SCAPA_HELPER__
#define __SCAPA_HELPER__

extern "C"
{
	#include "component.h"
	#include "system.h"
}
#include "jni.h" //"..\..\..\sun\jdk_1_5_0_09\include\jni.h"
#include <windows.h>
#include <direct.h>
#include <sys/timeb.h>
#include <time.h>
#include <io.h>
#include <errno.h>

HMODULE					m_jvm_lib;
JavaVM*					m_p_jvm;
BOOL					m_jvm_loaded;
CRITICAL_SECTION		m_critical_1;

typedef jint (WINAPI *JNI_CreateJavaVM_t)(JavaVM** pp_vm, void** pp_env, void *p_args);
JNI_CreateJavaVM_t		m_pf_create_jvm;

#ifndef SE_STRING_CHARS
#define SE_STRING_CHARS(p) ((*(SE_STRING *)(p)).data)
#endif

#ifndef NEW_STRING_TOO_SMALL
#define NEW_STRING_TOO_SMALL	-2
#endif

#ifndef NEW_STRING_ARRAY_TOO_SMALL
#define NEW_STRING_ARRAY_TOO_SMALL	-3
#endif

//
//These are the functions that are exported for general use.
//
/***********************************************************************************/
/***********************************************************************************/
/***********************************************************************************/
#ifdef SCAPA_HELPER

extern "C" BOOL __declspec(dllexport) StringReplace(void*				p_engine,
													signed char*		p_buffy,
													const signed char	old_char,
													const signed char	new_char);

extern "C" BOOL __declspec(dllexport) StringCharAt(void*					p_engine,
												   const signed char*		p_buffy,
												   const long				index,
												   signed char*				p_char);

extern "C" BOOL __declspec(dllexport) StringRemove(void*				p_engine,
												   signed char*			p_buffy,
												   const signed char*	p_remove_string,
												   const long			case_insensitive);

extern "C" BOOL __declspec(dllexport) StringParse(void*					p_engine,
												  const signed char*	p_search,
												  const signed char*	p_start_reg_exp,
												  const signed char*	p_end_reg_exp,
												  const long			occurrence,
												  const long			case_insensitive,
												  const signed int		args_count,
												  const SE_REFER*		p_args);

extern "C" BOOL __declspec(dllexport) StringParse2(void*				p_engine,
												   const signed char*	p_search,
												   const signed char*	p_reg_exp,												  
												   const long			group,
												   const long			occurrence,
												   const long			case_insensitive,
												   const signed int		args_count,
												   const SE_REFER*		p_args);

extern "C" BOOL __declspec(dllexport) StringReplace2(void*				p_engine,
													 signed char*		p_buffy,
													 const signed char*	p_remove_string,
													 const signed char*	p_replacement_string,
													 const long			case_insensitive);


extern "C" BOOL __declspec(dllexport) StringReplace3(void*				p_engine,
													 signed char*		p_buffy,
													 unsigned int*		capacity,
													 const signed char* p_remove_string,
													 const signed char* p_replacement_string,
													 BOOL				ignoreCase);

extern "C" BOOL __declspec(dllexport) StringParse4(void* p_engine, const char* source, const char* regex, int* occurrence, char** resultBuffers, int* resultBufferSizes, int* matchingGroupCount);

extern "C" BOOL __declspec(dllexport) Gunzip(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity);

extern "C" BOOL __declspec(dllexport) EncodeBase64(const char* source, char* encoded, unsigned int* capacity);

extern "C" BOOL __declspec(dllexport) DecodeBase64(const char* source, char* decoded, unsigned int* capacity);

extern "C" BOOL __declspec(dllexport) JSONQuery(const char* source, char* query, char* result, unsigned int* capacity, char** err, BOOL debug);

extern "C" BOOL __declspec(dllexport) CurrentTime(	char*		p_result,
													const char*	format);

extern "C" BOOL __declspec(dllexport) CurrentUnixTime(char*	p_result);

extern "C" BOOL __declspec(dllexport) CurrentUnixTimeMillis(char* p_result);

extern "C" BOOL __declspec(dllexport) LogToCBE(	SE_HANDLE *handle,
												const char*	msg);

extern "C" BOOL __declspec(dllexport) SetStppdbProperty(SE_HANDLE *handle,
														const char *name,
														const char *value,
														BOOL standard);

extern "C" BOOL __declspec(dllexport) GenerateRandomAlphanumericString(char* p_result, int length);

extern "C" BOOL  __declspec(dllexport) checkDir(char* dir);
extern "C" BOOL  __declspec(dllexport) createFile(const char* file, const char* content);
extern "C" BOOL  __declspec(dllexport) deleteFile(const char* file);
extern "C" LPSTR __declspec(dllexport) trim(char* str);
extern "C" void  __declspec(dllexport) trim2(char* str, char** trm);
extern "C" LPSTR __declspec(dllexport) truncate(char* str, unsigned int limit);
extern "C" LPSTR __declspec(dllexport) percentEncode(char* str);
extern "C" LPSTR __declspec(dllexport) urlEncode(char *nocoded, BOOL url);
extern "C" LPSTR __declspec(dllexport) urlDecode(char *encoded);
extern "C" LPSTR __declspec(dllexport) base64Encode(const unsigned char *text, size_t inlen);
extern "C" size_t __declspec(dllexport) base64Decode(const char *data, unsigned char **out);

extern "C" BOOL __declspec(dllexport) gunzip(void*					p_engine,
											 const signed char*		p_u1,
											 const int				used,
											 char*					p_rtn,
											 const int				size);

extern "C" BOOL __declspec(dllexport) StringParse3(void*				p_engine,
												   const signed char*	p_search,
												   const signed char*	p_reg_exp,												  
												   const long			group,
												   const long			occurrence,
												   const long			case_insensitive,
												   const signed int		args_count,
												   signed char**		pp_args,
												   const signed int*	p_sizes);

extern "C" BOOL __declspec(dllexport) CompareURLs(void*					p_engine,
												  const signed char*	p_u1,
												  const signed char*	p_u2);

extern "C" BOOL __declspec(dllexport) GetHost(void*					p_engine,				 
											  const signed char*	p_u1,
											  signed char*			p_u2,
											  const signed int		size);

extern "C" BOOL __declspec(dllexport) GetPort(void*					p_engine,				 
											  const signed char*	p_u1,
											  signed char*			p_u2,
											  const signed int		size);

/***********************************************************************************/
/***********************************************************************************/
/***********************************************************************************/

//
//These are the imported functions (implemented in another library).
//
/***********************************************************************************/
/***********************************************************************************/
/***********************************************************************************/

extern "C" __declspec(dllimport) bool BoostRegexReplace(const char* source, char* replaced, unsigned int* capacity, char* regex, char* replacement, bool ignoreCase);

extern "C" __declspec(dllimport) bool BoostRegexSearch(const char* source, const char* regex, int* occurrence, char** resultBuffers, int* resultBufferSizes, int* matchingGroupCount);

extern "C" __declspec(dllimport) bool BoostGunzip(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity);

extern "C" __declspec(dllimport) BOOL BoostJSONQuery(const char* source, char* query, char* result, unsigned int* capacity, char** err, BOOL debug);

extern "C" __declspec(dllimport) bool BoostEncodeBase64(const char* source, char* encoded, unsigned int* capacity);	// Dodgy
extern "C" __declspec(dllimport) bool BoostDecodeBase64(const char* source, char* decoded, unsigned int* capacity);	// Dodgy

extern "C" __declspec(dllimport) char* BoostBase64Encode(const unsigned char *text, size_t inlen);	// Good
extern "C" __declspec(dllimport) size_t BoostBase64Decode(const char *data, unsigned char **out);	// Good

/***********************************************************************************/
/***********************************************************************************/
/***********************************************************************************/

#endif

BOOL JavaExceptionCheck(JNIEnv* p_jni_env);

BOOL JavaStringReplace(void*					p_engine,
					   JNIEnv*				p_jni_env,
					   signed char*			p_buffy,
					   const signed char	old_char,
					   const signed char	new_char);

BOOL JavaStringCharAt(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  const signed char*	p_buffy,
					  const long			index,
					  signed char*			p_char);

BOOL JavaStringRemove(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  signed char*			p_buffy,
					  const signed char*	p_remove_string,
					  const long			case_insensitive);

BOOL JavaStringParse(void*					p_engine,
					 JNIEnv*				p_jni_env,
					 const signed char*		p_search,
					 const signed char*		p_start_reg_exp,
					 const signed char*		p_end_reg_exp,
					 const long				occurrence,
					 const long				case_insensitive,
					 const signed int		args_count,
					 const SE_REFER*		p_args);

BOOL JavaStringParse2(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  const signed char*	p_search,
					  const signed char*	p_reg_exp,
					  const long			group,
					  const long			occurrence,
					  const long			case_insensitive,
					  const signed int		args_count,
					  const SE_REFER*		p_args);

BOOL JavaStringReplace2(void*				p_engine,
						JNIEnv*				p_jni_env,
						signed char*		p_buffy,
						const signed char*	p_remove_string,
						const signed char*	p_replacement_string,
						const long			case_insensitive);

BOOL Javagunzip(void*					p_engine,
				JNIEnv*					p_jni_env,
				const signed char*		p_u1,
				const int				used,
				char*					p_rtn,
				const int				size);

BOOL GC(void*	p_engine,
		JNIEnv* p_jni_env);

BOOL LoadJVM(void*	p_engine);

BOOL JavaStringParse3(void*					p_engine,
					  JNIEnv*				p_jni_env,
					  const signed char*	p_search,
					  const signed char*	p_reg_exp,
					  const long			group,
					  const long			occurrence,
					  const long			case_insensitive,
					  const signed int		args_count,
					  signed char**			pp_args,
					  const signed int*		p_sizes);

BOOL JavaCompareURLs(void*					p_engine,
					 JNIEnv*				p_jni_env,
					 const signed char*		p_u1,
					 const signed char*		p_u2);

BOOL JavaGetHost(void*					p_engine,
				 JNIEnv*				p_jni_env,
				 const signed char*		p_u1,
				 signed char*			p_u2,
				 const signed int		size);

BOOL JavaGetPort(void*					p_engine,
				 JNIEnv*				p_jni_env,
				 const signed char*		p_u1,
				 signed char*			p_u2,
				 const signed int		size);

#endif