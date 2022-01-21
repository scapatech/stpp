/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.widgets.workspace.actions;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.StandardSelectionAction;
import com.scapatech.ui.widgets.workspace.actions.util.ResourceNameValidator;
import com.scapatech.ui.widgets.workspace.actions.util.WorkspaceUtils;

public class CreateOrchestrationFileAction extends StandardSelectionAction
{
	public CreateOrchestrationFileAction(IActionPlatform platform) 
	{
		super(platform, "create_orchestration_file", ScapaUIImageManager.IMG_ADD_ORCHESTRATION_FILE);
	}
	
	public List getActionableSelection()
	{
		try
		{
			if ((IContainer)getSelectedObjects().get(0) != null)
				return super.getActionableSelection();
		}
		catch (Exception e)
		{
			try
			{
				IContainer container = ((OrchestrationFileProvider)getSelectedObjects().get(0)).getFile().getParent();
				
				List result = new ArrayList();
				result.add(container);
				
				return result;
			}
			catch (Exception ee){}
		}
		
		return new ArrayList();
	}
	

	public void run() 
	{
		try
		{
			IContainer parent = (IContainer)getActionableSelection().get(0);

			InputDialog dialog = new InputDialog(	getWorkbenchPart().getSite().getShell(),
													getText(),
													ScapaUIPlugin.getString("NAME"),
													"",
													new ResourceNameValidator(parent, true));
		
			dialog.open();
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				IFile newDiagramFile = ResourcesPlugin.getWorkspace().getRoot().getFile(parent.getFullPath().append(WorkspaceUtils.addDiagramFileExtension(dialog.getValue()))); 
				
				newDiagramFile.create(new ByteArrayInputStream(new byte[0]), true, null);
				
				getActionPlatform().refresh(parent, true);
				
				try
				{
					if (!((TreeViewer)getActionPlatform().getSelectionProvider()).getExpandedState(parent))
						((TreeViewer)getActionPlatform().getSelectionProvider()).setExpandedState(parent, true);
					
					getActionPlatform().getSelectionProvider().setSelection(new StructuredSelection(ScapaUIPlugin.getDefault().getChoreographyCache().getChoreographyProvider(newDiagramFile)));
				}
				catch (Exception ee)
				{
					ScapaUIPlugin.DBG.warning(getText() + ": Unexpected (non-critical) exception setting new tree expansion/selection state", ee);
				}
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
