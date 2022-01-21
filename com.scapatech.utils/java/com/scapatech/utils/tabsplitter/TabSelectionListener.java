
package com.scapatech.utils.tabsplitter;

/** This interface describes the communcation between a TabPanel and
 *  a class that wants to listen in on tabs that are selected.
 *
 */
public interface TabSelectionListener {

	/** This method is called whenever the selected tab is changed in a TabPanel */
	public void tabSelected(TabSelectionEvent e);
}