package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;

public class IterationsScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> iterationsIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> failedIterationsIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> systemIterationsIndicators = new Hashtable<Long, ZoomIndicator>();

	public IterationsScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Iterations");
		
		slider.setData("iterations");
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedTimerValues, Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues, Hashtable<Integer, Integer> systemMetrics2Scales) 
	{
		// Iterations Scale contains indicators representing both Timers data and System data.
		
		boolean updateRequired = false;
		Enumeration<Long> ids;
		Long id;
		Hashtable<String, Double> values;
		Double val;
		
		if(removeDanglingIndicators(indicatedTimerValues, iterationsIndicators, new String[]{StppdbMetrics.MET_ITRNS_ID}))
			updateRequired = true;
		
		if(removeDanglingIndicators(indicatedTimerValues, failedIterationsIndicators, new String[]{StppdbMetrics.MET_ITRNS_FAIL_ID}))
			updateRequired = true;

		if(removeDanglingIndicators(indicatedSystemValues, systemIterationsIndicators, new String[]{StppdbMetrics.MET_ITRNS_ID}))
			updateRequired = true;

		ids = indicatedTimerValues.keys();	// Timer Ids

		while (ids.hasMoreElements())
		{
			values = indicatedTimerValues.get(id = ids.nextElement());
			
			if ((val = values.get(StppdbMetrics.MET_ITRNS_ID)) != null)
				if (updateIndicator(id, iterationsIndicators, getValueInScaleUnits(val.doubleValue()), StppdbMetrics.MET_ITRNS_ID))
					updateRequired = true;

			if ((val = values.get(StppdbMetrics.MET_ITRNS_FAIL_ID)) != null)
				if (updateIndicator(id, failedIterationsIndicators, getValueInScaleUnits(val.doubleValue()), StppdbMetrics.MET_ITRNS_FAIL_ID))
					updateRequired = true;
		}
		
		ids = indicatedSystemValues.keys(); // System-Metric Ids
		
		while (ids.hasMoreElements())
		{
			values = indicatedSystemValues.get(id = ids.nextElement());
			
			if ((val = values.get(StppdbMetrics.MET_ITRNS_ID)) != null)
				if (updateIndicator(id, systemIterationsIndicators, getValueInScaleUnits(val.doubleValue()), null))
					updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
}
