
package com.scapatech.utils.tabsplitter;

import java.awt.Insets;
import java.awt.Graphics;
import java.awt.Dimension;
import java.awt.BorderLayout;
/**
 * A simple Panel extension that provides a border and a
 * Button as a label for a sub panel of a splitter
 *
 */
public class BorderPanel extends java.awt.Panel {

/**
 * BorderPanel constructor comment.
 */
public BorderPanel() {
	super();
	setLayout(new BorderLayout());
}
/**
 * BorderPanel constructor comment.
 * @param layout java.awt.LayoutManager
 */
public BorderPanel(java.awt.LayoutManager layout) {
	super(layout);
}
/** Provide room for the etched border */
public Insets getInsets() {
	return new Insets(5,5,5,5);
}
/** Draw an etched border around the contained component */
public void paint(Graphics g) {
	Dimension d = getSize();
	g.setColor(getBackground());
	g.draw3DRect(2,2,d.width-5, d.height-5, true);
	g.draw3DRect(3,3,d.width-7, d.height-7, false);
}	
}