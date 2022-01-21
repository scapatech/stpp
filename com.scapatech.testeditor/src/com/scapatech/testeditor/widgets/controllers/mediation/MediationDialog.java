package com.scapatech.testeditor.widgets.controllers.mediation;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class MediationDialog extends PersistedBoundsDialog implements IMediationHarness
{
	static final short CONFIGURE = 0;
	static final short RUN = 1;
	static final short COMPLETE = 2;
	
	ComponentMediation mediation;
	MediationWidget widget;
	
	short stage = CONFIGURE;
	
	public MediationDialog(Shell shell, ComponentMediation mediation) throws Exception
	{
		super(shell);
		
		this.mediation = mediation;
		
		mediation.harness(this);
	}

	public Control createDialogArea(Composite parent)
	{
		getShell().setText(mediation.getName());
		
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout());
		
		Label label = new Label(composite, SWT.WRAP);
		label.setText(mediation.getDescription());
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		widget = new MediationWidget(composite, mediation);
		widget.setLayoutData(new GridData(GridData.FILL_BOTH));
		((GridData)widget.getLayoutData()).widthHint = 700;
		((GridData)widget.getLayoutData()).heightHint = 550;
		
		return composite;
	}
	
	public void createButtonsForButtonBar(Composite parent)
	{
		createButton(parent, IDialogConstants.OK_ID, "&Start", true);
		createButton(parent, IDialogConstants.CANCEL_ID, IDialogConstants.CANCEL_LABEL, false);
	}
	
	void configureButtons(String okLabel, boolean okEnabled, String cancelLabel, boolean cancelEnabled)
	{
        getButton(IDialogConstants.OK_ID).setText(okLabel);
        getButton(IDialogConstants.OK_ID).setEnabled(okEnabled);
        getButton(IDialogConstants.CANCEL_ID).setText(cancelLabel);
        getButton(IDialogConstants.CANCEL_ID).setEnabled(cancelEnabled);
	}
	
	public void okPressed()
	{
		switch (stage)
		{
			case CONFIGURE:	// Configuration mode - OK Button label is currently 'Start'
				
           		mediation.startMediation();
	            break;
				
			case RUN:	// Running mode - OK Button label is currently 'Stop'

				try
				{
					mediation.stopMediation();
				}
				catch (Exception e)
				{
					MessageDialog.openError(getShell(), "Failed to stop " + mediation.getName(), "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());
				}
				break;
			
			case COMPLETE:	// Completed mode - OK Button label is currently 'OK'

				try
				{
					mediation.updateComponent();
					super.okPressed();
				}
				catch (Exception e)
				{
					MessageDialog.openError(getShell(), "Failed to store " + mediation.getName() + " results", "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());
				}
				break;
			
			default:
				
				break;
		}
	}
	
	public void cancelPressed()
	{
		switch (stage)
		{
			case CONFIGURE:
			case COMPLETE:
				super.cancelPressed();
				break;
			
			case RUN:
				
				try
				{
					mediation.abortMediation();
				}
				catch (Exception e)
				{
					MessageDialog.openError(getShell(), "Failed to abort " + mediation.getName(), "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());
				}
				
				break;
		}
	}
	
	// MediationDialog implements IMediationHarness
	// Below is the implementation...
	//
	// Note these functions must invoke the UI thread to make changes to the UI, because the thread invoking them is definitely NOT the UI thread.
	//
	public void display(String msg)
	{
		getShell().getDisplay().asyncExec(new Displayer(msg));
	}
	
	public void mediationStarted(boolean stoppable)
	{
		stage = RUN;
		getShell().getDisplay().asyncExec(new MediationStarted(stoppable));
	}
	
	public void mediationStopped()
	{
		getShell().getDisplay().asyncExec(new MediationStopped());
	}
	
	public void mediationAborted()
	{
		getShell().getDisplay().asyncExec(new MediationStopped());
	}

	public void mediationCompleted(boolean ok)
	{
		stage = COMPLETE;
		getShell().getDisplay().asyncExec(new MediationCompleted(ok));
	}
	
	class Displayer implements Runnable
	{
		String msg;
		public Displayer(String msg)
		{
			this.msg = msg;
		}
		public void run()
		{
			widget.display(msg);
		}
	}
	
	class MediationStarted implements Runnable
	{
		boolean stoppable;
		public MediationStarted(boolean stoppable)
		{
			this.stoppable = stoppable;
		}
		public void run()
		{
			widget.prepareForStart();

			configureButtons(stoppable ? IDialogConstants.STOP_LABEL : IDialogConstants.OK_LABEL, stoppable, IDialogConstants.ABORT_LABEL, true);
		}
	}
	
	class MediationStopped implements Runnable
	{
		public void run()
		{
			widget.prepareForStop();

			configureButtons(IDialogConstants.OK_LABEL, false, IDialogConstants.ABORT_LABEL, true);
		}
	}

	class MediationAborted implements Runnable
	{
		public void run()
		{
			widget.prepareForAbort();

			configureButtons(IDialogConstants.OK_LABEL, false, IDialogConstants.CANCEL_LABEL, true);
		}
	}

	class MediationCompleted implements Runnable
	{
		boolean ok;
		public MediationCompleted(boolean ok)
		{
			this.ok = ok;
		}
		public void run()
		{
			widget.prepareForCompletion();
			
			configureButtons(IDialogConstants.OK_LABEL, ok, IDialogConstants.CANCEL_LABEL, true);
		}
	}
}
