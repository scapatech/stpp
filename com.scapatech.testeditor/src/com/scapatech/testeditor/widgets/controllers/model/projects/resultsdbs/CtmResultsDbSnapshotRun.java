package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import java.util.ArrayList;

import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRunState;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmResultsDbSnapshotRun extends CtmResultsDbRun
{
	public CtmResultsDbSnapshotRun(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
	}
	
	public CtmResultsDbSnapshot getCtmResultsDbSnapshot()
	{
		return ((CtmResultsDbSnapshotRun)getParent()).getCtmResultsDbSnapshot();
	}
	
	public CtmResultsDb getCtmResultsDb()
	{
		return getCtmResultsDbSnapshot().getCtmResultsDb();
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		ArrayList<String> runs = getCachedChildRuns();
		for (int i=0; i<runs.size(); i++)
			children.add(new CtmResultsDbSnapshotRun(this, runs.get(i)));

		markChildrenCached(true);
	}

	protected CtmRunState getCachedRunState()
	{
		return getCtmResultsDbSnapshot().getRunsModel().getCachedRunState(getName());
	}
	
	protected ArrayList<String> getCachedChildRuns()
	{
		return getCtmResultsDbSnapshot().getRunsModel().getCachedChildRuns(getName());
	}
	
	public String getUniqueSettingsId() 
	{
		return getCtmResultsDbSnapshot().getUniqueSettingsId() + "\\" + SCProjectsHelper.RUN_TLA + "\\" + getName();
	}

	/*
	public String getInformation()
	{
		StringBuffer info = new StringBuffer("Name:  " + getPresentationName());

		try
		{
			String desc = getDescription();
			
			info.append("\n\nDescription:  " + (desc.trim().length() > 0 ? desc : "None"));
			info.append("\n\nProject:  " +  getCtmProject().getPresentationName());
			info.append("\nResults-Database:  " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getCtmProject().getControllerWorkspaceRelativePath() + "\\" + getCtmResultsDb().getName());
			info.append("\nRunGuid:  " + getRunId());
			info.append("\n\nDefinition:  " + RUN_DESC);
		}
		catch (ScapaJapiException e)
		{
			TestEditorPlugin.logError(getClass().getSimpleName() + ".getInformation()", "Unexpected " + e.getClass().getSimpleName() + " while gathering Run information..", e);
		}
			
		return info.toString();
	}
	*/
}
