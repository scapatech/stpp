package com.scapatech.ui.widgets.iui;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class UIElementTreeble extends TreeAdapter
{
	protected IUITreeElement element = null;
	
	protected static final int NAME_COLUMN = 0;
	
    private static final TreebleColumn[] columns = new TreebleColumn []{
    	new TreebleColumn("", TreebleColumn.EXPAND_USER, false)
    };

	public UIElementTreeble(Composite parent)
	{
		super(parent);
	}
	
	public UIElementTreeble(Composite parent, boolean openSettings)
	{
		super(parent, openSettings);
	}

	public UIElementTreeble(Composite parent, int style, boolean openSettings)
	{
		super(parent, style, openSettings);
	}
	
	public UIElementTreeble(Composite parent, int style, boolean openSettings, boolean expandedIsDefault)
	{
		this(parent, style, openSettings, expandedIsDefault, false);
	}

	public UIElementTreeble(Composite parent, int style, boolean openSettings, boolean expandedIsDefault, boolean nodePathsAreUnique)
	{
		super(parent, style, openSettings, expandedIsDefault, nodePathsAreUnique);
	}

	public void setUIElement(IUITreeElement element, String uniqueSettingsId)
	{
		this.element = element;
		
		setUniqueSettingsId(uniqueSettingsId);
		getSettings().open();
		
		configure();
	}
	
	public void setUIElement(IUITreeElement element)
	{
		this.element = element;
		configure();
	}

	public TreebleColumn [] getColumns()
	{
		return columns;
	}
	
	public Object[] getElements(Object inputObject) 
	{
		if (element != null)
			return element.getChildren();
		return new Object[0];
	}
	
	public Object[] getChildren(Object arg0)
	{
		return ((IUITreeElement)arg0).getChildren();
	}

	public Object getParent(Object arg0) 
	{
		return ((IUITreeElement)arg0).getParent();
	}

	public boolean hasChildren(Object arg0) 
	{
		return ((IUITreeElement)arg0).hasChildren();
	}
}
