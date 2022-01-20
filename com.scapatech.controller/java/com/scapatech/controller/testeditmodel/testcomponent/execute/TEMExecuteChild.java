package com.scapatech.controller.testeditmodel.testcomponent.execute;

import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.utils.document.DocumentHelperException;

public abstract class TEMExecuteChild extends TEMTestComponentElement
{
	public TEMExecuteChild(TEMElement parent)
	{
		super(parent);
	}
	
	public boolean canpaste()
	{
		return true;
	}	
	
	public void paste(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		if (element.getNodeName().equals(DOM_CALL_NAME))
		{
			((TEMExecuteSection)getParent()).insertChild(new TEMApiCall((TEMExecuteSection)getParent(), element), this);
		}
		else if (element.getNodeName().equals(DOM_WAIT_NAME))
		{
			((TEMExecuteSection)getParent()).insertChild(new TEMWait((TEMExecuteSection)getParent(), element), this);
		}
		else if (element.getNodeName().equals(DOM_TIMER_NAME))
		{
			((TEMExecuteSection)getParent()).insertChild(new TEMTimer((TEMExecuteSection)getParent(), element), this);
		}
		else if (element.getNodeName().equals(DOM_MARK_NAME))
		{
			((TEMExecuteSection)getParent()).insertChild(new TEMMark((TEMExecuteSection)getParent(), element), this);
		}		
		else
		{
			throw new TEMInvalidTestException(getInvalidContainmentMessage(element));
		}
	}
	
	public int getWaitTime()
	{
		return 0;
	}
	
	/*
	public String toString()
	{
		return TestSuiteLabels.getLabel(this, false);
	}
	*/
}