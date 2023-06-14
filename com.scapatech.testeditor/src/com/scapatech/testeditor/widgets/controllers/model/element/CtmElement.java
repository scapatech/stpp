package com.scapatech.testeditor.widgets.controllers.model.element;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.TreePath;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.iui.element.UITreeElementIPropertySource;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.treeble.IPersist;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.logger.LogStack;

public abstract class CtmElement extends UITreeElementIPropertySource implements IPersist
{
	protected String name;
	protected String presentationName;

	protected transient int childrenCountCache = -1;
	private transient boolean childrenCached = false;
	private transient boolean scanned = false;
	private transient boolean ancestorOfVisibleRoot = false;

	ScapaDialogSettings settings;
	
	boolean modified;

	public CtmElement(IUITreeElement parent, String name)
	{
		super(parent);
		this.name = name;
		this.presentationName = name;
	}
	
	void privateChildrenCache()
	{
		if (!childrenCached)
			try
			{
				cacheChildren();
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
	}
	
	void privateChildrenCountCache()
	{
		if (childrenCountCache < 0)
			try
			{
				childrenCountCache = cacheChildrenCount();
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
	}

	public boolean hasChildren()
	{
		privateChildrenCountCache();
		return childrenCountCache > 0;
	}

	public IUITreeElement[] getChildren()
	{
		privateChildrenCache();
		return super.getChildren();
	}
	
	public CtmElement getChildElement(int index)
	{
		privateChildrenCache();		
		return children.size() > index ? (CtmElement)children.get(index) : null;
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new NullDialogSettings()) : settings;
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
	}

	public void getDialogSettings(IDialogSettings settings) 
	{
	}

	public String getUniqueSettingsId()
	{
		return Utilities.fileSafeName(getCtmController().getID()) + "\\" + getControllerWorkspaceRelativePath();
	}
	
	private String getUniqueSettingsFileLocation()
	{
		return Platform.getStateLocation(ScapaUIPlugin.getDefault().getBundle()).append(getUniqueSettingsId()).toOSString();
	}
	
	public void renameSettingsLocation(String newName) throws ScapaJapiException
	{
		File settingsFolder = new File(getUniqueSettingsFileLocation());
		
		if (settingsFolder.exists())
		{
			File newPath = new File((settingsFolder.getParent() != null ? settingsFolder.getParent() + "\\" : "") + newName);
			
	    	if (!newPath.equals(settingsFolder))
	    	{
	    		if (!newPath.exists())
	    		{
	    			if (!settingsFolder.renameTo(newPath))
	    				throw new ScapaJapiException(SCProtocol.ENVIRONMENT_ERR, "Rename TestSuite failed - Folder rename failed");
	    		}
	    		else
	    			throw new ScapaJapiException(SCProtocol.USEAGE_ERR, "Rename TestSuite failed - Folder '" + newPath.getPath() + "' already exists");
	    	}
		}
	}
	
	public void deleteSettingsLocation()
	{
		Utilities.deleteFile(new File(getUniqueSettingsFileLocation()));
	}
	
	public String getPersistentId()
	{
		return getUniqueSettingsId();
	}
	
	protected IUIProperty getIUIProperty(Object id) 
	{
		return null;
	}
	
	public ScapaJapiController getScapaJapiController() throws ScapaJapiException
	{
		CtmControllerSpecialFolder specialFolder = getCTMRootFolder();
		return specialFolder != null ? specialFolder.getScapaJapiController() : null;
	}

	public CtmControllerSpecialFolder getCTMRootFolder()
	{
		IUITreeElement parent = getParent();
		return parent != null && parent instanceof CtmElement ? ((CtmElement)getParent()).getCTMRootFolder() : null;
	}
	
	public CtmController getCtmController()
	{
		IUITreeElement parent = getParent();
		return parent != null && parent instanceof CtmElement ? ((CtmElement)getParent()).getCtmController() : null;
	}
	
	public CtmControllers getCtmControllers()
	{
		IUITreeElement parent = getParent();
		return parent != null && parent instanceof CtmElement ? ((CtmElement)getParent()).getCtmControllers() : null;
	}
	
	public ScapaJapi scapaapi()
	{
		CtmControllers controllers = getCtmControllers();
		return controllers != null ? getCtmControllers().scapaapi() : null;
	}
	
	public String getSpecialFolderRelativePath()
	{
		return getSpecialFolderRelativePath("");
	}
	
	protected String getSpecialFolderRelativePath(String path)
	{
		return (getParent() == null ? "" : ((CtmElement)getParent()).getSpecialFolderRelativePath(getName()) + ((path == null||path.length() == 0)?"":("\\" + path)));
	}
	
	public String getControllerWorkspaceRelativePath()
	{
		return getCTMRootFolder().getName() + "\\" + getSpecialFolderRelativePath();
	}
	
	public String getTreeLabelPath()
	{
		return getTreeLabelPath("");
	}
	
	protected String getTreeLabelPath(String path)
	{
		return (getParent() == null ? "" : ((CtmElement)getParent()).getTreeLabelPath(getTreeLabel()) + ((path == null||path.length() == 0)?"":("\\" + (this instanceof CtmController ? "\\":"") + path)));
	}

	public TreePath getTreePath()
	{
		ArrayList<Object> treePath = new ArrayList<Object>();
		getTreePath(treePath);
		return new TreePath(treePath.toArray(new Object[treePath.size()]));
	}
	
	protected void getTreePath(ArrayList<Object> treePath)
	{
		IUITreeElement parent = getParent();
		if (parent != null && parent instanceof CtmElement)
			((CtmElement)parent).getTreePath(treePath);
		
		treePath.add(this);
	}

	public String getFileNameSafePath()
	{
		return getFileNameSafePath("");
	}
	
	protected String getFileNameSafePath(String path)
	{
		return (getParent() == null ? "" : ((CtmElement)getParent()).getFileNameSafePath(Utilities.fileSafeName(name)) + ((path == null||path.length() == 0)?"":("_" + path)));
	}

	public String getName()
	{
		return name;
	}
	
	public String getPresentationName()
	{
		return presentationName;
	}
	
	public String getDescription()
	{
		return "";
	}
	
	public String getInformation()
	{
		return "Name:  " +  getPresentationName();
	}
	
	public String getTreeLabel()
	{
		return getPresentationName();
	}
	
	public int getChildIndex(CtmElement child)
	{
		return children.indexOf(child);
	}
	
	public String getTypeLabel()
	{
		return getClass().getSimpleName();
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		markChildrenCached(true);
	}
	
	public void markChildrenCached(boolean cached)
	{
		childrenCached = cached;
		if (!cached)
			childrenCountCache = -1;
	}
	
	public void clearChildren()
	{
		children.clear();
		markChildrenCached(false);
	}
	
	protected int cacheChildrenCount() throws ScapaJapiException
	{
		privateChildrenCache();
		return children.size();
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		handleScanChange(cntrlr, false, false, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}

	protected boolean shouldScanChildren(CtmIPollee pollee)
	{
		boolean shouldScan = !scanned || pollee == null || pollee.isPolleeExpanded(this) || pollee.isPolleeHidden(this);
		scanned = true;
		return shouldScan;
	}
	
	protected void handleScanChange(ScapaJapiController cntrlr, boolean changed, boolean childrenChanged, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		if ((changed || childrenChanged) && changedNodes != null && !changedNodes.contains(this))
			changedNodes.add(this);
		
		if (childrenChanged)
			markChildrenCached(false);

		if (fullScan && !childrenChanged && shouldScanChildren(pollee))
			for (int i=0; i<children.size(); i++)
				((CtmElement)children.get(i)).scan(cntrlr, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}
	
	public boolean isVisibleInMinimalTree()
	{
		return !ancestorOfVisibleRoot;
	}
	
	public void getDirtyElements(ArrayList<CtmElement> dirtyElements, boolean firstOnly)
	{
		boolean stop = false;
		
		if (this instanceof IDirtiable && ((IDirtiable)this).isDirty())
		{
			dirtyElements.add(this);
			stop = firstOnly;
		}

		for (int i=0; i<children.size() && !stop; i++)
		{
			((CtmElement)children.get(i)).getDirtyElements(dirtyElements, firstOnly);
			
			if (firstOnly && dirtyElements.size() > 0)
				stop = true;
		}
	}
	
	public void getHiddenElements(ArrayList<CtmElement> hiddenElements)
	{
		if (!isVisibleInMinimalTree())
			hiddenElements.add(this);
		
		for (int i=0; i<children.size(); i++)
			((CtmElement)children.get(i)).getHiddenElements(hiddenElements);
	}
	
	public void setAsAncestorOfVisibleRoot()
	{
		ancestorOfVisibleRoot = true;
		
		if (getParent() != null)
			((CtmElement)getParent()).setAsAncestorOfVisibleRoot();
	}
	
	public void clearVisibleRoot()
	{
		ancestorOfVisibleRoot = false;
		
		for (int i=0; i<children.size(); i++)
			((CtmElement)children.get(i)).clearVisibleRoot();
	}
	
	public boolean selectionContainsAncestor(ArrayList<CtmElement> selection)
	{
		boolean containsAncestor = false;
		CtmElement parent = (CtmElement)getParent();
		
		if (parent != null)
			if (!(containsAncestor = selection.contains(parent)))
				containsAncestor = parent.selectionContainsAncestor(selection);
				
		return containsAncestor;
	}
	
	public boolean isDescendantOf(CtmElement element)
	{
		if (this == element)
			return true;
		else
		{
			CtmElement parent = (CtmElement)getParent();
			if (parent != null)
				return parent.isDescendantOf(element);
			else
				return false;
		}
	}

	public CtmElement getModelElementFromTreeAdapterPath(String path)
	{
		CtmElement result = null;
		
		String [] bits = TreeAdapter.splitPath(path);
		
		if (bits[1].length() == 0)
			result = getModelElementFromTreeAdapterID(bits[0]);
		else
		{
			CtmElement child = getModelElementFromTreeAdapterID(bits[0]);
			
			if (child != null)
				return child.getModelElementFromTreeAdapterPath(bits[1]);
		}
		
		return result;
	}
	
	protected CtmElement getModelElementFromTreeAdapterID(String id)
	{
		if (children.size() > 0)
		{
			String nodeText = TreeAdapter.getNodeId(id);
			int nodeIndex = TreeAdapter.getNodeIndex(id);
			
			CtmElement lastCandidate = null;
			
			for (int i=0; i<children.size(); i++)
				//if (((CtmElement)children.get(i)).getTreeLabel().equals(nodeText))
				if (((CtmElement)children.get(i)).getName().equals(nodeText))
				{
					lastCandidate = (CtmElement)children.get(i);
					
					if (nodeIndex == 0)
						return lastCandidate;
					else
						nodeIndex--;
				}
			
			return lastCandidate;
		}
		
		return null;
	}
	
	public CtmElement getDynamicActionsElement()
	{
		return null;
	}
	
	public void createDynamicActions(LogStack logStack, ControlView controlView, ControllersTree controllersTree, IActionPlatform platform)
	{
		// Do nothing
	}
	
	public void markModified()
	{
		modified = true;
	}
	
	public boolean isModified()
	{
		if (modified)
		{
			modified = false;
			return true;
		}
		return false;
	}
}
