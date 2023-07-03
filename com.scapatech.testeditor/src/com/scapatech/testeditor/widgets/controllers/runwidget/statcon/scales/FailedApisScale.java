package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;

public class FailedApisScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> failedApisIndicators = new Hashtable<Long, ZoomIndicator>();
	
	public FailedApisScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Failed Api Calls");
		
		slider.setData("failedApis");
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues) 
	{
		boolean updateRequired = removeDanglingIndicators(indicatedValues, failedApisIndicators, new String[]{StppdbMetrics.MET_APIS_FAIL_ID});
		
		Enumeration<Long> timerIds = indicatedValues.keys();
		Long timerId;
		Hashtable<String, Double> values;
		Double failedApis;
		
		while (timerIds.hasMoreElements())
		{
			values = indicatedValues.get(timerId = timerIds.nextElement());
			
			failedApis = values.get(StppdbMetrics.MET_APIS_FAIL_ID);
			
			if (failedApis != null && updateIndicator(timerId, failedApisIndicators, getValueInScaleUnits(failedApis.doubleValue()), StppdbMetrics.MET_APIS_FAIL_ID))
				updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
}
