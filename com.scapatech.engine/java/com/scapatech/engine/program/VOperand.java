/*
 * @(#)VOperand.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import com.scapatech.engine.utils.*;

/** VOperand is the class used to describe a virtual operand of a virtual operation
 * in a virtual procedure. The consumer should construct VOperand objects for the
 * virtual operands needed by a virtual operations and add the virtual operands to the
 * virtual operation.
 */

public class VOperand
{
    private int    attribute  = (-1);
    private Object object = null;

    /** Constructs a new VOperand which is a literal byte.
     * @param literal the literal byte value of the VOperand
     */

    public VOperand(byte literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = new Byte(literal);
    }

    /** Constructs a new VOperand which is a literal short.
     * @param literal the literal short value of the VOperand
     */

    public VOperand(short literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = new Short(literal);
    }

    /** Constructs a new VOperand which is a literal int.
     * @param literal the literal int value of the VOperand
     */

    public VOperand(int literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
    	this.object = new Integer(literal);
    }

    /** Constructs a new VOperand which is a literal long.
     * @param literal the literal long value of the VOperand
     */

    public VOperand(long literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = new Long(literal);
    }

    /** Constructs a new VOperand which is a literal float.
     * @param literal the literal float value of the VOperand
     */

    public VOperand(float literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = new Float(literal);
    }

    /** Constructs a new VOperand which is a literal double.
     * @param literal the literal double value of the VOperand
     */

    public VOperand(double literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = new Double(literal);
    }

    /** Constructs a new VOperand which is a literal string.
     * @param literal the literal string value of the VOperand
     */

    public VOperand(String literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = literal;
    }

    /** Constructs a new VOperand which is a literal block.
     * @param literal the literal block value of the VOperand
     */

    public VOperand(Block literal) throws ProgramException
    {
        this.attribute  = VProcessor.VOPERAND_VALUE;
	this.object = literal;
    }

    /** Constructs a new VOperand which refers to a VRegister and
     * has an attribute.
     * @param attribute the attribute (ask lyndon, see VProcessor)
     * @param vregister the referred vregister
     */

    public VOperand(int attribute, VRegister vregister) throws ProgramException
    {
      this.attribute  = attribute;
      this.object = vregister;
    }

    /** Constructs a new VOperand which refers to a VLabel and
     * has an attribute.
     * @param attribute the attribute (ask lyndon, see VProcessor)
     * @param vlabel the referred vlabel
     */

    public VOperand(int attribute, VLabel vlabel) throws ProgramException
    {
      this.attribute  = attribute;
      this.object = vlabel;
    }

    /** Constructs a new VOperand which refers to a Constant and
     * has an attribute.
     * @param attribute the attribute (ask lyndon, see VProcessor)
     * @param constant the referred constant
     */

    public VOperand(int attribute, Constant constant) throws ProgramException
    {
      this.attribute  = attribute;
      this.object = constant;
    }

    /** Constructs a new VOperand which refers to a Manifest and
     * has an attribute.
     * @param attribute the attribute (ask lyndon, see VProcessor)
     * @param manifest the referred manifest
     */

    public VOperand(int attribute, Manifest manifest) throws ProgramException
    {
      this.attribute  = attribute;
      this.object = manifest;
    }

    /** Constructs a new VOperand which refers to a Procedure and
     * has an attribute.
     * @param attribute the attribute (ask lyndon, see VProcessor)
     * @param procedure the referred procedure
     */

    public VOperand(int attribute, Procedure procedure) throws ProgramException
    {
      this.attribute  = attribute;
      this.object = procedure;
    }

    /** Constructs a new VOperand which refers to a Component and
     * has an attribute.
     * @param attribute the attribute (ask lyndon, see VProcessor)
     * @param component the referred component
     */

    public VOperand(int attribute, Component component) throws ProgramException
    {
      this.attribute  = attribute;
      this.object = component;
    }

    /** Returns the attribute of the VOperand
     */

    protected int getAttribute()
    {
      return attribute;
    }

    /** Sets the attribute of the VOperand (care)
     */

    protected void setAttribute(int attribute)
    {
      this.attribute = attribute;
    }

    /** Returns the object of the VOperand
     */

    protected Object getObject()
    {
      return object;
    }

    /** Sets the object of the VOperand (care)
     */

    protected void setObject(Object object)
    {
      this.object = object;
    }
}


