package com.scapatech.utils.swing;

import javax.swing.ImageIcon;

import com.scapatech.utils.Utilities;

/**
 * Extension of ImageIcon which, if the given image fails to load, loads the
 * 16 pixel Scapa logo 
 */
public class ScapaImageIcon extends ImageIcon
{
	private static final long serialVersionUID = 4469374707175647344L;

	/**
     * Constructor.  Calls the super constructor, and if this fails to load the
     * input image, loads the default 16 pixel Scapa logo
     */
    public ScapaImageIcon(String imageFilePath)
    {
        super(imageFilePath);
        
        if (getImageLoadStatus() == java.awt.MediaTracker.ERRORED || getImageLoadStatus() == java.awt.MediaTracker.ABORTED)
            setImage(new ImageIcon(Utilities.stdPath("icons\\full\\obj16\\logo_red.gif")).getImage());
    }
}