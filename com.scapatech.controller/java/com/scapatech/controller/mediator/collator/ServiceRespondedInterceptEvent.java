package com.scapatech.controller.mediator.collator;

 

/** The ServceRespondedInterceptEvent is the kind of intercept event which signals that
 *  a service respond was detected by the interceptor across the interface between the consumer
 *  and the provider, somewhere out there in the wilds.
 *  <P>
 *  The packed byte array representation of this event contains superclass(es) data items followed
 *  by a data item of type int which is the status of the service (aka procedure, aka method) followed
 *  byte a packed byte array which contains the values of output arguments (hey, recursion ;-).
 */
 
public class ServiceRespondedInterceptEvent extends ServiceInterceptEvent
{    
	private static final long serialVersionUID = -1053121367997865726L;

	protected int status;
    protected byte[] responseArguments;
    
    /** Constructs a ServiceRespondedInterceptEvent.
     *  @param source the object which is the source of the event
     *  @param data  the event data
     */
    
    public ServiceRespondedInterceptEvent(Object source, byte[] data)
    {
        super(source, data);        
    }    

    /** This method is used when writing to the packed byte array representation of a
     *  ServiceRespondedInterceptEvent. It asks the superclass to write data then
     *  writes the service status followed by arguments byte array to the byte array.
     *  Question here is how the service status and arguments byte array is set
     *  before writing to the byte array, since there are not set methods.
     */
    
    public void toByteArray()
    {
        super.toByteArray();
        interceptByteArrayOutputStream.writeInt(status);
        interceptByteArrayOutputStream.write(responseArguments,0,responseArguments.length);        
    }
    
    /** This method is used when reading from  the packed byte array representation of
     *  an ServiceRespondedInterceptEvent. It asks the superclasss to read data then reads
     *  the service status followed by the argument value byte array. The service status
     *  and request arguments can later be retrieved by calling getMethod and
     *  getRequestArguments respectively.
     */
    
    public void fromByteArray() throws ServiceRespondedInterceptEventException
    {        
        try
        {
            super.fromByteArray();
            status = interceptByteArrayInputStream.readInt();
            responseArguments = interceptByteArrayInputStream.readData();        
        }
    
        catch(ServiceInterceptEventException e)
        {
            throw new ServiceRespondedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }
        
        catch(InterceptByteArrayInputStreamException e)
        {
            throw new ServiceRespondedInterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }

    }

    /** Returns the return value of the procedure which is considered to have
     *  been invoked. The procedures are described in the application document
     *  and these procedures all return int which indicates success or failure
     *  of the procedure. The value zero is taken by convention to mean success
     *  and all other values are taken by convention to mean failure. The value
     *  may or may not have meaning beyond these conventions; this is a property
     *  of the application.
     *  Should be called after fromByteArray when reading.
     */
    
    public int getStatus()
    {
        return status;        
    }

    /** Returns a byte array containing the values of the out arguments to 
     *  the method, or procedure, which is considered to have been invoked.
     *  The byte array contains the [in]out values of the procedure as are
     *  notated in the application document and appear in document order.
     *  Should be called after fromByteArray when reading.
     */
    
    public byte[] getResponseArguments()
    {
        return responseArguments;        
    }
}
