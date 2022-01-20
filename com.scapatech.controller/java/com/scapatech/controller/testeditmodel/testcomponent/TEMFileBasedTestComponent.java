package com.scapatech.controller.testeditmodel.testcomponent;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMFileBasedTestComponent extends TEMTestComponent
{
	protected File file;
	
	public TEMFileBasedTestComponent(TEMElement parent) 
	{
		super(parent);
	}
	
	public File getFile()
	{
		return file;
	}
	
	public void setFile(File file)
	{
		 this.file = file;
	}
	
	public void refreshFromFile() throws DocumentHelperException, TEMInvalidTestException
	{
		setDomElement(((new DocumentHelper()).fetchScapaDocFromXMLContainer(file.getPath(), false)).getDocumentElement());
	}
	
	public void save() throws IOException, TEMInvalidTestException, DocumentHelperException
	{
		BufferedWriter writer = new BufferedWriter(new FileWriter(file));
		writer.write(new DocumentHelper().convertDocumentToStringNoDTD(getDomElement().getOwnerDocument()));
		writer.flush();
		writer.close();
	}
}