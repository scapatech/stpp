package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbBehaviourMapping;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;

public class BehaviourTree extends UIElementTreeble
{
	protected static final int PLACEHOLDER_COLUMN = 0;
	protected static final int COMPONENT_COLUMN = 1;
	protected static final int COMPDESC_COLUMN = 2;

	IEditorFrame parentEditor;
	
	public BehaviourTree(Composite parent, IEditorFrame editor)
	{
		super(parent, DEFAULT_SWT_STYLE, true, true);
		
		parentEditor = editor;
		
		getTreeViewer().getTree().setHeaderVisible(false);
	}
	
	public TreebleColumn[] getColumns()
	{
		return new TreebleColumn []{
				new TreebleColumn(TestEditorPlugin.getString("PLACEHOLDER"), TreebleColumn.EXPAND_USER, true),
				new TreebleColumn(TestEditorPlugin.getString("TASK"), TreebleColumn.EXPAND_USER, true),
		    	new TreebleColumn(TestEditorPlugin.getString("DESCRIPTION"), TreebleColumn.EXPAND_AUTO, true)};
	}
	
	public Object[] getElements(Object inputObject) 
	{
		return element == null ? new Object[0] : new Object[]{element};
	}
	
	public String getColumnText(Object element, int column)
	{
		switch (column)
		{
			case PLACEHOLDER_COLUMN:
				return ((CtmResultsDbBehaviourMapping)element).getPlaceholderName();
				//return ((CtmElement)element).getTreeLabel();
			case COMPONENT_COLUMN:
				return ((CtmResultsDbBehaviourMapping)element).getBehaviourName();
			case COMPDESC_COLUMN:
				return ((CtmResultsDbBehaviourMapping)element).getBehaviourDescription();
			default:
				return super.getStringValue(element, column);
		}
	}
	
	public Image getColumnImage(Object element, int column)
	{
		switch (column)
		{
			case PLACEHOLDER_COLUMN:
				return ((CtmElement)element).getImage();
			default:
				return super.getColumnImage(element, column);
		}
	}
}
