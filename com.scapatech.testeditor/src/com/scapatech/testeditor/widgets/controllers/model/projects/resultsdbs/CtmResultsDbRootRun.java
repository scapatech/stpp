package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmResultsDbRootRun extends CtmResultsDbRun
{
	// The root run only differs from its superclass in that it's parent node is always a ResultsDb.
	// This is the mechanism whereby every CtmResultsDbRun can reference their ancestral CtmResultsDb.
	
	public CtmResultsDbRootRun(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
	}
	
	public CtmResultsDb getCtmResultsDb()
	{
		return (CtmResultsDb)getParent();
	}
}
