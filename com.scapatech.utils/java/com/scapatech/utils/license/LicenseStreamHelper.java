package com.scapatech.utils.license;

import java.util.*;
import com.scapatech.utils.*;
import com.scapatech.utils.crypto.cipher.*;
import com.scapatech.utils.crypto.digest.*;
import java.io.*;


/** 
 * The licensing has changed
 * The new licensing encryption takes an arbitrary sized byte array and encrypts it
 * this new method is more stream oriented since a license contains growable 
 * information and cannot be constrained to a finite size
 */
public class LicenseStreamHelper
{

    private static final boolean DEBUG = false;
    private static final boolean DEBUG_CRC = false;
    private static final boolean DEBUG_NOISE = false;

    private static final String LICENSE_BEGIN = "#LICENSE_BEGIN#:";
    private static final String LICENSE_END = ":#LICENSE_END#";
   
    private Random random_gen;
	
	public static void main(String[] args) {
		LicenseStreamHelper mc = new LicenseStreamHelper();
	}//end method

    private char[] hexChars = { '0', '1', '2', '3', '4', '5', '6', '7', '8','9', 'A', 'B', 'C', 'D', 'E', 'F' };

    public LicenseStreamHelper()
    {
        random_gen = new Random(System.currentTimeMillis());
    }

    public String fileToHexString(File f) throws IOException {
        if (DEBUG) System.out.println("Reading hex string from license file "+f);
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
        // We have read in the file now, remove whitespace
        //
        StringBuffer clean = new StringBuffer();
        for (int i = 0; i < sb.length(); i++) {
            char c = sb.charAt(i);
            if (c != ' ' &&
                c != '\t' &&
                c != '\n' &&
                c != '\r') {
                clean.append(c);
            }//end if
        }//end for
        
        //
        // Check and crop to delimiters
        //
        String fileString = clean.toString();
        int l_start = fileString.indexOf(LICENSE_BEGIN);
        int l_end = fileString.indexOf(LICENSE_END);

        if (l_start != -1 && l_end != -1) {
            fileString = fileString.substring(l_start + 16,l_end);
        }//end if

        //
        // There should be only hexadecimal characters now
        //
        byte[] file_bytes = fileString.getBytes();

        for (int i = 0; i < file_bytes.length; i++) {
            boolean valid = false;
            for (int c = 0; c < hexChars.length; c++) {
                if (file_bytes[i] == (byte)hexChars[c]) {
                    valid = true;
                    break;
                }//end if
            }//end for
            if (!valid) throw new IOException ("invalid characters in hex string");
        }//end for
        
        try {
            fin.close();
        } catch (IOException e) {
            if (DEBUG) System.out.println("LicenseStreamHelper.fileToHexString: couldnt close inputstream:"+e.getMessage());
        }//end try catch
        return fileString;
    }//end method

    public void hexStringToFile(File f, String hex) throws IOException {
        if (DEBUG) System.out.println("Writing hex string to license file "+f);
        FileOutputStream fout = new FileOutputStream(f);
        try {
            byte[] b = hex.getBytes();
            fout.write(b);
        } catch (IOException e) {
            fout.close();
            throw e;
        }//end try catch

        try {
            fout.close();
        } catch (IOException e) {
            if (DEBUG) System.out.println("LicenseStreamHelper.hexStringToFile: couldnt close outputstream:"+e.getMessage());
        }//end try catch
        
    }//end method

    private void byteToHex(byte b, StringBuffer buf) {
        int high = ((b & 0xf0) >> 4);
        int low = (b & 0x0f);
        buf.append(hexChars[high]);
        buf.append(hexChars[low]);
    }//end method

    private byte hexToByte(byte b) {
	if (b >= 47 && b <= 57) {
		return (byte)(b-48);
	}//end if
	return (byte)(b-55); //A starts on 65 ( 65-55 = 10 = A)
    }//end method

    public String byteArrayToHexString(byte[] bytes) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < bytes.length; i++) {
            byteToHex(bytes[i],sb);
        }//end for
        return sb.toString();
    }//end method

    public byte[] hexStringToByteArray(String s) {
        byte[] string_bytes = s.getBytes();
        byte[] output_bytes = new byte[string_bytes.length/2];
        for (int i = 0; i < string_bytes.length; i+=2) {
            int hi = (hexToByte(string_bytes[i]) << 4);
            int lo = hexToByte(string_bytes[i+1]);
            byte b = (byte) ( hi | lo );
            output_bytes[i/2] = b;
        }//end for
        return output_bytes;
    }//end method

    /**
     * This method takes a license and encrypts it into a hexadecimal string
     * if the boolean "first_time" is set it uses a different encryption
     * this is here because the license we distribute should b encrypted differently to
     * the licenses stored and used by test/taskbench
     */
    public String encodeLicense(License toencode, boolean first_time) throws LicenseHelperException{

        Digest crc1 = new Crc8();
        Digest crc2 = new Crc16();
        Digest crc3 = new Crc32();
        byte[] digest = null;
        Cipher cipher = new Blowfish();
        byte[] secret = new byte[8];
        byte[] tempa = new byte[8];
        byte[] tempb = new byte[8];
        byte[] binkey = new byte[12];
        
        byte[] encrypted;
        
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        byte[] tmp_calc1;        

        try {
        
            //
            // For now we shall just spit everything into the byte array
            // later we shall encrypt and CRC check it all and add noise
            //
            writeInt(bout,toencode.getSerialNumber());

            writeShort(bout,toencode.getStartDay());
            writeShort(bout,toencode.getStartMonth());
            writeShort(bout,toencode.getStartYear());

            writeShort(bout,toencode.getFinishDay());
            writeShort(bout,toencode.getFinishMonth());
            writeShort(bout,toencode.getFinishYear());

            // a CRC16 check
            writeCRC(crc2,bout);

            // write 7 bytes of noise
            writeNoise(7,bout);

            writeBoolean(bout,toencode.getEvaluateScapa());
            writeBoolean(bout,toencode.getDemonstrateScapa());
            writeBoolean(bout,toencode.getEvaluateOwned());
            writeBoolean(bout,toencode.getEvaluateOwnedOthers());
            writeBoolean(bout,toencode.getPublishEvaluation());

            // a CRC32 check
            writeCRC(crc3,bout);

            ArrayList tmp = toencode.getUserNames();
            writeInt(bout,tmp.size());
            for (int i = 0; i < tmp.size(); i++) {
                writeString(bout, (String)tmp.get(i));
            }//end for

            // a CRC32 check
            writeCRC(crc3,bout);

            // write 29 bytes of noise
            writeNoise(29,bout);

            writeInt(bout,toencode.getTaskBenchLimit());
            writeInt(bout,toencode.getTestBenchLimit());
            writeInt(bout,toencode.getEngineLimit());
            writeInt(bout,toencode.getUserLimit());
            writeString(bout,toencode.getConnector());

            // a CRC32 check
            writeCRC(crc3,bout);

            tmp = toencode.getServers();
            writeInt(bout,tmp.size());
            for (int i = 0; i < tmp.size(); i++) {
                writeString(bout, (String)tmp.get(i));
            }//end for
            writeInt(bout,toencode.getServerLimit());

            // a CRC16 check
            writeCRC(crc2,bout);

            // write 11 bytes of noise
            writeNoise(11,bout);

            writeString(bout,toencode.getFirstName());
            writeString(bout,toencode.getLastName());
            writeString(bout,toencode.getOrganisation());
            writeString(bout,toencode.getAddress());
            writeString(bout,toencode.getEmail());

            // a CRC16 check
            writeCRC(crc2,bout);
            // a CRC32 check
            writeCRC(crc3,bout);

            ///////////////////////////////////////////////////////////////
            //VERSION 2 OF THE LICENSE, INCLUDES 1 MORE INT AND A CRC CHECK
            writeInt(bout,toencode.getTestAnalysis());
            // a CRC16 check
            writeCRC(crc2,bout);
            //END VERSION 2 ADDITION
            ////////////////////////////////////////////////////////////////

            ///////////////////////////////////////////////////////////////
            //VERSION 3 OF THE LICENSE, INCLUDES 1 MORE STRING AND A CRC CHECK
            writeString(bout,toencode.getCustomerRef());
            writeBoolean(bout,toencode.getPerfmon());
            // a CRC8 check
            writeCRC(crc1,bout);
            //END VERSION 3 ADDITION
            ////////////////////////////////////////////////////////////////

            ///////////////////////////////////////////////////////////////
            //VERSION 4 OF THE LICENSE, INCLUDES 1 MORE ARRAYLIST AND A CRC CHECK
            tmp = toencode.getInvokers();
            writeInt(bout,tmp.size());
            for (int i = 0; i < tmp.size(); i++) {
                writeString(bout, (String)tmp.get(i));
            }//end for
            // a CRC16 check
            writeCRC(crc2,bout);
            //END VERSION 4 ADDITION
            ////////////////////////////////////////////////////////////////

            ///////////////////////////////////////////////////////////////
            //VERSION 5 OF THE LICENSE, INCLUDES 1 MORE BOOLEAN AND A CRC CHECK
            writeBoolean(bout,toencode.getSDKCreate());
            // a CRC32 check
            writeCRC(crc3,bout);
            //END VERSION 5 ADDITION
            ////////////////////////////////////////////////////////////////

            ///////////////////////////////////////////////////////////////
            //VERSION 6 OF THE LICENSE, INCLUDES 4 MORE STRINGS AND A CRC CHECK
            writeString(bout,toencode.getMACAddress());
            writeString(bout,toencode.getSystemName());
            writeString(bout,toencode.getScapaVersion());
            writeString(bout,toencode.getSystemInfo());
            // a CRC16 check
            writeCRC(crc2,bout);
            //END VERSION 6 ADDITION
            ////////////////////////////////////////////////////////////////
            
            ///////////////////////////////////////////////////////////////
            //VERSION 7 OF THE LICENSE, INCLUDES 1 MORE INT AND A CRC CHECK
            writeInt(bout,toencode.getMinWaitTime());
            writeCRC(crc3,bout);
            //END VERSION 7 ADDITION
            ////////////////////////////////////////////////////////////////

//@@@@        FileOutputStream fout = new FileOutputStream("ulicense.txt");
//@@@@        fout.write(byteArrayToHexString(bout.toByteArray()).getBytes());

            //
            // If this is the user adding the license from one we distributed, 
            // decrypt it with secret1 and 3 rounds of encryption
            //
            if (first_time) {
                encrypted = encryptWithCipher(cipher, SECRET1, bout.toByteArray(),3);
            //
            // If this is a license which has been added, re-encrypted and
            // copied to the licenses directory, decrypt it with secret2 and
            // 2 rounds of encryption
            //
            } else {
                encrypted = encryptWithCipher(cipher, SECRET2, bout.toByteArray(),2);
            }//end if

        } catch (IOException e) {
            throw new LicenseHelperException("io error (this should never happen)");            
        }//end try catch

        return LICENSE_BEGIN+byteArrayToHexString(encrypted)+LICENSE_END;
    }//end method

    public License decodeLicense(String s, boolean first_time) throws LicenseHelperException, Throwable {

        Digest crc1 = new Crc8();
        Digest crc2 = new Crc16();
        Digest crc3 = new Crc32();
        byte[] digest = null;
        Cipher cipher = new Blowfish();
        byte[] secret = new byte[8];
        byte[] tempa = new byte[8];
        byte[] tempb = new byte[8];
        byte[] binkey = new byte[12];

        byte[] tmp_calc1;        

        byte[] encrypted = hexStringToByteArray(s);  

        byte[] bytes;

        if (first_time) {

            try {
                bytes = decryptWithCipher(cipher, SECRET1, encrypted, 3);
            } catch (IOException e) {
                throw new LicenseHelperException("io error (this should never happen)");            
            }//end try catch

        } else {

            try {
                bytes = decryptWithCipher(cipher, SECRET2, encrypted, 2);
            } catch (IOException e) {
                throw new LicenseHelperException("io error (this should never happen)");            
            }//end try catch

        }//end if

        ByteArrayInputStream bytes_in = new ByteArrayInputStream(bytes);
        InputStream bin = bytes_in;
        
        License license = new License();
        
        try {
        
            //
            // For now we shall just spit everything into the byte array
            // later we shall encrypt and CRC check it all and add noise
            //
            license.setSerialNumber(readInt(bin));

            license.setStartDay(readShort(bin));
            license.setStartMonth(readShort(bin));
            license.setStartYear(readShort(bin));

            license.setFinishDay(readShort(bin));
            license.setFinishMonth(readShort(bin));
            license.setFinishYear(readShort(bin));

            // a CRC16 check
            if (!readAndCheckCRC(crc2,bytes,bin)) throw new LicenseHelperException("CRC check failed");

            // skip over 7 bytes of noise
            readNoise(7,bin);

            license.setEvaluateScapa(readBoolean(bin));
            license.setDemonstrateScapa(readBoolean(bin));
            license.setEvaluateOwned(readBoolean(bin));
            license.setEvaluateOwnedOthers(readBoolean(bin));
            license.setPublishEvaluation(readBoolean(bin));

            // a CRC32 check
            if (!readAndCheckCRC(crc3,bytes,bin)) throw new LicenseHelperException("CRC check failed");

            ArrayList tmp = new ArrayList();
            int size = readInt(bin);
            for (int i = 0; i < size; i++) {
                tmp.add(readString(bin));
            }//end for
            license.setUserNames(tmp);

            // a CRC32 check
            if (!readAndCheckCRC(crc3,bytes,bin)) throw new LicenseHelperException("CRC check failed");

            // skip over 29 bytes of noise
            readNoise(29,bin);

            license.setTaskBenchLimit(readInt(bin));
            license.setTestBenchLimit(readInt(bin));
            license.setEngineLimit(readInt(bin));
            license.setUserLimit(readInt(bin));
            license.setConnector(readString(bin));

            // a CRC32 check
            if (!readAndCheckCRC(crc3,bytes,bin)) throw new LicenseHelperException("CRC check failed");

            tmp = new ArrayList();
            size = readInt(bin);
            for (int i = 0; i < size; i++) {
                tmp.add(readString(bin));
            }//end for
            license.setServers(tmp);
            license.setServerLimit(readInt(bin));

            // a CRC16 check
            if (!readAndCheckCRC(crc2,bytes,bin)) throw new LicenseHelperException("CRC check failed");

            // skip over 11 bytes of noise
            readNoise(11,bin);

            license.setFirstName(readString(bin));            
            license.setLastName(readString(bin));            
            license.setOrganisation(readString(bin));            
            license.setAddress(readString(bin));            
            license.setEmail(readString(bin));            

            // a CRC16 check
            if (!readAndCheckCRC(crc2,bytes,bin)) throw new LicenseHelperException("CRC check failed");
            // a CRC32 check
            if (!readAndCheckCRC(crc3,bytes,bin)) throw new LicenseHelperException("CRC check failed");

            String oldmessage = null;
            
            String oldVersionMessage = "License version is not compatible with this version of Scapa. Please contact Scapa Technologies for a new license.";

            try {
                ////////////////////////////////////////////////////////////////
                //VERSION 2 OF THE LICENSE, INCLUDES 1 MORE INT AND A CRC CHECK
                license.setTestAnalysis(readInt(bin));
                // a CRC16 check
                if (!readAndCheckCRC(crc2,bytes,bin)) throw new LicenseHelperException("CRC check failed");
                //END VERSION 2 ADDITION
                ////////////////////////////////////////////////////////////////
            } catch (Throwable e) {
                oldmessage = "read old license (version 1), setting test analysis to -1";                
                license.setTestAnalysis(-1);
                throw new LicenseHelperException(oldVersionMessage);
            }//end try catch

            try {
                ///////////////////////////////////////////////////////////////
                //VERSION 3 OF THE LICENSE, INCLUDES 1 MORE STRING AND A CRC CHECK
                license.setCustomerRef(readString(bin));
                license.setPerfmon(readBoolean(bin));
                // a CRC8 check
                if (!readAndCheckCRC(crc1,bytes,bin)) throw new LicenseHelperException("CRC check failed");
                //END VERSION 3 ADDITION
                ////////////////////////////////////////////////////////////////
            } catch (Throwable e) {
                if (oldmessage == null) {
                    oldmessage = "read old license (version 2), setting customer ref to UNKNOWN, and perfmon to FALSE";                
                }//end if
                license.setCustomerRef("UNKNOWN");
                license.setPerfmon(false);
                throw new LicenseHelperException(oldVersionMessage);
            }//end try catch

            try {
                ///////////////////////////////////////////////////////////////
                //VERSION 4 OF THE LICENSE, INCLUDES 1 MORE ARRAYLIST AND A CRC CHECK
                tmp = new ArrayList();
                size = readInt(bin);
                for (int i = 0; i < size; i++) {
                    tmp.add(readString(bin));
                }//end for
                license.setInvokers(tmp);
                // a CRC16 check
                if (!readAndCheckCRC(crc2,bytes,bin)) throw new LicenseHelperException("CRC check failed");
                //END VERSION 4 ADDITION
                ////////////////////////////////////////////////////////////////
            } catch (Throwable e) {
                if (oldmessage == null) {
                    oldmessage = "read old license (version 3), setting invokers to 0 (none)";                
                }//end if
                license.setInvokers(new ArrayList());
                throw new LicenseHelperException(oldVersionMessage);
            }//end try catch

			try {
	            ///////////////////////////////////////////////////////////////
	            //VERSION 5 OF THE LICENSE, INCLUDES 1 MORE BOOLEAN AND A CRC CHECK
	            license.setSDKCreate(readBoolean(bin));
	            // a CRC32 check
                if (!readAndCheckCRC(crc3,bytes,bin)) throw new LicenseHelperException("CRC check failed");
	            //END VERSION 5 ADDITION
	            ////////////////////////////////////////////////////////////////
			} catch (Throwable e) {
                if (oldmessage == null) {
                    oldmessage = "read old license (version 4), setting SDK crc create to false";                
                }//end if
                license.setSDKCreate(false);
                throw new LicenseHelperException(oldVersionMessage);
			}//end try catch

			try {
	            ///////////////////////////////////////////////////////////////
	            //VERSION 6 OF THE LICENSE, INCLUDES 4 MORE STRINGS AND A CRC CHECK
	            license.setMACAddress(readString(bin));
	            license.setSystemName(readString(bin));
	            license.setScapaVersion(readString(bin));
	            license.setSystemInfo(readString(bin));
	            // a CRC16 check
                if (!readAndCheckCRC(crc2,bytes,bin)) throw new LicenseHelperException("CRC check failed");
	            //END VERSION 6 ADDITION
	            ////////////////////////////////////////////////////////////////
			} catch (Throwable e) {
                if (oldmessage == null) {
                    oldmessage = "read old license (version 5), setting MAC Address, System Name, Scapa Version, System Info to null string";                
                }//end if
                license.setMACAddress("");
                license.setSystemName("");
                license.setScapaVersion("");
                license.setSystemInfo("");
                throw new LicenseHelperException(oldVersionMessage);
			}//end try catch
			
			try {
	            //////////////////////////////////////////////////////////////////////////////
	            //VERSION 7 OF THE LICENSE, INCLUDES 1 MORE INT (MinWaitTime) AND A CRC CHECK
	            license.setMinWaitTime(readInt(bin));
	            // a CRC32 check
                if (!readAndCheckCRC(crc3,bytes,bin)) throw new LicenseHelperException("CRC check failed");
	            //END VERSION 7 ADDITION
	            ////////////////////////////////////////////////////////////////
			} catch (Throwable e) {
                if (oldmessage == null) {
                    oldmessage = "read old license (version 6), setting MinWaitTime to MAX_INT ms";                
                }//end if
                license.setMinWaitTime(Integer.MAX_VALUE);
                throw new LicenseHelperException(oldVersionMessage);
			}//end try catch


            
            if (oldmessage != null) {
                System.out.println(oldmessage);
            }//end if
            
        } 
        catch (IOException e) 
        {
            System.out.println(e.getMessage());
            //e.printStackTrace();
            throw new LicenseHelperException("io error (this should never happen)");            
        }//end try catch
        
        return license;
    }//end method

    public byte[] encryptWithCipher(Cipher cipher, long seed, byte[] bytes, int recursion_depth) throws IOException {

        //
        // get the secret number as a byte array
        //
        byte[] secret = new byte[8];
        Utilities.packLong(secret, (short)(0), seed);

        //
        // create an outputstream to write to easily
        //
	    ByteArrayOutputStream bout = new ByteArrayOutputStream();

        int div_8 = bytes.length / 8;
        int rem_8 = bytes.length % 8;

        byte[] tmp_clean = new byte[8];       
        byte[] tmp_digest = new byte[8];       

	    for (int i = 0; i < div_8; i++) {
            //
            // reset the cipher with the new secret number
            //  
            cipher.reset(secret);

            //
            // get the next 8 bytes of data
            //
            System.arraycopy(bytes,i*8,tmp_clean,0,8);

            //
            // encrypt that 8 bytes
            //
            cipher.encrypt(tmp_clean,tmp_digest);
            
            //
            // write that encrypted 8 bytes to the output
            //
            writeBytes(bout,tmp_digest);

            //
            // bitwise XOR the secret number with the previous encrypted 8 bytes
            //            
            for (int k = 0; k < 8; k++) {
                // is it possible to make this from the secret number AND the digest number?
                // remember it needs to be reversible
                secret[k] = (byte) (secret[k] ^ tmp_digest[k]);
            }//end for

        }//end for

        tmp_digest = new byte[rem_8];
        System.arraycopy(bytes,div_8*8,tmp_digest,0,rem_8);
        writeBytes(bout,tmp_digest);

        //
        // Shuffle the byte array, split into 3, block 3 moves to 1, block 1 moves to 2, block 2 moves to 3
        //
        byte[] src = bout.toByteArray();

        int div_3 = src.length/3;
        int rem_3 = src.length%3;

        byte[] dest = new byte[src.length];
        System.arraycopy(src, div_3*2,dest, 0               ,div_3+rem_3);
        System.arraycopy(src, div_3  ,dest, (div_3*2)+rem_3 ,div_3);
        System.arraycopy(src, 0      ,dest, (div_3)+rem_3   ,div_3);


        if (recursion_depth > 1) {
            return encryptWithCipher(cipher,seed,dest,recursion_depth-1);
        } else {
            return dest;
        }//end if
    }//end method


    public byte[] decryptWithCipher(Cipher cipher, long seed, byte[] src, int recursion_depth) throws IOException {


        //
        // Unshuffle the byte array
        //
        int div_3 = src.length/3;
        int rem_3 = src.length%3;

        byte[] bytes = new byte[src.length];
        System.arraycopy(src , 0               ,bytes ,div_3*2 ,div_3+rem_3);
        System.arraycopy(src , (div_3*2)+rem_3 ,bytes ,div_3   ,div_3);
        System.arraycopy(src , (div_3)+rem_3   ,bytes ,0       ,div_3);


        //
        // get the secret number as a byte array
        //
        byte[] secret = new byte[8];
        Utilities.packLong(secret, (short)(0), seed);

        //
        // create an outputstream to write to easily
        //
	    ByteArrayOutputStream bout = new ByteArrayOutputStream();

        int div_8 = bytes.length / 8;
        int rem_8 = bytes.length % 8;

        byte[] tmp_clean = new byte[8];       
        byte[] tmp_digest = new byte[8];       

	    for (int i = 0; i < div_8; i++) {
            //
            // reset the cipher with the new secret number
            //  
            cipher.reset(secret);

            //
            // get the next 8 bytes of data
            //
            System.arraycopy(bytes,i*8,tmp_digest,0,8);

            //
            // encrypt that 8 bytes
            //
            cipher.decrypt(tmp_digest,tmp_clean);
            
            //
            // write that decrypted 8 bytes to the output
            //
            writeBytes(bout,tmp_clean);

            //
            // bitwise XOR the secret number with the previous encrypted 8 bytes
            //            
            for (int k = 0; k < 8; k++) {
                // is it possible to make this from the secret number AND the digest number?
                // remember it needs to be reversible
                secret[k] = (byte) (secret[k] ^ tmp_digest[k]);
            }//end for

        }//end for

        tmp_clean = new byte[rem_8];
        System.arraycopy(bytes,div_8*8,tmp_clean,0,rem_8);
        writeBytes(bout,tmp_clean);

        if (recursion_depth > 1) {
            return decryptWithCipher(cipher,seed,bout.toByteArray(),recursion_depth-1);
        } else {
            return bout.toByteArray();
        }//end if
     }//end method




    public void writeNoise(int bytes, ByteArrayOutputStream bout) throws IOException {
        byte[] noise = new byte[bytes];
        random_gen.nextBytes(noise);
        if (DEBUG_NOISE) {
            System.out.println("writing "+bytes+" bytes of noise: ");
            for (int i = 0; i < bytes-1; i++) {
                System.out.print(noise[i]+",");
            }//end for
            System.out.println(noise[bytes-1]);
        }//end if
        writeBytes(bout,noise);
    }//end method

    public void readNoise(int bytes, InputStream bin) throws IOException {
        if (DEBUG_NOISE) System.out.println(bytes+"bytes of noise skipped");
        readAndCheckBytes(bin,bytes);
    }//end method

    public void writeCRC(Digest crc, ByteArrayOutputStream bout) throws IOException {
        crc.reset();
        byte[] written_data = bout.toByteArray();
        for (int i = 0; i < written_data.length; i++) {
            crc.add(written_data[i]);
        }//end for
        writeString(bout,byteArrayToHexString(crc.getDigest()));
        if (DEBUG_CRC) System.out.println("written CRC = "+byteArrayToHexString(crc.getDigest()));
    }//end method


    /**
     * A method which takes all the bytes read so far, calculates a CRC, reads in a stored CRC
     * (which is assumed to follow the current data) and compares the two
     */
    public boolean readAndCheckCRC(Digest crc, byte[] bytes, InputStream bin) throws IOException {

        //
        // this has to be read now otherwise reading the digest string will alter it
        //
        int read_so_far = bytes.length - bin.available();

        //
        // Get the stored digest
        //
        String stored_digest_string = readString( bin );
        byte[] stored_digest = hexStringToByteArray( stored_digest_string );

        //
        // Get all the bytes read so far (to calculate the CRC on)
        //
        byte[] stored_data = new byte[read_so_far];
        System.arraycopy(bytes, 0, stored_data, 0, read_so_far);

        //
        // calculate the CRC
        //
        crc.reset();
        for (int i = 0; i < stored_data.length; i++) {
            crc.add(stored_data[i]);
        }//end for
        byte[] calculated_digest = crc.getDigest();

        if (DEBUG_CRC) System.out.println("read stored CRC = "+stored_digest_string);
        if (DEBUG_CRC) System.out.println("calculated CRC = "+byteArrayToHexString(calculated_digest));

        //
        // check the the CRC is correct
        //
        return Arrays.equals( stored_digest, calculated_digest );
    }//end method

    public static boolean readBoolean(InputStream socket) throws IOException {
        byte[] bytes = readAndCheckBytes(socket,1);
        if (bytes[0] == 15) {
            return true;
        } else if (bytes[0] == 0) {
            return false;
        }//end if
      
        throw new IOException("boolean byte neither ff nor 00 "+bytes[0]);
    }//end method

    public static void writeBoolean(OutputStream socket, boolean b) throws IOException {
        byte[] bytes = new byte[1];
        if (b) bytes[0] = 0xf;
        if (!b) bytes[0] = 0x0;

        writeBytes(socket,bytes);
    }//end method


	public static long readLong(InputStream socket) throws IOException {
		byte[] bytes = readAndCheckBytes(socket,8);
		long dataInt =0;

		for (int i = 0; i < bytes.length; i++) {
			dataInt = ( dataInt << 8 ) + ( bytes[i] & 0xff );
		}//end for

		return dataInt;
	}//end method

 	public static void writeLong(OutputStream socket, long toWrite) throws IOException {
		byte[] bytes = new byte[8];
		long shift = bytes.length * 8;
		for (int i = 0; i < bytes.length; i++) {
			shift -= 8;
			bytes[i] = (byte) ( toWrite >> shift );
		}//end for

		writeBytes(socket,bytes);
	}//end method

	public static String readString(InputStream socket) throws IOException {
		int size = readInt(socket);
		byte[] bytes = readAndCheckBytes(socket,size);
		return new String(bytes);
	}//end method

	public static void writeString(OutputStream socket, String toWrite) throws IOException {
		writeInt(socket,toWrite.length());
		byte[] bytes = toWrite.getBytes();
		writeBytes(socket,bytes);
	}//end method
	
	public static short readShort(InputStream socket) throws IOException {
		byte[] bytes = readAndCheckBytes(socket,2);
		short dataInt =0;

		for (int i = 0; i < bytes.length; i++) {
			dataInt = (short) ( ( dataInt << 8 ) + (short)( bytes[i] & 0xff ) );
		}//end for

		return dataInt;
	}//end method

	public static void writeShort(OutputStream socket, short toWrite) throws IOException {
		byte[] bytes = new byte[2];
		int shift = bytes.length * 8;
		for (int i = 0; i < bytes.length; i++) {
			shift -= 8;
			bytes[i] = (byte) ( toWrite >> shift );
		}//end for

		writeBytes(socket,bytes);
	}//end method

	public static int readInt(InputStream socket) throws IOException {
		byte[] bytes = readAndCheckBytes(socket,4);
		int dataInt =0;

		for (int i = 0; i < bytes.length; i++) {
			dataInt = ( dataInt << 8 ) + ( bytes[i] & 0xff );
		}//end for

		return dataInt;
	}//end method

	public static void writeInt(OutputStream socket, int toWrite) throws IOException {
		byte[] bytes = new byte[4];
		int shift = bytes.length * 8;
		for (int i = 0; i < bytes.length; i++) {
			shift -= 8;
			bytes[i] = (byte) ( toWrite >> shift );
		}//end for

		writeBytes(socket,bytes);
	}//end method

	public static void writeBytes(OutputStream socket, byte[] bytes) throws IOException {

		for (int i = 0; i < bytes.length; i++) {
			socket.write(bytes[i]);
		}//end for
	}//end method

	public static byte[] readAndCheckBytes(InputStream socket, int bytesize) throws IOException {
		byte[] bytes = new byte[bytesize];

		int newRead = 0;
		for (int i = 0; i < bytesize; i++) {

			if (socket.available() < 1) {
				throw new EOFException("end of stream reached while reading bytes");
			}//end if

			// read in a new value - cant be a byte since it may return -1 (EOF)
			newRead = socket.read();

			// end of stream
			if (newRead == -1) {
				throw new EOFException("end of stream reached while reading bytes");
			}//end if

			// check that the byte read is a proper byte
			if (newRead < 0 || newRead > 255) {
				//System.out.println("non byte value read from stream - "+newRead);
			}//end if

			bytes[i] = (byte)newRead;	
		}//end for

		return bytes;
	}//end method


    private static final long SECRET1 = 0XCAFE0DEFACE0BABEL;
    private static final long SECRET2 = 0X3ABE30FED0DEFACEL;
}//end class
