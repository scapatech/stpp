/*
 * @(#)Machine.java	1998/11/16
 *
 * Copyright (c) 1998 ScaPA Technologies Ltd. All Rights Reserved.
 *
 * Author : Lyndon J Clarke.
 *
 */

package com.scapatech.engine.program;

/** Machine is the class used to describe an engine machine. The consumer should
 * construct Machine objects for each machine to be used in the program and add the
 * machines to the program.
 */

public class Machine
{
    private int    index     = (-1);
    private String host      = null;
    private int    transport = Program.TRANSPORT_SOCK;
    private String portname  = "null";
    private int    encoding  = Program.ENCODING_CLEAR; // deprecated
    private String username  = "null";                 // deprecated
    private String password  = "null";                 // deprecated
    private int	userlimit = (-1);

    /**
     * Constructs a machine using default transport (TCP/IP) and default port
     * number (10000).
     * @param host the host name
     */

    public Machine(String host) throws ProgramException
    {
	this.host = host;
    }

    /**
     * Constructs a machine using given transport and defualt port
     * number (10000).
     * @param host the host name
     * @param transport which must be one of the TRANSPORT_ codes defined
     * in Program
     */

    public Machine(String host, int transport) throws ProgramException
    {  
	this.host = host;
	this.transport = transport;
    }

    /**
     * Constructs a machine using given transport and given port number.
     * @param host the host name
     * @param transport which must be one of the TRANSPORT_ codes defined in Program
     * @param portnum the port number for the host (ignored at the moment)
     */

    public Machine(String host, int transport, String portname) throws ProgramException
    {  
	this.host = host;
	this.transport = transport;
	this.portname = portname;
    }

    /**
     * Constructs a machine using given transport and given port number.
     * @param host the host name
     * @param transport which must be one of the TRANSPORT_ codes defined in Program
     * @param portnum the port number for the host (ignored at the moment)
     */

    public Machine(String host, int transport, String portname, int userlimit) throws ProgramException
    {  
	this.host = host;
	this.transport = transport;
	this.portname = portname;
	this.userlimit = userlimit;
    }

    /**
     * <B> Deprecated </B>
     * Constructs a machine using given transport and given port number with
     * encoded username and password.
     */

    public Machine(String host, int transport, String portname, int encoding, String username, String password) throws ProgramException
    {  
	    this.host = host;
	    this.transport = transport;
	    this.portname = portname;
	    this.username = username;
	    this.password = password;
    }

    /**
     * <B> Deprecated </B>
     * Constructs a machine using given transport and given port number with
     * encoded username and password.
     */

    public Machine(String host, int transport, String portname, int encoding, String username, String password, int userlimit) throws ProgramException
    {  
	    this.host = host;
	    this.transport = transport;
	    this.portname = portname;
	    this.username = username;
	    this.password = password;
	    this.userlimit = userlimit;
    }

    protected int getIndex() throws ProgramException
    {
      return index;
    }

    protected void setIndex(int index) throws ProgramException
    {
      this.index = index;
    }

    /** Return the host attribute of the machine as a string.
     */

    public String getHost() throws ProgramException
    {
	return host;
    }

    /** Return the transport attribute of the machine as an int.
     */

    public int getTransport() throws ProgramException
    {
    	return transport;
    }

    /** Return the portname attribute of the machine as a string.
     */

    public String getPortname() throws ProgramException
    {
    	return portname;
    }

    /** Return the encoding attribute of the machine as an int.
     */

    public int getEncoding() throws ProgramException
    {
    	return encoding;
    }

    /** Return the username attribute of the machine as a string.
     */

    public String getUsername() throws ProgramException
    {
	return username;
    }

    /** Return the password attribute of the machine as a string.
     */

    public String getPassword() throws ProgramException
    {
	return password;
    }

    /** Return the password attribute of the machine as a string.
     */

    public int getUserlimit() throws ProgramException
    {
	return userlimit;
    }

}

