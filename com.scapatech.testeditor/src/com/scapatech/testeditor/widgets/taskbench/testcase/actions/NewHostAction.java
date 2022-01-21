package com.scapatech.testeditor.widgets.taskbench.testcase.actions;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMMachineHost;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;

public class NewHostAction extends TestSuiteElementAction
{
	public NewHostAction(TEMTestCaseElement macroElement, ScapaTreeSection section)
	{
		super(macroElement, TestEditorPlugin.getString("NEW_HOST_ACTION_ADD_HOST"), TestEditorPlugin.getString("NEW_HOST_ACTION_CREATE_HOST"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_HOST), section);
		
		if (macroElement instanceof TEMMachineHost)
		{
			setText(TestEditorPlugin.getString("NEW_HOST_ACTION_INSERT_HOST"));
			setToolTipText(TestEditorPlugin.getString("NEW_HOST_ACTION_CREATE_INSERT"));
		}
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Creating a new Host element");
		section.setWaitCursor(true);
		
		try
		{
			InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_HOST_ACTION_SPECIFY_HOST"), TestEditorPlugin.getString("NEW_HOST_ACTION_HOST_NAME"), "", new HostNameValidator());
			
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				TEMMachineHost newHost = new TEMMachineHost((TEMTestCaseElement)testSuiteElement, TEMHost.getHostFromValue(dialog.getValue()), TEMHost.getPortFromValue(dialog.getValue()));
				
				((TEMHosts)testSuiteElement).addHost(newHost);
	
				section.markDirty();
				((TEMTestCaseElement)testSuiteElement).getDistribution().getClusters().resetAllHostsCluster();
				section.getViewer().refresh(((TEMTestCaseElement)testSuiteElement).getDistribution());
				section.getViewer().setSelection(new StructuredSelection(testSuiteElement), true);
			}
		}
		catch (TEMInvalidTestException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("NEW_HOST_ACTION_OPEN_ERROR_CANT_CREATE"), TestEditorPlugin.getString("NEW_HOST_ACTION_OPEN_ERROR_CANT_CREATE1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	class HostNameValidator implements IInputValidator
	{
		TEMHosts hosts;
		
		public HostNameValidator() throws TEMInvalidTestException
		{
			hosts = ((TEMTestCaseElement)testSuiteElement).getHosts();
		}
		
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_HOST_ACTION_RETURN_CANT_BE_EMPTY");
			}
			else if (hosts.isHostNameUsed(TEMHost.getHostFromValue(name), TEMHost.getPortFromValue(name), null))
			{
				return TestEditorPlugin.getString("NEW_HOST_ACTION_RETURN_HOST_NAME", name);
			}
			else
			{
				return null;
			}
		}
	}
}
