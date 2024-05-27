package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.MetricsTable;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.Utilities;

public class TimersColumns
{
	TimersColumn [] columns;
	
	public int contextColumnsCount = 0;
	public int nameColumnIndex = -1;
	public int startColumnIndex = -1;
	public int durationColumnIndex = -1;
	
	public TimersColumns(boolean periodic, boolean segmented, StppdbMetrics timerMetrics, StppdbMetrics systemMetrics)
	{
		ArrayList<TimersColumn> cols = new ArrayList<TimersColumn>();
		StppdbMetric metric;
		String [] aggs;
		boolean cnt = false;
		boolean showingTimers = false;
		boolean showingSystem = false;
		boolean createIterationsColumn = false;
		boolean createFailedIterationsColumn = false;
		boolean createAgentsColumn = false;
		
		nameColumnIndex = cols.size();
		cols.add(new TimersColumn(null, null, null));
		contextColumnsCount++;
		
		if (!periodic)
		{
			startColumnIndex = cols.size();
			cols.add(new TimersColumn("Start", (segmented ? "Segment/" : "") + "Section Start-Time", null/*TestEditorImageManager.IMG_MARK_START*/));
			contextColumnsCount++;
			
			durationColumnIndex = cols.size();
			cols.add(new TimersColumn("Duration", (segmented ? "Segment/" : "") + "Section Duration", null));
			contextColumnsCount++;
		}
		
		if (timerMetrics != null)
		{
			for (int i=0; i<timerMetrics.metrics.length; i++)
			{
				metric = timerMetrics.metrics[i];
				aggs = metric.getCheckedAggregationIds();
				
				for (int j=0; j<aggs.length; j++)
				{
					cnt = aggs[j].equalsIgnoreCase(StppdbMetrics.AGG_CNT_ID);
				
					if (metric.id.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID) && cnt)
						createIterationsColumn = true;
					else if (metric.id.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID) && cnt)
						createFailedIterationsColumn = true;
					else if (metric.id.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID) && cnt)
						createAgentsColumn = true;
					else
						cols.add(new MetricColumn(metric.name, metric.id, aggs[j], metric.description));
					
					if (!showingTimers)
						showingTimers = true;
				}
			}
		}
		
		if (systemMetrics != null)
		{
			for (int i=0; i<systemMetrics.metrics.length; i++)
			{
				metric = systemMetrics.metrics[i];
				aggs = metric.getCheckedAggregationIds();
				
				for (int j=0; j<aggs.length; j++)
				{
					cnt = aggs[j].equalsIgnoreCase(StppdbMetrics.AGG_CNT_ID);
				
					if (metric.id.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID) && cnt)
						createIterationsColumn = true;
					else if (metric.id.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID) && cnt)
						createAgentsColumn = true;
					else
						cols.add(new MetricColumn(metric.name, metric.id, aggs[j], metric.description));
					
					if (!showingSystem)
						showingSystem = true;
				}
			}
		}
		
		if (createIterationsColumn)
			cols.add(new MetricColumn(StppdbMetrics.MET_ITRNS_NAME, StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID, StppdbMetrics.MET_ITRNS_DESC));
		if (createFailedIterationsColumn)
			cols.add(new MetricColumn(StppdbMetrics.MET_ITRNS_FAIL_NAME, StppdbMetrics.MET_ITRNS_FAIL_ID, StppdbMetrics.AGG_CNT_ID, StppdbMetrics.MET_ITRNS_FAIL_DESC));
		if (createAgentsColumn)
			cols.add(new MetricColumn(StppdbMetrics.MET_AGNTS_NAME, StppdbMetrics.MET_AGNTS_ID, StppdbMetrics.AGG_CNT_ID, StppdbMetrics.MET_AGNTS_DESC));
		
		TimersColumn nameCol = cols.get(nameColumnIndex);
		if (nameCol != null)
		{
			String containerDesc = " in " + (periodic ? "Periods" : (segmented ? "Segments" : "Sections"));
			
			if (showingTimers && showingSystem)
			{
				nameCol.name = "Timers and System-Metrics" + containerDesc;
				nameCol.desc = "For all Components, users generate 'Timer' values (timings) at runtime. For some Components they may also collect 'System Metric' values, i.e. data from 3rd-party, external systems.";
			}
			else if (showingTimers)
			{
				nameCol.name = "Timers" + containerDesc;
				nameCol.desc = "Every Component has 3 fundamental 'Timers' (which are its Initialisation, Main Loop, and Finalisation API sequences), within which Components can further define their own, custom 'Sub-Sequence-Timers'";
			}
			else if (showingSystem)
			{
				nameCol.name = "System-Metrics" + containerDesc;
				nameCol.desc = "Components can collect (periodically sample) numerical data from arbitrary 3rd-party systems. Each system's data is structured as a collection of 'System-Metrics'";
			}
		}
		
		columns = cols.toArray(new TimersColumn[cols.size()]);
	}

	public TreebleColumn[] getTreebleColumns(boolean showTitles)
	{
		TreebleColumn [] tcs = new TreebleColumn[columns.length];
		for (int i=0; i<tcs.length; i++)
			tcs[i] = new TreebleColumn(columns[i].getText(showTitles), i==0?TreebleColumn.EXPAND_AUTO:TreebleColumn.EXPAND_NONE, true);
		
		return tcs;
	}
	
	public int getColumnsCount()
	{
		return columns.length;
	}
	
	public int getColumnIndex(String metricId, String aggregationId)
	{
		for (int i=contextColumnsCount; i<columns.length; i++)
			if (columns[i] instanceof MetricColumn)
				if (((MetricColumn)columns[i]).metricId.equalsIgnoreCase(metricId) && ((MetricColumn)columns[i]).aggregationId.equalsIgnoreCase(aggregationId))
					return i;
		return -1;
	}
	
	public String getHeaderTooltip(int columnIndex)
	{
		return columns[columnIndex].getTooltip();
	}
	
	public Image getHeaderImage(int columnIndex)
	{
		return columns[columnIndex].getImage();
	}
	
	public String getMetricId(int columnIndex)
	{
		return isMetricColumn(columnIndex) ? ((MetricColumn)columns[columnIndex]).metricId : "";
	}
	
	public String getAggregationId(int columnIndex)
	{
		return isMetricColumn(columnIndex) ? ((MetricColumn)columns[columnIndex]).aggregationId : "";
	}

	public int getTimingsDataColumn(int columnIndex)
	{
		return isMetricColumn(columnIndex) ? ((MetricColumn)columns[columnIndex]).timingsDataCol : -1;
	}
	
	public int getSystemDataColumn(int columnIndex)
	{
		return isMetricColumn(columnIndex) ? ((MetricColumn)columns[columnIndex]).systemDataCol : -1;
	}
	
	public void setTimingsDataColumn(int dataColumn, String metricId, String aggregationId)
	{
		int index = getColumnIndex(metricId, aggregationId);
		if (index >=0)
			((MetricColumn)columns[index]).timingsDataCol = dataColumn;
	}

	public void setSystemDataColumn(int dataColumn, String metricId, String aggregationId)
	{
		int index = getColumnIndex(metricId, aggregationId);
		if (index >=0)
			((MetricColumn)columns[index]).systemDataCol = dataColumn;
	}
	
	private boolean isMetricColumn(int columnIndex)
	{
		return columnIndex >= contextColumnsCount && columnIndex < columns.length;
	}
}

class TimersColumn
{
	String name;
	String desc;
	String imageId;
	
	public TimersColumn(String name, String desc, String imageId)
	{
		this.name = name;
		this.desc = desc;
		this.imageId = imageId;
	}

	public String getText(boolean showTitle)
	{
		return name == null ? "" : name;
	}
	
	public String getTooltip()
	{
		return desc;
	}
	
	public Image getImage()
	{
		return imageId == null ? null : TestEditorImageManager.INSTANCE.getImage(imageId);
	}
}

class MetricColumn extends TimersColumn
{
	String metricId;
	String aggregationId;
	
	int timingsDataCol = -1;
	int systemDataCol = -1;
	
	public MetricColumn(String metricName, String metricId, String aggregationId, String desc)
	{
		super(metricName, desc, null);
		
		this.metricId = metricId;
		this.aggregationId = aggregationId;
	}
	
	public String getText(boolean showTitle)
	{
		return (showTitle && !Utilities.isBlank(name) ? name + " " : "") + (aggregationId.equals(StppdbMetrics.AGG_CNT_ID) ? "" : aggregationId);
	}
	
	public String getTooltip()
	{
		if (aggregationId.equalsIgnoreCase(StppdbMetrics.AGG_CNT_ID))
		{
			if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
			{
				if (timingsDataCol >= 0 && systemDataCol >= 0)
				{
					return name + " (or Samples) - " + desc + " (or sampled the metric)"; 
				}
				else if (systemDataCol >= 0)
				{
					return "Samples - The number of times the users have sampled the metric";
				}
			}
			else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID))
			{
				if (timingsDataCol >= 0 && systemDataCol >= 0)
				{
					return name + " - " + desc + " (or sampled the metric)"; 
				}
				else if (systemDataCol >= 0)
				{
					return name + " - The number of distinct users that have sampled the metric";
				}
			}
		}
		
		return name + " - " + desc;
	}
	
	public Image getImage()
	{
		return metricId.equalsIgnoreCase(StppdbSystemMetrics.MET_SYSTEM_ID) ? TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SYSTEM) : MetricsTable.getMetricImage(metricId);
	}
}