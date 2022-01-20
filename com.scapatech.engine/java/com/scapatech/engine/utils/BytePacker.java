/*
 * @(#)BytePacker.java      09/12/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.engine.utils;

import java.io.UnsupportedEncodingException;

import com.scapatech.utils.Utilities;

 public class BytePacker
 {
    /**
     * Pack a byte into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the byte
     */
    public static void packByte(byte data[], int offset, byte value)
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
    public static void packShort(byte data[], int offset, short value)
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
    public static void packInt(byte data[], int offset, int value)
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
    public static void packLong(byte data[], int offset, long value)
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
    public static void packFloat(byte data[], int offset, float value)
    {
        packInt(data, offset, Float.floatToIntBits(value));
    }

    /**
     * Pack a double into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the double
     */
    public static void packDouble(byte data[], int offset, double value)
    {
        packLong(data, offset, Double.doubleToLongBits(value));
    }

    /**
     * Pack a string into a position within a byte array
     * @param data the byte array into which to pack
     * @offset the position at which to start packing
     * @value the value of the string
     */
    public static void packString(byte data[], int offset, String value)
    {
        byte other[];
        
        try
        {
        	other = value.getBytes(Utilities.TEXT_ENCODING);
        }
        catch (UnsupportedEncodingException e)
        {
        	other = value.getBytes();
        }
        
        int  length  = other.length;
        for (int i = 0; i < length; i++)
            data[offset + i] = other[i];
        data[offset + length] = (byte)0;
    }

    /**
     * Unpack a byte from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the byte
     */
    public static byte unpackByte(byte data[], int offset)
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
    public static short unpackShort(byte data[], int offset)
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
    public static int unpackInt(byte data[], int offset)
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
    public static long unpackLong(byte data[], int offset)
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
    public static String unpackString(byte data[], int offset)
    {
    	String unpacked = "";
    	int len = 0;
    	int i = offset;
    	
    	while (data[i]!=0 && i++<data.length)
    		len++;
    	
    	byte [] s = new byte[len];

    	for (i=0; i<len; i++)
        	s[i] = data[i+offset];
        
        try
        {
        	unpacked = new String(s, Utilities.TEXT_ENCODING);
        }
        catch (UnsupportedEncodingException e)
        {
        	e.printStackTrace();
        	unpacked = new String(s);
        }
    	
        return unpacked;
    }

    /**
     * Unpack a float from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the float
     */
    public static float unpackFloat(byte data[], int offset)
    {
        return Float.intBitsToFloat(unpackInt(data, offset));
    }

    /**
     * Unpack a double from a position within a byte array
     * @param data the byte array from which to unpack
     * @offset the position at which to start unpacking
     * @return the value of the double
     */
    public static double unpackDouble(byte data[], int offset)
    {
        return Double.longBitsToDouble(unpackLong(data, offset));
    }
}
