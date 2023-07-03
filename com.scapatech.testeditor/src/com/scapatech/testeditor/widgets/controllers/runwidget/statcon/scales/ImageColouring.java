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

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.RGB;

public class ImageColouring
{
	// Below are some bits and pieces of code attempting to colourise images (so the images on the control bars can match their timer colours).
	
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
