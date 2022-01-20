package com.scapatech.web.collator.proxy;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public class WebHelperIO
{	
	public static final String UTF8 = "UTF-8";
	
	// Constants used as tips to help describe socket connections, specifically to favour acronyms (e.g. SCP and SSCP) over port numbers.
	protected static final short LOCAL_PORT_SCP = 1;		// The local end of the connection is the Scapa capture proxy (SCP)
	protected static final short REMOTE_PORT_SCP = 2;		// The remote end of the connection is the Scapa capture proxy (SCP)	
	protected static final short LOCAL_PORT_SSCP = 3;		// The local end of the connection is the Scapa secure capture proxy (SSCP)
	protected static final short REMOTE_PORT_SSCP = 4;		// The remote end of the connection is the Scapa secure capture proxy (SSCP)
	
	public static final String getString(byte [] b)
	{
		try
		{
			return new String(b, UTF8);
		}
		catch (UnsupportedEncodingException e)
		{
			int len = b.length;
			StringBuffer sb = new StringBuffer();
			for (int i=0; i<len; i++)
				sb.append((char)b[i]);
			
			return sb.toString();
		}
	}

	public static final byte [] getBytes(String s)
	{
		try
		{
			return s.getBytes(UTF8);
		}
		catch(UnsupportedEncodingException e)
		{
			int len = s.length();
			byte [] bytes = new byte[len];
			for(int i=0; i<len; i++)
				bytes[i] = (byte)s.charAt(i);
			
			return bytes;
		}
	}
	
	public static final void writeStringToSocket(Logger logger, String methodDesc, Socket socket, String str, String outputDesc) throws SocketException, IOException
	{	
		if (str != null)
			writeBytesToSocket(logger, methodDesc, getBytes(str), socket, outputDesc);
	}
	
	public static final void writeBytesToSocket(Logger logger, String methodDesc, byte [] bytes, Socket socket, String outputDesc) throws SocketException, IOException
	{	
		writeBytesToStream(logger, methodDesc, bytes, socket.getOutputStream(), outputDesc, socket.getSendBufferSize());
	}

	public static final void writeBytesToStream(Logger logger, String methodDesc, byte [] bytes, OutputStream outputStream, String outputDesc, int maxWrite) throws IOException
	{	
		if (bytes != null)
		{
			int len = bytes.length;
			
			if (len > 0)
			{
				int i = 0;
				int remains = len;
				
				synchronized(outputStream)
				{
					while (remains > maxWrite)
					{
						outputStream.write(bytes, i++*maxWrite, maxWrite);
						remains -= maxWrite;
					}
					outputStream.write(bytes, i*maxWrite, remains);
				}
				
				if (logger.getLogLevel() >= Logger.DEBUG)
					logger.debug(methodDesc, "Sent " + len + " bytes to " + outputDesc);
			}
		}
	}

	public static final byte [] readBytesFromStream(Logger logger, String methodDesc, InputStream inputStream, String inputDesc, int max) throws WebCollatorException, IOException
	{	
		int b = inputStream.read();	// This will block until data is available, or end-of-stream, or IOException.
		
		if (b == -1)
			throw new WebCollatorException(WebProxyPresentationStrings.END_OF_STREAM_MSG, WebCollatorException.END_OF_STREAM);
		else
			return readAvailableBytesFromStream(logger, methodDesc, inputStream, inputDesc, (byte)b, max);
	}

	public static final byte [] readAvailableBytesFromStream(Logger logger, String methodDesc, InputStream inputStream, String inputDesc, byte startByte, int max) throws WebCollatorException, IOException
	{	
		int available = inputStream.available();
		
		if (max > 0 && (available + 1) > max)
			available = max - 1;
		
		byte [] buffer = new byte[available + 1];
		buffer[0] = (byte)startByte;
		
		if (available > 0)
		{
			int received = inputStream.read(buffer, 1, available);
			
			if (received == available)
			{
				if (logger.getLogLevel() >= Logger.DEBUG)
					logger.debug(methodDesc, "Read " + (received + 1) + " bytes from " + inputDesc);
			}
			else
			{
				if (received == -1)
					throw new WebCollatorException("Unexpected end-of-stream/connection-closed", WebCollatorException.END_OF_STREAM);
				else
					throw new WebCollatorException("Unexpected read failure (" + available + " bytes 'available', but only " + received + " bytes received)");
			}
		}
	
		return buffer;
	}
	
	public static final String readLine(Logger logger, String methodDesc, InputStream inputStream, String inputDesc) throws WebCollatorException, IOException
	{
		StringBuffer line = new StringBuffer();
		int c = -1;
		
		while((char)(c = inputStream.read()) != '\n')
		{
			if(c == -1)
				throw new WebCollatorException(WebProxyPresentationStrings.END_OF_STREAM_MSG, WebCollatorException.END_OF_STREAM);	// Unexpected end of input stream.
			else
				line.append((char)c);
		}
		line.append((char)c);
		
		if (logger.getLogLevel() >= Logger.DEBUG)
			logger.debug(methodDesc, "Read " + line.length() + " bytes from " + inputDesc);
		
		return line.toString();
	}

	public static final byte [] peekBytesFromStream(Logger logger, String methodDesc, InputStream inputStream, String inputDesc, IConnectionPeeker peeker) throws WebCollatorException, IOException
	{
		int peekSize = peeker == null ? 1 : peeker.getPeekSize();
		
		inputStream.mark(peekSize + 1);
		
		byte [] peek = readBytesFromStream(logger, methodDesc, inputStream, inputDesc, peekSize);
		
		if (peeker != null)
		{
			String errorMsg = peeker.validate(peek);
			
			if (errorMsg != null)
			{
				inputStream.reset();
				
				if (logger.getLogLevel() >= Logger.DEBUG)
					logger.debug(methodDesc, errorMsg);
	
				peek = new byte[0];
			}
		}
		
		return peek;
	}

	public static final boolean peekSocket(Logger logger, String methodDesc, Socket socket, InputStream inputStream, String inputDesc, int timeout) throws WebCollatorException, IOException
	{
		boolean dataAvailable = true;
		
		int originalTimeout = socket.getSoTimeout();
		
		socket.setSoTimeout(timeout);
		
		try
		{
			peekBytesFromStream(logger, methodDesc, inputStream, inputDesc, new SocketPeeker(inputDesc));
		}
		catch (InterruptedIOException e)	// Timed-out
		{
			dataAvailable = false;
		}
		
		socket.setSoTimeout(originalTimeout);
		
		return dataAvailable;
	}

	static class SocketPeeker implements IConnectionPeeker
	{
		String connectionDesc = "Unknown";
		
		public SocketPeeker(String connectionDesc)
		{
			this.connectionDesc = connectionDesc;
		}
		public int getPeekSize()
		{
			return 1;
		}
	
		public String validate(byte [] peek)
		{
			return "Data '" + WebHelperIO.getString(peek) + "' available from " + connectionDesc;
		}
	}

	public static String describeServerSocket(ServerSocket socket, String acron)
	{
		return socket == null ? "Null" : ((acron == null || acron.equals("") ? (((socket instanceof SSLServerSocket ? "S" : "") + "SRV")) : acron) + "#" + socket.getLocalPort());
	}

	/**
	 * Generates a unique, id String to represent the connection underlying the supplied socket.
	 * 
	 * The generated id String is based on the local and remote port numbers of the socket, so that sockets
	 * from either side of the connection still generate an id which can be easily associated with the one particular connection.
	 *  
	 * @param socket
	 * @param portNamingTip internal code value optionally stating that one end of the connection corresponds to one of our 2 standard ports (capture-port, and secure-capture-port).
	 * @param portMatch the corresponding port number that's supposed to match the actual socket port number referenced in the portNaming tip.
	 * @return
	 */
	public static String describeSocketConnection(Socket socket, short portNamingTip, int portMatch)
	{
		if (socket == null)
			return "Null";
		else
		{
			// The portNamingTip may tell us that one end of the connection corresponds to one of our 2 server-listening ports (capture-port, and secure-capture-port).
			// The portMatch allows us to confirm the tip, by comparing the socket's actual port with the supplied server-listening port.
			
			int localPort = socket.getLocalPort();
			int remotePort = socket.getPort();
			
			String localPortDesc = "" + localPort;
			String remotePortDesc = "" + remotePort;
			
			boolean remoteIsLocal = socket.getInetAddress().isLoopbackAddress();
			
			if (portMatch > 0)
			{
				switch (portNamingTip)
				{
					case LOCAL_PORT_SCP:
						localPortDesc = localPort == portMatch ? WebProxyPresentationStrings.SCP_ACRON : localPortDesc;
						break;
					case REMOTE_PORT_SCP:
						remotePortDesc = remoteIsLocal && remotePort == portMatch ? WebProxyPresentationStrings.SCP_ACRON : remotePortDesc;
						break;
					case LOCAL_PORT_SSCP:
						localPortDesc = localPort == portMatch ? WebProxyPresentationStrings.SSCP_ACRON : localPortDesc;
						break;
					case REMOTE_PORT_SSCP:
						remotePortDesc = remoteIsLocal && remotePort == portMatch ? WebProxyPresentationStrings.SSCP_ACRON : remotePortDesc;
						break;
				}
			}
			
			return socket == null ? "Null" : ((socket instanceof SSLSocket ? "S" : "") + "CON#" + localPortDesc + "-" + (remoteIsLocal ? "" : (socket.getInetAddress() + ":")) + remotePortDesc);
		}
	}

	public static String describeSocketConnection(Socket socket)
	{
		return describeSocketConnection(socket, (short)0, 0);
	}
}
