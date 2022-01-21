package com.scapatech.testeditor.widgets.controllers.model.results;

import java.util.ArrayList;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRunState;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmStppdbRun extends CtmRun
{
	public CtmStppdbRun(IUITreeElement parent, CtmRunState runState) throws ScapaJapiException
	{
		super(parent, runState.runGuid);
		this.runState = runState;
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		// Do nothing - A legacy Run shouldn't ever have child runs.
	}
	
	/*
	public String getQSnapshot() throws ScapaJapiException
	{
		return getCtmController().getScapaJapiController().getWorkspace() + "\\" + getCtmStppdb().getControllerWorkspaceRelativePath();
	}
	*/
	
	public ScapaJapiDatabaseConnection connectDatabase(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return db == null && cntrlr != null ? (db = cntrlr.stppdbFileDatabaseConnect(getCtmController().getScapaJapiController().getWorkspace() + "\\" + getCtmStppdb().getControllerWorkspaceRelativePath())) : db;
	}

	public CtmStppdb getCtmStppdb()
	{
		return (CtmStppdb)getParent();
	}
	
	protected CtmRunState getCachedRunState()
	{
		return getCtmStppdb().getCachedRunState(getName());
	}
	
	protected ArrayList<String> getCachedChildRuns()
	{
		return getCtmStppdb().getCachedChildRuns(getName());
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return name;
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return "";
	}
	
	protected String [] getLatestRuns(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return new String[0];
	}
	
	protected int getLatestRunsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return 0;
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer("Name:  " + getPresentationName());

		String desc = getDescription();
		
		info.append("\n\nDescription:  " + (desc.trim().length() > 0 ? desc : "None"));
		try
		{
			info.append("\nSTPPDB File:  " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getCtmStppdb().getControllerWorkspaceRelativePath());
		}
		catch (ScapaJapiException ignore){}
		info.append("\nRunGuid:  " + getRunId());
		
		info.append("\n\nDefinition:  " + RUN_DESC);
			
		return info.toString();
	}
}
