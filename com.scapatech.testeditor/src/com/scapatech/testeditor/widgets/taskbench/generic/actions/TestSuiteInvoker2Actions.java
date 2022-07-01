package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2Action;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2CollectiveAction;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Invoker2;

public class TestSuiteInvoker2Actions
{
	public static ArrayList getActions(TEMElement element, ScapaTreeSection section) throws TEMInvalidTestException
	{
		ArrayList actions = new ArrayList();
		
		if (element instanceof TEMTestComponentElement && !(element instanceof TEMTestComponentsContainerTest))
		{
			TEMTestComponentElement tce = (TEMTestComponentElement)element;
		
			Application application = null;
			try
			{
				application = tce.getConnector();
			}
			catch (TEMInvalidTestException e){}
			
			if (application != null)
			{
				try
				{
					for (int i=0; i<application.getInvokers2().size(); i++)
					{
						Invoker2 invoker2 = (Invoker2)application.getInvokers2().get(i);
						
						if (invoker2.isVisible())
						{
							if (!invoker2.getUINodes().isEmpty())
							{
								if (invoker2.getUINodes().contains(tce.getClass().getName()))
								{
									String n = invoker2.getClassName();
									Class c = Class.forName(n);
									
									Object o = c.newInstance();
									
									if (o instanceof Invoker2Action)
									{
										Invoker2Action action = (Invoker2Action)c.newInstance();
										action.setProperties(tce, invoker2, section);
										actions.add(action);
									}
									else if (o instanceof Invoker2CollectiveAction)
									{
										Invoker2CollectiveAction action = (Invoker2CollectiveAction)c.newInstance();
										action.setProperties(tce, invoker2, section);
										actions.add(action);
									}
								}
							}
						}
			        }
				}
		        catch (java.lang.ClassNotFoundException e)
		        {
		        	throw new TEMInvalidTestException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		        }
		        catch (java.lang.InstantiationException e)
		        {
		        	throw new TEMInvalidTestException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		        }
		        catch (java.lang.IllegalAccessException e)
		        {
		        	throw new TEMInvalidTestException(e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
				}
			}
		}
		
		return actions;
	}
}
