#ifndef __HTTP__
#define __HTTP__

#include <direct.h>
#include <io.h>	
#include <time.h>
#include <stdio.h>
#include <stdarg.h>
#include <process.h>
#include "nss.h"
#include "prio.h"
#include "PRErrors.h"
#include "component.h"
#include <windows.h>

static CRITICAL_SECTION loggingCriticalSection;

#define LOG_ERROR		0x00000000
#define LOG_WARNING		0x00000001
#define LOG_INFO		0x00000002
#define LOG_VERBOSE		0x00000003
#define LOG_DEBUG		0x00000004
#define LOG_LOG			0x00000099
#define LOG_STPPDB		0x00000999

char * host;

//
//Scapa Helper bits.
//
/***************************************************/
/***************************************************/
/***************************************************/
//#ifndef DEBUG
//#define DEBUG TRUE
//#endif

//<procedure name="String.replace" method="3001">
#ifndef SCAPA_HELPER_STRING_REPLACE
#define SCAPA_HELPER_STRING_REPLACE 3001
#endif

//<procedure name="String.charAt" method="3002">
#ifndef SCAPA_HELPER_STRING_CHARAT
#define SCAPA_HELPER_STRING_CHARAT 3002
#endif

//<procedure name="String.removeString" method="3003">
#ifndef SCAPA_HELPER_STRING_REMOVESTRING
#define SCAPA_HELPER_STRING_REMOVESTRING 3003
#endif

//<procedure name="String.parseString" method="3004" argLength="variable">
#ifndef SCAPA_HELPER_STRING_PARSESTRING
#define SCAPA_HELPER_STRING_PARSESTRING 3004
#endif

//<procedure name="String.parseString2" method="3005" argLength="variable">
#ifndef SCAPA_HELPER_STRING_PARSESTRING2
#define SCAPA_HELPER_STRING_PARSESTRING2 3005
#endif

//<procedure name="String.replace2" method="3006">
#ifndef SCAPA_HELPER_STRING_REPLACE2
#define SCAPA_HELPER_STRING_REPLACE2 3006
#endif

//<procedure name="SetStppdbProperty" method="3007">
#ifndef SCAPA_HELPER_SET_STPPDB_PROPERTY
#define SCAPA_HELPER_SET_STPPDB_PROPERTY 3007
#endif

#ifndef SCAPA_HELPER_GENERATE_GUID
#define SCAPA_HELPER_GENERATE_GUID 3008
#endif

#ifndef SCAPA_HELPER_GET_CURRENT_TIME
#define SCAPA_HELPER_GET_CURRENT_TIME 3009
#endif

#ifndef SCAPA_HELPER_GET_CURRENT_UNIX_TIME
#define SCAPA_HELPER_GET_CURRENT_UNIX_TIME			3010
#endif

#ifndef SCAPA_HELPER_GET_CURRENT_UNIX_TIME_MILLIS
#define SCAPA_HELPER_GET_CURRENT_UNIX_TIME_MILLIS	3011
#endif

#ifndef SCAPA_HELPER_CREATE_FILE
#define SCAPA_HELPER_CREATE_FILE					3012
#endif

#ifndef SCAPA_HELPER_DELETE_FILE
#define SCAPA_HELPER_DELETE_FILE					3013
#endif

#ifndef NEW_STRING_TOO_SMALL
#define NEW_STRING_TOO_SMALL	-2
#endif

#ifndef NEW_STRING_ARRAY_TOO_SMALL
#define NEW_STRING_ARRAY_TOO_SMALL	-3
#endif

#ifdef SCAPA_HTTP

BOOL __declspec(dllimport) StringReplace(void*					p_engine,
										 signed char*			p_buffy,
										 const signed char		old_char,
										 const signed char		new_char);

BOOL __declspec(dllimport) StringCharAt(void*					p_engine,
										const signed char*		p_buffy,
										const long				index,
										signed char*			p_char);

BOOL __declspec(dllimport) StringRemove(void*					p_engine,
										signed char*			p_buffy,
										const signed char*		p_remove_string,
										const long				case_insensitive);

BOOL __declspec(dllimport) StringParse(void*					p_engine,
									   const signed char*		p_search,
									   const signed char*		p_start_reg_exp,
									   const signed char*		p_end_reg_exp,
									   const long				occurrence,
									   const long				case_insensitive,
									   const signed int			args_count,
									   const SE_REFER*			p_args);

BOOL __declspec(dllimport) StringParse2(void*					p_engine,
										const signed char*		p_search,
									    const signed char*		p_reg_exp,
										const long				group,
									    const long				occurrence,
										const long				case_insensitive,
									    const signed int		args_count,
									    const SE_REFER*			p_args);

BOOL __declspec(dllimport) StringReplace2(void*					p_engine,
										  signed char*			p_buffy,
										  const signed char*	p_remove_string,
										  const signed char*	p_replacement_string,
										  const long			case_insensitive);


BOOL __declspec(dllimport) StringReplace3(void* engine, signed char* buf, unsigned int* capacity, const signed char* removeString, const signed char* replacementString, BOOL ignoreCase);

BOOL __declspec(dllimport) SetStppdbProperty(	void*				p_engine,
												const signed char*	p_propertyName,
												const signed char*	p_propertyValue,
												const BOOL			std);

BOOL __declspec(dllimport) GenerateRandomAlphanumericString(signed char*		p_result,
															const signed int	p_length);

BOOL __declspec(dllimport) CurrentTime(	signed char*		p_result,
										const signed char*	p_format);

BOOL __declspec(dllimport) CurrentUnixTime(	signed char* p_result);

BOOL __declspec(dllimport) CurrentUnixTimeMillis(signed char* p_result);

BOOL __declspec(dllimport) checkDir(char* dir);

BOOL __declspec(dllimport) createFile(const char* file, const char* content);
BOOL __declspec(dllimport) deleteFile(const char* file);

//LPSTR __declspec(dllimport) trim(char* str);
//void __declspec(dllimport) trim2(char* str, char** trm);
//LPSTR __declspec(dllimport) truncate(char* str, unsigned int limit);
//LPSTR __declspec(dllimport) percentEncode(char* str);
//LPSTR __declspec(dllimport) urlEncode(char* str, BOOL url);
//LPSTR __declspec(dllimport) urlDecode(char* encoded);

BOOL __declspec(dllimport) StringParse3(void*				p_engine,
										const signed char*	p_search,
										const signed char*	p_reg_exp,												  
										const long			group,
										const long			occurrence,
										const long			case_insensitive,
										const signed int	args_count,
										signed char**		pp_args,
										const signed int*	p_sizes);

BOOL __declspec(dllimport) CompareURLs(void*				p_engine,
									   const signed char*	p_u1,
									   const signed char*	p_u2);

BOOL __declspec(dllimport) GetHost(void*				p_engine,				 
								   const signed char*	p_u1,
								   signed char*			p_u2,
								   const signed int		size);

BOOL __declspec(dllimport) GetPort(void*				p_engine,				 
								   const signed char*	p_u1,
								   signed char*			p_u2,
								   const signed int		size);

#endif
/***************************************************/
/***************************************************/
/***************************************************/

//
//Java Connector bits.
//
/***************************************************/
/***************************************************/
/***************************************************/
#include "system.h"

#ifdef LINUX
#define __declspec(dllexport)
#define __declspec(dllexport)
#define HANDLE void*
#endif

#define JAVA_CONNECTOR_CONVERT_JAVA_STRING_TO_STRING	777
#define JAVA_CONNECTOR_END_MAIN_LOOP_ON_FIRST_FAIL		666
#define JAVA_CONNECTOR_STARTUP							100
#define JAVA_CONNECTOR_START_LOOP						99
#define JAVA_CONNECTOR_MEMORY_SAVING_OFF				89
#define JAVA_CONNECTOR_MEMORY_SAVING_ON					88
#define	JAVA_CONNECTOR_GARBAGE_COLLECTION				87
#define	JAVA_CONNECTOR_CREATE_STRING					86
#define	JAVA_CONNECTOR_CLEANUP							47
#define	JAVA_CONNECTOR_CALL_STATIC_OBJECT_FUNCTION		43

typedef SE_INT (*Java_Connector_SE_ComponentInitialiseProcedure_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
typedef SE_INT (*Java_Connector_SE_ComponentExecuteProcedure_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
typedef SE_INT (*Java_Connector_SE_ComponentFinaliseProcedure_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
static SE_XLibrary												m_java_connector_lib;
static BOOL														m_java_connector_lib_loaded = FALSE;
static Java_Connector_SE_ComponentInitialiseProcedure_t			m_pf_java_connector_SE_ComponentInitialiseProcedure = NULL;
static Java_Connector_SE_ComponentExecuteProcedure_t			m_pf_java_connector_SE_ComponentExecuteProcedure = NULL;
static Java_Connector_SE_ComponentFinaliseProcedure_t			m_pf_java_connector_SE_ComponentFinaliseProcedure = NULL;
/***************************************************/
/***************************************************/
/***************************************************/

#define ENTITY_UNKNOWN					0
#define ENTITY_CONTENT_LENGTH			1
#define ENTITY_CHUNKED					2
#define	ENTITY_NO_BODY					3

#define	MAXIMUM_HEX_SIZE				16

#define HTTP_CREATE_CLIENT				1
#define HTTP_DESTROY_CLIENT				2

#define HTTP_CREATE_REQUEST				3
#define HTTP_DESTROY_REQUEST			4
#define HTTP_RUN_REQUEST				5

#define HTTP_GET						6
#define HTTP_POST						7

#define	HTTP_ADD_SUCCESS				11
#define HTTP_ADD_FAILURE				12

#define HTTP_PRINT_RESPONSE				13
#define HTTP_PRINT_REQUEST				14

#define HTTP_SET_PROXY					15

#define HTTP_PARSE_RESPONSE				16

#define HTTP_PARSE_LAST_RESPONSE		17

#define	HTTP_EMPTY_COOKIE_JAR			18

#define HTTP_ADD_MANUAL_COOKIE			19

#define HTTP_PRINT_ALL_REQUESTS			20
#define HTTP_PRINT_ALL_RESPONSES		21

#define	HTTP_SET_RETRIES				22
#define HTTP_SET_TIMEOUT				23

#define HTTP_CLOSE_KEEP_ALIVE_SOCKETS	24

#define HTTP_CREATE_BROWSER				25
#define HTTP_RUN_BROWSER				26
#define HTTP_DESTROY_BROWSER			27
#define HTTP_ADD_REQUEST_TO_BROWSER		28
#define HTTP_EMPTY_BROWSER				29

#define HTTP_SET_NAGLE_ALGORITHM		30

#define HTTP_MINI_PRINT_ALL_REQUESTS	31
#define HTTP_MINI_PRINT_ALL_RESPONSES	32

#define HTTP_MINI_PRINT_REQUEST			33
#define HTTP_MINI_PRINT_RESPONSE		34

#define HTTP_SET_ERROR_REPORTING_LEVEL	35

#define HTTP_SET_ERROR_REPORTING_DETAIL	52

#define HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE			36
#define HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE					37
#define HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE					38

#define HTTP_GET_RESPONSE_BODY									39

#define PARSE_STRING											40

#define HTTP_GET_WHOLE_RESPONSE_BODY							41

#define HTTP_SET_CLIENT_IP_ADDRESS								42

#define HTTP_CLEANUP											44

#define HTTP_CLIENT_SET_COOKIE									46
#define HTTP_SET_COOKIE											48
#define HTTP_GET_LAST_RESPONSE									49

#define HTTP_URL_ENCODE											50
#define HTTP_URL_DECODE											51

#define HTTP_DEBUG_FILE_URI_OK									2001

#define DEBUG_WRITE_OK											2041

#define ROOT_DEBUG_DIRECTORY_SET_OK								2051

#define HTTP_ERROR_NONE					-1
#define HTTP_ERROR_ALL_LEVELS			0
#define HTTP_ERROR_LEVEL_1				1
#define HTTP_ERROR_LEVEL_2				2
#define HTTP_ERROR_LEVEL_3				3
#define HTTP_ERROR_LEVEL_4				4

#define PRINT_STRING						500
#define SET_STRING							501
#define GET_STRING_LENGTH					502
#define ADD_NUMERIC_STRINGS					503

#define HTTP_ERROR							900

#define ERROR_HTTP_CREATE_CLIENT			1001
#define ERROR_HTTP_DESTROY_CLIENT			1002

#define ERROR_HTTP_CREATE_REQUEST			1003
#define ERROR_HTTP_DESTROY_REQUEST			1004
#define ERROR_HTTP_RUN_REQUEST				1005

#define ERROR_HTTP_GET						1006
#define ERROR_HTTP_POST						1007

#define	ERROR_HTTP_ADD_SUCCESS				1011
#define ERROR_HTTP_ADD_FAILURE				1012

#define ERROR_HTTP_PRINT_RESPONSE			1013
#define ERROR_HTTP_PRINT_REQUEST			1014

#define ERROR_HTTP_SET_PROXY				1015

#define ERROR_HTTP_PARSE_RESPONSE			1016

#define	ERROR_HTTP_EMPTY_COOKIE_JAR			1018

#define ERROR_HTTP_ADD_MANUAL_COOKIE		1019

#define ERROR_HTTP_CLIENT_SET_COOKIE		1046
#define ERROR_HTTP_SET_COOKIE				1048

#define ERROR_HTTP_PRINT_ALL_REQUESTS		1020
#define ERROR_HTTP_PRINT_ALL_RESPONSES		1021

#define	ERROR_HTTP_SET_RETRIES				1022
#define ERROR_HTTP_SET_TIMEOUT				1023

#define	ERROR_PRINT_STRING					1500
#define	ERROR_SET_STRING					1501

#define ERROR_HTTP_CLOSE_KEEP_ALIVE_SOCKETS	1502

#define ERROR_HTTP_CREATE_BROWSER			1503
#define ERROR_HTTP_RUN_BROWSER				1504
#define ERROR_HTTP_DESTROY_BROWSER			1505
#define ERROR_HTTP_ADD_REQUEST_TO_BROWSER	1506
#define ERROR_HTTP_EMPTY_BROWSER			1507
#define ERROR_HTTP_ADD_BROWSER_TO_CLIENT	1508

#define ERROR_HTTP_SET_NAGLE_ALGORITHM		1509

#define ERROR_HTTP_MINI_PRINT_ALL_REQUESTS		1510
#define ERROR_HTTP_MINI_PRINT_ALL_RESPONSES		1511
#define ERROR_HTTP_MINI_PRINT_REQUEST			1512
#define ERROR_HTTP_MINI_PRINT_RESPONSE			1513

#define ERROR_HTTP_SET_ERROR_REPORTING_LEVEL	1514

#define ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_RESPONSES_TO_FILE			1515
#define ERROR_HTTP_WRITE_ALL_HTTP_REQUESTS_TO_FILE						1516
#define ERROR_HTTP_WRITE_ALL_HTTP_RESPONSES_TO_FILE						1517

#define ERROR_HTTP_GET_RESPONSE_BODY									1518

#define ERROR_WRITE_STRING_TO_FILE										1519

#define ERROR_PARSE_STRING												1520

#define ERROR_HTTP_GET_WHOLE_RESPONSE_BODY								1521

#define ERROR_HTTP_SET_CLIENT_IP_ADDRESS								1522

#define ERROR_HTTP_CLEANUP												1523

#define ERROR_CHECK_FILE_URI											1601
#define ERROR_FILE_WRITE_ACCESS											1602
#define ERROR_HTTP_DEBUG_FILE_URI_DOES_NOT_EXISTS						1603

#define ERROR_DEBUG_WRITE_NOT_OK										1641

#define ERROR_ROOT_DEBUG_DIRECTORY_NOT_SET_OK							1651

#define KEEP_ALIVE_CLOSE					1700

#define SIZE_OF_BUFFER					1024
#define SIZE_OF_COOKIE_JAR				8
#define SIZE_OF_HEADERS					16

#define RESPONSE_BUFFER_SIZE			8192 
#define REQUEST_BUFFER_SIZE				8192 
#define	DEFAULT_REQUEST_SIZE			8
#define	DEFAULT_SUCCESS_FAILURE_SIZE	8
#define	DEFAULT_REQUEST_SET_SIZE		8
#define DEFAULT_CONNECTION_HOLDER_SIZE	16

#define DEFAULT_HTTP_BROWSER_SIZE		16

#define MANUAL_COOKIES_SIZE				16

#define HTTP_RUN_NOT_USED				1800
#define HTTP_RUN_BAD					1801
#define HTTP_RUN_GOOD					1802

#define CHECK_STRING_FOUND				1
#define CHECK_STRING_NOT_FOUND			2
#define CHECK_STRING_UNDEFINED			3

#define PARSE_STRING_FOUND						4
#define PARSE_STRING_NOT_FOUND					5
#define PARSE_STRING_RESULT_STRING_TOO_SMALL	6

#define BANKING_OFF						0
#define BANKING_ON						1

#define COOKIE_PARSE_SUCCESS				100
#define COOKIE_PARSER_REACHED_END			101
#define COOKIE_MEMORY_ALLOCATION_FAILURE	102
#define COOKIE_PARSE_FAILURE				103
#define COOKIE_NO_FURTHER_PAIRS				104

#define	CONNECTION_INITIALISED				1
#define	CONNECTION_OPEN						2
#define CONNECTION_FORCED_SHUT				3

#define CONSUMPTION_END_OF_HEADER			1
#define CONSUMPTION_FAILURE					2
#define CONSUMPTION_END_OF_FILE				3
#define CONSUMPTION_ONGOING					4

#define SHOW_COMMUNICATIONS

#define RECEIVE_IOCTL_SOCKET_ERROR			-1
#define RECEIVE_MALLOC_ERROR				-2
#define RECEIVE_SOCKET_ERROR				-3
#define RECEIVE_TIMEOUT						-4
#define RECEIVE_NSPR_ERROR					-5

#define CONNECTION_WINDOWS_SOCKET			1
#define CONNECTION_NSPR_SOCKET				2

#define THIN_CLIENT_EXTRA_ARGS				4

/********************************************************************************
 *																				*
 *    This section contains declarations for all new structs.					*
 *																				*
 *******************************************************************************/


/**
 *	Holder for any headers which need to be added.
 */
typedef struct Header
{
	char*		type;
	char*		value;

}Header;


typedef struct StringHolder
{
	char**		strings;
	int			size;

}StringHolder;


typedef struct Cookie
{	
	//the name and value define the contents of the cookie.
	char*		name;
	char*		value;
	
	//date, expires, path and domain define when the cookie should be
	//used.
	char*		date;
	char*		expires;
	char*		path;
	char*		domain;
	
	//if this should only be used in secure connections.
	short		secure;

	double		diff_time;
	BOOL		diff_time_set;

}Cookie;


typedef struct CookieJar
{
	Cookie**	cookies;
	int			size;

}CookieJar;

typedef struct Holder
{
	unsigned char*	data;
	int		size;
	int		used;
	int		cursor;
}Holder;

typedef struct RequestSet
{
	int							size;		
	struct HttpRequest**		requests;

}RequestSet;

typedef struct HttpBrowserSet
{
	int						m_size;	
	struct HttpBrowser**	m_pp_http_browsers;
}HttpBrowserSet;

/**
 * Holds information relating to a socket.  Two socket models are supported.  For
 * normal (non-SSL) sockets, we use a standard WinSock socket.  For SSL, we use
 * NSS sockets, which are PRFileDesc.  This struct should be expanded if we port 
 * to Linux.  ConnectionHolders can be used and/or open.  Used means that they have
 * been allocated to a particular request, and therefore are unavailable to other
 * requests.  Open means that, as far as we know, this connection should be available
 * for writing to
 */
typedef struct ConnectionHolder
{
	//
	// The server destination
	//
	char *			destination;

	//
	// The server port
	//
	char *			port;

	//
	// If this connection is currently taken
	//
	int				used;

	//
	// If this connection is currently open
	//
	int				open;

	//
	// This tells us which type of socket we have.  If 0, we are using normal sockets, 
	// if 1, we are using
	//
	char			useSsl;

	//
	// This union contains the actual socket.
	//
	union connectionSocket_tag
	{		
		PRFileDesc *	sslSocket;
	}  connectionSocket;


	int				m_connection_number;
	int				m_transaction_number;

	char			m_enable_nagle_algorithm;

	int				m_http_error_reporting_level;

}ConnectionHolder;


/**
 * Struct for holding manually added cookie information to HttpRequests
 */
typedef struct ManualCookieHolder
{
	char*	name;
	char*	value;

}ManualCookieHolder;


/**
 * Struct for holding http request information.  We call it HttpRequest so
 * as not to get in a muddle with any of the other HttpRequest objects floating
 * around (notably Microsoft's and IBM's)
 *
 * There are two types of headers in this struct
 * 1 headers contains the headers explicitly added by the user using httpAddHeader.
 *   We would expect parameterised headers to be in here
 * 2 extraHeaders is a long string containing any others.  We would not expect
 *   parameterised headers here (though the user could use a nested in and add
 *   them
 */
typedef struct HttpRequest
{	
	//
	// Whether the request should store the server response 
	//
	int					banking;

	//
	// The char in the response at which its body starts
	//
	int					bodyStarts;

	//
	// Number of bytes read so far
	//
	int					bytesSoFar;

	//
	// Buffer for requests to use as temporary storage
	//
	char *				buffer;

	//
	// The request content
	//
	SE_STRING*			content_se_string;
	char*				content;
	int					total_content_string_size;
	int					total_request_string_size;
	BOOL				decoded_bad_xml_chars;
	unsigned char*		decoded_content;

	BOOL				decoded_bad_xml_chars_add_success;
	unsigned char*		decoded_content_add_success;

	BOOL				decoded_bad_xml_chars_add_failure;
	unsigned char*		decoded_content_add_failure;

	//
	// Any extra headers
	//
	char *				extraHeaders;

	//
	// Cookie values from the task which will definitely get passed to the server
	//
	char *				fixedCookies;

	//
	// The set of failures or successes defined for this request
	//
	StringHolder		failures;
	StringHolder		successes;

	Holder *			responseHeader;
	Holder *			responseBody;

	Holder *			request;

	//
	// The name of the host
	//
	char *				host;
	
	//array of "ManualCookieHolders".
	ManualCookieHolder**			manualCookieHolders;

	//
	// The http method (such as GET, PUT)
	//
	char *				method;
	char *				pseudoApiDesc;

	//
	// The HttpClient this belongs to
	//
	struct HttpClient *		pHttpClient;

	//
	// The port
	//
	char *				port;

	//
	// Required number of bytes to be read where entity is content length
	//
	int					requiredBytes;

	//
	// The resource
	// 
	char *				resource;

	//
	//
	//
	int					sizeOfHeaders;

	//
	// The Http version - should only be 1.0 or 1.1, currently
	//
	char *				version;

	//
	// Whether this request is actually being used at the moment
	//
	int					used;		

	char				m_use_ssl;
	SE_HANDLE*			m_engine;
	HANDLE*				m_handle;
	int					m_thread_num;
	int					m_run_ok;

	int					m_connection_number;
	int					m_transaction_number;
	
	BOOL				m_using_redirect;
	//BOOL				m_using_js_redirect;

}HttpRequest;

typedef struct httpResponse
{
	char *headers;
	char *body;
}HttpResponse;


typedef struct InternetAddress
{
	char*				destination;

	unsigned long		internet_address;

}InternetAddress;



/**
 * struct for holding HttpClient information
 */
typedef struct HttpClient
{	
	int							m_used_count;
	HANDLE						m_debug_semaphore_2;
	BOOL						m_debug_request_to_file;	
	BOOL						m_debug_response_to_file;
	HANDLE						m_debug_semaphore;

	//
	// Client IP Address
	//
 	int			clientIPAddress;


	CookieJar	cookieJar;

	HttpRequest *lastRequest;
	
	//HttpResponse lastResponse;
	//int lastResponseHeadersSize;
	//int lastResponseBodySize;
	
	char *lastRequestDescription;

	int logLevel;
	void *logFile;

	int loggingUser;
	BOOL logToFile;
	BOOL filePerUser;
	BOOL logUser;
	BOOL logClient;
	BOOL logRequest;
	BOOL logRequestHeaders;
	BOOL logResponse;
	BOOL logResponseHeaders;
	unsigned int truncation;


	//
	// Holds the requests put into this client
	//
	//RequestHolder	requestHolder;

	int banking;

	//
	// Proxy name
	//
	char *		proxyName;

	//
	// Proxy port
	//
	char *		proxyPort;

	//
	// print all request headers
	//
	char			printRequests;

	//
	// print all response headers
	// 00000000 - don't print anything	
	// 00000001 - print all headers and no bodies
	// 00000002 - print all headers and bodies
	//
	char			printResponses;

	//
	// This contains all the HttpRequests allocated by this client
	//
	RequestSet	*	requestSet;

	HttpBrowserSet*			m_p_http_browser_sets;	

	//
	// number of times to retry to establish a connection (default = 1, that
	// is, one retry attempt will be made per connection)
	//
	int			retries;

	ConnectionHolder **		connectionHolders;
	int						connectionHolderSize;
	
	//
	// connection timeout
	//
	int						timeout;


	//
	// In httpRunStoredRequests, we need to pass the client and handle into
	// a thread function, so for convenience we include the pointer to the
	// engine handle in here
	//
	SE_HANDLE*				handle;		
		
	int						m_client_connection_number;

	char					m_enable_nagle_algorithm;

	char					m_mini_print_all_requests;
	char					m_mini_print_all_responses;

	int						m_http_error_reporting_level;

	char*					m_client_ip_address;

	signed char**			m_pp_redirects;
	signed char**			m_pp_redirects_host;
	signed char**			m_pp_redirects_port;
	signed int				m_redirects_capacity;
	signed int				m_redirects_count;

	/*signed char**			m_pp_js_dynamic_urls;
	signed int*				m_p_js_dynamic_urls_sizes;
	signed int				m_js_dynamic_urls_capacity;
	signed int				m_js_dynamic_urls_count;*/

}HttpClient;

typedef struct HttpBrowser
{
	HttpClient*						m_p_http_client;
	struct HttpRequest**			m_pp_http_requests;	
	int								m_size;
	int								m_used;	
}HttpBrowser;

typedef struct LogData
{
	int user;
	HttpClient *client;
} LogData;


/********************************************************************************
 *                                                                              *
 *             This sections contains any global variables                      *
 *                                                                              *
 *******************************************************************************/


/**
 * This is the ssl directory.  This should only be set when loading the DLL
 * and NEVER subsequently altered.  If NULL, no NSPR SSL functions can be
 * called, and an error should always be flagged if the task has one.
 *
 * By default, the ssl directory is NULL
 */
char*						m_scapa_http_root_debug_directory;
char*						sslDirectory;
CRITICAL_SECTION			m_critical_section;
CRITICAL_SECTION			m_print_critical_section;
static char*				m_EMPTY_SCAPA_STRING = "__EMPTY_SCAPA_STRING__";

/********************************************************************************
 *																				*
 *    The following functions are the direct counterparts of connector calls	*
 *																				*
 *******************************************************************************/
SE_INT			httpAddFailure( SE_HANDLE *		handle, 
							    HttpRequest *	pHttpRequest,
								SE_STRING*		se_failure,
								char *			failure );

SE_INT httpAddManualCookie(SE_HANDLE*		handle,
						   HttpRequest*		pHttpRequest,
						   char*			name,
						   char*			value);

SE_INT			httpAddSuccess( SE_HANDLE *		handle, 
							    HttpRequest *	pHttpRequest,
								SE_STRING*		se_success,
								char *			success );

SE_INT httpCloseKeepAliveSockets(SE_HANDLE*		handle,
								 char *			methodDesc,
								 LogData		logData,
								 HttpClient*	pHttpClient);

SE_INT httpCreateBrowser(SE_HANDLE*		handle,
						 HttpClient*	p_http_client,
						 HttpBrowser**	pp_http_browser);

HttpBrowser* getHttpBrowser(SE_HANDLE*		handle,
							HttpClient*		p_http_client);

HttpBrowser* getExistingHttpBrowser(SE_HANDLE*		handle,
									HttpClient*		p_http_client);

HttpBrowser* createHttpBrowser(SE_HANDLE* handle);

SE_INT addHttpBrowserToClient(SE_HANDLE*		handle,
							  HttpBrowser*		p_http_browser,
							  HttpClient*		p_http_client);

SE_INT httpRunBrowser(SE_HANDLE*			handle,
					  char*					methodDesc, 
					  LogData	logData,
					  HttpBrowser*			p_http_browser,
					  int					max_num_of_threads);

void go_thread_crazy(void* args);

SE_INT httpDestroyBrowser(SE_HANDLE*			handle,
						  char *				methodDesc,
						  LogData	logData,
						  HttpBrowser**			p_http_browser);

SE_INT httpAddRequestToBrowser(SE_HANDLE*		handle,
							   HttpBrowser*		p_http_browser,
							   HttpRequest*		p_http_request,
							   char				use_ssl);

SE_INT httpEmptyBrowser(SE_HANDLE*		handle,
						HttpBrowser*	p_http_browser);

SE_INT httpCreateClient(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient** ppHttpClient);

SE_INT			httpCreateRequest( SE_HANDLE *			handle,
								   char *				methodDesc,
								   LogData	logData,
								   HttpClient *			pHttpClient,
								   char *				host,
								   char *				port,
								   char *				method,
								   char *				resource,
								   char *				fixedCookies,
								   char *				headers,								   
								   char*				content,
								   SE_STRING*			content_se_string,
								   char *				version,
								   HttpRequest **		ppHttpRequest );


SE_INT			httpDestroyClient( SE_HANDLE * handle,
								   HttpClient * pHttpClient );

SE_INT			httpDestroyRequest( SE_HANDLE *			handle,
									char *				methodDesc,
									LogData	logData,
									HttpRequest **		ppHttpRequest );

SE_INT			httpEmptyCookieJar( SE_HANDLE *		handle,
								    HttpClient *	pHttpClient );

SE_INT			httpParseResponse( SE_HANDLE *		handle,
								   char*			methodDesc,
								   LogData			logData,
								   HttpRequest *	pHttpRequest,
								   char *			start,
								   char *			finish,
								   int				occurrence,
								   SE_STRING *		resultString,
								   BOOL				is_oracle_forms_mode);

SE_INT			httpParseLastResponse(	SE_HANDLE*			handle,
										char*				methodDesc,
										LogData logData,
										HttpClient*			client,
										char*				start, 
										char*				finish,
										int					occurrence,
										SE_STRING*			result);

SE_INT			httpGetLastResponse(	SE_HANDLE*			handle,
										char*				methodDesc,
										LogData logData,
										HttpClient*			client,
										BOOL				includeHeaders,
										SE_STRING*			result);


SE_INT			httpURLEncode(	SE_HANDLE*			handle,
								LogData logData,
								char*				source,
								BOOL				url,
								SE_STRING*			result);

SE_INT			httpURLDecode(	SE_HANDLE*			handle,
								LogData logData,
								char*				source,
								SE_STRING*			result);

SE_INT			getStringLength(SE_HANDLE*			handle,
								LogData logData,
								char*				source,
								SE_STRING*			result);

SE_INT			addNumericStrings(	SE_HANDLE*			handle,
									LogData logData,
									char*				source1,
									char*				source2,
									SE_STRING*			result);

SE_INT			httpPrintAllRequests( SE_HANDLE *		handle,
									  HttpClient *		pHttpClient );

SE_INT			httpPrintAllResponses( SE_HANDLE *		handle,
									  HttpClient *		pHttpClient,
									  char				printBody );

SE_INT			httpPrintRequest( SE_HANDLE *		handle,
								  HttpRequest *	pHttpRequest );

SE_INT			httpPrintResponse( SE_HANDLE *		handle,
								   HttpRequest *	pHttpRequest,
								   char				printBody );

SE_INT			httpRunRequest( SE_HANDLE *			handle,
							    char *				methodDesc,
								LogData logData, 
							    char				useSsl,
								HttpRequest *		pHttpRequest );

SE_INT			httpSetProxy( SE_HANDLE *		handle,
							  HttpClient *		pHttpClient,
							  char *			proxy,
							  char *			port );

SE_INT			httpSetRetries( SE_HANDLE *		handle,
							    HttpClient *	pHttpClient,
							    int				retries );

SE_INT			httpSetTimeout( SE_HANDLE *		handle,
							    HttpClient *	pHttpClient,
							    int				timeout );

SE_INT			printString( SE_HANDLE * handle,
							 SE_STRING * text );

SE_INT writeStringToFile(SE_HANDLE*		handle,
						 char*			text);

SE_INT			setString( SE_HANDLE *		handle,
						   SE_STRING *		target,
						   char *			value );

SE_INT httpSetNagleAlgorithm(SE_HANDLE*		handle,
							 HttpClient*	p_http_client,
							 char			enable);

SE_INT httpMiniPrintAllRequests(SE_HANDLE*		handle,
								HttpClient*		p_http_client);

SE_INT httpMiniPrintAllResponses(SE_HANDLE*		handle,
								 HttpClient*	p_http_client);

SE_INT httpMiniPrintRequest(SE_HANDLE*		handle,
							HttpRequest*	pHttpRequest);

SE_INT httpMiniPrintResponse(SE_HANDLE*		handle,
							 HttpRequest*	pHttpRequest);

SE_INT httpSetErrorReportingLevel(SE_HANDLE*		handle,
								  HttpClient*		p_http_client,
								  int				level);

SE_INT httpWriteAllHTTPRequestsResponsesToFile(SE_HANDLE*		handle,
											   HttpClient*		p_http_client,
											   char*			file_uri);

SE_INT httpWriteAllHTTPRequestsToFile(SE_HANDLE*		handle,
									  HttpClient*		p_http_client,
									  char*				file_uri);

SE_INT httpWriteAllHTTPResponsesToFile(SE_HANDLE*		handle,
									   HttpClient*		p_http_client,
									   char*			file_uri);

SE_INT httpGetResponseBody(SE_HANDLE*			handle,
						   HttpRequest*			p_http_request,
						   SE_STRING*			p_result_string);

SE_INT httpGetWholeResponseBody(SE_HANDLE*			handle,
								HttpRequest*		p_http_request,
								SE_STRING*			p_result_string);

SE_INT httpCleanup(SE_HANDLE* handle,
				   HttpClient* pHttpClient);

SE_INT parseString(SE_HANDLE*		p_handle,
				   char*			p_search_me,
				   char*			p_start,
				   char*			p_finish,
				   int				occurrence,
				   SE_STRING*		p_result);

/*******************************************************************************
 *
 * The following functions are used by the connector calls, but are not declared
 * in the connector
 *
 *******************************************************************************/

SE_INT writeHTTPRequestToFile(SE_HANDLE*		handle,
							  HttpRequest*		p_http_request,
							  BOOL				is_response);

SE_INT writeHTTPResponseToFile(SE_HANDLE*		handle,
							   HttpRequest*		p_http_request);

SE_INT setRootDebugDirectory(SE_HANDLE*			handle,
							 HttpClient*		p_http_client,
							 char*				file_uri);

SE_INT checkFileURI(SE_HANDLE*		handle,
					HttpClient*		p_http_client,
					char*			file_uri);

int				addConnectionHolder( SE_HANDLE *		handle,
									 HttpClient *		pHttpClient,
									 ConnectionHolder *	pConnectionHolder );

SE_INT			addCookieToJar( SE_HANDLE *		handle,
								HttpClient *	pHttpClient,
								char *			host,
								char *			partHeader );

SE_INT			addCookieToClient( SE_HANDLE *		handle,
								   HttpClient *		pHttpClient,
								   Cookie *			pCookie );

SE_INT			addRequestToClient( SE_HANDLE *		handle,
									HttpRequest *	pHttpRequest, 
									HttpClient *	pHttpClient );

SE_INT			anyCookieMatches( SE_HANDLE *	handle,
								  HttpClient *	pHttpClient,
								  HttpRequest *	pHttpRequest );

SE_INT			checkFailure( SE_HANDLE *		handle,
							  HttpRequest *	pHttpRequest );

SE_INT			checkReturnState( SE_HANDLE *			handle,
								  char *				methodDesc,
								  LogData	logData,
								  HttpRequest *			pHttpRequest,
								  int					printError );

SE_INT			checkString( HANDLE* handle,
							char *			response, 
							  StringHolder	stringHolder );

SE_INT			checkSuccess( SE_HANDLE *		handle,
							  HttpRequest *	pHttpRequest );

void			clearBuffers( HttpRequest *		pHttpRequest );

void			clearManualCookies( HttpRequest *	pHttpRequest );

SE_INT			closeConnection( SE_HANDLE *		handle,
								 char *				methodDesc,
								 LogData			logData,
								 ConnectionHolder *	pConnectionHolder);

SE_INT closeKeepAliveSockets(SE_HANDLE*		handle,
							 char *			methodDesc,
							 LogData		logData,
							 HttpClient*	pHttpClient);

SE_INT freeupCloseConnectionHolder( SE_HANDLE*				handle,
								  ConnectionHolder*		pConnectionHolder);

SE_INT			consumeAttribute( SE_HANDLE *		handle, 
								  Cookie *			cookie, 
								  char *			partHeader, 
								  int *				current );

SE_INT			consumeHeaderLine( SE_HANDLE *			handle,
								   char *				methodDesc,
								   LogData	logData,
								   HttpRequest *		pHttpRequest,
								   ConnectionHolder *	pConnectionHolder );

SE_INT			consumeNameValue( SE_HANDLE *		handle, 
								  Cookie *			cookie, 
								  char *			partHeader, 
								  int *				current );

SE_INT			consumePair( SE_HANDLE *		handle, 
							 Cookie *			pCookie, 
							 char *				partHeader, 
							 int *				current,
							 int				isCookieName );

SE_INT			consumeSetCookie( SE_HANDLE *		handle, 
								  Cookie *			cookie, 
								  char *			partHeader, 
								  int *				current );

void			consumeWhitespace( char *		partHeader,
								   int *		current );

SE_INT			consumeChar( char * destination, int * cursor, char ch );

SE_INT			consumeCRLF( char * destination, int * cursor );

SE_INT			consume256( char * destination, int * cursor );

void			convertToLower( char *			string );

ConnectionHolder *	createConnectionHolder( SE_HANDLE *		handle,
											HttpClient *	pHttpClient,
											char *			destination,
											char *			port,
											char			useSsl );

Cookie *		createCookie( char * host );

Holder *		createHolder( SE_HANDLE *		handle,
							  int				size );

HttpClient*	createHttpClient(SE_HANDLE*	handle, char* methodDesc, LogData logData);

HttpRequest *	createHttpRequest( SE_HANDLE * handle );

SE_INT storeLastResponse(	SE_HANDLE *handle, 
							HttpClient *client, 
							HttpRequest *request);

SE_INT storeLastRequest(	SE_HANDLE *handle, 
							char *methodDesc,
							LogData logData,
							HttpClient *client, 
							HttpRequest **request);

void clearLastResponse(	SE_HANDLE *handle,
						HttpClient *client,
						char *description);

void clearLastRequest(	SE_HANDLE *handle,
						char *methodDesc,
						LogData logData,
						HttpClient *client);

void setLogFolder(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient*	pHttpClient, char* logFolder);

SE_INT			createNsprSocket( SE_HANDLE *			handle,
								  char *				methodDesc,
								  LogData				logData,
								  HttpClient *			pHttpClient,
								  ConnectionHolder *	pConnectionHolder,
								  HttpRequest*			pHttpRequest);

SE_INT createTunnel(SE_HANDLE*			handle, 
					char *				methodDesc,
					LogData				logData,
					HttpClient*			pHttpClient,
					ConnectionHolder*	pConnectionHolder,
					PRNetAddr*			pNetAddr,
					PRFileDesc*			pSocket,
					HttpRequest*		pHttpRequest);

void			destroyCookie( Cookie * pCookie );

SE_INT			destroyRequest( SE_HANDLE *				handle,
								HttpRequest *			pHttpRequest );

SE_INT			httpDestroyResponse(	SE_HANDLE *	handle,
										HttpResponse * response);

SE_INT			determineEntityType( SE_HANDLE *			handle,
									 char *					methodDesc,
									 LogData	logData,
									 HttpRequest *			pHttpRequest );

void			displayCookieJar( HttpClient *	pHttpClient );


SE_INT			formulateContent( HttpRequest *		pHttpRequest,
								  int				writing );

SE_INT			formulateCookies( SE_HANDLE *			handle,
								  HttpRequest *			pHttpRequest,
								  int					writing );

SE_INT			formulateExtraHeaders( HttpRequest *		pHttpRequest,
									   int					writing );

SE_INT			formulateHost( HttpRequest *		pHttpRequest,
							   int					writing );

SE_INT			formulateRequest( SE_HANDLE *		handle,
								  HttpRequest *		pHttpRequest,
								  int				writing );

SE_INT			formulateStartLine( HttpRequest	*	pHttpRequest,
									int				writing );

SE_INT			freeConnectionHolder( ConnectionHolder *		pConnectionHolder );

void			freeCookie( Cookie * cookie );

int				getCookiesSize( HttpClient *	pHttpClient );

ConnectionHolder *	getConnectionHolder( SE_HANDLE *	handle,
									     HttpClient *	pHttpClient,
										 char *			destination,
										 char *			port,
										 char			useSsl );

ConnectionHolder *	getExistingConnectionHolder( HttpClient *	pHttpClient,
												 char *			destination,
												 char *			port,
												 char			useSsl);

HttpRequest *	getExistingHttpRequest( SE_HANDLE *		handle,
										HttpClient *	pHttpClient );

HttpRequest *	getHttpRequest( SE_HANDLE *	handle,
								HttpClient *	pHttpClient );

SE_INT			getManualCookiesSize( HttpRequest *			pHttpRequest );

SE_INT			handleConnection( SE_HANDLE *			handle, 
								  char *				methodDesc,
								  LogData	logData,
								  HttpClient *			pHttpClient,
								  HttpRequest *			pHttpRequest,
								  ConnectionHolder *	pConnectionHolder );

SE_INT			handleChunkedConnection( SE_HANDLE *			handle,
										 char *					methodDesc,
										 LogData	logData,
										 HttpRequest *			pHttpRequest,
										 ConnectionHolder *		pConnectionHolder );

SE_INT			handleContentLength( SE_HANDLE *			handle,
									 char *					methodDesc,
									 LogData	logData,
									 HttpRequest *			pHttpRequest,
									 ConnectionHolder *		pConnectionHolder );

SE_INT			handleUnknownConnection( SE_HANDLE *			handle,
										 char *					methodDesc,
										 LogData	logData,
										 HttpRequest *			pHttpRequest,
										 ConnectionHolder *		pConnectionHolder );

SE_INT			isIPAddress( char * destination );

int				keepConnectionAlive(SE_HANDLE*		handle,
									const char*		big_string);

int				keepConnectionClose(SE_HANDLE*		handle,
									const char*		big_string);

int loadJavaConnector(SE_HANDLE* p_engine_handle);

SE_INT			lookForCookies( SE_HANDLE *			handle,
							    HttpClient *		pHttpClient,
								HttpRequest *		pHttpRequest);

SE_INT parseResponse(SE_HANDLE*		handle,					 
					 char*			start,
					 char*			finish,
					 int*			occurrence,
					 SE_STRING*		resultString,
					 char*			search_this_string,
					 int*			p_result_size_required);

SE_INT			prepareSocket( SE_HANDLE *			handle, 
							   char *				methodDesc,
							   LogData				logData,
							   HttpClient *			pHttpClient,
							   ConnectionHolder *	pConnectionHolder,
							   HttpRequest*			pHttpRequest);

void			printCookie( Cookie * pCookie );

void			printHttpStatus( char *		array,
								 int		size,
								 int		httpStatus );

SE_INT			readChunkSize( SE_HANDLE *			handle,
							   Holder *				pHolder,
							   int *				size );


SE_INT			receiveData( SE_HANDLE *			handle, 
							 char *					methodDesc,
							 LogData	logData,
							 HttpClient *			pHttpClient,
							 Holder *				pHolder, 
							 ConnectionHolder *		pConnectionHolder,
							 int					unknown);

SE_INT			receiveHeader( SE_HANDLE *			handle,
							   char *				methodDesc,
							   LogData	logData,
							   HttpRequest *		pHttpRequest, 
							   ConnectionHolder *	pConnectionHolder );

SE_INT			receiveSslData( SE_HANDLE *			handle,
							    char *				methodDesc,
								LogData	logData,
							    HttpClient *		pHttpClient,
							    Holder *			pHolder,
								ConnectionHolder *	pConnectionHolder,
								int					unknown);

SE_INT			runRequest( SE_HANDLE *			handle,
						    char *				methodDesc,
							LogData logData,
							HttpClient *		pHttpClient,
							HttpRequest *		pHttpRequest,
							char				useSsl);

SE_INT			scrollThroughChunk( SE_HANDLE *		handle,
									Holder *		pHolder,
									int				chunkSize );

void			setSslDirectory();

PRFileDesc *	setupSSLSocket( SE_HANDLE *			handle,
							    char *				methodDesc,
								LogData				logData,
								HttpClient *		pHttpClient,
								ConnectionHolder *	pConnectionHolder,
								PRNetAddr*			pNetAddr,
								HttpRequest*		pHttpRequest);

SE_INT			shouldConnectionBeClosed( SE_HANDLE *	handle,
										  HttpRequest *	pHttpRequest );

SE_INT			shouldWeSendCookie( SE_HANDLE *			handle,
								    HttpRequest *		pHttpRequest,
								    Cookie *			pCookie );

SE_INT			storeHeader( SE_HANDLE * handle,
							 HttpRequest *	pHttpRequest );

SE_INT decodeBadXMLCharacters(SE_HANDLE*	handle,
							  char*			data,
							  SE_STRING*	data_se_string,
							  HttpRequest*	p_http_request);

/*****************************************************************************
 *
 * Additional SSL Connector functions
 *
 *****************************************************************************/


SECStatus		_sslAuthCertificate( void *			arg, 
									 PRFileDesc *	socket, 
									 PRBool			checksig, 
									 PRBool			isServer );

SECStatus		_sslBadCertHandler( void *			arg, 
									PRFileDesc *	socket ); 

SECStatus		_sslHandshakeCallback( PRFileDesc *		socket, 
									   void *			arg );


SECStatus		_sslGetClientAuthData( void *							arg,
									   PRFileDesc *						socket,
									   struct CERTDistNamesStr *		caNames,
									   struct CERTCertificateStr **		pRetCert,
									   struct SECKEYPrivateKeyStr **	pRetKey );

char *			_sslPassword( PK11SlotInfo *		info, 
							  PRBool				retry, 
							  void *				arg );

#ifndef REDIRECT_SIZE
#define REDIRECT_SIZE 100
#endif

/*#ifndef JS_SIZE
#define JS_SIZE 25
#endif

#ifndef JS_STRING_SIZE
#define JS_STRING_SIZE 50
#endif*/

BOOL CheckResponseForRedirect(void*					p_engine,
							  const HttpRequest*	p_http_request);

BOOL UseRedirect(void*				p_engine,
				 HttpRequest*		p_http_request,
				 char*				p_use_ssl);

/*BOOL CheckResponseForDynamicJS(void*				p_engine,
							   HttpRequest*			p_http_request);*/

#endif  // __HTTP__