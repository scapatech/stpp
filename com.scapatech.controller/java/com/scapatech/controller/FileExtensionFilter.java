package com.scapatech.controller;

import java.io.File;
import java.io.FilenameFilter;

public class FileExtensionFilter implements FilenameFilter
{
	String fileExtension;
	
	public FileExtensionFilter(String fileExtension)
	{
		this.fileExtension = fileExtension;
	}
	public boolean accept(File dir, String name)
	{
		return fileExtension == null ? true : name.toLowerCase().endsWith("." + fileExtension.toLowerCase());
	}
}