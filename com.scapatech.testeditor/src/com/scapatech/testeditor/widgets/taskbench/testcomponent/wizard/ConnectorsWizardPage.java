package com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.widgets.ConnectorsList;

public class ConnectorsWizardPage extends WizardPage
{
	ConnectorsList list;
	
	public ConnectorsWizardPage(String pageName)
	{
		super(pageName);
		TestEditorPlugin.DBG.info("Connectors Wizard constructor");
	}

	public void createControl(Composite parent)
	{
		TestEditorPlugin.DBG.info("Creating Connectors Wizard control");
		
		list = new ConnectorsList(parent);
		
		setControl(list);
	}
	
	public String getTask()
	{
		return list.getTask();
	}
	
	public String getApplicationName()
	{
		return list.getApplicationName();
	}
}
