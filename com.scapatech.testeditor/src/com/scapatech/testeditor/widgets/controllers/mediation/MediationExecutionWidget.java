package com.scapatech.testeditor.widgets.controllers.mediation;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class MediationExecutionWidget extends Composite implements SelectionListener
{
	static final String START_TIMER_TOOLTIP		= "Start a new Timer.";
	static final String STOP_TIMER_TOOLTIP 		= "Stop currently selected active Timers.";

	ComponentMediation mediation;
	
	Text text;
	TimersTable timersTable;
	ToolItem startTimerButton, stopTimerButton;
	
	boolean enabled;
	
	public MediationExecutionWidget(Composite parent, ComponentMediation mediation)
	{
		super(parent, SWT.NONE);
		
		this.mediation = mediation;
		
		setLayout(new GridLayout());
		
		if (mediation.isTimeable())
		{
			PersistedSashForm sash = new PersistedSashForm(this, SWT.HORIZONTAL, "RunMediatorExecutionWidgetSash", new int[]{60,40});		
	        sash.setLayoutData(new GridData(GridData.FILL_BOTH));
	        sash.setBackground(parent.getBackground());
	        
	        text = new Text(sash.getSashForm(), SWT.WRAP | SWT.V_SCROLL | SWT.BORDER | SWT.MULTI | SWT.READ_ONLY);
	        
	        Composite timersComposite = new Composite(sash.getSashForm(), SWT.NONE);
	        timersComposite.setLayout(new GridLayout(2, false));
	        ((GridLayout)timersComposite.getLayout()).marginWidth = 0;
	        ((GridLayout)timersComposite.getLayout()).marginHeight = 0;
	        
			timersTable = new TimersTable(timersComposite);
			timersTable.setLayoutData(new GridData(GridData.FILL_BOTH));
			
		    ToolBar toolbar = new ToolBar(timersComposite, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
		    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		    toolbar.setBackground(getBackground());
		    
		    startTimerButton = new ToolItem(toolbar, SWT.PUSH);
		    startTimerButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		    startTimerButton.addSelectionListener(this);
		    startTimerButton.setToolTipText(START_TIMER_TOOLTIP);
		    startTimerButton.setEnabled(enabled);
	        
		    stopTimerButton = new ToolItem(toolbar, SWT.PUSH);
		    stopTimerButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_STOP));
		    stopTimerButton.addSelectionListener(this);
		    stopTimerButton.setToolTipText(STOP_TIMER_TOOLTIP);
		    stopTimerButton.setEnabled(enabled);

			sash.setDisabledAutoResizeControl(timersComposite);
			sash.sashesAdded();
		}
		else
		{
			text = new Text(this, SWT.WRAP | SWT.BORDER | SWT.MULTI | SWT.READ_ONLY);
			text.setLayoutData(new GridData(GridData.FILL_BOTH));
		}
		
		text.setText("Press Start to run " + mediation.getName() + "...");
	}
	
	void enableButtons()
	{
		if (mediation.isTimeable())
		{
			if (enabled)
			{
				if (!startTimerButton.isEnabled())
					startTimerButton.setEnabled(true);
				
				List selected = timersTable.getSelectedObjects();
				
				boolean stopEnabled = true;
				
				if (selected == null || selected.size() == 0)
					stopEnabled = false;
				else
				{
					int runningTimersCount = 0;
					
					for (int i=0; i<selected.size() && runningTimersCount == 0; i++)
						if (((MediationTimer)selected.get(i)).isRunning())
							runningTimersCount++;
					
					stopEnabled = runningTimersCount > 0;
				}
				
				stopTimerButton.setEnabled(stopEnabled);
			}
			else
			{
				if (startTimerButton.isEnabled())
					startTimerButton.setEnabled(false);
				if (stopTimerButton.isEnabled())
					stopTimerButton.setEnabled(false);
			}
		}
	}
	
	class TimersTable extends TableAdapter
	{
		ArrayList<String> timers = new ArrayList<String>();
		
		public TimersTable(Composite parent)
		{
			super(parent, SWT.FULL_SELECTION | SWT.MULTI, true, null);
			
			getTableViewer().getTable().setHeaderVisible(true);
			getTableViewer().getTable().setLinesVisible(false);
		}

		public TreebleColumn[] getColumns()
		{
			return new TreebleColumn []{new TreebleColumn("Timers", TreebleColumn.EXPAND_AUTO, false)};
		}
		
		public Object[] getElements(Object inputObject)
		{
			return mediation.getTimers();
		}
		
		public String getStringValue(Object element, int column)
		{
			return ((MediationTimer)element).getName();
		}
		
		public Image getColumnImage(Object element, int column)
		{
			return TestEditorImageManager.INSTANCE.getImage(((MediationTimer)element).isRunning() ? TestEditorImageManager.IMG_START_TIMER : TestEditorImageManager.IMG_STOP_TIMER);
		}
		
		public void selectionChanged(SelectionChangedEvent e)
		{
			super.selectionChanged(e);
			
			if (enabled)
				enableButtons();
		}
	}
	
	public void appendText(String s)
	{
		text.append(s);
	}
	
	public void clearText()
	{
		text.setText("");
	}
	
	public void refreshTimersTable()
	{
		if (mediation.isTimeable)
		{
			int [] selectedIndices =  timersTable.getTableViewer().getTable().getSelectionIndices();
			timersTable.refresh();
			timersTable.getTableViewer().getTable().setSelection(selectedIndices);
			enableButtons();
		}
	}

	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent evt)
	{
		Object o = evt.getSource();
		
		try
		{
			if (o == startTimerButton)
				startTimer();
			else if (o == stopTimerButton)
				stopTimers();
		}
		catch (ScapaJapiException e)
		{
			MessageDialog.openError(getShell(), "Cannot " + (o == startTimerButton ? "start" : "stop") + " timer in " + mediation.getName(), e.getMessage());
		}
	}
	
	void startTimer() throws ScapaJapiException
	{
		InputDialog dialog = new InputDialog(getShell(), "Start Timer", TestEditorPlugin.getString("NAME"), "", new TimerNameValidator());
		dialog.open();
		
		if (dialog.getReturnCode() == InputDialog.OK)
		{
			mediation.startTimer(dialog.getValue());
			
			timersTable.refresh();
			timersTable.getTableViewer().getTable().setSelection(timersTable.getTableViewer().getTable().getItemCount() - 1);
			enableButtons();
		}
	}
	
	void stopTimers() throws ScapaJapiException
	{
		List<?> selection = timersTable.getSelectedObjects();
		
		if (selection.size() > 0)
		{
			StringBuffer failuresMsg = new StringBuffer();
			
			int [] selectedIndices = timersTable.getTableViewer().getTable().getSelectionIndices();
			
			try
			{
				for (int i=0; i<selection.size(); i++)
					mediation.stopTimer(((MediationTimer)selection.get(i)).getName());
			}
			catch (ScapaJapiException e)
			{
				failuresMsg.append((failuresMsg.length() > 0 ? "\n" : "") + e.getMessage());
			}
			
			timersTable.refresh();
			timersTable.getTableViewer().getTable().setSelection(selectedIndices);
			enableButtons();
			
			if (failuresMsg.length() > 0)
				throw new ScapaJapiException(SCProtocol.USEAGE_ERR, failuresMsg.toString());
		}
	}

	class TimerNameValidator implements IInputValidator
	{
		public String isValid(String newText)
		{
			return mediation.findTimer(newText) == null ? null : "Timer '" + newText + "' already exists.";
		}
	}
	
	public void enableExecution(boolean enabled)
	{
		this.enabled = enabled;
		enableButtons();
	}
}
