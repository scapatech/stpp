package com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;

public 	class GroupDialog extends PersistedBoundsDialog
{
	TEMDeclareSection declare;
	TEMGroup group;
	String groupName;
	Combo groupCombo;
	ToolItem newGroupItem;
	
	public GroupDialog(Shell shell, TEMDeclareSection declare, TEMGroup group)
	{
		super(shell);
		
		this.declare = declare;
		
		if (group != null)
		{
			this.group = group;
			groupName = group.getName();
		}
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText("Choose Group");
		
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout(2, false));
		
		groupCombo = new Combo(new TitlePanel(composite, TestEditorPlugin.getString("PARAMETER_EDITOR_GROUP_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		groupCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		groupCombo.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		refreshCombo();
		
	    ToolBar toolbar = new ToolBar(composite, SWT.FLAT | SWT.RIGHT | SWT.HORIZONTAL);
	    //toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(composite.getBackground());
	    
        newGroupItem = new ToolItem(toolbar, SWT.PUSH);
        newGroupItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        newGroupItem.setToolTipText("Create a new Group");
		
		
		//newGroupButton = new Button(composite, SWT.PUSH);
		//newGroupButton.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
		
		SelectionListener mySelectionListener = new GroupDialogSelectionListener();
		groupCombo.addSelectionListener(mySelectionListener);
		newGroupItem.addSelectionListener(mySelectionListener);
		//newGroupButton.addSelectionListener(mySelectionListener);

		return composite;
	}
	
	void refreshCombo()
	{
		groupCombo.setItems(declare.getGroupNames());
		groupCombo.add("none", 0);
		groupCombo.select(0);
		
		if (groupName != null)
		{
			for (int i=1; i<groupCombo.getItemCount(); i++)
			{
				if (groupName.equals(groupCombo.getItem(i)))
				{
					groupCombo.select(i);
					break;
				}
			}
		} 
	}
	
	public String getResult()
	{
		return groupName;
	}
	
	class GroupDialogSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == groupCombo)
			{
				int selectionIndex = groupCombo.getSelectionIndex();
				
				if (selectionIndex == 0)
					groupName = null;
				else
					groupName = groupCombo.getItem(selectionIndex);
			}
			else if (source == newGroupItem)
			{
				try
				{
					InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_GROUP_ACTION_SPECIFY_GROUP"), TestEditorPlugin.getString("NEW_GROUP_ACTION_GROUP_NAME"), "", new GroupNameValidator());
					
					dialog.open();
					
					if (dialog.getReturnCode() == InputDialog.OK)
					{
						TEMGroup newGroup = new TEMGroup(declare, dialog.getValue());
						
						declare.addGroup(newGroup);
						
						groupName = newGroup.getName();
						
						refreshCombo();
					}
				}
				catch (TEMInvalidTestException x){}
			}
		}
			
		class GroupNameValidator implements IInputValidator
		{
			public String isValid(String name)
			{
				if (name.equals(""))
				{
					return TestEditorPlugin.getString("NEW_GROUP_ACTION_RETURN_CANT_BE_EMPTY");
				}
				else if (declare.isGroupNameUsed(name, null))
				{
					return TestEditorPlugin.getString("NEW_GROUP_ACTION_RETURN_GROUP_NAME", name);
				}
				//TODO Group name validation is not looking for valid sea tokens - in order to let the Remedy connector through
				/*
				else if (!Utilities.isValidSeaToken(name))
				{
					return "Only alphanumeric, dash and underscore characters are valid";
				}
				*/
				else
				{
					return null;
				}
			}
		}
	}
}
