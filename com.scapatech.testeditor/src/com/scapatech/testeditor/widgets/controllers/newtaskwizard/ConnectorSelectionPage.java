package com.scapatech.testeditor.widgets.controllers.newtaskwizard;

import org.eclipse.jface.wizard.IWizardPage;

import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.ConnectorsWizardPage;
import com.scapatech.utils.HexData;

public class ConnectorSelectionPage extends ConnectorsWizardPage
{
	protected ConnectorSelectionPage(String pageName)
	{
		super(pageName);
	}

	public IWizardPage getNextPage()
	{
		return getWizard().getNextPage(this);
	}
	
	public String getTask()
	{
		return super.getTask();
	}
	
	public String getTaskName()
	{
		return "Empty " + getApplicationName() + " Task";
	}

	public String getTaskDescription()
	{
		return "An empty " + getApplicationName() + " Task";
	}
}
