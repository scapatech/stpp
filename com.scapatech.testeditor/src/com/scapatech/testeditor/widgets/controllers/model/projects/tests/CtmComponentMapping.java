package com.scapatech.testeditor.widgets.controllers.model.projects.tests;

import java.util.Hashtable;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.Utilities;

public class CtmComponentMapping extends CtmElement
{
	public static final String NONE = TestEditorPlugin.getString("GENERIC_TYPE_NONE");
	
	protected String componentMappingId = "";
	int index = 0;
	String componentId = "";
	String componentName = NONE;
	String componentDescription = "";
	int componentDeprecated = 0;
	String componentType = null;
	String componentDigest = "";
	String [] componentPlaceholders = new String[0];
	String componentNamesPath = "";
	String componentIdsPath = "";
	
	public CtmComponentMapping(CtmElement parent, String name)
	{
		super(parent, name);
	}
	
	public CtmComponentMapping(CtmComponentMapping parent, String placeholderName, int index) throws ScapaJapiException
	{
		this(parent, placeholderName);
		this.index = index;
		
		String parentMappingId = ((CtmComponentMapping)getParent()).getComponentMappingId();
		
		if (parentMappingId != null && !parentMappingId.equals(""))
			setComponentMappingId(getScapaJapiController().projectGetPlaceholderComponentMapping(getCtmProject().getName(), parentMappingId, placeholderName));
	}
	
	public void setComponentMappingId(String componentMappingId) throws ScapaJapiException
	{
		this.componentMappingId = componentMappingId;
		
		if (isValid(componentMappingId))
			setMappedComponentId(getScapaJapiController().projectGetComponentForMapping(getCtmProject().getName(), componentMappingId));
		else
			clearComponent();
	}
	
	private void clearComponent()
	{
		componentName = NONE;
		componentDescription = "";
		componentType = null;
		componentDeprecated = 0;
		componentDigest = "";
		componentPlaceholders = new String[0];
		componentNamesPath = "";
		componentIdsPath = "";
		children.clear();
	}
	
	private boolean isValid(String str)
	{
		return !Utilities.isBlank(str);
	}
	
	public void setMappedComponentId(String componentId) throws ScapaJapiException
	{
		if ((isValid(componentId) && isValid(this.componentId) && !componentId.equals(this.componentId)) || (isValid(componentId) && !isValid(this.componentId)) || (!isValid(componentId) && isValid(this.componentId)))
		{
			this.componentId = componentId;
			
			if (isValid(componentId))
			{
				ScapaJapiController cntrlr = getScapaJapiController();
				String projectName = getCtmProject().getName();
				
				componentName = cntrlr.projectGetComponentName(projectName, componentId);
				
				componentDescription = cntrlr.projectGetComponentDescription(projectName, componentId);
				
				setMappedComponentPath(cntrlr, projectName);
				
				componentType = cntrlr.projectGetComponentType(projectName, componentId);
				
				componentDeprecated = cntrlr.projectGetComponentDeprecated(projectName, componentId);

				componentPlaceholders = cntrlr.projectGetWorkflowPlaceholderNames(projectName, componentId);
				
				componentDigest = cntrlr.projectGetComponentBehaviourDigest(projectName, componentId);	// We only care about the behaviour of workflows, not scenarios, since changes to the workflow behaviour means we should check for changes to the placeholders
			}
			else
				clearComponent();
		}
	}
	
	void setMappedComponentPath(ScapaJapiController cntrlr, String projectName) throws ScapaJapiException
	{
		StringBuffer namesPath = new StringBuffer();
		StringBuffer idsPath = new StringBuffer();
		String folderId = cntrlr.projectGetComponentFolder(projectName, componentId);
		while (folderId != null && !folderId.equals(""))
		{
			namesPath.insert(0, cntrlr.projectGetComponentsFolderName(projectName, folderId) + "\\");
			idsPath.insert(0, folderId + "\\");
			
			folderId = cntrlr.projectGetComponentsFolderFolder(projectName, folderId);
		}
		componentNamesPath = namesPath.toString();
		componentIdsPath = idsPath.toString();
	}
	
	public void setIndex(int index)
	{
		this.index = index;
	}
	
	public void markDirty()
	{
		markChildrenCached(false);
		getCtmTest().markDirty();
	}
	
	public String getComponentMappingId()
	{
		return componentMappingId;
	}
	
	public String getMappedComponentId()
	{
		return componentId;
	}
	
	public String getMappedComponentName()
	{
		return componentName;
	}
	
	public String getMappedComponentDescription()
	{
		return componentDescription;
	}

	public String getMappedComponentNamesPath()
	{
		return componentNamesPath;
	}
	
	public String getMappedComponentIdsPath()
	{
		return componentIdsPath;
	}

	public String getComponentDigest()
	{
		return componentDigest;
	}
	
	public String [] getComponentPlaceholders()
	{
		return componentPlaceholders;
	}
	
	public boolean isMapped()
	{
		return isValid(componentId);
	}
	
	public boolean isMappedFully()
	{
		boolean fullyMapped = true;
		
		if (fullyMapped = isValid(componentId))
			for (int i=0; i<children.size() && fullyMapped; i++)
				fullyMapped = ((CtmComponentMapping)children.get(i)).isMappedFully();
		
		return fullyMapped;
	}

	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT_PLACEHOLDER);
	}
	
	public Image getMappedComponentImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(isMapped() ? CtmComponent.getImage(componentPlaceholders.length > 0, componentDeprecated) : TestEditorImageManager.IMG_COMPONENT_PLACEHOLDER);
	}

	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		if (componentId != null && !componentId.equals(""))
		{
			String projectName = getCtmProject().getName();
	
			String [] placeholderNames = getScapaJapiController().projectGetWorkflowPlaceholderNames(projectName, componentId);
			
			for (int i=0; i<placeholderNames.length; i++)
				children.add(new CtmComponentMapping(this, placeholderNames[i], i));
		}

		markChildrenCached(true);
	}
	
	public void save() throws ScapaJapiException
	{
		componentMappingId = getScapaJapiController().projectMapPlaceholderComponent(getCtmProject().getName(), ((CtmComponentMapping)getParent()).getComponentMappingId(), getName(), componentId);
		
		for (int i=0; i<children.size(); i++)
			((CtmComponentMapping)children.get(i)).save();
	}
	
	public CtmTest getCtmTest()
	{
		IUITreeElement parent = getParent();
		
		if (parent == null)
			return null;
		else if (parent instanceof CtmTest)
			return (CtmTest)parent;
		else if (parent instanceof CtmComponentMapping)
			return ((CtmComponentMapping)parent).getCtmTest();
		else
			return null;
	}

	public CtmProject getCtmProject()
	{
		return getCtmTest().getCtmProject();
	}
	
	public boolean equals(CtmComponentMapping mapping)
	{
		boolean equal = false;
		
		if ((equal = (isMapped() && mapping.isMapped()) || (!isMapped() && !mapping.isMapped())))
		{
			if ((equal = getName().equals(mapping.getName())))
				if ((equal = getComponentDigest().equals(mapping.getComponentDigest())))
					if (isMapped())
						if ((equal = getComponentMappingId().equals(mapping.getComponentMappingId())))
							for (int i=0; i<children.size() && equal; i++)
							{
								CtmComponentMapping tmp = (CtmComponentMapping)mapping.getChildElement(i);
							
								if ((equal = tmp != null))
									equal = ((CtmComponentMapping)getChildElement(i)).equals(tmp);
							}
		}

		return equal;
	}
	
	public void validateAgainstLatest()
	{
		boolean clear = false;

		// Check mapped component still exists...
		if (isValid(componentId) || isValid(componentMappingId))
		{
			try
			{ 
				ScapaJapiController cntrlr = getScapaJapiController();
				String projectName = getCtmProject().getName();
				
				if (!isValid(componentId))
					componentId = cntrlr.projectGetComponentForMapping(projectName, componentMappingId);

				if (isValid(componentId))
				{
					componentType = cntrlr.projectGetComponentType(projectName, componentId);
					
					setMappedComponentPath(cntrlr, projectName);
									
					String tmpDigest = componentDigest;
					
					if (!(componentDigest = cntrlr.projectGetComponentBehaviourDigest(projectName, componentId)).equals(tmpDigest))
					{
						componentName = cntrlr.projectGetComponentName(projectName, componentId);
						componentDescription = cntrlr.projectGetComponentDescription(projectName, componentId);
						componentDeprecated = cntrlr.projectGetComponentDeprecated(projectName, componentId);

						Hashtable<String, CtmComponentMapping> oldMappings = new Hashtable<String, CtmComponentMapping>();
						CtmElement child;

						while ((child = getChildElement(0)) != null)
						{
							oldMappings.put(child.getName(), (CtmComponentMapping)child);
							children.remove(0);
						}
						
						componentPlaceholders = cntrlr.projectGetWorkflowPlaceholderNames(projectName, componentId);

						for (int i=0; i<componentPlaceholders.length; i++)
						{
							CtmComponentMapping mapping = oldMappings.get(componentPlaceholders[i]);
							
							if (mapping == null)
								mapping = new CtmComponentMapping(this, componentPlaceholders[i], i);
							else
								mapping.setIndex(i);
							
							children.add(mapping);
						}
					}
					
					for (int i=0; i<children.size(); i++)
						((CtmComponentMapping)getChildElement(i)).validateAgainstLatest();
				}
				else
					clear = true;
			}
			catch (ScapaJapiException e)
			{
				clear = true;
			}
		}
		else
			clear = true;
		
		if (clear)
		{
			componentMappingId = "";
			clearComponent();
		}
	}
}
