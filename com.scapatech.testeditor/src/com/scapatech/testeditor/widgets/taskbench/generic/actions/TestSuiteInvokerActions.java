package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.io.File;
import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.InvokerAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration.InvokerConfigAction;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Invoker;
import com.scapatech.utils.application.SubInvoker;
import com.scapatech.utils.document.DocumentHelper;

public class TestSuiteInvokerActions
{
	public static ArrayList getActions(TEMElement element, ScapaTreeSection section)
	{
		ArrayList actions = new ArrayList();
		
		if (element instanceof TEMTestComponent)
		{
			TEMTestComponent tc = (TEMTestComponent)element;
			
			try
			{
				/*
				// There may be a 'presentation' connector whose application.xml, and application.cfg files may contain overriding default parameter values for particular invokers.
				Application presentationConnector = tc.getPresentationConnector();
				
				ArrayList presentationConnectorInvokers = null;
				NodeList presentationConfigurationSettings = null;
			
				if (!presentationConnector.getApplicationName().equals(tc.getApplicationName()))
				{
					presentationConnectorInvokers = presentationConnector.getInvokers();
				
					String applicationsDirectoryName = Utilities.stdPath("applications");
				
					String applicationCFGFilePath = applicationsDirectoryName + File.separator + presentationConnector.getApplicationName() + File.separator + "application.cfg";
				
					if (new File(applicationCFGFilePath).exists())
					{
						Document doc = new DocumentHelper().fetchDocument(applicationCFGFilePath, false);
					
						if (doc != null && doc.getDocumentElement().getTagName().equals("cfg"))
						{
							NodeList invokers = doc.getElementsByTagName("invokers");
							
							if (invokers.getLength() > 0)
								presentationConfigurationSettings = ((Element)invokers.item(0)).getElementsByTagName("setting");
						}
					}
				}
				*/
			
				for (int i=0; i<tc.getConnector().getInvokers().size(); i++)
				{
					Invoker invoker = ((Invoker)tc.getConnector().getInvokers().get(i)).clone();
					
					/*
					if (!presentationConnector.getApplicationName().equals(tc.getApplicationName()))
					{
						for (int sii=0; sii<invoker.getSubInvokers().size(); sii++)
						{
							SubInvoker subInvoker = (SubInvoker)invoker.getSubInvokers().get(sii);
							
							if (presentationConnectorInvokers != null)
							{
								boolean found = false;
								
								for (int j=0; j<presentationConnectorInvokers.size() && !found; j++)
								{
									Invoker presentationInvoker = (Invoker)presentationConnectorInvokers.get(j);
									
									if (presentationInvoker.getSubInvokers().size() == 1)
									{
										SubInvoker presentationSubInvoker = (SubInvoker)presentationInvoker.getSubInvokers().get(0);
										
										if (presentationSubInvoker.getInvokeClass().equals(subInvoker.getInvokeClass()))
										{
											subInvoker.setParameters(presentationSubInvoker.getParameters());
										}
									}
								}
							}
							
							if (presentationConfigurationSettings != null)
							{
								boolean found = false;
								
								for (int j=0; j<presentationConfigurationSettings.getLength() && !found; j++)
								{
									Element presentationSetting = (Element)presentationConfigurationSettings.item(j);
									
									if (presentationSetting.getAttribute("name").equals(subInvoker.getInvokeClass()))
									{
										ArrayList paramStrings = new ArrayList();
										
										//boolean enabled = Boolean.valueOf(presentationSetting.getAttribute("enabled")).booleanValue();
											
										NodeList parLs = presentationSetting.getElementsByTagName("parameter");
										for (int k=0; k<parLs.getLength(); k++)
										{
											Element parameter = (Element)parLs.item(k);
											if (Boolean.valueOf(parameter.getAttribute("enabled")).booleanValue())
												paramStrings.add(DocumentHelper.getFirstTextValue(parameter));
										}
										
										subInvoker.setParameters((String[])paramStrings.toArray(new String[paramStrings.size()]));
									}
								}
							}
						}
					}
					*/
					
					if (invoker.isVisible())
						actions.add(new InvokerAction(tc, invoker, section));
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}

			actions.add(new InvokerConfigAction(tc, section));
		}
		
		return actions;
	}
}
