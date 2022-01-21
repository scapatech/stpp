package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcase.tables.ClusterHostsTable;

public class ClusterEditor extends ElementEditor
{
	Text nameText;
	
	ClusterEditorModifyListener modifyListener;
	
    public ClusterEditor(Composite parent, TEMCluster cluster, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, cluster, section);
        
        TestEditorPlugin.DBG.info("Macro Editor constructor - assigning widgets");

		modifyListener = new ClusterEditorModifyListener();

		nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameText.setText(((TEMCluster)element).getName());
		nameText.addModifyListener(modifyListener);
		
		ClusterHostsTable clusterHostsTable = new ClusterHostsTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("GENERIC_HOSTS_LABEL")), (TEMCluster)element, this);
		clusterHostsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setMinHeight(300);
		
		setContent(content);

    }
    
	
	class ClusterEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Macro Editor - key release detected");

			try
			{
				Object source = event.getSource();
	
				if (source == nameText)
				{
					String newName = nameText.getText();
					
					if (!((TEMCluster)element).getName().equals(newName))
					{
						((TEMCluster)element).setName(nameText.getText());
						titleLabel.setText(TestSuiteLabels.getLabel(element, false));
						titleLabel.pack();
						titleLabel.redraw();

						updateTree(element);
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException e)
			{
				TestEditorPlugin.DBG.error("Cannot Update TestCase"+e.getMessage());
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), e.getMessage());
			}
		}
	}
}
