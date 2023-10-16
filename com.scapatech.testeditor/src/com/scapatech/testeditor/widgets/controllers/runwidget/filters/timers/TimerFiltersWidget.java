package com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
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
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public class TimerFiltersWidget extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String ACTIVE = "active";
	
	RunWidget parentRunWidget;

	public TimersCheckTree timersTree;
	public MetricsTable metricsTable;
	
	Button useTimersButton;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Composite timersTreeComposite;
	Text noTreeMsgText;
	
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
		
		metricsTable = new MetricsTable(mainSash.getSashForm(), runWidget);
		metricsTable.getTableViewer().getTable().addSelectionListener(this);
		
		mainSash.sashesAdded();
		
		setActive(false);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		useTimersButton.setSelection(settings.get(ACTIVE) != null ? settings.getBoolean(ACTIVE) : true);
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(ACTIVE, useTimersButton.getSelection());
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		timersTree.setRun(run);
		
		metricsTable.setUniqueSettingsId(uniqueSettingsId);
		metricsTable.getSettings().open();
		metricsTable.updateUI();
	}
	
	public void updateUI(LogStack logStack, boolean automatic) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "updateUI()", true);
		
		Control topControl = timersTree;

		if (!automatic)
			metricsTable.updateUI();
		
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
		}
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();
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

		if (e.getSource() == useTimersButton)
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
			if (e.getSource() == timersTree.getTreeViewer().getTree())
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
			else if (e.getSource() == metricsTable.getTableViewer().getTable())
			{
				logStack = new LogStack(this, "MetricSelected");

				updateGraphsWidget = true;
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
