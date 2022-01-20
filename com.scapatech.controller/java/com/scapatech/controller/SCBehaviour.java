package com.scapatech.controller;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.controller.projects.SCProject;
import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.scapa5model.Scapa5TestComponent;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;

/**
 * SCBehaviour is essentially a tree-node that corresponds to a Task.
 * A tree of such nodes is the complete behaviour of a 'test-definition'.
 * Use of an SCBehaviour simplifies the general manipulation and navigation of test-definitions. 
 * 
 * @author NeilS
 *
 */
public class SCBehaviour
{
	String connector = null;
	String taskXml = null;
	String digest = null;
	int taskSize = 0;
	int waitTime = 0;
	int deprecated = 0;
	int editorHint = 0;
	String name = null;
	String description = null;
	Hashtable<String, SCBehaviour> placeholderBehavioursMap = new Hashtable<String, SCBehaviour>();
	
	public SCBehaviour(String taskXml) throws SCException
	{
		if (!Utilities.isBlank(taskXml))
		{
			try
			{
				setComponent(TEMTestComponent.constructFromTask(taskXml));
			}
			catch (Exception e)
			{
				throw new SCException(SCProtocol.USEAGE_ERR, "Failed to create " + getClass().getSimpleName() + " from Task-XML.", e);
			}
		}
	}
	
	public SCBehaviour(String name, String description, String taskXml, int hint) throws SCException
	{
		try
		{
			TEMTestComponent testComponent = TEMTestComponent.constructFromTask(taskXml);

			testComponent.setName(name);
			if (description != null)
				testComponent.setDescription(description);
			testComponent.setEditorHint(hint);

			setComponent(testComponent);
			
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.USEAGE_ERR, "Failed to create " + getClass().getSimpleName() + " from Task-XML.", e);
		}
	}

	public SCBehaviour(String connector, String name, String description, String taskXml, String digest, int waitTime, int hint, int deprecated) throws SCException
	{
		this.name = name;
		this.description = description;
		this.taskXml = taskXml;
		this.digest = digest == null ? SCProject.getDigest(this.taskXml) : digest;
		this.taskSize = taskXml.length();
		this.waitTime = waitTime;
		this.editorHint = hint;
		this.deprecated = deprecated;
	}
	
	public SCBehaviour(TEMTestComponent component) throws SCException
	{
		setComponent(component);
	}
	
	private void setComponent(TEMTestComponent component) throws SCException
	{
		name = null;
		description = null;
		taskXml = null;
		digest = null;
		placeholderBehavioursMap.clear();
		taskSize = 0;
		waitTime = 0;
		deprecated = 0;
		
		try
		{
			Scapa5Test tesk = new Scapa5Test(component);

			ArrayList<String> list = tesk.getModalityNames();	//getPlaceholderNames();
			
			if (list.size() > 0)
			{
				for (int i=0; i<list.size(); i++)
				{
					Scapa5TestComponent modality = tesk.getComponent(list.get(i));
					
					try
					{
						placeholderBehavioursMap.put(list.get(i), new SCBehaviour(HexData.hexStringToString(modality.getTaskString())));
					
						modality.setTaskString("");
					}
					catch (Throwable t){} // Embedded task string could not be parsed as hex-encoded task xml, so we just leave it.
				}
				
				component = tesk.getScapaPapiTestComponent();
			}
		}
		catch (TEMInvalidTestException e){}	// Task contains no place-holders

		try
		{
			connector = component.getApplicationName();
			taskXml = (new DocumentHelper()).convertDocumentToStringNoDTD(component.getDomElement().getOwnerDocument());
			taskSize = taskXml.length();
			digest = SCProject.getDigest(taskXml);
			
			name = component.getName();
			description = component.getDescription();
			editorHint = component.getEditorHint();
			waitTime = component.getExecute().getTotalWaitTime();
			deprecated = component.getExecute().getDeprecated();
		}
		catch (Exception e)
		{
			throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to get valid Task-XML from Component model.", e);
		}				
	}
	
	public String getName()
	{
		return name;
	}
	
	public String getDescription()
	{
		return description;
	}
	
	public void setTaskXml(String taskXml)
	{
		this.taskXml = taskXml;
	}
	
	public String getTaskXml()
	{
		return taskXml;
	}
	
	public String getConnector()
	{
		return connector;
	}
	
	public int getTaskSize()
	{
		return taskSize;
	}

	public void setDeprecated(int deprecated)
	{
		this.deprecated = deprecated;
	}
	
	public int getDeprecated()
	{
		return deprecated;
	}
	
	public void setDigest(String digest)
	{
		this.digest = digest;
	}
	
	public String getDigest()
	{
		return digest;
	}
	
	public void setWaitTime(int waitTime)
	{
		this.waitTime = waitTime;
	}
	
	public int getWaitTime()
	{
		return waitTime;
	}
	
	public int getEditorHint()
	{
		return editorHint;
	}
	
	public String [] getPlaceholders()
	{
		return placeholderBehavioursMap.keySet().toArray(new String[placeholderBehavioursMap.size()]);
	}
	
	public String getPlaceholdersCSL()
	{
		String [] placeholders = getPlaceholders();
		
		StringBuffer placeholdersCSL = null;

		for (int i=0; i<placeholders.length; i++)
			if (i==0)
				placeholdersCSL = new StringBuffer(placeholders[i]);
			else
				placeholdersCSL.append("," + placeholders[i]);

		return placeholdersCSL == null ? null : placeholdersCSL.toString(); 	// NB: return value is null if there are no place-holders.
	}
	
	public SCBehaviour getPlacholderBehaviour(String placeholderName)
	{
		return placeholderBehavioursMap.get(placeholderName);
	}
	
	public void addPlaceholder(String placeholderName, SCBehaviour behaviour)
	{
		placeholderBehavioursMap.put(placeholderName, behaviour);
	}
	
	public boolean equals(Object object)
	{
		boolean equal = true;
		if (equal = object != null && object instanceof SCBehaviour)
		{
			SCBehaviour candidate = (SCBehaviour)object;
			
			if (equal = getDigest().equals(candidate.getDigest()))
			{
				String [] placeholders = getPlaceholders();
				
				for (int i=0; i<placeholders.length && equal; i++)
					equal = getPlacholderBehaviour(placeholders[i]).equals(candidate.getPlacholderBehaviour(placeholders[i]));
			}
		}
		
		return equal;
	}
}
