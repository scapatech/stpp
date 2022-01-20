package com.scapatech.controller.testruntimemodel;

import org.w3c.dom.*;

import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;



/**
 * A <code>Host</code> represents a physical machine which is to be used
 * to host part of the distributed runtime engine process.
 *
 * A <code>Host</code> is fully specified by a name, a protocol and a 
 * port number.
 */

public class Host extends java.lang.Object
{
	//{{DECLARE_CONTROLS
	//}}
	static final String NEW_LINE = "\r\n";

    /*  The name of this machine. The name may be either the name by which the
        machine is conveniently known on the local network, or it may be an
        IP address */
    String name;
    
    /*  The protocol describes the network communication protocol which this
        machine will use to communicate with other machines hosting the 
        distributed runtime engine. The two options are named pipes and
        tcpip sockets */
    String protocol;
    
    /*  The port describes the port number on which this machine has a runtime
        engine listener process running */
    String port = "null";

   	/*  At compile time the .sea code generated for each Host is grown in a buffer
   	    until such time as host level complilation is complete at which point the
   	    buffer is flushed into the .sea file for the Project as a whole */
    StringBuffer compilationBuffer = new StringBuffer();
    
    /*  At compile time (when growing the compilation buffer) all tokens will
        be separated by a space character unless <code>startLine</code> is true
        i.e. unless the token is the first on a new line */
    boolean startLine = true;

	int userlimit = 0;
    
    /*  A array of characters which are not allowed to form part of the host
        name when the protocol is named pipes */
    static final String [] pipeExcludedChars = {".", "\\"};

    /*  A array of characters which are not allowed to form part of the host
        name when the protocol is tcpip sockets */
    static final String [] sockExcludedChars = {"\\"};
    
    /**
     * Constructor
     * @param name the name of the machine
     * @param protocol the protocol by which to communicate with the machine
     * @param port the port number on which to connect to the machine
     */
    public Host(String name, String protocol, String port)
    {
        setName(name);
        setProtocol(protocol);
        setPort(port);
	}
    
    /**
     * Constructor
     * @param element a DOM element describing this Host
     */
    public Host(Element element) throws ProjectFileParseException
    {
        setName(element.getAttribute("name"));
        setProtocol(element.getAttribute("protocol"));
        
        if (element.getElementsByTagName("port").getLength() == 1)
            setPort(element.getElementsByTagName("port").item(0).getFirstChild().getNodeValue());
   
    }
    
    public Host(String encoded)
    {
		String [] components = encoded.split(":");
		
		if (components.length >= 1)
		{
			setName(components[0]);
			
			setProtocol("sock");
			
			if (components.length >= 2)
			{
				setPort(components[1]);
				
				if (components.length > 2)
					setProtocol(components[2]);
			}
		}
    }
    

    /**
     * Save this Host to an XML Document
     * @param document the XML Document to which to save
     * @param parent the DOM element which is to be the parent of the Host
     * element created
     */
    public void save(Document document, Element parent)
    {
        Element hostElement = document.createElement("host");
        
        parent.appendChild(hostElement);
        
        hostElement.setAttribute("name", getName());
        hostElement.setAttribute("protocol", getProtocol());
        
        if (!getPort().equals("null"))
        {
            Element portElement = document.createElement("port");
            
            hostElement.appendChild(portElement);
            
            portElement.appendChild(document.createTextNode(getPort()));
        }    
    }    
    
    /**
     * @return the <code>name</code> of this Host
     */
    public String getName()
    {
        return name;
    }
    
    /**
     * @return the <code>protocol</code> to be used by this Host
     */
    public String getProtocol()
    {
        return protocol;
    }
    
    /**
     * @return the <code>port</code> on which this Host has an engine
     * listener process running
     */
    public String getPort(){return port;}

    /**
     * @param n the number of users which will be allocated for this Host
     */
    public void setMaxUserLimit(int n)
    {
        this.userlimit = n;
    }

    /**
     * @return the number of users which will be allocated for this Host
     */
    public int getMaxUserLimit()
    {
        return userlimit;
    }


    /**
     * @param name the <code>name</code> for this Host
     */
    public void setName(String name)
    {
        this.name = name;
    }
    
    /**
     * @param protocol the <code>protocol</code> to be used by this Host
     */
    public void setProtocol(String protocol)
    {
        this.protocol = protocol;
    }
    
    /**
     * @param port the <code>port</code> on which this Host has an engine
     * listener process running
     */
    public void setPort(String port)
    {
        this.port = port;
    }

	/**
	 * Clear the compilation buffer ready for a new compilation
	 */
    public void clearCompilationBuffer()
    {
        compilationBuffer = new StringBuffer();
    }    
        
    /**
     * Append this Host's name to the compilation buffer
     */
	public void bufferName()
	{
		buffer("\"" + getName() + "\"");
	}

	/**
	 * Append this Host's protocol to the compilation buffer
	 */
	public void bufferTransport()
	{
		buffer(getProtocol());
	}

	/**
	 * Append this Host's port number to the compilation buffer
	 */
	public void bufferPortNum()
	{
		buffer(getPort());
	}

	/**
	 * Append this Host's user allocation limit
	 */
	public void bufferMaxSimulaters()
	{
		buffer(""+userlimit);
	}

	/**
	 * Append a String to the compilation buffer
	 * @param string the String to be appended
	 */
	public void buffer(String string)
	{
		if (!startLine)
		{
			compilationBuffer.append(" ");
		}
		
		compilationBuffer.append(string);

		startLine = false;
	}

	/**
	 * Append a newline to the compilation buffer
	 */
	public void bufferNewline()
	{
		compilationBuffer.append(NEW_LINE);
		
		startLine = true;
	}

	/**
	 * Writes the contents of the compilation buffer into the .sea file.
	 * @param sea a BufferedWriter wrapped around the .sea file.
	 */
	public void flushCompilationBuffer(java.io.BufferedWriter sea) throws CompileException
	{
		try
		{
			sea.write(compilationBuffer.toString());
		}
		catch (java.io.IOException e)
		{
			throw new CompileException(e.getMessage());
		}
		
		compilationBuffer = new StringBuffer();
	}

    /**
     * Determines if a given Host name is invalid with respect to a given 
     * protocol
     * @ param name a candidate Host name
     * @ param protocol a candidate Host protocol (either "sock" or "pipe")
     * @ return the first invalid character found in the name in accordance
     * with the protocol, or null if no invalid characters are found
     */
    public static String getInvalidChar(String name, String protocol)
    {
        if (protocol.equals("sock"))
        {
            for (int i=0; i<sockExcludedChars.length; i++)
            {
                if (name.indexOf(sockExcludedChars[i]) != -1)
                {
                    return sockExcludedChars[i];
                }
            }
        }
        else
        {
            for (int i=0; i<pipeExcludedChars.length; i++)
            {
                if (name.indexOf(pipeExcludedChars[i]) != -1)
                {
                    return pipeExcludedChars[i];
                }
            }
        }
        
        return null;
    }    
    

    /**
     * Display this Host as a row in a MultiList
     * @param ml the MultiList (which must contain at least 5 columns)
     */
    public void displayInMultiList(symantec.itools.awt.MultiList ml)
    {
        int row = ml.getNumberOfRows();
        
        ml.addTextCell(row, 0, name);
        ml.addTextCell(row, 1, protocol);
        if (port.equals("null"))
        {
            ml.addTextCell(row, 2, "default");
        }
        else
        {
            ml.addTextCell(row, 2, port);
        }    
    }
    
    /**
     * @return true if this Host is equivalent (has the same state) as <code>h</code>
     * @param h the Host submitted for comparison
     */
    public boolean equals(Host h)
    {
        if (h.getName().compareTo(name) != 0)
        {
            return false;
        }
        if (h.getProtocol().compareTo(protocol) != 0)
        {
            return false;
        }
        if (h.getPort().compareTo(port) != 0)
        {
            return false;
        }
        return true;
    }    
    
    public String toString() {
    	return getName();	
    }
}