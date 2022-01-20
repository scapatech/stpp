#include "web.h"

/**
 * Prints a string description of an http error into a given char array.  To receive the full
 * text of any possible Http error, the char array size should be 32
 *
 * @param array		A char array
 * @param size		The size of the char array
 * @param httpError	The http error
 */
void printHttpStatus(char * array, int size, int httpStatus)
{
	switch (httpStatus)
	{
	case 100:
	{
		strncpy(array, "Continue", size - 1);
		return;
	}
	case 101:
	{
		strncpy(array, "Switching Protocols", size - 1);
		return;
	}
	case 200:
	{
		strncpy(array, "OK", size - 1);
		return;
	}
	case 201:
	{
		strncpy(array, "Created", size - 1);
		return;
	}
	case 202:
	{
		strncpy(array, "Accepted", size - 1);
		return;
	}
	case 203:
	{
		strncpy(array, "Non-Authoritative Information", size - 1);
		return;
	}
	case 204:
	{
		strncpy(array, "No Content", size - 1);
		return;
	}
	case 205:
	{
		strncpy(array, "Reset Content", size - 1);
		return;
	}
	case 206:
	{
		strncpy(array, "Partial Content", size - 1);
		return;
	}
	case 300:
	{
		strncpy(array, "Multiple Choices", size - 1);
		return;
	}
	case 301:
	{
		strncpy(array, "Moved Permanently", size - 1);
		return;
	}
	case 302:
	{
		strncpy(array, "Found", size - 1);
		return;
	}
	case 303:
	{
		strncpy(array, "See Other", size - 1);
		return;
	}
	case 304:
	{
		strncpy(array, "Not Modified", size - 1);
		return;
	}
	case 305:
	{
		strncpy(array, "Use Proxy", size - 1);
		return;
	}
	case 307:
	{
		strncpy(array, "Temporary Redirect", size - 1);
		return;
	}
	case 400:
	{
		strncpy(array, "Bad Request", size - 1);
		return;
	}
	case 401:
	{
		strncpy(array, "Unauthorized", size - 1);
		return;
	}
	case 402:
	{
		strncpy(array, "Payment Required", size - 1);
		return;
	}
	case 403:
	{
		strncpy(array, "Forbidden", size - 1);
		return;
	}
	case 404:
	{
		strncpy(array, "Not Found", size - 1);
		return;
	}
	case 405:
	{
		strncpy(array, "Method Not Allowed", size - 1);
		return;
	}
	case 406:
	{
		strncpy(array, "Not Acceptable", size - 1);
		return;
	}
	case 407:
	{
		strncpy(array, "Proxy Authentication Required", size - 1);
		return;
	}
	case 408:
	{
		strncpy(array, "Request Timeout", size - 1);
		return;
	}
	case 409:
	{
		strncpy(array, "Conflict", size - 1);
		return;
	}
	case 410:
	{
		strncpy(array, "Gone", size - 1);
		return;
	}
	case 411:
	{
		strncpy(array, "Length Required", size - 1);
		return;
	}
	case 412:
	{
		strncpy(array, "Precondition Failed", size - 1);
		return;
	}
	case 413:
	{
		strncpy(array, "Request Entity Too Large", size - 1);
		return;
	}
	case 414:
	{
		strncpy(array, "Request URI Too Long", size - 1);
		return;
	}
	case 415:
	{
		strncpy(array, "Unsupported Media Type", size - 1);
		return;
	}
	case 416:
	{
		strncpy(array, "Requested Range Not Satisfiable", size - 1);
		return;
	}
	case 417:
	{
		strncpy(array, "Expectation Failed", size - 1);
		return;
	}
	case 500:
	{
		strncpy(array, "Internal Server Error", size - 1);
		return;
	}
	case 501:
	{
		strncpy(array, "Not Implemented", size - 1);
		return;
	}
	case 502:
	{
		strncpy(array, "Bad Gateway", size - 1);
		return;
	}
	case 503:
	{
		strncpy(array, "Service Unavailable", size - 1);
		return;
	}
	case 504:
	{
		strncpy(array, "Gateway Timeout", size - 1);
		return;
	}
	case 505:
	{
		strncpy(array, "HTTP Version Not Supported", size - 1);
		return;
	}
	default:
	{
		strncpy(array, "Unknown HTTP Error", size - 1);
		return;
	}
	}
}


