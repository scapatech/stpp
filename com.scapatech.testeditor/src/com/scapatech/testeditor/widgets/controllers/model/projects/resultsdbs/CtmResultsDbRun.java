package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import java.util.ArrayList;

import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRunState;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmResultsDbRun extends CtmRun
{
	public CtmResultsDbRun(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
	}
	
	public CtmResultsDb getCtmResultsDb()
	{
		return ((CtmResultsDbRun)getParent()).getCtmResultsDb();
	}
	
	public CtmProject getCtmProject()
	{
		return getCtmResultsDb().getCtmProject();
	}

	public ScapaJapiDatabaseConnection connectDatabase(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return getCtmResultsDb().getDatabase(cntrlr);
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbRunName(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbRunDescription(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	protected String [] getLatestRuns(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbChildRuns(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	protected int getLatestRunsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbChildRunsCount(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		ArrayList<String> runs = getCachedChildRuns();
		for (int i=0; i<runs.size(); i++)
			children.add(new CtmResultsDbRun(this, runs.get(i)));

		markChildrenCached(true);
	}

	protected CtmRunState getCachedRunState()
	{
		return getCtmResultsDb().getRunsModel().getCachedRunState(getName());
	}
	
	protected ArrayList<String> getCachedChildRuns()
	{
		return getCtmResultsDb().getRunsModel().getCachedChildRuns(getName());
	}
	
	public String getUniqueSettingsId() 
	{
		return getCtmResultsDb().getUniqueSettingsId() + "\\" + SCProjectsHelper.RUN_TLA + "\\" + getName();
	}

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
}
