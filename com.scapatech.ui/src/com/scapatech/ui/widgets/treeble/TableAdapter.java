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

import java.util.Enumeration;

import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TableViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Item;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.ScrollBar;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import com.scapatech.ui.ScapaUIPlugin;

public abstract class TableAdapter extends Treeble implements IStructuredContentProvider
{
	public TableAdapter(Composite parent)
	{
		this(parent, DEFAULT_SWT_STYLE, true, null);
	}

	public TableAdapter(Composite parent, boolean openSettings, String uniqueSettingsId)
	{
		this(parent, DEFAULT_SWT_STYLE, openSettings, uniqueSettingsId);
	}

	public TableAdapter(Composite parent, boolean openSettings)
	{
		this(parent, DEFAULT_SWT_STYLE, openSettings, null);
	}

	public TableAdapter(Composite parent, int style)
	{
		this(parent, style, true, null);
	}

	public TableAdapter(Composite parent, int style, boolean openSettings, String uniqueSettingsId)
	{
		super(parent, openSettings, uniqueSettingsId);

		constructViewer(this, style);

		if (openSettings)
			configure();
		else
			addTreebleListeners();
	}
	
	protected void constructViewer(Composite parent, int style)
	{
		viewer = new MyTableViewer(new Table(parent, style));		
		getTableViewer().getTable().setHeaderVisible(true); 
		getTableViewer().getTable().setLinesVisible(true);
		
		viewer.setContentProvider(this);
		viewer.setLabelProvider(this);
		viewer.setCellModifier(this);
		//viewer.addSelectionChangedListener(this);
		
		viewer.getColumnViewerEditor().addEditorActivationListener(activationListener);
	}
	
	public void applySettings()
	{
		removeTreebleListeners();
		
		((MyTableViewer)getTableViewer()).setSelectionFromSettings();
		
		addTreebleListeners();
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		try
		{
			IDialogSettings [] sections = dialogSettings.getSections();
			for (int i=0; i<sections.length; i++)
				getTableModelSettings(sections[i].getName()).selectedNode = sections[i].get(SELECTED_ITEM);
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
			
			section.put(SELECTED_ITEM, getSelectedNode(key));
		}
	}
	
	public TableViewer getTableViewer()
	{
		return (TableViewer)viewer;
	}
	
	public void addColumns()
	{
		TreebleColumn [] columns = null;
		
		for (int i=0; i<getViewer().getColumnProperties().length; i++)
		{
			if (columns == null)
				try
				{
					columns = getColumns();
				}
				catch (Exception e){}
			
			int style = SWT.LEFT;

			try
			{
				style = columns[i].getStyle();
			}
			catch (Exception e){}

			TableColumn column = new TableColumn(getTableViewer().getTable(), style);
			
			try
			{
				//column.setImage(columns[i].getImage());
				column.setImage(getColumnHeaderImage(i));
				column.setToolTipText(getColumnToolTipText(i));
			}
			catch (Exception e){}
			
			column.setText((String)getViewer().getColumnProperties()[i]);
		}
	}
	
	public void removeColumns()
	{
		while (getTableViewer().getTable().getColumnCount() > 0)
			getTableViewer().getTable().getColumn(0).dispose();
	}
	
	
	public Item getColumn(int columnIndex)
	{
		return getTableViewer().getTable().getColumn(columnIndex);
	}
	
	public int getColumnWidth(int columnIndex)
	{
		return getTableViewer().getTable().getColumns()[columnIndex].getWidth();
	}
	
	public boolean getColumnHeadersVisible()
	{
		return getTableViewer().getTable().getHeaderVisible();
	}
	
	public void setColumnWidth(int columnIndex, int width)
	{
		getTableViewer().getTable().getColumns()[columnIndex].setWidth(width);
	}
	
	public ScrollBar getVerticalBar()
	{
		return getTableViewer().getTable().getVerticalBar();
	}
	
	public ScrollBar getHorizontalBar()
	{
		return getTableViewer().getTable().getHorizontalBar();
	}
	
	public Rectangle getViewerClientArea()
	{
		return getTableViewer().getTable().getClientArea();
	}
	
	public Object[] getVisibleElements()
	{
		return getElements(null);
	}
	
	public Object[] getCachedVisibleElements()
	{
		return getCachedElements();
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
			TableItem item = getTableViewer().getTable().getItem(point);
			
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
			return getTableViewer().getTable().getItem(point).getData();
		}
		catch (Exception e){}
		
		return null;
	}
	
	public int getContentWidth(int column, Object [] elements)
	{
		GC gc = new GC(this);
		
		int space = 0;
		
		try
		{
			space = getContentWidth(elements, gc, column);
		}
		catch (Throwable t){}
		
		gc.dispose();
		
		return space;
	}
	
	private int getContentWidth(Object [] elements, GC gc, int column)
	{
		String longestText = "";
		
		if (elements != null)
		{
			for (int i=0; i<elements.length; i++)
				if (getColumnText(elements[i], column).length() > longestText.length())
					longestText = getColumnText(elements[i], column);
		}
		
		return gc.stringExtent(longestText).x;
	}
	
	protected void addTreebleListeners()
	{
		try
		{
			super.addTreebleListeners();
			
			getTableViewer().addSelectionChangedListener(this);
			
			//getTableViewer().getTable().addListener(SWT.MouseHover, new ToolTipMouseListener(this));
		}
		catch (Exception e){}
	}

	protected void removeTreebleListeners()
	{
		try
		{
			super.removeTreebleListeners();
			
			getTableViewer().removeSelectionChangedListener(this);
			
			//getTableViewer().getTable().addListener(SWT.MouseHover, new ToolTipMouseListener(this));
		}
		catch (Exception e){}
	}
	
	class MyTableViewer extends TableViewer
	{
		Object [] cachedElements = new Object[0];
		
		public MyTableViewer(Table table)
		{
			super(table);
		}
		
		public void inputChanged(Object input, Object oldInput)
		{
			super.inputChanged(input, oldInput);
			
			layoutTreeble();
			
			applySettings();
		}
		
		public void setSelectionFromSettings()
		{
			Object element = getModelElement(getSelectedNode(getCurrentModelIdentifier()));
			if (element != null)
				setSelection(new StructuredSelection(element));
		}
		
		private Object getModelElement(String id)
		{
			return id == null ? null : getModelElementFromID(id, getTable().getItems());
		}
		
		protected Object [] getRawChildren(Object parent)
		{
			return cachedElements = super.getRawChildren(parent);
		}
	}
	
	public Object[] getCachedElements()
	{
		return ((MyTableViewer)getTableViewer()).cachedElements;
	}
	
	protected String getSelectedElementId()
	{
		String elementId = "";
		try
		{
			int index = 0;
			
			TableItem [] allItems = getTableViewer().getTable().getItems();
			TableItem selectedItem = getTableViewer().getTable().getSelection()[0];
			
			for (int i=0; i<allItems.length && allItems[i] != selectedItem; i++)
				if (allItems[i].getText().equals(selectedItem.getText()))
					index++;
			
			elementId = selectedItem.getText() + ITEM_INDEX_PREFIX + index + ITEM_INDEX_POSTFIX; 
		}
		catch (Throwable ignore){}
		
		return elementId;
	}
	
	protected String getSelectedNode(String key)
	{
		try
		{
			return getTableModelSettings(key).selectedNode;
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.warning("TableAdapter.getSelectedNode(" + key + ")", e);
			return "";
		}
	}
	
	protected void setSelectedNode()
	{
		getTableModelSettings(getCurrentModelIdentifier()).selectedNode = getSelectedElementId(); 
	}
	
	private TableModelSettings getTableModelSettings(String key)
	{
		TableModelSettings result = (TableModelSettings)getModelSettings().get(key);

		if (result == null)
		{
			getModelSettings().put(key, new TableModelSettings());
			return getTableModelSettings(key);
		}
		else
			return result;
	}
	
	class TableModelSettings
	{
		String selectedNode = "";
	}
}
