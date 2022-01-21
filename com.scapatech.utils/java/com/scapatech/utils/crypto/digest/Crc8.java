package com.scapatech.utils.crypto.digest;


/** Digest8 implements the CRC8 algorithm. Well, not really.
 */
public class Crc8 extends Digest
{
    private byte crc = 0;

    public Crc8()
    {
    }

    /** Reset the crc
     */
    public void reset()
    {
	    crc = 0;
    }

    /** Get the crc
     */
    public byte[] getDigest()
    {
	    byte[] b = new byte[1];

	    b[0] = crc;

	    return b;
    }

    /** Add byte
     */
    public void add(byte b)
    {
	    crc = (byte) (crc ^ b);
    }
}



