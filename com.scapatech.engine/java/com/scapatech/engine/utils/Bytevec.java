/*
 * @(#)Bytevec.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke, Neil Sanderson.
 *
 */

package com.scapatech.engine.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UnsupportedEncodingException;

import com.scapatech.utils.ScapaProgressListener;
import com.scapatech.utils.Utilities;

/** The Bytevec class provides a memory-mapped byte vector object which contains engine defined data types.
 * The encode methods encode data types into the byte vector and the decode methods decode data
 * types from the byte vector. The byte vector is not intended to be a random access storage medium.
 * The byte vector maintains an internal byte vector pointer at which data types are encoded and decoded;
 * the pointer is advanced whenever a data type is encoded or decoded such that the resulting pointer
 * refers to the next usable byte in the byte vector after the encoded or decoded data type. There are
 * methods however to get and set the pointer; frequent use of the set method may well cause poor
 * performance (like seek on file). The byte vector is based on a temporarily created RandomAccessFile object
 * such that memory considerations do not limit the potential size of the byte vector. This file is created 
 * and opened in the Bytevec's constructor and is named based on a call to System.currentTimeMillis().
 * The file is deleted again within the finalize() method.
 * Heed the warning that the contents of this file must not be modified and can not in a defined manner be
 * examined, except by use of the methods in this class, of course. The detailed layout of data types in the
 * byte vector matches a corresponding data class in the implementation of the engine. The Bytevec class should
 * be used to encode and decode all complex binary data exchanged with the engine.
 */

public class Bytevec
{
    private int     ptr = 0;
    
//    public static final int BLOCK_SIZE = 1024;
//    public static final int BLOCK_SIZE = 32768; ~1024k/sec
    public static final int BLOCK_SIZE = 65536;
    
    //
    // This provides optimisation but will be slow if the bytevec is not accessed
    // linearly
    //
    public static final boolean LINEAR_OPTIMISATION = true;
    public static int buffersize = 262144;    
    byte[] buffer = new byte[buffersize];    
    int bufferOffset = -9999999;

    transient int size;
    transient byte [] cache;
    transient int cachePtr;
    
    File file;
    RandomAccessFile stream;
    
    ScapaProgressListener spg = null;
    
    /** Simple constructor
     */
    public Bytevec() throws BytevecException
    {
        // TODO This file; "%SCAPA_ROOT%projects/<timestamp>.tmp", generated when creating a Bytevec, is sometimes not deleted ???
    	//file = new File(Utilities.fixPath(Utilities.stdPath("\\projects\\" + String.valueOf(System.currentTimeMillis()) + ".tmp")));
    	
        try
        {
        	//if (!file.getParentFile().exists())	//if the projects directory doesn't exist, create it
        	//	file.getParentFile().mkdirs();
        	
        	file = File.createTempFile("Scapa_" + getClass().getSimpleName() + "-", null);
        	file.deleteOnExit();

            stream = new RandomAccessFile(file, "rw");
        }
        catch (java.io.IOException e)
        {
            throw new BytevecException("Problem creating underlying temporary file (" + e.getMessage() + ")");
        }
    } 

    /** Constructor accepts a Channel object and creates the Bytevec based on the data read from the channel
     * @param size the amount of data (in bytes) to be read from the channel
     * @param channel the channel from which to read the data
     */
    public Bytevec(int size, Channel channel, ScapaProgressListener spg) throws BytevecException
    {
        this();
        
        this.size = size;
        
        int blocks = size/BLOCK_SIZE;
        int remainder = size%BLOCK_SIZE;
        
        byte [] buffer = new byte[BLOCK_SIZE];
        
        for (int i=0; i<=blocks; i++)
        {
            if (i==blocks)
            {
                buffer = new byte[remainder];
            }
                
            try
            {
                if (spg != null) {
                    channel.recv(buffer,spg);
                } else {
                    channel.recv(buffer);
                }//end if
            }
            catch (java.io.IOException e)
            {
                throw new BytevecException("Failed to receive the encoded profile (" + e.getMessage() + ")");
            }    
                
            try
            {
                stream.write(buffer);
            }
            catch (java.io.IOException e)
            {
                throw new BytevecException("Failed to store the encoded profile to file (" + e.getMessage() + ")");
            }    
        }
    }
    
    /** Send the contents of the Bytevec across a channel
     * @param the Channel object across which to send the Bytevec
     */
    public void send(Channel channel) throws BytevecException
    {
        long len = 0;
        
        try
        {
            len = stream.length();
        }
        catch (java.io.IOException e)
        {
            throw new BytevecException("Failed to determine size of underlying temporary file (" + e.getMessage() + ")");
        }    
        
        int blocks = (int)len/BLOCK_SIZE;
        int remainder = (int)len%BLOCK_SIZE;
        
        byte [] buffer = new byte[BLOCK_SIZE];
        
        try
        {
            stream.seek(0);
        }
        catch (java.io.IOException e)
        {
            throw new BytevecException("Failed to set pointer in underlying temporary file (" + e.getMessage() + ")");
        }    

        for (int i=0; i<=blocks; i++)
        {
            if (i==blocks)
            {
                buffer = new byte[remainder];
            }
                
            try
            {
                stream.read(buffer);
            }
            catch (java.io.IOException e)
            {
                throw new BytevecException("Failed to read underlying temporary file (" + e.getMessage() + ")");
            }
            
            try
            {
                channel.send(buffer);
            }
            catch (java.io.IOException e)
            {
                throw new BytevecException("Failed to send on channel (" + e.getMessage() + ")");
            }    
        }
    }    
    
    /** Delete the temporary before garbage collection
     */
    public void finalize()
    {
        try
        {
            stream.close();
        }
        catch (java.io.IOException e)
        {
//            System.out.println("Failed to close temporary RandomAccessFile");
        }
        
        if (!file.delete())
        {
//            System.out.println("Failed to delete temporary file " + file.getPath());
        }    
    }
    

    /** Delete the temporary
     */
    public void tidyUp()
    {
        try
        {
            stream.close();
        }
        catch (java.io.IOException e)
        {
            System.out.println("Failed to close temporary RandomAccessFile");
        }
        
        if (!file.delete())
        {
            if (file.exists()) {
                System.out.println("Failed to delete temporary file " + file.getPath());
            }//end if
        }    
    }
        
    
    /** Get the value of the bytevec pointer
     */
    public int getPointer() throws BytevecException
    {
        return ptr;
    }

    
    /** Set the value of the bytevec pointer
     * @param ptr the new value of the pointer
     */
    public void setPointer(int ptr) throws BytevecException
    {
        try
        {
            stream.seek(ptr);
        }
        catch (java.io.IOException e)
        {
            throw new BytevecException("Failed to set pointer to position " + ptr + " (" + e.getMessage() + ")");
        }    
        
        this.ptr = ptr;
    }

    public void reset() throws BytevecException
    {
        try
        {
            stream.seek(0);
        }
        catch (java.io.IOException e)
        {
            throw new BytevecException("Failed to set pointer to position " + ptr + " (" + e.getMessage() + ")");
        }    
        
        this.ptr = 0;
        cache = null;
    }


    /** Encode a byte value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded byte
     * @param value the byte value to encode
     */
    public void encodeByte(byte value) throws BytevecException
    {
	    byte [] b = new byte[1];
	    
	    b[0] = (byte)((value >>> (8 * 0)) & 0XFF);
	    
	    try
	    {
	        stream.write(b);
	    }    
	    catch (java.io.IOException e)
	    {
	        throw new BytevecException("Failed to write to underlying temporary file (" + e.getMessage() + ")");
	    }    
	    
	    ptr = ptr + 1;
    }


    /** Encode a short value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded short
     * @param value the short value to encode
     */
    public void encodeShort(short value) throws BytevecException
    {
	    byte [] b = new byte[2];
	    
	    b[0] = (byte)((value >>> (8 * 0)) & 0XFF);
	    b[1] = (byte)((value >>> (8 * 1)) & 0XFF);
	    
	    try
	    {
	        stream.write(b);
	    }    
	    catch (java.io.IOException e)
	    {
	        throw new BytevecException("Failed to write to underlying temporary file (" + e.getMessage() + ")");
	    }    
	    
	    ptr = ptr + 2;

    }

    
    /** Encode an int value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded int
     * @param value the int value to encode
     */
    public void encodeInt(int value) throws BytevecException
    {
	    byte [] b = new byte[4];
	    
	    b[0] = (byte)((value >>> (8 * 0)) & 0XFF);
	    b[1] = (byte)((value >>> (8 * 1)) & 0XFF);
	    b[2] = (byte)((value >>> (8 * 2)) & 0XFF);
	    b[3] = (byte)((value >>> (8 * 3)) & 0XFF);
	    
	    try
	    {
	        stream.write(b);
	    }    
	    catch (java.io.IOException e)
	    {
	        throw new BytevecException("Failed to write to underlying temporary file (" + e.getMessage() + ")");
	    }    

	    ptr = ptr + 4;
    }


    /** Encode a long value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded long
     * @param value the long value to encode
     */
    public void encodeLong(long value) throws BytevecException
    {
	    byte [] b = new byte[8];
	    
	    b[0] = (byte)((value >>> (8 * 0)) & 0XFF);
	    b[1] = (byte)((value >>> (8 * 1)) & 0XFF);
	    b[2] = (byte)((value >>> (8 * 2)) & 0XFF);
	    b[3] = (byte)((value >>> (8 * 3)) & 0XFF);
	    b[4] = (byte)((value >>> (8 * 4)) & 0XFF);
	    b[5] = (byte)((value >>> (8 * 5)) & 0XFF);
	    b[6] = (byte)((value >>> (8 * 6)) & 0XFF);
	    b[7] = (byte)((value >>> (8 * 7)) & 0XFF);
	    
	    try
	    {
	        stream.write(b);
	    }    
	    catch (java.io.IOException e)
	    {
	        throw new BytevecException("Failed to write to underlying temporary file (" + e.getMessage() + ")");
	    }    

	    ptr = ptr + 8;
    }

    /** Encode a float value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded float
     * @param value the float value to encode
     */
    public void encodeFloat(float value) throws BytevecException
    {
        encodeInt(Float.floatToIntBits(value));
    }


    /** Encode a double value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded double
     * @param value the double value to encode
     */
    public void encodeDouble(double value) throws BytevecException
    {
        encodeLong(Double.doubleToLongBits(value));
    }


    /** Encode a string value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded string.
     *  The string is encoded using the UTF-8 encoding and is expected to contain
     *  only the subset of possible character values which are ASCII character values.
     * @param value the string value to encode
     */
    public void encodeString(String value) throws BytevecException
    {
    	try
    	{
		    byte b[] = value.getBytes(Utilities.TEXT_ENCODING);
		    int len0 = b.length;
		    int len1 = len0 + 1;
		        
		    encodeInt(len1);
	
	        try
	        {
	            stream.seek(ptr);
	            
	            stream.write(b);
	            stream.write((byte)0);
	        }
		    catch (java.io.IOException e)
		    {
		        throw new BytevecException("Failed to write to underlying temporary file (" + e.getMessage() + ")");
		    }    
	
		    ptr = ptr + len1;
    	}
    	catch (UnsupportedEncodingException e)
    	{
    		throw new BytevecException("Failed to write to underlying temporary file - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
    	}
    }


    /** Encode a block value into the byte vector at the current bytevec pointer
     *  and advance the bytevec pointer to the next byte beyond the encoded string.
     * @param value the block value to encode
     */
    public void encodeBlock(Block value) throws BytevecException
    {
	    byte b[] = value.getBytes();
	    int len0 = b.length;
	        
	    encodeInt(len0);

        try
        {
            stream.seek(ptr);
            
            stream.write(b);
        }
	    catch (java.io.IOException e)
	    {
	        throw new BytevecException("Failed to write to underlying temporary file (" + e.getMessage() + ")");
	    }    

	    ptr = ptr + len0;
    }

    /** Decode a byte value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public byte decodeByte() throws BytevecException
    {
	    byte val = 0;
	    
        fillCache(1);
	        
        val |= (byte)((cache[ptr - cachePtr + 0] & 0XFF) << (8 * 0));
        
        ptr = ptr + 1;	    
	    
	    return val;
    }


    /** Decode a short value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public short decodeShort() throws BytevecException
    {
	    short val = 0;
	    
	    fillCache(2);
	        
	    val |= (short)((cache[ptr - cachePtr + 0] & 0XFF) << (8 * 0));
	    val |= (short)((cache[ptr - cachePtr + 1] & 0XFF) << (8 * 1));

	    ptr = ptr + 2;

	    return val;
    }


    /** Decode an int value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public int decodeInt() throws BytevecException
    {
	    int val = 0;
	    
	    fillCache(4);
	        
	    val |= (int)((cache[ptr - cachePtr + 0] & 0XFF) << (8 * 0));
	    val |= (int)((cache[ptr - cachePtr + 1] & 0XFF) << (8 * 1));
	    val |= (int)((cache[ptr - cachePtr + 2] & 0XFF) << (8 * 2));
	    val |= (int)((cache[ptr - cachePtr + 3] & 0XFF) << (8 * 3));

	    ptr = ptr + 4;

	    return val;
    }

    
    /** Decode a long value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public long decodeLong() throws BytevecException
    {
        long val = 0L;
        
	    fillCache(8);
	        
   	    val |= (long)((cache[ptr - cachePtr + 0] & 0XFF) << (8 * 0));
	    val |= (long)((cache[ptr - cachePtr + 1] & 0XFF) << (8 * 1));
	    val |= (long)((cache[ptr - cachePtr + 2] & 0XFF) << (8 * 2));
	    val |= (long)((cache[ptr - cachePtr + 3] & 0XFF) << (8 * 3));
	    val |= (long)((cache[ptr - cachePtr + 4] & 0XFF) << (8 * 4));
	    val |= (long)((cache[ptr - cachePtr + 5] & 0XFF) << (8 * 5));
	    val |= (long)((cache[ptr - cachePtr + 6] & 0XFF) << (8 * 6));
	    val |= (long)((cache[ptr - cachePtr + 7] & 0XFF) << (8 * 7));

	    ptr = ptr + 8;

	    return val;
    }

    
    /** Decode a float value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public float decodeFloat() throws BytevecException
    {
        return Float.intBitsToFloat(decodeInt());
    }


    /** Decode a double value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public double decodeDouble() throws BytevecException
    {
        return Double.longBitsToDouble(decodeLong());
    }


    /** Decode a string value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public String decodeString() throws BytevecException
    {
        int len1 = decodeInt();
		
		int len0 = len1 - 1;

//
// These changes are an optimisation, dont change
//
// Build 98 (May 2018) - we've moved to UTF-8 everywhere, however this function hasn't been changed (which is probably bad)
// Not too sure what these optimisations are all about exactly so not that keen to make changes.
// Shouldn't be a problem though since this function is only ever called while processing the engine's old results data (the profile)
// which we don't use anymore.
//		
//        byte b[] = new byte[len0];
		
        char[] b = new char[len0];
        
        fillCache(len1);
            
	    for (int i = 0; i < len0; i++)
	    {
//	        b[i] = cache[ptr - cachePtr + i];
            b[i] = (char) cache[ptr - cachePtr + i];
	    }
	        
	    byte nul = cache[ptr - cachePtr + len0];

//        String val = new String(b/*, "UTF-8"*/);
		
		ptr = ptr + len1;

//        return val;
        return String.valueOf(b);
    }
    
    /** Decode a block value from the byte vector at the bytevec pointer
     * and advance bytevec pointer to next underlying byte after last read
     */
    public Block decodeBlock() throws BytevecException
    {
        int len0 = decodeInt();
		
        byte b[] = new byte[len0];
        
        fillCache(len0);
            
	    for (int i = 0; i < len0; i++)
	    {
	        b[i] = cache[ptr - cachePtr + i];
	    }
	        
        Block val = new Block(b);
		
		ptr = ptr + len0;

        return val;
    }
    
    /** Fill the cache with the appropriate section of the underlying file
     * @param typesize the size in bytes of the value to be decoded. This is required
     * in order to determine whether the current cache contains the whole value or whether the cache
     * must be refreshed
     */
    private void fillCache(int typeSize) throws BytevecException
    {
        if (cache == null)
        {
            fillCacheFromPtr(typeSize);
        }
        else
        {
            if (ptr + typeSize > cachePtr + cache.length)
            {
                fillCacheFromPtr(typeSize);
            }    
        }
    }

    /** Fills the cache with data starting from the current ptr value.
     * @param typeSize the size in bytes of the value to be decoded. This is only required when
     * the data is of type String and could therefore potentially have a length greater than the
     * default cache size;
     */
    private void fillCacheFromPtr(int typeSize) throws BytevecException
    {
        //it is a fact that the Bytevec will be read in a linear order here - so
        //it may be possible to optimise it.
        //a cache of a large size (2/3KB) could be filled instead of reading data
        //of length <typeSize>. This cache could then be checked and read from instead of
        //reading from here
        
//        long temp_timer = 0;
//        temp_timer -= System.currentTimeMillis();
        
        int cacheSize = BLOCK_SIZE;
        
        if (typeSize > cacheSize)
        {
            cacheSize = typeSize;
        }    
            
        if (ptr + cacheSize > size)
        {
            cacheSize = size - ptr;
        }
        
        cache = new byte[cacheSize];
            
        cachePtr = ptr;

        if (LINEAR_OPTIMISATION) {
            
            //buffer ok
            if (cachePtr >= bufferOffset && cachePtr+cacheSize < (bufferOffset+buffersize)) {
    //            System.out.print("BufferOffset"+bufferOffset);
    //            System.out.print("Pointer"+ptr);
    //            System.out.println("TypeSize"+typeSize);
                System.arraycopy(buffer,cachePtr-bufferOffset,cache,0,cacheSize);
                
    //        //need to refill buffer                        
            } else {
    //            System.out.print("REFILLING, read ");
                try {
                    stream.seek((long)cachePtr);
                    int interesting = stream.read(buffer);
    ////                System.out.println(interesting);
                } catch (IOException e) {
    //                System.out.println("Couldnt read file");
                    throw new BytevecException("Could not read from underlying temporary file (" + e.getMessage() + ")");
                }//end try catch
                bufferOffset = cachePtr;   
    //            System.out.println("BufferOffset set to "+bufferOffset);
                System.arraycopy(buffer,0,cache,0,cacheSize);
            }

        } else {            
            
            try
            {
                stream.seek((long)cachePtr);
                
                stream.read(cache);
            }
            catch (java.io.IOException e)
            {
                throw new BytevecException("Could not read from underlying temporary file (" + e.getMessage() + ")");
            }    
        
        }//end if
//        temp_timer += System.currentTimeMillis();
//        System.out.println(temp_timer);

    }    
    
    public FileInputStream getFileStream () throws IOException {
        return new FileInputStream(file);
    }//end method

    public FileOutputStream getFileOutStream () throws IOException {
        return new FileOutputStream(file);
    }//end method

    public String getFileName() {
        return file.getName();
    }//end method

    public int getSize () {
        return size;
    }//end method
    
    public void setSize (int size) {
        this.size = size;   
    }//end method
}

