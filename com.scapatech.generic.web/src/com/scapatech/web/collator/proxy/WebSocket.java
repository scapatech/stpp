package com.scapatech.web.collator.proxy;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public class WebSocket
{
	Socket socket;
	InputStream in;
	OutputStream out;
	String name;
	String desc;
	boolean closed;

	public WebSocket(Socket socket, InputStream in, OutputStream out, String name, String desc)
	{
		this.socket = socket;
		this.in = in;
		this.out = out;
		this.name = name;
		this.desc = desc == null ? WebHelperIO.describeSocketConnection(socket) : desc;
	}
	
	public WebSocket(Socket socket, int bufSize, String name, String desc) throws IOException
	{
		this(socket, new BufferedInputStream(socket.getInputStream(), bufSize), socket.getOutputStream(), name, desc);
	}
	
	public String describe()
	{
		return name + ":(" + desc + ")";
	}
	
	public int available() throws IOException
	{
		return in.available();
	}
	
	public void mark(int range)
	{
		in.mark(range);
	}
	
	public void reset() throws IOException
	{
		in.reset();
	}
	
	public int read() throws IOException
	{
		return in.read();
	}

	public String readLine(String methodDesc, Logger logger) throws WebCollatorException, IOException
	{
		return WebHelperIO.readLine(logger, methodDesc, in, describe());
	}
	
	public byte [] readBytes(String methodDesc, Logger logger) throws WebCollatorException, IOException
	{
		return readBytes(methodDesc, logger, 0);
	}
	
	public byte [] readBytes(String methodDesc, Logger logger, int max) throws WebCollatorException, IOException
	{	
		return WebHelperIO.readBytesFromStream(logger, methodDesc, in, describe(), max);
	}

	public byte [] readAvailableBytes(String methodDesc, Logger logger, byte startByte, int max) throws WebCollatorException, IOException
	{	
		return WebHelperIO.readAvailableBytesFromStream(logger, methodDesc, in, describe(), startByte, max);
	}
	
	public byte [] peekBytes(String methodDesc, Logger logger, IConnectionPeeker peeker) throws WebCollatorException, IOException
	{
		return WebHelperIO.peekBytesFromStream(logger, methodDesc, in, describe(), peeker);
	}

	public void write(String methodDesc, Logger logger, String data) throws IOException
	{
		writeBytes(methodDesc, logger, WebHelperIO.getBytes(data), socket.getSendBufferSize());
	}
	
	public void writeBytes(String methodDesc, Logger logger, byte [] bytes, int maxWrite) throws IOException
	{	
		WebHelperIO.writeBytesToStream(logger, methodDesc, bytes, out, describe(), maxWrite);
	}

	public void close(String methodDesc, Logger logger)
	{
		if (closed)
			logger.debug(methodDesc, "Connection to " + describe() + " is already closed");
		else
		{
			closed = true;
			
			if (out != null)
			{
				try { out.close(); } catch(Throwable ignore){}
			}
			
			if (in != null)
			{
				try { in.close(); } catch(Throwable ignore){}
			}
			
			if (socket != null)
			{
				try
				{
					socket.close();
					logger.debug(methodDesc, "Closed connection to " + describe());
				}
				catch(Throwable ignore){}
			}
		}
	}
}
