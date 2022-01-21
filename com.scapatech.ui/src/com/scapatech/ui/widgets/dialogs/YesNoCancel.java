package com.scapatech.ui.widgets.dialogs;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Shell;

public class YesNoCancel
{
	public static int open(Shell shell, String title, String message)
	{
		MessageDialog dialog = new MessageDialog(shell, title, null, message, MessageDialog.QUESTION, new String[]{IDialogConstants.YES_LABEL, IDialogConstants.NO_LABEL, IDialogConstants.CANCEL_LABEL}, SWT.NONE);
		
		return dialog.open();
	}
}
