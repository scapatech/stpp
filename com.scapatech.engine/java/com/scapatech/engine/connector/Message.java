/*
 * @(#)Message.java      30/11/98
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Neil Sanderson and Lyndon. J. Clark.
 *
 */

package com.scapatech.engine.connector;

import com.scapatech.engine.utils.*;

 public class Message extends Object implements Cloneable
 {
    // Message Codes used in ScaPA Engine External Protocol (SEEP)
    public static final int CLASS = 0XF000;

    public static final short CONTROL = 0X0000;
    public static final short REQUEST = 0X1000;
    public static final short RESPOND = 0X2000;
    public static final short NOTIFY  = 0X4000;

    public static final short REQUEST_REFLECT = REQUEST | 0X00;
    public static final short RESPOND_REFLECT = RESPOND | 0X00;

    public static final short REQUEST_EXITS  = REQUEST | 0X01;
    public static final short RESPOND_EXITS  = RESPOND | 0X01;
    public static final short REQUEST_SPAWN  = REQUEST | 0X02;
    public static final short RESPOND_SPAWN  = RESPOND | 0X02;
    public static final short REQUEST_AWAIT  = REQUEST | 0X03;
    public static final short RESPOND_AWAIT  = RESPOND | 0X03;

    public static final short REQUEST_AGENT_EXIT   = REQUEST_EXITS;
    public static final short RESPOND_AGENT_EXIT   = RESPOND_EXITS;
    public static final short REQUEST_AGENT_SPAWN  = REQUEST_SPAWN;
    public static final short RESPOND_AGENT_SPAWN  = RESPOND_SPAWN;
    public static final short REQUEST_AGENT_AWAIT  = REQUEST_AWAIT;
    public static final short RESPOND_AGENT_AWAIT  = RESPOND_AWAIT;

    public static final short REQUEST_AGENT_ATTACH = REQUEST | 0X04;
    public static final short RESPOND_AGENT_ATTACH = RESPOND | 0X04;
    public static final short REQUEST_AGENT_DETACH = REQUEST | 0X05;
    public static final short RESPOND_AGENT_DETACH = RESPOND | 0X05;

    public static final short REQUEST_VARIABLE_CREATE = REQUEST | 0X06;
    public static final short RESPOND_VARIABLE_CREATE = RESPOND | 0X06;
    public static final short REQUEST_VARIABLE_ATTACH = REQUEST | 0X07;
    public static final short RESPOND_VARIABLE_ATTACH = RESPOND | 0X07;
    public static final short REQUEST_VARIABLE_DELETE = REQUEST | 0X08;
    public static final short RESPOND_VARIABLE_DELETE = RESPOND | 0X08;
    public static final short REQUEST_VARIABLE_DETACH = REQUEST | 0X09;
    public static final short RESPOND_VARIABLE_DETACH = RESPOND | 0X09;
    public static final short REQUEST_VARIABLE_FETCH  = REQUEST | 0X0A;
    public static final short RESPOND_VARIABLE_FETCH  = RESPOND | 0X0A;
    public static final short REQUEST_VARIABLE_STORE  = REQUEST | 0X0B;
    public static final short RESPOND_VARIABLE_STORE  = RESPOND | 0X0B;

    public static final short REQUEST_SEMAPHORE_CREATE = REQUEST | 0X0C;
    public static final short RESPOND_SEMAPHORE_CREATE = RESPOND | 0X0C;
    public static final short REQUEST_SEMAPHORE_ATTACH = REQUEST | 0X0D;
    public static final short RESPOND_SEMAPHORE_ATTACH = RESPOND | 0X0D;
    public static final short REQUEST_SEMAPHORE_DELETE = REQUEST | 0X0E;
    public static final short RESPOND_SEMAPHORE_DELETE = RESPOND | 0X0E;
    public static final short REQUEST_SEMAPHORE_DETACH = REQUEST | 0X0F;
    public static final short RESPOND_SEMAPHORE_DETACH = RESPOND | 0X0F;
    public static final short REQUEST_SEMAPHORE_SIGNAL = REQUEST | 0X10;
    public static final short RESPOND_SEMAPHORE_SIGNAL = RESPOND | 0X10;
    public static final short REQUEST_SEMAPHORE_WAIT   = REQUEST | 0X11;
    public static final short RESPOND_SEMAPHORE_WAIT   = RESPOND | 0X11;

    public static final short REQUEST_SPAWN_ATTACH = REQUEST | 0X12;
    public static final short RESPOND_SPAWN_ATTACH = RESPOND | 0X12;
    public static final short REQUEST_SPAWN_DETACH = REQUEST | 0X13;
    public static final short RESPOND_SPAWN_DETACH = RESPOND | 0X13;

    public static final short REQUEST_PROGRAM_START    = REQUEST | 0X14;
    public static final short RESPOND_PROGRAM_START    = RESPOND | 0X14;
    public static final short REQUEST_PROGRAM_ABORT    = REQUEST | 0X15;
    public static final short RESPOND_PROGRAM_ABORT    = RESPOND | 0X15;
    public static final short REQUEST_PROGRAM_SUSPEND  = REQUEST | 0X16;
    public static final short RESPOND_PROGRAM_SUSPEND  = RESPOND | 0X16;
    public static final short REQUEST_PROGRAM_CONTINUE = REQUEST | 0X17;
    public static final short RESPOND_PROGRAM_CONTINUE = RESPOND | 0X17;
    public static final short REQUEST_PROGRAM_EXITS    = REQUEST | 0X18;
    public static final short RESPOND_PROGRAM_EXITS    = RESPOND | 0X18;

    public static final short REQUEST_TRACE            = REQUEST | 0X19;
    public static final short RESPOND_TRACE            = RESPOND | 0X19;

    public static final short CONTROL_FAILED           = CONTROL | 0X00;
    public static final short CONTROL_FINISH           = CONTROL | 0X01;
    public static final short CONTROL_VARIABLE_CREATE  = CONTROL | 0X02;
    public static final short CONTROL_VARIABLE_UPDATE  = CONTROL | 0X03;
    public static final short CONTROL_VARIABLE_DELETE  = CONTROL | 0X04;

    public static final short NOTIFY_SPAWN_CREATE      = NOTIFY |  0X00;
    public static final short NOTIFY_SPAWN_DELETE      = NOTIFY |  0X01;
    public static final short NOTIFY_AGENT_START       = NOTIFY |  0X02;
    public static final short NOTIFY_AGENT_EXITS       = NOTIFY |  0X03;
    public static final short NOTIFY_VARIABLE_CREATE   = NOTIFY |  0X04;
    public static final short NOTIFY_VARIABLE_DELETE   = NOTIFY |  0X05;
    public static final short NOTIFY_VARIABLE_UPDATE   = NOTIFY |  0X06;
    public static final short NOTIFY_SEMAPHORE_CREATE  = NOTIFY |  0X07;
    public static final short NOTIFY_SEMAPHORE_DELETE  = NOTIFY |  0X08;
    public static final short NOTIFY_SEMAPHORE_UPDATE  = NOTIFY |  0X09;
    public static final short NOTIFY_USERDEFINED       = NOTIFY |  0X10;
    public static final short NOTIFY_USERMESSAGE       = NOTIFY |  0X11;

    public static final short SIZE_LIMIT = 4 * 1024;
    public static final short HEAD_LIMIT = 4 * 2;
    public static final short BODY_LIMIT = 4 * 4;
    public static final short TAIL_LIMIT = SIZE_LIMIT - (HEAD_LIMIT + BODY_LIMIT);
    public static final short BYTE_MINIM = HEAD_LIMIT + BODY_LIMIT;
    public static final short BYTE_MAXIM = HEAD_LIMIT + BODY_LIMIT + TAIL_LIMIT;

    public static final short HEAD_LENGTH = HEAD_LIMIT;
    public static final short BODY_LENGTH = BODY_LIMIT;
    public static final short HEAD_BODY_LENGTH = HEAD_LENGTH + BODY_LENGTH;
    public static final short TAIL_LENGTH = TAIL_LIMIT;

    public static final int RESPONSE_SUCCESS = 0;

    public final static int USERFACE_IDENTIFIER = 0XFFFFFFFF;
    
    public final static int LENGTH_OFFSET = 0;
    public final static int TYPE_OFFSET = 2;
    public final static int IDENT_OFFSET = 4;
    
    // Header
    public short length = 0;

    // HeadBody
    public byte [] headBody = new byte[HEAD_BODY_LENGTH];
    
    // Tail
    public byte [] tail = new byte[TAIL_LENGTH];


    // Aggregation hack ...
    
    private static final int AGGR_LIM = 0XFFFF;
    private static int aggr_nob = 0;
    private static int aggr_pos;
    private static byte [] aggr_buf = new byte[AGGR_LIM];

    /**
     * Constructor
     */
    public Message()
    {
        setHeadInt(IDENT_OFFSET, USERFACE_IDENTIFIER);
        setBodyInt(0, USERFACE_IDENTIFIER);
    }
    
    /**
     * Receives data which forms the message
     * @param channel the channel from which to receive
     */
    public void recv(Channel channel) throws java.io.IOException
    {
        if (aggr_nob == 0)
        {
            channel.recv(headBody, HEAD_BODY_LENGTH);
                
            if (getHeadShort(TYPE_OFFSET) != (short)(0XFFFF))
            {
                length = (short)(getHeadShort(LENGTH_OFFSET) - HEAD_BODY_LENGTH);

                if (length > 0)
                {
                    channel.recv(tail, (int)length);
                }
            }
            else
            {
                aggr_nob = (int) getHeadShort(LENGTH_OFFSET);
                aggr_nob = aggr_nob & 0XFFFF;
                
                System.arraycopy(headBody, HEAD_LENGTH, aggr_buf, 0, BODY_LENGTH);
                
                if (aggr_nob > BODY_LENGTH)
                {
                    channel.recv(aggr_buf, BODY_LENGTH, aggr_nob - BODY_LENGTH);
                }

                aggr_pos = 0;
            }
        }        
        
        if (aggr_nob != 0)
        {
            System.arraycopy(aggr_buf, aggr_pos, headBody, 0, HEAD_BODY_LENGTH);

            length = (short)(getHeadShort(LENGTH_OFFSET) - HEAD_BODY_LENGTH);

            if (length > 0)
            {
                System.arraycopy(aggr_buf, aggr_pos + HEAD_BODY_LENGTH, tail, 0, (int)(length));
            }
            
            aggr_pos = aggr_pos + HEAD_BODY_LENGTH + (int)(length);
            
            if (! (aggr_pos < aggr_nob))
            {
                aggr_nob = 0;
            }
        }
        
    }  
    
    /** Send the message out over a channel
     * @param channel the channel over which to send the message
     */
    public void send(Channel channel) throws java.io.IOException
    {   
        setHeadShort(LENGTH_OFFSET, (short)(length + HEAD_BODY_LENGTH));

        channel.send(headBody, HEAD_BODY_LENGTH);
        
        if (length > 0)
        {
            channel.send(tail, (int)length);
        }
    }
    
    public void copy(Message message)
    {
        length = message.length;

        for (int i=0; i<headBody.length; i++)
        	headBody[i] = message.headBody[i];
        
        for (int i=0; i<tail.length; i++)
        	tail[i] = message.tail[i];
    }
    
    /**
     * Set the message type
     * @param type the type of the message
     */
    public void setType(short type)
    {
        setHeadShort(TYPE_OFFSET, type);
    }
    
    /**
     * Get the type of the message
     * @return the message type
     */
    public short getType()
    {
        return getHeadShort(TYPE_OFFSET);
    }
    
    /**
     * Set component of the message head as an short
     * @param offset the offset within the message head
     * @param value the short value of the head component
     */
    public void setHeadShort(int offset, short value)
    {
        BytePacker.packShort(headBody, offset, value);
    }
    
    /**
     * Get component of the message head as a short
     * @param offset the offset within the message head
     * @return the short value of the head component
     */
    public short getHeadShort(int offset)
    {
        return BytePacker.unpackShort(headBody, offset);
    }

    /**
     * Set component of the message head as an integer
     * @param offset the offset within the message head
     * @param value the integer value of the head component
     */
    public void setHeadInt(int offset, int value)
    {
        BytePacker.packInt(headBody, offset, value);
    }

    /**
     * Get component of the message head as an integer
     * @param offset the offset within the message head
     * @return the integer value of the head component
     */
    public int getHeadInt(int offset)
    {
        return BytePacker.unpackInt(headBody, offset);
    }

    /**
     * Set component of the message body as an integer
     * @param offset the offset within the message body
     * @param value the integer value of the body component
     */
    public void setBodyInt(int offset, int value)
    {
        BytePacker.packInt(headBody, HEAD_LENGTH + offset, value);
    }
    
    /**
     * Get component of the message body as an integer
     * @param offset the offset within the message body
     * @return the integer value of message body component
     */
    public int getBodyInt(int offset)
    {
        return BytePacker.unpackInt(headBody, HEAD_LENGTH + offset);
    }
    
    /**
     * Set component of the message body as a long integer
     * @param offset the offset within the message body
     * @param value the integer value of the body component
     */
    public void setBodyInt(int offset, long value)
    {
        BytePacker.packLong(headBody, HEAD_LENGTH + offset, value);
    }
 
    /**
     * Get component of the message body as a long integer
     * @param offset the offset within the message body
     * @return the integer value of message body component
     */
    public long getBodyLong(int offset)
    {
        return BytePacker.unpackLong(headBody, HEAD_LENGTH + offset);
    }
    
    /*
     * Set component of the message tail as a byte
     * @param offset the offset within the message tail
     * @param value the byte value for the message tail component
     */
    public void setTailByte(int offset, byte value)
    {
        length = (short)(offset + 1);
        BytePacker.packByte(tail, offset, value);      
    }
    
    /*
     * Set component of the message tail as a short
     * @param offset the offset within the message tail
     * @param value the short value for the message tail component
     */
    public void setTailShort(int offset, short value)
    {
        length = (short)(offset + 2);
        BytePacker.packShort(tail, offset, value);      
    }
    
    /*
     * Set component of the message tail as an integer
     * @param offset the offset within the message tail
     * @param value the integer value for the message tail component
     */
    public void setTailInt(int offset, int value)
    {
        length = (short)(offset + 4);
        BytePacker.packInt(tail, offset, value);      
    }
    
    /*
     * Set component of the message tail as a long
     * @param offset the offset within the message tail
     * @param value the long value for the message tail component
     */
    public void setTailLong(int offset, long value)
    {
        length = (short)(offset + 8);
        BytePacker.packLong(tail, offset, value);      
    }
    
    /*
     * Set component of the message tail as a float
     * @param offset the offset within the message tail
     * @param value the float value for the message tail component
     */
    public void setTailFloat(int offset, float value)
    {
        length = (short)(offset + 4);
        BytePacker.packFloat(tail, offset, value);      
    }
    
    /*
     * Set component of the message tail as a double
     * @param offset the offset within the message tail
     * @param value the double value for the message tail component
     */
    public void setTailDouble(int offset, double value)
    {
        length = (short)(offset + 8);
        BytePacker.packDouble(tail, offset, value);      
    }
    
    /*
     * Set component of the message tail as a string
     * @param offset the offset within the message tail
     * @param value the string value for the message tail component
     */
    public void setTailString(int offset, String value)
    {
        length = (short)(offset + value.length() + 1);
        BytePacker.packString(tail, offset, value);      
    }
    
    
    /*
     * Get component of the message tail as a byte
     * @param offset the offset within the message tail
     * @return the byte value of the message tail component
     */
    public byte getTailByte(int offset)
    {
        return BytePacker.unpackByte(tail, offset);
    }

    /*
     * Get component of the message tail as a short
     * @param offset the offset within the message tail
     * @return the short value of the message tail component
     */
    public short getTailShort(int offset)
    {
        return BytePacker.unpackShort(tail, offset);
    }
    
    /*
     * Get component of the message tail as an integer
     * @param offset the offset within the message tail
     * @return the integer value of the message tail component
     */
    public int getTailInt(int offset)
    {
        return BytePacker.unpackInt(tail, offset);
    }
    
    /*
     * Get component of the message tail as a long
     * @param offset the offset within the message tail
     * @return the long value of the message tail component
     */
    public long getTailLong(int offset)
    {
        return BytePacker.unpackLong(tail, offset);
    }
    
    /*
     * Get component of the message tail as a float
     * @param offset the offset within the message tail
     * @return the float value of the message tail component
     */
    public float getTailFloat(int offset)
    {
        return BytePacker.unpackFloat(tail, offset);
    }
    
    /*
     * Get component of the message tail as a double
     * @param offset the offset within the message tail
     * @return the double value of the message tail component
     */
    public double getTailDouble(int offset)
    {
        return BytePacker.unpackDouble(tail, offset);
    }
    
    /*
     * Get component of the message tail as a string
     * @param offset the offset within the message tail
     * @return the string value of the message tail component
     */
    public String getTailString(int offset)
    {
        return BytePacker.unpackString(tail, offset);
    }
    
    public String describe()
    {
    	return "Header(Len:" + getHeadShort((short)0) + ", Type:" + getHeadShort((short)2) + ", ID:" + getHeadInt((short)4) + ") - Body(" + getBodyInt((short)0) + ", " + getBodyInt((short)4) + ", " + getBodyInt((short)8) + ", " + getBodyInt((short)12) + ")";
    }
}
