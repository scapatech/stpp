package com.scapatech.testeditor.widgets.controllers.actions;

import java.io.File;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.SelectionDialog;
import com.scapatech.testeditor.widgets.controllers.SelectionTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.CtmPoller;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProjectTask;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class RunTestAction extends ControllersTreeAction
{
	public boolean applies(CtmElement element)
	{
		return (element instanceof CtmTest /*&& !((CtmTest)element).isDirty()*/) || element instanceof CtmResultsDbSnapshot;
	}
	
	public boolean supportsMultiple()
	{
		return false;
	}
	
	public boolean requiresConch()
	{
		return true;
	}
	
	public boolean pauseAutoRefresh()
	{
		return true;
	}
	
	public void run(LogStack logStack, String commandName, ControllersTree controllersTree) throws Exception 
	{
		ArrayList<CtmElement> as = getApplicableSelection(controllersTree);
		
		for (int i=0; i<as.size(); i++)
		{
			CtmElement runnable = as.get(i);
			int testControllerPort = 0;
			
			if (runnable instanceof CtmTest)
			{
				CtmTest test = (CtmTest)runnable;
				boolean continuey = true;
				
				if (continuey)
				{
					// First we need to check if the Test or any of the Tasks it references need to be saved
					
					CtmProjectTask [] allTestComponents = controllersTree.getTestComponents(test);
					ArrayList<CtmProjectTask> dirtyTestComponents = new ArrayList<CtmProjectTask>();
					
					for (int j=0; j<allTestComponents.length; j++)
						if (allTestComponents[j] != null && allTestComponents[j].isDirty())
							dirtyTestComponents.add(allTestComponents[j]);
	
					if (dirtyTestComponents.size() > 0 || test.isDirty())
					{
						StringBuffer msg = new StringBuffer("Unsaved changes");
						
						if (test.isDirty())
						{
							msg.append(" to the Test");
							
							if (dirtyTestComponents.size() > 0)
								msg.append(", as well as");
						}
						
						if (dirtyTestComponents.size() > 0)
						{
							msg.append(" to mapped Component" + (dirtyTestComponents.size() > 1 ? "s":""));
							
							for (int j=0; j<dirtyTestComponents.size(); j++)
								msg.append((j==0?"":(j==dirtyTestComponents.size()-1?" and":",")) + " '" + dirtyTestComponents.get(j).getPresentationName() + "'");
						}
						
						msg.append(" will be saved before the Test is run.\n\nContinue?");
						
						if ((continuey = MessageDialog.openConfirm(controllersTree.getShell(), commandName, msg.toString())))
						{
							if (test.isDirty())
							{
								test.save();
								controllersTree.refresh(test, false);
							}
							
							for (int j=0; j<dirtyTestComponents.size(); j++)
							{
								dirtyTestComponents.get(j).save();
								controllersTree.refresh(dirtyTestComponents.get(j), false);
							}
						}
					}
	
					if (continuey)
					{
						String mappingsRequiredDesc = null;
						
						if (!test.getCtmComponentMapping().isMapped())
							mappingsRequiredDesc = "The Test's 'Main' (root) placeholder";
						else if (!test.getCtmComponentMapping().isMappedFully())
							mappingsRequiredDesc = "All Workflow Component placeholders";
						
						if (mappingsRequiredDesc == null)
						{
							String rdb = test.getResultsDb();
							if (Utilities.isBlank(rdb))
							{
								SelectionDialog dialog = new SelectionDialog(controllersTree.getShell(), test.getCtmProject(), SelectionTree.TYPE_RESULTS, SelectionTree.MODE_OBJECT_ONLY, true);
								dialog.open();
								if (dialog.getReturnCode() == SelectionDialog.OK)
								{
									test.setResultsDb(rdb = dialog.getSelectedObjectId());
									test.save();
								}
								else
									continuey = false;
							}
	
							if (continuey)
							{
								ScapaJapiController cntrlr = test.getScapaJapiController();
								CtmProject prj = test.getCtmProject();
								
								// Run the Test
								String runGuid = cntrlr.projectRunTest(prj.getName(), test.getName());
								
								// The test should now be running. We just have to work out where, so we can auto-select the new Run node in the Controller's tree.
								
								String resultsDbId = cntrlr.projectGetTestResultsDb(prj.getName(), test.getName());
								String dbPath = cntrlr.getWorkspace() + File.separator + prj.getControllerWorkspaceRelativePath() + File.separator + resultsDbId;
								
								// The newSelectionPath is a UI node path, relative to the Project's root Results folder.
								StringBuffer newSelectionPath = new StringBuffer(resultsDbId);
								
								String folderId = cntrlr.projectGetResultsDbFolder(prj.getName(), resultsDbId);
								while (!Utilities.isBlank(folderId))
								{
									newSelectionPath.insert(0,  folderId + ControllersTree.ITEM_LEVEL_SEPARATOR);
									folderId = cntrlr.projectGetResultsFolderFolder(prj.getName(), folderId);
								}
			
								// There's no api yet to get the SnapshotId of a Run, so...	
								ScapaJapiDatabaseConnection db = null;
								ScapaJapiDatabaseQueryResult q = null;
								try
								{
									db = cntrlr.stppdbFileDatabaseConnect(dbPath);
									q = db.query("SELECT SnapshotId, TestControllerPort FROM Runs WHERE RunGuid=" + runGuid, false);
									String snapshotId = q.getCellValueWithDefault(0, 0, true, "");
									
									try {testControllerPort = Integer.parseInt(q.getCellValueWithDefault(0, 1, true, "0"));}catch(NumberFormatException ignore) {}

									if (!Utilities.isBlank(snapshotId))
										newSelectionPath.append(ControllersTree.ITEM_LEVEL_SEPARATOR + snapshotId);
								}
								catch(ScapaJapiException e){}
								CtmRun.destroyQueryResult(logStack.methodDesc(), q);
								CtmRun.destroyDatabaseConnection(logStack.methodDesc(), db);
								
								newSelectionPath.append(ControllersTree.ITEM_LEVEL_SEPARATOR + runGuid);
								
								// legacy stuff
								//if (!test.getResultsMode().equalsIgnoreCase(SCProjectsHelper.TEST_STPPDB_TLA))
								//	newSelectionPath.append(test.getScapaJapiController().projectTakeTestSnapshot(test.getCtmProject().getName(), test.getName()) + ControllersTree.ITEM_LEVEL_SEPARATOR);
								
								postActionSelectionParent = test.getCtmProject().getResultsFolder();
								postActionSelectionId = new String[]{newSelectionPath.toString()};
								postActionSelectionExpanded = true;
								postActionSelectionFullScan = true;
							}
						}
						else
							MessageDialog.openInformation(controllersTree.getShell(), "Cannot Run Test '" + test.getPresentationName() + "'", "Test Definition Incomplete.\n\n" + mappingsRequiredDesc + " must be assigned a Component before the Test can be run.");
					}
				}
			}
			else if (runnable instanceof CtmResultsDbSnapshot)
			{
				CtmResultsDbSnapshot rdb = (CtmResultsDbSnapshot)runnable;
				ScapaJapiController cntrlr = rdb.getScapaJapiController();

				String runGuid = cntrlr.projectRunResultsDbSnapshot(rdb.getCtmProject().getName(), rdb.getCtmResultsDb().getName(), rdb.getName());

				ScapaJapiDatabaseQueryResult q = null;
				try
				{
					q = rdb.getDatabase(cntrlr).query("SELECT TestControllerPort FROM Runs WHERE RunGuid=" + runGuid, false);
					try {testControllerPort = Integer.parseInt(q.getCellValueWithDefault(0, 0, true, "0"));}catch(NumberFormatException ignore) {}
				}
				catch(ScapaJapiException e){}
				CtmRun.destroyQueryResult(logStack.methodDesc(), q);
				
				postActionSelectionParent = rdb;
				postActionSelectionId = new String[]{runGuid};
				postActionSelectionExpanded = true;
				postActionSelectionFullScan = false;
			}
			
			if (testControllerPort > 0)
				runnable.getCtmController().getCtmTestControllers().getCtmTestController(testControllerPort, true, false);	// Force-refresh our running-tests model
		}
	}
}
