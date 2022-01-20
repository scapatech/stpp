package com.scapatech.web.collator.proxy;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.zip.GZIPInputStream;

import com.scapatech.web.collator.WebCollatorException;

public class WebBody extends WebCache
{
	private static final long serialVersionUID = -6887722403150711059L;

	WebTransaction transaction;
	
	byte [] decoded;
	
	public WebBody(WebTransaction transaction)
	{
		super();
		
		this.transaction = transaction;
	}
	
	public String getString()
	{
		try
		{
			try
			{
				return new String(decode(), transaction.contentCharset);
			}
			catch (UnsupportedEncodingException e)
			{
				return new String(decode());
			}
		}
		catch (WebCollatorException e)
		{
			return new String(getBytes());
		}
	}
	
	public byte [] decode() throws WebCollatorException
	{
		if (decoded == null)
		{
			byte [] bytes = getBytes();
			
			if (transaction.contentLength >= 0)
			{
				if (length < transaction.contentLength)
					throw new WebCollatorException("Only " + length + " bytes out of " + transaction.contentLength + " received so far");
			}
			else if (transaction.transferEncoding.equalsIgnoreCase("chunked"))
				bytes = dechunk(bytes);
			
			if (transaction.contentEncoding.equalsIgnoreCase("gzip"))
				bytes = gunzip(bytes);
			
			//if (transaction.contentSubType.equalsIgnoreCase("x-www-form-urlencoded"))
			//	bytes = urlDecode(bytes);
			
			decoded = bytes;
		}

		return decoded;
	}
	
	private byte [] dechunk(byte [] chunked) throws WebCollatorException
	{
		WebCache dechunked = new WebCache();
		
		int index = 0;
		
		while (index >= 0)
			index = nextChunk(chunked, index, dechunked);

		return dechunked.getBytes();
	}
	
	private int nextChunk(byte [] bytes, int index, WebCache cache) throws WebCollatorException
	{
		byte b;
		StringBuffer buf = new StringBuffer();
		
		int maxIndex = bytes.length - 1;
		
		while (index < maxIndex && (b=bytes[index++]) != '\r')
			buf.append((char)b);
		
		if ((b=bytes[++index]) != '\n')
		{
			try
			{
				int chunkSize = Integer.parseInt(buf.toString(), 16);
				
				if (chunkSize > 0)
				{
					if (index + chunkSize < maxIndex)
					{
						byte [] chunk = new byte[chunkSize];
						
						for (int i=0; i<chunkSize; i++)
							chunk[i] = bytes[index++];
						
						if (index < (maxIndex - 1) && bytes[index++] == '\r' && bytes[index++] == '\n')
							cache.add(chunk);	// Success
						else
							throw new WebCollatorException("Invalid Chunking - Chunk not terminated with Carriage-Return, Line-Feed");
					}
					else
						throw new WebCollatorException("Invalid Chunking - Chunk size (" + chunkSize + ") exceeds data size (" + (maxIndex + 1) + ")");
				}
				else
					index = -1;	// Finished (chunk size 0)
			}
			catch (NumberFormatException e)
			{
				throw new WebCollatorException("Invalid Chunking - Failed to parse chunk size");
			}
		}
		else
			throw new WebCollatorException("Invalid Chunking - Carriage-Return character not followed by Line-Feed character");
	
		return index;
	}
	
	private byte [] gunzip(byte [] gzipped) throws WebCollatorException
	{
		try
		{
			GZIPInputStream zipStream = new GZIPInputStream(new ByteArrayInputStream(gzipped));
			
			BufferedReader reader = new BufferedReader(new InputStreamReader(zipStream, transaction.contentCharset));
	        StringBuffer gunzipped = new StringBuffer();
	        String line;
	        while ((line=reader.readLine()) != null)
	        	gunzipped.append(line);
	        
	        return gunzipped.toString().getBytes(transaction.contentCharset);

			/*
			GZIPInputStream inputStream = new GZIPInputStream(new ByteArrayInputStream(gzipped));
			WebCache cache = new WebCache();
			boolean finished = false;
			byte [] tmp = new byte[1024];
			int i=0;
			
			while (!finished)
			{
				int read = inputStream.read(tmp);
				
				transaction.connectionThread.logger.debug("gunzip[" + ++i + "]", "Read " + read + " bytes:[" + new String(tmp) + "]");
				
				if (!(finished = read == -1))
					cache.add(tmp, 0, read);
			}
			
			inputStream.close();
			
			return cache.getBytes();
			*/
		}
		catch (Exception e)
		{
			throw new WebCollatorException("Invalid Gzipping - Unexpected " + e.getClass().getSimpleName() + " (" + e.getMessage() + ")");
		}		
	}
}
