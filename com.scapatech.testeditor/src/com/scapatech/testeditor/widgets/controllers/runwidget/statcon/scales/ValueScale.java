package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Set;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestController;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.StatCon;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.NullDialogSettings;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBar;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarListener;
import com.scapatech.ui.widgets.zoomslider.ZoomIndicator;
import com.scapatech.ui.widgets.zoomslider.ZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderListener;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderUtilities;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public abstract	class ValueScale extends Composite implements ZoomSliderListener, ZoomControlBarListener, SelectionListener, IDialogSettingsProvider
{
	public static final String AUTO_SCALE = "auto_scale";
	public static final String MAX_VIS = "max_visible";
	public static final String MIN_VIS = "min_visible";

	RunWidget parentRunWidget;
	protected ZoomSlider slider;
	protected Button autoScaleButton;
	
	public MenuManager menuManager;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	transient boolean configured;
	transient boolean zooming;
	transient boolean breached;
	
	transient double minDataValue, maxDataValue;			// These 2 values are in the units of the underlying data-model
	transient double preferredMinVis, preferredMaxVis;		// These 2 are in the scale's presentation units

	transient ConchRequestor conchRequestor;	// Request the conch in the background while the zoomslider is zooming

	public ValueScale(Composite parent, RunWidget runWidget, String title)
	{
		super(parent, SWT.NONE);
		
		this.parentRunWidget = runWidget;
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		autoScaleButton = new Button(this, SWT.TOGGLE);
		autoScaleButton.setImage(ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_MINI_UP));
		autoScaleButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)autoScaleButton.getLayoutData()).heightHint = 16;
		autoScaleButton.setSelection(true);
		
		slider = new ZoomSlider(this);
		slider.lock(ZoomSlider.MIN, true);
		slider.setForeground(getDisplay().getSystemColor(SWT.COLOR_WIDGET_BORDER));
		slider.setBackground(getDisplay().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
		slider.setTitle(title);
		slider.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		/*
		menuManager = new MenuManager();
		IMenuListener listener = new IMenuListener()
		{
			public void menuAboutToShow(IMenuManager menuManager)
			{
				fillContextMenu(menuManager);
			}
		};
		menuManager.addMenuListener(listener);
		menuManager.setRemoveAllWhenShown(true);
		Menu menu = menuManager.createContextMenu(slider);
		slider.setMenu(menu);
		*/
		
		slider.addZoomSliderListener(this);
		autoScaleButton.addSelectionListener(this);
	}
	
	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(AUTO_SCALE, autoScaleButton.getSelection());
		settings.put(MAX_VIS, getValueInNeutralUnits(slider.getMaxVisible()));
		settings.put(MIN_VIS, getValueInNeutralUnits(slider.getMinVisible()));
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		autoScaleButton.setSelection(ScapaDialogSettings.getBoolean(settings, AUTO_SCALE, autoScaleButton.getSelection()));	// rely on the initial button state to provide our default
		preferredMaxVis = getValueInScaleUnits(ScapaDialogSettings.getDouble(settings, MAX_VIS, 0));
		preferredMinVis = getValueInScaleUnits(ScapaDialogSettings.getDouble(settings, MIN_VIS, 0));
	}

	public void fillContextMenu(IMenuManager manager)
	{
		fillContributionManager(manager);
	}
	
	public void fillContributionManager(IContributionManager manager){}
	
	protected StatCon getStatCon()
	{
		return parentRunWidget.getStatCon();
	}
	
	protected CtmRun getRun()
	{
		return parentRunWidget.getRun();
	}
	
	public ZoomSlider getZoomSlider()
	{
		return slider;
	}
	
	public boolean isAutoScaling()
	{
		return autoScaleButton.getSelection();
	}
	
	/*
	 * Converts a value in neutral units to its equivalent value in scale units.
	 */
	protected double getValueInScaleUnits(double value)
	{
		return value;
	}
	
	/*
	 * Converts a value in scale units to its equivalent value in neutral units.
	 */
	protected double getValueInNeutralUnits(double value)
	{
		return value;
	}
	
	public boolean isConfigured()
	{
		return configured;
	}
	
	/*
	 * Return a nice-round-number to act as neat upper limit for the scale.
	 */
	private double niceMaxLim(double val)
	{
		double nice = Math.pow(10.0, ZoomSliderUtilities.calculateOOM(val)); // Create a nice-round-number (2,5,10,20,50,100...) of the same order-of-magnitude as the specified value, as an initial estimate. 
		
		// Keep increasing the nice-round-number until it exceeds the specified value.
		while (val > nice)
		{
			if (val < nice * 2)
				nice *= 2;
			else if (val < nice * 5)
				nice *= 5;
			else
				nice *= 10;
		}
		
		double minMax = getMinMaxLimit();
		
		return minMax > 0 && nice < minMax ? minMax : nice;
	}
	
	protected double getMinMaxLimit()
	{
		return 0;
	}
	
	protected double getControlLimitMultiplier()
	{
		return 2;
	}
	
	protected double getDefaultMaxVis(double maxData, double maxLim)
	{
		return maxData > 0 ? maxData * 1.1 : (maxLim / 5);
	}
	
	public boolean setDataRange(LogStack logStack, double dataMin, double dataMax, double controlMax, boolean refreshData) throws ZoomSliderConfigurationException
	{
		boolean modified = false;
		
		if (!zooming)
		{
			logStack.startMethod(this, "set '" + slider.getTitle() + "' DataRange(" + dataMin + "->" + dataMax + ", cntrl:" + controlMax + ")");
			
			if (dataMax >= dataMin)
			{
				TestEditorPlugin.debugger.debug(logStack.methodDesc(), (configured?"":"Not-") + "Configured - SliderConfig: " + slider.describeConfig() + " - Cache: " + preferredMinVis + "->" + preferredMaxVis);
		
				double myMax = getValueInScaleUnits(maxDataValue = dataMax);
				double myMin = getValueInScaleUnits(minDataValue = dataMin);
				double myCntrlMax = getValueInScaleUnits(controlMax);
				double niceMaxLim = niceMaxLim(0);
				double dataBasedLimit = myMax * 7;	// Multiply specified value by 7 so that, when the slider is fully zoomed-out, the specified value is shown near the bottom of the graph-area (at 1/7th the height of the graph-area).
				
				if (myMax != dataMax)
					TestEditorPlugin.debugger.debug(logStack.methodDesc(), "Data-Range in Scale-Units:[" + myMin + "->" + myMax + ", cntrl:" + myCntrlMax + "]");
				
				if (myCntrlMax > 0)
				{
					double controlBasedLimit = myCntrlMax * getControlLimitMultiplier();
					niceMaxLim = niceMaxLim(dataBasedLimit > controlBasedLimit ? dataBasedLimit : controlBasedLimit);
				}
				else
					niceMaxLim = niceMaxLim(dataBasedLimit); 
				
				double newMaxLim = niceMaxLim;
				double newMaxVis = getDefaultMaxVis(myMax, newMaxLim);
				
				if (!configured)
				{
					if (preferredMaxVis > 0 && preferredMaxVis <= newMaxLim)
						if (preferredMaxVis >= myMax * 1.1 || !autoScaleButton.getSelection())
							newMaxVis = preferredMaxVis;
				}
				else
				{
					double oldMaxVis = slider.getMaxVisible();
					double oldMaxLim = slider.getMaxLimit();
					
					newMaxLim = oldMaxLim;
					newMaxVis = oldMaxVis;
					
					if (autoScaleButton.getSelection())
					{
						if (myMax * 1.1 > oldMaxVis)
						{
							newMaxVis = myMax * 1.1;	// Zoom-out (increase the max-visible).
						}
						else if (refreshData)
						{		
							// If refreshData is true that means we have special permission to zoom-in even if it means moving the graph-lines up the screen
							
							if (myMax > 0)
							{
								// If the visible data is being presented too low on screen (all in the bottom tenth), then zoom-in a bit
								// but only so far, so that the visible data still remains quite low on screen (all in the bottom seventh). 
								if (myMax < (oldMaxVis / 10))
									newMaxVis = myMax * 7;		
							}
							else
								newMaxVis = getDefaultMaxVis(myMax, niceMaxLim);	// There is no visible data (or its all zeros), so we can spring back to our default max-visible.
						}
					}
							
					if (niceMaxLim > oldMaxLim)
						newMaxLim = niceMaxLim;		// Increase the max-limit
					else if (niceMaxLim < oldMaxLim && (niceMaxLim > newMaxVis || refreshData))
						newMaxLim = niceMaxLim; 	// Decrease the max-limit, but only if the new limit is currently out-of-sight, i.e. above slider's max-visible, or if we've been given permission, i.e. if refreshData is true.
					
					if (newMaxVis != oldMaxVis || newMaxLim != oldMaxLim)
						configured = false;
				}
				
				if (!configured)
				{
					if (newMaxVis > newMaxLim)
						newMaxLim = niceMaxLim(newMaxVis);	// Belt-and-braces - If we've done our job right newMaxVis should not be greater than newMaxLim, but probably best to make sure.
				
					modified = configureSlider(newMaxLim, newMaxVis);
					configured = true;
				}
				
				checkBreach();
			}
			else
				TestEditorPlugin.logWarning(logStack.methodDesc(), "Invalid Range");
			
			logStack.finishMethod();
		}
		
		return modified;
	}
	
	public boolean configureSlider(double lim, double vis) throws ZoomSliderConfigurationException
	{
		boolean modified = false;
		
		// Calculate a suitable resolution based on dividing the range into 10,000 ticks (but don't let the resolution go above 1)
		int resOom = ZoomSliderUtilities.calculateOOM(lim) - 4;				
		double res = resOom >= 0 ? 1 : Double.parseDouble("1.0E" + resOom);

		// We only set modified to true if the slider's limit or resolution has changed because only those changes 
		// affect the size/layout of the slider. Changes to just the visible range don't affect the slider's size. 
		if ((modified = (lim != slider.getMaxLimit() || res != slider.getResolution())) || vis != slider.getMaxVisible())
			slider.configure(0, lim, 0, vis, res);
		
		return modified;
	}
	
	void checkBreach()
	{
		double max = getValueInScaleUnits(maxDataValue);
		
		//double minRange = slider.getMinRange();
		//if (max < minRange)
		//	max = minRange;

		// Note: we're effectively using (max * 1.1) here, but we use (max * 1.099999) to avoid a tiny rounding error
		// that comes into play when we do the comparison
		if (slider.getMaxVisible() < max * 1.099999)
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
	
	public abstract void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedTimerValues, Hashtable<Long, Hashtable<String, Double>> indicatedSystemValues, Hashtable<Integer, Integer> metrics2Scales);
	
	protected boolean removeDanglingIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues, Hashtable<Long, ZoomIndicator> existingIndicators, String [] metrics)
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
			else
			{
				// Also remove if the new timer set doesn't refer to the metric(s) specified (which are deemed to be associated with the existing indicator).
				if (metrics != null)
					for (int i=0; i<metrics.length && !remove; i++)
						remove = indicatedValues.get(tmp).get(metrics[i]) == null;
			}
			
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

	protected boolean updateIndicator(Long id, Hashtable<Long, ZoomIndicator> indicators, double value, String timerMetricForColor)
	{
		boolean updateRequired = false;

		ZoomIndicator indicator = indicators.get(id);

		RGB color = Utilities.isBlank(timerMetricForColor) ? parentRunWidget.getSystemMetricColor(id.longValue()) : parentRunWidget.getTimerColor(id.longValue(), timerMetricForColor, null);
		
		if (indicator == null)
		{
			indicators.put(id, indicator = new ZoomIndicator(slider, value, color));
			updateRequired = true;
		}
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

	protected boolean removeDanglingBars(ArrayList<String> newComponentNames, Hashtable<String, ZoomControlBar> existingBars, boolean testIsControllable)
	{
		Enumeration<String> existingBarNames = existingBars.keys();	// Names of existing control bars (component names are used).
		
		ArrayList<String> removees = new ArrayList<String>();	// The names of the control bars we mean to remove
		
		// Loop through existing bars, marking them for deletion if they are no longer required
		String tmp;
		while (existingBarNames.hasMoreElements())
		{
			tmp = existingBarNames.nextElement();
			
			if (!testIsControllable || newComponentNames == null || newComponentNames.size() == 0 || !newComponentNames.contains(tmp))
				removees.add(tmp);	// Mark existing bar for removal
		}
		
		// Remove the marked bars
		for (int i=0; i<removees.size(); i++)
		{
			ZoomControlBar bar = existingBars.get(tmp = removees.get(i));
			slider.removeZoomControlBar(bar);
			bar.dispose();
			existingBars.remove(tmp);
		}

		return removees.size() > 0;	// Return true if we removed any bars.
	}
	
	protected boolean expandForBars()
	{
		boolean expanded = false;
		
		if (autoScaleButton.getSelection())
		{
			double maxBar = slider.getZoomControlBarsCollection().getMaxValue();
			
			if (maxBar * 1.1 > slider.getMaxVisible())
				try
				{
					slider.setMaxVisible(maxBar * 1.1);
					expanded = true;
				}
				catch (ZoomSliderConfigurationException e)
				{
					System.err.println("Cannot configure " + slider.getTitle() + " slider with max visible value: " +  (maxBar * 1.1) + " - " + e.getMessage());
				}
		}
		
		return expanded;
	}
	
	protected String getComponentNameForBar(Hashtable<String, ZoomControlBar> bars, ZoomControlBar bar)
	{
		Enumeration<String> names = bars.keys();
		String name = null;
		
		while (names.hasMoreElements() && name == null)
			if (bars.get(name = names.nextElement()) != bar)
				name = null;
		
		return name;
	}
	
	double findNearestTick(double value, Boolean mode)
	{
		// mode = null means find nearest tick
		// mode = true means find nearest tick above
		// mode = false means find nearest tick below

		double tickSize = slider.getIncrement();
		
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
	
	public void zoomSliderChanged(ZoomSliderEvent event)
	{
		LogStack logStack = new LogStack(this, "zoomSliderChanged()");
		
		checkBreach();

		if (!zooming)
		{
			// start-of-zoom
			zooming = true;
			parentRunWidget.setZooming(zooming);
			
			//try{(conchRequestor = new ConchRequestor()).start();}catch (Exception e){e.printStackTrace();}
		}
		else if (event.finished)
		{
			// end-of-zoom
			boolean doit = true;
			zooming = false;
			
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
				try
				{
					getStatCon().updateUI(logStack, false, false);
					
				}
				catch (Exception e){e.printStackTrace();}
			
				if (conchRequestor != null)
				{
					getRun().getCtmControllers().relinquishConch(logStack.methodDesc(), false);
					conchRequestor = null;
				}
			}
			
			getSettings().save();
			
			parentRunWidget.setZooming(zooming);
		}
	}
	
	public void handleControlChange(CtmTestController testController, ZoomControlBar bar) throws ScapaJapiException
	{
		// do nothing by default
	}
	
	public void zoomControlBarChanged(ZoomControlBarEvent event)
	{
		ZoomControlBar controlBar = (ZoomControlBar)event.getSource();
		
		if (!zooming)
		{
			// Start of indicatorsBar move
			try
			{
				zooming = true;
				parentRunWidget.setZooming(zooming);
				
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
					try
					{
						CtmTestController testController = parentRunWidget.getTestController();
						
						if (testController != null)
							handleControlChange(testController, controlBar);
					}
					catch (Exception e){e.printStackTrace();}
			
					getRun().getCtmControllers().relinquishConch(getClass().getSimpleName() + ".zoomSliderChanged_FINISHED", false);
				}
				
				conchRequestor = null;
			}
			
			zooming = false;
			parentRunWidget.setZooming(zooming);
		}
	}

	
	protected class ConchRequestor extends Thread
	{
		public boolean gotConch;
		public void run()
		{
			String methodDesc = ValueScale.this.getClass().getSimpleName() + "::" + getClass().getSimpleName();
			try
			{
				getRun().getCtmControllers().requestConch(methodDesc);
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
		LogStack logStack = new LogStack(this, "widgetSelected()");
		
		try
		{
			if (evt.getSource() == autoScaleButton)
			{
				if (autoScaleButton.getSelection())
					getStatCon().updateUI(logStack, false, false);
		
				getSettings().save();
			}
		}
		catch (Exception exc)
		{
			exc.printStackTrace();
		}
	}
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = uniqueSettingsId == null ? new NullDialogSettings() : new ScapaDialogSettings(this, uniqueSettingsId + "\\" + getClass().getSimpleName())) : settings;
	}
	
	public void setUniqueSettingsId(String settingsId)
	{
		this.uniqueSettingsId = settingsId;
		
		settings = null;		
		getSettings().open();
	}
	
	public void dispose()
	{
		slider.dispose();
		super.dispose();
	}
}
