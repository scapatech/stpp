#include "base.h"

SE_INT Scapa_ODBC_SQLAllocEnv (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{	
  /**DBG** printf("Base function called\n"); **/

   // arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// api call

	if(( SQLAllocEnv((HENV *)args[0].pvalue) ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlAllocEnv Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlAllocEnv Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLAllocConnect (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	if (args[1].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// api call

	if(( SQLAllocConnect( *((HENV * )args[0].pvalue), 
						   (HDBC * )args[1].pvalue ) )
						                                != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlAllocConnect Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlAllocConnect Pass\n"); **/
         
    return 0;
}


SE_INT Scapa_ODBC_SQLConnect  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;      

    /**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check 

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    // driver name

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//userid

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//user password

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    // api call

	if((retcode= SQLConnect(		  *((HDBC * )args[0].pvalue),
							 ((SE_STRING *)args[1].pvalue)->data, 
														 SQL_NTS,
							 ((SE_STRING *)args[2].pvalue)->data,
														 SQL_NTS,
							 ((SE_STRING *)args[3].pvalue)->data,
													    SQL_NTS))
						                               != SQL_SUCCESS)
	{
		if(retcode == SQL_SUCCESS_WITH_INFO)
		{
		  /* printf("sqlconnect with info %d:\n",GetLastError()); */
		  /* continue */
		}
		else
		{
			/**DBG** printf("sqlconnect Fail Code =%i:\n",retcode); **/
			return(-1);
		}
	}
    /**DBG** printf("sqlConnect Pass\n"); **/
         
    return 0;
}


SE_INT Scapa_ODBC_SQLDriverConnect  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/
  /**DBG** printf("******************************\n"); **/
  /**DBG** printf("* function not implemented   *\n"); **/
  /**DBG** printf("* due to IO user requirement *\n"); **/
  /**DBG** printf("******************************\n"); **/
		  
		   return 0;
}

SE_INT Scapa_ODBC_SQLDataSources (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	RETCODE    retcode;
	UCHAR FAR* tempDesc;
    UCHAR FAR* tempName;
	SWORD FAR  tempDescSize;
	SWORD FAR  tempNameSize;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	//size of name

	if (args[2].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//size of desc

	if (args[3].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	
	// alloc memory for return strings 

    tempName = malloc(*(SE_INT *)(args[2].pvalue)*sizeof(UCHAR FAR));
	tempDesc = malloc(*(SE_INT *)(args[3].pvalue)*sizeof(UCHAR FAR));

	// api call
    retcode= SQLDataSources(      *((HENV * )args[0].pvalue),
							      *(SE_INT *)(args[1].pvalue),
													 tempName,						           
								  *(SE_INT *)(args[2].pvalue), 
												&tempNameSize, 
										 	         tempDesc, 
							      *(SE_INT *)(args[3].pvalue), 
												&tempDescSize);

	if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))
	{
	  /**DBG** printf("sqlDataSources Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlDataSources Pass\n"); **/
    
	/**DBG** printf("RESULTS:%s:%s:",tempName,tempDesc); **/

	free(tempName);
	free(tempDesc);  //dont leak that memory

    return 0;
}

SE_INT Scapa_ODBC_SQLDrivers (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	UCHAR FAR* tempDesc;
    UCHAR FAR* tempName;
	SWORD FAR  tempDescSize;
	SWORD FAR  tempNameSize;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	//size of name

	if (args[2].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//size of desc

	if (args[3].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	
	// alloc memory for return strings 

    tempName = malloc(*(SE_INT *)(args[2].pvalue)*sizeof(UCHAR FAR));
	tempDesc = malloc(*(SE_INT *)(args[3].pvalue)*sizeof(UCHAR FAR));

    //api call

	retcode= SQLDrivers(      *((HENV * )args[0].pvalue),
							 *(SE_INT *)(args[1].pvalue),
										        tempName,						           
							 *(SE_INT *)(args[2].pvalue), 
										   &tempNameSize, 
							 			        tempDesc, 
							 *(SE_INT *)(args[3].pvalue),
										  &tempDescSize);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlDrivers Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlDrivers Pass\n"); **/
    
    /**DBG** printf("RESULTS:%s:%s:",tempName,tempDesc); **/

    
	free(tempName);
	free(tempDesc);  //dont leak that memory
	
	return 0;
}


SE_INT Scapa_ODBC_SQLGetInfo  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	RETCODE    retcode;
	char       tempDesc_string[SQL_MAX_OPTION_STRING_LENGTH + 1];
	PTR        tempDesc  = (PTR) &tempDesc_string[0];
	SWORD FAR  tempDescSize;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	

	if (args[2].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
    //api call


	retcode= SQLGetInfo(         *((HDBC * )args[0].pvalue),
							    *(SE_INT *)(args[1].pvalue),
										           tempDesc,						           
								*(SE_INT *)(args[2].pvalue),
											 &tempDescSize);

    if(!( (retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlGetInfo Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlGetInfo Pass RETCODE =%i:\n",retcode); **/
    
    /**DBG** printf("RESULTS:%s:%i:",tempDesc,tempDescSize); **/
	
	return 0;
    
}

SE_INT Scapa_ODBC_SQLGetFunctions  (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	UWORD      *tempDesc;
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	if( ( *(SE_INT *)(args[1].pvalue) ) == 0)
	{
		   tempDesc = malloc( 100*sizeof(UWORD) );
	}
	else   tempDesc = malloc( 1*sizeof(UWORD) );



	retcode= SQLGetFunctions(      *((HDBC * )args[0].pvalue),
						  	       *(SE_INT *)(args[1].pvalue),
										tempDesc);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlGetFunctions Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlGetFunctions Pass\n"); **/
    

    /**DBG** printf("RESULTS:%i:\n",tempDesc[0]); **/  
  
	free(tempDesc);  //dont leak that memory
	
	return 0;
}


SE_INT Scapa_ODBC_SQLGetTypeInfo     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	
    /**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	retcode= SQLGetTypeInfo(         *((HSTMT * )args[0].pvalue),
							         *(SE_INT *)(args[1].pvalue));

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlGetTypeInfo Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlGetTypeInfo Pass\n"); **/
   	
	return 0;
}

SE_INT Scapa_ODBC_SQLSetConnectOption (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	
    /**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//can be mixed type#


	if (!( (args[2].type == SE_INT_T  ) || (args[2].type == SE_STRING_T) )  )
	{
	  /**DBG** printf("Argument type incorrectly set\n"); **/
		return(-1);
	}
	
	// two possible values for the input type int and ptrString
    // hence different calls to these functions,types are associated
	// with enumeration in arg[1] hence user must have these matching
    // or all hell will break lose in call

	if (args[2].type == SE_INT_T  )
	{
	      retcode= SQLSetConnectOption(   *((HDBC * )args[0].pvalue),
							               *(SE_INT *)(args[1].pvalue),
										   (UDWORD)*(SE_INT *)(args[2].pvalue) );
	}

	if (args[2].type == SE_STRING_T  )
	{
	      retcode= SQLSetConnectOption( *((HDBC * )args[0].pvalue),
							            *(SE_INT *)(args[1].pvalue),										  
									    (UDWORD)((SE_STRING *)args[2].pvalue)->data);
	}


    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlSetConnectionOptions Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlSetConnectionOptions Pass\n"); **/
   	
	return 0;
}

SE_INT Scapa_ODBC_SQLGetConnectOption (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	char       result_string[SQL_MAX_OPTION_STRING_LENGTH + 1];
	PTR        result = (PTR) &result_string[0];
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	

    retcode= SQLGetConnectOption(   *((HDBC * )args[0].pvalue),
							        *(SE_INT *)(args[1].pvalue),
								     result);
	


    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlGetConnectionOptions Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
	
    /**DBG** printf("sqlGetConnectionOptions Pass RETCODE =%i:\n",retcode); **/
   

    /**DBG** printf("RESULTS:%i:",*(long *)result); **/

	return 0;
}


SE_INT Scapa_ODBC_SQLSetStmtOption    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	
    /**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//check enumeration parameter 2 on api call see SQL.H for 
	
	if (!( (args[2].type == SE_INT_T  ) || (args[2].type == SE_STRING_T) )  )
	{
	  /**DBG** printf("Argument type incorrectly set\n"); **/
		return(-1);
	}
	
	// two possible values for the input type int and ptrString
    // hence different calls to these functions,types are associated
	// with enumeration in arg[1] hence user must have these matching
    // or all hell will break lose in call

	if (args[2].type == SE_INT_T  )
	{
	      retcode= SQLSetStmtOption(   *((HSTMT * )args[0].pvalue),
							               *(SE_INT *)(args[1].pvalue),
										   (UDWORD)*(SE_INT *)(args[2].pvalue) );
	}

	if (args[2].type == SE_STRING_T  )
	{
	      retcode= SQLSetStmtOption(    *((HSTMT * )args[0].pvalue),
							            *(SE_INT *)(args[1].pvalue),										  
									    (UDWORD)((SE_STRING *)args[2].pvalue)->data);
	}


    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlSetStmtOptions Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlSetStmtOptions Pass\n"); **/
   	
	return 0;
}

SE_INT Scapa_ODBC_SQLGetStmtOption     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	char       result_string[SQL_MAX_OPTION_STRING_LENGTH + 1];
	PTR        result = (PTR) &result_string[0];
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//check enumeration parameter 2 on api call see SQL.H for 
	// enumeration on sql.h seems to run from 0-14 with redfintions

	if (!(( *(SE_INT *)(args[1].pvalue) >= 0) && (*(SE_INT *)(args[1].pvalue) <=14 )))
	{
	  /**DBG** printf("Enumeration on GetStmtOptions incorrectly set\n"); **/
		return(-1);
	}
	
	

	//return type can be an integer or a Ptr to string
	//hence no user engine input required due to results
	//being ignored only required to cast from results
	//integer and Ptr str both can be construct from void *
	//ie void * cast to String *
    //ie void * to int (int/long)?

    retcode= SQLGetStmtOption(   *((HSTMT * )args[0].pvalue),
							     *(SE_INT *)(args[1].pvalue),
								 result);
	


    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlGetStmtOptions Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
	
    /**DBG** printf("sqlGetStmtOptions Pass\n"); **/
   
    /**DBG** printf("RESULTS:%i:",*(long *)result); **/

	return 0;
}

SE_INT Scapa_ODBC_SQLAllocStmt     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{

  /**DBG** printf("Base function called\n"); **/
           
	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	if (args[1].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// api call

	if(( SQLAllocStmt( *((HDBC * )args[0].pvalue),
						(HSTMT *)args[1].pvalue))
										!= SQL_SUCCESS)
	{
	  /**DBG** printf("sqlAllocStmt Fail\n"); **/
		return(-1);
	}

	/**DBG** printf("sqlAllocStmt Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLPrepare    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	
	RETCODE retcode;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// sql string

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// api call

	if(( retcode =SQLPrepare(    *((HSTMT * )args[0].pvalue), 
	      						 ((SE_STRING *)args[1].pvalue)->data, 
						 strlen(((SE_STRING *)args[1].pvalue)->data)))
						                                != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlPrepare Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlPrepare Pass\n"); **/
         
    return 0;
}
SE_INT Scapa_ODBC_SQLBindParameter     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
          	
	RETCODE    retcode;
	UCHAR FAR* tempName;
	SDWORD FAR tempNameSize;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 8

	if ( narg != 8)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// parameter position in select 1,2,3 from ... i.e. start at 1

	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// type

	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  c data types

	if (args[3].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//  sql data types

	if (args[4].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    //somekinda limit setter

	if (args[5].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    //not 100% sure function of this
	
	if (args[6].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//size of return string

	if (args[7].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	
	// malloc memory for return strings 

    tempName = malloc(*(SE_INT *)(args[7].pvalue));
	
	
	
	// api call

	if(( retcode =SQLBindParameter(  *((HSTMT * )args[0].pvalue),
							  *(SE_INT *)(args[1].pvalue),
							  *(SE_INT *)(args[2].pvalue),
							  *(SE_INT *)(args[3].pvalue),							  							  							  
							  *(SE_INT *)(args[4].pvalue),							  							  							  
						      *(SE_INT *)(args[5].pvalue),
						      *(SE_INT *)(args[6].pvalue),
							                     tempName,
							  *(SE_INT *)(args[7].pvalue),
										     &tempNameSize						           
							     ) ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlBindParameter Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlBindParameter Pass\n"); **/
         
    return 0;
}


SE_INT Scapa_ODBC_SQLParamOptions     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{ 
#if (0 != 0)
	RETCODE retcode;
	UDWORD  tempNo;
	UDWORD  FAR* tempArray;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 8

	if ( narg < 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// size of array
	
	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //cant find params to range check from
	
	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//

	
	
	
	// api call

	if(( retcode =SQLBindParameter(  *((HSTMT * )args[0].pvalue),
							  *(SE_INT *)(args[1].pvalue),
							  *(SE_INT *)(args[2].pvalue),
							  *(SE_INT *)(args[3].pvalue),							  							  							  
							  *(SE_INT *)(args[4].pvalue),							  							  							  
						      *(SE_INT *)(args[5].pvalue),
						      *(SE_INT *)(args[6].pvalue),
							                     tempName,
							  *(SE_INT *)(args[7].pvalue),
										     tempNameSize						           
							     ) ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlBindParameter Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlBindParameter Pass\n"); **/
  */
	
#endif
	/**DBG** printf("**************************************\n"); **/
	/**DBG** printf("* not implemented due to non-sensicle*\n"); **/
	/**DBG** printf("* documentation for function         *\n"); **/
	/**DBG** printf("**************************************\n"); **/

    return 0;

}
SE_INT Scapa_ODBC_SQLGetCursorName     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
	UCHAR   FAR*   cursorName;
	SWORD   size;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    cursorName = malloc( sizeof(UCHAR)*255 + 1);


	if(( retcode =SQLGetCursorName(  *((HSTMT * )args[0].pvalue),
												      cursorName,
										      strlen(cursorName),
										  &size) ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlGetCursorName Fail retcode =%i:\n",retcode); **/
		return(-1);
	}

	/**DBG** printf("sqlGetCursorName Pass\n"); **/

	/**DBG** printf("RESULTS:%s:%i:\n",cursorName,size); **/

    free(cursorName);

    return 0;

}


SE_INT Scapa_ODBC_SQLSetCursorName     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{ 

	RETCODE retcode;
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  string
	
	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	if(( retcode =SQLSetCursorName(  *((HSTMT * )args[0].pvalue),
							 ((SE_STRING *)args[1].pvalue)->data,
					strlen(((SE_STRING *)args[1].pvalue)->data)													
							     ) ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlSetCursorName Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlSetCursorName Pass\n"); **/


    return 0;
}


SE_INT Scapa_ODBC_SQLSetScrollOptions(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
          
	RETCODE retcode;
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  concurrency enum
	
	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	if ((*(SE_INT *)(args[1].pvalue) < 1 ) || ( *(SE_INT *)(args[1].pvalue) > 4))
	{
	  /**DBG** printf("Enumeration on arg[1] out of range\n"); **/
		return (-1);
	}



	//  number of rows to buffer or enum
	//  cant do range check on enum

	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// number of rows in a row set
	
	if (args[3].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	


    retcode =SQLSetScrollOptions(  *((HSTMT * )args[0].pvalue),
							 			*(SE_INT *)(args[1].pvalue),
										*(SE_INT *)(args[2].pvalue),
										*(SE_INT *)(args[3].pvalue) );

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
    {
      /**DBG** printf("sqlSetScrollOptions Fail retcode =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlSetScrollOptions Pass\n"); **/


    return 0;
}


SE_INT Scapa_ODBC_SQLExecute     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// api call

	if( (SQLExecute(  *( (HSTMT * )args[0].pvalue ) ) )
						                                != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlExec Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlExec Pass\n"); **/
         
    return 0;
}


SE_INT Scapa_ODBC_SQLExecDirect(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	RETCODE retcode;

	/**DBG* printf("Scapa_ODBC_SQLExecDirect called\n");*/ 

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG* printf("Incorrect Arguments\n");*/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG* printf("Argument type incorrect\n");*/
		return (-1);
	}

	// sql string

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG* printf("Argument type incorrect\n");*/
		return (-1);
	}


	// api call

	if(( retcode =SQLExecDirect(         *((HSTMT * )args[0].pvalue), 
	      						 ((SE_STRING *)args[1].pvalue)->data, 
						  strlen(((SE_STRING *)args[1].pvalue)->data)))
						                                != SQL_SUCCESS)
	{
	    /**DBG**/ printf("******************************************");
	    /**DBG**/ printf("* SqlExecDirect Fail retcode =%i:\n", retcode);
	    /**DBG**/ printf("******************************************");
		return(-1);
	}
	/**DBG** printf("sqlExecDirect Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLNativeSql     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
    UCHAR  FAR*  output;
	SDWORD FAR   size;
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  gen string
	
	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  size 
	
	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    output=malloc( *(SE_INT *)(args[2].pvalue ));

	if(( retcode =SQLNativeSql(  *((HDBC * )args[0].pvalue),
						 ((SE_STRING *)args[1].pvalue)->data,
					strlen(((SE_STRING *)args[1].pvalue)->data),
					                                  output,
							      *(SE_INT *)(args[2].pvalue),
								  &size  	) ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlNativeSql Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlNAtiveSql Pass\n"); **/


	/**DBG** printf("RESULTS:%s:%i:\n",output,size); **/

    return 0;
}


SE_INT Scapa_ODBC_SQLDescribeParam     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
	SWORD  FAR   type;
	UDWORD FAR   precsion;
	SWORD  FAR   scale;
	SWORD  FAR   nullable;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// column no
	
	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	/**DBG** printf("the parameter number was:%i:", *(SE_INT *)(args[1].pvalue)); **/

	retcode =SQLDescribeParam(  *((HSTMT * )args[0].pvalue),
							  *(SE_INT *)(args[1].pvalue),
							                        &type,
												&precsion,
							  					&scale,
												&nullable);
    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))
	{
	  /**DBG** printf("sqldescribeParam Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqldescribeParam Pass\n"); **/


    /**DBG** printf("RESULTS:%i:%i:\n",type,scale); **/

    return 0;
}

SE_INT Scapa_ODBC_SQLNumParams     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
	SWORD   FAR noof;
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}



    
	retcode =SQLNumParams(  *((HSTMT * )args[0].pvalue),
						                   &noof);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))
	{
	  /**DBG** printf("sqlparamnum Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlparanum Pass\n"); **/


    /**DBG** printf("RESULTS:%i:\n",noof); **/

    return 0;
}


SE_INT Scapa_ODBC_SQLParamData     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
	char       tempDesc_string[SQL_MAX_OPTION_STRING_LENGTH + 1];
	PTR        results  = (PTR) &tempDesc_string[0];
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
    
	retcode =SQLParamData(  *((HSTMT * )args[0].pvalue),
						                      &results);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))
	{
	  /**DBG** printf("sqlparadata Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlparadata Pass\n"); **/


    /**DBG** printf("RESULTS:%s:\n",(char *)&results); **/

    return 0;
}


SE_INT Scapa_ODBC_SQLPutData     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	RETCODE retcode;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument1 type incorrect\n"); **/
		return (-1);
	}

	// size of max ?????

	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument2 type incorrect\n"); **/
		return (-1);
	}


	// pointer to storage of above type

	if (args[2].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument3 type incorrect\n"); **/
		return (-1);
	}


	// api call

	if(( retcode =SQLPutData(  *((HSTMT * )args[0].pvalue),
							          (args[2].pvalue),
	      				     *(SE_INT *)(args[1].pvalue) 
						   ) )       != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlPutData Fail retcode =%i:\n",retcode); **/
		return(-1);
	}
	/**DBG** printf("sqlPutData \n"); **/


	return(0);
}




SE_INT Scapa_ODBC_SQLRowCount     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
	SDWORD  FAR rowCount;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument1 type incorrect\n"); **/
		return (-1);
	}

	// api call

	if(( retcode =SQLRowCount(  *((HSTMT * )args[0].pvalue),
									&rowCount					
								) )       != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlRowCount Fail retcode =%i:\n",retcode); **/
		return(-1);
	}

	/**DBG** printf("sqlrowcount \n"); **/

	/**DBG** printf("RESULTS:%i:",rowCount); **/

	return(0);
}


SE_INT Scapa_ODBC_SQLNumResultCols     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE retcode;
	SWORD  FAR noof;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument1 type incorrect\n"); **/
		return (-1);
	}


	// api call

	if(( retcode =SQLNumResultCols(  *((HSTMT * )args[0].pvalue),
															&noof
	      				 		 ) )       != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlNumResultsCol Fail retcode =%i:\n",retcode); **/
		return(-1);
	}

	/**DBG** printf("sqlNumResultsCol \n"); **/

	/**DBG** printf("RESULTS:%i:",noof); **/


	return(0);
}



SE_INT Scapa_ODBC_SQLDescribeCol     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{

    RETCODE retcode;
    UCHAR  FAR* name;
	SWORD FAR   bytes;
	SWORD FAR   type;
	UDWORD FAR   precision;
	SWORD FAR   scale;
	SWORD FAR   nullable;
	
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}

	
	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument1 type incorrect\n"); **/
		return (-1);
	}

	// column number

	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  size of output
	
	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    name = malloc(1000); //sort out later

	if(( retcode =SQLDescribeCol(*((HSTMT * )args[0].pvalue),
								  *(SE_INT *)(args[1].pvalue),
													  name,
								  *(SE_INT *)(args[2].pvalue),
											          &bytes,
													  &type,
												  &precision,
												      &scale,
												    &nullable)
											  ) != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlDescribeCol Fail retcode =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlDescribeCol Passretcode =%i:\n",retcode); **/


    /**DBG** printf("RESULTS:%s::\n",name); **/

	free(name); //clean up memory

    return 0;
}


SE_INT Scapa_ODBC_SQLColAttributes     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
	SDWORD  FAR    returnInt;
    UCHAR  FAR* returnDesc;
	SWORD FAR   bytes;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  parameter

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//descriptor
	
	if (args[2].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//check enumeration parameter 2 on api call see SQL.H for 

	if (!(( *(SE_INT *)(args[2].pvalue) >= 0) && (*(SE_INT *)(args[2].pvalue) <=18 )))
	{
	  /**DBG** printf("Enumeration on SQLColAttributes incorrectly set\n"); **/
		return(-1);
	}
	
	//size of name

	if (args[3].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	
	returnDesc = malloc(*(SE_INT  *)(args[3].pvalue)); // clear this up later
	
	// api call

    retcode= SQLColAttributes(      *((HSTMT * )args[0].pvalue),
							       *(SE_INT *)(args[1].pvalue),
							     *(SE_INT *)(args[2].pvalue),
												   returnDesc,
								   *(SE_INT  *)(args[3].pvalue),
														&bytes,
								 					&returnInt );

	if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))
	{
	  /**DBG** printf("sqlColAttributes Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

	/**DBG** printf("sqlColAttributes Pass\n"); **/
    
	/**DBG** printf("RESULTS:%s:%i:",returnDesc,returnInt); **/

	free(returnDesc);

    return 0;
}


SE_INT Scapa_ODBC_SQLBindCol     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
    UCHAR  FAR* returnDesc;
	SDWORD  FAR    returnInt;


	/**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//  parameter

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//descriptor
	
	if (args[2].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	//size of name

	if (args[3].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	
	returnDesc = malloc(*(SE_INT *)(args[3].pvalue)); // clear this up later
	
	// api call

    retcode= SQLBindCol(      *((HSTMT * )args[0].pvalue),
							       *(SE_INT *)(args[1].pvalue),
							     *(SE_INT *)(args[2].pvalue),
												   returnDesc,
						           *(SE_INT *)(args[3].pvalue) ,
									&returnInt);

	if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))
	{
	  /**DBG** printf("sqlBindCol Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

	/**DBG** printf("sqlBindCol Pass\n"); **/
    
//	/**DBG** printf("RESULTS:%s:%i:",returnDesc,returnInt); **/

	free(returnDesc);

    return 0;
}



SE_INT Scapa_ODBC_SQLFetch     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
           
	RETCODE    retcode;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    //api call

	retcode= SQLFetch(    *((HSTMT * )args[0].pvalue) );

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlFetch Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlFetch  Pass\n"); **/
   	
	return 0;
}


SE_INT Scapa_ODBC_SQLExtendedFetch      (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
    UWORD FAR* results;
	UDWORD FAR rows;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// type of fetch

	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    // number of rows

	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    results = malloc( *(SE_INT *)(args[2].pvalue)*sizeof(UWORD) );

    //api call

	retcode= SQLExtendedFetch(  *((HSTMT * )args[0].pvalue), 
							  *(SE_INT *)(args[1].pvalue),
							    *(SE_INT *)(args[2].pvalue),
													&rows,
													results	);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlExtendedFetch Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlExtendedFetch  Pass\n"); **/

    /**DBG** printf("RESULTS:%s:%i:\n",results[0],rows); **/

	return(0);

}



SE_INT Scapa_ODBC_SQLGetData     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE    retcode;
    UWORD FAR* results;
	SDWORD FAR bytes;

	/**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// column no

	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    // number of rows

	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//  length

	if (args[3].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
    results = malloc( *(SE_INT *)(args[3].pvalue)*sizeof(UWORD) );

    //api call

	retcode= SQLGetData(  *((HSTMT * )args[0].pvalue), 
						  *(SE_INT *)(args[1].pvalue),
					      *(SE_INT *)(args[2].pvalue),
											    results,
			   	 		    *(SE_INT *)(args[3].pvalue),
												&bytes	);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlGetData Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlGetData  Pass\n"); **/

    /**DBG** printf("RESULTS:%s:%i:\n",results[0],bytes); **/

	return(0);
}



SE_INT Scapa_ODBC_SQLSetPos     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{ 
	
	RETCODE    retcode;
    
	/**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// position
	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    // operation

	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//  lock

	if (args[3].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
   

    //api call

	retcode= SQLSetPos(  *((HSTMT * )args[0].pvalue), 
						  *(SE_INT *)(args[1].pvalue),
					      *(SE_INT *)(args[2].pvalue),
							*(SE_INT *)(args[3].pvalue));
			   	 		   

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlSetPos Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}
    /**DBG** printf("sqlSetPos  Pass\n"); **/


	return(0);
}

SE_INT Scapa_ODBC_SQLError     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	

	RETCODE      retcode;
	UCHAR   FAR* state;
	SDWORD  FAR* error;
	UCHAR   FAR* message;
    SWORD   FAR  bytes;
	

    /**DBG** printf("Base function called\n"); **/

	// arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	//env handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	
	//connect handle

	if (args[1].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//stmt handle

	if (args[2].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	
	// 

	if (args[3].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// alloc memory for return strings 

    message = malloc(*(SE_INT *)(args[3].pvalue));
    state = malloc(*(SE_INT *)(args[3].pvalue));
    error = malloc(*(SE_INT *)(args[3].pvalue));

    //api call

	retcode= SQLError(  *((HENV * )args[0].pvalue),
						*((HDBC * )args[1].pvalue),
					    *((HSTMT *)args[2].pvalue),
										     state,						           
											 error, 
										   message,
					   *(SE_INT *)(args[3].pvalue),
										     &bytes);

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlError Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlError Pass\n"); **/
    
    /**DBG** printf("RESULTS1:%s:\n",message); **/
    /**DBG** printf("RESULTS2:%s:\n",state); **/
    /**DBG** printf("RESULTS3:%s:\n",error); **/

	return(0);

	//free(message);  //dont leak that memory
}


SE_INT Scapa_ODBC_SQLMoreResults     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLMoreResults(  *((HSTMT * )args[0].pvalue));
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("sqlMoreResults Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlMoreResults Pass\n"); **/
   
	return(0);
}




SE_INT Scapa_ODBC_SQLColumnPrivileges(SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

	// arguments should be 5

	if ( narg != 5)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//table name

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// column wildcard

	if (args[4].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLColumnPrivileges(  *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
						((SE_STRING *)args[4].pvalue)->data,
                    strlen(	((SE_STRING *)args[4].pvalue)->data) );
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLColumnPrivilegess Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlColumnPrivileges Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLColumns     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

	// arguments should be 5

	if ( narg != 5)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//table name

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// column wildcard

	if (args[4].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLColumns  (  *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
						((SE_STRING *)args[4].pvalue)->data,
                    strlen(	((SE_STRING *)args[4].pvalue)->data) );
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLColumn Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlColumns pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLForeignKeys     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

	// arguments should be 7

	if ( narg != 7)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//F.Key wildcard

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// F.KEY owner

	if (args[4].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    
	// foriegn key name

	if (args[5].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
	// foriegn key name

	if (args[6].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}
    //api call

	retcode= SQLForeignKeys(  *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
						((SE_STRING *)args[4].pvalue)->data,
                    strlen(	((SE_STRING *)args[4].pvalue)->data),
					((SE_STRING *)args[5].pvalue)->data,
                    strlen(	((SE_STRING *)args[5].pvalue)->data),
				                      	((SE_STRING *)args[6].pvalue)->data,
                    strlen(	((SE_STRING *)args[6].pvalue)->data)     );
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLForeignKeys Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlForeignKeys Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLPrimaryKeys     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

    // arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//table wildcard

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLPrimaryKeys( *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data) );
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLPrimaryKeys Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlPrimaryKeys Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLProcedures    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

    // arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//table wildcard

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}



    //api call

	retcode= SQLProcedures( *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data)
					);
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLProcedures Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlProcedures Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLProcedureColumns      (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

    // arguments should be 5

	if ( narg != 5)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//table wildcard

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//table wildcard

	if (args[4].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    //api call

	retcode= SQLProcedureColumns( *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
						((SE_STRING *)args[4].pvalue)->data,
                    strlen(	((SE_STRING *)args[4].pvalue)->data));
								

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLProcedureColumns Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlProcedureColumns Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLSpecialColumns     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

    // arguments should be 7

	if ( narg != 7)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum

	if (args[1].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//quantifier

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// table

	if (args[4].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//scope

	if (args[5].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//nullable

	if (args[6].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLSpecialColumns( *((HSTMT * )args[0].pvalue),
								*(SE_INT *)(args[1].pvalue),
							((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
		                	((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
						((SE_STRING *)args[4].pvalue)->data,
                    strlen(	((SE_STRING *)args[4].pvalue)->data),
						*(SE_INT *)(args[5].pvalue),
						*(SE_INT *)(args[6].pvalue)  );
                

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLSpecialColumns Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlSpecialColumns Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLStatistics     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

    // arguments should be 6

	if ( narg != 6)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// table

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//scope

	if (args[4].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//nullable

	if (args[5].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLStatistics( *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
						((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
					*(SE_INT *)(args[4].pvalue),
						*(SE_INT *)(args[5].pvalue)  );
                

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLStatistics Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlStatistics Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLTablePrivileges     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
	RETCODE      retcode;

	/**DBG** printf("Base function called\n"); **/

    // arguments should be 4

	if ( narg != 4)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// table

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


    //api call

	retcode= SQLTablePrivileges( *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
                             ((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data)
						  );
                

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLTablePrivileges Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlTablePrivileges Pass\n"); **/
   
	return (0);
}


SE_INT Scapa_ODBC_SQLTables    (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
    RETCODE      retcode;

    /**DBG** printf("Base function called\n"); **/

    // arguments should be 5

	if ( narg != 5)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	// handle

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	//quantifier

	if (args[1].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//owner

	if (args[2].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// table

	if (args[3].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// coluimn type

	if (args[4].type != SE_STRING_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

    //api call

	retcode= SQLTables( *((HSTMT * )args[0].pvalue),
							((SE_STRING *)args[1].pvalue)->data,
                    strlen(	((SE_STRING *)args[1].pvalue)->data),
		                	((SE_STRING *)args[2].pvalue)->data,
                    strlen(	((SE_STRING *)args[2].pvalue)->data),
                             ((SE_STRING *)args[3].pvalue)->data,
                    strlen(	((SE_STRING *)args[3].pvalue)->data),
					  ((SE_STRING *)args[4].pvalue)->data,
                    strlen(	((SE_STRING *)args[4].pvalue)->data)
						  );
                

    if(!((retcode == SQL_SUCCESS) || (retcode == SQL_SUCCESS_WITH_INFO)))	
	{
	  /**DBG** printf("SQLTables Fail RETCODE =%i:\n",retcode); **/
		return(-1);
	}

    /**DBG** printf("sqlTables Pass\n"); **/
   
	return (0);
}

SE_INT Scapa_ODBC_SQLFreeStmt     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 2

	if ( narg != 2)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// enum release modifier

	if (args[1].type != SE_INT_T  )
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	//check enumeration parameter 2 on api call see SQL.H for 

	if (!(( *(SE_INT *)(args[1].pvalue) >= 0) && (*(SE_INT *)(args[1].pvalue) <=3 )))
	{
	  /**DBG** printf("Enumeration on SQLFreeStmt incorrectly set\n"); **/
		return(-1);
	}

	// api call

	if(( SQLFreeStmt(  *((HSTMT * )args[0].pvalue), 
	      			   *(SE_INT *)(args[1].pvalue)))
						                          != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlFreeStmt Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlFreeStmt Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLCancel     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// api call

	if(( SQLCancel(  *((HSTMT * )args[0].pvalue) ))
						                          != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlCancel Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlCancel Pass\n"); **/
         
    return 0;
}


SE_INT Scapa_ODBC_SQLTransact     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 3

	if ( narg != 3)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check env

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// type check hdbc

	if (args[1].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// type of transaction cpommit /rollback

	if (args[2].type != SE_INT_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}


	// api call

	if(( SQLTransact(  *((HENV * )args[0].pvalue) ,
					 *((HDBC * )args[1].pvalue),
					 *(SE_INT *)(args[2].pvalue) ))
						                          != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlTransact Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlTransact Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLDisconnect      (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// api call

	if(( SQLDisconnect( *((HDBC * )args[0].pvalue)) )  != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlDisconnect Fail\n"); **/
		return(-1);
	}

	/**DBG** printf("sqlDisconnect Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLFreeConnect     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// api call

	if(( SQLFreeConnect( *((HDBC * )args[0].pvalue) ))  != SQL_SUCCESS)
	{
	  /**DBG** printf("sqlFreeConnect Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("sqlFreeConnect Pass\n"); **/
         
    return 0;
}

SE_INT Scapa_ODBC_SQLFreeEnv     (SE_HANDLE *handle, SE_INT narg, SE_REFERENCE *args, SE_OPAQUE data)
{
  /**DBG** printf("Base function called\n"); **/

	// arguments should be 1

	if ( narg != 1)
	{
	  /**DBG** printf("Incorrect Arguments\n"); **/
		return(-1);
	}


	// type check

	if (args[0].type != SE_OPAQUE_T)
	{
	  /**DBG** printf("Argument type incorrect\n"); **/
		return (-1);
	}

	// api call

	if(( SQLFreeEnv( *((HENV * )args[0].pvalue)) )  != SQL_SUCCESS)
	{
	  /**DBG** printf("SQLFreeEnv Fail\n"); **/
		return(-1);
	}
	/**DBG** printf("SQLFreeEnv Pass\n"); **/
         
    return 0;
}










