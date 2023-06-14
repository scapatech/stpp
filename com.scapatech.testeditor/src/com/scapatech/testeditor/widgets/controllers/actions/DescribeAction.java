package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.InputDialog;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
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
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.utils.logger.LogStack;

public class DescribeAction extends ControllersTreeAction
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

		//return (element instanceof CtmProjectTestsFolder && !(element instanceof CtmProjectTestsRootFolder)) || (element instanceof CtmProjectTasksFolder && !(element instanceof CtmProjectTasksRootFolder)) || (element instanceof CtmProjectResultsFolder && !(element instanceof CtmProjectResultsRootFolder)) || element instanceof CtmComponent || element instanceof CtmTest ||  element instanceof CtmRun || element instanceof CtmResultsDb || element instanceof CtmResultsDbSnapshot;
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
			BigTextDialog dialog = new BigTextDialog(controllersTree.getShell(), selected.getTypeLabel() + " " + TestEditorPlugin.getString("DESCRIPTION"), selected.getDescription(), getClass().getSimpleName()+ Dialog.class.getSimpleName());
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				String newDescription = dialog.getResult();
			
				if (selected instanceof CtmProjectTasksFolder)
				{
					selected.getScapaJapiController().projectSetComponentsFolderDescription(((CtmProjectTasksFolder)selected).getCtmProject().getName(), ((CtmProjectTasksFolder)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmProjectResultsFolder)
				{
					selected.getScapaJapiController().projectSetResultsFolderDescription(((CtmProjectResultsFolder)selected).getCtmProject().getName(), ((CtmProjectResultsFolder)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmProjectTestsFolder)
				{
					selected.getScapaJapiController().projectSetTestsFolderDescription(((CtmProjectTestsFolder)selected).getCtmProject().getName(), ((CtmProjectTestsFolder)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmComponent)
				{
					selected.getScapaJapiController().projectSetComponentDescription(((CtmComponent)selected).getCtmProject().getName(), ((CtmComponent)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmTest)
				{
					selected.getScapaJapiController().projectSetTestDescription(((CtmTest)selected).getCtmProject().getName(), ((CtmTest)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmResultsDb)
				{
					selected.getScapaJapiController().projectSetResultsDbDescription(((CtmResultsDb)selected).getCtmProject().getName(), ((CtmResultsDb)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmResultsDbSnapshot)
				{
					selected.getScapaJapiController().projectSetResultsDbSnapshotDescription(((CtmResultsDbSnapshot)selected).getCtmProject().getName(), ((CtmResultsDbSnapshot)selected).getCtmResultsDb().getName(), ((CtmResultsDbSnapshot)selected).getName(), newDescription);
				}
				else if (selected instanceof CtmResultsDbRun)
				{
					selected.getScapaJapiController().projectSetResultsDbRunDescription(((CtmResultsDbRun)selected).getCtmProject().getName(), ((CtmResultsDbRun)selected).getCtmResultsDb().getName(), ((CtmRun)selected).getName(), newDescription);
				}
				
				postActionSelection = controllersTree.getViewer().getSelection();
			}
		}
	}
}
