package com.scapatech.testeditor.testharness;

import java.awt.Component;
import java.awt.MenuItem;
import java.awt.PopupMenu;

import org.w3c.dom.Element;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.conditions.Condition;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;

/**
 * Condition is presented to the user in the GUI as a 'Load Monitor'. The terms 
 * 'Condition' and 'Load Monitor' should be considered interchangeable.
 * 
 * In essense a Condition is a limiting value applied to a particular metric. When the 
 * actual runtime metric value exceeds this limiting value then the Condition is said 
 * to be triggered, or breached, at which point some action should be taken (typically
 * informing the user). Conditions are used to monitor the performance characteristics
 * of a live system, and the limiting value is significant in terms of  system 
 * performance, e.g. when average response time exceeds a certain value then that is
 * indicative of a performance degradation significant enough to warrant some action
 * on the part of the system manager.
 *
 * In addition to its limiting value (or 'trigger value') , a Condition also has a recovery
 * value (which is by default the same as its trigger value). Having been triggered, the 
 * Condition cannot be triggered again until it has been reset (or recovered). This happens
 * when the runtime metric value falls back below its recovery value.
 *
 * The Condition compares its trigger and recovery values with the average values of its 
 * associated runtime metric. In order to do this a moving averaging 'window' is required.
 * If the average metric value within that window exceeds the trigger value then the 
 * Condition is triggered. The length of this window is another property of the Condition.
 * Default is 10 seconds.
 * 
 * A Condition has 4 actions associated with it; an email action performed when the Condition 
 * is triggered, an email action performed when it is recovered, a sound action performed when
 * it is triggered and a sound action performed when it is recovered.
 *
 * A Condition may be either an upper bound (default) or a lower bound Condition. In other 
 * words it may be triggered either when the runtime metric value exceeds its trigger value,
 * or when the runtime metric value drops below its trigger value.
 * 
 * A Condition also has a name. A default Condition names (based on the combination of a letter
 * from the greek alphabet and the name of the metric being monitored) are generated when the
 * user creates the Condition. This can of course be overwritten so that the user can supply 
 * a more meaningful name.
 */
public class ApplicationCondition extends Condition
{
    /*  The popup menu which appears when the user right clicks on this Condition's visual representation */
    ConditionPopupMenu popup;

    /**
     * Empty Constructor
     */
    public ApplicationCondition()
    {
    	super();
    }
    
    /**
     * @param modality the Modality with which this Condition is to be associated
     */
    public ApplicationCondition(Modality modality)
    {
        super(modality);
    }    
    
    /**
     * @param modality the Modality with which this Condition is to be associated
     * @param metric the index identifier of the metric which this Condition is to monitor
     * <code>Modality.USERCOUNT</code>, <code>Modality.THROUGHPUT</code>,
     * <code>Modality.RESPONSE_TIME<code>, or <code>Modality.FAILS</code>.
     * @param trigger the trigger value (number of active task in case of USERCOUNT, 
     * tasks/sec in case of THROUGHPUT, tasks/sec in case of FAILS, milliseconds in
     * case of RESPONSE_TIME). 
     */
    public ApplicationCondition(Modality modality, int metric, float trigger)
    {
    	super(modality, metric, trigger);
    }    

    /**
     * @param element a 'condition' element from the .test file.
     * @param modality the Modality with which this Condition is to be associated
     */
    public ApplicationCondition(Element element, Modality modality) throws ProjectFileParseException
    {
    	super(element, modality);
    }    
    
    
    /**
     * Checks the current status of this Condition (triggered or recovered)
     */
    public void checkStatus()
    {
    }

    /**
     * Display the Edit Load Monitor dialog in order to edit this Condition
     */
    public void edit()
    {
    }

    /**
     * Remove this Condition from its associated Modality
     */
    public void delete()
    {
        modality.remove(this);
        
        if (autoNamed)
            modality.releaseConditionName(type, letter);
   
        
        removeBar(getBar().getSlider());
        
        //((ApplicationModality)modality).getModalityPanel().getGraph().recreateGrid();
    }    
    
    /**
     * Set/unset this Condition as the 'active' condition. The active Condition is the Condition
     * whose visual representation, the user is currently dragging on the graph in order to directly 
     * alter its trigger or recovery value.
     * @param b true to activate, false to deactivate.
     */
    public void activate(boolean b)
    {
        active = b;
        
        if (active)
        {
            getBar().setColor(Modality.getMetricColor(type));
            
            showRecoverBar(true);
            
            //((ApplicationModality)modality).getModalityPanel().getGraph().activateCondition();
        }
        else
        {
            getBar().setColor(Modality.getMetricColor(type).darker());
            
            settingLatch = false;
            settingTrigger = false;
            
            showRecoverBar(false);
            
            //((ApplicationModality)modality).getModalityPanel().getGraph().recreateGrid();
            
            checkStatus();
        }    
    }

    
    
    /**
     * Reconfigures this condition in response to the user dragging it on the graph.
     * @param y the current y position of the user's mouse on the graph
     */
    public void move(int y)
    {
    	super.move(y);
        
        // Invoke a repaint of the graph to bring this Condition's visual representation up to date       
        //((ApplicationModality)modality).getModalityPanel().getGraph().moveCondition();
    }
    
    /**
     * Display the popup menu which appears when the user right clicks on this Condition's 
     * visual representation offering the choice to edit or delete this Condition
     * @param event the MouseEvent generated by the user's right click on the graph
     */
    public void popup(java.awt.event.MouseEvent event)
    {
        if (popup == null)
        {
            popup = new ConditionPopupMenu(ApplicationCondition.this);
	        
	        //((ApplicationModality)modality).getModalityPanel().add(popup);
	    }    
	                    
	    popup.show((Component)(event.getSource()), event.getX(), event.getY());
    }
    
    /**
     * This inner class specifies the popup menu which appears when the user right clicks
     * on a Condition's visual representation
     */
    class ConditionPopupMenu extends PopupMenu
	{
	    Condition condition;
	    
	    MenuItem edit = new MenuItem("edit");
	    MenuItem delete = new MenuItem("delete");
	    
	    public ConditionPopupMenu(Condition condition)
	    {
	        this.condition = condition;
	        
	        add(edit);
	        add(delete);
	        
       		SymAction lSymAction = new SymAction();
    		edit.addActionListener(lSymAction);
	    	delete.addActionListener(lSymAction);
	    }
	    
     	class SymAction implements java.awt.event.ActionListener
	    {
		    public void actionPerformed(java.awt.event.ActionEvent event)
		    {
			    Object object = event.getSource();
			    if (object == edit)
			    {
			        //edit();
			    }    
			    else if (object == delete)
			    {
			        delete();
			    }    
		    }
	    }
    }
}