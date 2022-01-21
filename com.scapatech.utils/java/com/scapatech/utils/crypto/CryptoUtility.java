package com.scapatech.utils.crypto;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;

public class CryptoUtility{
	private static final String S = "sx35fg28y6tgbxza";
	private static final String I = "pqz0a9d8f8gg8ghh";
	
	public static void main(String[] args){
		try{
				for(int a=0; a<args.length; a++){
						if(args[a].equalsIgnoreCase("-in")){
							System.out.println(e(readInFile(args[a+1])));
						}else{
							System.out.println(e(args[a]));
						}
				}
		}catch(Throwable thr){
			System.err.println("Unable to perform requested action. Please contact support@scapatech.com for assistance.");
			thr.printStackTrace();
		}
	}
	
	public static final String e(String plaintext)throws Exception{
		return new String(Base64.encodeBase64(getCipher(Cipher.ENCRYPT_MODE).doFinal(plaintext.getBytes("UTF-8"))), "UTF-8");
	}
	
	public static final String d(String ciphertext)throws Exception{
		return new String(getCipher(Cipher.DECRYPT_MODE).doFinal(Base64.decodeBase64(ciphertext.getBytes("UTF-8"))), "UTF-8");
	}
	
	private static final String readInFile(String in)throws Exception{
		BufferedReader input = new BufferedReader(new InputStreamReader(new FileInputStream(new File(in)), "UTF-8"));
		String line = null;
		StringBuffer rtn = new StringBuffer();
		
		while((line = input.readLine()) != null){
			rtn.append(line);
		}
		
		return rtn.toString();
	}
	
	private static final Cipher getCipher(int mode)throws Exception{
		SecretKeySpec keySpec = new SecretKeySpec(S.getBytes(), "AES");
		IvParameterSpec ivSpec = new IvParameterSpec(I.getBytes());
		Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
		cipher.init(mode, keySpec, ivSpec);
		return cipher;
	}
}
