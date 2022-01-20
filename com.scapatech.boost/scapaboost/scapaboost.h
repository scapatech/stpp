#ifndef __SCAPA_BOOST_H__
#define __SCAPA_BOOST_H__

// scapaboost.h : main header file for the scapaboost DLL
//

#pragma once

#ifndef __AFXWIN_H__
	#error include 'stdafx.h' before including this file for PCH
#endif

#include "resource.h"		// main symbols

//extern CRITICAL_SECTION json_parser_critical_section;		// The boost json parser does not appear to be thread safe.

// CscapaboostApp
// See scapaboost.cpp for the implementation of this class
//
class CscapaboostApp : public CWinApp
{
public:
	CscapaboostApp();

// Overrides
public:
	virtual BOOL InitInstance();

	//virtual BOOL ExitInstance();

	DECLARE_MESSAGE_MAP()
};
#endif