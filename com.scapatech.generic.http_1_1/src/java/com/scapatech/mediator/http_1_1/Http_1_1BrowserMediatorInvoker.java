package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.w3c.dom.Document;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

public final class Http_1_1BrowserMediatorInvoker
												extends Http_1_1MediatorInvoker
{
	private Document 					m_w3c_DOM = null;
	private XMLDoc 						m_sdom = null;
	private HashMap						m_old_parameters_map = null;
	private Element 					m_new_declare_node = null;
	private final String				m_CURRENT_TIME_MILLIS;
	private HashMap						m_new_browsers_map = null;
	private String						m_browser_parameter_name = null;
	private final String				m_BROWSER_VALUE = "BABEBABE";//$NON-NLS-1$
	private String						m_http_client_val = null;
	private String						m_http_client_parameter_name = null;
	private ArrayList					m_new_add_browsers_node_list = null;
	private HashMap						m_secure_request_map = null;
	private Element						m_first_request = null;
	private Element						m_last_request = null;
	private ArrayList					m_create_add_browser_list = null;
	private ArrayList					m_empty_object_list = null;
	private HashMap						m_new_http_request_handles_map = null;
	private ArrayList 					m_keys_list = null;
	private ArrayList					m_delete_these_list = null;
	private HashMap						m_old_to_new_param_map = null;
	private ArrayList					m_calls_after_run_browser_list = null;

	public Http_1_1BrowserMediatorInvoker()
	{
	    StringBuffer temp_buffer = new StringBuffer();
	    temp_buffer.append("_SCAPA_");//$NON-NLS-1$
	    temp_buffer.append(Long.toString(System.currentTimeMillis()));
	    temp_buffer.append("_SCAPA_");//$NON-NLS-1$
	    m_CURRENT_TIME_MILLIS = temp_buffer.toString();
	    m_empty_object_list = new ArrayList();
	    m_keys_list = new ArrayList();
	    m_delete_these_list = new ArrayList();
	    m_calls_after_run_browser_list = new ArrayList();
	}

	private final String getKey()
	{
		for(;;)
		{
			//create an empty object that will be used to create a unique
			//handle string.

			Object temp_obj = new Object();

			m_empty_object_list.add(temp_obj);

			//need a unique 8 byte string.
			StringBuffer key = new StringBuffer((Integer.toHexString(System.identityHashCode(temp_obj))).toUpperCase());

	        if( ((int)key.length()) <= ((int)8) )
	        {
	        	//need to make it 8 bytes long
	        	//so make it up.
	            key.append("ABCDEF01");//$NON-NLS-1$
	        }//if.

	        key = new StringBuffer(key.substring(0, 8));

	        //check the key is unique.
	        if(!m_keys_list.contains(key.toString()))
	        {
	        	//yes. unique key.

	        	//add to list.
	        	m_keys_list.add(key.toString());

	        	//return it.
	        	return (key.toString());
	        }//if.

	        //no!! key is not unique. this should not happen.
	        //try again.
		}//for.

	}

	public final void execute()
							  throws MediatorDomException, MediatorAbandonException
	{
		displayer.setStatus(TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_DISP_CREATE_BROWSER"));

		if(domCentral == null)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}

		domCentral.requestLock(this);
		displayer.setStatus(TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_DISP_START_PROC"));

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
				String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CANT_FIND_DECL");
				throw (new MediatorDomException(err_msg));
			}
			if(declare_list.size() != 1)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_INCOR_NO_DECL");
				throw (new MediatorDomException(err_msg));
			}

			m_new_declare_node = (Element)declare_list.get(0);
			m_old_parameters_map = new HashMap();
			m_new_browsers_map = new HashMap();
			m_new_add_browsers_node_list = new ArrayList();
			m_secure_request_map = new HashMap();
			m_create_add_browser_list = new ArrayList();
			m_new_http_request_handles_map = new HashMap();
			m_old_to_new_param_map = new HashMap();

			if(m_new_declare_node.hasChildren())
			{
			    List parameter_list = m_new_declare_node.getElementsByTagName("parameter");//$NON-NLS-1$

			    if(parameter_list != null)
			    {
			        for(int a=0; a<parameter_list.size(); ++a)
			        {
			            Element parameter_element = (Element)((Element)parameter_list.get(a)).clone();
			            Attribute param_attr = parameter_element.getAttribute("name");//$NON-NLS-1$

			            if(param_attr == null)
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NULL");
							throw (new MediatorDomException(err_msg));
			            }

			            String param_name_str = param_attr.getValue();

			            if(param_name_str == null)
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NULL_VALUE");
							throw (new MediatorDomException(err_msg));
			            }

			            if(param_name_str.equals(""))
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NO_NAME");
							throw (new MediatorDomException(err_msg));
			            }

			            if(parameter_element.hasChildren())
			            {
			                List sampled_list = parameter_element.getElementsByTagName("sampled");//$NON-NLS-1$

			                if(sampled_list == null)
			                {
			                    String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NULL_SAMP");
								throw (new MediatorDomException(err_msg));
			                }

		                    if(sampled_list.size() != 1)
			        	    {
			        	        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_WRONG_NO_SAMP");
			        	        throw (new MediatorDomException(err_msg));
			        	    }

			        	    Element sampled_element = (Element)((Element)sampled_list.get(0)).clone();
							domCentral.removeNestedStrings(sampled_element,
							        					   true);

			        	    if(!sampled_element.hasValue())
			        	    {
			        	        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_SAMP_NO_VALUE");
								throw (new MediatorDomException(err_msg));
			        	    }

		        	        ElmtVal sampl_val = sampled_element.getElmtVal();

		        	        if(sampl_val == null)
		        	        {
		        	            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_SAMP_NULL_VALUE");
			        	        throw (new MediatorDomException(err_msg));
							}

		        	        String param_sampled_str = sampl_val.getValueString();

		        	        m_old_parameters_map.put(((Object)param_name_str),
		        	                				 ((Object)param_sampled_str));
			            }
			            else
						{
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NO_CHILD");
							throw (new MediatorDomException(err_msg));
						}
			        }
			    }
			}

			List execute_list = m_sdom.getElementsByTagName("execute");//$NON-NLS-1$

			if(execute_list == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CANT_FIND_EXEC");
				throw (new MediatorDomException(err_msg));
			}

			if(execute_list.size() != 1)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_INCORR_NO_EXEC");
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
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CALL_NULL");
							throw (new MediatorDomException(err_msg));
			            }

			        	String call_name_str = proc_attr.getValue();

						if(call_name_str == null)
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CALL_NULL_PROC");
							throw (new MediatorDomException(err_msg));
			            }

						if(call_name_str.equals(""))
			            {
			                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CALL_NO_PROC");
							throw (new MediatorDomException(err_msg));
			            }

			        	if(call_name_str.equals("httpCreateRequest"))//$NON-NLS-1$
			        	{
			        	    if(m_first_request == null)
			        	    {
			        	    	m_first_request = call_node;
			        	    }

							m_last_request = call_node;

			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        	    if(data_list == null)
			        	    {
			        	        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CALL_ZERO_DATA");
								throw (new MediatorDomException(err_msg));
			        	    }

		        	        if(!(data_list.size() >= 5))
		        	        {
		        	            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CALL_INC_NO_DATA");
								throw (new MediatorDomException(err_msg));
		        	    	}

		        	        Element client_data_node = (Element)data_list.get(0);
	        	            Element handle_data_node = (Element)data_list.get(9);
	        	            List client_in_list = client_data_node.getElementsByTagName("in");//$NON-NLS-1$
        	                List handle_out_list = handle_data_node.getElementsByTagName("out");//$NON-NLS-1$

        	                if((client_in_list == null) || (handle_out_list == null))
        	                {
								String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ZERO_IN_OUT");
								throw (new MediatorDomException(err_msg));
        	                }

    	                    if((client_in_list.size() != 1) || (handle_out_list.size() != 1))
    	                    {
								String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_INCO_NO_IN_OUT");
								throw (new MediatorDomException(err_msg));
    	                    }

    	                    Element client_in_node = (Element)((Element)client_in_list.get(0)).clone();
	                        Element handle_out_node = (Element)((Element)handle_out_list.get(0)).clone();
	                        domCentral.removeNestedStrings(client_in_node,
	                                					   true);
						    domCentral.removeNestedStrings(handle_out_node,
	                                					   true);

							if(!client_in_node.hasValue() || !handle_out_node.hasValue())
						    {
							    String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_OUT_NO_VALUE");
								throw (new MediatorDomException(err_msg));
						    }

							ElmtVal client_in_val = client_in_node.getElmtVal();
					        ElmtVal handle_out_val = handle_out_node.getElmtVal();

					        if((client_in_val == null) || (handle_out_val == null))
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_OUT_NULL_VALUE");
						        throw (new MediatorDomException(err_msg));
							}

							Attribute param_attr = handle_out_node.getAttribute("parameter");//$NON-NLS-1$

				            if(param_attr == null)
				            {
				                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_OUT_NULL_PARAM");
								throw (new MediatorDomException(err_msg));
				            }

				            String param_name_str = param_attr.getValue();

				            if(param_name_str == null)
				            {
				                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_OUT_NULL_PARAM_VALUE");
								throw (new MediatorDomException(err_msg));
				            }

				            if(param_name_str.equals(""))//$NON-NLS-1$
				            {
				                String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_OUT_NO_PARAM");
								throw (new MediatorDomException(err_msg));
				            }

							String new_parameter_name = createHTTPRequestParameterName();
							String new_parameter_value = getKey();

							StringBuffer temp_value_buffer = new StringBuffer();
							temp_value_buffer.append("");//$NON-NLS-1$
							temp_value_buffer.append(m_CURRENT_TIME_MILLIS);
							temp_value_buffer.append(new_parameter_value);
							m_new_http_request_handles_map.put(new_parameter_name,
															   temp_value_buffer.toString());
							handle_out_node = (Element)handle_out_list.get(0);
							handle_out_val = handle_out_node.getElmtVal();
							handle_out_val.setValue(new_parameter_value);
							m_old_to_new_param_map.put(param_name_str,
													   new_parameter_name);

							Attribute old_param_attr = handle_out_node.getAttribute("parameter");//$NON-NLS-1$

							if(old_param_attr != null)
							{
								String old_parameter_name = old_param_attr.getValue();

								if(old_parameter_name != null)
								{
									if(!old_parameter_name.equalsIgnoreCase(""))//$NON-NLS-1$
									{
										if(!m_delete_these_list.contains(old_parameter_name))
										{
											m_delete_these_list.add(old_parameter_name);
										}
									}
								}
							}

					        handle_out_node.setAttribute("parameter",//$NON-NLS-1$
					        							 new_parameter_name);
					        String client_str = client_in_val.getValueString();
					        String handle_str = handle_out_val.getValueString();

					        String client_parameter_val = client_in_node.getAttributeValue("parameter");//$NON-NLS-1$
					        String handle_parameter_val = handle_out_node.getAttributeValue("parameter");//$NON-NLS-1$

					        if((client_parameter_val == null) || (handle_parameter_val == null))
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_OUT_NULL_PAR_VA");
						        throw (new MediatorDomException(err_msg));
					        }

					        if(client_parameter_val.equals("") || handle_parameter_val.equals(""))//$NON-NLS-1$ //$NON-NLS-2$
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_OUT_EMPTY");
						        throw (new MediatorDomException(err_msg));
					        }

					        if(m_http_client_parameter_name == null)
					        {
					        	m_http_client_parameter_name = client_parameter_val;
					        }

					        if(m_http_client_val == null)
					        {
								m_http_client_val = client_str;
					        }

							if(m_browser_parameter_name == null)
							{
							    StringBuffer temp_buff = new StringBuffer();
							    temp_buff.append("");//$NON-NLS-1$
							    temp_buff.append(m_CURRENT_TIME_MILLIS);
							    temp_buff.append(m_BROWSER_VALUE);

							    m_browser_parameter_name = createParameter(m_new_browsers_map,
							            								   temp_buff.toString());

							    if(m_browser_parameter_name == null)
							    {
							        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CREATE_PARAM");
									throw (new MediatorDomException(err_msg));
							    }
							}

							m_create_add_browser_list.add(new StringThing(handle_str, handle_parameter_val));
			        	}
			        	else if(call_name_str.equals("httpRunRequest"))//$NON-NLS-1$
			        	{
			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        	    if(data_list == null)
			        	    {
			        	        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CALL_ZERO_DATA");
								throw (new MediatorDomException(err_msg));
			        	    }

		        	        if(!(data_list.size() >= 2))
		        	        {
		        	            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_INC_NO_RUN_REQU");
								throw (new MediatorDomException(err_msg));
		        	    	}

		        	        Element handle_data_node = (Element)data_list.get(0);
		        	        Element secure_data_node = (Element)data_list.get(1);
		        	        List handle_in_list = handle_data_node.getElementsByTagName("in");//$NON-NLS-1$
	        	            List secure_in_list = secure_data_node.getElementsByTagName("in");//$NON-NLS-1$

        	                if((handle_in_list == null) || (secure_in_list == null))
        	                {
								String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_DATA_ZERO_CHILD");
								throw (new MediatorDomException(err_msg));
        	                }

    	                    if((handle_in_list.size() != 1) || (secure_in_list.size() != 1))
    	                    {
								String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_INCOR_NO_IN");
								throw (new MediatorDomException(err_msg));
    	                    }

    	                    Element handle_in_node = (Element)((Element)handle_in_list.get(0)).clone();
    	                    Element secure_in_node = (Element)((Element)secure_in_list.get(0)).clone();
    	                    domCentral.removeNestedStrings(handle_in_node,
	                                					   true);
	                        domCentral.removeNestedStrings(secure_in_node,
	                                					   true);

							if(!handle_in_node.hasValue() || !secure_in_node.hasValue())
						    {
							    String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_NO_VALUE");
								throw (new MediatorDomException(err_msg));
						    }

							ElmtVal handle_in_val = handle_in_node.getElmtVal();
							ElmtVal secure_in_val = secure_in_node.getElmtVal();

					        if((handle_in_val == null) || (secure_in_val == null))
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_NULL_VALUE");
						        throw (new MediatorDomException(err_msg));
							}

					        String handle_str = handle_in_val.getValueString();
					        String secure_str = secure_in_val.getValueString();
					        String handle_parameter_val = handle_in_node.getAttributeValue("parameter");//$NON-NLS-1$

					        if(handle_parameter_val == null)
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_NULL_PARAM");
						        throw (new MediatorDomException(err_msg));
					        }

					        if(handle_parameter_val.equals(""))//$NON-NLS-1$
					        {
					            String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_IN_EMPTY_VALUE");
						        throw (new MediatorDomException(err_msg));
					        }

					        Object temp_obj = m_old_to_new_param_map.get(handle_parameter_val);

					        if(temp_obj == null)
					        {
					        	StringBuffer err_msg = new StringBuffer();
					        	err_msg.append(TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_MAP_OLD_PARAM"));
					        	err_msg.append(" [");
					        	err_msg.append(handle_parameter_val);
					        	err_msg.append("] ");
					        	err_msg.append(TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_MAP_OLD_PARAM1"));
					        	throw (new MediatorDomException(err_msg.toString()));
					        }

					        String new_parameter_name = (String)temp_obj;
					        String secure_parameter_val = secure_in_node.getAttributeValue("parameter");//$NON-NLS-1$
							m_secure_request_map.put((Object)new_parameter_name,
							        				 (Object)(new StringThing(secure_str, secure_parameter_val)));
			        	    execute_node.removeChild(call_node);
			        	}
			        	else if(call_name_str.equals("httpDestroyRequest"))//$NON-NLS-1$
			        	{
			        	    execute_node.removeChild(call_node);
			        	}
			        	else if(call_name_str.equals("httpCreateBrowser") || call_name_str.equals("httpRunBrowser")//$NON-NLS-1$ //$NON-NLS-2$
			        			|| call_name_str.equals("httpDestroyBrowser") || call_name_str.equals("httpAddRequestToBrowser")//$NON-NLS-1$ //$NON-NLS-2$
								|| call_name_str.equals("httpEmptyBrowser"))//$NON-NLS-1$
			        	{
			        		String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CONTAIN_API_CALLS");
							throw (new MediatorDomException(err_msg));
			        	}
			        	else
			        	{
			        		List data_elements = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        		if(data_elements == null)
			        		{
			        			continue;
			        		}

			        		if(!(data_elements.size() > 0))
			        		{
			        			continue;
			        		}

			        		for(int b=0; b<data_elements.size(); ++b)
			        		{
			        			Element call_data_node = (Element)data_elements.get(b);
			        			List call_data_in_list = call_data_node.getElementsByTagName("in");//$NON-NLS-1$

			        			if(call_data_in_list != null)
			        			{
			        				if(call_data_in_list.size() > 0)
			        				{
			        					Element call_data_in_node = (Element)call_data_in_list.get(0);

				        				String call_data_parameter_string = call_data_in_node.getAttributeValue("parameter");//$NON-NLS-1$

					        			if(call_data_parameter_string == null)
					        			{
					        				continue;
					        			}

					        			if(call_data_parameter_string.equalsIgnoreCase(""))//$NON-NLS-1$
					        			{
					        				continue;
					        			}

					        			if(m_old_to_new_param_map.containsKey(call_data_parameter_string))
					        			{
					        				execute_node.removeChild(call_node);
			        						m_calls_after_run_browser_list.add(call_node);
					        				String new_data_parameter_name = (String)m_old_to_new_param_map.get(call_data_parameter_string);
					        				call_data_in_node.setAttribute("parameter",//$NON-NLS-1$
					        											   new_data_parameter_name);
					        			}
					        		}
			        			}
			        		}
			        	}
			        }
			    }
			}

			List param_list = m_new_declare_node.getElementsByTagName("parameter");//$NON-NLS-1$

			if(param_list != null)
			{
				if(param_list.size() > 0)
				{
					for(int a=0; a<param_list.size(); ++a)
					{
						Element parameter_element = (Element)param_list.get(a);
						Attribute parameter_attribute = parameter_element.getAttribute("name");//$NON-NLS-1$

						if(parameter_attribute == null)
						{
							String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NULL");
							throw (new MediatorDomException(err_msg));
						}

						String parameter_name = parameter_attribute.getValue();

						if(parameter_name == null)
						{
							String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_PARAM_NULL");
							throw (new MediatorDomException(err_msg));
						}

						if(m_delete_these_list.contains(parameter_name))
						{
							m_new_declare_node.removeChild(parameter_element);
						}
					}
				}
			}

			if(!m_new_browsers_map.isEmpty())
			{
			    buildParameters(m_new_browsers_map);
			}

			if(!m_new_http_request_handles_map.isEmpty())
			{
				buildParameters(m_new_http_request_handles_map);
			}

			if(m_create_add_browser_list.size() > 0)
			{
				for(int a=0; a<m_create_add_browser_list.size(); ++a)
				{
				    StringThing st = (StringThing)m_create_add_browser_list.get(a);
					Element new_call_node = createAddRequestToBrowserNode(st.getParameterName(),
									        						   	  st.getValue());
					m_new_add_browsers_node_list.add(new_call_node);
				}
			}

			if(m_new_add_browsers_node_list.size() > 0)
			{
			    if((m_first_request == null) || (m_last_request == null))
			    {
			        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ADD_HTTPREQUEST");
			        throw (new MediatorDomException(err_msg));
			    }

			    int first_index = 0;
			    int last_index = 0;
			    Object ob1 = null;
			    Object ob2 = null;

			    List kids_list = execute_node.getChildren();

			    if(kids_list == null)
			    {
			        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ADD_HTTP_EXEC");
			        throw (new MediatorDomException(err_msg));
			    }

			    if(!(kids_list.size() > 1))
			    {
			        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ADD_HTTP_EXEC_NO_CHILD");
			        throw (new MediatorDomException(err_msg));
			    }

			    for(int a=0; a<kids_list.size(); ++a)
			    {
			        if(((Element)kids_list.get(a)).equals(m_first_request))
			        {
			            first_index = a;
			            ob1 = kids_list.get(a);
			        }

			        if(((Element)kids_list.get(a)).equals(m_last_request))
			        {
			            last_index = a + 2;
			            ob2 = kids_list.get(a);
			        }
			    }

			    execute_node.addChild(first_index,
			            			  createCreateBrowserNode(m_http_client_parameter_name, m_http_client_val));

			    int temp_index = last_index;
			    for(int a=0; a<m_new_add_browsers_node_list.size(); ++a)
			    {
			    	Element add_me = (Element)m_new_add_browsers_node_list.get(a);
			    	execute_node.addChild(temp_index,
			    	        			  add_me);
			    	++temp_index;
			    }

			    int run_index = last_index + m_new_add_browsers_node_list.size();

			    execute_node.addChild(run_index,
			            			  createRunBrowserNode());

				for(int a=0; a<m_calls_after_run_browser_list.size(); ++a)
				{
					execute_node.addChild((run_index+2+a),
										  ((Element)m_calls_after_run_browser_list.get(a)));
				}

			    int destroy_index = run_index + 2 + m_calls_after_run_browser_list.size();
			    execute_node.addChild(destroy_index,
			            			  createDestroyBrowserNode());
			}
		}
		catch(Throwable thr)
		{
			displayer.setStatus(TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_DISP_ERR_CREATE_BROW"));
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
			String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_HTTP_FOUND_ZERO");
			throw (new MediatorDomException(err_msg));
		}

		if(execute_DOM_list.getLength() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_HTTP_FOUND_ZERO_EXEC");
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
			String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_HTTP_FOUND_ZERO");
			throw (new MediatorDomException(err_msg));
		}

		if(updated_execute_DOM_list.getLength() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_HTTP_FOUND_ZERO_EXEC");
			throw (new MediatorDomException(err_msg));
		}

		org.w3c.dom.Element updated_declare_DOM = (org.w3c.dom.Element)updated_declare_DOM_list.item(0);
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_declare_DOM.getOwnerDocument().getDocumentElement());
		((com.sun.xml.tree.XmlDocument)m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());
		m_w3c_DOM.getDocumentElement().appendChild(updated_declare_DOM);
		m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);
		domCentral.setChanged(true);
		displayer.setStatus(TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_DISP_COMPLETE_PROC"));
		domCentral.releaseLockWithUpdate(this);
	}

	private final Element createCreateBrowserNode(String		client_parameter_val,
	        									  String		client_str)
																		  throws MediatorDomException
	{
	    Element rtn = null;

	    try
	    {
	        Element call_ele = m_sdom.createElement("call", null);//$NON-NLS-1$
	        call_ele.setAttribute("procedure", "httpCreateBrowser");//$NON-NLS-1$ //$NON-NLS-2$
	        Element data_ele_1 = m_sdom.createElement("data", null);//$NON-NLS-1$
			Element in_ele_1 = m_sdom.createElement("in", null);//$NON-NLS-1$
			in_ele_1.setAttribute("parameter",//$NON-NLS-1$
			        			  client_parameter_val);
			in_ele_1.setElmtVal(client_str);
			data_ele_1.addChild(in_ele_1);
			call_ele.addChild(data_ele_1);
	        Element data_ele_2 = m_sdom.createElement("data", null);//$NON-NLS-1$
	        Element out_ele_2 = m_sdom.createElement("out", null);//$NON-NLS-1$
	        out_ele_2.setAttribute("parameter",//$NON-NLS-1$
			        			   m_browser_parameter_name);
			out_ele_2.setElmtVal(m_BROWSER_VALUE);
			data_ele_2.addChild(out_ele_2);
			call_ele.addChild(data_ele_2);
			rtn = call_ele;
	    }
	    catch(SDOMException se)
	    {
			throw (new MediatorDomException(se.getMessage()));
	    }

	    return (rtn);
	}

	private final Element createAddRequestToBrowserNode(String 		handle_parameter_val,
														String 		handle_str)
																			  throws MediatorDomException
	{
	    Element rtn = null;

	    try
	    {
	        Element call_ele = m_sdom.createElement("call", null);
	        call_ele.setAttribute("procedure", "httpAddRequestToBrowser");//$NON-NLS-1$ //$NON-NLS-2$
	        Element data_ele_1 = m_sdom.createElement("data", null);//$NON-NLS-1$
			Element in_ele_1 = m_sdom.createElement("in", null);//$NON-NLS-1$
			in_ele_1.setAttribute("parameter",//$NON-NLS-1$
			        			  m_browser_parameter_name);
			in_ele_1.setElmtVal(m_BROWSER_VALUE);
			data_ele_1.addChild(in_ele_1);
			call_ele.addChild(data_ele_1);
	        Element data_ele_2 = m_sdom.createElement("data", null);//$NON-NLS-1$
	        Element in_ele_2 = m_sdom.createElement("in", null);//$NON-NLS-1$
	        in_ele_2.setAttribute("parameter",//$NON-NLS-1$
			        			  handle_parameter_val);
			in_ele_2.setElmtVal(handle_str);
			data_ele_2.addChild(in_ele_2);
			call_ele.addChild(data_ele_2);
			Object string_thing_obj = m_secure_request_map.get((Object)handle_parameter_val);

			if(string_thing_obj == null)
			{
			    String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ADD_HTTP_NO_SEC");
			    throw (new MediatorDomException(err_msg));
			}

			StringThing st = (StringThing)string_thing_obj;
			Element data_ele_3 = m_sdom.createElement("data", null);//$NON-NLS-1$
	        Element in_ele_3 = m_sdom.createElement("in", null);//$NON-NLS-1$

	        if(st.getParameterName() != null)
	        {
	        	in_ele_3.setAttribute("parameter",//$NON-NLS-1$
			    	    			  st.getParameterName());
	        }

			in_ele_3.setElmtVal(st.getValue());
			data_ele_3.addChild(in_ele_3);
			call_ele.addChild(data_ele_3);
			rtn = call_ele;
	    }
	    catch(SDOMException se)
	    {
			throw (new MediatorDomException(se.getMessage()));
	    }

	    return (rtn);
	}

	private final Element createRunBrowserNode()
											   throws MediatorDomException
	{
	    Element rtn = null;

	    try
	    {
	        Element call_ele = m_sdom.createElement("call", null);
	        call_ele.setAttribute("procedure", "httpRunBrowser");//$NON-NLS-1$ //$NON-NLS-2$
	        Element data_ele_1 = m_sdom.createElement("data", null);//$NON-NLS-1$
			Element in_ele_1 = m_sdom.createElement("in", null);//$NON-NLS-1$
			in_ele_1.setAttribute("parameter",//$NON-NLS-1$
			        			  m_browser_parameter_name);
			in_ele_1.setElmtVal(m_BROWSER_VALUE);
			data_ele_1.addChild(in_ele_1);
			call_ele.addChild(data_ele_1);
	        Element data_ele_2 = m_sdom.createElement("data", null);//$NON-NLS-1$
	        Element out_ele_2 = m_sdom.createElement("in", null);//$NON-NLS-1$
			out_ele_2.setElmtVal("10");//$NON-NLS-1$
			data_ele_2.addChild(out_ele_2);
			call_ele.addChild(data_ele_2);
			rtn = call_ele;
	    }
	    catch(SDOMException se)
	    {
			throw (new MediatorDomException(se.getMessage()));
	    }

	    return (rtn);
	}

	private final Element createDestroyBrowserNode()
												   throws MediatorDomException
	{
	    Element rtn = null;

	    try
	    {
	        Element call_ele = m_sdom.createElement("call", null);//$NON-NLS-1$
	        call_ele.setAttribute("procedure", "httpDestroyBrowser");//$NON-NLS-1$ //$NON-NLS-2$
	        Element data_ele_1 = m_sdom.createElement("data", null);//$NON-NLS-1$
			Element in_ele_1 = m_sdom.createElement("in", null);//$NON-NLS-1$
			in_ele_1.setAttribute("parameter",//$NON-NLS-1$
			        			  m_browser_parameter_name);
			in_ele_1.setElmtVal(m_BROWSER_VALUE);
			data_ele_1.addChild(in_ele_1);
			call_ele.addChild(data_ele_1);
			rtn = call_ele;
	    }
	    catch(SDOMException se)
	    {
			throw (new MediatorDomException(se.getMessage()));
	    }

	    return (rtn);
	}

	private final void buildParameters(HashMap map)
												  throws MediatorDomException
	{
	    if(map == null)
	    {
	        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_CANT_BUILD_PARAM");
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
				String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_CREATE_NEW_PAR");
				throw (new MediatorDomException(err_msg));
		    }

		    String new_parameter_name = (String)key;
		    String temp_value = (String)value;
		    int a = temp_value.indexOf(m_CURRENT_TIME_MILLIS);

		    if(a == -1)
		    {
		        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ERR_PARAM");
				throw (new MediatorDomException(err_msg));
		    }

		    a += m_CURRENT_TIME_MILLIS.length();
		    int b = temp_value.length();

		    if(b == -1)
		    {
		        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ERR_PARAM_B");
				throw (new MediatorDomException(err_msg));
		    }

		    if(b < a)
		    {
		        String err_msg = TestEditorPlugin.getString("HTTP_BRW_MEDI_INVK_ERR_MSG_ERR_PARAM_SUBS");
				throw (new MediatorDomException(err_msg));
		    }

		    String new_parameter_value = temp_value.substring(a, b);

		    try
		    {
			    Element p_ele = m_sdom.createElement("parameter", null);//$NON-NLS-1$
			    p_ele.setAttribute("name", new_parameter_name);//$NON-NLS-1$
			    p_ele.setAttribute("variable", "yes");//$NON-NLS-1$ //$NON-NLS-2$
			    p_ele.setAttribute("type", "HttpBrowser");//$NON-NLS-1$ //$NON-NLS-2$
			    //p_ele.setAttribute("length", (new Integer(new_parameter_value.length()).toString()));//$NON-NLS-1$
			    Element s_ele = m_sdom.createElement("sampled", null);//$NON-NLS-1$
			    s_ele.setAttribute("intent", "out");//$NON-NLS-1$ //$NON-NLS-2$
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
	    	buffy.append("P_HTTP_1_1__BROWSER_");//$NON-NLS-1$
	    	buffy.append((new Integer(a).toString()));
			temp_str = buffy.toString();
	    	temp_str2 = temp_str.toLowerCase();

	        if(		(!m_old_parameters_map.containsKey((Object)temp_str))
	            &&	(!m_old_parameters_map.containsKey((Object)temp_str2))
				&&	(!m_new_browsers_map.containsKey((Object)temp_str))
				&&  (!m_new_browsers_map.containsKey((Object)temp_str2))
				&&	(!m_new_http_request_handles_map.containsKey((Object)temp_str))
				&&	(!m_new_http_request_handles_map.containsKey((Object)temp_str2))
	        )
	        {
	            rtn = temp_str;
	            return (rtn);
	        }
	    }
	}

	private final String createHTTPRequestParameterName()
	{
	    String rtn = null;
	    String temp_str = null;
	    String temp_str2 = null;
	    StringBuffer buffy = null;

	    for(int a=0; ; ++a)
	    {
	        buffy = new StringBuffer();
	    	buffy.append("P_HTTP_1_1__REQUEST_");//$NON-NLS-1$
	    	buffy.append((new Integer(a).toString()));
			temp_str = buffy.toString();
	    	temp_str2 = temp_str.toLowerCase();

	        if(		(!m_old_parameters_map.containsKey((Object)temp_str))
	            &&	(!m_old_parameters_map.containsKey((Object)temp_str2))
				&&	(!m_new_browsers_map.containsKey((Object)temp_str))
				&&  (!m_new_browsers_map.containsKey((Object)temp_str2))
				&&	(!m_new_http_request_handles_map.containsKey((Object)temp_str))
				&&	(!m_new_http_request_handles_map.containsKey((Object)temp_str2))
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