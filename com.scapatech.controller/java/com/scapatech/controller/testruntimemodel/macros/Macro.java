package com.scapatech.controller.testruntimemodel.macros;


import java.util.Hashtable;
import java.util.Enumeration;
import java.util.Vector;
import org.w3c.dom.*;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.utils.document.DocumentHelper;

/**
 * A <code>Macro</code> embodies a sequence of runtime actions which can
 * be performed without user intervention. An automatic load test.
 *
 * A <code>Macro</code> is typically created by the user performing a manually
 * driven load test while in <code>Project.RECORD_MACRO</code> mode, wherein all
 * pertinent actions performed by the user are recorded to form a <code>Macro</code>.
 *
 * A <code>Macro</code> consists of an 'initial state' description for each 
 * Modality in the Project when the Macro was recorded, and a sequence of action
 * descriptions corresponding to the load-effecting, or tracing related actions
 * taken by the user during recording. The load-effecting actions (i.e. changing
 * the driving metric value, toggling the driving metric, changing the think
 * time, and toggling the active tasks ramping on/off) are Modality specific
 * and are implemented as <code>MacroAction</code> objects within this Macro. The
 * tracing related actions(i.e. toggling tracing on and off) are not Modality specific
 * and are implemented as <code>MacroRecord</code> objects within this Macro. Both
 * <code>MacroAction</code> and <code>MacroRecord</code> extend <code>Micro</code>.
 * All of these are inner classes within <code>Macro</code>.
 */

public class Macro implements Runnable
{
	ThreadGroup macrogroup = new ThreadGroup("Legacy Macro Thread Group");
	
	// Convenient identifier for MacroActions which change driving metric value
    public static final int CONTROL = 0;
    
    // Convenient identifier for MacroActions which toggle driving metric
    public static final int MODE = 1;
    
    // Convenient identifier for MacroActions which change think time value
    public static final int THINK = 2;
    
    // Convenient identifier for MacroActions which toggle active tasks ramping on/off
    public static final int RAMP = 3;
    
    // Convenient identifier for MacroRecords which toggle tracing on/off
    public static final int RECORD = 4;

    // Identifier for changes to the ramp wait time
    public static final int RAMP_WAIT = 6;

    // Identifier for changes to the automatic ramping multiplier
    public static final int RAMP_MULT = 7;

    // Identifier for changes to the autoresonate value (passed to the connector)
    public static final int AUTORESONATE = 8;

    // Identifier for changes to the bandwidth value (passed to the connector)
    static public final int BANDWIDTH = 9;

    // Identifier for changes to the wait multiplier value (passed to the connector)
    public static final int WAIT_MULT = 10;
    

    public static final int CONTROL_CONCURRENCY = 11;
    public static final int CONTROL_PERIOD = 12;
    public static final int AUTO_RAMP = 13;
    public static final int USER_RAMP = 14;
    
    
    public static final int COMPLETION_MODE_CONTINUE	= 0;
    public static final int COMPLETION_MODE_STOP		= 1;
    public static final int COMPLETION_MODE_ABORT		= 2;
    public static final int COMPLETION_MODE_DISCONNECT	= 3;
    
    // The name (unique identifier) for this Macro within the Project
    String name;
    
    /*  The set of initial states, one for each Modality, which describe the state
        of each Modality at the moment the test was started when recording this
        Macro */
    Hashtable initialStates;

    // The sequence of macro actions which make up this Macro
    Vector sequence;
    
    // The Project to which this Macro belongs
    ScapaTest project;
    
    // The thread which will run this Macro when it is played
    Thread thread;
    
    /*  Boolean to control running this Macro. Setting running to false will
        stop the Macro cleanly */
    boolean running;
    
    /*  Each <code>MacroAction</code> and <code>MacroRecord</code> has a duration
        associated with it, i.e. the time beween the macro action being performed
        and the next action being initiated. Because this time cannot be known for 
        a particular action until the next action is started, then actions are only
        recorded when their following actions are started. Therefore, when recording,
        information about a given action (action 1 say) is stored in the following
        buffer variables until such time as the next action (action 2 say) is
        initiated at which point action 1 is completely specified and is recorded in 
        the sequence */
    String lastId;
    int lastType;
    int lastValue;
    long lastTime;
	int test_seq_picker;
	
	int completionMode = COMPLETION_MODE_CONTINUE;
	
	boolean timeBomb;
	boolean timeBombAbort;
	int timeBombFuse;
    
    /**
     * Constructor.
     * @param project the Project to which this Macro will belong
     */
    public Macro(ScapaTest project)
    {
        this.project = project;
        
        initialStates = new Hashtable();
        
        sequence = new Vector();
    }
    
    /**
     * Constructor.
     * @param project the Project to which this Macro will belong
     * @param name the name which uniquely identifies this Macro within its Project
     */
    public Macro(ScapaTest project, String name)
    {
        this(project);
        this.name = name;
    }    
    
    /**
     * Constructor.
     * @param project the Project to which this Macro will belong
     * @param macroElement a DOM element fully describing this Macro
     */
    public Macro(ScapaTest project, Element macroElement) throws ProjectFileParseException
    {
        this(project, macroElement.getAttribute("name"));
        
        // Macro nodes
        NodeList nodes = macroElement.getChildNodes();
        int nodesCount = nodes.getLength();
        
        for (int i=0; i<nodesCount; i++)
        {
            Node node = nodes.item(i);
            
            // Switch on node type
            switch (node.getNodeType())
            {
                case Node.COMMENT_NODE:
                    
                    // Ignore comment nodes
                    break;

                case Node.ELEMENT_NODE:

                    Element element = (Element)node;
                        
                    if (element.getTagName().equals("initial_state"))
                    {
                        // Macro node is an 'initial state' element

						try {
			                test_seq_picker = Integer.valueOf(element.getAttribute("test_seq_picker")).intValue();
						} catch (Exception e) {
							test_seq_picker = 0;
						}//end try catch
                        
                        NodeList stateNodes = element.getElementsByTagName("modality_state");
                        int stateNodesCount = stateNodes.getLength();
                        
                        for (int j=0; j<stateNodesCount; j++)
                        {
                            Element stateElement = (Element)(stateNodes.item(j));
                            
                            initialStates.put(stateElement.getAttribute("id"), new ModalityState(stateElement, name));
                        }
                    }
                    else if (element.getTagName().equals("modality_action"))
                    {
                        // Macro node is an 'Macro Action' element
                        
                        sequence.addElement(new MacroAction(this, element));
                    }
                    else if (element.getTagName().equals("record"))
                    {
                        // Macro node is an 'Macro Record' element
                        
                        sequence.addElement(new MacroRecord(this, element));
                    }
                    else
                    {
                        throw new ProjectFileParseException("Unexpected element type (" + element.getTagName() + ") within macro - " + name + " in .test file");
                    }
                    
                    break;

                default:
                
                    throw new ProjectFileParseException("Encountered unexpected node type in macro - " + name + " in .test file");
            }
        }
    }
    
    public Macro(ScapaTest project, Element sequenceElement, Element actionsElement) throws ProjectFileParseException
    {
    	this(project, sequenceElement.getAttribute("name"));
    	
    	String completionMode = sequenceElement.getAttribute("completionMode");
    	if (completionMode.equalsIgnoreCase("continue"))
    		setCompletionMode(COMPLETION_MODE_CONTINUE);
    	else if (completionMode.equalsIgnoreCase("stop"))
    		setCompletionMode(COMPLETION_MODE_STOP);
    	else if (completionMode.equalsIgnoreCase("abort"))
    		setCompletionMode(COMPLETION_MODE_ABORT);
    	else if (completionMode.equalsIgnoreCase("disconnect"))
    		setCompletionMode(COMPLETION_MODE_DISCONNECT);
    	
    	if (DocumentHelper.getDomBooleanAttribute(sequenceElement, "timeBomb", false))
    	{
    		timeBomb = true;
    		timeBombAbort = DocumentHelper.getDomBooleanAttribute(sequenceElement, "timeBombAbortTest", false);
    		timeBombFuse = DocumentHelper.getDomNumericAttribute(sequenceElement, "timeBombFuse", 0);
    	}	
    	
    	NodeList actionsNodeList = actionsElement.getChildNodes();
    	int actionsCount = actionsNodeList.getLength();
    	
        for (int k=0; k<actionsCount; k++)
        {
        	Element actionElement = (Element)actionsNodeList.item(k);
        	
        	if (actionElement.getNodeName().equalsIgnoreCase("action"))
        	{
            	MacroAction action = new MacroAction(this);
            	
            	action.configureFromStateElement((Element)actionsNodeList.item(k));
            	
            	getSequence().addElement(action);
        	}
        	else
        		getProject().warning("openPtd", "Ignoring unsupported legacy control sequence action:[" + actionElement.getNodeName() + "]");
        }
    }
    
    public static String describeControl(int controlId)
    {
    	String desc = Macro.class.getSimpleName() + ".";
    	
    	switch(controlId)
    	{
	    	case CONTROL:
	    		desc += "Drive-Control";
	    		break;
	    	case MODE:
	    		desc += "Drive-Mode";
	    		break;
	    	case THINK:
	    		desc += "Think-Time";
	    		break;
	    	case RAMP:
	    		desc += "Ramp-Mode";
	    		break;
	    	case RECORD:
	    		desc += "Toggle-Tracing";
	    		break;
	    	case RAMP_WAIT:
	    		desc += "Ramp-Wait";
	    		break;
	    	case RAMP_MULT:
	    		desc += "Ramp-Multiplier";
	    		break;
	    	case AUTORESONATE:
	    		desc += "Autoresonate";
	    		break;
	    	case BANDWIDTH:
	    		desc += "Bandwidth-Multiplier";
	    		break;
	    	case WAIT_MULT:
	    		desc += "Script-Wait-Multiplier";
	    		break;
	    	case CONTROL_CONCURRENCY:
	    		desc += "Driving-Concurrency";
	    		break;
	    	case CONTROL_PERIOD:
	    		desc += "Driving-Throughput";
	    		break;
	    	case AUTO_RAMP:
	    		desc += "Auto-Ramp";
	    		break;
	    	case USER_RAMP:
	    		desc += "User-Ramp";
	    		break;
	    	default:
	    		desc += "Unknown:" + controlId;
    	}
    	
    	return desc;
    }
    
    /** 
     * Save this Macro to the given XML Document
     * @param document the XML Document to which to save
     */
    public void save(Document document) throws java.io.IOException
    {
        Element docElement = document.getDocumentElement();
        
        Element element = document.createElement("macro");
        
        docElement.appendChild(element);
        
        element.setAttribute("name", name);
        
        Element initStateElement = document.createElement("initial_state");

	    initStateElement.setAttribute("test_seq_picker", String.valueOf(test_seq_picker));
        
        element.appendChild(initStateElement);
        
        for (Enumeration e = initialStates.elements(); e.hasMoreElements();)
        {
            initStateElement.appendChild(((ModalityState)(e.nextElement())).save(document));
        }

        for (int i=0; i<sequence.size(); i++)
        {
            element.appendChild(((Micro)(sequence.elementAt(i))).save(document));
        } 
    }
    
    /**
     * @return the name of this Macro
     */
    public String getName()
    {
        return name;
    }
    
    /**
     * Gets the initial state of a given Modality recorded within this Macro
     * @param name the name of the Modality
     * @return the initial state of the given Modality
     */
    public ModalityState getState(String name)
    {
        return (ModalityState)initialStates.get(name);
    }
    
    public int getTestSequentialPicker()
    {
    	return this.test_seq_picker;
    }
    
    /**
     * Add a new, empty initial state for a particular Modality into the intitial
     * states collection maintained by this Macro
     * @param name the name of the Modaltiy for which to create the initial state
     */
    public void addState(String name)
    {
        initialStates.put(name, new ModalityState(name));
    }

    /**
     * @return the sequence of <code>MacroAction</code>s and </code>MacroRecord</code>s
     * maintained by this Macro
     */
    public Vector getSequence()
    {
        return sequence;
    }
    
    public int getCompletionMode()
    {
    	return completionMode;
    }
    
    public void setCompletionMode(int mode)
    {
    	completionMode = mode;
    }
    
    /**
     * @return the number of <code>MacroAction</code>s contained by this Macro
     */
    public int getModalityActionCount()
    {
        int count = 0;
        
        for (int i=0; i<sequence.size(); i++)
        {
            if (((Micro)sequence.elementAt(i)).getID() != null)
            {
                if (!((Micro)sequence.elementAt(i)).getID().equals(""))
                {
                    count ++;
                }
            }    
        }
        
        return count;
    }    
    
    /** 
     * @param taskName the name of a Modality
     * @return true if this Macro contains <code>MacroAction</code>s which are
     * specific to the specified Modality
     */
    public boolean referencesTask(String taskName)
    {
        for (int i=0; i<sequence.size(); i++)
        {
            if(((Micro)(sequence.elementAt(i))).references(taskName))
            {
                return true;
            }    
        } 
        
        return false;
    }        
    
    /**
     * Removes all references to a particular Modality from this Macro
     * (including its initial state as well as its macro actions)
     * @param taskName the name of the Modality whose references are to 
     * be removed
     */
    public void deleteTaskReferences(String taskName)
    {
        ModalityState state = (ModalityState)initialStates.get(taskName);
        
        if (state != null)
        {
            initialStates.remove(taskName);
        }
        
        int i = 0;
        
        while (i < sequence.size())
        {
            if (((Micro)sequence.elementAt(i)).references(taskName))
            {
                sequence.removeElementAt(i);
            }
            else
            {
                i++;
            }
        }    
    }    
        
    /**
     * Add a <code>MacroAction</code> or </code>MacroRecord</code> to this
     * Macro's sequence. Note that the arguments to this method describe the 
     * macro action just performed by the user. It is the macro action described
     * by the contents of this Macro's buffers (i.e. the previous macro action 
     * performed by the user) which is actually recorded to the sequence.
     * @param id the name of the Modality to which this action is specific (null if
     * the action is not modality specific)
     * @param type the type of the action (<code>CONTROL</code>, <code>MODE</code>,
     * <code>THINK</code>, <code>RAMP</code>, or <code>RECORD</code>)
     * @param value the value of the action. Meaning depends on <code>type</code>
     * argument. If type is <code>CONTROL</code> than value represents new driving
     * metric value (number of active tasks if driving with active tasks, or period
     * in milliseconds if driving with task rate). If type is <code>MODE</code>
     * then value should be <code>Modality.PERIOD_MODE</code> or 
     * <code>Modality.NUMBER_MODE</code>. If type is <code>THINK</code> then value
     * should be new think time in milliseconds. If type is <code>RAMP</code> then
     * value should be 0 to switch ramping on, -1 to switch it off. If type is
     * <code>RECORD</code> then value should be 1 to switch tracing on, -1 to switch
     * tracing off.
     */
    public void addAction(String id, int type, int value)
    {
        if (lastTime != 0)
        {
            if (lastId == null)
            {
                if (value == -1)
                {
                    sequence.addElement(new MacroRecord(this, null, System.currentTimeMillis() - lastTime));
                }    
            }
            else
            {
                sequence.addElement(new MacroAction(this, lastId, lastType, lastValue, System.currentTimeMillis() - lastTime));
            }    
        }

        lastId = id;
        lastType = type;
        lastValue = value;
        lastTime = System.currentTimeMillis();
    } 
    
    /**
     * Start playing this Macro
     */
    public void start()
    {
        if (thread == null)
        {
            thread = new Thread(macrogroup,this);
           
            running = true;
            
            thread.setName("(old)Macro:macro");
            thread.start();
        }
    }
    
    /**
     * Cleanly stop playing this Macro
     */
    public void stop()
    {
        running = false;
    }
    
    /**
     * Dirty stop playing this Macro
     */
    public void abort()
    {
        stop();
        
        if (thread != null)
        {
            thread.stop();
            
            thread = null;
        }
    }    
    
    /**
     * The run method for this Macro. Corresponds to playing the macro.
     */
    public void run()
    {
    	String methodDesc = getClass().getSimpleName() + "(" + name + ")";
        int i=0;
    	running = true;
    	
    	// Loop through each action in the sequence and do it
    	while (i < sequence.size() && running)
    		((Micro)(sequence.elementAt(i++))).doIt();
        
        thread = null;
        
        // Perform completion action (if still running, i.e. if not stopped or aborted)
        if (running)
        {
        	running = false;
        	
	        switch (completionMode)
	        {
	        	case COMPLETION_MODE_CONTINUE:
	        		
	        		// Don't do anything, but we might leave a timebomb
	        		new Thread(new TimeBomb()).start();
	        		break;
	        		
	        	case COMPLETION_MODE_STOP:
	        		
	        		try
	        		{
	        			project.unconfirmedStop(methodDesc, 0);
	        		}
	        		catch(SCException e)
	        		{
	        			project.cleanAbort(methodDesc);
	        		}
	        		break;
	        		
	        	case COMPLETION_MODE_ABORT:
	        		
	        		project.cleanAbort(methodDesc);
	        		break;
	        	
	        	case COMPLETION_MODE_DISCONNECT:
	        		
	        		// Don't do anything, but we might leave a timebomb
	        		new Thread(new TimeBomb()).start();
	        		break;
	        }
        }
    }    
    
    /**
     * Thread wait. Called by the thread performing this MacroAction in order
     * to wait for confirmation from the runtime engine
     */
    public synchronized void waitMacro() throws InterruptedException
    {
        wait();
    }
    
    /**
     * Thread notify. Notifies the waiting thread that its change to the runtime
     * engine has been performed
     */
    public synchronized void notifyMacro()
    {
        notify();
    }
    
    public ScapaTest getProject()
    {
    	return project;
    }
    
    public boolean isRunning()
    {
    	return running;
    }
    
    class TimeBomb implements Runnable
    {
    	public void run()
    	{
    		if (timeBomb)
    		{
	    		try
	    		{
	    			Thread.sleep(timeBombFuse);
	    			
	    			if (project != null)
	    			{
	    				String methodDesc = Macro.this.getClass().getSimpleName() + "(" + name + ")." + getClass().getSimpleName();
	    				
	    				if (timeBombAbort)
	    					project.cleanAbort(methodDesc);
	    				else
	    					project.unconfirmedStop(methodDesc, 0);
	    			}
	    		}
	    		catch (Throwable t)
	    		{
	    		}
    		}
    	}
    }
}