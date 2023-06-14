package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.views.ControllersView;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.ui.widgets.PersistedTabFolder;
import com.scapatech.utils.logger.LogStack;

public class ControllersWidget extends Composite implements SelectionListener
{
	private static final int EDIT_TAB = 0;
	
	ControllersView view;
	
	PersistedTabFolder tabFolder;

	ControllersTree fullTree;
	CtmControllers	fullModel;
	
	ControllersTree editTree;
	CtmControllers	editModel;

	ControllersTree runTree;
	CtmControllers	runModel;

	ControllersTree analyseTree;
	CtmControllers	analyseModel;

	public ControllersWidget(Composite parent, IDirtiable dirtiable, ControllersView controlView)
	{
		super(parent, SWT.NONE);
		
		this.view = controlView;
		
		setLayout(new FillLayout());
		
		tabFolder = new PersistedTabFolder(this, SWT.TOP, null);
		
		CTabItem tabItem = null;

		/*
		tabItem = new CTabItem(tabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Old School");
		fullTree = new ControllersTree(tabFolder.getTabFolder(), dirtiable, controlView);
		fullModel = new CtmControllers(CtmControllers.CLASSIC_MODE, new short[]{CtmControllerSpecialFolder.PROJECTS, CtmControllerSpecialFolder.WORKSPACE_TEMPLATES}, true);
		fullTree.setUIElement(fullModel, getClass().getSimpleName());
		tabItem.setControl(fullTree);
		*/
		
		tabItem = new CTabItem(tabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Edit");
		editTree = new ControllersTree(tabFolder.getTabFolder(), dirtiable, controlView);
		editModel = new CtmControllers(CtmControllers.EDIT_MODE, new short[]{CtmControllerSpecialFolder.PROJECTS}, true);
		editTree.setUIElement(editModel, getClass().getSimpleName());
		tabItem.setControl(editTree);

		tabItem = new CTabItem(tabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Run");
		runTree = new ControllersTree(tabFolder.getTabFolder(), dirtiable, controlView);
		runModel = new CtmControllers(CtmControllers.RUN_MODE, new short[]{CtmControllerSpecialFolder.PROJECTS}, true);
		runTree.setUIElement(runModel, getClass().getSimpleName());
		tabItem.setControl(runTree);

		/*
		tabItem = new CTabItem(tabFolder.getTabFolder(), SWT.NONE);
		tabItem.setText("Analyse");
		analyseTree = new ControllersTree(tabFolder.getTabFolder(), dirtiable, controlView);
		analyseModel = new CtmControllers(CtmControllers.ANALYSE_MODE, new short[]{CtmControllerSpecialFolder.PROJECTS}, true);
		analyseTree.setUIElement(analyseModel, getClass().getSimpleName());
		tabItem.setControl(analyseTree);
		 */
		
		tabFolder.tabsAdded();
		
		tabFolder.getTabFolder().addSelectionListener(this);
		
		//fullTree.getTreeViewer().getTree().addSelectionListener(this);
		editTree.getTreeViewer().getTree().addSelectionListener(this);
		runTree.getTreeViewer().getTree().addSelectionListener(this);
		//analyseTree.getTreeViewer().getTree().addSelectionListener(this);
	}
	
	public void startPolling()
	{
		new Thread(new Staggerer()).start();
	}
	class Staggerer implements Runnable
	{
		public void run()
		{
			try
			{
				
				if (fullTree != null && fullModel != null)
				{
					fullModel.startPolling(fullTree);
					Thread.sleep(500);
				}
				
				if (editTree != null && editModel != null)
				{
					editModel.startPolling(editTree);
					Thread.sleep(500);
				}
				
				if (runTree != null && runModel != null)
				{
					runModel.startPolling(runTree);
					Thread.sleep(500);
				}
				
				if (analyseTree != null && analyseModel != null)
					analyseModel.startPolling(analyseTree);
			}
			catch (InterruptedException e){}
		}
	}

	public void setSelectionDisplayer(ISelectionDisplayer selectionDisplayer)
	{
		if (fullTree != null && fullModel != null)
			fullTree.setSelectionDisplayer(selectionDisplayer);
		if (editTree != null && editModel != null)
			editTree.setSelectionDisplayer(selectionDisplayer);
		if (runTree != null && runModel != null)
			runTree.setSelectionDisplayer(selectionDisplayer);
		if (analyseTree != null && analyseModel != null)
			analyseTree.setSelectionDisplayer(selectionDisplayer);
	}
	
	public void createActions(LogStack logStack)
	{
		if (fullTree != null && fullModel != null)
			fullTree.createActions(logStack);
		if (editTree != null && editModel != null)
			editTree.createActions(logStack);
		if (runTree != null && runModel != null)
			runTree.createActions(logStack);
		if (analyseTree != null && analyseModel != null)
			analyseTree.createActions(logStack);
	}
	
	public ControllersTree getControllersTree()
	{
		return tabFolder != null && !tabFolder.isDisposed() ? (ControllersTree)tabFolder.getTabFolder().getSelection().getControl() : null;
	}
	
	public void markDirty()
	{
		try
		{
			tabFolder.getTabFolder().getItem(EDIT_TAB).setText("*Edit");
			
			ControllersTree controllersTree = getControllersTree();
			if (controllersTree != null)
				controllersTree.refresh(controllersTree.getSelectedObject(), false);
		}
		catch (Throwable ignore){}
	}
	
	public void clearDirty()
	{
		try
		{
			tabFolder.getTabFolder().getItem(EDIT_TAB).setText("Edit");
			
			ControllersTree controllersTree = getControllersTree();
			if (controllersTree != null)
				controllersTree.refresh(controllersTree.getSelectedObject(), false);
		}
		catch (Throwable ignore){}
	}
	
	public boolean isDirty()
	{
		return false;
	}
	
	public void refresh()
	{
		ControllersTree controllersTree = getControllersTree();
		if (controllersTree != null)
			controllersTree.refresh();
	}
	
	public void refresh(Object element, boolean updateStructure)
	{
		ControllersTree controllersTree = getControllersTree();
		if (controllersTree != null)
			controllersTree.refresh(element, updateStructure);
	}

	public void widgetDefaultSelected(SelectionEvent e) {}
	public void widgetSelected(SelectionEvent e)
	{
		if (view != null)
			view.doSelectionChange();
	}
}
