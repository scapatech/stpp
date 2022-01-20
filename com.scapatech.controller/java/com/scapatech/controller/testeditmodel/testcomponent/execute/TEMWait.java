package com.scapatech.controller.testeditmodel.testcomponent.execute;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMWait extends TEMExecuteChild
{
	public static final int HUMAN = 0;
	public static final int MACHINE = 1;
	public static final String [] types = new String[]{"human", "machine"}; //$NON_NLS-1$
	public static final String [] typeDescriptions = new String[]{"human", "machine"}; //$NON_NLS-1$
	
	int duration = 0;
	int type = HUMAN;
	TEMParameter parameter;
	
	public TEMWait(TEMElement parent)
	{
		super(parent);

	}
	
	public TEMWait(TEMElement parent, int duration, int type) throws TEMInvalidTestException
	{
		this(parent);		
		setDuration(duration);
		setType(type);
	}
	
	public TEMWait(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		this(parent);
		setDomElement(element);
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setDuration(getDomNumericAttribute(element, "duration", duration));
		setType(getDomCodedAttribute(element, "type", types, type));		
		setParameter(getDeclare().getParameter(element.getAttribute("parameter")));
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{		
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("duration", (new Integer(duration)).toString());
		element.setAttribute("type", types[type]);
		
		if (parameter != null)
		{
			element.setAttribute("parameter", parameter.getName());
		}
		
		return element;
	}
	
	public String getDomNodeName()
	{
		return DOM_WAIT_NAME;
	}	
	
	public int getDuration()
	{
		return duration;
	}
	
	public String getVariantValue(int index)
	{
		if (parameter == null)
		{
			return "" + getDuration();
		}
		else if (index < parameter.getVariants().size())
		{
			return ((TEMParameterChild)parameter.getVariants().get(index)).getValue();
		}
		else
		{
			return null;
		}
	}
	
	public void setVariantValue(int index, String value) throws TEMInvalidTestException
	{
		if (parameter == null)
		{
			setDuration((new Integer(value)).intValue());
		}
		else
		{
			parameter.setVariant(index, value);
		}
	}
	
	public int getType()
	{
		return type;
	}

	public TEMParameter getParameter()
	{
		return parameter;
	}

	public void setDuration(int duration) throws TEMInvalidTestException
	{
		if (duration < 0)
			throw new TEMInvalidTestException("Wait Duration cannot be negative");
		this.duration = duration;
	}

	public void setType(int type) throws TEMInvalidTestException
	{
		if (type < 0 || type >= types.length)
			throw new TEMInvalidTestException("Invalid Wait Type. Only valid values are " + HUMAN + " (" + typeDescriptions[HUMAN] + ") or " + MACHINE + " (" + typeDescriptions[MACHINE] + ")");
		this.type = type;
	}
	
	public void setParameter(TEMParameter parameter)
	{
		this.parameter = parameter;
	}
	
	public boolean isValidDataTypeChange(TEMParameter parameter, String type)
	{
		if (parameter == this.parameter)
		{
			try
			{
				if (!getConnector().areTypesEquivalent("int", type))
					return false;
			}
			catch (TEMInvalidTestException e){}
		}
		return true;
	}
	
	public void removeParameterReferences(TEMParameter parameter)
	{
		if (this.parameter != null)
		{
			if (this.parameter == parameter || parameter == null)
			{
				this.parameter = null;
			}
		}
	}
	
	public void copyTo(TEMTestComponent testComponent) throws TEMInvalidTestException
	{
		copyParameter(testComponent);
		
		TEMExecuteSection parent = testComponent.getExecute().getSections()[TEMExecute.INITIALISE];
		
		if (getParent() instanceof TEMExecuteLoopSection)
		{
			parent = testComponent.getExecute().getSections()[TEMExecute.EXECUTE];
		}
		else if (getParent() instanceof TEMFinalisationSection)
		{
			parent = testComponent.getExecute().getSections()[TEMExecute.FINALISE];
		}
		
		try
		{
			TEMWait wait = new TEMWait(parent, getDomElement());
			parent.addChild(wait);
		}
		catch (DocumentHelperException e)
		{
			throw new TEMInvalidTestException(e.getMessage());
		}
	}
	
	public void copyParameter(TEMTestComponent usecase) throws TEMInvalidTestException
	{
		if (parameter != null)
		{
			TEMParameter p = usecase.getDeclare().getParameter(parameter.getName());
			
			if (p == null)
			{
				try
				{
					p = new TEMParameter(usecase.getDeclare(), parameter.getDomElement());
					usecase.getDeclare().addParameter(p);

					if (parameter.getGroup() != null)
					{
						TEMGroup g = usecase.getDeclare().getGroup(parameter.getGroup().getName());
						
						if (g == null)
						{
							g = new TEMGroup(usecase.getDeclare(), parameter.getGroup().getDomElement());
							usecase.getDeclare().addGroup(g);
						}
						
						p.setGroup(g);
					}
				}
				catch (DocumentHelperException e)
				{
					throw new TEMInvalidTestException(e.getMessage());
				}
			}
		}
	}
	
	
	public int getWaitTime()
	{
		if (parameter != null) return 0;
		
		return duration;
	}
}