package com.scapatech.testeditor.widgets.controllers;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.utils.document.DocumentHelperException;

/**
 *	At the moment, this dialog is used to select a folder (including ability to add-new) for all 3 folder types (test, task, results). 
 *	It is also being used to select a Component and a ResultsDatabase (including ability to add-new).
 *	Specifying Tests is not actually required yet and is not yet implemented (but it should be easy).
 */

public class SelectionDialog extends PersistedBoundsDialog implements ISelectionChangedListener
{
	CtmProject project;
	SelectionTree foldersTree;
	Button addNewButton;
	CtmElement selectedElement;
	String selectedFolderPath;
	String selectedObjectId;
	short type = SelectionTree.TYPE_TASKS;
	short mode = SelectionTree.MODE_FOLDER_ONLY;
	boolean allowAdd = false;

	public SelectionDialog(Shell shell, CtmProject project, short type, short mode, boolean allowAdd) 
	{
		super(shell, SelectionDialog.class.getSimpleName());
		
		this.project = project;
		this.type = type;
		this.mode = mode;
		this.allowAdd = allowAdd;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(getTitle());
		
		foldersTree = new SelectionTree(parent, project, type, mode);
		foldersTree.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)foldersTree.getLayoutData()).widthHint = 200;
		((GridData)foldersTree.getLayoutData()).heightHint = 200;
		
		foldersTree.getTreeViewer().addSelectionChangedListener(this);
		
		return foldersTree;
	}
	
	public Control createButtonBar(Composite parent)
	{
		Control c = super.createButtonBar(parent);
		enableOkButton();
		return c;
	}

	public void createButtonsForButtonBar(Composite parent)
	{
		if (allowAdd && (mode == SelectionTree.MODE_FOLDER_ONLY || type == SelectionTree.TYPE_RESULTS || type == SelectionTree.TYPE_TASKS))
			createButton(parent, IDialogConstants.CLIENT_ID, TestEditorPlugin.getString("BTN_ADD_NEW"), false);
		
		super.createButtonsForButtonBar(parent);
	}
	
	public void buttonPressed(int buttonId)
	{
		if (buttonId == IDialogConstants.CLIENT_ID)
		{
			String cmdNameId = "BTN_ADD_NEW";
			try
			{
				if (mode == SelectionTree.MODE_FOLDER_ONLY)
				{
					cmdNameId = "COMMAND_NEW_FOLDER_NAME";
					addNewUserFolder(TestEditorPlugin.getString(cmdNameId));
				}
				else switch (type)
				{
					case SelectionTree.TYPE_TESTS:
						cmdNameId = "COMMAND_NEW_TEST_NAME";
						//addNewTest(TestEditorPlugin.getString(cmdNameId));
						break;
	
					case SelectionTree.TYPE_TASKS:
						cmdNameId = "COMMAND_NEW_TASK_NAME";
						addNewComponent();
						break;
	
					case SelectionTree.TYPE_RESULTS:
						cmdNameId = "COMMAND_NEW_RESULTSDB_NAME";
						addNewResultsDb(TestEditorPlugin.getString(cmdNameId));
						break;
				}
			}
			catch (Exception e)
			{
				Debugger.showErrorDialog(getShell(), TestEditorPlugin.getString(cmdNameId) + " Failed", null, e);
			}
		}
		else
			super.buttonPressed(buttonId);
	}
	
	public void okPressed()
	{
		cacheSelection();
		
		super.okPressed();
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		if (event.getSource() == foldersTree.getTreeViewer())
		{
			cacheSelection();
		
			enableOkButton();
		}
	}
	
	private void cacheSelection()
	{
		selectedElement = (CtmElement)foldersTree.getSelectedObject();
		selectedObjectId = foldersTree.getSelectedObjectId();
		selectedFolderPath = foldersTree.getSelectedTreeItemPath();
	}
	
	public String getSelectedFolderPath()
	{
		return selectedFolderPath;
	}

	public String getSelectedObjectId()
	{
		return selectedObjectId;
	}
	
	public CtmElement getSelectedElement()
	{
		return selectedElement;
	}

	private void enableOkButton()
	{
		Button okButton = getButton(Dialog.OK);
		if (okButton != null)
			okButton.setEnabled(foldersTree.validSelection());
	}

	private String getTitle()
	{
		switch (mode)
		{
			case SelectionTree.MODE_FOLDER_ONLY:
				return TestEditorPlugin.getString("SELECT_FOLDER");
			case SelectionTree.MODE_OBJECT_ONLY:
				return TestEditorPlugin.getString(type == SelectionTree.TYPE_TASKS ? "SELECT_COMPONENT" : (type == SelectionTree.TYPE_RESULTS ? "SELECT_RESULTSDB" : "SELECT_TEST"));
			default:
				return TestEditorPlugin.getString("SELECT");
		}
	}

	private void addNewComponent() throws TEMInvalidTestException, ScapaJapiException, DocumentHelperException
	{
		String selectedFolderPath = foldersTree.getSelectedFolderTreeItemPath();

		CtmElement parentFolder = project.getModelElementFromTreeAdapterPath(selectedFolderPath);
		
		if (parentFolder == null || !(parentFolder instanceof CtmProjectTasksFolder))
			parentFolder = project.tasksFolder;
		
		ComponentCreationDialog dialog = new ComponentCreationDialog(getShell(), (CtmProjectTasksFolder)parentFolder);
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
				ArrayList<String> folderIds = new ArrayList<String>();
				String folderId = null;
				
				parentFolder = foldersTree.getSelectedFolder();
				
				if (parentFolder.getParent() == null || !(parentFolder.getParent() instanceof CtmProjectUserFolder))
					folderIds = project.mergeFolders(template.getTaskFolderNames(), template.getTaskFolderDescriptions());
				else
					((CtmProjectUserFolder)parentFolder).getUserFolderIds(folderIds);
				
				if (folderIds.size() > 0)
					folderId = folderIds.get(folderIds.size() - 1);

				String componentId = cntrlr.projectFolderCreateComponent(projectName, folderId, name, behaviour, template.getHint());

				if (description != null && !description.equals(""))
					cntrlr.projectSetComponentDescription(projectName, componentId, description);

				foldersTree.expandAndSelect(folderIds, componentId);
				
				cacheSelection();
			}
		}
	}
	
	private void addNewResultsDb(String commandName) throws ScapaJapiException
	{
		InputDialog dialog = new InputDialog(getShell(), commandName, TestEditorPlugin.getString("NAME"), "", null);
		dialog.open();
		
		if (dialog.getReturnCode() == InputDialog.OK)
		{
			String newResultsDbName = dialog.getValue();
		
			CtmProjectUserFolder parentFolder = foldersTree.getSelectedFolder();

			String resultsDbId = project.getScapaJapiController().projectFolderCreateResultsDb(project.getName(), parentFolder.getDatabaseId(), newResultsDbName);

			ArrayList<String> folderIds = new ArrayList<String>();
			parentFolder.getUserFolderIds(folderIds);
		
			foldersTree.expandAndSelect(folderIds, resultsDbId);
			
			cacheSelection();
		}
	}
	
	private void addNewUserFolder(String commandName) throws ScapaJapiException
	{
		InputDialog dialog = new InputDialog(getShell(), commandName, TestEditorPlugin.getString("NAME"), "", null);
		dialog.open();
		
		if (dialog.getReturnCode() == InputDialog.OK)
		{
			String newFolderName = dialog.getValue();
			
			CtmProjectUserFolder parentFolder = foldersTree.getSelectedFolder();
				
			String folderId = null;
			
			switch (type)
			{
				case SelectionTree.TYPE_TESTS:
					folderId = project.getScapaJapiController().projectCreateTestsFolder(project.getName(), parentFolder.getDatabaseId(), newFolderName);
					break;
				case SelectionTree.TYPE_TASKS:
					folderId = project.getScapaJapiController().projectCreateComponentsFolder(project.getName(), parentFolder.getDatabaseId(), newFolderName);
					break;
				case SelectionTree.TYPE_RESULTS:
					folderId = project.getScapaJapiController().projectCreateResultsFolder(project.getName(), parentFolder.getDatabaseId(), newFolderName);
					break;
			}
			
			if (folderId != null)
			{
				ArrayList<String> folderIds = new ArrayList<String>();
				parentFolder.getUserFolderIds(folderIds);
			
				foldersTree.expandAndSelect(folderIds, folderId);

				cacheSelection();
			}
		}
	}
}

