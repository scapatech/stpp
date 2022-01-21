package com.scapatech.ui.selections;

import java.util.ArrayList;

import com.scapatech.utils.vi.VariableInterface;

public class VariableInterfaceSelections {
	
	public static VariableInterfaceSelections INSTANCE = new VariableInterfaceSelections();

	static Object LOCK = new Object();
	static VariableInterface cur;
	
	static Object LI_LOCK = new Object();
	static ArrayList listeners = new ArrayList();
	
	public void setSelection(VariableInterface vi) {
		synchronized(LOCK) {
			cur = vi;
		}
		synchronized(LI_LOCK) {
			for (int i = 0; i < listeners.size(); i++) {
				VariableInterfaceSelectionListener li = (VariableInterfaceSelectionListener)listeners.get(i);
				li.variableInterfaceSelected(vi);
			}
		}
	}
	
	public VariableInterface getCurrentSelection() {
		synchronized(LOCK) {
			return cur;
		}
	}
	
	public void addVariableInterfaceSelectionListener(VariableInterfaceSelectionListener li) {
		synchronized(LI_LOCK) {
			listeners.add(li);
		}
	}
	
	public void removeVariableInterfaceSelectionListener(VariableInterfaceSelectionListener li) {
		synchronized(LI_LOCK) {
			listeners.remove(li);
		}
	}
}