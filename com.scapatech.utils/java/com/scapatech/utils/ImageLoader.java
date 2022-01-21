package com.scapatech.utils;

import com.scapatech.utils.Utilities;
import java.awt.Component;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Toolkit;
import java.net.URL;

public class ImageLoader {
    
    /**
     * Load some image relative to the base directory
     * @param file the file the image is in (e.g. "/images/timer.gif")
     */
    public static Image loadImage(String file, Component c) throws InterruptedException {
        Image image = null;

      	try {
      	    
    	    MediaTracker tracker = new MediaTracker(c);
            if (tracker == null) {
                System.out.println("***Warning: ImageLoader: loadImage(): null MediaTracker");
            }//end if
    	    
    	    URL url = tracker.getClass().getResource(file);

            if (Toolkit.getDefaultToolkit() == null) {
                System.out.println("***Warning: ImageLoader: loadImage(): null MediaTracker");
            }//end if
        	    
            if (url != null) {
                image = Toolkit.getDefaultToolkit().getImage(url);
            } else {
                image = Toolkit.getDefaultToolkit().getImage(Utilities.fixPath(Utilities.stdPath(file)));
            }//end if

            tracker.addImage(image, 0);
            tracker.waitForID(0);
            	
        } catch (NullPointerException e) {
            System.out.println("***Warning: ImageLoader: loadImage(): null pointer exception");
        }//end try catch

        return image;
    }//end method

    
}//end class