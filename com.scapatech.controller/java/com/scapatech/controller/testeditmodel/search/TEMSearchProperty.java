package com.scapatech.controller.testeditmodel.search;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;

public class TEMSearchProperty
{
	public TEMElement element;
	public String propertyName;
	public String propertyValue;
	
	public int startIndex;
	public int endIndex;
	
	public TEMSearchProperty(TEMElement element, String propertyName, String propertyValue)
	{
		this.element = element;
		this.propertyName = propertyName;
		this.propertyValue = propertyValue;
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		//System.out.println("Searching Property : " + propertyName + ":[" + propertyValue + "]");
		
		startIndex = searcher.backward ? propertyValue.length() : 0;
		
		if (searcher.startingIndex != -1)
			startIndex = searcher.startingIndex;

		while (!searcher.abandoned && startIndex != -1)
		{
			String expression = searcher.getExpression();
			
			if (searcher.startingIndex != -1)
				searcher.startingIndex = -1;
			
			if (searcher.backward)
				startIndex = caseMe(searcher, propertyValue).lastIndexOf(caseMe(searcher, expression), startIndex);
			else
				startIndex = caseMe(searcher, propertyValue).indexOf(caseMe(searcher, expression), startIndex);
			
			if (startIndex != -1)
			{
				endIndex = startIndex + expression.length();
				
				if (!searcher.isWholeWord() || (searcher.isWholeWord() && isWhole(searcher)))
					searcher.foundMatch(this);
				
				startIndex = searcher.startingElement != null ? -1 : searcher.backward ? startIndex-1 : startIndex+1;
			}
		}
	}
	
	public void replace(TEMSearcher searcher) throws TEMInvalidTestException
	{
		if (element instanceof TEMIntent)
			((TEMIntent)element).replace(searcher, startIndex, endIndex);
		else if (element instanceof TEMData && propertyName.equals("value_in"))
			((TEMData)element).getIn().replace(searcher, startIndex, endIndex);
		else if (element instanceof TEMData && propertyName.equals("value_out"))
			((TEMData)element).getOut().replace(searcher, startIndex, endIndex);
		else if (element instanceof TEMGroup)
			((TEMGroup)element).replace(searcher, startIndex, endIndex);
		else if (element instanceof TEMParameter)
			((TEMParameter)element).replace(searcher, startIndex, endIndex);
		else if (element instanceof TEMParameterChild)
			((TEMParameterChild)element).replace(searcher, startIndex, endIndex);
		
		searcher.startingProperty = this;
		searcher.startingIndex = startIndex;
	}
	
	public void parameterise(TEMSearcher searcher) throws TEMInvalidTestException
	{
		try
		{
			if (element instanceof TEMIntent)
				((TEMIntent)element).parameterise(searcher, startIndex, endIndex);
			else if (element instanceof TEMData && propertyName.equals("value_in"))
				((TEMData)element).getIn().parameterise(searcher, startIndex, endIndex);
			else if (element instanceof TEMData && propertyName.equals("value_out"))
				((TEMData)element).getOut().parameterise(searcher, startIndex, endIndex);
			
			searcher.startingProperty = this;
			
			if (element instanceof TEMData)
				if (((TEMData)element).hasChildren())
					searcher.startingProperty.propertyName = "value";
		}
		catch (Exception e)
		{
			throw new TEMInvalidTestException(e.getClass().getName() + " - " + e.getMessage());
		}
	}
	
	public boolean isParameterisable(TEMSearcher searcher) throws TEMInvalidTestException
	{
		if (element instanceof TEMIntent)
			return !element.hasChildren() && ((TEMIntent)element).getParameter() == null;

		if (element instanceof TEMData)
		{
			if (propertyName.equals("value_in"))
			{
				if (!((TEMData)element).getIn().hasChildren())
				{
					if (isWholeValueMatched(searcher))
					{
						if (((TEMData)element).getOut() == null)
							return true;
						else
							return (((TEMData)element).getOut().getValue().equals(propertyValue));
					}
					else if (((TEMData)element).getConnector().areTypesEquivalent("string", ((TEMData)element).getType()))
						return true;
				}
			}
			else if (propertyName.equals("value_out"))
			{
				if (!((TEMData)element).getOut().hasChildren() && isWholeValueMatched(searcher))
				{
					if (((TEMData)element).getIn() == null)
						return true;
					else
						return (((TEMData)element).getIn().getValue().equals(propertyValue));
				}
			}
		}
		return false;
	}
	
	public TEMData getData()
	{
		if (element != null)
		{
			if (element instanceof TEMData)
				return (TEMData)element;
			else if (element instanceof TEMIntent)
				return ((TEMIntent)element).getData();
		}
		return null;
	}
	
	private String caseMe(TEMSearcher searcher, String casee)
	{
		return searcher.isCaseSensitive() ? casee : casee.toLowerCase();
	}
	
	private boolean isWhole(TEMSearcher searcher)
	{
		if (isAlphaNumeric(searcher.getExpression()))
		{
			if (startIndex > 0 && Character.isLetterOrDigit(propertyValue.charAt(startIndex - 1)))
				return false;
			
			if (endIndex < propertyValue.length() && Character.isLetterOrDigit(propertyValue.charAt(endIndex)))
				return false;
		}
		else
		{
			if (startIndex > 0 && " 	".indexOf(propertyValue.charAt(startIndex - 1)) == -1)
				return false;
			
			if (endIndex < propertyValue.length() && " 	".indexOf(propertyValue.charAt(endIndex)) == -1)
				return false;
		}
		
		return true;
	}
	
	private boolean isAlphaNumeric(String string)
	{
		char [] chars = string.toCharArray();
		for (int i=0; i<chars.length; i++) if (!Character.isLetterOrDigit(chars[i])) return false;
		return true;
	}
	
	private boolean isWholeValueMatched(TEMSearcher searcher)
	{
		return startIndex == 0 && endIndex == propertyValue.length();
	}
}