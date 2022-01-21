package com.scapatech.utils.apps.license;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.security.MessageDigest;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.CRC32;

import org.apache.commons.codec.binary.Base64;

import com.scapatech.utils.Utilities;
import com.scapatech.utils.apps.ScapaAppException;


public final class ScapaAppLicense{
	
	protected static final String LICENSE_VERSION_1 = "001";
	protected static final String LICENSE_VERSION_2 = "002";
	
	public static final String SCAPA_XEN_TOOL = "scapa_xen_tool";	
	protected static final String SCAPA_XEN_TOOL_CODE = "001";
	
	public static final String SCAPA_DESKTONE_TOOL = "scapa_desktone_tool";	
	protected static final String SCAPA_DESKTONE_TOOL_CODE = "002";
	
	protected static final String TIME_LIMITED = "001";
	
	protected static final String OPTION_1_DATE_FROM_TO = "001";
	
	private static String EULA_ACCEPTED_FILE = "license/.__SCAPA_APP_NAME__.eula.tmp";
	
	private static String LICENSE_FILE = "license/__SCAPA_APP_NAME__.license.txt";
	
	private static final boolean DEBUG = false;	

	private InputStream INPUT;
	
	private byte[] X = null;
	
	private final String appName;
	private final String EULA;
	
	private static String LICENSE_TXT = null;
	
	static{
		try{
			String path = ScapaAppLicense.class.getProtectionDomain().getCodeSource().getLocation().getPath();
			String decodedPath = URLDecoder.decode(path, "UTF-8");
			decodedPath = decodedPath.substring(0, decodedPath.lastIndexOf("/lib/")+1);
			EULA_ACCEPTED_FILE = decodedPath + "license/.__SCAPA_APP_NAME__.eula.tmp";
			LICENSE_FILE = decodedPath + "license/__SCAPA_APP_NAME__.license.txt";
			if(DEBUG) System.out.println("EULA_ACCEPTED_FILE="+EULA_ACCEPTED_FILE);
			if(DEBUG) System.out.println("LICENSE_FILE="+LICENSE_FILE);
		}catch(Throwable t){
			if(DEBUG) t.printStackTrace();
		}
	}
	
	public synchronized final void pl()throws ScapaAppException{
		if(LICENSE_TXT == null){
			re();
			System.out.println(LICENSE_TXT);
		}
	}
	
	private synchronized final void re()throws ScapaAppException{
		try{
			InputStream input = new BufferedInputStream(new FileInputStream(EULA));
			int x = -1;
			StringBuilder license = new StringBuilder();
			
			while((x = input.read()) != -1){
				license.append((char)x);
			}
			
			input.close();
			LICENSE_TXT = license.toString();
		}catch(Throwable t){
			System.err.println(ScapaAppException.ERROR_READ_EULA_MSG);
			throw new ScapaAppException(ScapaAppException.ERROR_READ_EULA_MSG, ScapaAppException.ERROR_READ_EULA_CODE);
		}
	}
	
	private synchronized final boolean al()throws ScapaAppException{
		try{
			{
				re();
			}
			
			BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
			System.out.println(LICENSE_TXT+"\r\n\r\nI agree to the End User License Agreement terms set out above (Yes/No): ");
			String answer = in.readLine();
			in.close();
			
			if(answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("Yes")){
				
				File eula = new File(EULA_ACCEPTED_FILE.replace("__SCAPA_APP_NAME__", appName));				
				
				try{
					FileOutputStream fout = new FileOutputStream(eula);
					fout.write(new Date().toString().getBytes());
					fout.close();}
				catch(Throwable t){
					throw new ScapaAppException(ScapaAppException.ERROR_CREATE_EULA_MSG, ScapaAppException.ERROR_CREATE_EULA_CODE);
				}
				
				try{
					Runtime.getRuntime().exec("attrib +H \""+eula.getCanonicalPath()+"\"");
				}catch(Throwable t){
					System.err.println(ScapaAppException.ERROR_CREATE2_EULA_MSG);
				}
				return true;
			}
			
			System.err.println("You must agree to the End User License Agreement terms set out above");
			return false;
		}catch(Throwable t){
			System.err.println("You must agree to the End User License Agreement terms set out above");
			throw new ScapaAppException();
		}
	}
	
	public synchronized final void cl()throws ScapaAppException{
		try{
			if(System.getenv(Utilities.SCAPA_ROOT_ENVAR) != null){
				return;
			}
			
			{
				File lf = new File(EULA_ACCEPTED_FILE.replace("__SCAPA_APP_NAME__", appName));
				
				if(!lf.exists()){
					if(!al()){
						throw new ScapaAppException(ScapaAppException.ERROR_NO_EULA_MSG, ScapaAppException.ERROR_NO_EULA_CODE);
					}
				}
			}
			
			if(X == null){
				if(DEBUG) System.out.println("Looking for license="+LICENSE_FILE.replace("__SCAPA_APP_NAME__", appName));
					
				File lf = new File(LICENSE_FILE.replace("__SCAPA_APP_NAME__", appName));
				
				if(!lf.exists()){
					throw new ScapaAppException(ScapaAppException.ERROR_NO_LICENSE_MSG, ScapaAppException.ERROR_NO_LICENSE_CODE);
				}
				
				InputStream input = new BufferedInputStream(new FileInputStream(lf));
				int x = -1;
				ByteArrayOutputStream out = new ByteArrayOutputStream();
				
				while((x = input.read()) != -1){
					out.write(x);
				}
				
				input.close();
				X = out.toByteArray();
			}
			
			if(!(isV())) new Exception();
			
		}catch(Throwable t){
			if(DEBUG) t.printStackTrace();
			System.err.println(DEBUG ? t.getMessage(): (t instanceof ScapaAppException) ? t.getMessage(): ScapaAppException.ERROR_INVALID_LICENSE_MSG);
			throw new ScapaAppException(ScapaAppException.ERROR_INVALID_LICENSE_MSG, ScapaAppException.ERROR_INVALID_LICENSE_CODE);
		}
	}
	
	public ScapaAppLicense(String arg1, String arg2){
		appName = arg1;
		EULA = arg2;
	}
	
	private static final void d(byte[] b){
		d(new String(b));
	}
	
	private static final void d(String s){
		if(DEBUG){
			System.out.println(s);
		}
	}
	
	private final Map readLicense()throws ScapaAppException{
		try{
			d("readLicense()");
			
			INPUT = new BufferedInputStream(new ByteArrayInputStream(readAll()));
			ByteArrayOutputStream totalRead = new ByteArrayOutputStream();
			Map rtn = new HashMap();
			
			{
				ByteArrayOutputStream localRead = new ByteArrayOutputStream();
				
				byte[] intro = read("SCAPA___APPL___LICENSE_START".length());
				d(intro);
				
				byte[] noise1 = read(512);
				d(noise1);
				
				byte[] version = read(3);
				
				String vString = new String(version);
				if(DEBUG) d("License Version="+vString);
				if(!vString.equals(LICENSE_VERSION_1) && !vString.equals(LICENSE_VERSION_2)) throw new Exception(DEBUG ? "invalid version" : "");
				
				byte[] noise2 = read(128);
				byte[] crc1 = read(128);
				d("crc1 (size of "+crc1.length+")=");
				d(crc1);
				
				if(vString.equals(LICENSE_VERSION_1)){
					rtn.put("appCode", SCAPA_XEN_TOOL_CODE);
				}else if(vString.equals(LICENSE_VERSION_2)){
					{
						ByteArrayOutputStream localReadX = new ByteArrayOutputStream();
						
						byte[] noise1X = read(512);
						byte[] appCode = read(3);
						byte[] noise2B = read(128);
						byte[] crc1B = read(128);
						
						localReadX.write(noise1X);
						localReadX.write(appCode);
						localReadX.write(noise2B);
						
						byte[] crcBytes = localReadX.toByteArray();
						localReadX.write(crc1B);
						
						byte[] localBytes = localReadX.toByteArray();				
						totalRead.write(localBytes);
						
						String appString = new String(appCode);
				
						if(DEBUG) d("App Code="+appString);
						if(!appString.equals(SCAPA_XEN_TOOL_CODE) && !appString.equals(SCAPA_DESKTONE_TOOL_CODE)) throw new Exception(DEBUG ? "invalid app code" : "");
						
						if(appString.equals(SCAPA_XEN_TOOL_CODE) && !appName.equals(SCAPA_XEN_TOOL)) throw new Exception(DEBUG ? "invalid app name 1" : "");
						if(appString.equals(SCAPA_DESKTONE_TOOL_CODE) && !appName.equals(SCAPA_DESKTONE_TOOL)) throw new Exception(DEBUG ? "invalid app name 2" : "");
						
						long crcInFile = Long.parseLong(new String(crc1B));
						
						CRC32 calculatedCRC = new CRC32();
						calculatedCRC.update(crcBytes);
						
						if(crcInFile != calculatedCRC.getValue()) throw new Exception(DEBUG ? "invalid crc 1" : "");
						rtn.put("appCode", appString);
						
						localReadX.close();
						
						d(appString);
					}
				}
				
				localRead.write(intro);
				localRead.write(noise1);
				localRead.write(version);
				localRead.write(noise2);
				
				byte[] crcBytes = localRead.toByteArray();
				localRead.write(crc1);
				
				byte[] localBytes = localRead.toByteArray();			
				totalRead.write(localBytes);
		
				long crcInFile = Long.parseLong(new String(crc1));
				
				CRC32 calculatedCRC = new CRC32();
				calculatedCRC.update(crcBytes);
				d("Calculated Block1 CRC="+calculatedCRC.getValue());
				d("CRC in file="+crcInFile);
				
				if(crcInFile != calculatedCRC.getValue()) throw new Exception(DEBUG ? "invalid crc 2" : "");
				rtn.put("version", vString);
				
				localRead.close();
				
				d(vString);
			}
			
			{
				ByteArrayOutputStream localRead = new ByteArrayOutputStream();
				
				byte[] noise1 = read(512);
				byte[] type = read(3);
				byte[] noise2 = read(128);
				byte[] crc1 = read(128);
				
				localRead.write(noise1);
				localRead.write(type);
				localRead.write(noise2);
				
				byte[] crcBytes = localRead.toByteArray();
				localRead.write(crc1);
				
				byte[] localBytes = localRead.toByteArray();				
				totalRead.write(localBytes);
				
				String tString = new String(type);
				
				if(!tString.equals(TIME_LIMITED)) throw new Exception(DEBUG ? "expected time limited" : "");
		
				long crcInFile = Long.parseLong(new String(crc1));
				
				CRC32 calculatedCRC = new CRC32();
				calculatedCRC.update(crcBytes);
				
				if(crcInFile != calculatedCRC.getValue()) throw new Exception(DEBUG ? "invalid crc 3" : "");
				rtn.put("type", tString);
				
				localRead.close();
				
				d(tString);
			}
			
			INPUT.mark("__BUSSITERRA__".length());
			String tempS = null;
			
			while(!(tempS = new String(read("__BUSSITERRA__".length()))) .equals("__BUSSITERRA__")){
				
				d("READ LOOP");
				d(tempS);
				
				INPUT.reset();
				
				ByteArrayOutputStream localRead = new ByteArrayOutputStream();
				
				byte[] noise1 = read(512);
				byte[] option = read(3);
				byte[] value = read(64);
				byte[] noise2 = read(128);
				byte[] crc1 = read(128);
				
				localRead.write(noise1);
				localRead.write(option);
				localRead.write(value);
				localRead.write(noise2);
				
				byte[] crcBytes = localRead.toByteArray();
				localRead.write(crc1);
				
				byte[] localBytes = localRead.toByteArray();			
				totalRead.write(localBytes);
				
				String oString = new String(option);
				
				if(!oString.equals(OPTION_1_DATE_FROM_TO)) throw new Exception(DEBUG ? "invalid from to" : "");
		
				String vString = new String(value);
				
				long crcInFile = Long.parseLong(new String(crc1));
				
				CRC32 calculatedCRC = new CRC32();
				calculatedCRC.update(crcBytes);
				
				if(crcInFile != calculatedCRC.getValue()) throw new Exception(DEBUG ? "invalid crc 4" : "");
				rtn.put("value_"+oString, vString);
				d("put "+"value_"+option+" = "+vString);
				
				localRead.close();
				
				INPUT.mark("__BUSSITERRA__".length());
				
				d(oString);
				d(vString);
			}
			
			{
				totalRead.write("__BUSSITERRA__".getBytes());
				MessageDigest md = MessageDigest.getInstance("SHA-512");
				md.update(totalRead.toByteArray());		
				if(Arrays.equals(readAll(), md.digest())) throw new Exception(DEBUG ? "invalid end" : "");
			}
			
			INPUT.close();
			totalRead.close();
			
			return rtn;
			
		}catch(Throwable t){
			if(DEBUG) t.printStackTrace();
			throw new ScapaAppException(DEBUG ? t.getMessage() : ScapaAppException.ERROR_INVALID_LICENSE_MSG, ScapaAppException.ERROR_INVALID_LICENSE_CODE);
		}
	}
	
	public final boolean isV()throws Exception{
		Map licenseProperties = readLicense();
		d("prop size="+licenseProperties.size());
		
		{
			String[] dates = ((String)licenseProperties.get("value_001")).split("X");

			d("date[0]="+dates[0]+" "+"date[1]="+dates[1]+" "+"date[2]="+dates[2]);			
			
			Date from = DateFormat.getInstance().parse(dates[1]);
			Date to = DateFormat.getInstance().parse(dates[2]);
			
			if(from.compareTo(new Date()) > 0) return false;
			if(to.compareTo(new Date()) <= 0) return false;
		}
		
		return true;
	}
	
	private final byte[] readAll()throws Exception{
		InputStream in = new BufferedInputStream(new ByteArrayInputStream(X));
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		int x = -1;
		
		while((x = in.read()) != -1){
			out.write(x);
		}
		
		return Base64.decodeBase64(out.toByteArray());
	}
	
	private final byte[] read(int count)throws Exception{
		byte[] rtn = new byte[count];
		
		for(int a=0; a<count; a++){
			rtn[a] = (byte)INPUT.read();
		}
		
		return rtn;
	}
}
