package com.scapatech.controller.mediator.collator;


/** The ServiceInterceptEvent is the superclass of all intercept events which pertain to conversations
 *  about services between the consumer and the provider as detected by the interceptor.
 *  <P>
 *  The packed byte array representation of this event contains superclass(es) data items followed
 *  by a data item of type int which is the interceptor unique identifier of the service event pair.
 */
 
public class ServiceInterceptEvent extends InterceptEvent
{
	private static final long serialVersionUID = 5454896121377460641L;

	protected int ident;    

    /** Constructs a ServiceInterceptEvent.
     *  @param source the object which is the source of the event
     *  @param data  the event data
     */
    
    public ServiceInterceptEvent(Object source, byte[] data)
    {
        super(source, data);
    }

    /** This method is used when writing to the packed byte array representation of a
     *  ServiceInterceptEvent. It asks the superclass to write data then
     *  writes the identifier to the byte array. Question here is how the identifier is set
     *  before writing to the byte array, since there is no setident method.
     */
    
    public void toByteArray()
    {
        super.toByteArray();
        interceptByteArrayOutputStream.writeInt(ident);        
    }
    
    /** This method is used when reading from  the packed byte array representation of
     *  an ServiceInterceptEvent. It asks the superclasss to read data then reads
     *  the identifier, which can later be retireved with getIdent.
     */
    
    public void fromByteArray() throws ServiceInterceptEventException
    { 
        try
        {
            super.fromByteArray();
            ident = interceptByteArrayInputStream.readInt();
        }
        
        catch(InterceptEventException e)
        {
            throw new ServiceInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }

        catch(InterceptByteArrayInputStreamException e)
        {
            throw new ServiceInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }

    }
    
   /** Returns the identifier of the service event. The interceptor provides a unique identifier for
    *  each service requested event, and copies the identifier into the service responded event of 
    *  the matched event pair.
    */
    
   public int getIdent()
    {
        return ident;
    }
}
