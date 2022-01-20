package com.scapatech.web.collator.proxy;

import java.io.IOException;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This thread will process the body of an HTTP request/response in ssl mode.
 */
public class SSLBodyThread extends Thread
{	
	ConnectionThread connectionThread; 
	
	public static final int REQUEST_BODY_TYPE = 1;
	public static final int RESPONSE_BODY_TYPE = 2;
	
	private int type = -1;	
	private WebCache webBody;
	
	WebSocket inputConnection;
	WebSocket outputConnection;
	
	private boolean stop = false;		
	
	private SSLBodyThread requestBodyThread;
	
	WebSocket cleanupConnection;
	
	public SSLBodyThread(ConnectionThread connectionThread, int type, WebCache webBody, WebSocket inputConnection, WebSocket outputConnection) throws WebCollatorException
	{
		super(connectionThread.getName() + "::" + (type == REQUEST_BODY_TYPE ? "Request" : "Response") + "BodyReader");
		
		this.connectionThread = connectionThread;
		this.type = type;
		this.webBody = webBody;
		this.inputConnection = inputConnection;
		this.outputConnection = outputConnection;
	}
	
	/**
	 *	Constructor used when processing the entity body of an HTTP request.
	 */
	public SSLBodyThread(ConnectionThread connectionThread, int type, WebCache webBody, WebSocket inputConnection, WebSocket outputConnection, WebSocket cleanupConnection) throws WebCollatorException
	{	
		this(connectionThread, type, webBody, inputConnection, outputConnection);

		this.cleanupConnection = cleanupConnection;
	}
	
	/**
	 *	Constructor used when processing the entity body of an HTTP response.
	 */
	public SSLBodyThread(ConnectionThread connectionThread, int type, WebSocket inputConnection, WebSocket outputConnection, SSLBodyThread req_thread, WebCache webBody) throws WebCollatorException
	{	
		this(connectionThread, type, webBody, inputConnection, outputConnection);
		
		this.requestBodyThread = req_thread;
	}	
	
	class BodyPeeker implements IConnectionPeeker
	{
		public int getPeekSize()
		{
			return 1;
		}

		public String validate(byte [] peek)
		{
			return stop ? "Stop has been requested - Peeked data '" + WebHelperIO.getString(peek) + "' from " + inputConnection.describe() + " must be associated with the next transation." : null;
		}
	}
	
	public void run()
	{
		String methodDesc = getClass().getSimpleName() + ".run";
		
		if (connectionThread.registerSSLBodyThread(methodDesc, this))		
		{
			connectionThread.logger.log(methodDesc, "Started - Read from " + inputConnection.describe() + ", write to " + outputConnection.describe());
		
			int bytesRead = 0;
			int bytesSent = 0;
			boolean finished = false;
			int iteration = 0;

			try
			{
				while (!stop && !finished)
				{
					methodDesc = getClass().getSimpleName() + ".run-i" + ++iteration;

					int firstByte = -1;
					
					//
					// This thread does not, in general, know when it has reached the end of the body data for this transaction, and so cannot logically self-terminate.
					//
					// The data it receives could actually be response data that's part of the next transaction.
					//
					// So, after reading 1 byte (becoming un-blocked), it relies on the stop variable having been set externally, to know that this transaction is, in fact, over and
					// that the byte is actually meant for the next transaction, which means we need to reset the input stream back 1 byte and terminate.
					//
					// This is all handled by inputConnection.peekBytes(...)
					//
					// This inelegant situation could be avoided if we could maybe self-terminate these threads better, i.e. if we could always reliably know when we've reached
					// the end of data for each transaction??
					//
					synchronized(inputConnection.in)
					{
						try
						{
							byte [] peek = inputConnection.peekBytes(methodDesc, connectionThread.logger, new BodyPeeker());
							
							if (!(finished = peek.length == 0))
								firstByte = peek[0];
							else
								connectionThread.logger.log(methodDesc, "Terminating on request - Next transaction has started");
						}
						catch (Exception e)
						{
							finished = true;
							connectionThread.logger.log(methodDesc, "Terminating due to " + e.getClass().getSimpleName() + " (" + e.getMessage() + ") on connection to " + inputConnection.describe());
							
							if (e instanceof WebCollatorException && ((WebCollatorException)e).getErrorCode() == WebCollatorException.END_OF_STREAM)
								stopRequestBodyThread(methodDesc);
						}
					}
					
					if (!stop && !finished)
					{
						//
						// We got a byte, intended for us.
						// We'll put it in a byte array, along with however many more bytes are currently available on the input stream
						//
						byte [] iterationBuffer = null;
						int iterationBytesRead = 1;
						
						bytesRead += iterationBytesRead;
						
						synchronized(webBody)	// Not sure if we really need this serialisation, to this extent, or at all ??? - leaving it in for now though...
						{
							try
							{
								iterationBuffer = inputConnection.readAvailableBytes(methodDesc, connectionThread.logger, (byte)firstByte, 0);
								iterationBytesRead = iterationBuffer.length;
	
								webBody.add(iterationBuffer);
								
								bytesRead += iterationBytesRead - 1;
							}
							catch (Exception e)
							{
								finished = true;
								connectionThread.logger.log(methodDesc, "Terminating due to " + e.getClass().getSimpleName() + " (" + e.getMessage() + ") on connection to " + inputConnection.describe());
								
								if (e instanceof WebCollatorException && ((WebCollatorException)e).getErrorCode() == WebCollatorException.END_OF_STREAM)
									stopRequestBodyThread(methodDesc);
							}
						}
						
						if (!stop && !finished)
						{
							// Check to see if there's any data available to be read from the outputSocket (a sign that we should stop immediately)
							try
							{
								int available = outputConnection.socket.getInputStream().available();
								if((finished = available != 0))
									if (connectionThread.logger.getLogLevel() >= Logger.INFO)
										if (available > 0)
											connectionThread.logger.log(methodDesc, "Terminating because new input data is available from " + outputConnection.describe() + " - Next transaction has started");
										else
											connectionThread.logger.log(methodDesc, "Terminating because connection to " + outputConnection.describe() + " has terminated");
							}
							catch (IOException e)
							{
								finished = true;
								if (connectionThread.logger.getLogLevel() >= Logger.INFO)
									connectionThread.logger.log(methodDesc, "Terminating due to " + e.getClass().getSimpleName() + "(" + e.getMessage() + ") on connection to  " + outputConnection.describe());
							}
							
							if (!stop && !finished && iterationBytesRead > 0)
							{
								// Write any data received to the outputSocket
								try
								{
									outputConnection.writeBytes(methodDesc, connectionThread.logger, iterationBuffer, outputConnection.socket.getSendBufferSize());
									bytesSent += iterationBytesRead;
								}
								catch (Exception e)
								{
									finished = true;
									if (connectionThread.logger.getLogLevel() >= Logger.INFO)
										connectionThread.logger.log(methodDesc, "Terminating due to " + e.getClass().getSimpleName() + "(" + e.getMessage() + ") on connection to " + outputConnection.describe());
								}
							}						
						}
					}
				}
			}
			catch(Throwable thr)
			{
				// Do nothing because sometimes the ssl output stream throws an exception after sending the last byte of data.
				// This can result in a dangling stream/socket.
				finished = true;
				connectionThread.logger.warning(methodDesc, "Terminating due to unexpected " + thr.getClass().getSimpleName() + "(" + thr.getMessage() + ")");
			}	
			
			if (stop && !finished)
				connectionThread.logger.log(methodDesc, "Terminating as requested");
			
			if (bytesRead == bytesSent)
			{
				if (connectionThread.logger.getLogLevel() >= Logger.INFO)
					connectionThread.logger.log(methodDesc, "Transferred " + bytesRead + " bytes from " + inputConnection.describe() + " to " + outputConnection.describe());
			}
			else
				connectionThread.logger.warning(methodDesc, "Data transfer incomplete - Received " + bytesRead + " from " + inputConnection.describe() + ", but sent only " + bytesSent + " to " + outputConnection.describe());
	
			connectionThread.logger.log(methodDesc, "Completed");
			
			connectionThread.deregisterSSLBodyThread(methodDesc, this);
		}
	}

	/**
	 *	Set this thread to end.
	 */
	public final void setEndIt()
	{
		stop = true;
	}

	/**
	 *	Tidy up.
	 */
	private final void stopRequestBodyThread(String methodDesc)
	{		
		methodDesc += ".stopRequestBodyThread";
		
		try
		{
			// If this is the "SSLBodyThread" object processing the entity body of an HTTP response and (-1) is read, need to stop the
			// "SSLBodyThread" that is processing the HTTP request. This will allow streams/sockets to be closed properly.
			if(type == RESPONSE_BODY_TYPE)
			{
				if(requestBodyThread != null)
				{
					// The input stream has closed while processing the entity body of the HTTP response.
					// Stop the thread that is processing the entity body of the HTTP request.
					if(requestBodyThread.isAlive())
					{
						try
						{
							requestBodyThread.interrupt();	// Does this do anything really ?																	
						}
						catch(Throwable ignore){}
					}
					
					try
					{
						requestBodyThread.cleanup(methodDesc);
					}
					catch(Throwable ignore){}
				}				
			}
		}
		catch(Throwable thr)
		{
			connectionThread.logger.warning(methodDesc, "Unexpected " + thr.getClass().getSimpleName(), thr);
		}
	}
	
	
	/**
	 *	This will close the connection to the client (decrypted bytes read from).
	 *	This is only needed by the "SSLBodyThread" object processing the entiry body of
	 *	an HTTP response. It is called on the HTTP request "SSLBodyThread" object to
	 *	indicate that the response streams/socket has closed.
	 */
	public final void cleanup(String methodDesc)
	{	
		methodDesc += ".cleanup(" + (type == REQUEST_BODY_TYPE ? "Request" : "Response") + "BodyReader)";
		
		if(cleanupConnection != null)
			cleanupConnection.close(methodDesc, connectionThread.logger);
	}
}