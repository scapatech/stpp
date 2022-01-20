package com.scapatech.mediator.ThinClient;

import org.eclipse.jface.wizard.WizardDialog;
import org.eclipse.jface.wizard.IWizard;
import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.graphics.Cursor;

import java.io.FileNotFoundException;
import java.io.IOException;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.TestEditorPlugin;

public class ImportLoginsWizardDialog extends WizardDialog
{
	Cursor waitCursor;
		
	public ImportLoginsWizardDialog(Shell shell, IWizard wizard)
	{
		super(shell, wizard);
		TestEditorPlugin.DBG.info("Import Logins Wizard constructor");
		
		this.setMinimumPageSize(400, 400);
	}
		
	public void showPage(IWizardPage page)
	{
		if (page == ((ImportLoginsWizard)this.getWizard()).getMappingPage())
		{
			setWaitCursor(true);
				
			try
			{
				((ImportLoginsWizard)this.getWizard()).getMappingPage().displayVariantsFile();
				super.showPage(page);
			}
			catch (FileNotFoundException e)
			{
				TestEditorPlugin.DBG.error("File Not Found Exception caught when trying to open file");
				TestEditorPlugin.DBG.logVisibleError(e,"File Not Found Exception caught when trying to open file",false);
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("IMPRT_LOG_WIZ_DIA_MSG_CANT_OPEN_FILE"), TestEditorPlugin.getString("IMPRT_LOG_WIZ_DIA_MSG_CANT_OPEN_FILE1" , ((ImportLoginsWizard)this.getWizard()).getFileSelectionPage().getFile()) + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());					
			}
			catch (IOException e)
			{
				TestEditorPlugin.DBG.error("IO Exception caught when trying to open file");
				TestEditorPlugin.DBG.logVisibleError(e,"IO Exception caught when trying to open file",false);
				
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("IMPRT_LOG_WIZ_DIA_MSG_CANT_OPEN_FILE"), TestEditorPlugin.getString("IMPRT_LOG_WIZ_DIA_MSG_CANT_OPEN_FILE1" , ((ImportLoginsWizard)this.getWizard()).getFileSelectionPage().getFile()) + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());					
			}
				
			setWaitCursor(false);
		}
		else
		{
			super.showPage(page);
		}
	}
		
	public void setWaitCursor(boolean wait)
	{
		if (wait && waitCursor == null)
			waitCursor = new Cursor(getContents().getDisplay(), SWT.CURSOR_WAIT);
		
		getContents().setCursor(wait ? waitCursor : null);
	}
		
	public void disposeCursor()
	{
		if (waitCursor != null) waitCursor.dispose();
	}
}
