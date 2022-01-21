package com.scapatech.testeditor.widgets.controllers.actions;

import java.io.File;
import java.util.Iterator;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.SelectionDialog;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.utils.Utilities;

public class ImportProjectAction extends ControllersTreeAction
{
	String legacyProjectsCSL = null;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		CtmFolder parent = getNewProjectParentFromSelection(controllersTree);
		if (parent != null)
			try
			{	
				legacyProjectsCSL = parent.getCtmController().getScapaJapiController().getFolders(SCController.LEGACY_PROJECTS_DIRECTORY);
				return legacyProjectsCSL.length() > 0;
			}
			catch (ScapaJapiException ignore)
			{
				ignore.printStackTrace();
			}
		
		return false;
	}
	
	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		if ((postActionSelectionParent = getNewProjectParentFromSelection(controllersTree)) != null)
		{
			if (legacyProjectsCSL == null)
			{
				try
				{	
					legacyProjectsCSL = postActionSelectionParent.getCtmController().getScapaJapiController().getFolders(SCController.LEGACY_PROJECTS_DIRECTORY);
				}
				catch (ScapaJapiException ignore)
				{
					ignore.printStackTrace();
				}
			}
				
			if (legacyProjectsCSL != null && legacyProjectsCSL.length() > 0)
			{
				ImportLegacyProjectDialog dialog = new ImportLegacyProjectDialog(controllersTree.getShell(), commandName, legacyProjectsCSL.split(","));

				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					String [] selected = dialog.getSelected();
					boolean testsAndTasksOnly = dialog.testsTasksOnly;
					boolean faultTolerant = !dialog.faultIntolerant;
					
					for (int i=0; i<selected.length; i++)
					{
						postActionSelectionId = new String[]{postActionSelectionParent.getScapaJapiController().importLegacyProject(selected[i], testsAndTasksOnly, faultTolerant)};
						postActionSelectionExpanded = true;
					}
				}
			}
			else
				throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "No legacy projects found");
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
					CtmElement o = (CtmElement)it.next();
					
					CtmController controller = o.getCtmController();
					
					if (controller != null)
						return controller.getSpecialFolder(CtmControllerSpecialFolder.PROJECTS);
					
					/*
					if (o instanceof CtmProject)
						newProjectParent = (CtmFolder)((CtmProject)o).getParent();
					else if (o instanceof CtmFolder && ((CtmFolder)o).getCTMRootFolder().type == CtmControllerSpecialFolder.PROJECTS)
						newProjectParent = (CtmFolder)o;
					else if (o instanceof CtmController && ((CtmController)o).isConnected())
						newProjectParent = ((CtmController)o).getSpecialFolder(CtmControllerSpecialFolder.PROJECTS);
					else if (o instanceof CtmElement)
					{
						if ((CtmElement)o).getCtmController()
					}
					*/
				}
			}
		}
		
		return newProjectParent;
	}
	
	class ImportLegacyProjectDialog extends PersistedBoundsDialog implements SelectionListener
	{
		static final String TESTS_TASKS_ONLY = "tests_tasks_only";
		static final String FAULT_INTOLERANT = "fault_intolerant";
		static final String SELECTED_PROJECTS = "selected_projects";

		String title;
		String [] legacyProjectNames;
		String [] selected;
		boolean testsTasksOnly = false;
		boolean faultIntolerant = false;
		List legacyProjectsList;
		
		Button testsAndTasksOnlyButton;
		Button tolerateFaultsButton;
		
		public ImportLegacyProjectDialog(Shell shell, String title, String [] names) 
		{
			super(shell, ImportLegacyProjectDialog.class.getSimpleName());
			this.title = title;
			this.legacyProjectNames = names;
		}
		
		public Control createDialogArea(Composite parent) 
		{
			getShell().setText(title);
			
			IDialogSettings prefs = getDialogBoundsSettings();
			
			if (prefs != null)
			{
				selected		= prefs.getArray(SELECTED_PROJECTS);
				testsTasksOnly	= prefs.getBoolean(TESTS_TASKS_ONLY);
				faultIntolerant	= prefs.getBoolean(FAULT_INTOLERANT);
			}

			Composite composite = (Composite)super.createDialogArea(parent);
			composite.setLayout(new GridLayout());
			
			Label label = new Label(composite, SWT.NONE);
			label.setText("Legacy Projects");
			
			legacyProjectsList = new List(composite, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);
			legacyProjectsList.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)legacyProjectsList.getLayoutData()).widthHint = 400;
			((GridData)legacyProjectsList.getLayoutData()).heightHint = 400;
			
			legacyProjectsList.setItems(legacyProjectNames);
			if (selected != null)
				legacyProjectsList.setSelection(selected);

			testsAndTasksOnlyButton = new Button(composite, SWT.CHECK);
			testsAndTasksOnlyButton.setText("Import Tests and Components only");
			testsAndTasksOnlyButton.setToolTipText("Import Tests and Components only - Legacy Snapshots and Results Databases will not be imported");
			testsAndTasksOnlyButton.setSelection(testsTasksOnly);
						
			tolerateFaultsButton = new Button(composite, SWT.CHECK);
			tolerateFaultsButton.setText("Fault tolerant");
			tolerateFaultsButton.setToolTipText("Fault tolerant - Import will continue even if import of individual legacy assets fail.");
			tolerateFaultsButton.setSelection(!faultIntolerant);
			
			legacyProjectsList.addSelectionListener(this);
			testsAndTasksOnlyButton.addSelectionListener(this);
			tolerateFaultsButton.addSelectionListener(this);
			
			return composite;
		}
		
		protected void createButtonsForButtonBar(Composite parent)
		{
			super.createButtonsForButtonBar(parent);
			enableOKButton();
		}
		
		private void enableOKButton()
		{
			getButton(IDialogConstants.OK_ID).setEnabled(selected != null && selected.length > 0);
		}

		public String [] getSelected()
		{
			return selected;
		}

		public void widgetSelected(SelectionEvent e)
		{
			if (e.getSource() == legacyProjectsList)
			{
				selected = legacyProjectsList.getSelection();
				enableOKButton();
			}
			else if (e.getSource() == testsAndTasksOnlyButton)
				testsTasksOnly = testsAndTasksOnlyButton.getSelection();
			else if (e.getSource() == tolerateFaultsButton)
				faultIntolerant = !tolerateFaultsButton.getSelection();
		}

		public void widgetDefaultSelected(SelectionEvent e)
		{
			widgetSelected(e);
		}
		
		public boolean close()
		{
			IDialogSettings prefs = getDialogBoundsSettings();
			
			if (prefs != null)
			{
				prefs.put(SELECTED_PROJECTS, selected != null ? selected : new String[0]);
				prefs.put(TESTS_TASKS_ONLY, testsTasksOnly);
				prefs.put(FAULT_INTOLERANT, faultIntolerant);
			}
			
			return super.close();
		}
	}
}
