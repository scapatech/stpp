package com.scapatech.controller.testruntimemodel;


import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;

import org.w3c.dom.Document;

import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.timers.SSTimer;
import com.scapatech.utils.application.Application;

/**
 * <code>XMLHolder</code> takes a task file in XML format and compiles it into sea
 * (Scapa Engine Assembler) fragments which can then be assembled into a broader
 * engine program used to program the runtime engine.
 *
 * A task file is also compiled by XMLHolder when it is added to an open
 * <code>Project</code> or when it forms part of a <code>Project</code> which is
 * being opened. This is so that certain properties embedded within the task file
 * can be represented in the TestBench gui, specifically the total wait time embedded
 * within the task's call sequence, as well as information about the application
 * connector whose use the task describes.
 */
public class XMLHolder extends Holder
{
	public static final String SCAPA_ENC_TYPE = "SCAPA_ENCRYPTED";
	public static final String CONTROLLER_PWD_TYPE = "CONTROLLER_PWD";
	
	//private static boolean TRACE_EXECUTION_HISTORY = false;
	//private static boolean TRACE_EXECUTION_HISTORY_API_CALLS = false;

	private boolean TRACE_EXECUTION_HISTORY_PICKER_INDICES = false;
	private boolean TRACE_EXECUTION_HISTORY_PICKER_VALUES = false;
	private boolean TRACE_EXECUTION_HISTORY_APIS = false;

    // The modality whose underlying .task file is to be compiled
    private Modality modality;

    // The name of the modality whose underlying .task file is to be compiled
    private String name;

    // The full path name of the underlying .task file
    private String taskPath;

    //
    //  markBuffer refers to the StringBuffer (initialise, execute or finalise) to
    //  which lassie lines are appended. Valid <mark> elements within the usecase
    //  'increment' the markBuffer as they are encountered during traversal
    //
    private StringBuffer markBuffer = null;

    // Hash table for <group> and <parameter> elements summary data
    private Hashtable<String, Group> groupHash = new Hashtable<String, Group>();
    private Hashtable<String, Parameter> parameterHash = new Hashtable<String, Parameter>();

    /*  Prior to creating the sea code to make an application call, sea code may need to be written
        which concatenates various fragments of a String argument to that call to form a single String
        argument. These fragments are concatenated into a temporary String buffer. It may be the case,
        however, that a single application call may require more than one String argument which needs
        to be concatenated, therefore we need to keep track of the maximum number of temporary String
        buffers which need to be declared. tempStringCount keeps track of the number of String buffers
        required for each application call, and maxStringCount holds the maximum value that
        tempStringCount ever reaches, so that sufficient String buffers can be declared.
        Also, in order that these String buffers are declared to be of sufficient size, tempStringLength
        keeps track of the maximum necessary size for each call argument, and maxStringLength holds
        the maximum size that tempStringLength ever reaches. Then all String buffers are declared to
        be of size maxStringLength. */
    private int tempStringCount = 0;
    private int maxStringCount = 0;
    private int tempStringLength = 0;
    private int maxStringLength = 0;

	//
	//MT STRING FIX
	//
    private ArrayList<Integer> m_string_sequence_list = null;

    //
    // autoresonates is set to true if the <application> element in the application document
    // has the autoresonate attribute set to true.  This affects the generation of some
    // parts of the lassie, most especially in that an extra few ints are passed down into each
    // wrapper call
    //
    private boolean autoresonates = false;

    private Application application;
    private String applicationDescription;
    private String applicationImage;

    private int thinkTime;

   /*
    *   This stores the name of an application.xml other than that in the default directory.
    */
    private String appxml = "";

   /*
    *   This stores the verison of the TaskLanguage.
    */
    private String baseVersion = "";

    /**
    *   This stores the connector version for this .task.
    */
    private String connectorVersion = "";

    /**
     *	This will store a list of 'String's for any parameterised "<wait>"s
     *	of type 'human'.
     */
	private ArrayList<String> parameterisedHumanWaits = new ArrayList<String>();

    /**
     *	This will store a list of 'String's for any parameterised "<wait>"s
     *	of any type.
     */
	private ArrayList<String> parameterisedWaits = new ArrayList<String>();

	/**
	 *	This will be set to true if the <execute> section of a .task contains
	 *	no parameterised wait times. It prevents 'junk' SEA code being generated
	 *	if the <execute> doesn't contain any parameterised waits.
	 */
	private boolean paramWaits = false;

	/**
	 *	This will be set to true if any human wait times are found in the usecase.
	 */
	private boolean containsHumanWait = false;

	/**
	 *	This keeps track of the number of complex types creates in the SEA.
	 *	It is needed to generate unique variable names (unless it is parameterised).
	 */
	private int complexTypeCount = 0;

	/**
	 *	This keeps track of the object based complex types that appear
	 *	in the usecase. The 4 standard complex types will not be in this list.
	 */
	private ArrayList<String> objectComplexTypeList = new ArrayList<String>();

	/**
	*	These will be used by the 'buildComplexType()' function.
	*/
    private int buildComplexCount = 0;

    /**
     *	This will be used by the 'buildComplexType()' function to write to either the
     *	execute or initialise StringBuffer.
     */
    private StringBuffer buffy = null;

    private String complexParent = "";
    
    private String encryptor = "";
    private boolean containsEncryptedParameters = false;


    /**
     * Constructor
     *
     * @param modality 		The <code>Modality</code> whose underlying .task file is to be compiled
     */
    public XMLHolder(Modality modality, boolean logPickerIndices, boolean logParameterValues, boolean logApiCalls)
    {
        this.modality = modality;
		
        TRACE_EXECUTION_HISTORY_PICKER_INDICES = logPickerIndices;
		TRACE_EXECUTION_HISTORY_PICKER_VALUES = logParameterValues;
		TRACE_EXECUTION_HISTORY_APIS = logApiCalls;

		//
		//MT STRING FIX
		//
		m_string_sequence_list = new ArrayList<Integer>();
    }

	private String getThinClientHandleParameter(com.scapatech.sdom.XMLDoc sdomUsecase) throws CompileException 
	{
		String methodDesc = getClass().getSimpleName() + "::getThinClientHandleParemeter";
				
		com.scapatech.sdom.Element root = sdomUsecase.getDocumentElement();
		com.scapatech.sdom.Element executeEle = null;
		List tempList = root.getChildren();

		if( tempList == null )
		{
			String rsn = name + ".task contains <usecase> element with zero child tags.";

			modality.error(methodDesc, rsn);

			throw new CompileException(rsn);
		}

		for(int a=0; a<tempList.size(); ++a)
		{
			com.scapatech.sdom.Element child = (com.scapatech.sdom.Element)tempList.get(a);
			com.scapatech.sdom.QName childQ = child.getQName();
			String childStr = childQ.getLocalName();
			if( childStr.equals("execute") )//check for "<execute>"
			{
				//store and break.
				executeEle = child;
				break;
			}
		}

		List executeKidList = executeEle.getChildren();
		if(executeKidList == null)
		{
			//
			//nothing to do.
			//
			return null;
		}

		String tcparam = null;

		for (int i = 0; i < executeKidList.size(); i++) 
		{
			com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)executeKidList.get(i);
			String tagName = element.getQName().getLocalName();

			if (tagName.equals("call")) //"<call>"
			{
				List allList = element.getChildren();
				List arguList = new ArrayList();
				if( allList != null )//<call> tag may have zero children.
				{
					for(int a=0; a<allList.size(); ++a)
					{
						com.scapatech.sdom.Element dataEle = (com.scapatech.sdom.Element)allList.get(a);
						String eleStr = dataEle.getQName().getLocalName();
						if( eleStr.equals("data") )//check for "<data>"
						{
							List dataKids = dataEle.getChildren();
							com.scapatech.sdom.Element inEle = null;
							com.scapatech.sdom.Element outEle = null;

							//
							//if "<data>" has child elements.
							//
							if( dataKids != null )
							{
								for(int x=0; x<dataKids.size(); ++x )
								{
									com.scapatech.sdom.Element dataChild = (com.scapatech.sdom.Element)dataKids.get(x);

									if( dataChild.getQName().getLocalName().equals("in") )
									{
										inEle = dataChild;
										tcparam = Application.getAttributeValue( dataChild, "parameter" );
									}
								}
							}
						}
					}
				}
			}
		}

		return tcparam;
	}

    /**
     *  Compile a specified .task file
     *
     *  @param name                     The name of the modality
     *  @param source                   The full path name of a .task file
     *  @exception CompileException     error.
     */
    public void compile(String name, String source) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compile";
    	
        this.name = name;

        taskPath = source;

        //
        // Fetch the task file as an sdom Document
        //
        com.scapatech.sdom.task.TaskDoc sdomUsecase = fetchScapaDocumentFromString(source);

        //
        // Get the name of the application connector from the task Document
        //
        com.scapatech.sdom.Element rootElement = sdomUsecase.getDocumentElement();
        String applicationName = Application.getAttributeValue( rootElement, "application" );

		//
		// Create a java wrapper around the the application.xml file which describes the
        // application a case of whose use the task file describes
        //
     	try
     	{
        	application = new Application(applicationName);
        	
        	if (application.getParentConnector() != null)
        		application = new Application(application.getParentConnector());
     	}
     	catch (Exception e)
     	{
     		throw new CompileException(e.getMessage());
     	}

        // Get the application description from the application.xml
        applicationDescription = application.getDescription();

        // Get the application image from the application xml
        applicationImage = application.getImage();

        this.appxml = Application.getAttributeValue( rootElement, "appxml" );
        this.baseVersion = Application.getAttributeValue( rootElement, "baseVersion" );
        this.connectorVersion = Application.getAttributeValue( rootElement, "connectorVersion" );
        this.encryptor = Application.getAttributeValue( rootElement, "encryptor" );


    	//
    	// We have to find out if the application has autoresonate abilities.  If it
    	// does, this affects the lassie generation
    	//
    	autoresonates = application.getAutoresonate();

        //
        // this is for any application which has autoresonation
        //
        if( autoresonates )
        {
        	//
        	//this will appear just after the "! BEGIN INSERT EXECUTE" in the
        	//generated SEA file
        	//
        	execute.append( LINE_TERM + "fetch %autoresonate, %extra_autoresonate;" + LINE_TERM );
        	execute.append( LINE_TERM + "fetch %bandwidth, %extra_bandwidth;" + LINE_TERM );
        	execute.append( LINE_TERM + "fetch %wait_multiplier, %extra_wait_multiplier;" + LINE_TERM );

        	// Debug statement to check that extra wrapper data has been set correctly by TestBench
        	//@@DEBUG
			//execute.append("debug string \"autoresonate variable = \" %extra_autoresonate;" + LINE_TERM );
			//execute.append("debug string \"bandwidth variable = \" %extra_bandwidth;" + LINE_TERM );
			//execute.append("debug string \"wait_multiplier variable = \" %extra_wait_multiplier;" + LINE_TERM );
			//execute.append("debug string \"task seq picker variable ID = \" %task_seq_picker;" + LINE_TERM );

        }//if

		if( autoresonates )
		{
			//SPECIAL THIN CLIENT HACK
			//lets the thin client connector block an engine thread to make sure that
			//session doesn't get called again

			//call %tmp, ::ThinClientListener, %v30.P0, %extra_autoresonate, %extra_bandwidth, %extra_wait_multiplier, %task_seq_picker;

			try
			{
				String param = getThinClientHandleParameter(sdomUsecase);
				if (param != null)
				{
					execute.append( LINE_TERM + "call %tmp, ::"+application.getShortName().toLowerCase()+"SPECIALBLOCK, %"+name+"."+param+";" );
					execute.append( LINE_TERM + "jump :SPECIALBLOCK_SKIP, %tmp;" );
				}
			}
			catch (Throwable t)
			{
				modality.warning(methodDesc, "Unexpected exception compiling ThinClient special blocking call", t);
			}
		}

        //
    	//this will appear just after (after the above sometimes) the "! BEGIN INSERT EXECUTE" in the
    	//generated SEA file.
    	//
//        if (TRACE_EXECUTION_HISTORY) {
//	        execute.append( LINE_TERM + "trace %%%HYADES_TYPED_EVENT, %myindex, string \""+modality.getNiceName()+"\", string \""+modality.getNiceName()+"\", string \"start\"; " + LINE_TERM );
 //       }

		//
		// this is for any application which has autoresonation, it means the values of the autoresonation variables are traced
		// and can be shown in performance statistics
		//

 		if( autoresonates ) 
			execute.append( LINE_TERM + "trace string \"THIN_CLIENT\", %extra_autoresonate, %extra_bandwidth, %extra_wait_multiplier; ! Trace Thin Client values" + LINE_TERM );


        execute.append( LINE_TERM + "trace; ! START TASK (void)" + LINE_TERM );

        //
        // prepare usecase, mark and wait elements
        //   prepareUsecase(usecase);
        //
        prepareUsecase(sdomUsecase);

        // insert the usual failure counter reset
        execute.append("null %" + name + ".fail;");
        initialise.append("null %" + name + ".fail;");
        finalise.append("null %" + name + ".fail;");

        compileDeclare(sdomUsecase);

        compileExecute(sdomUsecase);

        //
        // if there are any complex types (with base type "object") contained in the usecase
        // we need to mark the procedure "__createComplex" as having been called
        // even if it doesn't appear in the usecase directly because it is required to create
        // complex types.
        //
        // this needs to be done after the 'compileExecute()' call so that it is known
        // if there are any complex types in the usecase.
        //

        //
        //if any object based complex types are contained in the ".task".
        //
        if( objectComplexTypeList.size() != 0 )
        {
        	//
        	//check that the procedure is defiend in the application.xml.
        	//
        	if( !application.containsProcedure("__createComplex") )
        	{
        		//
        		//build a string with all the non-opaque based complex types.
        		//
        		String nonOCT = "";
        		short t = 0;
        		for(int a=0; a<objectComplexTypeList.size(); ++a)
        		{
        			++t;

        			nonOCT += "\"" + objectComplexTypeList.get(a) + "\"";

        			if( a==(objectComplexTypeList.size()-1) )
        			{
        				nonOCT += ".";
        			}
        			else
        			{
        				nonOCT += ", ";
        			}//if/else.

        			if(t==3)
        			{
        				nonOCT += "\n"; //append a new line for every 3 iterations.
        				t=0;
        			}//if.

        		}//for.

        		String reason = name + ".task:\n"
        					+ "Procedure \"__createComplex\" not defined in application.xml.\n"
        					+ "This is required to build the following complex types:\n"
        					+ nonOCT + "\n"
        					+ "If the type does not need to be built by \"__createComplex\"\n"
        					+ "change the base type for the complex type definition in the\n"
        					+ "application.xml from \"object\" to \"opaque\".";

				modality.error(methodDesc, reason);

        		throw ( new CompileException(reason) );
        	}

        	//
        	//boolean indicating if '<procedure>' has 'foreground' attribute set to 'true'.
        	//
        	boolean forBool = application.referProcedure("__createComplex");

        	//
        	//set whether the modality makes calls to foreground procedures or not.
        	//
	        if (modality.getForeground() == false)
	            modality.setForeground(forBool);
        }

        // append the usual failure counter to the register table
        variables.append(LINE_TERM + ".register " + name + ".fail int");

        // insert the component and procedures into the environment
        environment.append(application.getEnvironment());

        // append the tempString variables
        variables.append(LINE_TERM + ".register " + name + ".tmp int");

        for (int i=0; i<maxStringCount; i++)
        {
        	//
			//MT STRING FIX
			//
        	Integer int_obj = m_string_sequence_list.get(i);

        	//new "tempString" SEA code.
        	variables.append(LINE_TERM + ".register " + name + ".tempString" + (i+1) + " string " + (1 + int_obj.intValue()));

        	//old "tempString" SEA code.
            //variables.append(LINE_TERM + ".register " + name + ".tempString" + (i+1) + " string " + (1 + maxStringLength));
        }//for

        variables.append(LINE_TERM + ".register " + name + ".tmpf float");

        //
        // need these for calculating "<wait>" elements with 'type' attribute 'human'.
        //
        if(
			paramWaits 		  //if there are parameterised waits of either kind.
			||				  //OR
			containsHumanWait //if there are any human waits.
		  )
		{
	        String comment = LINE_TERM + "! These variables are used for HUMAN wait time calculations";
	        variables.append( LINE_TERM + comment + LINE_TERM
	        							+ ".register " + name + ".tmpfloat2 float");
	        variables.append( LINE_TERM + ".register " + name + ".tmpinthuman int");
	        variables.append( LINE_TERM + ".register " + name + ".tmpfloathuman float"
							+ LINE_TERM + "! End of HUMAN wait time variables");
    	}//if

        // Register the thinks and fails variables for each sub-sequence timer
        Enumeration e = modality.getTimerManager().getTimers().elements();
        if (e.hasMoreElements())
        {
            markBuffer.append(LINE_TERM + LINE_TERM + "!----------------------------------------");
            markBuffer.append(LINE_TERM + "! Register the thinks and fails variables for all sub-sequence timers");
            markBuffer.append(LINE_TERM + "!----------------------------------------" + LINE_TERM);
        }//if

        while (e.hasMoreElements())
        {
            SSTimer timer = (SSTimer)e.nextElement();

            variables.append(LINE_TERM + ".register " + name + ".timer" + timer.getIndex() + ".thinks int");
            variables.append(LINE_TERM + ".register " + name + ".timer" + timer.getIndex() + ".fails int");
        }//while

        initialise.append("copy %status, %" + name + ".fail;");
        execute.append("copy %status, %" + name + ".fail;");
        finalise.append("copy %status, %" + name + ".fail;");

        //
    	//this will appear just before the "! END INSERT EXECUTE" in the
    	//generated SEA file.
    	//
        execute.append( LINE_TERM + LINE_TERM + ".label end_of_execute" );
        execute.append( LINE_TERM + LINE_TERM + "trace %thinks, %status; ! END TASK (int, int)" );

//        if (TRACE_EXECUTION_HISTORY) {
//	        execute.append( LINE_TERM + "trace %%%HYADES_TYPED_EVENT, %myindex, string \""+modality.getNiceName()+"\", string \""+modality.getNiceName()+"\", string \"stop\"; " + LINE_TERM );
//        }

        if (autoresonates) {
        	execute.append( LINE_TERM + ".label SPECIALBLOCK_SKIP" + LINE_TERM);
        }

        environment.append(LINE_TERM);
        constants.append(LINE_TERM);
        variables.append(LINE_TERM);
        execute.append(LINE_TERM);
        initialise.append(LINE_TERM);
        finalise.append(LINE_TERM);
    }//function


    /**
     * Prepare the usecase for mark boundaries, wait time and sub-sequence timers.
     * This method ensures that the task contains one balanced mark pair, or
     * no mark pair at all, and that if there is a mark pair, that they are a
     * 'start' and 'finish' pair in that order.
     * It also accumulates the total wait time in the execute block of the
     * task so that all wait times may then be expressed as fractions of that
     * total so that when the user chooses to change the wait time at runtime
     * the new wait time is still disributed throughout the task in the same
     * way as the original wait time.
     * It also ensures that all <timer> elements form part of a valid start-finish
     * pair, and creates a Timer object for each of these pairs. The Timer objects
     * are placed in a Hashtable keyed on the element's name attribute, and each is
     * allocated a unique numeric identifier.
     *
     * @param usecase 				The task file as a SDOM XMLDoc.
     * @exception CompileException  error.
     */
    private void prepareUsecase(com.scapatech.sdom.XMLDoc sdomUsecase) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::prepareUsecase";
    	
        com.scapatech.sdom.Element root = sdomUsecase.getDocumentElement();
        List tempExecList = root.getChildren();

        //
        //zero child check.
        //
        if( tempExecList == null )
        {
        	String rsn = name + ".task:\n"
            		   + "contains <usecase> with zero child tags.";

        	modality.error(methodDesc, rsn);

            throw ( new CompileException( rsn ));
        }//if

        //
        //get the "<execute>" SDOM Element
        //
        com.scapatech.sdom.Element executeElement = null;

        for(int a=0; a<tempExecList.size(); ++a)
        {
            com.scapatech.sdom.Element ele = (com.scapatech.sdom.Element)tempExecList.get(a);
            com.scapatech.sdom.QName qName = ele.getQName();
            String eleStr = qName.getLocalName();
            if( eleStr.equals("execute") )//check for "execute"
            {
                //store "<element>" then break.
                executeElement = ele;
                break;
            }//if
        }//for

        //
        //no "<execute>" tag check.
        //
        if( executeElement == null )
        {
        	String rsn = name + ".task:\n"
            		   + "contains no <execute> tag.";

        	modality.error(methodDesc, rsn);

            throw ( new CompileException( rsn ));
        }//if


        //
        // get kids of "<execute>" tag
        //
        List execList = executeElement.getChildren();

        //
        // "<execute>" tag with zero child tags check.
        //
        if( execList == null )
        {
            //
            //nothing to do.
            //
			//ScapaPlugin.DBG.warning("completely empty execute list - inserting dummy wait");
       		addDummyWait();
            return;
        }//if

        String marker = null;
        boolean marked = false;

        // reset think time
        thinkTime = 0;
        int waitCount = 0;

        boolean waiter = false;

        //
        // this just initializes a couple of Hashtables in the SubSequenceTimerManager for this instance.
        //
        modality.getTimerManager().prepareToCompileTask();

        int timerCount = 0;
        
        ArrayList<String> offTimers = new ArrayList<String>();
        
        // Check to see if there are no marks (i.e. its all Main-Loop)
        
        boolean unmarked = true;
        for (int i=0; i<execList.size() && unmarked; i++)
        	if (((com.scapatech.sdom.Element)execList.get(i)).getQName().getLocalName().equals("mark"))
        		unmarked = false;

        //
        // Iterate through the SDOM Elements contained by the <execute> element of the task
        //
        for (int i = 0; i < execList.size(); i++)
        {
            //
            //get the SDOM Element from the list of children for the "<execute>" block
            //
            com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)execList.get(i);
            com.scapatech.sdom.QName qName = element.getQName();
            String qStr = qName.getLocalName();

            if( qStr.equals("mark") )//"<mark>" tag
            {
                // Ensure task contains a valid mark pair
                if (marked)
                {
                    // We have already encountered a valid mark pair and we simply ignore any others
                }
                else if (marker != null)
                {
                    //  We have already encountered a mark element of type 'start', therefore this one
                    //    must have the same name and be of type 'finish'

                    String attName = Application.getAttributeValue(element, "name");

                    if(! attName.equals(marker) )
                    {
                        throw new CompileException("Document contains multiple named markers");
                    }//if

                    String attType = Application.getAttributeValue(element, "type");

                    if(! attType.equals("finish") )
                    {
                        throw new CompileException("Final member of mark pair is not finish");
                    }//if

                    marked = true;
                }
                else
                {
                    //  This is the first mark element encountered and therefore must be of type 'start'

                    String attType = Application.getAttributeValue(element, "type");

                    if(! attType.equals("start") )
                    {
                        throw new CompileException("First member of mark pair is not start");
                    }//if

                    //  Encountering a valid mark 'start' element here means that any timer elements
                    //    encountered so far are illegal (timer elements can not appear in initialisation
                    //    section)
                    if (modality.getTimerManager().timersFoundAtCompilation())
                    {
                        throw new CompileException("Sub-sequence timers encountered in initialisation section");
                    }//if

                    // Store the mark element's name for later comparison with the 'finish' mark element
                    marker = Application.getAttributeValue(element, "name");

                    // reset think time
                    thinkTime = 0;
                }//if/else
            }

            else if ( qStr.equals("wait") )//"<wait>" tag
            {
                //  Accumulate wait time between mark pair, or throughout entire task if no
                //    marked pair exists

                if (! marked )
                {
                    String attType = Application.getAttributeValue(element, "type");

					//
					//is the wait parameterised.
					//
					String paramName = Application.getAttributeValue(element, "parameter");

                    if( !paramName.equals("") )
                    {
                    	waiter = true;
                    	
                    	// As of Build 88 we no longer support Parameterised Waits!
                    	throw new CompileException("Parameterised Waits not currently supported");
                    }

                    if ( attType.equals("human") )//human wait.
                    {
						containsHumanWait = true;

                    	waitCount++;

                    	//
                    	//if the "<wait>" is a parameter, add to the list.
                    	//
                    	if( !paramName.equals("") )
                    	{
                    		//
	                    	//yes. it is a parameterised human wait.
	                    	//

	                    	//
	                    	//allow duplicate entries to be added to this list.
	                    	//
	                    	parameterisedHumanWaits.add( paramName );

                    		//
                    		//check it is not already in the list as this list
                    		//should only contain unique entries.
                    		//
                    		if(!parameterisedWaits.contains(paramName))
							{
	                    		parameterisedWaits.add( paramName );
	                    	}//if.
                    	}//if

                    	//
                    	//only add 'duration' to 'thinkTime' if the wait is not
                    	//parameterised.
                    	//
                        else
                        {
	                        try
	                        {
	                            String durStr = Application.getAttributeValue(element, "duration");
	                            thinkTime += Integer.valueOf(durStr).intValue();
	                        }
	                        catch (NumberFormatException e)
	                        {
	                            throw new CompileException("Non-numerical wait duration");
	                        }//try/catch

	                     }//if/else

                    }
                    else //normal wait.
                    {
                    	if( !paramName.equals("") )
                    	{
                    		//
                    		//yes. it is a normal parameterised wait.
                    		//

                    		//
                    		//check it is not already in the list.
                    		//
                    		if(!parameterisedWaits.contains(paramName))
                    		{
                    			parameterisedWaits.add( paramName );
                    		}//if.
                    	}//if

					}//if/else
                }//if
            }
            else if ( qStr.equals("timer"))//"<timer>" tag
            {
                // Get 'name' and 'type' attributes from <timer> element
                String timerName = Application.getAttributeValue(element, "name");
                String timerType = Application.getAttributeValue(element, "type");
                String timerTimed = Application.getAttributeValue(element, "timed");
                
                boolean timed = timerTimed == null || timerTimed.length() == 0 || timerTimed.equalsIgnoreCase("true") || timerTimed.equalsIgnoreCase("yes");
                
                if (timed)
                	timed = unmarked || (marker != null && marked == false); // Force off any timers not in the task's main loop

                // Check we're not in the finalise section (where <timer> elements are illegal)
                /*
                if (marked)
                {
                    throw new CompileException("Sub-sequence timer : " + timerName + "\nencountered in finalisation section");
                }
                *///if

                // Get the Timer object from the timers Hashtable
                SSTimer timer = modality.getTimerManager().getTimer(timerName,false,true,-1);

                if (timer == null)
                {
                    //  Timer object not found in timers Hashtable, therefore this is first encounter
                    //    and timer element must be 'start' type

                    if (timerType.equals("start"))
                    {
                        if (timed)
                        {
	                    	// Create a Timer object and stick it in the timers Hashtable
	                    	
	                    	timer = modality.getTimerManager().createTimer(timerName, false, true, timerCount, modality, -1, null);
	                    	
	                        //timer = new SubSequenceTimer(timerName, timerCount, modality);
	                        //modality.getTimerManager().putTimer(timer);
	
	                        // Increment timers count (used to give each sub-sequence timer a unique index)
	                        timerCount++;
                        }
                        else
                        {
                        	// Keep track of any timers that are switched off ("timed=no"), but don't create them in the timers Hashtable
                        	offTimers.add(timerName);
                        }
                    }
                    else
                    {
                        int offTimerIndex = offTimers.indexOf(timerName);
                        
                    	if (offTimerIndex >= 0)
                        	offTimers.remove(offTimerIndex);
                        else
                        	throw new CompileException("Sub-sequence timer : " + timerName + "\nfirst encounter is not a 'start' type");
                    }//if/else
                }
                else
                {
                    //  Timer object found in timers Hashtable. If said Timer object is already 'finished' (i.e. we
                    //    have already encountered both its 'start' and 'finish' elements then this is an illegal
                    //    (third) encounter), otherwise it must be a second encounter, and its type must be 'finish'
                    if (!timer.isFinished())
                    {
                        if (timerType.equals("finish"))
                        {
                            timer.setFinished(true);
                        }
                        else
                        {
                            throw new CompileException("Sub-sequence timer : " + timerName + "\nsecond encounter is not a 'finish' type");
                        }//if/else
                    }
                    else
                    {
                        throw new CompileException("Sub-sequence timer : " + timerName + "\nillegal (third) encounter");
                    }	// if/else
                }	// if/else
            }	// if/else
        }	// for (iterating across all elements in the "<execute>" )

        // Check all sub-sequence timers have both start and finish
        Enumeration e = modality.getTimerManager().getTimers().elements();
        while (e.hasMoreElements())
        {
            SSTimer timer = (SSTimer)e.nextElement();

            if (!timer.isFinished())
            {
                throw new CompileException("Sub-sequence timer : " + timer.getName() + "\nhas a 'start' element but no 'finish' element");
            }//if
        }//while

        modality.getTimerManager().taskCompilationCompleted();

        if (marker != null)
        {
            if (! marked)
            {
                throw new CompileException("Document contains start mark but no finish mark");
            }//if

            /*  The task has a valid mark pair and therefore the <execute> block of the task is
                split into initialisation, execution, and finalisation components, and the first
                of these is initialisation and we initialise the markBuffer accordingly */
            markBuffer = initialise;
        }
        else
        {
            /*  The task has no mark pair and therefore the <execute> block consists purely
                of the execution component, and we intialise the markBuffer accordingly */

            markBuffer = execute;
        }//if/else

        if (waitCount == 0 || thinkTime == 0)
        {

        	//
        	//check if there are any parameterised human wait times.
        	//
        	if( parameterisedHumanWaits.size() == 0 )
        	{
        		//ScapaPlugin.DBG.warning("No wait time found - inserting dummy wait");

        		//
        		//no. there are no parameterised <wait> times of type 'human'.
        		//therefore we need the 'Dummy Wait' at the start of the
        		//<execute> section in the SEA.
        		//
        		addDummyWait();
/*
	            execute.append(LINE_TERM + "! Dummy Wait");

	            execute.append(LINE_TERM + "cast %" + name + ".tmpf, %thinks;");
	            execute.append(LINE_TERM + "add %" + name + ".tmpf, %" + name + ".tmpf, float 0.5;");
	            execute.append(LINE_TERM + "cast %" + name + ".tmp, %" + name + ".tmpf;");
	            execute.append(LINE_TERM + "readtimer %tmp;");
	            execute.append(LINE_TERM + "add %tmp, %tmp, %" + name + ".tmp;");
	            execute.append(LINE_TERM + "waittimer %tmp;");
	            execute.append(LINE_TERM + LINE_TERM + LINE_TERM);
*/
	         }
	         else
	         {

        		//ScapaPlugin.DBG.warning("Not inserting dummy wait - found parameterised wait times");
        		//
        		//yes. there are parameterised <wait> times of type 'human'.
        		//therefore we don't need the 'Dummy Wait' at the start of the
        		//<execute> section in the SEA.
        		//
			 }//if
        }//if

        //
        //if there are parameterised waits (human or normal) then set
        //'paramWaits' to true.
        //
        if( waiter )
        {
        	paramWaits = true; //global.
        }//if

    }//function

    private void addDummyWait()
    {
        execute.append(LINE_TERM + "! Dummy Wait");

        execute.append(LINE_TERM + "cast %" + name + ".tmpf, %thinks;");
        execute.append(LINE_TERM + "add %" + name + ".tmpf, %" + name + ".tmpf, float 0.5;");
        execute.append(LINE_TERM + "cast %" + name + ".tmp, %" + name + ".tmpf;");
        execute.append(LINE_TERM + "readtimer %tmp;");
        execute.append(LINE_TERM + "add %tmp, %tmp, %" + name + ".tmp;");
        execute.append(LINE_TERM + "waittimer %tmp;");
        execute.append(LINE_TERM + LINE_TERM + LINE_TERM);
    }

    /**
     * Compile the declare element content.
     * The declare element should contain only group elements and parameter elements which
     * describe the variables and constants declared by the task.
     *
     * @param sdomUsecase               The task file as a SDOM TaskDoc.
     * @exception CompileExcpetion  	error.
     */
    private void compileDeclare(com.scapatech.sdom.task.TaskDoc sdomUsecase) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileDeclare";
    	
        // Prepare the anonymous group
        Group anonymous = new Group();
        groupHash.put("", anonymous);

        com.scapatech.sdom.Element root = sdomUsecase.getDocumentElement();
        List tempDecList = root.getChildren();
        if( tempDecList == null )//no children check.
        {
            throw ( new CompileException("Usecase has zero children.") );
        }//if
        com.scapatech.sdom.Element decEle = null;
        for( int a=0; a<tempDecList.size(); ++a )
        {
            com.scapatech.sdom.Element test = (com.scapatech.sdom.Element)tempDecList.get(a);
            com.scapatech.sdom.QName testQ = test.getQName();
            String testStr = testQ.getLocalName();
            if( testStr.equals("declare") )//check for "<declare>" tag.
            {
                //store and break.
                decEle = test;
                break;
            }//if
        }//for

        //
        //no "<declare>" tag check.
        //
        if( decEle == null )
        {
        	String rsn = name + ".task\n"
            		   + "contains no <declare> tag.";

        	modality.error(methodDesc, rsn);

            throw ( new CompileException( rsn ));
        }//if

        //
        //go through all the children of "<declare>" and process.
        //
        List decKidsList = decEle.getChildren();
        if( decKidsList == null )
        {
        	//
        	//nothing wrong with this.
        	//
        	return;
        }//if

        for (int a=0; a<decKidsList.size(); a++)
        {
            com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)decKidsList.get(a);

            com.scapatech.sdom.QName eleQ = element.getQName();
            String tagName = eleQ.getLocalName();

            //
            //handle the tag
            //
            if (tagName.equals("describe")) //"<describe>"
            {
            	//
                //ignore describe element
                //
            }
            else if (tagName.equals("group")) //"<group>"
            {
                compileGroup(element);
            }
            else if (tagName.equals("parameter")) //"<parameter>"
            {
	            //
	            //get the parameter type.
	            //
            	String ttpp = Application.getAttributeValue(element,"type");
            	
            	if (ttpp.equals(SCAPA_ENC_TYPE))
            		containsEncryptedParameters = true;

            	//
				//map type if it is complex and has a "string" base.
				//
				if( application.isNewComplexWithStringBase(ttpp) )
				{
					//
					//yes. change the type to "string".
					//
					ttpp = "string";
				}//if

            	//
            	//if the parameter is of complex type handle in a 'compileComplexParameter()'.
            	//
            	if( application.isNewComplexType(ttpp) )
            	{
            		//
            		//yes. it is a complex type.
            		//
            		compileComplexParameter(element);
            	}else
            	{
            		//
            		//no. not a complex type.
            		//
                	compileParameter(element);
                }//if
            }
            else if( tagName.equals("metadata") ) //"<metadata>"
            {
            	/*
            	 *	WORK_TO_BE_DONE
            	 *
            	 *	Need to handle '<metadata>' elements.
            	 *
            	 */
                compileMetaData(element);
            }
            else
            {
            	//
                //ignore unexpected element.
                //
            }//if/else
        }//for
    }//function


    /**
    *   Compile a "<metadata>" element.
    *
    *
    *   @param  metadataElement         The "<metadata>" SDOM Element.
    *   @exception CompileException     error.
    */
    private void compileMetaData(com.scapatech.sdom.Element metadataElement) throws CompileException
    {
        // WORK_TO_BE_DONE
        //
        // Need to handle the "<metadata>" mark-up
        //
        String reason = name + ".task\n"
        			+ "contains a <metadata> tag.\n"
        			+ "This is not supported yet.";
        
        modality.error(getClass().getSimpleName() + "::compileMetaData", reason);

        throw ( new CompileException(reason) );

    }//end 'compileMetaData' function.


    /**
    *   Compile a "<calculation>" element.
    *
    *   @param  calculationElement      The "<calculation>" SDOM Element.
    *   @exception CompileException     error.
    */
    private void compileCalculation(com.scapatech.sdom.Element calculationElement) throws CompileException
    {
        /**
        *   WORK_TO_BE_DONE
        *
        *   Need to handle the "<calculation>" mark-up
        *
        */
        String reason = name + ".task\n"
        			+ "contains a <calculation> tag.\n"
        			+ "This is not supported yet.";

        modality.error(getClass().getSimpleName() + "::compileCalculation", reason);

        throw ( new CompileException(reason) );

    }//end 'compileCalculation' function.


    /**
    *   Compile a "<unique>" element.
    *
    *   @param  uniqueElement         	The "<unique>" SDOM Element.
    *   @exception CompileException     error.
    */
    private void compileUnique(com.scapatech.sdom.Element uniqueElement) throws CompileException
    {
        /**
        *   WORK_TO_BE_DONE
        *
        *   Need to handle the "<unique>" mark-up
        *
        */
        String reason = name + ".task\n"
        			+ "contains a <unique> tag.\n"
        			+ "This is not supported yet.";

        modality.error(getClass().getSimpleName() + "::compileUnique", reason);

        throw ( new CompileException(reason) );

    }//end 'compileUnique' function.


    /**
     * Compile group element. A group element is a way of combining a collection of
     * parameters and associating the same runtime generalisation picker with all those
     * parameters.
     *
     * @param element               A SDOM element describing a group element.
     * @exception CompileException  error.
     */
    private void compileGroup(com.scapatech.sdom.Element element) throws CompileException
    {
        String groupName = Application.getAttributeValue(element, "name");

        //
        //ensure that the group name is unique.
        //
        if( groupHash.containsKey(groupName) )
        {
        	String reason = name + ".task\n"
	        			+ "contains a <group> element with a 'name'\n"
	        			+ "attribute \"" + groupName + "\" that is not unique.";

        	modality.error(getClass().getSimpleName() + "::compileGroup", reason);

	        throw ( new CompileException(reason) );
        }//if

        // Create a new parameter group summary
        Group group = new Group();

        // Place the new group object into the group hash
        groupHash.put(groupName, group);

        List tempPickList = element.getChildren();
        com.scapatech.sdom.Element pickerEle = null;
        if( tempPickList != null )
        {
            for(int a=0; a<tempPickList.size(); ++a)
            {
                com.scapatech.sdom.Element tempEle = (com.scapatech.sdom.Element)tempPickList.get(a);
                com.scapatech.sdom.QName tempQ = tempEle.getQName();
                String tempStr = tempQ.getLocalName();
                if( tempStr.equals("picker") )//check for "<picker>" tag
                {
                    //store then break.
                    pickerEle = tempEle;
                    break;
                }//if
            }//for
        }//if

        if( pickerEle != null ) //if "<picker>" SDOM Element exists
        {
            List pickList = pickerEle.getChildren();

            if( pickList != null )//if "<picker>" has children
            {
                com.scapatech.sdom.Element pickerKid = (com.scapatech.sdom.Element)pickList.get(0);

                com.scapatech.sdom.QName qqN = pickerKid.getQName();
                String qqNStr = qqN.getLocalName();
                group.picker = qqNStr;


                if (group.picker.equals("fixed"))
                {
                    String pickerValue = Application.getAttributeValue(pickerKid, "value");

                    if (! pickerValue.equals("") )
                    {
                        try
                        {
                            group.pickerValue = Integer.valueOf(pickerValue).intValue();
                        }
                        catch (NumberFormatException e)
                        {
                            throw new CompileException("Invalid value in <picker> element of <group> element \"" + groupName + "\"");
                        }//try/catch
                    }//if
                }
                else if (group.picker.equals("index"))
                {
                    String wraps = Application.getAttributeValue(pickerKid, "wraps");

                    if (wraps.equals("yes"))
                    {
                        group.wraps = true;
                    }//if
                }
                else if (group.picker.equals("task_sequential"))
                {
                    String wraps = Application.getAttributeValue(pickerKid, "wraps");

                    if (wraps.equals("yes"))
                    {
                        group.wraps_taskseq = true;
                    }//if
                }
                else if (group.picker.equals("test_sequential"))
                {
                    String wraps = Application.getAttributeValue(pickerKid, "wraps");

                    if (wraps.equals("yes"))
                    {

                        group.wraps_testseq = true;
                    }//if
                }//if/else
            }
            else
            {
                //
                //the "<picker>" SDOM Element has zero children.
                //throw an exception.
                //
                String reason = "Picker element has zero children.";
                throw ( new CompileException(reason) );
            }//if/else
        }//if

    }//function


    /**
     *	This is similar to 'compileParameter()' but handles complex type parameters.
     *
     *	Generalisation of complex types is not allowed at the moment (see note below
     *	for parameterised '<in>').
     *
     *	@param element					The '<parameter>' SDOM element.
     *	@exception CompileException		error.
     */
    private void compileComplexParameter(com.scapatech.sdom.Element element)throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileComplexParameter";
    	//
    	//smcg.
    	//
		//
        //create a new parameter summary object.
        //
        Parameter parameter = new Parameter();


    	//
	 	//	use 'constants' StringBuffer for parameters and their variants.
	 	//
        String parameterName = Application.getAttributeValue(element, "name");

        //
        //ensure that the parameter name is unique.
        //
        if( parameterHash.containsKey(parameterName) )
        {
        	String reason = name + ".task\n"
	        			+ "contains a <parameter> element with a 'name'\n"
	        			+ "attribute \"" + parameterName + "\" that is not unique.";

        	modality.error(methodDesc, reason);

	        throw ( new CompileException(reason) );
        }//if

        String parameterGroup = Application.getAttributeValue(element, "group");
        String parameterType = Application.getAttributeValue(element, "type");


        //
        //smcg.
        //
        parameter.original_type = parameterType;


		//
		//check that the 'parameterType' is a valid defined type.
		//
		boolean valid = application.isValidDataType(parameterType);

		if(parameterType.equals("object"))
		{
			//type "object" is not valid.
			valid = false;
		}//if.

		if(!valid)
		{
			String reason = name + ".task contains a parameter: \"" + parameterName + "\"\n"
						   + "that is not of a valid data type: \"" + parameterType + "\".";

			modality.error(methodDesc, reason);

			throw ( new CompileException(reason) );
		}//if

        int valueCount   =  0;

        //
        //get the SDOM Element "<sampled>".
        //
        List tempSampledList = element.getChildren();
        if( tempSampledList == null )
        {
            String reason = name + ".task contains a parameter: \"" + parameterName + "\"\n"
            				+ "that has zero child tags.";

            modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if
        com.scapatech.sdom.Element sampledElement = null;
        for(int a=0; a<tempSampledList.size(); ++a)
        {
            com.scapatech.sdom.Element sElem = (com.scapatech.sdom.Element)tempSampledList.get(a);
            com.scapatech.sdom.QName qElem = sElem.getQName();
            String qElemStr = qElem.getLocalName();
            if( qElemStr.equals("sampled") )//check for "<sampled>"
            {
                //
                //store and break.
                //
                sampledElement = sElem;
                break;
            }//if
        }//for
        if( sampledElement == null )//null check
        {
            String reason = name + ".task contains a parameter: \"" + parameterName + "\"\n"
            					 + "that has no <sampled> tag.";

            modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if


        //
        //smcg.
        //
        com.scapatech.sdom.ElmtVal evaly = sampledElement.getElmtVal();
        if(evaly != null)
        {
        	parameter.sampled_value = evaly.getValueString();
        }//if.


		//
		//get the 'intent' attribute.
		//
		String intentAtt = Application.getAttributeValue(sampledElement, "intent");


		//
		//
		//if the complex type parameter has an "opaque" base and 'intent' is "in", switch to "out".
		//this is needed because TaskBench does not allow the 'intent' attribute to
		//be set to "out".
		//
		//
		/************/
		if(intentAtt.equals("in"))
		{
			String cmplxBaseType = application.getComplexBaseType(parameterType);

			if(cmplxBaseType.equals("opaque"))
			{
				String msg = name + ".task contains a parameter \"" + parameterName + "\"\n"
						   + "of complex type \"" + parameterType + "\" that is declared to\n"
						   + "be of 'intent' \"in\". This is not valid as the base type\n"
						   + "is \"opaque\". The parameter will be handled as an \"out\".";

				modality.warning(methodDesc, msg);

				//
				//the complex type "<parameter>" has a base type "opaque".
				//therefore the 'intent' can only be "out".
				//
				intentAtt = "out";
			}//if.
	 	}//if.
		/************/


		//
        //if an "<in>" parameter.
        //
	    if( intentAtt.equals("in") )
	    {
	    	/**
	    	 *	Note that generalisation of complex types
	    	 *	is not allowed at the moment.
	    	 *
	    	 *	This is because the scapa engine type "opaque" is not a valid
	    	 *	constant type. There may be a way around this but it has been
	    	 *	decided that this be left out for the moment because it it more
	    	 *	probable that the fields in the complex type are parameterised
	    	 *	rather than the complex type itself.
	    	 *
	    	 *	Throw an exception if this point is reached.
	    	 */
			if(true) //always throw an exception.
			{
				 String reasonX = name + ".task: \nGeneralisation of complex\n"
				 					   + " types is not supported.";

				 modality.error(methodDesc, reasonX);

				 throw ( new CompileException(reasonX) );
	    	}//if

	        //
	        //build a list with only "<variant>" SDOM Elements
	        //
            List tempVariantList = element.getChildren();
            if( tempVariantList == null )
            {
                String reason = name + ".task contains a parameter: \"" + parameterName + "\"\n"
            				+ "that has zero child tags.";

                modality.error(methodDesc, reason);

                throw ( new CompileException(reason) );
            }//if
            List variantList = new ArrayList();
            for(int a=0; a<tempVariantList.size(); ++a)
            {
                com.scapatech.sdom.Element vEle = (com.scapatech.sdom.Element)tempVariantList.get(a);
                com.scapatech.sdom.QName vQn = vEle.getQName();
                String vStr = vQn.getLocalName();
                if( vStr.equals("variant") )//check for "<variant>"
                {
                    //
                    //add to "variantList" and continue.
                    //
                    variantList.add(vEle);
                }//if
            }//for

			//
			//if there are any '<variant>' elements in the list for this '<in>'.
			//
	        if( variantList.size() > 0 )
	        {
	        	//
	        	//Yes there are variants for this '<in>'.
	        	//

                valueCount = variantList.size();

                //
                //this array of Strings will contain the name of the SEA variables
                //which are handles to the complex object (created by 'buildComplexType()').
                //
                String[] variantStrings = new String[valueCount];

                //
                //    Compute the variant strings.
	            //    WARNING here one assumes that if the i'th variant reuses the
	            //    j'th variant then j will be less than i, but this was not
	            //    specified as a constraint on reuse, so we now make it so,
	            //    then it follows that the first variant cannot be a reuse ...
	            //
				//
				//build up an array of variant complex types.
				//
                for (int i = 0; i < valueCount; i++)
                {
                    com.scapatech.sdom.Element variantElement = (com.scapatech.sdom.Element)variantList.get(i);
                    String varAtt = Application.getAttributeValue(variantElement, "reuse");

                    //
	                //value or reuse
	                //
	                if( varAtt.equals("") )
	                {
	                	//
	                	//complex type '<variant>' contains complex type serialization.
	                	//
	                	if(
			            	!variantElement.hasChildren() //if "<variant>" has no children.
			            	&&
			            	(application.getRequiredComplexFields(parameterType) != null) //there are no required fields
			              )
			            {
			            	String rsn = name + ".task contains a parameter: \"" + parameterName + "\"\n"
		            				+ "that has a <variant> tag with zero child tags";

			            	modality.error(methodDesc, rsn);

			            	throw new CompileException(rsn);
			            }//if

	                	//
	                	//build the complex type.
	                	//
	                	String tmpStr = buildComplexType( variantElement, parameterType );

	                	//
	                	//store the SEA variable name for this in the array.
	                	//
	                	variantStrings[i] = tmpStr;
	                }
	                else
	                {
	                	//
	                	//reuse.
	                	//
		                int j = 0;

		                try
		                {
			                String jStr = Application.getAttributeValue(variantElement, "reuse");
			                j = Integer.valueOf( jStr ).intValue();
		                }
		                catch (NumberFormatException e)
		                {
		                    throw new CompileException("Invalid reuse in variant " + (i + 1) + " of parameter " + parameterName);
		                }//try/catch

		                if ((j < (0 + 1)) || (! (j < (i + 1))))
		                {
		                	throw new CompileException("Invalid reuse in variant " + (i + 1) + " of parameter " + parameterName);
		                }//if

	                	variantStrings[i] = variantStrings[j - 1];

	                }//if/else

	            }//for

	            boolean doneParam = false;

				//
	            //Output the constant sequence, allow empty sequence.
	            //
	            for (int i = 0; i < valueCount; i++)
	            {
                    constants.append(LINE_TERM + ".constant" + " ");

	                //if (i > 0)

	                if(doneParam)
	                {
	                	//
	                	//the variants will be constants that reference variables.
	                	//
	                	//don't need to do anything here.
	                	//
	                }
	                else
	                {
	                	//
	                	//this will be done once per Parameter.
	                	//
		                constants.append(name + "." + parameterName + " ");
						doneParam = true; //done the parameter bit.

	                }//if/else

					constants.append( variantStrings[ i ] );

	            }//for
	        }

	        //
	        //no "<variant>" SDOM Elements for this '<in>'.
	        //use the value in the '<sampled>' element.
	        //
	        else
	        {
	            valueCount = 1;

	            if(
	            	!sampledElement.hasChildren() //if "<sampled>" has no children.
	            	&&
	            	(application.getRequiredComplexFields(parameterType) != null) //there are no required fields
	              )
	            {
	            	String rsn = name + ".task contains a parameter: \"" + parameterName + "\"\n"
            				+ "that has a <sampled> tag with zero child tags";

	            	modality.error(methodDesc, rsn);

	            	throw new CompileException(rsn);
	            }//if

	            //
	            //build the complex type.
	            //
	            //don't need the SEA name.
	            //
	            String tmpStr = buildComplexType( sampledElement, parameterType );

	            constants.append(LINE_TERM + ".constant" + " ");
	            constants.append(name + "." + parameterName);
	            constants.append(" opaque");

	        }//if/else
	    }
	    else 	// an "<out>" parameter.
	    {
	        String attVariable = Application.getAttributeValue(element, "variable");

            if ( attVariable.equals("no") )
            {
                throw new CompileException("Parameter " + parameterName + " is not a variable but does not have sampled in or variant values");
            }//if

            //
            //since this is an 'out' parameter there shouldn't be any "<variant>" elements.
            //if there are just ignore them and display a warning message.
            //
            List kids = element.getChildren();
            if( kids != null )
            {
            	for(int x=0; x<kids.size(); ++x)
            	{
            		String kid_name = ((com.scapatech.sdom.Element)kids.get(x)).getQName().getLocalName();

            		if( kid_name.equals("variant") )
            		{
	            		String warn = "WARNING: complex type <parameter> declared to be \n"
	            					+ "an 'out' but <variant> elements are present.\n";

	            		modality.warning(methodDesc, warn);
	            	}//if
            	}//for
            }//if

	    }//if/else



        parameter.group = parameterGroup;
        parameter.valueCount = valueCount;
        parameter.longestValue = -1;
        parameter.type = parameterType;
        if(application.isNewComplexWithOpaqueBase(parameterType))
        {
        	parameter._type_ = "opaque";
        }
        else
        {
        	parameter._type_ = parameterType;
        }//if/else.

        //
        //place a new parameter into the parameter hash.
		//
        parameterHash.put(parameterName, parameter);

		//
        //find Group
        //
        Group group = groupHash.get(parameterGroup);

        if (group == null)
        {
        	String reason = "Cannot find group \"" + parameterGroup + "\" referenced by parameter " + parameterName;
            throw new CompileException(reason);
        }//if

        //
        //append the parameter name to the group parameters vector.
        //
        group.parameters.addElement(parameterName);

        //
        //maximise the group value count.
        //
        if (group.valueCount < valueCount)
        {
            group.valueCount = valueCount;
        }//if

		//
		//the type for all complex types maps to 'opaque' in the SEA.
		//
        //output the register.
        //
		variables.append(LINE_TERM + ".register " + name + "." + parameterName + " opaque" );

    }//end 'compileComplexParameter' function.


	/**
	 *	This function will create the SEA code that will allow a complex type to
	 *	be created.
	 *
	 *	Note that it will not be possible for this function to end up in an infinite loop
	 *	as a result of a circular reference in a complex type because this is checked for
	 *	when the "application.xml" is loaded.
	 *
	 *	Note that the order the fields appear in the usecase determines the order
	 *	of the arguments to '__createComplex()'. Therefore the wrapper needs to be
	 *	aware of how the arguments are sequenced. At the moment the order of the
	 *	arguments will stay as they appear in the usecase.
	 *
	 *	Note that for complex type serializations for the Java Connector
	 *	there will be a requirement that the first 'field' in the complex type be
	 *	the 'javaClient' handle which is obtained from the 'startup' procedure.
	 *	This removes any need for connector specific code to be in TestBench.
	 *
	 *	@param ele						The SDOM element wrapping the complex type.
	 *	@param type						The complex type 'type' (not 'opaque' but the real type).
	 *	@return	rtn						The SEA variable name assigned to the complex type.
	 *	@exception	CompileException	error.
	 */
	 private String buildComplexType(com.scapatech.sdom.Element ele, String type)throws CompileException
	 {
		 String methodDesc = getClass().getSimpleName() + "::buildComplexType";
	 	//
	 	//this is used to determine when the first call to this function has completed.
	 	//
	 	++buildComplexCount; //add one to global count.

	 	//
	 	//set the StringBuffer to write to.
	 	//
	 	if( buffy == null ) //first time this function is called (no recursive calls).
	 	{
		 	//
			//get the name of the wrapping element.
			//
			String prntName = ele.getQName().getLocalName();

			//
			//store in global.
			//
			complexParent = prntName;

			if( prntName.equals("variant")  //"<variant>"
				||
				prntName.equals("sampled")	//"<sampled>"
			  )
			{
				//
				//write to the buffer (place at the start of initialise block).
				//
				buffy = initialise;
			}
			else
			{
				//
				//must be either "<in>" or "<out>" otherwise the parser would have thrown
				//an exception.
				//

				//
				//write to the buffer (place in execute block).
				//
				buffy = execute;

			}//if/else

	 	}//if

	 	//
	 	//if the wrapping element is a parameter use
	 	//the parameter name as the variable name in the SEA.
	 	//
	 	//otherwise generate a name from the 'complexTypeCount' int.
	 	//
	 	String rtn = "";

	 	String param = Application.getAttributeValue( ele, "parameter" );
	 	if( !param.equals("") )
	 	{
	 		//
	 		//use the parameter name.
	 		//

	 		//
	 		//the variable will have been registered in 'compileComplexParameter()'.
	 		//

	 		rtn = "%" + name + "." + param;

	 		//
	 		//add 1 to global complex type count.
	 		//
	 		++complexTypeCount;

	 	}else
	 	{
	 		//
	 		//create the unique variable name.
	 		//
	 		//need to register a variable of type 'opaque' using the generated name.
	 		//
	 		rtn = "complex" + complexTypeCount;

	 		//
	 		//register the variable.
	 		//
	 		variables.append(LINE_TERM + ".register " + name + "." + rtn + " opaque" );

	 		//
	 		//add 1 to global complex type count.
	 		//
	 		++complexTypeCount;

	 	}//if/else

	 	//
	 	//check if the complex type contains any complex types.
	 	//
	 	List ctList = ele.getChildren(); //only complex type fields are allowed.
	 	if( ctList == null )
	 	{
	 		//
	 		//create an empty list.
	 		//
	 		ctList = new ArrayList();
	 	}//if

	 	//
	 	//check that there is not too many fields in the usecase.
	 	//
	 	List all_fields = application.getAllComplexFields(type);
	 	if(all_fields == null)
	 	{
	 		//
	 		//create an empty list.
	 		//
	 		all_fields = new ArrayList();
	 	}//if.

	 	if(ctList.size() > all_fields.size())
	 	{
	 		String reason = name + ".task:\n"
						  + "Too many fields in serialization of complex type\n"
						  + "\"" + type + "\".\n"
						  + "Maximum of " + all_fields.size() + " fields are allowed "
						  + "and " + ctList.size() + " fields are\n"
						  + "in the usecase.";

	 		modality.error(methodDesc, reason);

			throw ( new CompileException(reason) );
	 	}//if.

	 	//
	 	//check the 'required' elements are in the list.
	 	//
	 	List reqList = application.getRequiredComplexFields(type);
	 	if( reqList == null )
	 	{
	 		//
	 		//create an empty list.
	 		//
	 		reqList = new ArrayList();
		}//if

	 	for(int a=0; a<ctList.size(); ++a)
	 	{
	 		com.scapatech.sdom.Element testEle = (com.scapatech.sdom.Element)ctList.get(a);
	 		String testName = testEle.getQName().getLocalName();

	 		if( reqList.contains(testName) )
	 		{
		 		//
		 		//remove the 'testName' from 'reqList'.
		 		//
	 			reqList.remove( reqList.indexOf(testName) );
	 		}//if

	 	}//for.
	 	if( !(reqList.size() == 0) )
	 	{
	 		//
	 		//all the 'required' fields are not in the serialization.
	 		//
	 		String reason = name + ".task: Missing required fields\n"
	 						+ " in complex type \"" + type + "\" serialization.";
	 		
	 		modality.error(methodDesc, reason);
	 		
	 		throw ( new CompileException(reason) );

	 	}//if

	 	//
	 	//this will store the parameters for the SEA call to create the complex type
	 	//SEA variable names for the sub-complex types will be stored here.
	 	//
	 	List<String> parameters = new ArrayList<String>();

	 	//
	 	//arg0 will be the string name of the complex type.
	 	//
	 	parameters.add( "string \"" + type + "\"");

	 	//
	 	//arg1 will be the SEA variable name assigned to the complex type.
	 	//
	 	parameters.add( "%" + name + "." + rtn );

	 	//
	 	//iterate across all the elements in the 'ctList' checking for complex types.
	 	//
	 	for(int a=0; a<ctList.size(); ++a)
	 	{
	 		com.scapatech.sdom.Element ctEle = (com.scapatech.sdom.Element)ctList.get(a);

	 		//
	 		//get the field 'type'.
	 		//
	 		String eleType = Application.getAttributeValue( ctEle, "type" );



	 		//
	 		//this block of code will check that if a type is present in both the
	 		//field serialization AND the application.xml definition, that they are
	 		//the same.
	 		//
		/**********/
		/**********/
		/**********/
	 		//this will be used to check that the type matches with the type in the
	 		//application.xml. this is needed as we don't want to map the original field type.
	 		String fieldType = eleType;

	 		//
			//map type if it is complex and has a "string"/"opaque" base.
			//
			if( application.isNewComplexWithStringBase(fieldType) )
			{
				//
				//yes. change the field type to "string".
				//
				fieldType = "string";
			}
			else if(application.isNewComplexWithOpaqueBase(fieldType))
			{
				//
				//yes. change the field type to "opaque".
				//
				fieldType = "opaque";
			}//if/else.


	 		//
	 		//get the field 'name'.
	 		//
	 		String ctFldName = ctEle.getQName().getLocalName();

	 		//
	 		//match this 'type' with that from application.xml (if present there).
	 		//
	 		String appFldType = application.getTypeFromComplexFieldName( type, ctFldName );

	 		//
			//map type if it is complex and has a "string"/"opaque" base.
			//
			if( application.isNewComplexWithStringBase(appFldType) )
			{
				//
				//yes. change the type to "string".
				//
				appFldType = "string";
			}
			else if(application.isNewComplexWithOpaqueBase(appFldType))
			{
				//
				//yes. change the type to "opaque".
				//
				appFldType = "opaque";
			}//if/else.

	 		if(
	 			!appFldType.equals("") //if the field type is present in the application.xml.
	 			&&
	 			!fieldType.equals("") //if the field type is present in the usecase.
	 		  )
	 		{
	 			if( !appFldType.equals(fieldType) ) //if not the same.
	 			{
	 				String reason = name + ".task:\n"
	 							  + "Mismatch between the type of field \"" + ctFldName + "\"\n"
	 							  + "in complex type \"" + type + "\"\n"
	 							  + "found in the task and that contained\n"
	 							  + "in the application.xml.";

	 				modality.error(methodDesc, reason);

	 				throw ( new CompileException(reason) );
	 			}//if
	 		}//if.
		/**********/
		/**********/
		/**********/



	 		if( (eleType.equals("")) ) //if no 'type' in field element.
	 		{
	 			//
	 			//try to use the one from the application.xml.
	 			//
	 			//is the field a parameter.
	 			//
	 			//otherwise throw an exception.
	 			//
	 			if( !appFldType.equals("") )
	 			{
	 				//yes. use the type as in the application.xml.
	 				eleType = appFldType;
	 			}
	 			else if( !(Application.getAttributeValue(ctEle, "parameter")).equals("") ) //if a parameterised field.
	 			{
	 				//
	 				//if the field is a parameter there is no need for the 'type' as
	 				//it will referenced using the parameter name in the SEA.
	 				//
	 			}
	 			else
	 			{
		 			String reason = name + ".task:\n"
		 						  + "A field in complex type serialization\n"
		 						  + " \"" + type + "\" as found\n"
		 						  +"in the usecase contains no 'type' atttribute\n"
		 						  + "and it cannot be found in the application.xml. \n"
		 						  + "The field is not parameterised either.";

		 			modality.error(methodDesc, reason);

		 			throw (new CompileException(reason) );
		 		}//if/else

	 		}//if.


			String para = Application.getAttributeValue(ctEle, "parameter");


			//
	 		//
	 		//by this point the 'fieldType' (the field type) will have been set.
	 		//if it is "opaque" or a new complex type with an "opaque" base then
	 		//the field will need to be a parameter otherwise throw an exception.
	 		//
	 		//
	 	/**********/
	 	/**********/
	 		if(fieldType.equals("opaque") && para.equals(""))
	 		{
	 			//
	 			//exception.
	 			//
	 			String reason = name + ".task:\n"
							  + "Field \"" + ctFldName + "\" found in a complex type\n"
							  + "serialization of \"" + type + "\"\n"
							  + "is based on type \"opaque\" and\n"
							  + "is not a parameter. This is not valid.";

	 			modality.error(methodDesc, reason);

				throw ( new CompileException(reason) );
	 		}//if.
	 	/**********/
	 	/**********/


			//
			//IS a parametrised field.
			//
			//
			//Note that this should not be possible if the element wrapping this complex type
			//is "<sampled>" or "<variant>".
			//Only possible for "<in>" or "<out>".
			//
			//
	 		if( !(para).equals("") )
	 		{
	 			//
	 			//check that the wrapping element is 'in' or 'out'.
	 			//
	 			if( !complexParent.equals("in")
	 				&&
	 				!complexParent.equals("out")
	 			 )
	 			{
	 				String reason = name + ".task:\n"
	 							  + "Parameterised field \"" + para + "\" found in\n"
	 							  + "a complex type serialization that\n"
	 							  + "is not contained inside\n"
	 							  + "an '<in>' or '<out>' element.\n";

	 				modality.error(methodDesc, reason);

	 				throw ( new CompileException(reason) );
	 			}//if

	 			//
	 			//do the 'pick the parameter' bit in the SEA.
	 			//
				if( !parameterHash.containsKey(para) )//check that there is a 'Parameter' object.
				{
					String reason = name + ".task:\n"
								+ "Unable to find data for parametrised complex\n"
								+ "type \"" + para + "\" found in \n"
								+ "<execute> section of task.";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if

				Parameter paramObj = parameterHash.get(para);


			/*********/
			/*********/
				//the type of the parameter should match the field type. complex types that are
				//based on "string"/"opaque" will be mapped.
				String parameterObjType = paramObj.original_type;

				if(application.isNewComplexWithStringBase(parameterObjType))
				{
					parameterObjType = "string";
				}
				else if(application.isNewComplexWithOpaqueBase(parameterObjType))
				{
					parameterObjType = "opaque";
				}//if/else.

				if(!fieldType.equals(""))//if field type is in usecase.
				{
					//since the 'parameterObjType' is mapped for "string"/"opaque",
					//need to do the same for 'fieldType'.
					if(application.isNewComplexWithStringBase(fieldType))
					{
						fieldType = "string";
					}
					else if(application.isNewComplexWithOpaqueBase(fieldType))
					{
						fieldType = "opaque";
					}//if/else.

					//compare the mapped field type 'fieldType' to mapped parameter type 'parameterObjType'.
					if(!fieldType.equals(parameterObjType))
					{
						//types do not match. throw an exception.
						String reason = name + ".task:\n"
										+ "A serialization of complex type \""+type+"\" contains\n"
										+ "a parameterized field \""+ctFldName+"\" and there is\n"
										+ "a mismatch between the field and parameter types.";

						modality.error(methodDesc, reason);

						throw (new CompileException(reason));
					}//if.
				}//if.
			/*********/
			/*********/


				//
				//get the current value of the parameter.
				//
				//write to the 'buffy' 'StringBuffer'.
				//
				pickGroup2(buffy, paramObj.group);

	 			//
	 			//field is parameterised.
	 			//
	 			//use the parameter name.
	 			//
	 			//the string field name should be passed in just before the actual value.
	 			//
	 			String pName = "string \"" + ctFldName + "\", " + "%" + name + "."
	 						+ Application.getAttributeValue(ctEle, "parameter");

	 			parameters.add( pName );
	 		}
	 		//
	 		//IS a complex type contained in this complex type.
	 		//
	 		else if( application.isNewComplexType(eleType) )
	 		{
	 			//
	 			//sub-complex type OR parameterised.
	 			//
	 			String subby = buildComplexType( ctEle ,eleType );

	 			//
	 			//the string field name should be passed in just before the actual value.
	 			//
	 			String pStr = "string \"" + ctFldName + "\", " + "%" + name + "." + subby;

	 			parameters.add( pStr );
	 		}
	 		//
	 		// NOT a complex type contained in this complex type.
	 		//
	 		else
	 		{
	 			//
	 			//NOT a sub-complex type OR parameterised.
	 			//
	 			//set to true if value is of type 'boolean'.
	 			//
	 			boolean realBoolean = false;

	 			//
	 			//set to true if the value is of type 'char'.
	 			//
	 			boolean realChar = false;

	 			//
	 			//set to true if the value is of type 'char16'.
	 			//
	 			boolean realChar16 = false;

	 			//
	 			//change type to scapa engine type if:
	 			//	new primitive type, char, or boolean.
	 			//

	 			//
	 			//do the 'new primitive' type check so that if it extends boolean/char
	 			//the type will be mapped to byte/short.
	 			//
	 			if( !(application.isNewPrimitiveType(eleType)).equals("") )
	 			{
	 				//
	 				//the base type for this new primitive definition is returned.
	 				//
	 				eleType = application.isNewPrimitiveType(eleType);

	 			}//if/else

	 			//
	 			//map type if it is complex and has a "string" base.
	 			//
	 			if( application.isNewComplexWithStringBase(eleType) )
	 			{
	 				//
	 				//yes. change the type to "string".
	 				//
	 				eleType = "string";
	 			}
	 			else if( eleType.equals("boolean") )
	 			{
	 				eleType = "byte";
	 				realBoolean = true;

	 			}else if( eleType.equals("char") )// 8-bit char.
	 			{
	 				eleType = "byte";
	 				realChar = true;
	 			}
	 			else if( eleType.equals("char16") )// 16-bit char.
	 			{
	 				eleType = "short";
	 				realChar16 = true;
	 			}//if/else

	 			//
	 			//need to check if the <field> is a sequence of "<string>" elements.
	 			//
	 			if( ctEle.hasChildren() && eleType.equals("string") )
				{
					//
					//the <field> is a sequence of "<string>" elements.
					//
					//need to handle as in "<in>" string sequence.
					//	do "compileStringSequenceIn()" then "collectStringSequence()".
					//
					Vector vecy = new Vector();
					compileStringSequenceIn( ctEle, vecy, "string" );

					Argument argy = new Argument(); //just a string holder.
					collectStringSequence( vecy, argy, "string" );

					//
	 				//'pStr' is the value that will appear in the SEA call argument.
	 				//
	 				//the string field name should be passed in just before the actual value.
	 				//
					String pStr = "string \"" + ctFldName + "\", " + argy.actual;
					parameters.add( pStr );
				}
	 			else
	 			{
		 			//
		 			//get the value.
		 			//
		 			com.scapatech.sdom.ElmtVal val = ctEle.getElmtVal();

		 			if( val == null )
		 			{
						//
						//no value.
						//
		 				String reason = name + ".task:\n"
		 								+ "Element with no value found in\n"
		 								+ "complex type definition \"" + type + "\"\n"
		 								+ "where a value is expected.";

		 				modality.error(methodDesc, reason);

		 				throw (new CompileException(reason) );
		 			}
		 			else
		 			{
		 				//
		 				//yes there is a value.
		 				//
		 				//'valueStr' is the value that will appear in the SEA call argument.
		 				//
		 				String valueStr =  val.getValueString();

		 				/**
			 			 *	WORK_TO_BE_DONE
			 			 *
			 			 *	validate the value?
			 			 *
			 			 */

			 			//valueStr = Application.removeQuotes(valueStr); //remove any quotes.

			 			if( eleType.equals("string") )
			 			{
			 				//
			 				//need to enquote values of type 'string'.
			 				//
			 				valueStr = "\"" + valueStr + "\"";
			 			}
			 			else if( realBoolean )
			 			{
			 				//
			 				//need to change the 'boolean' true/false to '0' / '1'.
			 				//
			 				if( valueStr.equals("true") )
			 				{
			 					valueStr = "1";

			 				}else
			 				{
			 					valueStr = "0";

			 				}//if/else
						}
						else if( realChar )
						{
							//
							//since characters in the usecase will not appear in numeric form,
							//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
							//(unsigned  8 / 16 bits).
							//
							//if signed 8 /16 bit character types are required the numeric value
							//of the character will need to be stored in the usecase. this could
							//then be made into a number in the SEA by just using the String value.
							//

							//
		                	//convert the string to a 'char'.
		                	//
		                	if(valueStr.length()>0)
		                	{
		                		char tempChar = valueStr.charAt(0);
		                		//
			                	//modify the numeric value if required.
			                	//
			                	int i = (int)tempChar;
			                	if( i > 127 )
			                	{
			                		i = i - 128;
			                		i = i * -1;
			                	}//if

			                	//
			                	//change to String.
			                	//
			                	valueStr = String.valueOf( ((byte)i) );
		                	}
		                	else
		                	{
		                		//the string value is empty.
		                		valueStr = "0";
		                	}//if/else.
						}
						else if( realChar16 )
						{
							//
							//since characters in the usecase will not appear in numeric form,
							//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
							//(unsigned  8 / 16 bits).
							//
							//if signed 8 /16 bit character types are required the numeric value
							//of the character will need to be stored in the usecase. this could
							//then be made into a number in the SEA by just using the String value.
							//

							//
		                	//convert the string to a 'char'.
		                	//
		                	if(valueStr.length() > 0)
		                	{
			                	char tempChar = valueStr.charAt(0);

								//
			                	//modify the numeric value if required.
			                	//
			                	int i = (int)tempChar;
			                	if( i > 32767 )
			                	{
			                		i = i - 32768;
			                		i = i * -1;
			                	}//if

			                	//
			                	//change to String.
			                	//
			                	valueStr = String.valueOf( ((short)i) );
			                }
			                else
			                {
			                	//empty string value.
			                	valueStr = "0";
			                }//if/else.
						}//if

						//
						//the string field name should be passed in just before the actual value.
						//
	                	String pStr = "string \"" + ctFldName + "\", " + eleType + " " + valueStr;
						parameters.add( pStr );
					}//if
	 			}//if/else
			}//if
	 	}//for

	 	//
	 	//the generated SEA will look like this.
	 	//
	 	//	arg0 = string name of complex type.
	 	//	arg1 = actual name assigned for complex type variable ('rtn').
	 	//	argX = all the other parameters (the serialized fields).
	 	//
	 	//	each 'argX' will have 2 parts: string "field_name", mapped_field_type mapped_field_value.
	 	//
	 	//
	 	//	call %tmp, ::__createComplex, arg0, arg1, ......argX;
		//	skip %tmp;
		//	add %Sophie.fail, %Sophie.fail, int 1;
	 	//
	 	//note that for complex type serializations for the Java Connector there
	 	//will be a requirement that the first 'field' in the complex type be
	 	//the 'javaClient' handle which is obtained from the 'startup' procedure.
	 	//it will be the 'arg2'.
	 	//

		//
		//build the call to create this object.
		//
		String start = LINE_TERM
					 + LINE_TERM + "! START:  CREATING COMPLEX OBJECT "
					 + LINE_TERM;

		String end =   LINE_TERM + "! END:  CREATING COMPLEX OBJECT "
					 + LINE_TERM
					 + LINE_TERM;

		//Don't use this:
		//String callStr = "call %tmp, ::__createComplex, ";

		//Use this instead. It adds the connecter name to the procedure name:
		String callStr = new StringBuffer().append("call %tmp, ::").append(application.getApplicationName()).append(".").append("__createComplex, ").toString();

		//append the arguments to the call.
		for( int a=0; a<parameters.size(); ++a )
		{
			String str = parameters.get(a);
			callStr += (str);
			if(( a+1) != parameters.size() )
			{
				callStr += ", ";
			}//if
		}//for

		callStr += ";";

		String failStr = LINE_TERM + "skip %tmp;"
					   + LINE_TERM + "add %" + name + ".fail, %" + name + ".fail, int 1;";


		//
		//get the name of the wrapping element.
		//
		String prntName = ele.getQName().getLocalName();

		//
		//write to StringBuffer.
		//
		//this will be set at the start of the 'first' (not subsequent recursive calls).
		//
		buffy.append( start + callStr + failStr + end );

		--buildComplexCount; //subtract one from global count.

	 	if( buildComplexCount == 0 ) //end of last call (no recursive calls).
	 	{
	 		//
	 		//reset the global StringBuffer and the 'complexParent' String.
	 		//
	 		complexParent = "";

	 		buffy = null;
	 	}//if

	 	return (rtn);

	 }//end 'buildComplexType()' function.


    /**
     * Compile parameter element. A parameter element describes a substitutable entity within
     * the task as well as all its potential values
     *
     * @param element               A SDOM Element describing a parameter element.
     * @exception CompileException  error.
     */
    private void compileParameter(com.scapatech.sdom.Element element) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileParameter";
    	//
    	//smcg.
    	//
		//
    	// Create a new parameter summary object
    	//
        Parameter parameter = new Parameter();


        String parameterName = Application.getAttributeValue(element, "name");

		//
        //ensure that the parameter name is unique.
        //
        if( parameterHash.containsKey(parameterName) )
        {
        	String reason = name + ".task\n"
	        			+ "contains a <parameter> element with a 'name'\n"
	        			+ "attribute \"" + parameterName + "\" that is not unique.";

        	modality.error(methodDesc, reason);

	        throw ( new CompileException(reason) );
        }//if

        String parameterGroup = Application.getAttributeValue(element, "group");
        String parameterType = Application.getAttributeValue(element, "type");
		String origType = parameterType;


		//
		//smcg.
		//
		parameter.original_type = origType;


        boolean reallyABoolean = false;

        //
        //see note below (a 'char' maps to a 'byte' (8-bits) ).
        //
        boolean reallyAChar = false;

        //
        //'char' will map to an 'short'.
        //
        boolean reallyAChar16 = false;

        //
        //used to check if the type is that of a new primitive type definition.
        //
        String testBase = application.isNewPrimitiveType(parameterType);

        //
        // change 'parameterType' to the correct type.
        // this will need to be done for:
        //	'boolean',
        //	'char',
        //	'custom primitive definitions'.

        //
        //do the check for a new primitive type defintion first so that if it extends
        //boolean/char the mapping to byte/short is done.
        //
        if( !testBase.equals("") )
        {
        	//
        	//change the 'parameterType' to the base type of the primitive definition.
        	//
        	parameterType = testBase;

		}//if

        //
		//map type if it is complex and has a "string" base.
		//
		if ( application.isNewComplexWithStringBase( parameterType ) )
		{
			//
			//yes. change the type to "string".
			//
			parameterType = "string";
		}
        else if ( parameterType.equals( "boolean" ) )
        {
            //
            // The boolean type only exists in XML world.  All booleans map straight onto 'byte's
            //
            reallyABoolean = true;
            parameterType = "byte";
        }
        else if( parameterType.equals("char") )
        {
        	//
        	//the 'char' type only exists in the XML world. All 'char's map straight onto 'byte's.
        	//
        	reallyAChar = true;
        	parameterType = "byte";
        }
        else if( parameterType.equals("char16") )
        {
        	//
        	//the 'char' type only exists in the XML world. All 'char16's map straight onto 'short's.
        	//
        	reallyAChar16 = true;
        	parameterType = "short";
        }
		else
		{
			//
			//check that the 'parameterType' is a valid defined type.
			//
			boolean valid = application.isValidDataType(parameterType);

			if(parameterType.equals("object"))
			{
				//type "object" is not valid.
				valid = false;
			}//if.

			if(!valid)
			{
				String reason = name + ".task contains a parameter \"" + parameterName + "\"\n"
						   + "that is not of a valid data type \"" + parameterType + "\".";

				modality.error(methodDesc, reason);

				throw ( new CompileException(reason) );
			}//if
		}//if/else

        //
        //get the SDOM Element "<sampled>".
        //
        List tempSampledList = element.getChildren();

        if( tempSampledList == null )
        {
            String reason = name + ".task contains a parameter \"" + parameterName + "\"\n"
            				+ "that has zero child tags.";

            modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if

        com.scapatech.sdom.Element sampledElement = null;

        for(int a=0; a<tempSampledList.size(); ++a)
        {
            com.scapatech.sdom.Element sElem = (com.scapatech.sdom.Element)tempSampledList.get(a);
            com.scapatech.sdom.QName qElem = sElem.getQName();
            String qElemStr = qElem.getLocalName();
            if( qElemStr.equals("sampled") )//check for "<sampled>"
            {
                //
                //store and break.
                //
                sampledElement = sElem;
                break;
            }//if
        }//for

        if( sampledElement == null )//null check
        {
            String reason = name + ".task contains a parameter \"" + parameterName + "\"\n"
            					 + "that has no <sampled> tag.";

            modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if


        //
        //smcg.
        //
        com.scapatech.sdom.ElmtVal evaly = sampledElement.getElmtVal();
        if(evaly != null)
        {
        	parameter.sampled_value = evaly.getValueString();
        }//if.


        String intentAtt = Application.getAttributeValue(sampledElement, "intent");


		//
		//
		//if the parameter type parameter is "opaque" and 'intent' is "in", switch to "out".
		//this is needed because TaskBench does not allow the 'intent' attribute to
		//be set to "out".
		//
		//
		/************/
		if(intentAtt.equals("in"))
		{
			if(parameterType.equals("opaque"))
			{
				String msg = name + ".task contains a parameter \"" + parameterName + "\"\n"
						   + "of type \"opaque\" that is declared to\n"
						   + "be of 'intent' \"in\". This is not valid.\n"
						   + "The parameter will be handled as an \"out\".";

				modality.warning(methodDesc, msg);

				//
				//the "<parameter>" has a type "opaque".
				//therefore the 'intent' can only be "out".
				//
				intentAtt = "out";
			}//if.
	 	}//if.
		/************/


        //
        //	valid data types for an "<out>" parameter are:
        //	"int", "short", "long", "float", "double", "byte", "opaque".
        //
        //
        //	note that "char" / "char16" / "boolean" / complex types with a "string" base
        //	will have been mapped already.
        //
        List validOutTypes = new ArrayList();
        validOutTypes.add("int");
        validOutTypes.add("short");
        validOutTypes.add("long");
        validOutTypes.add("float");
        validOutTypes.add("double");
        validOutTypes.add("byte");
        validOutTypes.add("opaque");

        if(
        	intentAtt.equals("out")		   //if 'out' parameter.
        	&&
        	!validOutTypes.contains(parameterType) //if parameter type not valid.
          )
        {
        	String reason = name + ".task contains a parameter \"" + parameterName + "\"\n"
							+ "that is of type \"" + parameterType + "\" and intent 'out'.\n"
							+ "This is not valid.";

        	modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if

        //
        //	valid data types for an "<in>" parameter are:
        //	"int", "short", "long", "float", "double", "byte", "string", "block".
        //
        //
        //	note that "char" / "char16" / "boolean" / complex types with a "string" base
        //  will have been mapped already.
        //
        List validInTypes = new ArrayList();
        validInTypes.add("int");
        validInTypes.add("short");
        validInTypes.add("long");
        validInTypes.add("float");
        validInTypes.add("double");
        validInTypes.add("byte");
        validInTypes.add("string");
		validInTypes.add("block");

        if(
        	intentAtt.equals("in")		   //if 'in' parameter.
        	&&
        	!validInTypes.contains(parameterType) //if parameter type not valid.
          )
        {
        	String reason = name + ".task contains a parameter \"" + parameterName + "\"\n"
							+ "that is of type \"" + parameterType + "\" and intent 'in'.\n"
							+ "This is not valid.";

        	modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if

        //
        // Do quote on string type
        //
        boolean doquote = false;

        if ( parameterType.equals("string") )
        {
            doquote = true;
        }

        int longestValue = -1;
        int valueCount   =  0;

        //
	    // if (sampledElement.getAttribute("intent").equals("in"))
	    //
	    if( intentAtt.equals("in") ) //if an "in" parameter.
	    {
	        //
	        //build a list with only "<variant>" SDOM Elements
	        //
            List tempVariantList = element.getChildren();
            if( tempVariantList == null )
            {
                String reason = name + ".task contains a parameter: \"" + parameterName + "\"\n"
            				+ "that has zero child tags.";

                modality.error(methodDesc, reason);

                throw ( new CompileException(reason) );
            }//if
            
            List<com.scapatech.sdom.Element> variantList = new ArrayList<com.scapatech.sdom.Element>();
            
            for(int a=0; a<tempVariantList.size(); ++a)
            {
                com.scapatech.sdom.Element vEle = (com.scapatech.sdom.Element)tempVariantList.get(a);
                com.scapatech.sdom.QName vQn = vEle.getQName();
                String vStr = vQn.getLocalName();
                if( vStr.equals("variant") )//check for "<variant>"
                {
                    //
                    //add to "variantList" and continue.
                    //
                    variantList.add(vEle);
                }//if
            }//for

            //
	        //if (variantNodes.getLength() > 0)
			//
	        if( variantList.size() > 0 )
	        {
                valueCount = variantList.size();
                String[] variantStrings = new String[valueCount];

                // Compute the variant strings.
	            // WARNING here one assumes that if the i'th variant reuses the
	            // j'th variant then j will be less than i, but this was not
	            // specified as a constraint on reuse, so we now make it so,
	            // then it follows that the first variant cannot be a reuse ...
	            //

				//
				//build up an array of variant Strings
				//
                for (int i = 0; i < valueCount; i++)
                {
                    com.scapatech.sdom.Element variantElement = (com.scapatech.sdom.Element)variantList.get(i);
                    String varAtt = Application.getAttributeValue(variantElement, "reuse");

                    //
	                // value or reuse
	                //
	                if( varAtt.equals("") )
	                {
	                    //
	                    //the "<variant>" SDOM Element must have a value ( eg. "<variant>"777"</variant>" )
	                    //
                        if(! variantElement.hasValue() )//if SDOM Element DOESN'T have a value.
                        {
                        	String rsn = name + ".task:\n"
                        				+ "<variant> " + (i + 1) + " of parameter\n"
                        				+ "\"" + parameterName + "\" has no value.";

                        	modality.error(methodDesc, rsn);

                            throw new CompileException(rsn);
                        }//if

                        com.scapatech.sdom.ElmtVal kidVal = variantElement.getElmtVal();
                        if( kidVal == null )//null check.
                        {
                            String rsn = name + ".task:\n"
                        				+ "<variant> " + (i + 1) + " of parameter\n"
                        				+ "\"" + parameterName + "\n has no value.";

                            modality.error(methodDesc, rsn);

                            throw ( new CompileException(rsn) );
                        }//if
                        String kidValStr = kidVal.getValueString();

                        //kidValStr = Application.removeQuotes(kidValStr);//remove quotes.

                        //
                        //validate the value.
                        //
                        /**
                         *	validate the value?
                         *
                         *	Note that the 'type' for the
                         *	parameter should be obtained from the
                         *	SDOM element 'element', because it may
                         *	have been changed to allow mapping to correct
                         *	scapa engine type.
                         *
                         */

                        variantStrings[i] = kidValStr;

                        try
                        {
                        	int len = variantStrings[i].getBytes("UTF-8").length;
                        	
                        	if (i>0)
                        	{
                        		if (len > longestValue)
                        			longestValue = len;
                        	}
                        	else
                        		longestValue = len;
                        }
                        catch (UnsupportedEncodingException e)
                        {
                        	throw new CompileException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
                        }
                        /*
                        if (i > 0)
                        {
		                    if (variantStrings[i].length() > longestValue)
		                        longestValue = variantStrings[i].length();
		                }
		                else
    		                longestValue = variantStrings[i].length();
    		            */
                    }
	                else
	                {
		                int j = 0;

		                // reuse
		                try
		                {
    		                String jStr = Application.getAttributeValue(variantElement, "reuse");
    		                j = Integer.valueOf( jStr ).intValue();

		                }
		                catch (NumberFormatException e)
		                {
		                    throw new CompileException("Invalid reuse in variant " + (i + 1) + " of parameter " + parameterName);
		                }//try/catch

		                if ((j < (0 + 1)) || (! (j < (i + 1))))
		                {
    		                throw new CompileException("Invalid reuse in variant " + (i + 1) + " of parameter " + parameterName);
		                }//if

	                	variantStrings[i] = variantStrings[j - 1];
	                }//if/else
	            }//for

	            // Output the constant sequence, allow empty sequence
	            for (int i = 0; i < valueCount; i++)
	            {
                    constants.append(LINE_TERM + ".constant" + " ");

	                if (i > 0)
	                {
                		constants.append("undef");
	                }
	                else
	                {
		                constants.append(name + "." + parameterName);
	                }//if/else

	                constants.append(" " + parameterType + " ");

	                if (doquote)
	                {
		                variantStrings[i] = enquoteString(variantStrings[i]);
	                }//if

                    if ( reallyABoolean )
                    {

                        if ( variantStrings[ i ].equals( "true" ) )
                        {
                            constants.append( "1" );
                        }
                        else
                        {
                            constants.append( "0" );
                        }
                    }
                    else if( reallyAChar ) //if type is really 'char'.
                    {
                    	//
						//since characters in the usecase will not appear in numeric form,
						//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
						//(unsigned  8 / 16 bits).
						//
						//if signed 8 /16 bit character types are required the numeric value
						//of the character will need to be stored in the usecase. this could
						//then be made into a number in the SEA by just using the String value.
						//

                    	//
                    	//convert the string to a 'char'.
                    	//
                    	if(variantStrings[i].length() > 0)
                    	{
	                    	char tempChar = variantStrings[i].charAt(0);

	                    	//
		                	//modify the numeric value if required.
		                	//
		                	int it = (int)tempChar;
		                	if( it > 127 )
		                	{
		                		it = it - 128;
		                		it = it * -1;
		                	}//if

	                    	//
	                    	//add to 'constants' .sea fragments string buffer.
	                    	//
	                    	constants.append( String.valueOf( ((byte)it) ) );
	                    }
	                    {
	                    	//empty string value.
	                    	constants.append("0");
	                    }//if/else.
                    }
                    else if( reallyAChar16 ) //if type is really 'char16'.
                    {
                    	//
						//since characters in the usecase will not appear in numeric form,
						//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
						//(unsigned  8 / 16 bits).
						//
						//if signed 8 /16 bit character types are required the numeric value
						//of the character will need to be stored in the usecase. this could
						//then be made into a number in the SEA by just using the String value.
						//

                    	//
                    	//convert the string to a 'char'.
                    	//
                    	if(variantStrings[i].length() > 0)
                    	{
	                    	char tempChar = variantStrings[i].charAt(0);

	                    	//
		                	//modify the numeric value if required.
		                	//
		                	int it = (int)tempChar;
		                	if( it > 32767 )
		                	{
		                		it = it - 32768;
		                		it = it * -1;
		                	}//if

	                    	//
	                    	//add to 'constants' .sea fragments string buffer.
	                    	//
	                    	constants.append( String.valueOf( ((short)it) ) );
	                    }
	                    else
	                    {
	                    	//empty string value.
	                    	constants.append("0");
	                    }//if/else.
                    }
                    else
                    {
	                    constants.append( variantStrings[ i ] );
	                }
	            }//for
	        }
	        else //no "<variant>" SDOM Elements for this "in" "<parameter>".
	        {
	            valueCount = 1;
	            String [] sampledStrings = new String[valueCount];

                //
	            // if (sampledElement.getChildNodes().getLength() == 0)
	            //
	            if( !sampledElement.hasValue() )//if "<sampled>" has no value (eg. "<sampled>VALUE</sampled>").
	            {
	            	String rsn = name + ".task:\n"
	            			+ "<sampled> element of parameter \"" + parameterName + "\"\n"
	            			+ "has no value.";

	            	modality.error(methodDesc, rsn);

    	            throw new CompileException(rsn);
	            }//if

                com.scapatech.sdom.ElmtVal fcVal = sampledElement.getElmtVal();
                if( fcVal == null )//null check.
                {
                    String rsn = name + ".task:\n"
	            			+ "<sampled> element of parameter \"" + parameterName + "\"\n"
	            			+ "has no value.";

                    modality.error(methodDesc, rsn);

                    throw ( new CompileException(rsn) );
                }//if
                String fcStr = fcVal.getValueString();

                //fcStr = Application.removeQuotes(fcStr);//remove quotes.

                //
                //validate the value.
                //
                /**
                 *	WORK_TO_BE_DONE
                 *
                 *	validate the value?
                 *
                 **	Note that the 'type' for the
                 *	parameter should be obtained from the
                 *	SDOM element 'element', because it may
                 *	have been changed to allow mapping to correct
                 *	scapa engine type.
                 *
                 */

                sampledStrings[0] = fcStr;

	            //longestValue = sampledStrings[0].length();
                try
                {
                	longestValue = sampledStrings[0].getBytes("UTF-8").length;
                }
                catch (UnsupportedEncodingException e)
                {
                	throw new CompileException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
                }

	            constants.append(LINE_TERM + ".constant" + " ");
	            constants.append(name + "." + parameterName);
	            constants.append(" " + parameterType + " ");

	            if (doquote)
	            {
    	            sampledStrings[0] = enquoteString(sampledStrings[0]);
	            }//if

	            //
	            // If the parameter is a boolean, then we need to map its false and true sampled
	            // values into 0 and 1 respectively, since boolean in the xml maps to int in the
	            // engine
	            //
                if ( reallyABoolean )
                {
                    if ( sampledStrings[ 0 ].equals( "true" ) )
                    {
                        constants.append( "1" );
                    }
                    else
                    {
                        constants.append( "0" );
                    }
                }
                else if( reallyAChar ) //if type is really 'char'.
                {
                	//
					//since characters in the usecase will not appear in numeric form,
					//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
					//(unsigned  8 / 16 bits).
					//
					//if signed 8 /16 bit character types are required the numeric value
					//of the character will need to be stored in the usecase. this could
					//then be made into a number in the SEA by just using the String value.
					//

                	//
                	//convert the string to a 'char'.
                	//
                	if(sampledStrings[0].length() > 0)
                	{
	                	char tempChar = sampledStrings[ 0 ].charAt(0);

	                	//
	                	//modify the numeric value if required.
	                	//
	                	int i = (int)tempChar;
	                	if( i > 127 )
	                	{
	                		i = i - 128;
	                		i = i * -1;
	                	}//if

	                	//
	                	//add to 'constants' .sea fragments string buffer.
	                	//
	                	constants.append( String.valueOf( ((byte)i) ) );
	                }
	                else
	                {
	                	//empty string value.
	                	constants.append("0");
	                }//if/else.
                }
                else if( reallyAChar16 ) //if type is really 'char16'.
                {
                	//
					//since characters in the usecase will not appear in numeric form,
					//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
					//(unsigned  8 / 16 bits).
					//
					//if signed 8 /16 bit character types are required the numeric value
					//of the character will need to be stored in the usecase. this could
					//then be made into a number in the SEA by just using the String value.
					//

                	//
                	//convert the string to a 'char'.
                	//
                	if(sampledStrings[0].length() > 0)
                	{
	                	char tempChar = sampledStrings[ 0 ].charAt(0);

	                	//
	                	//modify the numeric value if required.
	                	//
	                	int i = (int)tempChar;
	                	if( i > 32767 )
	                	{
	                		i = i - 32768;
	                		i = i * -1;
	                	}//if

	                	//
	                	//add to 'constants' .sea fragments string buffer.
	                	//
	                	constants.append( String.valueOf( ((short)i) ) );
	                }
	                else
	                {
	                	//empty string value.
	                	constants.append("0");
	                }//if/else.
                }
                else
                {
	                constants.append(sampledStrings[0]);
	            }
	        }//if/else
	    }
	    else //else an "out"
	    {
	        String attVariable = Application.getAttributeValue(element, "variable");

            if ( attVariable.equals("no") )
            {
                throw new CompileException("Parameter " + parameterName + " is not a variable but does not have sampled in or variant values");
            }//if

            //
            // since this is an 'out' parameter there shouldn't be any "<variant>" elements.
            // if there are just ignore them and display a warning message.
            //
            List kids = element.getChildren();
            if( kids != null )
            {
            	for(int x=0; x<kids.size(); ++x)
            	{
            		String kid_name = ((com.scapatech.sdom.Element)kids.get(x)).getQName().getLocalName();

            		if( kid_name.equals("variant") )
            		{
	            		String warn = "WARNING: <parameter> declared to be an 'out' but <variant>\n"
	            			+ "elements are present.";

	            		modality.warning(methodDesc, warn);
	            	}//if
            	}//for
            }//if
	    }//if/else


        //if the "<parameter length="XXX">" is present then this will be used
        //as the length of the string. this removes the need for a large
        //"<sampled>" / "<variant>" value to set this longest value.

        //only do this for "string" based types.
        if(parameterType.equalsIgnoreCase("string"))
        {
        	//check if the "length" attribute is present.
        	String length_att = Application.getAttributeValue(element, "length");
        	if(!length_att.equalsIgnoreCase(""))
        	{
        		//yes.

        		//make sure it is an integer value.
        		try
        		{
        			int length_int = Integer.parseInt(length_att);

        			//yes.

        			//use it.
        			longestValue = length_int;
        		}
        		catch(NumberFormatException nfe)
        		{
        			throw (new CompileException(nfe.getMessage()));
        		}//try/catch.
        	}//if.
        }//if.

        parameter.group = parameterGroup;
        parameter.valueCount = valueCount;
        parameter.longestValue = longestValue;
        parameter.type = parameterType;
        if(application.isNewComplexWithStringBase(origType))
        {
        	parameter._type_ = "string";
        }
        else
        {
			parameter._type_ = origType;
		}//if/else.

        // Place a new parameter into the parameter hash

        parameterHash.put(parameterName, parameter);

        // Find Group ...
        Group group = groupHash.get(parameterGroup);

        if (group == null)
        {
            throw new CompileException("Cannot find group \"" + parameterGroup + "\" referenced by parameter " + parameterName);
        }//if

        // Append the parameter name to the group parameters vector
        group.parameters.addElement(parameterName);

        // Maximise the group value count
        if (group.valueCount < valueCount)
        {
            group.valueCount = valueCount;
        }//if

        // Output the register
        if (doquote)
        {
            if (longestValue < 0)
            {
                throw new CompileException("Cannot compute quoted length for parameter " + parameterName);
            }//if

            variables.append(LINE_TERM + ".register " + name + "." + parameterName + " " + parameterType + " " + (longestValue + 1));
        }
        else
        {
            variables.append(LINE_TERM + ".register " + name + "." + parameterName + " " + parameterType );
        }//if/else

    }//function


    /**
     * Group
     * Keeps pertinent information about a group
     */
    class Group
    {
        Vector parameters = new Vector();
        int valueCount = 0;

        String picker = null;
        int pickerValue = 0;

        boolean wraps;
        boolean wraps_testseq;
        boolean wraps_taskseq;

        boolean picked = false;
    }


    /**
     * Parameter
     * Keeps pertinent information about a parameter
     */
    class Parameter
    {
        String group = null;
        int valueCount = 0;
        int longestValue = -1;

        String type = "";
        String _type_ = "";

        String original_type = "";
        String sampled_value = "";
    }


    /**
     * Checks to see if a particular population size is valid in terms of
     * the groups and their pickers within the task being compiled by this
     * <code>XMLHolder</code>. Basically if the population size exceeds the
     * number of variants in a group which uses an un-wrapped indexed picker
     * then the user must be warned that uniqueness cannot be guaranteed.
     *
     *	@param population	The population.
     */
    public void checkPopulation(int population) throws CompileException
    {
        for (Enumeration<String> e = groupHash.keys(); e.hasMoreElements();)
        {
            String name = e.nextElement();

            Group group = groupHash.get(name);

            if (!name.equals("") && group.picker != null)
            {
                if (group.picker.equals("index") && !group.wraps && group.valueCount < population)
                {
                    throw new CompileException( "The group: " + name + " in task: " + this.name
                                                + "\nuses an un-wrapped indexed picker with " + group.valueCount + " available variants."
                                                + "\nYour population size of " + population + " exceeds this and therefore uniqueness cannot be guaranteed.");
                }
            }
        }
    }


    /**
     * Compile the execute element content.
     *
     *  @param sdomUsecase                  The SDOM XMLDoc usecase.
     *  @exception CompileException     error.
     */
    private void compileExecute(com.scapatech.sdom.XMLDoc sdomUsecase) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileExecute";
    	
        com.scapatech.sdom.Element root = sdomUsecase.getDocumentElement();
        com.scapatech.sdom.Element executeEle = null;
        List tempList = root.getChildren();

        if( tempList == null )//if no children
        {
        	String rsn = name + ".task:\n"
            		   + "contains <usecase> with zero child tags.";

        	modality.error(methodDesc, rsn);

            throw ( new CompileException(rsn) );
        }//if

        for(int a=0; a<tempList.size(); ++a)
        {
            com.scapatech.sdom.Element child = (com.scapatech.sdom.Element)tempList.get(a);
            com.scapatech.sdom.QName childQ = child.getQName();
            String childStr = childQ.getLocalName();
            if( childStr.equals("execute") )//check for "<execute>"
            {
                //store and break.
                executeEle = child;
                break;
            }//if
        }//for

        List executeKidList = executeEle.getChildren();
        if( executeKidList == null )
        {
            //
            //nothing to do.
            //
            return;
        }//if

        //
        //go through all the child SDOM Elements of "<execute>"
        //
		//see the note inside 'compileWait()' for more details.
		//
		//if the task contains any parameterised 'human' wait times then
		//the 'duration' of the task will vary on each execution.
		//therefore the 'duration' will need to be recalcualte at the start
		//of the execution section of the task.
		//
		//this is done for both parameterised/non-parameterised human waits.
		//
		if(
			paramWaits 		  //if there are parameterised waits of either kind.
			||				  //OR
			containsHumanWait //if there are any human waits.
		  )
		{
			execute.append( LINE_TERM + LINE_TERM
						 + "! START OF WAIT CALCULATIONS" + LINE_TERM
						 + LINE_TERM);

			//
			//set the total wait time to zero.
			//
			execute.append("copy %" + name + ".tmpinthuman , int 0;"
				+ " ! Set total HUMAN wait time to zero");

			//
			//add the total wait time 'thinkTime' (any non-parameterised human wait durations).
			//
			execute.append(LINE_TERM + "add %" + name + ".tmpinthuman, %" + name + ".tmpinthuman, int " + thinkTime + ";"
				+ " ! Add any HUMAN wait time from non-parameterised waits");

			//
			//this will be done for all parameterised (human and normal) wait times only.
			//
			for(int a=0; a<parameterisedWaits.size(); ++a)
			{
				//
				//generate the SEA for the parameter which will be used as the <wait> duration.
				//

				if( a == 0)//if first iteration.
				{
					execute.append( LINE_TERM + LINE_TERM
							+ "! Setting parameter values for waits");
				}//if

				String par = parameterisedWaits.get(a);

				if( !parameterHash.containsKey(par) )//check that there is a 'Parameter' object.
				{
					String reason = name + ".task:\n"
									+ "Unable to find data for parametrised\n"
									+ "wait \"" + par + "\" found in <execute> section.";

					System.err.println( "\n" + reason + "\n" );

					throw ( new CompileException(reason) );
				}//if

				Parameter pWait = parameterHash.get(par);

				//
				//get the current value of the parameter.
				//
				//write to the 'execute' 'StringBuffer'.
				//
				pickGroup2(execute, pWait.group);

				//
				//now add the value of the parameter to '.tmpinthuman' if it is a 'human' wait.
				//
				if( parameterisedHumanWaits.contains(par) )
				{
					//
					//
					//
					//since the 'parameterisedHumanWaits' table can contain duplicate
					//entries, count the number of times it appears in the list then
					//iterate for the following.
					//
					//
					//
					//
					int human_parameter_count = 0;

					for(int b=0; b<parameterisedHumanWaits.size(); ++b)
					{
						if(parameterisedHumanWaits.get(b).equals(par))
						{
							++human_parameter_count;
						}//if.
					}//for.

					for(int c=0; c<human_parameter_count; ++c)
					{
						execute.append( LINE_TERM + "add %" + name + ".tmpinthuman, %"
											+ name + ".tmpinthuman, %" + name + "." + par + ";"
											+ " ! Adding value of parameterised HUMAN wait to total wait time");
					}//for.

				}//if

				if( (a+1) == parameterisedWaits.size() )
				{
					execute.append(LINE_TERM
							+ "! End of setting parameter values for waits"
							+ LINE_TERM);
				}//if
			}//for

			//
			// this is done for both parameterised/non-parameterised human waits.
			//
			// calculate the constant that will be used to work out the wait later on
			// in 'compileWait()'.
			//
			String comment =  LINE_TERM + "! Calculate the constant that will be used later to calculate the HUMAN wait time";
			execute.append( LINE_TERM + comment + LINE_TERM + "cast %" + name + ".tmpfloathuman, %" + name + ".tmpinthuman;");
			execute.append( LINE_TERM + "div %" + name + ".tmpfloathuman, float 1, %" + name + ".tmpfloathuman;" );

			String comment2 = "! Done calculating constant for HUMAN wait time calculations";
			execute.append( LINE_TERM
							+ comment2 + LINE_TERM);


			execute.append(LINE_TERM
						 + "! END OF WAIT CALCULATIONS" + LINE_TERM
						 + LINE_TERM);
		}//if

        for (int i = 0; i < executeKidList.size(); i++)
        {
            com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)executeKidList.get(i);
            com.scapatech.sdom.QName eleQ = element.getQName();
            String tagName = eleQ.getLocalName();

            if (tagName.equals("describe")) //"<describe>"
            {
                // ignore describe element
            }
            else if (tagName.equals("mark")) //"<mark>"
            {
                // Compile <mark> element
                compileMark(element);
            }
            else if (tagName.equals("call")) //"<call>"
            {
                // Compile <call> element
                compileCall(element);
            }
            else if (tagName.equals("wait")) //"<wait>"
            {
                // Compile <wait> element
                compileWait(element);
            }
            else if (tagName.equals("timer")) //"<timer>"
            {
                // Compile <timer> element
                compileTime(element);
            }
            else if (tagName.equals("embed")) //"<embed>"
            {
                // Compile <embed> element.

                // An embed element is raw sea code embedded in the task

                markBuffer.append(LINE_TERM + "!#EMBED");

                if ( element.hasValue() )//if SDOM Element has a value (eg. "<embed>VALUE</embed>").
                {
                    com.scapatech.sdom.ElmtVal fcVal = element.getElmtVal();
                    if( fcVal == null )//null check.
                    {
                        String reason = "Embed element has no value.";
                        throw ( new CompileException(reason) );
                    }//if
                    String fcStr = fcVal.getValueString();

                    //fcStr = Application.removeQuotes(fcStr);//remove quotes.

                    markBuffer.append(LINE_TERM + fcStr);
                }

                markBuffer.append(LINE_TERM + "!#DEBME");
            }
            else if( tagName.equals("calculation") ) //"<calculation>"
            {
                /**
                *   WORK_TO_BE_DONE
                *
                *   Need to handle SEA generation for
                *   the new "<calculation>" mark-up.
                *
                */
                compileCalculation(element);
            }
            else if( tagName.equals("unique") ) //"<unique>"
            {
                /**
                *   WORK_TO_BE_DONE
                *
                *   Need to handle SEA generation for
                *   the new "<unique>" mark-up.
                *
                */
                compileUnique(element);
            }
            else
            {
                //
                //in the old code any unexpected element was ignored.
                //since the usecase should be validated this point should never be reached.
                //if it is though, throw an exception.
                //
                String reason = name + ".task:\n"
                			+ "Unexpected element found in <execute>\n"
                			+ "section of usecase.";

                modality.error(methodDesc, reason);

                throw ( new CompileException(reason) );

            }//if/else
        }//for
    }//function


    /**
     * Compile mark element
     * All we do here is 'increment' the markBuffer from initialise to execute to finalise
     * as appropriate.
     *
     *  @param element                  A SDOM Element describing the mark.
     *  @exception CompileException     error.
     */
    private void compileMark(com.scapatech.sdom.Element element) throws CompileException
    {
        String attName = Application.getAttributeValue(element, "name");
        String attType = Application.getAttributeValue(element, "type");

        //
        // if (element.getAttribute("type").equals("start"))
        //
        if( attType.equals("start") )
        {
            markBuffer = execute;
        }
        else if( attType.equals("finish") )
        {
            markBuffer = finalise;
        }
        else
        {
            throw new CompileException("Invalid mark element (" + attName + ", " + attType + ") encountered");
        }//if/else
    }//function


    /**
     * Compile <wait> element.
     *
     *  @param element                  A SDOM Element describing the wait.
     *  @exception CompileException     error.
     */
    private void compileWait(com.scapatech.sdom.Element element) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileWait";
	    //
	    //throw an exception if there is no 'duration' attribute.
	    //
	    String attDuration = Application.getAttributeValue(element, "duration");

	    if(
	    	( attDuration.equals("") )
	      )
	    {
	    	String reason = name + ".task:\n"
	    				+ "<wait> element contains no 'duration' attribute.";

	    	modality.error(methodDesc, reason);

	    	throw ( new CompileException(reason) );
		}//if

	    int duration = 1;
	    if( !attDuration.equals("") ) //if 'duration' is present (always required so shouldn't be possible).
	    {
	    	duration = Integer.valueOf(attDuration).intValue();
	    }//if

        String attParameter = Application.getAttributeValue( element, "parameter" );
        if( !attParameter.equals("") ) //check if this "<wait>" has a parameter attribute.
        {
        	//
        	//yes. this IS a parameterised '<wait>'.
        	//
            //same as for not parameterised except that the parameter is referenced in the
            //generated SEA code.
            //

			//
            //thinkTime is the total think time for the execution phase of the task.
            //it cannot be zero otherwise a divide by zero error would occur in the
            //calculation.
            //

			//
            //only compile waits in the execution phase of the task.
            //
            if (markBuffer == execute)
            {
            	//
                //create the sea code which determines the value of the wait time.
                //

                String attType = Application.getAttributeValue(element, "type");

                if( attType.equals("human") )
                {
                	//
                    //human wait time is determined by a calculation resulting in a value which is a
                    //proportion of the total wait time (variable at runtime).
                    //
                    //
                    //	This is how the human wait time is calculated for non-parameterised waits.
                    //
                    //	.tmpf = (float)%thinks.
                    //	.tmpf = (.tmpf * duration) * (1/thinkTime).
                    //	.tmpf = .tmpf + 0.5.
                    //	.tmp = (int).tmpf;
                    //
                    //
                    //	where:
                    //			'%thinks' is the time in milli-seconds from the slider.
                    //			'duration' is the time from the 'duration' attribute OR a parameter.
                    //			'thinkTime' is the total time (all human wait times including parameterised/non-parameterised).
                    //
                    //
                    //	Since the wait time is now parameterised both the 'duration' and 'thinkTime' values
                    //	will need to be calculated for each 'Agent's run.
                    //
                    //  At the start of each execute section the parameterised human wait times will need
                    //	to be added to form the 'thinkTime'.
                    //
                    //	'thinkTime' will then be used at each point a human wait is encountered.
                    //	Note that this will need to be done for any human waits that are not
                    //	parameterised.
                    //
                    //
                    //
					String comment = LINE_TERM + LINE_TERM + "! Calculate the time for this PARAMETERISED HUMAN wait";
					String comment2 = "! Done calculating PARAMETERISED HUMAN wait time";

                    markBuffer.append( comment + LINE_TERM + "cast %" + name + ".tmpf, %thinks;");
                    markBuffer.append(LINE_TERM + "cast %" + name + ".tmpfloat2, %" + name + "." + attParameter + ";");
                    markBuffer.append(LINE_TERM + "mul %" + name + ".tmpf, %" + name + ".tmpf, %" + name + ".tmpfloat2;");
                    markBuffer.append(LINE_TERM + "mul %" + name + ".tmpf, %" + name + ".tmpf, %" + name + ".tmpfloathuman;" );
                    markBuffer.append(LINE_TERM + "add %" + name + ".tmpf, %" + name + ".tmpf, float 0.5;");
                    markBuffer.append(LINE_TERM + "cast %" + name + ".tmp, %" + name + ".tmpf;"
                    		+ LINE_TERM + comment2 + LINE_TERM);
                }
                else
                {
                	//
                    //non human wait time is determined as a simple literal value.
                    //
                    String comment = LINE_TERM + LINE_TERM + "! Setting the time for this PARAMETERISED MACHINE wait";
					String comment2 = LINE_TERM + "! Done setting PARAMETERISED MACHINE wait time" + LINE_TERM;

					//
					//reference the parameter to get the wait time.
					//
					markBuffer.append( comment + LINE_TERM + "copy %" + name + ".tmp, %"
									+ name + "." + attParameter + ";" + comment2 );
                }//if/else

                //
                //each sub-sequence timer has its own wait time.
                //
                Enumeration e = modality.getTimerManager().getTimers().elements();
                while (e.hasMoreElements())
                {
                	SSTimer timer = (SSTimer)e.nextElement();

                    if (timer.isActive())
                    {
                        markBuffer.append(LINE_TERM + "add %" + name + ".timer" + timer.getIndex() + ".thinks, %" + name + ".timer" + timer.getIndex() + ".thinks, %" + name + ".tmp;");
                    }//if
                }//while

                String comment = LINE_TERM + LINE_TERM
                		+ "! Do the wait";

				String comment2 = "! Done the wait" + LINE_TERM + LINE_TERM;

                //
                //create the sea code which actually implements the wait
                //
                markBuffer.append( comment + LINE_TERM + "readtimer %tmp;");
                markBuffer.append(LINE_TERM + "add %tmp, %tmp, %" + name + ".tmp;");

                if (TRACE_EXECUTION_HISTORY_APIS) {
	                if( attType.equals("human") ) {
	                	markBuffer.append(LINE_TERM + "trace string \"API_WAIT\", %" + name + ".tmp, %thinks, %" + name + "." + attParameter + ";");
//	                	markBuffer.append(LINE_TERM + "trace string \"API_WAIT\", %" + name + ".tmp, %" + name + ".tmpfloathuman, %" + name + "." + attParameter + ";");
	                } else {
	                	markBuffer.append(LINE_TERM + "trace string \"API_WAIT\", %" + name + ".tmp, float 1, %" + name + "." + attParameter + ";");
	                }

                }

                markBuffer.append(LINE_TERM + "waittimer %tmp;");
                markBuffer.append(LINE_TERM + comment2);

            }//if
        }
        else
        {
            // Only compile waits in the execution phase of the task
            if (markBuffer == execute)
            {
                // Create the sea code which determines the value of the wait time

                String attType = Application.getAttributeValue(element, "type");

                //
                //if (element.getAttribute("type").equals("human"))
                //
                if( attType.equals("human") )
                {
                	//
                	//calculate how long to wait at this non-paramterised human wait using 'duration'.
                	//
                	String comment = "! Calculate the time for this HUMAN wait" + LINE_TERM;
					String comment2 = "! Done calculating HUMAN wait time";

					markBuffer.append(LINE_TERM + comment + "cast %" + name + ".tmpf, %thinks;");
                    markBuffer.append(LINE_TERM + "cast %" + name + ".tmpfloat2, int " + duration + ";");

                    markBuffer.append(LINE_TERM + "mul %" + name + ".tmpf, %" + name + ".tmpf, %" + name + ".tmpfloat2;");

                    markBuffer.append(LINE_TERM + "mul %" + name + ".tmpf, %" + name + ".tmpf, %" + name + ".tmpfloathuman;" );
                    markBuffer.append(LINE_TERM + "add %" + name + ".tmpf, %" + name + ".tmpf, float 0.5;");
                    markBuffer.append(LINE_TERM + "cast %" + name + ".tmp, %" + name + ".tmpf;"
                    		+ LINE_TERM + comment2 + LINE_TERM);
                }
                else
                {
                	String comment = LINE_TERM + LINE_TERM + "! Setting the time for this MACHINE wait";
					String comment2 = LINE_TERM + "! Done setting MACHINE wait time" + LINE_TERM;

                	//
                    //non human wait time is determined as a simple literal value
                    //
                    markBuffer.append( comment + LINE_TERM + "copy %" + name
                    				+ ".tmp, int " + String.valueOf(duration) + ";" + comment2 );

                }//if/else

                // Each sub-sequence timer has its own wait time
                Enumeration e = modality.getTimerManager().getTimers().elements();
                while (e.hasMoreElements())
                {
                	SSTimer timer = (SSTimer)e.nextElement();

                    if (timer.isActive())
                    {
                        markBuffer.append(LINE_TERM + "add %" + name + ".timer" + timer.getIndex() + ".thinks, %" + name + ".timer" + timer.getIndex() + ".thinks, %" + name + ".tmp;");
                    }//if
                }//while

                String comment = LINE_TERM + LINE_TERM
                		+ "! Do the wait";

				String comment2 = "! Done the wait" + LINE_TERM + LINE_TERM;

                //
                //changed to add some comments.
                //
                // Create the sea code which actually implements the wait
                markBuffer.append( comment + LINE_TERM + "readtimer %tmp;");
                markBuffer.append(LINE_TERM + "add %tmp, %tmp, %" + name + ".tmp;");

                if (TRACE_EXECUTION_HISTORY_APIS) {
	                if( attType.equals("human") ) {
//	                	markBuffer.append(LINE_TERM + "trace string \"API_WAIT\", %" + name + ".tmp, %" + name + ".tmpfloathuman, int "+duration+";");
	                	markBuffer.append(LINE_TERM + "trace string \"API_WAIT\", %" + name + ".tmp, %thinks, int "+duration+";");
	                } else {
  		              	markBuffer.append(LINE_TERM + "trace string \"API_WAIT\", %" + name + ".tmp, float 1, int "+duration+";");
	                }
                }

                markBuffer.append(LINE_TERM + "waittimer %tmp;");
                markBuffer.append(LINE_TERM + comment2);

            }//if
        }//if/else
    }//function


    /**
     *  Compile timer element (marks 'start' or 'finish' point of a sub-sequence timer).
     *
     *  @param element                  A SDOM Element describing the time.
     *  @exception CompileException     error.
     */
    private void compileTime(com.scapatech.sdom.Element element) throws CompileException
    {
        // Get 'name' and 'type' attributes from <timer> element
        String timerName = Application.getAttributeValue(element, "name");
        String timerType = Application.getAttributeValue(element, "type");

        // Get the Timer object from the timers Hashtable
        SSTimer timer = modality.getTimerManager().getTimer(timerName,false,true,-1);

        if (timer != null)
        {
	        if (timerType.equals("start"))
	        {
	            markBuffer.append(LINE_TERM + LINE_TERM + "!----------------------------------------");
	            markBuffer.append(LINE_TERM + "! Start sub-sequence timer '" + timerName + "'");
	            markBuffer.append(LINE_TERM + "! Skip based on partial capture variable");
	            markBuffer.append(LINE_TERM + "!----------------------------------------");
	            markBuffer.append(LINE_TERM + "null %" + name + ".timer" + timer.getIndex() + ".thinks;");
	            markBuffer.append(LINE_TERM + "null %" + name + ".timer" + timer.getIndex() + ".fails;");
	            markBuffer.append(LINE_TERM + "skip %timer_cutoff;");
	            markBuffer.append(LINE_TERM + "trace int " + timer.getIndex() + ";");
	            markBuffer.append(LINE_TERM);
	
	            timer.setActive(true);
	        }
	        else
	        {
	            markBuffer.append(LINE_TERM + LINE_TERM + "!----------------------------------------");
	            markBuffer.append(LINE_TERM + "! Stop sub-sequence timer '" + timerName + "'");
	            markBuffer.append(LINE_TERM + "! Skip based on partial capture variable");
	            markBuffer.append(LINE_TERM + "!----------------------------------------");
	            markBuffer.append(LINE_TERM + "skip %timer_cutoff;");
	            markBuffer.append(LINE_TERM + "trace int " + timer.getIndex() + ", %" + name + ".timer" + timer.getIndex() + ".thinks" + ", %" + name + ".timer" + timer.getIndex() + ".fails;");
	            markBuffer.append(LINE_TERM);
	
	            timer.setActive(false);
	        }//if/else
        }
    }//function


    /**
     *  Compile call element.
     *
     *  @param element                  A SDOM Element describing the call.
     *  @exception CompileException     error.
     */
    private void compileCall(com.scapatech.sdom.Element element) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileCall";
    	
        String startTime = Application.getAttributeValue( element, "startTime" );
        String endTime = Application.getAttributeValue( element, "endTime" );

        String procedureName = Application.getAttributeValue(element, "procedure");

        //
    	//check that the procedure is defiend in the application.xml.
    	//
    	if( !application.containsProcedure(procedureName) )
    	{
    		String reason = name + ".task:\n"
    					+ "Procedure \"" + procedureName + "\" not defined in application.xml.";

    		modality.error(methodDesc, reason);

    		throw ( new CompileException(reason) );
    	}//if

        boolean variableArgLength = application.isProcedureArgListVariable(procedureName);

        //
        //  Mark the procedure as having been called (it will then appear in the
        //  ENVIRONMENT component of the task
        //
        boolean foreg = application.referProcedure(procedureName);

        // set whether the modality makes calls to foreground procedures or not
        if (modality.getForeground() == false)
        {
            modality.setForeground(foreg);
        }//end if

        // Create a new Arguments object
        Arguments arguments = new Arguments();

		//
		//MT STRING FIX
		//
		//tempStringCount = 0;

        List allList = element.getChildren();
        List<com.scapatech.sdom.Element> arguList = new ArrayList<com.scapatech.sdom.Element>();
        if( allList != null )//<call> tag may have zero children.
        {
            for(int a=0; a<allList.size(); ++a)
            {
                com.scapatech.sdom.Element ele = (com.scapatech.sdom.Element)allList.get(a);
                com.scapatech.sdom.QName eleQ = ele.getQName();
                String eleStr = eleQ.getLocalName();
                if( eleStr.equals("data") )//check for "<data>"
                {
                    //
                    //add to "arguList" and continue.
                    //
                    arguList.add(ele);
                }//if
            }//for
        }//if

        //
        //quick check to make sure that at least the min. number of "<data>"
        //are in the 'arguList' List and there are not too many '<data>' elements.
        //
        int reqArgs = application.getNumberOfRequiredArguments(procedureName);
		if( arguList.size() < reqArgs ) //if too few '<data>'.
		{
			String reason = name + ".task:\n"
						+ "Too few <data> elements in usecase\n"
						+ "for procedure \"" + procedureName + "\".";

			modality.error(methodDesc, reason);

			throw ( new CompileException(reason) );
		}
		else if(
				 (arguList.size() > reqArgs) //if too many '<data>'.
				&&
				 (!variableArgLength) //if fixed argument length.
			    )
		{
			String reason = name + ".task:\n"
						+ "Too many <data> elements in usecase\n"
						+ "for procedure \"" + procedureName + "\".";

			modality.error(methodDesc, reason);

			throw ( new CompileException(reason) );
		}//if

        //
        //this will store the "<data name="arg0">" attributes to make sure that
        //they are unique for the "<call>".
        //
        List<String> argNames = new ArrayList<String>();

        //
        // Iterate through the <data> elements
        //
        for( int i=0; i<arguList.size(); ++i )
        {
            com.scapatech.sdom.Element dataEle = (com.scapatech.sdom.Element)arguList.get(i);




            //
            //start of type checks.
            //
	/***********************/
	/***********************/
	/***********************/
			//
			//	1. Check for the '<data>' attribute 'name'.
			//	   IF present it needs to match the one
			//	   defined in the application.xml (if defined there)
			//	   AND check it is unique for the <call>.
			//
			//	2. Get the optional '<data>' attribute 'type'
			//	   and check against the one defined in the
			//	   application.xml.
			//	   ONLY check the 'type' for the required arguments
			//	   for this call.
			//

			//
			//check (if present) the '<data>' attributes 'name' and 'type' are the
			//same as the ones contained in the application.xml.
			//
			String dataEleName = Application.getAttributeValue(dataEle,"name");
			String dataEleType = Application.getAttributeValue(dataEle,"type");

			//
			//map type if it is complex and has a "string" base.
			//
			if( application.isNewComplexWithStringBase(dataEleType) )
			{
				//
				//yes. change the type to "string".
				//
				dataEleType = "string";
			}
			else if(application.isNewComplexWithOpaqueBase(dataEleType))
			{
				dataEleType = "opaque";
			}
			//if/else.

			//
			//check "<data>" name is unique for this "<call>".
			//
			if(
				!dataEleName.equals("") //ignore "" name.
				&&
				argNames.contains( dataEleName ) //if already in the list.
			  )
			{
				//
				//"<data>" name is not unique so throw an exception.
				//
				String reason = name + ".task:\n"
								+ "Usecase for procedure \"" + procedureName + "\"\n"
								+ "contains a <data> element that has a 'name' attribute\n"
								+ "\"" + dataEleName + "\" that is not unique.";

				modality.error(methodDesc, reason);

				throw (new CompileException(reason) );
			}
			else
			{
				//
				//add "<data>" name to list.
				//
				argNames.add( dataEleName );

			}//if/else

			int expectedArguments = application.getNumberOfRequiredArguments(procedureName);

			//
			//if 'name' attribute is present in '<data>'.
			//
			if( !dataEleName.equals("") )
			{
				boolean nameMatch = application.checkDataElementNameAttribute(procedureName, i, dataEle);

				if(!nameMatch)//match?
				{
					//
					//NO MATCH.
					//
					if( variableArgLength )
					{
						//
	        			//check that all required arguments have been dealt with.
	        			//
		        		if( i < expectedArguments
		        			&&
		        			expectedArguments != 0
		        		  )
		        		{
							String reason = name + ".task:\n"
											+ "Usecase for procedure \"" + procedureName + "\"\n"
											+ "contains a <data> element that has a 'name' attribute\n"
											+ "\"" + dataEleName + "\" that doesn't match the name contained\n"
											+ "in the application.xml.";

							modality.error(methodDesc, reason);

							throw (new CompileException(reason) );
						}
						else
						{
							//
			        		//the call has a variable argument length and
			        		//is still going through the arguments.
			        		//
						}//if/else
					}
					else
					{
						String reason = name + ".task:\n"
										+ "Usecase for procedure \"" + procedureName + "\"\n"
										+ "contains a <data> element that has a 'name' attribute\n"
										+ "\"" + dataEleName + "\" that doesn't match the name contained\n"
										+ "in the application.xml.";

						modality.error(methodDesc, reason);

						throw ( new CompileException(reason) );
					}//if/else
				}
				else
				{
					//
					//MATCH.
					//
				}//if/else
			}//if

			//
			//if 'type' attribute is present in '<data>'.
			//
        	if( !dataEleType.equals("") )
        	{
        		//
        		//"context" types for "<data>" will be mapped.
        		//
        		boolean typeMatch = application.checkDataElementTypeAttribute(procedureName, i, dataEle);

        		if(!typeMatch)//match?
        		{
        			//
        			//NO MATCH.
        			//
	        		//if the call allows a variable argument length
	        		//don't throw an exception.
	        		//
	        		if( variableArgLength )
	        		{
	        			//
	        			//check that all required arguments have been dealt with.
	        			//
		        		if( i < expectedArguments
		        			&&
		        			expectedArguments != 0
		        		  )
		        		{
		        			String tttDataType = application.getArgumentType(procedureName, i);
							if(application.isNewComplexWithStringBase(tttDataType))
							{
								tttDataType = "string";
							}
							else if(application.isNewComplexWithOpaqueBase(tttDataType))
							{
								tttDataType = "opaque";
							}//if/else.

		        			String reason = name + ".task:\n"
		        				+ "Usecase for procedure \"" + procedureName + "\"\n"
								+ "contains a <data> element with a 'type' attribute that\n"
								+ "doesn't match the type defined in the application.xml.\n"
								+ "Type from application.xml: \""+tttDataType+"\".\n"
								+ "Type from <data>: \""+dataEleType+"\".";

		        			modality.error(methodDesc, reason);

			        		throw ( new CompileException(reason) );
		        		}
		        		else
		        		{
			        		//
			        		//the call has a variable argument length and
			        		//is still going through the arguments.
			        		//
		        		}//if/else
	        		}
	        		else
	        		{
	        			String tttDataType = application.getArgumentType(procedureName, i);
						if(application.isNewComplexWithStringBase(tttDataType))
						{
							tttDataType = "string";
						}
						else if(application.isNewComplexWithOpaqueBase(tttDataType))
						{
							tttDataType = "opaque";
						}//if/else.

	        			String reason = name + ".task:\n"
		        				+ "Usecase for procedure \"" + procedureName + "\"\n"
								+ "contains a <data> element with a 'type' attribute that\n"
								+ "doesn't match the type defined in the application.xml.\n"
								+ "Type from application.xml: \""+tttDataType+"\".\n"
								+ "Type from <data>: \""+dataEleType+"\".";

	        			modality.error(methodDesc, reason);

						throw ( new CompileException(reason) );
	        		}//if/else
        		}//if
        		else
        		{
        			//
        			//MATCH.
        			//
        		}//if/else.
        	}//if

			//
            //set the argument type from the application.xml
            //
            String type = application.getArgumentType(procedureName, i);

            //
			//map type if it is complex and has a "string"/"opaque" base.
			//
			if( application.isNewComplexWithStringBase(type) )
			{
				//
				//yes. change the type to "string".
				//
				type = "string";
			}
			else if(application.isNewComplexWithOpaqueBase(type))
			{
				type = "opaque";
			}//if/else.

            //
            //temp. used for parameter type mapping of boolean/byte.
            //
            String p_type = type;
			if(application.isNewComplexWithStringBase(p_type))
			{
				p_type = "string";
			}
			else if(application.isNewComplexWithOpaqueBase(p_type))
			{
				p_type = "opaque";
			}
            else if( p_type.equals("boolean") )
            {
            	p_type = "byte";
            }
            else if( p_type.equals("char") )
            {
            	p_type = "byte";
            }
            else if( p_type.equals("char16") )
            {
            	p_type = "short";
            }//if/else

        	//
        	//check that (if present) any 'type' attributes found
        	//in any '<in>' / '<out>' elements are a match and are valid.
        	//
        	//also check that parameter names match.
        	//
        	String type1 = "";
			String type2 = "";
			String p1 = "";
			String p2 = "";
			String inOutType = "";
    		List dataKids = dataEle.getChildren();

    		//
    		//if "<data>" has child elements.
    		//
    		if( dataKids != null )
    		{
	    		for(int a=0; a<dataKids.size(); ++a )
	    		{
	    			com.scapatech.sdom.Element dataChild = (com.scapatech.sdom.Element)dataKids.get(a);

	    			if( dataChild.getQName().getLocalName().equals("in") )
	    			{
	    				type1 = Application.getAttributeValue( dataChild, "type" );

	    				//
						//map type if it is complex and has a "string" base.
						//
						if( application.isNewComplexWithStringBase(type1) )
						{
							//
							//yes. change the type to "string".
							//
							type1 = "string";
						}
						else if(application.isNewComplexWithOpaqueBase(type1))
						{
							type1 = "opaque";
						}//if/else.

	    				if( inOutType.equals("") ) //if empty.
	    				{
	    					inOutType = type1;
	    				}//if

	    				//check for 'parameter'.
	    				p1 = Application.getAttributeValue( dataChild, "parameter" );

	    			}
	    			else if( dataChild.getQName().getLocalName().equals("out") )
	    			{
	    				type2 = Application.getAttributeValue( dataChild, "type" );

	    				//
						//map type if it is complex and has a "string" base.
						//
						if( application.isNewComplexWithStringBase(type2) )
						{
							//
							//yes. change the type to "string".
							//
							type2 = "string";
						}
						else if(application.isNewComplexWithOpaqueBase(type2))
						{
							type2 = "opaque";
						}//if/else.

	    				if( inOutType.equals("") ) //if empty.
	    				{
	    					inOutType = type2;
	    				}//if

	    				//check for 'parameter'.
	    				p2 = Application.getAttributeValue( dataChild, "parameter" );

					}//if
	    		}//for

	    		//
	    		//if both '<in>' and '<out>' carry a 'type' attribute.
	    		//
	    		if( !type1.equals("")
	    			&&
	    			!type2.equals("")
	    			)
	    		{
	    			if( !type1.equals(type2) )
	    			{
	    				//
	    				//'<in>' and '<out>' elements have different types.
	    				//
	    				String reason = name + ".task:\n"
	    							  +"Usecase contains <data> element with <in> and <out> elements that\n"
	    							  +	"have different 'type' attributes in procedure \"" + procedureName + "\".\n"
	    							  + "Type from <in>: \""+type1+"\".\n"
	    							  + "Type from <out>: \""+type2+"\".";

	    				modality.error(methodDesc, reason);

	    				throw ( new CompileException(reason) );
	    			}//if
	    		}//if

	    		//
	    		//if both '<in>' and '<out>' carry a 'parameter' attribute.
	    		//
	    		if( !p1.equals("")
	    			&&
	    			!p2.equals("")
	    		  )
	    		{
	    			if( !p1.equals(p2) )
	    			{
	    				//
	    				//'<in>' and '<out>' elements have different parameters.
	    				//
	    				String reason = name + ".task:\n"
	    							  + "Usecase contains <data> element with <in> and <out> elements that\n"
	    							  +	"have different 'parameter' attributes in procedure \"" + procedureName +  "\".\n"
	    							  + "Name of <in parameter=\"\">: \""+p1+"\".\n"
	    							  + "Name of <out parameter=\"\">: \""+p2+"\".";

	    				modality.error(methodDesc, reason);

	    				throw ( new CompileException(reason) );
	    			}//if
	    		}//if
			}//if

			//
			//set the parameter types if possible (fully mapped).
			//
			String p1Type = "";
			String p2Type = "";
			if(
				!p1.equals("") //if "<in>" has a "parameter" attribute.
				&&
				parameterHash.containsKey(p1) //if there is a 'Parameter' object for it.
			  )
			{
				//
				//"context" types will already be mapped.
				//
				p1Type = parameterHash.get(p1).type;

				if(application.isNewComplexWithStringBase(p1Type))
				{
					p1Type = "string";
				}
				else if(application.isNewComplexWithOpaqueBase(p1Type))
				{
					p1Type = "opaque";
				}//if/else.

			}//if

			if(
				!p2.equals("") //if "<out>" has a "parameter" attribute.
				&&
				parameterHash.containsKey(p2) //if there is a 'Parameter' object for it.
			  )
			{
				//
				//"context" types will already be mapped.
				//
				p2Type = parameterHash.get(p2).type;

				if(application.isNewComplexWithStringBase(p2Type))
				{
					p2Type = "string";
				}
				else if(application.isNewComplexWithOpaqueBase(p2Type))
				{
					p2Type = "opaque";
				}//if/else.

			}//if

			//
			//check that if '<in>' / '<out>' 'type' is present it matches that
			//from:
			//
			//	application (if present)
			//AND
			//'<data>' type (if present).
			//
			if( !type1.equals("") ) //if an "<in>" type is present.
			{
				if( !type.equals("") //if application.xml contains a type.
					&&
					!type1.equals(type) //if "<in>" type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between attribute 'type' in element <in> and\n"
								+ "type from application.xml in procedure \"" + procedureName + "\".\n"
								+ "Type from application.xml: \""+type+"\".\n"
								+ "Type from <in>: \""+type1+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if

				if( !dataEleType.equals("") //if '<data>' contains a type.
					&&
					!type1.equals(dataEleType) //if "<in>" type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between attribute 'type' in element <in> and\n"
								+ "type in element <data> in procedure \"" + procedureName + "\".\n"
								+ "Type from <data>: \""+dataEleType+"\".\n"
								+ "Type from <in>: \""+type1+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if
			}//if

			if( !type2.equals("") ) //if an "<out>" type is present.
			{
				if( !type.equals("") //if application.xml contains a type.
					&&
					!type2.equals(type) //if "<out>" type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between attribute 'type' in element <out> and\n"
								+ "type from application.xml in procedure \"" + procedureName + "\".\n"
								+ "Type from application.xml: \""+type+"\".\n"
								+ "Type from <out>: \""+type2+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if

				if( !dataEleType.equals("") //if '<data>' contains a type.
					&&
					!type2.equals(dataEleType) //if "<out>" type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between attribute 'type' in element <out> and\n"
								+ "type in element <data> in procedure \"" + procedureName + "\".\n"
								+ "Type from <data>: \""+dataEleType+"\".\n"
								+ "Type from <out>: \""+type2+"\".\n";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if
			}//if

			//
			//check (if present) that parameter types match.
			//

			//
			//"<in>" element parameter check.
			//
			if( !p1Type.equals("") ) //if "<in>" parameter present.
			{
				//
				//
				//this is used to compare the <argument type="X"> /
				//"<data type="X">" / "<in type="X">" / "<out type="X">"
				//to the parameter type. all of these will be mapped for "string/opaque"
				//based types. this allows any "string/opaque" based complex type
				//parameter to be assigned to any argument of the same type.
				//
				//for all complex type parameters the "_type_" will be mapped.
				//for all primitive type parameters the "_type_" will NOT be mapped.
				//
				//
				String tempPType = parameterHash.get(p1)._type_;


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//is there a type in the application.xml?
				//
				if( !type.equals("") //if application.xml contains a type.
					&&
					!tempPType.equals(type) //if "<in>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <in> and\n"
								+ "type from application.xml in procedure \"" + procedureName + "\".\n"
								+ "Type from application.xml: \""+type+"\".\n"
								+ "Type from <parameter> \""+p1+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if.


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//does the "<data>" element have a type.
				//
				if( !dataEleType.equals("") //if '<data>' contains a type.
					&&
					!tempPType.equals(dataEleType) //if "<in>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <in> and\n"
								+ "type in element <data> in procedure \"" + procedureName + "\".\n"
								+ "Type from <data>: \""+dataEleType+"\".\n"
								+ "Type from <parameter> \""+p1+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if.


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//does the "<in>" element have a type.
				//
				if( !type1.equals("") //if '<in>' contains a type.
					&&
					!tempPType.equals(type1) //if "<in>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <in> and\n"
								+ "'type' attribute in element <in> in procedure \"" + procedureName + "\".\n"
								+ "Type from <in>: \""+type1+"\".\n"
								+ "Type from <parameter> \""+p1+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if.


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//does the "<out>" element have a type.
				//
				if( !type2.equals("") //if '<out>' contains a type.
					&&
					!tempPType.equals(type2) //if "<in>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <in> and\n"
								+ "'type' attribute in element <out> in procedure \"" + procedureName + "\".\n"
								+ "Type from <out>: \""+type2+"\".\n"
								+ "Type from <parameter> \""+p1+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if.
			}//if.

			//
			//"<out>" element parameter check.
			//
			if( !p2Type.equals("") ) //if "<out>" parameter present.
			{
				//
				//
				//this is used to compare the "<data type="X">" or "<in type="X">"
				//or "<out type="X">" to the parameter type.
				//all of these will be mapped for "string/opaque"
				//based types. this allows any "string/opaque" based complex type
				//parameter to be assigned to any argument of the same type.
				//
				//for all complex type parameters the "_type_" will be mapped.
				//for all primitive type parameters the "_type_" will NOT be mapped.
				//
				//
				String tempPType = parameterHash.get(p2)._type_;


				//
				//BOTH TYPES ARE FULLY MAPPED.
				//
				//is there a type in the application.xml?
				//
				if( !type.equals("") //if application.xml contains a type.
					&&
					!tempPType.equals(type) //if "<out>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <out> and\n"
								+ "type from application.xml in procedure \"" + procedureName + "\".\n"
								+ "Type from application.xml: \""+type+"\".\n"
								+ "Type from <parameter> \""+p2+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if.


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//does the "<data>" element have a type.
				//
				if( !dataEleType.equals("") //if '<data>' contains a type.
					&&
					!tempPType.equals(dataEleType) //if "<out>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <out> and\n"
								+ "type in element <data> in procedure \"" + procedureName + "\".\n"
								+ "Type from <data>: \""+dataEleType+"\".\n"
								+ "Type from <parameter> \""+p2+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if.


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//does the "<in>" element have a type.
				//
				if( !type1.equals("") //if '<in>' contains a type.
					&&
					!tempPType.equals(type1) //if "<out>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <out> and\n"
								+ "'type' attribute in element <in> in procedure \"" + procedureName + "\".\n"
								+ "Type from <in>: \""+type1+"\".\n"
								+ "Type from <parameter> \""+p2+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if


				//
				//BOTH TYPES ARE PARTIALY MAPPED ("string/opaque" only).
				//
				//does the "<out>" element have a type.
				//
				if( !type2.equals("") //if '<out>' contains a type.
					&&
					!tempPType.equals(type2) //if "<out>" parameter type doesn't match it.
				  )
				{
					String reason = name + ".task:\n"
								+ "Mismatch between parameter 'type' in element <out> and\n"
								+ "'type' attribute in element <out> in procedure \"" + procedureName + "\".\n"
								+ "Type from <out>: \""+type2+"\".\n"
								+ "Type from <parameter> \""+p2+"\": \""+tempPType+"\".";

					modality.error(methodDesc, reason);

					throw ( new CompileException(reason) );
				}//if
			}//if
	/***********************/
	/***********************/
	/***********************/
			//
			//end of type checks.
			//




			//
            //reset the 'type' value as only the "string" based complex types should be mapped.
            //
        /*****/
        /*****/
            type = application.getArgumentType(procedureName, i);

            //
			//map type if it is complex and has a "string" base.
			//
			if( application.isNewComplexWithStringBase(type) )
			{
				//
				//yes. change the type to "string".
				//
				type = "string";
			}//if.
		/*****/
		/*****/


            //
            //if the 'type' for the '<data>' obtained from the 'application.xml' is
            //not allowed to be empty, then an exception will have been thrown above.
            //
            if( type.equals("") )
            {
            	//
            	//if this point is reached, the call must have a variable argument length
            	//and therefore the 'type' needs to be extracted from the usecase instead
            	//of the application.xml.
            	//

            	//
            	//try the 'type' from the '<data>' element first.
            	//
            	type = dataEleType;

            	//
	        	//if the type is not in the '<data>' tag, it must be obtained
	        	//from the '<in>' or '<out>' element.
	        	//
	        	if( type.equals("") )
	        	{
	        		type = inOutType;
	        	}//if

	        	//
	        	//get the type from 'Parameter' if possible.
	        	//
	        	if( type.equals("") )
	        	{
	        		type = p1Type;
	        	}//if
	        	if( type.equals("") )
	        	{
	        		type = p2Type;
	        	}//if

	        	//
	        	//if 'type' is still empty throw an exception.
	        	//
            	if( type.equals("") )
            	{
            		String reason = name + ".task:\n"
            					  + "The 'type' for an argument in procedure \"" + procedureName + "\"\n"
            					  + "could not be obtained from the application.xml,\n"
            					  + "<data> element, <in>/<out> element, or parameter data.";

            		modality.error(methodDesc, reason);

            		throw ( new CompileException(reason) );
            	}//if
            }//if

			//
			//check that the 'type' is a valid defined type.
			//
			boolean valid = application.isValidDataType(type);

			if(type.equals("object"))
			{
				//type "object" is not valid.
				valid = false;
			}//if.

			if(!valid)
			{
				String reason = name + ".task:\n"
							+ "<data> element in procedure \"" + procedureName + "\" is not of a valid data type \"" + type + "\".";

				modality.error(methodDesc, reason);

				throw ( new CompileException(reason) );
			}//if

        	//
            //create a new Argument object.
            //
            Argument argument = new Argument();

			//
	        //compile the "<data>" element into the 'Argument' object.
	        //
	        //subsequent calls will be made to:
	        //		"compileInOut()",
	        //		"compileStringSequence()",
	        //		"compileComplex()", etc...
	        //
            compileData( dataEle, argument, type );

			//
	        //add the newly compiled Argument object to the Arguments object.
	        //
            arguments.actuals.addElement(argument);

        }//for. (iterate across all <data> elements)




        if (tempStringCount > maxStringCount)
        {
            maxStringCount = tempStringCount;
        }//if

        //
        // Get the wait time variable
        //

        if (!dummy)
        {
			if (TRACE_EXECUTION_HISTORY_APIS) {
				markBuffer.append(LINE_TERM + "trace string \"API_START\", string \""+procedureName+"\", int 0, string \"API_START\";");
			}

        	//
            //create the beginning of the sea code for the call.
            //

            //Don't use this:
            //markBuffer.append(LINE_TERM + "call %tmp, ::" + procedureName);

            //Use this instead. It adds the connecter name to the procedure name:
			markBuffer.append(new StringBuffer().append(LINE_TERM).append("call %tmp, ::").append(application.getApplicationName()).append(".").append(procedureName).toString());
        }
        else
        {
        	//
            // Stick in a wait instead of the call if 'dummy' is true.
            //

            //
            // the code below has been changed to check if the 'startTime' and
            // 'endTime' attributes are present in a '<call>' tag.
            // if so they will be used to calculate the dummy wait time.
            //

            //
			//check if the 'startTime'/'endTime' attributes are present.
			//
			if(	startTime.equals("")
				||
				endTime.equals("")
			  )
			{
				//
				//no the 'startTime' and 'endTime' attributes aren't present.
				//so use the 'duration' attribute.
				//

				String attDuration = Application.getAttributeValue(element, "duration");

				//
				//if no 'duration' attribute just use a default 1 milli-second.
				//
				if( attDuration.equals("") )
				{
					attDuration = "1";
				}//if

				int duration = 1;

				try
				{
					duration = Integer.valueOf(attDuration).intValue();
				}
			    catch (NumberFormatException e)
			    {
			        //
			        //do nothing if the 'duration' attribute value is not valid.
			        //
			        duration = 1;
			    }//try/catch

				if (duration > 0)
				{
				    markBuffer.append(LINE_TERM + "readtimer %tmp;");
				    markBuffer.append(LINE_TERM + "add %tmp, %tmp, int " + duration + ";");
				    markBuffer.append(LINE_TERM + "waittimer %tmp;");
				}//if
	         }
	         else
			 {
			 	//
			 	//yes the 'startTime' and 'endTime' attributes are present.
			 	//calculate the call duration.
			 	//
				try
				{
					//
					//calculate the start/end times and check (if present) that
					//the 'duration' attribute equals the calculated duration time.
					//
					java.sql.Timestamp startTS = java.sql.Timestamp.valueOf(startTime);
					java.sql.Timestamp endTS = java.sql.Timestamp.valueOf(endTime);
					long s = startTS.getTime();
					long e = endTS.getTime();
					long long_diff = e - s;
					int diff = (int)long_diff; //duration will be an 'int'.

					String attDuration = Application.getAttributeValue(element, "duration");
					int duration = -1;
					if(!attDuration.equals(""))//if not empty.
					{
						try
						{
	                		duration = Integer.valueOf(attDuration).intValue();

	                	}
	                	catch(NumberFormatException nfe)
	                	{
	                		//
	                		//'duration' attribute is not valid.
	                		//
	                		duration = -1;
	                	}//try/catch
					}//if

					if(duration != -1)//if 'duration' attribute value is valid and present.
					{
						//
						//check if there is a difference between calculated and actual value.
						//
						if(! (diff == duration) )
						{
							String warning = name + ".task:\n"
										   + "WARNING: Mismatch calculating dummy wait time.\n"
										   + "<call> \"" + procedureName + "\" attribute 'duration' value \"" + duration + "\" ms doesn't\n"
										   + "match the calculated value from the 'startTime'\n"
										   + "and 'endTime' attributes: \"" + diff + "\" ms.\n"
										   + "Using calculated dummy wait time.";

							modality.warning(methodDesc, warning);
						}//if
					}//if

					//
					//make sure that the calculated value is at least 1 milli-second.
					//
					if( diff <=0 )
					{
						//set to 1 milli-second
						diff = 1;
					}//if

					//
					//this bit is the same as for if only the 'duration' attribute was present
					//except the calculated time is used instead.
					//
					if (diff > 0)
	                {
	                    markBuffer.append(LINE_TERM + "readtimer %tmp;");
	                    markBuffer.append(LINE_TERM + "add %tmp, %tmp, int " + diff + ";");
	                    markBuffer.append(LINE_TERM + "waittimer %tmp;");
	                }//if
				}
				catch(Throwable ex)
				{
					String reason = name + ".task:\n"
								  + "WARNING: Unable to replace <call> \"" + procedureName + "\" with a dummy wait.\n"
								  + "The 'startTime'/'endTime' attributes of <call> \n"
								  + "\"" + Application.getAttributeValue(element,"procedure") + "\" are not in a valid format.\n"
								  + "Using default 1 ms dummy wait time.";

					modality.warning(methodDesc, reason);

					//
					//use the default 1 milli-second wait.
					//
					markBuffer.append(LINE_TERM + "readtimer %tmp;");
	                markBuffer.append(LINE_TERM + "add %tmp, %tmp, int 1;");
	                markBuffer.append(LINE_TERM + "waittimer %tmp;");
				}//try/catch
        	}//if/else

			if (TRACE_EXECUTION_HISTORY_APIS) {
				markBuffer.append(LINE_TERM + "trace string \"API_START\", string \""+procedureName+"\", int 0, string \"API_START\";");
			}

         	//
            // Stick in a nul call if 'dummy' is true.
            //
            markBuffer.append(LINE_TERM + "call %tmp, ::" + "nul");
        }//if/else


		/*****************************/
		com.scapatech.sdom.Element procEle = application.getProcedureElement(procedureName);

		String selfdescribeAtt = Application.getAttributeValue(procEle,"selfdescribe");

		boolean selfdescribe = false;

		int required_arguments = application.getNumberOfRequiredArguments(procedureName);

		if(selfdescribeAtt.equals("true"))
		{
			selfdescribe = true;
		}//if.
		/*****************************/


        //
        //now write the SEA for the "<data>" nodes in the "<call>".
        //after all the required "<arguments>" have been processed a
        //check is done on the "<procedure>" attribute 'selfdescribe'.
        //if this is set to 'true' the "<call>" attributes 'class', 'function',
        //and 'signature' need to be placed in the SEA call. this happens before
        //any variable arguments are handled.
        //there are 3 cases that need to be handled here:
        //(when 'selfdescribe' is 'true').
        //
        //		(a) "<call>" has ZERO "<data>" nodes.
        //
        //		(b) "<call>" has more than the required "<argument>" nodes
        //			(minimum of 1 "<data>" node).
        //
        //		(c) "<call>" has only the required "<argument>" nodes
        //			(minimum of 1 "<data>" node).
        //


		if( selfdescribe && (arguments.actuals.size()==0))
		{
			//
			//(a) 'selfdescribe' AND zero "<data>" nodes.
			//

			//
			//in this case the 'for' loop below will not be entered
			//so need to handle here.
			//

			//
    		//insert the values of the "<call>" attributes 'class', 'function', and 'signature'
    		//into the SEA call.
    		//
    		String class_attr = Application.getAttributeValue(element,"class");
    		String function_attr = Application.getAttributeValue(element,"function");
    		String signature_attr = Application.getAttributeValue(element,"signature");

    		//
    		//allow the 3 attributes to be empty strings.
    		//

    		markBuffer.append(", string \"" + class_attr + "\"");
    		markBuffer.append(", string \"" + function_attr + "\"");
    		markBuffer.append(", string \"" + signature_attr + "\"");
		}
		else
		{
			//
	        //create the sea code for the call arguments.
	        //
	        for (int i=0; i<arguments.actuals.size(); i++)
	        {
	        	if( selfdescribe && (i==required_arguments) )
	            {
	            	//
	        		//(b) 'selfdescribe' AND more than the 'required' "<argument>" nodes.
	        		//

	        		//all the required arguments (if any) have been handled.
	        		//
	        		//insert the values of the "<call>" attributes 'class', 'function', and 'signature'
	        		//into the SEA call.
	        		//
	        		String class_attr = Application.getAttributeValue(element,"class");
	        		String function_attr = Application.getAttributeValue(element,"function");
	        		String signature_attr = Application.getAttributeValue(element,"signature");

	        		//
	        		//allow the 3 attributes to be empty strings.
	        		//

	        		markBuffer.append(", string \"" + class_attr + "\"");
	        		markBuffer.append(", string \"" + function_attr + "\"");
	        		markBuffer.append(", string \"" + signature_attr + "\"");
	            }//if.


				//
				//write the SEA for the "<data>" node.
				//
	            Argument argument = (Argument) arguments.actuals.elementAt(i);
	            markBuffer.append(", " + argument.actual);


	            if( selfdescribe && (i==(arguments.actuals.size()-1)) && (i==(required_arguments-1)) )
	            {
					//
					//(c) 'selfdescribe' AND equal number of "<argument>" and "<data>" nodes.
					//

	        		//
	        		//insert the values of the "<call>" attributes 'class', 'function', and 'signature'
	        		//into the SEA call.
	        		//
	        		String class_attr = Application.getAttributeValue(element,"class");
	        		String function_attr = Application.getAttributeValue(element,"function");
	        		String signature_attr = Application.getAttributeValue(element,"signature");

	        		//
	        		//allow the 3 attributes to be empty strings.
	        		//

	        		markBuffer.append(", string \"" + class_attr + "\"");
	        		markBuffer.append(", string \"" + function_attr + "\"");
	        		markBuffer.append(", string \"" + signature_attr + "\"");
	            }//if.
	        }//for
		}//if/else.

		//
		// this is for any application which has autoresonation ability.  An extra argument
		// will be passed into every call made.
		//
		if( autoresonates )
		{
			markBuffer.append(", %extra_autoresonate, %extra_bandwidth, %extra_wait_multiplier, %task_seq_picker");
		} //if

        markBuffer.append(";");

        //
        //create the API failure handling sea code
        //
        if (!modality.getTest().taskLevelErrorReporting)
        {
			// keep track of the api call position
    	    markBuffer.append(LINE_TERM + "add %api_position, %api_position, int 1;");

			// keep track of the api call position
	        markBuffer.append(LINE_TERM + "skip %tmp;");
    	    markBuffer.append(LINE_TERM + "trace string \"API_FAIL\", string \""+ procedureName +"\", %api_position, string \"API_FAIL\";");

        }//end if

		if (TRACE_EXECUTION_HISTORY_APIS) {
			markBuffer.append(LINE_TERM + "trace string \"API_FINISH\", string \""+procedureName+"\", %tmp, string \"API_FINISH\";");
		}

		// keep track of the api call position
//        markBuffer.append(LINE_TERM + "skip %%%HYADES_TRACE_API_CALLS;");
//        markBuffer.append(LINE_TERM + "gt %tmp2, %tmp, int 0;");

		/*
		if (TRACE_EXECUTION_HISTORY_API_CALLS) {
	        markBuffer.append(LINE_TERM + "mul %tmp2, %%%HYADES_TRACE_API_CALLS, %tmp;");
	        markBuffer.append(LINE_TERM + "skip %tmp2;");
		    markBuffer.append(LINE_TERM + "traceh %%%HYADES_INVOCATION_EVENT, %myindex, string \""+modality.getNiceName()+"\", string \""+ modality.getNiceName() +" - "+ procedureName +"\", string \"unsuccessful\", string \"unknown\";");

	        markBuffer.append(LINE_TERM + "eq %tmp2, %tmp, int 0;");
			markBuffer.append(LINE_TERM + "mul %tmp2, %%%HYADES_TRACE_API_CALLS, %tmp2;");
	        markBuffer.append(LINE_TERM + "skip %tmp2;");
		    markBuffer.append(LINE_TERM + "traceh %%%HYADES_INVOCATION_EVENT, %myindex, string \""+modality.getNiceName()+"\", string \""+ modality.getNiceName() +" - "+ procedureName +"\", string \"successful\", string \"unknown\";");
		}
		*/

		//
        //create the error handling sea code.
        //
        markBuffer.append(LINE_TERM + "skip %tmp;");
        markBuffer.append(LINE_TERM + "add %" + name + ".fail, %" + name + ".fail, int 1;");

        //
        //each sub-sequence timer has its own fails counter.
        //
        Enumeration e = modality.getTimerManager().getTimers().elements();
        while (e.hasMoreElements())
        {
        	SSTimer timer = (SSTimer)e.nextElement();

            if (timer.isActive())
            {
                markBuffer.append(LINE_TERM + "skip %tmp;");
                markBuffer.append(LINE_TERM + "add %" + name + ".timer" + timer.getIndex() + ".fails, %" + name + ".timer" + timer.getIndex() + ".fails, int 1;");
            }//if
        }//while

        markBuffer.append(LINE_TERM);

    }//function


    /**
     *  Compiles a data element into an <code>Argument</code> object.
     *
     *  @param element      The SDOM Element describing the data.
     *  @param argument     The <code>Argument</code> into which the data element is to be compiled.
     *  @param type         A String describing the data "type" (from definition in "application.xml").
     *  @exception CompileException  error.
     */
    private void compileData(com.scapatech.sdom.Element element, Argument argument, String type) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compileData";
    	//
        //MT STRING FIX
        //
        maxStringLength = 0;
		tempStringLength = 0;

        //
        //these are used to determine the in/out type.
        //
        boolean simpleInOut = false;
        boolean stringSequenceIn = false;
        boolean complexInOut = false;

        //
        //this is a replacement for the above code.
        //
        // Loop through the data element's child nodes
        //

        List childList = element.getChildren();
        if ( childList == null )
        {
            String reason = name + ".task:\n"
            			+ "<data> element has zero children.";

            modality.error(methodDesc, reason);

            throw ( new CompileException(reason) );
        }//if

        //
        //get the "<in>" and "<out>" elements for this "<data>" element.
        //
        boolean doneIn = false;
        boolean doneOut = false;
        List<com.scapatech.sdom.Element> inoutsList = new ArrayList<com.scapatech.sdom.Element>();
        for (int a=0; a<childList.size(); ++a)
        {
            if( doneIn && doneOut )
            {
                //got the "<in>" and "<out>" elements so break (may have '<describe>' etc. elements).
                break;
            }//if

            com.scapatech.sdom.Element current = (com.scapatech.sdom.Element)childList.get(a);
            com.scapatech.sdom.QName currentQ = current.getQName();
            String currentStr = currentQ.getLocalName();
            if( currentStr.equals("in") )//check for "<in>".
            {
                inoutsList.add(current); //add to list.
                doneIn = true;
            } else if( currentStr.equals( "out" ) )//check for "<out>".
            {
                inoutsList.add(current); //add to list.
                doneOut= true;
            }//if/else
        }//for

        //
        //create a Vector to hold the fragments of the in/out elements.
        //
        //If the in/out is NOT parameterised the actual value will be put in the vector.
        //Else if the in/out IS parameterised the Element object itself will be put in the vector.
        //
        Vector fragments = new Vector();

        //
        // since "<data>" elements can have both "<in>" and "<out>" tags,
        // need to check here for the this AND then call "compileXXXXXXInOut()"
        // passing in the same "fragments" vector.
        //
        //
        // in TaskLanguage2.0 there is no distinction between 'in' and 'inout'
        // arguments. possible cases are:
        //
        //		1.	If an '<in>' argument DOESN'T change during call  execution
        //			there will be no need for an '<out>' snapshot.
        //
        //		2.	If an '<in>' argument DOES change during call execution
        //			there will be a need for an '<out>' snapshot.
        //
        //		3.	A 'true' '<out>' will have no '<in>' as it is the return value
        //			from a call execution.
        //
		// iterate across the '<in>' / '<out>' elements for this '<data>'.
		//
		for (int i = 0; i < inoutsList.size(); i++)
		{
        	//
        	//this will be set to 'true' if the in/out data is a 'simpleType'
        	//and/or
        	//the in/out data element has a value.
        	//
        	boolean case1 = false;

            com.scapatech.sdom.Element ele = inoutsList.get(i);
            //com.scapatech.sdom.QName qEle = ele.getQName();
            //String qEleStr = qEle.getLocalName();

            //
            //determine how to handle the type of the "<in>" / "<out>".
            //it will be handled by one of:
            //		"compileInOut()" then "collect()",
            //		"compileStringSequence()" then "collectStringSequence()",
            //		"compileComplexType()" then "collectComplex()".
            //
            //get the first child of this "<in> / <out>" element.
            //this will be used to determine if the in/out contains a
            //serialization of a complex type OR a sequence of "<string>"
            //elements OR if it should be handled in the normal way.
            //
            com.scapatech.sdom.Element testEle = null; //first child element of 'ele'.
            String testEleStringName = "";			   //first child element name.
            List tempList = ele.getChildren();         //list of 'ele' child elements.

            if ( tempList != null )
            {
            	//
            	//may be a complex type serialization OR string sequence
            	//which will be checked for later.
            	//
                testEle = (com.scapatech.sdom.Element)tempList.get(0);
                testEleStringName = testEle.getQName().getLocalName();
            }
            else
            {
                //
                //the in/out element has ZERO children.
                //check if it has a value.
                //
                if( !ele.hasValue() )
                {
                	//
                	//no value either.
                	//is it a parameter?
                	//
                	String pTest = Application.getAttributeValue(ele, "parameter");
                	if( pTest.equals("") )
                	{
                		//
                		//zero children, no value, and is not a parameter.
                		//is it a complex type with no fields?
                		//if not must throw a exception.
                		//
                		if( !application.isNewComplexType(type) )
                		{
	                		String reason = name + ".task:\n"
	                					+ "An <in> / <out> element has: zero child tags,\n"
	                					+ "no value, and is not a parameter.";

	                		modality.error(methodDesc, reason);

	                		throw ( new CompileException(reason) );
	                	}//if.
                	}
                	else
                	{
                		//
                		//in/out data element has no value but is a parameter.
                		//

                		//
                		//if it is a parameterised complex type, do not set 'case1' to 'true'
                		//and therefore 'compileComplexInOut()' will be called.
                		//
                		if( !application.isNewComplexType(type) )
                		{
	                		//
	                		//set 'case1' to 'true'.
	                		//
	                		case1 = true;
                		}
					}//if
                }
                else
                {
                	//
                	//element has a value.
                	//
            		//if it is a complex type with zero fields (child elements), do not set 'case1' to 'true'
            		//and therefore 'compileComplexInOut()' will be called.
            		//
            		if( !application.isNewComplexType(type) )
            		{
	                	//
	                	//in/out data element has value. set 'case1' to 'true'.
	                	//
	                	case1 = true;

	                }//if.

				}//if

            }//if/else

            //
            //if "<in>" has a parameter attribute, and a "<string>" sequence
            //the parameter will be used (the "compileInOut" NOT "compileStringSequence()" ).
            //
            String pt = Application.getAttributeValue( ele, "parameter" );
            if(
				ele.getQName().getLocalName().equals("in") //if "<in>".
				&&
				(!application.isNewComplexType(type) && testEleStringName.equals( "string" ) && !case1) //if "<string>".
				&&
				!pt.equals("") //if there is a parameter attribute on the "<in>".
			  )
            {
            	//
            	//use the "compileInOut()" not "compileStringSequence()".
            	//
            	case1 = true;
        	}//if

			//
			//CASE 1.
			//
			//"<in>" / "<out>" has only a value and therefore ZERO children.
			//
			//eg. <in parameter="P0">"3B126BD1"</in>.
			//
            if ( case1 )
            {
                //
                //this will be handled in the normal way.
                //
                // Compile the '<in>' or '<out>' sdom element into the fragments vector.
                //
                // if both an "<in>" and an "<out>" are present and both only
                // have values, it is the "<in>" value that should be used.
                //
                // check1:
                //		if there is an "String" object in 'fragments'.
                //		then this is the second element to be dealt with.
                //
                if( fragments.size() == 1 )
                {
                	//
                	//the first element dealt with had only a "String" value (not a parameter).
                	//
                	if( fragments.elementAt(0).getClass().getName().equals("java.lang.String") )
                	{
                		//
                		//is the "String" from the "<in>" or the "<out>"?
                		//
                		if( ele.getQName().getLocalName().equals("in") )
                		{
                			//
                			//the current "ele" is the "<in>" so use it
                			//instead of the "String" value from the "<out>"
                			//that is in the "fragments".
                			//
                			fragments.clear(); //empty "fragments".
                		}//if
                	}//if
                }//if

                compileInOut(ele, fragments, type);

                simpleInOut = true;

				continue; //may be a '<data>' with '<in>' and '<out>' snapshots.
            }
            //
            //CASE 2.
            //
            //"<in>" / "<out>" contains a sequence of "<string>" elements.
            //
            //eg. <in parameter="P0" type="string">
            //			<string>Hello</string>
            //			<string>Steven</string>
            //	  </in>
            //
            else if (
            			testEleStringName.equals( "string" ) //name of element is "string".
            			&&
            			!application.isNewComplexType(type) //not complex type serialization.

					) //"<in>" / "<out>" has a sequence of "<string>" elements.
            {
            	//
            	//can only have an "<in>" string sequence.
            	//
            	if( !ele.getQName().getLocalName().equals("in") ) //if NOT an "<in>".
            	{
            		//
            		//not an "<in>" element.
            		//
					String whoops = name + ".task:\n"
									+ "<data> element contains sequence of <string>\n"
									+ "elements not contained inside an <in> element.";

					modality.error(methodDesc, whoops);

					throw ( new CompileException(whoops) );
            	}//if

                //
                //check that 'ele' does have children.
                //
            	if( !type.equals("string") )
				{
					//
					//'<data>' type isn't "string" but contains a sequence of "<string>" elements.
					//
					String whoops = name + ".task:\n"
									+ "<data> element contains sequence of <string>\n"
									+ "elements but the type is not declared as 'string'.";

					modality.error(methodDesc, whoops);

					throw ( new CompileException(whoops) );
				}//if

                //
                //need to handle sequence of "<string>" elements for TaskLanguage2.0.
                //
                compileStringSequenceIn(ele, fragments, type);

				stringSequenceIn = true;

				//
				//CANNOT be a '<data>' with '<in>' and '<out>' snapshots.
				//
				//continue anyway as an exception will be thrown if
				//an "<out>" is found.
				//
				continue;
            }

            //
            //the in/out data element contains a complex type serialization.
            //
            //CASE 3.
            //
            //"<in>" / "<out>" contains a sequence of elements which represent a
            //complex type serialization.
            //
            //eg.	<in parameter="P0">
            //			<title type="String">"Lord Steven"</title>
            //			<age type="int">24</age>
            //		</in>
            //
            else if( application.isNewComplexType(type) )//must be a serialization of a complex type.
            {
                //
                //need to handle the complex type elements for TaskLanguage2.0.
                //
                compileComplexInOut( ele, fragments, type);

				complexInOut = true;

				continue; //may be a '<data>' with '<in>' and '<out>' snapshots.
            }

            //
            //bad "<in>" / "<out>".
            //
            else
            {
            	String whoops = name + ".task:\n"
								+ "<data> element contains an <in> / <out>\n"
								+ "element of type \"" + type + "\" that has an\n"
								+ "invalid content.";

            	modality.error(methodDesc, whoops);

				throw ( new CompileException(whoops) );
            }//if/else.
		}//for

        //
        //
        //   Depending on the type of in/out:
        //
        //  1. sequences of "<string>" elements,
        //  complex type elements.
        //
        //  2. the fact that there is no distinction
        //  between in and inout arguments in
        //  TaskLanguage2.0, "<data>" elements can have both
        //  "<in>" and "<out>" snapshots elements.
        //
        //	3. complex type serializations.
        //
        //	one of the 'collectXXX()' functions will be called.
        //
		//call the correct 'collect' function.
		//this need only be done if there are in/out elements for this "<data>".
		//
		if( fragments.size() != 0 )
		{
			if(simpleInOut)
			{
				//
				//if "<data>" contains both an "<in>" and an "<out>"
				//that only contain values, the value of the "<in>" will
				//be used. if either is parameterised then the parameter will
				//be used.
				//
	        	collect(fragments, argument, type);
	        }
	        else if(stringSequenceIn)
	        {
	        	//
	        	//can only be "<data>" with a single "<in>".
	        	//
	            boolean isNewStringVar = collectStringSequence(fragments, argument, type);

	        	//
		        //MT STRING FIX
		        //
	        	if (isNewStringVar)
	        	    m_string_sequence_list.add(new Integer(maxStringLength));
	        }
	        else if(complexInOut)
	        {
	        	//
	        	//can only be "<data>" with an "<in>" OR "<out>", NOT BOTH.
	        	//if BOTH appear then only the "<in>" will be dealt with in
	        	//the "collectComplex()" call.
	        	//
	        	collectComplex(fragments, argument, type);
	        }//if/else
	     }//if

	    //
        //MT STRING FIX
        //
        maxStringLength = 0;
		tempStringLength = 0;

    }//function


    /**
    *   Compile an in/out SDOM Element.
    *
    *   @param dataElement              A "<in>" / "<out>" SDOM Element.
    *   @param fragments                A Vector.
    *   @param type                     The "type" of the "<in>" / "<out>" child element.
    *   @exception CompileException     error.
    */
    private void compileInOut(com.scapatech.sdom.Element element, Vector fragments, String type) throws CompileException
    {
        com.scapatech.sdom.QName qEle = element.getQName();
        String qEleStr = qEle.getLocalName();

        if( (! qEleStr.equals("in")) && (! qEleStr.equals("out")) )
        {
            throw new CompileException("Encountered unexpected element tag " + qEleStr + " in data.");
        }//if

        String attParameter = Application.getAttributeValue(element, "parameter");

        //
        // CASE 1.
        //		an '<in>' or '<out>' which IS NOT a parameter.
        //		get the value for this element and add to the
        //		fragments vector.
        //
        if( attParameter.equals("") )//NOT a parameterised in/out
        {
            //
            // (note that this function is only called if the "<in>" / "<out>"
            // IS NOT a complex type OR a sequence of "<string>" elements).
            // also note that nested '<in>'s ARE NOT allowed in TaskLanguage2.0
            // therefore the "<in>" / "<out>" must have a value.
            //
            if( element.getElmtVal() != null )//if SDOM Element has a value ( eg. "<in>"888"</in>").
            {
                //
                //get the Value
                //
                com.scapatech.sdom.ElmtVal val = element.getElmtVal();
                if( val == null )//null check.
                {
                    String reason = name + ".task:\n"
                    			+ "<in> element has no value.";
                    throw ( new CompileException(reason) );
                }//if
                String valStr = val.getValueString();

                //valStr = Application.removeQuotes(valStr);//remove quotes.

                /**
                 *	WORK_TO_BE_DONE
                 *
                 *	validate the value?
                 *
                 *	Note that the 'type' will not have been
                 *	mapped to the correct scapa engine type yet.
                 *
                 */

				//
				//if the type of the data element is 'boolean' or 'char' the value will
				//need to be mapped to short/byte (as in 'compileParameter()' ).
				//
				//if the type is a new primitive type, the mapping need to be done.
				//
				if( !application.isNewPrimitiveType(type).equals("") )
				{
					type = application.isNewPrimitiveType(type);
				}//if

				//
				//map type if it is complex and has a "string" base.
				//
				if( application.isNewComplexWithStringBase(type) )
				{
					//
					//yes. change the type to "string".
					//
					type = "string";
				}
				else if( type.equals("boolean") )
				{
					//
					//change the "true"/"false" to a '0' or '1'.
					//
					if( valStr.equals("true") )
					{
						valStr = "1";
					}
					else
					{
						valStr = "0";
					}//if/else
				}
				else if( type.equals("char") )
				{
					//
					//since characters in the usecase will not appear in numeric form,
					//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
					//(unsigned  8 / 16 bits).
					//
					//if signed 8 /16 bit character types are required the numeric value
					//of the character will need to be stored in the usecase. this could
					//then be made into a number in the SEA by just using the String value.
					//
					if(valStr.length() > 0)
					{
						char tempChar = valStr.charAt(0);

						//
	                	//modify the numeric value if required.
	                	//
	                	int i = (int)tempChar;
	                	if( i > 127 )
	                	{
	                		i = i - 128;
	                		i = i * -1;
	                	}//if

						valStr = String.valueOf( ((byte)i) );
					}
					else
					{
						//empty string value.
						valStr = "0";
					}//if/else.
				}
				else if( type.equals("char16") )
				{
					//
					//since characters in the usecase will not appear in numeric form,
					//the ranges of a SCAPA 'char' are (0-255) and 'char16' (0-65535)
					//(unsigned  8 / 16 bits).
					//
					//if signed 8 /16 bit character types are required the numeric value
					//of the character will need to be stored in the usecase. this could
					//then be made into a number in the SEA by just using the String value.
					//
					if(valStr.length() > 0)
					{
						char tempChar = valStr.charAt(0);

						//
	                	//modify the numeric value if required.
	                	//
	                	int i = (int)tempChar;
	                	if( i > 32767 )
	                	{
	                		i = i - 32768;
	                		i = i * -1;
	                	}//if

						valStr = String.valueOf( ((short)i) );
					}
					else
					{
						//empty string value.
						valStr = "0";
					}//if/else.
				}//if/else

                fragments.addElement( valStr );
            }
            else //SDOM Element has no value (is empty).
            {
            	//
            	//shouldn't be possible to get here but just in case.
            	//
            	//this is ok for "string" type only as it will be a string with zero characters.
            	//for any other type this will cause an error later on.
            	//
            	//whenever a value is extracted from the SDOM it should be validated to
            	//make sure it is correct for the given data type. this could be done
            	//in the parser or in the TestBench code.
            	//
                fragments.addElement("");
            }//if/else
        }
        //
        //CASE 2.
        //		an '<in>' or '<out>' which IS a parameter.
        //		put the element object into the fragments vector.
        //
        else    //IS a parameterized in/out
        {
            fragments.addElement(element);
        }//if/else
    }//function


    /**
    *   This function will compile a complex type element.
    *
    *   @param dataElement          The "<in>" / "<out>" SDOM Element wrapping the complex type elements.
    *   @param fragments            A Vector.
    *   @param type                 The "type" of the "<in>" / "<out>" child.
    *   @exception CompileException error.
    */
    private void compileComplexInOut(com.scapatech.sdom.Element element, Vector fragments, String type) throws CompileException
    {
		//
		//similar to'compileInOut()'.
		//
		//check if the in/out is a parameter.
		//

		String param = Application.getAttributeValue( element, "parameter");

		if( param.equals("") )
		{
			//
			//	CASE 1:
			//
			//	NOT a parameterised in/out.
			//
			//	just put the element object into the fragments vector.
			//
			fragments.add( element );
		}
		else
		{
			//
			//	CASE 2:
			//
			//	IS a parameterised in/out.
			//
			//	just put the element object into the fragments vector.
			//
			fragments.add( element );

		}//if/else.

    }//end 'compileComplexInOut' function.


    /**
    *   This function will compile a '<in>' element containing a sequence of "<string>" elements.
    *
    *   @param dataElement                      The "<in>" SDOM element wrapping the sequence of "<string>" elements.
    *   @param fragments                        A Vector.
    *   @param type                             The "type" of the "<in>" child.
    *   @exception CompileException             error.
    */
    private void compileStringSequenceIn( com.scapatech.sdom.Element element, Vector fragments, String type)throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::compilingStringSequenceIn";
    	
    	List elementChildren = element.getChildren();

    	if(elementChildren == null)//null check.
    	{
    		//
    		//shouldn't be possible to get here as if this function is called then
    		//the 'element' "<in>" must have child '<string>' elements.
    		//
    		//just return.
    		//
    		return;
    	}//if

    	//
    	//iterate across all the elements.
    	//this will add either 'java.lang.String' or 'com.scapatech.sdom.Element'
    	//to the 'fragments' vector for this String Sequence '<in>'.
    	//
    	for ( int i=0; i<elementChildren.size(); i++ )
    	{
    		String el_name = ((com.scapatech.sdom.Element)elementChildren.get(i)).getQName().getLocalName();

    		//
    		//check that the Element is a "<string>"
    		//
    		if ( el_name.equals("string") )
    		{
    			com.scapatech.sdom.Element child = (com.scapatech.sdom.Element) elementChildren.get( i );
    			String stringParameter = Application.getAttributeValue( child, "parameter" );

    			if ( stringParameter.equals("") )
    			{
    				//
    				// Then this IS NOT parameterised
    				//
    				com.scapatech.sdom.ElmtVal ev = child.getElmtVal();
    				String elementValue = "";

    				//
    				//do not allow "<string>" elements to have no value.
    				//there should at least be "".
    				//
    				if( ev != null )//null check.
    				{
    					elementValue = ev.getValueString();
    				}
    				else
    				{
    					//
    					//<string> has no value.
    					//
    					String reason = name + ".task:\n"
		        					+ "Contains a <string> element with no value.";		        					;

		        		modality.error(methodDesc, reason);

		        		throw ( new CompileException(reason) );

					}//if/else

    				//elementValue = Application.removeQuotes(elementValue); //remove quotes.

    				fragments.add( elementValue );
    			}
    			else
    			{
    				//
    				// Then this IS parameterised, in which case we add the "<string>" Element
    				//
    				fragments.add( child );
    			}//if/else
    		}
    		else
    		{
    			//
    			//no. it is not a "<string>" element.
    			//it shouldn't be possible to get here as "<in>" containing
    			//a string sequence can only have "<string>" as child elements
    			//
				String reason = name + ".task:\n"
    					+ "Unknown element \"" + el_name + "\" found in sequence\n"
    					+ "of <string> elements.";		        					;

    			modality.error(methodDesc, reason);

	    		throw ( new CompileException(reason) );
			}//if/else
    	}//for
    }//end 'compileStringSequenceInOut' function.


    /**
    *   @param fragments    A Vector.
    *   @param argument     An Argument.
    *   @param type         A String.
    *   @exception CompileException     error.
    */
    private void collect(Vector fragments, Argument argument, String type) throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::collect";
    	
    	//
        // Size of fragments vector will be at least 1
        //
        //this is called after 'compileInOut()'.
        //the '<data>' element has in/out with a value.
        //
        //the fragments vector should only have either '<in>' and/or '<out>' element objects
        //which have a value OR a String object.
        //
        //if the '<data>' element has either a sequence of '<string>' elements
        //OR a is a complex type serialization, it will have been handled by
        //'compileStringSequenceInOut' OR 'compileComplexInOut' which in turn
        //will do what this does for '<in>' / '<out>' with a value.
        //
        //make sure the size of the fragments vector is no more than 2 and contains
        //either:
        //		com.scapatech.sdom.task.InElement,
        //		com.scapatech.sdom.task.OutElement,
        //		java.lang.String.
        //
        boolean ok = false;
        String badType = "";
        if( fragments.size() <= 2 )//should be 2 or less.
        {
        	ok = true;

        	for(int a=0; a<fragments.size();++a)
        	{
        		Object test = fragments.elementAt(a);
        		if( !test.getClass().getName().equals("java.lang.String")
        		    &&
        			!test.getClass().getName().equals("com.scapatech.sdom.task.InElement")
        			&&
        			!test.getClass().getName().equals("com.scapatech.sdom.task.OutElement")
        		  )
        		{
        			ok = false;
        			badType = test.getClass().getName();
        			break; //no point in checking for the other <in> / <out> so break.
        		}//if
        	}//for
        }//if

        boolean pOther = false;
        if( fragments.size() == 2 )
        {
        	Object tObj = fragments.elementAt(1);
        	if( tObj.getClass().getName().equals("com.scapatech.sdom.task.OutElement")
        		||
        		tObj.getClass().getName().equals("com.scapatech.sdom.task.InElement")
        	   )
        	{
        		String isPa = Application.getAttributeValue( (com.scapatech.sdom.Element)tObj, "parameter");
        		if( !isPa.equals("") )
        		{
        			//
        			//the other element is parameterised so use it.
        			//
        			pOther = true;
        		}//if
        	}//if
        }//if

		//
		//if the other element is parameterised use it.
		//
		int indexy = 0;
		if( pOther )
		{
			//
			//yes. use the other element.
			//
			indexy = 1;
		}//if

        if( !ok )
        {
        	//
        	//throw an exception.
        	//
        	String reason = name + ".task:\n"
        				+ "Unexpected object type \"" + badType + "\" found\n"
        				+ "while handling <in> / <out> element.";

        	modality.error(methodDesc, reason);

        	throw ( new CompileException(reason) );

        }

        //
        //fragments vector contains no more than 2 elements of valid types.
        //
        //this is either a 'java.lang.String' or 'com.scapatech.sdom.Element'
        //depending on if it is parameterised.
        //
        else
        {
        	//
        	//NOT a parameterised in/out.
        	//
            if (
            	(fragments.elementAt(0) instanceof String)
            	&&
            	!pOther //check if there is another parameterised in/out.
               )
            {
                String value = (String)(fragments.elementAt(0));

                if (type.equals("string"))
                {
/*
                	if(value.startsWith("__BINARY_DATA__"))
                	{
                		if(value.length() > "__BINARY_DATA__".length())
                		{
							StringBuffer new_value_buffer = new StringBuffer();
                			String temp_value = value.substring("__BINARY_DATA__".length(),
															    value.length());

                			StringTokenizer tokenizer = new StringTokenizer(temp_value,
																			"*");
                			if(tokenizer.countTokens() <= 0)
                			{
                				String err_msg = "Error reading binary data string";
                				throw (new CompileException(err_msg));
                			}

                			while(tokenizer.hasMoreTokens())
                			{
                				String token = tokenizer.nextToken();
                				int i = 0;

                				try
								{
                					i = Integer.parseInt(token);
								}
                				catch(Throwable thr)
								{
                					String err_msg = "Error parsing integer from binary data string";
                					throw (new CompileException(err_msg));
								}

                				new_value_buffer.append((char)i);
                			}
                			value = new_value_buffer.toString();
                		}
                	}
*/
                    argument.actual = type + " " + enquoteString(value);
                }
                else if (type.equals("block"))
                {
                    //  The value of the block type variable should be the name of a file
                    //    relative to its containing .task file

                    //  Initially assume that value is an absolute path (which it shouldn't
                    //    be, but we'll accept it if it is)
                    String absPath = value;

                    // Then check if it really is absolute
                    if (!(new File(absPath)).isAbsolute())
                    {
                        // If not then Convert it to an absolute path
                        absPath = (new File(taskPath)).getParent() + "\\" + value;
                    }//if

                    // Check the file exists
                    if (!(new File(absPath)).exists())
                    {
                        throw new CompileException("Cannot find (or read) the file \n\"" + absPath + "\"\n" + "referenced by task : " + name);
                    }//if

                    // Check its not a directory
                    if ((new File(absPath)).isDirectory())
                    {
                        throw new CompileException("The file \"" + absPath + ",\nreferenced by task : " + name + ", is a directory not a file");
                    }//if

                    argument.actual = type + " " + enquoteString(absPath);
                }
                else
                {
                	//
			        //used to check if the type is that of a new primitive type definition.
			        //
			        String testBase = application.isNewPrimitiveType(type);

					//
					//if the type of the data element is 'boolean' or 'char' or 'char16' the type will
					//need to be mapped to short/byte (as in 'compileParameter()' ).
					//
					//check for primitive type first so that the mapping of boolean/char/char16
					//types to byte/short is done.
					//
					if( !testBase.equals("") )
					{
						//
			        	//change the 'type' to the base type of the primitive definition.
			        	//
						type = testBase;
						//the 'value' will not need to be changed as it is an extension of a primitive.
					}//if/else

					//
					//map type if it is complex and has a "string" base.
					//
					if( application.isNewComplexWithStringBase(type) )
					{
						//
						//yes. change the type to "string".
						//
						type = "string";
					}
					else if( type.equals("boolean") )
					{
						type = "byte";
						//the 'value' will already have been changed to "0" or "1" by 'compileInOut()'.
					}
					else if( type.equals("char") )
					{
						type = "byte";
						//the 'value' will already have been changed by 'compileInOut()'.
					}
					else if( type.equals("char16") )
					{
						type = "short";
						//the 'value' will already have been changed by 'compileInOut()'.
					}

                    argument.actual = type + " " + value;
                }//if/else
            }
            //
            //IS a parameterised in/out.
            //
            else if (fragments.elementAt(indexy) instanceof com.scapatech.sdom.Element)
            {
            	//
            	//the TL2.0 allows for '<in>' / '<out>' snapshots which may be
            	//required at some point in the future for complex types.
            	//it will not be used for string sequences.
            	//
            	//in the case of primitive types, if both the '<in>' and '<out>'
            	//are parameterised then the '<out>' value will have little use
            	//other than to show how the value changed during the execution
            	//of the procedure.
            	//
            	//if the '<out>' is parameterised but not the '<in>' seems
            	//to be possible but probably not that useful.
            	//
                com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)(fragments.elementAt(indexy));

                String parameterName = Application.getAttributeValue(element, "parameter");

                Parameter parameter = parameterHash.get(parameterName);

                if (parameter == null)
                {
                	String err_msg = "Parameter "+parameterName+" is referred to but not declared";
                    throw new CompileException( err_msg );
                }//end if

                pickGroup(parameter.group);


                //
                //smcg. (ARSystem "out string" fix was here but is not needed.)
                //
                argument.actual = "%" + name + "." + parameterName;


            }
            else
            {
                throw new CompileException("Internal error - unknown fragment object class");
            }//if/else
        }//if/else
    }//function


    /**
     *	Collect function for a complex in/out.
     *
     *	At the moment this function only deals with an '<in>' or an '<out>'
     *	being passed in the Vector, not both. Functionality may be added later
     *	to allow the values of contained in the '<out>' (in which case the
     *	'<in>' complex type has changed) to be extracted.
     *
     *	@param fragmenty				Vector.
     *	@param argy						Argument.
     *	@param typey					Type.
     *	@exception CompileException		error.
     */
    private void collectComplex(Vector fragmenty, Argument argy, String typey)throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::collectComplex";
    	
    	com.scapatech.sdom.Element inElem = null;
    	com.scapatech.sdom.Element outElem = null;

    	//
    	//set the in/out elements.
    	//
    	for(int a=0; a<fragmenty.size(); ++a)
    	{
    		Object blob = fragmenty.elementAt(a);

    		if(
    			!blob.getClass().getName().equals("com.scapatech.sdom.task.InElement")
    			&&
    			!blob.getClass().getName().equals("com.scapatech.sdom.task.OutElement")
    		  ) //type check.
    		{
    			String reason = name + ".task:\n"
    						  + "Incorrect element type found while\n"
    						  + "dealing with complex type \"" + typey + "\".";

    			modality.error(methodDesc, reason);

    			throw ( new CompileException(reason) );
    		}//if

    		if( blob.getClass().getName().equals("com.scapatech.sdom.task.InElement") )
    		{
    			inElem = (com.scapatech.sdom.Element)blob;
    		}
    		else if( blob.getClass().getName().equals("com.scapatech.sdom.task.OutElement") )
    		{
    			outElem = (com.scapatech.sdom.Element)blob;
			}//if/else
    	}//for

    	String inParam = Application.getAttributeValue( inElem, "parameter" );
    	String outParam = Application.getAttributeValue( outElem, "parameter" );

    	//
    	//	CASE 1:
        //
        //	IS a parameterised '<in>'.
        //
        //	'fragments' vector will have the SDOM Element object/s.
        //
        if(
        	!inParam.equals("") // '<in>' is a parameter.
        	&&
        	(inElem != null) // there is an '<in>' element.
		  )
        {
	        //
	        //the complex type will have already been built in
	        //the declare section of the ".task".
	        //
            String parameterName = Application.getAttributeValue(inElem, "parameter");

            Parameter parameter = parameterHash.get(parameterName);

            if (parameter == null)
            {
            	String reason = name + ".task:\n"
            				+ "Parameter \"" + parameterName
            				+ "\" is referred\n"
            				+ "to but not declared.";

            	modality.error(methodDesc, reason);

                throw new CompileException(reason);
            }//end if

            pickGroup(parameter.group);

            argy.actual = "%" + name + "." + parameterName;
        }
        //
    	//	CASE 2:
        //
        //	NOT a parameterised '<in>'.
        //
        //	'fragments' vector will have the SDOM Element object/s.
        //
        else if( (inElem != null) ) // there is an '<in>' element.
        {
        	//
        	//This is the first time this complex type has been encountered
        	//the complex type will need to be built.
        	//


        	//
        	//check that the base type of the complex type is 'object'.
        	//
        	if(!application.isObjectComplexType(typey))
        	{
        		//
        		//error.
        		//the base of the complex type must be "opaque".
        		//this is not allowed here.
        		//
        		com.scapatech.sdom.Element prTempEle = inElem.getParent().getParent();
        		String prName = Application.getAttributeValue(prTempEle, "procedure");
        		String err_msg = name + ".task:\n"
							   + "Procedure: \""+prName+"\".\n"
        					   + "Complex type \"" + typey + "\"\n"
        					   + "has an \"opaque\" base and an <in> element of\n"
        					   + "this type has been found. This is only valid if\n"
        					   + "the <in> is a parameter that has been set by a\n"
        					   + "previous call which took the parameter as an <out>.";

        		modality.error(methodDesc, err_msg);

        		throw (new CompileException(err_msg));

        	}//if.


        	//
        	//store the variable name assigned for this complex type in the 'Argument'.
        	//
        	String tmpStr = buildComplexType( inElem, typey );
        	argy.actual = "%" + name + "." + tmpStr;

        	//
        	//add to the 'objectComplexTypeList' (if not already added).
        	//
        	if(!objectComplexTypeList.contains(typey))
        	{
        		//
        		//add to list.
        		//
        		objectComplexTypeList.add(typey);

        	}//if.

        }
        //
        //	CASE 3:
        //
        //	IS a parametrised '<out>'.
        //
        else if(
        	!outParam.equals("") // '<out>' is a parameter.
        	&&
        	(outElem != null) // there is an '<out>' element.
		  )
        {
            String parameterName = Application.getAttributeValue(outElem, "parameter");

            Parameter parameter = parameterHash.get(parameterName);

            if (parameter == null)
            {
            	String reason = name + ".task:\n"
            				+ "Parameter \"" + parameterName
            				+ "\" is referred\n"
            				+ "to but not declared.";

            	modality.error(methodDesc, reason);

                throw new CompileException(reason);
            }//end if

            pickGroup(parameter.group);

            argy.actual = "%" + name + "." + parameterName;
        }
        //
        //	CASE 4:
        //
        //	NOT a parameterised '<out>'.
        //
        else if( (outElem != null) ) // there is an '<out>' element.
        {
        	//
        	//complex type '<out>' that isn't parameterised.
        	//
        	//register an "opaque" for it even though it will not be used again.
        	//
	 		String tmpStr = "%" + name + ".complex" + complexTypeCount;

	 		//
	 		//register the variable.
	 		//
	 		variables.append(LINE_TERM + ".register " + name + ".complex" + complexTypeCount + " opaque" );

	 		//
	 		//add 1 to global complex type count (as in 'buildComplexType()' ).
	 		//
	 		++complexTypeCount;

	 		//
	 		//set the 'Argument'.
	 		//
        	argy.actual = tmpStr;

	        //
	        //	IF the '<out>' IS NOT parameterised
	        //	BUT
	        //	one of the fields contained in the complex type IS parameterised
	        //	which isn't present in the '<in>'.
	        //	i.e.  set the values of any 'out' parameters using the object that
	        //	was passed into the function.
	        //
	        //	The String assigned to 'tmpStr' will be the handle to the 'opaque'
	        //	used as the '<in>' to the function.
	        //
	        //	This will be handled here if the functionality to do so is required.
	        //
	        //	The wrapper should contain a function similar to '__createComplex'
	        //	which should be called '__setComplexParameter'.
	        //
	        //	The format of the call in SEA will look like:
	        //
	        //		call %tmp, ::__setComplexParameter, string "NAME_OF_COMPLEX_TYPE", "HANDLE_TO_COMPLEX_TYPE", etc....;
			//
			//		where 'etc..' will be a sequence of:
			//			"PARAMETER_HANDLE", string "FIELD_ID";
			//
			//		FIELD_ID = should identify the exact name + location of the field
			//				   as the field could be inside an inner complex type.
	        //				   eg. "theName_@_firstName" would identify the field "firstName"
	        //				   contained inside an inner complex type.
	        //
	        //
	        //
        }//if/else
    }//end 'collectComplex' function.


    /**
     *	Collect function for a string sequence '<in>'.
     *	Having a '<out>' string sequence is not allowed.
     *
     *	@param fragmenty				Vector.
     *	@param argy						Argument.
     *	@param typey					Type should always be "string".
     *	@exception CompileException		error.
     */
    private boolean collectStringSequence(Vector fragmenty, Argument argy, String typey)throws CompileException
    {
    	String methodDesc = getClass().getSimpleName() + "::collectStringSequence";
         //
         //if any of the "<string>" elements are parameterised, this will get set to 'true'.
         //
		 boolean parameterised = false;
		 boolean isNewStringVar = false;

    	 //
    	 //check the 'fragmenty' contains either 'java.lang.String' objects OR
    	 //'com.scapatech.sdom.Element' objects (representing the "<string>").
    	 //
    	 for(int a=0; a<fragmenty.size(); ++a)
    	 {
			Object testObj = fragmenty.elementAt(a);

			if(
				!testObj.getClass().getName().equals("java.lang.String") //the <string> IS NOT a parameter.
				&&
				!testObj.getClass().getName().equals("com.scapatech.sdom.task.StringElement") //the <string> IS a parameter.
			  )
			{
				//
				//unrecognised object type. throw an exception.
				//
				String reason = name + ".task:\n"
        				+ "Unexpected object type \"" + testObj.getClass().getName() + "\"\n"
        				+ "found while handling <in> / <out> element.";

				modality.error(methodDesc, reason);

				throw ( new CompileException(reason) );
			}//if

			if( testObj.getClass().getName().equals("com.scapatech.sdom.task.StringElement") )
			{
				com.scapatech.sdom.task.StringElement strEle = (com.scapatech.sdom.task.StringElement)testObj;
				String paramAtt = Application.getAttributeValue( strEle, "parameter");
				if( !paramAtt.equals("") )
				{
					parameterised = true;
				}//if
			}//if
    	 }//for

		//
		//NOT a parameterised '<in>' string sequence.
		//just join up all the 'java.lang.String' values in the
		//'fragmenty' vector to get the value.
		//
		if(!parameterised)
		{
			//
			//'typey' will always be "string".
			//
		    String value = "";

		    for(int a=0; a<fragmenty.size(); ++a)
		    {
				value += (String)(fragmenty.elementAt(a));
			}//for

			argy.actual = typey + " " + enquoteString(value);
		}
        //
        //IS a parameterised '<in>' string sequence.
        //
        else if(fragmenty.size() == 1)//only one parameterised "<string>"
        {
            com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)(fragmenty.elementAt(0));

            String parameterName = Application.getAttributeValue(element, "parameter");

            Parameter parameter = parameterHash.get(parameterName);

            if (parameter == null)
            {
                throw new CompileException("Parameter "+parameterName+" is referred to but not declared");
            }//end if

            pickGroup(parameter.group);


            //
            //smcg. (ARSystem "out string" fix was here but is not needed.)
            //
            argy.actual = "%" + name + "." + parameterName;


        }
        else //there is more than one element in the string sequence (at least one is parameterised).
        {
        	//
	        //increment tempStringCount (to keep track of max number of temp String buffers
	        //required per application call).
	        //
	        tempStringCount++;
	        isNewStringVar = true;

	        //
	        //create temp String buffer name.
	        //
	        argy.actual = "%" + name + ".tempString" + tempStringCount;

	        //
	        //create sea code which nulls (reinitialises) temp String buffer
	        //
	        markBuffer.append(LINE_TERM + "null " + argy.actual + ";");

	        //
	        //initialise temp String buffer length counter
	        //
	        tempStringLength = 0;

	        //
	        //iterate through fragments
	        //
	        for (int i=0; i < fragmenty.size(); i++)
	        {
	            if (fragmenty.elementAt(i) instanceof java.lang.String)
	            {
	                String value = (String)(fragmenty.elementAt(i));

	                //tempStringLength += value.length();
	                try
	                {
	                	tempStringLength += value.getBytes("UTF-8").length;
	                }
	                catch (UnsupportedEncodingException e)
	                {
	                	throw new CompileException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
	                }

	                markBuffer.append(LINE_TERM + "cat " + argy.actual + ", string " + enquoteString(value) + ";");
	            }
	            else if (fragmenty.elementAt(i) instanceof com.scapatech.sdom.Element)
	            {
	                com.scapatech.sdom.Element element = (com.scapatech.sdom.Element)(fragmenty.elementAt(i));

	                String parameterName = Application.getAttributeValue(element, "parameter");

	                Parameter parameter = parameterHash.get(parameterName);

	                if (parameter == null)
	                {
	                	String err_msg = "Parameter "+parameterName+" is referred to but not declared";
	                    throw new CompileException( err_msg );
	                }//end if

	                tempStringLength += parameter.longestValue;

	                pickGroup(parameter.group);


	                //
		            //smcg. (ARSystem "out string" fix was here but is not needed.)
		            //
	                markBuffer.append(LINE_TERM + "cat " + argy.actual + ", %" + name + "." + parameterName + ";");


	            }//if/else
	        }//for

	        if (tempStringLength > maxStringLength)
	        {
	            maxStringLength = tempStringLength;
	        }//if
		}//if/else

		return isNewStringVar;
    }//end 'collectStringSequence()' function.


    //
    //this is the same as 'pickGroup()' but writes to the supplied StringBuffer.
    //
    /**
     *	@param sbuf						The string buffer.
     *	@param groupName				The group name.
     *	@exception CompileException		error.
     */
    private void pickGroup2(StringBuffer sbuf, String groupName) throws CompileException
    {
        Group group = groupHash.get(groupName);

        if (group == null)
        {
            throw new CompileException("Cannot find group \"" + groupName + "\"");
        }

        if (! group.picked)
        {
            if (group.valueCount > 1)
            {
                if (group.picker == null)
                {
                    sbuf.append(LINE_TERM + "copy %tmp, int 0;");
                }
                else if (group.picker.equals("fixed"))
                {
                    sbuf.append(LINE_TERM + "copy %tmp, int " + group.pickerValue + ";");
                }
                else if (group.picker.equals("index"))
                {
                    sbuf.append(LINE_TERM + "index %tmp;");
                }
                else if (group.picker.equals("uniform"))
                {
                    sbuf.append(LINE_TERM + "uniform %tmp, int " + group.valueCount + ";");
                }
                else if (group.picker.equals("task_sequential"))
                {
                    sbuf.append(LINE_TERM + "fetch %task_seq_picker, %tmp, int 1;");
                    if (!group.wraps_taskseq) {
						sbuf.append(LINE_TERM + "ge %tmp2, %tmp, int "+group.valueCount+";");
						sbuf.append(LINE_TERM + "jump :task_picker_ok, %tmp2;");
						sbuf.append(LINE_TERM + "print string \"Task sequential picker out of variants, picker = \" %tmp string \", variants = \" int "+group.valueCount+";");
			            sbuf.append(LINE_TERM + "readtimer %tmp;");
	    		        sbuf.append(LINE_TERM + "add %tmp, %tmp, %thinks;");
	            		sbuf.append(LINE_TERM + "waittimer %tmp;");
						sbuf.append(LINE_TERM + "copy %status, int 1;");
						sbuf.append(LINE_TERM + "jump :end_of_execute int 0;");
						sbuf.append(LINE_TERM + ".label task_picker_ok");
						sbuf.append(LINE_TERM + "le %tmp2, %tmp, int 0;");
						sbuf.append(LINE_TERM + "skip %tmp2;");
						sbuf.append(LINE_TERM + "neg %tmp, %tmp;");
                    }
                }
                else if (group.picker.equals("test_sequential"))
                {
                    sbuf.append(LINE_TERM + "fetch %test_seq_picker, %tmp, int 1;");
                    if (!group.wraps_testseq) {
						sbuf.append(LINE_TERM + "ge %tmp2, %tmp, int "+group.valueCount+";");
						sbuf.append(LINE_TERM + "jump :test_picker_ok, %tmp2;");
						sbuf.append(LINE_TERM + "print string \"Test sequential picker out of variants, picker = \" %tmp string \", variants = \" int "+group.valueCount+";");
			            sbuf.append(LINE_TERM + "readtimer %tmp;");
	    		        sbuf.append(LINE_TERM + "add %tmp, %tmp, %thinks;");
	            		sbuf.append(LINE_TERM + "waittimer %tmp;");
						sbuf.append(LINE_TERM + "copy %status, int 1;");
						sbuf.append(LINE_TERM + "jump :end_of_execute int 0;");
						sbuf.append(LINE_TERM + ".label test_picker_ok");
						sbuf.append(LINE_TERM + "le %tmp2, %tmp, int 0;");
						sbuf.append(LINE_TERM + "skip %tmp2;");
						sbuf.append(LINE_TERM + "neg %tmp, %tmp;");
                   }
                }
                else
                {
                    throw new CompileException("Illegal picker " + group.picker + " in group \"" + groupName + "\"");
                }

				if (TRACE_EXECUTION_HISTORY_PICKER_INDICES) {
					sbuf.append(LINE_TERM + "trace string \"PICKER_INDEX\", string \""+groupName+"\", string \""+group.picker+"\", %tmp;");
//					sbuf.append(LINE_TERM + "debug string \"Group "+groupName+" picked variant index \" %tmp string \"("+group.picker+")\";");
				}
            }

            sbuf.append(LINE_TERM);

            for (int i = 0; i < group.parameters.size(); i++)
            {
                String parameterName = (String) (group.parameters.elementAt(i));
                Parameter parameter = parameterHash.get(parameterName);

                if (parameter == null)
                {
                    throw new CompileException("Cannot find parameter " + parameterName);
                }

                if (parameter.valueCount > 0)
                {
                    if (parameter.valueCount > 1)
                    {
                        sbuf.append(LINE_TERM + "copy %" + name + ".tmp, %tmp;");

                        //if (parameter.valueCount < group.valueCount)
                        //{
                            sbuf.append(LINE_TERM + "rem %" + name + ".tmp, %" + name + ".tmp, int " + parameter.valueCount + ";");
                        //}

                        sbuf.append(LINE_TERM + "add %" + name + ".tmp, &%%%" + name + "." + parameterName + ", %" + name + ".tmp;");
                        sbuf.append(LINE_TERM + "copy %" + name + "." + parameterName + ", %%%[%" + name + ".tmp];");
                    }
                    else
                    {
                        sbuf.append(LINE_TERM + "copy %" + name + "." + parameterName + ", %%%" + name + "." + parameterName + ";");
                    }

					if (TRACE_EXECUTION_HISTORY_PICKER_VALUES) {
						sbuf.append(LINE_TERM + "trace string \"PARAMETER_VALUE\", string \""+groupName+"\", string \""+parameterName+"\", %"+name+"."+parameterName+";");
//						sbuf.append(LINE_TERM + "debug string \"Group "+groupName+" picked parameter "+parameterName+" value \" %"+name+"."+parameterName+" string \"("+group.picker+")\";");
					}
                }
            }

            group.picked = true;
        }
    }//function


    /**
     *	@param groupName				The group name.
     *	@exception CompileException		error.
     */
    private void pickGroup(String groupName) throws CompileException
    {
        Group group = groupHash.get(groupName);

        if (group == null)
        {
            throw new CompileException("Cannot find group \"" + groupName + "\"");
        }

        if (! group.picked)
        {
            if (group.valueCount > 1)
            {
                if (group.picker == null)
                {
                    markBuffer.append(LINE_TERM + "copy %tmp, int 0;");
                }
                else if (group.picker.equals("fixed"))
                {
                    markBuffer.append(LINE_TERM + "copy %tmp, int " + group.pickerValue + ";");
                }
                else if (group.picker.equals("index"))
                {
                    markBuffer.append(LINE_TERM + "index %tmp;");
                }
                else if (group.picker.equals("uniform"))
                {
                    markBuffer.append(LINE_TERM + "uniform %tmp, int " + group.valueCount + ";");
                }
                else if (group.picker.equals("task_sequential"))
                {
                    markBuffer.append(LINE_TERM + "fetch %task_seq_picker, %tmp, int 1;");
                    if (!group.wraps_taskseq) {
						markBuffer.append(LINE_TERM + "ge %tmp2, %tmp, int "+group.valueCount+";");
						markBuffer.append(LINE_TERM + "jump :task_picker_ok, %tmp2;");
						markBuffer.append(LINE_TERM + "print string \"Task sequential picker out of variants, picker = \" %tmp string \", variants = \" int "+group.valueCount+";");
			            markBuffer.append(LINE_TERM + "readtimer %tmp;");
	    		        markBuffer.append(LINE_TERM + "add %tmp, %tmp, %thinks;");
	            		markBuffer.append(LINE_TERM + "waittimer %tmp;");
						markBuffer.append(LINE_TERM + "copy %status, int 1;");
						markBuffer.append(LINE_TERM + "jump :end_of_execute int 0;");
						markBuffer.append(LINE_TERM + ".label task_picker_ok");
						markBuffer.append(LINE_TERM + "le %tmp2, %tmp, int 0;");
						markBuffer.append(LINE_TERM + "skip %tmp2;");
						markBuffer.append(LINE_TERM + "neg %tmp, %tmp;");
                    }
                }
                else if (group.picker.equals("test_sequential"))
                {
                    markBuffer.append(LINE_TERM + "fetch %test_seq_picker, %tmp, int 1;");
                    if (!group.wraps_testseq) {
						markBuffer.append(LINE_TERM + "ge %tmp2, %tmp, int "+group.valueCount+";");
						markBuffer.append(LINE_TERM + "jump :test_picker_ok, %tmp2;");
						markBuffer.append(LINE_TERM + "print string \"Test sequential picker out of variants, picker = \" %tmp string \", variants = \" int "+group.valueCount+";");
			            markBuffer.append(LINE_TERM + "readtimer %tmp;");
	    		        markBuffer.append(LINE_TERM + "add %tmp, %tmp, %thinks;");
	            		markBuffer.append(LINE_TERM + "waittimer %tmp;");
						markBuffer.append(LINE_TERM + "copy %status, int 1;");
						markBuffer.append(LINE_TERM + "jump :end_of_execute int 0;");
						markBuffer.append(LINE_TERM + ".label test_picker_ok");
						markBuffer.append(LINE_TERM + "le %tmp2, %tmp, int 0;");
						markBuffer.append(LINE_TERM + "skip %tmp2;");
						markBuffer.append(LINE_TERM + "neg %tmp, %tmp;");
                    }
                }
                else
                {
                    throw new CompileException("Illegal picker " + group.picker + " in group \"" + groupName + "\"");
                }

				if (TRACE_EXECUTION_HISTORY_PICKER_INDICES) {
					markBuffer.append(LINE_TERM + "trace string \"PICKER_INDEX\", string \""+groupName+"\", string \""+group.picker+"\", %tmp;");
//					markBuffer.append(LINE_TERM + "debug string \"Group "+groupName+" picked variant index \" %tmp string \"("+group.picker+")\";");
				}
            }

            markBuffer.append(LINE_TERM);

            for (int i = 0; i < group.parameters.size(); i++)
            {
                String parameterName = (String) (group.parameters.elementAt(i));
                Parameter parameter = parameterHash.get(parameterName);

                if (parameter == null)
                {
                    throw new CompileException("Cannot find parameter " + parameterName);
                }

                if (parameter.valueCount > 0)
                {
                    if (parameter.valueCount > 1)
                    {
                        markBuffer.append(LINE_TERM + "copy %" + name + ".tmp, %tmp;");
                        markBuffer.append(LINE_TERM + "rem %" + name + ".tmp, %" + name + ".tmp, int " + parameter.valueCount + ";");
                        markBuffer.append(LINE_TERM + "add %" + name + ".tmp, &%%%" + name + "." + parameterName + ", %" + name + ".tmp;");
                        markBuffer.append(LINE_TERM + "copy %" + name + "." + parameterName + ", %%%[%" + name + ".tmp];");
                    }
                    else
                    {
                        markBuffer.append(LINE_TERM + "copy %" + name + "." + parameterName + ", %%%" + name + "." + parameterName + ";");
                    }

					if (TRACE_EXECUTION_HISTORY_PICKER_VALUES) {
						markBuffer.append(LINE_TERM + "trace string \"PARAMETER_VALUE\", string \""+groupName+"\", string \""+parameterName+"\", %"+name+"."+parameterName+";");
//						markBuffer.append(LINE_TERM + "debug string \"Group "+groupName+" picked variant value \" %"+name+"."+parameterName+" string \"("+group.picker+")\";");
					}
                }
            }
            markBuffer.append(LINE_TERM);

            group.picked = true;
        }
    }//function


    class Arguments
    {
        Vector actuals = new Vector();
    }


    class Argument
    {
        String actual;
    }


    /**
    *   This function will fetch the {@link com.scapatech.sdom.task.TaskDoc} for the
    *   ".task" file specified.
    *
    *   @param name                     The fully qualified name of the ".task" file.
    *   @return xmlDoc                  The com.scapatech.sdom.XMLDoc for the ".task".
    *   @exception CompileException     thrown if something goes wrong.
    */
    private static com.scapatech.sdom.task.TaskDoc fetchScapaDocument(String name) throws CompileException
    {
        try
        {
            //
            //need to parse the ".task" and return the
            //com.scapatech.sdom.XMLDoc instance.
            //
            //create the parser instance
            //
            com.scapatech.sdom.parser.SDOMParser sdomParser = new com.scapatech.sdom.parser.SDOMParser();

            //
            //parse the named ".task" (specify validate/no-validate)
            //
            com.scapatech.sdom.task.TaskDoc xmlDoc = (com.scapatech.sdom.task.TaskDoc)sdomParser.parseTask(name, true);

            //
            //return "xmlDoc"
            //
            return (xmlDoc);

        }
        catch(com.scapatech.sdom.parser.ParseException e)
        {
        	if (e.getMessage().indexOf(com.scapatech.sdom.utils.version.tasklang.VersionTable.NO_VERSION_NUMBER_FOUND_MSG) != -1)
        	{
        		String err_msg = "The Task file \"" + name + "\"\ncontains no version number. It may be a Task created\nbefore version numbers were introduced. If so, open and save the Task\nusing TaskBench (which will automatically update the Task) before adding\nit to TestBench.";
        		throw new CompileException(err_msg);
        	}
        	else if(e.getMessage().indexOf(com.scapatech.sdom.utils.version.tasklang.VersionTable.OLD_TASK_WITH_NESTED_IN_MSG) != -1)
        	{
        		//
        		//if this point is reached then a ".test" must contain an old ".task"
        		//that contains nested "<in>" nodes.
        		//
        		String err_msg = "The Task file \"" + name + "\"\n"
        					   + "contains nested <in> mark-up. This is not valid. To update the Task\n"
        					   + "open and save the Task using TaskBench (which will automatically\n"
        					   + "update the Task) before adding it to TestBench.";
        		throw (new CompileException(err_msg));
        	}
        	else
        	{
        		throw new CompileException(e.toString());
        	}
        }
        catch(Throwable sdomExe)
        {
        	String reason = "\n\"" + name + "\":\n"
        				  + "is not in valid format.\n\n"
        				  + sdomExe;

            //
            //throw a "CompleException"
            //
            throw ( new CompileException(reason) );
        }//try/catch
    }//end 'fetchScapaDocument' function


	/**
	*   This function will fetch the {@link com.scapatech.sdom.task.TaskDoc} for the
	*   ".task" file specified.
	*
	*   @param name                     The fully qualified name of the ".task" file.
	*   @return xmlDoc                  The com.scapatech.sdom.XMLDoc for the ".task".
	*   @exception CompileException     thrown if something goes wrong.
	*/
	private static com.scapatech.sdom.task.TaskDoc fetchScapaDocumentFromString(String behaviour) throws CompileException
	{
		try
		{
			com.scapatech.sdom.parser.SDOMParser sdomParser = new com.scapatech.sdom.parser.SDOMParser();

			com.scapatech.sdom.task.TaskDoc xmlDoc = (com.scapatech.sdom.task.TaskDoc)sdomParser.parseTaskString(behaviour, true);

			return xmlDoc;

		}
		catch(com.scapatech.sdom.parser.ParseException e)
		{
			throw new CompileException("Task XML is invalid - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
		catch(Throwable t)
		{
			String msg = t.getMessage();
			if (msg != null && msg.length() > 0)
				msg = " - " + msg;
			else
				msg = "";
			
			throw new CompileException("Failed to parse/open Task XML - Unexpected " + t.getClass().getSimpleName() + msg);
		}
	}


    /**
    *   This returns the name of the "application" attribute contained in the "<usecase>"
    *   element for the ".task" file specified.
    *
    *   @param source                           The full path name of the ".task" file.
    *   @exception ProjectFileParseException    error.
    */
    public String getEnvironmentName(String source) throws CompileException
    {
        com.scapatech.sdom.XMLDoc sdomUsecase = fetchScapaDocumentFromString(source);
        com.scapatech.sdom.Element root = sdomUsecase.getDocumentElement();
        String rtn = Application.getAttributeValue( root, "application");
        return (rtn);
    }


	/**
	*   This returns the name of the "application" attribute contained in the "<usecase>"
	*   element for the ".task" file specified.
	*
	*   @param source                           The full path name of the ".task" file.
	*   @exception ProjectFileParseException    error.
	*/
	public String getEnvironmentName(Document behaviour) throws CompileException
	{
		return behaviour.getDocumentElement().getAttribute("application");
	}

    /**
     *	@return thinkTime	The think time.
     */
    public int getThinkTime()
    {
        return thinkTime;
    }

    /**
     *	@return applicationDescription		The application description.
     */
    public String getApplicationDescription()
    {
        return applicationDescription;
    }

    /**
     *	@return applicationImage		The application image.
     */
    public String getApplicationImage()
    {
        return applicationImage;
    }
    
    public String getEncryptor()
    {
    	return encryptor;
    }

    public boolean needsDecrypted()
    {
    	return containsEncryptedParameters;
    }

    /**
     *	@param s		The string to enquote.
     *	@return ss		The enquoted string.
     */
    public static String enquoteString(String s)
    {
        char sb [] = s.toCharArray();
        int nsb = sb.length;
        int sp = 0;

        int ssp = 0;
        int nssb = 2 * nsb + 2;
        char ssb [] = new char[nssb];

        ssb[ssp++] = '\"';

        for (sp = 0; sp < nsb; sp++)
        {
            switch (sb[sp])
            {
            case '\0':
              ssb[ssp++] = '\\';
              ssb[ssp++] = '0';
              break;
            case '\b':
              ssb[ssp++] = '\\';
              ssb[ssp++] = 'b';
              break;
            case '\t':
              ssb[ssp++] = '\\';
              ssb[ssp++] = 't';
              break;
            case '\f':
              ssb[ssp++] = '\\';
              ssb[ssp++] = 'f';
              break;
            case '\r':
              ssb[ssp++] = '\\';
              ssb[ssp++] = 'r';
              break;
            case '\n':
              ssb[ssp++] = '\\';
              ssb[ssp++] = 'n';
              break;
            case '\\':
              ssb[ssp++] = '\\';
              ssb[ssp++] = '\\';
              break;
            case '\"':
              ssb[ssp++] = '\\';
              ssb[ssp++] = '\"';
              break;
            case '\'':
              ssb[ssp++] = '\\';
              ssb[ssp++] = '\'';
              break;
            default:
              ssb[ssp++] = sb[sp];
            }
        }
        ssb[ssp++] = '\"';

        String ss = new String(ssb, 0, ssp);

        return ss;
    }//function

    /**
     *	@param relativePath		The relative path.
     *	@return relativePath	The relative path.
     */
    private String absolutePath(String relativePath)
    {
        return relativePath;
    }//function

    /**
    *   @return rtn     The value of the "appxml".
    */
    public String getAppXml()
    {
        String rtn = this.appxml;
        return (rtn);
    }//end 'getAppXml' function.

    /**
    *   @return rtn     The value of the "baseVersion".
    */
    public String getBaseVersion()
    {
        String rtn = this.baseVersion;
        return (rtn);
    }//end 'getBaseVersion' function.

    /**
    *   @return rtn     The value of the "connectorVersion".
    */
    public String getConnectorVersion()
    {
        String rtn = this.connectorVersion;
        return (rtn);
    }//end 'getConnectorVersion' function.

}//class
