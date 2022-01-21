
package com.scapatech.utils.splitter;

import java.awt.*;

/** A SplitterSpace is a completely plain lightweight AWT Component.  Its
	only purpose in life is to hold a space that can act as a handle for
	a SplitterBar.
 * <p>Use this code at your own risk!  MageLang Institute is not
 * responsible for any damage caused directly or indirctly through
 * use of this code.
 * <p><p>
	@see SplitterBar
*/
public class SplitterSpace extends Component {
	
	public synchronized Dimension getMinimumSize() {
		return new Dimension(10, 10);
		}
	public synchronized Dimension getPreferredSize() {
		return new Dimension(10, 10);
		}
}