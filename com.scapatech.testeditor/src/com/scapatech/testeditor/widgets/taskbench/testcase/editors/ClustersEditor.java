package com.scapatech.testeditor.widgets.taskbench.testcase.editors;


import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.testeditor.TestEditorPlugin;

import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.layout.GridData;

import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcase.tables.ClustersTable;

public class ClustersEditor extends ElementEditor
{
    public ClustersEditor(Composite parent, TEMClusters clusters, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, clusters, section);
        
        TestEditorPlugin.DBG.info("Clusters Editor constructor");

		ClustersTable clustersTable = new ClustersTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("GENERIC_CLUSTERS_LABEL")), (TEMClusters)element, this);
		clustersTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setMinHeight(300);
		
		setContent(content);
    }
}
