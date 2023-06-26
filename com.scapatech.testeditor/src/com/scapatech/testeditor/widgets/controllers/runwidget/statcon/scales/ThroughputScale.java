package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestControllerComponent;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBar;
import com.scapatech.ui.widgets.zoomslider.ZoomImageBar;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;

public class ThroughputScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> monitoredThroughputIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> calculatedThroughputIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<String, ZoomControlBar> throughputBars = new Hashtable<String, ZoomControlBar>();
	
	String cachedUnits = RunWidget.PERMIN;
	
	public ThroughputScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Throughput");
		
		try
		{
			slider.configure(0, 10, 0, 10, 0.01);
			slider.setData("throughput");
			cachedUnits = runWidget.getThroughputPresentation();
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
	}

	protected double getValueInScaleUnits(double value)
	{
		return value * parentRunWidget.getThroughputUnitsFactor();
	}
	
	protected double getValueInNeutralUnits(double value)
	{
		return value / parentRunWidget.getThroughputUnitsFactor();
	}
	
	// Converts a throughput value in the current presentation units to a period in millis, as required to set engine variable at runtime.
	protected double getPeriodMillis(double value)
	{
		return parentRunWidget.getThroughputUnitsFactor() / value;
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues) 
	{
		boolean updateRequired = false;
		
		if (removeDanglingIndicators(indicatedValues, monitoredThroughputIndicators, new String[]{StppdbMetrics.MET_FINI_THRU_ID, StppdbMetrics.MET_STRT_THRU_ID}));
			updateRequired = true;
			
		if (removeDanglingIndicators(indicatedValues, calculatedThroughputIndicators, new String[]{StppdbMetrics.MET_THROUGHPUT_ID}));
			updateRequired = true;
		
		Enumeration<Long> timerIds = indicatedValues.keys();
		Long timerId;
		Hashtable<String, Double> values;
		Double iterations;
		double throughput;
		
		while (timerIds.hasMoreElements())
		{
			values = indicatedValues.get(timerId = timerIds.nextElement());
			
			throughput = -1;
			
			String metricForColor = StppdbMetrics.MET_THROUGHPUT_ID;
			
			if (values.get(StppdbMetrics.MET_FINI_THRU_ID) != null)
			{
				throughput = values.get(StppdbMetrics.MET_FINI_THRU_ID).doubleValue();
				metricForColor = StppdbMetrics.MET_FINI_THRU_ID;
			}
			else if (values.get(StppdbMetrics.MET_STRT_THRU_ID) != null)
			{
				throughput = values.get(StppdbMetrics.MET_STRT_THRU_ID).doubleValue();
				metricForColor = StppdbMetrics.MET_STRT_THRU_ID;
			}
			
			if (throughput >= 0 && updateIndicator(timerId, monitoredThroughputIndicators, getValueInScaleUnits(throughput), metricForColor))
				updateRequired = true;
			
			throughput = -1;
			
			if (values.get(StppdbMetrics.MET_THROUGHPUT_ID) != null)
				throughput = values.get(StppdbMetrics.MET_THROUGHPUT_ID).doubleValue();
			else
				throughput = 0;
			
			if (throughput >= 0 && updateIndicator(timerId, calculatedThroughputIndicators, getValueInScaleUnits(throughput), metricForColor))
				updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
	
	public boolean configureUnits()
	{
		double maxLimit = slider.getMaxLimit();//parentRunWidget.getThroughputPresentationValue(1);
		double maxVisible = slider.getMaxVisible();
		double resolution = 1;
		
		String previousUnits = cachedUnits == null ? RunWidget.PERMIN : cachedUnits;
		
		if (previousUnits.equalsIgnoreCase(RunWidget.PERSEC))
		{
			maxVisible = parentRunWidget.getThroughputPresentationValue(ScapaTest.throughputPerSecond2Millis((float)maxVisible));
			maxLimit = parentRunWidget.getThroughputPresentationValue(ScapaTest.throughputPerSecond2Millis((float)maxLimit));
		}
		else if (previousUnits.equalsIgnoreCase(RunWidget.PERMIN))
		{
			maxVisible = parentRunWidget.getThroughputPresentationValue(ScapaTest.throughputPerMinute2Millis((float)maxVisible));
			maxLimit = parentRunWidget.getThroughputPresentationValue(ScapaTest.throughputPerMinute2Millis((float)maxLimit));
		}
		else if (previousUnits.equalsIgnoreCase(RunWidget.PERHOUR))
		{
			maxVisible = parentRunWidget.getThroughputPresentationValue(ScapaTest.throughputPerHour2Millis((float)maxVisible));
			maxLimit = parentRunWidget.getThroughputPresentationValue(ScapaTest.throughputPerHour2Millis((float)maxLimit));
		}
		
		if (parentRunWidget.getThroughputPresentation().equalsIgnoreCase(RunWidget.PERSEC))
			resolution = 0.001;
		else if (parentRunWidget.getThroughputPresentation().equalsIgnoreCase(RunWidget.PERMIN))
			resolution = 0.01;
		else if (parentRunWidget.getThroughputPresentation().equalsIgnoreCase(RunWidget.PERHOUR))
			resolution = 0.1;
		
		try
		{
			slider.setTitle("Throughput (" + parentRunWidget.getThroughputPresentationUnits() + ")");
			
			slider.configure(0, maxLimit, 0, maxVisible, resolution);
			
			cachedUnits = parentRunWidget.getThroughputPresentation();
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
		
		return !previousUnits.equals(parentRunWidget.getThroughputPresentation());
	}
	
	public boolean configureControls(CtmTestController runningTest, boolean testIsControllable, Hashtable<String, Integer> componentNames2Ids) throws ScapaJapiException
	{
		ArrayList<String> runningTestComponentNames = runningTest != null ? runningTest.getComponentNames() : null;
		ScapaJapiTestControllerComponent [] runningTestComponents = runningTest != null ? runningTest.getComponents() : null;

		boolean updateRequired = removeDanglingBars(runningTestComponentNames, throughputBars, testIsControllable);
		
		if (runningTestComponents != null)
		{
			for (int i=0; i<runningTestComponents.length; i++)
			{
				String name = runningTestComponentNames.get(i);
				ZoomControlBar bar = throughputBars.get(name);
				boolean removeBar = true;
				
				if (testIsControllable)
				{
					Integer id = componentNames2Ids.get(name);
					
					if (id != null)
					{					
						try
						{
							 if(!runningTestComponents[i].getDriveByConcurrency())
							 {
								int drivingPeriod = runningTestComponents[i].getDrivingPeriod();
								double currentDrivingThroughput = getValueInScaleUnits(drivingPeriod > 0 ? 1.0/drivingPeriod : 0);
								
								RGB color = parentRunWidget.getControlColour(id.intValue(), StppdbMetrics.MET_THROUGHPUT_ID);
							
								if (bar == null)
								{
									throughputBars.put(name, bar = new ZoomImageBar(slider, currentDrivingThroughput, TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_THROUGHPUT), null, 18));
									
									bar.setToolTipText(name + " - Driving-" + StppdbMetrics.MET_THROUGHPUT_NAME);

									if (color != null)
				    					bar.setColor(color);

									bar.addZoomControlBarListener(this);
								}
								else
								{
									if (bar.getValue() != currentDrivingThroughput)
									{
										bar.setValue(currentDrivingThroughput);
										updateRequired = true;
									}
	
									if (color != null && !bar.getColor().equals(color))
									{
										bar.setColor(color);
										updateRequired = true;
									}
								}
								
								removeBar = false;	// All good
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
					throughputBars.remove(name);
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
	
	public void handleControlChange(CtmTestController ctmTestController, ZoomControlBar controlBar) throws ScapaJapiException
	{
		ScapaJapiTestControllerComponent scapaJapiTestComponent = ctmTestController.getComponent(getComponentNameForBar(throughputBars, controlBar));
		
		if (scapaJapiTestComponent != null)
		{
			int period = (int)getPeriodMillis(controlBar.getValue());
			
			if (period != scapaJapiTestComponent.getDrivingPeriod())
				scapaJapiTestComponent.setDrivingPeriod(period);
		}
	}
}
