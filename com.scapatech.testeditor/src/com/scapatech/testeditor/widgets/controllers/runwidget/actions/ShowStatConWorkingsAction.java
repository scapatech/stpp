package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.wizard.Wizard;
import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class ShowStatConWorkingsAction extends Action
{
	StatCon statCon;
	
	boolean showTimers = false;
	boolean showSystem = false;
	
	String timingsSql = "";
	StppdbResultSet timingsResultSet = null;
	String systemSql = "";
	StppdbResultSet systemResultSet = null;
	String html = "";
	
	public ShowStatConWorkingsAction(StatCon statCon)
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
		QueryResultPage timingsPage, systemPage;
		BigTextPage htmlPage;
		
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
					timingsPage = new QueryResultPage("Timings", "" + pageNum++ + ". Fetch Timings Data", "Timings Data is the result of a SQL query issued against the Timings table in the Run's Results-Database.", timingsSql, timingsResultSet);
					addPage(timingsPage);
					
					htmlDesc.append("Timings Data");
				}
				
				if (showSystem)
				{
					systemPage = new QueryResultPage("System", "" + pageNum++ + ". Fetch System Data", "System Data is the result of a SQL query issued against the Samples table in the Run's Results-Database.", systemSql, systemResultSet);
					addPage(systemPage);
					
					if (showTimers)
						htmlDesc.append(" and ");
					
					htmlDesc.append("System Data");
				}
				
				htmlDesc.append((showTimers && showSystem ? " are" : " is") + " embedded (in JSON format) within generated HTML which uses javascript and d3 to present the data graphically.");
				
				htmlPage = new BigTextPage("html", "" + pageNum++ + ". Present Data Graphically", htmlDesc.toString(), html);
				addPage(htmlPage);
			}
			else
				addPage(new BigTextPage("Empty", "No Data", "No data selected for display", "Both 'Timers' and 'System' data are either deactivated/hidden entirely, or\nno specific Timers or System-Metrics are selected for inclusion."));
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
	
	class QueryResultPage extends WizardPage
	{
		String sql;
		StppdbResultSet rs;
		
		protected QueryResultPage(String pageName, String title, String description, String sql, StppdbResultSet rs)
		{
			super(pageName);
			
			setTitle(title);
			setDescription(description);
			
			this.sql = sql;
			this.rs = rs;
		}

		public void createControl(Composite parent)
		{
			SashForm sash = new SashForm(parent, SWT.VERTICAL);
			
			Composite composite = new Composite(sash, SWT.NONE);
			composite.setLayout(new GridLayout());
			((GridLayout)composite.getLayout()).marginWidth = 0;
			((GridLayout)composite.getLayout()).marginHeight = 0;
			
			Label label = new Label(composite, SWT.NONE);
			label.setText("SQL Query");
			
			Text text = new Text(composite, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)text.getLayoutData()).widthHint = 500;
			((GridData)text.getLayoutData()).heightHint = 500;
			text.setText(sql);
			
			composite = new Composite(sash, SWT.NONE);
			composite.setLayout(new GridLayout());
			((GridLayout)composite.getLayout()).marginWidth = 0;
			((GridLayout)composite.getLayout()).marginHeight = 0;

			label = new Label(composite, SWT.NONE);
			label.setText("Query Result (" + getName() + " Data)");

			ResultSetTable table = new ResultSetTable(composite, rs);
			table.setLayoutData(new GridData(GridData.FILL_BOTH));

			setControl(sash);
		}
	}
	
	class ResultSetTable extends TableAdapter
	{
		StppdbResultSet rs;
		
		public ResultSetTable(Composite parent, StppdbResultSet rs) 
		{
			super(parent, false);
			this.rs = rs;
			
			configure();
		}

		public TreebleColumn[] getColumns()
		{
			try
			{
				TreebleColumn [] columns = new TreebleColumn[rs.getColumnCount()];
				
				for (int i=0; i<columns.length; i++)
					columns[i] = new TreebleColumn(rs.getColumnName(i), TreebleColumn.EXPAND_USER, true);
				
				return columns;
			}
			catch(SCException ignore)
			{
				return new TreebleColumn[0];
			}
		}

		@Override
		public Object[] getElements(Object inputObject)
		{
			try
			{
				Integer [] rows = new Integer[rs.getRowCount()];
				
				for (int i=0; i<rows.length; i++)
					rows[i] = new Integer(i);
				
				return rows;
			}
			catch(SCException ignore)
			{
				return new Integer[0];
			}
		}
		
		public String getStringValue(Object element, int column)
		{
			try
			{
				return rs.getCell(((Integer)element).intValue(), column);
			}
			catch(SCException ignore)
			{
				return super.getStringValue(element, column);
			}
		}
	}
}
