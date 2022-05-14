package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.ArrayList;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMScapaController;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponent;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.testcase.actions.ImportHostsAction;
import com.scapatech.testeditor.widgets.taskbench.testcase.actions.RefreshValidationStatusAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.CollapseWaitsAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.DeleteTimersAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.DeleteWaitsAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.DiscoverTimedEventsAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.DocumentationAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ExportTaskAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ExportVariantsAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ImportGeneratedWaitTimeVariants;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ImportTaskAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ImportVariantsAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ParameteriseWaitTimesAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.ResetWaitsAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.RestoreAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.SetTimersFlatViewAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.SetTimersTreeViewAction;

public class TestSuiteCustomActions
{
	public static ArrayList getActions(TEMElement element, ScapaTreeSection section)
	{
		ArrayList actions = new ArrayList();
		
		if (element instanceof TEMDistribution)
		{
			actions.add(new RefreshValidationStatusAction((TEMDistribution)element, section));
		}
		else if (element instanceof TEMScapaController)
		{
			actions.add(new RefreshValidationStatusAction((TEMScapaController)element, section));	
		}
		else if (element instanceof TEMHost)
		{
			actions.add(new RefreshValidationStatusAction((TEMHost)element, section));
		}
		else if (element instanceof TEMHosts)
		{
			actions.add(new ImportHostsAction((TEMHosts)element, section));
			actions.add(new RefreshValidationStatusAction((TEMHosts)element, section));
		}
		else if (element instanceof TEMTestComponent)
		{
			actions.add(new ImportTaskAction((TEMTestComponent)element, section));
			actions.add(new ExportTaskAction((TEMTestComponent)element, section));
			if (element instanceof ResourceBasedTestComponent)
				actions.add(new RestoreAction((TEMTestComponent)element, section));
			
			//if (TestEditorPlugin.DBG.check("show_xml"))
			//	actions.add(new ExternaliseStringsAction((TestComponent)element, section));
		}
		else if (element instanceof TEMDeclareSection)
		{
			if (((TEMDeclareSection)element).getAllParameters().size() > 0)
				actions.add(new ImportVariantsAction((TEMDeclareSection)element, section));
		}
		else if (element instanceof TEMGroup)
		{
			if (((TEMGroup)element).getParameters().size() > 0)
			{
				actions.add(new ImportVariantsAction((TEMGroup)element, section));
				actions.add(new ExportVariantsAction((TEMGroup)element, section));
				actions.add(new ImportGeneratedWaitTimeVariants((TEMGroup)element, section));
			}
		}
		else if (element instanceof TEMParameter)
		{
			actions.add(new ImportVariantsAction((TEMParameter)element, section));
			if (((TEMParameter)element).getGroup() != null)
				actions.add(new ExportVariantsAction((TEMParameter)element, section));
			actions.add(new ImportGeneratedWaitTimeVariants((TEMParameter)element, section));

			/*
			try
			{
				if (((Parameter)element).getConnector().getApplicationName().equals("com.eu.panacea.peregrine.arsystem"))
					actions.add(new RemedyImportVariantsAction((Parameter)element, section));
			}
			catch (InvalidTestSuiteException e){}
			*/
		}
		else if (element instanceof TEMExecute)
		{
			actions.add(new ParameteriseWaitTimesAction((TEMExecute)element, section));
			actions.add(new CollapseWaitsAction((TEMExecute)element, section));
			actions.add(new DeleteWaitsAction((TEMExecute)element, section));
			actions.add(new ResetWaitsAction((TEMExecute)element, section));
			actions.add(new DiscoverTimedEventsAction((TEMExecute)element, section));
			actions.add(new DeleteTimersAction((TEMExecute)element, section));
			actions.add(new SetTimersTreeViewAction((TEMExecute)element, section));
			actions.add(new SetTimersFlatViewAction((TEMExecute)element, section));
		}
		else if (element instanceof TEMExecuteSection)
		{
			actions.add(new ParameteriseWaitTimesAction((TEMExecuteSection)element, section));
			actions.add(new CollapseWaitsAction((TEMExecuteSection)element, section));
			actions.add(new DeleteWaitsAction((TEMExecuteSection)element, section));
			actions.add(new ResetWaitsAction((TEMExecuteSection)element, section));
			
			if (element instanceof TEMExecuteLoopSection)
			{
				actions.add(new DiscoverTimedEventsAction((TEMExecuteLoopSection)element, section));
				actions.add(new DeleteTimersAction((TEMExecuteLoopSection)element, section));
			}
				
			actions.add(new SetTimersTreeViewAction((TEMExecuteSection)element, section));
			actions.add(new SetTimersFlatViewAction((TEMExecuteSection)element, section));
		}
		else if (element instanceof TEMApiCall)
		{
			if (element instanceof TEMTestComponentElement)
				actions.add(new DocumentationAction((TEMTestComponentElement)element, section));
		}

		return actions;
	}
}
