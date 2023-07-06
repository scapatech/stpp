package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;

import org.eclipse.jface.action.MenuManager;
import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.MediatorsCache;
import com.scapatech.testeditor.widgets.controllers.actions.MediationAction;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.ICtmProjectProvider;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.views.control.IActionPlatform;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.logger.LogStack;

public abstract class CtmComponent extends CtmElement implements ITestComponentWrapper, IDirtiable
{
	protected TEMTestComponent testComponent;
	String digestCache = "";
	//int hintCache = -1;
	int deprecatedCache = 0;
	String [] placeholdersCache = new String[0];
	boolean dirty;
	boolean modified;
	
	public CtmComponent(IUITreeElement parent, String name) throws ScapaJapiException
	{
		super(parent, name);
		
		refreshPresentationName();
	}
	
	public void refreshPresentationName() throws ScapaJapiException
	{
		refreshPresentation(getScapaJapiController());
	}
	
	public void refreshPresentation(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		presentationName = getLatestName(cntrlr);
		//hintCache = getLatestHint(cntrlr);
		deprecatedCache = getLatestDeprecated(cntrlr);
		placeholdersCache = getLatestPlaceholders(cntrlr);
	}

	public String getDescription()
	{
		try
		{
			return getLatestDescription(getScapaJapiController());
		}
		catch (ScapaJapiException e)
		{
			return super.getDescription();
		}
	}
	
	public String getTreeLabel()
	{
		return (isDirty() ? "*":"") + (getCtmControllers().getShowIds() ? (getName() + " - ") : "") +  super.getTreeLabel();
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(getImage(placeholdersCache.length > 0, deprecatedCache));
	}
	
	public static String getImage(boolean workflow, int deprecated)
	{
		if (workflow)
			return deprecated == 0 ? TestEditorImageManager.IMG_WORKFLOW : deprecated == 1 ? TestEditorImageManager.IMG_WORKFLOW_WARNING : TestEditorImageManager.IMG_WORKFLOW_ERROR;
		else
			return deprecated == 0 ? TestEditorImageManager.IMG_COMPONENT : deprecated == 1 ? TestEditorImageManager.IMG_COMPONENT_WARNING : TestEditorImageManager.IMG_COMPONENT_ERROR;
	}
	
	public CtmProject getCtmProject()
	{
		try
		{
			return ((ICtmProjectProvider)getParent()).getCtmProject();
		}
		catch (ClassCastException e){}
		
		return null;
	}
	
	public String getDigest()
	{
		return digestCache;
	}
	
	public int getHint()
	{
		return testComponent == null ? 0 : testComponent.getEditorHint();
	}
	
	public void markModified()
	{
		modified = true;
	}
	
	public boolean isModified()
	{
		if (modified)
		{
			modified = false;
			return true;
		}
		return false;
	}
	
	public int getLatestMappingCount() throws ScapaJapiException
	{
		return getScapaJapiController().projectGetComponentMappingCount(getCtmProject().getName(), getName());
	}
	
	public TEMTestComponent getTestComponent(ScapaJapiController cntrlr) throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException 
	{
		if (!(isDirty() && testComponent != null))
		{
			String tmp = null;
			
			if (testComponent != null)
			{
				tmp = getLatestBehaviourDigest(cntrlr);
				
				if (!tmp.equals(digestCache))
				{
					testComponent = null;
					digestCache = tmp;
				}
			}
			
			if (testComponent == null)
			{
				testComponent = TEMTestComponent.constructFromTask(getLatestBehaviour(cntrlr));
				refreshPresentation(cntrlr);
			}
			
			testComponent.setUniqueName(getTypeLabel() + "-" + getPresentationName());
			//testComponent.setDescription(getDescription());
		}
		
		return testComponent;
	}

	public boolean saveTestComponent() throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException
	{
		boolean saved = false;

		if (testComponent != null)
		{	
			setBehaviour(new DocumentHelper().convertDocumentToStringNoDTD(testComponent.getDomElement().getOwnerDocument()));
			
			/*
			String tmp = testComponent.getName();
			if (!tmp.equals(presentationName))
				setName(tmp);
			
			tmp = testComponent.getDescription();
			setDescription(tmp == null ? "" : tmp);
			*/
			
			refreshPresentationName();
			
			clearDirty();
			
			saved = true;
		}
		
		return saved;
	}

	public void markDirty()
	{
		dirty = true;
	}

	public void clearDirty()
	{
		dirty = false;
	}

	public boolean isDirty()
	{
		return dirty;
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		if (!isDirty())
		{
			boolean changed = false;
			
			if (!Utilities.isBlank(digestCache))
			{
				String latestDigest = getLatestBehaviourDigest(cntrlr);
				
				if (changed = !latestDigest.equals(digestCache))
					refreshPresentation(cntrlr);
			}
			
			handleScanChange(cntrlr, changed, false, changedNodes, fullScan, pollee, null, autoSelect);
		}
	}

	public CtmElement getDynamicActionsElement()
	{
		return this;
	}
	
	public void createDynamicActions(LogStack logStack, ControlView controlView, ControllersTree controllersTree, IActionPlatform platform)
	{
		super.createDynamicActions(logStack, controlView, controllersTree, platform);
		
		try
		{
			if (testComponent != null)
			{
				MediatorsCache mediatorsCache = getCtmController().getMediators();
				
				String connectorId = testComponent.getApplicationName();
				
				String [] collators = mediatorsCache.getCollators(connectorId);
				
				if (collators.length > 0)
				{
					MenuManager collateMenu = new MenuManager("Collate", "com.scapatech.collate");
					
					for (int i=0; i<collators.length; i++)
					{
						String collatorId = collators[i];
						String collatorName = mediatorsCache.getCollatorName(connectorId, collatorId);
						String collatorDesc = mediatorsCache.getCollatorDesc(connectorId, collatorId);
						
						collateMenu.add(new MediationAction(controlView, controllersTree, this, collatorId, collatorName, collatorDesc));
					}
						
					platform.createItem(collateMenu, false, true, IActionPlatform.GROUP_TOOLS);
				}
				
				String [] mediators = mediatorsCache.getMediators(connectorId);
				
				if (mediators.length > 0)
				{
					MenuManager mediateMenu = new MenuManager("Mediate", "com.scapatech.mediate");
					
					for (int i=0; i<mediators.length; i++)
					{
						String mediatorId = mediators[i];
						String mediatorName = mediatorsCache.getMediatorName(connectorId, mediatorId);
						String mediatorDesc = mediatorsCache.getMediatorDesc(connectorId, mediatorId);
						
						mediateMenu.add(new MediationAction(controlView, controllersTree, this, mediatorId, mediatorName, mediatorDesc));
					}
						
					platform.createItem(mediateMenu, false, true, IActionPlatform.GROUP_TOOLS);
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	protected String getLatestName(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentName(getCtmProject().getName(), getName());
	}
	
	protected void setName(String name) throws ScapaJapiException
	{
		getScapaJapiController().projectSetComponentName(getCtmProject().getName(), getName(), name);
	}

	protected String getLatestDescription(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentDescription(getCtmProject().getName(), getName());
	}
	
	protected void setDescription(String description) throws ScapaJapiException
	{
		getScapaJapiController().projectSetComponentDescription(getCtmProject().getName(), getName(), description);
	}

	protected String getLatestBehaviour(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentBehaviour(getCtmProject().getName(), getName());
	}
	
	protected void setBehaviour(String behaviour) throws ScapaJapiException
	{
		getScapaJapiController().projectSetComponentBehaviour(getCtmProject().getName(), getName(), behaviour);
	}
	
	protected String getLatestBehaviourDigest(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentBehaviourDigest(getCtmProject().getName(), getName());
	}
	
	protected int getLatestHint(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentHint(getCtmProject().getName(), getName());
	}

	protected int getLatestDeprecated(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetComponentDeprecated(getCtmProject().getName(), getName());
	}

	protected String [] getLatestPlaceholders(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetWorkflowPlaceholderNames(getCtmProject().getName(), getName());
	}
}
