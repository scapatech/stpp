package com.scapatech.web.mediator;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;
import com.scapatech.web.collator.proxy.WebHeader;

public final class WebSOAPMediatorInvoker
											 extends WebMediatorInvoker
{
	private Document 					m_w3c_DOM = null;
	private XMLDoc 						m_sdom = null;
	private Element 					m_new_declare_node = null;
	private HashMap						m_old_parameters_map = null;
	private final String				m_CURRENT_TIME_MILLIS;
	private HashMap						m_new_soap_map = null;

	public WebSOAPMediatorInvoker()
	{
	    StringBuffer temp_buffer = new StringBuffer();
	    temp_buffer.append("_SCAPA_");//$NON-NLS-1$
	    temp_buffer.append(Long.toString(System.currentTimeMillis()));
	    temp_buffer.append("_SCAPA_");//$NON-NLS-1$
	    m_CURRENT_TIME_MILLIS = temp_buffer.toString();
	}

	public final void execute()
							  throws MediatorDomException, MediatorAbandonException
	{
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_CREATE_PARAM"));

		if(domCentral == null)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}

		domCentral.requestLock(this);
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_DISP_START_PROC"));

		try
		{
			m_w3c_DOM = domCentral.getUsecase(this);

			try
			{
				m_sdom = DOMConverter.convert_From_DOM_To_SDOM(m_w3c_DOM);
			}
			catch(DOMConverterException dce)
			{
				throw (new MediatorDomException(dce.getMessage()));
			}

			List declare_list = m_sdom.getElementsByTagName("declare");//$NON-NLS-1$

			if(declare_list == null)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CANT_FIND_DECL");
				throw (new MediatorDomException(err_msg));
			}
			if(declare_list.size() != 1)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_DECL");
				throw (new MediatorDomException(err_msg));
			}

			m_new_declare_node = (Element)declare_list.get(0);
			m_old_parameters_map = new HashMap();
			m_new_soap_map = new HashMap();

			if(m_new_declare_node.hasChildren())
			{
			    List parameter_list = m_new_declare_node.getElementsByTagName("parameter");//$NON-NLS-1$

			    if(parameter_list != null)
			    {
			        for(int a=0; a<parameter_list.size(); ++a)
			        {
			            Element parameter_element = (Element)parameter_list.get(a);
			            Attribute param_attr = parameter_element.getAttribute("name");//$NON-NLS-1$

			            if(param_attr == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_PAR_NUL_ATTR");
							throw (new MediatorDomException(err_msg));
			            }

			            String param_name_str = param_attr.getValue();

			            if(param_name_str == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_PAR_NUL_ATTR_VAL");
							throw (new MediatorDomException(err_msg));
			            }

			            if(param_name_str.equals(""))//$NON-NLS-1$
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_PAR_NO_ATTR)");
							throw (new MediatorDomException(err_msg));
			            }

			            if(parameter_element.hasChildren())
			            {
			                List sampled_list = parameter_element.getElementsByTagName("sampled");//$NON-NLS-1$

			                if(sampled_list == null)
			                {
			                    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_PAR_NULL_SAMP");
								throw (new MediatorDomException(err_msg));
			                }

		                    if(sampled_list.size() != 1)
			        	    {
			        	        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_WRON_NO_SAMP_PAR");
			        	        throw (new MediatorDomException(err_msg));
			        	    }

			        	    Element clone_sampled_element = (Element)((Element)sampled_list.get(0)).clone();
							domCentral.removeNestedStrings(clone_sampled_element,
							        					   true);

			        	    if(!clone_sampled_element.hasValue())
			        	    {
			        	        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SAMP_NO_VALUE");
								throw (new MediatorDomException(err_msg));
			        	    }

		        	        ElmtVal sampl_val = clone_sampled_element.getElmtVal();

		        	        if(sampl_val == null)
		        	        {
		        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SAMP_NULL_VALUE");
			        	        throw (new MediatorDomException(err_msg));
							}

		        	        String param_sampled_str = sampl_val.getValueString();
		        	        m_old_parameters_map.put(((Object)param_name_str),
		        	                				 ((Object)param_sampled_str));
			            }
			            else
						{
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_PARAM_NO_CHILD");
							throw (new MediatorDomException(err_msg));
						}
			        }
			    }
			}

			List execute_list = m_sdom.getElementsByTagName("execute");//$NON-NLS-1$

			if(execute_list == null)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CAND_FIND_EXEC");
				throw (new MediatorDomException(err_msg));
			}

			if(execute_list.size() != 1)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_EXEC");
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
			        	Attribute proc_attr = call_node.getAttribute("procedure");//$NON-NLS-1$

			        	if(proc_attr == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CALL_NUL_PROC");
							throw (new MediatorDomException(err_msg));
			            }

			        	String call_name_str = proc_attr.getValue();

						if(call_name_str == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CALL_NUL_PROC");
							throw (new MediatorDomException(err_msg));
			            }

						if(call_name_str.equals(""))//$NON-NLS-1$
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CALL_NO_PROC");
							throw (new MediatorDomException(err_msg));
			            }

						if(isWebCall(call_name_str))
						{
							int headersArgIndex = 6;
							int resourceArgIndex = 7;
							int bodyArgIndex = 8;
						
			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        	    if(data_list == null)
			        	    {
								String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CALL_ZE_DATA");
								throw (new MediatorDomException(err_msg));
			        	    }

		        	        if(!(data_list.size() >= 5))
		        	        {
		        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_DATA");
								throw (new MediatorDomException(err_msg));
		        	    	}

	        	            Element headers_data_node = (Element)data_list.get(headersArgIndex);

	        	            if(headers_data_node.hasChildren())
	        	            {
	        	                List headers_in_list = headers_data_node.getElementsByTagName("in");//$NON-NLS-1$

	        	                if(headers_in_list != null)
	        	                {
	        	                    if(headers_in_list.size() != 1)
	        	                    {
										String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_IN");
										throw (new MediatorDomException(err_msg));
	        	                    }

        	                        Element headers_in_node = (Element)((Element)headers_in_list.get(0)).clone();
        	                        domCentral.removeNestedStrings(headers_in_node,
        	                                					   true);

									if(!headers_in_node.hasValue())
								    {
									    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_IN_NO_VALUE");
										throw (new MediatorDomException(err_msg));
								    }

							        ElmtVal in_val = headers_in_node.getElmtVal();

							        if(in_val == null)
							        {
							            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_IN_NULL_VALUE");
								        throw (new MediatorDomException(err_msg));
									}

									String headers_str = in_val.getValueString();
								    List headersList = getHTTPHeaders(headers_str);
								    String content_type = "";//$NON-NLS-1$
								    boolean is_soap_message = false;
								    String soap_action = "";//$NON-NLS-1$

									for(int b=0; b<headersList.size(); ++b)
									{
									    WebHeader http_header = (WebHeader)headersList.get(b);

									    if(http_header.getOriginalName().equalsIgnoreCase("Content-Type"))//$NON-NLS-1$
									    {
											content_type = http_header.getOriginalValue();
									    }

									    if(http_header.getOriginalName().equalsIgnoreCase("SOAPAction"))//$NON-NLS-1$
									    {
									        is_soap_message = true;
									        soap_action = http_header.getOriginalValue();
									    }
									}

									if(content_type.equals(""))//$NON-NLS-1$
									{
									    continue;
									}
									else
									{
									    Element request_uri_data_node = (Element)data_list.get(resourceArgIndex);

				        	            if(!request_uri_data_node.hasChildren())
				        	            {
				        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_ZE_CHILD");
											throw (new MediatorDomException(err_msg));
				        	            }

										List request_uri_list = request_uri_data_node.getElementsByTagName("in");//$NON-NLS-1$

			        	                if(request_uri_list == null)
			        	                {
			        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_ZE_IN_CHILD");
											throw (new MediatorDomException(err_msg));
			        	                }

		        	                    if(request_uri_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element request_uri_in_node = (Element)((Element)request_uri_list.get(0)).clone();
	        	                        domCentral.removeNestedStrings(request_uri_in_node,
	        	                                					   true);

										if(!request_uri_in_node.hasValue())
									    {
										    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_IN_NO_VALUE");
											throw (new MediatorDomException(err_msg));
									    }

								        ElmtVal request_uri_in_val = request_uri_in_node.getElmtVal();

								        if(request_uri_in_val == null)
								        {
								            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_IN_NULL_VALUE");
									        throw (new MediatorDomException(err_msg));
										}

								        String request_uri_str = request_uri_in_val.getValueString();

									    if(content_type.startsWith("multipart/") && isDirectWebPostCall(call_name_str))	//$NON-NLS-1$
									    {
									        Element body_data_node = (Element)data_list.get(bodyArgIndex);

					        	            if(!body_data_node.hasChildren())
					        	            {
					        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_NO_CHILD");
												throw (new MediatorDomException(err_msg));
					        	            }

				        	                List body_in_list = body_data_node.getElementsByTagName("in");//$NON-NLS-1$

				        	                if(body_in_list == null)
				        	                {
				        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_NULL_IN");
												throw (new MediatorDomException(err_msg));
				        	                }

			        	                    if(body_in_list.size() != 1)
			        	                    {
												String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_IN");
												throw (new MediatorDomException(err_msg));
			        	                    }

		        	                        Element original_body_in_node = (Element)body_in_list.get(0);
		        	                        Element clone_body_in_node = (Element)original_body_in_node.clone();
									        handleMultiPartRequest(original_body_in_node,
									                			   clone_body_in_node,
									                			   request_uri_str);
									        continue;
									    }

									    if(soap_action.equals("") || soap_action.equals("\"\""))//$NON-NLS-1$ //$NON-NLS-2$
									    {
										    soap_action = getSOAPAction(content_type);

										    if( (!soap_action.equals("")) && (!soap_action.equals(m_CURRENT_TIME_MILLIS)) )//$NON-NLS-1$
										    {
										        is_soap_message = true;
										    }
										    else if(soap_action.equals(m_CURRENT_TIME_MILLIS))
									        {
												soap_action = request_uri_str;
												is_soap_message = true;
									        }
									    }
									}

									if(!is_soap_message)
									{
									    continue;
									}

									if (isDirectWebPostCall(call_name_str))
									{
										Element body_data_node = (Element)data_list.get(bodyArgIndex);
	
				        	            if(body_data_node.hasChildren())
				        	            {
				        	                List body_in_list = body_data_node.getElementsByTagName("in");//$NON-NLS-1$
	
				        	                if(body_in_list != null)
				        	                {
				        	                    if(body_in_list.size() != 1)
				        	                    {
													String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_INCOR_NO_IN");
													throw (new MediatorDomException(err_msg));
				        	                    }
	
			        	                        Element original_body_in_node = (Element)body_in_list.get(0);
			        	                        Element clone_body_in_node = (Element)original_body_in_node.clone();
			        	                        domCentral.removeNestedStrings(clone_body_in_node,
			        	                                					   true);
	
			        	                        processSOAPBody(original_body_in_node,
			        	                                		clone_body_in_node,
																soap_action,
			        	                                		content_type);
				        	                }
				        	                else
				        	                {
				        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_NULL_IN");
												throw (new MediatorDomException(err_msg));
				        	                }
				        	            }
				        	            else
				        	            {
				        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_NO_CHILD_NOD");
											throw (new MediatorDomException(err_msg));
				        	            }
									}
	        	                }
	        	                else
	        	                {
	        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_ZE_IN_CHILD");
									throw (new MediatorDomException(err_msg));
	        	                }
	        	            }
	        	            else
	        	            {
	        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_DATA_NO_CHILD_NOD");
								throw (new MediatorDomException(err_msg));
	        	            }
			        	}
			        }
			    }
			}

			if(!m_new_soap_map.isEmpty())
			{
			    buildParameters(m_new_soap_map);
			}
		}
		catch(Throwable thr)
		{
			displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_DISP_ERR_CREATE_SOAP"));
			domCentral.releaseLockWithoutUpdate(this);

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

		Document updated_DOM = null;

		try
		{
			updated_DOM = DOMConverter.convert_From_SDOM_To_DOM(m_sdom);
		}
		catch(DOMConverterException dce)
		{
			throw new MediatorDomException(dce.getMessage());
		}

		org.w3c.dom.NodeList declare_DOM_list = m_w3c_DOM.getDocumentElement().getElementsByTagName("declare");//$NON-NLS-1$
		org.w3c.dom.NodeList execute_DOM_list = m_w3c_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$

		if(declare_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_FOUND_ZE_DECL_EL");
			throw (new MediatorDomException(err_msg));
		}

		if(execute_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_FOUND_ZE_EXEC_EL");
			throw (new MediatorDomException(err_msg));
		}

		org.w3c.dom.Element declare_DOM = (org.w3c.dom.Element)declare_DOM_list.item(0);
		org.w3c.dom.Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);
		m_w3c_DOM.getDocumentElement().removeChild(declare_DOM);
		m_w3c_DOM.getDocumentElement().removeChild(execute_DOM);
		org.w3c.dom.NodeList updated_declare_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("declare");//$NON-NLS-1$
		org.w3c.dom.NodeList updated_execute_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$

		if(updated_declare_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_FOUND_ZE_DECL_EL");
			throw (new MediatorDomException(err_msg));
		}

		if(updated_execute_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_FOUND_ZE_EXEC_EL");
			throw (new MediatorDomException(err_msg));
		}

		org.w3c.dom.Element updated_declare_DOM = (org.w3c.dom.Element)updated_declare_DOM_list.item(0);
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_declare_DOM.getOwnerDocument().getDocumentElement());
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());
		m_w3c_DOM.getDocumentElement().appendChild(updated_declare_DOM);
		m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);
		domCentral.setChanged(true);
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_DISP_COMPL_PROC"));
		domCentral.releaseLockWithUpdate(this);
	}

	private final void buildParameters(HashMap map)
												  throws MediatorDomException
	{
	    if(map == null)
	    {
	        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CANT_BUILD_PAR");
			throw (new MediatorDomException(err_msg));
	    }

	    Set keyset = map.keySet();
		Iterator keys = keyset.iterator();

		while(keys.hasNext())
		{
		    Object key = keys.next();
		    Object value = map.get(key);

		    if((key == null) || (value == null))
		    {
				String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_NEW_PAR");
				throw (new MediatorDomException(err_msg));
		    }

		    String new_parameter_name = (String)key;
		    String temp_value = (String)value;
		    int a = temp_value.indexOf(m_CURRENT_TIME_MILLIS);

		    if(a == -1)
		    {
		        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CREATE_PAR_A");
				throw (new MediatorDomException(err_msg));
		    }

		    a += m_CURRENT_TIME_MILLIS.length();
		    int b = temp_value.length();

		    if(b == -1)
		    {
		        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CREATE_PAR_B");
				throw (new MediatorDomException(err_msg));
		    }

		    if(b < a)
		    {
		        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_CREATE_PAR_SUBSTR");
				throw (new MediatorDomException(err_msg));
		    }

		    String new_parameter_value = temp_value.substring(a, b);

		    try
		    {
			    Element p_ele = m_sdom.createElement("parameter", null);//$NON-NLS-1$
			    p_ele.setAttribute("name", new_parameter_name);//$NON-NLS-1$
			    p_ele.setAttribute("variable", "no");//$NON-NLS-1$ //$NON-NLS-2$
			    p_ele.setAttribute("type", "string");//$NON-NLS-1$ //$NON-NLS-2$
			    //p_ele.setAttribute("length", (new Integer(new_parameter_value.length()).toString()));//$NON-NLS-1$
			    Element s_ele = m_sdom.createElement("sampled", null);//$NON-NLS-1$
			    s_ele.setAttribute("intent", "in");//$NON-NLS-1$ //$NON-NLS-2$
			    s_ele.setElmtVal(new_parameter_value);
			    p_ele.addChild(s_ele);
			    m_new_declare_node.addChild(p_ele);
		    }
		    catch(SDOMException se)
		    {
		        throw (new MediatorDomException(se.getMessage()));
		    }
		}
	}

	private final List getHTTPHeaders(String str_val)
													throws MediatorDomException
	{
		List rtn = (List)new ArrayList();

	    if(str_val == null)
	    {
	        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_HTTP_HEAD_STR");
	        throw (new MediatorDomException(err_msg));
	    }

	    if(str_val.equals(""))//$NON-NLS-1$
	    {
	        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_HTTP_HEAD_EMPTY");
	        throw (new MediatorDomException(err_msg));
	    }

	    try
	    {
	        String temp_headers_str = str_val;

	        for(;;)
	        {
	            if(temp_headers_str.length() == 0)
	            {
	                break;
	            }

	            int a = 0;
				int b = temp_headers_str.indexOf('\r');//$NON-NLS-1$
				if(b == -1)
				{
				    b = temp_headers_str.indexOf('\n');//$NON-NLS-1$
				}
				else
				{
				    ++b;
				}

				if(b == -1)
				{
				    break;
				}
				else
				{
				    ++b;
				}

				if(b < a)
	            {
	                String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
	    	        throw (new MediatorDomException(err_msg));
	            }

				if((b != 2)
					&&
					!temp_headers_str.startsWith(" "))//$NON-NLS-1$
				{
				    String a_header = temp_headers_str.substring(a, b);
					rtn.add(new WebHeader(a_header));
				}

				int x = b;
				int y = temp_headers_str.length();

				if(y < x)
				{
				    break;
				}

				temp_headers_str = temp_headers_str.substring(x, y);
	        }
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof MediatorDomException)
	        {
	            throw ((MediatorDomException)thr);
			}
	        else
			{
	            throw (new MediatorDomException(thr.getMessage()));
	    	}
	    }

	    return (rtn);
	}

	private final boolean stringFragmentSOAPBody(Element 		body_in_node,
	        								  	 Document		soap_dom,
	        								  	 String			soap_action,
	        								  	 List			string_list)
																	   	   throws MediatorDomException
	{
	    boolean rtn = false;

	    try
	    {
	        if(	(body_in_node == null)
				||
				(soap_dom == null)
				||
				(string_list == null))
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_STR_FRAG_SOAP");
				throw (new MediatorDomException(err_msg));
	        }

	        if(body_in_node.hasChildren())
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_STR_FRAG_SOAP_IN");
				throw (new MediatorDomException(err_msg));
	        }

	        if(!body_in_node.hasValue())
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_STR_SOAP_IN_VALUE");
				throw (new MediatorDomException(err_msg));
	        }

	        ElmtVal str_val = body_in_node.getElmtVal();

	        if(str_val == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_STR_SOAP_NUL_VALUE");
				throw (new MediatorDomException(err_msg));
	        }

	        String body_str = str_val.getValueString();

	        if(body_str == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_STR_SOAP_NUL_STR");
				throw (new MediatorDomException(err_msg));
	        }

	        if(body_str.equals(""))//$NON-NLS-1$
	        {
				return (rtn);
	        }

	        if(body_str.startsWith("<?"))//$NON-NLS-1$
	        {
		        int x1 = body_str.indexOf("<?");//$NON-NLS-1$
		        int y1 = body_str.length();

		        if(x1 != -1)
		        {
			        if(y1 < x1)
			        {
			            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
						throw (new MediatorDomException(err_msg));
					}

			        String sub1 = body_str.substring(x1,
			                						 y1);
			        int x2 = 0;
			        int y2 = sub1.indexOf("?>");//$NON-NLS-1$

			        if(y2 != -1)
			        {
			            if(y2 < x2)
				        {
				            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
							throw (new MediatorDomException(err_msg));
						}

			            y2 += "?>".length();//$NON-NLS-1$
				        String sub2 = sub1.substring(x2,
				                					 y2);
				        StringBuffer temp_buffer = new StringBuffer();
				        temp_buffer.append(sub2);
						string_list.add(new StringThing(temp_buffer.toString(), null));
			        }
		        }
	        }

	        org.w3c.dom.Element doc_ele = soap_dom.getDocumentElement();
	        boolean found_soap_parameters = checkNode((Node)doc_ele,
	                  								  soap_action,
	                  								  string_list);

	        if(found_soap_parameters)
	        {
	            rtn = true;
	        }
	    }
	    catch(Throwable thr)
	    {
	        thr.printStackTrace();

	        if(thr instanceof MediatorDomException)
	        {
	            throw ((MediatorDomException)thr);
	        }
	        else
	        {
	            throw (new MediatorDomException(thr.getMessage()));
	        }
	    }

	    return (rtn);
	}

	private final boolean checkNode(Node 		kid_node,
	        					 	String		soap_action,
	        					 	List 		string_list)
								 				 	   	   throws MediatorDomException
	{
	    boolean rtn = false;

	    StringBuffer t1 = new StringBuffer();

	    if(kid_node.getNodeType() == Node.ELEMENT_NODE)
	    {
	        t1.append('<');//$NON-NLS-1$
	    	t1.append(kid_node.getNodeName());
	    }
	    else if(kid_node.getNodeType() == Node.TEXT_NODE)
	    {
			StringBuffer reverse_path = new StringBuffer();
			Node parent_node = kid_node.getParentNode();

			while(parent_node != null)
			{
			    if(parent_node.getNodeName().equals("#document"))//$NON-NLS-1$
			    {
			        break;
			    }

			    reverse_path.append(parent_node.getNodeName());
			    parent_node = parent_node.getParentNode();
			}

			StringBuffer temp_buffer = new StringBuffer();
			temp_buffer.append(soap_action);
			temp_buffer.append(reverse_path.toString());
			temp_buffer.append(m_CURRENT_TIME_MILLIS);
			temp_buffer.append(kid_node.getNodeValue());

			String param = getParameter(m_new_soap_map,
			        					temp_buffer.toString());

	        t1.append(kid_node.getNodeValue());
	        StringThing new_string_thing = new StringThing(t1.toString(),
	                									   param);
	        string_list.add(new_string_thing);
	        rtn = true;
	        return (rtn);
	    }
	    else if(kid_node.getNodeType() == Node.COMMENT_NODE)
	    {
	        t1.append('<');//$NON-NLS-1$
	        t1.append("!--");//$NON-NLS-1$
	        t1.append(kid_node.getNodeValue());
	        t1.append("--");//$NON-NLS-1$
	        t1.append('>');//$NON-NLS-1$
	        string_list.add(new StringThing(t1.toString(), null));
	        return (rtn);
	    }
	    else
	    {
	        t1.append('<');//$NON-NLS-1$
	        t1.append(kid_node.getNodeName());
	    }

		org.w3c.dom.NamedNodeMap node_map = kid_node.getAttributes();
		if(node_map != null)
		{
		    for(int a=0; a<node_map.getLength(); ++a)
		    {
		        Node attr_node = node_map.item(a);
		        t1.append(' ');//$NON-NLS-1$
		        t1.append(attr_node.getNodeName());
		        t1.append("=\"");//$NON-NLS-1$
		        t1.append(attr_node.getNodeValue());
		        t1.append('\"');//$NON-NLS-1$
		    }
		}

		if(!kid_node.hasChildNodes())
		{
	    	t1.append("/>");//$NON-NLS-1$
	    	string_list.add(new StringThing(t1.toString(), null));
	    	return (rtn);
		}

		t1.append('>');//$NON-NLS-1$
	    string_list.add(new StringThing(t1.toString(), null));

	    if(kid_node.hasChildNodes())
	    {
	        NodeList kid_list = kid_node.getChildNodes();

	        for(int a=0; a<kid_list.getLength(); ++a)
	        {
	            if(kid_list.getLength() == 1)
	            {
	        		boolean found_soap_parameters = checkNode(kid_list.item(a),
	        	    	      								  soap_action,
	            	    	  								  string_list);

	        		if(found_soap_parameters)
	        		{
	        		    rtn = true;
	        		}
	            }
	            else if(kid_list.getLength() > 1)
	            {
	                if(kid_list.item(a).getNodeType() != Node.TEXT_NODE)
	                {
	                    boolean found_soap_parameters = checkNode(kid_list.item(a),
		        	    	      								  soap_action,
	    	        	    	  								  string_list);

	                    if(found_soap_parameters)
		        		{
		        		    rtn = true;
		        		}
	                }
	            }
	        }
	    }

	    StringBuffer t2 = new StringBuffer();
	    t2.append("</");//$NON-NLS-1$
	    t2.append(kid_node.getNodeName());
	    t2.append('>');//$NON-NLS-1$
	    string_list.add(new StringThing(t2.toString(), null));
	    return (rtn);
	}

	private final String getHeaderStringValue(String 	header_name,
	        								  String 	string_str)
															   	  throws MediatorDomException
   {
	    String rtn = "";//$NON-NLS-1$

	    try
	    {
	        if(string_str.indexOf(header_name) != -1)
            {
                int x3 = string_str.indexOf(header_name);

                if(x3 == -1)
                {
                    return (rtn);
                }

                int y3 = string_str.length();

                if(y3 < x3)
		        {
		            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
					throw (new MediatorDomException(err_msg));
				}

				String sub3 = string_str.substring(x3,
				        						   y3);

				int x4 = 0;
				int y4 = sub3.indexOf("\n");//$NON-NLS-1$

				if(y4 < x4)
		        {
		            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
					throw (new MediatorDomException(err_msg));
				}

				String sub4 = string_str.substring(x4,
				        						   y4);

				while(sub4.startsWith(" "))//$NON-NLS-1$
				{
				    int x5 = 1;
				    int y5 = sub4.length();

				    if(y5 < x5)
			        {
			            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
						throw (new MediatorDomException(err_msg));
					}

				    sub4 = sub4.substring(x5,
				            			  y5);
				}

				while(sub4.endsWith("\r"))//$NON-NLS-1$
				{
				    int x6 = 0;
				    int y6 = sub4.length()-1;

				    if(y6 < x6)
			        {
			            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
						throw (new MediatorDomException(err_msg));
					}

				    sub4 = sub4.substring(x6,
				            			  y6);
				}

				rtn = sub4;
            }
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof MediatorDomException)
	        {
	            throw ((MediatorDomException)thr);
	        }
	        else
            {
	            throw (new MediatorDomException(thr.getMessage()));
            }
	    }

		return (rtn);
   }

	private final void handleMultiPartRequest(Element 		original_body_in_node,
											  Element 		clone_body_in_node,
											  String		request_uri_str)
																		   throws MediatorDomException
   {
	    try
	    {
	        if(!clone_body_in_node.hasChildren())
	        {
	            return;
	        }

			List body_strings = clone_body_in_node.getElementsByTagName("string");//$NON-NLS-1$

			if(body_strings.size() == 0)
			{
			    return;
			}

			List string_list = (List)new ArrayList();
	        boolean found_soap_parameters = false;
			boolean all_is_good = true;

			for(int a=0; a<body_strings.size(); ++a)
			{
			    Element string_node = (Element)body_strings.get(a);

			    if(!string_node.hasValue())
			    {
			        continue;
			    }

			    ElmtVal string_value = string_node.getElmtVal();

			    if(string_value == null)
		        {
		            continue;
				}

			    String string_str = string_value.getValueString();
			    String string_param = string_node.getAttributeValue("parameter");//$NON-NLS-1$
			    string_list.add(new StringThing(string_str, string_param));

			    if((string_str.indexOf("Content-Type:") != -1) || (string_str.indexOf("Content-type:") != -1)//$NON-NLS-1$ //$NON-NLS-2$
					|| (string_str.indexOf("content-Type:") != -1) || (string_str.indexOf("content-type:") != -1))//$NON-NLS-1$ //$NON-NLS-2$
			    {
			        if((string_str.indexOf("text/xml") != -1) || (string_str.indexOf("text/soap+xml") != -1)//$NON-NLS-1$ //$NON-NLS-2$
						|| (string_str.indexOf("text/soap") != -1) || (string_str.indexOf("application/xml") != -1)//$NON-NLS-1$ //$NON-NLS-2$
						|| (string_str.indexOf("application/soap+xml") != -1) || (string_str.indexOf("application/soap") != -1))//$NON-NLS-1$ //$NON-NLS-2$
			        {
			            try
						{
				            ++a;
				            Element string_node2 = (Element)body_strings.get(a);

						    if(!string_node2.hasValue())
						    {
						        all_is_good = false;
						        break;
						    }

						    ElmtVal string_value2 = string_node2.getElmtVal();
						    String string_str2 = string_value2.getValueString();

				            Document soap_dom = createDOM(string_str2);

				            if(string_str2.startsWith("<?"))//$NON-NLS-1$
					        {
						        int x1 = string_str2.indexOf("<?");//$NON-NLS-1$
						        int y1 = string_str2.length();

						        if(x1 != -1)
						        {
							        if(y1 < x1)
							        {
							            all_is_good = false;
						        		break;
									}

							        String sub1 = string_str2.substring(x1,
							                						 y1);
							        int x2 = 0;
							        int y2 = sub1.indexOf("?>");//$NON-NLS-1$

							        if(y2 != -1)
							        {
							            if(y2 < x2)
								        {
								            all_is_good = false;
						        			break;
										}

							            y2 += "?>".length();//$NON-NLS-1$
								        String sub2 = sub1.substring(x2,
								                					 y2);
								        StringBuffer temp_buffer = new StringBuffer();
								        temp_buffer.append(sub2);
										string_list.add(new StringThing(temp_buffer.toString(), null));
							        }
						        }
					        }

				            String soap_action = getHeaderStringValue("SOAPAction:",//$NON-NLS-1$
				                    								  string_str);

				            if(soap_action.equals("") || soap_action.equals("\"\""))//$NON-NLS-1$ //$NON-NLS-2$
				            {
				                String content_type_value = getHeaderStringValue("Content-Type:",//$NON-NLS-1$
				                    								 	   		 string_str);
				                if(content_type_value.equals(""))//$NON-NLS-1$
				                {
				                    content_type_value = getHeaderStringValue("Content-type:",//$NON-NLS-1$
				                    								 		  string_str);
								}

				                if(content_type_value.equals(""))//$NON-NLS-1$
				                {
				                    content_type_value = getHeaderStringValue("content-Type:",//$NON-NLS-1$
				                    								 		  string_str);
								}

				                if(content_type_value.equals(""))//$NON-NLS-1$
				                {
				                    content_type_value = getHeaderStringValue("content-type:",//$NON-NLS-1$
				                    								 		  string_str);
								}

				                if(content_type_value.equals(""))//$NON-NLS-1$
				                {
				                    all_is_good = false;
						        	break;
				                }

				                soap_action = getSOAPAction(content_type_value);

				                if(soap_action.equals(m_CURRENT_TIME_MILLIS))
						        {
									soap_action = request_uri_str;
						        }
				            }

							found_soap_parameters = checkNode((Node)soap_dom.getDocumentElement(),
															  soap_action,
															  string_list);
						}
			            catch(Throwable thr)
			            {
			                all_is_good = false;
						    break;
			            }
			        }
			    }
			}

	        if( all_is_good && found_soap_parameters && (string_list.size() > 0) )
			{
			    try
			    {
			        original_body_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
                	domCentral.removeNestedStrings(original_body_in_node,
                        					   	   true);
					original_body_in_node.removeAllChildren();
			        original_body_in_node.removeValue();

					for(int s=0; s<string_list.size(); ++s)
					{
					    StringThing st = (StringThing)string_list.get(s);
					    Element str_ele = m_sdom.createElement("string", null);//$NON-NLS-1$
					    str_ele.setElmtVal(st.getValue());

					    if(st.getParameterName() != null)
					    {
					        str_ele.setAttribute("parameter", st.getParameterName());//$NON-NLS-1$
					    }

					    original_body_in_node.addChild(str_ele);
					}
				}
			    catch(SDOMException se)
			    {
			        throw (new MediatorDomException(se.getMessage()));
			    }
			}
	    }
		catch(Throwable thr)
	    {
	        if(thr instanceof MediatorDomException)
	        {
	            throw ((MediatorDomException)thr);
	        }
	        else
            {
	            throw (new MediatorDomException(thr.getMessage()));
            }
	    }
   }

	private final void processSOAPBody(Element 		original_body_in_node,
	        						   Element 		clone_body_in_node,
	        						   String		soap_action,
	        						   String		content_type)
														   		throws MediatorDomException
	{
	    try
	    {
	        if(	(original_body_in_node == null)
				||
				(clone_body_in_node == null))
		    {
				String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_BODY_IN_NULL");
				throw (new MediatorDomException(err_msg));
		    }

	        if(content_type == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_NULL_CONT");
				throw (new MediatorDomException(err_msg));
	        }

	        if(content_type.equals(""))//$NON-NLS-1$
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_EMPTY_STR");
				throw (new MediatorDomException(err_msg));
	        }

			if(!clone_body_in_node.hasValue() && clone_body_in_node.hasChildren())
	        {
			    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_BODY_IN_ZE");
			    throw (new MediatorDomException(err_msg));
	        }

		    ElmtVal in_val = clone_body_in_node.getElmtVal();

            if(in_val == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_IN_VALUE_STR");
    	        throw (new MediatorDomException(err_msg));
			}

			String body_str = in_val.getValueString();

			if(body_str == null)
			{
			    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_IN_VALUE_STR");
    	        throw (new MediatorDomException(err_msg));
			}

			if(body_str.equals(""))//$NON-NLS-1$
		    {
		        return;
		    }

			List string_list = (List)new ArrayList();
			boolean found_soap_parameters = false;

			if(	content_type.startsWith("text/xml") || content_type.startsWith("text/soap+xml")//$NON-NLS-1$ //$NON-NLS-2$
				|| content_type.startsWith("text/soap") || content_type.startsWith("application/xml")//$NON-NLS-1$ //$NON-NLS-2$
				|| content_type.startsWith("application/soap+xml") || content_type.startsWith("application/soap"))//$NON-NLS-1$ //$NON-NLS-2$
			{
			    Document soap_dom = createDOM(body_str);
				found_soap_parameters = stringFragmentSOAPBody(clone_body_in_node,
        			   				   						   soap_dom,
        			   				   						   soap_action,
        			   				   						   string_list);
			}
			else
			{
			    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_UNKNOWN_HTTP_BODY");
			    throw (new MediatorDomException(err_msg));
			}

			if(found_soap_parameters && (string_list.size() > 0))
			{
			    try
			    {
			        original_body_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
                	domCentral.removeNestedStrings(original_body_in_node,
                        					   	   true);
					original_body_in_node.removeAllChildren();
			        original_body_in_node.removeValue();

					for(int s=0; s<string_list.size(); ++s)
					{
					    StringThing st = (StringThing)string_list.get(s);
					    Element str_ele = m_sdom.createElement("string", null);//$NON-NLS-1$
					    str_ele.setElmtVal(st.getValue());

					    if(st.getParameterName() != null)
					    {
					        str_ele.setAttribute("parameter", st.getParameterName());//$NON-NLS-1$
					    }

					    original_body_in_node.addChild(str_ele);
					}
				}
			    catch(SDOMException se)
			    {
			        throw (new MediatorDomException(se.getMessage()));
			    }
			}
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof MediatorDomException)
	        {
	            throw ((MediatorDomException)thr);
	        }
	        else
            {
	            throw (new MediatorDomException(thr.getMessage()));
            }
	    }
	}

	private final Document createDOM(String soap_str)
												  throws MediatorDomException
	{
	    Document rtn = null;

	    try
	    {
			DocumentBuilderFactory bob_the_builder_factory = DocumentBuilderFactory.newInstance();
			bob_the_builder_factory.setCoalescing(true);
			bob_the_builder_factory.setExpandEntityReferences(false);
			bob_the_builder_factory.setIgnoringComments(false);
			bob_the_builder_factory.setIgnoringElementContentWhitespace(true);
			bob_the_builder_factory.setNamespaceAware(false);
			bob_the_builder_factory.setValidating(false);
			DocumentBuilder bob_the_builder = bob_the_builder_factory.newDocumentBuilder();
			rtn = bob_the_builder.parse(new InputSource(new StringReader(soap_str)));
	    }
	    catch(Throwable thr)
	    {
	        if(thr instanceof MediatorDomException)
	        {
	            throw ((MediatorDomException)thr);
	        }
	        else
            {
	            throw (new MediatorDomException(thr.getMessage()));
            }
	    }

	    return (rtn);
	}

	private final String getSOAPAction(String content_type)
												 		  throws MediatorDomException
	{
	    String rtn = "";//$NON-NLS-1$

	    if(content_type == null)
	    {
			String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_CONT_NULL");
			throw (new MediatorDomException(err_msg));
		}

	    if(content_type.equals(""))//$NON-NLS-1$
	    {
	        String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_CONT_EMP_STR");
			throw (new MediatorDomException(err_msg));
	    }

	    if(	(content_type.startsWith("text/xml") || content_type.startsWith("text/soap+xml")//$NON-NLS-1$ //$NON-NLS-2$
	            || content_type.startsWith("text/soap") || content_type.startsWith("application/xml")//$NON-NLS-1$ //$NON-NLS-2$
	            || content_type.startsWith("application/soap+xml") || content_type.startsWith("application/soap"))//$NON-NLS-1$ //$NON-NLS-2$
			&&
			(content_type.indexOf("action=") != -1))//$NON-NLS-1$
		{
		    int x1 = content_type.indexOf("action=") + "action=".length();//$NON-NLS-1$ //$NON-NLS-2$
		    int y1 = content_type.length();

		    if(y1 < x1)
			{
			    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
		        throw (new MediatorDomException(err_msg));
			}

			String sub1 = content_type.substring(x1,
			        							 y1);

			int x2 = 0;
			int y2 = sub1.length();

			if(sub1.indexOf(';') != -1)//$NON-NLS-1$
			{
			    y2 = sub1.indexOf(';');//$NON-NLS-1$
			}

			if(y2 < x2)
			{
			    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");
		        throw (new MediatorDomException(err_msg));
			}

			String sub2 = sub1.substring(x2,
										 y2);

			if(sub2.endsWith("\n"))//$NON-NLS-1$
			{
			    int x3 = 0;
			    int y3 = sub2.length() - 1;

			    if(y3 < x3)
				{
				    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");;
			        throw (new MediatorDomException(err_msg));
				}

				sub2 = sub2.substring(x3,
									  y3);
			}

			if(sub2.endsWith("\r"))//$NON-NLS-1$
			{
			    int x4 = 0;
			    int y4 = sub2.length() - 1;

			    if(y4 < x4)
				{
				    String err_msg = WebMediatorPresentationStrings.get("HTTP_SOAP_MED_IVK_ERR_MSG_SUBSTRING");;
			        throw (new MediatorDomException(err_msg));
				}

				sub2 = sub2.substring(x4,
									  y4);
			}

			rtn = sub2;
		}
	    else if( content_type.startsWith("text/xml") || content_type.startsWith("text/soap+xml")//$NON-NLS-1$ //$NON-NLS-2$
	            || content_type.startsWith("text/soap") || content_type.startsWith("application/xml")//$NON-NLS-1$ //$NON-NLS-2$
	            || content_type.startsWith("application/soap+xml") || content_type.startsWith("application/soap"))//$NON-NLS-1$ //$NON-NLS-2$
	    {
	        rtn = m_CURRENT_TIME_MILLIS;
	    }

		return (rtn);
	}

	private final String getParameter(HashMap 	map,
	        						  String 	value)
	{
	    String rtn = null;

	    if((map == null) || (value == null))
	    {
	        return (rtn);
	    }

	    if(map.containsValue(((Object)value)))
	    {
	        Set keyset = map.keySet();
	        Iterator keys = keyset.iterator();

	        while(keys.hasNext())
	        {
	            Object key = keys.next();
	            Object obj = map.get(key);

	            if(obj.equals(value))
	            {
	            	rtn = (String)key;
	            }
	        }

	        return (rtn);
	    }
	    else
	    {
	        rtn = createParameter(map, value);
	        return (rtn);
	    }
	}

	private final String createParameter(HashMap 	map,
	        							 String		value)
	{
	    String rtn = null;

	    if(	(map == null)
			||
			(value == null))
	    {
	        return (rtn);
	    }

	    String key = createParameterName();
	    map.put(((Object)key),
	            ((Object)value));
	    rtn = key;

	    return (rtn);
	}

	private final String createParameterName()
	{
	    String rtn = null;
	    String temp_str = null;
	    String temp_str2 = null;
	    StringBuffer buffy = null;

	    for(int a=0; ; ++a)
	    {
	        buffy = new StringBuffer();
	    	buffy.append("P_WEB__SOAP_");//$NON-NLS-1$
	    	buffy.append((new Integer(a).toString()));
			temp_str = buffy.toString();
	    	temp_str2 = temp_str.toLowerCase();

	        if(		(!m_old_parameters_map.containsKey((Object)temp_str))
	            &&	(!m_old_parameters_map.containsKey((Object)temp_str2))
				&&	(!m_new_soap_map.containsKey((Object)temp_str))
				&&  (!m_new_soap_map.containsKey((Object)temp_str2))
	        )
	        {
	            rtn = temp_str;
	            return (rtn);
	        }
	    }
	}

	private final class StringThing
	{
	    private String		m_value = null;
	    private String		m_parameter_name = null;

	    private StringThing()
	    {
	    }

	    public StringThing(String	value,
	            		   String	parameter_name)
	    {
	        m_value = value;
	        m_parameter_name = parameter_name;
	    }

	    public final String getValue()
	    {
	        return (m_value);
	    }

	    public final String getParameterName()
	    {
	        return (m_parameter_name);
	    }
	}
}