package com.scapatech.testeditor.widgets.testcomponent.template_tree;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.testeditor.TestSuiteImages;
import com.scapatech.ui.iui.element.IUITreeElement;

public class TemplatisedTestComponent extends TemplatisedTestComponentElement
{
	TEMTestComponent testComponent;
	
	private ArrayList<TEMParameter> outParameters = new ArrayList<TEMParameter>();
	
	public TemplatisedTestComponent(IUITreeElement parent) 
	{
		super(parent);
	}
	
	public String getName()
	{
		return testComponent == null ? super.getName() : testComponent.getName();
	}
	
	public Image getImage()
	{
		return testComponent == null ? super.getImage() : TestSuiteImages.getImage(testComponent);
	}

	
	public void setTestComponent(TEMTestComponent tc)
	{
		testComponent = tc;
		
		children.clear();
		
		try
		{
			ArrayList executeKids = testComponent.getExecute().getAllChildren();
			
			for (int i=0; i<executeKids.size(); i++)
			{
				TEMExecuteChild kid = (TEMExecuteChild)executeKids.get(i);
				
				if (kid instanceof TEMApiCall)
				{
					TEMApiCall call = (TEMApiCall)kid;
					
					ArrayList datas = call.getDatas();
					
					for (int j=0; j<datas.size(); j++)
					{
						TEMData data = (TEMData)datas.get(j);
						
						if (data.getIn() != null && data.getIn().getStringFragments().size() > 0)
						{
							for (int k=0; k<data.getIn().getStringFragments().size(); k++)
							{
								TEMParameter parameter = data.getIn().getStringFragment(k).getParameter();
								
								if (checkParameter(parameter))
									addParameter(parameter);
							}
						}
						else
						{
							TEMParameter parameter = data.getParameter();
							
							if (checkParameter(parameter))
							{
								if (data.getOut() != null)
								{
									outParameters.add(parameter);
								}
								else
								{
									String [][] callDatas = testComponent.getConnector().getCallData(call.getProcedure());

									if (j >= callDatas[0].length || callDatas[3][j].equals("in"))
										addParameter(parameter);
									else
										outParameters.add(parameter);
								}
								
							}
						}
					}
				}
				else if (kid instanceof TEMWait)
				{
					TEMWait wait = (TEMWait)kid;
					
					TEMParameter parameter = wait.getParameter();
					
					if (checkParameter(parameter))
						addParameter(parameter);
				}
			}
		}
		catch (TEMInvalidTestException e)
		{
			e.printStackTrace();
		}
	}
	
	private boolean checkParameter(TEMParameter parameter)
	{
		if (parameter == null)
			return false;
		else if (parameter.getSampledIntent() == TEMSampled.OUT)
			return false;
		else if (parameter.getName().startsWith("P_"))
			return false;
		else if (getTemplatisedParameter(parameter) != null)
			return false;
		else if (outParameters.contains(parameter))
			return false;
		else 
			return true;
	}
	
	private void addParameter(TEMParameter parameter)
	{
		TEMGroup group = parameter.getGroup();
		
		if (group == null)
		{
			children.add(new TemplatisedParameter(this, parameter));
		}
		else
		{
			TemplatisedGroup templatisedGroup = getTemplatisedGroup(group);
			
			if (templatisedGroup == null)
			{
				templatisedGroup = new TemplatisedGroup(this, group);
				children.add(templatisedGroup);
			}
			
			templatisedGroup.addTemplatisedParameter(parameter);
		}
	}
	
	private TemplatisedParameter getTemplatisedParameter(TEMParameter parameter)
	{
		TemplatisedParameter tp = null;

		for (int i=0; i<children.size() && tp==null; i++)
		{
			try
			{
				if (((TemplatisedParameter)children.get(i)).getParameter() == parameter)
					tp = (TemplatisedParameter)children.get(i);
			}
			catch (ClassCastException e)
			{
				tp = ((TemplatisedGroup)children.get(i)).getTemplatisedParameter(parameter);
			}
		}
		
		return tp;
	}

	private TemplatisedGroup getTemplatisedGroup(TEMGroup group)
	{
		TemplatisedGroup tg = null;

		for (int i=0; i<children.size() && tg==null; i++)
		{
			try
			{
				if (((TemplatisedGroup)children.get(i)).getGroup() == group)
					tg = (TemplatisedGroup)children.get(i);
			}
			catch (ClassCastException e){}
		}
		
		return tg;
	}
	
	public ArrayList<TemplatisedParameter> getUngroupedParameters()
	{
		ArrayList<TemplatisedParameter> ungroupedParameters = new ArrayList<TemplatisedParameter>();
		
		for (int i=0; i<children.size(); i++)
			try
			{
				ungroupedParameters.add((TemplatisedParameter)children.get(i));
			}
			catch (ClassCastException e){}
		
		return ungroupedParameters;
	}
	
	public ArrayList<TemplatisedGroup> getGroups()
	{
		ArrayList<TemplatisedGroup> groups = new ArrayList<TemplatisedGroup>();
		
		for (int i=0; i<children.size(); i++)
			try
			{
				groups.add((TemplatisedGroup)children.get(i));
			}
			catch (ClassCastException e){}
		
		return groups;
	}
}
