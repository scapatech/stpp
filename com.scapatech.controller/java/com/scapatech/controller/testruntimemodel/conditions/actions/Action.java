package com.scapatech.controller.testruntimemodel.conditions.actions;

import org.w3c.dom.*;

import com.scapatech.controller.testruntimemodel.conditions.Condition;

/**
 * Provides common functionality for different types of actions associated with
 * Load Monitors, e.g. SoundAction and EmailAction.
 */
public abstract class Action
{
    /**
     * The Load Monitor (Condition) with which this Action is associated
     */
    protected Condition condition;
    
    /**
     * Convenience constant to describe an action associated with a Load Monitor being triggered (breached)
     */
    public static final int TRIGGERED = 0;

    /**
     * Convenience constant to describe an action associated with a Load Monitor being recovered (reset)
     */
    public static final int RECOVERED = 1;
    
    /**
     * Whether this Action is associated with its Load Monitor being <code>TRIGGERED</code> or
     * <code>RECOVERED</code>.
     */
    protected int reason;
    
    /**
     * A Load Monitor always has 4 Actions associated with it (sound action when triggered, sound action
     * when recovered, email action when triggered and email action when recovered). Each of these
     * actions may be set active or inactive. This variable stores whether this Action is currently
     * active.
     */
    protected boolean active;
    
    /**
     * Set the Load Monitor (Condition) to be associated with this Action
     * @param condition the Load Monitor to be associated with this Action
     */
    public void setCondition(Condition condition)
    {
        this.condition = condition;
    }
    
    /**
     * Set whether this action is associated with Load Monitor trigger, or recover.
     * @param reason may be either <code>TRIGGERED</code> or <code>RECOVERED</code>.
     */
    public void setReason(int reason)
    {
        this.reason = reason;
    }
    
    /**
     * Take (perform) the Action. Should be overridden by the subclass.
     */
    public void take(){}
    
    /**
     * Configure this Action so that it can be performed.
     * @param foundation the ScaPAFrame is provided so that a dialog box can be displayed
     * wherein configuration can take place.
     */
    //public void configure(ScaPAFrame foundation){}
    
    /**
     * @return true if this Action is currently configured, i.e. is ready to be performed.
     */
    public boolean isConfigured()
    {
        return true;
    }    
    
    public void configure(Object object)
    {
    	// Do Nothing
    	//
    	// This legacy Action class is strongly associated with ScaPAFrame.
    	// Normally a ScapaFrame object is passed in for configuration of
    	// this action
    }
    
    /**
     * Activate/deactivate this Action.
     * @param b true to activate, false to deactivate
     */
    public void activate(boolean b)
    {
        active = b;
    }
    
    /**
     * @return true if this Action is currently active, i.e. will be performed when its Load Monitor
     * is triggered or recovered (depending on with which of these events this Action is associated).
     */
    public boolean isActive()
    {
        return active;
    }
 
    /**
     * Save this Action as an 'action' element within a <code>Document</code>.
     * @param document the <code>Document</code> in which to save this Action.
     * @return the 'action' element created.
     */
    public Element save(Document document) throws java.io.IOException
    {
        Element element = document.createElement("action");
        
        switch (reason)
        {
            case TRIGGERED:
                element.setAttribute("reason", "TRIGGERED");
                break;
                
            case RECOVERED:
                element.setAttribute("reason", "RECOVERED");
                break;
        }
        
        element.setAttribute("active", String.valueOf(active));
        
        return element;
    }    
}