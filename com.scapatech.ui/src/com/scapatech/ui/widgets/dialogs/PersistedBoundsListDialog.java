package com.scapatech.ui.widgets.dialogs;

import java.io.File;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.DialogSettings;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.dialogs.ListDialog;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.Utilities;

public abstract class PersistedBoundsListDialog extends ListDialog
{
	IDialogSettings dialogSettings;
	
	public PersistedBoundsListDialog(Shell shell)
	{
		super(shell);
	}
	
	public IDialogSettings getDialogBoundsSettings()
	{
		if (dialogSettings == null)
		{
			dialogSettings = new DialogSettings(getDialogSettingsRootName());
			
			try
			{
				dialogSettings.load(getDialogSettingsFileName());
			}
			catch (Exception e){}
		}
		
		return dialogSettings;
		
	}
	
	private final String getDialogSettingsFileName()
	{
		return Platform.getStateLocation(ScapaUIPlugin.getDefault().getBundle()).append(getDialogSettingsRootName() + ".xml").toOSString();
	}

	protected String getDialogSettingsRootName()
	{
		return getClass().getName();
	}
	
	public boolean close()
	{
		boolean close = super.close();
		
		String path = null;
		
		try
		{
			path = getDialogSettingsFileName();
			
			if (!new File(path).getParentFile().exists())
				Utilities.stringToFile(path, "");

			dialogSettings.save(path);	
		}
		catch (Throwable t)
		{
			ScapaUIPlugin.DBG.warning(getClass().getSimpleName() + " - Failed to save preferences file: '" + path + "'", t);
		}

		return close;
	}
	
	protected int getDialogBoundsStrategy()
	{
		return Dialog.DIALOG_PERSISTLOCATION | Dialog.DIALOG_PERSISTSIZE;
	}
}
