package com.scapatech.controller.testruntimemodel.data;

import java.awt.*;
import com.scapatech.utils.slider.*;

/**
 * A <code>History</code> embodies a metric history buffer.
 *
 * It is little more than a container for a <code>Store</code>, which actually
 * stores the history of values for the metric on a second by second basis, and a
 * <code>Display</code> which presents a view of the Store according to scale
 * and averaging preferences set by the user.
 */
public class History
{
    /*  A <code>SUM</code> type History is one where for each second in the
        <code>Store</code> all values received during that second are summed 
        together to form the historic value for that second */
    public static final int SUM = 0;
    
    /*  An <code>AVERAGE</code> type History is one where for each second in the
        <code>Store</code> all values received during that second are averaged 
        together to form the historic value for that second */
    public static final int AVERAGE = 1;
    
    /*  A <code>USERCOUNT</code> type History is a special case of an
        <code>AVERAGE</code> type History where the average applied is a time
        biased average. In other words each individual value received for a given
        second is weighted according to the length of time that value persists
        before another value comes along */
    public static final int USERCOUNT = 2;

    // The Graph on which this metric history is to be painted
    //Graph graph;
    
    // The metric color coding applied to this History
    Color color;
    
    /*  The <code>Store</code> stores the metric history data on a second by second
        basis */
    Store store;

    /*  The type of this History; <code>SUM</code>, <code>AVERAGE</code> or
        <code>USERCOUNT</code> */
    int type;
    
    // A string which describes the metric being plotted by this History
    String descriptor;
    
    /**
     * Constructor
     * @param graph the Graph on which this metric history is to be painted
     * @param color the metric color coding applied to this History
     * @param horizontal the horizontal scale slider
     * @param vertical the vertical scale slider
     * @param type <code>SUM</code>, <code>AVERAGE</code>, or <code>USERCOUNT</code> 
     */
    public History(Color color, int type, String descriptor)
    {
        //this.graph = graph;
        
        this.color = color;
        
        this.type = type;
        
        this.descriptor = descriptor;
        
        store = new Store(this);
    }
    
    /**
     * @return the type of this History; <code>SUM</code>, <code>AVERAGE</code>,
     * or <code>USERCOUNT</code>
     */
    public int getType()
    {
        return type;
    }
    
    /**
     * @return the descriptor of this History
     */
    public String getDescriptor()
    {
        return descriptor;
    }    
    
    /**
     * @return the Graph on which this metric history is painted
     */
    /*
    public Graph getGraph()
    {
        return graph;
    }
    */
    
    /**
     * @return the <code>Store</code> associated with this History
     */
    public Store getStore()
    {
        return store;
    }
    
    /**
     * @return the Color used to paint this history buffer
     */
    public Color getColor()
    {
        return color;
    }
    
    /**
     * @param color the Color used to paint this history buffer
     */
    public void setColor(Color color)
    {
        this.color = color;
    }    
    
    /**
     * Clear all data form the <code>Store</code> and <code>Display</code>
     */
    public void clear()
    {
        store.clear();
    }    
}