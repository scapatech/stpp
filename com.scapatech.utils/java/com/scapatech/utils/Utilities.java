/*
 * @(#)Utilities.java      09/12/98
 *
 * Copyright (c) 1998 Scapa Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils;


import java.awt.Rectangle;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.SimpleTimeZone;
import java.util.StringTokenizer;
import java.util.TimeZone;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import sun.management.VMManagement;

 public class Utilities
 {
	 public static final String SCAPA_VER = "3.5.0";
	 
	 public static final String SCAPA_ROOT_ENVAR = "SCAPA_ROOT";
	 
	 public static final String WINDOWS_OS = "Windows";
	 
	 private static final String FALLBACK_SCAPA_ROOT_WIN32 = "C:\\Program Files (x86)\\Scapa Platform\\scapatools\\eclipse\\plugins\\com.scapatech.hyades.core_" + SCAPA_VER;
	 private static final String FALLBACK_SCAPA_ROOT_LINUX = "/usr/local/scapa";
	 private static final String PATH_SEPERATOR = File.separator;
	 private static final char PATH_SEPERATOR_CHAR = File.separatorChar;
   
	 private static String APP_LAUNCH_COMMAND = "bin"+PATH_SEPERATOR_CHAR+"launch.exe";
	 private static String APP_LAUNCH_ARGS = " --windows -Xmx256m ";
	 
	 public static final String TEXT_ENCODING = "UTF-8";
	 
	 private static final Hashtable properties = new Hashtable();
	 
	 public static String getRelativeResource(String absoluteResource)throws Throwable
	 {
		String wee = absoluteResource;

		if(!wee.startsWith("http://") && !wee.startsWith("https://")) //$NON-NLS-1$ $NON-NLS-2$ 
		{
			return absoluteResource;
		}

		String regExp = "https?://[^/]+(/.*)"; //$NON-NLS-1$
		Pattern p = Pattern.compile(regExp, 
		        					Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
		Matcher m1 = p.matcher(absoluteResource);

		if (m1.find()) 
		{
			return m1.group(1);
		}

		return null;
	}
   
    /**
     * Pack a byte into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the byte
     */
    public static void packByte(byte data[], short offset, byte value)
    {
        int other = value;

        data[offset + 0] = (byte)(other & 255);
    }

    /**
     * Pack a short into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the short
     */
    public static void packShort(byte data[], short offset, short value)
    {
        short other = value;

        data[offset + 0] = (byte)(other & 255);
        other = (short)(other >> 8);
        data[offset + 1] = (byte)(other & 255);

    }

    /**
     * Pack an integer into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the integer
     */
    public static void packInt(byte data[], short offset, int value)
    {
        int other = value;

        data[offset + 0] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 1] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 2] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 3] = (byte)(other & 255);

    }

    /**
     * Pack a long into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the long
     */
    public static void packLong(byte data[], short offset, long value)
    {
        long other = value;

        data[offset + 0] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 1] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 2] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 3] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 4] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 5] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 6] = (byte)(other & 255);
        other = other >> 8;
        data[offset + 7] = (byte)(other & 255);
    }

    /**
     * Pack a float into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the float
     */
    public static void packFloat(byte data[], short offset, float value)
    {
        packInt(data, offset, Float.floatToIntBits(value));
    }

    /**
     * Pack a double into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the double
     */
    public static void packDouble(byte data[], short offset, double value)
    {
        packLong(data, offset, Double.doubleToLongBits(value));
    }

    /**
     * Pack a string into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the string
     */
    public static void packString(byte data[], short offset, String value)
    {
        byte other[] = value.getBytes();
        int  length  = other.length;
        for (int i = 0; i < length; i++)
        {
            data[offset + i] = other[i];
        }
        data[offset + length] = (byte)0;
    }

    /**
     * Unpack a byte from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the byte
     */
    public static byte unpackByte(byte data[], short offset)
    {
        byte other = data[offset];
        return other;
    }

    /**
     * Unpack a short from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the short
     */
    public static short unpackShort(byte data[], short offset)
    {
        short other = (short)(((data[offset + 0] & 255) << (8 * 0))|
                              ((data[offset + 1] & 255) << (8 * 1)));
        return other;
    }

    /**
     * Unpack an int from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the int
     */
    public static int unpackInt(byte data[], short offset)
    {
        int other = 0;

        for (int i=0; i<4; i++)
        {
            int j = (4 - 1) - i;
            other = (other << 8) | (data[offset + j] & 255);
        }

        return other;
    }

    /**
     * Unpack a long from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the long
     */
    public static long unpackLong(byte data[], short offset)
    {
        long other = 0L;

        for (int i=0; i<8; i++)
        {
            int j = (8 - 1) - i;
            other = (other << 8) | (data[offset + j] & 255);
        }

        return other;
    }

    /**
     * Unpack a string from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the string
     */
    public static String unpackString(byte data[], short offset)
    {
        String other = "";
        int i = offset;

        while (i < data.length && data[i] != (byte)0)
        {
            other += (char)data[i];
            i++;
        }
        return other;
    }

    /**
     * Unpack a float from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the float
     */
    public static float unpackFloat(byte data[], short offset)
    {
        return Float.intBitsToFloat(unpackInt(data, offset));
    }

    /**
     * Unpack a double from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the double
     */
    public static double unpackDouble(byte data[], short offset)
    {
        return Double.longBitsToDouble(unpackLong(data, offset));
    }

    public static synchronized void printString(String stuff)
    {
        System.out.println(stuff);
    }
    
	public static boolean isBlank(String str)
	{
		return str == null || str.trim().equals("");
	}

    public static void setProperty(String name, String value)
    {
        properties.put(name, value);
    }
    
    public static boolean compareStrings(String string1, String string2, boolean ignoreCase)
    {
    	if (string1 != null && string2 != null)
    		return ignoreCase ? string1.equalsIgnoreCase(string2) : string1.equals(string2);
    	else if (string1 == null && string2 == null)
    		return true;
    	else
    		return false;
    }
    
    public static void setStdPath(String path)
    {
    	if (path != null && !path.equals(""))
    	{
	    	while (path.startsWith("\""))
	    		path = path.substring(1);
	
	    	while (path.endsWith("\""))
	    		path = path.substring(0, path.length() - 1);
	
	    	while (path.endsWith("\\") || path.endsWith("/"))
	    		path = path.substring(0, path.length() - 1);
    	}
    	else
    		path = FALLBACK_SCAPA_ROOT_WIN32;
    	
        properties.put("scapa.root", path);
    }

    public static String stdPath(String file)
    {
      return fixPath(getStdPath() + PATH_SEPERATOR + file);
    }
    
    public static String fixPath(String file)
    {
      char [] a = file.toCharArray();

      for (int i = 0; i < a.length; i++)
      {
        char c = a[i];

        if ((c == '\\') || (c == '/'))
        {
          c = PATH_SEPERATOR_CHAR;
        }
        
        a[i] = c;
      }
      
      return new String(a);
    }

    public static String enginePath(String file)
    {
        char [] a = file.toCharArray();

        for (int i = 0; i < a.length; i++)
        {
            char c = a[i];

            if ((c == '\\') || (c == PATH_SEPERATOR_CHAR))
            {
                c = '/';
            }
            a[i] = c;
        }
              
        return new String(a);
    }
    
	public static String getEnvironmentVariable(String varName, String defaultValue)
	{
		try
		{
			String result = new BufferedReader(new InputStreamReader((Runtime.getRuntime().exec("cmd.exe /c echo %" + varName + "%")).getInputStream())).readLine();
			
			if (result != null && result.trim().length() > 0 && !result.equals("%" + varName + "%"))
				return result;
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		
		return defaultValue;
	}
	
	public static String getDigest(String input) throws NoSuchAlgorithmException
	{
		return input != null ? getDigest(input.getBytes()) : "";
	}
	
	public static String getDigest(byte [] input) throws NoSuchAlgorithmException
	{
		if (input != null)
		{
			MessageDigest md = MessageDigest.getInstance("SHA");
			md.update(input);
			return HexData.byteArrayToHexString(md.digest());
		}
		else
			return "";
	}


    
	/*
    public static String getVersion() {
        String version = ""; 
        try {
            File ver_file = new File(getStdPath()+
                                     File.separator+
                                     "etc"+
                                     File.separator+
                                     "version.txt");
                                    
            if (ver_file.canRead())
            {
                try {
                    version = fileToString(ver_file);
                }catch(IOException e){
                    System.out.println("IOException: can't read version file");
                }
            }
                                    
        }catch(SecurityException s){
            System.out.println("SecurityException: can't read version file");
        }
        return version;
    }
    */
    
    public static int getPID()
    {
    	int pid = 0;
		try
		{
			// Use this line for java versions greater than 1.8 
			// pid = (int)ManagementFactory.getRuntimeMXBean().getPid();
	    	
			// Use these lines for java 1.8
			RuntimeMXBean runtime =	ManagementFactory.getRuntimeMXBean();
			
			Field jvm = runtime.getClass().getDeclaredField("jvm");
			jvm.setAccessible(true);
			VMManagement mgmt = (VMManagement)jvm.get(runtime);
			Method pid_method = mgmt.getClass().getDeclaredMethod("getProcessId");
			pid_method.setAccessible(true);
	
			pid = ((Integer)pid_method.invoke(mgmt)).intValue();
		}
		catch (Throwable t){}
		
		return pid;
    }

    public static String fileToString(File f) throws IOException {
        FileInputStream fin = new FileInputStream(f);
        StringBuffer sb = new StringBuffer();
        
        try {
        
            byte[] buffer = new byte[16384];
            int read_this_time = 0;
            while (read_this_time != -1) {
                
                read_this_time = fin.read(buffer);
                
                for (int i = 0; i < read_this_time; i++) {
                    sb.append((char)buffer[i]);
                }//end for
                
            }//end while
        
        } catch (IOException e) {
            fin.close();
            throw e;
        }//end try catch

        //
        // We have read in the file now, remove unknown chars
        //
        StringBuffer clean = new StringBuffer();
        for (int i = 0; i < sb.length(); i++) {
            char c = sb.charAt(i);
            if (c != '\r') {
                clean.append(c);
            }//end if
        }//end for

        try {
            fin.close();
        } catch (IOException e) {
            throw e;
        }//end try catch
        return clean.toString();
    }//end method

    /*
     * Replaces spaces and tabs with underscores
     */
    public static String removeSpaces(String spaced)
	{
        char [] a = spaced.toCharArray();

        for (int i = 0; i < a.length; i++)
        {
            char c = a[i];

            if ((c == ' ') || (c == '\t'))
            {
                c = '_';
            }
            a[i] = c;
        }
              
        return new String(a);
	}
	
    /*
     * Removes spaces and tabs completely
     */
    public static String removeSpaces2(String spaced)
	{
        char [] a = spaced.toCharArray();
		StringBuffer unspaced = new StringBuffer();

        for (int i = 0; i < a.length; i++)
        {
            char c = a[i];

            if (!((c == ' ') || (c == '\t')))
            	unspaced.append(c);
        }
              
        return unspaced.toString();
	}

	/*
	 * Inserts a specified number of tab characters at the start of the supplied
	 * StringBuffer, and at the the start of every newline it contains except the last.
	 */
	public static String indent(String strin, int indent)
	{
		StringBuffer str = new StringBuffer(strin);
		
		int size = str.length();
		
		char [] indentChrs = new char[indent];
		for (int i=0; i<indent; i++)
			indentChrs[i] = '\t';
		
		str.insert(0, indentChrs);
		
		int nextLineIndex = str.indexOf("\n");
		
		while(nextLineIndex >= 0 && nextLineIndex < size - 1)
		{
			str.insert(++nextLineIndex, indentChrs);
			size += indent;
			nextLineIndex = str.indexOf("\n", nextLineIndex += indent);
		}
		
		return str.toString();
	}
	
	public static String [] getStringArray(int [] intArray)
	{
		String [] strArray = new String[intArray.length];
		for (int i=0; i<intArray.length; i++)
			strArray[i] = String.valueOf(intArray[i]);
		return strArray;
	}
	
	public static int [] getIntArray(String [] stringArray)
	{
		int [] intArray = new int[stringArray.length];
		for (int i=0; i<intArray.length; i++)
			intArray[i] = Integer.parseInt(stringArray[i]);
		return intArray;
	}

	public static int [] getIntArray(ArrayList<Integer> integers)
	{
		int [] intArray = new int[integers == null ? 0 : integers.size()];
		for (int i=0; i<intArray.length; i++)
			intArray[i] = integers.get(i).intValue();
		return intArray;
	}	

    public static String getProperty(String name)
    {
        String value = (String) properties.get(name);
        
        if (value == null)
        {
            value = System.getProperty(name);
        }
        
        if (value == null)
        {
            if (name.equals("scapa.root"))
            {
		        if (PATH_SEPERATOR_CHAR == '\\')
		        {
		            value = FALLBACK_SCAPA_ROOT_WIN32;
		        }
		        else
		        if (PATH_SEPERATOR_CHAR == '/')
		        {
		            value = FALLBACK_SCAPA_ROOT_LINUX;
		        }
		        else
		        {
		            // no fallback
		        }
            }
            else
            {
                // no fallback
            }
        }
        
        return value;
    }

    public static String getStdPath()
    {
        return getProperty("scapa.root");
    }
    
    public static String getVersion()
    {
    	String version = null;
    	
    	try
    	{
	    	//String regex = "com.scapatech.hyades.core_(.*?)\\\\";
    		String regex = "com.scapatech.hyades.core_(.*?)$";
	    	
			Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(getStdPath());
			
			if (matcher.find())
				if (matcher.group(0).length() > 0)
					if (matcher.group(1) != null && matcher.group(1).length() > 0)
						version = matcher.group(1);
    	}
    	catch (Throwable t)
    	{
    		t.printStackTrace();
    	}
	
		return version;
    }
    
    public static TimeZone getTimeZone()
    {
	    TimeZone tz = TimeZone.getDefault();
        String sz = getProperty("scapa.timezone");
        
        System.out.println(sz);

	    if (sz != null)
	    {
	        String [] fields = split(sz, ",");

	        switch (fields.length)
	        {
    	        case 2:
		            try
		            {
		                int rawOffset = (new Integer(fields[0])).intValue();
		                String ID = fields[1];
            		    
		                tz = new SimpleTimeZone(rawOffset, ID);
		            }
		            catch (NumberFormatException e)
		            {
		                // ignore
		            }
    		        break;
    		        
    	        case 10:
		            try
		            {
		                int rawOffset = (new Integer(fields[0])).intValue();
		                String ID = fields[1];
		                int startMonth = (new Integer(fields[2])).intValue();
		                int startDay = (new Integer(fields[3])).intValue();
		                int startDayOfWeek = (new Integer(fields[4])).intValue();
		                int startTime = (new Integer(fields[5])).intValue();
		                int endMonth = (new Integer(fields[6])).intValue();
		                int endDay = (new Integer(fields[7])).intValue();
		                int endDayOfWeek = (new Integer(fields[8])).intValue();
		                int endTime = (new Integer(fields[9])).intValue();

		                tz = new SimpleTimeZone(rawOffset, ID, 
					                startMonth, startDay, startDayOfWeek, startTime, 
					                endMonth, endDay, endDayOfWeek, endTime);
		            }
		            catch (NumberFormatException e)
		            {
		                // ignore
		            }
		            
		            break;
		            
                default:
	        }
	    }
	    
        /*
        GregorianCalendar calendar = new GregorianCalendar(tz);

        System.out.println(calendar);    
        //System.out.println(tz);
        
        calendar.setTime(new Date(System.currentTimeMillis()));
        
        int hrs = calendar.get(Calendar.HOUR_OF_DAY);
        String hrs$ = String.valueOf(hrs);
        if (hrs$.length() == 1) hrs$ = "0" + hrs$;

        int mins = calendar.get(Calendar.MINUTE);
        String mins$ = String.valueOf(mins);
        if (mins$.length() == 1) mins$ = "0" + mins$;

        int secs = calendar.get(Calendar.SECOND);
        String secs$ = String.valueOf(secs);
        if (secs$.length() == 1) secs$ = "0" + secs$;

        System.out.println(hrs$ + ":" + mins$ + ":" + secs$);
        */

	    return tz;
    }
    
    public static String escapePath(String path)
    {
        String p = "";

        java.util.StringTokenizer toke = new java.util.StringTokenizer(path, "\\");
        
        while(toke.hasMoreTokens())
        {
            p += toke.nextToken();
            
            if (toke.hasMoreTokens())
            {
                p += "\\\\";
            }
        }
        
        return p;
    }

    public static String [] split(String src, String sep)
    {
	    Vector v = new Vector();
	    StringTokenizer toke = new StringTokenizer(src, sep);

	    while (toke.hasMoreTokens())
	    {
	        v.addElement(toke.nextToken());
	    }

	    String [] a = new String[v.size()];
    	
	    for (int i = 0; i < a.length; i++)
	    {
	        a[i] = (String)v.elementAt(i);
	    }
	    
	    return a;
    }
    
	public static String [] splitQuoted(String src, char sep)
	{
		ArrayList<String> scriptNames = new ArrayList<String>();
		char [] chars = src.toCharArray();
		StringBuffer buf = new StringBuffer();
		int i=0;
		char c;
		boolean inQuotes = false;
		boolean endedOnQuote = false;
		
		while (i<chars.length)
		{
			c = chars[i];
			
			if (c == sep)
			{
				if (inQuotes)
				{
					// Copy quoted separator to buffer
					
					buf.append(c);
					i++;
				}
				else
				{
					// Detected unquoted separator, i.e. end of a (possibly empty) token
					
					scriptNames.add(buf.toString().trim());
					buf = new StringBuffer();
					i++;
					
					while(i<chars.length && Character.isWhitespace(chars[i]))	// Skip past any whitespace after the separator
						i++;
				}
			}
			else if (c == '\"')
			{
				if (inQuotes)
				{
					// Detected closing double-quote character
					
					scriptNames.add(buf.toString());
					buf = new StringBuffer();
					i++;
					
					while(i<chars.length && Character.isWhitespace(chars[i]))	// Skip past any whitespace after the closing double-quote
						i++;
					
					if (i >= chars.length)
						endedOnQuote = true;
					else if (chars[i] == sep)	// Skip past first comma after the double-quote
						i++;

					inQuotes = false;
				}
				else
				{
					// Detected opening double-quote character
					
					inQuotes = true;
					i++;
				}
			}
			else
			{
				// Copy normal char to buffer
				
				buf.append(c);
				i++;
			}
		}
		
		if (!endedOnQuote)
			scriptNames.add(buf.toString().trim());
		
		return scriptNames.toArray(new String[scriptNames.size()]);
	}

    public static String redact(String str)
    {
    	int len = str.length();
    	char redacted[] = new char[len];
		
		for (int i=0; i<len; i++)
			redacted[i] ='*';
		
		return new String(redacted);
    }
    
    public static String escapeQuotes(String str)
    {
        String p = "";

        java.util.StringTokenizer toke = new java.util.StringTokenizer(str, "\"");
        
        while(toke.hasMoreTokens())
        {
            p += toke.nextToken();
            
            if (toke.hasMoreTokens())
            {
                p += "\\\"";
            }
        }
        
        return p;
    }    
    
    public static double round(double value, int decimalPlaces)
    {
    	return new BigDecimal(value).setScale(decimalPlaces, BigDecimal.ROUND_HALF_EVEN).doubleValue();
    }
        
    public static boolean isValidSeaToken(String s)
    {
        char [] c = s.toCharArray();
        
        for (int i=0; i<c.length; i++)
        {
            if (!isValidSeaTokenCharacter(c[i]))
            {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isValidSeaTokenCharacter(char c)
    {
        int asc = (int)c;
        
        int A = (int)('A');
        int Z = (int)('Z');
        int a = (int)('a');
        int z = (int)('z');
        int zero = (int)('0');
        int nine = (int)('9');
        
        if (asc >= A && asc <= Z)
        {
            return true;
        }

        if (asc >= a && asc <= z)
        {
            return true;
        }
        
        if (asc >= zero && asc <= nine)
        {
            return true;
        }
        
        if (asc == (int)('-') || asc == (int)('_'))
        {
            return true;
        }
        
        return false;
    }    

    public static String cleanForSea(String s)
    {
		while (!Utilities.isValidSeaToken(s))
		{
			for (int i=0; i<s.length(); i++)
			{
				char c = s.charAt(i);
				if (!Utilities.isValidSeaTokenCharacter(c))
				{
					s = s.replace(c, '_');
					break;
				}
			}
		}
		return s;
    }
        
    /** 
     * Launch some Scapa Application
     * @param appname the name of the application to launch
     * @param args the array of String arguments
     */
    public static String launchScapaApp(String appname, String[] args) throws IOException, SecurityException {
        StringBuffer finalCommand = new StringBuffer("\""+Utilities.stdPath(APP_LAUNCH_COMMAND)+"\"");
        finalCommand.append(APP_LAUNCH_ARGS);
        finalCommand.append(appname);
        
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                finalCommand.append(" ");
                finalCommand.append(args[i]);
            }//end if
        }//end if
 
        String command = finalCommand.toString();
 
        Runtime.getRuntime().exec(command);
      
        return command;
    }//end method

    /**
     * Returns a stack trace for the calling method
     * @return a string representation of a stack trace for the calling method (plus this method)
     */
    public static String getStackTrace() {
    	Throwable t = new Throwable();		// for getting stack trace
    	ByteArrayOutputStream os = new ByteArrayOutputStream();
	    PrintStream ps = new PrintStream(os);	// printing destination
    	t.printStackTrace(ps);
	    return os.toString();
    }//end method

    /**
     * Returns a stack trace for the Throwable (Exception)
     * @param t the Throwable (Exception) to get the stack trace for
     * @return a string representation of a stack trace for the Throwable
     */
    public static String getStackTrace(Throwable t) {
    	ByteArrayOutputStream os = new ByteArrayOutputStream();
	    PrintStream ps = new PrintStream(os);	// printing destination
    	t.printStackTrace(ps);
	    return os.toString();
    }//end method

    /**
     * return a rectangle which is centered within the given rectangle
     */
	public static Rectangle getCenteredBounds(int width, int height, Rectangle r) {

		Rectangle tmp = new Rectangle(
				r.x + (r.width/2) - (width/2),
				r.y + (r.height/2) - (height/2),
				width,
				height);

		return tmp;		
	}//end method
    
    /**
     * Native method to get a registry value, implemented in regaccess.dll
     * @param regacc the RegistryAccessor object carrying the key and name of the
     * value to be retrieved
     */
    private static native int getValue(RegistryAccessor regacc);

    /**
     * Native method to set a registry value, implemented in regaccess.dll
     * @param regacc the RegistryAccessor object carrying the key, name and value
     * to be changed
     */
    private static native int setValue(RegistryAccessor regacc);

    /**
     * Native method to delete a named registry value, implemented in regaccess.dll
     * @param regacc the RegistryAccessor object carrying the key and value name
     */
    private static native int deleteValue(RegistryAccessor regacc);
    
    /**
     * Gets a value from the registry
     * @param key the key containing the required name-value pair (e.g. "Software\\Scapa")
     * @param name the name of the required value (e.g. "CaptureHost")
     */
    public static String getRegistryKeyValue(String key, String name) throws RegistryAccessException
    {
        System.load(stdPath("runtime\\regaccess.dll"));
        
        RegistryAccessor regacc = new RegistryAccessor(key, name, null);
        
        int sts = getValue(regacc);
        
        if (sts != 0)
        {
            throw new RegistryAccessException("Failed to read registry key \"" + key + "\\" + name + "\" [" + regacc.getError() + "]");
        }    
            
        return regacc.getValue();
    }    

    /**
     * Sets (creates if necessary) a value in the registry
     * @param key the key containing the required name-value pair (e.g. "Software\\Scapa")
     * @param name the name of the value (e.g. "CaptureHost")
     * @param value the new value to entered in the registry
     */
    public static void setRegistryKeyValue(String key, String name, String value) throws RegistryAccessException
    {
        System.load(stdPath("runtime\\regaccess.dll"));
        
        RegistryAccessor regacc = new RegistryAccessor(key, name, value);
        
        int sts = setValue(regacc);
        
        if (sts != 0)
        {
            throw new RegistryAccessException("Failed to write value \"" + value + "\" into registry key \"" + key + "\\" + name + "\" [" + regacc.getError() + "]");
        }    
    }
    
    /**
     * Gets a value from the registry
     * @param key the key containing the required name-value pair (e.g. "Software\\Scapa")
     * @param name the name of the required value (e.g. "CaptureHost")
     */
    public static void deleteRegistryKeyValue(String key, String name) throws RegistryAccessException
    {
        System.load(stdPath("runtime\\regaccess.dll"));
        
        RegistryAccessor regacc = new RegistryAccessor(key, name, null);
        
        int sts = deleteValue(regacc);
        
        if (sts != 0)
            throw new RegistryAccessException("Failed to delete registry key \"" + key + "\\" + name + "\" [" + regacc.getError() + "]");
    }
    
    private static native int getWindowsError(WinErrorAccessor weacc);
    
    public static String getWindowsErrorMessage(int errorCode) throws WinAccessException
    {
        System.load(stdPath("runtime\\regaccess.dll"));
        
        WinErrorAccessor weacc = new WinErrorAccessor(errorCode, null);
        
        int sts = getWindowsError(weacc);
        
        if (sts != 0)
            throw new WinAccessException("Failed to get message for Windows error code: " + errorCode + "[" + weacc.getError() + "]");
        
        return weacc.getValue();
    }
    
    public static String describeThrowable(Throwable t)
    {
    	String msg = t.getMessage();
    	
    	if (msg != null)
    	{
    		msg = msg.trim();
    		
    		if (!msg.equals(""))
    	    	return t.getClass().getSimpleName() + " - " + msg;
    	}
    	
    	return t.getClass().getSimpleName();
    }
    
    public static ArrayList<String> sortAlphabetically(ArrayList<String> input)
    {
		while (!isSorted(input))
			for (int i=0; i<input.size()-1; i++)
				if ((input.get(i)).compareTo(input.get(i+1)) > 0)
				{
					String tmp = input.get(i);
					input.remove(i);
					input.add(i+1, tmp);
				}
		
		return input;
	}
	
	static boolean isSorted(ArrayList<String> input)
	{
		for (int i=0; i<input.size()-1; i++)
			if ((input.get(i)).compareTo(input.get(i+1)) > 0)
				return false; 
		return true;
	}
	
	public static String fileSafeName(String name)
	{		
		return name.trim()
				   .replace('\\', '_')
				   .replace('/', '_')
				   .replace(':', '_')
				   .replace('*', '_')
				   .replace('?', '_')
				   .replace('"', '_')
				   .replace('<', '_')
				   .replace('>', '_')
				   .replace('|', '_');
	}
	
	public static String encodeURLPath(String path) throws Throwable
	{
		StringBuffer rtn = new StringBuffer();
		String[] sp = path.split("/");
			
		for(int a=0; a<sp.length; a++)
		{
			rtn.append(URLEncoder.encode(sp[a], "ISO-8859-1").replace("+", "%20"));
			
			if(a+1 < sp.length)
			{
				rtn.append("/");
			}
		}
		
		return rtn.toString();
	}
	
	public static void copyFile(String from, String to) throws Throwable
	{				
		copyFile(new File(from), new File(to));
	}

    public static void copyFile(File from, File to) throws FileNotFoundException, IOException
    {
		RandomAccessFile reader = new RandomAccessFile(from, "r");
		RandomAccessFile writer = new RandomAccessFile(to, "rw");
		
		FileChannel fromChannel = reader.getChannel();
		FileChannel toChannel = writer.getChannel();
		
		fromChannel.transferTo(0, fromChannel.size(), toChannel);
		
		fromChannel.close();
		toChannel.close();
		
		reader.close();
		writer.close();
    }
 
    /*
	public static void copyFile(File from, File to) throws Throwable
	{			
		if(!from.exists() || !from.isFile())
		{
			String errMsg = new StringBuffer().append("Error copying file ").append(from.getName()).append(".").toString();
			throw new Exception(errMsg);
		}
	
		if(to.exists() && !to.isFile())
		{
			String errMsg = new StringBuffer().append("Error writing file ").append(to.getName()).append(".").toString();
			throw new Exception(errMsg);
		}
		
		if(!to.getParentFile().exists())
		{
			if(!to.getParentFile().mkdirs())
			{
				String errMsg = new StringBuffer().append("Error writing file ").append(to.getName()).append(".").toString();
				throw new Exception(errMsg);
			}
		}
	
		BufferedInputStream input = new BufferedInputStream(new FileInputStream(from));
		BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(to, false));
	
		int x = 0;
	
		while((x=input.read()) != -1)
		{
			output.write(x);			
		}
	
		output.flush();
		output.close();
		
		input.close();
	}
	*/
	
	public static void copyDir(String fromDir, String toDir) throws Throwable
	{			
		copyDir(new File(fromDir), new File(toDir));
	}

	public static void copyDir(File fromDir, File toDir) throws Throwable
	{			
		if(!fromDir.exists() || !fromDir.isDirectory())
		{
			String errMsg = new StringBuffer().append("Error copying directory ").append(fromDir.getName()).append(".").toString();
			throw new Exception(errMsg);
		}
		
		File[] files = fromDir.listFiles();
		
		if(files != null)
		{
			for(int a=0; a<files.length; a++)
			{
				if(files[a].isFile())
				{
					File fileNew = new File(toDir, files[a].getName());
					
					copyFile(files[a], fileNew);
				}
				else if(files[a].isDirectory())
				{
					File dirNew = new File(toDir, files[a].getName());
					
					copyDir(files[a], dirNew);
				}
			}
		}
	}

	public static boolean compareFiles(File f1, File f2) throws Throwable
	{
		return readFile(f1).toString().equals(readFile(f2).toString());
	}
	
	public static boolean deleteFile(File file)
	{
		boolean deleted = true;
		if (file.exists())
		{
			if (file.isDirectory())
			{
				File[] files = file.listFiles();
				
				if (files != null)
				{
					for (int i=0; i<files.length; i++)
						if (!deleteFile(files[i]))
							deleted = false;
				}
			}
			
			if (deleted)
				deleted = file.delete();
		}
		return deleted;
	}
	
	public static StringBuffer readFile(File file) throws FileNotFoundException, IOException
	{
		BufferedInputStream input = new BufferedInputStream(new FileInputStream(file));
		StringBuffer content = new StringBuffer();
		int x = 0;
		
		while((x = input.read()) != -1)
			content.append((char)x);
		
		input.close();		

		return content;
	}
	
	public static long generateID()	
	{			
		return System.currentTimeMillis() + new Object().hashCode();
	}
	
	public static void stringToFile(File xFile, StringBuffer strBuffy) throws Throwable
	{
		stringToFile(xFile, strBuffy.toString());
	}

	public static void stringToFile(String sFile, StringBuffer strBuffy) throws Throwable
	{
		stringToFile(sFile, strBuffy.toString());
	}

	public static void stringToFile(String sFile, String str) throws Throwable
	{
		File xFile = new File(sFile);
		stringToFile(xFile, str);
	}

	public static void stringToFile(File xFile,	String str) throws Throwable
	{		
		if(xFile.exists() && !xFile.isFile())
		{
			String errMsg = new StringBuffer().append("Not a file ").append(xFile.getCanonicalPath()).append(".").toString();
			throw new Exception(errMsg);
		}

		if(xFile.exists())
		{					
			if(!xFile.delete())
			{
				String errMsg = new StringBuffer().append("Error deleting ").append(xFile.getCanonicalPath()).append(".").toString();
				throw new Exception(errMsg);
			}
		}
			
		if(!xFile.getParentFile().exists())
		{
			if(!xFile.getParentFile().mkdirs())
			{
				String errMsg = new StringBuffer().append("Error creating ").append(xFile.getParentFile().getCanonicalPath()).append(".").toString();
				throw new Exception(errMsg);
			}
		}				
		
		BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(xFile, false));
		out.write(stringToBytes(str));
		out.flush();
		out.close();			
	}
	
	public static byte[] stringToBytes(StringBuffer sb)throws Throwable
	{
		return stringToBytes(sb.toString());
	}
	
	public static byte[] stringToBytes(String s)throws Throwable
	{
		byte[] biteMe = new byte[s.length()];
		
		for(int a=0; a<s.length(); a++)
			biteMe[a] = (byte)s.charAt(a);
		
		return biteMe;
	}
	
	public static boolean isWindows() throws Throwable
	{
		return (System.getProperty("os.name").indexOf(WINDOWS_OS) != -1);
	}
	
	public static byte [] gunzip(byte [] gzipped) throws IOException
	{
		byte [] result = null;
		
		GZIPInputStream zipStream = new GZIPInputStream(new ByteArrayInputStream(gzipped));
		ByteArrayOutputStream gunzipped = new ByteArrayOutputStream();
		
		byte[] buffer = new byte[100];
		int len = 0;
		
		while ((len = zipStream.read(buffer)) > 0)
		    gunzipped.write(buffer, 0, len);
		
		zipStream.close();
		
		result = gunzipped.toByteArray();
		
		gunzipped.close();
		
		return result;
	}
	
	public static String gunzipString(InputStream gzipped) throws IOException
	{
		String result = null;
		
		GZIPInputStream zipStream = new GZIPInputStream(gzipped);
		ByteArrayOutputStream gunzipped = new ByteArrayOutputStream();
		
		byte[] buffer = new byte[100];
		int len = 0;
		
		while ((len = zipStream.read(buffer)) > 0)
		    gunzipped.write(buffer, 0, len);
		
		zipStream.close();
		
		result = gunzipped.toString();
		
		gunzipped.close();
		
		return result;
	}
	
	public static byte [] gzipString(String str) throws IOException
	{
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		GZIPOutputStream zipStream = new GZIPOutputStream(bos);
		zipStream.write(str.getBytes());
		zipStream.finish();
		
		return bos.toByteArray();
	}
	
	public static int getUTCOffset(long timeStamp)
	{
		int utcOffset = 0;
		
		SimpleDateFormat sdf = new SimpleDateFormat("Z");
		
		String utcOffsetStr = sdf.format(new Date(timeStamp));
		
		if (utcOffsetStr.length() == 5)
		{
			if (utcOffsetStr.charAt(0)=='+' || utcOffsetStr.charAt(0)=='-')
			{
				int negate = utcOffsetStr.charAt(0)=='-' ? -1 : 1;
				
				String hrsStr = utcOffsetStr.substring(1,3);
				String minsStr = utcOffsetStr.substring(3);
				
				int hrs = Integer.parseInt(hrsStr);
				int mins = Integer.parseInt(minsStr);
				
				utcOffset = (((hrs * 3600) + (mins * 60)) * 1000) * negate;
			}
		}
		
		return utcOffset;
	}
	
	public static String mangle(String in, int [] mangler)
	{
		char tmp;
		char [] chars = in.toCharArray();
		
		for (int i=0; i<mangler.length; i+=2)
		{
			if (i+1 < mangler.length)
			{
				tmp = chars[mangler[i]];
				chars[mangler[i]] = chars[mangler[i+1]];
				chars[mangler[i+1]] = tmp;
			}
		}
		
		return String.valueOf(chars);
	}
	
	/**
	 * Return a list of ints that are only in the first supplied list (int array) argument, but not in the second.
	 */
	public static ArrayList<Integer> getExclusiveIntegers(int [] firstList, int [] secondList)
	{
		ArrayList<Integer> removedIds = new ArrayList<Integer>();
		
		int j = 0;
		
		for (int i=0; i<firstList.length; i++)
		{
			for (j=0; j<secondList.length; j++)
				if (firstList[i] == secondList[j])
					break;
			
			if (j >= secondList.length)
				removedIds.add(new Integer(firstList[i]));
		}
		
		return removedIds;
	}

	

	// DataInput/OutputStream utility functions................................................
	
	public static void sendShort(DataOutputStream stream, short value) throws IOException
    {
        byte buf[] = new byte[2];
        packShort(buf, (short)0, value);
        stream.write(buf, 0, buf.length);
        stream.flush();
    }
    
    public static void sendInt(DataOutputStream stream, int value) throws IOException
    {
        byte buf[] = new byte[4];
        packInt(buf, (short)0, value);
        stream.write(buf, 0, buf.length);
        stream.flush();
    }

	public static void sendBytes(DataOutputStream stream, String value) throws IOException
    {
        stream.writeBytes(value);
        stream.flush();
    }
    
    public static void sendString(DataOutputStream stream, String value) throws IOException
    {
        sendShort(stream, (short)value.length());
        sendBytes(stream, value);
    }   
    
    
    public static short receiveShort(DataInputStream stream) throws IOException
    {
        byte buf[] = new byte[2];
        stream.read(buf);
        return unpackShort(buf, (short)0);
    }    

    public static int receiveInt(DataInputStream stream) throws IOException
    {
        byte buf[] = new byte[4];
        stream.read(buf);
        return unpackInt(buf, (short)0);
    }    
    
    public static String receiveBytes(DataInputStream stream, int length) throws IOException
    {
        byte buf[] = new byte[length];
        stream.read(buf);
        return unpackString(buf, (short)0);
    }
    
    public static String receiveString(DataInputStream stream) throws IOException
    {
    	return receiveBytes(stream, (int)receiveShort(stream));
    }
}
