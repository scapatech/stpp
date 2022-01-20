/*
 * @(#)Channel.java      09/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

import com.scapatech.utils.ScapaProgressListener;

public class Channel extends Object
{
    protected Socket socket;
    protected InputStream inStream;
    protected OutputStream outStream;

    public Channel(Socket socket) throws IOException
    {
        this.socket = socket;
        this.socket.setTcpNoDelay(true);
        
        inStream = socket.getInputStream();
        outStream = socket.getOutputStream();
    }
    
    public Channel(String hostName, int portNumber) throws IOException//, IllegalArgumentException
    {
        this(new Socket(hostName, portNumber));
    }

    public void disconnect() throws IOException
    {
    	if (socket != null)
    		socket.close();
    }
    
    public boolean isConnected() throws IOException
	{
    	if (socket != null)
    		return socket.isConnected();
    	
    	return false;
	}
    
    public Socket getSocket()
    {
    	return socket;
    }

    public void send(byte [] data, int length) throws IOException
    {
        outStream.write(data, 0, length);
        outStream.flush();
    }

    public void send(byte [] data) throws IOException
    {
        send(data, data.length);
    }

    public void recv(byte [] data, int offset, int length, ScapaProgressListener spg) throws IOException
    {
        int total = 0;
        int bytes = 0;

        try {

            spg.newSection("",0,length,"bytes");

            while (total < length)
            {
                bytes = inStream.read(data, (offset + total), (length - total));
                total += bytes;
                try {
                    spg.incrementLoading(total,0);
                } catch (Exception e) {}
            }
            
            try {
                spg.finishedAllSections();
            } catch (Exception e) {}
        
        } catch (IOException x) {
            spg.error(x.getMessage());
            throw x;
        }//end try catch
    }
    
    public void recv(byte [] data, int offset, int length) throws IOException
    {
        int total = 0;
        int bytes = 0;

        while (total < length)
        {
            bytes = inStream.read(data, (offset + total), (length - total));
            
            if (bytes < 0)
            	throw new IOException("Scapa Channel failed on SocketInputStream.read()");
            
            total += bytes;
        }
    }

    public void recv(byte [] data, int length, ScapaProgressListener spg) throws IOException
    {
        recv(data, 0, length, spg);
    }
    
    public void recv(byte [] data, int length) throws IOException
    {
        recv(data, 0, length);
    }

    public void recv(byte [] data) throws IOException
    {
        recv(data, data.length);
    }
    
    public void recv(byte [] data, ScapaProgressListener spg) throws IOException
    {
        recv(data, data.length,spg);
    }
}


