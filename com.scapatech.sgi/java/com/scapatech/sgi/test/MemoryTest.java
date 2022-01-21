package com.scapatech.sgi.test;

import java.util.ArrayList;

/**
 * @author stefan
 *
 * To change this generated comment edit the template variable "typecomment":
 * Window>Preferences>Java>Templates.
 * To enable and disable the creation of type comments go to
 * Window>Preferences>Java>Code Generation.
 */
public class MemoryTest {
	static Runtime rt = Runtime.getRuntime(); 

	public static void main(String[] args) {
		MemoryTest mt = new MemoryTest();
		
		int ITEMS = 1000;
		
		rt.gc();
		
		mt.doCharArrayTest(ITEMS);
		
		rt.gc();
		
		mt.doStringTest(ITEMS);
	}
	
	
	private void doCharArrayTest(int n) {
		String description = "char[]";
		ArrayList ls = new ArrayList(n);
		long totalMemory = rt.totalMemory();
		long freeMem0 = rt.freeMemory();
		for (int i = 0; i < n; i++) {
			ls.add(new char[0]);	
		}
		long freeMem1 = rt.freeMemory();
		
		System.out.println("Total memory: "+totalMemory);
		System.out.println("Memory usage for "+n+" instances of type "+description+": "+(freeMem0-freeMem1));
	}
	
	private void doStringTest(int n) {
		String description = "java.lang.String";
		
		ArrayList charLs = new ArrayList(n);
		for (int i = 0; i < n; i++) {
			charLs.add(new char[0]);	
		}

		ArrayList ls = new ArrayList(n);
		long totalMemory = rt.totalMemory();
		long freeMem0 = rt.freeMemory();
		for (int i = 0; i < n; i++) {
			ls.add( new String( (char[])charLs.get(i) ) );	
		}
		long freeMem1 = rt.freeMemory();
		
		System.out.println("Total memory: "+totalMemory);
		System.out.println("Memory usage for "+n+" instances of type "+description+": "+(freeMem0-freeMem1));
		
	}

}
