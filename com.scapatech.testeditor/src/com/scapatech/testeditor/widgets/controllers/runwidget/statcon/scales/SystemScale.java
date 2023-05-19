package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Set;

import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;

public class SystemScale extends ValueScale
{
	int systemScaleIndex;
	
	Hashtable<Long, ZoomIndicator> systemIndicators = new Hashtable<Long, ZoomIndicator>();
	
	public SystemScale(Composite parent, RunWidget runWidget, int systemScaleIndex)
	{
		super(parent, runWidget, Scales.scaleTitles[systemScaleIndex]);
	
		this.systemScaleIndex = systemScaleIndex;
		
		try
		{
			slider.configure(0, 10, 0, 10, 0.01);
			slider.setData(Scales.scaleIds[systemScaleIndex]);
		}
		catch(ZoomSliderConfigurationException e)
		{
			e.printStackTrace();
		}
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName() + "_" + Scales.scaleIds[systemScaleIndex])) : settings;
	}


	public void configureSystemIndicators(Hashtable<Long, Double> indicatedValues, Hashtable <Integer, Integer> metrics2Scales) 
	{
		boolean updateRequired = false;
		
		if(removeDanglingSystemIndicators(indicatedValues, systemIndicators))
			updateRequired = true;
		
		Enumeration<Long> metricIds = indicatedValues.keys();
		Long metricId;
		Double val;
		
		while (metricIds.hasMoreElements())
		{
			metricId = metricIds.nextElement();
			
			Integer scaleId = metrics2Scales.get(new Integer(metricId.intValue()));
			
			if (scaleId != null && scaleId.intValue() == systemScaleIndex)
			{
				val = indicatedValues.get(metricId);
				
				if (val != null && updateIndicator(metricId, systemIndicators, val.doubleValue()))
					updateRequired = true;
			}
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
	
	protected boolean updateIndicator(Long timerId, Hashtable<Long, ZoomIndicator> indicators, double value)
	{
		boolean updateRequired = false;

		RGB color = parentRunWidget.getSystemMetricColor(timerId.longValue());
		
		ZoomIndicator indicator = indicators.get(timerId);
		
		if (indicator == null)
			indicators.put(timerId, indicator = new ZoomIndicator(slider, value, color));
		else
		{
			if (indicator.getValue() != value)
			{
				indicator.setValue(value);
				updateRequired = true;
			}
			
			if (!indicator.getColor().equals(color))
			{
				indicator.setColor(color);
				updateRequired = true;
			}
		}
		
		return updateRequired;
	}

	@Override
	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues)
	{
	}

	protected boolean removeDanglingSystemIndicators(Hashtable<Long, Double> indicatedValues, Hashtable<Long, ZoomIndicator> existingIndicators)
	{
		Set<Long> timerIdsSet = indicatedValues.keySet();	// The new timer ids, as a searchable set
		
		Enumeration<Long> indicatorTimerIds = existingIndicators.keys();	// Existing concurrency indicators
		
		ArrayList<Long> removees = new ArrayList<Long>();	// The ids of the indicators we mean to remove
		
		// Loop through existing indicators, marking them for deletion if they are no longer required
		Long tmp;
		boolean remove = false;
		while (indicatorTimerIds.hasMoreElements())
		{
			tmp = indicatorTimerIds.nextElement();
			
			if (!timerIdsSet.contains(tmp))
				remove = true;	// Remove if the new timer set doesn't refer to the existing indicator's timer id.
			/*
			else
			{
				// Also remove if the new timer set doesn't refer to the metric(s) specified (which are deemed to be associated with the existing indicator).
				if (metrics != null)
					for (int i=0; i<metrics.length && !remove; i++)
						remove = indicatedValues.get(tmp).get(metrics[i]) == null;
			}
			*/
			
			if (remove)
				removees.add(tmp);	// Mark existing indicator for removal
		}
		
		// Remove the marked indicators
		for (int i=0; i<removees.size(); i++)
		{
			ZoomIndicator indicator = existingIndicators.get(tmp = removees.get(i)); 
			slider.removeIndicator(indicator);
			indicator.dispose();
			existingIndicators.remove(tmp);
		}

		return removees.size() > 0;	// Return true if we removed any indicators.
	}
}
