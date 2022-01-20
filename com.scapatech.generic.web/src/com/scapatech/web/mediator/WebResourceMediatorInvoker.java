package com.scapatech.web.mediator;

import java.util.List;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Attribute;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

/**
 *	This mediator invoker will strip out the host/port part of a URL so that only the path part is left.
 *
 *	This should not be run on a task that contains a "webSetProxy" call. This is
 *	because HTTP proxies are normally sent full URLs (scheme, host, port, resource) whilst
 *	HTTP servers are sent partial URLs (resource) in the request. Some HTTP proxies will
 *	reject partial URLs and some HTTP servers will reject full URLs.
 */
public final class WebResourceMediatorInvoker extends WebMediatorInvoker
{
	private Document m_w3c_DOM = null;
	private XMLDoc m_sdom = null;		
	
	/**
	 *	Empty constructor.
	 */
	public WebResourceMediatorInvoker()
	{		
	}//constructor.
	
	
	/**
	 *	The execute function of this mediator invoker.
	 *	
	 *	@throws MediatorDomException, MediatorAbandonException		Error!
	 */
	public final void execute()throws MediatorDomException, MediatorAbandonException
	{
		//
		//the resource data will be stored in the 5th argument to
		//the call "httpCreateRequest".
		//
				
		super.displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_DISP_CHANGE_RES"));		
		
		//check "DomCentral" has been set.
		if(super.domCentral == null)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}//if.
		
		//request a lock on the DOM.
		super.domCentral.requestLock(this);
		
		super.displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_DISP_START_PROC"));
		
		try
		{
			//get the DOM.
			this.m_w3c_DOM = super.domCentral.getUsecase(this);				
			
			// at this point we will convert our DOM usecase (this.m_w3c_DOM) in an 
			// instance of SDOM; all references to the usecase and its elements
			// our now referencing SDOM instances
			// NOTE: that the application Document remains a DOM instance  			
		
			try 
			{
				this.m_sdom = DOMConverter.convert_From_DOM_To_SDOM(this.m_w3c_DOM);				
			} 
			catch(DOMConverterException dce) 
			{				
				throw (new MediatorDomException(dce.getMessage()));
			}//try/catch.			
			
			//
			//
			//stage 1: get the resource "<data>" argument string value.
			//
			//
			
			//get the "<execute>" node.
			List execute_list = this.m_sdom.getElementsByTagName("execute");//$NON-NLS-1$
			if(execute_list == null)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_CANT_FIN_EXEC");
				throw (new MediatorDomException(err_msg));
			}//if.
			
			if(execute_list.size() != 1)
			{
				String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_INCOR_NO_EXEC");
				throw (new MediatorDomException(err_msg));
			}//if.
			
			Element execute_node = (Element)execute_list.get(0);
			
			//get all the call nodes.
			List call_list = execute_node.getElementsByTagName("call");//$NON-NLS-1$
			
			//iterate across all the "<call>" nodes.
			if(call_list != null)
			{				
				for(int a=0; a<call_list.size(); ++a)
				{
					Element call_node = (Element)call_list.get(a);
					
					String att_val = call_node.getAttributeValue("procedure");//$NON-NLS-1$
					if(att_val != null)
					{
						if(att_val.equals("webSetProxy"))//$NON-NLS-1$
						{
							//there is a "httpSetProxy" in the task.
							String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_HTTP_NOT_RUN")+"\n"
											+WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_HTTP_NOT_RUN1");
											
							super.displayer.setStatus("\n"+err_msg+"\n");
											
							throw (new MediatorDomException(err_msg));
						}
						else if(isWebCall(att_val) || att_val.equals("webRedirect"))//$NON-NLS-1$
						{
							int resourceArgIndex = 7;
							
							if (att_val.equals("webRedirect"))
								resourceArgIndex = 4;

							//get the "<data>" nodes.
							List data_list = call_node.getChildren();

							if(data_list == null)
							{
								String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_CALL_NO_ARGU");
								throw new MediatorDomException(err_msg);
							}//if.														
							
							if(((int)data_list.size()) < ((int)(resourceArgIndex + 1)))
							{
								String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_CALL_WRON_ARGU");
								throw new MediatorDomException(err_msg);
							}//if.

							//get the "resource argument".
							Element resource_data_node = (Element)data_list.get(resourceArgIndex);
							
							//get the "<in>" node.
							Element resource_in_node = (Element)resource_data_node.getElementsByTagName("in").get(0);//$NON-NLS-1$
							
							String resourceString = super.domCentral.getUnfragmentedString((Element)resource_in_node);
							
							String newResourceString = parseResourceString(resourceString);
							
							if (!newResourceString.equals(resourceString))
							{
								boolean fragmented = false;
								
								Attribute parameter = resource_in_node.getAttributeByName("parameter");
								if (parameter != null)
									resource_in_node.removeAttributeByName("parameter");//$NON-NLS-1$
															
								//remove any nested strings.
								if ((fragmented = resource_in_node.hasChildren()))
									super.domCentral.removeNestedStrings((Element)resource_in_node, true);
								
								resource_in_node.setElmtVal(newResourceString);
								
								StringBuffer additionalInfo = new StringBuffer();
								
								if (parameter != null || fragmented)
								{
									additionalInfo.append(" - Note: Argument was necessarily ");
									if (parameter != null)
									{
										additionalInfo.append("de-parameterised (wrt '" + parameter.getValue() + "')");
										
										if (fragmented)
											additionalInfo.append(" and ");
									}
									
									if (fragmented)
										additionalInfo.append("de-fragmented");
								}

								displayer.setStatus("Changed Resource '" + resourceString + "' to '" + newResourceString + "'" + additionalInfo.toString());
								
								/*
								//there should only be one child node left.
								if(resource_in_node.hasChildren())
								{
									String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_WRON_NO_IN")+"\n"
													+WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_WRON_NO_IN1")+"\n"
													+WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_WRON_NO_IN2");
									throw (new MediatorDomException(err_msg));
								}//if.
								
								//the single child should be a Text node.														
								if(!resource_in_node.hasValue())
								{
									String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_EXP_TXT")+"\n"
													+WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_EXP_TXT1");
									
									throw (new MediatorDomException(err_msg));
								}//if.
								
								// get the resource Sring
								String resource_str = resource_in_node.getElmtVal().getValueString();
															
								//parse and change this string.
								String new_resource_str = parseResourceString(resource_str);
								
								
								
								//change the Text node value.
								resource_in_node.setElmtVal(new_resource_str);
								*/
							}
						}//if.
					}//if.
				}//for.
			}//if.			
		}
		catch(Throwable thr)
		{			
			super.displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_DISP_CHANG_RES_DATA"));			
			
			//release the lock without update on the DOM.
			super.domCentral.releaseLockWithoutUpdate(this);
			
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
			}//if/else.
		}//try/catch.
		
		
		// at this point we have to convert the SDOM back to DOM and replace
		// the execute element (since no parameters are created by this 
		// processor the declare will not have changed)
		Document updated_DOM;
		
		try 
		{
			updated_DOM = DOMConverter.convert_From_SDOM_To_DOM(this.m_sdom);			
		} 
		catch(DOMConverterException dce) 
		{
			throw (new MediatorDomException(dce.getMessage()));
		}//try/catch.
		
		org.w3c.dom.NodeList execute_DOM_list = this.m_w3c_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		if(! (((int)execute_DOM_list.getLength()) == ((int)1)) )
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_HTTP_ZERO_EXEC");
			throw (new MediatorDomException(err_msg));
		}//if. 
		     
		org.w3c.dom.Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);				
		this.m_w3c_DOM.getDocumentElement().removeChild(execute_DOM);				
		
		org.w3c.dom.NodeList updated_execute_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		if(! (((int)updated_execute_DOM_list.getLength()) == ((int)1)) )
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_HTTP_ZERO_EXEC");
			throw (new MediatorDomException(err_msg));
		}//if. 
		     
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);		
		((com.sun.xml.tree.XmlDocument)this.m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());		
		this.m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);				
		 
		//mark the usecase as having been changed.
		super.domCentral.setChanged(true);
		
		super.displayer.setStatus(WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_DISP_COMPL_PROC"));
		
		//release the lock with update on the DOM.
		super.domCentral.releaseLockWithUpdate(this);		 		 		
		
	}//function.
	
	
	/**
	 *	Parses and changes the resource string supplied by removing
	 *	the host data if present.
	 *
	 *	@throws MediatorDomException, MediatorAbandonException		Error!
	 */
	private final String parseResourceString(String resource)
												throws MediatorDomException, 
													   MediatorAbandonException
	{				
		String rtn = "";//$NON-NLS-1$
		
		try
		{
			String aaa = "";//$NON-NLS-1$
			
			//check if the resource starts with "http://" or "https://".
			if(resource.startsWith("http://"))//$NON-NLS-1$
			{				
				//yes.
				//need to chop "http://" off first.
				
				aaa = resource.substring((resource.indexOf("http://")+"http://".length()), resource.length());//$NON-NLS-1$ //$NON-NLS-2$																
			}
			else if(resource.startsWith("https://"))//$NON-NLS-1$
			{
				//yes.
				//need to chop "https://" off first.
				
				aaa = resource.substring((resource.indexOf("https://")+"https://".length()), resource.length());//$NON-NLS-1$ //$NON-NLS-2$								
			}
			else
			{								
				//no. just return the original string.
				rtn = resource;
				return (rtn);
			}//if/else.
			
			//check if there is at least 1 '/'.
			if(aaa.indexOf("/") != -1)//$NON-NLS-1$
			{								
				//yes.
				//chop off the characters upto the first '/'.
				String bbb = aaa.substring(aaa.indexOf("/"), aaa.length());//$NON-NLS-1$
				rtn = bbb;								
				return (rtn);
			}
			else
			{								
				//no.
				//there isn't a '/' in the resource.
				//there should be at least 1 so return "/" (server root).
				rtn = "/";//$NON-NLS-1$
				return (rtn);
				
			}//if/else.
		}
		catch(Throwable thr)
		{
			String err_msg = WebMediatorPresentationStrings.get("HTTP_RES_MED_IVK_ERR_MSG_PARS_RES_STR");
			throw (new MediatorDomException(err_msg));
		}//try/catch.				
		
	}//function.
	
	
}//class.