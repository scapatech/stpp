package com.scapatech.testeditor.widgets.controllers.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testruntimemodel.macros.Macro;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.model.CtmException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.widgets.dialogs.BooleanDialog;
import com.scapatech.ui.widgets.verifylisteners.FloatVerifyListener;
import com.scapatech.ui.widgets.verifylisteners.IntegerVerifyListener;
import com.scapatech.utils.logger.LogStack;

public class RuntimeControlAction extends Action
{
	ControlView controlView;
	ControllersTree controllersTree;
	CtmRun ctmRun;
	String componentName;
	int metric;
	String metricName;
	
	ScapaJapiTestController testController;
	ScapaJapiTestControllerComponent component;
	
	public RuntimeControlAction(ControlView controlView, ControllersTree controllersTree, CtmRun run, String componentName, int metric)
	{
		super();
		
		this.controlView = controlView;
		this.controllersTree = controllersTree;
		this.ctmRun = run;
		this.componentName = componentName;
		this.metric = metric;
		
		switch (metric)
		{
		case Macro.MODE:
			metricName = "Drive-Mode";
			break;
		case Macro.CONTROL_CONCURRENCY:
			metricName = "Driving-Concurrency";
			break;
		case Macro.CONTROL_PERIOD:
			metricName = "Driving-Period";
			break;
		case Macro.RAMP:
			metricName = "Ramp-Mode";
			break;
		case Macro.AUTO_RAMP:
			metricName = "AutoRamping-ResponseTime-Multiplier";
			break;
		case Macro.USER_RAMP:
			metricName = "UserRamping-Period";
			break;
		case Macro.THINK:
			metricName = "Sleep-Time";
			break;
		case Macro.WAIT_MULT:
			metricName = "Script-Sleep-Multiplier";
			break;
		}
		
		setText("Set " + metricName);
	}
	
	public void run()
	{
		LogStack logStack = new LogStack(this, metricName + "_run()");
		boolean useConch = false;
		boolean conchRequested = false;
		
		try
		{
			if (useConch)
			{
				controllersTree.getCtmControllers().requestConch(logStack.methodDesc());
				conchRequested = true;
			}
			
			String metricValue = "";
			boolean refreshActionsAfterwards = false;
			
			try
			{
				testController = ctmRun.getScapaJapiController().testControllerConnect(ctmRun.getLatestTestControllerPort(logStack));
				component = testController.getTestComponent(componentName);
				// TODO - Check if we might leak TestComponent handles in native Scapa API code here, i.e. when does the TestComponent handle get released...shouldn't it be automatically released when the java ScapaJapiTestControllerComponent object is disposed??
	
				String title = "Test Component '" + componentName + "'";
				
				if (metric == Macro.MODE || metric == Macro.RAMP)
				{
					boolean oldValue = metric == Macro.MODE ? component.getDriveByConcurrency() : component.getAutoRamp();
					
					BooleanDialog dialog = new BooleanDialog(controllersTree.getShell(), title, metric == Macro.MODE ? "Drive-By-Concurrency" : "Auto-Ramping", metric == Macro.MODE ? "Drive-By-Throughput" : "User-Ramping", oldValue);
					dialog.open();
					if (dialog.getReturnCode() == InputDialog.OK)
					{
						boolean newValue = dialog.getResult();
						
						if ((refreshActionsAfterwards = newValue != oldValue))
							if (metric == Macro.MODE)
								component.setDriveByConcurrency(newValue);
							else
								component.setAutoRamp(newValue);
					}
				}
				else
				{
					switch (metric)
					{
						case Macro.CONTROL_CONCURRENCY:
							metricValue = "" + component.getDrivingConcurrency();
							break;
						case Macro.CONTROL_PERIOD:
							metricValue = "" + component.getDrivingPeriod();
							break;
						case Macro.AUTO_RAMP:
							metricValue = "" + component.getConcurrencyAutoRampMultiplier();
							break;
						case Macro.USER_RAMP:
							metricValue = "" + component.getConcurrencyUserRampPeriod();
							break;
						case Macro.THINK:
							metricValue = "" + component.getSimulatedWaitTime();
							break;
						case Macro.WAIT_MULT:
							metricValue = "" + component.getScriptWaitMultiplier();
							break;
					}
					
					MetricInputDialog dialog = new MetricInputDialog(controllersTree.getShell(), title, metricName, metricValue, new ControlValidator(), isMetricInteger() ? MetricInputDialog.INT_TYPE : MetricInputDialog.FLOAT_TYPE);
					dialog.open();

					if (dialog.getReturnCode() == InputDialog.OK)
					{
						String newValue = dialog.getValue();
						
						if (!newValue.equals(metricValue))
						{
							switch (metric)
							{
								case Macro.CONTROL_CONCURRENCY:
									component.setDrivingConcurrency(Integer.parseInt(newValue));
									break;
								case Macro.CONTROL_PERIOD:
									component.setDrivingPeriod(Integer.parseInt(newValue));
									break;
								case Macro.AUTO_RAMP:
									component.setConcurrencyAutoRampMultiplier(Float.parseFloat(newValue));
									break;
								case Macro.USER_RAMP:
									component.setConcurrencyUserRampPeriod(Integer.parseInt(newValue));
									break;
								case Macro.THINK:
									component.setSimulatedWaitTime(Integer.parseInt(newValue));
									break;
								case Macro.WAIT_MULT:
									component.setScriptWaitMultiplier(Float.parseFloat(newValue));
									break;
							}
						}
					}
				}
			}
			catch (ScapaJapiException e)
			{
				refreshActionsAfterwards = false;
				MessageDialog.openError(controllersTree.getShell(), "Cannot update " + metricName, "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());
			}
			
			if (testController != null)try{testController.disconnect();}catch(ScapaJapiException e){}
			
			if (refreshActionsAfterwards && controlView != null)
				controlView.refreshActions(logStack);
		}
		catch (CtmException e)
		{
			MessageDialog.openError(controllersTree.getShell(), "Cannot update " + metricName, "Unexpected " + e.getClass().getSimpleName() + ".\n\n" + e.getMessage());	
		}
		catch (InterruptedException ignore){}
		
		if (conchRequested)
			controllersTree.getCtmControllers().relinquishConch(logStack.methodDesc(), true);
	}
	
	class ControlValidator implements IInputValidator
	{
		public String isValid(String strValue)
		{
			String errorMsg = null;
			
			try
			{
				if (isMetricInteger())
				{
					int value = Integer.parseInt(strValue);
				
					if (value < 0)
						errorMsg = "Value cannot be negative";
					
					if (metric == Macro.CONTROL_CONCURRENCY)
					{
						int availableUsers = component.getInitialiseSuccessCount();
						
						if (value > availableUsers)
							errorMsg = metricName + " value cannot exceed number of available users (" + availableUsers + ")"; 
					}
				}
				else
				{
					float value = Float.parseFloat(strValue);
					
					if (value < 0)
						errorMsg = "Value cannot be negative";

				}
			}
			catch (NumberFormatException e)
			{
				errorMsg = "Invalid number format - " + e.getMessage();
			}
			catch (ScapaJapiException e)
			{
				errorMsg = e.getMessage();
			}
			
			return errorMsg;
		}
	}
	
	private boolean isMetricInteger()
	{
		return metric == Macro.CONTROL_CONCURRENCY || metric == Macro.CONTROL_PERIOD || metric == Macro.THINK || metric == Macro.USER_RAMP;
	}
	
	class MetricInputDialog extends InputDialog
	{
		static final short STRING_TYPE = 0;
		static final short INT_TYPE = 1;
		static final short FLOAT_TYPE = 2;
		
		int type = STRING_TYPE;
		
		public MetricInputDialog(Shell parentShell, String dialogTitle, String dialogMessage, String initialValue, IInputValidator validator, int type)
		{
			super(parentShell, dialogTitle, dialogMessage, initialValue, validator);
			
			this.type = type;
		}
		
		public Control createDialogArea(Composite parent)
		{
			Control c = super.createDialogArea(parent);
			
			if (type == INT_TYPE)
				getText().addVerifyListener(new IntegerVerifyListener());
			else if (type == FLOAT_TYPE)
				getText().addVerifyListener(new FloatVerifyListener());
			
			return c;
		}
	}
}
