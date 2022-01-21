package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.Wizard;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.tasks.CtmTask;

public class NewTestComponentWizard extends Wizard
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
	
	String testComponent;
	String testComponentName;
	String testComponentDesc;
	String templatePath;
	boolean embedded;
	
	String creationName;
	
	CtmTask ctmTask;
	
	public NewTestComponentWizard(CtmTask ctmTask) throws ScapaJapiException
	{
		this(ctmTask.getScapaJapiController());
		
		this.ctmTask = ctmTask;
	}
	
	public NewTestComponentWizard(ScapaJapiController controller)
	{
		super();
		
		this.controller = controller;
		
		setWindowTitle("New Component");
		
		setDefaultPageImageDescriptor(TestEditorPlugin.img.getImageDescriptor(TestEditorImageManager.IMG_SCAPA_TECHNOLOGIES_LOGO));

		pages[0] = new TypeSelectionPage(TYPE_SELECTION_PAGE);
		pages[0].setDescription("Choose Test Component creation method");
		
		pages[1] = new ConnectorSelectionPage(CONNECTOR_SELECTION_PAGE);
		pages[1].setDescription("Specify an Application (SUT) Connector");

		pages[2] = new NewFilePage(NEW_TASK_FILE_PAGE);
		pages[2].setDescription("Specify a new .task file to create");
		
		pages[3] = new FileSelectionPage(OPEN_TASK_FILE_PAGE);
		pages[3].setDescription("Select an existing .task file to reference");
		
		pages[4] = new FileSelectionPage(IMPORT_TASK_FILE_PAGE);
		pages[4].setDescription("Select an existing .task file to import");
		
		pages[5] = new TestComponentTemplateSelectionPage(TEMPLATE_SELECTION_PAGE);
		pages[5].setDescription("Select a Scapa TestComponent Template");

		pages[6] = new CapturePage(CAPTURE_PAGE);
		pages[6].setDescription("Capture TestComponent");

		pages[7] = new GraphicalToolSelectionPage(GUI_SELECTION_PAGE);
		pages[7].setDescription("Create TestComponent");

		pages[8] = new NameDescriptionPage(NAME_DESCRIPTION_PAGE);
		pages[8].setDescription("Name TestComponent");
	}
	
	public void addPages()
	{
		super.addPages();
		
		for (int i=0; i<pages.length; i++)
			addPage(pages[i]);
	}
	
	public void setCreationName(String name)
	{
		creationName = name;
	}
	
	public ScapaJapiController getController()
	{
		return controller;
	}
	
	public IWizardPage getStartingPage()
	{
		return getPage(ctmTask == null ? TYPE_SELECTION_PAGE : CONNECTOR_SELECTION_PAGE);
	}
	
	public IWizardPage getNextPage(IWizardPage page)
	{
		String name = page.getName();
		
		if (	name.equals(CONNECTOR_SELECTION_PAGE)
			|| 	name.equals(NEW_TASK_FILE_PAGE)
			|| 	name.equals(OPEN_TASK_FILE_PAGE)
			|| 	name.equals(IMPORT_TASK_FILE_PAGE)
			|| 	name.equals(TEMPLATE_SELECTION_PAGE))
			return creationName == null ? getPage(NewTestComponentWizard.NAME_DESCRIPTION_PAGE) : null;
		else
			return super.getNextPage(page);
	}

	public boolean canFinish()
	{
		if (creationName == null)
			return getContainer().getCurrentPage() == getPage(NAME_DESCRIPTION_PAGE);
		else
			return getContainer().getCurrentPage() != getPage(TYPE_SELECTION_PAGE);
	}

	public boolean performFinish()
	{
		boolean done = true;
		
		testComponentName = creationName;
		testComponentDesc = "";

		if (testComponentName == null)
		{
			testComponentName = ((NameDescriptionPage)getPage(NAME_DESCRIPTION_PAGE)).getTaskName();
			testComponentDesc = ((NameDescriptionPage)getPage(NAME_DESCRIPTION_PAGE)).getTaskDescription();
		}

		embedded = true;
		templatePath = null;
		
		try
		{
			switch (((TypeSelectionPage)getPage(TYPE_SELECTION_PAGE)).getSelectedIndex())
			{
				case TypeSelectionPage.TASK_NEW_EMPTY:
					testComponent = ((ConnectorSelectionPage)getPage(CONNECTOR_SELECTION_PAGE)).getTask();
					break;
				case TypeSelectionPage.TASK_FILE_NEW:
					testComponent = ((NewFilePage)getPage(NEW_TASK_FILE_PAGE)).getTaskFilePath();
					embedded = false;
					break;
				case TypeSelectionPage.TASK_FILE_OPEN:
					testComponent = ((FileSelectionPage)getPage(OPEN_TASK_FILE_PAGE)).getTaskFilePath();
					embedded = false;
					break;
				case TypeSelectionPage.TASK_FILE_IMPORT:
					testComponent = ((FileSelectionPage)getPage(IMPORT_TASK_FILE_PAGE)).getTaskFilePath();
					break;
				case TypeSelectionPage.TASK_TEMPLATE:
					testComponent = ((TestComponentTemplateSelectionPage)getPage(TEMPLATE_SELECTION_PAGE)).getTask();
					templatePath = ((TestComponentTemplateSelectionPage)getPage(TEMPLATE_SELECTION_PAGE)).getTemplatePath();
					break;
				case TypeSelectionPage.TASK_CAPTURE:
					break;
				case TypeSelectionPage.TASK_TOOL:
					break;
				default:
					done = false;
			}
		}
		catch (Exception e)
		{
			done = false;
			e.printStackTrace();
		}
		return done;
	}
	
	public String getTestComponent()
	{
		return testComponent;
	}
	
	public String getTestComponentName()
	{
		return testComponentName;
	}
	
	public String getTestComponentDesc()
	{
		return testComponentDesc;
	}
	
	public String getTemplatePath()
	{
		return templatePath;
	}
	
	public boolean getEmbedded()
	{
		return embedded;
	}
	
	public boolean getStppdb()
	{
		return ctmTask != null;
	}
}
