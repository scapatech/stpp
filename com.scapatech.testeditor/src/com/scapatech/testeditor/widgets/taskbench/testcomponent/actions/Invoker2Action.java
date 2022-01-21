package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.jface.resource.ImageDescriptor;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Invoker2;

public class Invoker2Action extends TestSuiteElementAction
{
	public void setProperties(TEMTestComponentElement element, Invoker2 invoker2, ScapaTreeSection section) throws TEMInvalidTestException
	{
		this.section = section;
		testSuiteElement = element;

		setText(ConnectorLabels.getInvoker2Name(element, invoker2.getName()));
		setToolTipText(ConnectorLabels.getInvoker2Description(element, invoker2.getName()));

		try
		{
			String nlsKey = element.getConnector().getShortName() + "." + Utilities.removeSpaces(invoker2.getName());
			String nlsDescription = TestEditorPlugin.getString(nlsKey);
			
			if (!nlsDescription.equals(nlsKey))
			{
				setText(nlsDescription);
			}

			nlsKey = element.getConnector().getShortName() + "." + Utilities.removeSpaces(invoker2.getName()) + ".describe";
			nlsDescription = TestEditorPlugin.getString(nlsKey);
			
			if (!nlsDescription.equals(nlsKey))
			{
				setToolTipText(nlsDescription);
			}
		}
		catch (TEMInvalidTestException e){}


		try
		{
			setImageDescriptor(ImageDescriptor.createFromURL(new URL(TestEditorPlugin.getDefault().getBundle().getEntry("/"), "applications/" + element.getUsecase().getApplicationName() + "/" + invoker2.getImage())));
		}
		catch (MalformedURLException e)
		{
			TestEditorPlugin.DBG.error("Invoker2Action constructor caught " + e);
			TestEditorPlugin.DBG.logVisibleError(e,"Invoker2Action constructor caught " + e,false);
		}
	}
}
