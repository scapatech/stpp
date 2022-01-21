package com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator;

import javax.swing.*;

// &lt;in&gt;
/**
 * Interface used for the creation of custom displays of &lt;in&gt; (possibly
 * nested &lt;in&gt;) elements.  Once the string to be displayed has been 
 * reconstructed (using NodeReconstructor), it is passed in the display
 * function.  Also include is a JPanel, which is the area that the Formatter
 * has to display itself in.  <br>
 * This interface exists so that information which needs to be displayed
 * in an custom format can be rendered in whatever format the designer feels
 * is appropriate.
 *
 * @see NodeReconstructor
 */
public interface Formatter
{
	/** 
	 * Display the String in the JPanel using whatever methods may be necessary
	 *
	 * @param str The String to be displayed
	 * @param panel The panel the formatter should display in
	 */
    public void display( String str, JPanel panel );   
}