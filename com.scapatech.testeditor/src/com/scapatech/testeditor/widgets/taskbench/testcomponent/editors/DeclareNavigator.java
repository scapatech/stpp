package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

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
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBar;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomControlBarListener;
import com.scapatech.ui.widgets.zoomslider.ZoomSlider;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderConfigurationException;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderEvent;
import com.scapatech.ui.widgets.zoomslider.ZoomSliderListener;

public class DeclareNavigator extends Composite
{
	TEMTestComponentsContainerTest test;
	TEMTestComponent usecase;
	DeclareDisplayer displayer;
	
	Control textual;
	//Text text;
	ZoomSlider slider;
	ZoomControlBar bar;
	
	Button nextButton, previousButton;
	
	DeclareNavigatorModifyListener modifyListener; 
	DeclareNavigatorZoomControlBarListener barListener;
	DeclareNavigatorZoomSliderListener sliderListener;
	DeclareNavigatorNumericVerifyListener verifyListener;
	DeclareNavigatorSelectionListener selectionListener;
	DeclareNavigatorFocusListener focusListener;
	
	int variantCount = -1;
	
	boolean textEditable = false;
	boolean lefty = true;
    
    public DeclareNavigator(TEMTestComponent usecase, Composite parent, DeclareDisplayer displayer) throws TEMInvalidTestException
    {
        super(parent, SWT.NONE);
        
		TestEditorPlugin.DBG.info("Declare Navigator constructor - assigning widgets");        
        
        this.usecase = usecase;
        this.test = usecase.getTest();
        this.displayer = displayer;

        setBackground(parent.getBackground());
		//setBackground(Display.getDefault().getSystemColor(SWT.COLOR_YELLOW));
        
        setLayout(new GridLayout(4, false));
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).horizontalSpacing = 0;
		((GridLayout)getLayout()).verticalSpacing = 0;
		
		if (lefty)
			createTextualWidget(this);
		
		previousButton = new Button(this, SWT.PUSH);
		previousButton.setText("<");
		previousButton.setEnabled(false);
		
		try
		{
			slider = new ZoomSlider(this, 0, 10000, TEMTestComponentsContainerTest.declareNavigatorMinVisible, TEMTestComponentsContainerTest.declareNavigatorMaxVisible, 1);
			slider.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			((GridData)slider.getLayoutData()).heightHint = 23;
			slider.setBackground(Display.getDefault().getSystemColor(SWT.COLOR_LIST_BACKGROUND));

			slider.setSliderOrientation(ZoomSlider.HORIZONTAL);
			slider.setDirection(ZoomSlider.DECREASING);
			
			bar = new ZoomControlBar(slider);

			//bar.setColor(Display.getDefault().getSystemColor(SWT.COLOR_BLUE));
		}
		catch (ZoomSliderConfigurationException e)
		{
			TestEditorPlugin.DBG.error("Zoom Slider exception caught - unable to construct Zoom Slider");
		}
		
		nextButton = new Button(this, SWT.PUSH);
		nextButton.setText(">");
		
		if (!lefty)
			createTextualWidget(this);

		int index = usecase.getTest().getDeclareNavigationIndex(usecase);
		
		updateText(index);
		updateZoomSlider(index);
		updateButtons(index);
				
		modifyListener = new DeclareNavigatorModifyListener();
		verifyListener = new DeclareNavigatorNumericVerifyListener();
		barListener = new DeclareNavigatorZoomControlBarListener();
		selectionListener = new DeclareNavigatorSelectionListener();
		sliderListener = new DeclareNavigatorZoomSliderListener();
		focusListener = new DeclareNavigatorFocusListener();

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
    
    void createTextualWidget(Composite parent)
    {
		if (textEditable)
			textual = new Text(this, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER);
		else
		{
			textual = new Label(this, SWT.CENTER);
			textual.setBackground(getBackground());
			textual.setForeground(Display.getDefault().getSystemColor(SWT.COLOR_DARK_BLUE));
		}
		
		textual.setLayoutData(new GridData());
		((GridData)textual.getLayoutData()).widthHint = 50;
    }
    
    public void setZoomable(boolean zoomable)
    {
    	slider.setZoomable(zoomable);
    }
    
    public int getVariantCount()
    {
    	return variantCount;
    }
    
    public void setVariantCount(int count)
    {
    	variantCount = count;
    	
    	//System.out.println("setVariantCount(" + variantCount + ")");
    	
    	int maxPossibleTextLen = 1;
    	
    	if (variantCount > 0)
    	{
    		int maxVariantIndex = variantCount - 1;
    		
    		if (bar.getValue() > maxVariantIndex)
    		{
    			updateText(maxVariantIndex);
    			
    			updateZoomSlider(maxVariantIndex);
    			updateButtons(maxVariantIndex);
    		}
    		else
    		{
    			updateText((int)bar.getValue());
    			updateButtons((int)bar.getValue());
    		}
    		
        	int maxLimit = maxVariantIndex;
        	if (maxLimit < 10)
        		maxLimit = 10;
        	
        	try 
        	{
        		slider.configure(0, maxLimit, 0, maxLimit, 1);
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
    	
    	if (variantCount == 0 || variantCount == 1)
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
    
	class DeclareNavigatorNumericVerifyListener implements VerifyListener
	{
		public void verifyText(VerifyEvent event)
		{
			if (event.keyCode == 0)
			{
				try
				{
					Integer.parseInt(event.text);
				}
				catch (NumberFormatException e)
				{
					event.doit = false;
				}
			}
		}
	}
	
	class DeclareNavigatorFocusListener extends FocusAdapter
	{
		public void focusLost(FocusEvent e)
		{			
			Object source = e.getSource();
			
			if (source == textual && textual instanceof Text)
			{
				if (((Text)textual).getText().equals(""))
				{
					try
					{
						((Text)textual).setText(""+usecase.getTest().getDeclareNavigationIndex(usecase));
					}
					catch (TEMInvalidTestException ex)
					{
						TestEditorPlugin.DBG.error("Unable to get Declare Navigation Index");
					}
				}
			}	
		}	
	}
	
	class DeclareNavigatorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Declare Navigator - key release detected");
			
			try
			{
				int newValue = (new Integer(((Text)textual).getText())).intValue();
				
				if (variantCount > 0 && newValue > (variantCount - 1))
				{
					newValue = (variantCount - 1);
					((Text)textual).setText("" + newValue);
				}
				
				setUsecaseDeclareNavigationIndex(newValue);

				updateZoomSlider(newValue);
				updateButtons(newValue);				
				updateDisplayer();
			}
			catch (NumberFormatException e)
			{
				TestEditorPlugin.DBG.warning("The value entered is not a valid number format");
			}
		}
	}
	
	class DeclareNavigatorZoomControlBarListener implements ZoomControlBarListener
	{
		public void zoomControlBarChanged(ZoomControlBarEvent event)
		{
			TestEditorPlugin.DBG.info("Declare Navigator - zoom slider bar change detected");			
			int newValue = (int)event.value;
			
			if (variantCount >= 0 && newValue > (variantCount - 1))
			{
				newValue = (variantCount - 1);
				updateZoomSlider(newValue);
			}
			
			setUsecaseDeclareNavigationIndex(newValue);
			
			updateText(newValue);
			updateButtons(newValue);
			updateDisplayer();
		}
	}
	
	class DeclareNavigatorZoomSliderListener implements ZoomSliderListener
	{
		public void zoomSliderChanged(ZoomSliderEvent event)
		{
			TestEditorPlugin.DBG.info("Declare Navigator - zoom slider change detected");			
			if (event.finished)
			{
				TestEditorPlugin.DBG.info("Updating max/min values");
				TEMTestComponentsContainerTest.declareNavigatorMinVisible = slider.getMinVisible();
				TEMTestComponentsContainerTest.declareNavigatorMaxVisible = slider.getMaxVisible();
			}
		}
	}
	
	class DeclareNavigatorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent event)
		{
			TestEditorPlugin.DBG.info("Declare Navigator - widget selection detected");
			Object source = event.getSource();
			
			if (source == nextButton || source == previousButton)
			{
				int newValue = (int)bar.getValue() + (source == nextButton? 1 : -1);
				
				if (variantCount > 0 && newValue > (variantCount - 1))
					newValue = (variantCount - 1);
				
				setUsecaseDeclareNavigationIndex(newValue);
				
				updateZoomSlider(newValue);
				updateText(newValue);				
				updateButtons(newValue);
				updateDisplayer();
			}
		}
	}
	
	void setUsecaseDeclareNavigationIndex(int index)
	{
		test.setDeclareNavigationIndex(usecase, index);
	}
	
	void updateDisplayer()
	{
		displayer.displayParameter();
	}
	
	void updateZoomSlider(int index)
	{
		if (index >= 0)
		{
			bar.setValue(index);
			slider.updateScale();
				
			try
			{
				if ((int)slider.getMinVisible() > index)
					slider.setMinVisible(index - 1);
				
				if ((int)slider.getMaxVisible() < index)
					slider.setMaxVisible(index + 1);
			}
			catch (ZoomSliderConfigurationException e)
			{
				TestEditorPlugin.DBG.error("Zoom Slider configuration exception caught - Unable to update Zoom Slider");			
			}
		}
	}
	
	void updateText(int index)
	{
		String text = "none";
		
		if (index >= 0)
		{
			text = "" + index;
			
			if (variantCount >= 0)
				text += "/" + (variantCount - 1);
		}
			
		if (textual instanceof Text)
			((Text)textual).setText(text);
		if (textual instanceof Label)
			((Label)textual).setText(text);
	}
	
	void updateButtons(int index)
	{
		previousButton.setEnabled(index > 0);
		nextButton.setEnabled(index >= 0 && (index < (variantCount - 1) || variantCount < 0));
	}
	
	public void dispose()
	{
		if (slider != null && !slider.isDisposed())
			slider.dispose();
		
		super.dispose();
	}
}