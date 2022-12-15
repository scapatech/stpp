package com.scapatech.testeditor.widgets.controllers.model.results;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCController;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRunState;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmStppdbRunsModel;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;

public class CtmStppdb extends CtmFile
{
	CtmStppdbRun run;

	// For a CtmStppdb the runsModel should only ever contain a single run, and therefore we only ever have single CtmRunState.
	CtmStppdbRunsModel runsModel;
	CtmRunState runState;
	
	public CtmStppdb(CtmFolder parent, String name)
	{
		super(parent, name);
		
		runsModel = new CtmStppdbRunsModel(this);
		
		try
		{
			cache();
		}
		catch (ScapaJapiException ignore)
		{
			ignore.printStackTrace();
		}
	}
	
	private void cache() throws ScapaJapiException
	{
		runsModel.cacheRunStates(getClass().getSimpleName() + ".cache()", getScapaJapiController());
		runState = runsModel.getCachedRunState();
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		if (run != null && isRunning())
		{
			cache();
			
			run.scan(cntrlr, changedNodes, fullScan, pollee, null, autoSelect);
			
			handleScanChange(cntrlr, changedNodes.contains(run), false, changedNodes, false, pollee, null, autoSelect);
		}
	}
	
	boolean isRunning()
	{
		if (run != null)
			return run.isAbortable();
		else
			return runState != null && !(runState.times[CtmRunState.FIN_FINISH_TIME] != 0L || runState.times[CtmRunState.ABORT_TIME] != 0L || runState.testControllerPort == 0L);
	}
	
	public CtmRunState getCachedRunState(String runGuid)
	{
		return runsModel.getCachedRunState(runGuid);
	}
	
	public ArrayList<String> getCachedChildRuns(String runGuid)
	{
		ArrayList<String> kids = runsModel.getCachedChildRuns(runGuid);
		return kids == null ? new ArrayList<String>() : kids;
	}

	public CtmRun getCtmRun() throws ScapaJapiException
	{
		if (run == null)
		{
			if (runState == null)
				cache();
			
			if (runState != null)
				run = new CtmStppdbRun(this, runState);
		}
		
		return run;
	}
	
	public String getTreeLabel()
	{
		String [] components;
		
		if ((components = getFileBaseName().split("_")).length == 2)
		{
			try
			{
				return components[0] + " - " + CtmRun.formatTime(Long.parseLong(components[1]));
			}
			catch(NumberFormatException ignore){}
		}
		
		return super.getTreeLabel();
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(isRunning() ? TestEditorImageManager.IMG_STPPDB_LIVE : TestEditorImageManager.IMG_STPPDB);
	}
	
	public String getStppdbFilePath(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.getWorkspace() + File.separator + SCController.RESULTS_DIRECTORY + File.separator + getSpecialFolderRelativePath();
	}
	
	/*
	public StppdbResultSet quickQuery(ScapaJapiController cntrlr, String sql) throws ScapaJapiException
	{
		String stppdbFilePath = getStppdbFilePath(cntrlr);//cntrlr.getWorkspace() + File.separator + SCController.RESULTS_DIRECTORY + File.separator + getSpecialFolderRelativePath();
		
		ScapaJapiControllerSnapshotQuery query = cntrlr.createSnapshotQuery("", stppdbFilePath, sql);
		StppdbResultSet rs = new StppdbResultSet(query.getSerialisedResultSet());
		query.destroy();
		
		return rs;
	}
	*/
	
	public CtmElement getDynamicActionsElement()
	{
		try
		{
			return getCtmRun().getDynamicActionsElement();
		}
		catch (ScapaJapiException e)
		{
			return null;
		}
	}
}
