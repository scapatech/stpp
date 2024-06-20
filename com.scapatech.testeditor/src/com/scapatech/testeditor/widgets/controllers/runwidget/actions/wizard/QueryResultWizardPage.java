package com.scapatech.testeditor.widgets.controllers.runwidget.actions.wizard;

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
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class QueryResultWizardPage extends WizardPage
{
	String sql;
	StppdbResultSet rs;
	
	public QueryResultWizardPage(String pageName, String title, String description, String sql, StppdbResultSet rs)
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
		if (rs != null)
			try
			{
				TreebleColumn [] columns = new TreebleColumn[rs.getColumnCount()];
				
				for (int i=0; i<columns.length; i++)
					columns[i] = new TreebleColumn(rs.getColumnName(i), TreebleColumn.EXPAND_USER, true);
				
				return columns;
			}
			catch(SCException ignore){}

		return new TreebleColumn[0];
	}

	public Object[] getElements(Object inputObject)
	{
		if (rs != null)
			try
			{
				Integer [] rows = new Integer[rs.getRowCount()];
				
				for (int i=0; i<rows.length; i++)
					rows[i] = new Integer(i);
				
				return rows;
			}
			catch(SCException ignore){}

		return new Integer[0];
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
