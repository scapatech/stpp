package com.scapatech.utils.swt;

import org.eclipse.jface.window.Window;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Composite;

import org.eclipse.swt.layout.GridData;

//import org.eclipse.swt.internal.awt.win32.SWT_AWT;
import org.eclipse.swt.awt.SWT_AWT;

import java.awt.Component;
import java.awt.Panel;
import java.awt.Frame;

import java.awt.BorderLayout;

public class ProgressDialog extends Window
{
	Component component;
	Shell shell;
	int width = 100, height = 100;
				
	public boolean ok = false;
	
	public ProgressDialog(Shell shell, Component component, int width, int height)
	{
		super(shell);
			
		this.shell = shell;
		this.component = component;
		this.width = width;
		this.height = height;
	}
	
	public org.eclipse.swt.graphics.Point getInitialSize()
	{
		return new org.eclipse.swt.graphics.Point(width, height);
	}
	
	public Control createContents(Composite parent)
	{
		// SWT_AWT API has changed in 3.0M3 - this (I think) performs the same thing...
		// as new_Panel
		
		Composite composite = new Composite(parent, SWT.EMBEDDED);
		composite.setLayoutData(new GridData(GridData.FILL_BOTH));
		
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
		
	public boolean closeDialog()
	{
		ProgressDialogCloser closer = new ProgressDialogCloser();
		
		shell.getDisplay().asyncExec(closer);
		
		return closer.returnCode;
	}
		
	class ProgressDialogCloser implements Runnable
	{
		public boolean returnCode;
			
		public void run()
		{
			System.out.println("running ProgressDialogCloser");
			returnCode = ProgressDialog.this.close();
			System.out.println("ProgressDialog closed");
		}
	}
}
