package com.scapatech.web.collator.proxy;

import java.util.ArrayList;

/**
 * General purpose class, used to cache a collection of byte arrays efficiently.
 * 
 * @author NeilS_000
 *
 */
public class WebCache extends ArrayList<byte[]>
{
	private static final long serialVersionUID = -5036981318176414662L;

	int length;
	
	public int getLength()
	{
		return length;
	}
	
	public boolean add(byte [] bytes)
	{
		boolean added = true;

		synchronized(this)
		{
			if (super.add(bytes))
				length += bytes.length;
			else
				added = false;
		}
		
		return added;
	}
	
	public void clear()
	{
		super.clear();
		length = 0;
	}
	
	public boolean add(byte [] bytes, int offset, int max)
	{
		int size = bytes.length;
		
		if (max < size - offset)
		{
			byte [] tmp = new byte[max];
			
			for (int i=0; i<max; i++)
				tmp[i] = bytes[i+offset];
			
			return add(tmp);
		}
		else
			return add(bytes);
	}
	
	public boolean replaceWith(byte [] bytes)
	{
		synchronized(this)
		{
			clear();
			return add(bytes);
		}
	}
	
	public byte [] getBytes()
	{
		byte [] all = new byte[0];
		
		int size = size();
		
		if (size > 0)
		{
			if (size == 1)
				all = get(0);
			else
			{
				synchronized(this)
				{
					all = new byte[length];
	
					int i = 0;
					for (int j=0; j<size; j++)
					{
						byte[] bytes = get(j);
						int len = bytes.length;
						
						for (int k=0; k<len; k++)
							all[i++] = bytes[k];
					}
					
					clear();
					add(all);
				}
			}
		}
		
		return all;
	}
}
