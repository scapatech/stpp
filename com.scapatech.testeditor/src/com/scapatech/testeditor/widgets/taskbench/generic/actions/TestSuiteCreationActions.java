package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMAllHostsCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.testcase.actions.AddHostToClusterAction;
import com.scapatech.testeditor.widgets.taskbench.testcase.actions.NewClusterAction;
import com.scapatech.testeditor.widgets.taskbench.testcase.actions.NewHostAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.FragmentAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewCallAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewDataAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewFragmentAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewGroupAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewParameterAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewVariantAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.NewWaitAction;

public class TestSuiteCreationActions
{
	public static ArrayList getActions(TEMElement element, ScapaTreeSection section)
	{
		ArrayList actions = new ArrayList();
		
		if (element instanceof TEMDeclareSection)
		{
			actions.add(new NewGroupAction((TEMDeclareSection)element, section));
			actions.add(new NewParameterAction((TEMDeclareSection)element, section));
		}
		else if (element instanceof TEMGroup)
		{
			actions.add(new NewGroupAction((TEMGroup)element, section));
			actions.add(new NewParameterAction((TEMGroup)element, section));
		}
		else if (element instanceof TEMParameter)
		{
			actions.add(new NewParameterAction((TEMParameter)element, section));
			actions.add(new NewVariantAction((TEMParameter)element, section));
		}
		else if (element instanceof TEMVariant)
		{
			actions.add(new NewVariantAction((TEMVariant)element, section));
		}
		else if (element instanceof TEMExecuteChild)
		{
			if (element instanceof TEMTimer)
			{
				TEMTimer timer = (TEMTimer)element;
				if (timer.isCollapsible())
				{
					actions.add(new NewCallAction(timer, section, true));
					actions.add(new NewWaitAction(timer, section, true));
				}
			}

			actions.add(new NewCallAction((TEMExecuteChild)element, section, false));
			actions.add(new NewWaitAction((TEMExecuteChild)element, section, false));
			
			if (element instanceof TEMApiCall)
			{
				try
				{
					TEMApiCall call = (TEMApiCall)element;
					if (call.getConnector().isProcedureArgListVariable(call.getProcedure()))
						actions.add(new NewDataAction(call, section));
				}
				catch (TEMInvalidTestException e){}
			}
		}
		else if (element instanceof TEMExecuteSection)
		{
			actions.add(new NewCallAction((TEMExecuteSection)element, section, true));
			actions.add(new NewWaitAction((TEMExecuteSection)element, section, true));
		}
		else if (element instanceof TEMData)
		{
			TEMData data = (TEMData)element;
			try
			{
				if (data.getConnector().areTypesEquivalent(data.getType(), "string"))
				{
					if (data.getOut() == null && data.getIn() != null)
					{
						if (data.getIn().getPresentationIntent() == TEMData.IN)
						{
							actions.add(new FragmentAction(data, section));
							
							if (data.getIn().hasChildren())
							{
								actions.add(new NewFragmentAction(data, section));
							}
						}
					}
				}
			}
			catch (TEMInvalidTestException e){}
			
			if (data.isExtra())
				actions.add(new NewDataAction(data, section));
		}
		else if (element instanceof TEMStringFragment)
		{
			actions.add(new NewFragmentAction((TEMStringFragment)element, section));
		}
		else if (element instanceof TEMHosts)
		{
			actions.add(new NewHostAction((TEMHosts)element, section));
		}
		else if (element instanceof TEMCluster)
		{
			if (!(element instanceof TEMAllHostsCluster))
				actions.add(new AddHostToClusterAction((TEMCluster)element, section));			
			
		}
		else if (element instanceof TEMClusters)
		{
			actions.add(new NewClusterAction((TEMClusters)element, section));
		}
		
		return actions;
	}
}
