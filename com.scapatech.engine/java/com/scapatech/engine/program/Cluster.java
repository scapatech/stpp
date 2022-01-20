/*
 * @(#)Cluster.java	1998/11/16
 *
 * Copyright (c) 2002 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : A Miguel
 *
 */

package com.scapatech.engine.program;

import java.util.Vector;

/** Machine is the class used to describe an engine machine. The consumer should
 * construct Machine objects for each machine to be used in the program and add the
 * machines to the program.
 */

public class Cluster
{
    private Vector hosts     = null;
    private int    index     = (-1);
    
    /**
     * Constructs an (invalid) cluster
     */
    public Cluster(Vector v) throws ProgramException
    {
        hosts = v;
    }

    protected int getIndex() throws ProgramException
    {
      return index;
    }

    protected void setIndex(int index) throws ProgramException
    {
      this.index = index;
    }

    public Vector getHosts() throws ProgramException
    {
	return hosts;
    }
}

