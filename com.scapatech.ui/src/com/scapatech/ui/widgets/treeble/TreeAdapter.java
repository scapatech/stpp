/**********************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited and others
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets.treeble;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.ITreeContentProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.SWTException;
import org.eclipse.swt.events.TreeEvent;
import org.eclipse.swt.events.TreeListener;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Item;
import org.eclipse.swt.widgets.ScrollBar;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeColumn;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.element.UITreeElementAdapter;

public abstract class TreeAdapter extends Treeble implements ITreeContentProvider, TreeListener
{
	public static String ITEM_LEVEL_SEPARATOR = "_/_";
	public static String EXPANDED_NODES = "ExpandedNodes";
	
	boolean expandedIsDefault = false;
	protected boolean nodePathsAreUnique = false;
	public boolean useWildcardsInItemIds = false;
	
	public TreeAdapter(Composite parent)
	{
		this(parent, DEFAULT_SWT_STYLE, true, null, false, false);
	}

	public TreeAdapter(Composite parent, boolean openSettings, String uniqueSettingsId)
	{
		this(parent, DEFAULT_SWT_STYLE, openSettings, uniqueSettingsId, false, false);
	}

	public TreeAdapter(Composite parent, boolean openSettings)
	{
		this(parent, DEFAULT_SWT_STYLE, openSettings, null, false, false);
	}

	public TreeAdapter(Composite parent, int style)
	{
		this(parent, style, true, null, false, false);
	}

	public TreeAdapter(Composite parent, int style, boolean openSettings)
	{
		this(parent, style, openSettings, null, false, false);
	}
	
	public TreeAdapter(Composite parent, int style, boolean openSettings, boolean expandedIsDefault)
	{
		this(parent, style, openSettings, null, expandedIsDefault, false);
	}
	
	public TreeAdapter(Composite parent, int style, boolean openSettings, boolean expandedIsDefault, boolean nodePathsAreUnique)
	{
		this(parent, style, openSettings, null, expandedIsDefault, nodePathsAreUnique);
	}

	public TreeAdapter(Composite parent, int style, boolean openSettings, String uniqueSettingsId, boolean expandedIsDefault, boolean nodePathsAreUnique)
	{
		super(parent, openSettings, uniqueSettingsId);
		
		this.expandedIsDefault = expandedIsDefault;
		this.nodePathsAreUnique = nodePathsAreUnique;

		constructViewer(this, style);

		if (openSettings)
			configure();
		else
			addTreebleListeners();
	}

	protected void constructViewer(Composite parent, int style)
	{
		viewer = new MyTreeViewer(new Tree(parent, style));		
		
		getTreeViewer().getTree().setHeaderVisible(true); 
		getTreeViewer().getTree().setLinesVisible(true);
		
		viewer.setContentProvider(this);
		viewer.setLabelProvider(this);
		viewer.setCellModifier(this);
		
		viewer.getColumnViewerEditor().addEditorActivationListener(activationListener);
	}
	
	public void applySettings(boolean setSelection)
	{
		applyExpansionSettings(null);
		
		layoutTreeble();

		if (setSelection)
		{
			Object element = getModelElement(getTreeViewer().getTree().getItems(), getSelectedNode(getCurrentModelIdentifier()));
			if (element != null)
				getTreeViewer().setSelection(new StructuredSelection(element));
		}
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		try
		{
			IDialogSettings [] sections = dialogSettings.getSections();
			
			for (int i=0; i<sections.length; i++)
			{
				TreeModelSettings settings = getTreeModelSettings(sections[i].getName());
				
				settings.selectedNode = sections[i].get(SELECTED_ITEM);
				if (settings.selectedNode == null)
					settings.selectedNode = "";
				
				String [] expandedNodesStore = sections[i].getArray(EXPANDED_NODES);
				if (expandedNodesStore != null)
					for (int j=0; j<expandedNodesStore.length; j++)
						if (!settings.expandedNodes.contains(expandedNodesStore[j]))
							settings.expandedNodes.add(expandedNodesStore[j]);
			}
		}
		catch (Exception e){}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		Enumeration keys = getModelSettings().keys();
		
		while(keys.hasMoreElements())
		{
			String key = (String)keys.nextElement();
			
			IDialogSettings section = dialogSettings.addNewSection(key);
			
			TreeModelSettings settings = getTreeModelSettings(key);
			
			section.put(SELECTED_ITEM, settings.selectedNode);
			
			section.put(EXPANDED_NODES, settings.expandedNodes.toArray(new String[settings.expandedNodes.size()]));
		}
	}
	
	public TreeViewer getTreeViewer()
	{
		return (TreeViewer)viewer;
	}
	
	public boolean isExpandedByDefault()
	{
		return expandedIsDefault;
	}
	
	public void addColumns()
	{
		for (int i=0; i<getViewer().getColumnProperties().length; i++)
		{
			TreeColumn column = new TreeColumn(getTreeViewer().getTree(), SWT.LEFT);
			
			column.setText((String)getViewer().getColumnProperties()[i]);
			column.setImage(getColumnHeaderImage(i));
			String tooltip = getColumnToolTipText(i);
			if (tooltip != null)
				column.setToolTipText(tooltip);
		}
	}
	
	public void removeColumns()
	{
		try
		{
			
			int colCount = getTreeViewer().getTree().getColumnCount();
			
			for (int i=colCount-1; i>=0; i--)
			{
				try
				{
					getTreeViewer().getTree().getColumn(i).dispose();
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
		}
		catch (ArrayIndexOutOfBoundsException e)
		{
			e.printStackTrace();
		}
	}
	
	public Item getColumn(int columnIndex)
	{
		return getTreeViewer().getTree().getColumn(columnIndex);
	}
	
	public boolean getColumnHeadersVisible()
	{
		return getTreeViewer().getTree().getHeaderVisible();
	}
	
	public int getColumnWidth(int columnIndex)
	{
		return getTreeViewer().getTree().getColumns()[columnIndex].getWidth();
	}
	
	public void setColumnWidth(int columnIndex, int width)
	{
		getTreeViewer().getTree().getColumns()[columnIndex].setWidth(width);
	}
	
	public ScrollBar getVerticalBar()
	{
		return getTreeViewer().getTree().getVerticalBar();
	}
	
	public ScrollBar getHorizontalBar()
	{
		return getTreeViewer().getTree().getHorizontalBar();
	}
	
	public Rectangle getViewerClientArea()
	{
		return getTreeViewer().getTree().getClientArea();
	}

	public int getRow(Object element)
	{
		Object [] elements = getElements(null);
		
		for (int i=0; i<elements.length; i++)
			if (element == elements[i])
				return i;
		
		return -1; 
	}
	
	public int getColumn(Point point)
	{
		try
		{
			TreeItem item = getTreeViewer().getTree().getItem(point);
			
			int column=0;
			while (!item.getBounds(column).contains(point))
				column++;
			
			if (column < getColumnNames().length)
				return column;
		}
		catch (Exception e){}
		
		return -1;
	}
	
	public Object getElement(Point point)
	{
		try
		{
			return getTreeViewer().getTree().getItem(point).getData();
		}
		catch (Exception e){}
		
		return null;
	}
	
	public Object [] getVisibleElements()
	{
		ArrayList visibleElements = new ArrayList();
		
		getVisibleElements(getElements(null), visibleElements);
		
		return visibleElements.toArray();
	}
	
	private void getVisibleElements(Object [] elements, ArrayList visibleElements)
	{
		if (elements != null)
		{
			for (int i=0; i<elements.length; i++)
			{
				visibleElements.add(elements[i]);
				
				try
				{
					if ((!(elements[i] instanceof UITreeElementAdapter) || ((UITreeElementAdapter)elements[i]).canHaveChildren()))
						if (getTreeViewer().getExpandedState(elements[i]))
							getVisibleElements(getChildren(elements[i]), visibleElements);
				}
				catch (Exception e){};
			}
		}
	}
	
	public Object[] getCachedElements()
	{
		return ((MyTreeViewer)getTreeViewer()).elementCache.get("");
	}
	
	public Object [] getCachedVisibleElements()
	{
		ArrayList visibleElements = new ArrayList();
		
		getCachedVisibleElements(getCachedElements(), visibleElements);
		
		return visibleElements.toArray();
	}
	
	private void getCachedVisibleElements(Object [] elements, ArrayList visibleElements)
	{
		if (elements != null)
		{
			for (int i=0; i<elements.length; i++)
			{
				visibleElements.add(elements[i]);
				
				try
				{
					if ((!(elements[i] instanceof UITreeElementAdapter) || ((UITreeElementAdapter)elements[i]).canHaveChildren()))
						if (getTreeViewer().getExpandedState(elements[i]))
							getVisibleElements(((MyTreeViewer)getTreeViewer()).elementCache.get(elements[i]), visibleElements);
				}
				catch (Exception e){};
			}
		}
	}
	
	public void refreshVisibleItems()
	{
		updateVisibleItems(getTreeViewer().getTree().getItems());
	}
	
	private void updateVisibleItems(TreeItem [] items)
	{
		for (int i=0; i<items.length; i++)
		{
			refresh(items[i].getData(), false);
				
			try
			{
				updateVisibleItems(items[i].getItems());
			}
			catch (SWTException e){} // TreeItems may be disposed (e.g. if their parent has never been expanded)
		}
	}
	
	public int getContentWidth(int column, Object [] elements)
	{
		GC gc = new GC(this);
		
		int space = 0;
		
		try
		{
			space = getContentWidth(elements, gc, space, 1, column);
		}
		catch (Throwable t){}
		
		gc.dispose();
		
		return space;
	}
	
	private int getContentWidth(Object [] elements, GC gc, int space, int level, int column)
	{
		String longestText = "";
		
		for (int i=0; i<elements.length; i++)
		{
			String text = getColumnText(elements[i], column);
			
			if (text != null)
				if (text.length() > longestText.length())
					longestText = text;
		}

		int width = gc.stringExtent(longestText).x + (column == 0  ? (level * 20) : 0);
		
		if (width > space)
		{
			space = width;
			
			if (DEBUG)
				ScapaUIPlugin.DBG.info("Col[" + column + "] Longer Text: \"" + longestText + "\" Level:" + level);
		}
		
		for (int i=0; i<elements.length; i++)
		{
			try
			{
				if (getTreeViewer().getExpandedState(elements[i]))
					space = getContentWidth(getChildren(elements[i]), gc, space, level + 1, column);
			}
			catch (Exception e){}
		}

		return space;
	}
	
	private final void cacheExpansionState(TreeItem [] items, ArrayList<Object> expandedNodesCache)
	{
		TreeItem item;
		Object data;
		
		for (int i=0; i<items.length; i++)
		{
			data = (item = items[i]).getData();
			
			if (data != null)
			{
				removeFromExpanded(data, false);
				
				if (item.getExpanded())
				{
					if (!expandedIsDefault)
						expandedNodesCache.add(data instanceof IPersist ? ((IPersist)data).getPersistentId() : data);
				}
				else if (expandedIsDefault)
					expandedNodesCache.add(data instanceof IPersist ? ((IPersist)data).getPersistentId() : data);
				
				cacheExpansionState(item.getItems(), expandedNodesCache);
			}
		}
	}
	
	private final void reinstateExpansionState(TreeItem [] items, ArrayList<Object> expandedNodesCache)
	{
		TreeItem item;
		Object data;
		
		for (int i=0; i<items.length; i++)
		{
			data = (item = items[i]).getData();
			
			if (data != null && expandedNodesCache.contains(data instanceof IPersist ? ((IPersist)data).getPersistentId() : data))
			{
				if (expandedIsDefault)
					removeFromExpanded(data, false);
				else
					addToExpanded(data, false);
				
				reinstateExpansionState(item.getItems(), expandedNodesCache);
			}
		}
	}

	/**
	 * Physically expands the tree nodes in the TreeViewer according to the cached expansion settings (user-preferences).
	 * 
	 * @param item the TreeItem at which to start the expansion (can be null, meaning it starts at the root).
	 */
	protected final void applyExpansionSettings(TreeItem item)
	{
		TreeItem [] items = item == null || item.isDisposed() ? getTreeViewer().getTree().getItems() : (item.getItemCount() > 0 ? item.getItems() : new TreeItem[0]);
		
		if (items.length > 0)
		{
			String itemPath = item == null  || item.isDisposed() ? null : getTreeItemPath(item);	// The full path to the start node (if there is one)
			
			ArrayList<String> paths = getEffectiveExpandedNodes();
			
			if (paths.size() > 0)
			{
				// We'll convert the list of absolute paths into a single tree
				
				PathsTree expansionTree = new PathsTree(null, "Expansion");
				String path;
				for (int i=0; i<paths.size(); i++)
				{
					path = paths.get(i);
					
					if (itemPath == null || (path.startsWith(itemPath) && !path.equals(itemPath)))	// If we're applying the expansion to a specific node, then we can discard any paths that don't refer to descendants of the specified node.
						expansionTree.add(path);
				}
				
				if (itemPath != null)
					expansionTree = expansionTree.find(itemPath);	// Now find the node in the tree that corresponds to our start node (if there is one)
				
				//System.out.println("applyExpansionSettings" + (itemPath == null ? "" : (" (" + itemPath + ")")) + "\n");
				//System.out.println(expansionTree + "\n");
				
				expand(items, expansionTree);
			}
			else// if (!nodePathsAreUnique)
				expand(items, null);	// Nothing to open, but well call expand to update the cached indices
		}
	}
	
	/**
	 * Returns a copy of the complete set of currently expanded paths.
	 * 
	 * The default implementation just returns the paths in their raw, unmodified form. Sub-classes may override
	 * this method to effectively and temporarily customise those paths just before they are applied to
	 * the tree viewer, typically so that the paths match the actual tree nodes.
	 */  
	protected ArrayList<String> getEffectiveExpandedNodes()
	{
		return new ArrayList<String>(getExpandedNodes(getCurrentModelIdentifier()));
	}
	
	/**
	 * This functions Expands the tree nodes (TreeItems) in the TreeViewer according to the specified expansion.
	 * 
	 * NB: this function also updates the cached indices for all the specified TreeItems, and all their
	 * existing descendants, including any new nodes created by expansion.
	 * 
	 * Each node is uniquely identified (wrt it's siblings) by a combination of its presentation name and an index, whose
	 * value N means that the node's name is the Nth occurrence of that particular name within it's siblings.
	 *  
	 * @param items the array of TreeItems (typically siblings) to which the path-based expansion should be applied.
	 * @param path the complete path to the node to be expanded (path can be null in which case the function only updates cached indices).
	 */
	private final void expand(TreeItem [] items, PathsTree expansion)
	{
		if (items.length > 0)
		{
			String name = null;
			int index = -1;
			
			TreeItem item;
			String itemText;
			Object itemData;
			Integer itemNameCount;
			
			// This hash keeps track of the counts of each unique node name we encounter.
			// Key will be unique node names, and value will be count of such names within siblings so far.
			Hashtable<String, Integer> nameCounters = new Hashtable<String, Integer>();
			
			for (int i=0; i<items.length; i++)
			{
				boolean matched = false;
				PathsTree childExpansion = null;
				
				item = items[i];
				itemText = getItemBaseId(item);
				itemData = item.getData();
				
				if (itemData == null || !(itemData instanceof UITreeElementAdapter) || ((UITreeElementAdapter)itemData).canHaveChildren())
				{
					// Increment the counter for this unique name
					itemNameCount = nameCounters.get(itemText);
					nameCounters.put(itemText, itemNameCount = itemNameCount == null ? new Integer(0) : new Integer(itemNameCount.intValue() + 1));
					
					item.setData("index", itemNameCount);	// Cache the counter value in the TreeItem
					
					if (expansion != null)
					{
						for (int j=0; !matched && j<expansion.children.size(); j++)
						{
							name = expansion.children.get(j).getName();
					
							index = getNodeIndex(name);
							name = getNodeId(name);
							
							if (name != null && (name.equals("*") || nodeEqualsId(item, name)))	// If the node matches the path segment (if there is one), we may need to physically expand the node
							{
								if (index == itemNameCount.intValue())
								{
									matched = true;	 // Matched by name AND index
									
									childExpansion = expansion.children.get(j);
									
									expansion.children.remove(j);	// Once we've matched an expansion it won't be used again so we can remove it from its parent to help speed up later iterations.
									
									if (childExpansion.isLeaf)	
									{
										if (itemData != null)
										{
											if (expandedIsDefault)
											{
												if (getTreeViewer().getExpandedState(itemData))
													getTreeViewer().setExpandedState(itemData, false);
											}
											else
											{
												if (!getTreeViewer().getExpandedState(itemData))
													getTreeViewer().setExpandedState(itemData, true);
											}
										}
									}
								}
							}
						}
					}
					
					if (expandedIsDefault && itemData != null && (expansion == null || !matched || (childExpansion != null && !childExpansion.isLeaf)))
						if (!getTreeViewer().getExpandedState(itemData))
							getTreeViewer().setExpandedState(itemData, true);

					if (itemData == null || !(itemData instanceof UITreeElementAdapter) || ((UITreeElementAdapter)itemData).canHaveGrandchildren())
						expand(item.getItems(), childExpansion);	// Recursion
				}
			}
		}
	}

	public void treeCollapsed(TreeEvent event)
	{
		try
		{
			if (expandedIsDefault)
			{
				String itemPath = getTreeItemPath((TreeItem)event.item);
				ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
	
				if (!expandedNodes.contains(itemPath))
				{
					expandedNodes.add(itemPath);
					getSettings().save();
				}
			}
			else
			{
				getExpandedNodes(getCurrentModelIdentifier()).remove(getTreeItemPath((TreeItem)event.item));
				getSettings().save();
			}
		}
		catch (Exception e){}
	}

	public void treeExpanded(TreeEvent event)
	{
		try
		{
			if (expandedIsDefault)
			{
				getExpandedNodes(getCurrentModelIdentifier()).remove(getTreeItemPath((TreeItem)event.item));
				getSettings().save();
			}
			else
			{
				String itemPath = getTreeItemPath((TreeItem)event.item);
				ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
	
				if (!expandedNodes.contains(itemPath))
				{
					expandedNodes.add(itemPath);
					getSettings().save();
				}
			}
			
			applyExpansionSettings((TreeItem)event.item);
		}
		catch (Exception e){}
	}
	
	protected ArrayList<String> getExpandedNodes(String key)
	{
		try
		{
			return ((TreeModelSettings)getModelSettings().get(key)).expandedNodes;
		}
		catch (Exception e){}

		getModelSettings().put(key, new TreeModelSettings());
	
		return getExpandedNodes(key);
	}
	
	private TreeModelSettings getTreeModelSettings(String key)
	{
		TreeModelSettings result = (TreeModelSettings)getModelSettings().get(key);

		if (result == null)
		{
			getModelSettings().put(key, new TreeModelSettings());
			return getTreeModelSettings(key);
		}
		else
			return result;
	}

	protected String getSelectedNode(String key)
	{
		try
		{
			return getTreeModelSettings(key).selectedNode;
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.warning("TreeAdapter.getSelectedNode(" + key + ")", e);
			return "";
		}
	}
	
	protected void setSelectedNode()
	{
		String selected = getSelectedElementId();
		if (selected != null && selected.trim().length() > 0)
			getTreeModelSettings(getCurrentModelIdentifier()).selectedNode = selected; 
	}
	
	protected void setSelectedNode(String selected, boolean saveSettings)
	{
		getTreeModelSettings(getCurrentModelIdentifier()).selectedNode = selected;
		
		if (saveSettings)
			getSettings().save();
	}
	
	public void addToExpanded(String expanded, boolean saveSettings)
	{
		if (expanded != null && !expanded.equals(""))
		{
			ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
	
			if (!expandedNodes.contains(expanded))
			{
				expandedNodes.add(expanded);
				
				if (saveSettings)
					getSettings().save();
			}
		}
	}
	
	public void removeFromExpanded(String expanded, boolean saveSettings)
	{
		if (expanded != null && !expanded.equals(""))
		{
			ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
	
			if (expandedNodes.contains(expanded))
			{
				expandedNodes.remove(expanded);
				
				if (saveSettings)
					getSettings().save();
			}
		}
	}
	
	public void addToExpanded(Object modelElement, boolean saveSettings)
	{
		TreeItem treeItem = getTreeItem(modelElement);
		if (treeItem != null)
			addToExpanded(getTreeItemPath(treeItem), saveSettings);
	}
	
	protected void initialiseSelectedNode(String selected)
	{
		getTreeModelSettings(getCurrentModelIdentifier()).selectedNode = selected;
	}

	protected void initialiseExpandedNode(String expanded)
	{
		ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
		
		if (!expandedNodes.contains(expanded))
			expandedNodes.add(expanded);
	}
	
	public void removeFromExpanded(Object modelElement, boolean saveSettings)
	{
		try
		{
			String itemPath = getTreeItemPath(getTreeItem(modelElement));
			
			boolean changed = false;
			int i = 0;
			
			ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
			
			while(i < expandedNodes.size())
			{
				if (expandedNodes.get(i).startsWith(itemPath))
				{
					expandedNodes.remove(i);
					changed = true;
				}
				else
					i++;
			}

			if (changed && saveSettings)
				getSettings().save();
		}
		catch (Exception e){}
	}
	
	
	public void renameInExpanded(Object modelElement, String newName)
	{
		try
		{
			String itemPath = getTreeItemPath(getTreeItem(modelElement));
			String newPath = null;
			int idx = itemPath.lastIndexOf(ITEM_LEVEL_SEPARATOR);
			
			if (idx >=0 && idx < itemPath.length() - (ITEM_LEVEL_SEPARATOR.length() + 1))
				newPath = itemPath.substring(0, idx + ITEM_LEVEL_SEPARATOR.length()) + getItemId(newName, 0);
			else
				newPath = newName;
			
			boolean changed = false;
			
			ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
			
			for (int i=0; i<expandedNodes.size(); i++)
			{
				if (expandedNodes.get(i).startsWith(itemPath))
				{
					String expandedNode = expandedNodes.get(i);
					
					String tail = expandedNode.substring(itemPath.length());
							
					expandedNodes.set(i, newPath + tail);
					
					changed = true;
				}
			}

			if (changed)
				getSettings().save();
		}
		catch (Exception e){}
	}
	
	public void removeFromCache(Object modelElement)
	{
		if (getTreeViewer() instanceof MyTreeViewer)
			((MyTreeViewer)getTreeViewer()).removeFromCache(modelElement);
	}

	protected void addTreebleListeners()
	{
		try
		{
			super.addTreebleListeners();
			
			if (getViewer() != null)
			{
				if (getViewer().getColumnProperties() != null)
					for (int i=0; i<getViewer().getColumnProperties().length; i++)
						getTreeViewer().getTree().getColumn(i).addControlListener(this);
					
				getTreeViewer().getTree().addTreeListener(this);
				
				getTreeViewer().addSelectionChangedListener(this);
				
				//getTreeViewer().getTree().addListener(SWT.MouseHover, new ToolTipMouseListener(this));
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	protected void removeTreebleListeners()
	{
		try
		{
			super.removeTreebleListeners();
			
			if (getViewer() != null)
			{
				if (getViewer().getColumnProperties() != null)
					for (int i=0; i<getViewer().getColumnProperties().length; i++)
						getTreeViewer().getTree().getColumn(i).removeControlListener(this);
					
				getTreeViewer().getTree().removeTreeListener(this);
				
				getTreeViewer().removeSelectionChangedListener(this);
				
				//getTreeViewer().getTree().addListener(SWT.MouseHover, new ToolTipMouseListener(this));
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	class MyTreeViewer extends TreeViewer
	{
		Hashtable<Object, Object[]> elementCache = new Hashtable<Object, Object[]>();
		
		public MyTreeViewer(Tree tree)
		{
			super(tree);
		}
		
		public void inputChanged(Object input, Object oldInput)
		{
			removeTreebleListeners();
			
			super.inputChanged(input, oldInput);
			
			applySettings(true);
			
			addTreebleListeners();
		}
		
		// Refresh is generally called after the children of the given node have changed.
		// Such changes typically invalidate the cached indices associated with those child tree items (the indices are used to uniquely identify nodes in trees where node names are not necessarily unique among siblings).
		// So we call cacheExpansionState() before refreshing and then reinstateExpansionState() and applyExpansionSettings() afterwards - this should update our cache of expanded node paths with the new indices.
		// We rely on the fact that the underlying TreeViewer keeps track of which nodes are expanded, based on the model elements (not on the TreeItems).
		// However, we cannot even always rely on the model elements being persistent during a refresh (they may all be completely recreated from source data), so we allow model elements
		// to implement the IPersist interface, which gives them a chance to declare a persistent id (typically based on their source data), which should be the same even if the old model
		// elements are replaced by new versions. If available cacheExpansionState() and reinstateExpansionState() will make use of IPersist model elements to temporarily cache the
		// expanded nodes.
		public void refresh(Object element)
		{
			TreeItem treeItem = getTreeItem(element);
			
			if (treeItem == null)
				elementCache.clear();
			else
				removeFromCache(element);
			
			TreeItem [] children = treeItem == null ? getTreeViewer().getTree().getItems() : treeItem.getItems();
			ArrayList<Object> expandedNodeIdsList = new ArrayList<Object>();
			
			if (!nodePathsAreUnique)
			{
				cacheExpansionState(children, expandedNodeIdsList);
			}
			
			super.refresh(element);
			
			if (!nodePathsAreUnique)
			{
				children = treeItem == null ? getTreeViewer().getTree().getItems() : treeItem.getItems();
				
				reinstateExpansionState(children, expandedNodeIdsList);
				
				getSettings().save();
			}
			
			applyExpansionSettings(treeItem);
		}
		
		public void refresh(Object element, boolean updateLabels)
		{
			TreeItem treeItem = getTreeItem(element);
			TreeItem [] children = treeItem == null ? getTreeViewer().getTree().getItems() : treeItem.getItems();
			ArrayList<Object> expandedNodeIdsList = new ArrayList<Object>();
			
			if (treeItem == null)
				elementCache.clear();
			else
				removeFromCache(element);
			
			if (!nodePathsAreUnique)
			{
				cacheExpansionState(children, expandedNodeIdsList);
			}
			
			if (element != null)
				super.refresh(element, updateLabels);
			else
				super.refresh(updateLabels);
			
			if (!nodePathsAreUnique)
			{
				children = treeItem == null  || treeItem.isDisposed() ? getTreeViewer().getTree().getItems() : treeItem.getItems();
				
				reinstateExpansionState(children, expandedNodeIdsList);
				
				getSettings().save();
			}
			
			applyExpansionSettings(treeItem);
		}
		
		public Object[] getRawChildren(Object parent)
		{
			Object [] children = super.getRawChildren(parent);
			
			if (parent != null && children != null)
				elementCache.put(parent, children);

			return children;
		}
		
		public void removeFromCache(Object element)
		{
			Object [] children = elementCache.get(element);
			
			if (children != null)
				for (int i=0; i<children.length; i++)
					removeFromCache(children[i]);
			
			elementCache.remove(element);
		}
	}
	
	public static String[] splitPath(String path)
	{
		String[] bits = new String[]{path, ""};
		
		if (path.indexOf(ITEM_LEVEL_SEPARATOR) >= 0)
		{
			bits[0] = path.substring(0, path.indexOf(ITEM_LEVEL_SEPARATOR));
			bits[1] = path.substring(path.indexOf(ITEM_LEVEL_SEPARATOR) + ITEM_LEVEL_SEPARATOR.length());
		}
		
		return bits;
	}
	
	protected boolean isHidden(Object modelElement)
	{
		return false;
	}
	
	protected Object getModelElement(TreeItem [] items, String id)
	{
		Object result = null;
		
		String [] bits = splitPath(id);
		
		if (bits[1].length() == 0)
			result = getModelElementFromID(bits[0], items);
		else
			for (int i=0; i<items.length && result == null; i++)
				result = getModelElement(items[i].getItems(), bits[1]);
		
		return result;
	}
	
	protected String getSelectedElementId()
	{
		try
		{
			return getTreeItemPath(getTreeViewer().getTree().getSelection()[0]);
		}
		catch (Exception e){}
		
		return "";
	}
	
	protected String [] getExpandedElementIds()
	{
		ArrayList<String> result = new ArrayList<String>();
		
		getExpandedElementIds(result, getTreeViewer().getTree().getItems());
		
		return result.toArray(new String[result.size()]);
	}
	
	protected void getExpandedElementIds(List<String> expandedElements, TreeItem [] items)
	{
		for (int i=0; i<items.length; i++)
		{
			Object data = items[i].getData();
			
			if (data != null)
			{
				if (getTreeViewer().getExpandedState(data))
					expandedElements.add(getTreeItemPath(items[i]));
			
				if (items[i].getItemCount() > 0)
					getExpandedElementIds(expandedElements, items[i].getItems());
			}
		}
	}
	
	protected String getItemBaseId(TreeItem item)
	{
		return item.getText();
	}
	
	protected String getItemId(TreeItem item)
	{
		return getItemId(getItemBaseId(item), !nodePathsAreUnique && item.getData("index") != null && item.getData("index") instanceof Integer ? ((Integer)item.getData("index")).intValue() : 0);
	}
	
	protected String getItemId(String baseName, int index)
	{
		return baseName + (index > 0 ? (ITEM_INDEX_PREFIX + index + ITEM_INDEX_POSTFIX) : "");
	}
	
	class TreeModelSettings
	{
		String selectedNode = "";
		ArrayList<String> expandedNodes = new ArrayList<String>();
	}
	
	public TreeItem getTreeItem(Object modelElement)
	{
		return getTreeItem(modelElement, getTreeViewer().getTree().getItems());
	}
	
	private TreeItem getTreeItem(Object modelElement, TreeItem[] treeItems)
	{
		TreeItem result = null;
		
		for (int i=0; i<treeItems.length && result == null; i++)
			if (treeItems[i].getData() == modelElement)
				result = treeItems[i];
			else
				result = getTreeItem(modelElement, treeItems[i].getItems());
		
		return result;
	}
	
	protected String getTreeItemPath(TreeItem item)
	{
		if (item != null)
		{
			ArrayList<TreeItem> ancestry = new ArrayList<TreeItem>();
	
			ancestry.add(item);
			TreeItem parent = item.getParentItem();
	
			while (parent != null)
			{
				ancestry.add(parent);
				parent = parent.getParentItem();
			}
			
			StringBuffer buffer = new StringBuffer();
			for (int i=ancestry.size()-1; i>=0; i--)
				buffer.append(getItemId(ancestry.get(i)) + (i>0 ? ITEM_LEVEL_SEPARATOR : ""));
			
			return buffer.toString();
		}
		else
			return "";
	}
	
	protected boolean nodeEqualsId(Item item, String id)
	{
		return getItemBaseId((TreeItem)item).equals(id);
	}
}
