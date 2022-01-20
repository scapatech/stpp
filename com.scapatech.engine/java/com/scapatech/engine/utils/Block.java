package com.scapatech.engine.utils;

import java.io.*;
import com.scapatech.engine.sea.SeaException;

public class Block
{
	byte [] bytes;
	
	/**
	 * Constructor
	 * @param path the absolute path of the file whose byte contents
	 * will constitute this <code>Block</code>
	 */
	public Block(String path) throws SeaException
	{
	    System.out.println("Constructing Block");
	    File file = new File(path);
	    
        try
        {
	        bytes = new byte[(int)file.length()];
    	    
	        (new FileInputStream(file)).read(bytes);
	        
	        System.out.println("Constructed Block (size = " + file.length() + ")");
	    }
	    catch (FileNotFoundException e)
	    {
	        throw new SeaException("Problem reading :\n\"" + path + "\".\n\nFile not found");
	    }    
	    catch (IOException e)
	    {
	        throw new SeaException("Problem reading :\n\"" + path + "\".\n\n" + e.getMessage());
	    }    
	}
	
	public Block(byte [] data)
	{
		this.bytes = new byte[data.length];
		
		for (int i = 0; i < data.length; i++)
		{
			bytes[i] = data[i];
		}
	}
	
	public boolean equals(Block that)
	{
		return bytes.equals(that.getBytes());
	}
	
	public byte [] getBytes()
	{
		return bytes;
	}
}