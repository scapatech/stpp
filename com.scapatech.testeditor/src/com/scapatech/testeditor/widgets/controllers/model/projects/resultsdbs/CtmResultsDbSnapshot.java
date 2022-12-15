package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.IRunOneUserOnce;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmStppdbRunsModel;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmResultsDbSnapshot extends CtmElement implements IRunOneUserOnce
{
	public static String DEFINITION = "A Snapshot of a complete test-definition. A Snapshot is essentially a non-editable (but replayable) test-definition.";
	
	CtmResultsDbSnapshotMapping mapping;
	
	CtmStppdbRunsModel runsModel;
	int cachedRunsCount = -1;
	
	int waitTime = -1;
	int componentWaitTime = -1;
	String engineHost = null;
	int enginePort = -1;
	int logLevel = -1;
	
	boolean containsRunningTests = false;
	
	public CtmResultsDbSnapshot(IUITreeElement parent, String name) throws ScapaJapiException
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
		return getCtmResultsDb().getCtmProject();
	}
	
	public CtmResultsDb getCtmResultsDb()
	{
		return (CtmResultsDb)getParent();
	}
	
	public ScapaJapiDatabaseConnection getDatabase(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return getCtmResultsDb().getDatabase(cntrlr);
	}
	
	public CtmStppdbRunsModel getRunsModel()
	{
		return runsModel;
	}
	
	public String getTreeLabel()
	{
		return (getCtmControllers().getShowIds() ? (getName() + " - ") : "") + super.getTreeLabel();
	}
	
	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("SNAPSHOT");
	}

	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(containsRunningTests ? TestEditorImageManager.IMG_SNAPSHOT_RUNNING : TestEditorImageManager.IMG_SNAPSHOT);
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
			
			info.append("\n\nFile:  " + getCtmResultsDb().getDbFilePath(getScapaJapiController()));
			
			info.append("\n\nDefinition: " + DEFINITION);
		}
		catch (ScapaJapiException e)
		{
			TestEditorPlugin.logError(getClass().getSimpleName() + ".getInformation()", "Unexpected " + e.getClass().getSimpleName() + " while gathering " + getTypeLabel() + " information..", e);
		}
			
		return info.toString();
	}

	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotName(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotDescription(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	protected int getLatestWaitTime(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotWaitTime(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}

	protected int getLatestComponentWaitTime(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbBehaviourWaitTime(getCtmProject().getName(), getCtmResultsDb().getName(), getCtmBehaviourMapping().getMappedBehaviourId());
	}

	protected String getLatestEngineHost(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotEngineHost(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}

	protected int getLatestEnginePort(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotEnginePort(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}

	protected int getLatestLogLevel(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotLogLevel(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	private final String [] getLatestRuns(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotRuns(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}
	
	private final int getLatestRunsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsDbSnapshotRunsCount(getCtmProject().getName(), getCtmResultsDb().getName(), getName());
	}

	public CtmResultsDbBehaviourMapping getCtmBehaviourMapping() throws ScapaJapiException
	{
		return mapping == null ? mapping = new CtmResultsDbSnapshotMapping(this) : mapping;
	}
	
	public String getResultsDb()
	{
		return getCtmResultsDb().getName();
	}
	
	public void setResultsDb(String resultsDbId)
	{
		// do nothing
	}
	
	protected int cacheChildrenCount() throws ScapaJapiException
	{
		return cachedRunsCount = getLatestRunsCount(getScapaJapiController());
	}

	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		runsModel.cacheRunStates(getClass().getSimpleName() + "('" + getName() + "').cacheChildren()", getScapaJapiController());
		
		ArrayList<String> runs = runsModel.getCachedChildRuns("");

		for (int i=0; i<runs.size(); i++)
			children.add(new CtmResultsDbSnapshotRootRun(this, runs.get(i)));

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
			runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_SNAPSHOT, getName());
		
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
	
		}
		
		handleScanChange(cntrlr, changed, childrenChanged, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}

	
	// IRunOneUserOnce - START	//////////////////////////////////////////////////////////////////

	public int getWaitTime()
	{
		try
		{
			if (waitTime == -1)
				waitTime = getLatestWaitTime(getScapaJapiController());
		}
		catch (ScapaJapiException e){}

		return waitTime;

	}

	public int getComponentWaitTime()
	{
		try
		{
			if (componentWaitTime == -1)
				componentWaitTime = getLatestComponentWaitTime(getScapaJapiController());
		}
		catch (ScapaJapiException e){}

		return componentWaitTime;

	}

	public void setWaitTime(int waitTime)
	{
		// Do nothing - operation not allowed
	}

	public void setComponentWaitTime(int waitTime)
	{
		// Do nothing - operation not allowed
	}

	public String getEngineHost()
	{
		try
		{
			if (engineHost == null)
				engineHost = getLatestEngineHost(getScapaJapiController());
		}
		catch (ScapaJapiException e){}
		
		return engineHost;
	}
	
	public void setEngineHost(String engineHost){}
	{
		// Do nothing - operation not allowed
		
		//this.engineHost = engineHost;
		//markDirty();
	}
	
	public int getEnginePort()
	{
		try
		{
			if (enginePort == -1)
				enginePort = getLatestEnginePort(getScapaJapiController());
		}
		catch (ScapaJapiException e){}

		return enginePort;
	}
	
	public void setEnginePort(int enginePort)
	{
		// Do nothing - operation not allowed
		
		//this.enginePort = enginePort;
		//markDirty();
	}
	
	public int getLogLevel()
	{
		try
		{
			if (logLevel == -1)
				logLevel = getLatestLogLevel(getScapaJapiController());
		}
		catch (ScapaJapiException e){}

		return logLevel;
	}
	
	public void setLogLevel(int logLevel)
	{
		// Do nothing - operation not allowed
		
		//this.logLevel = logLevel;
		//markDirty();
	}

	public String getResultsMode()
	{
		return "SNP";
	}
	
	public void setResultsMode(String mode){}
	{
		// Do nothing - operation not allowed
		
		//this.engineHost = engineHost;
		//markDirty();
	}
	
	// IRunOneUserOnce - FINISH	//////////////////////////////////////////////////////////////////
}
