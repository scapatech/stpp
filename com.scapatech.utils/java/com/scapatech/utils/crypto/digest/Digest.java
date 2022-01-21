package com.scapatech.utils.crypto.digest;


/** Digest implements a null digest algorith. Real digest classes will extend this class.
 */
public class Digest
{
    public Digest()
    {
    }

    /** Reset the digest. Subclasses must override this method.
     */
    public void reset()
    {
	//
    }

    /** Get the digest. Subclasses must override this method.
     */
    public byte[] getDigest()
    {
	return new byte[0];
    }

    /** Add byte. Subclasses must override this method.
     */
    public void add(byte b)
    {
	    //
    }

    /** Add bytes. Subclasses need not override this method but may wish to
     * for reasons of performance.
     */
    public void add(byte[] data)
    {
	    for (int i = 0; i < data.length; i++)
	    {
	        add(data[i]);
	    }
    }
    
    /** Add string.  Subclasses need not override this method.
     */
    public void add(String str)
    {
	    int len = str.length();
	    char[] data = new char[len];
	    str.getChars( 0, len, data, 0 );

	    for (int i = 0; i < len; i++)
	    {
	        add(data[i]);
	    }
    }

    /** Add char.  Subclasses need not override this method.
     */
    public void add(char c)
    {
	    add((byte)(c >>> 8));
	    add((byte)(c      ));
    }

    /** Add short.  Subclasses need not override this method.
     */
    public void add(short s)
    {
	    add((byte)(s >>> 8));
	    add((byte)(s      ));
    }

    /** Add int.  Subclasses need not override this method.
     */
    public void add(int i)
    {
	    add((byte)(i >>> 24));
	    add((byte)(i >>> 16));
	    add((byte)(i >>>  8));
	    add((byte)(i       ));
    }

    /** Add long.  Subclasses need not override this method.
     */
    public void add(long l)
    {
	    add((byte)(l >>> 56 ));
	    add((byte)(l >>> 48 ));
	    add((byte)(l >>> 40 ));
	    add((byte)(l >>> 32 ));
	    add((byte)(l >>> 24 ));
	    add((byte)(l >>> 16 ));
	    add((byte)(l >>>  8 ));
	    add((byte)(l        ));
    }

    /** Add float.  Subclasses need not override this method.
     */
    public void add(float f)
    {
	    add(Float.floatToIntBits(f));
    }

    /** Add double.  Subclasses need not override this method.
     */
    public void add(double d)
    {
	    add(Double.doubleToLongBits(d));
    }
}



