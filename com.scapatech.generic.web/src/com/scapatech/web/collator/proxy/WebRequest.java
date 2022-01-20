package com.scapatech.web.collator.proxy;

import java.io.IOException;
import java.util.ArrayList;

import com.scapatech.web.collator.WebCollatorException;

public class WebRequest extends WebTransaction
{
	WebMethod 		method;
	SSLBodyThread 	secureBodyThread;
	WebSocket 		cleanupConnection;
			
	public WebRequest(WebProxyServer capture_proxy, ConnectionThread connectionThread, long connectionId, long transactionId, WebSocket inputConnection, boolean secure, WebSocket cleanupConnection, LogManager logManager) throws WebCollatorException
	{
		this(capture_proxy, connectionThread, connectionId, transactionId, inputConnection, secure, cleanupConnection);
		
		captureLogger = logManager;
	}
	
	public WebRequest(WebProxyServer captureProxy, ConnectionThread connectionThread, long connectionId, long transactionId, WebSocket inputConnection, boolean secure, WebSocket cleanupConnection) throws WebCollatorException
	{
		super(captureProxy, connectionThread, connectionId, transactionId, inputConnection, secure);						

		this.cleanupConnection = cleanupConnection;
	}
	
	public String getTypeDesc()
	{
		return "Request";
	}

	public boolean hasData()
	{
		return method != null;
	}
	
	public String getFirstLine()
	{
		return hasData() ? method.getLine() : null;
	}
	
	/**
	 *	Read and cache the HTTP method line (the 1st line) of the Request data.
	 */
	public final void readHttpMethod(String methodDesc) throws WebCollatorException
	{	
		methodDesc += ".readHttpMethod";
		
		try
		{
			//String line = WebHelperIO.readLine(connectionThread.logger, methodDesc, inputStream, WebProxyPresentationStrings.CLIENT_DESC + " (" + inputConnDesc + ")");
			//String line = WebHelperIO.readLine(connectionThread.logger, methodDesc, inputConnection.in, WebProxyPresentationStrings.CLIENT_DESC + " (" + inputConnection.desc + ")");
			String line = inputConnection.readLine(methodDesc, connectionThread.logger);
			
			if (!line.equals(""))
				method = new WebMethod(line);
			else
				throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_REQUEST_ERR_MSG_LINE_EMPTY"));
		}
		catch(IOException e)
		{
			throw new WebCollatorException(e);
		}
		catch(WebCollatorException e)
		{
			if (e.getErrorCode() == WebCollatorException.END_OF_STREAM)
				e.setErrorCode(WebCollatorException.END_OF_STREAM_DURING_HEADERS);

			throw e;
		}
	}

	public final void setRequestToClose() throws WebCollatorException
	{				
		try
		{
			removeHeader("Keep-Alive");
			
			WebHeader header;
			
			if((header = getHeader("Connection")) != null)
				header.setValue("close");
			
			if((header = getHeader("Proxy-Connection")) != null)
				header.setValue("close");
		}
		catch(Throwable t)
		{
			throw t instanceof WebCollatorException ? (WebCollatorException)t : new WebCollatorException(t);
		}
	}
	
	public final void handleRequestAuthentication(String methodDesc) throws WebCollatorException
	{
		methodDesc += "handleRequestAuthentication";
		
		try
		{
			ArrayList<WebHeader> all_headers = getHeaders();
			
			if(all_headers != null)
			{
				for(int a=0; a<all_headers.size(); ++a)
				{
					WebHeader http_header = all_headers.get(a);
					
					if(http_header.getName().equalsIgnoreCase("Proxy-Authorization"))//$NON-NLS-1$
					{
						http_header.setName("Authorization");//$NON-NLS-1$
						
						connectionThread.logger.verbose(methodDesc, "Changed HTTP Request header from [Proxy-Authorization:" + http_header.getValue() + "] to [Authorization:" + http_header.getValue() + "]");
					}
				}
			}
		}
		catch(Throwable t)
		{
			throw t instanceof WebCollatorException ? (WebCollatorException)t : new WebCollatorException(t);
		}
	}	
	
	/**
	 *	This will remove the host part of a resource in an HTTP request if present.
	 *
	 *	@throws WebCollatorException		Error.
	 */
	public final void changeResource(String methodDesc) throws WebCollatorException
	{
		methodDesc += ".changeResource";
		
		try
		{
			String resource = method.getResource();
			
			String [] possibles = new String[]{"http://", "https://"};
			
			boolean handled = false;
			
			for (int i=0; i<possibles.length && !handled; i++)
				if ((handled = resource.startsWith(possibles[i])))
				{
					String newResource = resource.substring((resource.indexOf(possibles[i]) + (possibles[i].length())), resource.length());
															
					newResource = newResource.substring((newResource.indexOf("/")), (newResource.length()));
														 
					method.setResource(newResource);				
					
					connectionThread.logger.verbose(methodDesc, "Changed resource from [" + resource + "] to [" + newResource + "]");
				}
		}
		catch(IndexOutOfBoundsException e)
		{
			throw new WebCollatorException(e);
		}
	}
	
	public final SSLBodyThread getSSLBodyThread()
	{
		return secureBodyThread;
	}
	
	public final WebMethod getHttpMethod()
	{
		return method;
	}				
			
	/**
	 *	This will send the bytes that make up the request up to and including
	 *	the headers that may may have been modified.
	 *
	 *	@throws WebCollatorException		Error!
	 */
	public final void sendHttpRequestPart1(String methodDesc) throws IOException
	{		
		methodDesc += ".sendHttpRequestPart1";
		
		captureLogger.httpTransactionTimer(this);
		
		sendData(methodDesc);
		
		int extraLen = webBody.getLength();
		
		connectionThread.logger.log(methodDesc, "Sent HTTP Request:[" + getSummaryDescription() + "], with headers, " + (extraLen > 0 ? ("and " + extraLen + " body bytes, ") : "") + "to " + outputConnection.describe());
	}			
	
	protected SSLBodyThread constructSecureBodyThread() throws WebCollatorException
	{
		return (secureBodyThread = new SSLBodyThread(connectionThread, SSLBodyThread.REQUEST_BODY_TYPE, webBody, inputConnection, outputConnection, cleanupConnection));
	}
	
	public final boolean isTunnelRequest()
	{
		return method.getMethod().equalsIgnoreCase("CONNECT");
	}									
	
	public String getSummaryDescription()
	{
		StringBuffer buf = new StringBuffer(method.getHttpVersion() + " " + method.getMethod() + " ");
		buf.append(host == null || host.equals("") ? method.getOriginalResource() : (host + ":" + port + " " + method.getResource()));
		return buf.toString();
	}
}