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
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedTimerValues, Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues, Hashtable<Integer, Integer> metrics2Scales) 
	{
		// Failed-Apis Scale contains indicators representing Timers data only (System data is ignored).
		
		boolean updateRequired = false;
		Enumeration<Long> ids;
		Long id;
		Hashtable<String, Double> values;
		Double val;
		
		if (removeDanglingIndicators(indicatedTimerValues, failedApisIndicators, new String[]{StppdbMetrics.MET_APIS_FAIL_ID}))
			updateRequired = true;
		
		ids = indicatedTimerValues.keys();	// Timer Ids
		
		while (ids.hasMoreElements())
		{
			values = indicatedTimerValues.get(id = ids.nextElement());
			
			if ((val = values.get(StppdbMetrics.MET_APIS_FAIL_ID)) != null)
				if (updateIndicator(id, failedApisIndicators, getValueInScaleUnits(val.doubleValue()), StppdbMetrics.MET_APIS_FAIL_ID))
					updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
}
