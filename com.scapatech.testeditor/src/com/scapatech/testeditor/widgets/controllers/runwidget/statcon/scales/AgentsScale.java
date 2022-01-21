package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;

public class AgentsScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> agentsIndicators = new Hashtable<Long, ZoomIndicator>();
	
	public AgentsScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Agents");
		
		try
		{
			slider.configure(0, 10, 0, 10, 0.1);
			slider.setData("agents");
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues) 
	{
		boolean updateRequired = removeDanglingIndicators(indicatedValues, agentsIndicators, new String[]{StppdbMetrics.MET_AGNTS_ID});
		
		Enumeration<Long> timerIds = indicatedValues.keys();
		Long timerId;
		Hashtable<String, Double> values;
		Double agents;
		
		while (timerIds.hasMoreElements())
		{
			values = indicatedValues.get(timerId = timerIds.nextElement());
			
			agents = values.get(StppdbMetrics.MET_AGNTS_ID);
			
			if (agents != null && updateIndicator(timerId, agentsIndicators, getValueInScaleUnits(agents.doubleValue()), StppdbMetrics.MET_AGNTS_ID))
				updateRequired = true;
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
}
