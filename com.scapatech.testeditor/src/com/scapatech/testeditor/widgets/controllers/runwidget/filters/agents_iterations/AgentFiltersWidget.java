package com.scapatech.testeditor.widgets.controllers.runwidget.filters.agents_iterations;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.IntegerSelector;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

/**
 * This class is no longer used and probably redundant.
 * 
 * @author NeilS
 *
 */
public class AgentFiltersWidget extends Composite
{
	public static final String ALL = "all";
	public static final String ONE = "one";
	
	RunWidget parentRunWidget;
	
	MyIntegerSelector agentSelector;
	MyIntegerSelector iterationSelector;

	public AgentFiltersWidget(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setBackground(parent.getBackground());
		
		setLayout(new GridLayout());
		
		agentSelector = new MyIntegerSelector(this, "Agents", TestEditorImageManager.IMG_AGENT);
		agentSelector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		iterationSelector = new MyIntegerSelector(this, "Iterations", TestEditorImageManager.IMG_ITERATION);
		iterationSelector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
	}
	
	public void updateUI(LogStack logStack) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "updateUI()");
		updateRanges(logStack);
		logStack.finishMethod();
	}
	
	private void updateRanges(LogStack logStack) throws ScapaJapiException, SCException
	{
		CtmRun run = parentRunWidget.getRun();
		
		if (run != null)
		{
			logStack.startMethod(this, "updateRanges()");
		
			String sql;
			StppdbResultSet rs;
			
			// We'll only update the ranges if the selection widget is actually active - these queries are not cheap on a big database.
			
			// Agents
			if (agentSelector.getIntegers().length > 0)
			{
				sql = "SELECT MAX(Population) FROM Components JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId();

				rs = run.stppdbQuery(logStack, null, sql, "GetMaxAgentId");
				
				agentSelector.setRange(1, rs.getCellAsIntWithDefault(0, 0, -1));
			}

			// Iterations
			if (iterationSelector.getIntegers().length > 0)				
			{
				sql = "SELECT MAX(Timings.Iteration) FROM Timings JOIN Timers USING (TimerId) JOIN Sections USING (SectionId) JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId();
				
				rs = run.stppdbQuery(logStack, null, sql, "GetMaxIteration");
				
				iterationSelector.setRange(1, rs.getCellAsIntWithDefault(0, 0, -1));
			}
			
			logStack.finishMethod();
		}
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		agentSelector.setUniqueSettingsId(settingsId);
		iterationSelector.setUniqueSettingsId(settingsId);
	}
	
	// Applies value changes (arising from this widget's controls) to the parent RunWidget 
	private void apply(boolean updateRanges)
	{
		CtmRun run = parentRunWidget.getRun();
		
		if (run != null)
		{
			LogStack logStack = new LogStack(this, "apply(" + (updateRanges?"updateRanges":"") + ")");

			boolean useConch = false;
			boolean gotConch = false;
			try
			{
				if (useConch)
				{
					run.getCtmControllers().requestConch(logStack.methodDesc());	// we need to get the conch (for exclusive access to ControllerConnection, which is not thread-safe)
					gotConch = true;
				}
				
				parentRunWidget.updateStats(logStack, true);
				parentRunWidget.updateTable(logStack, true);
				parentRunWidget.updateLogs(logStack, true);
				
				if (updateRanges)
					updateRanges(logStack);
			}
			catch (Throwable t)
			{
				parentRunWidget.reportUIFailure(t);		
			}
			
			if (gotConch)
				run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
		}
	}
	
	public int [] getFilterAgentIds()
	{
		return agentSelector.getIntegers();
	}
	
	public int [] getFilterIterations()
	{
		return iterationSelector.getIntegers();
	}
	
	class MyIntegerSelector extends Composite implements SelectionListener, IDialogSettingsProvider
	{
		Button allButton, oneButton;
		
		MyIntegerSelectorWidget selector;
		
		String title;
		
		ScapaDialogSettings settings;
		String uniqueSettingsId;
		
		public MyIntegerSelector(Composite parent, String title, String imageId)
		{
			super(parent, SWT.NONE);
			
			this.title = title;
			
			setLayout(new GridLayout());
			((GridLayout)getLayout()).marginHeight = 0;
			((GridLayout)getLayout()).marginWidth = 0;
			
			Group group = new Group(this, SWT.NONE);
			
			group.setText(title);
			
			group.setLayout(new GridLayout());
			group.setLayoutData(new GridData(GridData.FILL_BOTH));
			
			allButton = new Button(group, SWT.RADIO);
			allButton.setText("All");
			allButton.setImage(TestEditorPlugin.img.getImage(imageId));
			allButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			Composite oneComposite = new Composite(group, SWT.NONE);
			oneComposite.setLayout(new GridLayout(2, false));
			((GridLayout)oneComposite.getLayout()).marginHeight = 0;
			((GridLayout)oneComposite.getLayout()).marginWidth = 0;

			oneButton = new Button(oneComposite, SWT.RADIO);
			oneButton.setText("Selected:");
			oneButton.setImage(TestEditorPlugin.img.getImage(imageId));
			
			selector = new MyIntegerSelectorWidget(oneComposite);
			selector.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			oneComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			allButton.addSelectionListener(this);
			oneButton.addSelectionListener(this);
		}
		
		public int [] getIntegers()
		{
			int [] result = new int[0];

			if (oneButton.getSelection())
			{
				result = new int[1];
				result[0] = selector.getValue();
			}
			
			return result;
		}
		
		public void setRange(int minValue, int maxValue)
		{
			selector.setRange(minValue, maxValue);
		}
		
		public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
		public void widgetSelected(SelectionEvent e)
		{
			boolean doIt = false;
			
			if ((doIt = e.getSource() == allButton))
				oneButton.setSelection(!allButton.getSelection());
			else if ((doIt = e.getSource() == oneButton))
				allButton.setSelection(!oneButton.getSelection());
					
			if (doIt)
			{
				selector.setEnabled(oneButton.getSelection());
				
				getSettings().save();
				
				apply(oneButton.getSelection());
			}
		}
		
		public void setUniqueSettingsId(String settingsId)
		{
			this.uniqueSettingsId = settingsId;
			settings = null;		
			getSettings().open();
		}

		public ScapaDialogSettings getSettings()
		{
			return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName() + "_" + title)) : settings;
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			allButton.setSelection(ScapaDialogSettings.getBoolean(settings, ALL, true));
			oneButton.setSelection(!allButton.getSelection());
			
			selector.setValue(ScapaDialogSettings.getInt(settings, ONE, 1));
			selector.setEnabled(oneButton.getSelection());
		}
		
		public void getDialogSettings(IDialogSettings settings)
		{
			settings.put(ALL, allButton.getSelection());
			settings.put(ONE, selector.getValue());
		}
		
		class MyIntegerSelectorWidget extends IntegerSelector
		{
			public MyIntegerSelectorWidget(Composite parent)
			{
				super(parent, true, false, true);
			}
			
			protected void updateContainer(int newValue)
			{
				apply(false);
			}
		}
		
		public void dispose()
		{
			if (selector != null)
				selector.dispose();
			
			super.dispose();
		}
	}
	
	public void dispose()
	{
		if (agentSelector != null)
			agentSelector.dispose();
		
		if (iterationSelector != null)
			iterationSelector.dispose();
		
		super.dispose();
	}
}
