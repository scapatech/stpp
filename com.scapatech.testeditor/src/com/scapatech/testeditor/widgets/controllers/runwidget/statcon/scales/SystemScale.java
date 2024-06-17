package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;

public class SystemScale extends ValueScale
{
	int systemScaleIndex;
	
	Hashtable<Long, ZoomIndicator> systemIndicators = new Hashtable<Long, ZoomIndicator>();
	
	public SystemScale(Composite parent, RunWidget runWidget, int systemScaleIndex)
	{
		super(parent, runWidget, Scales.scaleTitles[systemScaleIndex]);
	
		this.systemScaleIndex = systemScaleIndex;
		
		slider.setData(Scales.scaleIds[systemScaleIndex]);
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName() + "_" + Scales.scaleIds[systemScaleIndex])) : settings;
	}

	public void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues, Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues, Hashtable<Integer, Integer> metrics2Scales)
	{
		// System Scales contain indicators representing System data only (Timers data is ignored).
		
		boolean updateRequired = false;
		Enumeration<Long> ids;
		Long id;
		Hashtable<String, Double> values;
		Double val;
		Integer scaleId;
		
		if(removeDanglingIndicators(indicatedSystemValues, systemIndicators, null))
			updateRequired = true;
		
		ids = indicatedSystemValues.keys();
		
		while (ids.hasMoreElements())
		{
			id = ids.nextElement();
			
			if ((scaleId = metrics2Scales.get(new Integer(id.intValue()))) != null && scaleId.intValue() == systemScaleIndex)
			{
				values = indicatedSystemValues.get(id);
				
				if ((val = values.get(StppdbSystemMetrics.MET_SYSTEM_ID)) != null)
					if (updateIndicator(id, systemIndicators, getValueInScaleUnits(val.doubleValue()), null))
						updateRequired = true;
			}
		}
		
		if (updateRequired)
			slider.updateIndicators();
	}
}
