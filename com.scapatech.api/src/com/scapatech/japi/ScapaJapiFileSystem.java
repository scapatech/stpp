package com.scapatech.japi;

public class ScapaJapiFileSystem
{
	public void dumpToFile(String filePath, String fileContent, boolean overwrite) throws ScapaJapiException
	{
		jniDumpToFile(filePath, fileContent, overwrite);
	}
	private native int jniDumpToFile(String filePath, String fileContent, boolean overwrite) throws ScapaJapiException;
}
