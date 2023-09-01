package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.TimersTree;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.json.JSONArray;
import com.scapatech.utils.logger.LogStack;

public class ShowTableWorkingsAction extends Action
{
	TimersTree timersTree;
	String api = "";
	String sql = "";
	String json = "";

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
			ScapaJapiDatabaseQueryResult reportQuery = null;
			
			if (useConch)
			{
				timersTree.getRunWidget().getRun().getCtmControllers().requestConch(logStack.methodDesc());
				gotConch = true;
			}
			
			api = timersTree.getTimingsApiDesc();
			
			try
			{
				reportQuery = timersTree.doTimingsReportQuery(logStack, null);
				sql = reportQuery.getFormattedResultSet("sql");
			}
			catch (Exception e)
			{
				sql = "Failed to get Timers SQL - " + Utilities.describeThrowable(e);
			}
			
			CtmRun.destroyQueryResult(logStack.methodDesc(), reportQuery);
			
			json = new JSONArray(timersTree.getTimersModel().getResultSet().getJSONResultSet()).toString(4);
			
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
		BigTextPage apiPage;
		BigTextPage sqlPage;
		BigTextPage jsonPage;
		
		public void addPages()
		{
			super.addPages();
			
			setWindowTitle("Timers Table - Workings");
			
			apiPage = new BigTextPage("api", "1. API", "The Scapa Console issues a Scapa API call against the Scapa Controller.", api);
			addPage(apiPage);

			sqlPage = new BigTextPage("sql", "2. SQL", "The Scapa Controller services the Scapa API Call by generating a SQL query and executing it against the specified Snapshot database.", sql);
			addPage(sqlPage);

			jsonPage = new BigTextPage("json", "3. JSON", "The Scapa Console uses the Scapa API to fetch the query result-set in JSON format.", json);
			addPage(jsonPage);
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
}
