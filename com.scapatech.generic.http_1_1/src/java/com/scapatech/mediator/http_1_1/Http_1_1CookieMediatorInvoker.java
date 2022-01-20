package com.scapatech.mediator.http_1_1;

import java.util.List;

import org.w3c.dom.Document;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.Element;
import com.scapatech.sdom.XMLDoc;
import com.scapatech.utils.document.DOMConverter;
import com.scapatech.utils.document.DOMConverterException;

/**
 *	This mediator invoker will strip all the cookie values from the
 *	"cookie argument" in a call to "httpCreateRequest".
 */
public final class Http_1_1CookieMediatorInvoker
											extends Http_1_1MediatorInvoker
{
	private Document m_w3c_DOM = null;
	private XMLDoc m_sdom = null;
	
	
	/**
	 *	Empty constructor.
	 */
	public Http_1_1CookieMediatorInvoker()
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
		//all the cookie data will be stored in the 6th argument to
		//the call "httpCreateRequest". Set this value to an empty string.
		//
				
		super.displayer.setStatus(TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_DISP_REMV_COOKIES"));		
		
		//check "DomCentral" has been set.
		if(super.domCentral == null)
		{
			String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_DOM_NOT_SET");
			throw (new MediatorDomException(err_msg));
		}//if.
		
		//request a lock on the DOM.
		super.domCentral.requestLock(this);
				
		super.displayer.setStatus(TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_DISP_START_PROC"));						
		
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
			//stage 1: set the cookie "<data>" argument to an empty string.
			//
			//
			
			//get the "<execute>" node.
			List execute_list = this.m_sdom.getElementsByTagName("execute");//$NON-NLS-1$
			if(execute_list == null)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_CANT_FIND_EXEC");
				throw (new MediatorDomException(err_msg));
			}//if.
			
			if(execute_list.size() != 1)
			{
				String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_INCOR_NO_EXEC");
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
						if(att_val.equalsIgnoreCase("httpCreateRequest"))//$NON-NLS-1$
						{
							//get the "<data>" nodes.
							List data_list = call_node.getChildren();
							
							if(data_list == null)
							{
								String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_CALL_NO_ARGU");
								throw new MediatorDomException(err_msg);
							}//if.														
							
							if(((int)data_list.size()) < ((int)6))
							{
								String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_CALL_WRONG_ARGU");
								throw new MediatorDomException(err_msg);
							}//if.
							
							//get the "cookie argument".							
							Element cookie_data_node = (Element)data_list.get(5);
							
							//get the "<in>" node.
							Element cookie_in_node = (Element)cookie_data_node.getElementsByTagName("in").get(0);//$NON-NLS-1$
							
							//remove "parameter" attribute if present.															
							cookie_in_node.removeAttributeByName("parameter");//$NON-NLS-1$											
										
							//give the "cookie argument" an empty text node as the only child.							
							//remove any nested strings.															
							super.domCentral.removeNestedStrings((Element)cookie_in_node, true);
							
							//there should only be one child node left.
							if(cookie_in_node.hasChildren())
							{
								String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_WRONG_NO_IN")+"\n"
												+TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_EXPECT_SINGLE")+"\n"
												+TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_STRG_NODES");
								throw (new MediatorDomException(err_msg));
							}//if.
							
							//the single child should be a Text node but dont't bother
							//checking as it will be removed anyway.
							cookie_in_node.setElmtVal("");							
						}//if.
					}//if.
				}//for.
			}//if.

			//
			//the capture tool places the "Cookie" header in its own argument so there is
			//no need to run the header terminator invoker to remove it from the headers argument.
			//do this anyway just to be sure.
			//			

			//
			//
			//stage 2: remove the "Cookie: XXXXX" header from the headers "<data>" argument.
			//
			//
			
			Http_1_1HeaderTerminatorMediatorInvoker terminator
									 = new Http_1_1HeaderTerminatorMediatorInvoker();
			terminator.setDomCentral(super.domCentral);
			terminator.setDisplayer(super.displayer);
			terminator.setLock(this.m_is_locked);
			terminator.setParameters(new String[]{"Cookie"});//$NON-NLS-1$
			terminator.removeHeaders(this.m_sdom);
		}
		catch(Throwable thr)
		{
			thr.printStackTrace();
			
			super.displayer.setStatus(TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_DISP_ERR_RMV_COOKIES"));			
			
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
			throw new MediatorDomException(dce.getMessage());
		}//try/catch.
		
		org.w3c.dom.NodeList execute_DOM_list = this.m_w3c_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		if(! (((int)execute_DOM_list.getLength()) == ((int)1)) )
		{
			String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_HTTP_FIND_ZERO");
			throw (new MediatorDomException(err_msg));
		}//if. 
		     
		org.w3c.dom.Element execute_DOM = (org.w3c.dom.Element)execute_DOM_list.item(0);				
		this.m_w3c_DOM.getDocumentElement().removeChild(execute_DOM);		
		
		org.w3c.dom.NodeList updated_execute_DOM_list = updated_DOM.getDocumentElement().getElementsByTagName("execute");//$NON-NLS-1$
		if(! (((int)updated_execute_DOM_list.getLength()) == ((int)1)) )
		{
			String err_msg = TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_ERR_MSG_HTTP_FIND_ZERO");
			throw (new MediatorDomException(err_msg));
		}//if. 
		     
		org.w3c.dom.Element updated_execute_DOM = (org.w3c.dom.Element)updated_execute_DOM_list.item(0);		
		((com.sun.xml.tree.XmlDocument)this.m_w3c_DOM).changeNodeOwner(updated_execute_DOM.getOwnerDocument().getDocumentElement());		
		this.m_w3c_DOM.getDocumentElement().appendChild(updated_execute_DOM);
		
		//mark the usecase as having been changed.
		super.domCentral.setChanged(true);
				
		super.displayer.setStatus(TestEditorPlugin.getString("HTTP_COOKIE_MED_INVK_DISP_COMPLETED_PROC"));
		 
		//release the lock with update on the DOM.
		super.domCentral.releaseLockWithUpdate(this);		 		 		
		
	}//function.			


}//class.