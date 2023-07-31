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

public class ConcurrencyScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> monitoredConcurrencyIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> calculatedConcurrencyIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<String, ZoomControlBar> concurrencyBars = new Hashtable<String, ZoomControlBar>();
	
	public ConcurrencyScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Concurrency");
		
		slider.setData("concurrency");
	}
	
	protected double getDefaultMaxVis(double maxData, double maxLim)
	{
		double dmv =  maxData > 0 ? maxData * 1.1 : (maxLim >= 10 ? 10 : maxLim);
		
		if (dmv < 10 && maxLim >= 10)
			dmv = 10;
		
		return dmv;
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues) 
	{
		boolean updateRequired = false;
		
		if (removeDanglingIndicators(indicatedValues, monitoredConcurrencyIndicators, new String[]{StppdbMetrics.MET_FINI_CONC_ID, StppdbMetrics.MET_STRT_CONC_ID}))
			updateRequired = true;
		
		if (removeDanglingIndicators(indicatedValues, calculatedConcurrencyIndicators, new String[]{StppdbMetrics.MET_CONCURRENCY_ID}))
			updateRequired = true;
		
		Enumeration<Long> timerIds = indicatedValues.keys();
		Long timerId;
		Hashtable<String, Double> values;
		double concurrency;
		String metricForColor;
		
		while (timerIds.hasMoreElements())
		{
			values = indicatedValues.get(timerId = timerIds.nextElement());
			
			concurrency = 0;
			
			metricForColor = StppdbMetrics.MET_CONCURRENCY_ID;
			
			if (values.get(StppdbMetrics.MET_FINI_CONC_ID) != null)
			{
				concurrency = values.get(StppdbMetrics.MET_FINI_CONC_ID).doubleValue();
				metricForColor = StppdbMetrics.MET_FINI_CONC_ID;
			}
			else if (values.get(StppdbMetrics.MET_STRT_CONC_ID) != null)
			{
				concurrency = values.get(StppdbMetrics.MET_STRT_CONC_ID).doubleValue();
				metricForColor = StppdbMetrics.MET_STRT_CONC_ID;
			}
			
			if (updateIndicator(timerId, monitoredConcurrencyIndicators, getValueInScaleUnits(concurrency), metricForColor))
				updateRequired = true;

			if (values.get(StppdbMetrics.MET_CONCURRENCY_ID) != null)
			{
				concurrency = values.get(StppdbMetrics.MET_CONCURRENCY_ID).doubleValue();
				
				if (updateIndicator(timerId, calculatedConcurrencyIndicators, getValueInScaleUnits(concurrency), metricForColor))
					updateRequired = true;
			}
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
	
	public boolean configureControls(CtmTestController runningTest, boolean testIsControllable, Hashtable<String, Integer> componentNames2Ids) throws ScapaJapiException
	{
		ArrayList<String> runningTestComponentNames = runningTest != null ? runningTest.getComponentNames() : null;
		ScapaJapiTestControllerComponent [] runningTestComponents = runningTest != null ? runningTest.getComponents() : null;
		
		boolean updateRequired = removeDanglingBars(runningTestComponentNames, concurrencyBars, testIsControllable);
		
		if (runningTestComponents != null)
		{
			for (int i=0; i<runningTestComponents.length; i++)
			{
				String name = runningTestComponentNames.get(i);
				ZoomControlBar bar = concurrencyBars.get(name);
				boolean removeBar = true;
				
				if (testIsControllable && runningTestComponents[i].getInitialiseSuccessCount() > 0)
				{
					Integer id = componentNames2Ids.get(name);
					
					if (id != null)
					{					
						try
						{
							if (runningTestComponents[i].getDriveByConcurrency())
							{
								int currentDrivingConcurrency = runningTestComponents[i].getDrivingConcurrency();
							
								RGB color = parentRunWidget.getControlColour(id.intValue(), StppdbMetrics.MET_CONCURRENCY_ID);
								
								if (bar == null)
								{
				    				concurrencyBars.put(name, bar = new ZoomImageBar(slider, currentDrivingConcurrency, TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_CONCURRENCY), null, 18));
				    				
				    				bar.setToolTipText(name + " - Driving-" + StppdbMetrics.MET_CONCURRENCY_NAME);
				    				
				    				if (color != null)
				    					bar.setColor(color);
				    					
				    				bar.addZoomControlBarListener(this);
								}
								else
								{
									if (bar.getValue() != currentDrivingConcurrency)
									{
										bar.setValue(currentDrivingConcurrency);
										updateRequired = true;
									}
			
									if (color != null && !bar.getColor().equals(color))
									{
										bar.setColor(color);
										updateRequired = true;
									}
								}
								
								removeBar = false;	// All good.
							}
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
					concurrencyBars.remove(name);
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
		ScapaJapiTestControllerComponent runningTestComponent = runningTest.getComponent(getComponentNameForBar(concurrencyBars, controlBar));
		
		if (runningTestComponent != null)
		{
			double newValue = controlBar.getValue();
			int maxValue = runningTestComponent.getInitialiseSuccessCount();
			
			if (newValue > (double)maxValue)
				newValue = (double)maxValue;
			else
			{
				// Find nearest integer value
				
				double diff = newValue%1;

				if (diff > 0)
				{
					if (diff > 0.5)
						newValue += 1.0 - diff;
					else
						newValue -= diff;
				}
			}
			
			if (newValue != controlBar.getValue())
			{
				controlBar.setValue(newValue);
				slider.updateScale();
			}
		
			int drivingConcurrency = (int)newValue;
			
			if (drivingConcurrency != runningTestComponent.getDrivingConcurrency())
				runningTestComponent.setDrivingConcurrency((int)newValue);
		}
	}
}
