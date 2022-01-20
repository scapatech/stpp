package com.scapatech.web.collator.proxy;

import com.scapatech.web.collator.WebCollatorException;

public class FakeResponse extends WebResponse
{
	public FakeResponse(WebRequest request)	throws WebCollatorException
	{
		super(null, null, request.getConnectionId(), request.getTransactionId(), null, null, false, request);
	}
}
