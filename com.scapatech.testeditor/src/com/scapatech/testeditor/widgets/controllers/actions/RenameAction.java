package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.logger.LogStack;

public class RenameAction extends ControllersTreeAction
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
		return !(	element instanceof CtmController
				||	element instanceof CtmControllerSpecialFolder
				|| 	element instanceof CtmProjectTestsRootFolder
				||	element instanceof CtmProjectTasksRootFolder
				||	element instanceof CtmProjectResultsRootFolder
				||	(element instanceof CtmProject && element.getCTMRootFolder().type == CtmControllerSpecialFolder.STANDARD_TEMPLATES));
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmElement selected = getSingleSelected(controllersTree);

		if (selected != null)
		{
			InputDialog dialog = new InputDialog(controllersTree.getShell(), commandName, TestEditorPlugin.getString("NAME"), selected.getPresentationName(), null);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				String newName = dialog.getValue();
			
				if (selected instanceof CtmProject)
				{
					CtmFolder parent = (CtmFolder)((CtmProject)selected).getParent();

					selected.getScapaJapiController().renameProject(selected.getSpecialFolderRelativePath(), newName);
					
					controllersTree.renameInExpanded(selected, newName);
					
					try
					{
						selected.renameSettingsLocation(newName);
					}
					catch (Exception e)
					{
						MessageDialog.openWarning(controllersTree.getShell(), commandName, "The user interface preferences associated with " + selected.getTypeLabel() + " '" + selected.getTreeLabel() + "' were lost because their location could not be modified.\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					}
					
					controllersTree.setSelected(logStack, parent, new String[]{newName}, false, false);
				}
				else if (selected instanceof CtmProjectTasksFolder)
				{
					selected.getScapaJapiController().projectSetComponentsFolderName(((CtmProjectTasksFolder)selected).getCtmProject().getName(), ((CtmProjectTasksFolder)selected).getName(), newName);
					((CtmProjectTasksFolder)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmProjectResultsFolder)
				{
					selected.getScapaJapiController().projectSetResultsFolderName(((CtmProjectResultsFolder)selected).getCtmProject().getName(), ((CtmProjectResultsFolder)selected).getName(), newName);
					((CtmProjectResultsFolder)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmProjectTestsFolder)
				{
					selected.getScapaJapiController().projectSetTestsFolderName(((CtmProjectTestsFolder)selected).getCtmProject().getName(), ((CtmProjectTestsFolder)selected).getName(), newName);
					((CtmProjectTestsFolder)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmComponent)
				{
					selected.getScapaJapiController().projectSetComponentName(((CtmComponent)selected).getCtmProject().getName(), ((CtmComponent)selected).getName(), newName);
					((CtmComponent)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmResultsDb)
				{
					selected.getScapaJapiController().projectSetResultsDbName(((CtmResultsDb)selected).getCtmProject().getName(), ((CtmResultsDb)selected).getName(), newName);
					((CtmResultsDb)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmResultsDbSnapshot)
				{
					selected.getScapaJapiController().projectSetResultsDbSnapshotName(((CtmResultsDbSnapshot)selected).getCtmProject().getName(), ((CtmResultsDbSnapshot)selected).getCtmResultsDb().getName(), ((CtmResultsDbSnapshot)selected).getName(), newName);
					((CtmResultsDbSnapshot)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmResultsDbRun)
				{
					selected.getScapaJapiController().projectSetResultsDbRunName(((CtmResultsDbRun)selected).getCtmProject().getName(), ((CtmResultsDbRun)selected).getCtmResultsDb().getName(), ((CtmRun)selected).getName(), newName);
					((CtmRun)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				else if (selected instanceof CtmTest)
				{
					selected.getScapaJapiController().projectSetTestName(((CtmTest)selected).getCtmProject().getName(), ((CtmTest)selected).getName(), newName);
					((CtmTest)selected).refreshPresentationName();
					controllersTree.getViewer().refresh(selected, true);
				}
				
				postActionSelection = controllersTree.getViewer().getSelection();
			}
		}
	}
}
