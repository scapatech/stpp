package com.scapatech.utils.logger;

import java.util.ArrayList;

public class LogStack extends ArrayList<LogStackClass>
{
	private static final long serialVersionUID = -5064716129344052048L;
	
	public LogStack(Object obj, String method)
	{
		this(obj, method, false);
	}

	public LogStack(Object obj, String method, boolean time)
	{
		super();
		
		startMethod(obj, method, time);
	}
	
	public void startMethod(String method)
	{
		startMethod(null, method);
	}

	public void startMethod(Object obj, String method)
	{
		startMethod(obj, method, false);
	}
	
	public void startMethod(Object obj, String method, boolean time)
	{
		if (obj == null)
		{
			int size = size();
			
			obj = size == 0 ? this : get(size() - 1).obj;
		}
		
		add(new LogStackClass(obj, method, time));
	}

	public void finishMethod()
	{
		int size = size();
		if (size > 0)
			remove(get(size - 1));
	}
	
	public void finishMethod(Logger logger)
	{
		int size = size();
		if (size > 0)
		{
			long startTime = get(size - 1).startTime;
			
			if (startTime > 0)
				logger.log(methodDesc(), "Finished - Time: " + (System.currentTimeMillis() - startTime) + " ms"); 

			remove(get(size - 1));
		}
	}

	public String methodDesc()
	{
		StringBuffer buf = new StringBuffer();
		LogStackClass element = null;
		LogStackClass lastElement = null;
	
		for (int i=0; i<size(); i++)
		{
			element = get(i);
			
			if (lastElement == null || lastElement.obj != element.obj)
    			buf.append((lastElement == null ? "" : "::") + element.obj.getClass().getSimpleName());
    		
			if (element.method != null && !element.equals(""))
				buf.append("." + element.method);

    		lastElement = element;
		}
		
		return buf.toString();
	}
}




