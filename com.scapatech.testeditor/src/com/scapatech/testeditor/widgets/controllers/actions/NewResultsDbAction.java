package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.InputDialog;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class NewResultsDbAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		if (getParentProjectFromSelection(controllersTree) != null)
		{
			CtmElement selected = getSingleSelected(controllersTree);
			CtmElement visibleRoot = controllersTree.getVisibleRoot();
			
			//if (visibleRoot == null || (!(visibleRoot instanceof CtmComponent) && !(visibleRoot instanceof CtmTest) && !(visibleRoot instanceof CtmResultsDb)))
			if (visibleRoot == null || !(visibleRoot instanceof CtmComponent || visibleRoot instanceof CtmTest || visibleRoot instanceof CtmResultsDb || visibleRoot instanceof CtmProjectTasksFolder || visibleRoot instanceof CtmProjectTestsFolder))
				return selected != null && (selected instanceof CtmProject || selected instanceof CtmProjectResultsFolder || selected instanceof CtmResultsDb);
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
			CtmProjectResultsFolder parentFolder = null;
			
			CtmElement selected = getSingleSelected(controllersTree);

			if (selected != null)
			{
				if (selected instanceof CtmResultsDb)
					parentFolder = (CtmProjectResultsFolder)selected.getParent();
				else if (selected instanceof CtmProjectResultsFolder)
					parentFolder = (CtmProjectResultsFolder)selected;
			}
			
			InputDialog dialog = new InputDialog(controllersTree.getShell(), commandName, TestEditorPlugin.getString("NAME"), "", null);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				String folderId = parentFolder != null ? parentFolder.getDatabaseId() : new String();
				String resultsDbId = project.getScapaJapiController().projectFolderCreateResultsDb(project.getName(), folderId, dialog.getValue());
				
				if (parentFolder != null && !Utilities.isBlank(parentFolder.getDatabaseId()))
				{
					postActionRefreshee = parentFolder;
					postActionSelectionParent = parentFolder;
					postActionSelectionId = new String[]{resultsDbId};
				}
				else
				{
					postActionRefreshee = project;
					postActionSelectionParent = project;
					postActionSelectionId = new String[]{project.resultsFolder.getName() + ControllersTree.ITEM_LEVEL_SEPARATOR + resultsDbId};
				}
				postActionSelectionExpanded = true;
			}
		}
	}
}
