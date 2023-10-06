package com.scapatech.testeditor.widgets.controllers.runwidget.filters;

import java.util.ArrayList;
import java.util.Hashtable;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TreeItem;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.agents_iterations.IdSelector;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.components.ComponentsCheckTree;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.logs.LogFiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentData;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentFiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.system.SystemFiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.TimerFiltersWidget;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.PersistedTabFolder;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public 	class FiltersWidget extends Composite implements IFilters, IDialogSettingsProvider, SelectionListener
{
	static final int SEGMENTS_TAB_INDEX	= 0;
	static final int TIMERS_TAB_INDEX	= 1;
	static final int SYSTEM_TAB_INDEX	= 2;
	static final int LOGS_TAB_INDEX		= 3;
	
	static final String SHOW_STATS	= "show_stats";
	static final String SHOW_LOGS	= "show_logs";
	static final String SHOW_TABLE	= "show_table";
	
	static final String SHOW_AGENT_SELECTOR		= "show_agent_selector";
	static final String SHOW_ITERATION_SELECTOR	= "show_iteration_selector";
	
	static final String AGENT_SELECTED		= "agent_selected";
	static final String AGENT_MAXVIS		= "agent_maxvis";
	static final String AGENT_MINVIS		= "agent_minvis";
	static final String ITERATION_SELECTED	= "iteration_selected";
	static final String ITERATION_MAXVIS	= "iteration_maxvis";
	static final String ITERATION_MINVIS	= "iteration_minvis";
	
	static final String MAIN_LOOP_RUN_COUNT = "main_loop_run_count";
	static final String MAIN_LOOP_FAIL_COUNT = "main_loop_fail_count";
	
	RunWidget parentRunWidget;
	
	PersistedSashForm 		mainSash;
	
	Button					showStatsButton;
	Button					showTableButton;
	Button					showLogsButton;
	Button					lastShowButton;
	
	Button [] 				sectionButtons = new Button[3];
	String []				sectionButtonNames = new String[]{"Initialisation", "Main Loop", "Finalisation"};
	
	Button					showAgentsFilterButton;
	Button					showIterationsFilterButton;

	ComponentsCheckTree		componentsTree;
	PersistedTabFolder 		detailTabber;
	TimerFiltersWidget		timersWidget;
	SystemFiltersWidget		systemWidget;
	SegmentFiltersWidget	segmentsWidget;
	LogFiltersWidget 		logFiltersWidget;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Composite rightComp;
	Composite agentFilterComposite;
	Composite iterationFilterComposite;
	
	IdSelector agentFilterWidget;
	IdSelector iterationFilterWidget;
	
	int agentMaxLim = 1;
	int agentMaxVis = 0;
	int agentMinVis = 0;
	int agentSelected = 1;

	int iterationMaxLim = 1;
	int iterationMaxVis = 0;
	int iterationMinVis = 0;
	int iterationSelected = 1;
	
	boolean sectionsTableUpgraded = false;
	
	int mainLoopIterationsCount = -1;
	int mainLoopFailedIterationsCount = 0;
	
	public FiltersWidget(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setBackground(parent.getBackground());
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;

		mainSash = new PersistedSashForm(this, SWT.HORIZONTAL, new int[]{20,80});
		mainSash.setLayoutData(new GridData(GridData.FILL_BOTH));

		Composite leftComp = new Composite(mainSash.getSashForm(), SWT.NONE);
		leftComp.setLayout(new GridLayout(1, true));
		((GridLayout)leftComp.getLayout()).marginHeight = 0;
		((GridLayout)leftComp.getLayout()).marginWidth = 0;
		
		Composite buttonsComposite = new Composite(leftComp, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		buttonsComposite.setLayout(new GridLayout(2, false));
		((GridLayout)buttonsComposite.getLayout()).marginHeight = 0;

		Composite upperButtComp = new Composite(buttonsComposite, SWT.NONE);
		upperButtComp.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		upperButtComp.setLayout(new GridLayout(3, false));
		((GridLayout)upperButtComp.getLayout()).marginHeight = 0;
		((GridLayout)upperButtComp.getLayout()).marginWidth = 0;
		((GridLayout)upperButtComp.getLayout()).horizontalSpacing = 2;

		Composite rightButtComp = new Composite(buttonsComposite, SWT.NONE);
		rightButtComp.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		((GridData)rightButtComp.getLayoutData()).verticalSpan = 2;
		rightButtComp.setLayout(new GridLayout());
		((GridLayout)rightButtComp.getLayout()).marginHeight = 0;
		((GridLayout)rightButtComp.getLayout()).marginWidth = 0;
		((GridLayout)rightButtComp.getLayout()).verticalSpacing = 2;
		
		Composite lowerButtComp = new Composite(buttonsComposite, SWT.NONE);
		lowerButtComp.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		lowerButtComp.setLayout(new GridLayout(3, false));
		((GridLayout)lowerButtComp.getLayout()).marginHeight = 0;
		((GridLayout)lowerButtComp.getLayout()).marginWidth = 0;
		((GridLayout)lowerButtComp.getLayout()).horizontalSpacing = 2;
		

		showStatsButton = new Button(upperButtComp, SWT.TOGGLE);
		showStatsButton.setLayoutData(new GridData());
		((GridData)showStatsButton.getLayoutData()).widthHint = 23;
		((GridData)showStatsButton.getLayoutData()).heightHint = 23;
		showStatsButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_GRAPH));
		showStatsButton.setToolTipText("Show/Hide graphical view of test-results data.");
		
		showTableButton = new Button(upperButtComp, SWT.TOGGLE);
		showTableButton.setLayoutData(new GridData());
		((GridData)showTableButton.getLayoutData()).widthHint = 23;
		((GridData)showTableButton.getLayoutData()).heightHint = 23;
		showTableButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_TABLE));
		showTableButton.setToolTipText("Show/Hide tabular view of test-results data.");
		
		showLogsButton = new Button(upperButtComp, SWT.TOGGLE);
		showLogsButton.setLayoutData(new GridData());
		((GridData)showLogsButton.getLayoutData()).widthHint = 23;
		((GridData)showLogsButton.getLayoutData()).heightHint = 23;
		showLogsButton.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_INFO_TSK));
		showLogsButton.setToolTipText("Show/Hide test-results log data.");
		
		
		sectionButtons[0] = new Button(lowerButtComp, SWT.TOGGLE);
		sectionButtons[0].setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INITIALISE));
		sectionButtons[0].setLayoutData(new GridData());
		((GridData)sectionButtons[0].getLayoutData()).widthHint = 23;
		((GridData)sectionButtons[0].getLayoutData()).heightHint = 23;
		sectionButtons[0].setToolTipText("Show/Hide all Initialisation Data - Initialisation is the first of the test-run's 3 main Sections, in which all test users perform any necessary initialisation/startup behaviour, once.");
		
		sectionButtons[1] = new Button(lowerButtComp, SWT.TOGGLE);
		sectionButtons[1].setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_LOOP));
		sectionButtons[1].setLayoutData(new GridData());
		((GridData)sectionButtons[1].getLayoutData()).widthHint = 23;
		((GridData)sectionButtons[1].getLayoutData()).heightHint = 23;
		sectionButtons[1].setToolTipText("Show/Hide all Main-Loop Data - The Main-Loop is the main Section of the test, in which test users perform their main test behaviour, repeatedly, as scheduled.");
		
		sectionButtons[2] = new Button(lowerButtComp, SWT.TOGGLE);
		sectionButtons[2].setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_FINALISE));
		sectionButtons[2].setLayoutData(new GridData());
		((GridData)sectionButtons[2].getLayoutData()).widthHint = 23;
		((GridData)sectionButtons[2].getLayoutData()).heightHint = 23;
		sectionButtons[2].setToolTipText("Show/Hide all Finalisation Data - Finalisation is the last of the test's 3 main Sections, in which all test users perform any necessary finalisation/shutdown behaviour, once.");
		
		
		showAgentsFilterButton = new Button(rightButtComp, SWT.TOGGLE);
		showAgentsFilterButton.setLayoutData(new GridData());
		((GridData)showAgentsFilterButton.getLayoutData()).widthHint = 23;
		((GridData)showAgentsFilterButton.getLayoutData()).heightHint = 23;
		showAgentsFilterButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_AGENT));
		showAgentsFilterButton.setToolTipText("Filter by Agent-ID - The Agent-ID is an index-number (starting at 1) that uniquely identifies each test-user, within a particular Component.");

		showIterationsFilterButton = new Button(rightButtComp, SWT.TOGGLE);
		showIterationsFilterButton.setLayoutData(new GridData());
		((GridData)showIterationsFilterButton.getLayoutData()).widthHint = 23;
		((GridData)showIterationsFilterButton.getLayoutData()).heightHint = 23;
		showIterationsFilterButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ITERATION));
		showIterationsFilterButton.setToolTipText("Filter by Iteration - The Iteration is an index-number (starting at 1) that uniquely identifies each (consecutive) execution of a given test-user's behaviour, within a particular Component and Section.");

		componentsTree = new ComponentsCheckTree(leftComp, parentRunWidget);
		componentsTree.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		rightComp = new Composite(mainSash.getSashForm(), SWT.NONE);
		rightComp.setLayout(new GridLayout(3, false));
		((GridLayout)rightComp.getLayout()).marginHeight = 0;
		((GridLayout)rightComp.getLayout()).marginWidth = 0;
		((GridLayout)rightComp.getLayout()).horizontalSpacing = 0;
		
		
		agentFilterComposite = new Composite(rightComp, SWT.NONE);
		agentFilterComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		agentFilterComposite.setLayout(new FillLayout());
		
		iterationFilterComposite = new Composite(rightComp, SWT.NONE);
		iterationFilterComposite.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		iterationFilterComposite.setLayout(new FillLayout());

		
		detailTabber = new PersistedTabFolder(rightComp, SWT.TOP, null);
		detailTabber.setUniqueSettingsName(getClass().getSimpleName() + "_Tabber");
		detailTabber.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		CTabItem tabItem = new CTabItem(detailTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Segments");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_MARK));
		tabItem.setControl(segmentsWidget = new SegmentFiltersWidget(detailTabber.getTabFolder(), parentRunWidget));
		tabItem.setToolTipText("Filter by Segment - Segments are pairs of timestamps that mark 'interesting' periods of time within the test run");

		tabItem = new CTabItem(detailTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Timers");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_TIMER));
		tabItem.setControl(timersWidget = new TimerFiltersWidget(detailTabber.getTabFolder(), parentRunWidget));
		tabItem.setToolTipText("Select Timers - Timers refer to any pieces of test-user behaviour that are timed.");
		
		tabItem = new CTabItem(detailTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("System");
		tabItem.setImage(TestEditorPlugin.img.getImage(TestEditorImageManager.IMG_SYSTEM));
		tabItem.setControl(systemWidget = new SystemFiltersWidget(detailTabber.getTabFolder(), parentRunWidget));
		tabItem.setToolTipText("Select System-Metrics - System-Metrics are numerical data collected from 3rd party software.");

		tabItem = new CTabItem(detailTabber.getTabFolder(), SWT.NONE);
		tabItem.setText("Logs");
		tabItem.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_INFO_TSK));
		tabItem.setControl(logFiltersWidget = new LogFiltersWidget(detailTabber.getTabFolder(), parentRunWidget));
		tabItem.setToolTipText("Filter Log Data - These filters apply to the test's log data only.");

		mainSash.sashesAdded();
		detailTabber.tabsAdded();
		
		// Listeners...
		
		showStatsButton.addSelectionListener(this);
		showTableButton.addSelectionListener(this);
		showLogsButton.addSelectionListener(this);
		
		for (int i=0; i<sectionButtons.length; i++)
			sectionButtons[i].addSelectionListener(this);
		
		showAgentsFilterButton.addSelectionListener(this);
		showIterationsFilterButton.addSelectionListener(this);

		componentsTree.getTreeViewer().getTree().addSelectionListener(this);
		
		detailTabber.getTabFolder().addSelectionListener(this);
	}
	
	public void setRun(LogStack logStack, CtmRun run) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "setRun()");
		
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		updateSectionIds(logStack, run, true);	// Cache Section Ids from database
		
		componentsTree.setRun(run);
		segmentsWidget.setRun(run);
		timersWidget.setRun(run);
		systemWidget.setRun(run);
		logFiltersWidget.setRun(logStack, run);
		
		logStack.finishMethod();
	}
	
	public void updateUI(LogStack logStack, boolean automatic) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this,  "updateUI()", true);
		
		agentMaxLim = parentRunWidget.getRun().getMaxAgentId(logStack);
		iterationMaxLim = parentRunWidget.getRun().getMaxIteration(logStack);

		showAgentsFilterButton.setEnabled(agentMaxLim > 1);
		if (!showAgentsFilterButton.isEnabled())
			showAgentsFilterButton.setSelection(false);

		showIterationsFilterButton.setEnabled(iterationMaxLim > 1);
		if (!showIterationsFilterButton.isEnabled())
			showIterationsFilterButton.setSelection(false);
		
		if (automatic)
		{
			if (!(agentFilterWidget == null || agentFilterWidget.isDisposed()))
				agentFilterWidget.updateUI(agentMaxLim);

			if (!(iterationFilterWidget == null || iterationFilterWidget.isDisposed()))
				iterationFilterWidget.updateUI(iterationMaxLim);
		}
		else
		{
			showHideAgentSelector();
			showHideIterationSelector();
		}
		
		rightComp.layout(true);
		
		updateSectionIds(logStack, parentRunWidget.getRun(), !automatic);	// Cache Section Ids from database
		
		componentsTree.updateUI(logStack, true, automatic);
		
		if (automatic || mainLoopIterationsCount < 0)
		{
			try
			{
				CtmRun run = parentRunWidget.getRun();
				
				if (run != null)
				{
					String sql = "SELECT COUNT(Timings.TimingId) AS Runs, SUM(CASE WHEN Timings.FailCount > 0 THEN 1 ELSE 0 END) AS Fails FROM Timings JOIN Timers USING (TimerId) JOIN Sections USING (SectionId) JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId() + " AND SectionTypeId=2 AND Timers.IsSubSequence=0";
					StppdbResultSet rs = run.stppdbQuery(logStack, null, sql, "MainLoopIterationsCount");
				
					mainLoopIterationsCount = rs.getCellAsIntWithDefault(0, 0, 0);
					mainLoopFailedIterationsCount = rs.getCellAsIntWithDefault(0, 1, 0);
				}
			}
			catch (Exception e){}
		}
		
		if (automatic)
		{
			switch (detailTabber.getTabFolder().getSelectionIndex())
			{
				case SEGMENTS_TAB_INDEX:
					segmentsWidget.updateUI(logStack, automatic);
					break;
				case TIMERS_TAB_INDEX:
					timersWidget.updateUI(logStack, automatic);
					break;
				case SYSTEM_TAB_INDEX:
					systemWidget.updateUI(logStack, automatic);
					break;
			}
		}
		else
		{
			segmentsWidget.updateUI(logStack, automatic);
			timersWidget.updateUI(logStack, automatic);
			systemWidget.updateUI(logStack, automatic);
			
			getSettings().save();
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	public void flushDataCache()
	{
		mainLoopIterationsCount = -1;
		mainLoopFailedIterationsCount = 0;
		
		componentsTree.flushDataCache();
		segmentsWidget.flushDataCache();
		timersWidget.flushDataCache();
		systemWidget.flushDataCache();
	}

	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();

		mainSash.setUniqueSettingsId(settingsId);
		detailTabber.setUniqueSettingsId(settingsId);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		for (int i=0; i<sectionButtons.length; i++)
			sectionButtons[i].setSelection(ScapaDialogSettings.getBoolean(settings, sectionButtonNames[i], true));
		
		showLogsButton.setSelection(ScapaDialogSettings.getBoolean(settings, SHOW_LOGS, false));
		showTableButton.setSelection(ScapaDialogSettings.getBoolean(settings, SHOW_TABLE, false));
		showStatsButton.setSelection(showLogsButton.getSelection() || showTableButton.getSelection() ? ScapaDialogSettings.getBoolean(settings, SHOW_STATS, true) : true);
		
		showAgentsFilterButton.setSelection(ScapaDialogSettings.getBoolean(settings, SHOW_AGENT_SELECTOR, false));
		showIterationsFilterButton.setSelection(ScapaDialogSettings.getBoolean(settings, SHOW_ITERATION_SELECTOR, false));
		
		agentSelected = ScapaDialogSettings.getInt(settings, AGENT_SELECTED, agentSelected);
		agentMaxVis = ScapaDialogSettings.getInt(settings, AGENT_MAXVIS, agentMaxVis);
		agentMinVis = ScapaDialogSettings.getInt(settings, AGENT_MINVIS, agentMinVis);
		
		iterationSelected = ScapaDialogSettings.getInt(settings, ITERATION_SELECTED, iterationSelected);
		iterationMaxVis = ScapaDialogSettings.getInt(settings, ITERATION_MAXVIS, iterationMaxVis);
		iterationMinVis = ScapaDialogSettings.getInt(settings, ITERATION_MINVIS, iterationMinVis);
		
		mainLoopIterationsCount = ScapaDialogSettings.getInt(settings, MAIN_LOOP_RUN_COUNT, -1);
		mainLoopFailedIterationsCount = ScapaDialogSettings.getInt(settings, MAIN_LOOP_FAIL_COUNT, 0);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		for (int i=0; i<sectionButtons.length; i++)
			settings.put(sectionButtonNames[i], sectionButtons[i].getSelection());
		
		settings.put(SHOW_LOGS, showLogsButton.getSelection());
		settings.put(SHOW_STATS, showStatsButton.getSelection());
		settings.put(SHOW_TABLE, showTableButton.getSelection());
		
		settings.put(SHOW_AGENT_SELECTOR, showAgentsFilterButton.getSelection());
		settings.put(SHOW_ITERATION_SELECTOR, showIterationsFilterButton.getSelection());

		
		if (!(agentFilterWidget == null || agentFilterWidget.isDisposed()))
		{
			agentSelected = agentFilterWidget.getSelectedId();
			agentMaxVis = agentFilterWidget.getMaxVis();
			agentMinVis = agentFilterWidget.getMinVis();
		}
		settings.put(AGENT_SELECTED, agentSelected);
		if (agentMaxVis > agentSelected && agentMaxVis > 0)
			settings.put(AGENT_MAXVIS, agentMaxVis);
		if (agentMinVis < agentSelected && agentMinVis >= 0)
			settings.put(AGENT_MINVIS, agentMinVis);

		
		if (!(iterationFilterWidget == null || iterationFilterWidget.isDisposed()))
		{
			iterationSelected = iterationFilterWidget.getSelectedId();
			iterationMaxVis = iterationFilterWidget.getMaxVis();
			iterationMinVis = iterationFilterWidget.getMinVis();
		}
		settings.put(ITERATION_SELECTED, iterationSelected);
		if (iterationMaxVis > iterationSelected && iterationMaxVis > 0)
			settings.put(ITERATION_MAXVIS, iterationMaxVis);
		if (iterationMinVis < iterationSelected && iterationMinVis >= 0)
			settings.put(ITERATION_MINVIS, iterationMinVis);

		CtmRun run = parentRunWidget.getRun();
		if (run != null && run.isDataComplete() && mainLoopIterationsCount >= 0)
		{
			settings.put(MAIN_LOOP_RUN_COUNT, mainLoopIterationsCount);
			settings.put(MAIN_LOOP_FAIL_COUNT, mainLoopFailedIterationsCount);
		}
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	private void updateSectionIds(LogStack logStack, CtmRun run, boolean force) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "updateSectionIds(" + (force?"force":"") + ")");
		
		if (componentsTree.getData("ScriptTypeId") == null || force)
		{
			StringBuffer sql = new StringBuffer();
			
			sql.append("SELECT\n");
			sql.append("\tSectionId,\n");
			sql.append("\tSectionTypeId,\n");
			sql.append("\tSectionTypesLookup.Name\n");
			sql.append("FROM\n");
			sql.append("\tSections\n");
			sql.append("\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
			sql.append("\tJOIN Components USING (ComponentId)\n");
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("WHERE\n");
			sql.append("Runs.RunGuid=" + parentRunWidget.getRun().getRunId() + "\n");
			sql.append("GROUP BY\n");
			sql.append("\tSectionTypeId\n");
			sql.append("ORDER BY\n");
			sql.append("\tSectionTypeId");
			
			StppdbResultSet rs = run.stppdbQuery(logStack, null, sql.toString(), "GetSectionTypeIds");
			
			int sectionTypeCount = rs.getRowCount(); // Should be 3 (actually it could be 4 now, with the new Script Section).
			
			for (int i=0; i<sectionTypeCount; i++)	// Associate the first three section type ids with the 3 section buttons
				for (int j=0; j<sectionButtons.length; j++)
					if (rs.getCell(i, 2).equals(sectionButtonNames[j]))
					{
						sectionButtons[j].setData(rs.getColumnName(0), new Integer(rs.getCell(i, 0)));
						sectionButtons[j].setData(rs.getColumnName(1), new Integer(rs.getCell(i, 1)));
					}
			
			if (sectionTypeCount > 3 && rs.getCell(3, 2).equals("Script"))
				componentsTree.setData("ScriptTypeId", new Integer(rs.getCellAsInt(3,1)));
		}
		
		logStack.finishMethod();
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
		LogStack logStack = new LogStack(this, "widgetSelected()");
		
		boolean handled = false;
		
		boolean detailTabChanged = false;
		boolean refreshFilters = false;
		boolean refreshComponents = false;
		boolean refreshShown = false;
		boolean saveSettings = false;
		
		try
		{
			if (handled = e.getSource() == detailTabber.getTabFolder())
			{
				logStack = new LogStack(this, detailTabber.getTabFolder().getSelection().getText() + "TabSelected");
				
				detailTabChanged = true;
			}
			else if (handled = e.getSource() == showStatsButton || e.getSource() == showTableButton || e.getSource() == showLogsButton)
			{
				Button button = (Button)e.getSource();
				
				if (button == showStatsButton)
					logStack = new LogStack(this, showHideDesc(button.getSelection(), "GraphsArea"));
				else if (button == showTableButton)
					logStack = new LogStack(this, showHideDesc(button.getSelection(), "TimersTable"));
				else
					logStack = new LogStack(this, showHideDesc(button.getSelection(), "LogsTable"));

				if (!(showStatsButton.getSelection() || showTableButton.getSelection() || showLogsButton.getSelection()))
				{
					if (lastShowButton == null)
					{
						if (button == showStatsButton)
							showTableButton.setSelection(true);
						else
							showStatsButton.setSelection(true);
					}
					else
						lastShowButton.setSelection(true);
					
					lastShowButton = button;
				}
				
				saveSettings = true;
				refreshShown = true;
			}
			else if (handled = e.getSource() == showAgentsFilterButton)
			{
				logStack = new LogStack(this, showHideDesc(showAgentsFilterButton.getSelection(), "AgentSelector"));
				
				showHideAgentSelector();
				
				rightComp.layout();
				
				saveSettings = true;
			}
			else if (handled = e.getSource() == showIterationsFilterButton)
			{
				logStack = new LogStack(this, showHideDesc(showIterationsFilterButton.getSelection(), "IterationSelector"));
				
				showHideIterationSelector();
				
				rightComp.layout();

				saveSettings = true;
			}
	
			for (int i=0; i<sectionButtons.length && !handled; i++)
				if ((handled = e.getSource() == sectionButtons[i]))
				{
					logStack = new LogStack(this, showHideDesc(sectionButtons[i].getSelection(), Utilities.removeSpaces2(sectionButtonNames[i]) + "Section"));
					
					refreshFilters = true;
					refreshComponents = true;
					saveSettings = true;
				}
					
			if (!handled && e.detail == SWT.CHECK)
				if (handled = e.getSource() == componentsTree.getTreeViewer().getTree())
				{
					logStack = new LogStack(this, showHideDesc(((TreeItem)e.item).getChecked(), ((TreeItem)e.item).getData().getClass().getSimpleName()));

					refreshFilters = true;
				}
			
			if (handled)
			{
				if (parentRunWidget.getRun() != null)
				{
					boolean useConch = false;
					boolean gotConch = false;
					try
					{
						if (useConch)
						{
							parentRunWidget.getRun().getCtmControllers().requestConch(logStack.methodDesc());
							gotConch = true;
						}
						
						if (detailTabChanged)	// Main Details Tab has been changed
						{
							if (parentRunWidget.getRun().isAbortable())
								updateUI(logStack, true); // We set automatic to true here because we only really need to refresh the newly selected tab (and even then only if the test is running).
							
							parentRunWidget.updateStats(logStack, false);
						}
						else
						{
							if (refreshComponents)
								componentsTree.updateUI(logStack, true, false);
							
							if (refreshFilters)
							{// A Section or Component check-box has been pressed	
								segmentsWidget.updateUI(logStack, false);
								timersWidget.updateUI(logStack, false);
								systemWidget.updateUI(logStack, false);
							}
							
							if (refreshShown)
								parentRunWidget.updateShown(logStack);
							else
							{
								parentRunWidget.updateStats(logStack, true);
								parentRunWidget.updateTable(logStack, true);
								parentRunWidget.updateLogs(logStack, true);
							}
						}
					}
					catch (Throwable t)
					{
						parentRunWidget.reportUIFailure(t);
					}
					
					if (gotConch)
						parentRunWidget.getRun().getCtmControllers().relinquishConch(logStack.methodDesc(), false);
				}
				
				if (saveSettings)
					getSettings().save();
			}
		}
		catch (Exception ex)
		{
			parentRunWidget.reportUIFailure(ex);
		}
	}
	
	public static String showHideDesc(boolean show, String desc)
	{
		return (show ? "Show":"Hide") + desc; 
	}
	
	private void showHideAgentSelector() throws SCException, ScapaJapiException
	{
		if (showAgentsFilterButton.getSelection())
		{
			if (agentFilterWidget == null || agentFilterWidget.isDisposed())
			{
				agentFilterWidget = new IdSelector(agentFilterComposite, parentRunWidget, TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_AGENT), "Agent");
				
				agentFilterWidget.updateUI(agentMaxLim);
				
				if (agentSelected <= 0)
					agentSelected = 1;
				
				if (agentSelected <= agentMaxLim)
				{
					agentFilterWidget.setSelectedId(agentSelected);
					agentSelected = agentFilterWidget.getSelectedId();
				}
				
				if (agentMaxVis > 0 && agentMaxVis >= agentSelected && agentMaxVis <= agentFilterWidget.getMaxLim())
					agentFilterWidget.setMaxVis(agentMaxVis);

				if (agentMinVis <= agentSelected && agentMinVis >= 0)
					agentFilterWidget.setMinVis(agentMinVis);
			}
		}
		else if (agentFilterWidget != null && !agentFilterWidget.isDisposed())
		{
			agentFilterWidget.dispose();
			agentFilterWidget = null;
		}
	}
	
	private void showHideIterationSelector() throws SCException, ScapaJapiException
	{
		if (showIterationsFilterButton.getSelection())
		{
			if (iterationFilterWidget == null || iterationFilterWidget.isDisposed())
			{
				iterationFilterWidget = new IdSelector(iterationFilterComposite, parentRunWidget, TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ITERATION), "Iteration");

				iterationFilterWidget.updateUI(iterationMaxLim);
				
				if (iterationSelected <= 0)
					iterationSelected = 1;
				
				if (iterationSelected <= iterationMaxLim)
				{
					iterationFilterWidget.setSelectedId(iterationSelected);
					iterationSelected = iterationFilterWidget.getSelectedId();
				}
				
				if (iterationMaxVis > 0 && iterationMaxVis >= iterationSelected && iterationMaxVis <= iterationFilterWidget.getMaxLim())
					iterationFilterWidget.setMaxVis(iterationMaxVis);

				if (iterationMinVis <= iterationSelected && iterationMinVis >= 0)
					iterationFilterWidget.setMinVis(iterationMinVis);
			}
		}
		else if (iterationFilterWidget != null && !iterationFilterWidget.isDisposed())
		{
			iterationFilterWidget.dispose();
			iterationFilterWidget = null;
		}
	}
	
	public void setDetails(Image img, String label, String msg)
	{
		logFiltersWidget.setDetails(img, label, msg);
	}
	
	public boolean getShowStats()
	{
		return showStatsButton.getSelection();
	}
	
	public boolean getShowLogs()
	{
		return showLogsButton.getSelection();
	}
	
	public boolean getShowTable()
	{
		return showTableButton.getSelection();
	}

	public StppdbMetrics getMetrics()
	{
		return timersWidget.metricsTable.getMetrics();
	}
	
	public String getTimersColoursJSON()
	{
		return timersWidget.timersTree.getTimersColoursJSON();
	}
	
	public String getTimersColoursJSON(String [] metricIds)
	{
		return timersWidget.timersTree.getTimersColoursJSON(metricIds);
	}
	
	public String getCheckedTimersNamesJSON(LogStack logStack)
	{
		return timersWidget.timersTree.getCheckedTimersNamesJSON(logStack);
	}
	
	public RGB getTimerColor(long timerId, String metricId, String aggregationId)
	{
		return timersWidget.timersTree.getTimerColor(timerId, metricId, aggregationId);
	}
	
	public RGB getControlColour(long componentId, String metricId)
	{
		return timersWidget.timersTree.getControlColour(componentId, metricId);
	}
	
	public ArrayList<String> getRequiredSystemScalesList()
	{
		return systemWidget.systemTree.getRequiredSystemScalesList();
	}

	public String getMetricsPresentationJSON()
	{
		return systemWidget.systemTree.getMetricsPresentationJSON();
	}
	
	public Hashtable<Integer,Integer> getMetricScaleIds()
	{
		return systemWidget.systemTree.getMetricScaleIds();
	}
	
	public RGB getSystemMetricColor(long metricId)
	{
		return systemWidget.systemTree.getMetricColor(metricId);
	}

	public int [] getFilterComponentIds()
	{
		return componentsTree.getCheckedComponentIds();
	}
	
	public int [] getFilterSectionTypeIds(boolean rootOnly)
	{
		ArrayList<Integer> checkedSectionTypeIds = new ArrayList<Integer>();
		
		Object sectionTypeId = null;
		
		for (int i=0; i<sectionButtons.length; i++)
			if (sectionButtons[i].getSelection())
				if ((sectionTypeId = sectionButtons[i].getData("SectionTypeId")) != null && sectionTypeId instanceof Integer)
					checkedSectionTypeIds.add((Integer)sectionTypeId);
		
		if (!rootOnly && componentsTree.getCheckedScriptIds().length > 0)
		{
			Integer i = (Integer)componentsTree.getData("ScriptTypeId");
			
			if (i != null)
				checkedSectionTypeIds.add(i);
		}
		
		int [] result = new int[checkedSectionTypeIds.size()];
		for (int i=0; i<result.length; i++)
			result[i] = checkedSectionTypeIds.get(i).intValue();
		
		return result;
	}
	
	public int [] getFilterSectionIds(boolean rootOnly)
	{
		ArrayList<Integer> checkedSectionIds = new ArrayList<Integer>();
		
		Object sectionId = null;
		
		for (int i=0; i<sectionButtons.length; i++)
			if (sectionButtons[i].getSelection())
				if ((sectionId = sectionButtons[i].getData("SectionId")) != null && sectionId instanceof Integer)
					checkedSectionIds.add((Integer)sectionId);
		
		if (!rootOnly && componentsTree.getCheckedScriptIds().length > 0)
		{
			int [] checkedScriptIds = componentsTree.getCheckedScriptIds();
			
			for (int i=0; i<checkedScriptIds.length; i++)
				checkedSectionIds.add(new Integer(checkedScriptIds[i]));
		}
		
		int [] result = new int[checkedSectionIds.size()];
		for (int i=0; i<result.length; i++)
			result[i] = checkedSectionIds.get(i).intValue();
		
		return result;
	}
	
	public int [] getFilterScriptIds()
	{
		return componentsTree.getCheckedScriptIds();
	}
	
	public boolean getFilterBySegments()
	{
		return segmentsWidget.getUseSegments();
	}
	
	public String getFilterSegmentsMode()
	{
		return segmentsWidget.getMode();
	}

	public int getFilterPeriodSize()
	{
		return 0;
	}

	public int getFilterPeriodCount() 
	{
		return 0;
	}
	
	public long getFilterPeriodMaxTime() 
	{
		return 0;
	}

	public int [] getFilterSegmentIds()
	{
		return getFilterSegmentsMode() == IFilters.SELECTED_MODE ? segmentsWidget.getCheckedSegmentIds() : new int[0];
	}
	
	public int [] getFilterTestSegmentIds()
	{
		return getFilterSegmentsMode() == IFilters.SELECTED_MODE ? segmentsWidget.getCheckedTestSegmentIds() : new int[0];
	}
	
	public int [] getFilterComponentSegmentIds(int componentId)
	{
		return getFilterSegmentsMode() == IFilters.SELECTED_MODE ? segmentsWidget.getCheckedComponentSegmentIds(componentId) : new int[0];
	}

	public boolean getFilterShowTimers()
	{
		return timersWidget.getUseTimers();
	}
	
	public boolean getFilterShowSystem()
	{
		return systemWidget.getUseSystem();
	}
	
	private boolean [] includeSections()
	{
		LogStack logStack = new LogStack(this, "includeSections()");
		
		boolean [] includeSections = new boolean[] {false, false, false};
		
		int [] sectionIds = getFilterSectionIds(true);
		int [] sectionTypeIds = getFilterSectionTypeIds(true);
		
		String sectionTypeName;
		
		for (int i=0; i<sectionIds.length; i++)
		{
			if (timersWidget.getCheckedSectionTimerIds(sectionIds[i]).length > 0)
			{
				sectionTypeName = parentRunWidget.getRun().helper.getSectionTypeName(logStack, sectionTypeIds[i]);
				
				if (sectionTypeName.equalsIgnoreCase("Initialisation"))
					includeSections[0] = true;
				else if (sectionTypeName.equalsIgnoreCase("Finalisation"))
					includeSections[2] = true;
				else
					includeSections[1] = true;
			}
		}
		
		return includeSections;
	}
	
	public long getRunMaxTimestamp()
	{
		boolean [] includeSections = includeSections();
		return parentRunWidget.getRun().getMaxDataTime(includeSections[0], includeSections[1], includeSections[2]);
	}
	
	public long getRunMinTimestamp()
	{
		boolean [] includeSections = includeSections();
		return parentRunWidget.getRun().getMinDataTime(includeSections[0], includeSections[1], includeSections[2]);
	}
	
	public int getIterationsCount()
	{
		return mainLoopIterationsCount;
	}
	
	public int getFailedIterationsCount()
	{
		return mainLoopFailedIterationsCount;
	}

	public int getComponentsCount()
	{
		return componentsTree.getComponentsCount();
	}

	public int getAgentsCount()
	{
		return componentsTree.getAgentsCount();
	}

	public void customiseSegment(long segmentId, int startTime, int finishTime) throws ScapaJapiException, SCException
	{
		segmentsWidget.customiseSegment(segmentId, startTime, finishTime);
	}
	
	public SegmentData [] getVisibleCheckedSegmentsData(LogStack logStack)
	{
		int [] segIds = getFilterSegmentIds();
		SegmentData [] datas = new SegmentData[segIds.length];
		for (int i=0; i<segIds.length; i++)
			datas[i] = segmentsWidget.getSegmentData(logStack, segIds[i]);
		return datas;
	}
	
	public int [] getFilterComponentTimerIds(int componentId)
	{
		return timersWidget.timersTree.getCheckedComponentTimerIds(componentId);
	}
	
	public int [] getFilterTimerIds()
	{
		return timersWidget.timersTree.getCheckedTimerIds();
	}
	
	public int getSelectedTimerId()
	{
		if (detailTabber.getTabFolder().getSelectionIndex() == 1)
			return timersWidget.timersTree.getSelectedTimerId();
		
		return 0;
	}
	
	public String getSelectedTimerMetric()
	{
		if (detailTabber.getTabFolder().getSelectionIndex() == 1)
			return timersWidget.metricsTable.getSelectedMetric();
		
		return "";
	}

	public int getSelectedSampledMetricId()
	{
		if (detailTabber.getTabFolder().getSelectionIndex() == 2)
			return systemWidget.systemTree.getSelectedSampledMetricId();
		
		return 0;
	}

	public int getSelectedMetricId()
	{
		if (detailTabber.getTabFolder().getSelectionIndex() == 2)
			return systemWidget.systemTree.getSelectedMetricId();
		
		return 0;
	}

	public int [] getFilterLogLevelIds()
	{
		return logFiltersWidget.getFilterLevelIds();
	}
	
	public String getFilterLogString()
	{
		return logFiltersWidget.getFilterText();
	}
	
	public int getFilterMaxLogs()
	{
		return logFiltersWidget.getFilterMaxLogs();
	}
	
	public int [] getFilterAgentIds()
	{
		return agentFilterWidget == null || agentFilterWidget.isDisposed() ? new int[0] : new int[]{agentFilterWidget.getSelectedId()};
	}
	
	public int [] getFilterIterations()
	{
		return iterationFilterWidget == null || iterationFilterWidget.isDisposed() ? new int[0] : new int[]{iterationFilterWidget.getSelectedId()};
	}
	
	public int[] getFilterMetricIds()
	{
		return systemWidget.getCheckedMetricIds();
	}

	public void dispose()
	{
		componentsTree.dispose();
		segmentsWidget.dispose();
		timersWidget.dispose();
		logFiltersWidget.dispose();
		systemWidget.dispose();

		if (agentFilterWidget != null && !agentFilterWidget.isDisposed())
			agentFilterWidget.dispose();
			
		if (iterationFilterWidget != null && !iterationFilterWidget.isDisposed())
			iterationFilterWidget.dispose();

		super.dispose();
	}
	
	public static float[] rgbToHsl(RGB rgb)
	{
	    float r = (float)rgb.red/255;
	    float g = (float)rgb.green/255;
	    float b = (float)rgb.blue/255;
	    
	    float max = r;
	    float min = r;
	    
	    if (g > max)
	    	max = g;
	    if (b > max)
	    	max = b;
	    if (g < min)
	    	min = g;
	    if (b < min)
	    	min = b;
	    
	    float h, s, l = (max + min) / 2;

	    if(max == min)
	    {
	        h = s = 0; // achromatic
	    }
	    else
	    {
	        float d = max - min;
	        
	        s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
	        
	        if (max == r)
	        	h = (g - b) / d + (g < b ? 6 : 0);
	        else if (max == g)
	        	h = (b - r) / d + 2;
	        else
	        	h = (r - g) / d + 4;

	        h /= 6;
	    }
	    
	    return new float[]{h,s,l};
	}
}
