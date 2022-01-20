package com.scapatech.web.mediator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.ElmtVal;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

/**
 * Need to handle multi-part HTTP body content.
 */

public final class WebParameterMediatorInvoker extends WebMediatorInvoker
{
	private Document 		m_w3c_DOM = null;
	private XMLDoc 			m_sdom = null;
	private Element 		m_new_declare_node = null;
	private HashMap			m_old_parameters_map = null;

	private final String	m_CURRENT_TIME_MILLIS;
	private HashMap			m_new_host_map = null;
	private HashMap			m_new_port_map = null;
	private HashMap			m_new_resource_param_map = null;
	private HashMap			m_new_resource_query_map = null;
	private HashMap			m_new_headers_map = null;
	private HashMap			m_new_body_map = null;
	private HashMap			m_new_http_version_map = null;

	public WebParameterMediatorInvoker()
	{
	    StringBuffer temp_buffer = new StringBuffer();
	    temp_buffer.append("_SCAPA_");//$NON-NLS-1$
	    temp_buffer.append(Long.toString(System.currentTimeMillis()));
	    temp_buffer.append("_SCAPA_");//$NON-NLS-1$
	    m_CURRENT_TIME_MILLIS = temp_buffer.toString();
	}

	public final void execute() throws MediatorDomException, MediatorAbandonException
	{
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_DISP_CREATE_PARAM"));

		//check "DomCentral" has been set.
		if(domCentral == null)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}

		//request a lock on the DOM.
		domCentral.requestLock(this);
		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_DISP_START_PROC"));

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
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_DECL");
				throw (new MediatorDomException(err_msg));
			}
			if(declare_list.size() != 1)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_DECL");
				throw (new MediatorDomException(err_msg));
			}

			//new SDOM.
			//got the "<declare>" node.
			m_new_declare_node = (Element)declare_list.get(0);

			//this map will contain the names and values of all the current "<parameter>" nodes.
			m_old_parameters_map = new HashMap();

			//these maps will contain the names and values of the parameters to be created.
			m_new_host_map = new HashMap();
			m_new_port_map = new HashMap();
			m_new_resource_param_map = new HashMap();
			m_new_resource_query_map = new HashMap();
			m_new_headers_map = new HashMap();
			m_new_body_map = new HashMap();
			m_new_http_version_map = new HashMap();

			//do we have any kids?
			if(m_new_declare_node.hasChildren())
			{
			    //yes. get them.
			    List parameter_list = m_new_declare_node.getElementsByTagName("parameter");//$NON-NLS-1$

			    //are the kids "<parameter>"?
			    if(parameter_list != null)
			    {
					//yes. get a list of "<parameter>" names.
			        for(int a=0; a<parameter_list.size(); ++a)
			        {
			            Element parameter_element = (Element)parameter_list.get(a);
			            Attribute param_attr = parameter_element.getAttribute("name");//$NON-NLS-1$
			            if(param_attr == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_PARAM_NULL");
							throw (new MediatorDomException(err_msg));
			            }

			            //the "<parameter>" name.
			            String param_name_str = param_attr.getValue();
			            if(param_name_str == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_PARAM_NULL");
							throw (new MediatorDomException(err_msg));
			            }
			            if(param_name_str.equals(""))//$NON-NLS-1$
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_PARAM_NO_ATT");
							throw (new MediatorDomException(err_msg));
			            }

			            //get the "<sampled>" value.
			            if(parameter_element.hasChildren())
			            {
			                List sampled_list = parameter_element.getElementsByTagName("sampled");//$NON-NLS-1$
			                if(sampled_list != null)
			                {
			                    if(sampled_list.size() != 1)
				        	    {
				        	        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_WRON_NO_SAMP");
				        	        throw (new MediatorDomException(err_msg));
				        	    }

				        	    Element clone_sampled_element = (Element)((Element)sampled_list.get(0)).clone();

				        	    //remove any nested strings.
								domCentral.removeNestedStrings(clone_sampled_element, true);

				        	    if(clone_sampled_element.hasValue() && !clone_sampled_element.hasChildren())
				        	    {
				        	        ElmtVal sampl_val = clone_sampled_element.getElmtVal();
				        	        if(sampl_val == null)
				        	        {
				        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_SAMP_NUL_VALUE");
					        	        throw (new MediatorDomException(err_msg));
									}

				        	        String param_sampled_str = sampl_val.getValueString();

				        	        //add to the map.
				        	        m_old_parameters_map.put(((Object)param_name_str), ((Object)param_sampled_str));
				        	    }
				        	    else
				        	    {
				        	        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_SAMP_NO_VALUE");
									throw (new MediatorDomException(err_msg));
				        		}
			                }
			                else
			                {
			                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_PARAM_NO_SAMP");
								throw (new MediatorDomException(err_msg));
			                }
			            }
			            else
						{
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_PARAM_NO_CHILD");
							throw (new MediatorDomException(err_msg));
						}
			        }
			    }
			}

			//get the "<execute>" node.
			List execute_list = m_sdom.getElementsByTagName("execute");//$NON-NLS-1$
			if(execute_list == null)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_EXEC");
				throw (new MediatorDomException(err_msg));
			}
			if(execute_list.size() != 1)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_EXEC");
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
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CALL_NUL_PROC");
							throw (new MediatorDomException(err_msg));
			            }

			        	String call_name_str = proc_attr.getValue();
						if(call_name_str == null)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CALL_NUL_PROC");
							throw (new MediatorDomException(err_msg));
			            }
						if(call_name_str.equals(""))
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CALL_NO_PROC");
							throw (new MediatorDomException(err_msg));
			            }

						if(call_node.hasChildren() && call_name_str.equalsIgnoreCase("webSetCookie"))//$NON-NLS-1$
						{
							int hostIndex = 1;
							
			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        	    if(data_list != null)
			        	    {
			        	        if(!(data_list.size() > 1))
			        	        {
			        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_DATA");
									throw (new MediatorDomException(err_msg));
			        	    	}

			        	        //check the host "<data>" at index 1.
			        	        Element host_data_node = (Element)data_list.get(hostIndex);

		        	            if(host_data_node.hasChildren())
		        	            {
		        	                List host_in_list = host_data_node.getElementsByTagName("in");//$NON-NLS-1$
		        	                if(host_in_list != null)
		        	                {
		        	                    if(host_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element host_in_node = (Element)host_in_list.get(0);

										//remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        host_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(host_in_node, true);

	        	                        if(host_in_node.hasValue() && !host_in_node.hasChildren())
	        	                        {
	        	                            ElmtVal in_val = host_in_node.getElmtVal();
	        	                            if(in_val == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}

											String host_str = in_val.getValueString();

											if(host_str != null)
											{
											    if(host_str.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}

											    //get the "<parameter>" for this value.
											    StringBuffer temp_buffer = new StringBuffer();
											    temp_buffer.append("");//$NON-NLS-1$
											    temp_buffer.append(m_CURRENT_TIME_MILLIS);
											    temp_buffer.append(host_str);
											    String param = getParameter(m_new_host_map, temp_buffer.toString(), "_HOST_");//$NON-NLS-1$

											    if(param == null)
												{
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PARAM");
													throw (new MediatorDomException(err_msg));
												}
											    if(param.equals(""))
											    {
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PARAM_STR");
													throw (new MediatorDomException(err_msg));
											    }

											    //set the parameter value for this host "<in>" node.
											    host_in_node.setAttribute("parameter", param);//$NON-NLS-1$
											}
											else
											{
		        	                            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
												throw (new MediatorDomException(err_msg));
											}
										}
		        	                }
		        	                else
		        	                {
		        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
										throw (new MediatorDomException(err_msg));
		        	                }
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }
			        	    }
						}
							
						if (call_node.hasChildren() && isWebCall(call_name_str))
						{
							int hostIndex = 2;
							int portIndex = 3;
							int versionIndex =4;
							int headersIndex =  6;							
							int resourceIndex = 7;
							int bodyIndex =  8;

			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        	    if(data_list != null)
			        	    {
			        	        if(!(data_list.size() >= 5))
			        	        {
			        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_DATA");
									throw (new MediatorDomException(err_msg));
			        	    	}

			        	        //check the host "<data>" at index 1.
			        	        Element host_data_node = (Element)data_list.get(hostIndex);

		        	            if(host_data_node.hasChildren())
		        	            {
		        	                List host_in_list = host_data_node.getElementsByTagName("in");//$NON-NLS-1$
		        	                if(host_in_list != null)
		        	                {
		        	                    if(host_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element host_in_node = (Element)host_in_list.get(0);

										//remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        host_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(host_in_node, true);

	        	                        if(host_in_node.hasValue() && !host_in_node.hasChildren())
	        	                        {
	        	                            ElmtVal in_val = host_in_node.getElmtVal();
	        	                            if(in_val == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}

											String host_str = in_val.getValueString();

											if(host_str != null)
											{
											    if(host_str.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}

											    //get the "<parameter>" for this value.
											    StringBuffer temp_buffer = new StringBuffer();
											    temp_buffer.append("");//$NON-NLS-1$
											    temp_buffer.append(m_CURRENT_TIME_MILLIS);
											    temp_buffer.append(host_str);
											    String param = getParameter(m_new_host_map, temp_buffer.toString(), "_HOST_");//$NON-NLS-1$

											    if(param == null)
												{
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PARAM");
													throw (new MediatorDomException(err_msg));
												}
											    if(param.equals(""))
											    {
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PARAM_STR");
													throw (new MediatorDomException(err_msg));
											    }

											    //set the parameter value for this host "<in>" node.
											    host_in_node.setAttribute("parameter", param);//$NON-NLS-1$
											}
											else
											{
		        	                            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
												throw (new MediatorDomException(err_msg));
											}
										}
		        	                }
		        	                else
		        	                {
		        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
										throw (new MediatorDomException(err_msg));
		        	                }
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }

		        	            //check the port "<data>" at index 2.
			        	        Element port_data_node = (Element)data_list.get(portIndex);

		        	            if(port_data_node.hasChildren())
		        	            {
		        	                List port_in_list = port_data_node.getElementsByTagName("in");//$NON-NLS-1$

		        	                if(port_in_list != null)
		        	                {
		        	                    if(port_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element port_in_node = (Element)port_in_list.get(0);

	        	                        //remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        port_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(port_in_node, true);

	        	                        if(port_in_node.hasValue() && !port_in_node.hasChildren())
	        	                        {
	        	                            ElmtVal in_val = port_in_node.getElmtVal();
	        	                            if(in_val == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}

											String port_str = in_val.getValueString();

											if(port_str != null)
											{
											    if(port_str.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}

											    //get the "<parameter>" for this value.
											    StringBuffer temp_buffer = new StringBuffer();
											    temp_buffer.append("");//$NON-NLS-1$
											    temp_buffer.append(m_CURRENT_TIME_MILLIS);
											    temp_buffer.append(port_str);
											    String param = getParameter(m_new_port_map, temp_buffer.toString(), "_PORT_");//$NON-NLS-1$

											    if(param == null)
												{
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PAR_PORT");
													throw (new MediatorDomException(err_msg));
												}

											    if(param.equals(""))
											    {
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PAR_PORT_STR");
													throw (new MediatorDomException(err_msg));
											    }

											    //set the parameter value for this port "<in>" node.
											    port_in_node.setAttribute("parameter", param);
											}
											else
											{
		        	                            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
												throw (new MediatorDomException(err_msg));
											}
										}
		        	                }
		        	                else
		        	                {
		        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
										throw (new MediatorDomException(err_msg));
		        	                }
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }

		        	            //check the resource "<data>" node at index 4.
		        	            Element resource_data_node = (Element)data_list.get(resourceIndex);

		        	            if(resource_data_node.hasChildren())
		        	            {
		        	                List resource_in_list = resource_data_node.getElementsByTagName("in");//$NON-NLS-1$

		        	                if(resource_in_list != null)
		        	                {
		        	                    if(resource_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element resource_in_node = (Element)resource_in_list.get(0);

	        	                        //remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        resource_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(resource_in_node, true);

        	                            processResourceNode(resource_in_node);
		        	                }
		        	                else
		        	                {
		        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
										throw (new MediatorDomException(err_msg));
		        	                }
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }

		        	            //check the headers "<data>" node at index 6.
		        	            boolean is_soap_message = false;
		        	            Element headers_data_node = (Element)data_list.get(headersIndex);

		        	            if(headers_data_node.hasChildren())
		        	            {
		        	                List headers_in_list = headers_data_node.getElementsByTagName("in");//$NON-NLS-1$

		        	                if(headers_in_list != null)
		        	                {
		        	                    if(headers_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element headers_in_node = (Element)headers_in_list.get(0);

	        	                        //remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        headers_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(headers_in_node, true);

        	                            is_soap_message = processHeadersNode(headers_in_node);
		        	                }
		        	                else
		        	                {
		        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
										throw (new MediatorDomException(err_msg));
		        	                }
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }

		        	            if(!is_soap_message && isDirectWebCall(call_name_str))
		        	            {
			        	            Element body_data_node = (Element)data_list.get(bodyIndex);

			        	            if(body_data_node.hasChildren())
			        	            {
			        	                List body_in_list = body_data_node.getElementsByTagName("in");//$NON-NLS-1$
			        	                if(body_in_list != null)
			        	                {
			        	                    if(body_in_list.size() != 1)
			        	                    {
												String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
												throw (new MediatorDomException(err_msg));
			        	                    }

		        	                        Element body_in_node = (Element)body_in_list.get(0);

		        	                        //remove any parameter attribute and remove any
		        	                        //nested strings.
		        	                        body_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
		        	                        domCentral.removeNestedStrings(body_in_node, true);

	        	                            processBodyNode(body_in_node);
			        	                }
			        	                else
			        	                {
			        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
											throw (new MediatorDomException(err_msg));
			        	                }
			        	            }
			        	            else
			        	            {
			        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
										throw (new MediatorDomException(err_msg));
			        	            }
		        	            }

		        	            //check the http version "<data>" node at index 8.
		        	            Element http_version_data_node = (Element)data_list.get(versionIndex);

		        	            if(http_version_data_node.hasChildren())
		        	            {
			        	            List http_version_in_list = http_version_data_node.getElementsByTagName("in");//$NON-NLS-1$
		        	                if(http_version_in_list != null)
		        	                {
		        	                    if(http_version_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element http_version_in_node = (Element)http_version_in_list.get(0);

	        	                        //remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        http_version_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(http_version_in_node, true);

	        	                        if(http_version_in_node.hasValue() && !http_version_in_node.hasChildren())
	        	                        {
	        	                            ElmtVal in_val = http_version_in_node.getElmtVal();
	        	                            if(in_val == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}

											String http_version_str = in_val.getValueString();

											if(http_version_str != null)
											{
											    if(http_version_str.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}

											    //get the "<parameter>" for this value.
											    StringBuffer temp_buffer = new StringBuffer();
											    temp_buffer.append("");//$NON-NLS-1$
											    temp_buffer.append(m_CURRENT_TIME_MILLIS);
											    temp_buffer.append(http_version_str);
											    String param = getParameter(m_new_http_version_map, temp_buffer.toString(), "_HTTP_VERSION_");//$NON-NLS-1$

											    if(param == null)
												{
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PAR_HTTP");
													throw (new MediatorDomException(err_msg));
												}

											    if(param.equals(""))//$NON-NLS-1$
											    {
											        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_FIND_PAR_HTTP_STR");
													throw (new MediatorDomException(err_msg));
											    }

											    //set the parameter value for this http version "<in>" node.
											    http_version_in_node.setAttribute("parameter", param);//$NON-NLS-1$
											}
											else
											{
		        	                            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
												throw (new MediatorDomException(err_msg));
											}
										}
		        	                }
		        	                else
		        	                {
		        	                    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_NUL_IN_ERR");
										throw (new MediatorDomException(err_msg));
		        	                }
		        	            }
		        	            else
		        	            {
		        	                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_DATA_NO_CHILD");
									throw (new MediatorDomException(err_msg));
		        	            }
			        	    }
			        	}
			        }
			    }
			}

			//new SDOM.
			//create and add the new "<parameter>" nodes to the "<declare>" section.
			if(!m_new_host_map.isEmpty())
			{
			    buildParameters(m_new_host_map);
			}

			if(!m_new_port_map.isEmpty())
			{
			    buildParameters(m_new_port_map);
			}

			if(!m_new_resource_param_map.isEmpty())
			{
			    buildParameters(m_new_resource_param_map);
			}

			if(!m_new_resource_query_map.isEmpty())
			{
			    buildParameters(m_new_resource_query_map);
			}

			if(!m_new_headers_map.isEmpty())
			{
			    buildParameters(m_new_headers_map);
			}

			if(!m_new_body_map.isEmpty())
			{
			    buildParameters(m_new_body_map);
			}

			if(!m_new_http_version_map.isEmpty())
			{
			    buildParameters(m_new_http_version_map);
			}
		}
		catch(Throwable thr)
		{
			displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_DISP_ERR_CREATE_PAR"));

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
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_HTTP_FIN_ZERO_DECL");
			throw (new MediatorDomException(err_msg));
		}

		if(execute_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_HTTP_FIN_ZERO_EXEC");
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
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_HTTP_FIN_ZERO_DECL");
			throw (new MediatorDomException(err_msg));
		}

		if(updated_execute_DOM_list.getLength() != 1)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_HTTP_FIN_ZERO_EXEC");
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

		displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_DISP_COMPL_PROC"));

		//release the lock with update on the DOM.
		domCentral.releaseLockWithUpdate(this);
	}

	private final void buildParameters(HashMap map)
												  throws MediatorDomException
	{
	    if(map == null)
	    {
	        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CANT_BUILD_PAR_NUL");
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
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CREA_PAR_NODE");
				throw (new MediatorDomException(err_msg));
		    }

		    String new_parameter_name = (String)key;

			//drop the "m_CURRENT_TIME_MILLIS" part of the value.
		    String temp_value = (String)value;
		    int a = temp_value.indexOf(m_CURRENT_TIME_MILLIS);
		    if(a == -1)
		    {
		        String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_CREA_PAR_NODE_A");
				throw (new MediatorDomException(err_msg));
		    }
		    a += m_CURRENT_TIME_MILLIS.length();
		    int b = temp_value.length();
		    if(b == -1)
		    {
		        String err_msg = WebMediatorPresentationStrings.get(("HTTP_PAR_MED_IVK_ERR_MSG_CREA_PAR_NODE_B"));
				throw (new MediatorDomException(err_msg));
		    }
		    if(b < a)
		    {
		        String err_msg = WebMediatorPresentationStrings.get(("HTTP_PAR_MED_IVK_ERR_MSG_CREA_PAR_SUBSTR"));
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

			    //add "<sampled>" to "<parameter>".
			    p_ele.addChild(s_ele);

			    //add "<parameter>" to "<declare>".
			    m_new_declare_node.addChild(p_ele);
		    }
		    catch(SDOMException se)
		    {
		        throw (new MediatorDomException(se.getMessage()));
		    }
		}
	}

	private final void processBodyNode(Element body_in_node)
														   throws MediatorDomException
	{	    
	    if(body_in_node == null)
	    {
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_BODY_IN_NULL");
			throw (new MediatorDomException(err_msg));
	    }

		if(body_in_node.hasValue() && !body_in_node.hasChildren())
        {
		    ElmtVal in_val = body_in_node.getElmtVal();
            if(in_val == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}

			List string_list = (List)new ArrayList();

			String body_str = in_val.getValueString();
			if(body_str != null)
			{
			    if(body_str.equals(""))//$NON-NLS-1$
			    {
			        return;
			    }
			    			  
			    //there is no standard format for any parameter data in the body of a request.
			    //the most common format is:
			    //
			    //	name1=value1&name2=value2&name3=value3
			    //
			    List post_parameters = (List)new ArrayList();

			    if(body_str.indexOf("&") != -1)//$NON-NLS-1$
			    {			        			       			     
			        //maybe many parameters?
			        StringTokenizer tokenizer = new StringTokenizer(body_str, "&");//$NON-NLS-1$
			        while(tokenizer.hasMoreTokens())
			        {
			            String token = tokenizer.nextToken();			            			            			         
						post_parameters.add(token);				                
			        }
			    }
			    //maybe only 1 parameter?
			    else
			    {			        			     
			        //could be?
					post_parameters.add(body_str);
			    }			    
			    
			    for(int a=0; a<post_parameters.size(); ++a)
			    {
			        String post_parameter_str = (String)post_parameters.get(a);
			        StringTokenizer tokenizer_2 = new StringTokenizer(post_parameter_str, "=");//$NON-NLS-1$
			        
                    if(tokenizer_2.countTokens() == 2)
                    {                                                                        
                        //looks like a name / value parameter?
                        String p_name = tokenizer_2.nextToken();
                        String p_value = tokenizer_2.nextToken();

			            if(p_name != null)
			            {			                			              
			                //we have a "name1=value1".

			                StringBuffer temp_buffer = new StringBuffer();
						    temp_buffer.append(p_name);
						    temp_buffer.append(m_CURRENT_TIME_MILLIS);
						    temp_buffer.append(p_value);
						    String param = getParameter(m_new_body_map, temp_buffer.toString(), "_BODY_");//$NON-NLS-1$

						    StringBuffer temp_buffy = new StringBuffer();
						    temp_buffy.append(p_name);
						    temp_buffy.append("=");//$NON-NLS-1$

						    StringBuffer temp_buffy2 = new StringBuffer();
						    temp_buffy2.append(p_value);

							string_list.add(new StringThing(temp_buffy.toString(), null));
							string_list.add(new StringThing(temp_buffy2.toString(), param));

							if((post_parameters.size() >= 1) && ((post_parameters.size()-1) != a))
							{
							    //add the "&" character.
							    StringBuffer temp_buffy3 = new StringBuffer();
							    temp_buffy3.append('&');//$NON-NLS-1$
							    string_list.add(new StringThing(temp_buffy3.toString(), null));
							}
			            }
                    }
                    else
                    {
                        //looks like a name / no value parameter?

                        String p_name = tokenizer_2.nextToken();
                        String p_value = "";//$NON-NLS-1$

			            if(p_name != null)
			            {			                			                			             
			                //we have a "name1=value1".

			                StringBuffer temp_buffer = new StringBuffer();
						    temp_buffer.append(p_name);
						    temp_buffer.append(m_CURRENT_TIME_MILLIS);
						    temp_buffer.append(p_value);						    						    
						    
						    if(post_parameter_str.indexOf("=") == -1)
						    {
						        temp_buffer.append(p_name);
						    }
						    
						    String param = getParameter(m_new_body_map, temp_buffer.toString(), "_BODY_");//$NON-NLS-1$						    

						    StringBuffer temp_buffy = new StringBuffer();
						    temp_buffy.append(p_name);
						    						    
							if(post_parameter_str.indexOf("=") != -1)
							{
						    	temp_buffy.append("=");//$NON-NLS-1$
							}

						    StringBuffer temp_buffy2 = new StringBuffer();
						    temp_buffy2.append(p_value);						
							
							if(post_parameter_str.indexOf("=") != -1)
							{
							    string_list.add(new StringThing(temp_buffy.toString(), null));
								string_list.add(new StringThing(temp_buffy2.toString(), param));
							}
							else
							{
							    string_list.add(new StringThing(p_name, param));
							}

							if((post_parameters.size() >= 1) && ((post_parameters.size()-1) != a))
							{
							    //add the "&" character.
							    StringBuffer temp_buffy3 = new StringBuffer();
							    temp_buffy3.append('&');//$NON-NLS-1$
							    string_list.add(new StringThing(temp_buffy3.toString(), null));
							}
			            }
                    }                                        
				}
			}
			else
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
				throw (new MediatorDomException(err_msg));
			}

			if(string_list.size() > 0)
			{
			    //need to rebuild the "<in>" node from the list of "StringThing".

			    try
			    {
					body_in_node.removeAllChildren();
			        body_in_node.removeValue();			        			        
			        
					for(int a=0; a<string_list.size(); ++a)
					{
					    StringThing st = (StringThing)string_list.get(a);					    					   					   
					    Element str_ele = m_sdom.createElement("string", null);//$NON-NLS-1$
					    str_ele.setElmtVal(st.getValue());

					    if(st.getParameterName() != null)
					    {
					        str_ele.setAttribute("parameter", st.getParameterName());//$NON-NLS-1$
					    }

					    body_in_node.addChild(str_ele);
					}
				}
			    catch(SDOMException se)
			    {
			        throw (new MediatorDomException(se.getMessage()));
			    }
			}
		}
		else
		{
		    String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_BODY_IN_ZE_VALUE");
		    throw (new MediatorDomException(err_msg));
		}			
	}

	private final boolean processHeadersNode(Element headers_in_node)
																 throws MediatorDomException
	{
	    boolean is_soap_message = false;

	    if(headers_in_node == null)
	    {
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_HEAD_IN_NULL");
			throw (new MediatorDomException(err_msg));
	    }

		if(headers_in_node.hasValue() && !headers_in_node.hasChildren())
        {
            ElmtVal in_val = headers_in_node.getElmtVal();

            if(in_val == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}

			List string_list = (List)new ArrayList();

			String headers_str = in_val.getValueString();
			if(headers_str == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}
			if(headers_str.equals(""))
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}

			if(headers_str != null)
			{
			    if(headers_str.equals(""))//$NON-NLS-1$
			    {
			        return (is_soap_message);
			    }

			    //the HTTP headers we are interested in should be stored
			    //in the member variable "parameters".
			    if(parameters != null)
			    {
			        List check_for_list = (List)new ArrayList();

			        //stick the "parameters" strings into a list.
			        for(int a=0; a<parameters.length; ++a)
		            {
			            check_for_list.add(parameters[a]);
		            }

			        //this list will contain all the headers
			        //currently in the headers "<data>" as
			        //individual entries (without the "CR LF" at the end).
			        List headers_list = (List)new ArrayList();

			        //need to parse the headers string and create a list of
			        //strings, each entry will be a single header.
			        String temp_headers_str = headers_str;
			        for(;;)
			        {
			            if(temp_headers_str.length() == 0)
			            {
			                break;
			            }

			            //look for the first "CR LF".
			            int a = 0;
						int b = temp_headers_str.indexOf('\r');//$NON-NLS-1$
						if(b == -1)
						{
						    //ok. maybe there is only a "LF".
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
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_SUBSTRING");
			    	        throw (new MediatorDomException(err_msg));
			            }
						String a_header = temp_headers_str.substring(a, b);

						if(a_header.startsWith("SOAPAction"))//$NON-NLS-1$
						{
						    is_soap_message = true;
						}
						else if( a_header.startsWith("Content-Type:")//$NON-NLS-1$
						         &&
						         (a_header.indexOf(" application/soap+xml;") != -1))//$NON-NLS-1$
						{
						    is_soap_message = true;
						}

						//add to the headers list.
						headers_list.add(a_header);

						int x = b;
						int y = temp_headers_str.length();
						if(y < x)
						{
						    break;
						}
						temp_headers_str = temp_headers_str.substring(x, y);
			        }

			        //iterate across the headers list and check against the
			        //check for headers list.
			        for(int a=0; a<headers_list.size(); ++a)
			        {
			            //this will be the header name and value.
			            String header_1 = (String)headers_list.get(a);

			            //get just the name of the header.
			            int q = 0;
			            int r = header_1.indexOf(':');//$NON-NLS-1$
			            if(r == -1)
			            {
							String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_HED_CONT_CHAR");
			    	        throw (new MediatorDomException(err_msg));
			            }
			            if(r < q)
			            {
			                String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_SUBSTRING");
			    	        throw (new MediatorDomException(err_msg));
			            }
			            String h_name = header_1.substring(q, r);

		                //need to chop off any blank spaces at the
		                //start of the header value.
						++r;
						int n= r;
						int m = header_1.length();
		                String temp_h_value = header_1.substring(n, m);
		                while(temp_h_value.startsWith(" "))//$NON-NLS-1$
		                {
		                    if(temp_h_value.length() == 0)
		                    {
		                        break;
		                    }

		                    int e = 1;
		                    int f = temp_h_value.length();

		                    if(f < e)
		                    {
		                        break;
		                    }
		                    temp_h_value = temp_h_value.substring(e, f);
		                }

		                int l = 0;
		                int p = temp_h_value.length();
		                String h_value = temp_h_value.substring(l, p);

		                if(check_for_list.contains(h_name))
		                {
			                //this header is in the list of headers to
			                //be parameterised.
			                //get the "<parameter>" for this value.
		                    StringBuffer temp_buffer = new StringBuffer();
						    temp_buffer.append(h_name);
						    temp_buffer.append(m_CURRENT_TIME_MILLIS);
						    temp_buffer.append(h_value);
						    String param = getParameter(m_new_headers_map, temp_buffer.toString(), "_HEADER_");//$NON-NLS-1$

						    StringBuffer temp_buffy = new StringBuffer();
						    temp_buffy.append(h_name);
						    temp_buffy.append(": ");//$NON-NLS-1$

						    StringBuffer temp_buffy2 = new StringBuffer();
						    temp_buffy2.append(h_value);
							string_list.add(new StringThing(temp_buffy.toString(), null));
							string_list.add(new StringThing(temp_buffy2.toString(), param));
		                }
		                else
		                {
		                    StringBuffer temp_buffy = new StringBuffer();
						    temp_buffy.append(h_name);
						    temp_buffy.append(": ");//$NON-NLS-1$
						    temp_buffy.append(h_value);
						    string_list.add(new StringThing(temp_buffy.toString(), null));
		                }

		                if(string_list.size() > 0)
						{
						    //need to rebuild the "<in>" node from the list of "StringThing".

						    try
						    {
								headers_in_node.removeAllChildren();
						        headers_in_node.removeValue();

								for(int s=0; s<string_list.size(); ++s)
								{
								    StringThing st = (StringThing)string_list.get(s);
								    Element str_ele = m_sdom.createElement("string", null);//$NON-NLS-1$
								    str_ele.setElmtVal(st.getValue());

								    if(st.getParameterName() != null)
								    {
								        str_ele.setAttribute("parameter", st.getParameterName());//$NON-NLS-1$
								    }

								    headers_in_node.addChild(str_ele);
								}
							}
						    catch(SDOMException se)
						    {
						        throw (new MediatorDomException(se.getMessage()));
						    }
						}
			        }
			    }
			}
			else
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
				throw (new MediatorDomException(err_msg));
			}
        }

		return (is_soap_message);
	}

	private final void processResourceNode(Element resource_in_node)
																   throws MediatorDomException
	{
	    if(resource_in_node == null)
	    {
			String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_RES_IN_NULL");
			throw (new MediatorDomException(err_msg));
	    }

	    if(resource_in_node.hasValue() && !resource_in_node.hasChildren())
        {
            ElmtVal in_val = resource_in_node.getElmtVal();
            if(in_val == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}

			List string_list = (List)new ArrayList();

			String resource_str = in_val.getValueString();
			if(resource_str == null)
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}
			if(resource_str.equals(""))
	        {
	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
    	        throw (new MediatorDomException(err_msg));
			}
			
			String first_str = null;			
			
			//	https://<host>:<port>/<path>;<params>?<query>#<frag>
			String regExp1 = null;    
			String end = "/[^;\\?]*)(.*)";
			
			if(resource_str.startsWith("http://") || resource_str.startsWith("https://"))
			{
			    regExp1 = new StringBuffer().append("(https?://[^/]+").append(end).toString();
			}
			else
			{
			    regExp1 = new StringBuffer().append("(").append(end).toString();
			}
			
			Pattern p1 = Pattern.compile(regExp1,
			        					 Pattern.DOTALL);
			Matcher m1 = p1.matcher(resource_str);
			
			if(!m1.find())
			{
				String errMsg = "Error parsing resource.";
				throw (new MediatorDomException(errMsg));
			}
			
			String startString = m1.group(1);
			String endString = m1.group(2);
			
			String frag = "";
			
			//	;<params>?<query>#<frag>
			
			if(endString.length() > 0)
			{
			    //	Add this as the first part:
			    //
				//	https://<host>:<port>/<path>
			    //
				string_list.add(new StringThing(startString, null));	
				
				if(endString.indexOf("#") != -1)
				{
				    frag = endString.substring(endString.indexOf("#"));	    	    	   
				    endString = endString.substring(0,
				            						endString.indexOf("#"));
				}
				
				//	;<params>?<query>
				//	Where we have: 		name?	=?		value?		&?
				
				String s1 = "";
				String s2 = "";
				
				if(endString.startsWith(";") && endString.indexOf("?") != -1)
				{
				    //	Add the ';'.
				    string_list.add(new StringThing(";", null));	    	 
				    Pattern pp1 = Pattern.compile(";([^\\?]*)\\?(.*)",
				            					  Pattern.DOTALL);
				    Matcher mm1 = pp1.matcher(endString);
				    
				    if(!mm1.find())
				    {
				        String errMsg = "Error parsing resource.";
						throw (new MediatorDomException(errMsg));
				    }
				    
				    s1 = mm1.group(1);
				    s2 = mm1.group(2);	    	    
				}
				else
				{
				    Pattern pp1 = Pattern.compile("([;\\?])(.*)",
				            					  Pattern.DOTALL);
				    Matcher mm1 = pp1.matcher(endString);
				    
				    if(!mm1.find())
				    {
				        String errMsg = "Error parsing resource.";
						throw (new MediatorDomException(errMsg));
				    }	    	    
				    
				    if(mm1.group(1).equals(";"))
				    {	        	        	        
				        // Add the ';'.
				        string_list.add(new StringThing(";", null));	        	        	     
				    }
				    else if(mm1.group(1).equals("?"))
				    {	        	        	     
				        // Add the '?'.
				        string_list.add(new StringThing("?", null));	        	        	     
				    }
				    else
				    {
				        String errMsg = "Error parsing resource.";
						throw (new MediatorDomException(errMsg));
				    }
				    
				    s1 = mm1.group(2);	    	 
				}
				
				//		name?	=?		value?		&?
				
				Pattern p2 = Pattern.compile("([^=&]+)(=?)([^=&]*)",
				        					 Pattern.DOTALL);
				Matcher m2 = p2.matcher(s1);
				
				int y = 0;
				
				while(m2.find())
				{
				    if(y > 0)
				    {
				        // Add the '&'.
				    	string_list.add(new StringThing("&", null));	    		    		    	
				    }
				    	    
				    String parameterName = m2.group(1);
				    String middle = m2.group(2);
				    String parameterValue = m2.group(3);	    
			
					xxx(parameterName,
						middle,
					    parameterValue,
					    string_list);
					
					y++;
				}
				
				if(s2.length() > 0)
				{
				    // Add the '?'.
				    string_list.add(new StringThing("?", null));	    	    	 
				    Matcher m3 = p2.matcher(s2);
				    
				    int yy = 0;
				    
				    while(m3.find())
				    {
				        if(yy > 0)
					    {
					        // Add the '&'.
					    	string_list.add(new StringThing("&", null));		    			    			  
					    }
				        
					    String parameterName = m3.group(1);
					    String middle = m3.group(2);
					    String parameterValue = m3.group(3);		    
				
						xxx(parameterName,
							middle,
						    parameterValue,
						    string_list);
						
						yy++;
				    }
				}
				
				if(frag.length() > 0)
				{
					//	Add the frag part.	    
					string_list.add(new StringThing(frag, null));			
				}
			}		

			if(string_list.size() > 0)
			{
			    //need to rebuild the "<in>" node from the list of "StringThing".

			    try
			    {
					resource_in_node.removeAllChildren();
			        resource_in_node.removeValue();			       

					for(int a=0; a<string_list.size(); ++a)
					{
					    StringThing st = (StringThing)string_list.get(a);					    					    					    
					    Element str_ele = m_sdom.createElement("string", null);//$NON-NLS-1$					    					    
					    str_ele.setElmtVal(st.getValue());

					    if(st.getParameterName() != null)
					    {
					        str_ele.setAttribute("parameter", st.getParameterName());//$NON-NLS-1$
					    }

					    resource_in_node.addChild(str_ele);
					}
				}
			    catch(SDOMException se)
			    {
			        throw (new MediatorDomException(se.getMessage()));
			    }
			}
		}
	}

	private void xxx(String parameterName,
	        		 String	middle,
	        		 String parameterValue,
	        		 List string_list)throws MediatorDomException
	{
	    StringBuffer temp_buffer = new StringBuffer();
	    temp_buffer.append(parameterName);
	    temp_buffer.append(m_CURRENT_TIME_MILLIS);
	    temp_buffer.append(parameterValue);
	    
	    boolean x = false;
	    
	    if(middle.length() == 0 && parameterValue.length() == 0)
		{	        	        
	        x = true;
	        temp_buffer.append(parameterName);
		}			
	    
	    String param = getParameter(m_new_resource_param_map, 
	            					temp_buffer.toString(), 
	            					"_RESOURCE_PARAM_");	  
	    
	    if(param == null || (param != null && param.length() == 0))
	    {
	        String errMsg = "Error parsing resource.";
	        throw (new MediatorDomException(errMsg));
	    }
	    
	    if(x)
	    {	        	        	     
		    string_list.add(new StringThing(parameterName, param));
	    }
	    else
	    {	        	       	      
	        StringBuffer tmp_buf = new StringBuffer();	    
		    tmp_buf.append(parameterName);
		    tmp_buf.append(middle);			  
		    
		    string_list.add(new StringThing(tmp_buf.toString(), null));
			string_list.add(new StringThing(parameterValue, param));
	    }
	}
	
	private final String getParameter(HashMap 	map,
	        						  String 	value,
	        						  String	param_type)
	{
	    String rtn = null;

	    if((map == null) || (value == null))
	    {
	        return (rtn);
	    }

	    //check the map for this value.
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
	        rtn = createParameter(map, value, param_type);
	        return (rtn);
	    }
	}

	private final String createParameter(HashMap 	map,
	        							 String		value,
	        							 String		param_type)
	{
	    String rtn = null;

	    if((map == null) || (value == null))
	    {
	        return (rtn);
	    }

	    //need to create a new "<parameter>" for this value. then return the name assigned to it.
	    String key = createParameterName(param_type);
	    map.put(((Object)key), ((Object)value));
	    rtn = key;

	    return (rtn);
	}

	private final String createParameterName(String str)
	{
	    String rtn = null;
	    String temp_str = null;
	    String temp_str2 = null;
	    StringBuffer buffy = null;

	    //start with "P" then just add a number until we have a unique one for this usecase.

	    for(int a=0; ; ++a)
	    {
	        buffy = new StringBuffer();
	    	buffy.append("P");//$NON-NLS-1$
	    	buffy.append("_WEB_");//$NON-NLS-1$
	    	buffy.append(str);
	    	buffy.append((new Integer(a).toString()));
			temp_str = buffy.toString();
	    	temp_str2 = temp_str.toLowerCase();

	        if(		(!m_old_parameters_map.containsKey((Object)temp_str))
	            &&	(!m_old_parameters_map.containsKey((Object)temp_str2))
				&&	(!m_new_host_map.containsKey((Object)temp_str))
				&&  (!m_new_host_map.containsKey((Object)temp_str2))
				&&	(!m_new_port_map.containsKey((Object)temp_str))
				&&  (!m_new_port_map.containsKey((Object)temp_str2))
				&&	(!m_new_resource_param_map.containsKey((Object)temp_str))
				&&  (!m_new_resource_param_map.containsKey((Object)temp_str2))
				&&	(!m_new_resource_query_map.containsKey((Object)temp_str))
				&&  (!m_new_resource_query_map.containsKey((Object)temp_str2))
				&&	(!m_new_headers_map.containsKey((Object)temp_str))
				&&  (!m_new_headers_map.containsKey((Object)temp_str2))
				&&	(!m_new_body_map.containsKey((Object)temp_str))
				&&  (!m_new_body_map.containsKey((Object)temp_str2))
				&&	(!m_new_http_version_map.containsKey((Object)temp_str))
				&&  (!m_new_http_version_map.containsKey((Object)temp_str2))
	        )
	        {
	            //got a unique parameter name.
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