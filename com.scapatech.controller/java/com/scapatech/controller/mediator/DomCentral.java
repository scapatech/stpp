package com.scapatech.controller.mediator;

import java.io.File;
import java.io.StringWriter;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import org.w3c.dom.Attr;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import com.scapatech.sdom.SDOMException;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.document.UsecaseTags;
import com.scapatech.utils.type.TypeHelper;
import com.scapatech.utils.type.TypeHelperException;


/**
 * Utility class for controlling and synchronising access to the usecase and application
 * Documents.  Only classes which implement the DomManipulator interface are allowed
 * to register to receive access to the usecase.  To gain access to the usecase, a given
 * DomManipulator must register itself and then attempt to gain a lock on the usecase, which
 * will be refused if another DomManipulator has already obtained a lock.  DomCentral takes
 * an emergency back-up of the usecase before the lock is given, and this can be used to
 * restore.  Note that DomCentral is not currently secure.  Once an object has released
 * its lock on the usecase document, it still has access to it, and could, if the programmer
 * wanted, continue to write into the document while the document was locked by another
 * object.  If this happens, user interface problems will swiftly and unpredictably follow. <br>
 * 
 * DomCentral also has the ability to create the usecase, either from scratch
 * or from file, and to save (these functions are performed using the DocumentHelper class -
 * DomCentral itself has no file access.)  There is also a set of hashtables used by various
 * parts of the user interface.  These allows quick access either to procedures in the
 * application document, the TreeNode objects in TreeControl which reflect the structure of
 * the usecase document, or the parameters in the usecase document. <br>
 * 
 * DomCentral does not currently monitor changes in the usecase, but instead relies on
 * objects to tell it that they have written changes into it.  This slightly unsatisfactory
 * way of doing things is how MediatorFrame knows whether it needs to offer a save dialog
 * on exiting. <br>
 * 
 * DomCentral is a class which is used by many of the classes used by TaskBench, and for
 * this reason has become a repository for certain functions which are not directly
 * related to control of the usecase document.  You can access CopyControl, which controls
 * copy and pasting, and the Displayer class, which provides access to certain features
 * of the user interface. <br>
 *  
 * @see com.scapatech.IDomManipulator.core.testui.mediator.scapa.mediator.DomManipulator
 *
 *	@author		Steven McGovern etc..
 *	@version	2.0, 04/07/03
 */
public class DomCentral
{
	/**
	 * The standard number of letters used in a line in message boxes before a newline is 
	 * inserted
	 *
	 * @see #addNewlines( String, int )
	 */
    public final static int LETTERS_IN_LINE = 55;

	private boolean		changed = false;    
	private boolean		backupOnLockRelease = true;

    private Displayer   displayer;

    private Document    	application;
    private Document		backupUsecase;
    private Document		emergencyBackup;
    private Document    	usecase;
    private DocumentHelper  documentHelper = new DocumentHelper();
    
    private IDomManipulator  locker = null;

    private Hashtable   procedureHashtable;
    private Hashtable   treeNodeHashtable;
    private Hashtable   parameterHashtable;

    private Vector      	domManipulators = new Vector();
    
    private TypeHelper		typeHelper = null;
    
    private String testComponentName;
    private String testCaseName;
    
    public DomCentral(Object silly)
    {
    }

    /**
     * Registers a new DomManipulator.  If the usecase has already been set, this calls
     * the DomManipulator's display method.  If there is a lock on the usecase, the 
     * DomManipulator's freeze method is called
     * 
     * @param dm A registering DomManipulator
     */
    public void addDomManipulator(IDomManipulator dm) 
    {
        domManipulators.addElement( dm );    
        if ( usecase != null )
        {
            dm.display( usecase );
        }
        if ( locker != null )
        {
            dm.freeze(); 
        }
    }
    
    /** 
     * Utility function which allows strings to be split up to include new lines after a specified 
     * number of characters - useful for displaying in JOptionPane so you don't get a ridiculous 
     * number of characters appearing on one line
     *
     * @param input A text string
     * @param after The minimum number of characters after which a new line will be inserted
     * @return A string with inserted newlines
     */
    public String addNewlines( String input, int after )
    {
    	StringBuffer sb = new StringBuffer();
    	int counter = 0;
		if ( input == null )
		{
			//return "Attempted to add new lines by passing a null string";
			return MediatorStrings.getString("DOM_CENTRAL_RETURN_ATT_ADD_NEW_LINES");
		}
    	for ( int i=0; i<input.length(); i++ )
    	{
    		char c = input.charAt( i );
    		if ( c == ' ' )
    		{
    			if ( counter > after )
    			{
    				sb.append( '\n' );
    				counter = 0;
    			}
    			else
    			{
    				sb.append( c );
    				counter++;
    			}
    		}
    		else if ( c == '\r' )
    		{
    			// ignore
    		}
    		else if ( c == '\n' )
    		{
    			sb.append( c );
    			counter = 0;
    		}
    		else
    		{
    			sb.append( c );
    			counter++;
    		}
    	}
    	return sb.toString();
    }
    
    /**
     * Clones the current usecase
     *
     * @return The cloned usecase
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If a DocumentHelperException is thrown
     * during the cloning process
     * @see #createEmergencyBackup
     */
    public org.w3c.dom.Document cloneUsecase( ) throws MediatorDomException
    {
        if ( usecase == null )
        {
            throw (new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_TRIED_TO_CLONE") ) );
        }
        try
        {
	        Document newDoc = documentHelper.cloneDocument(usecase);
            return newDoc;
        }
        catch ( DocumentHelperException e )
        {
            throw new MediatorDomException( e.getMessage() );
        }
    }
    
	/**
	 * Goes through a given NodeList and checks that all the nodes in it are instances of
	 * Text
	 *
	 * @param list A NodeList of nodes
	 * @return If all the nodes in the NodeList are Texts
	 */
	public boolean containsOnlyText( NodeList list)
	{
		int count = list.getLength();
		for ( int i=0; i<count; i++ )
		{
			Node node = list.item( i );
			if ( !( node instanceof Text ) )
			{
				return false;
			}
		}
		return true;
	}
	
    /**
     * Returns a count of registered DomManipulators
     *
     * @return The number of registered DomManipulators
     */
        public int countDomManipulators()
    {
    	return domManipulators.size();
    }
    
    /**
     * Recreates the usecase as a blank document
     * 
     * @param dm A DomManipulator (which must be currently holding a lock)
     * @param input The name of an application
     * @return A blank document, or rather a document which has nothing below the execute and
     * declare nodes
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the DomManipulator does not have a lock, or if DocumentHelper throws a
     * DocumentHelperException
     */
    public org.w3c.dom.Document createBlankDocument( IDomManipulator dm, String input ) 
    							throws MediatorDomException
    {
        if ( locker != dm )
        {
            throw ( new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CANT_CREATE_DOC") ) );
        }
        if ( usecase != null )
        {
            System.out.println( "Warning overwriting existing document" );
        }
        try
        {
            usecase = documentHelper.blankDocument( input );                        
            return usecase;
        }
        catch ( DocumentHelperException e )
        {
           throw ( new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CREATE_DOC")+" " + e.getMessage() ) ); 
        }
    }
    
    /**
     * Creates an emergency backup of the current Document
     *
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the cloning process fails
     * @see #cloneUsecase
     */
    public void createEmergencyBackup()
        throws MediatorDomException
    {
        emergencyBackup = cloneUsecase();
    }
    
	/**
	 * Creates a new api call.  The element input is taken from the application
	 * document.  A new &lt;call&gt; element is created with the same name, number and
	 * type of data elements.  This &lt;call&gt; element is put into the domTree
	 * according to the place indicated by the selection on the JTree.
	 *
	 * @param dm The locking DomManipulator
	 * @param procedure The &lt;procedure&gt; Element from the application document
	 * @param existingCall The &lt;call&gt; which the new call will be inserted before.  We are 
	 * expecting that this will be a api call element from the appropriate part of the usecase
	 * document
	 * @param duration The estimated duration of the call 
	 */
	public Element createNewApiCall( IDomManipulator dm, 
									 Element procedure, 
									 Element existingCall,
									 int duration )
		throws MediatorDomException
	{
		//
		// We only allow this to take place if the DomManipulator currently has a lock on 
		// the usecase
		//
		if ( dm != locker )
		{
			//throw new MediatorDomException( "DomCentral.createNewApiCall() - attempt by " +
 				//							"DomManipulator to write into dom tree without " +
 					//						"having a lock" );
			throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CREATE_API_CALL")+" " +
											MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CREATE_API_CALL1")+" " +
											MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CREATE_API_CALL2") );
		}
		
		String procedureName = procedure.getAttribute( "name" );
		
		//
		// The procedure Element is the template about which we create the call Element. We go through
		// the child Elements of the procedure and create corresponding Elements for our new
		// <call> Element
		//
	    Element call = usecase.createElement( "call" );
	    call.setAttribute( "procedure", procedureName );
	    call.setAttribute( "duration", duration + "" );
	    call.setAttribute( "return", "0" );
	    
	    //
	    // Create the child Elements (<data> in the task corresponds to <argument> in the application
	    //
        NodeList arguments = procedure.getElementsByTagName( "argument" );
        int argsCount = arguments.getLength();
        for (int i=0; i<argsCount; i++)
        {
        	Element argument = (Element) arguments.item( i );
            Element data = usecase.createElement( "data" );
            call.appendChild( data );
            String argumentIntent = argument.getAttribute( "intent" );
            
            //
            //old.
            //TaskLanguage 1.0.
            //
            //String argumentContext = argument.getAttribute( "context" );
            
            String argumentType = argument.getAttribute( "type" );
            
            TypeHelper th = getTypeHelper();
            
            if ( ( argumentIntent.equals("") ) || ( argumentIntent.equals( "in" ) ) )
            {
                Element in = usecase.createElement( "in" );
                data.appendChild( in );
                try {
                	List defaultValues = th.createDefaultFieldsForType(usecase, argumentType);
                	//System.out.println("Def.Vals. "+defaultValues.size()+"\n"+defaultValues);
                	for (int ii = 0; ii < defaultValues.size(); ii++) {
                		in.appendChild((Node)defaultValues.get(ii));	
                	}
                } catch(TypeHelperException ex) {
                	throw new MediatorDomException(ex.getMessage());	
                }
                //Text text = usecase.createTextNode( "" );
                //in.appendChild( text );
            }
            else if ( argumentIntent.equals( "out" ) )
            {
                Element out = usecase.createElement( "out" );
                data.appendChild( out );
                try {
                	List defaultValues = th.createDefaultFieldsForType(usecase, argumentType);
                	//System.out.println("Def.Vals. "+defaultValues.size()+"\n"+defaultValues);
                	for (int ii = 0; ii < defaultValues.size(); ii++) {
                		out.appendChild((Node)defaultValues.get(ii));	
                	}
                } catch(TypeHelperException ex) {
                	throw new MediatorDomException(ex.getMessage());	
                }
                
                //Text text = usecase.createTextNode( "" );
                //out.appendChild( text );
            }
            else if ( argumentIntent.equals( "inout" ) )
            {
                Element in = usecase.createElement( "in" );
                Element out = usecase.createElement( "out" );
                data.appendChild( in );
                data.appendChild( out );
                
                try {
                	List defaultInValues = th.createDefaultFieldsForType(usecase, argumentType);
                	List defaultOutValues = th.createDefaultFieldsForType(usecase, argumentType);
                	for (int ii = 0; ii < defaultInValues.size(); ii++) {
                		in.appendChild((Node)defaultInValues.get(ii));	
                	}
                	for (int ii = 0; ii < defaultOutValues.size(); ii++) {
                		out.appendChild((Node)defaultOutValues.get(ii));	
                	}
                } catch(TypeHelperException ex) {
                	throw new MediatorDomException(ex.getMessage());	
                }
                
                //Text inText = usecase.createTextNode( "" );
                //Text outText = usecase.createTextNode( "" );
                //in.appendChild( inText );
                //out.appendChild( outText );
            }
        }
        
        NodeList executes = usecase.getDocumentElement().getElementsByTagName( "execute" );
        //
        // Shouldn't be able to happen, but let's just check
        //
        if ( executes.getLength() != 1 )
        {
        	throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_USECASE")+" " +
        									MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_USECASE1") + 
        									executes.getLength() + ")" );
        }
        
        Element execute = (Element) executes.item( 0 );
        
        //
        // Now we've created our <call>, we have to put it in the right position
        //
        try
        {
        	execute.insertBefore( call, existingCall );
        }
        catch ( DOMException e )
        {
        	throw new MediatorDomException( e.getMessage() );
        }

        return call;
    }
    
    /**
     * Creates usecase and application documents from a file input
     *
     * @param name The full path name of the saved file
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException if some part of the creation process
     * fails
     */    
    public void createUsecaseFromFile( String name ) throws MediatorDomException
    {     
    	System.out.println("DomCentral.createUsecaseFromFile...");
		
		try
		{
		    if ( name  == null )
		    {
    			throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CANT_CREATE_FILE") );
		    }
		    else
		    {
			    Document uc = documentHelper.fetchScapaDocFromXMLContainer(name, true);
	            Element usecasePrime = uc.getDocumentElement();
	            String appName = usecasePrime.getAttribute( "application" );
	            setApplication( appName );
	            	            
	            check_usecase(usecasePrime);
	            
	            if(documentHelper.taskConverted(name))
	            {
	            	//
	            	//the ".task" was converted from TL1.0 to TL2.0.
	            	//set the usecase as having been modified.
	            	//
	            	this.setChanged(true);
	            }//if.	            
	            
	            usecase = uc;
	            setParameterHashtable();
		    }
		}
		catch (DocumentHelperException e1)
		{
		    throw new MediatorDomException( MediatorStrings.getString("DOM_CNETRAL_MEDI_EXCP_DOCHELPEREXCP")+" " + e1.getMessage() );
		}				
		catch(Exception ex)
		{
			throw (new MediatorDomException(ex.getMessage()));
			
		}//try/catch.
		
		System.out.println("DomCentral.createUsecaseFromFile...done.");
	}
	
	public void createUsecaseFromString(String str, boolean validate) throws MediatorDomException
	{     
		try
		{
			if ( str  == null )
			{
				throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CANT_CREATE_FILE") );
			}
			else
			{
				Document uc = documentHelper.fetchScapaDocFromXMLContainer(str, validate);
				
				Element usecasePrime = uc.getDocumentElement();
				String appName = usecasePrime.getAttribute( "application" );
				setApplication( appName );
	            	            
				check_usecase(usecasePrime);
	            
				/*
				if(documentHelper.taskConverted(name))
				{
					//
					//the ".task" was converted from TL1.0 to TL2.0.
					//set the usecase as having been modified.
					//
					this.setChanged(true);
				}//if.
				*/	            
	            
				usecase = uc;
				
				setParameterHashtable();
			}
		}
		catch (DocumentHelperException e1)
		{
			throw new MediatorDomException( MediatorStrings.getString("DOM_CNETRAL_MEDI_EXCP_DOCHELPEREXCP")+" " + e1.getMessage() );
		}				
		catch(Exception ex)
		{
			throw (new MediatorDomException(ex.getMessage()));
			
		}//try/catch.
	}
	
	public void setUsecase(Document usecase, String applicationName)
	{
		try
		{
			Element usecasePrime = usecase.getDocumentElement();
			//String appName = usecasePrime.getAttribute( "application" );
			//setApplication( appName );
			
			setApplication( applicationName );
			
			this.usecase = usecase;
			setParameterHashtable();
		}
		catch(MediatorDomException e)
		{
			System.out.println("DomCentral.setUsecase() caught " + e);
		}
	}
	
	public void setTestComponentName(String tcName)
	{
		testComponentName = tcName;
	}

	public void setTestCaseName(String tcName)
	{
		testCaseName = tcName;
	}
	
	public String getTestComponentName()
	{
		return testComponentName;
	}

	public String getTestCaseName()
	{
		return testCaseName;
	}

	public String convertUsecaseToString()
	{
		return documentHelper.convertDocumentToString(usecase);
	}
	
	
	/**
	 *	This will determine if the given Node is a "field" node contained in a complex type
	 *	serialization. Note that sequences of "<string>" nodes contained inside "field" nodes
	 *	will return "".
	 *
	 *	@param node		The node to check.
	 *	@return rtn		The complex type name.
	 */
	public String isComplexFieldNode(Node node)
	{						
		String rtn = "";
		
		//
		//null check.
		//
		if(node == null)
		{
			rtn = "";
			return (rtn);
		}//if.
		
		//
		//get the "<call>" node.
		//
		Node callNode = node;		
		String key = "";		
		
		while(callNode != null)
		{
			//
			//break once the "<call>" node is found.
			//
			if(callNode.getNodeName().equals("call"))
			{
				if(Element.class.isInstance(callNode))
				{
					if(!((Element)callNode).getAttribute("procedure").equals(""))
					{
						//found the "<call>" node.
						break;
					}//if.
				}//if.
			}
			else
			{				
				if(callNode.getNodeName().equals("data"))
				{
					//do nothing.
				}
				else if(callNode.getNodeName().equals("in"))
				{
					//do nothing.
				}			
				else if(callNode.getNodeName().equals("out"))
				{
					//do nothing.
				}
				else
				{
					//
					//build up the string key.
					//
					if(key.equals(""))
					{
						//
						//initial part of key.
						//
						key = callNode.getNodeName();
					}
					else
					{
						//
						//adding to key.
						//
						key = callNode.getNodeName() + " " + key;
					}//if/else.
				}//if/else.
				//
				//try the parent node.
				//				
				callNode = callNode.getParentNode();
				
			}//if/else.
		}//while.
		
		if(callNode == null)
		{												
			rtn = "";
			return (rtn);
		}//if.				
		

		/**		 
		 *	The 'type' needs to be the type of the "field".
		 *
		 *	Need to get the "<field>" element, then get the "<complex>"
		 *	which will be its parent node, then get the "name"/"alias" attribute.		 	 
		 */
		Element fldElem = this.getTypeHelper().getComplexFieldElementUsingKey(key);		
		
		//
		//if 'fldElem' is 'null' then the 'node' is not a complex field node.
		//
		if(fldElem != null)
		{
			//
			//yes.
			//
			
			//
			//try to get the "<complex>" element.
			//
			Element cmplxEle = (Element)fldElem.getParentNode();			
			if(cmplxEle != null)
			{
				String name = cmplxEle.getAttribute("name");
				String alias = cmplxEle.getAttribute("alias");						
				if(name.equals(""))
				{
					//
					//use the 'alias'.
					//					
					name = alias;
				}//if.
				
				
				//
				//return the 'name'/'alias' of the complex type that this field is from.
				//				
				rtn = name;
				return (rtn);
			}
			else
			{
				//
				//"<field>" node has no parent.
				//
				rtn = "";
				return (rtn);
			}//if.
		}
		else
		{
			//
			//no "<field>" node.
			//
			rtn = "";
			return (rtn);
		}//if/else.
																	
	}//end 'isComplexFieldNode' function.
	
		
	/**	 
	 *	@param inNode		The in node.
	 *	@param stringNode	The string node.
	 *	@return rtn			The index of the string node.
	 */
	public static int getStringNodeIndex(Node inNode, Node stringNode)
	{
		int rtn = -1;
		
		//
		//null check.
		//
		if(inNode==null || stringNode==null)
		{						
			rtn = -1;
			return (rtn);
		}//if.
		
		
		NodeList kids = ((Element)inNode).getElementsByTagName("string");
		int kidsCount = kids.getLength();
		
		for(int a=0; a<kidsCount; ++a)
		{			
			Node current = kids.item(a);
			
			if(current.equals(stringNode))
			{
				//
				//found the "<string>" node index.
				//
				rtn = a;
				return (rtn);
			}//if.
			
		}//for.
		
				
		rtn = -1;		
		return (rtn);
		
	}//end 'getStringNodeIndex' function.
	
		
	/**
	 *	@param callNode		The call node.
	 *	@param dataNode		The data node.
	 *	@return rtn			The index of the data node.
	 */
	public static int getDataNodeIndex(Node callNode, Node dataNode)
	{
		int rtn = -1;
		
		//
		//null check.
		//
		if(callNode==null || dataNode==null)
		{
			rtn = -1;
			return (rtn);
		}//if.
		
		
		NodeList kids = ((Element)callNode).getElementsByTagName("data");
		int kidsCount = kids.getLength();
		
		for(int a=0; a<kidsCount; ++a)
		{
			Node current = kids.item(a);
			
			if(current.equals(dataNode))
			{
				//
				//found the "<data>" node index.
				//
				rtn = a;
				return (rtn);
			}//if.
			
		}//for.
		
		
		rtn = -1;		
		return (rtn);
		
	}//end 'getDataNodeIndex' function.
	 
	/**
	 *	@param callNode		The call node.
	 *	@param dataNode		The data node.
	 *	@return rtn			The index of the data node.
	 */
	public static int getDataNodeIndex(com.scapatech.sdom.Element callNode, com.scapatech.sdom.Element dataNode)
	{
		int rtn = -1;
		
		//
		//null check.
		//
		if(callNode==null || dataNode==null)
		{
			rtn = -1;
			return (rtn);
		}//if.
		
		
		List kids = ((com.scapatech.sdom.Element)callNode).getElementsByTagName("data");
		
		for(int a=0; a<kids.size(); ++a)
		{
			com.scapatech.sdom.Element current = (com.scapatech.sdom.Element)kids.get(a);
			
			if(current.equals(dataNode))
			{
				//
				//found the "<data>" node index.
				//
				rtn = a;
				return (rtn);
			}//if.
			
		}//for.
		
		
		rtn = -1;		
		return (rtn);
		
	}//end 'getDataNodeIndex' function.

		
	/**	 
	 *	@param dataEle			The "<data>" element.
	 *	@return rtn				Does the data have a type.
	 */
	public static boolean dataElementHasType(Element dataEle)
	{				
		boolean rtn = false;
				
		String type = DomCentral.getTypeFromDataElement2(dataEle);
		
		if(!type.equals(""))
		{
			rtn = true;
			return (rtn);
		}
		else
		{
			rtn = false;		
			return (rtn);
		}//if/else.
				 
	}//end 'dataElementHasType' function.
	
	 				
	/**
	 *	This will return the type for a given "<data>" element. The "type"
	 *	attribute will be on either "<data>", "<in>", "<out>", or "<parameter>".
	 *	It can also be obtained from the application.xml.
	 *
	 *	@param dataEle		The data element.
	 *	@return rtn_type	The type.	 
	 */
	public String getTypeFromDataElement(Element dataEle)
	{									
		String rtn_type = DomCentral.getTypeFromDataElement2(dataEle);		
		
		//
		//null check.
		//
		if(dataEle==null)
		{
			rtn_type = "";
			return (rtn_type);
		}//if.
		
		
		//
		//get the type from the application.xml.
		//
		if(rtn_type.equals(""))
		{
			//
			//need to get the type from the application.xml.
			//
			Node callNode = dataEle.getParentNode(); //this will be the "<call>" node.
			
			if(callNode != null)
			{
				//
				//get the procedure element.
				//
				Element procEle = null;
				
				try
				{
					procEle = this.getProcedureElement((Element)callNode);
					if(procEle==null)
					{
						throw (new Exception());
					}//if.
					
				}catch(Throwable thr)
				{
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_PROCEDURE");
				
					System.err.println("\n" + err_msg + "\n");										
					
					rtn_type = "";
					return (rtn_type);
				}//try/catch.
				
				
				//
				//get the index of the current "<data>" node in the "<call>" node.
				//
				int data_index = getDataNodeIndex(callNode,dataEle);
				
				NodeList argList = procEle.getElementsByTagName("argument");				
				
				if(data_index==-1)
				{
					//String err_msg = "Unable to find index of <data> element.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_INDEX");
				
					System.err.println("\n" + err_msg + "\n");										
					
					rtn_type = "";
					return (rtn_type);
				}//if.
				
				if(argList.getLength()==0)
				{
					//
					//zero defined arguments in application.xml.
					//
					//String err_msg = "Unable to find <data> element type.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_DATA");
				
					System.err.println("\n" + err_msg + "\n");					
										
					rtn_type = "";
					
					return (rtn_type);
					
				}//if.
				
				if( (data_index) > (argList.getLength()-1) )
				{
					//
					//index of "<data>" is greater than the number of
					//defined arguments in the application.xml.
					//
					//String err_msg = "Unable to find type of <data> element.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_TYPE");
				
					System.err.println("\n" + err_msg + "\n");					
					
					rtn_type = "";
					
					return (rtn_type);
					
				}//if.
				
				Element argEle = (Element)argList.item(data_index);
				
				rtn_type = argEle.getAttribute("type");				

				return (rtn_type);																
			}
			else
			{
				//String err_msg = "Unable to find <call> element for <data> element.";
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_CALL");
				
				System.err.println("\n" + err_msg + "\n");								
				
				rtn_type = "";
				return (rtn_type);
			}//if/else.
			
		}
		else
		{
			//
			//found the type.
			//
			return (rtn_type);
			
		}//if/else.
		 
	}//end 'getTypeFromDataElement' function.
	

	/**
	 *	This will return the type for a given "<data>" element. The "type"
	 *	attribute will be on either "<data>", "<in>", "<out>", or "<parameter>".
	 *	It can also be obtained from the application.xml.
	 *
	 *	@param dataEle		The data element.
	 *	@return rtn_type	The type.	 
	 */
	public String getTypeFromSDOMDataElement(com.scapatech.sdom.Element dataEle)
	{									
		String rtn_type = DomCentral.getTypeFromSDOMDataElement2(dataEle);		
		
		//
		//null check.
		//
		if(dataEle==null)
		{
			rtn_type = "";
			return (rtn_type);
		}//if.
		
		
		//
		//get the type from the application.xml.
		//
		if(rtn_type.equals(""))
		{
			//
			//need to get the type from the application.xml.
			//
			com.scapatech.sdom.Element callNode = dataEle.getParent(); //this will be the "<call>" node.
			
			if(callNode != null)
			{
				//
				//get the procedure element.
				//
				Element procEle = null;
				
				try
				{
					procEle = this.getProcedureElement( callNode.getAttributeValue("procedure"));
					if(procEle==null)
					{
						throw (new Exception());
					}//if.
					
				}catch(Throwable thr)
				{
					//String err_msg = "Unable to find <procedure> element for <call>.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_PROCEDURE");
				
					System.err.println("\n" + err_msg + "\n");										
					
					rtn_type = "";
					return (rtn_type);
				}//try/catch.
				
				
				//
				//get the index of the current "<data>" node in the "<call>" node.
				//
				int data_index = getDataNodeIndex(callNode,dataEle);
				
				NodeList argList = procEle.getElementsByTagName("argument");				
				
				if(data_index==-1)
				{
					//String err_msg = "Unable to find index of <data> element.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_INDEX");
				
					System.err.println("\n" + err_msg + "\n");										
					
					rtn_type = "";
					return (rtn_type);
				}//if.
				
				if(argList.getLength()==0)
				{
					//
					//zero defined arguments in application.xml.
					//
					//String err_msg = "Unable to find <data> element type.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_DATA");
				
					System.err.println("\n" + err_msg + "\n");					
										
					rtn_type = "";
					
					return (rtn_type);
					
				}//if.
				
				if( (data_index) > (argList.getLength()-1) )
				{
					//
					//index of "<data>" is greater than the number of
					//defined arguments in the application.xml.
					//
					//String err_msg = "Unable to find type of <data> element.";
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_TYPE");
				
					System.err.println("\n" + err_msg + "\n");					
					
					rtn_type = "";
					
					return (rtn_type);
					
				}//if.
				
				Element argEle = (Element)argList.item(data_index);
				
				rtn_type = argEle.getAttribute("type");				

				return (rtn_type);																
			}
			else
			{
				//String err_msg = "Unable to find <call> element for <data> element.";
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_FIND_CALL");
				
				System.err.println("\n" + err_msg + "\n");								
				
				rtn_type = "";
				return (rtn_type);
			}//if/else.
			
		}
		else
		{
			//
			//found the type.
			//
			return (rtn_type);
			
		}//if/else.
		 
	}//end 'getTypeFromDataElement' function.


		
	/**	 
	 *	This static function will return the type for a given "<data>" element. The "type"
	 *	attribute will be on either "<data>", "<in>", "<out>", or "<parameter>".	
	 *	This will not check if the type is in the application.xml. This is done
	 *	by the instance function "getTypeFromDataElement()".
	 *
	 *	@param dataEle		The data element.
	 *	@return rtn_type	The type.
	 */
	public static String getTypeFromDataElement2(Element dataEle)
	{				
		String rtn_type ="";
		Element inEle = null;
		Element outEle = null;
		
		//
		//null check.
		//
		if(dataEle == null)
		{						
			rtn_type = "";			
			return (rtn_type);
		}//if
		
		//
		//try the "<data>"
		//
		rtn_type = dataEle.getAttribute("type");
		if(!rtn_type.equals(""))
		{						
			return (rtn_type);
		}//if
		
		//
		//try the "<in>"
		//
		NodeList in_list = dataEle.getElementsByTagName("in");
		if( in_list.getLength() > 0 )
		{
			inEle = (Element)in_list.item(0);
			
			rtn_type = inEle.getAttribute("type");
			if(!rtn_type.equals(""))
			{								
				return (rtn_type);
			}//if.			
			
		}//if
		
		//
		//try the "<out>"
		//
		NodeList out_list = dataEle.getElementsByTagName("out");
		if( out_list.getLength() > 0 )
		{
			outEle = (Element)out_list.item(0);
			
			rtn_type = outEle.getAttribute("type");
			if(!rtn_type.equals(""))
			{								
				return (rtn_type);
			}//if.			
			
		}//if
		
		//
		//try the "<parameter>"
		//
		if(inEle != null)
		{					
			String param_att = inEle.getAttribute("parameter");
			
			if(!param_att.equals(""))
			{								
				//
				//the "<parameter>" element must have a type.
				//
				rtn_type = getParameterType(param_att,dataEle);								
				return (rtn_type);
				
			}//if
			
		}//if.
		
		if(outEle != null)
		{
			String param_att = outEle.getAttribute("parameter");
			
			if(!param_att.equals(""))
			{
				//
				//the "<parameter>" element must have a type.
				//
				rtn_type = getParameterType(param_att,dataEle);								
				return (rtn_type);
				
			}//if
			
		}//if.							
		
		rtn_type = "";		
		return (rtn_type);
		 
	}//end 'getTypeFromDataElement2' function.
	
	/**	 
	 *	This static function will return the type for a given "<data>" element. The "type"
	 *	attribute will be on either "<data>", "<in>", "<out>", or "<parameter>".	
	 *	This will not check if the type is in the application.xml. This is done
	 *	by the instance function "getTypeFromDataElement()".
	 *
	 *	@param dataEle		The data element.
	 *	@return rtn_type	The type.
	 */
	public static String getTypeFromSDOMDataElement2(com.scapatech.sdom.Element dataEle)
	{				
		String rtn_type ="";
		com.scapatech.sdom.Element inEle = null;
		com.scapatech.sdom.Element outEle = null;
		
		//
		//null check.
		//
		if(dataEle == null)
		{						
			rtn_type = "";			
			return (rtn_type);
		}//if
		
		//
		//try the "<data>"
		//
		rtn_type = dataEle.getAttributeValue("type");
		if(rtn_type != null && !rtn_type.equals(""))
		{						
			return (rtn_type);
		}//if
		
		//
		//try the "<in>"
		//
		List in_list = dataEle.getElementsByTagName("in");
		if( in_list.size() > 0 )
		{
			inEle = (com.scapatech.sdom.Element)in_list.get(0);
			
			rtn_type = inEle.getAttributeValue("type");
			if(rtn_type != null && !rtn_type.equals(""))
			{								
				return (rtn_type);
			}//if.			
			
		}//if
		
		//
		//try the "<out>"
		//
		List out_list = dataEle.getElementsByTagName("out");
		if( out_list.size() > 0 )
		{
			outEle = (com.scapatech.sdom.Element)out_list.get(0);
			
			rtn_type = outEle.getAttributeValue("type");
			if(rtn_type != null && !rtn_type.equals(""))
			{								
				return (rtn_type);
			}//if.			
			
		}//if
		
		//
		//try the "<parameter>"
		//
		if(inEle != null)
		{					
			String param_att = inEle.getAttributeValue("parameter");
			
			if(param_att != null && !param_att.equals(""))
			{								
				//
				//the "<parameter>" element must have a type.
				//
				rtn_type = getParameterTypeSDOM(param_att,dataEle);								
				return (rtn_type);
				
			}//if
			
		}//if.
		
		if(outEle != null)
		{
			String param_att = outEle.getAttributeValue("parameter");
			
			if(param_att != null && !param_att.equals(""))
			{
				//
				//the "<parameter>" element must have a type.
				//
				rtn_type = getParameterTypeSDOM(param_att,dataEle);								
				return (rtn_type);
				
			}//if
			
		}//if.							
		
		rtn_type = "";		
		return (rtn_type);
		 
	}//end 'getTypeFromDataElement2' function.

			
	/**
	 *	This will return the type for a given parameter.	 
	 *
	 *	@param param_att			The name of the parameter.
	 *	@param dataEle				The "<data>" element.
	 *	@return rtn_param_type		The type.
	 */
	public static String getParameterType(String param_att, Element dataEle)
	{
		String rtn_param_type = "";
		
		//
		//null check.
		//
		if( param_att==null || dataEle==null )
		{						
			rtn_param_type = "";
			
			return (rtn_param_type);
		}//if
		
		//
		//get the "<usecase>" element.
		//
		Element usecaseEle = dataEle.getOwnerDocument().getDocumentElement();
		
		//
		//get the "<declare>" element.
		//
		NodeList kids = usecaseEle.getElementsByTagName("declare");
		Element declareEle = (Element)kids.item(0);
		
		//
		//get the "<parameter>" element.
		//
		NodeList paramList = declareEle.getElementsByTagName("parameter");
		int paramsCount = paramList.getLength();
		for(int a=0; a<paramsCount; ++a)
		{
			Element paramEle = (Element)paramList.item(a);
			String testName = paramEle.getAttribute("name");
			
			if( testName.equals(param_att) )
			{
				//
				//the "<parameter>" element must have a type.
				//
				rtn_param_type = paramEle.getAttribute("type");				

				return (rtn_param_type);
				
			}//if
			
		}//for
						
		
		rtn_param_type = "";		
		return (rtn_param_type);
		
	}//end 'getParameterType' function.	
	

	/**
	 *	This will return the type for a given parameter.	 
	 *
	 *	@param param_att			The name of the parameter.
	 *	@param dataEle				The "<data>" element.
	 *	@return rtn_param_type		The type.
	 */
	public static String getParameterTypeSDOM(String param_att, com.scapatech.sdom.Element dataEle)
	{
		String rtn_param_type = "";
		
		//
		//null check.
		//
		if( param_att==null || dataEle==null )
		{						
			rtn_param_type = "";
			
			return (rtn_param_type);
		}//if
		
		//
		//get the "<usecase>" element.
		//
		boolean foundUsecase = false;
		com.scapatech.sdom.Element usecaseEle = dataEle.getParent();;
		while(foundUsecase) {
			usecaseEle = usecaseEle.getParent();
			if (usecaseEle.getQName().getLocalName().equals("usecase")) {
				foundUsecase = true;	
			}
		}
		
		//
		//get the "<declare>" element.
		//
		List kids = usecaseEle.getElementsByTagName("declare");
		com.scapatech.sdom.Element declareEle = (com.scapatech.sdom.Element)kids.get(0);
		
		//
		//get the "<parameter>" element.
		//
		List paramList = declareEle.getElementsByTagName("parameter");
		for(int a=0; a<paramList.size(); ++a)
		{
			com.scapatech.sdom.Element paramEle = (com.scapatech.sdom.Element)paramList.get(a);
			String testName = paramEle.getAttributeValue("name");
			
			if( testName != null && testName.equals(param_att) )
			{
				//
				//the "<parameter>" element must have a type.
				//
				rtn_param_type = paramEle.getAttributeValue("type");				

				return (rtn_param_type);
				
			}//if
			
		}//for
						
		
		rtn_param_type = "";		
		return (rtn_param_type);
		
	}//end 'getParameterType' function.	

		
	/**	 
	 *	@param dataNode		The data node.
	 *	@return rtn			Is data node extra.
	 */
	public boolean is_data_extra(Node dataNode)
	{
		boolean rtn = false;
		
		//
		//null check.
		//
		if(dataNode==null)
		{						
			rtn = false;
			return (rtn);
		}//if.
		
		
		//
		//check it is inside a call node.
		//	    	    
	    Node callNode = dataNode;
	    
	    while(callNode != null)
	    {
	    	String name = callNode.getNodeName();
	    	if(name.equals("call"))
	    	{
	    		//
	    		//found the "<call>" node.
	    		//
	    		break;
	    	}
	    	else
	    	{
	    		//
	    		//try the parent node.
	    		//
	    		callNode = callNode.getParentNode();
	    	}//if/else.
	    	        	        	        	
	    }//while.
	    
	    
	    NodeList datas = ((Element)callNode).getElementsByTagName("data");
															
		//
		//get the "<procedure>" for the call.
		//				
		Element procEle = null;
		
		try
		{			
			procEle = this.getProcedureElement((Element)callNode);
			
		}catch(Throwable thr)
		{			
			//do nothing.
		}//try/catch.
		
		if(procEle==null)
		{
			//String err_msg = "DomCentral.is_data_extra(): unable to find <procedure> element.";
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_TO_FIND");
			System.err.println("\n" + err_msg + "\n");
			
			rtn = false;
			return (rtn);
		}//if.
		
		NodeList reqArgs = procEle.getElementsByTagName("argument");
		
		int banned_index = reqArgs.getLength()-1;
		int insert_index = 0;
		int datasCount = datas.getLength();
		
		for(int a=0; a<datasCount; ++a)
		{
			Node tNode = datas.item(a);												
			
			//
			//is the current "<data>" the selected one?
			//					
			if(tNode.equals(dataNode))
			{
				//
				//yes. store the index.
				//
				insert_index = a;
				break;
			}//if.	
															
		}//for.			
		
		if(insert_index <= banned_index)
		{				
			//
			//"<data>" is one of the required arguments.
			//
			rtn = false;
			return (rtn);
		}
		else
		{
			//
			//"<data>" is one of the extra arguments.
			//
			rtn = true;
			return (rtn);
		}//if.			    	    
	    
	}//end 'is_data_extra' function.
	 
		
	/**	 
	 *	This function will check if the "<data>" node passed in is required
	 *	(defined in the application.xml). If the insert index is ok it will be
	 *	returned else -1 will indicate an error.
	 *
	 *	@param callNode		The call node.
	 *	@param dataNode		The data node.
	 *	@return rtn			An index.
	 */
	public int is_insert_arg_index_ok(Element callNode, Element dataNode)
	{
		int rtn = -1;
		
		//
		//null check.
		//
		if( (callNode==null) || (dataNode==null) )
		{						
			rtn = -1;
			return (rtn);
		}//if.
		
		NodeList datas = ((Element)callNode).getElementsByTagName("data");
							
		//
		//get the "<procedure>" for the call.
		//				
		Element procEle = null;
		
		try
		{			
			procEle = this.getProcedureElement((Element)callNode);
			
		}catch(Throwable thr)
		{			
			//do nothing.
		}//try/catch.
		
		if(procEle==null)
		{
			//String err_msg = "DomCentral.is_insert_arg_index_ok(): unable to find <procedure> element.";
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_TO_FIND_EL");
			System.err.println("\n" + err_msg + "\n");
			
			rtn = -1;
			return (rtn);
		}//if.
		
		NodeList reqArgs = procEle.getElementsByTagName("argument");				
					 
		int banned_index = (reqArgs.getLength()-1);
		int insert_index = DomCentral.getDataNodeIndex(callNode,dataNode);				
		
		if(insert_index <= banned_index)
		{														
			rtn = -1;
			return (rtn);
		}//if.
		
		//
		//ok. return the insert index.
		//
		rtn = insert_index;		
		return (rtn);
		
	}//end 'is_insert_arg_index_ok' function.
	
		
	/**	 
	 *	@param callNode		The call node.
	 *	@return rtn			Variable argument call.
	 */
	public boolean is_call_variable_args(Element callNode)
	{
		boolean rtn = false;
		
		//
		//null check.
		//
		if(callNode == null)
		{						
			rtn = false;
			return (rtn);
		}//if.
		
		//
		//get the "<procedure>" element from the application document
		//for the given "<call>" element.
		//
		
		//
		//get the "<procedure>" for the call.
		//				
		Element procEle = null;
		
		try
		{			
			procEle = this.getProcedureElement((Element)callNode);
			
		}catch(Throwable thr)
		{			
			//do nothing.
		}//try/catch.
		
		if(procEle==null)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_UNABLE_PROCEDURE");
			System.err.println("\n" + err_msg + "\n");
			
			rtn = false;
			return (rtn);
		}//if.
				
		if(procEle.getAttribute("argLength").equals("variable"))
		{
			//
			//yes. the call has a variable argument length.
			//
			rtn = true;
			return (rtn);
		}
		else
		{
			//
			//no.
			//																
			rtn = false;
			return (rtn);
			
		}//if/else.
		
	}//end 'is_call_variable' function.
	
		
	/**	 
	 *	@param usecaseEle			The usecase element.
	 *	@exception Exception		error.
	 */
	private void check_usecase(Element usecaseEle)throws Exception
	{
		//
		//check that each "<call>" contains a valid number of "<data>" elements.
		//
		System.out.println("DomCentral.check_usecase...");	            	            
				
		Element applicationEle = this.getApplication().getDocumentElement();
		NodeList procs = applicationEle.getElementsByTagName("procedure");
		
		NodeList exes = usecaseEle.getElementsByTagName("execute");
		
		if(exes.getLength() == 0)
		{
			//
			//no "<execute>". just return.
			//
			return;
		}//if.
		
		Element exeEle = (Element)exes.item(0);
		NodeList calls = exeEle.getElementsByTagName("call");
		int callsCount = calls.getLength();
		
		for(int a=0; a<callsCount; ++a)
		{
			Element call = (Element)calls.item(a);
			String call_name = call.getAttribute("procedure");
						
			//
			//get the "<procedure>" for the call.
			//				
			Element proc = null;
			
			try
			{			
				proc = this.getProcedureElement(call);
				
			}catch(Throwable thr)
			{			
				//do nothing.
			}//try/catch.
												
			//
			//procedure defined in the application.xml?
			//
			if(proc == null)
			{
				//
				//no.
				//
				//String err_msg = "Call \"" + call_name + "\" not defined in application.xml.\n";
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_CALL")+" "+ call_name + MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_CALL1")+"\n";
				
				System.err.println("\n" + err_msg + "\n");
				
				throw (new Exception(err_msg));
			}//if.
			
			//
			//get the "argLength" attribute.
			//
			String arg_att = proc.getAttribute("argLength");
			
			//
			//check that a valid number of "<data>" elements are in the usecase.
			//
			
			int data_count = call.getElementsByTagName("data").getLength();
			int arg_count = proc.getElementsByTagName("argument").getLength();
			
			if(
				(data_count>arg_count)
				&&
				!arg_att.equals("variable")
			  )
			{
				//
				//too many "<data>" elements.
				//
				//String err_msg = "Too many <data> elements in <call> \"" + call_name + "\".\n";
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_TOO_MANY_ELMTS")+" " + call_name + "\".\n";
				
				System.err.println("\n" + err_msg + "\n");
				
				throw (new Exception(err_msg));
			}
			else if(data_count<arg_count)
			{
				//
				//too few "<data>" elements.
				//
				//String err_msg = "Too few <data> elements in <call> \"" + call_name + "\".\n";
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_TOO_FEW_ELMTS")+" " + call_name + "\".\n";
				
				System.err.println("\n" + err_msg + "\n");
				
				throw (new Exception(err_msg));
				
			}//if/else.
			
		}//for.
		
		System.out.println("DomCentral.check_usecase...done");
		
	}//end 'check_usecase' function.
	
	private void display( boolean unfreeze)
	{	
        for (int i=0; i<domManipulators.size(); i++)
        {
            IDomManipulator dm = (IDomManipulator) domManipulators.elementAt(i);
            dm.display( usecase );
            if ( unfreeze )
            {
                dm.unfreeze();
            }
        }
	}
	
	/**
	 * Prints out a Document onto the black screen
	 *
	 * @param The Document to be printed out
	 * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If an exception is thrown during the printing
	 * process
	 * @see #displayUsecase
	 */
    public void displayDocument( org.w3c.dom.Document input ) throws MediatorDomException
    {
        try
        {
            StringWriter sw = new StringWriter();
	    (new DocumentHelper()).storeDocument(input, sw);
            System.out.println( sw.toString() );
        }
        catch (DocumentHelperException e)
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_DOC_HELP_EXCP")+" " + e.getMessage() );
        }
    }
    
	/**
     * Displays a brief description of each currently registered DomManipulator
     */
    public void displayDomManipulators()
    {
    	for ( int i=0; i<domManipulators.size(); i++ )
    	{
    		IDomManipulator dm = (IDomManipulator) domManipulators.elementAt( i );
    		if ( dm == locker )
    		{
    			System.out.print( "LOCKER -     " );
    		}
    		else
    		{
    			System.out.print( "Not locking - " );
    		}
    		System.out.println( domManipulators.elementAt( i ).getClass().getName() );
    	}
    }
    
	/**
	 * Prints out the usecase onto the black screen
	 *
	 * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If an exception is thrown during the printing
	 * process
	 * @see #displayDocument
	 */
    public void displayUsecase()
        throws MediatorDomException
    {
        if ( usecase == null )
        {
            System.out.println( "displayUsecase() - usecase was null" );
            return;
        }
        
        try
        {
            StringWriter sw = new StringWriter();
	    (new DocumentHelper()).storeDocument(usecase, sw);
            System.out.println( sw.toString() );
        }
        catch (DocumentHelperException e)
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_DOC_HELP_EXCP") + e.getMessage() );
        }
    }
    
    /**
     * Gets the current application Document
     *
     * @return The application Document
     */
    public org.w3c.dom.Document getApplication()
    {
        return application;    
    }
    
    /**
     * @return The displayer
     */
    public Displayer getDisplayer()
    {
        return displayer;
    }
    
    /**
     * Utility function which returns the first child text node of a given element node
     *
     * @param Node The element
     * @return The first text node.  Returns null if there are none child text nodes
     */    
    public org.w3c.dom.Text getFirstText( org.w3c.dom.Element node )
    {
    	NodeList children = node.getChildNodes();
    	int count = children.getLength();
    	for (int i=0; i<count; i++)
    	{
    	    Node child = children.item(0);
    	    if (child instanceof Text)
    	    {
    	    	return (Text) child;
    	    }
    	}
    	return null;
    }
    
    /**
     * Gets the name attributes of all the group elements in the usecase Document
     *
     * @return A string array of the names of the group elements in the usecase Document
     */
    public String[] getGroupNames()
    {
        Element usecasePrime = usecase.getDocumentElement();
        NodeList groups = usecasePrime.getElementsByTagName( "group" );
        int groupsCount = groups.getLength();
        String[] groupNames = new String[ groupsCount ];
        for (int i=0; i<groupsCount; i++)
        {
            Element group = (Element) groups.item(i);
            String groupName = group.getAttribute( "name" );
            groupNames[i] = groupName;
        }
        return groupNames;
    }
    
    /**
     * Goes through all the groups and works out which has the highest group name, and
     * then returns one higher
     *
     * @return A String with a new Group number
     */
    public String nextGroup()
    {
    	Hashtable names = new Hashtable();
    	NodeList groups = usecase.getDocumentElement().getElementsByTagName( "group" );
    	int groupsCount = groups.getLength();
    	int highest = -1;
    	
    	// 
    	// The thing with groups is that we can have more than one group with the same group
    	// number ie G1_Peeps_Ferengi_Quark and G1_Server both have the number G1 (or 1),
    	// We have this duplication because both groups are actually referring to the same
    	// call sequence.  We need the G number because there could also be G2_Peeps_Ferengi_Quark
    	// and the like
    	//
    	
    	for ( int i=0; i<groupsCount; i++ )
    	{
    		Element group = (Element) groups.item( i );
    		String groupName = group.getAttribute( "name" );
    		
    		if ( groupName.length() <= 1 )
    		{
    			//
    			// Do nothing if the group name is too small to fit the pattern
    			//
    		}
    		else 
    		{
    			//
    			// Only enter into here if the first letter of the group name is a 'G'.  
    			// Otherwise we can safely ignore it
    			//
    			if ( groupName.charAt( 0 ) == 'G' )
    			{
    				StringBuffer sb = new StringBuffer( "" );
    				
    				//
    				// Now we need to locate the number which may follow this 'G'.  We do
    				// this by parsing along successively larger substrings till we find the
    				// first substring that isn't a numeral.  The one before that is our number
    				//
	    			for ( int j=1; j<groupName.length(); j++ )
	    			{
	    				if ( Character.isDigit( groupName.charAt( j ) ) )
	    				{
	    					sb.append( groupName.charAt( j ) );
	    				}	// end if c.isDigit
	    				
	    			}	// end for j
	    			
	    			if ( sb.toString().equals( "" ) )
	    			{
	    				//
	    				// We obtained no numbers at all, so we do nothing
	    				//
	    			}
	    			else
	    			{
	    				//
	    				// We now have a String which should always be convertable into a number,
	    				// so we convert
	    				//
	    				try
	    				{
	    					int latest = Integer.parseInt( sb.toString() );
	    					if ( latest > highest )
	    					{
		    					highest = latest;
	    					}
	    				}
	    				catch (NumberFormatException e)
	    				{
	    					// 
	    					// This code should be unreachable.  We do nothing because we'll
	    					// just go on to the next group Element. 
	    					//
	    					System.out.println( "DomCentral.nextGroup - " + e );
	    				}
	    			}	// end if (sb.toString()...
    			}	// end if groupname.charAt
    		}	// else groupname
    	}	// end for i
    	
    	//
    	// What we now have is a highest number.  We return one higher, with a 'G' before
    	// it
    	//
    	
    	highest++;
    	
    	return "G" + highest;
    }	
    
    /**
     * Goes through all the parameters and works out which has the highest parameter
     * name, and then returns one higher
     *
     * @return A new unique parameter name
     */
    public String nextParameter()
    {
    	Hashtable names = new Hashtable();
    	NodeList parameters = usecase.getDocumentElement().getElementsByTagName( "parameter" );
    	int paramsCount = parameters.getLength();
    	int highest = -1;
    	
    	/**
    	 * Automatically generated parameters are always of the form 'P', followed
    	 * by an integer.  Any names not in this format can simply be ignored
    	 * the letter
    	 */
    	for ( int i=0; i<paramsCount; i++ )
    	{
    		Element parameter = (Element) parameters.item( i );
    		String parameterName = parameter.getAttribute( "name" );
    		if ( parameterName != "" )
    		{
    			if ( ( parameterName.length() >= 2 ) &&
    				 ( parameterName.charAt( 0 ) == 'P' ) )
    			{
    				String substr = parameterName.substring( 1, parameterName.length() );
					int num;
					try
					{
						num = Integer.parseInt( substr );
						if ( num > highest )
						{
							highest = num;
						}
					}
					catch ( NumberFormatException e )
					{
						// we can just ignore this too
					}
					
					highest++;
    			}
    		}
    	}
    	
    	if ( highest == -1 )
    	{
    		return "P0";
    	}
    	
		return "P" + highest;
    }
    
    /**
     * Returns a Hashtable of all the parameter elements in the usecase document.  The key is the 
     * name attribute of the elements
     *
     * @return parameterHashtable
     * @see #setParameterHashtable
     */
    public java.util.Hashtable getParameterHashtable()
    {
    	return parameterHashtable;
    }
    
    public String [] getParameterNames()
    {
		String[] parameterNames = new String [0];
		
		NodeList parameters = usecase.getDocumentElement().getElementsByTagName( "parameter" );
		int parametersCount = parameters.getLength();
		parameterNames = new String[ parametersCount ];
		for (int i=0; i<parametersCount; i++)
		{
			Element parameter = (Element) parameters.item(i);
			String parameterName = parameter.getAttribute( "name" );
			parameterNames[i] =  parameterName;
		}
		return parameterNames;
    }
    
    /**
     * Gets the name attributes of all parameter elements in the usecase which have a given
     * group attribute
     * 
     * @parameter The group name to be searched for
     * @return A String array of all the parameter elements
     */
    public String[] getParametersByGroup( String groupNameInput )
    {
        String[] parameterNames = null;
        if ( groupNameInput.equals( "" ) )
        {
            System.out.println( "Warning - attempting to find parameters for unnamed group" );
            return parameterNames;
        }
        
        Element usecasePrime = usecase.getDocumentElement();
        NodeList groups = usecasePrime.getElementsByTagName( "group" );
        int groupsCount = groups.getLength();
        for (int i=0; i<groupsCount; i++)
        {
            Element group = (Element) groups.item(i);
            String groupName = group.getAttribute( "name" );
            if ( groupName.equals( groupNameInput ) )
            {
                NodeList parameters = group.getElementsByTagName( "parameter" );
                int paramsCount = parameters.getLength();
                parameterNames = new String[ paramsCount ];
                for (int j=0; j<paramsCount; j++)
                {
                    Element parameter = (Element) parameters.item(j);
                    String parameterName = parameter.getAttribute( "name" );
                    parameterNames[j] =  parameterName;
                }
                return parameterNames;
            }
        }
        return parameterNames;
    }
    

	/**
	 * Gets the name attributes of all parameter elements in the usecase which have a given
	 * group attribute
	 * 
	 * @parameter The group name to be searched for
	 * @return A String array of all the parameter elements
	 */
	public Vector getParameterElementsByGroup( String groupNameInput )
	{
		Vector parameterElements = new Vector();
		
		if ( groupNameInput.equals( "" ) )
		{
			System.out.println( "Warning - attempting to find parameters for unnamed group" );
			return parameterElements;
		}
        
		Element usecasePrime = usecase.getDocumentElement();

		NodeList parameters = usecasePrime.getElementsByTagName( "parameter" );
		int paramsCount = parameters.getLength();
		for (int j=0; j<paramsCount; j++)
		{
			Element parameter = (Element)parameters.item(j);
			if (parameter.getAttribute("group").equals(groupNameInput))
			{
				parameterElements.addElement(parameter);
			}
			
		}
		return parameterElements;
	}

	/**
	 * Returns a hashtable of procedure elements using the procedure name plus the number of its 
	 * arguments as a key (this defines uniqueness)
	 *
	 * @return The procedure hashtable
	 * @see #setProcedureHashtable
	 *	
    public java.util.Hashtable getProcedureHashtable()
    {
        return procedureHashtable;    
    }*/
    
	/**
	 * Gets a hashtable of domTreeNodeElements which use their corresponding
	 * DomTreeNodes as keys
	 *
	 * @return The tree node hashtable
	 */
    public java.util.Hashtable getTreeNodeHashtable()
    {
        return treeNodeHashtable;
    }
    
    /**
     * Attempts to retrieve the usecase document.  Only succeeds if the DomManipulator in the input
     * is both registered with DomCentral and is currently holding a lock
     *
     * @param dm The requesting DomManipulator
     * @return The current usecase
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the domManipulator is not the locker
     */
    public org.w3c.dom.Document getUsecase( IDomManipulator dm ) throws MediatorDomException
    {
        if ( dm == locker )
        {
            return usecase;
        }
        else
        {
            throw (new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_GET_USECASE") ) );
        }
    }
    
	/**
	 * Returns true if the usecase document has been changed, false otherwise
	 *
	 * @return Whether the usecase document has been changed
	 * @see #setChanged( boolean )
	 */
	public boolean hasChanged()
	{
		return changed;
	}
	
	/**
	 * Concatenates adjacent Text nodes which are children of the input Element.  This
	 * is NOT recursive.  This is similar to the DOM normalize function, but new lines
	 * are not removed
	 *
	 * @input element The element to be normalized.
	 */
	public static void normalize( Element element )
		//throws MediatorDomException
	{
		NodeList children = element.getChildNodes();
		int childrenCount = children.getLength();
		Text lastText = null;
		
		if ( childrenCount > 1 )
		{
			int i=0;
			//
			// We iterate through the child nodes of the element looking for adjacent
			// text nodes.  If we find two of these, the nodevalue of the latter is
			// appended onto that of the former, and the latter is then removed from
			// the nodelist
			//
			while ( i<childrenCount )
			{
				Node node = children.item( i );
				if ( node instanceof Text )
				{
					if ( lastText == null )
					{
						lastText = (Text) node;
						i++;
					}
					else
					{
						String str = lastText.getNodeValue();
						lastText.setNodeValue( str + node.getNodeValue() );
						element.removeChild( node );
						childrenCount--;
					}
				}
				else
				{
					lastText = null;
					i++;
				}
			}
		}
	}
	
	/**
	 * Returns true if the input DomManipulator is the one currently holding a lock, false
	 * otherwise
	 *
	 * @return True if the input holds a lock, false otherwise
	 */
	public boolean isLocker( IDomManipulator dm )
	{
		if ( locker == null )
		{
			//System.out.println( "Bazamba locker was null" );
			System.out.println( "Error in DomCentral.isLocker(): locker was null" );
		}
		
		if ( dm == locker )
		{
			return true;
		}
		else
		{
			return false;
		}
	}
	
	/**
	 * Releases the lock which the DomManipulator had on the usecase, and restores the usecaes using
	 * the emergency back-up usecase
	 *
	 * @param input The requesting DomManipulator
	 * @see #releaseLockWithUpdate( IDomManipulator )
	 * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the locker was null, or was not the
	 * DomManipulator input
	 */
    public void releaseLockWithoutUpdate( IDomManipulator input ) throws MediatorDomException
    {
        if ( locker == null )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_RELEASE_LOCK") );
        }
        if ( locker != input )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_BY_DOM_MANIP") );    
        }
		
        input.setLock( false );
        locker = null;
        usecase = backupUsecase;
        display( true );
    }
 
    /**
     * Release the currently held lock and updates the usecase
     *
     * @param input The locking DomManipulator
     * @see #releaseLockWithoutUpdate( IDomManipulator )
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If locker is null, or the input is not
     * the locker, or if cloning the new usecase as the backup fails
     */
    public void releaseLockWithUpdate( IDomManipulator dmInput ) throws MediatorDomException
    {
        if ( locker == null )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_RELEASE_LOCK") );
        }
        if ( locker != dmInput )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_BY_DOM_MANIP") );    
        }
        else
        {
            try
            {
                dmInput.setLock( false );
                if ( backupOnLockRelease )
                {
                	backupUsecase = cloneUsecase();
                }
                locker.setLock( false );
                locker = null;
                display( true );
            }
            catch ( MediatorDomException e )
            {
                throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_LOCK_FAIL")+" " + e.getMessage() );    
            }
        }
    }
    
    /**
     * Removes the input from the list of registered DomManipulators
     *
     * @param The DomManipulator to be removed
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the DomManipulator has a current lock
     * or if the DomManipulator was not registered
     */
    public void removeDomManipulator( IDomManipulator input ) throws MediatorDomException
    {
        if ( locker == input )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_REMV_DOM_MANI")+" " +
            								input.getClass().getName() + 
            								" "+MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_REMV_DOM_MANI1") );
        }
        for (int i=0; i<domManipulators.size(); i++)
        {
            IDomManipulator dm = (IDomManipulator) domManipulators.elementAt( i );
            if (dm == input)
            {
                domManipulators.removeElement( dm );
                input.setLock( false );
                return;
            }
        }
        throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_REMV_URNREG_DOM") );
    }
    
    /**
     * Request a lock on the usecase. Lock request is granted if and only if there is no current
     * locker, and the DomManipulator doing the requesting has previously registered itself
     * 
     * @param input The DomManipulator asking for a lock
     * @exception If the DomManipulator already has a lock, or if another DomManipulator has a lock
     * or if the DomManipulator is not registered
     */
     public void requestLock( IDomManipulator input ) throws MediatorDomException
     {
        if ( locker == input )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_LOCK_REQ_FAILED") );
        }
        if ( locker != null )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_LOCK_REQUEST")+" " + 
            								input.getClass() + 
            								" "+MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_LOCK_REQUEST1")+" " +
                							locker.getClass().toString() );
        }
        for (int i=0; i<domManipulators.size(); i++)
        {
            IDomManipulator dm = (IDomManipulator) domManipulators.elementAt(i);
            if (dm == input)
            {
                locker = input;
                input.setLock( true );
                return;
            }
        }
        throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_UNREG_OBJ_REQ") 
        								+ input.getClass().toString() + ")" );
     }
     
     
	/**
	 * Removes all tags and attributes from a usecase document which have been added either by the
	 * user or automatically by TaskBench.  The result should be a "pristine" document
	 */
	public void resetUsecaseDocument( Document uc)
		throws MediatorDomException
	{
		Element usecasePrime = uc.getDocumentElement();
		
		/**
		 * Get the <execute> Element. There should of course only be one
		 */
		NodeList executes = usecasePrime.getElementsByTagName( "execute" );
		if ( executes.getLength() != 1 )
		{
			throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_RESET_USECASE") );			
		}//if.
		
		Element execute = (Element) executes.item( 0 );
		
		//
		// lets remove parameter references the quick way
		//
		removeParameterReferences(execute, true);
		
		/**
		 * Get the <declare> Element.  Again, there should only be one
		 */
		NodeList declares = usecasePrime.getElementsByTagName( "declare" );
		if ( declares.getLength() != 1 )
		{
			throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_RESET_USECASE_DECL") );
		}//if.
		
		Element declare = (Element) declares.item( 0 );
		
		/**
		 * Strip the <declare> Element of all children
		 */
		NodeList declareChildren = declare.getChildNodes();
		while ( declareChildren.getLength() > 0 )
		{
			Node child = (Node) declareChildren.item( 0 );
			declare.removeChild( child );
		}//while.
		
		
		/**
		 * Remove all parameter and context attributes from <out> Elements
		 */
		NodeList outs = execute.getElementsByTagName( "out" );
		int outsCount = outs.getLength();
		for (int i=0; i<outsCount; i++)
		{
			Element out = (Element) outs.item( i );
			
			//
			//remove any nested "<string>" elements.
			//			
			removeNestedStrings(out, true);
			
			//
			//any "parameter" attribute will already have been removed by
			//the above call to "removeParameterReferences(execute, true)".
			//						
			//removeAttribute( out, "parameter" );
			
			//
            //old.
            //TaskLanguage 1.0.
            //
			//removeAttribute( out, "context" );
		}//for.
		
						
		/**
		 * Remove all <mark> Elements from the task
		 */
		NodeList marks = execute.getElementsByTagName( "mark" );
		while ( marks.getLength() > 0 )
		{
			Element mark = (Element) marks.item( 0 );
			execute.removeChild( mark );
		}//while.
				
		
		/**
		 * Remove all parameter and context attributes from <in> Elements
		 */
		NodeList ins = execute.getElementsByTagName( "in" );
		int insCount = ins.getLength();
		for ( int i=0; i<insCount; i++ )
		{
			Element in = (Element) ins.item( i );
			
			//
			//remove any nested "<string>" elements.
			//			
			removeNestedStrings(in, true);
			
			//
			//any "parameter" attribute will already have been removed by
			//the above call to "removeParameterReferences(execute, true)".
			//												
		}//for.
								
		
//old.
//not needed as there are no nested "<in>" elements in TaskLanguage 2.0.
//this has been replaced by the code above.
/*
		 //
		 // Get all <data> Elements in the task
		 //
		NodeList datas = execute.getElementsByTagName( "data" );
		
		for ( int i=0; i<datas.getLength(); i++ )
		{
			 //
			 // We have two different cases here.  One is that this is a simple <in>, in
			 // which case we just remove the parameter and context attributes from the 
			 // node and finish. If we have a nested in, we need to remove the nesting 
			 // and then remove the parameter and context attributes
			 //
			Element data = (Element) datas.item( i );
			
			NodeList ins = data.getElementsByTagName( "in" );
			
			if ( ins.getLength() == 0 )
			{
				// fine, do nothing
			}
			else if ( ins.getLength() == 1 )
			{
				// a simple <in>
				Element in = (Element) ins.item( 0 );
												
				removeNestedStrings(in, true);												
				removeAttribute( in, "parameter" );								
				removeAttribute( in, "context" );
				
			}			
			else if ( ins.getLength() > 1 )
			{
				removeNestedStrings( data, true );
			}
		}
*/

	}//function.
	
	
	/**
	 * Removes all tags and attributes from the usecase which have been added either by the
	 * user or automatically by TaskBench.  The result should be a "pristine" usecase
	 */
	public void resetUsecase()
		throws MediatorDomException
	{
		resetUsecaseDocument( usecase );
	}
		
	
	/**	 
	 *	@param parentNode				The "<in>" / "<out>" / complex / etc.. node.
	 * 	@param deep						if 'true' then remove deep "<string>" Elements.
	 *	@throws MediatorDomException	error.
	 */
	private void removeStrings(Node parentNode, boolean deep)throws MediatorDomException
	{				
		//
		//'null' check.
		//
		if(parentNode==null)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
		
		
		//
		//get the list of "<string>" nodes (direct children of 'parentNode').
		//				
		NodeList stringList = ((Element)parentNode).getChildNodes();		
								
		//
		//empty list check.
		//
		if(!(stringList.getLength()>0))
		{
			return;
		}//if.		
		
		//
		//check if the child nodes are "<string>" nodes.
		//
		if(stringList.item(0) instanceof Element)
		{					
			if(stringList.item(0).getNodeName().equals("string"))
			{								
				//
				//"<string>" element. continue.
				//
			}
			else
			{								
				//
				//some other Element that could contain a "<string>".
				//call this function again to check if 'deep'.
				//
				
				if(deep)
				{
					//
					//iterate across all the nodes in the 'stringList'.
					//
					//even though NodeLists are dynamic there is no need to
					//store the nodes in something (an array for example) because
					//the Nodes in the list will stay constant (no Nodes will be 
					//added/removed from 'parentNode').
					//
					for(int a=0; a<stringList.getLength(); ++a)
					{
						removeStrings(stringList.item(a), deep);
					}//for.
					
					//
					//now just return.
					//
					return;
				}
				else
				{
					//
					//not 'deep' so just return.
					//
					return;
				}//if/else.								
				
			}//if/else.
		}
		else if(stringList.item(0) instanceof Text)
		{						
			//
			//only Text. mixed content not allowed so just return.
			//
			return;
		}//if/else.		
		
		
		//
		//this will store all the text contained in each of the "<string>" nodes.
		//it will be changed into one big Text node which will become the sole child
		//node of the "<in>" / "<out>" / complex / etc. Node.
		//
		StringBuffer buffy = new StringBuffer("");				
		
		
		//
		//NodeList is dynamic so store the size in an int.
		//also store the list of nodes in an array.
		//
		int strCount = stringList.getLength();
		
		Element[] stringNodes = new Element[strCount];
		for(int a=0; a<strCount; ++a)
		{
			stringNodes[a] = (Element)stringList.item(a);
		}//for.			
		
		
		//iterate across all "<string>" nodes and change into Text nodes.
		for(int a=0; a<strCount; ++a)
		{
			//"<string>" Element.
			Element strEle = stringNodes[a];						
																							
			//
			//must be 0 or 1 child Text nodes.
			//
			if(strEle.getChildNodes().getLength() > 1)
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS2");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			//			
			//if 0 then just continue. (eg. "<string></string>")
			//
			Node text = strEle.getFirstChild();
			if(text != null)
			{
				//must be a Text Node.
				if(text instanceof Text)
				{
					//append the value of the Text node to the StringBuffer.
					buffy.append(text.getNodeValue());					
				}
				else
				{
					String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS3");
					System.err.println("\n"+err_msg+"\n");
					throw new MediatorDomException(err_msg);
				}//if/else.
			}//if.
			
		}//for.

		
		//
		//remove all child "<string>" nodes from the "<in>" / "<out>" / complex / etc. Node.
		//				
		for(int a=0; a<strCount; ++a)
		{			
			Element removeMe = stringNodes[a];
			if(removeMe==null)
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS4");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			Element removeFrom = (Element)removeMe.getParentNode();			
			if(removeFrom==null)
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS5");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			//'removeFrom' should be the same as 'parentNode'.
			if(!removeFrom.equals(parentNode))
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS6");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			parentNode.removeChild(removeMe);
		}//for.	
		
		
		//should be 0 child nodes for parentNode.
		if(parentNode.getChildNodes().getLength()!=0)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS7");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
		
		//get the owner Document.
		Document doc = parentNode.getOwnerDocument();
		if(doc==null)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS8");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
								
		//
		//create a new Text node from the StringBuffer and append to "<in>"/"<out>".
		//
		Text newText = doc.createTextNode(buffy.toString());
		parentNode.appendChild(newText);																
	}//function.
	

	/**	 
	 *	@param parentNode				The "<in>" / "<out>" / complex / etc.. node.
	 * 	@param deep						if 'true' then remove deep "<string>" Elements.
	 *	@throws MediatorDomException	error.
	 */
	private void removeStrings(com.scapatech.sdom.Element parentElement, boolean deep)throws MediatorDomException
	{				
		//
		//'null' check.
		//
		if(parentElement==null)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
		
		
		//
		//get the list of "<string>" nodes (direct children of 'parentNode').
		//				
		List stringList = parentElement.getChildren();		
								
		//
		//empty list check.
		//
		if(stringList == null) // || !(stringList.size()>0))
		{
			return;
		}//if.		
		
		//
		//check if the child nodes are "<string>" nodes.
		//
		if(stringList.size() > 0 && stringList.get(0) instanceof com.scapatech.sdom.Element)
		{					
			if(((com.scapatech.sdom.Element)stringList.get(0)).getQName().getLocalName().equals("string"))
			{								
				//
				//"<string>" element. continue.
				//
			}
			else
			{								
				//
				//some other Element that could contain a "<string>".
				//call this function again to check if 'deep'.
				//
				
				if(deep)
				{
					//
					//iterate across all the nodes in the 'stringList'.
					//
					//even though NodeLists are dynamic there is no need to
					//store the nodes in something (an array for example) because
					//the Nodes in the list will stay constant (no Nodes will be 
					//added/removed from 'parentNode').
					//
					for(int a=0; a<stringList.size(); ++a)
					{
						removeStrings((com.scapatech.sdom.Element)stringList.get(a), deep);
					}//for.
					
					//
					//now just return.
					//
					return;
				}
				else
				{
					//
					//not 'deep' so just return.
					//
					return;
				}//if/else.								
				
			}//if/else.
		}
		else if (stringList.size() == 0)  // if(stringList.item(0) instanceof Text)
		{						
			//
			//only Text. mixed content not allowed so just return.
			//
			return;
		}//if/else.		
		
		
		//
		//this will store all the text contained in each of the "<string>" nodes.
		//it will be changed into one big Text node which will become the sole child
		//node of the "<in>" / "<out>" / complex / etc. Node.
		//
		StringBuffer buffy = new StringBuffer("");				
		
		
		//
		//NodeList is dynamic so store the size in an int.
		//also store the list of nodes in an array.
		//
		int strCount = stringList.size();
		
		//iterate across all "<string>" nodes and change into Text nodes.
		for(int a=0; a<strCount; ++a)
		{
			//"<string>" Element.
			com.scapatech.sdom.Element strEle = (com.scapatech.sdom.Element)stringList.get(a);						
																							
			//
			//must be 0 or 1 child Text nodes.
			//
			if(strEle.hasChildren())
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS2");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			//			
			//if 0 then just continue. (eg. "<string></string>")
			//
			String text = null;
			if (strEle.hasValue()) {
				text = strEle.getElmtVal().getValueString();
			}
			
			if(text != null)
			{
				//append the value of the Text node to the StringBuffer.
				buffy.append(text);					
			}//if.
			
		}//for.

		
		//
		//remove all child "<string>" nodes from the "<in>" / "<out>" / complex / etc. Node.
		//	
		parentElement.removeAllChildren();
		
		
		//should be 0 child nodes for parentNode.
		if(parentElement.hasChildren())
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_STRINGS7");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
		
		//
		//create a new Text node from the StringBuffer and append to "<in>"/"<out>".
		//
		try {
			parentElement.setElmtVal(buffy.toString());															
		} catch(SDOMException ex) {
			throw new MediatorDomException(ex.getMessage());
		}
	}//function.

	/**
	 * Returns the concatenated and unfragmented String contained in this in or out
	 * element. Returns null if this is not an in or out element. 
	 * NOTE that this does NOT remove nested string. It merely retrieves the content
	 * represented by the contained string elements.
	 * 
	 * @param inOrOutElement
	 * @return
	 */
	public String getUnfragmentedString(Element inOrOutElement)  {
		if (inOrOutElement == null) {
			return null;
		}
		// this must be either an in or out element
		if (!	(	inOrOutElement.getNodeName().equals(UsecaseTags.IN) 
				 || inOrOutElement.getNodeName().equals(UsecaseTags.OUT) ) ) {
			return null;
		}
		StringBuffer sb = new StringBuffer();
		
		NodeList stringList = ((Element)inOrOutElement).getChildNodes();
		int stringsCount = stringList.getLength();
		Node nextNode = null;
		Node text = null;
		for (int i = 0; i < stringsCount; i++) {
			nextNode = stringList.item(i);
			if (nextNode instanceof Text) {
				sb.append(((Text)nextNode).getNodeValue());
			} else if (nextNode instanceof Element) {
				if (((Element)nextNode).getNodeName().equals(UsecaseTags.STRING)) {
					text = nextNode.getFirstChild();
					if (text instanceof Text) {
						sb.append(((Text)text).getNodeValue());
					} else {
						return null;
					}
				} else {
					return null;
				}
			}
		}
		
		return sb.toString();
	}
	
	public String getUnfragmentedString( com.scapatech.sdom.Element inElement)throws MediatorDomException
	{
		String result = null;
		
		if (inElement != null && inElement.getQName().getLocalName().equals("in"))
		{
			List stringList = inElement.hasChildren() ? inElement.getChildren() : null;

			if (stringList != null)
			{
				StringBuffer buf = new StringBuffer();
				
				for (int i=0; i<stringList.size(); i++)
				{
					if(((com.scapatech.sdom.Element)stringList.get(0)).getQName().getLocalName().equals("string"))
					{
						buf.append(((com.scapatech.sdom.Element)stringList.get(0)).getElmtVal().getValueString());
					}
				}
				
				result = buf.toString();
			}
			else
				result = inElement.getElmtVal().getValueString();
		}
		
		return result;
	}
	
	
	/**
	 *	Removes nested "<string>" Elements and converts them into Text nodes. If the
	 *	'parent' is a "<data>" node then the removal of "<string>" Nodes will be 
	 *	done on the child "<in>" and/or "<out>" Nodes. If 'deep' is 'true' then all
	 *	"<string>" Elements that are not direct child Nodes of 'parent' will be converted
	 *	also.
	 *
	 *	Example:	<data>
	 *					<in>
	 *						<string>"AA"</string>
	 *						<string>"BB"</string>
	 *					</in>
	 *				</data>
	 *
	 *	will become:
	 *
	 *				<data>
	 *					<in>"AABB"</in>
	 *				</data>
	 *
	 * @param parent					The parent Element.
	 * @param deep						if 'true' then remove deep "<string>" Elements.
	 * @throws MediatorDomException		error.
	 */
	public void removeNestedStrings( Element parent, boolean deep )throws MediatorDomException
	{
		//
		//'null' check.
		//
		if(parent==null)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_NESTED_STRG1");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
		
		
		//
		//if "<data>" node.
		//	
		if(parent.getNodeName().equals("data"))
		{
			//	
			//list of all child nodes of "<data>".
			//
			NodeList ins = parent.getElementsByTagName("in");
			NodeList outs = parent.getElementsByTagName("out");
			
			//must be only 1 "<in>" and/or 1 "<out>".
			if( ((ins.getLength() != 1) && (outs.getLength() != 1)) )
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_NESTED_STRG2");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			//
			//get a list of all the child "<string>" of "<in>"/"<out>" and
			//transform each into Text nodes.
			//	
				
			if(ins.getLength()==1)
			{		
				Element inEle = (Element)ins.item(0);			
				removeStrings(inEle, deep);
			}//if.
			
			if(outs.getLength()==1)
			{		
				Element outEle = (Element)outs.item(0);			
				removeStrings(outEle, deep);
			}//if.
		}
		else
		{
			//
			//"<in>" / "<out>" / inside complex serialization / etc..
			//
			removeStrings(parent, deep);
		}//if/else.
																						
	}//function.


	/**
	 *	Removes nested "<string>" Elements and converts them into Text nodes. If the
	 *	'parent' is a "<data>" node then the removal of "<string>" Nodes will be 
	 *	done on the child "<in>" and/or "<out>" Nodes. If 'deep' is 'true' then all
	 *	"<string>" Elements that are not direct child Nodes of 'parent' will be converted
	 *	also.
	 *
	 *	Example:	<data>
	 *					<in>
	 *						<string>"AA"</string>
	 *						<string>"BB"</string>
	 *					</in>
	 *				</data>
	 *
	 *	will become:
	 *
	 *				<data>
	 *					<in>"AABB"</in>
	 *				</data>
	 *
	 * @param parent					The parent Element.
	 * @param deep						if 'true' then remove deep "<string>" Elements.
	 * @throws MediatorDomException		error.
	 */
	public void removeNestedStrings( com.scapatech.sdom.Element parent, boolean deep )throws MediatorDomException
	{
		//
		//'null' check.
		//
		if(parent==null)
		{
			String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_NESTED_STRG1");
			System.err.println("\n"+err_msg+"\n");
			throw new MediatorDomException(err_msg);
		}//if.
		
		
		//
		//if "<data>" node.
		//	
		if(parent.getQName().getLocalName().equals("data"))
		{
			//	
			//list of all child nodes of "<data>".
			//
			List ins = parent.getElementsByTagName("in");
			List outs = parent.getElementsByTagName("out");
			
			//must be only 1 "<in>" and/or 1 "<out>".
			if( ((ins.size() != 1) && (outs.size() != 1)) )
			{
				String err_msg = MediatorStrings.getString("DOM_CENTRAL_ERR_MSG_REMV_NESTED_STRG2");
				System.err.println("\n"+err_msg+"\n");
				throw new MediatorDomException(err_msg);
			}//if.
			
			//
			//get a list of all the child "<string>" of "<in>"/"<out>" and
			//transform each into Text nodes.
			//	
				
			if(ins.size()==1)
			{		
				com.scapatech.sdom.Element inEle = (com.scapatech.sdom.Element)ins.get(0);			
				removeStrings(inEle, deep);
			}//if.
			
			if(outs.size()==1)
			{		
				com.scapatech.sdom.Element outEle = (com.scapatech.sdom.Element)outs.get(0);			
				removeStrings(outEle, deep);
			}//if.
		}
		else
		{
			//
			//"<in>" / "<out>" / inside complex serialization / etc..
			//
			removeStrings(parent, deep);
		}//if/else.
																						
	}//function.

//
//the old version of "removeNestedStrings()".
//	 	 
/*
	public void removeNestedStrings( Element data, boolean deep )
		throws MediatorDomException
	{
		NodeList children = data.getChildNodes();
		boolean allStrings = true;
		Node next;
		String tagName;
		
		for (int i = 0; i < children.getLength(); i++) {
			next = children.item(i);
			if (next instanceof Text) {
				if (((Text)next).getNodeValue().equals("")) {
					if (children.getLength() == 1) {
						allStrings = false;
					} else {
						allStrings = true;	
					}
				} else {
					allStrings = false;
					break;	
				}
			} else if (next instanceof Element) {
				tagName = ((Element)next).getTagName();
				if (!tagName.equals("string")) {
					allStrings = false;
					break;	
				}
			} else {
				allStrings = false;	
			}
		}
		
		Node textContent;
		NodeList nextChildren;
		StringBuffer concText = new StringBuffer();
		Text concTextNode = null;
		
		if (allStrings) {
			for (int i = 0; i < children.getLength(); i++) {
				next = children.item(i);
				nextChildren = next.getChildNodes();
				
				if (nextChildren.getLength() > 1) {
					throw new MediatorDomException( "DomCentral.removeNestedStrings(1) - <string> contained elements."+data );
				} else {
					textContent = next.getFirstChild();
					if (textContent instanceof Text) {
						concText.append( ((Text)textContent).getNodeValue() );
					} else {
						throw new MediatorDomException( "DomCentral.removeNestedStrings(2) - <string> contained elements."+textContent );	
					}
				}
			}
			while (children.getLength() > 0) {
				data.removeChild(children.item(0));	
			}
			concTextNode = usecase.createTextNode(concText.toString());
			data.appendChild(concTextNode);
		} else {
			if (deep) {
				for (int i = 0; i < children.getLength(); i++) {
					next = children.item(i);
					if (next instanceof Element) {
						removeNestedStrings((Element)next, deep);	
					}
				}	
			}
		}
	}
*/
	
	
	public void removeParameterReferences(Element element, boolean deep) 
	{
		removeAttribute(element, "parameter");
			
		if (deep) 
		{
			NodeList children = element.getChildNodes();
			int count = children.getLength();
			Node next;
			
			for (int i = 0; i < count; i++) 
			{
				next = children.item(i);
				
				if (next instanceof Element) 
				{
					removeParameterReferences((Element)next, deep);
				}//if.	
			}//for.	
		}//if.
	}//function.
	
	public void removeGroupReferences(Element element, boolean deep) 
	{
		removeAttribute(element, "group");
			
		if (deep) 
		{
			NodeList children = element.getChildNodes();
			int count = children.getLength();
			Node next;
			
			for (int i = 0; i < count; i++) 
			{
				next = children.item(i);
				
				if (next instanceof Element) 
				{
					removeGroupReferences((Element)next, deep);
				}//if.	
			}//for.	
		}//if.
	}//function.

	public void removeParameterReferences(Element element, boolean deep, String parameterName) 
	{
		if (element.getAttribute("parameter").equals(parameterName))
			removeAttribute(element, "parameter");
			
		if (deep) 
		{
			NodeList children = element.getChildNodes();
			int count = children.getLength();
			Node next;
			
			for (int i = 0; i < count; i++) 
			{
				next = children.item(i);
				
				if (next instanceof Element) 
				{
					removeParameterReferences((Element)next, deep, parameterName);
				}//if.	
			}//for.	
		}//if.
	}//function.
	
	public void removeGroupReferences(Element element, boolean deep, String groupName) 
	{
		if (element.getAttribute("group").equals(groupName))
		{
			System.out.println("removing attribute group = " + element.getAttribute("group"));
			
			removeAttribute(element, "group");
		}
			
		if (deep) 
		{
			NodeList children = element.getChildNodes();
			int count = children.getLength();
			Node next;
			
			for (int i = 0; i < count; i++) 
			{
				next = children.item(i);
				
				if (next instanceof Element) 
				{
					removeGroupReferences((Element)next, deep, groupName);
				}//if.	
			}//for.	
		}//if.
	}//function.

//	
//old.
//TaskLanguage 1.0.
//
	/**
	 * Strips the nesting from a set of nested <code>&gt;in&lt;<code> Elements.  This 
	 * function does not handle cases where there are more than one child Text nodes of a 
	 * given <code>&gt;in&lt;<code> Element.  In that case, all Text children except the 
	 * first will be ignored and their information lost
	 *
	 * @param data The parent <code>&gt;data&lt;<code> Element
	 * @param ins All the child <code>&gt;in&lt;<code> Elements of the <code>&gt;data&lt;<code>
	 * parameter.  The first of these <code>&gt;in&lt;<code> Elements should always be
	 * the parent of the others.  
	 */
/*
	public void removeNestedIns( Element data, NodeList ins )
		throws MediatorDomException
	{
		
		if ( ins.getLength() <= 1 )
		{
			throw new MediatorDomException( "DomCentral.removeNestedIns() was passed a nodelist with one or zero <in> Elements" );
		}
		
		 //
		 // The first <in> is the parent of all the other <in> Elements
		 //
		Element parentIn = (Element) ins.item( 0 );
		while ( ins.getLength() > 1 )
		{
			 //
			 // In the nested case, we have to find the captured text value for
			 // each child <in> node, and replace the <in> with a new Text node
			 // with that value.   A normalize will be necessary at the end.  
			 //
			Element childIn = (Element) ins.item( 1 );
			Text text = getFirstText( childIn );
			if ( text == null )
			{
				 //
				 // We wouldn't normally expect an <in> to have no child nodes, but we can
				 // just remove it
				 //
				parentIn.removeChild( childIn );
			}
			else
			{
				 //
				 // Otherwise, just replace the child <in> with the text
				 //
				parentIn.replaceChild( text, childIn );
			}
		}
		
		NodeList pi = parentIn.getChildNodes();

		for ( int i=0; i<pi.getLength(); i++ )
		{
			Node node = pi.item( i );
		}
		
		if ( pi.getLength() == 0 )
		{
			throw new MediatorDomException( "DomCentral.removeNestedIns() - the <in> node had no children" );
		}

		if ( ( containsOnlyText( pi ) ) && ( pi.getLength() >= 2 ) )
		{
			//
			// Get all the texts together and then combine them
			//
			StringBuffer sb = new StringBuffer( "" );
			for ( int i=0; i<pi.getLength(); i++ )
			{
				Text text = (Text) pi.item( i );
				sb.append( text.getNodeValue() );
			}
			
			//
			// Remove all child text nodes except the first one
			//
			while ( pi.getLength() > 1 )
			{
				parentIn.removeChild( pi.item( 1 ) );
			}
			
			//
			// Set the StringBuffer value into the remaining text node
			//
			Text text = (Text) pi.item( 0 );
			text.setNodeValue( sb.toString() );
		}
		else
		{
			throw new MediatorDomException( "DomCentral.removeNestedIns() - the stripped in contained something other than Text nodes" );
		}
		
		for ( int i=0; i<pi.getLength(); i++ )
		{
			Node node = pi.item( i );
		}
		
	}
*/
	
	
	/**
	 * Removes an attribute from an element, if an attribute of that name exists in the
	 * Element
	 *
	 * @param element The Element we wish to remove the attribute from
	 * @param name The name of the attribute
	 */
	public void removeAttribute( Element element, String name )
	{
		Attr attr = element.getAttributeNode( name );
		if ( attr != null )
		{
			element.removeAttributeNode( attr );
		}//if.
	}//function.
	

    /**
     * Restores the emergency back-up usecase
     */
    public void restoreEmergencyBackup()
    {
        usecase = emergencyBackup;
    }
    
    /**
     * Saves the usecase document to file according to an absolute path specified in the input
     *
     * @param filename The absolute path of the file to be used for saving
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the usecase is null, or if the document
     * cannot be saved to this file
     */
    public void saveUsecase( String filename ) throws MediatorDomException
    {
        if ( usecase == null )
        {
            throw ( new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_CANT_SAVE_FILE") ) );
        }
        try
        {
            documentHelper.storeDocument( usecase, filename );
            backupUsecase = usecase;
            display( true );
            changed = false;
        }
        catch ( DocumentHelperException e )
        {
            throw ( new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_SAVE_USECASE")+" " + e.getMessage() ) );    
        }
    }

    /**
     * Sets the application document and creates a new usecase with empty execute and declare nodes
     *
     * @param input The application document
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If there a failure to create the new usecase 
     */    
    public void setApplication( org.w3c.dom.Document input)
        throws MediatorDomException    
    {    	
        try
        {
            application = input;
            typeHelper = new TypeHelper(application);
            
            documentHelper.setTypeHelper(typeHelper);
                                                
            ApplicationValidator appValidator = new ApplicationValidator(this);            
            boolean isValidApp = appValidator.validate();
            if(!isValidApp)
            {
            	String err_msg = appValidator.getError();
            	
            	System.err.println("\n" + err_msg + "\n");
            	
            	getDisplayer().setError(err_msg);
            	
            	throw (new MediatorDomException(err_msg));
            }//if.            
            
	        setProcedureHashtable();
            Element applicationPrime = application.getDocumentElement();
            String applicationName = applicationPrime.getAttribute( "name" );
                                                
            usecase = documentHelper.blankDocument( "usecase" );
            Element usecasePrime = usecase.getDocumentElement();
            usecasePrime.setAttribute( "application", applicationName );

            Element declareElement = usecase.createElement("declare");
            usecasePrime.appendChild(declareElement);
            
            Element executeElement = usecase.createElement("execute");
            usecasePrime.appendChild(executeElement);
            
            
            String baseVersion = applicationPrime.getAttribute("baseVersion");
            String connectorVersion = applicationPrime.getAttribute("connectorVersion");            
            usecasePrime.setAttribute("baseVersion",baseVersion);
            usecasePrime.setAttribute("connectorVersion",connectorVersion);
        }
        catch ( DocumentHelperException e )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_DOC_HELP_EXCP")+" " + e.getMessage() );    
        } 
        catch ( TypeHelperException e )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_TYPEHELPEXCP")+" " + e.getMessage() );    
        } 
    }
    
    /**
     * Sets the application according to the name of an application/directory.  So, for example, if directoryname
     * was "http", then calling this function would result in the file applications/http/application.xml
     * being loaded
     *
     * @param appname The name of the application, which is also a directory name
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the application fails to load, which may
     * happen if the directory does not exist, or if the file does not contain a valid xml format
     */
	public void setApplication( String appname ) throws MediatorDomException
	{		
        String dtdPath = Utilities.stdPath("applications" + File.separator + appname + File.separator);
	    try
	    {
	        application = documentHelper.fetchScapaDocFromXMLContainer(dtdPath + "application.xml", true);
	        typeHelper = new TypeHelper(application);	        	        
	        
	        documentHelper.setTypeHelper(typeHelper);
	        	        
	        ApplicationValidator appValidator = new ApplicationValidator(this);            
            boolean isValidApp = appValidator.validate();
            if(!isValidApp)
            {
            	String err_msg = appValidator.getError();
            	
            	System.err.println("\n" + err_msg + "\n");
            	
            	getDisplayer().setError(err_msg);
            	
            	throw (new MediatorDomException(err_msg));
            }//if.	        
	        
	        setProcedureHashtable();
    	}
    	catch (DocumentHelperException e)
    	{
    	    throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_SET_APP")+" " + e.getMessage() );
    	}
        catch ( TypeHelperException e )
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_TYPEHELPEXCP")+" " + e.getMessage() );    
        } 
	}
	
	/**
	 * Sets the changed boolean to input, which keeps track of whether the dom tree has
	 * been altered since the last save
	 *
	 * @param input	Whether a change has been made
	 * @see #hasChanged
	 */
	public void setChanged( boolean input )
	{
		changed = input;
	}
	
    /**
     * @param disp A class implementing Displayer (so far, only MediatorDisplayer implements this)
     */
    public void setDisplayer( Displayer disp )
    {
        displayer = disp;
    }
    
    /**
     * Creates a Hashtable of all the parameter elements in the usecase document.  The key is the 
     * name attribute of the elements
     *
     * @see #getParameterHashtable
     * @exception com.scapatech.controller.mediator.hyades.core.testui.mediator.scapa.mediator.MediatorDomException If the usecase was null, or any element
     * had no name attribute or had a duplicate already in the parameter hashtable
     */
	public void setParameterHashtable()
		throws MediatorDomException
	{
		parameterHashtable = null;
		parameterHashtable = new Hashtable();
		
		if ( usecase == null )
		{
			throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_ATT_SET_PARAM") );
		}
		Element usecasePrime = usecase.getDocumentElement();
		NodeList parameters = usecasePrime.getElementsByTagName( "parameter" );
		int parametersCount = parameters.getLength();
		for (int i=0; i<parametersCount; i++)
		{
			Element parameter = (Element) parameters.item(i);
			String parameterName = parameter.getAttribute( "name" );
			if ( parameterName.equals( "" ) )
			{
				throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_SET_PARAM_HASH_TABLE") );
			}
			Object object = parameterHashtable.put( parameterName, parameter );
			if ( object != null )
			{
				throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_DUP_PARAM_NAMES") );
			}
		}
	}
	
												
	/**
	 * Creates a hashtable of procedure elements using the procedure name 
	 * as a key (this defines uniqueness)
	 *
	 * @see #getProcedureHashtable
	 */	
	public void setProcedureHashtable()
	{
	    if ( application == null )
	    {
	        System.out.println( "Attempted to set procedure hashtable when application was null" );	        
	    }
	    Element applicationPrime = application.getDocumentElement();
	    NodeList procedures = applicationPrime.getElementsByTagName( "procedure" );
	    int proceduresCount = procedures.getLength();
	    procedureHashtable = new Hashtable( proceduresCount );
	    for (int i=0; i<proceduresCount; i++ )
	    {
	        Element procedure = (Element) procedures.item(i);
	        String procedureName = procedure.getAttribute( "name" );
	        
	        
	        //
	        //all procedures must have unique names so the 'procedureName'
	        //will provide the unique key.
	        //
	        
	        //
	        //old
	        //
	        //NodeList arguments = procedure.getElementsByTagName( "argument" );
	        //procedureHashtable.put( procedureName + arguments.getLength(), procedure );
	        
	        //
	        //new
	        //
	        procedureHashtable.put( procedureName , procedure );
	    }
	}
	
	
	/**	 
	 *	@param procName		The name of the procedure.
	 *	@return	rtn			The Element for the named procedure.	 
	 */
	public Element getProcedureElement(String procName)
	{
		Element rtn = null;
		
		//null argument.
		if(procName==null)
		{
			rtn = null;
			return (rtn);
		}//if
		
		//empty string.
		if(procName.equals(""))
		{
			rtn = null;
			return (rtn);
		}//if.
		
		//could be null.
		rtn = (Element)procedureHashtable.get(procName);				
				
		return (rtn);		
	}//function.
								
						
	/**
	 * Returns the procedure element associated with this call element
	 * thus its template.
	 * 	 
	 */
	public Element getProcedureElement(Element call) throws MediatorDomException 
	{
		Element procedure = null;
				
		
		//
		//changed if statement.
		//		
		if (call != null) 
		{
			if(call.getTagName().equals("call"))
			{
				String name = call.getAttribute("procedure");
				
				
		        //
		        //all procedures must have unique names so the 'procedureName'
		        //will provide the unique key.
		        //
		        
		        //
		        //old
		        //
				//int argCount = call.getElementsByTagName("data").getLength();
				//String key = name + argCount;
				
				//
				//new
				//
				String key = name;
				
				procedure = (Element)procedureHashtable.get(key);	
			}//if.
			
		} else 
		{
			throw new MediatorDomException(MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_GET_PROC_EL"));	
		}
		
		return procedure;	
	}
	
	
	/*
	public ProcedureInfo getProcedureInfo(Element call) throws MediatorDomException {
		ProcedureInfo info = null;
		
		return info;	
	}
	*/
	
	
	/**
	 * Sets the backup on lock boolean.  This will decide whether a backup will be taken
	 * when a lock is requested
	 */
	public void takeBackupOnLockRelease( boolean backup )
	{
		backupOnLockRelease = backup;
	}
	 
	/**
	 * If the current domManipulator implements MediatorInvoker, this will
	 * call its abandon method
	 */	
	public void tellLockerToAbandon()
	{
		if ( locker != null )
			if ( locker instanceof IMediator )
				((IMediator)locker).abandon();
	}
	
	/**
	 * Removes lock from the holding DomManipulator
	 */
	public void unlockAll()
	{
		System.out.println( "DomCentral received unlockAll command" );
	    for (int i=0; i<domManipulators.size(); i++)
	    {
	        IDomManipulator dm = (IDomManipulator) domManipulators.elementAt(i);
	        dm.setLock( false );
	    }
	    locker = null;
	}
	
	/**
	 * Utility function for checking whether a document is currently in a valid format
	 *
	 * @param doc The document
	 */
    public void validate( org.w3c.dom.Document doc ) throws MediatorDomException
    {
        try
        {
	        (new DocumentHelper()).validDocument(doc);
        }
        catch (DocumentHelperException e)
        {
            throw new MediatorDomException( MediatorStrings.getString("DOM_CENTRAL_MEDI_EXCP_DOCHELPEXCP")+" " + e.getMessage() );
        }
    }
    
    
    public TypeHelper getTypeHelper() {
    	return typeHelper;	
    }
}
