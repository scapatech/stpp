package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbBehaviourMapping;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentToggleWidget;
import com.scapatech.ui.widgets.PersistedSashForm;

public class ResultsDbSnapshotWidget extends Composite
{
	CtmResultsDbSnapshot resultsDatabaseSnapshot;
	IEditorFrame parentEditor;
	PersistedSashForm sash;
	BehaviourTree behaviourTree;
	TestComponentToggleWidget testComponentWidget;

	ROUOConfigWidget configWidget;
	
	public ResultsDbSnapshotWidget(Composite parent, IEditorFrame editor) 
	{
		super(parent, SWT.NONE);
		
		this.parentEditor = editor;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;
		//((GridLayout)getLayout()).verticalSpacing = 0;

		configWidget = new ROUOConfigWidget(this, editor);
		configWidget.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		Composite componentsWidget = new Composite(this, SWT.NONE);
		componentsWidget.setLayout(new GridLayout());
		componentsWidget.setLayoutData(new GridData(GridData.FILL_BOTH));
		//((GridData)componentsWidget.getLayoutData()).horizontalSpan = 2;

		Label label = new Label(componentsWidget, SWT.NONE);
		label.setText(TestEditorPlugin.getString("COMPONENTS"));
		label.setForeground(getShell().getDisplay().getSystemColor(SWT.COLOR_DARK_GRAY));
		label.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));

		sash = new PersistedSashForm(componentsWidget, SWT.VERTICAL, null, new int[]{20,80}, false);
		sash.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		behaviourTree = new BehaviourTree(sash.getSashForm(), editor);
		behaviourTree.getTreeViewer().getTree().addSelectionListener(new MySelectionListener());
		//snapshotTree.getTreeViewer().getTree().setBackground(new Color(getShell().getDisplay(), new RGB(21, 213, 102)));
		behaviourTree.getTreeViewer().getTree().setBackground(TestEditorPlugin.SCAPA_DISABLED_BACKGROUND);
		
		testComponentWidget = new TestComponentToggleWidget(sash.getSashForm(), editor);
		
		sash.setDisabledAutoResizeControl(behaviourTree);
		sash.sashesAdded();
	}
	
	public void setResultsDbSnapshot(CtmResultsDbSnapshot result)
	{
		this.resultsDatabaseSnapshot = result;
		updateUI();
	}
	
	void updateUI()
	{
		try
		{
			String uniqueSettingsId = resultsDatabaseSnapshot.getUniqueSettingsId();
			
			behaviourTree.setUIElement(resultsDatabaseSnapshot.getCtmBehaviourMapping(), uniqueSettingsId);
			
			sash.setUniqueSettingsId(uniqueSettingsId == null ? null : (uniqueSettingsId + "\\" + getClass().getSimpleName()));
			
			behaviourSelected();
			
			configWidget.setOneUserOnceRunner(resultsDatabaseSnapshot);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	class MySelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			if (e.getSource() == behaviourTree.getTreeViewer().getTree())
				behaviourSelected();
		}
	}
	
	void behaviourSelected()
	{
		Object selected = behaviourTree.getSelectedObject();
		
		if (selected == null)
		{
			int count = behaviourTree.getTreeViewer().getTree().getItemCount();
			
			if (count > 0)
			{
				behaviourTree.getTreeViewer().getTree().select(behaviourTree.getTreeViewer().getTree().getItem(0));
				
				selected = behaviourTree.getSelectedObject();
			}
		}

		if (selected != null)
		{
			if (selected instanceof CtmResultsDbBehaviourMapping)
			{
				CtmResultsDbBehaviourMapping mapping = (CtmResultsDbBehaviourMapping)selected;
				
				try
				{
					String selectedBehaviourMappingSettingsId = resultsDatabaseSnapshot.getUniqueSettingsId();
					if (selectedBehaviourMappingSettingsId != null)
						selectedBehaviourMappingSettingsId += "\\" + mapping.getBehaviourMappingId();
					
					testComponentWidget.setCtmTask(resultsDatabaseSnapshot.getScapaJapiController(), mapping);
					
					//testComponentWidget.setTestComponent(mapping.getTestComponent(), selectedBehaviourMappingSettingsId);
				}
				catch (Throwable t)
				{
					t.printStackTrace();
				}
			}
			else
				testComponentWidget.setTestComponent(null, null);
		}
		else
			testComponentWidget.setTestComponent(null, null);
	}
}
