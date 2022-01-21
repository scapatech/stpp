package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;

public class IterationsScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> iterationsIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> failedIterationsIndicators = new Hashtable<Long, ZoomIndicator>();

	public IterationsScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Iterations");
		
		try
		{
			slider.configure(0, 10, 0, 10, 0.1);
			slider.setData("iterations");
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues) 
	{
		boolean updateRequired = false;
		
		if(removeDanglingIndicators(indicatedValues, iterationsIndicators, new String[]{StppdbMetrics.MET_ITRNS_ID}))
			updateRequired = true;
		
		if(removeDanglingIndicators(indicatedValues, failedIterationsIndicators, new String[]{StppdbMetrics.MET_ITRNS_FAIL_ID}))
			updateRequired = true;

		Enumeration<Long> timerIds = indicatedValues.keys();
		Long timerId;
		Hashtable<String, Double> values;
		Double iterations;
		Double failedIterations;
		
		while (timerIds.hasMoreElements())
		{
			values = indicatedValues.get(timerId = timerIds.nextElement());
			
			iterations = values.get(StppdbMetrics.MET_ITRNS_ID);
			failedIterations = values.get(StppdbMetrics.MET_ITRNS_FAIL_ID);
			
			if (iterations != null && updateIndicator(timerId, iterationsIndicators, getValueInScaleUnits(iterations.doubleValue()), StppdbMetrics.MET_ITRNS_ID))
				updateRequired = true;

			if (failedIterations != null && updateIndicator(timerId, failedIterationsIndicators, getValueInScaleUnits(failedIterations.doubleValue()), StppdbMetrics.MET_ITRNS_FAIL_ID))
				updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
}
