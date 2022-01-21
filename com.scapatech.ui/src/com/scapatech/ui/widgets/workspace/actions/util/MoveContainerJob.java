package com.scapatech.ui.widgets.workspace.actions.util;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.Job;

import com.scapatech.ui.ScapaUIPlugin;

public class MoveContainerJob extends Job
{
	IContainer container;
	IPath newPath;
	
	public MoveContainerJob(IContainer container, IPath newPath)
	{
		super("Move Folder");
		this.container = container;
		this.newPath = newPath;
	}
	
	public IStatus run(IProgressMonitor monitor)
	{
		IStatus status = Status.OK_STATUS;
		
		try
		{
			container.move(newPath, false, monitor);
		}
		catch (Exception e)
		{
			ScapaUIPlugin.DBG.logVisibleError(e, "MoveContainerJob Error", true);
		}
		
		return status;
	}
}
