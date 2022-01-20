package com.scapatech.web.collator.proxy;

import com.scapatech.utils.HexData;

public class Removees
{
	static final String DELIM = "_SCAPA_LIST_DELIM_";
	String [] removees;
	
	public Removees(String [] removees)
	{
		this.removees = removees;
	}
	
	public Removees(String encoded)
	{
		String s = HexData.hexStringToString(encoded);
		removees = s.contains(DELIM) ? s.split(DELIM) : new String[]{s};
	}
	
	public String encode()
	{
		StringBuffer buf = new StringBuffer();
		
		for (int i=0; i<removees.length; i++)
			buf.append((i == 0 ? "" : DELIM) + removees[i]);
		
		return HexData.stringToHexString(buf.toString());
	}
}
