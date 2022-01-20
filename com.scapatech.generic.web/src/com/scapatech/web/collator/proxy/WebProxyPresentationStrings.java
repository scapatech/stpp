package com.scapatech.web.collator.proxy;

import com.scapatech.utils.PresentationStrings;

public class WebProxyPresentationStrings extends PresentationStrings
{
	public static String CLIENT_DESC	= "Client";
	public static String SERVER_DESC	= "Server";
	public static String PROXY_DESC		= "Proxy";
	public static String SCP_DESC		= "ScapaCaptureProxy";
	public static String SSCP_DESC		= "ScapaSecureCaptureProxy";
	public static String SCP_ACRON		= "SCP";
	public static String SSCP_ACRON		= "SSCP";
	
	public static String END_OF_STREAM_MSG				= "End-of-stream";
	public static String UNEXPECTED_END_OF_STREAM_MSG	= "Unexpected end-of-stream";
	
	static
	{
		set("WEB_CAPTURE_TERMINATION_REQUESTED", "Capture-session termination requested");
		
		set("HTTP_HELPER_ERR_MSG_NO_BODY", "No body in HTTP response.");
		set("HTTP_HELPER_ERR_MSG_EMPTY_BUFFER", "Empty buffer in HTTP response body.");
		set("HTTP_HELPER_ERR_MSG_LOCATE_STRING", "Error locating 4 expected strings in HTTP response (2 'serverHost' and 2 'serverPort').");
		set("HTTP_HELPER_ERR_MSG_REQUEST_NO_HOST", "HTTP request contains no 'Host' header.");
		set("HTTP_HELPER_ERR_MSG_REQUEST_NULL_HOST", "HTTP request contains null 'Host' header.");
		set("HTTP_HELPER_ERR_MSG_REQUEST_EMPTY_HOST", "HTTP request contains empty 'Host' header.");
		set("HTTP_HELPER_ERR_MSG_RECALC_HTTP_BODY", "Error recalculating HTTP body 'Content-Length'. No HTTP header 'Content-Length' found.");
		set("HTTP_HELPER_ERR_MSG_NO_CONTENT_FOUND", "No 'Content-Length' header found in HTTP response");
		set("HTTP_HELPER_ERR_MSG_EMPTY_CONTENT", "Empty 'Content-Length' header found in HTTP response");
		set("HTTP_HELPER_ERR_MSG_NO_BODY_IN_HTTP", "No body in HTTP response.");
		set("HTTP_HELPER_ERR_MSG_CHUNCK_SIZE", "Chunk size error in HTTP response. Read size");
		set("HTTP_HELPER_ERR_MSG_CHUNCK_SIZE1", "actual size");
		set("HTTP_HELPER_ERR_MSG_ZERO_CHUNKS", "Zero chunks in HTTP response.");
		set("HTTP_HELPER_ERR_MSG_ORACLE_FORMS", "Error in Oracle Forms capture mode. Multiple chunked HTTP response contained");
		set("HTTP_HELPER_ERR_MSG_ORACLE_FORMS1", "replacements whilst Single chunked HTTP response contained");
		set("HTTP_HELPER_ERR_MSG_ORACLE_FORMS2", "replacements.");
		set("HTTP_HELPER_ERR_MSG_NO_BUNDLE_URI", "Error (no bundle uri) setting the eclipse class path.");
		set("HTTP_HELPER_ERR_MSG_CANT_SET_ECL_CLASS", "Couldn't set the eclipse class path.");
		set("HTTP_HELPER_ERR_MSG_ERR_SETTING_ECL_CLASS", "Error setting the eclipse class path.");
		set("HTTP_HELPER_ERR_MSG_NULL_SET_ECL_CLASS", "Error (null) setting the eclipse class path.");
		set("HTTP_HELPER_ERR_MSG_NO_PLUGINS_ECL_CLASS", "Error (no plugins) setting the eclipse class path.");
		set("HTTP_HELPER_ERR_MSG_NO_SEP_CHAR_ECL_CLASS", "Error (no separator char) setting the eclipse class path.");
		set("HTTP_HELPER_ERR_MSG_SUBSTRING_ERR", "Substring error.");
		set("HTTP_HELPER_ERR_MSG_ECL_BUNDLE_URI_ERR", "Eclipse bundle uri not a file error.");
		set("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_EXIST", "The bundle directory doesn't exist error.");
		set("HTTP_HELPER_ERR_MSG_BUNDLE_NOT_DIR", "The named bundle isn't a directory error.");
		set("HTTP_HELPER_ERR_MSG_BUNDEL_NOT_DIR_NULL", "The named bundle isn't a directory null error.");
		set("HTTP_HELPER_ERR_MSG_BUNDLE_NULL", "Bundle name was null error.");
		set("HTTP_HELPER_ERR_MSG_BUNDLE_EMPTY_STR", "Bundle name was empty string error.");
		set("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE", "Couldn't find eclipse home bundle.");
		set("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE_NULL", "Couldn't find bundle null error.");
		set("HTTP_HELPER_ERR_MSG_CANT_FIND_BUNDLE_EMPTY", "Couldn't find bundle empty string error.");
		set("HTTP_HELPER_ERR_MSG_SUBSTRING_ERR", "Substring error.");
		set("HTTP_HELPER_BUFFER_ERR_RESTOR_SEC", "Error restoring security provider");
		set("HTTP_HELPER_BUFFER_CANT_ADD_POS", "Unable to add at position");
		set("HTTP_HELPER_BUFFER_INSERT_INDEX", "Inserted at index");
		set("HTTP_HELPER_BUFFER_UNEXPC_SEC_PROV", "This could result in an unexpected security provider being used.");
		set("HTTP_HELPER_BUFFER_ERR_ADD_SEC_PROV", "Error adding security provider");
		set("HTTP_HELPER_BUFFER_SEC_PROVIDER", "Security provider");
		set("HTTP_HELPER_BUFFER_ADD_POS", "added at position");
		set("HTTP_HELPER_BUFFER_NAME", "Name:");
		set("HTTP_HELPER_BUFFER_CLASS", "Class:");
		set("HTTP_HELPER_BUFFER_INFO", "Info:");
		set("HTTP_HELPER_BUFFER_SEC_PROV_USED", "One of the installed security providers will be used instead.");
		set("HTTP_HELPER_ERR_MSG_ZERO_SEC_PROV_INST", "Zero security providers installed.");
		set("HTTP_HELPER_BUFFER_INST_SEC_PROV", "Installed security provider");
		set("HTTP_HELPER_ERR_MSG_UNABLE_GENER_ALIAS", "Unable to generate unique alias.");
		set("HTTP_HELPER_ERR_MSG_WAS_NULL_ERR", "std_path was null error.");
		set("HTTP_HELPER_ERR_MSG_WAS_EMPTY_ERR", "std_path was empty string error.");
		set("HTTP_HELPER_BUFFER_ERR_LOCATING", "Error locating");
		set("HTTP_HELPER_BUFFER_ERR_LOCATING1", "in bad Scapa core parent directory name");
		set("HTTP_HELPER_ERR_MSG_STD_DOESNT_CONTAIN", "'std_path' doesn't contain expected '_' error.");
		set("HTTP_HELPER_ERR_MSG_KID_NULL_STR", "child file is null string error.");
		set("HTTP_HELPER_ERR_MSG_KID_EMPTY_STR", "child file is empty string error.");
		set("HTTP_HELPER_ERR_MSG_KID_DOESNT_EXIST", "child file doesn't exist error");
		set("HTTP_HELPER_ERR_MSG_KID_NOT_DIR_ERR", "child file not a directory error");
		set("HTTP_HELPER_ERR_MSG_PARENT_NULL_ERR", "parent file is null error");
		set("HTTP_HELPER_ERR_MSG_PARENT_DOESNT_EXIST", "parent file doesn't exist error");
		set("HTTP_HELPER_ERR_MSG_PARENT_NOT_DIR_ERR", "parent file not a directory error");
		set("HTTP_HELPER_BUFFER_RUN_EXT_PROCESS", "runExternalProcess(): (start)");
		set("HTTP_HELPER_BUFFER_RUN_EXT_PROCESS_END", "runExternalProcess(): (end)");
		set("HTTP_HELPER_BUFFER_ERR_EXEC_EXT_PROC", "Error executing external process");
		set("HTTP_HELPER_BUFFER_EXT_PROC_STR", "EXTERNAL PROCESS STREAM");
		set("HTTP_HELPER_BUFFER_ERR_STREAM_READ", "Error in StreamReaderThread: read");
		set("HTTP_HELPER_ERR_MSG_SERVER_CERT_NOT_FOUND", "Server certificate not found in key store.");
		set("HTTP_HELPER_ERR_MSG_BAD_ARGUMENT", "Bad argument to generateFakeKeyEntry().");
		
		set("HTTP_METHOD_ERR_MSG_NULL_ERR", "Null error.");
		set("HTTP_METHOD_ERR_MSG_EMPTY_STRING_ERR", "Empty string error.");
		
		set("HTTP_REQUEST_ERR_MSG_LINE_EMPTY", "HTTP request line is empty.");
		set("HTTP_REQUEST_ERR_MSG_REQ_NOT_CREATED", "Error. HTTP request string has not been created yet. Cannot get display string.");
		set("HTTP_REQUEST_ERR_MSG_HTTP_NOT_CREATED", "Error. HTTP request string has not been created yet. Cannot print HTTP request.");
		set("HTTP_REQUEST_PRIT_BEL", " <<<<<The body of the HTTP request shown above contains BEL and/or CR characters.");
		set("HTTP_REQUEST_PRIT_RPLC_BEL", "These have been replaced by ***BEL*** and/or ***CR***>>>>>");
		set("HTTP_REQUEST_ERR_MSG_IN_STREAM_CLOSED", "Input stream from server closed.");
		set("HTTP_REQUEST_ERR_MSG_SERVER_SHUTDOWN", "Server shutdown socket error.");
		set("HTTP_REQUEST_ERR_MSG_NEG_NO_BYTES", "Negative number of client bytes available.");
		
		set("HTTP_RESPONSE_PRINT_BEL", "<<<<<The body of the HTTP response shown above contains BEL and/or CR characters.");
		set("HTTP_RESPONSE_PRINT_RPCL_BEL", "These have been replaced by ***BEL*** and/or ***CR***>>>>>");
		set("HTTP_RESPONSE_ERR_MSG_STR_NOT_CREATED", "Error. HTTP response string has not been created yet. Cannot get display string.");
		set("HTTP_RESPONSE_ERR_MSG_LINE_EMPTY", "HTTP response line is empty.");
		set("HTTP_RESPONSE_ERR_MSG_NEG_NO_AVAILABLE", "Negative number of server bytes available.");
		set("HTTP_RESPONSE_ERR_MSG_CLIENT_SHUTDOWN", "Client shutdown socket error.");
		
		set("HTTP_RESPONSE_LN_NULL_ERR", "Null error.");
		set("HTTP_RESPONSE_LN_EMPTY_ERR", "Empty string error.");
		set("HTTP_RESPONSE_LN_INVL_LINE", "Error. Invalid response line.");
		
		set("HTTP_TRAILER_ERR_MSG_NULL_ERR", "Null error.");
		set("HTTP_TRAILER_ERR_MSG_EMPTY_ERR", "Empty string error.");
		
		set("HTTP_HEADER_ERR_MSG_NULL_ERR", "Null error.");
		set("HTTP_HEADER_ERR_MSG_EMPTY_STR", "Empty string error.");
		
		set("SSL_SERVER_THREAD_USE_SEC_ALGORITHM", "Using secure algorithm");
		set("SSL_SERVER_THREAD_ERR_MSG_NO_SEC_ALGO", "No secure algorithm available.");
		set("SSL_SERVER_THREAD_CLIENT_CIPHER_SUITE", "Unable to enable client cipher suite");
		set("SSL_SERVER_THREAD_WAITING_ON", "SSLServerThread ready. Waiting on");
		set("SSL_SERVER_THREAD_MSG_GOT_CONNEC_FROM", "Created new SSL connection");
		set("SSL_SERVER_THREAD_MSG_GOT_CONNEC_FROM1", "Local");
		set("SSL_SERVER_THREAD_MSG_GOT_CONNEC_FROM2", "Remote");
		
		set("SSL_HANSH_EVT_HANDLER_CIPHER_SUITE", "Cipher Suite:");
		
		set("KEY_BOSS_ERR_MSG_DUPLICATE_CERT", "Error. Duplicate certificates found in key store with");
		set("KEY_BOSS_ERR_MSG_DUPLICATE_CERT1", "the following aliases");
		set("KEY_BOSS_ERR_MSG_DUPLICATE_CERT2", "There should only be 1 copy of each certificate in the key store.");
		set("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT", "Key store is not present or is read only:");
		set("KEY_BOSS_ERR_MSG_KEY_NOT_PRESENT1", "Error checking key store");
		set("KEY_BOSS_ERR_MSG_SECURITY_EXCP", "SecurityException:");
		set("KEY_BOSS_ERR_MSG_NULL_POINTER_EXCP", "NullPointerException:");
		set("KEY_BOSS_ROOT_ALIAS_NOT_FOUND", "The root alias could not be found in the key store.");
		set("KEY_BOSS_ROOT_ALIAS_NOT_FOUND1", "Generating root key entry for alias");
		set("KEY_BOSS_ERR_MSG_GENER_ROOT_CERT", "Error generating root certificate for alias");
		set("KEY_BOSS_ROOT_ALIAS_NOT_KEY", "The root alias is not a key entry.");

		set("PROPERTY_MANAGER_ERR_MSG_CANT_OPEN_HTTP", "Unable to open HTTP properties file. The Scapa root directory");
		set("PROPERTY_MANAGER_ERR_MSG_CANT_OPEN_HTTP1", "could not be found.");
		set("PROPERTY_MANAGER_ERR_MSG_UNABLE_SET_VALUE", "Unable to set value in properties file.");
	}
}
