package com.scapatech.testeditor.widgets.controllers.runwidget.logs;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IRunQueryTreeble;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowSQL;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowSQLAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTitlesAction;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.logger.LogStack;

public class LogsTable extends TableAdapter implements IRunQueryTreeble, IShowSQL, IShowTitles
{
	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy - HH:mm:ss:SSS");
	public static final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss SSS");
	
	static int LOGLEVEL_RS_COL	= 0;
	static int TIMESTAMP_RS_COL	= 1;
	static int SECTION_RS_COL	= 2;
	static int COMPONENT_RS_COL	= 3;
	static int AGENT_RS_COL		= 4;
	static int ITERATION_RS_COL	= 5;
	static int MSG_RS_COL		= 6;

	static int TYPE_TABLE_COL		= 0;
	static int TIMESTAMP_TABLE_COL	= 1;
	static int COMPONENT_TABLE_COL	= 2;
	static int AGENT_TABLE_COL		= 3;
	static int ITERATION_TABLE_COL	= 4;
	static int MSG_TABLE_COL		= 5;
	static int SCRIPT_TABLE_COL		= -1;
	
	static final String SHOW_TITLES = "show_titles";
	
	boolean showTitles = false;
	
	protected StppdbResultSet resultSet;
	protected boolean refreshed = false;
	protected CtmRun run;
	
	Object [] cachedElements;
	
	protected int rowCount;

	RunWidget parentRunWidget;
	
	int maxRows;
	
	boolean showScripts = false;

	public LogsTable(Composite parent, RunWidget runWidget)
	{
		super(parent);
		
		parentRunWidget = runWidget;
		
		getTableViewer().getTable().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		enablePopupMenu();
	}
	
	public Object[] getElements(Object inputObject) 
	{
		if (cachedElements == null)
		{
			cachedElements = new Integer[0];
	
			if (resultSet != null)
				try
				{
					cachedElements = new Integer[resultSet.getRowCount()];
					
					for (int i=0; i<cachedElements.length; i++)
						cachedElements[i] = new Integer(i);
				}
				catch (Throwable t)
				{
					t.printStackTrace();
				}
			
			rowCount = cachedElements.length;
		}

		return cachedElements;
	}

	
	public void setRun(CtmRun run)
	{
		this.run = run;
	}
	
	public boolean isRefreshed()
	{
		return refreshed;
	}
	
	public void markRefreshed(boolean refreshed)
	{
		this.refreshed = refreshed;
	}
	
	public void scapaJapiRefresh(LogStack logStack, boolean force) throws ScapaJapiException
	{
		logStack.startMethod(this, ".scapaJapiRefresh(" + (force?"force":"") + ")");
		
		Color c = parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND;
		if (!c.equals(getTableViewer().getTable().getBackground()))
			getTableViewer().getTable().setBackground(c);

		try
		{
			boolean reconfigure = false;	// Reconfigure means recreating the table from scratch, including recreating and re-laying-out the columns.
			
			boolean wasEmpty = resultSet == null || resultSet.getRowCount() == 0;
			
			if (run != null)
			{
				IFilters filters = parentRunWidget.getFilters();
				
				reconfigure = showScripts != (showScripts = run.helper.getScriptsCount() > 0);	// Reconfigure if switching between showing and not-showing the Script column
	
				if (filters != null && (filters.getFilterSectionTypeIds(true).length == 0 || filters.getFilterComponentIds().length == 0 || filters.getFilterLogLevelIds().length == 0))
					resultSet = new StppdbResultSet("");
				else
					resultSet = run.stppdbQuery(logStack, null, getSQL(logStack), getSQLName());
			}
			else
				resultSet = new StppdbResultSet("");
			
			if (!reconfigure)
				reconfigure = resultSet.getRowCount() == 0 != wasEmpty;		// Reconfigure if switching between showing and not-showing any log records

			cachedElements = null;
			
			if (reconfigure)
				configure();
			else
			{
				getViewer().refresh();
				refreshed = true;
			}
		}
		catch (SCException e)
		{
			throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + resultSet.getClass().getSimpleName(), e);
		}
		
		logStack.finishMethod();
	}

	public String getQueryName()
	{
		return "Logs";
	}

	public String getSQLName()
	{
		return getQueryName();
	}
	
	public String getJSON(LogStack logStack)
	{
		return "";
	}
	
	public String getJSONName()
	{
		return getQueryName() + " JSON Resultset";
	}

	public String getSQL(LogStack logStack) 
	{
		logStack.startMethod(this, "getSQL()");
		
		StringBuffer sql = new StringBuffer();
		
		StringBuffer sectionsClause = new StringBuffer();
		StringBuffer logLevelsClause = new StringBuffer();
		StringBuffer logsStringClause = new StringBuffer();
		StringBuffer componentsClause = new StringBuffer();
		StringBuffer agentsClause = new StringBuffer();
		StringBuffer iterationsClause = new StringBuffer();
		StringBuffer segmentsClause = new StringBuffer();
		StringBuffer timeWindowClause = new StringBuffer();
		
		maxRows = 0;
		
		IFilters filters = parentRunWidget.getFilters();
		
		if (filters != null)
		{
			int [] sectionTypesIds = filters.getFilterSectionTypeIds(false);
			
			if (sectionTypesIds != null && sectionTypesIds.length > 0)
			{
				sectionsClause.append("\tAND\n\t(\n");
				
				for (int i=0; i<sectionTypesIds.length; i++)
				{
					if (parentRunWidget.getRun().helper.getSectionTypeName(logStack, sectionTypesIds[i]).equals("Script"))
					{
						int [] scriptIds = filters.getFilterScriptIds();
						
						if (scriptIds.length > 0)
							sectionsClause.append("\t\t" + ((i==0)?"":"OR\n\t\t") + "Section IN (" + Reports.serialiseFilters(scriptIds) + ")\n");
					}
					else
						sectionsClause.append("\t\t" + ((i==0)?"":"OR\n\t\t") + "SectionTypeId=" + sectionTypesIds[i] + "\n");
				}
				
				sectionsClause.append("\t)\n");
			}

			int [] logLevels = filters.getFilterLogLevelIds();
			
			if (logLevels != null && logLevels.length > 0)
			{
				sectionsClause.append("\tAND\n\t(\n");
				
				for (int i=0; i<logLevels.length; i++)
					logLevelsClause.append("\t\t" + ((i==0)?"":"OR\n\t\t") + "LogLevelId=" + logLevels[i] + "\n");
				
				logLevelsClause.append("\t)\n");
			}
			
			String logsString = filters.getFilterLogString();
			
			if (logsString != null && !logsString.equals(""))
			{
				logsStringClause.append("\tAND\n\t(\n");
				logsStringClause.append("\t\tLogs.Message LIKE '%" + logsString + "%'\n");
				logsStringClause.append("\t)\n");
			}
			
			maxRows = filters.getFilterMaxLogs();

			int [] components = filters.getFilterComponentIds();
			
			if (components != null && components.length > 0)
			{
				componentsClause.append("\tAND\n\t(\n");
				
				for (int i=0; i<components.length; i++)
				{
					componentsClause.append((i==0)?"":"\t\tOR\n");
					componentsClause.append("\t\tComponents.ComponentId=" + components[i] + "\n");
				}
				
				componentsClause.append("\t)\n");
			}
			
			int [] agents = filters.getFilterAgentIds();
			
			if (agents != null && agents.length > 0)
			{
				agentsClause.append("\tAND\n\t(\n");
				
				for (int i=0; i<agents.length; i++)
				{
					agentsClause.append((i==0)?"":"\t\tOR\n");
					agentsClause.append("\t\tAgentId=" + agents[i] + "\n");
				}
				
				agentsClause.append("\t)\n");
			}

			int [] iterations = filters.getFilterIterations();
			
			if (iterations != null && iterations.length > 0)
			{
				iterationsClause.append("\tAND\n\t(\n");
				
				for (int i=0; i<iterations.length; i++)
				{
					iterationsClause.append((i==0)?"":"\t\tOR\n");
					iterationsClause.append("\t\tIteration=" + iterations[i] + "\n");
				}
				
				iterationsClause.append("\t)\n");
			}

			boolean started = false;
			
			int [] segments = filters.getFilterTestSegmentIds();
			
			for (int i=0; i<segments.length; i++)
			{
				int segStartTime = run.helper.getSegmentStartTime(logStack, segments[i]);
				int segFinishTime = run.helper.getSegmentFinishTime(logStack, segments[i]);
				
				if (segStartTime > 0)
				{
					segmentsClause.append("\t\t" + ((!started)?"":"OR\n"));
					if (segFinishTime > 0)
						segmentsClause.append((started?"\t\t":"") + "(\n\t");
					segmentsClause.append("\t\tLogs.Timestamp>=" + segStartTime + "\n");
					if (segFinishTime > 0)
						segmentsClause.append("\t\t\tAND\n\t\t\tLogs.Timestamp<=" + segFinishTime + "\n\t\t)\n");
					
					started = true;
				}
			}
			
			for (int i=0; i<components.length; i++)
			{
				int [] componentSegments = filters.getFilterComponentSegmentIds(components[i]);
				
				for (int j=0; j<componentSegments.length; j++)
				{
					int segStartTime = run.helper.getSegmentStartTime(logStack, componentSegments[j]);
					int segFinishTime = run.helper.getSegmentFinishTime(logStack, componentSegments[j]);
					
					if (segStartTime > 0)
					{
						segmentsClause.append("\t\t" + ((!started)?"":"OR\n"));
						segmentsClause.append("\t\t(\n");
						segmentsClause.append("\t\t\tComponents.ComponentId=" + components[i] + "\n");
						segmentsClause.append("\t\t\tAND\n");
						segmentsClause.append("\t\t\tLogs.Timestamp>=" + segStartTime + "\n");
						if (segFinishTime > 0)
							segmentsClause.append("\t\t\tAND\n\t\t\tLogs.Timestamp<=" + segFinishTime + "\n");
						segmentsClause.append("\t\t)\n");
						
						started = true;
					}
				}
			}
			
			if(segmentsClause.length() > 0)
			{
				segmentsClause.insert(0, "\tAND\n\t(\n");
				segmentsClause.append("\t)\n");
			}
		}
		
		double [] timeWindow = parentRunWidget.getTimeWindow();
		
		if (timeWindow != null && timeWindow.length == 2)
		{
			timeWindowClause.append("\tAND\n\t(\n");
			
			timeWindowClause.append("\t\tRuns.StartTime + Logs.Timestamp >= " + timeWindow[0] + "\n");
			timeWindowClause.append("\t\tAND\n");
			timeWindowClause.append("\t\tRuns.StartTime + Logs.Timestamp <= " + timeWindow[1] + "\n");
			timeWindowClause.append("\t)\n");
		}
		
		sql.append("SELECT\n");
		sql.append("\tLogLevelId,\n");
		sql.append("\tTimestamp,\n");
		sql.append("\tSectionId AS Section,\n");
		sql.append("\tComponentId AS Component,\n");
		sql.append("\tAgentId AS Agent,\n");
		sql.append("\tIteration,\n");
		sql.append("\tMessage\n");
		sql.append("FROM\n");
		sql.append("\tLogs\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId() + "\n");
		sql.append(sectionsClause.toString());
		sql.append(logLevelsClause.toString());
		sql.append(logsStringClause.toString());
		sql.append(componentsClause.toString());
		sql.append(agentsClause.toString());
		sql.append(iterationsClause.toString());
		sql.append(segmentsClause.toString());
		sql.append(timeWindowClause.toString());
		sql.append("ORDER BY\n");
		sql.append("\tTimestamp");
		if (maxRows > 0)
			sql.append(" DESC");
		sql.append(",\n");
		sql.append("\tLogId");
		if (maxRows > 0)
			sql.append(" DESC\nLIMIT " + maxRows);
		
		logStack.finishMethod();
	    
		return sql.toString();
	}
	
	public TreebleColumn[] getColumns()
	{
		TreebleColumn[] columns = new TreebleColumn[showScripts ? 7 : 6];
		
		if (showScripts)
		{
			SCRIPT_TABLE_COL = 3;
			AGENT_TABLE_COL = 4;
			ITERATION_TABLE_COL = 5;
			MSG_TABLE_COL = 6;
		}
		else
		{
			SCRIPT_TABLE_COL = -1;
			AGENT_TABLE_COL = 3;
			ITERATION_TABLE_COL = 4;
			MSG_TABLE_COL = 5;
		}

		columns[TYPE_TABLE_COL]			= new TreebleColumn(showTitles?"Type":"",					TreebleColumn.EXPAND_USER, false, 25);
		columns[TIMESTAMP_TABLE_COL]	= new TreebleColumn(showTitles?"Section and Timestamp":"",	TreebleColumn.EXPAND_USER, false, run == null || run.sameDay() ? 125 : 215);
		columns[COMPONENT_TABLE_COL]	= new TreebleColumn(showTitles?"Component":"",				TreebleColumn.EXPAND_NONE, true);
		if (showScripts)
			columns[SCRIPT_TABLE_COL]	= new TreebleColumn(showTitles?"Script":"",					TreebleColumn.EXPAND_NONE, true);
		columns[AGENT_TABLE_COL]		= new TreebleColumn(showTitles?"Agent":"",					TreebleColumn.EXPAND_USER, false, 55);
		columns[ITERATION_TABLE_COL]	= new TreebleColumn(showTitles?"Iteration":"",				TreebleColumn.EXPAND_USER, false, 55);
		columns[MSG_TABLE_COL]			= new TreebleColumn(showTitles?"Log Message":"",			TreebleColumn.EXPAND_NONE, false);
		
		return columns;			
	}
	
	private int getRowFromIndex(Object element)
	{
		if (maxRows == 0)
			return ((Integer)element).intValue();
		else
			return (rowCount - 1) - ((Integer)element).intValue();
	}
	
	public String getStringValue(Object element, int column)
	{
		if (resultSet != null)
			try
			{
				int row = getRowFromIndex((Integer)element);

				if (column == TYPE_TABLE_COL)
					return "";
				else if (column == TIMESTAMP_TABLE_COL)
					return (run.sameDay() ? timeFormat : dateFormat).format(new Date(run.getStartTime() + resultSet.getCellAsInt(row, TIMESTAMP_RS_COL)));
				else if (column == COMPONENT_TABLE_COL)
					return run.helper.getComponentName(getStringValueLogStack, resultSet.getCellAsInt(row, COMPONENT_RS_COL));
				else if (showScripts && column == SCRIPT_TABLE_COL)
				{
					int sectionId = resultSet.getCellAsInt(row, SECTION_RS_COL);
					
					if (run.helper.getScriptParent(getStringValueLogStack, sectionId) > 0)
						return run.helper.getSectionName(getStringValueLogStack, sectionId);
					else
						return TestEditorPlugin.getString("GENERIC_TYPE_NONE");
				}
				else if (column == AGENT_TABLE_COL)
					return resultSet.getCell(row, AGENT_RS_COL); 
				else if (column == ITERATION_TABLE_COL)
					return resultSet.getCell(row, ITERATION_RS_COL); 
				else if (column == MSG_TABLE_COL)
					return resultSet.getCellAsString(row, MSG_RS_COL);
			}
			catch (Throwable t)
			{
				System.err.println(t.getClass().getSimpleName() + " - " + t.getMessage());
			}
		
		return super.getStringValue(element, column);
	}
	
	public Image getColumnImage(Object element, int column)
	{
		if (resultSet != null)
		{
			if (column == TYPE_TABLE_COL)
			{	
				int type = 1;
				try
				{
					//type = resultSet.getCellAsInt(((Integer)element).intValue(), column);
					type = resultSet.getCellAsInt(getRowFromIndex((Integer)element), column);
				}
				catch (Throwable ignore){}
				
				return PlatformUI.getWorkbench().getSharedImages().getImage(type == 3 ? ISharedImages.IMG_OBJS_ERROR_TSK : (type == 2 ? ISharedImages.IMG_OBJS_WARN_TSK : ISharedImages.IMG_OBJS_INFO_TSK));
			}
			else if (column == TIMESTAMP_TABLE_COL)
			{
				try
				{
					
					int sectionId = resultSet.getCellAsInt(getRowFromIndex((Integer)element), 2);
					int parentSectionId = run.helper.getScriptParent(getColumnImagelogStack, sectionId);
					if (parentSectionId > 0)
						sectionId = parentSectionId;
							
					int sectionTypeId = run.helper.getSectionTypeId(getColumnImagelogStack, sectionId);
					
					if (sectionTypeId > 0 && sectionTypeId < 4)
						return TestEditorImageManager.INSTANCE.getImage(sectionTypeId == 2 ? TestEditorImageManager.IMG_LOOP : (sectionTypeId == 1 ? TestEditorImageManager.IMG_INITIALISE : TestEditorImageManager.IMG_FINALISE));
				}
				catch (Throwable ignore){}
			}
		}
		
		return super.getColumnImage(element, column);
	}
	
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		String key = null;
		
		if (columnIndex == COMPONENT_TABLE_COL)
			key = TestEditorImageManager.IMG_COMPONENT;
		else if (columnIndex == SCRIPT_TABLE_COL)
			key = TestEditorImageManager.IMG_SCRIPT2;
		else if (columnIndex == AGENT_TABLE_COL)
			key = TestEditorImageManager.IMG_AGENT;
		else if (columnIndex == ITERATION_TABLE_COL)
			key = TestEditorImageManager.IMG_ITERATION;

		return key != null ? TestEditorImageManager.INSTANCE.getImage(key) : super.getColumnHeaderImage(columnIndex);
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		if (columnIndex == TYPE_TABLE_COL)
			return "Type - The log record type - Information, Warning or Error";
		else if (columnIndex == TIMESTAMP_TABLE_COL)
			return "Timestamp - The time at which the log record was created";
		else if (columnIndex == COMPONENT_TABLE_COL)
			return "Component - The Component to which the logging user belongs";
		else if (showScripts && columnIndex == SCRIPT_TABLE_COL)
			return "Script - The name of the Script being executed by the logging user";
		else if (columnIndex == AGENT_TABLE_COL)
			return "Agent - The identifying index of the logging user within their Component";
		else if (columnIndex == ITERATION_TABLE_COL)
			return "Iteration - The iteration count of the Section the logging user was in";
		else if (columnIndex == MSG_TABLE_COL)
			return "Message - The text message logged by the user";
		
		return super.getColumnToolTipText(columnIndex);
	}
	
	public Image getSelectionImage()
	{
		return getColumnImage((Integer)getSelectedObject(), TYPE_TABLE_COL);
	}
	
	public String getSelectionLabel(LogStack logStack)
	{
		StringBuffer buf = new StringBuffer();
		
		Integer selected = (Integer)getSelectedObject();

		if (selected != null)
		{
			try
			{
				int sectionId = resultSet.getCellAsInt(getRowFromIndex(selected), SECTION_RS_COL);
				int parentSectionId = run.helper.getScriptParent(logStack, sectionId);
				if (parentSectionId > 0)
					sectionId = parentSectionId;
				
				buf.append(run.helper.getSectionName(logStack, sectionId) + " - "); 
			}
			catch (SCException ignore){}
			
			buf.append(getStringValue(selected, 1));
			buf.append(" - Component: '" + getStringValue(selected, COMPONENT_TABLE_COL) + "'");
			if (showScripts)
				buf.append(", Script: '" + getStringValue(selected, SCRIPT_TABLE_COL) + "'");
			buf.append(", Agent: " + getStringValue(selected, AGENT_TABLE_COL));
			buf.append(", Iteration: " + getStringValue(selected, ITERATION_TABLE_COL));
		}
		
		return buf.toString();
	}
	
	public String getSelectionDetail(LogStack logStack)
	{
		return getStringValue((Integer)getSelectedObject(), MSG_TABLE_COL); 
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowTitlesAction("Show Column Titles", this));
		manager.add(new ShowSQLAction(getShell(), this));
	}
	
	public boolean getShowTitles()
	{
		return showTitles;
	}
	
	public void setShowTitles(LogStack logStack, boolean showTitles)
	{
		this.showTitles = showTitles;
		configure();
		getSettings().save();
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
			
		for (int i=0; i<sections.length; i++)
			showTitles = sections[i].getBoolean(SHOW_TITLES);
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length; i++)
			sections[i].put(SHOW_TITLES, showTitles);
	}
}