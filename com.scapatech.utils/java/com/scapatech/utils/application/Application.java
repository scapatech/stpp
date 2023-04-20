package com.scapatech.utils.application;


import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.sdom.app.DescribeElement;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.license.ApplicationCRC;
import com.scapatech.utils.license.ApplicationCRCException;

/**
 * Provides a java interface to an application.xml document. An application.xml document
 * describes the interface to a given application (aka application-connector, aka environment).
 * E.g. the file [Scapa-Installation-Directory]/applications/essbase/application.xml describes
 * the interface to the essbase application connector (i.e. Scapa's wrapper around the essbase api).
 *
 * Each <code>Modality</code> constructs an <code>XMLHolder</code> at compile time which in turn
 * creates its own <code>Application</code>. In other words a separate <code>Application</code>
 * is created for each <code>Modality</code> even if multiple modalities use the same application
 * connector.
 *
 *	@author		Steven McGovern, etc.
 *	@version	2.0, 04/15/03
 */
public class Application
{

    public static final String LINE_TERM = "\r\n";
    
    static final String DESC_RTN = "__SCAPA_RTN__";


    //
    //from <application> attribute "name".
    //

    //
    /*  The name of the directory, within the [Scapa-Installation-Directory]/applications
        directory which contains the relevant application.xml (this should be the same as
        the 'name' attribute of the 'application' element within the application.xml file) */
    String name;



    //
    //from <application> attribute "image".
    //

    //
    /*  The value of the 'image' attribute of the 'application' element within the application.xml.
        Should be the path name (relative to the Scapa installation directory) of a .gif file containing
        the icon image for the application. */
    String image;


    //
    //from <application> attribute "baseVersion".
    //
    /**
    *   This is the version of the Task Language (compulsory).
    *
    */
    String baseVersion = "";


    //
    //from <application> attribute "connectorVersion".
    //
    /**
    *   This is the current version of the connector represented by the named application
    *   document (compulsory).
    */
    String connectorVersion = "";


    //
    //from <converter> attribute "name".
    //
    /**
    *   This (optional tag "<converter>") allows an application specific converter class.
    *   This converter class will perform conversions for tasks referencing an outdated
    *   connector version.
    */
    String converterName = "";


    /**
     * The name of the wrapper.
     */
    String wrapperName = "";

    /**
     * The name of the parentConnector.
     */
    String parentConnector = null;
    

    /**
     *	This is used to make sure that the 'name' attribute for a field is unique across
     *	ALL complex types.
     */
    ArrayList allFieldNames = new ArrayList();


    /*  The description of the application connector obtained from the contents of the 'describe'
        element within the application.xml */
    String description;

    /*  Keeps track of the number of procedure references made during compilation. Basically if
        referCount > 0 then the compiled program should include an instruction to load the
        application wrapper */
    int referCount = 0;

    /*  Holds all the data on 'procedure' SDOM elements found in the application.xml */
    Hashtable procedures = new Hashtable();

    
    Category rootCategory = new Category(this);

    /*  Holds all the data on 'context' SDOM elements found in the application.xml */
    //
	//
	//<context> not to be used in TaskLanguage2.0.
	//
    //Hashtable contexts = new Hashtable();


    /**
    *   Holds all the data on 'primitive' SDOM elements found in the application.xml.
    *   Each will be stored as a "Primitive" object using its "alias" name.
    */
    Hashtable primitives = new Hashtable();


    /**
    *   Holds all the data on 'complex' SDOM elements found in the application.xml.
    *   Each will be stored as a "Complex" object using its "name" or "alias" name.
    */
    Hashtable complexTypes = new Hashtable();

	ArrayList baseTypes = new ArrayList();

	ArrayList baseComplexTypes = new ArrayList();

	/**
	 *	Holds all the data on 'complex' SDOM elements found in the application.xml
     *	that have a base type 'object'. These types will need to be created via
     *	the "__createComplex" procedure. None of the 4 standard complex types will
     *	be in this list.
	 */
	Hashtable objectComplexTypes = new Hashtable();


    /**
     *	If any new API calls are found by this application's capture tool this table
     *	will contains the "Procedure" objects which can be used to
     *	generate and recompile a new wrapper .dll and update the application.xml.
     */
    Hashtable newAPITable = new Hashtable();


    //
	//name of application obtained from "<application>" attribute 'name'.
	//
	//this is the same as 'name' so isn't much use.
	//
	//it is handy though, to prevent confusion with function parameters which are
	//called 'name' also.
	//
	//
	String app_name = "";

	ArrayList invokers = new ArrayList();
	ArrayList invokers2 = new ArrayList();
	
	ArrayList collators = new ArrayList();
	ArrayList mediators = new ArrayList();


    /**
     *	Autoresonate value.
     */
    private boolean autorez = false;
    
    static ArrayList<String> pureScapaPAPI = new ArrayList<String>();
    static
    {
    	pureScapaPAPI.add("ScapaAPIClientCreate");
    	pureScapaPAPI.add("ScapaAPIClientDestroy");
    	pureScapaPAPI.add("ScapaAPIClientLogging");
    	pureScapaPAPI.add("ControllerAutoConnect");
    	pureScapaPAPI.add("PerfmonQueryCreate");
    	pureScapaPAPI.add("PerfmonQuerySample");
    	pureScapaPAPI.add("PerfmonQueryDestroy");
    	pureScapaPAPI.add("PerfmonTestControllerStart");
    	pureScapaPAPI.add("Sleep");
    	pureScapaPAPI.add("IntegerToString");
    	pureScapaPAPI.add("StringToInteger");
    	pureScapaPAPI.add("LongToString");
    	pureScapaPAPI.add("StringToLong");
    	pureScapaPAPI.add("FloatToString");
    	pureScapaPAPI.add("StringToFloat");
    	pureScapaPAPI.add("DoubleToString");
    	pureScapaPAPI.add("StringToDouble");
    	pureScapaPAPI.add("TestControllerAutoConnect");

    }

    /**
     *  Constructor.
     *
     *  @param name                     		The name of the directory, within the [Scapa-Installation-Directory]/applicationsdirectory which contains the application.xml.
     *  @exception IOException    	 			error.
     *  @exception ApplicationCRCException    	error.
     */
    public Application(File file, String name) throws IOException, ApplicationCRCException
    {
		this(file,name,true);
    }


    /**
     *  Constructor.
     *
     *  @param name                     		The name of the directory, within the [Scapa-Installation-Directory]/applicationsdirectory which contains the application.xml.
     *  @exception IOException    	 			error.
     *  @exception ApplicationCRCException    	error.
     */
    public Application(String name) throws IOException, ApplicationCRCException
    {
		this(name,true);
    }

	/**
	 *  Constructor.
     *
     *  @param name                     		The name of the directory, within the [Scapa-Installation-Directory]/applicationsdirectory which contains the application.xml.
     *	@param check_crc						Check crc.
     *  @exception IOException    	 			error.
     *  @exception ApplicationCRCException    	error.
	 */
    public Application(File file, String name, boolean check_crc) throws IOException, ApplicationCRCException
    {
		baseTypes.add("byte");
		baseTypes.add("short");
		baseTypes.add("long");
		baseTypes.add("int");
		baseTypes.add("boolean");
		baseTypes.add("char");
		baseTypes.add("char16");
		baseTypes.add("float");
		baseTypes.add("double");

		baseComplexTypes.add("object");
		baseComplexTypes.add("opaque");
		baseComplexTypes.add("string");
		baseComplexTypes.add("block");


		loadApplication(file,name,check_crc);
    }

	/**
	 *  Constructor.
     *
     *  @param name                     		The name of the directory, within the [Scapa-Installation-Directory]/applicationsdirectory which contains the application.xml.
     *	@param check_crc						Check crc.
     *  @exception IOException    	 			error.
     *  @exception ApplicationCRCException    	error.
	 */
    public Application(String name, boolean check_crc) throws IOException, ApplicationCRCException
    {
		baseTypes.add("byte");
		baseTypes.add("short");
		baseTypes.add("long");
		baseTypes.add("int");
		baseTypes.add("boolean");
		baseTypes.add("char");
		baseTypes.add("char16");
		baseTypes.add("float");
		baseTypes.add("double");

		baseComplexTypes.add("object");
		baseComplexTypes.add("opaque");
		baseComplexTypes.add("string");
		baseComplexTypes.add("block");

		loadApplication(name,check_crc);
    }

	/**
	 *	@return app_name	The app name.
	 */
	public String getApplicationName() {
		return app_name;
	}
	
	/**
	 *  Load the application.xml.
     *
     *  @param name                     		The name of the directory, within the [Scapa-Installation-Directory]/applicationsdirectory which contains the application.xml.
     *	@param check_crc						Check crc.
     *  @exception IOException    	 			error.
     *  @exception ApplicationCRCException    	error.
	 */
	public void loadApplication(File file, String name, boolean check_crc) throws IOException, ApplicationCRCException
	{
        this.name = name;
        com.scapatech.sdom.XMLDoc sdomAppXml = fetchScapaAppDocument(file.getAbsolutePath());
		loadApplication(sdomAppXml,check_crc);
	}

	/**
	 *  Load the application.xml.
     *
     *  @param name                     		The name of the directory, within the [Scapa-Installation-Directory]/applicationsdirectory which contains the application.xml.
     *	@param check_crc						Check crc.
     *  @exception IOException    	 			error.
     *  @exception ApplicationCRCException    	error.
	 */
	public void loadApplication(String name, boolean check_crc) throws IOException, ApplicationCRCException
	{
        this.name = name;
        com.scapatech.sdom.XMLDoc sdomAppXml = fetchScapaAppDocument( Utilities.stdPath("applications\\" + name + "\\application.xml") );
		loadApplication(sdomAppXml,check_crc);
	}

	public void loadApplication(com.scapatech.sdom.XMLDoc sdomAppXml, boolean check_crc) throws IOException, ApplicationCRCException
	{

        try
        {
//            com.scapatech.sdom.XMLDoc sdomAppXml = fetchScapaAppDocument( Utilities.stdPath("applications\\" + name + "\\application.xml") );

			if (check_crc) {

	            File application_xml = new File(Utilities.stdPath("applications\\" + name + "\\application.xml"));
	            File application_crc = new File(Utilities.stdPath("applications\\" + name + "\\application.crc"));

				byte[] crc1 = null;
				byte[] crc2 = null;

				try {

		            crc1 = ApplicationCRC.calculateCRCFromFile(application_xml);
		            crc2 = ApplicationCRC.readCRCFromFile(application_crc);

				} catch (FileNotFoundException e) {
					throw new ApplicationCRCException (name+" application crc or xml not found");
				} catch (Exception e) {
					throw new ApplicationCRCException (name+" has invalid application crc");
				}

	            if (ApplicationCRC.compareCRCs(crc1,crc2) == false) {
	            	throw new ApplicationCRCException(name+" application xml has been modified");
	            }//end if

			}//end if


            com.scapatech.sdom.Element root = sdomAppXml.getDocumentElement();
            this.image = Application.getAttributeValue( root, "image");

            //
			//name of application obtained from "<application>" attribute 'name'.
			//
			this.app_name = Application.getAttributeValue( root, "name");


            //
            //get the value of the "baseVersion" attribute.
            //
            this.baseVersion = Application.getAttributeValue( root, "baseVersion" );


            //
            //get the value of the "connectorVersion" attribute.
            //
            this.connectorVersion = Application.getAttributeValue( root, "connectorVersion" );


            //
            //set the name of the wrapper (can be empty).
            //
            this.wrapperName = Application.getAttributeValue(root,"wrapper");
            
            String c = Application.getAttributeValue(root, "connector");
            
            if (c != null && c.trim().length() > 0)
            	parentConnector = c;

            //
            //set the value of the autoresonte attribute on the application tag.
            //
            String ta = Application.getAttributeValue(root,"autoresonate");
            if(ta.equals("true"))
            {
            	this.autorez = true;
            }//if.


            //
            //go through all the child elements of "<application>" checking tag names.
            //
            List conList = root.getChildren();
            if( conList != null ) //shouldn't be 'null'.
            {
                for(int a=0; a<conList.size(); ++a)
                {
                    com.scapatech.sdom.Element child = (com.scapatech.sdom.Element)conList.get(a);
                    com.scapatech.sdom.QName qnam = child.getQName();
                    String qStr = qnam.getLocalName();

                    if (qStr.equals("invoke"))
                    {
                    	invokers.add(new Invoker(this, child));
                    }
                    else if (qStr.equals("invoke2"))
                    {
                    	invokers2.add(new Invoker2(child));
                    }
                    else if (qStr.equals("collator"))
            		{
                    	collators.add(new SubInvoker(child));
            		}
                    else if (qStr.equals("mediator"))
            		{
                    	mediators.add(new SubInvoker(child));
            		}
                    else if( qStr.equals("converter") ) //check for "<converter>".
                    {
                        //get the attribute value of "name".
                        this.converterName = Application.getAttributeValue( child, "name" );
                    }

                    else if( qStr.equals("primitive") ) //check for "<primitive>".
                    {
                        //get the "alias" attribute value.
                        String aliasStr = Application.getAttributeValue( child, "alias" );

						//get the "base" attribute value.
                        String baseStr = Application.getAttributeValue( child, "base" );


	                    //
	                    //if the 'base' for the new primitive definition is not
	                    //one of the 9 standard types throw an exception.
	                    //

	                    //
	                    //check 1:	redefining one of the 9 standard primitive types.
	                    //
	                    //	eg.	<primitive alias="int" base="int">
	                    //			etc...
	                    //		</primitive>
	                    //
			//////////////////////////////////
	                    if(
	                    	(baseTypes.contains(aliasStr) //if 'alias' is one from the 9 above.
	                    	&&
	                    	!baseStr.equals("")) //if there is a 'base' attribute.

	                    	||

	                    	(baseTypes.contains(aliasStr) && child.getChildCount() > 1)

	                    	||

	                    	(baseTypes.contains(aliasStr) && (child.getElementsByTagName("describe").size()==0) && child.getChildCount() > 0)
	                 	  )
	                    {
	                    	//
	                    	//cannot redefine the 9 standard primitive types.
	                    	//
	                    	String err_msg = "Error in \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".\n"
	                    				   + "Cannot redefine \"" + aliasStr + "\" which is one of the 9 standard <primitive> types:\n"
	                    				   + "byte,short,long,int,float,double,boolean,char,char16.";

	                    	System.err.println( "\n" + err_msg + "\n" );

	                    	throw ( new IOException(err_msg) );
	                    }//if


	                    //
	                    //check 2:	base is one of the 9 standard primitive types.
	                    //
	                    if(
	                    	!(baseTypes.contains(baseStr))//base is not one of the above 9.
	                    	&&
	                    	!(baseTypes.contains(aliasStr)) //alias is not one of the above 9.
	                      )
	                    {
	                    	String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
	                    		+ "contains a custom <primitive> type \"" + aliasStr + "\" that doesn't extend one of the\n"
	                    		+ "9 standard types: byte,short,long,int,float,double,boolean,char,char16.";

	                    	System.err.println( "\n" + reason + "\n" );

	                    	throw ( new IOException(reason) );
	                    }//if



	                    //
						//check 3: the 'alias' is unique for this application.xml.
						//
						if( primitives.containsKey(aliasStr) )
						{
							//
                            //more than one primitive with the name 'aliasStr'.
                            //throw an exception.
                            //

                            String reason =   "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                                            + "contains more than one <primitive> definition with the same 'alias' attribute \"" + aliasStr + "\".";

							System.err.println( "\n" + reason + "\n" );

                            throw ( new IOException(reason) );
						}//if



						//
						//check 4: "<primitive>" can have either:
						//				(minValue)?, (maxValue)?,
						// or			(fixed)?,
						// or			(enum)*.
						//
						boolean error_booly = false;

						if((child.getElementsByTagName("minValue").size()>0)
							||
							child.getElementsByTagName("maxValue").size()>0)
						{
							if(child.getElementsByTagName("fixed").size()>0)
							{
								error_booly = true;
							}//if.

							if(child.getElementsByTagName("enum").size()>0)
							{
								error_booly = true;
							}//if.
						}//if.

						if(child.getElementsByTagName("fixed").size()>0)
						{
							if(child.getElementsByTagName("minValue").size()>0)
							{
								error_booly = true;
							}//if.

							if(child.getElementsByTagName("maxValue").size()>0)
							{
								error_booly = true;
							}//if.

							if(child.getElementsByTagName("enum").size()>0)
							{
								error_booly = true;
							}//if.
						}//if.

						if(child.getElementsByTagName("enum").size()>0)
						{
							if(child.getElementsByTagName("minValue").size()>0)
							{
								error_booly = true;
							}//if.

							if(child.getElementsByTagName("maxValue").size()>0)
							{
								error_booly = true;
							}//if.

							if(child.getElementsByTagName("fixed").size()>0)
							{
								error_booly = true;
							}//if.
						}//if.

						if(error_booly)
						{
							String reason =   "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                                            + "contains an invalid <primitive> definition \"" + aliasStr + "\".";

							System.err.println( "\n" + reason + "\n" );

                            throw ( new IOException(reason) );
						}//if.
			//////////////////////////////////



	                    //
	                    //build a "Primitive" object for this "<primitive>"
	                    //
		                Primitive newPrim = new Primitive(child);

	                    //
	                    //store in the "primitives" table using the "alias" attribute as the key.
	                    //
	                    primitives.put( aliasStr, newPrim );
                	}

                    else if( qStr.equals("describe") ) //check for "<describe>".
                    {
                        //match. get the value of the "<describe>VALUE</describe>".
                        com.scapatech.sdom.ElmtVal val = child.getElmtVal();
                        if( val != null )//null check.
                        {
	                        this.description = val.getValueString();

	                        //System.out.println("Setting application " + this.getApplicationName() + " description - \"" + this.description + "\"");
	                        //this.description = Application.removeQuotes(description);//remove quotes.
                    	}
                    	else
                    	{
                    		//
                    		//empty "<describe>".
                    		//
                    		this.description = "";
                    	}//if
                    }

                    else if( qStr.equals("procedure") ) //check for "<procedure>".
                    {
                        //
                        //match. add new "Procedure" object to the "procedures" Hashtable
                        //for this SDOM element.
                        //
                        String procName = Application.getAttributeValue(child, "name");

                        if( procedures.containsKey(procName) )//check that the "procName" key is unique.
                        {
                            //
                            //more than one procedure with the name "procName".
                            //throw an exception.
                            //

                            String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                                            + "contains more than one <procedure> with the same 'name' attribute \"" + procName + "\".";

                            System.err.println( "\n" + reason + "\n" );

                            throw ( new IOException(reason) );
                        }else
                        {
                            //
                            //nope. add to "procedures" Hashtable using the "procName" as the key.
                            //
                            Procedure newProc = new Procedure( child, name );
                            procedures.put(procName, newProc);
                            
                            if (newProc.isVisible())
                            {
                            	if (newProc.getCategories() == null || newProc.getCategories().size() == 0)
                            		rootCategory.addMethod(newProc.getName());
                            	else
                            		for (int i=0; i<newProc.getCategories().size(); i++)
                            			rootCategory.addMethod(newProc.getName(), newProc.getCategories().get(i));
                            }
                            	

                        }//if/else
                    }
                    
                    else if( qStr.equals("category") ) //check for "<category>".
                    {
                    	rootCategory.add(child);
                    }

					//
					//<context> not to be used in TaskLanguage2.0.
					//
					//
					/*
                    else if( qStr.equals("context") ) //check for "<context>"
                    {
                        String tstStr = Application.getAttributeValue( child, "name" );

                        if( contexts.containsKey( tstStr ) ) //check 'name' is unique.
                        {
                        	//
                            //more than one <context> with the same name.
                            //throw an exception.
                            //

                            String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                                            + "contains more than one <context> with the same 'name' attribute \"" + tstStr + "\".";

                            System.err.println( "\n" + reason + "\n" );

                            throw ( new IOException(reason) );

                        }else
                        {
                        	//
                        	//add to 'contexts' table.
                        	//
                        	Context newCtx = new Context( child );
                        	contexts.put( newCtx.getName(), newCtx );

                        }//if/else

                    }
                    */

                    else if( qStr.equals("complex") ) //check for "<complex>".
                    {
                    	//
                        //build a "Complex" object. add to "complexTypes".
                        //

                        //
                        //get 'name'/'alias' attributes.
                        //
                        String complexNameTemp = Application.getAttributeValue( child, "name");
                        String complexAliasTemp = Application.getAttributeValue( child, "alias" );
                        String complexBaseTemp = Application.getAttributeValue( child, "base" );

                        //
                        //
                        //
                        //check 1: that neither the 'name' or 'alias' are one of
                        //		   the 4 standard complex types (stop redefining).
                        //
                        //
                        //
			/////////////////////////////////
                        ArrayList listy = new ArrayList();
                        listy.add("object");
                        listy.add("opaque");
                        listy.add("string");
                        listy.add("block");

						//
						//if the 'name' or 'alias' is the same as "object"/"opaque"/"string"/"block".
						//
                        if(
                        	(listy.contains(complexAliasTemp) || listy.contains(complexNameTemp))
                          )
                        {
                        	if(
                        		((complexAliasTemp.equals("object") && !complexBaseTemp.equals(""))
                        		||
                        		(complexAliasTemp.equals("opaque") && !complexBaseTemp.equals(""))
                        		||
                        		(complexAliasTemp.equals("string") && !complexBaseTemp.equals(""))
                        		||
                        		(complexAliasTemp.equals("block") && !complexBaseTemp.equals("string")))

                        		||
                        		((complexAliasTemp.equals("object")) && !complexNameTemp.equals("")
                        		||
                        		(complexAliasTemp.equals("opaque")) && !complexNameTemp.equals("")
                        		||
                        		(complexAliasTemp.equals("string")) && !complexNameTemp.equals("")
                        		||
                        		(complexAliasTemp.equals("block")) && !complexNameTemp.equals(""))

                        		||

                        		(complexNameTemp.equals("object")
                        		||
                        		complexNameTemp.equals("opaque")
                        		||
                        		complexNameTemp.equals("string")
                        		||
                        		complexNameTemp.equals("block"))

                        		||

                        		( (child.getChildCount()==1) && (child.getElementsByTagName("describe").size()==0) )

                        		||

                        		(child.getChildCount() > 1)
                        	  )
                        	{
	                        	String err_msg = "Error in \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".\n"
	                        				   + "Invalid type \"" + complexAliasTemp + "\".\n"
	                        				   + "Cannot redefine the 4 standard <complex> types:\n"
	                        				   + "object, opaque, string, or block.\n";

	                        	System.err.println( "\n" + err_msg + "\n" );

	                        	throw ( new IOException(err_msg) );
							}//if.
                        }//if




                        //
                        //
                        //check 2:	the key for the complex type is unique.
                        //
                        //
                        //
                        String key = "";

                        //
                        //use the 'name' attribute as the key if present.
                        //otherwise use the 'alias' attribute.
                        //
                        if( !complexNameTemp.equals("") )
                        {
                        	//
                        	//use the 'name'.
                        	//
                        	key = complexNameTemp;

                        }else if( !complexAliasTemp.equals("") )
                        {
                        	//
                        	//use the 'alias'.
                        	//
                        	key = complexAliasTemp;

                        }else
                        {
                        	//
                        	//no 'name' or 'alias' attributes.
                        	//
                        	String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                        				+ "contains a <complex> element that has no 'alias' or 'name' attribute.";

                        	System.err.println( "\n" + reason + "\n" );

                        	throw (new IOException(reason) );
                        }//if/else


                        if( complexTypes.containsKey(key) )
                        {
                        	//
                        	//not unique so throw an exception.
                        	//
                        	String err_msg = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                        					+ "contains <complex> mark-up with a non-unique\n"
                        					+ "'name' or 'alias' attribute: \"" + key + "\".";

                        	System.err.println( "\n" + err_msg + "\n" );

                        	throw ( new IOException(err_msg) );
                        }//if
			/////////////////////////////////


                        //
                        //create the 'Complex' object.
                        //
                        Complex newComplex = new Complex( child );

						//
						//add to list.
						//
						complexTypes.put( key, newComplex );

						//
						//don't put the 4 standard type in the 'objectComplexTypes' table.
						//
						ArrayList ignoreThese = new ArrayList();
						ignoreThese.add("object");
						ignoreThese.add("string");
						ignoreThese.add("opaque");
						ignoreThese.add("block");


						//
						//if the base type is 'object' add to the 'objectComplexTypes' table.
						//
						if(newComplex.getBase().equals("object") && !ignoreThese.contains(key))
						{
							//
							//yes. add to list.
							//
							if(!objectComplexTypes.containsKey(key))
							{
								objectComplexTypes.put(key,newComplex);
							}//if.

						}//if.

                    }

                    else if(
                    		qStr.equals("invoke")
                    		||
                    		qStr.equals("message")
                    	   )
                    {
                    	//
                        //known element type. ignore.
                        //
                    }
                    else
                    {
                    	//
                    	//unknown element type. throw an exception.
                    	//
                    	String rsn = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                    			   + "contains an element of unknown type \"" + qStr + "\".";

                    	System.err.println( "\n" + rsn + "\n" );

                    	throw ( new IOException(rsn) );

					}//if/else

                }//for

            }else //application root SDOM Element has zero children.
            {
                //
                //the old "application.dtd" allows empty application content.
                //
            }//if/else


            //
	        //check if the wrapper needs to be recompiled to handle any new API calls.
	        //
	        checkForNewAPIs();

	        //
	        //check any compex type definitions.
	        //
	        boolean cmplx_ok = checkComplexTypes();
	        if( !(cmplx_ok) ) //if complex types are not ok.
	        {
	        	String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
            				+ "contains <complex> mark-up that is not valid.\n"
            				+ "Check that all <field> types are valid and\n"
            				+ "there are no circular references.";

            	System.err.println( "\n" + reason + "\n" );

            	throw (new IOException(reason) );
	        }//if

        }
        catch(ApplicationCRCException aExe)
        {
			//
			//temp.
			//
			System.err.println("\n\ncom.scapatech.utils.Application.loadApplication() error.\n"
							  + "Stack trace of exception is shown below:\n"
							  +"**************************************");
			aExe.printStackTrace();
			System.err.println("**************************************\n\n");
			//
			//temp.
			//

			//
			//forward.
			//
			throw (aExe);

        }
        catch(IOException ioExe)
        {
			//
			//temp.
			//
			System.err.println("\n\ncom.scapatech.utils.Application.loadApplication() error.\n"
							  + "Stack trace of exception is shown below:\n"
							  +"**************************************");
			ioExe.printStackTrace();
			System.err.println("**************************************\n\n");
			//
			//temp.
			//

			//
			//forward.
			//
        	throw (ioExe);
        }
        catch(Throwable thr) //map any other excpetion to an "IOException".
        {
			//
			//temp.
			//
			System.err.println("\n\ncom.scapatech.utils.Application.loadApplication() error.\n"
							  + "Stack trace of exception is shown below:\n"
							  +"**************************************");
			thr.printStackTrace();
			System.err.println("**************************************\n\n");
			//
			//temp.
			//

			//
			//forward as an "IOException".
			//
            throw ( new IOException( thr.getMessage()  ) );
        }//try/catch

    }//end 'loadApplication' function.


	public void override(Application extensionApplication)
	{
		try
		{
			// The extensionApplication's application.xml, and application.cfg files may contain overriding default parameter values for particular invokers.
			
			ArrayList extensionInvokers = extensionApplication.getInvokers();
			NodeList extensionConfigurationSettings = null;
		
			String extensionConfigurationFilePath = Utilities.stdPath("applications") + File.separator + extensionApplication.getApplicationName() + File.separator + "application.cfg";
		
			if (new File(extensionConfigurationFilePath).exists())
			{
				Document doc = new DocumentHelper().fetchDocumentFromXMLContainer(extensionConfigurationFilePath, false);
			
				if (doc != null && doc.getDocumentElement().getTagName().equals("cfg"))
				{
					NodeList extensionConfigurationInvokers = doc.getElementsByTagName("invokers");
					
					if (extensionConfigurationInvokers.getLength() > 0)
						extensionConfigurationSettings = ((Element)extensionConfigurationInvokers.item(0)).getElementsByTagName("setting");
				}
			}
		
			for (int i=0; i<getInvokers().size(); i++)
			{
				Invoker invoker = ((Invoker)getInvokers().get(i)).clone();
				
				for (int sii=0; sii<invoker.getSubInvokers().size(); sii++)
				{
					SubInvoker subInvoker = (SubInvoker)invoker.getSubInvokers().get(sii);
					
					if (extensionInvokers != null)
					{
						boolean found = false;
						
						for (int j=0; j<extensionInvokers.size() && !found; j++)
						{
							Invoker extensionInvoker = (Invoker)extensionInvokers.get(j);
							
							if (extensionInvoker.getSubInvokers().size() == 1)
							{
								SubInvoker extensionSubInvoker = (SubInvoker)extensionInvoker.getSubInvokers().get(0);
								
								if (extensionSubInvoker.getInvokeClass().equals(subInvoker.getInvokeClass()))
								{
									subInvoker.setParameters(extensionSubInvoker.getParameters());
								}
							}
						}
					}
					
					if (extensionConfigurationSettings != null)
					{
						boolean found = false;
						
						for (int j=0; j<extensionConfigurationSettings.getLength() && !found; j++)
						{
							Element extensionCFGSetting = (Element)extensionConfigurationSettings.item(j);
							
							if (extensionCFGSetting.getAttribute("name").equals(subInvoker.getInvokeClass()))
							{
								ArrayList paramStrings = new ArrayList();
								
								//boolean enabled = Boolean.valueOf(presentationSetting.getAttribute("enabled")).booleanValue();
									
								NodeList parLs = extensionCFGSetting.getElementsByTagName("parameter");
								for (int k=0; k<parLs.getLength(); k++)
								{
									Element parameter = (Element)parLs.item(k);
									if (Boolean.valueOf(parameter.getAttribute("enabled")).booleanValue())
										paramStrings.add(DocumentHelper.getFirstTextValue(parameter));
								}
								
								subInvoker.setParameters((String[])paramStrings.toArray(new String[paramStrings.size()]));
							}
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public SubInvoker getSubInvoker(String id, boolean isMediator)
	{
		SubInvoker subInvoker = null;
		ArrayList subInvokers = isMediator ? mediators : collators;
		
		for (int i=0; i<subInvokers.size() && subInvoker == null; i++)
			if (id.equals(((SubInvoker)subInvokers.get(i)).getId()))
				subInvoker = (SubInvoker)subInvokers.get(i);
		
		return subInvoker;
	}
	
    /**
     *	@param wd	The wrapper name.
     */
    public void setWrapperName( String wd )
    {
    	//
    	//null check.
    	//
    	if(wd != null)
    	{
    		wrapperName = wd;
    	}//if.

    }//end 'setWrapperName' function.


    /**
     *	@return rtn		The name of the wrapper.
     */
	public String getWrapperName()
	{
		String rtn = this.wrapperName;
		return (rtn);

	}//end 'getWrapperName' function.
	
	public String getParentConnector()
	{
		return parentConnector;
	}


	/**
	 *	@return rtn		String [] of all types base and complex.
	 */
	public String [] getTypes()
	{
		String [] types = new String[complexTypes.size() + baseTypes.size() + baseComplexTypes.size()];

		int i=0;

		for (i=0; i<baseTypes.size(); i++)
		{
			types[i] = (String)baseTypes.get(i);
		}

		for (int j=0; j<baseComplexTypes.size(); j++)
		{
			types[i++] = (String)baseComplexTypes.get(j);
		}

		Enumeration keys = complexTypes.keys();
		while (keys.hasMoreElements())
		{
			types[i++] = (keys.nextElement()).toString();

		}

		return types;
	}

	public ArrayList getInvokers()
	{
		return invokers;
	}

	public String getInvokerDescription(String invokerName)
	{
    	for (int i=0; i<invokers.size(); i++)
    	{
    		if (((Invoker)invokers.get(i)).getName().equals(invokerName))
    			return ((Invoker)invokers.get(i)).getDescription();
    	}

		return "Invoker Description Not Found";
	}
	
	public String [] getAllMediators()
	{
		ArrayList<String> mediators = new ArrayList<String>();
		
		for (int i=0; i<invokers.size(); i++)
		{
			ArrayList subInvokers = ((Invoker)invokers.get(i)).getSubInvokers();
			
			for (int j=0; j<subInvokers.size(); j++)
			{
				SubInvoker subInvoker = (SubInvoker)subInvokers.get(j);
				
				if (!mediators.contains(subInvoker.getInvokeClass()))
					mediators.add(subInvoker.getInvokeClass());
			}
		}
		
		return mediators.toArray(new String[mediators.size()]);
	}

	public ArrayList getInvokers2()
	{
		return invokers2;
	}
	
	public ArrayList getMediators()
	{
		return mediators;
	}
	
	public ArrayList getCollators()
	{
		return collators;
	}

	public String getInvoker2Description(String invoker2Name)
	{
    	for (int i=0; i<invokers2.size(); i++)
    	{
    		if (((Invoker2)invokers2.get(i)).getName().equals(invoker2Name))
    			return ((Invoker2)invokers2.get(i)).getDescription();
    	}

		return "Invoker Description Not Found";
	}
	
	public Category getRootCategory()
	{
		return rootCategory;
	}

	public ArrayList getProcedureNames()
	{
		ArrayList names = new ArrayList();

		Enumeration enumeration = procedures.elements();

		while (enumeration.hasMoreElements())
		{
			names.add(((Procedure)enumeration.nextElement()).getName());
		}

		return names;
	}

	public String getProcedureSignature(String procedureName, boolean showC)
	{
		return ((Procedure)procedures.get(procedureName)).getSignature(showC);
	}

	public String [] getProcedureSignatureBits(String procedureName)
	{
		return ((Procedure)procedures.get(procedureName)).getSignatureBits();
	}
	
	public String getProcedureDescription(String procedureName)
	{
		return ((Procedure)procedures.get(procedureName)).getDescription();
	}

	public String getProcedureDeprecated(String procedureName)
	{
		return ((Procedure)procedures.get(procedureName)).getDeprecated();
	}

	public boolean isProcedureNoop(String procedureName)
	{
		return ((Procedure)procedures.get(procedureName)).isNoop();
	}

	public String getProcedureHtml(String procedureName, boolean showC, boolean fullHtml)
	{
		return ((Procedure)procedures.get(procedureName)).getHtml(showC, fullHtml);
	}
	
	public String [] getProcedureDescribes(String procedureName)
	{
		ArrayList<String> describes = ((Procedure)procedures.get(procedureName)).getDescribes();
		return describes == null ? new String[0] : describes.toArray(new String[describes.size()]);
	}
	
	public String [] getProcedureArgDescribes(String procedureName, int argIndex)
	{
		ArrayList<String> describes = ((Procedure)procedures.get(procedureName)).getArgDescribes(argIndex);
		return describes == null ? new String[0] : describes.toArray(new String[describes.size()]);
	}
	
	public String getProcedureDescribesHtml(String procedureName, int startIndex)
	{
		return ((Procedure)procedures.get(procedureName)).getDescribesHtml(startIndex);
	}

	public String getProcedureDeprecationHtml(String procedureName, String deprecated, boolean noop)
	{
		return ((Procedure)procedures.get(procedureName)).getDeprecationHtml(deprecated, noop);
	}

	public String getProcedureArgsHtml(String procedureName, boolean showC)
	{
		return ((Procedure)procedures.get(procedureName)).getArgsHtml(showC);
	}

	public String getProcedureReturnHtml(String procedureName)
	{
		return ((Procedure)procedures.get(procedureName)).getReturnHtml();
	}

	/**
     *	@return rtn		The value of the autoresonate attribute.
     */
	public boolean getAutoresonate()
	{
		boolean rtn = this.autorez;
		return (rtn);
	}//end 'getAutoresonate' function.


    /**
     *	This function will return the "<procedure>" element for the named procedure.
     *	If the procedure cannot be found 'null' will be returned.
     *
     *	@param procName		The procedure name.
     *	@return rtn			The "<procedure>" element.
     */
	public com.scapatech.sdom.Element getProcedureElement(String procName)
	{
		com.scapatech.sdom.Element rtn = null;

		//null check.
		if(procName==null)
		{
			rtn = null;
			return (rtn);
		}//if.

		//empty string check.
		if(procName.equals(""))
		{
			rtn = null;
			return (rtn);
		}//if.

		//
		//'procedures' contains all the "Procedure" objects.
		//
		Procedure procObj = (Procedure)procedures.get(procName);

		if(procObj==null)
		{
			rtn = null;
			return (rtn);
		}//if.


		//
		//get the "com.scapatech.sdom.Element" from the "Procedure" object.
		//
		rtn = procObj.getElement();
		return (rtn);

	}//end 'getProcedureElement' function.


    /**
     *	If the applictaion.xml contains any new APIs the wrapper
	 *	for this application will need to be recompiled.
	 *
	 *	@exception IOException		error.
     */
    private void checkForNewAPIs()throws IOException
    {
    	if( newAPITable.size() >0 )
    	{
    		String reason = "New API discovered in\n"
    			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
    			+ "contains mark-up describing an API found by its capture tool at runtime\n"
    			+ "Please recompile its wrapper and update the application.xml to\n"
    			+ "handle the new API.";

    		System.err.println( "\n" + reason + "\n" );

    		throw ( new IOException(reason) );
    	}//if

    }//end 'checkForNewAPIS' function.


    /**
     *	This function checks that the given procedure name exists in the application.xml.
     *
     *	@param prcName		The name of the procedure to check.
     *	@return rtn 		boolean indicating if it is in the application.xml.
     */
     public boolean containsProcedure(String prcName)
     {
     	boolean rtn = false;

     	//
     	//null check.
     	//
     	if( prcName == null )
     	{
     		rtn = false;
     		return (rtn);
     	}//if

     	//
     	//empty string check.
     	//
     	if( prcName.equals("") )
     	{
     		rtn = false;
     		return (rtn);
     	}//if

     	//
     	//check the 'procedures' table.
     	//
     	if( procedures.containsKey(prcName) )
     	{
     		//
     		//yes. valid procedure.
     		//
     		rtn = true;
     		return (rtn);
     	}//if
     	else
     	{
	     	//
	     	//no. invalid procedure
	     	//
	     	rtn = false;
	     	return (rtn);
	     }//if/else

     }//end 'containsProcedure' function.


     /**
      *	This function will determine if the given complex type has
      *	an 'object' base type.
      *
      *	@param cmplxType	The complex type to check.
      *	@return rtn			Is the base type 'opaque'.
      */
	public boolean isObjectComplexType(String cmplxType)
	{
		boolean rtn = false;

		//
		//null check.
		//
		if( cmplxType==null )
		{
			rtn = false;
			return (rtn);
		}//if

		if( cmplxType.equals("string")
			||
			cmplxType.equals("object")
			||
			cmplxType.equals("opaque")
			||
			cmplxType.equals("block")
			 )
		{
			//
			//the built-in complex types should be ignored
			//(they shouldn't be in the list anyway).
			//
			rtn = false;

			return (rtn);
		}//if


		if(objectComplexTypes.containsKey(cmplxType))
		{
			//
			//complex type has an 'object' base type.
			//
			rtn = true;
			return (rtn);
		}//if.

		rtn = false;
		return (rtn);

	}//end 'isObjectComplexType' function.


    /**
     * Reference a named procedure (api call). All referenced procedures form part of the environment
     * section of the compiled task.
     *
     * @param procedureName		The procedure name.
     * @return 					Whether this procedure is a foreground procedure or not
     */
    public boolean referProcedure(String procedureName)
    {
        //increment the number of times any procedure has been referred
        refer();
        Procedure p = (Procedure)(procedures.get(procedureName));
        //increment the number of times this procedure has been referred
        p.refer();
        //return whether this procedure is a foreground procedure
        return p.foreground;
    }

    /**
     * Increment the <code>referCount</code> variable
     */
    public void refer()
    {
        referCount++;
    }

    public String getShortName() {
		if ( !wrapperName.equals( "" ) )
		{
			return wrapperName;
		}
		else
		{
			//
			// Get the shortened connector name.
			// e.g. shortened connector name for 'com.scapatech.hyperion.essbase' is simply 'essbase'.
			// The shortened connector name must match the name of the wrapper dll
			//
			if (name.lastIndexOf(".") != -1)
			{
				return name.substring(name.lastIndexOf(".") + 1);
			}
		}
		return name;
    }

    /**
     * Each modality has an environment section which is included in the compiled program used to
     * configure the runtime engine. This environment section is provided here. It consists of a
     * .component line which names the application connector and describes where to find its runtime
     * component, and a collection of .procedure lines; one for each procedure (api call) referenced
     * in the underlying .task file of the modality, each of which names the procedure and provides its
     * ordinal number.
     *
     *	@return (buffer.toString())		The environment string.
     */
    public String getEnvironment()
    {
        StringBuffer buffer = new StringBuffer();

        //
        // If the wrapperName is not an empty string, then this value should be the one used
        //
		if ( referCount > 0 )
        {
	        String shortName = getShortName();

	        buffer.append(LINE_TERM + ".component" + " " + name + " " + "\"applications/" + name + "/" + shortName + "\"");

			if (autorez) {
				//SPECIAL THIN CLIENT CALL
				buffer.append(LINE_TERM + ".procedure "+getShortName().toLowerCase()+"SPECIALBLOCK "+name+" 10101");
			}

	        for (Enumeration e = procedures.elements(); e.hasMoreElements();)
	        {
	            Procedure procedure = (Procedure)(e.nextElement());

	            buffer.append(procedure.compile());
	        }
        }

        return buffer.toString();
    }


    /**
    *   @return rtn     The "baseVersion" attribute for this application.
    */
    public String getBaseVersion()
    {
        String rtn = baseVersion;
        return (rtn);
    }//end 'getBaseVersion' function.


    /**
    *   @return rtn     The "converterName" attribute of this application.
    */
    public String getConverterName()
    {
        String rtn = converterName;
        return (rtn);
    }//end 'getConverterName' function.


    /**
    *   @return rtn     The "connectorVersion" for this attribute.
    */
    public String getConnectorVersion()
    {
        String rtn = connectorVersion;
        return (rtn);
    }//end 'getConnectorVersion' function.


    /**
     * @return the description of the application connector obtained from the contents of the 'describe'
     * element within the application.xml
     */
    public String getDescription()
    {
        return description;
    }



    /**
     * Should be the path name (relative to the Scapa installation directory) of a .gif file containing
     * the icon image for the application.
     *
     * @return 	The value of the 'image' attribute of the 'application' element within the application.xml.
     */
    public String getImage()
    {
        return image;
    }


    /**
     * Gets the type of an argument.
     *
     * @param procedureName 	The name of the procedure (api call) to which the argument belongs
     * @param argumentIndex 	The index of the argument within the set of arguments belonging to the procedure
     * @return 					A string describing the type of the argument, i.e. the value of the 'type' attribute from the
     * 							matching 'argument' element from the application.xml ("byte", "short", "int", "long", "float",
     * 							"double", "string", "opaque", or "context")
     */
    public String getArgumentType(String procedureName, int argumentIndex)
    {
        Procedure procedure = (Procedure)(procedures.get(procedureName));

        String type = "";

        Argument argument = procedure.getArgument(argumentIndex);
		if( argument != null )//null check,
		{
			type = argument.getType();
		}//if

        return (type);
    }


    /**
     * Gets the context of an argument.
     *
     * @param procedureName 	The name of the procedure (api call) to which the argument belongs
     * @param argumentIndex 	The index of the argument within the set of arguments belonging to the procedure
     * @return 					A string describing the context of the argument, i.e. the value of the 'context' attribute from the
     * 							matching 'argument' element from the application.xml
     */
    //
	//
	//<context> not to be used in TaskLanguage2.0.
	//
	//
    /*
    public String getArgumentContext(String procedureName, int argumentIndex)
    {
        Procedure procedure = (Procedure)(procedures.get(procedureName));
        Argument argument = procedure.getArgument(argumentIndex);
        String context = argument.getContext();

        return context;

    }//end 'getArgumentContext' function.
	*/


    /**
     * Gets the intent of an argument.
     *
     * @param procedureName 	The name of the procedure (api call) to which the argument belongs
     * @param argumentIndex 	The index of the argument within the set of arguments belonging to the procedure
     * @return 					A string describing the intent of the argument, i.e. the value of the 'intent' attribute from the
     * 							matching 'argument' element from the application.xml ("in", "out", or "inout")
     */
    public String getArgumentIntent(String procedureName, int argumentIndex)
    {
        Procedure procedure = (Procedure)(procedures.get(procedureName));
        Argument argument = procedure.getArgument(argumentIndex);
        String intent = argument.getIntent();

        return intent;
    }


	/**
	 * Gets the intent of an argument.
	 *
	 * @param procedureName 	The name of the procedure (api call) to which the argument belongs
	 * @param argumentIndex 	The index of the argument within the set of arguments belonging to the procedure
	 * @return 					A string describing the intent of the argument, i.e. the value of the 'intent' attribute from the
	 * 							matching 'argument' element from the application.xml ("in", "out", or "inout")
	 */
	public String getArgumentDescription(String procedureName, int argumentIndex)
	{
		Procedure procedure = (Procedure)(procedures.get(procedureName));
		Argument argument = procedure.getArgument(argumentIndex);
		String description = argument.getDescription();

		return description;
	}

	public String [][] getCallData(String procedureName)
	{
		return ((Procedure)(procedures.get(procedureName))).getCallData();
	}

    /**
     * Gets the type of a named context.
     *
     * @param contextName		The name of the context.
     * @return type				A string describing the type of the context, i.e. the value of the 'type' attribute from the
     * 							matching 'context' element from the application.xml ("byte", "short", "int", "long", "float",
     * 							"double", "string", or "opaque")
     */
    //
	//
	//<context> not to be used in TaskLanguage2.0.
	//
	//
    /*
    public String getContextType(String contextName)
    {
    	if( contextName == null )
    	{
    		return ("");
    	}//if

		if( contextName.equals("") )
		{
			return ("");
		}//if

       	Object tc = contexts.get(contextName);

       	if( tc == null ) //null check.
       	{
       		return ("");
       	}//if

        Context context = (Context)tc;

	    String type = context.getType();

        return type;

    }// end 'getContextType' function
    */

    /**
    *   This function will fetch the {@link com.scapatech.sdom.XMLDoc} for the
    *   "application.xml" file specified.
    *
    *   @param name                     The fully qualified name of the "application.xml" file.
    *   @return xmlDoc                  The com.scapatech.sdom.XMLDoc for the "application.xml".
    *   @exception CompileException     thrown if something goes wrong.
    */
    public static com.scapatech.sdom.XMLDoc fetchScapaAppDocument(String name) throws IOException
    {
        try
        {
            //
            //need to parse the "application.xml" and return the
            //com.scapatech.sdom.XMLDoc instance.
            //

            //
            //create the parser instance
            //
            com.scapatech.sdom.parser.SDOMParser sdomParser = new com.scapatech.sdom.parser.SDOMParser();

            //
            //parse the named "application.xml" (specify validate/no-validate)
            //
            com.scapatech.sdom.XMLDoc xmlDoc = sdomParser.parseAppXml( name, true);

            //
            //return "xmlDoc"
            //
            return (xmlDoc);

        }catch(Throwable sdomExe)
        {
            String reason = "\nThe \"" + name + "\"\n"
            			+ "is not in a valid format.";

			System.err.println("\n" + reason + "\n");

			sdomExe.printStackTrace();

            //
            //throw a IOException
            //
            throw ( new IOException(reason) );
        }//try/catch

    }//end 'fetchScapaAppDocument' function


	/**
	 *	This function will check for any circular references in complex type mark-up.
	 *	It will also check that <field>	types are valid.
	 *
	 *	@return rtn		complex types ok? true/false.
	 */
	private boolean checkComplexTypes()
	{
		boolean rtn = false;

		//
		//if there are zero complex types, just return.
		//
		if( complexTypes.size()== 0 )
		{
			//
			//ok.
			//
			rtn = true;
			return (true);
		}//if


		Iterator itchy = (Iterator)complexTypes.keys();

		boolean okay = false;


		//
		//iterate across all the complex types.
		//
		while( itchy.hasNext() )
		{
			Object key = itchy.next();
			Complex cmplx = (Complex)complexTypes.get( key );

			//
			//each complex type will get a fresh 'List'.
			//
			List bannedList = new ArrayList();

			okay = checkComplex( cmplx, bannedList );
			if( !okay ) // if not okay.
			{
				//
				//return false.
				//

				rtn = false;
				return (rtn);
			}//if

		}//while



		//
		//all complex types are OK.
		//

		rtn = true;

		return (rtn);

	}//end 'checkComplexTypes' function.


    /**
     *	This function is called initially by 'checkComplexTypes()' and then possibly again
     *	by 'checkField()' if any <field> complex types are found.
     *
     *	@param cmplx		The complex type object that is being checked.
     *	@param bannedList	List of types that are not allowed to be created more than once.
     *	@return rtn			complex types ok? true/false.
     */
    private boolean checkComplex(Complex cmplx, List bannedList)
    {
    	boolean rtn = true;


    	Hashtable flds = cmplx.getComplexFields();

		//
		//if there are no fields in this complex type, return true.
		//
		if( flds.size() == 0 )
		{
			//
			//ok.
			//
			rtn = true;
			return (rtn);
		}//if

		//
		//add the name for this complex type.
		//
		String alName = cmplx.getComplexName();
		if( alName.equals("") )
		{
			//
			//if 'name' is "" use 'alias'.
			//
			alName = cmplx.getComplexAlias();

		}//if



		//
		//check against the 'bannedList'.
		//
		if(bannedList.contains(alName) )
		{
			String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
            				+ "contains <complex> mark-up that is not valid.\n"
            				+ "A circular reference has been detected while checking\n"
            				+ "type \"" + alName + "\"";

			System.err.println("\n" + reason + "\n");

			//
			//return false.
			//
			rtn = false;
			return (rtn);
		}
		else
		{
			//
			//add the name for this complex type to the 'bannedList'.
			//
			bannedList.add( alName );
		}//if




		boolean ok = false;

		//
		//iterate across all the fields of the complex type.
		//
		Iterator fldItchy = (Iterator)flds.keys();

		while( fldItchy.hasNext() )
		{
			Object innerKey = fldItchy.next();
			Field fld = (Field)flds.get( innerKey );

			ok = checkField( fld, bannedList );

			if( !ok ) // if not ok.
			{
				//
				//return false;
				//
				rtn = false;
				return (rtn);
			}//if

		}//while



		//
		//now remove the name of this complex type from the 'bannedList'.
		//
		bannedList.remove( bannedList.indexOf( alName ) );


		//
		//complex type is OK.
		//

		rtn = true;

		return (rtn);

    }//end 'checkComplex' function.


    /**
     *	This function is called by 'checkComplex()' and will check that the given
     *	<field> type is valid and will call 'checkComplex()' if the type is of a
     *	complex type.
     *
     *	@param field		The field object that is being checked.
     *	@param bannedList	List of types that are not allowed to be created more than once.
     *	@return rtn			field ok? true/false.
     */
	private boolean checkField(Field field, List bannedList)
	{
		boolean rtn = false;


		String fType = field.getFieldType();


		//
		//
		//
		//
		//there is no point in mapping "char" / "char16" / "boolean" / complex types with string base
		//here because they are valid data types and mapping is not needed.
		//
		//
		//
		//


		//
		//check that the 'Field' 'type' is valid.
		//
		if( !(isValidDataType(fType)) )
		{
			String rsn = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
            			+ "contains <complex> mark-up that is not valid.\n"
            			+ "<field> type \"" + fType + "\" is not valid.";

			System.err.println( "\n" + rsn + "\n");

			//
			//invalid field 'type'.
			//return false.
			//
			rtn = false;
			return (rtn);

		}//if

		//
		//only checking for complex type fields.
		//
		if( this.isNewComplexType(fType) ) //if field type is complex.
		{
			//
			//get the 'Complex'
			//
			Complex fCmplx = (Complex)complexTypes.get(fType);

			//
			//check the inner complex type.
			//
			boolean inner_cmplx_ok = checkComplex( fCmplx, bannedList );

			if( !(inner_cmplx_ok) )
			{
				//
				//return false.
				//
				rtn = false;
				return (rtn);
			}//if

		}//if


		//
		//field type is ok.
		//

		rtn = true;

		return (rtn);

	}//end 'checkField' function.


    /*
    *	This function will check (must be present) that the '<data>'
    *	element attribute 'type' is the same as the one defined
    *	in this application.xml. 'false' will be returned if the the usecase
    *	contains no 'type' attribute for the '<data>' (might be because of
    *	variable argument list).
    *
    *	@param procName		The name of the procedure.
    *	@param index		The index of the argument to the named procedure.
    *	@param dataEle		The '<data>' SDOM Element.
    *	@return rtn			Match/no Match boolean.
    */
    public boolean checkDataElementTypeAttribute(String procName, int index, com.scapatech.sdom.Element dataEle)
    {
    	boolean rtn = false;


    	//
    	//null check.
    	//
    	if( procName == null
    		||
    		dataEle == null
    	  )
    	{
    		rtn = false;
    		return (rtn);
    	}//if


    	//
    	//get the 'Procedure' object for the named procedure.
    	//
    	Procedure proc = (Procedure)procedures.get(procName);

    	//
    	//get the 'Argument' object using the given index number.
    	//
    	Argument argu = proc.getArgument(index);

    	//
    	//check if this argument is defined in the application.xml.
    	//
    	if( argu == null )
    	{
    		rtn = false;
    		return (rtn);
    	}//if

    	//
    	//get the type of the argument from the application.xml.
    	//
    	String appArgType = argu.getType();


    	//
    	//get the type from the '<data>' attribute 'type'.
    	//
    	String usecaseArgType = Application.getAttributeValue(dataEle,"type");

    	//
		//map type if it is complex and has a "string"/"opaque" base.
		//
		if( this.isNewComplexWithStringBase(appArgType) )
		{
			//
			//yes. change the type to "string".
			//
			appArgType = "string";
		}
		else if(this.isNewComplexWithOpaqueBase(appArgType))
		{
			//
			//yes. change the type to "opaque".
			//
			appArgType = "opaque";
		}//if/else.


		//
		//map type if it is complex and has a "string"/"opaque" base.
		//
		if( this.isNewComplexWithStringBase(usecaseArgType) )
		{
			//
			//yes. change the type to "string".
			//
			usecaseArgType = "string";
		}
		else if(this.isNewComplexWithOpaqueBase(usecaseArgType))
		{
			//
			//yes. change the type to "opaque".
			//
			usecaseArgType = "opaque";
		}//if/else.


    	//
    	//if the type is 'context' get the name of the context
    	//from the "<data>" element attribute 'context'.
    	//this should be checked against the context in the application.xml.
    	//
    	//
		//
		//<context> not to be used in TaskLanguage2.0.
		//
		//
    	/*
    	if(usecaseArgType.equals("context"))
    	{
    		usecaseArgType = Application.getAttributeValue(dataEle,"context");
    		appArgType = getArgumentContext(procName,index);
    	}//if
    	*/

    	//
    	//compare the types from the usecase and the application.xml.
    	//
    	if( usecaseArgType.equals(appArgType) )
    	{
    		rtn = true;
    		return (rtn);
    	}
    	else
    	{
    		rtn = false;
    		return (rtn);
    	}//if/else

    }//end 'checkDataElementTypeAtribute' function.


    /*
    *	This function will check (if present as it is optional) that the '<data>'
    *	element attribute 'name' is the same as the one defined
    *	in this application.xml. 'false' will be returned if the the usecase
    *	contains no 'name' attribute for the '<data>' (might be because of
    *	variable argument list).
    *
    *	@param procName		The name of the procedure.
    *	@param index		The index of the argument to the named procedure.
    *	@param dataEle		The '<data>' SDOM Element.
    *	@return rtn			Match/no Match boolean.
    */
    public boolean checkDataElementNameAttribute(String procName, int index, com.scapatech.sdom.Element dataEle)
    {
    	boolean rtn = false;

    	//
    	//null check.
    	//
    	if( procName == null
    		||
    		dataEle == null
    	  )
    	{
    		rtn = false;
    		return (rtn);
    	}//if


    	//
    	//get the 'Procedure' object for the named procedure.
    	//
    	Procedure proc = (Procedure)procedures.get(procName);

    	//
    	//get the 'Argument' object using the given index number.
    	//
    	Argument argu = proc.getArgument(index);

    	//
    	//check if this argument is defined in the application.xml.
    	//
    	if(argu == null)
    	{
    		rtn = false;
    		return (rtn);
    	}//if

    	//
    	//get the name of the argument from the application.xml.
    	//
    	String appArgName = argu.getName();

    	//
    	//get the name from the '<data>' attribute 'name'.
    	//
    	String usecaseArgName = Application.getAttributeValue(dataEle,"name");

    	//
    	//compare the names from the usecase and the application.xml.
    	//
    	if( usecaseArgName.equals(appArgName) )
    	{
    		rtn = true;
    		return (rtn);
    	}
    	else
    	{
    		rtn = false;
    		return (rtn);
    	}//if/else

    }//end 'checkDataElementNameAtribute' function.


    /**
     *	This function will return the number of required arguments for
     *	the named procedure. It will return '0' if the 'procedureName'
     *	does not exist.
     *
     *	@param procedureName	The name of the procedure.
     *	@return rtn				The number of required arguments.
     */
    public int getNumberOfRequiredArguments(String procedureName)
    {
    	int rtn = 0;

    	//
     	//null check.
     	//
     	if( procedureName == null )
     	{
     		rtn = 0;
     		return (rtn);
     	}//if

    	//
    	//check that there is a 'procedureName' in this application.xml.
    	//
    	Object test = procedures.get(procedureName);
    	if(test == null)
    	{
    		//
    		//nope. return '0'.
    		//
    		rtn = 0;
    		return(rtn);
    	}//if

    	Procedure proc = (Procedure)test;
    	rtn = proc.getNumberOfArguments();

    	return (rtn);

    }// end 'getNumberOfRequiredArguments' function.


    /**
     *	Check if the named procedure has a variable argument length.
     *	This will return 'false' if the 'procedureName' does not exist.
     *
     *	@param procedureName	The name of the procedure.
     *	@return rtn				Is the 'argLength' variable or not.
     */
     public boolean isProcedureArgListVariable(String procedureName)
     {
     	boolean rtn = false;

     	//
     	//null check.
     	//
     	if( procedureName == null )
     	{
     		rtn = false;
     		return (rtn);
     	}//if

     	//
     	//check that the 'procedureName' is in this application.xml.
     	//
     	Object test = procedures.get(procedureName);
     	if(test == null)
     	{
     		//
     		//nope. return 'false'.
     		//
     		rtn = false;
     		return (rtn);
     	}//if

     	Procedure proc = (Procedure)test;
     	String argLen = proc.getArgLength();

     	//
     	//if "variable" return 'true'.
     	//
     	if( argLen.equals("variable") )
     	{
     		rtn = true;
     		return (rtn);
		}//if

		//
		//else return 'false'.
		//

		rtn = false;
		return (rtn);

     }//end 'isProcedureArgListVariable' function.


    /**
     *	@param type		The type to check.
     *	@return rtn		'true' if the 'type' is a custom complex with an "opaque" base.
     */
	public boolean isNewComplexWithOpaqueBase(String type)
	{
		boolean rtn = false;

		if(type==null)
		{
			rtn = false;
			return (rtn);
		}//if.

		if(type.equals(""))
		{
			rtn = false;
			return (rtn);
		}//if.


		//
		//is it a complex type?
		//
		if( this.isNewComplexType(type) )
		{
			//
			//yes.
			//
			//check if the base type is "opaque".
			//

			//
			//make sure the 'complexTypes' table is not empty (shouldn't be).
			//
			if( complexTypes.size() == 0 )
			{
				rtn = false;
				return (rtn);
			}//if

			//
			//get the "Complex" object for the 'type'.
			//
			Object bbb = complexTypes.get(type);

			if( bbb == null )
			{
				//
				//no "Complex" object for this 'type'.
				//
				rtn = false;
				return (rtn);

			}//if

			Complex cplx = (Complex)bbb;

			//
			//check the base type.
			//
			if( cplx.getBase().equals("opaque") )
			{
				//
				//"opaque" base type.
				//
				rtn = true;
				return (rtn);

			}else
			{
				//
				//NOT "opaque" base type.
				//
				rtn = false;
				return (rtn);

			}//if/else
		}
		else
		{
			//
			//no.
			//
			rtn = false;
			return (rtn);

		}//if/else.
	}//end 'isNewComplexWithOpaqueBase'.


    /**
     *	This function will check if the given type is a complex type and
     *	has a base type "string".
     *
     *	@param type		The type to check.
     *	@return rtn		true/false, is the base type "string".
     */
	public boolean isNewComplexWithStringBase(String type)
	{
		boolean rtn = false;

		//
		//null check.
		//
		if( type == null )
		{
			rtn = false;
			return (rtn);
		}//if

		//
		//empty string check.
		//
		if( type.equals("") )
		{
			rtn = false;
			return (rtn);
		}//if


		//
		//is it a complex type?
		//
		if( this.isNewComplexType(type) )
		{
			//
			//yes.
			//
			//check if the base type is "string".
			//

			//
			//make sure the 'complexTypes' table is not empty (shouldn't be).
			//
			if( complexTypes.size() == 0 )
			{
				rtn = false;
				return (rtn);
			}//if

			//
			//get the "Complex" object for the 'type'.
			//
			Object bbb = complexTypes.get(type);

			if( bbb == null )
			{
				//
				//no "Complex" object for this 'type'.
				//
				rtn = false;
				return (rtn);

			}//if

			Complex cplx = (Complex)bbb;

			//
			//check the base type.
			//
			if( cplx.getBase().equals("string") )
			{
				//
				//"string" base type.
				//
				rtn = true;
				return (rtn);

			}else
			{
				//
				//NOT "string" base type.
				//
				rtn = false;
				return (rtn);

			}//if/else

		}
		else
		{
			//
			//no.
			//
			rtn = false;
			return (rtn);

		}//if/else.


	}//end 'isNewComplexWithStringBase' function.


    /**
     *	This function will check if the given type is one of the new
     *	primitive type definitions contained in the application.xml.
     *	If it is the base type for the primitive will be returned otherwise
     *	an empty String will be returned.
     *
     *	@param type		The type to check.
     *	@return rtn		The base type of the new primitive type (if it is a new primitive type).
     */
	public String isNewPrimitiveType(String type)
	{
		String rtn = "";

		//
		//null check.
		//
		if( type==null )
		{
			rtn = "";
			return (rtn);
		}//if

		//
		//empty string check.
		//
		if( type.equals("") )
		{
			rtn = "";
			return (rtn);
		}//if

		//
		//check if the 'type' is contained in the 'primitives' table.
		//
		Object test = primitives.get(type);

		if( test == null )
		{
			//
			//NOT a new primitive type definition.
			//
			rtn = "";
			return (rtn);
		}//if


		//
		//get the 'alias' type.
		//
		Primitive prim = (Primitive)test;

		String aliasType = prim.getAlias();

		//
		//the 9 standard primitive types should be ignored.
		//
		if(
			aliasType.equals("int")
			||
			aliasType.equals("short")
			||
			aliasType.equals("long")
			||
			aliasType.equals("float")
			||
			aliasType.equals("double")
			||
			aliasType.equals("boolean")
			||
			aliasType.equals("char")
			||
			aliasType.equals("byte")
			||
			aliasType.equals("char16")
		)
		{
			//
			//not a new primitive type definition.
			//
			rtn = "";
			return (rtn);
		}//if

		//
		//return the base type.
		//
		rtn = prim.getBaseType();

		return (rtn);

	}//end 'isNewPrimitive' function.

	public boolean areTypesEquivalent(String type1, String type2)
	{
		if (type1 == null && type2 == null) return true;

		if (type1 == null || type2 == null) return false;

		if (type1.equals(type2)) return true;

		if (isNewComplexWithStringBase(type1) && isNewComplexWithStringBase(type2)) return true;

		if (type1.equals("string") && isNewComplexWithStringBase(type2)) return true;

		if (type2.equals("string") && isNewComplexWithStringBase(type1)) return true;

		if (isNewComplexWithOpaqueBase(type1) && isNewComplexWithOpaqueBase(type2)) return true;

		if (type1.equals("opaque") && isNewComplexWithOpaqueBase(type2)) return true;

		if (type2.equals("opaque") && isNewComplexWithOpaqueBase(type1)) return true;

		return false;
	}

	/**
	 *	This function will return the type of the given field name (of a complex type)
	 *	as it appears in the application.xml.
	 *
	 *	@param cmplxType	The complex type name.
	 *	@param fieldName	The name of the field.
	 *	@return rtn 		The field type.
	 */
	public String getTypeFromComplexFieldName(String cmplxType, String fieldName)
	{
		String rtn  = "";

		if(
			(cmplxType == null)
			||
			(fieldName == null)

		  )//null check.
	 	{
	 		rtn = "";
	 		return (rtn);
	 	}//if

	 	if(
	 		cmplxType.equals("")
	 		||
	 		fieldName.equals("")

	 	  )//empty string check.
	 	{
	 		rtn  = "";
	 		return (rtn);
	 	}//if



		Object test = complexTypes.get(cmplxType);

	 	if(test == null) //if there is no 'Complex' return "";
	 	{
	 		rtn = "";
	 		return (rtn);
	 	}//if

	 	Complex cmplx = (Complex)test;

	 	Hashtable tbl = cmplx.getComplexFields();

	 	if( (tbl.size() == 0) )
	 	{
	 		rtn = "";
	 		return (rtn);
	 	}//if

	 	Object fldTest = fldTest = tbl.get(fieldName);

		if(fldTest == null)
	 	{
	 		rtn = "";
	 		return (rtn);
	 	}//if


	 	Field fld = (Field)fldTest;
	 	String fldType = fld.getFieldType();

	 	rtn = fldType;

	 	return (rtn);

	}//end 'getTypeFromComplexFieldName' function.


	/**
	 *	This function will return a List of Strings containing all
	 *	the fields for a complex type serialization. If 'type'
	 *	is not valid or there are no fields, 'null' is returned.
	 *
	 *	@param type		The complex type name.
	 *	@return	rtn		The List of Strings reflecting all the fields.
	 */
	 public List getAllComplexFields(String type)
	 {
	 	if( type == null )//null check.
	 	{
	 		return (null);
	 	}//if

	 	if( type.equals("") )//empty string check.
	 	{
	 		return (null);
	 	}//if

	 	//
	 	//check 'type' is valid.
	 	//
	 	if( !isNewComplexType(type) )
	 	{
	 		return (null);
	 	}//if


	 	ArrayList rtn = new ArrayList();


	 	Complex cplx = (Complex)complexTypes.get(type);

	 	Hashtable tbl = cplx.getComplexFields();

	 	if( (tbl.size() == 0) )
	 	{
	 		return (null);
	 	}//if

	 	Iterator itchy = (Iterator)tbl.keys();

	 	while( itchy.hasNext() )
	 	{
	 		Object key = itchy.next();
	 		Field fi = (Field)tbl.get(key);

			//
			//add required field name to list.
			//
			rtn.add( fi.getFieldName() );

	 	}//while


	 	return (rtn);

	 }//end 'getAllComplexFields' function.


	/**
	 *	This function will return a List of Strings containing the
	 *	required fields for a complex type serialization. If 'type'
	 *	is not valid or there are no required fields, 'null' is returned.
	 *
	 *	@param type		The complex type name.
	 *	@return	rtn		The List of Strings reflecting the required fields.
	 */
	 public List getRequiredComplexFields(String type)
	 {
	 	if( type == null )//null check.
	 	{
	 		return (null);
	 	}//if

	 	if( type.equals("") )//empty string check.
	 	{
	 		return (null);
	 	}//if

	 	//
	 	//check 'type' is valid.
	 	//
	 	if( !isNewComplexType(type) )
	 	{
	 		return (null);
	 	}//if


	 	ArrayList rtn = new ArrayList();


	 	Complex cplx = (Complex)complexTypes.get(type);

	 	Hashtable tbl = cplx.getComplexFields();

	 	if( (tbl.size() == 0) )
	 	{
	 		return (null);
	 	}//if

	 	Iterator itchy = (Iterator)tbl.keys();

	 	while( itchy.hasNext() )
	 	{
	 		Object key = itchy.next();
	 		Field fi = (Field)tbl.get(key);

	 		boolean req = fi.getFieldCompulsory();

	 		if(req)
	 		{
	 			//add required field name to list.
	 			rtn.add( fi.getFieldName() );
	 		}//if

	 	}//while


	 	return (rtn);

	 }//end 'getRequiredComplexFields' function.


	/**
	 *	This will return the 'base' of the named complex type or ""
	 *	if not found/error.
	 *
	 *	@param cmplxName	The name of the complex type.
	 *	@return rtn		 	The 'base' of the complex type.
	 */
	public String getComplexBaseType(String cmplxName)
	{
		String rtn = "";

		if(cmplxName==null)
		{
			rtn = "";
			return (rtn);
		}//if.

		if(cmplxName.equals(""))
		{
			rtn = "";
			return (rtn);
		}//if.


		Object test = complexTypes.get(cmplxName);

		if(test == null)
		{
			rtn = "";
			return (rtn);
		}//if.


		Complex cmplx = (Complex)test;

		rtn = cmplx.getBase();
		return (rtn);

	}//end 'getComplexBaseType' function.


    /**
     *	This function will check if the given type is one of the new
     *	complex type definitions contained in the application.xml.
     *	If it is the base type for the primitive will be returned otherwise
     *	an empty String will be returned.
     *
     *	@param type		The type to check.
     *	@return rtn		true/false.
     */
	public boolean isNewComplexType(String type)
	{
		boolean rtn = false;

		//
		//null check.
		//
		if( type==null )
		{
			rtn = false;
			return (rtn);
		}//if

		if( type.equals("string")
			||
			type.equals("object")
			||
			type.equals("opaque")
			||
			type.equals("block")
			 )
		{
			//
			//the built-in complex types should be ignored.
			//
			rtn = false;

			return (rtn);
		}//if

		//
		//check if the 'type' is contained in the 'complexTypes' table.
		//
		Object test = complexTypes.get(type);

		if( test == null )
		{
			//
			//NOT a new complex type definition.
			//
			rtn = false;
			return (rtn);
		}//if

		//
		//it is a complex type.
		//
		rtn = true;

		return (rtn);

	}//end 'isNewComplexType' function.


	/**
	 *	This function will validate the given data type.
	 *
	 *	@param dataType		The data type to check.
	 *	@return rtn			Type is valid, true/false.
	 */
	public boolean isValidDataType(String dataType)
	{
		boolean rtn = false;

		//
		//null check.
		//
		if( dataType == null )
		{
			rtn = false;
			return (rtn);
		}//if


		//
		//standard type check.
		//
		String[] standard = { "byte", "short", "int", "long",
							"float", "double", "boolean", "char", "char16",
							"string", "object", "opaque", "block"};
		for(int a=0; a<standard.length; ++a)
		{
			if( dataType.equals(standard[a]) )
			{
				//
				//MATCH.
				//
				rtn = true;
				return (rtn);
			}//if
		}//for

		//
		//custom primitive type check.
		//
		if( primitives.containsKey(dataType) )
		{
			rtn = true;
			return (rtn);
		}//if

		//
		//custom complex type check.
		//
		if( complexTypes.containsKey(dataType) )
		{
			rtn = true;
			return (rtn);
		}//if


		//
		//invalid data type.
		//
		rtn = false;

		return (rtn);

	}//end 'isValidDataType' function.


    /**
    *   This function will fetch the value of the named attribute from the given
    *   {@link com.scapatech.sdom.Element}. If the attribute <code>attName</code>
    *   does not exist in <code>ele</code>, an empty String is returned.
    *
    *   @param ele      The element.
    *   @param attName  The name of the attribute.
    *   @return rtn     The attribute value as a String (may be "" if error).
    *   	            The value of associated with this attribute, empty string if there is no attribute
    */
    public static String getAttributeValue(com.scapatech.sdom.Element ele, String attName)
    {
    	String rtn = "";

     	//
     	//null check.
     	//
    	if( (ele==null) || (attName==null) )
    	{
    		rtn = "";
    		return (rtn);
    	}//if

    	//
    	//empty string check.
    	//
    	if( attName.equals("") )
    	{
    		rtn = "";
    		return (rtn);
    	}//if


       	//
       	//zero attributes check.
       	//
        List attributes = ele.getAttributes();
        if ( attributes == null )
        {
        	rtn = "";
            return (rtn);
        }//if


        for ( int i=0; i<attributes.size(); i++ )
        {
            com.scapatech.sdom.Attribute attr = (com.scapatech.sdom.Attribute) attributes.get( i );

            if ( attr.getQName().getLocalName().equals( attName ) )
            {
            	rtn = attr.getValue();
                return (rtn);
            }//if
        }//for

        rtn = "";

        return (rtn);

    } //end 'getAttributeValue' function


    /**
    *   This function will remove the start and end " from the given string.
    *   This is required because when using the old W3C DOM model to get the value
    *   of a node like <sample>"value1"<sample> one would get the child node of the
    *   "sampled" element (which would be a text node) then do a "getNodeValue()" which
    *   would return value1 WITHOUT the "s.
    *
    *   Using SDOM this would be done by doing a "getElmtVal().getValueString()" on the
    *   "sampled" element. This returns "value1" WITH the "s.
    *
    *   Therefore this function strips these out of the given string.
    *
    *   If the argument passed in is null or empty, an empty string is returned.
    *   If the argument passed in has no start/end quotes, the original string
    *   is returned.
    *
    *   @param quotedString     The string to remove the start and end quotes from.
    *   @return rtn             The string without the start and end quotes.
    */
/*
    public static String removeQuotes(String quotedString)
    {
        if( quotedString == null )//null check.
        {
            return ("");
        }//if

        if( quotedString.equals("") )//if an empty string.
        {
            return ("");
        }//if

        char startQ = quotedString.charAt(0);
        char endQ = quotedString.charAt( quotedString.length()-1 );

        //
        //check that start and end quotes are in argument string.
        //
        if(
            (startQ != '"')
         ||
            (endQ != '"')
          )
        {
            return (quotedString);
        }//if

        //
        //remove the quotes
        //
        int start = 1;
        int end = quotedString.length() - 1;

        String rtn = quotedString.substring( start, end );

        return (rtn);

    }//end 'removeQuotes' function
*/

    public static boolean excludeFromC(String procedureName)
    {
    	return pureScapaPAPI.contains(procedureName);
    }
    
    /**
     * An inner class which stores (and provides a java interface to) a 'procedure'
     * element within the application.xml file.
     */
    class Procedure
    {
        // Each procedure knows the name of its containing application
        String applicationName;

        // The procedure name (value of the 'name' attribute from the 'procedure' element)
        String name;
        
        ArrayList<String> describes = new ArrayList<String>();

        // The method number (value of the 'method' attribute from the 'procedure' element)
        String method;
        
        boolean visible = true;
        
        ArrayList<String> categories = new ArrayList<String>();
        
        String deprecated = null;
        
        boolean noop = false;

        // The collection of arguments for this procedure
        Argument [] arguments;

        /*  A count of the number of times this procedure is referenced by the underlying .task
            file of the modality associated with this Application */
        int referCount = 0;

        // Whether this procedure is a foreground agent or not
        boolean foreground = false;


        /**
        *   This "<procedure>" attribute "argLength" should be either
        *   "variable" or "fixed". If the value is "fixed" then only the
        *   specified "<argument>"s will be expected. A value of "variable"
        *   allows an arbitrary number of arguments (after those specified) to
        *   be passed into this function.
        */
        String argLength = "";


        /**
        *   If the procedure contains dynamic wrapper mark-up then this will
        *   contain the information about the new API.
        *
        */
        Information information = null;


		/**
		 *	The "<procedure>" element.
		 */
		com.scapatech.sdom.Element procedureElement = null;


        /**
         *  Constructor.
         *
         *  @param element           The 'procedure' SDOM element from the application.xml file.
         *  @param applicationName   The name property of the containing Application.
         *	@exception IOException	 error.
         */
        public Procedure(com.scapatech.sdom.Element element, String applicationName)throws IOException
        {
            this.applicationName = applicationName;

            this.procedureElement = element;
            
            argLength = Application.getAttributeValue( element, "argLength" );
            
            String publicStr = Application.getAttributeValue(element, "public");
            if (publicStr != null && publicStr.equals("false"))
            	visible = false;

            //
            //go through all the child elements checking for "<information>" tags.
            //
            List infoKids = element.getChildren();
            if( infoKids != null )
            {
                for(int a=0; a<infoKids.size(); ++a)
                {
                    com.scapatech.sdom.Element kidy = (com.scapatech.sdom.Element)infoKids.get(a);
                    com.scapatech.sdom.QName kidyQ = kidy.getQName();
                    String kidyStr = kidyQ.getLocalName();
                    if( kidyStr.equals("information") )// check for "<information>"
                    {
                        //store the "<procedure>" "name" attribute.
                        name = Application.getAttributeValue(element, "name");

	                    //create an "Information" object. break.
	                    information = new Information(kidy);

                        //add to 'newAPITable' to indicate that a new API was found.
                        newAPITable.put( name, this );

                        break;
                    }//if

                }//for

            }//if

            //
            //only do this if the above check finds zero "<information>" elements
            //and therefore the procedure is a known one.
            //
            if(information == null )
            {
                name = Application.getAttributeValue(element, "name");
                method = Application.getAttributeValue(element, "method");
                

/////////////////////////////////////////////////////////
                List allKids = element.getChildren();
                if( allKids != null ) //null check. <procedure> may have zero children.
                {
                    List tempList = new ArrayList(); //temp list to hold the "<argument>" SDOM elements.
                    //
                    //check for "<argument>".
                    //
                    for(int a=0; a<allKids.size(); ++a)
                    {
                        com.scapatech.sdom.Element argEle = (com.scapatech.sdom.Element)allKids.get(a);
                        com.scapatech.sdom.QName argQName = argEle.getQName();
                        String argStr = argQName.getLocalName();
                        if(argStr.equals("argument"))// check for "<argument>".
                        {
                            //match. add to "tempList". continue.
                            tempList.add(argEle);
                        }
                        else if (argStr.equals("describe"))
                        {
           					describes.add(argEle.getElmtVal().getValueString());
           					
           					//if (describes.size() == 1)
           					//	description = describes.get(0);
                        }
                        else if (argStr.equals("member"))
                        {
                        	categories.add(Application.getAttributeValue(argEle, "category"));
                        }
                        else if (argStr.equals("deprecated"))
                        {
                        	deprecated = argEle.getElmtVal().getValueString();
                        	noop = Boolean.parseBoolean(Application.getAttributeValue(argEle, "noop"));
                        }
                    }//for
                    if( tempList.size() != 0 ) //if there are "<argument>" tags to process
                    {
                        //
                        //initialize the "Arguments[]"
                        //
                        arguments = new Argument[tempList.size()];


						//
						//this will be used to ensure that any "name" is unique
						//with respect to this procedure.
						//
						List tmpArgNames = new ArrayList();


                        //
                        //now go through all the SDOM elements in "tempList"
                        //
                        for(int a=0; a<tempList.size(); ++a)
                        {
                        	Argument argObj = new Argument( (com.scapatech.sdom.Element)tempList.get(a) );

                        	String arg_name = argObj.getName();

                        	//
                        	//check "name" is unique.
                        	//
                        	if(
                        		tmpArgNames.contains(arg_name) //if 'name' not unique.
                        		&&
                        		!(arg_name.equals("")) //if not "".
                        	  )
                        	{
                        		//
                        		//not unique. throw an exception.
                        		//
                        		String rsn = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                        				   + "contains an <argument> 'name' attribute \"" + arg_name + "\" that\n"
                        				   + "is not unique in procedure \"" + this.name + "\".";

                        		System.err.println( "\n" + rsn + "\n" );

                        		throw ( new IOException(rsn) );

                        	}else
                        	{
                        		//
                        		//unique 'name'. store it.
                        		//
                        		arguments[a] = argObj;

                        		//
                        		//store the 'name' if not "".
                        		//
                        		if( !(arg_name.equals("")) )
                        		{
                        			tmpArgNames.add(arg_name);
                        		}//if

                        	}//if/else.

                        }//for

                    }else
                    {
                        //
                        //zero children.
                        //
                        arguments = new Argument[0];
                    }//if/else
                }//if
/////////////////////////////////////////////////////////

                String fStr = Application.getAttributeValue(element, "foreground");
                foreground = (new Boolean(fStr)).booleanValue();

            }//if

        }//inner class constructor


		/**
		 *	@return rtn		The "<procedure>" element object.
		 */
		public com.scapatech.sdom.Element getElement()
		{
			com.scapatech.sdom.Element rtn = this.procedureElement;
			return (rtn);
		}//end 'getProcedure' function.


        /**
        *   @return rtn     The <code>Information</code> for this procedure (if dynamic mark-up).
        */
        public Information getInformation()
        {
            Information rtn = information;
            return (rtn);
        }//end 'getInformation' function.


        /**
        *   @return rtn     The "argLength" attribute of this procedure.
        */
        public String getArgLength()
        {
            String rtn = argLength;
            return (rtn);
        }//end 'getArgLength' function.


        /*
         *	@return rtn		The number of defined arguments for this procedure.
         */
         public int getNumberOfArguments()
         {
         	int rtn = 0;

         	//
         	//if the procedure has no arguments the 'arguments' array will be 'null'.
         	//
         	if( arguments == null )
         	{
         		rtn = 0;
         		return (rtn);
         	}//if

         	rtn = arguments.length;

         	return (rtn);

         }//end 'getNumberOfArguments' function.


        /**
         * @return the name of this procedure
         */
        public String getName()
        {
            return name;
        }
        
        public boolean isVisible()
        {
        	return visible;
        }
        
        public String getDescription()
        {
        	try
        	{
        		return describes.get(0);
        	}
        	catch (Exception e)
        	{
        		return name;
        	}
        }
        
        public String getDeprecated()
        {
        	return deprecated;
        }
        
        public boolean isNoop()
        {
        	return noop;
        }

        public ArrayList<String> getDescribes()
        {
        	return describes;
        }

        public ArrayList<String> getCategories()
        {
        	return categories;
        }

        /**
         * Mark this procedure as having been referenced in the underlying .task file of the
         * associated modality.
         */
        public void refer()
        {
            referCount++;
        }

        /**
         * @return compiled		The .procedure line to be included in the environment component returned by
         * 						this Application at compile time
         */
        public String compile()
        {
            String compiled = "";

            if (referCount > 0)
            {
            	//Don't use this:
                //compiled = LINE_TERM + ".procedure " + name + " " + applicationName + " " + method;

                //Use this instead. It adds the connecter name to the procedure name:
                compiled = new StringBuffer().append(LINE_TERM).append(".procedure ").append(applicationName).append(".").append(name).append(" ").append(applicationName).append(" ").append(method).toString();
            }

            return compiled;
        }


         //
         //updated as a procedure can have a variable argument length therefore there may
         //not be an 'Argument' object at the specified index position.
         //
        /**
         * Gets an argument of this procedure identified by index.
         *
         * @param i 			The index of the required argument in the collection of arguments belonging to this
         * 						procedure.
         * @return Argument		The required argument.
         */
        public Argument getArgument(int i)
        {
        	if( arguments == null )
        	{
        		return (null);
        	}//if


            if (i >= arguments.length)
            {
                return null;
            }
            return arguments[i];
        }

        public String [][] getCallData()
        {
        	if (arguments == null)
        	{
        		return new String[6][0];
        	}
        	else
        	{
	        	String [][] callData = new String[6][arguments.length];

	        	for (int i=0; i<arguments.length; i++)
	        	{
	        		callData[0][i] = arguments[i].getType();
	        		callData[1][i] = arguments[i].getIntent();
	        		callData[2][i] = arguments[i].getDescription();
	        		callData[3][i] = arguments[i].getPresentationIntent();
	        		callData[4][i] = arguments[i].getName();
	        		callData[5][i] = arguments[i].getIsPassword();
	        	}

        		return callData;
        	}
        }

        public String getSignature(boolean showC)
        {
        	if (showC && applicationName.equalsIgnoreCase("com.scapatech.scapapapi") && !excludeFromC(name))
        		return getCSignature();
        	else
        	{
	        	StringBuffer signatureBuffer = new StringBuffer((showC?"int ":"") + name + " (");
	
	        	String argsEnd = "";
	
	        	int argsCount = arguments != null ? arguments.length : 0;
	        	
	        	if (argsCount > 0)
	        	{
					for (int i=0; i<argsCount; i++)
					{
						if (i>0)
							signatureBuffer.append(", ");
	
						signatureBuffer.append(arguments[i].getType());
					}
	
					argsEnd = ", ";
				}
	
				if (argLength.equals("variable"))
					signatureBuffer.append(argsEnd + "...");
				else if (argsCount == 0)
					signatureBuffer.append("void");
	
				signatureBuffer.append(")");
	
				return signatureBuffer.toString();
        	}
        }
        
        public String getCSignature()
        {
        	StringBuffer signatureBuffer = new StringBuffer("int " + name + " (");

        	String argsEnd = "";

			if (arguments != null)
			{
				for (int i=1; i<arguments.length; i++)
				{
					if (i>1)
						signatureBuffer.append(", ");

					signatureBuffer.append(arguments[i].getTypeDescription(true, false));
					
					if ((arguments[i].getType().equalsIgnoreCase("string") || getComplexBaseType(arguments[i].getType()).equalsIgnoreCase("string")) && !arguments[i].getPresentationIntent().equalsIgnoreCase("in"))
						signatureBuffer.append(", int*");
				}
				
				if (!name.equals("GetErrorMessage") && !name.equals("GetErrTypeName"))
					signatureBuffer.append(", int*, int*");

				argsEnd = ", ";
			}

			if (argLength.equals("variable")) signatureBuffer.append(argsEnd + "...");

			signatureBuffer.append(");");

			return signatureBuffer.toString();
        }
        
        public String getHtml(boolean fullHtml)
        {
        	return getHtml(false, fullHtml);
        }
        public String getHtml(boolean showC, boolean fullHtml)
        {
        	StringBuffer html = new StringBuffer();
        	
        	String deprecated = getProcedureDeprecated(name);
        	boolean noop = isProcedureNoop(name);
        	String img = "api.png";
        	
        	if (showC && !excludeFromC(name))
        		img = noop ? "cpp_error.png" : deprecated != null ? "cpp_warning.png" : "cpp.png";
        	else
        		img = noop ? "api_error.png" : deprecated != null ? "api_warning.png" : "api.png";

        	String imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/" + img));
        	
        	imagePath = imagePath.replaceAll("com.scapatech.hyades.core", "com.scapatech.testeditor");
        	
        	html.append("<html><body>");
        	
        	html.append("<div id=\"container\" style=\"width:100%\">");
        	
        	html.append("<div id=\"api_image\" style=\"width:20; float:left\">");
        	html.append("<img src=\"file:///" + imagePath + "\" />");        	
        	html.append("</div>");

        	html.append("<div id=\"header\">");
        	html.append("<h2>" + name + "</h2>");
        	html.append("</div>");

        	if (showC && excludeFromC(name))
        	{
        		html.append("<p>" + name + " is not part of the C/C++ Scapa API - It is exclusive to the Scapa API Connector, i.e. it is only applicable when driving the Scapa API from the Scapa Engine.</p>");
        	}
        	else
        	{
	        	html.append("<div id=\"header\">");
	        	html.append("<pre>&#9;" + getSignature(showC) + "</pre>");
	        	html.append("</div>");

	        	/*
	        	if (deprecated != null)
	        	{
	        		if (noop)
	        			html.append("<p><b style=\"color:red\">NB: This call is no longer supported. " + (deprecated.equals("") ? "It will fail if invoked.": deprecated) + "</b></p>");
	        		else
	        			html.append("<p><b style=\"color:darkorange\">NB: This call is deprecated. " + deprecated + "</b></p>");
	        	}
	        	*/
	        	
	        	if (deprecated != null)
	        		html.append(getDeprecationHtml(deprecated, noop));
	        	
	        	html.append(getDescribesHtml(0));
	        	
	        	html.append(getArgsHtml(showC));
	        	
	        	if (showC)
	        		html.append(getReturnHtml());
        	}

			html.append("</div>");
        	html.append("</body></html>");

			return html.toString();
        }
        
        public ArrayList<String> getArgDescribes(int argIndex)
        {
       		return arguments != null && argIndex >= 0 && argIndex < arguments.length ? arguments[argIndex].getDescribes() : null;
        }
        
        public String getDescribesHtml(int startIndex)
        {
        	StringBuffer html = new StringBuffer();
        	
        	String describe;
        	if (describes != null)
	        	for (int i=startIndex; i<describes.size(); i++)
	        		if (!(describe = describes.get(i)).startsWith(DESC_RTN))
	        			html.append("<p>" + DocumentHelper.escapeUnicode(describe, true) + "</p>");
        	
        	return html.toString();
        }
        
        public String getDeprecationHtml(String deprecated, boolean noop)
        {
        	StringBuffer html = new StringBuffer();
        	
	        if (deprecated != null)
	    	{
	    		if (noop)
	    			html.append("<p><b style=\"color:red\">NB: This call is no longer supported. " + (deprecated.equals("") ? "It will fail if invoked.": deprecated) + "</b></p>");
	    		else
	    			html.append("<p><b style=\"color:darkorange\">NB: This call is deprecated. " + deprecated + "</b></p>");
	    	}
	        
	        return html.toString();
        }
        
        public String getArgsHtml(boolean showC)
        {
        	StringBuffer html = new StringBuffer();
        	String imagePath;
        	int argsCount = arguments != null ? arguments.length : 0;
        	
        	html.append("<h3>Arguments</h3>");
        	
        	if (argsCount > 0)
			{
				int argIndex = 0;
				
        		html.append("<table style=\"width:100%;border:0\" border=\"0\">");

				html.append("<tr align=\"left\" style=\"color: blue\">");
				html.append("<th width=\"30px\"></th>");
				html.append("<th align=\"left\" nowrap=\"nowrap\" width=\"50%\">Name</th>");
				html.append("<th align=\"left\" width=\"50px\" nowrap=\"nowrap\">Intent</th>");
				html.append("<th align=\"left\" width=\"50%\" nowrap=\"nowrap\">Data Type</th>");
				html.append("</tr>");
				
				for (int i=0; i<argsCount; i++)
				{
					if (!(i==0 && showC && applicationName.equalsIgnoreCase("com.scapatech.scapapapi")))	// For the Scapa C API we ignore the first argument, which is always the ScapaPAPI Client (non-existant in Scapa C API).
					{
						imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/in.gif"));
						
						if (arguments[i].getPresentationIntent().equalsIgnoreCase("out"))
						{
							imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/out.gif"));
						}
						else if (arguments[i].getPresentationIntent().equalsIgnoreCase("inout"))
						{
							imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/inout.gif"));
						}
						
						imagePath = imagePath.replaceAll("com.scapatech.hyades.core", "com.scapatech.testeditor");
						
						String name = arguments[i].getName();
						
						String type = arguments[i].getType();
						String baseType = getComplexBaseType(type);
						
						String typeDesc = arguments[i].getTypeDescription(showC, true);
						
						html.append("<tr>");
						html.append("<td width=\"30px\" align=\"right\"><b>" + ++argIndex + ".</b></td>");
						html.append("<td nowrap=\"nowrap\" width=\"50%\"><b>" + name + "</b></td>");
						html.append("<td width=\"50px\" nowrap=\"nowrap\"><img src=\"file:///" + imagePath + "\" /></td>");					
						html.append("<td width=\"50%\" nowrap=\"nowrap\"><b>" + typeDesc + "</b></td>");
						html.append("</tr>");
						
						for (int j=0; j<arguments[i].getDescribes().size(); j++)
						{
							if (!(j==0 && arguments[i].getDescribes().get(j).equals(arguments[i].getName())))
							{
								html.append("<tr>");
								html.append("<td width=\"30px\"></td>");
								html.append("<td width=\"100%\" colspan=\"3\">" + DocumentHelper.escapeUnicode(arguments[i].getDescribes().get(j), true) + "</td>");
								html.append("</tr>");
							}
						}
						
						if (showC && applicationName.equalsIgnoreCase("com.scapatech.scapapapi"))
						{
							if ((type.equalsIgnoreCase("string") || baseType.equalsIgnoreCase("string")) && !arguments[i].getPresentationIntent().equalsIgnoreCase("in"))
							{
								imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/inout.gif"));
								
								imagePath = imagePath.replaceAll("com.scapatech.hyades.core", "com.scapatech.testeditor");
								
								html.append("<tr>");
								html.append("<td width=\"30px\" align=\"right\"><b>" + ++argIndex + ".</b></td>");
								html.append("<td nowrap=\"nowrap\" width=\"50%\"><b>" + name + " Capacity</b></td>");
								html.append("<td width=\"50px\" nowrap=\"nowrap\"><img src=\"file:///" + imagePath + "\" /></td>");					
								html.append("<td width=\"50%\" nowrap=\"nowrap\"><b>int*</b></td>");
								html.append("</tr>");
								
								html.append("<tr>");
								html.append("<td width=\"30px\"></td>");
								html.append("<td width=\"100%\" colspan=\"3\">The '" + name + "' char buffer argument must be pre-allocated and large enough to hold the return string value. The size (capacity) of that buffer must be accurately specified with this argument.</td>");
								html.append("</tr>");
								
								html.append("<tr>");
								html.append("<td width=\"30px\"></td>");
								html.append("<td width=\"100%\" colspan=\"3\">On return the value of this argument will be set to the actual size of the requested string. If the specified buffer size is too small the returned string will be truncated appropriately, and the function will return error code: 6 (ERRTYPE_CAPACITY).</td>");
								html.append("</tr>");
							}
						}
					}
				}
				
				if (showC && applicationName.equalsIgnoreCase("com.scapatech.scapapapi") && !name.equals("GetErrorMessage") && !name.equals("GetErrTypeName"))
				{
					imagePath = Utilities.enginePath(Utilities.stdPath("icons/full/core/out.gif"));
					
					imagePath = imagePath.replaceAll("com.scapatech.hyades.core", "com.scapatech.testeditor");
					
					html.append("<tr>");
					html.append("<td width=\"30px\" align=\"right\"><b>" + ++argIndex + ".</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"50%\"><b>" + "ErrorCode" + "</b></td>");
					html.append("<td width=\"50px\" nowrap=\"nowrap\"><img src=\"file:///" + imagePath + "\" /></td>");					
					html.append("<td width=\"50%\" nowrap=\"nowrap\"><b>" + "int*" + "</b></td>");
					html.append("</tr>");
					
					html.append("<tr>");
					html.append("<td width=\"30px\"></td>");
					html.append("<td width=\"100%\" colspan=\"3\">If the function fails, this argument will be set to a non-zero error-code, that can be used to get a very specific error message with the function GetErrorMessage().</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"30px\" align=\"right\"><b>" + ++argIndex + ".</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"50%\"><b>" + "ErrorMsgLen" + "</b></td>");
					html.append("<td width=\"50px\" nowrap=\"nowrap\"><img src=\"file:///" + imagePath + "\" /></td>");					
					html.append("<td width=\"50%\" nowrap=\"nowrap\"><b>" + "int*" + "</b></td>");
					html.append("</tr>");
					
					html.append("<tr>");
					html.append("<td width=\"30px\"></td>");
					html.append("<td width=\"100%\" colspan=\"3\">If the function fails and ErrorCode is non-zero, then this argument will be set to the size of the buffer required to hold the ErrorCode's associated error message.</td>");
					html.append("</tr>");
				}
				
				html.append("</table>");				
			}
			else
				html.append("<p>None</p>");
        	
        	return html.toString();
        }
        
        public String getReturnHtml()
        {
        	StringBuffer html = new StringBuffer();
        	
        	ArrayList<String> returnDescribes = new ArrayList<String>();
        	String describe;
        	if (describes != null)
	        	for (int i=0; i<describes.size(); i++)
	        		if ((describe = describes.get(i)).startsWith(DESC_RTN))
	        			returnDescribes.add(describe);

        	if (applicationName.equalsIgnoreCase("com.scapatech.scapapapi") || applicationName.equalsIgnoreCase("com.scapatech.bbexternal") || returnDescribes.size() > 0)
    		{
        		html.append("<h3>Return Value</h3>");

	        	if (returnDescribes.size() > 0)
		        	for (int i=0; i<returnDescribes.size(); i++)
		        			html.append("<p>" + DocumentHelper.escapeUnicode(returnDescribes.get(i), true).substring(DESC_RTN.length()) + "</p>");
	        	else if (applicationName.equalsIgnoreCase("com.scapatech.scapapapi"))
	        	{
	        		// Boilerplate Scapa API Return value
	        		
	        		html.append("<p>If the function succeeds its return value will be zero, otherwise it will be one of the error code values listed below.</p>");
		        		
		        	html.append("<table style=\"width:100%;border:0\" border=\"0\">");
	
					html.append("<tr align=\"left\" style=\"color: blue\">");
					html.append("<th width=\"50px\"></th>");
					html.append("<th nowrap=\"nowrap\" width=\"30%\">Name</th>");
					html.append("<th width=\"70%\" nowrap=\"nowrap\">Description</th>");
					html.append("</tr>");
					
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 0 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "SUCCESS" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "The function has succeeded." + "</td>");
					html.append("</tr>");
					
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 1 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_INTERNAL" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "A general, unexpected, internal error has occurred (a bug, essentially)." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 2 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_USEAGE" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Invalid useage error (a user error, essentially)." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 3 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_CONNECTIVITY" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "An unexpected failure has occurred in the underlying network layer." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 4 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_ENVIRONMENT" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "A general, unexpected, environmental (installation?) error has occurred." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 5 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_VERSION" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "A version mismatch (installation?) error has been detected." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 6 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_CAPACITY" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "The actual length of a requested data string exceeds the stated capacity of the supplied string buffer." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 7 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_USERDEF" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "A user-defined error has occurred." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 8 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_BOUNDS" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "An index has been specified that is outside the range/size of its specified data structure." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 9 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_NULL" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "The requested data element has a null value." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 10 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TYPE" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "The actual type of the requested data element does not match the specified/enforced type." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 11 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TIMEOUT" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "A timeout has occurred." + "</td>");
					html.append("</tr>");

					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 12 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_DATA" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Operation failed due to lack of data." + "</td>");
					html.append("</tr>");

					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 101 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TESTCONFIG" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Test configuration error - Failed to construct a compilable test-definition." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 102 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TESTCOMPILE" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Test compilation error - Failed to construct an executable test-definition." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 103 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TESTDISTRIB" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Test distribution error - Failed to distribute the the executable test definition onto its specified Scapa Client hosts." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 104 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TESTINI" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Test initialisation failed." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 105 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TESTEXE" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Test start/launch failed." + "</td>");
					html.append("</tr>");
	
					html.append("<tr>");
					html.append("<td width=\"50px\" align=\"right\"><b>" + 106 + "</b></td>");
					html.append("<td nowrap=\"nowrap\" width=\"30%\"><b>" + "ERRTYPE_TESTFIN" + "</b></td>");
					html.append("<td width=\"70%\" nowrap=\"nowrap\">" + "Test finalisation failed." + "</td>");
					html.append("</tr>");
	
					/*
					static int ERRTYPE_INTERNAL 	= 1;
					static int ERRTYPE_USEAGE 		= 2;
					static int ERRTYPE_CONNECTIVITY = 3;
					static int ERRTYPE_ENVIRONMENT 	= 4;
					static int ERRTYPE_VERSION 		= 5;
					static int ERRTYPE_CAPACITY 	= 6;
					static int ERRTYPE_USERDEF 		= 7;
					static int ERRTYPE_BOUNDS 		= 8;
					static int ERRTYPE_NULL 		= 9;
					static int ERRTYPE_TYPE 		= 10;
					
					static int ERRTYPE_TESTCONFIG	= 101;
					static int ERRTYPE_TESTCOMPILE	= 102;
					static int ERRTYPE_TESTDISTRIB	= 103;
					static int ERRTYPE_TESTINI		= 104;
					static int ERRTYPE_TESTEXE		= 105;
					static int ERRTYPE_TESTFIN		= 106;
					 */
					
					html.append("</table>");	
					
					html.append("<p>Not all return codes pertain to all Scapa API functions, but the full set is show here for reference.</p>");
					
					html.append("<p>A non-zero return value indicates only the general category of error. A specific and detailed error message is available by subsequently calling the Scapa API funtion; GetErrorMessage(), using the values returned in " + name + "'s 'ErrorCode' and 'ErrorMsgLen' arguments.</p>");
	        	}
	        	else if (applicationName.equalsIgnoreCase("com.scapatech.bbexternal"))
	        	{
	        		// Boilerplate Scapa Scripting API Return value
	        		
	        		html.append("<p>The function returns 0 (zero) on success and -1 (negative one) on failure.</p>");
	        	}
    		}
        	
        	return html.toString();
        }

        /*
		 * Returns a string array whose first entry is the procedure name, following entries are the types
		 * of its arguments, and, if the procedure has a variable argument length, the last entry is "..."
		 */
        public String [] getSignatureBits()
        {
        	int bitsCount = 1;

        	if (arguments != null)
        		bitsCount += arguments.length;

        	if (argLength.equals("variable"))
        		bitsCount += 1;

        	String [] bits = new String[bitsCount];

        	bits[0] = name;

        	if (arguments != null)
			{
				for (int i=0; i<arguments.length; i++)
				{
					bits[i+1] = arguments[i].getType();
				}
			}

        	if (argLength.equals("variable")) bits[bits.length - 1] = "...";

			return bits;
        }

        public void externaliseStrings(StringBuffer buffer)
        {
        	buffer.append("\n" + (Application.this).getShortName() + ".procedure." + getName() + " = " + getName());

        	if (arguments != null)
        	{
	        	for (int i=0; i<arguments.length; i++)
	        	{
	        		buffer.append("\n" + (Application.this).getShortName() + ".procedure." + getName() + ".arg" + i + " = " + arguments[i].getDescription());
	        	}
        	}
        }

        public String getNLSDataKey(String argumentDescription)
        {
        	String key = "arg";

        	if (arguments != null)
			{
				for (int i=0; i<arguments.length; i++)
				{
					if (argumentDescription.equals(arguments[i].getDescription()))
						key += i;
				}
			}

        	return key;
        }

    }//inner class


    /**
     * An inner class which stores (and provides a java interface to) an 'argument'
     * element within the application.xml file.
     */
    class Argument
    {
        /**
        *   This attribute already existed in TaskLanguage1.0 as an optional attribute
        *   to an "<argument>" element. It remains optional in TaskLanguage2.0.
        *   It must however be unique with respect to all argument names in the given
        *   procedure definition.
        */
        // Argument name - value of 'name' attribute
        String name;


        //
        // Argument name - value of 'context' attribute
        //
		//
		//<context> not to be used in TaskLanguage2.0.
		//
		//
        //String context;


        // Argument name - value of 'intent' attribute
        String intent;
        
        String presentationIntent;

        // Argument name - value of 'type' attribute
        String type;
        
        String isPassword;

        String description = "No argument description found in application document";
        
        ArrayList<String> describes;

        /**
         * Constructor
         * @param element   		The 'argument' SDOM element from the application.xml file
         */
        public Argument(com.scapatech.sdom.Element element)
        {
            name = Application.getAttributeValue(element, "name");

            //
			//
			//<context> not to be used in TaskLanguage2.0.
			//
			//
            //context = Application.getAttributeValue(element, "context");

            intent = Application.getAttributeValue(element, "intent");
            
            presentationIntent = Application.getAttributeValue(element, "intentdescribe");
            
            if (presentationIntent == null || presentationIntent.trim().length() == 0 || presentationIntent.equalsIgnoreCase("none"))
            	presentationIntent = intent;
            
            type = Application.getAttributeValue(element, "type");
            
            isPassword =  Application.getAttributeValue(element, "password");
            
			try
			{
				List l = element.getElementsByTagName("describe");
				if (l.size() > 0)
				{
					DescribeElement desc = (DescribeElement)l.get(0);
	
					description = desc.getElmtVal().getValueString();
					
					if (name == null || name.trim().length() == 0)
						name = description;
				}
			}
			catch (Exception e)
			{
				System.out.println("Caught " + e);
			}
			
        	describes = new ArrayList<String>();

        	try
        	{
        		List l = element.getChildren();
        		
        		if (l != null)
	        		for (int i=0; i<l.size(); i++)
	        			if (l.get(i) instanceof com.scapatech.sdom.Element)
	        				if (((com.scapatech.sdom.Element)l.get(i)).getQName().getLocalName().equals("describe"))
	        					describes.add(((com.scapatech.sdom.Element)l.get(i)).getElmtVal().getValueString());
        	}
        	catch (Exception e)
        	{
        		e.printStackTrace();
        	}
			

            //
            //
            //
            //if the <argument> 'type' is "context" then the 'context' attribute cannot be empty
            //or reference an undefined <context>. since the the <context> may not have been
            //defined yet as the "application.xml" is processed, this is not checked for until
            //the usecase contains the <call>.
            //
            //this should be checked for at the end of the "loadApplication()" call but
            //since <procedure> elements can have a variable number of <data> elements
            //the checks need to be done in "XMLHolder" anyway so it will be left as such.
            //
            //
            //
        }

        /**
         * @return the name of this argument
         */
        public String getName()
        {
            return name;
        }


        /**
         * @return the the context of this argument
         */
        //
		//
		//<context> not to be used in TaskLanguage2.0.
		//
		//
        /*
        public String getContext()
        {
            return context;
        }
        */

        /**
         * @return the intent of this argument
         */
        public String getIntent()
        {
            return intent;
        }

        public String getPresentationIntent()
        {
            return presentationIntent;
        }

        /**
         * @return the type of this argument
         */
        public String getType()
        {
            return type;
        }
        
        public String getTypeDescription(boolean showC, boolean showBase)
        {
			String baseType = getComplexBaseType(type);
			String typeDesc = type;
			
			if (showC)
			{
				baseType = baseType.equals("") ? type : baseType;
				
				//String[] standard = { "byte", "short", "int", "long", "float", "double", "boolean", "char", "char16", "string", "object", "opaque", "block"};
				
				if (baseType.equals("string"))
					typeDesc = "char*";
				else
				{
					if (baseType.equals("opaque") || baseType.equals("boolean"))
						typeDesc = "int";
					else if (baseType.equals("long"))
						typeDesc = "long long";
					else
						typeDesc = baseType;
					
					if (!getPresentationIntent().equalsIgnoreCase("in") )
						typeDesc += "*";
				}
			}
			else
			{
				if (!baseType.equals("") && showBase)
					typeDesc += " (" + baseType + ")";
			}
			
			return typeDesc;
        }
        
        public String getIsPassword()
        {
        	return isPassword;
        }

		/**
		 * @return the description of this argument
		 */
		public String getDescription()
		{
			return description;
		}
		
		public ArrayList<String> getDescribes()
		{
			return describes;
		}
    }//inner class


    /**
     * An inner class which stores (and provides a java interface to) an 'context'
     * element within the application.xml file.
     */
    //
	//
	//<context> not to be used in TaskLanguage2.0.
	//
	//
    /*
    class Context
    {
        // Argument name - value of 'name' attribute
        String name;

        // Argument type - value of 'type' attribute
        String type;



        //
        //changed to use SDOM Element.
        //
        //
        //  Constructor
        //  @param element the 'context' SDOM element from the application.xml file
        //
        public Context(com.scapatech.sdom.Element element)
        {
            //OLD CODE (W3C DOM)
            //
            //
            //
            //    name = element.getAttribute("name");
            //    type = element.getAttribute("type");
            //
            name = Application.getAttributeValue(element, "name");
            type = Application.getAttributeValue(element, "type");
        }

        //
        // @return the name of this context
        //
        public String getName()
        {
            return name;
        }

        //
        // @return the type of this context
        //
        public String getType()
        {
            return type;
        }

    }//inner class
    */


    //
    //new inner class for storing information on dynamic wrapper mark-up.
    //
    /**
     * An inner class which stores (and provides a java interface to) an 'information'
     * element within the application.xml file.
     *
     *  The "<information>" tag is the child of the "<procedure>" tag and should have
     *  three child "<identifier>" tags which should have attributes of "type":
     *  "class", "method", "signature".
     *
     */
     class Information
     {
        /**
        *   The "class" "type" attribute of a "<identifier>" element.
        */
        String typeClass = "";

        /**
        *   The "method" "type" attribute of a "<identifier>" element.
        */
        String typeMethod = "";

        /**
        *   The "signature" "type" attribute of a "<identifier>" element.
        */
        String typeSignature = "";


        /**
        *   @param infoElement      The "<information>" SDOM Element.
        *	@exception IOException	error.
        */
        public Information(com.scapatech.sdom.Element infoElement)throws IOException
        {
            //
            //no need to do any null/validity checks as this should be done
            //during the SDOM parsing stage.
            //

            //
            //get the three "<identifier>" child elements.
            //
            List idenList = infoElement.getChildren();

            if( idenList != null )//null check.
            {
                for(int a=0; a<idenList.size(); ++a)
                {
                    com.scapatech.sdom.Element idenEle = (com.scapatech.sdom.Element)idenList.get(a);
                    com.scapatech.sdom.QName idenQ = idenEle.getQName();
                    String idenQStr = idenQ.getLocalName();
                    if( idenQStr.equals("identifier") )//check for "<identifier>"
                    {
                        com.scapatech.sdom.ElmtVal idenVal = idenEle.getElmtVal();

                        if( idenVal != null )
                        {
                            //
                            //value shouldn't have quotes at start/end but check anyway.
                            //
                            String idenStr = idenVal.getValueString();
                            //idenStr = Application.removeQuotes(idenStr);

                            String tempAttStr = Application.getAttributeValue(idenEle,"type");

                            if( tempAttStr.equals("class") )
                            {
                                typeClass = idenStr;

                            }else if( tempAttStr.equals("method") )
                            {
                                typeMethod = idenStr;

                            }else if( tempAttStr.equals("signature") )
                            {
                                typeSignature = idenStr;
                            }
                            else
                            {
                                //should never get here.
                                String rsn = "Error dealing with Dynamic Wrapper mark-up in\n"
                                			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

                                System.err.println( "\n" + rsn + "\n" );

                                throw ( new IOException(rsn) );

                            }//if/else
                        }else
                        {
                            //should never get here.
                            String rsn = "Error dealing with Dynamic Wrapper mark-up in\n"
                            			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

                            System.err.println( "\n" + rsn + "\n" );

                            throw ( new IOException(rsn) );

                        }//if/else

                    }//if

                }//for

            }//if

            //
            //make sure the required data is set for this "Information" object.
            //
            if(    typeClass.equals("")
                || typeMethod.equals("")
                || typeSignature.equals("")
              )
            {
            	String rsn = "Error building Information object for Dynamic Wrapper mark-up in\n"
                				 + "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

                System.err.println( "\n" + rsn + "\n" );

                throw ( new IOException(rsn) );
            }//if

        }//constructor


        /**
        *   @return rtn     The value of the type "class" attribute.
        */
        public String getTypeClass()
        {
            String rtn = typeClass;
            return (rtn);
        }//end 'getTypeClass' function

        /**
        *   @return rtn     The value of the type "method" attribute.
        */
        public String getTypeMethod()
        {
            String rtn = typeMethod;
            return (rtn);
        }//end 'getTypeMethod' function

        /**
        *   @return rtn     The value of the type "signature" attribute.
        */
        public String getTypeSignature()
        {
            String rtn = typeSignature;
            return (rtn);
        }//end 'getTypeSignature' function

     }//inner class


    //
    //new inner class for "<primitive>" elements.
    //this will store all data about a new primitive type definition.
    //
    class Primitive
    {
        /**
        *   The unique name for this primitive type.
        *
        */
        String alias = "";

        /**
        *   This will contain the base type of this new primitive definition.
        *   This will be either: "int", "short", "long", "char", "char16", "byte", "float",
        *   "double", "boolean".
        */
        String base = "";

        /**
        *   This string will return the primitive type range type as a String.
        *   Value will be ("minValue", "maxValue")*, "fixed", "enumerationOfValues".
        */
        String rangeType = "";

        /**
        *   These fields will contain the ranges of valid values depending on the
        *   base type of the new primitive. The objects will be one of the primitive
        *   wrapper type.
        */
        Object minValue = null;
        Object maxValue = null;

        /**
        *   If the new primitive type has a fixed value it will be stored in
        *   in of the fields below depending on its type.
        */
        Object fixedValue = null;

        /**
        *   If the new primitive type is an enumeration of values they will
        *   be stored in this list using their primitive wrapper type.
        */
        List enums = null;

        /**
         *	Value of the "describe" element.
         */
		String describe = "";


        /**
        *   @param primEle      	The "<primitive>" SDOM Element.
        *	@exception IOException	error.
        */
        public Primitive(com.scapatech.sdom.Element primEle)throws IOException
        {
            //
            //get the "alias" attribute name.
            //
            alias = Application.getAttributeValue( primEle, "alias" );
            if( alias.equals("") ) //if 'alias' attribute is empty.
            {
            	String rsn = "No 'alias' attribute in <primitive> mark-up in\n"
                        			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

            	System.err.println( "\n" + rsn + "\n" );

            	throw ( new IOException(rsn) );
            }//if

            //
            //get the base type.
            //
            base = Application.getAttributeValue( primEle, "base");

            //
            //examine child elements.
            //
            List kids = primEle.getChildren();
            if( kids != null )
            {
                for(int a=0; a<kids.size(); ++a)
                {
                    com.scapatech.sdom.Element ele = (com.scapatech.sdom.Element)kids.get(a);
                    com.scapatech.sdom.QName eleQ = ele.getQName();
                    String eleStr = eleQ.getLocalName();

                    String eleValStr = Application.getAttributeValue( ele, "value" );

					if(eleStr.equals("describe"))
					{
						com.scapatech.sdom.ElmtVal descVal = ele.getElmtVal();
						if(descVal != null)
						{
							this.describe = descVal.getValueString();
						}//if.
					}
                    else if( eleStr.equals("minValue") ) //check for "<minValue>".
                    {
                        //store range type.
                        rangeType += "minValue";

                        //store "minValue".
                        minValue = wrapPrimitive(eleValStr);

                    }else if( eleStr.equals("maxValue") ) //check for "<maxValue>".
                    {
                        //store range type.
                        rangeType += "maxValue";

                        //store "maxValue".
                        maxValue = wrapPrimitive(eleValStr);

                    }else if( eleStr.equals("fixed") ) //check for "<fixed>".
                    {
                        //store range type.
                        rangeType = "fixed";

                        //store "fixedValue".
                        fixedValue = wrapPrimitive(eleValStr);

                    }else if( eleStr.equals("enum") ) //check for "<enum>".
                    {
                        //initialize the table if required.
                        if( enums == null )
                        {
                            enums = new ArrayList();
                        }//if

                        //store range type.
                        rangeType = "enumerationOfValues";

                        //wrap value.
                        Object newEnum = wrapPrimitive(eleValStr);

                        //store in "enums" list.
                        enums.add( newEnum );

                    }else
                    {
                        //shouldn't get here
                        String rsn = "Unknown child element type in <primitive> mark-up in\n"
                        			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

                        System.err.println( "\n" + rsn + "\n" );

                        throw ( new IOException(rsn) );

                    }//if/else

                }//for

            }else
            {
            	//
                //zero child elements. ok.
                //

            }//if/else

        }//constructor


        /**
        *   This function will return a wrapped version of the primitive type
        *   represented by the given String.
        *
        *   @param value    		The value of a primitive type as a String.
        *   @return rtn     		The wrapped primitive value.
        *	@exception IOException	error.
        */
        private Object wrapPrimitive(String value)throws IOException
        {
            Object rtn = null;

            //null check
            if( value == null )
            {
                return (rtn);
            }//if


            //
            //use the base type of this primitive to return the correct primitive wrapper.
            //
            if( base.equals("byte") )
            {
                rtn  = new Byte( value );

            }else if( base.equals("char16") )
            {
                rtn = new Character( value.charAt(0) );

            }else if( base.equals("char") )
            {
                rtn = new Character( value.charAt(0) );

            }else if( base.equals("boolean") )
            {
                rtn = new Boolean(value);

            }else if( base.equals("int") )
            {
                rtn = new Integer(value);

            }else if( base.equals("short") )
            {
                rtn = new Short(value);

            }else if( base.equals("long") )
            {
                rtn = new Long(value);

            }else if( base.equals("float") )
            {
                rtn = new Float(value);

            }else if( base.equals("double") )
            {
                rtn = new Double(value);
            }else
            {
                //shouldn't get here.
                String rsn = "Unknown <primitive> base type in\n"
                	+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

                System.err.println( "\n" + rsn + "\n" );

                throw ( new IOException(rsn) );

            }//if/else

            return rtn;

        }//end 'wrapPrimitive' function


        /**
		*	@return rtn		The "describe" value.
		*/
		public String getDescribe()
		{
			String rtn = this.describe;
			return (rtn);
		}//end 'getDescribe' function.

        /**
        *   @return rtn     The "minValue" stored in a primitive wrapper.
        */
        public Object getMinValue()
        {
            Object rtn = minValue;
            return (rtn);
        }//end 'getMinValue' function

        /**
        *   @return rtn     The "maxValue" stored in a primitive wrapper.
        */
        public Object getMaxValue()
        {
            Object rtn = maxValue;
            return (rtn);
        }//end 'getMaxValue' function

        /**
        *   @return rtn     The "fixedValue" stored in a primitive wrapper.
        */
        public Object getFixedValue()
        {
            Object rtn = fixedValue;
            return (rtn);
        }//end 'getFixedValue' function

        /**
        *   @return rtn     The base type of this primitive.
        */
        public String getBaseType()
        {
            String rtn = base;
            return (rtn);
        }//end 'getBaseType' function

        /**
        *   @return rtn     The "alias" attribute for this primitive.
        */
        public String getAlias()
        {
            String rtn = alias;
            return (rtn);
        }//end 'getAlias' function.

        /**
        *   @return rtn     The range type for this primitive.
        */
        public String getRangeType()
        {
            String rtn = rangeType;
            return (rtn);
        }//end 'getRangeType' function.

        /**
        *   @return rtn     The "enums" list with each value stored in a primitive wrapper.
        */
        public List getEnums()
        {
            List rtn = enums;
            return (rtn);
        }//end 'getEnums' function

    }//inner class


    //
    //new inner class for "<complex>" elements.
    //this will store all data about a new complex type definition.
    //
    class Complex
    {
        /**
        *   The unique "alias" name of this complex type.
        */
        String alias = "";

        /**
        *   The "name" for this complex type.
        */
        String name = "";

        /**
         *	The "base" for this complex type.
         */
		String base = "object";

        /**
        *   A table of "Field" objects which represent all the fields in this complex type.
        *   The name of the field will be used as the key.
        */
        Hashtable fields = new Hashtable();

        /**
         *	Value of the "describe" element.
         */
		String describe = "";

        /**
        *
        *   @param complexElement       The "<complex>" SDOM Element.
        *	@exception	IOException		error.
        */
        public Complex(com.scapatech.sdom.Element complexElement)throws IOException
        {
            //
            //set the "alias" for this complex type.
            //
            this.alias = Application.getAttributeValue( complexElement, "alias" );
            if( alias.equals("") ) //if 'alias' attribute is empty.
            {
            	String rsn = "No 'alias' attribute in <complex> mark-up in\n"
                        			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

            	System.err.println( "\n" + rsn + "\n" );

            	throw ( new IOException(rsn) );
            }//if

            //
            //set the "name" for this complex type.
            //
            this.name = Application.getAttributeValue( complexElement, "name" );


            //
            //set the "base" for this complex type.
            //
            this.base = Application.getAttributeValue( complexElement, "base" );
            if( this.base.equals("") ) //if 'base' is empty.
            {
            	//
            	//<complex alias="object"> should have an empty 'base'.
            	//
            	if(!alias.equals("object"))
            	{
	            	//
	            	//set to the default "object".
	            	//
	            	this.base = "object";
	            }//if.

            }
            else if( this.base.equals("string") ) //allow a "string" base (no child elements allowed).
            {
            	//
            	//allow a complex type to have a base type "string".
            	//this is the same as the old "<context name"XXX" base="string">"
            	//


            	//
            	//therefore the complex type element cannot have any child elements.
            	//
            	if( complexElement.hasChildren() )
            	{
            		com.scapatech.sdom.Element desc = complexElement.getFirstChild();

            		if( !(desc.getQName().getLocalName().equals("describe"))
            			||
            			(complexElement.getChildCount() > 1)
            		  )
            		{
	            		String fu = this.name;

		            	if(fu.equals(""))
		            	{
		            		fu = this.alias;
		            	}//if

	            		String rsn = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
		            				 + "contains <complex> mark-up \"" + fu + "\" that has a 'base' attribute\n"
		            				 + "\"string\" and therefore the <complex> element cannot have any child elements\n"
		            				 + "other than one <describe> element.";

		            	System.err.println( "\n" + rsn + "\n" );

		            	throw ( new IOException(rsn) );
		            }//if.

            	}//if

            }
            else if( this.base.equals("opaque") ) //allow "opaque" base (no child elements allowed).
            {
            	//
            	//if the base is "opaque" then there should be no child "<field>" elements.
            	//
            	if( complexElement.hasChildren() )
            	{
            		com.scapatech.sdom.Element desc = complexElement.getFirstChild();

            		if( !(desc.getQName().getLocalName().equals("describe"))
            			||
            			(complexElement.getChildCount() > 1)
            		  )
            		{
	            		String fu = this.name;

		            	if(fu.equals(""))
		            	{
		            		fu = this.alias;
		            	}//if

	            		String rsn = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
		            				 + "contains <complex> mark-up \"" + fu + "\" that has a 'base' attribute\n"
		            				 + "\"opaque\" and therefore the <complex> element cannot have any child <field> elements.";

		            	System.err.println( "\n" + rsn + "\n" );

		            	throw ( new IOException(rsn) );
		            }//if.
            	}//if

            }
            else if( this.base.equals("object") ) //allow "object" base.
            {
            	//
            	//allow "object" base type.
            	//
            }
            else //unknown/bad base type (this includes "block")
            {
	        	//
	        	//as complex types cannot extend other complex types the only valid
	        	//'base' type currently supported are handled above.
	        	//

	        	String fu = this.name;

	        	if(fu.equals(""))
	        	{
	        		fu = this.alias;
	        	}//if

	        	String rsn = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
	        				 + "contains <complex> mark-up \"" + fu + "\" that has a 'base' attribute \"" + this.base + "\"\n"
	        				 + "which is not valid. The valid base types are \"object\", \"string\", or \"opaque\".";

	        	System.err.println( "\n" + rsn + "\n" );

	        	throw ( new IOException(rsn) );

			}//if/else



            //this list will store all the reserved field names.
			ArrayList badFieldNames = new ArrayList();

	        //this is a list of all the elements defined in the "etc/system/usecase.dtd".
	        String[] badNames = {"describe","usecase","declare","execute",
	        					 "group","picker","fixed","index",
	        					 "uniform","parameter","sampled","variant",
	        					 "call","data","in","out",
	        					 "wait","mark","timer","embed",
	        					 "string","unique","calculation","operator",
	        					 "item","information","identifier","special"};

	        for(int a=0; a<badNames.length; ++a)
	        {
	        	if(!badFieldNames.contains(badNames[a]))
	        	{
	        		badFieldNames.add(badNames[a]);
	        	}//if.
	        }//for.




            List complexList = complexElement.getChildren();
            if( complexList != null )
            {
                for(int a=0; a<complexList.size(); ++a)
                {
                    com.scapatech.sdom.Element kid = (com.scapatech.sdom.Element)complexList.get(a);
                    com.scapatech.sdom.QName kidQ = kid.getQName();
                    String kidStr = kidQ.getLocalName();
                    if( kidStr.equals("field") ) //check for "<field>".
                    {
                        //create a new "Field". add to "fields". continue.
                        String tempName = Application.getAttributeValue( kid, "name" );
                        String tempType = Application.getAttributeValue(kid,"type");

                        //
                        //	(a): check that the 'name' is not empty.
                        //
						if( tempName.equals("") )
						{
							//
							//empty 'name' attribute.
							//
							String fu = this.name;
			            	if(fu.equals(""))
			            	{
			            		fu = this.alias;
			            	}//if
							String err_msg = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
										   + "contains <complex> mark-up \"" + fu + "\" that has a <field> with an empty\n"
										   + "'name' attribute.";

							System.err.println( "\n" + err_msg + "\n" );

							throw ( new IOException(err_msg) );

						}//if

						//
						//	(b): ensure the name of the field does not conflict with any of the
						//		 reserved names.
						//
						if(badFieldNames.contains(tempName))
						{
							String fu = this.name;
			            	if(fu.equals(""))
			            	{
			            		fu = this.alias;
			            	}//if

							String err_msg = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
										   + "contains <complex> mark-up \"" + fu + "\" that has a <field> with a\n"
										   + "'name' attribute \"" + tempName + "\" that is not valid.";

							System.err.println( "\n" + err_msg + "\n" );

							throw ( new IOException(err_msg) );
						}//if.

						//
						//	(c): ensure that the field type is not "object".
						//
						if(tempType.equals("object"))
						{
							String fu = this.name;
			            	if(fu.equals(""))
			            	{
			            		fu = this.alias;
			            	}//if

							String err_msg = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
										   + "contains <complex> mark-up \"" + fu + "\" that has a <field> \"" + tempName + "\" with a\n"
										   + "'type' attribute \"" + tempType + "\" that is not valid.";

							System.err.println( "\n" + err_msg + "\n" );

							throw ( new IOException(err_msg) );
						}//if.

                        //
                        //	(d): check that the field name is unique with respect to this complex type.
                        //
                        if( fields.containsKey(tempName) )
                        {
                        	//
                        	//not unique so throw an exception.
                        	//
                        	String tmpName = name;
                        	if( tmpName.equals("") )
                        	{
                        		tmpName = alias;
                        	}//if

                        	String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                        				  + "contains a duplicate <field> 'name' attribute \"" + tempName + "\"\n"
                        				  + "in <complex> mark-up \"" + tmpName + "\".";

							System.err.println( "\n" + reason + "\n");

                        	throw ( new IOException(reason) );
                        }//if

                        //
                        //	(e): check that the field name is unique with respect to ALL complex type.
                        //
                        if(allFieldNames.contains(tempName))
                        {
                        	//
                        	//not unique so throw an exception.
                        	//
                        	String tmpName = name;
                        	if( tmpName.equals("") )
                        	{
                        		tmpName = alias;
                        	}//if

                        	String reason = "The \"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\"\n"
                        				  + "contains a duplicate <field> 'name' attribute \"" + tempName + "\"\n"
                        				  + "in <complex> mark-up \"" + tmpName + "\".";

							System.err.println( "\n" + reason + "\n");

                        	throw ( new IOException(reason) );
                        }//if.


                        //
                        //field is valid.
                        //
                        Field tempField = new Field( kid );

                        //
                        //add to table and list.
                        //
                        fields.put( tempName, tempField );
                        allFieldNames.add(tempName);
                    }
                    else if(kidStr.equals("describe"))
                    {
                    	com.scapatech.sdom.ElmtVal descVal = kid.getElmtVal();
                    	if(descVal != null)
                    	{
                    		this.describe = descVal.getValueString();
                    	}//if.
                    }
                    else
                    {
                        //shouldn't get here
                        String rsn = "Unknown child element type in <complex> mark-up in\n"
                        			+ "\"" + Utilities.stdPath("applications\\" + app_name + "\\application.xml") + "\".";

                        System.err.println( "\n" + rsn + "\n" );

                        throw ( new IOException(rsn) );

                    }//if/else.

                }//for

            }else
            {
                //
                //'<complex>' types don't need to have child elements.
                //

            }//if/else


            //
            //if the name/alias is "object"/"string"/"opaque" set the base to "".
            //
            if(
            	this.alias.equals("object")
            	||
            	this.alias.equals("opaque")
            	||
            	this.alias.equals("string")
              )
            {
            	//
            	//set the base to "" for completeness.
            	//
            	this.base = "";
            }//if.

        }//constructor


        /**
         *	@return rtn		The "describe" value.
         */
         public String getDescribe()
         {
         	String rtn = this.describe;
         	return (rtn);
         }//if.

        /**
        *   @return rtn     The "alias" name.
        */
        public String getComplexAlias()
        {
            String rtn = this.alias;
            return (rtn);
        }//end 'getComplexAlias' function.

        /**
        *   @return rtn     The "name" name.
        */
        public String getComplexName()
        {
            String rtn = this.name;
            return (rtn);
        }//end 'getComplexName' function.

        /**
        *   @return rtn     The "base" name.
        */
        public String getBase()
        {
            String rtn = this.base;
            return (rtn);
        }//end 'getBase' function.

        /**
        *   @return rtn     The table of "Field" objects.
        */
        public Hashtable getComplexFields()
        {
            Hashtable rtn = this.fields;
            return (rtn);
        }//end 'getComplexFields' function.


        public void externaliseStrings(StringBuffer buffer, String connectorName)
	    {
	    	buffer.append("\n" + connectorName + ".complex." + alias + " = " + alias);
	    }

    }//inner class


    //
    //new inner class for "<field>" elements.
    //this will store all data about a new field type definition.
    //
    class Field
    {
        /**
        *   The unique "name" of this field.
        */
        String name = "";

        /**
        *   The "type" of this field.
        *   This can be any other defined complex type, any of the primitive types,
        *   or any of the pre-defined complex types: "string", "object", "block", "opaque".
        */
        String type = "";

        /**
        *   The boolean value of "write".
        *   This determines if an instance of the complex type (that this field is from)
        *   can change this field value.
        */
        boolean write = false;

        /**
        *   The boolean value of "compulsory".
        *   A value of true signals that this field must appear in a serialization of
        *   the complex type (that this field is from).
        */
        boolean compulsory = false;


        /**
        *   @param fieldElement     The "<field>" SDOM Element.
        */
        public Field(com.scapatech.sdom.Element fieldElement)
        {
            String temp1 = Application.getAttributeValue( fieldElement, "name" );
            String temp2 = Application.getAttributeValue( fieldElement, "type" );
            String temp3 = Application.getAttributeValue( fieldElement, "write" );
            String temp4 = Application.getAttributeValue( fieldElement, "compulsory" );

            //
            //set the "name" of this field.
            //
            this.name = temp1;

            //
            //set the type of this field.
            //
            this.type = temp2;

            //
            //set the value of "write".
            //
            if( temp3.equals("true") )
            {
                this.write = true;
            }else
            {
                this.write = false;
            }//if/else

            //
            //set the value of "write".
            //
            if( temp4.equals("true") )
            {
                this.compulsory = true;
            }else
            {
                this.compulsory = false;
            }//if/else

        }//constructor


        /**
        *   @return rtn     The "name" of this field.
        */
        public String getFieldName()
        {
            String rtn = this.name;
            return (rtn);
        }//end 'getFieldName' function

        /**
        *   @return rtn     The "type" of this field.
        */
        public String getFieldType()
        {
            String rtn = this.type;
            return (rtn);
        }//end 'getFieldType' function

        /**
        *   @return rtn     The "write" value of this field.
        */
        public boolean getFieldWrite()
        {
            boolean rtn = this.write;
            return (rtn);
        }//end 'getFieldWrite' function

        /**
        *   @return rtn     The "compulsory" value of this field.
        */
        public boolean getFieldCompulsory()
        {
            boolean rtn = this.compulsory;
            return (rtn);
        }//end 'getFieldCompulsory' function

    }//inner class

    public void externaliseStrings(StringBuffer buffer)
    {
    	buffer.append("#-------------- " + getShortName() + " Application XML ----------------------------------------------------------\n");

    	buffer.append("\n" + getShortName() + ".describe = " + description + "\n");

    	for (int i=0; i<invokers.size(); i++)
    	{
    		if (i==0)
    			buffer.append("\n# " + getShortName() + " Invokers ----------------------------------");

    		((Invoker)invokers.get(i)).externaliseStrings(buffer, getShortName());

    		if (i==invokers.size()-1)
    			buffer.append("\n");
    	}

    	for (int i=0; i<invokers2.size(); i++)
    	{
    		if (i==0)
    			buffer.append("\n# " + getShortName() + " Invokers2 ---------------------------------");

    		((Invoker2)invokers2.get(i)).externaliseStrings(buffer, getShortName());

    		if (i==invokers2.size()-1)
    			buffer.append("\n");
    	}

		Enumeration keys = complexTypes.keys();
		boolean first = true;
		while (keys.hasMoreElements())
		{
    		if (first)
    		{
    			buffer.append("\n# " + getShortName() + " Complex Types ---------------------------------");
    			first = false;
    		}

    		Object key = keys.nextElement();

    		if (!baseTypes.contains(key) && !baseComplexTypes.contains(key))
    			((Complex)complexTypes.get(key)).externaliseStrings(buffer, getShortName());

    		if (!keys.hasMoreElements())
    			buffer.append("\n");
		}

    	ArrayList procedureNames = getProcedureNames();
    	for (int i=0; i<procedureNames.size(); i++)
    	{
    		if (i==0)
    			buffer.append("\n# " + getShortName() + " Procedures ---------------------------------");

    		((Procedure)procedures.get((String)procedureNames.get(i))).externaliseStrings(buffer);

    		if (i==procedureNames.size()-1)
    			buffer.append("\n");
    	}
    }

    public String getNLSConnectorDescriptionKey()
    {
    	return getShortName() + ".describe";
    }

    public String getNLSInvokerNameKey(String invokerName)
    {
    	return getShortName() + ".invoker." + Utilities.removeSpaces(invokerName);
    }

    public String getNLSInvokerDescriptionKey(String invokerName)
    {
    	return getShortName() + ".invoker." + Utilities.removeSpaces(invokerName) + ".describe";
    }

    public String getNLSInvoker2NameKey(String invoker2Name)
    {
    	return getShortName() + ".invoker2." + Utilities.removeSpaces(invoker2Name);
    }

    public String getNLSInvoker2DescriptionKey(String invoker2Name)
    {
    	return getShortName() + ".invoker2." + Utilities.removeSpaces(invoker2Name) + ".describe";
    }

    public String getNLSTypeKey(String type)
	{
		if (baseTypes.contains(type))
			return "engine.basetype." + type;
		if (baseComplexTypes.contains(type))
			return "engine.basetype." + type;
		else
			return getShortName() + ".complex." + type;
	}

    public String getNLSProcedureKey(String procedureName)
    {
    	return getShortName() + ".procedure." + procedureName;
    }

    public String getNLSDataKey(String procedureName, String argumentDescription)
    {
    	return getNLSProcedureKey(procedureName) + "." + ((Procedure)procedures.get(procedureName)).getNLSDataKey(argumentDescription);
    }
    
	public static Application[] getAllApplications() throws DocumentHelperException
	{
		String[] applicationNames = new File(Utilities.stdPath("applications")).list();
		
		ArrayList<Application> applications = new ArrayList<Application>();

		if (applicationNames != null )
			for (int i=0; i<applicationNames.length; i++)
				if (!applicationNames[i].equals("CVS"))
					try
					{
						applications.add(new Application(applicationNames[i]));
					}
					catch (Exception e){}
		
		return applications.toArray(new Application[applications.size()]);
	}
}

