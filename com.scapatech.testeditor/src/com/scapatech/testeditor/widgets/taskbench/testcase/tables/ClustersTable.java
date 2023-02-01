package com.scapatech.testeditor.widgets.taskbench.testcase.tables;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMAllHostsCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.LegacyTableAdapter;

public class ClustersTable extends LegacyTableAdapter
{
	public static final int NAME_COLUMN = 0;
	
	ElementEditor editor;
	TEMClusters clusters;
	
    public ClustersTable(Composite parent, TEMClusters clusters, ElementEditor editor) throws TEMInvalidTestException
    {
        super(parent);
        
        TestEditorPlugin.DBG.info("ClustersTable constructor");
        
		this.clusters = clusters;
	
		this.editor = editor;

		int columnCount = 1;
		
		for (int i=0; i<clusters.getClusters().size(); i++)
		{
			TEMCluster cluster = (TEMCluster) clusters.getClusters().get(i);
			
			int hostCount = cluster.getHostNames().size();
			
			if (hostCount > columnCount - 1) columnCount = hostCount + 1;
		}
		
		String [] columnNames = new String[columnCount];
		int [] columnTypes = new int[columnCount];
		
		columnNames[0] = TestEditorPlugin.getString("CLUSTERS_TABLE_COLUMN_CLUSTER");
		columnTypes[0] = TEXT;
		
		for (int i=1; i<columnCount; i++)
		{
			columnNames[i] = TestEditorPlugin.getString("GENERIC_TABLE_COLUMN_HOST") + i;
			columnTypes[i] = CHOICE;
		}

		setColumnNames(columnNames);
		setColumnTypes(columnTypes);
		
		configure();
		
		enablePopupMenu();
	}
    
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ExportToCSVAction(this));
	}


	public Object[] getElements(Object inputObject)
	{
		return clusters.getChildren();
	}
		
	public Image getColumnImage(Object element, int columnIndex)
	{
		if (element instanceof TEMCluster)
		{
			TEMCluster cluster = (TEMCluster)element;
			switch (columnIndex)
			{
				case NAME_COLUMN:
					return TestSuiteImages.getImage(cluster);
				default:
					return ((columnIndex - 1) < cluster.getHostNames().size()) ? TestSuiteImages.getImage((((TEMHostName)cluster.getHostNames().get(columnIndex - 1)))) : (null);
			}
		}
		TestEditorPlugin.DBG.warning("Column Image element is not of type Cluster, no image returned");		
		return null;
	}
		
	public String getColumnText(Object element, int columnIndex)
	{
		if (element instanceof TEMCluster)
		{
			TEMCluster cluster = (TEMCluster)element;
			
			switch (columnIndex)
			{
				case NAME_COLUMN:
					return cluster.getName();
				default:
					return ((columnIndex - 1) < cluster.getHostNames().size()) ? (((TEMHostName)cluster.getHostNames().get(columnIndex - 1)).getName()) : ("");
			}
		}
		TestEditorPlugin.DBG.warning("Element is not a Cluster");
		return TestEditorPlugin.getString("CLUSTERS_TABLE_RETURN_NOT_CLUSTER");
	}
	
	protected int getColumnType(Object element, int column)
	{
		if (element instanceof TEMAllHostsCluster) return LABEL;
		
		if (column == 0)
		{
			return TEXT;
		}
		else
		{
			if (element instanceof TEMCluster)
			{
				return ((column - 1) < ((TEMCluster)element).getHostNames().size()) ? CHOICE : LABEL;
			}
		}
		
		return super.getColumnType(element, column);
		
	}
	
	public void valueChanged(Object element, int column, String newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMCluster)
			{
				TEMCluster cluster = (TEMCluster)element;
				
				try
				{	
					switch (column)
					{
						case NAME_COLUMN:
							if (!newValue.equals(cluster.getName()))
							{
								cluster.setName(newValue);
								editor.markDirty();
								editor.refreshTree(cluster);							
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

	public void valueChanged(Object element, int column, Integer newValue)
	{
		if (element != null)
		{
			if (element instanceof TEMCluster)
			{
				TEMCluster cluster = (TEMCluster)element;
				
				switch (column)
				{
					case NAME_COLUMN:
						break;
					default:
						String newName = getComboChoices(element, column)[newValue.intValue()];
						String oldName = ((TEMHostName)cluster.getHostNames().get(column - 1)).getName();
						if (!newName.equals(oldName))
						{
							cluster.renameHost(oldName, newName);
							editor.markDirty();
							editor.refreshTree(cluster);							
						}
				}
			}
		}
	}
	
	public String [] getComboChoices(Object element, int columnIndex)
	{
		if (element instanceof TEMCluster)
		{
			TEMCluster cluster = (TEMCluster)element;

			return cluster.getAlternativeHostNames((TEMHostName)cluster.getHostNames().get(columnIndex - 1));
		}
		return super.getComboChoices(element, columnIndex);
	}
}
