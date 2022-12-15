package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Set;

import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.ICtmProjectProvider;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;

public abstract class CtmProjectUserFolder extends CtmElement implements ICtmProjectProvider
{
	boolean containsRunningTests = false;
	
	public CtmProjectUserFolder(CtmProject parent, String path) 
	{
		super(parent, path);
	}
	
	public CtmProjectUserFolder(CtmProjectUserFolder parent, String path)
	{
		super(parent, path);
		
		refreshPresentationName();
	}
	
	public void refreshPresentationName()
	{
		try
		{
			presentationName = getLatestName(getScapaJapiController());
		}
		catch (ScapaJapiException e)
		{
			e.printStackTrace();
		}
	}
	
	protected abstract String getDefinition();
	
	public String getTreeLabel()
	{
		return (getCtmControllers().getShowIds() ? (getName() + " - ") : "") +  super.getTreeLabel();
	}
	
	public String getDescription()
	{
		try
		{
			return getLatestDescription(getScapaJapiController());
		}
		catch (ScapaJapiException e)
		{
			return super.getDescription();
		}
	}
	
	public String getTypeLabel()
	{
		return "Folder";
	}
	
	public String getPresentationName()
	{
		return presentationName;//TestEditorPlugin.getString(getName().toUpperCase() + "_NAME");
	}
	
	public Image getImage()
	{
		return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer();
		
		info.append("Name:  " +  getPresentationName());
		
		String desc = getDescription();
		
		info.append("\n\nDescription:  " + (desc.trim().length() > 0 ? desc : "None"));
		
		info.append("\n\nProject:  " +  getCtmProject().getPresentationName());
		
		info.append("\nFolder Id:  " + getName());
		
		info.append("\n\nDefinition:  " + getDefinition());
		
		return info.toString();
	}

	public boolean isDirty()
	{
		boolean dirty = false;
		
		for (int i=0; i<children.size() && !dirty; i++)
			dirty = children.get(i) instanceof IDirtiable && ((IDirtiable)children.get(i)).isDirty();
			
		return dirty;
	}
	
	public boolean hasNonFolderDescendants()
	{
		boolean nonFolderChildFound = false;
		CtmElement child;
		
		for (int i=0; i<children.size() && !nonFolderChildFound; i++)
		{
			child = (CtmElement)children.get(i);
			
			if (child instanceof CtmProjectUserFolder)
				nonFolderChildFound = ((CtmProjectUserFolder)child).hasNonFolderDescendants();
			else
				nonFolderChildFound = true;
		}
		
		return nonFolderChildFound;
	}
	
	public CtmProjectUserFolder getFolderByNamePath(ArrayList<String> folderPath)
	{
		CtmProjectUserFolder result = null;
		
		if (folderPath == null || folderPath.size() == 0)
			result = this;
		else
		{
			CtmProjectUserFolder candidate = null;
			Object child = null;

			for (int i=0; i<children.size() && result == null; i++)
			{
				child = children.get(i);
				
				if (child instanceof CtmProjectUserFolder)
				{
					if ((candidate = (CtmProjectUserFolder)child).getPresentationName().equals(folderPath.get(0)))
					{
						folderPath.remove(0);
						
						result = candidate.getFolderByNamePath(folderPath);
						
						//if (folderPath.size() == 0)
						//	result = folderPath.size() == 0 ? candidate : candidate.getFolderByNamePath(folderPath);
					}
				}
			}
		}
		
		return result;
	}
	
	protected int cacheChildrenCount() throws ScapaJapiException
	{
		return getLatestObjectsCount(getScapaJapiController()) + getLatestFoldersCount(getScapaJapiController());
	}

	protected void cacheChildren() throws ScapaJapiException
	{
		// Any local Components that are 'dirty' take precedence (in our local model) over the latest versions on the Controller, even if they've been deleted on the Controller.
		
		Hashtable<String, CtmElement> dirtyChildren = new Hashtable<String, CtmElement>();
		Set<String> dirtyIds;
		CtmElement component;
		
		// Cache the dirty Components
		for (int i=0; i<children.size(); i++)
			if (children.get(i) instanceof IDirtiable && ((IDirtiable)(component = (CtmElement)children.get(i))).isDirty())
				dirtyChildren.put(component.getName(), component);
		dirtyIds = dirtyChildren.keySet();

		// Clear the local model
		children.clear();
		
		// Create the new local model...
		
		String [] objects = getLatestObjects(getScapaJapiController());
		String objectId;
		for (int i=0; i<objects.length; i++)
		{
			objectId = objects[i];
			
			if (dirtyIds.contains(objectId))
			{
				children.add(dirtyChildren.get(objectId));	// Either re-insert the existing, 'dirty' components...
				dirtyIds.remove(objectId);
			}
			else
			{	
				//children.add(new CtmProjectTask(this, objectId));	// ...or create fresh ones from the latest Controller versions
				children.add(createObject(objectId));
			}
		}
		
		String [] folders = getLatestFolders(getScapaJapiController());
		String folderId;
		for (int i=0; i<folders.length; i++)
		{
			folderId = folders[i];
			
			if (dirtyIds.contains(folderId))
			{
				children.add(dirtyChildren.get(folderId));	// Either re-insert the existing, 'dirty' folders...
				dirtyIds.remove(folderId);
			}
			else
			{
				//children.add(new CtmProjectUserFolder(this, folderId));	// ...or create fresh ones from the latest Controller versions
				children.add(createFolder(folderId));
			}
		}

		// Finally, re-insert any that may have been deleted on the Controller.
		String[] remotelyDeleted = dirtyIds.toArray(new String[dirtyIds.size()]);
		for (int i=0; i<remotelyDeleted.length; i++)
			children.add(dirtyChildren.get(remotelyDeleted[i]));

		markChildrenCached(true);
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		if (!(isDirty()))
		{
			boolean changed = false;
			boolean childrenChanged = false;
			
			String latestName = getLatestName(cntrlr);

			if ((changed = !getPresentationName().equals(latestName)))
				presentationName = latestName;
			
			if (runningTests != null)
				runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_PROJECT_FOLDER, getName());
			
			if (!changed)
				changed = runningTests != null ? !containsRunningTests : containsRunningTests;
			
			containsRunningTests = runningTests != null;
			
			int objectsCount = getLatestObjectsCount(cntrlr);
			int foldersCount = getLatestFoldersCount(cntrlr);
			int childrenCount = objectsCount + foldersCount;
			
			if (!(childrenChanged = childrenCount != childrenCountCache) && shouldScanChildren(pollee))
			{
				if (!(childrenChanged = childrenCount != children.size()))
				{
					String [] objects = getLatestObjects(cntrlr);
					String [] folders = getLatestFolders(cntrlr);
					
					for (int i=0; i<children.size() && !childrenChanged; i++)
					{
						IUITreeElement child = children.get(i); 
		
						if (i < objectsCount)
						{
							if (!(childrenChanged = child instanceof CtmProjectUserFolder))
								childrenChanged = !((CtmElement)child).getName().equals(objects[i]);
						}
						else
						{
							if (!(childrenChanged = !(child instanceof CtmProjectUserFolder)))
								childrenChanged = !((CtmElement)child).getName().equals(folders[i-objectsCount]);
						}
					}
				}
			}
			
			handleScanChange(cntrlr, changed, childrenChanged, changedNodes, fullScan, pollee, runningTests, autoSelect);
		}
	}
	
	public CtmProject getCtmProject()
	{
		return getParent() instanceof CtmProject ? (CtmProject)getParent() : ((CtmProjectUserFolder)getParent()).getCtmProject();
	}
	
	public String getDatabaseId()
	{
		return getName();
	}
	
	protected abstract String [] getLatestFolders(ScapaJapiController cntrlr) throws ScapaJapiException;
	
	protected abstract int getLatestFoldersCount(ScapaJapiController cntrlr) throws ScapaJapiException;
	
	protected abstract String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException;
	
	protected abstract String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException;
	
	protected abstract String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException;
	
	protected abstract int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException;
	
	protected abstract CtmElement createObject(String objectId) throws ScapaJapiException;
	
	protected abstract CtmProjectUserFolder createFolder(String folderId) throws ScapaJapiException;
	
	protected String getFullTypePath()
	{
		return ((CtmProjectUserFolder)getParent()).getFullTypePath(getName());
	}

	protected String getFullTypePath(String leaf)
	{
		if (getParent() instanceof CtmProjectUserFolder)
			return ((CtmProjectUserFolder)getParent()).getFullTypePath(getName() + "." + leaf);
		else
			return leaf;
	}
	
	public void getUserFolderIds(ArrayList<String> folderIds)
	{
		if (getParent() instanceof CtmProjectUserFolder)
		{
			((CtmProjectUserFolder)getParent()).getUserFolderIds(folderIds);
			folderIds.add(getDatabaseId());
		}
	}

	public void getUserFolderNames(ArrayList<String> folderNames)
	{
		if (getParent() instanceof CtmProjectUserFolder)
		{
			((CtmProjectUserFolder)getParent()).getUserFolderNames(folderNames);
			folderNames.add(getPresentationName());
		}
	}

	public void getUserFolderDescriptions(ArrayList<String> folderDescriptions)
	{
		if (getParent() instanceof CtmProjectUserFolder)
		{
			((CtmProjectUserFolder)getParent()).getUserFolderDescriptions(folderDescriptions);
			folderDescriptions.add(getDescription());
		}
	}
	
	public CtmProjectUserFolder getUserFolderRoot()
	{
		IUITreeElement myParent = getParent();
		return myParent == null || !(myParent instanceof CtmProjectUserFolder) ? this : ((CtmProjectUserFolder)myParent).getUserFolderRoot();
	}

}
