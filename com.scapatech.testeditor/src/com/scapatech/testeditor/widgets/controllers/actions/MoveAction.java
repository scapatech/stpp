package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;
import java.util.Iterator;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.IStructuredSelection;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.SelectionDialog;
import com.scapatech.testeditor.widgets.controllers.SelectionTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.logger.LogStack;

public class MoveAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		CtmElement selected = getSingleSelected(controllersTree);
		CtmElement visibleRoot = controllersTree.getVisibleRoot();
		
		if (selected != null && visibleRoot != null && selected == visibleRoot)
			return false;
		else
			return super.enabled(controllersTree);
	}

	public boolean applies(CtmElement element)
	{
		return 		element instanceof CtmResultsDb
				||	(element instanceof CtmProjectTask && !((CtmProjectTask)element).isDirty())
				||	(element instanceof CtmTest && !((CtmTest)element).isDirty())
				||	(element instanceof CtmProjectTestsFolder && !(element instanceof CtmProjectTestsRootFolder) && !((CtmProjectTestsFolder)element).isDirty())
				||	(element instanceof CtmProjectTasksFolder && !(element instanceof CtmProjectTasksRootFolder) && !((CtmProjectTasksFolder)element).isDirty())
				||	(element instanceof CtmProjectResultsFolder && !(element instanceof CtmProjectResultsRootFolder) && !((CtmProjectResultsFolder)element).isDirty());
	}
	
	public boolean supportsMultiple()
	{
		return true;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		String errMsg = null;
		CtmProject theProject = null, project = null;
		CtmProjectUserFolder theUserFolderRoot = null, userFolderRoot = null;
		CtmElement element = null;

		IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();
		
		if (!selection.isEmpty())
		{
			Iterator<?> selectionIterator = selection.iterator();
			
			while (selectionIterator.hasNext() && errMsg == null)
			{
				element = (CtmElement)selectionIterator.next();
				
				if (element instanceof CtmProjectTask)
				{
					project = ((CtmProjectTask)element).getCtmProject();
					userFolderRoot = ((CtmProjectTask)element).getUserFolderRoot();
				}
				else if (element instanceof CtmResultsDb)
				{
					project = ((CtmResultsDb)element).getCtmProject();
					userFolderRoot = ((CtmResultsDb)element).getUserFolderRoot();
				}
				else if (element instanceof CtmTest)
				{
					project = ((CtmTest)element).getCtmProject();
					userFolderRoot = ((CtmTest)element).getUserFolderRoot();
				}
				else if (element instanceof CtmProjectUserFolder)
				{
					project = ((CtmProjectUserFolder)element).getCtmProject();
					userFolderRoot = ((CtmProjectUserFolder)element).getUserFolderRoot();
				}
				else
					project = null;
				
				if (project != null && userFolderRoot != null)
				{
					if (theProject == null)
					{
						theProject = project;
						theUserFolderRoot = userFolderRoot;
					}
					else if (project != theProject)
						errMsg = "Selection contains items from more that one Project.";
					else if (userFolderRoot != theUserFolderRoot)
						errMsg = "Selection contains items from more than one Folder type.";
				}
				else
					errMsg = "Selection contains non-moveable items.";
			}
			
			if (errMsg == null) // Selection is valid
			{
				short type = SelectionTree.TYPE_TESTS;
				if (element instanceof CtmProjectTask || element instanceof CtmProjectTasksFolder)
					type = SelectionTree.TYPE_TASKS;
				else if (element instanceof CtmResultsDb || element instanceof CtmProjectResultsFolder)
					type = SelectionTree.TYPE_RESULTS;
	
				SelectionDialog dialog = new SelectionDialog(controllersTree.getShell(), theProject, type, SelectionTree.MODE_FOLDER_ONLY, true);
					
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					String folderPath = dialog.getSelectedFolderPath();
					
					if (folderPath != null && folderPath.length() > 0)
					{
						String elementId = null;
						
						selectionIterator = selection.iterator();
						while (selectionIterator.hasNext() && errMsg == null)
						{
							element = (CtmElement)selectionIterator.next();
							elementId = element instanceof CtmProjectUserFolder ? ((CtmProjectUserFolder)element).getDatabaseId(): element.getName();
							
							if (folderPath.indexOf(elementId) > 0)
								errMsg = "A Folder cannot be moved to within itself.";
						}
						
						if (errMsg == null)
						{
							ScapaJapiController cntrlr = project.getScapaJapiController();
							
							int lastSepIndex = folderPath.lastIndexOf(ControllersTree.ITEM_LEVEL_SEPARATOR);
							
							String folderId = lastSepIndex >=0 ? folderPath.substring(lastSepIndex + ControllersTree.ITEM_LEVEL_SEPARATOR.length()) : "";
							
							ArrayList<String> selectedIds = new ArrayList<String>();	// A list of paths, all relative to the Project.
							
							selectionIterator = selection.iterator();
							while (selectionIterator.hasNext())
							{
								element = (CtmElement)selectionIterator.next();
								elementId = element instanceof CtmProjectUserFolder ? ((CtmProjectUserFolder)element).getDatabaseId(): element.getName();
								
								if (element instanceof CtmProjectTask)
									cntrlr.projectSetComponentFolder(project.getName(), element.getName(), folderId);			// Move a Component
								else if (element instanceof CtmProjectTasksFolder && !element.getName().equals(folderId))
									cntrlr.projectSetComponentsFolderFolder(project.getName(), element.getName(), folderId);	// Move a Components Folder
								else if (element instanceof CtmResultsDb)
									cntrlr.projectSetResultsDbFolder(project.getName(), element.getName(), folderId);			// Move a ResultsDatabase
								else if (element instanceof CtmProjectResultsFolder && !element.getName().equals(folderId))
									cntrlr.projectSetResultsFolderFolder(project.getName(), element.getName(), folderId);		// Move a ResultsDatabases Folder
								else if (element instanceof CtmTest)
									cntrlr.projectSetTestFolder(project.getName(), element.getName(), folderId);				// Move a Test
								else if (element instanceof CtmProjectTestsFolder && !element.getName().equals(folderId))
									cntrlr.projectSetTestsFolderFolder(project.getName(), element.getName(), folderId);			// Move a Tests Folder
								
								selectedIds.add(folderPath + ControllersTree.ITEM_LEVEL_SEPARATOR + elementId);
							}
							
							postActionRefreshee = type == SelectionTree.TYPE_TASKS ? project.getTasksFolder() : (type == SelectionTree.TYPE_RESULTS ? project.getResultsFolder() : project.getTestsFolder());
							postActionSelectionParent = project;
							postActionSelectionId = selectedIds.toArray(new String[selectedIds.size()]);
						}
					}
					else
						errMsg = "No target Folder selected";
				}
			}
		}
		else
			errMsg = "No items selected";
		
		if (errMsg != null)
			MessageDialog.openError(controllersTree.getShell(), commandName + " Failed", "Unable to move selected items.\n\n" + errMsg);
	}
}
