package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCController;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmStppdbRunsModel;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmResultsDb extends CtmElement
{
	public static String DEFINITION = "A ResultsDatabase contains results data for multiple test-executions (Runs), as well as (replayable) snapshots of the test-definitions that generated those Runs.";
	
	ScapaJapiDatabaseConnection resultsDatabase;
	
	CtmStppdbRunsModel runsModel;
	int cachedRunsCount = -1;
	
	boolean containsRunningTests = false;
	
	public CtmResultsDb(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
		
		runsModel = new CtmStppdbRunsModel(this);
		
		refreshPresentationName();
	}
	
	public void refreshPresentationName() throws ScapaJapiException
	{
		presentationName = getLatestName(getScapaJapiController());
	}
	
	public CtmProject getCtmProject()
	{
		return ((CtmProjectResultsFolder)getParent()).getCtmProject();
	}
	
	public CtmProjectUserFolder getUserFolderRoot()
	{
		return ((CtmProjectUserFolder)getParent()).getUserFolderRoot();
	}
	
	public String getDbFilePath(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		String name = getName();
		if (name.indexOf(".") < 0)
			name = name + "." + SCController.RESULTSDB_FILE_EXTENSION;
		
		return cntrlr.getWorkspace() + File.separator + getCtmProject().getControllerWorkspaceRelativePath() + File.separator + name;
	}

	public ScapaJapiDatabaseConnection getDatabase(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		if (resultsDatabase == null)
			resultsDatabase = cntrlr.stppdbFileDatabaseConnect(getDbFilePath(cntrlr));
		
		return resultsDatabase;
	}
	
	public CtmStppdbRunsModel getRunsModel()
	{
		return runsModel;
	}

	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("RESULTS_DATABASE");
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(containsRunningTests ? TestEditorImageManager.IMG_RESULTSDB_RUNNING : TestEditorImageManager.IMG_RESULTSDB);
	}
	
	public String getTreeLabel()
	{
		return (getCtmControllers().getShowIds() ? (getName() + " - ") : "") + super.getTreeLabel();
	}

	public String getDescription()
	{
		try
		{
			return getLatestDescription(getScapaJapiController());
		}
		catch (ScapaJapiException e)
		{
			return super.getDescription();
		}
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());

		try
		{
			String desc = getDescription();
			
			info.append("\n\nDescription:  " + (desc.trim().length() > 0 ? desc : "None"));
			
			info.append("\n\nProject:  " +  getCtmProject().getPresentationName());
			
			info.append("\n\nId:  " + getName());
			
			info.append("\n\nFile:  " + getDbFilePath(getScapaJapiController()));
			
			info.append("\n\nDefinition: " + DEFINITION);
		}
		catch (ScapaJapiException e)
		{
			TestEditorPlugin.logError(getClass().getSimpleName() + ".getInformation()", "Unexpected " + e.getClass().getSimpleName() + " while gathering ResultsDatabase information..", e);
		}
			
		return info.toString();
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbName(getCtmProject().getName(), getName());
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbDescription(getCtmProject().getName(), getName());
	}

	private final String [] getLatestRuns(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotRuns(getCtmProject().getName(), getName(), "");
	}
	
	private final int getLatestRunsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotRunsCount(getCtmProject().getName(), getName(), "");
	}

	private final String [] getLatestSnapshots(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshots(getCtmProject().getName(), getName());
	}
	
	private final int getLatestSnapshotsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotsCount(getCtmProject().getName(), getName());
	}

	protected int cacheChildrenCount() throws ScapaJapiException
	{
		ScapaJapiController cntrlr = getScapaJapiController();
		
		return (cachedRunsCount = getLatestRunsCount(cntrlr)) + getLatestSnapshotsCount(cntrlr);
	}

	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		cachedRunsCount = 0;
		
		if (getCtmControllers().getMode() != CtmControllers.EDIT_MODE)
		{
			runsModel.cacheRunStates(getClass().getSimpleName() + "('" + getName() + "').cacheChildren()", getScapaJapiController());
			
			ArrayList<String> runs = runsModel.getCachedChildRuns("");
			
			for (int i=0; i<runs.size(); i++)
			{
				children.add(new CtmResultsDbRootRun(this, runs.get(i)));
				cachedRunsCount++;
			}
				
			String [] snapshots = getLatestSnapshots(getScapaJapiController());
			for (int i=0; i<snapshots.length; i++)
				children.add(new CtmResultsDbSnapshot(this, snapshots[i]));
		}

		markChildrenCached(true);
	}

	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		String methodDesc = getClass().getSimpleName() + "('" + getName() + "').scan(" + (fullScan ? "FULL" : "PARTIAL") + ")";
		
		boolean changed = false;
		boolean childrenChanged = false;
		
		String latestName = getLatestName(cntrlr);
		
		if ((changed = !getPresentationName().equals(latestName)))
			presentationName = latestName;
		
		if (runningTests != null)
			runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_RESULTS_DATABASE, getName());
		
		if (!changed)
			changed = runningTests != null ? !containsRunningTests : containsRunningTests;
		
		containsRunningTests = runningTests != null;
		
		runsModel.cacheRunStates(methodDesc, cntrlr);	// Here's where we fully refresh the main data cache underpinning our main Runs tree model.
		
		if (!(childrenChanged = cachedRunsCount < 0))
		{
			// Then we can compare the new cache with the current tree items (to see if anything has changed) 
			ArrayList<String> runs = runsModel.getCachedChildRuns("");
			
			if (!(childrenChanged = (runs.size() != cachedRunsCount)))
				if (shouldScanChildren(pollee))
					for (int i=0; i<cachedRunsCount && !childrenChanged; i++)
					{
						if (!(childrenChanged = i >= children.size()))
						{
							IUITreeElement child = children.get(i); 
			
							if (!(childrenChanged = !(child instanceof CtmRun)))
								if (!(childrenChanged = i >= runs.size()))
									childrenChanged = !((CtmElement)child).getName().equals(runs.get(i));
						}
					}
	
			if (!childrenChanged)
			{
				int snapshotsCount = childrenCountCache - cachedRunsCount;
		
				if (!(childrenChanged = getLatestSnapshotsCount(cntrlr) != snapshotsCount))
					if (shouldScanChildren(pollee))
					{
						String [] snapshots = getLatestSnapshots(cntrlr);
					
						if (!(childrenChanged = snapshots.length != snapshotsCount))
							for (int i=cachedRunsCount; i<children.size() && !childrenChanged; i++)
							{
								IUITreeElement child = children.get(i); 
				
								if (!(childrenChanged = !(child instanceof CtmResultsDbSnapshot)))
									if (!(childrenChanged = (i - cachedRunsCount) >= snapshots.length))
										childrenChanged = !((CtmElement)child).getName().equals(snapshots[i - cachedRunsCount]);
							}
					}
			}
		}
		
		handleScanChange(cntrlr, changed, childrenChanged, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}
}
