package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.runwidget.timerstable.TimersTree;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.utils.logger.LogStack;

public class SelectMetricsAction extends Action
{
	TimersTree timersTree;
	
	public SelectMetricsAction(TimersTree timersTree)
	{
		super("Select Metrics");
		
		this.timersTree = timersTree;
	}
	
	public void run()
	{
		new MetricsDialog(timersTree.getShell()).open();
	}
	
	class MetricsDialog extends PersistedBoundsDialog
	{
		MetricsTable table;
		
		public MetricsDialog(Shell shell)
		{
			super(shell);
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(getText());
			
			Composite composite = (Composite) super.createDialogArea(parent);
			
			composite.setLayout(new GridLayout());
			
			table = new MetricsTable(composite, timersTree);
			table.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)table.getLayoutData()).widthHint = 650;
			((GridData)table.getLayoutData()).heightHint = 200;
			
			return composite;
		}
		
		public void okPressed()
		{
			timersTree.getSettings().save();
			
			try
			{
				timersTree.scapaJapiRefresh(new LogStack(this, getText()), true);
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
			
			super.okPressed();
		}
	}
}
