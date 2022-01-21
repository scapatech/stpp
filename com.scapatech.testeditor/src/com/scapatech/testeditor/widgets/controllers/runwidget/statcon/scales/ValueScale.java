package com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales;

import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DirectColorModel;
import java.awt.image.FilteredImageSource;
import java.awt.image.IndexColorModel;
import java.awt.image.RGBImageFilter;
import java.awt.image.WritableRaster;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Set;
import java.util.Vector;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.IMenuManager;
import org.eclipse.jface.action.MenuManager;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunningTest;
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

public abstract	class ValueScale extends Composite implements ZoomSliderListener, ZoomControlBarListener, SelectionListener, IDialogSettingsProvider
{
	public static final String AUTO_SCALE = "auto_scale";
	public static final String MAX_VIS = "max_visible";
	public static final String MIN_VIS = "min_visible";

	//protected RuntimeControlWidget parentControls;
	RunWidget parentRunWidget;
	protected ZoomSlider slider;
	protected Button autoScaleButton;
	
	public MenuManager menuManager;
	
	ScapaDialogSettings settings;
	String uniqueSettingsId;
	
	transient boolean configured;
	transient boolean zooming;
	transient boolean breached;
	
	transient double minDataValue, maxDataValue;	// These 2 values are in the units of the underlying data-model
	transient double minVis, maxVis;				// These 2 are in the scale's presentation units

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
		maxVis = getValueInScaleUnits(ScapaDialogSettings.getDouble(settings, MAX_VIS, 0));
		minVis = getValueInScaleUnits(ScapaDialogSettings.getDouble(settings, MIN_VIS, 0));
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
	
	public void autoScale() throws ZoomSliderConfigurationException
	{
		if (autoScaleButton.getSelection())
		{
			double maxValue = 0;
			double tmp = 0;
			
			Vector<?> bars = slider.getZoomControlBarsCollection().getZoomControlBars();
			for (int i=0; i<bars.size(); i++)
				if ((tmp = ((ZoomControlBar)bars.get(i)).getValue()) > maxValue)
					maxValue = tmp;

			Vector<?> indicators = slider.getZoomIndicatorsCollection().getZoomIndicators();
			for (int i=0; i<indicators.size(); i++)
				if ((tmp = ((ZoomIndicator)indicators.get(i)).getValue()) > maxValue)
					maxValue = tmp;
			
			if (maxValue > (slider.getMaxVisible() * 0.90))
			{
				maxValue += maxValue/10;
				
				expandSliderToAccomodateValue(maxValue);
				
				slider.setMaxVisible(maxValue);
			}
		}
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

	public boolean setDataRange(double min, double max) throws ZoomSliderConfigurationException
	{
		boolean modified = false;
		
		if (!zooming)
		{
			if (max >= min && max > 0)
			{
				minDataValue = min;
				maxDataValue = max;
				
				max = getValueInScaleUnits(max);
				min = getValueInScaleUnits(min);
				
				if (!autoScaleButton.getSelection() && maxVis > 0 && minVis >= 0 && maxVis > minVis)
				{
					max = maxVis;
					min = minVis;
				}
				
				double minRange = slider.getMinRange();
				if (max - min < minRange)
					max = min + minRange;
				
				try
				{
					if (autoScaleButton.getSelection() && (!configured || max * 1.1 > slider.getMaxVisible()))
					{
						max *= 1.1;
						configured = false;
					}
					
					if (!configured)
					{
						double oldLimit = slider.getMaxLimit();
						
						slider.configure(0, getValueInScaleUnits(maxDataValue) * 7, 0, max, slider.getResolution());
						configured = true;
						
						modified = oldLimit != slider.getMaxLimit();
					}
				}
				catch (ZoomSliderConfigurationException e)
				{
					System.err.println("Cannot configure " + slider.getTitle() + " slider with data-range: " + min + ">" + max + " - " + e.getMessage());
				}
				
				checkBreach();
			}
		}
		
		return modified; 
	}

	public boolean setDataRange_Old(double min, double max)
	{
		boolean modified = false;
		
		if (!zooming)
		{
			if (max >= min)
			{
				minDataValue = min;
				maxDataValue = max;
				
				max = getValueInScaleUnits(max);
				min = getValueInScaleUnits(min);
				
				if (!autoScaleButton.getSelection() && maxVis > 0 && minVis >= 0 && maxVis > minVis)
				{
					max = maxVis;
					min = minVis;
				}
				
				double minRange = slider.getMinRange();
				if (max - min < minRange)
					max = min + minRange;
				
				try
				{
					modified = expandSliderToAccomodateValue(max * 2);	// modified variable is used to indicate to caller that a layout is required (because max value has increased). 
					
					if (autoScaleButton.getSelection())
					{
						if (!configured || max * 1.1 > slider.getMaxVisible())
						{
							slider.setMaxVisible(max * 1.1);
							configured = true;
						}
					}
					else
					{
						if (!configured)
						{
							slider.configure(slider.getMinLimit(), slider.getMaxLimit(), min, max, slider.getResolution());
							configured = true;
						}
					}
				}
				catch (ZoomSliderConfigurationException e)
				{
					System.err.println("Cannot configure " + slider.getTitle() + " slider with data-range: " + min + ">" + max + " - " + e.getMessage());
				}
				
				checkBreach();
			}
			//else
			//	System.out.println("Cannot configure " + slider.getTitle() + " slider with data-range: " + min + ">" + max + " - max must be greater than min.");
		}
		
		return modified; 
	}
	
	public boolean isConfigured()
	{
		return configured;
	}
	
	void checkBreach()
	{
		//if (autoScaleButton.getSelection())
		{
			double max = getValueInScaleUnits(maxDataValue);
			
			double minRange = slider.getMinRange();
			if (max < minRange)
				max = minRange;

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
	}
	
	public boolean expandSliderToAccomodateValue(double newValue) throws ZoomSliderConfigurationException
	{
		boolean expanded = newValue > slider.getMaxLimit() * 0.80;
		if (expanded)
			slider.setMaxLimit(newValue + (newValue/5));
		
		return expanded;
	}
	
	public abstract void configureIndicators(Hashtable<Long, Hashtable<String, Double>> indicatedValues);
	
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

	protected boolean updateIndicator(Long timerId, Hashtable<Long, ZoomIndicator> indicators, double value, String metricForColor)
	{
		boolean updateRequired = false;

		RGB color = parentRunWidget.getTimerColor(timerId.longValue(), metricForColor, null);
		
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
					//getStatCon().updateGraphs();
					getStatCon().updateUI(false, false);
					
				}
				catch (Exception e){e.printStackTrace();}
			
				if (conchRequestor != null)
				{
					getRun().getCtmControllers().relinquishConch(getClass().getSimpleName() + ".zoomSliderChanged_FINISHED", false);
					conchRequestor = null;
				}
			}
			
			getSettings().save();
			
			parentRunWidget.setZooming(zooming);
		}
	}
	
	public void handleControlChange(RunningTest runningTest, ZoomControlBar bar) throws ScapaJapiException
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
						RunningTest runningTest = parentRunWidget.getRunningTest();
						
						if (runningTest != null)
							handleControlChange(runningTest, controlBar);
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
		try
		{
			if (evt.getSource() == autoScaleButton)
			{
				if (autoScaleButton.getSelection())
					getStatCon().updateUI(false, false);
		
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


	
	
	// Below are some bits and pieces of code attempting to colorise images (so the images on the control bars can match their timer colours).
	
	// Haven't got it working yet !!!

    protected java.awt.Image dye(BufferedImage image, java.awt.Color color)
    {
    	//BufferedImage original = ... // dimensions width x height, black on transparent

    			// create red image
    			//BufferedImage redVersion = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    			//Graphics2D g = (Graphics2D) redVersion.getGraphics();
    			//g.setColor(Color.red);
    			//g.fillRect(0, 0, width, height);

    			// paint original with composite
    			//g.setComposite(AlphaComposite.DstIn);
    			//g.drawImage(image, 0, 0, width, height, 0, 0, width, height, null);
    	
        /*
    	int w = image.getWidth();
        int h = image.getHeight();
        BufferedImage dyed = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dyed.createGraphics();
        g.setColor(color);
        g.fillRect(0,0,w,h);
        g.setComposite(AlphaComposite.SrcAtop);
        g.drawImage(image, 0,0, null);
        g.dispose();
        return dyed;
        */
        
        
        java.awt.Image newMapImage = Toolkit.getDefaultToolkit().createImage(
                new FilteredImageSource(image.getSource(), new XorFilter()));
        
        return newMapImage;
    }
    
	class XorFilter extends RGBImageFilter
	{
    	public int filterRGB(int x, int y, int argb)
    	{
    		return ((argb & 0xff000000) | (argb ^ 0x00ffffff));
    		
    		/*
    		Color thisColor = new Color(rgb);
			
    		if(compareColor(oldColor, thisColor, tol))
    		{
				return newColor.getRGB();
			}
			
			return rgb;
			*/
    	}
	}
    
    protected static BufferedImage convertToAWT(ImageData data)
    {
        ColorModel colorModel = null;
        PaletteData palette = data.palette;
        if (palette.isDirect) {
          colorModel = new DirectColorModel(data.depth, palette.redMask, palette.greenMask,
              palette.blueMask);
          BufferedImage bufferedImage = new BufferedImage(colorModel, colorModel
              .createCompatibleWritableRaster(data.width, data.height), false, null);
          WritableRaster raster = bufferedImage.getRaster();
          int[] pixelArray = new int[3];
          for (int y = 0; y < data.height; y++) {
            for (int x = 0; x < data.width; x++) {
              int pixel = data.getPixel(x, y);
              RGB rgb = palette.getRGB(pixel);
              pixelArray[0] = rgb.red;
              pixelArray[1] = rgb.green;
              pixelArray[2] = rgb.blue;
              raster.setPixels(x, y, 1, 1, pixelArray);
            }
          }
          return bufferedImage;
        } else {
          RGB[] rgbs = palette.getRGBs();
          byte[] red = new byte[rgbs.length];
          byte[] green = new byte[rgbs.length];
          byte[] blue = new byte[rgbs.length];
          for (int i = 0; i < rgbs.length; i++) {
            RGB rgb = rgbs[i];
            red[i] = (byte) rgb.red;
            green[i] = (byte) rgb.green;
            blue[i] = (byte) rgb.blue;
          }
          if (data.transparentPixel != -1) {
            colorModel = new IndexColorModel(data.depth, rgbs.length, red, green, blue,
                data.transparentPixel);
          } else {
            colorModel = new IndexColorModel(data.depth, rgbs.length, red, green, blue);
          }
          BufferedImage bufferedImage = new BufferedImage(colorModel, colorModel
              .createCompatibleWritableRaster(data.width, data.height), false, null);
          WritableRaster raster = bufferedImage.getRaster();
          int[] pixelArray = new int[1];
          for (int y = 0; y < data.height; y++) {
            for (int x = 0; x < data.width; x++) {
              int pixel = data.getPixel(x, y);
              pixelArray[0] = pixel;
              raster.setPixel(x, y, pixelArray);
            }
          }
          return bufferedImage;
        }
      }  

    protected static ImageData convertToSWT(BufferedImage bufferedImage) {
        if (bufferedImage.getColorModel() instanceof DirectColorModel) {
          DirectColorModel colorModel = (DirectColorModel) bufferedImage.getColorModel();
          PaletteData palette = new PaletteData(colorModel.getRedMask(), colorModel.getGreenMask(),
              colorModel.getBlueMask());
          ImageData data = new ImageData(bufferedImage.getWidth(), bufferedImage.getHeight(),
              colorModel.getPixelSize(), palette);
          WritableRaster raster = bufferedImage.getRaster();
          int[] pixelArray = new int[3];
          for (int y = 0; y < data.height; y++) {
            for (int x = 0; x < data.width; x++) {
              raster.getPixel(x, y, pixelArray);
              int pixel = palette.getPixel(new RGB(pixelArray[0], pixelArray[1], pixelArray[2]));
              data.setPixel(x, y, pixel);
            }
          }
          return data;
        } else if (bufferedImage.getColorModel() instanceof IndexColorModel) {
          IndexColorModel colorModel = (IndexColorModel) bufferedImage.getColorModel();
          int size = colorModel.getMapSize();
          byte[] reds = new byte[size];
          byte[] greens = new byte[size];
          byte[] blues = new byte[size];
          colorModel.getReds(reds);
          colorModel.getGreens(greens);
          colorModel.getBlues(blues);
          RGB[] rgbs = new RGB[size];
          for (int i = 0; i < rgbs.length; i++) {
            rgbs[i] = new RGB(reds[i] & 0xFF, greens[i] & 0xFF, blues[i] & 0xFF);
          }
          PaletteData palette = new PaletteData(rgbs);
          ImageData data = new ImageData(bufferedImage.getWidth(), bufferedImage.getHeight(),
              colorModel.getPixelSize(), palette);
          data.transparentPixel = colorModel.getTransparentPixel();
          WritableRaster raster = bufferedImage.getRaster();
          int[] pixelArray = new int[1];
          for (int y = 0; y < data.height; y++) {
            for (int x = 0; x < data.width; x++) {
              raster.getPixel(x, y, pixelArray);
              data.setPixel(x, y, pixelArray[0]);
            }
          }
          return data;
        }
        return null;
      }
	
    public static ImageData convertAWTImageToSWT(java.awt.Image image) {
        if (image == null) {
            throw new IllegalArgumentException("Null 'image' argument.");
        }
        int w = image.getWidth(null);
        int h = image.getHeight(null);
        if (w == -1 || h == -1) {
            return null;
        }
        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics g = bi.getGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return convertToSWT(bi);
    }
    
	public static ImageData getControlImageData(Image image, RGB colour)
	{
		//Image image = ScapaImageManager.INSTANCE.getImage(ScapaImageManager.IMG_GRAPH_OUTLINE);
		
		ImageData data = image.getImageData();
		
		RGB [] dataPallete = data.getRGBs();
		
		if (dataPallete != null)
		{
			RGB [] newPallete = new RGB[dataPallete.length + 1];
			for (int i=0; i<dataPallete.length; i++)
			{
				newPallete[i] = dataPallete[i];
			}
			newPallete[dataPallete.length] = colour;
			
			PaletteData newDataPalette = new PaletteData(newPallete);
			
			data = new ImageData(data.width, data.height, data.depth, newDataPalette, data.scanlinePad, data.data);
			
			int transparentPixel = data.transparentPixel;
			data.transparentPixel = -1;
			for (int y = 0; y < data.height; y++) {
				for (int x = 0; x < data.width; x++) {
						data.setPixel(x, y, newPallete.length - 1);
				}
			}
			data.transparentPixel = transparentPixel;

		}
		else
		{
			int pixel = data.palette.getPixel(colour);
			
			for (int y = 0; y < data.height-3; y++) {
				for (int x = 3; x < data.width; x++) {
						data.setPixel(x, y, pixel);
				}
			}
		}
		
		return data;
	}
}
