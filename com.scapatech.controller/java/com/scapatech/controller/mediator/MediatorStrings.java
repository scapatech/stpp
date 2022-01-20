package com.scapatech.controller.mediator;

import java.util.HashMap;

public class MediatorStrings
{
	static HashMap<String, String> strings = new HashMap<String, String>();
	
	static
	{
		strings.put("APP_VALIDATOR_ERROR_APP_CONT_TYPE", "The application.xml contains a <complex> type");
		strings.put("APP_VALIDATOR_ERROR_APP_CONT_TYPE1", "\" that has an empty");
		strings.put("APP_VALIDATOR_ERROR_APP_CONT_TYPE2", "<field> name.");
		strings.put("APP_VALIDATOR_ERROR_INVL", "\" that has an invalid");
		strings.put("APP_VALIDATOR_ERROR_INVL1", "<field> name \"");
		strings.put("APP_VALIDATOR_ERROR_FIELD", "<field> \"");
		strings.put("APP_VALIDATOR_ERROR_OF_TYPE", "\" of type \"");
		strings.put("APP_VALIDATOR_ERROR_THAT_HAS", "\" that has a");
		strings.put("APP_VALIDATOR_ERROR_NOT_UNIQUE", "\" that is not unique.");

		// Capture Service
		strings.put("CAPTURE_SERVICE_CONNECT_FAILED", "Connection to Scapa Capture Service failed");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED", "Failed to connect to Scapa Capture Service on host -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_UNKNOWN_EXCP", "UnknownHostException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_CONECT", "Failed to connect to Scapa Capture Service on host :");
		strings.put("CAPTURE_SERV_CONECT_EXCP_PORT", "(port");
		strings.put("CAPTURE_SERV_CONECT_EXCP_IOEXCEPTION", ")\nIOException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_RUN_HOST", "Ensure the Scapa Capture Service is running on host :");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_CREATE", "Failed to create local ServerSocket\nIOException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_CONFIG", "Failed to cofigure Scapa Capture Service\n to provide");
		strings.put("CAPTURE_SERV_CONECT_EXCP_SPEC_SERV", "-specific services.");
		strings.put("CAPTURE_SERV_CONECT_EXCP_UNKNOWN_HOST_EXCP", "UnknownHostException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_ACCEPT", "Failed to accept connection from Scapa Capture Service on host -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_REFER_TO_APP", "Refer to the application event log on");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_SEND", "Failed to send data to Scapa Capture Service\nInterruptedIOException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILDE_SEND_SCAPA", "Failed to send data to Scapa Capture Service\nIOException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC", "Failed to receive data from Scapa Capture Service\nInterruptedIOException -");
		strings.put("CAPTURE_SERV_CONECT_EXCP_FAILED_TO_REC_DATA", "Failed to receive data from Scapa Capture Service\nIOException -");

		// Dom Central
		strings.put("DOM_CENTRAL_RETURN_ATT_ADD_NEW_LINES", "Attempted to add new lines by passing a null string");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_INDEX", "Unable to find index of <data> element.");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_DATA", "Unable to find <data> element type.");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_TYPE", "Unable to find type of <data> element.");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_CALL", "Unable to find <call> element for <data> element.");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_PROCEDURE", "Unable to find <procedure> element for <call>.");
		strings.put("DOM_CENTRAL_ERR_MSG_CALL", "Call \" ");
		strings.put("DOM_CENTRAL_ERR_MSG_CALL1", "\" not defined in application.xml.");
		strings.put("DOM_CENTRAL_ERR_MSG_TOO_MANY_ELMTS", "Too many <data> elements in <call> \"");
		strings.put("DOM_CENTRAL_ERR_MSG_TOO_FEW_ELMTS", "Too few <data> elements in <call> \"");
		strings.put("DOM_CENTRAL_MEDI_EXCP_TRIED_TO_CLONE", "Tried to clone null usecase");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CANT_CREATE_DOC", "Cannot create blank document as caller has no lock on DomCentral");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CREATE_DOC", "createBlankDocument() -");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CREATE_API_CALL", "DomCentral.createNewApiCall() - attempt by");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CREATE_API_CALL1", "DomManipulator to write into dom tree without");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CREATE_API_CALL2", "having a lock");
		strings.put("DOM_CENTRAL_MEDI_EXCP_USECASE", "DomCentral.createNewApiCall() - usecase had the");
		strings.put("DOM_CENTRAL_MEDI_EXCP_USECASE1", "wrong number of <execute> Elements (");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CANT_CREATE_FILE", "Could not create file due to null value");
		strings.put("DOM_CNETRAL_MEDI_EXCP_DOCHELPEREXCP", "DocumentHelperException");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_TO_FIND", "DomCentral.is_data_extra(): unable to find <procedure> element.");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_TO_FIND_EL", "DomCentral.is_insert_arg_index_ok(): unable to find <procedure> element.");
		strings.put("DOM_CENTRAL_ERR_MSG_UNABLE_PROCEDURE", "DomCentral.is_call_variable_args(): unable to find <procedure> element.");
		strings.put("DOM_CENTRAL_MEDI_EXCP_DOC_HELP_EXCP", "DocumentHelperException -");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_GET_USECASE", "Attempt to get usecase by non-locking domManipulator");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_RELEASE_LOCK", "Attempted to release lock where no lock existed");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_BY_DOM_MANIP", "Attempt by DomManipulator to release a lock which it did not have");
		strings.put("DOM_CENTRAL_MEDI_EXCP_LOCK_FAIL", "Lock release failure -");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_REMV_DOM_MANI", "Attempted to remove domManipulator");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_REMV_DOM_MANI1", "while it still had a lock on DomCentral");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_REMV_URNREG_DOM", "Attempted to remove an unregistered DomManipulator");
		strings.put("DOM_CENTRAL_MEDI_EXCP_LOCK_REQ_FAILED", "Lock request failed as DomCentral is locked by this DomManipulator");
		strings.put("DOM_CENTRAL_MEDI_EXCP_LOCK_REQUES", "Lock request");
		strings.put("DOM_CENTRAL_MEDI_EXCP_LOCK_REQUEST1", "failed as DomCentral already locked by");
		strings.put("DOM_CENTRAL_MEDI_EXCP_UNREG_OBJ_REQ", "Unregistered object requested lock (");
		strings.put("DOM_CENTRAL_MEDI_EXCP_RESET_USECASE", "DomCentral.resetUsecase - more than one execute Element");
		strings.put("DOM_CENTRAL_MEDI_EXCP_RESET_USECASE_DECL", "DomCentral.resetUsecase - more than one declare Element");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS", "DomCentral.removeStrings(1) - null passed into call.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS2", "DomCentral.removeStrings(2) - <string> has more than 1 child node.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS3", "DomCentral.removeStrings(3) - <string> has child node that isn't Text.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS4", "DomCentral.removeStrings(4) - error removing <string> nodes.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS5", "DomCentral.removeStrings(5) - error removing <string> nodes.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS6", "DomCentral.removeStrings(6) - error removing <string> nodes.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS7", "DomCentral.removeStrings(7) - <string> child node count is not the expected 0.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_STRINGS8", "DomCentral.removeStrings(8) - <string> has no owner Document.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_NESTED_STRG1", "DomCentral.removeNestedStrings(1) - null passed into call.");
		strings.put("DOM_CENTRAL_ERR_MSG_REMV_NESTED_STRG2", "DomCentral.removeNestedStrings(2) - <data> does not contain 1 <in> and/or 1 <out>.");
		strings.put("DOM_CENTRAL_MEDI_EXCP_CANT_SAVE_FILE", "Cannot save file as usecase document is null");
		strings.put("DOM_CENTRAL_MEDI_EXCP_SAVE_USECASE", "saveUsecase() -");
		strings.put("DOM_CENTRAL_MEDI_EXCP_TYPEHELPEXCP", "TypeHelperException -");
		strings.put("DOM_CENTRAL_MEDI_EXCP_SET_APP", "setApplication() - DocumentHelperException");
		strings.put("DOM_CENTRAL_MEDI_EXCP_ATT_SET_PARAM", "Attempted to set parameter hashtable when usecase was null");
		strings.put("DOM_CENTRAL_MEDI_EXCP_SET_PARAM_HASH_TABLE", "setParameterHashtable() - discovered parameter with no given name attribute");
		strings.put("DOM_CENTRAL_MEDI_EXCP_DUP_PARAM_NAMES", "Duplicate parameter names inserted into parameter hashtable");
		strings.put("DOM_CENTRAL_MEDI_EXCP_GET_PROC_EL", "DomCentral.getProcedureElement exception: input was not of type <call>.");
		strings.put("DOM_CENTRAL_MEDI_EXCP_DOCHELPEXCP", "DocumentHelperException -");

		// Equivalence Processor
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_FIND_ZERO", "EquivalenceProcessor find zero or many declare elements");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_MANY_EXEC", "EquivalenceProcessor find zero or many execute elements");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_PR_SMPL_EL", "EquivalenceProcessor finds zero or many sampled elements in parameter element");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_CANT_FIND_PROC", "EquivalenceProcessor cannot find procedure referred by call");
		strings.put("EQUI_PROCES_ERR_MSG_MISMATCH_ARGU", "EquivalenceProcessor finds mismatch between formal and actual arguments of procedure call");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_DATA_IN_NESS", "EquivalenceProcessor find zero in elements of data when intent has in-ness");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_DATA_OUT_NESS", "EquivalenceProcessor find zero out elements of data when intent has out-ness");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_IN_DATA_OUT_NESS", "EquivalenceProcessor find zero in elements of data when intent has out-ness");
		strings.put("EQUI_PROCES_MEDI_CANT_FIND_EL", "EquivalenceProcessor cannot find Element for argument type.");
		strings.put("EQUI_PROCES_MEDI_CANT_FIND_EL_STR", "EquivalenceProcessor could not find Element for string type.");
		strings.put("EQUI_PROCES_MEDI_FIND_EL_STR", "EquivalenceProcessor finds element of content of data in string is not single text.");
		strings.put("EQUI_PROCES_MEDI_FIND_CONT_DATA", "EquivalenceProcessor finds element of content of data in is not text.");
		strings.put("EQUI_PROCES_MEDI_CANT_FIND_CONTEXT", "EquivalenceProcessor cannot find context referred in data in element");
		strings.put("EQUI_PROCES_MEDI_DATA_OUT_PEER", "EquivalenceProcessor finds that data out peer has no parameter");
		strings.put("EQUI_PROCES_MEDI_DOM_EXC_CANT_AVOID_REPLI", "EquivalenceProcessor cannot avoid replication of parameter name");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_CANT_FIND_PAR", "EquivalenceProcessor cannot find parameter referred in data in or out element");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_FIND_COTXT_MIS", "EquivalenceProcessor finds context mismatch betweeen referred parameter and refererree");
		strings.put("EQUI_PROCES_MEDI_DOM_EXCP_FIND_VALUE_MIS", "EquivalenceProcessor finds value mismatch betweeen referred parameter and referree");

		// Mediator Factory
		strings.put("MEDI_FACTORY_MSG_CANT_INSTANTIATED", "mediator could not be instantiated.");
		strings.put("MEDI_FACTORY_CREA_EXCP_CLASS_NOT_FOUND", "ClassNotFoundException");
		strings.put("MEDI_FACTORY_CREA_EXCP_INSTANTIATION", "InstantiationException");
		strings.put("MEDI_FACTORY_CREA_ESCP_ILLEGAL_ACCESS", "IllegalAccessException");

		// Preference Processor
		strings.put("PREFE_PROC_ERROR_MSG_CANT_FIND_MARKS", "PreferenceProcessor: Could not find valid start and finish marks. Please do this manually.");
		strings.put("PREFE_PROC_MEDI_DOM_EXCP_INITIAL_EXEC_NULL", "PreferenceProcessor: Initial execute block was null.");
		strings.put("PREFE_PROC_MEDI_DOM_EXCP_INITIAL_EXEC_INVL", "PreferenceProcessor: Initial execute block was invalid.");
		strings.put("PREFE_PROC_MEDI_DOM_EXCP_FAIL_EXC_BLOCK", "PreferenceProcessor failed while searching for valid execute block.");
		strings.put("PREFE_PROC_MEDI_DOM_EXCP_CANT_FIND_PROC_EL", "PreferenceProcessor: Cannot find procedure referred in call element");
		strings.put("PREFE_PROC_SET_STATUS_CANT_FIND_PROC", "PreferenceProcessor: Could not find procedure which prefers ini");
		strings.put("PREFE_PROC_SET_STATUS_CANT_FIND_FIN", "PreferenceProcessor: Could not find fin prefered");
		strings.put("PREFE_PROC_SET_STATUS_FIN_PREFERER", "PreferenceProcessor: Last ini preferer is not before first fin preferer ... trying alt fin preferer");
		strings.put("PREFE_PROC_SET_STATUS_CANT_FIND_FIN_INI", "PreferenceProcessor: Could not find fin preferer after last ini preferer");
		strings.put("PREFE_PROC_SET_STATUS_CANT_FIND_INI_FIN", "PreferenceProcessor: Cannot find ini and fin which are not adjacent");
		strings.put("PREFE_PROC_SET_STATUS_CANT_PLACE_MARKERS", "PreferenceProcessor: Cannot place markers since rep - violates dataflow from rep to fin for paramter");
		strings.put("PREFE_PROC_SET_STATUS_CANT_PLACE_MARKERS_REP", "PreferenceProcessor: Cannot place markers since rep - violates dataflow from ini to rep for paramter");
		strings.put("PREFE_PROC_SET_STATUS_CANT_PLACE_MARKERS_REP1", "PreferenceProcessor: Cannot place markers since rep - creates creates dataflow from rep to rep for parameter");

		// Rewrite Processor
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_FIND_ZERO_DEC", "RewriteProcessor find zero or many declare elements");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_FIND_ZERO_EXEC", "RewriteProcessor find zero or many execute elements");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_CANT_FIND_PROCE", "RewriteProcessor cannot find procedure referenced in call");
		strings.put("REWRITE_PROC_ERR_MSG_FIND_MIS_FORMAL_ACTUAL", "RewriteProcessor finds mismatch between formal and actual arguments of procedure call");
		strings.put("REWRITE_PROC_ERR_MSG_CANT_FIND_ARG_TYPE", "RewriteProcessor could not find argument type.");
		strings.put("REWRITE_PROC_ERR_MSG_CANT_FIND_ELE", "RewriteProcessor could not find Element for argument type.");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_FIND_IN_NESS", "RewriteProcessor find zero in elements of data when intent has in-ness");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_FIND_OUT_NESS", "RewriteProcessor find zero out elements of data when intent has out-ness");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_CANT_FIND_CLASS", "RewriteProcessor cannot find rewriter class -");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_CANT_INST_CLASS", "RewriteProcessor cannot instantiate rewriter class -");
		strings.put("REWRITE_PROC_MEDI_DOM_EXCP_CANT_LEGAL_ACC", "RewriteProcessor cannot gain legal access to rewriter class -");

		// Usecase Validator
		strings.put("USECASE_VAL_ERR_APP_NAME", "The application name in the usecase (");
		strings.put("USECASE_VAL_ERR_APP_NAME1", ") is not the same as that in the application definition (");
		strings.put("USECASE_VAL_ERR_CALL_NOT_PROC_NAME", "call did not have a procedure name");
		strings.put("USECASE_VAL_ERR_DIFF_CHILD", "- Usecase and application have different number of children (");
		strings.put("USECASE_VAL_ERR_CANT_FIND_MATCH", "Could find no match in application file for the call \"");
		strings.put("USECASE_VAL_ERR_ARGUMENT", "argument");
		strings.put("USECASE_VAL_ERR_IN", "in");
		strings.put("USECASE_VAL_ERR_OUT_SHOULD_BE1", "out.  Should be 1 in 0 out");
		strings.put("USECASE_VAL_ERR_OUT_SHOULD_BE0", "out.  Should be 0 in 1 out");
		strings.put("USECASE_VAL_ERR_OUT_SHOULD_BE1_IN1", "out.  Should be 1 in 1 out");
		
		
		// Collator
		strings.put("COLLATOR_EXCP_INVL_APP_DOC", "CollatorException: invalid application document. Must specify baseVersion and connectorVersion.");
		strings.put("COLLATOR_EXCP_FATAL_ERROR_CANT_FIND_CONTX", "Fatal collator error: Cannot find context");
		strings.put("COLLATOR_EXCP_DESER_COMPLX_TYPE", "Collator exception while deserializing complex type '");
		strings.put("COLLATOR_EXCP_WITH_FIELDS", "' with fields.");
		strings.put("COLLATOR_EXCP_TRACE_SERIAL_ERROR", "Collator trace serialization error.  More captured data detected than indicated by application document [");
		strings.put("COLLATOR_CREATE_COMMENT_METHOD", "The method");
		strings.put("COLLATOR_CREATE_COMMENT_METHOD1", "cannot be found in application XML");
		strings.put("COLLATOR_DISP_STATUS_CAPTURED", "Captured");
		strings.put("COLLATOR_DISP_ERROR_EVT_NOT_HANDLED", "Event not handled");
		strings.put("COLLATOR_API_CALL_NO", "(Api Call Number");
		strings.put("COLLATOR_SET_TITLE_WARNING", "Warning - APIs Captured Without Responses");
		strings.put("COLLATOR_SET_MSG_API_CAPTURED", "The following API calls were captured, but without responses.");

		// Collator Socket Connection
		strings.put("COLL_SOCKT_CONEC_EXCP_ATTEMPT_SENT_UNRECG", "Attempting to send unrecognised event type");

		// Custom Wrapping Label
		strings.put("CUSTOM_WRAPP_LABEL_DIALOG", "Dialog");

		// Event Builder
		strings.put("EVENT_BUILDER_EXCP_UNRECG_TYPE", "Unrecognised data type.  Cannot serialise.");

		// Intercept Byte Array Input Stream
		strings.put("INTERC_BYTE_ARRAY_INP_STR_EXCP_UNRECG_TYPE", "Unrecognised type");
		strings.put("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA", "There is no data available for serialization");

		// Interceptor Socket Connection
		strings.put("INTERC_EVT_SOCKT_CONNEC_ERROR_UNKNOWM_EVT", "Unknown event received from Interceptor.");
		strings.put("INTERC_EVT_SOCKT_CONNEC_SOCKT_EXCP_CON_BROK", "Connection broken by client");

		// Interceptor Socket Connector
		strings.put("INTERC_SOCKT_CONNECTOR_DISP_STATUS_APP_DETECT", "Client application detected");

		// Sniffer Framework
		strings.put("SNIFFER_FRMWRK_MEDI_DOM_EXCP_WRONG_NO", "Wrong number of parameters for sniffer framework invokee");
		strings.put("SNIFFER_FRMWRK_DISP_STATUS_CAPT_ABAND", "The capture was abandoned");
		strings.put("SNIFFER_FRMWRK_DISP_STATUS_READY", "Ready to capture");
		strings.put("SNIFFER_FRMWRK_DISP_STATUS_COLLATING", "Collating captured API sequence...");
		strings.put("SNIFFER_FRMWRK_DISP_STATUS_COL_COMPLET", "Collation completed.");
		strings.put("SNIFFER_FRMWRK_MEDI_DOM_EXCP_CAPT_NOT_COMPLT", "The capture cannot be completed successfully and has been aborted.");
		strings.put("SNIFFER_FRMWRK_DISP_STATUS_CAPT_COMPLETED", "Capture completed successfully");
		strings.put("SNIFFER_FRMWRK_DISP_ERROR_CAPT_ABORTED", "The API capturing process has encountered an error. Capture will be aborted.");
		strings.put("SNIFFER_FRMWRK_DISP_STATUS_CONEC_TERMIN", "Connection terminated.");
		strings.put("SNIFFER_FRMWRK_DISP_ERROR_UNRECG_NOTIF", "Unrecognised notification source");

		// Sniff Share
		strings.put("SNIFF_SHARE_EXCP_CANT_DETER_TASKBEN", "Could not determine TaskBench capture connection settings");

		// Socket Interceptor Invoker
		strings.put("SOCKET_INTER_INVK_EXCP_INVL_COLLATOR", "Invalid collator connection configuration");
		strings.put("SOCKET_INTER_INVK_EXCP_PROCESS", "Process");
		strings.put("SOCKET_INTER_INVL_EXCP_PROCESS1", "exits with error:");

	}
	
	public static String getString(String key)
	{
		String s = strings.get(key);
		return s == null ? key : s;
	}
}
