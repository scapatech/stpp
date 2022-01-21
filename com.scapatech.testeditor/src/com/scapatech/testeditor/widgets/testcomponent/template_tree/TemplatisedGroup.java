package com.scapatech.testeditor.widgets.testcomponent.template_tree;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.ui.iui.element.IUITreeElement;

public class TemplatisedGroup extends TemplatisedTestComponentElement
{
	TEMGroup group;

	public TemplatisedGroup(IUITreeElement parent, TEMGroup gp)
	{
		super(parent);
		
		group = gp;
	}
	
	public String getName()
	{
		return group.getName();
	}
	
	public Image getImage()
	{
		return TestSuiteImages.getImage(group);
	}
	
	public TEMGroup getGroup()
	{
		return group;
	}
	
	protected TemplatisedParameter getTemplatisedParameter(TEMParameter parameter)
	{
		TemplatisedParameter tp = null;

		for (int i=0; i<children.size() && tp==null; i++)
		{
			try
			{
				if (((TemplatisedParameter)children.get(i)).getParameter() == parameter)
					tp = (TemplatisedParameter)children.get(i);
			}
			catch (ClassCastException e){}
		}
		
		return tp;
	}
	
	protected void addTemplatisedParameter(TEMParameter parameter)
	{
		children.add(new TemplatisedParameter(this, parameter));
	}
	
	public ArrayList<TemplatisedParameter> getParameters()
	{
		ArrayList<TemplatisedParameter> parameters = new ArrayList<TemplatisedParameter>();
		
		for (int i=0; i<children.size(); i++)
			try
			{
				parameters.add((TemplatisedParameter)children.get(i));
			}
			catch (ClassCastException e){}
		
		return parameters;
	}
}
