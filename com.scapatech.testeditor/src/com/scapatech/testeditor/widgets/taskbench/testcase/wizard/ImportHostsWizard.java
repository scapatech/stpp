package com.scapatech.testeditor.widgets.taskbench.testcase.wizard;

import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.wizard.Wizard;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard.VariantsFileSelectionPage;

public class ImportHostsWizard extends Wizard
{
	protected VariantsFileSelectionPage fileSelectionPage;
	protected HostsMappingPage mappingPage;
	
	TEMHosts hosts;
	ScapaTreeSection section;
	
	public ImportHostsWizard(TEMHosts hosts, ScapaTreeSection section)
	{
		super();
		TestEditorPlugin.DBG.info("Import Hosts Wizard constructor");
		setWindowTitle(TestEditorPlugin.getString("IMPORT_HOSTS_WIZARD_NAME"));
		setDefaultPageImageDescriptor(TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SCAPA_TECHNOLOGIES_LOGO));
		
		this.section = section;
		this.hosts = hosts;
	}
	
	public HostsMappingPage getMappingPage()
	{
		return mappingPage;
	}
	
	public VariantsFileSelectionPage getFileSelectionPage()
	{
		return fileSelectionPage;
	}
	
	public TEMHosts getHosts()
	{
		return hosts;
	}
	
	public void addPages()
	{
		super.addPages();
		
		fileSelectionPage = new VariantsFileSelectionPage("file");
		addPage(fileSelectionPage);
		
		mappingPage = new HostsMappingPage(TestEditorPlugin.getString("mapping"));
		addPage(mappingPage);
	}
	
	public boolean performFinish()
	{
		TestEditorPlugin.DBG.info(TestEditorPlugin.getString("IMPORT_HOSTS_WIZARD_FINALIZING"));
		((ImportHostsWizardDialog)getContainer()).setWaitCursor(true);
		
		boolean success = false;
		
		if (getMappingPage().updateTestCase())
		{
			section.markDirty();
			try
			{
				hosts.getDistribution().getClusters().resetAllHostsCluster();
				section.getViewer().refresh(hosts.getDistribution());
				section.getViewer().setSelection(new StructuredSelection(hosts), true);
			}
			catch (TEMInvalidTestException e) {}
			
			success = true;
		}
		
		((ImportHostsWizardDialog)getContainer()).setWaitCursor(false);
		
		return success;
	}
}
