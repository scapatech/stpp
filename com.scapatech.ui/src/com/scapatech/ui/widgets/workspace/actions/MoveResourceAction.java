package com.scapatech.ui.widgets.workspace.actions;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.standard.StandardMoveItemAction;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.ui.widgets.workspace.WorkspaceWidget;
import com.scapatech.ui.widgets.workspace.actions.util.MoveContainerJob;
import com.scapatech.ui.widgets.workspace.actions.util.WorkspaceUtils;

public class MoveResourceAction extends StandardMoveItemAction
{
	public MoveResourceAction(IActionPlatform platform)
	{
		super(platform, "move_workspace_item");
	}
	
	public List getActionableSelection()
	{
		try
		{
			IProject p = (IProject)getSelectedObjects().get(0);
			
			return new ArrayList();
		}
		catch (Exception e){}
		
		return super.getActionableSelection();
	}
	
	public void run()
	{
		try
		{
			MoveResourceDialog dialog = new MoveResourceDialog();
			
			if (dialog.open() == Dialog.OK)
			{
				boolean abandoned = false;
				
				Object selected = getSelectedObjects().get(0);
				
				if (selected instanceof IContainer)
				{
					IContainer container = (IContainer)selected;
					
					// Construct the new path for the new location
					//IPath newPath = dialog.getResult().getFullPath().append(container.getName());
					
					IPath newPath = WorkspaceUtils.getNewPath(getWorkbenchPart().getSite().getShell(), dialog.getResult(), container.getName(), false);
					
					if (newPath == null)
					{
						abandoned = true;
					}
					else
					{
						// Double-check that the new container path is different from its original value
						if (!newPath.equals(container.getFullPath()))
						{
							// Get a list of all the ITSA Diagram files in the original container (and all its descendants).
							// We need to get this before we perform the actual move, otherwise it will be difficult to identify
							// them again after the move.
							List<OrchestrationFileProvider> providersToBeMoved = WorkspaceUtils.getProvidersToBeMoved(container);
							
							// Perform the actual rename (move) operation
							Job job = new MoveContainerJob((IContainer)container, newPath);
							job.schedule();
							job.join();
							
							// Although the actual ITSA Diagram files (and associated BPEL files) will already
							// have been physically moved by the above Job, they will now be invalid
							// (references in the Diagram file to externalised BPEL file will be wrong), and must
							// be repaired.
							WorkspaceUtils.moveProviders(providersToBeMoved, newPath, container.getFullPath());
						}
						else
						{
							abandoned = true;
						}
					}
				}
				else if (selected instanceof OrchestrationFileProvider)
				{
					IPath newPath = WorkspaceUtils.getNewPath(getWorkbenchPart().getSite().getShell(), dialog.getResult(), WorkspaceUtils.stripDiagramFileExtension(((OrchestrationFileProvider)selected).getFile().getName()), true);
					
					if (newPath == null)
						abandoned = true;
					else
						((OrchestrationFileProvider)selected).move(newPath);
				}
				
				if (!abandoned)
				{
					ScapaUIPlugin.getDefault().getChoreographyCache().refresh();
					getActionPlatform().refresh();
				}
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
	
	class MoveResourceDialog extends PersistedBoundsDialog
	{
		MyWorkspaceWidget widget;
		IContainer result;
		
		public MoveResourceDialog()
		{
			super(getWorkbenchPart().getSite().getShell());
		}

		public Control createDialogArea(Composite parent)
		{
			getShell().setText(getText());
			
			Composite composite = (Composite) super.createDialogArea(parent);
			
			composite.setLayout(new GridLayout());
			
			widget = new MyWorkspaceWidget(composite);
			widget.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)widget.getLayoutData()).widthHint = 450;
			((GridData)widget.getLayoutData()).heightHint = 220;
			
			return composite;
		}

		public void createButtonsForButtonBar(Composite parent)
		{
			super.createButtonsForButtonBar(parent);
			
			enableOKButton();
		}
		
		private void enableOKButton()
		{
			boolean enabled = false;
			try
			{
				Object selected = ((IStructuredSelection)widget.getTreeViewer().getSelection()).getFirstElement();
				
				enabled = !selected.equals(getCurrentParent());
				
				if (selected instanceof IProject)
					enabled = ((IProject)selected).isOpen();
			}
			catch (Exception e){}
			
			try
			{
				getButton(IDialogConstants.OK_ID).setEnabled(enabled);
			}
			catch (Exception e){}
		}
		
		private IContainer getCurrentParent()
		{
			Object selected = getSelectedObjects().get(0);
			
			if (selected instanceof IContainer)
				return ((IContainer)selected).getParent();
			else if (selected instanceof OrchestrationFileProvider)
				return ((OrchestrationFileProvider)selected).getFile().getParent();
			else
				return null;
		}

		public IContainer getResult()
		{
			return result;
		}
		
		class MyWorkspaceWidget extends WorkspaceWidget
		{
			public MyWorkspaceWidget(Composite parent)
			{
				super(parent);
				
				getTreeViewer().setSelection(new StructuredSelection(getCurrentParent()));
			}
			
			public Object[] getChildren(Object element)
			{
				ArrayList children = new ArrayList();
				
				try
				{
					IResource [] members = ((IContainer)element).members();

					for (int i=0; i<members.length; i++)
					{
						if (members[i] instanceof IContainer && !members[i].equals(getSelectedObjects().get(0)))
						{
							if (!WorkspaceUtils.isDiagramBPELFolder((IContainer)members[i]) || WorkspaceUtils.containsDiagramFile((IContainer)members[i]))
								children.add(members[i]);
						}
					}
				}
				catch (Exception e){}
				
				return children.toArray();
			}
			
			public void setSelectedNode()
			{
				try
				{
					result = (IContainer)((StructuredSelection)getTreeViewer().getSelection()).getFirstElement();
				}
				catch (Exception e){}
				
				enableOKButton();
			}
			
		}
	}
}
