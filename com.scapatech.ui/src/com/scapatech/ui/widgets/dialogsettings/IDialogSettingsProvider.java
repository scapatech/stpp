package com.scapatech.ui.widgets.dialogsettings;

import org.eclipse.jface.dialogs.IDialogSettings;

public interface IDialogSettingsProvider
{
	public void putDialogSettings(IDialogSettings settings);

	public void getDialogSettings(IDialogSettings settings);
}
