package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.InputDialog;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.ComponentCreationDialog;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.logger.LogStack;

public class NewTaskAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		if (getParentProjectFromSelection(controllersTree) != null)
		{
			CtmElement selected = getSingleSelected(controllersTree);
			CtmElement visibleRoot = controllersTree.getVisibleRoot();
			
			if (visibleRoot == null || !(visibleRoot instanceof CtmComponent || visibleRoot instanceof CtmTest || visibleRoot instanceof CtmResultsDb || visibleRoot instanceof CtmProjectTestsFolder || visibleRoot instanceof CtmProjectResultsFolder))
				return selected != null && (selected instanceof CtmProject || selected instanceof CtmProjectTasksFolder || selected instanceof CtmProjectTask);
		}

		return false;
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
		CtmProject project = getParentProjectFromSelection(controllersTree);
		
		if (project != null)
		{
			CtmProjectTasksFolder parentFolder = project.tasksFolder;
			
			CtmElement selected = getSingleSelected(controllersTree);

			if (selected != null)
			{
				if (selected instanceof CtmProjectTask)
					parentFolder = (CtmProjectTasksFolder)selected.getParent();
				else if (selected instanceof CtmProjectTasksFolder)
					parentFolder = (CtmProjectTasksFolder)selected;
			}
			else
			{
				CtmElement visibleRoot = controllersTree.getVisibleRoot();
				
				if (visibleRoot != null && visibleRoot instanceof  CtmProjectTasksFolder)
					parentFolder = (CtmProjectTasksFolder)visibleRoot;
			}
				
			ComponentCreationDialog dialog = new ComponentCreationDialog(controllersTree.getShell(), parentFolder);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				CtmProjectTask template = dialog.getSelectedTask();
				
				if (template != null)
				{
					String name = dialog.getSelectedTaskName();
					String behaviour = dialog.getSelectedTaskBehaviour();
					String description = template.getDescription();
					
					ScapaJapiController cntrlr = project.getScapaJapiController();
					String projectName = project.getName();
					ArrayList<String> folderIds = null;
					String folderId = null;
					boolean inheritFolders = false;
					
					if (parentFolder instanceof CtmProjectTasksRootFolder)
					{
						folderIds = project.mergeFolders(template.getTaskFolderNames(), template.getTaskFolderDescriptions());
						if (folderIds.size() > 0)
							folderId = folderIds.get(folderIds.size() - 1);
						inheritFolders = true;
					}
					else
						folderId = parentFolder.getDatabaseId();

					String componentId = cntrlr.projectFolderCreateComponent(projectName, folderId, name, behaviour, template.getHint());

					if (description != null && !description.equals(""))
						cntrlr.projectSetComponentDescription(projectName, componentId, description);
					
					String prefix = "";
					
					if (selected == null || selected instanceof CtmProject)
					{
						postActionRefreshee = project;
						postActionSelectionParent = project;
						prefix = project.tasksFolder.getName() + ControllersTree.ITEM_LEVEL_SEPARATOR; 
					}
					else
					{
						postActionRefreshee = parentFolder;
						postActionSelectionParent = parentFolder;
					}
					
					if (inheritFolders)
					{
						//postActionRefreshee = parentFolder;		

						StringBuffer path = new StringBuffer(prefix);
						for (int i=0; i<folderIds.size(); i++)
							path.append((i==0?"":ControllersTree.ITEM_LEVEL_SEPARATOR) + folderIds.get(i));
						
						path.append((folderIds.size() > 0 ? ControllersTree.ITEM_LEVEL_SEPARATOR : "") + componentId);
							
						postActionSelectionId = new String[]{path.toString()};
					}
					else
						postActionSelectionId = new String[]{prefix + componentId};
				}
			}
		}
	}
}
