package com.scapatech.utils;

import java.awt.*;

public class SwingUtils {
    
    /**
     * Returns the number of dialogs this frams currently has open
     */
    public static synchronized int checkWindowForDialogs(Window w) {
        Window[] tmp = w.getOwnedWindows();
        int count = 0;
        
        for (int i = 0; i < tmp.length; i++) {
            if (tmp[i] instanceof Component) {
                if ( ((Component)tmp[i]).isVisible() ) {
                    count++;
                }//end if
            }//end if
        }//end for
        
        return count;
    }//end method
    
}//end class