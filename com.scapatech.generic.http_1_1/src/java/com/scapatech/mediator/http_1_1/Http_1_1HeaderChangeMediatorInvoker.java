package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;
import java.util.List;

import org.w3c.dom.Document;

import com.scapatech.collator.http_1_1.HttpHeader;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.SDOMException;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

/**
 *	This class will replace the headers named in the "super.parameters" string array.
 *	The strings will be name+value pairs.
 */
public final class Http_1_1HeaderChangeMediatorInvoker
													extends Http_1_1MediatorInvoker
{
	private Document m_w3c_DOM = null;
	private XMLDoc m_sdom = null;		
	
	
	public Http_1_1HeaderChangeMediatorInvoker()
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
		//replace all the named headers (obtained from the list of parameters in 
		//the application.xml).
		//
				
		super.displayer.setStatus(TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_DISP_REPL_HEAD"));		
		
		//check "DomCentral" has been set.
		if(super.domCentral == null)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}//if.
		
		//check that there are any headers to be removed.
		if(super.parameters != null)
		{
			if( ((int)super.parameters.length) <= ((int)0) )
			{
				String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_ZERO_HEAD")+"\n"
								+TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_ZERO_HEAD1");
				throw (new MediatorDomException(err_msg));
			}//if.
		}
		else
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_ZERO_HEAD")+"\n"
							+TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_ZERO_HEAD1");
			throw (new MediatorDomException(err_msg));
		}//if/else.
		
		//request a lock on the DOM.
		super.domCentral.requestLock(this);
		
		super.displayer.setStatus(TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_DISP_START_PROC"));						
		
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
			
			//replace the headers named in "super.parameters" string array.
			replaceHeaders(this.m_sdom);
		}
		catch(Throwable thr)
		{			
			super.displayer.setStatus(TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_DISP_ERR_RPLC_HED"));			
			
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
			
		} catch(DOMConverterException dce) 
		{
			throw (new MediatorDomException(dce.getMessage()));
		}//try/catch.
		
		org.w3c.dom.NodeList execute_DOM_list = this.m_w3c_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		if(! (((int)execute_DOM_list.getLength()) == ((int)1)) )
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_FIND_ZERO_EXEC");
			throw (new MediatorDomException(err_msg));
		}//if.
		      
		org.w3c.dom.Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);		
		this.m_w3c_DOM.getDocumentElement().removeChild(execute_DOM);		
		
		org.w3c.dom.NodeList updated_execute_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		if(! (((int)updated_execute_DOM_list.getLength()) == ((int)1)) )
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_FIND_ZERO_EXEC");
			throw (new MediatorDomException(err_msg));
		}//if.
		      
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);		
		((com.sun.xml.tree.XmlDocument)this.m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());		
		this.m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);				
		
		//mark the usecase as having been changed.
		super.domCentral.setChanged(true);
		
		super.displayer.setStatus(TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_DISP_COMPLETED_PROC"));
		
		//release the lock with update on the DOM.
		super.domCentral.releaseLockWithUpdate(this);		 		
		
	}//function.
	
	
	/**
	 *	This will replace the headers named in "super.parameters" string array.
	 *
	 *	@param dom							The document usecase.
	 *	@throws MediatorDomException		Error!
	 */
	public final void replaceHeaders(XMLDoc dom)throws MediatorDomException, SDOMException
	{
		//populate the "replace_these_headers_list" with the header objects
		//created from the strings in the "parameters" string array.
		String big_string = "";
		for(int a=0; a<super.parameters.length; ++a)
		{
			big_string += super.parameters[a]+"\r\n";//$NON-NLS-1$
		}//for.
		
		ArrayList replace_these_headers_list = parseHeadersText(big_string);
		
		//get the "<execute>" node.
		List execute_list = dom.getElementsByTagName("execute");//$NON-NLS-1$
		if(execute_list == null)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_CANT_FIND_EXEC");
			throw (new MediatorDomException(err_msg));
		}//if.
		
		if(execute_list.size() != 1)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_INCOR_NO_EXEC");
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
					if(att_val.equalsIgnoreCase("httpCreateRequest") || att_val.equalsIgnoreCase("httpGET") || att_val.equalsIgnoreCase("httpPOST"))//$NON-NLS-1$
					{
						int headersArgIndex = att_val.equalsIgnoreCase("httpCreateRequest") ? 6 : 5;
						
						//get the "<data>" nodes.
						List data_list = call_node.getChildren();
						
						if(data_list == null)
						{
							String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_CALL_NO_ARGU");
							throw new MediatorDomException(err_msg);
						}//if.														
						
						if(((int)data_list.size()) < ((int)(headersArgIndex + 1)))
						{
							String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_CALL_WRON_ARGU");
							throw new MediatorDomException(err_msg);
						}//if.
						
						//get the "Header" "<data>" node.
						Element headers_node = (Element)data_list.get(headersArgIndex);
						
						//get the "Header" "<in>" node.
						Element headers_in = (Element)headers_node.getElementsByTagName("in").get(0);//$NON-NLS-1$
						
						//remove "parameter" attribute if present.
						headers_in.removeAttributeByName("parameter");//$NON-NLS-1$
						
						//get what should be a single text node.
						if(headers_in.hasChildren() || headers_in.hasValue())
						{
							//remove any nested strings.
							super.domCentral.removeNestedStrings((Element)headers_in, true);
							
							//there should only be one child node left.
							if(headers_in.hasChildren())
							{
								String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_WRON_NO_IN")+"\n"
												+TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_WRON_NO_IN1")+"\n"
												+TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_WRON_NO_IN2");
								throw (new MediatorDomException(err_msg));
							}//if.
							
							//it should be a Text node.
							if(!headers_in.hasValue())
							{
								String err_msg = TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_INCOR_NODE")+"\n"
												+TestEditorPlugin.getString("HTTP_HEADER_CHG_MED_IVK_ERR_MSG_EXPEC_TEXT");
								throw (new MediatorDomException(err_msg));
							}//if.
							
							//get the text.
							String the_text = null;
							if (headers_in.hasValue()) {
								the_text = headers_in.getElmtVal().getValueString();
							}
							
							if(the_text != null && !the_text.equalsIgnoreCase(""))//$NON-NLS-1$
							{
								//parse the headers text.
								ArrayList headers_list = parseHeadersText(the_text);
								
								//iterate across all the headers.
								for(int b=0; b<headers_list.size();++b)
								{
									HttpHeader heed = (HttpHeader)headers_list.get(b);
									
									//check the name of the header with all the headers
									//in the "replace_these_headers_list".
									for(int c=0; c<replace_these_headers_list.size(); ++c)
									{
										HttpHeader wee_man = (HttpHeader)replace_these_headers_list.get(c);
										
										if(wee_man.getName().equalsIgnoreCase(heed.getName()))
										{
											//change the header value.
											heed.setValue(wee_man.getValue());
										}//if.
										
									}//for.
								}//for.
								
								//now create the text node from the headers list.
								String headers_lines = "";
								HttpHeader temp_header = null;
								String temp_name = "";//$NON-NLS-1$
								String temp_value = "";//$NON-NLS-1$
								for(int b=0; b<headers_list.size(); ++b)
								{
									temp_header = (HttpHeader)headers_list.get(b);
									temp_name = temp_header.getName();
									temp_value = temp_header.getValue();
									headers_lines += temp_name+": "+temp_value+"\r\n";//$NON-NLS-1$ //$NON-NLS-2$
								}//for.
								
								//create the new text node.
								headers_in.setElmtVal(headers_lines);
							}//if.
						}//if.
					}//if.
				}//if.
			}//for.
		}//if.
		
	}//function.


}//class.