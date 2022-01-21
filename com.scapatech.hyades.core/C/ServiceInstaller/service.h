#pragma once

#include <windows.h>

extern char* serviceExe;

void WINAPI ServiceMain(DWORD argc, LPTSTR *argv);
void WINAPI ServiceCtrlHandler(DWORD Opcode);

void getServiceStateDesc(DWORD status, char** desc);

