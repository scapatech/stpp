package com.scapatech.web.mediator;

import java.util.ArrayList;
import java.util.StringTokenizer;

import com.scapatech.controller.mediator.MediatorAdapter;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.web.collator.WebCollatorException;
import com.scapatech.web.collator.proxy.WebHeader;

public abstract class WebMediatorInvoker extends MediatorAdapter
{
	WebMediatorPresentationStrings localisation = new WebMediatorPresentationStrings();
	
	protected boolean m_is_locked = false;

	/**
	 *	Used to set the lock status of the DOM for this mediator invoker.
	 *
	 *	@param locked		Does this mediator invoker have a lock on the DOM.
	 */
	public final void setLock(boolean locked)
	{
		this.m_is_locked = locked;
		
	}//function.
	
	
	/**
	 *	The mediation process was abandoned if this function was called.
	 */
	public final void abandon()
	{
	}//function.
	
	
	/**
	 *	Parse the block of text that contains the headers.
	 *
	 *	@param headers_text		The headers text.
	 *	@return headers_list	The headers objects.
	 */
	public final ArrayList parseHeadersText(String headers)throws MediatorDomException
	{
		ArrayList headers_list = new ArrayList();
		
		//the capture tool will make sure that the headers are in the correct
		//form. this allows a string tokenizer to be used here.
		StringTokenizer tokenizer = new StringTokenizer(headers, "\r\n");//$NON-NLS-1$
		
		while(tokenizer.hasMoreTokens())
		{
			String one_header = tokenizer.nextToken();
			WebHeader head_obj = null;
			
			try
			{
				head_obj = new WebHeader(one_header);
			}
			catch(WebCollatorException hce)
			{
				throw (new MediatorDomException(hce.getMessage()));
			}//try/catch.
			
			headers_list.add(head_obj);
		}//while.
		
		return (headers_list);
		
	}//function.
	
	public static boolean isDirectWebPostCall(String methodName)
	{
		return 		methodName.equals("webPOST")
				|| 	methodName.equals("webPUT")
				|| 	methodName.equals("webPATCH");
	}
	
	public static boolean isDirectWebCall(String methodName)
	{
		return 		isDirectWebPostCall(methodName)
				|| 	methodName.equals("webGET")
				|| 	methodName.equals("webDELETE");
	}

	public static boolean isWebCall(String methodName)
	{
		return 		isDirectWebCall(methodName)
				||	methodName.equals("itsmBackChannelGET")
				||	methodName.equals("itsmBackChannelPOST")
				||	methodName.equals("itsmBackChannelGET_ExtraParams")
				||	methodName.equals("itsmBackChannelPOST_ExtraParams");
	}
}//class.