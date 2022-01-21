
package com.scapatech.utils.tabsplitter;

/**
 *  <p>Use this code at your own risk!  MageLang Institute is not
 *  responsible for any damage caused directly or indirectly through
 *  use of this code.
 */
import java.util.EventObject;
import java.awt.Component;

public class TabSelectionEvent extends EventObject {
	private Object visibleComponent;
	private int    physicalTab;
	private String selectedName;
	private int    visibleComponentNum[];

/**
 * TabSelectionEvent constructor comment.
 * @param source java.lang.Object
 */
public TabSelectionEvent(Object source, Object visibleComponent,
	                       int physicalTab, String selectedName,
	                       int visibleComponentNum[]) {
	super(source);
	this.visibleComponent = visibleComponent;
	this.physicalTab = physicalTab;
	this.selectedName = selectedName;
	this.visibleComponentNum = visibleComponentNum;
}
	public int getPhysicalTab() {
		return physicalTab;
	}	
	public String getSelectedName() {
		return selectedName;
	}	
	public Object getVisibleComponent() {
		return visibleComponent;
	}	
	public String toString() {
		String lineSep = System.getProperty("line.separator");
		
		String nums="";
		for(int i=0;i<visibleComponentNum.length;i++) {
			if (i == 0)
				nums += visibleComponentNum[i];
			else
				nums += "," + visibleComponentNum[i];
		}	

		String comps="";
		if (visibleComponent instanceof Component)
			comps = visibleComponent.toString();
		else {
			for(int i=0;i<((Object[])visibleComponent).length;i++) {
				if (i == 0)
					comps += ((Object[])visibleComponent)[i];
				else
					comps += "," + lineSep + ((Object[])visibleComponent)[i];
			}	
			comps = "{" + comps + "}";
		}	
		
		return getClass().getName()+" [" + physicalTab +
		       ", \""+selectedName+"\", {"+nums+"}, "+
		       lineSep + comps +"]";
	}	
	public int[] visibleComponentNum() {
		return visibleComponentNum;
	}	
}