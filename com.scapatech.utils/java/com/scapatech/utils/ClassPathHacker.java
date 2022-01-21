package com.scapatech.utils;

import java.lang.reflect.*;
import java.net.*;
import java.io.*;
import java.util.*;

public class ClassPathHacker {

	private static final Class[] parameters = new Class[]{URL.class};

	public static void addFile(String s) throws IOException {
		File f = new File(s);
		addFile(f);
	}//end method

	public static void addFile(File f) throws IOException {
		addURL(f.toURL());
	}//end method

	public static void addURL(URL u) throws IOException {
		
		URLClassLoader sysloader = (URLClassLoader)ClassLoader.getSystemClassLoader();
		Class sysclass = URLClassLoader.class;

		try {
			Method method = sysclass.getDeclaredMethod("addURL",parameters);
			method.setAccessible(true);
			method.invoke(sysloader,new Object[]{ u });
		} catch (Throwable t) {
			t.printStackTrace();
			throw new IOException("Error, could not add URL to system classloader");
		}//end try catch
		
	}//end method

	public static void main(String[] args) {

		if (args.length == 0) {
			System.out.println("Usage: ClassPathHacker [-addcp <url>] <class1> <class2> ... <classN>");
			System.exit(0);
		}//end if

		ArrayList classes = new ArrayList();

		for (int i = 0; i < args.length; i++) {
			if (args[i].equalsIgnoreCase("-addcp")) {
				
				try {
					addFile(args[++i]);
					System.out.println("added "+args[i]+" to classpath");
				} catch (IOException e) {
					e.printStackTrace();
				}

			} else {
				
				classes.add(args[i]);
		
			}//end if
		}//end for

		for (int i = 0; i < classes.size(); i++) {	
		
			String cname = (String)classes.get(i);
		
			try {
				Class c = Class.forName(cname);
				System.out.println("CLASS LOADED OK! "+c);
			} catch (Exception e) {
				System.out.println("CLASS LOAD FAILED! "+cname);
			}
			
		}//end for
	
	}

}//end class
