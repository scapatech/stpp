package com.scapatech.utils;

import java.io.File;

public class StringFileFilter extends javax.swing.filechooser.FileFilter {
    private String end;
    private String desc;
    private boolean acceptdirs;
        
    /**
     * Used to construct a file filter which filters files based on their 
     * extension and whether they are directories or not
     * @param end the string a filename must end with to be accepted
     * @param desc the description of this file filter
     */
    public StringFileFilter (String end, String desc) {
        this.end = end;
        this.desc = desc;
        this.acceptdirs = true;
    }//end method

    /**
     * Used to construct a file filter which filters files based on their 
     * extension and whether they are directories or not
     * @param end the string a filename must end with to be accepted
     * @param desc the description of this file filter
     * @param acceptDirs whether to accept directories
     */
    public StringFileFilter (String end, String desc, boolean acceptDirs) {
        this.end = end;
        this.desc = desc;
        this.acceptdirs = acceptDirs;
    }//end method

    public boolean accept(File f) {
        if (f.isDirectory() && acceptdirs) {
            return true;
        }//end if
        if (f.getName().toLowerCase().endsWith(end)) {
            return true;
        }//end if
        return false;
    }//end method

    public String getDescription() {
        return desc+" (*"+end+")";
    }//end method

}//end class
