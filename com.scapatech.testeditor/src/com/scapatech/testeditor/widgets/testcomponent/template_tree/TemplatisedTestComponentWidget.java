package com.scapatech.testeditor.widgets.testcomponent.template_tree;

import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.help.IHelp;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.views.control.IActionProvider;
import com.scapatech.ui.widgets.treeble.ControlHelpProvider;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class TemplatisedTestComponentWidget extends TreeAdapter implements IActionProvider
{
	public static final int NAME_COLUMN = 0;
	
	TemplatisedTestComponent model;
	
	public TemplatisedTestComponentWidget(Composite parent)
	{
		super(parent);
		
		getTreeViewer().getTree().setHeaderVisible(false); 
		getTreeViewer().getTree().setLinesVisible(false);
	}
	
	public void setTestComponent(TEMTestComponent testComponent)
	{
		model = new TemplatisedTestComponent(null);
		model.setTestComponent(testComponent);
		
		getViewer().setInput("");
	}
	
	public TreebleColumn [] getColumns()
	{
		return new TreebleColumn []{
	    	new TreebleColumn(ScapaUIPlugin.getString("NAME"), TreebleColumn.EXPAND_AUTO, true)};
	}
	
	public Object[] getElements(Object inputElement)
	{
		try
		{
			if (model != null)
				return new Object[]{model};
		}
		catch (Exception e){}
		
		return new Object[0];
	}
	
	public Object getParent(Object element)
	{
		try
		{
			((TemplatisedTestComponentElement)element).getParent();
		}
		catch (Exception e){}
		return null;
	}
		
	public boolean hasChildren(Object element)
	{
		return getChildren(element).length > 0;
	}
		
	public Object[] getChildren(Object element)
	{
		return ((TemplatisedTestComponentElement)element).getChildren();
	}
		
	public Image getColumnImage(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					return ((TemplatisedTestComponentElement)element).getImage();
			}
		}
		catch (Exception e){}
		
		return super.getColumnImage(element, column);
	}
	
	public String getStringValue(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					return ((TemplatisedTestComponentElement)element).getName();
			}
		}
		catch (Exception e){}
		
		return super.getStringValue(element, column);
	}
	
	public String getToolTipTitle(Object element, int column)
	{
		try
		{
			switch (column)
			{
				case NAME_COLUMN:
					break;
			}
		}
		catch (Exception e){}
		
		return super.getToolTipTitle(element, column);
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return getTreeViewer();
	}

	public void createActions(IActionPlatform platform) 
	{
		createPlatformActions(platform);
	}
	
	private static void createPlatformActions(IActionPlatform platform)
	{
		/*
		platform.createAction(new CreateProjectAction(platform), true, true, IActionPlatform.GROUP_NEW);
		platform.createAction(new CreateFolderAction(platform), true, true, IActionPlatform.GROUP_NEW);
		platform.createAction(new CreateOrchestrationFileAction(platform), true, true, IActionPlatform.GROUP_NEW);
		
		platform.createAction(new EditResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		platform.createAction(new MoveResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		platform.createAction(new RemoveResourceAction(platform), true, true, IActionPlatform.GROUP_EDIT);
		
		platform.createAction(new RefreshWorkspaceAction(platform, "refresh_workspace"), true, true, IActionPlatform.GROUP_MISC);
		*/
	}
	
	public static IHelp getHelpProvider()
	{
		ControlHelpProvider provider = new ControlHelpProvider("workspace", ScapaUIImageManager.IMG_WORKSPACE);
		
		createPlatformActions(provider);
		
		return provider;
	}
}
