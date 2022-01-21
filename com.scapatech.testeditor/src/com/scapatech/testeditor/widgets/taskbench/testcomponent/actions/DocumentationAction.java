package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class DocumentationAction extends TestSuiteElementAction
{
	public DocumentationAction(TEMTestComponentElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("DOCUMENTATION_ACTION_NAME"), TestEditorPlugin.getString("DOCUMENTATION_ACTION_TOOLTIP"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_INFO), section);
	}
			
	public void run()
	{
		section.setWaitCursor(true);
		
		try
		{
			DocumentationDialog dialog = new DocumentationDialog(getShell(), (TEMTestComponentElement)testSuiteElement);
			dialog.open();
		}
		catch (Exception e)
		{
			TestEditorPlugin.DBG.error("Unable to show element information");
			TestEditorPlugin.DBG.logVisibleError(e,"Unable to show element information",false);

		}

		section.setWaitCursor(false);
	}
	
	class DocumentationDialog extends PersistedBoundsDialog
	{
		TEMTestComponentElement element;
		String title, html;

		public DocumentationDialog(Shell shell, TEMTestComponentElement element) throws TEMInvalidTestException
		{
			super(shell);
			
			this.element = element;
			
			html = "Undocumented";

			if (element instanceof TEMApiCall)
				html = element.getConnector().getProcedureHtml(((TEMApiCall)element).getProcedure(), false, true);
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(getText());
			
			Composite composite = (Composite)super.createDialogArea(parent);
			composite.setLayout(new GridLayout());
			
			Browser browser = new Browser(composite, SWT.NONE);
			browser.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)browser.getLayoutData()).widthHint = 950;
			((GridData)browser.getLayoutData()).heightHint = 600;
			
			browser.setText(html);
			
			return composite;
		}
		
		protected void createButtonsForButtonBar(Composite parent)
		{
			createButton(parent, IDialogConstants.CLOSE_ID, IDialogConstants.CLOSE_LABEL, true);
		}
		
		protected void buttonPressed(int buttonId)
		{
			cancelPressed();
		}
	}
}
