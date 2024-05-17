package com.scapatech.testeditor.widgets.controllers.actions;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllerSpecialFolder;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectResultsRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTasksRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTestsRootFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectUserFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.utils.logger.LogStack;

public class DeleteAction extends EditorAction
{
	public boolean blocks(IEdit editor)
	{
		return !editor.enableDelete();
	}
	
	public boolean enabled(ControllersTree controllersTree)
	{
		CtmElement selected = getSingleSelected(controllersTree);
		CtmElement visibleRoot = controllersTree.getVisibleRoot();
		
		if (selected != null && visibleRoot != null && selected == visibleRoot)
			return false;
		else
			return super.enabled(controllersTree);
	}
	
	public boolean applies(CtmElement element)
	{
		// Nearly every node in the Controllers tree represents something which can be deleted - with only a few of exceptions...
		return element instanceof CtmControllerSpecialFolder || element instanceof CtmProjectTestsRootFolder || element instanceof CtmProjectTasksRootFolder  || element instanceof CtmProjectResultsRootFolder ? false : true;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception
	{
		//String methodDesc = getClass().getSimpleName() + "(" + commandName + ").run";
		
		if (activeEditor != null)
			activeEditor.doDelete();
		else
		{
			ArrayList<CtmElement> selection = getSelectedDeleteableElements(controllersTree);
			
			if (selection != null && selection.size() > 0)
			{
				boolean resolved = selection.size() < ((IStructuredSelection)controllersTree.getViewer().getSelection()).size();
				
				int controllerCount = 0;
				int projectCount = 0;
				int testCount = 0;
				int stppdbCount = 0;
				int runCount = 0;
				int taskCount = 0;
				int folderCount = 0;
				int childCount = 0;
				
				for (int i=0; i<selection.size(); i++)
				{
					CtmElement element = selection.get(i);
					
					try
					{
						if (element instanceof CtmController)
							controllerCount++;
						else if (element instanceof CtmProject && ((CtmProject)element).hasNonFolderDescendants()) //(((CtmProject)element).testsFolder.hasChildren() || ((CtmProject)element).workflowsFolder.hasChildren() || ((CtmProject)element).scenariosFolder.hasChildren()))
							projectCount++;
						else if (element instanceof CtmProjectUserFolder && ((CtmProjectUserFolder)element).hasChildren())
							childCount++;
						//else if (element instanceof CtmTest && ((CtmTest)element).hasChildren())	// Tests no longer have children
						//	testCount++;
						else if (element instanceof CtmStppdb)
							stppdbCount++;
						else if (element instanceof CtmRun)
							runCount++;
						else if (element instanceof CtmProjectTask && ((CtmProjectTask)element).getLatestMappingCount() > 0)
							taskCount++;
						else if (element instanceof CtmFolder && ((CtmFolder)element).hasChildren())
							folderCount++;
					}
					catch (ScapaJapiException e)
					{
						e.printStackTrace();
					}
				}
				
				String controllerMsg = null;
				String projectMsg = null;
				String taskFolderMsg = null;
				String resultsFolderMsg = null;
				String testsFolderMsg = null;
				
				String testMsg = null;
				String stppdbMsg = null;
				String runMsg = null;
				String taskMsg = null;
				String folderMsg = null;
				
				Hashtable<CtmProject, ArrayList<String>> referencingTests = new Hashtable<CtmProject, ArrayList<String>>();
				
				for (int i=0; i<selection.size(); i++)
				{
					CtmElement element = selection.get(i);
					
					if (element instanceof CtmController)
					{
						if (controllerMsg == null)
							controllerMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + controllerCount + " " + element.getTypeLabel() + (controllerCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " just means disconnecting from its associated Scapa Controller service - Nothing is actually deleted." + (selection.size() > controllerCount ? " Note: Controller disconnections will happen last; after any selected sub-elements (Tests, Workflows, etc) have been deleted." : "") + "\n\n"; 
					}
					else if (element instanceof CtmProjectTasksFolder && childCount > 0)
					{
						if (taskFolderMsg == null)
							taskFolderMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + childCount + " non-empty " + element.getTypeLabel() + (childCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting everything it contains; all it's Components and sub-folders.\n\n"; 
					}
					else if (element instanceof CtmProjectResultsFolder && childCount > 0)
					{
						if (resultsFolderMsg == null)
							resultsFolderMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + childCount + " non-empty " + element.getTypeLabel() + (childCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting everything it contains; all it's Results-Databases and sub-folders.\n\n"; 
					}
					else if (element instanceof CtmProjectTestsFolder && childCount > 0)
					{
						if (testsFolderMsg == null)
							testsFolderMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + childCount + " non-empty " + element.getTypeLabel() + (childCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting everything it contains; all it's Tests and sub-folders.\n\n"; 
					}
					else if (element instanceof CtmProject && projectCount > 0)
					{
						if (projectMsg == null)
							projectMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + projectCount + " non-empty " + element.getTypeLabel() + (projectCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting everything it contains; all its Tests, Components, and Results-Databases.\n\n"; 
					}
					else if (element instanceof CtmTest && testCount > 0)	// Should never happen. Tests no longer contain Snapshots.
					{
						if (testMsg == null)
							testMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + testCount + " " + element.getTypeLabel() + (testCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting all its associated Snapshots, and all their associated results databases.\n\n"; 
					}
					else if (element instanceof CtmStppdb && stppdbCount > 0)
					{
						if (stppdbMsg == null)
							stppdbMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + stppdbCount + " " + element.getTypeLabel() + (stppdbCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means completely deleting the database file and therefore all the test run results data it contains.\n\n"; 
					}
					else if (element instanceof CtmRun && runCount > 0)
					{
						if (runMsg == null)
							runMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + runCount + " " + element.getTypeLabel() + (runCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting all its associated results data.\n\n"; 
					}
					else if (element instanceof CtmProjectTask && taskCount > 0)
					{
						if (taskMsg == null)
							taskMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + taskCount + " Component" + (taskCount>1?"s":"")  + " that " + (taskCount>1?"are":"is")  + " referenced by one-or-more Tests in the same Project. " : "") + "Deleting a Component means also deleting all references to it from within any Tests in the Project.\n\n";
						
						CtmProject project = ((CtmProjectTask)element).getCtmProject();
						
						ArrayList<String> testIds = referencingTests.get(project);
						if (testIds == null)
							referencingTests.put(project, testIds = new ArrayList<String>());
						
						String [] mappingTests = element.getScapaJapiController().projectGetComponentMappingTests(project.getName(), element.getName());
						
						if (mappingTests.length > 0)
							for (int j=0; j<mappingTests.length; j++)
								if (!testIds.contains(mappingTests[j]))
									testIds.add(mappingTests[j]);
					}
					else if (element instanceof CtmFolder && folderCount > 0)
					{
						if (folderMsg == null)
							folderMsg = (selection.size() > 1 ? (resolved?"Resolved s":"S") + "election includes " + folderCount + " non-empty " + element.getTypeLabel() + (folderCount>1?"s":"")  + ". " : "") + "Deleting a " + element.getTypeLabel() + " means also deleting all its contents; all its files and sub-folders.\n\n"; 
					}
				}
				
				if (taskMsg != null && referencingTests.size() > 0)
				{
					StringBuffer refTstsMsg = new StringBuffer();
					
					boolean showProjects = referencingTests.size() > 1;
					
					Enumeration<CtmProject> projects = referencingTests.keys();
					
					while(projects.hasMoreElements())
					{
						CtmProject project = projects.nextElement();
						
						ArrayList<String> testIds = referencingTests.get(project);
						
						refTstsMsg.append("Referenced by" + (showProjects?(" " + project.getPresentationName()):"") +         " Test" + (testIds.size() > 1 ? "s": "") + " - ");
						
						ScapaJapiController cntrlr = project.getScapaJapiController();
						
						for (int i=0; i<testIds.size(); i++)
							refTstsMsg.append((i==0?"":", ") + cntrlr.projectGetTestName(project.getName(), testIds.get(i)));
						
						refTstsMsg.append("\n\n");
					}
					
					taskMsg += refTstsMsg.toString();
				}
				
				String title = "Delete " + (selection.size() == 1 ? (((CtmElement)selection.get(0)).getTypeLabel() + " '" + ((CtmElement)selection.get(0)).getTreeLabel() + "'") : "Multiple Items");
				
				boolean carryOn = true;
				
				if (activeEditor == null)
				{
					StringBuffer msg = new StringBuffer();
		
					if (testMsg != null)
						msg.append(testMsg);
					if (stppdbMsg != null)
						msg.append(stppdbMsg);
					if (runMsg != null)
						msg.append(runMsg);
					if (taskMsg != null)
						msg.append(taskMsg);
					if (projectMsg != null)
						msg.append(projectMsg);
					if (folderMsg != null)
						msg.append(folderMsg);
					if (taskFolderMsg != null)
						msg.append(taskFolderMsg);
					if (resultsFolderMsg != null)
						msg.append(resultsFolderMsg);
					if (testsFolderMsg != null)
						msg.append(testsFolderMsg);
					if (controllerMsg != null)
						msg.append(controllerMsg);
		
					msg.append((msg.length() == 0 ? "" : "\n\n") + "Operation cannot be undone. Are you sure?");
					
					carryOn = MessageDialog.openConfirm(controllersTree.getShell(), title, msg.toString());
				}
				
				if (carryOn)
				{
					boolean fullRefresh = false;
					ArrayList<CtmElement> nodesToRefresh = new ArrayList<CtmElement>();
					
					for (int i=0; i<selection.size(); i++)
					{
						CtmElement element = selection.get(i);
						
						if (!(element instanceof CtmController || element instanceof CtmControllerSpecialFolder))
						{
							if (nodesToRefresh.contains(element))
								nodesToRefresh.remove(element);
							
							if (!nodesToRefresh.contains(element.getParent()))
								nodesToRefresh.add((CtmElement)element.getParent());
	
							try
							{
								if (element instanceof IDirtiable)
									((IDirtiable)element).clearDirty();	// Dirty elements don't get deleted.  
									
								if (element instanceof CtmProject)
									element.getScapaJapiController().deleteProject(((CtmProject)element).getSpecialFolderRelativePath());
								else if (element instanceof CtmProjectTasksFolder)
									element.getScapaJapiController().projectDeleteComponentsFolder(((CtmProjectTasksFolder)element).getCtmProject().getName(), ((CtmProjectTasksFolder)element).getName());
								else if (element instanceof CtmProjectResultsFolder)
									element.getScapaJapiController().projectDeleteResultsFolder(((CtmProjectResultsFolder)element).getCtmProject().getName(), ((CtmProjectResultsFolder)element).getName());
								else if (element instanceof CtmProjectTestsFolder)
									element.getScapaJapiController().projectDeleteTestsFolder(((CtmProjectTestsFolder)element).getCtmProject().getName(), ((CtmProjectTestsFolder)element).getName());
								else if (element instanceof CtmTest)
									element.getScapaJapiController().projectDeleteTest(((CtmTest)element).getCtmProject().getName(), ((CtmTest)element).getName());
								else if (element instanceof CtmResultsDb)
									element.getScapaJapiController().projectDeleteResultsDb(((CtmResultsDb)element).getCtmProject().getName(), ((CtmResultsDb)element).getName());
								else if (element instanceof CtmResultsDbSnapshot)
									element.getScapaJapiController().projectDeleteResultsDbSnapshot(((CtmResultsDbSnapshot)element).getCtmProject().getName(), ((CtmResultsDbSnapshot)element).getCtmResultsDb().getName(), ((CtmResultsDbSnapshot)element).getName(), true);
								else if (element instanceof CtmResultsDbRun)
									element.getScapaJapiController().projectDeleteResultsDbRun(((CtmResultsDbRun)element).getCtmProject().getName(), ((CtmResultsDbRun)element).getCtmResultsDb().getName(), ((CtmResultsDbRun)element).getName());
								else if (element instanceof CtmComponent)
									element.getScapaJapiController().projectDeleteComponent(((CtmComponent)element).getCtmProject().getName(), ((CtmComponent)element).getName());
								else if (element instanceof CtmFolder)
									element.getScapaJapiController().deleteFolder(element.getControllerWorkspaceRelativePath());
								else if (element instanceof CtmStppdb)
									element.getScapaJapiController().deleteResult(((CtmStppdb)element).getName());
								
								controllersTree.removeFromExpanded(element, true);
								
								controllersTree.removeFromCache(element);
								
								try
								{
									element.deleteSettingsLocation();
								}
								catch (Exception e)
								{
									//MessageDialog.openWarning(viewer.getControl().getShell(), "Rename " + selected.getTypeLabel() + " '" + selected.getTreeLabel() + "' Succeeded", "The user interface preferences associated with " + selected.getTypeLabel() + " '" + selected.getTreeLabel() + "' were lost because their location could not be modified.\n\n" + e.getClass().getName() + "\n" + e.getMessage());
								}
								
							}
							catch (Exception e)
							{
								Debugger.showErrorDialog(controllersTree.getShell(), title, null, e); //MessageDialog.openError(controllersTree.getShell(), title, e.getClass().getName() + "\n\n" + e.getMessage());
							}
						}
					}
					
					for (int i=0; i<selection.size(); i++)
					{
						CtmElement element = selection.get(i);
						
						if (element instanceof CtmController)
						{
							element.getCtmControllers().removeController((CtmController)element);
							
							controllersTree.removeFromCache(element);
							
							fullRefresh = true;
						}
					}
					
					for (int i=0; i<nodesToRefresh.size(); i++)
					{	
						try
						{
							CtmElement refreshNode = nodesToRefresh.get(i);
							refreshNode.scan(refreshNode.getScapaJapiController(), null, false, null, null, null);
							controllersTree.getViewer().refresh(controllersTree.getVisibleAncestor(refreshNode), false);
						}
						catch (Exception e)
						{
							e.printStackTrace();
						}
					}
					
					if (fullRefresh)
						controllersTree.getViewer().refresh();
					
					postActionSelection = controllersTree.getViewer().getSelection();
					if (postActionSelection.isEmpty())
					{
						CtmElement visibleRoot = controllersTree.getVisibleRoot();
						if (visibleRoot != null)
							postActionSelection = new StructuredSelection(visibleRoot);
					}
				}
			}
		}
	}
	
	private ArrayList<CtmElement> getSelectedDeleteableElements(ControllersTree controllersTree)
	{
		boolean stop = false;

		ArrayList<CtmElement> selectedElements = new ArrayList<CtmElement>();
		ArrayList<CtmElement> deleteableSelectedElements = new ArrayList<CtmElement>();
		ArrayList<CtmController> deleteableSelectedControllers = new ArrayList<CtmController>();
		
		Iterator<?> selection = ((IStructuredSelection)controllersTree.getViewer().getSelection()).iterator();
		
		while (selection.hasNext() && !stop)
		{
			CtmElement element = (CtmElement)selection.next();
			
			if ((stop = element instanceof CtmControllerSpecialFolder))
				selectedElements.clear();
			else if (element instanceof CtmController)
				deleteableSelectedControllers.add((CtmController)element);
			else
				selectedElements.add(element);
		}
		
		if (!stop)
		{
			for (int i=0; i<selectedElements.size(); i++)
				if (!selectedElements.get(i).selectionContainsAncestor(selectedElements))
					deleteableSelectedElements.add(selectedElements.get(i));
		
			for (int i=0; i<deleteableSelectedControllers.size(); i++)
				deleteableSelectedElements.add(deleteableSelectedControllers.get(i));
		}
		
		return deleteableSelectedElements;
	}
}
