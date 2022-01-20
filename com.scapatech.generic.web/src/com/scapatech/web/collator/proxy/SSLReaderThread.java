package com.scapatech.web.collator.proxy;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

/**
 *	This thread will read bytes from one socket and write to the other.
 *
 *	@author		Steven McGovern.
 *	@version	3.0, 10/28/03
 */
public final class SSLReaderThread extends Thread
{	
	public static final int REMOTE_CLIENT_TYPE = 1;
	public static final int LOCAL_CLIENT_TYPE = 2;
	ConnectionThread connectionThread;
	
	WebSocket inputConnection;
	WebSocket outputConnection;
	
	boolean connectionsClosed;
	
	public SSLReaderThread(ConnectionThread connectionThread, WebSocket inputConnection, WebSocket outputConnection, int type) throws WebCollatorException
	{
		super(connectionThread.getName() + "::Secure" + (type == REMOTE_CLIENT_TYPE ? WebProxyPresentationStrings.CLIENT_DESC : WebProxyPresentationStrings.SERVER_DESC) + "Reader");
		
		this.connectionThread = connectionThread;
		
		this.inputConnection = inputConnection;
		this.outputConnection = outputConnection;
	}	
	
	/**
	 *	The run method of this thread - read from one socket and write to the other.
	 */						
	public final void run()
	{							
		String methodDesc = getClass().getSimpleName() + ".run"; 
				
		if (connectionThread.registerSSLReaderThread(methodDesc, this))
		{
			if (inputConnection != null && outputConnection != null)
			{
				String inDesc = inputConnection.describe();
				String outDesc = outputConnection.describe();
				
				if (connectionThread.logger.getLogLevel() >= Logger.INFO)
					connectionThread.logger.log(methodDesc, "Started - Read from " + inDesc + ", write to " + outDesc);
	
				int totalBytesRead = 0;
				int totalBytesSent = 0;
				
				int iteration = 0;
				boolean finished = false;
				
				try
				{
					while(!finished)
					{
						methodDesc = getClass().getSimpleName() + ".run-i" + ++iteration;
						
						int iterationBytesRead = 0;
						byte [] iterationBuffer = new byte[0];
						
						try
						{
							// Read the next available data from the readSocket into the iterationBuffer
							//
							// NB - it seems we can't use the inputConnection.readBytes function here (presumably something to do with its use of a BufferedInputStream by default).
							// Not sure why yet but capture hangs unless we read from the socket's normal input stream??
							//
							iterationBuffer = WebHelperIO.readBytesFromStream(connectionThread.logger, methodDesc, inputConnection.socket.getInputStream(), inDesc, 0);
							//iterationBuffer = inputConnection.readBytes(methodDesc, connectionThread.logger);
							
							iterationBytesRead = iterationBuffer.length;
							totalBytesRead += iterationBytesRead;
							
							if (iterationBytesRead > 0)
							{
								try
								{
									// Write any data in the iterationBuffer to the writeSocket
									outputConnection.writeBytes(methodDesc, connectionThread.logger, iterationBuffer, outputConnection.socket.getSendBufferSize());
									
									totalBytesSent += iterationBytesRead;
								}
								catch (Exception e)
								{
									finished = true;
									if (connectionThread.logger.getLogLevel() >= Logger.INFO)
										connectionThread.logger.log(methodDesc, "Terminating due to " + e.getClass().getSimpleName() + " (" + e.getMessage() + ") on connection to " + outDesc);
								}
							}
						}
						catch (Exception e)
						{
							finished = true;
							if (connectionThread.logger.getLogLevel() >= Logger.INFO)
								connectionThread.logger.log(methodDesc, "Terminating due to " + e.getClass().getSimpleName() + " (" + e.getMessage() + ") on connection to " + inDesc);
						}
					}
				}
				catch(Throwable thr)
				{	
					connectionThread.logger.warning(methodDesc, "Terminating due to unexpected " + thr.getClass().getSimpleName() + " (" + thr.getMessage() + ")");
				}				
				
				if (totalBytesRead == totalBytesSent)
				{
					if (connectionThread.logger.getLogLevel() >= Logger.INFO)
						connectionThread.logger.log(methodDesc, "Transferred " + totalBytesRead + " bytes from " + inDesc + " to " + outDesc);
				}
				else
					connectionThread.logger.warning(methodDesc, "Data transfer incomplete - Received " + totalBytesRead + " from " + inDesc + ", but sent only " + totalBytesSent + " to " + outDesc);
				
				closeConnections(methodDesc);
			}
			else
				connectionThread.logger.warning(methodDesc, "Unexpected problem - Input and/or output connection is null");
			
			connectionThread.logger.log(methodDesc, "Completed");
			
			connectionThread.deregisterSSLReaderThread(methodDesc, this);
		}
	}
	
	public final synchronized void closeConnections(String methodDesc)
	{			
		methodDesc += ".closeConnections";
		
		if (connectionsClosed)
			connectionThread.logger.debug(methodDesc, "Connections already closed");
		else
		{
			connectionsClosed = true;
			
			if (outputConnection != null)
				outputConnection.close(methodDesc, connectionThread.logger);
		}
	}		
}