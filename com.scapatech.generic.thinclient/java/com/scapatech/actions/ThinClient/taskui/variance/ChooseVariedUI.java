package com.scapatech.actions.ThinClient.taskui.variance;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;

public class ChooseVariedUI extends Composite
{
	ThinClientTask task;
	
	VariablePropertiesTree propertiesTree;
	
	VariantsUISelectionListener selectionListener = new VariantsUISelectionListener();
	
	public ChooseVariedUI(Composite parent, ThinClientTask task, String uniqueSettingsId)
	{
		super(parent, SWT.NONE);
		
		this.task = task;
		
		setLayout(new GridLayout());
		setBackground(parent.getBackground());
		
		propertiesTree = new VariablePropertiesTree(this, task, uniqueSettingsId);
		propertiesTree.setLayoutData(new GridData(GridData.FILL_BOTH));
	}
	
	class VariantsUISelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object o = e.getSource();
		}
	}
	
	public ITaskProperty getResult()
	{
		return getPropertiesTree().getResult();
	}
	
	public VariablePropertiesTree getPropertiesTree()
	{
		return propertiesTree;
	}
	
	void refresh()
	{
		getPropertiesTree().refresh();
	}
}
