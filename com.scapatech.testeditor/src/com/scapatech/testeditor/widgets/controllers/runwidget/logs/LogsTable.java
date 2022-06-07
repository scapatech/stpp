package com.scapatech.testeditor.widgets.controllers.runwidget.logs;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.RunQueryTable;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTitlesAction;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class LogsTable extends RunQueryTable implements IShowTitles
{
	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy - HH:mm:ss:SSS");
	public static final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss SSS");
	
	static final String SHOW_TITLES = "show_titles";
	
	boolean showTitles = false;

	RunWidget parentRunWidget;
	
	int maxRows;

	public LogsTable(Composite parent, RunWidget runWidget)
	{
		super(parent);
		parentRunWidget = runWidget;
		
		getTableViewer().getTable().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
	}
	
	public String getQueryName()
	{
		return "Logs";
	}
	
	public void setRun(CtmRun run)
	{
		super.setRun(run);
	}
	
	public void scapaJapiRefresh(boolean force) throws ScapaJapiException
	{
		IFilters filters;
		
		getTableViewer().getTable().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		if (run != null && (filters = parentRunWidget.getFilters()) != null && (filters.getFilterSectionTypeIds(true).length == 0 || filters.getFilterComponentIds().length == 0 || filters.getFilterLogLevelIds().length == 0))
		{
			resultSet = new StppdbResultSet("");
			configure();
			refreshed = true;
		}
		else
			super.scapaJapiRefresh();
	}

	public String getSQL() 
	{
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
					if (parentRunWidget.getRun().helper.getSectionTypeName(sectionTypesIds[i]).equals("Script"))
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
				int segStartTime = run.helper.getSegmentStartTime(segments[i]);
				int segFinishTime = run.helper.getSegmentFinishTime(segments[i]);
				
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
					int segStartTime = run.helper.getSegmentStartTime(componentSegments[j]);
					int segFinishTime = run.helper.getSegmentFinishTime(componentSegments[j]);
					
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
		sql.append("\tRunGuid=" + getRunGuid() + "\n");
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
	    
		return sql.toString();
	}
	
	public TreebleColumn[] getColumns()
	{
		TreebleColumn[] columns = new TreebleColumn[6];

		columns[0] = new TreebleColumn(showTitles?"Type":"",		TreebleColumn.EXPAND_NONE, true);
		columns[1] = new TreebleColumn(showTitles?"Section and Timestamp":"",	TreebleColumn.EXPAND_NONE, true);
		//columns[2] = new TreebleColumn(showTitles?"Section":"",		TreebleColumn.EXPAND_NONE, true);
		columns[2] = new TreebleColumn(showTitles?"Component":"",	TreebleColumn.EXPAND_NONE, true);
		columns[3] = new TreebleColumn(showTitles?"Agent":"",		TreebleColumn.EXPAND_NONE, true);
		columns[4] = new TreebleColumn(showTitles?"Iteration":"",	TreebleColumn.EXPAND_NONE, true);
		columns[5] = new TreebleColumn(showTitles?"Log Message":"",	TreebleColumn.EXPAND_NONE, true);
		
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
				//int row = ((Integer)element).intValue(); 
				int row = getRowFromIndex((Integer)element);

				switch (column)
				{
				case 0:
					return "";
				case 1:
				{
					SimpleDateFormat fmt = run.sameDay() ? timeFormat : dateFormat;
					return fmt.format(new Date(run.getStartTime() + resultSet.getCellAsInt(row, column)));
				}
				//case 2:
				//	return showTitles ? run.helper.getSectionName(resultSet.getCellAsInt(row, column)) : "";
				case 2:
					return run.helper.getComponentName(resultSet.getCellAsInt(row, column+1));
				case 3:
				case 4:
				case 5:
					return resultSet.getCellAsString(row, column + 1);
				default:
					return resultSet.getCellAsString(row, column + 1);
				}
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
			if (column == 0)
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
			else if (column == 1)
			{
				try
				{
					int sectionId = run.helper.getSectionTypeId(resultSet.getCellAsInt(getRowFromIndex((Integer)element), 2));
					
					if (sectionId > 0 && sectionId < 4)
						return TestEditorImageManager.INSTANCE.getImage(sectionId == 2 ? TestEditorImageManager.IMG_LOOP : (sectionId == 1 ? TestEditorImageManager.IMG_INITIALISE : TestEditorImageManager.IMG_FINALISE));
				}
				catch (Throwable ignore){}
			}
		}
		
		return super.getColumnImage(element, column);
	}
	
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		String key = null;
		
		if (columnIndex == 2)
			key = TestEditorImageManager.IMG_COMPONENT;
		else if (columnIndex == 3)
			key = TestEditorImageManager.IMG_AGENT;
		else if (columnIndex == 4)
			key = TestEditorImageManager.IMG_ITERATION;

		return key != null ? TestEditorImageManager.INSTANCE.getImage(key) : super.getColumnHeaderImage(columnIndex);
	}
	
	public String getColumnToolTipText(int columnIndex)
	{
		switch (columnIndex)
		{
		case 0:
			return "Type - The log record type - Information, Warning or Error";
		case 1:
			return "Timestamp - The time at which the log record was created";
		case 2:
			return "Component - The Component to which the logging user belongs";
		case 3:
			return "Agent - The identifying index of the logging user within their Component";
		case 4:
			return "Iteration - The iteration count of the Section the logging user was in";
		case 5:
			return "Message - The text message logged by the user";
		}
		
		return super.getColumnToolTipText(columnIndex);
	}
	
	
	public Image getSelectionImage()
	{
		return getColumnImage((Integer)getSelectedObject(), 0);
	}
	
	public String getSelectionLabel()
	{
		Integer selected = (Integer)getSelectedObject();
		
		String sectionName = "";
		
		try
		{
			sectionName = run.helper.getSectionName(resultSet.getCellAsInt(getRowFromIndex(selected), 2)) + " - "; 
		}
		catch (SCException ignore){}
		
		return	 sectionName + getStringValue(selected, 1)
				 + " - Component: '" + getStringValue(selected, 2) + "', Agent: " + getStringValue(selected, 3) + ", Iteration: " + getStringValue(selected, 4);
	}
	
	public String getSelectionDetail()
	{
		return getStringValue((Integer)getSelectedObject(), 5); 
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ShowTitlesAction(this));
		super.fillContributionManager(manager);
	}
	
	public boolean getShowTitles()
	{
		return showTitles;
	}
	
	public void setShowTitles(boolean showTitles)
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