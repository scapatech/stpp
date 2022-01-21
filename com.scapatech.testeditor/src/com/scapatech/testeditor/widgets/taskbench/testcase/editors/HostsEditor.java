package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcase.tables.HostsTable;

public class HostsEditor extends ElementEditor implements IDistributionEditor, DistributionPollee
{
	Combo threadingCombo;
	HostsEditorSelectionListener selectionListener;
	
	HostsTable hostsTable;
	
    public HostsEditor(Composite parent, TEMHosts hosts, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, hosts, section);
        
        TestEditorPlugin.DBG.info("Hosts Editor constructor");

        selectionListener = new HostsEditorSelectionListener();
        
		threadingCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("HOSTS_EDITOR_THREADING_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		threadingCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));		
		threadingCombo.setItems(new String[]{TestEditorPlugin.getString("MULTITHREADED_THREAD"), TestEditorPlugin.getString("MULTITHREADED_PROCESS")});
		threadingCombo.select(((TEMHosts)element).isMultiThreaded() ? 0 : 1);
		threadingCombo.addSelectionListener(selectionListener);

        hostsTable = new HostsTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("GENERIC_HOSTS_LABEL")), (TEMHosts)element, this);
		hostsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setMinHeight(300);
		
		setContent(content);
		
		//new DistributionPoller(hosts.getDistribution(), hostsTable, true);
    }
    
	class HostsEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Hosts Editor - selection change detected");
			
			Object source = e.getSource();
			
			if (source == threadingCombo)
			{
				boolean multiThreaded = threadingCombo.getSelectionIndex() == 0;
				
				if (((TEMHosts)element).isMultiThreaded() != multiThreaded)
				{
					((TEMHosts)element).setMultiThreaded(multiThreaded);
					markDirty();
				}
			}
		}
	}
    
	public void hostNameUpdated()
	{
		try
		{
			section.getViewer().refresh(((TEMHosts)element).getDistribution());
		}
		catch (TEMInvalidTestException e) {}
	}
	
	public void reset()
	{
		hostsTable.reset();
	}
	
	public void refreshUI()
	{
		hostsTable.refreshUI();
	}
}
