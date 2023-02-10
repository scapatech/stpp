package com.scapatech.japi;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class ScapaJapi
{
	public static final int SCAPAAPI_SUCCESS = 0;
	
	public static final int LOG_LEVEL_ERROR = 0;
	public static final int LOG_LEVEL_WARNING = 1;
	public static final int LOG_LEVEL_INFO = 2;
	public static final int LOG_LEVEL_VERBOSE = 3;
	public static final int LOG_LEVEL_DEBUG = 4;

	static
	{
		//System.load("c:\\scapa\\dev5\\com.scapatech.api\\runtime\\x64\\scapaapi.dll");
		
		boolean loaded = false;
		
		try
		{
			String arch = System.getProperty("sun.arch.data.model");

			String scapaRoot = new BufferedReader(new InputStreamReader((Runtime.getRuntime().exec("cmd.exe /c echo %SCAPA_ROOT%")).getInputStream())).readLine();
			
			if (scapaRoot != null && scapaRoot.trim().length() > 0 && !scapaRoot.equals("%SCAPA_ROOT%"))
			{
				String path = scapaRoot + "runtime\\" + (arch.indexOf("64") >= 0 ? "x64\\" : "") + "scapaapi.dll"; 
				System.load(path);
				loaded = true;
			}
			else
			{
				String scapaInst = new BufferedReader(new InputStreamReader((Runtime.getRuntime().exec("cmd.exe /c echo %SCAPA_INST%")).getInputStream())).readLine();
			
				if (scapaInst != null && scapaInst.trim().length() > 0 && !scapaInst.equals("%SCAPA_INST%"))
				{
					String path = scapaInst + "scapaapi\\" + (arch.indexOf("64") >= 0 ? "x64\\" : "") + "scapaapi.dll"; 
					System.load(path);
					loaded = true;
				}
			}
		}
		catch (Exception e){}
		
		if (!loaded)
		{
			//System.out.println(System.getProperty("java.library.path"));
			System.loadLibrary("scapaapi");
		}
	}
	
	public ScapaJapiFileSystem Utilities_FileSystem = new ScapaJapiFileSystem();
	
	public void setLogLevel(int level) throws ScapaJapiException
    {
		jniSetLogLevel(level);
    }
	private native int jniSetLogLevel(int level) throws ScapaJapiException;
	
	public int getLogLevel() throws ScapaJapiException
    {
		return jniGetLogLevel();
    }
	private native int jniGetLogLevel() throws ScapaJapiException;

	public int log(String msg, int type) throws ScapaJapiException
    {
		return jniLog(msg, type);
    }
	private native int jniLog(String msg, int type) throws ScapaJapiException;

	public void setConnectBackPort(int port) throws ScapaJapiException
    {
  		jniSetConnectBackPort(port);
    }
	private native int jniSetConnectBackPort(int port) throws ScapaJapiException;
	
	public void setLogArgMaxLen(int maxLen) throws ScapaJapiException
    {
		jniSetLogArgMaxLen(maxLen);
    }
	private native int jniSetLogArgMaxLen(int maxLen) throws ScapaJapiException;
	
	public int getLogArgMaxLen() throws ScapaJapiException
    {
		return jniGetLogArgMaxLen();
    }
	private native int jniGetLogArgMaxLen() throws ScapaJapiException;

	public String getMethodName(short method)
	{
		return jniGetMethodName(method);
	}
	private native String jniGetMethodName(short method);

	public ScapaJapiController controllerConnect(String host, int port) throws ScapaJapiException
	{
		ScapaJapiController controller = new ScapaJapiController(this);
		
		if (controller.connect(host, port) == SCAPAAPI_SUCCESS)
			return controller;
		
		return null;
	}
	
	public String shNewKey(String secret) throws ScapaJapiException
	{
		return jniShNewKey(secret);
	}
	private native String jniShNewKey(String secret) throws ScapaJapiException;

	public int shCacheKey(String key, String val) throws ScapaJapiException
	{
		return jniShCacheKey(key, val);
	}
	private native int jniShCacheKey(String key, String val) throws ScapaJapiException;

	public String shIn(int key, String pl) throws ScapaJapiException
	{
		return jniShIn(key, pl);
	}
	private native String jniShIn(int key, String pl) throws ScapaJapiException;
	
	public String shOut(int key, String en) throws ScapaJapiException
	{
		return jniShOut(key, en);
	}
	private native String jniShOut(int key, String en) throws ScapaJapiException;
	
	public int shSave(String filePath, String data) throws ScapaJapiException
	{
		return jniShSave(filePath, data);
	}
	private native int jniShSave(String filePath, String data) throws ScapaJapiException;
	
	public String shInIntrnl(short type, String pl) throws ScapaJapiException
	{
		return jniShInIntrnl(type, pl);
	}
	private native String jniShInIntrnl(short type, String pl) throws ScapaJapiException;
	
	public String shOutIntrnl(short type, String en) throws ScapaJapiException
	{
		return jniShOutIntrnl(type, en);
	}
	private native String jniShOutIntrnl(short type, String en) throws ScapaJapiException;
	

	public static String[] string2StringArray(String str)
    {
		return string2StringArray(str, ",");
    }
    
    public static String stringArray2String(String [] stringArray)
    {
    	return stringArray2String(stringArray, ",");
    }
    
    public static String [] string2StringArray(String str, String separator)
    {
    	return str == null || str.equals("") ? new String[0] : str.split(separator);
    }
    
    public static String stringArray2String(String [] stringArray, String separator)
    {
		StringBuffer buffy = new StringBuffer();
		if (stringArray != null)
		{
			if (separator == null)
				separator = "";
			
			for (int i=0; i<stringArray.length; i++)
				buffy.append((i==0 ? "" : separator) + stringArray[i]);
		}
		return buffy.toString();
    }
    
    public static ArrayList<String> string2StringList(String str)
    {
    	ArrayList<String> result = new ArrayList<String>();
    	String [] array = string2StringArray(str);
    	for (int i=0; i<array.length; i++)
    		result.add(array[i]);
    	return result;
    }
}
