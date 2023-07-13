package com.scapatech.ui.widgets;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.FocusAdapter;
import org.eclipse.swt.events.FocusEvent;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBar;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarListener;
import com.scapatech.ui.widgets.zoomslider.ZoomImageBar;
import com.scapatech.ui.widgets.zoomslider.ZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderListener;

public class IntegerSelector extends Composite
{
	Control textual;
	ZoomSlider slider;
	ZoomControlBar bar;
	
	Button nextButton, previousButton;
	
	Label maxLabel;
	
	IntSelectorModifyListener modifyListener; 
	IntSelectorZoomControlBarListener barListener;
	IntSelectorZoomSliderListener sliderListener;
	IntSelectorNumericVerifyListener verifyListener;
	IntSelectorSelectionListener selectionListener;
	IntSelectorFocusListener focusListener;
	
	int maxValue = -1;
	int minValue = 0;
	
	boolean textEditable = false;
	boolean lefty = true;
	
	boolean horizontal = false;
    
	public IntegerSelector(Composite parent, boolean horizontal, boolean textEditable, boolean textFirst)
	{
		this(parent, null, null, null, horizontal, textEditable, textFirst);
	}
	
    public IntegerSelector(Composite parent, String title, Image img, RGB color, boolean horizontal, boolean textEditable, boolean textFirst)
    {
        super(parent, SWT.NONE);
        
        this.horizontal = horizontal;
        this.textEditable = textEditable;
        lefty = textFirst;
        
        setBackground(parent.getBackground());
		//setBackground(Display.getDefault().getSystemColor(SWT.COLOR_YELLOW));
        
        if (horizontal)
        	setLayout(new GridLayout(4, false));
        else
        	setLayout(new GridLayout());
        
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		if (lefty)
			createTextualWidget(this, null);
		
		if (horizontal)
		{
			previousButton = new Button(this, SWT.PUSH);
			previousButton.setText("<");
		}
		else
		{
			nextButton = new Button(this, SWT.PUSH);
			nextButton.setImage(ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_MINI_UP));
			nextButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			((GridData)nextButton.getLayoutData()).heightHint = 16;
		}
		
		try
		{
			slider = new ZoomSlider(this, minValue, 100, minValue, 100, 1);
			slider.setLayoutData(new GridData(horizontal ? GridData.FILL_HORIZONTAL : GridData.FILL_BOTH));
			((GridData)slider.getLayoutData()).heightHint = 23;
			slider.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_LIST_BACKGROUND));
			if (title != null)
				slider.setTitle(title);
			

			if (horizontal)
			{
				slider.setSliderOrientation(ZoomSlider.HORIZONTAL);
				slider.setDirection(ZoomSlider.DECREASING);
			}
			
			if (img != null)
				bar = new ZoomImageBar(slider, 0, img, null, 18);
			else
				bar = new ZoomControlBar(slider);

			if (color != null)
				bar.setColor(color);
		}
		catch (ZoomSliderConfigurationException e)
		{
			ScapaUIPlugin.DBG.error("Zoom Slider exception caught - unable to construct Zoom Slider");
		}
		
		if (horizontal)
		{
			nextButton = new Button(this, SWT.PUSH);
			nextButton.setText(">");
		}
		else
		{
			previousButton = new Button(this, SWT.PUSH);
			previousButton.setImage(ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_MINI_DOWN));
			previousButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			((GridData)previousButton.getLayoutData()).heightHint = 16;
		}
		
		previousButton.setEnabled(false);

		if (!lefty)
			createTextualWidget(this, null);

		int defaultValue = 1;
		
		updateText(defaultValue);
		updateZoomSlider(defaultValue);
		updateButtons(defaultValue);
				
		modifyListener = new IntSelectorModifyListener();
		verifyListener = new IntSelectorNumericVerifyListener();
		barListener = new IntSelectorZoomControlBarListener();
		selectionListener = new IntSelectorSelectionListener();
		sliderListener = new IntSelectorZoomSliderListener();
		focusListener = new IntSelectorFocusListener();

		if (textual instanceof Text)
		{
			((Text)textual).addModifyListener(modifyListener);
			((Text)textual).addVerifyListener(verifyListener);
			textual.addFocusListener(focusListener);
		}
		bar.addZoomControlBarListener(barListener);
		previousButton.addSelectionListener(selectionListener);		
		nextButton.addSelectionListener(selectionListener);
		slider.addZoomSliderListener(sliderListener);
    }
    
    public int getValue()
    {
    	return (int)bar.getValue();
    }
    
    public void setValue(int value)
    {
		updateZoomSlider(value);
		updateText(value);				
		updateButtons(value);
    }
    
	protected void updateContainer(int newValue)
	{
		// Sub-classes should override
	}
	
	protected void saveContainerSettings()
	{
		// Sub-classes should override
	}

	void createTextualWidget(Composite parent, Image img)
    {
		Composite c = new Composite(parent, SWT.NONE);
		c.setLayout(img == null ? new GridLayout(): new GridLayout(2,false));
		((GridLayout)c.getLayout()).marginWidth = 0;
		((GridLayout)c.getLayout()).marginHeight = 0;
		
		if (img != null)
		{
			Label l = new Label(c, SWT.NONE);
			l.setImage(img);
		}
		
    	if (textEditable)
		
			textual = new Text(c, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.RIGHT);
		else
		{
			textual = new Label(c, SWT.CENTER);
			textual.setBackground(getBackground());
			textual.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_BLUE));
		}
    	textual.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		if (horizontal)
		{
			c.setLayoutData(new GridData());
			((GridData)c.getLayoutData()).widthHint = 50;
		}
		else
		{
			c.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			
			Composite ofComp = new Composite(parent, SWT.NONE);
			ofComp.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			ofComp.setLayout(new GridLayout());
			//((GridLayout)ofComp.getLayout()).marginWidth = 0;
			((GridLayout)ofComp.getLayout()).marginHeight = 0;

			//Label l = new Label(ofComp, SWT.NONE);
			//l.setText("of");
			
			maxLabel = new Label(ofComp, SWT.RIGHT);
			maxLabel.setText("of ?");
			maxLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		}
    }
    
    public void setEnabled(boolean enabled)
    {
    	textual.setEnabled(enabled);

    	bar.setEnabled(enabled);
    	slider.setEnabled(enabled);
    	
    	slider.setBackground(getDisplay().getSystemColor(enabled ? SWT.COLOR_LIST_BACKGROUND : SWT.COLOR_WIDGET_BACKGROUND));
    	slider.setForeground(getDisplay().getSystemColor(enabled ? SWT.COLOR_LIST_FOREGROUND : SWT.COLOR_DARK_GRAY));
    	slider.recreateScale();
    	
    	previousButton.setEnabled(enabled);
    	nextButton.setEnabled(enabled);
    }
    
    public void setZoomable(boolean zoomable)
    {
    	slider.setZoomable(zoomable);
    }
    
    public int getMaxValue()
    {
    	return maxValue;
    }
    
    public void setRange(int min, int max)
    {
    	minValue = min;
    	setMaxValue(max);
    }
    
    public void configureSlider(int min, int max, int minVis, int maxVis, int resolution)
    {
    	setRange(min, max);
    	
    	if ((double)minVis != slider.getMinVisible() || (double)maxVis != slider.getMaxVisible() || (double)resolution != slider.getResolution())
			try
    		{
				slider.configure(min, max, minVis, maxVis, resolution);
			}
    		catch (ZoomSliderConfigurationException e)
    		{
				e.printStackTrace();
			}
    }
    
    public int getMaxVis()
    {
    	return (int)slider.getMaxVisible();
    }

    public void setMaxVis(int maxVis)
    {
    	if ((double)maxVis <= slider.getMaxLimit())
    		try
    		{
    			slider.setMaxVisible((double)maxVis);
    		}
    		catch (Exception e) {}
    }

    public int getMinVis()
    {
    	return (int)slider.getMinVisible();
    }

    public void setMinVis(int minVis)
    {
    	if ((double)minVis >= slider.getMinLimit())
    		try
    		{
    			slider.setMinVisible((double)minVis);
    		}
    		catch (Exception e) {}
    }

    public void setMaxValue(int max)
    {
    	maxValue = max;
    	
    	int maxPossibleTextLen = 1;
    	
		if (maxLabel != null)
			maxLabel.setText("of " + max);

    	if (maxValue > 0)
    	{
    		
    		if (bar.getValue() > maxValue)
    		{
    			updateText(maxValue);
    			
    			updateZoomSlider(maxValue);
    			updateButtons(maxValue);
    		}
    		else
    		{
    			updateText((int)bar.getValue());
    			updateButtons((int)bar.getValue());
    		}
    		
        	int maxLimit = maxValue;
        	if (maxLimit < 10)
        		maxLimit = 10;
        	
        	try 
        	{
        		slider.configure(minValue, maxLimit, minValue, maxLimit, 1);
        	} catch (ZoomSliderConfigurationException e){e.printStackTrace();}
        	
        	maxPossibleTextLen = ("" + maxLimit).length() * 2 + 1;
    	}
    	else
    	{
    		updateText(-1);
    		updateZoomSlider(-1);
    		updateButtons(-1);
    		
    		maxPossibleTextLen = 4;
    	}
    	
    	if (maxValue == 0 || maxValue == 1)
    	{
       		if (slider.getZoomControlBarsCollection().getZoomControlBars().contains(bar))
    			slider.removeZoomControlBar(bar);
    	}
    	else
    	{
    		if (!slider.getZoomControlBarsCollection().getZoomControlBars().contains(bar))
    			slider.addZoomControlBar(bar);
    	}
    	
    	GC gc = new GC(textual);
    	int widthHint = gc.getFontMetrics().getAverageCharWidth() * maxPossibleTextLen + 16;
    	gc.dispose();
    	
    	if (widthHint != ((GridData)textual.getLayoutData()).widthHint)
    	{
    		((GridData)textual.getLayoutData()).widthHint = widthHint;
    		layout(true);
    	}
    }
    
	class IntSelectorNumericVerifyListener implements VerifyListener
	{
		public void verifyText(VerifyEvent event)
		{
			try
			{
				if (event.text.length() > 0)
					Integer.parseInt(event.text);
			}
			catch (NumberFormatException e)
			{
				event.doit = false;
			}
		}
	}
	
	class IntSelectorFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent e)
		{			
			Object source = e.getSource();
			
			if (source == textual && textual instanceof Text)
				if (((Text)textual).getText().equals(""))
					updateText(getValue());
		}	
	}
	
	class IntSelectorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			try
			{
				int newValue = (new Integer(((Text)textual).getText())).intValue();
				
				if (maxValue > 0 && newValue > maxValue)
				{
					newValue = maxValue;
					((Text)textual).setText("" + newValue);
				}
				
				updateZoomSlider(newValue);
				updateButtons(newValue);				
				
				updateContainer(newValue);
			}
			catch (NumberFormatException e)
			{
				ScapaUIPlugin.DBG.warning("The value entered is not a valid number format");
			}
		}
	}
	
	class IntSelectorZoomControlBarListener implements ZoomControlBarListener
	{
		public void zoomControlBarChanged(ZoomControlBarEvent event)
		{
			if (event.finished)
			{
				int newValue = (int)event.value;
				
				if (maxValue >= 0 && newValue > maxValue)
					newValue = maxValue;
				else if (newValue > slider.getMaxVisible())
					newValue = (int)slider.getMaxVisible();
				else if (newValue < slider.getMinVisible())
					newValue = (int)slider.getMinVisible();
				
				if (newValue != (int)event.value)
					updateZoomSlider(newValue);
					
				updateText(newValue);
				updateButtons(newValue);
			
				updateContainer(newValue);
			}
		}
	}
	
	class IntSelectorZoomSliderListener implements ZoomSliderListener
	{
		public void zoomSliderChanged(ZoomSliderEvent event)
		{
			if (event.finished)
			{
				try
				{
					int val = getValue();
					
					if (val < slider.getMinVisible())
						slider.setMinVisible(val);
					else if (val > slider.getMaxVisible())
						slider.setMaxVisible(val);
				}
				catch (Exception ignore) {}
				
				saveContainerSettings();
				
				//TEMTestComponentsContainerTest.declareNavigatorMinVisible = slider.getMinVisible();
				//TEMTestComponentsContainerTest.declareNavigatorMaxVisible = slider.getMaxVisible();
			}
		}
	}
	
	class IntSelectorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent event)
		{
			Object source = event.getSource();
			
			if (source == nextButton || source == previousButton)
			{
				int newValue = getValue() + (source == nextButton? 1 : -1);
				
				if (maxValue > 0 && newValue > maxValue)
					newValue = maxValue;
				
				updateZoomSlider(newValue);
				updateText(newValue);				
				updateButtons(newValue);
				
				updateContainer(newValue);
			}
		}
	}
	
	void updateZoomSlider(int value)
	{
		if (value >= minValue)
		{
			bar.setValue(value);
			slider.updateScale();
				
			try
			{
				if ((int)slider.getMinVisible() > value)
					slider.setMinVisible(value - 1);
				
				if ((int)slider.getMaxVisible() < value)
					slider.setMaxVisible(value + 1);
			}
			catch (ZoomSliderConfigurationException e)
			{
				ScapaUIPlugin.DBG.error("ZoomSlider configuration exception caught - Unable to update ZoomSlider");			
			}
		}
	}
	
	void updateText(int value)
	{
		String text = "none";
		
		if (value >= minValue)
		{
			text = "" + value;
			
			if (maxValue >= 0 && textual instanceof Label)
				text += "/" + maxValue;
		}
			
		if (textual instanceof Text)
		{
			if (modifyListener != null)
				((Text)textual).removeModifyListener(modifyListener);
			((Text)textual).setText(text);
			if (modifyListener != null)
				((Text)textual).addModifyListener(modifyListener);
		}
		if (textual instanceof Label)
			((Label)textual).setText(text);
	}
	
	void updateButtons(int value)
	{
		previousButton.setEnabled(value > minValue);
		nextButton.setEnabled(value >= minValue && (value < maxValue || maxValue < 0));
	}
	
	public void dispose()
	{
		if (slider != null)
			slider.dispose();
		
		super.dispose();
	}
}