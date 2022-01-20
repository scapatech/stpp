package com.scapatech.controller.testeditmodel.testcomponent.execute;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.utils.document.DocumentHelperException;

public abstract class TEMExecuteSection extends TEMTestComponentElement
{
	public static final int CALL = 0;
	public static final int WAIT = 1;
	public static final int TIMER = 3;
	
	protected ArrayList children = new ArrayList();
	
	public TEMExecuteSection(TEMElement parent)
	{
		super(parent);
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{
		Element element = document.createElement(getDomNodeName());
		
		for (int i=0; i<children.size(); i++)
		{
			element.appendChild(((TEMElement)children.get(i)).getDomElement(document));
		}
		return element;
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
	}
	
	public boolean hasChildren()
	{
		return (children.size() > 0);
	}
	
	public Object [] getChildren()
	{
		return children.toArray();
	}
	
	public ArrayList getExecuteChildren()
	{
		return children;
	}
	
	public void clear()
	{
		children.clear();
	}
	
	public void removeChild(TEMElement child)
	{
		children.remove(child);
	}

	public void addChild(TEMElement child)
	{
		children.add(child);
	}
	
	public void insertChild(TEMElement newChild, TEMElement beforeElement)
	{
		children.add(children.indexOf(beforeElement), newChild);
	}
	
	public void insertChild(TEMElement newChild)
	{
		children.add(0, newChild);
	}
	
	public void insertChildAfter(TEMElement newChild, TEMElement afterElement)
	{
		if (afterElement == children.get(children.size() - 1))
		{
			addChild(newChild);
		}
		else
		{
			children.add(children.indexOf(afterElement) + 1, newChild);
		}
	}
	
	public Object[] getPresentationChildren()
	{
		ArrayList<TEMExecuteChild> prChildren = new ArrayList<TEMExecuteChild>();
		
		TEMExecuteChild child = null;
		
		for (int i=0; i<children.size(); i++)
		{
			child = (TEMExecuteChild)children.get(i);
			
			if (child instanceof TEMTimer)
			{
				TEMTimer timer = (TEMTimer)child;
				
				if (timer.getType() == TEMTimer.START)
				{
					if (timer.prefersCollapsed() && timer.isCollapsible())
					{
						i = children.indexOf(getPair(timer));
					}
				}
			}

			prChildren.add(child);
		}
		
		return prChildren.toArray();
	}

	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		if (element.getNodeName().equals(DOM_CALL_NAME))
		{
			children.add(new TEMApiCall(this, element));
		}
		else if (element.getNodeName().equals(DOM_WAIT_NAME))
		{
			children.add(new TEMWait(this, element));
		}
		else
		{
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
		}
	}
	
	public TEMTestComponentElement [] getExtremes(ArrayList childrenSubset)
	{
		int lower = children.size() - 1, upper = 0;
		
		for (int i=0; i<childrenSubset.size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)childrenSubset.get(i);
			
			int index = children.indexOf(child);
			
			if (index <= lower)
				lower = index;
			if (index >= upper)
				upper = index;
			
			// If a collapsed timer node is selected, and none of its children are selected then set the Finish Timer node as the end of the extreme 
			if (child instanceof TEMTimer && ((TEMTimer)child).prefersCollapsed() && ((TEMTimer)child).isCollapsible())
				if (!((TEMTimer)child).containsChild(childrenSubset))
				{
					index = children.indexOf(((TEMExecuteSection)child.getParent()).getPair((TEMTimer)child));
					
					if (index <= lower)
						lower = index;
					if (index >= upper)
						upper = index;
				}
		}

		return new TEMTestComponentElement[]{(TEMTestComponentElement)children.get(lower), (TEMTestComponentElement)children.get(upper)};
	}
	
	public boolean isValidDataTypeChange(TEMParameter parameter, String type)
	{
		for (int i=0; i<children.size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)children.get(i);
			
			if (child instanceof TEMApiCall)
			{
				if (!((TEMApiCall)child).isValidDataTypeChange(parameter, type))
					return false;
			}
			if (child instanceof TEMWait)
			{
				if (!((TEMWait)child).isValidDataTypeChange(parameter, type))
					return false;
			}
		}
		return true;	
	}
	
	public boolean isTimerNameUsed(TEMPairedMarker marker, String name)
	{	
		TEMExecuteChild child;
		
		for (int i=0; i<children.size(); i++)
		{
			child = (TEMExecuteChild)children.get(i);

			if (marker != null)
			{
				boolean bool = (child.getClass().equals(getPair(marker)));
			}
			
			if ((marker != null) && ((child.equals(marker)) || (child.equals(getPair(marker)))))
				continue; 
			
			if (child instanceof TEMTimer)
			{
				if ((((TEMTimer)child).name.equals(name)))
						return true;
			}
		}		
		return false;
	}
	
	public TEMPairedMarker getPair(TEMPairedMarker element)
	{
		TEMExecuteChild child;
		String name = element.getName();
		for (int i=0; i<children.size(); i++)
		{
			child = (TEMExecuteChild)children.get(i);

			if ((child instanceof TEMPairedMarker) && (child.getClass().equals(element.getClass())))
			{
				if ((!child.equals(element)) &&((TEMPairedMarker)child).getName().equals(element.getName()))
					return (TEMPairedMarker)child;
			}
		}
		return null;	
	}
	
	public boolean canpaste()
	{
		return true;
	}
	
	public void removeParameterReferences(TEMParameter parameter)
	{
		for (int i=0; i<children.size(); i++)
		{
			TEMExecuteChild child = (TEMExecuteChild)children.get(i);
			
			if (child instanceof TEMApiCall)
			{
				((TEMApiCall)child).removeParameterReferences(parameter);
			}
			if (child instanceof TEMWait)
			{
				((TEMWait)child).removeParameterReferences(parameter);
			}
		}
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[children.size()];
		
		for (int i=0; i<children.size(); i++)
		{
			searchArray[i] = children.get(i);
		}
		
		searcher.search(searchArray);
	}
	
	public void collapseWaits() throws TEMInvalidTestException
	{
		int accumulatedWait = -1;
		int index = 0;
		
		while (index < children.size())
		{
			TEMExecuteChild child = (TEMExecuteChild)children.get(index);
			
			boolean checkAccumulator = true;

			if (child instanceof TEMWait)
			{
				if (((TEMWait)child).getParameter() == null)
				{
					accumulatedWait = ((accumulatedWait == -1) ? 0 : accumulatedWait) + ((TEMWait)child).getDuration();
					
					removeChild(child);
					checkAccumulator = false;
				}
			}
			
			if (checkAccumulator)
			{
				if (accumulatedWait != -1)
				{
					insertChild(new TEMWait(this, accumulatedWait, TEMWait.HUMAN), child);
					
					accumulatedWait = -1;
					index++;
				}
				index++;
			}
		}
		
		if (accumulatedWait != -1)
		{
			addChild(new TEMWait(this, accumulatedWait, TEMWait.HUMAN));
		}
	}
	
	public void removeWaits() throws TEMInvalidTestException
	{
		int index = 0;
		while (index < children.size())
		{
			TEMExecuteChild child = (TEMExecuteChild)children.get(index);
			
			if (child instanceof TEMWait)
			{
				removeChild(child);
			}
			else
			{
				index++;
			}
		}
	}
	
	public void resetWaits() throws TEMInvalidTestException
	{
		removeWaits();
		
		Date end = null;
		
		int index = 0;
		
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		
		while (index < children.size())
		{
			try
			{
				TEMExecuteChild child = (TEMExecuteChild)children.get(index++);
				
				if (child instanceof TEMApiCall)
				{
					TEMApiCall call = (TEMApiCall)child;
					
					if (end != null)
					{
						Date start = format.parse(call.getStartTime());

						if (start != null)
						{
							long wait = start.getTime() - end.getTime();
							
							if (wait <= Integer.MAX_VALUE && wait >= 10)
							{
								insertChild(new TEMWait(this, (int)wait, TEMWait.HUMAN), child);
								index++;
							}
						}
					}
					
					end = format.parse(call.getEndTime());
				}
			}
			catch (Exception e)
			{
				System.out.println("Error " + e.getMessage());
			}
		}
	}
	
	public void removeTimers() throws TEMInvalidTestException {
		int index = 0;
		while (index < children.size())	{
			TEMExecuteChild child = (TEMExecuteChild)children.get(index);
			
			if (child instanceof TEMTimer) {
				removeChild(child);
			} else {
				index++;
			}
		}
	}
	
	public void setTimerPresentationPreference(boolean prefersCollapsed)
	{
		for (int i=0; i<children.size(); i++)
			if ((TEMExecuteChild)children.get(i) instanceof TEMTimer)
				((TEMTimer)children.get(i)).setPrefersCollapsed(prefersCollapsed);
	}
	
	public void removeWaits(long maxExclusive) throws TEMInvalidTestException {
	    removeWaits(0, maxExclusive);
	}
	
	public void removeWaits(long minInclusive, long maxExclusive) throws TEMInvalidTestException {
		int index = 0;
		long waitTimeMs;
		while (index < children.size())	{
			TEMExecuteChild child = (TEMExecuteChild)children.get(index);
			
			if (child instanceof TEMWait) {
			    waitTimeMs = ((TEMWait)child).getWaitTime();
			    if (waitTimeMs >= minInclusive && waitTimeMs < maxExclusive) {
			        removeChild(child);
			    } else {
			        index++;
			    }
			} else {
				index++;
			}
		}
	}
	
}