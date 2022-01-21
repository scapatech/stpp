package com.scapatech.utils;

import java.lang.reflect.*;

public class RunnableProxy extends Thread implements Runnable
{
	Method runmethod;
	Method[] possibles;
	Object[] args;
	Object instance;

	public RunnableProxy(Class clazz, String method, Class[] form, Object[] args) throws NoSuchMethodException
	{
		init(clazz,null,form,method,args);
	}

	public RunnableProxy(Class clazz, String method, Object[] args) throws NoSuchMethodException
	{
		init(clazz,null,method,args);
	}

	public RunnableProxy(Object object, String method, Class[] form, Object[] args) throws NoSuchMethodException 
	{
		init(object.getClass(),object,form,method,args);
	}

	public RunnableProxy(Object object, String method, Object[] args) throws NoSuchMethodException
	{
		init(object.getClass(),object,method,args);
	}

	public void init(Class clazz, Object object, String method, Object[] args) throws NoSuchMethodException
	{
		Class[] clazzez = new Class[args.length];
		for (int i = 0; i < args.length; i++)
			clazzez[i] = args[i].getClass();	

		NoSuchMethodException failed = null;

		try
		{
			init(clazz,object,clazzez,method,args);
		}
		catch (NoSuchMethodException e)
		{
			failed = e;
		}
		
		while (failed != null && clazz != null)
		{
			try
			{
				clazz = clazz.getSuperclass();
				
				//no more superclasses
				if (clazz == null)
					break;
				
				failed = null;
				init(clazz,object,clazzez,method,args);
			}
			catch (NoSuchMethodException e)
			{
				failed = e;
			}
		}
		
		if (failed != null)
			throw failed;
	}

	public void init(Class clazz, Object object, Class[] form, String method, Object[] args) throws NoSuchMethodException 
	{
		try
		{
			runmethod = clazz.getDeclaredMethod(method,form);

		}
		catch (NoSuchMethodException e)
		{
			Method[] methods = clazz.getDeclaredMethods();
			
			int count = 0;
			
			for (int i = 0; i < methods.length; i++)
			{
				if (methods[i].getName().equals(method) && methods[i].getParameterTypes().length == args.length)
					count++;
				else
					methods[i] = null;	
			}
			
			Method[] tmp = new Method[count];
			count = 0;
			for (int i = 0; i < methods.length; i++)
				if (methods[i] != null)
					tmp[count++] = methods[i];
			
			//list of possible methods
			methods = tmp;

			long[] score = new long[methods.length];
			long maxscore = -999999;
			int index = 0;

			for (int i = 0; i < methods.length; i++)
			{
				Class[] params = methods[i].getParameterTypes();
				
				for (int k = 0; k < params.length; k++)
				{
					if (params[k] == form[k])
					{
						score[i] += 10000;	
					}
					else if (params[k].isAssignableFrom(form[k]))
					{
						score[i] += 10000;	
					}
					else if (partialMatch(params[k],form[k]))
					{
						score[i] += 1;	
					}
					else
					{
						//a complete mismatch = no good
						score[i] = Long.MIN_VALUE;
						break;
					}
				}
					
				if (score[i] > maxscore)
				{
					maxscore = score[i];
					index = i;	
				}
			}
			
			if (maxscore < 0)
				throw new NoSuchMethodException("method not found");	
			
			runmethod = methods[index];
		}	

		this.instance = object;
		this.args = args;			
	}

	private boolean partialMatch(Class param, Class arg)
	{
		if (param == int.class && arg == Integer.class)
		{
			return true;
		}
		else if (param == long.class && arg == Long.class)
		{
			return true;
		}
		else if (param == double.class && arg == Double.class)
		{
			return true;
		}
		else if (param == boolean.class && arg == Boolean.class)
		{
			return true;
		}
		else if (param == float.class && arg == Float.class)
		{
			return true;
		}
		else if (param == short.class && arg == Short.class) 
		{
			return true;
		}
		else if (param == char.class && arg == Character.class)
		{
			return true;
		}
		else if (param == byte.class && arg == Byte.class)
		{
			return true;
		} 	
		return false;
	}

	Object return_object;
	Throwable return_exception;
	
	public Object getReturn()
	{
		return return_object;	
	}

	public Throwable getException()
	{
		return return_exception;	
	}
	
	public void run()
	{
		try
		{
			return_object = runmethod.invoke(instance,args); 
		}
		catch (Throwable t)
		{
			return_exception = t;	
		}
	}
	
	public static void main(String[] args)
	{
		try 
		{
			RunnableProxy proxy = new RunnableProxy(Integer.class,"parseInt",new Object[]{"5"});
			proxy.run();
			System.out.println(proxy.getReturn()+" / "+proxy.getException());
	
			proxy = new RunnableProxy(Integer.class,"toString",new Object[]{new Integer(10)});
			proxy.run();
			System.out.println(proxy.getReturn()+" / "+proxy.getException());
	
			proxy = new RunnableProxy(new Integer(15),"compareTo",new Object[]{new Integer(15)});
			proxy.run();
			System.out.println(proxy.getReturn()+" / "+proxy.getException());
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
	}
}