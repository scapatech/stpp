package com.scapatech.testeditor.widgets.taskbench.testcase.tables;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class ClusterHostsTable extends LegacyTableAdapter
{
	public static final int NAME_COLUMN = 0;
	public static final int PROTOCOL_COLUMN = 1;
	public static final int PORT_COLUMN = 2;
	public static final int DEFAULT_PORT_COLUMN = 3;	
	
	ElementEditor editor;
	TEMCluster cluster;
	
    public ClusterHostsTable(Composite parent, TEMCluster cluster, ElementEditor editor) throws TEMInvalidTestException
    {
        super(parent);
        
        TestEditorPlugin.DBG.info("ClusterHostsTable constructor");
        
		this.cluster = cluster;
	
		this.editor = editor;

		setColumnNames(new String[]{TestEditorPlugin.getString("CLUSTER_HOSTS_TABLE_COLUMN_HOST"), TestEditorPlugin.getString("CLUSTER_HOSTS_TABLE_COLUMN_PROTOCOL"), TestEditorPlugin.getString("CLUSTER_HOSTS_TABLE_COLUMN_PORT"), TestEditorPlugin.getString("CLUSTER_HOSTS_TABLE_COLUMN_DEF_PORT")});
		
		setColumnTypes(new int[]{CHOICE, CHOICE, INTEGER, BOOLEAN});
		
		autoSizeOnContents = new boolean[]{true, true, true, true};
		columnExpands = new boolean[]{true, true, true, true};
		
		configure();
		
		enablePopupMenu();
	}
    
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ExportToCSVAction(this));
	}

	public Object[] getElements(Object inputObject)
	{
		return cluster.getHostNames().toArray();
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (element instanceof TEMHostName)
		{
			if (columnIndex == NAME_COLUMN)
			{
				try
				{
					return TestSuiteImages.getImage(((TEMTestCaseElement)element).getDistribution().getHosts().getHost((TEMHostName)element));
				}
				catch (TEMInvalidTestException e){}
			}
		}
		TestEditorPlugin.DBG.warning("Column Image element is not of type HostName, no image returned");		
		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (element instanceof TEMHostName)
		{
			try
			{
				TEMHost host = ((TEMTestCaseElement)element).getDistribution().getHosts().getHost((TEMHostName)element);
				
				switch (columnIndex)
				{
					case NAME_COLUMN:
						return ((TEMHostName)element).getName();
					case PROTOCOL_COLUMN:
						return TEMHost.protocolDescriptions[host.getProtocol()];
					case PORT_COLUMN:
						return "" + host.getPort();
					case DEFAULT_PORT_COLUMN:
						return host.getPort() == TEMHost.DEFAULT_PORT ? TestEditorPlugin.getString("GENERIC_TABLE_RETURN_TRUE") : TestEditorPlugin.getString("GENERIC_TABLE_RETURN_FALSE");
				}
			}
			catch (TEMInvalidTestException e)
			{
				return TestEditorPlugin.getString("CLUSTER_HOSTS_TABLE_RETURN_ERROR");
			}
		}
		TestEditorPlugin.DBG.warning("Element is not a HostName");
		return TestEditorPlugin.getString("CLUSTER_HOSTS_TABLE_RETURN_NOT_HOSTNAME");
	}
	
	public Object getValue(Object element, String property)
	{
		if (element instanceof TEMHostName)
		{
			try
			{
				TEMHost host = ((TEMTestCaseElement)element).getDistribution().getHosts().getHost((TEMHostName)element);

				switch (getColumn(property))
				{
					case DEFAULT_PORT_COLUMN:
						return new Boolean((host).getPort() == TEMHost.DEFAULT_PORT);
				}
			}
			catch (TEMInvalidTestException e){}
		}
		return super.getValue(element, property);		
	}

	public void valueChanged(Object element, int column, Integer newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMHostName)
			{
				try
				{
					TEMHost host = ((TEMTestCaseElement)element).getDistribution().getHosts().getHost((TEMHostName)element);

					switch (column)
					{
						case NAME_COLUMN:
							String newHostName = cluster.getAlternativeHostNames((TEMHostName)element)[newValue.intValue()];
							if (!newHostName.equals(host.getNamePortString()))
							{
								cluster.renameHost(host.getNamePortString(), newHostName);
								editor.markDirty();
								editor.refreshTree(cluster);							
							}							
							break;
						case PROTOCOL_COLUMN:
							int newProtocol = newValue.intValue();
							if (newProtocol != host.getProtocol())
							{
								host.setProtocol(newProtocol);
								editor.markDirty();
							}
							break;
						case PORT_COLUMN:
							int newPort = newValue.intValue();
							if (!((TEMHosts)host.getParent()).isHostNameUsed(host.getName(), newPort, host))
							{
								if (newPort != host.getPort())
								{
									host.setPort(newPort);
									
									editor.markDirty();
									editor.refreshTree(host);
									editor.refreshTree(cluster.getParent());
								}							
							}
							break;

							
							/*
							int newPort = newValue.intValue();
							if (newPort != host.getPort())
							{
								host.setPort(newPort);
								editor.markDirty();
							}							
							break;
							*/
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
			if (element instanceof TEMHostName)
			{
				try
				{	
					TEMHost host = ((TEMTestCaseElement)element).getDistribution().getHosts().getHost((TEMHostName)element);
					
					switch (column)
					{
						case DEFAULT_PORT_COLUMN:
							boolean newDefaultPort = newValue.booleanValue();
							if (newDefaultPort != (host.getPort() == TEMHost.DEFAULT_PORT))
							{
								if (newDefaultPort)
								{
									if (!((TEMHosts)host.getParent()).isHostNameUsed(host.getName(), TEMHost.DEFAULT_PORT, host))
									{
										host.setPort(TEMHost.DEFAULT_PORT);
										editor.markDirty();
										editor.refreshTree(host);	
										editor.refreshTree(cluster.getParent());
									}
								}
							}							
							break;

							/*
							boolean newDefaultPort = newValue.booleanValue();
							if (newDefaultPort != (host.getPort() == Host.DEFAULT_PORT))
							{
								if (newDefaultPort)
								{
									host.setPort(Host.DEFAULT_PORT);
								}
								editor.markDirty();
								editor.refreshTree(host);							
							}							
							break;
							*/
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

	/*
	public void valueChanged(Object element, int column, String newValue)
	{
		if (element != null)
		{
			if (element instanceof HostName)
			{
				try
				{	
					Host host = ((TestCaseElement)element).getDistribution().getHosts().getHost((HostName)element);
					
					switch (column)
					{
						case NAME_COLUMN:
							String newHostName = Host.getHostFromValue(newValue);
							int newPort = Host.getPortFromValue(newValue);
							
							if (!((Hosts)host.getParent()).isHostNameUsed(newHostName, newPort, host))
							{	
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
									editor.markDirty();
									editor.refreshTree(host);
									editor.refreshTree((HostName)element);
								}
							}							
							break;
					}
				}
				catch (InvalidTestSuiteException e)
				{
					TestEditorPlugin.DBG.error("Cannot Update TestCase"+e.getMessage());
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR_TEST_CASE"), e.getMessage());
				}
			}
		}
	}
	*/

	public String [] getComboChoices(Object element, int columnIndex)
	{
		switch (columnIndex)
		{
			case NAME_COLUMN:
				return cluster.getAlternativeHostNames((TEMHostName)element);
			case PROTOCOL_COLUMN:
				return TEMHost.protocolDescriptions;
		}
		
		return super.getComboChoices(element, columnIndex);
	}
}

