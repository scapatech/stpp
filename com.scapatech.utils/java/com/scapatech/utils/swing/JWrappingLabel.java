package com.scapatech.utils.swing;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.beans.PropertyVetoException;
import java.beans.VetoableChangeListener;
import java.beans.VetoableChangeSupport;

import javax.swing.JComponent;
import javax.swing.SwingConstants;

public class JWrappingLabel extends JComponent {
    private String text = "";
    private int align;
	private VetoableChangeSupport vetos = new VetoableChangeSupport(this);
    private PropertyChangeSupport changes = new PropertyChangeSupport(this);
    

    
    public JWrappingLabel() {
        this("");
    }

    public JWrappingLabel(String s) {
        this(s, SwingConstants.LEFT);
    }

    public JWrappingLabel(String s, int a) {
        try
        {
			setText(s);
        }
        catch(PropertyVetoException veto) {};

        try
        {
			setTextAlignment(a);
        }
        catch(PropertyVetoException veto) {};
    }


    public int getTextAlignment() {
        return align;
    }

    public void setTextAlignment(int newAlignStyle) throws PropertyVetoException {
    	if (align != newAlignStyle)
    	{
			Integer oldAlignStyleInt = new Integer(align);
			Integer newAlignStyleInt = new Integer(newAlignStyle);
            
			vetos.fireVetoableChange("textAlignment",oldAlignStyleInt,newAlignStyleInt);
            
	        align = newAlignStyle;
            
			changes.firePropertyChange("textAlignment",oldAlignStyleInt,newAlignStyleInt);
            
	        repaint();
    	}
    }

    public String getText() {
        return text;
    }

    public void setText(String newText) throws PropertyVetoException {
		if (!(text.equals(newText)))
		{
			String oldText;

			oldText = text;

			vetos.fireVetoableChange("text", oldText, newText);
	        text = newText;
			changes.firePropertyChange("text", oldText, newText);
	        repaint();
		}
    }

    public void paintComponent(Graphics g) {
		if(text != null)
		{
			int x;
			int y;
			int boundx;
			int boundy;
			Dimension d;
			int fromIndex = 0;
			int pos = 0;
			int bestpos;
			String largestString;
			String s;

			FontMetrics fm = getToolkit().getFontMetrics(getFont());
			int baseline = fm.getMaxAscent();

			d = getSize();
			boundx = d.width;
			boundy = d.height;

			x = 0;
			y = 0;

			while((y + fm.getHeight()) <= boundy && fromIndex != -1)
			{
				while(fromIndex < text.length() && text.charAt(fromIndex) == ' ')
				{
					++fromIndex;
					if (fromIndex >= text.length()) break;
				}

				pos = fromIndex;
				bestpos = -1;
				largestString = null;

				while(pos >= fromIndex)
				{
					pos = text.indexOf(' ', pos);

					if(pos == -1)
					{
						s = text.substring(fromIndex);
					}
					else
					{
						s = text.substring(fromIndex, pos);
					}

					if (fm.stringWidth(s) < boundx)
					{
						largestString = s;
						bestpos = pos;

						if (pos == -1) break;
					}
					else
					{
					    break;
					}

					++pos;
				}

				if(largestString == null)
				{
					int totalWidth = 0;
					int oneCharWidth = 0;

					pos = fromIndex;

					while (pos < text.length())
					{
						oneCharWidth = fm.charWidth(text.charAt(pos));
						if ((totalWidth + oneCharWidth) >= boundx) break;
						totalWidth += oneCharWidth;
						++pos;
					}

					drawAlignedString(g, fm, baseline, text.substring(fromIndex, pos), x, y, boundx);
					fromIndex = pos;
				}
				else
				{
					drawAlignedString(g, fm, baseline, largestString, x, y, boundx);

					fromIndex = bestpos;
				}

				y += fm.getHeight();
			}

			fm = null;
		}
    }

    public synchronized void addPropertyChangeListener(PropertyChangeListener listener) {
    	changes.addPropertyChangeListener(listener);
    }

    public synchronized void removePropertyChangeListener(PropertyChangeListener listener) {
    	changes.removePropertyChangeListener(listener);
    }

    public synchronized void addVetoableChangeListener(VetoableChangeListener listener) {
		vetos.addVetoableChangeListener(listener);
    }

    public synchronized void removeVetoableChangeListener(VetoableChangeListener listener) {
    	vetos.removeVetoableChangeListener(listener);
    }

    protected void drawAlignedString(Graphics g, FontMetrics fm, int baseline, String s, int x, int y, int width) {
        int drawx = x;
        int drawy = y + baseline;
        
        if (align != SwingConstants.LEFT)
        {
            int sw = fm.stringWidth(s);
            
            if (align == SwingConstants.CENTER)
                drawx += (width - sw) / 2;
            else if (align == SwingConstants.RIGHT)
                drawx = drawx + width - sw;
        }

        g.drawString(s, drawx, drawy);
    }
}


