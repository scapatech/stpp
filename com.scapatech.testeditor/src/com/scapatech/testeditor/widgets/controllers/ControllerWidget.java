package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StackLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;

/**
 * The job of this little class is to keep track of changes to the status
 * of the connection to the Controller
 * @author NeilS_000
 *
 */
public class ControllerWidget extends Composite implements IUpdateable
{
	CtmController controller;
	boolean connected = true;
	
	ChildrenTable childrenTable;
	MessageWidget messageWidget;
	
	ControllerWidget(Composite parent, IEditorFrame parentEditorFrame)
	{
		super(parent, SWT.NONE);
		
		setLayout(new StackLayout());
	
		childrenTable = new ChildrenTable(this, parentEditorFrame);
		
		messageWidget = new MessageWidget(this);
	}

	public void setController(CtmController controller)
	{
		this.controller = controller;
		updateUI();
	}
	
	public void iUIUpdate()
	{
		updateUI();
	}
	
	public void updateUI()
	{
		boolean changed = false;
		
		Control topControl = ((StackLayout)getLayout()).topControl;
		
		if (controller.isConnected())
		{
			if ((changed = !connected || topControl == null || topControl != childrenTable))
			{
				childrenTable.setElement(controller);
			
				((StackLayout)getLayout()).topControl = childrenTable;
			}
			connected = true;
		}
		else
		{
			if ((changed = connected || topControl == null || topControl != messageWidget))
			{
				String errMsg = "No error message found";
				ScapaJapiException connectionException = controller.getConnectionException();
				
				if (connectionException != null)
				{
					errMsg = connectionException.getMessage();

					if (errMsg == null || errMsg.trim().equals(""))
						errMsg = connectionException.getClass().getName() + " (no associated error message found)";
				}
		
				messageWidget.setMessage(errMsg, MessageWidget.TYPE_ERROR);
				
				((StackLayout)getLayout()).topControl = messageWidget;
			}
			connected = false;
		}

		if (changed)
			layout();
	}
}
