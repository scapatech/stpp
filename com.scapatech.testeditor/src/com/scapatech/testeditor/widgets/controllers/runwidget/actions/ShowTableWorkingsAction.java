package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.wizard.BigTextWizardPage;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.wizard.QueryResultWizardPage;
import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.TimersTree;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class ShowTableWorkingsAction extends Action
{
	TimersTree timersTree;
	
	boolean showTimers = false;
	boolean showSystem = false;
	
	String timingsSql = "";
	StppdbResultSet timingsResultSet = null;
	String systemSql = "";
	StppdbResultSet systemResultSet = null;
	
	public ShowTableWorkingsAction(TimersTree timersTree)
	{
		super("Show Workings");
		
		this.timersTree = timersTree;
	}
	
	public void run()
	{
		LogStack logStack = new LogStack(this, getText());
		
		boolean useConch = false;
		boolean gotConch = false;
		
		try
		{
			if (useConch)
			{
				timersTree.getRunWidget().getRun().getCtmControllers().requestConch(logStack.methodDesc());
				gotConch = true;
			}
			
			if (showTimers = timersTree.getFilters().getFilterShowTimers(true))
			{
				try
				{
					timingsSql = timersTree.getTimingsSQL(logStack, null);
					timingsResultSet = timersTree.getTimersModel().getResultSet();
				}
				catch (Exception e)
				{
					timingsSql = "Failed to get Timers SQL - " + Utilities.describeThrowable(e);
				}
			}
			
			if (showSystem = timersTree.getFilters().getFilterShowSystem(true))
			{
				try
				{
					systemSql = timersTree.getSystemSQL(logStack, null);
					systemResultSet = timersTree.getTimersModel().getSystemResultSet();
				}
				catch (Exception e)
				{
					systemSql = "Failed to get System-Metrics SQL - " + Utilities.describeThrowable(e);
				}
			}
			
			new WizardDialog(timersTree.getShell(), new WorkingsWizard()).open();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		if (gotConch)
			timersTree.getRunWidget().getRun().getCtmControllers().relinquishConch(logStack.methodDesc(), false);
	}
	
	class WorkingsWizard extends Wizard
	{
		QueryResultWizardPage timingsPage, systemPage;
		
		public void addPages()
		{
			super.addPages();
			
			setWindowTitle("Table View - Workings");
			
			if (showTimers || showSystem)
			{
				int pageNum = 1;
				
				if (showTimers)
				{
					timingsPage = new QueryResultWizardPage("Timings", "" + pageNum++ + ". Fetch Timings Data", "Timings Data is the result of a SQL query issued against the Timings table in the Run's Results-Database.", timingsSql, timingsResultSet);
					addPage(timingsPage);
				}
				
				if (showSystem)
				{
					systemPage = new QueryResultWizardPage("System", "" + pageNum++ + ". Fetch System Data", "System Data is the result of a SQL query issued against the Samples table in the Run's Results-Database.", systemSql, systemResultSet);
					addPage(systemPage);
				}
			}
			else
				addPage(new BigTextWizardPage("Empty", "No Data", "No data selected for display", null, "Both 'Timers' and 'System' data are either deactivated/hidden entirely, or\nno specific Timers or System-Metrics are selected for inclusion."));
		}

		public boolean performFinish() 
		{
			return true;
		}
	}
}
