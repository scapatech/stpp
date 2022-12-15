package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;

public class CtmProjectTestsFolder extends CtmProjectUserFolder
{
	static String DEFINITION = "A user-configurable container for a meaningful grouping of Tests.";
	
	public CtmProjectTestsFolder(CtmProject parent, String path) 
	{
		super(parent, path);
	}
	
	public CtmProjectTestsFolder(CtmProjectTestsFolder parent, String path)
	{
		super(parent, path);
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_FOLDER_BLUE);
	}
	
	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("TESTS_FOLDER");
	}
	
	protected String getDefinition()
	{
		return DEFINITION;
	}

	public CtmTest getCtmTest(String id)
	{
		CtmTest result = null;
		Object child = null;

		for (int i=0; i<children.size() && result == null; i++)
		{
			child = children.get(i);
			
			if (child instanceof CtmTest && ((CtmTest)child).getName().equals(id))
				result = (CtmTest)child;
		}
		
		return result;
	}

	public String getUniqueTestName(String name)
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
				if ((child = (CtmElement)children.get(i)) instanceof CtmTest)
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
		return new CtmProjectTestsFolder(this, folderId);
	}
	
	protected String [] getLatestFolders(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestsFolders(getCtmProject().getName(), getDatabaseId());
	}
	
	protected int getLatestFoldersCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestsFoldersCount(getCtmProject().getName(), getDatabaseId());
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestsFolderName(getCtmProject().getName(), getDatabaseId());
	}
	
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestsFolderDescription(getCtmProject().getName(), getDatabaseId());
	}
	
	protected CtmElement createObject(String objectId) throws ScapaJapiException
	{
		return new CtmTest(this, objectId);
	}

	protected String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectFolderGetTests(getCtmProject().getName(), getDatabaseId());
	}
	
	protected int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectFolderGetTestsCount(getCtmProject().getName(), getDatabaseId());
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		super.scan(cntrlr, changedNodes, fullScan, pollee, null, autoSelect);
	}
}
