package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;

import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class CtmProjectTask extends CtmComponent
{
	public CtmProjectTask(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
	}
	
	public String getTypeLabel()
	{
		//return TestEditorPlugin.getString(getType());
		if (placeholdersCache.length > 0)
			return TestEditorPlugin.getString(SCProjectsHelper.WORKFLOW_TLA) + " " + TestEditorPlugin.getString("COMPONENT");
		else
			return TestEditorPlugin.getString("COMPONENT");
	}
	
	/*
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(getType().equals("WFL") ? TestEditorImageManager.IMG_WORKFLOW : (getType().equals("SCN") ? TestEditorImageManager.IMG_SCENARIO : TestEditorImageManager.IMG_SCAPA_GREY));
	}
	*/
	
	public String getUniqueSettingsId() 
	{
		return getCtmProject().getUniqueSettingsId() + "\\" + SCProjectsHelper.COMPONENT_TLA + /*"\\" + ((CtmProjectTasksFolder)getParent()).getName() +*/ "\\" + getName();
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());

		try
		{
			ScapaJapiController cntrlr = getScapaJapiController();
			String projectName = getCtmProject().getName();
			
			String desc = getDescription();
			
			info.append("\n\nDescription:  " + (desc.trim().length() > 0 ? desc : "None"));
			
			info.append("\n\nProject:  " +  getCtmProject().getPresentationName());
			
			String [] testIds = cntrlr.projectGetComponentMappingTests(projectName, getName());
			
			info.append("\n\nDependent Tests:  ");
			
			if (testIds.length > 0)
				for (int i=0; i<testIds.length; i++)
					info.append(cntrlr.projectGetTestName(projectName, testIds[i]) + (i<testIds.length-1?", ":""));
			else
				info.append("None");
			
			info.append("\n\nProject Database:  " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getCtmProject().getControllerWorkspaceRelativePath() + "\\.prj");
			
			info.append("\nComponent Id:  " + getName());
			
			info.append("\n\nDefinition:  A Component encapsulates a replayable, repeatable, multi-user, usecase. It is essentially a single api sequence, combined with the variable input-data sets and output-data processing rules necessary to manifest a population of realistic, simulated, users, at runtime.");
		}
		catch (ScapaJapiException e)
		{
			
		}
			
		return info.toString();
	}
	
	public void save() throws ScapaJapiException, DocumentHelperException, TEMInvalidTestException
	{
		boolean gotName = false;
		try
		{
			getLatestName(getScapaJapiController());
			gotName = true;
			
			saveTestComponent();
		}
		catch (ScapaJapiException e)
		{
			if (!gotName && e.getType() == ScapaJapiException.ERRTYPE_USEAGE && testComponent != null)
			{
				// Seems like the Component doesn't exist on the Controller. Another user may have deleted it. We'll recreate it.
				
				IUITreeElement parent = getParent();
				String folderId = parent != null && parent instanceof CtmProjectTasksFolder ? ((CtmProjectTasksFolder)parent).getName() : "";
				
				name = getScapaJapiController().projectFolderCreateComponent(getCtmProject().getName(), folderId, getPresentationName(), new DocumentHelper().convertDocumentToStringNoDTD(testComponent.getDomElement().getOwnerDocument()), getHint());
				clearDirty();
			}
			else
				throw e;
		}
	}
	
	public CtmProjectUserFolder getUserFolderRoot()
	{
		return ((CtmProjectUserFolder)getParent()).getUserFolderRoot();
	}
	
	public String getFullTypePath()
	{
		Object parent = getParent();
		
		if (parent != null && parent instanceof CtmProjectTasksFolder)
			return ((CtmProjectTasksFolder)parent).getFullTypePath();
	
		return "";
	}
	
	public ArrayList<String> getTaskFolderNames()
	{
		ArrayList<String> folderNames = new ArrayList<String>();

		Object parent = getParent();
		
		if (parent != null && parent instanceof CtmProjectUserFolder)
			((CtmProjectUserFolder)parent).getUserFolderNames(folderNames);

		return folderNames;
	}

	public ArrayList<String> getTaskFolderDescriptions()
	{
		ArrayList<String> folderDescriptions = new ArrayList<String>();

		Object parent = getParent();
		
		if (parent != null && parent instanceof CtmProjectUserFolder)
			((CtmProjectUserFolder)parent).getUserFolderDescriptions(folderDescriptions);

		return folderDescriptions;
	}
}
