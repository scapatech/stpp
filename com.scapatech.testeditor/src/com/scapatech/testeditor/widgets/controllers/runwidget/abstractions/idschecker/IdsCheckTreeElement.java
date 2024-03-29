package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.iui.element.UITreeElementAdapter;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.utils.logger.LogStack;

public abstract class IdsCheckTreeElement extends UITreeElementAdapter
{
	protected int idColumn;
	protected long id = -1;
	protected boolean checked = false;
	
	public IdsCheckTreeElement(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent);
		
		this.idColumn = idColumn;
	}
	
	public abstract int open(LogStack logStack, int row) throws SCException;
	
	public boolean isTargetIdType()
	{
		return true;
	}
	
	public long getId()
	{
		return id;
	}
	
	public boolean isChecked()
	{
		return checked;
	}
	
	public void setChecked(boolean checked)
	{
		this.checked = checked;
	}
	
	public boolean isFiltered()
	{
		return true; // Filtered = true,  means the item's id has made it through any filtering, i.e. the element has NOT been filtered-out.
	}
	
	public IUITreeElement [] getChildren()
	{
		ArrayList<IUITreeElement> filteredChildren = new ArrayList<IUITreeElement>();
		
		for (int i=0; i<children.size(); i++)
			if (((IdsCheckTreeElement)children.get(i)).isFiltered())
				filteredChildren.add(children.get(i));
				
		return filteredChildren.toArray(new IUITreeElement[filteredChildren.size()]);
	}
	
	public IdsCheckTreeElement getChild(long id)
	{
		IdsCheckTreeElement child = null;
		
		for (int i=0; i<children.size() && child == null; i++)
			if (((IdsCheckTreeElement)children.get(i)).getId() == id)
				child = (IdsCheckTreeElement)children.get(i);
		
		return child;
	}
	
	public void addChild(IdsCheckTreeElement child)
	{
		children.add(child);
	}

	public String present(LogStack logStack, int column)
	{
		return "" + id;
	}
	
	public Image getImage()
	{
		return null;
	}
	
	public String getIdPath(LogStack logStack)
	{
		StringBuffer path = new StringBuffer();
		
		IdsCheckTreeElement parent = (IdsCheckTreeElement)getParent();
		
		while (parent != null)
		{
			if (parent.getParent() != null)
				path.insert(0, parent.present(logStack, 0) + TreeAdapter.ITEM_LEVEL_SEPARATOR);
			
			parent = (IdsCheckTreeElement)parent.getParent();
		}
		
		path.append(present(logStack, 0));
		
		return path.toString();
	}
	
	public IdsCheckTreeElement getModelElement(LogStack logStack, String idPath)
	{
		int idx = idPath.indexOf(TreeAdapter.ITEM_LEVEL_SEPARATOR);
		
		String childName = idx > 0 ? idPath.substring(0, idx) : idPath;
		String remainderId = idx > 0 ? idPath.substring(idx + TreeAdapter.ITEM_LEVEL_SEPARATOR.length()) : "";
		
		for (int i=0; i<children.size(); i++)
			if ((((IdsCheckTreeElement)children.get(i)).present(logStack, 0).equals(childName)))
			{
				if (remainderId.length() > 0)
					return ((IdsCheckTreeElement)children.get(i)).getModelElement(logStack, remainderId);
				else
					return (IdsCheckTreeElement)children.get(i);
			}
		
		return null;
	}
	
	public void getCheckedModelElementIds(LogStack logStack, ArrayList<String> checkedElementIds)
	{
		if (isChecked())
			checkedElementIds.add(getIdPath(logStack));
		
		for (int i=0; i<children.size(); i++)
			((IdsCheckTreeElement)children.get(i)).getCheckedModelElementIds(logStack, checkedElementIds);
	}
	
	public void checkAll(boolean checked)
	{
		setChecked(checked);
		
		for (int i=0; i<children.size(); i++)
			((IdsCheckTreeElement)children.get(i)).checkAll(checked);
	}
	
	public CtmRun getRun()
	{
		return getParent() == null ? null : ((IdsCheckTreeElement)getParent()).getRun();
	}
	
	public StppdbResultSet getResultSet()
	{
		return getParent() == null ? null : ((IdsCheckTreeElement)getParent()).getResultSet();
	}
	
	/**
	 * Does the specified row in the specified data-set pertain to this element 
	 */
	protected boolean dataRowPertains(int row, StppdbResultSet data) throws SCException
	{
		boolean pertains = true;
		
		if (pertains = data.getCellAsLongWithDefault(row, idColumn, 0) == id)
		{
			int col = idColumn - 1;
			
			IdsCheckTreeElement parent = getDataParent();

			while (pertains && parent != null && col >= 0)
			{
				if (pertains = data.getCellAsLongWithDefault(row, col, 0)  == parent.getId())
				{
					col--;
					parent = parent.getDataParent();
				}
			}
		}
		
		return pertains;
	}
	
	/**
	 * The 'Data Parent' and the TreeModel parent are usually the same thing (subclasses may override).
	 */
	public IdsCheckTreeElement getDataParent()
	{
		return (IdsCheckTreeElement)getParent();
	}
}
