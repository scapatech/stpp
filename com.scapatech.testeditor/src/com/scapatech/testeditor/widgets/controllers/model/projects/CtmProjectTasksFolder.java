package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;

public class CtmProjectTasksFolder extends CtmProjectUserFolder
{
	static String DEFINITION = "A user-configurable container for a meaningful grouping of Components.";
	
	public CtmProjectTasksFolder(CtmProject parent, String path) 
	{
		super(parent, path);
	}
	
	public CtmProjectTasksFolder(CtmProjectTasksFolder parent, String path)
	{
		super(parent, path);
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_FOLDER_GREY);
	}
	
	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("TASKS_FOLDER");
	}
	
	protected String getDefinition()
	{
		return "A user-configurable container for a meaningful grouping of Components.";
	}

	public CtmProjectTask getCtmProjectTask(String id)
	{
		CtmProjectTask result = null;
		Object child = null;

		for (int i=0; i<children.size() && result == null; i++)
		{
			child = children.get(i);
			
			if (child instanceof CtmProjectTask && ((CtmProjectTask)child).getName().equals(id))
				result = (CtmProjectTask)child;
		}
		
		return result;
	}

	public String getUniqueTaskName(String name)
	{
		String uniqueName = name;
		boolean nameIsUnique = false;
		CtmElement child;
		int index = 1;
		while (!nameIsUnique)
		{
			nameIsUnique = true;
			
			for (int i=0; i<children.size() && nameIsUnique; i++)
			{
				if ((child = (CtmElement)children.get(i)) instanceof CtmProjectTask)
				{
					if (child.getPresentationName().equals(uniqueName))
					{
						nameIsUnique = false;
						
						uniqueName = name + " (" + index++ + ")";
					}
				}
			}
			
		}
		
		return uniqueName;
	}
	
	protected CtmProjectUserFolder createFolder(String folderId) throws ScapaJapiException
	{
		return new CtmProjectTasksFolder(this, folderId);
	}
	
	protected String [] getLatestFolders(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentsFolders(getCtmProject().getName(), getDatabaseId());
	}
	
	protected int getLatestFoldersCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentsFoldersCount(getCtmProject().getName(), getDatabaseId());
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentsFolderName(getCtmProject().getName(), getDatabaseId());
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentsFolderDescription(getCtmProject().getName(), getDatabaseId());
	}
	
	protected CtmElement createObject(String objectId) throws ScapaJapiException
	{
		return new CtmProjectTask(this, objectId);
	}

	protected String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectFolderGetComponents(getCtmProject().getName(), getDatabaseId());
	}
	
	protected int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectFolderGetComponentsCount(getCtmProject().getName(), getDatabaseId());
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		super.scan(cntrlr, changedNodes, fullScan, pollee, null, autoSelect);
	}
}
