package com.scapatech.testeditor.widgets.controllers.newtaskwizard;

import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersBrowser;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.utils.document.DocumentHelper;

public class TemplateSelectionPage extends WizardPage implements ISelectionChangedListener
{
	ControllersBrowser browser;
	CtmProject project;
	
	CtmController controller;
	
	protected TemplateSelectionPage(String pageName, CtmProject project)
	{
		super(pageName);
		this.project = project;
	}

	public void createControl(Composite parent)
	{
		// Our control (a ControllersBrowser) will present just the Tasks folder of the installed ScapaSampleTasks project database.
		// To do this we create a new Controllers tree model, differently configured than the main Controllers tree model, and containing a 
		// single new Controller connection (to the Project's current Controller), and finally present that model in the ControllersBrowser.

		// First get current Project's Controller
		CtmController projectController = project.getCtmController();

		// Next create the new Controllers tree model
		CtmControllers controllers = new CtmControllers(CtmControllers.EDIT_MODE, new short[]{CtmControllerSpecialFolder.STANDARD_TEMPLATES}, true);
		controller = new CtmController(controllers, projectController.getHost(), projectController.getPort());
		controllers.addController(controller);
		
		// Next find the ScapaSampleTasks project (there's only 1 project in sample workspace at the moment).
		CtmProject project = (CtmProject)controller.getChildElement(0).getChildElement(0);

		// Finally create our control
		setControl(browser = new ControllersBrowser(parent, controllers, project.getTasksFolder(), "SampleTasksTree"));
		
		// We listen for selection changes in the ControllersBrowser so we can refresh the Wizard buttons.
		browser.getSelectionProvider().addSelectionChangedListener(this);
	}
	
	public IWizardPage getNextPage()
	{
		return getWizard().getNextPage(this);
	}
	
	public boolean canFlipToNextPage()
	{
		return browser.getSelected() instanceof CtmProjectTask;
	}
	
	public String getTask() throws ScapaJapiException
	{
		CtmElement selected = browser.getSelected();
		
		if (selected != null && selected instanceof CtmProjectTask)
		{
			try
			{
				return new DocumentHelper().convertDocumentToStringNoDTD(((CtmProjectTask)selected).getTestComponent(controller.getScapaJapiController()).getDomElement().getOwnerDocument());
			}
			catch (Exception e)
			{
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Failed to get Task xml from " + selected.getClass().getSimpleName(), e);
			}
		}
		
		return null;
	}
	
	public String getTaskName()
	{
		CtmElement selected = browser.getSelected();
		
		if (selected != null && selected instanceof CtmProjectTask)
			return ((CtmProjectTask)selected).getPresentationName();
		
		return null;
	}
	
	public String getTaskDescription()
	{
		CtmElement selected = browser.getSelected();
		
		if (selected != null && selected instanceof CtmProjectTask)
			return ((CtmProjectTask)selected).getDescription();
		
		return null;
	}
	
	public String getTaskType()
	{
		CtmElement selected = browser.getSelected();
		
		if (selected != null && selected instanceof CtmProjectTask)
			return ((CtmProjectTask)selected).getFullTypePath();
		
		return "";
	}
	
	public int getTaskEditorHint()
	{
		CtmElement selected = browser.getSelected();
		
		if (selected != null && selected instanceof CtmProjectTask)
			return ((CtmProjectTask)selected).getHint();
		
		return 0;
	}

	public void selectionChanged(SelectionChangedEvent event)
	{
		setPageComplete(true);	// Trigger refresh of the main Wizard buttons.
	}
	
	public void disconnectSampleWorkspace()
	{
		if (controller != null)
			controller.cleanup();	// Cleaning-up (disconnecting) the controller model should cause our (tmpController) sample_workspace Controller (thread) to self-terminate cleanly.
	}
}
