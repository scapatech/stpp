package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.commands.common.NotDefinedException;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.commands.ICommandService;
import org.eclipse.ui.commands.IElementUpdater;
import org.eclipse.ui.handlers.HandlerUtil;
import org.eclipse.ui.menus.UIElement;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditProvider;
import com.scapatech.testeditor.models.saveable.ISave;
import com.scapatech.testeditor.models.saveable.ISaveProvider;
import com.scapatech.testeditor.views.ConsoleView;
import com.scapatech.testeditor.views.ControllersView;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmPoller;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshotRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.utils.logger.LogStack;

public abstract class ControllersTreeAction extends AbstractHandler implements IElementUpdater
{
	protected boolean refreshCommand = false;
	
	protected boolean postActionFullRefresh = false;
	protected CtmElement postActionRefreshee = null;
	
	protected ISelection postActionSelection = null;
	//or
	protected CtmElement postActionSelectionParent = null;
	protected String[] postActionSelectionId = null;
	protected boolean postActionSelectionExpanded = false;
	protected boolean postActionSelectionFullScan = false;
	
	public abstract void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception;
	
	public boolean enabled(ControllersTree controllersTree)
	{
		return getApplicableSelection(controllersTree).size() > 0;
	}
	
	public boolean applies(CtmElement element)
	{
		return true;
	}
	
	public boolean supportsMultiple()
	{
		return true;
	}
	
	public boolean requiresConch()
	{
		return false;
	}
	
	public boolean pauseAutoRefresh()
	{
		return false;
	}
	
	public Object execute(ExecutionEvent event) throws ExecutionException 
	{
		String commandName = getCommandName(event);
		String commandId = getCommandId(event);
		ExecutionException exc = null;

		LogStack logStack = new LogStack(this, "ExecuteCommand(" + commandName + ")", true);
		String methodDesc = logStack.methodDesc();
		
		TestEditorPlugin.debugger.log(methodDesc, "Started");

		ControllersView controllersView = getControllersView(event);

		if (controllersView != null)
		{
			ControllersTree controllersTree = controllersView.getControllersTree();
			
			if (controllersTree != null)
			{
				CtmControllers controllers = controllersTree.getCtmControllers();
				
				if (controllers != null)
				{
					boolean gotConch = false;
					boolean immediateConchRefresh = true;
					boolean autoRefresh = pauseAutoRefresh() && controllers.getAutoRefresh();
					
					if (autoRefresh)
						controllers.setAutoRefresh(false);
					
					try
					{
						if (requiresConch())
						{
							controllers.requestConch(logStack.methodDesc());
							gotConch = true;
						}
						
						refreshCommand = false;
						
						postActionFullRefresh = false;
						postActionRefreshee = null;
						
						postActionSelection = null;
						postActionSelectionParent = null;
						postActionSelectionId = null;
						postActionSelectionExpanded = false;
						postActionSelectionFullScan = false;
			
						try
						{
							run(logStack, commandName, controllersTree);
						}
						catch (Exception e)
						{
							Debugger.showErrorDialog(controllersTree.getShell(), commandName + " Failed", null, e);
							
							if (e instanceof ExecutionException)
								exc = (ExecutionException)e;
							else
								exc = new ExecutionException(commandName + " Failed", e);
						}
						
						if (refreshCommand)
							controllersView.updateCommand(commandId);
						
						if (postActionFullRefresh || postActionRefreshee != null || postActionSelection != null || (postActionSelectionParent != null && postActionSelectionId != null))
						{
							if (postActionFullRefresh)
							{
								controllersTree.getViewer().refresh();
								controllersTree.applySettings(false);
							}
							else if (postActionRefreshee != null)
							{
								try
								{
									CtmRunningTestsTreeNode runningTests = postActionRefreshee.getCtmController().getCtmTestControllers().createTreeModel(postActionRefreshee);
									
									postActionRefreshee.scan(postActionRefreshee.getScapaJapiController(), new ArrayList<CtmElement>(), true, controllersTree, runningTests, null);
									controllersTree.getViewer().refresh(postActionRefreshee, true);
									controllersTree.applyExpansion(postActionRefreshee);
								}
								catch (ScapaJapiException e)
								{
									TestEditorPlugin.debugger.warning(methodDesc, "Failed to refresh " + postActionRefreshee.getClass().getSimpleName() + " model upon command completion.", e);
								}
							}
							
							if (postActionSelection != null)
							{
								controllersTree.getTreeViewer().setSelection(postActionSelection, true);
								controllersView.doSelectionChange();
							}
							else if (postActionSelectionParent != null && postActionSelectionId != null)
							{
								try
								{
									controllersTree.setSelected(logStack, postActionSelectionParent, postActionSelectionId, postActionSelectionExpanded, postActionSelectionFullScan);
									//controllersView.doSelectionChange();
								}
								catch (ScapaJapiException e)
								{
									TestEditorPlugin.debugger.warning(methodDesc, "Failed to set selection on " + controllersTree.getClass().getSimpleName() + " widget upon command completion.", e);
								}
							}
			
							immediateConchRefresh = false;
						}
					}
					catch (InterruptedException ignore){}
					catch (Throwable t)
					{
						exc = new ExecutionException("Unexpected User-Action Problem", t);
					}
					
					postActionRefreshee = null;
					postActionSelection = null;
					postActionSelectionParent = null;
					
					if (gotConch)
						controllers.relinquishConch(logStack.methodDesc(), immediateConchRefresh);
					
					if (autoRefresh)
					{
						controllers.setAutoRefreshPeriod(CtmPoller.MIN_PERIOD, true);
						controllers.setAutoRefresh(true);
					}
				}
				else
					exc = new ExecutionException(CtmControllers.class.getSimpleName() + " not found");
			}
			else
				exc = new ExecutionException(ControllersTree.class.getSimpleName() + " not found");
		}
		else
			exc = new ExecutionException(ControllersView.class.getSimpleName() + " not found");
		
		logStack.finishMethod(TestEditorPlugin.debugger);
		
		if (exc != null)
			throw exc;
		
		return null;
	}

	@SuppressWarnings("rawtypes")
	public void updateElement(UIElement element, Map map)
	{
		setBaseEnabled(isEnabled());
	}
	
	public boolean isEnabled()
	{
		ControllersView cv = getControllersView();
		if (cv != null)
		{
			ControllersTree ct = cv.getControllersTree();
			
			if (ct != null)
				return enabled(ct);
		}
		return false;
	}
	
	protected ArrayList<CtmElement> getApplicableSelection(ControllersTree controllersTree)
	{
		ArrayList<CtmElement> applicableSelection = new ArrayList<CtmElement>();
		IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();
		
		if (selection != null && !selection.isEmpty())
		{
			if (!(selection.size() > 1 && !supportsMultiple()))
			{
				Iterator<?> iterator = selection.iterator();
				boolean applicable = true;
			
				while (iterator.hasNext() && applicable)
				{
					CtmElement element = (CtmElement)iterator.next();
					
					if ((applicable = applies(element)))
						applicableSelection.add(element);
					else
						applicableSelection.clear();
				}
			}
		}
		else
		{
			CtmElement visibleRoot = controllersTree.getVisibleRoot();
			if (visibleRoot != null && applies((CtmElement)visibleRoot))
				applicableSelection.add(visibleRoot);
		}
		
		return applicableSelection;
	}

	protected CtmElement getSingleSelected(ControllersTree controllersTree)
	{
		ArrayList<CtmElement> applicable = getApplicableSelection(controllersTree);
		if (applicable.size() > 0)
			return getApplicableSelection(controllersTree).get(0);
		else
			return null;
	}
	
	protected CtmProject getParentProjectFromSelection(ControllersTree controllersTree)
	{
		CtmElement selected = null;
		
		IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();
		
		if (selection != null && !selection.isEmpty())
		{
			if (selection.size() == 1)
				selected = (CtmElement)selection.getFirstElement();
		}
		else
		{
			try
			{
				selected = controllersTree.getVisibleRoot();
			}
			catch(Exception ignore){}
		}

		if (selected != null)
		{
			if (selected instanceof CtmProject)
				return (CtmProject)selected;
			//else if (selected instanceof CtmProjectFolder)
			//	return ((CtmProjectFolder)selected).getCtmProject();
			else if (selected instanceof CtmProjectUserFolder)
				return ((CtmProjectUserFolder)selected).getCtmProject();
			else if (selected instanceof CtmTest)
				return ((CtmTest)selected).getCtmProject();
			else if (selected instanceof CtmComponent)
				return ((CtmComponent)selected).getCtmProject();
			else if (selected instanceof CtmResultsDb)
				return ((CtmResultsDb)selected).getCtmProject();
			else if (selected instanceof CtmResultsDbSnapshot)
				return ((CtmResultsDbSnapshot)selected).getCtmProject();
			else if (selected instanceof CtmResultsDbSnapshotRun)
				return ((CtmResultsDbSnapshotRun)selected).getCtmProject();

			//else if (selected instanceof CtmRun)
			//	return ((CtmRun)selected).getCtmProject();
		}

		return null;
	}
	
	protected CtmController getParentControllerFromSelection(ControllersTree controllersTree)
	{
		CtmProject proj = getParentProjectFromSelection(controllersTree);
		CtmController controller = null;
		
		if (proj != null)
			controller = proj.getCtmController();
		else
		{
			CtmElement selected = null;
			
			IStructuredSelection selection = (IStructuredSelection)controllersTree.getViewer().getSelection();
			
			if (selection != null && !selection.isEmpty())
			{
				if (selection.size() == 1)
					selected = (CtmElement)selection.getFirstElement();
			}
			else
			{
				try
				{
					selected = controllersTree.getVisibleRoot();
				}
				catch(Exception ignore){}
			}

			if (selected != null)
			{
				if (selected instanceof CtmController)
					controller = (CtmController)selected;
				else if (selected instanceof CtmControllerSpecialFolder)
					controller = ((CtmControllerSpecialFolder)selected).getCtmController();
			}
			else
			{
				CtmControllers ctmControllers = controllersTree.getCtmControllers();
				
				if (ctmControllers.getControllersCount() == 1)
					controller = ctmControllers.getControllers().get(0);
			}
		}
		
		return controller;
	}
	
	protected String getCommandName(ExecutionEvent event)
	{
		try
		{
			return event.getCommand().getName();
		}
		catch (NotDefinedException e)
		{
			return event.getCommand().getId();
		}
	}
	
	protected String getCommandId(ExecutionEvent event)
	{
		return event.getCommand().getId();
	}

	public static CtmControllers getCtmControllers()
	{
		ControllersView cv = getControllersView();
		return cv == null ? null : cv.getControllersTree().getCtmControllers();
	}

	public static ControllersTree getControllersTree()
	{
		ControllersView cv = getControllersView();
		return cv == null ? null : cv.getControllersTree();
	}

	public static ControllersView getControllersView()
	{
		IViewPart view = getView(ControllersView.VIEW_ID);
		
		return view instanceof ControllersView ? (ControllersView)view : null;
	}
	
	public static ControllersView getControllersView(ExecutionEvent event)
	{
		return (ControllersView)getView(event, ControllersView.VIEW_ID);
	}
	
	public static ConsoleView getConsoleView()
	{
		return (ConsoleView)getView(ConsoleView.VIEW_ID);
	}

	public static IViewPart getView(String viewId)
	{
		try
		{
			IWorkbenchPage page = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
			
			IViewPart view = page.findView(viewId);
			
			if (view == null)
			{
				//page.resetPerspective();
				
				view = page.findView(viewId);
			}
			
			if (view == null)
			{
				view = page.showView(viewId);
			}
			
			return view;
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public static IViewPart getView(ExecutionEvent event, String viewId)
	{
		try
		{
			return HandlerUtil.getActiveWorkbenchWindow(event).getActivePage().findView(viewId);
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public static IEdit getEditor()
	{
		try
		{
			return getEditor(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage());
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public static IEdit getEditor(ExecutionEvent event)
	{
		try
		{
			return getEditor(HandlerUtil.getActiveWorkbenchWindow(event).getActivePage());
		}
		catch (Throwable t)
		{
			return null;
		}
	}

	public static IEdit getEditor(IWorkbenchPage activePage)
	{
		try
		{
			return ((IEditProvider)activePage.getActivePart()).getIEditor();
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public static ISave getSaver()
	{
		try
		{
			return getSaver(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage());
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public static ISave getSaver(ExecutionEvent event)
	{
		try
		{
			return getSaver(HandlerUtil.getActiveWorkbenchWindow(event).getActivePage());
		}
		catch (Throwable t)
		{
			return null;
		}
	}

	public static ISave getSaver(IWorkbenchPage activePage)
	{
		try
		{
			return ((ISaveProvider)activePage.getActivePart()).getISaver();
		}
		catch (Throwable t)
		{
			return null;
		}
	}
	
	public void reportException(Control control, String msg, Exception e)
	{
		Display.getDefault().syncExec(new ExceptionReporter(control, msg, e));
	}
	
	class ExceptionReporter implements Runnable
	{
		Control control;
		String msg;
		Exception e;
		
		public ExceptionReporter(Control control, String msg, Exception e)
		{
			this.control = control;
			this.msg = msg;
			this.e = e;
		}
		
		public void run()
		{
			Debugger.showErrorDialog(control.getShell(), msg, null, e); //MessageDialog.openError(control.getShell(), msg, e.getClass().getName() + "\n\n" + e.getMessage());
		}
	}
}
