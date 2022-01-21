package com.scapatech.utils.swt;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Frame;
import java.awt.Panel;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.SWT;
import org.eclipse.swt.awt.SWT_AWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

public class DialogProvider
{
	public static DialogProvider instance;
	private static Shell shell;
	
	public DialogProvider(Shell sh)
	{
		instance = this;
		shell = sh;
	}
	
	public static void displayErrorDialog(String title, String msg)
	{
		shell.getDisplay().syncExec(new MessageDialogLauncher(shell, title, msg, MessageDialogLauncher.ERROR));
	}

	public static void displayErrorDialog(Shell shell, String title, String msg)
	{
		shell.getDisplay().syncExec(new MessageDialogLauncher(shell, title, msg, MessageDialogLauncher.ERROR));
	}
	
	public static boolean displayConfirmDialog(Shell shell, String title, String msg)
	{
		MessageDialogLauncher launcher = new MessageDialogLauncher(shell, title, msg, MessageDialogLauncher.ERROR);
		shell.getDisplay().syncExec(launcher);
		return launcher.getResult();
	}
	
	public static void displayInformationDialog(Shell shell, String title, String msg)
	{
		shell.getDisplay().syncExec(new MessageDialogLauncher(shell, title, msg, MessageDialogLauncher.INFORMATION));
	}

	public static boolean displayQuestionDialog(Shell shell, String title, String msg)
	{
		MessageDialogLauncher launcher = new MessageDialogLauncher(shell, title, msg, MessageDialogLauncher.QUESTION);
		shell.getDisplay().syncExec(launcher);
		return launcher.getResult();
	}
	
	public static void displayWarningDialog(Shell shell, String title, String msg)
	{
		shell.getDisplay().syncExec(new MessageDialogLauncher(shell, title, msg, MessageDialogLauncher.WARNING));
	}
	
	public static String getStringFromDialog(Shell shell, String title, String message, String initialValue)
	{
		MyInputDialog inputDialog = new MyInputDialog(shell, title, message, initialValue);
		
		shell.getDisplay().syncExec(new DialogLauncher(inputDialog));
		
		if (inputDialog.ok)
		{
			return inputDialog.getValue();
		}
		
		return null;
	}
	
	public static void launchDialog(Shell shell, Dialog dialog)
	{
		shell.getDisplay().syncExec(new DialogLauncher(dialog));
	}
	
	static class MessageDialogLauncher implements Runnable
	{
		public static final int ERROR = 0;
		public static final int CONFIRM = 1;
		public static final int INFORMATION = 2;
		public static final int QUESTION = 3;
		public static final int WARNING = 4;

		Shell shell;
		String title, message;		
		int style;
		boolean result = true;
		
		public MessageDialogLauncher(Shell shell, String title, String message, int style)
		{
			this.shell = shell;
			this.style = style;
			this.title = title;
			this.message = message;
		}
		
		public void run()
		{
			switch (style)
			{
				case ERROR:
					MessageDialog.openError(shell, title, message);
					break;
				case CONFIRM:
					result = MessageDialog.openConfirm(shell, title, message);
					break;
				case INFORMATION:
					MessageDialog.openInformation(shell, title, message);
					break;
				case QUESTION:
					result = MessageDialog.openQuestion(shell, title, message);
					break;
				case WARNING:
					MessageDialog.openWarning(shell, title, message);
					break;
			}
		}
		
		public boolean getResult()
		{
			return result;
		}
	}
	
	static class MyInputDialog extends InputDialog
	{
		public boolean ok = false;

		public MyInputDialog(Shell parentShell, String dialogTitle, String dialogMessage, String initialValue)
		{
			super(parentShell, dialogTitle, dialogMessage, initialValue, null); 		
		}
		
		public void okPressed()
		{
			ok = true;
			super.okPressed();
		}
	}
	
	static class DialogLauncher implements Runnable
	{
		org.eclipse.jface.dialogs.Dialog dialog;
		
		public DialogLauncher(Dialog dialog)
		{
			this.dialog = dialog;
		}
		
		public void run()
		{
			dialog.open();
		}
	}
	
	public static boolean displayComponentDialog(Shell shell, String title, Component component, int width, int height)
	{
		ComponentDialogLauncher launcher = new ComponentDialogLauncher(shell, component, width, height);
		shell.getDisplay().syncExec(launcher);
		
		return launcher.ok;
	}

	static class ComponentDialogLauncher implements Runnable
	{
		Shell shell;
		Component component;
		int width = 100, height = 100;
		
		public boolean ok = false;
		
		public ComponentDialogLauncher(Shell shell, Component component, int width, int height)
		{
			this.component = component;
			this.shell = shell;	
			this.width = width;
			this.height = height;
		}
		
		public void run()
		{
			ComponentDialog dialog = new ComponentDialog(shell, component, width, height);
			
			dialog.open();
			
			ok = (dialog.getReturnCode() == Window.OK);
			
			System.out.println("ComponentDialogLauncher ok = " + ok);
		}
	}
	
	static class ComponentDialog extends Dialog
	{
		Component component;
		int width = 100, height = 100;
				
		public ComponentDialog(Shell shell, Component component, int width, int height)
		{
			super(shell);
			
			this.component = component;
			this.width = width;
			this.height = height;
		}
	
		public org.eclipse.swt.graphics.Point getInitialSize()
		{
			return new org.eclipse.swt.graphics.Point(width, height);
		}
			
		public Control createDialogArea(Composite parent)
		{
			//Composite composite = (Composite)super.createDialogArea(parent);
			Composite composite = new Composite(parent, SWT.EMBEDDED);
			composite.setLayoutData(new GridData(GridData.FILL_BOTH));
			composite.setLayout(new FillLayout());

			// SWT_AWT API has changed in 3.0M3 - this (I think) performs the same thing...
			// as new_Panel
			
			java.awt.Frame frame = (Frame) SWT_AWT.new_Frame(composite);
	        frame.setLayout(new BorderLayout());
	        Panel panel = new java.awt.Panel();
	        frame.add(panel, "Center");

			panel.setLayout(new BorderLayout());

			try
			{
				panel.add("Center", component);
			}
			catch (Exception e)
			{
				System.out.println(e.getClass().getName() + e.getMessage());
				
			}
			
			return composite;
		}
	}

	public static ProgressDialog displayProgressDialog(Shell shell, String title, Component component, int width, int height)
	{
		ProgressDialog dialog = new ProgressDialog(shell, component, width, height);

		shell.getDisplay().syncExec(new ProgressDialogLauncher(dialog));
		
		return dialog;
	}

	static class ProgressDialogLauncher implements Runnable
	{
		ProgressDialog dialog;
		public ProgressDialogLauncher(ProgressDialog dialog)
		{
			this.dialog = dialog;
		}
		
		public void run()
		{
			dialog.open();
		}
	}
}
