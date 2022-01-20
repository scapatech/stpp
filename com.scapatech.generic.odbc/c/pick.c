#include "pick.h"

SE_INT SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_OPAQUE data, SE_INT nargument, SE_REFERENCE *arguments)
{
	return 0;
}

SE_INT SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_OPAQUE data, SE_INT nargument, SE_REFERENCE *arguments)
{
   SE_INT err;
   
  /**DBG** printf("component Execeute called  "); **/
	
  /**DBG** printf("method = %d\n", method); **/

	switch (method)
	{
		

        case (ODBC_SQLAllocEnv ):
		{
		  /**DBG** printf(" ODBC_SQLAllocEnv....\n"); **/
			err = Scapa_ODBC_SQLAllocEnv (handle, nargument, arguments,data);
			break;
        }
		case (ODBC_SQLAllocConnect ):
		{
		  /**DBG** printf(" ODBC_SQLAllocConnect....\n"); **/
			err = Scapa_ODBC_SQLAllocConnect (handle, nargument, arguments,data);
			break;
        }
		case (ODBC_SQLConnect  ):
		{
		  /**DBG** printf(" ODBC_SQLConnect ....\n"); **/
            err =	   Scapa_ODBC_SQLConnect  (handle, nargument, arguments, data);
			break;
        }
		case (ODBC_SQLDriverConnect  ):
		{
		  /**DBG** printf(" ODBC_SQLDriverConnect ....\n"); **/
           err =	   Scapa_ODBC_SQLDriverConnect  (handle, nargument, arguments, data);
		   break;
        }
		case (ODBC_SQLDataSources ):
		{
		  /**DBG** printf(" ODBC_SQLDataSources....\n"); **/
           err =	   Scapa_ODBC_SQLDataSources (handle, nargument, arguments, data);
		   break;
        }
		case (ODBC_SQLDrivers ):
        {
	  /**DBG** printf(" ODBC_SQLDrivers....\n"); **/
           err =	   Scapa_ODBC_SQLDrivers (handle, nargument, arguments, data);
		   break;
        }
	    case (ODBC_SQLGetInfo  ):
		{
		  /**DBG** printf(" ODBC_SQLGetInfo ....\n"); **/
           err =	   Scapa_ODBC_SQLGetInfo  (handle, nargument, arguments, data);
		   break;
        }
		case (ODBC_SQLGetFunctions  ):
		{
		  /**DBG** printf(" ODBC_SQLGetFunctions ....\n"); **/
           err =	   Scapa_ODBC_SQLGetFunctions  (handle, nargument, arguments, data);
	       break;
        }
		case (ODBC_SQLGetTypeInfo   ):
		{
		  /**DBG** printf(" ODBC_SQLGetTypeInfo     ....\n"); **/
           err =	   Scapa_ODBC_SQLGetTypeInfo  (handle, nargument, arguments, data);
		   break;
        }
		case (ODBC_SQLSetConnectOption ):
        {
	  /**DBG** printf(" ODBC_SQLSetConnectOption....\n"); **/
           err =	   Scapa_ODBC_SQLSetConnectOption (handle, nargument, arguments, data);
	       break;
        }
	    case (ODBC_SQLGetConnectOption):
		{
		  /**DBG** printf(" ODBC_SQLGetConnectOption ....\n"); **/
           err =	   Scapa_ODBC_SQLGetConnectOption (handle, nargument, arguments, data);
           break;
		}
		case (ODBC_SQLSetStmtOption    ):
		{
		  /**DBG** printf(" ODBC_SQLSetStmtOption    ....\n"); **/
           err =	   Scapa_ODBC_SQLSetStmtOption    (handle, nargument, arguments, data);
        }
		case (ODBC_SQLGetStmtOption     ):
		{
		  /**DBG** printf(" ODBC_SQLGetStmtOption     ....\n"); **/
           err =	   Scapa_ODBC_SQLGetStmtOption     (handle, nargument, arguments, data);
           break;
        }
	    case (ODBC_SQLAllocStmt     ):
        {
	  /**DBG** printf(" ODBC_SQLAllocStmt     ....\n"); **/
           err =	   Scapa_ODBC_SQLAllocStmt     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLPrepare):
	    {
	      /**DBG** printf(" ODBC_SQLPrepare    ....\n"); **/
           err =	   Scapa_ODBC_SQLPrepare    (handle, nargument, arguments, data);
           break;
        }
	    case (ODBC_SQLBindParameter    ):
	    {
	      /**DBG** printf(" ODBC_SQLBindParameter     ....\n"); **/
           err =	   Scapa_ODBC_SQLBindParameter     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLParamOptions):
        {
	  /**DBG** printf(" ODBC_SQLParamOptions     ....\n"); **/
           err =	   Scapa_ODBC_SQLParamOptions     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLGetCursorName     ):
		{
		  /**DBG** printf(" ODBC_SQLGetCursorName     ....\n"); **/
           err =	   Scapa_ODBC_SQLGetCursorName  (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLSetCursorName   ):
		{
		  /**DBG** printf(" ODBC_SQLSetCursorName     ....\n"); **/
           err =	   Scapa_ODBC_SQLSetCursorName (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLSetScrollOptions     ):
		{
		  /**DBG** printf(" ODBC_SQLSetScrollOptions     ....\n"); **/
           err =	   Scapa_ODBC_SQLSetScrollOptions     (handle, nargument, arguments, data);
           break;
		}
		case (ODBC_SQLExecute     ):
		{
		  /**DBG** printf(" ODBC_SQLExecute     ....\n"); **/
           err =	   Scapa_ODBC_SQLExecute     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLExecDirect    ):
		{
		  /**DBG** printf(" ODBC_SQLExecDirect     ....\n"); **/
           err =	   Scapa_ODBC_SQLExecDirect     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLNativeSql     ):
        {
	  /**DBG** printf(" ODBC_SQLNativeSql     ....\n"); **/
           err =	   Scapa_ODBC_SQLNativeSql     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLDescribeParam     ):
		{
		  /**DBG** printf(" ODBC_SQLDescribeParam     ....\n"); **/
           err =	   Scapa_ODBC_SQLDescribeParam (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLNumParams     ):
		{
		  /**DBG** printf(" ODBC_SQLNumParams     ....\n"); **/
           err =	   Scapa_ODBC_SQLNumParams     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLParamData     ):
		{
		  /**DBG** printf(" ODBC_SQLParamData     ....\n"); **/
           err =	   Scapa_ODBC_SQLParamData(handle, nargument, arguments, data);
           break;
		}
		case (ODBC_SQLPutData     ):
		{
		  /**DBG** printf(" ODBC_SQLPutData     ....\n"); **/
           err =	   Scapa_ODBC_SQLPutData     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLRowCount    ):
		{
		  /**DBG** printf(" ODBC_SQLRowCount     ....\n"); **/
           err =	   Scapa_ODBC_SQLRowCount     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLNumResultCols    ):
        {
	  /**DBG** printf(" ODBC_SQLNumResultCols     ....\n"); **/
           err =	   Scapa_ODBC_SQLNumResultCols     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLDescribeCol     ):
		{
		  /**DBG** printf(" ODBC_SQLDescribeCol     ....\n"); **/
           err =	   Scapa_ODBC_SQLDescribeCol     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLColAttributes     ):
		{
		  /**DBG** printf(" ODBC_SQLColAttributes     ....\n"); **/
           err =	   Scapa_ODBC_SQLColAttributes     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLBindCol     ):
		{
		  /**DBG** printf(" ODBC_SQLBindCol     ....\n"); **/
           err =	   Scapa_ODBC_SQLBindCol     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLFetch     ):
		{
		  /**DBG** printf(" ODBC_SQLFetch     ....\n"); **/
           err =	   Scapa_ODBC_SQLFetch     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLExtendedFetch     ):
		{
		  /**DBG** printf(" ODBC_SQLExtendedFetch      ....\n"); **/
           err =	   Scapa_ODBC_SQLExtendedFetch      (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLGetData     ):
        {
	  /**DBG** printf(" ODBC_SQLGetData     ....\n"); **/
           err =	   Scapa_ODBC_SQLGetData     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLSetPos     ):
		{
		  /**DBG** printf(" ODBC_SQLSetPos     ....\n"); **/
           err =	   Scapa_ODBC_SQLSetPos     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLMoreResults     ):
		{
		  /**DBG** printf(" ODBC_SQLMoreResults     ....\n"); **/
           err =	   Scapa_ODBC_SQLMoreResults     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLError     ):
		{
		  /**DBG** printf(" ODBC_SQLError     ....\n"); **/
           err =	   Scapa_ODBC_SQLError     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLColumnPrivileges   ):
		{
		  /**DBG** printf(" ODBC_SQLColumnPrivileges    ....\n"); **/
           err =	   Scapa_ODBC_SQLColumnPrivileges    (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLColumns     ):
        {
	  /**DBG** printf(" ODBC_SQLColumns     ....\n"); **/
           err =	   Scapa_ODBC_SQLColumns     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLForeignKeys     ):
		{
		  /**DBG** printf(" ODBC_SQLForeignKeys     ....\n"); **/
           err =	   Scapa_ODBC_SQLForeignKeys     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLPrimaryKeys     ):
		{ 
		  /**DBG** printf(" ODBC_SQLPrimaryKeys     ....\n"); **/
           err =	   Scapa_ODBC_SQLPrimaryKeys     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLProcedureColumns     ):
		{
		  /**DBG** printf(" ODBC_SQLProcedureColumns     ....\n"); **/
           err =	   Scapa_ODBC_SQLProcedureColumns     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLProcedures     ):
		{
		  /**DBG** printf(" ODBC_SQLProcedures     ....\n"); **/
           err =	   Scapa_ODBC_SQLProcedures     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLSpecialColumns    ):
		{
		  /**DBG** printf(" ODBC_SQLSpecialColumns     ....\n"); **/
           err =	   Scapa_ODBC_SQLSpecialColumns     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLStatistics     ):
		{
		  /**DBG** printf(" ODBC_SQLStatistics     ....\n"); **/
           err =	   Scapa_ODBC_SQLStatistics     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLTablePrivileges     ):
		{
		  /**DBG** printf(" ODBC_SQLTablePrivileges     ....\n"); **/
           err =	   Scapa_ODBC_SQLTablePrivileges     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLTables    ):
		{
		  /**DBG** printf(" ODBC_SQLTables    ....\n"); **/
           err =	   Scapa_ODBC_SQLTables    (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLFreeStmt     ):
		{
		  /**DBG** printf(" ODBC_SQLFreeStmt     ....\n"); **/
           err =	   Scapa_ODBC_SQLFreeStmt     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLCancel     ):
		{
		  /**DBG** printf(" ODBC_SQLCancel     ....\n"); **/
           err =	   Scapa_ODBC_SQLCancel     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLTransact    ):
        {
	  /**DBG** printf(" ODBC_SQLTransact     ....\n"); **/
           err =	   Scapa_ODBC_SQLTransact     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLDisconnect      ):
        {
	  /**DBG** printf(" ODBC_SQLDisconnect      ....\n"); **/
           err =	   Scapa_ODBC_SQLDisconnect      (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLFreeConnect     ):
		{
		  /**DBG** printf(" ODBC_SQLFreeConnect     ....\n"); **/
           err =	   Scapa_ODBC_SQLFreeConnect     (handle, nargument, arguments, data);
           break;
        }
		case (ODBC_SQLFreeEnv     ):
		{
		  /**DBG** printf(" ODBC_SQLFreeEnv     ....\n"); **/
           err =	   Scapa_ODBC_SQLFreeEnv     (handle, nargument, arguments, data);
           break;
        }
       default:
       {
	 /**DBG** printf("default function called\n"); **/
           err =(-1);
           break;
       }
   }

  if (err != 0)
  {
    SE_Printf(handle, "ODBC failure method %d error %d\n", method, err);
    return err;						
  }

    return err;
}

SE_INT SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_OPAQUE data, SE_INT nargument, SE_REFERENCE *arguments)
{
	return 0;

}

