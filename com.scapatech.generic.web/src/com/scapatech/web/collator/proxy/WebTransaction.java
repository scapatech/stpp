package com.scapatech.web.collator.proxy;

import java.io.IOException;
import java.util.ArrayList;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public abstract class WebTransaction
{
	static String CONNECTION_HEADER_NAME = "Connection";
	static String PROXY_CONNECTION_HEADER_NAME = "Proxy-Connection";
	
	static String[] METHODS = {"OPTIONS ", "GET ", "HEAD ", "POST ", "PUT ", "PATCH", "DELETE ", "TRACE ", "CONNECT "};
	
	protected int sendBufferSize = 255;
	
	protected WebProxyServer captureProxy;	
	protected ConnectionThread connectionThread;
	protected LogManager captureLogger;
	
	protected long connectionId = 0;
	protected long transactionId = 0;		
	
	WebSocket inputConnection;	// Read from here
	WebSocket outputConnection;	// Write to here
	
	protected boolean secure;
	
	protected ArrayList<WebHeader> headers = new ArrayList<WebHeader>();
	
	protected WebBody webBody = new WebBody(this);
	
	String contentType = "text";
	String contentSubType = "plain";
	String contentCharset = WebHelperIO.UTF8;
	boolean contentTypeSpecified;
	boolean charsetSpecified;
	int contentLength = -1;
	String contentEncoding = "";
	String transferEncoding = "";
	
	protected String displayString;
	
	protected String host = "";
	protected String port = "";

	protected boolean useProxy;
	protected String proxyHost = "";
	protected String proxyPort = "";
	
	protected WebTransaction(WebProxyServer captureProxy, ConnectionThread connectionThread, long connectionId, long transactionId, WebSocket inputConnection, boolean secure) throws WebCollatorException
	{
		this.captureProxy = captureProxy;
		this.connectionThread = connectionThread;
		this.connectionId = connectionId;
		this.transactionId = transactionId;
		this.inputConnection = inputConnection;
		this.secure = secure;
	}
	
	protected WebTransaction(WebProxyServer captureProxy, ConnectionThread connectionThread, long connectionId, long transactionId, WebSocket inputConnection, WebSocket outputConnection, boolean secure) throws WebCollatorException
	{
		this(captureProxy, connectionThread, connectionId, transactionId, inputConnection, secure);
		
		this.outputConnection = outputConnection;
	}	
	
	public abstract String getTypeDesc();
	
	public abstract boolean hasData();
	
	public abstract String getFirstLine();

	public final long getConnectionId()
	{
		return connectionId;
	}
	
	public final long getTransactionId()
	{
		return transactionId;
	}
	
	public final String getHost()
	{
		return host;
	}
	
	public final String getPort()
	{
		return port;
	}
	
	public final void setHost(String host)
	{
		this.host = host;
	}
	
	public final void setPort(String port)
	{
		this.port = port;
	}
	
	public final void setProxy(boolean to_proxy)
	{
		this.useProxy = to_proxy;
	}
	
	public final void setProxyPort(String proxy_port)
	{
		this.proxyPort = proxy_port;
	}
	
	public final void setProxyHost(String proxy_host)
	{
		this.proxyHost = proxy_host;
	}
	
	public final String getProxyPort()
	{
		return proxyPort;
	}
	
	public final String getProxyHost()
	{
		return proxyHost;
	}
	
	public String getTargetDescription()
	{
		return (useProxy ? proxyHost : host) + ":" + (useProxy ? proxyPort : port);
	}
	
	public final void setHttpBody(String body)	// Never used - except by our OracleForms code!
	{
		webBody.replaceWith(WebHelperIO.getBytes(body));
	}
	
	public final WebBody getWebBody()
	{
		return webBody;
	}

	public final boolean isSecure()
	{
		return secure;
	}
	
	public final void setInputOutputConnections(WebSocket inputConnection, WebSocket outputConnection)
	{		
		this.inputConnection = inputConnection;
		this.outputConnection = outputConnection;
	}
	
	public final void setOutputConnection(WebSocket outputConnection)
	{
		this.outputConnection = outputConnection;
	}

	public final void setSendBufferSize(int size) throws WebCollatorException
	{
		if(size < 1)		
			throw new WebCollatorException("Cannot set send-buffer-size to " + size);
		
		this.sendBufferSize = size + 1;
	}
	
	public final ArrayList<WebHeader> getHeaders()
	{
		return headers;
	}
	
	public final WebHeader getHeader(String headerName)
	{
		WebHeader header = null;
		
		for(int i=0; i<headers.size() && header == null; i++)
			if(!(header = headers.get(i)).getName().equalsIgnoreCase(headerName))
				header = null;
		
		return header;
	}
	
	public final String getHeaderValue(String headerName)
	{
		WebHeader header = getHeader(headerName);
		return header != null ? header.getValue() : null;
	}
	
	public final void addHeader(WebHeader header)
	{
		headers.add(header);
	}
	
	public final void removeHeader(WebHeader header)
	{
		if(headers.contains(header))
			headers.remove(headers.indexOf(header));
	}
	
	public final void removeHeader(String header_name)
	{
		WebHeader remove_header = getHeader(header_name);
		
		if(remove_header != null && headers.contains(remove_header))
			headers.remove(headers.indexOf(remove_header));
	}
	
	public final String getHeadersString()
	{
		StringBuffer buffer = new StringBuffer();
		WebHeader tmp;
		
		for(int i=0; i<headers.size(); i++)
			buffer.append((tmp = headers.get(i)).getName() + ": " + tmp.getValue() + "\r\n");
		buffer.append("\r\n");
		
		return buffer.toString();
	}
	
	public final void changeProxyConnectionHeader(boolean forward_to_proxy)throws WebCollatorException
	{												
		WebHeader proxy_header = getHeader("Proxy-Connection");			
		
		if(proxy_header != null)
		{					
			if(!forward_to_proxy)
			{
				WebHeader conn_header = getHeader("Connection");
				
				if(conn_header == null)
					proxy_header.setName("Connection");	// "Connection" header isn't in this request so just re-name "Proxy-Connection" to "Connection".						
				else
					removeHeader(proxy_header);	// "Connection" header is present in this request so just remove the "Proxy-Connection" header.
			}
		}
	}
	
	public void configureFromHeaders(String methodDesc)
	{
		for (int i=0; i<headers.size(); i++)
		{
			WebHeader header = headers.get(i);
			String name = header.getName();
			String value = header.getValue().trim();
		
			if (name.equalsIgnoreCase("Transfer-Encoding"))
			{
				transferEncoding = value;
			}
			else if (name.equalsIgnoreCase("Content-Encoding"))
			{
				contentEncoding = value;
			}
			else if (name.equalsIgnoreCase("Content-Type"))
			{
				int splitIndex = value.indexOf('/');
				
				if ((contentTypeSpecified = splitIndex >= 0))
				{
					contentType = value.substring(0, splitIndex).trim();
					
					value = value.substring(splitIndex + 1).trim();
					
					splitIndex = value.indexOf(';');
					
					if (splitIndex >= 0)
					{
						contentSubType = value.substring(0, splitIndex).trim();
						
						value = value.substring(splitIndex + 1).trim();
						
						splitIndex = value.indexOf("charset=");
						
						if ((charsetSpecified = splitIndex >= 0))
							contentCharset = value.substring(splitIndex + "charset=".length()).trim();
					}
					else
						contentSubType = value.trim();
				}
			}
			else if (name.equalsIgnoreCase("Content-Length"))
			{
				try
				{
					contentLength = Integer.parseInt(value);
				}
				catch (NumberFormatException e){}
			}
		}
	}
	
	public boolean isImage()
	{
		return contentType.equalsIgnoreCase("image");
	}
	
	/*
	class HeaderPeeker implements IConnectionPeeker
	{
		public int getPeekSize()
		{
			return 8;
		}

		// Check the string is a valid header, i.e. its not the start of new line and its not an http method
		public String validate(byte [] peek)
		{
			return !(peek[0] == '\r' || peek[0] == '\n') && !isMethodStart(WebHelperIO.getString(peek)) ? null : "End-of-headers detected.";
		}
	}

	public final void readHttpHeaders(String methodDesc) throws WebCollatorException
	{								
		methodDesc += ".process" + getTypeDesc() + "Headers";
		
		try
		{
			boolean finished = false;
			
			HeaderPeeker peeker = new HeaderPeeker();
			
			String line = null;
			WebHeader header;
			int headerCount = 0;
			
			while (!finished)
			{
				// We peek ahead 8 bytes because we cannot always rely on finding a CRLF separating the headers of this request, and the start/method of the next request (rare, bad client behaviour).
				// 8 bytes is enough for us to know whether or not the data represents a header, because we can know its not one of the standard http methods, as well as not being a newline of some kind.
				// In which case we assume its a header and continue to read the rest of the line and process it as such.
				
				byte [] peek = WebHelperIO.peekBytesFromStream(connectionThread.logger, methodDesc, inputStream, getSourceDesc() + " (" + inputConnDesc + ")", peeker);
				int peekLen = peek.length;
				
				if (!(finished = peekLen == 0))
				{
					String peekStr = WebHelperIO.getString(peek);
					
					line = WebHelperIO.getString(peek) + WebHelperIO.readLine(connectionThread.logger, methodDesc, inputStream, getSourceDesc() + " (" + inputConnDesc + ")");
					
					// Create and add new "HttpHeader" to list.
					addHeader((header = new WebHeader(line)));

					connectionThread.logger.verbose(methodDesc, "Read Header#" + ++headerCount + ":[" + header.getName() + ": " + header.getValue() + "]");
				}
			}
			
			configureFromHeaders(methodDesc);
			
			if(inputStream.available() > 0)
			{												
				byte [] extraBodyBytes = WebHelperIO.readBytesFromStream(connectionThread.logger, methodDesc, inputStream, getSourceDesc() + " (" + inputConnDesc + ")" , 0);
				
				webBody.add(extraBodyBytes);
				
				connectionThread.logger.debug(methodDesc, "Read (and cached as body) " + extraBodyBytes.length + " extra bytes from " + getSourceDesc() + " after the end of the headers (" + inputConnDesc + ")");
			}
		}
		catch(Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	*/

	
	/**
	 *	Read and cache the HTTP headers in the transaction. Note that the
	 *	entity body (or part of) may be read here also. This is done to
	 *	solve a rare problem involving chunks of available bytes.
	 */
	public final void readHttpHeaders(String methodDesc) throws WebCollatorException
	{								
		methodDesc += ".process" + getTypeDesc() + "Headers";
		
		try
		{
			// Each header will be of the form: "HeaderName"+":"+"HeaderValue"+"CRLF".

			int headerBytesRead = 0;			
			int headerCount = 0;
			int c = -1;
			boolean finished = false;
			int totalAvailable = inputConnection.available();

			// Used to handle bad client requests- where the headers do not have a terminating CRLF.
			// 8 bytes is the longest HTTP method size.
			inputConnection.mark(9);
			
			while(!finished)
			{
				StringBuffer headerLine = new StringBuffer();				
				
				while(((char)(c = inputConnection.read())) != '\n')
				{										
					if(c == -1)	// End of stream.
						throw new WebCollatorException(WebProxyPresentationStrings.END_OF_STREAM_MSG, WebCollatorException.END_OF_STREAM_DURING_HEADERS);	// Unexpected end of input stream.
					
					headerLine.append((char)c);
					
					// 8 bytes is the longest HTTP method size.
					// After reading the first 8 bytes check that this is a HTTP header and not another HTTP request.
					if(++headerBytesRead == 8 && isMethodStart(headerLine.toString()))
					{
						// Bad client behaviour - The client has issued a request without a CRLF at the end, then issued another request!
						
						//inputStream.reset();	// Reset the stream to before this function started to read from it (8 bytes ago).
						inputConnection.reset();	// Reset the stream to before this function started to read from it (8 bytes ago).

						connectionThread.logger.debug(methodDesc, "Bad client behaviour - New request detected (No CRLF between end of one request and start of next) - Stream reader reset to start of new request");
						
						configureFromHeaders(methodDesc);
						
						return;
					}
				}
				
				connectionThread.logger.debug(methodDesc, "Read " + headerLine.length() + " bytes from " + inputConnection.describe());
				
				headerLine.append((char)c);	// Add the last LF.
				headerBytesRead++;	// Increment read count.
				
				if(headerLine.length() <= 2)
				{
					// Must be a blank line (end of headers).
					
					finished = true;
					
					connectionThread.logger.debug(methodDesc, "End of headers");
					
					configureFromHeaders(methodDesc);
					
					if(inputConnection.available() > 0 && headerBytesRead != totalAvailable)
					{												
						// Part of the first chunk of available bytes has still to be read.
						
						// This should be processed as part of the body but some clients place bytes on the stream in blocks that can cause problems.
						// For example if the client places 128 bytes on the stream and only 64 bytes make up the (first line + headers) that get sent
						// first, followed by the entity body in chunks of available bytes, the server may ignore the last 64 bytes and start to respond.
						// This results in the last 64 bytes being left on the stream and being read as the start of the next request.
						
						// Place these 'extra' bytes a string buffer to be sent at the same time as the first block of bytes.
						
						
						//byte [] extraBodyBytes = WebHelperIO.readBytesFromStream(connectionThread.logger, methodDesc, inputStream, getSourceDesc() + " (" + inputConnDesc + ")" , 0);
						//byte [] extraBodyBytes = WebHelperIO.readBytesFromStream(connectionThread.logger, methodDesc, inputConnection.in, getSourceDesc() + " (" + inputConnection.desc + ")" , 0);
						byte [] extraBodyBytes = inputConnection.readBytes(methodDesc, connectionThread.logger);
						
						webBody.add(extraBodyBytes);
						
						//connectionThread.logger.debug(methodDesc, "Read (and cached as body) " + extraBodyBytes.length + " extra bytes from " + getSourceDesc() + " after the end of the headers (" + inputConnDesc + ")");
						connectionThread.logger.debug(methodDesc, "Read (and cached as body) " + extraBodyBytes.length + " extra bytes from " + inputConnection.describe() + " after the end of the headers");
					}					
				}
				else
				{										
					// Create and add new "HttpHeader" to list.
					WebHeader header = new WebHeader(headerLine.toString());
					addHeader(header);

					connectionThread.logger.verbose(methodDesc, "Read Header#" + ++headerCount + ":[" + header.getName() + ": " + header.getValue() + "]");
				}
			} // end of main headers processing loop
		}
		catch(Exception e)
		{
			throw e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
	}
	
	/**
	 * Return true if the string argument starts with any of the standard http methods (GET, POST, etc).
	 */
	private final boolean isMethodStart(String s)
	{
		for(int i=0; i<METHODS.length; i++)
			if(s.startsWith(METHODS[i]))			
				return true;

		return false;
	}
	
	/**
	 *	This will parse the "Connection" header and return a list of headers
	 *	named in its value.
	 *
	 *	@param con_value				The value of the connection header.
	 *	@return strings_list			The list of named headers from the value.
	 */
	protected final ArrayList<String> parseConnectionHeaderValue(String con_value)
	{				
		// Break the "con_value" string into a list of strings.
		ArrayList<String> strings_list = new ArrayList<String>();
		String wee_string = "";//$NON-NLS-1$
		String big_string = con_value;
		int a = big_string.indexOf(',');//$NON-NLS-1$
		boolean breakit = false;
		
		if(a == -1)
			breakit = true;
		
		while(!breakit)
		{
			//this will be the string up to the ','.
			wee_string = big_string.substring(0, a);
			
			//drop any ' ' before the ','.
			int b = wee_string.length()-1;
			while( ((char)wee_string.charAt(b)) == ((char)' ') )//$NON-NLS-1$
			{
				wee_string = wee_string.substring(0, b);
				--b;
			}
			
			//add to the strings list.
			strings_list.add(wee_string);
			
			//chop this wee string from the big string.
			big_string = big_string.substring( (a+1), big_string.length());
			
			//drop any ' ' after the ','.			
			while( ((char)big_string.charAt(0)) == ((char)' ') )//$NON-NLS-1$
			{
				big_string = big_string.substring( 1, big_string.length());				
			}
			
			//get the index of ',' if there are any more in the big string.
			a = big_string.indexOf(',');//$NON-NLS-1$
			
			if( ((int)a) == ((int)-1) )
			{
				//no more ',' in the value. must be the last in the list.
				//since the "CRLF" / "LF" has already been removed when the header
				//was parsed and any ' ' has been removed before the value, this
				//means that "big_string" will be the last value to add to the list.
				strings_list.add(big_string);
				
				breakit = true;
			}
		}						
		
		return (strings_list);
	}
	
	protected void sendData(String methodDesc) throws IOException
	{
		//sendBytes(methodDesc, WebHelperIO.getBytes(getFirstLine()));
		//sendBytes(methodDesc, WebHelperIO.getBytes(getHeadersString()));
		//sendBytes(methodDesc, webBody.getBytes());
		outputConnection.write(methodDesc, connectionThread.logger, getFirstLine());
		outputConnection.write(methodDesc, connectionThread.logger, getHeadersString());
		outputConnection.writeBytes(methodDesc, connectionThread.logger, webBody.getBytes(), sendBufferSize);
	}
	
	protected int getDataLength()
	{
		return getFirstLine().length() + getHeadersString().length() + webBody.getLength();
	}
	
	public final String getDisplayString()
	{
		if(displayString == null)
			displayString = "HTTP " + getTypeDesc() + " (Connection: " + connectionId + ", Transaction: " + transactionId + ") " + getDataLength() + " bytes. Server(" + getTargetDescription() + "). Secure(" + secure + ").";
		return displayString;
	}
	
	public String getDataString()
	{
		StringBuffer buf = new StringBuffer();
		buf.append(getFirstLine());
		buf.append(getHeadersString());
		buf.append(webBody.getString());
		return buf.toString();
	}
	
	public final void processHttpBody(String methodDesc, boolean closeConnection) throws WebCollatorException
	{		
		methodDesc += ".process" + getTypeDesc() + "Body" + (secure ? "(secure)" : "");
		
		if (connectionThread.logger.getLogLevel() >= Logger.DEBUG)
		{
			if (this instanceof WebResponse)
				connectionThread.logger.debug(methodDesc, "Response-Code: " + ((WebResponse)this).getHttpResponseLine().getStatus());
			
			connectionThread.logger.debug(methodDesc, "Transfer-Encoding: " + (transferEncoding.equalsIgnoreCase("") ? "none" : transferEncoding));
			connectionThread.logger.debug(methodDesc, "Content-Encoding: " + (contentEncoding.equalsIgnoreCase("") ? "none" : contentEncoding));
			connectionThread.logger.debug(methodDesc, "Content-Length: " + (contentLength < 0 ? "unknown" : contentLength));
			connectionThread.logger.debug(methodDesc, "Content-Type: " + contentType + "\\" + contentSubType + " (" + (contentTypeSpecified ? "specified" : "assumed") + ")");
			connectionThread.logger.debug(methodDesc, "Content-Charset: " + contentCharset + " (" + (charsetSpecified ? "specified" : "assumed") + ")");
		}
		
		WebCollatorException exception = null;
		
		try
		{
			if (this instanceof WebResponse && ((WebResponse)this).noContent())
				connectionThread.logger.debug(methodDesc, getTypeDesc() + "-Body is empty (Response-Code: " + ((WebResponse)this).getHttpResponseLine().getStatus() + " " + ((WebResponse)this).getHttpResponseLine().getMessage() + ")");
			else if (contentLength >= 0 && webBody.getLength() >= contentLength)
				connectionThread.logger.debug(methodDesc, contentLength > 0 ? getTypeDesc() + "-Body (" + contentLength + " bytes) has already been received" : (getTypeDesc() + "-Body is empty (Content-Length: 0)"));
			else if (secure)
				runSecureBodyThread(methodDesc);
			else if (closeConnection)
				transferBodyBytesCloseConnection(methodDesc);
			else
				transferBodyBytesKeepAlive(methodDesc);
		}		
		catch(Exception e)
		{	
			if (!(e instanceof WebCollatorException && ((WebCollatorException)e).getErrorCode() == WebCollatorException.END_OF_STREAM))
				exception = e instanceof WebCollatorException ? (WebCollatorException)e : new WebCollatorException(e);
		}
		
		connectionThread.logger.log(methodDesc, "Cached " + (webBody.getLength() == 0 ? "(empty) ":"") + getTypeDesc() + "-Body - Size: " + webBody.getLength() + " bytes");
		
		if (exception != null)
			throw exception;
	}
	
	protected abstract SSLBodyThread constructSecureBodyThread() throws WebCollatorException;
	
	protected void runSecureBodyThread(String methodDesc) throws WebCollatorException, IOException
	{
		// Launch the thread
		SSLBodyThread thread = constructSecureBodyThread();
		thread.start();
		connectionThread.logger.debug(methodDesc, "Started secure " + getTypeDesc() + "-Body reader thread; '" + thread.getName() + "'");

		// Wait for the next transaction to start...
		connectionThread.logger.debug(methodDesc, "Waiting for start of next transaction - waiting for availability of data from " + outputConnection.describe() + "...");

		synchronized(outputConnection.in)
		{
			outputConnection.in.mark(2);
			
			if (outputConnection.in.read() == -1)
				throw new WebCollatorException(WebProxyPresentationStrings.get("HTTP_REQUEST_ERR_MSG_IN_STREAM_CLOSED"), WebCollatorException.END_OF_STREAM);
			
			outputConnection.in.reset(); 
		}

		connectionThread.logger.debug(methodDesc, "Data is available from " + outputConnection.describe() + " - Next transaction has started");
		
		// Ask the thread to end
		thread.setEndIt();	
		connectionThread.logger.debug(methodDesc, "Requested termination of secure " + getTypeDesc() + "-Body reader thread; '" + thread.getName() + "'");
	}
	
	protected void transferBodyBytesCloseConnection(String methodDesc) throws WebCollatorException, IOException
	{
		boolean finished = false;
		
		if (contentLength >= 0)
			connectionThread.logger.log(methodDesc, "Transferring " + contentLength + " (Content-Length) bytes of data from " + inputConnection.name + " to " + outputConnection.name + ", before closing connection...");
		else
			connectionThread.logger.log(methodDesc, "Transferring all available data from " + inputConnection.name + " to " + outputConnection.name + ", until connection closes...");
		
		while (!finished)
			finished = transferBodyBytes(methodDesc, finished);
	}

	protected void transferBodyBytesKeepAlive(String methodDesc) throws WebCollatorException, IOException
	{
		boolean finished = false;
		
		if (contentLength >= 0)
			connectionThread.logger.log(methodDesc, "Transferring " + contentLength + " (Content-Length) bytes of data from " + inputConnection.name + " to " + outputConnection.name + ", connection keep-alive...");
		else
			connectionThread.logger.log(methodDesc, "Transferring all available data from " + inputConnection.name + " to " + outputConnection.name + ", until start of next transaction is detected on keep-alive connection...");
		
		while (!finished)
		{
			if ((finished = outputConnection.in.available() != 0 || WebHelperIO.peekSocket(connectionThread.logger, methodDesc, outputConnection.socket, outputConnection.in, outputConnection.describe(), 1)))
				connectionThread.logger.log(methodDesc, "Data is available from " + outputConnection.describe() + " - Next transaction has started");
			
			if (inputConnection.available() > 0)
				finished = transferBodyBytes(methodDesc, finished);
			else if (!finished)
				try{Thread.sleep(10);}catch(InterruptedException ignore){}
		}		
	}
	
	protected boolean transferBodyBytes(String methodDesc, boolean finished) throws WebCollatorException, IOException
	{
		byte [] bytes = inputConnection.readBytes(methodDesc, connectionThread.logger);
		
		if (!finished)
		{	
			webBody.add(bytes);
			
			outputConnection.writeBytes(methodDesc, connectionThread.logger, bytes, sendBufferSize);
			
			if ((finished = contentLength >= 0 && webBody.getLength() >= contentLength))
				connectionThread.logger.verbose(methodDesc, "All " + contentLength + " Body bytes have been transferred");
		}
		else
			connectionThread.logger.warning(methodDesc, "Received " + bytes.length + " bytes of 'junk' data from " + inputConnection.name + " after " + outputConnection.name + " had started responding - Junk data discarded!");
		
		return finished;
	}
	
	public final void dumpData(String methodDesc)
	{
		methodDesc += "::" + getClass().getSimpleName() + ".dumpBytes";
		
		try
		{
			if (hasData())
			{
				connectionThread.logger.warning(methodDesc, "Unexpected end-of-input from " + inputConnection.describe() + " - Sending all data received so far to " + outputConnection.describe());
				
				sendData(methodDesc);
			}
			else
				connectionThread.logger.log(methodDesc, "End-of-input from " + inputConnection.describe() + " - No data received (connection has been closed)");
		}
		catch(Throwable ignore){}
	}
	
	public final boolean isCloseConnectionTransaction()
	{
		WebHeader header;
		
		for (int i=0; i<2; i++)
			if((header = getHeader(i==0?"Connection":"Proxy-Connection")) != null)
				return header.getValue().toLowerCase().indexOf("close") != -1;

		return false;
	}
	
	public final boolean isKeepAliveTransaction()
	{
		WebHeader header;
		
		for (int i=0; i<2; i++)
			if((header = getHeader(i==0?"Connection":"Proxy-Connection")) != null)
				return header.getValue().toLowerCase().indexOf("keep-alive") != -1;

		return false;
	}
}