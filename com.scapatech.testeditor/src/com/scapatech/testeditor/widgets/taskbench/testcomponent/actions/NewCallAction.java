package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.dialogs.ListDialog;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.APINavigator;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public class NewCallAction extends TestSuiteElementAction
{
	boolean add = true;
	
	public NewCallAction(TEMTestComponentElement usecaseElement, ScapaTreeSection section, boolean add)
	{
		super(usecaseElement, TestEditorPlugin.getString(add?"NEW_CALL_ACTION_ADD_API":"NEW_CALL_ACTION_INSERT_NEW_API"), TestEditorPlugin.getString(add?"NEW_CALL_ACTION_CREATE_NEW_API":"NEW_CALL_ACTION_CREATE_API"), TestEditorImageManager.INSTANCE.getImageDescriptor(add?TestEditorImageManager.IMG_API_ADD:TestEditorImageManager.IMG_API_INSERT), section);
		
		this.add = add;
		
		if (usecaseElement instanceof TEMTimer && add)
			setToolTipText(TestEditorPlugin.getString("NEW_CALL_ACTION_CREATE_NEW_API_SS"));
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Call element");
		section.setWaitCursor(true);
		
		try
		{
			APINavigatorDialog dialog = new APINavigatorDialog();
			dialog.open();
			
			dialog.saveSelection();
			
			if (dialog.getReturnCode() == ListDialog.OK)
			{
				TEMApiCall newCall = null;
				
				if (testSuiteElement instanceof TEMExecuteSection)
				{
					newCall = new TEMApiCall((TEMTestComponentElement)testSuiteElement, dialog.getResult());
					((TEMExecuteSection)testSuiteElement).addChild(newCall);
					
					section.getViewer().refresh(testSuiteElement);
				}
				else if (testSuiteElement instanceof TEMExecuteChild)
				{
					TEMExecuteSection parent = (TEMExecuteSection)testSuiteElement.getParent();
					newCall = new TEMApiCall(parent, dialog.getResult());
					
					if (testSuiteElement instanceof TEMTimer && add)
						parent.insertChild(newCall, (TEMTestComponentElement)parent.getPair((TEMTimer)testSuiteElement));
					else
						parent.insertChild(newCall, (TEMTestComponentElement)testSuiteElement);
					
					section.getViewer().refresh(parent);
				}
	
				//section.getViewer().refresh(((TEMTestComponentElement)testSuiteElement).getExecute());
				section.getViewer().setSelection(new StructuredSelection(newCall), true);
				section.markDirty();			
			}
		}
		catch (TEMInvalidTestException e)
		{
			//MessageDialog.openError(getShell(), "Cannot Create API Call", "Could not create the new API Call\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_CALL_ACTION_OPEN_ERROR_CANT_CREATE_API"), TestEditorPlugin.getString("NEW_CALL_ACTION_OPEN_ERROR_CANT_CREATE_API1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	
	
	class APINavigatorDialog extends PersistedBoundsDialog implements ISelectionChangedListener
	{
		APINavigator widget;
		
		public APINavigatorDialog() throws TEMInvalidTestException
		{
			super(NewCallAction.this.getShell(), APINavigatorDialog.class.getSimpleName() + "_" + ((TEMTestComponentElement)testSuiteElement).getConnector().getApplicationName());
		}

		public Control createDialogArea(Composite parent)
		{
			getShell().setText(getText());
			
			Composite composite = (Composite) super.createDialogArea(parent);
			
			composite.setLayout(new GridLayout());
			
			try
			{
				widget = new APINavigator(composite, (TEMTestComponentElement)testSuiteElement);
				widget.setLayoutData(new GridData(GridData.FILL_BOTH));
				((GridData)widget.getLayoutData()).widthHint = 700;
				((GridData)widget.getLayoutData()).heightHint = 550;
				
				widget.getSelectionProvider().addSelectionChangedListener(this);
			}
			catch (TEMInvalidTestException e)
			{
				e.printStackTrace();
			}
			
			
			return composite;
		}

		public void createButtonsForButtonBar(Composite parent)
		{
			super.createButtonsForButtonBar(parent);
			
			createButton(parent, IDialogConstants.DETAILS_ID, TestEditorPlugin.getString(widget.getShowDetails() ? "GENERIC_HIDE_DETAILS" : "GENERIC_SHOW_DETAILS"), false);
			
			if (testSuiteElement instanceof TEMTestComponentElement)
				try
				{
					String appName = ((TEMTestComponentElement)testSuiteElement).getConnector().getApplicationName();
					
					if (appName.equalsIgnoreCase(TestEditorPlugin.SCAPAAPI_CONNECTOR) || appName.equalsIgnoreCase(TestEditorPlugin.BBEXTERNAL_CONNECTOR))
					{
						//Button b = createButton(parent, IDialogConstants.IGNORE_ID, TestEditorPlugin.getString(widget.getShowC() ? "Scapa" : "C/C++"), false);
						Button b = createButton(parent, IDialogConstants.IGNORE_ID, "", false);
						b.setImage(TestEditorImageManager.INSTANCE.getImage(widget.getShowC() ? TestEditorImageManager.IMG_API : TestEditorImageManager.IMG_CPP));
					}
				}
				catch (TEMInvalidTestException e)
				{
					
				}
			
			enableOKButton();
		}
		
		public void buttonPressed(int buttonId)
		{
			if (buttonId == IDialogConstants.DETAILS_ID)
			{
				widget.setShowDetails(!widget.getShowDetails());
				getButton(IDialogConstants.DETAILS_ID).setText(TestEditorPlugin.getString(widget.getShowDetails() ? "GENERIC_HIDE_DETAILS" : "GENERIC_SHOW_DETAILS"));
			}
			else if (buttonId == IDialogConstants.IGNORE_ID)
			{
				widget.setShowC(!widget.getShowC());
				//getButton(IDialogConstants.IGNORE_ID).setText(TestEditorPlugin.getString(widget.getShowC() ? "Scapa" : "C/C++"));
				getButton(IDialogConstants.IGNORE_ID).setImage(TestEditorImageManager.INSTANCE.getImage(widget.getShowC() ? TestEditorImageManager.IMG_API : TestEditorImageManager.IMG_CPP));
			}
			else
				super.buttonPressed(buttonId);
		}
		
		private void enableOKButton()
		{
			getButton(IDialogConstants.OK_ID).setEnabled(widget.getResult() != null);
		}
		
		public String getResult()
		{
			return widget.getResult();
		}

		public void selectionChanged(SelectionChangedEvent event)
		{
			enableOKButton();
		}
		
		public void saveSelection()
		{
			widget.saveSelection();
		}
	}
}
	

