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
import com.scapatech.testeditor.TestEditorPlugin;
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
		
		slider.setData("responseTime");
		slider.setTitle("Response-Time (" + (cachedUnits = parentRunWidget.getTimingsPresentation()) + ")");
	}
	
	protected double getDefaultMaxVis(double maxData, double maxLim)
	{
		double max = getValueInScaleUnits(1000);
		
		double dmv =  maxData > 0 ? maxData * 1.1 : (maxLim >= max ? max : maxLim);
		
		if (dmv < max && maxLim >= max)
			dmv = max;
		
		return dmv;
	}
	
	protected double getMinMaxLimit()
	{
		return getValueInScaleUnits(2000);
	}

	
	protected double getValueInScaleUnits(double value)
	{
		return value / parentRunWidget.getTimingsUnitsFactor();
	}
	
	protected double getValueInNeutralUnits(double scaleValue)
	{
		return scaleValue * parentRunWidget.getTimingsUnitsFactor();
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedTimerValues, Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues, Hashtable<Integer, Integer> systemMetrics2Scales) 
	{
		// Response-Time Scale contains indicators representing Timers data only (System data is ignored).
		
		boolean updateRequired = false;
		Enumeration<Long> ids;
		Long id;
		Hashtable<String, Double> values;
		Double val;

		if(removeDanglingIndicators(indicatedTimerValues, responseTimeIndicators, new String[]{StppdbMetrics.MET_RESP_TIME_ID}))
			updateRequired = true;
		
		if(removeDanglingIndicators(indicatedTimerValues, waitTimeIndicators, new String[]{StppdbMetrics.MET_WAIT_TIME_ID}))
			updateRequired = true;

		ids = indicatedTimerValues.keys();	// Timer Ids
		while (ids.hasMoreElements())
		{
			values = indicatedTimerValues.get(id = ids.nextElement());
			
			if ((val = values.get(StppdbMetrics.MET_RESP_TIME_ID)) != null)
				if (updateIndicator(id, responseTimeIndicators, getValueInScaleUnits(val.doubleValue()), StppdbMetrics.MET_RESP_TIME_ID))
					updateRequired = true;

			if ((val = values.get(StppdbMetrics.MET_WAIT_TIME_ID)) != null)
				if (updateIndicator(id, waitTimeIndicators, getValueInScaleUnits(val.doubleValue()), StppdbMetrics.MET_WAIT_TIME_ID))
					updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
	
	public boolean configureUnits()
	{
		boolean modified = false;
		
		String oldUnits = cachedUnits == null ? RunWidget.SECS : cachedUnits;
		String newUnits = parentRunWidget.getTimingsPresentation();
		
		if (!oldUnits.equals(newUnits))
		{
			int convertor = oldUnits.equalsIgnoreCase(RunWidget.HOURS) ? 3600000 : (oldUnits.equalsIgnoreCase(RunWidget.MINS) ? 60000 : (oldUnits.equalsIgnoreCase(RunWidget.SECS) ? 1000 : 1));

			double lim = parentRunWidget.getTimingsPresentationValue((int)(slider.getMaxLimit() * convertor));
			double vis = parentRunWidget.getTimingsPresentationValue((int)(slider.getMaxVisible() * convertor));
			
			try
			{
				modified = configureSlider(lim, vis);
				
				slider.setTitle("Response-Time (" + (cachedUnits = parentRunWidget.getTimingsPresentation()) + ")");
			}
			catch(ZoomSliderConfigurationException e)
			{
				TestEditorPlugin.debugger.error(getClass().getSimpleName() + ".configureUnits()", "Failed to re-configure slider", e);
			}
		}
		
		return modified;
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
				
				if (testIsControllable && runningTestComponents[i].getInitialiseSuccessCount() > 0)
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
