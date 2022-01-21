package com.scapatech.utils.application;

public class SubInvokerRef extends SubInvoker
{
	Application application;
	
	String subInvokerId;
	SubInvoker realSubInvoker;
	
	public SubInvokerRef(Application application, String subInvokerId, boolean isMediator)
	{
		this.application = application;
		
		this.subInvokerId = subInvokerId;
		
		this.isMediator = isMediator;
	}

	public SubInvokerRef(Application application, com.scapatech.sdom.Element element, boolean isMediator)
	{
		this(application, Application.getAttributeValue(element, isMediator?"mediator":"collator"), isMediator);
	}
	
	public SubInvoker clone()
	{
		return new SubInvokerRef(application, subInvokerId, isMediator());
	}
	
	private SubInvoker getRealSubInvoker()
	{
		if (realSubInvoker == null)
			realSubInvoker = application.getSubInvoker(subInvokerId, isMediator);
		
		return realSubInvoker;
	}
	
	public String getInvokeClass()
	{
		return getRealSubInvoker().getInvokeClass();
	}
	
	public String getName()
	{
		return getRealSubInvoker().getName();
	}
	
	public String getId()
	{
		return getRealSubInvoker().getId();
	}
	
	public String getDescription()
	{
		return getRealSubInvoker().getDescription();
	}
	
	public String [] getParameters()
	{
		return getRealSubInvoker().getParameters();
	}
	
	public void setParameters(String [] params)
	{
		getRealSubInvoker().setParameters(params);
	}
}
