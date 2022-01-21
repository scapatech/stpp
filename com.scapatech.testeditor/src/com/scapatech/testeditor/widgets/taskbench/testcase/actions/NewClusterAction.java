package com.scapatech.testeditor.widgets.taskbench.testcase.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMMachineHost;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class NewClusterAction extends TestSuiteElementAction
{
	TEMClusters clusters;
	TEMHosts hosts;
	
	public NewClusterAction(TEMTestCaseElement macroElement, ScapaTreeSection section)
	{
		super(macroElement, TestEditorPlugin.getString("NEW_CLUSTER_ACTION_ADD_CLUSTER"), TestEditorPlugin.getString("NEW_CLUSTER_ACTION_CREATE_CLUSTER"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_CLUSTER), section);
		
		if (macroElement instanceof TEMMachineHost)
		{
			setText(TestEditorPlugin.getString("NEW_CLUSTER_ACTION_INSERT_CLUSTER"));
			setToolTipText(TestEditorPlugin.getString("NEW_CLUSTER_ACTION_CREATE_INSERT"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Cluster element");
		section.setWaitCursor(true);
		
		try
		{
			clusters = ((TEMTestCaseElement)testSuiteElement).getDistribution().getClusters();
			hosts = ((TEMTestCaseElement)testSuiteElement).getDistribution().getHosts();
			
			NewClusterDialog dialog = new NewClusterDialog(getShell());
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMCluster newCluster = new TEMCluster((TEMTestCaseElement)testSuiteElement, dialog.getValue());
				
				for (int i=0; i<dialog.getSelectedHosts().length; i++)
				{
					newCluster.addHostName(new TEMHostName(newCluster, dialog.getSelectedHosts()[i]));	
				}
				
				((TEMClusters)testSuiteElement).addCluster(newCluster);
	
				section.markDirty();			
				section.getViewer().refresh((TEMTestCaseElement)testSuiteElement);
				section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			}
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_CLUSTER_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_CLUSTER_ACTION_OPEN_ERROR_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class NewClusterDialog extends InputDialog
	{
		List list;
		
		String [] hostsArray;
		
		public NewClusterDialog (Shell shell)
		{
			super(shell, TestEditorPlugin.getString("NEW_CLUSTER_ACTION_CREATE_NEW_CLUSTER"), TestEditorPlugin.getString("NEW_CLUSTER_ACTION_CLUSTER_NAME"), "", new ClusterNameValidator());
		}
		
		public Control createDialogArea(Composite parent)
		{
			Composite composite = (Composite) super.createDialogArea(parent);

			Composite hostComposite = new Composite(parent, SWT.NONE);
			hostComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
			hostComposite.setLayout(new GridLayout());
			
			Group hostGroup = new Group(hostComposite, SWT.NONE);
			hostGroup.setText(TestEditorPlugin.getString("NEW_CLUSTER_ACTION_HOSTS_IN_CLUSTER"));
			hostGroup.setLayoutData(new GridData(GridData.FILL_BOTH));
			hostGroup.setLayout(new GridLayout());
			
			list = new List(hostGroup, SWT.MULTI | SWT.BORDER);
			list.setLayoutData(new GridData(GridData.FILL_BOTH));
			((GridData)list.getLayoutData()).heightHint = 100;
			
			ArrayList machineHosts = hosts.getMachineHosts();
			for (int i=0; i<machineHosts.size(); i++)
			{
				list.add(((TEMHost)machineHosts.get(i)).getNamePortString());
			}
			list.select(0);
			
			Label label = new Label(hostGroup, SWT.NONE);
			label.setText(TestEditorPlugin.getString("NEW_CLUSTER_ACTION_NOTE_CLUSTER"));

			//add controls to composite as necessary
			return composite;
		}
		
		public void okPressed()
		{
			hostsArray = list.getSelection();
			super.okPressed();
		}
		
		public void cancelPressed()
		{
			hostsArray = list.getSelection();
			super.cancelPressed();
		}
		
		public String [] getSelectedHosts()
		{
			return hostsArray;
		}
	}
	
	class ClusterNameValidator implements IInputValidator
	{
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_CLUSTER_ACTION_RETURN_CANT_BE_EMPTY");
			}
			else if (clusters.isClusterNameUsed(name, null))
			{
				return TestEditorPlugin.getString("NEW_CLUSTER_ACTION_RETURN_CLUSTER_NAME", name);
			}
			else
			{
				return null;
			}
		}
	}		

}
