/*
 * @(#)VEnd.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

/** VEnd is the virtual directive class used to mark the end of the virtual instruction
 * stream for a VProcessor. The end is placed by VProcessor and <i>must</i>
 * never be placed by the consumer (or hell may freeze over, honest).
 */

public class VEnd extends VDirective
{
    public VEnd() throws ProgramException
    {
    }
}
