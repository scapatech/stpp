package com.scapatech.ui.widgets.table;

import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.ui.widgets.treeble.ICrypt;
import com.scapatech.utils.Utilities;

public class CntrlrPwd implements ICrypt
{
	ScapaJapi scapi = new ScapaJapi();
	int iKey;
		
	public CntrlrPwd() throws TEMUseageException
	{
		try
		{
	    	String k =scapi.shNewKey("Controller-Pwd");
			iKey = scapi.shCacheKey(Utilities.getDigest(k), k);
		}
		catch(Exception e)
		{
			throw new TEMUseageException(e.getMessage());
		}
	}
		
	public String scapaEncrypt(String plainText) throws TEMUseageException
	{
		try
		{
			return scapi.shIn(iKey, plainText);
		}
		catch(Exception e)
		{
			throw new TEMUseageException(e.getMessage());
		}
	}

	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		try
		{
			return scapi.shOut(iKey, encrypted);
		}
		catch(Exception e)
		{
			throw new TEMUseageException(e.getMessage());
		}
	}
}
