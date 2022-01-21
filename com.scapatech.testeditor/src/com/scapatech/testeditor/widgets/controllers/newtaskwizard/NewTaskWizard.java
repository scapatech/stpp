package com.scapatech.testeditor.widgets.controllers.newtaskwizard;

import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.Wizard;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;

public class NewTaskWizard extends Wizard
{
	public static String TYPE_SELECTION_PAGE 		= "TYPE_SELECTION_PAGE";
	public static String CONNECTOR_SELECTION_PAGE	= "CONNECTOR_SELECTION_PAGE";
	public static String NEW_TASK_FILE_PAGE 		= "NEW_TASK_FILE_PAGE";
	public static String OPEN_TASK_FILE_PAGE 		= "OPEN_TASK_FILE_PAGE";
	public static String IMPORT_TASK_FILE_PAGE 		= "IMPORT_TASK_FILE_PAGE";
	public static String TEMPLATE_SELECTION_PAGE 	= "TEMPLATE_SELECTION_PAGE";
	public static String CAPTURE_PAGE 				= "CAPTURE_PAGE";
	public static String GUI_SELECTION_PAGE			= "GUI_SELECTION_PAGE";
	public static String NAME_DESCRIPTION_PAGE		= "NAME_DESCRIPTION_PAGE";
	
	IWizardPage [] pages = new IWizardPage[9];
	
	ScapaJapiController controller;
	CtmProject project;
	
	IWizardPage taskPage;
	
	String task;
	String taskName;
	String taskDesc;
	String taskType;
	int taskEditorHint;
	
	public NewTaskWizard(CtmProject project)
	{
		super();
		
		this.project = project;
		
		setWindowTitle("New Task");
		
		setDefaultPageImageDescriptor(TestEditorPlugin.img.getImageDescriptor(TestEditorImageManager.IMG_SCAPA_TECHNOLOGIES_LOGO));

		pages[0] = new TypeSelectionPage(TYPE_SELECTION_PAGE);
		pages[0].setTitle("Task Creation Method");
		pages[0].setDescription("Choose whether to create a new Task based on an existing template, create an empty one, or import one.");
		
		pages[1] = new ConnectorSelectionPage(CONNECTOR_SELECTION_PAGE);
		pages[1].setDescription("Specify an Application (SUT) Connector");

		pages[2] = new NewFilePage(NEW_TASK_FILE_PAGE);
		pages[2].setDescription("Specify a new .task file to create");
		
		pages[3] = new FileSelectionPage(OPEN_TASK_FILE_PAGE);
		pages[3].setDescription("Select an existing .task file to reference");
		
		pages[4] = new FileSelectionPage(IMPORT_TASK_FILE_PAGE);
		pages[4].setDescription("Select an existing .task file to import");
		
		pages[5] = new TemplateSelectionPage(TEMPLATE_SELECTION_PAGE, project);
		pages[5].setTitle("Select a sample Task");
		pages[5].setDescription("The new Task will be created as an exact copy of the selected sample Task.");

		pages[6] = new CapturePage(CAPTURE_PAGE);
		pages[6].setDescription("Capture TestComponent");

		pages[7] = new GraphicalToolSelectionPage(GUI_SELECTION_PAGE);
		pages[7].setDescription("Create TestComponent");

		pages[8] = new NameDescriptionPage(NAME_DESCRIPTION_PAGE);
		pages[8].setTitle("Name the Task");
		pages[8].setDescription("A meaningful name and concise description will make Task management easier.");
	}
	
	public void addPages()
	{
		super.addPages();
		
		for (int i=0; i<pages.length; i++)
			addPage(pages[i]);
	}
	
	public ScapaJapiController getController()
	{
		return controller;
	}
	
	public IWizardPage getStartingPage()
	{
		return getPage(TYPE_SELECTION_PAGE);
	}
	
	public IWizardPage getNextPage(IWizardPage page)
	{
		String name = page.getName();
		
		if (	name.equals(CONNECTOR_SELECTION_PAGE)
			|| 	name.equals(NEW_TASK_FILE_PAGE)
			|| 	name.equals(OPEN_TASK_FILE_PAGE)
			|| 	name.equals(IMPORT_TASK_FILE_PAGE)
			|| 	name.equals(TEMPLATE_SELECTION_PAGE))
		{
			taskPage = page;
			
			NameDescriptionPage namePage = ((NameDescriptionPage)getPage(NAME_DESCRIPTION_PAGE));
			
			if (name.equals(TEMPLATE_SELECTION_PAGE))
				namePage.setNameAndDescription(((TemplateSelectionPage)page).getTaskName(), ((TemplateSelectionPage)page).getTaskDescription());	
			
			return namePage;
		}
		else
			return super.getNextPage(page);
	}
	
	public IWizardPage getPreviousPage(IWizardPage page)
	{
		String name = page.getName();
		
		if (	name.equals(CONNECTOR_SELECTION_PAGE)
			|| 	name.equals(NEW_TASK_FILE_PAGE)
			|| 	name.equals(OPEN_TASK_FILE_PAGE)
			|| 	name.equals(IMPORT_TASK_FILE_PAGE))
			return getPage(NewTaskWizard.TYPE_SELECTION_PAGE);
		else if (name.equals(TEMPLATE_SELECTION_PAGE))
			return null;
		else
			return super.getPreviousPage(page);
	}

	public boolean canFinish()
	{
		if (taskPage != null && taskPage.canFlipToNextPage())
		{
			NameDescriptionPage nameDescPage = (NameDescriptionPage)getPage(NAME_DESCRIPTION_PAGE);
			IWizardPage currentPage = getContainer().getCurrentPage();
			
			if (currentPage == nameDescPage)
			{
				return !nameDescPage.getTaskName().equals("");
			}
			/*else if (currentPage == getPage(TEMPLATE_SELECTION_PAGE))
			{
				return ((TemplateSelectionPage)currentPage).canFlipToNextPage();
			}*/
		}
		
		return false;
	}

	public boolean performFinish()
	{
		boolean done = false;
		
		try
		{
			taskType = "SCN";
			
			IWizardPage currentPage = getContainer().getCurrentPage();
	
			if (currentPage == getPage(NAME_DESCRIPTION_PAGE))
			{
				taskName = ((NameDescriptionPage)currentPage).getTaskName();
				taskDesc = ((NameDescriptionPage)currentPage).getTaskDescription();
			}
			else if (currentPage == getPage(TEMPLATE_SELECTION_PAGE))
			{
				taskName = ((TemplateSelectionPage)currentPage).getTaskName();
				taskDesc = ((TemplateSelectionPage)currentPage).getTaskDescription();
			}
			
			if (taskPage == getPage(TEMPLATE_SELECTION_PAGE))
			{
				task = ((TemplateSelectionPage)taskPage).getTask();
				taskType = ((TemplateSelectionPage)taskPage).getTaskType();
				taskEditorHint = ((TemplateSelectionPage)taskPage).getTaskEditorHint();
			}
			else if (taskPage == getPage(CONNECTOR_SELECTION_PAGE))
				task = ((ConnectorSelectionPage)taskPage).getTask();
			else if (taskPage == getPage(NEW_TASK_FILE_PAGE))
				task = ((NewFilePage)taskPage).getTaskFilePath();
			else if (taskPage == getPage(IMPORT_TASK_FILE_PAGE))
				task = ((FileSelectionPage)taskPage).getTaskFilePath();

			done = true;
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		((TemplateSelectionPage)getPage(TEMPLATE_SELECTION_PAGE)).disconnectSampleWorkspace();
		
		return done;
	}
	
	public boolean performCancel()
	{
		((TemplateSelectionPage)getPage(TEMPLATE_SELECTION_PAGE)).disconnectSampleWorkspace();
		
		return super.performCancel();
	}

	public String getTask()
	{
		return task;
	}
	
	public String getTaskName()
	{
		return taskName;
	}
	
	public String getTaskDesc()
	{
		return taskDesc;
	}
	
	public String getTaskType()
	{
		return taskType;
	}

	public int getTaskEditorHint()
	{
		return taskEditorHint;
	}

}
