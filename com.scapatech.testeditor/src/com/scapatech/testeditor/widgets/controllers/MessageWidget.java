package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

public class MessageWidget extends Composite
{
	public static final short TYPE_INFO = 0;
	public static final short TYPE_WARNING = 1;
	public static final short TYPE_ERROR = 2;
	
	Label msgLabel;
	Label imgLabel;
	
	public MessageWidget(Composite parent)
	{
		super(parent, SWT.NONE);
		
		setLayout(new GridLayout());

		Composite spacer = new Composite(this, SWT.NONE);
		spacer.setLayout(new FillLayout());
		spacer.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)spacer.getLayoutData()).minimumHeight = 1;
		
		Composite labelsComposite = new Composite(this, SWT.NONE);
		labelsComposite.setLayout(new GridLayout(2, false));
		labelsComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		imgLabel = new Label(labelsComposite, SWT.NONE);
		imgLabel.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));

		msgLabel = new Label(labelsComposite, SWT.WRAP);
		msgLabel.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		spacer = new Composite(this, SWT.NONE);
		spacer.setLayoutData(new GridData(GridData.FILL_BOTH));
	}
	
	public void setMessage(String msg, short type)
	{
		msgLabel.setText(msg);
		imgLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(type == MessageWidget.TYPE_ERROR ? ISharedImages.IMG_OBJS_ERROR_TSK : (type == MessageWidget.TYPE_WARNING ? ISharedImages.IMG_OBJS_WARN_TSK : ISharedImages.IMG_OBJS_INFO_TSK)));
		layout();
	}
}
