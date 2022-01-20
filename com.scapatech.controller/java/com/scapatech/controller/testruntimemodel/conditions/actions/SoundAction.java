package com.scapatech.controller.testruntimemodel.conditions.actions;

import com.scapatech.controller.testruntimemodel.conditions.Condition;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.utils.*;

import org.w3c.dom.*;
import java.applet.Applet;
import java.applet.AudioClip;
import java.net.*;
import java.io.*;

/**
 * A <code>SoundAction</code> object embodies a sound action as associated with a Load
 * Monitor being triggered or recovered
 */

public class SoundAction extends Action
{
    /*  The SoundPlayer which will play the sound file (.au file) associated with
        this SoundAction */
    AudioClip player;
    
    // The sound file is stored as the base name of the sound file
    String sound = "fastbusy";
    
    /*  The number of times the sound will be played when the Load Monitor is triggered
        or recovered */
    int repeat = 1;

    // the length of the clip
    long length_in_ms = 1000;
    
    /**
     * Constructor
     */
    public SoundAction()
    {
        //
    }
    
    /**
     * This Constructor accepts a DOM element describing the sound configuration as well
     * as other properties specifying its context.
     * This is the Constructor called when opening a .test file.
     * @param element describes the sound configuration
     * @param condition the Load Monitor with which this SoundAction is to be associated
     * @param reason whether the SoundAction is associated with the Load Monitor being 
     * <code>Action.TRIGGERED</code> or <code>Action.RECOVERED</code>
     * @param active whether this SoundAction is active
     */
    public SoundAction(Element element, Condition condition, int reason, boolean active) throws ProjectFileParseException
    {
        this.condition = condition;
        
        this.reason = reason;
        
        this.active = active;
        

        String nameStr = element.getAttribute("name");
        if (nameStr.equals(""))
        {
            nameStr = "beep";
        }
        setSound(nameStr);
        
        
        String repeatStr = element.getAttribute("repeat");
        if (repeatStr.equals(""))
        {
            setRepeat(1);
        }
        else
        {
            try
            {
                setRepeat(Integer.valueOf(repeatStr).intValue());
            }
            catch (NumberFormatException e)
            {
                setRepeat(1);
            }
        }    
    }    
    
    /**
     * Save this SoundAction to an XML Document
     * @param document the XML Document to which to save
     */
    public Element save(Document document) throws java.io.IOException
    {
        Element element = super.save(document);
        
        Element soundElement = document.createElement("sound");
        element.appendChild(soundElement);
        
        soundElement.setAttribute("name", sound);
        
        soundElement.setAttribute("repeat", String.valueOf(repeat));
        
        return element;
    }    

    /**
     * Take (perform) this SoundAction, i.e. play the sound.
     */
    public void take()
    {
        if (active)
        {
        	SoundThread st = new SoundThread();
        	st.setName("SoundAction:soundThread");
            st.start();
        }    
    }
    
    /**
     * Test (perform) this SoundAction, i.e. play the sound.
     */
    public void test()
    {
        (new SoundThread()).start();
    }    

    /**
     * Set the sound file to be associated with this SoundAction
     * @param sound the file base name of the sound file
     */
    public void setSound(String sound)
    {
        this.sound = sound;
        
        try {
            player = Applet.newAudioClip(new URL("file:///" + Utilities.stdPath("etc\\sounds\\") + sound + ".au"));
            FileInputStream fin = new FileInputStream( Utilities.stdPath("etc\\sounds\\") + sound + ".au" );
            length_in_ms = fin.available()/5;
            fin.close();
        } catch (MalformedURLException e) {
            System.out.println("***Warning: malformed URL exception inside SoundAction.setSound()");
        } catch (IOException e) {
            System.out.println("***Warning: couldnt get size of sound "+sound+" inside SoundAction.setSound()");
            length_in_ms = 1000;
        }//end try catch
    }    
    
    /**
     * @return the base name of the sound file associated with this SoundAction
     */
    public String getSound()
    {
        return sound;
    }
    
    /**
     * Set the number of times the sound should be played when this SoundAction 
     * is taken
     * @param repeat the number of times to play the sound
     */
    public void setRepeat(int repeat)
    {
        this.repeat = repeat;
        
    }
    
    /**
     * @return the number of times the sound should be played when this SoundAction 
     * is taken
     */
    public int getRepeat()
    {
        return repeat;
    }    
    
    /**
     * @param action the <code>SoundAction</code> submitted for comparison
     * @return true if this SoundAction is equivalent (has the same state)
     * as <code>action</code>     
     */
    public boolean equals(SoundAction action)
    {
        if (!sound.equals(action.getSound()))
        {
            return false;
        }
        else if (repeat != action.getRepeat())
        {
            return false;
        }
        else if (active != action.isActive())
        {
            return false;
        }    
        else
        {
            return true;
        }    
    }    

	static ThreadGroup soundgroup = new ThreadGroup("SoundAction Thread Group");

    class SoundThread extends Thread {
    	public SoundThread() {
    		super(soundgroup,"SoundAction:soundThread");	
    	}
        public void run() {
            for (int i = 0; i < repeat; i++) {
                player.play();
                try {
                    Thread.sleep(length_in_ms);
                } catch (Exception e) {}
            }//end for
        }//end method
    }//end class

}