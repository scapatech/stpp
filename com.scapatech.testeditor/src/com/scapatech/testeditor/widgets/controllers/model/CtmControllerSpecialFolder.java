package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRunProject;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.testeditor.widgets.controllers.model.runtime.CtmRunningTest;
import com.scapatech.testeditor.widgets.controllers.model.tasks.CtmTask;

public class CtmControllerSpecialFolder extends CtmFolder
{
	public static final short PROJECTS = 0;
	public static final short TASKS = 1;
	public static final short RESULTS = 2;
	public static final short RUNTIME = 3;
	public static final short STANDARD_TEMPLATES = 4;
	public static final short CUSTOM_TEMPLATES = 5;
	public static final short OLD_PROJECTS = 6;
	
	
	static final String[] typeNames = new String[]{"Projects", "Tasks", "Results", "Runtime", "Standard Templates", "Custom Templates", "Legacy Projects"};
	static final String[] fileTypeNames = new String[]{"Project", "Task", "Result", "Runtime", "Standard Templates", "Custom Templates", "Legacy Projects"};
	static final String[] folderNames = new String[]{"projects", "tasks", "results", "runtime", "standard_templates", "custom_templates", "legacy_projects"};	
	
	public short type;
	
	public CtmControllerSpecialFolder(CtmController controller, short type)
	{
		super(controller, getFolderNameForType(type));
		this.type = type;
	}
	
	public CtmController getCtmController()
	{
		return (CtmController)getParent();
	}
	
	public short getType()
	{
		return type;
	}
	
	public String getTypeLabel()
	{
		return "Controller Folder";
	}
	
	public String getPresentationName()
	{
		return getNameForType(type);
	}
	
	public ScapaJapiController getScapaJapiController() throws ScapaJapiException
	{
		return ((CtmController)getParent()).getScapaJapiController();
	}
	
	public CtmControllerSpecialFolder getCTMRootFolder()
	{
		return this;
	}
	
	protected String getSpecialFolderRelativePath(String path)
	{
		return path;
	}
	
	public boolean isVisibleInMinimalTree()
	{
		return super.isVisibleInMinimalTree() && getCtmControllers().getSpecialFoldersCount() > 1;
	}
	
	public static final String getNameForType(short type)
	{
		try
		{
			return typeNames[type];
		}
		catch (Throwable unrecognisedType)
		{
			return "UnknownType:#" + type;
		}
	}
	
	public static final String getFolderNameForType(short type)
	{
		try
		{
			return folderNames[type];
		}
		catch (Throwable unrecognisedType)
		{
			return "UnknownType:#" + type;
		}
	}

	public static final String getFileTypeNameForType(short type)
	{
		try
		{
			return fileTypeNames[type];
		}
		catch (Throwable unrecognisedType)
		{
			return "UnknownType:#" + type;
		}
	}

	public static final short getTypeForName(String name)
	{
		for (short i=0; i<typeNames.length; i++)
			if (typeNames[i].equalsIgnoreCase(name))
				return i;
		
		return -1;
	}
	
	public String getDescription()
	{
		return "A special root folder of the Controller's Workspace where all " + getFileTypeNameForType(type) + " files are managed.";
	}

	public String getScapaJapiControllerFoldersList(ScapaJapiController cntrlr, String path) throws ScapaJapiException
	{
		switch (type)
		{
		case PROJECTS:
			return cntrlr.getProjectFolders(path);
		case OLD_PROJECTS:
			return cntrlr.getProjectFolders(path);
		case TASKS:
			return cntrlr.getTaskFolders(path);
		case RESULTS:
			return cntrlr.getResultsFolders(path);
		case RUNTIME:
			return cntrlr.getRunningTestFolders(path);
		default:
			return null;
		}
	}
	
	public String getScapaJapiControllerFilesList(ScapaJapiController cntrlr, String path) throws ScapaJapiException
	{
		switch (type)
		{
		case PROJECTS:
			return cntrlr.getProjectFiles(path);
		case OLD_PROJECTS:
			return cntrlr.getProjectFiles(path);
		case TASKS:
			return cntrlr.getTaskFiles(path);
		case RESULTS:
			return cntrlr.getResultsFiles(path);
		case RUNTIME:
			return cntrlr.getRunningTestFiles(path);
		default:
			return null;
		}
	}
	
	public String getScapaJapiControllerFileContent(ScapaJapiController cntrlr, String path) throws ScapaJapiException
	{
		switch (type)
		{
		case PROJECTS:
			return null;
		case OLD_PROJECTS:
			return null;
		case TASKS:
			return cntrlr.getTask(path);
		case RESULTS:
			return null;
		case RUNTIME:
			return null;
		default:
			return null;
		}
	}
	
	public CtmFolder createCtmFolder(CtmFolder parent, String path)
	{
		switch (type)
		{
		case PROJECTS:
			return getCtmControllers().getMode() == CtmControllers.RUN_MODE ? new CtmRunProject(parent, path) : new CtmProject(parent, path);
		case OLD_PROJECTS:
			return getCtmControllers().getMode() == CtmControllers.RUN_MODE ? new CtmRunProject(parent, path) : new CtmProject(parent, path);
		default:
			return new CtmFolder(parent, path);
		}
	}

	public CtmFile createCtmFile(CtmFolder parent, String path)
	{
		switch (type)
		{
		//case TESTS:
		//	return new CtmTestSuite(parent, path);
		case TASKS:
			return new CtmTask(parent, path);
		case RESULTS:
			return new CtmStppdb(parent, path);
		case RUNTIME:
			return new CtmRunningTest(parent, path);
		default:
			return new CtmFile(parent, path);
		}
	}
	
	public void getDirtyElements(ArrayList<CtmElement> dirtyElements, boolean firstOnly)
	{
		if (type == PROJECTS || type == TASKS)
			super.getDirtyElements(dirtyElements, firstOnly);
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());

		try
		{
			info.append("\n\nFolder:  " + getScapaJapiController().getWorkspace() + "\\" + folderNames[type]);
			info.append("\n\nDefinition:  " + getDescription());
		}
		catch (ScapaJapiException e)
		{
			
		}
			
		return info.toString();
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		super.scan(cntrlr, changedNodes, fullScan, pollee, type==PROJECTS ? runningTests : null, autoSelect);
	}
}
