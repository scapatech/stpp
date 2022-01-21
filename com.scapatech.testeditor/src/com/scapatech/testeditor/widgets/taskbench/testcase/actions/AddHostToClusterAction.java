package com.scapatech.testeditor.widgets.taskbench.testcase.actions;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ArrayContentProvider;
import org.eclipse.jface.viewers.LabelProvider;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.dialogs.ListDialog;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class AddHostToClusterAction extends TestSuiteElementAction
{
	ArrayList names = new ArrayList();
	
	public AddHostToClusterAction(TEMTestCaseElement macroElement, ScapaTreeSection section)
	{
		//super(macroElement, "Add Host", "Includes a Host in this Cluster", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_MACHINEHOST), section);
		super(macroElement, TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_ADD"), TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_INCLUDES"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_MACHINEHOST), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Adding a Host to a Cluster");
		section.setWaitCursor(true);
		
		try
		{
			List hosts = ((TEMTestCaseElement)testSuiteElement).getDistribution().getHosts().getMachineHosts();
			
			ArrayList clusterHosts = ((TEMCluster)testSuiteElement).getHostNames();
			
			for (int i=0; i<hosts.size(); i++)
			{
				String hostName = ((TEMHost)hosts.get(i)).getNamePortString();
				
				boolean found = false;
				
				for (int j=0; j<clusterHosts.size(); j++)
				{
					if (hostName.equals(((TEMHostName)clusterHosts.get(j)).getName()))
					{
						found = true; 
						break;
					} 
				}
				
				if (!found) names.add(hostName);
			}
	
			if (names.size() == 0)
			{
				//MessageDialog.openInformation(getShell(), "Cannot Add Host", "This Cluster already refers to all Hosts");
				MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_OPEN_INFO_CANT_ADD"), TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_OPEN_INFO_CANT_ADD1"));
				section.setWaitCursor(false);
				return;
			}

			HostChooserDialog dialog = new HostChooserDialog();
			dialog.open();
			
			if (dialog.getReturnCode() == ListDialog.OK)
			{
				if (dialog.getResult().length > 0)
				{
					for (int i=0; i<dialog.getResult().length; i++)
					{
						((TEMCluster)testSuiteElement).addHostName(new TEMHostName((TEMTestCaseElement)testSuiteElement, (String)dialog.getResult()[i]));
					}
		
					section.getViewer().refresh((TEMTestCaseElement)testSuiteElement);
					section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
					section.markDirty();
				}			
			}
		}
		catch (TEMInvalidTestException e)
		{
			//MessageDialog.openError(getShell(), "Cannot Add Host(s)", "Could not add the Host(s)\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_OPEN_ERROR_CANT_ADD"), TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_OPEN_ERROR_CANT_ADD1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class HostChooserDialog extends ListDialog
	{
		public HostChooserDialog() throws TEMInvalidTestException
		{
			super(AddHostToClusterAction.this.getShell());
			//setTitle("Add Host");
			setTitle(TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_ADD"));
			//setMessage("Choose from the list of available Hosts.");
			setMessage(TestEditorPlugin.getString("ADD_HOST_TO_CLUSTER_ACTION_CHOOSE_HOSTS"));
			setShellStyle(getShellStyle() | SWT.RESIZE);
			setContentProvider(new HostContentProvider());
			setLabelProvider(new HostLabelProvider());
			
			setInput(names);
			setInitialSelections(new Object[]{names.get(0)});
		}
		
		protected int getTableStyle()
		{
			return SWT.MULTI;
		}
	}

	class HostContentProvider extends ArrayContentProvider
	{
		public Object[] getElements(Object inputElement)
		{
			return names.toArray();
		}
	}
	
	class HostLabelProvider extends LabelProvider
	{
		public Image getImage(Object element)
		{
			return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MACHINEHOST);
		}
		 
		public String getText(Object element)
		{
		   return element.toString();
		}
	}
}
	

