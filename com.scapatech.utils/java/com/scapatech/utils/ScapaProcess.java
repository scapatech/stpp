package com.scapatech.utils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.StringWriter;

/**
 * Facilitates the execution of an external process from within java land
 */

public class ScapaProcess extends java.lang.Object
{
	public static final int SYNC_MODE_LAUNCH = 0;
	public static final int SYNC_MODE_EXIT = 1;
	public static final int SYNC_MODE_OUTPUT = 2;

    /**
     * The arguments which fully specify execution of the process.
     * arg[0] is the name (path) of the executable
     */
    String [] arg;
    File dir;
    
    /**
     * The return code which will be returned by the process to be invoked
     */
    int returnCode;
    
    String output, error;
    OutputStream pout, perr;

    /**
     * Constructor
     * @param arg the array of arguments which fully specify process execution
     */
    public ScapaProcess(String [] arg)
    {
        this.arg = new String[arg.length];

        for (int i=0; i<arg.length; i++)
            this.arg[i] = arg[i];
    }

    /**
     * Constructor
     * @param arg the array of arguments which fully specify process execution
     * @param dir the working directory of the new process, can be null in which case the current working directory is used
     */
    public ScapaProcess(String [] arg, File dir)
    {
        this.arg = new String[arg.length];
        this.dir = dir;

        for (int i=0; i<arg.length; i++)
        {
            this.arg[i] = arg[i];
        }
    }


    /**
     * Constructor
     * @param arg the array of arguments which fully specify process execution
     * @param out the output stream to print the process output to
     * @param err the output stream to print the process error output to
     */
    public ScapaProcess(String [] arg, OutputStream out, OutputStream err)
    {
    	pout = out;
    	perr = err;
        this.arg = new String[arg.length];

        for (int i=0; i<arg.length; i++)
        {
            this.arg[i] = arg[i];
        }
    }

    /**
     * Constructor
     * @param arg the array of arguments which fully specify process execution
     * @param dir the working directory of the new process, can be null in which case the current working directory is used
     * @param out the output stream to print the process output to
     * @param err the output stream to print the process error output to
     */
    public ScapaProcess(String [] arg, File dir, OutputStream out, OutputStream err)
    {
    	pout = out;
    	perr = err;

        this.arg = new String[arg.length];
        this.dir = dir;

        for (int i=0; i<arg.length; i++)
        {
            this.arg[i] = arg[i];
        }
    }

    /**
     * @return the arguments
     */
    public String [] getArgs()
    {
        return arg;
    }    
    
    /**
     * @return the set of arguments as a single space-delimited String
     */
    public String getArgsString()
    {
        StringBuffer buffy = new StringBuffer();
        
        for (int i=0; i<arg.length; i++)
        {
            if (i != 0) buffy.append(" ");
            buffy.append(arg[i]);
        }
        
        return buffy.toString();
    }    
    
    /**
     * Run (execute) the process
     */
    public void run(int syncMode) throws ScapaProcessException
    {
        try
        {
            // Run the process
        	Process process;
        	
        	File wd = dir;

        	if (wd != null && wd.getPath().trim().length() == 0)
    			wd = null;
        	
        	if (wd == null || wd.isDirectory())
        	{
        		if (wd == null || wd.exists())
        		{
		        	if (arg.length == 1)
		        		process = Runtime.getRuntime().exec(arg[0], null, wd);
		        	else
		        		process = Runtime.getRuntime().exec(arg, null, wd);
		            
		            // Start threads to suck the bytes out of the stderr
		            // and stdout. If you don't do this, Windows will hang.
		            InputStream processOut = process.getInputStream();
		            InputStream processErr = process.getErrorStream();
		            
		            MonitorInputStreamThread outThread = new MonitorInputStreamThread(processOut);
		            if (pout != null)
		            	outThread.stream = pout;
		            outThread.start();
		            
		            MonitorInputStreamThread errThread = new MonitorInputStreamThread(processErr);
		            if (perr != null)
		            	errThread.stream = perr;
		            errThread.start();            
		        
		            if (syncMode > SYNC_MODE_LAUNCH)
		            {
			            // Wait for the process to complete and get return value
			            returnCode = process.waitFor();
			            
			            if (syncMode > SYNC_MODE_EXIT)
			            {
				            // Wait for stdout monitor threads to complete
				            outThread.join();
				            errThread.join();
				            
				            output = outThread.getResults();
				            error = errThread.getResults();
			            }
		            }
        		}
            	else
            		throw new ScapaProcessException("Non-existant working directory:[" + wd.getPath() + "]");
        	}
        	else
        		throw new ScapaProcessException("Invalid working directory:[" + wd.getPath() + "]");
        }
        catch (Exception e)
        {
        	String msg = "Command:[" + getArgsString() + "], Exception:[" + e.getClass().getName() + "], Message:[" + e.getMessage() + "]";
        	
        	// There's sometimes a system (windows) error code at the end of the message of the IOException, be nice to get the corresponding system error message, if possible...
        	int index = 0;
        	String err = e.getMessage();
        	
        	if ((index = err.indexOf(" error=")) > 0)
        	{
        		err = err.substring(index + 7);
        		
        		try
        		{
        			int errCode = Integer.parseInt(err);
        			
        			err = Utilities.getWindowsErrorMessage(errCode).trim();
        			
        			msg += ", System Error " + errCode + ":[" + err + "]";
        		}
        		catch (Exception ee){}
        	}
       		
        	throw new ScapaProcessException(msg);
        }
    }
    
    public int getReturnCode()
    {
        return returnCode;
    }    
    
    public String getOutput()
    {
        return output;
    }
    
    public String getError()
    {
        return error;
    }    
    
    /**
     * This Thread object keeps reading an InputStream until it finishes, writing what
     * it reads into a StringWriter.
     * What has been written into the StringWriter can be accessed by calling getResults().
     */
    private class MonitorInputStreamThread extends Thread 
    {
        private Reader reader;
        private StringWriter results;
        OutputStream stream;

        public MonitorInputStreamThread(InputStream in) 
        {
			reader = new InputStreamReader(new BufferedInputStream(in));
            if (stream == null) {
            	results = new StringWriter();
            }
            setDaemon(true);
        }

        public void run() 
        {
            try
            {
                int c;
                
                while ((c = reader.read()) != -1) 
                {
                	if (stream == null)
                	{
	                    results.write(c);
                	}
                	else
                	{
                		stream.write(c);
                		stream.flush();
                	}
                }
            }
            catch (IOException ioe) 
            {
                ioe.printStackTrace(System.out);
            }
        }

        public String getResults()
        {
            return results.toString();
        }    
    }
}