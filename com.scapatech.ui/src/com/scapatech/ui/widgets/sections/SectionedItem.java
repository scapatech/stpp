package com.scapatech.ui.widgets.sections;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;

public class SectionedItem extends Composite implements SelectionListener
{
	static final Color titleColor = new Color(Display.getDefault(), 0, 69, 214);
	
	boolean open = true;
	int weight = 200;
	int closingHeight = 0;
	int defaultHeight = 200;
	int minimumHeight = 100;
	int baseHeight = 20;
	
	SectionedForm parentForm;
	Composite titleComposite;
	Button button;
	Label titleImageLabel, titleLabel;
	Composite contentsComposite;
	
	public SectionedItem(Sections parent)
	{
		super(parent.getSashForm(), SWT.BORDER);
		
		this.getBorderWidth();
		
		parentForm = parent.getSectionedForm();
		
		parentForm.addItem(this);
		
		//setBackground(new Color(getDisplay(), (int)(Math.random()*255), (int)(Math.random()*255), (int)(Math.random()*255)));
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginWidth = 0;
		((GridLayout)getLayout()).marginHeight = 0;

		titleComposite = new Composite(this, SWT.NONE);
		//titleComposite.setBackground(new Color(getDisplay(), (int)(Math.random()*255), (int)(Math.random()*255), (int)(Math.random()*255)));
		//titleComposite.setBackground(getBackground());
		titleComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleComposite.setLayout(new GridLayout(2,false));
		((GridLayout)titleComposite.getLayout()).marginWidth = 0;
		((GridLayout)titleComposite.getLayout()).marginHeight = 0;

		
		button = new Button(titleComposite, SWT.TOGGLE);
		button.setLayoutData(new GridData());
		((GridData)button.getLayoutData()).heightHint = baseHeight;
		((GridData)button.getLayoutData()).widthHint = 20;
		//button.setText(getOpen() ? "c" : "o");
		//button.setText("Section " + (int)(Math.random()*100));
		//button.setImage(ScapaUIPlugin.imageManager.getImage(getOpen() ? ScapaUIImageManager.IMG_MINI_UP : ScapaUIImageManager.IMG_MINI_DOWN));
		//button.setSelection(getOpen());
		button.setBackground(getBackground());
		button.setForeground(getBackground());
		
		setOpen(getOpen());
		
		Composite titleImageComposite = new Composite(titleComposite, SWT.NONE);
		titleImageComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleImageComposite.setLayout(new GridLayout(2,false));
		((GridLayout)titleImageComposite.getLayout()).marginWidth = 0;
		((GridLayout)titleImageComposite.getLayout()).marginHeight = 0;
		
		titleImageLabel = new Label(titleImageComposite, SWT.NONE);
		
		titleLabel = new Label(titleImageComposite, SWT.NONE);
		//titleLabel.setText(SectionedItem.class.getName() + " " + hashCode());
		titleLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		titleLabel.setBackground(getBackground());
		//titleLabel.setForeground(titleColor);
		
		contentsComposite = new Composite(this, SWT.NONE);
		//titleComposite.setBackground(new Color(getDisplay(), (int)(Math.random()*255), (int)(Math.random()*255), (int)(Math.random()*255)));
		//titleComposite.setBackground(getBackground());
		contentsComposite.setLayout(new FillLayout());
		contentsComposite.setLayoutData(new GridData(GridData.FILL_BOTH));

		button.addSelectionListener(this);
	}
	
	public void setText(String text)
	{
		titleLabel.setText(text);
		layout(true);
	}
	
	public void setImage(Image image)
	{
		titleImageLabel.setImage(image);
		layout(true);
	}
	
	public Composite getContent()
	{
		return contentsComposite;
	}

	public void widgetDefaultSelected(SelectionEvent arg0)
	{
		widgetSelected(arg0);
	}

	public void widgetSelected(SelectionEvent arg0) 
	{
		parentForm.toggle(this);
	}
	
	public int getDefaultHeight()
	{
		return defaultHeight;
	}
	
	public int getMinimumHeight()
	{
		return minimumHeight;
	}
	
	public int getClosedHeight()
	{
		return baseHeight + (2 * getBorderWidth());
	}

	public boolean getOpen()
	{
		return open;
	}
	
	public void setOpen(boolean open)
	{
		this.open = open;
		
		button.setSelection(getOpen());
		button.setImage(ScapaUIPlugin.imageManager.getImage(getOpen() ? ScapaUIImageManager.IMG_MINI_DOWN : ScapaUIImageManager.IMG_MINI_RIGHT));

		((GridLayout)getLayout()).verticalSpacing = getOpen() ? 1 : 5;
	}
	
	public int getWeight()
	{
		return weight;
	}
	
	public void setWeight(int weight)
	{
		this.weight = weight;
	}
	
	public int getClosingHeight()
	{
		return closingHeight;
	}
	
	public void setClosingHeight(int height)
	{
		this.closingHeight = height;
	}
}
