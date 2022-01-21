package com.scapatech.ui.widgets.workspace.actions;

import java.util.List;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.jface.dialogs.InputDialog;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.model.adapter.OrchestrationFileProvider;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.widgets.action.standard.StandardEditItemAction;
import com.scapatech.ui.widgets.workspace.actions.util.MoveContainerJob;
import com.scapatech.ui.widgets.workspace.actions.util.ResourceNameValidator;
import com.scapatech.ui.widgets.workspace.actions.util.WorkspaceUtils;

public class EditResourceAction extends StandardEditItemAction
{
	public EditResourceAction(IActionPlatform platform)
	{
		super(platform, "edit_workspace_item");
	}
	
	public void run()
	{
		try
		{
			Object o = getActionableSelection().get(0);
			
			boolean abandoned = false;
			
			if (o instanceof OrchestrationFileProvider)
			{
				// ************************************
				// Edit (rename) an ITSA Diagram File
				// ************************************
				
				// Cast the selected object to an OrchestrationFileProvider
				OrchestrationFileProvider provider = (OrchestrationFileProvider)o;
				
				// Pop up a dialog to edit the file base name
				InputDialog dialog = new InputDialog(	getWorkbenchPart().getSite().getShell(),
														ScapaUIPlugin.getString("RENAME") + " " + ScapaUIPlugin.getString("ITSA_DIAGRAM_FILE"),
														ScapaUIPlugin.getString("NAME"),
														WorkspaceUtils.stripDiagramFileExtension(provider.getFile().getName()),
														new ResourceNameValidator(provider.getFile().getParent(), provider.getFile(), true));
				dialog.open();
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					// Append the correct file extension back onto the file name (if necessary)
					String fileName = WorkspaceUtils.addDiagramFileExtension(dialog.getValue());
					
					// Double-check that the new name is different from the old one
					if (!fileName.equals(provider.getFile().getName()))
					{
						// Perform the actual rename operation
						provider.move(provider.getFile().getParent().getFullPath().append(fileName));
					}
					else
					{
						abandoned = true;
					}
				}
				else
				{
					abandoned = true;
				}
			}
			else
			{
				// ************************************
				// Edit (rename) an IProject or IFolder
				// ************************************
				
				// Cast the selected object to an IContainer (superclass of IFolder and IProject)
				IContainer container = (IContainer)o;

				// Get a string describing the selected object type (for presentation purposes only)
				String type = ScapaUIPlugin.getString("FOLDER");
				if (container instanceof IProject)
					type = ScapaUIPlugin.getString("PROJECT");
				
				// Pop up a dialog to edit the container name
				InputDialog dialog = new InputDialog(	getWorkbenchPart().getSite().getShell(),
														ScapaUIPlugin.getString("RENAME") + " " + type,
														ScapaUIPlugin.getString("NAME"),
														container.getName(),
														new ResourceNameValidator(container.getParent(), container, false));
				dialog.open();
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					// Construct the new path for the renamed container
					IPath newPath = container.getParent().getFullPath().append(dialog.getValue());
					
					// Double-check that the new container path is different from its original value
					if (!newPath.equals(container.getFullPath()))
					{
						// Get a list of all the ITSA Diagram files in the original container (and all its descendants).
						// We need to get this before we perform the actual move, otherwise it will be difficult to identify
						// them again after the move.
						List<OrchestrationFileProvider> providersToBeMoved = WorkspaceUtils.getProvidersToBeMoved(container);
						
						// Perform the actual rename (move) operation
						Job job = new MoveContainerJob(container, newPath);
						job.schedule();
						job.join();
						
						// Although the actual ITSA Diagram files (and associated BPEL files) will already
						// have been physically moved by the above rename operation, they will now be invalid
						// (references in the Diagram file to externalised BPEL file will be wrong), and must
						// be repaired again.
						WorkspaceUtils.moveProviders(providersToBeMoved, newPath, container.getFullPath() );
					}
					else
					{
						abandoned = true;
					}
				}
				else
				{
					abandoned = true;
				}
			}
			
			if (!abandoned)
			{
				// Refresh the Orchestration cache
				ScapaUIPlugin.getDefault().getChoreographyCache().refresh();
				
				// Refresh the Workspace Widget
				getActionPlatform().refresh();
			}
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, getText() + " " + ScapaUIPlugin.getString("ERROR"), true);
		}
	}
}
