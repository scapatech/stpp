package com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.IntegerSelector;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public class PeriodFiltersWidget extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String MAXTIME_USE_LATEST = "maxtime_use_latest";
	RunWidget parentRunWidget;
	
	MyIntegerSelector periodSizeSelector;
	MyIntegerSelector periodCountSelector;
	MyIntegerSelector maxTimeSelector;
	Button latestMaxTimeButton;
	Button customMaxTimeButton;
	Label latestMaxTimeLabel;
	
	CtmRun run;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	public PeriodFiltersWidget(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setBackground(parent.getBackground());
		
		setLayout(new GridLayout(3, false));
		
		Label label = new Label(this, SWT.NONE);
		label.setText("Period Size:");
		
		periodSizeSelector = new MyIntegerSelector(this, "period_size:", TestEditorImageManager.IMG_LASSIE);
		periodSizeSelector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		periodSizeSelector.configureSlider(1, 1000, 1, 30, 1);
		
		Combo timeUnitsCombo = new Combo(this, SWT.READ_ONLY);
		timeUnitsCombo.setItems(new String[]{"Seconds", "Minutes", "Hours"});
		timeUnitsCombo.select(0);

		label = new Label(this, SWT.NONE);
		label.setText("Period Count:");

		periodCountSelector = new MyIntegerSelector(this, "period_count", TestEditorImageManager.IMG_LASSIE);
		periodCountSelector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)periodCountSelector.getLayoutData()).horizontalSpan = 2;
		periodCountSelector.configureSlider(1,1000, 1, 20, 1);
		
		Group maxTimeGroup = new Group(this, SWT.NONE);
		maxTimeGroup.setText("Max Time");
		maxTimeGroup.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)maxTimeGroup.getLayoutData()).horizontalSpan = 3;
		maxTimeGroup.setLayout(new GridLayout(2, false));
		
		latestMaxTimeButton = new Button(maxTimeGroup, SWT.RADIO);
		latestMaxTimeButton.setText("Use Latest:");
			
		latestMaxTimeLabel = new Label(maxTimeGroup, SWT.LEFT);
		latestMaxTimeLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//latestMaxTimeLabel.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_CYAN));
		
		customMaxTimeButton = new Button(maxTimeGroup, SWT.RADIO);
		customMaxTimeButton.setText("Use Custom:");
		
		maxTimeSelector = new MyIntegerSelector(maxTimeGroup, "period_custom_maxtime", TestEditorImageManager.IMG_LASSIE);
		maxTimeSelector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Combo maxTimeUnitsCombo = new Combo(maxTimeGroup, SWT.READ_ONLY);
		maxTimeUnitsCombo.setItems(new String[]{"Seconds", "Minutes", "Hours"});
		maxTimeUnitsCombo.select(0);
		maxTimeUnitsCombo.setLayoutData(new GridData(SWT.END, SWT.CENTER, false, false, 2, 1));
		
		latestMaxTimeButton.addSelectionListener(this);
		customMaxTimeButton.addSelectionListener(this);
	}
	
	public int getPeriodSize()
	{
		return periodSizeSelector.getSelectedValue() * 1000;
	}
	
	public int getPeriodCount()
	{
		return periodCountSelector.getSelectedValue();
	}
	
	public int getMaxTime()
	{
		return customMaxTimeButton.getSelection() ? maxTimeSelector.getSelectedValue() * 1000 : 0;
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();

		periodSizeSelector.setUniqueSettingsId(settingsId);
		periodCountSelector.setUniqueSettingsId(settingsId);
		maxTimeSelector.setUniqueSettingsId(settingsId);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		boolean useLatest = ScapaDialogSettings.getBoolean(settings, MAXTIME_USE_LATEST, true);
		latestMaxTimeButton.setSelection(useLatest);
		customMaxTimeButton.setSelection(!useLatest);
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(MAXTIME_USE_LATEST, !customMaxTimeButton.getSelection());
	}	

	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void setRun(CtmRun run)
	{
		this.run = run;
		
		setUniqueSettingsId(run.getUniqueSettingsId());
		getSettings().open();
		
		//updateRanges();
	}
	
	public void updateUI(LogStack logStack)
	{
		logStack.startMethod(this, "updateUI()");
		updateRanges(logStack);
		logStack.finishMethod();
	}
	
	private void updateRanges(LogStack logStack)
	{
		logStack.startMethod(this, "updateRanges()");
		
		try
		{
			// Agents
			String sql = "SELECT MAX(Timings.FinishTime)/1000 FROM Timings JOIN Timers USING (TimerId) JOIN Sections USING (SectionId) JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId();

			StppdbResultSet rs = run.stppdbQuery(logStack, null, sql, "GetLatestTimingTime");
			
			if (rs != null && rs.getRowCount() > 0)
			{
				int latestTimeStamp = rs.getCellAsIntWithDefault(0, 0, 0);
				
				latestMaxTimeLabel.setText("" + latestTimeStamp + " seconds (since test started)");
				
				maxTimeSelector.setRange(0, latestTimeStamp);// .configureSlider(0, latestTimeStamp, 0, latestTimeStamp, 1);
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		logStack.finishMethod();
	}
	
	class MyIntegerSelector extends Composite implements IDialogSettingsProvider
	{
		static final String VALUE = "value";
		
		MyIntegerSelectorWidget selector;
		
		String id;
		
		ScapaDialogSettings settings;
		String uniqueSettingsId;
		
		public MyIntegerSelector(Composite parent, String id, String imageId)
		{
			super(parent, SWT.NONE);
			
			this.id = id;
			
			setLayout(new GridLayout());
			((GridLayout)getLayout()).marginHeight = 0;
			((GridLayout)getLayout()).marginWidth = 0;
			
			selector = new MyIntegerSelectorWidget(this);
			selector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		}
		
		public int getSelectedValue()
		{
			return selector.getValue();
		}
		
		public void setRange(int minValue, int maxValue)
		{
			selector.setRange(minValue, maxValue);
		}
		
		public void configureSlider(int minValue, int maxValue, int minVisible, int maxVisible, int resolution)
		{
			selector.configureSlider(minValue, maxValue, minVisible, maxVisible, resolution);
		}

		public void setUniqueSettingsId(String settingsId)
		{
			this.uniqueSettingsId = settingsId;
			settings = null;		
			getSettings().open();
		}

		public ScapaDialogSettings getSettings()
		{
			return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName() + "_" + id)) : settings;
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			selector.setValue(ScapaDialogSettings.getInt(settings, VALUE, 10));
		}
		
		public void getDialogSettings(IDialogSettings settings)
		{
			settings.put(VALUE, selector.getValue());
		}
		
		class MyIntegerSelectorWidget extends IntegerSelector
		{
			public MyIntegerSelectorWidget(Composite parent)
			{
				super(parent, true, true, false);
			}
			
			protected void updateContainer(int newValue)
			{
				getSettings().save();
				
				parentRunWidget.updateUI(false);
			}
		}
	}

	public void widgetDefaultSelected(SelectionEvent e) {widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		Object source = e.getSource();

		if (source instanceof Button && ((Button)source).getSelection())
			getSettings().save();
	}
}
