package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcase.tables.ClustersTable;
import com.scapatech.testeditor.widgets.taskbench.testcase.tables.HostsTable;

public class DistributionEditor extends ElementEditor implements IDistributionEditor, DistributionPollee
{
	Combo threadingCombo;
	SashForm sashForm;
	
	static int [] weights = new int[]{60, 40};
	
	ControllerComposite controllerComposite;
	HostsTable hostsTable;
	ClustersTable clustersTable;
	
	DistributionEditorSelectionListener selectionListener;

    public DistributionEditor(Composite parent, TEMDistribution distribution, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, distribution, section);
        
        TestEditorPlugin.DBG.info("Distribution Editor constructor");
        
        selectionListener = new DistributionEditorSelectionListener();
        
        Composite mainComposite = new Composite(centerPanel, SWT.NONE);
        mainComposite.setBackground(getBackground());
        mainComposite.setLayout(new GridLayout());
		((GridLayout)mainComposite.getLayout()).marginHeight = 0;
		((GridLayout)mainComposite.getLayout()).marginWidth = 0;
		((GridLayout)mainComposite.getLayout()).verticalSpacing = 0;
        
        controllerComposite = new ControllerComposite(mainComposite, distribution.getScapaController(), true, this);
        controllerComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
        
        Composite clientComposite = new Composite(mainComposite, SWT.NONE);
        clientComposite.setBackground(getBackground());
        clientComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
        clientComposite.setLayout(new GridLayout());

        Group clientGroup = new Group(clientComposite, SWT.NONE);
		clientGroup.setText(TestEditorPlugin.getString("SCAPA_CLIENT_TITLE"));
		clientGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
		clientGroup.setBackground(getBackground());
		clientGroup.setLayout(new FillLayout());

		sashForm = new SashForm(clientGroup, SWT.VERTICAL);
		sashForm.setBackground(parent.getBackground());
		
		Composite hostsComposite = new Composite(sashForm, SWT.NONE);
		hostsComposite.setBackground(getBackground());
		hostsComposite.setLayout(new GridLayout());
		((GridLayout)hostsComposite.getLayout()).marginHeight = 0;
		((GridLayout)hostsComposite.getLayout()).marginWidth = 0;
		((GridLayout)hostsComposite.getLayout()).verticalSpacing = 0;
		
		threadingCombo = new Combo(new TitlePanel(hostsComposite, TestEditorPlugin.getString("HOSTS_EDITOR_THREADING_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		threadingCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));		
		threadingCombo.getParent().setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		threadingCombo.setItems(new String[]{TestEditorPlugin.getString("MULTITHREADED_THREAD"), TestEditorPlugin.getString("MULTITHREADED_PROCESS")});
		threadingCombo.select(((TEMDistribution)element).getHosts().isMultiThreaded() ? 0 : 1);
		threadingCombo.addSelectionListener(selectionListener);

        hostsTable = new HostsTable(new GrabbingTitlePanel(hostsComposite, TestEditorPlugin.getString("GENERIC_HOSTS_LABEL")), ((TEMDistribution)element).getHosts(), this);
        hostsTable.getParent().setLayoutData(new GridData(GridData.FILL_BOTH));
		hostsTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
        clustersTable = new ClustersTable(new GrabbingTitlePanel(sashForm, TestEditorPlugin.getString("GENERIC_CLUSTERS_LABEL")), ((TEMDistribution)element).getClusters(), this);
		clustersTable.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		sashForm.setWeights(weights);
		
		setMinSize(500, 400);
		
		setContent(content);
		
		//new DistributionPoller(distribution, this, true);
    }
    
	public void dispose()
	{
		weights = sashForm.getWeights();
		super.dispose();
	}
	
	public void hostNameUpdated()
	{
		section.getViewer().refresh((TEMDistribution)element);
		clustersTable.getViewer().refresh();
	}
	
	class DistributionEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Hosts Editor - selection change detected");
			
			Object source = e.getSource();
			
			if (source == threadingCombo)
			{
				boolean multiThreaded = threadingCombo.getSelectionIndex() == 0;
				
				if (((TEMDistribution)element).getHosts().isMultiThreaded() != multiThreaded)
				{
					((TEMDistribution)element).getHosts().setMultiThreaded(multiThreaded);
					markDirty();
				}
			}
		}
	}
	
	public void reset()
	{
		((TEMDistribution)element).getScapaController().tested = false;
		((TEMDistribution)element).getScapaController().connectionErrorMsg = null;
		
		((TEMDistribution)element).getHosts().resetAllHosts(false, false, "");
		
		refreshUI();
		
		getScapaTreeSection().reconfigureDistributionPoller();
	}
	
	public void refreshUI()
	{
		controllerComposite.refreshUI();
		hostsTable.refreshUI();
	}
}
