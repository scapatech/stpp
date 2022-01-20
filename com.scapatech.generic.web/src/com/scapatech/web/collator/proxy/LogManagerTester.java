package com.scapatech.web.collator.proxy;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import com.scapatech.utils.logger.BaseFormattedLogger;

public class LogManagerTester
{
	public static void main(String[] args)
	{
		try
		{
			String content = new Scanner(new File("C:\\Users\\NeilS_000\\Desktop\\ProblemQuery.txt")).useDelimiter("\\Z").next();
			
			LogManager lm = new LogManager(new BaseFormattedLogger(), false,"","",true,"",null,false,true,true,true,true,false,true);
			
			lm.test(content);
		}
		catch (FileNotFoundException e)
		{
			e.printStackTrace();
		}
	}
}
