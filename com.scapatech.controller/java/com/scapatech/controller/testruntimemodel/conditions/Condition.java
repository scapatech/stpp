package com.scapatech.controller.testruntimemodel.conditions;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.SystemColor;
import java.awt.image.FilteredImageSource;
import java.awt.image.RGBImageFilter;
import java.math.BigDecimal;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.conditions.actions.Action;
import com.scapatech.controller.testruntimemodel.conditions.actions.EmailAction;
import com.scapatech.controller.testruntimemodel.conditions.actions.SoundAction;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.utils.slider.Bar;
import com.scapatech.utils.slider.Slider;
import com.scapatech.utils.slider.SliderUtilities;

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
public class Condition
{
    // The modalty with which this Condition is associated
    protected Modality modality;
    
    // The name of this Condition
    String name;
    
    // The horizontal line which marks the Condition's trigger value on the appropriate metric slider.
    protected ConditionBar bar;

    // The horizontal line which marks the Condition's recovery value on the appropriate metric slider.    
    protected ConditionBar recoverBar;
    
    // The metric whose value is being monitored by this Condition
    protected int type;
    
    /*  The trigger value. Interpretation of the trigger value is dependant on the metric to be monitored.
        USERCOUNT - number of active task, THROUGHPUT - tasks/sec, FAILS - tasks/sec,
        RESPONSE_TIME - milliseconds. */
    protected float trigger;
    
    /*  Rather than storing the recovery value directly, the absolute difference between the trigger
        value and the recovery value is stored. Interpretation of the latch value is the same as 
        interpretation of the trigger value */
    protected float latch;
    
    // Whether this Condition is an upper bound or a lower bound Condition
    protected boolean upperBound = true;
    
    // The length of the averaging window in milliseconds
    protected int window = 10000;
    
    // The email action performed when the runtime metric value triggers the Condition
    protected EmailAction triggerEmailAction;
    
    // The email action performed when the runtime metric value recovers the Condition
    protected EmailAction recoverEmailAction;
    
    // The sound action performed when the runtime metric value triggers the Condition
    protected SoundAction triggerSoundAction;
    
    // The sound action performed when the runtime metric value recovers the Condition
    protected SoundAction recoverSoundAction;
    
    // True if this Condition is currently triggered (has been triggered but not yet recovered)
    protected boolean triggered;

    // True if this Condition is currently being edited
    protected boolean active;
    
    /*  True if the user is currently changing the trigger value by manipulating the Condition's visual
        representation on the graph */
    protected boolean settingTrigger;
    
    /*  True if the user is currently changing the recovery value by manipulating the Condition's visual
        representation on the graph */
    protected boolean settingLatch;
    
    /*  Used to indicate to the mechanism which redraws this Condition's visual representation on the
        graph, that the Condition's name has changed */
    boolean nameChanged;
    
    // Used to indicate that this Condition's name has been generated automatically
    protected boolean autoNamed;
    
    // The index of the greek letter used to auto name this condition
    protected int letter;
    
    /*  The image of the transparent bar diplaying the Condition's name and draggable by the user to
        set the recovery value, on the visual representation */
    Image triggerBarImage;
    
    /*  The image of the transparent bar draggable by the user to set the recovery value on the visual
        representation */
    Image recoverBarImage;
    
    /*  The area occupied by the triggerBarImage */
    Rectangle triggerBarArea;
    
    /*  The area occupied by the recoverBarImage */
    Rectangle recoverBarArea;
    
    /*  The area occupied by the horizontal, color-code line corresponding to the trigger value on
        the visual representation */
    Rectangle triggerLineArea;
    
    /*  The area occupied by the horizontal, color-code line corresponding to the recovery value on
        the visual representation */
    Rectangle recoverLineArea;
    
    /*  The area occupied by the vertical 3D line joining the trigger line and the recovery line */
    Rectangle joinLineArea;
    
    /*  When the user 'grabs' a condition's visual representation, this variable stores the vertical
        pixel difference between the grab point and the actual trigger (or recovery) value so that
        that difference can be maintained whilst dragging */
    transient int grabOffset;
    
    /**
     * Empty Constructor
     */
    public Condition()
    {
        // Construct the 4 actions as defaults
        
        triggerEmailAction = new EmailAction();
        triggerEmailAction.setCondition(this);
        triggerEmailAction.setReason(Action.TRIGGERED);
        
        triggerSoundAction = new SoundAction();
        triggerSoundAction.setCondition(this);
        triggerSoundAction.setReason(Action.TRIGGERED);

        recoverEmailAction = new EmailAction();
        recoverEmailAction.setCondition(this);
        recoverEmailAction.setReason(Action.RECOVERED);
        
        recoverSoundAction = new SoundAction();
        recoverSoundAction.setCondition(this);
        recoverSoundAction.setReason(Action.RECOVERED);
    }
    
    /**
     * @param modality the Modality with which this Condition is to be associated
     */
    public Condition(Modality modality)
    {
        this();
        
        this.modality = modality;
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
    public Condition(Modality modality, int metric, float trigger)
    {
        this(modality);
        
        type = metric;
        
        this.trigger = trigger;

        
        letter = modality.lockConditionName(type);
        
        if (letter < Modality.greek.length)
        {
            autoNamed = true;
            
            name = createName(letter);
        }    
    }    

    /**
     * @param element a 'condition' element from the .test file.
     * @param modality the Modality with which this Condition is to be associated
     */
    public Condition(Element element, Modality modality) throws ProjectFileParseException
    {
        this(modality);
        
        // Condition name
        name = element.getAttribute("name");
        
        // Condition type (which metric)
        String metricStr = element.getAttribute("metric");
        if (metricStr.equals("THROUGHPUT"))
        {
            setType(Modality.THROUGHPUT);
        }
        else if (metricStr.equals("USERCOUNT"))
        {
            setType(Modality.USERCOUNT);
        }
        else if (metricStr.equals("FAILS"))
        {
            setType(Modality.FAILS);
        }
        else if (metricStr.equals("TIME"))
        {
            setType(Modality.RESPONSE_TIME);
        }
        else
        {
            throw new ProjectFileParseException("Reference to unknown metric \"" + metricStr + "\" in load monitor.");
        }
        
        // Register the Condition name with the Modality's auto naming management system
        setName(name);
        
        // Upper or lower bound
        String upperStr = element.getAttribute("upper");
        if (!upperStr.equals(""))
        {
            upperBound = Boolean.valueOf(upperStr).booleanValue();
        }    
        
        try
        {
            // Trigger value
            String triggerStr = element.getAttribute("trigger");
            if (!triggerStr.equals(""))
            {
                trigger = Float.valueOf(triggerStr).floatValue();
            }
            
            // Latch value
            String latchStr = element.getAttribute("latch");
            if (!latchStr.equals(""))
            {
                latch = Float.valueOf(latchStr).floatValue();
            }
            
            // Averaging window size
            String windowStr = element.getAttribute("window");
            if (!windowStr.equals(""))
            {
                window = Integer.valueOf(windowStr).intValue();
            }
        }
        catch (NumberFormatException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
        
        // Actions
        NodeList actionNodes = element.getElementsByTagName("action");
        int actionsCount = actionNodes.getLength();
        for (int i=0; i<actionsCount; i++)
        {
            Element actionElement = (Element)(actionNodes.item(i));
            
            Element typeElement = (Element)(actionElement.getFirstChild());
            
            boolean active = true;
            
            String activeStr = actionElement.getAttribute("active");
            
            if (!activeStr.equals(""))
            {
                active = Boolean.valueOf(activeStr).booleanValue();
            }    
                
            String reasonStr = actionElement.getAttribute("reason");
            
            if (typeElement.getTagName().equals("sound"))
            {
                if (reasonStr.equals("TRIGGERED"))
                {
                    setTriggerSoundAction(new SoundAction(typeElement, this, Action.TRIGGERED, active));
                }
                else
                {
                    setRecoverSoundAction(new SoundAction(typeElement, this, Action.RECOVERED, active));
                }
            }
            else
            {
                if (reasonStr.equals("TRIGGERED"))
                {
                    setTriggerEmailAction(new EmailAction(typeElement, this, Action.TRIGGERED, active));
                }
                else
                {
                    setRecoverEmailAction(new EmailAction(typeElement, this, Action.RECOVERED, active));
                }
            }
        }    
    }    
    
    /**
     * Save this Condition by creating an element in the document passed in
     * @param document the document in which this Condition should be saved
     */
    public Element save(Document document) throws java.io.IOException
    {
        Element element = document.createElement("condition");
        
        // Name
        element.setAttribute("name", name);
        
        // Type (metric)
        element.setAttribute("metric", Modality.metricXMLNames[type]);
        
        // Upper or lower bound
        element.setAttribute("upper", String.valueOf(upperBound));
        
        // Trigger value
        element.setAttribute("trigger", String.valueOf(trigger));
        
        // Latch value
        element.setAttribute("latch", String.valueOf(latch));
        
        // Averaging window size
        element.setAttribute("window", String.valueOf(window));
        
        // Trigger email action
        if (triggerEmailAction.isConfigured())
        {
            element.appendChild(triggerEmailAction.save(document));
        }
        
        // Trigger sound action
        if (triggerSoundAction.isConfigured())
        {
            element.appendChild(triggerSoundAction.save(document));
        }

        // Recover email action
        if (recoverEmailAction.isConfigured())
        {
            element.appendChild(recoverEmailAction.save(document));
        }

        // Recover sound action
        if (recoverSoundAction.isConfigured())
        {
            element.appendChild(recoverSoundAction.save(document));
        }

        return element;
    }
    
    /**
     * Set the Modality with which this Condition is to be associated
     * @param modality the Modality with which this Condition is to be associated
     */
    public void setModality(Modality modality)
    {
        this.modality = modality;
    }
    
    /**
     * @return the Modality with which this Condition is associated
     */
    public Modality getModality()
    {
        return modality;
    }
    
    /**
     * Sets the name of this Condition. This name setting mechanism is the route to non-automatic 
     * naming, however even names typed in by the user must be compared with automatically generated
     * names and registered if necessary, i.e. it is completely possible for the user to type in a name
     * which is the same as an automatically generated name.
     * @param name the new name for this Condition
     */
    public void setName(String name)
    {
        this.name = name;
        
        /*  Set the nameChanged property so that next time this Condition's visual representation
            is redrawn the name is changed visually */
        nameChanged = true;
        
        if (autoNamed)
        {
            /*  Old name is automatically generated (and therefore currently registered
                with Modality's auto naming management system). */
                
            if (!name.equals(createName(letter)))
            {
                // New name is not same as old name
                
                autoNamed = false;
                
                // De-register old name
                modality.releaseConditionName(type, letter);
            }
        }

        /*  Check to see if the new name matches is the same as a name which could be automatically
            generated. */
        String body = Modality.getMetricName(type) + " ";
        if (name.startsWith(body))
        {
            // The new name starts with the metric name
            
            String tail = name.substring(body.length());
            int index = Modality.indexOfGreekLetter(tail);
            if (index >= 0 && index < 24)
            {
                // The remainder of the new name is a greek letter

                // Register new name    
                modality.lockConditionName(type, index);
                
                autoNamed = true;
                    
                letter = index;
            }    
        }
    }
    
    /**
     * Creates an automatic Condition name based on a particular greek letter
     * @param letter the index identifier of the greek letter (see Modality)
     * @return the automatic Condition name based on the metric name and the greek letter
     */
    public String createName(int letter)
    {
        return Modality.getMetricName(type) + " " + Modality.greek[letter];
    }    
    
    /**
     * @return the current name of this Condition
     */
    public String getName()
    {
        return name;
    }
    
    /**
     * Set the type (metric) of this Condition
     * @param type the index identifier of the metric which this Condition is to monitor
     * <code>Modality.USERCOUNT</code>, <code>Modality.THROUGHPUT</code>,
     * <code>Modality.RESPONSE_TIME<code>, or <code>Modality.FAILS</code>.
     */
    public void setType(int type)
    {
        this.type = type;
    }
    
    /**
     * @return the index identifier of the metric which this Condition monitors
     * <code>Modality.USERCOUNT</code>, <code>Modality.THROUGHPUT</code>,
     * <code>Modality.RESPONSE_TIME<code>, or <code>Modality.FAILS</code>.
     */
    public int getType()
    {
        return type;
    }
    
    /**
     * Set the trigger value for this Condition.
     * @param trigger the trigger value. Units depends on <code>type</code> of this Condition
     * (number of active task for USERCOUNT, tasks/sec for THROUGHPUT, tasks/sec for FAILS,
     * and milliseconds for RESPONSE_TIME). 
     */
    public void setTrigger(float trigger)
    {
        this.trigger = trigger;
    }
    
    /**
     * @return the trigger value for this Condition. Units depends on <code>type</code> of this
     * Condition (number of active task for USERCOUNT, tasks/sec for THROUGHPUT, tasks/sec for 
     * FAILS, and milliseconds for RESPONSE_TIME). 
     */
    public float getTrigger()
    {
        return trigger;
    }
    
    /**
     * Set the latch value (absolute difference between trigger and recovery values) for this Condition.
     * @param latch the latch value. Units depends on <code>type</code> of this Condition
     * (number of active task for USERCOUNT, tasks/sec for THROUGHPUT, tasks/sec for FAILS,
     * and milliseconds for RESPONSE_TIME). 
     */
    public void setLatch(float latch)
    {
        this.latch = latch;
    }
    
    /**
     * Get the latch value (absolute difference between trigger and recovery values) for this Condition.
     * @return the latch value. Units depends on <code>type</code> of this Condition
     * (number of active task for USERCOUNT, tasks/sec for THROUGHPUT, tasks/sec for FAILS,
     * and milliseconds for RESPONSE_TIME). 
     */
    public float getLatch()
    {
        return latch;
    }

    /**
     * Set the upperBound property for this Condition.
     * @param upper true to make Condition upperBound (triggered when metric value exceeds trigger value),
     * false to make Condition lowerBound (triggered when metric value drops below trigger value).
     */
    public void setUpperBound(boolean upper)
    {
        this.upperBound = upper;
    }
    
    /**
     * Set the upperBound property for this Condition.
     * @return true if this Condition is upperBound (triggered when metric value exceeds trigger value),
     * false if this Condition is lowerBound (triggered when metric value drops below trigger value).
     */
    public boolean isUpperBound()
    {
        return upperBound;
    }
    
    /**
     * Set the window size property for this Condition (length of the moving time window within 
     * which runtime metric averages are computed for comparison with trigger and recovery values).
     * @pararm window the new window size in milliseconds.
     */
    public void setWindowSize(int window)
    {
        this.window = window;
    }
    
    /**
     * @return the window size property for this Condition (length of the moving time window within 
     * which runtime metric averages are computed for comparison with trigger and recovery values).
     */
    public int getWindowSize()
    {
        return window;
    }
    
    /**
     * Set the email action to be performed when this Condition is triggered.
     * @param action the new trigger email action.
     */
    public void setTriggerEmailAction(EmailAction action)
    {
        triggerEmailAction = action;
    }

    /**
     * @return the the email action performed when this Condition is triggered.
     */
    public EmailAction getTriggerEmailAction()
    {
        return triggerEmailAction;
    }
    
    /**
     * Set the sound action to be performed when this Condition is triggered.
     * @param action the new trigger sound action.
     */
    public void setTriggerSoundAction(SoundAction action)
    {
        triggerSoundAction = action;
    }
    
    /**
     * @return the the sound action performed when this Condition is triggered.
     */
    public SoundAction getTriggerSoundAction()
    {
        return triggerSoundAction;
    }

    /**
     * Set the email action to be performed when this Condition is recovered.
     * @param action the new recover email action.
     */
    public void setRecoverEmailAction(EmailAction action)
    {
        recoverEmailAction = action;
    }
    
    /**
     * @return the the email action performed when this Condition is recovered.
     */
    public EmailAction getRecoverEmailAction()
    {
        return recoverEmailAction;
    }
    
    /**
     * Set the sound action to be performed when this Condition is recovered.
     * @param action the new recover sound action.
     */
    public void setRecoverSoundAction(SoundAction action)
    {
        recoverSoundAction = action;
    }
    
    /**
     * @return the the sound action performed when this Condition is recovered.
     */
    public SoundAction getRecoverSoundAction()
    {
        return recoverSoundAction;
    }
    
    /**
     * Constructs the <code>ConditionBar</code>s for this Condition (the thin horizontal lines which
     * mark the trigger and recovery values on the slider corresponding to metric being monitored by 
     * this Condition).
     * @param slider the slider on which the ConditionBars will appear.
     */
    public void createBar(Slider slider)
    {
        float latchValue = trigger + latch;
        
        if (upperBound)
        {
            latchValue = trigger - latch;
        }    
            
        bar = new ConditionBar(slider, modality.storage2Display(type, trigger), Modality.getMetricColor(type).darker(), 1);
        recoverBar = new ConditionBar(slider, modality.storage2Display(type, latchValue), Modality.getMetricColor(type), 1);

        showRecoverBar(false);
        recoverBar.setEnabled(false);
        bar.setEnabled(false);
    }
    
    public Bar getBar()
    {
    	return bar;
    }
    
    public Bar getRecoverBar()
    {
    	return recoverBar;
    }

    /**
     * Remove the <code>ConditionBar</code> corresponding to this Condition's trigger value from its slider
     * @param slider the slider containing the trigger ConditionBar.
     */
    public void removeBar(Slider slider)
    {
        slider.removeBar(bar);
    }
    
    /**
     * The <code>ConditionBar</code> corresponding to this Condition's recover value is only displayed while 
     * the user is actively sliding the Condition's visual representation up and down on the graph. This method
     * shows/hides the recovery <code>ConditionBar</code> by adding it to (or removing it from) its slider.
     * @param show true to show the recovery bar, false to hide it.
     */
    public void showRecoverBar(boolean show)
    {
        if (show)
        {
            bar.getSlider().addBar(recoverBar);
        }
        else
        {
            bar.getSlider().removeBar(recoverBar);
        }
    }    

    /**
     * Checks the current status of this Condition (triggered or recovered)
     */
    public void checkStatus()
    {
    	/*
        // Condition status is irrelevant outside execute phase of runtime
        if (modality.getStage() != Modality.EXECUTE)
        {
            return;
        }    
        
        // Buffer existing status
        boolean oldStatus = triggered;
        
        // Initiate variable to store current runtime metric average value
        float average = 0;
        
        try
        {
            //  Get the value from the appropriate metric history buffer averaged over the period of the this Condition's averaging window size
            average = modality.getModalityPanel().getHistory(type).getStore().getAverage(window);
            
            if (type == Modality.RESPONSE_TIME)
            {
                // Convert response time to milliseconds
                average = Project.secs2Millis(average);
            }    
        }
        catch (ArrayIndexOutOfBoundsException e)
        {
            return;
        }    
            
        if (!triggered)
        {
            // Current status is not triggered, check to see if this situation has changed
            if (upperBound)
            {
                if (average > trigger)
                {
                    triggered = true;
                }
            }
            else
            {
                if (average < trigger)
                {
                    triggered = true;
                }
            }
        }    
        else
        {
            // Current status is triggered, check to see if this situation has changed
            if (upperBound)
            {
                if (average <= trigger - latch)
                {
                    triggered = false;
                }
            }
            else
            {
                if (average >= trigger + latch)
                {
                    triggered = false;
                }
            }
        }
        
        if (oldStatus != triggered)
        {
            // Status has changed
            
            if (triggered)
            {
                // Perform trigger actions
                triggerEmailAction.take();
                triggerSoundAction.take();
                
                // Log Condition trigger
                modality.log(new ConditionEvent(this, true));
                
                modality.getProject().addMessage(new LoadMonitorMessage(System.currentTimeMillis(),getDescription(triggered)));
            }
            else
            {
                // Perform recover actions
                recoverEmailAction.take();
                recoverSoundAction.take();
                
                // Log Condition recovery
                modality.log(new ConditionEvent(this, false));

                modality.getProject().addMessage(new LoadMonitorMessage(System.currentTimeMillis(),getDescription(triggered)));
            }    
            
            //  Graph grid needs to be recreated so that Condition's visual representation reflects new state
            if (modality.getActiveCondition() == null)
            {
                modality.getModalityPanel().getGraph().recreateGrid();
            }    
        }    
        */
    }

    /**
     * Display the Edit Load Monitor dialog in order to edit this Condition
     */
    public void edit()
    {
    	/*
        modality.getFoundation().setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));
        
        // Construct and display the dialog
        ConditionDialog dialog = new ConditionDialog(this);
	    dialog.setVisible(true);
	    
  	    if (dialog.isOK())
	    {
	        // The user did not [Cancel] the dialog, and this Condition's properties will have all been overwritten with the values from the dialog
	        
	        // Reposition the trigger ConditionBar
	        bar.setValue(modality.storage2Display(type, trigger));
	        
	        // Reposition the recover ConditionBar
	        if (upperBound)
	        {
	            recoverBar.setValue(modality.storage2Display(type, trigger - latch));
	        }
	        else
	        {
	            recoverBar.setValue(modality.storage2Display(type, trigger + latch));
	        }    

      	    bar.getSlider().updateScale();
      	    
      	    // Recheck status
      	    checkStatus();
      	    
      	    modality.getModalityPanel().getGraph().recreateGrid();
  	    }    
  	    
  	    modality.getFoundation().setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
  	    */
    }

    /**
     * Remove this Condition from its associated Modality
     */
    public void delete()
    {
        modality.remove(this);
        
        if (autoNamed)
        {
            modality.releaseConditionName(type, letter);
        }    
        
        removeBar(bar.getSlider());
        
        //modality.getModalityPanel().getGraph().recreateGrid();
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
            bar.setColor(Modality.getMetricColor(type));
            
            showRecoverBar(true);
            
            //modality.getModalityPanel().getGraph().activateCondition();
        }
        else
        {
            bar.setColor(Modality.getMetricColor(type).darker());
            
            settingLatch = false;
            settingTrigger = false;
            
            showRecoverBar(false);
            
            //modality.getModalityPanel().getGraph().recreateGrid();
            
            //checkStatus();
        }    
    }

    /**
     * Moves this Condition's visual representation on the graph. By this stage the Condition will
     * already have been assigned its new trigger and/or recovery value. This method just brings
     * the visual representation up to date.
     * @param image this is a snapshot image of the whole graph including everything except this
     * Condition (i.e. the grid lines, the metric traces, all the other conditions, and the vertical
     * profiling lines). This snapshot will have been created during the process of 'activating' this
     * Condition.
     * @param g the <code>Graphics</code> context on which to draw the repositioned Condition.
     */
    public void moveLine(Image image, Graphics g)
    {
        hide(image, g);
        
        paint(g, false, image.getWidth(bar.getSlider()));
    }
    
    /**
     * Hides the visual representation of this Condition on the graph by overpainting it with
     * the background image.
     * @param backBuffer this is a snapshot image of the whole graph including everything except this
     * Condition (i.e. the grid lines, the metric traces, all the other conditions, and the vertical
     * profiling lines). This snapshot will have been created during the process of 'activating' this
     * Condition.
     * @param g the <code>Graphics</code> context on which to paint the background image.
     */
    public void hide(Image backBuffer, Graphics g)
    {
        /*  Set the clip for each component of the visual representation and paint the 
            backgound image */
        g.setClip(triggerBarArea);
        g.drawImage(backBuffer, 0, 0, bar.getSlider());

        g.setClip(recoverBarArea);
        g.drawImage(backBuffer, 0, 0, bar.getSlider());

        g.setClip(joinLineArea);
        g.drawImage(backBuffer, 0, 0, bar.getSlider());

        g.setClip(triggerLineArea);
        g.drawImage(backBuffer, 0, 0, bar.getSlider());

        g.setClip(recoverLineArea);
        g.drawImage(backBuffer, 0, 0, bar.getSlider());

        // Reset the clip to cover the whole graph
        g.setClip(0, 0, backBuffer.getWidth(bar.getSlider()), backBuffer.getHeight(bar.getSlider()));
    }    

    /**
     * Paint this Condition's visual representation on the graph.
     * @param g the <code>Graphics</code> context on which to paint.
     * @param activate true if we are in the process of creating a snapshot image of the graph 
     * displaying everything except the Condition being activated (i.e. the Condition being made 
     * ready to dragged up and down the graph by the user). This snapshot acts as a background 
     * which we can use to paint over (and therefore hide) the active condition as it is being 
     * dragged by the user. If activate is true and this is the active condition then this 
     * Condition will not be painted.
     * @param canvasWidth the width of the graph.
     */
    public void paint(Graphics g, boolean activate, int canvasWidth)
    {
        if (activate && active)
        {
            return;
        }    
            
        // Work out the drawing areas for the various components of the visual representation
        triggerBarArea = getTriggerBarDrawingArea(getYPixel(trigger) , g);
        recoverBarArea = getRecoverBarDrawingArea(getYPixelLatch(trigger));
        joinLineArea = getJoinLineDrawingArea();            
        triggerLineArea = getTriggerLineDrawingArea(canvasWidth);
        recoverLineArea = getRecoverLineDrawingArea(canvasWidth);
            
        // Draw the various components of the visual representation
        paintTriggerBar(g);
        paintRecoverBar(g);
        paintJoinLine(g);
        paintTriggerLine(g);
        paintRecoverLine(g);

        // Reset nameChanged property    
        if (nameChanged) nameChanged = false;
    }
    
    /**
     * Convert a value expressed in the same units as the trigger value is currently stored
     * to a pixel position (y coordinate only) on the graph.
     * @param value the value to be converted
     * @return the corresponding pixel value (y coordinate only).
     */
    private int getYPixel(float value)
    {
        return (int)(bar.getSlider().value2Pixel(modality.storage2Display(type, value)));
    }    
    
    /**
     * Add or subtract the <code>latch</code> value (depending on whether this Condition is an
     * upper or lower bound) to a value and convert the result (expressed in the same units as the
     * trigger value is currently stored) to a pixel position (y coordinate only) on the graph.
     * @param value the value to be converted
     * @return the corresponding pixel value (y coordinate only).
     */
    private int getYPixelLatch(float value)
    {
        float latchPosition = value + latch;

        if (upperBound)
        {
            latchPosition = value - latch;
        }
        
        return (int)(bar.getSlider().value2Pixel(modality.storage2Display(type, latchPosition)));
    }    

    /**
     * Get the Rectangle which will be covered by the <code>triggerBarImage</code>.
     * @param yPos the y pixel position on the graph corresponding to this Condition's trigger value
     * @param g the <code>Graphics</code> context which will be used to draw this Condition's visual
     * representation - this is needed to get the FontMetrics and thereby calculate the area consumed
     * by the Condition name.
     * @return the Rectangle covered.
     */
    private Rectangle getTriggerBarDrawingArea(int yPos, Graphics g)
    {
        int nameWidth = g.getFontMetrics().stringWidth(name) + 4;
        int nameHeight = g.getFontMetrics().getHeight() + 4;
            
        if (upperBound)
        {
            return new Rectangle(2,
                                 yPos - nameHeight,
                                 nameWidth,
                                 nameHeight);
        }    
        else
        {
            return new Rectangle(2,
                                 yPos,
                                 nameWidth,
                                 nameHeight);
        }    
    }
    
    /**
     * Get the Rectangle which will be covered by the <code>recoverBarImage</code>.
     * @param yPos the y pixel position on the graph corresponding to this Condition's recover value
     * @return the Rectangle covered.
     */
    private Rectangle getRecoverBarDrawingArea(int yPos)
    {
        if (upperBound)
        {
            return new Rectangle(triggerBarArea.x,
                                 yPos + 1,
                                 triggerBarArea.width/2,
                                 7);
        }    
        else
        {
            return new Rectangle(2,
                                 yPos - 7,
                                 triggerBarArea.width/2,
                                 7);
        }    
    }
    
    /**
     * Get the Rectangle which will be covered by the <code>joinLineImage</code>.
     * @return the Rectangle covered.
     */
    private Rectangle getJoinLineDrawingArea()
    {
        if (upperBound)
        {
            return new Rectangle(recoverBarArea.x + recoverBarArea.width/2 - 4,
                                 triggerBarArea.y + triggerBarArea.height,
                                 4,
                                 recoverBarArea.y - (triggerBarArea.y + triggerBarArea.height));
        }
        else
        {
            return new Rectangle(recoverBarArea.x + recoverBarArea.width/2 - 4,
                                 recoverBarArea.y + recoverBarArea.height,
                                 4,
                                 triggerBarArea.y - (recoverBarArea.y + recoverBarArea.height));
        }
    }    

    /**
     * Get the Rectangle which will be covered by the <code>triggerLineImage</code>.
     * @param width the width of the graph on which the visual representation is to be drawn
     * @return the Rectangle covered.
     */
    private Rectangle getTriggerLineDrawingArea(int width)
    {
        if (upperBound)
        {
            return new Rectangle(joinLineArea.x + joinLineArea.width,
                                 triggerBarArea.y + triggerBarArea.height,
                                 width - (joinLineArea.x + joinLineArea.width) - 1, 
                                 1);
        }
        else
        {
            return new Rectangle(joinLineArea.x + joinLineArea.width,
                                 triggerBarArea.y - 1,
                                 width - (joinLineArea.x + joinLineArea.width) - 1, 
                                 1);
        }
    }    
    
    /**
     * Get the Rectangle which will be covered by the <code>recoverLineImage</code>.
     * @param width the width of the graph on which the visual representation is to be drawn
     * @return the Rectangle covered.
     */
    private Rectangle getRecoverLineDrawingArea(int width)
    {
        if (upperBound)
        {
            return new Rectangle(joinLineArea.x + joinLineArea.width,
                                 recoverBarArea.y - 1,
                                 width - (joinLineArea.x + joinLineArea.width) - 1, 
                                 1);
        }
        else
        {
            return new Rectangle(joinLineArea.x + joinLineArea.width,
                                 recoverBarArea.y + recoverBarArea.height,
                                 width - (joinLineArea.x + joinLineArea.width) - 1, 
                                 1);
        }
    }

    /**
     * Paint the image of the transparent bar diplaying the Condition's name on the 
     * visual representation
     * @param g the <code>Graphics</code> context on which to paint
     */       
    private void paintTriggerBar(Graphics g)
    {
        // Create the transparent bar image if necessary
        if (triggerBarImage == null || nameChanged)
        {
            triggerBarImage = bar.getSlider().createImage(triggerBarArea.width, triggerBarArea.height);
            Graphics gImage = triggerBarImage.getGraphics();

            draw3DBox(gImage, 0, 0, triggerBarArea.width, triggerBarArea.height, SystemColor.control);
            
            triggerBarImage = bar.getSlider().createImage(new FilteredImageSource(triggerBarImage.getSource(), new ColorFilter())); 
        }    
            
        g.drawImage(triggerBarImage, triggerBarArea.x, triggerBarArea.y, bar.getSlider());
        
        // Condition name text is normally gray. It turns red if Condition is triggered.
        g.setColor(Color.darkGray);
        if (triggered)
        {
            g.setColor(Color.red);
        }
        
        // Paint the condition name
        int nameAscent = g.getFontMetrics().getAscent();
        g.drawString(name, 2, triggerBarArea.y + nameAscent + 2);
    }    
    
    /**
     * Paint the image of the transparent bar draggable by the user to set the recovery
     * value on the visual representation
     * @param g the <code>Graphics</code> context on which to paint
     */
    private void paintRecoverBar(Graphics g)
    {
        // Create the transparent bar image if necessary
        if (recoverBarImage == null || nameChanged)
        {
            recoverBarImage = bar.getSlider().createImage(recoverBarArea.width, recoverBarArea.height);
            Graphics gImage = recoverBarImage.getGraphics();

            draw3DBox(gImage, 0, 0, recoverBarArea.width, recoverBarArea.height, SystemColor.control);
            
            recoverBarImage = bar.getSlider().createImage(new FilteredImageSource(recoverBarImage.getSource(), new ColorFilter())); 
        }    
            
        g.drawImage(recoverBarImage, recoverBarArea.x, recoverBarArea.y, bar.getSlider());
    }    
    
    /**
     * Paint the metric color-coded, horizontal line on the graph corresponding
     * to the trigger value on the visual representation
     * @param g the <code>Graphics</code> context on which to paint
     */
    private void paintTriggerLine(Graphics g)
    {
        if (settingLatch || settingTrigger)
        {
            g.setColor(Modality.getMetricColor(type));
        }
        else
        {
            g.setColor(Modality.getMetricColor(type).darker());
        }    
        g.drawLine(triggerLineArea.x, triggerLineArea.y, triggerLineArea.x + triggerLineArea.width, triggerLineArea.y);
    }    

    /**
     * Paint the metric color-coded, horizontal line on the graph corresponding
     * to the recovery value on the visual representation
     * @param g the <code>Graphics</code> context on which to paint
     */
    private void paintRecoverLine(Graphics g)
    {
        if (recoverLineArea.y != triggerLineArea.y)
        {
            if (settingLatch || settingTrigger)
            {
                g.setColor(Modality.getMetricColor(type));
            }
            else
            {
                g.setColor(Modality.getMetricColor(type).darker());
            }    

            g.drawLine(recoverLineArea.x, recoverLineArea.y, recoverLineArea.x + recoverLineArea.width, recoverLineArea.y);
        }    
    }    

    /**
     * Paint the horizontal 3D line joining the trigger line and the recovery line on the
     * visual representation.
     * @param g the <code>Graphics</code> context on which to paint     
     */
    private void paintJoinLine(Graphics g)
    {
        if (recoverLineArea.y != triggerLineArea.y)
        {
            g.setColor(SystemColor.control.brighter());
            g.drawLine(joinLineArea.x, joinLineArea.y, joinLineArea.x, joinLineArea.y + joinLineArea.height);
        
            g.setColor(SystemColor.control);
            g.drawLine(joinLineArea.x + 1, joinLineArea.y, joinLineArea.x + 1, joinLineArea.y + joinLineArea.height);

            g.setColor(SystemColor.control.darker());
            g.drawLine(joinLineArea.x + 2, joinLineArea.y, joinLineArea.x + 2, joinLineArea.y + joinLineArea.height);

        }    
    }    

    /**
     * Determines if a given pixel point is contained by this Condition's visual representation
     * and if so configures this Condition so that it knows whether the user wishes to drag the
     * whole condition (to set the trigger value), or just to drag the recovery bar (to set the 
     * recovery value). Also sets the <code>grabOffset</code>.
     * @param x the x coordinate of the pixel point in question
     * @param y the y coordinate of the pixel point in question
     * @return true if either the trigger bar or the recovery bar contains the point.
     */
    public boolean contains(int x, int y)
    {
        if (triggerBarArea.contains(x, y))
        {
            grabOffset = y - triggerBarArea.y;
            
            settingTrigger = true;
            
            return true;
        }
        else if (recoverBarArea.contains(x, y))
        {
            grabOffset = y - recoverBarArea.y;
            
            settingLatch = true;
            
            return true;
        }    
        return false;
    }    

    /**
     * Reconfigures this condition in response to the user dragging it on the graph.
     * @param y the current y position of the user's mouse on the graph
     */
    public void move(int y)
    {
        /*  Subtract the grabOffset to obtain the pixel position of the top of the bar (trigger
            or recovery) */
        y -= grabOffset;
        
        /*  The user may be either dragging the trigger bar to change the trigger value (and the 
            recovery value), or dragging the recovery bar to change only the recovery value. */
        if (settingTrigger)
        {
            // User is dragging the trigger bar and the result of that drag must be validated.

            /*  Convert the pixel position of the top of the trigger bar to the pixel position of the
                new trigger value */
            if (upperBound)
            {
                y += triggerBarArea.height;
            }
            
            /*  Convert the pixel position of the new trigger value to the nearest tick mark point
                on the corresponding metric slider and expressed in the units of that scale */
            trigger = (float)(SliderUtilities.round(bar.getSlider().pixel2Value(y), bar.getSlider().getUnitIncrement()));
            
            /*  Ensure the new trigger value doesn't exceed the min or max possible values on the 
                corresponding metric slider */
            if (trigger > bar.getSlider().getMaxLimit())
            {
                trigger = (float)(bar.getSlider().getMaxLimit());
            }
            if (trigger < bar.getSlider().getMinLimit())
            {
                trigger = (float)(bar.getSlider().getMinLimit());
            }    
            
            // Reposition the trigger ConditionBar on the slider
            bar.setValue(trigger);

            // Convert the trigger value to its stored format
            trigger = modality.display2Storage(type, (double)trigger);
            
            // Determine the recovery value
            float latchValue = 0;
            if (upperBound)
            {
                latchValue = trigger - latch;
            }
            else
            {
                latchValue = trigger + latch;
            }

            // Convert recovery value to format and units of corresponding slider
            latchValue = (float)(modality.storage2Display(type, latchValue));
            
            // Ensure recovery value does not exceed max or min possible values on slider
            boolean latchNeedsChanged = false;
            if (upperBound)
            {
                if (latchValue < bar.getSlider().getMinLimit())
                {
                    latchValue = (float)bar.getSlider().getMinLimit();
                    
                    latchNeedsChanged = true;
                }
            }
            else
            {
                if (latchValue > bar.getSlider().getMaxLimit())
                {
                    latchValue = (float)bar.getSlider().getMaxLimit();
                    
                    latchNeedsChanged = true;
                }
            }
            
            // Alter the latch property if necessary
            if (latchNeedsChanged)
            {
                latchValue = modality.display2Storage(type, (double)latchValue);
                
                latch = Math.abs(trigger - latchValue);
            }
        }
        else if (settingLatch)
        {
            // User is dragging the recovery bar and the results of that drag must be validated.

            /*  Convert the pixel position of the top of the recovery bar to the pixel position of the
                new recovery value */
            if (!upperBound)
            {
                y += recoverBarArea.height;
            }
            
            /*  Convert the pixel position of the new recovery value to the nearest tick mark point
                on the corresponding metric slider and expressed in the units of that scale */
            latch = (float)(SliderUtilities.round(bar.getSlider().pixel2Value(y), bar.getSlider().getUnitIncrement()));
            
            /*  Ensure the new recovery value doesn't exceed the min or max possible values on the 
                corresponding metric slider */
            if (latch > bar.getSlider().getMaxLimit())
            {
                latch = (float)(bar.getSlider().getMaxLimit());
            }
            if (latch < bar.getSlider().getMinLimit())
            {
                latch = (float)(bar.getSlider().getMinLimit());
            }    

            // Convert the recovery value to its stored format
            latch = modality.display2Storage(type, (double)latch);
            
            // Ensure the user has not dragged the recovery bar 'through' the trigger bar
            if (upperBound)
            {
                if (latch > trigger)
                {
                    latch = trigger;
                }
            }
            else
            {
                if (latch < trigger)
                {
                    latch = trigger;
                }
            }    
            
            // Store the latch value as the difference between the trigger and recovery values
            latch = Math.abs(trigger - latch);
        }
        
        // Calculate the recovery value
        float latchValue = trigger + latch;
        if (upperBound)
        {
            latchValue = trigger - latch;
        }    

        // Reposition the recovery ConditionBar on the metric slider
        recoverBar.setValue(modality.storage2Display(type, latchValue));
        bar.getSlider().externalRepaint();
    }
    
    /**
     * Gets a textual description of this Condition including its name and a description
     * of how it is triggered or recovered.
     * @param triggered if true the description returned will describe this Condition's triggering
     * criteria, if false it will describe its recovery criteria.
     * @return the textual description
     */
    public String getDescription(boolean triggered)
    {
        StringBuffer buffy = new StringBuffer();
        
        buffy.append(name + " - ");
        
        if (triggered)
        {
            buffy.append("Triggered if average ");
        }    
        else
        {
            buffy.append("Recovered if average ");
        }    
        
        String units = null;
        
        buffy.append(Modality.getMetricName(type));

        if (triggered)
        {
            if (upperBound)
            {
                buffy.append(" exceeds ");
            }
            else
            {
                buffy.append(" drops below ");
            }
            
            buffy.append(String.valueOf(rounder(modality.storage2Display(type, trigger))));
        }
        else
        {
            if (upperBound)
            {
                buffy.append(" drops below ");
            }
            else
            {
                buffy.append(" exceeds ");
            }
            
            float latchValue = trigger + latch;
            
            if (upperBound)
            {
                latchValue = trigger - latch;
            }    
            
            buffy.append(String.valueOf(rounder(modality.storage2Display(type, latchValue))));
        }
        
        buffy.append(" " + modality.getMetricUnits(type));
        
        return buffy.toString();
    }
    
    public void popup(java.awt.event.MouseEvent event)
    {
    	/*
        if (popup == null)
        {
            popup = new ConditionPopupMenu(ApplicationCondition.this);
	        
	        ((ApplicationModality)modality).getModalityPanel().add(popup);
	    }    
	                    
	    popup.show((Component)(event.getSource()), event.getX(), event.getY());
	    */
    }


    /**
     * Round some double to 3 decimal places and return it as a string
     */
    private String rounder(double d) {
        try {
            java.text.DecimalFormat tmp = new java.text.DecimalFormat("0.##");
            return tmp.format(((new BigDecimal(d)).setScale(2, BigDecimal.ROUND_HALF_EVEN)).doubleValue());
        } catch (NumberFormatException e) {
            return "(+/-)Infinity";
        }
    }//end method
    
    /**
     * @param condition the <code>Condition</code> submitted for comparison
     * @return true if this Condition is equivalent (has the same state) as <code>condition</code>     
     */
    public boolean equals(Condition condition)
    {

        if (!name.equals(condition.getName()))
        {
            return false;
        }    
        else if (type != condition.getType())
        {
            return false;
        }    
        else if (trigger != condition.getTrigger())
        {
            return false;
        }    
        else if (latch != condition.getLatch())
        {
            return false;
        }
        else if (upperBound != condition.isUpperBound())
        {
            return false;
        }    
        else if (window != condition.getWindowSize())
        {
            return false;
        }    
        else if (!triggerEmailAction.equals(condition.getTriggerEmailAction()))
        {
            return false;
        }    
        else if (!triggerSoundAction.equals(condition.getTriggerSoundAction()))
        {
            return false;
        }    
        else if (!recoverEmailAction.equals(condition.getRecoverEmailAction()))
        {
            return false;
        }    
        else if (!recoverSoundAction.equals(condition.getRecoverSoundAction()))
        {
            return false;
        }    
        else
        {
            return true;
        }    
    }
    
    /**
     * The ColorFilter used to make the trigger bar and the recover bar transparent on the graph
     */
    private final class ColorFilter extends RGBImageFilter 
    { 
        public int filterRGB(int x, int y, int rgb) 
        { 
            return rgb & 0x80ffffff; 
        } 
    }
    
    /**
     * Draws a raised 3D Rectangle.
     * @param g the <code>Graphics</code> context on which to draw
     * @param x the x coordinate of the top left corner of the required rectangle
     * @param y the y coordinate of the top left corner of the required rectangle
     * @param w the width of the required rectangle
     * @param h the height of the required rectangle
     * @param color the color of the required rectangle
     */
    protected void draw3DBox(Graphics g, int x, int y, int w, int h, Color color)
    {
        g.setColor(color.darker().darker());
        g.fillRect(x, y, w, h);
        
        g.setColor(color);
        g.fillRect(x, y, w-1, h-1);
        
        g.setColor(color.darker());
        g.fillRect(x+1, y+1, w-2, h-2);
        
        g.setColor(color.brighter());
        g.fillRect(x+1, y+1, w-3, h-3);
        
        g.setColor(color);
        g.fillRect(x+2, y+2, w-4, h-4);
    }
    
    /**
     * An extension of com.scapatech.utils.slider.Bar used to mark the positions of a Condition's
     * trigger and recovery values on the corresponding metric sliders
     */
    class ConditionBar extends Bar
    {
        boolean visible = true;
        
        public ConditionBar(Slider slider, double value, Color color, int size)
        {
    	    super(slider, value, color);
        	
    	    this.size = size;
        }
            
        public void paint(Graphics g)
        {
            if (visible)
            {
                g.setColor(this.color);
                
                area = getDrawingArea(value);
                
                g.fillRect(1, area.y, this.slider.getSize().width - 2, area.height);
            }    
        } 
        
        public void setVisible(boolean b)
        {
            visible = b;
        }
        
        public boolean isVisible()
        {
            return visible;
        }    
    }    
}