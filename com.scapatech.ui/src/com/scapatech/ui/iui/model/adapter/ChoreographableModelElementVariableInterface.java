package com.scapatech.ui.iui.model.adapter;

import java.util.ArrayList;

import org.eclipse.core.runtime.Platform;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;
import org.w3c.dom.Element;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.properties.IFileProperty;
import com.scapatech.ui.iui.vi.SetVariableJob;
import com.scapatech.ui.widgets.treeble.TableAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UIDocumentProperty;
import com.scapatech.utils.iui.properties.UIDoubleProperty;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;
import com.scapatech.utils.iui.properties.UIIntegerProperty;
import com.scapatech.utils.iui.properties.UIListItem;
import com.scapatech.utils.iui.properties.UIListProperty;
import com.scapatech.utils.iui.properties.UIRGBProperty;
import com.scapatech.utils.iui.properties.UITextProperty;
import com.scapatech.utils.vi.Variable;
import com.scapatech.utils.vi.VariableGroup;
import com.scapatech.utils.vi.VariableGroups;
import com.scapatech.utils.vi.VariableInterfaceAdapter;
import com.scapatech.utils.vi.Variables;

public abstract class ChoreographableModelElementVariableInterface extends VariableInterfaceAdapter
{
	IOrchestrationProvider provider;
	ChoreographableModelElement element;
	
	Image image;
	
	public ChoreographableModelElementVariableInterface(IOrchestrationProvider provider, ChoreographableModelElement element)
	{
		super();
		
		this.provider = provider;
		this.element = element;
		image = element.getIcon();
	}
	
	public IOrchestrationProvider getProvider()
	{
		return provider;
	}
	
	public ChoreographableModelElement getElement()
	{
		return element;
	}
	
	public Image getImage()
	{
		return image;
	}
	
	public VariableGroups getChildVariableGroups(VariableGroup group) throws Exception
	{
		ArrayList<VariableGroup> variableGroupsList = new ArrayList<VariableGroup>();
		
		if (group == getRootVarGroup())
		{
			for (int i=0; i<getElement().getUIProperties().size(); i++)
			{
				/*
				boolean hide = false;
				if (getElement() instanceof EditableBPELFileElement)
				{
					if (getElement().getUIProperty(i).getAttributeName().equals(BPELFileElement.NAME_PROP) && getElement().getUIProperty(EditableBPELFileElement.COMPONENT_NAME_STANDARD_PROPERTY) != null)
						hide = true;
					
					if (getElement().getUIProperty(i).getAttributeName().equals(BPELFileElement.DESCRIPTION_PROP) && getElement().getUIProperty(EditableBPELFileElement.COMPONENT_DESCRIPTION_STANDARD_PROPERTY) != null)
						hide = true;
				}
				
				if (!hide)
				*/

				if (getElement().getUIProperty(i).getVisible()) // && !getElement().getUIProperty(i).getAttributeName().equals(EditableBPELFileElement.COMPONENT_NAME_STANDARD_PROPERTY))
					variableGroupsList.add(new VariableGroup(getElement().getUIProperty(i).getName(), getElement().getUIProperty(i).getDescription(), group.getGroupId(), group.getGroupId() + "/" + getElement().getUIProperty(i).getAttributeName()));
			}

			for (int i=0; i<getElement().getAdapters().size(); i++)
				for (int j=0; j<getElement().getCastedAdapter(i).getUIProperties().size(); j++)
					if (getElement().getCastedAdapter(i).getUIProperty(j).getVisible())
						variableGroupsList.add(new VariableGroup(getElement().getCastedAdapter(i).getUIProperty(j).getName(), getElement().getCastedAdapter(i).getUIProperty(j).getDescription(), group.getGroupId(), group.getGroupId() + "/" + getElement().getCastedAdapter(i).getUIProperty(j).getAttributeName()));
		}
		else
		{
			try
			{
				UIListProperty listProperty = (UIListProperty)getUIProperty(group.getGroupId());
				
				for (int i=0; i<listProperty.getListItems().size(); i++)
				{
					UIListItem listItem = (UIListItem)listProperty.getListItems().get(i);
					variableGroupsList.add(new VariableGroup(listItem.getName(), listItem.getDescription(), group.getGroupId(), group.getGroupId() + "/" + listItem.getAttributeName()));
				}
			}
			catch (Exception e){}
		}
		
		VariableGroup [] variableGroups = new VariableGroup[variableGroupsList.size()];
		
		for (int i=0; i<variableGroups.length; i++)
			variableGroups[i] = (VariableGroup)variableGroupsList.get(i);
		
		VariableGroups result = new VariableGroups();
		result.setVariableGroup(variableGroups);
		
		return result;
	}
	
	public Variables getChildVariables(VariableGroup group) throws Exception
	{
		if (group != getRootVarGroup())
		{
			IUIProperty property = getUIProperty(group.getGroupId());
			
			if (property != null && !(property instanceof UIListProperty))
			{
				//Variable [] variable = new Variable[property instanceof IBPELEmbeddedUIProperty ? 3 : 1];
				
				Variable [] variable = new Variable[isSourceModifiable(group.getGroupId()) ? 3 : 1];
			
				for (int i=0; i<variable.length; i++)
				{
					switch (i)
					{
						case 0:
							variable[i] = new Variable("Value", "The property value", group.getGroupId(), group.getGroupId() + "/" + property.getAttributeName(), getVariableInterfaceType(property), property.getValueAsString());
							break;
						case 1:
							variable[i] = new Variable("Source", "Source of the property value", group.getGroupId(), group.getGroupId() + "/" + property.getAttributeName() + "_Source", Variable.TYPE_STRING, "");
							break;
						case 2:
							variable[i] = new Variable("Picker", "Controls how the value is 'picked' from the source", group.getGroupId(), group.getGroupId() + "/" + property.getAttributeName() + "_Picker", Variable.TYPE_STRING, "");
							break;
					}
					
				}
			
				Variables variables = new Variables();
				variables.setVariable(variable);
			
				return variables;
			}
		}

		return new Variables();
	}
	
	public IUIProperty getUIProperty(String groupId)
	{
		for (int i=0; i<getElement().getUIProperties().size(); i++)
		{
			if (groupId.endsWith("/" + getElement().getUIProperty(i).getAttributeName()))
			{
				return getElement().getUIProperty(i);
			}	
			
			if (getElement().getUIProperty(i) instanceof UIListProperty)
			{
				for (int j=0; j<((UIListProperty)getElement().getUIProperty(i)).getListItems().size(); j++)
				{
					if (groupId.endsWith("/" + ((UIListItem)((UIListProperty)getElement().getUIProperty(i)).getListItems().get(j)).getAttributeName()))
					{
						return (UIListItem)((UIListProperty)getElement().getUIProperty(i)).getListItems().get(j);
					}
				}
			}
		}

		for (int i=0; i<getElement().getAdapters().size(); i++)
		{
			for (int j=0; j<getElement().getCastedAdapter(i).getUIProperties().size(); j++)
			{
				if (groupId.endsWith("/" + getElement().getCastedAdapter(i).getUIProperty(j).getAttributeName()))
					return getElement().getCastedAdapter(i).getUIProperty(j);
				
				if (getElement().getCastedAdapter(i).getUIProperty(j) instanceof UIListProperty)
				{
					for (int k=0; k<((UIListProperty)getElement().getCastedAdapter(i).getUIProperty(j)).getListItems().size(); j++)
					{
						if (groupId.endsWith("/" + ((UIListItem)((UIListProperty)getElement().getCastedAdapter(i).getUIProperty(j)).getListItems().get(k)).getAttributeName()))
						{
							return (UIListItem)((UIListProperty)getElement().getCastedAdapter(i).getUIProperty(j)).getListItems().get(k);
						}
					}
				}
				
			}
		}
		
		return null;
	}
	
	public Image getGroupImage(String groupId)
	{
		try
		{
			return getImage(getUIProperty(groupId));
		}
		catch (Exception e)
		{
			return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
		}
	}
	
	public boolean isSourceModifiable(String groupId)
	{
		/*
		try
		{
			IUIProperty property = getUIProperty(groupId);
			
			if (property instanceof UIListItem)
				return ((UIListItem)property).getParent() instanceof BPELEmbeddedUIListProperty;
			
			return ((IBPELEmbeddedUIProperty)property instanceof UITextProperty);
		}
		catch (Exception e){}
		*/
		
		return false;
	}
	
	public String getSource(String groupId)
	{
		/*
		try
		{
			return OrchestrationData.getQueryComponents(getUIProperty(groupId).getValueAsString())[0];
		}
		catch (Exception e){}
		*/
		
		return "ITSA Diagram File";
	}
	
	public void setVariable(Variable var)
	{
		SetVariableJob job = new SetVariableJob(getProvider(), getElement(), getUIProperty(var.getParentGroupId()), var);
		job.schedule();
		try
		{
			job.join();
		}
		catch (InterruptedException e){}
	}
	
	public void setVariables(Variables vars)
	{
		for (int i=0; i<vars.getVariable().length; i++)
			setVariable(vars.getVariable()[i]);
	}
	
	public static String getRootVarGroupID(String name)
	{
		return "benchmark_file : " + name;
	}
	
	public static String getComponentNameFromRootVarGroupID(String groupID)
	{
		return groupID.substring(groupID.indexOf(":") + 2);
	}
	
	public static int getVariableInterfaceType(IUIProperty property)
	{
		if (property instanceof UITextProperty)
		{
			if (property instanceof IFileProperty)
			{
				return TableAdapter.FILE;
			}
			else if (property instanceof UIListProperty)
			{
				return TableAdapter.LABEL;
			}
			return ((UITextProperty)property).isSecure() ? TableAdapter.SECURE_TEXT : TableAdapter.TEXT;
		}
		else if (property instanceof UIIntegerProperty)
		{
			return TableAdapter.INTEGER;
		}
		else if (property instanceof UIDoubleProperty)
		{
			return TableAdapter.DOUBLE;
		}
		else if (property instanceof UICheckProperty)
		{
			return TableAdapter.BOOLEAN;
		}
		else if (property instanceof UIEnumerationProperty)
		{
			return TableAdapter.CHOICE;
		}
		else if (property instanceof UIDocumentProperty)
		{
			return TableAdapter.CUSTOM;
		}
		else if (property instanceof UIRGBProperty)
		{
			return TableAdapter.COLOR_RGB;
		}
		
		return TableAdapter.LABEL;
	}
	
	private static Image getImage(IUIProperty property)
	{
		if (property instanceof UITextProperty)
		{
			if (property instanceof IFileProperty)
			{
				return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_FILE);
			}
			else if (property instanceof UIListProperty)
			{
				return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_LIST);
			}
			else if (property instanceof UIListItem)
			{
				return ScapaUIImageManager.INSTANCE.getImage(ScapaUIImageManager.IMG_VAR_LIST_ITEM);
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
	
	/*
	public static IBPELEmbeddedUIProperty getBPELEmbeddedProperty(Element extVar, EditableBPELFileElement element)
	{
		extVar = localiseExtVar(extVar, element.getStubPluginId());
		
		String type = extVar.getAttribute("type");

		if (type.equals("string"))
		{
			return new BPELEmbeddedUITextProperty(extVar, element);
		}
		else if (type.equals("integer"))
		{
			return new BPELEmbeddedUIIntegerProperty(extVar, element);
		}
		else if (type.equals("long"))
		{
			return new BPELEmbeddedUILongProperty(extVar, element);
		}
		else if (type.equals("double"))
		{
			return new BPELEmbeddedUIDoubleProperty(extVar, element);
		}
		else if (type.equals("file") || type.equals("captureFile"))
		{
			return new BPELEmbeddedUIFileStringProperty(extVar, element);
		}
		else if (type.equals("color"))
		{
			return new BPELEmbeddedUIRGBProperty(extVar, element);
		}
		else if (type.equals("boolean"))
		{
			return new BPELEmbeddedUICheckProperty(extVar, element);
		}
		else if (type.equals("enum"))
		{
			return new BPELEmbeddedUIEnumerationProperty(extVar, element);
		}
		else if (type.equals("cmdb_node"))
		{
			return new BPELEmbeddedUICMDBNodeProperty(extVar, element);
		}
		else if (type.equals("list"))
		{
			return new BPELEmbeddedUIListProperty(extVar, element);
		}
		return null;
	}
	
	public static final Element localiseExtVar(Element extVar, String pluginId)
	{
		Element result = EditableBPELFileElement.localiseExtVar(extVar);
		
		if (result.equals(extVar))
		{
			result = (Element)extVar.cloneNode(true);
			
			String id = result.getAttribute("id");

			if (result.hasAttribute("name"))
			{
				String name = result.getAttribute("name");
				
				if (name.startsWith("%"))
				{
					try
					{
						result.setAttribute("name", Platform.getResourceBundle(Platform.getBundle(pluginId)).getString(name.substring(1)));
					}
					catch (Exception e){}
				}
			}
			else
			{
				result.setAttribute("name", Platform.getResourceBundle(Platform.getBundle(pluginId)).getString("PROPERTY_" + id + "_NAME"));
			}

			if (result.hasAttribute("description"))
			{
				String description = result.getAttribute("description");

				if (description.startsWith("%"))
				{
					try
					{
						result.setAttribute("description", Platform.getResourceBundle(Platform.getBundle(pluginId)).getString(description.substring(1)));
					}
					catch (Exception e){}
				}
			}
			else
			{
				result.setAttribute("description", Platform.getResourceBundle(Platform.getBundle(pluginId)).getString("PROPERTY_" + id + "_DESCRIPTION"));
			}
		}
		
		return result;
	}
	*/
}
