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
	
	RunWidget parentRunWidget;

	SegmentsCheckTree segmentsTree;

	Button useSegmentsButton;
	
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
		
		mainComposite = new Composite(this, SWT.NONE);
		mainComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		mainComposite.setLayout(new StackLayout());
		
		segmentsTree = new SegmentsCheckTree(mainComposite, runWidget);
		segmentsTree.getTreeViewer().getTree().addSelectionListener(this);
		
		noTreeMsgText = new Text(mainComposite, SWT.CENTER | SWT.MULTI);
		noTreeMsgText.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW));
		
		setActive(false);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		useSegmentsButton.setSelection(settings.getBoolean(ACTIVE));
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(ACTIVE, useSegmentsButton.getSelection());
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		segmentsTree.setRun(run);
	}
	
	public void updateUI(LogStack logStack, boolean automatic) throws ScapaJapiException, SCException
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
			segmentsTree.updateUI(logStack, true, automatic);
			
			setActive(useSegmentsButton.getSelection());
		}
		
		if (!topControl.equals(((StackLayout)mainComposite.getLayout()).topControl))
		{
			((StackLayout)mainComposite.getLayout()).topControl = topControl;
			mainComposite.layout();
		}
		
		logStack.finishMethod(TestEditorPlugin.debugger);
	}
	
	public void flushDataCache()
	{
		segmentsTree.flushDataCache();
	}
	
	public boolean isSegmentsTreeVisible()
	{
		return ((StackLayout)mainComposite.getLayout()).topControl == segmentsTree;
	}

	public void setActive(boolean active)
	{
		Color oldColour = segmentsTree.getTreeViewer().getTree().getBackground();
		Color newColour = active ? (parentRunWidget.getTestController() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND) : Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW);
		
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

	public int getIterationsCount(LogStack logStack, boolean automatic, boolean visible) throws ScapaJapiException, SCException
	{
		return segmentsTree.getIterationsCount(logStack, automatic, visible && isSegmentsTreeVisible());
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
	
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		LogStack logStack = new LogStack(this, "widgetSelected()");
		
		boolean updateResultsWidget = false;
		boolean saveSettings = false;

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
		else if (e.getSource() == segmentsTree.getTreeViewer().getTree())
		{
			if (showSegments && e.detail == SWT.CHECK)
			{
				logStack = new LogStack(this, FiltersWidget.showHideDesc(((TreeItem)e.item).getChecked(), "Segment"));
				updateResultsWidget = true;
			}
			
			saveSettings = true;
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
