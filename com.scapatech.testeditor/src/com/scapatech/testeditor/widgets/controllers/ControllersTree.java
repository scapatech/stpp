package com.scapatech.testeditor.widgets.controllers;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.jface.dialogs.DialogSettings;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.IElementComparer;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.TreeEvent;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.TreeItem;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.views.ControllersView;
import com.scapatech.testeditor.widgets.controllers.actions.ControllersTreeAction;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.HostPort;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmComponentMapping;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.ui.views.control.IContributionProvider;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.dialogs.YesNoCancel;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.iui.UIElementTreeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class ControllersTree extends UIElementTreeble implements CtmIPollee
{
	static final String MINIMAL_TREE = "minimal_tree";
	static final String AUTO_REFRESH = "auto_refresh";
	static final String CONTROLLERS = "controllers";
	static final String SPECIAL_FOLDERS = "controller_special_folders";
	static final String USE_ADV_RUN_VIEW = "use_adv_run_view";
	static final String ZOOMEE = "zoomee";

	public static final String TITLE = "Scapa Controllers";
	
	public static final String ID_SEPARATOR = ":::";

	IDirtiable parentDirtiable;
	IActionPlatform actionPlatform;
	
	ISelectionDisplayer selectionDisplayer;
	
	IElementComparer comparer;
	
	CtmElement visibleRoot;
	
	TreebleColumn [] myColumns = new TreebleColumn[1];
	
	boolean showRoot = false;
	
	public ControllersTree(Composite parent, int style, String title, boolean expandedIsDefault)
	{
		this(parent, style, title, expandedIsDefault, false);
	}
	public ControllersTree(Composite parent, int style, String title, boolean expandedIsDefault, boolean showRoot) 
	{
		super(parent, style, false, expandedIsDefault);
		
		this.showRoot = showRoot;
		
		if (title != null && !title.equals(""))
		{
			myColumns[0] = new TreebleColumn(title, TreebleColumn.EXPAND_NONE, false);
			getTreeViewer().getTree().setHeaderVisible(true);
		}
		else
			getTreeViewer().getTree().setHeaderVisible(false);
		
 		getTreeViewer().getTree().setLinesVisible(false);
	}
	
	public ControllersTree(Composite parent, IDirtiable dirtiable, IActionPlatform actionPlatform) 
	{
		super(parent, SWT.MULTI, false);
		
		getTreeViewer().getTree().setHeaderVisible(false); 
		getTreeViewer().getTree().setLinesVisible(false);
		
		parentDirtiable = dirtiable;
		this.actionPlatform = actionPlatform;
	}
	
	public TreebleColumn [] getColumns()
	{
		if (myColumns[0] == null)
			return super.getColumns();
		else
			return myColumns;
	}

	public void setUIElement(IUITreeElement element, CtmElement visibleRoot, String uniqueSettingsId)
	{
		this.visibleRoot = visibleRoot;
		
		if (visibleRoot != null)
			visibleRoot.setAsAncestorOfVisibleRoot();
		else if (element != null && element instanceof CtmElement)
			((CtmElement)element).clearVisibleRoot();
		
		super.setUIElement(element, uniqueSettingsId);
	}
	
	public Object[] getElements(Object inputObject) 
	{
		if (visibleRoot != null)
			return showRoot ? new Object[]{visibleRoot} : visibleRoot.getChildren();
		else if (element != null)
			return showRoot ? new Object[]{element} : element.getChildren();
		else
			return new Object[0];
	}
	
	public CtmElement getVisibleRoot()
	{
		return visibleRoot;
	}
	
	public void treeExpanded(TreeEvent event)
	{
		// If the expansion applies when we're 'zoomed-in' to a particular model element, i.e. where that 
		// model element is the effective, invisible, root of the tree then we'll set that model element to
		// be expanded, so when we later 'zoom-out' again the node for that model element will be expanded,
		// so we retain the effects of tree expansion when we were zoomed-in 

		if (visibleRoot != null && !visibleRoot.equals(element))
		{
			TreeItem anyRootItem = getTreeViewer().getTree().getItems()[0];
			
			String itemPath = getTreeItemPath(anyRootItem);
			
			int index = itemPath.lastIndexOf(ControllersTree.ITEM_LEVEL_SEPARATOR);
			
			if (index > 0)
			{
				itemPath = itemPath.substring(0, index);
				
				ArrayList<String> expandedNodes = getExpandedNodes(getCurrentModelIdentifier());
				
				if (!expandedNodes.contains(itemPath))
				{
					expandedNodes.add(itemPath);
					getSettings().save();
				}
			}
		}
		
		super.treeExpanded(event);
	}

	public void clearCache()
	{
		if (selectionDisplayer != null)
			selectionDisplayer.clearCache();
	}

	public void selectionChanged(SelectionChangedEvent event)
	{
		super.selectionChanged(event);
	}

	public void setSelectionDisplayer(ISelectionDisplayer selectionDisplayer)
	{
		this.selectionDisplayer = selectionDisplayer;
	}
	
	public IContributionProvider getContributionProvider()
	{
		IContributionProvider cp = null;
		
		if (selectionDisplayer != null && selectionDisplayer instanceof ConsoleWidget)
		{
			IEdit editor = ((ConsoleWidget)selectionDisplayer).getIEditor();
			
			if (editor instanceof IContributionProvider)
				cp = (IContributionProvider)editor;
		}
		return cp;
	}
	
	public void fireSelectionChange(LogStack logStack)
	{
		if (selectionDisplayer != null)
			selectionDisplayer.selectionHasChanged(logStack, getTreeViewer().getSelection());
	}
	
	public void fireSelectionChange(LogStack logStack, ISelection selection)
	{
		if (selectionDisplayer != null)
			selectionDisplayer.selectionHasChanged(logStack, selection);
	}

	public CtmControllers getCtmControllers()
	{
		return (CtmControllers)element;
	}
	
	public String getStringValue(Object object, int column)
	{
		if (object instanceof CtmElement)
			return ((CtmElement)object).getTreeLabel();
		else
			return super.getStringValue(object, column);
	}
	
	public Image getColumnImage(Object object, int column)
	{
		if (object instanceof CtmElement)
			return ((CtmElement)object).getImage();
		else
			return super.getColumnImage(object, column);
	}
	
	public boolean isPollable()
	{
		Control control = viewer != null ? viewer.getControl() : null;
		return control != null && !control.isDisposed();
	}
	
	public boolean isPolleeExpanded(CtmElement modelElement)
	{
		return getExpandedNodes(getCurrentModelIdentifier()).contains(getTreeItemPath(modelElement));
	}
	
	public boolean isPolleeHidden(CtmElement modelElement)
	{
		return ((CtmControllers)element).getMinimalTree() && !modelElement.isVisibleInMinimalTree();
	}
	
	protected boolean isHidden(Object modelElement)
	{
		return modelElement != null && modelElement instanceof CtmElement ? isPolleeHidden((CtmElement)modelElement) : super.isHidden(modelElement);
	}
	
	private void expandAndSynch(CtmElement element, boolean fullScan) throws ScapaJapiException
	{
		if (element != null)
		{
			TreeItem item = getTreeItem(element);
			
			if (item != null && !item.getExpanded())
				item.setExpanded(true);
			
			element.scan(element.getScapaJapiController(), null, fullScan, null, null, null);
			
			CtmElement visibleAncestor = getVisibleAncestor(element);
			if (visibleAncestor == null)
				viewer.refresh(true);
			else
				viewer.refresh(visibleAncestor, true);
			
			addToExpanded(getTreeItemPath(element), false);
		}
	}
	
	public void setSelected(LogStack logStack, CtmElement parent, String [] selectedIds, boolean expanded, boolean fullScan) throws ScapaJapiException
	{
		logStack.startMethod(this, "setSelected()");
		
		List<String> selectedPaths = new ArrayList<String>();
		
		expandAndSynch(parent, fullScan);
		
		String parentPath = getTreeItemPath(parent);
		
		String path = null;
		for (int i=0; i<selectedIds.length; i++)
		{
			String selectedIdPath = selectedIds[i];

			String tmp = selectedIdPath;
			int index = tmp.indexOf(ITEM_LEVEL_SEPARATOR);	// Each of the selected ids, may actually be a (relative) path of ids.

			path = parentPath;
			
			while (index >= 0)
			{
				path += ITEM_LEVEL_SEPARATOR + getItemId(tmp.substring(0, index), 0);
				
				expandAndSynch(((CtmControllers)element).getModelElementFromTreeAdapterPath(path), fullScan);
				
				tmp = tmp.substring(index + ITEM_LEVEL_SEPARATOR.length());
				index = tmp.indexOf(ITEM_LEVEL_SEPARATOR);
			}
			
			path += ITEM_LEVEL_SEPARATOR + getItemId(tmp, 0);

			selectedPaths.add(path);
			
			if (expanded)
				expandAndSynch(((CtmControllers)element).getModelElementFromTreeAdapterPath(path), fullScan);
		}
		
		if (selectedPaths != null && selectedPaths.size() > 0)
		{
			List<CtmElement> selectedObjects = new ArrayList<CtmElement>();
			TreeItem [] items = getTreeViewer().getTree().getItems();
			
			for (int i=0; i<selectedPaths.size(); i++)
			{
				CtmElement selectedElement = (CtmElement)getModelElement(items, selectedPaths.get(i));
				if (selectedElement != null)
					selectedObjects.add(selectedElement);
			}
			
			viewer.setSelection(new StructuredSelection(selectedObjects), true);
			
			fireSelectionChange(logStack);
		}
		
		getSettings().save();
		
		logStack.finishMethod();
	}
	
	public void applyExpansion(CtmElement element)
	{
		applyExpansionSettings(getTreeItem(element));
	}
	
	public CtmProjectTasksFolder getTasksFolder(CtmProject project, String folderPath)
	{
		String fullPath = getTreeItemPath(project) + ITEM_LEVEL_SEPARATOR + folderPath;
		
		return (CtmProjectTasksFolder)((CtmControllers)element).getModelElementFromTreeAdapterPath(fullPath);
	}
	
	public CtmProjectResultsFolder getResultsFolder(CtmProject project, String folderPath)
	{
		String fullPath = getTreeItemPath(project) + ITEM_LEVEL_SEPARATOR + folderPath;
		
		return (CtmProjectResultsFolder)((CtmControllers)element).getModelElementFromTreeAdapterPath(fullPath);
	}
	
	public CtmProjectTestsFolder getTestsFolder(CtmProject project, String folderPath)
	{
		String fullPath = getTreeItemPath(project) + ITEM_LEVEL_SEPARATOR + folderPath;
		
		return (CtmProjectTestsFolder)((CtmControllers)element).getModelElementFromTreeAdapterPath(fullPath);
	}

	public CtmResultsDb getResultsDb(CtmProject project, String folderPath)
	{
		String fullPath = getTreeItemPath(project) + ITEM_LEVEL_SEPARATOR + folderPath;
		
		return (CtmResultsDb)((CtmControllers)element).getModelElementFromTreeAdapterPath(fullPath);
	}

	public void refreshElements(LogStack logStack, ArrayList<CtmElement> elements, ArrayList<CtmElement> autoSelect)
	{
		logStack.startMethod(this, "refreshElements()");
		
		boolean refreshActions = false;	// We'll refresh the View's actions if any of the changed elements are currently selected.
		
		List selectionBefore = ((StructuredSelection)getTreeViewer().getSelection()).toList();
		
		if (elements != null)
		{
			for (int i=0; i<elements.size(); i++)
			{
				CtmElement element = elements.get(i);
				
				if (element == visibleRoot)
				{
					// There is no tree node for the visibleRoot (should probably be called the invisible root),
					// but we still want to update its caches, so...
					if (element.hasChildren())
						element.getChildren();
					
					// Also, update the column title
					getTreeViewer().getTree().getColumn(0).setImage(element.getImage());
					getTreeViewer().getTree().getColumn(0).setText(element.getTypeLabel() + " - " + element.getTreeLabel());
					getTreeViewer().getTree().getColumn(0).setToolTipText(element.getTreeLabelPath());
				}
	
				if (!refreshActions && selectionBefore.contains(element))
					refreshActions = true;
				
				viewer.refresh(getVisibleAncestor(element), true);
			}
		}
		
		if (refreshActions && actionPlatform != null)
			actionPlatform.refreshActions(logStack);
		
		if (selectionDisplayer != null)
		{
			//
			// Because the visible ancestors of the specified elements are refreshed in the tree, then its possible
			// that the currently selected elements themselves might be refreshed out of existence (replaced with new
			// tree-items and model-elements but still representing the same logical entity). This happens, for example,
			// when a CtmRun element finishes initialisation at runtime.
			// 
			// We need to detect this and invoke the selectionDisplayer appropriately, so that it continues to display
			// the correct model-element.
			//
			// To detect this we just need to compare the selection after the refresh with the selection from before,
			// making sure to compare the elements as base objects (i.e. use == not .equals()).
			//
			boolean selectionChanged = false;
			List selectionAfter = ((StructuredSelection)getTreeViewer().getSelection()).toList();
			if (!(selectionChanged = selectionAfter.size() != selectionBefore.size()))
				for (int i=0; i<selectionAfter.size() && !selectionChanged; i++)
					selectionChanged = selectionAfter.get(i) != selectionBefore.get(i);
			
			if (!selectionChanged && autoSelect != null)
				for (int i=0; i<autoSelect.size() && !selectionChanged; i++)
					selectionChanged = selectionBefore.contains(autoSelect.get(i));

			if (selectionChanged)
			{
				selectionDisplayer.selectionHasChanged(logStack, getTreeViewer().getSelection());
				
				/*
				ControllersView view = ControllersTreeAction.getControllersView();
				if (view != null)
					view.doSelectionChange();
				*/
			}
			else
				selectionDisplayer.update();
		}
		
		logStack.finishMethod();
	}

	public CtmElement getVisibleAncestor(CtmElement node)
	{
		CtmElement visibleAncestor = node;

		if (((CtmControllers)element).getMinimalTree())	// In the case of a 'minimal' tree, We need to find an ancestral model element whose corresponding tree item actually exists, or use null to refresh the whole tree
			while(visibleAncestor != null && !visibleAncestor.isVisibleInMinimalTree())
				visibleAncestor = (CtmElement)visibleAncestor.getParent();
		
		return visibleAncestor;
	}
	
	/**
	 * We override getModifiedExpandedNodes() in superclass TreeAdapter in order to remove any hidden nodes
	 * from the user's preferred expansion paths. This is to make the expansion paths match the actual (visible) tree nodes. 
	 * 
	 * The ControllersTree generally manages and saves its expanded (and selected) node paths as full paths, i.e they always include any hidden nodes.

	 * Its only at the moment when the expansion paths are actually applied to the tree viewer that we must temporarily modify 
	 * the paths (by removing any hidden nodes). That's what overriding this method does.
	 */
	protected ArrayList<String> getEffectiveExpandedNodes()
	{
		ArrayList<String> expandedNodes = super.getEffectiveExpandedNodes();	// This gives us a copy of the TreeAdapter's expanded node paths - We can modify them, our modified node paths will be applied to the tree, and the original node paths will be unaffected.
		
		if (expandedNodes.size() > 0)
		{
			if (((CtmControllers)element).getMinimalTree())	// If the Controllers tree is in 'Minimal Tree' mode, then we need to remove any hidden nodes from the expansion paths (so they match the actual tree nodes in the tree viewer).
			{
				// Get list of hidden model elements
				ArrayList<CtmElement> hiddenElements = new ArrayList<CtmElement>();
				((CtmElement)element).getHiddenElements(hiddenElements);
				
				if (hiddenElements.size() > 0)
				{
					String hiddenPath, expandedPath;
					
					// Create a list of path strings corresponding to the list of hidden elements
					ArrayList<String> hiddenPaths = new ArrayList<String>();
					CtmElement modelElement;
					for (int i=0; i<hiddenElements.size(); i++)
						if ((modelElement = hiddenElements.get(i)).getParent() != null)	// Ignore the root (Controllers) node as it is not represented in the expansion paths.
							hiddenPaths.add(getTreeItemPath(modelElement));
					
					// Alphabetise the hidden path strings so we can process them in depth order 
					hiddenPaths = Utilities.sortAlphabetically(hiddenPaths);
					
					for (int i=hiddenPaths.size() - 1; i>=0; i--)	// We'll process the hidden paths in reverse order which means we start with the leaf-most nodes and work back up the tree
					{
						hiddenPath = hiddenPaths.get(i);
						
						// We compare each hiddenPath with each expandedPath, trimming the hiddenPath from the start of each matching expandedPath
						
						for (int j=0; j<expandedNodes.size(); j++)
						{
							expandedPath = expandedNodes.get(j);
							
							if (expandedPath.startsWith(hiddenPath + ITEM_LEVEL_SEPARATOR))
								expandedNodes.set(j, expandedPath.substring((hiddenPath + ITEM_LEVEL_SEPARATOR).length()));	// Trim the expandedPath
						}
					}
				}
			}
		}
		
		return expandedNodes;
	}

	public void createActions(LogStack logStack)
	{
		createActions(logStack, actionPlatform);
	}
	
	public void createActions(LogStack logStack, IActionPlatform platform)
	{
		// Note - we depend on this function only being called by a thread with exclusive access to Scapa API (e.g. one with the conch)
		
		if (platform != null)
		{
			IStructuredSelection selection = (IStructuredSelection)getViewer().getSelection();
			
			if (selection != null && selection.size() == 1)
			{
				try
				{
					ControlView controlView = (ControlView)platform.getWorkbenchPart();
					
					CtmElement dynamicActionsElement = ((CtmElement)selection.getFirstElement()).getDynamicActionsElement();
					
					if (dynamicActionsElement != null)
						dynamicActionsElement.createDynamicActions(logStack, controlView, this, platform);
				}
				catch(ClassCastException ignore){}
			}
		}
	}
	
	public String getSelectionDescription()
	{
		CtmElement selected = (CtmElement)((IStructuredSelection)getViewer().getSelection()).getFirstElement();
		
		if (selected == null)
			selected = getVisibleRoot();

		if (selected == null)
			if(((CtmControllers)element).getControllersCount() == 1)
				selected = ((CtmControllers)element).getControllers().get(0);
		
		return selected == null ? "" : selected.getTreeLabelPath();
	}
	
	public String getSelectionTypeLabel()
	{
		CtmElement selected = (CtmElement)((IStructuredSelection)getViewer().getSelection()).getFirstElement();
		
		if (selected == null)
			selected = getVisibleRoot();

		if (selected == null)
			if (((CtmControllers)element).getControllersCount() == 1)
				selected = ((CtmControllers)element).getControllers().get(0);

		return selected == null ? "" : selected.getTypeLabel();
	}
	
	public ArrayList<CtmElement> getAllDirtyCtmElements(boolean firstOnly)
	{
		ArrayList<CtmElement> dirtyElements = new ArrayList<CtmElement>(); 
		((CtmControllers)element).getDirtyElements(dirtyElements, firstOnly);
		
		return dirtyElements;
	}
	
	public void saveElements(ArrayList<CtmElement> dirtyElements)
	{
		for (int i=0; i<dirtyElements.size(); i++)
		{
			CtmElement dirtyElement = dirtyElements.get(i);
			
			try
			{
				if (dirtyElement instanceof ITestComponentWrapper)
				{
					if (((ITestComponentWrapper)dirtyElement).saveTestComponent())
						refresh(dirtyElement, false);
				}
				else if (dirtyElement instanceof CtmTest)
				{
					((CtmTest)dirtyElement).save();
					refresh(dirtyElement, false);
				}
 
				if (parentDirtiable != null)
					parentDirtiable.clearDirty();
			}
			catch (Exception e)
			{
				Debugger.showErrorDialog(getShell(), "Save Failed", "Save " + ((CtmElement)dirtyElement).getTypeLabel() + " '" + ((CtmElement)dirtyElement).getTreeLabel() + "' Failed", e);	//MessageDialog.openError(getShell(), "Save " + ((CtmElement)dirtyElement).getTypeLabel() + " '" + ((CtmElement)dirtyElement).getTreeLabel() + "' Failed", e.getClass().getName() + "\n\n" + e.getMessage());	
			}
		}
	}
	
	public CtmProjectTask [] getTestComponents(CtmTest test) throws ScapaJapiException
	{
		ArrayList<CtmProjectTask> testComponents = new ArrayList<CtmProjectTask>();
		
		getTestComponents(test.getCtmComponentMapping(), getTreeItemPath(test.getCtmProject().getTasksFolder()), testComponents);
			
		/*
		String path = (mapping.getMappedComponentIdsPath() + mapping.getMappedComponentId()).replaceAll("\\\\", ITEM_LEVEL_SEPARATOR);
		
		path = tasksFolderPath + ITEM_LEVEL_SEPARATOR + path;
		
		CtmProjectTask component = (CtmProjectTask)((CtmControllers)element).getModelElementFromTreeAdapterPath(path);
		
		testComponents.add(component);
		*/	
		
		return testComponents.toArray(new CtmProjectTask[testComponents.size()]);
	}
	
	private void getTestComponents(CtmComponentMapping mapping, String tasksFolderPath, ArrayList<CtmProjectTask> testComponents) throws ScapaJapiException
	{
		if (mapping != null && mapping.isMapped())
		{
			String path = tasksFolderPath + ITEM_LEVEL_SEPARATOR + (mapping.getMappedComponentIdsPath() + mapping.getMappedComponentId()).replaceAll("\\\\", ITEM_LEVEL_SEPARATOR);
			
			CtmElement modelElement = ((CtmControllers)element).getModelElementFromTreeAdapterPath(path);
			
			// NB - We don't mind if the Task's modelElement doesn't exist yet, i.e. modelElement could be null.
			// Since this call is part of checking for dirty Tasks before running a Test, if the Task's model element
			// doesn't exist (i.e.the tree has never been opened deep enough to reveal it) then it can't possibly be dirty.
			
			if (modelElement == null || modelElement instanceof CtmProjectTask)
			{
				testComponents.add((CtmProjectTask)modelElement);
			
				int childCount = mapping.getChildren().length;
				for (int i=0; i<childCount; i++)
					getTestComponents((CtmComponentMapping)mapping.getChildElement(i), tasksFolderPath, testComponents);
			}
			else
				throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "The model element for Component '" + path + "' is, unexpectedly, not an instance of " + CtmProjectTask.class.getSimpleName());
		}
	}
	
	public boolean handleShutdownRequested()
	{
		boolean cancelled = false;

		ArrayList<CtmElement> dirtyElements = getAllDirtyCtmElements(false);
		
		if (dirtyElements.size() > 0)
		{
			switch (YesNoCancel.open(viewer.getControl().getShell(), "Save Changes", "You have unsaved changes. Do you wish to save them?"))
			{
				case 0:	// Yes
					saveElements(dirtyElements);
					break;
				
				case 1:	// No
					break;

				case 2:	// Cancel
					cancelled = true;
					break;
			}
		}
		
		if (!cancelled)
			((CtmControllers)element).shutdown();

		return !cancelled;
	}

	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = (getUniqueSettingsId() == null ? new NullDialogSettings() : new ControllerTreeDialogSettings(this, getUniqueSettingsId()))) : settings;
	}
	
	class ControllerTreeDialogSettings extends ScapaDialogSettings
	{
		public ControllerTreeDialogSettings(IDialogSettingsProvider provider, String uniqueId) 
		{
			super(provider, uniqueId);
		}
		
		public void open()
		{
			IDialogSettings settings = new DialogSettings(getUniqueId());
			
			try
			{
				settings.load(getDialogSettingsFileName());
				provider.putDialogSettings(settings);
			}
			catch (FileNotFoundException fnf)
			{// If there is no settings file, we'll try adding localhost, with default port, as a controller...
				try
				{
					CtmController c = new CtmController((CtmControllers)element, "localhost", SCProtocol.SC_DEFAULT_PORT);
					//c.connect();
					((CtmControllers)element).addController(c);
					
					((CtmControllers)element).refreshTestControllers();
				}
				catch (Exception ignore){}
			}
			catch (Exception ignore){}
		}
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		((CtmControllers)element).setMinimalTree(ScapaDialogSettings.getBoolean(settings, MINIMAL_TREE, ((CtmControllers)element).getMinimalTree()));
		
		((CtmControllers)element).setAutoRefresh(ScapaDialogSettings.getBoolean(settings, AUTO_REFRESH, ((CtmControllers)element).getAutoRefresh()));
		
		//((CtmControllers)element).setUseAdvancedRunView(ScapaDialogSettings.getBoolean(settings, USE_ADV_RUN_VIEW, ((CtmControllers)element).getUseAdvancedRunView()));
		
		String [] specialFolderNames = settings.getArray(SPECIAL_FOLDERS);
		if (specialFolderNames != null)
			((CtmControllers)element).setSpecialFolderNames(settings.getArray(SPECIAL_FOLDERS));
		
		String [] controllersNodesStore = settings.getArray(CONTROLLERS);
		ArrayList<String> uniqueControllers = new ArrayList<String>();
		
		if (controllersNodesStore != null)
		{
			for (int i=0; i<controllersNodesStore.length; i++)
			{
				if (!uniqueControllers.contains(controllersNodesStore[i]))
				{
					uniqueControllers.add(controllersNodesStore[i]);
					
					HostPort hp = new HostPort(controllersNodesStore[i], SCProtocol.SC_DEFAULT_PORT);
				
					if (hp.validate() == null)
						if (!((CtmControllers)element).isConnected(hp.host, hp.port))
							((CtmControllers)element).addController(new CtmController((CtmControllers)element, hp.host, hp.port));
				}
			}
		}
		
		((CtmControllers)element).refreshTestControllers();
		
		((CtmControllers)element).setZoomee(ScapaDialogSettings.get(settings, ZOOMEE, ((CtmControllers)element).getZoomee()));
		
		super.putDialogSettings(settings);
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(MINIMAL_TREE, ((CtmControllers)element).getMinimalTree());
		
		settings.put(AUTO_REFRESH, ((CtmControllers)element).getAutoRefresh());
		
		//settings.put(USE_ADV_RUN_VIEW, ((CtmControllers)element).getUseAdvancedRunView());
		
		settings.put(SPECIAL_FOLDERS, ((CtmControllers)element).getSpecialFolderNames());
		
		ArrayList<CtmController> controllers = ((CtmControllers)element).getControllers();
		String [] controllerIDs = new String[controllers.size()];
		
		for (int i=0; i<controllers.size(); i++)
			controllerIDs[i] = controllers.get(i).getID();
		
		settings.put(CONTROLLERS,controllerIDs);
		
		settings.put(ZOOMEE, ((CtmControllers)element).getZoomee());
		
		super.getDialogSettings(settings);
	}
	
	protected String getItemBaseId(TreeItem item)
	{
		return item.getData() == null ? super.getItemBaseId(item) : ((CtmElement)item.getData()).getName();
	}
	
	/*
	 * We override the getTreeItemPath method so that we use the model, rather than the tree items themselves, to form the path
	 * 
	 * This is because certain tree items may be not displayed on the tree when the user preference is for a 'minimal' tree, but we still want to use the full path
	 * to store user preferences for expanded and selected tree items.
	 */
	protected String getTreeItemPath(TreeItem item)
	{
		return getTreeItemPath((CtmElement)item.getData());
	}

	private String getTreeItemPath(CtmElement element)
	{
		CtmElement parent = (CtmElement)element.getParent();
		
		StringBuffer buffer = new StringBuffer(getItemId(element.getName(), 0));
		
		while (parent != null && !(parent instanceof CtmControllers))
		{
			CtmElement grandParent = (CtmElement)parent.getParent();
			
			buffer.insert(0, getItemId(parent.getName(), 0) + ITEM_LEVEL_SEPARATOR);

			parent = grandParent;
		}
		
		return buffer.toString();
	}

	/*
	 * We override the getModelElement method so that we use the model, rather than the tree items themselves, to identify the model element from the path
	 * 
	 * This is because certain tree items may be not displayed on the tree when the user preference is for a 'minimal' tree, but we still use the full path
	 * to store user preferences for expanded and selected tree items.
	 */
	protected Object getModelElement(TreeItem [] items, String id)
	{
		return ((CtmControllers)element).getModelElementFromTreeAdapterPath(id);
	}
	
	public String getZoomee()
	{
		String zoomee = getSelectedElementId();
		return zoomee == null ? "" : zoomee;
	}
}
