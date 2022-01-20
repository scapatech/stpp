package com.scapatech.controller.testruntimemodel.macros;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

/** 
 * Abstract superclass used to provide common functionality and interface
 * to both Modality specific <code>MacroAction</code>s and Project level
 * <code>MacroRecord</code>s
 */

public abstract class Micro
{
    // Modality name used as unique identifier (may be null)
    String id;
    
    Macro macro;
    
    /**
     * Constructor
     * @param id Modality name used as unique identifier (may be null)
     */
    public Micro(Macro macro, String id)
    {
    	this.macro = macro;
        this.id = id;
    }
    
    /**
     * @return the Modality name used as unique identifier (may be null)
     */
    public String getID()
    {
        return id;
    }
    
    /**
     * Perform this Micro action
     */
    public abstract void doIt();
    
    public abstract void print();
    
    /**
     * Save this Micro as a DOM element within an XML Document
     * @param document the XML Document to which to save
     */
    public abstract Element save(Document document);
    
    /**
     * Determines whether this Micro is specific to a given Modality
     * @param id the name of the Modality in question
     * @return true if the Micro is specific to the Modality 
     */
    public boolean references(String id)
    {
        if (this.id == null)
        {
            return false;
        }
        else
        {
            return (this.id.equals(id));
        }    
    }    
}    
