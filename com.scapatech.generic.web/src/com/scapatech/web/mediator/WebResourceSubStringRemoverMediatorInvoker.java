package com.scapatech.web.mediator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

public final class WebResourceSubStringRemoverMediatorInvoker extends WebMediatorInvoker
{
	private Document 		usecase = null;
	private XMLDoc 			sdomUsecase = null;
	private List			substringsToMatch = null;
	private HashMap			callsToRemove = null;
	private Element 		executeNode = null;
		
	public WebResourceSubStringRemoverMediatorInvoker(){}
	
	public final void execute() throws MediatorDomException, MediatorAbandonException
	{
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_RMV_SEL_SUBSTRING_RES"));		
		
		if(domCentral == null)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}
		
		domCentral.requestLock(this);
				
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_START_PROC"));						
		
		substringsToMatch = (List)new ArrayList();
		callsToRemove = new HashMap();
		
		// Put the parameters in the resources list.
		if(parameters == null)
		{
		    String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_NUL_PAR");
			throw (new MediatorDomException(err_msg));
		}
		else
		{
		    if(!(parameters.length > 0))
		    {
				displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_ZER_PAR_SUBSTRING"));
				domCentral.releaseLockWithoutUpdate(this);
				
				return;
		    }
		    else
		    {
		        for(int a=0; a<parameters.length; ++a)
		        {
		            substringsToMatch.add(parameters[a]);
		        }		        
		    }
		}
		
		try
		{
		    //original DOM.
			//get the DOM.
			usecase = domCentral.getUsecase(this);						
			
			//at this point we will convert our DOM usecase (m_w3c_DOM) in an 
			//instance of SDOM; all references to the usecase and its elements
			//our now referencing SDOM instances.
			//NOTE: that the application Document remains a DOM instance.
			try 
			{
			    //original SDOM.
			    //got the SDOM.
			    //all changes will be done on the SDOM and then converted back to a DOM.
				sdomUsecase = DOMConverter.convert_From_DOM_To_SDOM(usecase);				
			}
			catch(DOMConverterException dce) 
			{				
				throw (new MediatorDomException(dce.getMessage()));
			}						
															
			//get the "<execute>" node.
			List execute_list = sdomUsecase.getElementsByTagName("execute");//$NON-NLS-1$			
			if(execute_list == null)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_CANT_FIND_EXEC");
				throw (new MediatorDomException(err_msg));
			}			
			if(execute_list.size() != 1)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_INCOR_NO_EXEC");
				throw (new MediatorDomException(err_msg));
			}
			
			executeNode = (Element)execute_list.get(0);					
			if(executeNode.hasChildren())
			{
			    List call_list = executeNode.getElementsByTagName("call");//$NON-NLS-1$			    
			    if(call_list != null)
			    {
			        for(int a=0; a<call_list.size(); ++a)
			        {
			        	Element call_node = (Element)call_list.get(a);
			        	Attribute proc_attr = call_node.getAttribute("procedure");//$NON-NLS-1$			        	
			        	if(proc_attr == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_CALL_NULL_PROC");
							throw (new MediatorDomException(err_msg));
			            }
			        	
			        	String call_name_str = proc_attr.getValue();
			        	if(call_name_str == null)
	        	        {
	        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_CALL_NO_PROC");
		        	        throw (new MediatorDomException(err_msg));
						}
						if(call_name_str.equals(""))//$NON-NLS-1$
	        	        {
	        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_CALL_NO_PROC");
		        	        throw (new MediatorDomException(err_msg));
						}
			        	
						if(call_node.hasChildren() && isDirectWebCall(call_name_str))//$NON-NLS-1$
						{
							int resourceArgIndex = 7;
						
			        	    List dataList = call_node.getElementsByTagName("data");//$NON-NLS-1$			        	    
			        	
			        	    if(dataList != null)
			        	    {
			        	        if(!(dataList.size() >= (resourceArgIndex + 1)))
			        	        {
			        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_INCOR_NO_DATA");
									throw (new MediatorDomException(err_msg));
			        	    	}
			        	        					        	        
			        	        Element resourceDataElement = (Element)dataList.get(resourceArgIndex);
		        	            
		        	            if(resourceDataElement.hasChildren())
		        	            {
		        	                List resourceDataChildren = resourceDataElement.getElementsByTagName("in");//$NON-NLS-1$		        	                
		        	                if(resourceDataChildren != null)
		        	                {
		        	                    if(resourceDataChildren.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }		        	                    
		        	                    
	        	                        Element resourceInElement = (Element)((Element)resourceDataChildren.get(0)).clone();					   
	        	                        
										//remove any nested strings.	        	                        
	        	                        domCentral.removeNestedStrings(resourceInElement, true);
        	                        
	        	                        if(resourceInElement.hasValue() && !resourceInElement.hasChildren())
	        	                        {
	        	                            ElmtVal resourceValue = resourceInElement.getElmtVal();	        	                            
	        	                            if(resourceValue == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}
	        	                            
											String resource = resourceValue.getValueString();																																	
											if(resource != null)
											{											    												    											    											    
											    if(resource.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}
											    
											    for(int b=0; b<substringsToMatch.size(); ++b)
											    {
											        String matcher = (String)substringsToMatch.get(b);
											        
											        if(resource.indexOf(matcher) >= 0)
											        {
										        		//remove this web call node.
										        		callsToRemove.put(call_node, null);
											        }
											    }
											}
											else
											{
		        	                            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_IN_NUL_VALUE");
												throw (new MediatorDomException(err_msg));
											}
										}	        	                        
		        	                }		        	                									
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }		        	            		        	            		        	            		        	            		        	            		        	            		        	            		        	            		        	            		        	            
			        	    }
			        	}
			        }
			        
			        for(int a=0; a<call_list.size(); ++a)
					{
					    Object call_obj = call_list.get(a);
					    
					    if(callsToRemove.containsKey(call_obj))
					    	executeNode.removeChild((Element)call_obj);
					}
			    }
			}						
		}
		catch(Throwable thr)
		{
			thr.printStackTrace();
			
			displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_ERR_RMV_HTTP"));
			
			//release the lock without update on the DOM.
			domCentral.releaseLockWithoutUpdate(this);
			
			//throw the original exception.
			if(thr instanceof MediatorDomException)
			{
				throw((MediatorDomException)thr);
			}
			else if(thr instanceof MediatorAbandonException)
			{
				throw((MediatorAbandonException)thr);
			}
			else
			{
				throw (new MediatorDomException(thr.getMessage()));
			}
		}
		
		//new DOM.
		Document updated_DOM = null;
		
		try 
		{
		    //new DOM.
		    //the new DOM is created by converting the updated SDOM to DOM.
			updated_DOM = DOMConverter.convert_From_SDOM_To_DOM(sdomUsecase);			
		}
		catch(DOMConverterException dce) 
		{
			throw new MediatorDomException(dce.getMessage());
		}
		
		//update the "<execute>" sections.
		
		//original DOM.
		//get the "<execute>" DOM nodes.
		org.w3c.dom.NodeList execute_DOM_list = usecase.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$					
		if(execute_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_HTTP_EXEC_EL");
			throw (new MediatorDomException(err_msg));
		}
		
		//original DOM.
		//got the "<execute>" DOM nodes.
		org.w3c.dom.Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);
		
		//original DOM.
		//remove the "<execute>" DOM node.
		usecase.getDocumentElement().removeChild(execute_DOM);
		
		//new DOM.
		//get the "<execute>" DOM nodes.
		org.w3c.dom.NodeList updated_execute_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$						
		if(updated_execute_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_HTTP_EXEC_EL");
			throw (new MediatorDomException(err_msg));
		}
		     
		//new DOM.
		//got the "<execute>" DOM nodes.
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);
		
		//original DOM.
		//change the owner document of the new DOM to the original DOM.
		((com.sun.xml.tree.XmlDocument)usecase).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());
		
		//original DOM.
		//add the new DOM to the original DOM.
		usecase.getDocumentElement().appendChild(updated_execute_DOM);
																					
		//mark the usecase as having been changed.
		domCentral.setChanged(true);
				
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_COMPL_PROC"));
		 
		//release the lock with update on the DOM.
		domCentral.releaseLockWithUpdate(this);		 		 				
	}			
}