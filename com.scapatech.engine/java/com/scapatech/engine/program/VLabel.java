/*
 * @(#)VLabel.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

/** VLabel is the class used to describe a virtual label of a virtual procedure.
 * the consumer hsould construct VLabel objects for each virtual label needed by the
 * virtual procedure and add the virtual labels to the virtual procedure.
 * Note that when a virtual label is added to the virtual processor the effect is to
 * label the next virtual instruction. Unlike virtual registers it is not needed to add
 * the virtual label to the virtual processor before reference in a virtual operand; if
 * this were not the case then forward jumps would not be possible, which would make the 
 * whole shebang more or less useless.
 */

public class VLabel extends VDeclarator
{
    /** Constructor of a new label.
     * @param name the name of the label
     */

    public VLabel(String name) throws ProgramException
    {
	this.name = name;
    }

}
