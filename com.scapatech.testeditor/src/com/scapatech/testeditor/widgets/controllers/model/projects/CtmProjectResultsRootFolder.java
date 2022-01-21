package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;

public class CtmProjectResultsRootFolder extends CtmProjectResultsFolder
{
	static String DEFINITION = "The Results Folder is a logical folder, within a Project, containing all of it's Results Databases. Each Results Database contains test-execution results data, along with executable Snapshots of the test-definitions that generated them.";
	
	public CtmProjectResultsRootFolder(CtmProject parent)
	{
		super(parent, TestEditorPlugin.getString("RESULTS"));
	}
	
	public String getPresentationName()
	{
		return name;
	}
		
	public String getDatabaseId()
	{
		return "";
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return name;
	}

	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return DEFINITION;
	}

	public String getInformation()
	{
		StringBuffer info = new StringBuffer();
		
		info.append("Name:  " +  getPresentationName());
		
		info.append("\n\nProject:  " +  getCtmProject().getPresentationName());
		
		info.append("\n\nDefinition:  " + DEFINITION);
		
		return info.toString();
	}

	protected String getFullTypePath()
	{
		return "";
	}

	protected String getFullTypePath(String leaf)
	{
		return leaf;
	}
	
	public void getUserFolderNames(ArrayList<String> folderNames)
	{
		// Do nothing, by overriding this method we terminate recursion. 
	}

	public void getUserFolderDescriptions(ArrayList<String> folderDescriptions)
	{
		// Do nothing, by overriding this method we terminate recursion. 
	}
	
	public void getUserFolderIds(ArrayList<String> folderIds)
	{
		// Do nothing, by overriding this method we terminate recursion. 
	}
}
