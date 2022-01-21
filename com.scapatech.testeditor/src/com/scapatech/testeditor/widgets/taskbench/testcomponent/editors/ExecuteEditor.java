package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.ExecuteTable;

import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.GridData;

import java.util.ArrayList;

public class ExecuteEditor extends ElementEditor
{
	DeclareNavigator declareNavigator;
	
    public ExecuteEditor(Composite parent, TEMTestComponentElement element, ScapaTreeSection section)  throws TEMInvalidTestException
    {
        super(parent, element, section);
        
        TestEditorPlugin.DBG.info("Execute Editor constructor - assigning widgets");
        
        ArrayList children = null;
        
        if (element instanceof TEMExecute)
        {
        	children = ((TEMExecute)element).getAllChildren();
        }
        else if (element instanceof TEMExecuteSection)
        {
        	children = ((TEMExecuteSection)element).getExecuteChildren();
        }
        
        Composite composite = new Composite(centerPanel, SWT.NONE);
        composite.setBackground(parent.getBackground());
        composite.setLayout(new GridLayout());
		((GridLayout)composite.getLayout()).marginHeight = 0;
		((GridLayout)composite.getLayout()).horizontalSpacing = 0;
		//((GridLayout)composite.getLayout()).verticalSpacing = 0;
        
		ExecuteTable table = new ExecuteTable(composite, element, children, this, element instanceof TEMExecute);
		table.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		TitlePanel declarePanel = new TitlePanel(composite, TestEditorPlugin.getString("GENERIC_TITLE_PANEL_VARIANTINDEX") + ":");
		declarePanel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridLayout)declarePanel.getLayout()).marginWidth = 0;
		
		declareNavigator = new DeclareNavigator(element.getUsecase(), declarePanel, table);
		declareNavigator.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		declareNavigator.setZoomable(false);
		declareNavigator.setVariantCount(element.getDeclare().getMaxVariantCount() - 1);
		
		setMinHeight(220);
		
		setContent(content);
    }
    
    public void dispose()
    {
    	if (declareNavigator != null && !declareNavigator.isDisposed())
    		declareNavigator.dispose();
    	
    	super.dispose();
    }
}