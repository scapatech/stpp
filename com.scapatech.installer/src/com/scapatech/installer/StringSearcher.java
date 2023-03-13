package com.scapatech.installer;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * For development purposes only - this class was quickly thrown together to remove unused Strings from the main plugin.properties file.
 * 
 * It searches every source file for every token, so it can take quite a while to run.
 * 
 * @author NeilS
 *
 */
public class StringSearcher
{
	public static void main(String[] args) throws IOException
	{
		BufferedReader reader = new BufferedReader(new FileReader("c:\\scapa\\barebones\\com.scapatech.testeditor\\plugin.properties"));
		BufferedWriter writer = new BufferedWriter(new FileWriter("c:\\scapa\\barebones\\com.scapatech.testeditor\\plugin.properties2"));
		
		String line;
		int idx = 0;
		String token;
		boolean keepLine = true;
		int linesCount = 0, removedLinesCount = 0;
		
		while ((line = reader.readLine()) != null)
		{
			keepLine = true;
			
			if (!line.equals(""))
			{
				if ((idx = line.indexOf("= ")) > 0)
				{
					token = line.substring(0, idx - 2).trim();
					
					if (!(token.startsWith("CONCEPT_") || token.startsWith("#CONCEPT_")))
					{
						if (!tokenUsed(token, new File("c:\\scapa\\barebones")))
						{
							removedLinesCount++;
							keepLine = false;
						}
					}
					
					System.out.println(token + " - " + (keepLine ? "KEEP":"REMOVE"));
				}
			}
			
			if (keepLine)
			{
				writer.write(line);
				writer.newLine();
				writer.flush();
			}
			
			linesCount++;
		}
		
		reader.close();
		writer.close();
		
		System.out.println("Finished - Lines:" + linesCount + ", Removed:" + removedLinesCount);
	}
	
	private static boolean tokenUsed(String token, File f) throws IOException
	{
		boolean used = false;
		
		if (f.isDirectory())
		{
			File [] kids = f.listFiles();
			
			for (int i=0; i<kids.length && !used; i++)
				used = tokenUsed(token, kids[i]);
		}
		else
		{
			String fname = f.getName().toUpperCase();
			
			if (fname.endsWith(".JAVA") || fname.equals("MANIFEST.MF") || fname.equals("PLUGIN.XML"))
			{
				BufferedReader reader = new BufferedReader(new FileReader(f));
				String line;

				while ((line = reader.readLine()) != null && !used)
					used = line.indexOf(token) >= 0;
					
				reader.close();
			}
		}
		
		return used;
	}
}
