package com.scapatech.utils.swt;

import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;

public class ImageCanvas extends Canvas implements PaintListener, DisposeListener {

Image img;
int origwidth;
int origheight;

int width;
int height;
	
Color bgcolour;

	public ImageCanvas(Composite parent, int hints) {
		super(parent,hints);
		
		bgcolour = new Color(parent.getDisplay(),0,0,0);
		
		addPaintListener(this);
		addDisposeListener(this);
	}

	public void setImage(Image newimg) {
		Image tmp = img;
		
		img = newimg;
		origwidth = img.getImageData().width;
		origheight = img.getImageData().height;
		
		width = origwidth;
		height = origheight;
		
		updateSize();
		
		if (tmp != null) {
			try {
//				tmp.dispose();
			} catch (Exception e) {}
		}
	}
	
	private void updateSize() {
		setSize(new Point(width+4,height+4));
	}
	
	public Image getImage() {
		return img;
	}
	
	public int getWidth() {
		return origwidth;
	}	
	public int getHeight() {
		return origheight;
	}	
	public int getScaledWidth() {
		return width;
	}	
	public int getScaledHeight() {
		return height;
	}	
	
	public void rescale(int width, int height) {
		this.width = width;
		this.height = height;
		updateSize();
	}
	public void rescaleByWidth(int width) {
		this.width = width;
		this.height = (int)( (((double)width)/((double)origwidth)) * (double)origheight );
		updateSize();
	}
	public void rescaleByHeight(int height) {
		this.height = height;
		this.width = (int)( (((double)height)/((double)origheight)) * (double)origwidth );
		updateSize();
	}

	public void paintControl(PaintEvent e) {
		GC gc = e.gc;
		
		gc.setForeground(bgcolour);
		gc.setBackground(bgcolour);
		gc.fillRectangle(0,0,width+4,height+10);
		
		if (img != null) {
			gc.drawImage(img,0,0,origwidth,origheight,2,2,width,height);
		}
	}
	
	public void widgetDisposed(DisposeEvent e) {
		if (img != null) {
			try {
//				img.dispose();
			} catch (Exception x) {}
		}
		bgcolour.dispose();
	}
}