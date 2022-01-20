package com.scapatech.controller.testeditmodel.testcomponent.execute;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMExecute extends TEMTestComponentElement
{
	public static final int INITIALISE = 0;
	public static final int EXECUTE = 1;
	public static final int FINALISE = 2;
	
	TEMExecuteSection [] sections = new TEMExecuteSection[]{new TEMInitialisationSection(this), new TEMExecuteLoopSection(this), new TEMFinalisationSection(this)};
	
	public TEMExecute(TEMElement parent)
	{
		super(parent);		
	}
	
	public TEMExecute(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);		
		setDomElement(element);
	}
		
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		NodeList marks = element.getElementsByTagName("mark");
		int marksCount = marks.getLength();
		int currentSection = INITIALISE;
		
		if (marksCount == 0)
		{
			currentSection = EXECUTE;
		}
		else if (marksCount == 2)
		{
			for (int i=0; i<2; i++)
				if (!((Element)marks.item(0)).getAttribute("type").equals(TEMMark.types[0]))
					throw new TEMInvalidTestException("Invalid start/finish marks");
		}
		else
		{
			throw new TEMInvalidTestException("Invalid start/finish marks");
		}

		NodeList nodes = element.getChildNodes();
		int nodesCount = nodes.getLength();
		
		for (int i=0; i<nodesCount; i++)
		{
			if (nodes.item(i) instanceof Element)
			{
				Element childElement = (Element)nodes.item(i);
				
				if (childElement.getNodeName().equals("call"))
				{
					sections[currentSection].addChild(new TEMApiCall(sections[currentSection], childElement));
				}
				else if (childElement.getNodeName().equals("wait"))
				{
					sections[currentSection].addChild(new TEMWait(sections[currentSection], childElement));
				}
				else if (childElement.getNodeName().equals("timer"))
				{
					sections[currentSection].addChild(new TEMTimer(sections[currentSection], childElement));
				}
				else if (childElement.getNodeName().equals("mark"))
				{
					currentSection++;
				}
			}
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());

		boolean insertMarks = false;
		if (sections[INITIALISE].getChildren().length > 0 || sections[FINALISE].getChildren().length > 0)
			insertMarks = true;
		
		for (int i=0; i<sections.length; i++)
		{
			if (insertMarks)
			{
				if (i==EXECUTE)
				{
					Element mark = document.createElement("mark");
		
					mark.setAttribute("name", "default");
					mark.setAttribute("type", "start");
					
					element.appendChild(mark);
				}
				
				if (i==FINALISE)
				{
					Element mark = document.createElement("mark");
		
					mark.setAttribute("name", "default");
					mark.setAttribute("type", "finish");
					
					element.appendChild(mark);
				}
			}
			
			Object [] children = sections[i].getChildren();
			
			for (int j=0; j<children.length; j++)
				element.appendChild(((TEMElement)children[j]).getDomElement(document));
		}

		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_EXECUTE_NAME;
	}
	
	public boolean hasChildren()
	{
		return true;
	}
	
	public Object [] getChildren()
	{
		return sections;
	}
	
	public TEMExecuteSection [] getSections()
	{
		return sections;
	}
	
	public ArrayList getAllChildren()
	{
		ArrayList allChildren = new ArrayList();
		
		for (int i=0; i<sections.length; i++)
			allChildren.addAll(((TEMExecuteSection)sections[i]).getExecuteChildren());
		
		return allChildren;
	}
	
	public int getDeprecated() throws TEMInvalidTestException
	{
		int deprecated = 0;
		ArrayList kids;
		Application app = getConnector();
		
		for (int i=0; i<sections.length && deprecated < 2; i++)
		{
			kids = ((TEMExecuteSection)sections[i]).getExecuteChildren();
			
			for (int j=0; j<kids.size() && deprecated < 2; j++)
				try
				{
					if (app.isProcedureNoop(((TEMApiCall)kids.get(j)).getProcedure()))
						deprecated = 2;
					else if (app.getProcedureDeprecated(((TEMApiCall)kids.get(j)).getProcedure()) != null)
						deprecated = 1;
				}
				catch (ClassCastException ignore){}
		}
		
		return deprecated;
	}
	
	public boolean isEmpty()
	{
		boolean empty = true;
		
		for (int i=0; i<sections.length && empty; i++)
			empty = !((TEMExecuteSection)sections[i]).hasChildren();
		
		return empty;
	}
	
	public TEMExecute getExecute()
	{
		return this;
	}

	public void clear()
	{
		for (int i=0; i<sections.length; i++)
			sections[i].clear();
	}
	
	public boolean isValidDataTypeChange(TEMParameter parameter, String type)
	{
		for (int i=0; i<sections.length; i++)
			if (!((TEMExecuteSection)sections[i]).isValidDataTypeChange(parameter, type))
				return false;

		return true;	
	}
	
	public void removeParameterReferences(TEMParameter parameter)
	{
		for (int i=0; i<sections.length; i++)
			((TEMExecuteSection)sections[i]).removeParameterReferences(parameter);
	}
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
	}
	
	public int getTotalWaitTime()
	{
		return ((TEMExecuteLoopSection)sections[EXECUTE]).getTotalWaitTime();
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[sections.length];
		
		for (int i=0; i<sections.length; i++)
			searchArray[i] = sections[i];
		
		searcher.search(searchArray);
	}
	
	public void collapseWaits() throws TEMInvalidTestException
	{
		for (int i=0; i<sections.length; i++)
			sections[i].collapseWaits();
	}

	public void removeWaits() throws TEMInvalidTestException
	{
		for (int i=0; i<sections.length; i++)
			sections[i].removeWaits();
	}
	
	public void resetWaits() throws TEMInvalidTestException
	{
		for (int i=0; i<sections.length; i++)
			sections[i].resetWaits();
	}
	
	public void removeTimers() throws TEMInvalidTestException 
	{
		for (int i=0; i<sections.length; i++)
			sections[i].removeTimers();
	}
	
	public void setTimerPresentationPreference(boolean prefersCollapsed)
	{
		for (int i=0; i<sections.length; i++)
			sections[i].setTimerPresentationPreference(prefersCollapsed);
	}
	

	public void removeWaits(long maxExclusive) throws TEMInvalidTestException
	{
	    removeWaits(0, maxExclusive);
	}
	
	public void removeWaits(long minInclusive, long maxExclusive) throws TEMInvalidTestException
	{
		for (int i=0; i<sections.length; i++)
			sections[i].removeWaits(minInclusive, maxExclusive);
	}
}
