package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;
import java.util.StringTokenizer;

import com.scapatech.collator.http_1_1.HttpCollatorException;
import com.scapatech.collator.http_1_1.HttpHeader;
import com.scapatech.controller.mediator.MediatorAdapter;
import com.scapatech.controller.mediator.MediatorDomException;

public abstract class Http_1_1MediatorInvoker
										extends MediatorAdapter
{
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
			HttpHeader head_obj = null;
			
			try
			{
				head_obj = new HttpHeader(one_header);
			}
			catch(HttpCollatorException hce)
			{
				throw (new MediatorDomException(hce.getMessage()));
			}//try/catch.
			
			headers_list.add(head_obj);
		}//while.
		
		return (headers_list);
		
	}//function.


}//class.