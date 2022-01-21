package com.scapatech.ui.iui.model.adapter;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.views.properties.IPropertyDescriptor;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.iui.element.UIElementIPropertySource;
import com.scapatech.ui.iui.vi.IUIVariable;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.element.IUIElement;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UIListProperty;
import com.scapatech.utils.vi.Variable;
import com.scapatech.utils.vi.VariableGroup;
import com.scapatech.utils.vi.VariableGroups;
import com.scapatech.utils.vi.VariableInterface;
import com.scapatech.utils.vi.Variables;


public abstract class ChoreographableModelElement extends UIElementIPropertySource implements IAdaptable
{
	public static final String ITSA_DIAGRAM_FILE_NAME = ScapaUIPlugin.getString("BENCHMARK_TEST_FILE");
	
	private final ArrayList <Object> adapters;
	//IPropertyDescriptor [] descriptors;
	
	public ChoreographableModelElement()
	{
		adapters = new ArrayList <Object> ();
		
		NameableAdapter nameable = (NameableAdapter)(getAdapter(NameableAdapter.class));
		if (nameable != null)
			adapters.add(nameable);

		LocateableAdapter locateable = (LocateableAdapter)(getAdapter(LocateableAdapter.class));
		if (locateable != null)
			adapters.add(locateable);

		ReferenceableAdapter referenceable = (ReferenceableAdapter)(getAdapter(ReferenceableAdapter.class));
		if (referenceable != null)
			adapters.add(referenceable);
		
		ConnectableAdapter connectable = (ConnectableAdapter)(getAdapter(ConnectableAdapter.class));
		if (connectable != null)
			adapters.add(connectable);

		GroupableAdapter groupable = (GroupableAdapter)(getAdapter(GroupableAdapter.class));
		if (groupable != null)
			adapters.add(groupable);
	}
	
	public Object getAdapter(Class key)
	{
		return null;
	}
	
	public ArrayList getAdapters()
	{
		return adapters;
	}
	
	public ChoreographableModelElementExtensibilityAdapter getAdapter(int i)
	{
		return (ChoreographableModelElementExtensibilityAdapter)adapters.get(i);
	}
	
	public final IUIElement getCastedAdapter(int i)
	{
		return (IUIElement)adapters.get(i);
	}
	
	private final IUIElement getAdapter(String domNodeName)
	{
		if (domNodeName.equals(getDomNodeName()))
			return this;
		
		for (int i=0; i<adapters.size(); i++)
		{
			if (getCastedAdapter(i).getDomNodeName().equals(domNodeName))
			{
				return getCastedAdapter(i);
			}
		}
		return null;
	}
	
	public Element getDomElement(Document document) throws Exception
	{
		Element element = super.getDomElement(document);
		
		for (int i=0; i<adapters.size(); i++)
		{
			// No need to store any information for ConnectableAdapter or GroupableAdapter. ReferenceableAdapter stores all we need.
			if (!(getCastedAdapter(i) instanceof ConnectableAdapter || getCastedAdapter(i) instanceof GroupableAdapter))
				element.appendChild(getCastedAdapter(i).getDomElement(document));
		}
		
		return element;
	}

	public void setDomElement(Element element) throws Exception
	{
		super.setDomElement(element);
		
		for (int i=0; i<adapters.size(); i++)
		{
			// No need to retrieve any information for ConnectableAdapter or GroupableAdapter. ReferenceableAdapter provides all we need.			
			if (!(getCastedAdapter(i) instanceof ConnectableAdapter || getCastedAdapter(i) instanceof GroupableAdapter))
				getCastedAdapter(i).setDomElement(DocumentHelper.getFirstNamedChildElement(element, getCastedAdapter(i).getDomNodeName()));
		}
	}
	
	public abstract ChoreographyElement getChoreography();
	
	public ChoreographableModelElement castedClone()
	{
		try
		{
			return (ChoreographableModelElement)clone();
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
		
	}

	public Object clone()
	{
		try
		{
			Object clone = getClass().newInstance();
			
			((ChoreographableModelElement)clone).setDomElement(getDomElement());
			
			return clone;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	
	//public abstract void getClone(ChoreographyElement choreographyElement, List selected);
	
	/*
	public void getClone(ChoreographyElement choreographyElement, List selected)
	{
		if (selected.contains(this))
		{
			choreographyElement.addChild(castedClone());
			selected.remove(this);
		}
	}
	*/
	
	public ChoreographableModelElement referencesConnectionDom(Element element)
	{
		ConnectableAdapter connectable = (ConnectableAdapter)getAdapter(ConnectableAdapter.class);
		
		if (connectable != null)
			if (connectable.references(element)) 
				return this;
		
		return null;
	}

	private Object constructIPropertyID(IUIProperty property, IUIElement element)
	{
		return new String[]{element.getDomNodeName(), property.getAttributeName()};
		
	}
	
	public IPropertyDescriptor[] getPropertyDescriptors() 
	{
		ArrayList <Object> propertyDescriptors = new ArrayList<Object>();
		
		for (int i=0; i<getUIProperties().size(); i++)
		{
			if (getUIProperty(i).getVisible())
				propertyDescriptors.add(createPropertyDescriptor(getUIProperty(i), constructIPropertyID(getUIProperty(i), this)));
		}
		
		for (int i=0; i<adapters.size(); i++)
		{
			for (int j=0; j<getCastedAdapter(i).getUIProperties().size(); j++)
			{
				if (getCastedAdapter(i).getUIProperty(j).getVisible())
					propertyDescriptors.add(createPropertyDescriptor(getCastedAdapter(i).getUIProperty(j), constructIPropertyID(getCastedAdapter(i).getUIProperty(j), getCastedAdapter(i))));
			}
		}
		
		IPropertyDescriptor [] descriptors = new IPropertyDescriptor[propertyDescriptors.size()];
		for (int i=0; i<descriptors.length; i++)
		{
			descriptors[i] = (IPropertyDescriptor)propertyDescriptors.get(i);
		}
		
		return descriptors;
	}
	
	protected IUIProperty getIUIProperty(Object id)
	{
		try
		{
			String [] key = (String[])id;
			return getAdapter(key[0]).getUIProperty(key[1]);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return null;
		
	}
	
	public String getOutlineText()
	{
		return toString();
	}
	
	public Image getIcon()
	{
		return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_DEFAULT);
	}
	
	public void setPropertyValue(Object id, Object value)
	{
		super.setPropertyValue(id, value);
	}
	
	public Point snapToGrid(Point p)
	{
		return p;
	}
	
	public boolean isStartPoint()
	{
		return false;
	}
	
	public List doWorkflowLayout(List layout, int count, boolean firstChild, List widthReport, List loopReport, List reconvergenceReport, int height, List handled, boolean loopleap)
	{
		return layout;
	}
	
	public abstract VariableInterface getVariableInterface(IOrchestrationProvider provider) throws Exception;
	
	public Variables getVariables(VariableGroup group)
	{
		ArrayList<Variable> variablesList = new ArrayList<Variable> ();
		
		for (int i=0; i<getUIProperties().size(); i++)
			getVariables(getUIProperty(i), group, variablesList);
		
		for (int i=0; i<adapters.size(); i++)
			for (int j=0; j<getCastedAdapter(i).getUIProperties().size(); j++)
				getVariables(getCastedAdapter(i).getUIProperty(j), group, variablesList);
		
		Variable [] variable = new Variable[variablesList.size()];
		
		for (int i=0; i<variable.length; i++)
			variable[i] = (Variable)variablesList.get(i);
		
		Variables variables = new Variables();
		variables.setVariable(variable);
		
		return variables;
	}
	
	private void getVariables(IUIProperty property, VariableGroup parentGroup, List<Variable> variablesList)
	{
		if (property.getVisible())
		{
			variablesList.add(new IUIVariable(property, parentGroup.getGroupId(), this, this));
			
			/*
			String value = property.getValueAsString();
			
			try
			{
				if (parentGroup.getGroupId().endsWith(OrchestrationData.getQueryComponents(value)[0]))
					variablesList.add(new IUIVariable(property, parentGroup.getGroupId(), this, this));
			}
			catch (Exception e)
			{
				if (parentGroup.getGroupId().endsWith("/ITSA_FILE"))
					variablesList.add(new IUIVariable(property, parentGroup.getGroupId(), this, this));
			}
			*/
		}
	}
	
	public VariableGroups getVariableGroups(VariableGroup group)
	{
		ArrayList<VariableGroup> variableGroupsList = new ArrayList<VariableGroup>();
		
		for (int i=0; i<getUIProperties().size(); i++)
		{
			getVariableGroups(getUIProperty(i), group, variableGroupsList);
		}
		
		for (int i=0; i<adapters.size(); i++)
		{
			for (int j=0; j<getCastedAdapter(i).getUIProperties().size(); j++)
			{
				getVariableGroups(getCastedAdapter(i).getUIProperty(j), group, variableGroupsList);
			}
		}

		VariableGroup [] variableGroup = new VariableGroup[variableGroupsList.size()];
		
		for (int i=0; i<variableGroup.length; i++)
			variableGroup[i] = (VariableGroup)variableGroupsList.get(i);
		
		VariableGroups variableGroups = new VariableGroups();
		variableGroups.setVariableGroup(variableGroup);
		
		return variableGroups;
	}
	
	private void getVariableGroups(IUIProperty property, VariableGroup parentGroup, List<VariableGroup> variableGroupsList)
	{
		if (property instanceof UIListProperty)
		{
			System.out.println("Bingo");
		}
		
		if (property.getVisible())
		{
			String value = property.getValueAsString();
			
			VariableGroup group = new VariableGroup();
			group.setParentGroupId(parentGroup.getGroupId());
			
			group.setGroupId(parentGroup.getGroupId() + "/ITSA_FILE");
			group.setName(ITSA_DIAGRAM_FILE_NAME);
			group.setDescription(ScapaUIPlugin.getString("ITSA_DIAGRAM_FILE_PROPERTY_SOURCE_DECRIPTION"));

			/*
			try
			{
				String queryGroupId = OrchestrationData.getQueryComponents(value)[0];
				group.setGroupId(parentGroup.getGroupId() + "/" + queryGroupId);
				group.setName(queryGroupId);
				group.setDescription(ScapaUIPlugin.getString("CMDB_FILTER_PROPERTY_SOURCE_DESCRIPTION", queryGroupId));
			}
			catch (Exception e)
			{
				group.setGroupId(parentGroup.getGroupId() + "/ITSA_FILE");
				group.setName(ITSA_DIAGRAM_FILE_NAME);
				group.setDescription(ScapaUIPlugin.getString("ITSA_DIAGRAM_FILE_PROPERTY_SOURCE_DECRIPTION"));
			}
			*/
				
			boolean found = false;
			
			for (int i=0; i<variableGroupsList.size(); i++)
				if (variableGroupsList.get(i).getGroupId().equals(group.getGroupId()))
					found = true;
			
			if (!found)
				variableGroupsList.add(group);
		}
	}
}