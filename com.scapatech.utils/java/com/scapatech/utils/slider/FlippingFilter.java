/**
 * @(#)FlippingFilter.java	05/01/2000
 *
 */

package com.scapatech.utils.slider;

import java.awt.image.ColorModel;
import java.awt.image.ImageFilter;

public class FlippingFilter extends ImageFilter
{
    int width;
    int height;
    
    public FlippingFilter()
    {
    }

    public void setDimensions(int width, int height)
    {
        this.width = width;
        this.height = height;
        
        //consumer.setDimensions(this.width, this.height);
        consumer.setDimensions(this.height, this.width);
    }

    public void setPixels(int x, int y, int w, int h, ColorModel model, byte pixels[], int off, int scansize)
    {
	    byte [] pixels2 = new byte[height * width];

	    // int off2 = x + (y * width);
	    int off2 = y + (x * height);

	    for (int j = 0; j < h; j++)
	    {
	        for (int i = 0; i < w; i++)
	        {
                //pixels2[off2 + i + (j * width)] = pixels[off + i + (j * scansize)];
                //pixels2[off2 + i + (((h - 1) - j) * width)] = pixels[off + i + (j * scansize)];
                //pixels2[off2 + ((w - 1) - i) + (j * width)] = pixels[off + i + (j * scansize)];

	            //pixels2[off2 + j + (i * height)] = pixels[off + i + (j * scansize)];
	            //pixels2[off2 + ((h - 1) - j) + (i * height)] = pixels[off + i + (j * scansize)];
	            pixels2[off2 + j + (((w - 1) - i) * height)] = pixels[off + i + (j * scansize)];
            }
	    }

	    //consumer.setPixels(x, y, w, h, model, pixels2, off2, width);
	    //consumer.setPixels(x, (height - (y + h)), w, h, model, pixels2, off2, width);
        //consumer.setPixels((width - (x + w)), y, w, h, model, pixels2, off2, width);

  	    //consumer.setPixels(y, x, h, w, model, pixels2, off2, height);
  	    //consumer.setPixels((height - (y + h)), x, h, w, model, pixels2, off2, height);
  	    consumer.setPixels(y, (width - (x + w)), h, w, model, pixels2, off2, height);
    }

    public void setPixels(int x, int y, int w, int h, ColorModel model, int pixels[], int off, int scansize)
    {
        //System.out.println("INT");
        
	    int [] pixels2 = new int[height * width];
	    
	    // int off2 = x + (y * width);
	    int off2 = y + (x * height);

	    for (int j = 0; j < h; j++)
	    {
	        for (int i = 0; i < w; i++)
	        {
                //pixels2[off2 + i + (j * width)] = pixels[off + i + (j * scansize)];
                //pixels2[off2 + i + (((h - 1) - j) * width)] = pixels[off + i + (j * scansize)];
                //pixels2[off2 + ((w - 1) - i) + (j * width)] = pixels[off + i + (j * scansize)];

	            //pixels2[off2 + j + (i * height)] = pixels[off + i + (j * scansize)];
	            //pixels2[off2 + ((h - 1) - j) + (i * height)] = pixels[off + i + (j * scansize)];
	            pixels2[off2 + j + (((w - 1) - i) * height)] = pixels[off + i + (j * scansize)];
            }
	    }

	    //consumer.setPixels(x, y, w, h, model, pixels2, off2, width);
	    //consumer.setPixels(x, (height - (y + h)), w, h, model, pixels2, off2, width);
        //consumer.setPixels((width - (x + w)), y, w, h, model, pixels2, off2, width);

  	    //consumer.setPixels(y, x, h, w, model, pixels2, off2, height);
  	    //consumer.setPixels((height - (y + h)), x, h, w, model, pixels2, off2, height);
  	    consumer.setPixels(y, (width - (x + w)), h, w, model, pixels2, off2, height);
    }
}
