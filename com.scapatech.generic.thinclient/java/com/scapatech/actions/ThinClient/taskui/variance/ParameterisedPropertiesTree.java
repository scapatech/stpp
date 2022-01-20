package com.scapatech.actions.ThinClient.taskui.variance;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.properties.IUIProperty;

public class ParameterisedPropertiesTree extends TreeAdapter
{
	ThinClientTask task;
	
	public ParameterisedPropertiesTree(Composite parent, ThinClientTask task, String uniqueSettingsId) 
	{
		//super(parent, false, uniqueSettingsId);
		super(parent, DEFAULT_SWT_STYLE, false, uniqueSettingsId, true, true);

		this.task = task;
		
		getTreeViewer().getTree().setHeaderVisible(false); 
		getTreeViewer().getTree().setLinesVisible(false);
		getTreeViewer().getTree().setBackground(task.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		getSettings().open();
		configure();
	}

	public TreebleColumn[] getColumns() 
	{
		return new TreebleColumn[]{new TreebleColumn("Parameterised Properties", TreebleColumn.EXPAND_AUTO, true)};
	}

	public Object[] getElements(Object inputObject) 
	{
		Object [] result = new Object[0];

		if (task != null)
		{
			Object [] params = task.getUngroupedProperties().toArray();
			Object [] groups = task.getGroups().toArray();
			
			result = new Object[params.length + groups.length];
			
			int index = 0;

			for (int i=0; i<params.length; i++)
				result[index++] = params[i];

			for (int i=0; i<groups.length; i++)
				result[index++] = groups[i];
		}

		return result;
	}
	
	public String getStringValue(Object element, int column)
	{
		if (element instanceof TEMDeclareSection)
			return TestSuiteLabels.getLabel((TEMDeclareSection)element, false);
		else if (element instanceof TEMGroup)
			return ((TEMGroup)element).getName();
		else if (element instanceof IUIProperty)
			return ((IUIProperty)element).getName();
		else
			return super.getStringValue(element, column);
	}
	
	public Image getColumnImage(Object element, int column)
	{
		if (element instanceof TEMDeclareSection)
			return TestSuiteImages.getImage((TEMDeclareSection)element);
		else if (element instanceof TEMGroup)
			return TestSuiteImages.getImage((TEMGroup)element);
		else if (element instanceof ITaskProperty)
			return ((ITaskProperty)element).getTaskProperty().getImage();
		else
			return super.getColumnImage(element, column);
	}

	public Object[] getChildren(Object element)
	{
		Object [] result = new Object[0];
		
		if (element instanceof TEMDeclareSection)
		{
			Object [] groups = task.getGroups().toArray();
			Object [] params = task.getUngroupedProperties().toArray();
			
			result = new Object[groups.length + params.length];
			
			int index = 0;
			for (int i=0; i<groups.length; i++)
				result[index++] = groups[i];
			
			for (int i=0; i<params.length; i++)
				result[index++] = params[i];

		}
		else if (element instanceof TEMGroup)
			result = task.getParameterisedProperties((TEMGroup)element).toArray();

		return result;
	}

	public Object getParent(Object element) 
	{
		Object result = null;
		
		if (element instanceof TEMGroup)
		{
			try
			{
				result = ((TEMGroup)element).getDeclare();
			}
			catch (Exception e){e.printStackTrace();}
		}
		else if (element instanceof ITaskProperty)
			if (((ITaskProperty)element).getTaskProperty().getParameter() != null)
				result = ((ITaskProperty)element).getTaskProperty().getParameter().getGroup();
		
		return result;
	}

	public boolean hasChildren(Object element) 
	{
		return element instanceof TEMDeclareSection || element instanceof TEMGroup;
	}
}
