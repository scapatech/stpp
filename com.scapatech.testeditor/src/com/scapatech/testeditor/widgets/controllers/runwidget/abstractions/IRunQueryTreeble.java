package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;

public interface IRunQueryTreeble
{
	public Shell getShell();
	
	public void setRun(CtmRun run);

	public String getQueryName();
	
	public String getSQL();
	
	public String getJSON();
	
	public boolean isRefreshed();
	
	public void markRefreshed(boolean refreshed);
	
	public void scapaJapiRefresh(boolean force) throws ScapaJapiException;
	
	public Image getSelectionImage();
	
	public String getSelectionLabel();
	
	public String getSelectionDetail();
}
