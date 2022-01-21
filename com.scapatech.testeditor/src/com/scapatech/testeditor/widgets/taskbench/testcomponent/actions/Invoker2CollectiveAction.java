package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;


import java.net.MalformedURLException;
import java.net.URL;

import org.eclipse.jface.resource.ImageDescriptor;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementCollectiveAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.utils.application.Invoker2;

public class Invoker2CollectiveAction extends TestSuiteElementCollectiveAction
{
	public void setProperties(TEMTestComponentElement element, Invoker2 invoker2, ScapaTreeSection section) throws TEMInvalidTestException
	{
		this.section = section;
		testSuiteElement = element;

		setText(ConnectorLabels.getInvoker2Name(element, invoker2.getName()));
		setToolTipText(ConnectorLabels.getInvoker2Description(element, invoker2.getName()));

		try
		{
			setImageDescriptor(ImageDescriptor.createFromURL(new URL(TestEditorPlugin.getDefault().getBundle().getEntry("/"), "applications/" + element.getUsecase().getApplicationName() + "/" + invoker2.getImage())));
		}
		catch (MalformedURLException e)
		{
			TestEditorPlugin.DBG.error("Invoker2Action constructor caught " + e);
			TestEditorPlugin.DBG.logVisibleError(e,"Invoker2Action constructor caught " + e,false);
		}
		
		addTestSuiteElement(element);
	}
}
