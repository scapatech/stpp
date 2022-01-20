package com.scapatech.controller.testeditmodel.search;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;

/**
 * The <code>TEMSearcher</code> is a modifiable search-configuration object that
 * is passed 'through' the Task model tree in the course of search.
 *  
 * @author NeilS
 *
 */
public class TEMSearcher
{
	boolean DEBUG = false;
	
	public static final int INCREMENT_MODE = 0;
	public static final int FIND_MODE = 1;
	public static final int ALL_MODE = 2;

	public static final int NO_ACTION = 0;
	public static final int REPLACE_ACTION = 1;
	public static final int PARAMETERISE_ACTION = 2;
	public static final int COUNT_ACTION = 3;
	
	TEMISearchResultDisplayer displayer;
	
	public int findMode = INCREMENT_MODE;
	public int actionMode = NO_ACTION;

	private String expression;
	private String replacement;
	
	private boolean caseSensitive;
	private boolean wholeWord;

	public boolean backward;
	
	TEMSearchProperty lastFind;
	
	public boolean abandoned;
	private boolean awaken;
	
	public TEMElement startingElement;
	public TEMSearchProperty startingProperty;
	public int startingIndex = -1;
	
	public TEMElement lastActionElement;
	public TEMSearchProperty lastActionProperty;
	public int lastReplacedIndex = -1;
	
	public int matchCount = 0;
	
	public boolean declareModified;
	
	public ArrayList<TEMElement> allRefreshees = new ArrayList<TEMElement>();
	
	public TEMSearcher(TEMISearchResultDisplayer displayer)
	{
		this.displayer = displayer;
	}

	public TEMSearcher(String expression, TEMISearchResultDisplayer displayer)
	{
		this(displayer);
		this.expression = expression;
	}
	
	public void search(Object [] array) throws TEMInvalidTestException
	{
		StringBuffer desc = new StringBuffer();
		for (int i=0; i<array.length; i++)
			desc.append((i==0?"":",") + array[i].getClass().getSimpleName());
		
		int next = getNextIndex(array, -1);
		
		while (!abandoned && next != -1)
		{
			Object obj = array[next];
			
			if (startingElement != null)
			{
				if (obj instanceof TEMElement)
				{
					if (obj == startingElement)
					{
						if (DEBUG)
							System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + ".search - found starting element - " + obj.getClass().getSimpleName() + "_" + obj.hashCode());
						
						startingElement = null;
					}

					//if (DEBUG)
					//	System.out.println("Searching Element : " + ((TestSuiteElement)obj).getTreeLabel());
					((TEMElement)obj).search(this);
				}
			}
			else
			{
				if (obj instanceof TEMElement)
				{
					//if (DEBUG)
					//	System.out.println("Searching Element : " + ((TestSuiteElement)obj).getTreeLabel());
					((TEMElement)obj).search(this);
				}
				else if (obj instanceof TEMSearchProperty)
				{
					if (startingProperty != null)
					{
						if (((TEMSearchProperty)obj).propertyName == startingProperty.propertyName)
						{
							startingProperty = null;
							((TEMSearchProperty)obj).search(this);
						}
					}
					else
						((TEMSearchProperty)obj).search(this);
				}
			}

			next = getNextIndex(array, next);
		}
	}
	
	private int getNextIndex(Object [] array, int current)
	{
		int next = backward ? current - 1 : current + 1;
		
		if (backward)
		{
			if (current == -1)
			{
				return array.length - 1;
			}
			else
			{
				if (next >= 0 && next < array.length) return next;
			}
		}
		else
		{
			if (current == -1)
			{
				if (array.length > 0) return 0;
			}
			else
			{
				if (next < array.length) return next;
			}
		}
		
		return -1;
	}
	
	public void foundMatch(TEMSearchProperty searchProperty) throws TEMInvalidTestException
	{
		setLastFind(searchProperty);
		
		matchCount++;
		
		if (DEBUG)
		{
			String matchDesc = searchProperty.element.getClass().getSimpleName();
			TEMApiCall call = null;
		
			try
			{
				if (searchProperty.element instanceof TEMData)
					call = (TEMApiCall)((TEMData)searchProperty.element).getParent();
				else if (searchProperty.element instanceof TEMStringFragment)
					call = (TEMApiCall)((TEMData)searchProperty.element).getParent().getParent().getParent();
			}
			catch (ClassCastException ignore){}
			
			if (call != null)
				matchDesc += " in " + call.getProcedure() + "_" + ((TEMData)call.getDatas().get(1)).getIn().getValue();
			
			System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + ".foundMatch #" + matchCount + " - " + matchDesc);
		}
		
		switch (findMode)
		{
			case ALL_MODE:
				
				try
				{
					// These are 'automatic' actions, i.e. they are performed by the search thread, as part of a replace-all, or parameterise-all.
					// The first element effected when the button is pressed is handled by the main UI thread (running in the ScapaSearchDialog),
					// this code handles any subsequent matches in the Task.
					
					if (actionMode == REPLACE_ACTION)
					{
						searchProperty.replace(this);
						
						lastActionElement = startingElement;
						lastActionProperty = startingProperty;
						lastReplacedIndex = startingIndex;
						
						// For replace-all, only Variant (and Sampled) elements need refreshed, because they include their value in their treeble-label
						if (searchProperty.element instanceof TEMParameterChild && !allRefreshees.contains(searchProperty.element))
							allRefreshees.add(searchProperty.element);
					}
					else if (actionMode == PARAMETERISE_ACTION)
					{
						if (searchProperty.isParameterisable(this))
						{
							searchProperty.parameterise(this);
							
							lastActionElement = startingElement;
							lastActionProperty = startingProperty;
							lastReplacedIndex = startingIndex;
							
							// For parameterise-all, we'll refresh all the parent TEMData elements for all the the TEMIn and TEMStringFragments we parameterise.
							TEMData data = searchProperty.getData();
							if (data != null && !allRefreshees.contains(data))
								allRefreshees.add(data);
						}
					}
				}
				catch (Exception e)
				{
					System.out.println("Parameterisation Problem : " + e.getClass().getName() + "\n" + e.getMessage());
				}
				break;
			
			case FIND_MODE:
				
				findMode = INCREMENT_MODE;
				break;
			
			default:
				
				displayer.foundMatch(searchProperty);
				awaitInvocation();
		}
	}
	
	synchronized void awaitInvocation()
	{
		while (!abandoned && !awaken)
			try
	        {
				if (DEBUG)
					System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + " - Waiting for next search invocation...");
				
				wait(5000);
	        }
	        catch (InterruptedException e)
	        {
	        	abandoned = true;
	        	break;
	        }
		
		awaken = false; // Reset the awaken command (because we are now awake).
		
		if (DEBUG)
			System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + " - " + (abandoned ? "Search abandoned" : "Next search invoked"));		
	}
	
	public synchronized void nextMatch()
	{
		if (DEBUG)
			System.out.println(Thread.currentThread().getName() + "::" + getClass().getSimpleName() + ".nextMatch - notify");
		
		awaken = true;
		notify();
	}
	
	public void setLastFind(TEMSearchProperty find)
	{
		lastFind = find;
	}
	
	public TEMSearchProperty getLastFind()
	{
		return lastFind;
	}
	
	public String getExpression()
	{
		return expression;
	}
	
	public void setExpression(String e)
	{
		if (!e.equals(expression))
			lastFind = null;
		
		expression = e;
	}

	public String getReplacement()
	{
		return replacement;
	}
	
	public void setReplacement(String r)
	{
		replacement = r;
	}

	public boolean isCaseSensitive()
	{
		return caseSensitive;
	}
	
	public void setCaseSensitive(boolean cs)
	{
		if (cs != caseSensitive)
			lastFind = null;
		caseSensitive = cs;
	}
	
	public boolean isWholeWord()
	{
		return wholeWord;
	}
	
	public void setWholeWord(boolean ww)
	{
		if (ww != wholeWord)
			lastFind = null;
		wholeWord = ww;
	}
	
	public String describeActionMode(int actionMode)
	{
		switch (actionMode)
		{
			case NO_ACTION:
				return "None";
			case REPLACE_ACTION:
				return "Replace";
			case PARAMETERISE_ACTION:
				return "Parameterise";
			case COUNT_ACTION:
				return "Count";
			default:
				return "Unknown";
		}
	}
	
	public String describeFindMode(int findMode)
	{
		switch (findMode)
		{
			case INCREMENT_MODE:
				return "Increment";
			case FIND_MODE:
				return "Find";
			case ALL_MODE:
				return "All";
			default:
				return "Unknown";
		}
	}
}