package com.scapatech.testeditor.widgets.controllers.runwidget.filters.logs;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.verifylisteners.IntegerVerifyListener;
import com.scapatech.utils.logger.LogStack;

public class LogFiltersWidget extends Composite implements IDialogSettingsProvider, SelectionListener, ModifyListener
{
	public static final String USE_TEXT = "use_text";
	public static final String TEXT = "text";
	
	public static final String SET_MAX_LOGS = "set_max_logs";
	public static final String MAX_LOGS = "max_logs";
	
	RunWidget parentRunWidget;
	
	Button [] logTypeButtons = new Button[3];
	
	Button maxLogsButton;
	ToolItem applyMaxLogsItem;
	Text maxLogsText;
	
	Button containingTextButton;
	ToolItem applyContainingTextItem;
	Text containingTextText;
	
	Composite detailsComposite;
	Label detailImageLabel;
	Label detailLabel;
	Text detailText;	
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	public LogFiltersWidget(Composite parent, RunWidget runWidget)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setBackground(parent.getBackground());
		
		setLayout(new GridLayout(1, true));
		
		Composite logLevelsComposite = new Composite(this, SWT.NONE);
		logLevelsComposite.setLayout(new GridLayout(3, false));
		((GridLayout)logLevelsComposite.getLayout()).marginHeight = 0;
		((GridLayout)logLevelsComposite.getLayout()).marginWidth = 0;
		logLevelsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		logTypeButtons[0] = new Button(logLevelsComposite, SWT.CHECK);
		logTypeButtons[0].setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_INFO_TSK));
		logTypeButtons[0].setText("Info");
		
		logTypeButtons[1] = new Button(logLevelsComposite, SWT.CHECK);
		logTypeButtons[1].setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_WARN_TSK));
		logTypeButtons[1].setText("Warning");
		
		logTypeButtons[2] = new Button(logLevelsComposite, SWT.CHECK);
		logTypeButtons[2].setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
		logTypeButtons[2].setText("Error");
		

		Composite maxLogsComposite = new Composite(this, SWT.NONE);
		maxLogsComposite.setLayout(new GridLayout(3, false));
		((GridLayout)maxLogsComposite.getLayout()).marginHeight = 0;
		((GridLayout)maxLogsComposite.getLayout()).marginWidth = 0;
		maxLogsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		maxLogsButton = new Button(maxLogsComposite, SWT.CHECK);
		maxLogsButton.setText("Retrieve only latest");
		
		Composite tmp = new Composite(maxLogsComposite, SWT.NONE);
		tmp.setLayout(new GridLayout(2, false));
		((GridLayout)tmp.getLayout()).marginHeight = 0;
		((GridLayout)tmp.getLayout()).marginWidth = 0;
		((GridLayout)tmp.getLayout()).horizontalSpacing = 0;

		maxLogsText = new Text(tmp, SWT.BORDER);
		maxLogsText.setLayoutData(new GridData());
		((GridData)maxLogsText.getLayoutData()).widthHint = 50;
		
		ToolBar toolbar = new ToolBar(tmp, SWT.FLAT);
	    toolbar.setBackground(getBackground());
	    
	    applyMaxLogsItem = new ToolItem(toolbar, SWT.PUSH);
	    applyMaxLogsItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REFRESH));
	    applyMaxLogsItem.setToolTipText("Apply result set size filter changes...");
		
		Label label = new Label(maxLogsComposite, SWT.NONE);
		label.setText("log records");

		Composite containingTextComposite = new Composite(this, SWT.NONE);
		containingTextComposite.setLayout(new GridLayout(2, false));
		((GridLayout)containingTextComposite.getLayout()).marginHeight = 0;
		((GridLayout)containingTextComposite.getLayout()).marginWidth = 0;
		containingTextComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		containingTextButton = new Button(containingTextComposite, SWT.CHECK);
		containingTextButton.setText("Containing text");
		
		tmp = new Composite(containingTextComposite, SWT.NONE);
		tmp.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		tmp.setLayout(new GridLayout(2, false));
		((GridLayout)tmp.getLayout()).marginHeight = 0;
		((GridLayout)tmp.getLayout()).marginWidth = 0;
		((GridLayout)tmp.getLayout()).horizontalSpacing = 0;

		containingTextText = new Text(tmp, SWT.BORDER);
		containingTextText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		toolbar = new ToolBar(tmp, SWT.FLAT);
	    toolbar.setBackground(getBackground());
		
		applyContainingTextItem = new ToolItem(toolbar, SWT.PUSH);
		applyContainingTextItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REFRESH));
		applyContainingTextItem.setToolTipText("Apply text filter changes...");

		
		detailsComposite = new Composite(this, SWT.NONE);
		detailsComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
        
		detailsComposite.setLayout(new GridLayout());
		
		Composite titleComposite = new Composite(detailsComposite,SWT.NONE);
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleComposite.setLayout(new GridLayout(2, false));
		((GridLayout)titleComposite.getLayout()).marginHeight = 0;
		((GridLayout)titleComposite.getLayout()).marginWidth = 0;
		
		detailImageLabel = new Label(titleComposite, SWT.NONE);
		
		detailLabel = new Label(titleComposite, SWT.NONE);
		detailLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		detailText = new Text(detailsComposite, SWT.BORDER | SWT.WRAP | SWT.V_SCROLL | SWT.MULTI | SWT.READ_ONLY);
		detailText.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setDetails(null, null, null);

		// Add all the listeners
		for (int i=0; i<logTypeButtons.length; i++)
			logTypeButtons[i].addSelectionListener(this);

		maxLogsButton.addSelectionListener(this);
		maxLogsText.addVerifyListener(new IntegerVerifyListener());
		maxLogsText.addModifyListener(this);
		applyMaxLogsItem.addSelectionListener(this);
		
		containingTextButton.addSelectionListener(this);
		containingTextText.addModifyListener(this);
		applyContainingTextItem.addSelectionListener(this);
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		for (int i=0; i<logTypeButtons.length; i++)
			logTypeButtons[i].setSelection(ScapaDialogSettings.getBoolean(settings, logTypeButtons[i].getText(), true));
		
		maxLogsButton.setSelection(ScapaDialogSettings.getBoolean(settings, SET_MAX_LOGS, true));
		setTextWithoutTriggeringListeners(maxLogsText, ScapaDialogSettings.get(settings, MAX_LOGS, "10"));
		maxLogsButton.setData(maxLogsText.getText());
		maxLogsText.setEnabled(maxLogsButton.getSelection());
		enableMaxLogsApplyButton();
		
		containingTextButton.setSelection(ScapaDialogSettings.getBoolean(settings, USE_TEXT, false));
		setTextWithoutTriggeringListeners(containingTextText, ScapaDialogSettings.get(settings, TEXT, ""));
		containingTextButton.setData(containingTextText.getText());
		containingTextText.setEnabled(containingTextButton.getSelection());
		enableContainingTextApplyButton();
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		for (int i=0; i<logTypeButtons.length; i++)
			settings.put(logTypeButtons[i].getText(), logTypeButtons[i].getSelection());
		
		settings.put(USE_TEXT, containingTextButton.getSelection());
		settings.put(TEXT, containingTextText.getText());
		
		settings.put(SET_MAX_LOGS, maxLogsButton.getSelection());
		settings.put(MAX_LOGS, maxLogsText.getText());
	}
	
	public void setRun(LogStack logStack, CtmRun run)
	{
		logStack.startMethod(this, "setRun()");
		
		getLogLevelIds(logStack, run);
			
		setUniqueSettingsId(run.getUniqueSettingsId());
		
		logStack.finishMethod();
	}

	private int [] getLogLevelIds(LogStack logStack, CtmRun run)
	{
		int [] ids = new int[0];
		
		try
		{
			if (run != null)
			{
				StppdbResultSet rs = run.stppdbQuery(logStack, null, "SELECT LogLevelId, Name FROM LogLevelsLookup", "GetLogLevelIds");
				
				int sectionTypeCount = rs.getRowCount(); // Should be 3
				
				for (int i=0; i<sectionTypeCount; i++)	// Associate the section type ids with the 3 section buttons
					for (int j=0; j<logTypeButtons.length; j++)
						if (rs.getCell(i, 1).equals(logTypeButtons[j].getText()))
							logTypeButtons[j].setData(new Integer(rs.getCell(i, 0)));
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return ids;
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		
		settings = null;		
		getSettings().open();
	}
	
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
	public void widgetSelected(SelectionEvent e)
	{
		LogStack logStack = new LogStack(this, "widgetSelected()");
		boolean doIt = false;
		
		
		for (int i=0; i<logTypeButtons.length && !doIt; i++)
			if (doIt = (e.getSource() == logTypeButtons[i]))
				logStack = new LogStack(this, FiltersWidget.showHideDesc(logTypeButtons[i].getSelection(), logTypeButtons[i].getText() + "LevelLogs"));
		
		if (!doIt)
		{
			if ((doIt = e.getSource() == maxLogsButton))
			{
				logStack = new LogStack(this, (maxLogsButton.getSelection() ? "A" : "Dea") + "ctivateMaxLogsFilter");
				
				maxLogsText.setEnabled(maxLogsButton.getSelection());
			}
			else if ((doIt = e.getSource() == applyMaxLogsItem))
			{
				logStack = new LogStack(this, "ApplyMaxLogsFilter");
				
				try
				{
					if (Integer.parseInt(maxLogsText.getText()) == 0)
						setTextWithoutTriggeringListeners(maxLogsText, "1");
				}
				catch (NumberFormatException nfe)
				{
					setTextWithoutTriggeringListeners(maxLogsText, "1");
				}
			}
			else if (e.getSource() == containingTextButton)
			{
				logStack = new LogStack(this, (containingTextButton.getSelection() ? "A" : "Dea") + "ctivateContainingTextFilter");
				
				containingTextText.setEnabled(containingTextButton.getSelection());
				
				doIt = !containingTextText.getText().equals("");
			}
			else if (doIt = e.getSource() == applyContainingTextItem)
				logStack = new LogStack(this, "ApplyContainingTextFilter");
		}
				
		if (doIt)
		{
			getSettings().save();
		
			CtmRun run = parentRunWidget.getRun();
			if (run != null)
			{
				boolean useConch = false;
				boolean gotConch = false;
				try
				{
					if (useConch)
					{
						run.getCtmControllers().requestConch(logStack.methodDesc());
						gotConch = true;
					}
					
					parentRunWidget.updateLogs(logStack, true);
				}
				catch (Throwable t)
				{
					parentRunWidget.reportUIFailure(t);
				}
				
				if (gotConch)
					run.getCtmControllers().relinquishConch(logStack.methodDesc(), false);
			}
			
			if (e.getSource() == maxLogsButton || e.getSource() == applyMaxLogsItem)
			{
				maxLogsButton.setData(maxLogsText.getText());
				
				enableMaxLogsApplyButton();
			}
			else if (e.getSource() == containingTextButton || e.getSource() == applyContainingTextItem)
			{
				containingTextButton.setData(containingTextText.getText());
				
				enableContainingTextApplyButton();
			}
		}
	}
	
	public void modifyText(ModifyEvent e)
	{
		if (e.getSource() == maxLogsText)
			enableMaxLogsApplyButton();
		else if (e.getSource() == containingTextText)
			enableContainingTextApplyButton();
	}
	
	private void enableMaxLogsApplyButton()
	{
		boolean enabled = false;
		
		if (maxLogsButton.getSelection())
		{
			if (!maxLogsText.getText().equals(""))
			{
				try
				{
					Integer.parseInt(maxLogsText.getText());
					
					enabled = maxLogsButton.getData() == null || !maxLogsButton.getData().equals(maxLogsText.getText());
				}
				catch (NumberFormatException nfe){}
			}
		}

		applyMaxLogsItem.setEnabled(enabled);
	}

	private void enableContainingTextApplyButton()
	{
		boolean enabled = false;
		
		if (containingTextButton.getSelection())
			enabled = !containingTextText.getText().equals("") && (containingTextButton.getData() == null || !containingTextButton.getData().equals(containingTextText.getText()));
		
		applyContainingTextItem.setEnabled(enabled);
	}

	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public int [] getFilterLevelIds()
	{
		ArrayList<Integer> checkedLogLevels = new ArrayList<Integer>();
		
		for (int i=0; i<logTypeButtons.length; i++)
			if (logTypeButtons[i].getSelection() && logTypeButtons[i].getData() != null && logTypeButtons[i].getData() instanceof Integer)
				checkedLogLevels.add((Integer)logTypeButtons[i].getData());
		
		int [] result = new int[checkedLogLevels.size()];
				
		for (int i=0; i<result.length; i++)
			result[i] = checkedLogLevels.get(i).intValue();
		
		return result;
	}
	
	public String getFilterText()
	{
		return containingTextButton.getSelection() ? containingTextText.getText() : null;
	}
	
	public int getFilterMaxLogs()
	{
		return maxLogsButton.getSelection() ? Integer.parseInt(maxLogsText.getText()) : 0;
	}
	
	public void setDetails(Image img, String label, String msg)
	{
		detailImageLabel.setImage(img);
		
		if (img == null && (label == null || label.equals("")) && (msg == null || msg.equals("")))
		{
			detailLabel.setEnabled(false);
			detailText.setEnabled(false);

			detailLabel.setText("No log record selected");
			detailText.setText("");
		}
		else
		{
			detailLabel.setEnabled(true);
			detailText.setEnabled(true);

			detailLabel.setText(label == null ? "" : label);
			detailText.setText(msg == null ? "" : msg);
		}

		detailsComposite.layout(true);
	}
	
	private void setTextWithoutTriggeringListeners(Text text, String string)
	{
		text.removeModifyListener(this);
		text.setText(string);
		text.addModifyListener(this);
	}
}
