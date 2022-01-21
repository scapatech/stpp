package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.util.ArrayList;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.testeditor.TestEditorPlugin;

/**
 * @author stefan
 */
public class InvokerConfig
{
	private String key;
	private String description;
	private String imageName;
	private boolean enabled = true;
	private ArrayList<InvokerConfigParam> parameters = new ArrayList<InvokerConfigParam>();
		
	public InvokerConfig(Element settingData)
	{
		TestEditorPlugin.DBG.info("InvokerConfiguration Constructor");
		
		if (settingData.getTagName().equals("setting"))
		{
			Element nextParameter;
			String invokerClassName, parValue;
			boolean invokerEnabled, parEnabled;
			NodeList parLs;
				
			invokerClassName = settingData.getAttribute("name");
			this.key = invokerClassName;
			invokerEnabled = Boolean.valueOf(settingData.getAttribute("enabled")).booleanValue();
			this.enabled = invokerEnabled;
				
			parLs = settingData.getElementsByTagName("parameter");
			for (int ii = 0; ii < parLs.getLength(); ii++)
			{
				nextParameter = (Element)parLs.item(ii);
				parEnabled = Boolean.valueOf(nextParameter.getAttribute("enabled")).booleanValue();
						
				parValue = DocumentHelper.getFirstTextValue(nextParameter);
				addParameter(parEnabled, parValue);
			}
		}
	}
		
	public InvokerConfig(String invokerID, boolean enable, String[] pars)
	{
		if (invokerID != null)
		{
			key = invokerID;
			enabled = enable;
			
			setParameters(pars);
		}
		else
			throw new NullPointerException(TestEditorPlugin.getString("INVOKER_CONFIGURATION_NON_NULL_ID"));
	}
	
	public String getID()
	{
		return key;
	}
		
	public void setEnabled(boolean enable)
	{
		enabled = enable;
	}
		
	public boolean isEnabled()
	{
		return enabled;
	}
		
	public void setDescription(String describe)
	{
		description = describe;
	}
	
	public String getDescription()
	{
		return description;
	}
	
	public void setImageName(String name)
	{
		imageName = name;
	}
	
	public String getImageName()
	{
		return imageName;
	}
			
	public void setParameters(String [] params)
	{
		parameters.clear();
		
		for (int i=0; i<params.length; i++)
			addParameter(params[i]);
	}
	
	public void setParameters(ArrayList<InvokerConfigParam> params) 
	{
		parameters.clear();
		parameters.addAll(params);
	}
		
	public void addParameter(String value)
	{
		addParameter(true, value);
	}
		
	public void addParameter(boolean enabled, String value)
	{
		addParameter(new InvokerConfigParam(enabled, value));
	}
		
	public void addParameter(InvokerConfigParam item)
	{
		parameters.add(item);
	}
		
	public void removeParameter(InvokerConfigParam item) 
	{
		parameters.remove(item);
	}
		
	public void removeParameters(int index)
	{
		parameters.remove(index);
	}
		
	public ArrayList<InvokerConfigParam> getParameterList()
	{
		return parameters;
	}
	
	public ArrayList<String> getEnabledParameterStringList()
	{
		ArrayList<String> ls = new ArrayList<String>();
		
		InvokerConfigParam ici;
		for (int i = 0; i < parameters.size(); i++)
		{
			ici = (InvokerConfigParam)parameters.get(i);

			if (ici.getEnabled())
				ls.add(ici.getValue());
		}
		
		return ls;
	}
	
	public String[] getEnabledParameterStringArray()
	{
		ArrayList<String> enabledParameters = getEnabledParameterStringList();
		
		return enabledParameters.toArray(new String[enabledParameters.size()]);	
	}
		
	public InvokerConfigParam[] getParameterArray()
	{
		return (InvokerConfigParam[])parameters.toArray(new InvokerConfigParam[parameters.size()]);
	}
	
	public Element getSettingElement(Document doc)
	{
		Element setting = doc.createElement("setting");
		
		InvokerConfigParam[] configs = getParameterArray();
				
		setting.setAttribute("name", getID());
		setting.setAttribute("enabled", ""+isEnabled());
		
		Element parameter;
		org.w3c.dom.Text parValue;
		for (int i = 0; i < configs.length; i++)
		{
			parameter = doc.createElement("parameter");
			setting.appendChild(parameter);
			
			parValue = doc.createTextNode(configs[i].getValue());
			parameter.appendChild(parValue);
			parameter.setAttribute("enabled", ""+configs[i].getEnabled());
		}
		
		return setting;
	}
}

