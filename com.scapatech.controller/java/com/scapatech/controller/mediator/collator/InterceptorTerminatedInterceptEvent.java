package com.scapatech.controller.mediator.collator;


/** The InterceptorTerminatedInterceptEvent is used to indicate that the interceptor has terminated.
 *  Such termination may well be premature form the point of view of the connector and collator, for
 *  example when the interceptor encounters a non-continuable condition.
 *  <P>
 *  The packed byte array representation of this event contains superclass(es) data items followed
 *  by a data item of type string which is the message associated with the interceptor terminated
 *  event.
 */
 
public class InterceptorTerminatedInterceptEvent extends InterceptEvent
{
	private static final long serialVersionUID = 5554155194660964042L;

	protected String message;

    /** Constructs an InterceptorTerminatedInterceptEvent.
     *  @param source the object which is the source of the event
     *  @param data  the event data
     */
    
    public InterceptorTerminatedInterceptEvent(Object source, byte[] data)
    {
        super(source, data);
    }

    /** This method is used when writing to the packed byte array representation of an
     *  InterceptorTerminatedInterceptEvent. It asks the superclass to write data then
     *  writes the message to the byte array. Question here is how the message is set
     *  before writing to the byte array, since there is no setMessage method.
     */
    
    public void toByteArray()
    {
        super.toByteArray();
        interceptByteArrayOutputStream.writeString(message); 
    }
    
    /** This method is used when reading from the packed byte array representation of
     *  an InterceptorTerminatedInterceptEvent. It asks the superclasss to read data then reads
     *  the message, which can later be retireved with getMessage.
     */
    
    public void fromByteArray() throws InterceptorTerminatedInterceptEventException
    {
        try
        {
            super.fromByteArray();   
            message = interceptByteArrayInputStream.readString();                
        }

        catch(InterceptEventException e)
        {
            throw new InterceptorTerminatedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }
        
        catch(InterceptByteArrayInputStreamException e)
        {
            throw new InterceptorTerminatedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }
    }
 
    /** Returns the message associated with the termination of the interceptor as provided by the interceptor.
     *  Should be called after fromByteArray when reading a packed event.
     */
    
    public String getMessage()
    {
        return message;
    }
}
