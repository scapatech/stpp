/*
 * Created on 06-Oct-2011
 */
package com.scapatech.controller;

/**
 * @author Neil Sanderson
 */
public class SCProtocol 
{
	public static String API_NO_LONGER_SUPPORTED = "API is no longer supported.";
	
	public static final int SC_DEFAULT_PORT					= 10232;
	public static final int SC_DEFAULT_RECONNECTION_PORT	= 10233;

		// Error Types
	public static final int INTERNAL_ERR		= 1;
	public static final int USEAGE_ERR			= 2;
	public static final int CONNECTIVITY_ERR	= 3;
	public static final int ENVIRONMENT_ERR		= 4;
	public static final int VERSION_ERR			= 5;
	public static final int CAPACITY_ERR		= 6;
	public static final int USERDEF_ERR			= 7;
	public static final int BOUNDS_ERR			= 8;
	public static final int NULL_ERR			= 9;
	public static final int TYPE_ERR			= 10;
	public static final int TIMEOUT_ERR			= 11;
	public static final int DATA_ERR			= 12;
	
	public static final int TESTCONFIG_ERR 		= 101;
	public static final int TESTCOMPILE_ERR		= 102;
	public static final int TESTDISTRIB_ERR		= 103;
	public static final int TESTINI_ERR			= 104;
	public static final int TESTEXE_ERR			= 105;
	public static final int TESTFIN_ERR			= 106;
	

	// ScapaController Protocol Codes
	
	public static final short SC__CONNECT								= 2001;
	public static final short SC__DISCONNECT							= 2002;
	public static final short SC__PING									= 2003;
	public static final short SC__GET_WORKSPACE							= 2004;
	public static final short SC__SYNCH_EXEC_CMD						= 2005;
	public static final short SC__CONNECT_TESTCONTROLLER_USING_PORT		= 2006;
	public static final short SC__CONNECT_TESTCONTROLLER_USING_ID		= 2007;
	public static final short SC__VALIDATE_ENGINE_DISTRIBUTION			= 2008;
	public static final short SC__CREATE_TESTCONTROLLER					= 2009;
	public static final short SC__CREATE_TESTCONTROLLER_INPROC			= 2010;
	public static final short SC__SET_LOG_LEVEL							= 2011;
	public static final short SC__GET_LOG_LEVEL							= 2012;
	public static final short SC__RUN_SNAPSHOT							= 2013;	// Deprecated
	public static final short SC__LOG									= 2014;
	public static final short SC__AUTOCONNECT_TESTCONTROLLER			= 2015;
	public static final short SC__RUN_RESULTSDB_SNAPSHOT				= 2016;
	public static final short SC__UPGRADE								= 2017;
	public static final short SC__NEEDS_UPGRADE							= 2018;
	public static final short SC__GET_TESTCONTROLLER_PORTS				= 2019;
	public static final short SC__IS_LOCAL								= 2020;		// Not really needed here since the identified function is pure client-side.
	public static final short SC__REG_TESTCONTROLLER					= 2021;

	public static final short SC__GET_SECURITY_STATUS	= 2040;
	public static final short SC__CHANGE_PWD			= 2041;
	public static final short SC__GET_PWD_FILE_STATUS	= 2042;
	public static final short SC__SET_PWD_FILE_STATUS	= 2043;
	public static final short SC__UNLOCK				= 2044;
	public static final short SC__LOCK					= 2045;
	public static final short SC__AUTO_UNLOCK			= 2046;
	public static final short SC__AUTO_LOCK				= 2047;
	public static final short SC__CREATE_KEY			= 2048;
	public static final short SC__GET_KEYS				= 2049;
	public static final short SC__GET_KEY_VALUE			= 2050;
	public static final short SC__SET_KEY_DESCRIPTION	= 2051;
	public static final short SC__GET_KEY_DESCRIPTION	= 2052;
	public static final short SC__DELETE_KEY			= 2053;
	public static final short SC__EXPORT_KEY			= 2054;
	public static final short SC__IMPORT_KEY			= 2055;
	public static final short SC__ENCRYPT				= 2056;
	public static final short SC__DECRYPT				= 2057;
	
	
	public static final short SC__GET_CONNECTORS			= 2101;
	public static final short SC__GET_COLLATORS				= 2102;
	public static final short SC__GET_MEDIATORS				= 2103;
	public static final short SC__GET_MEDIATOR_NAME			= 2104;
	public static final short SC__GET_MEDIATOR_DESCRIPTION	= 2105;
	public static final short SC__GET_MEDIATOR_IS_COLLATOR	= 2106;
	public static final short SC__GET_MEDIATOR_IS_STOPPABLE	= 2107;
	public static final short SC__GET_MEDIATOR_IS_TIMEABLE	= 2108;

	
	// TestController Protocol Codes
	public static final short STC__SET_LOG_LEVEL	= 3001;
	public static final short STC__GET_LOG_LEVEL	= 3002;
	public static final short STC__DESTROY			= 3003;
	public static final short STC__ABORT			= 3004;
	public static final short STC__DISCONNECT		= 3005;
	public static final short STC__LOG				= 3006;
	
	public static final short STC__PING								= 3100;	// Protocol only
	public static final short STC__GET_NAME							= 3101;
	public static final short STC__SET_NAME							= 3102;
	public static final short STC__SET_ENGINE_DISTRIBUTION			= 3103;
	public static final short STC__CONFIGURE_FROM_PTD				= 3104;
	public static final short STC__CONFIGURE_FROM_TASK				= 3105;
	public static final short STC__CONFIGURE_ADD_TASK				= 3106;
	public static final short STC__GET_TESTCOMPONENT				= 3107;
	public static final short STC__SET_INITIALISATION_CONCURRENCY	= 3108;
	public static final short STC__SET_FINALISATION_CONCURRENCY		= 3109;
	public static final short STC__SET_RESULTS_DATABASE_PATH		= 3110;
	public static final short STC__GET_RESULTS_DATABASE_PATH		= 3111;
	public static final short STC__SET_RESULTS_DATABASE_SNAPSHOT	= 3112;
	public static final short STC__CONFIGURE_FROM_STPPDB			= 3113;
	public static final short STC__CONFIGURE_FROM_STPPDB_READONLY	= 3114;
	public static final short STC__SET_TEST_DEFINITION				= 3115;
	public static final short STC__GET_TEST_DEFINITION				= 3116;
	public static final short STC__SET_ENGINE_INSTANCE_HOST			= 3117;
	public static final short STC__ADD_ENGINE_MACHINE_HOST			= 3118;
	public static final short STC__CLEAR_ENGINE_MACHINE_HOSTS		= 3119;
	public static final short STC__SET_ENGINE_MULTIPROCESS			= 3120;
	public static final short STC__GET_TESTCOMPONENT_NAMES			= 3121;
	public static final short STC__SET_RESULTS_DATABASE_TEST		= 3122;
	public static final short STC__GET_RESULTS_DATABASE_PROJECT		= 3123;
	public static final short STC__GET_RESULTS_DATABASE_ID			= 3124;
	public static final short STC__GET_RESULTS_DATABASE_TEST		= 3125;
	public static final short STC__SET_PROJECT_INFO					= 3126;

	public static final short STC__GET_RUNGUID			= 3151;
	public static final short STC__SET_RUNGUID			= 3152;
	public static final short STC__GET_PARENT_RUNGUID	= 3153;
	public static final short STC__SET_PARENT_RUNGUID	= 3154;

	public static final short STC__START_TEST			= 3201;
	public static final short STC__STOP_TEST			= 3202;
	public static final short STC__WAIT_INITIALISATION	= 3203;
	public static final short STC__WAIT_FINALISATION	= 3204;
	public static final short STC__RUN_CONTROL_SEQUENCE	= 3205;
	public static final short STC__START_SEGMENT		= 3206;
	public static final short STC__FINISH_SEGMENT		= 3207;
	public static final short STC__STOP_AND_DESTROY		= 3208;
	public static final short STC__WAIT_STOP_REQUESTED	= 3209;
	public static final short STC__WAIT_STOP_COMPLETED	= 3210;
	public static final short STC__GET_RUNNING			= 3211;
	
	public static final short STC__START_DATACOLLECTION	= 3251;
	
	public static final short STC_TELEGRAF_WRITER__CREATE		= 3261;
	public static final short STC_TELEGRAF_WRITER__DESTROY		= 3262;
	public static final short STC_TELEGRAF_WRITER__EXCLUDE_CMP	= 3263;
	public static final short STC_TELEGRAF_WRITER__INCLUDE_CMP	= 3264;
	public static final short STC_TELEGRAF_WRITER__ON			= 3265;
	public static final short STC_TELEGRAF_WRITER__OFF			= 3266;
	public static final short STC_TELEGRAF_WRITER__SET_TAG		= 3267;
	public static final short STC_TELEGRAF_WRITER__INCLUDE_TAG	= 3268;
	public static final short STC_TELEGRAF_WRITER__EXCLUDE_TAG	= 3269;
	
	public static final short STC_SE__SET_PROJECT					= 3301;
	public static final short STC_SE__SET_LASSIE					= 3302;
	public static final short STC_SE__GET_PROJECT					= 3303;
	public static final short STC_SE__CREATE_ENGINE_INSTANCE		= 3304;
	public static final short STC_SE__CONFIGURE_ENGINE				= 3305;

	public static final short STC_SE__SET_HOSTNAME					= 3371;
	public static final short STC_SE__SET_PORT						= 3372;
	public static final short STC_SE__ADD_NOTIFICATION_LISTENER		= 3373;
	public static final short STC_SE__CREATE_APPLICATION_CHANNEL	= 3374;
	public static final short STC_SE__PROGRAM_START					= 3375;
	public static final short STC_SE__PROGRAM_ABORT					= 3376;
	public static final short STC_SE__PROGRAM_EXITS					= 3377;
	public static final short STC_SE__PROGRAM_FINISH				= 3378;
	public static final short STC_SE__DESTROY_ENGINE_INSTANCE		= 3379;
	public static final short STC_SE__SPAWN_ATTACH					= 3380;
	public static final short STC_SE__SPAWN_DETACH					= 3381;
	public static final short STC_SE__AGENT_ATTACH					= 3382;
	public static final short STC_SE__AGENT_DETACH					= 3383;
	public static final short STC_SE__VARIABLE_ATTACH				= 3384;
	public static final short STC_SE__VARIABLE_DETACH				= 3385;
	public static final short STC_SE__SEMAPHORE_ATTACH				= 3386;
	public static final short STC_SE__SEMAPHORE_DETACH				= 3387;
	public static final short STC_SE__VARIABLE_STORE_BYTE			= 3388;
	public static final short STC_SE__VARIABLE_STORE_SHORT			= 3389;
	public static final short STC_SE__VARIABLE_STORE_INT			= 3390;
	public static final short STC_SE__VARIABLE_STORE_LONG			= 3391;
	public static final short STC_SE__VARIABLE_STORE_FLOAT			= 3392;
	public static final short STC_SE__VARIABLE_STORE_DOUBLE			= 3393;
	public static final short STC_SE__VARIABLE_STORE_STRING			= 3394;
	public static final short STC_SE__SET_RAMP_TARGET				= 3395;
	public static final short STC_SE__RECONNECT						= 3396;
	public static final short STC_SE__SELF_TERMINATE				= 3397;

	public static final short CMP__SET_DRIVING_PERIOD				= 3401;
	public static final short CMP__SET_DRIVING_CONCURRENCY			= 3402;
	public static final short CMP__SET_SIMULATED_WAIT_TIME			= 3403;
	public static final short CMP__SET_CONCURRENCY_RAMP_PERIOD		= 3404;
	public static final short CMP__SET_CONCURRENCY_RAMP_MULTIPLIER	= 3405;
	public static final short CMP__SET_SCRIPT_WAIT_MULTIPLIER		= 3406;
	public static final short CMP__SET_DRIVE_BY_CONCURRENCY			= 3407;
	public static final short CMP__SET_AUTO_RAMP					= 3408;
	public static final short CMP__START_SEGMENT					= 3409;
	public static final short CMP__FINISH_SEGMENT					= 3410;
	
	public static final short CMP__GET_DRIVING_PERIOD				= 3411;
	public static final short CMP__GET_DRIVING_CONCURRENCY			= 3412;
	public static final short CMP__GET_SIMULATED_WAIT_TIME			= 3413;
	public static final short CMP__GET_CONCURRENCY_RAMP_PERIOD		= 3414;
	public static final short CMP__GET_CONCURRENCY_RAMP_MULTIPLIER	= 3415;
	public static final short CMP__GET_SCRIPT_WAIT_MULTIPLIER		= 3416;
	public static final short CMP__GET_DRIVE_BY_CONCURRENCY			= 3417;
	public static final short CMP__GET_AUTO_RAMP					= 3418;
	
	public static final short CMP__GET_INITIALISE_SUCCESS_COUNT		= 3421;
	public static final short CMP__GET_FINALISE_SUCCESS_COUNT		= 3422;
	public static final short CMP__GET_CONNECTOR					= 3423;

	public static final short CMP__CONFIG_TASKEDIT_SET_VARIANTS		= 3425;
	
	public static final short CMP__CONFIGURE_POPULATION_SIZE		= 3431;
	public static final short CMP__CONFIGURE_POPULATION_EXTRA		= 3432;
	public static final short CMP__CONFIGURE_DRIVE_BY_CONCURRENCY	= 3433;
	public static final short CMP__CONFIGURE_DRIVE_BY_THROUGHPUT	= 3434;
	public static final short CMP__CONFIGURE_SIMULATED_WAIT_TIME	= 3435;
	public static final short CMP__CONFIGURE_USER_RAMP				= 3436;
	public static final short CMP__CONFIGURE_AUTO_RAMP				= 3437;
	public static final short CMP__CONFIGURE_TASK_SEQ_PICKER		= 3438;
	
	public static final short CMP__CONFIG_GET_POPULATION_SIZE		= 3461;
	public static final short CMP__CONFIG_GET_POPULATION_EXTRA		= 3462;
	public static final short CMP__CONFIG_GET_SIMULATED_WAIT_TIME	= 3463;
	public static final short CMP__CONFIG_GET_IS_AUTO_RAMP			= 3464;
	public static final short CMP__CONFIG_GET_USER_RAMP_WAIT		= 3465;
	public static final short CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER	= 3466;
	public static final short CMP__CONFIG_GET_TASK_SEQ_PICKER		= 3467;
	
	public static final short CMP__GET_LATEST_CONCURRENCY			= 3471;
	public static final short CMP__GET_LATEST_ITERATIONS			= 3472;
	public static final short CMP__GET_LATEST_RESPONSE_TIMESTAMP	= 3473;
	public static final short CMP__GET_LATEST_RESPONSE_TIME			= 3474;
	public static final short CMP__GET_LATEST_RESPONSE_WAIT			= 3475;
	public static final short CMP__GET_LATEST_RESPONSE_FAILS		= 3476;
		
	public static final short CMP__GET_MEASUREMENT					= 3481;
	public static final short CMP__AWAIT_MEASUREMENT				= 3482;

	public static final short STC_QUERY__CREATE								= 3501;
	public static final short STC_QUERY__DESTROY							= 3502;
	public static final short STC_QUERY__GET_ROW_COUNT						= 3503;
	public static final short STC_QUERY__GET_COL_COUNT						= 3504;
	public static final short STC_QUERY__GET_COL_NAME						= 3505;
	public static final short STC_QUERY__GET_CELL_AS_STRING					= 3506;
	public static final short STC_QUERY__GET_CELL_AS_INT					= 3507;	
	public static final short STC_QUERY__GET_CELL_AS_FLOAT					= 3508;
	public static final short STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT	= 3509;
	public static final short STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT 		= 3510;	
	public static final short STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT		= 3511;
	public static final short STC_QUERY__GET_SERIALISED_RESULTSET_SIZE		= 3512;
	public static final short STC_QUERY__GET_SERIALISED_RESULTSET			= 3513;
	public static final short STC_QUERY__GET_JSON_RESULTSET_SIZE			= 3514;
	public static final short STC_QUERY__GET_JSON_RESULTSET					= 3515;
	public static final short STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE		= 3516;
	public static final short STC_QUERY__GET_JSON_GRID_RESULTSET			= 3517;
	public static final short STC_QUERY__GET_FORMATTED_RESULTSET_SIZE		= 3518;
	public static final short STC_QUERY__GET_FORMATTED_RESULTSET			= 3519;
	public static final short STC_QUERY__REFRESH							= 3520;
	public static final short STC_QUERY__GET_UPDATE_COUNT					= 3521;
	
	public static final short STC_STPPDB__UPDATE		= 3551;
	
	public static final short STC_SEGMENTED_TIMINGS_QUERY__CREATE	= 3601;
	public static final short STC_PERIODIC_TIMINGS_QUERY__CREATE	= 3602;
	public static final short STC_SEGMENTED_SAMPLES_QUERY__CREATE	= 3603;
	public static final short STC_PERIODIC_SAMPLES_QUERY__CREATE	= 3604;
	
	
	// Workspace Protocol Codes
	public static final short SC_WS__CREATE_FOLDER					= 4001;
	public static final short SC_WS__DELETE_FOLDER					= 4002;
	public static final short SC_WS__GET_FOLDERS					= 4003;
	public static final short SC_WS__GET_PROJECT_FOLDERS			= 4004;
	public static final short SC_WS__GET_PROJECT_FILES				= 4005;
	public static final short SC_WS__GET_TASK_FOLDERS				= 4006;
	public static final short SC_WS__GET_TASK_FILES					= 4007;
	public static final short SC_WS__GET_TASK						= 4008;
	public static final short SC_WS__GET_TASK_TEMPLATISED			= 4009;
	public static final short SC_WS__GET_TASK_APPLICATION			= 4010;
	//public static final short SC_WS__DELETE_TASK_FILE				= 4011;
	public static final short SC_WS__GET_RUNNINGTEST_FOLDERS		= 4012;
	public static final short SC_WS__GET_RUNNINGTEST_FILES			= 4013;
	public static final short SC_WS__GET_RESULTS_FOLDERS			= 4014;
	public static final short SC_WS__GET_RESULTS_FILES				= 4015;
	public static final short SC_WS__DELETE_RESULTS_FILE			= 4016;
	public static final short SC_WS__GET_FILE_LAST_MODIFIED_TIME	= 4017;
	
	// Project Protocol Codes
	public static final short SC_WS__CREATE_PROJECT	= 4101;
	public static final short SC_WS__DELETE_PROJECT	= 4102;
	public static final short SC_WS__PROJECT_RENAME	= 4103;
	
	public static final short SC_WS__IMPORT_LEGACY_PROJECT	= 4104;
	
	public static final short PRJ__VACUUM	= 4110;
	
	public static final short PRJ__CREATE_COMPONENTS_FOLDER				= 4111;
	public static final short PRJ__COMPONENTS_FOLDER_DELETE				= 4112;
	public static final short PRJ__GET_COMPONENTS_FOLDERS_COUNT			= 4113;
	public static final short PRJ__GET_COMPONENTS_FOLDERS				= 4114;
	public static final short PRJ__GET_COMPONENTS_FOLDER_NAME			= 4115;
	public static final short PRJ__SET_COMPONENTS_FOLDER_NAME			= 4116;
	public static final short PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION	= 4117;
	public static final short PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION	= 4118;
	public static final short PRJ__GET_COMPONENTS_FOLDER_FOLDER			= 4119;
	public static final short PRJ__SET_COMPONENTS_FOLDER_FOLDER			= 4120;
	public static final short PRJ__GET_COMPONENT_FOLDER					= 4121;
	public static final short PRJ__SET_COMPONENT_FOLDER					= 4122;

	public static final short PRJ__CREATE_RESULTS_FOLDER			= 4131;
	public static final short PRJ__RESULTS_FOLDER_DELETE			= 4132;
	public static final short PRJ__GET_RESULTS_FOLDERS_COUNT		= 4133;
	public static final short PRJ__GET_RESULTS_FOLDERS				= 4134;
	public static final short PRJ__GET_RESULTS_FOLDER_NAME			= 4135;
	public static final short PRJ__SET_RESULTS_FOLDER_NAME			= 4136;
	public static final short PRJ__GET_RESULTS_FOLDER_DESCRIPTION	= 4137;
	public static final short PRJ__SET_RESULTS_FOLDER_DESCRIPTION	= 4138;
	public static final short PRJ__GET_RESULTS_FOLDER_FOLDER		= 4139;
	public static final short PRJ__SET_RESULTS_FOLDER_FOLDER		= 4140;
	public static final short PRJ__GET_RESULTSDB_FOLDER				= 4141;
	public static final short PRJ__SET_RESULTSDB_FOLDER				= 4142;

	public static final short PRJ__CREATE_TESTS_FOLDER			= 4151;
	public static final short PRJ__TESTS_FOLDER_DELETE			= 4152;
	public static final short PRJ__GET_TESTS_FOLDERS_COUNT		= 4153;
	public static final short PRJ__GET_TESTS_FOLDERS			= 4154;
	public static final short PRJ__GET_TESTS_FOLDER_NAME		= 4155;
	public static final short PRJ__SET_TESTS_FOLDER_NAME		= 4156;
	public static final short PRJ__GET_TESTS_FOLDER_DESCRIPTION	= 4157;
	public static final short PRJ__SET_TESTS_FOLDER_DESCRIPTION	= 4158;
	public static final short PRJ__GET_TESTS_FOLDER_FOLDER		= 4159;
	public static final short PRJ__SET_TESTS_FOLDER_FOLDER		= 4160;
	public static final short PRJ__GET_TEST_FOLDER				= 4161;
	public static final short PRJ__SET_TEST_FOLDER				= 4162;
	public static final short PRJ_FLD__CREATE_TEST				= 4163;
	public static final short PRJ_FLD__GET_TESTS_COUNT			= 4164;
	public static final short PRJ_FLD__GET_TESTS				= 4165;


	
	public static final short PRJ__CREATE_WORKFLOW			= 4201;	// Deprecated
	public static final short PRJ__GET_WORKFLOWS_COUNT		= 4202;	// Deprecated
	public static final short PRJ__GET_WORKFLOWS			= 4203;	// Deprecated
	public static final short PRJ__CREATE_SCENARIO			= 4211;	// Deprecated
	public static final short PRJ__GET_SCENARIOS_COUNT		= 4212;	// Deprecated
	public static final short PRJ__GET_SCENARIOS			= 4213;	// Deprecated
	
	
	public static final short PRJ_FLD__CREATE_COMPONENT		= 4221;
	public static final short PRJ_FLD__GET_COMPONENTS_COUNT	= 4222;
	public static final short PRJ_FLD__GET_COMPONENTS		= 4223;

	public static final short PRJ__GET_COMPONENTS					= 4301;
	public static final short PRJ__DELETE_COMPONENT					= 4302;
	public static final short PRJ__GET_COMPONENT_TYPE				= 4303;	// Deprecated
	public static final short PRJ__GET_COMPONENT_NAME				= 4304;
	public static final short PRJ__SET_COMPONENT_NAME				= 4305;
	public static final short PRJ__GET_COMPONENT_DESCRIPTION		= 4306;
	public static final short PRJ__SET_COMPONENT_DESCRIPTION		= 4307;
	public static final short PRJ__GET_COMPONENT_BEHAVIOUR			= 4308;
	public static final short PRJ__SET_COMPONENT_BEHAVIOUR			= 4309;
	public static final short PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST	= 4310;
	public static final short PRJ__GET_COMPONENT_TYPES				= 4311;	// Deprecated
	public static final short PRJ__SET_COMPONENT_TYPE				= 4312;	// Deprecated
	public static final short PRJ__GET_COMPONENT_HINT				= 4313;
	public static final short PRJ__SET_COMPONENT_HINT				= 4314;
	public static final short PRJ__GET_COMPONENT_DEPRECATED			= 4315;
	public static final short PRJ__GET_COMPONENT_BEHAVIOUR_SIZE		= 4316;
	
	public static final short PRJ__CREATE_CUSTOM_TEMPLATE			= 4331;
	
	public static final short PRJ__CREATE_TEST					= 4401;
	public static final short PRJ__GET_TESTS					= 4402;
	public static final short PRJ__GET_TESTS_COUNT				= 4403;
	public static final short PRJ__DELETE_TEST					= 4404;
	public static final short PRJ__GET_TEST_NAME				= 4405;
	public static final short PRJ__SET_TEST_NAME				= 4406;
	public static final short PRJ__GET_TEST_DESCRIPTION			= 4407;
	public static final short PRJ__SET_TEST_DESCRIPTION			= 4408;
	public static final short PRJ__TAKE_TEST_SNAPSHOT			= 4409;
	public static final short PRJ__GET_TEST_ENGINE_HOST			= 4410;
	public static final short PRJ__SET_TEST_ENGINE_HOST 		= 4411;
	public static final short PRJ__GET_TEST_ENGINE_PORT			= 4412;
	public static final short PRJ__SET_TEST_ENGINE_PORT			= 4413;
	public static final short PRJ__GET_TEST_LOG_LEVEL			= 4414;
	public static final short PRJ__SET_TEST_LOG_LEVEL			= 4415;
	public static final short PRJ__GET_TEST_WAIT_TIME			= 4416;
	public static final short PRJ__SET_TEST_WAIT_TIME			= 4417;
	public static final short PRJ__GET_TEST_COMPONENT_WAIT_TIME	= 4418;
	public static final short PRJ__RUN_TEST						= 4419;

	// Test Runs are deprecated no-ops
	public static final short PRJ__GET_TEST_RUNS				= 4420;
	public static final short PRJ__GET_TEST_RUNS_COUNT			= 4421;
	public static final short PRJ__DELETE_TEST_RUN				= 4422;
	public static final short PRJ__GET_TEST_RUN_NAME			= 4423;
	public static final short PRJ__SET_TEST_RUN_NAME			= 4424;
	public static final short PRJ__GET_TEST_RUN_DESCRIPTION		= 4425;
	public static final short PRJ__SET_TEST_RUN_DESCRIPTION		= 4426;
	public static final short PRJ__GET_TEST_CHILD_RUNS			= 4427;
	public static final short PRJ__GET_TEST_CHILD_RUNS_COUNT	= 4428;
	public static final short PRJ__GET_TEST_RESULTS_MODE		= 4429;
	public static final short PRJ__SET_TEST_RESULTS_MODE		= 4430;

	public static final short PRJ__GET_TEST_RESULTSDB			= 4431;
	public static final short PRJ__SET_TEST_RESULTSDB			= 4432;
	
	public static final short PRJ_FLD__CREATE_RESULTSDB			= 4440;
	public static final short PRJ_FLD__GET_RESULTSDBS_COUNT		= 4441;
	public static final short PRJ_FLD__GET_RESULTSDBS			= 4442;
	
	public static final short RESULTSDB__GET_NAME 					= 4443;
	public static final short RESULTSDB__SET_NAME 					= 4444;
	public static final short RESULTSDB__GET_DESCRIPTION 			= 4445;
	public static final short RESULTSDB__SET_DESCRIPTION 			= 4446;
	public static final short RESULTSDB__GET_SNAPSHOTS_COUNT		= 4447;
	public static final short RESULTSDB__GET_SNAPSHOTS 				= 4448;	
	
	public static final short RESULTSDB__GET_SNAPSHOT_MAPPING		= 4449;
	public static final short RESULTSDB__GET_MAPPED_BEHAVIOUR		= 4450;
	public static final short RESULTSDB__GET_BEHAVIOUR				= 4451;
	public static final short RESULTSDB__GET_BEHAVIOUR_NAME			= 4452;
	public static final short RESULTSDB__GET_BEHAVIOUR_DESCRIPTION	= 4453;
	public static final short RESULTSDB__GET_BEHAVIOUR_HINT			= 4454;
	public static final short RESULTSDB__GET_BEHAVIOUR_DEPRECATED	= 4455;
	public static final short RESULTSDB__GET_BEHAVIOUR_SIZE			= 4456;
	public static final short RESULTSDB__GET_BEHAVIOUR_WAIT_TIME	= 4457;
	public static final short RESULTSDB__GET_BEHAVIOUR_PLACEHOLDERS	= 4458;
	public static final short RESULTSDB__GET_MAPPING_PLACEHOLDERS	= 4459;
	public static final short RESULTSDB__GET_PLACEHOLDER_MAPPING	= 4460;

	public static final short RESULTSDB__RUN 						= 4461;
	public static final short RESULTSDB__GET_RUNS 					= 4462;
	public static final short RESULTSDB__GET_RUNS_COUNT 			= 4463;
	public static final short RESULTSDB__DELETE_RUN 				= 4464;
	public static final short RESULTSDB__GET_RUN_NAME 				= 4465;
	public static final short RESULTSDB__SET_RUN_NAME 				= 4466;
	public static final short RESULTSDB__GET_RUN_DESCRIPTION		= 4467;
	public static final short RESULTSDB__SET_RUN_DESCRIPTION 		= 4468;
	public static final short RESULTSDB__GET_CHILD_RUNS				= 4469;
	public static final short RESULTSDB__GET_CHILD_RUNS_COUNT		= 4470;
	public static final short RESULTSDB__DELETE						= 4471;
	public static final short RESULTSDB__VACUUM						= 4472;
	public static final short RESULTSDB__GET_RUN_PARENT_RUN			= 4473;
	public static final short RESULTSDB__GET_RUN_SNAPSHOT			= 4474;
	
	//public static final short RESULTSDB__GET_MAPPED_BEHAVIOUR_DESCRIPTION	= 4478;
	//public static final short RESULTSDB__GET_MAPPED_BEHAVIOUR_HINT			= 4479;
	
	//public static final short PRJ_RESULTS__GET_BEHAVIOUR			= 4471;
	//public static final short PRJ_RESULTS__SET_BEHAVIOUR 			= 4472;
	//public static final short PRJ_RESULTS__GET_BEHAVIOUR_DIGEST		= 4473;
	
	public static final short RDB_SNP__GET_NAME 				= 4481;
	public static final short RDB_SNP__SET_NAME 				= 4482;
	public static final short RDB_SNP__GET_DESCRIPTION 			= 4483;
	public static final short RDB_SNP__SET_DESCRIPTION 			= 4484;
	public static final short RDB_SNP__GET_ENGINE_HOST 			= 4485;
	public static final short RDB_SNP__SET_ENGINE_HOST 			= 4486;
	public static final short RDB_SNP__GET_ENGINE_PORT 			= 4487;
	public static final short RDB_SNP__SET_ENGINE_PORT 			= 4488;
	public static final short RDB_SNP__GET_LOG_LEVEL 			= 4489;
	public static final short RDB_SNP__SET_LOG_LEVEL 			= 4490;
	public static final short RDB_SNP__GET_WAIT_TIME 			= 4491;
	public static final short RDB_SNP__SET_WAIT_TIME 			= 4492;
	public static final short RDB_SNP__RUN 						= 4493;
	public static final short RDB_SNP__GET_RUNS 				= 4494;
	public static final short RDB_SNP__GET_RUNS_COUNT 			= 4495;
	public static final short RDB_SNP__DELETE 					= 4496;
	
	//public static final short PRJ_RESULTS__GET_COMPONENT_WAIT_TIME 	= 4486;


	
	

	
	
	
	public static final short PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES		= 4501;
	public static final short PRJ__GET_TEST_COMPONENT_MAPPING			= 4502;
	public static final short PRJ__MAP_TEST_COMPONENT					= 4503;
	public static final short PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING	= 4504;
	public static final short PRJ__MAP_PLACEHOLDER_COMPONENT			= 4505;
	public static final short PRJ__GET_COMPONENT_FOR_MAPPING			= 4506;
	public static final short PRJ__GET_COMPONENT_MAPPING_COUNT			= 4507;
	public static final short PRJ__GET_COMPONENT_MAPPING_TESTS			= 4508;
	
	public static final short PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES	= 4601;
	public static final short PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING					= 4602;
	public static final short PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING				= 4603;
	public static final short PRJ__GET_BEHAVIOUR_MAPPING_TYPE						= 4604;
	public static final short PRJ__GET_BEHAVIOUR_MAPPING_NAME						= 4605;
	public static final short PRJ__GET_BEHAVIOUR_FOR_MAPPING						= 4606;
	public static final short PRJ__GET_BEHAVIOUR_BEHAVIOUR							= 4607;
	
	public static final short PRJ__GET_TEST_SNAPSHOTS				= 4701;
	public static final short PRJ__GET_TEST_SNAPSHOTS_COUNT			= 4702;
	public static final short PRJ__DELETE_SNAPSHOT					= 4703;
	public static final short PRJ__GET_SNAPSHOT_NAME				= 4704;
	public static final short PRJ__SET_SNAPSHOT_NAME				= 4705;
	public static final short PRJ__GET_SNAPSHOT_DESCRIPTION			= 4706;
	public static final short PRJ__SET_SNAPSHOT_DESCRIPTION			= 4707;
	public static final short PRJ__GET_SNAPSHOT_ENGINE_HOST			= 4708;
	public static final short PRJ__GET_SNAPSHOT_ENGINE_PORT			= 4709;
	public static final short PRJ__GET_SNAPSHOT_LOG_LEVEL			= 4710;
	public static final short PRJ__GET_SNAPSHOT_WAIT_TIME			= 4711;
	public static final short PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME	= 4712;
	
	public static final short  PRJ__RUN_SNAPSHOT					= 4801;
	public static final short  PRJ__GET_SNAPSHOT_RUNS				= 4802;
	public static final short  PRJ__GET_SNAPSHOT_RUNS_COUNT			= 4803;
	public static final short  PRJ__DELETE_SNAPSHOT_RUN				= 4804;
	public static final short  PRJ__GET_SNAPSHOT_RUN_NAME			= 4805;
	public static final short  PRJ__SET_SNAPSHOT_RUN_NAME			= 4806;
	public static final short  PRJ__GET_SNAPSHOT_RUN_DESCRIPTION	= 4807;
	public static final short  PRJ__SET_SNAPSHOT_RUN_DESCRIPTION	= 4808;
	public static final short  PRJ__GET_SNAPSHOT_CHILD_RUNS			= 4809;
	public static final short  PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT	= 4810;

	
	// Snapshot Query Protocol Codes
	public static final short SNP_QUERY__CREATE								= 5001;
	public static final short SNP_QUERY__DESTROY							= 5002;
	public static final short SNP_QUERY__REFRESH							= 5003;
	public static final short SNP_QUERY__GET_ROW_COUNT						= 5004;
	public static final short SNP_QUERY__GET_COLUMN_COUNT					= 5005;
	public static final short SNP_QUERY__GET_COLUMN_NAME					= 5006;
	public static final short SNP_QUERY__GET_CELL_AS_INT					= 5007;
	public static final short SNP_QUERY__GET_CELL_AS_STRING					= 5008;
	public static final short SNP_QUERY__GET_CELL_AS_FLOAT					= 5009;
	public static final short SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT 		= 5010;
	public static final short SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT	= 5011;
	public static final short SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT		= 5012;
	public static final short SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE		= 5013;
	public static final short SNP_QUERY__GET_SERIALISED_RESULTSET			= 5014;
	public static final short SNP_UPDATE									= 5015;
	public static final short SNP_QUERY__GET_JSON_RESULTSET_SIZE			= 5016;
	public static final short SNP_QUERY__GET_JSON_RESULTSET					= 5017;
	public static final short SNP_QUERY__GET_SQL_SIZE						= 5018;
	public static final short SNP_QUERY__GET_SQL							= 5019;
	public static final short SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE		= 5020;
	public static final short SNP_QUERY__GET_JSON_GRID_RESULTSET			= 5021;
	public static final short SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE		= 5022;
	public static final short SNP_QUERY__GET_FORMATTED_RESULTSET			= 5023;
	public static final short SNP_QUERY__CREATE_UPDATING					= 5024;
	public static final short SNP_QUERY__GET_UPDATE_COUNT					= 5025;

	public static final short SNP_SEGMENTED_TIMINGS_REPORT__CREATE	= 5031;
	public static final short SNP_PERIODIC_TIMINGS_REPORT__CREATE	= 5032;

	public static final short SNP_SEGMENTED_SAMPLES_REPORT__CREATE	= 5041;
	public static final short SNP_PERIODIC_SAMPLES_REPORT__CREATE	= 5042;

	
	// Snapshot Protocol Codes
	// NB - these 'SNP__' codes/calls are not part of the public Scapa API
	// They are currently used (directly via protocol) by SnapshotSTPPDB as a way for the Controller to de-multiplex
	// realtime test-execution-results-data storage requests from multiple TestControllers into a single Snapshot database connection.  
	public static final short SNP__CONNECT								= 6001;
	public static final short SNP__DISCONNECT							= 6002;
	public static final short SNP__CREATE_RUN_ID						= 6003;
	public static final short SNP__GET_COMPONENT_ID						= 6004;
	public static final short SNP__GET_CONNECTOR_ID						= 6005;
	public static final short SNP__GET_LOG_LEVEL_ID						= 6006;
	public static final short SNP__GET_SECTION_TYPE_ID					= 6007;
	public static final short SNP__GET_SECTION_ID						= 6008;
	public static final short SNP__GET_TIMER_ID							= 6009;
	public static final short SNP__GET_STD_TIMER_PROPERTY_ID			= 6010;
	public static final short SNP__GET_CONTROL_ID						= 6011;
	public static final short SNP__GET_SEGMENT_TYPE_ID					= 6012;
	public static final short SNP__IS_SEGMENT_STARTED					= 6013;
	public static final short SNP__IS_SEGMENT_TYPE_STARTED				= 6014;
	public static final short SNP__GET_SEGMENT_ID						= 6015;
	public static final short SNP__TEST_STARTED							= 6016;
	public static final short SNP__INITIALISATION_STARTED				= 6017;
	public static final short SNP__INITIALISATION_FINISHED				= 6018;
	public static final short SNP__TEST_STOPPED							= 6019;
	public static final short SNP__TEST_ABORTED							= 6020;
	public static final short SNP__FINALISATION_STARTED					= 6021;
	public static final short SNP__FINALISATION_FINISHED				= 6022;
	public static final short SNP__COMPONENT_INITIALISATION_STARTED		= 6023;
	public static final short SNP__COMPONENT_INITIALISATION_FINISHED	= 6024;
	public static final short SNP__COMPONENT_FINALISATION_STARTED		= 6025;
	public static final short SNP__COMPONENT_FINALISATION_FINISHED		= 6026;
	public static final short SNP__FINISH_SEGMENT						= 6027;
	public static final short SNP__TIMING								= 6028;
	public static final short SNP__LOG									= 6029;
	public static final short SNP__TIMER_PROPERTY						= 6030;
	public static final short SNP__STD_TIMER_PROPERTY					= 6031;
	public static final short SNP__CONTROL_CHANGE 						= 6032;
	public static final short SNP__GET_RUNGUID							= 6033;
	public static final short SNP__GET_PARENT_RUNGUID					= 6034;
	public static final short SNP__SAMPLES								= 6035;
	public static final short SNP__HOST									= 6036;
	public static final short SNP__GET_CONTROL_CHANGE_ID				= 6037;
	public static final short SNP__BATCH								= 6038;
	
	public static final short SNP__QUERY_CREATE								= 6101;
	public static final short SNP__QUERY_DESTROY							= 6102;
	public static final short SNP__QUERY_REFRESH							= 6103;
	public static final short SNP__QUERY_GET_ROW_COUNT						= 6104;
	public static final short SNP__QUERY_GET_COLUMN_COUNT					= 6105;
	public static final short SNP__QUERY_GET_COLUMN_NAME					= 6106;
	public static final short SNP__QUERY_GET_CELL_AS_INT					= 6107;
	public static final short SNP__QUERY_GET_CELL_AS_STRING					= 6108;
	public static final short SNP__QUERY_GET_CELL_AS_FLOAT					= 6109;
	public static final short SNP__QUERY_GET_CELL_AS_INT_WITH_DEFAULT 		= 6110;
	public static final short SNP__QUERY_GET_CELL_AS_STRING_WITH_DEFAULT	= 6111;
	public static final short SNP__QUERY_GET_CELL_AS_FLOAT_WITH_DEFAULT		= 6112;
	public static final short SNP__QUERY_GET_SERIALISED_RESULTSET_SIZE		= 6113;
	public static final short SNP__QUERY_GET_SERIALISED_RESULTSET			= 6114;
	public static final short SNP__UPDATE									= 6115;
	public static final short SNP__GET_TESTDEFINITION						= 6116;
	public static final short SNP__SET_TESTDEFINITION						= 6117;
	public static final short SNP__GET_TESTDEFINITION_DIGEST				= 6118;
	public static final short SNP__GET_RUNCOUNT								= 6119;
	public static final short SNP__QUERY_GET_JSON_RESULTSET_SIZE			= 6120;
	public static final short SNP__QUERY_GET_JSON_RESULTSET					= 6121;
	public static final short SNP__QUERY_GET_JSON_GRID_RESULTSET_SIZE		= 6122;
	public static final short SNP__QUERY_GET_JSON_GRID_RESULTSET			= 6123;
	public static final short SNP__QUERY_GET_FORMATTED_RESULTSET_SIZE		= 6124;
	public static final short SNP__QUERY_GET_FORMATTED_RESULTSET			= 6125;
	public static final short SNP__QUERY_GET_UPDATE_COUNT					= 6126;
	
	public static final short SNP__GET_NAME					= 6151;
	public static final short SNP__SET_NAME					= 6152;
	public static final short SNP__GET_DESCRIPTION			= 6153;
	public static final short SNP__SET_DESCRIPTION			= 6154;
	public static final short SNP__GET_ENGINEHOST			= 6155;
	public static final short SNP__SET_ENGINEHOST			= 6156;
	public static final short SNP__GET_ENGINEPORT			= 6157;
	public static final short SNP__SET_ENGINEPORT			= 6158;
	public static final short SNP__GET_WAITTIME				= 6159;
	public static final short SNP__SET_WAITTIME				= 6160;
	public static final short SNP__GET_LOGLEVEL				= 6161;
	public static final short SNP__SET_LOGLEVEL				= 6162;
	public static final short SNP__GET_COMPONENTWAITTIME	= 6163;
	
	public static final short SNP__SEGMENTED_TIMINGS_QUERY__CREATE			= 6201;
	public static final short SNP__PERIODIC_TIMINGS_QUERY__CREATE			= 6202;
	public static final short SNP__SEGMENTED_SAMPLES_QUERY__CREATE			= 6203;
	public static final short SNP__PERIODIC_SAMPLES_QUERY__CREATE			= 6204;



	public static final short TSK__CREATE			= 10001;
	public static final short TSK__CREATE_EMPTY		= 10002;
	public static final short TSK__DESTROY			= 10003;
	public static final short TSK__GET_CONNECTOR	= 10004;
	public static final short TSK__GET_BEHAVIOUR	= 10005;
	
	public static final short TSK__MEDIATE						= 10101;
	public static final short TSK__MEDIATOR_PARAM_ADD			= 10102;
	public static final short TSK__MEDIATOR_PARAM_REPLACE		= 10103;
	public static final short TSK__MEDIATOR_PARAM_REMOVE		= 10104;
	public static final short TSK__MEDIATOR_PARAM_REMOVE_ALL	= 10105;
	public static final short TSK__MEDIATOR_PARAMS_RESET		= 10106;
	public static final short TSK__MEDIATOR_PARAMS_IS_DEFAULT	= 10107;
	public static final short TSK__MEDIATOR_PARAMS_GET_COUNT	= 10108;
	public static final short TSK__MEDIATOR_PARAMS_GET_INDEX	= 10109;
	
	public static final short MED__CREATE_START				= 10201;
	public static final short MED__DESTROY					= 10202;
	public static final short MED__STOP						= 10203;
	public static final short MED__ABORT					= 10204;
	public static final short MED__IS_RUNNING				= 10205;
	public static final short MED__IS_COMPLETED				= 10206;
	public static final short MED__IS_SUCCESS				= 10207;
	public static final short MED__IS_EFFECTIVE				= 10208;
	public static final short MED__GET_STATUS_MESSAGE_COUNT	= 10211;
	public static final short MED__GET_STATUS_MESSAGES		= 10212;
	public static final short MED__TIMER_START				= 10213;
	public static final short MED__TIMER_STOP				= 10214;
	
	public static final short SHINT_PROT = 1;
	public static final short SHINT_STOR = 2;
	public static final short SHINT_CPWF = 3;
	public static final short SHINT_CPWD = 4;
	public static final short SHINT_TRAN = 5;
	public static final short SHINT_TCID = 6;
}