/*
 * Created on 30-Jul-2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.scapatech.testeditor.widgets.taskbench;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import org.eclipse.core.runtime.Path;
import org.eclipse.emf.common.util.URI;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.ICoolBarManager;
import org.eclipse.jface.action.IMenuListener;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.dnd.DND;
import org.eclipse.swt.dnd.DragSource;
import org.eclipse.swt.dnd.DragSourceEvent;
import org.eclipse.swt.dnd.DragSourceListener;
import org.eclipse.swt.dnd.DropTarget;
import org.eclipse.swt.dnd.DropTargetEvent;
import org.eclipse.swt.dnd.DropTargetListener;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.graphics.Cursor;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.Tree;
import org.eclipse.swt.widgets.TreeItem;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMFinalisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMInitialisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.CopyAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.CutAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.PasteAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.RemoveAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.SearchAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteCreationActions;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteCustomActions;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteEditActions;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementCollectiveAction;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteInvoker2Actions;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteInvokerActions;
import com.scapatech.testeditor.widgets.taskbench.generic.dnd.TestSuiteElementTransfer;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.DescriptionEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.search.ScapaSearchDialog;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.TestComponentsTreeModel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.DocumentationAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ExportTaskAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ImportTaskAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.InvokerAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewTimerAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.CallEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DataEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ExecuteEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.GroupEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.PairedMarkerEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ParameterChildEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ParameterEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.StringEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.TestEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.UsecaseEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.WaitEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;
import com.scapatech.ui.views.control.IContributionProvider;
import com.scapatech.ui.widgets.PersistedSashForm;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.document.DocumentHelperException;

/**
 * @author Neil Sanderson
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class TaskBenchWidget extends Composite implements ScapaTreeSection, ISelectionChangedListener, IEdit, IContributionProvider, IEditorFrame
{
	IEditorFrame parentEditor;
	
	TestComponentEditorTreeModel model;
	TEMTestComponent testComponent;
	
	PersistedSashForm sash;
	ComponentTree tree;
	
	protected Composite composite;
	protected ElementEditor editor;
	protected MenuManager popupMenuManager;
	protected Cursor waitCursor;
	
	public ScapaSearchDialog dialog;
	
	protected HashMap additionalDragData;
	
	String uniqueSettingsId;
	
	transient RemoveAction 		removeAction = null;
	transient CutAction 		cutAction = null;
	transient CopyAction 		copyAction = null;
	transient PasteAction 		pasteAction = null;
	transient SearchAction 		searchAction = null;
	transient ImportTaskAction 	importAction = null;
	transient ExportTaskAction 	exportAction = null;
	
	ScapaJapiController cntrlr = null;
	
	public TaskBenchWidget(Composite parent)
	{
		this(parent, null);
	}
	
	public TaskBenchWidget(Composite parent, IEditorFrame parentEditor)
	{
		super(parent, SWT.NONE);
		
		this.parentEditor = parentEditor;
		
		setLayout(new FillLayout());
		
		sash = new PersistedSashForm(this, SWT.HORIZONTAL, null, new int[]{35,65}, false);
		
		tree = new ComponentTree(sash.getSashForm());
		getViewer().addSelectionChangedListener(this);
		
		composite = new Composite(sash.getSashForm(), SWT.NONE);
		composite.setLayout(new FillLayout());
		
		sash.sashesAdded();
				
		popupMenuManager = new MenuManager();
		IMenuListener listener = new IMenuListener()
		{
			public void menuAboutToShow(IMenuManager menuManager)
			{
				fillContextMenu(menuManager);
			}
		};
		popupMenuManager.addMenuListener(listener);
		popupMenuManager.setRemoveAllWhenShown(true);
		Menu menu = popupMenuManager.createContextMenu(getViewer().getTree());
		getViewer().getTree().setMenu(menu);
	}
	
	class ComponentTree extends TreeAdapter
	{
		public ComponentTree(Composite parent) 
		{
			super(parent, SWT.MULTI);
			
			getTreeViewer().getTree().setHeaderVisible(false); 
			getTreeViewer().getTree().setLinesVisible(false);
		}
		
		public void setUniqueSettingsId(String id)
		{
			super.setUniqueSettingsId(id);
			
			getSettings().open();
			
			configure();
		}
		
		public void putDialogSettings(IDialogSettings dialogSettings)
		{
			try
			{
				IDialogSettings [] sections = dialogSettings.getSections();
				
				if (sections.length == 0)
				{// Set default selected and expanded nodes for TestComponents
					initialiseSelectedNode("*");
					initialiseExpandedNode("*");
					initialiseExpandedNode("*_/_Procedures");
					initialiseExpandedNode("*_/_Procedures_/_Main Loop");
				}
				else
					super.putDialogSettings(dialogSettings);
			}
			catch (Exception e){}
		}

		
		public Object[] getChildren(Object parentElement)
		{
			return model == null ? new Object[0] : model.getChildren(parentElement);
		}

		public Object getParent(Object element) 
		{
			return model == null ? null : model.getParent(element);
		}

		public boolean hasChildren(Object element) 
		{
			return model == null ? false : model.hasChildren(element);
		}

		public TreebleColumn[] getColumns() 
		{
			return new TreebleColumn[]{new TreebleColumn("Component", TreebleColumn.EXPAND_NONE, false)};
		}

		public Object[] getElements(Object inputObject) 
		{
			return model == null ? new Object[0] : model.getElements(inputObject);
		}
		
		public String getStringValue(Object element, int columnIndex)
		{
			return model.getText(element);
		}
		
		public Image getColumnImage(Object element, int columnIndex)
		{
			return model.getImage(element);
		}
		
		protected int getMaxImageWidth(Object [] elements, int columnIndex)
		{
			return 16;
		}
		
		public void selectionChanged(SelectionChangedEvent event)
		{
			try
			{
				if (parentEditor != null)
				{
					TEMTestComponentElement e = (TEMTestComponentElement)getSelectedObject();
				
					if (e != null)
						parentEditor.updateFrame(TestSuiteLabels.getTypeLabel(e), model.getElementPath(e));
				}
			}
			catch (Throwable ignore){}
			
			super.selectionChanged(event);
		}
	}
	
	public IEditorFrame getEditorFrame()
	{
		return parentEditor;
	}
	
	public TreeViewer getViewer()
	{
		return tree.getTreeViewer();
	}
	
	public Composite getComposite()
	{
		return composite;
	}
	
	public void dispose()
	{
		if (waitCursor != null)
			waitCursor.dispose();
		
		Control [] controls = composite.getChildren();
		
		for (int i=0; i<controls.length; i++)
			if (controls[i] != null && !controls[i].isDisposed())
				controls[i].dispose();
		
		super.dispose();
	}
	
	public void setWaitCursor(boolean wait)
	{
		try
		{
			if (wait && waitCursor == null)
				waitCursor = new Cursor(getDisplay(), SWT.CURSOR_WAIT);
			
			setCursor(wait ? waitCursor : null);
		}
		catch (NullPointerException e){}
	}
	
	public void setInput(Object object)
	{
		testComponent = (TEMTestComponent)object;
		
		model = new TestComponentEditorTreeModel(this);

		try
		{
			model.setTest(getTestComponent().getTest());
		}
		catch (TEMInvalidTestException e) 
		{
			e.printStackTrace();
		}
	}
	
	class TestComponentEditorTreeModel extends TestComponentsTreeModel
	{
		public TestComponentEditorTreeModel(ScapaTreeSection section)
		{
			super(section);
		}

		public void inputChanged(Viewer viewer, Object oldInput, Object newInput)
		{
		}
		
		public void setTest(TEMTestComponentsContainerTest test)
		{
			initialisePresentationModel((this.test = test));
		}

		public Object[] getElements(Object inputElement)
		{
			return test.getChildren();
		}
	}
	
	public void setTestComponent(TEMTestComponent testComponent, String uniqueSettingsId)
	{
		this.uniqueSettingsId = uniqueSettingsId;
		
		tree.getTreeViewer().getTree().setBackground(testComponent.isReadOnly() ? TestEditorPlugin.SCAPA_DISABLED_BACKGROUND : TestEditorPlugin.SCAPA_ENABLED_BACKGROUND);
		
		setInput(testComponent);
		
		sash.setUniqueSettingsId(uniqueSettingsId == null ? null : (uniqueSettingsId + "\\" + getClass().getSimpleName()));
		tree.setUniqueSettingsId(uniqueSettingsId == null ? null : (uniqueSettingsId + "\\" + getClass().getSimpleName()));
	}

	public TEMTestComponent getTestComponent()
	{
		return testComponent;
	}
	
	public void setController(ScapaJapiController cntrlr)
	{
		this.cntrlr = cntrlr;

		if (editor != null)
			editor.cntrlrSet();
	}
	
	public ScapaJapiController getController()
	{
		return cntrlr;
	}

	public void markDirty()
	{
		if (parentEditor != null)
			parentEditor.markDirty();
	}	
	
	public boolean objectHasTreeItem(Object obj)
	{
		return tree.getTreeItem(obj) != null;
	}

	public IStructuredSelection getStructuredSelection()
	{
		return (IStructuredSelection)getViewer().getSelection();
	}

	public void fillContributionManager(IContributionManager manager)
	{
		ISelection selected = getViewer().getSelection();
		
		if (selected instanceof IStructuredSelection)
		{
			try
			{
				IStructuredSelection selection = (IStructuredSelection)selected;
				
				ArrayList creationActions = new ArrayList();
				ArrayList editActions = new ArrayList();
				ArrayList invokerActions = new ArrayList();	
				ArrayList invoker2Actions = new ArrayList();
				ArrayList customActions = new ArrayList();
				
				boolean multipleUsecasesSelected = false;

				ArrayList executeSiblings = new ArrayList();
				boolean onlyExecuteSiblings = true;
				TEMExecuteSection executeSiblingsParent = null;
				if (!(selection.getFirstElement() instanceof TEMExecuteChild))
				{
					onlyExecuteSiblings = false;
				}
				else
				{
					if (((TEMTestComponentElement)selection.getFirstElement()).getParent() instanceof TEMExecuteSection)
					{
						executeSiblingsParent = (TEMExecuteSection)((TEMTestComponentElement)selection.getFirstElement()).getParent();
					}
					else
					{
						onlyExecuteSiblings = false;
					}
				}
				
				boolean invokers2First = false;
				
				Iterator selectedElements = selection.iterator();
				while (selectedElements.hasNext())
				{
					TEMTestComponentElement element = (TEMTestComponentElement)selectedElements.next();
					executeSiblings.add(element);

					if (onlyExecuteSiblings)
					{
						if (!(element instanceof TEMExecuteChild))
						{
							 onlyExecuteSiblings = false; 
						}
						else
						{
							if (element.getParent() != executeSiblingsParent)
								onlyExecuteSiblings = false; 
						}
					}
	
					if (selection.size() == 1)
					{				
						ArrayList elementCreationActions = TestSuiteCreationActions.getActions(element, this);
						for (int i=0; i<elementCreationActions.size(); i++)
						{
							creationActions.add(elementCreationActions.get(i));
						}
					}
	
					ArrayList elementEditActions = TestSuiteEditActions.getActions(element, this);
					for (int i=0; i<elementEditActions.size(); i++)
					{
						editActions = resolveActions(editActions, (Action)elementEditActions.get(i), selection.size() > 1);
					}
	
					ArrayList elementInvokerActions = TestSuiteInvokerActions.getActions(element, this);
					if (elementInvokerActions.size() > 0 && invokerActions.size() > 0)
					{
						invokerActions.clear();
						multipleUsecasesSelected = true;
					}
					if (!multipleUsecasesSelected)
					{
						for (int i=0; i<elementInvokerActions.size(); i++)
						{
							invokerActions.add(elementInvokerActions.get(i));
						}
					}
					
					ArrayList elementInvoker2Actions = TestSuiteInvoker2Actions.getActions(element, this);
					for (int i=0; i<elementInvoker2Actions.size(); i++)
					{
						invoker2Actions = resolveActions(invoker2Actions, (Action)elementInvoker2Actions.get(i), selection.size() > 1);
					}
	
					ArrayList elementCustomActions = TestSuiteCustomActions.getActions(element, this);
					for (int i=0; i<elementCustomActions.size(); i++)
					{
						customActions = resolveActions(customActions, (Action)elementCustomActions.get(i), selection.size() > 1);
					}
					
					if (!selectedElements.hasNext() && element instanceof TEMTestComponent)
						invokers2First = element.getUsecase().getApplicationName().equals(TestEditorPlugin.THINCLIENT_CONNECTOR);
				}
				
				if (onlyExecuteSiblings)
				{
					TEMTestComponentElement [] extremes = executeSiblingsParent.getExtremes(executeSiblings);
					NewTimerAction newTimerAction = new NewTimerAction(extremes[0], this);
					newTimerAction.addTestSuiteElement(extremes[1]);
					creationActions.add(newTimerAction);
				}
				
				boolean readOnly = this.getTestComponent().isReadOnly();
				
				for (int i=0; i<creationActions.size(); i++)
				{
					Action action = (Action)creationActions.get(i);
					action.setEnabled(!readOnly);
					manager.add(action);
				}
				
				manager.add(new Separator());
				
				removeAction = null;
				cutAction = null;
				copyAction = null;
				pasteAction = null;
				searchAction = null;
				importAction = null;
				exportAction = null;
				
				for (int i=0; i<editActions.size(); i++)
				{
					Action action = (Action)editActions.get(i);
					action.setEnabled(!readOnly || action instanceof SearchAction|| action instanceof CopyAction);

					if (!readOnly)
					{
						if (action instanceof RemoveAction)
							removeAction = (RemoveAction)action;
						else if (action instanceof CutAction)
							cutAction = (CutAction)action;
						else if (action instanceof PasteAction)
							pasteAction = (PasteAction)action;
					}
					
					if (action instanceof CopyAction)
						copyAction = (CopyAction)action;
					else if (action instanceof SearchAction)
						searchAction = (SearchAction)action;
					
					manager.add(action);
				}
	
				manager.add(new Separator());
	
				if (invokers2First)
				{
					for (int i=0; i<invoker2Actions.size(); i++)
					{
						Action action = (Action)invoker2Actions.get(i);
						action.setEnabled(!readOnly);
						manager.add(action);
					}

					manager.add(new Separator());
					
					for (int i=0; i<invokerActions.size(); i++)
					{
						Action action = (Action)invokerActions.get(i);
						action.setEnabled(!readOnly);
						manager.add(action);
					}
				}
				else
				{
					for (int i=0; i<invokerActions.size(); i++)
					{
						Action action = (Action)invokerActions.get(i);
						action.setEnabled(!readOnly);
						manager.add(action);
					}
		
					manager.add(new Separator());
		
					for (int i=0; i<invoker2Actions.size(); i++)
					{
						Action action = (Action)invoker2Actions.get(i);
						action.setEnabled(!readOnly);
						manager.add(action);
					}
				}
	
				manager.add(new Separator());

				for (int i=0; i<customActions.size(); i++)
				{
					Action action = (Action)customActions.get(i);
					action.setEnabled(!readOnly || action instanceof ExportTaskAction || action instanceof DocumentationAction);
					manager.add(action);
					
					if (!readOnly)
					{
						if (action instanceof ImportTaskAction)
							importAction = (ImportTaskAction)action;
					}
					
					if (action instanceof ExportTaskAction)
						exportAction = (ExportTaskAction)action;
				}
				
				manager.add(new Separator());
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.logVisibleError(ex);
				MessageDialog.openError(getViewer().getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_INTERNAL_ERROR	"), ex.getMessage());
			}
		}
	}
	
	public void fillContextMenu(IMenuManager manager)
	{
		fillContributionManager(manager);
	}

	public void fillContextToolBar(IToolBarManager manager)
	{
		fillContributionManager(manager);
	}

	public void fillContextCoolBar(ICoolBarManager manager)
	{
		fillContributionManager(manager);
	}

	protected ArrayList getGlobalEditActions(IStructuredSelection selection)
	{
		return new ArrayList();
	}
	
	protected void registerGlobalActions(IStructuredSelection selection)
	{
		ArrayList editactions = getGlobalEditActions(selection);
	
		/*
		IActionBars actionbars = getEditorForm().getBaseEditorExtension().getHyadesEditorPart().getEditorPart().getEditorSite().getActionBars();
					
		actionbars.clearGlobalActionHandlers();				
				
		for (int i=0; i<editactions.size(); i++)
		{
			Action action = (Action)editactions.get(i);
			
			if (action instanceof CutAction)
			{	
				actionbars.setGlobalActionHandler(ActionFactory.CUT.getId(), action);							
			}
			else if (action instanceof CopyAction)
			{
				actionbars.setGlobalActionHandler(ActionFactory.COPY.getId(), action);
			}
			else if (action instanceof PasteAction)
			{
				actionbars.setGlobalActionHandler(ActionFactory.PASTE.getId(), action);
			}
			else if (action instanceof RemoveAction)
			{
				actionbars.setGlobalActionHandler(ActionFactory.DELETE.getId(), action);
			}
		}
		actionbars.updateActionBars();
		*/
	}
	
	protected ArrayList resolveActions(ArrayList actions, Action action, boolean multiSelection)
	{
		boolean found = false;
		int i=0;

		while (i < actions.size())
		{
			Action action_i = (Action)actions.get(i);
			
			if (action_i.getClass().getName().equals(action.getClass().getName()))
			{
				if (action instanceof NewTimerAction)
				{
				}
				if (action instanceof TestSuiteElementCollectiveAction)
				{
					((TestSuiteElementCollectiveAction)action_i).addTestSuiteElement(((TestSuiteElementAction)action).getTestSuiteElement());
					found = true;
				}
				else if (action instanceof TestSuiteElementAction)
				{
					if (multiSelection)
					{
						actions.remove(action_i);
						i--;
					}
				}
				
				break;
			}
			i++;
		}
		
		if (!found)
		{
			if (action instanceof TestSuiteElementCollectiveAction)
			{
				actions.add(action);
			}
			else if (action instanceof TestSuiteElementAction)
			{
				if (!multiSelection) actions.add(action);
			}
			else
			{
				actions.add(action);
			}
		}
		
		return actions;
	}
	
	/* (non-Javadoc)
	 * @see org.eclipse.ui.part.ISetSelectionTarget#selectReveal(org.eclipse.jface.viewers.ISelection)
	 */
	public void selectReveal(ISelection selection) 
	{
		if (selection instanceof IStructuredSelection)
		{
			IStructuredSelection structuredSelection = (IStructuredSelection)selection;
			
			if(structuredSelection.size() == 1)
			{
				/*
				Object object = structuredSelection.getFirstElement();
				if(object instanceof TPFTestComponent)
				{
					TestComponent usecase = ((HyadesTestComponentsContainerTest)((TestComponentsTreeModel)viewer.getContentProvider()).getTest()).getUsecase((TPFTestComponent)object);
					
					if (usecase != null)
						viewer.setSelection(new StructuredSelection(usecase), true);
				}
				*/
			}
		}
	}
	
	public ElementEditor getEditor()
	{
		return editor;
	}
	
	public void selectionChanged(SelectionChangedEvent event) 
	{
		for (int i=0; i<composite.getChildren().length; i++)
		{
			composite.getChildren()[i].dispose();
		}

		//if (editor != null) editor.dispose();
		
		if(event.getSelection().isEmpty()) 
		{
			return;
		}
		
		if(event.getSelection() instanceof IStructuredSelection) 
		{
			IStructuredSelection selection = (IStructuredSelection)event.getSelection();

			if (selection.size() > 1)
			{
				//editor = new DescriptionEditor(composite, (TestComponentElement)selection.getFirstElement(), this, "Editing of multiple simultaneous elements not yet implemented");
				editor = new DescriptionEditor(composite, (TEMTestComponentElement)selection.getFirstElement(), this, TestEditorPlugin.getString("TREE_SECTION_DESCRIPTION_EDITOR"));
			}
			else
			{
				try
				{
					setWaitCursor(true);
					
					TEMTestComponentElement domain = (TEMTestComponentElement)selection.getFirstElement();
					
					if (domain instanceof TEMTestComponentsContainerTest)
					{
						editor = new TestEditor(composite, (TEMTestComponentsContainerTest)domain, this);
					}
					else if (domain instanceof TEMTestComponent)
					{
						editor = new UsecaseEditor(composite, (TEMTestComponent)domain, this);
					}
					else if (domain instanceof TEMDeclareSection)
					{
						editor = new DeclareEditor(composite, (TEMDeclareSection)domain, this);
					}
					else if (domain instanceof TEMGroup)
					{
						editor = new GroupEditor(composite, (TEMGroup)domain, this);
					}
					else if (domain instanceof TEMParameter)
					{
						editor = new ParameterEditor(composite, (TEMParameter)domain, this);
					}
					else if (domain instanceof TEMVariant)
					{
						editor = new ParameterChildEditor(composite, (TEMVariant)domain, this);
					}						
					else if (domain instanceof TEMSampled)
					{
						editor = new ParameterChildEditor(composite, (TEMSampled)domain, this);
					}						
					else if (domain instanceof TEMExecute)
					{
						editor = new ExecuteEditor(composite, (TEMExecute)domain, this);
					}
					else if (domain instanceof TEMInitialisationSection)
					{
						editor = new ExecuteEditor(composite, (TEMInitialisationSection)domain, this);
					}
					else if (domain instanceof TEMExecuteLoopSection)
					{
						editor = new ExecuteEditor(composite, (TEMExecuteLoopSection)domain, this);
					}
					else if (domain instanceof TEMFinalisationSection)
					{
						editor = new ExecuteEditor(composite, (TEMFinalisationSection)domain, this);
					}
					else if (domain instanceof TEMApiCall)
					{
						editor = new CallEditor(composite, (TEMApiCall)domain, this);
					}
					else if (domain instanceof TEMData)
					{
						editor = new DataEditor(composite, (TEMData)domain, this);
					}
					else if (domain instanceof TEMStringFragment)
					{
						editor = new StringEditor(composite, (TEMStringFragment)domain, this);
					}
					else if (domain instanceof TEMPairedMarker)
					{
						editor = new PairedMarkerEditor(composite, (TEMPairedMarker)domain, this);
					}
					else if (domain instanceof TEMWait)
					{
						editor = new WaitEditor(composite, (TEMWait)domain, this);
					}
					else
					{
						editor = new ElementEditor(composite, domain, this);
					}
					
					setWaitCursor(false);
				}
				catch (TEMInvalidTestException ex)
				{
					if (editor != null) editor.dispose();
					
					setWaitCursor(false);
					
					MessageDialog.openError(getViewer().getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_INTERNAL_ERROR"), ex.getMessage());
				}
			}
			composite.layout(true);
		}	
	}
	
	public void openSearchDialog(TEMElement element) throws TEMInvalidTestException
	{
		dialog = new ScapaSearchDialog(getShell(), this, element);
	}
	
	public void closeSearchDialog()
	{
		dialog = null;
	}
	
	public ScapaSearchDialog getSearchDialog()
	{
		return dialog;
	}
	
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		if (searchProperty != null)
		{
			getViewer().reveal(searchProperty.element);
			getViewer().setSelection(new StructuredSelection(searchProperty.element), true);
			
			if (editor != null)
			{
				editor.showSearchResult(searchProperty);
			}
		}
	}
	
	public EclipseDisplayer getEclipseDisplayer(InvokerAction invokerAction, boolean showDialog, String testComponentName, String [] removees)
	{
		EclipseDisplayer displayer = new EclipseDisplayer(composite.getShell(), invokerAction, showDialog, testComponentName, removees); 
		
		return displayer; 
	}
	
	public void scapaDND(int bum)
	{
		Transfer[] types = new Transfer[] {TestSuiteElementTransfer.getInstance()};			
		int operations = DND.DROP_MOVE;
		Tree tree = getViewer().getTree();	
		final DragSource source = new DragSource (tree, operations);
		source.setTransfer(types);		
			
		source.addDragListener (new DragSourceListener () {
			
			// Drag and drop is tricky for unique named nodes. When moving nodes, it is not possible to paste a node in the same
			// tree subsection if another node (the original copied one) still exists (due to naming conflict).
			
			
			public void dragStart(DragSourceEvent event) {

				TreeItem[] selection = getViewer().getTree().getSelection();				
				int size = getViewer().getTree().getSelectionCount();

				event.doit=true;				
				for (int i =0;i<size;i++)
				{

					TEMElement element = (TEMElement) selection[i].getData();
											
					if (element.getDomNodeName() == TEMTestComponentElement.DOM_TASK_NAME || 
					element.getDomNodeName() == TEMTestComponentElement.DOM_DECLARE_NAME ||
					element.getDomNodeName() == TEMTestComponentElement.DOM_FINALISATION_SECTION_NAME || 
					element.getDomNodeName() == TEMTestComponentElement.DOM_EXECUTE_NAME || 
					element.getDomNodeName() == TEMTestComponentElement.DOM_INITIALISATION_SECTION_NAME || 
					element.getDomNodeName() == TEMTestComponentElement.DOM_MAIN_LOOP_NAME ||
					element.getDomNodeName() == TEMTestComponentElement.DOM_TEST_NAME || 
					element.getDomNodeName() == TEMTestCaseElement.DOM_CONFIGURATION_NAME || 
					element.getDomNodeName() == TEMTestCaseElement.DOM_TEST_NAME || 
					element.getDomNodeName() == TEMTestCaseElement.DOM_MACRO_NAME ||					 
					element.getDomNodeName() == TEMTestCaseElement.DOM_STATE_NAME || 
					element.getDomNodeName() == TEMTestCaseElement.DOM_SEQUENCE_NAME)
					{
						event.doit=false;
						return;
					}			
				}					
			}
				
			public void dragSetData (DragSourceEvent event)
			{
				TreeItem[] selection = getViewer().getTree().getSelection();
				int size = getViewer().getTree().getSelectionCount();
								
				if (TestSuiteElementTransfer.getInstance().isSupportedType(event.dataType))
				{
					Element [] datas = new Element[size];
					try
					{
						for (int i = 0; i < size; i++)
						{
							TEMElement element = (TEMElement)selection[i].getData(); 
							datas[i] = element.getDomElement(); 
						}
					}
					catch (DocumentHelperException e)
					{
						MessageDialog.openError(getViewer().getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_CANT_MOVE_ELEMENTS"),  TestEditorPlugin.getString("TREE_SECTION_CANT_MOVE_ELEMENTS1") + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					}
					event.data = datas;
				}					 					
			}
			
			public void dragFinished(DragSourceEvent event) 
			{
				
				if (event.doit && event.detail != DND.DROP_NONE)
				{					
					getViewer().refresh();
					getViewer().setSelection(getViewer().getSelection());
					markDirty();
				}
				
			}
		});
		
		final DropTarget target = new DropTarget (tree, operations);
		target.setTransfer(types);		
			
		target.addDropListener (new DropTargetListener () {
			
			public void drop(DropTargetEvent event)
			{
				TEMElement target = (TEMElement)event.item.getData();
				TreeItem[] selection = getViewer().getTree().getSelection();
					int size = getViewer().getTree().getSelectionCount();				
				setWaitCursor(true);
		
				Element [] elements = (Element [])event.data;
				
				for (int i = 0;i < elements.length; i++)
				{
					if (elements[i].getNodeName() == TEMTestComponentElement.DOM_TASK_NAME || 
						elements[i].getNodeName() == TEMTestComponentElement.DOM_TIMER_NAME ||
						elements[i].getNodeName() == TEMTestComponentElement.DOM_MARK_NAME)
						event.detail = DND.DROP_NONE; 	
				}
		
				if (elements != null && event.detail != DND.DROP_NONE)
				{
					StringBuffer invalidElementMessages = new StringBuffer();
			
					boolean pasted = false;
			
					for (int i=0; i<elements.length; i++)
					{
						try
						{
							TEMElement tse = (TEMElement) (selection[i]).getData();
							if (tse instanceof TEMGroup)
							{
								TEMGroup group = (TEMGroup) tse;
								ArrayList paramGroupList = group.getParameters();
								tse.getParent().removeChild(tse);								
								if (paramGroupList == null || paramGroupList.size() == 0)
									target.paste(elements[i]);
								else
									target.paste(elements[i],paramGroupList);
								pasted = true;																
							}
							else
							{
								tse.getParent().removeChild(tse);								
								target.paste(elements[i]);							
								pasted = true;
							}
						}
						catch (DocumentHelperException e)
						{
							invalidElementMessages.append("\n" + e.getMessage());
						}
						catch (TEMInvalidTestException e)
						{
							invalidElementMessages.append("\n" + e.getMessage());
						}
					}			
					if (invalidElementMessages.length() > 0)
					{
						event.detail = DND.DROP_NONE;
						if (pasted)
						{
							MessageDialog.openInformation(getViewer().getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_ELMTS_NOT_PASTED"),TestEditorPlugin.getString("TREE_SECTION_ELMTS_NOT_PASTED1")+"\n\n" + invalidElementMessages.toString());
						}
						else
						{
							MessageDialog.openError(getViewer().getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_NO_ELMTS_PASTED"),TestEditorPlugin.getString("TREE_SECTION_NO_ELMTS_PASTED1")+"\n\n" + invalidElementMessages.toString());
						}
					}
				}
				else
				{
					event.detail = DND.DROP_NONE;
				}
				setWaitCursor(false);
			}				
			
			public void dragOver(DropTargetEvent event)
			{
/*				TestSuiteElement target = (TestSuiteElement)event.item.getData();
				TestSuiteElement source = (TestSuiteElement)event.getSource();

				System.out.println(source.getDomNodeName()+" to "+target.getDomNodeName());
				
				if (target.getDomNodeName() == UsecaseElement.DOM_CALL_NAME && target.getDomNodeName() == UsecaseElement.DOM_CALL_NAME)
				{
					event.feedback = DND.FEEDBACK_INSERT_AFTER;	
				}
				else
					event.feedback = DND.FEEDBACK_SELECT;*/
			}
			
			public void dragLeave(DropTargetEvent event){}	
			public void dragOperationChanged(DropTargetEvent event){}			
			public void dropAccept(DropTargetEvent event){}
			public void dragEnter(DropTargetEvent event){}			
	});
		
	}
	
	public void renameMacros(String oldName, String newName) throws TEMInvalidTestException
	{	
		
	}
	
	public String getContainerPath()
	{
		String containerPath = "";
		URI uri = getTestSuiteLocationURI();
		if (uri != null)
		{
			uri = uri.deresolve(URI.createPlatformResourceURI("/"));
			//uri = uri.resolve(URI.createURI(Platform.getLocation().toString()));
			
			if (uri != null)
			{
				Path p = new Path(uri.path());
	
				containerPath = "\\"+(p.toFile().getParent());
				
				return containerPath;
			}
		}
		return containerPath;
	}

	public URI getTestSuiteLocationURI()
	{
		return null;
	}
	
	public void resetDistributionPollee()
	{
		// Do nothing
	}
	
	public void usurpDistributionPoller()
	{
		// Do nothing
	}
	
	public void reconfigureDistributionPoller()
	{
		// Do nothing
	}
	
	public void setDistributionPollerReconfigured()
	{
		// Do nothing
	}

	public void removeElement(String name) throws TEMInvalidTestException 
	{
		// Do nothing
	}
	
	public boolean enableSave() 
	{
		return false;
	}

	public void doSave() 
	{
	}

	public boolean enableDelete() 
	{
		return removeAction != null;
	}

	public void doDelete() 
	{
		if (removeAction != null)
			removeAction.run();
	}
	
	public boolean enableCut() 
	{
		return cutAction != null;
	}

	public void doCut() 
	{
		if (cutAction != null)
			cutAction.run();
	}

	public boolean enableCopy() 
	{
		return copyAction != null;
	}

	public void doCopy() 
	{
		if (copyAction != null)
			copyAction.run();
	}
	
	public boolean enablePaste() 
	{
		return pasteAction != null;
	}

	public void doPaste() 
	{
		if (pasteAction != null)
			pasteAction.run();
	}

	public boolean enableFind()
	{
		return searchAction != null;
	}

	public void doFind()
	{
		if (searchAction != null)
			searchAction.run();
	}

	public boolean enableImport()
	{
		return importAction != null;
	}

	public void doImport()
	{
		if (importAction != null)
			importAction.run();
	}

	public boolean enableExport()
	{
		return exportAction != null;
	}

	public void doExport()
	{
		if (exportAction != null)
			exportAction.run();
	}

	public void clearDirty() {
		// TODO Auto-generated method stub
		
	}

	public boolean isDirty() {
		// TODO Auto-generated method stub
		return false;
	}

	public void updateFrame(String selectedType, String selectedDescription) 
	{
		if (parentEditor != null)
			parentEditor.updateFrame(selectedType, selectedDescription);
	}
	
	public void updateCommand(String commandId)
	{
		if (parentEditor != null)
			parentEditor.updateCommand(commandId);
	}
}


