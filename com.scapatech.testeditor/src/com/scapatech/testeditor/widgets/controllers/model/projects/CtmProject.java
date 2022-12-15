package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;
import java.util.Hashtable;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCController;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;

public class CtmProject extends CtmFolder
{
	public CtmProjectTestsRootFolder testsFolder;
	public CtmProjectTasksRootFolder tasksFolder;
	public CtmProjectResultsRootFolder resultsFolder;
	
	boolean templates;
	
	Hashtable<String,String> legacySnapshot2Test = null;
	
	boolean containsRunningTests = false;
	
	public CtmProject(CtmFolder parent, String name)
	{
		super(parent, name);
		
		templates = name.equals(SCController.STANDARD_TEMPLATES_PROJECT_ID) || name.equals(SCController.CUSTOM_TEMPLATES_PROJECT_ID);
		
		int mode = getCtmControllers().getMode();
		
		if (mode == CtmControllers.CLASSIC_MODE || mode == CtmControllers.EDIT_MODE)
		{
			if (!templates)
				children.add(testsFolder = new CtmProjectTestsRootFolder(this));

			children.add(tasksFolder = new CtmProjectTasksRootFolder(this));
			
			if (!templates)
				children.add(resultsFolder = new CtmProjectResultsRootFolder(this));
		}
	}
	
	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("PROJECT");
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(containsRunningTests ? TestEditorImageManager.IMG_PROJECT_RUNNING : TestEditorImageManager.IMG_PROJECT);
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		markChildrenCached(true);
	}
	
	public CtmTest getTest(String name)
	{
		return null; //testsFolder.getTest(name);
	}

	public CtmProjectTasksRootFolder getTasksFolder()
	{
		return tasksFolder;
	}

	public CtmProjectResultsRootFolder getResultsFolder()
	{
		return resultsFolder;
	}

	public CtmProjectTestsRootFolder getTestsFolder()
	{
		return testsFolder;
	}

	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		if (runningTests != null)
			runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_PROJECT, name);
			
		boolean changed = runningTests != null ? !containsRunningTests : containsRunningTests;
		
		containsRunningTests = runningTests != null;

		handleScanChange(cntrlr, changed, false, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}
	
	public void configureTestController(ScapaJapiTestController testController, boolean readOnly) throws ScapaJapiException
	{
		testController.configureFromSTPPDB(getCTMRootFolder().getName() + "\\" + getSpecialFolderRelativePath(), readOnly);
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());
		
		try
		{
			info.append("\n\nProject Folder:  " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getControllerWorkspaceRelativePath());
			
			info.append("\n\nProject Database:  " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getControllerWorkspaceRelativePath() + "\\.prj");
			
			info.append("\n\nDefinition:  A Project is a logical container for a collection of inter-related artefacts (Tests, Components, and Results Databases) which collectively provide a complete testing and automation framework/toolset.");
		}
		catch (ScapaJapiException ignore){}
		
		return info.toString();
	}
	
	public ArrayList<String> mergeFolders(ArrayList<String> folderNames, ArrayList<String> folderDescs) throws ScapaJapiException
	{
		ScapaJapiController cntrlr = getScapaJapiController();
		String projectName = getName();
		
		ArrayList<String> newFolderPath = new ArrayList<String>();
		
		String folderId = null;
		String folderDescription = null;

		for (int i=0; i<folderNames.size(); i++)
		{
			String [] childFolderIds = cntrlr.projectGetComponentsFolders(projectName, folderId);
			boolean found = false;
			
			for (int j=0; j<childFolderIds.length && !found; j++)
				if ((found = folderNames.get(i).equals(cntrlr.projectGetComponentsFolderName(projectName, childFolderIds[j]))))
					folderId = childFolderIds[j];

			if (!found)
				folderId = cntrlr.projectCreateComponentsFolder(projectName, folderId, folderNames.get(i));
			
			newFolderPath.add(folderId);
			
			folderDescription = cntrlr.projectGetComponentsFolderDescription(projectName, folderId);
			
			if (folderDescription == null || folderDescription.equals(""))
				cntrlr.projectSetComponentsFolderDescription(projectName, folderId, folderDescs.get(i));
		}
		
		return newFolderPath;
	}	
}
