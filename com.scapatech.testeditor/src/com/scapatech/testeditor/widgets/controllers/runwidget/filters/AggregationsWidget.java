package com.scapatech.testeditor.widgets.controllers.runwidget.filters;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.system.SystemFiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.MetricsTable;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.TimerFiltersWidget;
import com.scapatech.ui.widgets.PersistedTabFolder;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public class AggregationsWidget extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String SPLIT = "split";
	
	public RunWidget parentRunWidget;
	Control parentFiltersWidget;
	
	Composite metricsWidget;

	PersistedTabFolder metricsTabFolder;

	MetricsTable metricsTable;
	MetricsTable graphMetricsTable;
	MetricsTable tableMetricsTable;
	
	boolean metricsSplit;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	boolean isSystem;
	
	public AggregationsWidget(Composite parent, RunWidget parentRunWidget, Control parentFiltersWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = parentRunWidget;
		this.parentFiltersWidget = parentFiltersWidget;
		
		isSystem = parentFiltersWidget instanceof SystemFiltersWidget;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 3;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginTop = 3;
		
		Label label = new Label(this, SWT.NONE);
		label.setText("Aggregations");
		
		metricsWidget = new Composite(this, SWT.NONE);
		metricsWidget.setLayout(new StackLayout());
		metricsWidget.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)metricsWidget.getLayoutData()).widthHint = 450;

		metricsTable = new MetricsTable(metricsWidget, this, MetricsTable.BOTH_MODE, true);
		metricsTable.getTableViewer().getTable().addSelectionListener(this);
		
		metricsTabFolder = new PersistedTabFolder(metricsWidget, SWT.TOP, null);
		metricsTabFolder.setUniqueSettingsName(getClass().getSimpleName() + "_Tabber");
		
		CTabItem tabItem = new CTabItem(metricsTabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Graphs View");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_GRAPH));
		tabItem.setToolTipText((isSystem?"System":"Timer") + "-Metric Aggregations filtering applies to Graphs View only");
		graphMetricsTable = new MetricsTable(metricsTabFolder.getTabFolder(), this, MetricsTable.GRAPH_MODE, false);
		graphMetricsTable.getTableViewer().getTable().addSelectionListener(this);
		tabItem.setControl(graphMetricsTable);
		
		tabItem = new CTabItem(metricsTabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Table View");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_TABLE));
		tabItem.setToolTipText((isSystem?"System":"Timer") + "-Metric Aggregations filtering applies to Table View only.");
		tableMetricsTable = new MetricsTable(metricsTabFolder.getTabFolder(), this, MetricsTable.TABLE_MODE, false);
		tableMetricsTable.getTableViewer().getTable().addSelectionListener(this);
		tabItem.setControl(tableMetricsTable);
		
		metricsTabFolder.tabsAdded();
	}
	
	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		metricsTable.setUniqueSettingsId(uniqueSettingsId);
		graphMetricsTable.setUniqueSettingsId(uniqueSettingsId);
		tableMetricsTable.setUniqueSettingsId(uniqueSettingsId);

		// metricsSplit defaults to true if the Run is new, we infer 'newness' from the non-existence of metricsTable settings file.
		if (!metricsSplit)
			if (!metricsTable.getSettings().settingsFileExists())
			{
				metricsSplit = true;
				getSettings().save();
			}

		configureMetricsGUI();
		
		metricsTable.getSettings().open();
		graphMetricsTable.getSettings().open();
		tableMetricsTable.getSettings().open();
	}
	
	public void updateUI(LogStack logStack, boolean automatic) throws ScapaJapiException, SCException
	{
		if (!automatic)
		{
			if (isMetricsGuiSplit())
			{
				graphMetricsTable.updateUI();
				tableMetricsTable.updateUI();
			}
			else
			{
				metricsTable.retitle();
				metricsTable.updateUI();
			}
		}
	}
	
	public StppdbMetrics createMetrics()
	{
		return isSystem ? new StppdbSystemMetrics() : new StppdbMetrics();
	}
	
	public void setTableBackgrounds(Color colour)
	{
		metricsTable.getTableViewer().getTable().setBackground(colour);
		graphMetricsTable.getTableViewer().getTable().setBackground(colour);
		tableMetricsTable.getTableViewer().getTable().setBackground(colour);
	}
	
	public boolean configureMetricsGUI()
	{
		boolean changed = false;
		
		Control oldTopControl = ((StackLayout)metricsWidget.getLayout()).topControl;
		
		if (metricsSplit)
		{
			boolean showStats = parentRunWidget.getFiltersWidget().getShowStats();
			boolean showTable = parentRunWidget.getFiltersWidget().getShowTable();

			if ((showStats && showTable) || (!showStats && !showTable))
				((StackLayout)metricsWidget.getLayout()).topControl = metricsTabFolder;
			else
			{
				((StackLayout)metricsWidget.getLayout()).topControl = metricsTable;
				
				int newMode = showStats ? MetricsTable.GRAPH_MODE : MetricsTable.TABLE_MODE;

				if (metricsTable.getMode() != newMode)
				{
					metricsTable.setMode(newMode);
					changed = true;
				}
			}
		}
		else
		{
			((StackLayout)metricsWidget.getLayout()).topControl = metricsTable;
			
			if (metricsTable.getMode() != MetricsTable.BOTH_MODE)
			{
				metricsTable.setMode(MetricsTable.BOTH_MODE);
				changed = true;
			}
		}
		
		if (((StackLayout)metricsWidget.getLayout()).topControl != oldTopControl)
		{
			metricsWidget.layout(true);
			changed = true;
		}
		
		return changed;
	}

	boolean isMetricsGuiSplit()
	{
		return ((StackLayout)metricsWidget.getLayout()).topControl == metricsTabFolder;
	}
	
	public boolean getMetricsSplit()
	{
		return metricsSplit;
	}
	
	public void splitMetrics(LogStack logStack, boolean split)
	{
		if (split != metricsSplit)
		{
			// Before splitting or merging the metrics, first cache the checked metrics from the old state/UI.
			StppdbMetrics cachedMetrics = createMetrics();
			cachedMetrics.clear();
			
			if (metricsSplit) // Old (pre-change) value
			{
				// The metrics were split, so now we're merging them into one.
				// Basically we just add them together.
				
				if (isMetricsGuiSplit())
				{
					cachedMetrics.add(tableMetricsTable.getMetrics());
					cachedMetrics.add(graphMetricsTable.getMetrics());
				}
				else
				{
					cachedMetrics.add(metricsTable.getMetrics());
					
					if (metricsTable.getMode() == MetricsTable.GRAPH_MODE)
						cachedMetrics.add(tableMetricsTable.getMetrics());
					else if (metricsTable.getMode() == MetricsTable.TABLE_MODE)
						cachedMetrics.add(graphMetricsTable.getMetrics());
				}
			}
			else
			{
				// The metrics were merged, so now we're splitting them.
				// Both new metrics will start off as copies of the merged metrics. 
				
				cachedMetrics.add(metricsTable.getMetrics());
			}
					
			// Then do the actual split (just setting a property)
			metricsSplit = split;
			
			// Then reconfigure/layout the Metrics table(s) accordingly
			configureMetricsGUI();
			
			// And apply the cached, checked metrics
			metricsTable.setMetrics(cachedMetrics);
			metricsTable.getSettings().save();
			metricsTable.retitle();
			metricsTable.updateUI();
			
			graphMetricsTable.setMetrics(cachedMetrics);
			graphMetricsTable.getSettings().save();
			graphMetricsTable.updateUI();
			
			tableMetricsTable.setMetrics(cachedMetrics);
			tableMetricsTable.getSettings().save();
			tableMetricsTable.updateUI();

			getSettings().save();
			
			// Finally update the presentation Views
			parentRunWidget.updateStats(logStack, true);
			parentRunWidget.updateTable(logStack, true);
		}
	}
	
	public void configureShown(LogStack logStack)
	{
		if (configureMetricsGUI())
		{
			if (isMetricsGuiSplit())
			{
				graphMetricsTable.getSettings().open();
				graphMetricsTable.updateUI();
	
				tableMetricsTable.getSettings().open();
				tableMetricsTable.updateUI();
			}
			else
			{
				metricsTable.getSettings().open();
				metricsTable.retitle();
				metricsTable.updateUI();
			}
		}
	}
	
	private MetricsTable getMetricsTable(int mode)
	{
		if (metricsSplit && mode != MetricsTable.BOTH_MODE && (isMetricsGuiSplit() || mode != metricsTable.getMode()))
			return mode == MetricsTable.GRAPH_MODE ? graphMetricsTable : tableMetricsTable;
		else
			return metricsTable;
	}
	
	public StppdbMetrics getMetrics(int mode)
	{
		return getMetricsTable(mode).getMetrics();
	}
	
	public String getSelectedMetric(int mode)
	{
		return getMetricsTable(mode).getSelectedMetric();
	}
	
	public void setTimingsPresentation(LogStack logStack, String responseTimeUnits)
	{
		parentRunWidget.setTimingsPresentation(logStack, responseTimeUnits);
		
		if (isMetricsGuiSplit())
		{
			if (metricsTabFolder.getTabFolder().getSelectionIndex() == 0)
				tableMetricsTable.updateUI();
			else
				graphMetricsTable.updateUI();
		}
	}
	
	public void setThroughputPresentation(LogStack logStack, String throughputUnits)
	{
		parentRunWidget.setThroughputPresentation(logStack, throughputUnits);
		
		if (isMetricsGuiSplit())
		{
			if (metricsTabFolder.getTabFolder().getSelectionIndex() == 0)
				tableMetricsTable.updateUI();
			else
				graphMetricsTable.updateUI();
		}
	}

	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		boolean show = false;
		String logTitle = "SelectTimerMetricAggregation";
		if (isSystem)
		{
			show = ((SystemFiltersWidget)parentFiltersWidget).getUseSystem();
			logTitle = "SelectSystemMetricAggregation";
		}
		else
			show = ((TimerFiltersWidget)parentFiltersWidget).getUseTimers();

		if (show)
		{
			Object source = e.getSource();
			
			if (e.detail != SWT.CHECK && (source == graphMetricsTable.getTableViewer().getTable() || metricsTable.getMode() != MetricsTable.TABLE_MODE))
			{
				parentRunWidget.updateStats(new LogStack(this, logTitle), false);	// On TimerMetric selection changes, Graphs view needs updated to modify its displayed metric names.
			}
		}
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();
		
		metricsTabFolder.setUniqueSettingsId(settingsId);
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		metricsSplit = settings.get(SPLIT) != null ? settings.getBoolean(SPLIT) : metricsSplit;
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(SPLIT, metricsSplit);
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
}
