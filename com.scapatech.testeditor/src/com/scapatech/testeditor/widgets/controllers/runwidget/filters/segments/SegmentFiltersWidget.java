package com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments;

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
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.logger.LogStack;

public class SegmentFiltersWidget extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String ACTIVE = "active";
	static final String MODE = "mode";
	
	RunWidget parentRunWidget;

	SegmentsCheckTree segmentsTree;
	PeriodFiltersWidget periodFiltersWidget;
	
	Button useSegmentsButton;
	
	//Button [] modeButtons = new Button[3];
	String [] buttonNames = new String[]{"Selected", "Typed", "Periodic"};
	String [] buttonIds = new String[]{IFilters.SELECTED_MODE, IFilters.TYPED_MODE, IFilters.PERIODIC_MODE};
	
	//Control [] modeWidgets = new Control[3];
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	Composite mainComposite;
	
	Text noTreeMsgText;

	public SegmentFiltersWidget(Composite parent, RunWidget runWidget)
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
		
		useSegmentsButton = new Button(buttonsComposite, SWT.CHECK);
		useSegmentsButton.setToolTipText("Show/Hide effects of all selected Segments");
		useSegmentsButton.addSelectionListener(this);
		
		/*
		for (int i=0; i<modeButtons.length; i++)
		{
			modeButtons[i] = new Button(buttonsComposite, SWT.RADIO);
			modeButtons[i].setText(buttonNames[i]);
			modeButtons[i].setData(buttonIds[i]);
			modeButtons[i].addSelectionListener(this);
			
			if (i>0)
				modeButtons[i].setEnabled(false);
		}
		*/
		
		mainComposite = new Composite(this, SWT.NONE);
		mainComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		mainComposite.setLayout(new StackLayout());
		
		segmentsTree = new SegmentsCheckTree(mainComposite, runWidget);
		segmentsTree.getTreeViewer().getTree().addSelectionListener(this);
		
		noTreeMsgText = new Text(mainComposite, SWT.CENTER | SWT.MULTI);
		noTreeMsgText.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));

		/*
		
		Label typeLabel = new Label(mainComposite, SWT.NONE);
		typeLabel.setText("Segments selected by Type/Priority");		

		periodFiltersWidget = new PeriodFiltersWidget(mainComposite, runWidget);
		
		modeWidgets[0] = segmentsTree;//selectedSegmentsWidget;
		modeWidgets[1] = typeLabel;
		modeWidgets[2] = periodFiltersWidget;
		*/
		
		setActive(false);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		useSegmentsButton.setSelection(settings.getBoolean(ACTIVE));
		
		String mode = settings.get(MODE);
		
		if (mode == null || (!mode.equalsIgnoreCase(IFilters.TYPED_MODE) && !mode.equalsIgnoreCase(IFilters.PERIODIC_MODE)))
			mode = IFilters.SELECTED_MODE;
		
		/*
		boolean modeSelected = false;
		for (int i=0; i<modeButtons.length; i++)
		{
			modeButtons[i].setSelection(mode.equalsIgnoreCase((String)modeButtons[i].getData()));
			if (modeButtons[i].getSelection())
				modeSelected = true;
		}
		
		if (!modeSelected)
			modeButtons[0].setSelection(true);
		*/
		
		setMode();
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(ACTIVE, useSegmentsButton.getSelection());
		settings.put(MODE, IFilters.SELECTED_MODE);
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		segmentsTree.setRun(run);
		//periodFiltersWidget.setRun(run);
	}
	
	/*
	public void updateUI(boolean automatic) throws ScapaJapiException
	{
		segmentsTree.scapaJapiRefresh(!automatic);
		//periodFiltersWidget.updateUI();
		
		setActive(useSegmentsButton.getSelection());
	}
	*/
	
	public void updateUI(LogStack logStack, boolean automatic) throws ScapaJapiException
	{
		logStack.startMethod(this, "updateUI()", true);
		
		Control topControl = segmentsTree;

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
			segmentsTree.scapaJapiRefresh(logStack, !automatic);
			
			setActive(useSegmentsButton.getSelection());
		}
		
		if (!topControl.equals(((StackLayout)mainComposite.getLayout()).topControl))
		{
			((StackLayout)mainComposite.getLayout()).topControl = topControl;
			mainComposite.layout();
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}

	public void setActive(boolean active)
	{
		Color oldColour = segmentsTree.getTreeViewer().getTree().getBackground();
		Color newColour = active ? (parentRunWidget.getRunningTest() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND) : Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW);
		
		if (!newColour.equals(oldColour))
			segmentsTree.getTreeViewer().getTree().setBackground(newColour);
	}
	
	public void customiseSegment(long segmentId, int startTime, int finishTime) throws ScapaJapiException, SCException
	{
		segmentsTree.customiseSegment(segmentId, startTime, finishTime);
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		settings = null;		
		getSettings().open();
	}
	
	public int [] getCheckedSegmentIds()
	{
		return segmentsTree.getCheckedSegmentIds();
	}

	public int [] getCheckedTestSegmentIds()
	{
		return segmentsTree.getCheckedTestSegmentIds();
	}

	public int [] getCheckedComponentSegmentIds(int componentId)
	{
		return segmentsTree.getCheckedComponentSegmentIds(componentId);
	}

	public SegmentData getSegmentData(LogStack logStack, int segmentId)
	{
		return segmentsTree.getSegmentData(logStack, segmentId);
	}

	int getSelectedModeIndex()
	{
		/*
		for (int i=0; i<modeButtons.length; i++)
			if (modeButtons[i].getSelection())
				return i;
		*/
		return 0;
	}

	Button getSelectedButton()
	{
		return null;//modeButtons[getSelectedModeIndex()];
	}
	
	public String getMode()
	{
		//return useSegmentsButton.getSelection() ? (String)getSelectedButton().getData() : IFilters.SELECTED_MODE;
		return IFilters.SELECTED_MODE;
	}
	
	public boolean getUseSegments()
	{
		return useSegmentsButton.getSelection() && !isBlocked();
	}
	
	private boolean isBlocked()
	{
		return ((StackLayout)mainComposite.getLayout()).topControl != segmentsTree;
	}
	
	public int getFilterPeriodSize()
	{
		return periodFiltersWidget.getPeriodSize();
	}

	public int getFilterPeriodCount() 
	{
		return periodFiltersWidget.getPeriodCount();
	}
	
	public long getFilterPeriodMaxTime()
	{
		return periodFiltersWidget.getMaxTime();
	}

	void setMode()
	{
		/*
		((StackLayout)mainComposite.getLayout()).topControl = modeWidgets[getSelectedModeIndex()];
		mainComposite.layout();
		*/
	}
	
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		LogStack logStack = new LogStack(this, "widgetSelected()");
		
		boolean handled = false;
		boolean updateResultsWidget = false;
		boolean saveSettings = false;

		/*
		for (int i=0; i<modeButtons.length && !handled; i++)
		{
			if (handled = e.getSource() == modeButtons[i])
			{
				if (modeButtons[i].getSelection())	// Only do anything on button selects (not on de-selects).
				{
					logStack = new LogStack(this, modeButtons[i].getText() + "SegmentsModeSelected");
					
					updateResultsWidget = true;
					saveSettings = true;
					
					setMode();
				}
			}
		}
		*/

		if (!handled)
		{
			boolean showSegments = useSegmentsButton.getSelection();
			
			if (e.getSource() == useSegmentsButton)
			{
				logStack = new LogStack(this, FiltersWidget.showHideDesc(showSegments, "Segments"));
				
				if (!isBlocked())
				{
					updateResultsWidget = true;
					setActive(useSegmentsButton.getSelection());
				}
				
				saveSettings = true;
				
			}
			else if (showSegments && e.getSource() == segmentsTree.getTreeViewer().getTree())
			{
				if (e.detail == SWT.CHECK)
				{
					logStack = new LogStack(this, FiltersWidget.showHideDesc(((TreeItem)e.item).getChecked(), "Segment"));
					
					updateResultsWidget = true;
					saveSettings = true;
				}
			}
		}
		
		if (updateResultsWidget)
		{
			parentRunWidget.updateStats(logStack, false);
			parentRunWidget.updateTable(logStack, true);
		}
		
		if (saveSettings)
			getSettings().save();
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void dispose () 
	{
		segmentsTree.dispose();
		super.dispose();
	}
}
