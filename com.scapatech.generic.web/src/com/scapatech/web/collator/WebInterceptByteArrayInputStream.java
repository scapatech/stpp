package com.scapatech.web.collator;

import com.scapatech.controller.mediator.collator.InterceptByteArrayInputStream;
import com.scapatech.controller.mediator.collator.InterceptByteArrayInputStreamException;
import com.scapatech.utils.Utilities;

public final class WebInterceptByteArrayInputStream extends InterceptByteArrayInputStream
{		
	public WebInterceptByteArrayInputStream(byte[] data)
    {
        super(data);                
    }
	
	public String typeToString(String type) throws InterceptByteArrayInputStreamException
    {				
        if(type.equalsIgnoreCase("opaque"))
        {
            String s = readOpaque();
            return s;
        }
        else if(type.equalsIgnoreCase("string") || type.equalsIgnoreCase("webhost") || type.equalsIgnoreCase("webport") || type.equalsIgnoreCase("webversion"))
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
        else if(type.equalsIgnoreCase("boolean") || type.equalsIgnoreCase("websecure"))
        {
        	boolean b = readBoolean();
        	return (String.valueOf(b));
        }
        else
        {
            throw new InterceptByteArrayInputStreamException(WebCollatorPresentationStrings.get("INTERC_BYTE_ARRAY_INP_STR_EXCP_UNRECG_TYPE"));
        }
    }
            
    public char readChar() throws InterceptByteArrayInputStreamException
    {
    	char rtn = (char)read();
        return (rtn);        
    }
            
    public char readChar16() throws InterceptByteArrayInputStreamException
    {    	    	
        byte[] char16Data = new byte[2];
        
        if( read(char16Data,0,char16Data.length)  == (-1))
        {
            //throw new InterceptByteArrayInputStreamException("\n"+TestEditorPlugin.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }
        
        char rtn = (char)Utilities.unpackShort(char16Data, (short)0);
        
        return (rtn);        
    }
            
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
    		
    	}
    	
        return (rtn);        
    }
          
    public String readString() throws InterceptByteArrayInputStreamException
    {        
		StringBuffer buffer = new StringBuffer();
		String terminator = "XSCAPAX";
		int terminatorLen = terminator.length();
		int len = 0;
		char c;
		
		for(;;)
        {                     	        	        	        	        	
			buffer.append(c = readChar16());
			
			if (++len >= terminatorLen && c == 'X')
				if (buffer.substring(len - terminatorLen).equals(terminator))
					break;
        }
                            
		return buffer.substring(0, len - terminatorLen);		
    }
    
    public String readOpaque() throws InterceptByteArrayInputStreamException
    {        
        return (readString());
    }        

    public long readLong() throws InterceptByteArrayInputStreamException
    {
        byte[] longData = new byte[8];
        
        if(read(longData,0,longData.length)  == (-1))
        {
            //throw new InterceptByteArrayInputStreamException("\n"+TestEditorPlugin.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }
       
        return Utilities.unpackLong(longData, (short)0); 
    }        

    public int readInt() throws InterceptByteArrayInputStreamException
    {
        byte[] intData = new byte[4];                
        
        if(read(intData,0,intData.length)  == (-1))
        {
            //throw new InterceptByteArrayInputStreamException("\n"+TestEditorPlugin.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }

        return Utilities.unpackInt(intData, (short)0); 
    }
    
    public short readShort() throws InterceptByteArrayInputStreamException
    {
        byte[] shortData = new byte[2];
        
        if( read(shortData,0,shortData.length)  == (-1))
        {
            //throw new InterceptByteArrayInputStreamException("\n"+TestEditorPlugin.getString("INTERC_BYTE_ARRAY_INP_STR_EXCP_NO_DATA"));
        }
        
        return Utilities.unpackShort(shortData, (short)0);
    }

    public int readByte() throws InterceptByteArrayInputStreamException
    {
        return read();
    }    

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
                        
        }while (bytesRead != (-1));
       
        return oldBytes;    
    }
}