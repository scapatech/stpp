package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.json.JSONArray;
import com.scapatech.utils.logger.LogStack;

public class ShowGraphWorkingsAction extends Action
{
	StatCon statCon;
	
	boolean showTimers = false;
	boolean showSystem = false;
	
	String api = "";
	String sql = "";
	String json = "";
	String html = "";
	
	String systemApi = "";
	String systemSql = "";
	String systemJson = "";
	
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
			ScapaJapiDatabaseQueryResult reportQuery = null;
			
			if (useConch)
			{
				statCon.getRunWidget().getRun().getCtmControllers().requestConch(logStack.methodDesc());
				gotConch = true;
			}
			
			if (showTimers = (statCon.getFilterShowTimers() && statCon.getFilterTimerIds().length > 0))
			{
				try
				{
					reportQuery = statCon.doTimingsReportQuery(logStack, statCon);
					sql = reportQuery.getFormattedResultSet("sql");
				}
				catch (Exception e)
				{
					sql = "Failed to get Timers SQL - " + Utilities.describeThrowable(e);
				}
				
				CtmRun.destroyQueryResult(logStack.methodDesc(), reportQuery);
				
				api = statCon.getTimingsApiDesc();
				json = new JSONArray(statCon.getTimersModel().getResultSet().getJSONResultSet()).toString(4);
			}
			
			if (showSystem = (statCon.getFilterShowSystem() && statCon.getFilterSystemMetricIds().length > 0))
			{
				try
				{
					reportQuery = statCon.doSystemReportQuery(logStack, statCon);
					systemSql = reportQuery.getFormattedResultSet("sql");
				}
				catch (Exception e)
				{
					systemSql = "Failed to get System-Metrics SQL - " + Utilities.describeThrowable(e);
				}

				CtmRun.destroyQueryResult(logStack.methodDesc(), reportQuery);
				
				systemApi = statCon.getSystemApiDesc();
				systemJson = new JSONArray(statCon.getSystemModel().getResultSet().getJSONResultSet()).toString(4);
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
		BigTextPage apiPage;
		BigTextPage sqlPage;
		BigTextPage jsonPage;
		BigTextPage htmlPage;
		
		SystemPage systemPage;
		
		public void addPages()
		{
			super.addPages();
			
			setWindowTitle("Graphs - Workings");
			
			if (showTimers || showSystem)
			{
				int pageNum = 1;
				
				if (showTimers)
				{
					apiPage = new BigTextPage("api", "" + pageNum++ + ". Timings Data - API", "To get the test-user timings data, the Scapa Console issues a Scapa API call against the Scapa Controller.", api);
					addPage(apiPage);
		
					sqlPage = new BigTextPage("sql", "" + pageNum++ + ". Timings Data - SQL", "Behind the scenes, the Scapa Controller services the Scapa API Call by generating a SQL query and executing it against the specified Snapshot database.", sql);
					addPage(sqlPage);
		
					jsonPage = new BigTextPage("json", "" + pageNum++ + ". Timings Data - JSON", "The Scapa Console uses the Scapa API to fetch the query result-set in JSON format.", json);
					addPage(jsonPage);
				}
				
				if (showSystem)
				{
					systemPage = new SystemPage("system", "" + pageNum++ + ". System Data", (showTimers ? "Similarly, s" : "S") + "ystem data is retrieved by issuing a Scapa API call. Behind the scenes the call is serviced by executing generated SQL, and the result-set is retrieved in JSON format.", systemApi, systemSql, systemJson);
					addPage(systemPage);
				}
	
				htmlPage = new BigTextPage("html", "" + pageNum++ + ". HTML", "The Scapa Console embeds the JSON result-set" + (showTimers && showSystem ? "s":"") + " within generated HTML which uses javascript and d3 to present the result-set graphically, in an embedded browser.", html);
				addPage(htmlPage);
			}
			else
				addPage(new BigTextPage("empty", "No Data", "No data selected for display", "Both 'Timers' and 'System' data are either deactivated/hidden entirely, or\nno specific Timers or System-Metrics are selected for inclusion."));
		}

		public boolean performFinish() 
		{
			return true;
		}
	}
	
	class BigTextPage extends WizardPage
	{
		String content;
		
		protected BigTextPage(String pageName, String title, String description, String content)
		{
			super(pageName);
			
			setTitle(title);
			setDescription(description);
			
			this.content = content;
		}

		public void createControl(Composite parent)
		{
			Composite composite = new Composite(parent, SWT.NONE);
			
			composite.setLayout(new GridLayout());
			
			Text text = new Text(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)text.getLayoutData()).widthHint = 500;
			((GridData)text.getLayoutData()).heightHint = 500;
			
			text.setText(content);
			
			setControl(composite);
		}
	}
	
	class SystemPage extends WizardPage
	{
		String api, sql, json;
		
		protected SystemPage(String pageName, String title, String description, String api, String sql, String json)
		{
			super(pageName);
			
			setTitle(title);
			setDescription(description);
			
			this.api = api;
			this.sql = sql;
			this.json = json;
		}

		public void createControl(Composite parent)
		{
			Composite composite = new Composite(parent, SWT.NONE);
			
			composite.setLayout(new GridLayout());
			
			Label label = new Label(composite, SWT.NONE);
			label.setText("API");
			Text text = new Text(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)text.getLayoutData()).widthHint = 500;
			((GridData)text.getLayoutData()).heightHint = 200;
			text.setText(api);

			label = new Label(composite, SWT.NONE);
			label.setText("SQL");
			text = new Text(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)text.getLayoutData()).widthHint = 500;
			((GridData)text.getLayoutData()).heightHint = 200;
			text.setText(sql);
			
			label = new Label(composite, SWT.NONE);
			label.setText("JSON");
			text = new Text(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)text.getLayoutData()).widthHint = 500;
			((GridData)text.getLayoutData()).heightHint = 200;
			text.setText(json);
			
			setControl(composite);
		}
	}
}
