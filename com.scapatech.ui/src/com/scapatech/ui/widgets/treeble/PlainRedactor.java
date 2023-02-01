package com.scapatech.ui.widgets.treeble;

import com.scapatech.controller.testeditmodel.TEMUseageException;

public class PlainRedactor implements ICrypt 
{
	public String getEncryptionBlockingMsg()
	{
		return null;
	}
	public String scapaEncrypt(String plainText) throws TEMUseageException
	{
		return plainText;
	}
	public String scapaDecrypt(String encrypted) throws TEMUseageException
	{
		return encrypted;
	}

}
