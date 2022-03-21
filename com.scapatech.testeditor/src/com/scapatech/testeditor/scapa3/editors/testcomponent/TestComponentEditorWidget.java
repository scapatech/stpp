/*
 * Created on 30-Jul-2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.scapatech.testeditor.scapa3.editors.testcomponent;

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
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.dnd.DND;
import org.eclipse.swt.dnd.DragSource;
import org.eclipse.swt.dnd.DragSourceEvent;
import org.eclipse.swt.dnd.DragSourceListener;
import org.eclipse.swt.dnd.DropTarget;
import org.eclipse.swt.dnd.DropTargetEvent;
import org.eclipse.swt.dnd.DropTargetListener;
import org.eclipse.swt.dnd.Transfer;
import org.eclipse.swt.graphics.Cursor;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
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
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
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
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.InvokerAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewTimerAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.CallEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DataEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.DeclareEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ExecuteEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.GroupEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.PairedMarkerEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.ParameterEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.SampledEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.StringEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.TestEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.UsecaseEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.VariantEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.editors.WaitEditor;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;
import com.scapatech.utils.document.DocumentHelperException;

/**
 * @author Neil Sanderson
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public class TestComponentEditorWidget extends Composite implements ScapaTreeSection, ISelectionChangedListener
{
	IDirtiable parentEditor;
	
	TEMTestComponent testComponent;
	
	protected TreeViewer viewer;
	protected Composite composite;
	protected ElementEditor editor;
	protected MenuManager popupMenuManager;
	protected Cursor waitCursor;
	
	public ScapaSearchDialog dialog;
	
	protected HashMap additionalDragData;
	
	public TestComponentEditorWidget(Composite parent)
	{
		this(parent, null);
	}
	
	public TestComponentEditorWidget(Composite parent, IDirtiable parentEditor)
	{
		super(parent, SWT.NONE);
		
		this.parentEditor = parentEditor;
		
		setLayout(new FillLayout());
		
		SashForm sashForm = new SashForm(this, SWT.HORIZONTAL);
		sashForm.setSashWidth(5);
		
		viewer = new TreeViewer(sashForm);
		viewer.addSelectionChangedListener(this);
		
		composite = new Composite(sashForm, SWT.NONE);
		composite.setLayout(new FillLayout());
		
		sashForm.setWeights(new int[]{35, 65});
				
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
		Menu menu = popupMenuManager.createContextMenu(viewer.getTree());
		viewer.getTree().setMenu(menu);
	}
	
	public TreeViewer getViewer()
	{
		return viewer;
	}
	
	public Composite getComposite()
	{
		return composite;
	}
	
	public void dispose()
	{
		if (waitCursor != null) waitCursor.dispose();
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
		
		TestComponentsTreeModel model = new TestComponentEditorTreeModel(this);
		
		viewer.setLabelProvider(model);
		viewer.setContentProvider(model);
		viewer.setInput(this);
		
		viewer.setSelection(new StructuredSelection(object), true);
	}
	
	class TestComponentEditorTreeModel extends TestComponentsTreeModel
	{
		public TestComponentEditorTreeModel(ScapaTreeSection section)
		{
			super(section);
		}

		public void inputChanged(Viewer viewer, Object oldInput, Object newInput)
		{
			if (newInput == null)
			{
				
			}
			else if (newInput instanceof TestComponentEditorWidget)
			{
				try
				{
					
					test = ((TestComponentEditorWidget)newInput).getTestComponent().getTest();
						
					initialisePresentationModel(test);
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
		}
		
		public Object[] getElements(Object inputElement)
		{
			if (inputElement instanceof TestComponentEditorWidget)
				return test.getChildren();
			else
				return ((TEMTestComponentElement)inputElement).getChildren();
		}
	}
	
	public TEMTestComponent getTestComponent()
	{
		return testComponent;
	}
	
	public ScapaJapiController getController()
	{
		return null;
	}
	
	public void markDirty()
	{
		if (parentEditor != null)
			parentEditor.markDirty();
	}
	
	public boolean objectHasTreeItem(Object obj)
	{
		return getTreeItem(obj) != null;
	}
	
	public TreeItem getTreeItem(Object modelElement)
	{
		return getTreeItem(modelElement, viewer.getTree().getItems());
	}
	
	private TreeItem getTreeItem(Object modelElement, TreeItem[] treeItems)
	{
		TreeItem result = null;
		
		for (int i=0; i<treeItems.length && result == null; i++)
			if (treeItems[i].getData() == modelElement)
				result = treeItems[i];
			else
				result = getTreeItem(modelElement, treeItems[i].getItems());
		
		return result;
	}

	public IStructuredSelection getStructuredSelection()
	{
		return (IStructuredSelection)getViewer().getSelection();
	}

	public void fillContributionManager(IContributionManager manager)
	{
		ISelection selected = viewer.getSelection();
		
		TestEditorPlugin.DBG.info("Filling behaviour section context menu");
		
		/*
		popupMenuManager.add(new AddTestcaseAction(((TestCasesTreeModel)viewer.getContentProvider()).getTest(), this));
		
		popupMenuManager.add(new Separator());
		*/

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
						invokers2First = element.getUsecase().getApplicationName().equals("com.scapatech.generic.ThinClient");
				}
				
				if (onlyExecuteSiblings)
				{
					TEMTestComponentElement [] extremes = executeSiblingsParent.getExtremes(executeSiblings);
					NewTimerAction newTimerAction = new NewTimerAction(extremes[0], this);
					newTimerAction.addTestSuiteElement(extremes[1]);
					creationActions.add(newTimerAction);
				}
				
				for (int i=0; i<creationActions.size(); i++)
					manager.add((Action)creationActions.get(i));
				
				manager.add(new Separator());
				
				for (int i=0; i<editActions.size(); i++)
					manager.add((Action)editActions.get(i));
	
				manager.add(new Separator());
	
				if (invokers2First)
				{
					for (int i=0; i<invoker2Actions.size(); i++)
						manager.add((Action)invoker2Actions.get(i));

					manager.add(new Separator());
					
					for (int i=0; i<invokerActions.size(); i++)
						manager.add((Action)invokerActions.get(i));
				}
				else
				{
					for (int i=0; i<invokerActions.size(); i++)
						manager.add((Action)invokerActions.get(i));
		
					manager.add(new Separator());
		
					for (int i=0; i<invoker2Actions.size(); i++)
						manager.add((Action)invoker2Actions.get(i));
				}
	
				manager.add(new Separator());

				for (int i=0; i<customActions.size(); i++)
					manager.add((Action)customActions.get(i));
				
				manager.add(new Separator());
			}
			catch (TEMInvalidTestException ex)
			{
				TestEditorPlugin.DBG.logVisibleError(ex);
				MessageDialog.openError(viewer.getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_INTERNAL_ERROR	"), ex.getMessage());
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
						editor = new VariantEditor(composite, (TEMVariant)domain, this);
					}						
					else if (domain instanceof TEMSampled)
					{
						editor = new SampledEditor(composite, (TEMSampled)domain, this);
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
					
					MessageDialog.openError(viewer.getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_INTERNAL_ERROR"), ex.getMessage());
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
			viewer.reveal(searchProperty.element);
			viewer.setSelection(new StructuredSelection(searchProperty.element), true);
			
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
		Tree tree = viewer.getTree();	
		final DragSource source = new DragSource (tree, operations);
		source.setTransfer(types);		
			
		source.addDragListener (new DragSourceListener () {
			
			// Drag and drop is tricky for unique named nodes. When moving nodes, it is not possible to paste a node in the same
			// tree subsection if another node (the original copied one) still exists (due to naming conflict).
			
			
			public void dragStart(DragSourceEvent event) {

				TreeItem[] selection = viewer.getTree().getSelection();				
				int size = viewer.getTree().getSelectionCount();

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
				TreeItem[] selection = viewer.getTree().getSelection();
				int size = viewer.getTree().getSelectionCount();
								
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
						MessageDialog.openError(viewer.getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_CANT_MOVE_ELEMENTS"),  TestEditorPlugin.getString("TREE_SECTION_CANT_MOVE_ELEMENTS1") + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
					}
					event.data = datas;
				}					 					
			}
			
			public void dragFinished(DragSourceEvent event) 
			{
				
				if (event.doit && event.detail != DND.DROP_NONE)
				{					
					viewer.refresh();
					viewer.setSelection(viewer.getSelection());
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
				TreeItem[] selection = viewer.getTree().getSelection();
					int size = viewer.getTree().getSelectionCount();				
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
							MessageDialog.openInformation(viewer.getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_ELMTS_NOT_PASTED"),TestEditorPlugin.getString("TREE_SECTION_ELMTS_NOT_PASTED1")+"\n\n" + invalidElementMessages.toString());
						}
						else
						{
							MessageDialog.openError(viewer.getControl().getShell(), TestEditorPlugin.getString("TREE_SECTION_NO_ELMTS_PASTED"),TestEditorPlugin.getString("TREE_SECTION_NO_ELMTS_PASTED1")+"\n\n" + invalidElementMessages.toString());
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
}


