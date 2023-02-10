package com.scapatech.testeditor.widgets.taskbench.testcase.tables;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMInstanceHost;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.DistributionPollee;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.IDistributionEditor;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class HostsTable extends LegacyTableAdapter implements DistributionPollee
{
	public static final int NAME_COLUMN = 0;
	public static final int ROLE_COLUMN = 1;
	public static final int PROTOCOL_COLUMN = 2;
	public static final int PORT_COLUMN = 3;
	public static final int DEFAULT_PORT_COLUMN = 4;
	public static final int STATUS_COLUMN = 5;
	
	IDistributionEditor editor;
	TEMHosts hosts;
	
    public HostsTable(Composite parent, TEMHosts hosts, IDistributionEditor editor) throws TEMInvalidTestException
    {
        super(parent);
        
        TestEditorPlugin.DBG.info("Actions Table constructor");
        
		this.hosts = hosts;
	
		this.editor = editor;
		
		viewer.getTable().setBackground(editor == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);

		setColumnNames(new String[]{TestEditorPlugin.getString("GENERIC_TABLE_COLUMN_HOST"), TestEditorPlugin.getString("HOSTS_TABLE_COLUMN_ROLE"), TestEditorPlugin.getString("HOSTS_TABLE_COLUMN_PROTOCOL"), TestEditorPlugin.getString("HOSTS_TABLE_COLUMN_PORT"), TestEditorPlugin.getString("HOSTS_TABLE_COLUMN_DEFAULTPORT"), TestEditorPlugin.getString("STATUS")});
		
		viewer.setColumnProperties(getColumnNames());
		
		setColumnTypes(new int[]{TEXT, LABEL, CHOICE, INTEGER, BOOLEAN, LABEL});
		
		autoSizeOnContents = new boolean[]{true, true, true, true, true, true};
		columnExpands = new boolean[]{true, false, false, false, false, false};
		
		configure();
		
		enablePopupMenu();
	}
    
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ExportToCSVAction(this));
	}

    
    public TEMHosts getHosts()
    {
    	return hosts;
    }

	public Object[] getElements(Object inputObject)
	{
		return hosts.getChildren();
	}
	
	public boolean canModify(Object element, String property)
	{
		return editor == null ? false : super.canModify(element, property);
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (element instanceof TEMHost)
		{
			if (columnIndex == NAME_COLUMN)
				return TestSuiteImages.getImage((TEMHost)element);
			else if (columnIndex == STATUS_COLUMN)
				return TestEditorImageManager.INSTANCE.getImage(((TEMHost)element).tested ? (((TEMHost)element).connected ? TestEditorImageManager.IMG_VALID : TestEditorImageManager.IMG_INVALID) : TestEditorImageManager.IMG_UNKNOWN);
		}
	
		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (element instanceof TEMHost)
		{
			TEMHost host = (TEMHost)element;
			
			switch (columnIndex)
			{
				case NAME_COLUMN:
					return host.getNamePortString();
				case PROTOCOL_COLUMN:
					return TEMHost.protocolDescriptions[host.getProtocol()];
				case PORT_COLUMN:
					return "" + host.getPort();
				case DEFAULT_PORT_COLUMN:
					return host.getPort() == TEMHost.DEFAULT_PORT ? TestEditorPlugin.getString("GENERIC_TABLE_RETURN_TRUE") : TestEditorPlugin.getString("GENERIC_TABLE_RETURN_FALSE");
				case ROLE_COLUMN:
					return host.getRole();
				case STATUS_COLUMN:
					return "";
					
			}
		}
		TestEditorPlugin.DBG.warning("Element is not a Host");
		return TestEditorPlugin.getString("HOSTS_TABLE_RETURN_NOT_HOST");
	}
	
	public Object getValue(Object element, String property)
	{
		if (element instanceof TEMHost)
		{
			switch (getColumn(property))
			{
				case DEFAULT_PORT_COLUMN:
					return new Boolean(((TEMHost)element).getPort() == TEMHost.DEFAULT_PORT);
			}
		}
		return super.getValue(element, property);		
	}
	
	public void valueChanged(Object element, int column, Integer newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMHost)
			{
				TEMHost host = (TEMHost)element;
				
				try
				{	
					switch (column)
					{
						case PROTOCOL_COLUMN:
							int newProtocol = newValue.intValue();
							if (newProtocol != host.getProtocol())
							{
								host.setProtocol(newProtocol);
								
								if (editor != null)
									editor.markDirty();
								
								resetStatus(host);
							}
							break;
						case PORT_COLUMN:
							int newPort = newValue.intValue();
							if (host instanceof TEMInstanceHost || !hosts.isHostNameUsed(host.getName(), newPort, host))
							{
								if (newPort != host.getPort())
								{
									host.setPort(newPort);
									
									if (editor != null)
									{
										editor.markDirty();
										editor.refreshTree(host);
										editor.hostNameUpdated();
									}
									
									resetStatus(host);
								}							
							}
							break;
					}
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.error("Cannot Update TestCase"+e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), e.getMessage());
				}
			}
		}
	}
	
	public void valueChanged(Object element, int column, Boolean newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMHost)
			{
				TEMHost host = (TEMHost)element;
				
				try
				{	
					switch (column)
					{
						case DEFAULT_PORT_COLUMN:
							boolean newDefaultPort = newValue.booleanValue();
							if (newDefaultPort != (host.getPort() == TEMHost.DEFAULT_PORT))
							{
								if (newDefaultPort)
								{
									if (host instanceof TEMInstanceHost || !hosts.isHostNameUsed(host.getName(), TEMHost.DEFAULT_PORT, host))
									{
										host.setPort(TEMHost.DEFAULT_PORT);
										
										if (editor != null)
										{
											editor.markDirty();
											editor.refreshTree(host);	
											editor.hostNameUpdated();
										}
										
										resetStatus(host);
									}
								}
							}							
							break;
					}
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.error("Cannot Update TestCase"+e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), e.getMessage());
				}
			}
		}
	}

	public void valueChanged(Object element, int column, String newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMHost)
			{
				TEMHost host = (TEMHost)element;
				
				try
				{	
					switch (column)
					{
						case NAME_COLUMN:
							
							String newHostName = TEMHost.getHostFromValue(newValue);
							int newPort = TEMHost.getPortFromValue(newValue);
							
							if (host instanceof TEMInstanceHost || !hosts.isHostNameUsed(newHostName, newPort, host))
							{	
								String oldName = host.getNamePortString();
								
								boolean updateEditor = false;
								if (newPort != host.getPort())
								{
									host.setPort(newPort);
									updateEditor = true;
									
								}
								if (!newHostName.equals(host.getName()))
								{
									host.setName(newHostName);
									updateEditor = true;
									
								}
								if (updateEditor)
								{
									if (editor != null)
									{
										editor.markDirty();
										editor.refreshTree(host);
										editor.hostNameUpdated();
									}
									
									resetStatus(host);
								}
							}							
							break;
					}
				}
				catch (TEMInvalidTestException e)
				{
					TestEditorPlugin.DBG.error("Cannot Update TestCase"+e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), e.getMessage());
				}
			}
		}
	}

	public String [] getComboChoices(Object element, int columnIndex)
	{
		switch (columnIndex)
		{
			case PROTOCOL_COLUMN:
				return TEMHost.protocolDescriptions;
		}
		
		return super.getComboChoices(element, columnIndex);
	}
	
	public void reset()
	{
		hosts.resetAllHosts(false, false, null);

		refreshUI();
		
		if (editor != null)
			((ElementEditor)editor).getScapaTreeSection().reconfigureDistributionPoller();
	}

	void resetStatus(TEMHost h)
	{
		if (h instanceof TEMInstanceHost)
		{
			try
			{
				h.getHosts().resetAllHosts(false, false, null);
			}
			catch (Exception e){}
		}

		h.connected = false;
		h.tested = false;
		h.connectionErrorMsg = null;
		
		refreshUI();
		
		try
		{
			if (editor != null)
				((ElementEditor)editor).getScapaTreeSection().setDistributionPollerReconfigured();	// Ignore the next validation result
		}
		catch (Exception e){}
	}
	
	public void refreshUI()
	{
		try
		{
			if (viewer != null && !viewer.getControl().isDisposed())
				viewer.refresh();
		}
		catch (Throwable t){t.printStackTrace();}
	}
}
