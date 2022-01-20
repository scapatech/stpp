package com.scapatech.controller.testruntimemodel.conditions.actions;


import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testruntimemodel.EmailConfiguration;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.controller.testruntimemodel.conditions.Condition;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.utils.mail.*;
import org.w3c.dom.*;

/**
 * An <code>EmailAction</code> object embodies an email action as associated with a Load
 * Monitor being triggered or recovered
 */

public class EmailAction extends Action
{
    // The various email fields are stored in an EmailConfiguration object
    EmailConfiguration config;    
    
    /**
     * Empty Constructor
     */
    public EmailAction()
    {
        config = new EmailConfiguration();
    }
    
    /**
     * This Constructor accepts a DOM element describing the email configuration as well as other properties
     * specifying its context. This is the Constructor called when opening a .test file.
     * @param element describes the email configuration
     * @param condition the Load Monitor with which this EmailAction is to be associated
     * @param reason whether the EmailAction is associated with the Load Monitor being 
     * <code>Action.TRIGGERED</code> or <code>Action.RECOVERED</code>
     * @param active whether this EmailAction is active
     */
    public EmailAction(Element element, Condition condition, int reason, boolean active) throws ProjectFileParseException
    {
        this.condition = condition;
        
        this.reason = reason;
        
        this.active = active;

        config = new EmailConfiguration(element);
    } 

    /**
     * Save this EmailAction to an XML Document
     * @param document the XML Document to which to save
     */
    public Element save(Document document) throws java.io.IOException
    {
        Element element = super.save(document);
        
        element.appendChild(config.save(document));
        
        return element;
    }    

    /**
     * Take (perform) this EmailAction, i.e. send an email.
     */
    public void take()
    {
        if (active)
        {
            // Construct a new Mailer
            Mailer mailer = new Mailer(getHost(), Integer.valueOf(getPort()).intValue());

            // Create subject and message
            StringBuffer subject = new StringBuffer(condition.getName());
            StringBuffer message = new StringBuffer("Condition - " + condition.getName());
            if (reason == TRIGGERED)
            {
                subject.append(" triggered");
                message.append(" triggered at ");
            }
            else
            {
                subject.append(" recovered");
                message.append(" recovered at ");
            }
            message.append((new java.util.Date()).toString());
            
			String [] recipients = Mailer.separateRecipients(getRecipient());
			
			StringBuffer errorMessage = new StringBuffer();

			for (int i=0; i<recipients.length; i++)
			{
	            // Send the mail to each recipient
	            try
	            {
	                mailer.send(getSender(), recipients[i], getLocalhostDomain(), subject.toString(), message.toString());
	            }
	            catch (MailerException e)
	            {
	            	errorMessage.append("Failed to send email to " + recipients[i] + " [" + e.getMessage() + "]\n");
	            }
			}
			
			if (errorMessage.length() > 0)
			{
				/*
	            if (!condition.getModality().getFoundation().isAuto())
	            {
	                condition.getModality().getFoundation().displayMessage("Failed To Send Email", errorMessage.toString());
	            }
	            else
	            {
	            	condition.getModality().getFoundation().logAutoFailure("Failed to send email:\n" + errorMessage.toString());
	            }
	            */
			}
        }    
    }

    /**
     * Configures this EmailAction by launching a dialog wherein the user can enter values
     * for email sender, recipient, localhost domain, mail server, and port number
     */
    /*
    public void configure(ScaPAFrame foundation)
    {
        EmailConfigurationDialog dialog = new EmailConfigurationDialog(foundation, config);
        
        dialog.setVisible(true);
        
        if (dialog.isOK())
        {
            config = dialog.getConfiguration();
        }
    }
    */
    
    /**
     * @return the email address(es) of the person(s) receiving the email
     */
    public String getRecipient()
    {
        if (config.isConfigured())
        {
            return config.recipient;
        }
        else
        {
            return ScapaTest.defaultEmailConfig.recipient;            
        }    
    }
    
    /**
     * @return the email address of the person sending the email
     */
    public String getSender()
    {
        if (config.isConfigured())
        {
            return config.sender;
        }
        else
        {
            return ScapaTest.defaultEmailConfig.sender;            
        }    
    }    
        
    /**
     * @return the localhost domain address (should be the domain address of the machine
     * on which the TestBench is running)
     */
    public String getLocalhostDomain()
    {
        if (config.isConfigured())
        {
            return config.localhostDomain;
        }
        else
        {
            return ScapaTest.defaultEmailConfig.localhostDomain;            
        }    
    }    

	/**
	 * @return the name of the machine hosting the mail server
	 */
	public String getHost()
	{
        if (config.isConfigured())
        {
    	    return config.host;
        }
        else
        {
            return ScapaTest.defaultEmailConfig.host;            
        }    
	}
	
	/**
	 * @return the port number on which the mail server is listening
	 */
	public String getPort()
	{
        if (config.isConfigured())
        {
    	    return config.port;
        }
        else
        {
            return ScapaTest.defaultEmailConfig.port;            
        }    
	    
	}
    
    /**
     * @return true if all necessary email configuration fields have been assigned values
     */
    public boolean isConfigured()
    {
        if (!config.isConfigured())
        {
            if (getRecipient().equals(""))
            {
                return false;
            }
            if (getSender().equals(""))
            {
                return false;
            }
            if (getHost().equals(""))
            {
                return false;
            }
            if (getPort().equals(""))
            {
                return false;
            }
        }    
        
        return true;
    }
    
    /**
     * @return true if this EmailAction is equivalent (has the same state) as <code>action</code>
     * @param m the EmailAction submitted for comparison
     */
    public boolean equals(EmailAction action)
    {
        if (!getRecipient().equals(action.getRecipient()))
        {
            return false;
        }
        else if (!getSender().equals(action.getSender()))
        {
            return false;
        }
        else if (!getLocalhostDomain().equals(action.getLocalhostDomain()))
        {
            return false;
        }    
        else if (!getHost().equals(action.getHost()))
        {
            return false;
        }
        else if (getPort() != action.getPort())
        {
            return false;
        }
        else if (active != action.isActive())
        {
            return false;
        }    
        else
        {
            return true;
        }    
    }
}