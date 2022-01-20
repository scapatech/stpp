package com.scapatech.controller.testeditmodel.testcomponent.execute;

import java.util.ArrayList;
import java.util.Hashtable;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMTimer extends TEMPairedMarker
{	
	ArrayList<TEMExecuteChild> timerChildren = new ArrayList<TEMExecuteChild>();
	
	boolean timed = true;
	boolean prefersCollapsed = true;
	
	public TEMTimer(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMTimer(TEMElement parent, String name, int type) throws TEMInvalidTestException
	{
		super(parent, name, type);
	}
	
	public TEMTimer(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{ 
		super.setDomElement(element);
		
		try
		{
			setTimed(getDomBooleanAttribute(element, "timed", timed));
			
			if (!(getParent() instanceof TEMExecuteLoopSection))
				setTimed(false);
		}
		catch (Exception e){}
		
		setPrefersCollapsed(getDomBooleanAttribute(element, "prefersCollapsed", prefersCollapsed));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = super.getDomElement(document);		
		
		if (!timed)
			element.setAttribute("timed", "no");
		
		try
		{
			if (getParent() != getUsecase().getExecute().getSections()[TEMExecute.EXECUTE])
				element.setAttribute("timed", "no");
		}
		catch (Exception e){}
		
		if (!prefersCollapsed)
			element.setAttribute("prefersCollapsed", "no");
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_TIMER_NAME;
	}
	
	public boolean isTimed()
	{
		return timed;
	}
	
	public void setTimed(boolean timed)
	{
		this.timed = timed;
	}
	
	public boolean prefersCollapsed()
	{
		return prefersCollapsed;
	}
	
	public void setPrefersCollapsed(boolean b)
	{
		prefersCollapsed = b;
	}
	
	/*
	 * A Timer is collapsible only if is involved in absolutely no interleaving.
	 */
	public boolean isCollapsible()
	{
		if (getType() == START)
		{
			TEMExecuteSection section = (TEMExecuteSection)getParent(); 
			ArrayList siblings = section.getExecuteChildren();
			
			TEMExecuteChild child = null;
			
			int startIndex = siblings.indexOf(this) + 1;
			int endIndex = siblings.indexOf(section.getPair(this));
			
			if (startIndex >= 0 && endIndex >= startIndex)
			{
				Hashtable<String, TEMTimer> openTimers = new Hashtable<String, TEMTimer>();
				
				for (int i=startIndex; i<endIndex; i++)
				{
					child = (TEMExecuteChild)siblings.get(i);
					
					if (child instanceof TEMTimer)
					{
						TEMTimer timer = (TEMTimer)child;
						
						if (timer.getType() == TEMTimer.START)
						{
							openTimers.put(timer.getName(), timer);
						}
						else
						{
							TEMTimer startTimer = openTimers.get(timer.getName());
							
							if (startTimer != null)
								openTimers.remove(startTimer.getName());
							else
								return false; // Discovered a FINISH Timer without a corresponding START within this particular Timer, therefore its START must precede this Timer.
						}
					}
				}
				
				return openTimers.size() == 0;
			}
			else
				return false;
		}
		else
			return false;
	}
	
	public Object [] getPresentationChildren()
	{
		return timerChildren.toArray();
	}
	
	public ArrayList getFlattenedChildren()
	{
		ArrayList flattenedChildren = new ArrayList();
		
		TEMExecuteSection section = (TEMExecuteSection)getParent(); 
		ArrayList siblings = section.getExecuteChildren();

		int startIndex = siblings.indexOf(getType() == START ? this : section.getPair(this)) + 1;
		int endIndex = siblings.indexOf(getType() == START ? section.getPair(this) : this);
		
		for (int i=startIndex; i<endIndex; i++)
			flattenedChildren.add(siblings.get(i));
		
		return flattenedChildren;
	}
	
	public boolean containsChild(ArrayList candidates)
	{
		boolean result = false;
		
		ArrayList children = getFlattenedChildren();
		
		for (int i=0; i<children.size() && !result; i++)
			for (int j=0; j<candidates.size() && !result; j++)
				result = children.get(i) == candidates.get(j);
				
		return result;
	}
	
	public boolean hasPresentationChildren()
	{
		if (getType() == START)
		{
			TEMElement myPresentationParent = getPresentationParent();
			
			for (int i=0; i<timerChildren.size(); i++)
				timerChildren.get(i).setPresentationParent(myPresentationParent);
				
			timerChildren.clear();
			
			if (prefersCollapsed() && isCollapsible())
			{
				TEMExecuteSection section = (TEMExecuteSection)getParent(); 
				ArrayList siblings = section.getExecuteChildren();
				
				TEMExecuteChild child = null;
				
				int startIndex = siblings.indexOf(this) + 1;
				int endIndex = siblings.indexOf(section.getPair(this));
				
				for (int i=startIndex; i<endIndex; i++)
				{
					child = (TEMExecuteChild)siblings.get(i);
					
					if (child instanceof TEMTimer)
					{
						TEMTimer timer = (TEMTimer)child;
						
						if (timer.getType() == TEMTimer.START)
						{
							if (timer.prefersCollapsed() && timer.isCollapsible())
							{
								i = siblings.indexOf(section.getPair(timer));
							}
						}
					}
		
					child.setPresentationParent(this);
					timerChildren.add(child);
					
				}
				
				return timerChildren.size() > 0;
			}
		}
		
		return super.hasPresentationChildren();
	}
	
	// Paste element onto the end of the sub-sequence timer
	public void pasteAdd(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		((TEMExecuteSection)getParent()).getPair(this).paste(element);
	}
}