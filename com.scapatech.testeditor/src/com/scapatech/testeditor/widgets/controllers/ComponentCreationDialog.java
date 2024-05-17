package com.scapatech.testeditor.widgets.controllers;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class ComponentCreationDialog extends PersistedBoundsDialog implements ISelectionChangedListener, ModifyListener, SelectionListener, IDialogSettingsProvider
{
	static final String myUniqueSettingsFolder = ComponentCreationDialog.class.getSimpleName();
	
	static final String TEMPLATES = "templates";
	static final String STANDARD = "standard";
	static final String CUSTOM = "custom";

	ScapaDialogSettings settings;
	
	String selectedTemplatesLibrary = STANDARD;
	
	CtmProject project;
	CtmProjectTasksFolder folder;
	CtmProjectTask task;
	String name;
	ArrayList<String> taskFolders = new ArrayList<String>();
	ArrayList<String> taskFolderDescs = new ArrayList<String>();
	
	CtmController templatesController;
	
	CtmController standardTemplatesController;
	CtmController customTemplatesController;
	CtmProject	standardTemplatesProject;
	CtmProject	customTemplatesProject;
	
	Text nameText;
	
	Button standardTemplatesButton;
	Button customTemplatesButton;
	
	StackLayout stackLayout;
	Composite stackComposite;

	ControllersTree standardTemplatesTree;
	ControllersTree customTemplatesTree;

	Composite detailsComposite;
	Label templateImageLabel;
	Label templateTypeLabel;
	Label templateNameLabel;
	Text templateDescText;
	
	boolean userHasTyped;
	
	public ComponentCreationDialog(Shell shell, CtmProjectTasksFolder folder) 
	{
		super(shell, myUniqueSettingsFolder + "\\Dialog");
		
		this.folder = folder;
		this.project = folder.getCtmProject();
		
		CtmControllers systemTemplatesControllers = new CtmControllers(CtmControllers.EDIT_MODE, new short[]{CtmControllerSpecialFolder.STANDARD_TEMPLATES}, true);
		standardTemplatesController = new CtmController(systemTemplatesControllers, project.getCtmController().getHost(), project.getCtmController().getPort());
		systemTemplatesControllers.addController(standardTemplatesController);
		standardTemplatesProject = (CtmProject)standardTemplatesController.getChildElement(0).getChildElement(0);
		
		CtmControllers workspaceTemplatesControllers = new CtmControllers(CtmControllers.EDIT_MODE, new short[]{CtmControllerSpecialFolder.CUSTOM_TEMPLATES}, true);
		customTemplatesController = new CtmController(workspaceTemplatesControllers, project.getCtmController().getHost(), project.getCtmController().getPort());
		workspaceTemplatesControllers.addController(customTemplatesController);
		customTemplatesProject = (CtmProject)customTemplatesController.getChildElement(0).getChildElement(0);
		
		getSettings().open();
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(TestEditorPlugin.getString("CREATE_TASK"));
		
		Composite control = (Composite)super.createDialogArea(parent);
		
		Composite nameComp = new Composite(control, SWT.NONE);
		nameComp.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameComp.setLayout(new GridLayout(2, false));
		
		Label label = new Label(nameComp, SWT.NONE);
		label.setText("Name:");
		
		nameText = new Text(nameComp, SWT.BORDER);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Group templateGroup = new Group(control, SWT.NONE);
		templateGroup.setLayout(new GridLayout());
		templateGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		templateGroup.setText("Template");
		
		PersistedSashForm sash = new PersistedSashForm(templateGroup, SWT.HORIZONTAL, myUniqueSettingsFolder, new int[]{50,50});
		sash.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		Composite templatesComposite = new Composite(sash.getSashForm(), SWT.NONE);
		templatesComposite.setLayout(new GridLayout());
		
		stackComposite = new Composite(templatesComposite, SWT.NONE);
		stackComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)stackComposite.getLayoutData()).widthHint = 300;
		((GridData)stackComposite.getLayoutData()).heightHint = 400;

		stackComposite.setLayout(stackLayout = new StackLayout());
		
		standardTemplatesTree = new ControllersTree(stackComposite, SWT.SINGLE, "Standard Templates", true, false);
		standardTemplatesTree.setUIElement(standardTemplatesController.getParent(), standardTemplatesProject.getTasksFolder(), myUniqueSettingsFolder +  "\\StandardTemplatesTree");
		
		customTemplatesTree = new ControllersTree(stackComposite, SWT.SINGLE, "Custom Templates", true, false);
		customTemplatesTree.setUIElement(customTemplatesController.getParent(), customTemplatesProject.getTasksFolder(), project.getCtmController().getUniqueSettingsId() +  "\\CustomTemplatesTree");

		Composite templatesTypeComposite = new Composite(templatesComposite, SWT.NONE);
		templatesTypeComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		templatesTypeComposite.setLayout(new GridLayout(2, false));
		((GridLayout)templatesTypeComposite.getLayout()).marginHeight = 0;
		((GridLayout)templatesTypeComposite.getLayout()).marginWidth = 0;
		
		label = new Label(templatesTypeComposite, SWT.RIGHT);
		label.setText("Templates Library:");
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Composite templatesTypeButtonsComposite = new Composite(templatesTypeComposite, SWT.NONE);
		templatesTypeButtonsComposite.setLayout(new GridLayout(2, true));
		((GridLayout)templatesTypeButtonsComposite.getLayout()).marginHeight = 0;
		((GridLayout)templatesTypeButtonsComposite.getLayout()).marginWidth = 0;
		((GridLayout)templatesTypeButtonsComposite.getLayout()).horizontalSpacing = 0;

		standardTemplatesButton = new Button(templatesTypeButtonsComposite, SWT.TOGGLE);
		standardTemplatesButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		standardTemplatesButton.setText("Standard");
		standardTemplatesButton.setSelection(selectedTemplatesLibrary.equals(STANDARD));
		
		customTemplatesButton = new Button(templatesTypeButtonsComposite, SWT.TOGGLE);
		customTemplatesButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		customTemplatesButton.setText("Custom");
		
		standardTemplatesButton.setSelection(!selectedTemplatesLibrary.equals(STANDARD));
		
		if (selectedTemplatesLibrary.equals(CUSTOM))
		{
			customTemplatesButton.setSelection(true);
			standardTemplatesButton.setSelection(false);
			stackLayout.topControl = customTemplatesTree;
			
			templatesController = customTemplatesController;
		}
		else
		{
			customTemplatesButton.setSelection(false);
			standardTemplatesButton.setSelection(true);
			stackLayout.topControl = standardTemplatesTree;
			
			templatesController = standardTemplatesController;
		}

		detailsComposite = new Composite(sash.getSashForm(), SWT.NONE);
		detailsComposite.setLayout(new GridLayout(2, false));
		
		templateImageLabel = new Label(detailsComposite, SWT.NONE);
		templateTypeLabel = new Label(detailsComposite, SWT.NONE);
		templateTypeLabel.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		templateNameLabel = new Label(detailsComposite, SWT.NONE);
		templateNameLabel.setFont(JFaceResources.getFontRegistry().getBold(JFaceResources.DEFAULT_FONT));
		templateNameLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)templateNameLabel.getLayoutData()).horizontalSpan = 2;
		
		templateDescText = new Text(detailsComposite, SWT.MULTI | SWT.READ_ONLY | SWT.WRAP | SWT.V_SCROLL);
		templateDescText.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)templateDescText.getLayoutData()).horizontalSpan = 2;
		
		sash.sashesAdded();
		
		nameText.addModifyListener(this);
		standardTemplatesButton.addSelectionListener(this);
		customTemplatesButton.addSelectionListener(this);
		standardTemplatesTree.getTreeViewer().addSelectionChangedListener(this);
		customTemplatesTree.getTreeViewer().addSelectionChangedListener(this);
		
		return control;
	}
	
	public Control createButtonBar(Composite parent)
	{
		Control c = super.createButtonBar(parent);
		selectionChanged((ControllersTree)stackLayout.topControl);
		return c;
	}

	public void okPressed()
	{
		standardTemplatesController.cleanup();
		customTemplatesController.cleanup();
		
		super.okPressed();
	}
	
	public void cancelPressed()
	{
		standardTemplatesController.cleanup();
		customTemplatesController.cleanup();

		super.cancelPressed();
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		if (event.getSource() == standardTemplatesTree.getTreeViewer())
			selectionChanged(standardTemplatesTree);
		else if (event.getSource() == customTemplatesTree.getTreeViewer())
			selectionChanged(customTemplatesTree);
	}
	
	private void selectionChanged(ControllersTree templatesTree)
	{
		CtmElement selected = (CtmElement)templatesTree.getSelectedObject();
		task = selected != null && selected instanceof CtmProjectTask ? (CtmProjectTask)selected : null;
		
		if (!userHasTyped)
		{
			if (task == null)
				name = "";
			else
			{
				if (folder instanceof CtmProjectTasksRootFolder)
				{
					CtmProjectUserFolder newTaskParent = folder.getFolderByNamePath(task.getTaskFolderNames());
					
					if (newTaskParent == null || !(newTaskParent instanceof CtmProjectTasksFolder))
						name = task.getPresentationName();
					else
						name = ((CtmProjectTasksFolder)newTaskParent).getUniqueTaskName(task.getPresentationName());
						
					//name = newTaskParent == null ? task.getPresentationName() : newTaskParent.getUniqueTaskName(task.getPresentationName(), task.getType());
				}
				else
					name = folder.getUniqueTaskName(task.getPresentationName());
			}	
			nameText.removeModifyListener(this);
			nameText.setText(name);
			nameText.addModifyListener(this);
		}

		taskFolders.clear();
		taskFolderDescs.clear();
		if (task != null)
		{
			taskFolders = task.getTaskFolderNames();
			taskFolderDescs = task.getTaskFolderDescriptions();
		}
		
		templateImageLabel.setImage(selected == null ? null : selected.getImage());
		templateTypeLabel.setText(selected == null ? "" : selected.getTypeLabel());
		templateNameLabel.setText(selected == null ? "" : selected.getPresentationName());
		templateDescText.setText(selected == null ? "" : selected.getDescription());
		
		detailsComposite.layout(true);
		
		enableFinish();
	}
	
	private void enableFinish()
	{
		Button okButton = getButton(Dialog.OK);
		if (okButton != null)
			okButton.setEnabled(task != null && name != null && !name.equals(""));
	}
	
	public CtmProjectTask getSelectedTask()
	{
		return task;
	}
	
	public String getSelectedTaskName()
	{
		return name != null && !name.equals("") ? name : (task == null ? null : task.getPresentationName());
	}
	
	public String getSelectedTaskBehaviour() throws DocumentHelperException, ScapaJapiException, TEMInvalidTestException
	{
		CtmController controller = selectedTemplatesLibrary.equals(CUSTOM) ? customTemplatesController : standardTemplatesController;
		return task == null ? null : new DocumentHelper().convertDocumentToStringNoDTD(task.getTestComponent(controller.getScapaJapiController()).getDomElement().getOwnerDocument());
	}
	
	/*
	public String getSelectedTaskDescription()
	{
		return task == null ? null : task.getDescription();
	}

	public String [] getSelectedTaskFolderNames()
	{
		return taskFolders == null ? new String[0] : taskFolders.toArray(new String[taskFolders.size()]);
	}

	public String [] getSelectedTaskFolderDescriptions()
	{
		return taskFolderDescs == null ? new String[0] : taskFolderDescs.toArray(new String[taskFolderDescs.size()]);
	}
	*/

	public void modifyText(ModifyEvent e)
	{
		name = nameText.getText();
		userHasTyped = !name.equals("");
		
		enableFinish();
	}

	public void widgetDefaultSelected(SelectionEvent e) 
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
		Object src = e.getSource();
		
		if (src == standardTemplatesButton && standardTemplatesButton.getSelection())
		{
			customTemplatesButton.setSelection(false);
			
			stackLayout.topControl = standardTemplatesTree;
			stackComposite.layout(false);
			selectionChanged(standardTemplatesTree);
			
			selectedTemplatesLibrary = STANDARD;
			
			getSettings().save();
		}
		else if (src == customTemplatesButton && customTemplatesButton.getSelection())
		{
			standardTemplatesButton.setSelection(false);
			
			stackLayout.topControl = customTemplatesTree;
			stackComposite.layout(false);
			selectionChanged(customTemplatesTree);
			
			selectedTemplatesLibrary = CUSTOM;
			
			getSettings().save();
		}
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = myUniqueSettingsFolder == null ? new NullDialogSettings() : new ScapaDialogSettings(this, myUniqueSettingsFolder + "\\TemplatesSelector")) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		selectedTemplatesLibrary = ScapaDialogSettings.get(settings, TEMPLATES, selectedTemplatesLibrary);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(TEMPLATES, selectedTemplatesLibrary);
	}
}