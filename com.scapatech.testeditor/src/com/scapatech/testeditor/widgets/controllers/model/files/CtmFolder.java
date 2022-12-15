package com.scapatech.testeditor.widgets.controllers.model.files;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmFolder extends CtmElement
{
	boolean containsRunningTests = false;
	
	public CtmFolder(CtmFolder parent, String name)
	{
		super(parent, name);
	}
	
	public CtmFolder(CtmController parent, String name)
	{
		super(parent, name);
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(containsRunningTests ? TestEditorImageManager.IMG_FOLDER_RUNNING : TestEditorImageManager.IMG_FOLDER);	
	}
	
	public String getTypeLabel()
	{
		return "Folder";
	}
	
	public CtmFolder getFolder(String name)
	{
		CtmFolder folder = null;
		for (int i=0; i<children.size() && folder == null; i++)
		try
		{
			folder = ((CtmFolder)children.get(i)).getName().equals(name) ? (CtmFolder)children.get(i) : folder; 
		}
		catch (ClassCastException t)
		{
			break;
		}
		
		return folder;
	}
	
	public CtmFile getFile(String name)
	{
		CtmFile file = null;
		
		for (int i=0; i<children.size() && file == null; i++)
		try
		{
			file = ((CtmFile)children.get(i)).getName().equals(name) ? (CtmFile)children.get(i) : file; 
		}
		catch (ClassCastException ignore){}
		
		return file;
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		ArrayList <IUITreeElement> newChildren = new ArrayList<IUITreeElement>();

		String [] folders = getLatestFolders(getScapaJapiController());
		for (int i=0; i<folders.length; i++)
		{
			CtmFolder f = getFolder(folders[i]);
			
			if (f == null)
				f = getCTMRootFolder().createCtmFolder(this, folders[i]);
			
			newChildren.add(f);
		}
		
		String [] files = getLatestFiles(getScapaJapiController());
		for (int i=0; i<files.length; i++)
		{
			CtmFile f = getFile(files[i]);
			
			if (f == null)
				f = getCTMRootFolder().createCtmFile(this, files[i]);
			
			newChildren.add(f);
		}
		
		children = newChildren;
		
		markChildrenCached(true);
	}
	
	private final String [] getLatestFolders(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		String foldersList = null;
		
		if (getCtmControllers().getShowEmptyFolders())
			foldersList = cntrlr.getFolders(getControllerWorkspaceRelativePath());
		else
			foldersList = getCTMRootFolder().getScapaJapiControllerFoldersList(cntrlr, getSpecialFolderRelativePath());
		
		return (foldersList != null && foldersList.length() > 0) ? foldersList.split(",") : new String[0];
	}
		
	private final String [] getLatestFiles(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		String filesList = getCTMRootFolder().getScapaJapiControllerFilesList(cntrlr, getSpecialFolderRelativePath());
		return (filesList != null && filesList.length() > 0) ? filesList.split(",") : new String[0];
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		boolean changed = false;
		boolean childrenChanged = false;
		
		if (runningTests != null)
			runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_FOLDER, getName());
		
		changed = runningTests != null ? !containsRunningTests : containsRunningTests;
		
		containsRunningTests = runningTests != null;
		
		String [] folders = getLatestFolders(cntrlr);
		String [] files = getLatestFiles(cntrlr);
		
		if (!(childrenChanged = folders.length + files.length != children.size()) && shouldScanChildren(pollee))
		{
			for (int i=0; i<children.size() && !childrenChanged; i++)
			{
				IUITreeElement child = children.get(i); 

				if (i<folders.length)
				{
					if (!(childrenChanged = !(child instanceof CtmFolder)))
						childrenChanged = !((CtmElement)child).getName().equals(folders[i]);
				}
				else
				{
					if (!(childrenChanged = !(child instanceof CtmFile)))
						childrenChanged = !((CtmElement)child).getName().equals(files[i - folders.length]);
				}
			}
		}
		
		handleScanChange(cntrlr, changed, childrenChanged, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}
	
	public boolean hasNonFolderDescendants()
	{
		boolean nonFolderChildFound = false;
		CtmElement child;
		
		for (int i=children.size()-1; i>=0 && !nonFolderChildFound; i--)
		{
			child = (CtmElement)children.get(i);
			
			if (child instanceof CtmProjectUserFolder)
				nonFolderChildFound = ((CtmProjectUserFolder)child).hasNonFolderDescendants();
			else if (child instanceof CtmFolder)
				nonFolderChildFound = ((CtmFolder)child).hasNonFolderDescendants();
			else
				nonFolderChildFound = true;
		}
		
		return nonFolderChildFound;
	}
}
