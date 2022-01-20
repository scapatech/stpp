package com.scapatech.controller.mediator.collator;

 
/** InterceptEvent is the general class of interceptor events. This class
 *  is extended by more specific interceptor events.
 * <P>
 * Intercept events contain data which sometimes exists as a packed byte array. The
 * first data item in every kind of intercept event is a long which contains the timestamp
 * of the event as measured at the interceptor.
 * <P>
 * The packed byte array is read and written using the InterceptByteArrayInputStream
 * and InterceptByteArrayOutputStream classes. See these classes for the representations
 * of packed data types within the byte array.
 */

public class InterceptEvent extends java.util.EventObject
{
	private static final long serialVersionUID = 2116080799652477176L;

	protected InterceptByteArrayOutputStream interceptByteArrayOutputStream;
    protected InterceptByteArrayInputStream interceptByteArrayInputStream;

    protected long timeStamp;
    protected int processID;
    protected String ethernetAddress;
    
    /** Constructs an intercept event.
     * @param source the (connector) object which is the source of the event
     * @param data the data associated with the event
     */

    public InterceptEvent(Object source, byte[] data)
    {
        super(source);
        interceptByteArrayInputStream = new InterceptByteArrayInputStream(data);        
    }

    /** The toByteArray method is used when writing an InterceptEvent or subclass
     *  thereof. It writes the timeStamp into the byte array. Question here is
     *  how the timestamp is set before being written to the byte array, since
     *  there is no setTimeStamp method.
     */

    public void toByteArray()
    {
        interceptByteArrayOutputStream = new InterceptByteArrayOutputStream();
        interceptByteArrayOutputStream.writeString(ethernetAddress);
        interceptByteArrayOutputStream.writeInt(processID);
        interceptByteArrayOutputStream.writeLong(timeStamp);
    }

    /** The fromByteArray is used when reading an InterceptEvent or subclass thereof.
     *  It reads the timestamp from the byte array, and the timestamp can later be
     *  retrieved with the getTimeStamp method.
     */

    public void fromByteArray() throws InterceptEventException
    {
        try
        {
            ethernetAddress = interceptByteArrayInputStream.readString();
            processID = interceptByteArrayInputStream.readInt();
            timeStamp = interceptByteArrayInputStream.readLong();        
        }
        catch(InterceptByteArrayInputStreamException e)
        {
            throw new InterceptEventException(e.getClass().getName() + " " + e.getMessage());
        }
    }

    /** This method is used when writing an InterceptEvent or subclass thereof.
     *  It fetches the byte array which underlies the byte array output stream,
     *  so it should be called after toByteArray.
     */

    public byte[] getOutputByteArray()
    {
        return interceptByteArrayOutputStream.toByteArray();
    }

    /** Returns the event timestamp. Should be called after formByteArray when
     *  reading an intercept event or subclass thereof.
     */

    public long getTimeStamp()
    {
        return timeStamp;
    } 
    
    public int getProcessID()
    {
        return processID;
    } 
    
    public String getEthernetAddress()
    {
        return ethernetAddress;
    }    
}
