package com.scapatech.testeditor.widgets.controllers.runwidget.filters.system;

import java.util.Hashtable;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbAggregations;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.logger.LogStack;

public class AggregationsTable extends TableAdapter
{
	static final String AGGREGATIONS = "aggregations";

	public static final int BOTH_MODE = 0;
	public static final int TABLE_MODE = 1;
	public static final int GRAPH_MODE = 2;
	
	SystemFiltersWidget parentSystemFiltersWidget;
	
	StppdbAggregations aggregations;
	
	TreebleColumn[] columns;
	
	int mode = BOTH_MODE;	// The table's mode controls whether it applies to the graph view only, the table view only, or both.  
	boolean shared = false;	// If shared is true then the table may switch between modes
	
	public AggregationsTable(Composite parent, SystemFiltersWidget parentTimerFiltersWidget, int mode, boolean shared)
	{
		super(parent, false);
		
		this.parentSystemFiltersWidget = parentTimerFiltersWidget;
		this.mode = mode;
		this.shared = shared;
		
		aggregations = new StppdbAggregations();
		aggregations.setToDefaults(mode == TABLE_MODE);
		
		//enablePopupMenu();
	}
	
	public void setMode(int mode)
	{
		this.mode = mode;
		settings = null;
		aggregations.setToDefaults(mode == TABLE_MODE);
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
				aggregations.deserialise(metricsConfig);
		}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
			sections[i].put(AGGREGATIONS, aggregations.serialise());
	}
	
	public void updateUI()
	{
		//getTableViewer().getTable().setBackground(parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		configure();
	}
	
	public StppdbAggregations getAggregations()
	{
		return aggregations;
	}
	
	public void setAggregations(StppdbAggregations metrics)
	{
		this.aggregations.deserialise(metrics.serialise());
		
		if (mode == GRAPH_MODE)
		{
			// Remove (uncheck) median, variance, sd and rsd aggregations from all metrics
			
			StppdbMetric [] allMetrics = this.aggregations.metrics;
			for (int i=0; i<allMetrics.length; i++)
			{	
				this.aggregations.include(allMetrics[i].id, StppdbMetrics.AGG_MED_ID, false);
				this.aggregations.include(allMetrics[i].id, StppdbMetrics.AGG_VAR_ID, false);
				this.aggregations.include(allMetrics[i].id, StppdbMetrics.AGG_SD_ID, false);
				this.aggregations.include(allMetrics[i].id, StppdbMetrics.AGG_RSD_ID, false);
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
			columns = new TreebleColumn[] {new TreebleColumn(title(), TreebleColumn.EXPAND_AUTO, false)};
		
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
			columns[0].setTitle(title);
		}
	}

	public Object[] getElements(Object inputObject)
	{
		if (aggregations != null)
			return new Integer[] {	aggregations.getAggregationIndex(StppdbMetrics.AGG_CNT_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_AVG_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_MAX_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_MIN_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_MED_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_VAR_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_SD_ID),
									aggregations.getAggregationIndex(StppdbMetrics.AGG_RSD_ID)};
		

		return new Object[0];
	}
	
	public int getColumnType(Object element, int column)
	{
		return Treeble.BOOLEAN;
	}
	
	public String getColumnToolTipText(int column)
	{
		return "Aggregations - various aggregations are available for System-Metrics.";
	}
	
	public String getColumnText(Object element, int columnIndex)
	{
		return StppdbMetrics.aggregations[((Integer)element).intValue()].id;
	}
	
	public Boolean getBooleanValue(Object element, int column)
	{
		return new Boolean(aggregations.metrics[0].selectedAggregations[((Integer)element).intValue()]);
	}
	
	public void setBooleanValue(Object element, int column, Boolean newValue)
	{
		aggregations.metrics[0].selectedAggregations[((Integer)element).intValue()] = newValue.booleanValue();
		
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
