package com.scapatech.utils;

import java.util.HashMap;

import org.eclipse.core.runtime.Platform;

public class PresentationStrings
{
	static HashMap<String, String> strings = new HashMap<String, String>();
	
	public static void set(String key, String value)
	{
		strings.put(key, value);
	}
	
	public static String get(String key)
	{
		String s = strings.get(key);
		return s == null ? key : s;
	}
	
	public static String get(String key, String[] args)
	{
		try
		{
			return replaceString(get(key), args);
		}
		catch (Throwable t)
		{
			return key;
		}
	}
	
	private static String replaceString(String key, String[] args) 
	{
		StringBuffer sb = new StringBuffer(key);

		for (int i = 0; i < args.length; i++) 
		{
			if (args[i] == null) continue;

			String search = "%"+(i+1);
			int searchlen = search.length();

			int n = indexOf(sb,search,0);	
			while (n != -1) {
				sb.replace(n,n+searchlen,args[i]);
				n = indexOf(sb,search,n);
			}
		}
		
		return sb.toString();
	}
	
	public static int indexOf(StringBuffer in, String str, int fromIndex)
	{
		if(in == null)
			return -1;
		
		if(str == null)
			str = "";
			
		int lengthIn = in.length();
		int lengthStr = str.length();

		if(lengthIn < lengthStr)
			return -1;

		if(fromIndex > lengthIn)
		{
			if (lengthIn == 0 && fromIndex == 0 && lengthStr == 0)
				return 0;
			return -1;
		}
		
		if(fromIndex < 0)
			fromIndex = 0;
			
		if(lengthStr == 0)
			return fromIndex;
			
		int strPos = 0;
		for(int i=fromIndex; i<lengthIn; i++)
		{
			if(in.charAt(i) == str.charAt(strPos))
			{
				strPos++;
				if(strPos == lengthStr)
					return i-lengthStr+1;
			}
			else
				strPos = 0;	
		}
		
		return -1;
	}
}
