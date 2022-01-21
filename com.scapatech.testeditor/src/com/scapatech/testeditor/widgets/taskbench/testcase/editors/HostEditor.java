package com.scapatech.testeditor.widgets.taskbench.testcase.editors;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.utils.Utilities;

public class HostEditor extends ElementEditor implements DistributionPollee
{
	Combo protocolCombo;
	Combo nameCombo;
	Text nameText;
	Text roleText;
	Text portText;
	Button defaultPortButton;	
	Label statusImageLabel, statusTextLabel;
	
	HostEditorSelectionListener selectionListener;
	HostEditorModifyListener modifyListener;
	
	TEMHost host;
	TEMHostName hostName;
	
    public HostEditor(Composite parent, TEMHost host, TEMHostName hostName, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, host, section);
        TestEditorPlugin.DBG.info("Host Editor constructor - assigning widgets");

        this.host = host;
        this.hostName = hostName;

		selectionListener = new HostEditorSelectionListener();
		modifyListener = new HostEditorModifyListener();

		if (hostName == null)
		{
			nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
			nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			nameText.setText(host.getName());
			nameText.addModifyListener(modifyListener);
			//nameText.addFocusListener(focusListener);
		}
		else
		{
			nameCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("HOST_EDITOR_HOST_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
			nameCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));		
			nameCombo.setItems(((TEMCluster)hostName.getParent()).getAlternativeHostNames(hostName));
			nameCombo.select(nameCombo.indexOf(hostName.getName()));
			nameCombo.addSelectionListener(selectionListener);
		}

		roleText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("HOST_EDITOR_ROLE_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		roleText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		roleText.setText(host.getRole());
		
		protocolCombo = new Combo(new TitlePanel(northPanel, TestEditorPlugin.getString("HOST_EDITOR_PROTOCOL_COMBO")), SWT.DROP_DOWN | SWT.READ_ONLY | SWT.BORDER);
		protocolCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));		
		protocolCombo.setItems(TEMHost.protocolDescriptions);
		protocolCombo.select(host.getProtocol());
		protocolCombo.addSelectionListener(selectionListener);
	
		Composite portComposite = new Composite(new TitlePanel(northPanel, TestEditorPlugin.getString("HOST_EDITOR_PORT_COMPOSITE")), SWT.NONE);
		portComposite.setBackground(getBackground());
		portComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		portComposite.setLayout(new GridLayout(3, false));
		((GridLayout)portComposite.getLayout()).marginHeight = 0;
		((GridLayout)portComposite.getLayout()).marginWidth = 0;
		portText = new Text(portComposite, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
		portText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		portText.setText(new Integer(host.getPort()).toString());
		portText.addModifyListener(modifyListener);
		portText.addVerifyListener(numericVerifyListener);
		//portText.addFocusListener(focusListener);
		defaultPortButton = new Button(portComposite, SWT.PUSH);
		defaultPortButton.setText(TestEditorPlugin.getString("GENERIC_DEFAULT_BUTTON"));
		defaultPortButton.addSelectionListener(selectionListener);
		
		Composite statusComposite = new Composite(new TitlePanel(northPanel, TestEditorPlugin.getString("STATUS")), SWT.NONE);
		statusComposite.setBackground(getBackground());
		statusComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		statusComposite.setLayout(new GridLayout(2, false));
		((GridLayout)statusComposite.getLayout()).marginHeight = 0;
		((GridLayout)statusComposite.getLayout()).marginWidth = 0;

		statusImageLabel = new Label(statusComposite, SWT.NONE);
		statusImageLabel.setLayoutData(new GridData());
		statusImageLabel.setBackground(getBackground());
		
		statusTextLabel = new Label(statusComposite, SWT.NONE);
		statusTextLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		statusTextLabel.setBackground(getBackground());
		
		refreshUI();
		
		setMinHeight(175);
		
		setContent(content);
    }
    
    public void reset()
    {
    	resetStatus();
    	
    	section.usurpDistributionPoller();
    }
    
    void resetStatus()
    {
    	host.tested = false;
    	host.connected = false;
    	host.connectionErrorMsg = "";
    	
    	refreshUI();
    }
    
    public void refreshUI()
    {
    	statusImageLabel.setImage(TestEditorPlugin.img.getImage(host.tested ? (host.connected ? TestEditorImageManager.IMG_VALID : TestEditorImageManager.IMG_INVALID) : TestEditorImageManager.IMG_UNKNOWN));
    	
    	String msg = "Available";
    	
    	if (!host.connected)
    	{
			try
			{
				int errorCode = Integer.parseInt(host.connectionErrorMsg);
				
				if (errorCode == 0)
					msg = "Error Code = 0";
				else if (errorCode > 0)
					msg = Utilities.getWindowsErrorMessage(errorCode);
				else
					msg = DistributionPoller.getMessage(errorCode);
			}
			catch (Exception e)
			{
				msg = host.connectionErrorMsg;
			}
			
			if (msg == null || msg.trim().length() == 0)
				msg = "Checking...";
    	}
    	
    	statusTextLabel.setText(msg);
    }
	
	class HostEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			try
			{
				Object source = event.getSource();
	
				if (source == nameText)
				{
					if (nameText.getText().equals("")) 
						return;
					
					String newName = nameText.getText();
					
					if (!host.getName().equals(newName))
					{
						host.setName(newName);
						resetStatus();
						refreshTree(host.getDistribution());
						markDirty();
					}
				}
				else if (source == portText)
				{
					int newPort;
					
					if (portText.getText().equals("")) 
						newPort = host.getPort();
					else
					{
						try
						{
							newPort = (new Integer(portText.getText()).intValue());
						}
						catch (NumberFormatException e)
						{
							MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), TestEditorPlugin.getString("HOST_EDITOR_OPEN_ERROR_INV_PORT_NO"));
							newPort = host.getPort();
							portText.setText(""+newPort);															
						}
					}
					
					if (host.getPort() != newPort)
					{
						host.setPort(newPort);
						resetStatus();
						refreshTree(host.getDistribution());
						if (hostName != null)
						{
							nameCombo.setItems(((TEMCluster)hostName.getParent()).getAlternativeHostNames(hostName));
							nameCombo.select(nameCombo.indexOf(hostName.getName()));
						}

						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException e)
			{
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), e.getMessage());
			}
		}
	}
	
	class HostEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Host Editor - selection change detected");
			try
			{
				Object source = e.getSource();
				
				if (source == nameCombo)
				{
					String newName = nameCombo.getItem(nameCombo.getSelectionIndex());
					
					if (!hostName.getName().equals(newName))
					{
						hostName.setName(newName);

						host = host.getDistribution().getHosts().getHost(hostName);
						
						nameCombo.setItems(((TEMCluster)hostName.getParent()).getAlternativeHostNames(hostName));
						nameCombo.select(nameCombo.indexOf(hostName.getName()));
						
						roleText.setText(host.getRole());
						protocolCombo.select(host.getProtocol());
						portText.setText(new Integer(host.getPort()).toString());
						
						resetStatus();
						HostEditor.this.refreshTree(hostName.getParent());
						markDirty();
					}
				}
				else if (source == protocolCombo)
				{
					int newProtocol = protocolCombo.getSelectionIndex();
					
					if (host.getProtocol() != newProtocol)
					{
						host.setProtocol(newProtocol);
						resetStatus();
						markDirty();
					}
				}
				else if (source == defaultPortButton)
				{
					portText.setText("" + TEMHost.DEFAULT_PORT);
					
					int newPort = (new Integer(portText.getText()).intValue());
					
					if (host.getPort() != newPort)
					{
						host.setPort(newPort);
						resetStatus();
						markDirty();
					}
				}
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.error("Cannot Update TestCase"+ex.getMessage());
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), ex.getMessage());
			}
		}
	}
}
