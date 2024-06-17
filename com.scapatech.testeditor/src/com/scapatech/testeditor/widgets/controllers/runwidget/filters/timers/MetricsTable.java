package com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers;

import java.util.ArrayList;
import java.util.Hashtable;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.AggregationsWidget;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.logger.LogStack;

public class MetricsTable extends TableAdapter
{
	static final String METRICS = "metrics";

	public static final int BOTH_MODE = 0;
	public static final int TABLE_MODE = 1;
	public static final int GRAPH_MODE = 2;
	
	AggregationsWidget parentMetricAggregationsWidget;
	
	StppdbMetrics metrics;
	
	TreebleColumn[] columns;
	
	Hashtable<Integer, Integer> columnIndex2AggregationIndex = new Hashtable<Integer, Integer>();
	
	int NAME_COL = 0;
	int CNT_AVG_COL = 1;
	int UNITS_COL = -1;
	
	ArrayList<Integer> supportedAggregationIndices = new ArrayList<Integer>();
	
	int mode = BOTH_MODE;	// The table's mode controls whether it applies to the graph view only, the table view only, or both.  
	boolean shared = false;	// If shared is true then the table may switch between modes
	
	boolean isSystem = false;
	
	public MetricsTable(Composite parent, AggregationsWidget parentMetricAggregationsWidget, int mode, boolean shared)
	{
		super(parent, false);
		
		this.parentMetricAggregationsWidget = parentMetricAggregationsWidget;
		this.mode = mode;
		this.shared = shared;
		metrics = parentMetricAggregationsWidget.createMetrics();
		metrics.setToDefaults(mode == MetricsTable.TABLE_MODE);
		
		isSystem = metrics instanceof StppdbSystemMetrics;
		
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_CNT_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_AVG_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_MAX_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_MIN_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_MED_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_VAR_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_SD_IDX));
		supportedAggregationIndices.add(new Integer(StppdbMetrics.AGG_RSD_IDX));
		
		enablePopupMenu();
	}
	
	public void setMode(int mode)
	{
		this.mode = mode;
		settings = null;
		metrics.setToDefaults(mode == TABLE_MODE);
		columns = null;
	}
	
	public int getMode()
	{
		return mode;
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length; i++)
		{	
			String metricsConfig = sections[i].get(METRICS);
			if (metricsConfig != null && !metricsConfig.equals(""))
				metrics.deserialise(metricsConfig);
		}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
			sections[i].put(METRICS, metrics.serialise());
	}
	
	public void updateUI()
	{
		//getTableViewer().getTable().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		configure();
	}
	
	public StppdbMetrics getMetrics()
	{
		return metrics;
	}
	
	public void setMetrics(StppdbMetrics metrics)
	{
		this.metrics.deserialise(metrics.serialise());
		
		if (mode == GRAPH_MODE)
		{
			// Remove (uncheck) median, variance, sd and rsd aggregations from all metrics
			
			StppdbMetric [] allMetrics = this.metrics.metrics;
			for (int i=0; i<allMetrics.length; i++)
			{	
				this.metrics.include(allMetrics[i].id, StppdbMetrics.AGG_MED_ID, false);
				this.metrics.include(allMetrics[i].id, StppdbMetrics.AGG_VAR_ID, false);
				this.metrics.include(allMetrics[i].id, StppdbMetrics.AGG_SD_ID, false);
				this.metrics.include(allMetrics[i].id, StppdbMetrics.AGG_RSD_ID, false);
			}
		}
	}
	
	public String getSelectedMetric()
	{
		if (getViewer().getControl().isFocusControl())
		{
			Object sel = getSelectedObject();
			
			if (sel != null && sel instanceof StppdbMetric)
				return ((StppdbMetric)sel).id;
		}
			
		return "";
	}
	
	public TreebleColumn[] getColumns()
	{
		if (columns == null || columns.length == 0)
		{
			ArrayList<TreebleColumn> cols = new ArrayList<TreebleColumn>();
			
			// NB - we don't want the first three columns to have titles, but generic cell-editing will not
			// work without unique titles per column, so, we give the first three columns different blank titles.
			
			// 1st column is metric name column
			int iCol = (NAME_COL = 0);
			cols.add(new TreebleColumn(title(), TreebleColumn.EXPAND_AUTO, false));	
			
			// 2nd column covers both the Cnt and Avg aggregations (depending on the metric)
			CNT_AVG_COL = ++iCol;
			int iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_CNT_ID);
			cols.add(new TreebleColumn("  ", TreebleColumn.EXPAND_NONE, true));
			columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));
			
			// 3rd column is the units column
			cols.add(new TreebleColumn("   ", TreebleColumn.EXPAND_NONE, true));
			UNITS_COL = iCol++;
			
			// The remaining columns correspond to the aggregations; Max, Min, Med, Var, SD, and RSD respectively.
			iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_MAX_ID);
			cols.add(new TreebleColumn(StppdbMetrics.aggregations[iAgg].id, TreebleColumn.EXPAND_NONE, true));
			columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));
			
			iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_MIN_ID);
			cols.add(new TreebleColumn(StppdbMetrics.aggregations[iAgg].id, TreebleColumn.EXPAND_NONE, true));
			columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));

			if (mode != GRAPH_MODE)
			{
				iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_MED_ID);
				cols.add(new TreebleColumn(StppdbMetrics.aggregations[iAgg].id, TreebleColumn.EXPAND_NONE, true));
				columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));
				
				iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_VAR_ID);
				cols.add(new TreebleColumn(StppdbMetrics.aggregations[iAgg].id, TreebleColumn.EXPAND_NONE, true));
				columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));
	
				iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_SD_ID);
				cols.add(new TreebleColumn(StppdbMetrics.aggregations[iAgg].id, TreebleColumn.EXPAND_NONE, true));
				columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));
	
				iAgg = metrics.getAggregationIndex(StppdbMetrics.AGG_RSD_ID);
				cols.add(new TreebleColumn(StppdbMetrics.aggregations[iAgg].id, TreebleColumn.EXPAND_NONE, true));
				columnIndex2AggregationIndex.put(new Integer(iCol++), new Integer(iAgg));
			}
			
			columns = cols.toArray(new TreebleColumn [cols.size()]);
		}
		
		return columns;
	}
	
	private String title()
	{
		return (isSystem?"System":"Timer") + "-Metrics" + (!shared || mode == BOTH_MODE ? "" : " (" + (mode == GRAPH_MODE ? "Graphs" : "Table") + " View)");
	}
	
	public void retitle()
	{
		if (columns != null && columns.length > NAME_COL)
		{
			String title = title();
			columns[NAME_COL].setTitle(title);
		}
	}

	public Object[] getElements(Object inputObject)
	{
		if (metrics != null)
		{
			StppdbMetric [] allMetrics = metrics.metrics;
			ArrayList<StppdbMetric> chosenMetrics = new ArrayList<StppdbMetric>();
			
			if (isSystem)
			{
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbSystemMetrics.MET_SYSTEM_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_ITRNS_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_AGNTS_ID)]);
			}
			else
			{
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_FINI_CONC_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_CONCURRENCY_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_FINI_THRU_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_THROUGHPUT_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_RESP_TIME_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_WAIT_TIME_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_APIS_FAIL_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_ITRNS_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_ITRNS_FAIL_ID)]);
				chosenMetrics.add(allMetrics[metrics.getMetricIndex(StppdbMetrics.MET_AGNTS_ID)]);
			}
			
			return chosenMetrics.toArray(new StppdbMetric[chosenMetrics.size()]);
		}
		return new Object[0];
	}
	
	public int getColumnType(Object element, int column)
	{
		int colType = Treeble.LABEL;
		
		if (column != NAME_COL)
		{
			if (column == UNITS_COL)
			{
				// We only allow throughput and response-time units cell-editing when the table is in BOTH_MODE 
				colType = mode == BOTH_MODE && ((((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID) || ((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))) ? Treeble.CHOICE : Treeble.LABEL;
			}
			else if (StppdbMetrics.getDefaultAggregation(((StppdbMetric)element).id).equals(StppdbMetrics.AGG_CNT_ID))
				colType = columnIndex2AggregationIndex.get(new Integer(column)) == StppdbMetrics.AGG_CNT_IDX ? Treeble.BOOLEAN : Treeble.LABEL;
			else
			{
				if (column == CNT_AVG_COL)
					colType = Treeble.BOOLEAN;
				else
				{
					
					Integer aggregationIndex = columnIndex2AggregationIndex.get(new Integer(column));
					
					colType = aggregationIndex.intValue() != StppdbMetrics.AGG_CNT_IDX && supportedAggregationIndices.contains(aggregationIndex) ? Treeble.BOOLEAN : Treeble.LABEL;
				}
			}
		}
		
		return colType;
	}
	
	public String getColumnToolTipText(int column)
	{
		if (column == NAME_COL)
		{
			if (isSystem)
				return "System-Metrics - there is only really only one 'metric' for each System-Metric, i.e. its Sampled Value, however Samples and Agents counts can also be extracted.";
			else
				return "Timer-Metrics - various metrics can be extracted or derived from the underlying Timings data recorded every time a user performs a Timer.";
		}
		else if (column == CNT_AVG_COL)
			return "Select the main data aggregation (this will be either 'Average', or 'Count', depending on the metric's nature)";
		else if (column == UNITS_COL)
			return "Select units - Some metrics have configurable presentation units.";
		else
		{
			Integer aggregationIndex = columnIndex2AggregationIndex.get(new Integer(column));
			return "Select aggregation '" + StppdbMetrics.aggregations[aggregationIndex.intValue()].name + "'";
		}
	}
	
	public Image getColumnImage(Object element, int column)
	{
		return column == NAME_COL ? getMetricImage(((StppdbMetric)element).id) : super.getColumnImage(element, column);
	}

	public String getStringValue(Object element, int column)
	{
		if (column == NAME_COL)
		{
			if (isSystem && ((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
				return "Samples";
			else
				return ((StppdbMetric)element).name;
		}
		else if (column == UNITS_COL)
		{
			if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
				return parentMetricAggregationsWidget.parentRunWidget.getTimingsPresentation();
			else if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
				return parentMetricAggregationsWidget.parentRunWidget.getThroughputPresentation();
		}
		
		return "";
	}
	
	public Boolean getBooleanValue(Object element, int column)
	{
		int aggregationIndex = columnIndex2AggregationIndex.get(new Integer(column)).intValue();
		String metricId = ((StppdbMetric)element).id;
		
		if (column == CNT_AVG_COL)
			aggregationIndex = metrics.getAggregationIndex(StppdbMetrics.getDefaultAggregation(metricId));

		return new Boolean(((StppdbMetric)element).selectedAggregations[aggregationIndex]);
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue)
	{
		int aggregationIndex = columnIndex2AggregationIndex.get(new Integer(column)).intValue();
		String metricId = ((StppdbMetric)element).id;
		
		if (column == CNT_AVG_COL)
			aggregationIndex = metrics.getAggregationIndex(StppdbMetrics.getDefaultAggregation(metricId));
		
		((StppdbMetric)element).selectedAggregations[aggregationIndex] = newValue.booleanValue();

		updateRunWidget(new LogStack(this, "Metric_(" + ((StppdbMetric)element).id + ")_" + (newValue.booleanValue()?"SELECTED":"DESELECTED")));
	}
	
	public String[] getComboChoices(Object element, int column)
	{
		if (element != null)
		{
			if (column == UNITS_COL)
			{
				if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
					return RunWidget.responseTimeUnits;
				else if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
					return RunWidget.throughputUnits;
			}
		}
		
		return super.getComboChoices(element, column);
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		if (element != null)
		{
			if (column == UNITS_COL)
			{
				if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
					return parentMetricAggregationsWidget.parentRunWidget.getTimingsPresentationIndex();
				else if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
					return parentMetricAggregationsWidget.parentRunWidget.getThroughputPresentationIndex();
			}
		}
		
		return super.getIntegerValue(element, column);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue)
	{
		if (element != null)
		{	
			if (column == UNITS_COL)
			{
				LogStack logStack = new LogStack(this, "setUnits(Metric:" + ((StppdbMetric)element).id + ", Value:" + newValue + ")");
				
				if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
					parentMetricAggregationsWidget.setTimingsPresentation(logStack, RunWidget.responseTimeUnits[newValue.intValue()]);
				else if (((StppdbMetric)element).id.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
					parentMetricAggregationsWidget.setThroughputPresentation(logStack, RunWidget.throughputUnits[newValue.intValue()]);
			}
		}
	}
	
	public static Image getMetricImage(String metricId)
	{
		String imageId = null;
		
		if (metricId.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID))
			imageId = TestEditorImageManager.IMG_AGENT;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID))
			imageId = TestEditorImageManager.IMG_ITERATION_FAIL;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
			imageId = TestEditorImageManager.IMG_ITERATION;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
			imageId = TestEditorImageManager.IMG_TIMER;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID))
			imageId = TestEditorImageManager.IMG_SLEEP;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID))
			imageId = TestEditorImageManager.IMG_API_FAIL;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID))
			imageId = TestEditorImageManager.IMG_START_CONCURRENCY;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID))
			imageId = TestEditorImageManager.IMG_CONCURRENCY; //IMG_FINISH_CONCURRENCY;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID))
			imageId = TestEditorImageManager.IMG_START_THROUGHPUT;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
			imageId = TestEditorImageManager.IMG_THROUGHPUT; //IMG_FINISH_THROUGHPUT;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID))
			imageId = TestEditorImageManager.IMG_THROUGHPUT;
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID))
			imageId = TestEditorImageManager.IMG_CONCURRENCY;
		else if (metricId.equalsIgnoreCase(StppdbSystemMetrics.MET_SYSTEM_ID))
			imageId = TestEditorImageManager.IMG_SYSTEM;
		
		return imageId == null ? null : TestEditorImageManager.INSTANCE.getImage(imageId);		
	}
	
	public ScapaDialogSettings getSettings()
	{
		if (getUniqueSettingsId() != null)
			settings = new ScapaDialogSettings(this, getUniqueSettingsId() + "\\" + (isSystem?"System":"Timers") + "_" + getClass().getSimpleName() + (mode == BOTH_MODE ? "" : (mode == GRAPH_MODE ? "_Graphical" : "_Tabular")));
		else
			settings = super.getSettings();
		
		return settings;
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new SplitAction());
	}

	class SplitAction extends Action
	{
		public SplitAction()
		{
			super((mode == BOTH_MODE ? "Separate" : "Merge") + " " + (isSystem?"System":"Timer") + "-Metric Aggregations filtering for Graph and Table presentation.");
		}
		
		public void run()
		{
			parentMetricAggregationsWidget.splitMetrics(new LogStack(this, (mode == BOTH_MODE ? "Separate" : "Merge") + "_" + (isSystem?"System":"Timer") + "-Metric_Aggregations_Filters"), mode == BOTH_MODE);
		}
	}

	void updateRunWidget(LogStack logStack)
	{
		logStack.startMethod(this, "updateRunWidget()");
		
		CtmRun run = parentMetricAggregationsWidget.parentRunWidget.getRun();
		
		if (run != null)
		{
			boolean useConch = false;
			boolean gotConch = false;
			
			try
			{
				if (useConch)
				{
					run.getCtmControllers().requestConch(logStack.methodDesc());
					gotConch = true;
				}
				
				if (mode != TABLE_MODE)
					parentMetricAggregationsWidget.parentRunWidget.updateStats(logStack, true);
				
				if (mode != GRAPH_MODE)
					parentMetricAggregationsWidget.parentRunWidget.updateTable(logStack, true);
			}
			catch(Throwable t)
			{
				parentMetricAggregationsWidget.parentRunWidget.reportUIFailure(t);
			}
			
			if (gotConch)
				run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
		
			getSettings().save();
		}
		
		logStack.finishMethod();
	}
}
