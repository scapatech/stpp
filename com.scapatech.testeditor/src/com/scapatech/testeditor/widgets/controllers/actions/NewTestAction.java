package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.InputDialog;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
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

public class NewTestAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		if (getParentProjectFromSelection(controllersTree) != null)
		{
			CtmElement selected = getSingleSelected(controllersTree);
			CtmElement visibleRoot = controllersTree.getVisibleRoot();
			
			if (visibleRoot == null || !(visibleRoot instanceof CtmComponent || visibleRoot instanceof CtmTest || visibleRoot instanceof CtmResultsDb || visibleRoot instanceof CtmProjectTasksFolder || visibleRoot instanceof CtmProjectResultsFolder))
				return selected != null && (selected instanceof CtmProject || selected instanceof CtmProjectTestsFolder || selected instanceof CtmTest);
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
		CtmProject parentProject = null;

		if ((parentProject = getParentProjectFromSelection(controllersTree)) != null)
		{
			InputDialog dialog = new InputDialog(controllersTree.getShell(), commandName, TestEditorPlugin.getString("NAME"), "", null);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				ScapaJapiController cntrlr = parentProject.getScapaJapiController();
				String testId = cntrlr.projectCreateTest(parentProject.getName(), dialog.getValue());
				
				CtmProjectTestsFolder parentFolder = null;//parentProject.testsFolder;
				
				CtmElement selected = getSingleSelected(controllersTree);

				if (selected != null)
				{
					if (selected instanceof CtmTest)
						parentFolder = (CtmProjectTestsFolder)selected.getParent();
					else if (selected instanceof CtmProjectTestsFolder)
						parentFolder = (CtmProjectTestsFolder)selected;
				}
				
				if (parentFolder != null && !Utilities.isBlank(parentFolder.getDatabaseId()))
				{
					cntrlr.projectSetTestFolder(parentProject.getName(), testId, parentFolder.getDatabaseId());
					postActionRefreshee = parentFolder;
					postActionSelectionParent = parentFolder;
					postActionSelectionId = new String[]{testId};
				}
				else
				{
					postActionRefreshee = parentProject;
					postActionSelectionParent = parentProject;
					postActionSelectionId = new String[]{parentProject.testsFolder.getName() + ControllersTree.ITEM_LEVEL_SEPARATOR + testId};
				}
			}
		}
		else
			throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "Unable to determine appropriate new Test container from selection");
	}
}
