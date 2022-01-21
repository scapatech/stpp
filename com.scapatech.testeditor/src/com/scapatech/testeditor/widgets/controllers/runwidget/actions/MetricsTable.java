package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.TimersTree;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class MetricsTable extends TableAdapter
{
	TimersTree timersTree;
	TreebleColumn[] columns;
	
	public MetricsTable(Composite parent, TimersTree timersTree)
	{
		super(parent, false);
		
		this.timersTree = timersTree;
		
		configure();
	}
	
	public TreebleColumn[] getColumns()
	{
		if (columns == null || columns.length == 0)
		{
			if (timersTree == null)
				columns = new TreebleColumn[0];
			else
			{
				columns = new TreebleColumn[timersTree.getMetrics().aggregations.length + 1];
				
				try
				{
					columns[0] = new TreebleColumn("", TreebleColumn.EXPAND_AUTO, true);
					
					for (int i=1; i<columns.length; i++)
						columns[i] = new TreebleColumn(timersTree.getMetrics().aggregations[i-1].name, TreebleColumn.EXPAND_NONE, true);
				}
				catch (Throwable t)
				{
					columns = new TreebleColumn[0];
				}
			}
		}
		
		return columns;
	}

	public Object[] getElements(Object inputObject)
	{
		if (timersTree == null)
			return new Object[0];
		else
			return timersTree.getMetrics().metrics;
	}
	
	public String getStringValue(Object element, int column)
	{
		return column == 0 ? ((StppdbMetric)element).name : "";
	}
	
	public int getColumnType(Object element, int column)
	{
		if (column == 0)
			return Treeble.LABEL;
		else if (((StppdbMetric)element).id.equalsIgnoreCase("agents") || ((StppdbMetric)element).id.equalsIgnoreCase("iterations") || ((StppdbMetric)element).id.equalsIgnoreCase("iterations_failed"))
			return column == 1 ? Treeble.BOOLEAN : Treeble.LABEL;
		else
			return column != 1 ? Treeble.BOOLEAN : Treeble.LABEL;
	}
	
	public Image getColumnImage(Object element, int column)
	{
		if (column == 0 && timersTree != null)
			return getMetricImage(((StppdbMetric)element).id);
		else
			return super.getColumnImage(element, column);
	}
	
	public Image getMetricImage(String metricId)
	{
		String imageId = null;
		
		if (metricId.equalsIgnoreCase("agents"))
			imageId = TestEditorImageManager.IMG_AGENT;
		else if (metricId.equalsIgnoreCase("iterations_failed"))
			imageId = TestEditorImageManager.IMG_ITERATION_FAIL;
		else if (metricId.equalsIgnoreCase("iterations"))
			imageId = TestEditorImageManager.IMG_ITERATION;
		else if (metricId.equalsIgnoreCase("response_time"))
			imageId = TestEditorImageManager.IMG_TIMER;
		else if (metricId.equalsIgnoreCase("wait_time"))
			imageId = TestEditorImageManager.IMG_SLEEP;
		else if (metricId.equalsIgnoreCase("api_fails"))
			imageId = TestEditorImageManager.IMG_API_FAIL;
		else if (metricId.equalsIgnoreCase("start_concurrency"))
			imageId = TestEditorImageManager.IMG_START_CONCURRENCY;
		else if (metricId.equalsIgnoreCase("finish_concurrency"))
			imageId = TestEditorImageManager.IMG_FINISH_CONCURRENCY;
		
		return imageId == null ? null : TestEditorImageManager.INSTANCE.getImage(imageId);		
	}

	public Boolean getBooleanValue(Object element, int column)
	{
		return new Boolean(((StppdbMetric)element).selectedAggregations[column-1]);
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue)
	{
		((StppdbMetric)element).selectedAggregations[column-1] = newValue.booleanValue();
	}
	
	/*
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length; i++)
			for (int j=0; j<metrics.length; j++)
				metrics[j].setCheckedAggregationIds(sections[i].getArray(metrics[j].id));
		
		refresh();
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
		{
			for (int j=0; j<metrics.length; j++)
				sections[i].put(metrics[j].id, metrics[j].getCheckedAggregationIds());
		}
	}
	
	public String [] getMetricIds()
	{
		String [] result = new String[0];
		
		if (metrics != null)
		{
			result = new String[metrics.length];
			
			for (int i=0; i<result.length; i++)
				result[i] = metrics[i].id;
		}
		
		return result;
	}
	
	public String [] getMetricAggregationIds(String metricId)
	{
		String [] result = null;
		
		if (metrics != null)
			for (int i=0; i<metrics.length && result == null; i++)
				if (metricId.equalsIgnoreCase(metrics[i].id))
					result = metrics[i].getCheckedAggregationIds();
		
		return result == null ? new String[0] : result;
	}
	*/
}
