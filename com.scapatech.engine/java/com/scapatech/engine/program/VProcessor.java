/*
 * @(#)VProcessor.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

import java.util.*;

import com.scapatech.engine.utils.*;

/** VProcessor is the class used to describe a virtual processor for the bytecode interpreter. 
 * The consumer should construct one VProcessor object for each virtual procedure needed by the
 * program, construct a VProcessor, compose the virtual processor description, and add the procedure to the program.
 */

public class VProcessor
{
    public static final int VOPERAND   = 0X0000;
    public static final int VOPERATION = 0X1000;
    public static final int VDIRECTIVE = 0X2000;

    public static final int VOPERAND_BYTE  = VOPERAND | 0X01;
    public static final int VOPERAND_SHORT = VOPERAND | 0X02;
    public static final int VOPERAND_INT   = VOPERAND | 0X03;
    public static final int VOPERAND_FLOAT = VOPERAND | 0X04;

    public static final int VOPERAND_CONSTANT = VOPERAND | 0X05;
    public static final int VOPERAND_MANIFEST = VOPERAND | 0X06;
    public static final int VOPERAND_REGISTER = VOPERAND | 0X07;

    public static final int VOPERAND_CONSTANT_REGISTER = VOPERAND | 0X57;
    public static final int VOPERAND_MANIFEST_REGISTER = VOPERAND | 0X67;
    public static final int VOPERAND_REGISTER_REGISTER = VOPERAND | 0X77;

    public static final int VOPERATION_NOOP      = VOPERATION | 0X00;
    public static final int VOPERATION_NULL      = VOPERATION | 0X01;
    public static final int VOPERATION_COPY      = VOPERATION | 0X02;
    public static final int VOPERATION_CAST      = VOPERATION | 0X03;
    public static final int VOPERATION_ADD       = VOPERATION | 0X10;
    public static final int VOPERATION_SUB       = VOPERATION | 0X11;
    public static final int VOPERATION_MUL       = VOPERATION | 0X12;
    public static final int VOPERATION_DIV       = VOPERATION | 0X13;
    public static final int VOPERATION_REM       = VOPERATION | 0X14;
    public static final int VOPERATION_NEG       = VOPERATION | 0X15;
    public static final int VOPERATION_SHIFT     = VOPERATION | 0X20;
    public static final int VOPERATION_AND       = VOPERATION | 0X21;
    public static final int VOPERATION_OR        = VOPERATION | 0X22;
    public static final int VOPERATION_XOR       = VOPERATION | 0X23;
    public static final int VOPERATION_NOT       = VOPERATION | 0X24;
    public static final int VOPERATION_CAT       = VOPERATION | 0X30;
    public static final int VOPERATION_DEBUG     = VOPERATION | 0X72;
    public static final int VOPERATION_EQ        = VOPERATION | 0X40;
    public static final int VOPERATION_GT        = VOPERATION | 0X41;
    public static final int VOPERATION_LT        = VOPERATION | 0X42;
    public static final int VOPERATION_GE        = VOPERATION | 0X43;
    public static final int VOPERATION_LE        = VOPERATION | 0X44;
    public static final int VOPERATION_NEQ       = VOPERATION | 0X45;
    public static final int VOPERATION_JUMP      = VOPERATION | 0X50;
    public static final int VOPERATION_SKIP      = VOPERATION | 0X51;
    public static final int VOPERATION_CALL      = VOPERATION | 0X60;
    public static final int VOPERATION_RET       = VOPERATION | 0X61;
    public static final int VOPERATION_UNIFORM   = VOPERATION | 0X70;
    public static final int VOPERATION_NORMAL    = VOPERATION | 0X71;
    public static final int VOPERATION_INDEX     = VOPERATION | 0X80;
    public static final int VOPERATION_TRACE     = VOPERATION | 0X81;
    public static final int VOPERATION_READTIMER = VOPERATION | 0X82;
    public static final int VOPERATION_WAITTIMER = VOPERATION | 0X83;
    public static final int VOPERATION_FETCH     = VOPERATION | 0X84;
    public static final int VOPERATION_STORE     = VOPERATION | 0X85;
    public static final int VOPERATION_SIGNAL    = VOPERATION | 0X86;
    public static final int VOPERATION_WAIT      = VOPERATION | 0X87;
    public static final int VOPERATION_ATTACH    = VOPERATION | 0X88;
    public static final int VOPERATION_DETACH    = VOPERATION | 0X89;
    public static final int VOPERATION_CREATE    = VOPERATION | 0X8A;
    public static final int VOPERATION_DELETE    = VOPERATION | 0X8B;
    public static final int VOPERATION_NOTIFY    = VOPERATION | 0X8C; // proposed
    public static final int VOPERATION_PRINT     = VOPERATION | 0X8D;
	public static final int VOPERATION_TRACEH    = VOPERATION | 0X8E;
	

    public static final int VDIRECTIVE_VREGISTER = VDIRECTIVE | 0X00;
    public static final int VDIRECTIVE_VLABEL    = VDIRECTIVE | 0X01;
    public static final int VDIRECTIVE_VEND      = VDIRECTIVE | 0X02;

    public static final int VREGISTER_VARGUMENT  = 0X8000;

    public static final int VOPERAND_VALUE  = VOPERAND | 0X100;
    public static final int VOPERAND_VADDR  = VOPERAND | 0X101;
    public static final int VOPERAND_SYMBOL = VOPERAND | 0X102;

//    public static final int VOPERAND_LIMIT  = 0X1F;
// Limit extended for clustering
    public static final int VOPERAND_LIMIT  = 0XFF;

    private int       countVregisters  = 0;
    private int       countVlabels     = 0;
    private int       countVoperations = 0;

    private Vector    vinstructions  = null;

    private Hashtable hashVRegisters = null;
    private Hashtable hashVLabels    = null;

    /**
     * Constructs a new VProcessor
     */

    public VProcessor() throws ProgramException
    {
	this.vinstructions  = new Vector();

	this.hashVRegisters = new Hashtable();
	this.hashVLabels    = new Hashtable();
    }

    /**
     * Looks up a VRegister by name in the VProcessor vregister table
     * @param name the name of the VRegister to lookup
     */

    public VRegister lookupVRegister(String name) throws ProgramException
    {
    	return (VRegister) hashVRegisters.get(name);
    }

    /**
     * Looks up a VLabel by name in the VProcessor vlabel table
     * @param name the name of the VLabel to lookup
     */

    public VLabel lookupVLabel(String name) throws ProgramException
    {
    	return (VLabel) hashVLabels.get(name);
    }

    /**
     * Adds a VInstruction to the vinstruction vector of the VProcessor
     * @param vinstruction the vinstruction to add
     */

    public void addVInstruction(VInstruction vinstruction) throws ProgramException
    {
	if (vinstruction instanceof VOperation)
	{
	  VOperation voperation = (VOperation) vinstruction;

	  voperation.commit();

	  countVoperations++;
	}
	else
	if (vinstruction instanceof VDirective)
	{
	    VDirective vdirective = (VDirective) vinstruction;

	    if (vdirective instanceof VDeclarator)
	    {
		VDeclarator vdeclarator = (VDeclarator) vdirective;

		if (vdeclarator instanceof VRegister)
		{
		    VRegister vregister = (VRegister) vdeclarator;

		    if (countVoperations > 0)
		    {
			throw new ProgramException("Definition of vregister " + vregister.getName() + " after first voperation");
		    }

		    if (vregister.getName() != null)
		    {
			if (! vregister.getName().equals(""))
			{
			    if (hashVRegisters.containsKey(vregister.getName()))
			    {
				throw new ProgramException("Redefinition of vregister " + vregister.getName());
			    }
			
			    hashVRegisters.put(vregister.getName(), vregister);
			}
		    }
		
		    countVregisters++;
		}
		else
		if (vdeclarator instanceof VLabel)
		{
		    VLabel vlabel = (VLabel) vdeclarator;

		    if (! (countVoperations > 0))
		    {
			throw new ProgramException("Definition of vlabel " + vlabel.getName() + " before first voperation");
		    }

		    if (vlabel.getName() != null)
		    {
			if (! vlabel.getName().equals(""))
			{
			    if (hashVLabels.containsKey(vlabel.getName()))
			    {
				throw new ProgramException("Redefinition of vlabel " + vlabel.getName());
			    }
			    
			    hashVLabels.put(vlabel.getName(), vlabel);
			}
		    }

		    countVlabels++;
		}
		else
		{
		    throw new ProgramException("Unknown VDeclarator class");
		}

		vdeclarator.setVaddr(vinstructions.size());
	    }
	    else
	    if (vdirective instanceof VEnd)
	    {
		// nothing to do
	    }
	    else
	    {
		throw new ProgramException("Unknown VDirective class");
	    }
	}
	else
	{
	    throw new ProgramException("Unknown VInstruction class");
	}
	

	vinstructions.addElement(vinstruction);
    }
	
    protected void export(Program program) throws ProgramException
    {
	// plant vend

	VEnd vend = new VEnd();
	addVInstruction(vend);

	// patch literals, export implicit constants, export symbols

	for (int i = 0; i < vinstructions.size(); i++)
	{
	    VInstruction vinstruction = (VInstruction) vinstructions.elementAt(i);

	    if (vinstruction instanceof VOperation)
	    {
		// patch overlong literals
		VOperation voperation = (VOperation) vinstruction;
		Vector voperands = voperation.getVOperands();

		if (voperands != null)
		{
		    for (int j = 0; j < voperands.size(); j++)
		    {
			VOperand voperand = (VOperand) voperands.elementAt(j);
			
			if (voperand.getAttribute() == VOPERAND_VALUE)
			{
			    Constant constant = null;
			    Object object = voperand.getObject();

			    if (object instanceof Long)
			    {
				long value = ((Long) object).longValue();
				constant = new Constant(null, value);
			    }
			    else
			    if (object instanceof Double)
			    {
				double value = ((Double) object).doubleValue();
				constant = new Constant(null, value);
			    }
			    else
			    if (object instanceof String)
			    {
				String value = (String) object;
				constant = new Constant(null, value);
			    }
			    else
			    if (object instanceof Block)
			    {
				Block value = (Block) object;
				constant = new Constant(null, value);
			    }
			    else
			    {
				/// inlined
			    }

			    if (constant != null)
			    {
				Constant reuse = program.reuseConstant(constant);

				if (reuse == null)
				{
				    program.addConstant(constant);
				}
				else
				{
				    constant = reuse;
				}

				voperand.setObject(constant);
			    }
			}
		    }
		}
	    }
	    else
	    if (vinstruction instanceof VDirective)
	    {
		VDirective vdirective = (VDirective) vinstruction;

		if (vdirective instanceof VDeclarator)
		{
		    VDeclarator vdeclarator = (VDeclarator) vdirective;

		    if (vdeclarator.getName() != null)
		    {
			if (! vdeclarator.getName().equals(""))
			{
			    program.addSymbol(vdeclarator.getName());
			    vdeclarator.setSymbol(program.resolveSymbol(vdeclarator.getName()));
			}
		    }
		}
	    }
	}
    }

    protected void encode(Program program, Bytevec bv) throws BytevecException, ProgramException
    {
        int p_block = bv.getPointer();
        
        bv.encodeInt(-1);
        
        int p_base = bv.getPointer();
	
	    bv.encodeInt(vinstructions.size());

	    int p_instructions = bv.getPointer();

	    for (int i = 0; i < vinstructions.size(); i++)
	    {
	        bv.encodeInt(-1);
	    }

	    for (int i = 0; i < vinstructions.size(); i++)
	    {
            p_instructions = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_instructions);
	        encodeVInstruction(program, bv, (VInstruction) vinstructions.elementAt(i));
	    }
	    
        BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_block);
    }

    private void encodeVInstruction(Program program, Bytevec bv, VInstruction vinstruction) throws BytevecException, ProgramException
    {
	if (vinstruction instanceof VOperation)
        {
	        encodeVOperation(program, bv, (VOperation) vinstruction);
	    }
	    else
	    if (vinstruction instanceof VDirective)
	    {
	        VDirective vdirective = (VDirective) vinstruction;

	        if (vdirective instanceof VDeclarator)
	        {
		        VDeclarator vdeclarator = (VDeclarator) vdirective;

		        if (vdeclarator instanceof VRegister)
		        {
		            encodeVRegister(program, bv, (VRegister) vdeclarator);
		        }
		        else
		        if (vdeclarator instanceof VLabel)
		        {
		            encodeVLabel(program, bv, (VLabel) vdeclarator);
		        }
		        else
		        {
		            throw new ProgramException("Unknown VDeclarator class");
		        }
	        }
	        else
	        if (vdirective instanceof VEnd)
    	    {
	            encodeVEnd(program, bv, (VEnd) vdirective);
    	    }
	        else
	        {
		        throw new ProgramException("Unknown VDirective class");
	        }
	    }
	    else
	    {
	        throw new ProgramException("Unknown VInstruction class");
	    }
    }

    private void encodeVOperation(Program program, Bytevec bv, VOperation voperation) throws BytevecException, ProgramException
    {
	    bv.encodeInt(voperation.getVOpcode());
	    
        int p_base = bv.getPointer(); // voperand index is VPVector         
	    
	    bv.encodeInt(voperation.getVOperands().size());
    	
	    int p_voperands = bv.getPointer();

	    for (int i = 0; i < voperation.getVOperands().size(); i++)
	    {
	        bv.encodeInt(-1);
	    }

	    for (int i = 0; i < voperation.getVOperands().size(); i++)
	    {
            p_voperands = BytevecHelper.encodeIntAtPointer(bv, (bv.getPointer() - p_base), p_voperands);
	        encodeVOperand(program, bv, (VOperand) voperation.getVOperands().elementAt(i));
	    }
    }

    private void encodeVOperand(Program program, Bytevec bv, VOperand voperand) throws BytevecException, ProgramException
    {
	    int indicator = 0;
	    int qualifier = 0;

	    if (voperand.getAttribute() == VOPERAND_VALUE)
	    {
	    // permit literal, constant, manifest, register
            // coerce to vaddr label, procedure, component

	    if (voperand.getObject() instanceof Byte)
	    {
	        indicator = VOPERAND_BYTE;
	        qualifier = ((Byte) voperand.getObject()).intValue();
	    }
	    else
	    if (voperand.getObject() instanceof Short)
	    {
	        indicator = VOPERAND_SHORT;
	        qualifier = ((Short) voperand.getObject()).intValue();
	    }
	    else
	    if (voperand.getObject() instanceof Integer)
	    {
	        indicator = VOPERAND_INT;
	        qualifier = ((Integer) voperand.getObject()).intValue();
	    }
	    else
	    if (voperand.getObject() instanceof Float)
	    {
	        indicator = VOPERAND_FLOAT;
	        qualifier = Float.floatToIntBits(((Float) voperand.getObject()).floatValue());
	    }
	    else
	    if (voperand.getObject() instanceof Constant)
	    {
	        indicator = VOPERAND_CONSTANT;
	        qualifier = ((Constant) voperand.getObject()).getIndex();
	    }
	    else
	    if (voperand.getObject() instanceof Manifest)
	    {
	        indicator = VOPERAND_MANIFEST;
	        qualifier = ((Manifest) voperand.getObject()).getIndex();
	    }
	    else
	    if (voperand.getObject() instanceof VRegister)
	    {
	        indicator = VOPERAND_REGISTER;
	        qualifier = ((VRegister) voperand.getObject()).getVaddr();
	    }
	    else
	    if (voperand.getObject() instanceof VLabel)
	    {
	        indicator = VOPERAND_INT;
	        qualifier = ((VLabel) voperand.getObject()).getVaddr();
	    }
	    else
	    if (voperand.getObject() instanceof Procedure)
	    {
	        indicator = VOPERAND_INT;
	        qualifier = ((Procedure) voperand.getObject()).getIndex();
	    }
	    else
	    if (voperand.getObject() instanceof Component)
	    {
	        indicator = VOPERAND_INT;
	        qualifier = ((Component) voperand.getObject()).getIndex();
	    }
	    else
	    {
	        throw new ProgramException("Unknown VOperand class");
	    }
	    }
	    else
	    if (voperand.getAttribute() == VOPERAND_VADDR)
	    {
	    // permit Declarator, VDeclarator

	    if (voperand.getObject() instanceof Declarator)
	    {
	        Declarator declarator = (Declarator) voperand.getObject();

	        indicator = VOPERAND_INT;
	        qualifier = declarator.getIndex();
	    }
	    else
	    if (voperand.getObject() instanceof VDeclarator)
	    {
	        VDeclarator vdeclarator = (VDeclarator) voperand.getObject();

	        indicator = VOPERAND_INT;
	        qualifier = vdeclarator.getVaddr();
	    }
	    else
	    {
	        throw new ProgramException("VADDR attribute VOperand neither Declarator nor VDeclarator");
	    }
	    }
	    else
	    if (voperand.getAttribute() == VOPERAND_SYMBOL)
	    {
	    // permit Declarator, VDeclarator

	    if (voperand.getObject() instanceof Declarator)
	    {
	        Declarator declarator = (Declarator) voperand.getObject();

	        indicator = VOPERAND_INT;
	        qualifier = declarator.getSymbol();
	    }
	    else
	    if (voperand.getObject() instanceof VDeclarator)
	    {
	        VDeclarator vdeclarator = (VDeclarator) voperand.getObject();

	        indicator = VOPERAND_INT;
	        qualifier = vdeclarator.getSymbol();
	    }
	    else
	    {
	        throw new ProgramException("SYMBOL attribute VOperand neither Declarator nor VDeclarator");
	    }
	    }
	    else
	    if ((voperand.getAttribute() == VOPERAND_REGISTER_REGISTER) ||
	        (voperand.getAttribute() == VOPERAND_MANIFEST_REGISTER) ||
	        (voperand.getAttribute() == VOPERAND_CONSTANT_REGISTER))
	    {
	    // permit VRegister
    	  
	    if (voperand.getObject() instanceof VRegister)
	    {
	        VRegister vregister = (VRegister) voperand.getObject();

	        indicator = voperand.getAttribute();
	        qualifier = vregister.getVaddr();
	    }
	    else
	    {
	        throw new ProgramException("Indirector class attribute VOperand not VRegister");
	    }
	    }
	    else
	    {
	    throw new ProgramException("Unknown VOperand attribute");
	    }

	    bv.encodeInt(indicator);
	    bv.encodeInt(qualifier);
    }

    private void encodeVRegister(Program program, Bytevec bv, VRegister vregister) throws BytevecException, ProgramException
    {
	bv.encodeInt(VDIRECTIVE_VREGISTER);
	bv.encodeInt(vregister.getIndicator());
	bv.encodeInt(vregister.getQualifier());
    }

    private void encodeVLabel(Program program, Bytevec bv, VLabel vlabel) throws BytevecException, ProgramException
    {
	bv.encodeInt(VDIRECTIVE_VLABEL);
	bv.encodeInt(vlabel.getSymbol());
    }

    private void encodeVEnd(Program program, Bytevec bv, VEnd vend) throws BytevecException, ProgramException
    {
	bv.encodeInt(VDIRECTIVE_VEND);
    }
}

