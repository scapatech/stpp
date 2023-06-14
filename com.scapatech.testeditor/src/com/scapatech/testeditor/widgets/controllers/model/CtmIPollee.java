package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;

import org.eclipse.swt.widgets.Display;

import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.utils.logger.LogStack;

public interface CtmIPollee
{
	public boolean isPollable();
	
	public Display getDisplay();
	
	public void refreshElements(LogStack logStack, ArrayList<CtmElement> modelElements, ArrayList<CtmElement> autoSelect);
	
	public boolean isPolleeExpanded(CtmElement modelElement);
	
	public boolean isPolleeHidden(CtmElement modelElement);
	
	public CtmElement getVisibleRoot();
}
