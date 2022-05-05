package com.scapatech.testeditor.widgets.taskbench.testcomponent.tables;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableItem;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration.InvokerConfig;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration.InvokerConfigParam;
import com.scapatech.ui.widgets.table.ExportToCSVAction;
import com.scapatech.ui.widgets.table.TableAdapter;

/**
 * @author stefan
 *
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
public class InvokerConfigurationTable extends TableAdapter {
	//private ArrayList invokerParameters;
	private InvokerConfig invokerConfiguration;
	//private ScapaBehaviourSection section;
	private List indices = new ArrayList();

	private static final int COLUMN_COUNT = 3;
	
	boolean editable = true;

	// pass in an InvokerConfiguration instead of ArrayList
	public InvokerConfigurationTable(Composite parent, InvokerConfig invokerConfig) { //, ScapaBehaviourSection behaviourSection)	{
		super(parent);
		TestEditorPlugin.DBG.info("Invoker Configuration Table constructor");		
		
		//this.invokerParameters = parameters;
		invokerConfiguration = invokerConfig;
		//this.section = behaviourSection;
		
		String[] names = new String[ COLUMN_COUNT ];
		int[] types = new int[ COLUMN_COUNT ];
		
		names[0] = "Index";
		names[1] = "Enable";
		names[2] = "Parameter";
		
		types[0] = LABEL;
		types[1] = BOOLEAN;
		types[2] = TEXT;
		 
		setColumnNames(names);			
		setColumnTypes(types);

		for (int i=0; i<names.length; i++)
		{
			columnExpands[i] = (i != 0);
			autoSizeOnContents[i] = true;
		}
		
		configure();
		
		enablePopupMenu();
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		manager.add(new ExportToCSVAction(this));
	}
	
	public void setEditable(boolean editable)
	{
		this.editable = editable;
	}
	public Object[] getElements(Object inputObject)
	{
		return invokerConfiguration.getParameterArray();
	}
	
	public String getColumnText(Object element, int columnIndex) {
		String result = "<>";
		
		InvokerConfigParam configItem = (InvokerConfigParam)element;
		
		switch(columnIndex) {
			case 0 : 
				result = ""+getRowIndex(element);
				break;
			case 1 :
				result = ""+configItem.getEnabled();
				break;
			case 2 :
				result = configItem.getValue();
				break;
			default :
				result = "?";
				break;
		}
		
		return result;
	}
	
	private int getRowIndex(Object element) {
		Object[] objs = getElements(null);
		
		if (element == null) {
			return -1;
		}
		
		for (int i = 0; i < objs.length; i++) {
			if (element.equals(objs[i])) {
				return i;
			}
		}
		TestEditorPlugin.DBG.warning("Unable to get row index for element");
		return -1;
	}

	public Object getValue(Object element, String property) {

		// Find the index of the column
		int columnIndex = getColumn(property);

		Object result = null;
		InvokerConfigParam configItem = (InvokerConfigParam)element;

		switch (columnIndex) {
			case 0 : 
				result = ""+getRowIndex(element);
				break;
			case 1 : 
				result = new Boolean(configItem.getEnabled());
				break;
			case 2 : 
				result = configItem.getValue();				
				break;
			default :
				result = "?";
		}
		return result;	
	}

	public boolean canModify(Object element, String property)
	{
		return editable && (getColumn(property) > 0) ? true : false;
	}

	public void modify(Object element, String property, Object value) {	

		// Find the index of the column 
		int columnIndex	= getColumn(property);
			
		TableItem item = (TableItem)element;
		InvokerConfigParam configItem = (InvokerConfigParam)item.getData();
		String valueString;

		switch (columnIndex) {
			case 0 : 
				break;
			case 1 : 
				//valueString = ((String)value).trim();
				configItem.setEnabled(((Boolean)value).booleanValue());
				break;
			case 2 : 
				valueString = ((String)value).trim();
				configItem.setValue(valueString);
				break;
			default :
				break;
			}
			
		viewer.update(item.getData(), null);
	}

	public void addItem(InvokerConfigParam item) {
		invokerConfiguration.addParameter(item);
		viewer.add(item);
	}
	
	public void removeSelectedItem()
	{
		if (!viewer.getSelection().isEmpty())
		{
			InvokerConfigParam item = (InvokerConfigParam)((IStructuredSelection)viewer.getSelection()).getFirstElement();
			removeItem(item);
			refreshItems();
		}
	}
	
	public void removeItem(InvokerConfigParam item) {
		invokerConfiguration.removeParameter(item);
		viewer.remove(item);			
	}
	
	public void refreshItems() {
		viewer.refresh();
	}
	
	public void setConfiguration(InvokerConfig config)
	{
		invokerConfiguration = config;
		configure();
	}
}
