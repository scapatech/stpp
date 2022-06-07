package com.scapatech.testeditor.widgets.controllers.runwidget.filters.components;

import org.eclipse.swt.graphics.Image;

import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TableItem;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckList;

/**
 * No longer used (replaced by ComponentsCheckTree).
 * @author NeilS
 *
 */
public class ComponentsCheckList extends IdsCheckList
{
	public ComponentsCheckList(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Components");
	}
	
	public Object[] getElements(Object inputObject)
	{
		CtmRun run = parentRunWidget.getRun();
		return run!= null ? getIds(run.helper.getComponentIds()) : new Object[0];
	}
	
	public String getStringValue(Object element, int column)
	{
		return parentRunWidget.getRun().helper.getComponentName(((Integer)element).intValue());
	}
	
	public Image getColumnImage(Object element, int column)
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT);
	}
	
	public String getColumnToolTipText(int column)
	{
		return "Filter by Component - A test consists of one-or-more Test 'Components', each an independent pool of schedulable test-users (whose common runtime behaviour is specified in a particular configuration Component/Task).";
	}
	
	protected void initialiseDefaultCheckedNodes()
	{
		TableItem [] items = getTableViewer().getTable().getItems();
		for (int i=0; i<items.length; i++)
			checkedNodes.add(items[i].getText());
	}
}
