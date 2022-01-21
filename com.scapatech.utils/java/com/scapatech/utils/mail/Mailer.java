package com.scapatech.utils.mail;

import	java.io.*;
import	java.net.*;
import java.util.Vector;

public class Mailer extends Object
{
    private Socket socket;
    private DataInputStream dataInputStream;
    private PrintStream	printStream;
    
    private int     port = 25;
    private String  host = "mail";
    
    // The characters which are valid separators of email addresses
	private static char [] separators = {';', ' ', ','};
    
    public Mailer()
    {
    }

    public Mailer(String host)
    {
	    this.host = host;
    }

    public Mailer(String host, int port)
    {
	    this.host = host;
	    this.port = port;
    }
    
    public String getHost()
    {
	    return host;
    }

    public void setHost(String host)
    {
	    this.host = host;
    }

    public int getPort()
    {
	    return port;
    }

    public void setPort(int port)
    {
	    this.port = port;
    }

    public void send(String sender, String recipient, String localhostDomain, String subject, String message) throws MailerException
    {
        try
        {
            socket          = new Socket(host, port);
            dataInputStream = new DataInputStream(socket.getInputStream());
            printStream     = new PrintStream(socket.getOutputStream());
            //greeting();
            
            response("220"); 

            /*
            String toString = socket.getLocalAddress().getLocalHost().toString();
            
            System.out.println("toString = " + toString);
        
            String IPAddress = socket.getLocalAddress().getLocalHost().getHostAddress();
            
            System.out.println("IPAddress = " + IPAddress);
            
            String qualifiedHostName = socket.getLocalAddress().getLocalHost().getHostName();
            
            System.out.println("qualifiedHostName1 = " + qualifiedHostName);
            
            String kludge = InetAddress.getByName(InetAddress.getByName("spotty").getHostAddress()).getHostName();
            
            System.out.println("kludge = " + kludge);
                
            //qualifiedHostName = qualifiedHostName.substring(0, qualifiedHostName.lastIndexOf('.'));
            
            //System.out.println("qualifiedHostName2 = " + qualifiedHostName);
            */

            printStream.print("HELO " + localhostDomain + "\n");
            response("250");

            printStream.print("MAIL FROM: <" + sender + ">\n");
            response("250");

            printStream.print("RCPT TO: <" + recipient + ">\n");
            response("250");

            printStream.print("DATA\n");
            response("354");

    	    printStream.print("To: Stress Tester <" + recipient + ">\n");
    	    printStream.print("From: Scapa StressTest<" + sender + ">\n");
    	    //printStream.print("Date:  " + date + "\n");
      	    printStream.print("Subject:  " + subject + "\n");
			
            printStream.print(message + "\n");
            printStream.print(".\n");
     	    response("250");
    		
    	    printStream.print("QUIT\n");
    	    response("221");
        }
        catch(UnknownHostException e)
        {
            throw new MailerException("UnknownHostException - " + e);
        }
        catch(IOException e)
        {
            throw new MailerException("IOException - " + e);
        }
        catch (IndexOutOfBoundsException e)
        {
            throw new MailerException("Error getting qualified host name for this machine");
        }    
        
        finally
        {
            try
	        {
   		        socket.close();
       	    }   
            catch (Exception e)
            {
	        	// ignore
       	    }
        }
    }

    private void response(String expected) throws IOException, MailerException
    {
        String response = dataInputStream.readLine();

        if (expected.equals("220"))
        {
            System.out.println("Mailer expected 220, received - \"" + response + "\"");
        }    

        if (!response.startsWith(expected))
        {
            throw new MailerException ("Unexpected response \"" + response + "\" from server " + host);
        }
        
        while (!response.startsWith(expected + " "))
        {
            response = dataInputStream.readLine();
            
            if (expected.equals("220"))
            {
                System.out.println("Mailer expected 220, received - \"" + response + "\"");
            }    

            if (!response.startsWith(expected))
            {
                throw new MailerException ("Unexpected response \"" + response + "\" from server " + host);
            }
        }    
    }
    
    public static String [] separateRecipients(String recipient)
    {
    	Vector recipientVector = new Vector();
    	boolean separating = true;
    	StringBuffer current = new StringBuffer();
    	
    	char [] chars = recipient.toCharArray();
    	
    	for (int i=0; i<chars.length; i++)
    	{
    		if (isSeparator(chars[i]))
    		{
    			if (!separating)
    			{
    				recipientVector.add(current.toString());
    				
    				current = new StringBuffer();
    			}    				
    				
    			separating = true;
    		}
    		else
    		{
   				current.append(chars[i]);
    			
  				separating = false;    			
    		}
    	}
    	
		if (!separating)
		{
			recipientVector.add(current.toString());
		}
		
		String [] recipientArray = new String[recipientVector.size()];
		
		for (int i=0; i<recipientVector.size(); i++)
		{
			recipientArray[i] = (String)recipientVector.elementAt(i);
		}
		
		return recipientArray;
    }
    
    private static boolean isSeparator(char c)
    {
    	for (int i=0; i<separators.length; i++)
    	{
    		if (c == separators[i])
    		{
    			return true;
    		}
    	}
    	
    	return false;
    }
}
