/*
 * Created on 07-Oct-2011
 */
package com.scapatech.testeditor.scapa3.views.controllers;

import java.util.ArrayList;
import java.util.Iterator;

import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.swt.dnd.DND;
import org.eclipse.swt.dnd.DragSource;
import org.eclipse.swt.dnd.DragSourceEvent;
import org.eclipse.swt.dnd.DragSourceListener;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.TreeItem;
import org.eclipse.ui.IActionBars;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.dialogs.ContainerSelectionDialog;
import org.eclipse.ui.part.ViewPart;

import com.scapatech.controller.SCProtocol;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.model.Controller;
import com.scapatech.testeditor.scapa3.model.ControllerElement;
import com.scapatech.testeditor.scapa3.model.Controllers;
import com.scapatech.testeditor.scapa3.model.Result;
import com.scapatech.testeditor.scapa3.model.RunningTest;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.ControllerPollee;

/**
 * An Eclipse View of all connected Scapa Controllers 
 * 
 * @author Neil Sanderson
 */
public class Scapa3ControllersView extends ViewPart implements ControllerPollee
{
	public static final String VIEW_ID = "com.scapatech.tpp.ui.views.ControllersView";
	
	public static final String CONTROLLERS_VIEW_TITLE = "Scapa Controllers";
	public static final String SELECT_RESULTS_DIRECTORY_ACTION_TEXT = "Select Local Results Directory";
	public static final String SELECT_RECONNECTION_PORT_ACTION_TEXT = "Select Local Connect-Back Port";
	public static final String ADD_SCAPA_CONTROLLER_ACTION_TEXT = "Add Scapa Controller";
	public static final String DELETE_ACTION_TEXT = "Delete";
	public static final String PROPERTIES_ACTION_TEXT = "Properties";
	public static final String CONTROLLERS_VIEW_RESULTS_DIRECTORY = "CONTROLLERS_VIEW_RESULTS_DIRECTORY";
	public static final String CONTROLLERS_VIEW_RECONNECTION_PORT = "CONTROLLERS_VIEW_RECONNECTION_PORT";
	public static final String ID_SEPARATOR = ":::";
	
	TreeViewer viewer;
	SelectResultsDirectoryAction selectResultsDirectoryAction;
	SelectConnectBackPortAction selectConnectBackPortAction;
	AddScapaControllerAction addScapaControllerAction;
	DeleteAction deleteAction;
	PropertiesAction propertiesAction;

	Controllers controllers;

	String resultsDirectory;
	int connectBackPort = SCProtocol.SC_DEFAULT_RECONNECTION_PORT;

	public void createPartControl(Composite composite)
	{
		try
		{
			resultsDirectory = TestEditorPlugin.getDefault().getPreferenceStore().getString(CONTROLLERS_VIEW_RESULTS_DIRECTORY);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		try
		{
			connectBackPort = TestEditorPlugin.getDefault().getPreferenceStore().getInt(CONTROLLERS_VIEW_RECONNECTION_PORT);
			
			if (connectBackPort == 0)
				connectBackPort = SCProtocol.SC_DEFAULT_RECONNECTION_PORT;
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		viewer = new TreeViewer(composite);
		
		controllers = new Controllers();
		
		viewer.setContentProvider(controllers);
		viewer.setLabelProvider(controllers);
		
		viewer.setInput(new Object());
		
		viewer.expandAll();
		
		selectResultsDirectoryAction = new SelectResultsDirectoryAction();
		selectConnectBackPortAction = new SelectConnectBackPortAction();
		addScapaControllerAction = new AddScapaControllerAction();
		deleteAction = new DeleteAction();
		propertiesAction = new PropertiesAction();
		
		IActionBars actionBars = getViewSite().getActionBars();
		
		IToolBarManager toolBar = actionBars.getToolBarManager();
		toolBar.add(addScapaControllerAction);
		toolBar.add(deleteAction);
		toolBar.add(propertiesAction);
		
		IMenuManager dropDownMenu = actionBars.getMenuManager();
		dropDownMenu.add(selectResultsDirectoryAction);
		dropDownMenu.add(selectConnectBackPortAction);
		
		DragSource dragSource = new DragSource(viewer.getControl(), DND.DROP_COPY);
		
		dragSource.setTransfer(new Transfer[]{TextTransfer.getInstance()});
		
		dragSource.addDragListener(new DragListener());
		
		//new Thread(new Poller()).start();
		
		uiEnableControls();
		
		viewer.addSelectionChangedListener(new SelectionChangedListener());
		
		for (int i=0; i<controllers.size(); i++)
			((Controller)controllers.get(i)).startPolling(this, true);
	}
	
	private String getResultsDirectory()
	{
		return resultsDirectory;
	}
	
	private int getConnectBackPort()
	{
		return connectBackPort;
	}
	
	private boolean isResultsDirectorySet()
	{
		return getResultsDirectory() != null && getResultsDirectory().trim().length() > 0;
	}

	public void setResultsDirectory(String container)
	{
		try
		{
			TestEditorPlugin.getDefault().getPreferenceStore().setValue(CONTROLLERS_VIEW_RESULTS_DIRECTORY, container.toString());
			
			resultsDirectory = container;
			
			selectResultsDirectoryAction.updateText();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	public void setConnectBackPort(int port)
	{
		try
		{
			TestEditorPlugin.getDefault().getPreferenceStore().setValue(CONTROLLERS_VIEW_RECONNECTION_PORT, port);
			
			connectBackPort = port;
			
			selectConnectBackPortAction.updateText();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}

	public void uiSelectResultsDirectory()
	{
		try
		{
			ContainerSelectionDialog dialog = new ContainerSelectionDialog(viewer.getControl().getShell(), null, false, TestEditorPlugin.getString("CONTROLLERS_VIEW_SELECT_PATH_DESCRIPTION"));
			dialog.setTitle(CONTROLLERS_VIEW_TITLE);
			dialog.setInitialSelections(new Object[]{resultsDirectory});
			dialog.open();
			
			Object[] result = dialog.getResult();
			if (result != null && result.length > 0)
				setResultsDirectory(((Path)result[0]).toString());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public void uiSelectConnectBackPort()
	{
		try
		{
			InputDialog dialog = new InputDialog(viewer.getControl().getShell(), CONTROLLERS_VIEW_TITLE, TestEditorPlugin.getString("CONTROLLERS_VIEW_SELECT_PATH_CONNECT_BACK_PORT"), "" + connectBackPort, new IntegerValidator());
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
				setConnectBackPort(Integer.parseInt(dialog.getValue()));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public static String uiSpecifyController(Shell shell, String title)
	{
		InputDialog dialog = new InputDialog(shell, title, TestEditorPlugin.getString("CONTROLLERS_VIEW_SPECIFY_CONTROLLER"), "", new ScapaControllerIDValidator());
		dialog.open();
		
		return dialog.getReturnCode() == InputDialog.OK ? dialog.getValue() : null;
	}
	
	/*--------------------------------------------------
	 * ControllerPollee implementation
	 *--------------------------------------------------*/
	
	public boolean isDisposed(Controller controller)
	{
		return viewer.getControl().isDisposed();
	}
	
	public void refresh(Controller controller)
	{
		try
		{
			viewer.getControl().getDisplay().asyncExec(new ModelUpdater(controller));
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
	}
	
	class ModelUpdater implements Runnable
	{
		Object modelElement;
		
		public ModelUpdater(Object modelElement)
		{
			this.modelElement = modelElement;
		}
		
		public void run()
		{
			try
			{
				viewer.refresh(modelElement, true);
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
	}
	
	public void uiAddScapaController()
	{
		try
		{
			String newControllerID = uiSpecifyController(viewer.getControl().getShell(), ADD_SCAPA_CONTROLLER_ACTION_TEXT);
			
			if (newControllerID != null)
			{
				Controller newController = new Controller(newControllerID);
				
				controllers.add(newController);
				
				newController.startPolling(this, true);
			}
			
			controllers.saveConfig();

			viewer.refresh(true);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public void uiDeleteSelection()
	{
		IStructuredSelection selection = (IStructuredSelection)viewer.getSelection();
		
		ArrayList errorMessages = new ArrayList();
		
		if (selection.isEmpty())
			errorMessages.add("Nothing selected");
		else
		{
			Iterator it = selection.iterator();
			
			ArrayList selectedControllers = new ArrayList();
			ArrayList selectedResults = new ArrayList();
			
			while (it.hasNext())
			{
				Object o = it.next();
				
				try
				{
					selectedControllers.add((Controller)o);
				}
				catch (Exception e){}
				
				try
				{
					Result r = (Result)o;
					
					if (!r.getController().getRunningTests().getLastRunningTests().contains(r.getID()))
						selectedResults.add(r);
					else
						errorMessages.add("Cannot delete " + Result.getClassName() + " \"" + r.getText() + "\" because its associated test is still running");
				}
				catch (Exception e){}
			}
			
			if (selectedControllers.size() > 0 || selectedResults.size() > 0)
			{
				int selectionCount = selectedControllers.size() + selectedResults.size();
				StringBuffer confirmMsg = new StringBuffer();
				
				if (errorMessages.size() > 0)
				{
					for (int i=0; i<errorMessages.size(); i++)
						confirmMsg.append(i>0?"\n":"Not all elements can be deleted.\n\n" + (String)errorMessages.get(i));
					
					errorMessages.clear();
					
					confirmMsg.append("\n\nDelete the remaining");
				}
				else
					confirmMsg.append("Delete the");
				
				confirmMsg.append(" " + selectionCount + " selected elements. Are you sure?\n\nNote:");
				
				if (selectedControllers.size() > 0)
					confirmMsg.append("\n\nDeleting a " + Controller.getClassName() + " node merely removes its reference from the view. It can be added again easily.");

				if (selectedResults.size() > 0)
					confirmMsg.append("\n\nDeleting a " + Result.getClassName() +  " node permanently deletes the test results database file from the Scapa Controller's workspace. It cannot be undone.");
				
				if (MessageDialog.openConfirm(viewer.getControl().getShell(), CONTROLLERS_VIEW_TITLE + " - Delete", confirmMsg.toString()))
				{
					for (int i=0; i<selectedResults.size(); i++)
					{
						Result r = (Result)selectedResults.get(i);
						
						try
						{
							r.getController().deleteResult(r);
						}
						catch (Exception e)
						{
							errorMessages.add("Failed to delete " + Result.getClassName() + " \"" + r.getText() + "\" - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
						}
					}
					
					for (int i=0; i<selectedControllers.size(); i++)
					{
						Controller c = (Controller)selectedControllers.get(i);

						c.stopPolling();

						controllers.remove(c);
					}
					
					controllers.saveConfig();

					viewer.refresh(true);
				}
			}
		}
		
		if (errorMessages.size() > 0)
		{
			StringBuffer errorMsg = new StringBuffer();
			
			for (int i=0; i<errorMessages.size(); i++)
				errorMsg.append(i>0?"\n":"" + (String)errorMessages.get(i));
			
			MessageDialog.openError(viewer.getControl().getShell(), CONTROLLERS_VIEW_TITLE + " - Delete", errorMsg.toString());
		}
	}
	
	public void uiShowProperties()
	{
		IStructuredSelection selection = (IStructuredSelection)viewer.getSelection();
		
		if (selection.isEmpty())
			MessageDialog.openInformation(viewer.getControl().getShell(), CONTROLLERS_VIEW_TITLE + " - Information", "Nothing Selected");
		else
		{
			Iterator it = selection.iterator();
			
			while (it.hasNext())
			{
				try
				{
					ControllerElement ce = (ControllerElement)it.next();
					
					MessageDialog.openInformation(viewer.getControl().getShell(), ControllerElement.getClassName(ce) + " - Information", ce.getInformation());
				}
				catch (Exception e){}
			}
		}
	}
	
	public void uiEnableControls()
	{
		boolean deletable = true;
		boolean hasProperties = true;
		
		IStructuredSelection selection = (IStructuredSelection)viewer.getSelection();
		
		if (selection.isEmpty())
		{
			deletable = false;
			hasProperties = false;
		}
		else
		{
			if (selection.size() > 1)
				hasProperties = false;
			
			Iterator it = selection.iterator();
			
			while (it.hasNext())
			{
				Object o = it.next();
				
				if (!(o instanceof Controller || o instanceof Result))
					deletable = false;
				
				if (!(o instanceof Controller || o instanceof Result || o instanceof RunningTest))
					hasProperties = false;
			}
		}
		
		deleteAction.setEnabled(deletable);
		propertiesAction.setEnabled(hasProperties);
	}
	
	class IntegerValidator implements IInputValidator
	{
		public String isValid(String str)
		{
			try
			{
				Integer.parseInt(str);
				
				return null;
			}
			catch (NumberFormatException e)
			{
				return "Port number must be numeric";
			}
		}
	}
	
	static class ScapaControllerIDValidator implements IInputValidator
	{
		public String isValid(String str)
		{
			if (str.trim().length() == 0)
				return "Specify host name";
			
			try
			{
				String [] components = str.split(":");
				
				if (components.length == 2)
				{
					String hostName = components[0];
					
					if (hostName == null || hostName.trim().length() == 0)
						return "Host name not specified";
					
					try
					{
						Integer.parseInt(components[1]);
					}
					catch (Exception e)
					{
						return "Port number must be numeric";
					}
				}
			}
			catch (Exception e)
			{
				return e.getMessage();
			}

			return null;
		}
	}

	private RunningTest getSelectedRunningTest()
	{
		TreeItem[] selection = viewer.getTree().getSelection();
		int size = viewer.getTree().getSelectionCount();
		
		if (size == 1)
		{
			try
			{
				return (RunningTest)selection[0].getData();
			}
			catch (Exception e){}
			
		}
		return null;
	}
	
	public void setFocus() 
	{
		viewer.getControl().setFocus();
	}
	
	class RefreshAction extends Action
	{
		public RefreshAction()
		{
			super("Refresh", TestEditorPlugin.img.getImageDescriptor(TestEditorImageManager.IMG_RELOAD));
		}
		
		public void run()
		{
			viewer.refresh();
		}
	}

	class SelectResultsDirectoryAction extends Action
	{
		public SelectResultsDirectoryAction()
		{
			super(SELECT_RESULTS_DIRECTORY_ACTION_TEXT);
			updateText();
		}
		
		public void run()
		{
			uiSelectResultsDirectory();
		}
		
		public void updateText()
		{
			setText(SELECT_RESULTS_DIRECTORY_ACTION_TEXT + (" (" + (isResultsDirectorySet() ? resultsDirectory : "none selected") + ")"));
		}
	}
	
	class SelectConnectBackPortAction extends Action
	{
		public SelectConnectBackPortAction()
		{
			super(SELECT_RECONNECTION_PORT_ACTION_TEXT);
			updateText();
		}
		
		public void run()
		{
			uiSelectConnectBackPort();
		}
		
		public void updateText()
		{
			setText(SELECT_RECONNECTION_PORT_ACTION_TEXT + " (" + connectBackPort + ")");
		}
	}
	
	class AddScapaControllerAction extends Action
	{
		public AddScapaControllerAction()
		{
			super(ADD_SCAPA_CONTROLLER_ACTION_TEXT, TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_HOST));
		}
		
		public void run()
		{
			uiAddScapaController();
		}
	}
	
	class DeleteAction extends Action
	{
		public DeleteAction()
		{
			super(DELETE_ACTION_TEXT, PlatformUI.getWorkbench().getSharedImages().getImageDescriptor(ISharedImages.IMG_TOOL_DELETE));
		}
		
		public void run()
		{
			uiDeleteSelection();
		}
	}

	class PropertiesAction extends Action
	{
		
		public PropertiesAction()
		{
			super(PROPERTIES_ACTION_TEXT, TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_INFO));
		}
		
		public void run()
		{
			uiShowProperties();
		}
	}

	class DragListener implements DragSourceListener
	{
		public void dragStart(DragSourceEvent event)
		{
			try
			{
				if (getSelectedRunningTest() == null)
					event.doit = false;
				else
				{
					if (!isResultsDirectorySet())
					{
						if (ResourcesPlugin.getWorkspace().getRoot().getProjects().length == 0)
						{
							MessageDialog.openError(viewer.getControl().getShell(), CONTROLLERS_VIEW_TITLE, "To re-connect to running tests, you must create a Project in the Eclipse workspace, and a StatCon file in the Project.");
							event.doit = false;
						}
						else
						{
							if (MessageDialog.openConfirm(viewer.getControl().getShell(), CONTROLLERS_VIEW_TITLE, "To re-connect to running tests, you must choose a directory, in the local Eclipse workspace, where their results files will be stored.\n\nNote: you will also need an open StatCon file onto which to drag the running test\n\nPress OK to choose a directory."))
							{
								uiSelectResultsDirectory();
								
								if (!isResultsDirectorySet())
									event.doit = false;
							}
						}
					}
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		
		public void dragSetData(DragSourceEvent event)
		{
			if (TextTransfer.getInstance().isSupportedType(event.dataType))
			{
				try
				{
					event.data = getID() + ID_SEPARATOR + getSelectedRunningTest().getID();
				}
				catch (Exception e){}
			}
		}
		
		public void dragFinished(DragSourceEvent event)
		{
			// do nothing
		}
	}
	
	public String getID()
	{
		return getConnectBackPort() + ID_SEPARATOR + getResultsDirectory();
	}
	
	class SelectionChangedListener implements ISelectionChangedListener
	{
		public void selectionChanged(SelectionChangedEvent e)
		{
			uiEnableControls();
		}
	}
}
