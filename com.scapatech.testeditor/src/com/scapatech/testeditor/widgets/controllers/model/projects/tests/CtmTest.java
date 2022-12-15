package com.scapatech.testeditor.widgets.controllers.model.projects.tests;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCController;
import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.controllers.IRunOneUserOnce;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmTest extends CtmElement implements IDirtiable, IRunOneUserOnce
{
	//CtmStppdbRunsModel runsModel;
	int cachedRunsCount = -1;
	
	CtmComponentMapping dirtiableMapping;
	String engineHost = null;
	int enginePort = -1;
	int logLevel = -1;
	int waitTime = -1;
	int componentWaitTime = -1;
	String resultsDbId = null;
	
	boolean dirty = false;

	public CtmTest(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
		
		//runsModel = new CtmStppdbRunsModel(this);
		
		refreshPresentationName();
	}
	
	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("TEST");
	}

	public void refreshPresentationName() throws ScapaJapiException
	{
		presentationName = getLatestName(getScapaJapiController());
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
		this.waitTime = waitTime;
		markDirty();
	}

	public void setComponentWaitTime(int waitTime)
	{
		this.componentWaitTime = waitTime;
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
	
	public void setEngineHost(String engineHost)
	{
		this.engineHost = engineHost;
		markDirty();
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
		this.enginePort = enginePort;
		markDirty();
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
		this.logLevel = logLevel;
		markDirty();
	}

	public String getResultsDb()
	{
		try
		{
			if (resultsDbId == null)
				resultsDbId = getLatestResultsDb(getScapaJapiController());
		}
		catch (ScapaJapiException e)
		{
			resultsDbId = "";
		}
		
		return resultsDbId;
	}
	
	public void setResultsDb(String resultsDbId)
	{
		this.resultsDbId = resultsDbId;
		markDirty();
	}
	
	public String getTreeLabel()
	{
		return (isDirty() ? "*":"") + (getCtmControllers().getShowIds() ? (getName() + " - ") : "") +  super.getTreeLabel();
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_TEST);
	}
	
	public String getUniqueSettingsId() 
	{
		return getCtmProject().getUniqueSettingsId() + "\\" + SCProjectsHelper.TEST_TLA + "\\" + getName();
	}
	
	public CtmProject getCtmProject()
	{
		Object parent = getParent();
		return parent instanceof CtmProject ? (CtmProject)parent : (parent instanceof CtmProjectTestsFolder ? ((CtmProjectTestsFolder)getParent()).getCtmProject() : null);
	}
	
	public CtmProjectUserFolder getUserFolderRoot()
	{
		return ((CtmProjectUserFolder)getParent()).getUserFolderRoot();
	}

	public String getStppdbFilePath(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		CtmProject project = getCtmProject();
		
		String path = "";
		
		if (project != null)
			path = cntrlr.getWorkspace() + File.separator + SCController.PROJECTS_DIRECTORY + File.separator + project.getName() + File.separator + getName() + "." + SCController.TEST_STPPDB_FILE_EXTENSION;
		else
			path = cntrlr.getWorkspace() + File.separator + SCController.RESULTS_DIRECTORY + File.separator + getSpecialFolderRelativePath();
		
		return path;
	}

	/*
	protected int cacheChildrenCount() throws ScapaJapiException
	{
		super.cacheChildrenCount();
		return 0;
	}

	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		cachedRunsCount = 0;
		super.cacheChildren();
	}
	
	public CtmRunState getCachedRunState(String runGuid)
	{
		return runsModel.getCachedRunState(runGuid);
	}
	
	public ArrayList<String> getCachedChildRuns(String runGuid)
	{
		return runsModel.getCachedChildRuns(runGuid);
		//ArrayList<String> kids = runsModel.cachedRunChildren.get(runGuid);
		//return kids == null ? new ArrayList<String>() : kids;
	}
	
	public void markChildrenCached(boolean cached)
	{
		super.markChildrenCached(cached);
		
		if (!cached)
			cachedRunsCount = -1;
	}
	
	private final String [] getLatestSnapshots(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestSnapshots(getCtmProject().getName(), getName());
	}
	
	private final int getLatestSnapshotsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestSnapshotsCount(getCtmProject().getName(), getName());
	}

	public final int getLatestRunsCount(ScapaJapiController cntrlr)
	{
		try
		{
			return cntrlr.projectGetTestRunsCount(getCtmProject().getName(), getName());
		}
		catch (ScapaJapiException e)
		{
			return 0;
		}
	}
	
	public CtmRun getRun(String runId)
	{
		CtmRun run = null;
		
		for (int i=0; i<children.size() && run == null; i++)
		try
		{
			run = ((CtmSnapshot)children.get(i)).getRun(runId); 
		}
		catch (ClassCastException ignore){}
		
		return run;
	}
	*/

	public CtmComponentMapping getCtmComponentMapping() throws ScapaJapiException
	{
		if (dirtiableMapping == null)
			dirtiableMapping = new CtmTestMapping(this);
		else if (!isDirty())
			dirtiableMapping.validateAgainstLatest();
		
		return dirtiableMapping;
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestName(getCtmProject().getName(), getName());
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestDescription(getCtmProject().getName(), getName());
	}
	
	protected String getLatestEngineHost(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestEngineHost(getCtmProject().getName(), getName());
	}

	protected int getLatestEnginePort(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestEnginePort(getCtmProject().getName(), getName());
	}

	protected int getLatestLogLevel(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestLogLevel(getCtmProject().getName(), getName());
	}

	protected int getLatestWaitTime(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestWaitTime(getCtmProject().getName(), getName());
	}

	protected int getLatestComponentWaitTime(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestComponentWaitTime(getCtmProject().getName(), getName());
	}
	
	protected String getLatestResultsMode(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestResultsMode(getCtmProject().getName(), getName());
	}

	protected String getLatestResultsDb(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestResultsDb(getCtmProject().getName(), getName());
	}

	public void save() throws ScapaJapiException
	{
		boolean doit = false;
		try
		{
			getLatestName(getScapaJapiController());
			doit = true;
		}
		catch (ScapaJapiException e)
		{
			if (e.getType() == ScapaJapiException.ERRTYPE_USEAGE)
			{
				// Seems like the Test doesn't exist on the Controller. Another user may have deleted it. We'll recreate it.
				name = getScapaJapiController().projectCreateTest(getCtmProject().getName(), getPresentationName());
				doit = true;
			}
			else
				throw e;
		}
		
		if (doit)
		{
			if (dirtiableMapping != null)
				dirtiableMapping.save();
			
			getScapaJapiController().projectSetTestEngineHost(getCtmProject().getName(), getName(), engineHost);
			getScapaJapiController().projectSetTestEnginePort(getCtmProject().getName(), getName(), enginePort);
			getScapaJapiController().projectSetTestLogLevel(getCtmProject().getName(), getName(), logLevel);
			getScapaJapiController().projectSetTestWaitTime(getCtmProject().getName(), getName(), waitTime);
			getScapaJapiController().projectSetTestResultsDb(getCtmProject().getName(), getName(), resultsDbId);
						
			clearDirty();
		}
	}
	
	public void clearDirty()
	{
		dirty = false;
	}
	
	public void markDirty()
	{
		dirty = true;
	}

	public boolean isDirty()
	{
		return dirty;
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		boolean nameChanged = false;
		
		String latestName = getLatestName(cntrlr);
		
		if ((nameChanged = !getPresentationName().equals(latestName)))
			presentationName = latestName;
		
		handleScanChange(cntrlr, nameChanged, false, changedNodes, fullScan, pollee, null, autoSelect);
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());

		try
		{
			String desc = getDescription();
			
			info.append("\n\nDescription:  " + (desc.trim().length() > 0 ? desc : "None"));
			
			info.append("\n\nProject:  " +  getCtmProject().getPresentationName());
			
			info.append("\nProject Database:  " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getCtmProject().getControllerWorkspaceRelativePath() + "\\.prj");
			
			info.append("\nTest Id:  " + getName());
			
			info.append("\n\nDefinition:  A Test is a complete, editable, executable, test-definition. It is comprised of a tree of references to Components whose individual behaviours are combined to form a single, multi-layered, Test behaviour.");
		}
		catch (ScapaJapiException ignore){}
			
		return info.toString();
	}
}
