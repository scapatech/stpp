package com.scapatech.testeditor.widgets.controllers.runwidget.filters.system;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.logger.LogStack;

public class AggregationsTable extends TableAdapter
{
	static final String AGGREGATIONS = "aggregations";
	static final int SAMPLES_ROW_VAL = 100;
	static final int AGENTS_ROW_VAL = 200;

	public static final int BOTH_MODE = 0;
	public static final int TABLE_MODE = 1;
	public static final int GRAPH_MODE = 2;
	
	SystemFiltersWidget parentSystemFiltersWidget;
	
	StppdbSystemMetrics metrics;
	
	TreebleColumn[] columns;
	
	int mode = BOTH_MODE;	// The table's mode controls whether it applies to the graph view only, the table view only, or both.  
	boolean shared = false;	// If shared is true then the table may switch between modes
	
	public AggregationsTable(Composite parent, SystemFiltersWidget parentTimerFiltersWidget, int mode, boolean shared)
	{
		super(parent, false);
		
		this.parentSystemFiltersWidget = parentTimerFiltersWidget;
		this.mode = mode;
		this.shared = shared;
		
		metrics = new StppdbSystemMetrics();
		metrics.setToDefaults(mode == TABLE_MODE);
		
		getTableViewer().getTable().setLinesVisible(false);
		getTableViewer().getTable().setHeaderVisible(false);
		
		//enablePopupMenu();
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
			String metricsConfig = sections[i].get(AGGREGATIONS);
			if (metricsConfig != null && !metricsConfig.equals(""))
				metrics.deserialise(metricsConfig);
		}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
			sections[i].put(AGGREGATIONS, metrics.serialise());
	}
	
	public void updateUI()
	{
		//getTableViewer().getTable().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		configure();
	}
	
	public StppdbSystemMetrics getAggregations()
	{
		return metrics;
	}
	
	public void setAggregations(StppdbSystemMetrics newMetrics)
	{
		metrics.deserialise(newMetrics.serialise());
		
		if (mode == GRAPH_MODE)
		{
			// Remove (uncheck) median, variance, sd and rsd aggregations from all metrics
			
			StppdbMetric [] allMetrics = metrics.metrics;
			for (int i=0; i<allMetrics.length; i++)
			{	
				metrics.include(allMetrics[i].id, StppdbMetrics.AGG_MED_ID, false);
				metrics.include(allMetrics[i].id, StppdbMetrics.AGG_VAR_ID, false);
				metrics.include(allMetrics[i].id, StppdbMetrics.AGG_SD_ID, false);
				metrics.include(allMetrics[i].id, StppdbMetrics.AGG_RSD_ID, false);
			}
		}
	}
	
	public String getSelectedAggregation()
	{
		if (getViewer().getControl().isFocusControl())
		{
			Object sel = getSelectedObject();
			
			if (sel != null && sel instanceof Integer)
				return StppdbMetrics.aggregations[((Integer)sel).intValue()].id;
		}
			
		return "";
	}
	
	public TreebleColumn[] getColumns()
	{
		if (columns == null || columns.length == 0)
			columns = new TreebleColumn[] {	new TreebleColumn("", TreebleColumn.EXPAND_USER, false),
											new TreebleColumn(title(), TreebleColumn.EXPAND_NONE, false)};
		return columns;
	}
	
	private String title()
	{
		return "Aggregations" + (!shared || mode == BOTH_MODE ? "" : " (" + (mode == GRAPH_MODE ? "Graphs" : "Table") + " View)");
	}
	
	public void retitle()
	{
		if (columns != null && columns.length > 0)
		{
			String title = title();
			columns[1].setTitle(title);
		}
	}

	public Object[] getElements(Object inputObject)
	{
		if (metrics != null)
			return new Integer[] {	metrics.getAggregationIndex(StppdbMetrics.AGG_AVG_ID),
									metrics.getAggregationIndex(StppdbMetrics.AGG_MAX_ID),
									metrics.getAggregationIndex(StppdbMetrics.AGG_MIN_ID),
									metrics.getAggregationIndex(StppdbMetrics.AGG_MED_ID),
									metrics.getAggregationIndex(StppdbMetrics.AGG_VAR_ID),
									metrics.getAggregationIndex(StppdbMetrics.AGG_SD_ID),
									metrics.getAggregationIndex(StppdbMetrics.AGG_RSD_ID),
									new Integer(SAMPLES_ROW_VAL),
									new Integer(AGENTS_ROW_VAL)};
		

		return new Object[0];
	}
	
	public int getColumnType(Object element, int column)
	{
		return column == 0 ? Treeble.LABEL : Treeble.BOOLEAN;
	}
	
	
	public Image getColumnHeaderImage(int column)
	{
		return column == 1 ? TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SYSTEM) : null;
	}
	
	
	public String getColumnToolTipText(int column)
	{
		return "Aggregations - various aggregations are available for System-Metrics.";
	}
	
	public String getColumnText(Object element, int columnIndex)
	{
		if (columnIndex == 1)
		{
			int v = ((Integer)element).intValue();
			switch (v)
			{
			case SAMPLES_ROW_VAL:
				return "Samples";
			case AGENTS_ROW_VAL:
				return "Agents";
			default:
				return StppdbMetrics.aggregations[v].id;
			}
		}
		return super.getColumnText(element, columnIndex);
	}
	
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (columnIndex == 0)
		{
			int v = ((Integer)element).intValue();
			switch (v)
			{
			case SAMPLES_ROW_VAL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ITERATION);
			case AGENTS_ROW_VAL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_AGENT);
			default:
				return v == StppdbMetrics.AGG_AVG_IDX ? TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SYSTEM) : null;
			}
		}
		else
			return super.getColumnImage(element, columnIndex);
	}
	
	public Boolean getBooleanValue(Object element, int column)
	{
		int v = ((Integer)element).intValue();
		switch (v)
		{
		case SAMPLES_ROW_VAL:
			return new Boolean(metrics.metrics[1].isChecked(StppdbMetrics.AGG_CNT_ID));
		case AGENTS_ROW_VAL:
			return new Boolean(metrics.metrics[2].isChecked(StppdbMetrics.AGG_CNT_ID));
		default:
			return new Boolean(metrics.metrics[0].selectedAggregations[v]);
		}
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue)
	{
		int v = ((Integer)element).intValue();
		switch (v)
		{
		case SAMPLES_ROW_VAL:
			metrics.metrics[1].setCheckedAggregationId(StppdbMetrics.AGG_CNT_ID, newValue.booleanValue());
			break;
		case AGENTS_ROW_VAL:
			metrics.metrics[2].setCheckedAggregationId(StppdbMetrics.AGG_CNT_ID, newValue.booleanValue());
			break;
		default:
			metrics.metrics[0].selectedAggregations[v] = newValue.booleanValue();
		}
		
		updateRunWidget(new LogStack(this, "Aggregation_(" + getColumnText(element, column) + ")_" + (newValue.booleanValue()?"SELECTED":"DESELECTED")));
	}
	
	public ScapaDialogSettings getSettings()
	{
		if (getUniqueSettingsId() == null || mode == BOTH_MODE)
			return super.getSettings();
		else
			return settings = new ScapaDialogSettings(this, getUniqueSettingsId() + "\\" + getClass().getSimpleName() + (mode == GRAPH_MODE ? "_Graphical" : "_Tabular"));
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		//manager.add(new SplitAction());
	}

	/*
	class SplitAction extends Action
	{
		public SplitAction()
		{
			super((mode == BOTH_MODE ? "Separate" : "Merge") + " Timer-Metrics filtering for Graph and Table presentation.");
		}
		
		public void run()
		{
			parentTimerFiltersWidget.splitMetrics(new LogStack(this, (mode == BOTH_MODE ? "Separate" : "Merge") + "_Timer-Metrics_Filters"), mode == BOTH_MODE);
		}
	}
	*/

	void updateRunWidget(LogStack logStack)
	{
		logStack.startMethod(this, "updateRunWidget()");
		
		CtmRun run = parentSystemFiltersWidget.parentRunWidget.getRun();
		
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
					parentSystemFiltersWidget.parentRunWidget.updateStats(logStack, true);
				
				if (mode != GRAPH_MODE)
					parentSystemFiltersWidget.parentRunWidget.updateTable(logStack, true);
			}
			catch(Throwable t)
			{
				parentSystemFiltersWidget.parentRunWidget.reportUIFailure(t);
			}
			
			if (gotConch)
				run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
		
			getSettings().save();
		}
		
		logStack.finishMethod();
	}
}
