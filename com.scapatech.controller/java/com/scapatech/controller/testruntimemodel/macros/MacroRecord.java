package com.scapatech.controller.testruntimemodel.macros;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;

/**
 * A <code>MacroRecord</code> is a concrete subclass of <code>Micro</code>
 * which represents a period of tracing within the runtime engine, i.e. tracing
 * is activated, a 'sample' period is allowed to elapse and finally tracing
 * is deactivated again.
 */

public class MacroRecord extends Micro
{
    // The lengh of the tracing (sampling) period in milliseconds
    long sample;
    
    /**
     * Constructor
     * @param id the name of the Modality to which this action applies. This 
     * should always be null since a MacroRecord action is not Modality specific.
     */
    public MacroRecord(Macro macro, String id)
    {
        super(macro, id);
    }
    
    /**
     * Constructor
     * @param id the name of the Modality to which this action applies. This 
     * should always be null since a MacroRecord is not Modality specific.
     * @param sample the sample time in milliseconds
     */
    public MacroRecord(Macro macro, String id, long sample)
    {
        this(macro, id);
        
        this.sample = sample;
    }    
    
    /**
     * Constructor
     * @param element a DOM element describing this MacroRecord
     */
    public MacroRecord(Macro macro, Element element) throws ProjectFileParseException
    {
        super(macro, element.getAttribute("id"));
        
        try
        {
            sample = Long.valueOf(element.getAttribute("sample")).longValue();
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException("Unexpected Non-Numeric format in record attribute \"sample\" in macro " + macro.getName() + " in .test file.");
        }    
    }
    
    /**
     * Save this MacroRecord as a DOM element in an XML Document
     * @param document the XML Document in which to save
     */
    public Element save(Document document)
    {
        Element docElement = document.getDocumentElement();
        
        Element element = document.createElement("record");
        
        element.setAttribute("sample", String.valueOf(sample));
        
        return element;
    }    

    public void print()
    {
        System.out.println("id=" + id + " sample=" + sample);
    }    

    /**
     * Perform this MacroRecord
     */
    public void doIt()
    {
        try
        {
            // Activate tracing
            macro.getProject().trace();
            
            // Wait for confirmation from runtime engine
            macro.waitMacro();
            
            // Sleep for sample time
            Thread.sleep(sample);
            
            // Deactivate tracing
            macro.getProject().trace();
            
            // Wait for confirmation from runtime engine
            macro.waitMacro();
        }
        catch(InterruptedException e){}
    }
}