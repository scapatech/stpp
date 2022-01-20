package com.scapatech.controller.mediator;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 *
 *	NOTE THAT THIS CLASS HAS BEEN MODIFIED FOR USE WITH TASK LANGUAGE 2.0.
 *	NESTED "<in>" NODES HAVE BEEN REPLACED BY "<string>" NODES. "<context>"
 *	NODES HAVE BEEN REPLACED BY "<complex>" NODES. VARIABLE ARGUMENT FUNCTIONS
 *	ARE ALLOWED.
 *	THE javadoc COMMENTS IN THIS CLASS HAVE NOT BEEN FULLY MODIFIED TO TAKE
 *	THESE CHANGES INTO ACCOUNT.
 *
 *
 *
 * <code>RewriteProcessor</code> is one of a number of processor classes that
 * will transform a usecase into a format which will enable further editing,
 * customisation and eventually generalisation of it. 
 * <code>RewriteProcessor</code> implements the <code>MediatorInvoker</code>
 * interface which extends the <code>DomManipulator</code> interface. The 
 * implementation of the methods provided by the latter allows 
 * <code>RewriteProcessor</code> to access and change a usecase while 
 * <code>MediatorInvoker</code> provides the interface which allows to 
 * invoke any class implementing it to be invoked through <code>InvokeButton</code>
 * in the TaskBench GUI (using <code>MediatorInvokeController</code> and
 * <code>MediatorFactory</code>). 
 * <br>
 * Strictly speaking <code>RewriteProcessor</code> does not actually rewrite 
 * the usecase but identifies appropriate "rewriters" and calls them on the
 * usecase elements that require rewriting. These rewriters then parse and
 * split the textual content of API "call" elements each of which is associated 
 * with a "procedure" element in the application document. The following example
 * will illustrate the functionality of the rewriter. After a capture the 
 * usecase file might contain the following lines of code which are a
 * representation of an API call.
 *
 *
 *
 *
 *
 *
 *
 *
 *
 *
 *
 * <pre>
 * &lt;call procedure="EssGBeginRetrieve" duration="41" return="0"&gt;
 *   &lt;data&gt;
 *     &lt;in&gt;"027448b0"&lt;/in&gt;
 *   &lt;/data&gt;
 *   &lt;data&gt;
 *     &lt;in&gt;"0"&lt;/in&gt;
 *   &lt;/data&gt;
 *   &lt;data&gt;
 *     &lt;in&gt;"{0,0,12,2}"&lt;/in&gt;
 *   &lt;/data&gt;
 *   <b>&lt;data&gt;
 *     &lt;in&gt;"[[{BLANK},{MEMBER,\"Diet Cream\"}],[{BLANK},{MEMBER,\"Variance %\"}]]"&lt;/in&gt;
 *   &lt;/data&gt;</b>
 * &lt;/call&gt;
 * </pre>
 *
 * After the <code>RewriteProcessor</code> has been run (by calling its <code>execute
 * </code> method) this part of the usecase will look like this:
 *
 * <pre>
 * &lt;call procedure="EssGBeginRetrieve" duration="41" return="0"&gt;
 *   &lt;data&gt;
 *     &lt;in&gt;"027448b0"&lt;/in&gt;
 *   &lt;/data&gt;
 *   &lt;data&gt;
 *     &lt;in&gt;"0"&lt;/in&gt;
 *   &lt;/data&gt;
 *   &lt;data&gt;
 *     &lt;in&gt;"{0,0,12,2}"&lt;/in&gt;
 *   &lt;/data&gt;
 *   <b>&lt;data&gt;
 *     &lt;in&gt;"[[{BLANK},{MEMBER,\""
 *       &lt;in context="ESS_MEMBER_NAME"&gt;"Diet Cream"&lt;/in&gt;"\"}],[{BLANK},{MEMBER,\""
 *       &lt;in context="ESS_MEMBER_NAME"&gt;"Variance %"&lt;/in&gt;"\"}],[{BLANK},{MEMBER,\""
 *     &lt;/in&gt;
 *   &lt;/data&gt;</b>
 * &lt;/call&gt;
 * </pre>
 *
 * In order to understand how the <code>RewriteProcessor</code> transforms this code
 * we have to consider the following excerpt from the application document (in this
 * case for Essbase since the capture is of that type):
 * 
 * <pre>
 * &lt;<b>context name="ESSG_HGRID"</b>  type="opaque"&gt;
 *   &lt;describe&gt;"Grid Context Handle"&lt;/describe&gt;
 * &lt;/context&gt;
 * 
 * ...
 *
 * &lt;<b>context name="ESS_DATA_GRID_STRING"</b> type="string" <b>option="rewriter" rewriter="org.eclipse.hyades.scapa.mediator.essbase.SimpleQueryRewriter"</b>&gt;
 *   &lt;describe&gt;"Data Grid String"&lt;/describe&gt;
 * &lt;/context&gt;
 *
 * ...  
 *
 * &lt;<b>procedure name="EssGBeginRetrieve"</b> method="172" detail="standard"&gt;
 *   <b>&lt;argument context="ESSG_HGRID" type="context"&gt;
 *     &lt;describe&gt;"Grid Context Handle"&lt;/describe&gt;
 *   &lt;/argument&gt;</b>
 *   &lt;argument type="int"&gt;
 *     &lt;describe&gt;"Options"&lt;/describe&gt;
 *   &lt;/argument&gt;
 *   &lt;argument type="string"&gt;
 *     &lt;describe&gt;"Range"&lt;/describe&gt;
 *   &lt;/argument&gt;<b>
 *   &lt;argument type="context" context="ESS_DATA_GRID_STRING" detail="standard" formatter="org.eclipse.hyades.scapa.mediator.essbase.GridFormatter"&gt;
 *     &lt;describe&gt;"Data"&lt;/describe&gt;
 *   &lt;/argument&gt;</b>
 * &lt;/procedure&gt;
 * </pre>
 *
 * The <code>RewriteProcessor</code> scans the the usecase for all "call" elements
 * some of which might have to be rewritten. In order for the usecase to be valid
 * and the <code>RewriteProcessor</code> to terminate successfully for every "call"
 * element there has to be a corresponding "procedure" element in the application
 * document. A "call" element can be mapped onto a "procedure" element if there
 * "procedure" and "name" attribute values are equal and the number of their "data"
 * and "argument" elements is equal as well. If this condition does not hold the
 * <code>RewriteProcessor</code> will abort its execution.
 * <BR>
 * If a mapping can be established the processor test for each "data"/"argument" pair
 * wether the "argument" element's type attribute has the value "context". If this is 
 * the case "argument" element's context attribute value will be determined and the 
 * matching "context" element be retrieved. 
 * <BR>
 * In the next step the processor will test wether the "argument" element's option
 * attribute has a value of "rewriter". If this is the case the elements 
 * rewriter attribute value will be retrieved, which should be a fully qualified
 * class name specifying a rewriter that should be applied to the corresponding 
 * "data" element (in our example this is 
 * <code>org.eclipse.hyades.scapa.mediator.essbase.SimpleQueryRewriter</code>). 
 * <BR>
 * In further steps the processor will determine wether the "data" element is of
 * type "in", "out" or "inout" and check its validity. The following conditions 
 * have to hold in order for a "data" element to be valid:
 * <ul>
 * <li>a &lt;data&gt; tag can only enclose one &lt;in&gt; tag, but
 *     &lt;in&gt; tags can be nested</li>
 * <li>"out" arguments can not be nested</li>
 * <li>a &lt;data&gt; tag can enclose <b>one</b> &lt;in&gt; and <b>one</b> 
 *     &lt;out&gt; tag; in this case the argument is of type "inout" </li>
 * </ul>
 * Finally, if all of these conditions hold the <code>RewriteProcessor</code> will
 * create the appropriate rewriter class based on the retrieved class name
 * and call this rewriter's rewrite method thus transforming the usecase. In our 
 * example the appropriate rewriter will extract the "member names" from the 
 * captured string and create an "in" element for each of those.
 *
 *
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.EquivalenceProcessor 
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.PreferenceProcessor
 * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker
 * @see com.scapatech.controller.mediator.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.Rewriter
 * @see org.eclipse.hyades.scapa.mediator.InvokeButton
 * @see org.eclipse.hyades.scapa.mediator.MediatorInvokeController
 * @see com.scapatech.testeditor.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorFactory
 *
 *	@author 	Steven McGovern etc.. 
 *	@version 	2.0, 01/30/03
 */
public class RewriteProcessor implements IMediator
{
    Document application;
    Document usecase;
    Element declare = null;
    Element execute = null;

    DomCentral domCentral;
    String[] parameters;
    Displayer displayer;

    final static String DECLARE   = "declare";
    final static String EXECUTE   = "execute";
    final static String NAME      = "name";
    final static String PARAMETER = "parameter";
    final static String VALUE     = "value";
    final static String VARIABLE  = "variable";
    final static String TRUE      = "yes";
    final static String FALSE     = "no";
    final static String GROUP     = "group";

	//TaskLanguage1.0    
	//final static String CONTEXT   = "context";

    final static String PROCEDURE = "procedure";
    final static String FORMAL    = "argument";
    final static String TYPE      = "type";
    final static String INTENT    = "intent";
    final static String CALL      = "call";
    final static String ACTUAL    = "data";
    final static String IN        = "in";
    final static String OUT       = "out";
    final static String INOUT     = "inout";
    final static String OPTION    = "option";
    final static String REWRITER  = "rewriter";
    
    //TaskLanguage1.0
	//private Hashtable contextHash;

    //private Hashtable procedureHash;
    private boolean	abandon = false;


    /**
     * Creates an instance of <code>RewriteProcessor</code>. Call the 
     * <code>execute</code> method of this class to initiate the rewrite
     * process.
     *
     * @see #execute
     */
    public RewriteProcessor()
    {
    }
    
    
    // use description from MediatorInvoker
    public void abandon()
    {
    	abandon = true;
    }


    /**
     * The application document has "invoke" elements which can enclose any number
     * of "mediator" and/or "collator" elements which in turn can enclose any 
     * number of "parameter" elements whose textual content represents information
     * that should be passed to this class. The argument of this method is an
     * array representing the content of this "parameter" elements. What this
     * parameters are and what they are used for is entirely up to the
     * developer implementing this class.
     * <br>
     * NOTE that in the current implementation of this class this array will be 
     * empty. 
     *
     * @param parameters an array of parameters to be used by this class 
     */
    public void setParameters(String [] parameters)
    {
    	this.parameters = parameters;
    }
    
    
    // use description from MediatorInvoker
    public void setDisplayer( Displayer input )
    {
        displayer = input;
    }

    // use description from MediatorInvoker
    public void display( Document usecase )
    {
    }
    
    
    // use description from MediatorInvoker
    public boolean hasLock()
    {
        return true;   
    }
    
    
    // use description from MediatorInvoker
    public void freeze()
    {
    }
    
    
    // use description from MediatorInvoker
    public void unfreeze()
    {
    }
    
    
    // use description from MediatorInvoker
    public void setDomCentral( DomCentral input ) throws MediatorDomException
    {
        domCentral = input;
	    domCentral.addDomManipulator( this );   
    }
    
    
    // use description from MediatorInvoker
    public void setLock( boolean input )
    {
    }
    
    
    /**
     * The main method of this class. See above for a description of the process
     * this method sets into motion. Before calling this method the <code>
     * setDomCentral, setDisplayer, setParameters</code> methods have to be 
     * called in order to give this class access to the current usecase, the
     * displayer and provide required parameters. 
     *
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if the current usecase has more than one "declare" or "execute"
     *            element or if any of the methods called in this method throws
     *            this exception
     * @exception java.lang.NullPointerException 
     *            usually if no <code>DomCentral</code> has been set using 
     *            <code>setDomCentral</code> 
     */
    public void execute() 
    	throws MediatorDomException, NullPointerException 
    {    	    	
        try {
           domCentral.requestLock( this );
	       application = domCentral.getApplication();
	       usecase = domCentral.getUsecase(this);
	    } catch(NullPointerException ex) {
	       throw new NullPointerException(MediatorStrings.getString("GENERIC_NULL_PT_EXCP_REWRITE_PROC"));
	    }

        NodeList declareList = usecase.getDocumentElement().getElementsByTagName(DECLARE);
        
        // after capture the usecase should contain exactly one (an empty) "declare"
        // element; if there is none or more then one the usecase is not valid (???)
        if (! (declareList.getLength() == 1))
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_FIND_ZERO_DEC"));
        }
        
        declare = (Element) declareList.item(0);
        declareList = null;  //reset declare list

        NodeList executeList = usecase.getDocumentElement().getElementsByTagName(EXECUTE);

        // the usecase should contain exactly one "execute"
        // element; if there is none or more then one the usecase is not valid (???)
        if (! (executeList.getLength() == 1))
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_FIND_ZERO_EXEC"));
        }
        
        execute = (Element) executeList.item(0);
        executeList = null; // reset execute list

        //TaskLanguage1.0
		// start the scratchpad
		//startScratchpad();

	    // scan the invocations (calls)
	    scanInvocations();

		//TaskLanguage1.0
		// clean the scratchpad
		//cleanScratchpad();
        
        domCentral.setChanged( true );
        domCentral.releaseLockWithUpdate( this );
        domCentral.removeDomManipulator( this );
    }


//TaskLanguage1.0
    /** 
     * Initialises two hash tables based on the elements in the application.xml:
     * a context table with the value of a context element's name attribute as 
     * the key and the context element as the associated value; a procedure table
     * with the value of the procedure element's name attribute plus the number 
     * of its children being argument elements as the key and the procedure
     * element as the associated value.
     * The latter table will be retrieved from DomCentral.
     *
     * @see org.eclipse.hyades.scapa.mediator.DomCentral
     */
/*
    private void startScratchpad() //throws MediatorDomException
    {
	    // init the contextHash
	    contextHash = new Hashtable();

	    NodeList contextList = application.getDocumentElement().getElementsByTagName(CONTEXT);


	    for (int i = 0; i < contextList.getLength(); i++)
	    {
	        Element context = (Element) contextList.item(i);

	        contextHash.put(context.getAttribute(NAME), context);
	    }

	    // init the procedureHash; use the procedureHash in DomCentral
	    //procedureHash = this.domCentral.getProcedureHashtable();	    
	    //
	    //procedureHash = new Hashtable();
	    //NodeList procedureList = application.getDocumentElement().getElementsByTagName(PROCEDURE);
	    //for (int i = 0; i < procedureList.getLength(); i++)
	    //{
	    //    Element procedure = (Element) procedureList.item(i);
	    //    procedureHash.put(procedure.getAttribute(NAME), procedure);
	    //}
	    //
    }
*/


//TaskLanguage1.0
    /**
     * Clears the procedure and context hash tables by setting them to null.
     */
/*
    private void cleanScratchpad() //throws MediatorDomException
    {
	    //procedureHash = null;
	    contextHash = null;
    }
*/


    /**
     * Retrieves a list of all "call" elements from the current usecase and
     * tries to find a matching "procedure" element in the procedure hash table.
     * The key to be used for retrieval is composed of the "call" elements 
     * value of its procedure attribute plus the number of its "data" elements.
     * If no matching entry can be found in the procedure hash table the 
     * <code>RewriteProcessor</code> will throw a <code>MediatorDomException</code>.
     * The <code>RewriteProcessor</code>'s will successfully terminate if and 
     * only if for each "call" element a matching "procedure" element can be found.
     * Otherwise the execution will be aborted and the usecase be restored to 
     * its original state.
     * For every match the matching procedure will be continued by calling
     * <code>scanInvocation</code>.
     *
     * @see #scanInvocation
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if for any "call" element in the usecase no matching "procedure"
     *            element can be found in the application document
     */
    private void scanInvocations() throws MediatorDomException
    {    	    	
	    String procedureKey;
	    
	    NodeList invocationList = usecase.getDocumentElement().getElementsByTagName(CALL);
        int callsCount = invocationList.getLength();
        
	    for (int i = 0; i < callsCount; i++)
	    {
	        Element invocation = (Element) invocationList.item(i);	        
	        
            // find the procedure in the procedureHash for which the value of its
            // name attribute and the number of arguments is equal to that of the 
            // call elements procedure attribute
            /*
            procedureKey =  invocation.getAttribute(PROCEDURE)
                          + invocation.getElementsByTagName(ACTUAL).getLength();
	        Element procedure = findProcedure(procedureKey);
	        */
	        Element procedure = findProcedure(invocation);
	        
	        // no matching procedure found
	        if (procedure == null)
	        {   
              	domCentral.releaseLockWithoutUpdate( this );
            	domCentral.removeDomManipulator( this );
                throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_CANT_FIND_PROCE"));
	        }

            // found matching procedure, go on scanning the arguments
	        scanInvocation(invocation, procedure);
	    }
    }


    /**
     * Tests wether the "call" and "procedure" <code>Elements</code> provided
     * as arguments of this method have the same number of child <code>Elements</code>
     * (which are "data" and "argument" respectively). If this test succeeds
     * each associated pair of children will be further compared by calling
     * <code>scanArgument</code>. Otherwise the execution will be aborted 
     * and the usecase be restored to its original state.
     *
     * @see #scanInvocations
     * @see #scanArgument
     * @param invocation a "call" element retrieved from the current usecase
     * @param procedure a "procedure" element retrieved from the application
     *        document
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if <code>invocation</code> and <code>procedure</code> do
     *            not have the same number of child elements or if an exception
     *            is thrown during the call to <code>scanArgument</code>
     */
    private void scanInvocation(Element invocation, Element procedure) throws MediatorDomException
    {
    	//
        // get list of "data" elements in the currently scanned "call" element
        //
	    NodeList actualList = invocation.getElementsByTagName(ACTUAL);
	    
	    //
        // get list of "argument" elements in the currently scanned "procedure" element
        //
	    NodeList formalList = procedure.getElementsByTagName(FORMAL);

		//
        //1.	make sure that the usecase contains all the required arguments and
        //		if not, throw an exception.
        //
        //2.	if the "<procedure argLength="fixed">" and there are more than the
        //		required arguments, throw an exception.
        //
        int datas = actualList.getLength();
        int args = formalList.getLength();
        String varArgs = procedure.getAttribute("argLength");
                
        if( (datas<args) || ((datas>args) && varArgs.equals("fixed")) )
        {
        	domCentral.releaseLockWithoutUpdate( this );
			domCentral.removeDomManipulator( this );
			String err_msg = MediatorStrings.getString("REWRITE_PROC_ERR_MSG_FIND_MIS_FORMAL_ACTUAL");
			throw new MediatorDomException(err_msg);
        }//if.                

		//TaskLanguage1.0        
		//if (! (actualList.getLength() == formalList.getLength()))
		//{
		//	domCentral.releaseLockWithoutUpdate( this );
		//	domCentral.removeDomManipulator( this );
		//	throw new MediatorDomException("RewriteProcessor finds mismatch between formal and actual arguments of procedure call");
		//}
	    

		//
        // for each pair of children of "call" and "procedure" compare them by
        // calling scanArgument
        //

		//TaskLanguage1.0        
		//for (int i = 0; i < formalList.getLength(); i++)
		int listSize = actualList.getLength();
		for (int i = 0; i < listSize; i++)
	    {
	    	
	        Element actual = (Element) actualList.item(i);
	        
			//TaskLanguage1.0
			//Element formal = (Element) formalList.item(i);
			
			//
			//if the "<procedure>" has a variable 'argLength' then there
			//may not be an "<argument>" element for the "<data>".
			//
			Element formal = null;
			if(i < args)
			{
				formal = (Element)formalList.item(i);
			}//if.

	        scanArgument(actual, formal);
	    }
    }

    /**
     * Tests if the "argument" element's type attribute is "context". If this is
     * the case the context associated with this "argument" is identified.
     * if this context has a rewriter associated with it its class name will
     * be retrieved and the intent of the "argument" element is determined which 
     * can be "in", "out" or "inout".
     * If the intent is
     * <UL>
     * <LI>"in": all "in" elements will be retrieved from the "data" element; the
     *     "in" element can be nested but the "data" element can only have one
     *     child element of type "in"; if the intent is "in" and no "in" element
     *     can be found a <code>MediatorDomException</code> will be thrown</LI> 
     * <LI>"out": all "out" elements will be retrieved from the "data" element;
     *     the "out" element can NOT be nested; if the intent is "out" and no "out"
     *     element can be found a <code>MediatorDomException</code> will be thrown</LI>
     * <LI>"inout": all "in" and "out" elements will be retrieved from the "data" 
     *     element; there must be exactly one "in" element, but it can be nested and
     *     there must be exactly one "out" element which must NOT be nested; if the 
     *     intent is "inout" and no "out" and/or no "in" element can be found a 
     *     <code>MediatorDomException</code> will be thrown</LI>
     * </UL>
     * If these conditions are met rewriteElement will be called.
     * 
     * @see #rewriteElement
     * @see #scanInvocation
     * @param actual a "data" element retrieved from the current usecase
     * @param formal an "argument" element retrieved from the application
     *        document
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            the number of "in" and "out" elements in the "data" element
     *            does not match the number expected for a particular intent
     *            or if rewriteElement throws this exception
     */
    private void scanArgument(Element actual, Element formal) throws MediatorDomException
    {
    	
		//TaskLanguage1.0
		//
		//we only have to "rewrite" elements of type "context"
		//if (formal.getAttribute(TYPE).equals(CONTEXT))
		//{	
		//	get the context element for the "argument" element
		//	String context = formal.getAttribute(CONTEXT);
		//	Element contextElement = findContext(context); 
		//

		//
		//get the 'type'.
		//
		String type = "";
		if(formal != null)
		{
			//
			//get the 'type' from the "<argument>".
			//
			type = formal.getAttribute("type");
		}
		else
		{
			//
			//get the 'type' from the "<data>".
			//
			type = domCentral.getTypeFromDataElement(actual);
		}//if/else.
		
		if(type.equals(""))
		{
			domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
        	String err_msg = MediatorStrings.getString("REWRITE_PROC_ERR_MSG_CANT_FIND_ARG_TYPE");
            throw new MediatorDomException(err_msg);
		}//if.
		
		//
		//get the Element for the primitive/complex type.
		//
		Element primitiveOrComplexEle = domCentral.getTypeHelper().getTypeElement(type);
		
		if(primitiveOrComplexEle==null)
		{
			domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
        	String err_msg = MediatorStrings.getString("REWRITE_PROC_ERR_MSG_CANT_FIND_ELE");
            throw new MediatorDomException(err_msg);
		}//if.
		

		//TaskLanguage1.0
		// if this context's option is of type "rewriter" 
		//if (contextElement.getAttribute(OPTION).equals(REWRITER))

		if(primitiveOrComplexEle.getAttribute(OPTION).equals(REWRITER))
	    {
	    	
			//TaskLanguage1.0
			// get the appropriate rewriter (the class name to be precise)
			//String rewriter = contextElement.getAttribute(REWRITER);
			
			String rewriter = primitiveOrComplexEle.getAttribute(REWRITER);
			

			//TaskLanguage1.0
			// get this arguments intent (can be in, out or inout)
			//String intent = formal.getAttribute(INTENT);

			String intent = "";
			if(formal != null)
			{
				//
				//get 'intent' from the "<argument>".
				//
				intent = formal.getAttribute(INTENT);
			}
			else
			{
				//
				//get the intent from the "<data>".
				//
				NodeList insList = actual.getElementsByTagName("in");
				if(insList.getLength() > 0)
				{
					intent = "in";
				}
				else
				{
					intent = "out";
				}//if/else.
			}//if/else.
			

			//
            // if the intent is in or inout and the "data" element has at least
            // one "in" child element then call rewriteElement
            // on the outermost "in" element; for this "data" element to be 
            // valid there can at most be one "in" element.
            //
	        if (intent.startsWith(IN))
	        { 
	            NodeList inList = actual.getElementsByTagName(IN);
	            
                if (! (inList.getLength() > 0))
                {
                	domCentral.releaseLockWithoutUpdate( this );
                	domCentral.removeDomManipulator( this );
                    throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_FIND_IN_NESS"));
                }//if.
	            
	            Element inElement = (Element) inList.item(0);

		        rewriteElement(rewriter, inElement);
	        }//if.


            // if the intent is out or inout and the "data" element has 
            // one "out" child element then call rewriteElement
            // on this "out" element; for this "data" element to be 
            // valid there can at most be one "out" element 
	        if (intent.endsWith(OUT))
	        {
	            NodeList outList = actual.getElementsByTagName(OUT);

                if (! (outList.getLength() > 0))
                {
                	domCentral.releaseLockWithoutUpdate( this );
                	domCentral.removeDomManipulator( this );
                    throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_FIND_OUT_NESS"));
                }//if.
	            
	            Element outElement = (Element) outList.item(0);

		        rewriteElement(rewriter, outElement);
	        }//if.
		}//if.
		
		//TaskLanguage1.0
		//}
		
    }//function.


    /**
     * Creates an instance of the rewriter to be used for the given element
     * based on its class name and calls the rewriters rewrite method.
     *
     * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.Rewriter
     * @param rewriter a fully qualified class name specifying the appropriate
     *        rewriter to be used for <code>element</code>
     * @param element an "in" or "out" element from the current usecase which 
     *        will be "rewritten"
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if the rewriter class can not be found, no instance of the
     *            rewriter can be created or access to the usecase is denied for
     */
    private void rewriteElement(String rewriter, Element element) throws MediatorDomException
    {
      Class rewriterClass = null;
      Object rewriterObject = null;


      try
      {
	    rewriterClass = Class.forName(rewriter);
      }
      catch (java.lang.ClassNotFoundException e)
      {
        domCentral.releaseLockWithoutUpdate( this );
        domCentral.removeDomManipulator( this );
        throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_CANT_FIND_CLASS")+" " + e.getMessage());
      }

      try
      {
	    rewriterObject = rewriterClass.newInstance();
      }
      catch (java.lang.InstantiationException e)
      {
        domCentral.releaseLockWithoutUpdate( this );
        domCentral.removeDomManipulator( this );
        throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_CANT_INST_CLASS") + e.getMessage());
      }
      catch (java.lang.IllegalAccessException e)
      {
        domCentral.releaseLockWithoutUpdate( this );
        domCentral.removeDomManipulator( this );
        throw new MediatorDomException(MediatorStrings.getString("REWRITE_PROC_MEDI_DOM_EXCP_CANT_LEGAL_ACC")+" " + e.getMessage());
      }

      ((Rewriter) rewriterObject).rewrite(usecase, element);

    }


//TaskLanguage1.0
    /**
     * Returns a context element specified by its name. Retrieved from the
     * context hash table.
     *
     * @param name the context's name
     * @return the context element associated with the given name
     */
/*
    private Element findContext(String name)
    {
	    return (Element) contextHash.get(name);
    }
*/


    /**
     * Returns a procedure element specified by its name. Retrieved from the
     * procedure hash table.
     *
     * @param call the call for whic the associated procedure Element should 
     *              be returned
     * @return the procedure element associated with the given name
     */
    private Element findProcedure(Element call)
    {
	    //return (Element) procedureHash.get(name);
	    try {
	    	return domCentral.getProcedureElement(call);
	    } catch(MediatorDomException ex) {
	    	return null;
	    }
    }
    
    
    /**
     * Returns a procedure element specified by its name. Retrieved from the
     * procedure hash table.
     *
     * @param name the procedure's name
     * @return the procedure element associated with the given name
     *
    private Element findProcedure(String name)
    {
	    return (Element) procedureHash.get(name);
    }*/
}
