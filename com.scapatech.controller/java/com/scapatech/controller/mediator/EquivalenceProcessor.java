package com.scapatech.controller.mediator;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.StringTokenizer;

import org.w3c.dom.Document;

import com.scapatech.sdom.Element;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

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
 * <code>EquivalenceProcessor</code> is one of a number of processor classes that
 * will transform a usecase into a format which will enable further editing,
 * customisation and eventually generalisation of it. 
 * <code>EquivalenceProcessor</code> implements the <code>MediatorInvoker</code>
 * interface which extends the <code>DomManipulator</code> interface. The 
 * implementation of the methods provided by the latter allows 
 * <code>EquivalenceProcessor</code> to access and change a usecase while 
 * <code>MediatorInvoker</code> provides the interface which allows to 
 * invoke any class implementing it to be invoked through <code>InvokeButton</code>
 * in the TaskBench GUI (using <code>MediatorInvokeController</code> and
 * <code>MediatorFactory</code>). 
 * <br>
 * The task of <code>EquivalenceProcessor</code> is to identify equivalences between
 * the arguments of API calls. The relevant usecase elements that will be scanned 
 * to identify these equivalences are of type "data". The "data" elements are children
 * of "call" elements in the usecase each of which is associated with an appropriate
 * "procedure" element in the application document. Elements of type "data" are in turn
 * associated with "argument" elements in the application document. It is a prerequisite
 * of generalisation to identify "data" elements that are equivalent. NOTE that strictly
 * speaking it is actually the children of "data" elements which are of type "in" or 
 * "out" that are tested for equivalence since they specify the intent and value of
 * an API call argument. 
 * The following example will illustrate this. After the RewriteProcessor has been
 * run a usecase file might contain the following lines:
 *
 * <pre>
 * &lt;call procedure="EssGGetAPIInstance" duration="0" return="0"&gt;
 *   &lt;data&gt;
 *     <b>&lt;in&gt;"02742bc0"&lt;/in&gt;</b>
 *   &lt;/data&gt;
 *   &lt;data&gt;
 *     &lt;out&gt;"02742cf0"&lt;/out&gt;
 *   &lt;/data&gt;
 * &lt;/call&gt;
 * </pre>
 *
 * During equivalence processing each "call" element will be processed in turn.
 * Only if it can be associated with a "procedure" element in the application
 * document that has the same name and number of child elements the process 
 * continues for the "data" elements. Only if these are valid as well (see 
 * <code>scanArgument</code>) the actual equivalence matching is started. In order
 * understand this process we will have to consider the following part of the 
 * usecase which will be created during the equivalence matching process
 *
 * <pre>
 * &lt;declare&gt;
 *   &lt;parameter name="P0" variable="yes" type="context" context="ESSG_HANDLE"&gt;
 *     &lt;sampled intent="out"&gt;"02742bc0"&lt;/sampled&gt;
 *   &lt;/parameter&gt;
 *   &lt;parameter name="P1" variable="yes" type="context" context="ESS_HINST"&gt;
 *     &lt;sampled intent="out"&gt;"02742cf0"&lt;/sampled&gt;
 *   &lt;/parameter&gt;
 * &lt;/declare&gt;
 * </pre>
 *
 * and the following part of the application document:
 *
 * <pre>
 * &lt;procedure name="EssGGetAPIInstance" method="152"&gt;
 *   &lt;argument context="ESSG_HANDLE" type="context"&gt;
 *     &lt;describe&gt;"Grid Instance Handle"&lt;/describe&gt;
 *   &lt;/argument&gt;
 *   &lt;argument intent="out" context="ESS_HINST" type="context"&gt;
 *     &lt;describe&gt;"Instance Handle"&lt;/describe&gt;
 *   &lt;/argument&gt;
 * &lt;/procedure&gt;
 * </pre>
 *
 * The "parameter" elements in the usecase's "declare" section describe the 
 * discovered equivalence or the unique set of parameter entities in this usecase.
 * If the processor comes across an "in" element like the first one in the 
 * example above it tests whether a matching equivalence or "parameter" element
 * already exists. If the textual content of the "in" element and the "sampled"
 * child of a "parameter" are equal AND the "parameter" elements context attribute
 * value and the context associated with "in"'s enclosing "data" element are equal than 
 * the "in" element is equivalent to the already existing parameter and "in"'s
 * parameter attribute will be set to the appropriate parameter name (i.e. P0).
 * If a matching parameter does not exists a new one will be created and an
 * appropriate "parameter" element added to the usecase's "declare" section.
 * The "in" element's parameter attribute will then be set to the name of
 * the newly created parameter. The result of these operations can be seen below
 * with the "out" element in the second "data" element being transformed in the
 * same way.
 *
 * <pre>
 * &lt;call procedure="EssGGetAPIInstance" duration="0" return="0"&gt;
 *   &lt;data&gt;
 *     <b>&lt;in parameter="P0"&gt;"02742bc0"&lt;/in&gt;</b>
 *   &lt;/data&gt;
 *   &lt;data&gt;
 *     &lt;out parameter="P1"&gt;"02742cf0"&lt;/out&gt;
 *   &lt;/data&gt;
 * &lt;/call&gt;
 * </pre>
 *
 *
 * @see com.scapatech.hyades.core.testui.mediator.scapa.mediator.RewriteProcessor 
 * @see com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.PreferenceProcessor
 * @see com.scapatech.ShellMediator.core.testui.mediator.scapa.mediator.MediatorInvoker
 * @see com.scapatech.controller.mediator.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator
 * @see com.scapatech.hyades.core.testui.mediator.scapa.mediator.Rewriter
 * @see org.eclipse.hyades.scapa.mediator.InvokeButton
 * @see org.eclipse.hyades.scapa.mediator.MediatorInvokeController
 * @see com.scapatech.testeditor.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorFactory
 * @see #scanArgument  
 */
public class EquivalenceProcessor implements IMediator
{
	Document application;
	Document usecaseDOM;
    
	// SDOM instances
	XMLDoc usecase;
	Element declare;
	Element execute;
    
	org.w3c.dom.Element declareDOM;
	org.w3c.dom.Element executeDOM;
    
    DomCentral domCentral;
    String[] parameters;
    Displayer displayer;

    final static String NAME      = "name";
    final static String DECLARE   = "declare";
    final static String EXECUTE   = "execute";
    final static String PARAMETER = "parameter";
    final static String SAMPLED   = "sampled";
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
    final static String NONE      = "none";
    final static String MARK      = "mark";

	//TaskLanguage1.0
	//private Hashtable contextHash;

    private Hashtable procedureHash;
    private Hashtable groupHash;
    private Hashtable parameterHash;
    private boolean	abandon = false;

    int order = 0;
    int refer = 0;

	private String 					m_short_connector_name = null;
    
    /**
     * Creates an instance of <code>EquivalenceProcessor</code>. Call the 
     * <code>execute</code> method of this class to initiate the rewrite
     * process.
     *
     * @see #execute
     */
    public EquivalenceProcessor()
    {
    }

	private final String getShortConnectorName()
	{
		try
		{			
			if(m_short_connector_name == null)
			{
				if(application == null)
				{
					return ("");
				}
				
				org.w3c.dom.Element root_element = application.getDocumentElement();
				
				if(root_element == null)
				{
					return ("");
				}
				
				String long_connector_name = root_element.getAttribute("name");
				
				if(long_connector_name == null)
				{
					return ("");
				}
				
				StringTokenizer tokenizer = new StringTokenizer(long_connector_name,
																".");																
																
				if(!(tokenizer.countTokens() > 0))
				{
					return ("");
				}
				
				String short_name = null;
				
				while(tokenizer.hasMoreTokens())
				{
					short_name = tokenizer.nextToken();
				}
				
				if(short_name == null)
				{
					return ("");
				}
				
				StringBuffer temp_buffer = new StringBuffer();
				temp_buffer.append("_");
				temp_buffer.append(short_name.toUpperCase());
				temp_buffer.append("__");
				m_short_connector_name = temp_buffer.toString();
			}
			
			return (m_short_connector_name);
		}
		catch(Throwable thr)
		{			
			return ("");
		}				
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
    public void abandon()
    {
    	abandon = true;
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
    	throws MediatorDomException
    {
        try {
           domCentral.requestLock( this );
	       application = domCentral.getApplication();
	       usecaseDOM = domCentral.getUsecase(this);
	    } catch(NullPointerException ex) {
	       //throw new NullPointerException("RewriteProcessor had no reference to DomCentral");
	       throw new NullPointerException(MediatorStrings.getString("GENERIC_NULL_PT_EXCP_REWRITE_PROC"));
	    }
	    
		// at this point we will convert our DOM usecase (usecaseDOM) in an 
		// instance of SDOM; all references to the usecase and its elements
		// our now referencing SDOM instances
		// NOTE: that the application Document remains a DOM instance  

		//displayer.setStatus("Starting DOM to SDOM conversion ...");
		//StopWatch.start();
		
		try {
			usecase = DOMConverter.convert_From_DOM_To_SDOM(usecaseDOM);
		} catch(DOMConverterException ex) {
			ex.printStackTrace();
			throw new MediatorDomException(ex.getMessage());
		}
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");
		
        List declareList = usecase.getElementsByTagName(DECLARE);
        
        
        // immediately after a capture ...
        if (! (declareList.size() == 1))
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            //throw new MediatorDomException("EquivalenceProcessor find zero or many declare elements");
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_FIND_ZERO"));
        }
        
        declare = (Element) declareList.get(0);
        declareList = null;

        List executeList = usecase.getElementsByTagName(EXECUTE);

        if (! (executeList.size() == 1))
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            //throw new MediatorDomException("EquivalenceProcessor find zero or many execute elements");
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_MANY_EXEC"));
        }
        
        execute = (Element) executeList.get(0);
        executeList = null;


		//displayer.setStatus("Start processing ...");
		//StopWatch.start();        
		// start the scratchpad
		startScratchpad();
		
	    // scan the invocations (calls)
	    try {
	    	scanInvocations();
		} catch(SDOMException ex) {
			ex.printStackTrace();
			throw new MediatorDomException(ex.getMessage());
		}
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");
	    // perhaps wipe marks
	    //if (refer > 0)
	    //{
	        //wipeMarks();
	    //}

		// clean the scratchpad
		cleanScratchpad();
        
		// at this point we have to convert the SDOM back to DOM and replace
		// the declare and execute element 
		//displayer.setStatus("Starting SDOM to DOM conversion ...");
		//StopWatch.start();
		
		Document updatedDOM;
		try {
			updatedDOM = DOMConverter.convert_From_SDOM_To_DOM(usecase);
		} catch(DOMConverterException ex) {
			throw new MediatorDomException(ex.getMessage());
		}
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");
		
		// remove old EXECUTE element
		org.w3c.dom.NodeList executeDOMList = usecaseDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (executeDOMList.getLength() == 1))
		{
			//throw new MediatorDomException("PreferenceProcessor find zero or many execute elements");
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
		}      
		executeDOM = (org.w3c.dom.Element)executeDOMList.item(0);
				
		usecaseDOM.getDocumentElement().removeChild(executeDOM);
		
		// remove old DECLARE element
		org.w3c.dom.NodeList declareDOMList = usecaseDOM.getDocumentElement().getElementsByTagName(DECLARE);
		if (! (declareDOMList.getLength() == 1))
		{
			//throw new MediatorDomException("PreferenceProcessor find zero or many declare elements");
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_DECL_EL"));
		}      
		declareDOM = (org.w3c.dom.Element)declareDOMList.item(0);
				
		usecaseDOM.getDocumentElement().removeChild(declareDOM);

		
		// DECLARE element
		org.w3c.dom.NodeList updatedDeclareDOMList = updatedDOM.getDocumentElement().getElementsByTagName(DECLARE);
		if (! (updatedDeclareDOMList.getLength() == 1))
		{
			//throw new MediatorDomException("PreferenceProcessor find zero or many execute elements");
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
		}      
		org.w3c.dom.Element updatedDeclareDOM = (org.w3c.dom.Element)updatedDeclareDOMList.item(0);
		
		((com.sun.xml.tree.XmlDocument)usecaseDOM).changeNodeOwner(updatedDeclareDOM);
		
		usecaseDOM.getDocumentElement().appendChild(updatedDeclareDOM);
		
		// EXECUTE element
		org.w3c.dom.NodeList updatedExecuteDOMList = updatedDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (updatedExecuteDOMList.getLength() == 1))
		{
			//throw new MediatorDomException("PreferenceProcessor find zero or many declare elements");
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_DECL_EL"));
		}      
		org.w3c.dom.Element updatedExecuteDOM = (org.w3c.dom.Element)updatedExecuteDOMList.item(0);
		
		((com.sun.xml.tree.XmlDocument)usecaseDOM).changeNodeOwner(updatedExecuteDOM);
		
		usecaseDOM.getDocumentElement().appendChild(updatedExecuteDOM);

		// and now for the usual
        domCentral.setChanged( true );
        domCentral.releaseLockWithUpdate( this );
        domCentral.removeDomManipulator( this );
    }
    
    /**
     * Does the same as execute(), only the equivalence is only run on an ArrayList of 
     * &lt;call&gt; Elements given as input
     *
     * @param calls An ArrayList of &lt;call&gt; Elements
     */
    public void execute( ArrayList calls )
    	throws MediatorDomException
    {
    	// due to the parallel usage of W3C DOM and SDOM in the various modules we have to
    	// handle the case where the calls ArrayList contains W3C DOM elements; if they we
    	// have to indentify them with their indices relative to all <call>s in the usecase
    	// and have to create a list with SDOM <call>s which will be used for further 
    	// processing; NOT very elegant or efficient but the least disruptive approach at 
    	// this stage - 12-11-2003, Stefan Daume  
    	
        try 
        {
        	domCentral.requestLock( this );
	    	application = domCentral.getApplication();
	    	usecaseDOM = domCentral.getUsecase(this);
	    } 
	    catch (NullPointerException ex) 
	    {
	    	throw new NullPointerException(MediatorStrings.getString("GENERIC_NULL_PT_EXCP_REWRITE_PROC"));
	    }

		// identify the indices of the calls passed to this method and store
		// them in the callIndices ArrayList
		org.w3c.dom.NodeList allCallsLs = usecaseDOM.getElementsByTagName("call");
		ArrayList callIndices = new ArrayList();
		org.w3c.dom.Element nextDomCall, nextPossibleMatch;
		int currIndex = 0;
		for (int i = 0; i < calls.size(); i++) {
			nextDomCall = (org.w3c.dom.Element)calls.get(i);
			int count = allCallsLs.getLength();
			for (int ii = currIndex; ii < count; ii++) {
				nextPossibleMatch = (org.w3c.dom.Element)allCallsLs.item(ii);
				if (nextDomCall.equals(nextPossibleMatch)) {
					callIndices.add( new Integer(ii) );
					currIndex = ii + 1;
					break;
				}
			}
		}
		
		//System.out.println("Expected "+calls.size()+ "indices, got "+callIndices.size());
		

		// at this point we will convert our DOM usecase (usecaseDOM) in an 
		// instance of SDOM; all references to the usecase and its elements
		// our now referencing SDOM instances
		// NOTE: that the application Document remains a DOM instance  
		try {
			usecase = DOMConverter.convert_From_DOM_To_SDOM(usecaseDOM);
		} catch(DOMConverterException ex) {
			ex.printStackTrace();
			throw new MediatorDomException(ex.getMessage());
		}
	    
	    // after converting our DOM usecase to SDOM we can now retrieve the SDOM
	    // equivalents of our indexed calls
	    Integer nextInt;
	    List allSdomCalls = usecase.getElementsByTagName("call");
	    ArrayList sdomCalls = new ArrayList();
	    for (int i = 0; i < callIndices.size(); i++) {
	    	nextInt = (Integer)callIndices.get(i);
	    	sdomCalls.add( allSdomCalls.get( nextInt.intValue() ) );
	    }
	    
		//System.out.println("Expected "+calls.size()+ "SDOM calls, got "+sdomCalls.size());
	    
        List declareList = usecase.getElementsByTagName(DECLARE);
        
        
        // immediately after a capture ...
        if (! (declareList.size() == 1))
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_FIND_ZERO"));
        }
        
        declare = (Element) declareList.get(0);
        declareList = null;

        List executeList = usecase.getElementsByTagName(EXECUTE);

        if (! (executeList.size() == 1))
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_MANY_EXEC"));
        }
        
        execute = (Element) executeList.get(0);
        executeList = null;
        
	    // start the scratchpad
        startScratchpad();

	    // scan the invocations (calls)
	    try {
	    	//scanInvocations( calls );
			scanInvocations( sdomCalls );
	    } catch(SDOMException ex) {
	    	ex.printStackTrace();
	    	throw new MediatorDomException(ex.getMessage());
	    }
	    
		//System.out.println("After..." + usecase.toString());
		
	    //System.out.println("After..." + usecase.toString());
	    // perhaps wipe marks
	    //if (refer > 0)
	    //{
	        //wipeMarks();
	    //}

	    // clean the scratchpad
        cleanScratchpad();
        
		// at this point we have to convert the SDOM back to DOM and replace
		// the declare and execute elements 
		//displayer.setStatus("Starting SDOM to DOM conversion ...");
		StopWatch.start();
		
		Document updatedDOM;
		try {
			updatedDOM = DOMConverter.convert_From_SDOM_To_DOM(usecase);
		} catch(DOMConverterException ex) {
			throw new MediatorDomException(ex.getMessage());
		}
		
		//System.out.println("After Conversion..." + updatedDOM.getDocumentElement().toString());
		
		//displayer.setStatus("COMPLETED in "+StopWatch.stop()+" ms");
		




		org.w3c.dom.NodeList declareDOMList = usecaseDOM.getDocumentElement().getElementsByTagName(DECLARE);
		if (! (declareDOMList.getLength() == 1))
		{
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_DECL_EL"));
		}      
		declareDOM = (org.w3c.dom.Element)declareDOMList.item(0);



		org.w3c.dom.NodeList executeDOMList = usecaseDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (executeDOMList.getLength() == 1))
		{
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
		}      
		executeDOM = (org.w3c.dom.Element)executeDOMList.item(0);
		


		usecaseDOM.getDocumentElement().removeChild(declareDOM);
		usecaseDOM.getDocumentElement().removeChild(executeDOM);
		


		org.w3c.dom.NodeList updatedDeclareDOMList = updatedDOM.getDocumentElement().getElementsByTagName(DECLARE);
		if (! (updatedDeclareDOMList.getLength() == 1))
		{
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_DECL_EL"));
		}      
		org.w3c.dom.Element updatedDeclareDOM = (org.w3c.dom.Element)updatedDeclareDOMList.item(0);
		
		org.w3c.dom.NodeList updatedExecuteDOMList = updatedDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (updatedExecuteDOMList.getLength() == 1))
		{
			throw new MediatorDomException(MediatorStrings.getString("GENERIC_MEDI_DOM_EXCP_PR_EXEC_EL"));
		}      
		org.w3c.dom.Element updatedExecuteDOM = (org.w3c.dom.Element)updatedExecuteDOMList.item(0);

		((com.sun.xml.tree.XmlDocument)usecaseDOM).changeNodeOwner(updatedDeclareDOM.getOwnerDocument().getDocumentElement());
		
		usecaseDOM.getDocumentElement().appendChild(updatedDeclareDOM);
		usecaseDOM.getDocumentElement().appendChild(updatedExecuteDOM);


		/*
		org.w3c.dom.NodeList updatedExecuteDOMList = updatedDOM.getDocumentElement().getElementsByTagName(EXECUTE);
		if (! (updatedExecuteDOMList.getLength() == 1))
		{
			throw new MediatorDomException("PreferenceProcessor find zero or many execute elements");
		}      
		org.w3c.dom.Element updatedExecuteDOM = (org.w3c.dom.Element)updatedExecuteDOMList.item(0);
		
		((com.sun.xml.tree.XmlDocument)usecaseDOM).changeNodeOwner(updatedExecuteDOM.getOwnerDocument().getDocumentElement());
		
		usecaseDOM.getDocumentElement().appendChild(updatedExecuteDOM);
		*/

		// and now for the usual        
        domCentral.setChanged( true );
        domCentral.releaseLockWithUpdate( this );
        domCentral.removeDomManipulator( this );
    }


    /** 
     * Initialises four hash tables:
     * a context table with the value of a context element's name attribute as 
     * the key and the context element as the associated value; a procedure table
     * with the value of the procedure element's name attribute as the key;
     * a group table with the group element's name attribute a the key and the
     * element as the value; a parameter table with the parameter element's name 
     * attribute a the key and the element as the value
     *
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if any of the existing "parameter" elements has no child element
     *            of type sampled or the child node of the sampled element is not
     *            an instance of <code>Text</code>
     */     
    private void startScratchpad() throws MediatorDomException
    {
    	
		//TaskLanguage1.0
		/*
		// init the contexts
		contextHash = new Hashtable();
		
		NodeList contextList = application.getDocumentElement().getElementsByTagName(CONTEXT);
		
		for (int i = 0; i < contextList.getLength(); i++)
		{
		    Element context = (Element) contextList.item(i);
		
		    contextHash.put(context.getAttribute(NAME), context);
		}
		*/

	    // init the procedureHash
	    procedureHash = new Hashtable();

	    org.w3c.dom.NodeList procedureList = application.getDocumentElement().getElementsByTagName(PROCEDURE);
	    int procsCount = procedureList.getLength();

	    for (int i = 0; i < procsCount; i++)
	    {
	        org.w3c.dom.Element procedure = (org.w3c.dom.Element) procedureList.item(i);

	        procedureHash.put(procedure.getAttribute(NAME), procedure);
	    }

	    // init the groupHash
	    groupHash = new Hashtable();

		List groupList = declare.getElementsByTagName(GROUP);

	    for (int i = 0; i < groupList.size(); i++)
	    {
	        Element group = (Element) groupList.get(i);

            groupHash.put(group.getAttribute(NAME), group);
	    }

	    // init the parameterHash
	    parameterHash = new Hashtable();

	    List parameterList = declare.getElementsByTagName(PARAMETER);

	    for (int i = 0; i < parameterList.size(); i++)
	    {
	        Element parameter = (Element) parameterList.get(i);
            ParameterHolder holder = new ParameterHolder(parameter);
            
            List sampledList = parameter.getElementsByTagName(SAMPLED);

            if (! (sampledList.size() == 1))
            {
             	domCentral.releaseLockWithoutUpdate( this );
            	domCentral.removeDomManipulator( this );
                throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_PR_SMPL_EL"));
            }
            
            Element sampledElement = (Element) sampledList.get(0);
            
            /*
            Node sampledContent = sampledElement.getFirstChild();
            String sampledString = null;
            
            if (sampledContent != null)
            {
                if (! (sampledContent instanceof Text))
                {
                	domCentral.releaseLockWithoutUpdate( this );
                	domCentral.removeDomManipulator( this );
                    throw new MediatorDomException("EquivalenceProcessor finds non text content in sampled element");
                }
            
                sampledString = (String) sampledContent.getNodeValue();
            }
            */
            
            String sampledString = sampledElement.getElmtVal().getValueString();
            
            if (sampledString == null)
            {
                sampledString = "";
            }

            holder.value = sampledString;
	        holder.setup = true;

            parameterHash.put(parameter.getAttributeValue(NAME), holder);
	    }
    }


    /** 
     * Clears the parameter, group, procedure and context hashtables by 
     * setting them to null.
     */
    private void cleanScratchpad() //throws MediatorDomException
    {
	    parameterHash = null;
	    groupHash = null;
	    procedureHash = null;
	    
		//TaskLanguage1.0
		//contextHash = null;
    }


    /**
     * Retrieves a list of all "call" elements from the current usecase and
     * tries to find a matching "procedure" element in the procedure hash table.
     * The key to be used for retrieval is composed of the "call" elements 
     * value of its procedure attribute.
     * If no matching entry can be found in the procedure hash table the 
     * <code>EquivalenceProcessor</code> will throw a <code>MediatorDomException</code>.
     * The <code>EquivalenceProcessor</code>'s will successfully terminate if and 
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
    private void scanInvocations() throws MediatorDomException, SDOMException
    {
	    List invocationList = execute.getElementsByTagName(CALL);

	    for (int i = 0; i < invocationList.size(); i++)
	    {
	        Element invocation = (Element) invocationList.get(i);
	        
            // find the procedure in the procedureHash for which the value of its
            // name attribute and the number of arguments is equal to that of the 
            // call elements procedure attribute
            /*
            procedureKey =  invocation.getAttribute(PROCEDURE)
                          + invocation.getElementsByTagName(ACTUAL).getLength();
                        */
	        org.w3c.dom.Element procedure = findProcedure(invocation.getAttributeValue(PROCEDURE));
	        
	        if (procedure == null)
	        {
             	domCentral.releaseLockWithoutUpdate( this );
            	domCentral.removeDomManipulator( this );
                throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_CANT_FIND_PROC"));
	        }

	        scanInvocation(invocation, procedure);
	    }
    }

    /**
     * Same as scanInvocations, only it just scans the input calls, rather than
     * all in the usecase
     */
    private void scanInvocations( ArrayList calls ) throws MediatorDomException, SDOMException
    {
	    for (int i = 0; i < calls.size(); i++)
	    {
	        Element invocation = (Element) calls.get(i);
	        
            // find the procedure in the procedureHash for which the value of its
            // name attribute and the number of arguments is equal to that of the 
            // call elements procedure attribute
            /*
            procedureKey =  invocation.getAttribute(PROCEDURE)
                          + invocation.getElementsByTagName(ACTUAL).getLength();
                        */
			org.w3c.dom.Element procedure = findProcedure(invocation.getAttributeValue(PROCEDURE));
	        
	        if (procedure == null)
	        {
             	domCentral.releaseLockWithoutUpdate( this );
            	domCentral.removeDomManipulator( this );
                throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_CANT_FIND_PROC"));
	        }

	        scanInvocation(invocation, procedure);
	    }
    }



    /**
     * Tests whether the "call" and "procedure" <code>Elements</code> provided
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
    private void scanInvocation(Element invocation, org.w3c.dom.Element procedure) throws MediatorDomException, SDOMException
    {    	    		    
    
		//TaskLanguage1.0
		//if (! (actualList.getLength() == formalList.getLength()))
		//{
		//	domCentral.releaseLockWithoutUpdate( this );
		//	domCentral.removeDomManipulator( this );
		//    throw new MediatorDomException("EquivalenceProcessor finds mismatch between formal and actual arguments of procedure call");
		//}
        
		//
        // get list of "data" elements in the currently scanned "call" element
        //
	    List actualList = invocation.getElementsByTagName(ACTUAL);
	    
	    //
        // get list of "argument" elements in the currently scanned "procedure" element
        //
	    org.w3c.dom.NodeList formalList = procedure.getElementsByTagName(FORMAL);

		//
        //1.	make sure that the usecase contains all the required arguments and
        //		if not, throw an exception.
        //
        //2.	if the "<procedure argLength="fixed">" and there are more than the
        //		required arguments, throw an exception.
        //
        int datas = actualList.size();
        int args = formalList.getLength();
        String varArgs = procedure.getAttribute("argLength");
                
        if( (datas<args) || ((datas>args) && varArgs.equals("fixed")) )
        {
        	domCentral.releaseLockWithoutUpdate( this );
			domCentral.removeDomManipulator( this );
			String err_msg = MediatorStrings.getString("EQUI_PROCES_ERR_MSG_MISMATCH_ARGU");
			throw new MediatorDomException(err_msg);
        }//if.
        
		//TaskLanguage1.0        
		//for (int i = 0; i < formalList.getLength(); i++)

		for (int i = 0; i < actualList.size(); i++)
	    {
	        Element actual = (Element) actualList.get(i);
	        
			//TaskLanguage1.0
			//Element formal = (Element) formalList.item(i);


			//
			//if the "<procedure>" has a variable 'argLength' then there
			//may not be an "<argument>" element for the "<data>".
			//
			org.w3c.dom.Element formal = null;
			if(i < formalList.getLength())
			{
				formal = (org.w3c.dom.Element)formalList.item(i);
			}//if.
			
	        
	        //
            // test whether the context of the currently tested "formal" element
            // is a member of the array of contexts that should be processed
            //
            boolean included = false;
            
            //String currentContext = formal.getAttribute(CONTEXT);
            
			//TaskLanguage1.0
			//String currentType = formal.getAttribute(TYPE);


			//
			//get the type from "<argument>" (if there is one).
			//
			String currentType = "";
			if(formal != null)
			{
				currentType = formal.getAttribute(TYPE);
			}//if.
            
            
            //
            //	1. Check if "<argument>" type matches the types in 'parameters[]'.
            //
            for (int ii = 0; ii < this.parameters.length; ii++) 
            {
            	//if (parameters[ii].equals(currentContext)) 
            	if (parameters[ii].equals(currentType)) 
            	{
            		included = true;
            		break;
            	}//if.
            }//for.
            
            
            //
            // 2. this is a special case; IF the list of contexts to be considered
            //	  during equivalence processing is empty THEN we want to place
            //	  NO restrictions on the contexts to be considered (all will be
            //	  included).
            //
            if ( parameters.length == 0 ) 
            {
               included = true;   
            }//if.
            
            
            //
            //	3. if 'included' is "false", check if the 'type' from the
            //	   "<data> <in>" matches a type in 'parameters[]'.
            //
            if ( !included )
            {
            	List ins = actual.getElementsByTagName( "in" );
            	            	
            	for ( int j=0; j<ins.size(); j++ )
            	{
	            	Element in = (Element) ins.get( j );
	            	
            		//String inContext = in.getAttribute( CONTEXT );
            		String inType = in.getAttributeValue( TYPE );
            		
            		//if ( !inContext.equals( "" ) )
            		if (inType != null && !inType.equals( "" ) )
            		{
	            		for ( int k=0; k<parameters.length; k++ )
            			{
	            			if ( parameters[k].equals( inType ) )
            				{
	            				included = true;
            					break;
            				}//if.
            			}//for.
            		}//if.
            	}//for.
            }//if.
            
                                                
            //
            //	4. if 'included' is "false", check if the 'type' from the
            //	   "<data> <out>" matches a type in 'parameters[]'.
            //
            if ( !included )
            {
            	List outs = actual.getElementsByTagName( "out" );
            	for ( int j=0; j<outs.size(); j++ )
            	{
            		Element out = (Element) outs.get( j );
            		
            		//String outContext = out.getAttribute( CONTEXT );
	            	String outType = out.getAttributeValue( TYPE );
	            	
            		//if ( !outContext.equals( "" ) )
            		if ( outType != null && !outType.equals( "" ) )
            		{
            			for ( int k=0; k<parameters.length; k++ )
            			{
            				if ( parameters[k].equals( outType ) )
            				{
            					included = true;
            					break;
            				}//if.
            			}//for.
            		}//if.
            	}//for.
            }//if.
            
            
            //
            //	5. if 'included' is 'false', check if the "<data> <in>" contains
            //	   any "<string type="??????">" that match a type in 'parameters[]'.            
            //
            if(!included)
            {
            	List strings = actual.getElementsByTagName("string");
            	
            	//iterate across all "<string>" nodes.
            	for(int a=0; a<strings.size(); ++a)
            	{
            		//get the "<string>" node.
            		Element stringEle = (Element)strings.get(a);
            		
            		//get the "<string>" type.
            		String stringType = stringEle.getAttributeValue("type");
            		
            		//check if this 'type' matches any in 'parmeters[]'.
            		for(int b=0; b<parameters.length; ++b)
            		{
            			if(parameters[b].equals(stringType))
            			{
            				//match. set 'included' to 'true' and break.
            				included = true;
            				break;
            			}//if.
            		}//for.
            	}//for.
            }//if.
                        
            if (included) 
            {
	        	scanArgument(actual, formal);
	        }//if.
	    }//for.	    	    
    }//function.


    /**
     * Tests if the "argument" element's type attribute is "context". If this is
     * the case the context associated with this "argument" and the intent
     * of this argument is identified.
     * If the intent is
     * <UL>
     * <LI>"in": all "in" elements will be retrieved from the "data" element and
     *     processed further by calling <code>scanIn</code>; the
     *     "in" element can be nested but the "data" element can only have one
     *     child element of type "in"; if the intent is "in" and no "in" element
     *     can be found a <code>MediatorDomException</code> will be thrown</LI> 
     * <LI>"out": all "out" elements will be retrieved from the "data" element
     *     processed further by calling <code>scanOut</code>;
     *     the "out" element can NOT be nested; if the intent is "out" and no "out"
     *     element can be found a <code>MediatorDomException</code> will be thrown</LI>
     * <LI>"inout": all "in" and "out" elements will be retrieved from the "data" 
     *     element and further processed by calling FIRST <code>scanIn</code> on 
     *     the "in" element and then <code>scanOut</code> on the "out" element; 
     *     there must be exactly one "in" element, but it can be nested and
     *     there must be exactly one "out" element which must NOT be nested; if the 
     *     intent is "inout" and no "out" and/or no "in" element can be found a 
     *     <code>MediatorDomException</code> will be thrown</LI>
     * </UL>
     * 
     * @see #scanIn
     * @see #scanOut
     * @param actual a "data" element retrieved from the current usecase
     * @param formal an "argument" element retrieved from the application
     *        document
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            the number of "in" and "out" elements in the "data" element
     *            does not match the number expected for a particular intent
     *            or if rewriteElement throws this exception
     */
    private void scanArgument(Element actual, org.w3c.dom.Element formal) throws MediatorDomException, SDOMException
    {
    	
		//TaskLanguage1.0
		//System.out.println("scanArgument(\n"+actual+",\n"+formal+")");
		//if (formal.getAttribute(TYPE).equals(CONTEXT))
		//{
		//String context = formal.getAttribute(CONTEXT);				        
		//String type = formal.getAttribute(TYPE);
		//String intent = formal.getAttribute(INTENT);
			
		String type = "";
		String intent = "";
		
		//
		//get theses values from "<argument>" (if possible).
		//
		if(formal != null)
		{
			type = formal.getAttribute(TYPE);
			intent = formal.getAttribute(INTENT);
		}
		else
		{		
			//
			//get the 'type' from the "<data>".
			//
			type = domCentral.getTypeFromSDOMDataElement(actual);
			
			//
			//get the intent from the "<data>".
			//
			List insList = actual.getElementsByTagName("in");
			if(insList.size() > 0)
			{
				intent = "in";
			}
			else
			{
				intent = "out";
			}//if/else.
					
		}//if/else.
							        
	
	    if (intent.startsWith(IN))
	    {
		        List inList = actual.getElementsByTagName(IN);
	
	        if (! (inList.size() > 0))
	        {
	        	domCentral.releaseLockWithoutUpdate( this );
	        	domCentral.removeDomManipulator( this );
	            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_DATA_IN_NESS"));
	        }
	
	        Element inElement = (Element) inList.get(0);

			//TaskLanguage1.0
	        //scanIn(inElement, context, 0);
	        
			scanIn(inElement, type, 0);
			
	        if (intent.endsWith(OUT))
	        {
	            List outList = actual.getElementsByTagName(OUT);

		        if (! (outList.size() > 0))
		        {
		        	domCentral.releaseLockWithoutUpdate( this );
		        	domCentral.removeDomManipulator( this );
		            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_DATA_OUT_NESS"));
		        }

	            Element outElement = (Element) outList.get(0);

				//TaskLanguage1.0
	            //scanOut(outElement, context, inElement);
	            
	            scanOut(outElement, type, inElement);
	        }
	    }
	    else if (intent.endsWith(OUT))
	    {
	        List outList = actual.getElementsByTagName(OUT);

	        if (! (outList.size() > 0))
	        {
	         	domCentral.releaseLockWithoutUpdate( this );
	        	domCentral.removeDomManipulator( this );
	            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_IN_DATA_OUT_NESS"));
	        }
        
	        Element outElement = (Element) outList.get(0);

			//TaskLanguage1.0
	        //scanOut(outElement, context, null);
	        
	        scanOut(outElement, type, null);
	    }
		//}	    	    
    }//function.



    /**
     * Scans the provided element of type "in" and sets its parameter attribute
     * if it has not been set yet. The method first tries to match the element's
     * given context and value against already existing parameters and sets the
     * element's parameter attribute accordingly. If there is no match a new
     * "parameter" element will be created and the element's parameter 
     * attribute set accordingly.
     * 
     * @param element an "in" element retrieved from the usecase
     * @param context a string describing the context of the "in" element in the
     *        <b>application document</b> the argument <code>element</code> is 
     *        associated with
     * @param depth the current depth of the scan ("in" elements can be nested and in 
     *        this implementation will be scanned recursively; depth for an outermost
     *        "in" is 0)
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if there is no "context" element of the given name or the scanned
     *            element contains a child element other than of type "in"
     */
    private void scanIn(Element element, String context, int depth) throws MediatorDomException, SDOMException
    {    	    	
    	//TaskLanguage1.0
		//System.out.println("scanIn(\n"+element+",\n"+context+",\n"+depth+")");	    
	    //String elementContext = element.getAttribute(CONTEXT);
	    
	    
	    //
	    //"<in type="??????">"
	    //
		String elementType = element.getAttributeValue(TYPE);
		
		//TaskLanguage1.0
	    //if (elementContext.equals(""))
	    //{
	    //    elementContext = context;
	    //}
	    
	    
	    //
	    //if "<in>" 'type' is "" set to the type from the "<argument>".
	    //
		if (elementType == null || elementType.equals(""))
	    {
	        elementType = context;
	    }//if.
	    
	    //TaskLanguage1.0
		//Element elementContextElement = findContext(elementContext);
		
		//
		//get the primitive/complex Element for the "<in>" type.
		//
		org.w3c.dom.Element elementTypeElement = findType(elementType);     
		       
		if (elementTypeElement == null)
		{
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_CANT_FIND_EL"));
		}//if.
		
		
		//
		//get the child nodes of the "<in>" element.
		//            
	    List childList = element.getChildren();
	    
	    //
	    //check if there are any "<string>" elements in this "<in>".	    	    
	    //
	    List stringList = element.getElementsByTagName("string");
	    
	    //
	    //	1. if there are any "<string>".
	    //	2. if (childList.getLength() == 1).
	    //	3. if (childList.getLength() == 0).
	    //

		//TaskLanguage1.0
		/*
		//
        // we've got a nested in here
        //
        if (childList.getLength() > 1)
        {
	        // processing of nested arguments is not supported in TL2	        
	        for (int i = 0; i < childList.getLength(); i++)
	        {
	            Node childNode = childList.item(i);

	            if (childNode instanceof Element)
	            {
	                Element childElement = (Element) childNode;
    	            
                    if (! (childElement.getTagName().equals("in")))
                    {
                      	domCentral.releaseLockWithoutUpdate( this );
                     	domCentral.removeDomManipulator( this );
                        throw new MediatorDomException("EquivalenceProcessor finds element of content of data in is not itself data in");
                    }
    	            
		            scanIn(childElement, elementType, depth + 1);
	            }
    	    }    	    
        }
        else
		*/
		
		//
		//	1. if there are any "<string>" inside the "<in>".
		//
        if(stringList.size() > 0)
        {
        	//
        	//iterate across all the "<string>" nodes.
        	//
        	for(int a=0; a<stringList.size(); ++a)
        	{
        		//
        		//get "<string>" node.
        		//
        		Element stringEle = (Element)stringList.get(a);
        		
				//a <string> must have CDATA and no elements 

        		/*
        		List stringKids = stringEle.getChildren();
        		       		
        		boolean isText = true;        		
        		
        		if(stringKids != null && stringKids.size() > 0)
        		{
        			//isText = (stringKids.item(0) instanceof Text);
        		}//if.
        		*/
        		
        		//
        		//if the "<string>" has 0 child nodes.
        		//
        		if(!stringEle.hasValue() && !stringEle.hasChildren())
        		{
        			//
        			//get the "<string>" type.
        			//
        			String strType = stringEle.getAttributeValue("type");
        			
        			if(strType != null && !strType.equals(""))
        			{
        				//
        				//
        				//	CASE (A):	a string node has 0 child nodes ( eg. "<string></string>" )
        				//				AND
        				//				the string node has 'type' attribute (eg. "<string type="ESS_MEMBER_NAME"></string>").
        				//
        				//
        				
        				//
        				//ONLY PROCESS <string> WHOSE TYPE MATCHES A TYPE IN 'parameters[]'.
        				//
        				boolean typeMatch = false;
        				if(parameters != null)
        				{
	        				for(int b=0; b<parameters.length; ++b)
	        				{
	        					if(parameters[b].equals(strType))
	        					{
	        						//MATCH.
	        						typeMatch = true;
	        						break;
	        					}//if.
	        				}//for.
						}//for.
						
						//
						//MATCH?
						//
						if(!typeMatch)
						{
							//NO MATCH. continue to next <string> in list.
							continue;
						}//if.
						
						        				        	
        				//get the Element for the string type.
        			    org.w3c.dom.Element strTypeEle = (org.w3c.dom.Element)findType(strType);
        			    
        			    if(strTypeEle==null)
        			    {
        			    	domCentral.releaseLockWithoutUpdate( this );
                			domCentral.removeDomManipulator( this );
                    		throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_CANT_FIND_EL_STR"));
        			    }
        			    else
        			    {   
        			    	//
							//only do if the string type Element has attribute 'option="none"'
							//(eg. "<complex alias="ESS_MEMBER_NAME" option="none">" ).
							//
			        		if (strTypeEle.getAttribute(OPTION).equals(NONE))
						    {
						        String value = "";
						        String parameter = stringEle.getAttributeValue(PARAMETER);
				
						        if (parameter == null || parameter.equals(""))
						        {
							        parameter = matchParameter(strType, value);
				
							        if (parameter == null)
							        {
							            parameter = buildParameter(strType);
							        }//if.
				                                
				                    refer++;
							        stringEle.setAttribute(PARAMETER, parameter);
						        }
						        else
						        {
						            checkParameter(strType, value, parameter);
						        }//if/else.
				
						        touchParameter(parameter, value, false);
						    }//if.
						  }//if/else.
					 }
					 else 
					 {
					 	//
        				//
        				//	CASE (B):	a string node has 0 child nodes ( eg. "<string></string>" )
        				//				AND
        				//				the string node has no 'type' attribute (eg. "<string></string>").
        				//
        				//				Note the default should be '<string type="string">'.
        				//				Use built-in type 'string' for the type of "<string>".
        				//				There is no 'option' attribute value for the built-in type 'string'.
        				//
        				
        				//
        				//ONLY PROCESS <string> WHOSE TYPE MATCHES A TYPE IN 'parameters[]'.
        				//
        				boolean typeMatch = false;
        				if(parameters != null)
        				{
	        				for(int b=0; b<parameters.length; ++b)
	        				{
	        					if(parameters[b].equals("string"))
	        					{
	        						//MATCH.
	        						typeMatch = true;
	        						break;
	        					}//if.
	        				}//for.
						}//for.
						
						//
						//MATCH?
						//
						if(!typeMatch)
						{
							//NO MATCH. continue to next <string> in list.
							continue;
						}//if.
						
					 	
						String value = "";
				        String parameter = stringEle.getAttributeValue(PARAMETER);
		
				        if (parameter == null || parameter.equals(""))
				        {
					        parameter = matchParameter("string", value);
		
					        if (parameter == null)
					        {
					            parameter = buildParameter("string");
					        }//if.
		                                
		                    refer++;
					        stringEle.setAttribute(PARAMETER, parameter);
				        }
				        else
				        {
				            checkParameter("string", value, parameter);
				        }//if/else.
		
				        touchParameter(parameter, value, false);
					 }//if/else.
				}				        		
        		//else if( (stringKids.getLength() != 1) || (!isText) )
				else if( stringEle.hasChildren() )
        		{
        			domCentral.releaseLockWithoutUpdate( this );
                	domCentral.removeDomManipulator( this );
                    //throw new MediatorDomException("EquivalenceProcessor finds element of content of data in string is not single text.");
                    throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_FIND_EL_STR"));
        		}
        		else
        		{
        			//
        			//get the "<string>" type.
        			//
        			String strType = stringEle.getAttributeValue("type");
        			
        			//only handle "<string>" nodes that have a 'type'.
        			if(strType != null && !strType.equals(""))
        			{   
        				//
        				//
        				//	CASE (C):	a string node has 1 child Text nodes ( eg. "<string>"DOG"</string>" )
        				//				AND
        				//				the string node has 'type' attribute (eg. "<string type="ESS_MEMBER_NAME">"DOG"</string>").
        				//
        				//
        				
        				//
        				//ONLY PROCESS <string> WHOSE TYPE MATCHES A TYPE IN 'parameters[]'.
        				//
        				boolean typeMatch = false;
        				if(parameters != null)
        				{
	        				for(int b=0; b<parameters.length; ++b)
	        				{
	        					if(parameters[b].equals(strType))
	        					{
	        						//MATCH.
	        						typeMatch = true;
	        						break;
	        					}//if.
	        				}//for.
						}//for.
						
						//
						//MATCH?
						//
						if(!typeMatch)
						{
							//NO MATCH. continue to next <string> in list.
							continue;
						}//if.
						
        			
        			    //get the Element for the string type.
        			    org.w3c.dom.Element strTypeEle = (org.w3c.dom.Element)findType(strType);
        			    
        			    if(strTypeEle==null)
        			    {
        			    	domCentral.releaseLockWithoutUpdate( this );
                			domCentral.removeDomManipulator( this );
                    		throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_CANT_FIND_EL_STR"));
        			    }
        			    else
        			    {   
							//
							//only do if the string type Element has attribute 'option="none"'
							//(eg. "<complex alias="ESS_MEMBER_NAME" option="none">" ).
							//
        			    	if (strTypeEle.getAttribute(OPTION).equals(NONE))
						    {
						    	//Text stringText = (Text)stringKids.item(0);
						        //String value = stringText.getNodeValue();
								String value = stringEle.getElmtVal().getValueString();
						        
						        String parameter = stringEle.getAttributeValue(PARAMETER);
				
						        if (parameter == null || parameter.equals(""))
						        {
							        parameter = matchParameter(strType, value);
				
							        if (parameter == null)
							        {
							            parameter = buildParameter(strType);
							        }//if.
				                                
				                    refer++;
							        stringEle.setAttribute(PARAMETER, parameter);
						        }
						        else
						        {
						            checkParameter(strType, value, parameter);
						        }//if/else.
				
						        touchParameter(parameter, value, false);
						    }//if.						            					
        				}//if/else.
        			}
        			else
        			{
        				//
        				//
        				//	CASE (D):	a string node has 1 child Text nodes ( eg. "<string>"DOG"</string>" )
        				//				AND
        				//				the string node has no 'type' attribute (eg. "<string>"DOG"</string>").
        				//
        				//				Note the default should be '<string type="string">'.
        				//				Use built-in type 'string' for the type of "<string>".
        				//				There is no 'option' attribute value for the built-in type 'string'.
        				//
        				
        				//
        				//ONLY PROCESS <string> WHOSE TYPE MATCHES A TYPE IN 'parameters[]'.
        				//
        				boolean typeMatch = false;
        				if(parameters != null)
        				{
	        				for(int b=0; b<parameters.length; ++b)
	        				{
	        					if(parameters[b].equals("string"))
	        					{
	        						//MATCH.
	        						typeMatch = true;
	        						break;
	        					}//if.
	        				}//for.
						}//for.
						
						//
						//MATCH?
						//
						if(!typeMatch)
						{
							//NO MATCH. continue to next <string> in list.
							continue;
						}//if.
						
					 	
						//Text stringText = (Text)stringKids.item(0);
						//String value = stringText.getNodeValue();
						String value = stringEle.getElmtVal().getValueString();
				        String parameter = stringEle.getAttributeValue(PARAMETER);
		
				        if (parameter == null || parameter.equals(""))
				        {
					        parameter = matchParameter("string", value);
		
					        if (parameter == null)
					        {
					            parameter = buildParameter("string");
					        }//if.
		                                
		                    refer++;
					        stringEle.setAttribute(PARAMETER, parameter);
				        }
				        else
				        {
				            checkParameter("string", value, parameter);
				        }//if/else.
		
				        touchParameter(parameter, value, false);
        			}//if/else.
        			
        		}//if/else.
        	}//for.
        }
        //
        //	2. if (childList.getLength() == 1).
        // 
		else if (element.hasValue() || element.hasChildren()) // this is a simple "in" 
        {
        	//
        	//child node MUST BE a Text node.
        	//
	        //Element childNode = (Element)childList.get(0);

	        //if(!(childNode instanceof Text))
			if(!element.hasValue())
	        {
	        	
				//TaskLanguage1.0
				//Element childElement = (Element) childNode;    	            
				//if (! (childElement.getTagName().equals("in")))
				//{
					
            	domCentral.releaseLockWithoutUpdate( this );
            	domCentral.removeDomManipulator( this );
                throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_FIND_CONT_DATA"));

				//TaskLanguage1.0                
				//}    	            
				//scanIn(childElement, elementType, depth + 1);

	        }
	        else //TaskLanguage1.0 //if (childNode instanceof Text)  // reached the leaf
	        { 
	        	//
	        	//get the 'option' attribute of the primitive/complex Element.
	        	//
		        if (elementTypeElement.getAttribute(OPTION).equals(NONE)) 
		        {   
		            // get the value of this node 
		            //String value = (String) childNode.getNodeValue();
		            String value = element.getElmtVal().getValueString();
		            // check if there is already a parameter associated with this element
		            String parameter = element.getAttributeValue(PARAMETER);

                    // if there is not ...
		            if (parameter == null || parameter.equals(""))
		            {
		                // ... try to find a matching one
			            parameter = matchParameter(elementType, value);

                        // and if there is no matching parameter ...
			            if (parameter == null)
			            {
			                // ... create a new one
			                parameter = buildParameter(elementType);
			            }
                                
                        refer++;
                        // update the element with the NEW parameter reference
			            element.setAttribute(PARAMETER, parameter);
		            }
		            else
		            {
		                checkParameter(elementType, value, parameter);
		            }

		            touchParameter(parameter, value, false);
		        }//if.
		    }//if/else.
    	}
    	//
    	//	3. if (childList.getLength() == 0).
    	//
    	else   // child count must be zero ???
    	{
		    if (elementTypeElement.getAttribute(OPTION).equals(NONE))
		    {
		        String value = "";
		        String parameter = element.getAttributeValue(PARAMETER);

		        if (parameter == null || parameter.equals(""))
		        {
			        parameter = matchParameter(elementType, value);

			        if (parameter == null)
			        {
			            parameter = buildParameter(elementType);
			        }//if.
                                
                    refer++;
			        element.setAttribute(PARAMETER, parameter);
		        }
		        else
		        {
		            checkParameter(elementType, value, parameter);
		        }//if/else.

		        touchParameter(parameter, value, false);
		    }//if.
    	}//if/else.    	    	
    }//function.


 
    /**
     * Scans the provided element of type "out" and sets its parameter attribute
     * if it has not been set yet.
     * If this element's peer is not null the parameter attribute for this
     * "out" element has to be equal to the one of its peer (an "in" element).
     *
     * @param element an "out" element retrieved from the usecase
     * @param context a string describing the context of the "out" element in the
     *        application document the argument <code>element</code> is associated with
     * @param peer <code>element</code>'s peer element; if <code>element</code> is
     *        the child of a "data" element with the intent "inout" there will be 
     *        another child of type "in" which is specified in this argument)
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if there is no "context" element of the given name, the element
     *            is nested or if the peer element has its parameter attribute not yet set
     */
    private void scanOut(Element element, String context, Element peer) throws MediatorDomException, SDOMException
    {    	    	
	    String elementType = element.getAttributeValue(TYPE);

	    if (elementType == null || elementType.equals(""))
	    {
	        elementType = context;
	    }

		org.w3c.dom.Element elementTypeElement = findType(elementType);
		            
		if (! (elementTypeElement != null))
		{
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_CANT_FIND_CONTEXT"));
		}
		            
		if (elementTypeElement.getAttribute("option").equals("none"))
		{
		    //Node childNode = element.getFirstChild();
		    
		    String childValue = null;
		    
		    //if (childNode != null)
		    if (element.hasValue() || element.hasChildren())
		    {
    		    //if (! (childNode instanceof Text))
    		    if (element.hasChildren())
    		    {
                	//non-textual content of <out> elements is allowed in TL2
                	//but we won't scan it
                	return;
                	
                	//domCentral.releaseLockWithoutUpdate( this );
                	//domCentral.removeDomManipulator( this );
                    //throw new MediatorDomException("EquivalenceProcessor find non text content in data out element");
    		    }
    		    
    		    //childValue = (String) childNode.getNodeValue();
				childValue = element.getElmtVal().getValueString();
    		}
    		
    		if (childValue == null)
    		{
    		    childValue = "";
    		}
		    
	        String value = childValue;
	        String parameter = element.getAttributeValue(PARAMETER);
		    
		    if (parameter == null || parameter.equals(""))
		    {
	            if (peer != null)
	            {
	                parameter = peer.getAttributeValue(PARAMETER);

	                if (parameter == null || parameter.equals(""))
	                {
                     	domCentral.releaseLockWithoutUpdate( this );
                    	domCentral.removeDomManipulator( this );	                    
                        throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DATA_OUT_PEER"));
	                }
	            }
	            else
	            {
	                parameter = buildParameter(elementType);
	            }

    	        element.setAttribute(PARAMETER, parameter);
    	    }
	        
	        //System.out.println("lookup parameter "+parameter+" with value "+value);
	        touchParameter(parameter, value, true);
	    }	    	    
    }


//TaskLanguage1.0
    /**
     * Returns a context element specified by its name.
     * Retrieved from contextHash
     *
     * @param name the context's name
     * @return the context element associated with the given name
     */
/*
    private Element findContext(String name) throws MediatorDomException
    {
	    return (Element) contextHash.get(name);
    }
*/


    /**
     * Returns a primitive or complex element specified by its name.
     * Retrieved using the TypeHelper.
     *
     * @param name the type's name
     * @return the primitive or complex element associated with the given name
     */
    private org.w3c.dom.Element findType(String name) throws MediatorDomException
    {
		com.scapatech.utils.type.TypeHelper th = domCentral.getTypeHelper();
	    return th.getTypeElement(name);
    }


    /**
     * Returns a procedure element specified by its name. Retrieved from the
     * procedure hash table.
     *
     * @param name the procedure's name
     * @return the procedure element associated with the given name
     */
    private org.w3c.dom.Element findProcedure(String name) throws MediatorDomException
    {
	    return (org.w3c.dom.Element) procedureHash.get(name);
    }


    /**
     * Retrieves a <code>ParameterHolder</code> instance based on the name
     * of the "parameter" element that it stores.
     *
     * @param name the name of the parameter stored by the returned 
     *        <code>ParameterHolder</code>
     * @return an instance of <code>ParameterHolder</code>
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            currently not ...
     */
    private ParameterHolder findParameter(String name) throws MediatorDomException
    {
        ParameterHolder holder = (ParameterHolder) parameterHash.get(name);

	    return holder;
    }
    
    private String getUniqueParameterName(String context)
    {
    	String nameBase = "P_" + context.toUpperCase() + "_";
    	int i = 1;
    	
    	while (parameterHash.get(nameBase + i) != null)
    		i++;
    	
    	return nameBase + i;
    }


    /**
     * Creates a new "parameter" element and appends it as a child node to
     * the "declare" element.
     *
     * @param context the value of the new "parameter" element's context attribute
     * @return the value of the new "parameter" element's name attribute which serves
     *         as a unique identifier for this element
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if the newly created identifier for the new parameter already exists
     */
    private String buildParameter(String context) throws MediatorDomException, SDOMException
    {
	    // WARNING - parameter name generator does not prevent name replication
//String name = "P" + parameterHash.size();

    	/*
		StringBuffer name_buffer = new StringBuffer();
		name_buffer.append("P");
		name_buffer.append(getShortConnectorName());
		name_buffer.append(context.toUpperCase() + "__");
		name_buffer.append(parameterHash.size());
		String name = name_buffer.toString();

	    if (findParameter(name) != null)
	    {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(TestEditorPlugin.getString("EQUI_PROCES_MEDI_DOM_EXC_CANT_AVOID_REPLI"));
	    }
	    */
	    
	    String name = getUniqueParameterName(context);

	    Element element = usecase.createElement(PARAMETER, null);
	    element.setAttribute(NAME, name);
	    element.setAttribute(VARIABLE, FALSE);
	    
	    //TaskLanguage1.0
	    //element.setAttribute(TYPE, CONTEXT);
	    //element.setAttribute(CONTEXT, context);
	    
	    element.setAttribute(TYPE, context);
	    
	    declare.addChild(element);

	    ParameterHolder holder = new ParameterHolder(element);
	    parameterHash.put(name, holder);

	    return name;
   }


   /**
    * Sets the value for a parameter element and its attributes where required. 
    * 
    * @param name the name of the parameter for which a value has to be set
    * @param value the parameter value
    * @param outness specifies whether this method was called while scanning
    *        an "in" or "out" element
    * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
    *            currently not ...
    */
   private void touchParameter(String name, String value, boolean outness) throws MediatorDomException, SDOMException
   {
        ParameterHolder holder = (ParameterHolder) parameterHash.get(name);

	    holder.value = value;
	    holder.order = order++;
	    holder.count++;

	    if (outness)
	    {
   		    holder.element.setAttribute(VARIABLE, TRUE);
	    }

	    if (! holder.setup)
	    {
		    Element element = usecase.createElement(SAMPLED, null);

	        element.setAttribute(INTENT, IN);
		    
		    if (outness)
		    {
		        element.setAttribute(INTENT, OUT);
		    }

		    //Text text = usecase.createTextNode(value);
		    //element.appendChild(text);
		    element.setElmtVal(value);
		    holder.element.addChild(element);

	        holder.setup = true;
	    }
    }


    /**
     * During the process of identifying equivalences, elements for which an equivalence 
     * has to be established, have to be matched against already created parameters
     * before creating a new one. This is done by using the context associated with the
     * currently scanned "in" or "out" element and the element's value.
     * If a matching parameter has been found its name will be returned by this 
     * method.
     *
     * @param context the name of the context the currently scanned "in" or "out" element
     *        is associated with
     * @param value the value of the currently scanned "in" or "out" element
     * @return the attribute value of the parameter element which matches the combination
     *         of <code>context</code> and <code>value</code> provided as arguments
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            currently not ...
     */
    private String matchParameter(String context, String value) throws MediatorDomException
    {
	    ParameterHolder selected = null;

        // get all parameters stored so far
	    Enumeration elements = parameterHash.elements();

        // and try to match one of them against the current combination of context and value
	    while (elements.hasMoreElements())
	    {
	        ParameterHolder holder = (ParameterHolder) elements.nextElement();
    	    
	        //if (holder.element.getAttribute(CONTEXT).equals(context))
	        if (holder.element.getAttributeValue(TYPE).equals(context))
	        {
		        if (holder.value.equals(value))
		        {
		            if (selected != null)
		            {
			            // WARNING - parameter match conflicts exist here ...
			            if (selected.order < holder.order)
			            { 
			                selected = holder;
			            }
		            }
		            else
		            {
    			        selected = holder;
		            }
		        }
	        }
	    }

        // if there was a match retrieve the name of the parameter
        // should be something like i.e. "P4"
	    if (selected != null)
	    {
	        return selected.element.getAttributeValue(NAME);
	    }

    	return null;
    }


    /**
     * Verifies that the parameter specified by its name in the third argument of this
     * method matches the context and value given in the first and second argument.
     *
     * @param context the name of the context a scanned "in" or "out" element
     *        is associated with
     * @param value the value of a scanned "in" or "out" element
     * @param parameter a string specifying a parameter name
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException
     *            if no parameter of the given name can be found or the found parameter 
     *            does not match the given context and value
     */
    private void checkParameter(String context, String value, String parameter) throws MediatorDomException
    {
        ParameterHolder holder = findParameter(parameter);
        
        if (holder == null)
        {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_CANT_FIND_PAR"));
        }
        
        //TaskLanguage1.0
	    //if (! holder.element.getAttribute(CONTEXT).equals(context))
	    
	    if (! holder.element.getAttributeValue(TYPE).equals(context))
	    {
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_FIND_COTXT_MIS"));
	    }
	    
        //System.out.println("passed value: " + value);
        //System.out.println("parameter: " + parameter);
        //System.out.println("parameter value: " + holder.value);

		if (! holder.value.equals(value))
		{
        	domCentral.releaseLockWithoutUpdate( this );
        	domCentral.removeDomManipulator( this );
            throw new MediatorDomException(MediatorStrings.getString("EQUI_PROCES_MEDI_DOM_EXCP_FIND_VALUE_MIS"));
		}
    }


    /**
     * A custom inner class store a "parameter" element and allow easy 
     * access to the elements textual content and attribute values.
     */
    class ParameterHolder
    {
	    Element element = null;
        String  value = null;
        int     order = -1;
        int     count = 0;
	    boolean setup = false;

        /**
         * Creates an instance of <code>ParameterHolder</code>.
         *
         * @param the "parameter" element stored by this object.
         */
	    ParameterHolder(Element element)
	    {
	        this.element = element;
	    }
    }
    
    
    /**
     * Removes "start" and "finish" marksfrom the usecase.
     */
/*
    private void wipeMarks()
    {
        // delete marks found in the current document
        NodeList markList = execute.getElementsByTagName(MARK);
        
        if (markList.getLength() > 0)
        {
            displayer.setStatus("EquivalenceProcessor: Deleting mark elements because parameterisation has been changed");
        }
        
        while ( markList.getLength() > 0 )
        {
            execute.removeChild( markList.item(0) );
        }
    }
*/
}//class.
