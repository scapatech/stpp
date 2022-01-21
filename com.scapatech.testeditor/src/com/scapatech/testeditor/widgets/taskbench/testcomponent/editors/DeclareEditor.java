package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;


import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.VariantsTable;

import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.layout.GridData;

public class DeclareEditor extends ElementEditor
{
    public DeclareEditor(Composite parent, TEMDeclareSection declare, ScapaTreeSection section)
    {
        super(parent, declare, section);
		TestEditorPlugin.DBG.info("Declare Editor constructor");
        
		VariantsTable table = new VariantsTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("DECLARE_EDITOR_ALL_PARAMETERS")), declare, declare.getAllParameters(), section);
		table.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setMinHeight(200);
		
		setContent(content);
    }
}
