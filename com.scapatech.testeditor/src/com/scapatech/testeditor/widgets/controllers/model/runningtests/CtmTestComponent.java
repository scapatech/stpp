package com.scapatech.testeditor.widgets.controllers.model.runningtests;

import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.action.Separator;

import com.scapatech.controller.testruntimemodel.macros.Macro;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.ControllersTree;
import com.scapatech.testeditor.widgets.controllers.actions.TestComponentControlAction;
import com.scapatech.ui.views.control.ControlView;
import com.scapatech.ui.views.control.IActionPlatform;

public class CtmTestComponent
{
	ScapaJapiTestControllerComponent scapaJapiTestComponent;
	String name;
	boolean thinClient;
	int population;
	int initialiseSuccessCount = -1;
	
	public CtmTestComponent(String name, ScapaJapiTestControllerComponent scapaJapiTestController) throws ScapaJapiException
	{
		this.name = name;
		this.scapaJapiTestComponent = scapaJapiTestController;
		this.thinClient = scapaJapiTestComponent.getConnector().equalsIgnoreCase(TestEditorPlugin.THINCLIENT_CONNECTOR);
		this.population = scapaJapiTestComponent.getConfiguredPopulationSize();
	}
	
	public String getName()
	{
		return name;
	}
	
	public boolean getThinClient()
	{
		return thinClient;
	}
	
	public int getPopulation()
	{
		return population;
	}
	
	public ScapaJapiTestControllerComponent scapaJapiTestComponent()
	{
		return scapaJapiTestComponent;
	}
	
	public boolean isActive() throws ScapaJapiException
	{
		return scapaJapiTestComponent.getDriveByConcurrency() ? scapaJapiTestComponent.getDrivingConcurrency() > 0 : scapaJapiTestComponent.getDrivingPeriod() < Integer.MAX_VALUE;
	}
	
	// Note: we rely on this method only being called when the running test has completed initialisation
	public int getInitialiseSuccessCount() throws ScapaJapiException
	{
		if (initialiseSuccessCount < 0)
			initialiseSuccessCount = scapaJapiTestComponent.getInitialiseSuccessCount();
		
		return initialiseSuccessCount;
	}
	
	public void createMenu(IActionPlatform platform, ControlView controlView, ControllersTree controllersTree) throws ScapaJapiException
	{
		if (getInitialiseSuccessCount() > 0)
		{
			MenuManager menu = new MenuManager("Test Component - '" + name + "'", name);
			
			boolean driveByConcurrency = scapaJapiTestComponent.getDriveByConcurrency();
			
			menu.add(new TestComponentControlAction(controlView, controllersTree, this, driveByConcurrency ? Macro.CONTROL_CONCURRENCY : Macro.CONTROL_PERIOD));
			
			menu.add(new Separator());
			
			menu.add(new TestComponentControlAction(controlView, controllersTree, this, Macro.THINK));
			
			if (thinClient)
				menu.add(new TestComponentControlAction(controlView, controllersTree, this, Macro.WAIT_MULT));
			
			menu.add(new Separator());
			
			TestComponentControlAction driveModeControl = new TestComponentControlAction(controlView, controllersTree, this, Macro.MODE);
			driveModeControl.setEnabled(scapaJapiTestComponent.getLatestConcurrency("") == 0 && !isActive());
			menu.add(driveModeControl);
			
			if (driveByConcurrency)
			{
				menu.add(new Separator());
				
				menu.add(new TestComponentControlAction(controlView, controllersTree, this, Macro.RAMP));
				
				menu.add(new TestComponentControlAction(controlView, controllersTree, this, scapaJapiTestComponent.getAutoRamp() ? Macro.AUTO_RAMP : Macro.USER_RAMP));
			}
			
			platform.createItem(menu, false, true, IActionPlatform.GROUP_TOOLS);
		}
	}
}
