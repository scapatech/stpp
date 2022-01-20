package com.scapatech.web.mediator;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.mediator.Displayer;
import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.sun.xml.tree.XmlDocument;

public class WebHostMediatorInvokerAssistant
{
	public static void mediateHosts(boolean keep, WebMediatorInvoker invoker, DomCentral domCentral, Displayer displayer, String [] parameters) throws MediatorDomException
	{
		displayer.setStatus(WebMediatorPresentationStrings.get(keep?"HTTP_RES_MED_TER_IVK_DISP_KEEP_SEL_WEBHOST_RES":"HTTP_RES_MED_TER_IVK_DISP_RMV_SEL_WEBHOST_RES"));
		
		if(domCentral != null)
		{
			boolean usecaseUpdated = false;
			
			domCentral.requestLock(invoker);
			
			displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_START_PROC"));						
			
			if(parameters != null)
			{
			    if(parameters.length > 0)
			    {
			    	displayer.setStatus((keep?"Keeping only":"Removing all") + " web calls to host" + (parameters.length == 1?"":"s") + ":[" + getHostsString(parameters) + "]");
			    	
			    	try
			        {
			        	Document usecase = domCentral.getUsecase(invoker);
			        			
						TEMTestComponentsContainerTest tmpTest = new TEMTestComponentsContainerTest();
						TEMTestComponent testComponent = new TEMTestComponent(tmpTest);
						testComponent.setDomElement(usecase.getDocumentElement());
						tmpTest.addChild(testComponent);
						
						ArrayList allKids = testComponent.getExecute().getAllChildren();
		
						ArrayList<TEMApiCall> removees = new ArrayList<TEMApiCall>();
						
						for (int i=0; i<allKids.size(); i++)
						{
							if (allKids.get(i) instanceof TEMApiCall)
							{
								TEMApiCall call = (TEMApiCall)allKids.get(i);
								
								String host = getHost(call);
								
								if (host != null)
								{
									boolean matched = false;
									
									for(int j=0; j<parameters.length && !matched; j++)
										matched = host.equalsIgnoreCase(parameters[j]);
									
									if (matched)
								    {
								        if (!keep)
								        	removees.add(call);
								    }
									else
									{
										if (keep)
											removees.add(call);
									}
								}
							}
						}
						
						if (removees.size() > 0)
						{
							for (int i=0; i<removees.size(); i++)
							{
								TEMApiCall call = removees.get(i);
								((TEMExecuteSection)call.getParent()).removeChild(call);
								displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_REMOVE_WEBHOST", new String[]{getDescription(call)}));
							}
							
							NodeList execute_DOM_list = usecase.getDocumentElement().getElementsByTagName("execute");					
							if(execute_DOM_list.getLength() > 0)
							{
								Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);
								usecase.getDocumentElement().removeChild(execute_DOM);
								
								NodeList updated_execute_DOM_list = testComponent.getDomElement().getElementsByTagName("execute");//$NON-NLS-1$						
								
								if(updated_execute_DOM_list.getLength() > 0)
								{
									org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);
									
									((XmlDocument)usecase).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());
									
									usecase.getDocumentElement().appendChild(updated_execute_DOM);
																												
									displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_COMPL_PROC"));
	
									usecaseUpdated = true;		 		 				
								}
								else
									throw new MediatorDomException(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_HTTP_EXEC_EL"));
							}
							else
								throw new MediatorDomException(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_HTTP_EXEC_EL"));
						}
						else
							displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_ZER_RES_WEBHOST"));
			        }
			        catch (Exception e)
			        {
			        	throw new MediatorDomException(e.getClass().getName() + "(" + e.getMessage() + ")");
			        }
			    }
			    else
					displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_ZER_PAR_WEBHOST"));
			}
			else
				throw (new MediatorDomException(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_NUL_PAR")));
			
			if (usecaseUpdated)
			{
				domCentral.setChanged(true);
				domCentral.releaseLockWithUpdate(invoker);
			}
			else
				domCentral.releaseLockWithoutUpdate(invoker);
		}
		else
			throw new MediatorDomException(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_DOM_NOT_SET"));
	}
	
	private static String getHost(TEMApiCall call)
	{
		String proc = call.getProcedure();
		
		if (WebMediatorInvoker.isWebCall(proc))
			return ((TEMData)call.getDatas().get(2)).getIn().getValue();
		else if (proc.equals("webSetCookie"))
			return ((TEMData)call.getDatas().get(1)).getIn().getValue();
		else
			return null;
	}
	
	private static String getDescription(TEMApiCall call)
	{
		String proc = call.getProcedure();
		
		if (WebMediatorInvoker.isWebCall(proc))
			return proc + " " + ((TEMData)call.getDatas().get(1)).getIn().getValue() + " - Host:[" + getHost(call) + "] - Resource:[" + ((TEMData)call.getDatas().get(7)).getIn().getValue() + "]";
		else if (proc.equals("webSetCookie"))
			return proc + " - Host:[" + getHost(call) + "] - Cookie:[" + ((TEMData)call.getDatas().get(3)).getIn().getValue() + "=" + ((TEMData)call.getDatas().get(4)).getIn().getValue() + "]";
		else
			return proc;
	}
	
	private static String getHostsString(String [] parameters)
	{
		StringBuffer buffy = new StringBuffer();
		
		for (int i=0; i<parameters.length; i++)
			buffy.append((i==0?"":", ") + parameters[i]);
		
		return buffy.toString();
	}
}
