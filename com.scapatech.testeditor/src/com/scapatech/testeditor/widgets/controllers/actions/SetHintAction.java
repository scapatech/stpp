package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.actions.ThinClient.model.VDIS;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerTemplatesFolder;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentMultiWidget;
import com.scapatech.utils.logger.LogStack;

public class SetHintAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		return element instanceof CtmProjectTask && !((CtmProjectTask)element).isDirty() && element.getCTMRootFolder() instanceof CtmControllerTemplatesFolder;
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		CtmElement selected = getSingleSelected(controllersTree);

		if (selected != null && selected instanceof CtmComponent)
		{
			CtmComponent task = (CtmComponent)selected;
			CtmProject project = task.getCtmProject();
			
			if (project != null)
			{
				TaskHintDialog dialog = new TaskHintDialog(controllersTree.getShell(), task.getHint(), task.getTestComponent(project.getScapaJapiController()).getApplicationName());
				dialog.open();
				
				if (dialog.getReturnCode() == InputDialog.OK)
				{
					project.getScapaJapiController().projectSetComponentHint(project.getName(), ((CtmComponent)selected).getName(), dialog.getHint());
				
					postActionSelection = new StructuredSelection(selected);
				}
			}
		}
	}
	
	class TaskHintDialog extends Dialog
	{
		TaskHintWidget widget;
		int hint;
		String connector;
		
		public TaskHintDialog(Shell shell, int hint, String connector)
		{
			super(shell);
			this.hint = hint;
			this.connector = connector;
		}
		
		public Control createDialogArea(Composite parent)
		{
			getShell().setText(TestEditorPlugin.getString("SET_TASK_HINT"));
			
			widget = new TaskHintWidget(parent, hint, connector);
			widget.setLayoutData(new GridData(GridData.FILL_BOTH));
			
			return widget;
		}
		
		public int getHint()
		{
			return widget.getHint();
		}
	}
	
	class TaskHintWidget extends Composite implements SelectionListener
	{
		Button textEditorButton;
		Button taskGuiButton;
		Button wizardGuiButton;
		Button connectorGuiButton;
		
		Label connectorGuiModeLabel;
		Combo connectorGuiModeCombo;
		
		Label hexLabel;
		Label decLabel;
		
		int hint;
		
		public TaskHintWidget(Composite parent, int hint, String connector)
		{
			super(parent, SWT.NONE);
			
			this.hint = hint;
			
			setLayout(new GridLayout());
			((GridLayout)getLayout()).verticalSpacing = 12;
			
			Label label = new Label(this, SWT.NONE);
			label.setText(TestEditorPlugin.getString("TASK_HINT_DESC"));
			
			wizardGuiButton = new Button(this, SWT.CHECK);
			wizardGuiButton.setText(TestComponentMultiWidget.editorNames[TestComponentMultiWidget.TEMPLATE_EDITOR]);
			wizardGuiButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestComponentMultiWidget.editorImageNames[TestComponentMultiWidget.TEMPLATE_EDITOR]));

			if (connector.equalsIgnoreCase(TestEditorPlugin.THINCLIENT_CONNECTOR))
			{
				Composite connectorGuiComposite = new Composite(this, SWT.NONE);
				connectorGuiComposite.setLayout(new GridLayout(2, false));
				((GridLayout)connectorGuiComposite.getLayout()).marginWidth = 0;
				
				connectorGuiButton = new Button(connectorGuiComposite, SWT.CHECK);
				connectorGuiButton.setText(TestComponentMultiWidget.editorNames[TestComponentMultiWidget.THINCLIENT_EDITOR]);
				connectorGuiButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestComponentMultiWidget.editorImageNames[TestComponentMultiWidget.THINCLIENT_EDITOR]));
				connectorGuiButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				((GridData)connectorGuiButton.getLayoutData()).horizontalSpan = 2;
				
				connectorGuiModeLabel = new Label(connectorGuiComposite, SWT.NONE);
				connectorGuiModeLabel.setText("Mode:");
				
				connectorGuiModeCombo = new Combo(connectorGuiComposite, SWT.DROP_DOWN | SWT.BORDER);
				connectorGuiModeCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
				
				
				connectorGuiModeCombo.setItems(VDIS.modeDescriptions);
			}
			/*
			else
			{
				connectorGuiButton.setText("Connector's Task Editor");
				connectorGuiButton.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_INFO_TSK));
				connectorGuiButton.setToolTipText("Connector '" + connector + "' does not provide a Task editor, so this particular setting is irrelevant/unused"); 
			}
			*/

			taskGuiButton = new Button(this, SWT.CHECK);
			taskGuiButton.setText(TestComponentMultiWidget.editorNames[TestComponentMultiWidget.BASE_EDITOR]);
			taskGuiButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestComponentMultiWidget.editorImageNames[TestComponentMultiWidget.BASE_EDITOR]));

			textEditorButton = new Button(this, SWT.CHECK);
			textEditorButton.setText(TestComponentMultiWidget.editorNames[TestComponentMultiWidget.TEXT_EDITOR]);
			textEditorButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestComponentMultiWidget.editorImageNames[TestComponentMultiWidget.TEXT_EDITOR]));
			
			Composite hintComposite = new Composite(this, SWT.NONE);
			hintComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			hintComposite.setLayout(new GridLayout(4, false));
			
			label = new Label(hintComposite, SWT.NONE);
			label.setText("Hint:");
			
			hexLabel = new Label(hintComposite, SWT.CENTER);
			hexLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			label = new Label(hintComposite, SWT.NONE);
			label.setText("=");

			decLabel = new Label(hintComposite, SWT.CENTER);
			decLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

			displayHint();
			
			wizardGuiButton.addSelectionListener(this);
			if (connectorGuiButton != null)
			{
				connectorGuiButton.addSelectionListener(this);
				connectorGuiModeCombo.addSelectionListener(this);
			}
			taskGuiButton.addSelectionListener(this);
			textEditorButton.addSelectionListener(this);
		}
		
		private void displayHint()
		{
			wizardGuiButton.setSelection((hint & TestComponentMultiWidget.HINT_WIZ_EDITOR_OFF) != TestComponentMultiWidget.HINT_WIZ_EDITOR_OFF);
			if (connectorGuiButton != null)
			{
				connectorGuiButton.setSelection((hint & TestComponentMultiWidget.HINT_APP_EDITOR_OFF) != TestComponentMultiWidget.HINT_APP_EDITOR_OFF);
				
				connectorGuiModeCombo.setEnabled(connectorGuiButton.getSelection());
				if (connectorGuiButton.getSelection())
				{
					int index = hint >> 12;
					connectorGuiModeCombo.select(index < connectorGuiModeCombo.getItemCount() ? index : 0);
				}	
			}
			taskGuiButton.setSelection((hint & TestComponentMultiWidget.HINT_TASK_EDITOR_OFF) != TestComponentMultiWidget.HINT_TASK_EDITOR_OFF);
			textEditorButton.setSelection((hint & TestComponentMultiWidget.HINT_TEXT_EDITOR_OFF) != TestComponentMultiWidget.HINT_TEXT_EDITOR_OFF);
			
			displayHintValue();
		}
		
		private void displayHintValue()
		{
			hexLabel.setText(String.format("0x%08X", hint));
			decLabel.setText("" + hint);
		}
		
		private void generateHint()
		{
			char[] hintHex = new char[4];
			
			hintHex[0] = '0';
			if (connectorGuiButton != null)
			{
				if (connectorGuiButton.getSelection())
					hintHex[0] = Integer.toHexString(connectorGuiModeCombo.getSelectionIndex()).charAt(0);
				else
					hintHex[0] = 'F';
			}
			hintHex[1] = wizardGuiButton.getSelection() ? '0' : 'F';
			hintHex[2] = taskGuiButton.getSelection() ? '0' : 'F';
			hintHex[3] = textEditorButton.getSelection() ? '0' : 'F';
			
			hint = Integer.parseInt(String.valueOf(hintHex), 16);
		}
		
		public int getHint()
		{
			return hint;
		}

		public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}
		public void widgetSelected(SelectionEvent e)
		{
			if (connectorGuiButton != null && e.getSource() == connectorGuiButton)
			{
				connectorGuiModeLabel.setEnabled(connectorGuiButton.getSelection());
				connectorGuiModeCombo.setEnabled(connectorGuiButton.getSelection());
				
				if (connectorGuiButton.getSelection())
					if (connectorGuiModeCombo.getSelectionIndex() < 0)
						connectorGuiModeCombo.select(0);
			}
			
			generateHint();
			displayHintValue();
		}
	}
}
