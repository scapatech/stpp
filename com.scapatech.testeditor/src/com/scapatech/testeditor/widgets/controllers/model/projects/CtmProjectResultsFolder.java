package com.scapatech.testeditor.widgets.controllers.model.projects;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;

public class CtmProjectResultsFolder extends CtmProjectUserFolder
{
	public CtmProjectResultsFolder(CtmProject parent, String path) 
	{
		super(parent, path);
	}
	
	public CtmProjectResultsFolder(CtmProjectResultsFolder parent, String path)
	{
		super(parent, path);
	}
	
	public String getTypeLabel()
	{
		return TestEditorPlugin.getString("RESULTS_FOLDER");
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(containsRunningTests ? TestEditorImageManager.IMG_FOLDER_RUNNING : TestEditorImageManager.IMG_FOLDER);
	}
	
	protected String getDefinition()
	{
		return "A user-configurable container for a meaningful grouping of Results Databases.";
	}

	protected CtmProjectUserFolder createFolder(String folderId) throws ScapaJapiException
	{
		return new CtmProjectResultsFolder(this, folderId);
	}

	protected String[] getLatestFolders(ScapaJapiController cntrlr)	throws ScapaJapiException
	{
		return cntrlr.projectGetResultsFolders(getCtmProject().getName(), getDatabaseId());
	}

	protected int getLatestFoldersCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsFoldersCount(getCtmProject().getName(), getDatabaseId());
	}

	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsFolderName(getCtmProject().getName(), getDatabaseId());
	}

	@Override
	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetResultsFolderDescription(getCtmProject().getName(), getDatabaseId());
	}

	protected CtmElement createObject(String objectId) throws ScapaJapiException
	{
		return new CtmResultsDb(this, objectId);
	}

	protected String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectFolderGetResultsDbs(getCtmProject().getName(), getDatabaseId());
	}
	
	protected int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectFolderGetResultsDbsCount(getCtmProject().getName(), getDatabaseId());
	}
}
