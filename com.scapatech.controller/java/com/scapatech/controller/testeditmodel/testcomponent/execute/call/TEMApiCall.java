package com.scapatech.controller.testeditmodel.testcomponent.execute.call;

import java.util.ArrayList;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMFinalisationSection;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.document.DocumentHelperException;

public class TEMApiCall extends TEMExecuteChild
{
	String procedure	= "";
	String duration		= "0";
	String startTime	= "";
	String endTime		= "";
	String returnValue	= "0";
	String className	= "";
	String function		= "";
	String signature	= "";

	ArrayList datas = new ArrayList();
	
	String deprecated = null;
	boolean noop = false;
	
	public TEMApiCall(TEMElement parent)
	{
		super(parent);
	}
	
	public TEMApiCall(TEMElement parent, Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		super(parent);
		setDomElement(element);
	}
	
	public TEMApiCall(TEMElement parent, String procedureName) throws TEMInvalidTestException
	{		
		super(parent);

		setProcedure(procedureName);

		Application app = getConnector();
		
		deprecated = app.getProcedureDeprecated(procedure);
		noop = app.isProcedureNoop(procedure);
		
		String [][] callData = app.getCallData(procedure);
		
		for (int i=0; i<callData[0].length; i++)
			datas.add(new TEMData(this, callData[0][i], callData[1][i], callData[2][i], callData[3][i], callData[4][i], callData[5][i]));
	}
	
	public void refreshFromConnector() throws TEMInvalidTestException
	{
		Application app = getConnector();
		
		deprecated = app.getProcedureDeprecated(procedure);
		noop = app.isProcedureNoop(procedure);
		
		String [][] callData = app.getCallData(procedure);
		
		for (int i=0; i<datas.size(); i++)
		{
			if (i < callData[0].length)
				((TEMData)datas.get(i)).refreshFromConnector(callData[0][i], callData[1][i], callData[2][i]);
			else
				((TEMData)datas.get(i)).refreshFromConnector(null, null, null);
		}
	}
	
	public void setDomElement(Element element) throws DocumentHelperException, TEMInvalidTestException
	{
		setProcedure(element.getAttribute("procedure"));
		setDuration(element.getAttribute("duration"));
		setStartTime(element.getAttribute("startTime"));
		setEndTime(element.getAttribute("endTime"));
		setReturnValue(element.getAttribute("return"));
		setClassName(element.getAttribute("class"));
		setFunction(element.getAttribute("function"));
		setSignature(element.getAttribute("signature"));
		
		NodeList dataNodes = element.getElementsByTagName("data");
		int dataNodesCount = dataNodes.getLength(); 
		
		Application app = getConnector();
		
		deprecated = app.getProcedureDeprecated(procedure);
		noop = app.isProcedureNoop(procedure);
		
		String [][] callData = app.getCallData(procedure);
		
		for (int i=0; i<dataNodesCount; i++)
		{
			if (i < callData[0].length)
				datas.add(new TEMData(this, (Element)dataNodes.item(i), callData[0][i], callData[1][i], callData[2][i], callData[3][i], callData[4][i], callData[5][i]));
			else
				datas.add(new TEMData(this, (Element)dataNodes.item(i)));
		}
	}
	
	public Element getDomElement(Document document) throws DocumentHelperException
	{		
		
		Element element = document.createElement(getDomNodeName());
		
		element.setAttribute("procedure", procedure);
		if (!duration.equals(""))
			element.setAttribute("duration", duration);
		if (!startTime.equals(""))			
			element.setAttribute("startTime", startTime);
		if (!endTime.equals(""))
			element.setAttribute("endTime", endTime);
		element.setAttribute("return", returnValue);
		if (!className.equals(""))
			element.setAttribute("class", className);
		if (!function.equals(""))
			element.setAttribute("function", function);
		if (!signature.equals(""))
			element.setAttribute("signature", signature);
		
		for (int i=0; i<datas.size(); i++)
		{
			element.appendChild(((TEMData)datas.get(i)).getDomElement(document));
		}

		return element;
	}

	public String getDomNodeName()
	{
		return DOM_CALL_NAME;
	}
	
	public boolean hasChildren()
	{
		return (datas.size() > 0);
	}
	
	public Object [] getChildren()
	{
		return datas.toArray();
	}
	
	public ArrayList getDatas()
	{
		return datas;
	}
	
	public void addData(TEMData data)
	{
		datas.add(data);
	}
	

	public void insertChild(TEMData newChild, TEMData beforeChild)
	{
		datas.add(datas.indexOf(beforeChild), newChild);
	}
	
	public void insertChildBeforeExtraArgs(TEMData newChild)
	{
		for (int i=0; i<datas.size(); i++)
		{
			if (((TEMData)datas.get(i)).isExtra())
			{
				insertChild(newChild, (TEMData)datas.get(i));
				break;
			}
		}
		
		if (!datas.contains(newChild))
			addData(newChild);
	}
	
	public void removeChild(TEMElement child)
	{
		datas.remove(child);
	}
	
	public String getProcedure()
	{
		return procedure;
	}
	
	public String getDuration()
	{
		return duration;
	}
	
	public String getStartTime()
	{
		return startTime;
	}
	
	public String getEndTime()
	{
		return endTime;
	}
	
	public String getTimingString()
	{
		String timing = "";
		
		if (getStartTime().trim().equals("") && getEndTime().trim().equals("") && getDuration().trim().equals(""))
		{
			timing = "No timing information recorded";
		}
		else
		{
			if (!getStartTime().trim().equals("")) 
				timing += "Start: " + getStartTime();
			
			if (!getEndTime().trim().equals(""))
			{
				if (!timing.equals(""))
					timing += ", ";
				timing += "End: " + getEndTime();
			}

			if (!getDuration().trim().equals(""))
			{
				if (!timing.equals(""))
					timing += ", ";
				timing += "Duration: " + getDuration() + " ms";
			}
		}
		
		return timing;
	}
	
	public String getReturnValue()
	{
		return returnValue;
	}

	public String getClassName()
	{
		return className;
	}
	
	public String getFunction()
	{
		return function;
	}
	
	public String getSignature()
	{
		return signature;
	}
	
	public int getDataIndex(String description)
	{
		for (int i=0; i<datas.size(); i++)
		{
			if (((TEMData)datas.get(i)).getDescription().equals(description))
			{
				return i;
			}
		}
		
		return -1;
	}
	
	public boolean isDeprecated()
	{
		return deprecated != null;
	}
	
	public String getDeprecated()
	{
		return deprecated;
	}
	
	public boolean isNoop()
	{
		return noop;
	}

	public void setProcedure(String procedure) throws TEMInvalidTestException
	{
		String desc = "API Call Procedure-Name";
		
		if (procedure != null)
			procedure = procedure.trim();
		
		validateProperty(desc, procedure);
		
		if (!getConnector().containsProcedure(procedure))
			throw new TEMInvalidTestException(desc + " '" + procedure + "' not found in " + getConnector().getApplicationName() + " application connector");
		
		this.procedure = procedure;
	}
	
	public void setDuration(String duration)
	{
		if (duration == null) duration = "0";
		this.duration = duration.trim();
	}
	
	public void setStartTime(String startTime)
	{
		if (startTime == null) startTime = "";
		this.startTime = startTime.trim();
	}
	
	public void setEndTime(String endTime)
	{
		if (endTime == null) endTime = "";
		this.endTime = endTime.trim();
	}
	
	public void setReturnValue(String returnValue)
	{
		if (returnValue == null) returnValue = "0";
		returnValue = returnValue.trim();
		if (returnValue.equals("")) returnValue = "0";
		this.returnValue = returnValue;
	}
	
	public void setClassName(String className)
	{
		if (className == null) className = "";
		this.className = className.trim();
	}
	
	public void setFunction(String function)
	{
		if (function == null) function = "";
		this.function = function.trim();
	}
	
	public void setSignature(String signature)
	{
		if (signature == null) signature = "";
		this.signature = signature.trim();
	}

	public void remove(TEMElement child)
	{
		datas.remove(child);
	}
	
	public boolean isValidDataTypeChange(TEMParameter parameter, String type)
	{
		for (int i=0; i<datas.size(); i++)
		{
			if (!((TEMData)datas.get(i)).isValidDataTypeChange(parameter, type))
				return false;
		}
		return true;	
	}
	
	public TEMData getTypedData(String type)
	{
		for (int i=0; i<datas.size(); i++)
		{
			if (((TEMData)datas.get(i)).getType().equals(type))
				return (TEMData)datas.get(i);
		}
		
		return null;
	}
	
	public void removeParameterReferences(TEMParameter parameter)
	{
		for (int i=0; i<datas.size(); i++)
		{
			((TEMData)datas.get(i)).removeParameterReferences(parameter);
		}
	}
	
	// Copy this call to specified TestComponent
	public void copyTo(TEMTestComponent testComponent) throws TEMInvalidTestException
	{
		for (int i=0; i<datas.size(); i++)
		{
			((TEMData)datas.get(i)).copyParameters(testComponent);
		}
		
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
			TEMApiCall call = new TEMApiCall(parent, getDomElement());
			parent.addChild(call);
		}
		catch (DocumentHelperException e)
		{
			throw new TEMInvalidTestException(e.getMessage());
		}
	}
	
	public void search(TEMSearcher searcher) throws TEMInvalidTestException
	{
		Object [] searchArray = new Object[datas.size()];
		
		for (int i=0; i<datas.size(); i++)
		{
			searchArray[i] = datas.get(i);
		}
		
		searcher.search(searchArray);

		/*
		Object [] searchArray = new Object[7 + datas.size()];
		
		searchArray[0] = new SearchProperty(this, "returnValue", getReturnValue()); 
		searchArray[1] = new SearchProperty(this, "startTime", getStartTime());
		searchArray[2] = new SearchProperty(this, "endTime", getEndTime());
		searchArray[3] = new SearchProperty(this, "duration", getDuration());
		searchArray[4] = new SearchProperty(this, "class", getClassName());
		searchArray[5] = new SearchProperty(this, "function", getFunction());
		searchArray[6] = new SearchProperty(this, "signature", getSignature());

		for (int i=0; i<datas.size(); i++)
		{
			searchArray[i + 7] = datas.get(i);
		}
		
		searcher.search(searchArray);
		*/
	}
	
	public void equivalenceProcess(ArrayList types) throws TEMInvalidTestException
	{
		for (int i=0; i<datas.size(); i++)
		{
			((TEMData)datas.get(i)).equivalenceProcess(types);
		}
	}
	
	public void getUniqueValues(String type, ArrayList uniqueValues)
	{
		for (int i=0; i<datas.size(); i++)
		{
			((TEMData)datas.get(i)).getUniqueValues(type, uniqueValues);
		}
	}

	public void parameterise(String value) throws TEMInvalidTestException
	{
		for (int i=0; i<datas.size(); i++)
		{
			((TEMData)datas.get(i)).parameterise(value);
		}
	}
}