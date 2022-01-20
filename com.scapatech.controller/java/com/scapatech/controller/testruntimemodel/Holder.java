package com.scapatech.controller.testruntimemodel;

import com.scapatech.controller.testruntimemodel.exceptions.CompileException;


/**
 * The purpose of a <code>Holder</code> is to translate a persisted
 * usecase (e.g. a .task file in xml format) into the appropriate
 * Scapa Engine Assembler (.sea format) fragments ready to be included
 * in a complete engine program in .sea format. This abstract class
 * provides the fragment containers (StringBuffers) necessary for any
 * format-specific concrete subclass to use.
 */

public abstract class Holder extends java.lang.Object
{
    // Convenient variable holding a line terminator
    public static final String LINE_TERM = "\r\n";
    
    /*  The <code>environment</code> .sea fragment describes the application
        whose use the usecase represents, and the extent thereof (i.e. it lists
        the entry points into the application referenced by the usecase) */
    protected StringBuffer environment = new StringBuffer();
    
    /*  The <code>constants</code> .sea fragment describes the complete set
        of constants used by the usecase */
    protected StringBuffer constants = new StringBuffer();
    
    /*  The <code>variables</code> .sea fragment describes the complete set
        of variables used by the usecase */
    protected StringBuffer variables = new StringBuffer();
    
    /*  The <code>initialise</code> .sea fragment describes the initialise
        section of the usecase. Each virtual user performs its initialise
        section once at the start of a test run */
    protected StringBuffer initialise = new StringBuffer();
    
    /*  The <code>execute</code> .sea fragment describes the execute section
        of the usecase. Each virtual user performs its execute section repeatedly
        throughout the test run in accordance with the launch sequence controlled
        by the user */
    protected StringBuffer execute = new StringBuffer();
    
    /*  The <code>finalise</code> .sea fragment describes the finalise
        section of the usecase. Each virtual user performs its finalise
        section once at the end of a test run */
    protected StringBuffer finalise = new StringBuffer();
    
    /*  A way for the TestBench programmer to specify that no actual application
        calls are made at runtime. If true, then, at compilation time, each 
        application call will be replaced with a wee sleep of the same duration
        as the captured call time */
    protected boolean dummy = false;

    /**
     * Set the <code>dummy</code> variable
     * @param dummy if true then all application calls will be compiled into
     * small idle periods instead of real application calls
     */
    public void setDummy(boolean dummy)
    {
      this.dummy = dummy;
    }

    /**
     * @return true if all application calls will be compiled into
     * small idle periods instead of real application calls
     */
    public boolean getDummy()
    {
      return dummy;
    }

    /**
     * Compile the underlying persisted usecase into its .sea fragments
     */
    public abstract void compile(String name, String source) throws CompileException;
    
    /**
     * @return the <code>environment</code> .sea fragment
     */
    public String getEnvironment()
    {
        return environment.toString();
    }
    
    /**
     * @return the <code>constants</code> .sea fragment
     */
    public String getConstants()
    {
        return constants.toString();
    }
    
    /**
     * @return the <code>variables</code> .sea fragment
     */
    public String getVariables()
    {
        return variables.toString();
    }
    
    /**
     * @return the <code>initialise</code> .sea fragment
     */
    public String getInitialise()
    {
        return initialise.toString();
        
    }
    
    /**
     * @return the <code>execute</code> .sea fragment
     */
    public String getExecute()
    {
        return execute.toString();
    }
    
    /**
     * @return the <code>finalise</code> .sea fragment
     */
    public String getFinalise()
    {
        return finalise.toString();
    }    
}
