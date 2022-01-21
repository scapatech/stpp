package com.scapatech.actions.scapapapi;

import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.scapa5model.Scapa5Test;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2Action;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class DeleteWorkflowDependenciesAction extends Invoker2Action
{
	public void run()
	{
		section.setWaitCursor(true);
		
		try
		{
			Scapa5Test s5 = new Scapa5Test((TEMTestComponent)testSuiteElement);
			
			ScenariosSelectionDialog dialog = new ScenariosSelectionDialog(getShell(), s5.getModalityNames().toArray(new String[0]));
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				String [] selected = dialog.getSelected();
				
				if (selected.length > 0)
				{
					for (int i=0; i<selected.length; i++)
						s5.removeComponent(s5.getComponent(selected[i]));
	
					section.markDirty();
					section.getViewer().refresh(testSuiteElement);
				}
			}
		}
		catch (Exception e)
		{
			MessageDialog.openError(getShell(), getText() + " - Error", e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class ScenariosSelectionDialog extends PersistedBoundsDialog
	{
		String [] dependencyNames;
		String [] selected;
		List dependenciesList;
		
		public ScenariosSelectionDialog(Shell shell, String [] scenarioNames) 
		{
			super(shell);
			this.dependencyNames = scenarioNames;
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(getText());
			
			Composite composite = (Composite)super.createDialogArea(parent);
			composite.setLayout(new FillLayout());
			
			dependenciesList = new List(composite, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL | SWT.MULTI);
			
			dependenciesList.setItems(dependencyNames);
			
			return composite;
		}
		
		public void okPressed()
		{
			selected = dependenciesList.getSelection();
			super.okPressed();
		}
		
		public String [] getSelected()
		{
			return selected;
		}
	}
}
