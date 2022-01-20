package com.scapatech.collator.http_1_1;

import com.scapatech.controller.mediator.collator.InterceptByteArrayOutputStream;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.Utilities;

public final class HTTPInterceptByteArrayOutputStream extends InterceptByteArrayOutputStream
{
    public HTTPInterceptByteArrayOutputStream()
    {
        super();
    }

    public void writeChar(char c)
    {
        write(((byte)c));        
    }
            
    public void writeChar16(char c)
    {
        byte[] char16Data = new byte[2];
        Utilities.packShort(char16Data,(short)0,((short)c));
        write(char16Data,0,char16Data.length);        
    }
            
    public void writeBoolean(boolean b)
    {
    	if(b)
    	{
        	write(((byte)1));
        }
        else
        {
        	write(((byte)0));        	
        }
    }
            
    public void writeLong(long l)
    {
        byte[] longData = new byte[8];
        Utilities.packLong(longData,(short)0,l);
        write(longData,0,longData.length);
    }

    public void writeInt(int i)
    {
        byte[] intData = new byte[4];
        Utilities.packInt(intData,(short)0,i);
        write(intData,0,intData.length);
    }   

    public void writeShort(short s)
    {
        byte[] shortData = new byte[2];
        Utilities.packShort(shortData,(short)0,s);
        write(shortData,0,shortData.length);
    }        

    public void writeString(String s)
    {        
        for(int i=0; i<s.length(); i++)        
        {
			writeChar16(s.charAt(i));
        }               
        
        writeChar16('X');
		writeChar16('S');
		writeChar16('C');
		writeChar16('A');
		writeChar16('P');
		writeChar16('A');
		writeChar16('X');
    }   

    public void writeByte(byte b)
    {
        write(b);
    }

    public void writeFloat(float f)
    {
        byte[] floatData = new byte[4];
        Utilities.packFloat(floatData,(short)0,f);
        write(floatData,0,floatData.length);
    }
  
    public void writeDouble(double d)
    {
        byte[] doubleData = new byte[8];
        Utilities.packDouble(doubleData,(short)0,d);
        write(doubleData,0,doubleData.length);
    }        

    public void writeOpaque(String s)
    {        
        writeString(s);
    }   
}