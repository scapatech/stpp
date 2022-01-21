package com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelperException;

public class CtmResultsDbBehaviourMapping extends CtmElement implements ITestComponentWrapper
{
	public static final String NONE = TestEditorPlugin.getString("GENERIC_TYPE_NONE");
	
	String behaviourMappingId = "";
	int index = 0;
	String placeholderName = NONE;
	String behaviourId = "";
	int behaviourDeprecated = 0;
	String behaviourName = NONE;
	String behaviourDescription = "";
	String behaviourType = null;
	String [] placeholderNames = new String[0];
	TEMTestComponent testComponent = null;
	int hint = -1;
	String description = null;

	public CtmResultsDbBehaviourMapping(CtmElement parent, String name)
	{
		super(parent, name);
	}
	
	public CtmResultsDbBehaviourMapping(CtmResultsDbBehaviourMapping parent, String placeholderName, int index) throws ScapaJapiException
	{
		this(parent, placeholderName);
		this.index = index;
		
		String parentMappingId = ((CtmResultsDbBehaviourMapping)getParent()).getBehaviourMappingId();
		
		if (isValid(parentMappingId))
			setBehaviourMappingId(getScapaJapiController().projectGetResultsDbPlaceholderMapping(getCtmProject().getName(), getCtmResultsDb().getName(), parentMappingId, placeholderName));
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(CtmComponent.getImage(placeholderNames.length > 0, behaviourDeprecated));
	}
	
	public void setBehaviourMappingId(String behaviourMappingId) throws ScapaJapiException
	{
		this.behaviourMappingId = behaviourMappingId;

		if (isValid(behaviourMappingId))
		{
			setMappedBehaviourId(getScapaJapiController().projectGetResultsDbMappedBehaviour(getCtmProject().getName(), getCtmResultsDb().getName(), behaviourMappingId));
			
			placeholderNames = getScapaJapiController().projectGetResultsDbMappingPlaceholders(getCtmProject().getName(), getCtmResultsDb().getName(), behaviourMappingId);
		}
	}
	
	public void setMappedBehaviourId(String behaviourId) throws ScapaJapiException
	{
		if ((isValid(behaviourId) && isValid(this.behaviourId) && !behaviourId.equals(this.behaviourId)) || (isValid(behaviourId) && !isValid(this.behaviourId)) || (!isValid(behaviourId) && isValid(this.behaviourId)))
		{
			ScapaJapiController cntrlr = getScapaJapiController();
			String projectName = getCtmProject().getName();
			String resultsDbId = getCtmResultsDb().getName();
			
			this.behaviourId = behaviourId;
			
			placeholderName = getParent() instanceof CtmResultsDbBehaviourMapping ? getName() : TestEditorPlugin.getString("MAIN");
			behaviourType = null;
			
			
			behaviourName = cntrlr.projectGetResultsDbBehaviourName(projectName, resultsDbId, behaviourId);
			behaviourDescription = cntrlr.projectGetResultsDbBehaviourDescription(projectName, resultsDbId, behaviourId);
			behaviourDeprecated = cntrlr.projectGetResultsDbBehaviourDeprecated(projectName, resultsDbId, behaviourId);
		}
	}
	
	public String getBehaviourMappingId()
	{
		return behaviourMappingId;
	}
	
	public String getMappedBehaviourId()
	{
		return behaviourId;
	}
	
	public String getPlaceholderName()
	{
		return placeholderName;
	}
	
	public String getBehaviourName()
	{
		return behaviourName;
	}
	
	public String getBehaviourDescription()
	{
		return behaviourDescription;
	}

	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		if (isValid(behaviourMappingId))
			for (int i=0; i<placeholderNames.length; i++)
				children.add(new CtmResultsDbBehaviourMapping(this, placeholderNames[i], i));

		markChildrenCached(true);
	}

	public CtmResultsDbSnapshot getCtmResultsDbSnapshot()
	{
		IUITreeElement parent = getParent();
		
		if (parent == null)
			return null;
		else if (parent instanceof CtmResultsDbSnapshot)
			return (CtmResultsDbSnapshot)parent;
		else if (parent instanceof CtmResultsDbBehaviourMapping)
			return ((CtmResultsDbBehaviourMapping)parent).getCtmResultsDbSnapshot();
		else
			return null;
	}

	public CtmResultsDb getCtmResultsDb()
	{
		return getCtmResultsDbSnapshot().getCtmResultsDb();
	}

	public CtmProject getCtmProject()
	{
		return getCtmResultsDb().getCtmProject();
	}
	
	private boolean isValid(String str)
	{
		return !Utilities.isBlank(str);
	}

	public TEMTestComponent getTestComponent() throws ScapaJapiException, DocumentHelperException, TEMInvalidTestException 
	{
		return getTestComponent(getScapaJapiController());
	}

	public TEMTestComponent getTestComponent(ScapaJapiController cntrlr) throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException
	{
		if (testComponent == null && isValid(behaviourId))
		{
			testComponent = TEMTestComponent.constructFromTask(cntrlr.projectGetResultsDbBehaviour(getCtmProject().getName(), getCtmResultsDb().getName(), behaviourId), placeholderName);
			testComponent.setDescription(cntrlr.projectGetResultsDbBehaviourDescription(getCtmProject().getName(), getCtmResultsDb().getName(), getMappedBehaviourId()));
			testComponent.setReadOnly(true);
		}

		return testComponent;
	}

	public boolean saveTestComponent() throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException 
	{
		return false;
	}

	public int getHint()
	{
		if (hint == -1)
			try
			{
				hint = getScapaJapiController().projectGetResultsDbBehaviourHint(getCtmProject().getName(), getCtmResultsDb().getName(), getMappedBehaviourId());
			}
			catch(ScapaJapiException e)
			{
				e.printStackTrace();
				hint = 0;
			}
		
		return hint;
	}
}
