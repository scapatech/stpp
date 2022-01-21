#ifndef __JAVACONNECTOR__
#define __JAVACONNECTOR__
#include <jni.h>
#include "JavaClient.h"
#include "ArgList.h"

extern "C"
{
	#include "engineutils.h"
}


#define JVM_NOT_CREATED_YET 6664
#define JVM_CREATED_SUCCESSFULLY 6665
#define JVM_CATASTROPHIC_FAILURE 6666


#define GETBOOLEANARRAYELEMENT                               0
#define GETBYTEARRAYELEMENT                                  1
#define GETCHARARRAYELEMENT                                  2
#define GETDOUBLEARRAYELEMENT                                3
#define GETFLOATARRAYELEMENT                                 4
#define GETINTARRAYELEMENT                                   5
#define GETLONGARRAYELEMENT                                  6
#define GETOBJECTARRAYELEMENT                                7
#define GETSHORTARRAYELEMENT                                 8
#define CREATEBOOLEANARRAY                                   9
#define CREATEBYTEARRAY                                     10
#define CREATECHARARRAY                                     11
#define CREATEDOUBLEARRAY                                   12
#define CREATEFLOATARRAY                                    13
#define CREATEINTARRAY                                      14
#define CREATELONGARRAY                                     15
#define CREATEOBJECTARRAY                                   16
#define CREATESHORTARRAY                                    17
#define SETBOOLEANARRAYELEMENT                              18
#define SETBYTEARRAYELEMENT                                 19
#define SETCHARARRAYELEMENT                                 20
#define SETDOUBLEARRAYELEMENT                               21
#define SETFLOATARRAYELEMENT                                22
#define SETINTARRAYELEMENT                                  23
#define SETLONGARRAYELEMENT                                 24
#define SETOBJECTARRAYELEMENT                               25
#define SETSHORTARRAYELEMENT                                26
#define CALLBOOLEANFUNCTION                                 27
#define CALLBYTEFUNCTION                                    28
#define CALLCHARFUNCTION                                    29
#define CALLDOUBLEFUNCTION                                  30
#define CALLFLOATFUNCTION                                   31
#define CALLINTFUNCTION                                     32
#define CALLLONGFUNCTION                                    33
#define CALLOBJECTFUNCTION                                  34
#define CALLSHORTFUNCTION                                   35
#define CALLSTATICBOOLEANFUNCTION                           36
#define CALLSTATICBYTEFUNCTION                              37
#define CALLSTATICCHARFUNCTION                              38
#define CALLSTATICDOUBLEFUNCTION                            39
#define CALLSTATICFLOATFUNCTION                             40
#define CALLSTATICINTFUNCTION                               41
#define CALLSTATICLONGFUNCTION                              42
#define CALLSTATICOBJECTFUNCTION                            43
#define CALLSTATICSHORTFUNCTION                             44
#define CALLSTATICVOIDFUNCTION                              45
#define CALLVOIDFUNCTION                                    46
#define CLEANUP                                             47
#define CREATEOBJECT                                        48
#define RESETOBJECT                                         49
#define GETBOOLEANFIELD                                     50
#define GETSTATICBOOLEANFIELD                               51
#define GETBYTEFIELD                                        52
#define GETSTATICBYTEFIELD                                  53
#define GETCHARFIELD                                        54
#define GETSTATICCHARFIELD                                  55
#define GETDOUBLEFIELD                                      56
#define GETSTATICDOUBLEFIELD                                57
#define GETFLOATFIELD                                       58
#define GETSTATICFLOATFIELD                                 59
#define GETINTFIELD                                         60
#define GETSTATICINTFIELD                                   61
#define GETLONGFIELD                                        62
#define GETSTATICLONGFIELD                                  63
#define GETOBJECTFIELD                                      64
#define GETSTATICOBJECTFIELD                                65
#define GETSHORTFIELD                                       66
#define GETSTATICSHORTFIELD                                 67
#define SETBOOLEANFIELD                                     68
#define SETSTATICBOOLEANFIELD                               69
#define SETBYTEFIELD                                        70
#define SETSTATICBYTEFIELD                                  71
#define SETCHARFIELD                                        72
#define SETSTATICCHARFIELD                                  73
#define SETDOUBLEFIELD                                      74
#define SETSTATICDOUBLEFIELD                                75
#define SETFLOATFIELD                                       76
#define SETSTATICFLOATFIELD                                 77
#define SETINTFIELD                                         78
#define SETSTATICINTFIELD                                   79
#define SETLONGFIELD                                        80
#define SETSTATICLONGFIELD                                  81
#define SETOBJECTFIELD                                      82
#define SETSTATICOBJECTFIELD                                83
#define SETSHORTFIELD                                       84
#define SETSTATICSHORTFIELD                                 85
#define CREATESTRING                                        86
#define GARBAGECOLLECTION                                   87
#define MEMORYSAVINGON                                      88
#define MEMORYSAVINGOFF                                     89
#define PRINTBOOLEAN                                        90
#define PRINTBYTE                                           91
#define PRINTCHAR16                                         92
#define PRINTDOUBLE                                         93
#define PRINTFLOAT                                          94
#define PRINTINT                                            95
#define PRINTLONG                                           96
#define PRINTSHORT                                          97
#define PRINTSTRING                                         98
#define STARTLOOP                                           99
#define STARTUP                                            100
#define CHECKOBJECTAGAINSTSIGNATURE                        101
#define __CREATECOMPLEX                                    102
#define ENDMAINLOOPONFIRSTFAIL								666
#define CONVERT_JAVA_STRING_TO_STRING						777
#define ERROR_JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING	10777
#define ERROR_ENDMAINLOOPONFIRSTFAIL						10666
#define ERROR_GETBOOLEANARRAYELEMENT                       103
#define ERROR_GETBYTEARRAYELEMENT                          104
#define ERROR_GETCHARARRAYELEMENT                          105
#define ERROR_GETDOUBLEARRAYELEMENT                        106
#define ERROR_GETFLOATARRAYELEMENT                         107
#define ERROR_GETINTARRAYELEMENT                           108
#define ERROR_GETLONGARRAYELEMENT                          109
#define ERROR_GETOBJECTARRAYELEMENT                        110
#define ERROR_GETSHORTARRAYELEMENT                         111
#define ERROR_CREATEBOOLEANARRAY                           112
#define ERROR_CREATEBYTEARRAY                              113
#define ERROR_CREATECHARARRAY                              114
#define ERROR_CREATEDOUBLEARRAY                            115
#define ERROR_CREATEFLOATARRAY                             116
#define ERROR_CREATEINTARRAY                               117
#define ERROR_CREATELONGARRAY                              118
#define ERROR_CREATEOBJECTARRAY                            119
#define ERROR_CREATESHORTARRAY                             120
#define ERROR_SETBOOLEANARRAYELEMENT                       121
#define ERROR_SETBYTEARRAYELEMENT                          122
#define ERROR_SETCHARARRAYELEMENT                          123
#define ERROR_SETDOUBLEARRAYELEMENT                        124
#define ERROR_SETFLOATARRAYELEMENT                         125
#define ERROR_SETINTARRAYELEMENT                           126
#define ERROR_SETLONGARRAYELEMENT                          127
#define ERROR_SETOBJECTARRAYELEMENT                        128
#define ERROR_SETSHORTARRAYELEMENT                         129
#define ERROR_CALLBOOLEANFUNCTION                          130
#define ERROR_CALLBYTEFUNCTION                             131
#define ERROR_CALLCHARFUNCTION                             132
#define ERROR_CALLDOUBLEFUNCTION                           133
#define ERROR_CALLFLOATFUNCTION                            134
#define ERROR_CALLINTFUNCTION                              135
#define ERROR_CALLLONGFUNCTION                             136
#define ERROR_CALLOBJECTFUNCTION                           137
#define ERROR_CALLSHORTFUNCTION                            138
#define ERROR_CALLSTATICBOOLEANFUNCTION                    139
#define ERROR_CALLSTATICBYTEFUNCTION                       140
#define ERROR_CALLSTATICCHARFUNCTION                       141
#define ERROR_CALLSTATICDOUBLEFUNCTION                     142
#define ERROR_CALLSTATICFLOATFUNCTION                      143
#define ERROR_CALLSTATICINTFUNCTION                        144
#define ERROR_CALLSTATICLONGFUNCTION                       145
#define ERROR_CALLSTATICOBJECTFUNCTION                     146
#define ERROR_CALLSTATICSHORTFUNCTION                      147
#define ERROR_CALLSTATICVOIDFUNCTION                       148
#define ERROR_CALLVOIDFUNCTION                             149
#define ERROR_CLEANUP                                      150
#define ERROR_CREATEOBJECT                                 151
#define ERROR_RESETOBJECT                                  152
#define ERROR_GETBOOLEANFIELD                              153
#define ERROR_GETSTATICBOOLEANFIELD                        154
#define ERROR_GETBYTEFIELD                                 155
#define ERROR_GETSTATICBYTEFIELD                           156
#define ERROR_GETCHARFIELD                                 157
#define ERROR_GETSTATICCHARFIELD                           158
#define ERROR_GETDOUBLEFIELD                               159
#define ERROR_GETSTATICDOUBLEFIELD                         160
#define ERROR_GETFLOATFIELD                                161
#define ERROR_GETSTATICFLOATFIELD                          162
#define ERROR_GETINTFIELD                                  163
#define ERROR_GETSTATICINTFIELD                            164
#define ERROR_GETLONGFIELD                                 165
#define ERROR_GETSTATICLONGFIELD                           166
#define ERROR_GETOBJECTFIELD                               167
#define ERROR_GETSTATICOBJECTFIELD                         168
#define ERROR_GETSHORTFIELD                                169
#define ERROR_GETSTATICSHORTFIELD                          170
#define ERROR_SETBOOLEANFIELD                              171
#define ERROR_SETSTATICBOOLEANFIELD                        172
#define ERROR_SETBYTEFIELD                                 173
#define ERROR_SETSTATICBYTEFIELD                           174
#define ERROR_SETCHARFIELD                                 175
#define ERROR_SETSTATICCHARFIELD                           176
#define ERROR_SETDOUBLEFIELD                               177
#define ERROR_SETSTATICDOUBLEFIELD                         178
#define ERROR_SETFLOATFIELD                                179
#define ERROR_SETSTATICFLOATFIELD                          180
#define ERROR_SETINTFIELD                                  181
#define ERROR_SETSTATICINTFIELD                            182
#define ERROR_SETLONGFIELD                                 183
#define ERROR_SETSTATICLONGFIELD                           184
#define ERROR_SETOBJECTFIELD                               185
#define ERROR_SETSTATICOBJECTFIELD                         186
#define ERROR_SETSHORTFIELD                                187
#define ERROR_SETSTATICSHORTFIELD                          188
#define ERROR_CREATESTRING                                 189
#define ERROR_GARBAGECOLLECTION                            190
#define ERROR_MEMORYSAVINGON                               191
#define ERROR_MEMORYSAVINGOFF                              192
#define ERROR_PRINTBOOLEAN                                 193
#define ERROR_PRINTBYTE                                    194
#define ERROR_PRINTCHAR16                                  195
#define ERROR_PRINTDOUBLE                                  196
#define ERROR_PRINTFLOAT                                   197
#define ERROR_PRINTINT                                     198
#define ERROR_PRINTLONG                                    199
#define ERROR_PRINTSHORT                                   200
#define ERROR_PRINTSTRING                                  201
#define ERROR_STARTLOOP                                    202
#define ERROR_STARTUP                                      203
#define ERROR_CHECKOBJECTAGAINSTSIGNATURE                  204
#define ERROR___CREATECOMPLEX                              205
#define ERROR_CREATEJVM                                    206
#define ERROR_DESTROYJVM                                   207
#define ERROR_NO_FUNCTION_FOUND                            208
#define PREVIOUS_FAILURE                                   209
#define ERROR_DETACHCURRENTTHREAD                          210

//
// Beginning of standard functions
//
int getBooleanArrayElement( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jobject * array,
							jint * index,
							jboolean * value );

int getByteArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jbyte * value );

int getCharArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jchar * value );

int getDoubleArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jdouble * value );

int getFloatArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jfloat * value );

int getIntArrayElement( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * array,
						jint * index,
						jint * value );

int getLongArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jlong * value );

int getObjectArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jobject * value );

int getShortArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jshort * value );

int createBooleanArray( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jint *  length,
						jobject * created );

int createByteArray( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jint *  length,
					 jobject * created );

int createCharArray( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jint *  length,
					 jobject * created );

int createDoubleArray( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jint *  length,
					   jobject * created );

int createFloatArray( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jint *  length,
					  jobject * created );

int createIntArray( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jint *  length,
					jobject * created );

int createLongArray( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jint *  length,
					 jobject * created );

int createObjectArray( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jint *  length,
					   char * className,
					   jobject * created );

int createShortArray( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jint *  length,
					  jobject * created );

int setBooleanArrayElement( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jobject * array,
							jint * index,
							jboolean * newValue );

int setByteArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jbyte * newValue );

int setCharArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jchar * newValue );

int setDoubleArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jdouble * newValue );

int setFloatArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jfloat * newValue );

int setIntArrayElement( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * array,
						jint * index,
						jint * newValue );

int setLongArrayElement( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * array,
						 jint * index,
						 jlong * newValue );

int setObjectArrayElement( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jobject * array,
						   jint * index,
						   jobject * newValue );

int setShortArrayElement( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  jobject * array,
						  jint * index,
						  jshort * newValue );

int callBooleanFunction( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 jobject * pCaller,
						 jboolean * returnValue, 
						 char * clazz,
						 char * function,
						 char * signature,
						 SE_INT n_argument,
						 SE_REFER *arguments );

int callByteFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller,
					  jbyte * returnValue, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments );

int callCharFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller,
					  jchar * returnValue, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments );

int callDoubleFunction( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * pCaller,
						jdouble * returnValue, 
						char * clazz,
						char * function,
						char * signature,
						SE_INT n_argument,
						SE_REFER *arguments );

int callFloatFunction( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jobject * pCaller,
					   jfloat * returnValue, 
					   char * clazz,
					   char * function,
					   char * signature,
					   SE_INT n_argument,
					   SE_REFER *arguments );

int callIntFunction( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jobject * pCaller,
					 jint * returnValue, 
					 char * clazz,
					 char * function,
					 char * signature,
					 SE_INT n_argument,
					 SE_REFER *arguments );

int callLongFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller,
					  jlong * returnValue, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments );

int callObjectFunction( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						jobject * pCaller,
						jobject * returnValue, 
						char * clazz,
						char * function,
						char * signature,
						SE_INT n_argument,
						SE_REFER *arguments );

int callShortFunction( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   jobject * pCaller,
					   jshort * returnValue, 
					   char * clazz,
					   char * function,
					   char * signature,
					   SE_INT n_argument,
					   SE_REFER *arguments );

int callStaticBooleanFunction( SE_HANDLE * handle,
							   JavaClient * pJavaClient,
							   jboolean * returnValue, 
							   char * clazz,
							   char * function,
							   char * signature,
							   SE_INT n_argument,
							   SE_REFER *arguments );

int callStaticByteFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jbyte * returnValue, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments );

int callStaticCharFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jchar * returnValue, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments );

int callStaticDoubleFunction( SE_HANDLE * handle,
							  JavaClient * pJavaClient,
							  jdouble * returnValue, 
							  char * clazz,
							  char * function,
							  char * signature,
							  SE_INT n_argument,
							  SE_REFER *arguments );

int callStaticFloatFunction( SE_HANDLE * handle,
							 JavaClient * pJavaClient,
							 jfloat * returnValue, 
							 char * clazz,
							 char * function,
							 char * signature,
							 SE_INT n_argument,
							 SE_REFER *arguments );

int callStaticIntFunction( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   jint * returnValue, 
						   char * clazz,
						   char * function,
						   char * signature,
						   SE_INT n_argument,
						   SE_REFER *arguments );

int callStaticLongFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient,
							jlong * returnValue, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments );

int callStaticObjectFunction( SE_HANDLE * handle,
							  JavaClient * pJavaClient,
							  jobject * returnValue, 
							  char * clazz,
							  char * function,
							  char * signature,
							  SE_INT n_argument,
							  SE_REFER *arguments );

int callStaticShortFunction( SE_HANDLE * handle,
							 JavaClient * pJavaClient,
							 jshort * returnValue, 
							 char * clazz,
							 char * function,
							 char * signature,
							 SE_INT n_argument,
							 SE_REFER *arguments );

int callStaticVoidFunction( SE_HANDLE * handle,
							JavaClient * pJavaClient, 
							char * clazz,
							char * function,
							char * signature,
							SE_INT n_argument,
							SE_REFER *arguments );

int callVoidFunction( SE_HANDLE * handle,
					  JavaClient * pJavaClient,
					  jobject * pCaller, 
					  char * clazz,
					  char * function,
					  char * signature,
					  SE_INT n_argument,
					  SE_REFER *arguments );

int cleanup( SE_HANDLE * handle,
			 JavaClient * pJavaClient );

int createObject( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  char * name,
				  jobject * pCreated,
				  SE_INT n_argument,
				  SE_REFER *arguments );

int resetObject( SE_HANDLE * handle,
				 JavaClient * pJavaClient,
				 char * name,
				 jobject * pReassigned,
				 SE_INT n_argument,
				 SE_REFER *arguments );

int getBooleanField( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jobject * pOwner,
					 char * fieldName,
					 jboolean * returnValue );

int getStaticBooleanField( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   char * className,
						   char * fieldName,
						   jboolean * returnValue );

int getByteField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jbyte * returnValue );

int getStaticByteField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jbyte * returnValue );

int getCharField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jchar * returnValue );

int getStaticCharField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jchar * returnValue );

int getDoubleField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					jdouble * returnValue );

int getStaticDoubleField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  jdouble * returnValue );

int getFloatField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jfloat * returnValue );

int getStaticFloatField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jfloat * returnValue );

int getIntField( SE_HANDLE * handle,
				 JavaClient * pJavaClient,
				 jobject * pOwner,
				 char * fieldName,
				 jint * returnValue );

int getStaticIntField( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   char * className,
					   char * fieldName,
					   jint * returnValue );

int getLongField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jlong * returnValue );

int getStaticLongField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jlong * returnValue );

int getObjectField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					char * signature,
					jobject * returnValue );

int getStaticObjectField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  char * signature,
						  jobject * returnValue );

int getShortField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jshort * returnValue );

int getStaticShortField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jshort * returnValue );

int setBooleanField( SE_HANDLE * handle,
					 JavaClient * pJavaClient,
					 jobject * pOwner,
					 char * fieldName,
					 jboolean * setValue );

int setStaticBooleanField( SE_HANDLE * handle,
						   JavaClient * pJavaClient,
						   char * className,
						   char * fieldName,
						   jboolean * setValue );

int setByteField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jbyte * setValue );

int setStaticByteField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jbyte * setValue );

int setCharField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jchar * setValue );

int setStaticCharField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jchar * setValue );

int setDoubleField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					jdouble * setValue );

int setStaticDoubleField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  jdouble * setValue );

int setFloatField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jfloat * setValue );

int setStaticFloatField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jfloat * setValue );

int setIntField( SE_HANDLE * handle,
				 JavaClient * pJavaClient,
				 jobject * pOwner,
				 char * fieldName,
				 jint * setValue );

int setStaticIntField( SE_HANDLE * handle,
					   JavaClient * pJavaClient,
					   char * className,
					   char * fieldName,
					   jint * setValue );

int setLongField( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  jobject * pOwner,
				  char * fieldName,
				  jlong * setValue );

int setStaticLongField( SE_HANDLE * handle,
						JavaClient * pJavaClient,
						char * className,
						char * fieldName,
						jlong * setValue );

int setObjectField( SE_HANDLE * handle,
					JavaClient * pJavaClient,
					jobject * pOwner,
					char * fieldName,
					char * signature,
					jobject * setValue );

int setStaticObjectField( SE_HANDLE * handle,
						  JavaClient * pJavaClient,
						  char * className,
						  char * fieldName,
						  char * signature,
						  jobject * setValue );

int setShortField( SE_HANDLE * handle,
				   JavaClient * pJavaClient,
				   jobject * pOwner,
				   char * fieldName,
				   jshort * setValue );

int setStaticShortField( SE_HANDLE * handle,
						 JavaClient * pJavaClient,
						 char * className,
						 char * fieldName,
						 jshort * setValue );

int createString( SE_HANDLE * handle,
				  JavaClient * pJavaClient,
				  char * name,
				  jobject * pCreated );

int garbageCollection( SE_HANDLE * handle,
					   JavaClient * pJavaClient );

int memorySavingOn( SE_HANDLE * handle,
					JavaClient * pJavaClient );

int memorySavingOff( SE_HANDLE * handle,
					 JavaClient * pJavaClient );

int printBoolean( SE_HANDLE * handle,
				  jboolean * printee );

int printByte( SE_HANDLE * handle,
			   jbyte * printee );

int printChar16( SE_HANDLE * handle,
				 jchar * printee );

int printDouble( SE_HANDLE * handle,
				 jdouble * printee );

int printFloat( SE_HANDLE * handle,
				jfloat * printee );

int printInt( SE_HANDLE * handle,
			  jint * printee );

int printLong( SE_HANDLE * handle,
			   jlong * printee );

int printShort( SE_HANDLE * handle,
				jshort * printee );

int printString( SE_HANDLE * handle,
				 char * text );

int startLoop( SE_HANDLE * handle,
			   JavaClient * pJavaClient );

int startup( SE_HANDLE * handle,
			 JavaClient ** ppJavaClient );

int checkObjectAgainstSignature( SE_HANDLE * handle,
								 int signature,
								 int object,
								 int error,
								 int returnValue );

int __createComplex( SE_HANDLE * handle,
					 char * objectName,
					 jobject * pCreated,
					 SE_INT n_argument,
					 SE_REFER *arguments );

void exceptionOccurred( JNIEnv * env );

int createJVM( SE_HANDLE * handle );

//void destroyJVM( void * dummy );

void detachCurrentThread( void * dummy );

int endMainLoopOnFirstFail(SE_HANDLE*	handle,
						   JavaClient*	p_java_client,
						   jboolean*	p_booly);

//
// Beginning of connector-specific functions
//
#endif // __JAVACONNECTOR__
