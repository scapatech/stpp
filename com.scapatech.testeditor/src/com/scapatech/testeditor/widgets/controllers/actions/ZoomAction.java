package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.Map;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.ui.iui.element.IUITreeElement;

public class ZoomAction extends ControllersTreeAction
{
	public boolean enabled(ControllersTree controllersTree)
	{
		if (controllersTree.getCtmControllers().getZoomee().equals(""))
			return getSingleSelected(controllersTree) != null;
		else
			return true;
		//CtmElement selected = getSingleSelected(controllersTree);
		//return selected != null;// && (selected instanceof CtmProject || selected instanceof CtmProjectTaskTypeFolder || selected instanceof CtmProjectTask);
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}

	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		super.execute(event);

		HandlerUtil.toggleCommandState(event.getCommand());
		
		return null;
	}
	
	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		super.updateElement(element, map);
		
		CtmControllers controllers = getCtmControllers();
		if (controllers != null)
			element.setChecked(!controllers.getZoomee().equals(""));
	}

	public void run(String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmControllers ctmControllers = controllersTree.getCtmControllers();
		
		String zoomee = ctmControllers.getZoomee();
		
		if (zoomee == null || zoomee.equals(""))
		{
			CtmElement sel = getSingleSelected(controllersTree);
			
			if (sel != null)
			{
				// Zoom In
				
				zoomee = controllersTree.getZoomee(); // full-path id of currently selected node
				ctmControllers.setZoomee(zoomee);
				controllersTree.getSettings().save();

				controllersTree.setUIElement(ctmControllers, sel, controllersTree.getUniqueSettingsId());
				
				controllersTree.getTreeViewer().getTree().getColumn(0).setImage(sel.getImage());
				controllersTree.getTreeViewer().getTree().getColumn(0).setText(sel.getTypeLabel() + " - " + sel.getTreeLabel());
				controllersTree.getTreeViewer().getTree().getColumn(0).setToolTipText(sel.getTreeLabelPath());
				controllersTree.getTreeViewer().getTree().setHeaderVisible(true);

				
				postActionSelection = new StructuredSelection(sel);
				/*
				TreeItem [] rootItems = controllersTree.getTreeViewer().getTree().getItems();
				if (rootItems.length > 0 && rootItems[0].getData() != null)
				{
					postActionSelectionParent = sel;
					postActionSelectionId = new String[]{((CtmElement)rootItems[0].getData()).getName()};
				}
				else
				{
					//postActionSelection = new TreeSelection(sel.getTreePath());
					postActionSelection = new StructuredSelection(sel);
					
					//((TreeSelection)postActionSelection)
					//getControllersView().updateFrame();
				}
				*/
			}
			else
				zoomee = null;
		}
		else
		{
			// Zoom Out
			
			ISelection iSelection = controllersTree.getTreeViewer().getSelection();
			
			if (iSelection == null || iSelection.isEmpty())
			{
				IUITreeElement visibleRoot = controllersTree.getVisibleRoot();
				
				if (visibleRoot != null)
				{
					try
					{
						postActionSelectionParent = (CtmElement)visibleRoot.getParent();
						postActionSelectionId = new String[]{((CtmElement)visibleRoot).getName()};
					}
					catch (Exception ignore){}
				}
			}
			else
				postActionSelection = iSelection;
			
			controllersTree.getTreeViewer().getTree().getColumn(0).setImage(null);
			controllersTree.getTreeViewer().getTree().getColumn(0).setText("");
			controllersTree.getTreeViewer().getTree().getColumn(0).setToolTipText("");
			controllersTree.getTreeViewer().getTree().setHeaderVisible(false);

			ctmControllers.setZoomee("");
			controllersTree.getSettings().save();
			controllersTree.setUIElement(ctmControllers, null, controllersTree.getUniqueSettingsId());

		}
		
		//postActionFullRefresh = true;
	}
}
