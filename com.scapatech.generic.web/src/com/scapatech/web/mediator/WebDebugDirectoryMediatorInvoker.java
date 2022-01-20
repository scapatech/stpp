package com.scapatech.web.mediator;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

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

public final class WebDebugDirectoryMediatorInvoker extends WebMediatorInvoker
{
	private Document 		m_w3c_DOM = null;
	private XMLDoc 			m_sdom = null;
	private Element 		m_new_declare_node = null;
	private HashMap			m_old_parameters_map = null;

	private final String	m_CURRENT_TIME_MILLIS;
	private HashMap			m_debug_dir_map = null;

	public WebDebugDirectoryMediatorInvoker()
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
			m_debug_dir_map = new HashMap();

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

						if(call_node.hasChildren() && call_name_str.equalsIgnoreCase("webDebugDirectory"))//$NON-NLS-1$
						{
							int debugDirectoryDataIndex = 1;
							
			        	    List data_list = call_node.getElementsByTagName("data");//$NON-NLS-1$

			        	    if(data_list != null)
			        	    {
			        	        if(!(data_list.size() > 1))
			        	        {
			        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_DATA");
									throw (new MediatorDomException(err_msg));
			        	    	}

			        	        //check the host "<data>" at index 1.
			        	        Element data_node = (Element)data_list.get(debugDirectoryDataIndex);

		        	            if(data_node.hasChildren())
		        	            {
		        	                List dd_in_list = data_node.getElementsByTagName("in");//$NON-NLS-1$
		        	                if(dd_in_list != null)
		        	                {
		        	                    if(dd_in_list.size() != 1)
		        	                    {
											String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_INCOR_NO_IN");
											throw (new MediatorDomException(err_msg));
		        	                    }

	        	                        Element dd_in_node = (Element)dd_in_list.get(0);

										//remove any parameter attribute and remove any
	        	                        //nested strings.
	        	                        dd_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
	        	                        domCentral.removeNestedStrings(dd_in_node, true);

	        	                        if(dd_in_node.hasValue() && !dd_in_node.hasChildren())
	        	                        {
	        	                            ElmtVal in_val = dd_in_node.getElmtVal();
	        	                            if(in_val == null)
						        	        {
						        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NUL_VALUE");
							        	        throw (new MediatorDomException(err_msg));
											}

											String dd_str = in_val.getValueString();

											if(dd_str != null)
											{
											    if(dd_str.equals(""))//$NON-NLS-1$
							        	        {
							        	            String err_msg = WebMediatorPresentationStrings.get("HTTP_PAR_MED_IVK_ERR_MSG_IN_NO_VALUE");
								        	        throw (new MediatorDomException(err_msg));
												}

											    //get the "<parameter>" for this value.
											    StringBuffer temp_buffer = new StringBuffer();
											    temp_buffer.append("");//$NON-NLS-1$
											    temp_buffer.append(m_CURRENT_TIME_MILLIS);
											    temp_buffer.append(dd_str);
											    String param = getParameter(m_debug_dir_map, temp_buffer.toString(), "_DEBUG_DIRECTORY_");//$NON-NLS-1$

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
											    dd_in_node.setAttribute("parameter", param);//$NON-NLS-1$
											    
											    execute_node.removeChild(call_node);
											  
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
			if(!m_debug_dir_map.isEmpty())
			{
			    buildParameters(m_debug_dir_map);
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
				&&	(!m_debug_dir_map.containsKey((Object)temp_str))
				&&  (!m_debug_dir_map.containsKey((Object)temp_str2))
	        )
	        {
	            //got a unique parameter name.
	            rtn = temp_str;
	            return (rtn);
	        }
	    }
	}
}
