package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;

public class CtmResultsDbSnapshotMapping extends CtmResultsDbBehaviourMapping
{
	public CtmResultsDbSnapshotMapping(CtmResultsDbSnapshot parent) throws ScapaJapiException
	{
		super(parent, parent.getPresentationName());
		
		setBehaviourMappingId(getScapaJapiController().projectGetResultsDbSnapshotMapping(getCtmProject().getName(), getCtmResultsDb().getName(), getCtmResultsDbSnapshot().getName()));
	}
	
	public String getTreeLabel()
	{
		return TestEditorPlugin.getString("MAIN");
	}
}
