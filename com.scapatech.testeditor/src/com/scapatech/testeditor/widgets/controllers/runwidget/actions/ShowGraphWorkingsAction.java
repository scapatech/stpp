package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.wizard.BigTextWizardPage;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.wizard.QueryResultWizardPage;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class ShowGraphWorkingsAction extends Action
{
	StatCon statCon;
	
	boolean showTimers = false;
	boolean showSystem = false;
	
	String timingsSql = "";
	StppdbResultSet timingsResultSet = null;
	String systemSql = "";
	StppdbResultSet systemResultSet = null;
	String html = "";
	
	public ShowGraphWorkingsAction(StatCon statCon)
	{
		super("Show Workings");
		
		this.statCon = statCon;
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
				statCon.getRunWidget().getRun().getCtmControllers().requestConch(logStack.methodDesc());
				gotConch = true;
			}
			
			if (showTimers = statCon.getFilterShowTimers(true))
			{
				try
				{
					timingsSql = statCon.getTimingsSQL(null);
					timingsResultSet = statCon.getTimersModel().getResultSet();
				}
				catch (Exception e)
				{
					timingsSql = "Failed to get Timers SQL - " + Utilities.describeThrowable(e);
				}
			}
			
			if (showSystem = statCon.getFilterShowSystem(true))
			{
				try
				{
					systemSql = statCon.getSystemSQL(null);
					systemResultSet = statCon.getSystemModel().getResultSet();
				}
				catch (Exception e)
				{
					systemSql = "Failed to get System-Metrics SQL - " + Utilities.describeThrowable(e);
				}
			}
			
			html = statCon.getCachedHtml();
			
			new WizardDialog(statCon.getShell(), new WorkingsWizard()).open();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		if (gotConch)
			statCon.getRunWidget().getRun().getCtmControllers().relinquishConch(logStack.methodDesc(), false);
	}
	
	class WorkingsWizard extends Wizard
	{
		QueryResultWizardPage timingsPage, systemPage;
		BigTextWizardPage htmlPage;
		
		public void addPages()
		{
			super.addPages();
			
			setWindowTitle("Graphs View - Workings");
			
			if (showTimers || showSystem)
			{
				StringBuffer htmlDesc = new StringBuffer("The ");
				
				int pageNum = 1;
				
				if (showTimers)
				{
					timingsPage = new QueryResultWizardPage("Timings", "" + pageNum++ + ". Fetch Timings Data", "Timings Data is the result of a SQL query issued against the Timings table in the Run's Results-Database.", timingsSql, timingsResultSet);
					addPage(timingsPage);
					
					htmlDesc.append("Timings Data");
				}
				
				if (showSystem)
				{
					systemPage = new QueryResultWizardPage("System", "" + pageNum++ + ". Fetch System Data", "System Data is the result of a SQL query issued against the Samples table in the Run's Results-Database.", systemSql, systemResultSet);
					addPage(systemPage);
					
					if (showTimers)
						htmlDesc.append(" and ");
					
					htmlDesc.append("System Data");
				}
				
				htmlDesc.append((showTimers && showSystem ? " are" : " is") + " embedded (in JSON format) within generated HTML which uses javascript and d3 to present the data graphically.");
				
				htmlPage = new BigTextWizardPage("html", "" + pageNum++ + ". Present Data Graphically", htmlDesc.toString(), "HTML", html);
				addPage(htmlPage);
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
