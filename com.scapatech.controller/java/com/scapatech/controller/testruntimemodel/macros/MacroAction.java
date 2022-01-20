package com.scapatech.controller.testruntimemodel.macros;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.utils.document.DocumentHelper;
/**
 * A <code>MacroAction</code> is a concrete subclass of <code>Micro</code>
 * which represents a Modality specific, load-effecting change to the runtime
 * engine.
 */
public class MacroAction extends Micro
{
    // Type of change (CONTROL, MODE, THINK, or RAMP)
    int type;
    
    // Value of the change. Meaning depends on <code>type</code>
    int value;
    
    /*  Settle time in milliseconds (how long to wait after the action
        has completed, before the next action is initiated) */
    long settle;
    
    public MacroAction(Macro macro)
    {
    	super(macro, null);
    }
    
    /**
     * Constructor
     * @param id the name of the Modality to which this action applies
     */
    public MacroAction(Macro macro, String id)
    {
        super(macro, id);
    }
    
    /**
     * Constructor
     * @param id the name of the Modality to which this action applies
     * @param type type of change (CONTROL, MODE, THINK, or RAMP)
     * @param value value of the change. Meaning depends on <code>type</code>
     * @param settle settle time in milliseconds
     */
    public MacroAction(Macro macro, String id, int type, int value, long settle)
    {
        this(macro, id);
        
        this.type = type;
        this.value = value;
        this.settle = settle;
    }    
    
    /**
     * Constructor
     * @param element a DOM element describing this MacroAction
     */
    public MacroAction(Macro macro, Element element) throws ProjectFileParseException
    {
        this(macro, element.getAttribute("id"));
        
        String typeStr = element.getAttribute("type");
        
        try
        {
            if (typeStr.equals("CONTROL"))
            {
                type = Macro.CONTROL;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("MODE"))
            {
                type = Macro.MODE;
                
                if (element.getAttribute("value").equals("PERIOD"))
                    value = Modality.PERIOD_MODE;
                else 
                    value = Modality.NUMBER_MODE;
            }
            else if (typeStr.equals("THINK"))
            {
                type = Macro.THINK;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("RAMP"))
            {
                type = Macro.RAMP;
                
                if (element.getAttribute("value").equals("true"))
                    value = 0;
                else 
                    value = 1;
            }
            else if (typeStr.equals("RAMP_WAIT"))
            {
                type = Macro.RAMP_WAIT;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("RAMP_MULT"))
            {
                type = Macro.RAMP_MULT;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("AUTORESONATE"))
            {
                type = Macro.AUTORESONATE;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("BANDWIDTH"))
            {
                type = Macro.BANDWIDTH;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("WAIT_MULT"))
            {
                type = Macro.WAIT_MULT;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            
            settle = Long.valueOf(element.getAttribute("settle")).longValue();
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException("Unexpected Non-Numeric format in task_action attribute \"value\" or \"settle\" in macro " + macro.getName() + " in .test file.");
        }    
    }    
        
    public void configureFromStateElement(Element element) throws ProjectFileParseException
    {
    	id = element.getAttribute("testCaseName");
    	
        String typeStr = element.getAttribute("type");
        
        try
        {
            if (typeStr.equalsIgnoreCase("CONCURRENCY"))
            {
                type = Macro.CONTROL_CONCURRENCY;
                value = (int)DocumentHelper.getDomFloatAttribute(element, "value", 0);
            }
            else if (typeStr.equalsIgnoreCase("THROUGHPUT_SEC") || typeStr.equals("THROUGHPUT"))
            {
                type = Macro.CONTROL_PERIOD;
                value = ScapaTest.throughputPerSecond2Millis(DocumentHelper.getDomFloatAttribute(element, "value", 0));
            }
            else if (typeStr.equalsIgnoreCase("THROUGHPUT_MIN"))
            {
                type = Macro.CONTROL_PERIOD;
                value = ScapaTest.throughputPerMinute2Millis(DocumentHelper.getDomFloatAttribute(element, "value", 0));
            }
            else if (typeStr.equalsIgnoreCase("THROUGHPUT_HOUR"))
            {
                type = Macro.CONTROL_PERIOD;
                value = ScapaTest.throughputPerHour2Millis(DocumentHelper.getDomFloatAttribute(element, "value", 0));
            }
            else if (typeStr.equalsIgnoreCase("DRIVINGMODE"))
            {
                type = Macro.MODE;
                value = DocumentHelper.getDomFloatAttribute(element, "value", 0) == 0 ? Modality.NUMBER_MODE : Modality.PERIOD_MODE;
            }
            else if (typeStr.equalsIgnoreCase("WAITTIME"))
            {
                type = Macro.THINK;
                value = (int)DocumentHelper.getDomFloatAttribute(element, "value", 10000);
            }
            else if (typeStr.equalsIgnoreCase("AUTORAMP"))
            {
            	type = Macro.AUTO_RAMP;
            	value = (int)(DocumentHelper.getDomFloatAttribute(element, "value", 0) * 1000);
            }
            else if (typeStr.equalsIgnoreCase("USERRAMP"))
            {
            	type = Macro.USER_RAMP;
            	value = (int)DocumentHelper.getDomFloatAttribute(element, "value", 0);
            }
            /*
            else if (typeStr.equals("RAMP"))
            {
                type = Macro.RAMP;
                
                if (element.getAttribute("value").equals("true"))
                    value = 0;
                else 
                    value = 1;
            }
            else if (typeStr.equals("RAMP_WAIT"))
            {
                type = Macro.RAMP_WAIT;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("RAMP_MULT"))
            {
                type = Macro.RAMP_MULT;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            */
            else if (typeStr.equals("AUTORESONATE"))
            {
                type = Macro.AUTORESONATE;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("BANDWIDTH"))
            {
                type = Macro.BANDWIDTH;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            else if (typeStr.equals("WAIT_MULT"))
            {
                type = Macro.WAIT_MULT;
                
                value = Integer.valueOf(element.getAttribute("value")).intValue();
            }
            
            settle = Long.valueOf(element.getAttribute("settleTime")).longValue();
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException("Unexpected Non-Numeric format in task_action attribute \"value\" or \"settle\" in macro " + macro.getName() + " in .test file.");
        }    
    }    

    
    /**
     * Save this MacroAction as a DOM element in an XML Document
     * @param document the XML Document in which to save
     */
    public Element save(Document document)
    {
        Element docElement = document.getDocumentElement();
        
        Element element = document.createElement("modality_action");
        
        element.setAttribute("id", id);
        
        switch (type)
        {
            case Macro.CONTROL:
            
                element.setAttribute("type", "CONTROL");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;
                
            case Macro.MODE:
            
                element.setAttribute("type", "MODE");
                
                if (value == Modality.PERIOD_MODE)
                    element.setAttribute("value", "PERIOD");
                else
                    element.setAttribute("value", "NUMBER");
                
                break;
                
            case Macro.THINK:
            
                element.setAttribute("type", "THINK");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;
                
            case Macro.RAMP:
            
                element.setAttribute("type", "RAMP");
                
                if (value == 0)
                    element.setAttribute("value", "true");
                else
                    element.setAttribute("value", "false");
                
                break;

            case Macro.RAMP_MULT:
            
                element.setAttribute("type", "RAMP_MULT");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;

            case Macro.RAMP_WAIT:
            
                element.setAttribute("type", "RAMP_WAIT");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;

            case Macro.AUTORESONATE:
            
                element.setAttribute("type", "AUTORESONATE");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;

            case Macro.BANDWIDTH:
            
                element.setAttribute("type", "BANDWIDTH");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;

            case Macro.WAIT_MULT:
            
                element.setAttribute("type", "WAIT_MULT");
                
                element.setAttribute("value", String.valueOf(value));
                
                break;
        }
        
        element.setAttribute("settle", String.valueOf(settle));
        
        return element;
    }    


    public void print()
    {
        System.out.println("id=" + id + " type=" + type + " value=" + value + " settle=" + settle);
    }    
    
    /**
     * Perform this MacroAction
     */
    public void doIt()
    {
    	try
    	{
    		macro.getProject().getModality(id).macroControl(getClass().getSimpleName() + ".doIt()", type, value);
    	}
    	catch (SCException e)
    	{
    		e.printStackTrace();
    	}
        
        try
        {
            // Now sleep for the <code>settle</code> time
            
            // Do the thread sleep in bits so it can be easily interrupted
            int secs = (int)settle/1000;
            long remainder = settle%1000;
            
            int i = 0;
            
            long sleep = 1000;
            
            while (i <= secs && macro.isRunning())
            {
                if (i == secs) sleep = remainder;
                
                Thread.sleep(sleep);
                
                i++;
            }    
        }
        catch(InterruptedException e){}
    } 
    
	public int getType()
	{
		return type;
	}
    
    public int getValue()
    {
    	return value;
    }
    
    public long getSettle()
    {
    	return settle;
    }
}
