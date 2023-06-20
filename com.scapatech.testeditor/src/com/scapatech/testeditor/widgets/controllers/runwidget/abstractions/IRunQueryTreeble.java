package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.SCException;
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
	
	public void updateUI(LogStack logStack, boolean refreshData, boolean automatic) throws ScapaJapiException, SCException;
	
	public Image getSelectionImage();
	
	public String getSelectionLabel(LogStack logStack);
	
	public String getSelectionDetail(LogStack logStack);
}
