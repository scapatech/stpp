package com.scapatech.testeditor.widgets.testcomponent.template_tree;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.iui.element.UITreeElementIPropertySource;
import com.scapatech.utils.iui.properties.IUIProperty;

public class TemplatisedTestComponentElement extends UITreeElementIPropertySource
{
	protected String name = getClass().getSimpleName();
	protected String image = TestEditorImageManager.IMG_SCAPA_RED;
	
	public TemplatisedTestComponentElement(IUITreeElement parent)
	{
		super(parent);
	}
	
	protected IUIProperty getIUIProperty(Object id) 
	{
		return null;
	}
	
	public String getName()
	{
		return name;
	}
	
	public Image getImage()
	{
		return TestEditorPlugin.img.getImage(image);
	}
}
