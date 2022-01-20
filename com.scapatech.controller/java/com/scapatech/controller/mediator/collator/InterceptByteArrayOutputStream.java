package com.scapatech.controller.mediator.collator;

import java.io.ByteArrayOutputStream;

import com.scapatech.utils.Utilities;

/** The InterceptByteArrayOutputStream is a customised ByteArrayOutputStream which is used
 *  to write to the byte array data of intercept events. This byte array contains packed
 *  data associated with the intercept event.
 *  <P>
 *  The custom stream provides a limited number of data types which map into the set of
 *  the data types which the application document language permits for data types. One
 *  of the issues dealt with by this class is that the interceptor packs data types in
 *  little endian order whereas java uses data types in big endian order; so the read
 *  methods for relevant types perform a byte reordering. The byte reordering is performed
 *  by using class methods of the com.scapatech.utils.Utilities class.
 *
 *
 *	@author		Steven McGovern and co.
 *	@version	2.0, 07/29/03
 *
 */

public class InterceptByteArrayOutputStream extends ByteArrayOutputStream
{

    /** Constructs a new ByteArrayOutputStream
     */

    public InterceptByteArrayOutputStream()
    {
        super();
    }
    
    
    /**
     *	Writes a data item of type char to the byte array.
     *
     *	@param c		The char to write.
     */
    public void writeChar(char c)
    {
        write(((byte)c));
        
    }//function.
    
    
    /**
     *	Writes a data item of type char16 to the byte array.
     *
     *	@param c		The char16 to write.
     */
    public void writeChar16(char c)
    {
        byte[] char16Data = new byte[2];
        Utilities.packShort(char16Data,(short)0,((short)c));
        write(char16Data,0,char16Data.length);
        
    }//function.
    
    
    /**
     *	Writes a data item of type boolean to the byte array.
     *
     *	@param b		The boolean to write.
     */
    public void writeBoolean(boolean b)
    {
    	if(b)
    	{
        	write(((byte)1));
        }
        else
        {
        	write(((byte)0));
        	
        }//if/else.
        
    }//function.
    
    
    /** Writes a data item of type long to the byte array. Utilities is used to effect byte reorder.
     *  @param l the long to write
     */

    public void writeLong(long l)
    {
        byte[] longData = new byte[8];
        Utilities.packLong(longData,(short)0,l);
        write(longData,0,longData.length);
    }

    /** Writes a data item of type int to the byte array. Utilities is used to effect byte reorder.
     *  @param i the int to write
     */

    public void writeInt(int i)
    {
        byte[] intData = new byte[4];
        Utilities.packInt(intData,(short)0,i);
        write(intData,0,intData.length);
    }

    /** Writes a data item of type short to the byte array. Utilities is used to effect byte reorder.
     *  @param s the short to write
     */

    public void writeShort(short s)
    {
        byte[] shortData = new byte[2];
        Utilities.packShort(shortData,(short)0,s);
        write(shortData,0,shortData.length);
    }
    
    /** Writes a data item of type string to the byte array. The string is represented as a
     *  zero terminated ISO 8859-1 sequence.
     *  @param s the string to write
     */

    public void writeString(String s)
    {        
        for(int i=0; i<s.length(); i++)        
        {
            write((int)((byte)s.charAt(i)));
        }                    
        write((int)((byte)0));
    }   

    /** Writes a data item of type byte to the byte array.
     *  @param b the byte to write
     */

    public void writeByte(byte b)
    {
        write(b);
    }

    /** Writes a data item of type float to the byte array. Utilities is used to effect byte reorder.
     *  @param f the float to write
     */

    public void writeFloat(float f)
    {
        byte[] floatData = new byte[4];
        Utilities.packFloat(floatData,(short)0,f);
        write(floatData,0,floatData.length);
    }

    /** Writes a data item of type double to the byte array. Utilities is used to effect byte reorder.
     *  @param d the double to write
     */

    public void writeDouble(double d)
    {
        byte[] doubleData = new byte[8];
        Utilities.packDouble(doubleData,(short)0,d);
        write(doubleData,0,doubleData.length);
    }
        
    /** Writes a data item of type opaque to the byte array. The opaque is represented as a string. The
     *  string is represented as a zero terminated ISO 8859-1 sequence.
     *  @param d the double to write
     */

    /* I am really scared of this function - dont use it until you have checked it */

    public void writeOpaque(String s)
    {        
        for(int i=0; i<s.length(); i++)        
        {
            write((int)((byte)s.charAt(i)));
        }                    
        write((int)((byte)0));
    }
   
}
