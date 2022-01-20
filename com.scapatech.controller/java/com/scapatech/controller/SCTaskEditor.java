package com.scapatech.controller;

import java.util.Hashtable;

import org.w3c.dom.Document;

import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.IDomManipulator;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.utils.application.SubInvoker;

public class SCTaskEditor implements IDomManipulator
{
	TEMTestComponent task;
	
	boolean domCentralLocked;
	
	Hashtable<String, String[]> customisedMediatorParameterisations = new Hashtable<String, String[]>();
	
	public SCTaskEditor(TEMTestComponent task)
	{
		this.task = task;
	}
	
	public TEMTestComponent getTask()
	{
		return task;
	}
	
	public SubInvoker getSubInvoker(String mediatorId) throws SCException
	{
		SubInvoker subInvoker = null;
		
		try
		{
			subInvoker = task.getConnector().getSubInvoker(mediatorId, true);
			
			if (subInvoker == null)
				subInvoker = task.getConnector().getSubInvoker(mediatorId, false);
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to get " + SubInvoker.class.getSimpleName() + " for '" + mediatorId + "' - Unexpected " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
		
		if (subInvoker == null)
			throw new SCException(SCProtocol.USEAGE_ERR, "No such mediator '" + mediatorId + "'");
		
		return subInvoker;
	}
	
	public String [] getParameters(String mediatorId) throws SCException
	{
		String [] parameters = customisedMediatorParameterisations.get(mediatorId);
		
		if (parameters == null)
			parameters = getSubInvoker(mediatorId).getParameters();

		return parameters;
	}
	
	public void mediate(String mediatorId) throws SCException
	{
		SCTaskMediation mediation = new SCTaskMediation(this, mediatorId);
		do
		{
			try{Thread.sleep(500);}catch(InterruptedException ignore){}
		}
		while (!mediation.isComplete());
	}
	
	public void addMediatorParameter(String mediatorId, String parameter) throws SCException
	{
		String [] parameters = getParameters(mediatorId);
		
		for (int i=0; i<parameters.length; i++)
			if (parameters[i].equals(parameter))
				throw new SCException(SCProtocol.USEAGE_ERR, "Parameter '" + parameter + "' is already assigned to Mediator '" + mediatorId + "'");

		String [] newParameters = new String[parameters.length + 1];
		
		for (int i=0; i<parameters.length; i++)
			newParameters[i] = parameters[i];
		newParameters[parameters.length] = parameter;
		
		customisedMediatorParameterisations.put(mediatorId, newParameters);
	}
	
	public void replaceMediatorParameter(String mediatorId, String parameter, String replacement) throws SCException
	{
		String [] parameters = getParameters(mediatorId);
		
		int parameterIndex = -1;
		
		for (int i=0; i<parameters.length && parameterIndex < 0; i++)
			if (parameters[i].equals(parameter))
				parameterIndex = i;
		
		if (parameterIndex < 0)
			throw new SCException(SCProtocol.USEAGE_ERR, "Parameter '" + parameter + "' is not assigned to Mediator '" + mediatorId + "'");
		
		String [] newParameters = new String[parameters.length];
		
		for (int i=0; i<parameters.length; i++)
			newParameters[i] = i == parameterIndex ? replacement : parameters[i];
		
		customisedMediatorParameterisations.put(mediatorId, newParameters);
	}

	public void removeMediatorParameter(String mediatorId, String parameter) throws SCException
	{
		String [] parameters = getParameters(mediatorId);
		
		int parameterIndex = -1;
		
		for (int i=0; i<parameters.length && parameterIndex < 0; i++)
			if (parameters[i].equals(parameter))
				parameterIndex = i;
		
		if (parameterIndex < 0)
			throw new SCException(SCProtocol.USEAGE_ERR, "Parameter '" + parameter + "' is not assigned to Mediator '" + mediatorId + "'");
		
		String [] newParameters = new String[parameters.length - 1];
		
		for (int i=0; i<newParameters.length; i++)
			newParameters[i] = parameters[i<parameterIndex ? i : (i + 1)];
		
		customisedMediatorParameterisations.put(mediatorId, newParameters);
	}
	
	public void removeAllMediatorParameters(String mediatorId) throws SCException
	{
		// This just involves adding an empty String array to the customised parameterisation hashtable,
		// but we also check that its a valid mediator by calling getSubInvoker().
		
		getSubInvoker(mediatorId);
		
		customisedMediatorParameterisations.put(mediatorId, new String[0]);
	}

	public void resetMediatorParameters(String mediatorId) throws SCException
	{
		// This just involves removing any associated String [] from the customised parameterisation hashtable,
		// but we also check that its a valid mediator by calling getSubInvoker().
		
		getSubInvoker(mediatorId);
		
		customisedMediatorParameterisations.remove(mediatorId);
	}
	
	public int getMediatorParametersCount(String mediatorId) throws SCException
	{
		return getParameters(mediatorId).length;
	}
	
	public String getMediatorParameter(String mediatorId, int index) throws SCException
	{
		try
		{
			return getParameters(mediatorId)[index];
		}
		catch (IndexOutOfBoundsException e)
		{
			throw new SCException(SCProtocol.BOUNDS_ERR, "Mediator-Parameter-Index " + index + " is out-of-bounds");
		}
	}
	
	public boolean isMediatorUsingDefaultParameters(String mediatorId) throws SCException
	{
		boolean usingDefault = true;
		
		String [] customParams = customisedMediatorParameterisations.get(mediatorId);
		
		if (customParams != null)
		{
			String [] defaultParams = getSubInvoker(mediatorId).getParameters();
			
			if (customParams.length != defaultParams.length)
				usingDefault = false;
			else
				for (int i=0; i<customParams.length && usingDefault; i++)
					usingDefault = customParams[i].equals(defaultParams[i]);
			
			if (usingDefault)
				customisedMediatorParameterisations.remove(mediatorId);	// Destroy the customised parameterisation since it exactly matches the default one.
		}
		
		return usingDefault;
	}
	
	public synchronized SCTaskMediation startMediator(String mediatorId) throws SCException
	{
		return new SCTaskMediation(this, mediatorId);
	}
	
	public void display(Document usecase){}

	public boolean hasLock()
	{
		return domCentralLocked;
	}

	public void setLock(boolean input)
	{
		domCentralLocked = input;
	}

	public void freeze(){}

	public void unfreeze(){}

	public void setDomCentral(DomCentral input) throws MediatorDomException{}
}

