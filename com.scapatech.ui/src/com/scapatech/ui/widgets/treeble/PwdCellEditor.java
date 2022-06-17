package com.scapatech.ui.widgets.treeble;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.TextCellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

public 	class PwdCellEditor extends TextCellEditor implements VerifyListener
{
	boolean valueValid = true;
	ICrypt cryptor;
	
	public PwdCellEditor(Composite parent, ICrypt cryptor, boolean show)
	{
		super(parent, show ? SWT.NONE : SWT.PASSWORD);
		this.cryptor = cryptor;
	}
	
	public void doSetValue(Object value)
	{
		try
		{
			if (value != null && value instanceof String)
			{
				if (((String)value).equals(""))
					super.doSetValue(value);
				else
					super.doSetValue(cryptor.scapaDecrypt((String)value));
				
				valueValid = true;
				
				((Text)getControl()).removeVerifyListener(this);
			}
		}
		catch (Exception e)
		{
			super.doSetValue("");
			
			valueValid = false;
			
			((Text)getControl()).addVerifyListener(this);
		}
	}
	
	public boolean isValueValid()
	{
		return valueValid;
	}
	
	public Object doGetValue()
	{
		try
		{
			String value = (String)super.doGetValue();

			return value.equals("") ? value : cryptor.scapaEncrypt(value);
		}
		catch (Exception e)
		{
			return "";
		}
	}

	public void verifyText(VerifyEvent e)
	{
		if (!(e.doit = valueValid))
			MessageDialog.openError(getControl().getShell(), "Cannot Decrypt Value", "Encrypted value could not be decrypted");
	}
	
	public ICrypt getCryptor()
	{
		return cryptor;
	}
}
