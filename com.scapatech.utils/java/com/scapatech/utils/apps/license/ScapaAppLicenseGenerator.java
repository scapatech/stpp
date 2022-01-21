package com.scapatech.utils.apps.license;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.Random;
import java.util.zip.CRC32;

import org.apache.commons.codec.binary.Base64;

public final class ScapaAppLicenseGenerator{	
/*	private static final boolean DEBUG = false;
	
	private static final void d(byte[] b){
		d(new String(b));
	}
	
	private static final void d(String s){
		if(DEBUG){
			System.out.println(s);
		}
	}
	
	protected ScapaAppLicenseGenerator(){		
	}
	
	public static final void main(String[] args){
		try{
				//
				// TODO: Only done for use by developer at the moment.
				//
				String appCode = ScapaAppLicense.SCAPA_XEN_TOOL_CODE;
				
				if(DEBUG) d("App Code bytes length="+appCode.getBytes().length);
				
				String validFrom = "01/01/2013 00:00:00 BST";
				String validTo = "01/03/2013 00:00:00 BST";
			
				ByteArrayOutputStream totalOut = new ByteArrayOutputStream();
				
				{
					ByteArrayOutputStream blockBytes = new ByteArrayOutputStream();
					
					if(DEBUG) d("start length="+"SCAPA___APPL___LICENSE_START".getBytes().length);
					if(DEBUG) d("start length 2="+ScapaAppLicense.LICENSE_VERSION_2.getBytes().length);
					
					blockBytes.write("SCAPA___APPL___LICENSE_START".getBytes());
					blockBytes.write(noise(512));
					
					if(DEBUG) d("noise length="+noise(512).length);
					
					blockBytes.write(ScapaAppLicense.LICENSE_VERSION_2.getBytes());
					blockBytes.write(noise(128));
					
					CRC32 blockCRC = new CRC32();
					blockCRC.update(blockBytes.toByteArray());			
					
					if(DEBUG) d("block length="+pad(""+blockCRC.getValue(), 128).getBytes().length);
					
					blockBytes.write(pad(""+blockCRC.getValue(), 128).getBytes());
					d("Block1 CRC="+pad(""+blockCRC.getValue(), 128));
					d("2="+new String(pad(""+blockCRC.getValue(), 128).getBytes()));
								
					totalOut.write(blockBytes.toByteArray());
					
					if(DEBUG) d("Total length="+totalOut.toByteArray().length);
					
					blockBytes.close();
				}
				
				{
					ByteArrayOutputStream blockBytes = new ByteArrayOutputStream();
					
					blockBytes.write(noise(512));
					blockBytes.write(appCode.getBytes());
					blockBytes.write(noise(128));
					
					CRC32 blockCRC = new CRC32();
					blockCRC.update(blockBytes.toByteArray());					
					blockBytes.write(pad(""+blockCRC.getValue(), 128).getBytes());	
					
					totalOut.write(blockBytes.toByteArray());
					
					blockBytes.close();
				}
				
				{
					ByteArrayOutputStream blockBytes = new ByteArrayOutputStream();
					
					blockBytes.write(noise(512));
					blockBytes.write(ScapaAppLicense.TIME_LIMITED.getBytes());
					blockBytes.write(noise(128));
					
					CRC32 blockCRC = new CRC32();
					blockCRC.update(blockBytes.toByteArray());					
					blockBytes.write(pad(""+blockCRC.getValue(), 128).getBytes());	
					
					totalOut.write(blockBytes.toByteArray());
					
					blockBytes.close();
				}
				
				{
					ByteArrayOutputStream blockBytes = new ByteArrayOutputStream();
					
					blockBytes.write(noise(512));
					blockBytes.write(ScapaAppLicense.OPTION_1_DATE_FROM_TO.getBytes());
					blockBytes.write(pad("X"+validFrom+"X"+validTo, 64).getBytes());
					blockBytes.write(noise(128));
					
					CRC32 blockCRC = new CRC32();
					blockCRC.update(blockBytes.toByteArray());					
					blockBytes.write(pad(""+blockCRC.getValue(), 128).getBytes());					
					
					totalOut.write(blockBytes.toByteArray());
					
					blockBytes.close();
				}
				
				{
					totalOut.write("__BUSSITERRA__".getBytes());

					MessageDigest md = MessageDigest.getInstance("SHA-512");
					md.update(totalOut.toByteArray());
					
					totalOut.write(md.digest());
				}
				
				totalOut.write("SCAPA___APPL___LICENSE_END".getBytes());
				
				FileOutputStream out = new FileOutputStream("C:/working/tpp/com.scapatech.utils/extra/build/ScapaXenTool/license/"+ScapaAppLicense.SCAPA_XEN_TOOL+".license.txt");
				out.write(Base64.encodeBase64(totalOut.toByteArray()));
				out.close();
				
				totalOut.close();
		}catch(Throwable t){
			t.printStackTrace();
		}
	}
	
	private static final String pad(String s, int size){
		StringBuilder sb = new StringBuilder();
		
		for(int a=0; a<size; a++){
			sb.append("0");
		}
		
		sb.append(s);

		d("sb="+sb.toString());
		return sb.toString().substring(s.length(), size+s.length());
	}
	
	private static final byte[] noise(int size){
		byte[] rtn = new byte[size];
		
		Random r = new Random(System.nanoTime());
		r.nextBytes(rtn);
		
		return rtn;
	}*/
}
