package com.scapatech.testeditor.widgets.controllers.runwidget.filters.system;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public class SystemFiltersWidget extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String ACTIVE = "active";
	
	RunWidget parentRunWidget;

	public SystemCheckTree systemTree;
	
	public AggregationsTable aggregationsTable;
	
	Button useSystemButton;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Composite systemTreeComposite;
	Text noTreeMsgText;
	
	public SystemFiltersWidget(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setBackground(parent.getBackground());
		
		setLayout(new GridLayout(3, false));
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		
		Composite buttonsComposite = new Composite(this, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		buttonsComposite.setLayout(new GridLayout());
		((GridLayout)buttonsComposite.getLayout()).marginWidth = 3;
		((GridLayout)buttonsComposite.getLayout()).marginHeight = 0;
		
		useSystemButton = new Button(buttonsComposite, SWT.CHECK);
		useSystemButton.setToolTipText("Show/Hide results data for all selected System-Metrics");
		useSystemButton.addSelectionListener(this);
		//useSystemButton.setSelection(true);
		
		systemTreeComposite = new Composite(this, SWT.NONE);
		systemTreeComposite.setLayout(new StackLayout());
		systemTreeComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		systemTree = new SystemCheckTree(systemTreeComposite, runWidget);
		systemTree.getTreeViewer().getTree().addSelectionListener(this);
		
		noTreeMsgText = new Text(systemTreeComposite, SWT.CENTER | SWT.MULTI);
		noTreeMsgText.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));
		
		Composite aggregationsComposite = new Composite(this, SWT.NONE);
		aggregationsComposite.setLayout(new GridLayout());
		((GridLayout)aggregationsComposite.getLayout()).marginWidth = 3;
		((GridLayout)aggregationsComposite.getLayout()).marginHeight = 0;
		((GridLayout)aggregationsComposite.getLayout()).marginTop = 3;
		aggregationsComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		
		Label label = new Label(aggregationsComposite, SWT.NONE);
		label.setText("Aggregations");
		
		aggregationsTable = new AggregationsTable(aggregationsComposite, this, AggregationsTable.BOTH_MODE, false);
		aggregationsTable.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		((GridData)aggregationsTable.getLayoutData()).widthHint = new GC(this).stringExtent("Samples").x + 70;
		
		setActive(false);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		useSystemButton.setSelection(settings.get(ACTIVE) != null ? settings.getBoolean(ACTIVE) : true);
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(ACTIVE, useSystemButton.getSelection());
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		systemTree.setRun(run);
		
		aggregationsTable.setUniqueSettingsId(uniqueSettingsId);
		aggregationsTable.getSettings().open();
	}
	
	public void updateUI(LogStack logStack, boolean automatic) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "updateUI()", true);
		
		if (!automatic)
			aggregationsTable.updateUI();
		
		Control topControl = systemTree;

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
				systemTree.getSettings().save();

			systemTree.updateUI(logStack, true, automatic);
			
			setActive(useSystemButton.getSelection());
		}
		
		if (!topControl.equals(((StackLayout)systemTreeComposite.getLayout()).topControl))
		{
			((StackLayout)systemTreeComposite.getLayout()).topControl = topControl;
			systemTreeComposite.layout();
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	public void flushDataCache()
	{
		systemTree.flushDataCache();
	}

	public void setActive(boolean active)
	{
		Color oldColour = systemTree.getTreeViewer().getTree().getBackground();
		Color newColour = active ? (parentRunWidget.getTestController() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND) : Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW);
		
		if (!newColour.equals(oldColour))
		{
			systemTree.getTreeViewer().getTree().setBackground(newColour);
			aggregationsTable.getTableViewer().getTable().setBackground(newColour);
		}
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();
	}
	
	public int [] getCheckedMetricIds()
	{
		return systemTree.getCheckedMetricIds();
	}
	
	public boolean getUseSystem()
	{
		return useSystemButton.getSelection() && !isBlocked();
	}
	
	public StppdbSystemMetrics getSystemMetricAggregations(int mode)
	{
		return aggregationsTable.getAggregations();
	}
	
	private boolean isBlocked()
	{
		return ((StackLayout)systemTreeComposite.getLayout()).topControl != systemTree;
	}
	
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		boolean showSystemMetrics = useSystemButton.getSelection();

		if (e.getSource() == useSystemButton)
		{
			if (!isBlocked())
			{
				LogStack logStack = new LogStack(this, FiltersWidget.showHideDesc(showSystemMetrics, "SystemMetrics"));
				
				setActive(showSystemMetrics);
				
				parentRunWidget.updateStats(logStack, true);
				parentRunWidget.updateTable(logStack, true);
			}

			getSettings().save();
		}
		else if (e.getSource() == systemTree.getTreeViewer().getTree())
		{
			if (useSystemButton.getSelection())
			{
				if (e.detail == SWT.CHECK)
				{
					LogStack logStack = new LogStack(this, FiltersWidget.checkUncheckDesc(((TreeItem)e.item).getChecked(), "SystemMetric"));
					
					parentRunWidget.updateStats(logStack, true);
					parentRunWidget.updateTable(logStack, true);
				}
				else
					parentRunWidget.updateStats(new LogStack(this, "SelectSystemMetric"), false);
			}
		}
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void dispose () 
	{
		systemTree.dispose();
		super.dispose();
	}
}
