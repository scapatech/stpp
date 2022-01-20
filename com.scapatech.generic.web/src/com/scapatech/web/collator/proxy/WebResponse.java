package com.scapatech.web.collator.proxy;

import java.io.IOException;
import java.util.ArrayList;

import com.scapatech.web.collator.WebCollatorException;

public class WebResponse extends WebTransaction
{
	private WebResponseLine responseLine;
	
	private WebRequest associatedRequest;
	
	private ArrayList<WebChunk>	chunks = new ArrayList<WebChunk>();

	public WebResponse(WebProxyServer captureProxy, ConnectionThread connectionThread, long connectionId, long transactionId, WebSocket inputConnection, WebSocket outputConnection, boolean secure, WebRequest request, LogManager logManager) throws WebCollatorException
	{
		this(captureProxy, connectionThread, connectionId, transactionId, inputConnection, outputConnection, secure, request);

		this.captureLogger = logManager;
	}
	
	public WebResponse(WebProxyServer captureProxy, ConnectionThread connectionThread, long connectionId, long transactionId, WebSocket inputConnection, WebSocket outputConnection, boolean secure, WebRequest request) throws WebCollatorException
	{
		super(captureProxy, connectionThread, connectionId, transactionId, inputConnection, outputConnection, secure);
		
		this.associatedRequest = request;		
	}						
	
	public String getTypeDesc()
	{
		return "Response";
	}
	
	public boolean hasData()
	{
		return responseLine != null;
	}
	
	public String getFirstLine()
	{
		return hasData() ? responseLine.getLine() : null;
	}
	
	public final ArrayList<WebChunk> getChunks()
	{
		return chunks;
	}
	
	public final void setChunks(ArrayList<WebChunk> chunks)
	{
		this.chunks = chunks;
	}
	
	/**
	 *	Read the response line (the 1st line) of the Response.
	 */
	public final void readHttpResponseLine(String methodDesc) throws WebCollatorException
	{	
		methodDesc += ".readHttpResponseLine";
		try
		{	
			//String line = WebHelperIO.readLine(connectionThread.logger, methodDesc, inputStream, WebProxyPresentationStrings.SERVER_DESC + " (" + inputConnDesc + ")");
			//String line = WebHelperIO.readLine(connectionThread.logger, methodDesc, inputConnection.in, WebProxyPresentationStrings.SERVER_DESC + " (" + inputConnection.desc + ")");
			if (inputConnection != null)
			{
				if (connectionThread != null)
				{
					String line = inputConnection.readLine(methodDesc, connectionThread.logger);
					
					if (captureLogger != null)
						captureLogger.httpTransactionTimer(this);
					
					if(!line.equals(""))
						responseLine = new WebResponseLine(line);
					else
						throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_RESPONSE_ERR_MSG_LINE_EMPTY"));
				}
				else
					throw new WebCollatorException("Connection is null");
			}
			else
				throw new WebCollatorException("Input connection is null");
		}	
		catch(WebCollatorException e)
		{
			if (e.getErrorCode() == WebCollatorException.END_OF_STREAM)
				e.setErrorCode(WebCollatorException.END_OF_STREAM_DURING_HEADERS);

			throw e;
		}
		catch(Throwable t)
		{
			throw new WebCollatorException(t);
		}
	}	
	
	public final void handleResponseAuthentication(String methodDesc) throws WebCollatorException
	{
		methodDesc += ".handleResponseAuthentication";
		try
		{
			ArrayList<WebHeader> headers = getHeaders();
			
			if(headers != null)
			{
				for(int a=0; a<headers.size(); ++a)
				{
					WebHeader header = headers.get(a);
					
					if(header.getName().equalsIgnoreCase("WWW-Authenticate"))
					{
						header.setName("Proxy-Authenticate");
				
						connectionThread.logger.verbose(methodDesc, "Changed HTTP Response header from [WWW-Authenticate: " + header.getValue() + "] to [Proxy-Authenticate: " + header.getValue() + "]");
						
						String oldStatus = responseLine.getStatus();
						String oldMsg = responseLine.getMessage();
						
						responseLine.setStatus("407");
						
						if(responseLine.getMessage().equalsIgnoreCase("Denied"))
							responseLine.setMessage("Proxy Access Denied");
						
						connectionThread.logger.verbose(methodDesc, "Changed HTTP Response status from [" + oldStatus + " - " + oldMsg + "] to [" + responseLine.getStatus() + " - " + responseLine.getMessage() + "]");
					}
					else if(header.getName().equalsIgnoreCase("Authentication-Info"))
					{
						header.setName("Proxy-Authentication-Info");
						
						connectionThread.logger.verbose(methodDesc, "Changed HTTP Response header from [Authentication-Info: " + header.getValue() + "] to [Proxy-Authentication-Info: " + header.getValue() + "]");
					}
					else if(header.getName().equalsIgnoreCase("Unauthorized status code")) // Hmmm - this doesn't really look like a possible header name???
					{
						String oldValue = header.getValue();
						
						if (!header.getValue().equals("407"))
						{
							header.setValue("407");
							connectionThread.logger.verbose(methodDesc, "Changed HTTP Response header from [" + header.getName() + ": " + oldValue + "] to [" + header.getName() + ": " + header.getValue() + "]");
						}
				
						String oldStatus = responseLine.getStatus();
						
						if (!oldStatus.equals("407"))
						{
							responseLine.setStatus("407");
							
							connectionThread.logger.verbose(methodDesc, "Changed HTTP Response status from [" + oldStatus + "] to [" + responseLine.getStatus() + "]");
						}
					}
				}
			}			
		}
		catch(Throwable t)
		{
			throw t instanceof WebCollatorException ? (WebCollatorException)t : new WebCollatorException(t.getMessage());
		}
	}
	
	public final String getHTTPStatusString()
	{
		return responseLine.getHttpVersion() + " " + responseLine.getStatus() + " " + responseLine.getMessage();
	}
	
	public final boolean redirected()
	{
		String sts = responseLine.getStatus().trim();
		return sts.equals("301") || sts.equals("302") || sts.equals("303");
	}
	
	public boolean noContent()
	{
		return responseLine.getStatus().trim().equals("204");
	}
	
	public final void changeConnectionHeaderToProxyConnection(boolean forward_to_proxy) throws WebCollatorException
	{													    	    
		WebHeader header = getHeader(CONNECTION_HEADER_NAME);						
		if(header != null)
		{								
			WebHeader pconn_header = getHeader(PROXY_CONNECTION_HEADER_NAME);
			
			if(pconn_header == null)
				header.setName(PROXY_CONNECTION_HEADER_NAME);	//"Proxy-Connection" header isn't in this response so just re-name "Connection" to "Proxy-Connection".						
			else
				removeHeader(header);	//"Proxy-Connection" header is present in this response so just remove the "Connection" header.
		}
	}
	
	/**
	 *	This will send the bytes that make up the response up to and including
	 *	the headers that may may have been modified.
	 *
	 *	@throws WebCollatorException		Error!
	 */
	public final void sendHttpResponsePart1(String methodDesc) throws IOException
	{		
		methodDesc += ".sendHttpResponsePart1";
		
		sendData(methodDesc);
		
		int extraLen = webBody.getLength();
		
		connectionThread.logger.log(methodDesc, "Sent HTTP Response:[" + getHTTPStatusString() + "], with headers, " + (extraLen > 0 ? ("and " + extraLen + " body bytes, ") : "") + "to " + outputConnection.describe());
	}
	
	public final WebResponseLine getHttpResponseLine()
	{
		return responseLine;
	}
	
	protected SSLBodyThread constructSecureBodyThread() throws WebCollatorException
	{
		return new SSLBodyThread(connectionThread, SSLBodyThread.RESPONSE_BODY_TYPE, inputConnection, outputConnection, associatedRequest.getSSLBodyThread(), webBody);
	}
	
	public String getDataString()
	{
		StringBuffer buf = new StringBuffer();
		buf.append(getFirstLine());
		buf.append(getHeadersString());
		buf.append(webBody.getString());
		return buf.toString();
	}
}