package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;

import com.scapatech.controller.SCException;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.zoomslider.TimeZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBar;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarListener;
import com.scapatech.ui.widgets.zoomslider.ZoomImageBar;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderListener;
import com.scapatech.utils.logger.LogStack;

public 	class TimeScale extends Composite implements ZoomSliderListener, ZoomControlBarListener, SelectionListener, IDialogSettingsProvider
{
	public static final String TIME_MAX_VIS = "time_max_visible";
	public static final String TIME_MIN_VIS = "time_min_visible";
	public static final String TIME_RANGE_VIS = "time_range_visible";
	public static final String TIME_AUTO_SCALE = "time_auto_scale";
	public static final String INDICATED_TIME = "indicated_time";

	StatCon statCon;
	
	TimeZoomSlider slider;
	ZoomControlBar indicatorsBar;
	ZoomIndicator nowIndicator;
	double indicatorsBarPercentage = -1;
	Button autoScaleButton;

	public MenuManager menuManager;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	double minLim, maxLim, minVis, maxVis;
	
	double breachPercentage = 0.90;	// This TimeScale will be considered 'in breach' if the latest data value's timestamp is more than 90% of the way along the visible range
	
	transient boolean breached;
	transient long maxDataValue;
	transient long minDataValue;
	transient boolean zooming;
	
	transient ConchRequestor conchRequestor;	// Request the conch in the background while the zoomslider is zooming
	 
	public TimeScale(StatCon parent)
	{
		super(parent, SWT.NONE);
		
		this.statCon = parent;
		
		setLayout(new GridLayout(2, false));
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		
		slider = new TimeZoomSlider(this);
		slider.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_BORDER));
		slider.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
		slider.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		nowIndicator = new ZoomIndicator(slider, 0, Display.getDefault().getSystemColor(SWT.COLOR_WIDGET_LIGHT_SHADOW).getRGB());
		
		autoScaleButton = new Button(this, SWT.TOGGLE);
		autoScaleButton.setImage(ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_MINI_RIGHT));
		autoScaleButton.setLayoutData(new GridData(GridData.FILL_VERTICAL));
		((GridData)autoScaleButton.getLayoutData()).widthHint = 16;
		autoScaleButton.setSelection(true);
		
		slider.addZoomSliderListener(this);
		autoScaleButton.addSelectionListener(this);
		
		initialise();
	}
	
	/**
	 *  Just sets the scale to reflect the current system time (no valid test data is available yet)
	 */
	private void initialise()
	{
		try
		{
			double now = (double)System.currentTimeMillis();
			
			slider.configure(minLim = now-120000, maxLim = now+120000, minVis = now-60000, maxVis = now+60000, 1000);
			
			nowIndicator.setBaseValue(minLim);
			nowIndicator.setValue(now);
		}
		catch (ZoomSliderConfigurationException e){e.printStackTrace();}
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(TIME_AUTO_SCALE, autoScaleButton.getSelection());
		settings.put(TIME_MAX_VIS, slider.getMaxVisible());
		settings.put(TIME_MIN_VIS, slider.getMinVisible());
		settings.put(INDICATED_TIME, getIndicatedValue());
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		autoScaleButton.setSelection(ScapaDialogSettings.getBoolean(settings, TIME_AUTO_SCALE, autoScaleButton.getSelection()));	// rely on the initial button state to provide our default
		maxVis = ScapaDialogSettings.getDouble(settings, TIME_MAX_VIS, 0);
		minVis = ScapaDialogSettings.getDouble(settings, TIME_MIN_VIS, 0);
		double indicatedTime = ScapaDialogSettings.getDouble(settings, INDICATED_TIME, 0);
		
		if (minVis > 0 && maxVis > minVis && indicatedTime >= minVis && indicatedTime <= maxVis)
			indicatorsBarPercentage = (indicatedTime - minVis) / (maxVis - minVis);
	}
	
	public void setRun(CtmRun run) throws ZoomSliderConfigurationException
	{
		minDataValue = 0;
		maxDataValue = 0;
		
		if (run != null)
		{
			if ((minDataValue = run.getStartTime()) > 0)
			{
				if (statCon.getRunWidget().getTestController() == null)
					maxDataValue = run.getLastUpdateTime();
				else
					maxDataValue = System.currentTimeMillis();	// The current time is treated as the data's head for a running test.
				
				if (maxDataValue > 0)
				{
					boolean transpose = false; // if the maxVis and minVis have been set from user-preferences, then we'll transpose the scale.
					
					double dataRange = maxDataValue - minDataValue;
					if (dataRange < 120000)
						dataRange = 120000;
					
					minLim = minDataValue - (dataRange/2.0);
					maxLim = maxDataValue + (dataRange/2.0);
					
					setUniqueSettingsId(run.getUniqueSettingsId()); // open settings (sets minVis and maxVis)
					
					if (minVis >= 0 && minVis < maxVis)
					{
						double visRange = maxVis - minVis;
						
						if (visRange > (maxLim - minLim))
							visRange = maxLim - minLim;
						
						if (maxVis > maxLim)
						{
							maxVis = maxLim;
						
							minVis = maxVis - visRange;
							
							if (minVis < minLim)
								minVis = minLim;
						}
						else if (minVis < minLim)
						{
							minVis = minLim;
							
							maxVis = minVis + visRange;
							
							if (maxVis > maxLim)
								maxVis = maxLim;
						}
						
						transpose = true;
					}
					else
					{
						maxVis = maxDataValue + (dataRange/8.0);
						minVis = run.getLastUpdateTime() - 180000;	// Default is to show no more than last 3 mins of data
						
						if (minVis < minLim)
							minVis = minLim;
					}
					
				    int pxr = slider.getPixelRange();
				    
				    if (pxr > 0)
				    {
					    double minTicks = ((double)pxr)/(ZoomSlider.MAX_TICKWIDTH * 0.9);
					    
					    double diff = maxVis - minVis;
					    double ticks = ((double)diff)/1000;
					    
					    while (ticks < minTicks)
					    {
							minVis -= (dataRange/18.0);
							maxVis += (dataRange/18.0);
							
						    diff = maxVis - minVis;
						    ticks = ((double)diff)/1000;
					    }
				    }
				    
					// Actually configure the scale  
					slider.configure(minLim, maxLim, minVis, maxVis, 1000);
					
					nowIndicator.setBaseValue(minLim);

					// Double check initial values (make sure we're not 'in-breach', re-configuring the scale if necessary).
					configure(transpose);
				}
			}
		}
		
		if (minDataValue <= 0 || maxDataValue <= 0)
			initialise();
	}

	public boolean configure(boolean transpose) throws ZoomSliderConfigurationException
	{
		double tmp = maxDataValue;
		maxDataValue = statCon.getRunWidget().getRun().getLastUpdateTime();
		long now = System.currentTimeMillis(); 
		double oldMaxVis = slider.getMaxVisible();
		
		boolean visRangeChanged = false;
		boolean dataRangeChanged = false;
		boolean autoScale = autoScaleButton.getSelection();
		
		if (statCon.getRunWidget().getTestController() != null)
			maxDataValue = now;
		
		if (visRangeChanged = autoScale && breached())
		{
			//
			// We're breached! - Meaning the latest data point is more than a certain configurable breachPercentage (say 85%) of the way between min-visible and max-visible.
			// We need to adjust min-visible and max-visible so that we're no longer breached.
			//

			if (transpose)
			{
				// If we're transposing we need to move both min-visible and max-visible, but maintain the same range...
				
				double visRange = slider.getMaxVisible() - slider.getMinVisible(); 	// Take the current visible range.
				double current85 = slider.getMinVisible() + (visRange * breachPercentage);	// Find the current 85% value (i.e. the value 85% of the way along)...
				double diff = maxDataValue - current85;		// ...and equate that point to the current max data value (i.e. take the diff)...
				
				// .. and finally transpose forward by the diff...
				minVis = slider.getMinVisible() + diff;
				maxVis = minVis + visRange;	// ...maintaining the range.
			}
			else
			{
				// If we're zooming, min-visible remains fixed, but we need to extend
				// max-visible so that our max data value is 85% of the way between the two
				
				minVis = slider.getMinVisible();
				maxVis = minVis + ((maxDataValue - minVis) / breachPercentage);
			}
		}
		else
		{
			minVis = slider.getMinVisible();
			maxVis = slider.getMaxVisible();
		}
				
		if (dataRangeChanged = maxDataValue != tmp)
		{
			double dataRange = maxDataValue - minDataValue;
			if (dataRange < 120000)
				dataRange = 120000;
			
			minLim = minDataValue - (dataRange/2.0);
			maxLim = maxDataValue + (dataRange/2.0);
			
			if (slider.getMinLimit() != 0 && minLim >= slider.getMinLimit())
				minLim = slider.getMinLimit();
			
			if (maxLim <= slider.getMaxLimit())
				maxLim = slider.getMaxLimit();
		}

		if (visRangeChanged || dataRangeChanged)
		{
			slider.configure(minLim, maxLim, minVis, maxVis, 1000);
			
			nowIndicator.setBaseValue(minLim);
			
			if (visRangeChanged && indicatorsBar != null && maxVis != oldMaxVis)
				indicatorsBar.setValue(indicatorsBar.getValue() + (maxVis - oldMaxVis));
		}
		
		now(now);
		checkBreach();
		positionIndicatorBar();
		
		return visRangeChanged;
	}
	
	public void updateClock()
	{
		long now = System.currentTimeMillis();
		double max = statCon.getFilterPeriodMaxTime();
		if (now < max || nowIndicator.getValue() < max)
		{
			now(now);
			slider.updateIndicators();
		}
	}
	
	private void now(long now)
	{
		// 'now' could be a long time in the future (wrt our data-set/time-scale), so we'll only actually draw it to just beyond the physical limit of the time-scale.
		double max = slider.getMaxLimit() + statCon.getFilterPeriodSize();
		nowIndicator.setValue(now > max ? max : now);
	}

	void checkBreach()
	{
		if (breached())
		{
			if (!breached)
			{
				autoScaleButton.setBackground(getDisplay().getSystemColor(autoScaleButton.getSelection() ? SWT.COLOR_RED : SWT.COLOR_YELLOW));
				breached = true;
			}
		}
		else
		{
			if (breached)
			{
				autoScaleButton.setBackground(getBackground());
				breached = false;
			}
		}
	}
	
	private boolean breached()
	{
		return maxDataValue > 0 && maxDataValue > slider.getMinVisible() + (((slider.getMaxVisible() - slider.getMinVisible()) * breachPercentage));
	}

	public void positionIndicatorBar()
	{
		if (indicatorsBar == null)
		{
			if (indicatorsBarPercentage < 0)
				indicatorsBarPercentage = 0.5;
			
			double newValue = slider.getMinVisible() + ((slider.getMaxVisible() - slider.getMinVisible()) * indicatorsBarPercentage);
				
			indicatorsBar = new ZoomImageBar(slider, findNearestTick(newValue, null), TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_INDICATORS), null, 18);
			indicatorsBar.addZoomControlBarListener(this);
		}
		else
		{
			double newValue = indicatorsBar.getValue();
			
			if (indicatorsBarPercentage >= 0)
				newValue = slider.getMinVisible() + ((slider.getMaxVisible() - slider.getMinVisible()) * indicatorsBarPercentage);
			
			indicatorsBar.setValue(findNearestTick(newValue, Boolean.FALSE));
			
			if (indicatorsBar.getValue() < slider.getMinVisible())
			{
				indicatorsBar.setValue(findNearestTick(slider.getMinVisible(), Boolean.TRUE));
				slider.updateScale();
			}
			else if (indicatorsBar.getValue() > slider.getMaxVisible())
			{
				indicatorsBar.setValue(findNearestTick(slider.getMaxVisible(), Boolean.FALSE));
				slider.updateScale();
			}
			
			if (indicatorsBarPercentage < 0)
				indicatorsBarPercentage = (indicatorsBar.getValue() - slider.getMinVisible()) / (slider.getMaxVisible() - slider.getMinVisible());
		}
 	}
	
	public double getIndicatedValue()
	{
		return indicatorsBar != null ? indicatorsBar.getValue() : slider.getMaxVisible();
	}
	
	public long [] getNewSegmentStartFinish(LogStack logStack, boolean openSegment) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "getNewSegmentStartFinish()");
		
		long start = 0;
		long finish = 0;
		
		CtmRun run = statCon.getRunWidget().getRun();
		
		// All times are UTC until we convert to engine-time at the end
		
		long mainLoopStart = run.getInitialisationFinishTime();	
		long mainLoopEnd = run.getDefaultSegmentFinishTime(logStack);	// This will be zero if test is still running
		long minVisible = (long)slider.getMinVisible();
		long maxVisible = (long)slider.getMaxVisible();
		long minViable = minVisible;
		long maxViable = maxVisible;
		
		if (minViable < mainLoopStart)
			minViable = mainLoopStart;
		
		if (mainLoopEnd > 0)
		{
			if (maxViable >= mainLoopEnd)
				maxViable = mainLoopEnd - 1;
		}
		else if (maxViable >= run.getLastUpdateTime())
			maxViable = run.getLastUpdateTime() - 1;
		
		long viableRange = maxViable - minViable;
		
		if (viableRange > 0 && !(maxViable < minVisible || minViable > maxVisible))
		{
			if (mainLoopEnd > 0 || !openSegment)
			{
				if (viableRange > 1000)
				{
					start = minViable + (viableRange/3);
					finish = start  + (viableRange/3);
				}
			}
			else
				start = minViable + (viableRange/2);
		}
		
		if (start == 0)	// We didn't manage to find a valid slot on the visible time-scale
		{
			start = mainLoopStart;
			finish = mainLoopEnd;
		}
			
		// Convert from UTC to engine-time. 
		start -= run.getStartTime();
		if (finish > 0)
			finish -= run.getStartTime();
		
		logStack.finishMethod();
		
		return new long[]{start, finish};
	}

	double findNearestTick(double value, Boolean mode)
	{
		// mode = null means find nearest tick
		// mode = true means find nearest tick above
		// mode = false means find nearest tick below

		int tickSize = statCon.getFilterPeriodSize();
		
		double diff = value%tickSize;

		if (diff > 0)
		{
			if (mode == null)
			{
				if (diff > tickSize/2)
					value += tickSize - diff;
				else
					value -= diff;
			}
			else if (mode.booleanValue())
				value += tickSize - diff;
			else
				value -= diff;
		}
		
		return value;
	}
	
	public TimeZoomSlider getZoomSlider()
	{
		return slider;
	}
	
	public boolean isAutoScaling()
	{
		return autoScaleButton.getSelection();
	}
	
	public void zoomSliderChanged(ZoomSliderEvent event)
	{
		checkBreach();

		if (!zooming)
		{
			// start-of-zoom
			try
			{
				zooming = true;
				statCon.getRunWidget().setZooming(zooming);
				
				//(conchRequestor = new ConchRequestor()).start();
			}
			catch (Exception e){e.printStackTrace();}
		}
		else if (event.finished)
		{
			// end-of-zoom
			boolean doit = true;
			
			if (conchRequestor != null)
			{
				if (conchRequestor.isAlive())
					try
					{
						conchRequestor.join();
					}
					catch (InterruptedException e1){e1.printStackTrace();}
				
				doit = conchRequestor.gotConch;
			}
			
			if (doit)
			{
				LogStack logStack = new LogStack(this, "zoomSliderChanged()");
				
				try
				{
					indicatorsBarPercentage = -1;
					configure(event.action == ZoomSliderEvent.TRANSPOSED);
					statCon.updateUI(logStack, true, false);
					statCon.getRunWidget().updateLogs(logStack, true);
				}
				catch (Exception e){e.printStackTrace();}
				
				if (conchRequestor != null)
				{
					statCon.getRunWidget().getRun().getCtmControllers().relinquishConch(getClass().getSimpleName() + ".zoomSliderChanged_FINISHED", false);
					conchRequestor = null;
				}
			}
			
			getSettings().save();
			
			zooming = false;
			statCon.getRunWidget().setZooming(zooming);
		}
	}
	
	class ConchRequestor extends Thread
	{
		public boolean gotConch;
		public void run()
		{
			String methodDesc = TimeScale.this.getClass().getSimpleName() + "::" + getClass().getSimpleName();
			try
			{
				statCon.getRunWidget().getRun().getCtmControllers().requestConch(methodDesc);
				gotConch = true;
			}
			catch (Exception e)
			{
				System.err.println(methodDesc + " failed to get the conch");
				e.printStackTrace();
			}
		}
	}

	public void widgetSelected(SelectionEvent evt)
	{
		if (evt.getSource() == autoScaleButton)
			try
			{
				if (autoScaleButton.getSelection())
				{
					zooming = true;
					statCon.getRunWidget().setZooming(zooming);
					boolean useConch = false;
					boolean gotConch = false;
					LogStack logStack = new LogStack(this, "widgetSelected()");
					
					try
					{
						if (useConch)
						{
							statCon.getRunWidget().getRun().getCtmControllers().requestConch(logStack.methodDesc());
							gotConch = true;
						}
						
						configure(true);
						statCon.updateUI(logStack, true, false);
					}
					catch (Exception e)
					{
						e.printStackTrace();
					}

					if (gotConch)
						statCon.getRunWidget().getRun().getCtmControllers().relinquishConch(logStack.methodDesc(), false);
					
					zooming = false;
					statCon.getRunWidget().setZooming(zooming);
				}
		
				getSettings().save();
			}
			catch (Exception exc)
			{
				exc.printStackTrace();
			}
	}
	public void widgetDefaultSelected(SelectionEvent e){widgetSelected(e);}

	public void zoomControlBarChanged(ZoomControlBarEvent event)
	{
		ZoomControlBar controlBar = (ZoomControlBar)event.getSource();
		
		if (controlBar == indicatorsBar)
		{
			if (!zooming)
			{
				// Start of indicatorsBar move
				try
				{
					zooming = true;
					statCon.getRunWidget().setZooming(zooming);
					
					(conchRequestor = new ConchRequestor()).start();
				}
				catch (Exception e){e.printStackTrace();}
			}
			else if (event.finished)
			{
				// End of indicatorsBar move
				if (conchRequestor != null)
				{
					if (conchRequestor.isAlive())
						try
						{
							conchRequestor.join();
						}
						catch (InterruptedException e1){e1.printStackTrace();}
					
					if (conchRequestor.gotConch)
					{
						LogStack logStack = new LogStack(this, "zoomControlBarChanged()");
						
						indicatorsBarPercentage = (indicatorsBar.getValue() - slider.getMinVisible()) / (slider.getMaxVisible() - slider.getMinVisible());
						
						positionIndicatorBar();
						
						try
						{
							statCon.updateUI(logStack, false, false);
						}
						catch (Exception e){e.printStackTrace();}
				
						statCon.getRunWidget().getRun().getCtmControllers().relinquishConch(getClass().getSimpleName() + ".zoomSliderChanged_FINISHED", false);
					}
					
					conchRequestor = null;
				}
				
				getSettings().save();
				
				zooming = false;
				statCon.getRunWidget().setZooming(zooming);
			}
		}
	}
			
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		
		settings = null;		
		getSettings().open();
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void dispose()
	{
		if (slider != null && !slider.isDisposed())
			slider.dispose();
		
		super.dispose();
	}
}
