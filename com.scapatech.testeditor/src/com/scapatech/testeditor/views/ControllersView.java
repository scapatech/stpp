package com.scapatech.testeditor.views;

import java.util.ArrayList;

import org.eclipse.core.runtime.ListenerList;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.util.SafeRunnable;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.IActionBars;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.actions.ActionFactory;
import org.eclipse.ui.commands.ICommandService;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.ControllersWidget;
import com.scapatech.testeditor.widgets.controllers.ISelectionDisplayer;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmException;
import com.scapatech.testeditor.widgets.controllers.model.CtmPoller;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.utils.logger.LogStack;

public class ControllersView extends ControlView implements IEditorFrame, SelectionListener, ISelectionProvider
{
	protected static final ICommandService workbenchCommandService = (ICommandService)PlatformUI.getWorkbench().getActiveWorkbenchWindow().getService(ICommandService.class);
	
	public static final String VIEW_ID = "com.scapatech.testeditor.views.controllers";
	
	private static final String VIEW_KEY = "scapa_controllers";
	
	boolean newUI = false;
	
	ControllersWidget controllersWidget;	// New UI
											// or
	ControllersTree controllersTree;		// Old UI
	CtmControllers	controllersModel;

	FrameActionPlatform frame;
	
	private ListenerList<ISelectionChangedListener> selectionChangedListeners = new ListenerList<ISelectionChangedListener>();
	
	public ControllersView()
	{
		super();
		frame = new FrameActionPlatform();
	}
	
	public String getViewKey()
	{
		return VIEW_KEY;
	}

	public String getViewIconFileName()
	{
		return TestEditorImageManager.IMG_LASSIE;
	}
	
	public String getSmallViewIconFileName()
	{
		return TestEditorImageManager.IMG_LASSIE;
	}
	
	public void createWidget(Composite parent) 
	{
		IActionBars actionBars = getViewSite().getActionBars();
		actionBars.setGlobalActionHandler(ActionFactory.DELETE.getId(), new DeleteControllerAction());
		
		if (newUI)
			controllersWidget = new ControllersWidget(parent, this, this);
		else
		{
			controllersTree = new ControllersTree(parent, this, this);
			controllersModel = new CtmControllers(CtmControllers.CLASSIC_MODE, new short[]{CtmControllerSpecialFolder.PROJECTS}, true);
			
			controllersTree.setUIElement(controllersModel, getClass().getSimpleName());

			String zoomee = controllersModel.getZoomee();
			
			if (zoomee != null && !zoomee.equals(""))
			{
				CtmElement visibleRoot = controllersModel.getModelElementFromTreeAdapterPath(zoomee);
				
				if (visibleRoot != null)
				{
					controllersTree.setUIElement(controllersModel, visibleRoot, controllersTree.getUniqueSettingsId());
					
					controllersTree.getTreeViewer().getTree().getColumn(0).setImage(visibleRoot.getImage());
					controllersTree.getTreeViewer().getTree().getColumn(0).setText(visibleRoot.getTypeLabel() + " - " + visibleRoot.getTreeLabel());
					controllersTree.getTreeViewer().getTree().setHeaderVisible(true);
				}
				else
					controllersModel.setZoomee("");
			}
		
			controllersTree.getTreeViewer().getTree().addSelectionListener(this);
		}
	}
	
	public void upgradeWorkspaces()
	{
		if (controllersModel != null)
		{
			ArrayList<CtmController> controllers = controllersModel.getControllers();
			CtmController controller;
			
			ArrayList<String> uniqueWorkspaces = new ArrayList<String>();
			ArrayList<CtmController> legacyControllers = new ArrayList<CtmController>();
			StringBuffer legacyControllersDesc = new StringBuffer();
			
			for (int i=0; i<controllers.size(); i++)
			{
				controller = controllers.get(i);
				
				try
				{
					if (controller.getScapaJapiController().needsUpgrade())
						if (!uniqueWorkspaces.contains(controller.getWorkspace()))
						{
							uniqueWorkspaces.add(controller.getWorkspace());
							legacyControllers.add(controller);

							if (legacyControllers.size() > 1)
								legacyControllersDesc.append(",\n");
							legacyControllersDesc.append("'" + controller.getWorkspace() + "'");
						}
				}
				catch (ScapaJapiException e)
				{
					e.printStackTrace();
				}
			}
			
			int legacyCount = legacyControllers.size();
			
			if (legacyCount > 0)
			{
				boolean plural = legacyCount > 1;
				
				StringBuffer msg = new StringBuffer();
				
				msg.append("The following" + (plural?(" " + legacyCount + " "):"") + "Workspace" + (plural?"s are":" is") + " in an outdated (legacy) format and must be upgraded.\n\n");
				msg.append(legacyControllersDesc.toString());
				msg.append("\n\nUpgrading a legacy Workspace essentially means archiving its outdated projects, which are then referred to as 'Legacy Projects'. After upgrade the Workspace will contain no Projects, but the Legacy Projects can be imported using 'Import Legacy Project' in the File menu.");
				msg.append("\n\nNon-upgraded Workspaces and their Projects will continue to appear, but their full contents and functionality will not be available. They can be upgraded at any time using 'Upgrade Legacy Workspace' in the File menu.");
				msg.append("\n\nPress OK to upgrade the Workspace" + (plural?"s":""));
				
				if (MessageDialog.openConfirm(getControl().getShell(), "Legacy Workspace" + (plural?"s":"") + " Detected", msg.toString()))
				{
					for (int i=0; i<legacyControllers.size(); i++)
					{
						try
						{
							legacyControllers.get(i).getScapaJapiController().upgrade();
						}
						catch (ScapaJapiException e)
						{
							e.printStackTrace();
						}
					}
				}
			}
		}
	}
	
	public void startPolling()
	{
		if (newUI && controllersWidget != null)
			controllersWidget.startPolling();
		else if (controllersTree != null && controllersModel != null)
			controllersModel.startPolling(controllersTree);
	}

	public void setSelectionDisplayer(ISelectionDisplayer selectionDisplayer)
	{
		if (newUI && controllersWidget != null)
			controllersWidget.setSelectionDisplayer(selectionDisplayer);
		else if (controllersTree != null)
			controllersTree.setSelectionDisplayer(selectionDisplayer);
	}
	
	public void createActions(LogStack logStack)
	{
		if (newUI && controllersWidget != null)
			controllersWidget.createActions(logStack);
		else if (controllersTree != null)
			controllersTree.createActions(logStack);
	}
	
	public ControllersTree getControllersTree()
	{
		ControllersTree tree = null;
		
		if (newUI && controllersWidget != null && !controllersWidget.isDisposed())
			tree = controllersWidget.getControllersTree();
		else if (controllersTree != null && !controllersTree.isDisposed())
			tree = controllersTree;
		
		return tree;
	}
	
	public void markDirty()
	{
		if (newUI && controllersWidget != null)
			controllersWidget.markDirty();
		else if (controllersTree != null)
			try
			{
				controllersTree.refresh(controllersTree.getSelectedObject(), false);
			}
			catch (Throwable ignore){}

		updateFrame();
	}
	
	public void clearDirty()
	{
		if (newUI && controllersWidget != null)
			controllersWidget.clearDirty();
		else if (controllersTree != null)
			try
			{
				controllersTree.refresh(controllersTree.getSelectedObject(), false);
			}
			catch (Throwable ignore){}
		
		updateFrame();
	}

	public void selectionChanged(SelectionChangedEvent event)
	{
		ControllersTree controllersTree = getControllersTree();
		CtmControllers controllers = null;
		
		if (controllersTree != null && (controllers = controllersTree.getCtmControllers()) != null)
		{
			LogStack logStack = new LogStack(getPartName(), "SelectionChanged");
			long startTime = 0;
			
			try
			{
				CtmElement root = null;
				boolean useConch = false;
				boolean conchRequested = false;
				
				if (useConch && !event.getSelection().isEmpty())
				{
					controllers.requestConch(logStack.methodDesc());
					conchRequested = true;
				}
				
				if (event.getSelection().isEmpty())
				{
					root = controllersTree.getVisibleRoot();
					
					// We never show the root CtmControllers object (we don't even have a widget for it).
					//if (root == null)
					//	root = controllersTree.getCtmControllers();
				}
				
				if (controllers.getAutoRefresh())
				{
					// Pause auto-refresh
					controllers.setAutoRefresh(false);
					startTime = System.currentTimeMillis();
				}
				
				// Refresh the selection displayer, i.e. the console widget
				if (root != null)
					controllersTree.fireSelectionChange(logStack, new StructuredSelection(root));
				else
					controllersTree.fireSelectionChange(logStack);
				
				super.selectionChanged(event);
				
				if (conchRequested)
					controllers.relinquishConch(logStack.methodDesc(), true);
			}
			catch (CtmException e)
			{
				e.printStackTrace();
			}
			catch (InterruptedException ignore){}
			
			if (startTime > 0)
			{
				// Restart auto-refresh
				long period = (System.currentTimeMillis() - startTime) * 3;
				if (period < CtmPoller.MIN_PERIOD)
					period = CtmPoller.MIN_PERIOD;
				
				controllers.setAutoRefreshPeriod(period, true);
				controllers.setAutoRefresh(true);
			}
		}
	}
	
	public boolean isDirty()
	{
		return false;
	}
	
	private void setFrameTitle(String selectionType, String selectionDesc)
	{
		String titleText = Platform.getProduct().getName();
		
		if (selectionDesc != null && !selectionDesc.trim().equals(""))
			titleText = selectionDesc + " - " + titleText;
		
		if (selectionType != null && !selectionType.trim().equals(""))
			titleText = selectionType + " - " + titleText;
		
		IWorkbenchWindow win = PlatformUI.getWorkbench().getActiveWorkbenchWindow();
		
		win.getShell().setText(titleText);
	}
	
	public void updateFrame()
	{
		ControllersTree controllersTree = getControllersTree();
		if (controllersTree != null)
			setFrameTitle(controllersTree.getSelectionTypeLabel(), controllersTree.getSelectionDescription());
		
		getViewSite().getActionBars().updateActionBars();
	}
	
	public void updateFrame(String selectionType, String selectionDescription)
	{
		ControllersTree controllersTree = getControllersTree();
		if (controllersTree != null)
			setFrameTitle(selectionType, controllersTree.getSelectionDescription() + ((selectionDescription == null || selectionDescription.trim().equals("")) ? "" : ("\\\\" + selectionDescription)));
		
		getViewSite().getActionBars().updateActionBars();
	}
	
	public void updateCommand(String id)
	{
		if (workbenchCommandService != null)
			workbenchCommandService.refreshElements(id, null);
	}
	
	public void refreshActions(LogStack logStack)
	{
		super.refreshActions(logStack);
		updateFrame();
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

	public Control getControlForPopupMenu()
	{
		ControllersTree controllersTree = getControllersTree();
		return controllersTree != null ? controllersTree.getViewer().getControl() : null;
	}

	public Control getControl()
	{
		return controllersWidget != null ? controllersWidget : controllersTree;
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return this;
	}
	
	public void widgetDefaultSelected(SelectionEvent e) {}
	public void widgetSelected(SelectionEvent e)
	{
		doSelectionChange();
	}

	public void doSelectionChange()
	{
		fireSelectionChanged(new SelectionChangedEvent(this, getSelection()));
	}

	public void addSelectionChangedListener(ISelectionChangedListener listener)
	{
		selectionChangedListeners.add(listener);
	}

	public ISelection getSelection()
	{
		return getControllersTree().getViewer().getSelection();
	}

	public void removeSelectionChangedListener(ISelectionChangedListener listener)
	{
		selectionChangedListeners.remove(listener);
	}

	public void setSelection(ISelection selection)
	{
		getControllersTree().getViewer().setSelection(selection);
	}
	
    protected void fireSelectionChanged(final SelectionChangedEvent event)
    {
        Object[] listeners = selectionChangedListeners.getListeners();
        for (int i = 0; i < listeners.length; ++i)
        {
            final ISelectionChangedListener l = (ISelectionChangedListener) listeners[i];
            SafeRunnable.run(new SafeRunnable()
            {
                public void run()
                {
                    l.selectionChanged(event);
                }
            });
        }
    }
}
