package com.scapatech.testeditor.scapa3.widgets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.Path;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.dnd.DND;
import org.eclipse.swt.dnd.DragSource;
import org.eclipse.swt.dnd.DragSourceEvent;
import org.eclipse.swt.dnd.DragSourceListener;
import org.eclipse.swt.dnd.DropTarget;
import org.eclipse.swt.dnd.DropTargetEvent;
import org.eclipse.swt.dnd.DropTargetListener;
import org.eclipse.swt.dnd.TextTransfer;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;
import org.eclipse.swt.widgets.TreeItem;
import org.eclipse.ui.dialogs.ContainerSelectionDialog;

import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testruntimemodel.TestHarness;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.model.Controller;
import com.scapatech.testeditor.scapa3.model.Controllers;
import com.scapatech.testeditor.scapa3.model.RunningTest;
import com.scapatech.testeditor.scapa3.views.controllers.Scapa3ControllersView;
import com.scapatech.testeditor.testharness.ApplicationTest;
import com.scapatech.testeditor.testharness.ControllerClient;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.ControllerPollee;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.utils.document.DocumentHelper;

public class RuntimeWidget extends PersistedSashForm implements ControllerPollee
{
	TreeViewer mainViewer;
	SelectionViewer selectionViewer;
	Controllers controllers;
	
	public static final String ID_SEPARATOR = ":::";
	
	String resultsDirectory;
	int connectBackPort = SCProtocol.SC_DEFAULT_RECONNECTION_PORT;
	
	List drop_listeners = Collections.synchronizedList(new ArrayList());
	
	public RuntimeWidget(Composite parent)
	{
		super(parent, SWT.HORIZONTAL, "RuntimeMainSash", new int[]{20,80});
		
		mainViewer = new TreeViewer(getSashForm());
		
		controllers = new Controllers();
		
		mainViewer.setContentProvider(controllers);
		mainViewer.setLabelProvider(controllers);
		
		mainViewer.setInput(new Object());
		
		mainViewer.expandAll();
		
		selectionViewer = new SelectionViewer(getSashForm());
		
		sashesAdded();
		
		setDisabledAutoResizeControl(mainViewer.getControl());
		
		DragSource dragSource = new DragSource(mainViewer.getControl(), DND.DROP_COPY);
		
		dragSource.setTransfer(new Transfer[]{TextTransfer.getInstance()});
		
		dragSource.addDragListener(new DragListener());
		
		//uiEnableControls();
		
		mainViewer.addSelectionChangedListener(new SelectionChangedListener());
		
		for (int i=0; i<controllers.size(); i++)
			((Controller)controllers.get(i)).startPolling(this, true);
		
	}
	
	class SelectionViewer extends Composite implements DropTargetListener
	{
		Text text;
		
		public SelectionViewer(Composite parent)
		{
			super(parent, SWT.NONE);
			
			setLayout(new FillLayout());
			
			text = new Text(this, SWT.BORDER | SWT.MULTI | SWT.WRAP);
			
			DropTarget target = new DropTarget(this, DND.DROP_COPY|DND.DROP_MOVE|DND.DROP_LINK);
			target.setTransfer(new Transfer[]{TextTransfer.getInstance()});
			target.addDropListener(this);
		}

		public void dragEnter(DropTargetEvent event)
		{
			event.detail = DND.DROP_COPY;
		}
		
		public void dragLeave(DropTargetEvent event) 
		{
			event.detail = DND.DROP_COPY;
		} 
		
		public void dragOperationChanged(DropTargetEvent event) 
		{
			event.detail = DND.DROP_COPY;
		} 
		
		public void dragOver(DropTargetEvent event) 
		{
			event.detail = DND.DROP_COPY;
		} 
		
		public void dropAccept(DropTargetEvent event)
		{
			event.detail = DND.DROP_COPY;
		}  
		
		public void drop(DropTargetEvent event) 
		{
			event.detail = DND.DROP_NONE;

			if (event.data != null)
				if (event.data instanceof String)
					if (drop((String)event.data))
						event.detail = DND.DROP_COPY;
		}
		
		boolean drop(String runtime)
		{
			text.setText(runtime);
			
			String methodDesc = getClass().getSimpleName() + ".dragDrop(" + runtime + ")";
			
			String requestIDDesc = "Connection-Request-ID:[" + runtime + "]";
			
			boolean dropAccepted = false;

			try 
			{
				String [] runtimeComponents = runtime.split(Scapa3ControllersView.ID_SEPARATOR);
				
				String errorMessage = null;
				
				if (runtimeComponents.length == 5)
				{
					String connectBackPort = 		runtimeComponents[0];
					String resultsDirectory =		runtimeComponents[1];
					String scapaController =		runtimeComponents[2];
					String scapaControllerPort =	runtimeComponents[3];
					String testID = 				runtimeComponents[4];
					
					if (resultsDirectory != null && resultsDirectory.trim().length() > 0)
					{
						if (testID != null && testID.trim().length() > 0)
						{
							if (scapaController != null && scapaController.trim().length() > 0)
							{
								ControllerClient cc = new ControllerClient(scapaController, Integer.parseInt(scapaControllerPort));
								
								cc.connect(testID, Integer.parseInt(connectBackPort), 10000);
								
								String projString = cc.getProject();
								
								ApplicationTest test = new ApplicationTest(new TestHarness(TestEditorPlugin.DBG));
								
								test.open(methodDesc, new DocumentHelper().fetchDocumentFromXMLContainer(projString, false));
								
								test.setCreateStppdb(true);
								test.setStppdbDir(TestEditorPlugin.getDefault().getStateLocation().toOSString());
								
								test.harness();
								
								test.reconnect(requestIDDesc, cc);
								
								dropAccepted = true;
							}
							else
								errorMessage = "Scapa Controller Host is not specified";
						}
						else
							errorMessage = "Running Test-ID is not specified.\n" + requestIDDesc;
					}
					else
						errorMessage = "Results Directory is not specified.\n" + requestIDDesc;
				}
				else
					errorMessage = "Invalid Connection-Request-ID" + requestIDDesc;
				
				if (errorMessage != null)
				{
					MessageDialog.openError(getShell(), TestEditorPlugin.getString("TEST_CONNECTION_FAILED"), requestIDDesc + "\n\n" + errorMessage);
				}
			}
			catch (Throwable t)
			{
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("TEST_CONNECTION_FAILED"), requestIDDesc + "\n\n" + t.getClass().getSimpleName() + "\n\n" + t.getMessage());
			}
			
			return dropAccepted;
		}
	}

	private RunningTest getSelectedRunningTest()
	{
		TreeItem[] selection = mainViewer.getTree().getSelection();
		int size = mainViewer.getTree().getSelectionCount();
		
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
	
	public void uiSelectResultsDirectory()
	{
		try
		{
			ContainerSelectionDialog dialog = new ContainerSelectionDialog(getShell(), null, false, TestEditorPlugin.getString("CONTROLLERS_VIEW_SELECT_PATH_DESCRIPTION"));
			dialog.setTitle("Testbench Runtime");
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
	
	public void setResultsDirectory(String container)
	{
		try
		{
			resultsDirectory = container;
		}
		catch (Exception e)
		{
			e.printStackTrace();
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
					if (false && !isResultsDirectorySet())
					{
						uiSelectResultsDirectory();
						
						if (ResourcesPlugin.getWorkspace().getRoot().getProjects().length == 0)
						{
							MessageDialog.openError(mainViewer.getControl().getShell(), "Testbench Runtime", "To re-connect to running tests, you must create a Project in the Eclipse workspace, and a StatCon file in the Project.");
							event.doit = false;
						}
						else
						{
							if (MessageDialog.openConfirm(mainViewer.getControl().getShell(), "Testbench Runtime", "To re-connect to running tests, you must choose a directory, in the local Eclipse workspace, where their results files will be stored.\n\nNote: you will also need an open StatCon file onto which to drag the running test\n\nPress OK to choose a directory."))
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
			//uiEnableControls();
		}
	}
	
	public boolean isDisposed(Controller controller)
	{
		return mainViewer.getControl().isDisposed();
	}
	
	public void refresh(Controller controller)
	{
		try
		{
			mainViewer.getControl().getDisplay().asyncExec(new ModelUpdater(controller));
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
				mainViewer.refresh(modelElement, true);
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
	}
}
