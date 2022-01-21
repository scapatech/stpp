package com.scapatech.utils.swt;

import org.eclipse.core.runtime.IProgressMonitor;

public class NullProgressMonitor implements IProgressMonitor
{

	boolean canceled = false;
	
	public void beginTask(String name, int totalWork) {}
	
	public void done() {}
	
	public void internalWorked(double work) {}
	
	public boolean isCanceled()
	{
		return canceled;
	}
	
	public void setCanceled(boolean value)
	{
		canceled = value;
	}

	public void setTaskName(String name) {}

	public void subTask(String name) {}

	public void worked(int work) {}
}