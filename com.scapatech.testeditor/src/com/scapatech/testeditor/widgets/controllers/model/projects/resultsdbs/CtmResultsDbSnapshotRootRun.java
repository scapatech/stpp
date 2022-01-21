package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmResultsDbSnapshotRootRun extends CtmResultsDbSnapshotRun
{
	// The root run only differs from its superclass in that it's parent node is always a Snapshot.
	// This is the mechanism whereby every CtmSnapshotRun can reference their ancestral CtmSnapshot.
	
	public CtmResultsDbSnapshotRootRun(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
	}
	
	public CtmResultsDbSnapshot getCtmResultsDbSnapshot()
	{
		return (CtmResultsDbSnapshot)getParent();
	}
}
