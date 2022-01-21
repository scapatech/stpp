package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersBrowser;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.utils.HexData;

public class TestComponentTemplateSelectionPage extends WizardPage
{
	ControllersBrowser browser;
	
	protected TestComponentTemplateSelectionPage(String pageName)
	{
		super(pageName);
	}

	public void createControl(Composite parent)
	{
		setControl(browser = new ControllersBrowser(parent, new CtmControllers(CtmControllers.EDIT_MODE, new short[]{CtmControllerSpecialFolder.TASKS}, true), null, getClass().getSimpleName()));
	}
	
	public IWizardPage getNextPage()
	{
		return getWizard().getNextPage(this);
	}
	
	public String getTask() throws ScapaJapiException
	{
		return HexData.stringToHexString(getScapaController().getTask(getTemplatePath()));
	}
	
	public String getTemplatePath()
	{
		if (browser != null)
		{
			CtmElement selected = browser.getSelected();
		
			if (selected != null && selected instanceof CtmFile)
				return ((CtmFile)selected).getSpecialFolderRelativePath();
		}		
		return null;
	}
	
	private ScapaJapiController getScapaController() throws ScapaJapiException
	{
		return ((NewTestComponentWizard)getWizard()).getController();
	}
}
