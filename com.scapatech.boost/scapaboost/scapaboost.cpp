// scapaboost.cpp : Defines the initialization routines for the DLL.
//

#include "stdafx.h"
#include "scapaboost.h"

#ifdef _DEBUG
#define new DEBUG_NEW
#endif

//
//	Note!
//
//		If this DLL is dynamically linked against the MFC
//		DLLs, any functions exported from this DLL which
//		call into MFC must have the AFX_MANAGE_STATE macro
//		added at the very beginning of the function.
//
//		For example:
//
//		extern "C" BOOL PASCAL EXPORT ExportedFunction()
//		{
//			AFX_MANAGE_STATE(AfxGetStaticModuleState());
//			// normal function body here
//		}
//
//		It is very important that this macro appear in each
//		function, prior to any calls into MFC.  This means that
//		it must appear as the first statement within the 
//		function, even before any object variable declarations
//		as their constructors may generate calls into the MFC
//		DLL.
//
//		Please see MFC Technical Notes 33 and 58 for additional
//		details.
//

// CscapaboostApp

BEGIN_MESSAGE_MAP(CscapaboostApp, CWinApp)
END_MESSAGE_MAP()


// CscapaboostApp construction

CscapaboostApp::CscapaboostApp()
{
	// TODO: add construction code here,
	// Place all significant initialization in InitInstance
}


// The one and only CscapaboostApp object

CscapaboostApp theApp;

//CRITICAL_SECTION json_parser_critical_section;

// CscapaboostApp initialization

BOOL CscapaboostApp::InitInstance()
{
	//InitializeCriticalSection(&json_parser_critical_section);

	CWinApp::InitInstance();

	//printf("InitInstance\n");

	return TRUE;
}

/*
BOOL CscapaboostApp::ExitInstance()
{
	DeleteCriticalSection(&json_parser_critical_section);

	CWinApp::ExitInstance();

	printf("ExitInstance\n");

	return TRUE;
}
*/