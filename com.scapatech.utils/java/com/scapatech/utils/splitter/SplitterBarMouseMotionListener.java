
package com.scapatech.utils.splitter;

import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

/**
*/
class SplitterBarMouseMotionListener extends MouseMotionAdapter {
	private SplitterBar s;
	
	public SplitterBarMouseMotionListener(SplitterBar s) {this.s = s;}
   	public void mouseDragged(MouseEvent e) {s.mouseDrag(e);}            
}