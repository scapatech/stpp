package com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.PersistedTabFolder;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public class TimerFiltersWidget extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String ACTIVE = "active";
	static final String SPLIT = "split";
	
	public RunWidget parentRunWidget;

	public TimersCheckTree timersTree;
	public MetricsTable metricsTable;
	
	public PersistedTabFolder metricsTabFolder;
	
	public MetricsTable graphMetricsTable;
	public MetricsTable tableMetricsTable;
	
	Button useTimersButton;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Composite timersTreeComposite;
	Text noTreeMsgText;
	
	Composite metricsWidget;
	
	boolean metricsSplit;
	
	public TimerFiltersWidget(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setBackground(parent.getBackground());
		
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		
		Composite buttonsComposite = new Composite(this, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		buttonsComposite.setLayout(new GridLayout());
		((GridLayout)buttonsComposite.getLayout()).marginWidth = 3;
		((GridLayout)buttonsComposite.getLayout()).marginHeight = 0;
		
		useTimersButton = new Button(buttonsComposite, SWT.CHECK);
		useTimersButton.setToolTipText("Show/Hide results data for all selected Timers");
		useTimersButton.addSelectionListener(this);
		
		PersistedSashForm mainSash = new PersistedSashForm(this, SWT.HORIZONTAL, new int[]{30,70});
		mainSash.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		timersTreeComposite = new Composite(mainSash.getSashForm(), SWT.NONE);
		timersTreeComposite.setLayout(new StackLayout());
		
		timersTree = new TimersCheckTree(timersTreeComposite, runWidget);
		timersTree.getTreeViewer().getTree().addSelectionListener(this);

		noTreeMsgText = new Text(timersTreeComposite, SWT.CENTER | SWT.MULTI);
		noTreeMsgText.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));
		
		metricsWidget = new Composite(mainSash.getSashForm(), SWT.NONE);
		metricsWidget.setLayout(new StackLayout());
		
		metricsTable = new MetricsTable(metricsWidget, this, MetricsTable.BOTH_MODE, true);
		metricsTable.getTableViewer().getTable().addSelectionListener(this);
		
		metricsTabFolder = new PersistedTabFolder(metricsWidget, SWT.TOP, null);
		metricsTabFolder.setUniqueSettingsName(getClass().getSimpleName() + "_Tabber");
		
		CTabItem tabItem = new CTabItem(metricsTabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Graphs View");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_GRAPH));
		tabItem.setToolTipText("Timer-Metrics filtering applies to Graphs View only");
		graphMetricsTable = new MetricsTable(metricsTabFolder.getTabFolder(), this, MetricsTable.GRAPH_MODE, false);
		graphMetricsTable.getTableViewer().getTable().addSelectionListener(this);
		tabItem.setControl(graphMetricsTable);
		
		tabItem = new CTabItem(metricsTabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Table View");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_TABLE));
		tabItem.setToolTipText("Timer-Metrics filtering applies to Table View only.");
		tableMetricsTable = new MetricsTable(metricsTabFolder.getTabFolder(), this, MetricsTable.TABLE_MODE, false);
		tableMetricsTable.getTableViewer().getTable().addSelectionListener(this);
		tabItem.setControl(tableMetricsTable);
		
		metricsTabFolder.tabsAdded();

		mainSash.sashesAdded();
		
		setActive(false);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		useTimersButton.setSelection(settings.get(ACTIVE) != null ? settings.getBoolean(ACTIVE) : true);
		
		metricsSplit = settings.get(SPLIT) != null ? settings.getBoolean(SPLIT) : metricsSplit;
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(ACTIVE, useTimersButton.getSelection());
		
		settings.put(SPLIT, metricsSplit);
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		timersTree.setRun(run);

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
		logStack.startMethod(this, "updateUI()", true);
		
		Control topControl = timersTree;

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
		
		if (parentRunWidget.getFilters().getFilterSectionTypeIds(true).length == 0)
		{
			topControl = noTreeMsgText;
			noTreeMsgText.setText("\nNo Sections selected");
			setActive(false);
		}
		else if (parentRunWidget.getFilters().getFilterComponentIds().length == 0)
		{
			topControl = noTreeMsgText;
			noTreeMsgText.setText("\nNo Components selected");
			setActive(false);
		}
		else
		{
			if (!automatic)
				timersTree.getSettings().save();
			
			timersTree.updateUI(logStack, true, automatic);
			
			setActive(useTimersButton.getSelection());
		}
		
		if (!topControl.equals(((StackLayout)timersTreeComposite.getLayout()).topControl))
		{
			((StackLayout)timersTreeComposite.getLayout()).topControl = topControl;
			timersTreeComposite.layout();
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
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
			StppdbMetrics cachedMetrics = new StppdbMetrics();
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

	public void flushDataCache()
	{
		timersTree.flushDataCache();
	}

	public void setActive(boolean active)
	{
		Color oldColour = timersTree.getTreeViewer().getTree().getBackground();
		Color newColour = active ? (parentRunWidget.getTestController() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND) : Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW);
		
		if (!newColour.equals(oldColour))
		{
			timersTree.getTreeViewer().getTree().setBackground(newColour);
			metricsTable.getTableViewer().getTable().setBackground(newColour);
			graphMetricsTable.getTableViewer().getTable().setBackground(newColour);
			tableMetricsTable.getTableViewer().getTable().setBackground(newColour);
		}
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();
		
		metricsTabFolder.setUniqueSettingsId(settingsId);
	}
	
	public int [] getCheckedComponentTimerIds(int componentId)
	{
		return timersTree.getCheckedComponentTimerIds(componentId);
	}
	
	public int [] getCheckedSectionTimerIds(int sectionId)
	{
		return timersTree.getCheckedSectionTimerIds(sectionId);
	}

	public int [] getCheckedTimerIds()
	{
		return timersTree.getCheckedTimerIds();
	}
	
	public int getTotalTimerId(int sectionTypeId)
	{
		return timersTree.getTotalTimerId(sectionTypeId);
	}
	
	public boolean getUseTimers()
	{
		return useTimersButton.getSelection() && !isBlocked();
	}
	
	private boolean isBlocked()
	{
		return ((StackLayout)timersTreeComposite.getLayout()).topControl != timersTree;
	}
	
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		LogStack logStack = new LogStack(this, "widgetSelected()");
		
		boolean showTimers = useTimersButton.getSelection();
		boolean updateGraphsWidget = false;
		boolean updateTableWidget = false;
		boolean refreshModel = true;
		boolean saveSettings = false;
		
		Object source = e.getSource();

		if (source == useTimersButton)
		{
			logStack = new LogStack(this, FiltersWidget.showHideDesc(showTimers, "Timers"));
			
			if (!isBlocked())
			{
				updateGraphsWidget = true;
				updateTableWidget = true;
				
				setActive(useTimersButton.getSelection());
			}
			
			saveSettings = true;
		}
		else if (showTimers)
		{
			if (source == timersTree.getTreeViewer().getTree())
			{
				updateGraphsWidget = true;
				
				if (e.detail == SWT.CHECK)
				{
					logStack = new LogStack(this, FiltersWidget.showHideDesc(((TreeItem)e.item).getChecked(), "Timer"));
					
					updateTableWidget = true;
					saveSettings = true;
				}
				else
				{
					logStack = new LogStack(this, "TimerSelected");
					
					refreshModel = false;
				}
			}
			else if (e.detail != SWT.CHECK && (source == graphMetricsTable.getTableViewer().getTable() || (source == metricsTable.getTableViewer().getTable() && metricsTable.getMode() != MetricsTable.TABLE_MODE)))
			{
				// Metric selection changes only really effect the Graphs view (metric names may need to be refreshed on the graph).
				updateGraphsWidget = true;
				
				logStack = new LogStack(this, "MetricSelected");
				
				refreshModel = false;
			}
		}
		
		if (updateGraphsWidget)
			parentRunWidget.updateStats(logStack, refreshModel);

		if (updateTableWidget)
			parentRunWidget.updateTable(logStack, refreshModel);
		
		if (saveSettings)
			getSettings().save();
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void dispose () 
	{
		timersTree.dispose();
		super.dispose();
	}
}
