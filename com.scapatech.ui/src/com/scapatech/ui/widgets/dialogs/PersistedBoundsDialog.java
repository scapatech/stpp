package com.scapatech.ui.widgets.dialogs;

import java.io.File;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.DialogSettings;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.Utilities;

public abstract class PersistedBoundsDialog extends Dialog
{
	IDialogSettings dialogSettings;
	String uniqueSettingsId;
	
	public PersistedBoundsDialog(Shell shell)
	{
		this(shell, null);
	}

	public PersistedBoundsDialog(Shell shell, String uniqueSettingsId)
	{
		super(shell);
		
		this.uniqueSettingsId = uniqueSettingsId;
		
		setShellStyle(getShellStyle() | SWT.RESIZE);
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
		return uniqueSettingsId == null ? getClass().getName() : uniqueSettingsId;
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
			
			getDialogBoundsSettings().save(path);	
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
