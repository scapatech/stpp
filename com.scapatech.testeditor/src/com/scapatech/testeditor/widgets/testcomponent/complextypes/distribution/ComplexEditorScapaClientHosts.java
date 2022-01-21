package com.scapatech.testeditor.widgets.testcomponent.complextypes.distribution;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.ToolBar;
import org.eclipse.swt.widgets.ToolItem;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCasesContainerTest;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMInstanceHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMMachineHost;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.DistributionPollee;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.DistributionPoller;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.IDistributionEditor;
import com.scapatech.testeditor.widgets.taskbench.testcase.tables.HostsTable;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

public class ComplexEditorScapaClientHosts extends Composite implements IDialogSettingsProvider, DistributionPollee
{
	static final String ADD_HOST_TOOLTIP		= "Add a new Agent Host to the list";
	static final String DELETE_HOST_TOOLTIP		= "Delete the selected Agent Host from the list";
	
	HostsTable table;
	
	ToolItem addItem, deleteItem;
	
	ScapaDialogSettings settings;
	
	MySelectionListener selectionListener = new MySelectionListener();
	
	IDistributionEditor editor;
	
	DistributionPoller poller;
	
	TEMHosts hosts;
	
	public ComplexEditorScapaClientHosts(Composite parent, String hostsString, IDistributionEditor editor) throws TEMInvalidTestException
	{
		super(parent, SWT.NONE);
		
		this.editor = editor;
		
		getSettings().open();
		
		setLayout(new GridLayout(2, false));
        ((GridLayout)getLayout()).marginHeight = 0;
        ((GridLayout)getLayout()).marginWidth = 0;
        
        hosts = fromString(hostsString);
        
        table = new HostsTable(this, hosts, editor);
        table.setLayoutData(new GridData(GridData.FILL_BOTH));
        table.getViewer().getTable().addSelectionListener(selectionListener);
        
	    ToolBar toolbar = new ToolBar(this, SWT.FLAT | SWT.WRAP | SWT.RIGHT | SWT.VERTICAL);
	    toolbar.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
	    toolbar.setBackground(getBackground());
	    
        addItem = new ToolItem(toolbar, SWT.PUSH);
        addItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ADD));
        if (editor == null)
        	addItem.setEnabled(false);
        else
        	addItem.addSelectionListener(selectionListener);
        addItem.setToolTipText(ADD_HOST_TOOLTIP);
        
        deleteItem = new ToolItem(toolbar, SWT.PUSH);
        deleteItem.setImage(TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_REMOVE));
        if (editor == null)
        	deleteItem.setEnabled(false);
        else
        	deleteItem.addSelectionListener(selectionListener);
        deleteItem.setToolTipText(DELETE_HOST_TOOLTIP);

        poller = new DistributionPoller(this);
        poller.configure(hosts.getDistribution(), this, true, null);
	}
	
	public String getHostsString()
	{
		return toString(hosts);
	}
	
	private static TEMHosts fromString(String s) throws TEMInvalidTestException
	{
		TEMTestCasesContainerTest tmpTest = new TEMTestCasesContainerTest();
		TEMTestCase testcase = new TEMTestCase(tmpTest);
		
		TEMHosts hosts = testcase.getDistribution().getHosts();
		
		testcase.getDistribution().getScapaController().setController("localhost");
		testcase.getDistribution().getScapaController().setControllerPort(10232);
		
		if (s != null && s.length() > 0)
		{
			String [] hostsArray = s.split(",");
			
			hosts.getAllHosts().set(0, new TEMInstanceHost(hosts, new com.scapatech.controller.testruntimemodel.Host(hostsArray[0])));
			
			for (int i=1; i<hostsArray.length; i++)
			{
				// We're just using the test harness host here, temporarily, because it already has an appropriate string-based constructor
				com.scapatech.controller.testruntimemodel.Host harnessHost = new com.scapatech.controller.testruntimemodel.Host(hostsArray[i]);
				
				int port = harnessHost.getPort() == null || harnessHost.getPort().equalsIgnoreCase("null") ? TEMHost.DEFAULT_PORT : Integer.parseInt(harnessHost.getPort());
				int protocol = harnessHost.getProtocol().equalsIgnoreCase(TEMHost.protocols[TEMHost.PIPE]) ? TEMHost.PIPE : TEMHost.SOCK;

				TEMMachineHost h = new TEMMachineHost(hosts, harnessHost.getName(), protocol, port);
				
				hosts.addHost(h);
			}
		}
		
		return hosts;
	}
	
	private static String toString(TEMHosts h)
	{
		StringBuffer buffy = new StringBuffer();
		
		ArrayList allHosts = h.getAllHosts();
		
		for (int i=0; i<allHosts.size(); i++)
		{
			TEMHost host = (TEMHost)allHosts.get(i);
			
			buffy.append((i==0?"":",") + host.getName());
			
			if (host.getProtocol() != TEMHost.SOCK)
				buffy.append(":" + host.getPort() + ":" + TEMHost.protocols[host.getProtocol()]);
			else if (host.getPort() != TEMHost.DEFAULT_PORT)
				buffy.append(":" + host.getPort());
		}
		
		return buffy.toString();
	}
	
	public TEMHosts getHosts()
	{
		return table.getHosts();
	}
	
	public void refresh()
	{
		table.refreshUI();
		
		hostSelected();
	}

	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new NullDialogSettings()) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		//weight = ITSADialogSettings.getInt(settings, WEIGHT, weight);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		//settings.put(WEIGHT, weight);
	}

	class MySelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object o = e.getSource();
			
			if (o == addItem)
				addHost();
			else if (o == deleteItem)
				removeFragment(false);
			else if (o == table.getViewer().getTable())
				hostSelected();
		}
	}
	
	void addHost()
	{
		InputDialog dialog = new InputDialog(getShell(), TestEditorPlugin.getString("NEW_HOST_ACTION_SPECIFY_HOST"), TestEditorPlugin.getString("NEW_HOST_ACTION_HOST_NAME"), "", new HostNameValidator());
		
		dialog.open();
		
		if (dialog.getReturnCode() == InputDialog.OK)
		{
			try
			{
				TEMMachineHost newHost = new TEMMachineHost(table.getHosts(), TEMHost.getHostFromValue(dialog.getValue()), TEMHost.getPortFromValue(dialog.getValue()));
				
				table.getHosts().addHost(newHost);
				
				table.refreshUI();
				hostSelected();
	
				if (editor != null)
					editor.markDirty();
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
	}
	

	void removeFragment(boolean retainValue)
	{
		try
		{
			int selectedIndex = table.getViewer().getTable().getSelectionIndex();
			
			IStructuredSelection selected = (IStructuredSelection)table.getViewer().getSelection();
			
			table.getHosts().removeChild((TEMHost)selected.getFirstElement());
			
			table.refreshUI();
			
			Object [] elements = table.getElements("");
			
			if (elements.length > 0)
			{
				while (selectedIndex > elements.length - 1)
					selectedIndex--;
				
				table.getViewer().setSelection(new StructuredSelection(elements[selectedIndex]));
			}
			
			hostSelected();
			
			if (editor != null)
				editor.markDirty();
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
	}
	
	void hostSelected()
	{
		deleteItem.setEnabled(editor != null && !table.getViewer().getSelection().isEmpty() && table.getViewer().getTable().getSelectionIndex() > 0);
	}

	public void reset()
	{
		table.reset();
	}
	
	public void refreshUI()
	{
		table.refreshUI();
	}
	
	class HostNameValidator implements IInputValidator
	{
		public String isValid(String name)
		{
			if (name.equals(""))
			{
				return TestEditorPlugin.getString("NEW_HOST_ACTION_RETURN_CANT_BE_EMPTY");
			}
			else if (table.getHosts().isHostNameUsed(TEMHost.getHostFromValue(name), TEMHost.getPortFromValue(name), null))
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
