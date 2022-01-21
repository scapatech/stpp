package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.jface.viewers.DoubleClickEvent;
import org.eclipse.jface.viewers.IDoubleClickListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.PlatformUI;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.views.ControllersView;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class ChildrenTable extends TableAdapter implements IDoubleClickListener
{
	protected static final int TYPE_COLUMN = 0;
	protected static final int NAME_COLUMN = 1;
	protected static final int DESC_COLUMN = 2;
	
	CtmElement element;
	
	IEditorFrame parentEditor;

	public ChildrenTable(Composite parent, IEditorFrame parentEditor) 
	{
		super(parent);
		
		this.parentEditor = parentEditor;
		
		getTableViewer().getTable().setHeaderVisible(false);
		
		getViewer().addDoubleClickListener(this);
	}
	
	public void setElement(CtmElement element)
	{
		this.element = element;
		refresh();
	}
	
	public TreebleColumn[] getColumns()
	{
		return new TreebleColumn []{
		    	new TreebleColumn(/*TestEditorPlugin.getString("TYPE")*/"", TreebleColumn.EXPAND_USER, true),
		    	new TreebleColumn(TestEditorPlugin.getString("NAME"), TreebleColumn.EXPAND_USER, true),
		    	new TreebleColumn(TestEditorPlugin.getString("DESCRIPTION"), TreebleColumn.EXPAND_AUTO, false)
		    };
	}
	
	public Object[] getElements(Object inputObject) 
	{
		if (element != null)
			return element.getChildren();
		else
			return new Object[0];
	}
	
	public String getStringValue(Object element, int column)
	{
		switch (column)
		{
			case TYPE_COLUMN:
				return ((CtmElement)element).getTypeLabel();
			case NAME_COLUMN:
				return ((CtmElement)element).getTreeLabel();
			case DESC_COLUMN:
				return ((CtmElement)element).getDescription();
			default:
				return super.getStringValue(element, column);
		}
	}
	
	public Image getColumnImage(Object element, int column)
	{
		switch (column)
		{
			case TYPE_COLUMN:
				return ((CtmElement)element).getImage();
			default:
				return super.getColumnImage(element, column);
		}
	}

	public void doubleClick(DoubleClickEvent event)
	{
		try
		{
			ControllersView cv = (ControllersView)PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage().findView(ControllersView.VIEW_ID);
			
			cv.getControllersTree().getTreeViewer().setSelection(event.getSelection(), true);
		}
		catch (Throwable ignore)
		{
			ignore.printStackTrace();
		}
	}
	
	public void selectionChanged(SelectionChangedEvent event)
	{
		try
		{
			if (parentEditor != null)
			{
				CtmElement e = (CtmElement)getSelectedObject();
			
				if (e != null)
					parentEditor.updateFrame(e.getTypeLabel(), e.getName());
			}
		}
		catch (Throwable ignore){}
		
		super.selectionChanged(event);
	}
}
