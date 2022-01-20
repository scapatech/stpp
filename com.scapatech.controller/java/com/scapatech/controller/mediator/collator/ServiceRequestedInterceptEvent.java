package com.scapatech.controller.mediator.collator;

 

/** The ServceRequestedInterceptEvent is the kind of intercept event which signals that
 *  a service request was detected by the interceptor across the interface between the consumer
 *  and the provider, somewhere out there in the wilds.
 *  <P>
 *  The packed byte array representation of this event contains superclass(es) data items followed
 *  by a data item of type string which is the name of the service (aka procedure, aka method) followed
 *  byte a packed byte array which contains the values of input arguments (hey, recursion ;-).
 */
 
public class ServiceRequestedInterceptEvent extends ServiceInterceptEvent
{    
	private static final long serialVersionUID = 6481581185331060394L;

	protected String method;
    protected String description;
    protected byte[] requestArguments;
    
    /** Constructs a ServiceRequestedInterceptEvent.
     *  @param source the object which is the source of the event
     *  @param data  the event data
     */
    
    public ServiceRequestedInterceptEvent(Object source, byte[] data)
    {
        super(source, data);        
    }

    /** This method is used when writing to the packed byte array representation of a
     *  ServiceRequestedInterceptEvent. It asks the superclass to write data then
     *  writes the service name followed by arguments byte array to the byte array.
     *  Question here is how the service name and arguments byte array is set
     *  before writing to the byte array, since there are not set methods.
     */
    
    public void toByteArray()
    {
        super.toByteArray();
        interceptByteArrayOutputStream.writeString(method);
        interceptByteArrayOutputStream.writeString(description);
        interceptByteArrayOutputStream.write(requestArguments,0,requestArguments.length); 
    }
    
    /** This method is used when reading from  the packed byte array representation of
     *  an ServiceRequestedInterceptEvent. It asks the superclasss to read data then reads
     *  the service name followed by the argument value byte array. The service name
     *  and request arguments can later be retrieved by calling getMethod and
     *  getRequestArguments respectively.
     */
    
    public void fromByteArray() throws ServiceRequestedInterceptEventException
    {
        try
        {
            super.fromByteArray();   
            method = interceptByteArrayInputStream.readString();
            description = interceptByteArrayInputStream.readString();
        }

        catch(ServiceInterceptEventException e)
        {
            throw new ServiceRequestedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }
        
        catch(InterceptByteArrayInputStreamException e)
        {
            throw new ServiceRequestedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }

        try
        {
            requestArguments = interceptByteArrayInputStream.readData();                
        }
        catch(InterceptByteArrayInputStreamException e)
        {
            throw new ServiceRequestedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }
    }
    
    /** Returns a byte array containing the values of the in arguments to 
     *  the method, or procedure, which is considered to have been invoked.
     *  The byte array contains the in[out] values of the procedure as are
     *  notated in the application document and appear in document order.
     *  Should be called after fromByteArray when reading.
     */
    
    public byte[] getRequestArguments()
    {
        return requestArguments;        
    }

    /** Returns the name of the requested service, i.e. the name of the method
     *  or procedure which is considered to have been invoked.
     *  Should be called after fromByteArray when reading.
     */
    
    public String getMethod()
    {
        return method;
    }
    
    public String getDescription()
    {
    	return description;
    }
}
