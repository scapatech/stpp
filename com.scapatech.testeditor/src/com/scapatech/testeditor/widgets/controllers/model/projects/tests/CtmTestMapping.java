package com.scapatech.testeditor.widgets.controllers.model.projects.tests;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmProject;

public class CtmTestMapping extends CtmComponentMapping
{
	public CtmTestMapping(CtmTest parent) throws ScapaJapiException
	{
		super(parent, parent.getPresentationName());
		
		setComponentMappingId(getScapaJapiController().projectGetTestComponentMapping(getCtmProject().getName(), getCtmTest().getName()));
	}
	
	public String getTreeLabel()
	{
		return TestEditorPlugin.getString("MAIN"); 	//return getName();
	}
	
	public CtmProject getProject()
	{
		return ((CtmTest)getParent()).getCtmProject();
	}
	
	public void save() throws ScapaJapiException
	{
		componentMappingId = getScapaJapiController().projectMapTestComponent(getCtmProject().getName(), getCtmTest().getName(), componentId);
		
		for (int i=0; i<children.size(); i++)
			((CtmComponentMapping)children.get(i)).save();
	}
}
