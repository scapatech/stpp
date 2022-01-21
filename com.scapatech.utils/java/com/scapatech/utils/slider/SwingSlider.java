/**
 * @(#)Slider.java	05/01/2000
 *
 * Copyright (c) 2000 Scapa Technologies Ltd.
 *
 * Author : Neil Sanderson.
 *
 */

package com.scapatech.utils.slider;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.SystemColor;
import java.util.Vector;

import javax.swing.JPanel;

public class SwingSlider extends JPanel
{   
	//{{DECLARE_CONTROLS
	//}}
    public static final int MIN = 0;
    public static final int MAX = 1;

    public static final int TOP = 0;
    public static final int BOTTOM = 1;        

    public static final int MIN_TICKWIDTH = 10;
    public static final int MAX_TICKWIDTH = 25;
    
    public static final int NORTH = 0;
    public static final int SOUTH = 1;
    public static final int EAST = 2;
    public static final int WEST = 3;
    
    public static final int VERTICAL = 0;
    public static final int HORIZONTAL = 1;
    
    public static final int INCREASING = 1;
    public static final int DECREASING = -1;
    
    private static final double [] LINEAR_PROGRESSION = {1, 2, 5};
    
    
    /** Vector of Ticks */
    protected Vector tickVector = new Vector();
    
    /** Vector of slider listeners */ 
    Vector listeners = new Vector(); 
    
    /** Collection of Bars */
    SwingBarsCollection barsCollection = new SwingBarsCollection(this);

    /** Collection of Indicators */
    SwingIndicatorsCollection indicatorsCollection = new SwingIndicatorsCollection(this);

    /** Stores last tick to be painted with text visible
        (used to avoid overlapping of long text when slider 
        orientation is HORIZONTAL)
    */
    transient SwingTick lastVisible;    
    
    
    /** Min and Max possible values */
    protected double [] limit = {0, 100};
    
    /** Min and Max visible values */
    protected double [] visible = {0, 50};
    
    /** Min and Max lock status */
    protected boolean [] locked = {false, false};
    
    /** Visual orientation */
    protected int orientation = VERTICAL;
    
    /** Visual direction */
    protected int direction = INCREASING;
    
    /** Resolution - minimum possible value difference between consecutive ticks */
    protected double resolution = 1;
    
    
    /** Pixels between component edge and first tick */
    protected int indent = 10;
    

    /** Image used for double buffering */
    protected Image image;
    protected Graphics gImage;
    
    /** Image used to buffer the scale (without the bars being drawn on it).
        This is used to cover up the indicators when their value is reduced */
    protected Image plainScale;
    protected Graphics gPlain;
    
    protected Image titleImage;
    protected Graphics gTitle;
    
    int titWidth, titHeight;
    
    Color backgroundColor = SystemColor.control;
    Color foregroundColor = SystemColor.controlText;
    Color titleColor = foregroundColor;
    
    protected boolean zoomable = true;
    protected boolean transposable = true;
    
    
    /* Current value-difference between consecutive ticks */
    transient double increment = 1;
    
    /* Order of magnitude of increment property */
    transient int incrementOOM;
    
    /* Current difference between consecutive selectable positions on the scale */
    transient double unitIncrement;
    
    
    /* x-pixel value of decimal point position (used only orientation is VERTICAL */
    transient int decimalPointPosition;
    
    
    /* determines whether the image buffer should be redrawn when repainting */        
    transient boolean scaleChanged = true;
    
    transient boolean indicatorsChanged;

    
    /* Zoom state */
    transient boolean zoomPrimed;
	transient boolean zoomConfigured;
	transient int zoomStart;
	transient double zoomValue;
	transient int zoomFixed;
	
    
    /* Transpose state */
	transient boolean transposePrimed;
	transient boolean transposeConfigured;
    transient boolean transposed;
	transient int transposeStart;
	transient double transposeValue;
	transient double transposeRange;

    
    String title;
    
    public int rawOffset;
    
    private boolean profileOn = false;
    private Vector markVector;
    private Image markOn, markOff;
    
    
    // CONSTRUCTOR
    /** Constructor */
	public SwingSlider()
	{
		//{{INIT_CONTROLS
		setLayout(null);
		setSize(104,100);
		setFont(new Font("Dialog", Font.PLAIN, 12));
		//}}
		
		//{{REGISTER_LISTENERS
		SymMouse aSymMouse = new SymMouse();
		this.addMouseListener(aSymMouse);
		SymMouseMotion aSymMouseMotion = new SymMouseMotion();
		this.addMouseMotionListener(aSymMouseMotion);
		//}}
		
		rawOffset = java.util.TimeZone.getDefault().getRawOffset();
		
		if (rawOffset < 0)
		{
		    rawOffset += 24 * 60 * 60 * 1000;
		}    
		
		markVector = new Vector();
	}
	
	/**
	 * Used to pass images to the SwingSlider to represent marks
	 */
	protected SwingSlider(Image markOn, Image markOff, Vector v) {
	    this();
        this.markOn = markOn;	    
        this.markOff = markOff;
        this.markVector = v;
        profileOn = true;
 	}//end constructor
	
	public SwingSlider(double minLimit, double maxLimit, double minVisible, double maxVisible, double resolution)
	{
	    this();
	    
	    configure(minLimit, maxLimit, minVisible, maxVisible, resolution);
	}    

    /**
	 * Used to pass images to the SwingSlider to represent marks
	 */
	protected SwingSlider(double minLimit, double maxLimit, double minVisible, double maxVisible, double resolution, Image markOn, Image markOff, Vector v) {
	    this();
        this.markOn = markOn;	    
        this.markOff = markOff;
        this.markVector = v;
        profileOn = true;
        
	    configure(minLimit, maxLimit, minVisible, maxVisible, resolution);
	}//end constructor

    public Vector getMarkVector() {
        return markVector;
    }//end method

    public void setMarkVector(Vector v) {
        markVector = v;
    }//end method

    public void addBar(double value)
    {
        new SwingBar(this, value);
        
        updateScale();
    }
    
    public void addBar(SwingBar bar)
    {
        barsCollection.add(bar);
        
        updateScale();
    }
    
    public void removeBar(SwingBar bar)
    {
        barsCollection.remove(bar);
        
        updateScale();
    }

    public void removeAllBars()
    {
        barsCollection.removeAll();
        
        updateScale();
    }

    public boolean hasBars()
    {
        return barsCollection.hasBars();
    }
    
    public SwingBarsCollection getBarsCollection()
    {
        return barsCollection;
    }    
    
    public void addIndicator(Indicator indicator)
    {
        indicatorsCollection.add(indicator);
        
        updateScale();
    }
    
    public void removeIndicator(Indicator indicator)
    {
        indicatorsCollection.remove(indicator);
        
        updateScale();
    }    
    
    public SwingIndicatorsCollection getIndicatorsCollection()
    {
        return indicatorsCollection;
    }    
    
    public Vector getTickVector()
    {
        return tickVector;
    }    
	
    
    // PAINT
    /** Paints this component */
    public void paintComponent(Graphics g)
    {
        // Recreate the double-buffering image
        image = createImage(getBounds().width, getBounds().height);
        gImage = image.getGraphics();

        // Recreate the 
        plainScale = createImage(getBounds().width, getBounds().height);
        gPlain = plainScale.getGraphics();
        
		// Find new decimal point position
		findDecimalPointPosition();
		
        createTicks();
        
        paintTicks(gPlain);
        
        paintTicks(gImage);
            
        indicatorsCollection.paint(gImage, null);
        indicatorsCollection.paint(gImage, plainScale);

        if (profileOn) paintMarks(gImage);

        barsCollection.paintComponent(image, gImage, g, indicatorsChanged);
    }

    public void paintMarks(Graphics g) {
        boolean begin = true;
        
        if (markVector == null) {
            return;
        }//end if

        if (markVector.size() == 0) {
            return;
        }//end if

        if (markOn == null || markOff == null) {
            System.out.println("***Warning: error while painting profile marks - null images");
            return;
        }//end if

/*            
        Collections.sort(markVector);

        int hmw = markOn.getWidth(null) / 2;
        int hmh = (getHeight() / 2)-5;

        for (int i = 0; i < markVector.size(); i++) {
            Long mobj = (Long)markVector.elementAt(i);
            long mark = mobj.longValue();
                
            int markx = (int)value2Pixel(mark);
            
            g.setColor(Color.red);

            if (begin) {
                g.drawImage( markOn, markx-5, 7, null);
            } else {
                g.drawImage( markOff, markx-5, 7, null);
            }//end if
            
                
            begin = !begin;
        }//end for
*/
    }//end method

    public void updateScale()
    {
        scaleChanged = true;
    }
    
    public void recreateScale()
    {
        createTicks();
    
        updateScale();
    }
    
    public void updateIndicators()
    {
        indicatorsChanged = true;
        
//        repaint();
//        update(getGraphics());        
    }    

    public void externalRepaint()
    {
        scaleChanged = true;
        
//        repaint();
//        update(getGraphics());        
    }    
    
    public void doLayout()
    {
        super.doLayout();
        
        indicatorsCollection.calculatePositions();
        
        // Extend the range of visible values if the layout action would cause the 
        // maxTickWidth property to be exceeded
        if (isMaxTickWidthExceeded())
        {
            visible[MAX] = visible[MIN] + (getPixelRange()/MAX_TICKWIDTH * resolution);
            
            if (visible[MAX] > limit[MAX])
            {
                visible[MAX] = limit[MAX];
                
                visible[MIN] = visible[MAX] - (getPixelRange()/MAX_TICKWIDTH * resolution);
            }    
            
            updateScale();
        }    
    }    
        
    // SET FONT
    /** Set the font for this component */
    public void setFont(Font font)
    {
        super.setFont(font);
        
        indent = (getToolkit().getFontMetrics(font).getHeight() + 4)/2;
    }    
    


    // GET PIXEL RANGE
    /** Get the width or height of the visible area */
    protected int getPixelRange()
    {
        if (orientation == HORIZONTAL)
        {
            return getSize().width - (indent * 2);
        }
        else
        { 
            return getSize().height - (indent * 2);
        }    
    }
    
    
    
    // GET ZERO PIXEL VALUE 
    /** Get the value at the pixel indent */
    protected double getZeroPixelValue()
    {
        if (direction == DECREASING)
        {
            return visible[MIN];
        }
        else
        {
            return visible[MAX];
        }
    }    
    
    
    
    // GET VISIBLE VALUE RANGE
    /** Get range of visible values */
    protected double getVisibleValueRange()
    {
        return Math.abs(visible[MAX] - visible[MIN]);
    }    



    // GET SINGLE PIXEL RANGE
    /** Get value range across a single pixel */
    protected double getSinglePixelRange()
    {
        return getVisibleValueRange() / getPixelRange();
    }    

    
    
    // PIXEL TO VALUE
    /** Convert a pixel to its value */ 
    public double pixel2Value(double pixelPos)
    {
        return getZeroPixelValue() - (direction * ((pixelPos - indent) * getSinglePixelRange()));
    }
    
    
    
    // VALUE TO PIXEL 
    /** Convert a value to its pixel */ 
    public double value2Pixel(double value)
    {
        return (((getZeroPixelValue() - value) / direction) / getSinglePixelRange()) + indent;        
    }    



    // GET INCREMENT
    /** Get the value spacing between ticks */
    public double getIncrement()
    {
        return increment;
    }

    

    // GET INCREMENT OOM
    /** Get the order of magnitude of the value spacing between ticks */
    public int getIncrementOOM()
    {
        return incrementOOM;
    }
    
    
    // GET UNIT INCREMENT
    /** Get the value spacing between consecutive selectable positions on the scale */
    public double getUnitIncrement()
    {
        return unitIncrement;
    }    
    
    
    
    // GET DECIMAL POINT POSITION
    /** Get the pixel position of the decimal point */
    public int getDecimalPointPosition()
    {
        return decimalPointPosition;
    }    
    
    
    
    // GET SCALE IMAGE
    /** Get the image which is used to double-buffer the drawing of the scale */
    public Image getScaleImage()
    {
        return image;
    }
    
    public int getIndent()
    {
        return indent;
    }    
    
    
    /** Tells some visiting thread whether or not the scale is currently changing */
    public boolean isChanging()
    {
        if (zoomConfigured)
        {
            return true;
        }
        
        if (transposeConfigured)
        {
            return true;
        }
        
        return false;
    }    
    
    
    
    // FIND DECIMAL POINT POSITION
    /** Find the pixel position of the decimal point */
    protected void findDecimalPointPosition()
    {
        if (orientation == VERTICAL)
        {
            int tail = 0;
            
            /*
            if (resolution < 1)
            {
                tail =  Math.abs(SliderUtilities.calculateOOM(resolution)) * getToolkit().getFontMetrics(getFont()).stringWidth("0") + getToolkit().getFontMetrics(getFont()).stringWidth(".");
            } 
            */
            
            if (increment < 1)
            {
                tail =  Math.abs(incrementOOM) * getToolkit().getFontMetrics(getFont()).stringWidth("0") + getToolkit().getFontMetrics(getFont()).stringWidth(".");
            }    
            
            decimalPointPosition = getSize().width - tail - 5;
        }
    }
    
    class TickValueRange
    {
        public double min, max;
        
        public TickValueRange()
        {
            min = getSinglePixelRange() * MIN_TICKWIDTH;
            if (min < resolution) min = resolution;
            
            max = getSinglePixelRange() * MAX_TICKWIDTH;
            if (max < resolution) max = resolution;
        }
        
        public boolean outside()
        {
            return (increment < min || increment > max);
        }
    }    


    // CALCULATE INCREMENT
    /** Calculate the value spacing between consecutive ticks */
    protected void calculateIncrement()
    {
        TickValueRange tvr = new TickValueRange();
        
        if (tvr.outside())
        {
            int maxTickCount = getPixelRange() / MIN_TICKWIDTH;

            increment = getVisibleValueRange() / maxTickCount;

            int orderOfMagnitude = SliderUtilities.calculateOOM(increment);
            
            increment = LINEAR_PROGRESSION[0] * Math.pow(10, orderOfMagnitude);
            
            while (increment < tvr.min)
            {
                for (int i=0; i<3; i++)
                {
                    increment = LINEAR_PROGRESSION[i] * Math.pow(10, orderOfMagnitude);
                    
                    if (increment >= tvr.min)
                    {
                        if (i == 2) visFactor = increment * 2.0;
                        else visFactor = increment * 5.0;
                        break;
                    }
                }
                orderOfMagnitude++;
            }
            
            incrementOOM = SliderUtilities.calculateOOM(increment);
            
            findDecimalPointPosition();
        }    
    }
    
    public double visFactor;



    // CREATE TICKS
    /** Create the vector of ticks */
    protected void createTicks()
    {
        calculateIncrement();
        
        // Empty the tick vector
        tickVector.removeAllElements();
        
        // Refill the tick vector
        double tickValue = SliderUtilities.round(visible[MIN] - increment, increment);
        
        int loop = 0;
        
        while (tickValue <= visible[MAX] + increment)
        {
            double tickIn = tickValue;
            
            tickVector.addElement(new SwingTick(this, tickValue));

            tickValue += increment;
            
            tickValue = SliderUtilities.round(tickValue, increment);
            
            loop++;
            
            if (loop > 500)
            {
                break;
            }    
        }
        
        // Depending on the pixel spacing between ticks find a reasonable number of 
        // intermediate selecteable points (5 or 10)
		int selectablePoints = 10;
    	int tickSpacing = (int)(getPixelRange()/(getVisibleValueRange()/increment));
		if (tickSpacing < 20)
		{
		    selectablePoints = 5;
		}
		
        // Set the unit increment based on the intermediate selectable points
		unitIncrement = increment/selectablePoints;
		if (unitIncrement < resolution)
		{
		    unitIncrement = resolution;
		}
    }

    
    
    // PAINT TICKS
    /** Paint the ticks */
    private void paintTicks(Graphics g)
    {
        g.setColor(backgroundColor);
        
        g.fillRect(0,0,getSize().width, getSize().height);
        
        g.setColor(foregroundColor);
        
        // initialise lastVisible
        lastVisible = null;
        
        paintTitle(g);
        
        // Paint each tick
        for (int i=0; i<tickVector.size(); i++)
        {
            ((SwingTick)(tickVector.elementAt(i))).paintLine(g);
        }
        for (int i=0; i<tickVector.size(); i++)
        {
            ((SwingTick)(tickVector.elementAt(i))).paintText(g);
        }
        
        switch (orientation)
        {
            case VERTICAL:
                g.drawLine(getSize().width - 8, indent, getSize().width, indent);
                g.drawLine(getSize().width - 8, getSize().height - indent, getSize().width, getSize().height - indent);
                g.drawLine(0, indent, 8, indent);
                g.drawLine(0, getSize().height - indent, 8, getSize().height - indent);
                break;
                
            case HORIZONTAL:
                g.drawLine(indent, 0, indent, 8);
                g.drawLine(getSize().width - indent, 0, getSize().width - indent, 8);
                g.drawLine(getSize().width - indent, getSize().height - 8, getSize().width - indent, getSize().height);
                g.drawLine(indent, getSize().height - 8, indent, getSize().height);
                break;
        }        

        // Draw the border 
        g.setColor(foregroundColor);
        g.drawRect(0, 0, getSize().width - 1, getSize().height - 1);
        
        //paintTitle(g);
    }
    
    private void paintTitle(Graphics g)
    {
        if (titleImage == null)
        {
            createTitle(g);
        }    
            
        if (titleImage != null)
        {
            if (orientation == HORIZONTAL)
            {
                //g.drawImage(titleImage, getSize().width/2 - titWidth/2, getSize().height - (titHeight + 5), null);
                g.drawImage(titleImage, getSize().width - titWidth - (indent + 5), getSize().height - (titHeight + 2), null);
            }
            else
            {
        	    //g.drawImage(titleImage, 5, getSize().height/2 - titWidth/2, null);
        	    g.drawImage(titleImage, 2, indent + 5, null);
            }
        }    
    }
    
    private void createTitle(Graphics g)
    {
        if (title != null)
        {
            if (!title.equals(""))
            {
                // Determine size of title text
                //gTitle.setFont(new Font(g.getFontMetrics().getFont().getName(), Font.BOLD, g.getFontMetrics().getFont().getSize()));
                
                titWidth = g.getFontMetrics().stringWidth(title);
                titHeight = g.getFontMetrics().getHeight();
                
                // Create Image Buffer for title
                titleImage = createImage(titWidth + 10, titHeight);
                gTitle = titleImage.getGraphics();

                gTitle.setColor(backgroundColor);
                
                gTitle.setFont(new Font("Dialog", Font.BOLD, 12));
                
                gTitle.fillRect(0, 0, titWidth, titHeight);
                
                gTitle.setColor(foregroundColor);
                gTitle.drawString(title, 0, g.getFontMetrics().getMaxAscent());
                
                gTitle.setColor(titleColor);
                gTitle.fillOval(titWidth + 3, titHeight/2 - 3, 7, 7);

                //gTitle.setColor(foregroundColor);
                //gTitle.drawOval(titWidth + 3, titHeight/2 - 3, 6, 6);

                if (orientation == VERTICAL)
                {
                    // Rotate title's image buffer by 90 degrees
                    // RotateFilter filter = new RotateFilter(Math.PI/2);
                    FlippingFilter filter = new FlippingFilter();
        	        java.awt.image.ImageProducer producer = new java.awt.image.FilteredImageSource(titleImage.getSource(), filter);
        	        titleImage = createImage(producer);
                }
            }    
        }    
    }    
    
    
    // GET PREFERRED SIZE
    /** The preferred size of the component is dependent on the maximum possible string
        length out of all the ticks */
	public Dimension getPreferredSize()
	{
   	    if (orientation == VERTICAL)
	    {
            // Find out whether the max or min value is the "longest"
            //int biggestMax = getToolkit().getFontMetrics(getFont()).stringWidth(String.valueOf((int)limit[MAX]));
            //int biggestMin = getToolkit().getFontMetrics(getFont()).stringWidth(String.valueOf((int)limit[MIN]));	        
            
            String maxTick = (new SwingTick(this, limit[MAX] + resolution)).representation;
            String minTick = (new SwingTick(this, limit[MIN] - resolution)).representation;
            
            int biggestMax = getToolkit().getFontMetrics(getFont()).stringWidth(maxTick);
            int biggestMin = getToolkit().getFontMetrics(getFont()).stringWidth(minTick);
            
            int biggest = biggestMax;
            if (biggestMin > biggest)
            {
                biggest = biggestMin;
            }
            
            //biggest = getToolkit().getFontMetrics(getFont()).stringWidth("100.001");
            
            // add on the length of the maximum possible number of decimal points           
            /*
            if (resolution < 1)
            {
                String resString = String.valueOf(resolution);
                
                String tail = resString.substring(resString.indexOf('.'));
                
                biggest += getToolkit().getFontMetrics(getFont()).stringWidth(tail);
            }
            */

            //return new Dimension(85, 0);
	        return new Dimension(biggest + 20, 0);
	    }
        else
	    {
	        return new Dimension(0, getToolkit().getFontMetrics(getFont()).getAscent() + 20);
	    }
	}
	
	
		
	public void configure(double minLimit, double maxLimit, double minVisible, double maxVisible, double resolution)
	{
	    if (minLimit > maxLimit) return;
	        
	    if (minVisible > maxVisible) return;
	    
	    if (minVisible < minLimit) return;
	    
	    if (maxVisible > maxLimit) return;
	    
	    limit[MIN] = minLimit;
	    limit[MAX] = maxLimit;
	    visible[MIN] = minVisible;
	    visible[MAX] = maxVisible;
	    
	    this.resolution = resolution;
	    
	    try
	    {
	        recreateScale();
	    }
	    catch (NullPointerException e){}
	} 
	
	public void setTitle(String title)
	{
	    this.title = title;
	    
	    titleImage = null;
	}
	
	public String getTitle()
	{
	    return title;
	}    
	
	public void setTitleColor(Color color)
	{
	    titleColor = color;
	}
	
	public Color getTitleColor()
	{
	    return titleColor;
	}    
	
	public void setForeground(Color color)
	{
	    foregroundColor = color;
	}

	public Color getForeground()
	{
	    return foregroundColor;
	}

	public void setBackground(Color color)
	{
	    backgroundColor = color;
	}

	public Color getBackground()
	{
	    return backgroundColor;
	}
	    
	public void setMaxVisible(double d)
	{
        if (d > limit[MAX])
        {
            return;
        }
        if (d < limit[MIN])
        {
            return;
        }
        if (d <= visible[MIN])
        {
            return;
        }
	    visible[MAX] = d;
        
        recreateScale();
    }
    
    public double getMaxVisible()
    {
        return visible[MAX];
    }    
	
	public void setMinVisible(double d)
	{
        if (d < limit[MIN])
        {
            return;
        }
        if (d > limit[MAX])
        {
            return;
        }
        if (d >= visible[MAX])
        {
            return;
        }
        visible[MIN] = d;
        
        recreateScale();
    }    

    public double getMinVisible()
    {
        return visible[MIN];
    }    


	public void setMaxLimit(double d)
	{
        if (d < visible[MAX])
        {
            return;
        }
        if (d <= limit[MIN])
        {
            return;
        }
        /*
        if (d < barsCollection.max)
        {
            return;
        }
        */
	    limit[MAX] = d;
        
        recreateScale();
    }    

    public double getMaxLimit()
    {
        return limit[MAX];
    }    
	
	public void setMinLimit(double d)
	{
        if (d > visible[MIN])
        {
            return;
        }
        if (d >= limit[MAX])
        {
            return;
        }
        /*
        if (d > barsCollection.min)
        {
            return;
        }
        */
	    limit[MIN] = d;

        recreateScale();    
    }    

    public double getMinLimit()
    {
        return limit[MIN];
    }    

	public void setResolution(double d)
	{
	    resolution = d;
        scaleChanged = true;
        findDecimalPointPosition();
//	    repaint();       
        update(getGraphics());        	    
    }
    
    public double getResolution()
    {
        return resolution;
    }    
	
	public void setDirection(int i)
	{
	    direction = i;

        recreateScale();
	}
	
	public int getDirection()
	{
	    return direction;
	}    

	public void setOrientation(int orientation)
	{
        this.orientation = orientation;
        
        recreateScale();        
	}    
	
    
    public int getOrientation()
	{
	    return orientation;
	}
	
	
	public void lock(int end, boolean lock)
	{
	    locked[end] = lock;
	}
	
	public boolean isLocked(int end)
	{
	    return locked[end];
	}
	
	public void setZoomable(boolean b)
	{
	    zoomable = b;
	}
	
	public boolean isZoomable()
	{
	    return zoomable;
	}
	
	public void setTransposable(boolean b)
	{
	    transposable = b;
	}
	
	public boolean isTransposable()
	{
	    return transposable;
	}    

	public void setLastVisible(SwingTick tick)
	{
	    lastVisible = tick;
	}

	public SwingTick getLastVisible()
	{
	    return lastVisible;
	}
	
	
	private boolean isMaxTickWidthExceeded()
	{
	    if (getVisibleValueRange()/resolution < getPixelRange()/MAX_TICKWIDTH)
	    {
	        return true;
	    }
	    return false;
	}
	
	public double getMinRange()
	{
	    return getPixelRange()/MAX_TICKWIDTH * resolution;
	}    
	    


    // COMPLEMENT
    /** Convenience method, converts from zero to one and visa-versa */
    private int complement(int i)
    {
        if (i == 0) return 1;
        return 0;
    }
    
	// MOUSE LISTENER
	/** Listens for the mouse button being pressed and released */
	class SymMouse extends java.awt.event.MouseAdapter
	{
		public void mouseReleased(java.awt.event.MouseEvent event)
		{
			Object object = event.getSource();
			if (object == SwingSlider.this)
				Slider_MouseReleased(event);
		}
		
		public void mousePressed(java.awt.event.MouseEvent event)
		{
			Object object = event.getSource();
			if (object == SwingSlider.this)
				Slider_MousePressed(event);
		}
		
		public void mouseClicked(java.awt.event.MouseEvent event)
		{
			Object object = event.getSource();
			if (object == SwingSlider.this)
				Slider_MouseClicked(event);
		}    
	}
	
	// MOUSE MOTION LISTENER
	/** Listens for the mouse being dragged */
    class SymMouseMotion extends java.awt.event.MouseMotionAdapter
	{
		public void mouseDragged(java.awt.event.MouseEvent event)
		{
			Object object = event.getSource();
			if (object == SwingSlider.this)
			    Slider_MouseDragged(event);
		}
	}
    
	void Slider_MousePressed(java.awt.event.MouseEvent event)
	{
	    if (!barsCollection.mousePressed(event))
	    {
	        if (event.isMetaDown())
	        {
	            startRightMouseDelay();
	            
	            RMBEvent = event;
	            
                if (transposable) primeTranspose(event);
	        }    
	        else
	        {
                if (zoomable) primeZoom(event);
	        } 
	    }
	}
	
	java.awt.event.MouseEvent RMBEvent;
	
	void Slider_MouseReleased(java.awt.event.MouseEvent event)
	{
        if (!barsCollection.mouseReleased(event))
        {
	        if (zoomPrimed) zoomPrimed = false;
    	    
	        if (zoomConfigured)
	        {
	            zoomConfigured = false;
	            
	            spraySliderEvent(event);
	        }    
    	    
	        if (transposePrimed)
	        {
	            transposePrimed = false;
	        }
	        
	        if (transposeConfigured)
	        {
	            transposeConfigured = false;
	            
	            spraySliderEvent(event);
	        }
	    }
    }
    
    private void Slider_MouseClicked(java.awt.event.MouseEvent event)
    {
        if (!barsCollection.mouseClicked(event))
        {
            spraySliderEvent(event);
        }    
    }    
        
    private void Slider_MouseDragged(java.awt.event.MouseEvent event)
    {
		if (!barsCollection.mouseDragged(event))
		{
		    if (zoomPrimed) configureZoom(event);
    		
		    if (zoomConfigured) zoom(event);
    		
		    if (transposePrimed) configureTranspose(event);
		    
		    if (transposeConfigured) transpose(event);
		}    
    }    
	
    Thread delayThread;
    
    private void startRightMouseDelay()
    {
        abortRightMouseDelay();
        
        delayThread = new Thread(new Waiter());
        delayThread.start();
    }
    
    private void abortRightMouseDelay()
    {
        if (delayThread != null)
        {
            delayThread.stop();
            delayThread = null;
        }
    }
    
    class Waiter implements Runnable
    {
        public void run()
        {
            try
            {
                delayThread.sleep(500);
            }
            catch (InterruptedException e){}
            
            if (!transposed)
            {
                spraySliderEvent(RMBEvent);
            }
            
            transposed = false;
        }
    }    
    
	private void primeZoom(java.awt.event.MouseEvent event)
	{
	    if (orientation == VERTICAL)
	    {
	        zoomStart = event.getY();
	    }
	    else
	    {
	        zoomStart = event.getX();
	    }
	    
	    zoomValue = pixel2Value(zoomStart);
    	    
	    zoomPrimed = true;	    
	}
	
	private void configureZoom(java.awt.event.MouseEvent event)
	{
        int zoomPosition = 0;
        
        if (orientation == VERTICAL)
        {
            zoomPosition = event.getY();
        }
        else
        {
            zoomPosition = event.getX();
        }
        
        if (Math.abs(zoomPosition - zoomStart) > 2)
        {
            if (!locked[MIN] && !locked[MAX])
            {
                if (zoomPosition > zoomStart)
                {
    	            if (direction == INCREASING)
    	            {
    		            zoomFixed = MAX;
    	            }
    	            else
    	            {
    		            zoomFixed = MIN;
    	            }
                }
                else
                {
    	            if (direction == INCREASING)
    	            {
    		            zoomFixed = MIN;
    	            }
    	            else
    	            {
    		            zoomFixed = MAX;
    	            }
                }
                
                zoomPrimed = false;

                zoomConfigured = true;
            }
            else
            {
                if (locked[MAX] && locked[MIN])
                {
                    zoomPrimed = false;
                    
                    zoomConfigured = false;
                }
                else
                {
                    if (locked[MAX])
                    {
                        zoomFixed = MAX;
                    }
                    else
                    {
                        zoomFixed = MIN;
                    }
                    
                    zoomPrimed = false;
                    
                    zoomConfigured = true;
                }
            }    
        }    
    }
	    

	private void zoom(java.awt.event.MouseEvent event)
	{
        int pixel = event.getY();

	    if (orientation == HORIZONTAL)
	    {
	        pixel = event.getX();
	    }    
	    
	    double diff = Math.abs(pixel - value2Pixel(visible[zoomFixed]));
	    
	    if (diff > 0)
	    {
	        double percentage = getPixelRange()/diff;
	        
	        double temp = visible[complement(zoomFixed)];
	        
	        if (zoomFixed == MIN)
	        {
                visible[complement(zoomFixed)] = visible[zoomFixed] + (percentage * Math.abs(visible[zoomFixed] - zoomValue));
	            
	            if (visible[complement(zoomFixed)] > limit[complement(zoomFixed)])
	            {
	                visible[complement(zoomFixed)] = limit[complement(zoomFixed)];
	            }    
	        }
	        else
	        {
                visible[complement(zoomFixed)] = visible[zoomFixed] - (percentage * Math.abs(visible[zoomFixed] - zoomValue));
	            
	            if (visible[complement(zoomFixed)] < limit[complement(zoomFixed)])
	            {
	                visible[complement(zoomFixed)] = limit[complement(zoomFixed)];
	            }    
	        }
	        
	        
	        if (isMaxTickWidthExceeded())
	        {
	            visible[complement(zoomFixed)] = temp;
	        } 
	        
	        recreateScale();
	        
	        spraySliderEvent(event);
        }    
	}    
	
	
	
    private void primeTranspose(java.awt.event.MouseEvent event)
    {
	    if (!(locked[MIN] || locked[MAX]))
	    {
	        if (orientation == VERTICAL)
	        {
	            transposeStart = event.getY();
	        }
	        else
	        {
	            transposeStart = event.getX();
	        }
    	    
	        transposePrimed = true;
	    }    
    }    
    
    private void configureTranspose(java.awt.event.MouseEvent event)
    {
        int transposePosition = 0;
        
   	    if (orientation == VERTICAL)
	    {
	        transposePosition = event.getY();
	    }
	    else
	    {
	        transposePosition = event.getX();
	    }

        if (Math.abs(transposePosition - transposeStart) > 2)
        {
            transposeValue = pixel2Value(transposePosition);
            
            transposeRange = getVisibleValueRange();

            transposePrimed = false;

            transposeConfigured = true;
            
            transposed = true;
        }    
    }
    
   	private void transpose(java.awt.event.MouseEvent event)
	{
	    int pixel = 0;
	    
	    if (orientation == VERTICAL)
	    {
	        pixel = event.getY();
	    }
	    else
	    {
	        pixel = event.getX();
	    }
	    
        double diff = Math.abs(pixel - value2Pixel(visible[MIN]));
	    
	    visible[MIN] = transposeValue - diff * getSinglePixelRange();
	    
	    if (visible[MIN] < limit[MIN])
	    {
	        visible[MIN] = limit[MIN];
	    }
	    
	    visible[MAX] = visible[MIN] + transposeRange;

        if (visible[MAX] > limit[MAX])
	    {
	        visible[MAX] = limit[MAX];
	        visible[MIN] = visible[MAX] - transposeRange;
	    }
	    
	    recreateScale();
        
        spraySliderEvent(event);	    
	}   


    
    
    
    public void addSliderListener(SliderListener listener)
    {
        listeners.addElement(listener);
    }

    public void removeSliderListener(SliderListener listener)
    {
        listeners.removeElement(listener);
    }

    public void spraySliderEvent(java.awt.event.MouseEvent event)
    {
        if (event.getID() == java.awt.event.MouseEvent.MOUSE_RELEASED)
        {
            for (int i=0; i<listeners.size(); i++)
            {
                ((SliderListener)(listeners.elementAt(i))).sliderChanged(new SliderEvent(this, event.getX(), event.getY()));
            }
        }
        else if (event.getID() == java.awt.event.MouseEvent.MOUSE_CLICKED)
        {
            for (int i=0; i<listeners.size(); i++)
            {
                ((SliderListener)(listeners.elementAt(i))).sliderClicked(new SliderClickedEvent(this, event.getClickCount(), event.getX(), event.getY()));
            }
        }
        else if (event.getID() == java.awt.event.MouseEvent.MOUSE_PRESSED)
        {
            int pix = event.getX();
            
            if (orientation == VERTICAL)
            {
                pix = event.getY();
            }
            
            for (int i=0; i<listeners.size(); i++)
            {
                ((SliderListener)(listeners.elementAt(i))).sliderRightButtonPressed(new SliderRMBEvent(this, pixel2Value(pix), event.getX(), event.getY()));
            }
        }
        else if (event.getID() == java.awt.event.MouseEvent.MOUSE_DRAGGED)
        {
            for (int i=0; i<listeners.size(); i++)
            {
                ((SliderListener)(listeners.elementAt(i))).sliderChanging(new SliderEvent(this, event.getX(), event.getY()));
            }
        }            
    }
    
	static public void main(String args[])
	{
		class DriverFrame extends java.awt.Frame {
			public DriverFrame() {
				addWindowListener(new java.awt.event.WindowAdapter() {
					public void windowClosing(java.awt.event.WindowEvent event)
					{
						dispose();	  // free the system resources
						System.exit(0); // close the application
					}
				});
				this.setLayout(new java.awt.BorderLayout());
				this.setSize(300,300);
				this.add(new SwingSlider());
			}
		}

		new DriverFrame().show();
	}

}
