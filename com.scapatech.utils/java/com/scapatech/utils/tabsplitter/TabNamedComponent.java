
package com.scapatech.utils.tabsplitter;

/** If you implement this interface and add an instance of your class to a
 *  TabPanel, the text that appears on the tab for that component will
 *  be determined by the getTabName() method.
 */
public interface TabNamedComponent {

	/** This method is called to determine the text that will appear on a tab */
	public String getTabName();
}