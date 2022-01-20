package com.scapatech.web.collator.proxy;

import java.util.HashMap;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public class Faker implements Runnable
{
	static String ME = Faker.class.getSimpleName();
	
	LogManager captureLogger;
	Logger logger;
	
	HashMap<String, String>	cookies =  new HashMap<String, String>();
	
	public Faker(LogManager captureLogger, Logger logger)
	{
		this.captureLogger = captureLogger;
		this.logger = logger;
	}
	
	public void run() 
	{
		while (captureLogger.isRunning())
		{
			try
			{
				WebRequest fakeRequest = fakeRequest();
				
				if (fakeRequest != null)
					captureLogger.logHttpRequest(ME, logger, fakeRequest, fakeResponse(fakeRequest), cookies);
			}
			catch (Exception e)
			{
				logger.warning(ME, "logHttpRequest failed.", e);
			}
			
			try{Thread.sleep(10000);}catch(InterruptedException ie){break;}
		}
	}
	
	WebRequest fakeRequest() throws WebCollatorException
	{
		WebRequest fakeRequest = new FakeRequest();
		captureLogger.httpTransactionTimer(fakeRequest);
		return fakeRequest;
	}
	
	WebResponse fakeResponse(WebRequest request) throws WebCollatorException
	{
		WebResponse fakeResponse = new FakeResponse(request);
		captureLogger.httpTransactionTimer(fakeResponse);
		return fakeResponse;
	}
}
