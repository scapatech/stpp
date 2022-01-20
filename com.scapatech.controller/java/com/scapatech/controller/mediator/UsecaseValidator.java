package com.scapatech.controller.mediator;

import java.util.Hashtable;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * The Document Type Definition (DTD) file application.dtd defines how the syntax of
 * all .task files should look.  However, it is possible for a usecase
 * document to be valid in the DTD sense but still be invalid for use by TaskBench
 * and TestBench.  This class catches those differences.  It therefore provides
 * a level of checking beyond that supplied by the DTD.  This class also checks
 * that the calls in the .task file are mirrored correctly by procedures in the
 * application document
 *
 * @author Ian Hunter
 * @version 1.0
 * @since 17 October 2000
 * @see UsecaseValidator
 */
public class UsecaseValidator
{
    private Document usecase;
    private Document application;
    private StringBuffer error = new StringBuffer();
    private Hashtable procedures = new Hashtable();
    
    /**
     * Standard constructors.  Takes as input the usecase and application documents
     * to be compared
     *
     * @param use The usecase document
     * @param app The application document
     */
    public UsecaseValidator(Document use, Document app)
    {
        usecase = use;
        application = app;
    }
    
//    &lt;&gt;
    
    /**
     * Checks that the application attribute of the &lt;usecase&gt; element of 
     * the usecase document is the same as the name attribute of the &lt;application&gt;
     * element of the application document <br>
     * It then puts the &lt;procedure&gt; elements of the application document into
     * a hashtable
     *
     * @return If the attributes of the &lt;usecase&gt; and &lt;application&gt;
     * elements are the same
     */
    private boolean checkApplication()
    {
        Element use = usecase.getDocumentElement();
        Element app = application.getDocumentElement();
        
        String usename = use.getAttribute( "application" );
        String appname = app.getAttribute( "name" );
        // as currently stands, the above two must be identical,
        // but we'll check anyway, just in case wrong application xml
        // has been passed in
        if (! usename.equals( appname ) )
        {
            error.append(MediatorStrings.getString("USECASE_VAL_ERR_APP_NAME") + usename );
            error.append(MediatorStrings.getString("USECASE_VAL_ERR_APP_NAME1"));
            error.append( appname + ")\n" );
            return false;
        }       

        NodeList procedureList = app.getElementsByTagName( "procedure" );
        int procsCount = procedureList.getLength();
        for (int i=0; i<procsCount; i++)
        {
            Element procedure = (Element) procedureList.item( i );
            procedures.put( procedure.getAttribute("name"), procedure );
		}

        return true;
    }
    
    /** 
     * Goes through all the &lt;call&gt; elements in the usecase document
     * and calls checkProcedure() on them
     *
     * @return Returns true if every &lt;call&gt; returns true from callProcedure()
     */
    private boolean checkProcedures()
    {
        Element base = usecase.getDocumentElement();

		NodeList callList = base.getElementsByTagName( "call" );
		int listSize = callList.getLength();

		for (int i = 0; i < listSize; i++)
		{
	    	Element call = (Element) callList.item(i);
		    
	    	if (! checkProcedure(call))
	    	{
				return false;
	    	}
		}
        
        return true;
    }
    
    /** 
     * Checks the given &lt;call&gt; against the application document.  These checks
     * are - <br>
     * 1 That the call has a non-empty procedure attribute <br>
     * 2 That the procedure attribute of the &lt;call&gt; element matches a &lt;name&gt;
     * attribute of one of the &lt;procedure&gt; elements in the application document <br>
     * 3 That the number of &lt;data&gt; elements in the &lt;call&gt; match the number
     * of &lt;argument&gt; elements in the &lt;procedure&gt; <br>
     * 4 That each &lt;data&gt; element in the call matches the associated 
     * &lt;argument&gt; element in the application document.  This is done by calling
     * checkArgument()
     *  
     * @param call A &lt;call&gt; elements from the usecase document
     * @return If &lt;call&gt; element correctly matches against the application document
     */
    private boolean checkProcedure( Element call )
    {
        String procedureName = call.getAttribute( "procedure" );
        
        // check procedure exists and has a non-empty string value
        if ( procedureName.equals("") )
        {
            error.append(MediatorStrings.getString("USECASE_VAL_ERR_CALL_NOT_PROC_NAME")+"\n");
            return false;
        }
        
		Element procedure = (Element) procedures.get( procedureName );

		if (procedure != null)
		{
            	// check both usecase and application have the same number of tags as children
            	NodeList useNL = call.getElementsByTagName( "argument" );
            	NodeList appNL = procedure.getElementsByTagName( "data" );

        	if ( appNL.getLength() == useNL.getLength() )
	    	{
				for (int i=0; i<useNL.getLength(); i++)
				{
		    		if (! checkArgument(procedureName, (Element) useNL.item( i ), (Element) appNL.item( i )))
		    		{
						return false;
		    		}
				}
	    	}
	    	else
        	{
            	error.append( procedureName + " "+ MediatorStrings.getString("USECASE_VAL_ERR_DIFF_CHILD") +
            	useNL.getLength() + " and " + appNL.getLength() + ")\n" );
            	return false;
        	}
		}
		else
		{
        	error.append(MediatorStrings.getString("USECASE_VAL_ERR_CANT_FIND_MATCH") + procedureName + "\"\n" );    
        	return false;
		}

        return true;
	}
    
    /**
     * Checks that the number of &lt;in&gt; and &lt;out&gt; elements children of the
     * &lt;call&gt; element matches that declared in the intent attribute of the
     * &lt;argument&gt; element
     *
     * @param procedureName The name of the current call/procedure
     * @param actual The &lt;call&gt; element being checked
     * @param formal The &lt;argument&gt; element being checked against
     * @return If the &lt;call&gt; element is correctly defined by the &lt;argument&gt;
     * element
     */
    private boolean checkArgument(String procedureName, Element actual, Element formal)
    {
		NodeList nlIn = actual.getElementsByTagName( "in" );
		NodeList nlOut = actual.getElementsByTagName( "out" );
		String intent = formal.getAttribute( "intent" );
	            
		if ( intent.equals( "in" ) )
		{
	    	if ( (nlIn.getLength() != 1) || (nlOut.getLength() != 0) )
	    	{
				//error.append( procedureName + " argument " + " -  " + nlIn.getLength() + " in " +
			    		//nlOut.getLength() + " out.  Should be 1 in 0 out\n");
				error.append( procedureName +" "+ MediatorStrings.getString("USECASE_VAL_ERR_ARGUMENT")+" " + " -  " + nlIn.getLength() +" "+ MediatorStrings.getString("USECASE_VAL_ERR_IN")+" " +
			    		nlOut.getLength() +" "+ MediatorStrings.getString("USECASE_VAL_ERR_OUT_SHOULD_BE1")+"\n");
				return false;
	    	}
		}
		else if ( intent.equals( "out" ) )
		{
	    	if ( (nlIn.getLength() != 0) || (nlOut.getLength() != 1) )
	    	{
				//error.append( procedureName + " argument " + " -  " + nlIn.getLength() + " in " +
			    		//nlOut.getLength() + " out.  Should be 0 in 1 out\n");
				error.append( procedureName +" "+MediatorStrings.getString("USECASE_VAL_ERR_ARGUMENT")+" " + " -  " + nlIn.getLength() +" "+ MediatorStrings.getString("USECASE_VAL_ERR_IN")+" " +
			    		nlOut.getLength() +" "+ MediatorStrings.getString("USECASE_VAL_ERR_OUT_SHOULD_BE0") +"\n");
				return false;
	    	}
		}
		else if ( intent.equals( "inout" ) )
		{
	    	if ( (nlIn.getLength() != 1) || (nlOut.getLength() != 1) )
	    	{
				//error.append( procedureName + " argument " + " -  " + nlIn.getLength() + " in " +
			    		//nlOut.getLength() + " out.  Should be 1 in 1 out\n");
				error.append( procedureName +" "+ MediatorStrings.getString("USECASE_VAL_ERR_ARGUMENT")+" " + " -  " + nlIn.getLength() +" "+ MediatorStrings.getString("USECASE_VAL_ERR_IN")+" " +
			    		nlOut.getLength() +" "+ MediatorStrings.getString("USECASE_VAL_ERR_OUT_SHOULD_BE1_IN1")+"\n");
				return false;
	    	}
		}

		return true;
    }

	/**
	 * If validation has failed, then the error message is stored in a StringBuffer
	 * This function returns this
	 *
	 * @return A StringBuffer containing an error message
	 */
    public StringBuffer getError()
    {
        return error;
    }
    
    /** 
     * Main entry point for validation
     *
     * @return True if the usecase document is valid against that defined by the
     * application document
     */
    public boolean validate()
    {
        if (! checkApplication())
        {
            return false;
        }
        
        if (! checkProcedures())
        {
            return false;    
        }

		return true;
    }
}
