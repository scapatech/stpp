package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBar;
import com.scapatech.ui.widgets.zoomslider.ZoomImageBar;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;

public class ResponseTimeScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> responseTimeIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> waitTimeIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<String, ZoomControlBar> waitTimeBars = new Hashtable<String, ZoomControlBar>();
	
	String cachedUnits = RunWidget.SECS;
	
	public ResponseTimeScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Response-Time (secs)");
		
		try
		{
			slider.configure(0, 10, 0, 10, 0.001);
			slider.setData("responseTime");
			cachedUnits = runWidget.getTimingsPresentation();
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
	}
	
	protected double getValueInScaleUnits(double value)
	{
		/*
		String units = parentControls.getRunWidget().getTimingsPresentation();
		
		if (units.equalsIgnoreCase(RunWidget.SECS))
			value /= 1000.0;
		else if (units.equalsIgnoreCase(RunWidget.MINS))
			value /= 60000.0;
		else if (units.equalsIgnoreCase(RunWidget.HOURS))
			value /= 36000000.0;
		*/
		
		return value / parentRunWidget.getTimingsUnitsFactor();
	}
	
	protected double getValueInNeutralUnits(double scaleValue)
	{
		/*
		String units = parentControls.getRunWidget().getTimingsPresentation();
		
		if (units.equalsIgnoreCase(RunWidget.SECS))
			scaleValue *= 1000.0;
		else if (units.equalsIgnoreCase(RunWidget.MINS))
			scaleValue *= 60000.0;
		else if (units.equalsIgnoreCase(RunWidget.HOURS))
			scaleValue *= 36000000.0;
		
		return scaleValue;
		*/
		
		return scaleValue * parentRunWidget.getTimingsUnitsFactor();
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues) 
	{
		boolean updateRequired = false;
		
		if(removeDanglingIndicators(indicatedValues, responseTimeIndicators, new String[]{StppdbMetrics.MET_RESP_TIME_ID}))
			updateRequired = true;
		
		if(removeDanglingIndicators(indicatedValues, waitTimeIndicators, new String[]{StppdbMetrics.MET_WAIT_TIME_ID}))
			updateRequired = true;

		Enumeration<Long> timerIds = indicatedValues.keys();
		Long timerId;
		Hashtable<String, Double> values;
		Double responseTime;
		Double waitTime;
		
		while (timerIds.hasMoreElements())
		{
			values = indicatedValues.get(timerId = timerIds.nextElement());
			
			responseTime = values.get(StppdbMetrics.MET_RESP_TIME_ID);
			waitTime = values.get(StppdbMetrics.MET_WAIT_TIME_ID);
			
			if (responseTime != null && updateIndicator(timerId, responseTimeIndicators, getValueInScaleUnits(responseTime.doubleValue()), StppdbMetrics.MET_RESP_TIME_ID))
				updateRequired = true;

			if (waitTime != null && updateIndicator(timerId, waitTimeIndicators, getValueInScaleUnits(waitTime.doubleValue()), StppdbMetrics.MET_WAIT_TIME_ID))
				updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
	
	public boolean configureUnits()
	{
		double maxLimit = slider.getMaxLimit();//parentRunWidget.getTimingsPresentationValue(10000 * 1000);
		double maxVisible = slider.getMaxVisible();
		double resolution = 0.1;
		
		String previousUnits = cachedUnits == null ? RunWidget.SECS : cachedUnits;
		
		if (previousUnits.equalsIgnoreCase(RunWidget.MILLIS))
		{
			maxVisible = parentRunWidget.getTimingsPresentationValue((int)maxVisible);
			maxLimit = parentRunWidget.getTimingsPresentationValue((int)maxLimit);
		}
		else if (previousUnits.equalsIgnoreCase(RunWidget.SECS))
		{
			maxVisible = parentRunWidget.getTimingsPresentationValue((int)(maxVisible * 1000));
			maxLimit = parentRunWidget.getTimingsPresentationValue((int)(maxLimit * 1000));
		}
		else if (previousUnits.equalsIgnoreCase(RunWidget.MINS))
		{
			maxVisible = parentRunWidget.getTimingsPresentationValue((int)(maxVisible * 1000 * 60));
			maxLimit = parentRunWidget.getTimingsPresentationValue((int)(maxLimit * 1000 * 60));
		}
		else if (previousUnits.equalsIgnoreCase(RunWidget.HOURS))
		{
			maxVisible = parentRunWidget.getTimingsPresentationValue((int)(maxVisible * 1000 * 60 * 60));
			maxLimit = parentRunWidget.getTimingsPresentationValue((int)(maxLimit * 1000 * 60 * 60));
		}
		if (parentRunWidget.getTimingsPresentation().equalsIgnoreCase(RunWidget.SECS))
			resolution = 0.01;
		else if (parentRunWidget.getTimingsPresentation().equalsIgnoreCase(RunWidget.MINS))
			resolution = 0.001;
		else if (parentRunWidget.getTimingsPresentation().equalsIgnoreCase(RunWidget.HOURS))
			resolution = 0.001;
		
		try
		{
			slider.setTitle("Response-Time (" + parentRunWidget.getTimingsPresentation() + ")");
			
			slider.configure(0, maxLimit, 0, maxVisible, resolution);
			
			cachedUnits = parentRunWidget.getTimingsPresentation();
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
		
		return !previousUnits.equals(parentRunWidget.getTimingsPresentation());
	}
	
	public boolean configureControls(CtmTestController runningTest, boolean testIsControllable, Hashtable<String, Integer> componentNames2Ids) throws ScapaJapiException
	{
		ArrayList<String> runningTestComponentNames = runningTest != null ? runningTest.getComponentNames() : null;
		ScapaJapiTestControllerComponent [] runningTestComponents = runningTest != null ? runningTest.getComponents() : null;

		boolean updateRequired = removeDanglingBars(runningTestComponentNames, waitTimeBars, testIsControllable);
		
		if (runningTestComponents != null)
		{
			for (int i=0; i<runningTestComponents.length; i++)
			{
				String name = runningTestComponentNames.get(i);
				ZoomControlBar bar = waitTimeBars.get(name);
				boolean removeBar = true;
				
				if (testIsControllable)
				{
					Integer id = componentNames2Ids.get(name);
					
					if (id != null)
					{					
						try
						{
							double currentWaitTime = getValueInScaleUnits(runningTestComponents[i].getSimulatedWaitTime());
							
							RGB color = parentRunWidget.getControlColour(id.intValue(), StppdbMetrics.MET_WAIT_TIME_ID);
						
							if (bar == null)
							{
								waitTimeBars.put(name, bar = new ZoomImageBar(slider, currentWaitTime, TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SLEEP), null, 18));
								
								bar.setToolTipText(name + " - " + StppdbMetrics.MET_WAIT_TIME_NAME);
								
			    				if (color != null)
			    					bar.setColor(color);
			    				
								bar.addZoomControlBarListener(this);
							}
							else
							{
								if (bar.getValue() != currentWaitTime)
								{
									bar.setValue(currentWaitTime);
									updateRequired = true;
								}
			
								if (color != null && !bar.getColor().equals(color))
								{
									bar.setColor(color);
									updateRequired = true;
								}
							}
							
							removeBar = false;
						}
						catch (ScapaJapiException e)
						{
							System.out.println("Conflict in '" + slider.getTitle() + "' scale - Test is controllable, but..." + e.getMessage());
							testIsControllable = false;
						}
					}
				}
				
				if (removeBar && bar != null)
				{
					slider.removeZoomControlBar(bar);
					waitTimeBars.remove(name);
					updateRequired = true;
				}
			}
			
			if (expandForBars())
				updateRequired = false; // Expanding the slider will have caused all necessary updates.
		}
		
		if (updateRequired)
			slider.updateScale();
		
		return testIsControllable;
	}
	
	public void handleControlChange(CtmTestController runningTest, ZoomControlBar controlBar) throws ScapaJapiException
	{
		ScapaJapiTestControllerComponent runningTestComponent = runningTest.getComponent(getComponentNameForBar(waitTimeBars, controlBar));
		
		if (runningTestComponent != null)
		{
			int simulatedWaitTime = (int)getValueInNeutralUnits(controlBar.getValue());
			
			if (simulatedWaitTime < 50)
			{
				simulatedWaitTime = 50;
			
				controlBar.setValue(getValueInScaleUnits(simulatedWaitTime));
				slider.updateScale();
			}
		
			if (simulatedWaitTime != runningTestComponent.getSimulatedWaitTime())
				runningTestComponent.setSimulatedWaitTime(simulatedWaitTime);
		}
	}
}
