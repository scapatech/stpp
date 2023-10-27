package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Iterator;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.IStructuredSelection;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.utils.logger.LogStack;

public class NewProjectAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		return getNewProjectParentFromSelection(controllersTree) != null;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		if ((postActionSelectionParent = getNewProjectParentFromSelection(controllersTree)) != null)
		{
			InputDialog dialog = new InputDialog(controllersTree.getShell(), commandName, TestEditorPlugin.getString("NAME"), "", null);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				String newProjectName = dialog.getValue();
				String parentPath = postActionSelectionParent.getSpecialFolderRelativePath();
				
				postActionSelectionParent.getScapaJapiController().createProject((parentPath.equals("") ? "" : (parentPath + "\\")) + newProjectName);
				
				postActionSelectionId = new String[]{newProjectName};
				postActionSelectionExpanded = true;
			}
		}
		else
			throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "Unable to determine appropriate Project container from selection");
	}
	
	private CtmFolder getNewProjectParentFromSelection(ControllersTree controllersTree)
	{
		CtmFolder newProjectParent = null;
		CtmElement visibleRoot = controllersTree.getVisibleRoot();
		boolean zoomedInTooDeep = false;

		if (visibleRoot != null)
		{
			// We're zoomed-in. We don't want to allow the creation of new projects when we're zoomed-into a Project or deeper.
			
			// Special case - the visible root is, specifically, a Projects special-folder
			if (visibleRoot instanceof CtmControllerSpecialFolder)
			{
				if (((CtmControllerSpecialFolder)visibleRoot).getType() == CtmControllerSpecialFolder.PROJECTS)
					newProjectParent = (CtmFolder)visibleRoot;
			}
			else if (visibleRoot instanceof CtmController)
				newProjectParent = ((CtmController)visibleRoot).getSpecialFolder(CtmControllerSpecialFolder.PROJECTS);
			
			// Otherwise, anything at special-folder level or deeper is considered too deep to allow new Project creation
			if (newProjectParent == null)
				zoomedInTooDeep = visibleRoot.getCTMRootFolder() != null;
		}
		
		if (newProjectParent == null && !zoomedInTooDeep)
		{
			// Now check if a single, specific Projects special folder can be identified from the current selection
			
			IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();
			
			if (selection == null || selection.size() == 0)
			{
				CtmControllers ctmControllers = controllersTree.getCtmControllers();
				
				if (ctmControllers.getControllersCount() == 1 && ctmControllers.getSpecialFoldersCount() == 1)
					if (ctmControllers.getControllers().get(0).isConnected())
						newProjectParent = ctmControllers.getControllers().get(0).getSpecialFolder(CtmControllerSpecialFolder.PROJECTS);
			}
			else
			{
				Iterator<?> it = selection.iterator();
				
				while (it.hasNext() && newProjectParent == null)
				{
					Object o = it.next();
					
					if (o instanceof CtmProject)
						newProjectParent = (CtmFolder)((CtmProject)o).getParent();
					else if (o instanceof CtmFolder && ((CtmFolder)o).getCTMRootFolder().type == CtmControllerSpecialFolder.PROJECTS)
						newProjectParent = (CtmFolder)o;
					else if (o instanceof CtmController && ((CtmController)o).isConnected())
						newProjectParent = ((CtmController)o).getSpecialFolder(CtmControllerSpecialFolder.PROJECTS);
				}
			}
		}
		
		return newProjectParent;
	}
}
