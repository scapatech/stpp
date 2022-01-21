package com.scapatech.utils;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

/**
 * basic windows BMP file reader (only supports 24-bit bitmaps)
 * @author amiguel
 *
 */
public class BMPReader {

	public static void main(String[] args) {
		try {
			FileInputStream fin = new FileInputStream(args[0]);

			BufferedImage img = readBMP(new BufferedInputStream(fin));

			ImageIO.write(img, "jpeg", new File("output.jpg")); 
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static BufferedImage readBMP(InputStream in) throws IOException {
		DataInputStream din = new DataInputStream(in);

		String type = "";
		type += (char)din.read();
		type += (char)din.read();

		System.out.println("type = "+type);

		int fsize = readInt(din);

		System.out.println("size = "+fsize);

		//skip remainder of file header
		skip(din,8);
		
		skip(din,4);	
//		int ihsize = readInt(din);	//skip?
		int width = readInt(din);
		int height = readInt(din);
		
		skip(din,2);	
//		int planecount = readShort(din);	//skip?
		int bitcount = readShort(din);

		skip(din,4);	
//		boolean compressed = readInt(din) != 0;

		int imgsize = readInt(din);	

		skip(din,16);	
//		int xppm = readInt(din);	//skip?
//		int yppm = readInt(din);	//skip?
//		int clrused = readInt(din);	//skip?
//		int clrimpt = readInt(din);	//skip?

		if (bitcount == 24) {
			//BGR triplets
			System.out.println("24 bit bitmap");
			System.out.println(width+" x "+height);

			int linebytes = imgsize / height;
			int scanbytes = width * 3;
			int padbytes = linebytes - scanbytes;

			System.out.println("scaline contains "+scanbytes+" bytes of data, "+padbytes+" bytes of padding");

			BufferedImage img = new BufferedImage(width,height,BufferedImage.TYPE_INT_BGR);
			
			for (int y = 0; y < height; y++) {
				for (int x = 0; x < width; x++) {
					img.setRGB(x,(height-1)-y,readRGBasBGR(din));	
				}
				skip(din,padbytes);
			}
		
			return img;
		} else {
			//throw new IOException("unsupported bitmap bit depth");
			throw new IOException("Unsupported bitmap bit depth");
		}
	}

	public static void skip(DataInputStream din, int bytes) throws IOException {
		while (bytes > 0) {
			din.read();
			bytes--;
		}
	}
	public static int readRGBasBGR(DataInputStream din) throws IOException {
		int rgb = 0;
		rgb +=  (0xFF & din.read());
		rgb +=  (0xFF & din.read()) << 8;
		rgb +=  (0xFF & din.read()) << 16;
		return rgb;
	}
	public static int readShort(DataInputStream din) throws IOException {
		return convert(din.readShort());
	}
	public static int readInt(DataInputStream din) throws IOException {
		return convert(din.readInt());
	}

	public static short convert(short i) {
		short n = 0;
		for (int k = 0; k < 2; k++) {
			n = (short)(n << 8);
			n += 0x000000FF & i;
			i = (short)(i >>> 8);
		}
		return n;
	}
	public static int convert(int i) {
		int n = 0;
		for (int k = 0; k < 4; k++) {
			n = n << 8;
			n += 0x000000FF & i;
			i = i >>> 8;
		}
		return n;
	}
}
