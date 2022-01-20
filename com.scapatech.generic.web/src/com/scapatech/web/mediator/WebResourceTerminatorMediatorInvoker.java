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

public final class WebResourceTerminatorMediatorInvoker extends WebMediatorInvoker
{
	private Document 		m_w3c_DOM = null;
	private XMLDoc 			m_sdom = null;
	private List			m_resource_list = null;
	private HashMap			m_remove_call_map = null;
	private Element 		m_execute_node = null;
		
	public WebResourceTerminatorMediatorInvoker()
	{
	}
	
	public final void execute() throws MediatorDomException, MediatorAbandonException
	{
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_RMV_SEL_RES"));		
		
		//check "DomCentral" has been set.
		if(domCentral == null)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}
		
		//request a lock on the DOM.
		domCentral.requestLock(this);
				
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_START_PROC"));						
		
		m_resource_list = (List)new ArrayList();
		m_remove_call_map = new HashMap();
		
		//put the parameters in the resources list.
		if(parameters == null)
		{
		    String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_NUL_PAR");
			throw (new MediatorDomException(err_msg));
		}
		else
		{
		    if(!(parameters.length > 0))
		    {
		        String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_ZER_PAR");
				throw (new MediatorDomException(err_msg));
		    }
		    else
		    {
		        for(int a=0; a<parameters.length; ++a)
		        {
		            m_resource_list.add(parameters[a]);
		        }		        
		    }
		}
		
		try
		{
		    //original DOM.
			//get the DOM.
			m_w3c_DOM = domCentral.getUsecase(this);						
			
			//at this point we will convert our DOM usecase (m_w3c_DOM) in an 
			//instance of SDOM; all references to the usecase and its elements
			//our now referencing SDOM instances.
			//NOTE: that the application Document remains a DOM instance.
			try 
			{
			    //original SDOM.
			    //got the SDOM.
			    //all changes will be done on the SDOM and then converted back to a DOM.
				m_sdom = DOMConverter.convert_From_DOM_To_SDOM(m_w3c_DOM);				
			}
			catch(DOMConverterException dce) 
			{				
				throw (new MediatorDomException(dce.getMessage()));
			}						
															
			//get the "<execute>" node.
			List execute_list = m_sdom.getElementsByTagName("execute");//$NON-NLS-1$			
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
			
			m_execute_node = (Element)execute_list.get(0);					
			if(m_execute_node.hasChildren())
			{
			    List call_list = m_execute_node.getElementsByTagName("call");//$NON-NLS-1$			    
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
						
			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$			        	    
			        	
			        	    if(data_list != null)
			        	    {
			        	        if(!(data_list.size() >= (resourceArgIndex + 1)))
			        	        {
			        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_INCOR_NO_DATA");
									throw (new MediatorDomException(err_msg));
			        	    	}
			        	        					        	        
			        	        //check the resource "<data>" at index 4.
			        	        Element resource_data_node = (Element)data_list.get(resourceArgIndex);
		        	            
		        	            if(resource_data_node.hasChildren())
		        	            {
		        	                List resource_in_list = resource_data_node.getElementsByTagName("in");//$NON-NLS-1$		        	                
		        	                if(resource_in_list != null)
		        	                {
		        	                    if(resource_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }		        	                    
		        	                    
	        	                        Element resource_in_node = (Element)((Element)resource_in_list.get(0)).clone();					   
	        	                        
										//remove any nested strings.	        	                        
	        	                        domCentral.removeNestedStrings(resource_in_node, true);
        	                        
	        	                        if(resource_in_node.hasValue() && !resource_in_node.hasChildren())
	        	                        {
	        	                            ElmtVal in_val = resource_in_node.getElmtVal();	        	                            
	        	                            if(in_val == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}
	        	                            
											String resource_str = in_val.getValueString();																																	
											if(resource_str != null)
											{											    	
												boolean removed = false;
												
											    if(resource_str.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}
											    
											    for(int b=0; b<m_resource_list.size() && !removed; ++b)
											    {
											        String rem_resource = (String)m_resource_list.get(b);
											        
											        removed = resource_str.toLowerCase().endsWith(rem_resource.toLowerCase());
											        
											        if (removed)
										        		m_remove_call_map.put(call_node, null);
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
					    
					    if(m_remove_call_map.containsKey(call_obj))
					    {
					    	m_execute_node.removeChild((Element)call_obj);
					    }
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
			updated_DOM = DOMConverter.convert_From_SDOM_To_DOM(m_sdom);			
		}
		catch(DOMConverterException dce) 
		{
			throw new MediatorDomException(dce.getMessage());
		}
		
		//update the "<execute>" sections.
		
		//original DOM.
		//get the "<execute>" DOM nodes.
		org.w3c.dom.NodeList execute_DOM_list = m_w3c_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$					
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
		m_w3c_DOM.getDocumentElement().removeChild(execute_DOM);
		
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
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());
		
		//original DOM.
		//add the new DOM to the original DOM.
		m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);
																					
		//mark the usecase as having been changed.
		domCentral.setChanged(true);
				
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_TER_IVK_DISP_COMPL_PROC"));
		 
		//release the lock with update on the DOM.
		domCentral.releaseLockWithUpdate(this);		 		 				
	}			
}