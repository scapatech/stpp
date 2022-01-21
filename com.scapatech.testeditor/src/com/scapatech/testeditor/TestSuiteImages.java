package com.scapatech.testeditor;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCasesContainerTest;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMScapaController;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMAllHostsCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMCluster;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMClusters;
import com.scapatech.controller.testeditmodel.testcase.distribution.clusters.TEMHostName;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMInstanceHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMMachineHost;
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
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmComponent;

public class TestSuiteImages
{
	public static Image getImage(TEMElement element)
	{
		return TestEditorImageManager.INSTANCE.getImage(getImageID(element));
	}
	
	private static String getImageID(TEMElement element)
	{	
		if (element instanceof TEMTestComponent)
		{
			try
			{
				//return ((TEMTestComponent)element).isWorkflow() ? TestEditorImageManager.IMG_WORKFLOW : TestEditorImageManager.IMG_COMPONENT;
				return CtmComponent.getImage(((TEMTestComponent)element).isWorkflow(), ((TEMTestComponent)element).getExecute().getDeprecated());
			}
			catch (TEMInvalidTestException e)
			{
				return TestEditorImageManager.IMG_COMPONENT_ERROR;
			}
		}
		else if (element instanceof TEMTestComponentsContainerTest)
			return TestEditorImageManager.IMG_TEST;
		else if (element instanceof TEMDeclareSection)
			return TestEditorImageManager.IMG_DECLARE;
		else if (element instanceof TEMGroup)
			return TestEditorImageManager.IMG_GROUP;
		else if (element instanceof TEMParameter)
			return TestEditorImageManager.IMG_PARAMETER;
		else if (element instanceof TEMSampled)
			return TestEditorImageManager.IMG_SAMPLED;
		else if (element instanceof TEMVariant)
			return TestEditorImageManager.IMG_VARIANT;
		else if (element instanceof TEMApiCall)
		{
			if (((TEMApiCall)element).isDeprecated())
			{
				return ((TEMApiCall)element).isNoop() ? TestEditorImageManager.IMG_API_ERROR : TestEditorImageManager.IMG_API_WARNING;
			}
			else
			{
				TEMElement parent = element.getParent();
				if (parent != null)
				{
					if (parent instanceof TEMInitialisationSection)
						return TestEditorImageManager.IMG_API_INITIALISE;
					else if (parent instanceof TEMFinalisationSection)
						return TestEditorImageManager.IMG_API_FINALISE;
					else
						return TestEditorImageManager.IMG_API_MAINLOOP;
				}
				
				return TestEditorImageManager.IMG_API;
			}
		}
		else if (element instanceof TEMData)
			return getDataImageID((TEMData)element);
		else if (element instanceof TEMIn)
			return getInImageID((TEMIn)element);
		else if (element instanceof TEMOut)
			return getOutImageID((TEMOut)element);
		else if (element instanceof TEMStringFragment)
			return getStringFragmentImageID((TEMStringFragment)element);
		else if (element instanceof TEMExecute)
			return TestEditorImageManager.IMG_EXECUTE;
		else if (element instanceof TEMExecuteLoopSection)
			return TestEditorImageManager.IMG_LOOP;
		else if (element instanceof TEMFinalisationSection)
			return TestEditorImageManager.IMG_FINALISE;
		else if (element instanceof TEMInitialisationSection)
			return TestEditorImageManager.IMG_INITIALISE;
		else if (element instanceof TEMMark)
			return getMarkImageID((TEMMark)element);
		else if (element instanceof TEMTimer)
			return getTimerImageID((TEMTimer)element);
		else if (element instanceof TEMPairedMarker)
			return TestEditorImageManager.IMG_MARK;
		else if (element instanceof TEMWait)
			return getWaitImageID((TEMWait)element);
		
		else if (element instanceof TEMTestCase)
			return TestEditorImageManager.IMG_MACRO;
		else if (element instanceof TEMTestCasesContainerTest)
			return TestEditorImageManager.IMG_TEST;
		else if (element instanceof TEMAllHostsCluster)
			return TestEditorImageManager.IMG_ALL_HOSTS_CLUSTER;
		else if (element instanceof TEMCluster)
			return TestEditorImageManager.IMG_CLUSTER;
		else if (element instanceof TEMClusters)
			return TestEditorImageManager.IMG_CLUSTERS;
		else if (element instanceof TEMHostName)
			return TestEditorImageManager.IMG_MACHINEHOST;
		else if (element instanceof TEMInstanceHost)
			return TestEditorImageManager.IMG_INSTANCEHOST;
		else if (element instanceof TEMMachineHost)
			return TestEditorImageManager.IMG_MACHINEHOST;
		else if (element instanceof TEMHost)
			return TestEditorImageManager.IMG_HOST;
		else if (element instanceof TEMHosts)
			return TestEditorImageManager.IMG_DISTRIBUTION;
		else if (element instanceof TEMDistribution)
			return TestEditorImageManager.IMG_DISTRIBUTION;
		else if (element instanceof TEMScapaController)
			return TestEditorImageManager.IMG_HOST;
		else
			return TestEditorImageManager.IMG_SCAPA_RED;		
	}
	

	public static Image getFlattenedTimerImage(TEMTimer timer)
	{
		return TestEditorImageManager.INSTANCE.getImage(getFlattenedTimerImageID(timer));
	}
	
	private static String getDataImageID(TEMData data)
	{
		TEMIn in = data.getIn();
		TEMOut out = data.getOut();
		boolean isExtra = data.isExtra();
		
		if (data.hasChildren())
		{
			return isExtra ? TestEditorImageManager.IMG_COMPLEX_EXTRA : TestEditorImageManager.IMG_COMPLEX;
		}
		else
		{
			if (in != null && out != null)
			{
				if (in.getParameter() == null && out.getParameter() == null)
				{
					return isExtra ? TestEditorImageManager.IMG_INOUT_EXTRA : TestEditorImageManager.IMG_INOUT;
				}
				else if (in.getParameter() != null && out.getParameter() != null)
				{
					if (in.getParameter().getVariants().size() > 1)
						return isExtra ? TestEditorImageManager.IMG_INOUT_PARAMETERISED_EXTRA : TestEditorImageManager.IMG_INOUT_PARAMETERISED;
					else
						return isExtra ? TestEditorImageManager.IMG_INOUT_SAMPLED_EXTRA : TestEditorImageManager.IMG_INOUT_SAMPLED;
				}
				else if (in.getParameter() == null)
				{
					if (out.getParameter().getVariants().size() > 1)
						return isExtra ? TestEditorImageManager.IMG_INOUT_OUT_PARAMETERISED_EXTRA : TestEditorImageManager.IMG_INOUT_OUT_PARAMETERISED;
					else
						return isExtra ? TestEditorImageManager.IMG_INOUT_OUT_SAMPLED_EXTRA : TestEditorImageManager.IMG_INOUT_OUT_SAMPLED;
				}
				else
				{
					if (in.getParameter().getVariants().size() > 1)
						return isExtra ? TestEditorImageManager.IMG_INOUT_IN_PARAMETERISED_EXTRA : TestEditorImageManager.IMG_INOUT_IN_PARAMETERISED;
					else
						return isExtra ? TestEditorImageManager.IMG_INOUT_IN_SAMPLED_EXTRA : TestEditorImageManager.IMG_INOUT_IN_SAMPLED;
				}
			}
			else if (in == null)
			{
				return getImageID(out);
			}
			else if (out == null)
			{
				return getImageID(in);
			}
			else
			{
				return TestEditorImageManager.IMG_SCAPA_BLUE;
			}
		}
	}
	
	private static String getInImageID(TEMIn in)
	{
		TEMParameter parameter = in.getParameter();
		int presentationIntent = in.getPresentationIntent();
		boolean isExtra = in.getData().isExtra();
		
		if (parameter == null)
		{
			if (presentationIntent != TEMData.IN)
				return presentationIntent == TEMData.OUT ? TestEditorImageManager.IMG_OUT : TestEditorImageManager.IMG_INOUT;
			else
				return isExtra ? TestEditorImageManager.IMG_IN_EXTRA : TestEditorImageManager.IMG_IN;
		}
		else
		{
			if (presentationIntent != TEMData.IN)
			{
				if (parameter.getVariants().size() > 1 && parameter.getGroup() != null)
					return presentationIntent == TEMData.OUT ? TestEditorImageManager.IMG_OUT_PARAMETERISED : TestEditorImageManager.IMG_INOUT_PARAMETERISED;
				else
					return presentationIntent == TEMData.OUT ? TestEditorImageManager.IMG_OUT_SAMPLED : TestEditorImageManager.IMG_INOUT_SAMPLED;
			}
			else
			{
				if (parameter.getVariants().size() > 1 && parameter.getGroup() != null)
					return isExtra ? TestEditorImageManager.IMG_IN_PARAMETERISED_EXTRA : TestEditorImageManager.IMG_IN_PARAMETERISED;
				else
					return isExtra ? TestEditorImageManager.IMG_IN_SAMPLED_EXTRA : TestEditorImageManager.IMG_IN_SAMPLED;
			}
		}
	}
	
	private static String getOutImageID(TEMOut out)
	{
		TEMParameter parameter = out.getParameter();
		boolean isExtra = out.getData().isExtra();
		
		if (parameter == null)
		{
			return isExtra ? TestEditorImageManager.IMG_OUT_EXTRA : TestEditorImageManager.IMG_OUT;
		}
		else
		{
			return isExtra ? TestEditorImageManager.IMG_OUT_SAMPLED_EXTRA : TestEditorImageManager.IMG_OUT_SAMPLED;
		}
	}
	
	private static String getStringFragmentImageID(TEMStringFragment stringFragment)
	{
		TEMParameter parameter = stringFragment.getParameter();
		boolean isExtra = stringFragment.getData().isExtra();
		
		if (parameter == null)
		{
			return isExtra ? TestEditorImageManager.IMG_INSTRING_EXTRA : TestEditorImageManager.IMG_INSTRING;
		}
		else
		{
			if (parameter.getVariants().size() > 1)
				return isExtra ? TestEditorImageManager.IMG_INSTRING_PARAMETERISED_EXTRA : TestEditorImageManager.IMG_INSTRING_PARAMETERISED;
			else
				return isExtra ? TestEditorImageManager.IMG_INSTRING_SAMPLED_EXTRA : TestEditorImageManager.IMG_INSTRING_SAMPLED;
		}
	}
	
	private static String getMarkImageID(TEMMark mark)
	{
		if (mark.getType() == TEMMark.START)
			return TestEditorImageManager.IMG_MARK_START;
		else
			return TestEditorImageManager.IMG_MARK_FINISH;
	}
	
	private static String getTimerImageID(TEMTimer timer)
	{
		if (timer.prefersCollapsed() && timer.isCollapsible())
			return timer.isTimed() ? TestEditorImageManager.IMG_TIMER : TestEditorImageManager.IMG_SUBSEQUENCE;
		else
			return getFlattenedTimerImageID(timer);
	}
	
	private static String getFlattenedTimerImageID(TEMTimer timer)
	{
		return timer.getType() == TEMTimer.START ? (timer.isTimed() ? TestEditorImageManager.IMG_START_TIMER : TestEditorImageManager.IMG_START_TIMER_OFF) : (timer.isTimed() ? TestEditorImageManager.IMG_STOP_TIMER : TestEditorImageManager.IMG_STOP_TIMER_OFF);
	}
	
	private static String getWaitImageID(TEMWait wait)
	{
		if (wait.getParameter() == null)
			return TestEditorImageManager.IMG_SLEEP;
		else
			return TestEditorImageManager.IMG_SLEEP_PARAMETERISED;
	}
}
