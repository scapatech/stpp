package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableItem;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public abstract class IdsCheckList extends TableAdapter implements SelectionListener
{
	public static String CHECKED_NODES = "CheckedNodes";
	
	protected RunWidget parentRunWidget;
	
	protected ArrayList<String> checkedNodes = new ArrayList<String>();
	
	protected boolean useDefaultCheckedNodes;
	
	String title;
	
	public IdsCheckList(Composite parent, RunWidget runWidget, String title)
	{
		super(parent, SWT.CHECK, false, null);
		
		this.parentRunWidget = runWidget;
		this.title = title;
		
		getTableViewer().getTable().setHeaderVisible(title != null);
		getTableViewer().getTable().setLinesVisible(false);
		
		getTableViewer().getTable().addSelectionListener(this);
	}
	
	public TreebleColumn[] getColumns()
	{
		TreebleColumn [] columns = new TreebleColumn[1];
		
		columns[0] = new TreebleColumn(title == null ? "Items" : title, TreebleColumn.EXPAND_NONE, true);
					
		return columns;
	}
	
	protected Integer [] getIds(int ids [])
	{
		Integer [] result = new Integer[ids.length];
		
		for (int i=0; i<result.length; i++)
			result[i] = new Integer(ids[i]);
		
		return result;
	}

	public void setRun(CtmRun run)
	{
		setUniqueSettingsId(run.getUniqueSettingsId());
		settings = null;
		getSettings().open();
	}
	
	public void updateUI()
	{
		getTableViewer().getTable().setBackground(parentRunWidget.getTestController() == null ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		configure();
	}
	
	public void applySettings()
	{
		super.applySettings();
		
		if (checkedNodes != null)
		{
			if (checkedNodes.size() == 0 && useDefaultCheckedNodes)
				initialiseDefaultCheckedNodes();
			
			TableItem [] items = getTableViewer().getTable().getItems();
			for (int i=0; i<items.length; i++)
				items[i].setChecked(checkedNodes.contains(items[i].getText()));
		}
	}

	public void widgetSelected(SelectionEvent e)
	{
		if (e.detail == SWT.CHECK)
		{
			if (((TableItem)e.item).getChecked())
				checkedNodes.add(((TableItem)e.item).getText());
			else
				checkedNodes.remove(((TableItem)e.item).getText());
			
			getSettings().save();
		}
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		try
		{
			IDialogSettings [] sections = dialogSettings.getSections();
			
			if (!(useDefaultCheckedNodes = sections.length == 0))
			{
				for (int i=0; i<sections.length; i++)
				{
					String [] checkedNodesStore = sections[i].getArray(CHECKED_NODES);
					if (checkedNodesStore != null)
						for (int j=0; j<checkedNodesStore.length; j++)
							if (!checkedNodes.contains(checkedNodesStore[j]))
								checkedNodes.add(checkedNodesStore[j]);
					
				}
			}
		}
		catch (Exception e){}
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		for (int i=0; i<sections.length; i++)
			sections[i].put(CHECKED_NODES, checkedNodes.toArray(new String[checkedNodes.size()]));
	}	
	
	public int [] getCheckedIds()
	{
		TableItem [] items = getTableViewer().getTable().getItems();
		ArrayList<TableItem> checked = new ArrayList<TableItem>();
		
		for (int i=0; i<items.length; i++)
			if (items[i].getChecked())
				checked.add(items[i]);
		
		int [] result = new int[checked.size()];
		
		for (int i=0; i<result.length; i++)
			result[i] = ((Integer)checked.get(i).getData()).intValue();
		
		return result;
	}
	
	protected void initialiseDefaultCheckedNodes(){}
}
