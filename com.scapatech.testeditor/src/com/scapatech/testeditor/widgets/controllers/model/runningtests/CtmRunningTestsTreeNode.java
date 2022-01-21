package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import java.util.ArrayList;

import org.eclipse.jface.viewers.TreePath;

import com.scapatech.controller.SCController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.ui.iui.element.UITreeElementAdapter;
import com.scapatech.utils.Utilities;

public 	class CtmRunningTestsTreeNode extends UITreeElementAdapter
{
	public static final short TYPE_ROOT = 0;
	public static final short TYPE_WORKSPACE = 1;
	public static final short TYPE_FOLDER = 2;
	public static final short TYPE_PROJECT = 3;
	public static final short TYPE_PROJECT_FOLDER = 4;
	public static final short TYPE_RESULTS_DATABASE = 5;
	public static final short TYPE_SNAPSHOT = 6;
	public static final short TYPE_RUN = 7;
	
	short type = TYPE_ROOT;
	String name;
	
	public CtmRunningTestsTreeNode(CtmRunningTestsTreeNode parent, short type, String id)
	{
		super(parent);
		this.type = type;
		this.name = id;
	}
	
	public String getName()
	{
		return name;
	}
	
	public short getType()
	{
		return type;
	}
	
	public void addTestController(CtmTestController testController) throws ScapaJapiException
	{
		if (testController != null && testController.isConnected())
		{
			String path = testController.getResultsDatabasePath();
			String runGuid = testController.getRunGuid();
			
			char [] pathChars = path.toCharArray();
			int fileNameIndex = -1;
			int projectNameIndex = -1;
	
			for (int i=pathChars.length - 1; i>=0 && projectNameIndex == -1; i--)
			{
				if (pathChars[i] == '\\' || pathChars[i] == '/')
				{
					if (fileNameIndex == -1)
						fileNameIndex = i + 1;
					else if (projectNameIndex == -1)
						projectNameIndex = i + 1;
				}
			}
			
			if (projectNameIndex > 0)
			{
				String fileName = path.substring(fileNameIndex);
				String projectName = path.substring(projectNameIndex, fileNameIndex - 1);
				
				String workspaceProjects = path.substring(0, projectNameIndex - 1);
				
				if (workspaceProjects.endsWith("\\" + SCController.PROJECTS_DIRECTORY) || workspaceProjects.endsWith("/" + SCController.PROJECTS_DIRECTORY))
				{
					String workspace = workspaceProjects.substring(0, workspaceProjects.length() - (SCController.PROJECTS_DIRECTORY.length() + 1));
					
					// Workspace
					CtmRunningTestsTreeNode workspaceNode = getChild(TYPE_WORKSPACE, workspace);
					if (workspaceNode == null)
						addChild(workspaceNode = new CtmRunningTestsTreeNode(this, TYPE_WORKSPACE, workspace));
					
					// ProjectsFolder
					CtmRunningTestsTreeNode projectsFolderNode = workspaceNode.getChild(TYPE_FOLDER, "projects");
					if (projectsFolderNode == null)
						workspaceNode.addChild(projectsFolderNode = new CtmRunningTestsTreeNode(workspaceNode, TYPE_FOLDER, "projects"));
					
					// Project
					CtmRunningTestsTreeNode projectNode = projectsFolderNode.getChild(projectName);
					if (projectNode == null)
						projectsFolderNode.addChild(projectNode = new CtmRunningTestsTreeNode(projectsFolderNode, TYPE_PROJECT, projectName));
					
					// Results
					CtmRunningTestsTreeNode resultsNode = projectNode.getChild("Results");
					if (resultsNode == null)
						projectNode.addChild(resultsNode = new CtmRunningTestsTreeNode(projectNode, TYPE_PROJECT_FOLDER, "Results"));
					
					CtmRunningTestsTreeNode parent = resultsNode;

					// Results Folders
					String folderId = testController.controller.getScapaJapiController().projectGetResultsDbFolder(projectName, fileName);
					if (!Utilities.isBlank(folderId))
					{
						ArrayList<String> folderIds = new ArrayList<String>();
						
						folderIds.add(folderId);
						
						while (!Utilities.isBlank(folderId = testController.controller.getScapaJapiController().projectGetResultsFolderFolder(projectName, folderId)))
							folderIds.add(0, folderId);
						
						for (int i=0; i<folderIds.size(); i++)
						{
							folderId = folderIds.get(i);
							
							CtmRunningTestsTreeNode folderNode = parent.getChild(TYPE_PROJECT_FOLDER, folderId);
							if (folderNode == null)
								parent.addChild(folderNode = new CtmRunningTestsTreeNode(parent, TYPE_PROJECT_FOLDER, folderId));
							
							parent = folderNode;
						}
					}
					
					// Results Database
					CtmRunningTestsTreeNode resultsDatabaseNode = parent.getChild(fileName);
					if (resultsDatabaseNode == null)
						parent.addChild(resultsDatabaseNode = new CtmRunningTestsTreeNode(parent, TYPE_RESULTS_DATABASE, fileName));
					
					parent = resultsDatabaseNode;
					
					// Parent-Runs
					String parentRunId = testController.controller.getScapaJapiController().projectGetResultsDbRunParentRun(projectName, fileName, runGuid);
					
					if (!Utilities.isBlank(parentRunId))
					{
						ArrayList<String> runIds = new ArrayList<String>();
						
						runIds.add(parentRunId);
						
						while (!Utilities.isBlank(parentRunId = testController.controller.getScapaJapiController().projectGetResultsDbRunParentRun(projectName, fileName, parentRunId)))
							runIds.add(0, parentRunId);
						
						// Snapshot
						String snapshotId = testController.controller.getScapaJapiController().projectGetResultsDbRunSnapshot(projectName, fileName, runIds.get(0));
						if (!Utilities.isBlank(snapshotId))
						{
							CtmRunningTestsTreeNode snapshotNode = parent.getChild(snapshotId);
							
							if (snapshotNode == null)
								parent.addChild(snapshotNode = new CtmRunningTestsTreeNode(parent, TYPE_SNAPSHOT, snapshotId));
							
							parent = snapshotNode;
						}

						for (int i=0; i<runIds.size(); i++)
						{
							parentRunId = runIds.get(i);
							
							CtmRunningTestsTreeNode runNode = parent.getChild(TYPE_RUN, parentRunId);
							if (runNode == null)
								parent.addChild(runNode = new CtmRunningTestsTreeNode(parent, TYPE_RUN, parentRunId));
							
							parent = runNode;
						}
					}

					// Run
					/*
					 * We don't add the Run itself - only its ancestors need to be marked as 'containing running tests'.
					 * 
					CtmRunningTestsTreeNode runNode = parent.getChild(runGuid);
					if (runNode == null)
						parent.addChild(runNode = new CtmRunningTestsTreeNode(parent, TYPE_RUN, runGuid));
					*/
					
				}
			}
		}
	}
	
	CtmRunningTestsTreeNode getChild(String name)
	{
		for (int i=0; i<children.size(); i++)
			if (children.get(i).getName().equals(name))
				return (CtmRunningTestsTreeNode)children.get(i);
		
		return null;
	}
	
	public CtmRunningTestsTreeNode getChild(short type, String name)
	{
		for (int i=0; i<children.size(); i++)
			if (((CtmRunningTestsTreeNode)children.get(i)).getType() == type)
				if (children.get(i).getName().equals(name))
					return (CtmRunningTestsTreeNode)children.get(i);
		
		return null;
	}
 
	private void addChild(CtmRunningTestsTreeNode child)
	{
		children.add(child);
	}
	
	public void print()
	{
		if (children.size() > 0)
		{
			StringBuffer buffer = new StringBuffer();
			printTree(buffer,0);
			System.out.println(buffer.toString());
			System.out.println();
		}
	}
	
	private void printTree(StringBuffer buffer, int indent)
	{
		for (int i=0; i<indent; i++)
			buffer.append("----");
		buffer.append(getName());
		buffer.append("\n");
		
		for (int i=0; i<children.size(); i++)
			((CtmRunningTestsTreeNode)children.get(i)).printTree(buffer, indent+1);
	}
	
	public CtmRunningTestsTreeNode match(TreePath treePath, int index) throws ScapaJapiException
	{
		CtmRunningTestsTreeNode node = null;
		CtmElement element = (CtmElement)treePath.getSegment(index);
		
		String id = element.getName();
		
		if (element instanceof CtmController)
			id = ((CtmController)element).getWorkspace();
		
		node = getChild(id);
		
		if (node != null && ++index < treePath.getSegmentCount())
			node = node.match(treePath, index);
		
		return node;
	}
}
