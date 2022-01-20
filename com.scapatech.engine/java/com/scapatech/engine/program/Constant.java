/*
 * @(#)Constant.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import com.scapatech.engine.utils.*;

/** Constant is the class used to describe an engine program constant. The consumer
 * should construct the constants needed by the program and add the constructed constants
 * to the program.
 */

public class Constant extends Declarator
{
    private Object value = null;

    /** Constructs a constant identifed by name and of type byte to the program constant table of the program.
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, byte value) throws ProgramException
    {
	    this.name = name;
	    this.value = new Byte(value);
    }

    /** Constructs a constant identifed by name and of type short to the program constant table of the program
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, short value) throws ProgramException
    {
	    this.name = name;
	    this.value = new Short(value);
    }

    /** Constructs a constant identifed by name and of type int to the program constant table of the program
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, int value) throws ProgramException
    {
	    this.name = name;
	    this.value = new Integer(value);
    }

    /** Constructs a constant identifed by name and of type long to the program constant table of the program
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, long value) throws ProgramException
    {
	    this.name = name;
	    this.value = new Long(value);
    }

    /** Constructs a constant identifed by name and of type float to the program constant table of the program
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, float value) throws ProgramException
    {
	    this.name = name;
	    this.value = new Float(value);
    }

    /** Constructs a constant identifed by name and of type double to the program constant table of the program
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, double value) throws ProgramException
    {
	    this.name = name;
	    this.value = new Double(value);
    }

    /** Constructs a constant identifed by name and of type string to the program constant table of the program. <I>Note</I> that engine strings are ASCII and the UTF-8 representation of the string will be assembled into the program.
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, String value) throws ProgramException
    {
	    this.name = name;
	    this.value = value;
    }

    /** Constructs a constant identifed by name and of type block to the program constant table of the program.
     *  <I>Note</I> that engine block types are stored as a url and the contents of the url will
     *  be copied into the engine program as an uninterpreted sequence of octets.
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, Block value) throws ProgramException
    {
	    this.name = name;
	    this.value = value;
    }

    /** Constructs a constant identifed by name and of legal type.
     * @param name the name of the constant 
     * @param value the value of the constant
     */

    public Constant(String name, Object value) throws ProgramException
    {
	    this.name = name;
	    this.value = value;
    }

    /** Test whether this constant equals that constant in terms of attributes.
     * @param that the constant to test with
     */

    public boolean equals(Constant that) throws ProgramException
    {
		return (this.getValue().equals(that.getValue()));
    }

    /** Return the value attribute of the constant as an object..
     */

    public Object getValue() throws ProgramException
    {
	    return this.value;
    }

    protected void encode(Program p, Bytevec bv) throws BytevecException, ProgramException
    {
        int p_base = bv.getPointer();
        
    	// initialise constant header
	    bv.encodeInt(getSymbol());

	    if (value instanceof Byte)
	    {
	        bv.encodeInt(Program.SE_BYTE_T);
	    }
	    else
	    if (value instanceof Short)
	    {
	        bv.encodeInt(Program.SE_SHORT_T);
	    }
	    else
	    if (value instanceof Integer)
	    {
	        bv.encodeInt(Program.SE_INT_T);
	    }
	    else
	    if (value instanceof Long)
	    {
	        bv.encodeInt(Program.SE_LONG_T);
	    }
	    else
	    if (value instanceof Float)
	    {
	        bv.encodeInt(Program.SE_FLOAT_T);
	    }
	    else
	    if (value instanceof Double)
	    {
	        bv.encodeInt(Program.SE_DOUBLE_T);
	    }
	    else
	    if (value instanceof String)
	    {
	        bv.encodeInt(Program.SE_STRING_T);
	    }
	    else
	    if (value instanceof Block)
	    {
	        bv.encodeInt(Program.SE_BLOCK_T);
	    }
	    else
	    {
	        throw new ProgramException("Unknown constant type");
	    }

	    int p_value = bv.getPointer();
	    bv.encodeInt(-1);

	    // pack constant value
	    BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_value);
    	
	    if (value instanceof Byte)
	    {
	        bv.encodeByte(((Byte) value).byteValue());
	    }
	    else
	    if (value instanceof Short)
	    {
	        bv.encodeShort(((Short) value).shortValue());
	    }
	    else
	    if (value instanceof Integer)
	    {
	        bv.encodeInt(((Integer) value).intValue());
	    }
	    else
	    if (value instanceof Long)
	    {
	        bv.encodeLong(((Long) value).longValue());
	    }
	    else
	    if (value instanceof Float)
	    {
	        bv.encodeFloat(((Float) value).floatValue());
	    }
	    else
	    if (value instanceof Double)
	    {
	        bv.encodeDouble(((Double) value).doubleValue());
	    }
	    else
	    if (value instanceof String)
	    {
	        bv.encodeString(((String) value));
	    }
	    else
	    if (value instanceof Block)
	    {
	        bv.encodeBlock(((Block) value));
	    }
	    else
	    {
	        throw new ProgramException("Unknown constant type");
	    }

	    // finished
    }
}    
