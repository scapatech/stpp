package com.scapatech.testeditor.widgets.testcomponent.taskproperties.variance;

import java.util.Hashtable;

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
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.ui.widgets.dialogs.PersistedBoundsDialog;
import com.scapatech.utils.Utilities;

public class ParameterDialog extends PersistedBoundsDialog
{
	TEMParameter parameter;
	
	String parameterName;
	//String parameterType = "string";
	
	Combo parameterCombo;
	ToolItem newParameterItem;
	
	String [] parameterNames;
	Hashtable<String,String> parameterNamesHashtable = new Hashtable<String, String>();
	
	SelectionListener mySelectionListener = new ParameterDialogSelectionListener();
	
	public ParameterDialog(Shell shell, TEMParameter parameter)
	{
		super(shell);
		
		if (parameter != null)
		{
			this.parameter = parameter;
			parameterName = parameter.getName();
			//parameterType = parameter.getType();
		}
	}
	
	public Control createDialogArea(Composite parent)
	{
		getShell().setText("Choose Parameter");
		
		Composite composite = (Composite) super.createDialogArea(parent);
		composite.setLayout(new GridLayout(2, false));
		
		parameterCombo = new Combo(new TitlePanel(composite, TestEditorPlugin.getString("GENERIC_PARAMETER_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		parameterCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parameterCombo.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		refreshCombo();
		
	    ToolBar toolbar = new ToolBar(composite, SWT.FLAT | SWT.RIGHT | SWT.HORIZONTAL);
	    toolbar.setBackground(composite.getBackground());
	    
        newParameterItem = new ToolItem(toolbar, SWT.PUSH);
        newParameterItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        newParameterItem.setToolTipText("Create a new Parameter");
		
		parameterCombo.addSelectionListener(mySelectionListener);
		newParameterItem.addSelectionListener(mySelectionListener);

		return composite;
	}
	
	void refreshCombo()
	{
		parameterCombo.removeSelectionListener(mySelectionListener);
    	
    	parameterCombo.setItems(new String[0]);
    	
    	// Set up a little hashtable mapping parameter presentation names (name + type) to parameter names
    	
		String dataType = parameter.getType();
		if (dataType != null)
			if (dataType.equals("") || dataType.equals(TestEditorPlugin.getString("DATA_EDITOR_DATATYPE_NONE")))
				dataType = null;	

		try
		{
			parameterNames = parameter.getDeclare().getSortedParameterNamesPlusNone(dataType);
		
			for (int i=0; i<parameterNames.length; i++)
			{
				if (i==0)
					parameterNamesHashtable.put(parameterNames[i], parameterNames[i]);
				else
					parameterNamesHashtable.put(parameterNames[i], parameterNames[i] + " (" + ConnectorLabels.getType(parameter.getUsecase(), parameter.getDeclare().getParameter(parameterNames[i]).getType()) + ")");
			
				parameterCombo.add((String)parameterNamesHashtable.get(parameterNames[i]));
			}
			
			if (parameterName == null)
			{
				parameterCombo.select(0);
			}
			else
			{
				parameterCombo.select(parameterCombo.indexOf((String)parameterNamesHashtable.get(parameterName)));
			}
		}
		catch (TEMInvalidTestException x){x.printStackTrace();}
		
		parameterCombo.addSelectionListener(mySelectionListener);
	}
	
	public String getResult()
	{
		return parameterName;
	}
	
	class ParameterDialogSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == parameterCombo)
			{
				int selectionIndex = parameterCombo.getSelectionIndex();
				
				if (selectionIndex == 0)
					parameterName = null;
				else
					parameterName = parameterNames[parameterCombo.getSelectionIndex()];
			}
			else if (source == newParameterItem)
			{
				try
				{
					InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_PAR_NAME"), TestEditorPlugin.getString("NEW_PARAMETER_ACTION_PAR_NAME1"), "", new ParameterNameValidator());
					
					dialog.open();
					
					if (dialog.getReturnCode() == InputDialog.OK)
					{
						TEMDeclareSection declare = parameter.getDeclare();
					
						TEMParameter newParameter = new TEMParameter(parameter.getParent(), dialog.getValue());
						
						newParameter.setType(parameter.getType());
						
						if (parameter.getParent() instanceof TEMDeclareSection)
							((TEMDeclareSection)parameter.getParent()).addParameter(newParameter);
						else
							((TEMGroup)parameter.getParent()).addParameter(newParameter);
						
						parameterName = newParameter.getName();
						
						refreshCombo();
					}
				}
				catch (TEMInvalidTestException x){}
			}
		}
			
		class ParameterNameValidator implements IInputValidator
		{
			TEMDeclareSection declare;
			
			public ParameterNameValidator() throws TEMInvalidTestException
			{
				declare = parameter.getDeclare();
			}
			
			public String isValid(String name)
			{
				if (name.equals(""))
				{
					return TestEditorPlugin.getString("NEW_PARAMETER_ACTION_RETURN_NOT_EMPTY");
				}
				else if (declare.isParameterNameUsed(name, null))
				{
					return TestEditorPlugin.getString("NEW_PARAMETER_ACTION_RETURN_PAR_NAME", name);
				}
				else if (!Utilities.isValidSeaToken(name))
				{
					return TestEditorPlugin.getString("NEW_PARAMETER_ACTION_RETURN_VALID_CHAR");
				}
				else
				{
					return null;
				}
			}
		}
	}
}

