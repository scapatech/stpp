package com.scapatech.testeditor.widgets.testcomponent.template_tree;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.ui.iui.element.IUITreeElement;

public class TemplatisedParameter extends TemplatisedTestComponentElement
{
	TEMParameter parameter;

	public TemplatisedParameter(IUITreeElement parent, TEMParameter p)
	{
		super(parent);
		
		parameter = p;
	}
	
	public String getName()
	{
		ArrayList variants = parameter.getVariants();
		
		int index = variants.size() == 1 ? 0 : 1;
		
		String value = ((TEMParameterChild)variants.get(index)).getValue();
		
		return parameter.getName() + " = " + value;
	}
	
	public Image getImage()
	{
		return TestSuiteImages.getImage(parameter);
	}
	
	public TEMParameter getParameter()
	{
		return parameter;
	}
}
