package com.scapatech.controller.mediator;

import org.w3c.dom.*;
import java.util.*;

/**
 * This class holds information about calls identified from a dom tree as being
 * part of the same user session.  
 */
public class DiscreteSession
{
    /**
     * These are the &lt;call&gt; Elements identified as being part of this sequence
     */
    protected ArrayList   calls = new ArrayList();
    
    /**
     * These a hashtable of handles currently active as the DiscreteSession is built up
     */
    protected Hashtable	activeIdentifiers = new Hashtable();
    
    /**
     * We have five different types of discrete sessions.<br />
     *
     * TYPE 1 - A session with nothing but termination information</br />
     * TYPE 2 - A session with some useful calls, but no initialisation</br />
     * TYPE 3 - A session with initialisation information, but no termination</br />
     * TYPE 4 - A session with useful calls, but neither initialisation or termination</br />
     * TYPE 5 - A session with both initialisation and termination, either with or
     * without further call </br />
     */
    protected short		type;
    
    /**
     * This is true if the sequence starts with an EssInit or EssGInit, and false 
     * otherwise
     */
    protected boolean		startsProperly;
    
    /**
     * This is a convenience list of keys used to identify this sequence ie
     * "ESS_GHANDLE_BEEFFEED" or "ESS_HCTX_CAFEBABE".  This is used for debugging
     */
    protected Hashtable	keys  = new Hashtable();
    
    public static short TYPE_1 = 0;
    public static short TYPE_2 = 1;
    public static short TYPE_3 = 2;
    public static short TYPE_4 = 3;
    public static short TYPE_5 = 4;
    
    public DiscreteSession()
    {
    }
    
    /**
     * Adds the name of an active handle
     */
    public void addActiveIdentifier( String id )
    {
    	activeIdentifiers.put( id, id );
    }
    
    /**
     * Add a call to the session
     */
    public void addCall( Element call )
    {
        calls.add( call );   
    }
    
    /**
     * Displays calls names to the blackscreen
     */
    public void display()
    {
    	Enumeration enumeration = keys.keys();
    	while ( enumeration.hasMoreElements() )
    	{
    		String str = (String) enumeration.nextElement();
    		//System.out.println( "\t\"" + str + "\"" );
    	}
    	
    	for ( int i=0; i<calls.size(); i++ )
    	{
    		Element call = (Element) calls.get( i );
    		String callProcedure = call.getAttribute( "procedure" );
    		//System.out.println( "\t\t" + callProcedure );
    	}
    	//System.out.println( "" );
    }
    
    /**
     * Adds a key String
     *
     * @param key A String used as a key in compiling this session
     */
    public void addKey( String key )
    {
    	keys.put( key, key );
    }
    
    public Hashtable getActiveIdentifiers()
    {
    	return activeIdentifiers;
    }
    
    /**
     * Gets the calls identified for this user session
     */
    public List getCalls()
    {
    	return calls;
    }
    
    /**
     * Works out which type this DiscreteSession is
     */
    public short getType()
    {
    	return 0;
    }
    
    /**
     * Returns true if the DiscreteSession starts correctly, and
     * false otherwise
     *
     * @return true if the DiscreteSession starts correctly, and
     * false otherwise
     */
    public boolean getStartsProperly()
    {
    	return startsProperly;
    }
    
    /**
     * Removes an identified handle from the currently active list
     */
    public void removeActiveIdentifier( String id )
    {
    	activeIdentifiers.remove( id );
    }
    
    /**
     * Set this to true if the DiscreteSession has started correctly
     * 
     * @param sp true if the session starts correctly, false 
     * otherwise
     */
    public void setStartsProperly( boolean sp )
    {
    	startsProperly = sp;
    }
 
    /**
     * Returns true if this DiscreteSessions starts with an EssInit or EssGInit, and
     * false otherwise
     *
     * @return true if this DiscreteSession starts properly, false otherwise
     */
    public boolean isRecommended() 
    {
        return startsProperly;    
    }
    
}