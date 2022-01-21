package com.scapatech.ui.widgets.dialogs;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;

import com.scapatech.ui.ScapaUIImageManager;

public class TextMessageDialog extends PersistedBoundsDialog
{
	String title = "";
	String msg = "";
	Throwable throwable;
	int type = 3;
	
	public TextMessageDialog(Shell parentShell, int type, String title, String msg, Throwable t, String uniqueSettingsId)
	{
		super(parentShell, uniqueSettingsId);
		
		setShellStyle(getShellStyle() | SWT.RESIZE);
		
		this.title = title;
		this.type = type;
		this.msg = msg;
		this.throwable = t;
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText(title);
		
		Composite composite = (Composite) super.createDialogArea(parent);
		
		composite.setLayout(new GridLayout(2, false));
		
		Label imageLabel = new Label(composite, SWT.NONE);
		imageLabel.setImage(ScapaUIImageManager.INSTANCE.getImage(type == 3 ? ScapaUIImageManager.IMG_ERROR32 : (type == 2 ? ScapaUIImageManager.IMG_WARNING32 : ScapaUIImageManager.IMG_INFO32)));
		imageLabel.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		
		Composite textComposite = new Composite(composite, SWT.NONE);
		textComposite.setLayout(new FillLayout());
		textComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)textComposite.getLayoutData()).widthHint = 460;
		((GridData)textComposite.getLayoutData()).heightHint = 210;
		
		Text text = new Text(textComposite, SWT.WRAP | SWT.V_SCROLL);
		text.setEditable(false);
		
		String myMessage = msg == null ? "" : msg;
		
		if (throwable != null)
		{
			if (msg != null)
				myMessage += "\n\n";
			
			myMessage += throwable.getClass().getSimpleName();
			
			String throwableMsg = throwable.getMessage();
			myMessage += " - " + (throwableMsg == null || throwableMsg.equals("") ? "No exception message provided" : throwableMsg);
		}
		
		text.setText(truncate(myMessage));

		return composite;
	}
	
	String truncate(String msg)
	{
		int maxLen = 6000;
		int len = msg.length();
		
		if (len > maxLen)
		{
			StringBuffer trunc = new StringBuffer();
			
			int endOfBeginning = 2056;
			int beginningOfEnd = len - 2056;
			
			trunc.append(msg.substring(0, endOfBeginning));
			trunc.append("...\n...\n...\n");
			trunc.append("... " + "The dialog box has truncated this message for presentation, by removing the middle " + (beginningOfEnd - endOfBeginning) + " characters.\n");
			trunc.append("... See Scapa Logging directory for full message.\n...\n...\n...");
			trunc.append(msg.substring(beginningOfEnd));
			
			return trunc.toString();
		}
		else
			return msg;
	}
	
	/*
	 * Overriden just to change the horizonal alignment of the buttons
	 */
	protected Control createButtonBar(Composite parent) 
	{
		Composite composite = new Composite(parent, SWT.NONE);
		// create a layout with spacing and margins appropriate for the font/ size.
		GridLayout layout = new GridLayout();
		layout.numColumns = 0; // this is incremented by createButton
		layout.makeColumnsEqualWidth = true;
		layout.marginWidth = convertHorizontalDLUsToPixels(IDialogConstants.HORIZONTAL_MARGIN);
		layout.marginHeight = convertVerticalDLUsToPixels(IDialogConstants.VERTICAL_MARGIN);
		layout.horizontalSpacing = convertHorizontalDLUsToPixels(IDialogConstants.HORIZONTAL_SPACING);
		layout.verticalSpacing = convertVerticalDLUsToPixels(IDialogConstants.VERTICAL_SPACING);
		composite.setLayout(layout);
		GridData data = new GridData(GridData.HORIZONTAL_ALIGN_CENTER | GridData.VERTICAL_ALIGN_CENTER); // This is the only line that's changed from the superclass
		composite.setLayoutData(data);
		composite.setFont(parent.getFont());
		
		// Add the buttons to the button bar.
		createButtonsForButtonBar(composite);
		return composite;
	}
	
	/*
	 * Overriden so that only the OK button is created, not the Cancel button
	 */
	protected void createButtonsForButtonBar(Composite parent)
	{
		createButton(parent, IDialogConstants.OK_ID, IDialogConstants.OK_LABEL, true);
	}
}
