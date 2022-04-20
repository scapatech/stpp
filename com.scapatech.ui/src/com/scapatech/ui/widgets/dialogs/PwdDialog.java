package com.scapatech.ui.widgets.dialogs;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.utils.Utilities;

public class PwdDialog extends Dialog implements ModifyListener, SelectionListener
{
	String	title;
	String	info;
	String	pwdDesc;
	Button	showPwdButton;
	Composite pwdCmp1, pwdCmp2;
	Text	pwdText1, pwdText2;
	boolean create;
	
	String pwd;
	
	public PwdDialog(Shell parentShell, String title, String info, String passwordDesc, boolean create)
	{
		super(parentShell);
		this.title = title;
		this.info = info;
		this.pwdDesc = passwordDesc;
		this.create = create;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		Label label;
		
		if (!Utilities.isBlank(info))
		{
			Composite filler = new Composite(composite, SWT.NONE);
			filler.setLayout(new GridLayout());
			label = new Label(filler, SWT.WRAP);
			label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			label.setText(info);
		}
		
		label = new Label(composite, SWT.NONE);
		label.setText(pwdDesc);
		
		pwdCmp1 = new Composite(composite, SWT.NONE);
		pwdCmp1.setLayout(new FillLayout());
		((FillLayout)pwdCmp1.getLayout()).marginHeight = 0;
		((FillLayout)pwdCmp1.getLayout()).marginWidth = 0;
		pwdCmp1.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		pwdText1 = new Text(pwdCmp1, SWT.BORDER | SWT.PASSWORD);
		//pwdText1.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		pwdText1.addModifyListener(this);
		
		if (create)
		{
			label = new Label(composite, SWT.NONE);
			label.setText("Re-enter " + pwdDesc);
			
			pwdCmp2 = new Composite(composite, SWT.NONE);
			pwdCmp2.setLayout(new FillLayout());
			((FillLayout)pwdCmp2.getLayout()).marginHeight = 0;
			((FillLayout)pwdCmp2.getLayout()).marginWidth = 0;
			pwdCmp2.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

			pwdText2 = new Text(pwdCmp2, SWT.BORDER | SWT.PASSWORD);
			//pwdText2.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			pwdText2.addModifyListener(this);
		}

		showPwdButton = new Button(composite, SWT.CHECK);
		showPwdButton.setText("Show");
		showPwdButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END | GridData.GRAB_HORIZONTAL));
		showPwdButton.addSelectionListener(this);

		return composite;
	}
	
	protected void createButtonsForButtonBar(Composite parent)
	{
		super.createButtonsForButtonBar(parent);
		
		validate();
	}
	
	public void modifyText(ModifyEvent e)
	{
		validate();
	}
	
	public void widgetSelected(SelectionEvent e)
	{
		showHide();
	}
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}

	private void validate()
	{
		String tmp = pwdText1.getText();

		boolean valid = tmp.length() >= 6 && (pwdText2 == null || tmp.equals(pwdText2.getText()));
		
		if (valid != getButton(IDialogConstants.OK_ID).getEnabled())
			getButton(IDialogConstants.OK_ID).setEnabled(valid);
	}
	
	private void showHide()
	{
		int style = showPwdButton.getSelection() ? SWT.BORDER : (SWT.BORDER | SWT.PASSWORD);
		
		String txt = pwdText1.getText();
		pwdText1.dispose();
		pwdText1 = new Text(pwdCmp1, style);
		pwdText1.setText(txt);
		pwdText1.addModifyListener(this);
		pwdCmp1.layout(true);
		
		if (pwdText2 != null)
		{
			txt = pwdText2.getText();
			pwdText2.dispose();
			pwdText2 = new Text(pwdCmp2, style);
			pwdText2.setText(txt);
			pwdText2.addModifyListener(this);
			pwdCmp2.layout(true);
		}
	}
	
	public void okPressed()
	{
		pwd = pwdText1.getText();
		super.okPressed();
	}
	
	public String getPwd()
	{
		return pwd;
	}

}


