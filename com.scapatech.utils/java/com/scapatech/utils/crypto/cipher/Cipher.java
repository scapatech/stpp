package com.scapatech.utils.crypto.cipher;


/** Cipher is an null eight byte block cipher. In other words it does no encryption. Real
 * eight byte block cipher encryption classes will extend this class.
 */
public class Cipher
{
    public Cipher()
    {
	//
    }

    /** Sets the encryption key from a byte array.
     * In this class the key is not used and subclasses are expected to override this method.
     */
    public void reset(byte[] key)
    {
        //
    }

    /** Sets the encryption key from a string. Subclasses are not expected
     * to override this method. The method so to speak digests the string into a key of
     * size keysz and then calls setKey. Background assumption is that the characters
     * of the string are ISO character set so msb is discarded. Subclasses are not expected
     * to override this method.
     */
    public void reset(String str)
    {
	    byte[] key = new byte[str.length()];

        for (int i = 0; i < key.length; i++)
	    {
                key[i] = 0;
	    }

        for (int i = 0; i < str.length(); i++)
	    {
                key[i] = (byte) (((str.charAt(i) >>> 8) & 0XFF) | (str.charAt(i) & 0XFF));
	    }

	    reset(key);
    }

    /** Encrypt an eight byte block.
     * In this class there is no encryption and subclasses are expected to override this method.
     */
    public void encrypt( byte[] clear, byte[] cipher)
    {
	    bcopy(clear, cipher);
    }

    /** Decrypt an eight byte block.
     * In this class there is no decryption and subclasses are expected to override this method.
     */
    public void decrypt( byte[] cipher, byte[] clear)
    {
	    bcopy(cipher, clear);
    }

    /* Fill a block with zero bytes
     */
    public void bzero(byte[] block)
    {
	    for (int i = 0; i < 8; i++)
	    {
	        block[i] = 0;
	    }
    }

    /* Fill a block with random bytes
     */
    public void brand(byte[] block)
    {
	    for (int i = 0; i < 8; i++)
	    {
	        block[i] = (byte) (Math.random() * 256);
	    }
    }

    /** Copy one block to another
     */
    public void bcopy(byte[] src, byte[] dst)
    {
	    for (int i = 0; i < 8; i++)
	    {
	        dst[i] = src[i];
	    }
    }

    /** Fill a block with a given byte
     */
    public void bfill(byte[] block, byte b)
    {
	    for (int i = 0; i < 8; i++)
	    {
	        block[i] = b;
	    }
    }
}

