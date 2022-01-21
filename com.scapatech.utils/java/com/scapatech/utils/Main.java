/*
 * @(#)Scapa.java      16/02/00
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon Clarke, after Neil Sanderson.
 *
 */

package com.scapatech.utils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Main
{
  static public void main(String args[])
  {
    // Set the standard path property of Utilities
    // from the the java property called "scapa.root"
    // if and only if such a java property exists

    if (System.getProperty("scapa.root") != null)
    {
      Utilities.setStdPath(System.getProperty("scapa.root"));
    }
    
    // Scan the arguments which are structured as follows ...
    // optional scapa utilities standard path
    // mandated scapa tool main name, with prepended plus
    // optional scapa tool main arguments

    if (! (args.length > 0))
    {
        doUsage();
    }
    
    int toolBase = -1;

    for (int i = 0; i < args.length; i++)
    {
	    if (! args[i].startsWith("-"))
	    {
	        toolBase = i;
	        break;
	    }
	    
	    if (args[i].startsWith("-D"))
	    {
	        String pair = args[i].substring(2);
	        int index = pair.indexOf("=");
	        
	        if (index < 0)
	        {
	            doUsage();
	        }
	        
	        String name = pair.substring(0, index);
	        String value = pair.substring(index + 1);
	        
	        Utilities.setProperty(name, value);
	    }
	    else
	    {
	        doUsage();
	    }	    
	}

    if (toolBase < 0)
    {
      doUsage();
    }

    String    toolName = args[toolBase];
    int       toolArgc = args.length - (1 + toolBase);
    String [] toolArgv = new String[toolArgc];
    
    for (int i = 0; i < toolArgc; i++)
    {
    	toolArgv[i] = args[toolBase + 1 + i];
    }

    // load tool class

    Class toolClass = null;

    try
    {
      toolClass = Class.forName(toolName);
    }
    catch (java.lang.ClassNotFoundException e)
    {
      doError("Cannot load class " + toolName + " - ClassNotFoundException : " + e.getMessage());
    }

    // find tool main

    Method toolMain = null;

    try
    {
      Class [] parameterTypes = new Class[1];
      parameterTypes[0] = toolArgv.getClass();

      toolMain = toolClass.getDeclaredMethod("main", parameterTypes);
    }
    catch (NoSuchMethodException e)
    {
      doError("Cannot find method main - NoSuchMethodException : " + e.getMessage());
    }
    catch (SecurityException e)
    {
      doError("Cannot find method main - SecurityException : " + e.getMessage());
    }

    // call tool main

    try
    {
      Object [] parameterValues = new Object[1];
      parameterValues[0] = toolArgv;

      toolMain.invoke(null, parameterValues);
    }
    catch (IllegalAccessException e)
    {
      doError("Cannot call method main - IllegalAccessException : " + e.getMessage());
    }
    catch (IllegalArgumentException e)
    {
      doError("Cannot call method main - IllegalArgumentException : " + e.getMessage());
    }
    catch (InvocationTargetException e)
    {
      Exception ee = (Exception) e.getTargetException();
      System.err.println("InvocationTargetException : " + ee.getClass().getName() + " : " + ee.getMessage());
      ee.printStackTrace();
      doExit(1);
    }
    catch (NullPointerException e)
    {
      doError("Cannot call method main - NullPointerException : " + e.getMessage());
    }
    
    // success
    
    doExit(0);
  }

  static void doUsage()
  {
    doError("Usage: ScaPA [options] <main> [args]\nOptions: -D<name>=<value>");
  }
  
  static void doError(String msg)
  {
    System.out.println(msg);
    doExit(1);
  }
  
  static void doExit(int val)
  {
     System.out.println("\nPress [Return] to exit " + val);

     try
     {
       System.in.read();
       System.in.close();
     }
     catch (java.io.IOException e){}
    
    System.exit(val);
  }
}
