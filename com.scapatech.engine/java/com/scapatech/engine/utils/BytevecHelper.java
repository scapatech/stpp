/*
 * @(#)BytevecHelper.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.utils;

/** The BytevecHelper class provides helper methods for consumers of byte vectors. These methods
 * perform common operations on the byte vector in terms of the primitive methods of the byte
 * vector and are provided for programmer convenience.
 */

public class BytevecHelper
{
    /** This function encodes the value of an byte at a given pointer and returns the
     * given pointer advanced beyond the encoded byte. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeByte.
     */

    public static int encodeByteAtPointer(Bytevec bv, byte val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeByte(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

    /** This function encodes the value of an short at a given pointer and returns the
     * given pointer advanced beyond the encoded short. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeShort.
     */

    public static int encodeShortAtPointer(Bytevec bv, short val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeShort(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

    /** This function encodes the value of an int at a given pointer and returns the
     * given pointer advanced beyond the encoded int. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeInt.
     */

    public static int encodeIntAtPointer(Bytevec bv, int val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeInt(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

    /** This function encodes the value of an long at a given pointer and returns the
     * given pointer advanced beyond the encoded long. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeLong.
     */

    public static int encodeLongAtPointer(Bytevec bv, long val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeLong(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

    /** This function encodes the value of an float at a given pointer and returns the
     * given pointer advanced beyond the encoded float. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeFloat.
     */

    public static int encodeFloatAtPointer(Bytevec bv, float val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeFloat(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

    /** This function encodes the value of an double at a given pointer and returns the
     * given pointer advanced beyond the encoded double. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeDouble.
     */

    public static int encodeDoubleAtPointer(Bytevec bv, double val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeDouble(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

    /** This function encodes the value of an string at a given pointer and returns the
     * given pointer advanced beyond the encoded string. The bytevec pointer is not changed.
     * The space pointer to by the given pointer should have been reserved beforehand with
     * encodeString; extreme caution advised since string lengths are variable of course.
     */

    public static int encodeStringAtPointer(Bytevec bv, String val, int ptr) throws BytevecException
    {
	    int sav = bv.getPointer();
	    bv.setPointer(ptr);
	    bv.encodeString(val);
	    int pt2 = bv.getPointer();
	    bv.setPointer(sav);
	    return pt2;
    }

}
