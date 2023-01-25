package com.scapatech.testeditor;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCasesContainerTest;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMScapaController;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMFinalisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMInitialisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMMark;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMTimer;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMOut;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.utils.Utilities;

public class TestSuiteLabels
{
	public static String getLabel(TEMElement element, boolean full)
	{
		if (element instanceof TEMVariant)
		{
			if (full)
				return TestEditorPlugin.getString("VARIANT_RETURN_VARIANT")+" " + ((TEMVariant)element).getIndex() + " " + TestEditorPlugin.getString("VARIANT_RETURN_OF") + " " + getLabel(element.getParent(), full);
			else
			{
				if (((TEMVariant)element).getValue().equals(""))
					return "" + ((TEMVariant)element).getIndex() + " - " + TestEditorPlugin.getString("GENERIC_RETURN_EMPTY_STRING");
				else
				{
					String value = ((TEMVariant)element).getValue();
					int len = value.length();
					
					if (len > 0)
					{
						TEMElement parent = ((TEMVariant)element).getParent();
						
						if (parent instanceof TEMParameter && ((TEMParameter)parent).getType().equals("SCAPA_ENCRYPTED"))
							value = Utilities.redact(value);
						
						if (len > 64)
							return "" + ((TEMVariant)element).getIndex() + " - " + value.substring(0, 64) + "...";
							
					}
					return "" + ((TEMVariant)element).getIndex() + " - " + value;
				}
			}
		}
		else if (element instanceof TEMApiCall)
		{
			String proc = ConnectorLabels.getProcedure((TEMApiCall)element, ((TEMApiCall)element).getProcedure());
			return full ? TestEditorPlugin.getString("CALL_RETURN_API_CALL", proc) : proc;
		}
		else if (element instanceof TEMTestCase)
		{
			return full ? TestEditorPlugin.getString("MACRO_EDITOR_LABEL", ((TEMTestCase)element).getName()) : ((TEMTestCase)element).getName();
		}
		else if (element instanceof TEMTestCasesContainerTest)
		{
			return full ? TestEditorPlugin.getString("TESTSUITE_EDITOR_LABEL", ((TEMTestCasesContainerTest)element).getName()) : ((TEMTestCasesContainerTest)element).getName();
		}
		else if (element instanceof TEMDistribution)
		{
			return full ? TestEditorPlugin.getString("DISTRIBUTION_EDITOR_LABEL", ((TEMTestCase)element.getParent()).getName()) : TestEditorPlugin.getString("DISTRIBUTION_TREE_LABEL");
		}
		else if (element instanceof TEMScapaController)
		{
			if (full)
			{
				try
				{
					return TestEditorPlugin.getString("SCAPA_CONTROLLER_EDITOR_LABEL", ((TEMScapaController)element).getMacro().getName());
				}
				catch (Exception e)
				{
					return TestEditorPlugin.getString("SCAPA_CONTROLLER_EDITOR_LABEL", "<unknown>");
				}
			}
			else
				return TestEditorPlugin.getString("SCAPA_CONTROLLER_TREE_LABEL");
		}
		else if (element instanceof TEMCluster)
		{
			return full ? TestEditorPlugin.getString("CLUSTER_EDITOR_LABEL") : ((TEMCluster)element).getName();
		}
		else if (element instanceof TEMClusters)
		{
			if (full)
			{
				try
				{
					return TestEditorPlugin.getString("CLUSTERS_EDITOR_LABEL", ((TEMClusters)element).getMacro().getName());
				}
				catch (Exception e)
				{
					return "Client Clusters";
				}
			}
			else
				return TestEditorPlugin.getString("CLUSTERS_TREE_LABEL");
		}
		else if (element instanceof TEMHostName)
		{
			return full ? TestEditorPlugin.getString("HOSTNAME_EDITOR_LABEL") : ((TEMHostName)element).getName();
		}
		else if (element instanceof TEMHost)
		{
			return full ? TestEditorPlugin.getString("HOST_EDITOR_LABEL") + "\"" + ((TEMHost)element).getName() + "\"" : ((TEMHost)element).getNamePortString();
		}
		else if (element instanceof TEMHosts)
		{
			if (full)
			{
				try
				{
					return TestEditorPlugin.getString("HOSTS_EDITOR_LABEL", ((TEMHosts)element).getMacro().getName());
				}
				catch (Exception e)
				{
					return "Client Hosts";
				}
			}
			else
				return TestEditorPlugin.getString("HOSTS_TREE_LABEL");
		}
		else if (element instanceof TEMTestComponent)
		{
			return full ? TestEditorPlugin.getString("TESTCOMPONENT_EDITOR_LABEL", ((TEMTestComponent)element).getName()) : ((TEMTestComponent)element).getName();
		}
		else if (element instanceof TEMTestComponentsContainerTest)
		{
			return full ? TestEditorPlugin.getString("TEST_RETURN_TESTSUITE", ((TEMTestComponentsContainerTest)element).getName()) : ((TEMTestComponentsContainerTest)element).getName();
		}
		else if (element instanceof TEMDeclareSection)
		{
			return TestEditorPlugin.getString("DECLARE_SECTION");
		}
		else if (element instanceof TEMGroup)
		{
			return full ? TestEditorPlugin.getString("GROUP_RETURN_GROUP", ((TEMGroup)element).getName()) : ((TEMGroup)element).getName();
		}
		else if (element instanceof TEMParameter)
		{
			return full ? TestEditorPlugin.getString("PARAMETER_RETURN_PARAMETER", ((TEMParameter)element).getName()) : ((TEMParameter)element).getName();
		}
		else if (element instanceof TEMSampled)
		{
			if (full)
				return TestEditorPlugin.getString("SAMPLED_VALUE_OF") + " " + getLabel(element.getParent(), full);
			else
			{
				if (((TEMSampled)element).getValue().equals(""))
					return TestEditorPlugin.getString("GENERIC_RETURN_EMPTY_STRING");
				else
				{
					String value = ((TEMSampled)element).getValue();
					int len = value.length();
					
					if (len > 0)
					{
						TEMElement parent = ((TEMSampled)element).getParent();
						
						if (parent instanceof TEMParameter && ((TEMParameter)parent).getType().equals(XMLHolder.SCAPA_ENC_TYPE))
							value = Utilities.redact(value);
						
						if (len > 64)
							return value.substring(0, 64) + "...";
					}
					
					return value;
				}
			}
		}
		else if (element instanceof TEMExecute)
		{
			return TestEditorPlugin.getString("GENERIC_RETURN_EXECUTE_SECTION");
		}
		else if (element instanceof TEMExecuteLoopSection)
		{
			return TestEditorPlugin.getString("EXECUTE_LOOP_SECTION_RTRN_MAIN_LOOP");			
		}
		else if (element instanceof TEMFinalisationSection)
		{
			return TestEditorPlugin.getString("FINALISATION_SECTION_FINAL");
		}
		else if (element instanceof TEMInitialisationSection)
		{
			return TestEditorPlugin.getString("INITIALISATION_SECTION_RTRN_INIT");			
		}
		else if (element instanceof TEMPairedMarker)
		{
			if (element instanceof TEMMark)
			{
				return (((TEMMark)element).getType() == TEMPairedMarker.START ? TestEditorPlugin.getString("GENERIC_RETURN_START") : TestEditorPlugin.getString("GENERIC_RETURN_FINISH")) + TestEditorPlugin.getString("MARK_RETURN_EXECUTE_LOOP");
			}
			else if (element instanceof TEMTimer)
			{
				TEMTimer timer = (TEMTimer)element;
				
				if (timer.prefersCollapsed() && timer.isCollapsible())
					return full ? (timer.isTimed() ? "Timed " : "") + "Sub-Sequence - \"" + timer.getName() + "\"" : timer.getName();
				else 
					return getFlattenedTimerLabel(timer, full);
			}
			else
				return TestEditorPlugin.getString("PAIRED_MARKER_RTRN_ABSTRACT_MARK");
		}
		else if (element instanceof TEMWait)
		{
			if (full)
				return TestEditorPlugin.getString("WAIT_RETURN_WAIT_SLEEP");
			else
			{
				TEMWait wait = (TEMWait)element;
				return TestEditorPlugin.getString("WAIT_RETURN_WAIT") + " " + (wait.getParameter() == null ? wait.getDuration() + " " + TestEditorPlugin.getString("GENERIC_MS_LABEL") : TestEditorPlugin.getString("WAIT_RETURN_PARAMETERISED"));
			}
		}
		else if (element instanceof TEMData)
		{
			TEMData data = (TEMData)element;
			String name = data.getName();
			String nameApp = data.getNameApp();
			String procedure = ((TEMApiCall)data.getParent()).getProcedure();
			
			String basic = "";
			
			if (name != null && name.length() > 0)
				basic = ConnectorLabels.getData(data, procedure, name);
			else if (nameApp != null && nameApp.length() > 0)
				basic = ConnectorLabels.getData(data, procedure, nameApp);
			else
				basic = ConnectorLabels.getData(data, procedure, data.getDescription());
			
			return full ? data.getIntentDescription() + " " + TestEditorPlugin.getString("DATA_RETURN_ARGUMENT", basic) : basic;
		}
		else if (element instanceof TEMIn)
		{
			return TestEditorPlugin.getString("GENERIC_TYPE_IN");
		}
		else if (element instanceof TEMOut)
		{
			return TestEditorPlugin.getString("GENERIC_TYPE_OUT");			
		}
		else if (element instanceof TEMStringFragment)
		{
			/*
			if (full)
				return TestEditorPlugin.getString("STRING_FRAGMENT_RETURN_STR_FRAG");
			else
			{
				if (((TEMStringFragment)element).getValue().equals(""))
					return "" + (((TEMStringFragment)element).getIndex() +  1) + " - " + TestEditorPlugin.getString("GENERIC_RETURN_EMPTY_STRING");
				else
					try
					{
							return "" + (((TEMStringFragment)element).getIndex() + 1) + " - " + ((TEMStringFragment)element).getValue().substring(0, 64) + "...";
					}
					catch (Exception e)
					{
						return "" + (((TEMStringFragment)element).getIndex() + 1) + " - " + ((TEMStringFragment)element).getValue();
					}
			}
			*/
			
			return full ? TestEditorPlugin.getString("STRING_FRAGMENT_RETURN_STR_FRAG") : TestEditorPlugin.getString("STRING_FRAGMENT_RETURN_FRAG") + " " + (((TEMStringFragment)element).getIndex() + 1);
		}
		
		return TestEditorPlugin.getString("TESTSUITE_ELEMENT_RETURN_DEFAULT_TREE");
	}
	
	public static String getFlattenedTimerLabel(TEMTimer timer, boolean full)
	{
		return getFlattenedTimerTypeLabel(timer) + " - " + (full ? "\"" + timer.getName() + "\"" : timer.getName());
		//return (timer.getType() == PairedMarker.START ? TestEditorPlugin.getString("GENERIC_RETURN_START") : TestEditorPlugin.getString("GENERIC_RETURN_FINISH")) + " " + (timer.isTimed() ? TestEditorPlugin.getString("TIMER_RETURN_TIMER") : TestEditorPlugin.getString("GENERIC_SUB_SEQUENCE")) + " - " + (full ? "\"" + timer.getName() + "\"" : timer.getName());
	}
	
	public static String getFlattenedTimerTypeLabel(TEMTimer timer)
	{
		return (timer.getType() == TEMPairedMarker.START ? TestEditorPlugin.getString("GENERIC_RETURN_START") : TestEditorPlugin.getString("GENERIC_RETURN_FINISH")) + " " + (timer.isTimed() ? TestEditorPlugin.getString("TIMER_RETURN_TIMER") : TestEditorPlugin.getString("GENERIC_SUB_SEQUENCE"));
	}

	public static String getTypeLabel(TEMElement element)
	{
		if (element instanceof TEMTestCase)
		{
			return TestEditorPlugin.getString("GENERIC_TEXT_TESTCASE");
		}
		else if (element instanceof TEMTestCasesContainerTest)
		{
			return TestEditorPlugin.getString("GENERIC_TEXT_TESTSUITE");
		}
		else if (element instanceof TEMDistribution)
		{
			return TestEditorPlugin.getString("DISTRIBUTION_TREE_LABEL");
		}
		else if (element instanceof TEMScapaController)
		{
			return TestEditorPlugin.getString("SCAPA_CONTROLLER_TREE_LABEL");
		}
		else if (element instanceof TEMCluster)
		{
			return TestEditorPlugin.getString("GENERIC_CLUSTER_LABEL");
		}
		else if (element instanceof TEMClusters)
		{
			return TestEditorPlugin.getString("GENERIC_CLUSTERS_LABEL");
		}
		else if (element instanceof TEMHostName)
		{
			return TestEditorPlugin.getString("HOSTNAME_EDITOR_LABEL");
		}
		else if (element instanceof TEMHost)
		{
			return TestEditorPlugin.getString("HOST_TREE_LABEL");
		}
		else if (element instanceof TEMHosts)
		{
			return TestEditorPlugin.getString("HOSTS_TREE_LABEL");
		}
		else if (element instanceof TEMTestComponent)
		{
			return TestEditorPlugin.getString("GENERIC_COMPONENT");
		}
		else if (element instanceof TEMTestComponentsContainerTest)
		{
			return TestEditorPlugin.getString("GENERIC_TEXT_TESTSUITE");
		}
		else if (element instanceof TEMDeclareSection)
		{
			return TestEditorPlugin.getString("DECLARE_SECTION");
		}
		else if (element instanceof TEMGroup)
		{
			return TestEditorPlugin.getString("GENERIC_GROUP_LABEL");
		}
		else if (element instanceof TEMParameter)
		{
			return TestEditorPlugin.getString("GENERIC_PARAMETER_LABEL");
		}
		else if (element instanceof TEMSampled)
		{
			return TestEditorPlugin.getString("GENERIC_SAMPLED_LABEL");
		}
		else if (element instanceof TEMVariant)
		{
			return TestEditorPlugin.getString("GENERIC_VARIANT_LABEL");
		}
		else if (element instanceof TEMExecute)
		{
			return TestEditorPlugin.getString("GENERIC_RETURN_EXECUTE_SECTION");
		}
		else if (element instanceof TEMExecuteLoopSection)
		{
			return TestEditorPlugin.getString("EXECUTE_LOOP_SECTION_RTRN_MAIN_LOOP");			
		}
		else if (element instanceof TEMFinalisationSection)
		{
			return TestEditorPlugin.getString("FINALISATION_SECTION_FINAL");
		}
		else if (element instanceof TEMInitialisationSection)
		{
			return TestEditorPlugin.getString("INITIALISATION_SECTION_RTRN_INIT");			
		}
		else if (element instanceof TEMPairedMarker)
		{
			if (element instanceof TEMMark)
			{
				return (((TEMMark)element).getType() == TEMPairedMarker.START ? TestEditorPlugin.getString("GENERIC_RETURN_START") : TestEditorPlugin.getString("GENERIC_RETURN_FINISH")) + TestEditorPlugin.getString("MARK_RETURN_EXECUTE_LOOP");
			}
			else if (element instanceof TEMTimer)
			{
				TEMTimer timer = (TEMTimer)element;
				
				if (timer.prefersCollapsed() && timer.isCollapsible())
					return (timer.isTimed() ? "Timed" : "") + " Sub-Sequence";
				else 
					return getFlattenedTimerTypeLabel(timer);
			}
			else
				return TestEditorPlugin.getString("PAIRED_MARKER_RTRN_ABSTRACT_MARK");
		}
		else if (element instanceof TEMWait)
		{
			return TestEditorPlugin.getString("WAIT_RETURN_WAIT");
		}
		else if (element instanceof TEMApiCall)
		{
			return TestEditorPlugin.getString("GENERIC_API_LABEL");
		}
		else if (element instanceof TEMData)
		{
			return ((TEMData)element).getIntentDescription() + " " + TestEditorPlugin.getString("ARGUMENT");
		}
		else if (element instanceof TEMIn)
		{
			return TestEditorPlugin.getString("GENERIC_TYPE_IN");
		}
		else if (element instanceof TEMOut)
		{
			return TestEditorPlugin.getString("GENERIC_TYPE_OUT");			
		}
		else if (element instanceof TEMStringFragment)
		{
			return TestEditorPlugin.getString("STRING_FRAGMENT_RETURN_STR_FRAG");
		}
		
		return TestEditorPlugin.getString("TESTSUITE_ELEMENT_RETURN_DEFAULT_TREE");
	}
	
}
