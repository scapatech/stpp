package com.scapatech.ui.widgets.table;

import org.eclipse.jface.action.Action;

public 	class ShowPTAction extends Action
{
	TableAdapter table;
	
	public ShowPTAction(TableAdapter table)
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
