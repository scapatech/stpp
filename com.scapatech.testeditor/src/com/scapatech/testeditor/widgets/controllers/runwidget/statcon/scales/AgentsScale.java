package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;

public class AgentsScale extends ValueScale
{
	Hashtable<Long, ZoomIndicator> agentsIndicators = new Hashtable<Long, ZoomIndicator>();
	Hashtable<Long, ZoomIndicator> systemAgentsIndicators = new Hashtable<Long, ZoomIndicator>();
	
	public AgentsScale(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, "Agents");
		
		slider.setData("agents");
	}
	
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedTimerValues, Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues, Hashtable<Integer, Integer> systemMetrics2Scales) 
	{
		// Agents Scale contains indicators representing both Timers data and System data.
		
		boolean updateRequired = false;
		Enumeration<Long> ids;
		Long id;
		Hashtable<String, Double> values;
		Double val;

		if(removeDanglingIndicators(indicatedTimerValues, agentsIndicators, new String[]{StppdbMetrics.MET_AGNTS_ID}))
			updateRequired = true;

		if(removeDanglingIndicators(indicatedSystemValues, systemAgentsIndicators, new String[]{StppdbMetrics.MET_AGNTS_ID}))
			updateRequired = true;
				
		ids = indicatedTimerValues.keys();	// Timer Ids
		
		while (ids.hasMoreElements())
		{
			values = indicatedTimerValues.get(id = ids.nextElement());

			if ((val = values.get(StppdbMetrics.MET_AGNTS_ID)) != null)
				if (updateIndicator(id, agentsIndicators, getValueInScaleUnits(val.doubleValue()), StppdbMetrics.MET_AGNTS_ID))
					updateRequired = true;
		}
		
		ids = indicatedSystemValues.keys();	// System-Metric Ids
		
		while (ids.hasMoreElements())
		{
			values = indicatedSystemValues.get(id = ids.nextElement());
			
			if ((val = values.get(StppdbMetrics.MET_AGNTS_ID)) != null)
				if (updateIndicator(id, systemAgentsIndicators, getValueInScaleUnits(val.doubleValue()), null))
					updateRequired = true;
		}

		if (updateRequired)
			slider.updateIndicators();
	}
}
