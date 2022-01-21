
package com.scapatech.utils.tabsplitter;

import java.awt.Button;
import java.awt.Component;
import java.awt.Panel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 */
class TabLabelPanel extends Panel implements ActionListener {
	private Component comp;      // component to display
	private Button nameButton;   // the "separate me" button 
	private int position;        // the original position
	private String explicitText; // the explicit tab text (if any)

	/** Constructor for TabLabelPanel
	 */
	public TabLabelPanel(String text, Component c, int position, String explicitText) {
		// keep track of the component
		comp = c;
		this.explicitText = explicitText;
		this.position = position;
		
		// Create the title button
		nameButton = new Button(text);
	
		// Listen for the button to be pressed
		nameButton.addActionListener(this);
	
		// Set BorderLayout, lightGray bg
		setLayout(new java.awt.BorderLayout());

		// Create a nice looking border panel and contain the button in it	
		BorderPanel b = new BorderPanel();
		b.add("Center", nameButton);
	
		// Add the title button and the component to the panel
		add("North", b);
		add("Center", c);
	}
	
	/** When the button is pressed, separate the tab from the SplitterPanel */
	public void actionPerformed(ActionEvent e) {
		((SplitterPanel)getParent()).separateTabs(this);
	}
	
	public void decrPosition(int pos) {
		if (pos < position) position--;
	}	
	/** return the component that we're housing */
	public Component getComponent() {
		return comp;
	}
	
	public String getExplicitText() {
		return explicitText;
	}	
	/** return the original position of the component */
	public int getPosition() {
		return position;
	}	
	
	/** return the original tab name of the component */
	public String getTabName() {
		return nameButton.getLabel();
	}
	
	/** remove the component from the panel */
	public Component removeComponent() {
		remove(comp);
		return comp;
	}	
	
}