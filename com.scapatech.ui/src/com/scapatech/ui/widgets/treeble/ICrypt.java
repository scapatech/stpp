package com.scapatech.ui.widgets.treeble;

import com.scapatech.controller.testeditmodel.TEMUseageException;

public interface ICrypt
{
	public String scapaEncrypt(String plainText) throws TEMUseageException;
	
	public String scapaDecrypt(String encrypted) throws TEMUseageException;
}
