package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.jface.viewers.ISelection;

import com.scapatech.utils.logger.LogStack;

public interface ISelectionDisplayer
{
	public void update();
	
	public void selectionHasChanged(LogStack logStack, ISelection selection);
	
	public void clearCache();
}
