#ifndef __SCAPAAPI__
#define __SCAPAAPI__

//#define WIN32_LEAN_AND_MEAN
#define _WINSOCKAPI_ 

#include "windows.h"
#include "stdio.h"
#include <io.h>
#include <direct.h>
#include <Lmcons.h>
#include <cstdlib>
#include <ctime>
#include "jni.h"
#include <pdh.h>
extern "C"
{
	#include "engineutils.h"
}

// LOGGING LEVELS
#define LOG_ERROR		0x00000000
#define LOG_WARNING		0x00000001
#define LOG_INFO		0x00000002
#define LOG_VERBOSE		0x00000003
#define LOG_DEBUG		0x00000004
#define LOG_LOG			0x00000099
#define LOG_LOG_ERROR	0x00000100
#define LOG_LOG_WARNING	0x00000101
#define LOG_LOG_INFO	0x00000102
#define LOG_LOG_VERBOSE	0x00000103
#define LOG_LOG_DEBUG	0x00000104

// ERROR TYPES
static int ERRTYPE_INTERNAL 	= 1;
static int ERRTYPE_USEAGE 		= 2;
static int ERRTYPE_CONNECTIVITY = 3;
static int ERRTYPE_ENVIRONMENT 	= 4;
static int ERRTYPE_VERSION 		= 5;
static int ERRTYPE_CAPACITY 	= 6;
static int ERRTYPE_USERDEF 		= 7;
static int ERRTYPE_BOUNDS 		= 8;
static int ERRTYPE_NULL 		= 9;
static int ERRTYPE_TYPE 		= 10;
static int ERRTYPE_TIMEOUT		= 11;
static int ERRTYPE_DATA			= 12;

static int ERRTYPE_TESTCONFIG	= 101;
static int ERRTYPE_TESTCOMPILE	= 102;
static int ERRTYPE_TESTDISTRIB	= 103;
static int ERRTYPE_TESTINI		= 104;
static int ERRTYPE_TESTEXE		= 105;
static int ERRTYPE_TESTFIN		= 106;

// PROTOCOL CODES

const static unsigned short SCAPAAPI__SET_LOG_LEVEL			= 100;
const static unsigned short SCAPAAPI__SET_CONNECT_BACK_PORT = 101;
const static unsigned short SCAPAAPI__GET_ERROR_MESSAGE		= 102;
const static unsigned short SCAPAAPI__GET_ERRTYPE_NAME		= 103;
const static unsigned short SCAPAAPI__GET_LOG_LEVEL			= 104;
const static unsigned short SCAPAAPI__LOG					= 105;
const static unsigned short SCAPAAPI__SET_LOG_ARG_MAX_LEN	= 106;
const static unsigned short SCAPAAPI__GET_LOG_ARG_MAX_LEN	= 107;
const static unsigned short SCAPAAPI__SLEEP					= 108;

const static unsigned short SCAPAAPI__SHINI					= 131;
const static unsigned short SCAPAAPI__SHFIN					= 132;
const static unsigned short SCAPAAPI__SHIN					= 133;
const static unsigned short SCAPAAPI__SHOUT					= 134;
const static unsigned short SCAPAAPI__SHNEWKEY				= 135;
const static unsigned short SCAPAAPI__SHCACHEKEY			= 136;
const static unsigned short SCAPAAPI__SHSAVE				= 137;
const static unsigned short SCAPAAPI__SHIN_INTRNL			= 138;
const static unsigned short SCAPAAPI__SHOUT_INTRNL			= 139;


const static unsigned short SCAPAAPI__INT_TO_STRING		= 151;
const static unsigned short SCAPAAPI__STRING_TO_INT		= 152;
const static unsigned short SCAPAAPI__LONG_TO_STRING	= 153;
const static unsigned short SCAPAAPI__STRING_TO_LONG	= 154;
const static unsigned short SCAPAAPI__FLOAT_TO_STRING	= 155;
const static unsigned short SCAPAAPI__STRING_TO_FLOAT	= 156;
const static unsigned short SCAPAAPI__DOUBLE_TO_STRING	= 157;
const static unsigned short SCAPAAPI__STRING_TO_DOUBLE	= 158;

const static unsigned short SCAPAAPI__FILE_DUMP				= 200;

const static unsigned short PDH__BROWSE = 400;	// not complete !

const static unsigned short PDH_QUERY__CREATE				= 401;
const static unsigned short PDH_QUERY__DESTROY				= 402;
const static unsigned short PDH_QUERY__SAMPLE				= 403;

//const static unsigned short DATABASE_CONNECTION__STC_AUTO_CREATE	= 500;
const static unsigned short DATABASE_CONNECTION__STC_CREATE			= 501;
const static unsigned short DATABASE_CONNECTION__SC_STPPDB_CREATE	= 502;
const static unsigned short DATABASE_CONNECTION__SC_SNP_CREATE		= 503;
const static unsigned short DATABASE_CONNECTION__SC_TDB_CREATE		= 504;
const static unsigned short DATABASE_CONNECTION__SC_PRJ_CREATE		= 505;
const static unsigned short DATABASE_CONNECTION__SC_RDB_CREATE		= 506;

const static unsigned short DATABASE_CONNECTION__DESTROY			= 550;
const static unsigned short DATABASE_CONNECTION__UPDATE				= 551;

const static unsigned short DATABASE_CONNECTION__STPPDB_SEGMENTED_TIMINGS_QUERY_CREATE	= 651;
const static unsigned short DATABASE_CONNECTION__STPPDB_PERIODIC_TIMINGS_QUERY_CREATE	= 652;
const static unsigned short DATABASE_CONNECTION__STPPDB_SEGMENTED_SAMPLES_QUERY_CREATE	= 653;
const static unsigned short DATABASE_CONNECTION__STPPDB_PERIODIC_SAMPLES_QUERY_CREATE	= 654;

const static unsigned short DATABASE_QUERY_RESULT__CREATE						= 601;
const static unsigned short DATABASE_QUERY_RESULT__REFRESH						= 602;
const static unsigned short DATABASE_QUERY_RESULT__DESTROY						= 603;

const static unsigned short DATABASE_QUERY_RESULT__GET_ROW_COUNT				= 611;
const static unsigned short DATABASE_QUERY_RESULT__GET_COLUMN_COUNT				= 612;
const static unsigned short DATABASE_QUERY_RESULT__GET_COLUMN_NAME				= 613;
const static unsigned short DATABASE_QUERY_RESULT__GET_CELL_VALUE				= 614;
const static unsigned short DATABASE_QUERY_RESULT__GET_CELL_VALUE_WITH_DEFAULT	= 615;
const static unsigned short DATABASE_QUERY_RESULT__GET_FORMATTED				= 616;
const static unsigned short DATABASE_QUERY_RESULT__GET_FORMATTED_SIZE			= 617;
const static unsigned short DATABASE_QUERY_RESULT__GET_UPDATE_COUNT				= 618;

const static unsigned short SE_CLIENT__CREATE	= 1001;
const static unsigned short SE_CLIENT__DESTROY	= 1002;
const static unsigned short SE_CLIENT__LOGGING	= 1003;

const static unsigned short SC__AUTO_CONNECT						= 2000;
const static unsigned short SC__CONNECT								= 2001;
const static unsigned short SC__DISCONNECT							= 2002;
const static unsigned short SC__PING								= 2003;
const static unsigned short SC__GET_WORKSPACE						= 2004;
const static unsigned short SC__SYNCH_EXEC_COMMAND					= 2005;
const static unsigned short SC__CONNECT_TESTCONTROLLER_USING_PORT	= 2006;
const static unsigned short SC__CONNECT_TESTCONTROLLER_USING_ID		= 2007;
const static unsigned short SC__VALIDATE_ENGINE_DISTRIBUTION		= 2008;
const static unsigned short SC__CREATE_TESTCONTROLLER				= 2009;
const static unsigned short SC__CREATE_TESTCONTROLLER_INPROC		= 2010;
const static unsigned short SC__SET_LOG_LEVEL						= 2011;
const static unsigned short SC__GET_LOG_LEVEL						= 2012;
const static unsigned short SC__RUN_SNAPSHOT						= 2013;	// Deprecated
const static unsigned short SC__LOG									= 2014;
const static unsigned short SC__AUTOCONNECT_TESTCONTROLLER			= 2015;	// Not an actual api call as such
const static unsigned short SC__RUN_RESULTSDB_SNAPSHOT				= 2016;
const static unsigned short SC__UPGRADE								= 2017;
const static unsigned short SC__NEEDS_UPGRADE						= 2018;
const static unsigned short SC__GET_TESTCONTROLLER_PORTS			= 2019;
const static unsigned short SC__IS_LOCAL							= 2020;
const static unsigned short SC__REG_TESTCONTROLLER					= 2021;

const static unsigned short SC__GET_SECURITY_STATUS	= 2040;
const static unsigned short SC__CHANGE_PWD			= 2041;
const static unsigned short SC__GET_PWD_FILE_STATUS	= 2042;
const static unsigned short SC__SET_PWD_FILE_STATUS	= 2043;
const static unsigned short SC__UNLOCK				= 2044;
const static unsigned short SC__LOCK				= 2045;
const static unsigned short SC__AUTO_UNLOCK			= 2046;
const static unsigned short SC__AUTO_LOCK			= 2047;
const static unsigned short SC__CREATE_KEY			= 2048;
const static unsigned short SC__GET_KEYS			= 2049;
const static unsigned short SC__GET_KEY_VALUE		= 2050;
const static unsigned short SC__SET_KEY_DESCRIPTION	= 2051;
const static unsigned short SC__GET_KEY_DESCRIPTION	= 2052;
const static unsigned short SC__DELETE_KEY			= 2053;
const static unsigned short SC__EXPORT_KEY			= 2054;
const static unsigned short SC__IMPORT_KEY			= 2055;
const static unsigned short SC__ENCRYPT				= 2056;
const static unsigned short SC__DECRYPT				= 2057;



const static unsigned short SC__GET_CONNECTORS				= 2101;
const static unsigned short SC__GET_COLLATORS				= 2102;
const static unsigned short SC__GET_MEDIATORS				= 2103;
const static unsigned short SC__GET_MEDIATOR_NAME			= 2104;
const static unsigned short SC__GET_MEDIATOR_DESCRIPTION	= 2105;
const static unsigned short SC__GET_MEDIATOR_IS_COLLATOR	= 2106;
const static unsigned short SC__GET_MEDIATOR_IS_STOPPABLE	= 2107;
const static unsigned short SC__GET_MEDIATOR_IS_TIMEABLE	= 2108;

const static unsigned short STC__SET_LOG_LEVEL	= 3001;
const static unsigned short STC__GET_LOG_LEVEL	= 3002;
const static unsigned short STC__DESTROY		= 3003;
const static unsigned short STC__ABORT			= 3004;
const static unsigned short STC__DISCONNECT		= 3005;
const static unsigned short STC__LOG			= 3006;

const static unsigned short STC__PING							= 3100;	// Protocol only
const static unsigned short STC__GET_NAME						= 3101;
const static unsigned short STC__SET_NAME						= 3102;
const static unsigned short STC__SET_ENGINE_DISTRIBUTION		= 3103;
const static unsigned short STC__CONFIGURE_FROM_PTD				= 3104;
const static unsigned short STC__CONFIGURE_FROM_TASK			= 3105;
const static unsigned short STC__CONFIGURE_ADD_TASK				= 3106;
const static unsigned short STC__GET_TESTCOMPONENT				= 3107;
const static unsigned short STC__SET_INITIALISATION_CONCURRENCY	= 3108;
const static unsigned short STC__SET_FINALISATION_CONCURRENCY	= 3109;
const static unsigned short STC__SET_RESULTS_DATABASE_PATH		= 3110;
const static unsigned short STC__GET_RESULTS_DATABASE_PATH		= 3111;
const static unsigned short STC__SET_RESULTS_DATABASE_SNAPSHOT	= 3112;
const static unsigned short STC__CONFIGURE_FROM_STPPDB			= 3113;
const static unsigned short STC__CONFIGURE_FROM_STPPDB_READONLY = 3114;
const static unsigned short STC__SET_TEST_DEFINITION			= 3115;
const static unsigned short STC__GET_TEST_DEFINITION			= 3116;
const static unsigned short STC__SET_ENGINE_INSTANCE_HOST		= 3117;
const static unsigned short STC__ADD_ENGINE_MACHINE_HOST		= 3118;
const static unsigned short STC__CLEAR_ENGINE_MACHINE_HOSTS		= 3119;
const static unsigned short STC__SET_ENGINE_MULTIPROCESS		= 3120;
const static unsigned short STC__GET_TESTCOMPONENT_NAMES		= 3121;
const static unsigned short STC__SET_RESULTS_DATABASE_TEST		= 3122;
const static unsigned short STC__GET_RESULTS_DATABASE_PROJECT	= 3123;
const static unsigned short STC__GET_RESULTS_DATABASE_ID		= 3124;
const static unsigned short STC__GET_RESULTS_DATABASE_TEST		= 3125;
const static unsigned short STC__SET_PROJECT_INFO				= 3126;

const static unsigned short STC__GET_RUNGUID					= 3151;
const static unsigned short STC__SET_RUNGUID					= 3152;
const static unsigned short STC__GET_PARENT_RUNGUID				= 3153;
const static unsigned short STC__SET_PARENT_RUNGUID				= 3154;

const static unsigned short STC__START_TEST				= 3201;
const static unsigned short STC__STOP_TEST				= 3202;
const static unsigned short STC__WAIT_INITIALISATION	= 3203;
const static unsigned short STC__WAIT_FINALISATION		= 3204;
const static unsigned short STC__RUN_CONTROLSEQUENCE	= 3205;
const static unsigned short STC__START_SEGMENT			= 3206;
const static unsigned short STC__FINISH_SEGMENT			= 3207;
const static unsigned short STC__STOP_AND_DESTROY		= 3208;
const static unsigned short STC__WAIT_STOP_REQUESTED	= 3209;
const static unsigned short STC__WAIT_STOP_COMPLETED	= 3210;
const static unsigned short STC__GET_RUNNING			= 3211;

const static unsigned short STC__START_PERFMON_TESTCONTROLLER = 3251;

const static unsigned short STC_TELEGRAF_WRITER__CREATE			= 3261;
const static unsigned short STC_TELEGRAF_WRITER__DESTROY		= 3262;
const static unsigned short STC_TELEGRAF_WRITER__EXCLUDE_CMP	= 3263;
const static unsigned short STC_TELEGRAF_WRITER__INCLUDE_CMP	= 3264;
const static unsigned short STC_TELEGRAF_WRITER__ON				= 3265;
const static unsigned short STC_TELEGRAF_WRITER__OFF			= 3266;
const static unsigned short STC_TELEGRAF_WRITER__SET_TAG		= 3267;
const static unsigned short STC_TELEGRAF_WRITER__INCLUDE_TAG	= 3268;
const static unsigned short STC_TELEGRAF_WRITER__EXCLUDE_TAG	= 3269;

const static unsigned short STC_SE__SET_PROJECT					= 3301;	// Protocol only
const static unsigned short STC_SE__SET_LASSIE					= 3302;	// Protocol only
const static unsigned short STC_SE__GET_PROJECT					= 3303;	// Protocol only
const static unsigned short STC_SE__CREATE_ENGINE_INSTANCE		= 3304;	// Protocol only
const static unsigned short STC_SE__CONFIGURE_ENGINE			= 3305;	// Protocol only

const static unsigned short STC_SE__SET_HOST					= 3371;	// Protocol only
const static unsigned short STC_SE__SET_PORT					= 3372;	// Protocol only
const static unsigned short STC_SE__ADD_NOTIFICATION_LISTENER	= 3373;	// Protocol only
const static unsigned short STC_SE__CREATE_APPLICATION_CHANNEL	= 3374;	// Protocol only
const static unsigned short STC_SE__PROGRAM_START				= 3375;	// Protocol only
const static unsigned short STC_SE__PROGRAM_ABORT				= 3376;	// Protocol only
const static unsigned short STC_SE__PROGRAM_EXITS				= 3377;	// Protocol only
const static unsigned short STC_SE__PROGRAM_FINISH				= 3378;	// Protocol only
const static unsigned short STC_SE__DESTROY_ENGINE_INSTANCE		= 3379;	// Protocol only
const static unsigned short STC_SE__SPAWN_ATTACH				= 3380;	// Protocol only
const static unsigned short STC_SE__SPAWN_DETACH				= 3381;	// Protocol only
const static unsigned short STC_SE__AGENT_ATTACH				= 3382;	// Protocol only
const static unsigned short STC_SE__AGENT_DETACH				= 3383;	// Protocol only
const static unsigned short STC_SE__VARIABLE_ATTACH				= 3384;	// Protocol only
const static unsigned short STC_SE__VARIABLE_DETACH				= 3385;	// Protocol only
const static unsigned short STC_SE__SEMAPHORE_ATTACH			= 3386;	// Protocol only
const static unsigned short STC_SE__SEMAPHORE_DETACH			= 3387;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_BYTE			= 3388;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_SHORT		= 3389;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_INT			= 3390;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_LONG			= 3391;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_FLOAT		= 3392;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_DOUBLE		= 3393;	// Protocol only
const static unsigned short STC_SE__VARIABLE_STORE_STRING		= 3394;	// Protocol only
const static unsigned short STC_SE__SET_RAMP_TARGET				= 3395;	// Protocol only
const static unsigned short STC_SE__RECONNECT					= 3396;	// Protocol only
const static unsigned short STC_SE__SELF_TERMINATE				= 3397;	// Protocol only

const static unsigned short CMP__SET_DRIVING_PERIOD					= 3401;
const static unsigned short CMP__SET_DRIVING_CONCURRENCY			= 3402;
const static unsigned short CMP__SET_SIMULATED_WAIT_TIME			= 3403;
const static unsigned short CMP__SET_CONCURRENCY_RAMP_PERIOD		= 3404;
const static unsigned short CMP__SET_CONCURRENCY_RAMP_MULTIPLIER	= 3405;
const static unsigned short CMP__SET_SCRIPT_WAIT_MULTIPLIER			= 3406;
const static unsigned short CMP__SET_DRIVE_BY_CONCURRENCY			= 3407;
const static unsigned short CMP__SET_AUTO_RAMP						= 3408;
const static unsigned short CMP__START_SEGMENT						= 3409;
const static unsigned short CMP__FINISH_SEGMENT						= 3410;

const static unsigned short CMP__GET_DRIVING_PERIOD					= 3411;
const static unsigned short CMP__GET_DRIVING_CONCURRENCY			= 3412;
const static unsigned short CMP__GET_SIMULATED_WAIT_TIME			= 3413;
const static unsigned short CMP__GET_CONCURRENCY_RAMP_PERIOD		= 3414;
const static unsigned short CMP__GET_CONCURRENCY_RAMP_MULTIPLIER	= 3415;
const static unsigned short CMP__GET_SCRIPT_WAIT_MULTIPLIER			= 3416;
const static unsigned short CMP__GET_DRIVE_BY_CONCURRENCY			= 3417;
const static unsigned short CMP__GET_AUTO_RAMP						= 3418;

const static unsigned short CMP__GET_INITIALISE_SUCCESS_COUNT		= 3421;
const static unsigned short CMP__GET_FINALISE_SUCCESS_COUNT			= 3422;
const static unsigned short CMP__GET_CONNECTOR						= 3423;

const static unsigned short CMP__CONFIG_TASKEDIT_SET_VARIANTS	= 3425;

const static unsigned short CMP__CONFIGURE_POPULATION_SIZE		= 3431;
const static unsigned short CMP__CONFIGURE_POPULATION_EXTRA		= 3432;
const static unsigned short CMP__CONFIGURE_DRIVE_BY_CONCURRENCY = 3433;
const static unsigned short CMP__CONFIGURE_DRIVE_BY_THROUGHPUT	= 3434;
const static unsigned short CMP__CONFIGURE_SIMULATED_WAIT_TIME	= 3435;
const static unsigned short CMP__CONFIGURE_USER_RAMP			= 3436;
const static unsigned short CMP__CONFIGURE_AUTO_RAMP			= 3437;
const static unsigned short CMP__CONFIGURE_TASK_SEQ_PICKER		= 3438;

const static unsigned short CMP__CONFIG_GET_POPULATION_SIZE			= 3461;
const static unsigned short CMP__CONFIG_GET_POPULATION_EXTRA		= 3462;
const static unsigned short CMP__CONFIG_GET_SIMULATED_WAIT_TIME		= 3463;
const static unsigned short CMP__CONFIG_GET_IS_AUTO_RAMP			= 3464;
const static unsigned short CMP__CONFIG_GET_USER_RAMP_WAIT			= 3465;
const static unsigned short CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER	= 3466;
const static unsigned short CMP__CONFIG_GET_TASK_SEQ_PICKER			= 3467;

const static unsigned short CMP__GET_LATEST_CONCURRENCY			= 3471;
const static unsigned short CMP__GET_LATEST_ITERATIONS			= 3472;
const static unsigned short CMP__GET_LATEST_RESPONSE_TIMESTAMP	= 3473;
const static unsigned short CMP__GET_LATEST_RESPONSE_TIME		= 3474;
const static unsigned short CMP__GET_LATEST_RESPONSE_WAIT		= 3475;
const static unsigned short CMP__GET_LATEST_RESPONSE_FAILS		= 3476;

const static unsigned short CMP__TAKE_MEASUREMENT					= 3481;
const static unsigned short CMP__AWAIT_MEASUREMENT					= 3482;

const static unsigned short STC_QUERY__CREATE							= 3501;
const static unsigned short STC_QUERY__DESTROY							= 3502;
const static unsigned short STC_QUERY__GET_ROW_COUNT					= 3503;
const static unsigned short STC_QUERY__GET_COL_COUNT					= 3504;
const static unsigned short STC_QUERY__GET_COL_NAME						= 3505;
const static unsigned short STC_QUERY__GET_CELL_AS_STRING				= 3506;
const static unsigned short STC_QUERY__GET_CELL_AS_INT					= 3507;
const static unsigned short STC_QUERY__GET_CELL_AS_FLOAT				= 3508;
const static unsigned short STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT	= 3509;
const static unsigned short STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT		= 3510;
const static unsigned short STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT	= 3511;
const static unsigned short STC_QUERY__GET_SERIALISED_RESULTSET_SIZE	= 3512;
const static unsigned short STC_QUERY__GET_SERIALISED_RESULTSET			= 3513;
const static unsigned short STC_QUERY__GET_JSON_RESULTSET_SIZE			= 3514;
const static unsigned short STC_QUERY__GET_JSON_RESULTSET				= 3515;
const static unsigned short STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE		= 3516;
const static unsigned short STC_QUERY__GET_JSON_GRID_RESULTSET			= 3517;
const static unsigned short STC_QUERY__GET_FORMATTED_RESULTSET_SIZE		= 3518;
const static unsigned short STC_QUERY__GET_FORMATTED_RESULTSET			= 3519;
const static unsigned short STC_QUERY__REFRESH							= 3520;
const static unsigned short STC_QUERY__GET_UPDATE_COUNT					= 3521;

const static unsigned short STC_STPPDB__UPDATE		= 3551;

const static unsigned short STC_SEGMENTED_TIMINGS_REPORT__CREATE	= 3601;
const static unsigned short STC_PERIODIC_TIMINGS_REPORT__CREATE		= 3602;
const static unsigned short STC_SEGMENTED_SAMPLES_REPORT__CREATE	= 3603;
const static unsigned short STC_PERIODIC_SAMPLES_REPORT__CREATE		= 3604;

// WORKSPACE PROTOCOL CODES
const static unsigned short SC_WS__CREATE_FOLDER				= 4001;
const static unsigned short SC_WS__DELETE_FOLDER				= 4002;
const static unsigned short SC_WS__GET_FOLDERS					= 4003;
const static unsigned short SC_WS__GET_PROJECT_FOLDERS			= 4004;
const static unsigned short SC_WS__GET_PROJECT_FILES			= 4005;
const static unsigned short SC_WS__GET_TASK_FOLDERS				= 4006;
const static unsigned short SC_WS__GET_TASK_FILES				= 4007;
const static unsigned short SC_WS__GET_TASK						= 4008;
const static unsigned short SC_WS__GET_TASK_TEMPLATISED			= 4009;
const static unsigned short SC_WS__GET_TASK_APPLICATION			= 4010;
const static unsigned short SC_WS__DELETE_TASK_FILE				= 4011;
const static unsigned short SC_WS__GET_RUNNINGTEST_FOLDERS		= 4012;
const static unsigned short SC_WS__GET_RUNNINGTEST_FILES		= 4013;
const static unsigned short SC_WS__GET_RESULTS_FOLDERS			= 4014;
const static unsigned short SC_WS__GET_RESULTS_FILES			= 4015;
const static unsigned short SC_WS__DELETE_RESULTS_FILE			= 4016;
const static unsigned short SC_WS__GET_FILE_LAST_MODIFIED_TIME	= 4017;

const static unsigned short SC_WS__CREATE_PROJECT = 4101;
const static unsigned short SC_WS__DELETE_PROJECT = 4102;
const static unsigned short SC_WS__RENAME_PROJECT = 4103;

const static unsigned short SC_WS__IMPORT_LEGACY_PROJECT = 4104;


// PROJECT PROTOCOL CODES
const static unsigned short PRJ__VACUUM					= 4110;

const static unsigned short PRJ__CREATE_COMPONENTS_FOLDER			= 4111;
const static unsigned short PRJ__COMPONENTS_FOLDER_DELETE			= 4112;
const static unsigned short PRJ__GET_COMPONENTS_FOLDERS_COUNT		= 4113;
const static unsigned short PRJ__GET_COMPONENTS_FOLDERS				= 4114;
const static unsigned short PRJ__GET_COMPONENTS_FOLDER_NAME			= 4115;
const static unsigned short PRJ__SET_COMPONENTS_FOLDER_NAME			= 4116;
const static unsigned short PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION	= 4117;
const static unsigned short PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION	= 4118;
const static unsigned short PRJ__GET_COMPONENTS_FOLDER_FOLDER		= 4119;
const static unsigned short PRJ__SET_COMPONENTS_FOLDER_FOLDER		= 4120;
const static unsigned short PRJ__GET_COMPONENT_FOLDER				= 4121;
const static unsigned short PRJ__SET_COMPONENT_FOLDER				= 4122;

const static unsigned short PRJ__CREATE_RESULTS_FOLDER			= 4131;
const static unsigned short PRJ__RESULTS_FOLDER_DELETE			= 4132;
const static unsigned short PRJ__GET_RESULTS_FOLDERS_COUNT		= 4133;
const static unsigned short PRJ__GET_RESULTS_FOLDERS			= 4134;
const static unsigned short PRJ__GET_RESULTS_FOLDER_NAME		= 4135;
const static unsigned short PRJ__SET_RESULTS_FOLDER_NAME		= 4136;
const static unsigned short PRJ__GET_RESULTS_FOLDER_DESCRIPTION = 4137;
const static unsigned short PRJ__SET_RESULTS_FOLDER_DESCRIPTION = 4138;
const static unsigned short PRJ__GET_RESULTS_FOLDER_FOLDER		= 4139;
const static unsigned short PRJ__SET_RESULTS_FOLDER_FOLDER		= 4140;
const static unsigned short PRJ__GET_RESULTSDB_FOLDER			= 4141;
const static unsigned short PRJ__SET_RESULTSDB_FOLDER			= 4142;

const static unsigned short PRJ__CREATE_TESTS_FOLDER			= 4151;
const static unsigned short PRJ__TESTS_FOLDER_DELETE			= 4152;
const static unsigned short PRJ__GET_TESTS_FOLDERS_COUNT		= 4153;
const static unsigned short PRJ__GET_TESTS_FOLDERS				= 4154;
const static unsigned short PRJ__GET_TESTS_FOLDER_NAME			= 4155;
const static unsigned short PRJ__SET_TESTS_FOLDER_NAME			= 4156;
const static unsigned short PRJ__GET_TESTS_FOLDER_DESCRIPTION	= 4157;
const static unsigned short PRJ__SET_TESTS_FOLDER_DESCRIPTION	= 4158;
const static unsigned short PRJ__GET_TESTS_FOLDER_FOLDER		= 4159;
const static unsigned short PRJ__SET_TESTS_FOLDER_FOLDER		= 4160;
const static unsigned short PRJ__GET_TEST_FOLDER				= 4161;
const static unsigned short PRJ__SET_TEST_FOLDER				= 4162;
const static unsigned short PRJ_FLD__CREATE_TEST				= 4163;
const static unsigned short PRJ_FLD__GET_TESTS_COUNT			= 4164;
const static unsigned short PRJ_FLD__GET_TESTS					= 4165;

const static unsigned short PRJ__CREATE_WORKFLOW		= 4201;
const static unsigned short PRJ__GET_WORKFLOWS_COUNT	= 4202;
const static unsigned short PRJ__GET_WORKFLOWS			= 4203;
const static unsigned short PRJ__CREATE_SCENARIO		= 4211;
const static unsigned short PRJ__GET_SCENARIOS_COUNT	= 4212;
const static unsigned short PRJ__GET_SCENARIOS			= 4213;

const static unsigned short	PRJ_FLD__CREATE_COMPONENT			= 4221;
const static unsigned short	PRJ_FLD__GET_COMPONENTS_COUNT		= 4222;
const static unsigned short	PRJ_FLD__GET_COMPONENTS				= 4223;

const static unsigned short PRJ__GET_COMPONENTS					= 4301;
const static unsigned short PRJ__DELETE_COMPONENT				= 4302;
const static unsigned short PRJ__GET_COMPONENT_TYPE				= 4303;
const static unsigned short PRJ__GET_COMPONENT_NAME				= 4304;
const static unsigned short PRJ__SET_COMPONENT_NAME				= 4305;
const static unsigned short PRJ__GET_COMPONENT_DESCRIPTION		= 4306;
const static unsigned short PRJ__SET_COMPONENT_DESCRIPTION		= 4307;
const static unsigned short PRJ__GET_COMPONENT_BEHAVIOUR		= 4308;
const static unsigned short PRJ__SET_COMPONENT_BEHAVIOUR		= 4309;
const static unsigned short PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST	= 4310;
const static unsigned short PRJ__GET_COMPONENT_TYPES			= 4311;
const static unsigned short	PRJ__SET_COMPONENT_TYPE				= 4312;
const static unsigned short PRJ__GET_COMPONENT_HINT				= 4313;
const static unsigned short PRJ__SET_COMPONENT_HINT				= 4314;
const static unsigned short PRJ__GET_COMPONENT_DEPRECATED		= 4315;
const static unsigned short PRJ__GET_COMPONENT_BEHAVIOUR_SIZE	= 4316;

const static unsigned short PRJ__CREATE_CUSTOM_TEMPLATE			= 4331;


const static unsigned short PRJ__CREATE_TEST					= 4401;
const static unsigned short PRJ__GET_TESTS						= 4402;
const static unsigned short PRJ__GET_TESTS_COUNT				= 4403;
const static unsigned short PRJ__DELETE_TEST					= 4404;
const static unsigned short PRJ__GET_TEST_NAME					= 4405;
const static unsigned short PRJ__SET_TEST_NAME					= 4406;
const static unsigned short PRJ__GET_TEST_DESCRIPTION			= 4407;
const static unsigned short PRJ__SET_TEST_DESCRIPTION			= 4408;
const static unsigned short PRJ__TAKE_TEST_SNAPSHOT				= 4409;
const static unsigned short PRJ__GET_TEST_ENGINE_HOST			= 4410;
const static unsigned short PRJ__SET_TEST_ENGINE_HOST			= 4411;
const static unsigned short PRJ__GET_TEST_ENGINE_PORT			= 4412;
const static unsigned short PRJ__SET_TEST_ENGINE_PORT			= 4413;
const static unsigned short PRJ__GET_TEST_LOG_LEVEL				= 4414;
const static unsigned short PRJ__SET_TEST_LOG_LEVEL				= 4415;
const static unsigned short PRJ__GET_TEST_WAIT_TIME				= 4416;
const static unsigned short PRJ__SET_TEST_WAIT_TIME				= 4417;
const static unsigned short PRJ__GET_TEST_COMPONENT_WAIT_TIME	= 4418;
const static unsigned short PRJ__RUN_TEST						= 4419;
const static unsigned short PRJ__GET_TEST_RUNS					= 4420;
const static unsigned short PRJ__GET_TEST_RUNS_COUNT			= 4421;
const static unsigned short PRJ__DELETE_TEST_RUN				= 4422;
const static unsigned short PRJ__GET_TEST_RUN_NAME				= 4423;
const static unsigned short PRJ__SET_TEST_RUN_NAME				= 4424;
const static unsigned short PRJ__GET_TEST_RUN_DESCRIPTION		= 4425;
const static unsigned short PRJ__SET_TEST_RUN_DESCRIPTION		= 4426;
const static unsigned short PRJ__GET_TEST_CHILD_RUNS			= 4427;
const static unsigned short PRJ__GET_TEST_CHILD_RUNS_COUNT		= 4428;
const static unsigned short PRJ__GET_TEST_RESULTS_MODE			= 4429;
const static unsigned short PRJ__SET_TEST_RESULTS_MODE			= 4430;
const static unsigned short PRJ__GET_TEST_RESULTSDB				= 4431;
const static unsigned short PRJ__SET_TEST_RESULTSDB				= 4432;

const static unsigned short PRJ_FLD__CREATE_RESULTSDB		= 4440;
const static unsigned short PRJ_FLD__GET_RESULTSDBS_COUNT	= 4441;
const static unsigned short PRJ_FLD__GET_RESULTSDBS			= 4442;

const static unsigned short RESULTSDB__GET_NAME				= 4443;
const static unsigned short RESULTSDB__SET_NAME				= 4444;
const static unsigned short RESULTSDB__GET_DESCRIPTION		= 4445;
const static unsigned short RESULTSDB__SET_DESCRIPTION		= 4446;
const static unsigned short RESULTSDB__GET_SNAPSHOTS_COUNT	= 4447;
const static unsigned short RESULTSDB__GET_SNAPSHOTS		= 4448;

const static unsigned short RESULTSDB__GET_SNAPSHOT_MAPPING			= 4449;
const static unsigned short RESULTSDB__GET_MAPPED_BEHAVIOUR			= 4450;
const static unsigned short RESULTSDB__GET_BEHAVIOUR				= 4451;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_NAME			= 4452;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_DESCRIPTION	= 4453;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_HINT			= 4454;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_DEPRECATED		= 4455;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_SIZE			= 4456;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_WAIT_TIME		= 4457;
const static unsigned short RESULTSDB__GET_BEHAVIOUR_PLACEHOLDERS	= 4458;
const static unsigned short RESULTSDB__GET_MAPPING_PLACEHOLDERS		= 4459;
const static unsigned short RESULTSDB__GET_PLACEHOLDER_MAPPING		= 4460;

const static unsigned short RESULTSDB__RUN					= 4461;
const static unsigned short RESULTSDB__GET_RUNS				= 4462;
const static unsigned short RESULTSDB__GET_RUNS_COUNT		= 4463;
const static unsigned short RESULTSDB__DELETE_RUN			= 4464;
const static unsigned short RESULTSDB__GET_RUN_NAME			= 4465;
const static unsigned short RESULTSDB__SET_RUN_NAME			= 4466;
const static unsigned short RESULTSDB__GET_RUN_DESCRIPTION	= 4467;
const static unsigned short RESULTSDB__SET_RUN_DESCRIPTION	= 4468;
const static unsigned short RESULTSDB__GET_CHILD_RUNS		= 4469;
const static unsigned short RESULTSDB__GET_CHILD_RUNS_COUNT	= 4470;
const static unsigned short RESULTSDB__DELETE				= 4471;
const static unsigned short RESULTSDB__VACUUM				= 4472;
const static unsigned short RESULTSDB__GET_RUN_PARENT_RUN	= 4473;
const static unsigned short RESULTSDB__GET_RUN_SNAPSHOT		= 4474;

//const static unsigned short RESULTSDB__GET_MAPPED_BEHAVIOUR_DESCRIPTION = 4478;
//const static unsigned short RESULTSDB__GET_MAPPED_BEHAVIOUR_HINT		= 4479;

/*
const static unsigned short PRJ_RESULTS__GET_BEHAVIOUR				= 4471;
const static unsigned short PRJ_RESULTS__SET_BEHAVIOUR				= 4472;
const static unsigned short PRJ_RESULTS__GET_BEHAVIOUR_DIGEST		= 4473;
*/

const static unsigned short RDB_SNP__GET_NAME					= 4481;
const static unsigned short RDB_SNP__SET_NAME					= 4482;
const static unsigned short RDB_SNP__GET_DESCRIPTION			= 4483;
const static unsigned short RDB_SNP__SET_DESCRIPTION			= 4484;
const static unsigned short RDB_SNP__GET_ENGINE_HOST			= 4485;
const static unsigned short RDB_SNP__SET_ENGINE_HOST			= 4486;
const static unsigned short RDB_SNP__GET_ENGINE_PORT			= 4487;
const static unsigned short RDB_SNP__SET_ENGINE_PORT			= 4488;
const static unsigned short RDB_SNP__GET_LOG_LEVEL				= 4489;
const static unsigned short RDB_SNP__SET_LOG_LEVEL				= 4490;
const static unsigned short RDB_SNP__GET_WAIT_TIME				= 4491;
const static unsigned short RDB_SNP__SET_WAIT_TIME				= 4492;
const static unsigned short RDB_SNP__RUN						= 4493;
const static unsigned short RDB_SNP__GET_RUNS					= 4494;
const static unsigned short RDB_SNP__GET_RUNS_COUNT				= 4495;
const static unsigned short RDB_SNP__DELETE						= 4496;


//const static unsigned short PRJ_RESULTS__GET_COMPONENT_WAIT_TIME	= 4486;

const static unsigned short PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES		= 4501;
const static unsigned short PRJ__GET_TEST_COMPONENT_MAPPING			= 4502;
const static unsigned short PRJ__MAP_TEST_COMPONENT					= 4503;
const static unsigned short PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING	= 4504;
const static unsigned short PRJ__MAP_PLACEHOLDER_COMPONENT			= 4505;
const static unsigned short PRJ__GET_COMPONENT_FOR_MAPPING			= 4506;
const static unsigned short PRJ__GET_COMPONENT_MAPPING_COUNT		= 4507;
const static unsigned short PRJ__GET_COMPONENT_MAPPING_TESTS		= 4508;

const static unsigned short PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES	= 4601;
const static unsigned short PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING						= 4602;
const static unsigned short PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING					= 4603;
const static unsigned short PRJ__GET_BEHAVIOUR_MAPPING_TYPE							= 4604;
const static unsigned short PRJ__GET_BEHAVIOUR_MAPPING_NAME							= 4605;
const static unsigned short PRJ__GET_BEHAVIOUR_FOR_MAPPING							= 4606;
const static unsigned short PRJ__GET_BEHAVIOUR_BEHAVIOUR							= 4607;

const static unsigned short PRJ__GET_TEST_SNAPSHOTS					= 4701;
const static unsigned short PRJ__GET_TEST_SNAPSHOTS_COUNT			= 4702;
const static unsigned short PRJ__DELETE_SNAPSHOT					= 4703;
const static unsigned short PRJ__GET_SNAPSHOT_NAME					= 4704;
const static unsigned short PRJ__SET_SNAPSHOT_NAME					= 4705;
const static unsigned short PRJ__GET_SNAPSHOT_DESCRIPTION			= 4706;
const static unsigned short PRJ__SET_SNAPSHOT_DESCRIPTION			= 4707;
const static unsigned short PRJ__GET_SNAPSHOT_ENGINE_HOST			= 4708;
const static unsigned short PRJ__GET_SNAPSHOT_ENGINE_PORT			= 4709;
const static unsigned short PRJ__GET_SNAPSHOT_LOG_LEVEL				= 4710;
const static unsigned short PRJ__GET_SNAPSHOT_WAIT_TIME				= 4711;
const static unsigned short PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME	= 4712;

const static unsigned short PRJ__RUN_SNAPSHOT					= 4801;
const static unsigned short PRJ__GET_SNAPSHOT_RUNS				= 4802;
const static unsigned short PRJ__GET_SNAPSHOT_RUNS_COUNT		= 4803;
const static unsigned short PRJ__DELETE_SNAPSHOT_RUN			= 4804;
const static unsigned short PRJ__GET_SNAPSHOT_RUN_NAME			= 4805;
const static unsigned short PRJ__SET_SNAPSHOT_RUN_NAME			= 4806;
const static unsigned short PRJ__GET_SNAPSHOT_RUN_DESCRIPTION	= 4807;
const static unsigned short PRJ__SET_SNAPSHOT_RUN_DESCRIPTION	= 4808;
const static unsigned short PRJ__GET_SNAPSHOT_CHILD_RUNS		= 4809;
const static unsigned short PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT	= 4810;







// SNAPHSHOT QUERY PROTOCOL CODES
const static unsigned short SNP_QUERY__CREATE							= 5001;
const static unsigned short SNP_QUERY__DESTROY							= 5002;
const static unsigned short SNP_QUERY__REFRESH							= 5003;
const static unsigned short SNP_QUERY__GET_ROW_COUNT					= 5004;
const static unsigned short SNP_QUERY__GET_COLUMN_COUNT					= 5005;
const static unsigned short SNP_QUERY__GET_COLUMN_NAME					= 5006;
const static unsigned short SNP_QUERY__GET_CELL_AS_INT					= 5007;
const static unsigned short SNP_QUERY__GET_CELL_AS_STRING				= 5008;
const static unsigned short SNP_QUERY__GET_CELL_AS_FLOAT				= 5009;
const static unsigned short SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT		= 5010;
const static unsigned short SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT	= 5011;
const static unsigned short SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT	= 5012;
const static unsigned short SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE	= 5013;
const static unsigned short SNP_QUERY__GET_SERIALISED_RESULTSET			= 5014;
const static unsigned short SNP_UPDATE									= 5015;
const static unsigned short SNP_QUERY__GET_JSON_RESULTSET_SIZE			= 5016;
const static unsigned short SNP_QUERY__GET_JSON_RESULTSET				= 5017;
const static unsigned short SNP_QUERY__GET_SQL_SIZE						= 5018;
const static unsigned short SNP_QUERY__GET_SQL							= 5019;
const static unsigned short SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE		= 5020;
const static unsigned short SNP_QUERY__GET_JSON_GRID_RESULTSET			= 5021;
const static unsigned short SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE		= 5022;
const static unsigned short SNP_QUERY__GET_FORMATTED_RESULTSET			= 5023;

const static unsigned short SNP_QUERY__CREATE_UPDATING					= 5024;
const static unsigned short SNP_QUERY__GET_UPDATE_COUNT					= 5025;

const static unsigned short SNP_SEGMENTED_TIMINGS_REPORT__CREATE	= 5031;
const static unsigned short SNP_PERIODIC_TIMINGS_REPORT__CREATE		= 5032;

const static unsigned short SNP_SEGMENTED_SAMPLES_REPORT__CREATE	= 5041;
const static unsigned short SNP_PERIODIC_SAMPLES_REPORT__CREATE		= 5042;


// TEST-EXECUTION SNAPSHOT/STPPDB-PROXY PROTOCOL CODES (these are not part of the public Scapa API)
// They are used internally by the TestController to communicate, at the protocol level (non-api), with the Controller and thus, by proxy, update/query the Snapshot Stppdb during test exexcution.
const static unsigned short SNP__CONNECT							= 6001;
const static unsigned short SNP__DISCONNECT							= 6002;
const static unsigned short SNP__CREATE_RUN_ID						= 6003;
const static unsigned short SNP__GET_COMPONENT_ID					= 6004;
const static unsigned short SNP__GET_CONNECTOR_ID					= 6005;
const static unsigned short SNP__GET_LOG_LEVEL_ID					= 6006;
const static unsigned short SNP__GET_SECTION_TYPE_ID				= 6007;
const static unsigned short SNP__GET_SECTION_ID						= 6008;
const static unsigned short SNP__GET_TIMER_ID						= 6009;
const static unsigned short SNP__GET_STD_TIMER_PROPERTY_ID			= 6010;
const static unsigned short SNP__GET_CONTROL_ID						= 6011;
const static unsigned short SNP__GET_SEGMENT_TYPE_ID				= 6012;
const static unsigned short SNP__IS_SEGMENT_STARTED					= 6013;
const static unsigned short SNP__IS_SEGMENT_TYPE_STARTED			= 6014;
const static unsigned short SNP__GET_SEGMENT_ID						= 6015;
const static unsigned short SNP__TEST_STARTED						= 6016;
const static unsigned short SNP__INITIALISATION_STARTED				= 6017;
const static unsigned short SNP__INITIALISATION_FINISHED			= 6018;
const static unsigned short SNP__TEST_STOPPED						= 6019;
const static unsigned short SNP__TEST_ABORTED						= 6020;
const static unsigned short SNP__FINALISATION_STARTED				= 6021;
const static unsigned short SNP__FINALISATION_FINISHED				= 6022;
const static unsigned short SNP__COMPONENT_INITIALISATION_STARTED	= 6023;
const static unsigned short SNP__COMPONENT_INITIALISATION_FINISHED	= 6024;
const static unsigned short SNP__COMPONENT_FINALISATION_STARTED		= 6025;
const static unsigned short SNP__COMPONENT_FINALISATION_FINISHED	= 6026;
const static unsigned short SNP__FINISH_SEGMENT						= 6027;
const static unsigned short SNP__TIMING								= 6028;
const static unsigned short SNP__LOG								= 6029;
const static unsigned short SNP__TIMER_PROPERTY						= 6030;
const static unsigned short SNP__STD_TIMER_PROPERTY					= 6031;
const static unsigned short SNP__CONTROL_CHANGE						= 6032;
const static unsigned short SNP__GET_RUNGUID						= 6033;
const static unsigned short SNP__GET_PARENT_RUNGUID					= 6034;
const static unsigned short SNP__SAMPLES							= 6035;
const static unsigned short SNP__HOST								= 6036;
const static unsigned short	SNP__GET_CONTROL_CHANGE_ID				= 6037;
const static unsigned short	SNP__BATCH								= 6038;

const static unsigned short SNP__QUERY_CREATE							= 6101;
const static unsigned short SNP__QUERY_DESTROY							= 6102;
const static unsigned short SNP__QUERY__REFRESH							= 6103;
const static unsigned short SNP__QUERY_GET_ROW_COUNT					= 6104;
const static unsigned short SNP__QUERY_GET_COLUMN_COUNT					= 6105;
const static unsigned short SNP__QUERY_GET_COLUMN_NAME					= 6106;
const static unsigned short SNP__QUERY_GET_CELL_AS_INT					= 6107;
const static unsigned short SNP__QUERY_GET_CELL_AS_STRING				= 6108;
const static unsigned short SNP__QUERY_GET_CELL_AS_FLOAT				= 6109;
const static unsigned short SNP__QUERY_GET_CELL_AS_INT_WITH_DEFAULT		= 6110;
const static unsigned short SNP__QUERY_GET_CELL_AS_STRING_WITH_DEFAULT	= 6111;
const static unsigned short SNP__QUERY_GET_CELL_AS_FLOAT_WITH_DEFAULT	= 6112;
const static unsigned short SNP__QUERY_GET_SERIALISED_RESULTSET_SIZE	= 6113;
const static unsigned short SNP__QUERY_GET_SERIALISED_RESULTSET			= 6114;
const static unsigned short SNP__UPDATE									= 6115;
const static unsigned short SNP__GET_TESTDEFINITION						= 6116;
const static unsigned short SNP__SET_TESTDEFINITION						= 6117;
const static unsigned short SNP__GET_TESTDEFINITION_DIGEST				= 6118;
const static unsigned short SNP__GET_RUNCOUNT							= 6119;
const static unsigned short SNP__QUERY_GET_JSON_RESULTSET_SIZE			= 6120;
const static unsigned short SNP__QUERY_GET_JSON_RESULTSET				= 6121;
const static unsigned short SNP__QUERY_GET_JSON_GRID_RESULTSET_SIZE		= 6123;
const static unsigned short SNP__QUERY_GET_JSON_GRID_RESULTSET			= 6124;
const static unsigned short SNP__QUERY_GET_FORMATTED_RESULTSET_SIZE		= 6125;
const static unsigned short SNP__QUERY_GET_FORMATTED_RESULTSET			= 6126;

const static unsigned short SNP__SEGMENTED_TIMINGS_QUERY__CREATE	= 6201;
const static unsigned short SNP__PERIODIC_TIMINGS_QUERY__CREATE		= 6202;
const static unsigned short SNP__SEGMENTED_SAMPLES_QUERY__CREATE	= 6203;
const static unsigned short SNP__PERIODIC_SAMPLES_QUERY__CREATE		= 6204;

const static unsigned short TSK__CREATE			= 10001;
const static unsigned short TSK__CREATE_EMPTY	= 10002;
const static unsigned short TSK__DESTROY		= 10003;
const static unsigned short TSK__GET_CONNECTOR	= 10004;
const static unsigned short TSK__GET_BEHAVIOUR	= 10005;


const static unsigned short TSK__MEDIATE					= 10101;
const static unsigned short TSK__MEDIATOR_PARAM_ADD			= 10102;
const static unsigned short TSK__MEDIATOR_PARAM_REPLACE		= 10103;
const static unsigned short TSK__MEDIATOR_PARAM_REMOVE		= 10104;
const static unsigned short TSK__MEDIATOR_PARAM_REMOVE_ALL	= 10105;
const static unsigned short TSK__MEDIATOR_PARAMS_RESET		= 10106;
const static unsigned short TSK__MEDIATOR_PARAMS_IS_DEFAULT = 10107;
const static unsigned short TSK__MEDIATOR_PARAMS_GET_COUNT	= 10108;
const static unsigned short TSK__MEDIATOR_PARAMS_GET_INDEX	= 10109;

const static unsigned short MED__CREATE_START				= 10201;
const static unsigned short MED__DESTROY					= 10202;
const static unsigned short MED__STOP						= 10203;
const static unsigned short MED__ABORT						= 10204;
const static unsigned short MED__IS_RUNNING					= 10205;
const static unsigned short MED__IS_COMPLETED				= 10206;
const static unsigned short MED__IS_SUCCESS					= 10207;
const static unsigned short MED__IS_EFFECTIVE				= 10208;
const static unsigned short MED__GET_STATUS_MESSAGE_COUNT	= 10211;
const static unsigned short MED__GET_STATUS_MESSAGES		= 10212;
const static unsigned short MED__TIMER_START				= 10213;
const static unsigned short MED__TIMER_STOP					= 10214;

static const unsigned short SHINT_PROT = 1;
static const unsigned short SHINT_STOR = 2;
static const unsigned short SHINT_CPWF = 3;
static const unsigned short SHINT_CPWD = 4;
static const unsigned short SHINT_TRAN = 5;	// NB: Duplicated in scapaapi.h
static const unsigned short SHINT_TCID = 6;

// SCAPA ENGINE INTEGRATION
typedef struct ScapaAPIClient
{
	SE_HANDLE *scapaEngineHandle;
	int		user;
	int		logLevel;
	BOOL	logToFile;
	BOOL	logToCBE;
	BOOL	dedicatedLogFile;
	BOOL	showUserId;
	BOOL	showClient;
	int		logArgMaxLen;
} ScapaAPIClient;


// ERROR HANDLING
typedef struct
{
	int id;
	char* msg;
} Error;

#define MAX_ERRORS				255
#define MAX_ERRTYPE_NAME_LEN	32

// LOGGER
class Logger
{
	private:

		int		level;
		void*	file;
		char*	host;
		char*	user;

		Error errors[MAX_ERRORS];
		int errorIndex;

		int NewErrorID();

		int logArgMaxLen;

	public:

		Logger(void);
		~Logger(void);

		void	InitLogLevel(char* methodDesc);
		void	SetLogLevel(int level);
		void	SetLogFile(const char *logFile, BOOL deleteFile);
		void	SetLogArgMaxLen(int maxLen);
		char*	GetLogFile();
		int		GetLogLevel();
		int		GetLogArgMaxLen();
		char*	GetHostName();
		char*	GetNTStatusMsg(ULONG ntStatus);
		BOOL	doLog(ScapaAPIClient *client, int type, short mode);
		int		Log(struct ScapaAPIClient *client, int type, int error, int errType, int* errId, int* errMsgLen, const char *component, char *msg, ...);

		void	Trim(char *str, char **trm);

		int NewID();

		int GetErrorIndex(int id);
		int GetErrorMessage(int id, char* msg, unsigned int* capacity);
		void GetErrTypeName(int errType, char* name, unsigned int* capacity);
};
extern Logger* logger;

// MANAGEMENT STRUCTURES
typedef struct
{
	int id;
	SE_XChannel channel;
	CRITICAL_SECTION cs;
} Controller;

typedef struct
{
	int id;
	SE_XChannel channel;
	int controllerID;
	CRITICAL_SECTION cs;
} TestController;

typedef struct
{
	int id;
	char* name;
	int testControllerID;
} TestComponent;

typedef struct
{
	int id;					// ID of this struct instance
	int queryID;			// ID of the corresponding query managed by the TestController
	int testControllerID;	// ID of the local TestController struct, whose connection we need to use
} Query;

typedef struct
{
	int id;					// ID of this struct instance
	int queryID;			// ID of the corresponding query managed by the Controller
	int controllerID;		// ID of the local Controller struct, whose connection we need to use
} SnapshotQuery;

typedef struct
{
	int id;					// ID of this struct instance
	int taskID;				// ID of the corresponding task managed by the Controller
	int controllerID;		// ID of the local Controller struct, whose connection we need to use
} Task;

typedef struct
{
	int id;					// ID of this struct instance
	int mediationID;		// ID of the corresponding capture/mediation session managed by the Controller
	int taskID;				// ID of the local Task struct, which is the target of the capture session
} Mediation;

typedef struct
{
	int id;
	PDH_HQUERY query;
	HCOUNTER* queryCounters;
	int countersCount;
	DWORD lastSample;
	int samplesCount;
	
	char** instances;
	int* instanceCounts;
	int instancesCount;
} PdhQuery;

typedef struct
{
	int id;							// ID of this struct instance
	short type;
	int objectType;
	int objectId;
	char* driver;
	char* url;
} DatabaseConnection;

typedef struct
{
	int id;
	int realQueryId;
	int databaseConnectionId;
} DatabaseQueryResult;


typedef struct
{
	int id;					// ID of this struct instance
	int telgrafWriterId;	// ID of the corresponding TelegrafWriter session managed by the TestController
	int testControllerID;	// ID of the local TestController struct, whose connection we need to use
} TelegrafWriter;


const static short CONTROLLER			= 0;
const static short TEST_CONTROLLER		= 1;
const static short TEST_COMPONENT		= 2;
const static short QUERY				= 3;
const static short SNAPSHOT_QUERY		= 4;
const static short TASK					= 5;
const static short MEDIATION			= 6;
const static short PDH_QUERY			= 7;
const static short DATABASE_CONNECTION	= 8;
const static short DATABASE_QUERY		= 9;
const static short TELEGRAF_WRITER		= 10;

#define MAX_CONTROLLERS				255
#define MAX_TEST_CONTROLLERS		255
#define MAX_TEST_COMPONENTS			255
#define MAX_QUERIES					255
#define MAX_SNAPSHOT_QUERIES		255
#define MAX_TASKS					255
#define MAX_MEDIATIONS				255
#define MAX_PDH_QUERIES				255
//#define MAX_DATABASE_CONNECTIONS	255

static char CONTROLLER_DESC[]				= "Controller";
static char TESTCONTROLLER_DESC[]			= "TestController";
static char TESTCOMPONENT_DESC[]			= "TestComponent";
static char QUERY_DESC[]					= "TestControllerQuery";
static char SNAPSHOT_QUERY_DESC[]			= "SnapshotQuery";
static char TASK_DESC[]						= "Task";
static char MEDIATION_DESC[]				= "Mediation";
static char PDH_QUERY_DESC[]				= "PdhQuery";
static char DATABASE_CONNECTION_DESC[]		= "DatabaseConnection";
static char DATABASE_QUERY_RESULT_DESC[]	= "DatabaseQueryResult";
static char TELEGRAF_WRITER_DESC[]			= "TelegrafWriter";

static char SCAPA_CONTROLLER_PREFIX[]		= "CON";
static char TEST_CONTROLLER_PREFIX[]		= "TST";
static char TEST_COMPONENT_PREFIX[]			= "CMP";
static char TEST_CONTROLLER_QUERY_PREFIX[]	= "TQU";
static char SNAPSHOT_QUERY_PREFIX[]			= "SQU";
static char TASK_PREFIX[]					= "TSK";
static char MEDIATION_PREFIX[]				= "MED";
static char PDH_QUERY_PREFIX[]				= "PDH";
static char DATABASE_CONNECTION_PREFIX[]	= "DBC";
static char DATABASE_QUERY_RESULT_PREFIX[]	= "DQR";
static char TELEGRAF_WRITER_PREFIX[]		= "TGF";
static char ERROR_PREFIX[]					= "ERR";

extern int connectBackPort;

extern Controller			controllers[];
extern TestController		testControllers[];
extern TestComponent		testComponents[];
extern Query				queries[];
extern SnapshotQuery		snapshotQueries[];
extern Task					tasks[];
extern Mediation			mediations[];
extern PdhQuery				pdhQueries[];

extern DatabaseConnection*	databaseConnections;
extern int databaseConnectionsCount;

extern DatabaseQueryResult* databaseQueries;
extern int databaseQueriesCount;

extern TelegrafWriter* telegrafWriters;
extern int telegrafWritersCount;

extern CRITICAL_SECTION testStartSerialiser;	// Note: this probably isn't necessary, but haven't done the tests to confirm it yet.

extern CRITICAL_SECTION controllerMngmntSerialiser;
extern CRITICAL_SECTION testControllerMngmntSerialiser;
extern CRITICAL_SECTION testComponentMngmntSerialiser;
extern CRITICAL_SECTION queryMngmntSerialiser;
extern CRITICAL_SECTION snapshotQueryMngmntSerialiser;
extern CRITICAL_SECTION taskMngmntSerialiser;
extern CRITICAL_SECTION mediationMngmntSerialiser;
extern CRITICAL_SECTION pdhQueryMngmntSerialiser;
extern CRITICAL_SECTION databaseConnectionMngmntSerialiser;
extern CRITICAL_SECTION databaseQueryMngmntSerialiser;
extern CRITICAL_SECTION telegrafWriterMngmntSerialiser;
extern CRITICAL_SECTION shSerialiser;

extern SE_XLibrary engineutils;
extern BOOL engineUtilsLoaded;

extern HANDLE pdhLibrary;

extern SE_TRACE_SST		SE_TraceSSTimer;
extern SE_TRACE_STATS	SE_TraceStats;
extern SE_TRACE_HOST	SE_TraceHost;

static unsigned int CONTROLLER_DEFAULT_PORT				= 10232;
static unsigned int CONTROLLER_DEFAULT_CONNECTBACK_PORT	= 10233;

static int DEFAULT_LOGGER_MAX_ARG_LEN = 2056;

#define LOCALHOST	("127.0.0.1")

#define SUCCESS_DESC							("Succeeded")
#define FAILURE_DESC							("Failed")

#define NEEDS_UPGRADE_DESC						("NeedsUpgrade")

#define NAME_DESC								("Name")
#define DESC_DESC								("Description")
#define VALUE_DESC								("Value")
#define WORKSPACE_DESC							("Workspace")
#define COMMAND_DESC							("Command")
#define LOG_LEVEL_DESC							("LogLevel")
#define LOG_TO_FILE_DESC						("LogToFile")
#define LOG_TYPE_DESC							("LogType")
#define LOG_MSG_DESC							("LogMessage")
#define LOG_ARG_MAX_LEN_DESC					("LogArgMaxLen")
#define NULL_DESC								("NULL")

#define FOLDER_DESC								("Folder")
#define FOLDER_PATH_DESC						("FolderPath")
#define FILE_PATH_DESC							("FilePath")
#define LAST_MODIFIED_DESC						("LastModified")
#define TASK_PATH_DESC							("TaskFilePath")
#define RESULT_PATH_DESC						("ResultFilePath")
#define TEST_PATH_DESC							("TestFilePath")
#define LIST_SEPARATOR_DESC						("ListSeparator")
#define PERIOD_DESC								("Period")
#define LOCAL_DESC								("Local")

#define FOLDERS_DESC							("Folders")
#define FILES_DESC								("Files")

#define TAG_NAME_DESC							("TagName")
#define TAG_VALUE_DESC							("TagValue")

#define STPPDB_DESC								("STPPDB")

#define PROJECT_NAME_DESC						("ProjectName")
#define PROJECT_NEWNAME_DESC					("ProjectNewName")

#define RESULTS_DESC							("ResultsDbs")
#define RESULTS_ID_DESC							("ResultsDbId")
#define RESULTS_NAME_DESC						("ResultsDbName")
#define RESULTS_PATH_DESC						("ResultsDbPath")
#define RESULTS_DESC_DESC						("ResultsDbDescription")
#define RESULTS_COUNT_DESC						("ResultsDbsCount")

#define TESTS_DESC								("Tests")
#define TEST_ID_DESC							("TestId")
#define TEST_IDS_DESC							("TestIds")
#define TEST_NAME_DESC							("TestName")
#define TEST_DESC_DESC							("TestDescription")
#define TESTS_COUNT_DESC						("TestsCount")
#define TESTCOMPONENT_NAMES_DESC				("TestComponentNames")
#define TEST_RESULTS_MODE_DESC					("TestResultsMode")
#define STPPDB_ID_DESC							("ResultsDatabaseId")

#define SNAPSHOTS_DESC							("Snapshots")
#define SNAPSHOT_ID_DESC						("SnapshotId")
#define SNAPSHOT_PATH_DESC						("SnapshotPath")
#define SNAPSHOT_NAME_DESC						("SnapshotName")
#define SNAPSHOTS_COUNT_DESC					("SnapshotsCount")

#define RUNS_DESC								("Runs")
#define RUN_ID_DESC								("RunId")
#define RUN_GUID_DESC							("RunGuid")
#define RUN_NAME_DESC							("RunName")
#define RUN_DESC_DESC							("RunDescription")
#define PARENT_RUN_ID_DESC						("ParentRunId")
#define PARENT_RUN_GUID_DESC					("ParentRunGuid")
#define RUNS_COUNT_DESC							("RunsCount")
#define RUNNING_DESC							("Running")
#define INTERACTIVE_DESC						("Interactive")

#define METRICS_DESC							("Metrics")
#define SECTIONS_FILTER_DESC					("SectionsFilter")
#define COMPONENTS_FILTER_DESC					("ComponentsFilter")
#define TIMERS_FILTER_DESC						("TimersFilter")
#define SAMPLED_METRICS_FILTER_DESC				("SampledMetricsFilter")
#define SEGMENTS_FILTER_DESC					("SegmentsFilter")
#define AGENTS_FILTER_DESC						("AgentsFilter")
#define ITERATIONS_FILTER_DESC					("IterationsFilter")

#define PERIOD_SIZE_DESC						("PeriodSize")
#define PERIOD_COUNT_DESC						("PeriodCount")
#define MAXTIME_DESC							("MaxTime")

#define SHOW_EMPTIES_DESC						("ShowEmpties")
#define SHOW_NAMES_DESC							("ShowNames")

#define FOLDER_ID_DESC							("FolderId")
#define PARENT_FOLDER_ID_DESC					("ParentFolderId")
#define TEMPLATES_FOLDER_ID_DESC				("TemplatesFolderId")
#define FOLDER_NAME_DESC						("FolderName")
#define FOLDER_DESC_DESC						("FolderDescription")
#define FOLDERS_COUNT_DESC						("FoldersCount")

#define WORKFLOWS_DESC							("Workflows")
#define WORKFLOW_ID_DESC						("WorkflowId")
#define WORKFLOW_NAME_DESC						("WorkflowName")
#define WORKFLOW_BEHAVIOUR_DESC					("WorkflowBehaviour")
#define WORKFLOWS_COUNT_DESC					("WorkflowsCount")

#define SCENARIOS_DESC							("Scenarios")
#define SCENARIO_ID_DESC						("ScenarioId")
#define SCENARIO_NAME_DESC						("ScenarioName")
#define SCENARIO_BEHAVIOUR_DESC					("ScenarioBehaviour")
#define SCENARIOS_COUNT_DESC					("ScenariosCount")

#define PLACEHOLDER_NAME_DESC					("PlaceholderName")
#define PLACEHOLDER_NAMES_DESC					("PlaceholderNames")

#define COMPONENTS_DESC							("Components")
#define COMPONENT_ID_DESC						("ComponentId")
#define COMPONENT_NAME_DESC						("ComponentName")
#define COMPONENT_DESC_DESC						("ComponentDescription")
#define COMPONENT_TYPE_DESC						("ComponentType")
#define COMPONENT_TYPES_DESC					("ComponentTypes")
#define COMPONENTS_COUNT_DESC					("ComponentsCount")
#define COMPONENT_BEHAVIOUR_DESC				("ComponentBehaviour")
#define COMPONENT_MAPPING_ID_DESC				("ComponentMappingId")
#define COMPONENT_MAPPING_TYPE_DESC				("ComponentMappingType")
#define COMPONENT_MAPPING_COUNT_DESC			("ComponentMappingCount")
#define COMPONENT_HINT_DESC						("ComponentHint")
#define COMPONENT_DEPRECATED_DESC				("ComponentDeprecated")

#define BEHAVIOUR_DESC							("Behaviour")
#define BEHAVIOUR_ID_DESC						("BehaviourId")
#define BEHAVIOUR_MAPPING_ID_DESC				("BehaviourMappingId")
#define BEHAVIOUR_MAPPING_TYPE_DESC				("BehaviourMappingType")
#define BEHAVIOUR_MAPPING_NAME_DESC				("BehaviourMappingName")
#define BEHAVIOUR_BEHAVIOUR_DESC				("BehaviourBehaviour")
#define BEHAVIOUR_DIGEST_DESC					("BehaviourDigest")
#define BEHAVIOUR_SIZE_DESC						("BehaviourSize")
#define BEHAVIOUR_HINT_DESC						("BehaviourHint")
#define BEHAVIOUR_DEPRECATED_DESC				("BehaviourDeprecated")

#define SNAPSHOT_NAME_DESC						("SnapshotName")
#define SNAPSHOT_DESC_DESC						("SnapshotDescription")
#define SNAPSHOT_NEWNAME_DESC					("SnapshotNewName")
#define SNAPSHOT_RUN_GUID_DESC					("SnapshotRunGuid")
#define TESTCOMPONENT_NAME_DESC					("TestComponentName")
#define TESTCOMPONENT_NEWNAME_DESC				("TestComponentNewName")
#define TESTCOMPONENT_BEHAVIOUR_DESC			("TestComponentBehaviour")
#define TEST_DEFINITION_DESC					("TestDefinition")
#define TEST_GUID_DESC							("TestGUID")

#define ENGINE_DISTRIBUTION_DESC				("EngineDistribution")
#define ENGINE_DISTRIBUTION_REPORT_DESC			("EngineDistributionReport")
#define ENGINE_MULTPROCESS_DESC					("EngineMultiProcessMode")
#define ENGINE_CONTROLLER_HOST_DESC				("EngineControllerHost")
#define ENGINE_AGENT_HOST_DESC					("EngineAgentHost")
#define ENGINE_AGENT_HOSTS_DESC					("EngineAgentHosts")
#define ENGINE_PROTOCOL_DESC					("EngineProtocol")
#define ENGINE_PORT_DESC						("EnginePort")
#define ENGINE_HOST_DESC						("EngineHost")

#define SEGMENT_NAME_DESC						("SegmentName")

#define SQL_STATEMENT_DESC						("SQLStatement")
#define SQL_STATEMENT_SIZE_DESC					("SQLStatementSize")
#define ROW_DESC								("Row")
#define COL_DESC								("Col")
#define ROW_COUNT_DESC							("RowCount")
#define COL_COUNT_DESC							("ColumnCount")
#define COL_NAME_DESC							("ColumnName")
#define DEFAULT_CELL_VALUE_DESC					("DefaultCellValue")
#define INT_VALUE_DESC							("IntValue")
#define FLOAT_VALUE_DESC						("FloatValue")
#define STRING_VALUE_DESC						("StringValue")
#define TOLERATE_INDEX_OUT_OF_BOUNDS_DESC		("TolerateIndexOutOfBounds")
#define UPDATE_COUNT_DESC						("UpdateCount")

#define SERIALISED_QUERY_RESULTSET_DESC			("SerialisedResultSet")
#define SERIALISED_QUERY_RESULTSET_SIZE_DESC	("SerialisedResultSetSize")
#define JSON_QUERY_RESULTSET_DESC				("JSONResultSet")
#define JSON_QUERY_RESULTSET_SIZE_DESC			("JSONResultSetSize")
#define FORMATTED_QUERY_RESULTSET_DESC			("FormattedResultSet")
#define FORMATTED_QUERY_RESULTSET_SIZE_DESC		("FormattedResultSetSize")
#define FORMAT_DESC								("Format")
#define CUSTOMISATIONS_DESC						("Customisations")

#define INCLUDE_TITLES_DESC						("IncludeTitles")
#define INCLUDE_TYPES_DESC						("IncludeTypes")
#define INCLUDE_DATA_DESC						("IncludeData")

#define	TIMER_NAME_DESC							("TimerName")
#define	METRIC_DESC								("Metric")
#define	AGGREGATION_DESC						("Aggregation")
#define	INDEX_DESC								("Index")
#define START_INDEX_DESC						("StartIndex")
#define COUNT_DESC								("Count")

#define	WINDOW_TYPE_DESC						("WindowType")
#define	WINDOW_SIZE_DESC						("WindowSize")
#define ENFORCE_FULL_WINDOW_DESC				("EnforceFullWindow")
#define THRESHOLD_DESC							("Threshold")
#define IS_UPPER_DESC							("IsUpper")
#define TIMEOUT_DESC							("Timeout")

#define PTD_DESC								("PortableTestDefinition")

#define PORT_DESC								("Port")
#define PORTS_DESC								("Ports")

#define CONNECTOR_DESC							("ApplicationConnector")
#define CONNECTORS_DESC							("ApplicationConnectors")
#define TASK_DESC								("Task")
#define TEMPLATISED_TASK_DESC					("TemplatisedTask")
#define COLLATOR_DESC							("Collator")
#define COLLATORS_DESC							("Collators")
#define COLLATOR_NAME_DESC						("CollatorName")
#define COLLATOR_DESC_DESC						("CollatorDescription")
#define MEDIATOR_DESC							("Mediator")
#define MEDIATORS_DESC							("Mediators")
#define MEDIATOR_NAME_DESC						("MediatorName")
#define MEDIATOR_DESC_DESC						("MediatorDescription")
#define MEDIATOR_IS_COLLATOR_DESC				("MediatorIsCollator")
#define MEDIATOR_IS_STOPPABLE_DESC				("MediatorIsStoppable")
#define MEDIATOR_IS_TIMEABLE_DESC				("MediatorIsTimeable")
#define PARAMETER_DESC							("Parameter")
#define PARAMETERS_DESC							("Parameters")
#define PARAMETERS_COUNT_DESC					("ParametersCount")
#define USING_DEFAULT_PARAMETERS_DESC			("UsingDefaultParameters")
#define REPLACEMENT_PARAMETER_DESC				("ReplacementParameter")
#define VARIANT_DESC							("Variant")
#define VARIANTS_DESC							("Variants")

#define MEDIATION_IS_RUNNING_DESC				("MediationIsRunning")
#define MEDIATION_IS_COMPLETED_DESC				("MediationIsCompleted")
#define MEDIATION_IS_SUCCESS_DESC				("MediationIsSuccess")
#define MEDIATION_IS_EFFECTIVE_DESC				("MediationIsEffective")
#define MEDIATION_STATUS_MSG_COUNT_DESC			("MediationStatusMessageCount")
#define MEDIATION_STATUS_MSG_DESC				("MediationStatusMessages")


#define CONCURRENCY_DESC						("Concurrency")
#define ITERATIONS_DESC							("Iterations")
#define RESPONSE_TIME_DESC						("ResponseTime")
#define WAIT_TIME_DESC							("WaitTime")
#define API_FAILS_COUNT_DESC					("ApiFailsCount")
#define TIMESTAMP_DESC							("TimeStamp")

#define INITIALISATION_CONCURRENCY_DESC			("InitialisationConcurrency")
#define FINALISATION_CONCURRENCY_DESC			("FinalisationConcurrency")
#define POPULATION_DESC							("Population")
#define ADDITIONAL_USERS_DESC					("AdditionalUsers")
#define SIMULATED_WAIT_TIME_DESC				("SimulatedWaitTime")
#define AUTORAMP_DESC							("AutoRampMode")
#define USERRAMP_PERIOD_DESC					("UserRampPeriod")
#define AUTORAMP_MULTIPLER_DESC					("AutoRampResponseTimeMultiplier")
#define TASK_SEQPICK_STARTINDEX_DESC			("TaskSequentialPickerStartIndex")
#define DRIVING_CONCURRENCY_DESC				("DrivingConcurrency")
#define DRIVING_PERIOD_DESC						("DrivingPeriod")
#define DRIVING_MODE_DESC						("DrivingMode")
#define SCRIPT_WAIT_MULTIPLIER_DESC				("ScriptWaitTimeMultiplier")

#define INITIALISE_SUCCESS_COUNT_DESC			("InitialiseSuccessCount")
#define FINALISE_SUCCESS_COUNT_DESC				("FinaliseSuccessCount")

#define DATA_COLLECTION_HOSTS_DESC				("DataCollectionHosts")
#define DATA_COLLECTION_COUNTERS_DESC			("Counters")
#define	SAMPLE_PERIOD_DESC						("SamplePeriod")
#define COMPONENT_PER_HOST_DESC					("ComponentPerHost")

#define TELEGRAF_CONFIG_DESC					("TelegrafConfig")

#define SECRET_DESC								("Secret")
#define SECRET_MASK								("********")
#define ENCRYPTED_DESC							("Encrypted")
#define SECURITY_STATUS_DESC					("SecurityStatus")
#define PWD_FILE_STATUS_DESC					("PwdFileStatus")
#define KEY_DESC								("Key")
#define KEYS_DESC								("Keys")
#define KEY_DATA_DESC							("KeyData")

int NewID();

char* GetMethodName(unsigned short method);
int GetErrorMessageImpl(char* methodDesc, int id, char* msg, unsigned int* capacity);
int GetErrTypeNameImpl(char* methodDesc, int errType, char* name, unsigned int* capacity);

int SetLogLevel(ScapaAPIClient *client, int level);
int GetLogLevel(ScapaAPIClient *client, unsigned int* level);
int LogMessage(ScapaAPIClient *client, char* msg, int type);
int SetConnectBackPort(ScapaAPIClient *client, int port);

int SetLogArgMaxLen(ScapaAPIClient *client, int maxLen);
int GetLogArgMaxLen(ScapaAPIClient *client, unsigned int* maxLen);

int Sleep(ScapaAPIClient *client, int millis);

int ConnectController(ScapaAPIClient *client, int* errId, int* errMsgLen, short method, char *host, int port, int* newControllerId);
int GetControllerIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int DisconnectController(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId);
int JConnectController(JNIEnv* env, jobject caller, jstring jHost, jint jPort);
int JDisconnectController(JNIEnv* env, jobject caller);
int IsControllerLocal(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, unsigned int* isLocal);
jint JIsControllerLocal(JNIEnv* env, jobject caller);

int ControllerSynchExecCommand(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int id, char* cmd, char* workingDir, int exitCodeValidator, int* exitCode, char* output, unsigned int* capacity);

int CreateTestController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerID, short creationType, int testControllerPort, int *newTestControllerId);
//int NewTestController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerId, int* index);
int GetTestControllerIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int DestroyTestController(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, short destructionType);
int JCreateTestController(JNIEnv* env, jobject caller, short creationType, int testControllerPort);
int JDestroyTestController(JNIEnv* env, jobject caller, short destructionType);

int TestControllerConfigureFromPTD(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* ptd);
int TestControllerConfigureFromTask(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* task);
int TestControllerConfigureAddTestComponent(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerID, char* name, char* task, int *testComponentID);
int TestControllerGetTestComponent(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int testControllerID, char* testComponentName, int* testComponentId);

int NewTestComponent(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* componentName, int* index);
void clearTestComponentSlot(int index);
int GetTestComponentIndexById(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int GetTestComponentIndexByName(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, char* componentName, int* index);

void DestroyTestComponents(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerID);
void DestroyTelegrafWriters(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerID);

int CreateTestControllerQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int testControllerID, int *queryID, char* sql);
int GetQueryIndexById(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int DestroyTestControllerQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int queryID);
int JCreateTestControllerQuery(JNIEnv* env, jobject caller, char *methodDesc);
int JDestroyTestControllerQuery(JNIEnv* env, jobject caller, char *methodDesc);

int CreateSnapshotQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* sql);
int GetSnapshotQueryIndexById(ScapaAPIClient* client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int DestroySnapshotQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryID);
int JCreateSnapshotQuery(JNIEnv* env, jobject caller, char *methodDesc);
int JDestroySnapshotQuery(JNIEnv* env, jobject caller, char *methodDesc);
int CreateSnapshotNamedSegmentsTimingsReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames);
int JCreateSnapshotNamedSegmentsTimingsReport(JNIEnv* env, jobject caller, char *methodDesc);
int CreateSnapshotPeriodicTimingsReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames);
int JCreateSnapshotPeriodicTimingsReport(JNIEnv* env, jobject caller, char *methodDesc);

int CreateSnapshotNamedSegmentsSamplesReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames);
int JCreateSnapshotNamedSegmentsSamplesReport(JNIEnv* env, jobject caller, char *methodDesc);
int CreateSnapshotPeriodicSamplesReport(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *queryID, char* projectName, char* snapshotId, char* runId, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long periodMaxTime, char* agentsFilter, char* iterationsFilter, int showEmptyTimers, int showNames);
int JCreateSnapshotPeriodicSamplesReport(JNIEnv* env, jobject caller, char *methodDesc);

int CreateTask(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int controllerID, int *taskID, char* seed, BOOL empty);
int GetTaskIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int DestroyTask(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int taskID);
int JCreateTask(JNIEnv* env, jobject caller, char *methodDesc, BOOL empty);
int JDestroyTask(JNIEnv* env, jobject caller, char *methodDesc);

int CreateAndStartMediation(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int taskID, char* collatorID, int *captureID);
int GetMediationIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int DestroyMediation(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int captureID);
int JCreateAndStartMediation(JNIEnv* env, jobject caller, char *methodDesc, jstring jCollatorID);
int JDestroyMediation(JNIEnv* env, jobject caller, char *methodDesc);

int CreatePdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, int* queryId, char *host, char* counters);
int DestroyPdhQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId);
int SamplePdhQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryID);

int startDataCollector(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int controllerId, int *newTestControllerId, char* name, char* clientHost, char* dcHosts, char* counters, int samplePeriod, int logLevel, int logToFile, int componentPerHost, char* resultsDb, char* parentRunGuid);

int GetDatabaseConnectionIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int CreateDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int objectType, int objectId, short connectionType, int* connectionId, char* driver, char* url);
int DestroyDatabaseConnection(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int connectionId);
int GetProjectNameAndSnapshotIdFromDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, DatabaseConnection* db, char** projectName, char** snapshotId);
int UpdateDatabase(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, char* sql);
int CreateStppdbSegmentedTimingsQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames);
int CreateStppdbPeriodicTimingsQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, int* queryId, char* runGuid, char* metrics, char* sectionsFilter, char* componentsFilter, char* timersFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames);
int CreateStppdbSegmentedSamplesQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, int connectionId, int* queryId, char* runGuid, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, char* segmentsFilter, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames);
int CreateStppdbPeriodicSamplesQuery(ScapaAPIClient* client, int* errId, int* errMsgLen, char*methodDesc, int connectionId, int* queryId, char* runGuid, char* sampledMetricsFilter, char* sectionsFilter, char* componentsFilter, int periodSize, int periodCount, long long maxTime, char* agentsFilter, char* iterationsFilter, int showEmpties, int showNames);

int CreateTestControllerDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int testControllerId, int* connectionId);
int CreateStppdbFileDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* stppdbFilePath);
int CreateProjectSnapshotDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName, char* snapshotId);
int CreateProjectTestDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName, char* testId);
int CreateProjectResultsDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName, char* resultsDbId);
int CreateProjectDatabaseConnection(ScapaAPIClient *client, int* errId, int* errMsgLen, int controllerId, int* connectionId, char* projectName);

int JCreateTestControllerDatabaseConnection(JNIEnv* env, jobject caller);
int JCreateStppdbFileDatabaseConnection(JNIEnv* env, jobject caller);
int JCreateProjectSnapshotDatabaseConnection(JNIEnv* env, jobject caller);
int JCreateProjectTestDatabaseConnection(JNIEnv* env, jobject caller);
int JCreateProjectResultsDatabaseConnection(JNIEnv* env, jobject caller);
int JCreateProjectDatabaseConnection(JNIEnv* env, jobject caller);
int JDestroyDatabaseConnection(JNIEnv* env, jobject caller);
int JUpdateDatabase(JNIEnv* env, jobject caller, jstring jSql);

int NewDatabaseQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int databaseConnectionId, int* index);
void clearDatabaseQuery(DatabaseQueryResult* query);
int GetDatabaseQueryIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int CreateDatabaseQueryResult(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, int databaseConnectionId, int* queryId, char* sql, BOOL readOnly);
int DestroyDatabaseQueryResult(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId);
int GetDatabaseQueryResultRowCount(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, unsigned int* rowCount);
int GetDatabaseQueryResultColumnCount(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, unsigned int* colCount);
int GetDatabaseQueryResultColumnName(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, int columnIndex, char* columnName, unsigned int* capacity);
int	GetDatabaseQueryResultCellValue(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, int rowIndex, int columnIndex, char* cellValue, unsigned int* capacity);
int	GetDatabaseQueryResultCellValueWithDefault(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, int rowIndex, int columnIndex, int indexOutOfBoundsTolerance, char* defaultValue, char* cellValue, unsigned int* capacity);
int	GetDatabaseQueryResultFormatted(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, char* format, char* resultSet, unsigned int* capacity);
int	GetDatabaseQueryResultFormattedSize(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, char* format, unsigned int* resultSetSize);
int RefreshDatabaseQueryResult(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId);
int GetDatabaseQueryResultUpdateCount(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int queryId, unsigned int* updateCount);

int JCreateDatabaseQueryResult(JNIEnv* env, jobject caller, char *methodDesc);
int JDestroyDatabaseQueryResult(JNIEnv* env, jobject caller, char *methodDesc);
jint JGetDatabaseQueryResultRowCount(JNIEnv* env, jobject caller, char *methodDesc);
jint JGetDatabaseQueryResultColumnCount(JNIEnv* env, jobject caller, char *methodDesc);
jstring JGetDatabaseQueryResultColumnName(JNIEnv* env, jobject caller, char *methodDesc, int columnIndex);
jstring JGetDatabaseQueryResultCellValue(JNIEnv* env, jobject caller, char *methodDesc, int rowIndex, int columnIndex);
jstring JGetDatabaseQueryResultCellValueWithDefault(JNIEnv* env, jobject caller, char *methodDesc, int rowIndex, int columnIndex, int indexOutOfBoundsTolerance, jstring jDefaultValue);
jstring JGetDatabaseQueryResultFormatted(JNIEnv* env, jobject caller, char *methodDesc, jstring jFormat);
jint JGetDatabaseQueryResultFormattedSize(JNIEnv* env, jobject caller, char *methodDesc, jstring jFormat);
int JRefreshDatabaseQueryResult(JNIEnv* env, jobject caller, char *methodDesc);
jint JGetDatabaseQueryResultUpdateCount(JNIEnv* env, jobject caller, char *methodDesc);

int JCreateStppdbSegmentedTimingsQuery(JNIEnv* env, jobject caller);
int JCreateStppdbPeriodicTimingsQuery(JNIEnv* env, jobject caller);
int JCreateStppdbSegmentedSamplesQuery(JNIEnv* env, jobject caller);
int JCreateStppdbPeriodicSamplesQuery(JNIEnv* env, jobject caller);

int NewTelegrafWriter(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, int testControllerId, int* index);
void clearTelegrafWriter(TelegrafWriter* telegraf);
int GetTelegrafWriterIndexById(ScapaAPIClient *client, BOOL log, int* errId, int* errMsgLen, char* methodDesc, int id, int* index);
int CreateTelegrafWriter(ScapaAPIClient *client, int* errId, int* errMsgLen, char *methodDesc, int testControllerId, int* writerId, char* config, int period);
int ExcludeComponentFromTelegrafWriter(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int writerId, int componentId, BOOL exclude);
int DestroyTelegrafWriter(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, int writerId);

int JCreateTelegrafWriter(JNIEnv* env, jobject caller, char *methodDesc);
int JDestroyTelegrafWriter(JNIEnv* env, jobject caller, char *methodDesc);
int JExcludeComponentFromTelegrafWriter(JNIEnv* env, jobject caller, char *methodDesc, jint componentId, jboolean exclude);

// DATA EXCHANGE (PROTOCOL) UTILITY FUNCTIONS

BOOL constructMethodDesc(char** result, char* methodDesc, int objectType, int objectId, short functionId, char* argsDescFmt, ...);
BOOL constructMethodDesc2(char** result, char* methodDesc, int objectType, int objectId, short functionId, char* argsDescFmt, va_list list);

int IsValidStringArg(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* argumentDescription, char* argumentValue, BOOL allowEmpty);
int SendInstruction(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, short objectType, int objectId, short functionId, SE_XChannel* channel, CRITICAL_SECTION** cs);

int VoidTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* fmt, ...);
int JVoidTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* fmt, ...);

int IntTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* intDesc, unsigned int* intVal, char* fmt, ...);
jint JIntTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, char* fmt, ...);

int StringTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* strDesc, char* str, unsigned int* strCapacity, char* fmt, ...);
jstring JStringTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, unsigned int initialCapacity, char* fmt, ...);

int LongTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* longDesc, long long* longVal, char* fmt, ...);
jlong JLongTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, char* fmt, ...);

int FloatTransaction(ScapaAPIClient* client, int* errId, int* errMsgLen, char *methodDesc, short objectType, int objectId, short functionId, char* floatDesc, float* floatVal, char* fmt, ...);
jfloat JFloatTransaction(JNIEnv* env, jobject caller, char *methodDesc, short objectType, short functionId, char* resultDesc, char* fmt, ...);

void startSerialTransaction(ScapaAPIClient *client, char* methodDesc, CRITICAL_SECTION *cs, CRITICAL_SECTION **pcs);
void finishSerialTransaction(ScapaAPIClient *client, char* methodDesc, CRITICAL_SECTION **cs, BOOL succeeded);


// NETWORK UTILITY FUNCTIONS

int SendShort(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned short data);
int SendInt(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned int data);
int SendLong(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, long long data);
int SendFloat(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, float data);
int SendString(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char* data);
int RecvShort(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned short* data);
int RecvInt(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, unsigned int* data);
int RecvLong(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, long long* data);
int RecvFloat(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, float* data);
int RecvString(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char* data, unsigned int* capacity, BOOL logCapacityError);
int RecvChars(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel, char** data);
int RecvResult(ScapaAPIClient* client, int* errId, int* errMsgLen, char* methodDesc, SE_XChannel* channel);
BOOL isLocalHost(ScapaAPIClient* client, char* methodDesc, const char* host);



// JNI UTILITY FUNCTIONS

char* GetInstanceClassName(JNIEnv* env, jobject obj);
char* GetStaticClassName(JNIEnv* env, jobject jobj);

char* GetThrowableToString(JNIEnv* env, jthrowable throwable);

void LogInstanceClassName(char* methodDesc, char* classDesc, JNIEnv* env, jobject jobj);
void LogStaticClassName(char* methodDesc, char* classDesc, JNIEnv* env, jobject jobj);

int LogFailureGetMethodID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject caller, char* method, char* signature, jthrowable exc);
int LogExceptionCallMethod(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject caller, char* method, char* signature, jthrowable exc);
int LogExceptionJNIFunction(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, char* function, jthrowable exc);

void ThrowException(char* methodDesc, JNIEnv* env, int errType, int errId, int errMsgLen);

int Java2NativeString(int *errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jstring j, char** n);
int Native2JavaString(int *errId, int* errMsgLen, char* methodDesc, JNIEnv* env, char* n, jstring* pj);

int GetIntFromJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, int* value);
int SetIntOnJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, int value);
int SetFloatOnJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, float value);
int GetStringFromJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, char** value);
int SetStringOnJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, char* value);
int GetLongFromJObject(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, char* javaMethodName, long long* value);

int GetID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id);
int SetID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int id);
int GetControllerID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id);
int GetTestControllerID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id);
int GetTaskID(int* errId, int* errMsgLen, char* methodDesc, JNIEnv* env, jobject object, int* id);


// File Utility Functions
int checkFilePath(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char *filename);
void replaceEnvironmentVars(const char *src, char **res);
int getEnvironmentVariable(const char *varName, char **value);
int dumpToFile(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* path, char* content, BOOL overwrite);

// Perfmon Data Helper (Pdh) Utility Functions
int browsePdhCounters(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* query);
int createPdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, char* host, char* counters, PdhQuery* query);
int samplePdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, PdhQuery* query);
int destroyPdhQuery(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, PdhQuery* query);

// String Utility Functions 
char** splitString(const char* str, const char* sepStr, BOOL trim, int* count);
char* bytesToHex(char* bytesdata, int fsize);
char* hexToBytes(char* hexdata, int hexsize);
char* base64Encode(const unsigned char *input, size_t inlen);
size_t base64Decode(ScapaAPIClient *client, int* errId, int* errMsgLen, char* methodDesc, const char *input, unsigned char **output);

void stdHash(char* methodDesc, int* errId, int* errMsgLen, char* str, char* result);

int shIni(char* methodDesc, int* errId, int* errMsgLen);
int shFin(char* methodDesc, int* errId, int* errMsgLen);
int shNewKey(char* methodDesc, char* secret, char* key, unsigned int* keyCap, int* errId, int* errMsgLen);
int shCacheKey(char* methodDesc, int* errId, int* errMsgLen, char* id, char* key, int* iKey);
unsigned int shCap(unsigned int len);
int shIn(char* methodDesc, int iKey, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen);
int shOut(char* methodDesc, int iKey, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen);
int shInIntrnl(char* methodDesc, short id, char* pl, char* en, unsigned int* enCap, int* errId, int* errMsgLen);
int shOutIntrnl(char* methodDesc, short id, char* en, char* pl, unsigned int* plCap, int* errId, int* errMsgLen);
void shIntrnl(char* methodDesc, int ik, char* plain, int* errId, int* errMsgLen);

#endif

