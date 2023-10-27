package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerTemplatesFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.utils.logger.LogStack;

public class NewTemplateAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmProjectTask && !((CtmProjectTask)element).isDirty() && !(element.getCTMRootFolder() instanceof CtmControllerTemplatesFolder);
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
		CtmElement selected = getSingleSelected(controllersTree);

		if (selected != null && selected instanceof CtmProjectTask)
		{
			CtmProjectTask task = (CtmProjectTask)selected;
			CtmProject project = task.getCtmProject();
			
			if (project != null)
			{
				if (MessageDialog.openConfirm(controllersTree.getShell(), commandName, "Are you sure you want to create a new Template Task in the Custom Templates Library, based on the selected Task '" + task.getPresentationName() + "'?"))
				{
					CtmControllers workspaceTemplatesControllers = new CtmControllers(CtmControllers.EDIT_MODE, new short[]{CtmControllerSpecialFolder.CUSTOM_TEMPLATES}, true);
					CtmController workspaceTemplatesController = new CtmController(workspaceTemplatesControllers, project.getCtmController().getHost(), project.getCtmController().getPort());
					workspaceTemplatesControllers.addController(workspaceTemplatesController);
					CtmProject workspaceTemplatesProject = (CtmProject)workspaceTemplatesController.getChildElement(0).getChildElement(0);
					
					ArrayList<String> folderIds = workspaceTemplatesProject.mergeFolders(task.getTaskFolderNames(), task.getTaskFolderDescriptions()); 
					String folderId = folderIds.size() > 0 ? folderIds.get(folderIds.size() - 1) : null; 
					
					project.getScapaJapiController().projectCreateCustomTemplate(project.getName(), task.getName(), folderId);
					
					MessageDialog.openInformation(controllersTree.getShell(), commandName, "New Template Task '" + task.getPresentationName() + "' successfully created in Custom Templates Library.");
	
					/*
					ProjectFolderSelectionDialog dialog = new ProjectFolderSelectionDialog(controllersTree.getShell(), workspaceTemplatesProject);
					dialog.open();
					
					if (dialog.getReturnCode() == InputDialog.OK)
					{
						project.getScapaJapiController().projectCreateWorkspaceTemplate(project.getName(), task.getName(), dialog.getSelectedFolderId());
					
						//MessageDialog.openInformation(controllersTree.getShell(), commandName, "New Task Template '" + task.getPresentationName() + "' successfully created.");
					}
					*/
					
					workspaceTemplatesController.cleanup();
				}
			}
		}
	}
}
