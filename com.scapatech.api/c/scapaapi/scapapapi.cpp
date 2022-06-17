#include "scapaapi.hpp"

#define SE_STRING_CHARS(p)	((*(SE_STRING *)(p)).data)
#define SE_STRING_ALLOC(p)	((*(SE_STRING *)(p)).size)

ScapaAPIClient** prepareClient(SE_HANDLE *handle, ScapaAPIClient **client);
BOOL ValidArgs(SE_HANDLE *handle, short method, SE_INT n_argument, SE_REFER *arguments, SE_INT validNarg, ...);
unsigned int* argCapacity(unsigned int* capacity, int argDataSize);

extern "C" SE_INT __declspec(dllexport) SE_ComponentInitialiseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	int rtn = FAILURE;
	SE_XEnvironment runtimeDirectory;

	pdhLibrary = LoadLibrary("pdh.dll");

	if (SE_XEnvironmentDir(&runtimeDirectory) != SE_XLIBRARY_ERROR)
	{
		if (runtimeDirectory.exists)
		{
			char* path = (char*)malloc(sizeof(char) * (strlen(runtimeDirectory.string) + 32));

			sprintf(path, "%s\\runtime\\engineutils.dll\0", runtimeDirectory.string);

			if (SE_XLibraryCreate(&engineutils, path) != SE_XLIBRARY_ERROR)
			{
				if (SE_XLibrarySymbol(&engineutils, "SE_TraceSSTimer", (void**)&SE_TraceSSTimer) != SE_XLIBRARY_ERROR)
				{
					if (SE_XLibrarySymbol(&engineutils, "SE_TraceStats", (void**)&SE_TraceStats) != SE_XLIBRARY_ERROR)
					{
						if (SE_XLibrarySymbol(&engineutils, "SE_TraceHost", (void**)&SE_TraceHost) != SE_XLIBRARY_ERROR)
						{
							engineUtilsLoaded = TRUE;

							rtn = SUCCESS;
						}
					}
				}
			}

			free(path);
		}
	}
	return rtn;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentFinaliseProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{
	if (engineUtilsLoaded)
		SE_XLibraryDelete(&engineutils);

	return SUCCESS;
}

extern "C" SE_INT __declspec(dllexport) SE_ComponentExecuteProcedure(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments)
{	
	int rtn = FAILURE;
	int errId = 0;
	int errMsgLen = 0;
	unsigned int capacity = 0;

	if (method >= MED__CREATE_START)
	{
		switch (method)
		{
		case MED__CREATE_START:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_OPAQUE_T))
				rtn = CreateAndStartMediation(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
												(char*)SE_STRING_CHARS(arguments[2].pvalue),
												(SE_INT *)(arguments[3].pvalue));
			break;
		
		case MED__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyMediation(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case MED__STOP:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										NULL);
			break;

		case MED__ABORT:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										NULL);
			break;

		case MED__IS_RUNNING:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATION_IS_RUNNING_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case MED__IS_COMPLETED:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATION_IS_COMPLETED_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case MED__IS_SUCCESS:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATION_IS_SUCCESS_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case MED__IS_EFFECTIVE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATION_IS_EFFECTIVE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;
			
		case MED__GET_STATUS_MESSAGE_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATION_STATUS_MSG_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case MED__GET_STATUS_MESSAGES:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATION_STATUS_MSG_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"II",
										START_INDEX_DESC, *(SE_INT *)(arguments[2].pvalue),
										COUNT_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case MED__TIMER_START:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case MED__TIMER_STOP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, MEDIATION, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;
		}
	}
	else if (method >= TSK__MEDIATE)
	{
		switch (method)
		{
		case TSK__MEDIATE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case TSK__MEDIATOR_PARAM_ADD:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										PARAMETER_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case TSK__MEDIATOR_PARAM_REPLACE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										PARAMETER_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										REPLACEMENT_PARAMETER_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case TSK__MEDIATOR_PARAM_REMOVE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										PARAMETER_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case TSK__MEDIATOR_PARAM_REMOVE_ALL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case TSK__MEDIATOR_PARAMS_RESET:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case TSK__MEDIATOR_PARAMS_IS_DEFAULT:

			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										USING_DEFAULT_PARAMETERS_DESC, (unsigned int *)(arguments[3].pvalue),
										"Z",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case TSK__MEDIATOR_PARAMS_GET_COUNT:

			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										PARAMETERS_COUNT_DESC, (unsigned int *)(arguments[3].pvalue),
										"Z",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case TSK__MEDIATOR_PARAMS_GET_INDEX:

			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										PARAMETER_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZI",
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										INDEX_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;
		}
	}
	else if (method >= TSK__CREATE)
	{
		switch (method)
		{
		case TSK__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = CreateTask(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
									(SE_INT *)(arguments[2].pvalue),				// task Id
									(char*)SE_STRING_CHARS(arguments[3].pvalue),	// behaviour (task xml)
									FALSE);											// empty
			break;

		case TSK__CREATE_EMPTY:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = CreateTask(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
									(SE_INT *)(arguments[2].pvalue),				// task Id
									(char*)SE_STRING_CHARS(arguments[3].pvalue),	// connector id
									TRUE);											// empty
			break;

		case TSK__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyTask(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case TSK__GET_CONNECTOR:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case TSK__GET_BEHAVIOUR:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TASK, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;
		}
	}
	else if (method >= SNP_QUERY__CREATE)
	{
		switch (method)
		{
		case SNP_QUERY__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = CreateSnapshotQuery(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
											(SE_INT *)(arguments[2].pvalue),				// query Id
											(char*)SE_STRING_CHARS(arguments[3].pvalue),	// project Name
											(char*)SE_STRING_CHARS(arguments[4].pvalue),	// snapshot Id
											(char*)SE_STRING_CHARS(arguments[5].pvalue));	// sql query

			break;

		case SNP_QUERY__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroySnapshotQuery(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;
		
		case SNP_QUERY__GET_ROW_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										ROW_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case SNP_QUERY__GET_COLUMN_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										COL_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case SNP_QUERY__GET_COLUMN_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										COL_NAME_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"I",
										COL_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case SNP_QUERY__GET_CELL_AS_INT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										INT_VALUE_DESC, (unsigned int*)arguments[4].pvalue,
										"II",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case SNP_QUERY__GET_CELL_AS_STRING:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										STRING_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"II",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case SNP_QUERY__GET_CELL_AS_FLOAT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_FLOAT_T))
				rtn = FloatTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										FLOAT_VALUE_DESC, (SE_FLOAT *)(arguments[4].pvalue),
										"II",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										INT_VALUE_DESC, (unsigned int*)arguments[5].pvalue,
										"III",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue),
										DEFAULT_CELL_VALUE_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;
		
		case SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										STRING_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"IIIZ",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue),
										TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, 0,
										DEFAULT_CELL_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
														
			break;

		case SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_FLOAT_T, SE_FLOAT_T))
				rtn = FloatTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										FLOAT_VALUE_DESC, (SE_FLOAT *)(arguments[5].pvalue),
										"IIF",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue),
										DEFAULT_CELL_VALUE_DESC, *(SE_FLOAT *)(arguments[4].pvalue));
			break;

		case SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										SERIALISED_QUERY_RESULTSET_SIZE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case SNP_QUERY__GET_SERIALISED_RESULTSET:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										SERIALISED_QUERY_RESULTSET_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case SNP_UPDATE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,									// controller Id
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),		// project Name
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),		// snapshot Id
										SQL_STATEMENT_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));	// sql
			break;

		case SNP_QUERY__GET_JSON_RESULTSET_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_SIZE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case SNP_QUERY__GET_JSON_RESULTSET:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case SNP_QUERY__GET_SQL_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										SQL_STATEMENT_SIZE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case SNP_QUERY__GET_SQL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										SQL_STATEMENT_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_SIZE_DESC, (unsigned int *)(arguments[5].pvalue),
										"III",
										INCLUDE_TITLES_DESC, *(SE_INT *)(arguments[2].pvalue),
										INCLUDE_TYPES_DESC, *(SE_INT *)(arguments[3].pvalue),
										INCLUDE_DATA_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case SNP_QUERY__GET_JSON_GRID_RESULTSET:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, SNAPSHOT_QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"III",
										INCLUDE_TITLES_DESC, *(SE_INT *)(arguments[2].pvalue),
										INCLUDE_TYPES_DESC, *(SE_INT *)(arguments[3].pvalue),
										INCLUDE_DATA_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;


		case SNP_SEGMENTED_TIMINGS_REPORT__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 15, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateSnapshotNamedSegmentsTimingsReport(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
																(SE_INT *)(arguments[2].pvalue),				// query Id
																(char*)SE_STRING_CHARS(arguments[3].pvalue),	// project Name
																(char*)SE_STRING_CHARS(arguments[4].pvalue),	// snapshot Id
																(char*)SE_STRING_CHARS(arguments[5].pvalue),	// run Id
																(char*)SE_STRING_CHARS(arguments[6].pvalue),	// metrics
																(char*)SE_STRING_CHARS(arguments[7].pvalue),	// section Ids
																(char*)SE_STRING_CHARS(arguments[8].pvalue),	// component Ids
																(char*)SE_STRING_CHARS(arguments[9].pvalue),	// timer Ids
																(char*)SE_STRING_CHARS(arguments[10].pvalue),	// segment Ids
																(char*)SE_STRING_CHARS(arguments[11].pvalue),	// agent Ids
																(char*)SE_STRING_CHARS(arguments[12].pvalue),	// iterations
																*(SE_INT *)(arguments[13].pvalue),				// show empty timers
																*(SE_INT *)(arguments[14].pvalue));				// show names
			break;

		case SNP_PERIODIC_TIMINGS_REPORT__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 17, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_LONG_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateSnapshotPeriodicTimingsReport(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
															(SE_INT *)(arguments[2].pvalue),				// query Id
															(char*)SE_STRING_CHARS(arguments[3].pvalue),	// project Name
															(char*)SE_STRING_CHARS(arguments[4].pvalue),	// snapshot Id
															(char*)SE_STRING_CHARS(arguments[5].pvalue),	// run Id
															(char*)SE_STRING_CHARS(arguments[6].pvalue),	// metrics
															(char*)SE_STRING_CHARS(arguments[7].pvalue),	// section Ids
															(char*)SE_STRING_CHARS(arguments[8].pvalue),	// component Ids
															(char*)SE_STRING_CHARS(arguments[9].pvalue),	// timer Ids
															*(SE_INT *)(arguments[10].pvalue),				// period size
															*(SE_INT *)(arguments[11].pvalue),				// period count
															*(long long *)(arguments[12].pvalue),			// period max
															(char*)SE_STRING_CHARS(arguments[13].pvalue),	// agent Ids
															(char*)SE_STRING_CHARS(arguments[14].pvalue),	// iterations
															*(SE_INT *)(arguments[15].pvalue),				// show empty timers
															*(SE_INT *)(arguments[16].pvalue));				// show names
			break;

		case SNP_SEGMENTED_SAMPLES_REPORT__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 14, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateSnapshotNamedSegmentsSamplesReport(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
																(SE_INT *)(arguments[2].pvalue),				// query Id
																(char*)SE_STRING_CHARS(arguments[3].pvalue),	// project Name
																(char*)SE_STRING_CHARS(arguments[4].pvalue),	// snapshot Id
																(char*)SE_STRING_CHARS(arguments[5].pvalue),	// run Id
																(char*)SE_STRING_CHARS(arguments[6].pvalue),	// sampled metric ids
																(char*)SE_STRING_CHARS(arguments[7].pvalue),	// section Ids
																(char*)SE_STRING_CHARS(arguments[8].pvalue),	// component Ids
																(char*)SE_STRING_CHARS(arguments[9].pvalue),	// segment Ids
																(char*)SE_STRING_CHARS(arguments[10].pvalue),	// agent Ids
																(char*)SE_STRING_CHARS(arguments[11].pvalue),	// iterations
																*(SE_INT *)(arguments[12].pvalue),				// show empty timers
																*(SE_INT *)(arguments[13].pvalue));				// show names
			break;

		case SNP_PERIODIC_SAMPLES_REPORT__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 16, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_LONG_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateSnapshotPeriodicSamplesReport(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
															(SE_INT *)(arguments[2].pvalue),				// query Id
															(char*)SE_STRING_CHARS(arguments[3].pvalue),	// project Name
															(char*)SE_STRING_CHARS(arguments[4].pvalue),	// snapshot Id
															(char*)SE_STRING_CHARS(arguments[5].pvalue),	// run Id
															(char*)SE_STRING_CHARS(arguments[6].pvalue),	// sampled-metric Ids
															(char*)SE_STRING_CHARS(arguments[7].pvalue),	// section Ids
															(char*)SE_STRING_CHARS(arguments[8].pvalue),	// component Ids
															*(SE_INT *)(arguments[9].pvalue),				// period size
															*(SE_INT *)(arguments[10].pvalue),				// period count
															*(long long *)(arguments[11].pvalue),			// period max
															(char*)SE_STRING_CHARS(arguments[12].pvalue),	// agent Ids
															(char*)SE_STRING_CHARS(arguments[13].pvalue),	// iterations
															*(SE_INT *)(arguments[14].pvalue),				// show empty timers
															*(SE_INT *)(arguments[15].pvalue));				// show names
			break;

		}
	}
	else if (method >= PRJ__CREATE_COMPONENTS_FOLDER)
	{
		switch (method)
		{
		case PRJ__CREATE_COMPONENTS_FOLDER:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										PARENT_FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										FOLDER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__COMPONENTS_FOLDER_DELETE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENTS_FOLDERS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENTS_FOLDERS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENTS_FOLDER_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					FOLDER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_COMPONENTS_FOLDER_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					FOLDER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_COMPONENTS_FOLDER_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					FOLDER_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_COMPONENTS_FOLDER_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					FOLDER_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_COMPONENTS_FOLDER_FOLDER:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					PARENT_FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_COMPONENTS_FOLDER_FOLDER:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					PARENT_FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__CREATE_WORKFLOW:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										WORKFLOW_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										WORKFLOW_NAME_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_WORKFLOWS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										WORKFLOWS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case PRJ__GET_WORKFLOWS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										WORKFLOWS_COUNT_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
												
			break;

		case PRJ__CREATE_SCENARIO:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SCENARIO_ID_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SCENARIO_NAME_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										SCENARIO_BEHAVIOUR_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_SCENARIOS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SCENARIOS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case PRJ__GET_SCENARIOS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SCENARIOS_COUNT_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
												
			break;

		case PRJ_FLD__CREATE_COMPONENT:
			if (ValidArgs(handle, method, n_argument, arguments, 8, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[7].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[7].pvalue)->size),
										"ZZZZI",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										COMPONENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
										COMPONENT_BEHAVIOUR_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue),
										COMPONENT_HINT_DESC, *(SE_INT *)(arguments[6].pvalue));
			break;

		case PRJ_FLD__GET_COMPONENTS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENTS_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ_FLD__GET_COMPONENTS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENTS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENTS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENTS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case PRJ__DELETE_COMPONENT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENT_TYPE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_TYPE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENT_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_COMPONENT_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										COMPONENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_COMPONENT_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_COMPONENT_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										COMPONENT_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_COMPONENT_BEHAVIOUR:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_BEHAVIOUR_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_COMPONENT_BEHAVIOUR:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										COMPONENT_BEHAVIOUR_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_COMPONENT_BEHAVIOUR_DIGEST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_DIGEST_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENT_TYPES:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_TYPES_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case PRJ__CREATE_TEST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_NAME_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TESTS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TESTS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case PRJ__GET_TESTS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TESTS_COUNT_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case PRJ__DELETE_TEST:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
			rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
									"ZZ",
									PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
									TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										TEST_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										TEST_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__TAKE_TEST_SNAPSHOT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_ENGINE_HOST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					ENGINE_HOST_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_ENGINE_HOST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					ENGINE_HOST_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));	
			break;

		case PRJ__GET_TEST_ENGINE_PORT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					ENGINE_PORT_DESC, (unsigned int*)arguments[4].pvalue,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_ENGINE_PORT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZI",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					ENGINE_PORT_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					LOG_LEVEL_DESC, (unsigned int*)arguments[4].pvalue,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZI",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					LOG_LEVEL_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					WAIT_TIME_DESC, (unsigned int*)arguments[4].pvalue,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZI",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					WAIT_TIME_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_COMPONENT_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					WAIT_TIME_DESC, (unsigned int*)arguments[4].pvalue,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__RUN_TEST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_GUID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_RUNS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					RUNS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_RUNS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					RUNS_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__DELETE_TEST_RUN:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_RUN_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					RUN_NAME_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__SET_TEST_RUN_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
					RUN_NAME_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue));
			break;

		case PRJ__GET_TEST_RUN_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					RUN_DESC_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__SET_TEST_RUN_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
					RUN_DESC_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue));
			break;

		case PRJ__GET_TEST_CHILD_RUNS:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					RUNS_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_CHILD_RUNS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					RUNS_COUNT_DESC, (unsigned int*)arguments[5].pvalue,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_TEST_RESULTS_MODE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					TEST_RESULTS_MODE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_TEST_RESULTS_MODE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
					TEST_RESULTS_MODE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ_FLD__GET_RESULTSDBS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RESULTS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ_FLD__GET_RESULTSDBS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RESULTS_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										FOLDER_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_WORKFLOW_PLACEHOLDER_NAMES:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										PLACEHOLDER_NAMES_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										WORKFLOW_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_COMPONENT_MAPPING:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__MAP_TEST_COMPONENT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_PLACEHOLDER_COMPONENT_MAPPING:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										PLACEHOLDER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__MAP_PLACEHOLDER_COMPONENT:
			if (ValidArgs(handle, method, n_argument, arguments, 7, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[6].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[6].pvalue)->size),
										"ZZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										PLACEHOLDER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue));
			break;

		case PRJ__GET_COMPONENT_FOR_MAPPING:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENT_MAPPING_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COMPONENT_MAPPING_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_COMPONENT_MAPPING_TESTS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_IDS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										COMPONENT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_BEHAVIOUR_MAPPING_WORKFLOW_PLACEHOLDER_NAMES:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					PLACEHOLDER_NAMES_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_BEHAVIOUR_MAPPING:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_PLACEHOLDER_BEHAVIOUR_MAPPING:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										PLACEHOLDER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_BEHAVIOUR_MAPPING_TYPE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_MAPPING_TYPE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_BEHAVIOUR_MAPPING_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_MAPPING_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_BEHAVIOUR_FOR_MAPPING:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										BEHAVIOUR_MAPPING_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_BEHAVIOUR_BEHAVIOUR:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										BEHAVIOUR_BEHAVIOUR_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										BEHAVIOUR_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_SNAPSHOTS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SNAPSHOTS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_TEST_SNAPSHOTS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SNAPSHOTS_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__DELETE_SNAPSHOT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SNAPSHOT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_SNAPSHOT_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										SNAPSHOT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SNAPSHOT_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__SET_SNAPSHOT_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										SNAPSHOT_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;


		case PRJ__GET_SNAPSHOT_ENGINE_HOST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										ENGINE_HOST_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_ENGINE_PORT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										ENGINE_PORT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										LOG_LEVEL_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										WAIT_TIME_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_COMPONENT_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					WAIT_TIME_DESC, (unsigned int*)arguments[4].pvalue,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__RUN_SNAPSHOT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_RUNS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUNS_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_RUNS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUNS_COUNT_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case PRJ__DELETE_SNAPSHOT_RUN:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_RUN_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_NAME_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__SET_SNAPSHOT_RUN_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
										RUN_NAME_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_RUN_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_DESC_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__SET_SNAPSHOT_RUN_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
										RUN_DESC_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_CHILD_RUNS:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUNS_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case PRJ__GET_SNAPSHOT_CHILD_RUNS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUNS_COUNT_DESC, (unsigned int*)arguments[5].pvalue,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;
		}
	}
	else if (method >= SC_WS__CREATE_FOLDER)
	{
		switch (method)
		{
		case SC_WS__CREATE_FOLDER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__DELETE_FOLDER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_FOLDERS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_PROJECT_FOLDERS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
											
			break;

		case SC_WS__GET_PROJECT_FILES:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FILES_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
				break;

		case SC_WS__GET_TASK_FOLDERS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_TASK_FILES:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FILES_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_TASK:
			rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
									TASK_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
									"Z",
									TASK_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_TASK_TEMPLATISED:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEMPLATISED_TASK_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										TASK_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_TASK_APPLICATION:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										TASK_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__DELETE_TASK_FILE:
			rtn = 0;
			break;

		case SC_WS__GET_RUNNINGTEST_FOLDERS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_RUNNINGTEST_FILES:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FILES_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_RESULTS_FOLDERS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FOLDERS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_RESULTS_FILES:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										FILES_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										FOLDER_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__DELETE_RESULTS_FILE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										RESULT_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__GET_FILE_LAST_MODIFIED_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_LONG_T))
				rtn = LongTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										LAST_MODIFIED_DESC, (long long*)arguments[3].pvalue,
										"Z",
										FILE_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__CREATE_PROJECT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__DELETE_PROJECT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC_WS__RENAME_PROJECT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										PROJECT_NEWNAME_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;
		}
	}
	else if (method >= STC_QUERY__CREATE)
	{
		switch (method)
		{
		case STC_QUERY__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = CreateTestControllerQuery(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
												(SE_INT *)(arguments[2].pvalue),
												(char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case STC_QUERY__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyTestControllerQuery(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case STC_QUERY__GET_ROW_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										ROW_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case STC_QUERY__GET_COL_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										COL_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case STC_QUERY__GET_COL_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										COL_NAME_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"I",
										COL_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case STC_QUERY__GET_CELL_AS_STRING:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										STRING_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"II",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case STC_QUERY__GET_CELL_AS_INT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										INT_VALUE_DESC, (unsigned int*)arguments[4].pvalue,
										"II",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case STC_QUERY__GET_CELL_AS_FLOAT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_FLOAT_T))
				rtn = FloatTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										FLOAT_VALUE_DESC, (SE_FLOAT *)(arguments[4].pvalue),
										"II",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case STC_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										STRING_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"IIIZ",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue),
										TOLERATE_INDEX_OUT_OF_BOUNDS_DESC, 0,
										DEFAULT_CELL_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case STC_QUERY__GET_CELL_AS_INT_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										INT_VALUE_DESC, (unsigned int*)arguments[5].pvalue,
										"III",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue),
										DEFAULT_CELL_VALUE_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case STC_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_FLOAT_T, SE_FLOAT_T))
				rtn = FloatTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										FLOAT_VALUE_DESC, (SE_FLOAT *)(arguments[5].pvalue),
										"IIF",
										ROW_DESC, *(SE_INT *)(arguments[2].pvalue),
										COL_DESC, *(SE_INT *)(arguments[3].pvalue),
										DEFAULT_CELL_VALUE_DESC, *(SE_FLOAT *)(arguments[4].pvalue));
			break;

		case STC_QUERY__GET_SERIALISED_RESULTSET_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										SERIALISED_QUERY_RESULTSET_SIZE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case STC_QUERY__GET_SERIALISED_RESULTSET:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										SERIALISED_QUERY_RESULTSET_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC_QUERY__GET_JSON_RESULTSET_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_SIZE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case STC_QUERY__GET_JSON_RESULTSET:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC_QUERY__GET_JSON_GRID_RESULTSET_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_SIZE_DESC, (unsigned int *)(arguments[5].pvalue),
										"III",
										INCLUDE_TITLES_DESC, *(SE_INT *)(arguments[2].pvalue),
										INCLUDE_TYPES_DESC, *(SE_INT *)(arguments[3].pvalue),
										INCLUDE_DATA_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case STC_QUERY__GET_JSON_GRID_RESULTSET:
			if (ValidArgs(handle, method, n_argument, arguments, 6, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, QUERY, *(SE_INT *)(arguments[1].pvalue), method,
										JSON_QUERY_RESULTSET_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[5].pvalue)->size),
										"III",
										INCLUDE_TITLES_DESC, *(SE_INT *)(arguments[2].pvalue),
										INCLUDE_TYPES_DESC, *(SE_INT *)(arguments[3].pvalue),
										INCLUDE_DATA_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;


		case STC_STPPDB__UPDATE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										SQL_STATEMENT_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;
		}
	}
	else if (method >= CMP__SET_DRIVING_PERIOD)
	{
		switch (method)
		{
		case CMP__SET_DRIVING_PERIOD:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										DRIVING_PERIOD_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__SET_DRIVING_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										DRIVING_CONCURRENCY_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__SET_SIMULATED_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										SIMULATED_WAIT_TIME_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__SET_CONCURRENCY_RAMP_PERIOD:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										USERRAMP_PERIOD_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__SET_CONCURRENCY_RAMP_MULTIPLIER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_FLOAT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"F",
										AUTORAMP_MULTIPLER_DESC, *(SE_FLOAT *)(arguments[2].pvalue));
			break;

		case CMP__SET_SCRIPT_WAIT_MULTIPLIER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_FLOAT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"F",
										SCRIPT_WAIT_MULTIPLIER_DESC, *(SE_FLOAT *)(arguments[2].pvalue));
			break;

		case CMP__SET_DRIVE_BY_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										DRIVING_MODE_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__SET_AUTO_RAMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										AUTORAMP_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__START_SEGMENT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(	handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										SEGMENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__FINISH_SEGMENT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										SEGMENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__GET_DRIVING_PERIOD:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										DRIVING_PERIOD_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_DRIVING_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										DRIVING_CONCURRENCY_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_SIMULATED_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										SIMULATED_WAIT_TIME_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_CONCURRENCY_RAMP_PERIOD:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										USERRAMP_PERIOD_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_CONCURRENCY_RAMP_MULTIPLIER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_FLOAT_T))
				rtn = FloatTransaction( *prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										AUTORAMP_MULTIPLER_DESC, (SE_FLOAT *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_SCRIPT_WAIT_MULTIPLIER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_FLOAT_T))
				rtn = FloatTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										SCRIPT_WAIT_MULTIPLIER_DESC, (SE_FLOAT *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_DRIVE_BY_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										DRIVING_MODE_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_AUTO_RAMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										AUTORAMP_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_INITIALISE_SUCCESS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										INITIALISE_SUCCESS_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_FINALISE_SUCCESS_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										FINALISE_SUCCESS_COUNT_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_CONNECTOR:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case CMP__CONFIG_TASKEDIT_SET_VARIANTS:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										"ParameterName", (char*)SE_STRING_CHARS(arguments[2].pvalue),
										"VariantsList", (char*)SE_STRING_CHARS(arguments[3].pvalue),
										"ListSeparator", (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case CMP__CONFIGURE_POPULATION_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										POPULATION_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__CONFIGURE_POPULATION_EXTRA:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										ADDITIONAL_USERS_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__CONFIGURE_DRIVE_BY_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										NULL);
			break;

		case CMP__CONFIGURE_DRIVE_BY_THROUGHPUT:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										NULL);
			break;

		case CMP__CONFIGURE_SIMULATED_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										SIMULATED_WAIT_TIME_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__CONFIGURE_USER_RAMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										USERRAMP_PERIOD_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__CONFIGURE_AUTO_RAMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_FLOAT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										AUTORAMP_MULTIPLER_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__CONFIGURE_TASK_SEQ_PICKER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										TASK_SEQPICK_STARTINDEX_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case CMP__CONFIG_GET_POPULATION_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										POPULATION_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__CONFIG_GET_POPULATION_EXTRA:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										ADDITIONAL_USERS_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__CONFIG_GET_SIMULATED_WAIT_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										SIMULATED_WAIT_TIME_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__CONFIG_GET_IS_AUTO_RAMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										AUTORAMP_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__CONFIG_GET_USER_RAMP_WAIT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										USERRAMP_PERIOD_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										AUTORAMP_MULTIPLER_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__CONFIG_GET_TASK_SEQ_PICKER:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										TASK_SEQPICK_STARTINDEX_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case CMP__GET_LATEST_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										CONCURRENCY_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__GET_LATEST_ITERATIONS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										ITERATIONS_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__GET_LATEST_RESPONSE_TIMESTAMP:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_LONG_T))
				rtn = LongTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										TIMESTAMP_DESC, (long long*)arguments[3].pvalue,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;


		case CMP__GET_LATEST_RESPONSE_TIME:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										RESPONSE_TIME_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__GET_LATEST_RESPONSE_WAIT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										WAIT_TIME_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__GET_LATEST_RESPONSE_FAILS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										API_FAILS_COUNT_DESC, (unsigned int*)arguments[3].pvalue,
										"Z",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case CMP__TAKE_MEASUREMENT:
			if (ValidArgs(handle, method, n_argument, arguments, 9, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_FLOAT_T))
				rtn = FloatTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										FLOAT_VALUE_DESC, (SE_FLOAT *)(arguments[8].pvalue),
										"ZZZZII",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										METRIC_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										AGGREGATION_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
										WINDOW_TYPE_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue),
										WINDOW_SIZE_DESC, *(SE_INT *)(arguments[6].pvalue),
										ENFORCE_FULL_WINDOW_DESC, *(SE_INT *)(arguments[7].pvalue));
			break;

		case CMP__AWAIT_MEASUREMENT:
			if (ValidArgs(handle, method, n_argument, arguments, 11, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_FLOAT_T, SE_INT_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_COMPONENT, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZZIIFII",
										TIMER_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										METRIC_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										AGGREGATION_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue),
										WINDOW_TYPE_DESC, (char*)SE_STRING_CHARS(arguments[5].pvalue),
										WINDOW_SIZE_DESC, *(SE_INT *)(arguments[6].pvalue),
										ENFORCE_FULL_WINDOW_DESC, *(SE_INT *)(arguments[7].pvalue),
										THRESHOLD_DESC, *(SE_FLOAT *)(arguments[8].pvalue),
										IS_UPPER_DESC, *(SE_INT *)(arguments[9].pvalue),
										TIMEOUT_DESC, *(SE_INT *)(arguments[10].pvalue));
			break;
		}
	}
	else if (method >= STC__SET_LOG_LEVEL)
	{
		switch (method)
		{
		case STC__SET_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										LOG_LEVEL_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__GET_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										LOG_LEVEL_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case STC__DESTROY:
		case STC__ABORT:
		case STC__DISCONNECT:
		case STC__STOP_AND_DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyTestController(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue), method);
			break;

		case STC__LOG:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZI",
										LOG_MSG_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										LOG_TYPE_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case STC__SET_ENGINE_DISTRIBUTION:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										ENGINE_DISTRIBUTION_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__CONFIGURE_FROM_PTD:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = TestControllerConfigureFromPTD(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__CONFIGURE_FROM_STPPDB:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue),
										*(SE_INT *)(arguments[2].pvalue) ? STC__CONFIGURE_FROM_STPPDB_READONLY : STC__CONFIGURE_FROM_STPPDB,
										"Z",
										RESULT_PATH_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case STC__CONFIGURE_FROM_TASK:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = TestControllerConfigureFromTask(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__CONFIGURE_ADD_TASK:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = TestControllerConfigureAddTestComponent(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
																(char*)SE_STRING_CHARS(arguments[3].pvalue),
																(char*)SE_STRING_CHARS(arguments[4].pvalue),
																(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__GET_TESTCOMPONENT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = TestControllerGetTestComponent(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(char*)SE_STRING_CHARS(arguments[3].pvalue),
														(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__SET_INITIALISATION_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										INITIALISATION_CONCURRENCY_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__SET_FINALISATION_CONCURRENCY:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										FINALISATION_CONCURRENCY_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__GET_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__SET_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										TEST_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__GET_TEST_DEFINITION:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_DEFINITION_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__SET_TEST_DEFINITION:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										TEST_DEFINITION_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__SET_RESULTS_DATABASE_PATH:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										RESULT_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__GET_RESULTS_DATABASE_PATH:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RESULT_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__SET_RESULTS_DATABASE_SNAPSHOT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case STC__SET_RESULTS_DATABASE_TEST:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
					"ZZ",
					PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
					TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case STC__GET_RESULTS_DATABASE_PROJECT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__GET_RESULTS_DATABASE_ID:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__GET_RESULTS_DATABASE_TEST:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TEST_ID_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__SET_PROJECT_INFO:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZZ",
										PROJECT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										RESULTS_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;


		case STC__SET_ENGINE_INSTANCE_HOST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZI",
										ENGINE_CONTROLLER_HOST_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										ENGINE_PROTOCOL_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										ENGINE_PORT_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;

		case STC__ADD_ENGINE_MACHINE_HOST:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZI",
										ENGINE_AGENT_HOST_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										ENGINE_PROTOCOL_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue),
										ENGINE_PORT_DESC, *(SE_INT *)(arguments[4].pvalue));
			break;
		
		case STC__SET_ENGINE_MULTIPROCESS:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"I",
										ENGINE_MULTPROCESS_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__GET_TESTCOMPONENT_NAMES:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										TESTCOMPONENT_NAMES_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__GET_RUNGUID:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_GUID_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__SET_RUNGUID:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										RUN_GUID_DESC, (char *)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__GET_PARENT_RUNGUID:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										PARENT_RUN_GUID_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case STC__SET_PARENT_RUNGUID:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										PARENT_RUN_GUID_DESC, (char *)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__START_TEST:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
			{
				EnterCriticalSection(&testStartSerialiser);
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										NULL);
				LeaveCriticalSection(&testStartSerialiser);
			}
			break;

		case STC__STOP_TEST:
		case STC__WAIT_INITIALISATION:
		case STC__WAIT_FINALISATION:
		case STC__RUN_CONTROLSEQUENCE:
		case STC__CLEAR_ENGINE_MACHINE_HOSTS:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										NULL);
			break;

		case STC__START_SEGMENT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										SEGMENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__FINISH_SEGMENT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										SEGMENT_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case STC__WAIT_STOP_REQUESTED:
		case STC__WAIT_STOP_COMPLETED:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(*prepareClient(	handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TEST_CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
														"I",
														TIMEOUT_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case STC__START_PERFMON_TESTCONTROLLER:
			if (ValidArgs(handle, method, n_argument, arguments, 13, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_BYTE_T, SE_BYTE_T, SE_STRING_T, SE_STRING_T))
				rtn = startDataCollector(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
											(SE_INT *)(arguments[2].pvalue),
											(char*)SE_STRING_CHARS(arguments[3].pvalue),
											(char*)SE_STRING_CHARS(arguments[4].pvalue),
											(char*)SE_STRING_CHARS(arguments[5].pvalue),
											(char*)SE_STRING_CHARS(arguments[6].pvalue),
											*(SE_INT *)(arguments[7].pvalue),
											*(SE_INT *)(arguments[8].pvalue),
											*(char*)arguments[9].pvalue ? 1 : 0,
											*(char*)arguments[10].pvalue ? 1 : 0,
											(char*)SE_STRING_CHARS(arguments[11].pvalue),
											(char*)SE_STRING_CHARS(arguments[12].pvalue));
			break;

		case STC_TELEGRAF_WRITER__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = CreateTelegrafWriter(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
											(SE_INT *)(arguments[2].pvalue),
											(char*)SE_STRING_CHARS(arguments[3].pvalue),
											*(SE_INT *)(arguments[4].pvalue));
			break;

		case STC_TELEGRAF_WRITER__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyTelegrafWriter(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case STC_TELEGRAF_WRITER__EXCLUDE_CMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = ExcludeComponentFromTelegrafWriter(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue), *(SE_INT *)(arguments[2].pvalue), TRUE);
			break;

		case STC_TELEGRAF_WRITER__INCLUDE_CMP:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = ExcludeComponentFromTelegrafWriter(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue), *(SE_INT *)(arguments[2].pvalue), FALSE);
			break;

		case STC_TELEGRAF_WRITER__ON:
		case STC_TELEGRAF_WRITER__OFF:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TELEGRAF_WRITER, *(SE_INT *)(arguments[1].pvalue), method, NULL);
			break;

		case STC_TELEGRAF_WRITER__SET_TAG:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TELEGRAF_WRITER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZZ",
										TAG_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										TAG_VALUE_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case STC_TELEGRAF_WRITER__INCLUDE_TAG:
		case STC_TELEGRAF_WRITER__EXCLUDE_TAG:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, TELEGRAF_WRITER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										TAG_NAME_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;
		}
	}
	else
	{
		switch (method)
		{
		case SE_CLIENT__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 1, SE_OPAQUE_T))
			{
				ScapaAPIClient* client = (*(ScapaAPIClient**)arguments[0].pvalue = (ScapaAPIClient*)malloc(sizeof(ScapaAPIClient)));

				SE_Identifier(handle, &client->user);
				client->logLevel = LOG_WARNING;
				client->logToCBE = TRUE;
				client->logToFile = FALSE;
				client->dedicatedLogFile = FALSE;
				client->showUserId = FALSE;
				client->showClient = FALSE;
				client->logArgMaxLen = DEFAULT_LOGGER_MAX_ARG_LEN;

				SE_TraceHost(handle);
				
				logger->Log(*prepareClient(handle, &client), LOG_INFO, 0, 0, &errId, &errMsgLen, GetMethodName(method), SUCCESS_DESC);
				rtn = SUCCESS;
			}
			break;

		case SE_CLIENT__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 1, SE_OPAQUE_T))
			{
				ScapaAPIClient* client = *prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue);

				logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, GetMethodName(method), SUCCESS_DESC);

				free(client);

				rtn = SUCCESS;
			}
			break;

		case SE_CLIENT__LOGGING:
			if (ValidArgs(handle, method, n_argument, arguments, 7, SE_OPAQUE_T, SE_INT_T, SE_BYTE_T, SE_BYTE_T, SE_BYTE_T, SE_BYTE_T, SE_BYTE_T))
			{
				ScapaAPIClient* client = *prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue);

				logger->Log(client, LOG_INFO, 0, 0, &errId, &errMsgLen, GetMethodName(method), "LogLevel:[%d], LogToCBE:[%s], LogToFile:[%s], DedicatedLogFile:[%s], LogUserId:[%s], LogClient:[%s] - %s",
							(client->logLevel = *((unsigned int*)arguments[1].pvalue)),
							(client->logToCBE = *(char*)arguments[2].pvalue) ? "true" : "false",
							(client->logToFile = *(char*)arguments[3].pvalue) ? "true" : "false",
							(client->dedicatedLogFile = *(char*)arguments[4].pvalue) ? "true" : "false",
							(client->showUserId = *(char*)arguments[5].pvalue) ? "true" : "false",
							(client->showClient = *(char*)arguments[6].pvalue) ? "true" : "false",
							SUCCESS_DESC);

				rtn = SUCCESS;
			}
			break;

		case SCAPAAPI__SET_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_INT_T))
				rtn = SetLogLevel(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), *(SE_INT *)(arguments[1].pvalue));
			break;

		case SCAPAAPI__SET_CONNECT_BACK_PORT:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_INT_T))
				rtn = SetConnectBackPort(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), *(SE_INT *)(arguments[1].pvalue));
			break;

		case SCAPAAPI__GET_ERROR_MESSAGE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
				rtn = GetErrorMessageImpl(	"GetErrorMessage", *(SE_INT *)(arguments[1].pvalue),
											(char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size));
			break;

		case SCAPAAPI__GET_ERRTYPE_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
				rtn = GetErrTypeNameImpl(	"GetErrTypeName", *(SE_INT *)(arguments[1].pvalue),
											(char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size));
			break;

		case SCAPAAPI__GET_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_INT_T))
				rtn = GetLogLevel(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), (unsigned int*)(arguments[1].pvalue));
			break;

		case SCAPAAPI__LOG:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = LogMessage(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), (char*)SE_STRING_CHARS(arguments[1].pvalue), *(SE_INT *)(arguments[2].pvalue));
			break;

		case SCAPAAPI__SET_LOG_ARG_MAX_LEN:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_INT_T))
				rtn = SetLogArgMaxLen(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), *(SE_INT *)(arguments[1].pvalue));
			break;

		case SCAPAAPI__GET_LOG_ARG_MAX_LEN:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_INT_T))
				rtn = GetLogArgMaxLen(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), (unsigned int*)(arguments[1].pvalue));
			break;

		case SCAPAAPI__SLEEP:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_INT_T))
				rtn = Sleep(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), *(SE_INT *)(arguments[1].pvalue));
			break;

		case SCAPAAPI__INT_TO_STRING:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
			{
				char buf[16];
				size_t required = 0;

				sprintf(buf, "%d\0", *(SE_INT *)(arguments[1].pvalue));
				required = strlen(buf) + 1;
				argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size);

				if (required <= capacity)
				{
					memcpy((char*)SE_STRING_CHARS(arguments[2].pvalue), buf, required);
					rtn = SUCCESS;
				}
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_CAPACITY, &errId, &errMsgLen, GetMethodName(method), "Failed to convert integer value (%d) to string - String capacity requirement is %d characters (including terminating null character) which exceeds the stated, supplied capacity of %d characters.", *(SE_INT *)(arguments[1].pvalue), required, capacity);
			}
			break;

		case SCAPAAPI__STRING_TO_INT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
			{
				if (sscanf((char*)SE_STRING_CHARS(arguments[1].pvalue), "%d", (SE_INT *)(arguments[2].pvalue)) == 1)
					rtn = SUCCESS;
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, GetMethodName(method), "Failed to convert string value '%s' to integer.", (char*)SE_STRING_CHARS(arguments[1].pvalue));
			}
			break;

		case SCAPAAPI__LONG_TO_STRING:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_LONG_T, SE_STRING_T))
			{
				char buf[32];
				size_t required = 0;

				sprintf(buf, "%lld\0", *(long long *)(arguments[1].pvalue));
				required = strlen(buf) + 1;
				argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size);

				if (required <= capacity)
				{
					memcpy((char*)SE_STRING_CHARS(arguments[2].pvalue), buf, required);
					rtn = SUCCESS;
				}
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_CAPACITY, &errId, &errMsgLen, GetMethodName(method), "Failed to convert long value (%ld) to string - String capacity requirement is %d characters (including terminating null character) which exceeds the stated, supplied capacity of %d characters.", *(long long *)(arguments[1].pvalue), required, capacity);
			}
			break;

		case SCAPAAPI__STRING_TO_LONG:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_STRING_T, SE_LONG_T))
			{
				if (sscanf((char*)SE_STRING_CHARS(arguments[1].pvalue), "%lld", (SE_LONG *)(arguments[2].pvalue)) == 1)
					rtn = SUCCESS;
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, GetMethodName(method), "Failed to convert string value '%s' to long.", (char*)SE_STRING_CHARS(arguments[1].pvalue));
			}
			break;

		case SCAPAAPI__FLOAT_TO_STRING:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_FLOAT_T, SE_STRING_T))
			{
				char buf[48];
				size_t required = 0;

				sprintf(buf, "%f\0", *(float *)(arguments[1].pvalue));
				required = strlen(buf) + 1;
				argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size);

				if (required <= capacity)
				{
					memcpy((char*)SE_STRING_CHARS(arguments[2].pvalue), buf, required);
					rtn = SUCCESS;
				}
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_CAPACITY, &errId, &errMsgLen, GetMethodName(method), "Failed to convert float value (%f) to string - String capacity requirement is %d characters (including terminating null character) which exceeds the stated, supplied capacity of %d characters.", *(SE_FLOAT *)(arguments[1].pvalue), required, capacity);
			}
			break;

		case SCAPAAPI__STRING_TO_FLOAT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_STRING_T, SE_FLOAT_T))
			{
				if (sscanf((char*)SE_STRING_CHARS(arguments[1].pvalue), "%f", (float *)(arguments[2].pvalue)) == 1)
					rtn = SUCCESS;
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, GetMethodName(method), "Failed to convert string value '%s' to float.", (char*)SE_STRING_CHARS(arguments[1].pvalue));
			}
			break;

		case SCAPAAPI__DOUBLE_TO_STRING:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_DOUBLE_T, SE_STRING_T))
			{
				char buf[64];
				size_t required = 0;

				sprintf(buf, "%lf\0", *(double *)(arguments[1].pvalue));
				required = strlen(buf) + 1;
				argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size);

				if (required <= capacity)
				{
					memcpy((char*)SE_STRING_CHARS(arguments[2].pvalue), buf, required);
					rtn = SUCCESS;
				}
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_CAPACITY, &errId, &errMsgLen, GetMethodName(method), "Failed to convert double value (%lf) to string - String capacity requirement is %d characters (including terminating null character) which exceeds the stated, supplied capacity of %d characters.", *(SE_DOUBLE *)(arguments[1].pvalue), required, capacity);
			}
			break;

		case SCAPAAPI__STRING_TO_DOUBLE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_STRING_T, SE_DOUBLE_T))
			{
				if (sscanf((char*)SE_STRING_CHARS(arguments[1].pvalue), "%lf", (double *)(arguments[2].pvalue)) == 1)
					rtn = SUCCESS;
				else
					rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_USEAGE, &errId, &errMsgLen, GetMethodName(method), "Failed to convert string value '%s' to double.", (char*)SE_STRING_CHARS(arguments[1].pvalue));
			}
			break;

		case SCAPAAPI__FILE_DUMP:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = dumpToFile(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL,
									(char*)SE_STRING_CHARS(arguments[1].pvalue),
									(char*)SE_STRING_CHARS(arguments[2].pvalue),
									*(SE_INT *)(arguments[3].pvalue) != 0);
			break;

		case PDH__BROWSE:	// Not complete !
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_STRING_T))
				rtn = browsePdhCounters(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL,
										(char*)SE_STRING_CHARS(arguments[1].pvalue));
			break;

		case PDH_QUERY__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = CreatePdhQuery(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL,
										(SE_INT *)(arguments[1].pvalue),				// query Id
										(char*)SE_STRING_CHARS(arguments[2].pvalue),	// host
										(char*)SE_STRING_CHARS(arguments[3].pvalue));	// counters

			break;

		case PDH_QUERY__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyPdhQuery(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case PDH_QUERY__SAMPLE:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = SamplePdhQuery(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		/*
		case DATABASE_CONNECTION__STC_AUTO_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = logger->Log(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), LOG_ERROR, 0, ERRTYPE_VERSION, &errId, &errMsgLen, GetMethodName(method), "Function is invalid at runtime - it should've been replaced at compile time.");
			break;
		*/

		case DATABASE_CONNECTION__STC_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = CreateTestControllerDatabaseConnection(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue),
																(SE_INT *)(arguments[2].pvalue));
			break;

		case DATABASE_CONNECTION__SC_STPPDB_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = CreateStppdbFileDatabaseConnection(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue),
															(SE_INT *)(arguments[2].pvalue),
															(char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case DATABASE_CONNECTION__SC_SNP_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = CreateProjectSnapshotDatabaseConnection(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue),
																(SE_INT *)(arguments[2].pvalue),
																(char*)SE_STRING_CHARS(arguments[3].pvalue),
																(char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case DATABASE_CONNECTION__SC_TDB_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = CreateProjectTestDatabaseConnection(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue),
															(SE_INT *)(arguments[2].pvalue),
															(char*)SE_STRING_CHARS(arguments[3].pvalue),
															(char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case DATABASE_CONNECTION__SC_RDB_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = CreateProjectResultsDatabaseConnection(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue),
																(SE_INT *)(arguments[2].pvalue),
																(char*)SE_STRING_CHARS(arguments[3].pvalue),
																(char*)SE_STRING_CHARS(arguments[4].pvalue));
			break;

		case DATABASE_CONNECTION__SC_PRJ_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = CreateProjectDatabaseConnection(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue),
														(SE_INT *)(arguments[2].pvalue),
														(char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case DATABASE_CONNECTION__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyDatabaseConnection(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case DATABASE_CONNECTION__UPDATE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = UpdateDatabase(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
										(char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case DATABASE_CONNECTION__STPPDB_SEGMENTED_TIMINGS_QUERY_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 13, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateStppdbSegmentedTimingsQuery(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(SE_INT *)(arguments[2].pvalue),				// query Id
														(char*)SE_STRING_CHARS(arguments[3].pvalue),	// RunGuid
														(char*)SE_STRING_CHARS(arguments[4].pvalue),	// metrics
														(char*)SE_STRING_CHARS(arguments[5].pvalue),	// section Ids
														(char*)SE_STRING_CHARS(arguments[6].pvalue),	// component Ids
														(char*)SE_STRING_CHARS(arguments[7].pvalue),	// timer Ids
														(char*)SE_STRING_CHARS(arguments[8].pvalue),	// segment Ids
														(char*)SE_STRING_CHARS(arguments[9].pvalue),	// agent Ids
														(char*)SE_STRING_CHARS(arguments[10].pvalue),	// iterations
														*(SE_INT *)(arguments[11].pvalue),				// show empty timers
														*(SE_INT *)(arguments[12].pvalue));				// show names
			break;

		case DATABASE_CONNECTION__STPPDB_PERIODIC_TIMINGS_QUERY_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 15, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_LONG_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateStppdbPeriodicTimingsQuery(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(SE_INT *)(arguments[2].pvalue),				// query Id
														(char*)SE_STRING_CHARS(arguments[3].pvalue),	// RunGuid
														(char*)SE_STRING_CHARS(arguments[4].pvalue),	// metrics
														(char*)SE_STRING_CHARS(arguments[5].pvalue),	// section Ids
														(char*)SE_STRING_CHARS(arguments[6].pvalue),	// component Ids
														(char*)SE_STRING_CHARS(arguments[7].pvalue),	// timer Ids
														*(SE_INT *)(arguments[8].pvalue),				// period size
														*(SE_INT *)(arguments[9].pvalue),				// period count
														*(long long *)(arguments[10].pvalue),			// period max
														(char*)SE_STRING_CHARS(arguments[11].pvalue),	// agent Ids
														(char*)SE_STRING_CHARS(arguments[12].pvalue),	// iterations
														*(SE_INT *)(arguments[13].pvalue),				// show empty timers
														*(SE_INT *)(arguments[14].pvalue));				// show names
			break;

		case DATABASE_CONNECTION__STPPDB_SEGMENTED_SAMPLES_QUERY_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 12, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateStppdbSegmentedSamplesQuery(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(SE_INT *)(arguments[2].pvalue),				// query Id
														(char*)SE_STRING_CHARS(arguments[3].pvalue),	// RunGuid
														(char*)SE_STRING_CHARS(arguments[4].pvalue),	// sampled-metric Ids
														(char*)SE_STRING_CHARS(arguments[5].pvalue),	// section Ids
														(char*)SE_STRING_CHARS(arguments[6].pvalue),	// component Ids
														(char*)SE_STRING_CHARS(arguments[7].pvalue),	// segment Ids
														(char*)SE_STRING_CHARS(arguments[8].pvalue),	// agent Ids
														(char*)SE_STRING_CHARS(arguments[9].pvalue),	// iterations
														*(SE_INT *)(arguments[10].pvalue),				// show empty timers
														*(SE_INT *)(arguments[11].pvalue));				// show names
			break;

		case DATABASE_CONNECTION__STPPDB_PERIODIC_SAMPLES_QUERY_CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 14, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_LONG_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T))
				rtn = CreateStppdbPeriodicSamplesQuery(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(SE_INT *)(arguments[2].pvalue),				// query Id
														(char*)SE_STRING_CHARS(arguments[3].pvalue),	// RunGuid
														(char*)SE_STRING_CHARS(arguments[4].pvalue),	// sampled-metric Ids
														(char*)SE_STRING_CHARS(arguments[5].pvalue),	// section Ids
														(char*)SE_STRING_CHARS(arguments[6].pvalue),	// component Ids
														*(SE_INT *)(arguments[7].pvalue),				// period size
														*(SE_INT *)(arguments[8].pvalue),				// period count
														*(long long *)(arguments[9].pvalue),			// period max
														(char*)SE_STRING_CHARS(arguments[10].pvalue),	// agent Ids
														(char*)SE_STRING_CHARS(arguments[11].pvalue),	// iterations
														*(SE_INT *)(arguments[12].pvalue),				// show empty timers
														*(SE_INT *)(arguments[13].pvalue));				// show names
			break;

		case DATABASE_QUERY_RESULT__CREATE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = CreateDatabaseQueryResult(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
												(SE_INT *)(arguments[2].pvalue),				// query id
												(char*)SE_STRING_CHARS(arguments[3].pvalue),	// sql
												*(SE_INT *)(arguments[4].pvalue) == 0);			// update
			break;

		case DATABASE_QUERY_RESULT__REFRESH:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = RefreshDatabaseQueryResult(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case DATABASE_QUERY_RESULT__DESTROY:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DestroyDatabaseQueryResult(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue));
			break;

		case DATABASE_QUERY_RESULT__GET_ROW_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = GetDatabaseQueryResultRowCount(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(unsigned int *)(arguments[2].pvalue));
			break;

		case DATABASE_QUERY_RESULT__GET_COLUMN_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = GetDatabaseQueryResultColumnCount(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(unsigned int *)(arguments[2].pvalue));
			break;

		case DATABASE_QUERY_RESULT__GET_COLUMN_NAME:

			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_STRING_T))
				rtn = GetDatabaseQueryResultColumnName(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														*(SE_INT *)(arguments[2].pvalue),
														(char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size));
			break;

		case DATABASE_QUERY_RESULT__GET_CELL_VALUE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = GetDatabaseQueryResultCellValue(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														*(SE_INT *)(arguments[2].pvalue),
														*(SE_INT *)(arguments[3].pvalue),
														(char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size));
			break;

		case DATABASE_QUERY_RESULT__GET_CELL_VALUE_WITH_DEFAULT:
			if (ValidArgs(handle, method, n_argument, arguments, 7, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_INT_T, SE_INT_T, SE_STRING_T, SE_STRING_T))
				rtn = GetDatabaseQueryResultCellValueWithDefault(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
																	*(SE_INT *)(arguments[2].pvalue),
																	*(SE_INT *)(arguments[3].pvalue),
																	*(SE_INT *)(arguments[4].pvalue),
																	(char*)SE_STRING_CHARS(arguments[5].pvalue),
																	(char*)SE_STRING_CHARS(arguments[6].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[6].pvalue)->size));

			break;

		case DATABASE_QUERY_RESULT__GET_FORMATTED:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = GetDatabaseQueryResultFormatted(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
														(char*)SE_STRING_CHARS(arguments[2].pvalue),
														(char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size));
			break;

		case DATABASE_QUERY_RESULT__GET_FORMATTED_SIZE:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = GetDatabaseQueryResultFormattedSize(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
															(char*)SE_STRING_CHARS(arguments[2].pvalue),
															(unsigned int *)(arguments[3].pvalue));
			break;

		case DATABASE_QUERY_RESULT__GET_UPDATE_COUNT:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = GetDatabaseQueryResultUpdateCount(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
				(unsigned int *)(arguments[2].pvalue));
			break;

		case SC__AUTO_CONNECT:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = ConnectController(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, method,
										LOCALHOST,
										CONTROLLER_DEFAULT_PORT,
										(SE_INT *)(arguments[1].pvalue));
			break;

		case SC__CONNECT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = ConnectController(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, method,
										(char*)SE_STRING_CHARS(arguments[2].pvalue),
										*(SE_INT *)(arguments[3].pvalue),
										(SE_INT *)(arguments[1].pvalue));
			break;

		case SC__DISCONNECT:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = DisconnectController(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, *(SE_INT *)(arguments[1].pvalue));
			break;

		case SC__PING:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method, NULL);
			break;

		case SC__GET_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										LOG_LEVEL_DESC, (unsigned int *)(arguments[2].pvalue),
										NULL);
			break;

		case SC__SET_LOG_LEVEL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
									"I",
									LOG_LEVEL_DESC, *(SE_INT *)(arguments[2].pvalue));
			break;

		case SC__GET_WORKSPACE:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										WORKSPACE_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case SC__SYNCH_EXEC_COMMAND:
			if (ValidArgs(handle, method, n_argument, arguments, 7, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T, SE_INT_T, SE_STRING_T))
				rtn = ControllerSynchExecCommand(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue),
													(char*)SE_STRING_CHARS(arguments[2].pvalue),
													(char*)SE_STRING_CHARS(arguments[3].pvalue),
													*(SE_INT *)(arguments[4].pvalue),
													(SE_INT *)(arguments[5].pvalue),
													(char*)SE_STRING_CHARS(arguments[6].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[6].pvalue)->size));
			break;

		case SC__RUN_SNAPSHOT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										SNAPSHOT_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC__LOG:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_INT_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"ZI",
										LOG_MSG_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										LOG_TYPE_DESC, *(SE_INT *)(arguments[3].pvalue));
			break;

		case SC__RUN_RESULTSDB_SNAPSHOT:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										RUN_ID_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										RESULTS_PATH_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										SNAPSHOT_ID_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case SC__UNLOCK_LOCAL:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = VoidTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										"Z",
										SECRET_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC__LOCK_LOCAL:
			if (ValidArgs(handle, method, n_argument, arguments, 2, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = VoidTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method, "");
			break;

		case SC__CREATE_TESTCONTROLLER:
		case SC__CREATE_TESTCONTROLLER_INPROC:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_OPAQUE_T))
				rtn = CreateTestController(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue), method,
											0,	// port number (not needed, so zero)
											(SE_INT *)(arguments[2].pvalue));
			break;

		case SC__CONNECT_TESTCONTROLLER_USING_PORT:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_INT_T, SE_OPAQUE_T))
				rtn = CreateTestController(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, *(SE_INT *)(arguments[1].pvalue), method,
											*(SE_INT *)(arguments[2].pvalue),	// port number
											(SE_INT *)(arguments[3].pvalue));
			break;

		case SC__GET_CONNECTORS:
			if (ValidArgs(handle, method, n_argument, arguments, 3, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										CONNECTORS_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[2].pvalue)->size),
										NULL);
			break;

		case SC__GET_COLLATORS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										COLLATORS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC__GET_MEDIATORS:
			if (ValidArgs(handle, method, n_argument, arguments, 4, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATORS_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[3].pvalue)->size),
										"Z",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue));
			break;

		case SC__GET_MEDIATOR_NAME:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATOR_NAME_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case SC__GET_MEDIATOR_DESCRIPTION:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_STRING_T))
				rtn = StringTransaction(*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATOR_DESC_DESC, (char*)SE_STRING_CHARS(arguments[4].pvalue), argCapacity(&capacity, ((SE_STRING *)arguments[4].pvalue)->size),
										"ZZ",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;
		
		case SC__GET_MEDIATOR_IS_COLLATOR:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATOR_IS_COLLATOR_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case SC__GET_MEDIATOR_IS_STOPPABLE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATOR_IS_STOPPABLE_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;

		case SC__GET_MEDIATOR_IS_TIMEABLE:
			if (ValidArgs(handle, method, n_argument, arguments, 5, SE_OPAQUE_T, SE_OPAQUE_T, SE_STRING_T, SE_STRING_T, SE_INT_T))
				rtn = IntTransaction(	*prepareClient(handle, (ScapaAPIClient**)arguments[0].pvalue), &errId, &errMsgLen, NULL, CONTROLLER, *(SE_INT *)(arguments[1].pvalue), method,
										MEDIATOR_IS_TIMEABLE_DESC, (unsigned int*)arguments[4].pvalue,
										"ZZ",
										CONNECTOR_DESC, (char*)SE_STRING_CHARS(arguments[2].pvalue),
										MEDIATOR_DESC, (char*)SE_STRING_CHARS(arguments[3].pvalue));
			break;
		}
	}

	return rtn;
}

ScapaAPIClient** prepareClient(SE_HANDLE *handle, ScapaAPIClient **client)
{
	(*client)->scapaEngineHandle = handle;
	return client;
}

unsigned int* argCapacity(unsigned int* capacity, int argDataSize)
{
	*capacity = argDataSize < 2 ? 0 : (argDataSize - 2);
	return capacity;
}

BOOL ValidArgs(SE_HANDLE *handle, short method, SE_INT n_argument, SE_REFER *arguments, SE_INT validNarg, ...)
{
	BOOL argsValid = n_argument == validNarg;
	int errId = 0;
	int errMsgLen = 0;

	if (argsValid)
	{
		int iArg = 0;
		va_list list;

		va_start(list, validNarg);

		for (iArg = 0; iArg<validNarg && argsValid; iArg++)
		{
			int validType = va_arg(list, int);

			argsValid = arguments[iArg].type == validType;

			if (!argsValid)
				logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, &errId, &errMsgLen, GetMethodName(method), "Failed! Expected argument[%d] to be of type %d, but actual type is %d. This should never happen outwith Scapa Development. Scapa Installation may be corrupt or invalid.", iArg, validType, arguments[iArg].type);
		}

		va_end(list);
	}
	else
		logger->Log(NULL, LOG_ERROR, 0, ERRTYPE_INTERNAL, &errId, &errMsgLen, GetMethodName(method), "Failed! Expected %d arguments, but actual argument count is %d. This should never happen outwith Scapa Development. Scapa Installation may be corrupt or invalid.", validNarg, n_argument);

	return argsValid;
}