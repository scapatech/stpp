package com.scapatech.utils.xentool;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.utils.xentool.exceptions.ScapaXenToolParseException;

public class ParsingTester {

	/**
	 * @param args
	 */
	public static void main(String[] args)
	{
		String methodDesc = "ParsingTester";
		try
		{
			String content = new Scanner(new File("C:\\Users\\NeilS_000\\Desktop\\derek_capita_xentool\\GetXenAppNames_response.txt")).useDelimiter("\\Z").next();
			
			String regex = "CTX_Application=([^&]*?\\.(Scapa3B26[^&]*?))&.*?title=['\"][^'\"]+['\"]";
			
			String [] result = null;
			
			int groups = 3;
			
			Matcher matcher = Pattern.compile(regex, Pattern.DOTALL).matcher(content);
			
			if (matcher.find())
			{
				if (matcher.groupCount() >= (groups - 1))
				{
					result = new String[groups];
					
					for (int i=0; i<groups; i++)
						result[i] = matcher.group(i);
					
					System.out.println(result[1]);
					System.out.println(result[2]);
					
				}
				else
					new ScapaXenToolParseException(methodDesc + " - Response parsing failed. " + groups + " matching groups required (including group 0), but only " + (matcher.groupCount() + 1) + " matched. Regex:[" + regex + "], Response:[\r\n" + content + "\r\n]").printStackTrace();
			}
			else
				new ScapaXenToolParseException(methodDesc + " - Response parsing failed. No match found. Regex:[" + regex + "], Response:[\r\n" + content + "\r\n]").printStackTrace();

		}
		catch (FileNotFoundException e)
		{
			e.printStackTrace();
		}
	}
}
