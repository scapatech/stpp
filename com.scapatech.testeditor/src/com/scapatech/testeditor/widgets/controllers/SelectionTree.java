package com.scapatech.testeditor.widgets.controllers;

import java.util.ArrayList;

import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.controller.projects.SCProjectsHelper;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

/*
 * A general project-contents selection tree.
 * Supports different types of object and their folder, e.g. tasks and task-folders, or results and results-folders (depending on the specified type).
 * Allows you to select either a folder or an object within a folder (depending on the specified mode).
 */

public class SelectionTree extends UIElementTreeble
{
	public static final short TYPE_TASKS = 0;
	public static final short TYPE_RESULTS = 1;
	public static final short TYPE_TESTS = 2;
	
	public static final short MODE_FOLDER_ONLY 			= 0;
	public static final short MODE_OBJECT_ONLY 			= 1;
	public static final short MODE_FOLDER_AND_OBJECT 	= 2;
	
	short type = TYPE_TASKS;
	short mode = MODE_FOLDER_ONLY;
	
	CtmProject project;
	CtmProjectUserFolder root;
	
	TreebleColumn [] myColumns = new TreebleColumn[1];
	
	String uniqueSettingsId = null;
	
	public SelectionTree(Composite parent, CtmProject project, short type, short mode) 
	{
		super(parent, SWT.SINGLE, false, true, true);
		
		this.project = project;
		this.type = type;
		this.mode = mode;
		
		myColumns[0] = new TreebleColumn("Project Folders", TreebleColumn.EXPAND_NONE, false);
		getTreeViewer().getTree().setHeaderVisible(false);
		getTreeViewer().getTree().setLinesVisible(false);
		
		refreshModel();
	}
	
	private void refreshModel()
	{
		root = type == TYPE_RESULTS ? new MyResultsFolder(project) : (type == TYPE_TASKS ? new MyTasksFolder(project) : new MyTestsFolder(project));
		
		uniqueSettingsId = getUniqueSettingsContext(project, type) + "\\" + settingsDesc(type) +  ((mode == MODE_FOLDER_ONLY) ? "Folders":"") + SelectionTree.class.getSimpleName();
		
		setUIElement(root, uniqueSettingsId);
	}
	
	public ScapaDialogSettings getSettings()
	{
		if (uniqueSettingsId != null)
			return settings = new ScapaDialogSettings(this, uniqueSettingsId);
		else
			return super.getSettings();
	}
	
	public static String settingsDesc(short type)
	{
		return type == TYPE_TASKS ? "Components" : (type == TYPE_RESULTS ? "Results" : (type == TYPE_TESTS ? "Tests" : ""));
	}
	
	public static String getUniqueSettingsContext(CtmProject project, short type)
	{
		return project.getUniqueSettingsId() + "\\" + (type == SelectionTree.TYPE_RESULTS ? SCProjectsHelper.RESULTSDB_TLA : (type == SelectionTree.TYPE_TESTS ? SCProjectsHelper.TEST_TLA : SCProjectsHelper.COMPONENT_TLA));
	}
	
	public TreebleColumn [] getColumns()
	{
		if (myColumns[0] == null)
			return super.getColumns();
		else
			return myColumns;
	}

	public Object[] getElements(Object inputObject) 
	{
		return new Object[]{root};
	}

	public String getStringValue(Object object, int column)
	{
		if (object instanceof CtmElement)
			return ((CtmElement)object).getTreeLabel();
		else
			return super.getStringValue(object, column);
	}
	
	public Image getColumnImage(Object object, int column)
	{
		if (object instanceof CtmElement)
			return ((CtmElement)object).getImage();
		else
			return super.getColumnImage(object, column);
	}
	
	public boolean validSelection()
	{
		boolean valid = false;
		
		Object selected = getSelectedObject();
		
		if (selected != null)
		{
			if (selected instanceof CtmProjectUserFolder)
				valid = mode != MODE_OBJECT_ONLY;
			else
				valid = mode != MODE_FOLDER_ONLY; 
		}
		return valid;
	}
	
	public CtmProjectUserFolder getSelectedFolder()
	{
		Object selected = getSelectedObject();
		return (CtmProjectUserFolder)(selected == null || selected instanceof CtmProjectUserFolder ? selected : ((IUITreeElement)selected).getParent());
	}
	
	public String getSelectedFolderTreeItemPath()
	{
		CtmProjectUserFolder selectedFolder = getSelectedFolder();
		return selectedFolder != null ? getTreeItemPath(getTreeItem(selectedFolder)) : null;
	}
	
	public String getSelectedTreeItemPath()
	{
		Object selected = getSelectedObject();
		return selected == null ? null : getTreeItemPath(getTreeItem(selected));
	}
	
	public String getSelectedObjectId()
	{
		Object selected = getSelectedObject();
		return selected == null ? null : getItemBaseId(getTreeItem(selected));
	}
	
	protected String getItemBaseId(TreeItem item)
	{
		return item.getData() == null ? super.getItemBaseId(item) : ((CtmElement)item.getData()).getName();
	}
	
	// Three classes are defined below; one for Tasks folders and one for Results folders and one for Tests folders.
	// Its their superclasses that really matter; CtmProjectTasksFolder, CtmProjectResultsFolder, or CtmProjectTestsFolder.
	// The main model element of the tree will be constructed from one of these two classes, depending on the mode specified in the tree's constructor
	
	class MyTestsFolder extends MyTestsTypeFolder
	{
		public MyTestsFolder(CtmProject parent)
		{
			super(parent, TestEditorPlugin.getString("TESTS"));
		}
		
		public String getDatabaseId()
		{
			return "";
		}
	}
	
	// Just like its superclass except that it doesn't show its child Tests, only child Folders
	class MyTestsTypeFolder extends CtmProjectTestsFolder
	{
		public MyTestsTypeFolder(CtmProject parent, String path)
		{
			super(parent, path);
		}
		
		public MyTestsTypeFolder(MyTestsTypeFolder parent, String path)
		{
			super(parent, path);
		}

		protected void cacheChildren() throws ScapaJapiException
		{
			if (mode != MODE_FOLDER_ONLY)
				super.cacheChildren();
			else
			{
				String [] folders = getLatestFolders(getScapaJapiController());
	
				for (int i=0; i<folders.length; i++)
					children.add(new MyTestsTypeFolder(this, folders[i]));	// ...or create fresh ones from the latest Controller versions
	
				markChildrenCached(true);
			}
		}

		protected String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException
		{
			return mode == MODE_FOLDER_ONLY ? new String[0] : super.getLatestObjects(cntrlr);
		}
		
		protected int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException
		{
			return mode == MODE_FOLDER_ONLY ? 0 : super.getLatestObjectsCount(cntrlr);
		}
	}

	class MyTasksFolder extends MyTasksTypeFolder
	{
		public MyTasksFolder(CtmProject parent)
		{
			super(parent, TestEditorPlugin.getString("TASKS"));
		}
		
		public String getDatabaseId()
		{
			return "";
		}
	}
	
	// Just like its superclass except that it doesn't show its child Tasks, only child Folders
	class MyTasksTypeFolder extends CtmProjectTasksFolder
	{
		public MyTasksTypeFolder(CtmProject parent, String path)
		{
			super(parent, path);
		}
		
		public MyTasksTypeFolder(MyTasksTypeFolder parent, String path)
		{
			super(parent, path);
		}

		protected void cacheChildren() throws ScapaJapiException
		{
			if (mode != MODE_FOLDER_ONLY)
				super.cacheChildren();
			else
			{
				String [] folders = getLatestFolders(getScapaJapiController());
	
				for (int i=0; i<folders.length; i++)
					children.add(new MyTasksTypeFolder(this, folders[i]));	// ...or create fresh ones from the latest Controller versions
	
				markChildrenCached(true);
			}
		}

		protected String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException
		{
			return mode == MODE_FOLDER_ONLY ? new String[0] : super.getLatestObjects(cntrlr);
		}
		
		protected int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException
		{
			return mode == MODE_FOLDER_ONLY ? 0 : super.getLatestObjectsCount(cntrlr);
		}
	}
	
	class MyResultsFolder extends MyResultsTypeFolder
	{
		public MyResultsFolder(CtmProject parent)
		{
			super(parent, TestEditorPlugin.getString("RESULTS"));
		}
		
		public String getDatabaseId()
		{
			return "";
		}
	}
	
	// Just like its superclass except that it doesn't show its child Tasks, only child Folders
	class MyResultsTypeFolder extends CtmProjectResultsFolder
	{
		public MyResultsTypeFolder(CtmProject parent, String path)
		{
			super(parent, path);
		}
		
		public MyResultsTypeFolder(MyResultsTypeFolder parent, String path)
		{
			super(parent, path);
		}

		protected void cacheChildren() throws ScapaJapiException
		{
			children.clear();
			
			if (mode != MODE_FOLDER_ONLY)
			{
				String [] results = getLatestObjects(getScapaJapiController());
				
				for (int i=0; i<results.length; i++)
					children.add(new MyResultsDb(this, results[i]));
			}

			String [] folders = getLatestFolders(getScapaJapiController());

			for (int i=0; i<folders.length; i++)
				children.add(new MyResultsTypeFolder(this, folders[i]));

			markChildrenCached(true);
		}

		protected String [] getLatestObjects(ScapaJapiController cntrlr) throws ScapaJapiException
		{
			return mode == MODE_FOLDER_ONLY ? new String[0] : super.getLatestObjects(cntrlr);
		}
		
		protected int getLatestObjectsCount(ScapaJapiController cntrlr) throws ScapaJapiException
		{
			return mode == MODE_FOLDER_ONLY ? 0 : super.getLatestObjectsCount(cntrlr);
		}
		
		public CtmElement createObject(String objectId) throws ScapaJapiException
		{
			return new MyResultsDb(this, objectId);
		}
	}
	
	// Just like its superclass except that it doesn't show any children (Snapshots or Runs).
	class MyResultsDb extends CtmResultsDb
	{
		public MyResultsDb(IUITreeElement parent, String name) throws ScapaJapiException
		{
			super(parent, name);
		}
		
		protected int cacheChildrenCount() throws ScapaJapiException
		{
			return 0;
		}
		
		protected void cacheChildren() throws ScapaJapiException
		{
			children.clear();
			markChildrenCached(true);
		}
	}
	
	/**
	 * Refreshes the tree and reveals and selects the specified node.
	 * @param folderIds - New selection container - a folder path as a list of folder ids (relative to the type-specific root folder).
	 * @param selectedId - The id of the element to select.
	 */
	public void expandAndSelect(ArrayList<String> folderIds, String selectedId)
	{
		StringBuffer buf = new StringBuffer(settingsDesc(type));
		removeFromExpanded(buf.toString(), false);
		
		if (folderIds != null)
			for (int i=0; i<folderIds.size(); i++)
			{
				buf.append(TreeAdapter.ITEM_LEVEL_SEPARATOR + folderIds.get(i));
				removeFromExpanded(buf.toString(), false);
			}

		if (selectedId != null)
		{
			buf.append(ITEM_LEVEL_SEPARATOR + selectedId);
			setSelectedNode(buf.toString(), false);
		}
		
		getSettings().save();
		
		refreshModel();
	}

	/*
	 * Currently un-used. The expandAndSelect method above, which uses settings/preferences, works better (preserves preferences for unaffected nodes)
	 */
	public void expandAndSelectTree(CtmElement parent, ArrayList<String> selectionPath) throws ScapaJapiException
	{
		if (parent != null)
		{
			TreeItem item = getTreeItem(parent);
	
			if (item != null)
			{
				if (!item.getExpanded())
				{
					item.setExpanded(true);
				}
				
				if (selectionPath != null && selectionPath.size() > 0)
				{
					parent.markChildrenCached(false);
					viewer.refresh(parent, true);

					TreeItem [] childItems = item.getItems();
					Object childElement = null;
					boolean matched = false;
					
					for (int i=0; i<childItems.length && !matched; i++)
					{
						childElement = childItems[i].getData();
						
						if (childElement != null)
						{
							if (childElement instanceof CtmProjectUserFolder)
								matched = ((CtmProjectUserFolder)childElement).getDatabaseId().equals(selectionPath.get(0));
							else
								matched = ((CtmElement)childElement).getName().equals(selectionPath.get(0));
							
							if (matched)
							{
								if (selectionPath.size() == 1)
									getTreeViewer().setSelection(new StructuredSelection(childElement), true);
								else if (childElement instanceof CtmProjectUserFolder)
								{
									selectionPath.remove(0);
									expandAndSelectTree((CtmElement)childElement, selectionPath);
								}
							}
						}
					}
				}
			}
		}
	}	
}
