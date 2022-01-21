package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.jface.viewers.ISelection;

public interface ISelectionDisplayer
{
	public void update();
	
	public void selectionChanged(ISelection selection);
}
