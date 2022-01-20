#include    <stdio.h>
#include    <stdlib.h>
#include    <string.h>

#include    "component.h"
#include    <windows.h>

#include    <sql.h>
#include    <sqlext.h>

extern SE_INT MY_MemoryAlloc(SE_HANDLE *handle, SE_INT n, SE_OPAQUE *p);
extern SE_INT MY_MemoryFree(SE_HANDLE *handle, SE_OPAQUE *p);
extern SE_INT Scapa_ODBC_SQLAllocEnv(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLAllocConnect (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLConnect  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLDriverConnect  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLDataSources (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLDrivers (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetInfo  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetFunctions  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetTypeInfo(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLSetConnectOption (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetConnectOption (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLSetStmtOption    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetStmtOption(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLAllocStmt(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLPrepare    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLBindParameter(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLParamOptions(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetCursorName(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLSetCursorName(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLSetScrollOptions(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLExecute(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLExecDirect(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLNativeSql(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLDescribeParam(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLNumParams(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLParamData(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLPutData(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLRowCount(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLNumResultCols(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLDescribeCol(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLColAttributes(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLBindCol(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLFetch(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLExtendedFetch (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLGetData(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLSetPos(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLMoreResults(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLError(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLMoreResults(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLColumnPrivileges    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLColumns(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLForeignKeys(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLPrimaryKeys(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLProcedureColumns(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLProcedures(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLSpecialColumns(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLStatistics(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLTablePrivileges(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLTables    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLFreeStmt(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLCancel(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLTransact(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLDisconnect (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLFreeConnect(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);
extern SE_INT Scapa_ODBC_SQLFreeEnv(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data);

