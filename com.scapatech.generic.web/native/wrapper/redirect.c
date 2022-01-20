#include "web.h"

BOOL UseRedirect(void* p_engine, HttpRequest* p_http_request, char* p_use_ssl)
{
	signed int a = 0;

	EnterCriticalSection(&m_critical_section);

	for (a = 0; a < p_http_request->pHttpClient->redirectsCount; a++)
	{
		if (p_http_request->pHttpClient->redirects[a] != NULL)
		{
			if (CompareURLs(p_engine, p_http_request->resource, p_http_request->pHttpClient->redirects[a]) == TRUE)
			{
				if ((p_http_request->pHttpClient->redirects[a][0] == 'h') && ((p_http_request->pHttpClient->proxyName == NULL) || (p_http_request->pHttpClient->proxyPort == NULL)))
				{
					signed char* tempResource = p_http_request->pHttpClient->redirects[a];

					while (tempResource[0] != '/')
						tempResource++;

					tempResource += 2;

					while (tempResource[0] != '/')
						tempResource++;

					p_http_request->resource = tempResource;
				}
				else
					p_http_request->resource = p_http_request->pHttpClient->redirects[a];

				p_http_request->host = p_http_request->pHttpClient->redirectsHost[a];
				p_http_request->port = p_http_request->pHttpClient->redirectsPort[a];

				if (p_http_request->pHttpClient->redirects[a][0] == 'h')
					if (strlen(p_http_request->pHttpClient->redirects[a]) >= 8)
						if (strncmp("https://", p_http_request->pHttpClient->redirects[a], 8) == 0)
							*p_use_ssl = 1;

				p_http_request->pHttpClient->redirects[a] = NULL;
				p_http_request->pHttpClient->redirectsHost[a] = NULL;
				p_http_request->pHttpClient->redirectsPort[a] = NULL;
				p_http_request->m_using_redirect = TRUE;
				break;
			}
		}
	}

	LeaveCriticalSection(&m_critical_section);

	return (SUCCESS);
}

