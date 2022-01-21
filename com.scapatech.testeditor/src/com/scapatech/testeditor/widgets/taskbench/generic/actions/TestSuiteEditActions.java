package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCasesContainerTest;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMAllHostsCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMInstanceHost;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

public class TestSuiteEditActions
{
	public static ArrayList getActions(TEMElement element, ScapaTreeSection section)
	{
		ArrayList actions = new ArrayList();
		
		if (element instanceof TEMTestCase)
		{
			addStandardEditActions(actions, element, section, true, false);
		}
		else if (element instanceof TEMTestCasesContainerTest)
		{
			addStandardEditActions(actions, element, section, false, false);
		}
		else if (element instanceof TEMTestComponent)
		{
			actions.add(new SearchAction(element, section));
			//addStandardEditActions(actions, element, section, true, true);
		}
		else if (element instanceof TEMTestComponentsContainerTest)
		{
			addStandardEditActions(actions, element, section, false, true);
		}
		else if (element instanceof TEMDeclareSection)
		{
			addStandardEditActions(actions, element, section, false, true);
		}
		else if (element instanceof TEMGroup)
		{
			addStandardEditActions(actions, element, section, true, true);
		}
		else if (element instanceof TEMParameter)
		{
			addStandardEditActions(actions, element, section, true, true);
		}
		else if (element instanceof TEMSampled)
		{
			actions.add(new SearchAction(element, section));
		}
		else if (element instanceof TEMVariant)
		{
			addStandardEditActions(actions, element, section, true, true);
		}
		else if (element instanceof TEMExecute)
		{
			actions.add(new SearchAction(element, section));
		}
		else if (element instanceof TEMExecuteChild)
		{
			if (element instanceof TEMPairedMarker)
			{
				actions.add(new RemoveAction(element, section));
				actions.add(new PasteAction(element, section));	
			}
			else
				addStandardEditActions(actions, element, section, true, true);
		}
		else if (element instanceof TEMExecuteSection)
		{
			addStandardEditActions(actions, element, section, false, true);
		}
		else if (element instanceof TEMData)
		{
			if (((TEMData)element).isExtra())
				actions.add(new RemoveAction(element, section));
			actions.add(new SearchAction(element, section));
		}
		else if (element instanceof TEMIntent)
		{
			if (element instanceof TEMStringFragment)
				actions.add(new RemoveAction(element, section));
			actions.add(new SearchAction(element, section));
		}
		else if (element instanceof TEMCluster)
		{
			if (!(element instanceof TEMAllHostsCluster))
				actions.add(new RemoveAction(element, section));
		}
		else if (element instanceof TEMClusters)
		{
			addStandardEditActions(actions, element, section, false, false);
		}
		else if (element instanceof TEMHostName)
		{
			TEMHostName hostName = (TEMHostName)element;
			
			if (((TEMCluster)hostName.getParent()).getHostNames().size() != 1 && !(hostName.getParent() instanceof TEMAllHostsCluster)) 
				actions.add(new RemoveAction(element, section));
		}
		else if (element instanceof TEMHost)
		{
			if (!(element instanceof TEMInstanceHost))
				addStandardEditActions(actions, element, section, true, false);
		}
		else if (element instanceof TEMHosts)
		{
			addStandardEditActions(actions, element, section, false, false);
		}
		
		if (TestEditorPlugin.DBG.check("show_xml"))
			actions.add(new ShowXMLAction(element, section));
		
		return actions;
	}
	
	public static void addStandardEditActions(ArrayList actions, TEMElement element, ScapaTreeSection section, boolean full, boolean search)
	{
		if (full)
		{
			actions.add(new RemoveAction(element, section));
			actions.add(new CutAction(element, section));		
			actions.add(new CopyAction(element, section));
		}
		actions.add(new PasteAction(element, section));
		if (search)
			actions.add(new SearchAction(element, section));
	}
}
