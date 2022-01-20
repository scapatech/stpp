package com.scapatech.controller.mediator.collator;

import java.util.Vector;

import com.scapatech.controller.mediator.MediatorStrings;

/** The class EventBuilder is intended to be used by java implementations of interceptors; these are spies which are
 *  not too far out in the wilds! The class contains methods which manufacture different kinds of intercept events.
 *  The manufactured intercept events may be sent to the collator through a concrete subclass of (the notional class)
 *  CollatorConnection. 
 *  <P>
 *  <STRONG>This class is work in progress</STRONG>
 */

public class EventBuilder
{
    private int newIdent;

    /** Constructs a new EventBuilder. The identifier sequence counter newIdent is initialised to zero.
     */
    
    public EventBuilder()
    {
        newIdent = 0;
    }

    /** Serialies a vector or data items. The serialisation is performed by writing the data items in
     *  sequence into an InterceptByteArrayOutputStream; see the documentation for that class for details
     *  of the packed representations of data types. The data item vector elements can be of any type which
     *  is defined in the application connector description language, however note that the opaque type is
     *  assumed to have been pre-converted to a string.
     *  @param o the stream to which data items are written
     *  @param data the vector of data items to be written to the stream
     */
    
    public void serialiseVector(InterceptByteArrayOutputStream o, Vector<?> data) throws EventBuilderException
    {
        for(int i=0; i<data.size(); i++)
        {
            Object obj = data.elementAt(i);
            
            if(obj instanceof String)
            {
                o.writeString((String)obj);
            }
            else if(obj instanceof Integer)
            {
                o.writeInt(((Integer)obj).intValue());
            }
            else if(obj instanceof Long)
            {
                o.writeLong(((Long)obj).longValue());
            }
            else if(obj instanceof Double)
            {
                o.writeDouble(((Double)obj).doubleValue());
            }
            else if(obj instanceof Float)
            {
                o.writeFloat(((Float)obj).floatValue());
            }
            else if(obj instanceof Byte)
            {
                o.writeByte(((Byte)obj).byteValue());
            }
            else if(obj instanceof Short)
            {
                o.writeShort(((Short)obj).shortValue());
            }
            else
            {
                throw new EventBuilderException(MediatorStrings.getString("EVENT_BUILDER_EXCP_UNRECG_TYPE"));
            }                        
        }        
    }

    /** Manufactures a ServiceRequestedInterceptEvent. The manufactured event is timestamped with the
     *  current system time in milliseconds. The service identifier is taken from the identifier sequence
     *  counter, which is post-incremented. The service name (aka procedure, aka method) and in arguments
     *  values are given as arguments. The manufactured event may be sent to the collator through a concrete
     *  subclass of (the notional class) CollatorConnection.
     *  @param method the procedure name
     *  @param data a vector containing the in argument values
     */
    
    public synchronized ServiceRequestedInterceptEvent buildRequest(String method, String description, Vector<?> data) throws EventBuilderException
    {
        InterceptByteArrayOutputStream o = new InterceptByteArrayOutputStream();
        o.writeLong(System.currentTimeMillis());
        o.writeInt(newIdent++);
        o.writeString(method);
        o.writeString(description);
        serialiseVector(o, data);
        ServiceRequestedInterceptEvent request = new ServiceRequestedInterceptEvent(this, o.toByteArray());
        try
        {
            request.fromByteArray();
        }
        catch(ServiceRequestedInterceptEventException e)
        {
            throw new EventBuilderException(e.getClass().getName() + " " + e.getMessage());
        }
        return request;
    }
    
    /** Manufactures a ServiceRespondedInterceptEvent. The manufactured event is timestamped with the
     *  current system time in milliseconds. The service identifier, service status and out arguments
     *  values are given as arguments. The manufactured event may be sent to the collator through a concrete
     *  subclass of (the notional class) CollatorConnection. Question here is how the client of this class can
     *  make sure that they are tieing together the service resuested and responded events with the right identifiers
     *  since the requested factory doesnt return the service identifier.
     *  @param ident the service identifier from the matched ServiceRequestedInterceptEvent
     *  @param status the service status
     *  @param data a vector containing the in argument values
     */
    
    public ServiceRespondedInterceptEvent buildResponse(int ident, int status, Vector<?> data) throws EventBuilderException
    {
        InterceptByteArrayOutputStream o = new InterceptByteArrayOutputStream();
        o.writeLong(System.currentTimeMillis());
        o.writeInt(ident);
        o.writeInt(status);
        serialiseVector(o, data);
        ServiceRespondedInterceptEvent response = new ServiceRespondedInterceptEvent(this, o.toByteArray());
        try
        {
            response.fromByteArray();
        }
        catch(ServiceRespondedInterceptEventException e)
        {
            throw new EventBuilderException(e.getClass().getName() + " " + e.getMessage());
        }
        
        return response;
    }
}    
