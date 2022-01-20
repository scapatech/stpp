#ifndef __WEB__
#define __WEB__

#include <direct.h>
#include <io.h>	
#include <time.h>
#include <stdio.h>
#include <stdarg.h>
#include <process.h>
#include "nss.h"
#include "prio.h"
#include "PRErrors.h"
#include "system.h"
#include "component.h"
#include "engineutils.h"
#include <windows.h>
#include <winnt.h>
#include <sspi.h>
#include <Lmcons.h>

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

#define WEB_CREATE_CLIENT				1
#define WEB_DESTROY_CLIENT				2
#define WEB_LOGGING						3
#define WEB_GET							4
#define WEB_POST						5
#define WEB_DELETE						6
#define WEB_PUT							7
#define WEB_PATCH						8

#define WEB_SET_COOKIE					10
#define WEB_SET_PROXY					11
#define	WEB_SET_RETRIES					12
#define WEB_SET_TIMEOUT					13
#define WEB_SET_NAGLE_ALGORITHM			14
#define WEB_SET_CLIENT_IP_ADDRESS		15
#define	WEB_EMPTY_COOKIE_JAR			16
#define WEB_CLOSE_KEEP_ALIVE_SOCKETS	17
#define WEB_SET_VALID_RESPONSE_CODES	18
#define WEB_LOG							19
#define WEB_TLOG						20
#define WEB_REDIRECT					22
#define WEB_SET_USER					23
#define WEB_CONFIGURE_KEEPALIVE			24
#define WEB_SET_CERTS_NICKNAME			25

#define WEB_GET_RESPONSE				30
#define WEB_PARSE_RESPONSE				31
#define WEB_VALIDATE_RESPONSE			32
#define WEB_PARSE_RESPONSE_REGEX		33
#define WEB_PARSE_RESPONSE_JSON			34

#define ITSM_BACKCHANNEL_POST_EXTRA_PARAMS	38
#define ITSM_BACKCHANNEL_GET_EXTRA_PARAMS	39
#define ITSM_BACKCHANNEL_GET				40
#define ITSM_BACKCHANNEL_POST				41

#define ITSM_VALIDATION_MODE			45

#define STRING_PRINT					500
#define STRING_SET						501
#define STRING_GET_LENGTH				502
#define STRING_ADD_NUMERICS				503
#define STRING_URL_ENCODE				50
#define STRING_URL_DECODE				51
#define STRING_PARSE					52
#define STRING_BASE64_ENCODE			53
#define STRING_BASE64_DECODE			54
#define STRING_JSON_QUERY				55
#define STRING_REPLACE_CHAR				3001
#define STRING_GET_CHAR					3002
#define STRING_PARSE_REGEX				3004
#define STRING_EXTRACT					3005
#define STRING_REPLACE					3006
#define STRING_GENERATE_GUID			3008

#define STPPDB_SET_PROPERTY				3007

#define TIME_GET_CURRENT				3009
#define TIME_GET_CURRENT_UNIX			3010
#define TIME_GET_CURRENT_UNIX_MILLIS	3011

#define FILE_CREATE						3012
#define FILE_DELETE						3013

#define SLEEP							3014

#define JAVA_STARTUP						100
#define JAVA_START_LOOP						99
#define JAVA_END_MAIN_LOOP_ON_FIRST_FAIL	666
#define JAVA_MEMORY_SAVING_OFF				89
#define JAVA_MEMORY_SAVING_ON				88
#define	JAVA_GARBAGE_COLLECTION				87
#define	JAVA_CALL_STATIC_OBJECT_FUNCTION	43
#define	JAVA_CONVERT_STRING_SCAPA2JAVA		86
#define JAVA_CONVERT_STRING_JAVA2SCAPA		777
#define	JAVA_CLEANUP						47

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

#define SE_STRING_CHARS(p) ((*(SE_STRING *)(p)).data)
#define SE_STRING_SIZE(p) ((*(SE_STRING *)(p)).size)

#define LOG_ERROR		0x00000000
#define LOG_WARNING		0x00000001
#define LOG_INFO		0x00000002
#define LOG_VERBOSE		0x00000003
#define LOG_DEBUG		0x00000004
#define LOG_LOG			0x00000099
#define LOG_STPPDB		0x00000999
#define LOG_LOG_SE		0x00009999

#define ENTITY_UNKNOWN					0
#define ENTITY_CONTENT_LENGTH			1
#define ENTITY_CHUNKED					2
#define	ENTITY_NO_BODY					3

#define CONNECTION_CLOSED_BY_SERVER		1701
#define UNEXPECTED_CHUNK_STRUCTURE		1702
#define CONNECTION_STALE				1703

#define SIZE_OF_COOKIE_JAR				8

#define RESPONSE_BUFFER_SIZE			8192 
#define REQUEST_BUFFER_SIZE				8192 
#define	DEFAULT_REQUEST_SIZE			8
#define	DEFAULT_REQUEST_SET_SIZE		8
#define DEFAULT_CONNECTION_HOLDER_SIZE	16

#define HTTP_RUN_NOT_USED				1800
#define HTTP_RUN_BAD					1801
#define HTTP_RUN_GOOD					1802

#define PARSE_STRING_FOUND						4
#define PARSE_STRING_NOT_FOUND					5
#define PARSE_STRING_RESULT_STRING_TOO_SMALL	6

#define BANKING_OFF						0
#define BANKING_ON						1

#define CONSUMPTION_END_OF_HEADERS			1
#define CONSUMPTION_END_OF_FILE				3
#define CONSUMPTION_ONGOING					4

#ifndef NEW_STRING_TOO_SMALL
#define NEW_STRING_TOO_SMALL	-2
#endif

#ifdef LINUX
#define __declspec(dllexport)
#define __declspec(dllexport)
#define HANDLE void*
#endif

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

typedef SE_INT (*Java_Connector_SE_ComponentInitialiseProcedure_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
typedef SE_INT (*Java_Connector_SE_ComponentExecuteProcedure_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);
typedef SE_INT (*Java_Connector_SE_ComponentFinaliseProcedure_t)(SE_HANDLE *handle, SE_INT method, SE_BYTE *special, SE_INT n_argument, SE_REFER *arguments);

typedef struct Cookie
{	
	//the name and value define the contents of the cookie.
	char*		name;
	char*		value;
	
	int			version;

	//date, expires, path and domain define when the cookie should be used.
	char*		date;
	char*		path;
	char*		domain;
	char*		expires;		// Expiry datetime in original string format
	time_t		expiryTime;		// Expiry datetime as UTC time

	//if this should only be used in secure connections.
	short		secure;
} Cookie;

typedef struct CookieJar
{
	Cookie**	cookies;
	int			size;

} CookieJar;

typedef struct Holder
{
	unsigned char*	data;
	int		size;
	int		used;
	int		cursor;
} Holder;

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
	char*	destination;	// The server 
	char*	port;			// The port
	char	useSsl;
	BOOL	enableNagleAlgorithm;
	BOOL	connected;
	BOOL	inUse;			
	
	union connectionSocket_tag
	{		
		PRFileDesc* sslSocket;
	} connectionSocket;

	int		transactionCount;
	int		maxTransactions;
	time_t	connectionTime;
	time_t	maxConnectionTime;
	
	PRErrorCode	nsprerr;
}ConnectionHolder;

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
	struct HttpClient* pHttpClient;	// The HttpClient to which this request belongs

	char* pseudoApiDesc;

	char* host;
	char* port;
	char* method;	// The http method (such as GET, PUT)
	char* resource;
	char* cookies;
	char* version;

	int	banking;	// Whether the request should store the server response 

	char* headers;

	// The request content
	char*	content;
	int		contentLen;
	char*	contentType;
	
	char*	loggableContent;		// We cache the unprocessed request content if it contains binary data (Content-Type=application/octet-stream). The binary data should should be Base64 encoded (by Scapa), and is thus printable (loggable). 
	char*	loggableContentNote; 

	Holder* request;
	Holder* responseHeader;
	Holder* responseBody;

	char* responseStatus;
	int responseCode;
	char* responseContentType;
	BOOL headersParsed;
	BOOL gunzipped;
	BOOL dechunked;

	int requiredBytes;	// Required number of bytes to be read where entity is content length
	int used;			// Whether this request is actually being used at the moment

	BOOL	secure;

	char	m_use_ssl;
	int		m_thread_num;
	int		m_run_ok;
	BOOL	m_using_redirect;

	char*	transactionLogged;
} HttpRequest;

typedef struct httpResponse
{
	char *headers;
	char *body;
} HttpResponse;

typedef struct HttpClient
{
	ConnectionHolder**	connectionHolders;
	int					connectionHolderSize;

	CookieJar	cookieJar;

	HttpRequest* rqust;

	char* proxyName;
	char* proxyPort;

	int banking;
	int	retries;
	int	timeout;

	char*	sslNickname;

	BOOL	autoAuthenticate;
	char*	userName;
	char*	userDomain;
	char*	userPassword;
	
	BOOL	enableNagleAlgorithm;
	char*	clientIPAddress;

	int			keepAliveMaxTransactions;
	long long	keepAliveTimeout;

	signed char**	redirects;
	signed char**	redirectsHost;
	signed char**	redirectsPort;
	signed int		redirectsCapacity;
	signed int		redirectsCount;

	int				logLevel;
	char*			logFile;
	int				loggingUser;
	BOOL			logToFile;
	BOOL			logToCBE;
	BOOL			logFilePerUser;
	BOOL			logUser;
	BOOL			logClient;
	BOOL			logRequest;
	BOOL			logRequestHeaders;
	BOOL			logResponse;
	BOOL			logResponseHeaders;
	unsigned int	logTruncationCBE;
	unsigned int	logTruncationFile;

	FILE* logStream;

	BOOL			itsmValidationMode;

	char*			validHttpResponseCodes;

}HttpClient;

typedef struct LogData
{
	int user;
	HttpClient *client;
}LogData;

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

extern SE_XLibrary engineutils;
extern BOOL engineUtilsLoaded;
extern SE_TRACE_HOST SE_TraceHost;

extern SYSTEMTIME startupTime;
extern char* wrapperLogFile;
extern char* host;
extern char* sslDirectory;
extern PSecurityFunctionTable pSFT;

CRITICAL_SECTION	loggingCriticalSection;
CRITICAL_SECTION	m_critical_section;
CRITICAL_SECTION	m_print_critical_section;
CRITICAL_SECTION	m_helper_critical_section;
CRITICAL_SECTION	m_time_critical_section;

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

SE_INT	webCreateClient(					SE_HANDLE* engine, char* methodDesc, LogData logData, HttpClient** ppHttpClient);

SE_INT	webDestroyClient(					SE_HANDLE* engine, HttpClient* pHttpClient);

SE_INT	webConfigureRequest(				SE_HANDLE* engine, char* methodDesc, LogData logData, struct HttpClient* pHttpClient, char* host, char* port, char* method, char* resource, char* headers, char* content, char* version, HttpRequest** ppHttpRequest);

SE_INT	webRunRequest(						SE_HANDLE* handle, char* methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest);

SE_INT	runRequest(							SE_HANDLE* engine, char* methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest, PRErrorCode* nsprerr, char** customError);

SE_INT	httpSetProxy(						SE_HANDLE* engine, HttpClient* pHttpClient, char* proxy, char* port);

SE_INT	httpSetRetries(						SE_HANDLE* engine, HttpClient* pHttpClient, int retries);

SE_INT	httpSetTimeout(						SE_HANDLE* engine, HttpClient* pHttpClient, int timeout);

SE_INT	httpSetValidResponseCodes			(SE_HANDLE* handle, HttpClient* pHttpClient, char* validCodes);

SE_INT	httpSetNagleAlgorithm(				SE_HANDLE* engine, HttpClient* p_http_client, BOOL enable);

SE_INT	httpParseLastResponse(				SE_HANDLE* engine, char* methodDesc, LogData logData, HttpClient* client, char* start, char* finish, int occurrence, SE_STRING* result);

SE_INT	httpParseLastResponseRegex(			SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* regex, int occurrence, char** resultBuffers, int* resultBufferSizes, int groupCount);

SE_INT	httpParseLastResponseJSON(			SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* query, SE_STRING* result);

SE_INT	parseStringRegex2(					SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, char* searchString, char* regex, int occurrence, char** resultBuffers, int* resultBufferSizes, int groupCount);

SE_INT	httpGetLastResponse(				SE_HANDLE* engine, char* methodDesc, LogData logData, HttpClient* client, BOOL includeHeaders, SE_STRING* result);

SE_INT	getLastResponse(					SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* client, BOOL includeHeaders, char** result);

SE_INT	httpValidateLastResponse(			SE_HANDLE* engine, char* methodDesc, LogData logData, HttpClient* client, char* validationString, BOOL matchMeansSuccess);

SE_INT	validateBackChannelResponse(		SE_HANDLE* engine, char* methodDesc, LogData logData, HttpClient* client);

SE_INT	httpURLEncode(						SE_HANDLE* engine, char* methodDesc, LogData logData, char* source, BOOL url, SE_STRING* result);

SE_INT	httpURLDecode(						SE_HANDLE* engine, char* methodDesc, LogData logData, char* source, SE_STRING* result);

SE_INT httpBase64Encode(					SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, SE_STRING* result);

SE_INT httpBase64Decode(					SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, SE_STRING* result);

SE_INT httpJSONQuery(						SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, char* query, SE_STRING* result);

SE_INT	getStringLength(					SE_HANDLE* engine, LogData logData, char* source, SE_STRING* result);

SE_INT	addNumericStrings(					SE_HANDLE* engine, LogData logData, char* source1, char* source2, SE_STRING* result);

SE_INT	httpEmptyCookieJar(					SE_HANDLE* engine, HttpClient* pHttpClient);

SE_INT	setString(							SE_HANDLE* engine, char* methodDesc, LogData logData, SE_STRING* target, char* value);

SE_INT	parseString(						SE_HANDLE* engine, char* methodDesc, LogData logData, char* p_search_me, char* p_start, char* p_finish, int occurrence, SE_STRING* p_result);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

void	initialiseLogFile(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient);

void	setLogFolder(SE_HANDLE* engine, char* methodDesc, LogData logData, HttpClient*	pHttpClient, char* logFolder);

BOOL	willLog(int type, LogData logData);

void	Log(SE_HANDLE* engine, int type, int lastError, PRErrorCode nsprError, char * component, LogData logData, char *msg, ...);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

ConnectionHolder*	createConnectionHolder(			SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, char* destination, char* port, char useSsl);

ConnectionHolder*	getConnectionHolder(			SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, char* destination, char* port, char useSsl);

ConnectionHolder*	getExistingConnectionHolder(	HttpClient*	pHttpClient, char* destination, char* port, char useSsl);

SE_INT				freeupCloseConnectionHolder(	SE_HANDLE* handle, ConnectionHolder* pConnectionHolder);

int					addConnectionHolder(			SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder);

SE_INT				connectConnectionHolder(		SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, HttpRequest* pHttpRequest, int failureLevel, char** customErr);

BOOL				isExpired(						SE_HANDLE* handle, char *callingMethod, LogData logData, ConnectionHolder* pConnectionHolder);

BOOL				configureKeepAlive(				SE_HANDLE* handle, char *callingMethod, LogData logData, ConnectionHolder* pConnectionHolder, char* configuration);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

Holder*	createHolder(SE_HANDLE* handle, int	size);

SE_INT expandHolder(SE_HANDLE* handle, Holder* pHolder);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

void			setSslDirectory();

PRFileDesc*		setupSSLSocket(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, PRNetAddr* pNetAddr, HttpRequest* pHttpRequest, int failureLevel);

SECStatus	_sslAuthCertificate(void* arg, PRFileDesc* socket, PRBool checksig, PRBool isServer);

SECStatus	_sslBadCertHandler(void* arg, PRFileDesc* socket); 

SECStatus	_sslHandshakeCallback(PRFileDesc* socket, void* arg);

SECStatus	_sslGetClientAuthData(void* arg, PRFileDesc* socket, struct CERTDistNamesStr* caNames, struct CERTCertificateStr** pRetCert, struct SECKEYPrivateKeyStr** pRetKey);

char*		_sslPassword(PK11SlotInfo* info, PRBool retry, void* arg);

SE_INT		createTunnelThroughProxy(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, PRNetAddr* pNetAddr, PRFileDesc* pSocket, HttpRequest* pHttpRequest, int failureLevel);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

SE_INT			createNSPRSocket(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, ConnectionHolder* pConnectionHolder, HttpRequest* pHttpRequest, int failureLevel, char** customErr);

SE_INT			receiveData(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, Holder* pHolder, ConnectionHolder* pConnectionHolder, int* bytesRead);

SE_INT			closeConnection(SE_HANDLE* handle, char* methodDesc, LogData logData, ConnectionHolder* pConnectionHolder);

SE_INT			closeKeepAliveSockets(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient*	pHttpClient);

SE_INT			runTransaction(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, char** customError);

SE_INT			receiveChunkedBody(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, char** customError);

SE_INT			handleContentLength(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, char** customErr);

SE_INT			handleUnknownConnection(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, char** customErr);

SE_INT			receiveHeaders(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, int* headersCount);

SE_INT			waitForChunk(SE_HANDLE* handle, char *methodDesc, LogData logData, Holder* pHolder, int chunkIndex, long long* chunkSize, char** customError, char** dechunked, int* dechunkedLen);

SE_INT			storeHeaders(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest);

SE_INT			validateHttpResponseCode(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient, int returnCode);

BOOL			UseRedirect(void* p_engine, HttpRequest* p_http_request, char* p_use_ssl);



/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

void formulateRequest(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* request);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

HttpRequest*	createHttpRequest(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpClient* pHttpClient);

SE_INT			destroyRequest(HttpRequest* pHttpRequest);

HttpRequest*	getLastRequest(HttpClient* client);

void			clearBuffers(HttpRequest* pHttpRequest);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

Cookie*		createCookie(char* host);

char*		getRequestCookies(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *request, int* cookiesLen, int* cookiesCount);

BOOL		checkCookie(SE_HANDLE* handle, char *callingMethod, LogData logData, HttpRequest* pHttpRequest, Cookie* pCookie, BOOL log);

int			countRequestCookies(SE_HANDLE *handle, char *methodDesc, LogData logData, HttpRequest *request);

void		getResponseCookies(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient, HttpRequest* pHttpRequest, int *cookiesCount);

SE_INT		parseResponseCookie(SE_HANDLE *handle, char *methodDesc, LogData logData, Cookie *cookie, char *cookieValue);

SE_INT		addCookieToJar(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpClient* pHttpClient, Cookie* pCookie);

void		destroyCookie(Cookie* pCookie);

void		displayCookieJar(HttpClient* pHttpClient);

void		printCookie(Cookie* pCookie);

void		getCookieDesc(Cookie* cookie, char** desc);

BOOL		setCookieExpiryTime(SE_HANDLE* handle, char *callingMethod, LogData logData, Cookie* pCookie);

int			getCookiesSize(HttpClient* pHttpClient);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

BOOL		isPOSTLike(char* method);

BOOL		isGETLike(char* method);

BOOL		decodeResponse(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest *request);

void		gunzipResponse(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* request);

void		dechunkResponse(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* request);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

SE_INT	consumeHeaderLine(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, ConnectionHolder* pConnectionHolder, int* headerCount);

void	logRequestHeaders(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, int* headersCount);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

BOOL getHeaderValue(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, BOOL request, char* headerName, char** headerValue, int occurrence);

void setRequestHeader(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, char* headerName, char* headerValue, BOOL replace, int logLevel);

SE_INT	determineEntityType(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, char** customError);

BOOL isResponseChunked(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* pHttpRequest);

BOOL isResponseGZipped(SE_HANDLE* handle, char *methodDesc, LogData logData, HttpRequest* pHttpRequest);

SE_INT	parse(SE_HANDLE* handle, char* start, char* finish, int* occurrence, SE_STRING* result, char* source, int* size);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

char*	scapaUrlEncode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source);

SE_INT	scapaBase64Decode(SE_HANDLE* handle, char* methodDesc, LogData logData, char* source, char** result, int* resultLen);

void	decodeSCAPAEncodedCharacters(HttpRequest* request);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

char* buildBackChannelResource(SE_HANDLE* handle, char* methodDesc, LogData logData, char* resource, char* backChannelApiName, SE_INT n_argument, SE_REFER *arguments, int offset, char* extraParams);
char* buildBackChannelContent(SE_HANDLE* handle, char* methodDesc, LogData logData, char* backChannelApiName, SE_INT n_argument, SE_REFER* arguments, int offset, char* extraParams);
char* buildBackChannelScapaList(SE_HANDLE* handle, char* methodDesc, LogData logData, char* scapaList);
char* buildBackChannelBulkEntryList(SE_HANDLE* handle, char* methodDesc, LogData logData, SE_INT n_argument, int sz, SE_REFER* arguments, int* offset);
char* buildBackChannelBulkEntryQuery(SE_HANDLE* handle, char* methodDesc, LogData logData, SE_INT n_argument, int sz, SE_REFER* arguments, int* offset);
void  processBackChannelContent(SE_HANDLE* handle, char* methodDesc, LogData logData, SE_INT n_argument, SE_REFER* arguments, int* index, char** content);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

char* getServicePrincipalName(HttpRequest* request, char useSsl);

BOOL isUnauthorized(SE_HANDLE* handle, char* methodDesc, LogData logData, HttpRequest* pHttpRequest, char** provider, char** token, int occurrence);

char* getAuthUserDesc(HttpClient* client);

BOOL authenticate(SE_HANDLE* handle, char* methodDesc, LogData logData, char useSsl, HttpRequest* pHttpRequest, char* provider, char* token, PRErrorCode* nsprerr, char** customErr);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

void	GetMethodName(int method, char *name);
BOOL	isTransactionBased(const char* method);

char* urlEncode(char* data, BOOL url);
char *urlDecode(char *encoded);
BOOL shouldUrlEncodeChar(unsigned int c, BOOL url);
int readEncodings(char** encoded, int n, ...);

char*	escapePercent(char *nocoded, int* len);

char*	stristr(char* data, char* term);
char*	memmem(const char* str, const char* sub, int len);
void	convertToLower(char* string);
BOOL	isWhitespace(char c, BOOL includeNull);
BOOL	string2Int(char* str, int radix, long long *result, char** customErr);
char*	trim(char *str);

wchar_t* getWideChars(char* multiByte, unsigned int codePage);
int getWideCharCount(char* multiByte, unsigned int codePage);
char* getMultiByteChars(wchar_t* wide, unsigned int codePage);
void stepThruMBCS(char* thing);
void stepThruWS(wchar_t* thing);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

BOOL __declspec(dllimport) StringReplace(void* engine, signed char* source, const signed char oldChar, const signed char newChar);

BOOL __declspec(dllimport) StringReplace2(void* engine, signed char* buf, const signed char* removeString, const signed char* replacementString, const long caseInsensitive);

BOOL __declspec(dllimport) StringReplace3(void* engine, signed char* buf, unsigned int* capacity, const signed char* removeString, const signed char* replacementString, BOOL ignoreCase);

BOOL __declspec(dllimport) StringCharAt(void* engine, const signed char* source, const long index, signed char* result);

BOOL __declspec(dllimport) StringRemove(void* engine, signed char* source, const signed char* removeString, const long caseInsensitive);

BOOL __declspec(dllimport) StringParse(void* engine, const signed char* source, const signed char* startRegex, const signed char* endRegex, const long occurrence, const long caseInsensitive, const signed int argsCount, const SE_REFER* args);

BOOL __declspec(dllimport) StringParse2(void* engine, const signed char* source, const signed char*	regex, const long group, const long occurrence, const long caseInsensitive, const signed int argsCount, const SE_REFER* args);

BOOL __declspec(dllimport) StringParse4(void* p_engine, const char* source, const char* regex, int* occurrence, char** resultBuffers, int* resultBufferSizes, int* matchingGroupCount);

BOOL __declspec(dllimport) SetStppdbProperty(void* engine, const signed char* name, const signed char* value, const BOOL std);

BOOL __declspec(dllimport) GenerateRandomAlphanumericString(signed char* p_result, const signed int p_length);

BOOL __declspec(dllimport) CurrentTime(signed char* p_result, const signed char* p_format);

BOOL __declspec(dllimport) CurrentUnixTime(signed char* p_result);

BOOL __declspec(dllimport) CurrentUnixTimeMillis(signed char* p_result);

BOOL __declspec(dllimport) checkDir(char* dir);

BOOL __declspec(dllimport) createFile(const char* file, const char* content);

BOOL __declspec(dllimport) deleteFile(const char* file);

BOOL __declspec(dllimport) CompareURLs(void* engine, const signed char* url1, const signed char* url2);

BOOL __declspec(dllimport) gunzip(void*					p_engine,
								  const signed char*	p_u1,
								  const int				used,
								  char*					p_rtn,
								  const int				size);

BOOL __declspec(dllimport) Gunzip(const char* gzipped, char* gunzipped, unsigned int size, unsigned int* capacity);

BOOL __declspec(dllimport) EncodeBase64(const char* source, char* encoded, unsigned int* capacity);

BOOL __declspec(dllimport) DecodeBase64(const char* source, char* decoded, unsigned int* capacity);

BOOL __declspec(dllimport) JSONQuery(const char* source, char* query, char* result, unsigned int* capacity, char** err, BOOL debug);

LPSTR __declspec(dllimport) base64Encode(const unsigned char *text, size_t inlen);
size_t __declspec(dllimport) base64Decode(const char *data, unsigned char **out);

/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

static Java_Connector_SE_ComponentInitialiseProcedure_t	m_pf_java_connector_SE_ComponentInitialiseProcedure = NULL;
static Java_Connector_SE_ComponentExecuteProcedure_t	m_pf_java_connector_SE_ComponentExecuteProcedure = NULL;
static Java_Connector_SE_ComponentFinaliseProcedure_t	m_pf_java_connector_SE_ComponentFinaliseProcedure = NULL;

static SE_XLibrary	m_java_connector_lib;
static BOOL			m_java_connector_lib_loaded = FALSE;

#endif