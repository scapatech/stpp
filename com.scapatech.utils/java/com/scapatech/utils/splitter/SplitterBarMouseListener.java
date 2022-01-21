
package com.scapatech.utils.splitter;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
*/
class SplitterBarMouseListener extends MouseAdapter {
	private SplitterBar s;
	
	public SplitterBarMouseListener(SplitterBar s) {this.s = s;}
	public void mouseEntered(MouseEvent e) {s.mouseEnter(e);}
	public void mouseExited(MouseEvent e) {s.mouseExit(e);}
	public void mouseReleased(MouseEvent e) {s.mouseRelease(e);}
}