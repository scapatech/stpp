/***********************************************************************
 * Copyright (C) ScaPA Technology Limited 1998
 *
 * Component: ScaPA Engine
 * Overview:  Implementation of engine
 * Authors:   Lyndon J. Clarke (LJC)
 * Revisions: 1998/08/04 LJC Outline Implementation
 *
 ***********************************************************************/

#include "engine.h"

/***********************************************************************
 * Function: main
 * Purpose:  engine process entity wrapper program
 * Parameters: 
 *            int  argc
 *            char *argv[]
 * Returns: int
 *          EXIT_SUCCESS on success
 *          EXIT_FAILURE on failure
 ***********************************************************************/

//#ifdef PTHREAD_INIT_NEEDED
// Pthread init prototype
//void pthread_init(void);
//#endif

//typedef void (*FP)(void);

int main(int argc, char **argv)
{
	Engine engine;
	char  *program;
	int    okay, flag;
	int    p_argc;
	char **p_argv;


	//
	// Dynamic Loading test...
	//
	/**********************************
	SE_XLibrary dudupis;
	FP fp;

	if (SE_XLibraryCreate(&dudupis,"lib/libext.so") != SUCCESS) 
	{
		printf("Dynamic load failed\n");
		exit(0);
	}
	printf("Dynamic load succeeded\n");
	if (SE_XLibrarySymbol(&dudupis,"ext_routine",(void**)&fp) != SUCCESS)
	{
		printf("library symbol lookup failed\n");
		exit(0);
	}
	printf("Dynamic lookup succeeded\n");
	if (fp == NULL)
	{
		printf("function pointer NULL\n");
		exit(0);
	}
	(void)fp();	
	*******************************/
	//
	// End Dynamic Loading test...
	//

	SE_XThreadStartup();
	SE_XMemoryStartup();

	//#ifdef PTHREAD_INIT_NEEDED
	//  pthread_init();
	//  DEBUGF("pthread_init called\n");
	//#endif

	//set the signal handler to output the signal.log only in debug mode
	SE_XSetSignalHandler(SE_XDEBUG_ONLY_SIGNAL_HANDLER);

	#ifdef DEBUG
	{
		int i, id;
		(void)SE_XProcessGetIdentifier(&id);
		for (i = 0; i < argc; i++)
			printf("engine.exe - arg[%d] [%X] value[%s]\n", i, id, argv[i]);
	}
	#endif

	//if (SE_XDT_ENDIAN_LOCAL == SE_XDT_ENDIAN_BIG) 
	//{
	//	printf("big endian\n");
	//}
	//else
	//{
	//	printf("little endian\n");
	//}


	//#ifdef SE_XDT_REVERSE_BYTE_ORDER
	//	printf("Reverse Byte Ordering\n");
	//#else
	//	printf("No Reverse Byte Ordering\n");
	//#endif

	/*----------------------------------------
 	 * extract arguments
	 *----------------------------------------*/
   
	if (! (argc < (1 + 1)))
	{
		/*----------------------------------------
		 * Regular process started
		 *----------------------------------------*/

		SE_XEnvironment v, d;

		engine.program = argv[0];

		if ((okay = SE_XEnvironmentDir(&d)) != SUCCESS)
			exit(EXIT_FAILURE);

		engine.directory = d.string;

		if ((okay = SE_XEnvironmentGet("SCAPA_ENGINE", &v)) != SUCCESS)
			exit(EXIT_FAILURE);

		flag = FALSE;

		if (strcmp(argv[1], "console") == 0)
		{
			flag = TRUE;
			strcpy(v.string, "console");
		}
		else if (strcmp(argv[1], "daemon") == 0)
		{
			flag = TRUE;
			strcpy(v.string, "daemon");
		}
		else
		{
			if (v.exists == FALSE)
				strcpy(v.string, "console");
		}

		v.exists = TRUE;

		if ((okay = SE_XEnvironmentPut("SCAPA_ENGINE", &v)) != SUCCESS)
		{
			exit(EXIT_FAILURE);
		}

		engine.model = v.string;

		p_argc = argc - 1;
		p_argv = argv + 1;

		if (flag)
		{
			p_argc = p_argc - 1;
			p_argv = p_argv + 1;
		}

		program = p_argv[0];
	}
	else
	{
		/*----------------------------------------
		 * Irregular process started
		 * Here assume process is NT Service
		 *----------------------------------------*/

		SE_XEnvironment x, v, d;

		if ((okay = SE_XEnvironmentExe(&x)) != SUCCESS)
			exit(EXIT_FAILURE);

		engine.program = x.string;

		if ((okay = SE_XEnvironmentDir(&d)) != SUCCESS)
			exit(EXIT_FAILURE);

		engine.directory = d.string;

		strcpy(v.string, "daemon");
		v.exists = TRUE;

		if ((okay = SE_XEnvironmentPut("SCAPA_ENGINE", &v)) != SUCCESS)
			exit(EXIT_FAILURE);

		engine.model = v.string;

		p_argc = argc;
		p_argv = argv;

		program = "listener";
	}

	SE_XLoggerInitialise(engine.model);

	DEBUGF(("engine starts %s::%s\n", engine.model, program));
   
	/*----------------------------------------
	 * execute program
	 *----------------------------------------*/
	if (strcmp(program, "listener") == 0)
	{
		if ((okay = ListenerFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("ListenerFunction failed [%X]\n", okay));
	}
	else if (strcmp(program, "installer") == 0)
	{
		if ((okay = InstallerFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("InstallerFunction failed [%X]\n", okay));
	}
	else if (strcmp(program, "remover") == 0)
	{
		if ((okay = RemoverFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("RemoverFunction failed [%X]\n", okay));
	}
	else if (strcmp(program, "controller") == 0)
	{
		if ((okay = ControllerFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("ControllerFunction failed [%X]\n", okay));
	}
	else if (strcmp(program, "container") == 0)
	{
		if ((okay = ContainerFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("ContainerFunction failed [%X]\n", okay));
	}
	else if (strcmp(program, "userface") == 0)
	{
		if ((okay = UserfaceFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("UserfaceFunction failed [%X]\n", okay));
	}
	else if (strcmp(program, "validator") == 0)
	{
		DEBUGF(("engine.exe %s argc = %d", program, p_argc));

		if ((okay = ValidatorFunction(&engine, p_argc, p_argv)) != SUCCESS)
			DEBUGF(("ValidatorFunction failed [%X]\n", okay));
	}
	else
	{
		DEBUGF(("Invalid engine program [%s]\n", program));
		return EXIT_FAILURE;
	}

	DEBUGF(("engine exits %08X\n", okay));

	SE_XLoggerFinalise();

	if (okay != SUCCESS)
		SE_XProcessExit(EXIT_FAILURE);

	return 0;
}

/***********************************************************************
 * EOF
 ***********************************************************************/