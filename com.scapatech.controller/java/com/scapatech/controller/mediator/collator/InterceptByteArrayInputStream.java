package com.scapatech.controller.mediator.collator;

import java.io.ByteArrayInputStream;

import com.scapatech.controller.mediator.MediatorStrings;
import com.scapatech.utils.Utilities;

/** The InterceptByteArrayInputStream is a customised ByteArrayInputStream which is used
 *  to read from the byte array data of intercept events. This byte array contains packed
 *  data associated with the intercept event.
 *  <P>
 *  The custom stream provides a limited number of data types which map into a subset of
 *  the data types which the application document language permits for data types. One
 *  of the issues dealt with by this class is that the interceptor packs data types in
 *  little endian order whereas java uses data types in big endian order; so the read
 *  methods for relevant types perform a byte reordering. Thebyte reordering is performed
 *  by using class methods of the com.scapatech.utils.Utilities class.
 *
 *
 *	@author		Steven McGovern and co.
 *	@version	2.0, 07/29/03
 *
 */

public class InterceptByteArrayInputStream extends ByteArrayInputStream
{

    /** Constructs an InterceptByteArrayInputStream which reads from the
     *  given byte array.
     *  @param data the byte array from which data is read
     */

    public InterceptByteArrayInputStream(byte[] data)
    {
        super(data);
    }
    
    /** Reads a data item of the named type and returns the toString
     *  of the data item. The type can be one of opaque, string, int,
     *  or long.
     *  @param type the name of the type
     */

    public String typeToString(String type) throws InterceptByteArrayInputStreamException
    {    	    	
        if(type.equalsIgnoreCase("opaque"))
        {
            String s = readOpaque();
            return s;
        }
        else if(type.equalsIgnoreCase("string"))
        {
            String s = readString();
            return s;
        }
        else if(type.equalsIgnoreCase("short"))
        {
            short s = readShort();
            return String.valueOf(s);
        }
        else if(type.equalsIgnoreCase("int"))
        {
            int p = readInt();
            return String.valueOf(p);
        }
        else if(type.equalsIgnoreCase("long"))
        {
            long p = readLong();
            return String.valueOf(p);
        }
        else if(type.equalsIgnoreCase("byte"))
        {
            int p = readByte();
            return String.valueOf(p);
        }
        else if(type.equalsIgnoreCase("char"))
        {
        	char c = readChar();
        	return (String.valueOf(c));
        }
        else if(type.equalsIgnoreCase("char16"))
        {
        	char c = readChar16();
        	return (String.valueOf(c));
        }
        else if(type.equalsIgnoreCase("boolean"))
        {
        	boolean b = readBoolean();
        	return (String.valueOf(b));
        }
        else
        {
            throw new InterceptByteArrayInputStreamException(MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_UNRECG_TYPE"));
        }
    }
    
    
    /**
     *	Reads a data item of type char.
     *
     *	@return rtn		A char.
     */
    public char readChar() throws InterceptByteArrayInputStreamException
    {
    	char rtn = (char)read();
        return (rtn);
        
    }//function.
    
    
    /**
     *	Reads a data item of type char16.
     *
     *	@return rtn		A char16.
     */
    public char readChar16() throws InterceptByteArrayInputStreamException
    {    	    	
        byte[] char16Data = new byte[2];
        
        if( read(char16Data,0,char16Data.length)  == (-1))
        {
            throw new InterceptByteArrayInputStreamException("\n"+MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }//if.
        
        char rtn = (char)Utilities.unpackShort(char16Data, (short)0);
        
        return (rtn);
        
    }//function.
    
    
    /**
     *	Reads a data item of type boolean.
     *
     *	@return rtn		A boolean.
     */
    public boolean readBoolean() throws InterceptByteArrayInputStreamException
    {
    	boolean rtn = false;
    	
    	byte b = (byte)read();
    	
    	if(((byte)b) == ((byte)1))
    	{
    		rtn = true;
    	}
    	else
    	{
    		rtn = false;
    		
    	}//if/else.
    	
        return (rtn);
        
    }//function.
    
    
    /** Reads a data item of type string. The string is represented in the byte array
     *  as a zero terminated ISO 8859-1 sequence.
     */

    public String readString() throws InterceptByteArrayInputStreamException
    {        
        StringBuffer buffer = new StringBuffer("");
        byte b;
        while( (b = (byte)read()) != (byte)0 )
        {
            if(b == (-1))
            {
                throw new InterceptByteArrayInputStreamException("\n"+MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
            }
            buffer.append((char)b);
        }            

        return buffer.toString();        
    }

    /** Reads a data item of type opaque, which is represented as a string. The string
     *  is represented in the byte array as a zero terminated ISO 8859-1 sequence.
     */

    public String readOpaque() throws InterceptByteArrayInputStreamException
    {
        StringBuffer buffer = new StringBuffer("");
        byte b;
        while( (b = (byte)read()) != (byte)0 )
        {
            if(b == (-1))
            {
                throw new InterceptByteArrayInputStreamException("\n"+MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
            }
            buffer.append((char)b);
        }            

        return buffer.toString();        
    }
        
    /** Reads a data item of type long. Utilities is used to byte reorder.
     */

    public long readLong() throws InterceptByteArrayInputStreamException
    {
        byte[] longData = new byte[8];
        if(read(longData,0,longData.length)  == (-1))
        {
            throw new InterceptByteArrayInputStreamException("\n"+MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }
       
        return Utilities.unpackLong(longData, (short)0); 
    }
    
    /** Reads a data item of type int. Utilities is used to byte reorder.
     */

    public int readInt() throws InterceptByteArrayInputStreamException
    {
        byte[] intData = new byte[4];                
        if(read(intData,0,intData.length)  == (-1))
        {
            throw new InterceptByteArrayInputStreamException("\n"+MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }

        return Utilities.unpackInt(intData, (short)0); 
    }

    /** Reads a data item of type short. Utilities is used to byte reorder.
     */

    public short readShort() throws InterceptByteArrayInputStreamException
    {
        byte[] shortData = new byte[2];
        if( read(shortData,0,shortData.length)  == (-1))
        {
            throw new InterceptByteArrayInputStreamException("\n"+MediatorStrings.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }
        return Utilities.unpackShort(shortData, (short)0);
    }

    public int readByte() throws InterceptByteArrayInputStreamException
    {
        return read();
    }

    /** Reads the rest of the data as a byte array.
     */

    public byte[] readData() throws InterceptByteArrayInputStreamException
    {
        int bytesRead = 0;
        int byteCount = 0;
        
        byte[] oldBytes = null;
        
        do 
        {
            byte[] newBytes = new byte[byteCount + this.available()];
            for(int i=0; i< byteCount; i++)
            {
                newBytes[i] = oldBytes[i];
            }
            
            bytesRead = this.read(newBytes, byteCount, newBytes.length - byteCount);
            byteCount += bytesRead;
            oldBytes = newBytes;
                        
        } while (bytesRead != (-1));
       
        return oldBytes;    
    }
   
}
