#ifndef __PICK_H__
#define __PICK_H__

#include "base.h"

#define ODBC_SQLAllocEnv 0
#define ODBC_SQLAllocConnect 1
#define ODBC_SQLConnect  2
#define ODBC_SQLDriverConnect  3
#define ODBC_SQLDataSources 4
#define ODBC_SQLDrivers 5
#define ODBC_SQLGetInfo  6
#define ODBC_SQLGetFunctions  7
#define ODBC_SQLGetTypeInfo     8 
#define ODBC_SQLSetConnectOption 9
#define ODBC_SQLGetConnectOption 10
#define ODBC_SQLSetStmtOption    11
#define ODBC_SQLGetStmtOption     12
#define ODBC_SQLAllocStmt     13
#define ODBC_SQLPrepare    14
#define ODBC_SQLBindParameter     15
#define ODBC_SQLParamOptions     16
#define ODBC_SQLGetCursorName     17
#define ODBC_SQLSetCursorName     18
#define ODBC_SQLSetScrollOptions     19
#define ODBC_SQLExecute     20
#define ODBC_SQLExecDirect     21
#define ODBC_SQLNativeSql     22
#define ODBC_SQLDescribeParam     23
#define ODBC_SQLNumParams     24
#define ODBC_SQLParamData     25
#define ODBC_SQLPutData     26
#define ODBC_SQLRowCount     27
#define ODBC_SQLNumResultCols     28
#define ODBC_SQLDescribeCol     29
#define ODBC_SQLColAttributes     30
#define ODBC_SQLBindCol     31
#define ODBC_SQLFetch     32
#define ODBC_SQLExtendedFetch      33
#define ODBC_SQLGetData     34
#define ODBC_SQLSetPos     35
#define ODBC_SQLMoreResults     36
#define ODBC_SQLError     37
#define ODBC_SQLColumnPrivileges    38
#define ODBC_SQLColumns     39
#define ODBC_SQLForeignKeys     40
#define ODBC_SQLPrimaryKeys     41
#define ODBC_SQLProcedureColumns     42
#define ODBC_SQLProcedures     43
#define ODBC_SQLSpecialColumns     44
#define ODBC_SQLStatistics     45
#define ODBC_SQLTablePrivileges     46
#define ODBC_SQLTables    47
#define ODBC_SQLFreeStmt     48
#define ODBC_SQLCancel     49
#define ODBC_SQLTransact     50
#define ODBC_SQLDisconnect      51
#define ODBC_SQLFreeConnect     52
#define ODBC_SQLFreeEnv     53

#endif