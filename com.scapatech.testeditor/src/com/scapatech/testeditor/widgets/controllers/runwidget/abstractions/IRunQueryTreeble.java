package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.utils.logger.LogStack;

public interface IRunQueryTreeble
{
	public Shell getShell();
	
	public void setRun(CtmRun run);

	public String getQueryName();
	
	public String getSQL(LogStack logStack);
	
	public String getJSON(LogStack logStack);
	
	public boolean isRefreshed();
	
	public void markRefreshed(boolean refreshed);
	
	public void scapaJapiRefresh(LogStack logStack, boolean force) throws ScapaJapiException;
	
	public Image getSelectionImage();
	
	public String getSelectionLabel(LogStack logStack);
	
	public String getSelectionDetail(LogStack logStack);
}
