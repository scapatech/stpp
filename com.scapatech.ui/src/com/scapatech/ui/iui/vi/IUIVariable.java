package com.scapatech.ui.iui.vi;

import org.eclipse.swt.graphics.Image;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.element.UIElementIPropertySource;
import com.scapatech.ui.iui.model.adapter.ChoreographableModelElement;
import com.scapatech.ui.iui.model.adapter.IUIPropertyChangeRequest;
import com.scapatech.ui.iui.properties.IPropertySourceUtils;
import com.scapatech.ui.iui.properties.IFileProperty;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UIDocumentProperty;
import com.scapatech.utils.iui.properties.UIDoubleProperty;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;
import com.scapatech.utils.iui.properties.UIIntegerProperty;
import com.scapatech.utils.iui.properties.UIRGBProperty;
import com.scapatech.utils.iui.properties.UITextProperty;
import com.scapatech.utils.vi.Variable;

public class IUIVariable extends Variable
{
	IUIProperty property;
	IUIElement adapter;
	
	ChoreographableModelElement element;
	
	public IUIVariable(IUIProperty property, String parentGroupId, IUIElement adapter, ChoreographableModelElement element)
	{
		super();
		
		this.property = property;
		this.adapter = adapter;
		this.element = element;
		
		setVariableId(property.getAttributeName());
		setName(property.getName());
		setDescription(property.getDescription());
		setParentGroupId(parentGroupId);
		setValue(property.getValueAsString());
		
		if (property instanceof UITextProperty || property instanceof UIDocumentProperty || property instanceof UIEnumerationProperty || property instanceof UIRGBProperty)
		{
			setType(TYPE_STRING);
			
			if (property instanceof UITextProperty)
			{
				setIsSecure(((UITextProperty)property).isSecure());
			}
		}
		else if (property instanceof UIIntegerProperty)
		{
			setType(TYPE_INTEGER);
		}
		else if (property instanceof UIDoubleProperty)
		{
			setType(TYPE_DOUBLE);
		}
		else if (property instanceof UICheckProperty)
		{
			setType(TYPE_BOOLEAN);
		}
		else
		{
			setType(TYPE_STRING);
		}
		
		setReadAccess(property.getReadOnly() ? ACCESS_NEVER : ACCESS_ALWAYS);
	}
	
	public IUIProperty getUIProperty()
	{
		return property;
	}
	
	public ChoreographableModelElement getElement()
	{
		return element;
	}
	
	public IUIElement getAdapter()
	{
		return adapter;
	}
	
	public String [] getAdaptableId()
	{
		return new String[]{adapter.getDomNodeName(), property.getAttributeName()};
	}
	
	public Image getTypeImage()
	{
		if (property instanceof UITextProperty)
		{
			if (property instanceof IFileProperty)
			{
				return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_FILE);
			}
			return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_STRING);
		}
		else if (property instanceof UIIntegerProperty)
		{
			return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_INTEGER);
		}
		else if (property instanceof UIDoubleProperty)
		{
			return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_DOUBLE);
		}
		else if (property instanceof UICheckProperty)
		{
			return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_BOOLEAN);
		}
		else if (property instanceof UIEnumerationProperty)
		{
			return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_ENUM);
		}
		else if (property instanceof UIDocumentProperty)
		{
			return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_DOCUMENT);
		}
		else if (property instanceof UIRGBProperty)
		{
			return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_RGB);
		}
		
		return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_VAR_STRING);
	}
	
	public String getTypeDescription()
	{
		String variableDescription = ScapaUIPlugin.getString("VAR_STRING");
		
		if (property instanceof IFileProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_FILE");
		}
		else if (property instanceof UIIntegerProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_INTEGER");
		}
		else if (property instanceof UIDoubleProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_DOUBLE");
		}
		else if (property instanceof UICheckProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_BOOLEAN");
		}
		else if (property instanceof UIEnumerationProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_ENUM");
		}
		else if (property instanceof UIDocumentProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_DOCUMENT");
		}
		else if (property instanceof UIRGBProperty)
		{
			variableDescription = ScapaUIPlugin.getString("VAR_RGB");
		}
		
		return ScapaUIPlugin.getString("VAR_TYPE")+": " + variableDescription;
	}
	
	public IUIPropertyChangeRequest getIUIPropertyChangeRequest()
	{
		return new IUIPropertyChangeRequest(getVariableId(), (UIElementIPropertySource)adapter, IPropertySourceUtils.fromString(getUIProperty(), getValue()));
	}
	
	public Object clone()
	{
		return new IUIVariable(getUIProperty(), getParentGroupId(), getAdapter(), getElement());
	}
}