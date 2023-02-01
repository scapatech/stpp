package com.scapatech.ui.widgets.table;

import org.eclipse.jface.action.Action;

public 	class ShowPTAction extends Action
{
	LegacyTableAdapter table;
	
	public ShowPTAction(LegacyTableAdapter table)
	{
		super("Show plaintext when editing", Action.AS_CHECK_BOX);
		
		this.table = table;
		
		setChecked(table.getShowDecrypted());
	}
	
	public void run()
	{
		table.setShowDecrypted(isChecked());
	}
}
