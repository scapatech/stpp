package com.scapatech.ui.widgets;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

public class PersistedTabFolder extends Composite implements IDialogSettingsProvider, SelectionListener
{
	static final String TAB_INDEX = "tab_index";
	
	int index;
	
	ScapaDialogSettings settings;
	
	CTabFolder tabFolder;
	
	String uniqueSettingsId;
	String uniqueSettingsName;
	
	public PersistedTabFolder(Composite parent, int style, String settingsId)
	{
		super(parent, SWT.NONE);
		
		setLayout(new FillLayout());
		
		tabFolder = new CTabFolder(this, style);
		tabFolder.setBorderVisible(true);
		
		uniqueSettingsId = settingsId;

		getSettings().open();
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		
		settings = null;
		
		getSettings().open();
		
		applySettings();
	}
	
	public void setUniqueSettingsName(String usn)
	{
		this.uniqueSettingsName = usn;
	}
	
	private String getUniqueSettingsName()
	{
		return uniqueSettingsName == null ? getClass().getSimpleName() : uniqueSettingsName;
	}
	
	public void applySettings()
	{
		tabFolder.setSelection(index);
	}
	
	public CTabFolder getTabFolder()
	{
		return tabFolder;
	}
	
	public void tabsAdded()
	{
		if (index > getTabFolder().getChildren().length)
			index = getTabFolder().getChildren().length - 1;
		
		getTabFolder().setSelection(index);

		getTabFolder().addSelectionListener(this);
	}

	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getUniqueSettingsName())) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		index = ScapaDialogSettings.getInt(settings, TAB_INDEX, index);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(TAB_INDEX, index);
	}

	public void widgetDefaultSelected(SelectionEvent arg0)
	{
		widgetSelected(arg0);
	}

	public void widgetSelected(SelectionEvent arg0) 
	{
		index = tabFolder.getSelectionIndex();
		
		getSettings().save();
	}
}
