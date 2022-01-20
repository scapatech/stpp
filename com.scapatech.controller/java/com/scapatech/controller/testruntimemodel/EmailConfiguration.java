package com.scapatech.controller.testruntimemodel;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;



/**
 * The <code>EmailConfiguraion</code> class acts as a container for all the data necessary
 * to send an email
 */

public class EmailConfiguration
{
    /**
     * The email address of the email recipient
     */
    public String recipient = "";
    
    /**
     * The email address of the email sender
     */
    public String sender = "";
    
    /**
     * The name of the machine hosting the mail server
     */
    public String host = "";
    
    /**
     * The localhost domain name of the machine running the TestBench
     */
    public String localhostDomain = "";
    
    /**
     * The port number on which the mail server is listening
     */
    public String port = "25";

    /**
     * Empty Constructor
     */
    public EmailConfiguration()
    {
        //
    }
    
    /**
     * Constructor which sets all fields
     * @param recipient - the email address of the email recipient
     * @param sender - the email address of the email sender
     * @param localhostDomain - the localhost domain name of the machine running the TestBench
     * @param host - the name of the machine hosting the mail server
     * @param port - the port number on which the mail server is listening
     */
    public EmailConfiguration(String recipient, String sender, String localhostDomain, String host, String port)
    {
        this.recipient = recipient;
        this.sender = sender;
        this.localhostDomain = localhostDomain;
        this.host = host;
        this.port = port;
    }

    /**
     * Constructor accepting a DOM element containing all field values. This is the constructor 
     * called when opening a .test file
     * @param element the DOM element describing the email configuration
     */
    public EmailConfiguration(Element element) throws ProjectFileParseException
    {
        recipient = element.getAttribute("recipient");
        
        sender = element.getAttribute("sender");
        
        localhostDomain = element.getAttribute("localhostDomain");
        
        host = element.getAttribute("host");
        
        port = element.getAttribute("port");
        
        if (!port.equals(""))
        {    
            try
            {
                Integer.valueOf(port).intValue();
            }
            catch (NumberFormatException e)
            {
                throw new ProjectFileParseException("Non-numeric port number encountered in email action");
            }
        }    
    }    
    
    /**
     * Save this EmailConfiguration to an XML Document
     * @param document the XML Document to which to save
     */
    public Element save(Document document)
    {
        Element element = document.createElement("email");
        
        if (!recipient.equals("")) element.setAttribute("recipient", recipient);
        if (!sender.equals("")) element.setAttribute("sender", sender);
        if (!localhostDomain.equals("")) element.setAttribute("localhostDomain", localhostDomain);
        if (!host.equals("")) element.setAttribute("host", host);
        if (!port.equals("")) element.setAttribute("port", port);
        
        return element;
    }
    
    /**
     * @return true if all necessary field have been assigned a value
     */
    public boolean isConfigured()
    {
        if (recipient.equals("")) return false;
        if (sender.equals("")) return false;
        if (host.equals("")) return false;
        if (port.equals("")) return false;
        
        // Note : localhostDomain is not a necessary field for all mail servers
        
        return true;
    }
    
    /**
     * @return a string representation of this EmailConfiguration
     */
    public String toString()
    {
        return "to: " + recipient + " from: " + sender + " at: " + localhostDomain + " host: " + host + " port: " + port;
    }    
}