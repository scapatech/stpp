package com.scapatech.ui.widgets.treeble;

import org.eclipse.jface.action.Action;

public class ShowPTAction extends Action
{
	Treeble treeble;
	
	public ShowPTAction(Treeble treeble)
	{
		super("Show plaintext when editing", Action.AS_CHECK_BOX);
		this.treeble = treeble;
		setChecked(treeble.getShowDecrypted());
	}
	
	public void run()
	{
		treeble.setShowDecrypted(isChecked());
	}
}