package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.w3c.dom.Document;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

public final class Http_1_1RequestHandleMediatorInvoker
													  extends Http_1_1MediatorInvoker
{
	private Document 		m_w3c_DOM = null;
	private XMLDoc 			m_sdom = null;
	private HashMap			m_old_new_name_map = null;
		
	public Http_1_1RequestHandleMediatorInvoker()
	{
		m_old_new_name_map = new HashMap();
	}
	
	public final void execute()
							  throws MediatorDomException, MediatorAbandonException
	{
		displayer.setStatus(TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_DISP_SORT"));		
		
		//check "DomCentral" has been set.
		if(domCentral == null)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}
		
		//request a lock on the DOM.
		domCentral.requestLock(this);				
		displayer.setStatus(TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_DISP_START_PROC"));						
		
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
			
			//new SDOM.
			//get the "<declare>" node.
			List declare_list = m_sdom.getElementsByTagName("declare");//$NON-NLS-1$			
			if(declare_list == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_CANT_FIN_DECL");
				throw (new MediatorDomException(err_msg));
			}			
			if(declare_list.size() != 1)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_INCOR_NO_DECL");
				throw (new MediatorDomException(err_msg));
			}
			
			//new SDOM.
			//got the "<declare>" node.
			Element declare_node = (Element)declare_list.get(0);
			
			//do we have any kids?
			if(declare_node.hasChildren())
			{
			    //yes. get them.
			    List parameter_list = declare_node.getElementsByTagName("parameter");//$NON-NLS-1$
			    
			    //are the kids "<parameter>"?
			    if(parameter_list != null)
			    {
			        List http_request_list = (List)new ArrayList();
			        List http_sampled_list = (List)new ArrayList();
			        
					//yes. get a list of "<parameter>" of type "HttpRequest".
			        for(int a=0; a<parameter_list.size(); ++a)
			        {
			            Element parameter_element = (Element)parameter_list.get(a);			            			            
			            Attribute type_attr = parameter_element.getAttribute("type");//$NON-NLS-1$			            
			            if(type_attr == null)
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NUL_ATT");
							throw (new MediatorDomException(err_msg));
			            }			            
			            String type_str = type_attr.getValue();
			            if(type_str == null)
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NUL_ATT");
							throw (new MediatorDomException(err_msg));
			            }
			            if(type_str.equals(""))//$NON-NLS-1$
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NO_ATT");
							throw (new MediatorDomException(err_msg));
			            }
			            
			            if(type_str.equals("HttpRequest") || type_str.equals("HttpResponse"))//$NON-NLS-1$
			            {
							//now we need to check the value of the "<sampled>" if there is one.
					        if(parameter_element.hasChildren())
					        {
					        	List sampled_list = parameter_element.getElementsByTagName("sampled");//$NON-NLS-1$					        	
					        	if(sampled_list != null)
					        	{
					        	    if(sampled_list.size() != 1)
					        	    {
					        	        String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_WRO_NO_SAMP_PAR");
					        	        throw (new MediatorDomException(err_msg));
					        	    }
					        	    
					        	    Element sampled_element = (Element)((Element)sampled_list.get(0)).clone();					        	    
					        	    
					        	    //remove any nested strings.
        	                        domCentral.removeNestedStrings(sampled_element, true);
					        	    
					        	    if(sampled_element.hasValue() && !sampled_element.hasChildren())
					        	    {
					        	        ElmtVal sampl_val = sampled_element.getElmtVal();					        	        
					        	        if(sampl_val == null)
					        	        {
					        	            String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_SAMP_NUL_VAL");
						        	        throw (new MediatorDomException(err_msg));
										}					        	        					        	        
					        	        String sampled_value = sampl_val.getValueString();					        	        					        	        
					        	        if(sampled_value == null)
							            {
							                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NUL_SAMP");
											throw (new MediatorDomException(err_msg));
							            }
					        	        if(sampled_value.equals(""))//$NON-NLS-1$
							            {
							                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NODE_NO_SAMP");
											throw (new MediatorDomException(err_msg));
							            }
					        	        
					        	        Attribute param_attr = parameter_element.getAttribute("name");//$NON-NLS-1$					        	        
					        	        if(param_attr == null)
					        	        {
					        	            String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NUL_NAME");
						        	        throw (new MediatorDomException(err_msg));
					        	    	}
					        	    						        	    						        	    						        	    					        	        
					        	        String parameter_str = param_attr.getValue();					
					        	        if(parameter_str == null)
							            {
							                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NO_NAME");
											throw (new MediatorDomException(err_msg));
							            }
					        	        if(parameter_str.equals(""))//$NON-NLS-1$
							            {
							                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PARAM_NO_NAME");
											throw (new MediatorDomException(err_msg));
							            }		
					        	        
					        	        String typeIdNameString = "P_HTTP_1_1__" + (type_str.equals("HttpRequest") ? "REQUEST" : "RESPONSE") + "_"; //$NON-NLS-1$ 
					        	        					        	        
					        	    	if(!parameter_str.startsWith(typeIdNameString))
					        	    	{
					        	    		if(parameter_str.startsWith("P") || parameter_str.startsWith("p"))//$NON-NLS-1$ //$NON-NLS-2$
					        	    		{
						        	    		if(parameter_str.length() > 1)
						        	    		{
						        	    			StringBuffer temp_name_buffer = new StringBuffer();
					        	    				temp_name_buffer.append(typeIdNameString);
						        	    			
						        	    			if(!parameter_str.startsWith("P_HTTP_1_1__"))//$NON-NLS-1$
						        	    			{
						        	    				try
						        	    				{
						        	    					String wee_num = parameter_str.substring(1,
																									 2);
															int wee_int = Integer.parseInt(wee_num);
							        	    				String wee_string = parameter_str.substring(1,
							        	    														    parameter_str.length());													
															temp_name_buffer.append(wee_string);
															m_old_new_name_map.put(parameter_str,
																		   temp_name_buffer.toString());												
										        	    	parameter_str = temp_name_buffer.toString();						        	    							        	    	
									        	    		parameter_element.setAttribute("name",//$NON-NLS-1$
									        	    									   parameter_str);
														}
														catch(Throwable thr)
														{															
														}
													}
													else
													{																																					
														String wee_string = parameter_str.substring("P_HTTP_1_1__".length(),//$NON-NLS-1$
						        	    														    parameter_str.length());
														temp_name_buffer.append(wee_string);
														m_old_new_name_map.put(parameter_str,
																	   temp_name_buffer.toString());												
									        	    	parameter_str = temp_name_buffer.toString();						        	    							        	    	
								        	    		parameter_element.setAttribute("name",//$NON-NLS-1$
								        	    									   parameter_str);								        	    									   																	        	    									   								        	    									   
													}																										
						        	    		}
						        	    	}
										}
					        	        
					        	        http_sampled_list.add(new HTTPRequestParameter(parameter_str, sampled_value, parameter_element));
					        	    }
					        	    else
					        	    {
					        	        String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_SAMP_NO_VALUE");
										throw (new MediatorDomException(err_msg));
					        		}
					        	}
					        	else
					        	{
					        	    String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PAR_NO_SAMP");
									throw (new MediatorDomException(err_msg));
					       	 	}
					        }
					        else
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_PAR_ZE_CHILD");
								throw (new MediatorDomException(err_msg));
			            	}
			            }
			        }
			        			        
			        //this list will contain the "<parameter>" elements that are
			        //to be removed from the "<declare>" section.
			        List remove_from_declared_list = (List)new ArrayList();
			        
			        //this list will contain "HTTPRequestParameter" objects of parameters to
			        //be modified.
			        List modify_list = (List)new ArrayList();
			        
			        //this list will contain the parameter name string values of the
			        //parameters to be modified.
			        List params_list = (List)new ArrayList();
			        
			        //this list will contain the "<sampled>" string values processed.
			        List smpld_str_list = (List)new ArrayList();			        			        
			        
					for(int a=0; a<http_sampled_list.size(); ++a)
					{
					    HTTPRequestParameter http_param = (HTTPRequestParameter)http_sampled_list.get(a);					    
					    String name_str = http_param.getName();
					    String smpld_str = http_param.getSampled();
					    Element element_1 = http_param.getElement();
					    					    					    
					    if(smpld_str_list.contains(smpld_str))
				        {
				            //this "<sampled>" value has already been handled.				            
				            String replace_name = getParameterReplacement(modify_list, smpld_str);				            				            				            				            
				            if(replace_name == null)
				            {
				                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_CANT_FIN_PAR_SAM");
								throw (new MediatorDomException(err_msg));
				            }				            					
				            
							params_list.add(name_str);
				            modify_list.add(new HTTPRequestParameter(name_str, smpld_str, element_1, replace_name));
							continue;
				        }										
					    
					    //now we need to check this "<sampled>" value against all the others.
					    for(int b=0; b<http_sampled_list.size(); ++b)
					    {
					        HTTPRequestParameter http_param_2 = (HTTPRequestParameter)http_sampled_list.get(b);
							String name_str_2 = http_param_2.getName();
						    String smpld_str_2 = http_param_2.getSampled();
						    Element element_2 = http_param_2.getElement();
						    
						    if(!name_str.equals(name_str_2))
						    {
							    if(smpld_str.equals(smpld_str_2))
							    {							        							        
							        //the "<sampled>" values match.
									//this "<sampled>" value has not been handled.
							        if(!remove_from_declared_list.contains(element_2))
							        {
							            //add to the list of "<parameter>" elements to be removed.
							        	remove_from_declared_list.add(element_2);
							        }
							        							        							        									
							        if(!smpld_str_list.contains(smpld_str))
							        {
							            smpld_str_list.add(smpld_str);						            							            
										modify_list.add(new HTTPRequestParameter(name_str, smpld_str, element_1, name_str));
							        }							        
							    }
						    }
					    }
					    
					    if(params_list.size() == 0)
					    {					    											    	
					    	params_list.add(name_str);
				            modify_list.add(new HTTPRequestParameter(name_str, smpld_str, element_1, name_str));							
					    }					    
					}

					//remove the "<parameter>" from the "<declare>" section.
					for(int a=0; a<remove_from_declared_list.size(); ++a)
					{
						boolean bool = declare_node.removeChild(((Element)remove_from_declared_list.get(a)));						
					}
					
					//get the "<execute>" node.
					List execute_list = m_sdom.getElementsByTagName("execute");//$NON-NLS-1$					
					if(execute_list == null)
					{
						String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_CANT_FIN_EXEC");
						throw (new MediatorDomException(err_msg));
					}					
					if(execute_list.size() != 1)
					{
						String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_INCOR_NO_EXEC");
						throw (new MediatorDomException(err_msg));
					}
					
					Element execute_node = (Element)execute_list.get(0);					
					if(execute_node.hasChildren())
					{
					    List call_list = execute_node.getElementsByTagName("call");//$NON-NLS-1$					    
					    if(call_list != null)
					    {
					        for(int a=0; a<call_list.size(); ++a)
					        {
					        	Element call_node = (Element)call_list.get(a);					        	
					        	if(call_node.hasChildren())
					        	{
					        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$					        	    
					        	    if(data_list != null)
					        	    {
					        	        for(int b=0; b<data_list.size(); ++b)
					        	        {
					        	            Element data_node = (Element)data_list.get(b);					        	            
					        	            if(data_node.hasChildren())
					        	            {
					        	                List in_list = data_node.getElementsByTagName("in");//$NON-NLS-1$
					        	                List out_list = data_node.getElementsByTagName("out");//$NON-NLS-1$					        	                
					        	                if(in_list != null)
					        	                {
					        	                    if(in_list.size() > 1)
					        	                    {
														String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_INCOR_NO_IN");
														throw (new MediatorDomException(err_msg));
					        	                    }
					        	                    
					        	                    if(in_list.size() == 1)
					        	                    {
					        	                        Element in_node = (Element)((Element)in_list.get(0)).clone();
					        	                        
					        	                        //remove any nested strings.
        	                        					domCentral.removeNestedStrings(in_node, true);
					        	                        
					        	                        Attribute param_attr = in_node.getAttribute("parameter");//$NON-NLS-1$					        	                        
					        	                        if(param_attr != null)
					        	                        {
					        	                            String param_str = param_attr.getValue();					        	                            
					        	                            if(param_str == null)
					        	                            {
					        	                                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_IN_PAR_NULL");
																throw (new MediatorDomException(err_msg));
					        	                            }					        	                            
					        	                            if(param_str.equals(""))
					        	                            {
					        	                                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_IN_PAR_NO");
																throw (new MediatorDomException(err_msg));
					        	                            }					        	                            													
					        	                            
					        	                            if(m_old_new_name_map.containsKey(param_str))
					        	                            {
					        	                            	param_str = (String)m_old_new_name_map.get(param_str);
					        	                            }
					        	                            
					        	                            if(params_list.contains(param_str))
					        	                            {
					        	                                String change_to = getParameterReplacementByName(modify_list, param_str);					        	                                					        	                                					        	                                					        	                                
					        	                                if(change_to == null)
					        	                                {
					        	                                    String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_CANT_FIN_REP_IN");
																	throw (new MediatorDomException(err_msg));
					        	                                }
					        	                                
					        	                                in_node = (Element)in_list.get(0);					        	                                
					        	                                in_node.setAttribute("parameter", change_to);//$NON-NLS-1$					        	                                					        	                                
					        	                            }
					        	                        }
					        	                    }
					        	                }
					        	                
												if(out_list != null)
					        	                {
					        	                    if(out_list.size() > 1)
					        	                    {
														String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_INCOR_NO_OUT");
														throw (new MediatorDomException(err_msg));
					        	                    }
					        	                    
					        	                    if(out_list.size() == 1)
					        	                    {
					        	                        Element out_node = (Element)((Element)out_list.get(0)).clone();					   					        	                        
					        	                        
					        	                        //remove any nested strings.
        	                        					domCentral.removeNestedStrings(out_node, true);
					        	                        
					        	                        Attribute param_attr = out_node.getAttribute("parameter");//$NON-NLS-1$					        	                        
					        	                        if(param_attr != null)
					        	                        {
					        	                            String param_str = param_attr.getValue();					        	                            
					        	                            if(param_str == null)
					        	                            {
					        	                                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_OUT_NUL_VALUE");
																throw (new MediatorDomException(err_msg));
					        	                            }					        	                            
					        	                            if(param_str.equals(""))
					        	                            {
					        	                                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_OUT_NO_VALUE");
																throw (new MediatorDomException(err_msg));
					        	                            }
					        	                            																		        	                            
					        	                            if(m_old_new_name_map.containsKey(param_str))
					        	                            {					        	                            																			        	                            	
					        	                            	param_str = (String)m_old_new_name_map.get(param_str);
					        	                            }
					        	                            
					        	                            if(params_list.contains(param_str))
					        	                            {
					        	                                String change_to = getParameterReplacementByName(modify_list, param_str);
					        	                                if(change_to == null)
					        	                                {
					        	                                    String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_CANT_FIN_REP_OUT");
																	throw (new MediatorDomException(err_msg));
					        	                                }
					        	                                
					        	                                out_node = (Element)out_list.get(0);
					        	                                out_node.setAttribute("parameter", change_to);//$NON-NLS-1$					        	                                					        	                                
					        	                            }
					        	                        }
					        	                    }
					        	                }
					        	            }
					        	            else
											{
					        	                String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_DATA_NO_CHILD");
												throw (new MediatorDomException(err_msg));
					        	        	}
					        	        }					        	        
					        	    }
					        	}					        	
					        }
					    }
					}								        
			    }			    
			}			
		}
		catch(Throwable thr)
		{
			thr.printStackTrace();			
			displayer.setStatus(TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_DISP_ERR_SORT_HTTP"));
			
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
		
		//update the "<declare>" and "<execute>" sections.
		
		//original DOM.
		//get the "<declare>" and "<execute>" DOM nodes.
		org.w3c.dom.NodeList declare_DOM_list = m_w3c_DOM.getDocumentElement().getElementsByTagName("declare");//$NON-NLS-1$
		org.w3c.dom.NodeList execute_DOM_list = m_w3c_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		
		//original DOM.
		//should only be 1.
		if(declare_DOM_list.getLength() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_HTTP_ZE_DECL");
			throw (new MediatorDomException(err_msg));
		}
		
		if(execute_DOM_list.getLength() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_HTTP_ZE_EXEC");
			throw (new MediatorDomException(err_msg));
		}
		
		//original DOM.
		//got the "<declare>" and "<execute>" DOM nodes.
		org.w3c.dom.Element declare_DOM = (org.w3c.dom.Element)declare_DOM_list.item(0);				
		org.w3c.dom.Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);
		
		//original DOM.
		//remove the "<declare>" and "<execute>" DOM node.
		m_w3c_DOM.getDocumentElement().removeChild(declare_DOM);		
		m_w3c_DOM.getDocumentElement().removeChild(execute_DOM);
		
		//new DOM.
		//get the "<declare>" and "<execute>" DOM nodes.
		org.w3c.dom.NodeList updated_declare_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("declare");//$NON-NLS-1$
		org.w3c.dom.NodeList updated_execute_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		
		//new DOM.
		//should only be 1.
		if(updated_declare_DOM_list.getLength() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_HTTP_ZE_DECL");
			throw (new MediatorDomException(err_msg));
		}
		
		if(updated_execute_DOM_list.getLength() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_ERR_MSG_HTTP_ZE_EXEC");
			throw (new MediatorDomException(err_msg));
		}
		     
		//new DOM.
		//got the "<declare>" and "<execute>" DOM nodes.
		org.w3c.dom.Element updated_declare_DOM = (org.w3c.dom.Element)updated_declare_DOM_list.item(0);		
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);
		
		//original DOM.
		//change the owner document of the new DOM to the original DOM.
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_declare_DOM.getOwnerDocument().getDocumentElement());		
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());
		
		//original DOM.
		//add the new DOM to the original DOM.
		m_w3c_DOM.getDocumentElement().appendChild(updated_declare_DOM);
		m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);
																					
		//mark the usecase as having been changed.
		domCentral.setChanged(true);
				
		displayer.setStatus(TestEditorPlugin.getString("HTTP_REQ_HAN_MED_IVK_DISP_COMPL_PROC"));
		 
		//release the lock with update on the DOM.
		domCentral.releaseLockWithUpdate(this);		 		 				
	}		
	
	private final String getParameterReplacementByName(List 		param_list,
													   String		param_str)
    {
	    String rtn = null;
	    
	    if((param_list == null) || (param_str == null))
	    {
	        return (rtn);
	    }	   
	    
        for(int a=0; a<param_list.size(); ++a)
        {
            HTTPRequestParameter http_req_param = (HTTPRequestParameter)param_list.get(a);
			String param_value = http_req_param.getName();
			if(param_value.equals(param_str))
			{
			    return (http_req_param.getReplaceName());
			}
        }
        
        return (rtn);
    }
	
	private final String getParameterReplacement(List 		param_list,
												 String		sampled_str)
    {
	    String rtn = null;
	    
	    if((param_list == null) || (sampled_str == null))
	    {
	        return (rtn);
	    }	   
	    
        for(int a=0; a<param_list.size(); ++a)
        {
            HTTPRequestParameter http_req_param = (HTTPRequestParameter)param_list.get(a);
			String sampled_value = http_req_param.getSampled();
			if(sampled_value.equals(sampled_str))
			{
			    return (http_req_param.getName());
			}
        }
        
        return (rtn);
    }
	
	private final class HTTPRequestParameter
	{
		private String		m_sampled = null;
	    private String		m_name = null;
	    private String		m_replace_name = null;
	    private Element		m_element = null;
	    
	    private HTTPRequestParameter()
	    {
	    }
	    
	    public HTTPRequestParameter(String 		name,
	            					String 		sampled,
	            					Element		element)
	    {
	        m_name = name;
	        m_sampled = sampled;
	        m_element = element;
	    }
	    
	    public HTTPRequestParameter(String 		name,
	            					String		sampled,
	            					Element		element,
	            					String		replace_name)
	    {
	        m_name = name;
	        m_sampled = sampled;	        	        	        
			m_replace_name = replace_name;									
			m_element = element;
	    }	    	    
	    
	    public final String getSampled()
	    {
	        return (m_sampled);
	    }
	    
	    public final String getName()
	    {
	        return (m_name);
	    }
	    
	    public final String getReplaceName()
	    {
	        return (m_replace_name);
		}	    
	    
	    public final Element getElement()
	    {
	        return (m_element);
	    }
	}
}