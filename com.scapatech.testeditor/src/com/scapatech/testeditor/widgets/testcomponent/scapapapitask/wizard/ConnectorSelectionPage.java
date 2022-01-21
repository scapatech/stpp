package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.ConnectorsWizardPage;
import com.scapatech.utils.HexData;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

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
		return HexData.stringToHexString(super.getTask());
	}
}
