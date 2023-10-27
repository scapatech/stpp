package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.IStructuredSelection;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.utils.logger.LogStack;

public class NewFolderAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return getNewFolderParentFromSelection(controllersTree) != null;
	}

	public boolean supportsMultiple()
	{
		return false;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		if ((postActionSelectionParent = getNewFolderParentFromSelection(controllersTree)) != null)
		{
			InputDialog dialog = new InputDialog(controllersTree.getShell(), commandName, TestEditorPlugin.getString("NAME"), "", null);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				String newFolderName = dialog.getValue();
				ScapaJapiController cntrlr = postActionSelectionParent.getScapaJapiController();
				
				if (postActionSelectionParent instanceof CtmFolder)
				{
					cntrlr.createFolder(postActionSelectionParent.getControllerWorkspaceRelativePath() + "\\" + newFolderName);	// Create the actual folder in the Controller's workspace
					postActionSelectionId = new String[]{newFolderName};
				}
				else if (postActionSelectionParent instanceof CtmProjectTestsFolder)
				{
					CtmProjectTestsFolder f = (CtmProjectTestsFolder)postActionSelectionParent;
					String folderId = cntrlr.projectCreateTestsFolder(f.getCtmProject().getName(), f.getDatabaseId(), newFolderName);
					postActionSelectionId = new String[]{folderId};
				}
				else if (postActionSelectionParent instanceof CtmProjectTasksFolder)
				{
					CtmProjectTasksFolder f = (CtmProjectTasksFolder)postActionSelectionParent;
					String folderId = cntrlr.projectCreateComponentsFolder(f.getCtmProject().getName(), f.getDatabaseId(), newFolderName);
					postActionSelectionId = new String[]{folderId};
				}
				else if (postActionSelectionParent instanceof CtmProjectResultsFolder)
				{
					CtmProjectResultsFolder f = (CtmProjectResultsFolder)postActionSelectionParent;
					String folderId = cntrlr.projectCreateResultsFolder(f.getCtmProject().getName(), f.getDatabaseId(), newFolderName);
					postActionSelectionId = new String[]{folderId};
				}

				postActionSelectionExpanded = true;
			}
		}
		else
			throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "Unable to determine appropriate Folder container from selection");
	}
	
	private CtmElement getNewFolderParentFromSelection(ControllersTree controllersTree)
	{
		CtmElement newFolderParent = null;
		
		IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();

		if (selection.size() == 1)
		{
			CtmElement selected = (CtmElement)selection.getFirstElement();
			
			if (selected instanceof CtmController && ((CtmController)selected).isConnected())
			{
				if (controllersTree.getCtmControllers().getSpecialFoldersCount() == 1 && !(controllersTree.getCtmControllers().getShowSpecialFolder(CtmControllerSpecialFolder.PROJECTS)))
					newFolderParent = ((CtmController)selected).getFirstSpecialFolder();
			}
			else if (selected instanceof CtmFile)
				newFolderParent = ((CtmFile)selected).getParentCtmFolder();
			else if (selected instanceof CtmProjectTestsFolder)
				newFolderParent = (CtmProjectTestsFolder)selected;
			else if (selected instanceof CtmProjectTasksFolder)
				newFolderParent = (CtmProjectTasksFolder)selected;
			else if (selected instanceof CtmProjectResultsFolder)
				newFolderParent = (CtmProjectResultsFolder)selected;
			else if (selected instanceof CtmFolder && !(selected instanceof CtmProject) && !(selected instanceof CtmControllerSpecialFolder && ((CtmControllerSpecialFolder)selected).type == CtmControllerSpecialFolder.PROJECTS))
				newFolderParent = selected;
		}
		
		return newFolderParent;
	}
}
